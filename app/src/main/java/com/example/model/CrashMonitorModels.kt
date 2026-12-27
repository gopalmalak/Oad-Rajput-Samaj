package com.example.model

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class AppErrorLogEntry(
    val id: String = "",
    val screenName: String = "",
    val featureName: String = "App",
    val errorType: String = "HANDLED", // "UNCAUGHT_CRASH" or "HANDLED"
    val message: String = "",
    val stackTrace: String = "",
    val appVersion: String = "",
    val deviceModel: String = "",
    val userId: String = "",
    val timestampMillis: Long = 0L,
    val timestampLabelHindi: String = "",
    val resolved: Boolean = false,
    val resolvedByUid: String = ""
)

@Keep
@IgnoreExtraProperties
data class AppRemoteControlConfig(
    val disabledFeatures: Map<String, Boolean> = emptyMap(),
    val safeModeEnabled: Boolean = false,
    val cacheClearNonce: Long = 0L,
    val lastUpdatedByUid: String = "",
    val lastUpdatedAtMillis: Long = 0L
) {
    fun isFeatureDisabled(featureKey: String): Boolean {
        val target = featureKey.trim()
        if (target.isBlank()) return false
        return disabledFeatures.entries.any { (key, value) ->
            value && key.equals(target, ignoreCase = true)
        }
    }
}

data class ErrorGroupSummary(
    val groupKey: String,
    val screenName: String,
    val featureName: String,
    val count: Int,
    val unresolvedCount: Int,
    val hasUncaughtCrash: Boolean,
    val latestError: AppErrorLogEntry,
    val entries: List<AppErrorLogEntry>
)

object CrashMonitorHelper {

    val KNOWN_FEATURE_MODULES: List<String> = listOf(
        "Reels",
        "Posts",
        "Stories",
        "Ads",
        "Chat",
        "Login",
        "Directory",
        "Profile",
        "Billing",
        "App"
    )

    fun normalizeFeatureName(rawFeature: String?, rawScreen: String? = null): String {
        val combined = "${rawFeature.orEmpty()} ${rawScreen.orEmpty()}".lowercase()
        return when {
            combined.contains("reel") || combined.contains("video") || combined.contains("exoplayer") -> "Reels"
            combined.contains("story") || combined.contains("stories") -> "Stories"
            combined.contains("post") || combined.contains("feed") -> "Posts"
            combined.contains("admob") || combined.contains("nativead") || combined.contains("interstitial") ||
                combined.contains("banner") || combined.contains("ads") || combined.contains("/ads") -> "Ads"
            combined.contains("chat") || combined.contains("message") || combined.contains("call") -> "Chat"
            combined.contains("login") || combined.contains("otp") || combined.contains("auth") ||
                combined.contains("signin") -> "Login"
            combined.contains("directory") || combined.contains("member") || combined.contains("matrimony") -> "Directory"
            combined.contains("billing") || combined.contains("bluetick") || combined.contains("blue_tick") ||
                combined.contains("purchase") -> "Billing"
            combined.contains("profile") || combined.contains("biodata") -> "Profile"
            !rawFeature.isNullOrBlank() -> rawFeature.trim().replaceFirstChar { it.uppercase() }.take(32)
            else -> "App"
        }
    }

    fun isTestHarnessNoise(entry: AppErrorLogEntry): Boolean {
        val combined = "${entry.screenName} ${entry.featureName} ${entry.message} ${entry.stackTrace} ${entry.deviceModel}"
            .lowercase(java.util.Locale.US)
        if (combined.isBlank()) return false
        if (combined.contains("\$\$robo\$\$") ||
            combined.contains("nativeopen\$nativebinding") ||
            combined.contains("org.robolectric.") ||
            combined.contains("robolectric") ||
            combined.contains("shadowpausedlooper") ||
            combined.contains("sandboxclassloader")
        ) {
            return true
        }
        return combined.contains("unsatisfiedlinkerror") &&
            (combined.contains("sqliteconnection") ||
                combined.contains("sqliteeventstore") ||
                combined.contains("workinitializer") ||
                combined.contains("datatransport"))
    }

