package com.example.ui.components

import android.util.Log
import android.view.LayoutInflater
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.BuildConfig
import com.example.R
import com.example.ui.theme.CardPureWhite
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView

@Composable
fun SafeNativeAd(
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

    val isNativeTripped = circuitStatuses.firstOrNull { it.adType == com.example.model.AdType.NATIVE }?.isDisabledNow == true
    val isAllowed = AdConfig.ADS_ENABLED &&
        !isBioDataGateBlocked &&
        isStartupDelayElapsed &&
        !isNativeTripped &&
        remoteAdConfig.isAnyNetworkEnabled() &&
        remoteAdConfig.isTypeEnabled(com.example.model.AdType.NATIVE) &&
        SafeAdManager.isAdTypeAllowed(context, com.example.model.AdType.NATIVE)
    if (!isAllowed || !isSdkReady) {
        Box(modifier = modifier.height(0.dp))
        return
    }

    val resolvedAdUnitId = remember(adUnitId, remoteAdConfig.nativeAdUnitId, context) {
        AdConfig.ensureResourcesLoaded(context)
        SafeAdManager.resolveNativeAdUnitId(adUnitId)
    }

    if (!AdConfig.isValidAdUnitId(resolvedAdUnitId)) {
        Box(modifier = modifier.height(0.dp))
        return
    }

    val fallbackBannerAdUnitId = remember(remoteAdConfig.bannerAdUnitId, context) {
        SafeAdManager.resolveFallbackBannerAdUnitId()
    }
    var hasFailedToLoad by remember(resolvedAdUnitId) {
        mutableStateOf(SafeAdManager.remainingCooldownMs(resolvedAdUnitId) > 0L)
    }
    var showBannerFallback by remember(resolvedAdUnitId) {
        mutableStateOf(SafeAdManager.remainingCooldownMs(resolvedAdUnitId) > 0L)
    }
    var retryTick by remember(resolvedAdUnitId) { mutableIntStateOf(0) }
    var loadedNativeAd by remember(resolvedAdUnitId) { mutableStateOf<NativeAd?>(null) }
    val nativeReloadNonce by SafeAdManager.nativeReloadNonceFlow.collectAsState()

    LaunchedEffect(nativeReloadNonce) {
        if (nativeReloadNonce > 0L) {
            val waitMs = SafeAdManager.remainingCooldownMs(resolvedAdUnitId)
            if (waitMs > 0L) {
                delay(waitMs)
            }
            if (isAllowed && SafeAdManager.canRequestAd(resolvedAdUnitId)) {
                hasFailedToLoad = false
                retryTick++
            }
        }
    }

    LaunchedEffect(hasFailedToLoad, isAllowed, resolvedAdUnitId) {
        if (hasFailedToLoad && isAllowed) {
            val remaining = SafeAdManager.remainingCooldownMs(resolvedAdUnitId)
            val waitMs = if (remaining > 0L) remaining else SafeAdManager.AD_FAILURE_COOLDOWN_MS
            delay(waitMs)
            if (isAllowed && SafeAdManager.canRequestAd(resolvedAdUnitId)) {
                hasFailedToLoad = false
                retryTick++
            }
        }
    }

    DisposableEffect(resolvedAdUnitId, retryTick) {
        var adLoader: AdLoader? = null
        var acquiredSlot = false
        var slotReleased = false
        val releaseSlotSuccess = {
            if (acquiredSlot && !slotReleased) {
                slotReleased = true
                SafeAdManager.markAdRequestSucceeded(resolvedAdUnitId)
            }
        }
        val releaseSlotFailure = {
            if (acquiredSlot && !slotReleased) {
                slotReleased = true
                SafeAdManager.markAdRequestFailed(resolvedAdUnitId)
            } else {
                SafeAdManager.recordAdFailureCooldownOnly(resolvedAdUnitId)
            }
        }
        if (loadedNativeAd == null && !hasFailedToLoad) {
            if (!SafeAdManager.tryBeginAdRequest(resolvedAdUnitId)) {
                hasFailedToLoad = true
                showBannerFallback = true
            } else {
                acquiredSlot = true
                try {
                    adLoader = AdLoader.Builder(context.applicationContext, resolvedAdUnitId)
                        .forNativeAd { nativeAd ->
                            releaseSlotSuccess()
                            loadedNativeAd?.destroy()
                            loadedNativeAd = nativeAd
                            hasFailedToLoad = false
                            showBannerFallback = false
                            SafeAdManager.recordAdSuccess(context, com.example.model.AdType.NATIVE)
                        }
                        .withAdListener(object : com.google.android.gms.ads.AdListener() {
                            override fun onAdImpression() {
                                SafeAdManager.recordAdImpression(context, com.example.model.AdType.NATIVE)
                            }

                            override fun onAdFailedToLoad(error: LoadAdError) {
                                releaseSlotFailure()
                                hasFailedToLoad = true
                                showBannerFallback = SafeAdManager.isAdTypeAllowed(context, com.example.model.AdType.BANNER)
                                loadedNativeAd = null
                                SafeAdManager.recordAdLoadError(com.example.model.AdType.NATIVE, error)
                                SafeAdManager.recordAdFailureOrCrash(
                                    context = context,
                                    adType = com.example.model.AdType.NATIVE,
                                    source = "SafeNativeAd",
                                    message = "LoadAdError(${error.code}): ${error.message}",
                                    isCrashOrException = false
                                )
                                Log.w("SafeNativeAd", "Native ad failed to load (${error.code}): ${error.message} — falling back to Banner $fallbackBannerAdUnitId")
                            }
                        })
                        .withNativeAdOptions(NativeAdOptions.Builder().build())
                        .build()

                    adLoader.loadAd(SafeAdManager.buildMediationAdRequest(remoteAdConfig))
                } catch (t: Throwable) {
                    releaseSlotFailure()
                    hasFailedToLoad = true
                    showBannerFallback = SafeAdManager.isAdTypeAllowed(context, com.example.model.AdType.BANNER)
                    SafeAdManager.recordAdFailureOrCrash(
                        context = context,
                        adType = com.example.model.AdType.NATIVE,
                        source = "SafeNativeAd.loadAd",
                        message = t.message ?: "Native ad loader exception",
                        throwable = t,
                        isCrashOrException = true
                    )
                    Log.w("SafeNativeAd", "Native ad loader exception: ${t.message} — falling back to Banner")
                }
            }
        }

        onDispose {
            if (acquiredSlot && !slotReleased) {
                slotReleased = true
                SafeAdManager.markAdRequestSucceeded(resolvedAdUnitId)
            }
            runCatching {
                loadedNativeAd?.destroy()
                loadedNativeAd = null
            }
        }
    }

    if (loadedNativeAd == null) {
        if (showBannerFallback || hasFailedToLoad) {
            Surface(
                modifier = modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .testTag("safe_native_ad_banner_fallback"),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                color = CardPureWhite,
                shadowElevation = 2.dp
            ) {
                SafeBannerAd(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(vertical = 4.dp),
                    adUnitId = fallbackBannerAdUnitId
                )
            }
        } else {
            Box(modifier = modifier.height(0.dp))
        }
        return
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .testTag("safe_native_ad_container"),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        color = CardPureWhite,
        shadowElevation = 2.dp
    ) {
        AndroidView(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            factory = { ctx ->
                try {
                    val inflater = LayoutInflater.from(ctx)
                    val adView = inflater.inflate(R.layout.admob_native_ad_view, null) as NativeAdView
                    populateNativeAdView(loadedNativeAd!!, adView)
                    adView
                } catch (t: Throwable) {
                    Log.w("SafeNativeAd", "NativeAdView inflation exception: ${t.message}")
                    android.view.View(ctx)
                }
            },
            update = { view ->
                if (view is NativeAdView && loadedNativeAd != null) {
                    try {
                        populateNativeAdView(loadedNativeAd!!, view)
                    } catch (t: Throwable) {
                        Log.w("SafeNativeAd", "NativeAdView update exception: ${t.message}")
                    }
                }
            },
            onRelease = { view ->
                if (view is NativeAdView) {
                    runCatching { view.destroy() }
                }
            }
        )
    }
}

