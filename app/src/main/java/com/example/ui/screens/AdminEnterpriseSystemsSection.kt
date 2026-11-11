package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AdminDataExportReport
import com.example.model.AdminExportDatasetType
import com.example.model.AdminExportFormat
import com.example.model.BroadcastTargetScope
import com.example.model.AdminRole
import com.example.model.SubAdminCoordinatorRecord
import com.example.model.UgcModerationQueueItem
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

@Composable
fun AdminEnterpriseControlSystemsTab(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val activeFilter = uiState.selectedEnterpriseSectionFilter
    val sectionChips = listOf(
        0 to "📋 सभी 6 कंट्रोल (All 6)",
        1 to "1. 👑 सब-एडमिन व जिला प्रभारी",
        2 to "2. 🚨 UGC रिपोर्ट मॉडरेशन क्यू (${uiState.ugcModerationQueue.size})",
        3 to "3. 📢 मास ब्रॉडकास्ट व पुश अलर्ट",
        4 to "4. 📊 Excel/PDF डेटा एक्सपोर्टर",
        5 to "5. 🛡️ राजपूती शील्ड KYC बैज",
        6 to "6. 🏛️ होम डायनामिक बैनर कंट्रोल"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_enterprise_systems_list"),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Filter Selector Strip for the 6 Enterprise Control Systems
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(1.2.dp, HeritageGold)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🏛️ मास्टर रूट 9009342038 • 6 एंटरप्राइज कंट्रोल सिस्टम्स",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFE8F5E9),
                            border = BorderStroke(1.dp, EmeraldVerified)
                        ) {
                            Text(
                                text = "ROOT ACTIVE",
                                color = EmeraldVerified,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        sectionChips.forEach { (id, label) ->
                            val selected = activeFilter == id
                            FilterChip(
                                selected = selected,
                                onClick = { samajViewModel.selectEnterpriseSectionFilter(id) },
                                label = {
                                    Text(
                                        text = label,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        fontSize = 11.5.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalMaroon,
                                    selectedLabelColor = BrightGold
                                ),
                                modifier = Modifier.testTag("enterprise_filter_chip_$id")
                            )
                        }
                    }
                }
            }
        }

        // 1. Sub-Admin & District Coordinator Manager
        if (activeFilter == 0 || activeFilter == 1) {
            item {
                _EnterpriseSystem1SubAdminManagerCard(
                    uiState = uiState,
                    samajViewModel = samajViewModel
                )
            }
        }

        // 2. Reported Content & Abuse Queue (UGC Moderation Desk)
        if (activeFilter == 0 || activeFilter == 2) {
            item {
                _EnterpriseSystem2UgcModerationQueueCard(
                    uiState = uiState,
                    samajViewModel = samajViewModel
                )
            }
        }

        // 3. Mass Community Broadcast & Push Notification Sender
        if (activeFilter == 0 || activeFilter == 3) {
            item {
                _EnterpriseSystem3MassBroadcastCard(
                    uiState = uiState,
                    samajViewModel = samajViewModel
                )
            }
        }

        // 4. Excel/PDF Data Exporter
        if (activeFilter == 0 || activeFilter == 4) {
            item {
                _EnterpriseSystem4DataExporterCard(
                    uiState = uiState,
                    samajViewModel = samajViewModel
                )
            }
        }

        // 5. Verification Badge Controller (Rajputi Shield KYC)
        if (activeFilter == 0 || activeFilter == 5) {
            item {
                _EnterpriseSystem5VerificationBadgeControllerCard(
                    uiState = uiState,
                    samajViewModel = samajViewModel
                )
            }
        }

        // 6. Home Dynamic Banner & Notice Controller
        if (activeFilter == 0 || activeFilter == 6) {
            item {
                _EnterpriseSystem6HomeDynamicBannerControllerCard(
                    uiState = uiState,
                    samajViewModel = samajViewModel
                )
            }
        }
    }
}

