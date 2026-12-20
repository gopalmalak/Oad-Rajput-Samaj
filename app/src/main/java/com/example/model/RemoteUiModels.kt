package com.example.model

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties
import java.util.UUID

/**
 * Safe internal route keys that server-driven custom sections are allowed to open.
 * Pure declarative data only — zero dynamic code loading.
 */
object RemoteUiRouteValidator {
    val INTERNAL_ROUTES: List<Pair<String, String>> = listOf(
        "HOME" to "होम डैशबोर्ड",
        "POSTS" to "पोस्ट फ़ीड",
        "REELS" to "रील्स",
        "STORIES" to "स्टोरीज़",
        "DIRECTORY" to "सदस्य डायरेक्टरी",
        "CHAT" to "चैट व ग्रुप्स",
        "PROFILE" to "मेरी प्रोफ़ाइल",
        "MATRIMONY" to "वैवाहिक केंद्र",
        "JOBS" to "व्यापार व रोजगार",
        "BLOOD_SOS" to "रक्तदान SOS",
        "EMERGENCY_RADAR" to "आपातकालीन लाइव रडार",
        "EVENTS" to "उत्सव व शोक बोर्ड",
        "MENTORSHIP" to "शिक्षा व मेंटरशिप",
        "DIGITAL_ID" to "डिजिटल पहचान पत्र",
        "DONATIONS" to "दान व ई-रसीद",
        "DHARMASHALA" to "धर्मशाला व हॉस्टल",
        "LEGAL_AID" to "विधिक सहायता",
        "POLLS" to "समाज पंचायत पोल"
    )

    private val INTERNAL_ROUTE_KEYS: Set<String> = INTERNAL_ROUTES.map { it.first }.toSet()

    val SAFE_ICON_OPTIONS: List<Pair<String, String>> = listOf(
        "STAR" to "स्टार / विशेष",
        "CAMPAIGN" to "घोषणा",
        "EVENT" to "कार्यक्रम",
        "HEART" to "वैवाहिक / सेवा",
        "WORK" to "रोजगार / व्यापार",
        "BLOOD" to "रक्तदान SOS",
        "SCHOOL" to "शिक्षा",
        "TEMPLE" to "मंदिर / संस्कृति",
        "GROUPS" to "समाज समूह",
        "SECURITY" to "सुरक्षा / मदद",
        "VOLUNTEER" to "दान / सहयोग",
        "BADGE" to "डिजिटल कार्ड",
        "PLAY" to "वीडियो / रील्स",
        "CHAT" to "चैट / संदेश",
        "LINK" to "वेब लिंक",
        "INFO" to "जानकारी"
    )

    fun isValidTarget(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return false
        val upper = trimmed.uppercase()
        if (upper in INTERNAL_ROUTE_KEYS) return true
        if (trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
        ) {
            return trimmed.length > 10 && !trimmed.contains(' ')
        }
        return false
    }

    fun isExternalHttpUrl(raw: String): Boolean {
        val trimmed = raw.trim()
        return (trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)) &&
            trimmed.length > 10 &&
            !trimmed.contains(' ')
    }

    fun normalizeTarget(raw: String): String {
        val trimmed = raw.trim()
        val upper = trimmed.uppercase()
        return if (upper in INTERNAL_ROUTE_KEYS) upper else trimmed
    }

    fun sanitizeIconName(raw: String): String {
        val upper = raw.trim().uppercase()
        return if (SAFE_ICON_OPTIONS.any { it.first == upper }) upper else "STAR"
    }

    fun routeDisplayLabel(raw: String): String {
        val trimmed = raw.trim()
        val upper = trimmed.uppercase()
        INTERNAL_ROUTES.firstOrNull { it.first == upper }?.let { return "ऐप पेज: ${it.second}" }
        return if (isExternalHttpUrl(trimmed)) "वेब लिंक: $trimmed" else trimmed
    }
}

/**
 * A single server-driven custom card/option stored in `admin_config/remote_ui.custom_sections`.
 */
