package com.example.ui.components

import android.content.Context
import com.example.BuildConfig
import com.example.R
import com.example.model.AdMediationDefaults
import com.example.model.AdType

object AdConfig {
    const val ADS_ENABLED: Boolean = true
    const val SHOW_INTERSTITIAL_AFTER_REEL_UPLOAD: Boolean = true
    const val INTERSTITIAL_COOLDOWN_MS: Long = 60_000L // Default fallback (60 sec)
    const val INITIAL_AD_GRACE_MS: Long = 60_000L    // Default fallback

    // Permanent Production IDs (mirrored from AdMediationDefaults & res/values/strings.xml)
    const val DEFAULT_PROD_ADMOB_APP_ID = AdMediationDefaults.ADMOB_APP_ID
    private const val DEFAULT_PROD_BANNER_AD_UNIT_ID = AdMediationDefaults.ADMOB_BANNER_AD_UNIT_ID
    private const val DEFAULT_PROD_INTERSTITIAL_AD_UNIT_ID = AdMediationDefaults.ADMOB_INTERSTITIAL_AD_UNIT_ID
    private const val DEFAULT_PROD_NATIVE_AD_UNIT_ID = AdMediationDefaults.ADMOB_NATIVE_AD_UNIT_ID

    const val DEFAULT_META_APP_ID = AdMediationDefaults.META_APP_ID
    const val DEFAULT_INMOBI_ACCOUNT_ID = AdMediationDefaults.INMOBI_ACCOUNT_ID
    const val DEFAULT_INMOBI_APP_KEY = AdMediationDefaults.INMOBI_APP_KEY
    const val DEFAULT_INMOBI_BANNER_PLACEMENT_ID = AdMediationDefaults.INMOBI_BANNER_PLACEMENT_ID
    const val DEFAULT_INMOBI_INTERSTITIAL_PLACEMENT_ID = AdMediationDefaults.INMOBI_INTERSTITIAL_PLACEMENT_ID
    const val DEFAULT_INMOBI_NATIVE_PLACEMENT_ID = AdMediationDefaults.INMOBI_NATIVE_PLACEMENT_ID

    private val ADMOB_APP_ID_REGEX = Regex("^ca-app-pub-\\d{16}~\\d{10}$")
    private val AD_UNIT_ID_REGEX = Regex("^ca-app-pub-\\d{16}/\\d{10}$")
    private val NUMERIC_ID_REGEX = Regex("^\\d{6,25}$")
    private val INMOBI_ACCOUNT_ID_REGEX = Regex("^[a-fA-F0-9]{24,48}$")

    @Volatile private var resourceAdMobAppId: String = DEFAULT_PROD_ADMOB_APP_ID
    @Volatile private var resourceBannerId: String = DEFAULT_PROD_BANNER_AD_UNIT_ID
    @Volatile private var resourceInterstitialId: String = DEFAULT_PROD_INTERSTITIAL_AD_UNIT_ID
    @Volatile private var resourceNativeId: String = DEFAULT_PROD_NATIVE_AD_UNIT_ID
    @Volatile private var resourceMetaAppId: String = DEFAULT_META_APP_ID
    @Volatile private var resourceInMobiAccountId: String = DEFAULT_INMOBI_ACCOUNT_ID
    @Volatile private var resourceInMobiAppKey: String = DEFAULT_INMOBI_APP_KEY
    @Volatile private var resourceInMobiBannerPlacementId: String = DEFAULT_INMOBI_BANNER_PLACEMENT_ID
    @Volatile private var resourceInMobiInterstitialPlacementId: String = DEFAULT_INMOBI_INTERSTITIAL_PLACEMENT_ID
    @Volatile private var resourceInMobiNativePlacementId: String = DEFAULT_INMOBI_NATIVE_PLACEMENT_ID

    @Volatile private var remoteAdMobAppId: String = ""
    @Volatile private var remoteBannerId: String = ""
    @Volatile private var remoteInterstitialId: String = ""
    @Volatile private var remoteNativeId: String = ""
    @Volatile private var remoteMetaAppId: String = ""
    @Volatile private var remoteInMobiAccountId: String = ""
    @Volatile private var remoteInMobiAppKey: String = ""
    @Volatile private var remoteInMobiBannerPlacementId: String = ""
    @Volatile private var remoteInMobiInterstitialPlacementId: String = ""
    @Volatile private var remoteInMobiNativePlacementId: String = ""

