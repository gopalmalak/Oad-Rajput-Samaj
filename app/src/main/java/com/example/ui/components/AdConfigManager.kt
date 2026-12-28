package com.example.ui.components

import android.content.Context
import android.util.Log
import com.example.SamajApplication
import com.example.data.FirebaseSamajRepository
import com.example.model.AdMediationDefaults
import com.example.model.AdNetwork
import com.example.model.RemoteAdControlConfig
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Singleton offline-first & real-time Ads Mediation Configuration Manager backed by:
 * 1. Permanent in-app defaults ([AdMediationDefaults] & `res/values/strings.xml`)
 * 2. Local SharedPreferences JSON cache (`samaj_ad_remote_config_cache`) for instant offline startup
 * 3. Live Firestore `(default)` `addSnapshotListener` on `admin_config/ad_control`
 *
 * - Never sends requests for networks/formats turned OFF by Super Admin.
 * - Falls back to permanent defaults whenever offline or if remote fields are empty/invalid.
 */
object AdConfigManager {
    private const val TAG = "AdConfigManager"
    private const val COLLECTION_ADMIN_CONFIG = "admin_config"
    private const val DOC_AD_CONTROL = "ad_control"

    private const val CACHE_PREFS_NAME = "samaj_ad_remote_config_cache"
    private const val KEY_CACHED_CONFIG_JSON = "cached_mediation_config_json"

    private val _configFlow = MutableStateFlow(RemoteAdControlConfig())
    val configFlow: StateFlow<RemoteAdControlConfig> = _configFlow.asStateFlow()

    private val _configSourceFlow = MutableStateFlow("DEFAULT")
    val configSourceFlow: StateFlow<String> = _configSourceFlow.asStateFlow()

    @Volatile
    private var listenerRegistration: ListenerRegistration? = null

    @Volatile
    private var appContextRef: Context? = null

    @Volatile
    private var cacheLoaded: Boolean = false

    private val authListenerAttached = AtomicBoolean(false)
    private var authStateListener: FirebaseAuth.AuthStateListener? = null

    fun getCurrentConfig(): RemoteAdControlConfig = _configFlow.value

    fun startListening(context: Context) {
        val appContext = context.applicationContext ?: context
        appContextRef = appContext
        AdConfig.ensureResourcesLoaded(appContext)
        loadCachedConfigIfNeeded(appContext)

        attachAuthListenerIfNeeded(appContext)
        attachSnapshotListener(appContext)
    }

    private fun loadCachedConfigIfNeeded(appContext: Context) {
        if (cacheLoaded) return
        cacheLoaded = true
        runCatching {
            val prefs = appContext.getSharedPreferences(CACHE_PREFS_NAME, Context.MODE_PRIVATE)
            val rawJson = prefs.getString(KEY_CACHED_CONFIG_JSON, null)
            val cached = RemoteAdControlConfig.fromJsonString(rawJson)
            if (cached != null) {
                _configSourceFlow.value = "CACHE"
                publishConfig(appContext, cached, persistToCache = false, sourceLabel = "CACHE")
            } else {
                _configSourceFlow.value = "DEFAULT"
                publishConfig(appContext, RemoteAdControlConfig(), persistToCache = false, sourceLabel = "DEFAULT")
            }
        }.onFailure { t ->
            Log.w(TAG, "Cached ad config read warning: ${t.message}")
            _configSourceFlow.value = "DEFAULT"
        }
    }

