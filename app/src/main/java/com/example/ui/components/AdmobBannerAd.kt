package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.theme.CardPureWhite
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
 * Public AdMob App ID & Ad Unit IDs can be updated directly in `res/values/strings.xml`
 * (`admob_app_id`, `admob_banner_ad_unit_id`, `admob_interstitial_ad_unit_id`).
 * No private or secret API keys are stored in client code.
 */
object AdMobConfig {
    const val IS_TEST_MODE: Boolean = false
    const val APP_ID: String = "ca-app-pub-4698236314295289~8792021865"
    const val BANNER_AD_UNIT_ID: String = "ca-app-pub-4698236314295289/3477657995"
    const val PRODUCTION_BANNER_AD_UNIT_ID: String = BANNER_AD_UNIT_ID
    const val INTERSTITIAL_AD_UNIT_ID: String = ""

    private val AD_UNIT_ID_REGEX = Regex("^ca-app-pub-\\d{16}/\\d{10}$")

    val activeBannerAdUnitId: String
        get() = BANNER_AD_UNIT_ID

    private val initStarted = AtomicBoolean(false)
    private val _isSdkInitialized = MutableStateFlow(false)
    val isSdkInitialized: StateFlow<Boolean> = _isSdkInitialized.asStateFlow()

    /**
     * Validates that an AdMob Ad Unit ID matches Google's public `ca-app-pub-<16 digits>/<10 digits>`
     * format and is not blank or a placeholder (`XXXX`/`ZZZZ`).
     */
    fun isValidAdUnitId(adUnitId: String?): Boolean {
        val candidate = adUnitId?.trim().orEmpty()
        return candidate.isNotEmpty() && AD_UNIT_ID_REGEX.matches(candidate)
    }

    /**
     * Resolves the active Banner Ad Unit ID from `res/values/strings.xml` (`admob_banner_ad_unit_id`),
     * safely falling back to [BANNER_AD_UNIT_ID] if the string resource is unavailable.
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
     * Resolves the optional Interstitial Ad Unit ID from `res/values/strings.xml`
     * (`admob_interstitial_ad_unit_id`). Returns empty string when not configured so no
     * invalid requests are ever attempted.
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
     * Pre-creates Chromium WebView HTTP/Code Cache directories with explicit owner
     * read/write/execute permissions before MobileAds boots WebView, preventing
     * `Simple Cache Backend: cache directory inaccessible right after creation` errors.
     */
    fun prepareWebViewCacheDirectories(context: Context) {
        try {
            val cacheRoot = context.applicationContext.cacheDir ?: return
            val requiredRelativePaths = listOf(
                "WebView",
                "WebView/Default",
                "WebView/Default/HTTP Cache",
                "WebView/Default/HTTP Cache/Cache_Data",
                "WebView/Default/HTTP Cache/Code Cache",
                "WebView/Default/HTTP Cache/Code Cache/js",
                "WebView/Default/HTTP Cache/Code Cache/wasm"
            )
            ensureDirectoryAccessible(cacheRoot)
            for (relPath in requiredRelativePaths) {
                ensureDirectoryAccessible(File(cacheRoot, relPath))
            }
        } catch (t: Throwable) {
            Log.w("AdMobConfig", "WebView cache directory prep warning: ${t.message}")
        }
    }

    private fun ensureDirectoryAccessible(dir: File) {
        try {
            if (!dir.exists()) {
                dir.mkdirs()
            }
            if (dir.exists() && dir.isDirectory) {
                dir.setReadable(true, true)
                dir.setWritable(true, true)
                dir.setExecutable(true, true)
            }
        } catch (_: Throwable) {
        }
    }

