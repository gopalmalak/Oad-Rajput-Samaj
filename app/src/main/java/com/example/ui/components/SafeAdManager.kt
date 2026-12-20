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

    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var cachedInterstitialAd: InterstitialAd? = null

    private val appSessionStartMs: Long = System.currentTimeMillis()

    @Volatile
    private var lastInterstitialShownAtMs: Long = 0L

    @Volatile
    var isBioDataGateBlocked: Boolean = false

    private val _remoteConfigFlow = MutableStateFlow(RemoteAdControlConfig())
    val remoteConfigFlow: StateFlow<RemoteAdControlConfig> = _remoteConfigFlow.asStateFlow()

    private val _circuitStatusesFlow = MutableStateFlow<List<AdCircuitBreakerStatus>>(emptyList())
    val circuitStatusesFlow: StateFlow<List<AdCircuitBreakerStatus>> = _circuitStatusesFlow.asStateFlow()

    fun getRemoteConfig(): RemoteAdControlConfig = _remoteConfigFlow.value

    /**
     * Applies remote config fetched from Firestore `admin_config/ad_control` in real time.
     * Ignores blank/malformed ad unit IDs safely and triggers circuit-breaker reset when nonce advances.
     */
    fun applyRemoteConfig(context: Context, config: RemoteAdControlConfig) {
        val appContext = context.applicationContext ?: context
        val previous = _remoteConfigFlow.value
        _remoteConfigFlow.value = config
        AdConfig.updateRemoteAdUnitIds(
            bannerId = config.bannerAdUnitId,
            interstitialId = config.interstitialAdUnitId,
            nativeId = config.nativeAdUnitId
        )

        if (!config.masterAdsEnabled || !config.interstitialEnabled) {
            cachedInterstitialAd = null
        } else if (previous.interstitialAdUnitId != config.interstitialAdUnitId) {
            cachedInterstitialAd = null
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
            if (!isInitialized.get()) {
                initializeSdk(appContext)
            } else if (cachedInterstitialAd == null) {
                preloadInterstitial(appContext)
            }
        }
    }

    /**
     * Central gate for Banner, Interstitial, and Native ads.
     * Automatically recovers a tripped ad type once `autoRecoveryCooldownMinutes` has passed.
     */
    fun isAdTypeAllowed(context: Context, adType: AdType): Boolean {
        if (!AdConfig.ADS_ENABLED || isBioDataGateBlocked) return false
        val config = _remoteConfigFlow.value
        if (!config.isTypeEnabled(adType)) return false

        val appContext = context.applicationContext ?: context
        return runCatching {
            val prefs = appContext.getSharedPreferences(CIRCUIT_PREFS_NAME, Context.MODE_PRIVATE)
            val disabledUntil = prefs.getLong(KEY_DISABLED_UNTIL_PREFIX + adType.key, 0L)
            val now = System.currentTimeMillis()
            if (disabledUntil > 0L) {
                if (now < disabledUntil) {
                    return@runCatching false
                } else {
                    // Cooldown finished -> Auto-recover this ad type safely!
                    prefs.edit()
                        .putInt(KEY_CRASH_COUNT_PREFIX + adType.key, 0)
                        .putLong(KEY_DISABLED_UNTIL_PREFIX + adType.key, 0L)
                        .apply()
                    Log.i(TAG, "Ad circuit breaker auto-recovered for ${adType.key} after cooldown.")
                    CrashLogger.logError(
                        screenName = "SafeAdManager",
                        featureName = "Ads",
                        message = "[${adType.key}] Circuit breaker auto-recovered after cooldown (${config.safeCooldownMinutes()} min).",
                        errorType = "HANDLED"
                    )
                    refreshCircuitStatuses(appContext)
                }
            }
            true
        }.getOrDefault(true)
    }

    fun resolveBannerAdUnitId(explicitId: String? = null): String {
        val remote = _remoteConfigFlow.value.bannerAdUnitId.trim()
        if (AdConfig.isValidAdUnitId(remote)) return remote
        val explicit = explicitId?.trim().orEmpty()
        if (AdConfig.isValidAdUnitId(explicit)) return explicit
        return AdConfig.getBannerAdUnitId()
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
     * Initializes MobileAds once off the critical startup path safely.
     */
    fun initializeSdk(context: Context) {
        val appContext = context.applicationContext ?: context
        refreshCircuitStatuses(appContext)
        if (!AdConfig.ADS_ENABLED || !_remoteConfigFlow.value.masterAdsEnabled) return
        if (!isInitialized.compareAndSet(false, true)) return

        mainHandler.post {
            try {
                MobileAds.initialize(appContext) { status ->
                    Log.d(TAG, "MobileAds initialized successfully: $status")
                    if (isAdTypeAllowed(appContext, AdType.INTERSTITIAL)) {
                        preloadInterstitial(appContext)
                    }
                }
            } catch (t: Throwable) {
                Log.w(TAG, "MobileAds initialization warning: ${t.message}")
                isInitialized.set(false)
                recordAdFailureOrCrash(
                    context = appContext,
                    adType = AdType.BANNER,
                    source = "SafeAdManager.initializeSdk",
                    message = "MobileAds.initialize crashed: ${t.message}",
                    throwable = t,
                    isCrashOrException = true
                )
            }
        }
    }

    /**
     * Preloads InterstitialAd safely with limited retries (max 3) and circuit-breaker checks.
     */
    fun preloadInterstitial(context: Context) {
        val appContext = context.applicationContext ?: return
        if (!isAdTypeAllowed(appContext, AdType.INTERSTITIAL)) {
            cachedInterstitialAd = null
            return
        }
        val adUnitId = resolveInterstitialAdUnitId()
        if (!AdConfig.isValidAdUnitId(adUnitId)) return

        if (cachedInterstitialAd != null || !isLoading.compareAndSet(false, true)) {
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
                            recordAdSuccess(appContext, AdType.INTERSTITIAL)
                            Log.d(TAG, "Interstitial ad loaded successfully.")
                        }

                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                            cachedInterstitialAd = null
                            isLoading.set(false)
                            Log.w(TAG, "Interstitial failed to load (code=${loadAdError.code}): ${loadAdError.message}")

                            // Record non-no-fill / non-network failures against the circuit breaker
                            // (Code 0 = INTERNAL_ERROR, Code 1 = INVALID_REQUEST)
                            if (loadAdError.code == 0 || loadAdError.code == 1) {
                                recordAdFailureOrCrash(
                                    context = appContext,
                                    adType = AdType.INTERSTITIAL,
                                    source = "SafeAdManager.preloadInterstitial",
                                    message = "LoadAdError(${loadAdError.code}): ${loadAdError.message}",
                                    isCrashOrException = false
                                )
                            }

                            val attempts = retryCount.incrementAndGet()
                            if (attempts <= MAX_RETRY_ATTEMPTS && isAdTypeAllowed(appContext, AdType.INTERSTITIAL)) {
                                val backoffDelayMs = (1L shl attempts) * 2000L // 4s, 8s, 16s
                                mainHandler.postDelayed({
                                    preloadInterstitial(appContext)
                                }, backoffDelayMs)
                            } else {
                                Log.w(TAG, "Interstitial load retry stopped (attempts=$attempts).")
                            }
                        }
                    }
                )
            } catch (t: Throwable) {
                cachedInterstitialAd = null
                isLoading.set(false)
                Log.w(TAG, "Interstitial load exception: ${t.message}")
                recordAdFailureOrCrash(
                    context = appContext,
                    adType = AdType.INTERSTITIAL,
                    source = "SafeAdManager.preloadInterstitial",
                    message = "InterstitialAd.load exception: ${t.message}",
                    throwable = t,
                    isCrashOrException = true
                )
            }
        }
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
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdImpression() {
                    com.example.utils.AppAnalyticsTracker.trackAdImpression(appContext, AdType.INTERSTITIAL)
                }

                override fun onAdDismissedFullScreenContent() {
                    triggerCompleteOnce()
                    preloadInterstitial(appContext)
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.w(TAG, "Interstitial failed to show: ${adError.message}")
                    recordAdFailureOrCrash(
                        context = appContext,
                        adType = AdType.INTERSTITIAL,
                        source = "SafeAdManager.showInterstitialAfterReelUpload",
                        message = "AdError(${adError.code}): ${adError.message}",
                        isCrashOrException = false
                    )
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

        val now = System.currentTimeMillis()
        if (now - appSessionStartMs < AdConfig.INITIAL_AD_GRACE_MS) {
            triggerCompleteOnce()
            return
        }

        if (now - lastInterstitialShownAtMs < AdConfig.INTERSTITIAL_COOLDOWN_MS) {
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
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdImpression() {
                    com.example.utils.AppAnalyticsTracker.trackAdImpression(appContext, AdType.INTERSTITIAL)
                }

                override fun onAdDismissedFullScreenContent() {
                    triggerCompleteOnce()
                    preloadInterstitial(appContext)
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.w(TAG, "Interstitial failed to show on transition: ${adError.message}")
                    recordAdFailureOrCrash(
                        context = appContext,
                        adType = AdType.INTERSTITIAL,
                        source = "SafeAdManager.transition:$source",
                        message = "AdError(${adError.code}): ${adError.message}",
                        isCrashOrException = false
                    )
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
