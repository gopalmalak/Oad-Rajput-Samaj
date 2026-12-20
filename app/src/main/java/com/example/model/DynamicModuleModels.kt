package com.example.model

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties
import java.util.UUID

enum class DynamicModuleTemplateType(val labelHindi: String, val badge: String) {
    INFO_PAGE("जानकारी पेज (Info Page)", "INFO"),
    FORM_SYSTEM("फ़ॉर्म सिस्टम (Form System)", "FORM"),
    LIST_DIRECTORY("सूची / डायरेक्टरी (List Directory)", "LIST"),
    WEB_LINK("वेब लिंक (Web Link)", "LINK");

    companion object {
        fun fromRaw(raw: String?): DynamicModuleTemplateType =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: INFO_PAGE
    }
}

enum class DynamicFormFieldType(val labelHindi: String) {
    TEXT("टेक्स्ट (Text)"),
    NUMBER("संख्या (Number)"),
    PHONE("मोबाइल नंबर (Phone)"),
    MULTILINE("लंबा विवरण (Multiline)");

    companion object {
        fun fromRaw(raw: String?): DynamicFormFieldType =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: TEXT

        fun inferFromLabel(label: String): DynamicFormFieldType {
            val l = label.lowercase()
            return when {
                listOf("phone", "mobile", "contact", "whatsapp", "मोबाइल", "फोन", "फ़ोन", "संपर्क", "व्हाट्सएप", "दूरभाष").any { l.contains(it) } -> PHONE
                listOf("age", "amount", "fee", "count", "pin", "year", "उम्र", "आयु", "राशि", "शुल्क", "संख्या", "पिन", "साल").any { l.contains(it) } -> NUMBER
                listOf("address", "reason", "detail", "note", "message", "bio", "description", "पता", "कारण", "विवरण", "संदेश", "टिप्पणी", "परिचय").any { l.contains(it) } -> MULTILINE
                else -> TEXT
            }
        }
    }
}

@Keep
@IgnoreExtraProperties
data class DynamicFormField(
    val label: String = "",
    val type: String = DynamicFormFieldType.TEXT.name,
    val required: Boolean = true
) {
    fun resolvedType(): DynamicFormFieldType = DynamicFormFieldType.fromRaw(type)

    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "label" to label.trim().take(80),
        "type" to resolvedType().name,
        "required" to required
    )

    companion object {
        fun fromMap(map: Map<*, *>): DynamicFormField? {
            val label = (map["label"] as? String)?.trim().orEmpty()
            if (label.isBlank()) return null
            val type = DynamicFormFieldType.fromRaw(map["type"] as? String).name
            val required = (map["required"] as? Boolean) ?: true
            return DynamicFormField(label = label, type = type, required = required)
        }
    }
}

@Keep
@IgnoreExtraProperties
data class DynamicListItem(
    val title: String = "",
    val subtitle: String = "",
    val phoneOrLink: String = ""
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "title" to title.trim().take(100),
        "subtitle" to subtitle.trim().take(200),
        "phoneOrLink" to phoneOrLink.trim().take(300)
    )

    companion object {
        fun fromMap(map: Map<*, *>): DynamicListItem? {
            val title = (map["title"] as? String)?.trim().orEmpty()
            if (title.isBlank()) return null
            return DynamicListItem(
                title = title,
                subtitle = (map["subtitle"] as? String)?.trim().orEmpty(),
                phoneOrLink = (map["phoneOrLink"] as? String)?.trim().orEmpty()
            )
        }
    }
}

/**
 * Play-Policy-Safe server-driven mini-module stored in Firestore `(default)`
 * at `dynamic_modules/{moduleId}`.
 */
