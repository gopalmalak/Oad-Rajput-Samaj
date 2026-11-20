package com.example.ui.components

import android.content.Context
import android.util.Log
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.CardPureWhite
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Production Google AdMob Configuration & Crash-Safe Initialization Controller
 * for Oad Rajput Samaj.
 */
object AdMobConfig {
    const val IS_TEST_MODE: Boolean = false
    const val APP_ID: String = "ca-app-pub-4698236314295289~8792021865"
    const val BANNER_AD_UNIT_ID: String = "ca-app-pub-4698236314295289/3477657995"
    const val PRODUCTION_BANNER_AD_UNIT_ID: String = BANNER_AD_UNIT_ID

    val activeBannerAdUnitId: String
        get() = BANNER_AD_UNIT_ID

    private val initStarted = AtomicBoolean(false)
    private val _isSdkInitialized = MutableStateFlow(false)
    val isSdkInitialized: StateFlow<Boolean> = _isSdkInitialized.asStateFlow()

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
     * Serialized, one-time MobileAds initialization that prepares WebView cache dirs first
     * and notifies [isSdkInitialized] once ready so [BannerAdView] never races with SDK init.
     */
    fun initializeSdkSafely(context: Context) {
        if (!initStarted.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        prepareWebViewCacheDirectories(appContext)
        try {
            MobileAds.initialize(appContext) { status ->
                Log.d("AdMobConfig", "MobileAds initialized: $status")
                _isSdkInitialized.value = true
            }
        } catch (t: Throwable) {
            Log.w("AdMobConfig", "MobileAds init warning: ${t.message}")
            initStarted.set(false)
        }
    }
}

/**
 * Clean, crash-safe Google AdMob Banner composable using [AndroidView] and [AdView] ([AdSize.BANNER]).
 * Waits for [AdMobConfig.isSdkInitialized] to prevent concurrent WebView cache race conditions,
 * handles lifecycle pause/resume/destroy safely, and collapses cleanly without crashing when ad
 * load fails, returns no-fill, or runs in preview/inspection mode.
 */
@Composable
fun BannerAdView(
    modifier: Modifier = Modifier,
    adUnitId: String = AdMobConfig.BANNER_AD_UNIT_ID,
    adSize: AdSize = AdSize.BANNER
) {
    if (LocalInspectionMode.current || adUnitId.isBlank()) {
        return
    }

    val isSdkReady by AdMobConfig.isSdkInitialized.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current

    androidx.compose.runtime.LaunchedEffect(Unit) {
        try {
            AdMobConfig.initializeSdkSafely(context)
        } catch (t: Throwable) {
            Log.w("BannerAdView", "Failed to trigger AdMob init: ${t.message}")
        }
    }

    if (!isSdkReady) {
        return
    }

    var hasFailedToLoad by remember(adUnitId) { mutableStateOf(false) }
    var isAdLoaded by remember(adUnitId) { mutableStateOf(false) }
    var adViewRef by remember { mutableStateOf<AdView?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, adUnitId) {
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

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isAdLoaded) Modifier.wrapContentHeight() else Modifier.height(50.dp)
            )
            .background(CardPureWhite)
            .testTag("admob_banner_container"),
        contentAlignment = Alignment.Center
    ) {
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
                        setAdSize(adSize)
                        this.adUnitId = adUnitId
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
    adUnitId: String = AdMobConfig.activeBannerAdUnitId,
    adSize: AdSize = AdSize.BANNER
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
    adUnitId: String = AdMobConfig.activeBannerAdUnitId,
    adSize: AdSize = AdSize.BANNER
) {
    BannerAdView(
        modifier = modifier,
        adUnitId = adUnitId,
        adSize = adSize
    )
}
