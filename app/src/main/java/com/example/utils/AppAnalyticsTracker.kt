package com.example.utils

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.example.SamajApplication
import com.example.data.FirebaseSamajRepository
import com.example.model.AdType
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/**
 * Lightweight, throttled, offline-safe analytics tracker writing strictly to Firestore `(default)`:
 * - `users/{uid}`: `lastActiveAt`, `lastActiveAtMillis`, `appVersion` (once per session)
 * - `analytics_daily/{yyyy-MM-dd}`: atomic increments for `activeUsers`, `bannerImpressions`,
 *   `interstitialImpressions`, `nativeImpressions`, `newSignups`, `crashCount`
 */
object AppAnalyticsTracker {

    private const val TAG = "AppAnalyticsTracker"
    private const val COLLECTION_DAILY = "analytics_daily"
    private const val PREFS_NAME = "samaj_analytics_tracker_prefs"
    private const val KEY_LAST_ACTIVE_DATE_PREFIX = "last_active_date_"
    private const val KEY_SIGNUP_TRACKED_PREFIX = "signup_tracked_"
    private const val FLUSH_DELAY_MS = 2_000L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sessionUpdatedUids = ConcurrentHashMap.newKeySet<String>()

    private val pendingBanner = AtomicLong(0L)
    private val pendingInterstitial = AtomicLong(0L)
    private val pendingNative = AtomicLong(0L)
    private val isFlushScheduled = AtomicBoolean(false)

    private val _impressionsFlushedNonce = MutableStateFlow(0L)
    val impressionsFlushedNonce: StateFlow<Long> = _impressionsFlushedNonce.asStateFlow()

    fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun appVersionString(): String =
        runCatching { "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})" }.getOrDefault("1.0")

    private fun currentUid(): String =
        runCatching { Firebase.auth.currentUser?.uid.orEmpty() }.getOrDefault("")

