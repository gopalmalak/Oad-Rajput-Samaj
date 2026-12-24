package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.model.SocialComment
import com.example.model.SocialPost
import com.example.model.SocialReel
import com.example.model.SocialStory
import com.example.ui.components.CommunityGuidelinesAgreementCheckbox
import com.example.ui.components.InAppVideoPlayerBox
import com.example.ui.components.SafeNativeAd
import com.example.ui.components.FullScreenReelNativeAd
import com.example.ui.components.MaaJasmaDivinePortraitFrame
import com.example.ui.components.MemberVerificationBadge
import com.example.ui.components.RobustRemoteMediaImage
import com.example.ui.components.RoyalMemberAvatar
import com.example.ui.components.SuperAdminIdentity
import com.example.ui.components.SuperAdminVerifiedBadge
import com.example.ui.components.UgcThreeDotsMenuButton
import com.example.ui.components.isRenderableMediaUrl
import com.example.ui.components.isVideoMediaUrl
import com.example.ui.components.toCoilImageModel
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
import kotlinx.coroutines.delay

private val LikeRedColor = Color(0xFFE53935)
private val FollowOutlineGrey = Color(0xFF787572)

// ============================================================================
// 1. STORIES ROW (TOP OF HOME SCREEN) + FULL-SCREEN STORY OVERLAY + 24H UPLOAD
// ============================================================================

@Composable
fun SocialStoriesRowSection(
    stories: List<SocialStory>,
    followedAuthorIds: Set<String>,
    onOpenStoryIndex: (Int) -> Unit,
    onOpenUploadStoryModal: () -> Unit,
    onNavigateToProfileDashboard: () -> Unit,
    followersCount: Int,
    followingCount: Int,
    liveViewerCount: Int = 156,
    onJoinLiveStream: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardPureWhite)
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
                .testTag("social_stories_row"),
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(stories, key = { _, s -> s.id }) { index, story ->
                _StoryAvatarCircleItem(
                    story = story,
                    onClick = { onOpenStoryIndex(index) },
                    onPlusBadgeClick = {
                        if (story.isOwnStory) {
                            onOpenUploadStoryModal()
                        } else {
                            onOpenStoryIndex(index)
                        }
                    }
                )
            }
        }
        HorizontalDivider(color = HeritageGold.copy(alpha = 0.22f), thickness = 0.8.dp)
    }
}

