package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterAltOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.model.AdminRole
import com.example.model.AreaType
import com.example.model.GenderChangeRequest
import com.example.model.GenderChangeRequestStatus
import com.example.model.LgdLocationRegistry
import com.example.model.MemberGender
import com.example.model.SamajMember
import com.example.model.SubAdminCoordinatorRecord
import com.example.model.UgcModerationQueueItem
import com.example.ui.components.RoyalMemberAvatar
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

/**
 * Super Admin Panel & Enterprise Systems Control Center
 * Super Admin & Chief Administrator Access
 *
 * Implements a single, smooth vertical scroll container with direct, fully populated
 * visible royal control modules with zero blank spaces or broken outer wrappers.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardScreen(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel,
    onExitToUserApp: () -> Unit,
    onLogoutAdmin: () -> Unit
) {
    val context = LocalContext.current
    var selectedSection by remember { mutableStateOf("MEMBERS") }

    BackHandler {
        onExitToUserApp()
    }

    Scaffold(
        topBar = {
            _AdminTopStickyBar(
                isRefreshing = uiState.isRefreshing,
                onRefresh = { samajViewModel.forceRefreshAllData(context) },
                onExitToUserApp = onExitToUserApp,
                onLogoutAdmin = onLogoutAdmin
            )
        },
        containerColor = IvoryBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Status Banner if active
            if (!uiState.statusBannerMessage.isNullOrBlank()) {
                Surface(
                    color = Color(0xFFE8F5E9),
                    border = BorderStroke(1.2.dp, EmeraldVerified),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_live_status_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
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
                                tint = EmeraldVerified,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = uiState.statusBannerMessage,
                                color = EmeraldVerified,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                        IconButton(
                            onClick = samajViewModel::dismissStatusBanner,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss Banner",
                                tint = EmeraldVerified,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Quick Metrics Status Bar
            _AdminQuickMetricsBar(uiState = uiState)

            // Compact Separate Section Buttons (Clean Super Admin Navigation)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val sections = listOf(
                    "MEMBERS" to "🔍 सदस्य (${uiState.allMembers.size})",
                    "BLUE_TICK" to "✓ ब्लू टिक (${uiState.activeBlueTickMemberUids.size})",
                    "GENDER_REQUESTS" to "🔒 जेंडर अनुरोध (${uiState.pendingGenderChangeRequestsCount})",
                    "STATE_ADMIN" to "🏛️ प्रदेश एडमिन",
                    "DISTRICT_ADMIN" to "📍 जिला एडमिन",
                    "POPUP_BANNER" to "📢 पॉपअप बैनर",
                    "DONATION_BANK" to "💰 दान व बैंक",
                    "CORE_SYSTEMS" to "⚙️ 6 कोर सिस्टम",
                    "MATRIMONY" to "💍 वैवाहिक",
                    "CRASH_MONITOR" to "🐞 क्रैश व बग (${uiState.appErrorLogs.count { !it.resolved }})",
                    "AD_CONTROL" to "📺 AdMob कंट्रोल",
                    "REMOTE_UI" to "🎛️ रिमोट ऐप मैनेजर",
                    "ANALYTICS" to "📊 हेल्थ व रेवेन्यू"
                )
                sections.forEach { (key, label) ->
                    val isSelected = selectedSection == key
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedSection = key },
                        label = {
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalMaroon,
                            selectedLabelColor = BrightGold,
                            containerColor = CardPureWhite,
                            labelColor = TextDarkBrown
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 1.4.dp else 1.dp,
                            color = if (isSelected) BrightGold else HeritageGold
                        ),
                        modifier = Modifier.testTag("admin_section_btn_$key")
                    )
                }
            }

            when (selectedSection) {
                "MEMBERS" -> {
                    AdminGeographicalDirectoryConsoleCard(
                        uiState = uiState,
                        samajViewModel = samajViewModel
                    )
                }
                "BLUE_TICK" -> {
                    AdminBlueTickManagerCard(
                        samajViewModel = samajViewModel,
                        state = uiState
                    )
                }
                "GENDER_REQUESTS" -> {
                    AdminGenderChangeRequestsCard(
                        uiState = uiState,
                        samajViewModel = samajViewModel
                    )
                }
                "STATE_ADMIN" -> {
                    AdminStateDistrictDelegationCard(
                        uiState = uiState,
                        samajViewModel = samajViewModel,
                        initialRoleFilter = AdminRole.STATE_ADMIN
                    )
                }
                "DISTRICT_ADMIN" -> {
                    AdminStateDistrictDelegationCard(
                        uiState = uiState,
                        samajViewModel = samajViewModel,
                        initialRoleFilter = AdminRole.DISTRICT_ADMIN
                    )
                }
                "POPUP_BANNER" -> {
                    AdminAppOpenActionableBannerCard(
                        uiState = uiState,
                        samajViewModel = samajViewModel
                    )
                }
                "DONATION_BANK" -> {
                    AdminDonationAndBankAccountCard(
                        uiState = uiState,
                        samajViewModel = samajViewModel
                    )
                }
                "CORE_SYSTEMS" -> {
                    AdminCoreEnterpriseControlsCard(
                        uiState = uiState,
                        samajViewModel = samajViewModel
                    )
                }
                "MATRIMONY" -> {
                    AdminQuickMatrimonyModerationCard(
                        uiState = uiState,
                        samajViewModel = samajViewModel
                    )
                }
                "CRASH_MONITOR" -> {
                    AdminCrashMonitorCard(
                        uiState = uiState,
                        samajViewModel = samajViewModel
                    )
                }
                "AD_CONTROL" -> {
                    AdminAdMobControlCard(
                        uiState = uiState,
                        samajViewModel = samajViewModel
                    )
                }
                "REMOTE_UI" -> {
                    AdminRemoteAppManagerCard(
                        uiState = uiState,
                        samajViewModel = samajViewModel
                    )
                }
                "ANALYTICS" -> {
                    AdminAppHealthRevenueCard(
                        uiState = uiState,
                        samajViewModel = samajViewModel
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// ============================================================================
// TOP STICKY BAR
// ============================================================================
@Composable
private fun _AdminTopStickyBar(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onExitToUserApp: () -> Unit,
    onLogoutAdmin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                )
            )
            .windowInsetsPadding(
                WindowInsets.statusBars
                    .union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onExitToUserApp,
                    modifier = Modifier
                        .size(38.dp)
                        .background(Color.White.copy(alpha = 0.15f), CircleShape)
                        .border(1.dp, BrightGold, CircleShape)
                        .testTag("admin_top_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = BrightGold
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = BrightGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "सुपर एडमिन पोर्टल • मुख्य प्रशासक",
                            color = BrightGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        text = "प्रशासनिक नियंत्रण कक्ष • ओड समाज",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                        .border(1.dp, BrightGold.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                        .testTag("admin_top_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "ताज़ा करें (Refresh)",
                        tint = if (isRefreshing) Color.White else BrightGold,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Button(
                    onClick = onExitToUserApp,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, BrightGold),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("admin_live_preview_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "लाइव ऐप",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = onLogoutAdmin,
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                        .border(1.dp, BrightGold.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                        .testTag("admin_top_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Logout",
                        tint = SoftGoldCream,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(HeritageGold, BrightGold, HeritageGold)
                    )
                )
        )
    }
}

// ============================================================================
// QUICK METRICS OVERVIEW STRIP
// ============================================================================
@Composable
private fun _AdminQuickMetricsBar(uiState: SamajUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val items = listOf(
            Triple("कुल सदस्य", "${uiState.allIndiaTotalMembersCount}", RoyalMaroon),
            Triple("पुरुष (Male)", "${uiState.allIndiaMaleCount}", Color(0xFF1565C0)),
            Triple("महिला (Female)", "${uiState.allIndiaFemaleCount}", Color(0xFFAD1457)),
            Triple("उप-एडमिन", "${uiState.subAdminCoordinators.size}", EmeraldVerified)
        )

        items.forEach { (label, value, tintColor) ->
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                color = CardPureWhite,
                border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = value,
                        color = tintColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                    Text(
                        text = label,
                        color = TextMutedBrown,
                        fontSize = 9.5.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

// ============================================================================
// 1. 🔍 सदस्य खोज एवं मोबाइल नंबर डायरेक्टरी (MEMBER SEARCH & VERIFICATION CONSOLE)
// ============================================================================
@Composable
fun AdminGeographicalDirectoryConsoleCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedState by remember { mutableStateOf<String?>(null) }
    var selectedDistrict by remember { mutableStateOf<String?>(null) }
    var selectedAreaType by remember { mutableStateOf<AreaType?>(null) }
    var selectedTehsilOrBlock by remember { mutableStateOf<String?>(null) }
    var selectedCityOrTown by remember { mutableStateOf<String?>(null) }
    var selectedVillage by remember { mutableStateOf<String?>(null) }
    var selectedWard by remember { mutableStateOf<String?>(null) }
    var selectedGenderFilter by remember { mutableStateOf<MemberGender?>(null) }
    var onlyUnverified by remember { mutableStateOf(false) }

    val allStates = remember { LgdLocationRegistry.stateToDistrictsMap.keys.toList() }

    val districtsInSelectedState = remember(selectedState) {
        if (selectedState != null) {
            LgdLocationRegistry.stateToDistrictsMap[selectedState]?.keys?.toList().orEmpty()
        } else emptyList()
    }

    val currentDistrictLgd = remember(selectedState, selectedDistrict) {
        if (selectedState != null && selectedDistrict != null) {
            LgdLocationRegistry.stateToDistrictsMap[selectedState]?.get(selectedDistrict)
        } else null
    }

    val blocksInDistrict = remember(currentDistrictLgd) {
        currentDistrictLgd?.ruralBlocksToVillages?.keys?.toList().orEmpty()
    }

    val citiesInDistrict = remember(currentDistrictLgd) {
        currentDistrictLgd?.urbanCitiesToWards?.keys?.toList().orEmpty()
    }

    val villagesInBlock = remember(currentDistrictLgd, selectedTehsilOrBlock) {
        if (selectedTehsilOrBlock != null) {
            currentDistrictLgd?.ruralBlocksToVillages?.get(selectedTehsilOrBlock).orEmpty()
        } else emptyList()
    }

    val wardsInCity = remember(currentDistrictLgd, selectedCityOrTown) {
        if (selectedCityOrTown != null) {
            currentDistrictLgd?.urbanCitiesToWards?.get(selectedCityOrTown).orEmpty()
        } else emptyList()
    }

    // Filter members based on Gender (Super Admin sees BOTH Male + Female), LGD hierarchy, and search query
    val filteredMembers = remember(
        uiState.allMembers,
        uiState.adminUsersByUid,
        searchQuery,
        selectedGenderFilter,
        selectedState,
        selectedDistrict,
        selectedAreaType,
        selectedTehsilOrBlock,
        selectedCityOrTown,
        selectedVillage,
        selectedWard,
        onlyUnverified
    ) {
        uiState.allMembers.filter { member ->
            val realPhoneForSearch = uiState.adminUsersByUid[member.uid]?.publicPhoneIfAllowed?.trim().orEmpty()
                .ifBlank { member.publicPhoneIfAllowed }
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                member.fullName.lowercase().contains(q) ||
                member.gotraOrLineage.lowercase().contains(q) ||
                realPhoneForSearch.contains(q) ||
                member.maskedPhoneHint.contains(q) ||
                member.formattedLocation.lowercase().contains(q)

            val matchesGender = selectedGenderFilter == null || member.gender == selectedGenderFilter

            val matchesState = selectedState == null ||
                member.state.contains(selectedState!!.substringBefore(" ("), ignoreCase = true) ||
                selectedState!!.contains(member.state, ignoreCase = true)

            val matchesDistrict = selectedDistrict == null ||
                member.district.contains(selectedDistrict!!.substringBefore(" ("), ignoreCase = true) ||
                selectedDistrict!!.contains(member.district, ignoreCase = true)

            val matchesArea = selectedAreaType == null || member.areaType == selectedAreaType

            val matchesSub = when (selectedAreaType) {
                AreaType.RURAL -> selectedTehsilOrBlock == null ||
                    member.tehsilOrCity.contains(selectedTehsilOrBlock!!.substringBefore(" ("), ignoreCase = true)
                AreaType.URBAN -> selectedCityOrTown == null ||
                    member.tehsilOrCity.contains(selectedCityOrTown!!.substringBefore(" ("), ignoreCase = true)
                null -> true
            }

            val matchesLocality = when (selectedAreaType) {
                AreaType.RURAL -> selectedVillage == null ||
                    member.villageOrWard.contains(selectedVillage!!.substringBefore(" ("), ignoreCase = true)
                AreaType.URBAN -> selectedWard == null ||
                    member.villageOrWard.contains(selectedWard!!.substringBefore(" ("), ignoreCase = true)
                null -> true
            }

            val matchesVerification = !onlyUnverified || !member.isVerifiedMember

            matchesQuery && matchesGender && matchesState && matchesDistrict && matchesArea && matchesSub && matchesLocality && matchesVerification
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.2.dp, HeritageGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_card_directory_search")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = SoftGoldCream,
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = RoyalMaroon,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "सदस्य खोज एवं मोबाइल नंबर डायरेक्टरी",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "5-स्तरीय भौगोलिक फ़िल्टर (राज्य/जिला/तहसील/गाँव) व एडमिन सदस्य डेटा",
                        color = TextMutedBrown,
                        fontSize = 11.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DeepMaroon
                ) {
                    Text(
                        text = "${filteredMembers.size} सदस्य",
                        color = BrightGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.35f))

            // Search Bar (Name, Gotra, Phone)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("नाम, गोत्र अथवा मोबाइल नंबर से खोजें...") },
                placeholder = { Text("नाम, गोत्र, जिला या पंजीकृत मोबाइल नंबर से खोजें") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = SaffronPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear",
                                tint = TextMutedBrown
                            )
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_directory_search_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.6f)
                )
            )

            // SUPER ADMIN GENDER FILTER CHIPS (All / Male / Female — Full Access to Both)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "लिंग फ़िल्टर (Super Admin — पुरुष व महिला दोनों डेटा):",
                    color = TextDarkBrown,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedGenderFilter == null,
                        onClick = { selectedGenderFilter = null },
                        label = { Text("सभी (${uiState.allMembers.size})", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalMaroon,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f).testTag("admin_gender_filter_all")
                    )
                    FilterChip(
                        selected = selectedGenderFilter == MemberGender.MALE,
                        onClick = { selectedGenderFilter = MemberGender.MALE },
                        label = { Text("♂ पुरुष (${uiState.allIndiaMaleCount})", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF1565C0),
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f).testTag("admin_gender_filter_male")
                    )
                    FilterChip(
                        selected = selectedGenderFilter == MemberGender.FEMALE,
                        onClick = { selectedGenderFilter = MemberGender.FEMALE },
                        label = { Text("♀ महिला (${uiState.allIndiaFemaleCount})", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFAD1457),
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f).testTag("admin_gender_filter_female")
                    )
                }
            }

            // 5 CASCADING LGD GEOGRAPHICAL FILTERS

            // 1. STATE (राज्य)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "1. राज्य (State):",
                        color = TextDarkBrown,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    if (selectedState != null) {
                        Text(
                            text = "चयनित: ${selectedState!!.substringBefore(" (")}",
                            color = SaffronPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedState == null,
                        onClick = {
                            selectedState = null
                            selectedDistrict = null
                            selectedTehsilOrBlock = null
                            selectedCityOrTown = null
                            selectedVillage = null
                            selectedWard = null
                        },
                        label = { Text("सभी राज्य", fontSize = 11.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalMaroon,
                            selectedLabelColor = Color.White
                        )
                    )
                    allStates.forEach { st ->
                        val isSelected = selectedState == st
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedState = st
                                selectedDistrict = null
                                selectedTehsilOrBlock = null
                                selectedCityOrTown = null
                                selectedVillage = null
                                selectedWard = null
                            },
                            label = { Text(st.substringBefore(" ("), fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalMaroon,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // 2. DISTRICT (जिला)
            if (selectedState != null && districtsInSelectedState.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "2. जिला (District):",
                        color = TextDarkBrown,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedDistrict == null,
                            onClick = {
                                selectedDistrict = null
                                selectedTehsilOrBlock = null
                                selectedCityOrTown = null
                                selectedVillage = null
                                selectedWard = null
                            },
                            label = { Text("सभी जिले", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SaffronPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                        districtsInSelectedState.forEach { dist ->
                            val isSelected = selectedDistrict == dist
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedDistrict = dist
                                    selectedTehsilOrBlock = null
                                    selectedCityOrTown = null
                                    selectedVillage = null
                                    selectedWard = null
                                },
                                label = { Text(dist.substringBefore(" ("), fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SaffronPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // 3. AREA TYPE (क्षेत्र प्रकार: ग्रामीण vs शहरी)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "3. क्षेत्र प्रकार (Area Type):",
                    color = TextDarkBrown,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedAreaType == null,
                        onClick = {
                            selectedAreaType = null
                            selectedTehsilOrBlock = null
                            selectedCityOrTown = null
                            selectedVillage = null
                            selectedWard = null
                        },
                        label = { Text("समस्त क्षेत्र", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedAreaType == AreaType.RURAL,
                        onClick = {
                            selectedAreaType = AreaType.RURAL
                            selectedCityOrTown = null
                            selectedWard = null
                        },
                        label = { Text("🌾 ग्रामीण (Rural)", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepMaroon,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1.2f)
                    )
                    FilterChip(
                        selected = selectedAreaType == AreaType.URBAN,
                        onClick = {
                            selectedAreaType = AreaType.URBAN
                            selectedTehsilOrBlock = null
                            selectedVillage = null
                        },
                        label = { Text("🏙️ शहरी (Urban)", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepMaroon,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }

            // 4. BLOCK / TEHSIL (Rural) OR CITY / TOWN (Urban)
            if (selectedAreaType == AreaType.RURAL && blocksInDistrict.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "4. ब्लॉक / तहसील (Block / Tehsil):",
                        color = TextDarkBrown,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedTehsilOrBlock == null,
                            onClick = {
                                selectedTehsilOrBlock = null
                                selectedVillage = null
                            },
                            label = { Text("सभी ब्लॉक", fontSize = 11.sp) }
                        )
                        blocksInDistrict.forEach { blk ->
                            val isSelected = selectedTehsilOrBlock == blk
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedTehsilOrBlock = blk
                                    selectedVillage = null
                                },
                                label = { Text(blk.substringBefore(" ("), fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SaffronPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            } else if (selectedAreaType == AreaType.URBAN && citiesInDistrict.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "4. नगर / शहर (City / ULB):",
                        color = TextDarkBrown,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedCityOrTown == null,
                            onClick = {
                                selectedCityOrTown = null
                                selectedWard = null
                            },
                            label = { Text("सभी शहर", fontSize = 11.sp) }
                        )
                        citiesInDistrict.forEach { ct ->
                            val isSelected = selectedCityOrTown == ct
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedCityOrTown = ct
                                    selectedWard = null
                                },
                                label = { Text(ct.substringBefore(" ("), fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SaffronPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // 5. VILLAGE (Rural) OR WARD (Urban)
            if (selectedAreaType == AreaType.RURAL && selectedTehsilOrBlock != null && villagesInBlock.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "5. ग्राम (Village):",
                        color = TextDarkBrown,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedVillage == null,
                            onClick = { selectedVillage = null },
                            label = { Text("सभी गाँव", fontSize = 11.sp) }
                        )
                        villagesInBlock.forEach { vil ->
                            val isSelected = selectedVillage == vil
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedVillage = vil },
                                label = { Text(vil.substringBefore(" ("), fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalMaroon,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            } else if (selectedAreaType == AreaType.URBAN && selectedCityOrTown != null && wardsInCity.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "5. वार्ड / मोहल्ला (Ward / Locality):",
                        color = TextDarkBrown,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedWard == null,
                            onClick = { selectedWard = null },
                            label = { Text("सभी वार्ड", fontSize = 11.sp) }
                        )
                        wardsInCity.forEach { wd ->
                            val isSelected = selectedWard == wd
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedWard = wd },
                                label = { Text(wd.substringBefore(" -"), fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalMaroon,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // Filter Actions Row (Reset + Only Unverified)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = onlyUnverified,
                    onClick = { onlyUnverified = !onlyUnverified },
                    label = { Text("केवल असत्यापित सदस्य", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AlertCrimson,
                        selectedLabelColor = Color.White
                    )
                )

                if (selectedGenderFilter != null || selectedState != null || selectedDistrict != null || selectedAreaType != null || searchQuery.isNotEmpty() || onlyUnverified) {
                    OutlinedButton(
                        onClick = {
                            searchQuery = ""
                            selectedGenderFilter = null
                            selectedState = null
                            selectedDistrict = null
                            selectedAreaType = null
                            selectedTehsilOrBlock = null
                            selectedCityOrTown = null
                            selectedVillage = null
                            selectedWard = null
                            onlyUnverified = false
                        },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterAltOff,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("फ़िल्टर रीसेट", fontSize = 11.sp)
                    }
                }
            }

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.35f))

            // MEMBER RESULTS LIST
            if (filteredMembers.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = WarmSandSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "चयनित भौगोलिक फ़िल्टर अथवा खोज के अनुसार कोई सदस्य उपलब्ध नहीं है। कृपया फ़िल्टर रीसेट करें।",
                        color = TextMutedBrown,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(14.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    filteredMembers.forEach { member ->
                        val resolvedRealPhone = remember(member.uid, member.publicPhoneIfAllowed, uiState.adminUsersByUid) {
                            val fromAdminUsers = uiState.adminUsersByUid[member.uid]?.publicPhoneIfAllowed?.trim().orEmpty()
                            val fromMember = member.publicPhoneIfAllowed.trim()
                            when {
                                fromAdminUsers.isNotBlank() && !fromAdminUsers.contains("••••") -> fromAdminUsers
                                fromMember.isNotBlank() && !fromMember.contains("••••") -> fromMember
                                else -> ""
                            }
                        }
                        _AdminMemberDirectoryResultCard(
                            member = member,
                            resolvedRealPhone = resolvedRealPhone,
                            isBlocked = member.uid in uiState.blockedMemberIds,
                            onCallDirect = {
                                val phoneToCall = resolvedRealPhone.trim()
                                if (phoneToCall.isNotBlank()) {
                                    val dialIntent = Intent(
                                        Intent.ACTION_DIAL,
                                        Uri.parse("tel:${phoneToCall.filter { it.isDigit() || it == '+' }}")
                                    )
                                    try {
                                        context.startActivity(dialIntent)
                                    } catch (_: Exception) {}
                                } else {
                                    Toast.makeText(context, "इस सदस्य ने अभी मोबाइल नंबर दर्ज नहीं किया है।", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onToggleVerifyShield = {
                                samajViewModel.adminToggleVerifiedRajputiShield(member.uid)
                            },
                            onToggleBlock = {
                                samajViewModel.adminToggleBlockMember(member.uid)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun _AdminMemberDirectoryResultCard(
    member: SamajMember,
    resolvedRealPhone: String,
    isBlocked: Boolean,
    onCallDirect: () -> Unit,
    onToggleVerifyShield: () -> Unit,
    onToggleBlock: () -> Unit
) {
    val unmaskedPhone = remember(resolvedRealPhone, member.publicPhoneIfAllowed, member.maskedPhoneHint) {
        resolvedRealPhone.trim()
            .ifBlank { member.publicPhoneIfAllowed.trim().takeUnless { it.contains("••••") }.orEmpty() }
            .ifBlank { member.maskedPhoneHint.trim() }
            .ifBlank { "मोबाइल नंबर उपलब्ध नहीं" }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = WarmSandSurface,
        border = BorderStroke(1.2.dp, if (isBlocked) AlertCrimson else HeritageGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_member_card_${member.uid}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Member Avatar + Name + Gotra + Verification Shield Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    RoyalMemberAvatar(
                        initials = member.avatarInitials,
                        size = 44.dp,
                        isVerified = member.isVerifiedMember,
                        avatarStyleId = member.avatarStyleId,
                        photoUrl = member.photoStatusLabel
                    )
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = member.fullName.ifBlank { "सदस्य" },
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp
                            )
                            if (member.isVerifiedMember) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Verified",
                                    tint = EmeraldVerified,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        val gotraAndAge = listOfNotNull(
                            member.gender.takeIf { it != MemberGender.UNSPECIFIED }?.shortLabel,
                            member.gotraOrLineage.takeIf { it.isNotBlank() }?.let { "गोत्र: $it" },
                            member.age.takeIf { it > 0 }?.let { "उम्र: $it वर्ष" }
                        ).joinToString(" • ").ifBlank { "पंजीकृत समाज सदस्य" }
                        Text(
                            text = gotraAndAge,
                            color = SaffronPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                    }
                }

                // Verification & Block Badges
                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (member.isVerifiedMember) EmeraldVerified else Color(0xFFEF6C00)
                    ) {
                        Text(
                            text = if (member.isVerifiedMember) "सत्यापित ✓" else "असत्यापित",
                            color = Color.White,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (isBlocked) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AlertCrimson
                        ) {
                            Text(
                                text = "ब्लॉक 🚫",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // Occupation & Complete Address
            Text(
                text = "व्यवसाय: ${member.workType.hindiLabel} • ${member.designation.ifBlank { "कार्यरत" }}",
                color = TextDarkBrown,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = TextMutedBrown,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "पता: ${member.formattedLocation}",
                    color = TextMutedBrown,
                    fontSize = 11.sp
                )
            }

            // Full Unmasked Mobile Number (Admin Privilege)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SoftGoldCream,
                border = BorderStroke(1.dp, HeritageGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = DeepSaffron,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "मोबाइल: $unmaskedPhone",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }

                    Text(
                        text = "अनमास्क्ड रूट डेटा",
                        color = EmeraldVerified,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Quick Actions: Call Direct, Toggle Shield, Block/Unblock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Call Direct Action
                Button(
                    onClick = onCallDirect,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = "Call",
                        modifier = Modifier.size(14.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "कॉल करें",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Toggle Shield Badge
                OutlinedButton(
                    onClick = onToggleVerifyShield,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (member.isVerifiedMember) AlertCrimson else SaffronPrimary),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .height(34.dp)
                ) {
                    Text(
                        text = if (member.isVerifiedMember) "शील्ड हटाएं" else "सत्यापित करें ✓",
                        color = if (member.isVerifiedMember) AlertCrimson else SaffronPrimary,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Block / Unblock
                OutlinedButton(
                    onClick = onToggleBlock,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (isBlocked) EmeraldVerified else AlertCrimson),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                ) {
                    Text(
                        text = if (isBlocked) "अनब्लॉक ✓" else "ब्लॉक 🚫",
                        color = if (isBlocked) EmeraldVerified else AlertCrimson,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ============================================================================
// 2. 🚩 त्रि-स्तरीय एडमिन प्रबंधन (STATE & DISTRICT ADMIN DELEGATION)
// ============================================================================
@Composable
fun AdminStateDistrictDelegationCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel,
    initialRoleFilter: AdminRole = AdminRole.DISTRICT_ADMIN
) {
    val stateList = listOf("राजस्थान", "गुजरात", "हरियाणा", "मध्य प्रदेश", "महाराष्ट्र", "उत्तर प्रदेश", "दिल्ली")
    var selectedState by remember { mutableStateOf("राजस्थान") }
    var districtInput by remember { mutableStateOf("जयपुर") }
    var inchargeName by remember { mutableStateOf("") }
    var inchargePhone by remember { mutableStateOf("") }
    var selectedRole by remember(initialRoleFilter) { mutableStateOf(initialRoleFilter) }

    // Quick District suggestions by selected state
    val districtSuggestions = when (selectedState) {
        "राजस्थान" -> listOf("जयपुर", "जोधपुर", "उदयपुर", "बीकानेर", "कोटा", "नागौर")
        "गुजरात" -> listOf("पाटण", "अहमदाबाद", "सूरत", "राजकोट", "मेहसाणा")
        "हरियाणा" -> listOf("हिसार", "रोहतक", "सिरसा", "गुरुग्राम", "करनाल")
        else -> listOf("इंदौर", "उज्जैन", "ग्वालियर", "भोपाल", "जबलपुर")
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.2.dp, HeritageGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_card_delegation")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card Title Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = SoftGoldCream,
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = RoyalMaroon,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "🚩 त्रि-स्तरीय एडमिन प्रबंधन (Admin Delegation)",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    )
                    Text(
                        text = "राज्य एवं जिला स्तर पर समाज पदाधिकारियों को प्रशासनिक अधिकार सौंपें",
                        color = TextMutedBrown,
                        fontSize = 11.sp
                    )
                }
            }

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.35f))

            // State Selector
            Text(
                text = "1. राज्य चुनें (Select State):",
                color = TextDarkBrown,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                stateList.forEach { state ->
                    val isSelected = selectedState == state
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedState = state
                            districtInput = when (state) {
                                "राजस्थान" -> "जयपुर"
                                "गुजरात" -> "पाटण"
                                "हरियाणा" -> "हिसार"
                                else -> "इंदौर"
                            }
                        },
                        label = {
                            Text(
                                text = state,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalMaroon,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // District Input & Suggestions
            Text(
                text = "2. जिला दर्ज करें अथवा सुझाव चुनें:",
                color = TextDarkBrown,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                districtSuggestions.forEach { dist ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (districtInput == dist) SoftGoldCream else WarmSandSurface,
                        border = BorderStroke(1.dp, if (districtInput == dist) SaffronPrimary else HeritageGold.copy(alpha = 0.6f)),
                        modifier = Modifier.clickable { districtInput = dist }
                    ) {
                        Text(
                            text = dist,
                            color = if (districtInput == dist) DeepSaffron else TextDarkBrown,
                            fontWeight = if (districtInput == dist) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = districtInput,
                onValueChange = { districtInput = it },
                label = { Text("जिला (District Name)", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.6f)
                )
            )

            // Name and Phone Input
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inchargeName,
                    onValueChange = { inchargeName = it },
                    label = { Text("पदाधिकारी नाम", fontSize = 12.sp) },
                    placeholder = { Text("उदा. कुंवर विक्रम सिंह") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold.copy(alpha = 0.6f)
                    )
                )
                OutlinedTextField(
                    value = inchargePhone,
                    onValueChange = { inchargePhone = it.filter { c -> c.isDigit() || c == '+' }.take(13) },
                    label = { Text("मोबाइल नंबर (10 अंक)", fontSize = 12.sp) },
                    placeholder = { Text("पंजीकृत मोबाइल नंबर दर्ज करें") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold.copy(alpha = 0.6f)
                    )
                )
            }

            // Role Level Chips
            Text(
                text = "3. एडमिन स्तर (Role Level):",
                color = TextDarkBrown,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedRole == AdminRole.DISTRICT_ADMIN,
                    onClick = { selectedRole = AdminRole.DISTRICT_ADMIN },
                    label = { Text("📍 जिला एडमिन (District Admin)", fontSize = 11.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SaffronPrimary,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedRole == AdminRole.STATE_ADMIN,
                    onClick = { selectedRole = AdminRole.STATE_ADMIN },
                    label = { Text("🏛️ प्रदेश एडमिन (State Admin)", fontSize = 11.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalMaroon,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            // Assign Button
            val assignContext = LocalContext.current
            Button(
                onClick = {
                    val cleanName = inchargeName.trim()
                    val cleanPhone = inchargePhone.trim()
                    if (cleanName.isBlank() || cleanPhone.length < 10) {
                        Toast.makeText(assignContext, "कृपया प्रभारी का पूरा नाम व मान्य 10 अंकों का मोबाइल नंबर दर्ज करें।", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    samajViewModel.adminAssignSubAdminCoordinator(
                        leaderNameHindi = cleanName,
                        mobileNumber = cleanPhone,
                        stateHindi = selectedState,
                        districtHindi = if (selectedRole == AdminRole.STATE_ADMIN) "समस्त जिले ($selectedState)" else districtInput.ifBlank { "समस्त जिले" },
                        roleTitleHindi = if (selectedRole == AdminRole.STATE_ADMIN) "प्रदेश अध्यक्ष एवं स्टेट एडमिन" else "जिला एडमिन एवं संयोजक",
                        canVerifyMemberKyc = true,
                        canModerateUgcPosts = true,
                        canApproveBloodSos = true,
                        canSendDistrictAlerts = true,
                        adminRole = selectedRole
                    )
                    inchargeName = ""
                    inchargePhone = ""
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("admin_assign_subadmin_button"),
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "एडमिन बनाएं / अधिकार दें (Assign Rights)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            // Compact List of Currently Assigned Incharges
            HorizontalDivider(color = HeritageGold.copy(alpha = 0.35f))

            Text(
                text = "वर्तमान नियुक्त पदाधिकारी एवं प्रभारी (${uiState.subAdminCoordinators.size}):",
                color = RoyalMaroon,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp
            )

            if (uiState.subAdminCoordinators.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = WarmSandSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "कोई उप-एडमिन अभी नियुक्त नहीं है। ऊपर दिए गए फॉर्म से नया एडमिन नियुक्त करें।",
                        color = TextMutedBrown,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.subAdminCoordinators.forEach { coord ->
                        _SubAdminCoordinatorRow(
                            record = coord,
                            onRevoke = { samajViewModel.adminRevokeSubAdminCoordinator(coord.id) }
                        )
                    }
                }
            }

            // ================================================================
            // STATE ADMIN & DISTRICT ADMIN REGIONAL GROUP MANAGER (AUTO-JOIN)
            // ================================================================
            HorizontalDivider(color = HeritageGold.copy(alpha = 0.45f))

            var groupTitleInput by remember { mutableStateOf("") }
            var groupSubtitleInput by remember { mutableStateOf("") }
            val liveRegionalGroups = uiState.chatRooms.filter {
                it.type == com.example.model.ChatRoomType.REGIONAL_GROUP
            }

            Text(
                text = "💬 राज्य एवं ज़िला समाज ग्रुप प्रबंधन (Auto-Join & Group Call):",
                color = RoyalMaroon,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp
            )
            Text(
                text = "प्रदेश एडमिन या ज़िला एडमिन यहाँ से अपने क्षेत्र का ग्रुप बना सकते हैं। प्रोफाइल में उसी राज्य/ज़िले वाले सभी सदस्य स्वतः जुड़ जाएंगे।",
                color = TextMutedBrown,
                fontSize = 11.sp
            )

            OutlinedTextField(
                value = groupTitleInput,
                onValueChange = { groupTitleInput = it },
                label = { Text("ग्रुप का नाम (वैकल्पिक)", fontSize = 12.sp) },
                placeholder = {
                    Text(
                        if (selectedRole == AdminRole.STATE_ADMIN) "उदा. $selectedState प्रदेश ओड राजपूत समाज"
                        else "उदा. ${districtInput.ifBlank { "ज़िला" }} ज़िला ओड राजपूत समाज"
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.6f)
                )
            )

            OutlinedTextField(
                value = groupSubtitleInput,
                onValueChange = { groupSubtitleInput = it },
                label = { Text("ग्रुप विवरण / नियम (वैकल्पिक)", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.6f)
                )
            )

            Button(
                onClick = {
                    val scopeType = if (selectedRole == AdminRole.STATE_ADMIN) "STATE" else "DISTRICT"
                    if (scopeType == "DISTRICT" && districtInput.isBlank()) {
                        Toast.makeText(assignContext, "कृपया ज़िला नाम दर्ज करें।", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    samajViewModel.createRegionalCommunityGroup(
                        scopeType = scopeType,
                        stateName = selectedState,
                        districtName = districtInput,
                        title = groupTitleInput,
                        subtitle = groupSubtitleInput
                    )
                    groupTitleInput = ""
                    groupSubtitleInput = ""
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("admin_create_regional_group_button"),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Groups,
                    contentDescription = null,
                    tint = BrightGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (selectedRole == AdminRole.STATE_ADMIN) {
                        "🏛️ $selectedState राज्य ग्रुप बनाएं"
                    } else {
                        "📍 ${districtInput.ifBlank { "ज़िला" }} ज़िला ग्रुप बनाएं"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color.White
                )
            }

            if (liveRegionalGroups.isNotEmpty()) {
                Text(
                    text = "सक्रिय क्षेत्रीय समाज ग्रुप (${liveRegionalGroups.size}):",
                    color = TextDarkBrown,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    liveRegionalGroups.forEach { grp ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = WarmSandSurface,
                            border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = grp.title,
                                        color = RoyalMaroon,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${grp.regionBadge} • ${grp.memberCount.coerceAtLeast(1)} सदस्य",
                                        color = TextMutedBrown,
                                        fontSize = 11.sp
                                    )
                                }
                                IconButton(
                                    onClick = { samajViewModel.deleteRegionalCommunityGroup(grp.chatId) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "ग्रुप हटाएं",
                                        tint = Color(0xFFC62828),
                                        modifier = Modifier.size(18.dp)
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

@Composable
private fun _SubAdminCoordinatorRow(
    record: SubAdminCoordinatorRecord,
    onRevoke: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = WarmSandSurface,
        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (record.adminRole == AdminRole.STATE_ADMIN) RoyalMaroon else SaffronPrimary
                    ) {
                        Text(
                            text = if (record.adminRole == AdminRole.STATE_ADMIN) "🏛️ स्टेट" else "📍 जिला",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = record.leaderNameHindi,
                        color = TextDarkBrown,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${record.districtHindi}, ${record.stateHindi} • 📞 ${record.mobileNumber}",
                    color = TextMutedBrown,
                    fontSize = 11.sp
                )
                Text(
                    text = "अधिकार: KYC ✓ | UGC मॉडरेशन ✓ | आपातकालीन SOS ✓",
                    color = EmeraldVerified,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = onRevoke,
                border = BorderStroke(1.dp, AlertCrimson),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Revoke",
                    tint = AlertCrimson,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "हटाएं",
                    color = AlertCrimson,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ============================================================================
// 2. 💰 दान व बैंक खाता प्रबंधन (DONATION & BANK ACCOUNTS)
// ============================================================================
@Composable
fun AdminDonationAndBankAccountCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val cfg = uiState.trustBankConfig
    var bankName by remember(cfg.bankName) { mutableStateOf(cfg.bankName) }
    var accNumber by remember(cfg.accountNumber) { mutableStateOf(cfg.accountNumber) }
    var ifscCode by remember(cfg.ifscCode) { mutableStateOf(cfg.ifscCode) }
    var upiId by remember(cfg.officialUpiId) { mutableStateOf(cfg.officialUpiId) }
    var trustName by remember(cfg.trustNameHindi) { mutableStateOf(cfg.trustNameHindi) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.2.dp, HeritageGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_card_bank_accounts")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = SoftGoldCream,
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = null,
                            tint = DeepSaffron,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "💰 दान व बैंक खाता प्रबंधन (Donation & Bank Accounts)",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    )
                    Text(
                        text = "समाज विकास, मंदिर निर्माण एवं दान हेतु आधिकारिक बैंक व UPI विवरण",
                        color = TextMutedBrown,
                        fontSize = 11.sp
                    )
                }
            }

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.35f))

            // Current Active Account Chip Display
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SoftGoldCream,
                border = BorderStroke(1.dp, HeritageGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = null,
                        tint = DeepSaffron,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "सक्रिय UPI ID: ${cfg.officialUpiId}",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "A/C: ${cfg.accountNumber} • IFSC: ${cfg.ifscCode} (${cfg.bankName})",
                            color = TextDarkBrown,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Input Fields
            OutlinedTextField(
                value = trustName,
                onValueChange = { trustName = it },
                label = { Text("ट्रस्ट / मंदिर का नाम", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.6f)
                )
            )

            OutlinedTextField(
                value = bankName,
                onValueChange = { bankName = it },
                label = { Text("बैंक का नाम (Bank Name)", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.6f)
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = accNumber,
                    onValueChange = { accNumber = it },
                    label = { Text("खाता संख्या (A/C No)", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1.2f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold.copy(alpha = 0.6f)
                    )
                )
                OutlinedTextField(
                    value = ifscCode,
                    onValueChange = { ifscCode = it },
                    label = { Text("IFSC कोड", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(0.8f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold.copy(alpha = 0.6f)
                    )
                )
            }

            OutlinedTextField(
                value = upiId,
                onValueChange = { upiId = it },
                label = { Text("आधिकारिक UPI ID (जैसे: oadsamaj@sbi)", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.6f)
                )
            )

            // Save Button
            Button(
                onClick = {
                    samajViewModel.adminUpdateTrustBankAccount(
                        trustNameHindi = trustName,
                        bankName = bankName,
                        accountHolderName = cfg.accountHolderName,
                        accountNumber = accNumber,
                        ifscCode = ifscCode,
                        officialUpiId = upiId,
                        qrCodeTitleLabel = cfg.qrCodeTitleLabel,
                        qrCodeThemeStyle = cfg.qrCodeThemeStyle
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("admin_save_bank_info_button"),
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "खाता जानकारी अपडेट करें (Save Bank Details)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// ============================================================================
// 3. 📢 लिंक वाला ऐप-ओपन पॉपअप बैनर (ACTIONABLE POPUP BANNER)
// ============================================================================
// SHARED AUTO-FIT HD IMAGE / VIDEO PREVIEW FOR POPUP BANNER (NO CROPPING)
// ============================================================================
@Composable
internal fun PopupBannerAutoFitMediaBox(
    mediaUrl: String,
    mediaType: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    maxHeightDp: Int = 420,
    autoPlayVideo: Boolean = true,
    fallbackDrawableRes: Int? = null,
    onMediaClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val cleanUrl = mediaUrl.trim()
    val isVideo = mediaType.equals("video", ignoreCase = true) ||
        cleanUrl.lowercase().let { lower ->
            lower.contains(".mp4") || lower.contains(".webm") || lower.contains(".mov") ||
                lower.contains(".m4v") || lower.contains(".3gp") || lower.contains("/video/") ||
                lower.contains("%2fvideo%2f")
        }

    if (isVideo && cleanUrl.isNotBlank()) {
        var videoAspectRatio by remember(cleanUrl) { mutableStateOf(16f / 9f) }
        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            val safeRatio = videoAspectRatio.coerceIn(0.45f, 2.5f)
            val naturalHeight = maxWidth / safeRatio
            val boxHeight = naturalHeight.coerceIn(160.dp, maxHeightDp.dp)
            com.example.ui.components.InAppVideoPlayerBox(
                videoUrl = cleanUrl,
                autoPlay = autoPlayVideo,
                loop = true,
                showControls = true,
                resizeModeFit = true,
                onVideoAspectRatioChanged = { ratio ->
                    if (ratio.isFinite() && ratio > 0.2f && ratio < 5f) {
                        videoAspectRatio = ratio
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(boxHeight)
            )
        }
    } else if (cleanUrl.isNotBlank() || fallbackDrawableRes != null) {
        val imageRequest = remember(cleanUrl, fallbackDrawableRes) {
            val dataModel: Any = if (cleanUrl.isNotBlank()) {
                com.example.ui.components.toCoilImageModel(cleanUrl)
            } else {
                fallbackDrawableRes ?: com.example.R.drawable.img_maa_jasma_shrine
            }
            coil.request.ImageRequest.Builder(context.applicationContext)
                .data(dataModel)
                .size(1440, 1440)
                .precision(coil.size.Precision.INEXACT)
                .scale(coil.size.Scale.FIT)
                .allowRgb565(false)
                .bitmapConfig(android.graphics.Bitmap.Config.ARGB_8888)
                .crossfade(true)
                .apply {
                    if (fallbackDrawableRes != null) {
                        placeholder(fallbackDrawableRes)
                        error(fallbackDrawableRes)
                    }
                }
                .build()
        }
        Box(
            modifier = modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(WarmSandSurface)
                .let { base ->
                    if (onMediaClick != null) base.clickable(onClick = onMediaClick) else base
                },
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = imageRequest,
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .heightIn(max = maxHeightDp.dp)
            )
        }
    }
}

@Composable
fun AdminAppOpenActionableBannerCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val context = LocalContext.current
    val cfg = uiState.popupBannerConfig

    var isEnabled by remember(cfg.isEnabled) { mutableStateOf(cfg.isEnabled) }
    var bannerTitle by remember(cfg.titleHindi) { mutableStateOf(cfg.titleHindi) }
    var bannerMediaUrl by remember(cfg.effectiveMediaUrl) { mutableStateOf(cfg.effectiveMediaUrl) }
    var bannerMediaType by remember(cfg.bannerMediaType) {
        mutableStateOf(if (cfg.isVideoBanner) "video" else "image")
    }
    var destinationUrl by remember(cfg.effectiveDestinationUrl) {
        mutableStateOf(cfg.effectiveDestinationUrl.ifBlank { "https://www.instagram.com/oadrajputsamaj" })
    }
    var bannerDesc by remember(cfg.descriptionHindi) { mutableStateOf(cfg.descriptionHindi) }
    var actionLabel by remember(cfg.actionButtonTextHindi) { mutableStateOf(cfg.actionButtonTextHindi) }

    val isUploading = uiState.isUploadingPopupBanner
    val uploadProgress = uiState.popupBannerUploadProgress
    val uploadError = uiState.popupBannerUploadError

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.2.dp, HeritageGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_card_popup_banner")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header with ON/OFF Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SoftGoldCream,
                        border = BorderStroke(1.dp, HeritageGold),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = null,
                                tint = DeepSaffron,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "📢 ऐप-ओपन पॉपअप बैनर (HD Image / Video)",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = "ऐप खुलते ही दिखने वाली HD फोटो या वीडियो घोषणा",
                            color = TextMutedBrown,
                            fontSize = 11.sp
                        )
                    }
                }

                // Banner Toggle Switch
                Switch(
                    checked = isEnabled,
                    onCheckedChange = { newState ->
                        isEnabled = newState
                        samajViewModel.togglePopupBannerEnabled(newState)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = BrightGold,
                        checkedTrackColor = RoyalMaroon
                    ),
                    modifier = Modifier.testTag("admin_popup_banner_switch")
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isEnabled) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                border = BorderStroke(1.dp, if (isEnabled) EmeraldVerified else AlertCrimson),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isEnabled) "🟢 स्थिति: पॉपअप बैनर सक्रिय (ON) है" else "🔴 स्थिति: पॉपअप बैनर बंद (OFF) है",
                        color = if (isEnabled) EmeraldVerified else AlertCrimson,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    )
                    Text(
                        text = if (bannerMediaType == "video") "🎬 वीडियो" else "🖼️ HD इमेज",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp
                    )
                }
            }

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.35f))

            // Dual Zero-Permission Gallery Pickers: HD Image & Video
            val bannerPhotoPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                if (uri != null) {
                    samajViewModel.clearPopupBannerUploadError()
                    bannerMediaUrl = uri.toString()
                    bannerMediaType = "image"
                }
            }

            val bannerVideoPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                if (uri != null) {
                    samajViewModel.clearPopupBannerUploadError()
                    bannerMediaUrl = uri.toString()
                    bannerMediaType = "video"
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        bannerPhotoPicker.launch(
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
                        .testTag("admin_popup_pick_gallery_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        tint = BrightGold,
                        modifier = Modifier.size(18.dp)
                    )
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
                        bannerVideoPicker.launch(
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
                        .testTag("admin_popup_pick_video_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.VideoLibrary,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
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

            // Live Auto-Fit HD Preview (No Crop!)
            val showMediaPreview = bannerMediaType == "video" && bannerMediaUrl.isNotBlank() ||
                com.example.ui.components.isRenderableMediaUrl(bannerMediaUrl)
            if (showMediaPreview) {
                PopupBannerAutoFitMediaBox(
                    mediaUrl = bannerMediaUrl,
                    mediaType = bannerMediaType,
                    contentDescription = "पॉपअप बैनर पूर्वावलोकन",
                    maxHeightDp = 420,
                    autoPlayVideo = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.4.dp, HeritageGold, RoundedCornerShape(12.dp))
                )
            }

            // Upload Progress Bar
            if (isUploading) {
                val pct = (uploadProgress * 100f).toInt().coerceIn(0, 100)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SoftGoldCream,
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_popup_upload_progress_card")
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
                                text = if (bannerMediaType == "video") {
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
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFFEBEE),
                    border = BorderStroke(1.dp, AlertCrimson),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "⚠️ $uploadError",
                            color = AlertCrimson,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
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

            // Input Fields
            OutlinedTextField(
                value = bannerTitle,
                onValueChange = { bannerTitle = it },
                label = { Text("बैनर शीर्षक (Banner Title)", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.6f)
                )
            )

            val isUploadedBannerMedia = com.example.ui.components.MediaTextSanitizer.isDataUri(bannerMediaUrl) ||
                com.example.ui.components.MediaTextSanitizer.containsRawBase64OrDataUri(bannerMediaUrl) ||
                bannerMediaUrl.startsWith("content://", ignoreCase = true) ||
                bannerMediaUrl.startsWith("file://", ignoreCase = true)

            if (isUploadedBannerMedia) {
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
                                text = if (bannerMediaType == "video") {
                                    "गैलरी से वीडियो संलग्न है (Save दबाने पर अपलोड होगा)"
                                } else {
                                    "गैलरी से HD इमेज संलग्न है (Save दबाने पर अपलोड होगी)"
                                },
                                color = com.example.ui.theme.PrivacyGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        androidx.compose.material3.TextButton(
                            onClick = {
                                bannerMediaUrl = ""
                                bannerMediaType = "image"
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
                    value = bannerMediaUrl,
                    onValueChange = { incoming ->
                        if (!com.example.ui.components.MediaTextSanitizer.containsRawBase64OrDataUri(incoming)) {
                            bannerMediaUrl = incoming
                            val lower = incoming.trim().lowercase()
                            bannerMediaType = if (
                                lower.contains(".mp4") || lower.contains(".webm") ||
                                lower.contains(".mov") || lower.contains(".m4v") || lower.contains(".3gp")
                            ) "video" else "image"
                        }
                    },
                    label = { Text("इमेज या वीडियो लिंक (Optional https:// URL)", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold.copy(alpha = 0.6f)
                    )
                )
            }

            OutlinedTextField(
                value = destinationUrl,
                onValueChange = { destinationUrl = it },
                label = { Text("सोशल मीडिया / रीडायरेक्ट लिंक (URL)", fontSize = 12.sp) },
                placeholder = { Text("जैसे: https://www.instagram.com/oadrajputsamaj") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.6f)
                )
            )

            OutlinedTextField(
                value = bannerDesc,
                onValueChange = { bannerDesc = it },
                label = { Text("बैनर विवरण (Description)", fontSize = 12.sp) },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.6f)
                )
            )

            OutlinedTextField(
                value = actionLabel,
                onValueChange = { actionLabel = it },
                label = { Text("बटन लेबल (Action Button Label)", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.6f)
                )
            )

            // Save Banner Details Button
            Button(
                onClick = {
                    samajViewModel.updatePopupBannerConfig(
                        enabled = isEnabled,
                        imageUrl = if (bannerMediaType == "video") "" else bannerMediaUrl,
                        titleHindi = bannerTitle,
                        descriptionHindi = bannerDesc,
                        actionLabelHindi = actionLabel,
                        actionUrl = destinationUrl,
                        destinationUrl = destinationUrl,
                        mediaType = bannerMediaType,
                        bannerMediaUrl = bannerMediaUrl
                    )
                },
                enabled = !isUploading,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("admin_save_popup_banner_button"),
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isUploading) "अपलोड हो रहा है..." else "पॉपअप बैनर सहेजें व लाइव करें (Save Banner)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            // Live Actionable Banner Preview (Auto-fit media + Clicking opens URL)
            HorizontalDivider(color = HeritageGold.copy(alpha = 0.35f))

            Text(
                text = "लाइव प्रिव्यू (ऑटो-फिट बिना क्रॉप, क्लिक करने पर लिंक खुलेगा):",
                color = RoyalMaroon,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = WarmSandSurface,
                border = BorderStroke(1.5.dp, if (isEnabled) SaffronPrimary else Color.Gray),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val finalUrl = destinationUrl.ifBlank { "https://www.instagram.com/oadrajputsamaj" }
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl))
                            context.startActivity(intent)
                        } catch (_: Exception) {}
                    }
                    .testTag("admin_banner_live_preview_card")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (showMediaPreview) {
                        PopupBannerAutoFitMediaBox(
                            mediaUrl = bannerMediaUrl,
                            mediaType = bannerMediaType,
                            contentDescription = bannerTitle.ifBlank { "पॉपअप बैनर लाइव प्रिव्यू" },
                            maxHeightDp = 420,
                            autoPlayVideo = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                        )
                    }
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = bannerTitle.ifBlank { "॥ समाज विशेष घोषणा ॥" },
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = SaffronPrimary
                            ) {
                                Text(
                                    text = if (bannerMediaType == "video") "वीडियो प्रिव्यू" else "पॉपअप प्रिव्यू",
                                    color = Color.White,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = bannerDesc.ifBlank { "अखिल भारतीय ओड राजपूत समाज नवीनतम सूचना।" },
                            color = TextDarkBrown,
                            fontSize = 11.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Button(
                            onClick = {
                                val finalUrl = destinationUrl.ifBlank { "https://www.instagram.com/oadrajputsamaj" }
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl))
                                    context.startActivity(intent)
                                } catch (_: Exception) {}
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.OpenInBrowser,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${actionLabel.ifBlank { "अधिक जानकारी देखें" }} ↗ ($destinationUrl)",
                                color = BrightGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// 4. ⚙️ 6 कोर सिस्टम्स (CORE ENTERPRISE CONTROLS)
// ============================================================================
@Composable
fun AdminCoreEnterpriseControlsCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val maintCfg = uiState.maintenanceConfig
    val verCfg = uiState.versionControlConfig

    var isMaintenanceOn by remember(maintCfg.isMaintenanceModeEnabled) {
        mutableStateOf(maintCfg.isMaintenanceModeEnabled)
    }
    var maintenanceNotice by remember(maintCfg.maintenanceNoticeHindi) {
        mutableStateOf(maintCfg.maintenanceNoticeHindi)
    }

    var minVersionCode by remember(verCfg.minimumSupportedVersionCode) {
        mutableStateOf(verCfg.minimumSupportedVersionCode.toString())
    }
    var latestVersionName by remember(verCfg.latestPlayStoreVersionName) {
        mutableStateOf(verCfg.latestPlayStoreVersionName)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.2.dp, HeritageGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_card_core_controls")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = SoftGoldCream,
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = DeepMaroon,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "⚙️ 6 कोर सिस्टम्स (Core Enterprise Controls)",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    )
                    Text(
                        text = "मेंटेनेंस मोड, फोर्स ऐप अपडेट, एवं सामग्री सुरक्षा नियंत्रण",
                        color = TextMutedBrown,
                        fontSize = 11.sp
                    )
                }
            }

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.35f))

            // A) MAINTENANCE MODE (App Kill-Switch)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isMaintenanceOn) Color(0xFFFFEBEE) else Color(0xFFF1F8E9),
                border = BorderStroke(1.2.dp, if (isMaintenanceOn) AlertCrimson else EmeraldVerified),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isMaintenanceOn) Icons.Default.Warning else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (isMaintenanceOn) AlertCrimson else EmeraldVerified,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = "⚠️ मेंटेनेंस मोड (Maintenance Mode)",
                                    color = if (isMaintenanceOn) AlertCrimson else EmeraldVerified,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = if (isMaintenanceOn) "🚨 सक्रिय: सामान्य उपयोगकर्ताओं के लिए ऐप लॉक है" else "✅ सामान्य: ऐप लाइव है एवं सभी उपयोग कर सकते हैं",
                                    color = TextDarkBrown,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Switch(
                            checked = isMaintenanceOn,
                            onCheckedChange = { newState ->
                                isMaintenanceOn = newState
                                samajViewModel.toggleMaintenanceMode(newState, maintenanceNotice)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = AlertCrimson
                            ),
                            modifier = Modifier.testTag("admin_maintenance_switch")
                        )
                    }

                    if (isMaintenanceOn) {
                        OutlinedTextField(
                            value = maintenanceNotice,
                            onValueChange = { maintenanceNotice = it },
                            label = { Text("मेंटेनेंस सूचना संदेश", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AlertCrimson,
                                unfocusedBorderColor = AlertCrimson.copy(alpha = 0.5f)
                            )
                        )
                        Button(
                            onClick = {
                                samajViewModel.toggleMaintenanceMode(true, maintenanceNotice)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("सूचना संदेश अपडेट करें", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                        }
                    }
                }
            }

            // B) APP FORCE UPDATE VERSION CONTROLLER
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = WarmSandSurface,
                border = BorderStroke(1.dp, HeritageGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SystemUpdate,
                            contentDescription = null,
                            tint = SaffronPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "📲 ऐप फोर्स अपडेट वर्जन नियंत्रण (Version Policy)",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Text(
                        text = "न्यूनतम आवश्यक वर्जन कोड से नीचे के सभी पुराने ऐप को अपडेट का निर्देश मिलेगा।",
                        color = TextMutedBrown,
                        fontSize = 11.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = minVersionCode,
                            onValueChange = { minVersionCode = it },
                            label = { Text("न्यूनतम कोड (Code)", fontSize = 11.sp) },
                            placeholder = { Text("उदा. 101") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                unfocusedBorderColor = HeritageGold.copy(alpha = 0.6f)
                            )
                        )

                        OutlinedTextField(
                            value = latestVersionName,
                            onValueChange = { latestVersionName = it },
                            label = { Text("प्ले स्टोर वर्जन", fontSize = 11.sp) },
                            placeholder = { Text("उदा. v2.5.0") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                unfocusedBorderColor = HeritageGold.copy(alpha = 0.6f)
                            )
                        )
                    }

                    Button(
                        onClick = {
                            val code = minVersionCode.toIntOrNull() ?: 100
                            samajViewModel.updateVersionPolicy(
                                minVersionCode = code,
                                latestVersionName = latestVersionName,
                                releaseNotesHindi = verCfg.releaseNotesHindi,
                                simulatedClientCode = uiState.simulatedClientVersionCode
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .testTag("admin_save_version_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = BrightGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ऐप फोर्स अपडेट वर्जन सहेजें (Save Policy)",
                            color = BrightGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // C) 🚨 रिपोर्ट किए गए कंटेंट (UGC QUEUE & MODERATION)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "🚨 रिपोर्ट किए गए कंटेंट (UGC Moderation Queue)",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (uiState.ugcModerationQueue.isNotEmpty()) AlertCrimson else EmeraldVerified
                    ) {
                        Text(
                            text = "${uiState.ugcModerationQueue.size} रिपोर्ट लंबित",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                if (uiState.ugcModerationQueue.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFE8F5E9),
                        border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldVerified,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "समीक्षा कतार पूर्णतः स्वच्छ है! कोई भी आपत्तिजनक रिपोर्ट लंबित नहीं है।",
                                color = EmeraldVerified,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.ugcModerationQueue.take(4).forEach { item ->
                            _UgcQueueItemModerationRow(
                                item = item,
                                onDismiss = { samajViewModel.adminDismissUgcReport(item.reportId) },
                                onDelete = { samajViewModel.adminDeleteReportedContent(item.reportId) },
                                onBanUser = { samajViewModel.adminBanReportedUser(item.reportId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun _UgcQueueItemModerationRow(
    item: UgcModerationQueueItem,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onBanUser: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = WarmSandSurface,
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
                    text = "${item.targetType}: ${item.authorName} (${item.authorLocation})",
                    color = AlertCrimson,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    text = item.reportedTimeHindi,
                    color = TextMutedBrown,
                    fontSize = 10.sp
                )
            }

            Text(
                text = "कारण: ${item.reasonHindi}",
                color = TextDarkBrown,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            )

            Text(
                text = "\"${item.contentPreviewHindi}\"",
                color = TextMutedBrown,
                fontSize = 10.5.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("समीक्षा रद्द ✓", fontSize = 10.sp)
                }

                Button(
                    onClick = onDelete,
                    colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("हटाएं 🗑️", fontSize = 10.sp, color = Color.White)
                }

                Button(
                    onClick = onBanUser,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("बैन करें 🚫", fontSize = 10.sp, color = BrightGold)
                }
            }
        }
    }
}

// ============================================================================
// 5. 💍 त्वरित वैवाहिक बायो-डाटा सत्यापन (QUICK MATRIMONY MODERATION)
// ============================================================================
@Composable
fun AdminQuickMatrimonyModerationCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val cfg = uiState.kundaliMilanConfig
    val pendingProfiles = uiState.matrimonyProfiles.filter {
        it.id !in cfg.approvedProfileIds && it.id !in cfg.rejectedProfileIds
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.2.dp, HeritageGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_card_quick_matrimony")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = RoyalMaroon,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "💍 वैवाहिक बायो-डाटा सत्यापन (Matrimony)",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (pendingProfiles.isNotEmpty()) SaffronPrimary else EmeraldVerified
                ) {
                    Text(
                        text = "${pendingProfiles.size} नए प्रोफाइल",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.35f))

            if (pendingProfiles.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFE8F5E9),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "✅ सभी वैवाहिक बायो-डाटा सत्यापित हैं। कोई नया प्रोफाइल लंबित नहीं है।",
                        color = EmeraldVerified,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            } else {
                pendingProfiles.take(3).forEach { profile ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = WarmSandSurface,
                        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${profile.fullName} (${profile.age} वर्ष • ${profile.heightText})",
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalMaroon,
                                    fontSize = 12.5.sp
                                )
                                Text(
                                    text = "${profile.district}, ${profile.state}",
                                    color = TextMutedBrown,
                                    fontSize = 11.sp
                                )
                            }
                            Text(
                                text = "स्वगोत्र: ${profile.gotraSelf} | ननिहाल: ${profile.gotraNanihal} • ${profile.education}",
                                color = TextDarkBrown,
                                fontSize = 11.sp
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { samajViewModel.adminApproveMatrimonyProfile(profile.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("स्वीकृत करें ✓", fontSize = 11.sp, color = Color.White)
                                }
                                OutlinedButton(
                                    onClick = { samajViewModel.adminRejectMatrimonyProfile(profile.id) },
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, AlertCrimson),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("अस्वीकृत ✕", fontSize = 11.sp, color = AlertCrimson)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminGenderChangeRequestsCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val requests = uiState.adminGenderChangeRequests
    val pendingCount = uiState.pendingGenderChangeRequestsCount

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.8.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_gender_change_requests_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "जेंडर बदलाव अनुरोध",
                        tint = RoyalMaroon,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "जेंडर बदलाव अनुरोध (Gender Change Requests)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                            color = RoyalMaroon
                        )
                        Text(
                            text = "सुपर एडमिन स्वीकृति पर सदस्य का जेंडर व बायो-डेटा स्वतः अपडेट होगा",
                            fontSize = 11.sp,
                            color = TextMutedBrown
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (pendingCount > 0) AlertCrimson.copy(alpha = 0.14f) else EmeraldVerified.copy(alpha = 0.14f),
                    border = BorderStroke(
                        1.dp,
                        if (pendingCount > 0) AlertCrimson else EmeraldVerified
                    )
                ) {
                    Text(
                        text = "$pendingCount लंबित",
                        color = if (pendingCount > 0) AlertCrimson else EmeraldVerified,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.5f))

            if (requests.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SoftGoldCream.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "अभी कोई जेंडर बदलाव अनुरोध प्राप्त नहीं हुआ है।",
                        fontSize = 12.5.sp,
                        color = TextMutedBrown,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    requests.forEach { req ->
                        _AdminGenderChangeRequestItemCard(
                            request = req,
                            resolvedRealPhone = uiState.adminUsersByUid[req.userId]
                                ?.publicPhoneIfAllowed
                                ?.takeIf { it.isNotBlank() }
                                ?: req.userPhone,
                            onApprove = {
                                samajViewModel.superAdminReviewGenderChangeRequest(
                                    request = req,
                                    approve = true
                                )
                            },
                            onReject = {
                                samajViewModel.superAdminReviewGenderChangeRequest(
                                    request = req,
                                    approve = false
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun _AdminGenderChangeRequestItemCard(
    request: GenderChangeRequest,
    resolvedRealPhone: String,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val statusColor = when (request.status) {
        GenderChangeRequestStatus.PENDING -> DeepSaffron
        GenderChangeRequestStatus.APPROVED -> EmeraldVerified
        GenderChangeRequestStatus.REJECTED -> AlertCrimson
    }
    val statusLabel = when (request.status) {
        GenderChangeRequestStatus.PENDING -> "⏳ लंबित (Pending)"
        GenderChangeRequestStatus.APPROVED -> "✅ स्वीकृत (Approved)"
        GenderChangeRequestStatus.REJECTED -> "❌ अस्वीकृत (Rejected)"
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = WarmSandSurface),
        border = BorderStroke(1.2.dp, HeritageGold.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_gender_req_card_${request.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = request.userName.ifBlank { "समाज सदस्य" },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        color = RoyalMaroon,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (request.userLocation.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = TextMutedBrown,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = request.userLocation,
                                fontSize = 11.sp,
                                color = TextMutedBrown,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (resolvedRealPhone.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "मोबाइल नंबर",
                                tint = EmeraldVerified,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "असली मोबाइल: $resolvedRealPhone",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldVerified
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = statusLabel,
                        color = statusColor,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Current Gender -> Requested Gender highlight bar
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CardPureWhite,
                border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "वर्तमान: ${request.currentGender.hindiLabel}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDarkBrown
                    )
                    Text(
                        text = "→",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SaffronPrimary
                    )
                    Text(
                        text = "नया: ${request.requestedGender.hindiLabel}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                }
            }

            Text(
                text = "कारण: ${request.reason}",
                fontSize = 12.sp,
                color = TextDarkBrown,
                lineHeight = 17.sp
            )

            if (request.status == GenderChangeRequestStatus.PENDING) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("approve_gender_req_${request.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "स्वीकृत करें",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "स्वीकृत करें",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onReject,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, AlertCrimson),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("reject_gender_req_${request.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "अस्वीकृत करें",
                            tint = AlertCrimson,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "अस्वीकृत करें",
                            color = AlertCrimson,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