    @Volatile
    private var resourcesLoaded: Boolean = false

    fun initFromResources(context: Context) {
        val appContext = context.applicationContext ?: context
        runCatching {
            val resAppId = appContext.getString(R.string.admob_app_id).trim()
            val resBanner = appContext.getString(R.string.admob_banner_ad_unit_id).trim()
            val resInterstitial = appContext.getString(R.string.admob_interstitial_ad_unit_id).trim()
            val resNative = appContext.getString(R.string.admob_native_ad_unit_id).trim()
            val resMeta = appContext.getString(R.string.meta_app_id).trim()
            val resInMobiAccount = appContext.getString(R.string.inmobi_account_id).trim()
            val resInMobiKey = appContext.getString(R.string.inmobi_app_key).trim()
            val resInMobiBanner = appContext.getString(R.string.inmobi_banner_placement_id).trim()
            val resInMobiInterstitial = appContext.getString(R.string.inmobi_interstitial_placement_id).trim()
            val resInMobiNative = appContext.getString(R.string.inmobi_native_placement_id).trim()

            if (isValidAdMobAppId(resAppId)) resourceAdMobAppId = resAppId
            if (isValidAdUnitId(resBanner)) resourceBannerId = resBanner
            if (isValidAdUnitId(resInterstitial)) resourceInterstitialId = resInterstitial
            if (isValidAdUnitId(resNative)) resourceNativeId = resNative
            if (isValidNumericId(resMeta)) resourceMetaAppId = resMeta
            if (isValidInMobiAccountId(resInMobiAccount)) resourceInMobiAccountId = resInMobiAccount
            if (isValidNumericId(resInMobiKey)) resourceInMobiAppKey = resInMobiKey
            if (isValidNumericId(resInMobiBanner)) resourceInMobiBannerPlacementId = resInMobiBanner
            if (isValidNumericId(resInMobiInterstitial)) resourceInMobiInterstitialPlacementId = resInMobiInterstitial
            if (isValidNumericId(resInMobiNative)) resourceInMobiNativePlacementId = resInMobiNative
            resourcesLoaded = true
        }
    }

    fun ensureResourcesLoaded(context: Context) {
        if (!resourcesLoaded) initFromResources(context)
    }

    fun isValidAdMobAppId(appId: String?): Boolean {
        val candidate = appId?.trim().orEmpty()
        return candidate.isNotEmpty() && ADMOB_APP_ID_REGEX.matches(candidate)
    }

    fun isValidAdUnitId(adUnitId: String?): Boolean {
        val candidate = adUnitId?.trim().orEmpty()
        return candidate.isNotEmpty() && AD_UNIT_ID_REGEX.matches(candidate)
    }

    fun isValidNumericId(value: String?): Boolean {
        val candidate = value?.trim().orEmpty()
        return candidate.isNotEmpty() && NUMERIC_ID_REGEX.matches(candidate)
    }

    fun isValidInMobiAccountId(accountId: String?): Boolean {
        val candidate = accountId?.trim().orEmpty()
        return candidate.isNotEmpty() && INMOBI_ACCOUNT_ID_REGEX.matches(candidate)
    }

    fun isDebugBuild(): Boolean = BuildConfig.DEBUG

    fun updateRemoteAdUnitIds(bannerId: String?, interstitialId: String?, nativeId: String?) {
        remoteBannerId = bannerId?.trim().takeIf { isValidAdUnitId(it) }.orEmpty()
        remoteInterstitialId = interstitialId?.trim().takeIf { isValidAdUnitId(it) }.orEmpty()
        remoteNativeId = nativeId?.trim().takeIf { isValidAdUnitId(it) }.orEmpty()
    }

