package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.model.AdCircuitBreakerStatus
import com.example.model.AdType
import com.example.model.RemoteAdControlConfig
import com.example.utils.CrashLogger
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.example.SamajApplication
import com.example.data.FirebaseSamajRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * Safe AdMob Manager for Oad Rajput Samaj.
 * - Initializes MobileAds once off the critical startup path with AtomicBoolean & try/catch.
 * - Applies live Remote AdMob Control from Firestore `admin_config/ad_control`.
 * - Enforces a per-ad-type Automatic Ad-Crash Circuit Breaker persisted in SharedPreferences
 *   (`ad_crash_count`, `ad_disabled_until_ms`), logging tripped/crash events to `app_error_logs`
 *   and automatically recovering after `autoRecoveryCooldownMinutes` (or manual admin reset).
 * - Keeps `showInterstitialAfterReelUpload` and `tryShowInterstitialOnTransition` single-shot safe.
 */
object SafeAdManager {
    private const val TAG = "SafeAdManager"
    private const val MAX_RETRY_ATTEMPTS = 3

    private const val CIRCUIT_PREFS_NAME = "samaj_ad_circuit_breaker_prefs"
    private const val KEY_CRASH_COUNT_PREFIX = "ad_crash_count_"
    private const val KEY_DISABLED_UNTIL_PREFIX = "ad_disabled_until_ms_"
    private const val KEY_LAST_RESET_NONCE = "last_circuit_reset_nonce"
    private const val MAX_ERRORS_BEFORE_TRIP = 3
    private const val MAX_EXCEPTIONS_BEFORE_TRIP = 2

    private val isInitialized = AtomicBoolean(false)
    private val isLoading = AtomicBoolean(false)
    private val retryCount = AtomicInteger(0)
    private val isRetryScheduled = AtomicBoolean(false)

    const val AD_FAILURE_COOLDOWN_MS = 60_000L
    const val DEFAULT_PROD_BANNER_FALLBACK_ID = "ca-app-pub-4698236314295289/3477657995"
    private const val RETRY_BACKOFF_MS = AD_FAILURE_COOLDOWN_MS

    private val adUnitLastFailureMs = java.util.concurrent.ConcurrentHashMap<String, Long>()
    private val adUnitInFlight = java.util.concurrent.ConcurrentHashMap<String, Boolean>()

    fun canRequestAd(adUnitId: String): Boolean {
        val key = adUnitId.trim()
        if (key.isEmpty()) return false
        if (adUnitInFlight[key] == true) return false
        val lastFail = adUnitLastFailureMs[key] ?: return true
        return (System.currentTimeMillis() - lastFail) >= AD_FAILURE_COOLDOWN_MS
    }

    fun remainingCooldownMs(adUnitId: String): Long {
        val key = adUnitId.trim()
        val lastFail = adUnitLastFailureMs[key] ?: return 0L
        return (AD_FAILURE_COOLDOWN_MS - (System.currentTimeMillis() - lastFail)).coerceAtLeast(0L)
    }

    fun tryBeginAdRequest(adUnitId: String): Boolean {
        val key = adUnitId.trim()
        if (key.isEmpty()) return false
        if (!canRequestAd(key)) return false
        return adUnitInFlight.putIfAbsent(key, true) == null
    }

    fun markAdRequestSucceeded(adUnitId: String) {
        val key = adUnitId.trim()
        if (key.isEmpty()) return
        adUnitInFlight.remove(key)
        adUnitLastFailureMs.remove(key)
    }

    fun markAdRequestFailed(adUnitId: String) {
        val key = adUnitId.trim()
        if (key.isEmpty()) return
        adUnitInFlight.remove(key)
        adUnitLastFailureMs[key] = System.currentTimeMillis()
    }

    fun recordAdFailureCooldownOnly(adUnitId: String) {
        val key = adUnitId.trim()
        if (key.isEmpty()) return
        adUnitLastFailureMs[key] = System.currentTimeMillis()
    }

    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var cachedInterstitialAd: InterstitialAd? = null

    private val appSessionStartMs: Long = System.currentTimeMillis()

    @Volatile
    private var lastInterstitialShownAtMs: Long = 0L

    private val userClickCount = AtomicInteger(0)

    private val _isBioDataGateBlockedFlow = MutableStateFlow(false)
    val isBioDataGateBlockedFlow: StateFlow<Boolean> = _isBioDataGateBlockedFlow.asStateFlow()

    @Volatile
    var isBioDataGateBlocked: Boolean = false
        set(value) {
            field = value
            _isBioDataGateBlockedFlow.value = value
        }

    private val _isSdkInitializedFlow = MutableStateFlow(false)
    val isSdkInitializedFlow: StateFlow<Boolean> = _isSdkInitializedFlow.asStateFlow()

