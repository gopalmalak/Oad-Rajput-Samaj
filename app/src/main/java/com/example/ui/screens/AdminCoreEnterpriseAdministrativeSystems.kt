package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.AdminEnterpriseSampleRepository
import com.example.model.AdminRole
import com.example.model.AppOpenPopupBannerConfig
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AdminAuditLogEntry
import com.example.model.CommunityExpenseRecord
import com.example.model.StateDemographicMetric
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.IvoryBackground
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown
import com.example.ui.theme.WarmSandSurface
import com.example.viewmodel.SamajUiState
import com.example.viewmodel.SamajViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AdminCoreEnterpriseAdministrativeSystemsTab(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    var selectedSubFilter by remember { mutableIntStateOf(0) }

    val filterChips = listOf(
        0 to "📋 सभी सिस्टम्स (All Systems)",
        8 to "👑 त्रि-स्तरीय एडमिन पदानुक्रम",
        9 to "🏦 दान व बैंक खाता प्रबंधन",
        7 to "🖼️ लिंक वाला ऐप-ओपन पॉपअप बैनर",
        1 to "1. 🛑 मेंटेनेंस व किल-स्विच",
        2 to "2. 📲 फोर्स अपडेट वर्जन कंट्रोलर",
        10 to "🚨 रिपोर्टेड कंटेंट व UGC मॉडरेशन (${uiState.ugcModerationQueue.size})",
        3 to "3. 💰 व्यय लेजर व वित्तीय पारदर्शिता",
        4 to "4. 📜 एडमिन ऑडिट ट्रेल (${uiState.auditLogs.size})",
        5 to "5. 🚫 टॉक्सिक शब्द ब्लैकलिस्ट",
        6 to "6. 📈 समाज डेमोग्राफिक्स ग्रोथ"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_core_enterprise_systems_list"),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Master Admin Ribbon & Filter Bar
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(1.2.dp, HeritageGold)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = DeepMaroon,
                                border = BorderStroke(1.dp, BrightGold),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = BrightGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "सुपर एडमिन पोर्टल • मुख्य प्रशासक नियंत्रण कक्ष",
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "त्रि-स्तरीय पदानुक्रम, दान खाता, पॉपअप बैनर एवं 6 कोर सिस्टम्स",
                                    color = TextMutedBrown,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (uiState.maintenanceConfig.isMaintenanceModeEnabled) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                            border = BorderStroke(1.dp, if (uiState.maintenanceConfig.isMaintenanceModeEnabled) AlertCrimson else EmeraldVerified)
                        ) {
                            Text(
                                text = if (uiState.maintenanceConfig.isMaintenanceModeEnabled) "🛑 मेंटेनेंस ON" else "🟢 लाइव सक्रिय",
                                color = if (uiState.maintenanceConfig.isMaintenanceModeEnabled) AlertCrimson else EmeraldVerified,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = HeritageGold.copy(alpha = 0.35f))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filterChips.forEach { (index, title) ->
                            val selected = selectedSubFilter == index
                            FilterChip(
                                selected = selected,
                                onClick = { selectedSubFilter = index },
                                label = {
                                    Text(
                                        text = title,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepMaroon,
                                    selectedLabelColor = BrightGold,
                                    containerColor = WarmSandSurface,
                                    labelColor = TextDarkBrown
                                ),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) BrightGold else HeritageGold.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier.testTag("admin_core_filter_chip_$index")
                            )
                        }
                    }
                }
            }
        }

        // ====================================================================
        // SECTION A: त्रि-स्तरीय एडमिन पदानुक्रम (STATE & DISTRICT ADMIN DELEGATION)
        // ====================================================================
        if (selectedSubFilter == 0 || selectedSubFilter == 8) {
            item {
                _AdminMultiLevelDelegationCard(
                    uiState = uiState,
                    samajViewModel = samajViewModel
                )
            }
        }

        // ====================================================================
        // SECTION B: दान व बैंक खाता प्रबंधन (DONATION ACCOUNTS & QR TOGGLE)
        // ====================================================================
        if (selectedSubFilter == 0 || selectedSubFilter == 9) {
            item {
                _AdminInlineDonationBankAccountCard(
                    uiState = uiState,
                    samajViewModel = samajViewModel
                )
            }
        }

        // ====================================================================
        // SECTION C: लिंक वाला ऐप-ओपन पॉपअप बैनर (ACTIONABLE POPUP BANNER)
        // ====================================================================
        if (selectedSubFilter == 0 || selectedSubFilter == 7) {
            item {
                _AdminAppOpenPopupBannerManagerCard(
                    uiState = uiState,
                    samajViewModel = samajViewModel
                )
            }
        }

        // ====================================================================
        // SECTION D (CORE SYSTEMS):
        // 1. MAINTENANCE MODE & APP KILL-SWITCH
        // ====================================================================
        if (selectedSubFilter == 0 || selectedSubFilter == 1) {
            item {
                _AdminMaintenanceModeCard(
                    uiState = uiState,
                    samajViewModel = samajViewModel
                )
            }
        }

        // ====================================================================
        // 2. FORCE UPDATE VERSION CONTROLLER
        // ====================================================================
        if (selectedSubFilter == 0 || selectedSubFilter == 2) {
            item {
                _AdminForceUpdateVersionCard(
                    uiState = uiState,
                    samajViewModel = samajViewModel
                )
            }
        }

        // ====================================================================
        // ABUSE / REPORTED CONTENT MODERATION QUEUE (UGC MODERATION DESK)
        // ====================================================================
        if (selectedSubFilter == 0 || selectedSubFilter == 10) {
            item {
                _AdminInlineUgcAbuseModerationCard(
                    uiState = uiState,
                    samajViewModel = samajViewModel
                )
            }
        }

        // ====================================================================
        // 3. EXPENSE LEDGER & FINANCIAL TRANSPARENCY
        // ====================================================================
        if (selectedSubFilter == 0 || selectedSubFilter == 3) {
            item {
                _AdminExpenseLedgerAndBalanceSheetCard(
                    uiState = uiState,
                    samajViewModel = samajViewModel
                )
            }
        }

        // ====================================================================
        // 4. ADMIN AUDIT TRAIL (SECURITY LOG)
        // ====================================================================
        if (selectedSubFilter == 0 || selectedSubFilter == 4) {
            item {
                _AdminAuditTrailSecurityLogCard(
                    uiState = uiState,
                    samajViewModel = samajViewModel
                )
            }
        }

        // ====================================================================
        // 5. IN-APP PROFANITY & TOXIC WORD BLACKLIST FILTER
        // ====================================================================
        if (selectedSubFilter == 0 || selectedSubFilter == 5) {
            item {
                _AdminToxicWordBlacklistFilterCard(
                    uiState = uiState,
                    samajViewModel = samajViewModel
                )
            }
        }

        // ====================================================================
        // 6. SAMAJ DEMOGRAPHIC GROWTH ANALYTICS
        // ====================================================================
        if (selectedSubFilter == 0 || selectedSubFilter == 6) {
            item {
                _AdminDemographicGrowthAnalyticsCard(
                    uiState = uiState
                )
            }
        }
    }
}