// ============================================================================
// SYSTEM 1: SUB-ADMIN & DISTRICT COORDINATOR MANAGER
// ============================================================================
@Composable
private fun _EnterpriseSystem1SubAdminManagerCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    var showAssignForm by remember { mutableStateOf(true) }
    var leaderName by remember { mutableStateOf("") }
    var leaderMobile by remember { mutableStateOf("") }
    var selectedRoleLevel by remember { mutableStateOf(AdminRole.DISTRICT_ADMIN) }
    var selectedState by remember { mutableStateOf("राजस्थान (Rajasthan)") }
    var selectedDistrict by remember { mutableStateOf("उदयपुर (Udaipur)") }
    var roleTitle by remember { mutableStateOf("जिला एडमिन एवं समाज समन्वयक (District Admin)") }
    var permKyc by remember { mutableStateOf(true) }
    var permUgc by remember { mutableStateOf(true) }
    var permBlood by remember { mutableStateOf(true) }
    var permAlert by remember { mutableStateOf(true) }

    val statePresets = listOf("राजस्थान (Rajasthan)", "गुजरात (Gujarat)", "मध्य प्रदेश (Madhya Pradesh)", "महाराष्ट्र (Maharashtra)", "दिल्ली NCR (Delhi)", "हरियाणा (Haryana)")

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.5.dp, HeritageGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("enterprise_system_1_subadmin_card")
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
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = RoyalMaroon,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "1. उप-एडमिन व जिला समन्वयक प्रबंधन (Sub-Admin Manager)",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = "राज्य व जिलेवार सत्यापित समाज पदाधिकारियों को जिला एडमिन अधिकार सौंपें या हटाएं",
                            color = TextMutedBrown,
                            fontSize = 11.sp
                        )
                    }
                }
                Button(
                    onClick = { showAssignForm = !showAssignForm },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("toggle_assign_subadmin_form_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (showAssignForm) "बंद करें" else "+ नया जिला एडमिन",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (showAssignForm) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WarmSandSurface,
                    border = BorderStroke(1.dp, SaffronPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "👑 मास्टर रूट (9009342038) द्वारा नया STATE_ADMIN / DISTRICT_ADMIN नियुक्त करें",
                            color = DeepMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedRoleLevel == AdminRole.STATE_ADMIN,
                                onClick = {
                                    selectedRoleLevel = AdminRole.STATE_ADMIN
                                    selectedDistrict = "समस्त जिले ($selectedState)"
                                    roleTitle = "प्रदेश अध्यक्ष एवं स्टेट एडमिन (State Admin)"
                                },
                                label = { Text("🏛️ STATE_ADMIN (राज्य एडमिन)", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            )
                            FilterChip(
                                selected = selectedRoleLevel == AdminRole.DISTRICT_ADMIN,
                                onClick = {
                                    selectedRoleLevel = AdminRole.DISTRICT_ADMIN
                                    if (selectedDistrict.startsWith("समस्त")) selectedDistrict = "उदयपुर (Udaipur)"
                                    roleTitle = "जिला एडमिन एवं समाज समन्वयक (District Admin)"
                                },
                                label = { Text("📍 DISTRICT_ADMIN (जिला एडमिन)", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            statePresets.forEach { st ->
                                FilterChip(
                                    selected = selectedState == st,
                                    onClick = {
                                        selectedState = st
                                        if (selectedRoleLevel == AdminRole.STATE_ADMIN) {
                                            selectedDistrict = "समस्त जिले ($st)"
                                        }
                                    },
                                    label = { Text(st, fontSize = 11.sp) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = selectedState,
                                onValueChange = { selectedState = it },
                                label = { Text("राज्य (State)") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = selectedDistrict,
                                onValueChange = { selectedDistrict = it },
                                label = { Text("जिला (District)") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = leaderName,
                                onValueChange = { leaderName = it },
                                label = { Text("पदाधिकारी का नाम (Leader Name)") },
                                modifier = Modifier.weight(1.2f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = leaderMobile,
                                onValueChange = { leaderMobile = it },
                                label = { Text("मोबाइल नंबर") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                        OutlinedTextField(
                            value = roleTitle,
                            onValueChange = { roleTitle = it },
                            label = { Text("पदनाम / जिम्मेदारी (Role Designation)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Text(
                            text = "दानेदार अधिकार चुनें (Granular Admin Permissions):",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            _PermissionCheckChip("🛡️ KYC सत्यापन", permKyc) { permKyc = it }
                            _PermissionCheckChip("🚨 पोस्ट मॉडरेशन", permUgc) { permUgc = it }
                            _PermissionCheckChip("🩸 रक्तदान SOS", permBlood) { permBlood = it }
                            _PermissionCheckChip("📢 जिला अलर्ट", permAlert) { permAlert = it }
                        }

                        Button(
                            onClick = {
                                samajViewModel.adminAssignSubAdminCoordinator(
                                    leaderNameHindi = leaderName,
                                    mobileNumber = leaderMobile,
                                    stateHindi = selectedState,
                                    districtHindi = selectedDistrict,
                                    roleTitleHindi = roleTitle,
                                    canVerifyMemberKyc = permKyc,
                                    canModerateUgcPosts = permUgc,
                                    canApproveBloodSos = permBlood,
                                    canSendDistrictAlerts = permAlert,
                                    adminRole = selectedRoleLevel
                                )
                                leaderName = ""
                                leaderMobile = ""
                                showAssignForm = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("confirm_assign_subadmin_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "✅ जिला एडमिन नियुक्त करें (Assign Role)",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.4f))

            // Active Sub-Admins List
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.subAdminCoordinators.forEach { coord ->
                    _SubAdminCoordinatorItemRow(
                        coord = coord,
                        onTogglePermission = { key ->
                            samajViewModel.adminToggleSubAdminPermission(coord.id, key)
                        },
                        onRevoke = {
                            samajViewModel.adminRevokeSubAdminCoordinator(coord.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun _PermissionCheckChip(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (checked) Color(0xFFE8F5E9) else Color.White,
        border = BorderStroke(1.dp, if (checked) EmeraldVerified else HeritageGold),
        modifier = Modifier.clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(checkedColor = EmeraldVerified),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = TextDarkBrown,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun _SubAdminCoordinatorItemRow(
    coord: SubAdminCoordinatorRecord,
    onTogglePermission: (String) -> Unit,
    onRevoke: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = WarmSandSurface.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, HeritageGold),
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
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = coord.leaderNameHindi,
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (coord.adminRole == AdminRole.STATE_ADMIN) DeepSaffron else RoyalMaroon
                        ) {
                            Text(
                                text = "${coord.adminRole.name} • ${coord.districtHindi}, ${coord.stateHindi}",
                                color = Color.White,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${coord.roleTitleHindi} • 📞 ${coord.mobileNumber}",
                        color = TextDarkBrown,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = onRevoke,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, AlertCrimson),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("revoke_subadmin_${coord.id}")
                ) {
                    Text(
                        text = "हटाएं (Revoke)",
                        color = AlertCrimson,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Granular permission badges (clickable to toggle)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                _GranularPermPill("🛡️ KYC सत्यापन", coord.canVerifyMemberKyc) { onTogglePermission("KYC") }
                _GranularPermPill("🚨 पोस्ट मॉडरेशन", coord.canModerateUgcPosts) { onTogglePermission("UGC") }
                _GranularPermPill("🩸 ब्लड SOS", coord.canApproveBloodSos) { onTogglePermission("BLOOD") }
                _GranularPermPill("📢 जिला अलर्ट", coord.canSendDistrictAlerts) { onTogglePermission("ALERT") }
            }
        }
    }
}

@Composable
private fun _GranularPermPill(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (enabled) Color(0xFFE8F5E9) else Color(0xFFF5F5F5),
        border = BorderStroke(1.dp, if (enabled) EmeraldVerified else Color.LightGray),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = if (enabled) "$label ✓" else "$label ✕",
            color = if (enabled) EmeraldVerified else TextMutedBrown,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

// ============================================================================
// SYSTEM 2: REPORTED CONTENT & ABUSE QUEUE (UGC MODERATION DESK)
// ============================================================================
@Composable
private fun _EnterpriseSystem2UgcModerationQueueCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.5.dp, AlertCrimson.copy(alpha = 0.8f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("enterprise_system_2_ugc_queue_card")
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
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.ReportProblem,
                        contentDescription = null,
                        tint = AlertCrimson,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "2. रिपोर्टेड कंटेंट व UGC मॉडरेशन डेस्क (Abuse Queue)",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = "यूज़र्स द्वारा रिपोर्ट किए गए पोस्ट, रील्स व कमेंट्स पर 1-क्लिक एक्शन लें",
                            color = TextMutedBrown,
                            fontSize = 11.sp
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (uiState.ugcModerationQueue.isEmpty()) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                    border = BorderStroke(
                        1.dp,
                        if (uiState.ugcModerationQueue.isEmpty()) EmeraldVerified else AlertCrimson
                    )
                ) {
                    Text(
                        text = "${uiState.ugcModerationQueue.size} लंबित",
                        color = if (uiState.ugcModerationQueue.isEmpty()) EmeraldVerified else AlertCrimson,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (uiState.ugcModerationQueue.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE8F5E9),
                    border = BorderStroke(1.dp, EmeraldVerified),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldVerified
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "सभी UGC रिपोर्ट्स का निस्तारण किया जा चुका है! वर्तमान में कोई लंबित शिकायत नहीं है।",
                            color = EmeraldVerified,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.ugcModerationQueue.forEach { report ->
                        _UgcModerationReportCard(
                            report = report,
                            onDismiss = { samajViewModel.adminDismissUgcReport(report.reportId) },
                            onDeletePost = { samajViewModel.adminDeleteReportedContent(report.reportId) },
                            onBanUser = { samajViewModel.adminBanReportedUser(report.reportId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun _UgcModerationReportCard(
    report: UgcModerationQueueItem,
    onDismiss: () -> Unit,
    onDeletePost: () -> Unit,
    onBanUser: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFFFF8F8),
        border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ugc_report_item_${report.reportId}")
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
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = AlertCrimson
                ) {
                    Text(
                        text = "🚨 ${report.targetType} • ${report.reasonHindi}",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = report.reportedTimeHindi,
                    color = TextMutedBrown,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "आरोपित यूज़र: ${report.authorName} (${report.authorLocation})",
                color = RoyalMaroon,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp
            )

            Text(
                text = report.contentPreviewHindi,
                color = TextDarkBrown,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "रिपोर्टर: ${report.reportedByHindi}",
                color = TextMutedBrown,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(2.dp))

            // 3 Required One-Click Action Buttons:
            // "रद्द करें (Dismiss)", "पोस्ट हटाएं (Delete Post)", and "यूजर ब्लॉक करें (Ban User)"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .testTag("ugc_dismiss_btn_${report.reportId}"),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, EmeraldVerified),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "रद्द करें (Dismiss)",
                        color = EmeraldVerified,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.2.sp,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onDeletePost,
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .testTag("ugc_delete_post_btn_${report.reportId}"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepSaffron),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "पोस्ट हटाएं (Delete Post)",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.2.sp,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onBanUser,
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .testTag("ugc_ban_user_btn_${report.reportId}"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "यूजर ब्लॉक करें (Ban User)",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.2.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

// ============================================================================
// SYSTEM 3: MASS COMMUNITY BROADCAST & PUSH NOTIFICATION SENDER
// ============================================================================
@Composable
private fun _EnterpriseSystem3MassBroadcastCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    var headline by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var targetScope by remember { mutableStateOf(BroadcastTargetScope.ALL_INDIA) }
    var stateInput by remember { mutableStateOf("राजस्थान") }
    var districtInput by remember { mutableStateOf("जयपुर") }
    var isHighPriority by remember { mutableStateOf(true) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.5.dp, HeritageGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("enterprise_system_3_broadcast_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = SaffronPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "3. सामूहिक ब्रॉडकास्ट व पुश नोटिफिकेशन (Mass Broadcast Sender)",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    )
                    Text(
                        text = "अखिल भारतीय, राज्य या जिला स्तर पर तुरंत हाई-प्रायोरिटी पुश अलर्ट भेजें",
                        color = TextMutedBrown,
                        fontSize = 11.sp
                    )
                }
            }

            // Target Audience Selector (All India / Specific State / Specific District)
            Text(
                text = "लक्षित दर्शक चुनें (Select Target Audience):",
                color = RoyalMaroon,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BroadcastTargetScope.entries.forEach { scope ->
                    FilterChip(
                        selected = targetScope == scope,
                        onClick = { targetScope = scope },
                        label = {
                            Text(
                                text = scope.hindiLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaffronPrimary,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("broadcast_scope_${scope.name}")
                    )
                }
            }

            if (targetScope != BroadcastTargetScope.ALL_INDIA) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stateInput,
                        onValueChange = { stateInput = it },
                        label = { Text("लक्षित राज्य (State)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    if (targetScope == BroadcastTargetScope.SPECIFIC_DISTRICT) {
                        OutlinedTextField(
                            value = districtInput,
                            onValueChange = { districtInput = it },
                            label = { Text("लक्षित जिला (District)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }
            }

            OutlinedTextField(
                value = headline,
                onValueChange = { headline = it },
                label = { Text("ब्रॉडकास्ट शीर्षक (Notification Headline)") },
                placeholder = { Text("उदा. 🚩 पाटण धाम महासम्मेलन 2026 महत्वपूर्ण सूचना") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("broadcast_headline_input"),
                singleLine = true
            )

            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text("संदेश विवरण (Broadcast Message)") },
                placeholder = { Text("समाज बंधुओं के लिए विस्तृत संदेश यहाँ लिखें...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("broadcast_message_input"),
                minLines = 2
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🚨 हाई-प्रायोरिटी इमरजेंसी पुश अलर्ट (High Priority Sound + होम पिन)",
                        color = TextDarkBrown,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    )
                }
                Switch(
                    checked = isHighPriority,
                    onCheckedChange = { isHighPriority = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = SaffronPrimary)
                )
            }

            Button(
                onClick = {
                    samajViewModel.adminSendMassBroadcast(
                        headlineHindi = headline,
                        messageHindi = message,
                        targetScope = targetScope,
                        stateName = stateInput,
                        districtName = districtInput,
                        isHighPriority = isHighPriority
                    )
                    headline = ""
                    message = ""
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("send_mass_broadcast_button"),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.Send, contentDescription = null, tint = BrightGold)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "📲 प्रायोरिटी ब्रॉडकास्ट नोटिफिकेशन भेजें (Send Push Broadcast)",
                    color = BrightGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
            }

            // Recent Sent Broadcasts Log
            if (uiState.broadcastHistory.isNotEmpty()) {
                HorizontalDivider(color = HeritageGold.copy(alpha = 0.4f))
                Text(
                    text = "हाल ही में भेजे गए ब्रॉडकास्ट लॉग (${uiState.broadcastHistory.size}):",
                    color = RoyalMaroon,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp
                )
                uiState.broadcastHistory.take(3).forEach { bcast ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = WarmSandSurface,
                        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = bcast.priorityLabelHindi,
                                    color = SaffronPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.5.sp
                                )
                                Text(
                                    text = "👥 ${bcast.estimatedRecipientsCount} सदस्य • ${bcast.sentTimestampHindi}",
                                    color = EmeraldVerified,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                            Text(
                                text = bcast.headlineHindi,
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp
                            )
                            Text(
                                text = "${bcast.messageHindi} [लक्ष्य: ${bcast.targetStateHindi} - ${bcast.targetDistrictHindi}]",
                                color = TextDarkBrown,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// SYSTEM 4: EXCEL / PDF DATA EXPORTER (TABULAR REPORTS)
// ============================================================================
@Composable
private fun _EnterpriseSystem4DataExporterCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.5.dp, HeritageGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("enterprise_system_4_exporter_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.TableChart,
                    contentDescription = null,
                    tint = RoyalMaroon,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "4. Excel / PDF डेटा एक्सपोर्टर (Tabular Report Exporter)",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    )
                    Text(
                        text = "डायरेक्टरी सदस्य, रक्तदाता सूची और दान खाता लॉग को संगठित तालिका रिपोर्ट में एक्सपोर्ट करें",
                        color = TextMutedBrown,
                        fontSize = 11.sp
                    )
                }
            }

            // 3 Datasets: Directory Members, Blood Donors, Donation Accounts Log
            AdminExportDatasetType.entries.forEach { dataset ->
                val countBadge = when (dataset) {
                    AdminExportDatasetType.DIRECTORY_MEMBERS -> "${uiState.allMembers.size} सदस्य"
                    AdminExportDatasetType.BLOOD_DONORS -> "${uiState.bloodDonors.size} रक्तदाता"
                    AdminExportDatasetType.DONATION_ACCOUNTS -> "${uiState.donationReceipts.size} दान रसीदें"
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WarmSandSurface.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = dataset.hindiTitle,
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.8.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CardPureWhite,
                                border = BorderStroke(1.dp, SaffronPrimary)
                            ) {
                                Text(
                                    text = countBadge,
                                    color = SaffronPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.5.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    samajViewModel.adminExportTabularData(dataset, AdminExportFormat.EXCEL)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .testTag("export_excel_${dataset.name}"),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "📊 Excel (.xlsx)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Button(
                                onClick = {
                                    samajViewModel.adminExportTabularData(dataset, AdminExportFormat.PDF)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .testTag("export_pdf_${dataset.name}"),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = null,
                                    tint = BrightGold,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "📄 PDF (.pdf)",
                                    color = BrightGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            // Live Tabular Report Preview if generated
            uiState.activeExportPreviewReport?.let { report ->
                _TabularExportReportPreviewBox(
                    report = report,
                    onShareReport = {
                        val csvText = buildString {
                            appendLine("॥ ओड राजपूत समाज मास्टर एडमिन (9009342038) — आधिकारिक डेटा रिपोर्ट ॥")
                            appendLine("फाइल: ${report.fileName} (${report.generatedAtHindi})")
                            appendLine(report.summaryNoteHindi)
                            appendLine(report.tableHeaders.joinToString(" | "))
                            appendLine("-".repeat(55))
                            report.tableRows.forEach { row ->
                                appendLine(row.joinToString(" | "))
                            }
                        }
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, report.fileName)
                            putExtra(Intent.EXTRA_TEXT, csvText)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(sendIntent, "रिपोर्ट शेयर / सेव करें"))
                        }
                    },
                    onClosePreview = samajViewModel::adminDismissExportPreview
                )
            }
        }
    }
}

@Composable
private fun _TabularExportReportPreviewBox(
    report: AdminDataExportReport,
    onShareReport: () -> Unit,
    onClosePreview: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFFFFDF7),
        border = BorderStroke(1.5.dp, EmeraldVerified),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_export_tabular_preview")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "✅ जनरेटेड रिपोर्ट: ${report.fileName}",
                        color = EmeraldVerified,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    )
                    Text(
                        text = report.summaryNoteHindi,
                        color = TextDarkBrown,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                IconButton(onClick = onClosePreview, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Report",
                        tint = TextMutedBrown
                    )
                }
            }

            // Horizontally Scrollable Tabular Report Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .border(1.dp, HeritageGold, RoundedCornerShape(8.dp))
            ) {
                // Header Row
                Row(
                    modifier = Modifier
                        .background(RoyalMaroon)
                        .padding(vertical = 6.dp, horizontal = 8.dp)
                ) {
                    report.tableHeaders.forEach { header ->
                        Text(
                            text = header,
                            color = BrightGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .width(120.dp)
                                .padding(end = 6.dp)
                        )
                    }
                }
                // Data Rows
                report.tableRows.forEachIndexed { idx, row ->
                    Row(
                        modifier = Modifier
                            .background(if (idx % 2 == 0) Color.White else WarmSandSurface.copy(alpha = 0.5f))
                            .padding(vertical = 5.dp, horizontal = 8.dp)
                    ) {
                        row.forEach { cell ->
                            Text(
                                text = cell,
                                color = TextDarkBrown,
                                fontSize = 10.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .width(120.dp)
                                    .padding(end = 6.dp)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onShareReport,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "📤 ${report.format.label} रिपोर्ट शेयर / डाउनलोड करें (${report.totalRecords} रिकॉर्ड्स)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.5.sp
                )
            }
        }
    }
}

// ============================================================================
// SYSTEM 5: VERIFICATION BADGE CONTROLLER (RAJPUTI SHIELD KYC)
// ============================================================================
@Composable
private fun _EnterpriseSystem5VerificationBadgeControllerCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    var kycFilter by remember { mutableIntStateOf(0) } // 0: All, 1: Verified Shield, 2: Unverified/Pending
    var memberSearch by remember { mutableStateOf("") }

    val filteredMembers = uiState.allMembers.filter { member ->
        val matchesFilter = when (kycFilter) {
            1 -> member.isVerifiedMember
            2 -> !member.isVerifiedMember
            else -> true
        }
        val q = memberSearch.trim().lowercase()
        val matchesSearch = q.isEmpty() ||
            member.fullName.lowercase().contains(q) ||
            member.district.lowercase().contains(q) ||
            member.gotraOrLineage.lowercase().contains(q)
        matchesFilter && matchesSearch
    }

    val verifiedCount = uiState.allMembers.count { it.isVerifiedMember }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.5.dp, HeritageGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("enterprise_system_5_kyc_badge_card")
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
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = EmeraldVerified,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "5. वेरिफिकेशन बैज कंट्रोलर (Rajputi Shield KYC)",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = "पहचान सत्यापन के बाद सदस्य प्रोफाइल पर राजपूती शील्ड बैज प्रदान करें या हटाएं",
                            color = TextMutedBrown,
                            fontSize = 11.sp
                        )
                    }
                }
                OutlinedButton(
                    onClick = samajViewModel::adminVerifyAllPendingMembersKyc,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, EmeraldVerified),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("kyc_verify_all_button")
                ) {
                    Text(
                        text = "🛡️ सभी सत्यापित करें ($verifiedCount/${uiState.allMembers.size})",
                        color = EmeraldVerified,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    0 to "सभी (${uiState.allMembers.size})",
                    1 to "🛡️ शील्ड धारक ($verifiedCount)",
                    2 to "⏳ लंबित KYC (${uiState.allMembers.size - verifiedCount})"
                ).forEach { (id, label) ->
                    FilterChip(
                        selected = kycFilter == id,
                        onClick = { kycFilter = id },
                        label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            OutlinedTextField(
                value = memberSearch,
                onValueChange = { memberSearch = it },
                label = { Text("सदस्य का नाम, गोत्र या जिला खोजें (Search Member for KYC)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filteredMembers.forEach { member ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (member.isVerifiedMember) Color(0xFFF3FBF5) else WarmSandSurface,
                        border = BorderStroke(
                            1.dp,
                            if (member.isVerifiedMember) EmeraldVerified else HeritageGold
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = member.fullName,
                                        color = RoyalMaroon,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    )
                                    if (member.isVerifiedMember) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.VerifiedUser,
                                            contentDescription = "Rajputi Shield Verified",
                                            tint = EmeraldVerified,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "राजपूती शील्ड ✓",
                                            color = EmeraldVerified,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.5.sp
                                        )
                                    }
                                }
                                Text(
                                    text = "${member.gotraOrLineage} • ${member.district}, ${member.state}",
                                    color = TextMutedBrown,
                                    fontSize = 11.sp
                                )
                            }

                            Switch(
                                checked = member.isVerifiedMember,
                                onCheckedChange = {
                                    samajViewModel.adminToggleVerifiedRajputiShield(member.uid)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = EmeraldVerified,
                                    checkedTrackColor = Color(0xFFC8E6C9)
                                ),
                                modifier = Modifier.testTag("kyc_shield_toggle_${member.uid}")
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// SYSTEM 6: HOME DYNAMIC BANNER & NOTICE CONTROLLER
// ============================================================================
@Composable
private fun _EnterpriseSystem6HomeDynamicBannerControllerCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    var badgeType by remember { mutableStateOf("🚨 अति आवश्यक समाज सूचना") }
    var bannerHeadline by remember { mutableStateOf("") }
    var bannerMessage by remember { mutableStateOf("") }
    var selectedThemeId by remember { mutableIntStateOf(0) }
    var pinToTop by remember { mutableStateOf(true) }

    val badgeOptions = listOf(
        "🚨 अति आवश्यक समाज सूचना",
        "🚩 पाटण धाम महासम्मेलन घोषणा",
        "🩸 आपातकालीन रक्तदान अपील",
        "🎓 मेधावी छात्रवृत्ति सूचना"
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.5.dp, HeritageGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("enterprise_system_6_home_banner_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = null,
                    tint = DeepSaffron,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "6. होम डायनामिक बैनर व नोटिस कंट्रोलर (Home Banner Controller)",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    )
                    Text(
                        text = "यूजर की होम स्क्रीन (HomeHistoryScreen) के शीर्ष पर दिखने वाले घोषणा व अलर्ट बैनर प्रबंधित करें",
                        color = TextMutedBrown,
                        fontSize = 11.sp
                    )
                }
            }

            // Badge Presets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                badgeOptions.forEach { badge ->
                    FilterChip(
                        selected = badgeType == badge,
                        onClick = { badgeType = badge },
                        label = { Text(badge, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            OutlinedTextField(
                value = bannerHeadline,
                onValueChange = { bannerHeadline = it },
                label = { Text("होम बैनर मुख्य शीर्षक (Banner Headline)") },
                placeholder = { Text("उदा. श्री पाटण धाम मंदिर महाआरती एवं राष्ट्रीय बैठक") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_banner_headline_input"),
                singleLine = true
            )

            OutlinedTextField(
                value = bannerMessage,
                onValueChange = { bannerMessage = it },
                label = { Text("बैनर उप-संदेश / विवरण (Banner Notice Details)") },
                placeholder = { Text("यूजर की होम स्क्रीन पर प्रदर्शित होने वाला विवरण...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_banner_message_input"),
                minLines = 2
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    0 to "👑 रॉयल मैरून-गोल्ड",
                    1 to "🚩 केसरिया भगवा",
                    2 to "🚨 क्रिमसन अलर्ट"
                ).forEach { (id, label) ->
                    FilterChip(
                        selected = selectedThemeId == id,
                        onClick = { selectedThemeId = id },
                        label = { Text(label, fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Button(
                onClick = {
                    samajViewModel.adminAddHomeDynamicBanner(
                        badgeTypeHindi = badgeType,
                        headlineHindi = bannerHeadline,
                        messageHindi = bannerMessage,
                        themeStyleId = selectedThemeId,
                        isPinnedTop = pinToTop
                    )
                    bannerHeadline = ""
                    bannerMessage = ""
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("publish_home_dynamic_banner_button"),
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.PushPin, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "🏛️ होम स्क्रीन पर नया डायनामिक बैनर प्रकाशित करें (Publish Banner)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
            }

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.4f))

            Text(
                text = "वर्तमान होम बैनर एवं नोटिस सूची (${uiState.homeDynamicBanners.count { it.isActive }} सक्रिय / कुल ${uiState.homeDynamicBanners.size}):",
                color = RoyalMaroon,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.homeDynamicBanners.forEach { banner ->
                    val gradientColors = when (banner.themeStyleId) {
                        1 -> listOf(DeepSaffron, SaffronPrimary)
                        2 -> listOf(AlertCrimson, RoyalMaroon)
                        else -> listOf(DeepMaroon, RoyalMaroon)
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, if (banner.isActive) BrightGold else Color.LightGray),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (banner.isActive) {
                                            Brush.horizontalGradient(gradientColors)
                                        } else {
                                            Brush.horizontalGradient(listOf(Color.Gray, Color.DarkGray))
                                        }
                                    )
                                    .padding(10.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = banner.badgeTypeHindi,
                                            color = BrightGold,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.5.sp
                                        )
                                        Text(
                                            text = if (banner.isActive) "LIVE ON HOME ✓" else "HIDDEN (छुपा हुआ)",
                                            color = if (banner.isActive) SoftGoldCream else Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.sp
                                        )
                                    }
                                    Text(
                                        text = banner.headlineHindi,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = banner.messageHindi,
                                        color = SoftGoldCream,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(CardPureWhite)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(
                                        checked = banner.isActive,
                                        onCheckedChange = {
                                            samajViewModel.adminToggleHomeBannerActive(banner.id)
                                        },
                                        modifier = Modifier.testTag("toggle_home_banner_active_${banner.id}")
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (banner.isActive) "होम पर सक्रिय" else "निष्क्रिय",
                                        color = TextDarkBrown,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = { samajViewModel.adminToggleHomeBannerPinned(banner.id) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text(
                                            text = if (banner.isPinnedTop) "📌 पिन है" else "पिन करें",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    IconButton(
                                        onClick = { samajViewModel.adminDeleteHomeBanner(banner.id) },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(Color(0xFFFFEBEE), CircleShape)
                                            .testTag("delete_home_banner_${banner.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Banner",
                                            tint = AlertCrimson,
                                            modifier = Modifier.size(16.dp)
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
}