@Keep
@IgnoreExtraProperties
data class CustomRemoteSection(
    val id: String = "sec_${UUID.randomUUID().toString().take(8)}",
    val title: String = "",
    val subtitle: String = "",
    val iconName: String = "STAR",
    val targetUrlOrRoute: String = "HOME",
    val isVisible: Boolean = true,
    val order: Int = 0
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "id" to id.ifBlank { "sec_${UUID.randomUUID().toString().take(8)}" },
        "title" to title.trim().take(80),
        "subtitle" to subtitle.trim().take(160),
        "iconName" to RemoteUiRouteValidator.sanitizeIconName(iconName),
        "targetUrlOrRoute" to RemoteUiRouteValidator.normalizeTarget(targetUrlOrRoute).take(400),
        "isVisible" to isVisible,
        "order" to order
    )

    companion object {
        fun fromMap(map: Map<*, *>, fallbackIndex: Int): CustomRemoteSection? {
            val title = (map["title"] as? String)?.trim().orEmpty()
            if (title.isBlank()) return null
            val target = (map["targetUrlOrRoute"] as? String)?.trim().orEmpty()
            val safeTarget = if (RemoteUiRouteValidator.isValidTarget(target)) {
                RemoteUiRouteValidator.normalizeTarget(target)
            } else {
                "HOME"
            }
            val rawOrder = when (val o = map["order"]) {
                is Number -> o.toInt()
                is String -> o.toIntOrNull() ?: fallbackIndex
                else -> fallbackIndex
            }
            val id = (map["id"] as? String)?.trim().takeUnless { it.isNullOrBlank() }
                ?: "sec_$fallbackIndex"
            return CustomRemoteSection(
                id = id,
                title = title,
                subtitle = (map["subtitle"] as? String)?.trim().orEmpty(),
                iconName = RemoteUiRouteValidator.sanitizeIconName((map["iconName"] as? String).orEmpty()),
                targetUrlOrRoute = safeTarget,
                isVisible = (map["isVisible"] as? Boolean) ?: true,
                order = rawOrder
            )
        }
    }
}

/**
 * Play-Policy-Safe server-driven UI & feature flag configuration
 * stored in Firestore `(default)` at `admin_config/remote_ui`.
 */
@Keep
@IgnoreExtraProperties
data class RemoteUiConfig(
    val reelsEnabled: Boolean = true,
    val storiesEnabled: Boolean = true,
    val postsEnabled: Boolean = true,
    val chatEnabled: Boolean = true,
    val callsEnabled: Boolean = true,
    val matrimonyEnabled: Boolean = true,
    val jobsEnabled: Boolean = true,
    val bloodDonorEnabled: Boolean = true,
    val blueTickEnabled: Boolean = true,
    val announcementBannerText: String = "",
    val maintenanceEnabled: Boolean = false,
    val maintenanceMessage: String = "",
    val customLabels: Map<String, String> = emptyMap(),
    val customSections: List<CustomRemoteSection> = emptyList(),
    val lastUpdatedByUid: String = "",
    val lastUpdatedAtMillis: Long = 0L
) {
    /**
     * Returns custom admin label if defined & non-blank, otherwise falls back safely.
     */
    fun labelFor(key: String, fallback: String): String =
        customLabels[key]?.trim()?.takeIf { it.isNotBlank() } ?: fallback

    /**
     * Sorted list of visible custom sections with valid titles & safe targets.
     */
    fun visibleSortedSections(): List<CustomRemoteSection> =
        customSections
            .filter { it.isVisible && it.title.isNotBlank() && RemoteUiRouteValidator.isValidTarget(it.targetUrlOrRoute) }
            .sortedBy { it.order }

    fun toFirestoreMap(adminUid: String, updatedAtMillis: Long): Map<String, Any> {
        val sanitizedLabels = customLabels
            .mapKeys { it.key.trim() }
            .mapValues { it.value.trim().take(60) }
            .filter { it.key.isNotBlank() && it.value.isNotBlank() }

        val sanitizedSections = customSections
            .filter { it.title.isNotBlank() && RemoteUiRouteValidator.isValidTarget(it.targetUrlOrRoute) }
            .sortedBy { it.order }
            .mapIndexed { idx, sec -> sec.copy(order = idx).toFirestoreMap() }

        return mapOf(
            "reelsEnabled" to reelsEnabled,
            "storiesEnabled" to storiesEnabled,
            "postsEnabled" to postsEnabled,
            "chatEnabled" to chatEnabled,
            "callsEnabled" to callsEnabled,
            "matrimonyEnabled" to matrimonyEnabled,
            "jobsEnabled" to jobsEnabled,
            "bloodDonorEnabled" to bloodDonorEnabled,
            "blueTickEnabled" to blueTickEnabled,
            "announcementBannerText" to announcementBannerText.trim().take(300),
            "maintenanceEnabled" to maintenanceEnabled,
            "maintenanceMode" to maintenanceEnabled,
            "maintenanceMessage" to maintenanceMessage.trim().take(500),
            "customLabels" to sanitizedLabels,
            "custom_sections" to sanitizedSections,
            "lastUpdatedByUid" to adminUid,
            "lastUpdatedAtMillis" to updatedAtMillis
        )
    }

    companion object {
        val LABEL_KEYS: List<Pair<String, String>> = listOf(
            "tab_home" to "होम टैब नाम",
            "tab_reels" to "रील्स टैब नाम",
            "tab_directory" to "डायरेक्टरी टैब नाम",
            "tab_chat" to "चैट टैब नाम",
            "tab_profile" to "प्रोफ़ाइल टैब नाम",
            "mode_feed" to "फ़ीड बटन नाम",
            "mode_stories" to "स्टोरीज़ बटन नाम",
            "mode_dashboard" to "डैशबोर्ड बटन नाम",
            "mode_history" to "इतिहास बटन नाम",
            "services_title" to "सेवा केंद्र शीर्षक"
        )
    }
}