    private val _remoteConfigFlow = MutableStateFlow(RemoteAdControlConfig())
    val remoteConfigFlow: StateFlow<RemoteAdControlConfig> = _remoteConfigFlow.asStateFlow()

    private val _circuitStatusesFlow = MutableStateFlow<List<AdCircuitBreakerStatus>>(emptyList())
    val circuitStatusesFlow: StateFlow<List<AdCircuitBreakerStatus>> = _circuitStatusesFlow.asStateFlow()

    private val _bannerReloadNonceFlow = MutableStateFlow(0L)
    val bannerReloadNonceFlow: StateFlow<Long> = _bannerReloadNonceFlow.asStateFlow()

    private val _nativeReloadNonceFlow = MutableStateFlow(0L)
    val nativeReloadNonceFlow: StateFlow<Long> = _nativeReloadNonceFlow.asStateFlow()

    private val _bannerLastErrorFlow = MutableStateFlow<String?>(null)
    val bannerLastErrorFlow: StateFlow<String?> = _bannerLastErrorFlow.asStateFlow()

    private val _interstitialLastErrorFlow = MutableStateFlow<String?>(null)
    val interstitialLastErrorFlow: StateFlow<String?> = _interstitialLastErrorFlow.asStateFlow()

    private val _nativeLastErrorFlow = MutableStateFlow<String?>(null)
    val nativeLastErrorFlow: StateFlow<String?> = _nativeLastErrorFlow.asStateFlow()

    fun isInventoryOrReviewNotice(message: String?): Boolean {
        if (message.isNullOrBlank()) return false
        val lower = message.lowercase()
        return lower.contains("no fill") ||
            lower.contains("no-fill") ||
            lower.contains("code 3") ||
            lower.contains("कोड 3") ||
            lower.contains("403") ||
            lower.contains("forbidden") ||
            lower.contains("inventory") ||
            lower.contains("review pending") ||
            lower.contains("banner fallback active")
    }

    fun clearLastAdLoadError(adType: AdType? = null) {
        when (adType) {
            AdType.BANNER -> _bannerLastErrorFlow.value = null
            AdType.INTERSTITIAL -> _interstitialLastErrorFlow.value = null
            AdType.NATIVE -> _nativeLastErrorFlow.value = null
            null -> {
                _bannerLastErrorFlow.value = null
                _interstitialLastErrorFlow.value = null
                _nativeLastErrorFlow.value = null
            }
        }
    }

    fun recordAdLoadError(adType: AdType, loadAdError: LoadAdError) {
        val rawMsg = "कोड ${loadAdError.code}: ${loadAdError.message}"
        val isNotice = loadAdError.code == AdRequest.ERROR_CODE_NO_FILL || isInventoryOrReviewNotice(rawMsg)
        val statusMsg = if (isNotice) {
            val resolvedUnitId = when (adType) {
                AdType.BANNER -> resolveBannerAdUnitId()
                AdType.INTERSTITIAL -> resolveInterstitialAdUnitId()
                AdType.NATIVE -> resolveNativeAdUnitId()
            }
            if (AdConfig.isValidAdUnitId(resolvedUnitId)) {
                recordAdFailureCooldownOnly(resolvedUnitId)
            }
            if (adType == AdType.NATIVE) {
                "AdMob review/inventory pending — Banner fallback active (कोड ${loadAdError.code})"
            } else {
                "AdMob review/inventory pending — 60s बाद स्वतः पुनः प्रयास होगा (कोड ${loadAdError.code})"
            }
        } else {
            rawMsg
        }
        when (adType) {
            AdType.BANNER -> _bannerLastErrorFlow.value = statusMsg
            AdType.INTERSTITIAL -> _interstitialLastErrorFlow.value = statusMsg
            AdType.NATIVE -> _nativeLastErrorFlow.value = statusMsg
        }
    }

    fun getRemoteConfig(): RemoteAdControlConfig = _remoteConfigFlow.value

    fun markSdkInitializedExternally() {
        isInitialized.set(true)
        _isSdkInitializedFlow.value = true
    }

    /**
     * Clears any legacy local circuit-breaker lockout flags persisted by older app versions
     * so devices that were stuck with ads hidden immediately recover.
     */
    fun clearStaleCircuitBreakerFlags(context: Context) {
        val appContext = context.applicationContext ?: context
        runCatching {
            val prefs = appContext.getSharedPreferences(CIRCUIT_PREFS_NAME, Context.MODE_PRIVATE)
            val editor = prefs.edit()
            AdType.entries.forEach { t ->
                editor.putInt(KEY_CRASH_COUNT_PREFIX + t.key, 0)
                editor.putLong(KEY_DISABLED_UNTIL_PREFIX + t.key, 0L)
            }
            editor.apply()
            refreshCircuitStatuses(appContext)
        }
    }