private fun populateNativeAdView(nativeAd: NativeAd, adView: NativeAdView) {
    try {
        val headlineView = adView.findViewById<TextView>(R.id.ad_headline)
        val bodyView = adView.findViewById<TextView>(R.id.ad_body)
        val ctaView = adView.findViewById<Button>(R.id.ad_call_to_action)
        val iconView = adView.findViewById<ImageView>(R.id.ad_app_icon)
        val advertiserView = adView.findViewById<TextView>(R.id.ad_advertiser)

        adView.headlineView = headlineView
        adView.bodyView = bodyView
        adView.callToActionView = ctaView
        adView.iconView = iconView
        adView.advertiserView = advertiserView

        headlineView?.text = nativeAd.headline
        if (bodyView != null) {
            bodyView.text = nativeAd.body
            bodyView.visibility = if (nativeAd.body.isNullOrBlank()) android.view.View.GONE else android.view.View.VISIBLE
        }
        if (ctaView != null) {
            ctaView.text = nativeAd.callToAction ?: "Install"
            ctaView.visibility = if (nativeAd.callToAction.isNullOrBlank()) android.view.View.GONE else android.view.View.VISIBLE
        }
        if (advertiserView != null) {
            advertiserView.text = nativeAd.advertiser ?: ""
            advertiserView.visibility = if (nativeAd.advertiser.isNullOrBlank()) android.view.View.GONE else android.view.View.VISIBLE
        }

        val icon = nativeAd.icon
        if (iconView != null) {
            if (icon != null) {
                iconView.setImageDrawable(icon.drawable)
                iconView.visibility = android.view.View.VISIBLE
            } else {
                iconView.visibility = android.view.View.GONE
            }
        }

        adView.setNativeAd(nativeAd)
    } catch (t: Throwable) {
        Log.w("SafeNativeAd", "Populate NativeAdView exception: ${t.message}")
    }
}