/**
 * Result of locally parsing a natural-language Super Admin command.
 * No external API or LLM calls — 100% deterministic local rule parser.
 */
data class ParsedRemoteCommand(
    val originalInput: String,
    val matched: Boolean,
    val summaryLinesHindi: List<String>,
    val updatedConfig: RemoteUiConfig,
    val errorHintHindi: String? = null
)

object RemoteCommandParser {

    private val offTokens = listOf("off", "band", "disable", "hide", "chhupa", "chhupao", "rok", "roko", "bando", "बंद", "छुपाओ", "ऑफ")
    private val onTokens = listOf("on", "chalu", "enable", "show", "dikhao", "khol", "kholo", "start", "चालू", "दिखाओ", "ऑन")

    private fun detectToggleValue(lower: String): Boolean? {
        val words = lower.split(Regex("[\\s,;:]+"))
        val hasOff = offTokens.any { token -> words.contains(token) || lower.contains(" $token") }
        val hasOn = onTokens.any { token -> words.contains(token) || lower.contains(" $token") }
        return when {
            hasOff && !hasOn -> false
            hasOn && !hasOff -> true
            lower.endsWith("off") || lower.contains("band karo") || lower.contains("hide karo") || lower.contains("disable karo") -> false
            lower.endsWith("on") || lower.contains("chalu karo") || lower.contains("show karo") || lower.contains("enable karo") -> true
            else -> null
        }
    }