    fun recordUserClick(): Int = userClickCount.incrementAndGet()

    fun getCurrentClickCount(): Int = userClickCount.get()

    fun getSecondsSinceLastInterstitial(): Long {
        val base = if (lastInterstitialShownAtMs == 0L) appSessionStartMs else lastInterstitialShownAtMs
        return ((System.currentTimeMillis() - base).coerceAtLeast(0L)) / 1000L
    }

    /**
     * Applies remote config fetched from Firestore `admin_config/ad_control` in real time.
     * Ignores blank/malformed ad unit IDs safely and reloads Interstitial immediately when toggled ON.
     */
    fun applyRemoteConfig(context: Context, config: RemoteAdControlConfig) {
        val appContext = context.applicationContext ?: context
        AdConfig.ensureResourcesLoaded(appContext)
        val previous = _remoteConfigFlow.value
        _remoteConfigFlow.value = config
        AdConfig.updateRemoteAdUnitIds(
            bannerId = config.bannerAdUnitId,
            interstitialId = config.interstitialAdUnitId,
            nativeId = config.nativeAdUnitId
        )

        if (!config.masterAdsEnabled || !config.interstitialEnabled) {
            cachedInterstitialAd = null
            isLoading.set(false)
            isRetryScheduled.set(false)
            AdMobInterstitialManager.clearCachedAd()
        } else if (previous.interstitialAdUnitId != config.interstitialAdUnitId) {
            cachedInterstitialAd = null
            isRetryScheduled.set(false)
            AdMobInterstitialManager.clearCachedAd()
        }

        // Check remote circuit breaker reset nonce from Super Admin
        runCatching {
            val prefs = appContext.getSharedPreferences(CIRCUIT_PREFS_NAME, Context.MODE_PRIVATE)
            val lastResetNonce = prefs.getLong(KEY_LAST_RESET_NONCE, 0L)
            if (config.circuitResetNonce > lastResetNonce) {
                prefs.edit().putLong(KEY_LAST_RESET_NONCE, config.circuitResetNonce).apply()
                resetCircuitBreaker(appContext, adType = null)
            }
        }

        refreshCircuitStatuses(appContext)

        if (config.masterAdsEnabled && config.interstitialEnabled && isAdTypeAllowed(appContext, AdType.INTERSTITIAL)) {
            if (!_isSdkInitializedFlow.value) {
                initializeSdk(appContext)
            } else {
                if (cachedInterstitialAd == null) {
                    retryCount.set(0)
                    preloadInterstitial(appContext)
                }
                AdMobInterstitialManager.preloadIfConfigured(appContext)
            }
        }
    }

    /**
     * Central gate for Banner, Interstitial, and Native ads.
     * Never permanently hides ads because of stale local SharedPreferences or normal load errors.
     */
    fun isAdTypeAllowed(context: Context, adType: AdType): Boolean {
        if (!AdConfig.ADS_ENABLED || isBioDataGateBlocked) return false
        return _remoteConfigFlow.value.isTypeEnabled(adType)
    }

    fun resolveBannerAdUnitId(explicitId: String? = null): String {
        val remote = _remoteConfigFlow.value.bannerAdUnitId.trim()
        if (AdConfig.isValidAdUnitId(remote)) return remote
        val explicit = explicitId?.trim().orEmpty()
        if (AdConfig.isValidAdUnitId(explicit)) return explicit
        return AdConfig.getBannerAdUnitId()
    }

    fun resolveFallbackBannerAdUnitId(): String {
        val resolved = resolveBannerAdUnitId()
        return if (AdConfig.isValidAdUnitId(resolved)) resolved else DEFAULT_PROD_BANNER_FALLBACK_ID
    }

    fun resolveInterstitialAdUnitId(): String {
        val remote = _remoteConfigFlow.value.interstitialAdUnitId.trim()
        if (AdConfig.isValidAdUnitId(remote)) return remote
        return AdConfig.getInterstitialAdUnitId()
    }

    fun resolveNativeAdUnitId(explicitId: String? = null): String {
        val remote = _remoteConfigFlow.value.nativeAdUnitId.trim()
        if (AdConfig.isValidAdUnitId(remote)) return remote
        val explicit = explicitId?.trim().orEmpty()
        if (AdConfig.isValidAdUnitId(explicit)) return explicit
        return AdConfig.getNativeAdUnitId()
    }