    fun isAdNoFillNoise(entry: AppErrorLogEntry): Boolean {
        val msg = "${entry.featureName} ${entry.screenName} ${entry.message}".lowercase(java.util.Locale.US)
        val isAdEntry = msg.contains("ad") || msg.contains("interstitial") || msg.contains("banner") || msg.contains("native")
        if (!isAdEntry) return false
        return msg.contains("no fill") ||
            msg.contains("no-fill") ||
            msg.contains("loadaderror(3)") ||
            msg.contains("error code 3") ||
            msg.contains("code 3") ||
            msg.contains("कोड 3")
    }

    fun isCurrentVersionEntry(appVersion: String, currentVersionCode: Int): Boolean {
        val parsed = com.example.utils.CrashLogger.extractVersionCodeFromAppVersion(appVersion)
        if (parsed != null) return parsed >= currentVersionCode
        if (appVersion.isBlank()) return true
        return appVersion.contains(currentVersionCode.toString())
    }

    fun filterProductionErrors(logs: List<AppErrorLogEntry>): List<AppErrorLogEntry> =
        logs.filterNot { isTestHarnessNoise(it) || isAdNoFillNoise(it) }

    fun countUnresolvedCurrentVersionErrors(
        logs: List<AppErrorLogEntry>,
        currentVersionCode: Int
    ): Int = filterProductionErrors(logs).count { entry ->
        !entry.resolved && isCurrentVersionEntry(entry.appVersion, currentVersionCode)
    }

    fun groupErrors(logs: List<AppErrorLogEntry>): List<ErrorGroupSummary> {
        return logs
            .groupBy { entry ->
                val feature = normalizeFeatureName(entry.featureName, entry.screenName)
                val screen = entry.screenName.ifBlank { feature }
                "$feature::$screen"
            }
            .map { (groupKey, items) ->
                val sorted = items.sortedByDescending { it.timestampMillis }
                val latest = sorted.first()
                val feature = normalizeFeatureName(latest.featureName, latest.screenName)
                val screen = latest.screenName.ifBlank { feature }
                ErrorGroupSummary(
                    groupKey = groupKey,
                    screenName = screen,
                    featureName = feature,
                    count = sorted.size,
                    unresolvedCount = sorted.count { !it.resolved },
                    hasUncaughtCrash = sorted.any { it.errorType.equals("UNCAUGHT_CRASH", ignoreCase = true) },
                    latestError = latest,
                    entries = sorted
                )
            }
            .sortedWith(
                compareByDescending<ErrorGroupSummary> { it.unresolvedCount > 0 }
                    .thenByDescending { it.hasUncaughtCrash }
                    .thenByDescending { it.latestError.timestampMillis }
            )
    }

    fun buildAiStudioFixPrompt(group: ErrorGroupSummary): String {
        val entry = group.latestError
        val trimmedStack = entry.stackTrace.trim().take(2200).ifBlank { "(No stack trace captured)" }
        val cleanMsg = entry.message.trim().ifBlank { "Unknown runtime error" }
        return buildString {
            appendLine("Fix this ${entry.errorType.lowercase().replace('_', ' ')} in com.aistudio.oadrajputsamaj.kxmzpq:")
            appendLine("- Feature/Module: ${group.featureName}")
            appendLine("- Screen: ${group.screenName}")
            appendLine("- Occurrences: ${group.count} (${group.unresolvedCount} unresolved)")
            if (entry.appVersion.isNotBlank()) appendLine("- App Version: ${entry.appVersion}")
            if (entry.deviceModel.isNotBlank()) appendLine("- Device: ${entry.deviceModel}")
            appendLine("- Error Message: $cleanMsg")
            appendLine()
            appendLine("Stack Trace:")
            appendLine(trimmedStack)
            appendLine()
            appendLine("Please make a minimal, safe fix without touching unrelated tabs, Billing, Super Admin, or existing Firestore (default) rules, and confirm the project compiles cleanly.")
        }
    }
}