    fun updateRemoteMediationIds(
        admobAppId: String?,
        metaAppId: String?,
        inmobiAccountId: String?,
        inmobiAppKey: String?,
        inmobiBannerPlacementId: String?,
        inmobiInterstitialPlacementId: String?,
        inmobiNativePlacementId: String?
    ) {
        remoteAdMobAppId = admobAppId?.trim().takeIf { isValidAdMobAppId(it) }.orEmpty()
        remoteMetaAppId = metaAppId?.trim().takeIf { isValidNumericId(it) }.orEmpty()
        remoteInMobiAccountId = inmobiAccountId?.trim().takeIf { isValidInMobiAccountId(it) }.orEmpty()
        remoteInMobiAppKey = inmobiAppKey?.trim().takeIf { isValidNumericId(it) }.orEmpty()
        remoteInMobiBannerPlacementId = inmobiBannerPlacementId?.trim().takeIf { isValidNumericId(it) }.orEmpty()
        remoteInMobiInterstitialPlacementId = inmobiInterstitialPlacementId?.trim().takeIf { isValidNumericId(it) }.orEmpty()
        remoteInMobiNativePlacementId = inmobiNativePlacementId?.trim().takeIf { isValidNumericId(it) }.orEmpty()
    }

    fun getAdMobAppId(): String {
        if (isValidAdMobAppId(remoteAdMobAppId)) return remoteAdMobAppId
        return if (isValidAdMobAppId(resourceAdMobAppId)) resourceAdMobAppId else DEFAULT_PROD_ADMOB_APP_ID
    }

    fun getBannerAdUnitId(): String {
        if (isValidAdUnitId(remoteBannerId)) return remoteBannerId
        val fallback = resourceBannerId
        return if (isValidAdUnitId(fallback)) fallback else DEFAULT_PROD_BANNER_AD_UNIT_ID
    }

    fun getInterstitialAdUnitId(): String {
        if (isValidAdUnitId(remoteInterstitialId)) return remoteInterstitialId
        val fallback = resourceInterstitialId
        return if (isValidAdUnitId(fallback)) fallback else DEFAULT_PROD_INTERSTITIAL_AD_UNIT_ID
    }

    fun getNativeAdUnitId(): String {
        if (isValidAdUnitId(remoteNativeId)) return remoteNativeId
        val fallback = resourceNativeId
        return if (isValidAdUnitId(fallback)) fallback else DEFAULT_PROD_NATIVE_AD_UNIT_ID
    }

    fun getMetaAppId(): String {
        if (isValidNumericId(remoteMetaAppId)) return remoteMetaAppId
        return if (isValidNumericId(resourceMetaAppId)) resourceMetaAppId else DEFAULT_META_APP_ID
    }

    fun getInMobiAccountId(): String {
        if (isValidInMobiAccountId(remoteInMobiAccountId)) return remoteInMobiAccountId
        return if (isValidInMobiAccountId(resourceInMobiAccountId)) resourceInMobiAccountId else DEFAULT_INMOBI_ACCOUNT_ID
    }

    fun getInMobiAppKey(): String {
        if (isValidNumericId(remoteInMobiAppKey)) return remoteInMobiAppKey
        return if (isValidNumericId(resourceInMobiAppKey)) resourceInMobiAppKey else DEFAULT_INMOBI_APP_KEY
    }

    fun getInMobiPlacementId(adType: AdType): String = when (adType) {
        AdType.BANNER -> when {
            isValidNumericId(remoteInMobiBannerPlacementId) -> remoteInMobiBannerPlacementId
            isValidNumericId(resourceInMobiBannerPlacementId) -> resourceInMobiBannerPlacementId
            else -> DEFAULT_INMOBI_BANNER_PLACEMENT_ID
        }
        AdType.INTERSTITIAL -> when {
            isValidNumericId(remoteInMobiInterstitialPlacementId) -> remoteInMobiInterstitialPlacementId
            isValidNumericId(resourceInMobiInterstitialPlacementId) -> resourceInMobiInterstitialPlacementId
            else -> DEFAULT_INMOBI_INTERSTITIAL_PLACEMENT_ID
        }
        AdType.NATIVE -> when {
            isValidNumericId(remoteInMobiNativePlacementId) -> remoteInMobiNativePlacementId
            isValidNumericId(resourceInMobiNativePlacementId) -> resourceInMobiNativePlacementId
            else -> DEFAULT_INMOBI_NATIVE_PLACEMENT_ID
        }
    }
}
