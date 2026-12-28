package com.example.model

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties
import org.json.JSONArray
import org.json.JSONObject

enum class AdType(val key: String, val labelHindi: String) {
    BANNER("banner", "बैनर विज्ञापन (Banner)"),
    INTERSTITIAL("interstitial", "इंटरस्टीशियल विज्ञापन (Interstitial)"),
    NATIVE("native", "नेटिव विज्ञापन (Native)")
}

enum class AdNetwork(val key: String, val labelHindi: String, val shortLabel: String) {
    ADMOB("admob", "Google AdMob (प्राथमिक व मध्यस्थता)", "AdMob"),
    META("meta", "Meta Audience Network (Bidding)", "Meta"),
    INMOBI("inmobi", "InMobi (Bidding व Fallback)", "InMobi");

    companion object {
        fun fromKey(raw: String?): AdNetwork? {
            val normalized = raw?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull {
                it.key == normalized || it.name.lowercase() == normalized
            }
        }
    }
}

/**
 * Permanent production default Ads IDs for Oad Rajput Samaj
 * Package: com.aistudio.oadrajputsamaj.kxmzpq | Developer: DmGm
 *
 * These values survive every app update/rebuild and serve as the offline/fallback
 * configuration whenever Firestore `admin_config/ad_control` is unreachable or blank.
 */
object AdMediationDefaults {
    const val DEVELOPER_NAME = "DmGm"
    const val PACKAGE_NAME = "com.aistudio.oadrajputsamaj.kxmzpq"

    // Google AdMob
    const val ADMOB_APP_ID = "ca-app-pub-4698236314295289~8792021865"
    const val ADMOB_BANNER_AD_UNIT_ID = "ca-app-pub-4698236314295289/3477657995"
    const val ADMOB_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-4698236314295289/6418780987"
    const val ADMOB_NATIVE_AD_UNIT_ID = "ca-app-pub-4698236314295289/2550679006"

    // Meta Audience Network
    const val META_APP_ID = "2538153016711859"

    // InMobi
    const val INMOBI_ACCOUNT_ID = "bc0723d29d3d4fa3ab9d18fc80a55cfc"
    const val INMOBI_APP_KEY = "10000275365"
    const val INMOBI_BANNER_PLACEMENT_ID = "10000948705"
    const val INMOBI_INTERSTITIAL_PLACEMENT_ID = "10000948704"
    const val INMOBI_NATIVE_PLACEMENT_ID = "10000948703"

    // Default Bidding / Mediation waterfall order
    val MEDIATION_ORDER: List<String> = listOf("admob", "meta", "inmobi")
}

