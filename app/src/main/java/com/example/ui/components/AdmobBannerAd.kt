package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.SoftGoldCream
import com.example.ui.theme.TextMutedBrown
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

/**
 * Google AdMob Centralized Configuration.
 * Defaults to Google's official Test Ad IDs for safe development and preview.
 * Replace [productionBannerAdUnitId] with your official production ID when releasing on Google Play.
 */
object AdMobConfig {
    // Official Google Test IDs (Never click production ads during development)
    const val TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"

    // Set your production AdMob Banner Unit ID here before publishing
    var productionBannerAdUnitId: String? = null

    val activeBannerAdUnitId: String
        get() = productionBannerAdUnitId ?: TEST_BANNER_AD_UNIT_ID
}

/**
 * Reusable Jetpack Compose Google AdMob Banner Ad component.
 * Integrates [AndroidView] with [AdView] and applies standard Material 3
 * Rajput aesthetic borders with official Play Store ad compliance labeling.
 */
@Composable
fun AdmobBannerAd(
    modifier: Modifier = Modifier,
    adUnitId: String = AdMobConfig.activeBannerAdUnitId,
    adSize: AdSize = AdSize.BANNER
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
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
            // Google Play policy compliant ad indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "प्रायोजित • SPONSORED",
                    color = TextMutedBrown,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Ad",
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
                    factory = { context ->
                        AdView(context).apply {
                            setAdSize(adSize)
                            this.adUnitId = adUnitId
                            loadAd(AdRequest.Builder().build())
                        }
                    }
                )
            }
        }
    }
}
