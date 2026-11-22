package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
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
import com.example.ui.components.MaaJasmaDivinePortraitFrame
import com.example.ui.components.RoyalMemberAvatar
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
    modifier: Modifier = Modifier
) {
    var selectedGridTab by remember { mutableIntStateOf(0) } // 0: Posts, 1: Reels, 2: Saved
    var activeDetailPost by remember { mutableStateOf<SocialPost?>(null) }
    var activeDetailReel by remember { mutableStateOf<SocialReel?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(IvoryBackground)
    ) {
        // INSTAGRAM-STYLE STICKY TAB BAR
        Surface(
            color = CardPureWhite,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround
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
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) SoftGoldCream else Color.Transparent)
                            .clickable { selectedGridTab = tabIdx }
                            .padding(vertical = 8.dp)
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
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (isSelected) RoyalMaroon else TextDarkBrown
                            )
                        }
                    }
                }
            }
        }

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
                                            onClick = { activeDetailPost = post }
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
                                                onClick = { activeDetailReel = reel }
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
                        subtitle = "माता जसमा आरती या समाज की १५-६० सेकंड की गौरव रील अपलोड करें।",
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
                                            onClick = { activeDetailReel = reel }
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
                                            onClick = { activeDetailPost = post }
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
        val post = activeDetailPost!!
        _SinglePostDetailDialog(
            post = post,
            onToggleLike = {
                onTogglePostLike(post.id)
                // Update local dialog reference
                activeDetailPost = post.copy(
                    isLiked = !post.isLiked,
                    likesCount = if (!post.isLiked) post.likesCount + 1 else (post.likesCount - 1).coerceAtLeast(0)
                )
            },
            onAddComment = { commentText ->
                onAddPostComment(post.id, commentText)
            },
            onShare = onSharePost,
            onDismiss = { activeDetailPost = null }
        )
    }

    // FULL REEL PLAYER MODAL DIALOG WHEN A REEL THUMBNAIL IS CLICKED
    if (activeDetailReel != null) {
        val reel = activeDetailReel!!
        _SingleReelDetailDialog(
            reel = reel,
            onToggleLike = {
                onToggleReelLike(reel.id)
                activeDetailReel = reel.copy(
                    isLiked = !reel.isLiked,
                    likesCount = if (!reel.isLiked) reel.likesCount + 1 else (reel.likesCount - 1).coerceAtLeast(0)
                )
            },
            onAddComment = { text ->
                onAddReelComment(reel.id, text)
            },
            onShare = onSharePost,
            onDismiss = { activeDetailReel = null }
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
            val hasRealMedia = post.mediaUrl.startsWith("http://") ||
                post.mediaUrl.startsWith("https://") ||
                post.mediaUrl.startsWith("content://") ||
                post.mediaUrl.startsWith("file://")
            if (hasRealMedia) {
                AsyncImage(
                    model = post.mediaUrl,
                    contentDescription = post.bannerTitleHindi,
                    contentScale = ContentScale.Crop,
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
            val hasRealReelMedia = reel.mediaUrl.startsWith("http://") ||
                reel.mediaUrl.startsWith("https://") ||
                reel.mediaUrl.startsWith("content://") ||
                reel.mediaUrl.startsWith("file://")
            if (hasRealReelMedia) {
                AsyncImage(
                    model = reel.mediaUrl,
                    contentDescription = reel.reelTitleHindi,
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
    onToggleLike: () -> Unit,
    onAddComment: (String) -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    var newCommentText by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CardPureWhite,
            border = BorderStroke(2.dp, HeritageGold),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RoyalMemberAvatar(
                            initials = post.authorName.firstOrNull()?.toString() ?: "ओ",
                            size = 40.dp,
                            avatarStyleId = post.avatarStyleId
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = post.authorName,
                                fontWeight = FontWeight.Bold,
                                color = RoyalMaroon,
                                fontSize = 13.5.sp
                            )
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

                Spacer(modifier = Modifier.height(12.dp))

                // Post Banner / Murti
                Card(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val hasRealPostPhoto = post.mediaUrl.startsWith("http://") ||
                        post.mediaUrl.startsWith("https://") ||
                        post.mediaUrl.startsWith("content://") ||
                        post.mediaUrl.startsWith("file://")
                    if (hasRealPostPhoto) {
                        AsyncImage(
                            model = post.mediaUrl,
                            contentDescription = post.bannerTitleHindi,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        )
                    } else if (post.useMaaJasmaPhoto) {
                        Image(
                            painter = painterResource(id = R.drawable.img_maa_jasma_shrine),
                            contentDescription = post.bannerTitleHindi,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .background(Brush.verticalGradient(listOf(RoyalMaroon, DeepSaffron)))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.WbSunny, contentDescription = null, tint = BrightGold, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = post.bannerTitleHindi,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Title & Caption
                Text(
                    text = post.bannerTitleHindi,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = post.captionHindi,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = TextDarkBrown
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
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = comment.authorName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = RoyalMaroon
                                    )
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

/**
 * Full Reel Player Modal Dialog with Audio Track, Likes & Comments
 */
@Composable
private fun _SingleReelDetailDialog(
    reel: SocialReel,
    onToggleLike: () -> Unit,
    onAddComment: (String) -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    var newCommentText by remember { mutableStateOf("") }
    var showCommentsSection by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.Black,
            border = BorderStroke(2.dp, BrightGold),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(580.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Background Media / Murti / Theme
                val hasRealReelMedia = reel.mediaUrl.startsWith("http://") ||
                    reel.mediaUrl.startsWith("https://") ||
                    reel.mediaUrl.startsWith("content://") ||
                    reel.mediaUrl.startsWith("file://")
                if (hasRealReelMedia) {
                    AsyncImage(
                        model = reel.mediaUrl,
                        contentDescription = reel.reelTitleHindi,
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
                            tint = BrightGold.copy(alpha = 0.5f),
                            modifier = Modifier.size(72.dp)
                        )
                    }
                }

                // Dark Vignette
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.6f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.85f)
                                )
                            )
                        )
                )

                // Top Bar with Close & Live Views
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BrightGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, tint = BrightGold, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(reel.viewsLabel, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                // Right Action Sidebar (Like, Comment, Share)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 120.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    IconButton(
                        onClick = onToggleLike,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = if (reel.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (reel.isLiked) Color.Red else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text("${reel.likesCount}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)

                    IconButton(
                        onClick = { showCommentsSection = !showCommentsSection },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = "Comments",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text("${reel.comments.size}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)

                    IconButton(
                        onClick = onShare,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = BrightGold, modifier = Modifier.size(22.dp))
                    }
                }

                // Bottom Reel Details
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(0.82f)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RoyalMemberAvatar(
                            initials = reel.authorName.firstOrNull()?.toString() ?: "ओ",
                            size = 36.dp,
                            avatarStyleId = reel.avatarStyleId
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = reel.authorName,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = reel.reelTitleHindi,
                        color = BrightGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = reel.captionHindi,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.5.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    // Audio Ticker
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
}