    /**
     * Updates `lastActiveAt`, `lastActiveAtMillis`, and `appVersion` on `users/{uid}`
     * throttled to once per app session per UID. Also increments `analytics_daily/{yyyy-MM-dd}.activeUsers`
     * at most once per user per calendar day.
     */
    fun trackSessionActiveIfNeeded(context: Context, uid: String) {
        val cleanUid = uid.trim()
        if (cleanUid.isBlank()) return
        if (!sessionUpdatedUids.add(cleanUid)) return

        val appCtx = context.applicationContext ?: context
        scope.launch {
            try {
                if (!SamajApplication.ensureFirebaseInitialized(appCtx)) {
                    sessionUpdatedUids.remove(cleanUid)
                    return@launch
                }
                val db = FirebaseSamajRepository.getFirestoreInstance(appCtx)
                val nowMs = System.currentTimeMillis()
                val version = appVersionString()

                // 1. Update users/{uid} only if profile doc exists (never create an incomplete stub)
                runCatching {
                    val userRef = db.collection("users").document(cleanUid)
                    val userSnap = userRef.get().await()
                    if (userSnap.exists()) {
                        userRef.update(
                            mapOf(
                                "lastActiveAt" to FieldValue.serverTimestamp(),
                                "lastActiveAtMillis" to nowMs,
                                "appVersion" to version,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }.onFailure { err ->
                    Log.w(TAG, "users lastActiveAt update skipped: ${err.message}")
                }

                // 2. Increment daily activeUsers counter once per calendar day per user
                val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                val today = todayDateKey()
                val prefKey = KEY_LAST_ACTIVE_DATE_PREFIX + cleanUid
                if (prefs.getString(prefKey, "") != today) {
                    db.collection(COLLECTION_DAILY).document(today).set(
                        mapOf(
                            "dateKey" to today,
                            "activeUsers" to FieldValue.increment(1L),
                            "updatedAt" to FieldValue.serverTimestamp(),
                            "updatedAtMillis" to nowMs
                        ),
                        SetOptions.merge()
                    ).addOnFailureListener { err ->
                        Log.w(TAG, "daily activeUsers update skipped: ${err.message}")
                    }
                    prefs.edit().putString(prefKey, today).apply()
                }
            } catch (t: Throwable) {
                Log.w(TAG, "trackSessionActiveIfNeeded warning: ${t.message}")
                sessionUpdatedUids.remove(cleanUid)
            }
        }
    }

    /**
     * Increments `analytics_daily/{yyyy-MM-dd}.newSignups` at most once per UID.
     */
    fun trackNewSignup(context: Context, uid: String) {
        val cleanUid = uid.trim()
        if (cleanUid.isBlank()) return
        val appCtx = context.applicationContext ?: context
        scope.launch {
            try {
                val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                val flagKey = KEY_SIGNUP_TRACKED_PREFIX + cleanUid
                if (prefs.getBoolean(flagKey, false)) return@launch
                if (!SamajApplication.ensureFirebaseInitialized(appCtx)) return@launch

                val today = todayDateKey()
                val db = FirebaseSamajRepository.getFirestoreInstance(appCtx)
                db.collection(COLLECTION_DAILY).document(today).set(
                    mapOf(
                        "dateKey" to today,
                        "newSignups" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                        "updatedAtMillis" to System.currentTimeMillis()
                    ),
                    SetOptions.merge()
                )
                prefs.edit().putBoolean(flagKey, true).apply()
            } catch (t: Throwable) {
                Log.w(TAG, "trackNewSignup warning: ${t.message}")
            }
        }
    }

    /**
     * Increments `analytics_daily/{yyyy-MM-dd}.crashCount` safely (best-effort).
     */
    fun trackCrashEvent(context: Context) {
        if (currentUid().isBlank()) return
        val appCtx = context.applicationContext ?: context
        runCatching {
            if (!SamajApplication.ensureFirebaseInitialized(appCtx)) return
            val today = todayDateKey()
            val db = FirebaseSamajRepository.getFirestoreInstance(appCtx)
            db.collection(COLLECTION_DAILY).document(today).set(
                mapOf(
                    "dateKey" to today,
                    "crashCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                    "updatedAtMillis" to System.currentTimeMillis()
                ),
                SetOptions.merge()
            )
        }.onFailure { t ->
            Log.w(TAG, "trackCrashEvent skipped: ${t.message}")
        }
    }

    /**
     * Lightweight batched impression tracking for Banner, Interstitial, and Native ads.
     * Flushes after a short delay (or immediately for Interstitials) to minimize Firestore writes.
     */
    fun trackAdImpression(context: Context, adType: AdType) {
        if (currentUid().isBlank()) return
        val appCtx = context.applicationContext ?: context
        when (adType) {
            AdType.BANNER -> pendingBanner.incrementAndGet()
            AdType.INTERSTITIAL -> pendingInterstitial.incrementAndGet()
            AdType.NATIVE -> pendingNative.incrementAndGet()
        }

        if (adType == AdType.INTERSTITIAL) {
            scope.launch { flushAdImpressionsNow(appCtx) }
            return
        }

        if (isFlushScheduled.compareAndSet(false, true)) {
            scope.launch {
                try {
                    delay(FLUSH_DELAY_MS)
                    flushAdImpressionsNow(appCtx)
                } finally {
                    isFlushScheduled.set(false)
                }
            }
        }
    }

    private fun flushAdImpressionsNow(context: Context) {
        val banner = pendingBanner.getAndSet(0L)
        val interstitial = pendingInterstitial.getAndSet(0L)
        val native = pendingNative.getAndSet(0L)
        if (banner == 0L && interstitial == 0L && native == 0L) return

        try {
            if (currentUid().isBlank() || !SamajApplication.ensureFirebaseInitialized(context)) {
                return
            }
            val total = banner + interstitial + native
            val today = todayDateKey()
            val payload = hashMapOf<String, Any>(
                "dateKey" to today,
                "totalImpressions" to FieldValue.increment(total),
                "updatedAt" to FieldValue.serverTimestamp(),
                "updatedAtMillis" to System.currentTimeMillis()
            )
            if (banner > 0L) payload["bannerImpressions"] = FieldValue.increment(banner)
            if (interstitial > 0L) payload["interstitialImpressions"] = FieldValue.increment(interstitial)
            if (native > 0L) payload["nativeImpressions"] = FieldValue.increment(native)

            val db = FirebaseSamajRepository.getFirestoreInstance(context)
            db.collection(COLLECTION_DAILY).document(today).set(payload, SetOptions.merge())
                .addOnSuccessListener {
                    _impressionsFlushedNonce.value = System.currentTimeMillis()
                }
                .addOnFailureListener { err ->
                    Log.w(TAG, "flushAdImpressionsNow skipped: ${err.message}")
                }
        } catch (t: Throwable) {
            Log.w(TAG, "flushAdImpressionsNow warning: ${t.message}")
        }
    }
}
