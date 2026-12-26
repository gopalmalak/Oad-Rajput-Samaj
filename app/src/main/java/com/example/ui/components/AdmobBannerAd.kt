package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.system.Os
import android.util.Log
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.TextMutedBrown
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Production Google AdMob Configuration & Crash-Safe Initialization Controller
 * for Oad Rajput Samaj.
 *
 * Public AdMob App ID & Ad Unit IDs are managed in `res/values/strings.xml`
 * (`admob_app_id`, `admob_banner_ad_unit_id`, `admob_secondary_banner_ad_unit_id`,
 * `admob_interstitial_ad_unit_id`).
 * No private or secret API keys are stored in client code.
 */
object AdMobConfig {
    const val IS_TEST_MODE: Boolean = false
    const val APP_ID: String = "ca-app-pub-4698236314295289~8792021865"
    const val BANNER_AD_UNIT_ID: String = "ca-app-pub-4698236314295289/3477657995"
    const val SECONDARY_BANNER_AD_UNIT_ID: String = "ca-app-pub-4698236314295289/3477657995"
    const val PRODUCTION_BANNER_AD_UNIT_ID: String = BANNER_AD_UNIT_ID
    const val INTERSTITIAL_AD_UNIT_ID: String = "ca-app-pub-4698236314295289/6418780987"
    const val NATIVE_AD_UNIT_ID: String = "ca-app-pub-4698236314295289/2550679006"

    private val AD_UNIT_ID_REGEX = Regex("^ca-app-pub-\\d{16}/\\d{10}$")

    val activeBannerAdUnitId: String
        get() = BANNER_AD_UNIT_ID

    private val initStarted = AtomicBoolean(false)
    private val webViewCachePrepared = AtomicBoolean(false)
    private val webViewCacheLock = Any()
    private val _isSdkInitialized = MutableStateFlow(false)
    val isSdkInitialized: StateFlow<Boolean> = _isSdkInitialized.asStateFlow()

    fun markSdkInitializedExternally() {
        initStarted.set(true)
        _isSdkInitialized.value = true
    }

    /**
     * Validates that an AdMob Ad Unit ID matches Google's public `ca-app-pub-<16 digits>/<10 digits>`
     * format and is not blank or a placeholder (`XXXX`/`ZZZZ`/[...]).
     */
    fun isValidAdUnitId(adUnitId: String?): Boolean {
        val candidate = adUnitId?.trim().orEmpty()
        return candidate.isNotEmpty() && AD_UNIT_ID_REGEX.matches(candidate)
    }

    /**
     * Resolves Unit 1 (Primary Banner Ad Unit ID) from `res/values/strings.xml`
     * (`admob_banner_ad_unit_id`), falling back to [BANNER_AD_UNIT_ID].
     */
    fun resolveBannerAdUnitId(context: Context): String {
        val fromResources = runCatching {
            context.getString(R.string.admob_banner_ad_unit_id).trim()
        }.getOrDefault("")
        return when {
            isValidAdUnitId(fromResources) -> fromResources
            isValidAdUnitId(BANNER_AD_UNIT_ID) -> BANNER_AD_UNIT_ID
            else -> ""
        }
    }

    /**
     * Resolves Unit 2 (Secondary Banner Ad Unit ID for Directory / Profile) from
     * `res/values/strings.xml` (`admob_secondary_banner_ad_unit_id`), falling back
     * to [SECONDARY_BANNER_AD_UNIT_ID] or [resolveBannerAdUnitId].
     */
    fun resolveSecondaryBannerAdUnitId(context: Context): String {
        val fromResources = runCatching {
            context.getString(R.string.admob_secondary_banner_ad_unit_id).trim()
        }.getOrDefault("")
        return when {
            isValidAdUnitId(fromResources) -> fromResources
            isValidAdUnitId(SECONDARY_BANNER_AD_UNIT_ID) -> SECONDARY_BANNER_AD_UNIT_ID
            else -> resolveBannerAdUnitId(context)
        }
    }

