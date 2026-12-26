package com.example.ui.components

import android.content.Context
import android.util.Log
import coil.Coil
import com.example.SamajApplication
import com.example.data.FirebaseSamajRepository
import com.example.model.AppRuntimeConfig
import com.example.utils.CrashLogger
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Singleton offline-first & real-time Remote Kill-Switch & Safe Recovery Manager backed by:
 * 1. Default safe state ([AppRuntimeConfig])
 * 2. Local SharedPreferences cache (`samaj_app_runtime_config_cache`) for instant offline startup
 * 3. Live Firestore `addSnapshotListener` on `app_runtime_config/global`
 *
 * - Manages kill-switch toggles (`disableOfficialAppCard`, `disableSocialAvatars`, `forceSafeMode`).
 * - Listens to `clearCacheNonce`: safely clears Coil memory & disk caches whenever nonce changes.
 * - Handles PERMISSION_DENIED and errors silently via CrashLogger without crashing.
 */
object AppRuntimeConfigManager {
    private const val TAG = "AppRuntimeConfigManager"
    private const val COLLECTION_RUNTIME = "app_runtime_config"
    private const val DOC_GLOBAL = "global"

    private const val CACHE_PREFS_NAME = "samaj_app_runtime_config_cache"
    private const val KEY_CACHED_CONFIG_JSON = "cached_runtime_config_json"
    private const val KEY_APPLIED_CACHE_NONCE = "applied_clear_cache_nonce"

    private val _configFlow = MutableStateFlow(AppRuntimeConfig())
    val configFlow: StateFlow<AppRuntimeConfig> = _configFlow.asStateFlow()

    private val _configSourceFlow = MutableStateFlow("DEFAULT")
    val configSourceFlow: StateFlow<String> = _configSourceFlow.asStateFlow()

    @Volatile
    private var listenerRegistration: ListenerRegistration? = null

    @Volatile
    private var appContextRef: Context? = null

    @Volatile
    private var cacheLoaded: Boolean = false

    private val authListenerAttached = AtomicBoolean(false)

    fun getCurrentConfig(): AppRuntimeConfig = _configFlow.value

    fun startListening(context: Context) {
        val appContext = context.applicationContext ?: context
        appContextRef = appContext
        loadCachedConfigIfNeeded(appContext)
        attachSnapshotListener(appContext)
    }

    private fun loadCachedConfigIfNeeded(appContext: Context) {
        if (cacheLoaded) return
        cacheLoaded = true
        runCatching {
            val prefs = appContext.getSharedPreferences(CACHE_PREFS_NAME, Context.MODE_PRIVATE)
            val rawJson = prefs.getString(KEY_CACHED_CONFIG_JSON, null)
            val cached = AppRuntimeConfig.fromJsonString(rawJson)
            if (cached != null) {
                _configSourceFlow.value = "CACHE"
                publishConfig(appContext, cached, persistToCache = false, sourceLabel = "CACHE")
            } else {
                _configSourceFlow.value = "DEFAULT"
                publishConfig(appContext, AppRuntimeConfig(), persistToCache = false, sourceLabel = "DEFAULT")
            }
        }.onFailure { t ->
            Log.w(TAG, "Cached runtime config read warning: ${t.message}")
            _configSourceFlow.value = "DEFAULT"
        }
    }

