package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.model.SamajMember
import com.example.model.SocialPost
import com.example.model.SocialReel
import com.example.ui.components.InAppVideoPlayerBox
import com.example.ui.components.MaaJasmaDivinePortraitFrame
import com.example.ui.components.MemberVerificationBadge
import com.example.ui.components.RobustRemoteMediaImage
import com.example.ui.components.RoyalMemberAvatar
import com.example.ui.components.SuperAdminIdentity
import com.example.ui.components.SuperAdminVerifiedBadge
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

/**
 * Instagram-style Profile Content Grid Section:
 * - Tab 1: 𐌔 (पोस्ट्स - Grid View): Shows all posts uploaded by the current user in a 3-column square grid layout.
 * - Tab 2: 🎬 (रील्स - Reels View): Shows vertical video thumbnails uploaded by the user with small view counter badges in the corner.
 * - Tab 3: 🏷️ (टैग्ड / सेव्ड - Saved Posts): Shows community saved items.
 * - Clicking any grid thumbnail opens that specific post or plays that reel in full view.
 */
@Composable
fun InstagramProfileContentGrid(
    currentUser: SamajMember,
    userPosts: List<SocialPost>,
    userReels: List<SocialReel>,
    savedPosts: List<SocialPost>,
    onTogglePostLike: (String) -> Unit,
    onAddPostComment: (postId: String, text: String) -> Unit,
    onToggleReelLike: (String) -> Unit,
    onAddReelComment: (reelId: String, text: String) -> Unit,
    onOpenCreateContent: () -> Unit,
    onSharePost: () -> Unit,
    modifier: Modifier = Modifier,
    activeUserUid: String = currentUser.uid,
    isAdmin: Boolean = false,
    verifiedSuperAdminUid: String = SuperAdminIdentity.OFFICIAL_SUPER_ADMIN_UID,
    blueTickMemberIds: Set<String> = emptySet(),
    onEditPost: (postId: String, title: String, subtitle: String, caption: String, newMediaUri: String?) -> Unit = { _, _, _, _, _ -> },
    onDeletePost: (String) -> Unit = {},
    onEditReel: (reelId: String, title: String, caption: String, audioTrack: String, newMediaUri: String?) -> Unit = { _, _, _, _, _ -> },
    onDeleteReel: (String) -> Unit = {}
) {
    var selectedGridTab by remember { mutableIntStateOf(0) } // 0: Posts, 1: Reels, 2: Saved
    var activeDetailPostId by remember { mutableStateOf<String?>(null) }
    var activeDetailReelId by remember { mutableStateOf<String?>(null) }

    val activeDetailPost = remember(activeDetailPostId, userPosts, savedPosts) {
        activeDetailPostId?.let { id ->
            userPosts.firstOrNull { it.id == id } ?: savedPosts.firstOrNull { it.id == id }
        }
    }
    val activeDetailReel = remember(activeDetailReelId, userReels) {
        activeDetailReelId?.let { id ->
            userReels.firstOrNull { it.id == id }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(IvoryBackground)
    ) {
        // INSTAGRAM-STYLE TAB BAR (48.dp touch target aur clear separation)
        Surface(
            color = CardPureWhite,
            shape = RoundedCornerShape(14.dp),
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf(
                    Triple(0, Icons.Default.GridOn, "पोस्ट्स (${userPosts.size})"),
                    Triple(1, Icons.Default.Movie, "रील्स (${userReels.size})"),
                    Triple(2, Icons.Default.Bookmark, "सेव्ड (${savedPosts.size})")
                )

                tabs.forEach { (tabIdx, icon, label) ->
                    val isSelected = selectedGridTab == tabIdx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) SoftGoldCream else Color.Transparent)
                            .clickable { selectedGridTab = tabIdx }
                            .padding(horizontal = 4.dp, vertical = 8.dp)
                            .testTag("profile_grid_tab_$tabIdx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) SaffronPrimary else TextMutedBrown,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (isSelected) RoyalMaroon else TextDarkBrown,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))

        // GRID CONTENT BASED ON TAB (Non-nested 3-Column Square Grid for smooth scrolling inside LazyColumn)
        when (selectedGridTab) {
            0 -> {
                // TAB 1: 3-COLUMN SQUARE POSTS & REELS GRID
                if (userPosts.isEmpty() && userReels.isEmpty()) {
                    _EmptyProfileContentPlaceholder(
                        title = "अभी तक कोई पोस्ट नहीं डाली है",
                        subtitle = "समाज बंधुओं के साथ अपने विचार, कुलदेवी दर्शन या समाचार साझा करें।",
                        actionLabel = "➕ नई पोस्ट डालें",
                        onAction = onOpenCreateContent
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                            .testTag("user_posts_grid"),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // 3-Column Square Grid of User's Uploaded Posts
                        userPosts.chunked(3).forEach { rowPosts ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                rowPosts.forEach { post ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        _SquarePostGridItem(
                                            post = post,
                                            onClick = { activeDetailPostId = post.id }
                                        )
                                    }
                                }
                                repeat(3 - rowPosts.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        // Also show User's Uploaded Reels in a 3-Column Row right below in the main grid
                        if (userReels.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "🎬 अपलोड की गई रील्स (${userReels.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalMaroon,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                            userReels.chunked(3).forEach { rowReels ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    rowReels.forEach { reel ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            _VerticalReelGridItem(
                                                reel = reel,
                                                onClick = { activeDetailReelId = reel.id }
                                            )
                                        }
                                    }
                                    repeat(3 - rowReels.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // TAB 2: 3-COLUMN VERTICAL REELS GRID
                if (userReels.isEmpty()) {
                    _EmptyProfileContentPlaceholder(
                        title = "अभी तक कोई रील अपलोड नहीं की है",
                        subtitle = "माता जसमा आरती या समाज की कोई भी गौरव रील या वीडियो अपलोड करें।",
                        actionLabel = "🎬 नई रील अपलोड करें",
                        onAction = onOpenCreateContent
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                            .testTag("user_reels_grid"),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        userReels.chunked(3).forEach { rowReels ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                rowReels.forEach { reel ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        _VerticalReelGridItem(
                                            reel = reel,
                                            onClick = { activeDetailReelId = reel.id }
                                        )
                                    }
                                }
                                repeat(3 - rowReels.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                // TAB 3: 3-COLUMN SAVED POSTS GRID
                if (savedPosts.isEmpty()) {
                    _EmptyProfileContentPlaceholder(
                        title = "कोई सेव्ड पोस्ट नहीं मिली",
                        subtitle = "समाज टाइमलाइन से पसंदीदा पोस्ट्स को बुकमार्क कर यहाँ देखें।",
                        actionLabel = "टाइमलाइन देखें",
                        onAction = onOpenCreateContent
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                            .testTag("user_saved_grid"),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        savedPosts.chunked(3).forEach { rowPosts ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                rowPosts.forEach { post ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        _SquarePostGridItem(
                                            post = post,
                                            isSavedItem = true,
                                            onClick = { activeDetailPostId = post.id }
                                        )
                                    }
                                }
                                repeat(3 - rowPosts.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // FULL POST DETAIL MODAL DIALOG WHEN A GRID THUMBNAIL IS CLICKED
    if (activeDetailPost != null) {
        val post = activeDetailPost
        val canManagePost = isAdmin ||
            (post.authorId.isNotBlank() && activeUserUid.isNotBlank() && post.authorId == activeUserUid)
        _SinglePostDetailDialog(
            post = post,
            canEditDelete = canManagePost,
            verifiedSuperAdminUid = verifiedSuperAdminUid,
            isBlueTickAuthor = post.authorId in blueTickMemberIds,
            blueTickMemberIds = blueTickMemberIds,
            onToggleLike = { onTogglePostLike(post.id) },
            onAddComment = { commentText -> onAddPostComment(post.id, commentText) },
            onEditPost = { title, subtitle, caption, newMediaUri ->
                onEditPost(post.id, title, subtitle, caption, newMediaUri)
            },
            onDeletePost = {
                activeDetailPostId = null
                onDeletePost(post.id)
            },
            onShare = onSharePost,
            onDismiss = { activeDetailPostId = null }
        )
    }

    // FULL REEL PLAYER MODAL DIALOG WHEN A REEL THUMBNAIL IS CLICKED
    if (activeDetailReel != null) {
        val reel = activeDetailReel
        val canManageReel = isAdmin ||
            (reel.authorId.isNotBlank() && activeUserUid.isNotBlank() && reel.authorId == activeUserUid)
        _SingleReelDetailDialog(
            reel = reel,
            canEditDelete = canManageReel,
            verifiedSuperAdminUid = verifiedSuperAdminUid,
            isBlueTickAuthor = reel.authorId in blueTickMemberIds,
            onToggleLike = { onToggleReelLike(reel.id) },
            onAddComment = { text -> onAddReelComment(reel.id, text) },
            onEditReel = { title, caption, audioTrack, newMediaUri ->
                onEditReel(reel.id, title, caption, audioTrack, newMediaUri)
            },
            onDeleteReel = {
                activeDetailReelId = null
                onDeleteReel(reel.id)
            },
            onShare = onSharePost,
            onDismiss = { activeDetailReelId = null }
        )
    }
}

/**
 * 3-Column Square Post Grid Item (1:1 Aspect Ratio)
 */
@Composable
private fun _SquarePostGridItem(
    post: SocialPost,
    isSavedItem: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag("post_grid_item_${post.id}"),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val gridContext = LocalContext.current
            val hasRealMedia = isRenderableMediaUrl(post.mediaUrl)
            val isVideo = remember(post.mediaUrl, post.mediaType, gridContext) {
                isVideoMediaUrl(post.mediaUrl, post.mediaType, gridContext)
            }
            if (hasRealMedia && !isVideo) {
                RobustRemoteMediaImage(
                    url = post.mediaUrl,
                    contentDescription = post.bannerTitleHindi,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (hasRealMedia && isVideo) {
                com.example.ui.components.VideoFrameThumbnailImage(
                    videoUrl = post.mediaUrl,
                    contentDescription = post.bannerTitleHindi.ifBlank { "वीडियो पोस्ट" },
                    contentScale = ContentScale.Crop,
                    maxSizePx = 420,
                    showPlayIconOverlay = true,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (post.useMaaJasmaPhoto) {
                Image(
                    painter = painterResource(id = R.drawable.img_maa_jasma_shrine),
                    contentDescription = post.bannerTitleHindi,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Gradient Background based on Theme
                val gradColors = when (post.visualThemeId % 4) {
                    0 -> listOf(RoyalMaroon, DeepSaffron)
                    1 -> listOf(DeepMaroon, RoyalMaroon)
                    2 -> listOf(DeepSaffron, BrightGold)
                    else -> listOf(RoyalMaroon, Color(0xFF880E4F))
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(gradColors)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WbSunny,
                        contentDescription = null,
                        tint = BrightGold.copy(alpha = 0.35f),
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = post.bannerTitleHindi.take(24),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                }
            }

            // Top-right saved indicator badge if applicable
            if (isSavedItem) {
                Surface(
                    color = Color.Black.copy(alpha = 0.5f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = "Saved",
                        tint = BrightGold,
                        modifier = Modifier
                            .padding(3.dp)
                            .size(12.dp)
                    )
                }
            }

            // Bottom Scrim with Likes Indicator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))
                        )
                    )
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Likes",
                            tint = if (post.isLiked) Color.Red else Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${post.likesCount}",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (post.comments.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = "Comments",
                                tint = Color.White,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${post.comments.size}",
                                color = Color.White,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 3-Column Vertical Reel Grid Item (9:14 Aspect Ratio) with View Counter Badge
 */
@Composable
private fun _VerticalReelGridItem(
    reel: SocialReel,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(9f / 14f)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag("reel_grid_item_${reel.id}"),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val gridContext = LocalContext.current
            val effectiveReelMediaUrl = remember(reel.id, reel.videoUrl, reel.mediaUrl) {
                reel.videoUrl.ifBlank { reel.mediaUrl }.trim()
            }
            val hasRealReelMedia = isRenderableMediaUrl(effectiveReelMediaUrl)
            val hasThumbnailUrl = isRenderableMediaUrl(reel.thumbnailUrl)
            val isVideoReel = remember(reel.id, effectiveReelMediaUrl, reel.videoUrl, reel.mediaType, gridContext) {
                reel.videoUrl.isNotBlank() || isVideoMediaUrl(effectiveReelMediaUrl, reel.mediaType, gridContext)
            }
            if (hasRealReelMedia && !isVideoReel) {
                RobustRemoteMediaImage(
                    url = effectiveReelMediaUrl,
                    contentDescription = reel.reelTitleHindi,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (hasRealReelMedia && isVideoReel) {
                com.example.ui.components.VideoFrameThumbnailImage(
                    videoUrl = effectiveReelMediaUrl,
                    thumbnailUrl = reel.thumbnailUrl,
                    contentDescription = reel.reelTitleHindi.ifBlank { "वीडियो रील" },
                    contentScale = ContentScale.Crop,
                    maxSizePx = 420,
                    showPlayIconOverlay = false,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (hasThumbnailUrl) {
                RobustRemoteMediaImage(
                    url = reel.thumbnailUrl,
                    contentDescription = reel.reelTitleHindi.ifBlank { "वीडियो रील" },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (reel.useMaaJasmaPhoto) {
                Image(
                    painter = painterResource(id = R.drawable.img_maa_jasma_shrine),
                    contentDescription = reel.reelTitleHindi,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                val gradColors = when (reel.visualThemeId % 4) {
                    0 -> listOf(RoyalMaroon, DeepSaffron)
                    1 -> listOf(DeepMaroon, Color(0xFF6A1B9A))
                    2 -> listOf(Color(0xFFB71C1C), DeepSaffron)
                    else -> listOf(RoyalMaroon, Color(0xFF3E2723))
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(gradColors)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayCircleFilled,
                            contentDescription = null,
                            tint = BrightGold.copy(alpha = 0.8f),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = reel.reelTitleHindi.take(28),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Top Play Badge
            Surface(
                color = Color.Black.copy(alpha = 0.45f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .padding(2.dp)
                        .size(13.dp)
                )
            }

            // Bottom Corner View Counter Badge ("▶ 1.5K व्यूज")
            Surface(
                color = Color.Black.copy(alpha = 0.7f),
                shape = RoundedCornerShape(topEnd = 8.dp),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = BrightGold,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = reel.viewsLabel,
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Empty State for Profile Content Tab
 */
@Composable
private fun _EmptyProfileContentPlaceholder(
    title: String,
    subtitle: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Surface(
        color = CardPureWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, HeritageGold.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(SoftGoldCream)
                    .border(1.5.dp, HeritageGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Movie,
                    contentDescription = null,
                    tint = SaffronPrimary,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = RoyalMaroon,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = TextMutedBrown,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                border = BorderStroke(1.dp, HeritageGold)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(actionLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Full Post Detail Modal Dialog with Interactive Likes, Comments & Caption
 */
@Composable
private fun _SinglePostDetailDialog(
    post: SocialPost,
    canEditDelete: Boolean,
    verifiedSuperAdminUid: String = SuperAdminIdentity.OFFICIAL_SUPER_ADMIN_UID,
    isBlueTickAuthor: Boolean = false,
    blueTickMemberIds: Set<String> = emptySet(),
    onToggleLike: () -> Unit,
    onAddComment: (String) -> Unit,
    onEditPost: (title: String, subtitle: String, caption: String, newMediaUri: String?) -> Unit,
    onDeletePost: () -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    var newCommentText by remember { mutableStateOf("") }
    var showEditPostDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            color = CardPureWhite,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        RoyalMemberAvatar(
                            initials = post.authorName.firstOrNull()?.toString() ?: "ओ",
                            size = 40.dp,
                            avatarStyleId = post.avatarStyleId
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = post.authorName,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalMaroon,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                MemberVerificationBadge(
                                    isSuperAdmin = SuperAdminIdentity.isSuperAdminUid(post.authorId, verifiedSuperAdminUid),
                                    hasBlueTick = isBlueTickAuthor,
                                    iconSize = 13.dp,
                                    superAdminTestTag = "profile_post_detail_super_admin_badge_${post.id}",
                                    blueTickTestTag = "profile_post_detail_blue_tick_badge_${post.id}"
                                )
                            }
                            Text(
                                text = "${post.authorLocation} • ${post.timeAgo}",
                                fontSize = 11.sp,
                                color = TextMutedBrown
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = RoyalMaroon)
                    }
                }

                // Owner Edit & Delete Action Row (Always Visible for Own Posts in Profile View)
                if (canEditDelete) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showEditPostDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("profile_post_detail_edit_btn_${post.id}"),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, SaffronPrimary),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = SoftGoldCream)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "पोस्ट एडिट करें",
                                tint = RoyalMaroon,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "एडिट (Edit)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp,
                                color = RoyalMaroon
                            )
                        }

                        Button(
                            onClick = { showDeleteConfirmDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("profile_post_detail_delete_btn_${post.id}"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFC62828),
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteForever,
                                contentDescription = "पोस्ट डिलीट करें",
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "डिलीट (Delete)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // Edge-to-Edge Full-Width Post Media (Real Video / Image / Maa Jasma + Saved Filter & Creative Overlays)
                val detailContext = LocalContext.current
                val hasRealPostMedia = isRenderableMediaUrl(post.mediaUrl)
                val isPostVideo = remember(post.mediaUrl, post.mediaType, detailContext) {
                    isVideoMediaUrl(post.mediaUrl, post.mediaType, detailContext)
                }
                val postFilter = remember(post.mediaFilterId) {
                    com.example.ui.components.MediaVisualFilter.fromId(post.mediaFilterId)
                }
                val hasCreativeOverlay = post.overlayText.isNotBlank() || post.overlayEmoji.isNotBlank() || postFilter != com.example.ui.components.MediaVisualFilter.ORIGINAL
                if (hasRealPostMedia || post.useMaaJasmaPhoto || hasCreativeOverlay) {
                    var detailMediaAspectRatio by remember(post.id, post.mediaUrl) { mutableStateOf(1f) }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp, max = 520.dp)
                            .aspectRatio(detailMediaAspectRatio.coerceIn(0.5625f, 1.91f))
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        if (hasRealPostMedia && isPostVideo) {
                            androidx.compose.runtime.key(post.id, post.mediaUrl) {
                                InAppVideoPlayerBox(
                                    videoUrl = post.mediaUrl,
                                    autoPlay = true,
                                    loop = true,
                                    showControls = true,
                                    resizeModeFit = true,
                                    onVideoAspectRatioChanged = { ratio ->
                                        if (ratio.isFinite() && ratio > 0f) {
                                            detailMediaAspectRatio = ratio.coerceIn(0.5625f, 1.91f)
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        } else if (hasRealPostMedia) {
                            RobustRemoteMediaImage(
                                url = post.mediaUrl,
                                contentDescription = post.bannerTitleHindi,
                                contentScale = ContentScale.Fit,
                                colorFilter = postFilter.toColorFilter(),
                                onAspectRatioResolved = { ratio ->
                                    if (ratio.isFinite() && ratio > 0f) {
                                        detailMediaAspectRatio = ratio.coerceIn(0.5625f, 1.91f)
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else if (post.useMaaJasmaPhoto) {
                            Image(
                                painter = painterResource(id = R.drawable.img_maa_jasma_shrine),
                                contentDescription = post.bannerTitleHindi,
                                contentScale = ContentScale.Fit,
                                colorFilter = postFilter.toColorFilter(),
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(listOf(Color(0xFF2D0A10), DeepMaroon, DeepSaffron))
                                    )
                            )
                        }
                        com.example.ui.components.MediaCreativeOverlayLayer(
                            mediaFilterId = post.mediaFilterId,
                            overlayText = post.overlayText,
                            overlayEmoji = post.overlayEmoji,
                            overlayTextColorHex = post.overlayTextColorHex,
                            overlayPosition = post.overlayPosition,
                            applyVideoTintOverlay = (hasRealPostMedia && isPostVideo) || (!hasRealPostMedia && !post.useMaaJasmaPhoto)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {

                // Title & Caption (Sanitized + Compact Expandable)
                val cleanDetailTitle = remember(post.bannerTitleHindi) {
                    com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(post.bannerTitleHindi)
                }
                val cleanDetailSubtitle = remember(post.bannerSubtitleHindi) {
                    com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(post.bannerSubtitleHindi)
                }
                if (cleanDetailTitle.isNotBlank()) {
                    Text(
                        text = cleanDetailTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (cleanDetailSubtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    com.example.ui.components.ExpandableSamajText(
                        text = cleanDetailSubtitle,
                        color = DeepSaffron,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        collapsedMaxLines = 2,
                        testTag = "profile_post_subtitle_expand_${post.id}"
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                com.example.ui.components.ExpandableSamajText(
                    text = post.captionHindi,
                    color = TextDarkBrown,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    collapsedMaxLines = 4,
                    expandLabelColor = DeepSaffron,
                    testTag = "profile_post_caption_expand_${post.id}"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Like & Share Interaction Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SoftGoldCream)
                        .border(1.dp, HeritageGold, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable(onClick = onToggleLike)
                            .testTag("dialog_like_button")
                    ) {
                        Icon(
                            imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (post.isLiked) Color.Red else RoyalMaroon,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${post.likesCount} लाइक्स",
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon,
                            fontSize = 13.sp
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(onClick = onShare)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = DeepSaffron, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("शेयर करें", fontWeight = FontWeight.Bold, color = DeepSaffron, fontSize = 12.5.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Comments List
                Text(
                    text = "कमेंट्स (${post.comments.size}):",
                    fontWeight = FontWeight.Bold,
                    color = RoyalMaroon,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                if (post.comments.isEmpty()) {
                    Text(
                        text = "अभी तक कोई कमेंट नहीं है। पहला कमेंट आप करें!",
                        fontSize = 12.sp,
                        color = TextMutedBrown
                    )
                } else {
                    post.comments.forEach { comment ->
                        Surface(
                            color = IvoryBackground,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = comment.authorName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = RoyalMaroon,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        MemberVerificationBadge(
                                            isSuperAdmin = SuperAdminIdentity.isSuperAdminUid(comment.authorId, verifiedSuperAdminUid),
                                            hasBlueTick = comment.authorId in blueTickMemberIds,
                                            iconSize = 11.dp,
                                            superAdminTestTag = "profile_comment_super_admin_badge_${comment.id}",
                                            blueTickTestTag = "profile_comment_blue_tick_badge_${comment.id}"
                                        )
                                    }
                                    Text(
                                        text = comment.timeAgo,
                                        fontSize = 10.sp,
                                        color = TextMutedBrown
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = comment.text,
                                    fontSize = 12.sp,
                                    color = TextDarkBrown
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Add Comment Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newCommentText,
                        onValueChange = { newCommentText = it },
                        placeholder = { Text("कमेंट लिखें (उदा. जय माता जसमा)...", fontSize = 12.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dialog_comment_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SaffronPrimary,
                            unfocusedBorderColor = HeritageGold
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (newCommentText.isNotBlank()) {
                                onAddComment(newCommentText.trim())
                                newCommentText = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                    ) {
                        Text("भेजें", fontWeight = FontWeight.Bold)
                    }
                }
                }
            }
        }
    }

    // EDIT POST DIALOG (With Title, Subtitle, Caption & Real Image Picker)
    if (showEditPostDialog) {
        var editedTitle by remember(post.id) { mutableStateOf(com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(post.bannerTitleHindi)) }
        var editedSubtitle by remember(post.id) { mutableStateOf(com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(post.bannerSubtitleHindi)) }
        var editedCaption by remember(post.id) { mutableStateOf(com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(post.captionHindi)) }
        var editedMediaUri by remember(post.id) { mutableStateOf<String?>(null) }

        val imagePickerLauncher = rememberLauncherForActivityResult(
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
                        val previewCtx = LocalContext.current
                        val postPreviewReq = remember(previewMediaUrl) {
                            com.example.ui.components.buildBoundedImageRequest(
                                context = previewCtx,
                                url = previewMediaUrl,
                                maxWidthPx = 720,
                                maxHeightPx = 720
                            )
                        }
                        AsyncImage(
                            model = postPreviewReq,
                            contentDescription = "पोस्ट प्रीव्यू इमेज",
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
                            imagePickerLauncher.launch(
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

    // PERMANENT DELETE CONFIRMATION DIALOG
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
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
                        showDeleteConfirmDialog = false
                        onDeletePost()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                    modifier = Modifier.testTag("confirm_delete_profile_post_btn")
                ) {
                    Text("हां, हटाएं (Delete)", fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("रद्द करें", color = RoyalMaroon, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

/**
 * Full Reel Player Modal Dialog with Audio Track, Likes, Comments, Edit & Delete
 */
@Composable
private fun _SingleReelDetailDialog(
    reel: SocialReel,
    canEditDelete: Boolean,
    verifiedSuperAdminUid: String = SuperAdminIdentity.OFFICIAL_SUPER_ADMIN_UID,
    isBlueTickAuthor: Boolean = false,
    onToggleLike: () -> Unit,
    onAddComment: (String) -> Unit,
    onEditReel: (title: String, caption: String, audioTrack: String, newMediaUri: String?) -> Unit,
    onDeleteReel: () -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    var newCommentText by remember { mutableStateOf("") }
    var showCommentsSection by remember { mutableStateOf(false) }
    var showEditReelDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            // Background Media / Video / Murti / Theme + Saved Filter, Overlays & Streaming Music
            val detailContext = LocalContext.current
            var refreshedReelOverride by remember(reel.id) { mutableStateOf<SocialReel?>(null) }
            val activeReel = refreshedReelOverride ?: reel
            val effectiveReelMediaUrl = remember(activeReel.id, activeReel.videoUrl, activeReel.mediaUrl) {
                activeReel.videoUrl.ifBlank { activeReel.mediaUrl }.trim()
            }
            val hasRealReelMedia = isRenderableMediaUrl(effectiveReelMediaUrl)
            val isReelVideo = remember(activeReel.id, effectiveReelMediaUrl, activeReel.videoUrl, activeReel.mediaType, detailContext) {
                activeReel.mediaType.equals("VIDEO", ignoreCase = true) ||
                    activeReel.videoUrl.isNotBlank() ||
                    isVideoMediaUrl(effectiveReelMediaUrl, activeReel.mediaType, detailContext)
            }
            val triggerFreshProfileReelFetch: () -> Unit = {
                com.example.SamajApplication.onRefreshReelDocHook?.invoke(activeReel.id) { fresh ->
                    if (fresh != null) {
                        refreshedReelOverride = fresh
                    }
                }
            }
            val hasReelMusic = activeReel.audioPreviewUrl.isNotBlank()
            var isProfileReelMusicMuted by remember(activeReel.id) { mutableStateOf(false) }
            var isProfileReelVideoPlaying by remember(activeReel.id) { mutableStateOf(true) }
            val reelFilter = remember(activeReel.mediaFilterId) {
                com.example.ui.components.MediaVisualFilter.fromId(activeReel.mediaFilterId)
            }
            if (hasReelMusic) {
                com.example.ui.components.BackgroundMusicStreamPlayer(
                    audioUrl = activeReel.audioPreviewUrl,
                    isPlaying = !isReelVideo || isProfileReelVideoPlaying,
                    isMuted = isProfileReelMusicMuted,
                    loop = true
                )
            }
            if (hasRealReelMedia && isReelVideo) {
                androidx.compose.runtime.key(activeReel.id, effectiveReelMediaUrl) {
                    InAppVideoPlayerBox(
                        videoUrl = effectiveReelMediaUrl,
                        thumbnailUrl = activeReel.thumbnailUrl,
                        autoPlay = true,
                        loop = true,
                        showControls = true,
                        muteButtonAtTopStart = true,
                        forceMuteOriginalAudio = hasReelMusic,
                        resizeModeFit = true,
                        onPlayStateChanged = { isProfileReelVideoPlaying = it },
                        onPlaybackErrorRefreshRequested = { _, _ -> triggerFreshProfileReelFetch() },
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black)
                    )
                }
            } else if (hasRealReelMedia) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    RobustRemoteMediaImage(
                        url = effectiveReelMediaUrl,
                        contentDescription = reel.reelTitleHindi,
                        contentScale = ContentScale.Fit,
                        colorFilter = reelFilter.toColorFilter(),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else if (reel.useMaaJasmaPhoto) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_maa_jasma_shrine),
                        contentDescription = reel.reelTitleHindi,
                        contentScale = ContentScale.Fit,
                        colorFilter = reelFilter.toColorFilter(),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(DeepMaroon, RoyalMaroon, DeepSaffron))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircleFilled,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.size(72.dp)
                    )
                }
            }

            // Saved visual filter tint (for video/gradient reels) + saved Emoji & Text sticker overlay
            com.example.ui.components.MediaCreativeOverlayLayer(
                mediaFilterId = reel.mediaFilterId,
                overlayText = reel.overlayText,
                overlayEmoji = reel.overlayEmoji,
                overlayTextColorHex = reel.overlayTextColorHex,
                overlayPosition = reel.overlayPosition,
                applyVideoTintOverlay = (hasRealReelMedia && isReelVideo) || (!hasRealReelMedia && !reel.useMaaJasmaPhoto),
                topPaddingDp = 96,
                bottomPaddingDp = 160
            )

            // Lightweight bottom gradient scrim only (keeps video bright & crisp edge-to-edge)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.78f)
                            )
                        )
                    )
            )

            // Clean Top-Right Actions (Edit, Delete & Close — mute sits cleanly at Top-Start)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (canEditDelete) {
                    IconButton(
                        onClick = { showEditReelDialog = true },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                            .testTag("profile_reel_detail_edit_btn_${reel.id}")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "रील एडिट करें", tint = Color.White, modifier = Modifier.size(19.dp))
                    }
                    IconButton(
                        onClick = { showDeleteConfirmDialog = true },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFC62828).copy(alpha = 0.8f))
                            .testTag("profile_reel_detail_delete_btn_${reel.id}")
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = "रील डिलीट करें", tint = Color.White, modifier = Modifier.size(19.dp))
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            // Clean Borderless Right Action Sidebar (Like, Comment, Share, Views)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 14.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onToggleLike() }
                ) {
                    Icon(
                        imageVector = if (reel.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (reel.isLiked) Color.Red else Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Text("${reel.likesCount}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { showCommentsSection = !showCommentsSection }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = "Comments",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                    Text("${reel.comments.size}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                IconButton(onClick = onShare, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White, modifier = Modifier.size(25.dp))
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Visibility, contentDescription = "Views", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(19.dp))
                    Text(reel.viewsLabel.replace(" व्यूज", ""), color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Bottom Reel Details
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .navigationBarsPadding()
                    .fillMaxWidth(0.80f)
                    .padding(16.dp)
            ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RoyalMemberAvatar(
                            initials = reel.authorName.firstOrNull()?.toString() ?: "ओ",
                            size = 36.dp,
                            avatarStyleId = reel.avatarStyleId
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = reel.authorName,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            MemberVerificationBadge(
                                isSuperAdmin = SuperAdminIdentity.isSuperAdminUid(reel.authorId, verifiedSuperAdminUid),
                                hasBlueTick = isBlueTickAuthor,
                                iconSize = 13.dp,
                                onDarkBackground = true,
                                superAdminTestTag = "profile_reel_detail_super_admin_badge_${reel.id}",
                                blueTickTestTag = "profile_reel_detail_blue_tick_badge_${reel.id}"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(reel.reelTitleHindi),
                        color = BrightGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    com.example.ui.components.ExpandableSamajText(
                        text = reel.captionHindi,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        collapsedMaxLines = 2,
                        expandLabelColor = BrightGold,
                        testTag = "profile_reel_caption_expand_${reel.id}"
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    // Audio Ticker / Attached Music Pill
                    if (hasReelMusic) {
                        com.example.ui.components.AttachedMusicBadgePill(
                            trackName = reel.audioTrackName,
                            artistName = reel.audioArtistName,
                            artworkUrl = reel.audioArtworkUrl,
                            isMuted = isProfileReelMusicMuted,
                            onToggleMute = { isProfileReelMusicMuted = !isProfileReelMusicMuted }
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MusicNote, contentDescription = null, tint = BrightGold, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = reel.audioTrackName,
                                color = SoftGoldCream,
                                fontSize = 10.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

    if (showEditReelDialog) {
        var editedTitle by remember(reel.id) { mutableStateOf(com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(reel.reelTitleHindi)) }
        var editedCaption by remember(reel.id) { mutableStateOf(com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(reel.captionHindi)) }
        var editedAudio by remember(reel.id) { mutableStateOf(reel.audioTrackName) }
        var editedMediaUri by remember(reel.id) { mutableStateOf<String?>(null) }

        val imagePickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                editedMediaUri = uri.toString()
            }
        }
        val previewMediaUrl = editedMediaUri ?: reel.videoUrl.ifBlank { reel.mediaUrl }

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
                        val reelPreviewCtx = LocalContext.current
                        val previewIsVideo = remember(previewMediaUrl, reel.mediaType, reelPreviewCtx) {
                            isVideoMediaUrl(previewMediaUrl, if (editedMediaUri == null) reel.mediaType else null, reelPreviewCtx)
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
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black)
                                    .border(1.dp, HeritageGold, RoundedCornerShape(12.dp))
                            )
                        } else {
                            val reelPreviewReq = remember(previewMediaUrl) {
                                com.example.ui.components.buildBoundedImageRequest(
                                    context = reelPreviewCtx,
                                    url = previewMediaUrl,
                                    maxWidthPx = 720,
                                    maxHeightPx = 720
                                )
                            }
                            AsyncImage(
                                model = reelPreviewReq,
                                contentDescription = "रील प्रीव्यू",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black)
                                    .border(1.dp, HeritageGold, RoundedCornerShape(12.dp))
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            imagePickerLauncher.launch(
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

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            containerColor = CardPureWhite,
            title = {
                Text(
                    text = "🗑️ रील हटाएं (Delete Reel)?",
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFC62828),
                    fontSize = 16.sp
                )
            },
            text = {
                Text(
                    text = "क्या आप वाकई इस रील को स्थायी रूप से हटाना चाहते हैं? यह ऐप और Firestore दोनों से तुरंत हट जाएगी।",
                    color = TextDarkBrown,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteReel()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                    modifier = Modifier.testTag("confirm_delete_profile_reel_btn")
                ) {
                    Text("हां, हटाएं (Delete)", fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("रद्द करें", color = RoyalMaroon, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
