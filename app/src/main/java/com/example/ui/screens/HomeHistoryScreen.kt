package com.example.ui.screens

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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WorkspacePremium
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppLanguage
import com.example.model.HistoryChapter
import com.example.model.LineageEraPart
import com.example.model.RoyalKingRecord
import com.example.model.SamajServiceModule
import com.example.model.SocialPost
import com.example.model.SocialReel
import com.example.model.SuryavanshKingNode
import com.example.model.YugaHistoryRecord
import com.example.ui.components.AllIndiaGenderCountOnlyCard
import com.example.ui.components.MaaJasmaDivinePortraitFrame
import com.example.ui.components.PostNativeAdCard
import com.example.ui.components.QuickLanguageSelectorPill
import com.example.ui.components.SafeAdManager
import com.example.ui.components.RealtimeLiveStatusPill
import com.example.ui.components.SamajEmptyStateCard
import com.example.ui.components.SamajLoadingIndicator
import com.example.ui.components.NonGovtEntityDisclaimerBanner
import com.example.ui.components.RoyalMemberAvatar
import com.example.ui.components.SuperAdminIdentity
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.IvoryBackground
import com.example.ui.theme.KesariyaSaffron
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown
import com.example.viewmodel.SamajUiState

private val SoftMaroonBadgeBg = Color(0xFFFDF0F2)
private val SoftMaroonBadgeBorder = Color(0xFFD88A96)
private val SoftGoldBadgeBg = Color(0xFFFFF8E1)
private val SoftGoldBadgeBorder = Color(0xFFFFB74D)

