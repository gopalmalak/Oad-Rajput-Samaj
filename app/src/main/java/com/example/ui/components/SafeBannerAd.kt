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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    val remoteAdConfig by SafeAdManager.remoteConfigFlow.collectAsState()
    val circuitStatuses by SafeAdManager.circuitStatusesFlow.collectAsState()
    val isAllowed = remember(remoteAdConfig, circuitStatuses, context) {
        SafeAdManager.isAdTypeAllowed(context, AdType.BANNER)
    }
    if (!isAllowed) {
        return
    }

    val resolvedAdUnitId = remember(adUnitId, remoteAdConfig.bannerAdUnitId) {
        SafeAdManager.resolveBannerAdUnitId(adUnitId)
    }

    if (!AdConfig.isValidAdUnitId(resolvedAdUnitId)) {
        return
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    var hasFailedToLoad by remember(resolvedAdUnitId) { mutableStateOf(false) }
    var isAdLoaded by remember(resolvedAdUnitId) { mutableStateOf(false) }
    var adViewRef by remember(resolvedAdUnitId) { mutableStateOf<AdView?>(null) }

    DisposableEffect(lifecycleOwner, resolvedAdUnitId) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> runCatching { adViewRef?.resume() }
                Lifecycle.Event.ON_PAUSE -> runCatching { adViewRef?.pause() }
                Lifecycle.Event.ON_DESTROY -> {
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

    val containerModifier = if (hasFailedToLoad) {
        modifier.height(0.dp)
    } else {
        modifier.fillMaxWidth().wrapContentHeight()
    }

    if (!hasFailedToLoad) {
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
                                    com.example.utils.AppAnalyticsTracker.trackAdImpression(ctx, AdType.BANNER)
                                }

                                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                                    super.onAdFailedToLoad(loadAdError)
                                    isAdLoaded = false
                                    hasFailedToLoad = true
                                    Log.w("SafeBannerAd", "Banner failed to load (${loadAdError.code}): ${loadAdError.message}")
                                    if (loadAdError.code == 0 || loadAdError.code == 1) {
                                        SafeAdManager.recordAdFailureOrCrash(
                                            context = ctx,
                                            adType = AdType.BANNER,
                                            source = "SafeBannerAd",
                                            message = "LoadAdError(${loadAdError.code}): ${loadAdError.message}",
                                            isCrashOrException = false
                                        )
                                    }
                                }
                            }
                            try {
                                loadAd(AdRequest.Builder().build())
                            } catch (t: Throwable) {
                                hasFailedToLoad = true
                                Log.w("SafeBannerAd", "Banner loadAd exception: ${t.message}")
                                SafeAdManager.recordAdFailureOrCrash(
                                    context = ctx,
                                    adType = AdType.BANNER,
                                    source = "SafeBannerAd.loadAd",
                                    message = "loadAd exception: ${t.message}",
                                    throwable = t,
                                    isCrashOrException = true
                                )
                            }
                            adViewRef = this
                        }
                    } catch (t: Throwable) {
                        hasFailedToLoad = true
                        Log.w("SafeBannerAd", "AdView creation exception: ${t.message}")
                        SafeAdManager.recordAdFailureOrCrash(
                            context = ctx,
                            adType = AdType.BANNER,
                            source = "SafeBannerAd.factory",
                            message = "AdView creation exception: ${t.message}",
                            throwable = t,
                            isCrashOrException = true
                        )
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