/**
 * FullScreenReelNativeAd: Reusable full-screen swipeable Native Ad Reel inside Reels VerticalPager.
 * Wraps Google's official NativeAdView via AndroidView, properly binding MediaView, headlineView,
 * bodyView, iconView, callToActionView, and AdChoices overlay, styled in dark vertical Reel layout
 * with a visible "विज्ञापन / Ad" badge.
 * If offline or failed to load, omits the slot silently (0.dp) so users never swipe onto a blank screen.
 */
@Composable
fun FullScreenReelNativeAd(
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

    val isNativeTripped = circuitStatuses.firstOrNull { it.adType == com.example.model.AdType.NATIVE }?.isDisabledNow == true
    val isAllowed = AdConfig.ADS_ENABLED &&
        !isBioDataGateBlocked &&
        isStartupDelayElapsed &&
        !isNativeTripped &&
        remoteAdConfig.isTypeEnabled(com.example.model.AdType.NATIVE) &&
        SafeAdManager.isAdTypeAllowed(context, com.example.model.AdType.NATIVE)
    if (!isAllowed || !isSdkReady) {
        Box(modifier = modifier.size(0.dp))
        return
    }

    val resolvedAdUnitId = remember(adUnitId, remoteAdConfig.nativeAdUnitId, context) {
        AdConfig.ensureResourcesLoaded(context)
        SafeAdManager.resolveNativeAdUnitId(adUnitId)
    }

    if (!AdConfig.isValidAdUnitId(resolvedAdUnitId)) {
        Box(modifier = modifier.size(0.dp))
        return
    }

    val fallbackBannerAdUnitId = remember(remoteAdConfig.bannerAdUnitId, context) {
        SafeAdManager.resolveFallbackBannerAdUnitId()
    }
    var hasFailedToLoad by remember(resolvedAdUnitId) {
        mutableStateOf(SafeAdManager.remainingCooldownMs(resolvedAdUnitId) > 0L)
    }
    var showBannerFallback by remember(resolvedAdUnitId) {
        mutableStateOf(SafeAdManager.remainingCooldownMs(resolvedAdUnitId) > 0L)
    }
    var retryTick by remember(resolvedAdUnitId) { mutableIntStateOf(0) }
    var loadedNativeAd by remember(resolvedAdUnitId) { mutableStateOf<NativeAd?>(null) }
    val nativeReloadNonce by SafeAdManager.nativeReloadNonceFlow.collectAsState()

    LaunchedEffect(nativeReloadNonce) {
        if (nativeReloadNonce > 0L) {
            val waitMs = SafeAdManager.remainingCooldownMs(resolvedAdUnitId)
            if (waitMs > 0L) {
                delay(waitMs)
            }
            if (isAllowed && SafeAdManager.canRequestAd(resolvedAdUnitId)) {
                hasFailedToLoad = false
                retryTick++
            }
        }
    }

    LaunchedEffect(hasFailedToLoad, isAllowed, resolvedAdUnitId) {
        if (hasFailedToLoad && isAllowed) {
            val remaining = SafeAdManager.remainingCooldownMs(resolvedAdUnitId)
            val waitMs = if (remaining > 0L) remaining else SafeAdManager.AD_FAILURE_COOLDOWN_MS
            delay(waitMs)
            if (isAllowed && SafeAdManager.canRequestAd(resolvedAdUnitId)) {
                hasFailedToLoad = false
                retryTick++
            }
        }
    }

    DisposableEffect(resolvedAdUnitId, retryTick) {
        var adLoader: AdLoader? = null
        var acquiredSlot = false
        var slotReleased = false
        val releaseSlotSuccess = {
            if (acquiredSlot && !slotReleased) {
                slotReleased = true
                SafeAdManager.markAdRequestSucceeded(resolvedAdUnitId)
            }
        }
        val releaseSlotFailure = {
            if (acquiredSlot && !slotReleased) {
                slotReleased = true
                SafeAdManager.markAdRequestFailed(resolvedAdUnitId)
            } else {
                SafeAdManager.recordAdFailureCooldownOnly(resolvedAdUnitId)
            }
        }
        if (loadedNativeAd == null && !hasFailedToLoad) {
            if (!SafeAdManager.tryBeginAdRequest(resolvedAdUnitId)) {
                hasFailedToLoad = true
                showBannerFallback = true
            } else {
                acquiredSlot = true
                try {
                    adLoader = AdLoader.Builder(context.applicationContext, resolvedAdUnitId)
                        .forNativeAd { nativeAd ->
                            releaseSlotSuccess()
                            loadedNativeAd?.destroy()
                            loadedNativeAd = nativeAd
                            hasFailedToLoad = false
                            showBannerFallback = false
                            SafeAdManager.recordAdSuccess(context, com.example.model.AdType.NATIVE)
                        }
                        .withAdListener(object : com.google.android.gms.ads.AdListener() {
                            override fun onAdImpression() {
                                SafeAdManager.recordAdImpression(context, com.example.model.AdType.NATIVE)
                            }

                            override fun onAdFailedToLoad(error: LoadAdError) {
                                releaseSlotFailure()
                                hasFailedToLoad = true
                                showBannerFallback = SafeAdManager.isAdTypeAllowed(context, com.example.model.AdType.BANNER)
                                loadedNativeAd = null
                                SafeAdManager.recordAdLoadError(com.example.model.AdType.NATIVE, error)
                                SafeAdManager.recordAdFailureOrCrash(
                                    context = context,
                                    adType = com.example.model.AdType.NATIVE,
                                    source = "FullScreenReelNativeAd",
                                    message = "LoadAdError(${error.code}): ${error.message}",
                                    isCrashOrException = false
                                )
                                Log.w("FullScreenReelNativeAd", "Full-screen native ad failed to load (${error.code}): ${error.message} — falling back to Banner $fallbackBannerAdUnitId")
                            }
                        })
                        .withNativeAdOptions(NativeAdOptions.Builder().build())
                        .build()

                    adLoader.loadAd(AdRequest.Builder().build())
                } catch (t: Throwable) {
                    releaseSlotFailure()
                    hasFailedToLoad = true
                    showBannerFallback = SafeAdManager.isAdTypeAllowed(context, com.example.model.AdType.BANNER)
                    SafeAdManager.recordAdFailureOrCrash(
                        context = context,
                        adType = com.example.model.AdType.NATIVE,
                        source = "FullScreenReelNativeAd.loadAd",
                        message = t.message ?: "Full-screen native ad loader exception",
                        throwable = t,
                        isCrashOrException = true
                    )
                    Log.w("FullScreenReelNativeAd", "Full-screen native ad loader exception: ${t.message} — falling back to Banner")
                }
            }
        }

        onDispose {
            if (acquiredSlot && !slotReleased) {
                slotReleased = true
                SafeAdManager.markAdRequestSucceeded(resolvedAdUnitId)
            }
            runCatching {
                loadedNativeAd?.destroy()
                loadedNativeAd = null
            }
        }
    }

    if (loadedNativeAd == null) {
        if (showBannerFallback || hasFailedToLoad) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .padding(horizontal = 16.dp)
                    .testTag("fullscreen_reel_native_ad_banner_fallback"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    color = CardPureWhite,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                ) {
                    SafeBannerAd(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .padding(vertical = 8.dp),
                        adUnitId = fallbackBannerAdUnitId
                    )
                }
            }
        } else {
            Box(modifier = modifier.size(0.dp))
        }
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("fullscreen_reel_native_ad")
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                try {
                    val inflater = LayoutInflater.from(ctx)
                    val adView = inflater.inflate(R.layout.admob_fullscreen_reel_native_ad, null) as NativeAdView
                    populateFullScreenNativeAdView(loadedNativeAd!!, adView)
                    adView
                } catch (t: Throwable) {
                    Log.w("FullScreenReelNativeAd", "NativeAdView inflation exception: ${t.message}")
                    android.view.View(ctx)
                }
            },
            update = { view ->
                if (view is NativeAdView && loadedNativeAd != null) {
                    try {
                        populateFullScreenNativeAdView(loadedNativeAd!!, view)
                    } catch (t: Throwable) {
                        Log.w("FullScreenReelNativeAd", "NativeAdView update exception: ${t.message}")
                    }
                }
            },
            onRelease = { view ->
                if (view is NativeAdView) {
                    runCatching { view.destroy() }
                }
            }
        )
    }
}

