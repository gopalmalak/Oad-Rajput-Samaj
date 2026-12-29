package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.model.AdCircuitBreakerStatus
import com.example.model.AdNetwork
import com.example.model.AdType
import com.example.model.RemoteAdControlConfig
import com.example.utils.CrashLogger
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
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
    private const val KEY_NO_FILL_COUNT_PREFIX = "ad_no_fill_count_"
    private const val KEY_DISABLED_UNTIL_PREFIX = "ad_disabled_until_ms_"
    private const val KEY_LAST_RESET_NONCE = "last_circuit_reset_nonce"
    private const val MAX_ERRORS_BEFORE_TRIP = 3
    private const val MAX_EXCEPTIONS_BEFORE_TRIP = 2
    const val DEFAULT_CIRCUIT_COOLDOWN_MINUTES = 5
    const val STARTUP_AD_DELAY_MS = 20_000L
    const val MIN_INTERSTITIAL_GAP_SECONDS = 60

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

    private val _isStartupDelayElapsedFlow = MutableStateFlow(false)
    val isStartupDelayElapsedFlow: StateFlow<Boolean> = _isStartupDelayElapsedFlow.asStateFlow()
    private val isStartupTimerScheduled = AtomicBoolean(false)

    fun effectiveStartupDelayMs(): Long {
        val sec = _remoteConfigFlow.value.safeStartupDelaySeconds()
        return sec * 1000L
    }

    fun isStartupDelayElapsed(): Boolean {
        val delayMs = effectiveStartupDelayMs()
        val elapsed = delayMs <= 0L || (System.currentTimeMillis() - appSessionStartMs) >= delayMs
        if (elapsed && !_isStartupDelayElapsedFlow.value) {
            _isStartupDelayElapsedFlow.value = true
        }
        return elapsed
    }

    private fun scheduleStartupDelayGate(appContext: Context) {
        if (isStartupDelayElapsed()) return
        if (!isStartupTimerScheduled.compareAndSet(false, true)) return
        val delayMs = effectiveStartupDelayMs()
        val remaining = (delayMs - (System.currentTimeMillis() - appSessionStartMs)).coerceAtLeast(500L)
        mainHandler.postDelayed({
            _isStartupDelayElapsedFlow.value = true
            refreshCircuitStatuses(appContext)
            if (isAdTypeAllowed(appContext, AdType.INTERSTITIAL) && cachedInterstitialAd == null) {
                preloadInterstitial(appContext)
            }
        }, remaining)
    }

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

    private val _adapterStatusesFlow = MutableStateFlow<Map<String, String>>(
        mapOf(
            AdNetwork.ADMOB.key to "प्रतीक्षित",
            AdNetwork.META.key to "प्रतीक्षित",
            AdNetwork.INMOBI.key to "प्रतीक्षित"
        )
    )
    val adapterStatusesFlow: StateFlow<Map<String, String>> = _adapterStatusesFlow.asStateFlow()

    private val _metaInitialized = AtomicBoolean(false)
    private val _inmobiInitialized = AtomicBoolean(false)

    private fun updateAdapterStatus(network: AdNetwork, status: String) {
        val next = _adapterStatusesFlow.value.toMutableMap()
        next[network.key] = status
        _adapterStatusesFlow.value = next
    }

    fun getOrderedEnabledNetworks(): List<AdNetwork> = _remoteConfigFlow.value.orderedEnabledNetworks()

    fun getNextFallbackNetwork(failedNetwork: AdNetwork, config: RemoteAdControlConfig = _remoteConfigFlow.value): AdNetwork? {
        val enabled = config.orderedEnabledNetworks()
        if (enabled.isEmpty()) return null
        val idx = enabled.indexOf(failedNetwork)
        return if (idx >= 0 && idx + 1 < enabled.size) enabled[idx + 1] else null
    }

    fun getActiveMediationChainLabel(config: RemoteAdControlConfig = _remoteConfigFlow.value): String {
        if (!config.masterAdsEnabled) return "बंद (Master Switch OFF)"
        val enabled = config.orderedEnabledNetworks()
        return if (enabled.isEmpty()) {
            "बंद (सभी नेटवर्क OFF)"
        } else {
            enabled.joinToString(" → ") { it.shortLabel }
        }
    }

    fun buildMediationAdRequest(config: RemoteAdControlConfig = _remoteConfigFlow.value): AdRequest {
        return AdRequest.Builder().apply {
            // Add mediation request metadata safely without crashing if an adapter is toggled off
            runCatching {
                val extras = android.os.Bundle().apply {
                    putBoolean("meta_enabled", config.metaEnabled)
                    putBoolean("inmobi_enabled", config.inmobiEnabled)
                    putBoolean("test_mode", AdConfig.isDebugBuild() || config.testModeEnabled)
                }
                if (config.admobEnabled) {
                    addNetworkExtrasBundle(com.google.ads.mediation.admob.AdMobAdapter::class.java, extras)
                }
            }
        }.build()
    }

    private fun applyDebugTestConfiguration(config: RemoteAdControlConfig) {
        runCatching {
            val isTest = AdConfig.isDebugBuild() || config.testModeEnabled
            val builder = RequestConfiguration.Builder()
            if (isTest) {
                builder.setTestDeviceIds(listOf(AdRequest.DEVICE_ID_EMULATOR))
            } else {
                builder.setTestDeviceIds(emptyList())
            }
            MobileAds.setRequestConfiguration(builder.build())
        }.onFailure { t ->
            Log.w(TAG, "Test configuration guard warning: ${t.message}")
        }
    }

    private fun initializeMediationAdaptersSafely(appContext: Context, config: RemoteAdControlConfig) {
        // 1. Meta Audience Network (Reflection-safe initialization; only when enabled)
        if (!config.masterAdsEnabled || !config.metaEnabled) {
            updateAdapterStatus(AdNetwork.META, "OFF (एडमिन से बंद)")
        } else if (!_metaInitialized.get()) {
            runCatching {
                val audienceClass = Class.forName("com.facebook.ads.AudienceNetworkAds")
                val initMethod = audienceClass.getMethod("initialize", Context::class.java)
                initMethod.invoke(null, appContext)
                _metaInitialized.set(true)
                updateAdapterStatus(AdNetwork.META, "सक्रिय (Bidding Ready)")
            }.onFailure { t ->
                updateAdapterStatus(AdNetwork.META, "स्टैंडबाय (${t.javaClass.simpleName})")
                Log.w(TAG, "Meta Audience Network init warning: ${t.message}")
            }
        }

        // 2. InMobi SDK (Reflection-safe initialization; only when enabled)
        if (!config.masterAdsEnabled || !config.inmobiEnabled) {
            updateAdapterStatus(AdNetwork.INMOBI, "OFF (एडमिन से बंद)")
        } else if (!_inmobiInitialized.get()) {
            runCatching {
                val inMobiClass = Class.forName("com.inmobi.sdk.InMobiSdk")
                val accountId = config.effectiveInMobiAccountId()
                val consent = org.json.JSONObject().apply {
                    put("gdpr_consent_available", true)
                    put("gdpr", "0")
                }
                val initMethod = inMobiClass.getMethod(
                    "init",
                    Context::class.java,
                    String::class.java,
                    org.json.JSONObject::class.java
                )
                initMethod.invoke(null, appContext, accountId, consent)
                _inmobiInitialized.set(true)
                updateAdapterStatus(AdNetwork.INMOBI, "सक्रिय (Bidding + Fallback)")
            }.onFailure { t ->
                // Try newer 4-arg SDK signature with SdkInitializationListener if present
                runCatching {
                    val inMobiClass = Class.forName("com.inmobi.sdk.InMobiSdk")
                    val listenerClass = Class.forName("com.inmobi.sdk.SdkInitializationListener")
                    val initMethod = inMobiClass.getMethod(
                        "init",
                        Context::class.java,
                        String::class.java,
                        org.json.JSONObject::class.java,
                        listenerClass
                    )
                    val consent = org.json.JSONObject().apply {
                        put("gdpr_consent_available", true)
                        put("gdpr", "0")
                    }
                    initMethod.invoke(null, appContext, config.effectiveInMobiAccountId(), consent, null)
                    _inmobiInitialized.set(true)
                    updateAdapterStatus(AdNetwork.INMOBI, "सक्रिय (Bidding + Fallback)")
                }.onFailure { fallbackErr ->
                    updateAdapterStatus(AdNetwork.INMOBI, "स्टैंडबाय (${fallbackErr.javaClass.simpleName})")
                    Log.w(TAG, "InMobi init warning: ${t.message} / ${fallbackErr.message}")
                }
            }
        }
    }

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

    fun isDnsOrOfflineError(errorMsg: String?, errorCode: Int = -1): Boolean {
        val msg = errorMsg.orEmpty()
        return errorCode == 0 ||
            errorCode == AdRequest.ERROR_CODE_INTERNAL_ERROR ||
            msg.contains("Unable to resolve host", ignoreCase = true) ||
            msg.contains("Network is unreachable", ignoreCase = true) ||
            msg.contains("No address associated with hostname", ignoreCase = true)
    }

    fun isDnsOrOfflineNotice(message: String?): Boolean {
        if (message.isNullOrBlank()) return false
        val lower = message.lowercase()
        return lower.contains("unable to resolve host") ||
            lower.contains("code 0") ||
            lower.contains("कोड 0") ||
            lower.contains("नेटवर्क/dns")
    }

    /** जाँचता है कि AdMob त्रुटि कोड 3 (No fill) है या नहीं। */
    fun isNoFillError(loadAdError: LoadAdError): Boolean {
        return loadAdError.code == AdRequest.ERROR_CODE_NO_FILL
    }

    /** जाँचता है कि AdMob त्रुटि कोड 1 (Internal / Too many requests / Rate limit) है या नहीं। */
    fun isInternalOrRateLimitError(loadAdError: LoadAdError): Boolean {
        val msg = loadAdError.message.orEmpty().lowercase()
        return loadAdError.code == 1 ||
            loadAdError.code == AdRequest.ERROR_CODE_INTERNAL_ERROR ||
            msg.contains("too many", ignoreCase = true) ||
            msg.contains("request", ignoreCase = true) ||
            msg.contains("rate limit", ignoreCase = true)
    }

    fun recordAdLoadError(adType: AdType, loadAdError: LoadAdError) {
        val rawMsg = "कोड ${loadAdError.code}: ${loadAdError.message}"
        val isNoFill = isNoFillError(loadAdError)
        val isInternalOrRateLimit = isInternalOrRateLimitError(loadAdError)
        val isDns = isDnsOrOfflineError(loadAdError.message, loadAdError.code)
        val isNotice = isNoFill || isInternalOrRateLimit || isInventoryOrReviewNotice(rawMsg) || isDns
        val statusMsg = when {
            isNoFill -> {
                val resolvedUnitId = when (adType) {
                    AdType.BANNER -> resolveBannerAdUnitId()
                    AdType.INTERSTITIAL -> resolveInterstitialAdUnitId()
                    AdType.NATIVE -> resolveNativeAdUnitId()
                }
                if (AdConfig.isValidAdUnitId(resolvedUnitId)) {
                    recordAdFailureCooldownOnly(resolvedUnitId)
                }
                "No fill (कोड 3) — शांत कूलडाउन सक्रिय, विज्ञापन स्थान छिपाया गया"
            }
            isInternalOrRateLimit -> {
                val resolvedUnitId = when (adType) {
                    AdType.BANNER -> resolveBannerAdUnitId()
                    AdType.INTERSTITIAL -> resolveInterstitialAdUnitId()
                    AdType.NATIVE -> resolveNativeAdUnitId()
                }
                if (AdConfig.isValidAdUnitId(resolvedUnitId)) {
                    recordAdFailureCooldownOnly(resolvedUnitId)
                }
                "Rate limit / Internal error (कोड ${loadAdError.code}) — exponential backoff कूलडाउन सक्रिय"
            }
            isDns -> "नेटवर्क/DNS अस्थायी रूप से धीमा है — इंटरनेट स्थिर होने पर विज्ञापन स्वतः लोड होगा"
            isNotice -> {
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
                    "AdMob review/inventory pending — कूलडाउन के बाद प्रयास होगा (कोड ${loadAdError.code})"
                }
            }
            else -> rawMsg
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
     * Clears only expired or corrupt future circuit-breaker lockout timestamps while preserving
     * valid active cooldowns (e.g., 5-minute cooldown after 3 failures) across app restarts.
     */
    fun clearStaleCircuitBreakerFlags(context: Context) {
        val appContext = context.applicationContext ?: context
        runCatching {
            val prefs = appContext.getSharedPreferences(CIRCUIT_PREFS_NAME, Context.MODE_PRIVATE)
            val now = System.currentTimeMillis()
            val maxValidFuture = now + (24L * 60L * 60L * 1000L)
            val editor = prefs.edit()
            var changed = false
            AdType.entries.forEach { t ->
                val untilKey = KEY_DISABLED_UNTIL_PREFIX + t.key
                val countKey = KEY_CRASH_COUNT_PREFIX + t.key
                val until = prefs.getLong(untilKey, 0L)
                if (until > 0L && (until <= now || until > maxValidFuture)) {
                    editor.putInt(countKey, 0)
                    editor.putLong(untilKey, 0L)
                    changed = true
                }
            }
            if (changed) editor.apply()
            refreshCircuitStatuses(appContext)
        }
    }

    /**
     * Returns true when this ad type is currently locked out by the 3-fail circuit breaker.
     * Automatically clears the lockout flag once the cooldown window elapses.
     */
    fun isCircuitBreakerOpen(context: Context, adType: AdType): Boolean {
        val appContext = context.applicationContext ?: context
        return runCatching {
            val prefs = appContext.getSharedPreferences(CIRCUIT_PREFS_NAME, Context.MODE_PRIVATE)
            val untilKey = KEY_DISABLED_UNTIL_PREFIX + adType.key
            val until = prefs.getLong(untilKey, 0L)
            val now = System.currentTimeMillis()
            if (until <= 0L) return@runCatching false
            if (until > now) return@runCatching true
            // Cooldown elapsed — auto-recover cleanly
            prefs.edit()
                .putInt(KEY_CRASH_COUNT_PREFIX + adType.key, 0)
                .putLong(untilKey, 0L)
                .apply()
            refreshCircuitStatuses(appContext)
            false
        }.getOrDefault(false)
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

        if (!config.masterAdsEnabled) {
            updateAdapterStatus(AdNetwork.ADMOB, "OFF (Master Switch)")
            updateAdapterStatus(AdNetwork.META, "OFF (Master Switch)")
            updateAdapterStatus(AdNetwork.INMOBI, "OFF (Master Switch)")
        } else {
            if (!config.admobEnabled) updateAdapterStatus(AdNetwork.ADMOB, "OFF (एडमिन से बंद)")
            if (!config.metaEnabled) updateAdapterStatus(AdNetwork.META, "OFF (एडमिन से बंद)")
            if (!config.inmobiEnabled) updateAdapterStatus(AdNetwork.INMOBI, "OFF (एडमिन से बंद)")
        }

        if (!config.masterAdsEnabled || !config.interstitialEnabled || !config.isAnyNetworkEnabled()) {
            cachedInterstitialAd = null
            isLoading.set(false)
            isRetryScheduled.set(false)
            AdMobInterstitialManager.clearCachedAd()
        } else if (previous.interstitialAdUnitId != config.interstitialAdUnitId ||
            previous.admobEnabled != config.admobEnabled ||
            previous.metaEnabled != config.metaEnabled ||
            previous.inmobiEnabled != config.inmobiEnabled
        ) {
            cachedInterstitialAd = null
            isRetryScheduled.set(false)
            AdMobInterstitialManager.clearCachedAd()
        }

        applyDebugTestConfiguration(config)
        initializeMediationAdaptersSafely(appContext, config)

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

        if (config.masterAdsEnabled && config.interstitialEnabled && config.isAnyNetworkEnabled() && isAdTypeAllowed(appContext, AdType.INTERSTITIAL)) {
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
     * Enforces Master switch, format switch, enabled network, startup delay, and 3-fail circuit breaker cooldown.
     */
    fun isAdTypeAllowed(context: Context, adType: AdType): Boolean {
        if (!AdConfig.ADS_ENABLED || isBioDataGateBlocked) return false
        if (!_remoteConfigFlow.value.isTypeEnabled(adType)) return false
        if (!isStartupDelayElapsed()) return false
        if (isCircuitBreakerOpen(context, adType)) return false
        return true
    }

    fun isNetworkAllowed(network: AdNetwork): Boolean = _remoteConfigFlow.value.isNetworkEnabled(network)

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
            val currentNoFill = prefs.getInt(KEY_NO_FILL_COUNT_PREFIX + adType.key, 0)
            if (currentCount > 0 || currentNoFill > 0) {
                prefs.edit()
                    .putInt(KEY_CRASH_COUNT_PREFIX + adType.key, 0)
                    .putInt(KEY_NO_FILL_COUNT_PREFIX + adType.key, 0)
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

    /**
     * LoadAdError(3) "No fill" के लिए शांत soft-skip:
     * नेटवर्क में इन्वेंट्री न होने पर शांत कूलडाउन लगाता है बिना सर्किट ब्रेकर ट्रिप किए।
     */
    fun recordNoFillSoftSkip(
        context: Context,
        adType: AdType,
        source: String,
        message: String
    ) {
        val appContext = context.applicationContext ?: context
        val resolvedUnitId = when (adType) {
            AdType.BANNER -> resolveBannerAdUnitId()
            AdType.INTERSTITIAL -> resolveInterstitialAdUnitId()
            AdType.NATIVE -> resolveNativeAdUnitId()
        }
        if (AdConfig.isValidAdUnitId(resolvedUnitId)) {
            recordAdFailureCooldownOnly(resolvedUnitId)
        }
        runCatching {
            val prefs = appContext.getSharedPreferences(CIRCUIT_PREFS_NAME, Context.MODE_PRIVATE)
            val current = prefs.getInt(KEY_NO_FILL_COUNT_PREFIX + adType.key, 0)
            prefs.edit().putInt(KEY_NO_FILL_COUNT_PREFIX + adType.key, current + 1).apply()
            refreshCircuitStatuses(appContext)
        }
        Log.i(TAG, "No-fill (LoadAdError 3) soft-skip for ${adType.key} at $source: $message")
    }

    fun recordAdFailureOrCrash(
        context: Context,
        adType: AdType,
        source: String,
        message: String,
        throwable: Throwable? = null,
        isCrashOrException: Boolean = false,
        isSoftSkipNoFill: Boolean = false
    ) {
        val appContext = context.applicationContext ?: context
        val config = _remoteConfigFlow.value
        runCatching {
            val prefs = appContext.getSharedPreferences(CIRCUIT_PREFS_NAME, Context.MODE_PRIVATE)
            val countKey = if (isSoftSkipNoFill) {
                KEY_NO_FILL_COUNT_PREFIX + adType.key
            } else {
                KEY_CRASH_COUNT_PREFIX + adType.key
            }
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

            if (isSoftSkipNoFill) {
                // No-Fill (कोड 3) सामान्य विज्ञापन स्थिति है — इसे शांत debug लॉग के रूप में ही रखें
                Log.d(
                    TAG,
                    "विज्ञापन No-Fill soft-skip [${adType.key}] #$nextCount (source=$source, cooldown=${if (trippedNow) "${config.safeCooldownMinutes()}m" else "प्रतीक्षा"}): $message"
                )
            } else {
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
                editor.putInt(KEY_NO_FILL_COUNT_PREFIX + t.key, 0)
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
                            if (isNoFillError(loadAdError)) {
                                // कोड 3 (No fill): बिना error badge के शांत soft-skip/cooldown में रखें
                                recordNoFillSoftSkip(
                                    context = appContext,
                                    adType = AdType.INTERSTITIAL,
                                    source = "SafeAdManager.testLoadInterstitial",
                                    message = rawErr
                                )
                                onStatusToast?.invoke("ℹ️ AdMob No-Fill (कोड 3) — शांत कूलडाउन सक्रिय")
                                return
                            }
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
                            if (!isCircuitBreakerOpen(appContext, AdType.INTERSTITIAL)) {
                                scheduleInterstitialRetry(appContext, interId)
                            }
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
            val noFillCount = prefs.getInt(KEY_NO_FILL_COUNT_PREFIX + type.key, 0)
            val until = prefs.getLong(KEY_DISABLED_UNTIL_PREFIX + type.key, 0L)
            val disabledNow = until > now
            val remainingMin = if (disabledNow) ((until - now + 59_999L) / 60_000L).toInt() else 0
            AdCircuitBreakerStatus(
                adType = type,
                crashCount = count,
                disabledUntilMs = until,
                isDisabledNow = disabledNow,
                remainingMinutes = remainingMin,
                noFillSoftSkipCount = noFillCount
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
        scheduleStartupDelayGate(appContext)
        refreshCircuitStatuses(appContext)
        if (!AdConfig.ADS_ENABLED) return
        val config = _remoteConfigFlow.value
        if (!config.isAnyNetworkEnabled()) {
            Log.d(TAG, "Ads disabled by Super Admin remote config — skipping SDK ad initialization.")
            return
        }
        if (AdMobConfig.isSdkInitialized.value) {
            markSdkInitializedExternally()
            initializeMediationAdaptersSafely(appContext, config)
            return
        }
        if (_isSdkInitializedFlow.value) return
        if (!isInitialized.compareAndSet(false, true)) return

        mainHandler.post {
            try {
                AdMobConfig.prepareWebViewCacheDirectories(appContext)
                applyDebugTestConfiguration(config)
                initializeMediationAdaptersSafely(appContext, config)
                MobileAds.initialize(appContext) { status ->
                    Log.d(TAG, "MobileAds mediation initialized: ${status.adapterStatusMap}")
                    val map = status.adapterStatusMap
                    map.forEach { (className, adapterStatus) ->
                        val stateLabel = if (adapterStatus.initializationState.name == "READY") "सक्रिय (READY)" else adapterStatus.initializationState.name
                        when {
                            className.contains("facebook", ignoreCase = true) ||
                                className.contains("meta", ignoreCase = true) -> {
                                updateAdapterStatus(AdNetwork.META, stateLabel)
                            }
                            className.contains("inmobi", ignoreCase = true) -> {
                                updateAdapterStatus(AdNetwork.INMOBI, stateLabel)
                            }
                            className.contains("google", ignoreCase = true) ||
                                className.contains("admob", ignoreCase = true) -> {
                                if (config.admobEnabled) updateAdapterStatus(AdNetwork.ADMOB, stateLabel)
                            }
                        }
                    }
                    if (config.admobEnabled && (_adapterStatusesFlow.value[AdNetwork.ADMOB.key] == "प्रतीक्षित")) {
                        updateAdapterStatus(AdNetwork.ADMOB, "सक्रिय (READY)")
                    }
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
                updateAdapterStatus(AdNetwork.ADMOB, "त्रुटि (${t.javaClass.simpleName})")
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
                val adRequest = buildMediationAdRequest(_remoteConfigFlow.value)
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
                            Log.d(TAG, "Interstitial ad loaded via mediation.")
                        }

                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                            cachedInterstitialAd = null
                            isLoading.set(false)
                            markAdRequestFailed(adUnitId)
                            recordAdLoadError(AdType.INTERSTITIAL, loadAdError)
                            if (isNoFillError(loadAdError)) {
                                // कोड 3 (No fill): बिना गंभीर त्रुटि लॉग और बिना बार-बार retry loop के शांत soft-skip
                                recordNoFillSoftSkip(
                                    context = appContext,
                                    adType = AdType.INTERSTITIAL,
                                    source = "SafeAdManager.preloadInterstitial",
                                    message = "LoadAdError(${loadAdError.code}): ${loadAdError.message}"
                                )
                                return
                            }
                            recordAdFailureOrCrash(
                                context = appContext,
                                adType = AdType.INTERSTITIAL,
                                source = "SafeAdManager.preloadInterstitial",
                                message = "LoadAdError(${loadAdError.code}): ${loadAdError.message}",
                                isCrashOrException = false
                            )
                            val fallback = getNextFallbackNetwork(AdNetwork.ADMOB)
                            val isDns = isDnsOrOfflineError(loadAdError.message, loadAdError.code)
                            Log.w(
                                TAG,
                                "Interstitial failed (code=${loadAdError.code}): ${loadAdError.message}; nextFallback=${fallback?.shortLabel ?: "NONE"}"
                            )
                            if (!isCircuitBreakerOpen(appContext, AdType.INTERSTITIAL)) {
                                scheduleInterstitialRetry(appContext, adUnitId, isDnsError = isDns)
                            }
                        }
                    }
                )
            } catch (t: Throwable) {
                cachedInterstitialAd = null
                isLoading.set(false)
                markAdRequestFailed(adUnitId)
                val isDns = isDnsOrOfflineError(t.message)
                Log.w(TAG, "Interstitial load exception: ${t.message}")
                CrashLogger.logError(
                    screenName = "SafeAdManager.preloadInterstitial",
                    featureName = "Ads",
                    message = "InterstitialAd.load exception: ${t.message}",
                    throwable = t,
                    errorType = "HANDLED"
                )
                scheduleInterstitialRetry(appContext, adUnitId, isDnsError = isDns)
            }
        }
    }

    private fun scheduleInterstitialRetry(appContext: Context, adUnitId: String = resolveInterstitialAdUnitId(), isDnsError: Boolean = false) {
        // कूलडाउन या सर्किट ब्रेकर खुला होने पर बार-बार retry loop न चलाएँ
        if (!isAdTypeAllowed(appContext, AdType.INTERSTITIAL) || isCircuitBreakerOpen(appContext, AdType.INTERSTITIAL)) return
        if (!isRetryScheduled.compareAndSet(false, true)) return
        retryCount.incrementAndGet()
        val backoff = if (isDnsError) 30_000L else RETRY_BACKOFF_MS
        val delayMs = maxOf(backoff, remainingCooldownMs(adUnitId))
        mainHandler.postDelayed({
            isRetryScheduled.set(false)
            if (isAdTypeAllowed(appContext, AdType.INTERSTITIAL) && !isCircuitBreakerOpen(appContext, AdType.INTERSTITIAL) && cachedInterstitialAd == null) {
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
        val minGapMs = _remoteConfigFlow.value.safeInterstitialCooldownSeconds() * 1000L
        if (lastInterstitialShownAtMs > 0L && (System.currentTimeMillis() - lastInterstitialShownAtMs) < minGapMs) {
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
            val previousShownAtMs = lastInterstitialShownAtMs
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
                    // विफल शो पर स्टेल लॉकआउट न रखें
                    lastInterstitialShownAtMs = previousShownAtMs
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
            // विफल शो पर स्टेल लॉकआउट न रखें
            lastInterstitialShownAtMs = 0L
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
        val startupPassed = isStartupDelayElapsed()
        val cooldownPassed = lastInterstitialShownAtMs == 0L || (now - lastInterstitialShownAtMs) >= cooldownMs

        if (!startupPassed || clicks < clickThreshold || !cooldownPassed) {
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
            val previousShownAtMs = lastInterstitialShownAtMs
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
                    // विफल शो पर स्टेल लॉकआउट न रखें
                    lastInterstitialShownAtMs = previousShownAtMs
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
            // विफल शो पर स्टेल लॉकआउट न रखें
            lastInterstitialShownAtMs = 0L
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
