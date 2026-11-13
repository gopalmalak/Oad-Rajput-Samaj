package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.SoftGoldCream
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

/**
 * Google AdMob Centralized Configuration.
 * Conforms to Google Play Ads Policy:
 * - Test mode enabled by default to prevent policy strikes during QA/review.
 * - Centralized production Ad Unit ID constant.
 */
object AdMobConfig {
    // Flag to ensure test ads are served safely during development & pre-release testing
    const val IS_TEST_MODE: Boolean = true

    // Official Google Test IDs (Safe for testing and Google review teams)
    const val TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"

    // Set production AdMob Banner Unit ID when publishing to production
    const val PRODUCTION_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"

    var customProductionBannerAdUnitId: String? = null

    val activeBannerAdUnitId: String
        get() = if (IS_TEST_MODE) {
            TEST_BANNER_AD_UNIT_ID
        } else {
            customProductionBannerAdUnitId ?: PRODUCTION_BANNER_AD_UNIT_ID
        }
}

/**
 * Reusable Jetpack Compose Google AdMob Banner Ad component.
 * Integrates [AndroidView] with [AdView] and applies standard Material 3
 * Rajput aesthetic borders with official Play Store ad compliance labeling.
 * Features safe margins (12.dp top/bottom) to prevent accidental clicks.
 */
@Composable
fun AdmobBannerAd(
    modifier: Modifier = Modifier,
    adUnitId: String = AdMobConfig.activeBannerAdUnitId,
    adSize: AdSize = AdSize.BANNER
) {
    val context = LocalContext.current
    var isAdLoaded by remember { mutableStateOf(false) }
    var adLoadError by remember { mutableStateOf<String?>(null) }
    var currentAdView by remember { mutableStateOf<AdView?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            try {
                currentAdView?.destroy()
            } catch (e: Exception) {
                // Ignore disposal errors
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("admob_banner_container"),
        shape = RoundedCornerShape(12.dp),
        color = SoftGoldCream.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // Google Play policy compliant ad indicator (clear label to avoid accidental clicks)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "विज्ञापन (Advertisement) • प्रायोजित",
                    color = TextMutedBrown,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = if (isAdLoaded) "Ad" else "ओड समाज प्रायोजक",
                    color = TextMutedBrown,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    modifier = Modifier.testTag("admob_ad_view"),
                    factory = { ctx ->
                        AdView(ctx).apply {
                            setAdSize(adSize)
                            this.adUnitId = adUnitId
                            this.adListener = object : AdListener() {
                                override fun onAdLoaded() {
                                    super.onAdLoaded()
                                    isAdLoaded = true
                                    adLoadError = null
                                }

                                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                                    super.onAdFailedToLoad(loadAdError)
                                    isAdLoaded = false
                                    adLoadError = loadAdError.message
                                    android.util.Log.w("AdmobBannerAd", "Ad load warning: ${loadAdError.message} (Code: ${loadAdError.code})")
                                }
                            }
                            try {
                                val adRequest = AdRequest.Builder().build()
                                loadAd(adRequest)
                            } catch (e: Exception) {
                                android.util.Log.w("AdmobBannerAd", "Ad request error: ${e.message}")
                            }
                            currentAdView = this
                        }
                    }
                )

                // Fallback banner for offline/emulator environments when ad cannot be served
                if (adLoadError != null && !isAdLoaded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🚩 ओड क्षत्रिय समाज व्यापार एवं सेवा मंडल 🚩",
                            color = TextDarkBrown,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "समाज बंधुओं के व्यापार व प्रतिष्ठान को बढ़ावा दें",
                            color = TextMutedBrown,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * Convenience alias for [AdmobBannerAd].
 */
@Composable
fun AdMobBannerView(
    modifier: Modifier = Modifier,
    adUnitId: String = AdMobConfig.activeBannerAdUnitId,
    adSize: AdSize = AdSize.BANNER
) {
    AdmobBannerAd(
        modifier = modifier,
        adUnitId = adUnitId,
        adSize = adSize
    )
}