    fun recordAdSuccess(context: Context, adType: AdType) {
        val appContext = context.applicationContext ?: context
        when (adType) {
            AdType.BANNER -> _bannerLastErrorFlow.value = null
            AdType.INTERSTITIAL -> _interstitialLastErrorFlow.value = null
            AdType.NATIVE -> _nativeLastErrorFlow.value = null
        }
        runCatching {
            val prefs = appContext.getSharedPreferences(CIRCUIT_PREFS_NAME, Context.MODE_PRIVATE)
            val currentCount = prefs.getInt(KEY_CRASH_COUNT_PREFIX + adType.key, 0)
            if (currentCount > 0) {
                prefs.edit()
                    .putInt(KEY_CRASH_COUNT_PREFIX + adType.key, 0)
                    .putLong(KEY_DISABLED_UNTIL_PREFIX + adType.key, 0L)
                    .apply()
                refreshCircuitStatuses(appContext)
            }
        }
    }

    /**
     * Atomically increments Firestore impression counters (`bannerImpressions`,
     * `interstitialImpressions`, `nativeImpressions`, and `totalImpressions`) using
     * `FieldValue.increment(1)` inside `onAdImpression()`. Wrapped in `try/catch` so
     * analytics never disrupt ad playback.
     */
    fun recordAdImpression(context: Context, adType: AdType) {
        try {
            val appContext = context.applicationContext ?: context
            if (!SamajApplication.ensureFirebaseInitialized(appContext)) return
            val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull().orEmpty()
            if (uid.isBlank()) return

            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val typeField = when (adType) {
                AdType.BANNER -> "bannerImpressions"
                AdType.INTERSTITIAL -> "interstitialImpressions"
                AdType.NATIVE -> "nativeImpressions"
            }
            val payload = hashMapOf<String, Any>(
                "dateKey" to today,
                typeField to FieldValue.increment(1L),
                "totalImpressions" to FieldValue.increment(1L),
                "updatedAt" to FieldValue.serverTimestamp(),
                "updatedAtMillis" to System.currentTimeMillis()
            )
            val db = FirebaseSamajRepository.getFirestoreInstance(appContext)
            db.collection("analytics_daily")
                .document(today)
                .set(payload, SetOptions.merge())
                .addOnFailureListener { e ->
                    Log.w(TAG, "Ad impression increment warning (${adType.key}): ${e.message}")
                }
        } catch (t: Throwable) {
            Log.w(TAG, "recordAdImpression exception (${adType.key}): ${t.message}")
        }
    }

    fun recordAdFailureOrCrash(
        context: Context,
        adType: AdType,
        source: String,
        message: String,
        throwable: Throwable? = null,
        isCrashOrException: Boolean = false
    ) {
        val appContext = context.applicationContext ?: context
        val config = _remoteConfigFlow.value
        runCatching {
            val prefs = appContext.getSharedPreferences(CIRCUIT_PREFS_NAME, Context.MODE_PRIVATE)
            val countKey = KEY_CRASH_COUNT_PREFIX + adType.key
            val disabledKey = KEY_DISABLED_UNTIL_PREFIX + adType.key
            val nextCount = prefs.getInt(countKey, 0) + 1
            val threshold = if (isCrashOrException) MAX_EXCEPTIONS_BEFORE_TRIP else MAX_ERRORS_BEFORE_TRIP
            val now = System.currentTimeMillis()
            val editor = prefs.edit().putInt(countKey, nextCount)
            var trippedNow = false

            if (nextCount >= threshold) {
                val cooldownMs = config.safeCooldownMinutes() * 60_000L
                val disabledUntil = now + cooldownMs
                editor.putLong(disabledKey, disabledUntil)
                trippedNow = true
                if (adType == AdType.INTERSTITIAL) {
                    cachedInterstitialAd = null
                }
            }
            editor.apply()
            refreshCircuitStatuses(appContext)

            val logPrefix = if (trippedNow) "CIRCUIT TRIPPED (${config.safeCooldownMinutes()}m cooldown)" else "Ad error #$nextCount"
            CrashLogger.logError(
                screenName = source,
                featureName = "Ads",
                message = "[${adType.key}] $logPrefix: $message",
                throwable = throwable,
                errorType = "HANDLED"
            )
            if (trippedNow) {
                Log.w(TAG, "Circuit breaker tripped for ${adType.key} (count=$nextCount). Disabled for ${config.safeCooldownMinutes()}m.")
            }
        }.onFailure { t ->
            Log.w(TAG, "Circuit breaker recording warning: ${t.message}")
        }
    }