private fun populateFullScreenNativeAdView(nativeAd: NativeAd, adView: NativeAdView) {
    try {
        val mediaView = adView.findViewById<com.google.android.gms.ads.nativead.MediaView>(R.id.ad_media)
        val headlineView = adView.findViewById<TextView>(R.id.ad_headline)
        val bodyView = adView.findViewById<TextView>(R.id.ad_body)
        val ctaView = adView.findViewById<Button>(R.id.ad_call_to_action)
        val iconView = adView.findViewById<ImageView>(R.id.ad_app_icon)
        val advertiserView = adView.findViewById<TextView>(R.id.ad_advertiser)

        adView.mediaView = mediaView
        adView.headlineView = headlineView
        adView.bodyView = bodyView
        adView.callToActionView = ctaView
        adView.iconView = iconView
        adView.advertiserView = advertiserView

        headlineView?.text = nativeAd.headline
        if (bodyView != null) {
            bodyView.text = nativeAd.body
            bodyView.visibility = if (nativeAd.body.isNullOrBlank()) android.view.View.GONE else android.view.View.VISIBLE
        }
        if (ctaView != null) {
            ctaView.text = nativeAd.callToAction ?: "Install"
            ctaView.visibility = if (nativeAd.callToAction.isNullOrBlank()) android.view.View.GONE else android.view.View.VISIBLE
        }
        if (advertiserView != null) {
            advertiserView.text = nativeAd.advertiser ?: ""
            advertiserView.visibility = if (nativeAd.advertiser.isNullOrBlank()) android.view.View.GONE else android.view.View.VISIBLE
        }

        val icon = nativeAd.icon
        if (iconView != null) {
            if (icon != null) {
                iconView.setImageDrawable(icon.drawable)
                iconView.visibility = android.view.View.VISIBLE
            } else {
                iconView.visibility = android.view.View.GONE
            }
        }

        adView.setNativeAd(nativeAd)
    } catch (t: Throwable) {
        Log.w("FullScreenReelNativeAd", "Populate NativeAdView exception: ${t.message}")
    }
}