    fun parse(rawInput: String, current: RemoteUiConfig): ParsedRemoteCommand {
        val input = rawInput.trim()
        if (input.isBlank()) {
            return ParsedRemoteCommand(
                originalInput = input,
                matched = false,
                summaryLinesHindi = emptyList(),
                updatedConfig = current,
                errorHintHindi = "कृपया कोई कमांड लिखें (जैसे: \"reels off karo\" या \"banner add karo दीपावली की शुभकामनाएँ!\")"
            )
        }

        // Split multi-command prompts only when it's not a banner/maintenance message/add section
        val singleSpecial = parseSingleSpecialCommand(input, current)
        if (singleSpecial != null) return singleSpecial

        val clauses = input.split(Regex("\\s*(?:,|;|\\n|\\s+aur\\s+|\\s+and\\s+|\\s+और\\s+)\\s*", RegexOption.IGNORE_CASE))
            .map { it.trim() }
            .filter { it.isNotBlank() }

        var working = current
        val summaries = mutableListOf<String>()

        for (clause in clauses) {
            val special = parseSingleSpecialCommand(clause, working)
            if (special != null && special.matched) {
                working = special.updatedConfig
                summaries.addAll(special.summaryLinesHindi)
                continue
            }

            val lower = clause.lowercase()
            val toggle = detectToggleValue(lower)

            when {
                lower.contains("maintenance") || lower.contains("mentenance") || lower.contains("मेंटेनेंस") -> {
                    if (toggle != null) {
                        val cleanedMsg = if (toggle) {
                            clause
                                .replace(Regex("(?i)maintenance|mentenance|मेंटेनेंस|mode|on|off|karo|kar|do|chalu|band|enable|disable|चालू|बंद|ऑन|ऑफ"), " ")
                                .replace(Regex("\\s+"), " ")
                                .trim()
                        } else {
                            ""
                        }
                        working = working.copy(
                            maintenanceEnabled = toggle,
                            maintenanceMessage = if (toggle && cleanedMsg.length >= 4) cleanedMsg else working.maintenanceMessage
                        )
                        val msgNote = if (toggle && cleanedMsg.length >= 4) " (संदेश: \"$cleanedMsg\")" else ""
                        summaries.add(
                            if (toggle) "मेंटेनेंस मोड: चालू (ON)$msgNote"
                            else "मेंटेनेंस मोड: बंद (OFF)"
                        )
                    }
                }

                (lower.contains("reel") || lower.contains("रील")) && toggle != null -> {
                    working = working.copy(reelsEnabled = toggle)
                    summaries.add("रील्स (Reels): ${if (toggle) "चालू (ON)" else "बंद (OFF)"}")
                }

                (lower.contains("stor") || lower.contains("स्टोर")) && toggle != null -> {
                    working = working.copy(storiesEnabled = toggle)
                    summaries.add("स्टोरीज़ (Stories): ${if (toggle) "चालू (ON)" else "बंद (OFF)"}")
                }

                (lower.contains("post") || lower.contains("feed") || lower.contains("पोस्ट")) && toggle != null -> {
                    working = working.copy(postsEnabled = toggle)
                    summaries.add("पोस्ट फ़ीड (Posts): ${if (toggle) "चालू (ON)" else "बंद (OFF)"}")
                }

                (lower.contains("chat") || lower.contains("चैट")) && toggle != null -> {
                    working = working.copy(chatEnabled = toggle)
                    summaries.add("चैट (Chat): ${if (toggle) "चालू (ON)" else "बंद (OFF)"}")
                }

                (lower.contains("call") || lower.contains("कॉल")) && toggle != null -> {
                    working = working.copy(callsEnabled = toggle)
                    summaries.add("वॉइस/वीडियो कॉल (Calls): ${if (toggle) "चालू (ON)" else "बंद (OFF)"}")
                }

                (lower.contains("matrimon") || lower.contains("vivah") || lower.contains("वैवाहिक") || lower.contains("risht")) && toggle != null -> {
                    working = working.copy(matrimonyEnabled = toggle)
                    summaries.add("वैवाहिक केंद्र (Matrimony): ${if (toggle) "चालू (ON)" else "बंद (OFF)"}")
                }

                (lower.contains("job") || lower.contains("rozgar") || lower.contains("naukri") || lower.contains("business") || lower.contains("रोजगार") || lower.contains("व्यापार")) && toggle != null -> {
                    working = working.copy(jobsEnabled = toggle)
                    summaries.add("व्यापार व रोजगार (Jobs): ${if (toggle) "चालू (ON)" else "बंद (OFF)"}")
                }

                (lower.contains("blood") || lower.contains("donor") || lower.contains("sos") || lower.contains("रक्त")) && toggle != null -> {
                    working = working.copy(bloodDonorEnabled = toggle)
                    summaries.add("रक्तदान नेटवर्क (Blood Donor): ${if (toggle) "चालू (ON)" else "बंद (OFF)"}")
                }

                (lower.contains("blue tick") || lower.contains("bluetick") || lower.contains("ब्लू टिक") || lower.contains("verification")) && toggle != null -> {
                    working = working.copy(blueTickEnabled = toggle)
                    summaries.add("ब्लू टिक (Blue Tick): ${if (toggle) "चालू (ON)" else "बंद (OFF)"}")
                }

                lower.contains("sab band") || lower.contains("all off") -> {
                    working = working.copy(
                        reelsEnabled = false,
                        storiesEnabled = false,
                        postsEnabled = false,
                        chatEnabled = false,
                        callsEnabled = false,
                        matrimonyEnabled = false,
                        jobsEnabled = false,
                        bloodDonorEnabled = false,
                        blueTickEnabled = false
                    )
                    summaries.add("सभी 9 फ़ीचर बंद (OFF) किए गए")
                }

                lower.contains("sab chalu") || lower.contains("all on") || lower.contains("reset features") -> {
                    working = working.copy(
                        reelsEnabled = true,
                        storiesEnabled = true,
                        postsEnabled = true,
                        chatEnabled = true,
                        callsEnabled = true,
                        matrimonyEnabled = true,
                        jobsEnabled = true,
                        bloodDonorEnabled = true,
                        blueTickEnabled = true
                    )
                    summaries.add("सभी 9 फ़ीचर चालू (ON) किए गए")
                }
            }
        }

        return if (summaries.isNotEmpty()) {
            ParsedRemoteCommand(
                originalInput = input,
                matched = true,
                summaryLinesHindi = summaries,
                updatedConfig = working
            )
        } else {
            ParsedRemoteCommand(
                originalInput = input,
                matched = false,
                summaryLinesHindi = emptyList(),
                updatedConfig = current,
                errorHintHindi = "कमांड समझ नहीं आई। उदाहरण आज़माएँ:\n• reels off karo\n• jobs hide karo\n• maintenance on karo ऐप अपडेट हो रहा है\n• banner add karo समाज सम्मेलन 20 मार्च को है!\n• banner remove karo\n• add section समाज वेबसाइट | आधिकारिक पोर्टल | https://oadrajputsamaj.org"
            )
        }
    }