    private fun persistCachedConfig(appContext: Context, config: RemoteAdControlConfig) {
        runCatching {
            val prefs = appContext.getSharedPreferences(CACHE_PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(KEY_CACHED_CONFIG_JSON, config.toJsonString()).apply()
        }.onFailure { t ->
            Log.w(TAG, "Cached ad config write warning: ${t.message}")
        }
    }

    private fun attachAuthListenerIfNeeded(appContext: Context) {
        if (!authListenerAttached.compareAndSet(false, true)) return
        runCatching {
            if (!SamajApplication.ensureFirebaseInitialized(appContext)) {
                authListenerAttached.set(false)
                return
            }
            val listener = FirebaseAuth.AuthStateListener {
                if (listenerRegistration == null) {
                    attachSnapshotListener(appContext)
                }
            }
            authStateListener = listener
            Firebase.auth.addAuthStateListener(listener)
        }.onFailure { t ->
            authListenerAttached.set(false)
            Log.w(TAG, "Auth state listener warning: ${t.message}")
        }
    }

    @Synchronized
    private fun attachSnapshotListener(appContext: Context) {
        try {
            if (!SamajApplication.ensureFirebaseInitialized(appContext)) return
            if (listenerRegistration != null) return

            val db = FirebaseSamajRepository.getFirestoreInstance(appContext)
            listenerRegistration = db
                .collection(COLLECTION_ADMIN_CONFIG)
                .document(DOC_AD_CONTROL)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "ad_control snapshot warning: ${error.message}")
                        if (error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                            listenerRegistration?.remove()
                            listenerRegistration = null
                        }
                        return@addSnapshotListener
                    }

                    val parsed = parseSnapshot(snapshot)
                    val sourceLabel = if (snapshot != null && snapshot.exists()) "FIRESTORE_LIVE" else "DEFAULT"
                    publishConfig(appContext, parsed, persistToCache = snapshot?.exists() == true, sourceLabel = sourceLabel)
                }
        } catch (t: Throwable) {
            Log.w(TAG, "attachSnapshotListener warning: ${t.message}")
            listenerRegistration = null
        }
    }

    fun publishConfig(
        context: Context?,
        config: RemoteAdControlConfig,
        persistToCache: Boolean = true,
        sourceLabel: String = "FIRESTORE_LIVE"
    ) {
        val ctx = context?.applicationContext ?: appContextRef
        _configFlow.value = config
        _configSourceFlow.value = sourceLabel

        AdConfig.updateRemoteAdUnitIds(
            bannerId = config.effectiveBannerAdUnitId(),
            interstitialId = config.effectiveInterstitialAdUnitId(),
            nativeId = config.effectiveNativeAdUnitId()
        )
        AdConfig.updateRemoteMediationIds(
            admobAppId = config.effectiveAdMobAppId(),
            metaAppId = config.effectiveMetaAppId(),
            inmobiAccountId = config.effectiveInMobiAccountId(),
            inmobiAppKey = config.effectiveInMobiAppKey(),
            inmobiBannerPlacementId = config.inmobiBannerPlacementId,
            inmobiInterstitialPlacementId = config.inmobiInterstitialPlacementId,
            inmobiNativePlacementId = config.inmobiNativePlacementId
        )

        if (ctx != null) {
            if (persistToCache) {
                persistCachedConfig(ctx, config)
            }
            AdConfig.ensureResourcesLoaded(ctx)
            SafeAdManager.applyRemoteConfig(ctx, config)
        }
    }

    fun stopListening() {
        runCatching { listenerRegistration?.remove() }
        listenerRegistration = null
        authStateListener?.let { listener ->
            runCatching { Firebase.auth.removeAuthStateListener(listener) }
        }
        authStateListener = null
        authListenerAttached.set(false)
    }

    private fun parseSnapshot(doc: DocumentSnapshot?): RemoteAdControlConfig {
        if (doc == null || !doc.exists()) {
            return RemoteAdControlConfig()
        }
        val admobAppId = doc.getString("admobAppId")?.trim()
            ?.takeIf { AdConfig.isValidAdMobAppId(it) } ?: AdMediationDefaults.ADMOB_APP_ID
        val bannerId = doc.getString("bannerAdUnitId")?.trim()
            ?.takeIf { AdConfig.isValidAdUnitId(it) } ?: AdMediationDefaults.ADMOB_BANNER_AD_UNIT_ID
        val interstitialId = doc.getString("interstitialAdUnitId")?.trim()
            ?.takeIf { AdConfig.isValidAdUnitId(it) } ?: AdMediationDefaults.ADMOB_INTERSTITIAL_AD_UNIT_ID
        val nativeId = doc.getString("nativeAdUnitId")?.trim()
            ?.takeIf { AdConfig.isValidAdUnitId(it) } ?: AdMediationDefaults.ADMOB_NATIVE_AD_UNIT_ID
        val metaAppId = doc.getString("metaAppId")?.trim()
            ?.takeIf { AdConfig.isValidNumericId(it) } ?: AdMediationDefaults.META_APP_ID
        val inmobiAccountId = doc.getString("inmobiAccountId")?.trim()
            ?.takeIf { AdConfig.isValidInMobiAccountId(it) } ?: AdMediationDefaults.INMOBI_ACCOUNT_ID
        val inmobiAppKey = doc.getString("inmobiAppKey")?.trim()
            ?.takeIf { AdConfig.isValidNumericId(it) } ?: AdMediationDefaults.INMOBI_APP_KEY
        val inmobiBannerId = doc.getString("inmobiBannerPlacementId")?.trim()
            ?.takeIf { AdConfig.isValidNumericId(it) } ?: AdMediationDefaults.INMOBI_BANNER_PLACEMENT_ID
        val inmobiInterstitialId = doc.getString("inmobiInterstitialPlacementId")?.trim()
            ?.takeIf { AdConfig.isValidNumericId(it) } ?: AdMediationDefaults.INMOBI_INTERSTITIAL_PLACEMENT_ID
        val inmobiNativeId = doc.getString("inmobiNativePlacementId")?.trim()
            ?.takeIf { AdConfig.isValidNumericId(it) } ?: AdMediationDefaults.INMOBI_NATIVE_PLACEMENT_ID

        val rawOrder = (doc.get("mediationOrder") as? List<*>)
            ?.mapNotNull { item -> (item as? String)?.trim()?.lowercase()?.takeIf { AdNetwork.fromKey(it) != null } }
            ?.distinct()
            .orEmpty()
            .ifEmpty { AdMediationDefaults.MEDIATION_ORDER }

        return RemoteAdControlConfig(
            masterAdsEnabled = doc.getBoolean("masterAdsEnabled") ?: true,
            admobEnabled = doc.getBoolean("admobEnabled") ?: true,
            metaEnabled = doc.getBoolean("metaEnabled") ?: true,
            inmobiEnabled = doc.getBoolean("inmobiEnabled") ?: true,
            bannerEnabled = doc.getBoolean("bannerEnabled") ?: true,
            bannerAdUnitId = bannerId,
            interstitialEnabled = doc.getBoolean("interstitialEnabled") ?: true,
            interstitialAdUnitId = interstitialId,
            nativeEnabled = doc.getBoolean("nativeEnabled") ?: true,
            nativeAdUnitId = nativeId,
            admobAppId = admobAppId,
            metaAppId = metaAppId,
            inmobiAccountId = inmobiAccountId,
            inmobiAppKey = inmobiAppKey,
            inmobiBannerPlacementId = inmobiBannerId,
            inmobiInterstitialPlacementId = inmobiInterstitialId,
            inmobiNativePlacementId = inmobiNativeId,
            mediationOrder = rawOrder,
            testModeEnabled = doc.getBoolean("testModeEnabled") ?: false,
            startupAdGraceDelaySeconds = (doc.getLong("startupAdGraceDelaySeconds") ?: 20L).toInt().coerceIn(0, 300),
            autoRecoveryCooldownMinutes = (doc.getLong("autoRecoveryCooldownMinutes") ?: 5L).toInt().coerceIn(5, 1440),
            interstitialCooldownSeconds = (doc.getLong("interstitialCooldownSeconds") ?: 60L).toInt().coerceIn(10, 7200),
            interstitialClickThreshold = (doc.getLong("interstitialClickThreshold") ?: 3L).toInt().coerceIn(1, 50),
            nativeAdEveryNPosts = (doc.getLong("nativeAdEveryNPosts") ?: 5L).toInt().coerceIn(1, 50),
            bannerRefreshSeconds = (doc.getLong("bannerRefreshSeconds") ?: 60L).toInt().coerceIn(15, 3600),
            circuitResetNonce = doc.getLong("circuitResetNonce") ?: 0L,
            lastUpdatedByUid = doc.getString("lastUpdatedByUid").orEmpty(),
            lastUpdatedByEmail = doc.getString("lastUpdatedByEmail").orEmpty(),
            lastUpdatedAtMillis = doc.getLong("lastUpdatedAtMillis") ?: 0L,
            lastAuditSummary = doc.getString("lastAuditSummary").orEmpty()
        )
    }
}