/**
 * PostNativeAdCard: Compact inline Native Ad card matching the look of regular Post cards in LazyColumn.
 * Wraps Google's official NativeAdView via AndroidView with bound headlineView, bodyView, mediaView,
 * callToActionView, iconView, advertiserView, and a clear "विज्ञापन / Ad" badge.
 * If offline or failed to load, collapses height to 0.dp so no blank box appears.
 */
@Composable
fun PostNativeAdCard(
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

    val isNativeTripped = circuitStatuses.firstOrNull { it.adType == com.example.model.AdType.NATIVE }?.isDisabledNow == true
    val isAllowed = AdConfig.ADS_ENABLED &&
        !isBioDataGateBlocked &&
        isStartupDelayElapsed &&
        !isNativeTripped &&
        remoteAdConfig.isAnyNetworkEnabled() &&
        remoteAdConfig.isTypeEnabled(com.example.model.AdType.NATIVE) &&
        SafeAdManager.isAdTypeAllowed(context, com.example.model.AdType.NATIVE)
    if (!isAllowed || !isSdkReady) {
        Box(modifier = modifier.height(0.dp))
        return
    }

    val resolvedAdUnitId = remember(adUnitId, remoteAdConfig.nativeAdUnitId, context) {
        AdConfig.ensureResourcesLoaded(context)
        SafeAdManager.resolveNativeAdUnitId(adUnitId)
    }

    if (!AdConfig.isValidAdUnitId(resolvedAdUnitId)) {
        Box(modifier = modifier.height(0.dp))
        return
    }

    val fallbackBannerAdUnitId = remember(remoteAdConfig.bannerAdUnitId, context) {
        SafeAdManager.resolveFallbackBannerAdUnitId()
    }
    var hasFailedToLoad by remember(resolvedAdUnitId) {
        mutableStateOf(SafeAdManager.remainingCooldownMs(resolvedAdUnitId) > 0L)
    }
    var showBannerFallback by remember(resolvedAdUnitId) {
        mutableStateOf(SafeAdManager.remainingCooldownMs(resolvedAdUnitId) > 0L)
    }
    var retryTick by remember(resolvedAdUnitId) { mutableIntStateOf(0) }
    var loadedNativeAd by remember(resolvedAdUnitId) { mutableStateOf<NativeAd?>(null) }
    val nativeReloadNonce by SafeAdManager.nativeReloadNonceFlow.collectAsState()

    LaunchedEffect(nativeReloadNonce) {
        if (nativeReloadNonce > 0L) {
            val waitMs = SafeAdManager.remainingCooldownMs(resolvedAdUnitId)
            if (waitMs > 0L) {
                delay(waitMs)
            }
            if (isAllowed && SafeAdManager.canRequestAd(resolvedAdUnitId)) {
                hasFailedToLoad = false
                retryTick++
            }
        }
    }

    LaunchedEffect(hasFailedToLoad, isAllowed, resolvedAdUnitId) {
        if (hasFailedToLoad && isAllowed) {
            val remaining = SafeAdManager.remainingCooldownMs(resolvedAdUnitId)
            val waitMs = if (remaining > 0L) remaining else SafeAdManager.AD_FAILURE_COOLDOWN_MS
            delay(waitMs)
            if (isAllowed && SafeAdManager.canRequestAd(resolvedAdUnitId)) {
                hasFailedToLoad = false
                retryTick++
            }
        }
    }

    DisposableEffect(resolvedAdUnitId, retryTick) {
        var adLoader: AdLoader? = null
        var acquiredSlot = false
        var slotReleased = false
        val releaseSlotSuccess = {
            if (acquiredSlot && !slotReleased) {
                slotReleased = true
                SafeAdManager.markAdRequestSucceeded(resolvedAdUnitId)
            }
        }
        val releaseSlotFailure = {
            if (acquiredSlot && !slotReleased) {
                slotReleased = true
                SafeAdManager.markAdRequestFailed(resolvedAdUnitId)
            } else {
                SafeAdManager.recordAdFailureCooldownOnly(resolvedAdUnitId)
            }
        }
        if (loadedNativeAd == null && !hasFailedToLoad) {
            if (!SafeAdManager.tryBeginAdRequest(resolvedAdUnitId)) {
                hasFailedToLoad = true
                showBannerFallback = true
            } else {
                acquiredSlot = true
                try {
                    adLoader = AdLoader.Builder(context.applicationContext, resolvedAdUnitId)
                        .forNativeAd { nativeAd ->
                            releaseSlotSuccess()
                            loadedNativeAd?.destroy()
                            loadedNativeAd = nativeAd
                            hasFailedToLoad = false
                            showBannerFallback = false
                            SafeAdManager.recordAdSuccess(context, com.example.model.AdType.NATIVE)
                        }
                        .withAdListener(object : com.google.android.gms.ads.AdListener() {
                            override fun onAdImpression() {
                                SafeAdManager.recordAdImpression(context, com.example.model.AdType.NATIVE)
                            }

                            override fun onAdFailedToLoad(error: LoadAdError) {
                                releaseSlotFailure()
                                hasFailedToLoad = true
                                showBannerFallback = SafeAdManager.isAdTypeAllowed(context, com.example.model.AdType.BANNER)
                                loadedNativeAd = null
                                SafeAdManager.recordAdLoadError(com.example.model.AdType.NATIVE, error)
                                SafeAdManager.recordAdFailureOrCrash(
                                    context = context,
                                    adType = com.example.model.AdType.NATIVE,
                                    source = "PostNativeAdCard",
                                    message = "LoadAdError(${error.code}): ${error.message}",
                                    isCrashOrException = false
                                )
                                Log.w("PostNativeAdCard", "Post native ad failed to load (${error.code}): ${error.message} — falling back to Banner $fallbackBannerAdUnitId")
                            }
                        })
                        .withNativeAdOptions(NativeAdOptions.Builder().build())
                        .build()

                    adLoader.loadAd(SafeAdManager.buildMediationAdRequest(remoteAdConfig))
                } catch (t: Throwable) {
                    releaseSlotFailure()
                    hasFailedToLoad = true
                    showBannerFallback = SafeAdManager.isAdTypeAllowed(context, com.example.model.AdType.BANNER)
                    SafeAdManager.recordAdFailureOrCrash(
                        context = context,
                        adType = com.example.model.AdType.NATIVE,
                        source = "PostNativeAdCard.loadAd",
                        message = t.message ?: "Post native ad loader exception",
                        throwable = t,
                        isCrashOrException = true
                    )
                    Log.w("PostNativeAdCard", "Post native ad loader exception: ${t.message} — falling back to Banner")
                }
            }
        }

        onDispose {
            if (acquiredSlot && !slotReleased) {
                slotReleased = true
                SafeAdManager.markAdRequestSucceeded(resolvedAdUnitId)
            }
            runCatching {
                loadedNativeAd?.destroy()
                loadedNativeAd = null
            }
        }
    }

    if (loadedNativeAd == null) {
        if (showBannerFallback || hasFailedToLoad) {
            Surface(
                modifier = modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .testTag("post_native_ad_banner_fallback"),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(0.dp),
                color = CardPureWhite,
                shadowElevation = 1.dp
            ) {
                SafeBannerAd(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(vertical = 8.dp),
                    adUnitId = fallbackBannerAdUnitId
                )
            }
        } else {
            Box(modifier = modifier.height(0.dp))
        }
        return
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .testTag("post_native_ad_card"),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(0.dp),
        color = CardPureWhite,
        shadowElevation = 1.dp
    ) {
        AndroidView(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            factory = { ctx ->
                try {
                    val inflater = LayoutInflater.from(ctx)
                    val adView = inflater.inflate(R.layout.admob_post_native_ad_view, null) as NativeAdView
                    populatePostNativeAdView(loadedNativeAd!!, adView)
                    adView
                } catch (t: Throwable) {
                    Log.w("PostNativeAdCard", "NativeAdView inflation exception: ${t.message}")
                    android.view.View(ctx)
                }
            },
            update = { view ->
                if (view is NativeAdView && loadedNativeAd != null) {
                    try {
                        populatePostNativeAdView(loadedNativeAd!!, view)
                    } catch (t: Throwable) {
                        Log.w("PostNativeAdCard", "NativeAdView update exception: ${t.message}")
                    }
                }
            },
            onRelease = { view ->
                if (view is NativeAdView) {
                    runCatching { view.destroy() }
                }
            }
        )
    }
}

