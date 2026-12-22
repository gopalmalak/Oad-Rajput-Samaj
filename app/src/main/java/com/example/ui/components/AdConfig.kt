package com.example.ui.components

import android.content.Context
import com.example.BuildConfig
import com.example.R

object AdConfig {
    const val ADS_ENABLED: Boolean = true
    const val SHOW_INTERSTITIAL_AFTER_REEL_UPLOAD: Boolean = true
    const val INTERSTITIAL_COOLDOWN_MS: Long = 180_000L // Default fallback
    const val INITIAL_AD_GRACE_MS: Long = 60_000L    // Default fallback

    // Official Google Test IDs (used only in DEBUG builds to protect against invalid traffic)
    private const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    private const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    private const val TEST_NATIVE_AD_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"

    // Permanent Production IDs (mirrored from res/values/strings.xml so they never reset after updates)
    private const val DEFAULT_PROD_BANNER_AD_UNIT_ID = "ca-app-pub-4698236314295289/3477657995"
    private const val DEFAULT_PROD_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-4698236314295289/6418780987"
    private const val DEFAULT_PROD_NATIVE_AD_UNIT_ID = "ca-app-pub-4698236314295289/2550679006"

    private val AD_UNIT_ID_REGEX = Regex("^ca-app-pub-\\d{16}/\\d{10}$")

    @Volatile
    private var resourceBannerId: String = DEFAULT_PROD_BANNER_AD_UNIT_ID
    @Volatile
    private var resourceInterstitialId: String = DEFAULT_PROD_INTERSTITIAL_AD_UNIT_ID
    @Volatile
    private var resourceNativeId: String = DEFAULT_PROD_NATIVE_AD_UNIT_ID

    @Volatile
    private var remoteBannerId: String = ""
    @Volatile
    private var remoteInterstitialId: String = ""
    @Volatile
    private var remoteNativeId: String = ""

    @Volatile
    private var resourcesLoaded: Boolean = false

    fun initFromResources(context: Context) {
        val appContext = context.applicationContext ?: context
        runCatching {
            val resBanner = appContext.getString(R.string.admob_banner_ad_unit_id).trim()
            val resInterstitial = appContext.getString(R.string.admob_interstitial_ad_unit_id).trim()
            val resNative = appContext.getString(R.string.admob_native_ad_unit_id).trim()
            if (isValidAdUnitId(resBanner)) resourceBannerId = resBanner
            if (isValidAdUnitId(resInterstitial)) resourceInterstitialId = resInterstitial
            if (isValidAdUnitId(resNative)) resourceNativeId = resNative
            resourcesLoaded = true
        }
    }

    fun ensureResourcesLoaded(context: Context) {
        if (!resourcesLoaded) initFromResources(context)
    }

    fun isValidAdUnitId(adUnitId: String?): Boolean {
        val candidate = adUnitId?.trim().orEmpty()
        return candidate.isNotEmpty() && AD_UNIT_ID_REGEX.matches(candidate)
    }

    fun updateRemoteAdUnitIds(bannerId: String?, interstitialId: String?, nativeId: String?) {
        remoteBannerId = bannerId?.trim().takeIf { isValidAdUnitId(it) }.orEmpty()
        remoteInterstitialId = interstitialId?.trim().takeIf { isValidAdUnitId(it) }.orEmpty()
        remoteNativeId = nativeId?.trim().takeIf { isValidAdUnitId(it) }.orEmpty()
    }

    fun getBannerAdUnitId(): String {
        if (isValidAdUnitId(remoteBannerId)) return remoteBannerId
        val fallback = if (BuildConfig.DEBUG) TEST_BANNER_AD_UNIT_ID else resourceBannerId
        return if (isValidAdUnitId(fallback)) fallback else DEFAULT_PROD_BANNER_AD_UNIT_ID
    }

    fun getInterstitialAdUnitId(): String {
        if (isValidAdUnitId(remoteInterstitialId)) return remoteInterstitialId
        val fallback = if (BuildConfig.DEBUG) TEST_INTERSTITIAL_AD_UNIT_ID else resourceInterstitialId
        return if (isValidAdUnitId(fallback)) fallback else DEFAULT_PROD_INTERSTITIAL_AD_UNIT_ID
    }

    fun getNativeAdUnitId(): String {
        if (isValidAdUnitId(remoteNativeId)) return remoteNativeId
        val fallback = if (BuildConfig.DEBUG) TEST_NATIVE_AD_UNIT_ID else resourceNativeId
        return if (isValidAdUnitId(fallback)) fallback else DEFAULT_PROD_NATIVE_AD_UNIT_ID
    }
}