// ============================================================================
// SYSTEM 1: MAINTENANCE MODE & APP KILL-SWITCH COMPOSABLE
// ============================================================================
@Composable
private fun _AdminMaintenanceModeCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val config = uiState.maintenanceConfig
    var customNotice by remember(config.maintenanceNoticeHindi) {
        mutableStateOf(config.maintenanceNoticeHindi)
    }
    var resumeTime by remember(config.scheduledResumeTime) {
        mutableStateOf(config.scheduledResumeTime)
    }
    var showPreviewDialog by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.5.dp, if (config.isMaintenanceModeEnabled) AlertCrimson else HeritageGold),
        modifier = Modifier.fillMaxWidth().testTag("admin_maintenance_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (config.isMaintenanceModeEnabled) AlertCrimson else DeepMaroon,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.PowerSettingsNew,
                                contentDescription = null,
                                tint = if (config.isMaintenanceModeEnabled) Color.White else BrightGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "1. मेंटेनेंस मोड एवं ऐप किल-स्विच",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Maintenance Mode & App Kill-Switch (Admin)",
                            color = TextMutedBrown,
                            fontSize = 10.sp
                        )
                    }
                }

                Switch(
                    checked = config.isMaintenanceModeEnabled,
                    onCheckedChange = { isEnabled ->
                        samajViewModel.toggleMaintenanceMode(
                            enabled = isEnabled,
                            noticeHindi = customNotice,
                            resumeTimeHindi = resumeTime
                        )
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AlertCrimson,
                        uncheckedThumbColor = SaffronPrimary,
                        uncheckedTrackColor = WarmSandSurface
                    ),
                    modifier = Modifier.testTag("admin_maintenance_switch")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = if (config.isMaintenanceModeEnabled) Color(0xFFFFEBEE) else Color(0xFFF1F8E9),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (config.isMaintenanceModeEnabled) AlertCrimson.copy(alpha = 0.5f) else EmeraldVerified.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (config.isMaintenanceModeEnabled) Icons.Default.Warning else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (config.isMaintenanceModeEnabled) AlertCrimson else EmeraldVerified,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (config.isMaintenanceModeEnabled) {
                            "⚠️ मेंटेनेंस मोड सक्रिय है! सामान्य उपयोगकर्ता ऐप में प्रवेश नहीं कर सकते। केवल अधिकृत सुपर एडमिन लॉगिन कर सकते हैं।"
                        } else {
                            "✅ ऐप सामान्य रूप से सभी समाज बंधुओं के लिए लाइव है।"
                        },
                        color = if (config.isMaintenanceModeEnabled) AlertCrimson else Color(0xFF2E7D32),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = customNotice,
                onValueChange = { customNotice = it },
                label = { Text("मेंटेनेंस सूचना संदेश (Hindi Notice)", fontSize = 12.sp) },
                modifier = Modifier.fillMaxWidth().testTag("admin_maintenance_notice_field"),
                shape = RoundedCornerShape(10.dp),
                minLines = 2,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = resumeTime,
                onValueChange = { resumeTime = it },
                label = { Text("अपेक्षित पुनः प्रारंभ समय (Estimated Resume Time)", fontSize = 12.sp) },
                placeholder = { Text("उदा. आज सायं 08:00 बजे") },
                modifier = Modifier.fillMaxWidth().testTag("admin_maintenance_resume_time_field"),
                shape = RoundedCornerShape(10.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        samajViewModel.toggleMaintenanceMode(
                            enabled = config.isMaintenanceModeEnabled,
                            noticeHindi = customNotice,
                            resumeTimeHindi = resumeTime
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).testTag("admin_save_maintenance_notice_button")
                ) {
                    Text("संदेश अपडेट करें", fontSize = 12.sp, color = BrightGold, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { showPreviewDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, DeepSaffron),
                    modifier = Modifier.testTag("admin_preview_maintenance_button")
                ) {
                    Icon(imageVector = Icons.Default.NewReleases, contentDescription = null, tint = DeepSaffron, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("प्रिव्यू", fontSize = 12.sp, color = RoyalMaroon, fontWeight = FontWeight.Bold)
                }
            }

            if (showPreviewDialog) {
                Spacer(modifier = Modifier.height(12.dp))
                MaintenanceScreenPreviewCard(
                    notice = customNotice,
                    resumeTime = resumeTime,
                    onDismiss = { showPreviewDialog = false }
                )
            }
        }
    }
}