    /**
     * Resolves Unit 3 (optional Interstitial Ad Unit ID) from `res/values/strings.xml`
     * (`admob_interstitial_ad_unit_id`). Returns empty string when not configured so no
     * invalid or placeholder ad requests are ever attempted.
     */
    fun resolveInterstitialAdUnitId(context: Context): String {
        val fromResources = runCatching {
            context.getString(R.string.admob_interstitial_ad_unit_id).trim()
        }.getOrDefault("")
        return when {
            isValidAdUnitId(fromResources) -> fromResources
            isValidAdUnitId(INTERSTITIAL_AD_UNIT_ID) -> INTERSTITIAL_AD_UNIT_ID
            else -> ""
        }
    }

    /**
     * Resolves Native Ad Unit ID from `res/values/strings.xml` (`admob_native_ad_unit_id`),
     * falling back to [NATIVE_AD_UNIT_ID].
     */
    fun resolveNativeAdUnitId(context: Context): String {
        val fromResources = runCatching {
            context.getString(R.string.admob_native_ad_unit_id).trim()
        }.getOrDefault("")
        return when {
            isValidAdUnitId(fromResources) -> fromResources
            isValidAdUnitId(NATIVE_AD_UNIT_ID) -> NATIVE_AD_UNIT_ID
            else -> ""
        }
    }

    /**
     * Pre-creates Chromium WebView HTTP/Code Cache directories once per process with
     * atomic owner read/write/execute (0700) permissions before MobileAds/mediation SDKs
     * boot WebView, preventing `Simple Cache Backend: cache directory inaccessible right
     * after creation` errors caused by concurrent threads or non-atomic chmod calls.
     */
    fun prepareWebViewCacheDirectories(context: Context) {
        val appContext = context.applicationContext ?: context
        if (webViewCachePrepared.get()) {
            val fastCacheRoot = appContext.cacheDir
            val fastWasmDir = fastCacheRoot?.let {
                File(it, "WebView/Default/HTTP Cache/Code Cache/wasm")
            }
            if (fastWasmDir != null && isDirAccessible(fastWasmDir)) {
                return
            }
        }
        synchronized(webViewCacheLock) {
            try {
                val cacheRoot = appContext.cacheDir ?: run {
                    val dataDir = appContext.applicationInfo?.dataDir
                    if (!dataDir.isNullOrBlank()) File(dataDir, "cache") else null
                }
                if (cacheRoot != null) {
                    val requiredRelativePaths = listOf(
                        "WebView",
                        "WebView/Default",
                        "WebView/Default/HTTP Cache",
                        "WebView/Default/HTTP Cache/Cache_Data",
                        "WebView/Default/HTTP Cache/Code Cache",
                        "WebView/Default/HTTP Cache/Code Cache/js",
                        "WebView/Default/HTTP Cache/Code Cache/wasm"
                    )
                    val leafPaths = setOf(
                        "WebView/Default/HTTP Cache/Cache_Data",
                        "WebView/Default/HTTP Cache/Code Cache/js",
                        "WebView/Default/HTTP Cache/Code Cache/wasm"
                    )
                    var allOk = ensureDirectoryAccessible(cacheRoot, allowRecreate = false)
                    for (relPath in requiredRelativePaths) {
                        val target = File(cacheRoot, relPath)
                        val ok = ensureDirectoryAccessible(target, allowRecreate = relPath in leafPaths)
                        if (!ok) allOk = false
                    }
                    // Guard against empty/truncated Chromium variations seed files
                    val dataDirPath = appContext.applicationInfo?.dataDir
                    if (!dataDirPath.isNullOrBlank()) {
                        val webViewDataDir = File(dataDirPath, "app_webview")
                        if (webViewDataDir.exists() && webViewDataDir.isDirectory) {
                            listOf("variations_seed", "variations_seed_new", "variations_stamp").forEach { seedName ->
                                val seedFile = File(webViewDataDir, seedName)
                                if (seedFile.exists() && seedFile.isFile && seedFile.length() == 0L) {
                                    runCatching { seedFile.delete() }
                                }
                            }
                        }
                    }
                    webViewCachePrepared.set(allOk)
                }
            } catch (t: Throwable) {
                Log.w("AdMobConfig", "WebView cache directory prep warning: ${t.message}")
            }
        }
    }