private fun populatePostNativeAdView(nativeAd: NativeAd, adView: NativeAdView) {
    try {
        val mediaView = adView.findViewById<com.google.android.gms.ads.nativead.MediaView>(R.id.ad_media)
        val headlineView = adView.findViewById<TextView>(R.id.ad_headline)
        val bodyView = adView.findViewById<TextView>(R.id.ad_body)
        val ctaView = adView.findViewById<Button>(R.id.ad_call_to_action)
        val iconView = adView.findViewById<ImageView>(R.id.ad_app_icon)
        val advertiserView = adView.findViewById<TextView>(R.id.ad_advertiser)

        adView.mediaView = mediaView
        adView.headlineView = headlineView
        adView.bodyView = bodyView
        adView.callToActionView = ctaView
        adView.iconView = iconView
        adView.advertiserView = advertiserView

        headlineView?.text = nativeAd.headline
        if (bodyView != null) {
            bodyView.text = nativeAd.body
            bodyView.visibility = if (nativeAd.body.isNullOrBlank()) android.view.View.GONE else android.view.View.VISIBLE
        }
        if (ctaView != null) {
            ctaView.text = nativeAd.callToAction ?: "Install"
            ctaView.visibility = if (nativeAd.callToAction.isNullOrBlank()) android.view.View.GONE else android.view.View.VISIBLE
        }
        if (advertiserView != null) {
            advertiserView.text = nativeAd.advertiser ?: ""
            advertiserView.visibility = if (nativeAd.advertiser.isNullOrBlank()) android.view.View.GONE else android.view.View.VISIBLE
        }

        val icon = nativeAd.icon
        if (iconView != null) {
            if (icon != null) {
                iconView.setImageDrawable(icon.drawable)
                iconView.visibility = android.view.View.VISIBLE
            } else {
                iconView.visibility = android.view.View.GONE
            }
        }

        adView.setNativeAd(nativeAd)
    } catch (t: Throwable) {
        Log.w("PostNativeAdCard", "Populate NativeAdView exception: ${t.message}")
    }
}
