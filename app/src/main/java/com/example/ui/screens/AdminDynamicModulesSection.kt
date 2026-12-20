package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DynamicFormField
import com.example.model.DynamicFormFieldType
import com.example.model.DynamicListItem
import com.example.model.DynamicModule
import com.example.model.DynamicModulePromptParser
import com.example.model.DynamicModuleTemplateType
import com.example.model.DynamicPromptAction
import com.example.model.ParsedDynamicPrompt
import com.example.model.RemoteUiRouteValidator
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown
import com.example.ui.theme.WarmSandSurface
import com.example.viewmodel.SamajUiState
import com.example.viewmodel.SamajViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDynamicOptionBuilderSection(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    LaunchedEffect(Unit) {
        samajViewModel.refreshAllDynamicModulesForAdmin()
    }

    val modules = remember(uiState.adminAllDynamicModules, uiState.dynamicModules) {
        if (uiState.adminAllDynamicModules.isNotEmpty()) uiState.adminAllDynamicModules else uiState.dynamicModules
    }

    var promptInput by remember { mutableStateOf("") }
    var parsedPrompt by remember { mutableStateOf<ParsedDynamicPrompt?>(null) }
    var editablePreviewModule by remember { mutableStateOf<DynamicModule?>(null) }

    var editingModule by remember { mutableStateOf<DynamicModule?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }
    var pendingDeleteModule by remember { mutableStateOf<DynamicModule?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. AI PROMPT COMMAND BOX (TOGGLES + AUTO-BUILD NEW DYNAMIC MODULES)
        Card(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, BrightGold),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_ai_option_builder_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Terminal, contentDescription = null, tint = RoyalMaroon, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AI प्रॉम्प्ट कमांड बॉक्स (Auto Option Builder)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                }
                Text(
                    text = "हिंदी/हिंग्लिश में फ़ीचर बंद/चालू करें या बिल्कुल नया फ़ॉर्म, सूची, जानकारी पेज अथवा वेब लिंक तुरंत बनाएँ।",
                    fontSize = 11.5.sp,
                    color = TextMutedBrown
                )

                // Quick prompt examples
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val samplePrompts = listOf(
                        "naya option add karo: शिविर पंजीकरण form jisme नाम, मोबाइल, उम्र, पता ho",
                        "naya option add karo: समाज हेल्पलाइन list",
                        "naya option add karo: समाज नियम jankari सभी सदस्य आपसी सहयोग बनाए रखें",
                        "naya option add karo: आधिकारिक पोर्टल link https://oadrajputsamaj.org",
                        "reels off karo",
                        "jobs hide karo",
                        "maintenance on karo ऐप अपडेट हो रहा है"
                    )
                    samplePrompts.forEach { sample ->
                        Surface(
                            color = SoftGoldCream,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, HeritageGold),
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .clickable {
                                    promptInput = sample
                                    val result = DynamicModulePromptParser.parse(sample, uiState.remoteUiConfig, modules)
                                    parsedPrompt = result
                                    editablePreviewModule = (result.action as? DynamicPromptAction.CreateModule)?.module
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Text(sample, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = DeepSaffron, maxLines = 1)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = promptInput,
                    onValueChange = {
                        promptInput = it
                        parsedPrompt = null
                        editablePreviewModule = null
                    },
                    label = { Text("प्रॉम्प्ट लिखें (जैसे: naya option add karo: ... form jisme ... ho)") },
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalMaroon,
                        unfocusedBorderColor = HeritageGold
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_option_prompt_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val result = DynamicModulePromptParser.parse(promptInput, uiState.remoteUiConfig, modules)
                            parsedPrompt = result
                            editablePreviewModule = (result.action as? DynamicPromptAction.CreateModule)?.module
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("ai_option_parse_btn")
                    ) {
                        Text("प्रीव्यू तैयार करें", color = BrightGold, fontWeight = FontWeight.ExtraBold)
                    }
                    if (promptInput.isNotBlank() || parsedPrompt != null) {
                        OutlinedButton(
                            onClick = {
                                promptInput = ""
                                parsedPrompt = null
                                editablePreviewModule = null
                            },
                            border = BorderStroke(1.dp, HeritageGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("साफ़", color = RoyalMaroon, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Editable Confirmation Preview Card
                parsedPrompt?.let { parsed ->
                    val action = parsed.action
                    Surface(
                        color = if (action != null) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.3.dp, if (action != null) EmeraldVerified else AlertCrimson),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_option_confirmation_preview")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (action != null) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = if (action != null) EmeraldVerified else AlertCrimson,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (action != null) "पुष्टि प्रीव्यू — Publish से पहले जांचें / बदलें" else "कमांड समझ नहीं आई",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    color = if (action != null) EmeraldVerified else AlertCrimson
                                )
                            }

                            when (action) {
                                null -> {
                                    Text(parsed.errorHintHindi.orEmpty(), fontSize = 11.5.sp, color = TextDarkBrown, lineHeight = 16.sp)
                                }

                                is DynamicPromptAction.ToggleRemoteConfig -> {
                                    action.summaryLinesHindi.forEach { line ->
                                        Text("• $line", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDarkBrown)
                                    }
                                }

                                is DynamicPromptAction.CreateModule -> {
                                    val mod = editablePreviewModule ?: action.module
                                    Text(
                                        text = "प्रकार: ${mod.resolvedTemplate().labelHindi}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RoyalMaroon
                                    )
                                    OutlinedTextField(
                                        value = mod.title,
                                        onValueChange = { editablePreviewModule = mod.copy(title = it) },
                                        label = { Text("शीर्षक") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = mod.subtitle,
                                        onValueChange = { editablePreviewModule = mod.copy(subtitle = it) },
                                        label = { Text("उप-शीर्षक") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (mod.resolvedTemplate() == DynamicModuleTemplateType.FORM_SYSTEM) {
                                        Text("पता चली फ़ॉर्म फ़ील्ड्स (${mod.formFields.size}):", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = TextDarkBrown)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            mod.formFields.forEach { f ->
                                                Surface(color = CardPureWhite, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, HeritageGold)) {
                                                    Text(
                                                        text = "${f.label} (${f.resolvedType().name})",
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = RoyalMaroon,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    } else if (mod.resolvedTemplate() == DynamicModuleTemplateType.INFO_PAGE) {
                                        OutlinedTextField(
                                            value = mod.contentText,
                                            onValueChange = { editablePreviewModule = mod.copy(contentText = it) },
                                            label = { Text("विस्तृत जानकारी") },
                                            maxLines = 4,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    } else if (mod.resolvedTemplate() == DynamicModuleTemplateType.WEB_LINK) {
                                        OutlinedTextField(
                                            value = mod.targetUrl,
                                            onValueChange = { editablePreviewModule = mod.copy(targetUrl = it) },
                                            label = { Text("वेब लिंक (https://)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }

                                is DynamicPromptAction.SetModuleVisibility -> {
                                    Text("• ${action.summaryHindi}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDarkBrown)
                                }

                                is DynamicPromptAction.DeleteModule -> {
                                    Text("• ${action.summaryHindi}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AlertCrimson)
                                }
                            }

                            if (action != null) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            when (action) {
                                                is DynamicPromptAction.ToggleRemoteConfig -> {
                                                    samajViewModel.saveRemoteUiConfig(
                                                        action.updatedConfig,
                                                        customSuccessMessage = "✅ लागू किया गया: ${action.summaryLinesHindi.joinToString(" • ")}"
                                                    )
                                                }
                                                is DynamicPromptAction.CreateModule -> {
                                                    val finalMod = editablePreviewModule ?: action.module
                                                    samajViewModel.upsertDynamicModule(finalMod, isNew = true)
                                                }
                                                is DynamicPromptAction.SetModuleVisibility -> {
                                                    samajViewModel.toggleDynamicModuleVisibility(action.module.id, action.isVisible)
                                                }
                                                is DynamicPromptAction.DeleteModule -> {
                                                    samajViewModel.deleteDynamicModule(action.module.id)
                                                }
                                            }
                                            promptInput = ""
                                            parsedPrompt = null
                                            editablePreviewModule = null
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("ai_option_publish_live_btn")
                                    ) {
                                        Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Publish Live", color = Color.White, fontWeight = FontWeight.ExtraBold)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            parsedPrompt = null
                                            editablePreviewModule = null
                                        },
                                        border = BorderStroke(1.dp, TextMutedBrown),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("रद्द", color = TextDarkBrown, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. DYNAMIC MODULES LIST & SUBMISSIONS VIEWER
        Card(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.2.dp, HeritageGold),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "लाइव डायनेमिक ऑप्शन्स (${modules.size})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                        Text(
                            text = "collection: dynamic_modules • फ़ॉर्म एंट्री देखें व मैनेज करें",
                            fontSize = 11.sp,
                            color = TextMutedBrown
                        )
                    }
                    IconButton(onClick = { samajViewModel.refreshAllDynamicModulesForAdmin() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "रिफ्रेश", tint = RoyalMaroon)
                    }
                    Button(
                        onClick = {
                            isCreatingNew = true
                            editingModule = DynamicModule(order = modules.size)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = BrightGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("नया", color = BrightGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                if (modules.isEmpty()) {
                    Surface(
                        color = WarmSandSurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "अभी कोई डायनेमिक ऑप्शन नहीं है। ऊपर AI प्रॉम्प्ट बॉक्स से नया फ़ॉर्म, सूची या लिंक जोड़ें।",
                            fontSize = 12.sp,
                            color = TextMutedBrown,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    modules.sortedBy { it.order }.forEach { mod ->
                        Surface(
                            color = if (mod.isVisible) SoftGoldCream.copy(alpha = 0.7f) else Color(0xFFF3EFEA),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (mod.isVisible) HeritageGold else Color.LightGray),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Surface(shape = CircleShape, color = RoyalMaroon, modifier = Modifier.size(36.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(remoteSectionIconVector(mod.iconName), contentDescription = null, tint = BrightGold, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(mod.title, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = RoyalMaroon, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            text = "${mod.resolvedTemplate().badge} • ${mod.subtitle.ifBlank { mod.resolvedTemplate().labelHindi }}",
                                            fontSize = 11.sp,
                                            color = TextMutedBrown,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Switch(
                                        checked = mod.isVisible,
                                        onCheckedChange = { vis -> samajViewModel.toggleDynamicModuleVisibility(mod.id, vis) },
                                        colors = SwitchDefaults.colors(checkedTrackColor = EmeraldVerified, checkedThumbColor = Color.White)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (mod.resolvedTemplate() == DynamicModuleTemplateType.FORM_SYSTEM) {
                                        OutlinedButton(
                                            onClick = { samajViewModel.loadDynamicModuleSubmissions(mod) },
                                            border = BorderStroke(1.dp, EmeraldVerified),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.heightIn(min = 40.dp).padding(end = 4.dp)
                                        ) {
                                            Icon(Icons.Default.ListAlt, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("एंट्री देखें", color = EmeraldVerified, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    IconButton(onClick = {
                                        isCreatingNew = false
                                        editingModule = mod
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "संपादित करें", tint = DeepSaffron, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { pendingDeleteModule = mod }) {
                                        Icon(Icons.Default.Delete, contentDescription = "हटाएँ", tint = AlertCrimson, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add/Edit Dialog
    editingModule?.let { mod ->
        _DynamicModuleEditorDialog(
            initial = mod,
            isNew = isCreatingNew,
            onDismiss = { editingModule = null },
            onSave = { updated ->
                samajViewModel.upsertDynamicModule(updated, isNew = isCreatingNew)
                editingModule = null
            }
        )
    }

    // Delete Confirmation
    pendingDeleteModule?.let { mod ->
        AlertDialog(
            onDismissRequest = { pendingDeleteModule = null },
            title = { Text("डायनेमिक ऑप्शन हटाएँ?", fontWeight = FontWeight.ExtraBold, color = RoyalMaroon) },
            text = { Text("\"${mod.title}\" को सभी उपयोगकर्ताओं के ऐप से हटाया जाएगा।") },
            confirmButton = {
                Button(
                    onClick = {
                        samajViewModel.deleteDynamicModule(mod.id)
                        pendingDeleteModule = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson)
                ) {
                    Text("हटाएँ", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteModule = null }) {
                    Text("रद्द करें", color = RoyalMaroon)
                }
            }
        )
    }

    // Submissions Viewer Dialog
    if (uiState.showDynamicSubmissionsDialog) {
        AlertDialog(
            onDismissRequest = { samajViewModel.dismissDynamicSubmissionsDialog() },
            title = {
                Text(
                    text = "फ़ॉर्म एंट्रीज़: ${uiState.dynamicSubmissionsModuleTitle}",
                    fontWeight = FontWeight.ExtraBold,
                    color = RoyalMaroon,
                    fontSize = 15.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when {
                        uiState.isLoadingDynamicSubmissions -> {
                            Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = RoyalMaroon)
                            }
                        }
                        uiState.dynamicSubmissionsError != null -> {
                            Text(uiState.dynamicSubmissionsError.orEmpty(), color = AlertCrimson, fontSize = 12.sp)
                        }
                        uiState.dynamicModuleSubmissions.isEmpty() -> {
                            Text("अभी तक कोई फ़ॉर्म एंट्री प्राप्त नहीं हुई है।", color = TextMutedBrown, fontSize = 12.5.sp)
                        }
                        else -> {
                            uiState.dynamicModuleSubmissions.forEach { sub ->
                                Surface(
                                    color = WarmSandSurface,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, HeritageGold),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = "${sub.userName.ifBlank { "सदस्य" }} ${if (sub.userPhone.isNotBlank()) "• ${sub.userPhone}" else ""}",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.5.sp,
                                            color = RoyalMaroon
                                        )
                                        Text(
                                            text = formatSubmissionTime(sub.submittedAtMillis),
                                            fontSize = 10.sp,
                                            color = TextMutedBrown
                                        )
                                        HorizontalDivider(color = HeritageGold.copy(alpha = 0.3f))
                                        sub.values.forEach { (k, v) ->
                                            Text("$k: $v", fontSize = 11.5.sp, color = TextDarkBrown)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { samajViewModel.dismissDynamicSubmissionsDialog() },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon)
                ) {
                    Text("बंद करें", color = BrightGold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun _DynamicModuleEditorDialog(
    initial: DynamicModule,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (DynamicModule) -> Unit
) {
    var title by remember(initial.id) { mutableStateOf(initial.title) }
    var subtitle by remember(initial.id) { mutableStateOf(initial.subtitle) }
    var templateType by remember(initial.id) { mutableStateOf(initial.resolvedTemplate()) }
    var contentText by remember(initial.id) { mutableStateOf(initial.contentText) }
    var targetUrl by remember(initial.id) { mutableStateOf(initial.targetUrl) }
    var formFieldsCsv by remember(initial.id) { mutableStateOf(initial.formFields.joinToString(", ") { it.label }) }
    var listItemsRaw by remember(initial.id) {
        mutableStateOf(initial.listItems.joinToString("\n") { "${it.title} | ${it.subtitle} | ${it.phoneOrLink}" })
    }
    var iconName by remember(initial.id) { mutableStateOf(initial.iconName) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "नया डायनेमिक ऑप्शन" else "ऑप्शन संपादित करें", fontWeight = FontWeight.ExtraBold, color = RoyalMaroon) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it; errorMsg = null }, label = { Text("शीर्षक *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("उप-शीर्षक") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Text("टेम्पलेट प्रकार:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    DynamicModuleTemplateType.entries.forEach { type ->
                        FilterChip(
                            selected = templateType == type,
                            onClick = { templateType = type },
                            label = { Text(type.badge, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalMaroon, selectedLabelColor = BrightGold)
                        )
                    }
                }

                when (templateType) {
                    DynamicModuleTemplateType.INFO_PAGE -> {
                        OutlinedTextField(value = contentText, onValueChange = { contentText = it }, label = { Text("पेज विवरण / जानकारी") }, minLines = 3, maxLines = 5, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = targetUrl, onValueChange = { targetUrl = it }, label = { Text("वैकल्पिक लिंक (https://)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    DynamicModuleTemplateType.FORM_SYSTEM -> {
                        OutlinedTextField(value = formFieldsCsv, onValueChange = { formFieldsCsv = it }, label = { Text("फ़ॉर्म फ़ील्ड्स (कॉमा से अलग लिखें)") }, placeholder = { Text("नाम, मोबाइल, उम्र, पता") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = contentText, onValueChange = { contentText = it }, label = { Text("निर्देश (वैकल्पिक)") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                    }
                    DynamicModuleTemplateType.LIST_DIRECTORY -> {
                        OutlinedTextField(
                            value = listItemsRaw,
                            onValueChange = { listItemsRaw = it },
                            label = { Text("सूची आइटम (हर लाइन: नाम | विवरण | फ़ोन/लिंक)") },
                            minLines = 3,
                            maxLines = 6,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    DynamicModuleTemplateType.WEB_LINK -> {
                        OutlinedTextField(value = targetUrl, onValueChange = { targetUrl = it; errorMsg = null }, label = { Text("वेब लिंक (https://...) *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                }

                Text("आइकन:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RemoteUiRouteValidator.SAFE_ICON_OPTIONS.forEach { (key, _) ->
                        val sel = iconName.equals(key, ignoreCase = true)
                        Surface(
                            shape = CircleShape,
                            color = if (sel) RoyalMaroon else WarmSandSurface,
                            border = BorderStroke(1.dp, if (sel) BrightGold else HeritageGold),
                            modifier = Modifier.size(44.dp).clickable { iconName = key }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(remoteSectionIconVector(key), contentDescription = key, tint = if (sel) BrightGold else RoyalMaroon, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }

                errorMsg?.let { Text(it, color = AlertCrimson, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    if (cleanTitle.isBlank()) {
                        errorMsg = "कृपया शीर्षक लिखें।"
                        return@Button
                    }
                    if (templateType == DynamicModuleTemplateType.WEB_LINK && !RemoteUiRouteValidator.isExternalHttpUrl(targetUrl)) {
                        errorMsg = "कृपया वैध https:// या http:// लिंक दर्ज करें।"
                        return@Button
                    }
                    val parsedFields = if (templateType == DynamicModuleTemplateType.FORM_SYSTEM) {
                        formFieldsCsv.split(",")
                            .map { it.trim() }
                            .filter { it.isNotBlank() }
                            .map { DynamicFormField(label = it, type = DynamicFormFieldType.inferFromLabel(it).name, required = true) }
                    } else initial.formFields

                    val parsedList = if (templateType == DynamicModuleTemplateType.LIST_DIRECTORY) {
                        listItemsRaw.lines()
                            .map { it.trim() }
                            .filter { it.isNotBlank() }
                            .mapNotNull { line ->
                                val parts = line.split("|").map { it.trim() }
                                val itemTitle = parts.getOrNull(0).orEmpty()
                                if (itemTitle.isBlank()) null
                                else DynamicListItem(itemTitle, parts.getOrNull(1).orEmpty(), parts.getOrNull(2).orEmpty())
                            }
                    } else initial.listItems

                    onSave(
                        initial.copy(
                            title = cleanTitle,
                            subtitle = subtitle.trim(),
                            templateType = templateType.name,
                            iconName = RemoteUiRouteValidator.sanitizeIconName(iconName),
                            contentText = contentText.trim(),
                            targetUrl = targetUrl.trim(),
                            formFields = parsedFields,
                            listItems = parsedList
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon)
            ) {
                Text("Publish Live", color = BrightGold, fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("रद्द करें", color = TextDarkBrown) }
        }
    )
}

private fun formatSubmissionTime(millis: Long): String {
    if (millis <= 0L) return ""
    return runCatching {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(millis))
    }.getOrDefault("")
}