@Composable
fun DedicatedSamajStoriesScreen(
    stories: List<SocialStory>,
    followedAuthorIds: Set<String>,
    followersCount: Int,
    followingCount: Int,
    onOpenStoryIndex: (Int) -> Unit,
    onOpenUploadStoryModal: () -> Unit,
    onToggleFollow: (String) -> Unit,
    onNavigateToProfileDashboard: () -> Unit,
    onBackToReelsPlayer: (() -> Unit)? = null,
    verifiedSuperAdminUid: String = SuperAdminIdentity.OFFICIAL_SUPER_ADMIN_UID,
    blueTickMemberIds: Set<String> = emptySet(),
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CardPureWhite)
            .testTag("dedicated_samaj_stories_screen"),
        contentPadding = PaddingValues(bottom = 84.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "स्टोरीज़",
                    color = RoyalMaroon,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBackToReelsPlayer != null) {
                        OutlinedButton(
                            onClick = onBackToReelsPlayer,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("back_to_reels_player_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayCircleFilled,
                                contentDescription = "Reels",
                                tint = SaffronPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("रील्स", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = RoyalMaroon)
                        }
                    }
                    Button(
                        onClick = onOpenUploadStoryModal,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("dedicated_upload_story_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Story",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("जोड़ें", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            SocialStoriesRowSection(
                stories = stories,
                followedAuthorIds = followedAuthorIds,
                onOpenStoryIndex = onOpenStoryIndex,
                onOpenUploadStoryModal = onOpenUploadStoryModal,
                onNavigateToProfileDashboard = onNavigateToProfileDashboard,
                followersCount = followersCount,
                followingCount = followingCount
            )
        }

        itemsIndexed(stories, key = { _, s -> "card_${s.id}" }) { index, story ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenStoryIndex(index) }
                    .testTag("dedicated_story_card_${story.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoyalMemberAvatar(
                        initials = story.authorName.replace("➕", "").trim().firstOrNull()?.toString() ?: "ओ",
                        size = 48.dp,
                        avatarStyleId = story.avatarStyleId
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = story.authorName,
                                color = RoyalMaroon,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            val isStorySuperAdmin = SuperAdminIdentity.isSuperAdminUid(story.authorId, verifiedSuperAdminUid)
                            val isStoryBlueTick = story.authorId in blueTickMemberIds
                            if (isStorySuperAdmin || isStoryBlueTick) {
                                Spacer(modifier = Modifier.width(4.dp))
                                MemberVerificationBadge(
                                    isSuperAdmin = isStorySuperAdmin,
                                    hasBlueTick = isStoryBlueTick,
                                    iconSize = 13.dp,
                                    superAdminTestTag = "story_card_super_admin_badge_${story.id}",
                                    blueTickTestTag = "story_card_blue_tick_badge_${story.id}"
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = story.timeAgo,
                                color = TextMutedBrown,
                                fontSize = 11.5.sp
                            )
                        }
                        if (story.titleHindi.isNotBlank()) {
                            Text(
                                text = story.titleHindi,
                                color = TextDarkBrown,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (!story.isOwnStory) {
                        DynamicFollowButton(
                            isFollowing = story.authorId in followedAuthorIds,
                            onClick = { onToggleFollow(story.authorId) },
                            compact = true
                        )
                    } else {
                        IconButton(onClick = onOpenUploadStoryModal) {
                            Icon(
                                imageVector = Icons.Default.AddAPhoto,
                                contentDescription = "Add Story",
                                tint = SaffronPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                HorizontalDivider(
                    color = HeritageGold.copy(alpha = 0.18f),
                    thickness = 0.6.dp,
                    modifier = Modifier.padding(start = 74.dp)
                )
            }
        }
    }
}

@Composable
private fun _StoryAvatarCircleItem(
    story: SocialStory,
    onClick: () -> Unit,
    onPlusBadgeClick: () -> Unit
) {
    val ringBrush = if (story.isViewed && !story.isOwnStory) {
        Brush.linearGradient(
            colors = listOf(Color(0xFFBDBDBD), Color(0xFF9E9E9E))
        )
    } else {
        // Colorful Instagram-style Royal Saffron -> Magenta -> Bright Gold gradient border
        Brush.sweepGradient(
            colors = listOf(
                Color(0xFFFF6F00),
                Color(0xFFD81B60),
                Color(0xFFFFD54F),
                Color(0xFFC62828),
                Color(0xFFFF6F00)
            )
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(78.dp)
            .clickable { onClick() }
            .testTag("story_item_${story.id}")
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(ringBrush)
                    .padding(3.dp)
                    .clip(CircleShape)
                    .background(CardPureWhite)
                    .padding(2.5.dp),
                contentAlignment = Alignment.Center
            ) {
                if (story.useMaaJasmaPhoto) {
                    Image(
                        painter = painterResource(id = R.drawable.img_maa_jasma_shrine),
                        contentDescription = story.authorName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                } else {
                    RoyalMemberAvatar(
                        initials = story.authorName.replace("➕", "").trim().firstOrNull()?.toString() ?: "ओ",
                        size = 60.dp,
                        isVerified = false,
                        avatarStyleId = story.avatarStyleId
                    )
                }
            }

            if (story.isOwnStory) {
                Surface(
                    shape = CircleShape,
                    color = SaffronPrimary,
                    border = BorderStroke(2.dp, Color.White),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onPlusBadgeClick() }
                        .testTag("story_upload_plus_badge")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Upload 24h Story",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = story.authorName,
            fontSize = 11.5.sp,
            fontWeight = if (story.isOwnStory) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = if (story.isOwnStory) DeepSaffron else TextDarkBrown,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun FullScreenStoryViewerDialog(
    stories: List<SocialStory>,
    initialIndex: Int,
    followedAuthorIds: Set<String>,
    onToggleFollow: (String) -> Unit,
    onStoryViewed: (String) -> Unit,
    onOpenUploadStoryModal: () -> Unit,
    onDismiss: () -> Unit,
    verifiedSuperAdminUid: String = SuperAdminIdentity.OFFICIAL_SUPER_ADMIN_UID,
    blueTickMemberIds: Set<String> = emptySet(),
    onReportStory: ((SocialStory, String) -> Unit)? = null,
    onBlockStoryAuthor: ((SocialStory) -> Unit)? = null
) {
    var currentIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, (stories.size - 1).coerceAtLeast(0))) }
    val currentStory = stories.getOrNull(currentIndex) ?: return

    var progress by remember(currentIndex) { mutableStateOf(0f) }
    val isCurrentStoryVideo = isVideoMediaUrl(currentStory.mediaUrl, currentStory.mediaType) && isRenderableMediaUrl(currentStory.mediaUrl)
    var isStoryVideoPlaying by remember(currentStory.id) { mutableStateOf(true) }
    var isStoryVideoBuffering by remember(currentStory.id) { mutableStateOf(isCurrentStoryVideo) }

    LaunchedEffect(currentStory.id, isCurrentStoryVideo) {
        onStoryViewed(currentStory.id)
        progress = 0f
        val totalTicks = if (isCurrentStoryVideo) 150 else 55
        var tick = 0
        while (tick < totalTicks) {
            delay(100)
            if (!isCurrentStoryVideo || (isStoryVideoPlaying && !isStoryVideoBuffering)) {
                tick++
                progress = tick / totalTicks.toFloat()
            }
        }
        if (currentIndex < stories.lastIndex) {
            currentIndex++
        } else {
            onDismiss()
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 80, easing = FastOutSlowInEasing),
        label = "story_progress"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val hasRealStoryMedia = isRenderableMediaUrl(currentStory.mediaUrl)
        val isStoryVideo = isVideoMediaUrl(currentStory.mediaUrl, currentStory.mediaType)
        val cleanStoryTitle = remember(currentStory.titleHindi) {
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(currentStory.titleHindi)
        }
        val cleanStorySubtitle = remember(currentStory.subtitleHindi) {
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(currentStory.subtitleHindi)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = when (currentStory.visualThemeId % 4) {
                            0 -> listOf(Color(0xFF1F060A), DeepMaroon, Color(0xFF120406))
                            1 -> listOf(Color(0xFF170B2B), Color(0xFF3A1344), Color(0xFF120406))
                            2 -> listOf(Color(0xFF0C2218), Color(0xFF1B4332), Color(0xFF120406))
                            else -> listOf(Color(0xFF2E1604), DeepSaffron, Color(0xFF120406))
                        }
                    )
                )
                .testTag("fullscreen_story_overlay")
        ) {
            // 1. FULL-SCREEN EDGE-TO-EDGE STORY MEDIA + SAVED FILTER & OVERLAYS + STREAMING MUSIC
            val storyFilter = remember(currentStory.mediaFilterId) {
                com.example.ui.components.MediaVisualFilter.fromId(currentStory.mediaFilterId)
            }
            val hasStoryMusic = currentStory.audioPreviewUrl.isNotBlank()
            var isStoryMusicMuted by remember(currentStory.id) { mutableStateOf(false) }

            if (hasStoryMusic) {
                com.example.ui.components.BackgroundMusicStreamPlayer(
                    audioUrl = currentStory.audioPreviewUrl,
                    isPlaying = !isStoryVideo || isStoryVideoPlaying,
                    isMuted = isStoryMusicMuted,
                    loop = true
                )
            }

            if (hasRealStoryMedia) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    if (isStoryVideo) {
                        androidx.compose.runtime.key(currentStory.id, currentStory.mediaUrl) {
                            InAppVideoPlayerBox(
                                videoUrl = currentStory.mediaUrl,
                                autoPlay = true,
                                loop = true,
                                showControls = true,
                                muteButtonAtTopStart = false,
                                forceMuteOriginalAudio = hasStoryMusic,
                                resizeModeFit = true,
                                onPlayStateChanged = { isStoryVideoPlaying = it },
                                onBufferingChanged = { isStoryVideoBuffering = it },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        RobustRemoteMediaImage(
                            url = currentStory.mediaUrl,
                            contentDescription = cleanStoryTitle.ifBlank { "स्टोरी" },
                            contentScale = ContentScale.Fit,
                            colorFilter = storyFilter.toColorFilter(),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            } else if (currentStory.useMaaJasmaPhoto) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_maa_jasma_shrine),
                        contentDescription = cleanStoryTitle.ifBlank { "स्टोरी" },
                        contentScale = ContentScale.Fit,
                        colorFilter = storyFilter.toColorFilter(),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Saved visual filter tint (for video / gradient stories) + saved Emoji & Text sticker overlay
            com.example.ui.components.MediaCreativeOverlayLayer(
                mediaFilterId = currentStory.mediaFilterId,
                overlayText = currentStory.overlayText,
                overlayEmoji = currentStory.overlayEmoji,
                overlayTextColorHex = currentStory.overlayTextColorHex,
                overlayPosition = currentStory.overlayPosition,
                applyVideoTintOverlay = isStoryVideo || (!hasRealStoryMedia && !currentStory.useMaaJasmaPhoto),
                topPaddingDp = 110,
                bottomPaddingDp = 130
            )

            // Lightweight top & bottom gradient scrims (keeps center media bright & crisp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.42f), Color.Transparent)
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.60f))
                        )
                    )
            )

            // Invisible Instagram-style left/right tap zones for Prev / Next story (disabled over video player controls)
            if (!isStoryVideo) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .weight(0.32f)
                            .fillMaxHeight()
                            .clickable {
                                if (currentIndex > 0) currentIndex-- else progress = 0f
                            }
                    )
                    Box(
                        modifier = Modifier
                            .weight(0.68f)
                            .fillMaxHeight()
                            .clickable {
                                if (currentIndex < stories.lastIndex) currentIndex++ else onDismiss()
                            }
                    )
                }
            }

            // Center text-only story typography (only when no photo/video)
            if (!hasRealStoryMedia && !currentStory.useMaaJasmaPhoto) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (cleanStoryTitle.isNotBlank()) {
                        Text(
                            text = cleanStoryTitle,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            lineHeight = 32.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    if (cleanStorySubtitle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = cleanStorySubtitle,
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // 2. TOP OVERLAY: THIN PROGRESS BARS + COMPACT CREATOR ROW + CLOSE
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    stories.forEachIndexed { idx, _ ->
                        val barProgress = when {
                            idx < currentIndex -> 1f
                            idx == currentIndex -> animatedProgress
                            else -> 0f
                        }
                        LinearProgressIndicator(
                            progress = { barProgress },
                            modifier = Modifier
                                .weight(1f)
                                .height(2.5.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.35f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoyalMemberAvatar(
                        initials = currentStory.authorName.replace("➕", "").trim().firstOrNull()?.toString() ?: "ओ",
                        size = 36.dp,
                        avatarStyleId = currentStory.avatarStyleId
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (currentStory.isOwnStory) "आपकी स्टोरी" else currentStory.authorName,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            val isViewerSuperAdmin = SuperAdminIdentity.isSuperAdminUid(currentStory.authorId, verifiedSuperAdminUid)
                            val isViewerBlueTick = currentStory.authorId in blueTickMemberIds
                            if (isViewerSuperAdmin || isViewerBlueTick) {
                                Spacer(modifier = Modifier.width(4.dp))
                                MemberVerificationBadge(
                                    isSuperAdmin = isViewerSuperAdmin,
                                    hasBlueTick = isViewerBlueTick,
                                    iconSize = 13.dp,
                                    onDarkBackground = true,
                                    superAdminTestTag = "story_viewer_super_admin_badge_${currentStory.id}",
                                    blueTickTestTag = "story_viewer_blue_tick_badge_${currentStory.id}"
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = currentStory.timeAgo,
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 11.5.sp
                            )
                        }
                    }

                    if (!currentStory.isOwnStory) {
                        DynamicFollowButton(
                            isFollowing = currentStory.authorId in followedAuthorIds,
                            onClick = { onToggleFollow(currentStory.authorId) },
                            compact = true,
                            onDarkBackground = true,
                            testTag = "story_follow_button"
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        if (onReportStory != null || onBlockStoryAuthor != null) {
                            UgcThreeDotsMenuButton(
                                targetContentLabel = "स्टोरी: ${cleanStoryTitle.ifBlank { currentStory.authorName }}",
                                targetUserName = currentStory.authorName,
                                onReportSubmitted = { reason ->
                                    val isCsae = reason.contains("Child Safety", ignoreCase = true) ||
                                        reason.contains("CSAE", ignoreCase = true) ||
                                        reason.contains("बच्चों की सुरक्षा")
                                    val flaggedReason = if (isCsae && !reason.startsWith("[URGENT CSAE")) {
                                        "[URGENT CSAE • सर्वोच्च प्राथमिकता] $reason"
                                    } else {
                                        reason
                                    }
                                    onReportStory?.invoke(currentStory, flaggedReason)
                                },
                                onBlockUserConfirmed = {
                                    onBlockStoryAuthor?.invoke(currentStory)
                                    onDismiss()
                                },
                                iconTint = Color.White,
                                containerColor = Color.Black.copy(alpha = 0.38f),
                                testTagPrefix = "story_ugc_menu_${currentStory.id}"
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_story_overlay_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Story",
                            tint = Color.White
                        )
                    }
                }

                // Attached Music Pill under Story Header (tap speaker to mute/unmute)
                if (hasStoryMusic || currentStory.audioTrackName.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    com.example.ui.components.AttachedMusicBadgePill(
                        trackName = currentStory.audioTrackName.ifBlank { "म्यूज़िक" },
                        artistName = currentStory.audioArtistName,
                        artworkUrl = currentStory.audioArtworkUrl,
                        isMuted = isStoryMusicMuted,
                        onToggleMute = if (hasStoryMusic) ({ isStoryMusicMuted = !isStoryMusicMuted }) else null,
                        modifier = Modifier.testTag("story_music_pill_${currentStory.id}")
                    )
                }
            }

            // 3. BOTTOM OVERLAY: CLEAN CAPTION + MINIMAL VIEW COUNT
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if ((hasRealStoryMedia || currentStory.useMaaJasmaPhoto) && (cleanStoryTitle.isNotBlank() || cleanStorySubtitle.isNotBlank())) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (cleanStoryTitle.isNotBlank()) {
                            Text(
                                text = cleanStoryTitle,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (cleanStorySubtitle.isNotBlank() && cleanStorySubtitle != cleanStoryTitle) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = cleanStorySubtitle,
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.Black.copy(alpha = 0.42f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("story_private_view_counter")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = "Views",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${currentStory.viewsCount}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    if (currentStory.isOwnStory) {
                        Surface(
                            color = SaffronPrimary,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.clickable {
                                onDismiss()
                                onOpenUploadStoryModal()
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddAPhoto,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("नई स्टोरी", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UploadStoryModalDialog(
    onPublishStory: (
        title: String,
        subtitle: String,
        useMaaJasmaPhoto: Boolean,
        mediaUri: String?,
        creativeOverlay: com.example.ui.components.MediaCreativeOverlayConfig
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var storyTitle by remember { mutableStateOf("") }
    var storySubtitle by remember { mutableStateOf("") }
    var includeMaaJasmaPhoto by remember { mutableStateOf(false) }
    var selectedStoryMediaUri by remember { mutableStateOf<String?>(null) }
    var creativeOverlay by remember { mutableStateOf(com.example.ui.components.MediaCreativeOverlayConfig()) }
    var acceptedGuidelines by remember { mutableStateOf(true) }

    val storyMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedStoryMediaUri = uri.toString()
            includeMaaJasmaPhoto = false
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardPureWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "नई स्टोरी",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = RoyalMaroon)
                    }
                }

                // Instagram-style Live Preview + Filter / Emoji / Text Overlay Editor
                com.example.ui.components.InstagramStyleMediaEditorSection(
                    mediaUri = selectedStoryMediaUri,
                    useMaaJasmaPhoto = includeMaaJasmaPhoto,
                    previewAspectRatio = 0.9f,
                    config = creativeOverlay,
                    onConfigChange = { creativeOverlay = it },
                    onPickMediaClick = {
                        runCatching {
                            storyMediaPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                            )
                        }
                    },
                    onRemoveMediaClick = { selectedStoryMediaUri = null },
                    enableMusicPicker = true,
                    testTagPrefix = "story_modal_editor"
                )

                OutlinedTextField(
                    value = storyTitle,
                    onValueChange = { storyTitle = it },
                    placeholder = { Text("शीर्षक लिखें...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = storySubtitle,
                    onValueChange = { storySubtitle = it },
                    placeholder = { Text("कैप्शन लिखें...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "माता जसमा दर्शन फोटो",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RoyalMaroon
                    )
                    Switch(
                        checked = includeMaaJasmaPhoto,
                        onCheckedChange = {
                            includeMaaJasmaPhoto = it
                            if (it) selectedStoryMediaUri = null
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = SaffronPrimary
                        )
                    )
                }

                CommunityGuidelinesAgreementCheckbox(
                    isAccepted = acceptedGuidelines,
                    onAcceptedChange = { acceptedGuidelines = it },
                    testTag = "story_modal_guidelines_checkbox"
                )

                Button(
                    onClick = {
                        val finalTitle = storyTitle.trim().ifBlank { "॥ जय माता जसमा ओडन ॥" }
                        onPublishStory(finalTitle, storySubtitle.trim(), includeMaaJasmaPhoto, selectedStoryMediaUri, creativeOverlay)
                    },
                    enabled = acceptedGuidelines,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("publish_story_confirm_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                ) {
                    Text("स्टोरी डालें", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

// ============================================================================
// 2. DYNAMIC FOLLOW / UNFOLLOW BUTTON (USED ON PROFILE, POSTS, REELS & STORIES)
// ============================================================================

@Composable
fun DynamicFollowButton(
    isFollowing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onDarkBackground: Boolean = false,
    testTag: String = "dynamic_follow_button"
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            isFollowing && onDarkBackground -> Color.White.copy(alpha = 0.16f)
            isFollowing -> Color(0xFFF3EFEA)
            else -> SaffronPrimary
        },
        label = "follow_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            isFollowing && onDarkBackground -> Color.White
            isFollowing -> FollowOutlineGrey
            else -> Color.White
        },
        label = "follow_content"
    )
    val borderColor = when {
        isFollowing && onDarkBackground -> Color.White.copy(alpha = 0.65f)
        isFollowing -> FollowOutlineGrey
        else -> DeepSaffron
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.2.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 10.dp else 13.dp,
                vertical = if (compact) 5.dp else 7.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isFollowing) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(if (compact) 13.dp else 15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = if (isFollowing) "फॉलोइंग" else "फॉलो करें",
                color = contentColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (compact) 11.5.sp else 12.5.sp
            )
        }
    }
}

// ============================================================================
// 3. TIMELINE FEED POST CARD (PROFILE HEADER + FOLLOW + VISUAL POST + LIKE/COMMENT)
// ============================================================================

@Composable
fun SocialTimelinePostCard(
    post: SocialPost,
    isFollowingAuthor: Boolean,
    onToggleFollow: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onSharePost: () -> Unit,
    onOpenReelsPlayer: () -> Unit,
    onReportPost: (reason: String) -> Unit = {},
    onBlockPostAuthor: () -> Unit = {},
    canEditDelete: Boolean = false,
    onEditPost: ((title: String, subtitle: String, caption: String, newMediaUri: String?) -> Unit)? = null,
    onDeletePost: (() -> Unit)? = null,
    authorPhotoUrl: String? = null,
    isSuperAdminAuthor: Boolean = false,
    isBlueTickAuthor: Boolean = false
) {
    var showEditPostDialog by remember { mutableStateOf(false) }
    var showDeletePostConfirmDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardPureWhite)
            .testTag("social_post_card_${post.id}")
    ) {
        // 1. Clean Instagram-Style Author Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoyalMemberAvatar(
                initials = post.authorName.firstOrNull()?.toString() ?: "ओ",
                size = 38.dp,
                avatarStyleId = post.avatarStyleId,
                photoUrl = authorPhotoUrl
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = post.authorName,
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    MemberVerificationBadge(
                        isSuperAdmin = isSuperAdminAuthor,
                        hasBlueTick = isBlueTickAuthor,
                        iconSize = 14.dp,
                        superAdminTestTag = "post_super_admin_badge_${post.id}",
                        blueTickTestTag = "post_blue_tick_badge_${post.id}"
                    )
                }
                Text(
                    text = listOf(post.authorLocation, post.timeAgo)
                        .filter { it.isNotBlank() }
                        .joinToString(" • "),
                    fontSize = 11.sp,
                    color = TextMutedBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            DynamicFollowButton(
                isFollowing = isFollowingAuthor,
                onClick = onToggleFollow,
                compact = true,
                testTag = "post_follow_btn_${post.id}"
            )

            UgcThreeDotsMenuButton(
                targetContentLabel = "पोस्ट: ${post.bannerTitleHindi}",
                targetUserName = post.authorName,
                onReportSubmitted = { reason ->
                    val isCsae = reason.contains("Child Safety", ignoreCase = true) ||
                        reason.contains("CSAE", ignoreCase = true) ||
                        reason.contains("बच्चों की सुरक्षा")
                    val flaggedReason = if (isCsae && !reason.startsWith("[URGENT CSAE")) {
                        "[URGENT CSAE • सर्वोच्च प्राथमिकता] $reason"
                    } else {
                        reason
                    }
                    onReportPost(flaggedReason)
                },
                onBlockUserConfirmed = onBlockPostAuthor,
                iconTint = RoyalMaroon,
                testTagPrefix = "post_ugc_menu_${post.id}",
                canEditDelete = canEditDelete,
                onEditClick = if (onEditPost != null) ({ showEditPostDialog = true }) else null,
                onDeleteClick = if (onDeletePost != null) ({ showDeletePostConfirmDialog = true }) else null
            )
        }

        // 2. Edge-to-Edge Full-Width Media (Instagram-Style, Zero Borders/Side Margins)
        val effectivePostMediaUrl = remember(post.mediaUrl, post.captionHindi, post.bannerSubtitleHindi) {
            post.mediaUrl.takeIf { isRenderableMediaUrl(it) }
                ?: com.example.ui.components.MediaTextSanitizer.extractEmbeddedImageDataUri(post.captionHindi)
                ?: com.example.ui.components.MediaTextSanitizer.extractEmbeddedImageDataUri(post.bannerSubtitleHindi)
                ?: ""
        }
        val cleanBannerTitle = remember(post.bannerTitleHindi) {
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(post.bannerTitleHindi)
        }
        val cleanBannerSubtitle = remember(post.bannerSubtitleHindi) {
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(post.bannerSubtitleHindi)
        }
        val cleanCaption = remember(post.captionHindi) {
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(post.captionHindi)
        }
        val cardContext = LocalContext.current
        val hasRealPostMedia = isRenderableMediaUrl(effectivePostMediaUrl)
        val isPostVideo = remember(effectivePostMediaUrl, post.mediaType, cardContext) {
            isVideoMediaUrl(effectivePostMediaUrl, post.mediaType, cardContext)
        }
        val postFilter = remember(post.mediaFilterId) {
            com.example.ui.components.MediaVisualFilter.fromId(post.mediaFilterId)
        }
        val hasCreativeOverlay = post.overlayText.isNotBlank() || post.overlayEmoji.isNotBlank() || postFilter != com.example.ui.components.MediaVisualFilter.ORIGINAL

        if (hasRealPostMedia) {
            var postMediaAspectRatio by remember(post.id, effectivePostMediaUrl) { mutableStateOf(1f) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 520.dp)
                    .aspectRatio(postMediaAspectRatio.coerceIn(0.5625f, 1.91f))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (isPostVideo) {
                    androidx.compose.runtime.key(post.id, effectivePostMediaUrl) {
                        InAppVideoPlayerBox(
                            videoUrl = effectivePostMediaUrl,
                            autoPlay = false,
                            loop = true,
                            showControls = true,
                            resizeModeFit = true,
                            onVideoAspectRatioChanged = { ratio ->
                                if (ratio.isFinite() && ratio > 0f) {
                                    postMediaAspectRatio = ratio.coerceIn(0.5625f, 1.91f)
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    RobustRemoteMediaImage(
                        url = effectivePostMediaUrl,
                        contentDescription = cleanBannerTitle.ifBlank { "समाज पोस्ट फोटो" },
                        contentScale = ContentScale.Fit,
                        colorFilter = postFilter.toColorFilter(),
                        onAspectRatioResolved = { ratio ->
                            if (ratio.isFinite() && ratio > 0f) {
                                postMediaAspectRatio = ratio.coerceIn(0.5625f, 1.91f)
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { onToggleLike() }
                    )
                }
                com.example.ui.components.MediaCreativeOverlayLayer(
                    mediaFilterId = post.mediaFilterId,
                    overlayText = post.overlayText,
                    overlayEmoji = post.overlayEmoji,
                    overlayTextColorHex = post.overlayTextColorHex,
                    overlayPosition = post.overlayPosition,
                    applyVideoTintOverlay = isPostVideo
                )
            }
        } else if (post.useMaaJasmaPhoto) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 520.dp)
                    .aspectRatio(1f)
                    .background(Color.Black)
                    .clickable { onToggleLike() },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_maa_jasma_shrine),
                    contentDescription = cleanBannerTitle.ifBlank { "माता जसमा दर्शन" },
                    contentScale = ContentScale.Fit,
                    colorFilter = postFilter.toColorFilter(),
                    modifier = Modifier.fillMaxSize()
                )
                com.example.ui.components.MediaCreativeOverlayLayer(
                    mediaFilterId = post.mediaFilterId,
                    overlayText = post.overlayText,
                    overlayEmoji = post.overlayEmoji,
                    overlayTextColorHex = post.overlayTextColorHex,
                    overlayPosition = post.overlayPosition,
                    applyVideoTintOverlay = false
                )
            }
        } else if (hasCreativeOverlay) {
            // Styled edge-to-edge card when user added visual filter / emoji / text overlay without photo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.15f)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF2D0A10), DeepMaroon, DeepSaffron.copy(alpha = 0.72f))
                        )
                    )
                    .clickable { onToggleLike() }
            ) {
                com.example.ui.components.MediaCreativeOverlayLayer(
                    mediaFilterId = post.mediaFilterId,
                    overlayText = post.overlayText,
                    overlayEmoji = post.overlayEmoji,
                    overlayTextColorHex = post.overlayTextColorHex,
                    overlayPosition = post.overlayPosition,
                    applyVideoTintOverlay = true
                )
            }
        } else if (cleanBannerTitle.isNotBlank() || cleanBannerSubtitle.isNotBlank()) {
            // Minimal editorial typography block for text-only posts (no heavy box)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                if (cleanBannerTitle.isNotBlank()) {
                    Text(
                        text = cleanBannerTitle,
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    )
                }
                if (cleanBannerSubtitle.isNotBlank() && cleanBannerSubtitle != cleanCaption) {
                    Spacer(modifier = Modifier.height(4.dp))
                    com.example.ui.components.ExpandableSamajText(
                        text = cleanBannerSubtitle,
                        color = TextMutedBrown,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        collapsedMaxLines = 2,
                        testTag = "post_text_subtitle_expand_${post.id}"
                    )
                }
            }
        }

        // 3. Clean Instagram-Style Action Bar (Like, Comment, Share, Views)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onToggleLike() }
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .testTag("post_like_btn_${post.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like Post",
                        tint = if (post.isLiked) LikeRedColor else RoyalMaroon,
                        modifier = Modifier.size(25.dp)
                    )
                    if (post.likesCount > 0) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${post.likesCount}",
                            color = if (post.isLiked) LikeRedColor else RoyalMaroon,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            modifier = Modifier.testTag("post_like_count_${post.id}")
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenComments() }
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .testTag("post_comment_btn_${post.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Comments",
                        tint = RoyalMaroon,
                        modifier = Modifier.size(23.dp)
                    )
                    if (post.comments.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${post.comments.size}",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    }
                }

                IconButton(
                    onClick = onSharePost,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share Post",
                        tint = RoyalMaroon,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Visibility,
                    contentDescription = null,
                    tint = TextMutedBrown,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${post.viewsCount}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextMutedBrown
                )
            }
        }

        // 4. Clean Title & Caption Below Media
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if ((hasRealPostMedia || post.useMaaJasmaPhoto) && cleanBannerTitle.isNotBlank()) {
                Text(
                    text = cleanBannerTitle,
                    color = RoyalMaroon,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (cleanCaption.isNotBlank()) {
                com.example.ui.components.ExpandableSamajText(
                    text = cleanCaption,
                    color = TextDarkBrown,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    collapsedMaxLines = 2,
                    expandLabelColor = TextMutedBrown,
                    testTag = "post_caption_expand_${post.id}"
                )
            }
            if (post.comments.isNotEmpty()) {
                val latest = post.comments.last()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .clickable { onOpenComments() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${latest.authorName} ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = RoyalMaroon
                    )
                    Text(
                        text = latest.text,
                        fontSize = 12.5.sp,
                        color = TextMutedBrown,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        HorizontalDivider(color = HeritageGold.copy(alpha = 0.22f), thickness = 0.8.dp)
    }

    if (showDeletePostConfirmDialog && onDeletePost != null) {
        AlertDialog(
            onDismissRequest = { showDeletePostConfirmDialog = false },
            containerColor = CardPureWhite,
            title = {
                Text(
                    text = "🗑️ पोस्ट हटाएं (Delete Post)?",
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFC62828),
                    fontSize = 16.sp
                )
            },
            text = {
                Text(
                    text = "क्या आप वाकई इस पोस्ट को स्थायी रूप से हटाना चाहते हैं? यह ऐप और Firestore दोनों से तुरंत हट जाएगी।",
                    color = TextDarkBrown,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeletePostConfirmDialog = false
                        onDeletePost()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                ) {
                    Text("हां, हटाएं (Delete)", fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeletePostConfirmDialog = false }) {
                    Text("रद्द करें", color = RoyalMaroon, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showEditPostDialog && onEditPost != null) {
        var editedTitle by remember(post.id) { mutableStateOf(com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(post.bannerTitleHindi)) }
        var editedSubtitle by remember(post.id) { mutableStateOf(com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(post.bannerSubtitleHindi)) }
        var editedCaption by remember(post.id) { mutableStateOf(com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(post.captionHindi)) }
        var editedMediaUri by remember(post.id) { mutableStateOf<String?>(null) }

        val postImagePicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                editedMediaUri = uri.toString()
            }
        }
        val previewMediaUrl = editedMediaUri ?: post.mediaUrl

        Dialog(onDismissRequest = { showEditPostDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardPureWhite,
                border = BorderStroke(1.5.dp, HeritageGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(18.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "✏️ पोस्ट संपादित करें (Edit Post)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = RoyalMaroon
                    )
                    if (isRenderableMediaUrl(previewMediaUrl)) {
                        val editPostCtx = LocalContext.current
                        val editPostImgReq = remember(previewMediaUrl) {
                            com.example.ui.components.buildBoundedImageRequest(
                                context = editPostCtx,
                                url = previewMediaUrl,
                                maxWidthPx = 720,
                                maxHeightPx = 720
                            )
                        }
                        AsyncImage(
                            model = editPostImgReq,
                            contentDescription = "पोस्ट इमेज प्रीव्यू",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black)
                                .border(1.dp, HeritageGold, RoundedCornerShape(12.dp))
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            postImagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, SaffronPrimary)
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = DeepSaffron, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (editedMediaUri != null) "नई फ़ोटो चुनी गई (बदलें)" else "फ़ोटो बदलें / जोड़ें (Pick Image)",
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon,
                            fontSize = 12.5.sp
                        )
                    }
                    OutlinedTextField(
                        value = editedTitle,
                        onValueChange = { editedTitle = it },
                        label = { Text("शीर्षक (Title)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = editedSubtitle,
                        onValueChange = { editedSubtitle = it },
                        label = { Text("उप-शीर्षक (Subtitle)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = editedCaption,
                        onValueChange = { editedCaption = it },
                        label = { Text("कैप्शन / विवरण (Caption)") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showEditPostDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("रद्द करें", color = RoyalMaroon)
                        }
                        Button(
                            onClick = {
                                showEditPostDialog = false
                                onEditPost(editedTitle, editedSubtitle, editedCaption, editedMediaUri)
                            },
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                        ) {
                            Text("सहेजें (Save)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// 4. VERTICAL REELS PLAYER (FULL-SCREEN VERTICALPAGER + EYE VIEW COUNTER + FOLLOW + LIKE/COMMENT)
// ============================================================================

@Composable
fun VerticalReelsPlayerSection(
    reels: List<SocialReel>,
    followedAuthorIds: Set<String>,
    onToggleFollow: (String) -> Unit,
    onToggleReelLike: (String) -> Unit,
    onOpenReelComments: (SocialReel) -> Unit,
    onShareReel: () -> Unit,
    modifier: Modifier = Modifier,
    onReportReel: (SocialReel, String) -> Unit = { _, _ -> },
    onBlockReelAuthor: (SocialReel) -> Unit = {},
    onOpenStoriesOption: (() -> Unit)? = null,
    currentUserUid: String = "",
    isAdmin: Boolean = false,
    onEditReel: ((reel: SocialReel, title: String, caption: String, audioTrack: String, newMediaUri: String?) -> Unit)? = null,
    onDeleteReel: ((SocialReel) -> Unit)? = null,
    focusedReelId: String? = null,
    onConsumeFocusedReel: () -> Unit = {},
    verifiedSuperAdminUid: String = SuperAdminIdentity.OFFICIAL_SUPER_ADMIN_UID,
    blueTickMemberIds: Set<String> = emptySet(),
    onBackFromReels: (() -> Unit)? = null
) {
    var locallyBlockedAuthorIds by remember { mutableStateOf(setOf<String>()) }
    val visibleReels = remember(reels, locallyBlockedAuthorIds) {
        reels.filterNot { it.authorId in locallyBlockedAuthorIds }
    }
    if (visibleReels.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (onBackFromReels != null) {
                IconButton(
                    onClick = onBackFromReels,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "वापस जाएं",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            com.example.ui.components.SamajEmptyStateCard(
                titleHindi = "कोई रिकॉर्ड उपलब्ध नहीं है",
                subtitleHindi = "समाज रील्स में पहला वीडियो/फोटो साझा करने के लिए '+' बटन दबाएं।"
            )
        }
        return
    }
    val feedItems = remember(visibleReels) {
        val list = mutableListOf<Any>()
        var reelCount = 0
        for (reel in visibleReels) {
            list.add(reel)
            reelCount++
            if (reelCount % 4 == 0) {
                list.add("AD_SLOT_${reel.id}")
            }
        }
        list
    }
    val pagerState = rememberPagerState(pageCount = { feedItems.size })

    LaunchedEffect(focusedReelId, feedItems) {
        val targetId = focusedReelId?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        val targetIndex = feedItems.indexOfFirst { (it as? SocialReel)?.id == targetId }
        if (targetIndex >= 0) {
            if (pagerState.currentPage != targetIndex) {
                runCatching { pagerState.scrollToPage(targetIndex) }
            }
            onConsumeFocusedReel()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("vertical_reels_pager_container")
    ) {
        VerticalPager(
            state = pagerState,
            beyondViewportPageCount = 0,
            key = { pageIndex ->
                when (val item = feedItems.getOrNull(pageIndex)) {
                    is SocialReel -> item.id
                    is String -> item
                    else -> pageIndex
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .testTag("vertical_reels_pager")
        ) { pageIndex ->
            when (val item = feedItems.getOrNull(pageIndex)) {
                is SocialReel -> {
                    val reel = item
                    val canManageReel = isAdmin || (currentUserUid.isNotBlank() && reel.authorId == currentUserUid)
                    _SingleReelFullScreenPage(
                        reel = reel,
                        pageIndex = pageIndex,
                        totalReels = feedItems.size,
                        isActivePage = (pagerState.settledPage == pageIndex || pagerState.currentPage == pageIndex) && !pagerState.isScrollInProgress,
                        isFollowing = reel.authorId in followedAuthorIds,
                        onToggleFollow = { onToggleFollow(reel.authorId) },
                        onToggleLike = { onToggleReelLike(reel.id) },
                        onOpenComments = { onOpenReelComments(reel) },
                        onShareReel = onShareReel,
                        onReportReel = { reason -> onReportReel(reel, reason) },
                        onBlockReelAuthor = {
                            locallyBlockedAuthorIds = locallyBlockedAuthorIds + reel.authorId
                            onBlockReelAuthor(reel)
                        },
                        onOpenStoriesOption = onOpenStoriesOption,
                        canEditDelete = canManageReel,
                        onEditReel = if (onEditReel != null) { title, caption, audio, mediaUri ->
                            onEditReel(reel, title, caption, audio, mediaUri)
                        } else null,
                        onDeleteReel = if (onDeleteReel != null) ({ onDeleteReel(reel) }) else null,
                        isSuperAdminAuthor = SuperAdminIdentity.isSuperAdminUid(reel.authorId, verifiedSuperAdminUid),
                        isBlueTickAuthor = reel.authorId in blueTickMemberIds,
                        onBackFromReels = onBackFromReels
                    )
                }
                is String -> {
                    FullScreenReelNativeAd(modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}

@Composable
private fun _SingleReelFullScreenPage(
    reel: SocialReel,
    pageIndex: Int,
    totalReels: Int,
    isActivePage: Boolean,
    isFollowing: Boolean,
    onToggleFollow: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onShareReel: () -> Unit,
    onReportReel: (String) -> Unit = {},
    onBlockReelAuthor: () -> Unit = {},
    onOpenStoriesOption: (() -> Unit)? = null,
    canEditDelete: Boolean = false,
    onEditReel: ((title: String, caption: String, audioTrack: String, newMediaUri: String?) -> Unit)? = null,
    onDeleteReel: (() -> Unit)? = null,
    isSuperAdminAuthor: Boolean = false,
    isBlueTickAuthor: Boolean = false,
    onBackFromReels: (() -> Unit)? = null
) {
    var showEditReelDialog by remember { mutableStateOf(false) }
    var isReelMusicMuted by remember(reel.id) { mutableStateOf(false) }
    var isReelVideoPlaying by remember(reel.id, isActivePage) { mutableStateOf(isActivePage) }

    val reelContext = LocalContext.current
    val effectiveReelMediaUrl = remember(reel.id, reel.videoUrl, reel.mediaUrl) {
        reel.videoUrl.ifBlank { reel.mediaUrl }.trim()
    }
    val hasRealReelMedia = remember(reel.id, effectiveReelMediaUrl) {
        isRenderableMediaUrl(effectiveReelMediaUrl)
    }
    val isReelVideo = remember(reel.id, effectiveReelMediaUrl, reel.videoUrl, reel.mediaType, reelContext) {
        reel.videoUrl.isNotBlank() || isVideoMediaUrl(effectiveReelMediaUrl, reel.mediaType, reelContext)
    }
    val hasReelMusic = remember(reel.id, reel.audioPreviewUrl) {
        reel.audioPreviewUrl.isNotBlank()
    }

    // Stream attached Reel music ONLY while this Reel page is active so inactive pager pages hold zero ExoPlayers
    if (hasReelMusic && isActivePage) {
        androidx.compose.runtime.key(reel.id, reel.audioPreviewUrl) {
            com.example.ui.components.BackgroundMusicStreamPlayer(
                audioUrl = reel.audioPreviewUrl,
                isPlaying = !isReelVideo || isReelVideoPlaying,
                isMuted = isReelMusicMuted,
                loop = true
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (hasRealReelMedia) {
                    Brush.verticalGradient(listOf(Color.Black, Color.Black))
                } else {
                    Brush.verticalGradient(
                        colors = when (reel.visualThemeId % 4) {
                            0 -> listOf(Color(0xFF28060C), DeepMaroon, Color(0xFF471019), Color(0xFF180408))
                            1 -> listOf(Color(0xFF1A0E36), Color(0xFF3A1344), DeepMaroon, Color(0xFF140508))
                            2 -> listOf(Color(0xFF3B1A06), DeepSaffron, DeepMaroon, Color(0xFF180408))
                            else -> listOf(Color(0xFF0E2923), Color(0xFF1E4638), DeepMaroon, Color(0xFF140508))
                        }
                    )
                }
            )
    ) {
        val reelFilter = remember(reel.mediaFilterId) {
            com.example.ui.components.MediaVisualFilter.fromId(reel.mediaFilterId)
        }
        if (hasRealReelMedia) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (isReelVideo) {
                    if (isActivePage) {
                        androidx.compose.runtime.key(reel.id, effectiveReelMediaUrl) {
                            InAppVideoPlayerBox(
                                videoUrl = effectiveReelMediaUrl,
                                thumbnailUrl = reel.thumbnailUrl,
                                autoPlay = true,
                                loop = true,
                                showControls = true,
                                muteButtonAtTopStart = true,
                                muteButtonStartOffsetDp = if (onBackFromReels != null) 62 else 14,
                                forceMuteOriginalAudio = hasReelMusic,
                                resizeModeFit = true,
                                onPlayStateChanged = { isReelVideoPlaying = it },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        com.example.ui.components.VideoFrameThumbnailImage(
                            videoUrl = effectiveReelMediaUrl,
                            thumbnailUrl = reel.thumbnailUrl,
                            contentDescription = reel.reelTitleHindi,
                            contentScale = ContentScale.Fit,
                            maxSizePx = 720,
                            showPlayIconOverlay = true,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    RobustRemoteMediaImage(
                        url = effectiveReelMediaUrl,
                        contentDescription = reel.reelTitleHindi,
                        contentScale = ContentScale.Fit,
                        colorFilter = reelFilter.toColorFilter(),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Saved visual filter tint (for video/gradient reels) + saved Emoji & Text sticker overlay
        com.example.ui.components.MediaCreativeOverlayLayer(
            mediaFilterId = reel.mediaFilterId,
            overlayText = reel.overlayText,
            overlayEmoji = reel.overlayEmoji,
            overlayTextColorHex = reel.overlayTextColorHex,
            overlayPosition = reel.overlayPosition,
            applyVideoTintOverlay = isReelVideo || !hasRealReelMedia,
            topPaddingDp = 88,
            bottomPaddingDp = 156
        )

        // Optional clean floating Back arrow at top-start when opened from Home feed (zero top bar strip)
        if (onBackFromReels != null) {
            IconButton(
                onClick = onBackFromReels,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Top + WindowInsetsSides.Start)
                    )
                    .padding(14.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .testTag("reels_floating_back_btn")
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "वापस जाएं",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Clean floating UGC menu at top-right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(
                    WindowInsets.statusBars
                        .union(WindowInsets.displayCutout)
                        .only(WindowInsetsSides.Top + WindowInsetsSides.End)
                )
                .padding(14.dp)
        ) {
            UgcThreeDotsMenuButton(
                targetContentLabel = "रील: ${reel.reelTitleHindi}",
                targetUserName = reel.authorName,
                onReportSubmitted = { reason ->
                    val isCsae = reason.contains("Child Safety", ignoreCase = true) ||
                        reason.contains("CSAE", ignoreCase = true) ||
                        reason.contains("बच्चों की सुरक्षा")
                    val flaggedReason = if (isCsae && !reason.startsWith("[URGENT CSAE")) {
                        "[URGENT CSAE • सर्वोच्च प्राथमिकता] $reason"
                    } else {
                        reason
                    }
                    onReportReel(flaggedReason)
                },
                onBlockUserConfirmed = onBlockReelAuthor,
                iconTint = Color.White,
                containerColor = Color.Black.copy(alpha = 0.42f),
                testTagPrefix = "reel_ugc_menu_${reel.id}",
                canEditDelete = canEditDelete,
                onEditClick = if (onEditReel != null) ({ showEditReelDialog = true }) else null,
                onDeleteClick = onDeleteReel
            )
        }

        // CENTER VISUAL REEL ARTWORK STAGE (only when no real uploaded mediaUrl)
        if (!hasRealReelMedia) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 86.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (reel.useMaaJasmaPhoto) {
                    MaaJasmaDivinePortraitFrame(
                        frameWidth = 185.dp,
                        frameHeight = 236.dp,
                        showCaptionBanner = true
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    color = Color.Black.copy(alpha = 0.42f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, HeritageGold.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = reel.reelTitleHindi,
                            color = BrightGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        if (showEditReelDialog && onEditReel != null) {
            var editedTitle by remember(reel.id) { mutableStateOf(com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(reel.reelTitleHindi)) }
            var editedCaption by remember(reel.id) { mutableStateOf(com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(reel.captionHindi)) }
            var editedAudio by remember(reel.id) { mutableStateOf(reel.audioTrackName) }
            var editedMediaUri by remember(reel.id) { mutableStateOf<String?>(null) }

            val reelImagePicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                if (uri != null) {
                    editedMediaUri = uri.toString()
                }
            }
            val previewMediaUrl = editedMediaUri ?: reel.mediaUrl

            Dialog(onDismissRequest = { showEditReelDialog = false }) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CardPureWhite,
                    border = BorderStroke(1.5.dp, HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(18.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "✏️ रील संपादित करें (Edit Reel)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = RoyalMaroon
                        )
                        val previewMediaUrl = editedMediaUri ?: effectiveReelMediaUrl
                        if (isRenderableMediaUrl(previewMediaUrl)) {
                            val editReelCtx = LocalContext.current
                            val previewIsVideo = remember(previewMediaUrl, reel.mediaType, editReelCtx) {
                                isVideoMediaUrl(previewMediaUrl, if (editedMediaUri == null) reel.mediaType else null, editReelCtx)
                            }
                            if (previewIsVideo) {
                                com.example.ui.components.VideoFrameThumbnailImage(
                                    videoUrl = previewMediaUrl,
                                    thumbnailUrl = if (editedMediaUri == null) reel.thumbnailUrl else "",
                                    contentDescription = "रील प्रीव्यू",
                                    contentScale = ContentScale.Fit,
                                    maxSizePx = 720,
                                    showPlayIconOverlay = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.Black)
                                        .border(1.dp, HeritageGold, RoundedCornerShape(12.dp))
                                )
                            } else {
                                val editReelImgReq = remember(previewMediaUrl) {
                                    com.example.ui.components.buildBoundedImageRequest(
                                        context = editReelCtx,
                                        url = previewMediaUrl,
                                        maxWidthPx = 720,
                                        maxHeightPx = 720
                                    )
                                }
                                AsyncImage(
                                    model = editReelImgReq,
                                    contentDescription = "रील प्रीव्यू",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.Black)
                                        .border(1.dp, HeritageGold, RoundedCornerShape(12.dp))
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    reelImagePicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, SaffronPrimary)
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = DeepSaffron, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (editedMediaUri != null) "नया मीडिया चुना गया (बदलें)" else "रील फोटो / वीडियो बदलें",
                                fontWeight = FontWeight.Bold,
                                color = RoyalMaroon,
                                fontSize = 12.5.sp
                            )
                        }
                        OutlinedTextField(
                            value = editedTitle,
                            onValueChange = { editedTitle = it },
                            label = { Text("रील शीर्षक (Title)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = editedCaption,
                            onValueChange = { editedCaption = it },
                            label = { Text("कैप्शन (Caption)") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = editedAudio,
                            onValueChange = { editedAudio = it },
                            label = { Text("ऑडियो ट्रैक (Audio Track)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showEditReelDialog = false },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("रद्द करें", color = RoyalMaroon)
                            }
                            Button(
                                onClick = {
                                    showEditReelDialog = false
                                    onEditReel(editedTitle, editedCaption, editedAudio, editedMediaUri)
                                },
                                modifier = Modifier.weight(1.2f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                            ) {
                                Text("सहेजें (Save)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // CLEAN INSTAGRAM REELS BOTTOM OVERLAY
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.48f),
                            Color.Black.copy(alpha = 0.80f)
                        )
                    )
                )
                .padding(start = 16.dp, end = 12.dp, top = 20.dp, bottom = 14.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // BOTTOM-LEFT: Author + Follow + Caption + Audio
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RoyalMemberAvatar(
                        initials = reel.authorName.firstOrNull()?.toString() ?: "ओ",
                        size = 38.dp,
                        avatarStyleId = reel.avatarStyleId
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Text(
                            text = reel.authorName,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        MemberVerificationBadge(
                            isSuperAdmin = isSuperAdminAuthor,
                            hasBlueTick = isBlueTickAuthor,
                            iconSize = 13.dp,
                            onDarkBackground = true,
                            superAdminTestTag = "reel_super_admin_badge_${reel.id}",
                            blueTickTestTag = "reel_blue_tick_badge_${reel.id}"
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    DynamicFollowButton(
                        isFollowing = isFollowing,
                        onClick = onToggleFollow,
                        compact = true,
                        onDarkBackground = true,
                        testTag = "reel_follow_btn_${reel.id}"
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                com.example.ui.components.ExpandableSamajText(
                    text = reel.captionHindi,
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    collapsedMaxLines = 2,
                    expandLabelColor = Color.White.copy(alpha = 0.72f),
                    testTag = "reel_caption_expand_${reel.id}"
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (hasReelMusic) {
                    com.example.ui.components.AttachedMusicBadgePill(
                        trackName = reel.audioTrackName,
                        artistName = reel.audioArtistName,
                        artworkUrl = reel.audioArtworkUrl,
                        isMuted = isReelMusicMuted,
                        onToggleMute = { isReelMusicMuted = !isReelMusicMuted },
                        modifier = Modifier.testTag("reel_music_pill_${reel.id}")
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = reel.audioTrackName,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                }
            }

            // BOTTOM-RIGHT: Clean Borderless Instagram Action Column
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. LIKE
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onToggleLike() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("reel_like_btn_${reel.id}")
                ) {
                    Icon(
                        imageVector = if (reel.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like Reel",
                        tint = if (reel.isLiked) LikeRedColor else Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${reel.likesCount}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                // 2. COMMENT
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenComments() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("reel_comment_btn_${reel.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = "Reel Comments",
                        tint = Color.White,
                        modifier = Modifier.size(27.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${reel.comments.size}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                // 3. SHARE
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onShareReel() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share Reel",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                // 4. VIEWS
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.testTag("reel_view_counter_badge_${reel.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = "Reel Views",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = reel.viewsLabel.replace(" व्यूज", ""),
                        color = Color.White.copy(alpha = 0.9f),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

// ============================================================================
// 5. LIVE COMMENTS MATERIAL 3 BOTTOM SHEET (FOR BOTH POSTS & REELS)
// ============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialCommentsBottomSheet(
    contentTitle: String,
    comments: List<SocialComment>,
    onSendComment: (String) -> Unit,
    onDismiss: () -> Unit,
    onReportComment: (SocialComment, String) -> Unit = { _, _ -> },
    onBlockCommentAuthor: (SocialComment) -> Unit = {},
    verifiedSuperAdminUid: String = SuperAdminIdentity.OFFICIAL_SUPER_ADMIN_UID,
    blueTickMemberIds: Set<String> = emptySet()
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var commentInput by remember { mutableStateOf("") }
    var locallyBlockedCommentAuthors by remember { mutableStateOf(setOf<String>()) }
    val visibleComments = remember(comments, locallyBlockedCommentAuthors) {
        comments.filterNot { it.authorName in locallyBlockedCommentAuthors }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardPureWhite,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.72f)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
                .testTag("comments_bottom_sheet")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "कमेंट्स (${comments.size})",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = contentTitle,
                        fontSize = 12.sp,
                        color = TextMutedBrown,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = RoyalMaroon)
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = HeritageGold.copy(alpha = 0.6f)
            )

            // Scrollable Comments List
            if (visibleComments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "अभी कोई कमेंट नहीं है। सबसे पहले 'जय माता जसमा' लिखें!",
                        color = TextMutedBrown,
                        fontSize = 13.5.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("comments_sheet_list"),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 6.dp)
                ) {
                    items(visibleComments, key = { it.id }) { comment ->
                        Surface(
                            color = IvoryBackground,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                RoyalMemberAvatar(
                                    initials = comment.authorName.firstOrNull()?.toString() ?: "ओ",
                                    size = 38.dp,
                                    avatarStyleId = comment.avatarStyleId
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = comment.authorName,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.sp,
                                                color = RoyalMaroon,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            MemberVerificationBadge(
                                                isSuperAdmin = SuperAdminIdentity.isSuperAdminUid(comment.authorId, verifiedSuperAdminUid),
                                                hasBlueTick = comment.authorId in blueTickMemberIds,
                                                iconSize = 12.dp,
                                                superAdminTestTag = "comment_super_admin_badge_${comment.id}",
                                                blueTickTestTag = "comment_blue_tick_badge_${comment.id}"
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = comment.timeAgo,
                                                fontSize = 11.sp,
                                                color = TextMutedBrown
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            UgcThreeDotsMenuButton(
                                                targetContentLabel = "कमेंट: \"${comment.text.take(35)}\"",
                                                targetUserName = comment.authorName,
                                                onReportSubmitted = { reason ->
                                                    val isCsae = reason.contains("Child Safety", ignoreCase = true) ||
                                                        reason.contains("CSAE", ignoreCase = true) ||
                                                        reason.contains("बच्चों की सुरक्षा")
                                                    val flaggedReason = if (isCsae && !reason.startsWith("[URGENT CSAE")) {
                                                        "[URGENT CSAE • सर्वोच्च प्राथमिकता] $reason"
                                                    } else {
                                                        reason
                                                    }
                                                    onReportComment(comment, flaggedReason)
                                                },
                                                onBlockUserConfirmed = {
                                                    locallyBlockedCommentAuthors = locallyBlockedCommentAuthors + comment.authorName
                                                    onBlockCommentAuthor(comment)
                                                },
                                                iconTint = RoyalMaroon,
                                                testTagPrefix = "comment_ugc_menu_${comment.id}"
                                            )
                                        }
                                    }
                                    Text(
                                        text = comment.authorLocation,
                                        fontSize = 11.sp,
                                        color = DeepSaffron,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    com.example.ui.components.ExpandableSamajText(
                                        text = comment.text,
                                        color = TextDarkBrown,
                                        fontSize = 13.5.sp,
                                        lineHeight = 19.sp,
                                        collapsedMaxLines = 4,
                                        expandLabelColor = DeepSaffron,
                                        testTag = "comment_text_expand_${comment.id}"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = HeritageGold.copy(alpha = 0.6f)
            )

            // Bottom Input Field + "भेजें" (Send) Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = commentInput,
                    onValueChange = { commentInput = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_sheet_input"),
                    placeholder = { Text("अपना कमेंट लिखें (उदा. जय माता जसमा 🙏)...", fontSize = 12.5.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold
                    )
                )

                Button(
                    onClick = {
                        if (commentInput.isNotBlank()) {
                            onSendComment(commentInput)
                            commentInput = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    modifier = Modifier.testTag("comment_sheet_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send Comment",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("भेजें", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                }
            }
        }
    }
}
