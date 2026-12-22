package com.example.ui.components

import android.content.Context
import android.util.Log
import com.example.SamajApplication
import com.example.data.FirebaseSamajRepository
import com.example.model.RemoteAdControlConfig
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Singleton real-time AdMob Configuration Manager backed by a Firestore `(default)`
 * `addSnapshotListener` on `admin_config/ad_control`.
 *
 * - Exposes a reactive [configFlow] defaulting to ALL-ON ([RemoteAdControlConfig]) so new installs
 *   never stay stuck with ads hidden before Firestore responds.
 * - Immediately pushes live ON/OFF updates (within 1–2s) across all active devices into
 *   [SafeAdManager] without requiring an app restart.
 * - Automatically re-attaches the snapshot listener when Firebase Auth signs in.
 * - Falls back to the permanent production IDs in `res/values/strings.xml` whenever custom
 *   ID fields in Firestore are blank or invalid.
 */
object AdConfigManager {
    private const val TAG = "AdConfigManager"
    private const val COLLECTION_ADMIN_CONFIG = "admin_config"
    private const val DOC_AD_CONTROL = "ad_control"

    private val _configFlow = MutableStateFlow(RemoteAdControlConfig())
    val configFlow: StateFlow<RemoteAdControlConfig> = _configFlow.asStateFlow()

    @Volatile
    private var listenerRegistration: ListenerRegistration? = null

    @Volatile
    private var appContextRef: Context? = null

    private val authListenerAttached = AtomicBoolean(false)
    private var authStateListener: FirebaseAuth.AuthStateListener? = null

    fun getCurrentConfig(): RemoteAdControlConfig = _configFlow.value

    fun startListening(context: Context) {
        val appContext = context.applicationContext ?: context
        appContextRef = appContext
        AdConfig.ensureResourcesLoaded(appContext)

        attachAuthListenerIfNeeded(appContext)
        attachSnapshotListener(appContext)
    }

    private fun attachAuthListenerIfNeeded(appContext: Context) {
        if (!authListenerAttached.compareAndSet(false, true)) return
        runCatching {
            if (!SamajApplication.ensureFirebaseInitialized(appContext)) {
                authListenerAttached.set(false)
                return
            }
            val listener = FirebaseAuth.AuthStateListener {
                // Re-attach the snapshot listener immediately after sign-in if previously blocked by auth rules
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
            listenerRegistration?.remove()
            listenerRegistration = null

            val db = FirebaseSamajRepository.getFirestoreInstance(appContext)
            listenerRegistration = db
                .collection(COLLECTION_ADMIN_CONFIG)
                .document(DOC_AD_CONTROL)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "ad_control snapshot warning: ${error.message}")
                        // Clear registration so auth state change or next call can cleanly re-attach
                        if (error.code == com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                            listenerRegistration?.remove()
                            listenerRegistration = null
                        }
                        return@addSnapshotListener
                    }

                    val parsed = parseSnapshot(snapshot)
                    publishConfig(appContext, parsed)
                }
        } catch (t: Throwable) {
            Log.w(TAG, "attachSnapshotListener warning: ${t.message}")
            listenerRegistration = null
        }
    }

    fun publishConfig(context: Context?, config: RemoteAdControlConfig) {
        val ctx = context?.applicationContext ?: appContextRef
        _configFlow.value = config
        if (ctx != null) {
            AdConfig.ensureResourcesLoaded(ctx)
            SafeAdManager.applyRemoteConfig(ctx, config)
        } else {
            AdConfig.updateRemoteAdUnitIds(
                bannerId = config.bannerAdUnitId,
                interstitialId = config.interstitialAdUnitId,
                nativeId = config.nativeAdUnitId
            )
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
        val bannerId = doc.getString("bannerAdUnitId")?.trim()
            ?.takeIf { AdConfig.isValidAdUnitId(it) }.orEmpty()
        val interstitialId = doc.getString("interstitialAdUnitId")?.trim()
            ?.takeIf { AdConfig.isValidAdUnitId(it) }.orEmpty()
        val nativeId = doc.getString("nativeAdUnitId")?.trim()
            ?.takeIf { AdConfig.isValidAdUnitId(it) }.orEmpty()

        return RemoteAdControlConfig(
            masterAdsEnabled = doc.getBoolean("masterAdsEnabled") ?: true,
            bannerEnabled = doc.getBoolean("bannerEnabled") ?: true,
            bannerAdUnitId = bannerId,
            interstitialEnabled = doc.getBoolean("interstitialEnabled") ?: true,
            interstitialAdUnitId = interstitialId,
            nativeEnabled = doc.getBoolean("nativeEnabled") ?: true,
            nativeAdUnitId = nativeId,
            autoRecoveryCooldownMinutes = (doc.getLong("autoRecoveryCooldownMinutes") ?: 30L).toInt().coerceIn(5, 1440),
            interstitialCooldownSeconds = (doc.getLong("interstitialCooldownSeconds") ?: 60L).toInt().coerceIn(10, 7200),
            interstitialClickThreshold = (doc.getLong("interstitialClickThreshold") ?: 3L).toInt().coerceIn(1, 50),
            nativeAdEveryNPosts = (doc.getLong("nativeAdEveryNPosts") ?: 5L).toInt().coerceIn(1, 50),
            bannerRefreshSeconds = (doc.getLong("bannerRefreshSeconds") ?: 60L).toInt().coerceIn(15, 3600),
            circuitResetNonce = doc.getLong("circuitResetNonce") ?: 0L,
            lastUpdatedByUid = doc.getString("lastUpdatedByUid").orEmpty(),
            lastUpdatedAtMillis = doc.getLong("lastUpdatedAtMillis") ?: 0L
        )
    }
}