@Keep
@IgnoreExtraProperties
data class RemoteAdControlConfig(
    val masterAdsEnabled: Boolean = true,
    // Network-level switches
    val admobEnabled: Boolean = true,
    val metaEnabled: Boolean = true,
    val inmobiEnabled: Boolean = true,
    // Format-level switches
    val bannerEnabled: Boolean = true,
    val bannerAdUnitId: String = AdMediationDefaults.ADMOB_BANNER_AD_UNIT_ID,
    val interstitialEnabled: Boolean = true,
    val interstitialAdUnitId: String = AdMediationDefaults.ADMOB_INTERSTITIAL_AD_UNIT_ID,
    val nativeEnabled: Boolean = true,
    val nativeAdUnitId: String = AdMediationDefaults.ADMOB_NATIVE_AD_UNIT_ID,
    // Permanent Mediation App / Account / Placement IDs
    val admobAppId: String = AdMediationDefaults.ADMOB_APP_ID,
    val metaAppId: String = AdMediationDefaults.META_APP_ID,
    val inmobiAccountId: String = AdMediationDefaults.INMOBI_ACCOUNT_ID,
    val inmobiAppKey: String = AdMediationDefaults.INMOBI_APP_KEY,
    val inmobiBannerPlacementId: String = AdMediationDefaults.INMOBI_BANNER_PLACEMENT_ID,
    val inmobiInterstitialPlacementId: String = AdMediationDefaults.INMOBI_INTERSTITIAL_PLACEMENT_ID,
    val inmobiNativePlacementId: String = AdMediationDefaults.INMOBI_NATIVE_PLACEMENT_ID,
    // Mediation order & safety guard
    val mediationOrder: List<String> = AdMediationDefaults.MEDIATION_ORDER,
    val testModeEnabled: Boolean = false,
    // Frequency & cooldown controls
    val startupAdGraceDelaySeconds: Int = 20,
    val autoRecoveryCooldownMinutes: Int = 5,
    val interstitialCooldownSeconds: Int = 60,
    val interstitialClickThreshold: Int = 3,
    val nativeAdEveryNPosts: Int = 5,
    val bannerRefreshSeconds: Int = 60,
    val circuitResetNonce: Long = 0L,
    // Audit metadata
    val lastUpdatedByUid: String = "",
    val lastUpdatedByEmail: String = "",
    val lastUpdatedAtMillis: Long = 0L,
    val lastAuditSummary: String = ""
) {
    fun isNetworkEnabled(network: AdNetwork): Boolean {
        if (!masterAdsEnabled) return false
        return when (network) {
            AdNetwork.ADMOB -> admobEnabled
            AdNetwork.META -> metaEnabled
            AdNetwork.INMOBI -> inmobiEnabled
        }
    }

    fun isAnyNetworkEnabled(): Boolean = masterAdsEnabled && (admobEnabled || metaEnabled || inmobiEnabled)

    fun isTypeEnabled(adType: AdType): Boolean {
        if (!isAnyNetworkEnabled()) return false
        return when (adType) {
            AdType.BANNER -> bannerEnabled
            AdType.INTERSTITIAL -> interstitialEnabled
            AdType.NATIVE -> nativeEnabled
        }
    }

    fun orderedEnabledNetworks(): List<AdNetwork> {
        if (!masterAdsEnabled) return emptyList()
        val parsed = mediationOrder.mapNotNull { AdNetwork.fromKey(it) }.distinct()
        val complete = (parsed + AdNetwork.entries).distinct()
        return complete.filter { isNetworkEnabled(it) }
    }

    fun effectiveAdMobAppId(): String = admobAppId.trim().ifBlank { AdMediationDefaults.ADMOB_APP_ID }
    fun effectiveBannerAdUnitId(): String = bannerAdUnitId.trim().ifBlank { AdMediationDefaults.ADMOB_BANNER_AD_UNIT_ID }
    fun effectiveInterstitialAdUnitId(): String = interstitialAdUnitId.trim().ifBlank { AdMediationDefaults.ADMOB_INTERSTITIAL_AD_UNIT_ID }
    fun effectiveNativeAdUnitId(): String = nativeAdUnitId.trim().ifBlank { AdMediationDefaults.ADMOB_NATIVE_AD_UNIT_ID }
    fun effectiveMetaAppId(): String = metaAppId.trim().ifBlank { AdMediationDefaults.META_APP_ID }
    fun effectiveInMobiAccountId(): String = inmobiAccountId.trim().ifBlank { AdMediationDefaults.INMOBI_ACCOUNT_ID }
    fun effectiveInMobiAppKey(): String = inmobiAppKey.trim().ifBlank { AdMediationDefaults.INMOBI_APP_KEY }
    fun effectiveInMobiPlacementId(adType: AdType): String = when (adType) {
        AdType.BANNER -> inmobiBannerPlacementId.trim().ifBlank { AdMediationDefaults.INMOBI_BANNER_PLACEMENT_ID }
        AdType.INTERSTITIAL -> inmobiInterstitialPlacementId.trim().ifBlank { AdMediationDefaults.INMOBI_INTERSTITIAL_PLACEMENT_ID }
        AdType.NATIVE -> inmobiNativePlacementId.trim().ifBlank { AdMediationDefaults.INMOBI_NATIVE_PLACEMENT_ID }
    }

    fun safeStartupDelaySeconds(): Int = startupAdGraceDelaySeconds.coerceIn(0, 300)
    fun safeCooldownMinutes(): Int = autoRecoveryCooldownMinutes.coerceIn(5, 1440)
    fun safeInterstitialCooldownSeconds(): Int = interstitialCooldownSeconds.coerceIn(10, 7200)
    fun safeInterstitialClickThreshold(): Int = interstitialClickThreshold.coerceIn(1, 50)
    fun safeNativeAdEveryNPosts(): Int = nativeAdEveryNPosts.coerceIn(1, 50)
    fun safeBannerRefreshSeconds(): Int = bannerRefreshSeconds.coerceIn(15, 3600)

    fun withPermanentDefaults(): RemoteAdControlConfig = copy(
        masterAdsEnabled = true,
        admobEnabled = true,
        metaEnabled = true,
        inmobiEnabled = true,
        bannerEnabled = true,
        interstitialEnabled = true,
        nativeEnabled = true,
        admobAppId = AdMediationDefaults.ADMOB_APP_ID,
        bannerAdUnitId = AdMediationDefaults.ADMOB_BANNER_AD_UNIT_ID,
        interstitialAdUnitId = AdMediationDefaults.ADMOB_INTERSTITIAL_AD_UNIT_ID,
        nativeAdUnitId = AdMediationDefaults.ADMOB_NATIVE_AD_UNIT_ID,
        metaAppId = AdMediationDefaults.META_APP_ID,
        inmobiAccountId = AdMediationDefaults.INMOBI_ACCOUNT_ID,
        inmobiAppKey = AdMediationDefaults.INMOBI_APP_KEY,
        inmobiBannerPlacementId = AdMediationDefaults.INMOBI_BANNER_PLACEMENT_ID,
        inmobiInterstitialPlacementId = AdMediationDefaults.INMOBI_INTERSTITIAL_PLACEMENT_ID,
        inmobiNativePlacementId = AdMediationDefaults.INMOBI_NATIVE_PLACEMENT_ID,
        mediationOrder = AdMediationDefaults.MEDIATION_ORDER,
        testModeEnabled = false,
        startupAdGraceDelaySeconds = 20,
        autoRecoveryCooldownMinutes = 5,
        interstitialCooldownSeconds = 60,
        interstitialClickThreshold = 3,
        nativeAdEveryNPosts = 5,
        bannerRefreshSeconds = 60
    )

    fun toJsonString(prettyPrint: Boolean = false): String {
        val json = JSONObject().apply {
            put("masterAdsEnabled", masterAdsEnabled)
            put("networks", JSONObject().apply {
                put("admobEnabled", admobEnabled)
                put("metaEnabled", metaEnabled)
                put("inmobiEnabled", inmobiEnabled)
            })
            put("formats", JSONObject().apply {
                put("bannerEnabled", bannerEnabled)
                put("interstitialEnabled", interstitialEnabled)
                put("nativeEnabled", nativeEnabled)
            })
            put("ids", JSONObject().apply {
                put("admobAppId", effectiveAdMobAppId())
                put("admobBannerAdUnitId", effectiveBannerAdUnitId())
                put("admobInterstitialAdUnitId", effectiveInterstitialAdUnitId())
                put("admobNativeAdUnitId", effectiveNativeAdUnitId())
                put("metaAppId", effectiveMetaAppId())
                put("inmobiAccountId", effectiveInMobiAccountId())
                put("inmobiAppKey", effectiveInMobiAppKey())
                put("inmobiBannerPlacementId", effectiveInMobiPlacementId(AdType.BANNER))
                put("inmobiInterstitialPlacementId", effectiveInMobiPlacementId(AdType.INTERSTITIAL))
                put("inmobiNativePlacementId", effectiveInMobiPlacementId(AdType.NATIVE))
            })
            put("mediationOrder", JSONArray(mediationOrder.ifEmpty { AdMediationDefaults.MEDIATION_ORDER }))
            put("testModeEnabled", testModeEnabled)
            put("frequency", JSONObject().apply {
                put("startupAdGraceDelaySeconds", safeStartupDelaySeconds())
                put("interstitialCooldownSeconds", safeInterstitialCooldownSeconds())
                put("interstitialClickThreshold", safeInterstitialClickThreshold())
                put("nativeAdEveryNPosts", safeNativeAdEveryNPosts())
                put("bannerRefreshSeconds", safeBannerRefreshSeconds())
                put("autoRecoveryCooldownMinutes", safeCooldownMinutes())
            })
            put("audit", JSONObject().apply {
                put("lastUpdatedByUid", lastUpdatedByUid)
                put("lastUpdatedByEmail", lastUpdatedByEmail)
                put("lastUpdatedAtMillis", lastUpdatedAtMillis)
                put("lastAuditSummary", lastAuditSummary)
            })
        }
        return if (prettyPrint) json.toString(2) else json.toString()
    }

    companion object {
        fun fromJsonString(rawJson: String?): RemoteAdControlConfig? {
            if (rawJson.isNullOrBlank()) return null
            return runCatching {
                val root = JSONObject(rawJson)
                val networks = root.optJSONObject("networks")
                val formats = root.optJSONObject("formats")
                val ids = root.optJSONObject("ids")
                val frequency = root.optJSONObject("frequency")
                val audit = root.optJSONObject("audit")
                val orderArr = root.optJSONArray("mediationOrder")
                val parsedOrder = buildList {
                    if (orderArr != null) {
                        for (i in 0 until orderArr.length()) {
                            val item = orderArr.optString(i).trim().lowercase()
                            if (AdNetwork.fromKey(item) != null) add(item)
                        }
                    }
                }.ifEmpty { AdMediationDefaults.MEDIATION_ORDER }

                RemoteAdControlConfig(
                    masterAdsEnabled = root.optBoolean("masterAdsEnabled", true),
                    admobEnabled = networks?.optBoolean("admobEnabled", true) ?: root.optBoolean("admobEnabled", true),
                    metaEnabled = networks?.optBoolean("metaEnabled", true) ?: root.optBoolean("metaEnabled", true),
                    inmobiEnabled = networks?.optBoolean("inmobiEnabled", true) ?: root.optBoolean("inmobiEnabled", true),
                    bannerEnabled = formats?.optBoolean("bannerEnabled", true) ?: root.optBoolean("bannerEnabled", true),
                    interstitialEnabled = formats?.optBoolean("interstitialEnabled", true) ?: root.optBoolean("interstitialEnabled", true),
                    nativeEnabled = formats?.optBoolean("nativeEnabled", true) ?: root.optBoolean("nativeEnabled", true),
                    admobAppId = ids?.optString("admobAppId").orEmpty().ifBlank { AdMediationDefaults.ADMOB_APP_ID },
                    bannerAdUnitId = ids?.optString("admobBannerAdUnitId").orEmpty().ifBlank { AdMediationDefaults.ADMOB_BANNER_AD_UNIT_ID },
                    interstitialAdUnitId = ids?.optString("admobInterstitialAdUnitId").orEmpty().ifBlank { AdMediationDefaults.ADMOB_INTERSTITIAL_AD_UNIT_ID },
                    nativeAdUnitId = ids?.optString("admobNativeAdUnitId").orEmpty().ifBlank { AdMediationDefaults.ADMOB_NATIVE_AD_UNIT_ID },
                    metaAppId = ids?.optString("metaAppId").orEmpty().ifBlank { AdMediationDefaults.META_APP_ID },
                    inmobiAccountId = ids?.optString("inmobiAccountId").orEmpty().ifBlank { AdMediationDefaults.INMOBI_ACCOUNT_ID },
                    inmobiAppKey = ids?.optString("inmobiAppKey").orEmpty().ifBlank { AdMediationDefaults.INMOBI_APP_KEY },
                    inmobiBannerPlacementId = ids?.optString("inmobiBannerPlacementId").orEmpty().ifBlank { AdMediationDefaults.INMOBI_BANNER_PLACEMENT_ID },
                    inmobiInterstitialPlacementId = ids?.optString("inmobiInterstitialPlacementId").orEmpty().ifBlank { AdMediationDefaults.INMOBI_INTERSTITIAL_PLACEMENT_ID },
                    inmobiNativePlacementId = ids?.optString("inmobiNativePlacementId").orEmpty().ifBlank { AdMediationDefaults.INMOBI_NATIVE_PLACEMENT_ID },
                    mediationOrder = parsedOrder,
                    testModeEnabled = root.optBoolean("testModeEnabled", false),
                    startupAdGraceDelaySeconds = (frequency?.optInt("startupAdGraceDelaySeconds", 20) ?: 20).coerceIn(0, 300),
                    interstitialCooldownSeconds = (frequency?.optInt("interstitialCooldownSeconds", 60) ?: 60).coerceIn(10, 7200),
                    interstitialClickThreshold = (frequency?.optInt("interstitialClickThreshold", 3) ?: 3).coerceIn(1, 50),
                    nativeAdEveryNPosts = (frequency?.optInt("nativeAdEveryNPosts", 5) ?: 5).coerceIn(1, 50),
                    bannerRefreshSeconds = (frequency?.optInt("bannerRefreshSeconds", 60) ?: 60).coerceIn(15, 3600),
                    autoRecoveryCooldownMinutes = (frequency?.optInt("autoRecoveryCooldownMinutes", 5) ?: 5).coerceIn(5, 1440),
                    lastUpdatedByUid = audit?.optString("lastUpdatedByUid").orEmpty(),
                    lastUpdatedByEmail = audit?.optString("lastUpdatedByEmail").orEmpty(),
                    lastUpdatedAtMillis = audit?.optLong("lastUpdatedAtMillis", 0L) ?: 0L,
                    lastAuditSummary = audit?.optString("lastAuditSummary").orEmpty()
                )
            }.getOrNull()
        }
    }
}

data class AdCircuitBreakerStatus(
    val adType: AdType,
    val crashCount: Int,
    val disabledUntilMs: Long,
    val isDisabledNow: Boolean,
    val remainingMinutes: Int,
    val noFillSoftSkipCount: Int = 0
)

data class AdConfigAuditEntry(
    val id: String = "",
    val action: String = "AD_MEDIATION_CONFIG_UPDATE",
    val summary: String = "",
    val adminUid: String = "",
    val adminEmail: String = "",
    val timestampMillis: Long = 0L
)