@Composable
fun HomeHistoryScreen(
    uiState: SamajUiState,
    suryavanshLineageList: List<SuryavanshKingNode>,
    maaJasmaChapters: List<HistoryChapter>,
    yugaHistoryList: List<YugaHistoryRecord>,
    royalKingsList: List<RoyalKingRecord>,
    onSelectHomeFeedMode: (Int) -> Unit,
    onToggleFollowAuthor: (String) -> Unit,
    onTogglePostLike: (String) -> Unit,
    onAddPostComment: (postId: String, commentText: String) -> Unit,
    onToggleReelLike: (String) -> Unit,
    onAddReelComment: (reelId: String, commentText: String) -> Unit,
    onStoryViewed: (String) -> Unit,
    onPublishOwnStory: (title: String, subtitle: String, useMaaJasmaPhoto: Boolean, mediaUri: String?, creativeOverlay: com.example.ui.components.MediaCreativeOverlayConfig) -> Unit,
    onSelectHistorySection: (Int) -> Unit,
    onLineageSearchQueryChange: (String) -> Unit,
    onSelectLineageEra: (LineageEraPart?) -> Unit,
    onToggleLineageEraExpanded: (LineageEraPart) -> Unit,
    onAdjustFontScale: (Float) -> Unit,
    onOpenChapter: (HistoryChapter?) -> Unit,
    onOpenReferralSheet: () -> Unit,
    onNavigateToDirectory: () -> Unit,
    onNavigateToProfileDashboard: () -> Unit,
    onOpenCreateContentSheet: () -> Unit = {},
    onOpenServiceModule: (SamajServiceModule) -> Unit = {},
    onReportContent: (targetType: String, targetId: String, authorName: String, reason: String) -> Unit = { _, _, _, _ -> },
    onBlockUser: (authorId: String, authorName: String) -> Unit = { _, _ -> },
    onDispatchEmergencyToHelper: (com.example.model.NearbyEmergencyHelper) -> Unit = {},
    onOpenLiveTrackingScreen: () -> Unit = {},
    liveViewerCount: Int = 0,
    onOpenLiveStreamRoom: () -> Unit = {},
    onEditPost: (postId: String, title: String, subtitle: String, caption: String, newMediaUri: String?) -> Unit = { _, _, _, _, _ -> },
    onDeletePost: (postId: String) -> Unit = {},
    onEditReel: (reel: SocialReel, title: String, caption: String, audioTrack: String, newMediaUri: String?) -> Unit = { _, _, _, _, _ -> },
    onDeleteReel: (reel: SocialReel) -> Unit = {},
    onRefreshData: () -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onReconnectWebSocket: () -> Unit = {},
    onStartRadarVoiceCall: (com.example.model.SamajMember) -> Unit = {},
    onStartRadarVideoCall: (com.example.model.SamajMember) -> Unit = {},
    onConsumeFocusedPost: () -> Unit = {},
    onConsumeFocusedReel: () -> Unit = {},
    onOpenRemoteTarget: (String) -> Unit = {},
    onOpenDynamicModule: (com.example.model.DynamicModule) -> Unit = {},
    onLoadMorePosts: () -> Unit = {}
) {
    val screenContext = androidx.compose.ui.platform.LocalContext.current
    // Interactive local state for Stories, Upload Modal, Comments Bottom Sheet, and local block fallback
    var activeStoryViewerIndex by remember { mutableStateOf<Int?>(null) }
    var showUploadStoryModal by remember { mutableStateOf(false) }
    var activePostIdForComments by remember { mutableStateOf<String?>(null) }
    var activeReelIdForComments by remember { mutableStateOf<String?>(null) }
    var locallyBlockedAuthorIds by remember { mutableStateOf(setOf<String>()) }
    var locallyBlockedAuthorNames by remember { mutableStateOf(setOf<String>()) }
    val visiblePosts = remember(uiState.posts, locallyBlockedAuthorIds, locallyBlockedAuthorNames) {
        uiState.posts.filterNot { it.authorId in locallyBlockedAuthorIds || it.authorName in locallyBlockedAuthorNames }
    }
    val visibleReels = remember(uiState.reels, locallyBlockedAuthorIds, locallyBlockedAuthorNames) {
        uiState.reels.filterNot { it.authorId in locallyBlockedAuthorIds || it.authorName in locallyBlockedAuthorNames }
    }

    // Filter the 103-generation lineage based on search query & era filter
    val query = uiState.lineageSearchQuery.trim().lowercase()
    val filteredLineage = suryavanshLineageList.filter { node ->
        val matchesEra = uiState.selectedLineageEra == null || node.eraPart == uiState.selectedLineageEra
        val matchesQuery = query.isEmpty() ||
            node.nameHindi.lowercase().contains(query) ||
            node.fatherNameHindi.lowercase().contains(query) ||
            node.sonNameHindi.lowercase().contains(query) ||
            node.specialNoteHindi.orEmpty().lowercase().contains(query) ||
            node.searchKeywords.contains(query)
        matchesEra && matchesQuery
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (uiState.homeFeedMode == 1) Color.Black else IvoryBackground)
    ) {
        val strings = uiState.localizedStrings
        // 1. CLEAN MINIMAL TOP MODE BAR (completely hidden in Reels mode so video is 100% edge-to-edge full-screen)
        if (uiState.homeFeedMode != 1) {
            Surface(
                color = CardPureWhite,
                shadowElevation = 0.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val remoteUi = uiState.remoteUiConfig
                        val homeModes = buildList {
                            add(0 to remoteUi.labelFor("mode_feed", strings.homeModeFeed))
                            if (remoteUi.reelsEnabled) {
                                add(1 to remoteUi.labelFor("tab_reels", strings.homeModeReels))
                            }
                            if (remoteUi.storiesEnabled) {
                                add(3 to remoteUi.labelFor("mode_stories", "स्टोरीज़"))
                            }
                            add(4 to remoteUi.labelFor("mode_dashboard", strings.homeModeDashboard))
                            add(2 to remoteUi.labelFor("mode_history", strings.homeModeHistory))
                        }
                        homeModes.forEach { (modeIdx, label) ->
                            val isSelected = uiState.homeFeedMode == modeIdx
                            Surface(
                                color = if (isSelected) SaffronPrimary else Color(0xFFF5F1EC),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onSelectHomeFeedMode(modeIdx) }
                                    .testTag("home_mode_tab_$modeIdx")
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) Color.White else RoyalMaroon,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = HeritageGold.copy(alpha = 0.25f), thickness = 0.8.dp)
                }
            }
        }

        // 2. CONTENT AREA: FULL-SCREEN EDGE-TO-EDGE VERTICAL REELS PLAYER (ZERO TOP STRIPS), DEDICATED STORIES HUB, OR SCROLLABLE FEED + KNOWLEDGE HUB
        if (uiState.homeFeedMode == 1) {
            androidx.activity.compose.BackHandler {
                val hostActivity = com.example.ui.components.KeystoreFingerprintExtractor.findActivity(screenContext)
                SafeAdManager.tryShowInterstitialOnTransition(hostActivity, "reels_exit") {
                    onSelectHomeFeedMode(0)
                }
            }
            val activeUid = uiState.firebaseAuthUid ?: uiState.currentUser.uid
            VerticalReelsPlayerSection(
                reels = visibleReels,
                followedAuthorIds = uiState.followedAuthorIds,
                onToggleFollow = onToggleFollowAuthor,
                onToggleReelLike = onToggleReelLike,
                onOpenReelComments = { reel -> activeReelIdForComments = reel.id },
                onShareReel = onOpenReferralSheet,
                modifier = Modifier.fillMaxSize(),
                onReportReel = { reel, reason ->
                    onReportContent("REEL", reel.id, reel.authorName, reason)
                },
                onBlockReelAuthor = { reel ->
                    locallyBlockedAuthorIds = locallyBlockedAuthorIds + reel.authorId
                    locallyBlockedAuthorNames = locallyBlockedAuthorNames + reel.authorName
                    onBlockUser(reel.authorId, reel.authorName)
                },
                onOpenStoriesOption = { onSelectHomeFeedMode(3) },
                currentUserUid = activeUid,
                isAdmin = uiState.isCurrentUserVerifiedSuperAdmin,
                onEditReel = onEditReel,
                onDeleteReel = onDeleteReel,
                focusedReelId = uiState.focusedReelId,
                onConsumeFocusedReel = onConsumeFocusedReel,
                verifiedSuperAdminUid = uiState.verifiedSuperAdminUid,
                blueTickMemberIds = uiState.activeBlueTickMemberUids,
                onBackFromReels = {
                    val hostActivity = com.example.ui.components.KeystoreFingerprintExtractor.findActivity(screenContext)
                    SafeAdManager.tryShowInterstitialOnTransition(hostActivity, "reels_exit") {
                        onSelectHomeFeedMode(0)
                    }
                }
            )
        } else if (uiState.homeFeedMode == 3) {
            DedicatedSamajStoriesScreen(
                stories = uiState.stories,
                followedAuthorIds = uiState.followedAuthorIds,
                followersCount = uiState.followersCount,
                followingCount = uiState.followingCount,
                onOpenStoryIndex = { idx -> activeStoryViewerIndex = idx },
                onOpenUploadStoryModal = { showUploadStoryModal = true },
                onToggleFollow = onToggleFollowAuthor,
                onNavigateToProfileDashboard = onNavigateToProfileDashboard,
                onBackToReelsPlayer = { onSelectHomeFeedMode(1) },
                verifiedSuperAdminUid = uiState.verifiedSuperAdminUid,
                blueTickMemberIds = uiState.activeBlueTickMemberUids,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        } else {
            val activeHomeBanners = remember(uiState.homeDynamicBanners) {
                uiState.homeDynamicBanners.filter { it.isActive }
            }
            // Scroll position ko screen badalne ya vapas aane par restore karne ke liye LazyListState.Saver ka upyog
            val feedListState = androidx.compose.runtime.saveable.rememberSaveable(
                saver = androidx.compose.foundation.lazy.LazyListState.Saver
            ) {
                androidx.compose.foundation.lazy.LazyListState()
            }
            LaunchedEffect(uiState.focusedPostId, uiState.homeFeedMode, visiblePosts) {
                val targetPostId = uiState.focusedPostId?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
                if (uiState.homeFeedMode == 0 && visiblePosts.isNotEmpty()) {
                    val postIndex = visiblePosts.indexOfFirst { it.id == targetPostId }
                    if (postIndex >= 0) {
                        // Mode 0 has 1 compact top bar item before post items
                        runCatching { feedListState.animateScrollToItem(1 + postIndex) }
                        onConsumeFocusedPost()
                    }
                }
            }
            val nativeAdGap = uiState.adControlConfig.safeNativeAdEveryNPosts()
            val feedItems = remember(visiblePosts, nativeAdGap) {
                val list = mutableListOf<Any>()
                var count = 0
                for (post in visiblePosts) {
                    list.add(post)
                    count++
                    if (count % nativeAdGap == 0) {
                        list.add("POST_AD_SLOT_${post.id}")
                    }
                }
                list
            }
            val shouldLoadMorePosts by remember(feedListState, uiState.homeFeedMode, uiState.hasMorePosts, uiState.isLoadingMorePosts) {
                androidx.compose.runtime.derivedStateOf {
                    if (uiState.homeFeedMode != 0 || !uiState.hasMorePosts || uiState.isLoadingMorePosts) {
                        false
                    } else {
                        val layoutInfo = feedListState.layoutInfo
                        val totalItems = layoutInfo.totalItemsCount
                        val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                        totalItems > 0 && lastVisible >= totalItems - 4
                    }
                }
            }
            LaunchedEffect(shouldLoadMorePosts) {
                if (shouldLoadMorePosts) {
                    onLoadMorePosts()
                }
            }
            LazyColumn(
                state = feedListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(if (uiState.homeFeedMode == 0) CardPureWhite else IvoryBackground)
                    .testTag("home_history_list"),
                contentPadding = PaddingValues(
                    top = if (uiState.homeFeedMode == 0) 0.dp else 10.dp,
                    bottom = 88.dp
                ),
                verticalArrangement = Arrangement.spacedBy(if (uiState.homeFeedMode == 0) 0.dp else 14.dp)
            ) {
                if (uiState.homeFeedMode == 4) {
                    // =========================================================================
                    // SEPARATE DASHBOARD TAB (Mode 4): Live Status, All-India Stats, Banners,
                    // Royal Hero, Live Location Radar, Samaj Services Hub & Compliance Notice
                    // =========================================================================
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(modifier = Modifier.weight(1f)) {
                                RealtimeLiveStatusPill(
                                    wsSnapshot = uiState.wsSnapshot,
                                    strings = strings,
                                    onClickSync = {
                                        onReconnectWebSocket()
                                        onRefreshData()
                                    }
                                )
                            }
                            QuickLanguageSelectorPill(
                                selectedLanguage = uiState.selectedLanguage,
                                onSelectLanguage = onSelectLanguage,
                                onDarkSurface = false
                            )
                        }
                    }

                    item {
                        NonGovtEntityDisclaimerBanner(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                        )
                    }

                    // ALL INDIA MALE / FEMALE COUNT ONLY OVERVIEW (Zero individual PII / bio-data)
                    item {
                        AllIndiaGenderCountOnlyCard(
                            totalMembers = uiState.allIndiaTotalMembersCount,
                            maleCount = uiState.allIndiaMaleCount,
                            femaleCount = uiState.allIndiaFemaleCount,
                            strings = uiState.localizedStrings,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }

                    // REMOTE APP MANAGER: ANNOUNCEMENT BANNER & DYNAMIC CUSTOM SECTIONS
                    if (uiState.remoteUiConfig.announcementBannerText.isNotBlank()) {
                        item {
                            _RemoteAnnouncementBanner(
                                text = uiState.remoteUiConfig.announcementBannerText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                    val dashboardCustomSections = uiState.remoteUiConfig.visibleSortedSections()
                    if (dashboardCustomSections.isNotEmpty()) {
                        item {
                            _RemoteCustomSectionsList(
                                sections = dashboardCustomSections,
                                onSectionClick = onOpenRemoteTarget,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (uiState.dynamicModules.isNotEmpty()) {
                        item {
                            _DynamicModulesCardsList(
                                modules = uiState.dynamicModules,
                                onModuleClick = onOpenDynamicModule,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // SUPER ADMIN DYNAMIC TOP ANNOUNCEMENT & ALERT BANNERS
                    if (activeHomeBanners.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("home_dynamic_admin_banners_section"),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            activeHomeBanners.forEach { banner ->
                                val bannerGradient = when (banner.themeStyleId) {
                                    1 -> listOf(DeepSaffron, SaffronPrimary)
                                    2 -> listOf(Color(0xFFB71C1C), RoyalMaroon)
                                    else -> listOf(DeepMaroon, RoyalMaroon)
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.5.dp, BrightGold),
                                    shadowElevation = 3.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("home_dynamic_banner_${banner.id}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Brush.horizontalGradient(bannerGradient))
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = Color.Black.copy(alpha = 0.28f),
                                                    border = BorderStroke(1.dp, BrightGold)
                                                ) {
                                                    Text(
                                                        text = banner.badgeTypeHindi,
                                                        color = BrightGold,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 10.5.sp,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                                if (banner.isPinnedTop) {
                                                    Text(
                                                        text = "📌 पिन सूचना",
                                                        color = SoftGoldCream,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.sp
                                                    )
                                                }
                                            }
                                            Text(
                                                text = banner.headlineHindi,
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp
                                            )
                                            Text(
                                                text = banner.messageHindi,
                                                color = SoftGoldCream,
                                                fontSize = 11.5.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ROYAL HERO BANNER FEATURING SATI SHIROMANI MAA JASMA ODAN & SURYAVANSH CREST
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        DeepMaroon,
                                        RoyalMaroon,
                                        DeepSaffron
                                    )
                                ),
                                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                            )
                            .border(
                                width = 2.dp,
                                color = HeritageGold,
                                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                            )
                            .padding(horizontal = 18.dp, vertical = 18.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MaaJasmaDivinePortraitFrame(
                                    frameWidth = 112.dp,
                                    frameHeight = 142.dp,
                                    showCaptionBanner = false
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, BrightGold)
                                    ) {
                                        Text(
                                            text = "सूर्यवंश-रघुवंश • कुलदेवी माता जसमा",
                                            color = BrightGold,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "ओड राजपूत समाज — सोशल मीडिया एवं ज्ञान केंद्र",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "समाज बंधुओं की लाइव स्टोरीज़, पोस्ट, रील्स और १०३ पीढ़ियों की प्रामाणिक सूर्यवंशी वंशावली व माता जसमा का इतिहास।",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = SoftGoldCream,
                                            fontSize = 12.sp
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Quick Community Metrics & Reels Launcher Row
                            Surface(
                                color = Color.Black.copy(alpha = 0.24f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    _HeroMetricItem(count = "${uiState.followersCount}", label = "समाज फॉलोअर्स")
                                    _HeroMetricItem(count = "103 पीढ़ियाँ", label = "सूर्यवंश वंशावली")
                                    Button(
                                        onClick = { onSelectHomeFeedMode(1) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 5.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayCircleFilled,
                                            contentDescription = "Open Reels",
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = "रील्स देखें", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }
                }

                    // TWO-WAY LIVE EMERGENCY COMMUNITY RADAR & ROUTE TRACKING BANNER
                    item {
                        NearbyEmergencyRadarHomeBannerCard(
                            uiState = uiState,
                            onDispatchSignalToHelper = { helper, _ ->
                                onDispatchEmergencyToHelper(helper)
                            },
                            onOpenFullRadarModule = {
                                onOpenServiceModule(SamajServiceModule.EMERGENCY_RADAR)
                            },
                            onResumeActiveTracking = onOpenLiveTrackingScreen,
                            onStartVoiceCall = onStartRadarVoiceCall,
                            onStartVideoCall = onStartRadarVideoCall
                        )
                    }

                    // SAMAJ SERVICES QUICK-ACCESS DASHBOARD + EMERGENCY BLOOD SOS BANNER
                    item {
                        SamajServicesQuickDashboardCard(
                            activeDonorsCount = uiState.bloodDonors.count { it.isAvailableNow },
                            urgentSosCount = uiState.bloodSosRequests.size,
                            matrimonyCount = uiState.matrimonyProfiles.size,
                            jobsAndBizCount = uiState.jobListings.size + uiState.businessListings.size,
                            eventsCount = uiState.calendarEvents.size + uiState.condolenceNotices.size,
                            mentorsCount = uiState.mentorProfiles.size,
                            onOpenServiceModule = onOpenServiceModule,
                            showBloodSos = uiState.remoteUiConfig.bloodDonorEnabled,
                            showMatrimony = uiState.remoteUiConfig.matrimonyEnabled,
                            showJobs = uiState.remoteUiConfig.jobsEnabled,
                            hubTitleOverride = uiState.remoteUiConfig.customLabels["services_title"]
                        )
                    }
                }

                // TIMELINE POSTS SECTION ONLY (Clean Instagram-Style Edge-to-Edge Feed)
                if (uiState.homeFeedMode == 0) {
                    if (uiState.remoteUiConfig.announcementBannerText.isNotBlank()) {
                        item {
                            _RemoteAnnouncementBanner(
                                text = uiState.remoteUiConfig.announcementBannerText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                    val feedCustomSections = uiState.remoteUiConfig.visibleSortedSections()
                    if (feedCustomSections.isNotEmpty()) {
                        item {
                            _RemoteCustomSectionsList(
                                sections = feedCustomSections,
                                onSectionClick = onOpenRemoteTarget,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    if (uiState.dynamicModules.isNotEmpty()) {
                        item {
                            _DynamicModulesCardsList(
                                modules = uiState.dynamicModules,
                                onModuleClick = onOpenDynamicModule,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (!uiState.remoteUiConfig.postsEnabled) {
                        item {
                            SamajEmptyStateCard(
                                titleHindi = "पोस्ट फ़ीड अस्थायी रूप से बंद है",
                                subtitleHindi = "प्रशासक द्वारा पोस्ट फ़ीड को थोड़े समय के लिए रोका गया है। कृपया अन्य समाज सेवाओं का उपयोग करें।",
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)
                            )
                        }
                    } else {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CardPureWhite)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenCreateContentSheet() }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("home_create_post_banner"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    RoyalMemberAvatar(
                                        initials = uiState.currentUser.avatarInitials,
                                        size = 36.dp,
                                        isVerified = uiState.currentUser.isVerifiedMember,
                                        avatarStyleId = uiState.currentUser.avatarStyleId,
                                        photoUrl = uiState.currentUser.photoStatusLabel
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "कुछ नया साझा करें...",
                                        fontSize = 13.5.sp,
                                        color = TextMutedBrown,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    IconButton(
                                        onClick = onRefreshData,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .testTag("home_feed_refresh_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "रिफ्रेश",
                                            tint = RoyalMaroon,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Surface(
                                        color = SaffronPrimary,
                                        shape = RoundedCornerShape(18.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("पोस्ट", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = HeritageGold.copy(alpha = 0.25f), thickness = 0.8.dp)
                        }
                    }

                    if (uiState.isLoadingFeed && visiblePosts.isEmpty()) {
                        item {
                            SamajLoadingIndicator(
                                messageHindi = "समाज फ़ीड लोड हो रहा है...",
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else if (visiblePosts.isEmpty()) {
                        item {
                            SamajEmptyStateCard(
                                titleHindi = "अभी कोई जानकारी उपलब्ध नहीं है",
                                subtitleHindi = "समाज फ़ीड में नया समाचार, फोटो या संदेश साझा करने के लिए '+' बटन दबाएं।",
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        if (uiState.isLoadingFeed) {
                            item(key = "feed_refreshing_linear_indicator") {
                                androidx.compose.material3.LinearProgressIndicator(
                                    color = SaffronPrimary,
                                    trackColor = CardPureWhite,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 4.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(1.5.dp))
                                )
                            }
                        }

                        items(
                            items = feedItems,
                            key = { item ->
                                when (item) {
                                    is SocialPost -> item.id
                                    is String -> item
                                    else -> item.hashCode()
                                }
                            },
                            contentType = { item ->
                                when (item) {
                                    is SocialPost -> "social_post"
                                    is String -> "native_ad_slot"
                                    else -> "other"
                                }
                            }
                        ) { item ->
                            when (item) {
                                is SocialPost -> {
                                    val post = item
                                    val activeUid = uiState.firebaseAuthUid ?: uiState.currentUser.uid
                                    val canModifyPost = uiState.isCurrentUserVerifiedSuperAdmin ||
                                        (post.authorId.isNotBlank() && activeUid.isNotBlank() && post.authorId == activeUid)
                                    val matchedAuthorPhoto = remember(post.authorId, uiState.allMembers, uiState.currentUser.photoStatusLabel) {
                                        if (post.authorId == activeUid || post.authorId == uiState.currentUser.uid) {
                                            uiState.currentUser.photoStatusLabel
                                        } else {
                                            uiState.allMembers.firstOrNull { it.uid == post.authorId }?.photoStatusLabel
                                        }
                                    }
                                    SocialTimelinePostCard(
                                        post = post,
                                        isFollowingAuthor = post.authorId in uiState.followedAuthorIds,
                                        onToggleFollow = { onToggleFollowAuthor(post.authorId) },
                                        onToggleLike = { onTogglePostLike(post.id) },
                                        onOpenComments = { activePostIdForComments = post.id },
                                        onSharePost = onOpenReferralSheet,
                                        onOpenReelsPlayer = { onSelectHomeFeedMode(1) },
                                        onReportPost = { reason ->
                                            onReportContent("POST", post.id, post.authorName, reason)
                                        },
                                        onBlockPostAuthor = {
                                            locallyBlockedAuthorIds = locallyBlockedAuthorIds + post.authorId
                                            locallyBlockedAuthorNames = locallyBlockedAuthorNames + post.authorName
                                            onBlockUser(post.authorId, post.authorName)
                                        },
                                        canEditDelete = canModifyPost,
                                        onEditPost = { title, subtitle, caption, newMediaUri ->
                                            onEditPost(post.id, title, subtitle, caption, newMediaUri)
                                        },
                                        onDeletePost = {
                                            onDeletePost(post.id)
                                        },
                                        authorPhotoUrl = matchedAuthorPhoto,
                                        isSuperAdminAuthor = SuperAdminIdentity.isSuperAdminUid(
                                            post.authorId,
                                            uiState.verifiedSuperAdminUid
                                        ),
                                        isBlueTickAuthor = post.authorId in uiState.activeBlueTickMemberUids
                                    )
                                }
                                is String -> {
                                    PostNativeAdCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
                                }
                            }
                        }
                        if (uiState.isLoadingMorePosts) {
                            item(key = "home_feed_load_more_footer", contentType = "load_more_footer") {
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
                    }
                    }
                }

                // 2. DEDICATED HISTORY & KNOWLEDGE HUB MODE (Mode 2 — shown only in इतिहास tab)
                if (uiState.homeFeedMode == 2) {
                    item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "इतिहास और ज्ञान केंद्र (Knowledge Hub)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    // Elder-friendly Font Scale Controls
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SoftGoldCream,
                        border = BorderStroke(1.dp, HeritageGold)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FormatSize,
                                contentDescription = "Font Size",
                                tint = RoyalMaroon,
                                modifier = Modifier.size(16.dp)
                            )
                            TextButton(
                                onClick = { onAdjustFontScale(-0.1f) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Text("A-", fontWeight = FontWeight.Bold, color = RoyalMaroon)
                            }
                            TextButton(
                                onClick = { onAdjustFontScale(0.1f) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Text("A+", fontWeight = FontWeight.ExtraBold, color = DeepSaffron)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 3 Sub-Tabs inside Knowledge Hub:
                // 0 -> सूर्यवंश-रघुवंश वंशावली (A to Z)
                // 1 -> माता जसमा इतिहास
                // 2 -> युग एवं प्रतापी राजा
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SoftGoldCream)
                        .border(1.4.dp, HeritageGold, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val tabs = listOf(
                        "सूर्यवंश-रघुवंश वंशावली (A to Z)",
                        "माता जसमा कथा",
                        "युग एवं राजा"
                    )
                    tabs.forEachIndexed { idx, label ->
                        val selected = uiState.selectedHistorySection == idx
                        Box(
                            modifier = Modifier
                                .weight(if (idx == 0) 1.35f else 0.9f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) SaffronPrimary else Color.Transparent)
                                .clickable { onSelectHistorySection(idx) }
                                .padding(vertical = 10.dp, horizontal = 4.dp)
                                .testTag("knowledge_subtab_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (selected) Color.White else RoyalMaroon,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.8.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }

        // 3. CONTENT FOR SELECTED KNOWLEDGE HUB CATEGORY
        when (uiState.selectedHistorySection) {
            0 -> {
                // =============================================================
                // SUB-TAB 0: COMPLETE 103-GENERATION SURYAVANSH-RAGHUVANSH LINEAGE
                // =============================================================
                item {
                    _LineageSearchAndEraFilterControls(
                        searchQuery = uiState.lineageSearchQuery,
                        selectedEra = uiState.selectedLineageEra,
                        totalMatching = filteredLineage.size,
                        onSearchQueryChange = onLineageSearchQueryChange,
                        onSelectEra = onSelectLineageEra
                    )
                }

                if (filteredLineage.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                            border = BorderStroke(1.2.dp, HeritageGold)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "इस नाम से कोई राजा या पीढ़ी नहीं मिली",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = RoyalMaroon,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        onLineageSearchQueryChange("")
                                        onSelectLineageEra(null)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                                ) {
                                    Text("संपूर्ण 103 पीढ़ियाँ दिखाएँ")
                                }
                            }
                        }
                    }
                } else {
                    // Group by the 4 historical eras (भाग १, भाग २, भाग ३, भाग ४)
                    val erasToShow = LineageEraPart.entries.filter { era ->
                        uiState.selectedLineageEra == null || uiState.selectedLineageEra == era
                    }

                    erasToShow.forEach { eraPart ->
                        val eraNodes = filteredLineage.filter { it.eraPart == eraPart }
                        if (eraNodes.isNotEmpty()) {
                            val isExpanded = query.isNotEmpty() || eraPart in uiState.expandedLineageEras

                            // Crisp Era Header Card (भाग १ / भाग २ / भाग ३ / भाग ४)
                            item(key = "era_header_${eraPart.partNumber}") {
                                _LineageEraSectionHeader(
                                    eraPart = eraPart,
                                    matchingCount = eraNodes.size,
                                    isExpanded = isExpanded,
                                    onToggleExpand = { onToggleLineageEraExpanded(eraPart) }
                                )
                            }

                            if (isExpanded) {
                                items(
                                    items = eraNodes,
                                    key = { "gen_${it.generationNumber}" },
                                    contentType = { "lineage_node" }
                                ) { kingNode ->
                                    _SuryavanshLineageTreeCard(
                                        node = kingNode,
                                        fontScale = uiState.readerFontScale,
                                        isLastOverall = kingNode.generationNumber == 103
                                    )
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // =============================================================
                // SUB-TAB 1: SATI SHIROMANI MAA JASMA ODAN CHAPTERS
                // =============================================================
                items(
                    items = maaJasmaChapters,
                    key = { it.id },
                    contentType = { "history_chapter" }
                ) { chapter ->
                    _MaaJasmaChapterCard(
                        chapter = chapter,
                        fontScale = uiState.readerFontScale,
                        onReadFull = { onOpenChapter(chapter) }
                    )
                }
            }

            else -> {
                // =============================================================
                // SUB-TAB 2: YUGA HISTORY & GREAT KINGS OF OAD RAJPUT SAMAJ
                // =============================================================
                items(
                    items = yugaHistoryList,
                    key = { it.id },
                    contentType = { "yuga_history" }
                ) { yugaRecord ->
                    _YugaHistoryCard(
                        record = yugaRecord,
                        fontScale = uiState.readerFontScale
                    )
                }

                item(key = "royal_kings_header", contentType = "section_header") {
                    Text(
                        text = "ओड राजपूत समाज के प्रतापी राजा एवं गढ़-नायक",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

                items(
                    items = royalKingsList,
                    key = { it.id },
                    contentType = { "royal_king" }
                ) { kingRecord ->
                    _RoyalKingCard(
                        king = kingRecord,
                        fontScale = uiState.readerFontScale
                    )
                }
            }
        }

        // 4. CALL TO ACTION CARD TO EXPLORE SAMAJ DIRECTORY
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SoftGoldCream),
                border = BorderStroke(1.5.dp, HeritageGold)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "अपने गाँव, शहर और जिले के समाज बंधुओं को खोजें",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = RoyalMaroon,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "राज्य, जिला, तहसील और गाँव के अनुसार डायरेक्टरी और संख्या देखें।",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = onNavigateToDirectory,
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("डायरेक्टरी देखें", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }

    // FULL-SCREEN STORY VIEWER OVERLAY (WITH TOP PROGRESS BAR, UGC SAFETY & PRIVATE VIEW COUNTER)
    if (activeStoryViewerIndex != null) {
        FullScreenStoryViewerDialog(
            stories = uiState.stories,
            initialIndex = activeStoryViewerIndex ?: 0,
            followedAuthorIds = uiState.followedAuthorIds,
            onToggleFollow = onToggleFollowAuthor,
            onStoryViewed = onStoryViewed,
            onOpenUploadStoryModal = {
                activeStoryViewerIndex = null
                showUploadStoryModal = true
            },
            onDismiss = {
                val hostActivity = com.example.ui.components.KeystoreFingerprintExtractor.findActivity(screenContext)
                SafeAdManager.tryShowInterstitialOnTransition(hostActivity, "story_viewer_close") {
                    activeStoryViewerIndex = null
                    com.example.SamajApplication.releaseMemoryCaches(screenContext, clearAds = false)
                }
            },
            verifiedSuperAdminUid = uiState.verifiedSuperAdminUid,
            blueTickMemberIds = uiState.activeBlueTickMemberUids,
            onReportStory = { story, reason ->
                onReportContent("STORY", story.id, story.authorName, reason)
            },
            onBlockStoryAuthor = { story ->
                onBlockUser(story.authorId, story.authorName)
            }
        )
    }

    // 24-HOUR TEMPORARY STORY UPLOAD MODAL ("➕ आपकी स्टोरी")
    if (showUploadStoryModal) {
        UploadStoryModalDialog(
            onPublishStory = { title, subtitle, useMaaJasma, mediaUri, creativeOverlay ->
                onPublishOwnStory(title, subtitle, useMaaJasma, mediaUri, creativeOverlay)
                showUploadStoryModal = false
                activeStoryViewerIndex = 0
            },
            onDismiss = {
                showUploadStoryModal = false
                com.example.SamajApplication.releaseMemoryCaches(screenContext, clearAds = false)
            }
        )
    }

    // MATERIAL 3 BOTTOM SHEET FOR POST COMMENTS
    val postForComments = visiblePosts.find { it.id == activePostIdForComments }
    if (postForComments != null) {
        SocialCommentsBottomSheet(
            contentTitle = postForComments.bannerTitleHindi,
            comments = postForComments.comments,
            onSendComment = { text -> onAddPostComment(postForComments.id, text) },
            onDismiss = {
                val hostActivity = com.example.ui.components.KeystoreFingerprintExtractor.findActivity(screenContext)
                SafeAdManager.tryShowInterstitialOnTransition(hostActivity, "post_detail_close") {
                    activePostIdForComments = null
                    com.example.SamajApplication.releaseMemoryCaches(screenContext, clearAds = false)
                }
            },
            onReportComment = { comment, reason ->
                onReportContent("COMMENT", comment.id, comment.authorName, reason)
            },
            onBlockCommentAuthor = { comment ->
                locallyBlockedAuthorNames = locallyBlockedAuthorNames + comment.authorName
                onBlockUser("", comment.authorName)
            },
            verifiedSuperAdminUid = uiState.verifiedSuperAdminUid,
            blueTickMemberIds = uiState.activeBlueTickMemberUids
        )
    }

    // MATERIAL 3 BOTTOM SHEET FOR REEL COMMENTS
    val reelForComments = visibleReels.find { it.id == activeReelIdForComments }
    if (reelForComments != null) {
        SocialCommentsBottomSheet(
            contentTitle = reelForComments.reelTitleHindi,
            comments = reelForComments.comments,
            onSendComment = { text -> onAddReelComment(reelForComments.id, text) },
            onDismiss = { activeReelIdForComments = null },
            onReportComment = { comment, reason ->
                onReportContent("COMMENT", comment.id, comment.authorName, reason)
            },
            onBlockCommentAuthor = { comment ->
                locallyBlockedAuthorNames = locallyBlockedAuthorNames + comment.authorName
                onBlockUser("", comment.authorName)
            },
            verifiedSuperAdminUid = uiState.verifiedSuperAdminUid,
            blueTickMemberIds = uiState.activeBlueTickMemberUids
        )
    }

    // FULL CHAPTER READER DIALOG FOR MAA JASMA CHAPTERS
    if (uiState.activeChapterDialog != null) {
        val chapter = uiState.activeChapterDialog
        Dialog(
            onDismissRequest = { onOpenChapter(null) },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .padding(vertical = 24.dp),
                shape = RoundedCornerShape(24.dp),
                color = CardPureWhite,
                border = BorderStroke(2.dp, HeritageGold)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            color = SoftGoldCream,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, HeritageGold)
                        ) {
                            Text(
                                text = "अध्याय ${chapter.chapterNumber} • ${chapter.eraBadge}",
                                color = DeepSaffron,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        IconButton(onClick = { onOpenChapter(null) }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = RoyalMaroon
                            )
                        }
                    }

                    Text(
                        text = chapter.titleHindi,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = chapter.subtitleHindi,
                        style = MaterialTheme.typography.bodyMedium.copy(color = DeepSaffron)
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = HeritageGold
                    )

                    chapter.paragraphs.forEach { para ->
                        Text(
                            text = para,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = (15.5f * uiState.readerFontScale).sp,
                                lineHeight = (24f * uiState.readerFontScale).sp,
                                color = TextDarkBrown
                            ),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Surface(
                        color = SoftGoldCream,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, HeritageGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "✦ ${chapter.keyHighlight}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = RoyalMaroon,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { onOpenChapter(null) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("बंद करें (Close Reader)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Search Bar, Quick King Chips ("रघु", "राम", "भगीरथ", "हरिश्चंद्र"), and 4-Part Era Filter Bar
 */
@Composable
private fun _LineageSearchAndEraFilterControls(
    searchQuery: String,
    selectedEra: LineageEraPart?,
    totalMatching: Int,
    onSearchQueryChange: (String) -> Unit,
    onSelectEra: (LineageEraPart?) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.5.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.WbSunny,
                        contentDescription = null,
                        tint = DeepSaffron,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "सूर्यवंश-रघुवंश १०३ पीढ़ी वंशावली",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }

                Surface(
                    color = SoftGoldCream,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, HeritageGold)
                ) {
                    Text(
                        text = "$totalMatching / 103 राजा",
                        color = DeepSaffron,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Search Bar for King's Name or Generation Number
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lineage_search_input"),
                placeholder = {
                    Text(
                        text = "राजा का नाम या पीढ़ी खोजें (उदा. रघु, राम, भगीरथ, हरिश्चंद्र)...",
                        fontSize = 12.8.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Lineage",
                        tint = SaffronPrimary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear Search"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = HeritageGold,
                    focusedContainerColor = SoftGoldCream.copy(alpha = 0.25f)
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Search Suggestion Pills for Famous Ancestors
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "प्रमुख खोज:",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMutedBrown
                )
                val quickTags = listOf(
                    "सभी 103" to "",
                    "1. ब्रह्मा जी" to "ब्रह्मा",
                    "6. इक्ष्वाकु" to "इक्ष्वाकु",
                    "37. हरिश्चंद्र" to "हरिश्चंद्र",
                    "49. भगीरथ" to "भगीरथ",
                    "68. रघु" to "रघु",
                    "71. श्री राम" to "श्री राम",
                    "101. वृहदबल" to "वृहदबल",
                    "103. सुमित्र" to "सुमित्र"
                )
                quickTags.forEach { (label, tagQuery) ->
                    val isSelected = searchQuery == tagQuery && (tagQuery.isNotEmpty() || searchQuery.isEmpty())
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSearchQueryChange(tagQuery) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) RoyalMaroon else SoftGoldCream,
                        border = BorderStroke(1.dp, HeritageGold)
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else RoyalMaroon,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 4 Era Part Filter Chips (भाग १, भाग २, भाग ३, भाग ४)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedEra == null,
                    onClick = { onSelectEra(null) },
                    label = { Text("सभी 4 भाग (1-103)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SaffronPrimary,
                        selectedLabelColor = Color.White
                    )
                )
                LineageEraPart.entries.forEach { era ->
                    FilterChip(
                        selected = selectedEra == era,
                        onClick = { onSelectEra(if (selectedEra == era) null else era) },
                        label = {
                            Text(
                                text = "भाग ${era.partNumber} (${era.rangeLabel})",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaffronPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }
    }
}

/**
 * Crisp Era Section Header (भाग १, भाग २, भाग ३, भाग ४)
 */
@Composable
private fun _LineageEraSectionHeader(
    eraPart: LineageEraPart,
    matchingCount: Int,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onToggleExpand() }
            .testTag("lineage_era_header_${eraPart.partNumber}"),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.8.dp, HeritageGold),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(BrightGold)
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccountTree,
                    contentDescription = null,
                    tint = DeepMaroon,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = eraPart.titleHindi,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${eraPart.rangeLabel} • ${eraPart.subtitleHindi}",
                    color = SoftGoldCream,
                    fontSize = 11.8.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    color = Color.Black.copy(alpha = 0.28f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BrightGold)
                ) {
                    Text(
                        text = "$matchingCount पीढ़ी",
                        color = BrightGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Expand or Collapse Era",
                    tint = BrightGold,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

/**
 * Family Tree Card for each of the 103 Suryavansh-Raghuvansh Kings:
 * - Saffron/Gold borders, subtle cream/white card
 * - Main Name (bold, large font)
 * - "पिता: [Father's Name]" inside a soft light-maroon badge
 * - "पुत्र: [Son's Name]" inside a soft light-gold/saffron badge
 * - Special historical note banner where applicable
 */
@Composable
private fun _SuryavanshLineageTreeCard(
    node: SuryavanshKingNode,
    fontScale: Float,
    isLastOverall: Boolean
) {
    val isMilestoneKing = node.generationNumber in setOf(1, 4, 5, 6, 37, 45, 49, 68, 70, 71, 72, 101, 103)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Left Family Tree Timeline Column (Generation Badge + Vertical Connector)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(46.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isMilestoneKing) {
                            Brush.linearGradient(colors = listOf(DeepMaroon, SaffronPrimary))
                        } else {
                            Brush.linearGradient(colors = listOf(SaffronPrimary, KesariyaSaffron))
                        }
                    )
                    .border(
                        width = if (isMilestoneKing) 2.dp else 1.4.dp,
                        color = if (isMilestoneKing) BrightGold else HeritageGold,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#${node.generationNumber}",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
            }

            if (!isLastOverall) {
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .height(78.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(SaffronPrimary, HeritageGold.copy(alpha = 0.45f))
                            )
                        )
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Right Royal Family Tree Card
        Card(
            modifier = Modifier
                .weight(1f)
                .testTag("lineage_card_${node.generationNumber}"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isMilestoneKing) Color(0xFFFFFBF2) else CardPureWhite
            ),
            border = BorderStroke(
                width = if (isMilestoneKing) 1.8.dp else 1.2.dp,
                color = if (isMilestoneKing) SaffronPrimary else HeritageGold
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = if (isMilestoneKing) 4.dp else 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Top Row: Main King Name (Bold, Large Font) + Generation Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${node.generationNumber}. ${node.nameHindi}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = (17.5f * fontScale).sp
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Surface(
                        color = SoftGoldCream,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.8.dp, HeritageGold)
                    ) {
                        Text(
                            text = "पीढ़ी ${node.generationNumber}",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepSaffron,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Hierarchical Relationship Badges:
                // 1) "पिता: [Father's Name]" in soft light-maroon badge
                // 2) "पुत्र: [Son's Name]" in soft light-gold/saffron badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Father Badge (Soft Light-Maroon)
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = SoftMaroonBadgeBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SoftMaroonBadgeBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "पिता (Father)",
                                fontSize = 10.sp,
                                color = RoyalMaroon.copy(alpha = 0.75f),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "पिता: ${node.fatherNameHindi}",
                                fontSize = (12.5f * fontScale).sp,
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    // Son Badge (Soft Light-Gold / Saffron)
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = SoftGoldBadgeBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SoftGoldBadgeBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "पुत्र (Son / Successor)",
                                fontSize = 10.sp,
                                color = DeepSaffron.copy(alpha = 0.85f),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "पुत्र: ${node.sonNameHindi}",
                                fontSize = (12.5f * fontScale).sp,
                                color = DeepSaffron,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // Quick Historical Note (where applicable)
                if (!node.specialNoteHindi.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = if (isMilestoneKing) SoftGoldCream else Color(0xFFFAF6F0),
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(
                            width = 0.9.dp,
                            color = if (isMilestoneKing) SaffronPrimary.copy(alpha = 0.6f) else HeritageGold.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (isMilestoneKing) DeepSaffron else RoyalMaroon,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = node.specialNoteHindi,
                                fontSize = (12f * fontScale).sp,
                                color = if (isMilestoneKing) RoyalMaroon else TextDarkBrown,
                                fontWeight = if (isMilestoneKing) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun _HeroMetricItem(count: String, label: String) {
    Column {
        Text(
            text = count,
            color = BrightGold,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.88f),
            fontSize = 10.5.sp
        )
    }
}

@Composable
private fun _MaaJasmaChapterCard(
    chapter: HistoryChapter,
    fontScale: Float,
    onReadFull: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onReadFull() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.4.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(SaffronPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${chapter.chapterNumber}",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = chapter.eraBadge,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = DeepSaffron,
                            fontSize = 12.sp
                        )
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = "Read Chapter",
                    tint = RoyalMaroon,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = chapter.titleHindi,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = RoyalMaroon,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (17f * fontScale).sp
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = chapter.subtitleHindi,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = DeepSaffron,
                    fontWeight = FontWeight.SemiBold
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            chapter.paragraphs.forEach { para ->
                Text(
                    text = para,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = (14.5f * fontScale).sp,
                        lineHeight = (22f * fontScale).sp,
                        color = TextDarkBrown
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Surface(
                color = SoftGoldCream,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, HeritageGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = DeepSaffron,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = chapter.keyHighlight,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = RoyalMaroon,
                            fontWeight = FontWeight.Bold,
                            fontSize = (12.5f * fontScale).sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun _YugaHistoryCard(
    record: YugaHistoryRecord,
    fontScale: Float
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.4.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SoftGoldCream)
                        .border(1.dp, HeritageGold, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.HistoryEdu,
                        contentDescription = null,
                        tint = DeepSaffron
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = record.yugaNameHindi,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = (16.5f * fontScale).sp
                        )
                    )
                    Text(
                        text = record.periodSubtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = DeepSaffron,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = HeritageGold.copy(alpha = 0.5f)
            )

            Text(
                text = record.headline,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = RoyalMaroon,
                    fontWeight = FontWeight.Bold,
                    fontSize = (14.5f * fontScale).sp
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = record.description,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = (14f * fontScale).sp,
                    lineHeight = (21.5f * fontScale).sp,
                    color = TextDarkBrown
                )
            )

            Spacer(modifier = Modifier.height(10.dp))
            record.keyContributions.forEach { point ->
                Row(
                    modifier = Modifier.padding(vertical = 3.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = SaffronPrimary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = point,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = (13.2f * fontScale).sp,
                            color = TextDarkBrown,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun _RoyalKingCard(
    king: RoyalKingRecord,
    fontScale: Float
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.5.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(colors = listOf(RoyalMaroon, DeepSaffron))
                        )
                        .border(1.5.dp, HeritageGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = BrightGold
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = king.kingName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = (16.5f * fontScale).sp
                        )
                    )
                    Text(
                        text = "${king.dynastyTitle} • ${king.era}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = DeepSaffron,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = king.legacySummary,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = (14f * fontScale).sp,
                    lineHeight = (21f * fontScale).sp,
                    color = TextDarkBrown
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = SoftGoldCream,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, HeritageGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalance,
                        contentDescription = null,
                        tint = RoyalMaroon,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "प्रमुख क्षेत्र एवं स्थापत्य: ${king.reignRegion} (${king.monumentsAndForts})",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 12.2.sp,
                            color = TextMutedBrown,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun _RemoteAnnouncementBanner(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.4.dp, BrightGold),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("remote_announcement_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(DeepMaroon, RoyalMaroon)))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = BrightGold.copy(alpha = 0.2f),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "घोषणा",
                        tint = BrightGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = text,
                color = Color.White,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 17.sp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun _RemoteCustomSectionsList(
    sections: List<com.example.model.CustomRemoteSection>,
    onSectionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        sections.forEach { section ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(1.2.dp, HeritageGold),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSectionClick(section.targetUrlOrRoute) }
                    .testTag("remote_custom_card_${section.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = RoyalMaroon,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = remoteSectionIconVector(section.iconName),
                                contentDescription = section.title,
                                tint = BrightGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = section.title,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (section.subtitle.isNotBlank()) {
                            Text(
                                text = section.subtitle,
                                fontSize = 11.5.sp,
                                color = TextMutedBrown,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "खोलें",
                        tint = DeepSaffron,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun _DynamicModulesCardsList(
    modules: List<com.example.model.DynamicModule>,
    onModuleClick: (com.example.model.DynamicModule) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        modules.sortedBy { it.order }.forEach { module ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(1.3.dp, BrightGold),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onModuleClick(module) }
                    .testTag("dynamic_module_card_${module.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = RoyalMaroon,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = remoteSectionIconVector(module.iconName),
                                contentDescription = module.title,
                                tint = BrightGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = module.title,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalMaroon,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Surface(
                                color = Color(0xFFFFF8E1),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(0.8.dp, HeritageGold)
                            ) {
                                Text(
                                    text = module.resolvedTemplate().badge,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepSaffron,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        if (module.subtitle.isNotBlank()) {
                            Text(
                                text = module.subtitle,
                                fontSize = 11.5.sp,
                                color = TextMutedBrown,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "खोलें",
                        tint = DeepSaffron,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