    fun resetCircuitBreaker(context: Context, adType: AdType? = null) {
        val appContext = context.applicationContext ?: context
        runCatching {
            val prefs = appContext.getSharedPreferences(CIRCUIT_PREFS_NAME, Context.MODE_PRIVATE)
            val editor = prefs.edit()
            val targets = if (adType != null) listOf(adType) else AdType.entries
            targets.forEach { t ->
                editor.putInt(KEY_CRASH_COUNT_PREFIX + t.key, 0)
                editor.putLong(KEY_DISABLED_UNTIL_PREFIX + t.key, 0L)
            }
            editor.apply()
            retryCount.set(0)
            clearLastAdLoadError(adType)
            refreshCircuitStatuses(appContext)

            // Safely test-load Interstitial when reset
            if ((adType == null || adType == AdType.INTERSTITIAL) &&
                _remoteConfigFlow.value.masterAdsEnabled &&
                _remoteConfigFlow.value.interstitialEnabled
            ) {
                if (!isInitialized.get()) {
                    initializeSdk(appContext)
                } else {
                    preloadInterstitial(appContext)
                }
            }
        }
    }

    /**
     * Clears all local circuit-breaker flags and retry states, forces mounted Banner and Native
     * ads to run a fresh `loadAd()`, immediately test-loads Interstitial + Native ads, and reports
     * the exact result in Hindi via [onStatusToast].
     */
    fun resetAllAndTestLoadAds(
        context: Context,
        onStatusToast: ((String) -> Unit)? = null
    ) {
        val appContext = context.applicationContext ?: context
        runCatching {
            val prefs = appContext.getSharedPreferences(CIRCUIT_PREFS_NAME, Context.MODE_PRIVATE)
            val editor = prefs.edit()
            AdType.entries.forEach { t ->
                editor.putInt(KEY_CRASH_COUNT_PREFIX + t.key, 0)
                editor.putLong(KEY_DISABLED_UNTIL_PREFIX + t.key, 0L)
            }
            editor.apply()
        }
        retryCount.set(0)
        isRetryScheduled.set(false)
        isLoading.set(false)
        cachedInterstitialAd = null
        userClickCount.set(0)
        lastInterstitialShownAtMs = 0L
        AdMobInterstitialManager.clearCachedAd()
        clearLastAdLoadError(null)
        refreshCircuitStatuses(appContext)

        val reloadNow = System.currentTimeMillis()
        _bannerReloadNonceFlow.value = reloadNow
        _nativeReloadNonceFlow.value = reloadNow

        val config = _remoteConfigFlow.value
        if (!config.masterAdsEnabled) {
            onStatusToast?.invoke("ℹ️ Master Ads बंद है। कृपया विज्ञापन देखने के लिए पहले Master Ads चालू करें।")
            return
        }

        if (!_isSdkInitializedFlow.value && !AdMobConfig.isSdkInitialized.value) {
            initializeSdk(appContext)
            onStatusToast?.invoke("🔄 सर्किट ब्रेकर रीसेट हुए! AdMob SDK शुरू कर विज्ञापन लोड किए जा रहे हैं...")
            return
        }

        val interId = resolveInterstitialAdUnitId()
        if (!config.interstitialEnabled || !AdConfig.isValidAdUnitId(interId)) {
            onStatusToast?.invoke("🔄 Banner व Native विज्ञापन रीसेट कर फिर से लोड किए जा रहे हैं।")
            return
        }

        val cooldownLeftMs = remainingCooldownMs(interId)
        if (cooldownLeftMs > 0L) {
            val secLeft = ((cooldownLeftMs + 999L) / 1000L).coerceAtLeast(1L)
            onStatusToast?.invoke("⏳ AdMob कूलडाउन सक्रिय है — कृपया ${secLeft} सेकंड बाद पुनः प्रयास करें (Code 1 सुरक्षा)।")
            scheduleInterstitialRetry(appContext, interId)
            return
        }

        if (!tryBeginAdRequest(interId)) {
            onStatusToast?.invoke("⏳ विज्ञापन पहले से लोड हो रहा है, कृपया प्रतीक्षा करें...")
            return
        }

        mainHandler.post {
            try {
                isLoading.set(true)
                InterstitialAd.load(
                    appContext,
                    interId,
                    AdRequest.Builder().build(),
                    object : InterstitialAdLoadCallback() {
                        override fun onAdLoaded(interstitialAd: InterstitialAd) {
                            cachedInterstitialAd = interstitialAd
                            isLoading.set(false)
                            retryCount.set(0)
                            isRetryScheduled.set(false)
                            markAdRequestSucceeded(interId)
                            recordAdSuccess(appContext, AdType.INTERSTITIAL)
                            AdMobInterstitialManager.preloadIfConfigured(appContext)
                            onStatusToast?.invoke("✅ विज्ञापन सफलतापूर्वक टेस्ट-लोड हो गया! (Banner, Interstitial, Native सक्रिय)")
                        }

                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                            cachedInterstitialAd = null
                            isLoading.set(false)
                            markAdRequestFailed(interId)
                            recordAdLoadError(AdType.INTERSTITIAL, loadAdError)
                            val rawErr = "कोड ${loadAdError.code}: ${loadAdError.message}"
                            val isInventoryNotice = loadAdError.code == AdRequest.ERROR_CODE_NO_FILL ||
                                isInventoryOrReviewNotice(rawErr)
                            if (isInventoryNotice) {
                                onStatusToast?.invoke("ℹ️ AdMob review/inventory pending — Banner fallback active (60 सेकंड बाद पुनः प्रयास होगा)")
                            } else {
                                val reason = when (loadAdError.code) {
                                    AdRequest.ERROR_CODE_NETWORK_ERROR -> "नेटवर्क त्रुटि (कोड ${loadAdError.code})"
                                    AdRequest.ERROR_CODE_INTERNAL_ERROR -> "Internal/Throttle (कोड ${loadAdError.code})"
                                    else -> rawErr
                                }
                                onStatusToast?.invoke("⚠️ टेस्ट-लोड विफल — $reason (60 सेकंड बाद पुनः प्रयास होगा)")
                            }
                            scheduleInterstitialRetry(appContext, interId)
                        }
                    }
                )
            } catch (t: Throwable) {
                cachedInterstitialAd = null
                isLoading.set(false)
                markAdRequestFailed(interId)
                onStatusToast?.invoke("⚠️ टेस्ट-लोड त्रुटि: ${t.message}")
                scheduleInterstitialRetry(appContext, interId)
            }
        }
    }

    fun getCircuitBreakerStatuses(context: Context): List<AdCircuitBreakerStatus> {
        val appContext = context.applicationContext ?: context
        val prefs = runCatching {
            appContext.getSharedPreferences(CIRCUIT_PREFS_NAME, Context.MODE_PRIVATE)
        }.getOrNull() ?: return AdType.entries.map {
            AdCircuitBreakerStatus(it, 0, 0L, false, 0)
        }
        val now = System.currentTimeMillis()
        return AdType.entries.map { type ->
            val count = prefs.getInt(KEY_CRASH_COUNT_PREFIX + type.key, 0)
            val until = prefs.getLong(KEY_DISABLED_UNTIL_PREFIX + type.key, 0L)
            val disabledNow = until > now
            val remainingMin = if (disabledNow) ((until - now + 59_999L) / 60_000L).toInt() else 0
            AdCircuitBreakerStatus(
                adType = type,
                crashCount = count,
                disabledUntilMs = until,
                isDisabledNow = disabledNow,
                remainingMinutes = remainingMin
            )
        }
    }

    fun refreshCircuitStatuses(context: Context) {
        _circuitStatusesFlow.value = getCircuitBreakerStatuses(context)
    }

    /**
     * Initializes MobileAds once reliably at startup inside try/catch.
     * Pre-creates WebView cache directories so ads load consistently across devices.
     */
    fun initializeSdk(context: Context) {
        val appContext = context.applicationContext ?: context
        AdConfig.ensureResourcesLoaded(appContext)
        AdConfigManager.startListening(appContext)
        refreshCircuitStatuses(appContext)
        if (!AdConfig.ADS_ENABLED) return
        if (AdMobConfig.isSdkInitialized.value) {
            markSdkInitializedExternally()
            return
        }
        if (_isSdkInitializedFlow.value) return
        if (!isInitialized.compareAndSet(false, true)) return

        mainHandler.post {
            try {
                AdMobConfig.prepareWebViewCacheDirectories(appContext)
                MobileAds.initialize(appContext) { status ->
                    Log.d(TAG, "MobileAds initialized successfully: $status")
                    _isSdkInitializedFlow.value = true
                    AdMobConfig.markSdkInitializedExternally()
                    if (isAdTypeAllowed(appContext, AdType.INTERSTITIAL)) {
                        preloadInterstitial(appContext)
                    }
                }
            } catch (t: Throwable) {
                Log.w(TAG, "MobileAds initialization warning: ${t.message}")
                isInitialized.set(false)
                _isSdkInitializedFlow.value = false
                CrashLogger.logError(
                    screenName = "SafeAdManager.initializeSdk",
                    featureName = "Ads",
                    message = "MobileAds.initialize warning: ${t.message}",
                    throwable = t,
                    errorType = "HANDLED"
                )
            }
        }
    }

    /**
     * Preloads InterstitialAd safely with clean 30s backoff retries on load errors.
     * Never permanently disables ads when no-fill or network errors occur.
     */
    fun preloadInterstitial(context: Context) {
        val appContext = context.applicationContext ?: return
        AdConfig.ensureResourcesLoaded(appContext)
        if (!isAdTypeAllowed(appContext, AdType.INTERSTITIAL)) {
            cachedInterstitialAd = null
            isLoading.set(false)
            return
        }
        if (!_isSdkInitializedFlow.value) {
            initializeSdk(appContext)
            return
        }
        val adUnitId = resolveInterstitialAdUnitId()
        if (!AdConfig.isValidAdUnitId(adUnitId)) return

        if (cachedInterstitialAd != null) return

        val cooldownLeft = remainingCooldownMs(adUnitId)
        if (cooldownLeft > 0L) {
            scheduleInterstitialRetry(appContext, adUnitId)
            return
        }

        if (!isLoading.compareAndSet(false, true)) {
            return
        }
        if (!tryBeginAdRequest(adUnitId)) {
            isLoading.set(false)
            return
        }

        mainHandler.post {
            try {
                val adRequest = AdRequest.Builder().build()
                InterstitialAd.load(
                    appContext,
                    adUnitId,
                    adRequest,
                    object : InterstitialAdLoadCallback() {
                        override fun onAdLoaded(interstitialAd: InterstitialAd) {
                            cachedInterstitialAd = interstitialAd
                            isLoading.set(false)
                            retryCount.set(0)
                            isRetryScheduled.set(false)
                            markAdRequestSucceeded(adUnitId)
                            recordAdSuccess(appContext, AdType.INTERSTITIAL)
                            Log.d(TAG, "Interstitial ad loaded successfully.")
                        }

                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                            cachedInterstitialAd = null
                            isLoading.set(false)
                            markAdRequestFailed(adUnitId)
                            recordAdLoadError(AdType.INTERSTITIAL, loadAdError)
                            Log.w(TAG, "Interstitial failed to load (code=${loadAdError.code}): ${loadAdError.message}")
                            scheduleInterstitialRetry(appContext, adUnitId)
                        }
                    }
                )
            } catch (t: Throwable) {
                cachedInterstitialAd = null
                isLoading.set(false)
                markAdRequestFailed(adUnitId)
                Log.w(TAG, "Interstitial load exception: ${t.message}")
                CrashLogger.logError(
                    screenName = "SafeAdManager.preloadInterstitial",
                    featureName = "Ads",
                    message = "InterstitialAd.load exception: ${t.message}",
                    throwable = t,
                    errorType = "HANDLED"
                )
                scheduleInterstitialRetry(appContext, adUnitId)
            }
        }
    }

    private fun scheduleInterstitialRetry(appContext: Context, adUnitId: String = resolveInterstitialAdUnitId()) {
        if (!isAdTypeAllowed(appContext, AdType.INTERSTITIAL)) return
        if (!isRetryScheduled.compareAndSet(false, true)) return
        retryCount.incrementAndGet()
        val delayMs = maxOf(RETRY_BACKOFF_MS, remainingCooldownMs(adUnitId))
        mainHandler.postDelayed({
            isRetryScheduled.set(false)
            if (isAdTypeAllowed(appContext, AdType.INTERSTITIAL) && cachedInterstitialAd == null) {
                preloadInterstitial(appContext)
            }
        }, delayMs)
    }

    /**
     * Shows interstitial ad after reel upload if ready; otherwise or on close/error,
     * ensures [onComplete] runs exactly once via AtomicBoolean. Non-blocking when offline.
     */
    fun showInterstitialAfterReelUpload(activity: Activity?, onComplete: () -> Unit) {
        val completedFlag = AtomicBoolean(false)
        val triggerCompleteOnce = {
            if (completedFlag.compareAndSet(false, true)) {
                runCatching { onComplete() }
            }
        }

        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            triggerCompleteOnce()
            return
        }

        val appContext = activity.applicationContext
        if (!AdConfig.SHOW_INTERSTITIAL_AFTER_REEL_UPLOAD || !isAdTypeAllowed(appContext, AdType.INTERSTITIAL)) {
            triggerCompleteOnce()
            return
        }

        val ad = cachedInterstitialAd
        cachedInterstitialAd = null // Consume ad instance

        if (ad == null) {
            triggerCompleteOnce()
            preloadInterstitial(appContext)
            return
        }

        try {
            lastInterstitialShownAtMs = System.currentTimeMillis()
            userClickCount.set(0)
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdImpression() {
                    recordAdImpression(appContext, AdType.INTERSTITIAL)
                }

                override fun onAdDismissedFullScreenContent() {
                    triggerCompleteOnce()
                    preloadInterstitial(appContext)
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.w(TAG, "Interstitial failed to show: ${adError.message}")
                    if (adError.code != AdRequest.ERROR_CODE_NO_FILL &&
                        adError.code != AdRequest.ERROR_CODE_NETWORK_ERROR
                    ) {
                        recordAdFailureOrCrash(
                            context = appContext,
                            adType = AdType.INTERSTITIAL,
                            source = "SafeAdManager.showInterstitialAfterReelUpload",
                            message = "AdError(${adError.code}): ${adError.message}",
                            isCrashOrException = false
                        )
                    }
                    triggerCompleteOnce()
                    preloadInterstitial(appContext)
                }
            }
            ad.show(activity)
        } catch (t: Throwable) {
            Log.w(TAG, "Interstitial show exception: ${t.message}")
            recordAdFailureOrCrash(
                context = appContext,
                adType = AdType.INTERSTITIAL,
                source = "SafeAdManager.showInterstitialAfterReelUpload",
                message = "ad.show exception: ${t.message}",
                throwable = t,
                isCrashOrException = true
            )
            triggerCompleteOnce()
            preloadInterstitial(appContext)
        }
    }

    /**
     * Tries to show an interstitial ad on app transition if policy cooldown and initial grace period have passed,
     * excluding Login/OTP, Super Admin, and Blue Tick checkout flows.
     * Ensures [onComplete] runs exactly once via AtomicBoolean.
     */
    fun tryShowInterstitialOnTransition(activity: Activity?, source: String, onComplete: () -> Unit) {
        val completedFlag = AtomicBoolean(false)
        val triggerCompleteOnce = {
            if (completedFlag.compareAndSet(false, true)) {
                runCatching { onComplete() }
            }
        }

        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            triggerCompleteOnce()
            return
        }

        val appContext = activity.applicationContext
        if (!isAdTypeAllowed(appContext, AdType.INTERSTITIAL)) {
            triggerCompleteOnce()
            return
        }

        val lowerSource = source.lowercase()
        if (lowerSource.contains("login") ||
            lowerSource.contains("otp") ||
            lowerSource.contains("admin") ||
            lowerSource.contains("super") ||
            lowerSource.contains("bluetick") ||
            lowerSource.contains("checkout") ||
            lowerSource.contains("subscribe") ||
            lowerSource.contains("payment") ||
            lowerSource.contains("biodata") ||
            lowerSource.contains("gate") ||
            lowerSource.contains("onboarding")
        ) {
            triggerCompleteOnce()
            return
        }

        val clicks = userClickCount.incrementAndGet()
        val remoteConfig = _remoteConfigFlow.value
        val cooldownMs = remoteConfig.safeInterstitialCooldownSeconds() * 1000L
        val clickThreshold = remoteConfig.safeInterstitialClickThreshold()

        val now = System.currentTimeMillis()
        // Allow the FIRST interstitial immediately once click threshold is reached;
        // enforce configured time interval between subsequent interstitials.
        val hasShownBefore = lastInterstitialShownAtMs > 0L
        val cooldownPassed = !hasShownBefore || (now - lastInterstitialShownAtMs) >= cooldownMs

        if (clicks < clickThreshold || !cooldownPassed) {
            triggerCompleteOnce()
            return
        }

        val ad = cachedInterstitialAd
        cachedInterstitialAd = null // Consume ad instance

        if (ad == null) {
            triggerCompleteOnce()
            preloadInterstitial(appContext)
            return
        }

        try {
            lastInterstitialShownAtMs = System.currentTimeMillis()
            userClickCount.set(0)
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdImpression() {
                    recordAdImpression(appContext, AdType.INTERSTITIAL)
                }

                override fun onAdDismissedFullScreenContent() {
                    triggerCompleteOnce()
                    preloadInterstitial(appContext)
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.w(TAG, "Interstitial failed to show on transition: ${adError.message}")
                    if (adError.code != AdRequest.ERROR_CODE_NO_FILL &&
                        adError.code != AdRequest.ERROR_CODE_NETWORK_ERROR
                    ) {
                        recordAdFailureOrCrash(
                            context = appContext,
                            adType = AdType.INTERSTITIAL,
                            source = "SafeAdManager.transition:$source",
                            message = "AdError(${adError.code}): ${adError.message}",
                            isCrashOrException = false
                        )
                    }
                    triggerCompleteOnce()
                    preloadInterstitial(appContext)
                }
            }
            ad.show(activity)
        } catch (t: Throwable) {
            Log.w(TAG, "Interstitial show exception on transition: ${t.message}")
            recordAdFailureOrCrash(
                context = appContext,
                adType = AdType.INTERSTITIAL,
                source = "SafeAdManager.transition:$source",
                message = "ad.show exception: ${t.message}",
                throwable = t,
                isCrashOrException = true
            )
            triggerCompleteOnce()
            preloadInterstitial(appContext)
        }
    }
}
