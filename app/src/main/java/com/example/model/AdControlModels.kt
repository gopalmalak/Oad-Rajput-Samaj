package com.example.model

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties

enum class AdType(val key: String, val labelHindi: String) {
    BANNER("banner", "बैनर विज्ञापन (Banner)"),
    INTERSTITIAL("interstitial", "इंटरस्टीशियल विज्ञापन (Interstitial)"),
    NATIVE("native", "नेटिव विज्ञापन (Native)")
}

@Keep
@IgnoreExtraProperties
data class RemoteAdControlConfig(
    val masterAdsEnabled: Boolean = true,
    val bannerEnabled: Boolean = true,
    val bannerAdUnitId: String = "",
    val interstitialEnabled: Boolean = false,
    val interstitialAdUnitId: String = "",
    val nativeEnabled: Boolean = false,
    val nativeAdUnitId: String = "",
    val autoRecoveryCooldownMinutes: Int = 30,
    val circuitResetNonce: Long = 0L,
    val lastUpdatedByUid: String = "",
    val lastUpdatedAtMillis: Long = 0L
) {
    fun isTypeEnabled(adType: AdType): Boolean {
        if (!masterAdsEnabled) return false
        return when (adType) {
            AdType.BANNER -> bannerEnabled
            AdType.INTERSTITIAL -> interstitialEnabled
            AdType.NATIVE -> nativeEnabled
        }
    }

    fun safeCooldownMinutes(): Int = autoRecoveryCooldownMinutes.coerceIn(5, 1440)
}

data class AdCircuitBreakerStatus(
    val adType: AdType,
    val crashCount: Int,
    val disabledUntilMs: Long,
    val isDisabledNow: Boolean,
    val remainingMinutes: Int
)
