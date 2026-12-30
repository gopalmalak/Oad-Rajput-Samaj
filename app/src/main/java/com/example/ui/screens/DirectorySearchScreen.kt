package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterAltOff
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Work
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.AreaType
import com.example.model.LgdLocationRegistry
import com.example.model.MemberGender
import com.example.model.SamajMember
import com.example.model.WorkType
import com.example.ui.components.AllIndiaGenderCountOnlyCard
import com.example.ui.components.FullScreenProfileImageDialog
import com.example.ui.components.SamajEmptyStateCard
import com.example.ui.components.SamajLoadingIndicator
import com.example.ui.components.ProfileImageViewerPayload
import com.example.ui.components.RoyalMemberAvatar
import com.example.ui.components.MemberVerificationBadge
import com.example.ui.components.SuperAdminIdentity
import com.example.ui.components.SuperAdminVerifiedBadge
import com.example.ui.components.UgcThreeDotsMenuButton
import com.example.ui.components.openProfileImageViewer
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.IvoryBackground
import com.example.ui.theme.PrivacyGreen
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown
import com.example.viewmodel.SamajUiState

@Composable
fun DirectorySearchScreen(
    uiState: SamajUiState,
    availableStates: List<String>,
    availableDistricts: List<String>,
    availableTehsilsOrCities: List<String>,
    availableVillages: List<String>,
    onSearchQueryChange: (String) -> Unit,
    onSelectAreaType: (AreaType?) -> Unit,
    onSelectState: (String?) -> Unit,
    onSelectDistrict: (String?) -> Unit,
    onSelectTehsilOrCity: (String?) -> Unit,
    onSelectVillage: (String?) -> Unit,
    onClearAllFilters: () -> Unit,
    onStartSecretChat: (SamajMember) -> Unit,
    onStartVoiceCall: (SamajMember) -> Unit = {},
    onStartVideoCall: (SamajMember) -> Unit = {},
    onInspectMemberBio: (SamajMember?) -> Unit,
    onReportMember: (SamajMember, String) -> Unit = { _, _ -> },
    onBlockMember: (SamajMember) -> Unit = {},
    onRefreshData: () -> Unit = {},
    onOpenProfileToSetGender: () -> Unit = {},
    onLoadMoreMembers: () -> Unit = {}
) {
    var locallyBlockedIds by remember { mutableStateOf(setOf<String>()) }
    var filtersExpanded by remember { mutableStateOf(false) }
    var fullScreenProfileImage by remember { mutableStateOf<ProfileImageViewerPayload?>(null) }
    val directoryContext = LocalContext.current

    fullScreenProfileImage?.let { viewer ->
        FullScreenProfileImageDialog(
            imageUrl = viewer.imageUrl,
            userName = viewer.userName,
            onDismiss = { fullScreenProfileImage = null }
        )
    }
    val activeFilterCount = listOfNotNull(
        uiState.filterAreaType,
        uiState.filterState,
        uiState.filterDistrict,
        uiState.filterTehsilOrCity,
        uiState.filterVillage
    ).size
    val members = remember(uiState.filteredMembers, locallyBlockedIds) {
        uiState.filteredMembers.filterNot { it.uid in locallyBlockedIds }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryBackground)
    ) {
        // 1. COMPACT SEARCH & COLLAPSIBLE FILTER HEADER
        Surface(
            color = CardPureWhite,
            shadowElevation = 3.dp,
            border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                // Search input mein 300ms debounce lagane ke liye local debounced state
                var localSearchText by remember(uiState.searchQuery) { mutableStateOf(uiState.searchQuery) }
                androidx.compose.runtime.LaunchedEffect(localSearchText) {
                    if (localSearchText != uiState.searchQuery) {
                        kotlinx.coroutines.delay(300L)
                        onSearchQueryChange(localSearchText)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = localSearchText,
                        onValueChange = { localSearchText = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("directory_search_input"),
                        placeholder = {
                            Text(
                                "नाम, गोत्र, पद या गाँव से खोजें...",
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = SaffronPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SaffronPrimary,
                            unfocusedBorderColor = HeritageGold
                        )
                    )

                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        onClick = { filtersExpanded = !filtersExpanded },
                        shape = RoundedCornerShape(10.dp),
                        color = if (filtersExpanded || activeFilterCount > 0) SaffronPrimary else SoftGoldCream,
                        border = BorderStroke(1.dp, if (filtersExpanded || activeFilterCount > 0) DeepMaroon else HeritageGold),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("directory_filter_toggle_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "फ़िल्टर खोलें",
                                tint = if (filtersExpanded || activeFilterCount > 0) Color.White else RoyalMaroon,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = if (activeFilterCount > 0) "फ़िल्टर ($activeFilterCount)" else "फ़िल्टर",
                                color = if (filtersExpanded || activeFilterCount > 0) Color.White else RoyalMaroon,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = if (filtersExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = if (filtersExpanded || activeFilterCount > 0) Color.White else RoyalMaroon,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(5.dp))
                    IconButton(
                        onClick = onRefreshData,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SoftGoldCream)
                            .border(1.dp, HeritageGold, RoundedCornerShape(10.dp))
                            .testTag("directory_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "डायरेक्टरी रिफ्रेश करें",
                            tint = RoyalMaroon,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (activeFilterCount > 0 || uiState.searchQuery.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(5.dp))
                        IconButton(
                            onClick = onClearAllFilters,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SoftGoldCream)
                                .border(1.dp, HeritageGold, RoundedCornerShape(10.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterAltOff,
                                contentDescription = "Reset Filters",
                                tint = RoyalMaroon,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                if (filtersExpanded) {
                    Spacer(modifier = Modifier.height(8.dp))

                    // Rural / Urban Filter Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "क्षेत्र:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon
                        )
                        FilterChip(
                            selected = uiState.filterAreaType == null,
                            onClick = { onSelectAreaType(null) },
                            label = { Text("सभी", fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SaffronPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = uiState.filterAreaType == AreaType.RURAL,
                            onClick = { onSelectAreaType(AreaType.RURAL) },
                            label = { Text("ग्रामीण", fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SaffronPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = uiState.filterAreaType == AreaType.URBAN,
                            onClick = { onSelectAreaType(AreaType.URBAN) },
                            label = { Text("शहरी", fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SaffronPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Row 1 Cascading Dropdowns: State & District
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        _CascadingFilterSelector(
                            label = "राज्य (State)",
                            selectedValue = uiState.filterState,
                            options = availableStates,
                            enabled = true,
                            onSelect = onSelectState,
                            modifier = Modifier.weight(1f)
                        )
                        _CascadingFilterSelector(
                            label = "जिला (District)",
                            selectedValue = uiState.filterDistrict,
                            options = availableDistricts,
                            enabled = uiState.filterState != null,
                            onSelect = onSelectDistrict,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Row 2 Cascading Dropdowns: Tehsil/Block/City & Village/Ward
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        _CascadingFilterSelector(
                            label = if (uiState.filterAreaType == AreaType.URBAN) {
                                "शहर / नगर (City)"
                            } else {
                                "तहसील / शहर (Tehsil/City)"
                            },
                            selectedValue = uiState.filterTehsilOrCity,
                            options = availableTehsilsOrCities,
                            enabled = uiState.filterDistrict != null,
                            onSelect = onSelectTehsilOrCity,
                            modifier = Modifier.weight(1f)
                        )
                        _CascadingFilterSelector(
                            label = if (uiState.filterAreaType == AreaType.URBAN) {
                                "वार्ड (Ward)"
                            } else {
                                "गाँव / वार्ड (Village)"
                            },
                            selectedValue = uiState.filterVillage,
                            options = availableVillages,
                            enabled = uiState.filterTehsilOrCity != null || availableVillages.isNotEmpty(),
                            onSelect = onSelectVillage,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 2. ALL INDIA COUNT ONLY + GENDER-FILTERED BIO-DATA DIRECTORY
        val strings = uiState.localizedStrings
        val viewerGender = uiState.currentUser.gender

        // Directory list scroll position ko restore karne ke liye rememberSaveable aur LazyListState.Saver
        val directoryListState = androidx.compose.runtime.saveable.rememberSaveable(
            saver = androidx.compose.foundation.lazy.LazyListState.Saver
        ) {
            androidx.compose.foundation.lazy.LazyListState()
        }
        val shouldLoadMoreMembers by remember(directoryListState, uiState.hasMoreDirectory, uiState.isLoadingMoreDirectory) {
            androidx.compose.runtime.derivedStateOf {
                if (!uiState.hasMoreDirectory || uiState.isLoadingMoreDirectory) {
                    false
                } else {
                    val layoutInfo = directoryListState.layoutInfo
                    val totalItems = layoutInfo.totalItemsCount
                    val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                    totalItems > 0 && lastVisible >= totalItems - 4
                }
            }
        }
        androidx.compose.runtime.LaunchedEffect(shouldLoadMoreMembers) {
            if (shouldLoadMoreMembers) {
                onLoadMoreMembers()
            }
        }

        LazyColumn(
            state = directoryListState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("directory_member_list"),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ALL INDIA LIVE COUNT ONLY CARD (Total / Male / Female numbers ONLY — zero individual PII)
            item {
                AllIndiaGenderCountOnlyCard(
                    totalMembers = uiState.allIndiaTotalMembersCount,
                    maleCount = uiState.allIndiaMaleCount,
                    femaleCount = uiState.allIndiaFemaleCount,
                    strings = strings
                )
            }

            if (viewerGender == MemberGender.UNSPECIFIED) {
                // STRICT GENDER PRIVACY GATE: Require user to pick Male/Female before browsing bio-data
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                        border = BorderStroke(1.8.dp, SaffronPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("directory_gender_privacy_gate_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = SoftGoldCream,
                                border = BorderStroke(1.5.dp, HeritageGold),
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = RoyalMaroon,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Text(
                                text = strings.genderGateTitle,
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Text(
                                text = strings.genderGateDesc,
                                color = TextDarkBrown,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = onOpenProfileToSetGender,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                                border = BorderStroke(1.2.dp, HeritageGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("directory_set_gender_cta_btn")
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.genderGateCta,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp
                                )
                            }
                        }
                    }
                }
            } else {
                // Active Same-Gender Privacy Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (viewerGender == MemberGender.MALE) Color(0xFFE3F2FD) else Color(0xFFFCE4EC),
                        border = BorderStroke(
                            1.dp,
                            if (viewerGender == MemberGender.MALE) Color(0xFF1565C0) else Color(0xFFAD1457)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("directory_active_gender_privacy_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (viewerGender == MemberGender.MALE) {
                                    strings.genderFilterMaleActive
                                } else {
                                    strings.genderFilterFemaleActive
                                },
                                color = if (viewerGender == MemberGender.MALE) Color(0xFF0D47A1) else Color(0xFF880E4F),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${members.size} प्रोफ़ाइल",
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }

                // LIVE REGIONAL STATS BANNER FOR FILTERED GENDER VIEW
                item {
                    _DemographicStatsCard(
                        scopeTitle = "${uiState.activeRegionStatsTitle} • ${viewerGender.shortLabel}",
                        filteredMembers = members
                    )
                }

                if (uiState.isLoadingDirectory) {
                    item {
                        SamajLoadingIndicator(messageHindi = "सदस्य डायरेक्टरी लोड हो रही है...")
                    }
                } else if (members.isEmpty()) {
                    item {
                        val hasActiveFilters = uiState.searchQuery.isNotBlank() ||
                            uiState.filterAreaType != null ||
                            uiState.filterState != null ||
                            uiState.filterDistrict != null ||
                            uiState.filterTehsilOrCity != null ||
                            uiState.filterVillage != null
                        SamajEmptyStateCard(
                            titleHindi = if (hasActiveFilters) {
                                "चयनित फ़िल्टर में कोई ${viewerGender.shortLabel} सदस्य नहीं मिला"
                            } else {
                                "अभी कोई ${viewerGender.shortLabel} बायो-डेटा उपलब्ध नहीं है"
                            },
                            subtitleHindi = if (hasActiveFilters) {
                                "कृपया अन्य फ़िल्टर चुनें या सभी फ़िल्टर रीसेट करें।"
                            } else {
                                "जैसे ही अन्य ${viewerGender.shortLabel} सदस्य अपना बायो-डेटा अपडेट करेंगे, वे यहाँ रियल-टाइम में दिखाई देंगे।"
                            },
                            actionLabelHindi = if (hasActiveFilters) "सभी फ़िल्टर रीसेट करें (Show All)" else null,
                            onActionClick = if (hasActiveFilters) onClearAllFilters else null
                        )
                    }
                } else {
                    items(
                        items = members,
                        key = { it.uid },
                        contentType = { "directory_member" }
                    ) { member ->
                        _DirectoryMemberCard(
                            member = member,
                            isCurrentUser = member.uid == uiState.currentUser.uid,
                            isSuperAdmin = SuperAdminIdentity.isSuperAdminMember(member, uiState.verifiedSuperAdminUid),
                            isBlueTickVerified = member.uid in uiState.activeBlueTickMemberUids || member.isBlueTickActive(),
                            onStartSecretChat = { onStartSecretChat(member) },
                            onStartVoiceCall = { onStartVoiceCall(member) },
                            onStartVideoCall = { onStartVideoCall(member) },
                            onViewBioCard = { onInspectMemberBio(member) },
                            onAvatarClick = {
                                openProfileImageViewer(
                                    context = directoryContext,
                                    imageUrl = member.photoStatusLabel,
                                    userName = member.fullName
                                ) { fullScreenProfileImage = it }
                            },
                            onReportMember = { reason -> onReportMember(member, reason) },
                            onBlockMember = {
                                locallyBlockedIds = locallyBlockedIds + member.uid
                                onBlockMember(member)
                            }
                        )
                    }

                    if (uiState.isLoadingMoreDirectory) {
                        item(key = "directory_load_more_footer", contentType = "load_more_footer") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.material3.CircularProgressIndicator(
                                    color = SaffronPrimary,
                                    strokeWidth = 2.4.dp,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    item(key = "directory_bottom_spacer", contentType = "spacer") {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }

    // DIGITAL BIO-DATA POPUP FOR ANY DIRECTORY MEMBER
    if (uiState.selectedMemberBioModal != null) {
        val m = uiState.selectedMemberBioModal
        Dialog(onDismissRequest = { onInspectMemberBio(null) }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardPureWhite,
                border = BorderStroke(2.dp, HeritageGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    openProfileImageViewer(
                                        context = directoryContext,
                                        imageUrl = m.photoStatusLabel,
                                        userName = m.fullName
                                    ) { fullScreenProfileImage = it }
                                }
                                .testTag("member_bio_modal_avatar_button")
                        ) {
                            RoyalMemberAvatar(
                                initials = m.avatarInitials,
                                size = 56.dp,
                                isVerified = m.isVerifiedMember,
                                avatarStyleId = m.avatarStyleId,
                                photoUrl = m.photoStatusLabel
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = m.fullName,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = RoyalMaroon,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                MemberVerificationBadge(
                                    isSuperAdmin = SuperAdminIdentity.isSuperAdminMember(m, uiState.verifiedSuperAdminUid),
                                    hasBlueTick = m.uid in uiState.activeBlueTickMemberUids || m.isBlueTickActive(),
                                    iconSize = 14.dp,
                                    superAdminTestTag = "directory_modal_super_admin_badge_${m.uid}",
                                    blueTickTestTag = "directory_modal_blue_tick_badge_${m.uid}"
                                )
                            }
                            val modalSubtitle = buildList {
                                if (m.gotraOrLineage.isNotBlank()) add(m.gotraOrLineage)
                                if (m.age > 0) add("आयु ${m.age} वर्ष")
                            }.joinToString(" • ").ifBlank { "समाज सदस्य" }
                            Text(
                                text = modalSubtitle,
                                fontSize = 12.5.sp,
                                color = DeepSaffron,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (m.uid != uiState.currentUser.uid) {
                            UgcThreeDotsMenuButton(
                                targetContentLabel = "सदस्य प्रोफाइल: ${m.fullName}",
                                targetUserName = m.fullName,
                                onReportSubmitted = { reason -> onReportMember(m, reason) },
                                onBlockUserConfirmed = {
                                    locallyBlockedIds = locallyBlockedIds + m.uid
                                    onBlockMember(m)
                                    onInspectMemberBio(null)
                                },
                                iconTint = RoyalMaroon,
                                testTagPrefix = "member_modal_ugc_menu_${m.uid}"
                            )
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = HeritageGold
                    )
                    _BioRow("शिक्षा (Education)", m.education)
                    _BioRow("क्षेत्र का प्रकार", m.areaType.hindiLabel)
                    _BioRow("पता (Location)", m.formattedLocation)
                    _BioRow("कार्य का प्रकार", m.workType.hindiLabel)
                    _BioRow("पद (Designation)", m.designation)
                    _BioRow("कार्यस्थल (Workplace)", m.workLocation)
                    _BioRow(
                        "मोबाइल गोपनीयता",
                        if (m.allowDirectCall && m.publicPhoneIfAllowed.isNotBlank()) {
                            m.publicPhoneIfAllowed
                        } else {
                            "${m.maskedPhoneHint.ifBlank { "गोपनीय" }} (चैट द्वारा संपर्क करें)"
                        }
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    if (m.uid != uiState.currentUser.uid) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onStartVoiceCall(m) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("member_modal_voice_call_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = PrivacyGreen),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = "वॉइस कॉल", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("वॉइस कॉल", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onStartVideoCall(m) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("member_modal_video_call_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.Videocam, contentDescription = "वीडियो कॉल", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("वीडियो कॉल", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { onInspectMemberBio(null) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("बंद करें")
                        }
                        if (m.uid != uiState.currentUser.uid) {
                            Button(
                                onClick = { onStartSecretChat(m) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                            ) {
                                Text("गुप्त चैट करें")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun _BioRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 12.5.sp,
            color = TextMutedBrown,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value.ifBlank { "उपलब्ध नहीं" },
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextDarkBrown,
            modifier = Modifier.weight(0.58f)
        )
    }
}

@Composable
private fun _CascadingFilterSelector(
    label: String,
    selectedValue: String?,
    options: List<String>,
    enabled: Boolean,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var isManualTyping by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Box {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = enabled) { expanded = true },
                shape = RoundedCornerShape(10.dp),
                color = if (!enabled) Color(0xFFF3EFEA) else if (selectedValue != null || isManualTyping) SoftGoldCream else CardPureWhite,
                border = BorderStroke(
                    width = if (selectedValue != null || isManualTyping) 1.6.dp else 1.dp,
                    color = if (selectedValue != null || isManualTyping) SaffronPrimary else HeritageGold
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = selectedValue ?: if (isManualTyping) "खुद टाइप करें..." else label,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = if (selectedValue != null || isManualTyping) FontWeight.Bold else FontWeight.Medium,
                        color = if (!enabled) Color.Gray else if (selectedValue != null || isManualTyping) RoyalMaroon else TextMutedBrown,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        tint = if (enabled) DeepSaffron else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("सभी दिखाएँ (All)") },
                    onClick = {
                        expanded = false
                        isManualTyping = false
                        onSelect(null)
                    }
                )
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            expanded = false
                            isManualTyping = false
                            onSelect(option)
                        }
                    )
                }
                HorizontalDivider(color = HeritageGold.copy(alpha = 0.5f))
                DropdownMenuItem(
                    text = {
                        Text(
                            text = LgdLocationRegistry.ADD_MANUALLY_OPTION,
                            color = DeepSaffron,
                            fontWeight = FontWeight.ExtraBold
                        )
                    },
                    onClick = {
                        expanded = false
                        isManualTyping = true
                        onSelect("")
                    }
                )
            }
        }

        if (isManualTyping) {
            OutlinedTextField(
                value = selectedValue ?: "",
                onValueChange = { typed ->
                    onSelect(typed.ifBlank { null })
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                placeholder = { Text(label, fontSize = 11.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = SaffronPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            isManualTyping = false
                            onSelect(null)
                        },
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Close manual",
                            modifier = Modifier.size(14.dp)
                        )
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = HeritageGold
                )
            )
        }
    }
}

@Composable
private fun _DemographicStatsCard(
    scopeTitle: String,
    filteredMembers: List<SamajMember>
) {
    // Scale sample count realistically so village/district/state level numbers reflect community scale
    val registeredCount = filteredMembers.size
    val govtCount = filteredMembers.count { it.workType == WorkType.GOVERNMENT_JOB }
    val privateCount = filteredMembers.count { it.workType == WorkType.PRIVATE_JOB }
    val businessCount = filteredMembers.count { it.workType == WorkType.BUSINESS }
    val studentCount = filteredMembers.count { it.workType == WorkType.STUDENT }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.6.dp, HeritageGold)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                    )
                )
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(1.dp, BrightGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Groups,
                        contentDescription = null,
                        tint = BrightGold,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "क्षेत्रीय समाज सांख्यिकी (Live Region Stats)",
                        color = BrightGold,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = scopeTitle,
                        color = Color.White,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Surface(
                    color = BrightGold,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "$registeredCount सदस्य",
                        color = DeepMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = BrightGold.copy(alpha = 0.4f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                _StatCounterPill("सरकारी जॉब", govtCount)
                _StatCounterPill("प्राइवेट जॉब", privateCount)
                _StatCounterPill("व्यवसाय", businessCount)
                _StatCounterPill("छात्र", studentCount)
            }
        }
    }
}

@Composable
private fun _StatCounterPill(label: String, count: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$count",
            color = BrightGold,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.5.sp
        )
        Text(
            text = label,
            color = SoftGoldCream,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun _DirectoryMemberCard(
    member: SamajMember,
    isCurrentUser: Boolean,
    isSuperAdmin: Boolean = false,
    isBlueTickVerified: Boolean = false,
    onStartSecretChat: () -> Unit,
    onStartVoiceCall: () -> Unit = {},
    onStartVideoCall: () -> Unit = {},
    onViewBioCard: () -> Unit,
    onAvatarClick: () -> Unit = {},
    onReportMember: (String) -> Unit = {},
    onBlockMember: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewBioCard() }
            .testTag("directory_member_row_${member.uid}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onAvatarClick() }
                        .testTag("directory_member_avatar_${member.uid}")
                ) {
                    RoyalMemberAvatar(
                        initials = member.avatarInitials,
                        size = 42.dp,
                        isVerified = member.isVerifiedMember,
                        avatarStyleId = member.avatarStyleId,
                        photoUrl = member.photoStatusLabel
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    // Row 1: Name + Compact Area Pill + Menu
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (isCurrentUser) "${member.fullName} (आप)" else member.fullName,
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            MemberVerificationBadge(
                                isSuperAdmin = isSuperAdmin,
                                hasBlueTick = isBlueTickVerified,
                                iconSize = 13.dp,
                                superAdminTestTag = "directory_card_super_admin_badge_${member.uid}",
                                blueTickTestTag = "directory_card_blue_tick_badge_${member.uid}"
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = SoftGoldCream,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.8.dp, HeritageGold)
                        ) {
                            Text(
                                text = if (member.areaType == AreaType.RURAL) "ग्रामीण" else "शहरी",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepSaffron,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                        if (!isCurrentUser) {
                            UgcThreeDotsMenuButton(
                                targetContentLabel = "सदस्य प्रोफाइल: ${member.fullName}",
                                targetUserName = member.fullName,
                                onReportSubmitted = onReportMember,
                                onBlockUserConfirmed = onBlockMember,
                                iconTint = RoyalMaroon,
                                testTagPrefix = "member_card_ugc_menu_${member.uid}"
                            )
                        }
                    }

                    // Row 2: Gotra • Age (if > 0) • Designation
                    val summaryLine = buildList {
                        if (member.gotraOrLineage.isNotBlank()) add(member.gotraOrLineage)
                        if (member.age > 0) add("${member.age} वर्ष")
                        if (member.designation.isNotBlank()) add(member.designation)
                    }.joinToString(" • ").ifBlank { member.education.ifBlank { "समाज सदस्य" } }
                    Text(
                        text = summaryLine,
                        fontSize = 11.5.sp,
                        color = DeepSaffron,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Row 3: Location + Phone/Privacy
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = TextMutedBrown,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = member.formattedLocation.ifBlank { "स्थान अद्यतन नहीं" },
                            fontSize = 11.sp,
                            color = TextMutedBrown,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Phone Privacy",
                            tint = PrivacyGreen,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = if (member.allowDirectCall && member.publicPhoneIfAllowed.isNotBlank()) {
                                member.publicPhoneIfAllowed
                            } else {
                                member.maskedPhoneHint.ifBlank { "गोपनीय" }
                            },
                            fontSize = 10.5.sp,
                            color = PrivacyGreen,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }

            // Compact Quick Action Bar (Bio-Data + Chat + In-App Voice Call + Live Video Call)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onViewBioCard,
                    shape = RoundedCornerShape(8.dp),
                    color = SoftGoldCream,
                    border = BorderStroke(0.8.dp, HeritageGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Badge,
                            contentDescription = "बायो-डाटा",
                            tint = RoyalMaroon,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "बायो-डाटा",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon
                        )
                    }
                }

                if (!isCurrentUser) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        onClick = onStartSecretChat,
                        shape = RoundedCornerShape(8.dp),
                        color = SaffronPrimary,
                        modifier = Modifier.testTag("directory_chat_btn_${member.uid}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = "चैट",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "चैट",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        onClick = onStartVoiceCall,
                        shape = RoundedCornerShape(8.dp),
                        color = PrivacyGreen,
                        modifier = Modifier.testTag("directory_voice_call_btn_${member.uid}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "वॉइस कॉल",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "कॉल",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        onClick = onStartVideoCall,
                        shape = RoundedCornerShape(8.dp),
                        color = RoyalMaroon,
                        modifier = Modifier.testTag("directory_video_call_btn_${member.uid}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Videocam,
                                contentDescription = "वीडियो कॉल",
                                tint = BrightGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "वीडियो",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