    private fun parseSingleSpecialCommand(input: String, current: RemoteUiConfig): ParsedRemoteCommand? {
        val lower = input.lowercase().trim()

        // 1. Banner remove/clear
        if (lower.startsWith("banner ") || lower.startsWith("बैनर ")) {
            val isRemove = listOf("remove", "hatao", "hata", "clear", "delete", "off", "band", "हटाओ", "बंद").any {
                lower.contains(it)
            } && !lower.contains("add ") && !lower.contains("lagao") && !lower.contains("set ")

            if (isRemove && lower.split(Regex("\\s+")).size <= 4) {
                return ParsedRemoteCommand(
                    originalInput = input,
                    matched = true,
                    summaryLinesHindi = listOf("घोषणा बैनर हटाया गया (खाली किया गया)"),
                    updatedConfig = current.copy(announcementBannerText = "")
                )
            }

            // Banner add / set
            val extractedBanner = input
                .replace(Regex("^(?i)(banner|बैनर)\\s+(add\\s+karo|add|set\\s+karo|set|lagao|laga\\s+do|update|likho|जोड़ें|लगाओ|करो)?\\s*[:\\-]?\\s*"), "")
                .trim()
                .trim('"', '\'')

            if (extractedBanner.isNotBlank()) {
                return ParsedRemoteCommand(
                    originalInput = input,
                    matched = true,
                    summaryLinesHindi = listOf("घोषणा बैनर अपडेट: \"$extractedBanner\""),
                    updatedConfig = current.copy(announcementBannerText = extractedBanner.take(300))
                )
            }
        }

        // 2. Maintenance with explicit message (e.g. "maintenance on karo ऐप रात 10 बजे तक बंद है")
        val maintOnRegex = Regex("^(?i)(maintenance|mentenance|मेंटेनेंस)(\\s+mode)?\\s+(on|chalu|enable|चालू)(\\s+karo|\\s+kar\\s+do)?\\s*[:\\-]?\\s+(.+)$")
        maintOnRegex.find(input)?.let { match ->
            val msg = match.groupValues[5].trim().trim('"', '\'')
            if (msg.isNotBlank()) {
                return ParsedRemoteCommand(
                    originalInput = input,
                    matched = true,
                    summaryLinesHindi = listOf("मेंटेनेंस मोड: चालू (ON)", "संदेश: \"$msg\""),
                    updatedConfig = current.copy(
                        maintenanceEnabled = true,
                        maintenanceMessage = msg.take(500)
                    )
                )
            }
        }

        // 3. Add custom section: "add section Title | Subtitle | https://... or ROUTE"
        val addSecRegex = Regex("^(?i)(?:add\\s+section|section\\s+add(?:\\s+karo)?|new\\s+section|card\\s+add(?:\\s+karo)?)\\s*[:\\-]?\\s*(.+)$")
        addSecRegex.find(input)?.let { match ->
            val parts = match.groupValues[1].split("|").map { it.trim() }
            val title = parts.getOrNull(0).orEmpty()
            val subtitle = parts.getOrNull(1).orEmpty()
            val targetRaw = parts.getOrNull(2).orEmpty().ifBlank { "HOME" }
            if (title.isBlank()) return null
            if (!RemoteUiRouteValidator.isValidTarget(targetRaw)) {
                return ParsedRemoteCommand(
                    originalInput = input,
                    matched = false,
                    summaryLinesHindi = emptyList(),
                    updatedConfig = current,
                    errorHintHindi = "अमान्य लिंक/रूट: केवल https:// लिंक या वैध ऐप रूट (जैसे HOME, MATRIMONY, DONATIONS) लिखें।"
                )
            }
            val newSec = CustomRemoteSection(
                id = "sec_${System.currentTimeMillis()}",
                title = title.take(80),
                subtitle = subtitle.take(160),
                iconName = "STAR",
                targetUrlOrRoute = RemoteUiRouteValidator.normalizeTarget(targetRaw),
                isVisible = true,
                order = current.customSections.size
            )
            return ParsedRemoteCommand(
                originalInput = input,
                matched = true,
                summaryLinesHindi = listOf(
                    "नया कस्टम सेक्शन जोड़ें: \"${newSec.title}\"",
                    "टार्गेट: ${RemoteUiRouteValidator.routeDisplayLabel(newSec.targetUrlOrRoute)}"
                ),
                updatedConfig = current.copy(customSections = current.customSections + newSec)
            )
        }

        // 4. Hide/Show/Delete custom section by title
        val secVisRegex = Regex("^(?i)(hide|show|delete|remove)\\s+section\\s+(.+)$")
        secVisRegex.find(input)?.let { match ->
            val action = match.groupValues[1].lowercase()
            val needle = match.groupValues[2].trim().lowercase()
            val existing = current.customSections.firstOrNull { it.title.lowercase().contains(needle) }
                ?: return ParsedRemoteCommand(
                    originalInput = input,
                    matched = false,
                    summaryLinesHindi = emptyList(),
                    updatedConfig = current,
                    errorHintHindi = "\"$needle\" नाम का कोई कस्टम सेक्शन नहीं मिला।"
                )
            return when (action) {
                "hide" -> ParsedRemoteCommand(
                    originalInput = input,
                    matched = true,
                    summaryLinesHindi = listOf("सेक्शन छुपाएँ: \"${existing.title}\""),
                    updatedConfig = current.copy(
                        customSections = current.customSections.map {
                            if (it.id == existing.id) it.copy(isVisible = false) else it
                        }
                    )
                )
                "show" -> ParsedRemoteCommand(
                    originalInput = input,
                    matched = true,
                    summaryLinesHindi = listOf("सेक्शन दिखाएँ: \"${existing.title}\""),
                    updatedConfig = current.copy(
                        customSections = current.customSections.map {
                            if (it.id == existing.id) it.copy(isVisible = true) else it
                        }
                    )
                )
                else -> ParsedRemoteCommand(
                    originalInput = input,
                    matched = true,
                    summaryLinesHindi = listOf("सेक्शन हटाएँ: \"${existing.title}\""),
                    updatedConfig = current.copy(
                        customSections = current.customSections.filterNot { it.id == existing.id }
                    )
                )
            }
        }

        // 5. Custom label override: "label tab_home = नया नाम" or "label home = मुख्य"
        val labelRegex = Regex("^(?i)label\\s+([a-z_]+)\\s*=\\s*(.+)$")
        labelRegex.find(input)?.let { match ->
            val rawKey = match.groupValues[1].lowercase()
            val newVal = match.groupValues[2].trim().take(60)
            val mappedKey = when (rawKey) {
                "home", "tab_home" -> "tab_home"
                "reels", "tab_reels" -> "tab_reels"
                "directory", "tab_directory" -> "tab_directory"
                "chat", "tab_chat" -> "tab_chat"
                "profile", "tab_profile" -> "tab_profile"
                "feed", "mode_feed" -> "mode_feed"
                "stories", "mode_stories" -> "mode_stories"
                "dashboard", "mode_dashboard" -> "mode_dashboard"
                "history", "mode_history" -> "mode_history"
                "services", "services_title" -> "services_title"
                else -> return null
            }
            val updatedLabels = current.customLabels.toMutableMap().apply {
                if (newVal.isBlank()) remove(mappedKey) else put(mappedKey, newVal)
            }
            return ParsedRemoteCommand(
                originalInput = input,
                matched = true,
                summaryLinesHindi = listOf("लेबल \"$mappedKey\" बदलें → \"$newVal\""),
                updatedConfig = current.copy(customLabels = updatedLabels)
            )
        }

        return null
    }
}
