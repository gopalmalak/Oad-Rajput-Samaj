package com.example.model

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties
import org.json.JSONObject

@Keep
@IgnoreExtraProperties
data class AppRuntimeConfig(
    val disableOfficialAppCard: Boolean = false,
    val disableSocialAvatars: Boolean = false,
    val forceSafeMode: Boolean = false,
    val disableReferralPopup: Boolean = false,
    val clearCacheNonce: Long = 0L,
    val adsMasterEnabled: Boolean = true,
    val admobEnabled: Boolean = true,
    val metaEnabled: Boolean = true,
    val inmobiEnabled: Boolean = true,
    val bannerEnabled: Boolean = true,
    val interstitialEnabled: Boolean = true,
    val nativeEnabled: Boolean = true,
    val lastUpdatedByUid: String = "",
    val lastUpdatedByEmail: String = "",
    val lastUpdatedAtMillis: Long = 0L,
    val lastAuditSummary: String = ""
) {
    fun toJsonString(prettyPrint: Boolean = false): String {
        val json = JSONObject().apply {
            put("disableOfficialAppCard", disableOfficialAppCard)
            put("disableSocialAvatars", disableSocialAvatars)
            put("forceSafeMode", forceSafeMode)
            put("disableReferralPopup", disableReferralPopup)
            put("clearCacheNonce", clearCacheNonce)
            put("adsMasterEnabled", adsMasterEnabled)
            put("admobEnabled", admobEnabled)
            put("metaEnabled", metaEnabled)
            put("inmobiEnabled", inmobiEnabled)
            put("bannerEnabled", bannerEnabled)
            put("interstitialEnabled", interstitialEnabled)
            put("nativeEnabled", nativeEnabled)
            put("lastUpdatedByUid", lastUpdatedByUid)
            put("lastUpdatedByEmail", lastUpdatedByEmail)
            put("lastUpdatedAtMillis", lastUpdatedAtMillis)
            put("lastAuditSummary", lastAuditSummary)
        }
        return if (prettyPrint) json.toString(2) else json.toString()
    }

    companion object {
        fun fromJsonString(rawJson: String?): AppRuntimeConfig? {
            if (rawJson.isNullOrBlank()) return null
            return runCatching {
                val root = JSONObject(rawJson)
                AppRuntimeConfig(
                    disableOfficialAppCard = root.optBoolean("disableOfficialAppCard", false),
                    disableSocialAvatars = root.optBoolean("disableSocialAvatars", false),
                    forceSafeMode = root.optBoolean("forceSafeMode", false),
                    disableReferralPopup = root.optBoolean("disableReferralPopup", false),
                    clearCacheNonce = root.optLong("clearCacheNonce", 0L),
                    adsMasterEnabled = root.optBoolean("adsMasterEnabled", true),
                    admobEnabled = root.optBoolean("admobEnabled", true),
                    metaEnabled = root.optBoolean("metaEnabled", true),
                    inmobiEnabled = root.optBoolean("inmobiEnabled", true),
                    bannerEnabled = root.optBoolean("bannerEnabled", true),
                    interstitialEnabled = root.optBoolean("interstitialEnabled", true),
                    nativeEnabled = root.optBoolean("nativeEnabled", true),
                    lastUpdatedByUid = root.optString("lastUpdatedByUid").orEmpty(),
                    lastUpdatedByEmail = root.optString("lastUpdatedByEmail").orEmpty(),
                    lastUpdatedAtMillis = root.optLong("lastUpdatedAtMillis", 0L),
                    lastAuditSummary = root.optString("lastAuditSummary").orEmpty()
                )
            }.getOrNull()
        }
    }
}