@Keep
@IgnoreExtraProperties
data class DynamicModule(
    val id: String = "mod_${UUID.randomUUID().toString().take(8)}",
    val title: String = "",
    val subtitle: String = "",
    val iconName: String = "STAR",
    val templateType: String = DynamicModuleTemplateType.INFO_PAGE.name,
    val isVisible: Boolean = true,
    val order: Int = 0,
    val contentText: String = "",
    val targetUrl: String = "",
    val formFields: List<DynamicFormField> = emptyList(),
    val listItems: List<DynamicListItem> = emptyList(),
    val createdAtMillis: Long = 0L
) {
    fun resolvedTemplate(): DynamicModuleTemplateType = DynamicModuleTemplateType.fromRaw(templateType)

    fun toFirestoreMap(isNew: Boolean): Map<String, Any> {
        val safeTarget = targetUrl.trim().takeIf {
            it.isEmpty() || RemoteUiRouteValidator.isExternalHttpUrl(it)
        }.orEmpty()

        val map = mutableMapOf<String, Any>(
            "id" to id.ifBlank { "mod_${UUID.randomUUID().toString().take(8)}" },
            "title" to title.trim().take(100),
            "subtitle" to subtitle.trim().take(200),
            "iconName" to RemoteUiRouteValidator.sanitizeIconName(iconName),
            "templateType" to resolvedTemplate().name,
            "isVisible" to isVisible,
            "order" to order,
            "contentText" to contentText.trim().take(4000),
            "targetUrl" to safeTarget.take(400),
            "formFields" to formFields.filter { it.label.isNotBlank() }.map { it.toFirestoreMap() },
            "listItems" to listItems.filter { it.title.isNotBlank() }.map { it.toFirestoreMap() },
            "updatedAtMillis" to System.currentTimeMillis()
        )
        if (isNew || createdAtMillis <= 0L) {
            map["createdAtMillis"] = System.currentTimeMillis()
        } else {
            map["createdAtMillis"] = createdAtMillis
        }
        return map
    }
}

@Keep
@IgnoreExtraProperties
data class DynamicModuleSubmission(
    val id: String = "",
    val moduleId: String = "",
    val userId: String = "",
    val userName: String = "",
    val userPhone: String = "",
    val values: Map<String, String> = emptyMap(),
    val submittedAtMillis: Long = 0L
)

/**
 * Deterministic local parser result for the Super Admin "AI Prompt Command Box".
 */
sealed class DynamicPromptAction {
    data class ToggleRemoteConfig(
        val summaryLinesHindi: List<String>,
        val updatedConfig: RemoteUiConfig
    ) : DynamicPromptAction()

    data class CreateModule(
        val module: DynamicModule,
        val summaryHindi: String
    ) : DynamicPromptAction()

    data class SetModuleVisibility(
        val module: DynamicModule,
        val isVisible: Boolean,
        val summaryHindi: String
    ) : DynamicPromptAction()

    data class DeleteModule(
        val module: DynamicModule,
        val summaryHindi: String
    ) : DynamicPromptAction()
}

data class ParsedDynamicPrompt(
    val originalInput: String,
    val action: DynamicPromptAction? = null,
    val errorHintHindi: String? = null
)

object DynamicModulePromptParser {