    private fun isDirAccessible(dir: File): Boolean {
        return try {
            dir.exists() && dir.isDirectory && dir.canRead() && dir.canWrite() && dir.canExecute()
        } catch (_: Throwable) {
            false
        }
    }

    private fun applyOwnerRwx(dir: File) {
        runCatching {
            Os.chmod(dir.absolutePath, 0x1c0) // 0700 (S_IRWXU) atomically
        }.onFailure {
            runCatching { dir.setExecutable(true, true) }
            runCatching { dir.setWritable(true, true) }
            runCatching { dir.setReadable(true, true) }
        }
    }

    private fun ensureDirectoryAccessible(dir: File, allowRecreate: Boolean): Boolean {
        return try {
            if (dir.exists() && !dir.isDirectory) {
                dir.delete()
            }
            if (!dir.exists()) {
                dir.mkdirs()
            }
            if (dir.exists() && dir.isDirectory && !isDirAccessible(dir)) {
                applyOwnerRwx(dir)
            }
            if (!isDirAccessible(dir) && allowRecreate) {
                runCatching { dir.deleteRecursively() }
                runCatching { dir.mkdirs() }
                applyOwnerRwx(dir)
            }
            isDirAccessible(dir)
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * Serialized, one-time MobileAds initialization that prepares WebView cache dirs first,
     * invokes `MobileAds.initialize` on the Android Main Looper (preventing Chromium WebView
     * background-thread initialization races on OEM ROMs), notifies [isSdkInitialized] once
     * ready, and preloads an Interstitial Ad if configured.
     */
    fun initializeSdkSafely(context: Context) {
        val appContext = context.applicationContext ?: context
        AdConfigManager.startListening(appContext)
        if (SafeAdManager.isSdkInitializedFlow.value) {
            markSdkInitializedExternally()
            return
        }
        if (!initStarted.compareAndSet(false, true)) return
        prepareWebViewCacheDirectories(appContext)
        val runInit = Runnable {
            try {
                MobileAds.initialize(appContext) { status ->
                    Log.d("AdMobConfig", "MobileAds initialized: $status")
                    _isSdkInitialized.value = true
                    SafeAdManager.markSdkInitializedExternally()
                    AdMobInterstitialManager.preloadIfConfigured(appContext)
                }
            } catch (t: Throwable) {
                Log.w("AdMobConfig", "MobileAds init warning: ${t.message}")
                initStarted.set(false)
            }
        }
        val mainLooper = runCatching { Looper.getMainLooper() }.getOrNull()
        val myLooper = runCatching { Looper.myLooper() }.getOrNull()
        if (mainLooper != null && myLooper != mainLooper) {
            val posted = runCatching { Handler(mainLooper).post(runInit) }.getOrDefault(false)
            if (!posted) {
                initStarted.set(false)
            }
        } else {
            runInit.run()
        }
    }
}

/**
 * Frequency-capped, crash-safe Google AdMob Interstitial controller.
 *
 * - Silently stays disabled until a valid `admob_interstitial_ad_unit_id` is entered in `strings.xml`.
 * - Enforces a minimum 3-minute cooldown between impressions so navigation stays smooth and respectful.
 * - Never blocks navigation: `onContinue()` always runs immediately if no ad is ready or on error.
 */
object AdMobInterstitialManager {
    private const val MIN_INTERSTITIAL_INTERVAL_MS: Long = 180_000L
    private const val RETRY_BACKOFF_MS: Long = 30_000L

    private val mainHandler: Handler? by lazy {
        runCatching { Looper.getMainLooper() }.getOrNull()?.let { Handler(it) }
    }
    private val isLoading = AtomicBoolean(false)
    private val isRetryScheduled = AtomicBoolean(false)

    @Volatile
    private var loadedInterstitial: InterstitialAd? = null

    @Volatile
    private var lastShownAtMs: Long = 0L

    fun clearCachedAd() {
        runCatching { mainHandler?.removeCallbacksAndMessages(null) }
        runCatching { loadedInterstitial?.fullScreenContentCallback = null }
        loadedInterstitial = null
        isLoading.set(false)
        isRetryScheduled.set(false)
    }

    private fun scheduleRetry(appContext: Context) {
        if (!AdConfigManager.getCurrentConfig().isTypeEnabled(com.example.model.AdType.INTERSTITIAL)) return
        if (!isRetryScheduled.compareAndSet(false, true)) return
        val handler = mainHandler ?: run {
            isRetryScheduled.set(false)
            return
        }
        handler.postDelayed({
            isRetryScheduled.set(false)
            if (AdConfigManager.getCurrentConfig().isTypeEnabled(com.example.model.AdType.INTERSTITIAL) &&
                loadedInterstitial == null
            ) {
                preloadIfConfigured(appContext)
            }
        }, RETRY_BACKOFF_MS)
    }

    fun preloadIfConfigured(context: Context) {
        val appContext = context.applicationContext ?: return
        if (!AdConfigManager.getCurrentConfig().isTypeEnabled(com.example.model.AdType.INTERSTITIAL)) {
            return
        }
        if (!AdMobConfig.isSdkInitialized.value) {
            AdMobConfig.initializeSdkSafely(appContext)
            return
        }
        val remoteId = AdConfigManager.getCurrentConfig().interstitialAdUnitId.trim()
        val adUnitId = if (AdMobConfig.isValidAdUnitId(remoteId)) {
            remoteId
        } else {
            AdMobConfig.resolveInterstitialAdUnitId(appContext)
        }
        if (!AdMobConfig.isValidAdUnitId(adUnitId)) {
            return
        }
        if (loadedInterstitial != null || !isLoading.compareAndSet(false, true)) {
            return
        }
        val handler = mainHandler
        if (handler == null) {
            isLoading.set(false)
            return
        }
        handler.post {
            try {
                InterstitialAd.load(
                    appContext,
                    adUnitId,
                    AdRequest.Builder().build(),
                    object : InterstitialAdLoadCallback() {
                        override fun onAdLoaded(ad: InterstitialAd) {
                            loadedInterstitial = ad
                            isLoading.set(false)
                            isRetryScheduled.set(false)
                        }

                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                            loadedInterstitial = null
                            isLoading.set(false)
                            Log.w(
                                "AdMobInterstitial",
                                "Interstitial failed to load (code=${loadAdError.code}): ${loadAdError.message}"
                            )
                            scheduleRetry(appContext)
                        }
                    }
                )
            } catch (t: Throwable) {
                loadedInterstitial = null
                isLoading.set(false)
                Log.w("AdMobInterstitial", "Interstitial load exception: ${t.message}")
                scheduleRetry(appContext)
            }
        }
    }

    /**
     * Shows a preloaded interstitial ad if ready and outside the cooldown window;
     * otherwise immediately invokes [onContinue] without delaying the user.
     */
    fun showIfReady(activity: Activity?, onContinue: () -> Unit) {
        val ad = loadedInterstitial
        val now = System.currentTimeMillis()
        val config = AdConfigManager.getCurrentConfig()
        val cooldownMs = config.safeInterstitialCooldownSeconds() * 1000L
        val cooldownPassed = lastShownAtMs == 0L || (now - lastShownAtMs) >= cooldownMs
        if (activity == null || activity.isFinishing || activity.isDestroyed ||
            !config.isTypeEnabled(com.example.model.AdType.INTERSTITIAL) ||
            ad == null || !cooldownPassed
        ) {
            onContinue()
            if (activity != null && !activity.isFinishing && !activity.isDestroyed) {
                preloadIfConfigured(activity.applicationContext)
            }
            return
        }

        loadedInterstitial = null
        lastShownAtMs = now
        val appContext = activity.applicationContext
        var continued = false
        val safeContinue = {
            if (!continued) {
                continued = true
                onContinue()
                preloadIfConfigured(appContext)
            }
        }

        try {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdImpression() {
                    SafeAdManager.recordAdImpression(appContext, com.example.model.AdType.INTERSTITIAL)
                }

                override fun onAdDismissedFullScreenContent() {
                    safeContinue()
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.w("AdMobInterstitial", "Interstitial failed to show: ${adError.message}")
                    safeContinue()
                }
            }
            ad.show(activity)
        } catch (t: Throwable) {
            Log.w("AdMobInterstitial", "Interstitial show exception: ${t.message}")
            safeContinue()
        }
    }
}

