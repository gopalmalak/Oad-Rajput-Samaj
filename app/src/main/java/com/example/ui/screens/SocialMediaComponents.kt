package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.example.ui.components.MaaJasmaDivinePortraitFrame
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
    Surface(
        color = CardPureWhite,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 10.dp)) {
            // Top bar with Stories title + Followers & Following pill badges (no awkward LIVE badge)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⭕ समाज स्टोरीज़ (24h)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = RoyalMaroon,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clickable { onNavigateToProfileDashboard() }
                        .testTag("home_followers_counter_pill")
                ) {
                    Surface(
                        color = SoftGoldCream,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, HeritageGold)
                    ) {
                        Text(
                            text = "फॉलोअर्स: $followersCount",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        color = SoftGoldCream,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, HeritageGold)
                    ) {
                        Text(
                            text = "फॉलोइंग: $followingCount",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepSaffron,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("social_stories_row"),
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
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
        }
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
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(IvoryBackground)
            .testTag("dedicated_samaj_stories_screen"),
        contentPadding = PaddingValues(bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = DeepMaroon,
                border = BorderStroke(1.5.dp, HeritageGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "⭕ समाज स्टोरीज़ (24h Community Stories)",
                                color = BrightGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "समाज बंधुओं की 24 घंटे की अपडेट्स, कुलदेवी दर्शन व उत्सव झलकियाँ",
                                color = SoftGoldCream,
                                fontSize = 11.5.sp
                            )
                        }

                        if (onBackToReelsPlayer != null) {
                            OutlinedButton(
                                onClick = onBackToReelsPlayer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.2.dp, BrightGold),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = RoyalMaroon,
                                    contentColor = BrightGold
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("back_to_reels_player_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayCircleFilled,
                                    contentDescription = "Back to Reels",
                                    tint = BrightGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "🎬 रील्स प्लेयर",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = BrightGold
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onOpenUploadStoryModal,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("dedicated_upload_story_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                            border = BorderStroke(1.2.dp, BrightGold)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddAPhoto,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "➕ अपनी 24h स्टोरी जोड़ें",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp
                            )
                        }

                        OutlinedButton(
                            onClick = { onOpenStoryIndex(0) },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("play_all_stories_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, BrightGold),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftGoldCream)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayCircleFilled,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "सभी स्टोरीज़ चलाएं (${stories.size})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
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
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clickable { onOpenStoryIndex(index) }
                    .testTag("dedicated_story_card_${story.id}"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(1.4.dp, HeritageGold),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoyalMemberAvatar(
                        initials = story.authorName.replace("➕", "").trim().firstOrNull()?.toString() ?: "ओ",
                        size = 54.dp,
                        avatarStyleId = story.avatarStyleId
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = story.authorName,
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (SuperAdminIdentity.isSuperAdminUid(story.authorId, verifiedSuperAdminUid)) {
                                Spacer(modifier = Modifier.width(5.dp))
                                SuperAdminVerifiedBadge(
                                    iconSize = 13.dp,
                                    testTag = "story_card_super_admin_badge_${story.id}"
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = SoftGoldCream,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, HeritageGold)
                            ) {
                                Text(
                                    text = story.timeAgo,
                                    color = DeepSaffron,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = story.titleHindi,
                            color = TextDarkBrown,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${story.authorLocation} • 👁️ ${story.viewsCount} व्यूज",
                            color = TextMutedBrown,
                            fontSize = 11.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (!story.isOwnStory) {
                        DynamicFollowButton(
                            isFollowing = story.authorId in followedAuthorIds,
                            onClick = { onToggleFollow(story.authorId) },
                            compact = true
                        )
                    } else {
                        Surface(
                            color = SaffronPrimary,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.clickable { onOpenUploadStoryModal() }
                        ) {
                            Text(
                                text = "+ जोड़ें",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun _ActiveLiveStreamStoryCircleItem(
    viewerCount: Int,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(78.dp)
            .clickable { onClick() }
            .testTag("stories_row_join_live_item")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(72.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFFD32F2F),
                                BrightGold,
                                Color(0xFFFF6F00),
                                Color(0xFFD32F2F)
                            )
                        )
                    )
                    .padding(3.dp)
                    .clip(CircleShape)
                    .background(CardPureWhite)
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_maa_jasma_shrine),
                    contentDescription = "Join Samaj Live Stream",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }

            Surface(
                color = Color(0xFFD32F2F),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, BrightGold),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Text(
                    text = "🔴 LIVE",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.5.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "$viewerCount जुड़े हैं",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFFC62828),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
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
    verifiedSuperAdminUid: String = SuperAdminIdentity.OFFICIAL_SUPER_ADMIN_UID
) {
    var currentIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, (stories.size - 1).coerceAtLeast(0))) }
    val currentStory = stories.getOrNull(currentIndex) ?: return

    var progress by remember(currentIndex) { mutableStateOf(0f) }

    LaunchedEffect(currentStory.id) {
        onStoryViewed(currentStory.id)
        progress = 0f
        val steps = 50
        for (i in 1..steps) {
            delay(90)
            progress = i / steps.toFloat()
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
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = when (currentStory.visualThemeId % 4) {
                            0 -> listOf(Color(0xFF2B070E), DeepMaroon, Color(0xFF4A121B))
                            1 -> listOf(Color(0xFF1F0D3D), Color(0xFF4A154B), DeepMaroon)
                            2 -> listOf(Color(0xFF0F291E), Color(0xFF1B4332), DeepMaroon)
                            else -> listOf(Color(0xFF3E1F04), DeepSaffron, DeepMaroon)
                        }
                    )
                )
                .testTag("fullscreen_story_overlay")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // TOP SECTION: Segmented Progress Bars + Creator Header + Follow + Close
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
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
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = BrightGold,
                                trackColor = Color.White.copy(alpha = 0.3f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoyalMemberAvatar(
                            initials = currentStory.authorName.replace("➕", "").trim().firstOrNull()?.toString() ?: "ओ",
                            size = 44.dp,
                            avatarStyleId = currentStory.avatarStyleId
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (currentStory.isOwnStory) "आपकी स्टोरी (You)" else currentStory.authorName,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (SuperAdminIdentity.isSuperAdminUid(currentStory.authorId, verifiedSuperAdminUid)) {
                                    Spacer(modifier = Modifier.width(5.dp))
                                    SuperAdminVerifiedBadge(
                                        iconSize = 13.dp,
                                        onDarkBackground = true,
                                        testTag = "story_viewer_super_admin_badge_${currentStory.id}"
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = currentStory.timeAgo,
                                    color = SoftGoldCream.copy(alpha = 0.8f),
                                    fontSize = 11.5.sp
                                )
                            }
                            Text(
                                text = currentStory.authorLocation,
                                color = BrightGold,
                                fontSize = 11.5.sp
                            )
                        }

                        if (!currentStory.isOwnStory) {
                            DynamicFollowButton(
                                isFollowing = currentStory.authorId in followedAuthorIds,
                                onClick = { onToggleFollow(currentStory.authorId) },
                                compact = true,
                                testTag = "story_follow_button"
                            )
                            Spacer(modifier = Modifier.width(6.dp))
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
                }

                // CENTER MEDIA ARTWORK & CAPTION CARD (Tap Left = Prev, Tap Right = Next)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.Black.copy(alpha = 0.32f)
                        ),
                        border = BorderStroke(2.dp, HeritageGold)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                color = SaffronPrimary,
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, BrightGold)
                            ) {
                                Text(
                                    text = currentStory.badgeText,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                )
                            }

                            val hasRealStoryMedia = isRenderableMediaUrl(currentStory.mediaUrl)
                            val isStoryVideo = isVideoMediaUrl(currentStory.mediaUrl, currentStory.mediaType)

                            if (hasRealStoryMedia) {
                                if (isStoryVideo) {
                                    InAppVideoPlayerBox(
                                        videoUrl = currentStory.mediaUrl,
                                        autoPlay = true,
                                        loop = true,
                                        showControls = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(300.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .border(1.5.dp, BrightGold, RoundedCornerShape(16.dp))
                                    )
                                } else {
                                    RobustRemoteMediaImage(
                                        url = currentStory.mediaUrl,
                                        contentDescription = currentStory.titleHindi,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(300.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .border(1.5.dp, BrightGold, RoundedCornerShape(16.dp))
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                            } else if (currentStory.useMaaJasmaPhoto) {
                                MaaJasmaDivinePortraitFrame(
                                    frameWidth = 175.dp,
                                    frameHeight = 225.dp,
                                    showCaptionBanner = true
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                            }

                            Text(
                                text = currentStory.titleHindi,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = BrightGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp
                                ),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(currentStory.subtitleHindi),
                                color = Color.White,
                                fontSize = 14.5.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 21.sp,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            // Story Prev / Next navigation pills
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        if (currentIndex > 0) currentIndex-- else progress = 0f
                                    },
                                    border = BorderStroke(1.dp, BrightGold),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftGoldCream)
                                ) {
                                    Text("← पिछली स्टोरी", fontSize = 12.sp)
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (currentIndex < stories.lastIndex) currentIndex++ else onDismiss()
                                    },
                                    border = BorderStroke(1.dp, BrightGold),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftGoldCream)
                                ) {
                                    Text("अगली स्टोरी →", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // BOTTOM BAR: Private View Counter for Creator + Upload 24h Story Action
                Surface(
                    color = Color.Black.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.testTag("story_private_view_counter")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = "Views",
                                tint = BrightGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "${currentStory.viewsCount} व्यूज (Views)",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (currentStory.isOwnStory) {
                                        "निजी व्यू काउंटर (केवल क्रिएटर को दृश्य)"
                                    } else {
                                        "24 घंटे लाइव समाज स्टोरी"
                                    },
                                    color = SoftGoldCream.copy(alpha = 0.85f),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        if (currentStory.isOwnStory) {
                            Button(
                                onClick = {
                                    onDismiss()
                                    onOpenUploadStoryModal()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddAPhoto,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("नई स्टोरी डालें", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
    onPublishStory: (title: String, subtitle: String, useMaaJasmaPhoto: Boolean, mediaUri: String?) -> Unit,
    onDismiss: () -> Unit
) {
    var storyTitle by remember { mutableStateOf("॥ जय सती शिरोमणि माता जसमा ओडन ॥") }
    var storySubtitle by remember {
        mutableStateOf("हमारे गाँव एवं शहर के सभी ओड राजपूत समाज बंधुओं को सादर जय माता जसमा जी की!")
    }
    var includeMaaJasmaPhoto by remember { mutableStateOf(false) }
    var selectedStoryMediaUri by remember { mutableStateOf<String?>(null) }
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
            border = BorderStroke(2.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "➕ आपकी स्टोरी (24h Story Upload)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = RoyalMaroon)
                    }
                }

                Text(
                    text = "२४ घंटे के लिए अपनी असली फोटो, वीडियो या संदेश स्टोरी में साझा करें:",
                    fontSize = 12.5.sp,
                    color = TextMutedBrown
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        storyMediaPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("story_modal_pick_media_btn"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.3.dp, if (selectedStoryMediaUri != null) PrivacyGreen else SaffronPrimary)
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        tint = if (selectedStoryMediaUri != null) PrivacyGreen else DeepSaffron,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (selectedStoryMediaUri != null) "फोटो / वीडियो चुना गया ✓ (बदलें)" else "गैलरी से फोटो / वीडियो चुनें",
                        fontWeight = FontWeight.Bold,
                        color = if (selectedStoryMediaUri != null) PrivacyGreen else RoyalMaroon,
                        fontSize = 12.5.sp
                    )
                }

                if (selectedStoryMediaUri != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.2.dp, PrivacyGreen, RoundedCornerShape(12.dp))
                    ) {
                        AsyncImage(
                            model = toCoilImageModel(selectedStoryMediaUri!!),
                            contentDescription = "स्टोरी मीडिया प्रीव्यू",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            color = Color.Black.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .clickable { selectedStoryMediaUri = null }
                        ) {
                            Text(
                                text = "✕ हटाएं",
                                color = Color.White,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = storyTitle,
                    onValueChange = { storyTitle = it },
                    label = { Text("स्टोरी शीर्षक (Story Headline)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = storySubtitle,
                    onValueChange = { storySubtitle = it },
                    label = { Text("स्टोरी संदेश (Story Caption)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "माता जसमा मंदिर दर्शन फोटो जोड़ें",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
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

                Spacer(modifier = Modifier.height(10.dp))

                CommunityGuidelinesAgreementCheckbox(
                    isAccepted = acceptedGuidelines,
                    onAcceptedChange = { acceptedGuidelines = it },
                    testTag = "story_modal_guidelines_checkbox"
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        onPublishStory(storyTitle, storySubtitle, includeMaaJasmaPhoto, selectedStoryMediaUri)
                    },
                    enabled = acceptedGuidelines,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("publish_story_confirm_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("स्टोरी लाइव करें (Publish 24h Story)", fontWeight = FontWeight.ExtraBold)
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
    isSuperAdminAuthor: Boolean = false
) {
    var showEditPostDialog by remember { mutableStateOf(false) }
    var showDeletePostConfirmDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .testTag("social_post_card_${post.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.4.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. User Profile Header (Photo, Name, Location + Dynamic Follow/Unfollow Button)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoyalMemberAvatar(
                    initials = post.authorName.firstOrNull()?.toString() ?: "ओ",
                    size = 46.dp,
                    avatarStyleId = post.avatarStyleId,
                    photoUrl = authorPhotoUrl
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isSuperAdminAuthor) {
                            SuperAdminVerifiedBadge(
                                iconSize = 14.dp,
                                testTag = "post_super_admin_badge_${post.id}"
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = DeepSaffron,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${post.authorLocation} • ${post.timeAgo}",
                            fontSize = 11.5.sp,
                            color = TextMutedBrown,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                DynamicFollowButton(
                    isFollowing = isFollowingAuthor,
                    onClick = onToggleFollow,
                    compact = true,
                    testTag = "post_follow_btn_${post.id}"
                )

                Spacer(modifier = Modifier.width(4.dp))

                UgcThreeDotsMenuButton(
                    targetContentLabel = "सोशल पोस्ट: ${post.bannerTitleHindi}",
                    targetUserName = post.authorName,
                    onReportSubmitted = onReportPost,
                    onBlockUserConfirmed = onBlockPostAuthor,
                    iconTint = RoyalMaroon,
                    testTagPrefix = "post_ugc_menu_${post.id}",
                    canEditDelete = canEditDelete,
                    onEditClick = if (onEditPost != null) ({ showEditPostDialog = true }) else null,
                    onDeleteClick = onDeletePost
                )
            }

            // 2. Main Visual Media OR Clean Text-Only Layout (Zero Blank Media Boxes & Zero Raw Base64 Text!)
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
            val hasRealPostMedia = isRenderableMediaUrl(effectivePostMediaUrl)
            val isPostVideo = isVideoMediaUrl(effectivePostMediaUrl, post.mediaType)

            if (hasRealPostMedia) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                ) {
                    if (post.categoryTag.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = SoftGoldCream,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, HeritageGold)
                            ) {
                                Text(
                                    text = post.categoryTag,
                                    color = RoyalMaroon,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                            if (isPostVideo) {
                                Surface(
                                    color = SaffronPrimary,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "🎬 वीडियो पोस्ट",
                                        color = Color.White,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (isPostVideo) {
                        InAppVideoPlayerBox(
                            videoUrl = effectivePostMediaUrl,
                            autoPlay = false,
                            loop = true,
                            showControls = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(265.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.2.dp, HeritageGold, RoundedCornerShape(14.dp))
                        )
                    } else {
                        RobustRemoteMediaImage(
                            url = effectivePostMediaUrl,
                            contentDescription = cleanBannerTitle.ifBlank { "समाज पोस्ट फोटो" },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(265.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.2.dp, HeritageGold, RoundedCornerShape(14.dp))
                                .clickable { onToggleLike() }
                        )
                    }

                    if (cleanBannerTitle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = cleanBannerTitle,
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (cleanBannerSubtitle.isNotBlank() && cleanBannerSubtitle != cleanCaption) {
                        Spacer(modifier = Modifier.height(3.dp))
                        com.example.ui.components.ExpandableSamajText(
                            text = cleanBannerSubtitle,
                            color = TextMutedBrown,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            collapsedMaxLines = 2,
                            testTag = "post_subtitle_expand_${post.id}"
                        )
                    }
                }
            } else if (post.useMaaJasmaPhoto) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                            )
                        )
                        .clickable { onToggleLike() }
                        .padding(16.dp)
                ) {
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
                            if (post.categoryTag.isNotBlank()) {
                                Surface(
                                    color = Color.Black.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, BrightGold)
                                ) {
                                    Text(
                                        text = post.categoryTag,
                                        color = BrightGold,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                            if (cleanBannerTitle.isNotBlank()) {
                                Text(
                                    text = cleanBannerTitle,
                                    color = BrightGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (cleanBannerSubtitle.isNotBlank()) {
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = cleanBannerSubtitle,
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            } else {
                // Clean, crisp text-only post header (NO oversized empty gradient frame)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SoftGoldCream.copy(alpha = 0.55f))
                        .border(1.dp, HeritageGold.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    if (post.categoryTag.isNotBlank()) {
                        Surface(
                            color = CardPureWhite,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, HeritageGold)
                        ) {
                            Text(
                                text = post.categoryTag,
                                color = RoyalMaroon,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    if (cleanBannerTitle.isNotBlank()) {
                        Text(
                            text = cleanBannerTitle,
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (cleanBannerSubtitle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        com.example.ui.components.ExpandableSamajText(
                            text = cleanBannerSubtitle,
                            color = TextMutedBrown,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            collapsedMaxLines = 2,
                            testTag = "post_text_subtitle_expand_${post.id}"
                        )
                    }
                }
            }

            // 3. Post Text Content / Caption (Compact default with "और पढ़ें / कम दिखाएं" toggle)
            if (cleanCaption.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    com.example.ui.components.ExpandableSamajText(
                        text = cleanCaption,
                        color = TextDarkBrown,
                        fontSize = 13.5.sp,
                        lineHeight = 19.5.sp,
                        collapsedMaxLines = 3,
                        expandLabelColor = DeepSaffron,
                        testTag = "post_caption_expand_${post.id}"
                    )
                }
            }

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.45f))

            // 4. Interaction Bar at the Bottom (Like with Red Heart, Comment Bottom Sheet trigger, Share, View Counter)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // LIKE BUTTON (Heart Icon -> Toggles to Red Heart + increments Like count)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onToggleLike() }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("post_like_btn_${post.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like Post",
                            tint = if (post.isLiked) LikeRedColor else RoyalMaroon,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${post.likesCount} लाइक्स",
                            color = if (post.isLiked) LikeRedColor else RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            modifier = Modifier.testTag("post_like_count_${post.id}")
                        )
                    }

                    // COMMENT BUBBLE BUTTON (Opens Material 3 Bottom Sheet)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onOpenComments() }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("post_comment_btn_${post.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Comments",
                            tint = RoyalMaroon,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${post.comments.size} कमेंट्स",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    // SHARE BUTTON
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSharePost() }
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Post",
                            tint = DeepSaffron,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                // VIEW COUNTER PILL
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SoftGoldCream)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = null,
                        tint = DeepSaffron,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${post.viewsCount} व्यूज",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalMaroon
                    )
                }
            }

            // 4B. Direct Owner / Admin Edit & Delete Action Row (Clearly visible on Feed Post Card)
            if (canEditDelete && (onEditPost != null || onDeletePost != null)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onEditPost != null) {
                        OutlinedButton(
                            onClick = { showEditPostDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("post_quick_edit_btn_${post.id}"),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, SaffronPrimary),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "पोस्ट एडिट करें",
                                tint = RoyalMaroon,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "एडिट (Edit)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = RoyalMaroon
                            )
                        }
                    }
                    if (onDeletePost != null) {
                        OutlinedButton(
                            onClick = { showDeletePostConfirmDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("post_quick_delete_btn_${post.id}"),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, Color(0xFFC62828)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0xFFFFEBEE),
                                contentColor = Color(0xFFC62828)
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteForever,
                                contentDescription = "पोस्ट डिलीट करें",
                                tint = Color(0xFFC62828),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "डिलीट (Delete)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = Color(0xFFC62828)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Preview of latest comment if available
            if (post.comments.isNotEmpty()) {
                val latest = post.comments.last()
                Surface(
                    color = IvoryBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenComments() }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${latest.authorName}: ",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = RoyalMaroon
                        )
                        Text(
                            text = latest.text,
                            fontSize = 12.sp,
                            color = TextDarkBrown,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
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
                        AsyncImage(
                            model = toCoilImageModel(previewMediaUrl),
                            contentDescription = "पोस्ट इमेज प्रीव्यू",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(12.dp))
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
    verifiedSuperAdminUid: String = SuperAdminIdentity.OFFICIAL_SUPER_ADMIN_UID
) {
    var locallyBlockedAuthorIds by remember { mutableStateOf(setOf<String>()) }
    val visibleReels = remember(reels, locallyBlockedAuthorIds) {
        reels.filterNot { it.authorId in locallyBlockedAuthorIds }
    }
    if (visibleReels.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFF140508))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            com.example.ui.components.SamajEmptyStateCard(
                titleHindi = "कोई रिकॉर्ड उपलब्ध नहीं है",
                subtitleHindi = "समाज रील्स में पहला वीडियो/फोटो साझा करने के लिए ऊपर '+' बटन दबाएं।"
            )
        }
        return
    }
    val pagerState = rememberPagerState(pageCount = { visibleReels.size })

    LaunchedEffect(focusedReelId, visibleReels) {
        val targetId = focusedReelId?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        val targetIndex = visibleReels.indexOfFirst { it.id == targetId }
        if (targetIndex >= 0) {
            runCatching { pagerState.scrollToPage(targetIndex) }
            onConsumeFocusedReel()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF140508))
            .testTag("vertical_reels_pager_container")
    ) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("vertical_reels_pager")
        ) { pageIndex ->
            val reel = visibleReels[pageIndex]
            val canManageReel = isAdmin || (currentUserUid.isNotBlank() && reel.authorId == currentUserUid)
            _SingleReelFullScreenPage(
                reel = reel,
                pageIndex = pageIndex,
                totalReels = visibleReels.size,
                isActivePage = pagerState.currentPage == pageIndex,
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
                isSuperAdminAuthor = SuperAdminIdentity.isSuperAdminUid(reel.authorId, verifiedSuperAdminUid)
            )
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
    isSuperAdminAuthor: Boolean = false
) {
    var showEditReelDialog by remember { mutableStateOf(false) }

    val hasRealReelMedia = isRenderableMediaUrl(reel.mediaUrl)
    val isReelVideo = isVideoMediaUrl(reel.mediaUrl, reel.mediaType)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = when (reel.visualThemeId % 4) {
                        0 -> listOf(Color(0xFF28060C), DeepMaroon, Color(0xFF471019), Color(0xFF180408))
                        1 -> listOf(Color(0xFF1A0E36), Color(0xFF3A1344), DeepMaroon, Color(0xFF140508))
                        2 -> listOf(Color(0xFF3B1A06), DeepSaffron, DeepMaroon, Color(0xFF180408))
                        else -> listOf(Color(0xFF0E2923), Color(0xFF1E4638), DeepMaroon, Color(0xFF140508))
                    }
                )
            )
    ) {
        if (hasRealReelMedia) {
            if (isReelVideo) {
                InAppVideoPlayerBox(
                    videoUrl = reel.mediaUrl,
                    autoPlay = isActivePage,
                    loop = true,
                    showControls = true,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                RobustRemoteMediaImage(
                    url = reel.mediaUrl,
                    contentDescription = reel.reelTitleHindi,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.42f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.70f)
                            )
                        )
                    )
            )
        }

        // TOP REELS HEADER BADGE + DEDICATED "⭕ समाज स्टोरीज़" OPTION NEXT TO REELS + UGC MENU
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = SaffronPrimary.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.2.dp, BrightGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayCircleFilled,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "रील्स (${pageIndex + 1}/$totalReels)",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }
                }

                if (onOpenStoriesOption != null) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.2.dp, BrightGold),
                        modifier = Modifier
                            .clickable { onOpenStoriesOption() }
                            .testTag("reels_open_stories_option_button")
                    ) {
                        Text(
                            text = "⭕ समाज स्टोरीज़",
                            color = BrightGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UgcThreeDotsMenuButton(
                    targetContentLabel = "रील: ${reel.reelTitleHindi}",
                    targetUserName = reel.authorName,
                    onReportSubmitted = onReportReel,
                    onBlockUserConfirmed = onBlockReelAuthor,
                    iconTint = BrightGold,
                    containerColor = Color.Black.copy(alpha = 0.5f),
                    testTagPrefix = "reel_ugc_menu_${reel.id}",
                    canEditDelete = canEditDelete,
                    onEditClick = if (onEditReel != null) ({ showEditReelDialog = true }) else null,
                    onDeleteClick = onDeleteReel
                )
            }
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
                        if (isRenderableMediaUrl(previewMediaUrl)) {
                            AsyncImage(
                                model = toCoilImageModel(previewMediaUrl),
                                contentDescription = "रील प्रीव्यू",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, HeritageGold, RoundedCornerShape(12.dp))
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                reelImagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                )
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

        // BOTTOM OVERLAY: LEFT = EYE VIEW COUNTER + CREATOR + FOLLOW + CAPTION, RIGHT = LIKE / COMMENT / SHARE
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.65f),
                            Color.Black.copy(alpha = 0.88f)
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // BOTTOM-LEFT: Eye Icon View Counter Badge + Author Info + Follow Button + Caption
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                // EYE ICON WITH VIEW COUNTER BADGE IN BOTTOM-LEFT CORNER (e.g., "1.2K व्यूज")
                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.2.dp, BrightGold),
                    modifier = Modifier.testTag("reel_view_counter_badge_${reel.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = "Reel Views",
                            tint = BrightGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = reel.viewsLabel,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Author Avatar + Name + Dynamic Follow / Unfollow Button
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RoyalMemberAvatar(
                        initials = reel.authorName.firstOrNull()?.toString() ?: "ओ",
                        size = 42.dp,
                        avatarStyleId = reel.avatarStyleId
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = reel.authorName,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isSuperAdminAuthor) {
                                SuperAdminVerifiedBadge(
                                    iconSize = 13.dp,
                                    onDarkBackground = true,
                                    testTag = "reel_super_admin_badge_${reel.id}"
                                )
                            }
                        }
                        Text(
                            text = reel.authorLocation,
                            color = BrightGold,
                            fontSize = 11.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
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
                    color = SoftGoldCream,
                    fontSize = 12.8.sp,
                    lineHeight = 18.sp,
                    collapsedMaxLines = 2,
                    expandLabelColor = BrightGold,
                    testTag = "reel_caption_expand_${reel.id}"
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Audio Ticker Row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = BrightGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = reel.audioTrackName,
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // BOTTOM-RIGHT: Vertical Action Column (Heart Like, Comment Bubble, Share)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. HEART LIKE ACTION
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onToggleLike() }
                        .testTag("reel_like_btn_${reel.id}")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, if (reel.isLiked) LikeRedColor else BrightGold),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (reel.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Like Reel",
                                tint = if (reel.isLiked) LikeRedColor else Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${reel.likesCount} लाइक्स",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp
                    )
                }

                // 2. COMMENT BUBBLE ACTION
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onOpenComments() }
                        .testTag("reel_comment_btn_${reel.id}")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, BrightGold),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = "Reel Comments",
                                tint = Color.White,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${reel.comments.size} कमेंट्स",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp
                    )
                }

                // 3. SHARE ACTION
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onShareReel() }
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, BrightGold),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share Reel",
                                tint = BrightGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "शेयर",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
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
    verifiedSuperAdminUid: String = SuperAdminIdentity.OFFICIAL_SUPER_ADMIN_UID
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
                                            if (SuperAdminIdentity.isSuperAdminUid(comment.authorId, verifiedSuperAdminUid)) {
                                                SuperAdminVerifiedBadge(
                                                    iconSize = 12.dp,
                                                    testTag = "comment_super_admin_badge_${comment.id}"
                                                )
                                            }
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
                                                    onReportComment(comment, reason)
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