    fun parse(
        rawInput: String,
        currentConfig: RemoteUiConfig,
        existingModules: List<DynamicModule>
    ): ParsedDynamicPrompt {
        val input = rawInput.trim()
        if (input.isBlank()) {
            return ParsedDynamicPrompt(
                originalInput = input,
                errorHintHindi = "कृपया कोई आदेश लिखें। उदाहरण: \"naya option add karo: शिविर पंजीकरण form jisme नाम, मोबाइल, उम्र, पता ho\""
            )
        }

        val lower = input.lowercase()

        // 1. Delete / Hide / Show existing dynamic module by title
        val manageOptionRegex = Regex("^(?i)(?:option|ऑप्शन|module|मॉड्यूल)\\s+(.+?)\\s+(hatao|hataye|delete|remove|band\\s+karo|band|hide\\s+karo|hide|chhupao|off|chalu\\s+karo|chalu|show\\s+karo|show|dikhao|on|हटाओ|बंद\\s+करो|बंद|छुपाओ|चालू\\s+करो|चालू|दिखाओ)\\s*$")
        manageOptionRegex.find(input)?.let { match ->
            val needle = match.groupValues[1].trim().trim('"', '\'').lowercase()
            val verb = match.groupValues[2].lowercase().trim()
            val found = existingModules.firstOrNull {
                it.title.lowercase().contains(needle) || needle.contains(it.title.lowercase())
            } ?: return ParsedDynamicPrompt(
                originalInput = input,
                errorHintHindi = "\"$needle\" नाम का कोई डायनेमिक ऑप्शन नहीं मिला।"
            )

            val isDelete = listOf("hatao", "hataye", "delete", "remove", "हटाओ").any { verb.contains(it) }
            val isShow = listOf("chalu", "show", "dikhao", "on", "चालू", "दिखाओ").any { verb.contains(it) }

            return if (isDelete) {
                ParsedDynamicPrompt(
                    originalInput = input,
                    action = DynamicPromptAction.DeleteModule(
                        module = found,
                        summaryHindi = "ऑप्शन \"${found.title}\" को स्थायी रूप से हटाया जाएगा।"
                    )
                )
            } else {
                ParsedDynamicPrompt(
                    originalInput = input,
                    action = DynamicPromptAction.SetModuleVisibility(
                        module = found,
                        isVisible = isShow,
                        summaryHindi = if (isShow) {
                            "ऑप्शन \"${found.title}\" को सभी यूज़र्स के लिए दिखाया जाएगा।"
                        } else {
                            "ऑप्शन \"${found.title}\" को यूज़र्स से छुपाया जाएगा।"
                        }
                    )
                )
            }
        }

        // 2. Create new Dynamic Module via prompt
        val addPrefixRegex = Regex("^(?i)(?:naya\\s+option(?:\\s+add\\s+karo|\\s+banao|\\s+jodo)?|new\\s+option(?:\\s+add)?|add\\s+option|option\\s+add(?:\\s+karo)?|नया\\s+ऑप्शन(?:\\s+जोड़ें|\\s+जोड़ो|\\s+बनाओ)?)\\s*[:\\-]?\\s*(.+)$")
        addPrefixRegex.find(input)?.let { match ->
            val body = match.groupValues[1].trim()
            val nextOrder = existingModules.size

            // 2a. FORM_SYSTEM: "[Title] form jisme [field1, field2, field3] ho"
            val formRegex = Regex("^(?i)(.+?)\\s+(?:form|फ़ॉर्म|फॉर्म)\\s+(?:jisme|with|fields|जिसमें|में)\\s*[:\\-]?\\s*(.+?)(?:\\s+(?:ho|hain|rahe|हों|हो|रखें))?\\s*$")
            formRegex.find(body)?.let { fm ->
                val title = fm.groupValues[1].trim().trim('"', '\'')
                val rawFields = fm.groupValues[2].trim()
                val fieldLabels = rawFields
                    .split(Regex("[,;|\\n]|\\s+aur\\s+|\\s+and\\s+|\\s+और\\s+", RegexOption.IGNORE_CASE))
                    .map { it.trim().trim('"', '\'') }
                    .filter { it.isNotBlank() }
                    .distinct()
                val fields = fieldLabels.map { label ->
                    DynamicFormField(
                        label = label.take(80),
                        type = DynamicFormFieldType.inferFromLabel(label).name,
                        required = true
                    )
                }
                if (title.isNotBlank() && fields.isNotEmpty()) {
                    val mod = DynamicModule(
                        id = "mod_${System.currentTimeMillis()}",
                        title = title.take(100),
                        subtitle = "${fields.size} आवश्यक जानकारी फ़ॉर्म",
                        iconName = "BADGE",
                        templateType = DynamicModuleTemplateType.FORM_SYSTEM.name,
                        isVisible = true,
                        order = nextOrder,
                        formFields = fields,
                        createdAtMillis = System.currentTimeMillis()
                    )
                    return ParsedDynamicPrompt(
                        originalInput = input,
                        action = DynamicPromptAction.CreateModule(
                            module = mod,
                            summaryHindi = "नया फ़ॉर्म सिस्टम: \"${mod.title}\" (${fields.size} फ़ील्ड्स)"
                        )
                    )
                }
            }

            // 2b. WEB_LINK: "[Title] link [https://...]"
            val linkRegex = Regex("^(?i)(.+?)\\s+(?:link|url|वेब\\s*लिंक|लिंक)\\s*[:\\-]?\\s*(https?://\\S+)\\s*$")
            linkRegex.find(body)?.let { lm ->
                val title = lm.groupValues[1].trim().trim('"', '\'')
                val url = lm.groupValues[2].trim()
                if (title.isNotBlank() && RemoteUiRouteValidator.isExternalHttpUrl(url)) {
                    val mod = DynamicModule(
                        id = "mod_${System.currentTimeMillis()}",
                        title = title.take(100),
                        subtitle = "बाहरी पोर्टल / वेब लिंक खोलें",
                        iconName = "LINK",
                        templateType = DynamicModuleTemplateType.WEB_LINK.name,
                        isVisible = true,
                        order = nextOrder,
                        targetUrl = url,
                        createdAtMillis = System.currentTimeMillis()
                    )
                    return ParsedDynamicPrompt(
                        originalInput = input,
                        action = DynamicPromptAction.CreateModule(
                            module = mod,
                            summaryHindi = "नया वेब लिंक ऑप्शन: \"${mod.title}\""
                        )
                    )
                }
            }

            // 2c. INFO_PAGE: "[Title] jankari [details]"
            val infoRegex = Regex("^(?i)(.+?)\\s+(?:jankari|info|details|page|जानकारी|विवरण|सूचना)\\s*[:\\-]?\\s+(.+)$")
            infoRegex.find(body)?.let { im ->
                val title = im.groupValues[1].trim().trim('"', '\'')
                val details = im.groupValues[2].trim()
                if (title.isNotBlank() && details.isNotBlank()) {
                    val mod = DynamicModule(
                        id = "mod_${System.currentTimeMillis()}",
                        title = title.take(100),
                        subtitle = details.take(70),
                        iconName = "INFO",
                        templateType = DynamicModuleTemplateType.INFO_PAGE.name,
                        isVisible = true,
                        order = nextOrder,
                        contentText = details.take(4000),
                        createdAtMillis = System.currentTimeMillis()
                    )
                    return ParsedDynamicPrompt(
                        originalInput = input,
                        action = DynamicPromptAction.CreateModule(
                            module = mod,
                            summaryHindi = "नया जानकारी पेज: \"${mod.title}\""
                        )
                    )
                }
            }

            // 2d. LIST_DIRECTORY: "[Title] list"
            val listRegex = Regex("^(?i)(.+?)\\s+(?:list|directory|सूची|डायरेक्टरी)\\s*$")
            listRegex.find(body)?.let { lm ->
                val title = lm.groupValues[1].trim().trim('"', '\'')
                if (title.isNotBlank()) {
                    val mod = DynamicModule(
                        id = "mod_${System.currentTimeMillis()}",
                        title = title.take(100),
                        subtitle = "खोजने योग्य सूची / संपर्क डायरेक्टरी",
                        iconName = "GROUPS",
                        templateType = DynamicModuleTemplateType.LIST_DIRECTORY.name,
                        isVisible = true,
                        order = nextOrder,
                        listItems = listOf(
                            DynamicListItem(
                                title = "पहली प्रविष्टि जोड़ें",
                                subtitle = "सुपर एडमिन पैनल से संपर्क/आइटम संपादित करें",
                                phoneOrLink = ""
                            )
                        ),
                        createdAtMillis = System.currentTimeMillis()
                    )
                    return ParsedDynamicPrompt(
                        originalInput = input,
                        action = DynamicPromptAction.CreateModule(
                            module = mod,
                            summaryHindi = "नई सूची / डायरेक्टरी: \"${mod.title}\""
                        )
                    )
                }
            }
        }

        // 3. Fallback to built-in feature toggle / banner / maintenance parser
        val toggleResult = RemoteCommandParser.parse(input, currentConfig)
        if (toggleResult.matched) {
            return ParsedDynamicPrompt(
                originalInput = input,
                action = DynamicPromptAction.ToggleRemoteConfig(
                    summaryLinesHindi = toggleResult.summaryLinesHindi,
                    updatedConfig = toggleResult.updatedConfig
                )
            )
        }

        return ParsedDynamicPrompt(
            originalInput = input,
            errorHintHindi = "कमांड समझ नहीं आई। ये उदाहरण आज़माएँ:\n" +
                "• reels off karo / jobs hide karo\n" +
                "• maintenance on karo ऐप अपडेट जारी है\n" +
                "• naya option add karo: रक्तदान शिविर form jisme नाम, मोबाइल, उम्र, पता ho\n" +
                "• naya option add karo: समाज हेल्पलाइन list\n" +
                "• naya option add karo: समाज नियम jankari सभी सदस्य सहयोग करें\n" +
                "• naya option add karo: वेबसाइट link https://oadrajputsamaj.org\n" +
                "• option रक्तदान शिविर band karo / hatao"
        )
    }
}
