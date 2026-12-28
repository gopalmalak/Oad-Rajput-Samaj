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
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import com.example.ui.components.AppRuntimeConfigManager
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.FilterAltOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.model.AdminRole
import com.example.model.AreaType
import com.example.model.BrandCollabStatus
import com.example.model.DeletedAccountRecoveryRecord
import com.example.model.GenderChangeRequest
import com.example.model.GenderChangeRequestStatus
import com.example.model.LgdLocationRegistry
import com.example.model.MemberGender
import com.example.model.MonetizationApplication
import com.example.model.MonetizationConfig
import com.example.model.PayoutRequest
import com.example.model.PayoutRequestStatus
import com.example.model.ProfessionalPageProfile
import com.example.model.ReferralConfig
import com.example.model.ReferralMemberRecord
import com.example.model.ReferralPayoutRequest
import com.example.model.SamajMember
import com.example.model.SubAdminCoordinatorRecord
import com.example.model.SuspendedUserAppealRecord
import com.example.model.UgcModerationQueueItem
import com.example.model.formatInrAmount
import com.example.model.formatMetricCount
import com.example.model.formatWholeOrDecimalInr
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
        if (selectedSection != "MEMBERS") {
            selectedSection = "MEMBERS"
        } else {
            runCatching { onExitToUserApp() }
        }
    }

    Scaffold(
        topBar = {
            _AdminTopStickyBar(
                isRefreshing = uiState.isRefreshing,
                onRefresh = { runCatching { samajViewModel.forceRefreshAllData(context) } },
                onExitToUserApp = { runCatching { onExitToUserApp() } },
                onLogoutAdmin = { runCatching { onLogoutAdmin() } }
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
                val isSuperAdminViewer = uiState.isCurrentUserVerifiedSuperAdmin || uiState.adminRole == AdminRole.SUPER_ADMIN
                val sections = buildList {
                    add("MEMBERS" to "🔍 सदस्य (${uiState.allMembers.size})")
                    add("BLUE_TICK" to "✓ ब्लू टिक (${uiState.activeBlueTickMemberUids.size})")
                    add("GENDER_REQUESTS" to "🔒 जेंडर अनुरोध (${uiState.pendingGenderChangeRequestsCount})")
                    add("STATE_ADMIN" to "🏛️ प्रदेश एडमिन")
                    add("DISTRICT_ADMIN" to "📍 जिला एडमिन")
                    add("POPUP_BANNER" to "📢 पॉपअप बैनर")
                    add("DONATION_BANK" to "💰 दान व बैंक")
                    add("CORE_SYSTEMS" to "⚙️ 6 कोर सिस्टम")
                    add("MATRIMONY" to "💍 वैवाहिक")
                    if (isSuperAdminViewer) {
                        add("OFFICIAL_APP" to "👑 ऑफ़िशियल ऐप (@oadrajputsamajapp)")
                        val privacyPendingCount = uiState.privacyVerificationQueue.count {
                            it.deviceSpoofFlagged || it.femalePrivacyBlocked || !it.genderVerified || !it.samajVerified
                        }
                        add("FEMALE_PRIVACY" to "🛡️ महिला सुरक्षा व डिवाइस जांच ($privacyPendingCount)")
                        add("SUSPENDED_APPEALS" to "⛔ सस्पेंड व अपील संदेश (${uiState.suspendedUsersAndAppeals.size})")
                        add("DELETED_RECOVERY" to "🗑️ डिलीट खाते व रिकवरी (${uiState.deletedAccountsForRecovery.size})")
                        val unresolvedProdErrors = com.example.model.CrashMonitorHelper.countUnresolvedCurrentVersionErrors(
                            logs = uiState.appErrorLogs,
                            currentVersionCode = com.example.BuildConfig.VERSION_CODE
                        )
                        add("CRASH_MONITOR" to "🐞 क्रैश व बग ($unresolvedProdErrors)")
                    }
                    add("AD_CONTROL" to "📺 AdMob कंट्रोल")
                    add("CREATOR_MONETIZATION" to "💸 क्रिएटर मोनेटाइज़ेशन व पेआउट (${uiState.pendingMonetizationRequestsCount + uiState.pendingPayoutRequestsCount})")
                    add("REFERRAL_CONTROL" to "🎁 रेफ़र व टाइम कमाई नियंत्रण (${uiState.pendingReferralPayoutRequestsCount})")
                    add("REMOTE_UI" to "🎛️ रिमोट ऐप मैनेजर")
                    add("ANALYTICS" to "📊 हेल्थ व रेवेन्यू")
                }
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
                "OFFICIAL_APP" -> {
                    val runtimeConfig by AppRuntimeConfigManager.configFlow.collectAsState()
                    if (runtimeConfig.disableOfficialAppCard) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                            border = BorderStroke(1.dp, AlertCrimson),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "⛔ रिमोट किल-स्विच सक्रिय (Remote Kill-Switch Active)",
                                    color = AlertCrimson,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "सुपर एडमिन द्वारा 'disable_official_app_card' किल-स्विच चालू किया गया है। यह डैशबोर्ड अस्थायी रूप से बंद है।",
                                    color = TextDarkBrown,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    } else if (uiState.isCurrentUserVerifiedSuperAdmin || uiState.adminRole == AdminRole.SUPER_ADMIN) {
                        AdminOfficialAppDashboardCard(
                            uiState = uiState,
                            samajViewModel = samajViewModel
                        )
                    } else {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                            border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "यह ऑफ़िशियल ऐप डैशबोर्ड केवल सत्यापित सुपर एडमिन के लिए उपलब्ध है।",
                                color = AlertCrimson,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
                "FEMALE_PRIVACY" -> {
                    if (uiState.isCurrentUserVerifiedSuperAdmin || uiState.adminRole == AdminRole.SUPER_ADMIN) {
                        AdminFemalePrivacyAndSpoofReviewCard(
                            uiState = uiState,
                            samajViewModel = samajViewModel
                        )
                    }
                }
                "SUSPENDED_APPEALS" -> {
                    if (uiState.isCurrentUserVerifiedSuperAdmin || uiState.adminRole == AdminRole.SUPER_ADMIN) {
                        AdminSuspendedAndAppealsCard(
                            uiState = uiState,
                            samajViewModel = samajViewModel
                        )
                    }
                }
                "DELETED_RECOVERY" -> {
                    if (uiState.isCurrentUserVerifiedSuperAdmin || uiState.adminRole == AdminRole.SUPER_ADMIN) {
                        AdminDeletedAccountsRecoveryCard(
                            uiState = uiState,
                            samajViewModel = samajViewModel
                        )
                    }
                }
                "CRASH_MONITOR" -> {
                    if (uiState.isCurrentUserVerifiedSuperAdmin || uiState.adminRole == AdminRole.SUPER_ADMIN) {
                        AdminCrashMonitorCard(
                            uiState = uiState,
                            samajViewModel = samajViewModel
                        )
                    }
                }
                "AD_CONTROL" -> {
                    AdminAdMobControlCard(
                        uiState = uiState,
                        samajViewModel = samajViewModel
                    )
                }
                "CREATOR_MONETIZATION" -> {
                    AdminCreatorMonetizationAndPayoutsCard(
                        uiState = uiState,
                        samajViewModel = samajViewModel
                    )
                }
                "REFERRAL_CONTROL" -> {
                    AdminReferAndEarnControlCard(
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
                else -> {
                    AdminGeographicalDirectoryConsoleCard(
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
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminGeographicalDirectoryConsoleCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val context = LocalContext.current
    val isSuperAdminViewer = uiState.isCurrentUserVerifiedSuperAdmin || uiState.adminRole == AdminRole.SUPER_ADMIN

    var searchQuery by remember { mutableStateOf("") }
    var memberToSuspend by remember { mutableStateOf<SamajMember?>(null) }
    var suspendReasonInput by remember { mutableStateOf("") }
    var suspendReasonError by remember { mutableStateOf(false) }
    var memberToSoftDelete by remember { mutableStateOf<SamajMember?>(null) }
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
                            isSuperAdminViewer = isSuperAdminViewer && member.uid != SamajViewModel.AUTHORIZED_SUPER_ADMIN_UID,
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
                            },
                            onSuspendAccount = {
                                memberToSuspend = member
                                suspendReasonInput = ""
                                suspendReasonError = false
                            },
                            onSoftDeleteAccount = {
                                memberToSoftDelete = member
                            }
                        )
                    }
                }
            }
        }
    }

    val suspendTarget = memberToSuspend
    if (suspendTarget != null) {
        val quickReasons = listOf(
            "नियमों का उल्लंघन (Rules Violation)",
            "गलत या फ़र्ज़ी जानकारी (Fake Details)",
            "अनुचित संदेश / अभद्र व्यवहार (Misconduct)",
            "संदिग्ध गतिविधि (Suspicious Activity)"
        )
        AlertDialog(
            onDismissRequest = { memberToSuspend = null },
            containerColor = CardPureWhite,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = "⛔ खाता सस्पेंड करें (Suspend Account)",
                    color = RoyalMaroon,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "सदस्य: ${suspendTarget.fullName.ifBlank { suspendTarget.uid }}\nसस्पेंड करने का स्पष्ट कारण दर्ज करें — यह कारण यूज़र को स्क्रीन पर दिखाई देगा।",
                        color = TextDarkBrown,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickReasons.forEach { preset ->
                            FilterChip(
                                selected = suspendReasonInput == preset,
                                onClick = {
                                    suspendReasonInput = preset
                                    suspendReasonError = false
                                },
                                label = { Text(preset, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AlertCrimson.copy(alpha = 0.14f),
                                    selectedLabelColor = AlertCrimson
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = suspendReasonInput,
                        onValueChange = {
                            if (it.length <= 500) {
                                suspendReasonInput = it
                                suspendReasonError = false
                            }
                        },
                        label = { Text("सस्पेंड करने का कारण (अनिवार्य) *", fontSize = 12.sp) },
                        placeholder = { Text("जैसे: नियमों का उल्लंघन, फ़र्ज़ी प्रोफ़ाइल विवरण...", fontSize = 12.sp) },
                        isError = suspendReasonError,
                        supportingText = if (suspendReasonError) {
                            { Text("कृपया सस्पेंड करने का कारण लिखें।", color = AlertCrimson, fontSize = 11.sp) }
                        } else null,
                        minLines = 2,
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AlertCrimson,
                            unfocusedBorderColor = HeritageGold,
                            cursorColor = RoyalMaroon
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_suspend_reason_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = suspendReasonInput.trim()
                        if (trimmed.isBlank()) {
                            suspendReasonError = true
                            return@Button
                        }
                        samajViewModel.adminSuspendMemberAccount(suspendTarget.uid, trimmed)
                        Toast.makeText(context, "खाता सस्पेंड कर दिया गया है।", Toast.LENGTH_SHORT).show()
                        memberToSuspend = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_confirm_suspend_btn")
                ) {
                    Text("सस्पेंड करें", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { memberToSuspend = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("रद्द करें", color = TextMutedBrown, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    val deleteTarget = memberToSoftDelete
    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { memberToSoftDelete = null },
            containerColor = CardPureWhite,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = "🗑️ खाता डिलीट करें (Soft Delete)",
                    color = AlertCrimson,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            },
            text = {
                Text(
                    text = "क्या आप \"${deleteTarget.fullName.ifBlank { deleteTarget.uid }}\" का खाता हटाना चाहते हैं?\n\nयह खाता डायरेक्टरी व फ़ीड से छिप जाएगा और यूज़र लॉक हो जाएगा, लेकिन प्रोफ़ाइल, वॉलेट और सत्यापन डेटा सुरक्षित रहेगा। आप इसे 'डिलीट खाते व रिकवरी' टैब से कभी भी खोजकर रिकवर कर सकते हैं।",
                    color = TextDarkBrown,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        samajViewModel.adminSoftDeleteMemberAccount(deleteTarget.uid)
                        Toast.makeText(context, "खाता सॉफ्ट-डिलीट हो गया। आप इसे रिकवरी टैब से वापस ला सकते हैं।", Toast.LENGTH_SHORT).show()
                        memberToSoftDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_confirm_soft_delete_btn")
                ) {
                    Text("हाँ, डिलीट करें", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { memberToSoftDelete = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("रद्द करें", color = TextMutedBrown, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun _AdminMemberDirectoryResultCard(
    member: SamajMember,
    resolvedRealPhone: String,
    isBlocked: Boolean,
    isSuperAdminViewer: Boolean,
    onCallDirect: () -> Unit,
    onToggleVerifyShield: () -> Unit,
    onToggleBlock: () -> Unit,
    onSuspendAccount: () -> Unit,
    onSoftDeleteAccount: () -> Unit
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
                    val isMemberVerified = member.isVerifiedMember ||
                        member.verificationStatus.equals("VERIFIED", ignoreCase = true)
                    RoyalMemberAvatar(
                        initials = member.avatarInitials,
                        size = 44.dp,
                        isVerified = isMemberVerified,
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
                    val isBadgeVerified = member.isVerifiedMember ||
                        member.verificationStatus.equals("VERIFIED", ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isBadgeVerified) EmeraldVerified else Color(0xFFEF6C00)
                    ) {
                        Text(
                            text = if (isBadgeVerified) "सत्यापित ✓" else "असत्यापित",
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
                val isBtnVerified = member.isVerifiedMember ||
                    member.verificationStatus.equals("VERIFIED", ignoreCase = true)
                OutlinedButton(
                    onClick = onToggleVerifyShield,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (isBtnVerified) AlertCrimson else SaffronPrimary),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .height(34.dp)
                ) {
                    Text(
                        text = if (isBtnVerified) "असत्यापित करें" else "सत्यापित करें ✓",
                        color = if (isBtnVerified) AlertCrimson else SaffronPrimary,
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
                        .heightIn(min = 48.dp)
                ) {
                    Text(
                        text = if (isBlocked) "अनब्लॉक ✓" else "ब्लॉक 🚫",
                        color = if (isBlocked) EmeraldVerified else AlertCrimson,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (isSuperAdminViewer) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSuspendAccount,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD84315)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("admin_suspend_member_btn_${member.uid}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Block,
                            contentDescription = "Suspend Account",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "खाता सस्पेंड करें",
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = onSoftDeleteAccount,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.2.dp, AlertCrimson),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("admin_soft_delete_member_btn_${member.uid}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Soft Delete Account",
                            tint = AlertCrimson,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "खाता डिलीट करें",
                            color = AlertCrimson,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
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

// ============================================================================
// SUPER ADMIN CREATOR MONETIZATION, PROFIT & PAYOUT CONTROL PANEL
// ============================================================================

@Composable
fun AdminCreatorMonetizationAndPayoutsCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    LaunchedEffect(Unit) {
        samajViewModel.loadAdminMonetizationDashboard()
    }

    val config = uiState.creatorMonetizationConfig
    var isGlobalEnabled by remember(config.isGlobalMonetizationEnabled) {
        mutableStateOf(config.isGlobalMonetizationEnabled)
    }
    var payoutRateText by remember(config.payoutPer1000Views) {
        mutableStateOf(String.format(Locale.US, "%.2f", config.payoutPer1000Views))
    }
    var commissionPctText by remember(config.platformCommissionPercent) {
        mutableStateOf(String.format(Locale.US, "%.0f", config.platformCommissionPercent))
    }
    var followersTargetText by remember(config.followersTarget, config.updatedAtMillis) {
        mutableStateOf(config.followersTarget.coerceAtLeast(1).toString())
    }
    var validViewsTargetText by remember(config.validReelViewsTarget, config.updatedAtMillis) {
        mutableStateOf(config.validReelViewsTarget.coerceAtLeast(1L).toString())
    }

    val parsedRate = payoutRateText.toDoubleOrNull()?.coerceIn(0.0, 100.0)
        ?: MonetizationConfig.DEFAULT_PAYOUT_PER_1000_VIEWS_INR
    val parsedCommission = commissionPctText.toDoubleOrNull()?.coerceIn(0.0, 90.0)
        ?: MonetizationConfig.ADMIN_BRAND_COMMISSION_PERCENT
    val parsedFollowersTarget = followersTargetText.toIntOrNull()?.coerceIn(1, 10_000_000)
        ?: config.followersTarget.coerceAtLeast(1)
    val parsedValidViewsTarget = validViewsTargetText.toLongOrNull()?.coerceIn(1L, 100_000_000L)
        ?: config.validReelViewsTarget.coerceAtLeast(1L)
    val estimatedProfitMargin = (((MonetizationConfig.ESTIMATED_ADMOB_ECPM_INR - parsedRate) / MonetizationConfig.ESTIMATED_ADMOB_ECPM_INR) * 100.0)
        .toInt()
        .coerceIn(0, 100)

    val monetizationRequests = uiState.adminMonetizationRequests
    val payoutRequests = uiState.adminPayoutRequests
    val brandOffers = uiState.brandCollabOffers
    val totalAdminCommissionPipeline = brandOffers.sumOf { it.effectiveAdminCommissionInr }
    val openOffersCount = brandOffers.count { it.resolvedStatus == BrandCollabStatus.OPEN }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_creator_monetization_panel"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. PROFIT & GLOBAL MONETIZATION CONFIG CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.3.dp, HeritageGold),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(RoyalMaroon),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = "क्रिएटर मोनेटाइज़ेशन व पेआउट",
                                tint = BrightGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "क्रिएटर मोनेटाइज़ेशन व पेआउट",
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Creator Monetization & Profit Controls",
                                color = TextMutedBrown,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Surface(
                        color = if (isGlobalEnabled) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(50.dp),
                        border = BorderStroke(1.dp, if (isGlobalEnabled) EmeraldVerified else AlertCrimson)
                    ) {
                        Text(
                            text = if (isGlobalEnabled) "ON" else "OFF",
                            color = if (isGlobalEnabled) EmeraldVerified else AlertCrimson,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Global Monetization ON/OFF Switch
                Surface(
                    color = SoftGoldCream,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ग्लोबल क्रिएटर मोनेटाइज़ेशन",
                                color = RoyalMaroon,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = if (isGlobalEnabled) "चालू: स्वीकृत क्रिएटर्स को प्रति 1,000 वैध व्यूज़ भुगतान जारी" else "बंद: सभी नए व्यूज़ पर कमाई अस्थायी रूप से रोकी गई",
                                color = TextMutedBrown,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = isGlobalEnabled,
                            onCheckedChange = { isGlobalEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldVerified,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = AlertCrimson.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.testTag("admin_global_monetization_switch")
                        )
                    }
                }

                // Rate Inputs Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = payoutRateText,
                        onValueChange = { payoutRateText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(8) },
                        label = { Text("₹ / 1,000 वैध व्यूज़", fontSize = 11.5.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.CurrencyRupee,
                                contentDescription = null,
                                tint = RoyalMaroon,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_payout_rate_input")
                    )
                    OutlinedTextField(
                        value = commissionPctText,
                        onValueChange = { commissionPctText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                        label = { Text("ब्रांड कमीशन (%)", fontSize = 11.5.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_brand_commission_input")
                    )
                }

                // Monetization Eligibility Targets Row (Followers & Valid Reel Views)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = followersTargetText,
                        onValueChange = { followersTargetText = it.filter { ch -> ch.isDigit() }.take(8) },
                        label = { Text("फ़ॉलोअर्स लक्ष्य (Followers)", fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = null,
                                tint = RoyalMaroon,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_followers_target_input")
                    )
                    OutlinedTextField(
                        value = validViewsTargetText,
                        onValueChange = { validViewsTargetText = it.filter { ch -> ch.isDigit() }.take(9) },
                        label = { Text("वैध रील व्यूज़ लक्ष्य", fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = null,
                                tint = RoyalMaroon,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_valid_views_target_input")
                    )
                }

                // Admin Profit Margin Preview
                Surface(
                    color = Color(0xFFE8F5E9),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "📊 अनुमानित एडमिन मुनाफ़ा: ~$estimatedProfitMargin% (eCPM ₹10.00 पर)",
                            color = EmeraldVerified,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "क्रिएटर भुगतान: ${formatInrAmount(parsedRate)} / 1,000 व्यूज़ • ब्रांड कोलैब: ${parsedCommission.toInt()}% एडमिन / ${(100 - parsedCommission).toInt().coerceAtLeast(0)}% क्रिएटर",
                            color = TextDarkBrown,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "🎯 पात्रता लक्ष्य: ${formatMetricCount(parsedFollowersTarget.toLong())} फ़ॉलोअर्स व ${formatMetricCount(parsedValidViewsTarget)} वैध रील व्यूज़",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    }
                }

                Button(
                    onClick = {
                        samajViewModel.saveAdminMonetizationConfig(
                            isGlobalEnabled = isGlobalEnabled,
                            payoutPer1000Views = parsedRate,
                            platformCommissionPercent = parsedCommission,
                            followersTarget = parsedFollowersTarget,
                            validReelViewsTarget = parsedValidViewsTarget
                        )
                    },
                    enabled = !uiState.isSavingMonetizationConfig,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("admin_save_monetization_config_button")
                ) {
                    if (uiState.isSavingMonetizationConfig) {
                        CircularProgressIndicator(
                            color = BrightGold,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "सेटिंग सेव करें",
                            tint = BrightGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "मोनेटाइज़ेशन दरें व स्थिति सेव करें",
                            color = BrightGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // 2. BRAND COLLAB COMMISSION SUMMARY
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.dp, SaffronPrimary.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Storefront,
                    contentDescription = "ब्रांड कोलैब सारांश",
                    tint = DeepSaffron,
                    modifier = Modifier.size(28.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ब्रांड कोलैब कमीशन सारांश",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                    Text(
                        text = "कुल ऑफ़र: ${brandOffers.size} • खुले: $openOffersCount • अनुमानित एडमिन कमीशन (30%): ${formatInrAmount(totalAdminCommissionPipeline)}",
                        color = TextDarkBrown,
                        fontSize = 11.5.sp
                    )
                }
            }
        }

        // 3. PENDING & RECENT MONETIZATION APPLICATIONS
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_monetization_requests_card"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.2.dp, HeritageGold)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "मोनेटाइज़ेशन आवेदन (${uiState.pendingMonetizationRequestsCount} लंबित)",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    )
                    IconButton(
                        onClick = { samajViewModel.loadAdminMonetizationDashboard() },
                        modifier = Modifier.testTag("admin_monetization_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "रिफ्रेश करें",
                            tint = RoyalMaroon
                        )
                    }
                }

                if (monetizationRequests.isEmpty()) {
                    Text(
                        text = "अभी कोई क्रिएटर मोनेटाइज़ेशन आवेदन प्राप्त नहीं हुआ है।",
                        color = TextMutedBrown,
                        fontSize = 12.sp
                    )
                } else {
                    monetizationRequests.forEach { app ->
                        _AdminMonetizationRequestItem(
                            request = app,
                            onApprove = { samajViewModel.approveMonetizationRequest(app) },
                            onReject = { samajViewModel.rejectMonetizationRequest(app, "पात्रता जांच में अस्वीकृत") }
                        )
                    }
                }
            }
        }

        // 4. UPI WITHDRAWAL REQUESTS (PAYOUTS)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_payout_requests_card"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.2.dp, EmeraldVerified.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "UPI निकासी अनुरोध (${uiState.pendingPayoutRequestsCount} लंबित)",
                    color = RoyalMaroon,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp
                )

                if (payoutRequests.isEmpty()) {
                    Text(
                        text = "अभी कोई UPI निकासी अनुरोध लंबित नहीं है।",
                        color = TextMutedBrown,
                        fontSize = 12.sp
                    )
                } else {
                    payoutRequests.forEach { payout ->
                        _AdminPayoutRequestItem(
                            request = payout,
                            onMarkPaid = { utr -> samajViewModel.markPayoutRequestPaid(payout, utr) },
                            onReject = { samajViewModel.rejectPayoutRequest(payout, "UPI विवरण अमान्य या जांच में अस्वीकृत") }
                        )
                    }
                }
            }
        }

        // 5. PROFESSIONAL PAGES MODERATION (SUPER ADMIN INTERNAL IDENTITY AUDIT)
        _AdminProfessionalPagesModerationCard(
            pages = uiState.publicProfessionalPages,
            allMembers = uiState.allMembers,
            onToggleActive = { page -> samajViewModel.adminToggleProfessionalPageActive(page) }
        )
    }
}

@Composable
private fun _AdminProfessionalPagesModerationCard(
    pages: List<ProfessionalPageProfile>,
    allMembers: List<SamajMember>,
    onToggleActive: (ProfessionalPageProfile) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_professional_pages_moderation_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.2.dp, HeritageGold)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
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
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "प्रोफ़ेशनल पेजेस मॉडरेशन",
                        tint = RoyalMaroon,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "प्रोफ़ेशनल पेजेस मॉडरेशन (${pages.size})",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = "सार्वजनिक पेजेस व असली मालिक विवरण (केवल सुपर एडमिन हेतु)",
                            color = TextMutedBrown,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Surface(
                color = SoftGoldCream,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "🔒 पब्लिक व्यू में मालिक का नाम, फ़ोन और गोत्र पूरी तरह गुप्त रहते हैं; सुरक्षा व मॉडरेशन हेतु नीचे केवल सुपर एडमिन को आंतरिक विवरण दिखता है।",
                    color = TextDarkBrown,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }

            if (pages.isEmpty()) {
                Text(
                    text = "अभी किसी क्रिएटर ने प्रोफ़ेशनल पेज नहीं बनाया है।",
                    color = TextMutedBrown,
                    fontSize = 12.sp
                )
            } else {
                pages.forEach { page ->
                    val ownerMember = remember(page.ownerUid, allMembers) {
                        allMembers.firstOrNull { it.uid == page.ownerUid }
                    }
                    val statusColor = if (page.isActive) EmeraldVerified else AlertCrimson
                    Surface(
                        color = IvoryBackground,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_pro_page_item_${page.normalizedHandle}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(RoyalMaroon.copy(alpha = 0.12f))
                                        .border(1.2.dp, HeritageGold, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (page.pageAvatarUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = page.pageAvatarUrl,
                                            contentDescription = page.pageTitle.ifBlank { page.displayAtHandle },
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Text(
                                            text = page.pageTitle.take(1).uppercase(Locale.US).ifBlank { "@" },
                                            color = RoyalMaroon,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = page.pageTitle.ifBlank { page.displayAtHandle },
                                        color = RoyalMaroon,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${page.displayAtHandle} • ${page.pageCategory}",
                                        color = TextMutedBrown,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Surface(
                                    color = statusColor.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(50.dp)
                                ) {
                                    Text(
                                        text = if (page.isActive) "सक्रिय (Active)" else "निलंबित (Suspended)",
                                        color = statusColor,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Text(
                                text = "फ़ॉलोअर्स: ${formatMetricCount(page.followersCount.toLong())} • रीच: ${formatMetricCount(page.totalReach)} • रील व्यूज़: ${formatMetricCount(page.totalReelViews)}",
                                color = TextDarkBrown,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            )

                            // Internal Super-Admin-only Owner Mapping
                            Surface(
                                color = CardPureWhite,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, RoyalMaroon.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "आंतरिक मालिक विवरण (Super Admin Only)",
                                        color = RoyalMaroon,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp
                                    )
                                    Text(
                                        text = "असली नाम: ${ownerMember?.fullName?.ifBlank { null } ?: "सदस्य रिकॉर्ड मिलान उपलब्ध नहीं"}",
                                        color = TextDarkBrown,
                                        fontSize = 11.sp
                                    )
                                    if (!ownerMember?.mobileNumber.isNullOrBlank()) {
                                        Text(
                                            text = "फ़ोन: ${ownerMember?.mobileNumber}",
                                            color = TextDarkBrown,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Text(
                                        text = "Owner UID: ${page.ownerUid.ifBlank { "—" }}",
                                        color = TextMutedBrown,
                                        fontSize = 10.sp
                                    )
                                }
                            }

                            if (page.isActive) {
                                OutlinedButton(
                                    onClick = { onToggleActive(page) },
                                    border = BorderStroke(1.2.dp, AlertCrimson),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_toggle_pro_page_${page.normalizedHandle}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Block,
                                        contentDescription = "पेज निलंबित करें",
                                        tint = AlertCrimson,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "पेज निलंबित करें (Suspend)",
                                        color = AlertCrimson,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { onToggleActive(page) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_toggle_pro_page_${page.normalizedHandle}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "पेज पुनः सक्रिय करें",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "पेज पुनः सक्रिय करें (Activate)",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp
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
private fun _AdminMonetizationRequestItem(
    request: MonetizationApplication,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val normalizedStatus = request.status.uppercase(Locale.US)
    val statusColor = when (normalizedStatus) {
        "APPROVED" -> EmeraldVerified
        "REJECTED" -> AlertCrimson
        else -> DeepSaffron
    }

    Surface(
        color = IvoryBackground,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_monetization_req_${request.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = request.creatorName.ifBlank { "समाज क्रिएटर" },
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                    if (request.creatorLocation.isNotBlank()) {
                        Text(
                            text = request.creatorLocation,
                            color = TextMutedBrown,
                            fontSize = 11.sp
                        )
                    }
                }
                Surface(
                    color = statusColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = normalizedStatus,
                        color = statusColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "फ़ॉलोअर्स: ${formatMetricCount(request.followersCount.toLong())} • वैध व्यूज़: ${formatMetricCount(request.validMonetizedViews)} • रीच: ${formatMetricCount(request.totalReach)}",
                color = TextDarkBrown,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (request.payoutNote.isNotBlank()) {
                Text(
                    text = "नोट / UPI: ${request.payoutNote}",
                    color = DeepSaffron,
                    fontSize = 11.sp
                )
            }

            if (normalizedStatus == "PENDING") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("admin_approve_mon_${request.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "स्वीकृत करें",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("स्वीकृत करें", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onReject,
                        border = BorderStroke(1.2.dp, AlertCrimson),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("admin_reject_mon_${request.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "अस्वीकृत करें",
                            tint = AlertCrimson,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("अस्वीकृत करें", color = AlertCrimson, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun _AdminPayoutRequestItem(
    request: PayoutRequest,
    onMarkPaid: (utrReferenceId: String) -> Unit,
    onReject: () -> Unit
) {
    var utrInput by remember(request.id) { mutableStateOf(request.utrReferenceId) }
    val statusColor = when (request.resolvedStatus) {
        PayoutRequestStatus.PAID -> EmeraldVerified
        PayoutRequestStatus.REJECTED -> AlertCrimson
        PayoutRequestStatus.PENDING -> DeepSaffron
    }

    Surface(
        color = IvoryBackground,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_payout_req_${request.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${request.creatorName.ifBlank { "क्रिएटर" }} • ${formatInrAmount(request.amountInr)}",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "UPI: ${request.upiId} • खाताधारक: ${request.accountHolderName}",
                        color = TextDarkBrown,
                        fontSize = 11.5.sp
                    )
                }
                Surface(
                    color = statusColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = request.resolvedStatus.hindiLabel,
                        color = statusColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (request.resolvedStatus == PayoutRequestStatus.PAID && request.utrReferenceId.isNotBlank()) {
                Text(
                    text = "✅ UTR / Reference ID: ${request.utrReferenceId}",
                    color = EmeraldVerified,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp
                )
            } else if (request.resolvedStatus == PayoutRequestStatus.PENDING) {
                OutlinedTextField(
                    value = utrInput,
                    onValueChange = { utrInput = it.take(80) },
                    label = { Text("UTR / Reference ID दर्ज करें *", fontSize = 11.5.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_payout_utr_${request.id}")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onMarkPaid(utrInput) },
                        enabled = utrInput.trim().length >= 4,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("admin_mark_paid_${request.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = "भुगतान पूर्ण करें",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("भुगतान पूर्ण (Paid)", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp)
                    }
                    OutlinedButton(
                        onClick = onReject,
                        border = BorderStroke(1.2.dp, AlertCrimson),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("admin_reject_payout_${request.id}")
                    ) {
                        Text("अस्वीकृत करें", color = AlertCrimson, fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminReferAndEarnControlCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val settings = uiState.referralSettings

    LaunchedEffect(Unit) {
        samajViewModel.loadAdminReferralDashboard()
    }

    var isEnabledInput by remember(settings.isReferralEnabled, settings.updatedAtMillis) {
        mutableStateOf(settings.isReferralEnabled)
    }
    var stage1Input by remember(settings.stage1RewardAmount, settings.updatedAtMillis) {
        mutableStateOf(
            if (settings.stage1RewardAmount % 1.0 == 0.0) {
                settings.stage1RewardAmount.toLong().toString()
            } else {
                String.format(Locale.US, "%.2f", settings.stage1RewardAmount)
            }
        )
    }
    var activeDaysInput by remember(settings.requiredActiveDays, settings.updatedAtMillis) {
        mutableStateOf(settings.requiredActiveDays.toString())
    }
    var requiredMinutesInput by remember(settings.requiredReferralActiveMinutes, settings.updatedAtMillis) {
        mutableStateOf(settings.requiredReferralActiveMinutes.toString())
    }
    var stage2Input by remember(settings.stage2BonusAmount, settings.updatedAtMillis) {
        mutableStateOf(
            if (settings.stage2BonusAmount % 1.0 == 0.0) {
                settings.stage2BonusAmount.toLong().toString()
            } else {
                String.format(Locale.US, "%.2f", settings.stage2BonusAmount)
            }
        )
    }
    var hourlyRateInput by remember(settings.timeEarningRatePerHour, settings.updatedAtMillis) {
        mutableStateOf(String.format(Locale.US, "%.2f", settings.timeEarningRatePerHour))
    }
    var maxPaidMinsInput by remember(settings.maxPaidMinutesPerDay, settings.updatedAtMillis) {
        mutableStateOf(settings.maxPaidMinutesPerDay.toString())
    }
    var minWithdrawInput by remember(settings.minWithdrawalAmount, settings.updatedAtMillis) {
        mutableStateOf(
            if (settings.minWithdrawalAmount % 1.0 == 0.0) {
                settings.minWithdrawalAmount.toLong().toString()
            } else {
                String.format(Locale.US, "%.2f", settings.minWithdrawalAmount)
            }
        )
    }
    var termsInput by remember(settings.termsAndConditionsText, settings.updatedAtMillis) {
        mutableStateOf(settings.termsAndConditionsText.ifBlank { ReferralConfig.DEFAULT_TERMS_AND_CONDITIONS_TEXT })
    }
    var searchQuery by remember { mutableStateOf("") }

    val parsedStage1 = stage1Input.toDoubleOrNull()?.coerceAtLeast(0.0) ?: ReferralConfig.DEFAULT_STAGE1_REWARD_INR
    val parsedDays = activeDaysInput.toIntOrNull()?.coerceAtLeast(1) ?: ReferralConfig.DEFAULT_REQUIRED_ACTIVE_DAYS
    val parsedReqMins = requiredMinutesInput.toIntOrNull()?.coerceAtLeast(1) ?: ReferralConfig.DEFAULT_REQUIRED_REFERRAL_ACTIVE_MINUTES
    val parsedStage2 = stage2Input.toDoubleOrNull()?.coerceAtLeast(0.0) ?: ReferralConfig.DEFAULT_STAGE2_BONUS_INR
    val parsedHourlyRate = hourlyRateInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: ReferralConfig.DEFAULT_TIME_EARNING_RATE_PER_HOUR_INR
    val parsedMaxPaidMins = maxPaidMinsInput.toIntOrNull()?.coerceAtLeast(1) ?: ReferralConfig.DEFAULT_MAX_PAID_MINUTES_PER_DAY
    val parsedMinWithdraw = minWithdrawInput.toDoubleOrNull()?.coerceAtLeast(10.0) ?: ReferralConfig.DEFAULT_MIN_WITHDRAWAL_INR
    val dailyCapCostPerUser = (parsedMaxPaidMins.toDouble() / 60.0) * parsedHourlyRate

    val referralsByUid = remember(uiState.adminAllReferrals) {
        uiState.adminAllReferrals.associateBy { it.referredUid }
    }

    val filteredReferrals = remember(uiState.adminAllReferrals, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.getDefault())
        if (q.isEmpty()) {
            uiState.adminAllReferrals
        } else {
            uiState.adminAllReferrals.filter { rec ->
                rec.referredName.lowercase(Locale.getDefault()).contains(q) ||
                    rec.referredPhone.contains(q) ||
                    rec.referralCodeUsed.lowercase(Locale.getDefault()).contains(q) ||
                    rec.referredUid.lowercase(Locale.getDefault()).contains(q) ||
                    rec.referrerUid.lowercase(Locale.getDefault()).contains(q)
            }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_referral_control_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.3.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = RoyalMaroon,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = "रेफ़र व टाइम कमाई नियंत्रण",
                            tint = BrightGold,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "रेफ़र व टाइम कमाई नियंत्रण (Referral & Timer Control)",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = "इनाम दर, 10-दिन + सक्रिय मिनट, प्रति घंटा दर, नियम व UPI पेआउट",
                            color = TextMutedBrown,
                            fontSize = 11.sp
                        )
                    }
                }
                IconButton(
                    onClick = { samajViewModel.loadAdminReferralDashboard() },
                    modifier = Modifier.testTag("admin_referral_refresh_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "रीफ्रेश करें",
                        tint = RoyalMaroon
                    )
                }
            }

            // Summary Metrics Row 1 (Referrals)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = SoftGoldCream,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.totalAdminReferralsCount.toString(),
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "कुल रेफ़रल",
                            color = TextMutedBrown,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Surface(
                    color = EmeraldVerified.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.5f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.activeVerifiedReferralsCount.toString(),
                            color = EmeraldVerified,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "सक्रिय व सत्यापित",
                            color = TextDarkBrown,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Surface(
                    color = AlertCrimson.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.45f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.blockedReferralUids.size.toString(),
                            color = AlertCrimson,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "ब्लॉक यूज़र",
                            color = TextDarkBrown,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Active Timer Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = IvoryBackground,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DeepSaffron.copy(alpha = 0.5f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "कुल सक्रिय समय",
                            tint = DeepSaffron,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = ReferralConfig.formatMinutesAsHoursMinutesHindi(uiState.totalAdminReferralActiveMinutes),
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "कुल सक्रिय समय (Timer)",
                                color = TextMutedBrown,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
                Surface(
                    color = IvoryBackground,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.5f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "स्टेज-2 योग्य सदस्य",
                            tint = EmeraldVerified,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "${uiState.timeQualifiedReferralsCount} सदस्य",
                                color = EmeraldVerified,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "दिन + समय लक्ष्य पूर्ण",
                                color = TextMutedBrown,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            // 1. Global Referral & Time-Earning Settings Card
            Surface(
                color = SoftGoldCream,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, HeritageGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "रेफ़र व टाइम कमाई मास्टर स्थिति",
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = if (isEnabledInput) "चालू (ON) — रेफ़रल व समय कमाई दोनों सक्रिय हैं" else "बंद (OFF) — सभी नए पुरस्कार व समय कमाई रुकी है",
                                color = if (isEnabledInput) EmeraldVerified else AlertCrimson,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Switch(
                            checked = isEnabledInput,
                            onCheckedChange = { isEnabledInput = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CardPureWhite,
                                checkedTrackColor = EmeraldVerified,
                                uncheckedThumbColor = CardPureWhite,
                                uncheckedTrackColor = AlertCrimson.copy(alpha = 0.65f)
                            ),
                            modifier = Modifier.testTag("admin_referral_global_toggle")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = stage1Input,
                            onValueChange = { stage1Input = it.filter { ch -> ch.isDigit() || ch == '.' }.take(8) },
                            label = { Text("स्टेज-1 प्रोफ़ाइल (₹)", fontSize = 11.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.CurrencyRupee,
                                    contentDescription = "स्टेज 1 राशि",
                                    tint = RoyalMaroon,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalMaroon,
                                unfocusedBorderColor = HeritageGold,
                                focusedContainerColor = CardPureWhite,
                                unfocusedContainerColor = CardPureWhite
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_referral_stage1_input")
                        )
                        OutlinedTextField(
                            value = stage2Input,
                            onValueChange = { stage2Input = it.filter { ch -> ch.isDigit() || ch == '.' }.take(8) },
                            label = { Text("स्टेज-2 बोनस (₹)", fontSize = 11.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.CurrencyRupee,
                                    contentDescription = "स्टेज 2 बोनस राशि",
                                    tint = RoyalMaroon,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalMaroon,
                                unfocusedBorderColor = HeritageGold,
                                focusedContainerColor = CardPureWhite,
                                unfocusedContainerColor = CardPureWhite
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_referral_stage2_input")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = activeDaysInput,
                            onValueChange = { activeDaysInput = it.filter { ch -> ch.isDigit() }.take(3) },
                            label = { Text("जरूरी सक्रिय दिन", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalMaroon,
                                unfocusedBorderColor = HeritageGold,
                                focusedContainerColor = CardPureWhite,
                                unfocusedContainerColor = CardPureWhite
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_referral_active_days_input")
                        )
                        OutlinedTextField(
                            value = requiredMinutesInput,
                            onValueChange = { requiredMinutesInput = it.filter { ch -> ch.isDigit() }.take(5) },
                            label = { Text("जरूरी कुल मिनट (स्टेज-2)", fontSize = 10.5.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = "जरूरी कुल सक्रिय मिनट",
                                    tint = RoyalMaroon,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalMaroon,
                                unfocusedBorderColor = HeritageGold,
                                focusedContainerColor = CardPureWhite,
                                unfocusedContainerColor = CardPureWhite
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_referral_req_minutes_input")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = hourlyRateInput,
                            onValueChange = { hourlyRateInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(8) },
                            label = { Text("टाइम रेट (₹/घंटा)", fontSize = 11.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.CurrencyRupee,
                                    contentDescription = "प्रति घंटा कमाई दर",
                                    tint = RoyalMaroon,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalMaroon,
                                unfocusedBorderColor = HeritageGold,
                                focusedContainerColor = CardPureWhite,
                                unfocusedContainerColor = CardPureWhite
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_referral_hourly_rate_input")
                        )
                        OutlinedTextField(
                            value = maxPaidMinsInput,
                            onValueChange = { maxPaidMinsInput = it.filter { ch -> ch.isDigit() }.take(4) },
                            label = { Text("दैनिक पेड सीमा (मिनट)", fontSize = 10.5.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalMaroon,
                                unfocusedBorderColor = HeritageGold,
                                focusedContainerColor = CardPureWhite,
                                unfocusedContainerColor = CardPureWhite
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_referral_max_paid_mins_input")
                        )
                    }

                    OutlinedTextField(
                        value = minWithdrawInput,
                        onValueChange = { minWithdrawInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(8) },
                        label = { Text("न्यूनतम UPI निकासी सीमा (₹)", fontSize = 11.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = "न्यूनतम निकासी राशि",
                                tint = RoyalMaroon,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalMaroon,
                            unfocusedBorderColor = HeritageGold,
                            focusedContainerColor = CardPureWhite,
                            unfocusedContainerColor = CardPureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_referral_min_withdraw_input")
                    )

                    OutlinedTextField(
                        value = termsInput,
                        onValueChange = { termsInput = it.take(2500) },
                        label = { Text("नियम व शर्तें (Terms & Conditions Text)", fontSize = 11.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Policy,
                                contentDescription = "नियम व शर्तें",
                                tint = RoyalMaroon,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalMaroon,
                            unfocusedBorderColor = HeritageGold,
                            focusedContainerColor = CardPureWhite,
                            unfocusedContainerColor = CardPureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_referral_terms_input")
                    )

                    Text(
                        text = "प्रति सफल सदस्य अधिकतम रेफ़रल खर्च: ${formatWholeOrDecimalInr(parsedStage1 + parsedStage2)} (${formatWholeOrDecimalInr(parsedStage1)} + ${formatWholeOrDecimalInr(parsedStage2)} @ $parsedDays दिन व $parsedReqMins मिनट) • प्रतिदिन टाइम कमाई सीमा: ${formatInrAmount(dailyCapCostPerUser)} ($parsedMaxPaidMins मि./दिन @ ${formatInrAmount(parsedHourlyRate)}/घंटा) • निकासी: ${formatWholeOrDecimalInr(parsedMinWithdraw)}",
                        color = TextDarkBrown,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 15.5.sp
                    )

                    Button(
                        onClick = {
                            samajViewModel.saveAdminReferralSettings(
                                isEnabled = isEnabledInput,
                                stage1RewardAmount = parsedStage1,
                                requiredActiveDays = parsedDays,
                                requiredReferralActiveMinutes = parsedReqMins,
                                stage2BonusAmount = parsedStage2,
                                timeEarningRatePerHour = parsedHourlyRate,
                                maxPaidMinutesPerDay = parsedMaxPaidMins,
                                minWithdrawalAmount = parsedMinWithdraw,
                                termsAndConditionsText = termsInput
                            )
                        },
                        enabled = !uiState.isSavingReferralSettings,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("admin_save_referral_settings_btn")
                    ) {
                        if (uiState.isSavingReferralSettings) {
                            CircularProgressIndicator(
                                color = BrightGold,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("सेव हो रहा है...", color = BrightGold, fontWeight = FontWeight.ExtraBold)
                        } else {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = "रेफ़र व टाइम सेटिंग्स सेव करें",
                                tint = BrightGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "लाइव सेटिंग्स सेव करें (Save to Firestore)",
                                color = BrightGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.45f))

            // 2. Referral & Time-Usage UPI Withdrawal Requests
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "रेफ़रल व टाइम UPI निकासी अनुरोध (${uiState.adminReferralPayoutRequests.size})",
                    color = RoyalMaroon,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
                if (uiState.pendingReferralPayoutRequestsCount > 0) {
                    Surface(
                        color = DeepSaffron.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Text(
                            text = "${uiState.pendingReferralPayoutRequestsCount} लंबित",
                            color = DeepSaffron,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.5.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (uiState.adminReferralPayoutRequests.isEmpty()) {
                Surface(
                    color = IvoryBackground,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "अभी कोई रेफ़रल / टाइम कमाई UPI निकासी अनुरोध नहीं है।",
                        color = TextMutedBrown,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.adminReferralPayoutRequests.forEach { req ->
                        _AdminReferralPayoutItem(
                            request = req,
                            memberRecord = referralsByUid[req.userUid],
                            settings = settings,
                            isUserBlocked = uiState.blockedReferralUids.contains(req.userUid),
                            onMarkPaid = { utr ->
                                samajViewModel.markReferralPayoutPaid(req, utr)
                            },
                            onReject = {
                                samajViewModel.rejectReferralPayout(
                                    request = req,
                                    note = "एडमिन समीक्षा में अस्वीकृत"
                                )
                            }
                        )
                    }
                }
            }

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.45f))

            // 3. All Referrals & Fraud Control
            Text(
                text = "सभी रेफ़रल व धोखाधड़ी नियंत्रण (${filteredReferrals.size}/${uiState.adminAllReferrals.size})",
                color = RoyalMaroon,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it.take(80) },
                placeholder = { Text("नाम, फ़ोन, रेफ़रल कोड या UID खोजें...", fontSize = 12.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "खोजें",
                        tint = RoyalMaroon
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "साफ़ करें",
                                tint = TextMutedBrown
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalMaroon,
                    unfocusedBorderColor = HeritageGold,
                    focusedContainerColor = IvoryBackground,
                    unfocusedContainerColor = IvoryBackground
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_referral_search_input")
            )

            if (filteredReferrals.isEmpty()) {
                Surface(
                    color = IvoryBackground,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (uiState.adminAllReferrals.isEmpty()) {
                            "अभी तक कोई रेफ़रल रिकॉर्ड दर्ज नहीं हुआ है।"
                        } else {
                            "खोज के अनुसार कोई रेफ़रल रिकॉर्ड नहीं मिला।"
                        },
                        color = TextMutedBrown,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    filteredReferrals.forEach { rec ->
                        val isBlocked = rec.isBlocked || uiState.blockedReferralUids.contains(rec.referredUid)
                        val isReferrerBlocked = rec.referrerUid.isNotBlank() &&
                            uiState.blockedReferralUids.contains(rec.referrerUid)
                        _AdminReferralMemberItem(
                            record = rec,
                            settings = settings,
                            isBlocked = isBlocked,
                            isReferrerBlocked = isReferrerBlocked,
                            onToggleBlocked = {
                                samajViewModel.toggleReferralUserBlocked(
                                    targetUid = rec.referredUid,
                                    displayName = rec.referredName.ifBlank { rec.referredUid },
                                    block = !isBlocked
                                )
                            },
                            onToggleReferrerBlocked = {
                                if (rec.referrerUid.isNotBlank()) {
                                    samajViewModel.toggleReferralUserBlocked(
                                        targetUid = rec.referrerUid,
                                        displayName = "रेफ़रर (${rec.referralCodeUsed.ifBlank { rec.referrerUid.take(6) }})",
                                        block = !isReferrerBlocked
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun _AdminReferralMemberItem(
    record: ReferralMemberRecord,
    settings: com.example.model.ReferralSettings,
    isBlocked: Boolean,
    isReferrerBlocked: Boolean,
    onToggleBlocked: () -> Unit,
    onToggleReferrerBlocked: () -> Unit
) {
    val accentColor = when {
        isBlocked -> AlertCrimson
        record.profileCompletedRewarded && record.activeDaysRewarded -> EmeraldVerified
        record.profileCompletedRewarded -> DeepSaffron
        else -> HeritageGold
    }

    Surface(
        color = IvoryBackground,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_referral_member_${record.referredUid}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.referredName.ifBlank { "नया सदस्य (${record.referredUid.take(6)})" },
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                    val meta = buildList {
                        if (record.referredPhone.isNotBlank()) add(record.referredPhone)
                        if (record.referredLocation.isNotBlank()) add(record.referredLocation)
                        if (record.referralCodeUsed.isNotBlank()) add("कोड: ${record.referralCodeUsed}")
                    }.joinToString(" • ")
                    if (meta.isNotBlank()) {
                        Text(
                            text = meta,
                            color = TextMutedBrown,
                            fontSize = 11.sp
                        )
                    }
                }
                if (isBlocked) {
                    Surface(
                        color = AlertCrimson.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Text(
                            text = "⛔ ब्लॉक",
                            color = AlertCrimson,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                } else if (record.profileCompletedRewarded && record.activeDaysRewarded) {
                    Surface(
                        color = EmeraldVerified.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Text(
                            text = "✅ पूर्ण",
                            color = EmeraldVerified,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Text(
                text = record.stageProgressHindi(settings),
                color = TextDarkBrown,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { record.streakProgressFraction(settings) },
                    color = if (isBlocked) AlertCrimson else EmeraldVerified,
                    trackColor = HeritageGold.copy(alpha = 0.28f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50.dp))
                )
                LinearProgressIndicator(
                    progress = { record.timeProgressFraction(settings) },
                    color = if (isBlocked) AlertCrimson else DeepSaffron,
                    trackColor = HeritageGold.copy(alpha = 0.22f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50.dp))
                )
                Text(
                    text = "⏱ कुल सक्रिय समय: ${ReferralConfig.formatMinutesAsHoursMinutesHindi(record.resolvedActiveMinutes)} (${record.resolvedActiveMinutes}/${settings.requiredReferralActiveMinutes} मिनट) • सक्रिय दिन: ${record.distinctActiveDaysCount}/${settings.requiredActiveDays}",
                    color = TextMutedBrown,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleBlocked,
                    border = BorderStroke(1.2.dp, if (isBlocked) EmeraldVerified else AlertCrimson),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("admin_referral_block_btn_${record.referredUid}")
                ) {
                    Icon(
                        imageVector = if (isBlocked) Icons.Default.CheckCircle else Icons.Default.Block,
                        contentDescription = if (isBlocked) "अनब्लॉक करें" else "ब्लॉक करें",
                        tint = if (isBlocked) EmeraldVerified else AlertCrimson,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isBlocked) "अनब्लॉक करें" else "ब्लॉक करें",
                        color = if (isBlocked) EmeraldVerified else AlertCrimson,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (record.referrerUid.isNotBlank()) {
                    OutlinedButton(
                        onClick = onToggleReferrerBlocked,
                        border = BorderStroke(1.2.dp, if (isReferrerBlocked) EmeraldVerified else DeepSaffron),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("admin_referrer_block_btn_${record.referredUid}")
                    ) {
                        Icon(
                            imageVector = if (isReferrerBlocked) Icons.Default.VerifiedUser else Icons.Default.Security,
                            contentDescription = if (isReferrerBlocked) "रेफ़रर अनब्लॉक करें" else "रेफ़रर ब्लॉक करें",
                            tint = if (isReferrerBlocked) EmeraldVerified else DeepSaffron,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isReferrerBlocked) "रेफ़रर अनब्लॉक" else "रेफ़रर ब्लॉक",
                            color = if (isReferrerBlocked) EmeraldVerified else DeepSaffron,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun _AdminReferralPayoutItem(
    request: ReferralPayoutRequest,
    memberRecord: ReferralMemberRecord? = null,
    settings: com.example.model.ReferralSettings,
    isUserBlocked: Boolean = false,
    onMarkPaid: (utrReferenceId: String) -> Unit,
    onReject: () -> Unit
) {
    var utrInput by remember(request.id) { mutableStateOf(request.utrReferenceId) }
    val statusColor = when (request.resolvedStatus) {
        PayoutRequestStatus.PAID -> EmeraldVerified
        PayoutRequestStatus.REJECTED -> AlertCrimson
        PayoutRequestStatus.PENDING -> DeepSaffron
    }

    Surface(
        color = IvoryBackground,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_ref_payout_req_${request.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${request.userName.ifBlank { "सदस्य" }} • ${formatInrAmount(request.amountInr)}",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "UPI: ${request.upiId} • खाताधारक: ${request.accountHolderName}",
                        color = TextDarkBrown,
                        fontSize = 11.5.sp
                    )
                    if (request.referralPortionInr > 0.0 || request.timeUsagePortionInr > 0.0) {
                        Text(
                            text = "हिस्सा: रेफ़रल ${formatInrAmount(request.referralPortionInr)} + समय कमाई ${formatInrAmount(request.timeUsagePortionInr)}",
                            color = DeepSaffron,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Surface(
                    color = statusColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = request.resolvedStatus.hindiLabel,
                        color = statusColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (memberRecord != null || isUserBlocked) {
                Surface(
                    color = if (isUserBlocked) AlertCrimson.copy(alpha = 0.09f) else SoftGoldCream,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val verifyText = buildList {
                        if (isUserBlocked) add("⛔ यूज़र ब्लॉक सूची में है")
                        if (memberRecord != null) {
                            add("सक्रिय दिन: ${memberRecord.distinctActiveDaysCount}/${settings.requiredActiveDays}")
                            add("समय: ${memberRecord.resolvedActiveMinutes}/${settings.requiredReferralActiveMinutes} मि.")
                            add(if (memberRecord.profileCompleted) "प्रोफ़ाइल पूर्ण" else "प्रोफ़ाइल अधूरी")
                        }
                    }.joinToString(" • ")
                    Text(
                        text = "सत्यापन: $verifyText",
                        color = if (isUserBlocked) AlertCrimson else TextDarkBrown,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }

            if (request.resolvedStatus == PayoutRequestStatus.PAID && request.utrReferenceId.isNotBlank()) {
                Text(
                    text = "✅ UTR / Transaction ID: ${request.utrReferenceId}",
                    color = EmeraldVerified,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp
                )
            } else if (request.resolvedStatus == PayoutRequestStatus.REJECTED && request.adminNote.isNotBlank()) {
                Text(
                    text = "⚠️ कारण: ${request.adminNote}",
                    color = AlertCrimson,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                )
            } else if (request.resolvedStatus == PayoutRequestStatus.PENDING) {
                OutlinedTextField(
                    value = utrInput,
                    onValueChange = { utrInput = it.take(80) },
                    label = { Text("UTR / Transaction ID दर्ज करें *", fontSize = 11.5.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_ref_payout_utr_${request.id}")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onMarkPaid(utrInput) },
                        enabled = utrInput.trim().length >= 4,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("admin_ref_mark_paid_${request.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = "भुगतान पूर्ण करें",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "भुगतान पूर्ण (Paid)",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onReject,
                        border = BorderStroke(1.2.dp, AlertCrimson),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("admin_ref_reject_payout_${request.id}")
                    ) {
                        Text(
                            text = "अस्वीकृत करें",
                            color = AlertCrimson,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// OFFICIAL APP DASHBOARD (@oadrajputsamajapp) — SUPER ADMIN ONLY
// ============================================================================

@Composable
private fun AdminOfficialAppDashboardCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val hasSuperAdminAccess = uiState.isCurrentUserVerifiedSuperAdmin ||
        uiState.adminRole == AdminRole.SUPER_ADMIN
    if (!hasSuperAdminAccess) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_official_app_access_denied")
        ) {
            Text(
                text = "यह ऑफ़िशियल ऐप डैशबोर्ड (@oadrajputsamajapp) केवल सत्यापित सुपर एडमिन के लिए उपलब्ध है।",
                color = AlertCrimson,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.padding(16.dp)
            )
        }
        return
    }

    val officialProfile = uiState.officialAppProfile
    val postsMeta = uiState.officialMetaByPostId
    val reelsMeta = uiState.officialMetaByReelId
    val officialPosts = remember(uiState.posts, postsMeta) {
        runCatching {
            com.example.model.OfficialAppHelper.sortPostsWithPinnedFirst(
                posts = uiState.posts.filter { com.example.model.OfficialAppHelper.isOfficialPost(it, postsMeta) },
                metaById = postsMeta
            )
        }.getOrDefault(emptyList())
    }
    val officialReels = remember(uiState.reels, reelsMeta) {
        runCatching {
            com.example.model.OfficialAppHelper.sortReelsWithPinnedFirst(
                reels = uiState.reels.filter { com.example.model.OfficialAppHelper.isOfficialReel(it, reelsMeta) },
                metaById = reelsMeta
            )
        }.getOrDefault(emptyList())
    }
    val totalViews = remember(postsMeta, reelsMeta, officialProfile.totalViews) {
        (postsMeta.values.sumOf { it.viewsCount } + reelsMeta.values.sumOf { it.viewsCount })
            .coerceAtLeast(officialProfile.totalViews)
    }
    val totalReach = remember(totalViews, uiState.allMembers.size, officialPosts.size, officialReels.size, officialProfile.totalReach) {
        maxOf(
            officialProfile.totalReach,
            totalViews + (uiState.allMembers.size.toLong() * (officialPosts.size + officialReels.size).coerceAtLeast(1))
        )
    }

    var showCreateOfficialSheet by remember { mutableStateOf(false) }
    var createSheetInitialTab by remember { mutableStateOf(0) }
    var officialPinTop by remember { mutableStateOf(true) }
    var bioDraft by remember(officialProfile.bioHindi) { mutableStateOf(officialProfile.bioHindi) }
    var logoUrlDraft by remember(officialProfile.logoUrl) { mutableStateOf(officialProfile.logoUrl) }

    val officialBridgeState by com.example.model.OfficialAppLiveBridge.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_official_app_dashboard_root"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Card (Instagram-style Official Brand Page)
        Card(
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.4.dp, Color(0xFF1E88E5)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (uiState.isLoadingOfficialAppDashboard) {
                    LinearProgressIndicator(
                        color = Color(0xFF1565C0),
                        trackColor = Color(0xFFE3F2FD),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("official_app_dashboard_loading")
                    )
                }

                if (!uiState.officialAppDashboardLoadError.isNullOrBlank()) {
                    Surface(
                        color = Color(0xFFFFF8E1),
                        border = BorderStroke(1.dp, DeepSaffron),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("official_app_dashboard_error")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "⚠️ ${uiState.officialAppDashboardLoadError.orEmpty()}",
                                color = RoyalMaroon,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { runCatching { samajViewModel.refreshOfficialAppDashboard() } }
                            ) {
                                Text("पुनः प्रयास", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OfficialAppLogoAvatar(
                        logoUrl = officialProfile.logoUrl.trim().takeIf { it.isNotBlank() },
                        size = 56.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = com.example.model.OFFICIAL_APP_DISPLAY_NAME,
                                color = Color(0xFF0D47A1),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp
                            )
                            com.example.ui.components.MemberVerificationBadge(
                                isSuperAdmin = false,
                                hasBlueTick = true,
                                iconSize = 16.dp,
                                blueTickTestTag = "admin_official_blue_tick_badge"
                            )
                        }
                        Text(
                            text = "${com.example.model.OFFICIAL_APP_USERNAME} • ऑफ़िशियल डैशबोर्ड",
                            color = Color(0xFF1565C0),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "🔒 पूर्ण गोपनीयता: आपका व्यक्तिगत नाम, फ़ोन व UID कभी सार्वजनिक नहीं दिखेगा।",
                            color = EmeraldVerified,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // KPI Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Triple("कुल रीच", "$totalReach", Color(0xFF0D47A1)),
                        Triple("कुल व्यूज़", "$totalViews", Color(0xFF1565C0)),
                        Triple("पोस्ट / रील्स", "${officialPosts.size} / ${officialReels.size}", RoyalMaroon)
                    ).forEach { (label, value, tint) ->
                        Surface(
                            color = Color(0xFFE3F2FD),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(value, color = tint, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                Text(label, color = TextMutedBrown, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                // Status & Error Banners
                val statusMsg = uiState.officialAnnouncementStatusMessage.orEmpty()
                if (statusMsg.isNotBlank()) {
                    Surface(
                        color = Color(0xFFE8F5E9),
                        border = BorderStroke(1.dp, EmeraldVerified),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = statusMsg,
                                color = EmeraldVerified,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { samajViewModel.clearOfficialAnnouncementMessages() }
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "हटाएँ", tint = EmeraldVerified, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
                val errMsg = uiState.officialAnnouncementErrorMessage.orEmpty()
                if (errMsg.isNotBlank()) {
                    Surface(
                        color = Color(0xFFFFEBEE),
                        border = BorderStroke(1.dp, AlertCrimson),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "⚠️ $errMsg",
                            color = AlertCrimson,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                // Quick Publish Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            createSheetInitialTab = 0
                            showCreateOfficialSheet = true
                        },
                        enabled = !uiState.isPublishingOfficialAnnouncement,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("official_publish_photo_btn")
                    ) {
                        Text("📸 फ़ोटो घोषणा", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            createSheetInitialTab = 1
                            showCreateOfficialSheet = true
                        },
                        enabled = !uiState.isPublishingOfficialAnnouncement,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("official_publish_reel_btn")
                    ) {
                        Text("🎬 वीडियो रील घोषणा", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedButton(
                    onClick = { samajViewModel.openOfficialAppPublicPage() },
                    border = BorderStroke(1.dp, Color(0xFF1E88E5)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("official_preview_public_page_btn")
                ) {
                    Text(
                        text = "पब्लिक पेज देखें (${com.example.model.OFFICIAL_APP_USERNAME})",
                        color = Color(0xFF0D47A1),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }
            }
        }

        // Official Page Profile Settings (Bio & Logo URL)
        Card(
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.dp, HeritageGold),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "पेज विवरण व लोगो सेटिंग्स",
                    color = RoyalMaroon,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp
                )
                OutlinedTextField(
                    value = bioDraft,
                    onValueChange = { bioDraft = it },
                    label = { Text("ऑफ़िशियल बायो (हिंदी)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = logoUrlDraft,
                    onValueChange = { logoUrlDraft = it },
                    label = { Text("ऑफ़िशियल लोगो URL (वैकल्पिक)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
                Button(
                    onClick = { samajViewModel.saveOfficialAppProfile(bioDraft, logoUrlDraft) },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("official_save_profile_btn")
                ) {
                    Text("प्रोफ़ाइल सहेजें", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Published Official Posts Management (Pin/Unpin & Delete)
        Card(
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.dp, HeritageGold),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "प्रकाशित ऑफ़िशियल पोस्ट (${officialPosts.size})",
                    color = RoyalMaroon,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp
                )
                if (officialPosts.isEmpty()) {
                    Text(
                        text = "अभी कोई ऑफ़िशियल फ़ोटो घोषणा नहीं है। ऊपर 'फ़ोटो घोषणा' बटन दबाएँ।",
                        color = TextMutedBrown,
                        fontSize = 12.sp
                    )
                } else {
                    officialPosts.forEach { post ->
                        val isPinned = com.example.model.OfficialAppHelper.isPinnedOfficialPost(post, postsMeta)
                        val views = postsMeta[post.id]?.viewsCount ?: 0L
                        Surface(
                            color = if (isPinned) Color(0xFFE3F2FD) else IvoryBackground,
                            border = BorderStroke(1.dp, if (isPinned) Color(0xFF1E88E5) else HeritageGold.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = (if (isPinned) "📌 " else "") + post.bannerTitleHindi.ifBlank { com.example.model.OFFICIAL_APP_DISPLAY_NAME },
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "व्यूज़: $views • लाइक: ${post.likesCount}",
                                    color = TextMutedBrown,
                                    fontSize = 11.sp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            samajViewModel.toggleOfficialAnnouncementPin("POST", post.id, !isPinned)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("official_pin_post_${post.id}")
                                    ) {
                                        Text(
                                            text = if (isPinned) "अनपिन करें" else "📌 शीर्ष पर पिन करें",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            samajViewModel.deleteOfficialAnnouncement("POST", post.id)
                                        },
                                        border = BorderStroke(1.dp, AlertCrimson),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("official_delete_post_${post.id}")
                                    ) {
                                        Text("हटाएँ", color = AlertCrimson, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Published Official Reels Management (Pin/Unpin & Delete)
        Card(
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.dp, HeritageGold),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "प्रकाशित ऑफ़िशियल रील्स (${officialReels.size})",
                    color = RoyalMaroon,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp
                )
                if (officialReels.isEmpty()) {
                    Text(
                        text = "अभी कोई ऑफ़िशियल वीडियो रील नहीं है। ऊपर 'वीडियो रील घोषणा' बटन दबाएँ।",
                        color = TextMutedBrown,
                        fontSize = 12.sp
                    )
                } else {
                    officialReels.forEach { reel ->
                        val isPinned = com.example.model.OfficialAppHelper.isPinnedOfficialReel(reel, reelsMeta)
                        val views = reelsMeta[reel.id]?.viewsCount ?: 0L
                        Surface(
                            color = if (isPinned) Color(0xFFE3F2FD) else IvoryBackground,
                            border = BorderStroke(1.dp, if (isPinned) Color(0xFF1E88E5) else HeritageGold.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = (if (isPinned) "📌 " else "🎬 ") + reel.reelTitleHindi.ifBlank { com.example.model.OFFICIAL_APP_DISPLAY_NAME },
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "व्यूज़: $views • लाइक: ${reel.likesCount}",
                                    color = TextMutedBrown,
                                    fontSize = 11.sp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            samajViewModel.toggleOfficialAnnouncementPin("REEL", reel.id, !isPinned)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("official_pin_reel_${reel.id}")
                                    ) {
                                        Text(
                                            text = if (isPinned) "अनपिन करें" else "📌 शीर्ष पर पिन करें",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            samajViewModel.deleteOfficialAnnouncement("REEL", reel.id)
                                        },
                                        border = BorderStroke(1.dp, AlertCrimson),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("official_delete_reel_${reel.id}")
                                    ) {
                                        Text("हटाएँ", color = AlertCrimson, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // टूटी / अधूरी रील्स (खाली, content://, file:// या non-ready) — केवल एडमिन के लिए
        Card(
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_broken_reels_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "टूटी / अधूरी रील्स (${uiState.brokenReels.size})",
                    color = AlertCrimson,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp
                )
                if (uiState.brokenReels.isEmpty()) {
                    Text(
                        text = "कोई टूटी या अधूरी रील नहीं मिली। सभी रील्स स्वस्थ हैं।",
                        color = TextMutedBrown,
                        fontSize = 12.sp
                    )
                } else {
                    Text(
                        text = "ये रील्स सामान्य यूजर फीड में छिपी हुई हैं। आप इन्हें यहाँ से हटा सकते हैं।",
                        color = TextMutedBrown,
                        fontSize = 11.5.sp
                    )
                    uiState.brokenReels.forEach { brokenReel ->
                        val rawUrl = brokenReel.videoUrl.ifBlank { brokenReel.mediaUrl }.trim()
                        val reasonText = when {
                            rawUrl.isBlank() -> "videoUrl खाली है"
                            rawUrl.startsWith("content://", ignoreCase = true) -> "अस्थायी content:// लिंक"
                            rawUrl.startsWith("file://", ignoreCase = true) -> "लोकल file:// लिंक"
                            !rawUrl.startsWith("https://", ignoreCase = true) -> "अमान्य लिंक (https:// नहीं)"
                            else -> "status = ${brokenReel.status}"
                        }
                        Surface(
                            color = Color(0xFFFFF5F5),
                            border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = brokenReel.reelTitleHindi.ifBlank { "बिना शीर्षक रील" },
                                        color = RoyalMaroon,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "ID: ${brokenReel.id} • $reasonText",
                                        color = AlertCrimson,
                                        fontSize = 11.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                OutlinedButton(
                                    onClick = { samajViewModel.deleteReel(brokenReel.id) },
                                    border = BorderStroke(1.dp, AlertCrimson),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_delete_broken_reel_${brokenReel.id}")
                                ) {
                                    Text("डिलीट करें", color = AlertCrimson, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateOfficialSheet) {
        CreateContentBottomSheet(
            currentUser = uiState.currentUser,
            initialTab = createSheetInitialTab,
            isOfficialMode = true,
            officialPinTop = officialPinTop,
            onOfficialPinTopChange = { officialPinTop = it },
            onPublishFeedPost = { title, subtitle, caption, _, visualThemeId, useMaaJasmaPhoto, mediaUri, _ ->
                samajViewModel.publishOfficialPhotoAnnouncement(
                    title = title,
                    subtitle = subtitle,
                    caption = caption,
                    visualThemeId = visualThemeId,
                    useMaaJasmaPhoto = useMaaJasmaPhoto,
                    mediaUri = mediaUri,
                    isPinnedTop = officialPinTop
                )
                showCreateOfficialSheet = false
            },
            onPublishReel = { title, caption, audioTrack, visualThemeId, useMaaJasmaPhoto, mediaUri, _ ->
                samajViewModel.publishOfficialReelAnnouncement(
                    title = title,
                    caption = caption,
                    audioTrack = audioTrack,
                    visualThemeId = visualThemeId,
                    useMaaJasmaPhoto = useMaaJasmaPhoto,
                    mediaUri = mediaUri,
                    isPinnedTop = officialPinTop
                )
            },
            onPublishStory = { _, _, _, _, _ -> },
            isUploadingReel = uiState.isUploadingReel,
            reelUploadProgress = uiState.reelUploadProgress,
            reelUploadError = uiState.reelUploadError,
            reelUploadStatusLabel = uiState.reelUploadStatusLabel,
            onClearReelUploadError = { samajViewModel.clearReelUploadError() },
            onDismiss = { showCreateOfficialSheet = false }
        )
    }

    if (uiState.isShowingOfficialAppPublicPage) {
        OfficialAppPublicPageModalDialog(
            bridgeState = officialBridgeState,
            onDismiss = { samajViewModel.closeOfficialAppPublicPage() }
        )
    }
}

@Composable
private fun AdminFemalePrivacyAndSpoofReviewCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val queue = uiState.privacyVerificationQueue
    val spoofCount = queue.count { it.deviceSpoofFlagged }
    val pendingVerifyCount = queue.count { !it.genderVerified || !it.samajVerified }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.8.dp, if (spoofCount > 0) Color(0xFFC62828) else HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_female_privacy_review_card")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🛡️ महिला सुरक्षा व डिवाइस स्पूफ जांच",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = RoyalMaroon
                    )
                    Text(
                        text = "महिला प्रोफ़ेशनल पेज और अनुरोध के लिए सुपर एडमिन द्वारा samajVerified व genderVerified सत्यापन अनिवार्य है।",
                        fontSize = 11.sp,
                        color = TextMutedBrown
                    )
                }
                Surface(
                    color = if (spoofCount > 0) Color(0xFFFFEBEE) else SoftGoldCream,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (spoofCount > 0) Color(0xFFC62828) else HeritageGold)
                ) {
                    Text(
                        text = "स्पूफ: $spoofCount • लंबित: $pendingVerifyCount",
                        color = if (spoofCount > 0) Color(0xFFB71C1C) else RoyalMaroon,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (queue.isEmpty()) {
                Surface(
                    color = SoftGoldCream,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "अभी कोई महिला सत्यापन या डिवाइस स्पूफ अलर्ट लंबित नहीं है।",
                        color = TextMutedBrown,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                queue.forEach { rec ->
                    val isFlagged = rec.deviceSpoofFlagged || rec.femalePrivacyBlocked
                    Surface(
                        color = if (isFlagged) Color(0xFFFFEBEE) else IvoryBackground,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (isFlagged) 1.5.dp else 1.dp,
                            color = if (isFlagged) Color(0xFFC62828) else HeritageGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("privacy_review_item_${rec.uid}")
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
                                        text = rec.fullName.ifBlank { "सदस्य (${rec.uid.take(6)})" },
                                        color = RoyalMaroon,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp
                                    )
                                    Text(
                                        text = "📞 ${rec.phone.ifBlank { "—" }} • जेंडर: ${rec.gender.ifBlank { "UNKNOWN" }}",
                                        color = TextDarkBrown,
                                        fontSize = 11.sp
                                    )
                                    if (rec.registeredAndroidId.isNotBlank()) {
                                        Text(
                                            text = "डिवाइस ID: ${rec.registeredAndroidId}",
                                            color = TextMutedBrown,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                                Surface(
                                    color = when {
                                        rec.deviceSpoofFlagged -> Color(0xFFC62828)
                                        rec.femalePrivacyBlocked -> Color(0xFFD84315)
                                        rec.samajVerified && rec.genderVerified -> EmeraldVerified
                                        else -> DeepSaffron
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = when {
                                            rec.deviceSpoofFlagged -> "🚨 स्पूफ फ्लैग"
                                            rec.femalePrivacyBlocked -> "⛔ अवरुद्ध"
                                            rec.samajVerified && rec.genderVerified -> "✓ सत्यापित"
                                            else -> "⏳ लंबित"
                                        },
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (rec.deviceSpoofReason.isNotBlank()) {
                                Text(
                                    text = "कारण: ${rec.deviceSpoofReason}",
                                    color = Color(0xFFB71C1C),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Button(
                                    onClick = {
                                        samajViewModel.adminVerifyUserFemalePrivacy(
                                            targetUid = rec.uid,
                                            approveGender = true,
                                            blockFemaleAccess = false,
                                            clearSpoofFlag = true
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("privacy_approve_btn_${rec.uid}")
                                ) {
                                    Text("✓ सत्यापित करें", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        samajViewModel.adminVerifyUserFemalePrivacy(
                                            targetUid = rec.uid,
                                            approveGender = false,
                                            blockFemaleAccess = true,
                                            clearSpoofFlag = false
                                        )
                                    },
                                    border = BorderStroke(1.dp, Color(0xFFC62828)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("privacy_block_btn_${rec.uid}")
                                ) {
                                    Text("⛔ ब्लॉक करें", color = Color(0xFFC62828), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                if (rec.deviceSpoofFlagged) {
                                    OutlinedButton(
                                        onClick = {
                                            samajViewModel.adminVerifyUserFemalePrivacy(
                                                targetUid = rec.uid,
                                                approveGender = rec.genderVerified,
                                                blockFemaleAccess = rec.femalePrivacyBlocked,
                                                clearSpoofFlag = true
                                            )
                                        },
                                        border = BorderStroke(1.dp, RoyalMaroon),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("privacy_clear_flag_btn_${rec.uid}")
                                    ) {
                                        Text("फ्लैग हटाएँ", color = RoyalMaroon, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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

private fun formatAdminModerationTime(epochMillis: Long): String {
    if (epochMillis <= 0L) return "उपलब्ध नहीं"
    return runCatching {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale("hi", "IN")).format(Date(epochMillis))
    }.getOrDefault("उपलब्ध नहीं")
}

// ============================================================================
// SUPER ADMIN: SUSPENDED ACCOUNTS & REOPEN APPEAL MESSAGES
// ============================================================================
@Composable
private fun AdminSuspendedAndAppealsCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val context = LocalContext.current
    val suspendedRecords = uiState.suspendedUsersAndAppeals
    val pendingAppealsCount = suspendedRecords.count { it.appealStatus.equals("PENDING", ignoreCase = true) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.3.dp, HeritageGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_suspended_appeals_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "⛔ सस्पेंड खाते व अपील संदेश",
                        color = RoyalMaroon,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "कुल सस्पेंड: ${suspendedRecords.size} • नई अपील (PENDING): $pendingAppealsCount",
                        color = TextMutedBrown,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (pendingAppealsCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AlertCrimson
                    ) {
                        Text(
                            text = "$pendingAppealsCount नई अपील",
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.4f))

            if (suspendedRecords.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WarmSandSurface,
                    border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "अभी कोई भी खाता सस्पेंड नहीं है। जब आप किसी सदस्य को सस्पेंड करेंगे, तो उसका कारण और उसका अपील संदेश यहाँ दिखाई देगा।",
                        color = TextMutedBrown,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    suspendedRecords.forEach { rec: SuspendedUserAppealRecord ->
                        val isPendingAppeal = rec.appealStatus.equals("PENDING", ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = WarmSandSurface,
                            border = BorderStroke(
                                width = if (isPendingAppeal) 1.5.dp else 1.dp,
                                color = if (isPendingAppeal) AlertCrimson else HeritageGold.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("suspended_appeal_item_${rec.uid}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rec.fullName.ifBlank { "समाज सदस्य" },
                                            color = RoyalMaroon,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        val meta = listOfNotNull(
                                            rec.phone.takeIf { it.isNotBlank() }?.let { "📞 $it" },
                                            rec.username.takeIf { it.isNotBlank() }?.let { "@${it.removePrefix("@")}" },
                                            rec.gotra.takeIf { it.isNotBlank() }?.let { "गोत्र: $it" }
                                        ).joinToString(" • ")
                                        if (meta.isNotBlank()) {
                                            Text(text = meta, color = TextDarkBrown, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        if (rec.villageOrLocation.isNotBlank()) {
                                            Text(
                                                text = "पता: ${rec.villageOrLocation}",
                                                color = TextMutedBrown,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isPendingAppeal) AlertCrimson else Color(0xFFD84315)
                                    ) {
                                        Text(
                                            text = if (isPendingAppeal) "अपील प्राप्त (PENDING)" else "सस्पेंड",
                                            color = Color.White,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                // Suspension Reason
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = AlertCrimson.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "सस्पेंड कारण: ${rec.suspensionReason.ifBlank { "दर्ज नहीं" }}",
                                            color = AlertCrimson,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "समय: ${formatAdminModerationTime(rec.suspendedAt)}",
                                            color = TextMutedBrown,
                                            fontSize = 10.sp
                                        )
                                    }
                                }

                                // Appeal Message Box
                                if (rec.appealMessage.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = SoftGoldCream,
                                        border = BorderStroke(1.dp, HeritageGold),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(
                                                text = "📩 यूज़र का अपील / अनुरोध संदेश:",
                                                color = RoyalMaroon,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Text(
                                                text = rec.appealMessage,
                                                color = TextDarkBrown,
                                                fontSize = 12.sp,
                                                lineHeight = 17.sp
                                            )
                                            if (rec.appealSentAt > 0L) {
                                                Text(
                                                    text = "भेजा गया: ${formatAdminModerationTime(rec.appealSentAt)}",
                                                    color = TextMutedBrown,
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Text(
                                        text = "अभी तक यूज़र ने कोई अपील संदेश नहीं भेजा है।",
                                        color = TextMutedBrown,
                                        fontSize = 11.sp
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            samajViewModel.adminUnsuspendMemberAccount(rec.uid)
                                            Toast.makeText(context, "खाता पुनः चालू कर दिया गया है।", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("admin_unsuspend_btn_${rec.uid}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Unsuspend Account",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "सस्पेंशन हटाएँ / खाता चालू करें (Unsuspend & Reopen)",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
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
        }
    }
}

// ============================================================================
// SUPER ADMIN: SOFT-DELETED ACCOUNTS SEARCH & ONE-TAP RECOVERY
// ============================================================================
@Composable
private fun AdminDeletedAccountsRecoveryCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val context = LocalContext.current
    var recoverySearchQuery by remember { mutableStateOf("") }
    val allDeleted = uiState.deletedAccountsForRecovery

    val filteredDeleted = remember(allDeleted, recoverySearchQuery) {
        val q = recoverySearchQuery.trim().lowercase(Locale.getDefault())
        if (q.isEmpty()) {
            allDeleted
        } else {
            val cleanHandle = q.removePrefix("@")
            allDeleted.filter { rec ->
                rec.fullName.lowercase(Locale.getDefault()).contains(q) ||
                    rec.phone.lowercase(Locale.getDefault()).contains(q) ||
                    rec.villageOrWard.lowercase(Locale.getDefault()).contains(q) ||
                    rec.district.lowercase(Locale.getDefault()).contains(q) ||
                    rec.state.lowercase(Locale.getDefault()).contains(q) ||
                    rec.gotra.lowercase(Locale.getDefault()).contains(q) ||
                    rec.username.lowercase(Locale.getDefault()).removePrefix("@").contains(cleanHandle) ||
                    rec.uid.lowercase(Locale.getDefault()).contains(q)
            }
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.3.dp, HeritageGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_deleted_recovery_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "🗑️ डिलीट खाते व रिकवरी (${allDeleted.size})",
                    color = RoyalMaroon,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "नाम, मोबाइल नंबर, गाँव/जिला, गोत्र या @username से खोजकर किसी भी डिलीट खाते को उसके पूरे डेटा व वॉलेट सहित वापस रिकवर करें।",
                    color = TextMutedBrown,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                )
            }

            OutlinedTextField(
                value = recoverySearchQuery,
                onValueChange = { recoverySearchQuery = it },
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Deleted Accounts",
                        tint = RoyalMaroon
                    )
                },
                trailingIcon = {
                    if (recoverySearchQuery.isNotEmpty()) {
                        IconButton(onClick = { recoverySearchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear Search",
                                tint = TextMutedBrown
                            )
                        }
                    }
                },
                label = { Text("नाम, मोबाइल, गाँव, गोत्र या @username खोजें", fontSize = 12.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = HeritageGold,
                    cursorColor = RoyalMaroon,
                    focusedContainerColor = WarmSandSurface,
                    unfocusedContainerColor = WarmSandSurface
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_deleted_search_input")
            )

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.4f))

            if (filteredDeleted.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WarmSandSurface,
                    border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (allDeleted.isEmpty()) {
                            "अभी कोई भी डिलीट (Soft Deleted) खाता उपलब्ध नहीं है।"
                        } else {
                            "\"$recoverySearchQuery\" के अनुसार कोई डिलीट खाता नहीं मिला।"
                        },
                        color = TextMutedBrown,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    filteredDeleted.forEach { rec: DeletedAccountRecoveryRecord ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = WarmSandSurface,
                            border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("deleted_recovery_item_${rec.uid}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Text(
                                                text = rec.fullName.ifBlank { "हटाया गया सदस्य" },
                                                color = RoyalMaroon,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            if (rec.isVerified) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Verified",
                                                    tint = EmeraldVerified,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                        val meta = listOfNotNull(
                                            rec.phone.takeIf { it.isNotBlank() }?.let { "📞 $it" },
                                            rec.username.takeIf { it.isNotBlank() }?.let { "@${it.removePrefix("@")}" },
                                            rec.gotra.takeIf { it.isNotBlank() }?.let { "गोत्र: $it" }
                                        ).joinToString(" • ")
                                        if (meta.isNotBlank()) {
                                            Text(text = meta, color = TextDarkBrown, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        val locationText = listOf(rec.villageOrWard, rec.district, rec.state)
                                            .filter { it.isNotBlank() }
                                            .joinToString(", ")
                                        if (locationText.isNotBlank()) {
                                            Text(text = "पता: $locationText", color = TextMutedBrown, fontSize = 11.sp)
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = AlertCrimson
                                    ) {
                                        Text(
                                            text = "DELETED",
                                            color = Color.White,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = SoftGoldCream,
                                    border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "वॉलेट: ₹${formatWholeOrDecimalInr(rec.walletBalance)}",
                                            color = RoyalMaroon,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = if (rec.isVerified) "सत्यापित डेटा सुरक्षित ✓" else "डेटा सुरक्षित",
                                            color = EmeraldVerified,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Text(
                                    text = "डिलीट तिथि: ${formatAdminModerationTime(rec.deletedAt)}",
                                    color = TextMutedBrown,
                                    fontSize = 10.5.sp
                                )

                                Button(
                                    onClick = {
                                        samajViewModel.adminRecoverDeletedAccount(rec.uid)
                                        Toast.makeText(context, "खाता सफलतापूर्वक रिकवर कर दिया गया है।", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_recover_deleted_btn_${rec.uid}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Restore,
                                        contentDescription = "Recover Account",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "खाता रिकवर करें (Recover Account)",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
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