    private fun persistCachedConfig(appContext: Context, config: AppRuntimeConfig) {
        runCatching {
            val prefs = appContext.getSharedPreferences(CACHE_PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(KEY_CACHED_CONFIG_JSON, config.toJsonString()).apply()
        }
    }

    @Synchronized
    private fun attachSnapshotListener(appContext: Context) {
        try {
            if (!SamajApplication.ensureFirebaseInitialized(appContext)) return
            if (listenerRegistration != null) return

            val db = FirebaseSamajRepository.getFirestoreInstance(appContext)
            listenerRegistration = db
                .collection(COLLECTION_RUNTIME)
                .document(DOC_GLOBAL)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "app_runtime_config snapshot warning: ${error.message}")
                        if (error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                            listenerRegistration?.remove()
                            listenerRegistration = null
                            CrashLogger.logError(
                                screenName = "AppRuntimeConfigManager",
                                featureName = "KillSwitch",
                                message = "PERMISSION_DENIED on app_runtime_config/global snapshot listener",
                                throwable = error,
                                errorType = "PERMISSION_DENIED"
                            )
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
        config: AppRuntimeConfig,
        persistToCache: Boolean = true,
        sourceLabel: String = "FIRESTORE_LIVE"
    ) {
        val ctx = context?.applicationContext ?: appContextRef
        _configFlow.value = config
        _configSourceFlow.value = sourceLabel

        if (ctx != null) {
            if (persistToCache) {
                persistCachedConfig(ctx, config)
            }
            checkAndApplyCacheNonce(ctx, config.clearCacheNonce)
        }
    }

    private fun checkAndApplyCacheNonce(appContext: Context, newNonce: Long) {
        if (newNonce <= 0L) return
        runCatching {
            val prefs = appContext.getSharedPreferences(CACHE_PREFS_NAME, Context.MODE_PRIVATE)
            val appliedNonce = prefs.getLong(KEY_APPLIED_CACHE_NONCE, 0L)
            if (newNonce > appliedNonce) {
                Log.i(TAG, "New clearCacheNonce detected: $newNonce (previous: $appliedNonce). Clearing caches safely.")
                SamajApplication.releaseMemoryCaches(appContext, clearAds = false)
                runCatching { Coil.imageLoader(appContext).memoryCache?.clear() }
                runCatching { Coil.imageLoader(appContext).diskCache?.clear() }
                prefs.edit().putLong(KEY_APPLIED_CACHE_NONCE, newNonce).apply()
            }
        }.onFailure { t ->
            Log.w(TAG, "checkAndApplyCacheNonce warning: ${t.message}")
        }
    }

    fun stopListening() {
        runCatching { listenerRegistration?.remove() }
        listenerRegistration = null
    }

    private fun parseSnapshot(doc: DocumentSnapshot?): AppRuntimeConfig {
        if (doc == null || !doc.exists()) {
            return AppRuntimeConfig()
        }
        return AppRuntimeConfig(
            disableOfficialAppCard = doc.getBoolean("disableOfficialAppCard") ?: doc.getBoolean("disable_official_app_card") ?: false,
            disableSocialAvatars = doc.getBoolean("disableSocialAvatars") ?: doc.getBoolean("disable_social_avatars") ?: false,
            forceSafeMode = doc.getBoolean("forceSafeMode") ?: doc.getBoolean("force_safe_mode") ?: false,
            clearCacheNonce = doc.getLong("clearCacheNonce") ?: doc.getLong("clear_cache_nonce") ?: 0L,
            adsMasterEnabled = doc.getBoolean("adsMasterEnabled") ?: doc.getBoolean("ads_master_enabled") ?: true,
            admobEnabled = doc.getBoolean("admobEnabled") ?: doc.getBoolean("admob_enabled") ?: true,
            metaEnabled = doc.getBoolean("metaEnabled") ?: doc.getBoolean("meta_enabled") ?: true,
            inmobiEnabled = doc.getBoolean("inmobiEnabled") ?: doc.getBoolean("inmobi_enabled") ?: true,
            bannerEnabled = doc.getBoolean("bannerEnabled") ?: doc.getBoolean("banner_enabled") ?: true,
            interstitialEnabled = doc.getBoolean("interstitialEnabled") ?: doc.getBoolean("interstitial_enabled") ?: true,
            nativeEnabled = doc.getBoolean("nativeEnabled") ?: doc.getBoolean("native_enabled") ?: true,
            lastUpdatedByUid = doc.getString("lastUpdatedByUid").orEmpty(),
            lastUpdatedByEmail = doc.getString("lastUpdatedByEmail").orEmpty(),
            lastUpdatedAtMillis = doc.getLong("lastUpdatedAtMillis") ?: 0L,
            lastAuditSummary = doc.getString("lastAuditSummary").orEmpty()
        )
    }
}
