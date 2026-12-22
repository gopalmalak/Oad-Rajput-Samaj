package com.example.ui.screens

import com.example.ui.components.*


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CustomRemoteSection
import com.example.model.RemoteUiConfig
import com.example.model.RemoteUiRouteValidator
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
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

fun remoteSectionIconVector(iconName: String): ImageVector = when (iconName.trim().uppercase()) {
    "CAMPAIGN" -> Icons.Default.Campaign
    "EVENT" -> Icons.Default.Event
    "HEART" -> Icons.Default.Favorite
    "WORK" -> Icons.Default.BusinessCenter
    "BLOOD" -> Icons.Default.Bloodtype
    "SCHOOL" -> Icons.Default.School
    "TEMPLE" -> Icons.Default.AccountBalance
    "GROUPS" -> Icons.Default.Groups
    "SECURITY" -> Icons.Default.Security
    "VOLUNTEER" -> Icons.Default.VolunteerActivism
    "BADGE" -> Icons.Default.Badge
    "PLAY" -> Icons.Default.PlayArrow
    "CHAT" -> Icons.AutoMirrored.Filled.Chat
    "LINK" -> Icons.Default.Link
    "INFO" -> Icons.Default.Info
    else -> Icons.Default.Star
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminRemoteAppManagerCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val feedbackState = rememberActionFeedbackState()
    ActionFeedbackHandler(
        successMessage = feedbackState.successMessage,
        errorMessage = feedbackState.errorMessage
    )
    val config = uiState.remoteUiConfig

    var bannerInput by remember(config.announcementBannerText) {
        mutableStateOf(config.announcementBannerText)
    }
    var maintenanceMsgInput by remember(config.maintenanceMessage) {
        mutableStateOf(config.maintenanceMessage)
    }
    var showLabelsEditor by remember { mutableStateOf(false) }
    var editableLabels by remember(config.customLabels) {
        mutableStateOf(config.customLabels)
    }

    var sectionDialogState by remember { mutableStateOf<CustomRemoteSection?>(null) }
    var isCreatingNewSection by remember { mutableStateOf(false) }
    var pendingDeleteSection by remember { mutableStateOf<CustomRemoteSection?>(null) }

    val activeFlagsCount = remember(config) {
        listOf(
            config.reelsEnabled,
            config.storiesEnabled,
            config.postsEnabled,
            config.chatEnabled,
            config.callsEnabled,
            config.matrimonyEnabled,
            config.jobsEnabled,
            config.bloodDonorEnabled,
            config.blueTickEnabled
        ).count { it }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_remote_ui_manager"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. HEADER CARD
        Card(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, BrightGold),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(DeepMaroon, RoyalMaroon)))
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = BrightGold.copy(alpha = 0.2f),
                        border = BorderStroke(1.5.dp, BrightGold),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.SettingsRemote,
                                contentDescription = "Remote App Manager",
                                tint = BrightGold,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "रिमोट कंट्रोल व AI ऑप्शन बिल्डर",
                            color = BrightGold,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "बिना Play Store अपडेट के फ़ॉर्म, सूची, जानकारी पेज, वेब लिंक व फ़ीचर बदलें • $activeFlagsCount/9 फ़ीचर चालू",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // 1B. AI PROMPT OPTION BUILDER + DYNAMIC MODULES + SUBMISSIONS VIEWER
        AdminDynamicOptionBuilderSection(
            uiState = uiState,
            samajViewModel = samajViewModel
        )

        // 2. FEATURE TOGGLE SWITCHES (9 FLAGS)
        Card(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.2.dp, HeritageGold),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "लाइव फ़ीचर टॉगल (Feature Flags)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                    Surface(
                        color = SoftGoldCream,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, HeritageGold)
                    ) {
                        Text(
                            text = "$activeFlagsCount/9 ON",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepSaffron,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                val flags = listOf(
                    Triple("reelsEnabled", "रील्स (Reels)", config.reelsEnabled),
                    Triple("storiesEnabled", "स्टोरीज़ (Stories)", config.storiesEnabled),
                    Triple("postsEnabled", "पोस्ट फ़ीड (Posts)", config.postsEnabled),
                    Triple("chatEnabled", "चैट व ग्रुप्स (Chat)", config.chatEnabled),
                    Triple("callsEnabled", "वॉइस / वीडियो कॉल (Calls)", config.callsEnabled),
                    Triple("matrimonyEnabled", "वैवाहिक केंद्र (Matrimony)", config.matrimonyEnabled),
                    Triple("jobsEnabled", "व्यापार व रोजगार (Jobs)", config.jobsEnabled),
                    Triple("bloodDonorEnabled", "रक्तदान SOS नेटवर्क", config.bloodDonorEnabled),
                    Triple("blueTickEnabled", "ब्लू टिक सदस्यता (Blue Tick)", config.blueTickEnabled)
                )

                flags.forEachIndexed { idx, (key, label, isEnabled) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDarkBrown
                            )
                            Text(
                                text = if (isEnabled) "सक्रिय (सभी उपयोगकर्ताओं के लिए चालू)" else "बंद (सुरक्षित रूप से छिपा/ब्लॉक)",
                                fontSize = 11.sp,
                                color = if (isEnabled) EmeraldVerified else AlertCrimson
                            )
                        }
                        Switch(
                            checked = isEnabled,
                            onCheckedChange = { samajViewModel.toggleRemoteUiFlag(key, it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldVerified,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = AlertCrimson.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.testTag("remote_flag_switch_$key")
                        )
                    }
                    if (idx < flags.lastIndex) {
                        HorizontalDivider(color = HeritageGold.copy(alpha = 0.25f))
                    }
                }
            }
        }

        // 4. ANNOUNCEMENT BANNER, MAINTENANCE MODE & CUSTOM LABELS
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
                Text(
                    text = "बैनर, मेंटेनेंस मोड व कस्टम लेबल",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = RoyalMaroon
                )

                // Remote Maintenance Toggle
                Surface(
                    color = if (config.maintenanceEnabled) Color(0xFFFFEBEE) else WarmSandSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (config.maintenanceEnabled) AlertCrimson else HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "रिमोट मेंटेनेंस मोड",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (config.maintenanceEnabled) AlertCrimson else RoyalMaroon
                                )
                                Text(
                                    text = "चालू होने पर सामान्य उपयोगकर्ताओं को मेंटेनेंस संदेश दिखेगा",
                                    fontSize = 11.sp,
                                    color = TextMutedBrown
                                )
                            }
                            Switch(
                                checked = config.maintenanceEnabled,
                                onCheckedChange = { samajViewModel.toggleRemoteUiFlag("maintenanceEnabled", it) },
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = AlertCrimson,
                                    checkedThumbColor = Color.White
                                ),
                                modifier = Modifier.testTag("remote_ui_maintenance_switch")
                            )
                        }
                        OutlinedTextField(
                            value = maintenanceMsgInput,
                            onValueChange = { maintenanceMsgInput = it },
                            label = { Text("मेंटेनेंस संदेश (वैकल्पिक)") },
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Announcement Banner Text
                OutlinedTextField(
                    value = bannerInput,
                    onValueChange = { bannerInput = it },
                    label = { Text("होम घोषणा बैनर टेक्स्ट (खाली = छुपा हुआ)") },
                    placeholder = { Text("जैसे: राष्ट्रीय समाज महासम्मेलन 25 मार्च को जयपुर में!") },
                    maxLines = 3,
                    trailingIcon = {
                        if (bannerInput.isNotBlank()) {
                            IconButton(onClick = { bannerInput = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "बैनर साफ़ करें")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("remote_ui_banner_input")
                )

                // Expandable Custom Menu/Section Labels Editor
                OutlinedButton(
                    onClick = { showLabelsEditor = !showLabelsEditor },
                    border = BorderStroke(1.dp, HeritageGold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Tune, contentDescription = null, tint = RoyalMaroon, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (showLabelsEditor) "कस्टम लेबल बंद करें" else "मेनू / सेक्शन लेबल संपादित करें (${editableLabels.size})",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }

                if (showLabelsEditor) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(WarmSandSurface, RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "खाली छोड़ने पर ऐप का डिफ़ॉल्ट नाम दिखेगा।",
                            fontSize = 11.sp,
                            color = TextMutedBrown
                        )
                        RemoteUiConfig.LABEL_KEYS.forEach { (key, titleHindi) ->
                            OutlinedTextField(
                                value = editableLabels[key].orEmpty(),
                                onValueChange = { newVal ->
                                    editableLabels = editableLabels.toMutableMap().apply {
                                        if (newVal.isBlank()) remove(key) else put(key, newVal)
                                    }
                                },
                                label = { Text(titleHindi, fontSize = 11.5.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                ActionLoadingButton(
                    onClick = {
                        feedbackState.startLoading("रिमोट यूआई सेटिंग्स सहेज रहा है...")
                        samajViewModel.saveRemoteUiConfig(
                            config.copy(
                                announcementBannerText = bannerInput.trim(),
                                maintenanceMessage = maintenanceMsgInput.trim(),
                                customLabels = editableLabels
                            ),
                            customSuccessMessage = "✅ बैनर, मेंटेनेंस व कस्टम लेबल सहेजे गए!"
                        )
                        feedbackState.onSuccess("सफलतापूर्वक सेटिंग्स सेव हो गईं ✅")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("remote_ui_save_texts_btn"),
                    isSaving = feedbackState.isSaving,
                    loadingText = feedbackState.loadingText,
                    buttonText = "बैनर, मेंटेनेंस व लेबल सहेजें",
                    containerColor = SaffronPrimary
                )
            }
        }
        ActionLoadingOverlay(
            isSaving = feedbackState.isSaving,
            loadingText = feedbackState.loadingText
        )

        // 5. CUSTOM SECTIONS MANAGER (custom_sections)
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
                            text = "डायनेमिक कस्टम कार्ड्स (${config.customSections.size})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                        Text(
                            text = "होम पर नए विकल्प जोड़ें, क्रम बदलें या छुपाएँ (केवल https:// या ऐप पेज)",
                            fontSize = 11.sp,
                            color = TextMutedBrown
                        )
                    }
                    Button(
                        onClick = {
                            isCreatingNewSection = true
                            sectionDialogState = CustomRemoteSection(order = config.customSections.size)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("remote_ui_add_section_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "जोड़ें", tint = BrightGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("जोड़ें", color = BrightGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                val sortedSections = remember(config.customSections) {
                    config.customSections.sortedBy { it.order }
                }

                if (sortedSections.isEmpty()) {
                    Surface(
                        color = WarmSandSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "अभी कोई कस्टम कार्ड नहीं है। \"जोड़ें\" दबाकर या कमांड बॉक्स से नया समुदाय विकल्प जोड़ें।",
                            fontSize = 12.sp,
                            color = TextMutedBrown,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    sortedSections.forEachIndexed { idx, sec ->
                        Surface(
                            color = if (sec.isVisible) SoftGoldCream.copy(alpha = 0.65f) else Color(0xFFF3EFEA),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (sec.isVisible) HeritageGold else Color.LightGray),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("remote_section_item_${sec.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = RoyalMaroon,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = remoteSectionIconVector(sec.iconName),
                                                contentDescription = sec.iconName,
                                                tint = BrightGold,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = sec.title,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = RoyalMaroon,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (sec.subtitle.isNotBlank()) {
                                            Text(
                                                text = sec.subtitle,
                                                fontSize = 11.5.sp,
                                                color = TextDarkBrown,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = RemoteUiRouteValidator.routeDisplayLabel(sec.targetUrlOrRoute),
                                            fontSize = 10.5.sp,
                                            color = TextMutedBrown,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Switch(
                                        checked = sec.isVisible,
                                        onCheckedChange = { vis ->
                                            samajViewModel.upsertRemoteCustomSection(sec.copy(isVisible = vis))
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedTrackColor = EmeraldVerified,
                                            checkedThumbColor = Color.White
                                        )
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { samajViewModel.moveRemoteCustomSection(sec.id, moveUp = true) },
                                        enabled = idx > 0
                                    ) {
                                        Icon(
                                            Icons.Default.ArrowUpward,
                                            contentDescription = "ऊपर ले जाएँ",
                                            tint = if (idx > 0) RoyalMaroon else Color.Gray,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { samajViewModel.moveRemoteCustomSection(sec.id, moveUp = false) },
                                        enabled = idx < sortedSections.lastIndex
                                    ) {
                                        Icon(
                                            Icons.Default.ArrowDownward,
                                            contentDescription = "नीचे ले जाएँ",
                                            tint = if (idx < sortedSections.lastIndex) RoyalMaroon else Color.Gray,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            isCreatingNewSection = false
                                            sectionDialogState = sec
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "संपादित करें",
                                            tint = DeepSaffron,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { pendingDeleteSection = sec }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "हटाएँ",
                                            tint = AlertCrimson,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Custom Section Dialog
    sectionDialogState?.let { editing ->
        _CustomRemoteSectionEditorDialog(
            initialSection = editing,
            isNew = isCreatingNewSection,
            onDismiss = { sectionDialogState = null },
            onSave = { saved ->
                samajViewModel.upsertRemoteCustomSection(saved)
                sectionDialogState = null
            }
        )
    }

    // Delete Confirmation Dialog
    pendingDeleteSection?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteSection = null },
            title = { Text("कस्टम सेक्शन हटाएँ?", fontWeight = FontWeight.ExtraBold, color = RoyalMaroon) },
            text = { Text("\"${target.title}\" को सभी उपयोगकर्ताओं के होम डैशबोर्ड से हटाया जाएगा।") },
            confirmButton = {
                Button(
                    onClick = {
                        samajViewModel.deleteRemoteCustomSection(target.id)
                        pendingDeleteSection = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson)
                ) {
                    Text("हटाएँ", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteSection = null }) {
                    Text("रद्द करें", color = RoyalMaroon)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun _CustomRemoteSectionEditorDialog(
    initialSection: CustomRemoteSection,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (CustomRemoteSection) -> Unit
) {
    var title by remember(initialSection.id) { mutableStateOf(initialSection.title) }
    var subtitle by remember(initialSection.id) { mutableStateOf(initialSection.subtitle) }
    var iconName by remember(initialSection.id) { mutableStateOf(initialSection.iconName) }
    var target by remember(initialSection.id) { mutableStateOf(initialSection.targetUrlOrRoute) }
    var isVisible by remember(initialSection.id) { mutableStateOf(initialSection.isVisible) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isNew) "नया कस्टम कार्ड जोड़ें" else "कस्टम कार्ड संपादित करें",
                fontWeight = FontWeight.ExtraBold,
                color = RoyalMaroon
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorMsg = null
                    },
                    label = { Text("शीर्षक *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("उप-शीर्षक / विवरण") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = target,
                    onValueChange = {
                        target = it
                        errorMsg = null
                    },
                    label = { Text("लक्ष्य (ऐप रूट या https:// लिंक) *") },
                    placeholder = { Text("DONATIONS या https://...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("त्वरित ऐप रूट चुनें:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    RemoteUiRouteValidator.INTERNAL_ROUTES.take(10).forEach { (key, label) ->
                        FilterChip(
                            selected = target.trim().equals(key, ignoreCase = true),
                            onClick = {
                                target = key
                                errorMsg = null
                            },
                            label = { Text(label, fontSize = 10.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalMaroon,
                                selectedLabelColor = BrightGold
                            )
                        )
                    }
                }

                Text("आइकन चुनें:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RemoteUiRouteValidator.SAFE_ICON_OPTIONS.forEach { (iconKey, _) ->
                        val selected = iconName.equals(iconKey, ignoreCase = true)
                        Surface(
                            shape = CircleShape,
                            color = if (selected) RoyalMaroon else WarmSandSurface,
                            border = BorderStroke(1.2.dp, if (selected) BrightGold else HeritageGold),
                            modifier = Modifier
                                .size(48.dp)
                                .clickable { iconName = iconKey }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = remoteSectionIconVector(iconKey),
                                    contentDescription = iconKey,
                                    tint = if (selected) BrightGold else RoyalMaroon,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("होम स्क्रीन पर दिखाएँ", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    Switch(checked = isVisible, onCheckedChange = { isVisible = it })
                }

                errorMsg?.let { err ->
                    Text(err, color = AlertCrimson, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    val cleanTarget = target.trim()
                    when {
                        cleanTitle.isBlank() -> errorMsg = "कृपया शीर्षक लिखें।"
                        !RemoteUiRouteValidator.isValidTarget(cleanTarget) -> {
                            errorMsg = "केवल वैध ऐप रूट (जैसे HOME, MATRIMONY, DONATIONS) या https:// लिंक दें।"
                        }
                        else -> onSave(
                            initialSection.copy(
                                title = cleanTitle,
                                subtitle = subtitle.trim(),
                                iconName = RemoteUiRouteValidator.sanitizeIconName(iconName),
                                targetUrlOrRoute = RemoteUiRouteValidator.normalizeTarget(cleanTarget),
                                isVisible = isVisible
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon)
            ) {
                Text("सहेजें", color = BrightGold, fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("रद्द करें", color = TextDarkBrown)
            }
        }
    )
}
