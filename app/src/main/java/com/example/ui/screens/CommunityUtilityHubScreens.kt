package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.JobCategory
import com.example.model.ManglikStatus
import com.example.model.MatrimonyGender
import com.example.model.MatrimonyProfile
import com.example.model.SamajBusinessListing
import com.example.model.SamajJobListing
import com.example.model.SamajServiceModule
import com.example.ui.components.RoyalMemberAvatar
import com.example.ui.components.UgcThreeDotsMenuButton
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.IvoryBackground
import com.example.ui.theme.PrivacyGreen
import com.example.ui.theme.PrivacyGreenTint
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown
import com.example.viewmodel.SamajUiState
import com.example.viewmodel.SamajViewModel

private val SosUrgentRed = Color(0xFFC62828)
private val SosSoftRedBg = Color(0xFFFFEBEE)

// ============================================================================
// HOME SCREEN QUICK-ACCESS DASHBOARD + EMERGENCY BLOOD SOS BANNER
// ============================================================================

@Composable
fun SamajServicesQuickDashboardCard(
    activeDonorsCount: Int,
    urgentSosCount: Int,
    matrimonyCount: Int,
    jobsAndBizCount: Int,
    eventsCount: Int,
    mentorsCount: Int,
    onOpenServiceModule: (SamajServiceModule) -> Unit,
    showBloodSos: Boolean = true,
    showMatrimony: Boolean = true,
    showJobs: Boolean = true,
    hubTitleOverride: String? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. EMERGENCY BLOOD DONOR SOS BANNER ON HOME SCREEN
        if (showBloodSos) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenServiceModule(SamajServiceModule.BLOOD_SOS) }
                .testTag("home_blood_sos_banner"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SosSoftRedBg),
            border = BorderStroke(1.8.dp, SosUrgentRed),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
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
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(SosUrgentRed)
                            .border(1.5.dp, BrightGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bloodtype,
                            contentDescription = "Emergency Blood SOS",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = SosUrgentRed,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "LIVE SOS • $urgentSosCount अत्यावश्यक",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$activeDonorsCount सक्रिय रक्तदाता",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SosUrgentRed
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "आपातकालीन रक्तदान SOS नेटवर्क",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                        Text(
                            text = "राज्य • जिला • ब्लड ग्रुप से तुरंत रक्तदाता खोजें या रक्तदाता बनें",
                            fontSize = 11.5.sp,
                            color = TextDarkBrown,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = { onOpenServiceModule(SamajServiceModule.BLOOD_SOS) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SosUrgentRed),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("home_blood_sos_action_button")
                ) {
                    Text(
                        text = "SOS खोलें",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
        }

        // 2. ORGANIZED 5-MODULE COMMUNITY SERVICES HUB GRID (सेवा केंद्र / Samaj Services)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_samaj_services_hub_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.6.dp, HeritageGold),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = hubTitleOverride?.takeIf { it.isNotBlank() } ?: "समाज सेवा केंद्र (Samaj Services Hub)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                        Text(
                            text = "वैवाहिक, रोजगार, रक्तदान, डिजिटल ID, दान-रसीद, धर्मशाला, विधिक सहायता, पंचायत पोल व भजन",
                            fontSize = 11.5.sp,
                            color = TextMutedBrown
                        )
                    }
                    Surface(
                        color = SoftGoldCream,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HeritageGold)
                    ) {
                        Text(
                            text = "12 सेवाएं लाइव",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepSaffron,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Row 1: Matrimony Hub & Job/Business Exchange
                if (showMatrimony || showJobs) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (showMatrimony) {
                            _ServiceGridTile(
                                title = "वैवाहिक केंद्र",
                                subtitle = "वर/वधू • गोत्र फ़िल्टर ($matrimonyCount)",
                                badge = "Matrimony",
                                icon = Icons.Default.Favorite,
                                accentColor = Color(0xFFC2185B),
                                onClick = { onOpenServiceModule(SamajServiceModule.MATRIMONY) },
                                testTag = "service_tile_matrimony",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (showJobs) {
                            _ServiceGridTile(
                                title = "व्यापार व रोजगार",
                                subtitle = "नौकरी व डायरेक्टरी ($jobsAndBizCount)",
                                badge = "Jobs & Biz",
                                icon = Icons.Default.BusinessCenter,
                                accentColor = DeepSaffron,
                                onClick = { onOpenServiceModule(SamajServiceModule.JOBS_BUSINESS) },
                                testTag = "service_tile_jobs_business",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Row 2: Events/Condolence & Education Mentorship
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    _ServiceGridTile(
                        title = "उत्सव व शोक बोर्ड",
                        subtitle = "कैलेंडर • उठावना ($eventsCount)",
                        badge = "Events",
                        icon = Icons.Default.CalendarMonth,
                        accentColor = RoyalMaroon,
                        onClick = { onOpenServiceModule(SamajServiceModule.EVENTS_CONDOLENCE) },
                        testTag = "service_tile_events_condolence",
                        modifier = Modifier.weight(1f)
                    )
                    _ServiceGridTile(
                        title = "शिक्षा व मेंटरशिप",
                        subtitle = "IAS/IPS/RAS गाइड ($mentorsCount)",
                        badge = "Mentors",
                        icon = Icons.Default.School,
                        accentColor = PrivacyGreen,
                        onClick = { onOpenServiceModule(SamajServiceModule.EDUCATION_MENTORSHIP) },
                        testTag = "service_tile_education_mentorship",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Row 3: Verified Digital Samaj ID Card & Transparent Donation/Receipts
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    _ServiceGridTile(
                        title = "डिजिटल पहचान पत्र",
                        subtitle = "सत्यापित QR समाज कार्ड",
                        badge = "Samaj ID Card",
                        icon = Icons.Default.Badge,
                        accentColor = Color(0xFF6A1B9A),
                        onClick = { onOpenServiceModule(SamajServiceModule.DIGITAL_ID_CARD) },
                        testTag = "service_tile_digital_id",
                        modifier = Modifier.weight(1f)
                    )
                    _ServiceGridTile(
                        title = "पारदर्शी दान व रसीद",
                        subtitle = "मंदिर कोष • UPI ई-रसीद",
                        badge = "Donations & 80G",
                        icon = Icons.Default.VolunteerActivism,
                        accentColor = Color(0xFF00695C),
                        onClick = { onOpenServiceModule(SamajServiceModule.DONATION_RECEIPTS) },
                        testTag = "service_tile_donations",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Row 4: Dharmashala/Hostel Booking & Legal/Police Aid Cell
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    _ServiceGridTile(
                        title = "धर्मशाला व हॉस्टल",
                        subtitle = "पाटण • पुष्कर • जयपुर बुकिंग",
                        badge = "Stay & Hostel",
                        icon = Icons.Default.Hotel,
                        accentColor = Color(0xFF1565C0),
                        onClick = { onOpenServiceModule(SamajServiceModule.DHARMASHALA_BOOKING) },
                        testTag = "service_tile_dharmashala",
                        modifier = Modifier.weight(1f)
                    )
                    _ServiceGridTile(
                        title = "विधिक व पुलिस सहायता",
                        subtitle = "वकील व DSP हेल्पलाइन",
                        badge = "Legal Aid Cell",
                        icon = Icons.Default.Gavel,
                        accentColor = Color(0xFF4E342E),
                        onClick = { onOpenServiceModule(SamajServiceModule.LEGAL_ADMIN_AID) },
                        testTag = "service_tile_legal_aid",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Row 5: Digital Community Panchayat Polls & Two-Way Live Emergency Radar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    _ServiceGridTile(
                        title = "समाज पंचायत पोल",
                        subtitle = "विचार-मंथन व लाइव वोटिंग",
                        badge = "Live Polls",
                        icon = Icons.Default.HowToVote,
                        accentColor = Color(0xFF283593),
                        onClick = { onOpenServiceModule(SamajServiceModule.COMMUNITY_POLLS) },
                        testTag = "service_tile_polls",
                        modifier = Modifier.weight(1f)
                    )
                    _ServiceGridTile(
                        title = "आपातकालीन लाइव रडार",
                        subtitle = "2-Way GPS व लाइव रास्ता",
                        badge = "Live GPS Route",
                        icon = Icons.Default.Emergency,
                        accentColor = SosUrgentRed,
                        onClick = { onOpenServiceModule(SamajServiceModule.EMERGENCY_RADAR) },
                        testTag = "service_tile_emergency_radar",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun _ServiceGridTile(
    title: String,
    subtitle: String,
    badge: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = SoftGoldCream.copy(alpha = 0.55f),
        border = BorderStroke(1.2.dp, HeritageGold)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.14f))
                    .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = badge,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor
                )
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = RoyalMaroon,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 10.5.sp,
                    color = TextDarkBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ============================================================================
// FULL-SCREEN HOST FOR THE SAMAJ UTILITY MODULES
// ============================================================================

@Composable
fun SamajServiceModuleHostScreen(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel,
    onBackToHome: () -> Unit,
    onNavigateToSecretChat: () -> Unit
) {
    val activeModule = uiState.activeServiceModule ?: SamajServiceModule.MATRIMONY

    BackHandler {
        onBackToHome()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryBackground)
    ) {
        // 1. MODULE HEADER + QUICK MODULE SWITCHER BAR
        Surface(
            color = CardPureWhite,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBackToHome,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(SoftGoldCream)
                                .border(1.dp, HeritageGold, CircleShape)
                                .testTag("service_hub_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Home",
                                tint = RoyalMaroon,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeModule.hindiTitle,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalMaroon,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activeModule.englishSubtitle,
                                fontSize = 11.5.sp,
                                color = DeepSaffron,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onBackToHome,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HeritageGold),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(
                            text = "होम फ़ीड",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Horizontal scrollable Module Switcher Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SamajServiceModule.entries.forEach { module ->
                        val selected = module == activeModule
                        val isUrgentModule = module == SamajServiceModule.BLOOD_SOS || module == SamajServiceModule.EMERGENCY_RADAR
                        FilterChip(
                            selected = selected,
                            onClick = { samajViewModel.openServiceModule(module) },
                            label = {
                                Text(
                                    text = module.hindiTitle,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (isUrgentModule) SosUrgentRed else SaffronPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = SoftGoldCream
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = HeritageGold
                            ),
                            modifier = Modifier.testTag("switch_service_${module.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Optional status banner feedback
        if (uiState.statusBannerMessage != null) {
            Surface(
                color = PrivacyGreenTint,
                border = BorderStroke(1.2.dp, PrivacyGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
                            tint = PrivacyGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = uiState.statusBannerMessage,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrivacyGreen
                        )
                    }
                    IconButton(
                        onClick = samajViewModel::dismissStatusBanner,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss",
                            tint = PrivacyGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // 2. ACTIVE SERVICE MODULE CONTENT
        Box(modifier = Modifier.fillMaxSize()) {
            when (activeModule) {
                SamajServiceModule.MATRIMONY -> {
                    MatrimonyHubSection(
                        uiState = uiState,
                        onSelectGender = samajViewModel::setMatrimonyGenderFilter,
                        onToggleExcludeSelfGotra = samajViewModel::toggleExcludeSelfGotra,
                        onToggleExcludeNanihalGotra = samajViewModel::toggleExcludeNanihalGotra,
                        onUpdateUserGotras = samajViewModel::updateUserMatrimonyGotras,
                        onSelectManglik = samajViewModel::setMatrimonyManglikFilter,
                        onSearchQueryChange = samajViewModel::setMatrimonySearchQuery,
                        onToggleShortlist = samajViewModel::toggleMatrimonyShortlist,
                        onRegisterProfile = samajViewModel::registerMatrimonyProfile,
                        onContactGuardianSecretChat = onNavigateToSecretChat,
                        onContactGuardianWithProfile = samajViewModel::startOrOpenDirectChatWithMatrimonyGuardian
                    )
                }

                SamajServiceModule.JOBS_BUSINESS -> {
                    JobAndBusinessExchangeSection(
                        uiState = uiState,
                        onSelectSubTab = samajViewModel::setJobsOrBusinessSubTab,
                        onSelectJobCategory = samajViewModel::setSelectedJobCategory,
                        onSearchQueryChange = samajViewModel::setJobBusinessSearchQuery,
                        onApplyJob = samajViewModel::applyForJob,
                        onPostNewJob = samajViewModel::postNewJobListing,
                        onPostNewBusiness = samajViewModel::postNewBusinessListing
                    )
                }

                SamajServiceModule.BLOOD_SOS -> {
                    EmergencyBloodDonorSosSection(
                        uiState = uiState,
                        onUpdateDonorStatus = { bg, active ->
                            samajViewModel.updateCurrentUserBloodDonorProfile(bg, active)
                        },
                        onSetBloodFilters = { bg, st, dist ->
                            samajViewModel.setBloodDonorFilters(bg, st, dist)
                        },
                        onPostBloodSos = samajViewModel::postBloodSosRequest,
                        onStartSecretChat = onNavigateToSecretChat,
                        onStartSecretChatWithDonor = samajViewModel::startOrOpenDirectChatWithBloodDonor,
                        onDispatchLiveEmergencyToDonor = samajViewModel::dispatchEmergencySignalToBloodDonor,
                        onOpenEmergencyRadar = {
                            samajViewModel.openServiceModule(SamajServiceModule.EMERGENCY_RADAR)
                        },
                        onLiveLocationUpdated = samajViewModel::updateLiveUserGpsLocation
                    )
                }

                SamajServiceModule.EVENTS_CONDOLENCE -> {
                    EventsAndCondolenceBoardSection(
                        uiState = uiState,
                        onSelectSubTab = samajViewModel::setEventsOrCondolenceSubTab,
                        onToggleEventRsvp = samajViewModel::toggleEventRsvp,
                        onOfferShraddhanjali = samajViewModel::offerShraddhanjali,
                        onPostCondolence = samajViewModel::postCondolenceNotice
                    )
                }

                SamajServiceModule.EDUCATION_MENTORSHIP -> {
                    EducationMentorshipSection(
                        uiState = uiState,
                        onRequestMentorGuidance = samajViewModel::requestMentorGuidance
                    )
                }

                SamajServiceModule.DIGITAL_ID_CARD -> {
                    VerifiedDigitalIdCardSection(
                        uiState = uiState,
                        onToggleOrientation = samajViewModel::toggleDigitalIdOrientation,
                        onDownloadOrShareCard = { _ ->
                            samajViewModel.setShowDigitalIdModalInProfile(true)
                        }
                    )
                }

                SamajServiceModule.DONATION_RECEIPTS -> {
                    TransparentDonationAndReceiptSection(
                        uiState = uiState,
                        onDonateAndGenerateReceipt = samajViewModel::makeContributionAndGenerateReceipt,
                        onDismissLatestReceipt = samajViewModel::dismissLatestReceiptModal
                    )
                }

                SamajServiceModule.DHARMASHALA_BOOKING -> {
                    DharmashalaAndHostelBookingSection(
                        uiState = uiState,
                        onSelectCategory = samajViewModel::setStayCategoryFilter,
                        onSelectCity = samajViewModel::setStayCityFilter,
                        onBookFacility = samajViewModel::bookDharmashalaOrHostel
                    )
                }

                SamajServiceModule.LEGAL_ADMIN_AID -> {
                    LegalAndAdminAidCellSection(
                        uiState = uiState,
                        onSelectCategory = samajViewModel::setLegalAidCategoryFilter,
                        onRequestConsultation = samajViewModel::requestLegalAidConsultation
                    )
                }

                SamajServiceModule.COMMUNITY_POLLS -> {
                    CommunityPanchayatPollsSection(
                        uiState = uiState,
                        onCastVote = samajViewModel::castVoteInPoll,
                        onCreateNewPoll = samajViewModel::createNewCommunityPoll
                    )
                }

                SamajServiceModule.EMERGENCY_RADAR -> {
                    val radarContext = androidx.compose.ui.platform.LocalContext.current
                    NearbyEmergencyCommunityRadarSection(
                        uiState = uiState,
                        onUpdateDistressReason = samajViewModel::updateSelectedDistressReason,
                        onDispatchEmergencySignal = samajViewModel::dispatchEmergencySignalToHelper,
                        onOpenLiveTrackingScreen = {
                            samajViewModel.setShowLiveTrackingFullScreen(true)
                        },
                        onEndTrackingSession = samajViewModel::endEmergencyTrackingSession,
                        onLiveLocationUpdated = samajViewModel::updateLiveUserGpsLocation,
                        onRefreshData = { samajViewModel.forceRefreshAllData(radarContext) },
                        onStartVoiceCall = { member ->
                            samajViewModel.startDirectCall(member, com.example.model.CallType.AUDIO)
                        },
                        onStartVideoCall = { member ->
                            samajViewModel.startDirectCall(member, com.example.model.CallType.VIDEO)
                        }
                    )
                }
            }
        }
    }
}

// ============================================================================
// MODULE 1: MATRIMONY HUB (समाज वैवाहिक केंद्र - रिश्ते खोजना)
// ============================================================================

@Composable
fun MatrimonyHubSection(
    uiState: SamajUiState,
    onSelectGender: (MatrimonyGender?) -> Unit,
    onToggleExcludeSelfGotra: (Boolean) -> Unit,
    onToggleExcludeNanihalGotra: (Boolean) -> Unit,
    onUpdateUserGotras: (selfGotra: String, nanihalGotra: String) -> Unit,
    onSelectManglik: (ManglikStatus?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleShortlist: (String) -> Unit,
    onRegisterProfile: (
        fullName: String,
        gender: MatrimonyGender,
        age: Int,
        heightText: String,
        gotraSelf: String,
        gotraNanihal: String,
        education: String,
        occupation: String,
        annualIncome: String,
        district: String,
        state: String,
        manglikStatus: ManglikStatus,
        birthDetails: String,
        fatherDetails: String,
        motherName: String,
        familyBackground: String,
        allowGuardianPhone: Boolean,
        guardianPhone: String
    ) -> Unit,
    onContactGuardianSecretChat: () -> Unit,
    onContactGuardianWithProfile: (MatrimonyProfile) -> Unit = {},
    onReportProfile: (targetType: String, targetId: String, authorName: String, reason: String) -> Unit = { _, _, _, _ -> },
    onBlockProfile: (authorId: String, authorName: String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    var showRegisterModal by remember { mutableStateOf(false) }
    var showGotraConfigEditor by remember { mutableStateOf(false) }
    val profiles = uiState.filteredMatrimonyProfiles

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("matrimony_profiles_list"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. FILTER & GOTRA EXCLUSION CONTROL CARD
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(1.5.dp, HeritageGold)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "वर / वधू एवं गोत्र मिलान फ़िल्टर",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.5.sp,
                                color = RoyalMaroon
                            )
                            Text(
                                text = "स्वगोत्र (${uiState.userSelfGotraForMatrimony}) व ननिहाल गोत्र (${uiState.userNanihalGotraForMatrimony}) टालने की सुविधा",
                                fontSize = 11.5.sp,
                                color = TextMutedBrown
                            )
                        }
                        Button(
                            onClick = { showRegisterModal = true },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("register_matrimony_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("बायो-डाटा जोड़ें", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Search Bar
                    OutlinedTextField(
                        value = uiState.matrimonySearchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("नाम, शिक्षा (MBBS/B.Tech), पद या शहर से खोजें...", fontSize = 12.5.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SaffronPrimary) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SaffronPrimary,
                            unfocusedBorderColor = HeritageGold
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Gender Filter Chips (सभी | वर Groom | वधू Bride)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("चयन:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = RoyalMaroon)
                        FilterChip(
                            selected = uiState.matrimonyGenderFilter == null,
                            onClick = { onSelectGender(null) },
                            label = { Text("सभी रिश्ते", fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SaffronPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = uiState.matrimonyGenderFilter == MatrimonyGender.GROOM,
                            onClick = { onSelectGender(MatrimonyGender.GROOM) },
                            label = { Text("🤵 वर (Groom)", fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SaffronPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = uiState.matrimonyGenderFilter == MatrimonyGender.BRIDE,
                            onClick = { onSelectGender(MatrimonyGender.BRIDE) },
                            label = { Text("👰 वधू (Bride)", fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SaffronPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }

                    // Gotra Exclusion Switches (स्वगोत्र व ननिहाल गोत्र टालने का विकल्प)
                    Surface(
                        color = SoftGoldCream.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, HeritageGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "गोत्र नियम फ़िल्टर (Gotra Exclusion)",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = RoyalMaroon
                                )
                                Text(
                                    text = if (showGotraConfigEditor) "बंद करें" else "गोत्र बदलें",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepSaffron,
                                    modifier = Modifier.clickable { showGotraConfigEditor = !showGotraConfigEditor }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(
                                        checked = uiState.excludeSelfGotra,
                                        onCheckedChange = onToggleExcludeSelfGotra,
                                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = SaffronPrimary)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "स्वगोत्र टालें (${uiState.userSelfGotraForMatrimony})",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextDarkBrown
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(
                                        checked = uiState.excludeNanihalGotra,
                                        onCheckedChange = onToggleExcludeNanihalGotra,
                                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = SaffronPrimary)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ननिहाल टालें (${uiState.userNanihalGotraForMatrimony})",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextDarkBrown
                                    )
                                }
                            }

                            if (showGotraConfigEditor) {
                                var selfG by remember { mutableStateOf(uiState.userSelfGotraForMatrimony) }
                                var nanihalG by remember { mutableStateOf(uiState.userNanihalGotraForMatrimony) }
                                val gotraPresets = listOf("चौहान", "राठौड़", "परमार", "सोलंकी", "भाटी", "पंवार", "गहलोत")

                                Spacer(modifier = Modifier.height(6.dp))
                                Text("अपना स्वगोत्र चुनें:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    gotraPresets.forEach { g ->
                                        FilterChip(
                                            selected = selfG == g,
                                            onClick = {
                                                selfG = g
                                                onUpdateUserGotras(selfG, nanihalG)
                                            },
                                            label = { Text(g, fontSize = 11.sp) }
                                        )
                                    }
                                }
                                Text("अपना ननिहाल गोत्र चुनें:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    gotraPresets.forEach { g ->
                                        FilterChip(
                                            selected = nanihalG == g,
                                            onClick = {
                                                nanihalG = g
                                                onUpdateUserGotras(selfG, nanihalG)
                                            },
                                            label = { Text(g, fontSize = 11.sp) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Manglik Status Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("कुंडली:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                        FilterChip(
                            selected = uiState.matrimonyManglikFilter == null,
                            onClick = { onSelectManglik(null) },
                            label = { Text("सभी", fontSize = 11.sp) }
                        )
                        ManglikStatus.entries.forEach { status ->
                            FilterChip(
                                selected = uiState.matrimonyManglikFilter == status,
                                onClick = { onSelectManglik(status) },
                                label = { Text(status.hindiLabel, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        }

        // 2. MATRIMONY BIO-DATA CARDS
        if (profiles.isEmpty()) {
            item {
                com.example.ui.components.SamajEmptyStateCard(
                    titleHindi = "अभी कोई जानकारी उपलब्ध नहीं है",
                    subtitleHindi = "नया वैवाहिक बायो-डाटा जोड़ने के लिए ऊपर '+ पंजीकरण' बटन दबाएं।"
                )
            }
        } else {
            items(profiles, key = { it.id }) { profile ->
                _MatrimonyBioDataCard(
                    profile = profile,
                    onToggleShortlist = { onToggleShortlist(profile.id) },
                    onContactGuardianChat = { onContactGuardianWithProfile(profile) },
                    onCallGuardian = {
                        if (profile.guardianPermissionForPhone) {
                            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${profile.guardianPhoneText.filter { it.isDigit() || it == '+' }}"))
                            runCatching { context.startActivity(dialIntent) }
                        }
                    },
                    onReportProfile = onReportProfile,
                    onBlockProfile = onBlockProfile
                )
            }
        }
    }

    if (showRegisterModal) {
        _RegisterMatrimonyProfileDialog(
            onDismiss = { showRegisterModal = false },
            onSubmit = { name, gender, age, height, selfGotra, nanihalGotra, edu, job, income, dist, st, manglik, birth, father, mother, bg, allowPhone, phone ->
                onRegisterProfile(name, gender, age, height, selfGotra, nanihalGotra, edu, job, income, dist, st, manglik, birth, father, mother, bg, allowPhone, phone)
                showRegisterModal = false
            }
        )
    }
}

@Composable
private fun _MatrimonyBioDataCard(
    profile: MatrimonyProfile,
    onToggleShortlist: () -> Unit,
    onContactGuardianChat: () -> Unit,
    onCallGuardian: () -> Unit,
    onReportProfile: (targetType: String, targetId: String, authorName: String, reason: String) -> Unit = { _, _, _, _ -> },
    onBlockProfile: (authorId: String, authorName: String) -> Unit = { _, _ -> }
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("matrimony_card_${profile.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.6.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    RoyalMemberAvatar(
                        initials = profile.fullName.firstOrNull()?.toString() ?: "ओ",
                        size = 56.dp,
                        isVerified = true,
                        avatarStyleId = profile.avatarStyleId
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = if (profile.gender == MatrimonyGender.GROOM) RoyalMaroon else Color(0xFFC2185B),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = profile.gender.hindiLabel,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${profile.age} वर्ष • कद ${profile.heightText}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepSaffron
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = profile.fullName,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                        Text(
                            text = "${profile.district}, ${profile.state}",
                            fontSize = 12.sp,
                            color = TextMutedBrown
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleShortlist) {
                        Icon(
                            imageVector = if (profile.isShortlisted) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Shortlist",
                            tint = if (profile.isShortlisted) SaffronPrimary else TextMutedBrown
                        )
                    }
                    UgcThreeDotsMenuButton(
                        targetContentLabel = "बायो-डाटा (${profile.fullName})",
                        targetUserName = profile.fullName,
                        onReportSubmitted = { reason ->
                            onReportProfile("MATRIMONY_PROFILE", profile.id, profile.fullName, reason)
                        },
                        onBlockUserConfirmed = {
                            onBlockProfile(profile.id, profile.fullName)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Gotra & Manglik Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = SoftGoldCream,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("स्वगोत्र (Self Gotra)", fontSize = 10.sp, color = TextMutedBrown)
                        Text(profile.gotraSelf, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = RoyalMaroon)
                    }
                }
                Surface(
                    color = SoftGoldCream,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("ननिहाल गोत्र", fontSize = 10.sp, color = TextMutedBrown)
                        Text(profile.gotraNanihal, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = DeepSaffron)
                    }
                }
                Surface(
                    color = SoftGoldCream,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier.weight(1.1f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("मांगलिक स्थिति", fontSize = 10.sp, color = TextMutedBrown)
                        Text(
                            profile.manglikStatus.hindiLabel.substringBefore(" "),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Education, Occupation & Family Background
            _MatrimonyDetailLine("🎓 शिक्षा:", profile.education)
            _MatrimonyDetailLine("💼 कार्य / पद:", "${profile.occupation} (${profile.annualIncomeLabel})")
            _MatrimonyDetailLine("🪐 जन्म व कुंडली:", profile.birthTimeAndPlace)
            _MatrimonyDetailLine("👨‍👩‍👧 पिता / माता:", "${profile.fatherNameAndOccupation} | ${profile.motherName}")
            _MatrimonyDetailLine("🏠 पारिवारिक पृष्ठभूमि:", profile.familyBackground)

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = HeritageGold.copy(alpha = 0.5f))

            // Guardian Contact with Privacy Shield
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onContactGuardianChat,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("अभिभावक से गुप्त चैट", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                if (profile.guardianPermissionForPhone) {
                    OutlinedButton(
                        onClick = onCallGuardian,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.3.dp, PrivacyGreen)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, tint = PrivacyGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("अभिभावक कॉल", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrivacyGreen)
                    }
                } else {
                    Surface(
                        color = SoftGoldCream,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HeritageGold),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = RoyalMaroon, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("नंबर गोपनीय (चैट करें)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun _MatrimonyDetailLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = RoyalMaroon,
            modifier = Modifier.width(120.dp)
        )
        Text(
            text = value,
            fontSize = 12.sp,
            color = TextDarkBrown,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun _RegisterMatrimonyProfileDialog(
    onDismiss: () -> Unit,
    onSubmit: (
        fullName: String,
        gender: MatrimonyGender,
        age: Int,
        heightText: String,
        gotraSelf: String,
        gotraNanihal: String,
        education: String,
        occupation: String,
        annualIncome: String,
        district: String,
        state: String,
        manglikStatus: ManglikStatus,
        birthDetails: String,
        fatherDetails: String,
        motherName: String,
        familyBackground: String,
        allowGuardianPhone: Boolean,
        guardianPhone: String
    ) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf(MatrimonyGender.GROOM) }
    var ageText by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("") }
    var gotraSelf by remember { mutableStateOf("") }
    var gotraNanihal by remember { mutableStateOf("") }
    var education by remember { mutableStateOf("") }
    var occupation by remember { mutableStateOf("") }
    var annualIncome by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var manglikStatus by remember { mutableStateOf(ManglikStatus.NON_MANGLIK) }
    var birthDetails by remember { mutableStateOf("") }
    var fatherDetails by remember { mutableStateOf("") }
    var motherName by remember { mutableStateOf("") }
    var familyBackground by remember { mutableStateOf("") }
    var allowGuardianPhone by remember { mutableStateOf(false) }
    var guardianPhone by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardPureWhite,
            border = BorderStroke(2.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "नया वैवाहिक बायो-डाटा पंजीकृत करें",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = RoyalMaroon
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MatrimonyGender.entries.forEach { g ->
                        FilterChip(
                            selected = gender == g,
                            onClick = { gender = g },
                            label = { Text(g.hindiLabel) }
                        )
                    }
                }
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("प्रत्याशी का पूरा नाम") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("आयु (वर्ष)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it },
                        label = { Text("कद (Height)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = gotraSelf,
                        onValueChange = { gotraSelf = it },
                        label = { Text("स्वगोत्र") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = gotraNanihal,
                        onValueChange = { gotraNanihal = it },
                        label = { Text("ननिहाल गोत्र") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                OutlinedTextField(
                    value = education,
                    onValueChange = { education = it },
                    label = { Text("शिक्षा (Education)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = occupation,
                    onValueChange = { occupation = it },
                    label = { Text("व्यवसाय / नौकरी का विवरण") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        label = { Text("जिला") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = state,
                        onValueChange = { state = it },
                        label = { Text("राज्य") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                OutlinedTextField(
                    value = fatherDetails,
                    onValueChange = { fatherDetails = it },
                    label = { Text("पिता का नाम व व्यवसाय") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("अभिभावक का फोन नंबर सार्वजनिक करें?", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                    Switch(checked = allowGuardianPhone, onCheckedChange = { allowGuardianPhone = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("रद्द करें")
                    }
                    Button(
                        onClick = {
                            onSubmit(
                                fullName,
                                gender,
                                ageText.toIntOrNull() ?: 26,
                                heightText,
                                gotraSelf,
                                gotraNanihal,
                                education,
                                occupation,
                                annualIncome,
                                district,
                                state,
                                manglikStatus,
                                birthDetails,
                                fatherDetails,
                                motherName,
                                familyBackground,
                                allowGuardianPhone,
                                guardianPhone
                            )
                        },
                        modifier = Modifier.weight(1.3f),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                    ) {
                        Text("पंजीकृत करें", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ============================================================================
// MODULE 2: JOB & BUSINESS EXCHANGE (व्यापार व रोजगार हब)
// ============================================================================

@Composable
fun JobAndBusinessExchangeSection(
    uiState: SamajUiState,
    onSelectSubTab: (Int) -> Unit,
    onSelectJobCategory: (JobCategory?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onApplyJob: (String) -> Unit,
    onPostNewJob: (
        titleHindi: String,
        companyName: String,
        location: String,
        category: JobCategory,
        salaryRange: String,
        experience: String,
        descriptionHindi: String,
        contactPhone: String
    ) -> Unit,
    onPostNewBusiness: (
        businessName: String,
        categoryLabel: String,
        city: String,
        stateName: String,
        servicesDescription: String,
        contactPhone: String
    ) -> Unit
) {
    val context = LocalContext.current
    var showPostModal by remember { mutableStateOf(false) }

    val query = uiState.jobBusinessSearchQuery.trim().lowercase()
    val filteredJobs = uiState.jobListings.filter { job ->
        val matchesCat = uiState.selectedJobCategory == null || job.category == uiState.selectedJobCategory
        val matchesQ = query.isEmpty() ||
            job.titleHindi.lowercase().contains(query) ||
            job.companyOrProjectName.lowercase().contains(query) ||
            job.location.lowercase().contains(query)
        matchesCat && matchesQ
    }
    val filteredBusinesses = uiState.businessListings.filter { biz ->
        query.isEmpty() ||
            biz.businessNameHindi.lowercase().contains(query) ||
            biz.categoryLabel.lowercase().contains(query) ||
            biz.city.lowercase().contains(query) ||
            biz.ownerName.lowercase().contains(query)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("jobs_business_list"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Sub-Tab Switcher: रोजगार बोर्ड (Jobs Board) vs व्यापार निर्देशिका (Business Directory)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(1.5.dp, HeritageGold)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SoftGoldCream)
                            .border(1.2.dp, HeritageGold, RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val subTabs = listOf(
                            0 to "💼 रोजगार बोर्ड (${uiState.jobListings.size})",
                            1 to "🏪 व्यापार निर्देशिका (${uiState.businessListings.size})"
                        )
                        subTabs.forEach { (idx, label) ->
                            val selected = uiState.jobsOrBusinessSubTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) SaffronPrimary else Color.Transparent)
                                    .clickable { onSelectSubTab(idx) }
                                    .padding(vertical = 9.dp)
                                    .testTag("jobs_biz_subtab_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) Color.White else RoyalMaroon,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.jobBusinessSearchQuery,
                            onValueChange = onSearchQueryChange,
                            modifier = Modifier.weight(1f),
                            placeholder = {
                                Text(
                                    if (uiState.jobsOrBusinessSubTab == 0) "नौकरी, कंपनी या शहर खोजें..."
                                    else "व्यापार, ठेकेदार, डॉक्टर या वकील खोजें...",
                                    fontSize = 12.sp
                                )
                            },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SaffronPrimary) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Button(
                            onClick = { showPostModal = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("post_job_or_biz_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                if (uiState.jobsOrBusinessSubTab == 0) "जॉब डालें" else "व्यापार जोड़ें",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (uiState.jobsOrBusinessSubTab == 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedJobCategory == null,
                                onClick = { onSelectJobCategory(null) },
                                label = { Text("सभी श्रेणियां", fontSize = 11.5.sp) }
                            )
                            JobCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = uiState.selectedJobCategory == cat,
                                    onClick = { onSelectJobCategory(cat) },
                                    label = { Text(cat.hindiLabel, fontSize = 11.5.sp) }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (uiState.jobsOrBusinessSubTab == 0) {
            if (filteredJobs.isEmpty()) {
                item {
                    com.example.ui.components.SamajEmptyStateCard(
                        titleHindi = "अभी कोई जानकारी उपलब्ध नहीं है",
                        subtitleHindi = "नया रोजगार अवसर पोस्ट करने के लिए ऊपर '+ विज्ञापन जोड़ें' बटन दबाएं।"
                    )
                }
            } else {
                items(filteredJobs, key = { it.id }) { job ->
                    _JobListingCard(
                        job = job,
                        onApply = { onApplyJob(job.id) },
                        onCallEmployer = {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${job.contactPhone}")))
                        }
                    )
                }
            }
        } else {
            if (filteredBusinesses.isEmpty()) {
                item {
                    com.example.ui.components.SamajEmptyStateCard(
                        titleHindi = "अभी कोई जानकारी उपलब्ध नहीं है",
                        subtitleHindi = "अपना व्यापार प्रतिष्ठान जोड़ने के लिए ऊपर '+ प्रतिष्ठान जोड़ें' बटन दबाएं।"
                    )
                }
            } else {
                items(filteredBusinesses, key = { it.id }) { biz ->
                    _BusinessDirectoryCard(
                        biz = biz,
                        onCallOwner = {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${biz.contactPhone}")))
                        },
                        onWhatsAppEnquiry = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "जय माता जसमा जी की ${biz.ownerName} जी! ओड राजपूत समाज व्यापार निर्देशिका से आपके प्रतिष्ठान '${biz.businessNameHindi}' के संबंध में संपर्क कर रहा हूँ।"
                                )
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "व्हाट्सएप / पूछताछ भेजें"))
                        }
                    )
                }
            }
        }
    }

    if (showPostModal) {
        _PostJobOrBusinessDialog(
            isJobMode = uiState.jobsOrBusinessSubTab == 0,
            onDismiss = { showPostModal = false },
            onSubmitJob = { title, company, loc, cat, salary, exp, desc, phone ->
                onPostNewJob(title, company, loc, cat, salary, exp, desc, phone)
                showPostModal = false
            },
            onSubmitBusiness = { name, cat, city, state, desc, phone ->
                onPostNewBusiness(name, cat, city, state, desc, phone)
                showPostModal = false
            }
        )
    }
}

@Composable
private fun _JobListingCard(
    job: SamajJobListing,
    onApply: () -> Unit,
    onCallEmployer: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.4.dp, HeritageGold)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = SoftGoldCream,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, HeritageGold)
                ) {
                    Text(
                        text = job.category.hindiLabel,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepSaffron,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(text = job.timeAgo, fontSize = 11.sp, color = TextMutedBrown)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = job.titleHindi,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = RoyalMaroon
            )
            Text(
                text = job.companyOrProjectName,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = DeepSaffron
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = "📍 स्थान: ${job.location}  |  💰 वेतन: ${job.salaryRange}", fontSize = 12.sp, color = TextDarkBrown)
            Text(text = "🛠 अनुभव: ${job.experienceRequired}", fontSize = 12.sp, color = TextDarkBrown)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = job.descriptionHindi, fontSize = 12.5.sp, color = TextDarkBrown)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "प्रस्तुतकर्ता: ${job.postedByMemberName} (${job.postedByDesignation})",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextMutedBrown
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onApply,
                    enabled = !job.isApplied,
                    modifier = Modifier.weight(1.2f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (job.isApplied) PrivacyGreen else SaffronPrimary)
                ) {
                    Icon(
                        imageVector = if (job.isApplied) Icons.Default.CheckCircle else Icons.Default.Work,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (job.isApplied) "आवेदन भेजा गया ✓" else "बायो-डाटा भेजें (Apply)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = onCallEmployer,
                    modifier = Modifier.weight(0.9f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, RoyalMaroon)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, tint = RoyalMaroon, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("सीधे कॉल करें", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                }
            }
        }
    }
}

@Composable
private fun _BusinessDirectoryCard(
    biz: SamajBusinessListing,
    onCallOwner: () -> Unit,
    onWhatsAppEnquiry: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.5.dp, HeritageGold)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Storefront, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = biz.categoryLabel,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepSaffron
                    )
                }
                if (biz.isVerifiedSamajEnterprise) {
                    Surface(
                        color = PrivacyGreenTint,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, PrivacyGreen)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = PrivacyGreen, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("सत्यापित प्रतिष्ठान", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrivacyGreen)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = biz.businessNameHindi,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = RoyalMaroon
            )
            Text(
                text = "संचालक: ${biz.ownerName} (गोत्र: ${biz.gotra}) • ${biz.city}, ${biz.state}",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextMutedBrown
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = biz.servicesDescription, fontSize = 12.5.sp, color = TextDarkBrown)

            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onCallOwner,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("कॉल करें", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onWhatsAppEnquiry,
                    modifier = Modifier.weight(1.2f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.3.dp, PrivacyGreen)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = PrivacyGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("व्हाट्सएप पूछताछ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrivacyGreen)
                }
            }
        }
    }
}

@Composable
private fun _PostJobOrBusinessDialog(
    isJobMode: Boolean,
    onDismiss: () -> Unit,
    onSubmitJob: (
        titleHindi: String,
        companyName: String,
        location: String,
        category: JobCategory,
        salaryRange: String,
        experience: String,
        descriptionHindi: String,
        contactPhone: String
    ) -> Unit,
    onSubmitBusiness: (
        businessName: String,
        categoryLabel: String,
        city: String,
        stateName: String,
        servicesDescription: String,
        contactPhone: String
    ) -> Unit
) {
    var titleOrBizName by remember { mutableStateOf("") }
    var companyOrCat by remember { mutableStateOf("") }
    var locationCity by remember { mutableStateOf("") }
    var salaryOrState by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardPureWhite,
            border = BorderStroke(2.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isJobMode) "नया रोजगार / भर्ती विज्ञापन डालें" else "समाज व्यापार निर्देशिका में प्रतिष्ठान जोड़ें",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = RoyalMaroon
                )
                OutlinedTextField(
                    value = titleOrBizName,
                    onValueChange = { titleOrBizName = it },
                    label = { Text(if (isJobMode) "पद का नाम (Job Title)" else "प्रतिष्ठान / फर्म का नाम") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = companyOrCat,
                    onValueChange = { companyOrCat = it },
                    label = { Text(if (isJobMode) "कंपनी / प्रोजेक्ट का नाम" else "व्यापार की श्रेणी (जैसे सिविल ठेकेदार)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = locationCity,
                    onValueChange = { locationCity = it },
                    label = { Text("शहर / कार्यस्थल") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("कार्य / सेवाओं का विवरण") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("संपर्क नंबर") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("रद्द करें")
                    }
                    Button(
                        onClick = {
                            if (isJobMode) {
                                onSubmitJob(
                                    titleOrBizName,
                                    companyOrCat,
                                    locationCity,
                                    JobCategory.CIVIL_ENGINEERING,
                                    salaryOrState,
                                    "1-3 वर्ष",
                                    description,
                                    phone
                                )
                            } else {
                                onSubmitBusiness(
                                    titleOrBizName,
                                    companyOrCat,
                                    locationCity,
                                    salaryOrState,
                                    description,
                                    phone
                                )
                            }
                        },
                        modifier = Modifier.weight(1.3f),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                    ) {
                        Text("प्रकाशित करें", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