    /**
     * Serialized, one-time MobileAds initialization that prepares WebView cache dirs first,
     * notifies [isSdkInitialized] once ready, and preloads an Interstitial Ad if configured.
     */
    fun initializeSdkSafely(context: Context) {
        if (!initStarted.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        prepareWebViewCacheDirectories(appContext)
        try {
            MobileAds.initialize(appContext) { status ->
                Log.d("AdMobConfig", "MobileAds initialized: $status")
                _isSdkInitialized.value = true
                AdMobInterstitialManager.preloadIfConfigured(appContext)
            }
        } catch (t: Throwable) {
            Log.w("AdMobConfig", "MobileAds init warning: ${t.message}")
            initStarted.set(false)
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

    private val mainHandler = Handler(Looper.getMainLooper())
    private val isLoading = AtomicBoolean(false)

    @Volatile
    private var loadedInterstitial: InterstitialAd? = null

    @Volatile
    private var lastShownAtMs: Long = 0L

    fun preloadIfConfigured(context: Context) {
        val appContext = context.applicationContext
        val adUnitId = AdMobConfig.resolveInterstitialAdUnitId(appContext)
        if (!AdMobConfig.isSdkInitialized.value || !AdMobConfig.isValidAdUnitId(adUnitId)) {
            return
        }
        if (loadedInterstitial != null || !isLoading.compareAndSet(false, true)) {
            return
        }
        mainHandler.post {
            try {
                InterstitialAd.load(
                    appContext,
                    adUnitId,
                    AdRequest.Builder().build(),
                    object : InterstitialAdLoadCallback() {
                        override fun onAdLoaded(ad: InterstitialAd) {
                            loadedInterstitial = ad
                            isLoading.set(false)
                        }

                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                            loadedInterstitial = null
                            isLoading.set(false)
                            Log.w(
                                "AdMobInterstitial",
                                "Interstitial failed to load (code=${loadAdError.code}): ${loadAdError.message}"
                            )
                        }
                    }
                )
            } catch (t: Throwable) {
                loadedInterstitial = null
                isLoading.set(false)
                Log.w("AdMobInterstitial", "Interstitial load exception: ${t.message}")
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
        if (activity == null || activity.isFinishing || activity.isDestroyed ||
            ad == null || (now - lastShownAtMs) < MIN_INTERSTITIAL_INTERVAL_MS
        ) {
            onContinue()
            if (activity != null) {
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

/**
 * Clean, crash-safe Google AdMob Adaptive Anchored Banner composable using [AndroidView] and [AdView].
 *
 * - Reads the public Ad Unit ID from `strings.xml` (`admob_banner_ad_unit_id`) unless explicitly overridden.
 * - Waits for [AdMobConfig.isSdkInitialized] to prevent concurrent WebView cache race conditions.
 * - Handles lifecycle pause/resume/destroy cleanly and collapses gracefully to zero height without
 *   crashing when offline, no-fill, invalid ID, or running in preview/inspection mode.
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
    val resolvedAdUnitId = remember(adUnitId, context) {
        val explicit = adUnitId?.trim().orEmpty()
        if (explicit.isNotEmpty()) explicit else AdMobConfig.resolveBannerAdUnitId(context)
    }
    if (!AdMobConfig.isValidAdUnitId(resolvedAdUnitId)) {
        return
    }

    val isSdkReady by AdMobConfig.isSdkInitialized.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        try {
            AdMobConfig.initializeSdkSafely(context)
        } catch (t: Throwable) {
            Log.w("BannerAdView", "Failed to trigger AdMob init: ${t.message}")
        }
    }

    if (!isSdkReady) {
        return
    }

    var hasFailedToLoad by remember(resolvedAdUnitId) { mutableStateOf(false) }
    var isAdLoaded by remember(resolvedAdUnitId) { mutableStateOf(false) }
    var adViewRef by remember(resolvedAdUnitId) { mutableStateOf<AdView?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, resolvedAdUnitId) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> runCatching { adViewRef?.resume() }
                Lifecycle.Event.ON_PAUSE -> runCatching { adViewRef?.pause() }
                Lifecycle.Event.ON_DESTROY -> runCatching {
                    adViewRef?.adListener = object : AdListener() {}
                    adViewRef?.destroy()
                    adViewRef = null
                }
                else -> Unit
            }
        }
        runCatching { lifecycleOwner.lifecycle.addObserver(observer) }
        onDispose {
            runCatching { lifecycleOwner.lifecycle.removeObserver(observer) }
            runCatching {
                adViewRef?.adListener = object : AdListener() {}
                adViewRef?.destroy()
                adViewRef = null
            }
        }
    }

    if (hasFailedToLoad && !isAdLoaded) {
        return
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isAdLoaded) Modifier.wrapContentHeight() else Modifier.height(1.dp)
            )
            .background(CardPureWhite)
            .testTag("admob_banner_container"),
        contentAlignment = Alignment.Center
    ) {
        val bannerWidthDp = maxWidth.value.toInt().coerceAtLeast(320)
        val resolvedAdSize = remember(adSize, bannerWidthDp, context) {
            adSize ?: runCatching {
                AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, bannerWidthDp)
            }.getOrElse { AdSize.BANNER }
        }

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
            }
        )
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
