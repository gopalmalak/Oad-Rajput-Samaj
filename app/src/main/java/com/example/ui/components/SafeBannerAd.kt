package com.example.ui.components

import android.util.Log
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import com.example.model.AdType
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
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.TextMutedBrown
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

@Composable
fun SafeBannerAd(
    modifier: Modifier = Modifier,
    adUnitId: String? = null
) {
    if (LocalInspectionMode.current || !AdConfig.ADS_ENABLED) {
        return
    }

    val context = LocalContext.current
    val remoteAdConfig by AdConfigManager.configFlow.collectAsState()
    val isSdkReady by SafeAdManager.isSdkInitializedFlow.collectAsState()
    val isBioDataGateBlocked by SafeAdManager.isBioDataGateBlockedFlow.collectAsState()
    val isStartupDelayElapsed by SafeAdManager.isStartupDelayElapsedFlow.collectAsState()
    val circuitStatuses by SafeAdManager.circuitStatusesFlow.collectAsState()

    LaunchedEffect(context) {
        AdConfig.ensureResourcesLoaded(context)
        if (!isSdkReady) {
            SafeAdManager.initializeSdk(context)
        }
    }

    val isBannerTripped = circuitStatuses.firstOrNull { it.adType == AdType.BANNER }?.isDisabledNow == true
    val isAllowed = AdConfig.ADS_ENABLED &&
        !isBioDataGateBlocked &&
        isStartupDelayElapsed &&
        !isBannerTripped &&
        remoteAdConfig.isAnyNetworkEnabled() &&
        remoteAdConfig.isTypeEnabled(AdType.BANNER) &&
        SafeAdManager.isAdTypeAllowed(context, AdType.BANNER)
    if (!isAllowed || !isSdkReady) {
        return
    }

    val resolvedAdUnitId = remember(adUnitId, remoteAdConfig.bannerAdUnitId, context) {
        AdConfig.ensureResourcesLoaded(context)
        val remote = remoteAdConfig.bannerAdUnitId.trim()
        val explicit = adUnitId?.trim().orEmpty()
        when {
            AdConfig.isValidAdUnitId(remote) -> remote
            AdConfig.isValidAdUnitId(explicit) -> explicit
            else -> AdConfig.getBannerAdUnitId()
        }
    }

    if (!AdConfig.isValidAdUnitId(resolvedAdUnitId)) {
        return
    }

    val lifecycleOwner = LocalLifecycleOwner.current

    key(resolvedAdUnitId) {
        var hasFailedToLoad by remember { mutableStateOf(false) }
        var isNoFillPaused by remember { mutableStateOf(false) }
        var isAdLoaded by remember { mutableStateOf(false) }
        var retryTick by remember { mutableIntStateOf(0) }
        var adViewRef by remember { mutableStateOf<AdView?>(null) }
        var isLifecycleResumed by remember { mutableStateOf(true) }
        val bannerReloadNonce by SafeAdManager.bannerReloadNonceFlow.collectAsState()

        LaunchedEffect(bannerReloadNonce) {
            if (bannerReloadNonce > 0L) {
                hasFailedToLoad = false
                isNoFillPaused = false
                retryTick++
            }
        }

        DisposableEffect(lifecycleOwner, resolvedAdUnitId) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> {
                        isLifecycleResumed = true
                        runCatching { adViewRef?.resume() }
                    }
                    Lifecycle.Event.ON_PAUSE -> {
                        isLifecycleResumed = false
                        runCatching { adViewRef?.pause() }
                    }
                    Lifecycle.Event.ON_DESTROY -> {
                        isLifecycleResumed = false
                        runCatching {
                            adViewRef?.let { view ->
                                view.adListener = object : AdListener() {}
                                view.pause()
                                view.removeAllViews()
                                view.destroy()
                            }
                        }
                        adViewRef = null
                    }
                    else -> Unit
                }
            }
            runCatching { lifecycleOwner.lifecycle.addObserver(observer) }
            onDispose {
                runCatching { lifecycleOwner.lifecycle.removeObserver(observer) }
                runCatching {
                    adViewRef?.let { view ->
                        view.adListener = object : AdListener() {}
                        view.pause()
                        view.removeAllViews()
                        view.destroy()
                    }
                }
                adViewRef = null
            }
        }

        // सामान्य विफलता या No-Fill कूलडाउन (35s) के बाद पुनः प्रयास करें (सर्किट ब्रेकर बंद न होने पर)
        LaunchedEffect(hasFailedToLoad, isNoFillPaused, isAllowed, isLifecycleResumed) {
            if ((hasFailedToLoad || isNoFillPaused) && isAllowed && isLifecycleResumed && !SafeAdManager.isCircuitBreakerOpen(context, AdType.BANNER)) {
                val waitMs = if (isNoFillPaused) 35_000L else maxOf(SafeAdManager.AD_FAILURE_COOLDOWN_MS, SafeAdManager.remainingCooldownMs(resolvedAdUnitId))
                delay(waitMs)
                if (isAllowed && isLifecycleResumed && !SafeAdManager.isCircuitBreakerOpen(context, AdType.BANNER)) {
                    hasFailedToLoad = false
                    isNoFillPaused = false
                    retryTick++
                }
            }
        }

        val refreshIntervalSeconds = remoteAdConfig.safeBannerRefreshSeconds()
        LaunchedEffect(resolvedAdUnitId, refreshIntervalSeconds, isAllowed, isNoFillPaused, isLifecycleResumed, retryTick) {
            if (!isAllowed || isNoFillPaused || !isLifecycleResumed) return@LaunchedEffect
            val intervalMs = refreshIntervalSeconds * 1000L
            while (true) {
                delay(intervalMs)
                val currentView = adViewRef ?: continue
                if (isLifecycleResumed && !isNoFillPaused &&
                    !SafeAdManager.isCircuitBreakerOpen(context, AdType.BANNER) &&
                    AdConfigManager.getCurrentConfig().isTypeEnabled(AdType.BANNER)
                ) {
                    runCatching {
                        hasFailedToLoad = false
                        currentView.loadAd(SafeAdManager.buildMediationAdRequest(AdConfigManager.getCurrentConfig()))
                    }.onFailure { t ->
                        Log.d("SafeBannerAd", "बैनर रिफ़्रेश चेतावनी: ${t.message}")
                    }
                }
            }
        }

        val containerModifier = if (hasFailedToLoad || isNoFillPaused) {
            modifier.height(0.dp)
        } else {
            modifier.fillMaxWidth().wrapContentHeight()
        }

        if (!hasFailedToLoad && !isNoFillPaused) {
            Column(
                modifier = containerModifier
                    .background(CardPureWhite)
                    .testTag("safe_banner_ad_container")
            ) {
                if (isAdLoaded) {
                    HorizontalDivider(thickness = 0.8.dp, color = HeritageGold.copy(alpha = 0.4f))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp, bottom = 1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Ad • विज्ञापन",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextMutedBrown.copy(alpha = 0.7f)
                        )
                    }
                }

                key(retryTick) {
                    AndroidView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .testTag("safe_banner_ad_view"),
                        factory = { ctx ->
                            try {
                                AdMobConfig.prepareWebViewCacheDirectories(ctx)
                                AdView(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT
                                    )
                                    setAdSize(AdSize.BANNER)
                                    this.adUnitId = resolvedAdUnitId
                                    this.adListener = object : AdListener() {
                                        override fun onAdLoaded() {
                                            super.onAdLoaded()
                                            isAdLoaded = true
                                            hasFailedToLoad = false
                                            SafeAdManager.recordAdSuccess(ctx, AdType.BANNER)
                                        }

                                        override fun onAdImpression() {
                                            super.onAdImpression()
                                            SafeAdManager.recordAdImpression(ctx, AdType.BANNER)
                                        }

                                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                                            super.onAdFailedToLoad(loadAdError)
                                            isAdLoaded = false
                                            hasFailedToLoad = true
                                            SafeAdManager.recordAdLoadError(AdType.BANNER, loadAdError)
                                            if (SafeAdManager.isNoFillError(loadAdError)) {
                                                // कोड 3 (No fill): बिना गंभीर लॉग व बिना लेआउट शिफ्ट के स्थान शांत रूप से छिपाएँ
                                                isNoFillPaused = true
                                                SafeAdManager.recordNoFillSoftSkip(
                                                    context = ctx,
                                                    adType = AdType.BANNER,
                                                    source = "SafeBannerAd",
                                                    message = "LoadAdError(${loadAdError.code}): ${loadAdError.message}"
                                                )
                                                Log.d("SafeBannerAd", "बैनर No-Fill soft-skip (${loadAdError.code}): स्थान सुरक्षित रूप से छिपाया गया")
                                            } else {
                                                SafeAdManager.recordAdFailureOrCrash(
                                                    context = ctx,
                                                    adType = AdType.BANNER,
                                                    source = "SafeBannerAd",
                                                    message = "LoadAdError(${loadAdError.code}): ${loadAdError.message}",
                                                    isCrashOrException = false
                                                )
                                                Log.w("SafeBannerAd", "बैनर लोड नहीं हुआ (${loadAdError.code}): ${loadAdError.message}")
                                            }
                                        }
                                    }
                                    try {
                                        loadAd(SafeAdManager.buildMediationAdRequest(remoteAdConfig))
                                    } catch (t: Throwable) {
                                        hasFailedToLoad = true
                                        SafeAdManager.recordAdFailureOrCrash(
                                            context = ctx,
                                            adType = AdType.BANNER,
                                            source = "SafeBannerAd.loadAd",
                                            message = t.message ?: "Banner loadAd exception",
                                            throwable = t,
                                            isCrashOrException = true
                                        )
                                        Log.w("SafeBannerAd", "Banner loadAd exception: ${t.message}")
                                    }
                                    adViewRef = this
                                }
                            } catch (t: Throwable) {
                                hasFailedToLoad = true
                                SafeAdManager.recordAdFailureOrCrash(
                                    context = ctx,
                                    adType = AdType.BANNER,
                                    source = "SafeBannerAd.create",
                                    message = t.message ?: "AdView creation exception",
                                    throwable = t,
                                    isCrashOrException = true
                                )
                                Log.w("SafeBannerAd", "AdView creation exception: ${t.message}")
                                android.view.View(ctx)
                            }
                        },
                        update = { view ->
                            if (view is AdView && adViewRef !== view) {
                                adViewRef = view
                            }
                        },
                        onRelease = { view ->
                            if (view is AdView) {
                                runCatching {
                                    view.adListener = object : AdListener() {}
                                    view.pause()
                                    view.removeAllViews()
                                    view.destroy()
                                }
                                if (adViewRef === view) {
                                    adViewRef = null
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
