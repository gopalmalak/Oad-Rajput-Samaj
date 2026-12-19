package com.example.ui.components

import com.example.BuildConfig

object AdConfig {
    const val ADS_ENABLED: Boolean = true
    const val SHOW_INTERSTITIAL_AFTER_REEL_UPLOAD: Boolean = true
    const val INTERSTITIAL_COOLDOWN_MS: Long = 180_000L // 3 minutes (changeable between 2 and 5 minutes)
    const val INITIAL_AD_GRACE_MS: Long = 60_000L    // 1 minute grace period during session start

    // Official Google Test IDs vs Production IDs
    private const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    private const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"

    private const val PROD_BANNER_AD_UNIT_ID = "ca-app-pub-4698236314295289/6418780987"
    private const val PROD_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-4698236314295289/8792021865"

    private val AD_UNIT_ID_REGEX = Regex("^ca-app-pub-\\d{16}/\\d{10}$")

    fun isValidAdUnitId(adUnitId: String?): Boolean {
        val candidate = adUnitId?.trim().orEmpty()
        return candidate.isNotEmpty() && AD_UNIT_ID_REGEX.matches(candidate)
    }

    fun getBannerAdUnitId(): String {
        val candidate = if (BuildConfig.DEBUG) TEST_BANNER_AD_UNIT_ID else PROD_BANNER_AD_UNIT_ID
        return if (isValidAdUnitId(candidate)) candidate else ""
    }

    fun getInterstitialAdUnitId(): String {
        val candidate = if (BuildConfig.DEBUG) TEST_INTERSTITIAL_AD_UNIT_ID else PROD_INTERSTITIAL_AD_UNIT_ID
        return if (isValidAdUnitId(candidate)) candidate else ""
    }
}