// ============================================================================
// SYSTEM 2: FORCE UPDATE VERSION CONTROLLER COMPOSABLE
// ============================================================================
@Composable
private fun _AdminForceUpdateVersionCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val context = LocalContext.current
    val config = uiState.versionControlConfig
    var minCodeText by remember(config.minimumSupportedVersionCode) {
        mutableStateOf(config.minimumSupportedVersionCode.toString())
    }
    var latestVersionText by remember(config.latestPlayStoreVersionName) {
        mutableStateOf(config.latestPlayStoreVersionName)
    }
    var releaseNotesText by remember(config.releaseNotesHindi) {
        mutableStateOf(config.releaseNotesHindi)
    }

    val isClientOutdated = uiState.simulatedClientVersionCode < config.minimumSupportedVersionCode

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.2.dp, HeritageGold),
        modifier = Modifier.fillMaxWidth().testTag("admin_version_control_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = DeepMaroon,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "2. फोर्स अपडेट वर्जन कंट्रोलर",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Play Store Force Update Policy & Client Simulator",
                            color = TextMutedBrown,
                            fontSize = 10.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFE3F2FD),
                    border = BorderStroke(1.dp, Color(0xFF1976D2))
                ) {
                    Text(
                        text = "Play Store: ${config.latestPlayStoreVersionName}",
                        color = Color(0xFF1976D2),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Simulator Strip for Testing Outdated vs Updated Client App
            Surface(
                color = WarmSandSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🧪 टेस्ट डिवाइस क्लाइंट वर्जन सिमुलेटर:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isClientOutdated) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                        ) {
                            Text(
                                text = if (isClientOutdated) "⛔ ऐप अवरुद्ध (Force Update Triggered)" else "✅ सामान्य मान्य (Valid Client)",
                                color = if (isClientOutdated) AlertCrimson else EmeraldVerified,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { samajViewModel.setSimulatedClientVersionCode(99) },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (uiState.simulatedClientVersionCode == 99) AlertCrimson.copy(alpha = 0.15f) else Color.Transparent
                            ),
                            border = BorderStroke(1.dp, if (uiState.simulatedClientVersionCode == 99) AlertCrimson else Color.Gray),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("simulate_old_version_btn")
                        ) {
                            Text("Code: 99 (Outdated)", fontSize = 10.sp, color = AlertCrimson, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { samajViewModel.setSimulatedClientVersionCode(102) },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (uiState.simulatedClientVersionCode == 102) EmeraldVerified.copy(alpha = 0.15f) else Color.Transparent
                            ),
                            border = BorderStroke(1.dp, if (uiState.simulatedClientVersionCode == 102) EmeraldVerified else Color.Gray),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("simulate_new_version_btn")
                        ) {
                            Text("Code: 102 (Latest)", fontSize = 10.sp, color = EmeraldVerified, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = minCodeText,
                    onValueChange = { minCodeText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("न्यूनतम कोड (Min Code)", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).testTag("admin_min_version_code_field"),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = latestVersionText,
                    onValueChange = { latestVersionText = it },
                    label = { Text("प्ले स्टोर वर्जन नाम", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f).testTag("admin_latest_version_name_field"),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = releaseNotesText,
                onValueChange = { releaseNotesText = it },
                label = { Text("नया क्या है? (Release Notes in Hindi)", fontSize = 11.sp) },
                modifier = Modifier.fillMaxWidth().testTag("admin_release_notes_field"),
                shape = RoundedCornerShape(10.dp),
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val minCode = minCodeText.toIntOrNull() ?: config.minimumSupportedVersionCode
                        samajViewModel.updateVersionPolicy(
                            minVersionCode = minCode,
                            latestVersionName = latestVersionText,
                            releaseNotesHindi = releaseNotesText,
                            simulatedClientCode = uiState.simulatedClientVersionCode
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1.2f).testTag("admin_save_version_policy_btn")
                ) {
                    Text("वर्जन पॉलिसी सहेजें", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(config.playStoreUrl))
                            context.startActivity(intent)
                        } catch (e: ActivityNotFoundException) {
                            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(config.playStoreUrl))
                            context.startActivity(webIntent)
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier.weight(1f).testTag("admin_test_play_store_btn")
                ) {
                    Icon(imageVector = Icons.Default.OpenInNew, contentDescription = null, tint = RoyalMaroon, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Play Store", fontSize = 11.sp, color = RoyalMaroon, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ============================================================================
// SYSTEM 3: EXPENSE LEDGER & FINANCIAL TRANSPARENCY COMPOSABLE
// ============================================================================
@Composable
private fun _AdminExpenseLedgerAndBalanceSheetCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val totalDonationCollected = 9260500L // Cumulative across causes & receipts
    val totalExpensesUtilized = uiState.communityExpenses.sumOf { it.amountInr }
    val netBalance = totalDonationCollected - totalExpensesUtilized
    val expensePercentage = ((totalExpensesUtilized.toFloat() / totalDonationCollected.toFloat()) * 100f).coerceIn(0f, 100f)

    val currencyFormatter = NumberFormat.getNumberInstance(Locale("en", "IN"))

    var showAddExpenseForm by remember { mutableStateOf(false) }
    var causeTitleInput by remember { mutableStateOf("") }
    var categoryInput by remember { mutableStateOf("🏛️ मंदिर निर्माण व जीर्णोद्धार") }
    var vendorInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var voucherInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }

    val categoryPresets = listOf(
        "🏛️ मंदिर निर्माण व जीर्णोद्धार",
        "🎓 छात्रावास एवं शिक्षा विस्तार",
        "📚 मेधावी छात्रवृत्ति वितरण",
        "🏥 आपातकालीन चिकित्सा सहायता",
        "🤝 सामूहिक विवाह कोष",
        "⚖️ कानूनी सहायता व प्रशासनिक कोष"
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.2.dp, HeritageGold),
        modifier = Modifier.fillMaxWidth().testTag("admin_expense_ledger_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = DeepMaroon,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "3. व्यय लेजर व वित्तीय पारदर्शिता चार्ट",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Community Expense Ledger & Balance Sheet (80G Audited)",
                            color = TextMutedBrown,
                            fontSize = 10.sp
                        )
                    }
                }

                IconButton(
                    onClick = { showAddExpenseForm = !showAddExpenseForm },
                    modifier = Modifier.size(36.dp).background(WarmSandSurface, CircleShape).testTag("toggle_add_expense_form_btn")
                ) {
                    Icon(
                        imageVector = if (showAddExpenseForm) Icons.Default.Close else Icons.Default.Add,
                        contentDescription = "Add Expense",
                        tint = RoyalMaroon
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Master Financial Transparency Balance Sheet Strip
            Surface(
                color = DeepMaroon,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, BrightGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "॥ श्री पाटन धाम व समाज ट्रस्ट वित्तीय तुलन-पत्र (Balance Sheet) ॥",
                        color = BrightGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("कुल प्राप्त दान (Collected)", color = SoftGoldCream, fontSize = 10.sp)
                            Text("₹${currencyFormatter.format(totalDonationCollected)}", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("कुल व्यय (Utilized)", color = SoftGoldCream, fontSize = 10.sp)
                            Text("₹${currencyFormatter.format(totalExpensesUtilized)}", color = Color(0xFFFFCC80), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("शेष सुरक्षित कोष (Reserve)", color = SoftGoldCream, fontSize = 10.sp)
                            Text("₹${currencyFormatter.format(netBalance)}", color = EmeraldVerified, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { expensePercentage / 100f },
                        color = BrightGold,
                        trackColor = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "कोष उपयोगिता: ${expensePercentage.toInt()}% व्यय • ${(100 - expensePercentage.toInt())}% सावधि बैंक रिजर्व",
                        color = SoftGoldCream,
                        fontSize = 9.sp
                    )
                }
            }

            // Collapsible Add Expense Form
            if (showAddExpenseForm) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = WarmSandSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "➕ नया समाज व्यय वाउचर दर्ज करें (Add Expense Voucher)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = causeTitleInput,
                            onValueChange = { causeTitleInput = it },
                            label = { Text("व्यय का शीर्षक / प्रयोजन", fontSize = 11.sp) },
                            placeholder = { Text("उदा. छात्रावास वाटर कूलर एवं सोलर पैनल") },
                            modifier = Modifier.fillMaxWidth().testTag("admin_expense_title_field"),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text("व्यय श्रेणी चुनें:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextDarkBrown)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categoryPresets.forEach { cat ->
                                FilterChip(
                                    selected = categoryInput == cat,
                                    onClick = { categoryInput = cat },
                                    label = { Text(cat, fontSize = 10.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalMaroon,
                                        selectedLabelColor = BrightGold
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = amountInput,
                                onValueChange = { amountInput = it.filter { ch -> ch.isDigit() } },
                                label = { Text("राशि (₹ INR)", fontSize = 11.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("admin_expense_amount_field"),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = voucherInput,
                                onValueChange = { voucherInput = it },
                                label = { Text("वाउचर नं.", fontSize = 11.sp) },
                                placeholder = { Text("EXP-2026-X") },
                                modifier = Modifier.weight(1f).testTag("admin_expense_voucher_field"),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = vendorInput,
                            onValueChange = { vendorInput = it },
                            label = { Text("वेंडर / आपूर्तिकर्ता / लाभार्थी का नाम", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth().testTag("admin_expense_vendor_field"),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = noteInput,
                            onValueChange = { noteInput = it },
                            label = { Text("बिल व ऑडिट सत्यापन नोट", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth().testTag("admin_expense_note_field"),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                val amount = amountInput.toLongOrNull() ?: 10000L
                                samajViewModel.addCommunityExpense(
                                    causeTitleHindi = causeTitleInput,
                                    categoryHindi = categoryInput,
                                    vendorOrBeneficiaryHindi = vendorInput,
                                    amountInr = amount,
                                    voucherNumber = voucherInput,
                                    receiptNoteHindi = noteInput
                                )
                                showAddExpenseForm = false
                                causeTitleInput = ""
                                vendorInput = ""
                                amountInput = ""
                                voucherInput = ""
                                noteInput = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().testTag("admin_submit_expense_btn")
                        ) {
                            Text("✅ वाउचर लेजर में दर्ज करें", fontSize = 12.sp, color = BrightGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("हाल के व्यय वाउचर लॉग (${uiState.communityExpenses.size}):", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
            Spacer(modifier = Modifier.height(6.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.communityExpenses.take(5).forEach { exp ->
                    _ExpenseVoucherItemRow(
                        expense = exp,
                        onDelete = { samajViewModel.deleteCommunityExpense(exp.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun _ExpenseVoucherItemRow(
    expense: CommunityExpenseRecord,
    onDelete: () -> Unit
) {
    val currencyFormatter = NumberFormat.getNumberInstance(Locale("en", "IN"))

    Surface(
        color = WarmSandSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = DeepMaroon.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = expense.voucherNumber,
                            color = DeepMaroon,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = expense.categoryHindi,
                        color = TextMutedBrown,
                        fontSize = 10.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = expense.causeTitleHindi,
                    color = TextDarkBrown,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "वेंडर: ${expense.vendorOrBeneficiaryHindi} • ${expense.expenseDateHindi}",
                    color = TextMutedBrown,
                    fontSize = 10.sp
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "₹${currencyFormatter.format(expense.amountInr)}",
                    color = RoyalMaroon,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp).testTag("delete_expense_${expense.id}")
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Voucher", tint = Color.Gray, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// ============================================================================
// SYSTEM 4: ADMIN AUDIT TRAIL (SECURITY LOG) COMPOSABLE
// ============================================================================
@Composable
private fun _AdminAuditTrailSecurityLogCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    var showOnlyHighAlert by remember { mutableStateOf(false) }

    val displayedLogs = uiState.auditLogs.filter {
        !showOnlyHighAlert || it.isHighAlert
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.2.dp, HeritageGold),
        modifier = Modifier.fillMaxWidth().testTag("admin_audit_trail_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = DeepMaroon,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.HistoryEdu,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "4. एडमिन ऑडिट ट्रेल (Security Log)",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Immutable Admin Activity Audit Trail & Timestamps",
                            color = TextMutedBrown,
                            fontSize = 10.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFEDE7F6),
                    border = BorderStroke(1.dp, Color(0xFF673AB7))
                ) {
                    Text(
                        text = "${uiState.auditLogs.size} लॉग्स",
                        color = Color(0xFF673AB7),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = !showOnlyHighAlert,
                        onClick = { showOnlyHighAlert = false },
                        label = { Text("सभी लॉग्स", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepMaroon,
                            selectedLabelColor = BrightGold
                        )
                    )
                    FilterChip(
                        selected = showOnlyHighAlert,
                        onClick = { showOnlyHighAlert = true },
                        label = { Text("🚨 सुरक्षा अलर्ट्स", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AlertCrimson,
                            selectedLabelColor = Color.White
                        )
                    )
                }

                OutlinedButton(
                    onClick = samajViewModel::clearAuditLogs,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text("क्लियर", fontSize = 10.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                displayedLogs.take(6).forEach { log ->
                    _AuditLogEntryRow(entry = log)
                }
            }
        }
    }
}

@Composable
private fun _AuditLogEntryRow(entry: AdminAuditLogEntry) {
    Surface(
        color = if (entry.isHighAlert) Color(0xFFFFEBEE) else WarmSandSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (entry.isHighAlert) AlertCrimson.copy(alpha = 0.5f) else HeritageGold.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = CircleShape,
                color = if (entry.isHighAlert) AlertCrimson else DeepMaroon,
                modifier = Modifier.size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (entry.isHighAlert) Icons.Default.Warning else Icons.Default.Security,
                        contentDescription = null,
                        tint = if (entry.isHighAlert) Color.White else BrightGold,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${entry.actorNameHindi} • ${entry.actorRoleHindi}",
                        fontWeight = FontWeight.Bold,
                        color = if (entry.isHighAlert) AlertCrimson else RoyalMaroon,
                        fontSize = 11.sp
                    )
                    Text(
                        text = entry.timestampHindi,
                        color = TextMutedBrown,
                        fontSize = 10.sp
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = entry.actionSummaryHindi,
                    color = TextDarkBrown,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
                Text(
                    text = entry.targetDetailsHindi,
                    color = TextMutedBrown,
                    fontSize = 11.sp
                )
            }
        }
    }
}

// ============================================================================
// SYSTEM 5: IN-APP PROFANITY & TOXIC WORD BLACKLIST COMPOSABLE
// ============================================================================
@Composable
private fun _AdminToxicWordBlacklistFilterCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val filterConfig = uiState.toxicWordFilterConfig
    var newWordInput by remember { mutableStateOf("") }
    var testTextInput by remember {
        mutableStateOf("समाज मंच पर कोई अपशब्द या फर्जी प्रचार स्वीकार्य नहीं होगा।")
    }

    val simulatedFilteredText = remember(testTextInput, filterConfig) {
        samajViewModel.sanitizeProfanity(testTextInput)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.2.dp, HeritageGold),
        modifier = Modifier.fillMaxWidth().testTag("admin_toxic_filter_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = DeepMaroon,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Block,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "5. इन-ऐप टॉक्सिक वर्ड ब्लैकलिस्ट",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Automated Profanity & Slur Filter (Posts, Comments, Chats)",
                            color = TextMutedBrown,
                            fontSize = 10.sp
                        )
                    }
                }

                Switch(
                    checked = filterConfig.isFilterEnabled,
                    onCheckedChange = samajViewModel::toggleToxicFilterEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = EmeraldVerified
                    ),
                    modifier = Modifier.testTag("admin_toxic_filter_toggle")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "ब्लैकलिस्ट किए गए शब्द सार्वजनिक पोस्ट्स, कमेंट्स एवं चैट में अपने आप '****' में बदल दिए जाते हैं।",
                color = TextMutedBrown,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Blacklisted Words Tag Cloud
            Surface(
                color = WarmSandSurface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "वर्तमान प्रतिबंधित शब्द (${filterConfig.blacklistedWords.size}):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalMaroon
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filterConfig.blacklistedWords.forEach { word ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFFFEBEE),
                                border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(word, color = AlertCrimson, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove Word",
                                        tint = AlertCrimson,
                                        modifier = Modifier.size(14.dp).clickable {
                                            samajViewModel.removeToxicBlacklistWord(word)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Add new keyword input
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newWordInput,
                    onValueChange = { newWordInput = it },
                    placeholder = { Text("नया प्रतिबंधित शब्द जोड़ें...", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f).testTag("admin_add_toxic_word_field"),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true
                )

                Button(
                    onClick = {
                        samajViewModel.addToxicBlacklistWord(newWordInput)
                        newWordInput = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("admin_add_toxic_word_btn")
                ) {
                    Text("जोड़ें", fontSize = 12.sp, color = BrightGold, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Live Testing Sandbox
            Surface(
                color = Color(0xFFF3E5F5),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF9C27B0).copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Science, contentDescription = null, tint = Color(0xFF7B1FA2), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "🧪 लाइव टॉक्सिक फिल्टर टेस्ट सैंडबॉक्स (Live Simulator)",
                            color = Color(0xFF4A148C),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = testTextInput,
                        onValueChange = { testTextInput = it },
                        modifier = Modifier.fillMaxWidth().testTag("admin_sandbox_text_field"),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "फ़िल्टर किया हुआ आउटपुट:",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF7B1FA2)
                    )
                    Text(
                        text = simulatedFilteredText,
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

// ============================================================================
// SYSTEM 6: SAMAJ DEMOGRAPHIC GROWTH ANALYTICS COMPOSABLE
// ============================================================================
@Composable
private fun _AdminDemographicGrowthAnalyticsCard(
    uiState: SamajUiState
) {
    val numberFormatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    val totalRegistered = uiState.stateDemographics.sumOf { it.totalMembers }
    val totalYouth = uiState.stateDemographics.sumOf { it.youthCount }
    val totalOfficers = uiState.stateDemographics.sumOf { it.govtOfficersCount }
    val totalBusinesses = uiState.stateDemographics.sumOf { it.businessOwnersCount }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.2.dp, HeritageGold),
        modifier = Modifier.fillMaxWidth().testTag("admin_demographics_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = DeepMaroon,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "6. समाज जनसांख्यिकी ग्रोथ एनालिटिक्स",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "All-India Samaj Census & Youth/Occupation Breakdown",
                            color = TextMutedBrown,
                            fontSize = 10.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFE8F5E9),
                    border = BorderStroke(1.dp, EmeraldVerified)
                ) {
                    Text(
                        text = "कुल: ${numberFormatter.format(totalRegistered)}+",
                        color = EmeraldVerified,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4 Demographic KPI Tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                _DemographicStatTile(
                    title = "युवा शक्ति (18-35)",
                    count = numberFormatter.format(totalYouth),
                    percentage = "58.5%",
                    color = SaffronPrimary,
                    modifier = Modifier.weight(1f)
                )
                _DemographicStatTile(
                    title = "प्रशासन व अफसर",
                    count = numberFormatter.format(totalOfficers),
                    percentage = "4.5%",
                    color = RoyalMaroon,
                    modifier = Modifier.weight(1f)
                )
                _DemographicStatTile(
                    title = "व्यापार व उद्यमी",
                    count = numberFormatter.format(totalBusinesses),
                    percentage = "21.6%",
                    color = Color(0xFF1976D2),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("राज्य-वार पंजीकृत जनसंख्या वितरण (State-wise Distribution):", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.stateDemographics.forEach { stateMetric ->
                    _StateDemographicBarRow(metric = stateMetric, totalCount = totalRegistered)
                }
            }
        }
    }
}

@Composable
private fun _DemographicStatTile(
    title: String,
    count: String,
    percentage: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = WarmSandSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextMutedBrown, maxLines = 1)
            Spacer(modifier = Modifier.height(2.dp))
            Text(count, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Text(percentage, fontSize = 9.sp, color = TextDarkBrown)
        }
    }
}

@Composable
private fun _StateDemographicBarRow(
    metric: StateDemographicMetric,
    totalCount: Int
) {
    val progress = (metric.totalMembers.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
    val numberFormatter = NumberFormat.getNumberInstance(Locale("en", "IN"))

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = metric.stateNameHindi,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextDarkBrown
            )
            Text(
                text = "${numberFormatter.format(metric.totalMembers)} सदस्य (${metric.percentageOfTotal}%)",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = RoyalMaroon
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            color = DeepSaffron,
            trackColor = WarmSandSurface,
            modifier = Modifier.fillMaxWidth().height(6.dp)
        )
    }
}

// ============================================================================
// MAINTENANCE SCREEN PREVIEW MODAL COMPOSABLE
// ============================================================================
@Composable
fun MaintenanceScreenPreviewCard(
    notice: String,
    resumeTime: String,
    onDismiss: () -> Unit
) {
    Surface(
        color = DeepMaroon,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, BrightGold),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "॥ लाइव प्रिव्यू (User View) ॥",
                    color = BrightGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = BrightGold)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = BrightGold, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "समाज ऐप मेंटेनेंस कार्य प्रगति पर है",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notice,
                color = SoftGoldCream,
                fontSize = 11.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = RoyalMaroon,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "अपेक्षित पुनः प्रारंभ: $resumeTime",
                    color = BrightGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

// ============================================================================
// SYSTEM 7: APP-OPEN ANNOUNCEMENT POPUP BANNER CONTROLLER COMPOSABLE
// ============================================================================
@Composable
private fun _AdminAppOpenPopupBannerManagerCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val config = uiState.popupBannerConfig

    var isEnabled by remember(config.isEnabled) { mutableStateOf(config.isEnabled) }
    var mediaUrlInput by remember(config.effectiveMediaUrl) { mutableStateOf(config.effectiveMediaUrl) }
    var mediaTypeInput by remember(config.bannerMediaType) {
        mutableStateOf(if (config.isVideoBanner) "video" else "image")
    }
    var titleInput by remember(config.titleHindi) { mutableStateOf(config.titleHindi) }
    var descInput by remember(config.descriptionHindi) { mutableStateOf(config.descriptionHindi) }
    var actionLabelInput by remember(config.actionButtonTextHindi) { mutableStateOf(config.actionButtonTextHindi) }
    var destinationUrlInput by remember(config.effectiveDestinationUrl) { mutableStateOf(config.effectiveDestinationUrl) }

    val isUploading = uiState.isUploadingPopupBanner
    val uploadProgress = uiState.popupBannerUploadProgress
    val uploadError = uiState.popupBannerUploadError

    val socialDestinationPresets = listOf(
        "📸 Instagram Follow" to "https://www.instagram.com/oadrajputsamaj/",
        "📘 Facebook Page" to "https://www.facebook.com/oadrajputsamaj/",
        "▶️ YouTube Channel" to "https://www.youtube.com/@oadrajputsamaj",
        "📲 Google Play Store" to "https://play.google.com/store/apps/details?id=com.aistudio.oadrajputsamaj.kxmzpq"
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.2.dp, HeritageGold),
        modifier = Modifier.fillMaxWidth().testTag("admin_popup_banner_manager_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = DeepMaroon,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "c) लिंक वाला ऐप-ओपन पॉपअप बैनर (HD Image / Video)",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "HD Image & Video Auto-Fit Popup Announcement Manager",
                            color = TextMutedBrown,
                            fontSize = 10.sp
                        )
                    }
                }

                Switch(
                    checked = isEnabled,
                    onCheckedChange = { next ->
                        isEnabled = next
                        samajViewModel.togglePopupBannerEnabled(next)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = EmeraldVerified,
                        uncheckedThumbColor = SaffronPrimary,
                        uncheckedTrackColor = WarmSandSurface
                    ),
                    modifier = Modifier.testTag("admin_popup_banner_toggle")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "HD फोटो (max 1440px, 90% क्वालिटी) या वीडियो चुनें। बैनर अपने वास्तविक अनुपात (natural aspect ratio) में बिना कटे स्पष्ट दिखाई देगा।",
                color = TextMutedBrown,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Dual Gallery Pickers: HD Image & Video
            val popupImageLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                if (uri != null) {
                    samajViewModel.clearPopupBannerUploadError()
                    mediaUrlInput = uri.toString()
                    mediaTypeInput = "image"
                }
            }

            val popupVideoLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                if (uri != null) {
                    samajViewModel.clearPopupBannerUploadError()
                    mediaUrlInput = uri.toString()
                    mediaTypeInput = "video"
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        popupImageLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isUploading,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(imageVector = Icons.Default.Image, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "HD फोटो चुनें",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = {
                        popupVideoLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    },
                    enabled = !isUploading,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepSaffron),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(imageVector = Icons.Default.VideoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "वीडियो चुनें",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val showMediaPreview = (mediaTypeInput == "video" && mediaUrlInput.isNotBlank()) ||
                com.example.ui.components.isRenderableMediaUrl(mediaUrlInput)

            if (showMediaPreview) {
                Spacer(modifier = Modifier.height(8.dp))
                PopupBannerAutoFitMediaBox(
                    mediaUrl = mediaUrlInput,
                    mediaType = mediaTypeInput,
                    contentDescription = "पॉपअप बैनर पूर्वावलोकन",
                    maxHeightDp = 420,
                    autoPlayVideo = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.2.dp, HeritageGold, RoundedCornerShape(12.dp))
                )
            }

            // Visible Upload Progress Bar
            if (isUploading) {
                Spacer(modifier = Modifier.height(10.dp))
                val pct = (uploadProgress * 100f).toInt().coerceIn(0, 100)
                Surface(
                    color = SoftGoldCream,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (mediaTypeInput == "video") {
                                    "⏳ वीडियो Firebase Storage में अपलोड हो रहा है..."
                                } else {
                                    "⏳ HD फोटो (1440px, 90%) अपलोड हो रही है..."
                                },
                                color = RoyalMaroon,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$pct%",
                                color = DeepSaffron,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                        LinearProgressIndicator(
                            progress = { uploadProgress.coerceIn(0.03f, 1f) },
                            color = SaffronPrimary,
                            trackColor = WarmSandSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }

            if (!uploadError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color(0xFFFFEBEE),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, AlertCrimson),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "⚠️ $uploadError",
                            color = AlertCrimson,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { samajViewModel.clearPopupBannerUploadError() }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "त्रुटि बंद करें",
                                tint = AlertCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Media URL Field (Never dump Base64 / data:image or local content:// URI as raw text)
            val isUploadedBinaryOrLocalMedia = com.example.ui.components.MediaTextSanitizer.isDataUri(mediaUrlInput) ||
                com.example.ui.components.MediaTextSanitizer.containsRawBase64OrDataUri(mediaUrlInput) ||
                mediaUrlInput.startsWith("content://", ignoreCase = true) ||
                mediaUrlInput.startsWith("file://", ignoreCase = true)

            if (isUploadedBinaryOrLocalMedia) {
                Surface(
                    color = com.example.ui.theme.PrivacyGreenTint,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, com.example.ui.theme.PrivacyGreen.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = com.example.ui.theme.PrivacyGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (mediaTypeInput == "video") {
                                    "गैलरी से वीडियो संलग्न है (ऊपर प्रीव्यू देखें)"
                                } else {
                                    "गैलरी से HD इमेज संलग्न है (ऊपर प्रीव्यू देखें)"
                                },
                                color = com.example.ui.theme.PrivacyGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        androidx.compose.material3.TextButton(
                            onClick = {
                                mediaUrlInput = ""
                                mediaTypeInput = "image"
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("हटाएं", color = Color(0xFFC62828), fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = mediaUrlInput,
                    onValueChange = { incoming ->
                        if (!com.example.ui.components.MediaTextSanitizer.containsRawBase64OrDataUri(incoming)) {
                            mediaUrlInput = incoming
                            val lower = incoming.trim().lowercase()
                            mediaTypeInput = if (
                                lower.contains(".mp4") || lower.contains(".webm") ||
                                lower.contains(".mov") || lower.contains(".m4v") || lower.contains(".3gp")
                            ) "video" else "image"
                        }
                    },
                    label = { Text("पॉपअप बैनर छवि/वीडियो URL (Optional https:// URL)", fontSize = 11.sp) },
                    placeholder = { Text("https://example.com/banner.jpg या .mp4") },
                    leadingIcon = {
                        Icon(
                            imageVector = if (mediaTypeInput == "video") Icons.Default.VideoLibrary else Icons.Default.Image,
                            contentDescription = null,
                            tint = DeepSaffron,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.fillMaxWidth().testTag("admin_popup_image_url_field"),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Announcement Title Field
            OutlinedTextField(
                value = titleInput,
                onValueChange = { titleInput = it },
                label = { Text("घोषणा मुख्य शीर्षक (Title in Hindi)", fontSize = 11.sp) },
                modifier = Modifier.fillMaxWidth().testTag("admin_popup_title_field"),
                shape = RoundedCornerShape(10.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Announcement Description Field
            OutlinedTextField(
                value = descInput,
                onValueChange = { descInput = it },
                label = { Text("घोषणा विवरण (Subtitle & Description in Hindi)", fontSize = 11.sp) },
                modifier = Modifier.fillMaxWidth().testTag("admin_popup_desc_field"),
                shape = RoundedCornerShape(10.dp),
                minLines = 2,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Social Destination Presets
            Text(
                text = "🔗 त्वरित सोशल डेस्टिनेशन लिंक चुनें (Quick Destination URL):",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = RoyalMaroon
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                socialDestinationPresets.forEach { (presetLabel, presetLink) ->
                    val isSelected = destinationUrlInput == presetLink
                    FilterChip(
                        selected = isSelected,
                        onClick = { destinationUrlInput = presetLink },
                        label = { Text(presetLabel, fontSize = 10.5.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Action Button Text and Destination URL Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = actionLabelInput,
                    onValueChange = { actionLabelInput = it },
                    label = { Text("बटन टेक्स्ट", fontSize = 11.sp) },
                    placeholder = { Text("अधिक जानकारी देखें") },
                    modifier = Modifier.weight(1f).testTag("admin_popup_action_label_field"),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = destinationUrlInput,
                    onValueChange = { destinationUrlInput = it },
                    label = { Text("Destination URL (लिंक)", fontSize = 11.sp) },
                    placeholder = { Text("https://instagram.com/...") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Link, contentDescription = null, tint = DeepSaffron, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier.weight(1.4f).testTag("admin_popup_destination_url_field"),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // LIVE PREVIEW BOX IN ADMIN PANEL (AUTO-FIT, NO CROP)
            Text(
                text = "👁️ लाइव यूजर प्रिव्यू (बिना क्रॉप, वास्तविक अनुपात):",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = RoyalMaroon
            )
            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                color = Color(0xFFF9F6F0),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, BrightGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // Auto-fit Preview Banner Media
                    Box(modifier = Modifier.fillMaxWidth()) {
                        PopupBannerAutoFitMediaBox(
                            mediaUrl = mediaUrlInput,
                            mediaType = mediaTypeInput,
                            contentDescription = "Banner Media Preview",
                            maxHeightDp = 420,
                            autoPlayVideo = false,
                            fallbackDrawableRes = R.drawable.img_maa_jasma_shrine,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        )

                        // Top right circular close icon simulation
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, Color.White),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = titleInput.ifBlank { "॥ समाज विशेष घोषणा ॥" },
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = descInput.ifBlank { "घोषणा विवरण यहाँ प्रदर्शित होगा..." },
                            color = TextDarkBrown,
                            fontSize = 11.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {},
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Text("ठीक है / बंद करें", fontSize = 10.sp, color = TextDarkBrown)
                            }

                            Button(
                                onClick = {},
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1.3f).heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = actionLabelInput.ifBlank { "अधिक जानकारी देखें" },
                                    fontSize = 10.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Save & Reset Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        samajViewModel.updatePopupBannerConfig(
                            enabled = isEnabled,
                            imageUrl = if (mediaTypeInput == "video") "" else mediaUrlInput,
                            titleHindi = titleInput,
                            descriptionHindi = descInput,
                            actionLabelHindi = actionLabelInput,
                            actionUrl = destinationUrlInput,
                            destinationUrl = destinationUrlInput,
                            mediaType = mediaTypeInput,
                            bannerMediaUrl = mediaUrlInput
                        )
                    },
                    enabled = !isUploading,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1.4f).heightIn(min = 48.dp).testTag("admin_save_popup_banner_btn")
                ) {
                    Text(
                        text = if (isUploading) "⏳ अपलोड जारी..." else "💾 सहेजें व लाइव करें",
                        fontSize = 12.sp,
                        color = BrightGold,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = {
                        samajViewModel.resetPopupBannerSession()
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, DeepSaffron),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("admin_reset_popup_session_btn")
                ) {
                    Text("🔄 सेशन रीसेट", fontSize = 11.sp, color = DeepSaffron, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ============================================================================
// SECTION A: त्रि-स्तरीय पदानुक्रम (STATE & DISTRICT ADMIN DELEGATION)
// ============================================================================
@Composable
private fun _AdminMultiLevelDelegationCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val stateDistrictsMap = remember {
        mapOf(
            "राजस्थान (Rajasthan)" to listOf("जयपुर (Jaipur)", "जोधपुर (Jodhpur)", "उदयपुर (Udaipur)", "चित्तौड़गढ़ (Chittorgarh)", "कोटा (Kota)", "अजमेर (Ajmer)", "बीकानेर (Bikaner)"),
            "गुजरात (Gujarat)" to listOf("अहमदाबाद (Ahmedabad)", "पाटण (Patan)", "सूरत (Surat)", "वडोदरा (Vadodara)", "राजकोट (Rajkot)", "मेहसाणा (Mehsana)"),
            "मध्य प्रदेश (Madhya Pradesh)" to listOf("इंदौर (Indore)", "भोपाल (Bhopal)", "उज्जैन (Ujjain)", "मंदसौर (Mandsaur)", "नीमच (Neemuch)", "रतलाम (Ratlam)"),
            "महाराष्ट्र (Maharashtra)" to listOf("मुंबई (Mumbai)", "पुणे (Pune)", "नासिक (Nashik)", "नागपुर (Nagpur)", "ठाणे (Thane)"),
            "दिल्ली NCR (Delhi)" to listOf("नई दिल्ली (New Delhi)", "गुरुग्राम (Gurugram)", "नोएडा (Noida)", "फरीदाबाद (Faridabad)"),
            "हरियाणा (Haryana)" to listOf("हिसार (Hisar)", "करनाल (Karnal)", "रोहतक (Rohtak)", "पानीपत (Panipat)")
        )
    }

    var selectedState by remember { mutableStateOf("राजस्थान (Rajasthan)") }
    val availableDistricts = stateDistrictsMap[selectedState] ?: listOf("जयपुर (Jaipur)")
    var selectedDistrict by remember(selectedState) { mutableStateOf(availableDistricts.first()) }
    var stateDropdownExpanded by remember { mutableStateOf(false) }
    var districtDropdownExpanded by remember { mutableStateOf(false) }

    var selectedRoleLevel by remember { mutableStateOf(AdminRole.DISTRICT_ADMIN) }
    var inchargeName by remember { mutableStateOf("") }
    var inchargePhone by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.5.dp, HeritageGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_multilevel_delegation_card")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = DeepMaroon,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "a) त्रि-स्तरीय पदानुक्रम (State & District Admin Delegation)",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "राज्य व जिला चुनकर मोबाइल नंबर को प्रदेश/जिला प्रभारी (Admin) नियुक्त करें",
                            color = TextMutedBrown,
                            fontSize = 10.5.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = WarmSandSurface,
                    border = BorderStroke(1.dp, HeritageGold)
                ) {
                    Text(
                        text = "${uiState.subAdminCoordinators.size} प्रभारी",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Role Level Filter Chips (STATE_ADMIN vs DISTRICT_ADMIN)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedRoleLevel == AdminRole.DISTRICT_ADMIN,
                    onClick = { selectedRoleLevel = AdminRole.DISTRICT_ADMIN },
                    label = { Text("📍 जिला प्रभारी (DISTRICT_ADMIN)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalMaroon,
                        selectedLabelColor = BrightGold
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedRoleLevel == AdminRole.STATE_ADMIN,
                    onClick = { selectedRoleLevel = AdminRole.STATE_ADMIN },
                    label = { Text("🏛️ प्रदेश प्रभारी (STATE_ADMIN)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepSaffron,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            // State & District Interactive Dropdown Selectors
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // State Dropdown Box
                Box(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = WarmSandSurface,
                        border = BorderStroke(1.2.dp, RoyalMaroon),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { stateDropdownExpanded = true }
                            .testTag("admin_delegation_state_dropdown")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("राज्य चुनें (State)", fontSize = 9.5.sp, color = TextMutedBrown, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = selectedState,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RoyalMaroon,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = RoyalMaroon)
                        }
                    }

                    DropdownMenu(
                        expanded = stateDropdownExpanded,
                        onDismissRequest = { stateDropdownExpanded = false }
                    ) {
                        stateDistrictsMap.keys.forEach { stateOption ->
                            DropdownMenuItem(
                                text = { Text(stateOption, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                                onClick = {
                                    selectedState = stateOption
                                    selectedDistrict = stateDistrictsMap[stateOption]?.firstOrNull() ?: "जयपुर (Jaipur)"
                                    stateDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // District Dropdown Box
                Box(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = WarmSandSurface,
                        border = BorderStroke(1.2.dp, SaffronPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { districtDropdownExpanded = true }
                            .testTag("admin_delegation_district_dropdown")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("जिला चुनें (District)", fontSize = 9.5.sp, color = TextMutedBrown, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = if (selectedRoleLevel == AdminRole.STATE_ADMIN) "समस्त जिले ($selectedState)" else selectedDistrict,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepMaroon,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = DeepSaffron)
                        }
                    }

                    DropdownMenu(
                        expanded = districtDropdownExpanded,
                        onDismissRequest = { districtDropdownExpanded = false }
                    ) {
                        availableDistricts.forEach { distOption ->
                            DropdownMenuItem(
                                text = { Text(distOption, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                                onClick = {
                                    selectedDistrict = distOption
                                    districtDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Leader Name & Phone Number Input Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inchargeName,
                    onValueChange = { inchargeName = it },
                    label = { Text("प्रभारी का नाम (Leader Name)", fontSize = 11.sp) },
                    placeholder = { Text("ठाकुर राजेन्द्र सिंह ओड") },
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("admin_delegation_name_input"),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = inchargePhone,
                    onValueChange = { inchargePhone = it.filter { c -> c.isDigit() }.take(10) },
                    label = { Text("मोबाइल नंबर (10 अंक)", fontSize = 11.sp) },
                    placeholder = { Text("10 अंकों का मोबाइल नंबर") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_delegation_phone_input"),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
            }

            val delegationContext = LocalContext.current
            Button(
                onClick = {
                    val cleanName = inchargeName.trim()
                    val cleanPhone = inchargePhone.trim()
                    if (cleanName.isBlank() || cleanPhone.length < 10) {
                        Toast.makeText(delegationContext, "कृपया प्रभारी का नाम व 10 अंकों का वास्तविक मोबाइल नंबर दर्ज करें।", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    val assignedDistrict = if (selectedRoleLevel == AdminRole.STATE_ADMIN) {
                        "समस्त जिले ($selectedState)"
                    } else {
                        selectedDistrict
                    }
                    val assignedTitle = if (selectedRoleLevel == AdminRole.STATE_ADMIN) {
                        "प्रदेश अध्यक्ष एवं स्टेट एडमिन ($selectedState)"
                    } else {
                        "जिला प्रभारी एवं समाज समन्वयक ($selectedDistrict)"
                    }
                    samajViewModel.adminAssignSubAdminCoordinator(
                        leaderNameHindi = cleanName,
                        mobileNumber = cleanPhone,
                        stateHindi = selectedState,
                        districtHindi = assignedDistrict,
                        roleTitleHindi = assignedTitle,
                        canVerifyMemberKyc = true,
                        canModerateUgcPosts = true,
                        canApproveBloodSos = true,
                        canSendDistrictAlerts = true,
                        adminRole = selectedRoleLevel
                    )
                    inchargeName = ""
                    inchargePhone = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("admin_delegation_assign_button")
            ) {
                Icon(imageVector = Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "✅ जिला / प्रदेश प्रभारी नियुक्त करें (Assign Incharge)",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp
                )
            }

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.4f))

            Text(
                text = "सक्रिय नियुक्त प्रदेश व जिला प्रभारी (${uiState.subAdminCoordinators.size}):",
                color = RoyalMaroon,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                uiState.subAdminCoordinators.take(4).forEach { coord ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = WarmSandSurface,
                        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${coord.leaderNameHindi} • 📞 ${coord.mobileNumber}",
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "${coord.adminRole.name} • ${coord.districtHindi}, ${coord.stateHindi}",
                                    color = TextDarkBrown,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            OutlinedButton(
                                onClick = { samajViewModel.adminRevokeSubAdminCoordinator(coord.id) },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, AlertCrimson),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text("हटाएं", color = AlertCrimson, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// SECTION B: दान व बैंक खाता प्रबंधन (DONATION ACCOUNTS & QR TOGGLE)
// ============================================================================
@Composable
private fun _AdminInlineDonationBankAccountCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val cfg = uiState.trustBankConfig
    var bankName by remember(cfg.bankName) { mutableStateOf(cfg.bankName) }
    var accountNumber by remember(cfg.accountNumber) { mutableStateOf(cfg.accountNumber) }
    var ifscCode by remember(cfg.ifscCode) { mutableStateOf(cfg.ifscCode) }
    var officialUpi by remember(cfg.officialUpiId) { mutableStateOf(cfg.officialUpiId) }
    var qrEnabled by remember { mutableStateOf(true) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.5.dp, HeritageGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_inline_donation_bank_card")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = DeepMaroon,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AccountBalance,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "b) दान व बैंक खाता प्रबंधन (Donation Accounts)",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "ट्रस्ट बैंक का नाम, खाता संख्या, IFSC, UPI ID (VPA) व QR टॉगल",
                            color = TextMutedBrown,
                            fontSize = 10.5.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = null,
                        tint = if (qrEnabled) EmeraldVerified else TextMutedBrown,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Switch(
                        checked = qrEnabled,
                        onCheckedChange = { qrEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = EmeraldVerified
                        ),
                        modifier = Modifier.testTag("admin_inline_qr_toggle")
                    )
                }
            }

            OutlinedTextField(
                value = bankName,
                onValueChange = { bankName = it },
                label = { Text("ट्रस्ट बैंक एवं शाखा का नाम (Trust Bank Name)", fontSize = 11.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_inline_bank_name_field"),
                shape = RoundedCornerShape(10.dp),
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = accountNumber,
                    onValueChange = { accountNumber = it },
                    label = { Text("खाता संख्या (Account No.)", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("admin_inline_account_no_field"),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = ifscCode,
                    onValueChange = { ifscCode = it.uppercase() },
                    label = { Text("IFSC कोड", fontSize = 11.sp) },
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("admin_inline_ifsc_field"),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
            }

            OutlinedTextField(
                value = officialUpi,
                onValueChange = { officialUpi = it },
                label = { Text("आधिकारिक UPI ID (VPA)", fontSize = 11.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_inline_upi_field"),
                shape = RoundedCornerShape(10.dp),
                singleLine = true
            )

            Button(
                onClick = {
                    samajViewModel.adminUpdateTrustBankAccount(
                        trustNameHindi = cfg.trustNameHindi,
                        bankName = bankName,
                        accountHolderName = cfg.accountHolderName,
                        accountNumber = accountNumber,
                        ifscCode = ifscCode,
                        officialUpiId = officialUpi,
                        qrCodeTitleLabel = if (qrEnabled) cfg.qrCodeTitleLabel else "QR स्कैनर अस्थायी रूप से बंद",
                        qrCodeThemeStyle = if (qrEnabled) cfg.qrCodeThemeStyle else 0,
                        customQrImageUri = cfg.customQrImageUri
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("admin_inline_save_bank_button")
            ) {
                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "💾 ट्रस्ट बैंक खाता, UPI व QR सेटिंग सहेजें",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp
                )
            }
        }
    }
}

// ============================================================================
// SECTION D (3): ABUSE / REPORTED CONTENT MODERATION QUEUE
// ============================================================================
@Composable
private fun _AdminInlineUgcAbuseModerationCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.5.dp, AlertCrimson.copy(alpha = 0.8f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_inline_ugc_moderation_card")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = AlertCrimson,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.ReportProblem,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "रिपोर्टेड कंटेंट व UGC मॉडरेशन क्यू (Abuse Queue)",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "रद्द करें (Dismiss) • पोस्ट हटाएं (Delete) • यूजर ब्लॉक करें (Ban)",
                            color = TextMutedBrown,
                            fontSize = 10.5.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (uiState.ugcModerationQueue.isEmpty()) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                    border = BorderStroke(1.dp, if (uiState.ugcModerationQueue.isEmpty()) EmeraldVerified else AlertCrimson)
                ) {
                    Text(
                        text = "${uiState.ugcModerationQueue.size} रिपोर्ट",
                        color = if (uiState.ugcModerationQueue.isEmpty()) EmeraldVerified else AlertCrimson,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (uiState.ugcModerationQueue.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFE8F5E9),
                    border = BorderStroke(1.dp, EmeraldVerified),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "✅ सभी रिपोर्टेड पोस्ट्स व कमेंट्स की समीक्षा पूर्ण हो चुकी है।",
                        color = EmeraldVerified,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.ugcModerationQueue.forEach { report ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFFF8F8),
                            border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "🚨 ${report.targetType} • ${report.reasonHindi}",
                                        color = AlertCrimson,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = report.reportedTimeHindi,
                                        color = TextMutedBrown,
                                        fontSize = 10.sp
                                    )
                                }
                                Text(
                                    text = "${report.authorName} (${report.authorLocation})",
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = report.contentPreviewHindi,
                                    color = TextDarkBrown,
                                    fontSize = 11.5.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { samajViewModel.adminDismissUgcReport(report.reportId) },
                                        modifier = Modifier.weight(1f).height(34.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, EmeraldVerified),
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text("रद्द करें", color = EmeraldVerified, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { samajViewModel.adminDeleteReportedContent(report.reportId) },
                                        modifier = Modifier.weight(1f).height(34.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepSaffron),
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text("पोस्ट हटाएं", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { samajViewModel.adminBanReportedUser(report.reportId) },
                                        modifier = Modifier.weight(1f).height(34.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text("ब्लॉक करें", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