private fun cleanupAdViewSafely(adView: AdView?) {
    if (adView == null) return
    runCatching {
        adView.adListener = object : AdListener() {}
        adView.pause()
        adView.removeAllViews()
        adView.destroy()
    }
}

/**
 * Clean, crash-safe Google AdMob Adaptive Anchored Banner composable using [AndroidView] and [AdView].
 *
 * - Reads the public Ad Unit ID from `strings.xml` (`admob_banner_ad_unit_id`) unless explicitly overridden.
 * - Uses `key(resolvedAdUnitId)` so switching between Unit 1 and Unit 2 cleanly destroys the old `AdView`
 *   and creates a fresh instance with zero memory leaks.
 * - Separates the ad cleanly from scrollable content and bottom navigation to prevent accidental clicks.
 * - Handles lifecycle pause/resume/destroy cleanly and collapses gracefully on no-fill, offline, or errors.
 */
@Composable
fun BannerAdView(
    modifier: Modifier = Modifier,
    adUnitId: String? = null,
    adSize: AdSize? = null
) {
    if (LocalInspectionMode.current) {
        return
    }

    val context = LocalContext.current
    val remoteAdConfig by AdConfigManager.configFlow.collectAsStateWithLifecycle()
    if (!remoteAdConfig.isTypeEnabled(com.example.model.AdType.BANNER)) {
        return
    }
    val resolvedAdUnitId = remember(adUnitId, remoteAdConfig.bannerAdUnitId, context) {
        val remote = remoteAdConfig.bannerAdUnitId.trim()
        val explicit = adUnitId?.trim().orEmpty()
        when {
            AdMobConfig.isValidAdUnitId(remote) -> remote
            explicit.isNotEmpty() && AdMobConfig.isValidAdUnitId(explicit) -> explicit
            else -> AdMobConfig.resolveBannerAdUnitId(context)
        }
    }
    if (!AdMobConfig.isValidAdUnitId(resolvedAdUnitId)) {
        return
    }

    val isSdkReady by AdMobConfig.isSdkInitialized.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        try {
            AdConfigManager.startListening(context)
            AdMobConfig.initializeSdkSafely(context)
        } catch (t: Throwable) {
            Log.w("BannerAdView", "Failed to trigger AdMob init: ${t.message}")
        }
    }

    if (!isSdkReady) {
        return
    }

    val lifecycleOwner = LocalLifecycleOwner.current

    key(resolvedAdUnitId) {
        var hasFailedToLoad by remember { mutableStateOf(false) }
        var isAdLoaded by remember { mutableStateOf(false) }
        var retryTick by remember { mutableIntStateOf(0) }
        var adViewRef by remember { mutableStateOf<AdView?>(null) }
        val bannerReloadNonce by SafeAdManager.bannerReloadNonceFlow.collectAsStateWithLifecycle()

        LaunchedEffect(bannerReloadNonce) {
            if (bannerReloadNonce > 0L) {
                hasFailedToLoad = false
                retryTick++
            }
        }

        LaunchedEffect(hasFailedToLoad) {
            if (hasFailedToLoad) {
                delay(30_000L)
                hasFailedToLoad = false
                retryTick++
            }
        }

        DisposableEffect(lifecycleOwner, resolvedAdUnitId) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> runCatching { adViewRef?.resume() }
                    Lifecycle.Event.ON_PAUSE -> runCatching { adViewRef?.pause() }
                    Lifecycle.Event.ON_DESTROY -> {
                        cleanupAdViewSafely(adViewRef)
                        adViewRef = null
                    }
                    else -> Unit
                }
            }
            runCatching { lifecycleOwner.lifecycle.addObserver(observer) }
            onDispose {
                runCatching { lifecycleOwner.lifecycle.removeObserver(observer) }
                cleanupAdViewSafely(adViewRef)
                adViewRef = null
            }
        }

        if (!hasFailedToLoad || isAdLoaded) {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .background(CardPureWhite)
                    .testTag("admob_banner_container")
            ) {
                if (isAdLoaded) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = HeritageGold.copy(alpha = 0.45f)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 3.dp, bottom = 1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "विज्ञापन • Ad",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextMutedBrown.copy(alpha = 0.78f)
                        )
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isAdLoaded) {
                                Modifier
                                    .wrapContentHeight()
                                    .padding(bottom = 4.dp)
                            } else {
                                Modifier.height(1.dp)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val rawWidthDp = maxWidth.value.toInt()
                    val bannerWidthDp = if (rawWidthDp > 0) rawWidthDp.coerceAtLeast(280) else 320
                    val resolvedAdSize = remember(adSize, bannerWidthDp, context) {
                        adSize ?: runCatching {
                            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, bannerWidthDp)
                        }.getOrElse { AdSize.BANNER }
                    }

                    key(retryTick) {
                        AndroidView(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admob_ad_view"),
                            factory = { ctx ->
                                try {
                                    AdMobConfig.prepareWebViewCacheDirectories(ctx)
                                    AdView(ctx).apply {
                                        layoutParams = ViewGroup.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.WRAP_CONTENT
                                        )
                                        setAdSize(resolvedAdSize)
                                        this.adUnitId = resolvedAdUnitId
                                        this.adListener = object : AdListener() {
                                            override fun onAdLoaded() {
                                                super.onAdLoaded()
                                                isAdLoaded = true
                                                hasFailedToLoad = false
                                            }

                                            override fun onAdImpression() {
                                                super.onAdImpression()
                                                SafeAdManager.recordAdImpression(ctx, com.example.model.AdType.BANNER)
                                            }

                                            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                                                super.onAdFailedToLoad(loadAdError)
                                                isAdLoaded = false
                                                hasFailedToLoad = true
                                                Log.w(
                                                    "BannerAdView",
                                                    "AdMob banner failed to load (code=${loadAdError.code}): ${loadAdError.message}"
                                                )
                                            }
                                        }
                                        try {
                                            loadAd(AdRequest.Builder().build())
                                        } catch (t: Throwable) {
                                            hasFailedToLoad = true
                                            Log.w("BannerAdView", "AdMob loadAd exception: ${t.message}")
                                        }
                                        adViewRef = this
                                    }
                                } catch (t: Throwable) {
                                    hasFailedToLoad = true
                                    Log.w("BannerAdView", "AdView creation failed: ${t.message}")
                                    android.view.View(ctx)
                                }
                            },
                            onRelease = { view ->
                                if (view is AdView) {
                                    cleanupAdViewSafely(view)
                                    if (adViewRef === view) {
                                        adViewRef = null
                                    }
                                }
                            }
                        )
                    }
                }

                if (isAdLoaded) {
                    HorizontalDivider(
                        thickness = 0.8.dp,
                        color = HeritageGold.copy(alpha = 0.35f)
                    )
                }
            }
        }
    }
}

/**
 * Compatibility wrapper delegating directly to [BannerAdView].
 */
@Composable
fun AdmobBannerAd(
    modifier: Modifier = Modifier,
    adUnitId: String? = null,
    adSize: AdSize? = null
) {
    BannerAdView(
        modifier = modifier,
        adUnitId = adUnitId,
        adSize = adSize
    )
}

/**
 * Compatibility alias delegating directly to [BannerAdView].
 */
@Composable
fun AdMobBannerView(
    modifier: Modifier = Modifier,
    adUnitId: String? = null,
    adSize: AdSize? = null
) {
    BannerAdView(
        modifier = modifier,
        adUnitId = adUnitId,
        adSize = adSize
    )
}
