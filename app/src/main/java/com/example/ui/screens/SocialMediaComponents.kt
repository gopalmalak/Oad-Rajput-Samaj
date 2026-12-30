package com.example.ui.screens

import android.net.Uri
import com.example.ui.components.AppRuntimeConfigManager
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import android.content.Intent
import android.view.WindowManager
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import com.example.model.FlagSecureLiveBridge
import com.example.model.ProPageChatMessage
import com.example.model.ProPageChatThread
import com.example.model.ProPageDmBridgeState
import com.example.model.ProPageDmLiveBridge
import com.example.model.ProPageFriendRequest
import com.example.model.ProPageRequestStatus
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import com.example.ui.components.SafeDrawableImage
import com.example.ui.components.rememberSafeDrawablePainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.model.BrandCollabOffer
import com.example.model.BrandCollabStatus
import com.example.model.CreatorDashboardBridgeState
import com.example.model.CreatorDashboardLiveBridge
import com.example.model.CreatorMetrics
import com.example.model.MonetizationConfig
import com.example.model.MonetizationStatus
import com.example.model.ProfessionalPageHelper
import com.example.model.ProfessionalPageProfile
import com.example.model.OFFICIAL_APP_DISPLAY_NAME
import com.example.model.OFFICIAL_APP_USERNAME
import com.example.model.OfficialAppBridgeState
import com.example.model.OfficialAppHelper
import com.example.model.OfficialAppLiveBridge
import com.example.model.OfficialAppProfileConfig
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Timer
import com.example.model.AreaType
import com.example.model.LgdLocationRegistry
import com.example.model.MemberGender
import com.example.model.PayoutRequest
import com.example.model.PayoutRequestStatus
import com.example.model.ReferralConfig
import com.example.model.ReferralMemberRecord
import com.example.model.ReferralPayoutRequest
import com.example.model.ReferralSettings
import com.example.model.SamajMember
import com.example.model.SocialComment
import com.example.model.SocialPost
import com.example.model.SocialReel
import com.example.model.SocialStory
import androidx.compose.runtime.produceState
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.model.ChatRoom
import com.example.model.ChatRoomType
import com.example.model.UserPresenceLiveBridge
import com.example.model.isUserTrulyOnline
import com.example.model.formatInrAmount
import com.example.model.formatMetricCount
import com.example.model.formatWatchTimeLabel
import com.example.model.formatWatchTimeBreakdownLabel
import com.example.model.formatWholeOrDecimalInr
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.PrivacyGreenTint
import com.example.ui.theme.WarmSandBorder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.ui.components.CommunityGuidelinesAgreementCheckbox
import com.example.ui.components.InAppVideoPlayerBox
import com.example.ui.components.MobileNumberValidator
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
    val bridgeState by CreatorDashboardLiveBridge.state.collectAsState()
    var showQuickCreatorDashboard by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardPureWhite)
    ) {
        if (bridgeState.isActive && bridgeState.identity.canCreateProfessionalPage) {
            val myProPage = bridgeState.identity.myProfessionalPage
            val isProMode = bridgeState.identity.publishAsProfessionalPage && myProPage != null
            Surface(
                color = if (isProMode) Color(0xFF2B0A13) else SoftGoldCream.copy(alpha = 0.65f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (isProMode) BrightGold else HeritageGold.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("home_dual_identity_bar")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isProMode) {
                                "🎭 प्रोफ़ेशनल मोड सक्रिय • ${myProPage!!.displayAtHandle}"
                            } else if (myProPage != null) {
                                "👤 निजी खाता सक्रिय • पेज: ${myProPage.displayAtHandle}"
                            } else {
                                "🎭 गुप्त प्रोफ़ेशनल पेज व क्रिएटर डैशबोर्ड"
                            },
                            color = if (isProMode) BrightGold else RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isProMode) {
                                "असली नाम व नंबर सार्वजनिक फ़ीड से छिपा रहेगा"
                            } else {
                                "असली पहचान छिपाकर @username से पोस्ट/रील बनाएं"
                            },
                            color = if (isProMode) Color.White.copy(alpha = 0.85f) else TextMutedBrown,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    if (myProPage != null) {
                        Switch(
                            checked = isProMode,
                            onCheckedChange = { checked ->
                                CreatorDashboardLiveBridge.onTogglePublishIdentity?.invoke(checked)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = RoyalMaroon,
                                checkedTrackColor = BrightGold,
                                uncheckedThumbColor = RoyalMaroon,
                                uncheckedTrackColor = Color.White
                            ),
                            modifier = Modifier.testTag("home_dual_identity_switch")
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Surface(
                        color = if (isProMode) BrightGold else RoyalMaroon,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                CreatorDashboardLiveBridge.onRefreshCreatorMetrics?.invoke()
                                showQuickCreatorDashboard = true
                            }
                            .testTag("home_open_professional_dashboard_btn")
                    ) {
                        Text(
                            text = if (myProPage != null) "डैशबोर्ड" else "पेज बनाएं",
                            color = if (isProMode) RoyalMaroon else BrightGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
                .testTag("social_stories_row"),
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(stories, key = { _, s -> s.id }) { index, story ->
                val isProStory = ProfessionalPageHelper.isProfessionalIdentityStory(story)
                val proHandle = if (isProStory) {
                    ProfessionalPageHelper.extractProfessionalUsername(story.authorLocation, "", story.proPageHandle)
                } else ""
                val matchedPage = if (proHandle.isNotBlank()) {
                    bridgeState.identity.publicProfessionalPagesByUsername[proHandle]
                } else null
                _StoryAvatarCircleItem(
                    story = story,
                    professionalPage = matchedPage,
                    isProfessionalStory = isProStory,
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

    if (showQuickCreatorDashboard) {
        CreatorDashboardAndMonetizationDialog(
            bridgeState = bridgeState,
            onRefresh = { CreatorDashboardLiveBridge.onRefreshCreatorMetrics?.invoke() },
            onSubmitApplication = { payoutNote ->
                CreatorDashboardLiveBridge.onSubmitMonetizationRequest?.invoke(payoutNote)
            },
            onSubmitPayoutRequest = { upiId, holderName, amountInr ->
                CreatorDashboardLiveBridge.onSubmitPayoutRequest?.invoke(upiId, holderName, amountInr)
            },
            onPostBrandCollabOffer = { businessName, location, title, description, contactPhone, totalBudgetInr ->
                CreatorDashboardLiveBridge.onPostBrandCollabOffer?.invoke(
                    businessName, location, title, description, contactPhone, totalBudgetInr
                )
            },
            onAcceptBrandCollabOffer = { offerId ->
                CreatorDashboardLiveBridge.onAcceptBrandCollabOffer?.invoke(offerId)
            },
            onDismiss = {
                CreatorDashboardLiveBridge.onClearStatusMessages?.invoke()
                CreatorDashboardLiveBridge.onClearProfessionalPageMessages?.invoke()
                showQuickCreatorDashboard = false
            }
        )
    }

    _PublicProfessionalPageModalHost(bridgeState = bridgeState)
    _OfficialAppPublicPageModalHost()
    _ProPageDmModalHost()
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
            val bridgeState by CreatorDashboardLiveBridge.state.collectAsState()
            val isProStory = ProfessionalPageHelper.isProfessionalIdentityStory(story)
            val proHandle = if (isProStory) {
                ProfessionalPageHelper.extractProfessionalUsername(story.authorLocation, "", story.proPageHandle)
            } else ""
            val matchedProPage = if (proHandle.isNotBlank()) {
                bridgeState.identity.publicProfessionalPagesByUsername[proHandle]
            } else null
            val displayAuthorName = if (isProStory) {
                matchedProPage?.pageTitle?.ifBlank { story.authorName } ?: story.authorName
            } else {
                story.authorName
            }
            val effectiveFollowState = if (isProStory && proHandle.isNotBlank()) {
                proHandle in bridgeState.identity.followedProfessionalUsernames
            } else {
                story.authorId in followedAuthorIds
            }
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
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (isProStory) {
                                    Modifier.clickable {
                                        CreatorDashboardLiveBridge.onOpenPublicProfessionalPage?.invoke(
                                            proHandle,
                                            story.authorId,
                                            displayAuthorName
                                        )
                                    }
                                } else Modifier
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoyalMemberAvatar(
                            initials = displayAuthorName.replace("➕", "").trim().firstOrNull()?.toString() ?: "ओ",
                            size = 48.dp,
                            avatarStyleId = story.avatarStyleId,
                            photoUrl = if (isProStory) {
                                matchedProPage?.pageAvatarUrl?.takeIf { it.isNotBlank() }
                                    ?: story.authorAvatarUrl.takeIf { it.isNotBlank() }
                            } else {
                                story.authorAvatarUrl.takeIf { it.isNotBlank() }
                            }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = displayAuthorName,
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (isProStory) {
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Surface(
                                        color = SoftGoldCream,
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(0.8.dp, HeritageGold)
                                    ) {
                                        Text(
                                            text = "पेज",
                                            color = RoyalMaroon,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                } else {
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
                                    if (story.authorId.isNotBlank()) {
                                        val isStoryAuthorOnline = rememberIsUserTrulyOnline(uid = story.authorId)
                                        Spacer(modifier = Modifier.width(5.dp))
                                        UserPresenceDotLabel(
                                            isOnline = isStoryAuthorOnline,
                                            compact = true,
                                            testTag = "story_presence_${story.id}"
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isProStory && proHandle.isNotBlank()) "@$proHandle • ${story.timeAgo}" else story.timeAgo,
                                    color = TextMutedBrown,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (!story.isOwnStory) {
                        DynamicFollowButton(
                            isFollowing = effectiveFollowState,
                            onClick = {
                                if (isProStory && proHandle.isNotBlank()) {
                                    CreatorDashboardLiveBridge.onToggleFollowProfessionalPage?.invoke(
                                        proHandle,
                                        matchedProPage?.ownerUid ?: story.authorId
                                    )
                                } else {
                                    onToggleFollow(story.authorId)
                                }
                            },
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
    professionalPage: ProfessionalPageProfile? = null,
    isProfessionalStory: Boolean = false,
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
    val displayLabel = if (isProfessionalStory) {
        professionalPage?.pageTitle?.ifBlank { story.authorName } ?: story.authorName
    } else {
        story.authorName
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
                    SafeDrawableImage(
                        resId = R.drawable.img_maa_jasma_shrine,
                        fallbackResId = R.drawable.ic_oad_rajput_logo,
                        contentDescription = displayLabel,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                } else {
                    RoyalMemberAvatar(
                        initials = displayLabel.replace("➕", "").trim().firstOrNull()?.toString() ?: "ओ",
                        size = 60.dp,
                        isVerified = false,
                        avatarStyleId = story.avatarStyleId,
                        photoUrl = if (isProfessionalStory) {
                            professionalPage?.pageAvatarUrl?.takeIf { it.isNotBlank() }
                                ?: story.authorAvatarUrl.takeIf { it.isNotBlank() }
                        } else {
                            story.authorAvatarUrl.takeIf { it.isNotBlank() }
                        }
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
            text = displayLabel,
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
    val isWeakOrOfflineNetwork by com.example.SamajApplication.isWeakOrOfflineNetwork.collectAsState()

    var progress by remember(currentIndex) { mutableStateOf(0f) }
    val isCurrentStoryVideo = isVideoMediaUrl(currentStory.mediaUrl, currentStory.mediaType) && isRenderableMediaUrl(currentStory.mediaUrl)
    var userRequestedStoryVideoPlay by remember(currentStory.id, isWeakOrOfflineNetwork) {
        mutableStateOf(!isWeakOrOfflineNetwork)
    }
    var isStoryVideoPlaying by remember(currentStory.id) { mutableStateOf(!isWeakOrOfflineNetwork) }
    var isStoryVideoBuffering by remember(currentStory.id) {
        mutableStateOf(isCurrentStoryVideo && !isWeakOrOfflineNetwork)
    }

    LaunchedEffect(currentStory.id, isCurrentStoryVideo, userRequestedStoryVideoPlay) {
        onStoryViewed(currentStory.id)
        progress = 0f
        val totalTicks = if (isCurrentStoryVideo) 150 else 55
        var tick = 0
        while (tick < totalTicks) {
            delay(100)
            if (!isCurrentStoryVideo || (userRequestedStoryVideoPlay && isStoryVideoPlaying && !isStoryVideoBuffering)) {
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

            if (hasStoryMusic && (!isWeakOrOfflineNetwork || !isStoryVideo || userRequestedStoryVideoPlay)) {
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
                        if (userRequestedStoryVideoPlay) {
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
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clickable(onClickLabel = "स्टोरी वीडियो चलाएं") {
                                        userRequestedStoryVideoPlay = true
                                        isStoryVideoPlaying = true
                                        isStoryVideoBuffering = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                com.example.ui.components.VideoFrameThumbnailImage(
                                    videoUrl = currentStory.mediaUrl,
                                    contentDescription = cleanStoryTitle.ifBlank { "स्टोरी वीडियो थंबनेल" },
                                    contentScale = ContentScale.Fit,
                                    maxSizePx = 540,
                                    showPlayIconOverlay = true,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Surface(
                                    color = Color.Black.copy(alpha = 0.72f),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 128.dp)
                                ) {
                                    Text(
                                        text = "धीमा नेट • वीडियो चलाने के लिए टैप करें",
                                        color = BrightGold,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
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
                    SafeDrawableImage(
                        resId = R.drawable.img_maa_jasma_shrine,
                        fallbackResId = R.drawable.ic_oad_rajput_logo,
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

                val storyBridge by CreatorDashboardLiveBridge.state.collectAsState()
                val isProViewerStory = ProfessionalPageHelper.isProfessionalIdentityStory(currentStory)
                val proViewerHandle = if (isProViewerStory) {
                    ProfessionalPageHelper.extractProfessionalUsername(currentStory.authorLocation, "", currentStory.proPageHandle)
                } else ""
                val matchedViewerProPage = if (proViewerHandle.isNotBlank()) {
                    storyBridge.identity.publicProfessionalPagesByUsername[proViewerHandle]
                } else null
                val viewerDisplayName = when {
                    isProViewerStory -> matchedViewerProPage?.pageTitle?.ifBlank { currentStory.authorName } ?: currentStory.authorName
                    currentStory.isOwnStory -> "आपकी स्टोरी"
                    else -> currentStory.authorName
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (isProViewerStory) {
                                    Modifier.clickable {
                                        onDismiss()
                                        CreatorDashboardLiveBridge.onOpenPublicProfessionalPage?.invoke(
                                            proViewerHandle,
                                            currentStory.authorId,
                                            viewerDisplayName
                                        )
                                    }
                                } else Modifier
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoyalMemberAvatar(
                            initials = viewerDisplayName.replace("➕", "").trim().firstOrNull()?.toString() ?: "ओ",
                            size = 36.dp,
                            avatarStyleId = currentStory.avatarStyleId,
                            photoUrl = if (isProViewerStory) {
                                matchedViewerProPage?.pageAvatarUrl?.takeIf { it.isNotBlank() }
                                    ?: currentStory.authorAvatarUrl.takeIf { it.isNotBlank() }
                            } else {
                                currentStory.authorAvatarUrl.takeIf { it.isNotBlank() }
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = viewerDisplayName,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (!isProViewerStory) {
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
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isProViewerStory && proViewerHandle.isNotBlank()) "@$proViewerHandle • ${currentStory.timeAgo}" else currentStory.timeAgo,
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (!currentStory.isOwnStory) {
                        val isProFollowing = if (isProViewerStory && proViewerHandle.isNotBlank()) {
                            proViewerHandle in storyBridge.identity.followedProfessionalUsernames
                        } else {
                            currentStory.authorId in followedAuthorIds
                        }
                        DynamicFollowButton(
                            isFollowing = isProFollowing,
                            onClick = {
                                if (isProViewerStory && proViewerHandle.isNotBlank()) {
                                    CreatorDashboardLiveBridge.onToggleFollowProfessionalPage?.invoke(
                                        proViewerHandle,
                                        matchedViewerProPage?.ownerUid ?: currentStory.authorId
                                    )
                                } else {
                                    onToggleFollow(currentStory.authorId)
                                }
                            },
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

    val followButtonContent: @Composable () -> Unit = {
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

    if (testTag == "profile_header_follow_button") {
        var showCreatorDashboardDialog by remember { mutableStateOf(false) }
        val bridgeState by CreatorDashboardLiveBridge.state.collectAsState()
        val currentPresenceUid by UserPresenceLiveBridge.currentUserUid.collectAsState()
        val resolvedProfileUid = currentPresenceUid.ifBlank { bridgeState.creatorUid }
        val isCurrentProfileOnline = rememberIsUserTrulyOnline(uid = resolvedProfileUid)

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            if (resolvedProfileUid.isNotBlank()) {
                UserPresenceStatusPill(
                    isOnline = isCurrentProfileOnline,
                    compact = true,
                    testTag = "profile_header_presence_pill"
                )
            }
            followButtonContent()

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        CreatorDashboardLiveBridge.onRefreshCreatorMetrics?.invoke()
                        showCreatorDashboardDialog = true
                    }
                    .testTag("open_creator_dashboard_button"),
                shape = RoundedCornerShape(10.dp),
                color = RoyalMaroon,
                border = BorderStroke(1.dp, HeritageGold)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = "क्रिएटर डैशबोर्ड खोलें",
                        tint = BrightGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "डैशबोर्ड",
                        color = BrightGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (showCreatorDashboardDialog) {
            CreatorDashboardAndMonetizationDialog(
                bridgeState = bridgeState,
                onRefresh = { CreatorDashboardLiveBridge.onRefreshCreatorMetrics?.invoke() },
                onSubmitApplication = { payoutNote ->
                    CreatorDashboardLiveBridge.onSubmitMonetizationRequest?.invoke(payoutNote)
                },
                onSubmitPayoutRequest = { upiId, holderName, amountInr ->
                    CreatorDashboardLiveBridge.onSubmitPayoutRequest?.invoke(upiId, holderName, amountInr)
                },
                onPostBrandCollabOffer = { businessName, location, title, description, contactPhone, totalBudgetInr ->
                    CreatorDashboardLiveBridge.onPostBrandCollabOffer?.invoke(
                        businessName,
                        location,
                        title,
                        description,
                        contactPhone,
                        totalBudgetInr
                    )
                },
                onAcceptBrandCollabOffer = { offerId ->
                    CreatorDashboardLiveBridge.onAcceptBrandCollabOffer?.invoke(offerId)
                },
                onDismiss = {
                    CreatorDashboardLiveBridge.onClearStatusMessages?.invoke()
                    CreatorDashboardLiveBridge.onClearProfessionalPageMessages?.invoke()
                    showCreatorDashboardDialog = false
                }
            )
        }

        _PublicProfessionalPageModalHost(bridgeState = bridgeState)
        _OfficialAppPublicPageModalHost()
        _ProPageDmModalHost()
    } else {
        followButtonContent()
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
    isBlueTickAuthor: Boolean = false,
    onPostViewed: (SocialPost) -> Unit = { viewed ->
        CreatorDashboardLiveBridge.onRecordPostView?.invoke(viewed.id, viewed.authorId)
    }
) {
    var showEditPostDialog by remember { mutableStateOf(false) }
    var showDeletePostConfirmDialog by remember { mutableStateOf(false) }

    val bridgeState by CreatorDashboardLiveBridge.state.collectAsState()
    val officialBridgeState by OfficialAppLiveBridge.state.collectAsState()
    val isOfficialPost = OfficialAppHelper.isOfficialPost(post, officialBridgeState.officialMetaByPostId)

    // Anti-fraud dwell-gated unique view & reach tracking (once per 24h per viewer, excludes self-views & official announcements)
    LaunchedEffect(post.id, post.authorId, isOfficialPost) {
        if (!isOfficialPost && post.id.isNotBlank() && post.authorId.isNotBlank()) {
            delay(MonetizationConfig.MIN_VIEW_DWELL_MILLIS)
            onPostViewed(post)
        }
    }
    val isPinnedOfficial = OfficialAppHelper.isPinnedOfficialPost(post, officialBridgeState.officialMetaByPostId)
    val isProPost = !isOfficialPost && ProfessionalPageHelper.isProfessionalIdentityPost(post)
    val proHandle = if (isProPost) {
        ProfessionalPageHelper.extractProfessionalUsername(post.authorLocation, post.authorDesignation, post.proPageHandle)
    } else ""
    val matchedProPage = if (proHandle.isNotBlank()) {
        bridgeState.identity.publicProfessionalPagesByUsername[proHandle]
    } else null
    // STRICT ANONYMITY: Never show personal authorPhotoUrl, real name, phone, or presence dot on Official or Professional Page posts
    val effectiveHeaderAvatarUrl = when {
        isOfficialPost -> officialBridgeState.profile.logoUrl.takeIf { it.isNotBlank() }
        isProPost -> matchedProPage?.pageAvatarUrl?.takeIf { it.isNotBlank() }
            ?: post.authorAvatarUrl.takeIf { it.isNotBlank() }
        else -> authorPhotoUrl
    }
    val effectiveDisplayName = when {
        isOfficialPost -> "Oad Rajput Samaj App ($OFFICIAL_APP_USERNAME) - Adhikarik Ghoshna"
        isProPost -> matchedProPage?.pageTitle?.ifBlank { post.authorName } ?: post.authorName
        else -> post.authorName.ifBlank { "सदस्य" }
    }
    val effectiveProCategory = if (isProPost) {
        matchedProPage?.pageCategory?.trim()?.takeIf { it.isNotBlank() }
            ?: post.authorLocation.substringAfter("•", "").trim().takeIf { it.isNotBlank() }
            ?: "डिजिटल क्रिएटर"
    } else ""
    val effectivePersonalLocation = if (!isOfficialPost && !isProPost) {
        post.authorLocation
            .replace("से साझा किया गया", "")
            .replace("se sajha kiya gaya", "", ignoreCase = true)
            .trim(' ', '•', ',', '-')
    } else ""
    val effectiveSubline = when {
        isOfficialPost -> listOfNotNull(
            if (isPinnedOfficial) "📌 Pin ki gayi ghoshna" else "Adhikarik Ghoshna",
            post.timeAgo.takeIf { it.isNotBlank() }
        ).joinToString(" • ")
        isProPost -> listOfNotNull(
            if (proHandle.isNotBlank()) "@$proHandle" else null,
            post.timeAgo.takeIf { it.isNotBlank() }
        ).joinToString(" • ")
        else -> listOf(effectivePersonalLocation, post.timeAgo)
            .filter { it.isNotBlank() }
            .joinToString(" • ")
    }
    val effectiveIsFollowing = if (isProPost && proHandle.isNotBlank()) {
        proHandle in bridgeState.identity.followedProfessionalUsernames
    } else {
        isFollowingAuthor
    }

    // Track official announcement views separately so personal admin creator stats remain untouched
    LaunchedEffect(post.id, isOfficialPost) {
        if (isOfficialPost && post.id.isNotBlank()) {
            delay(MonetizationConfig.MIN_VIEW_DWELL_MILLIS)
            OfficialAppLiveBridge.onRecordOfficialView?.invoke("POST", post.id)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardPureWhite)
            .testTag("social_post_card_${post.id}")
    ) {
        // Pinned Official Announcement Top Ribbon
        if (isPinnedOfficial) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE3F2FD))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
                    .testTag("official_pinned_ribbon_${post.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "📌 पिन की गई आधिकारिक घोषणा • $OFFICIAL_APP_USERNAME",
                    color = Color(0xFF0D47A1),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 1. Clean Instagram-Style Author Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        when {
                            isOfficialPost -> Modifier.clickable {
                                OfficialAppLiveBridge.onOpenOfficialPublicPage?.invoke()
                            }
                            isProPost -> Modifier.clickable {
                                CreatorDashboardLiveBridge.onOpenPublicProfessionalPage?.invoke(
                                    proHandle,
                                    post.authorId,
                                    effectiveDisplayName
                                )
                            }
                            else -> Modifier
                        }
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isOfficialPost) {
                    OfficialAppLogoAvatar(
                        logoUrl = effectiveHeaderAvatarUrl,
                        size = 38.dp
                    )
                } else {
                    RoyalMemberAvatar(
                        initials = effectiveDisplayName.firstOrNull()?.toString() ?: "ओ",
                        size = 38.dp,
                        avatarStyleId = post.avatarStyleId,
                        photoUrl = effectiveHeaderAvatarUrl
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = effectiveDisplayName,
                            color = if (isOfficialPost) Color(0xFF0D47A1) else RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (isOfficialPost) 13.sp else 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        when {
                            isOfficialPost -> {
                                MemberVerificationBadge(
                                    isSuperAdmin = false,
                                    hasBlueTick = true,
                                    iconSize = 15.dp,
                                    blueTickTestTag = "official_post_blue_tick_${post.id}"
                                )
                            }
                            isProPost -> {
                                Surface(
                                    color = SoftGoldCream,
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(0.8.dp, HeritageGold),
                                    modifier = Modifier.testTag("pro_post_category_badge_${post.id}")
                                ) {
                                    Text(
                                        text = effectiveProCategory,
                                        color = RoyalMaroon,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            else -> {
                                MemberVerificationBadge(
                                    isSuperAdmin = isSuperAdminAuthor,
                                    hasBlueTick = isBlueTickAuthor,
                                    iconSize = 14.dp,
                                    superAdminTestTag = "post_super_admin_badge_${post.id}",
                                    blueTickTestTag = "post_blue_tick_badge_${post.id}"
                                )
                                if (post.authorId.isNotBlank()) {
                                    val isPostAuthorOnline = rememberIsUserTrulyOnline(uid = post.authorId)
                                    UserPresenceDotLabel(
                                        isOnline = isPostAuthorOnline,
                                        compact = true,
                                        testTag = "post_presence_${post.id}"
                                    )
                                }
                            }
                        }
                    }
                    if (effectiveSubline.isNotBlank()) {
                        Text(
                            text = effectiveSubline,
                            fontSize = 11.sp,
                            color = if (isOfficialPost) Color(0xFF1565C0) else TextMutedBrown,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (isOfficialPost) {
                Surface(
                    onClick = { OfficialAppLiveBridge.onOpenOfficialPublicPage?.invoke() },
                    color = Color(0xFFE3F2FD),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color(0xFF1E88E5)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("official_post_open_page_${post.id}")
                ) {
                    Text(
                        text = "ऑफ़िशियल",
                        color = Color(0xFF0D47A1),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            } else {
                DynamicFollowButton(
                    isFollowing = effectiveIsFollowing,
                    onClick = {
                        if (isProPost && proHandle.isNotBlank()) {
                            CreatorDashboardLiveBridge.onToggleFollowProfessionalPage?.invoke(
                                proHandle,
                                matchedProPage?.ownerUid ?: post.authorId
                            )
                        } else {
                            onToggleFollow()
                        }
                    },
                    compact = true,
                    testTag = "post_follow_btn_${post.id}"
                )
            }

            UgcThreeDotsMenuButton(
                targetContentLabel = "पोस्ट: ${post.bannerTitleHindi}",
                targetUserName = effectiveDisplayName,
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
        // Official, Professional aur Personal sabhi cards se purana "से साझा किया गया" extra text hatayein
        val cleanBannerSubtitle = remember(post.bannerSubtitleHindi, isOfficialPost, isProPost) {
            val raw = com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(post.bannerSubtitleHindi)
            val hasSharedSuffix = raw.contains("से साझा किया गया") || raw.contains("se sajha kiya gaya", ignoreCase = true)
            when {
                (isOfficialPost || isProPost) && hasSharedSuffix -> ""
                hasSharedSuffix -> raw
                    .replace("से साझा किया गया", "")
                    .replace("se sajha kiya gaya", "", ignoreCase = true)
                    .trim(' ', '-', '•', ',', '|')
                else -> raw
            }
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

        val isWeakOrOfflineNetwork by com.example.SamajApplication.isWeakOrOfflineNetwork.collectAsState()

        if (hasRealPostMedia) {
            var postMediaAspectRatio by remember(post.id, effectivePostMediaUrl) { mutableStateOf(1f) }
            var userRequestedPostVideoPlay by remember(post.id, effectivePostMediaUrl, isWeakOrOfflineNetwork) {
                mutableStateOf(!isWeakOrOfflineNetwork)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 520.dp)
                    .aspectRatio(postMediaAspectRatio.coerceIn(0.5625f, 1.91f))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (isPostVideo) {
                    if (userRequestedPostVideoPlay) {
                        androidx.compose.runtime.key(post.id, effectivePostMediaUrl) {
                            InAppVideoPlayerBox(
                                videoUrl = effectivePostMediaUrl,
                                autoPlay = isWeakOrOfflineNetwork,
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
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable(onClickLabel = "वीडियो चलाएं") {
                                    userRequestedPostVideoPlay = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            com.example.ui.components.VideoFrameThumbnailImage(
                                videoUrl = effectivePostMediaUrl,
                                contentDescription = cleanBannerTitle.ifBlank { "वीडियो थंबनेल" },
                                contentScale = ContentScale.Fit,
                                maxSizePx = 480,
                                showPlayIconOverlay = true,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                color = Color.Black.copy(alpha = 0.72f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 12.dp)
                            ) {
                                Text(
                                    text = "धीमा नेट • वीडियो चलाने के लिए टैप करें",
                                    color = BrightGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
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
                SafeDrawableImage(
                    resId = R.drawable.img_maa_jasma_shrine,
                    fallbackResId = R.drawable.ic_oad_rajput_logo,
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
    onBackFromReels: (() -> Unit)? = null,
    onReelViewed: (SocialReel) -> Unit = { viewed ->
        CreatorDashboardLiveBridge.onRecordReelView?.invoke(viewed.id, viewed.authorId)
    },
    onReelWatchSeconds: (SocialReel, Long) -> Unit = { watched, seconds ->
        CreatorDashboardLiveBridge.onRecordReelWatchSeconds?.invoke(watched.id, watched.authorId, seconds)
    },
    onLoadMoreReels: () -> Unit = { com.example.SamajApplication.onLoadMoreReelsHook?.invoke() }
) {
    val isWeakOrOfflineNetwork by com.example.SamajApplication.isWeakOrOfflineNetwork.collectAsState()
    val reelsHostContext = LocalContext.current
    val reelsLifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val sharedPlayerState by com.example.ui.components.SharedReelExoPlayerManager.state.collectAsState()
    var locallyBlockedAuthorIds by remember { mutableStateOf(setOf<String>()) }
    val visibleReels = remember(reels, locallyBlockedAuthorIds) {
        reels.filter { reel ->
            val url = reel.videoUrl.trim()
            reel.authorId !in locallyBlockedAuthorIds &&
                reel.status.equals("ready", ignoreCase = true) &&
                url.startsWith("https://", ignoreCase = true) &&
                url.length > 12 &&
                url.none { it.isWhitespace() }
        }
    }
    DisposableEffect(reelsLifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_PAUSE ||
                event == androidx.lifecycle.Lifecycle.Event.ON_STOP
            ) {
                com.example.ui.components.SharedReelExoPlayerManager.pause()
            }
        }
        runCatching { reelsLifecycleOwner.lifecycle.addObserver(observer) }
        onDispose {
            runCatching { reelsLifecycleOwner.lifecycle.removeObserver(observer) }
            com.example.ui.components.SharedReelExoPlayerManager.release()
        }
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

    LaunchedEffect(pagerState.currentPage, feedItems.size) {
        if (feedItems.isNotEmpty() && pagerState.currentPage >= (feedItems.size - 4).coerceAtLeast(0)) {
            onLoadMoreReels()
        }
    }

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
                        onBackFromReels = onBackFromReels,
                        onReelViewed = { onReelViewed(reel) },
                        onReelWatchSeconds = { secs -> onReelWatchSeconds(reel, secs) },
                        isWeakNetwork = isWeakOrOfflineNetwork,
                        sharedPlayerState = sharedPlayerState
                    )
                }
                is String -> {
                    FullScreenReelNativeAd(modifier = Modifier.fillMaxSize())
                }
            }
        }
        val reelsBridgeState by CreatorDashboardLiveBridge.state.collectAsState()
        _PublicProfessionalPageModalHost(bridgeState = reelsBridgeState)
        _OfficialAppPublicPageModalHost()
        _ProPageDmModalHost()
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
    onBackFromReels: (() -> Unit)? = null,
    onReelViewed: () -> Unit = {},
    onReelWatchSeconds: (Long) -> Unit = {},
    isWeakNetwork: Boolean = false,
    sharedPlayerState: com.example.ui.components.SharedReelPlayerState = com.example.ui.components.SharedReelPlayerState()
) {
    var showEditReelDialog by remember { mutableStateOf(false) }
    var isReelMusicMuted by remember(reel.id) { mutableStateOf(false) }
    var userTappedPlayOnWeakNet by remember(reel.id, isActivePage, isWeakNetwork) {
        mutableStateOf(!isWeakNetwork)
    }
    var isReelVideoPlaying by remember(reel.id, isActivePage, isWeakNetwork) {
        mutableStateOf(isActivePage && !isWeakNetwork)
    }

    // Anti-fraud dwell-gated unique reel view & reach tracking (once per 24h per viewer, excludes self-views)
    LaunchedEffect(reel.id, reel.authorId, isActivePage) {
        if (isActivePage && reel.id.isNotBlank() && reel.authorId.isNotBlank()) {
            delay(MonetizationConfig.MIN_VIEW_DWELL_MILLIS)
            onReelViewed()
        }
    }

    // Active reel playback par har 5 second mein real watch time report karo
    LaunchedEffect(reel.id, reel.authorId, isActivePage, isReelVideoPlaying) {
        if (isActivePage && isReelVideoPlaying && reel.id.isNotBlank() && reel.authorId.isNotBlank()) {
            val intervalSecs = MonetizationConfig.WATCH_TIME_REPORT_INTERVAL_SECONDS
            while (true) {
                delay(intervalSecs * 1_000L)
                onReelWatchSeconds(intervalSecs)
            }
        }
    }

    val reelContext = LocalContext.current
    var refreshedReelOverride by remember(reel.id) { mutableStateOf<SocialReel?>(null) }
    var isRefreshingMissingUrl by remember(reel.id) { mutableStateOf(false) }
    var attemptedMissingUrlRefresh by remember(reel.id) { mutableStateOf(false) }
    val activeReel = refreshedReelOverride ?: reel
    val effectiveReelMediaUrl = remember(activeReel.id, activeReel.videoUrl, activeReel.mediaUrl) {
        activeReel.videoUrl.ifBlank { activeReel.mediaUrl }.trim()
    }
    val hasRealReelMedia = remember(activeReel.id, effectiveReelMediaUrl) {
        isRenderableMediaUrl(effectiveReelMediaUrl)
    }
    val isReelVideo = remember(activeReel.id, effectiveReelMediaUrl, activeReel.videoUrl, activeReel.mediaType, reelContext) {
        activeReel.mediaType.equals("VIDEO", ignoreCase = true) ||
            activeReel.videoUrl.isNotBlank() ||
            isVideoMediaUrl(effectiveReelMediaUrl, activeReel.mediaType, reelContext)
    }
    val isPlayableVideoUrlValid = remember(effectiveReelMediaUrl, isReelVideo) {
        if (!isReelVideo) hasRealReelMedia
        else com.example.data.ReelUploadQueueManager.isValidPlayableReelUrl(effectiveReelMediaUrl) ||
            effectiveReelMediaUrl.startsWith("content://", ignoreCase = true) ||
            effectiveReelMediaUrl.startsWith("file://", ignoreCase = true)
    }
    val triggerFreshReelFetch: () -> Unit = {
        if (!isRefreshingMissingUrl && activeReel.id.isNotBlank()) {
            isRefreshingMissingUrl = true
            val hook = com.example.SamajApplication.onRefreshReelDocHook
            if (hook != null) {
                hook(activeReel.id) { fresh ->
                    isRefreshingMissingUrl = false
                    if (fresh != null) {
                        refreshedReelOverride = fresh
                    }
                }
            } else {
                isRefreshingMissingUrl = false
            }
        }
    }
    LaunchedEffect(activeReel.id, isActivePage, isReelVideo, isPlayableVideoUrlValid) {
        if (isActivePage && isReelVideo && !isPlayableVideoUrlValid && !activeReel.useMaaJasmaPhoto && !attemptedMissingUrlRefresh) {
            attemptedMissingUrlRefresh = true
            triggerFreshReelFetch()
        }
    }
    val hasReelMusic = remember(activeReel.id, activeReel.audioPreviewUrl) {
        activeReel.audioPreviewUrl.isNotBlank()
    }

    // Stream attached Reel music ONLY while this Reel page is active and user allowed playback on weak network
    if (hasReelMusic && isActivePage && (!isWeakNetwork || userTappedPlayOnWeakNet)) {
        androidx.compose.runtime.key(activeReel.id, activeReel.audioPreviewUrl) {
            com.example.ui.components.BackgroundMusicStreamPlayer(
                audioUrl = activeReel.audioPreviewUrl,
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
                        colors = when (activeReel.visualThemeId % 4) {
                            0 -> listOf(Color(0xFF28060C), DeepMaroon, Color(0xFF471019), Color(0xFF180408))
                            1 -> listOf(Color(0xFF1A0E36), Color(0xFF3A1344), DeepMaroon, Color(0xFF140508))
                            2 -> listOf(Color(0xFF3B1A06), DeepSaffron, DeepMaroon, Color(0xFF180408))
                            else -> listOf(Color(0xFF0E2923), Color(0xFF1E4638), DeepMaroon, Color(0xFF140508))
                        }
                    )
                }
            )
    ) {
        val reelFilter = remember(activeReel.mediaFilterId) {
            com.example.ui.components.MediaVisualFilter.fromId(activeReel.mediaFilterId)
        }
        if (hasRealReelMedia && (!isReelVideo || isPlayableVideoUrlValid)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (isReelVideo) {
                    val isCurrentSharedUrl = sharedPlayerState.activeUrl == effectiveReelMediaUrl
                    val showSharedError = isCurrentSharedUrl && sharedPlayerState.hasError
                    val showSharedBuffering = isCurrentSharedUrl && sharedPlayerState.isBuffering && !sharedPlayerState.hasRenderedFirstFrame && !showSharedError
                    val showThumbBackdrop = !isCurrentSharedUrl || !sharedPlayerState.hasRenderedFirstFrame || showSharedError
                    if (isActivePage && (!isWeakNetwork || userTappedPlayOnWeakNet)) {
                        LaunchedEffect(activeReel.id, effectiveReelMediaUrl, isActivePage, hasReelMusic, isReelMusicMuted) {
                            com.example.ui.components.SharedReelExoPlayerManager.switchToMedia(
                                context = reelContext,
                                httpsUrl = effectiveReelMediaUrl,
                                loop = true,
                                playWhenReady = true,
                                isMuted = hasReelMusic || isReelMusicMuted
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            // लोड होते समय या फेल होने पर थंबनेल दिखाएँ, काली स्क्रीन नहीं
                            if (showThumbBackdrop) {
                                com.example.ui.components.VideoFrameThumbnailImage(
                                    videoUrl = effectiveReelMediaUrl,
                                    thumbnailUrl = activeReel.thumbnailUrl,
                                    contentDescription = activeReel.reelTitleHindi,
                                    contentScale = ContentScale.Fit,
                                    maxSizePx = 720,
                                    showPlayIconOverlay = false,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            if (!showSharedError) {
                                androidx.compose.ui.viewinterop.AndroidView(
                                    factory = { ctx ->
                                        val pv = runCatching {
                                            android.view.LayoutInflater.from(ctx)
                                                .inflate(com.example.R.layout.view_reel_player_texture, null) as androidx.media3.ui.PlayerView
                                        }.getOrElse {
                                            androidx.media3.ui.PlayerView(ctx)
                                        }
                                        pv.apply {
                                            layoutParams = android.view.ViewGroup.LayoutParams(
                                                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                                android.view.ViewGroup.LayoutParams.MATCH_PARENT
                                            )
                                            useController = false
                                            setKeepContentOnPlayerReset(true)
                                            setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                                            setBackgroundColor(android.graphics.Color.TRANSPARENT)
                                            resizeMode = androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT
                                            keepScreenOn = true
                                            com.example.ui.components.SharedReelExoPlayerManager.attachToPlayerView(this, ctx)
                                        }
                                    },
                                    update = { pv ->
                                        pv.keepScreenOn = isActivePage
                                        com.example.ui.components.SharedReelExoPlayerManager.attachToPlayerView(pv, reelContext)
                                    },
                                    onRelease = { pv ->
                                        pv.keepScreenOn = false
                                        com.example.ui.components.SharedReelExoPlayerManager.detachPlayerView(pv)
                                    },
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable(onClickLabel = "चलाएं या रोकें") {
                                            val playingNow = com.example.ui.components.SharedReelExoPlayerManager.togglePlayPause()
                                            isReelVideoPlaying = playingNow
                                        }
                                )
                            }
                            if (showSharedBuffering) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .testTag("reel_loading_spinner")
                                )
                            }
                            if (showSharedError) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0x99140608))
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = sharedPlayerState.errorMessageHindi
                                            ?: "वीडियो लोड नहीं हो सका। कृपया इंटरनेट जाँच कर दोबारा कोशिश करें।",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = {
                                            triggerFreshReelFetch()
                                            com.example.ui.components.SharedReelExoPlayerManager.reloadCurrent(
                                                context = reelContext,
                                                fallbackUrl = effectiveReelMediaUrl,
                                                loop = true,
                                                isMuted = hasReelMusic || isReelMusicMuted
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("reel_error_retry_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "फिर से चलाएं",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "रीलोड करें",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    } else if (isActivePage && isWeakNetwork) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable(onClickLabel = "रील चलाएं") {
                                    userTappedPlayOnWeakNet = true
                                    isReelVideoPlaying = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            com.example.ui.components.VideoFrameThumbnailImage(
                                videoUrl = effectiveReelMediaUrl,
                                thumbnailUrl = activeReel.thumbnailUrl,
                                contentDescription = activeReel.reelTitleHindi,
                                contentScale = ContentScale.Fit,
                                maxSizePx = 480,
                                showPlayIconOverlay = true,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                color = Color.Black.copy(alpha = 0.72f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(top = 104.dp)
                            ) {
                                Text(
                                    text = "धीमा नेट • रील चलाने के लिए टैप करें",
                                    color = BrightGold,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    } else {
                        com.example.ui.components.VideoFrameThumbnailImage(
                            videoUrl = effectiveReelMediaUrl,
                            thumbnailUrl = activeReel.thumbnailUrl,
                            contentDescription = activeReel.reelTitleHindi,
                            contentScale = ContentScale.Fit,
                            maxSizePx = if (isWeakNetwork) 480 else 720,
                            showPlayIconOverlay = true,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    RobustRemoteMediaImage(
                        url = effectiveReelMediaUrl,
                        contentDescription = activeReel.reelTitleHindi,
                        contentScale = ContentScale.Fit,
                        colorFilter = reelFilter.toColorFilter(),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        } else if (isReelVideo && !activeReel.useMaaJasmaPhoto) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xCC140608))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isRefreshingMissingUrl) {
                        CircularProgressIndicator(
                            color = BrightGold,
                            strokeWidth = 2.6.dp,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "वीडियो जानकारी रीफ्रेश हो रही है...",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.5.sp,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Text(
                            text = "वीडियो लोड नहीं हो सका",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (effectiveReelMediaUrl.isBlank()) {
                                "वीडियो लिंक अभी उपलब्ध नहीं है। कृपया दोबारा प्रयास करें।"
                            } else {
                                "वीडियो लिंक अमान्य या अधूरा है। कृपया रीलोड करें।"
                            },
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                attemptedMissingUrlRefresh = true
                                triggerFreshReelFetch()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reel_missing_url_retry_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "रीलोड करें",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "दोबारा लोड करें",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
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
            // BOTTOM-LEFT: Author (strict anonymity for Official App & Professional Page) + Follow + Caption + Audio
            val reelBridgeState by CreatorDashboardLiveBridge.state.collectAsState()
            val reelOfficialBridge by OfficialAppLiveBridge.state.collectAsState()
            val isOfficialReel = OfficialAppHelper.isOfficialReel(reel, reelOfficialBridge.officialMetaByReelId)
            val isPinnedOfficialReel = OfficialAppHelper.isPinnedOfficialReel(reel, reelOfficialBridge.officialMetaByReelId)
            val isProReel = !isOfficialReel && ProfessionalPageHelper.isProfessionalIdentityReel(reel)
            val proReelHandle = if (isProReel) {
                ProfessionalPageHelper.extractProfessionalUsername(reel.authorLocation, "", reel.proPageHandle)
            } else ""
            val matchedReelProPage = if (proReelHandle.isNotBlank()) {
                reelBridgeState.identity.publicProfessionalPagesByUsername[proReelHandle]
            } else null
            val reelDisplayAuthorName = when {
                isOfficialReel -> "Oad Rajput Samaj App ($OFFICIAL_APP_USERNAME) - Adhikarik Ghoshna"
                isProReel -> matchedReelProPage?.pageTitle?.ifBlank { reel.authorName } ?: reel.authorName
                else -> reel.authorName.ifBlank { "सदस्य" }
            }
            val reelProCategory = if (isProReel) {
                matchedReelProPage?.pageCategory?.trim()?.takeIf { it.isNotBlank() }
                    ?: reel.authorLocation.substringAfter("•", "").trim().takeIf { it.isNotBlank() }
                    ?: "डिजिटल क्रिएटर"
            } else ""
            val reelPersonalLocation = if (!isOfficialReel && !isProReel) {
                reel.authorLocation
                    .replace("से साझा किया गया", "")
                    .replace("se sajha kiya gaya", "", ignoreCase = true)
                    .trim(' ', '•', ',', '-')
            } else ""
            val reelIsFollowing = if (isProReel && proReelHandle.isNotBlank()) {
                proReelHandle in reelBridgeState.identity.followedProfessionalUsernames
            } else {
                isFollowing
            }

            LaunchedEffect(reel.id, isActivePage, isOfficialReel) {
                if (isOfficialReel && isActivePage && reel.id.isNotBlank()) {
                    delay(MonetizationConfig.MIN_VIEW_DWELL_MILLIS)
                    OfficialAppLiveBridge.onRecordOfficialView?.invoke("REEL", reel.id)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 14.dp)
            ) {
                if (isPinnedOfficialReel) {
                    Surface(
                        color = Color(0xFF1E88E5).copy(alpha = 0.92f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .testTag("official_reel_pinned_chip_${reel.id}")
                    ) {
                        Text(
                            text = "📌 पिन की गई आधिकारिक रील",
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .then(
                                when {
                                    isOfficialReel -> Modifier.clickable {
                                        OfficialAppLiveBridge.onOpenOfficialPublicPage?.invoke()
                                    }
                                    isProReel -> Modifier.clickable {
                                        CreatorDashboardLiveBridge.onOpenPublicProfessionalPage?.invoke(
                                            proReelHandle,
                                            reel.authorId,
                                            reelDisplayAuthorName
                                        )
                                    }
                                    else -> Modifier
                                }
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isOfficialReel) {
                            OfficialAppLogoAvatar(
                                logoUrl = reelOfficialBridge.profile.logoUrl.takeIf { it.isNotBlank() },
                                size = 38.dp
                            )
                        } else {
                            RoyalMemberAvatar(
                                initials = reelDisplayAuthorName.firstOrNull()?.toString() ?: "ओ",
                                size = 38.dp,
                                avatarStyleId = reel.avatarStyleId,
                                photoUrl = if (isProReel) {
                                    matchedReelProPage?.pageAvatarUrl?.takeIf { it.isNotBlank() }
                                        ?: reel.authorAvatarUrl.takeIf { it.isNotBlank() }
                                } else {
                                    reel.authorAvatarUrl.takeIf { it.isNotBlank() }
                                }
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = reelDisplayAuthorName,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (isOfficialReel) 13.sp else 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                when {
                                    isOfficialReel -> {
                                        MemberVerificationBadge(
                                            isSuperAdmin = false,
                                            hasBlueTick = true,
                                            iconSize = 14.dp,
                                            onDarkBackground = true,
                                            blueTickTestTag = "official_reel_blue_tick_${reel.id}"
                                        )
                                    }
                                    isProReel -> {
                                        Surface(
                                            color = BrightGold.copy(alpha = 0.22f),
                                            shape = RoundedCornerShape(6.dp),
                                            border = BorderStroke(0.8.dp, BrightGold),
                                            modifier = Modifier.testTag("pro_reel_category_badge_${reel.id}")
                                        ) {
                                            Text(
                                                text = reelProCategory,
                                                color = BrightGold,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                            )
                                        }
                                    }
                                    else -> {
                                        MemberVerificationBadge(
                                            isSuperAdmin = isSuperAdminAuthor,
                                            hasBlueTick = isBlueTickAuthor,
                                            iconSize = 13.dp,
                                            onDarkBackground = true,
                                            superAdminTestTag = "reel_super_admin_badge_${reel.id}",
                                            blueTickTestTag = "reel_blue_tick_badge_${reel.id}"
                                        )
                                    }
                                }
                            }
                            when {
                                isOfficialReel -> {
                                    Text(
                                        text = if (isPinnedOfficialReel) "📌 Pin ki gayi Adhikarik Ghoshna" else "Adhikarik Ghoshna",
                                        color = Color(0xFF90CAF9),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                isProReel && proReelHandle.isNotBlank() -> {
                                    Text(
                                        text = "@$proReelHandle",
                                        color = BrightGold,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                !isOfficialReel && !isProReel && reelPersonalLocation.isNotBlank() -> {
                                    Text(
                                        text = reelPersonalLocation,
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (isOfficialReel) {
                        Surface(
                            onClick = { OfficialAppLiveBridge.onOpenOfficialPublicPage?.invoke() },
                            color = Color(0xFF1E88E5).copy(alpha = 0.9f),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("official_reel_open_page_${reel.id}")
                        ) {
                            Text(
                                text = "देखें",
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    } else {
                        DynamicFollowButton(
                            isFollowing = reelIsFollowing,
                            onClick = {
                                if (isProReel && proReelHandle.isNotBlank()) {
                                    CreatorDashboardLiveBridge.onToggleFollowProfessionalPage?.invoke(
                                        proReelHandle,
                                        matchedReelProPage?.ownerUid ?: reel.authorId
                                    )
                                } else {
                                    onToggleFollow()
                                }
                            },
                            compact = true,
                            onDarkBackground = true,
                            testTag = "reel_follow_btn_${reel.id}"
                        )
                    }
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

// ============================================================================
// 6. INSTAGRAM-STYLE CREATOR DASHBOARD & MONETIZATION UNLOCK PROGRESS UI
// ============================================================================

@Composable
fun CreatorDashboardAndMonetizationDialog(
    bridgeState: CreatorDashboardBridgeState,
    onRefresh: () -> Unit,
    onSubmitApplication: (payoutNote: String) -> Unit,
    onSubmitPayoutRequest: (upiId: String, accountHolderName: String, amountInr: Double) -> Unit = { _, _, _ -> },
    onPostBrandCollabOffer: (
        businessName: String,
        location: String,
        title: String,
        description: String,
        contactPhone: String,
        totalBudgetInr: Double
    ) -> Unit = { _, _, _, _, _, _ -> },
    onAcceptBrandCollabOffer: (offerId: String) -> Unit = {},
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            color = IvoryBackground,
            modifier = Modifier
                .fillMaxSize()
                .testTag("creator_dashboard_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                // Top Royal Header Bar
                Surface(
                    color = RoyalMaroon,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("creator_dashboard_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "वापस जाएं",
                                tint = BrightGold
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "क्रिएटर डैशबोर्ड (Creator Dashboard)",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "इनसाइट्स, वॉलेट, ब्रांड कोलैब व UPI निकासी",
                                color = BrightGold.copy(alpha = 0.9f),
                                fontSize = 11.5.sp,
                                maxLines = 1
                            )
                        }
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("creator_dashboard_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "रिफ्रेश करें",
                                tint = BrightGold
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val activeProPage = bridgeState.identity.myProfessionalPage
                    val effectiveDashboardName = if (bridgeState.identity.publishAsProfessionalPage && activeProPage != null) {
                        activeProPage.pageTitle.ifBlank { bridgeState.creatorName.ifBlank { "समाज सदस्य" } }
                    } else {
                        bridgeState.creatorName.ifBlank { "समाज सदस्य" }
                    }
                    val effectiveDashboardSub = if (bridgeState.identity.publishAsProfessionalPage && activeProPage != null) {
                        "${activeProPage.displayAtHandle} • ${activeProPage.pageCategory} (पहचान सुरक्षित)"
                    } else {
                        bridgeState.creatorLocation
                    }
                    _ProfessionalIdentityManagerCard(bridgeState = bridgeState)
                    CreatorDashboardCard(
                        creatorName = effectiveDashboardName,
                        creatorLocation = effectiveDashboardSub,
                        metrics = bridgeState.metrics,
                        isGlobalMonetizationEnabled = bridgeState.isGlobalMonetizationEnabled,
                        payoutRequests = bridgeState.payoutRequests,
                        brandCollabOffers = bridgeState.brandCollabOffers,
                        isSubmittingApplication = bridgeState.isSubmittingApplication,
                        isSubmittingPayout = bridgeState.isSubmittingPayout,
                        isPostingBrandCollab = bridgeState.isPostingBrandCollab,
                        statusMessage = bridgeState.statusMessage,
                        errorMessage = bridgeState.errorMessage,
                        onSubmitApplication = onSubmitApplication,
                        onSubmitPayoutRequest = onSubmitPayoutRequest,
                        onPostBrandCollabOffer = onPostBrandCollabOffer,
                        onAcceptBrandCollabOffer = onAcceptBrandCollabOffer
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun CreatorDashboardCard(
    creatorName: String,
    creatorLocation: String,
    metrics: CreatorMetrics,
    isGlobalMonetizationEnabled: Boolean = true,
    payoutRequests: List<PayoutRequest> = emptyList(),
    brandCollabOffers: List<BrandCollabOffer> = emptyList(),
    isSubmittingApplication: Boolean,
    isSubmittingPayout: Boolean = false,
    isPostingBrandCollab: Boolean = false,
    statusMessage: String?,
    errorMessage: String?,
    onSubmitApplication: (payoutNote: String) -> Unit,
    onSubmitPayoutRequest: (upiId: String, accountHolderName: String, amountInr: Double) -> Unit = { _, _, _ -> },
    onPostBrandCollabOffer: (
        businessName: String,
        location: String,
        title: String,
        description: String,
        contactPhone: String,
        totalBudgetInr: Double
    ) -> Unit = { _, _, _, _, _, _ -> },
    onAcceptBrandCollabOffer: (offerId: String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var payoutNote by remember { mutableStateOf("") }
    val statusBadgeColor = when (metrics.monetizationStatus) {
        MonetizationStatus.APPROVED -> PrivacyGreen
        MonetizationStatus.PENDING -> DeepSaffron
        MonetizationStatus.ELIGIBLE -> EmeraldVerified
        MonetizationStatus.REJECTED -> Color(0xFFC62828)
        MonetizationStatus.LOCKED -> Color(0xFF6D544D)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("creator_dashboard_card"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. LIVE METRICS CARD (Instagram Creator Dashboard Style)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.2.dp, HeritageGold.copy(alpha = 0.7f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Hero Gradient Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BarChart,
                                    contentDescription = null,
                                    tint = BrightGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "क्रिएटर डैशबोर्ड",
                                    color = BrightGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = creatorName,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (creatorLocation.isNotBlank()) {
                                Text(
                                    text = creatorLocation,
                                    color = Color.White.copy(alpha = 0.82f),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = statusBadgeColor,
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = metrics.monetizationStatus.hindiLabel,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // 2x2 Live Metrics Grid
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        _CreatorMetricTile(
                            titleHindi = "अकाउंट रीच",
                            subtitleEnglish = "Account Reach",
                            valueText = formatMetricCount(metrics.totalReach),
                            icon = Icons.Default.Visibility,
                            accentColor = SaffronPrimary,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("creator_metric_reach")
                        )
                        _CreatorMetricTile(
                            titleHindi = "कुल रील व्यूज़",
                            subtitleEnglish = "Total Reel Views",
                            valueText = formatMetricCount(metrics.totalReelViews),
                            icon = Icons.Default.PlayCircleFilled,
                            accentColor = RoyalMaroon,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("creator_metric_reel_views")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        _CreatorMetricTile(
                            titleHindi = "फ़ॉलोअर्स",
                            subtitleEnglish = "Followers",
                            valueText = formatMetricCount(metrics.followersCount.toLong()),
                            icon = Icons.Default.Group,
                            accentColor = PrivacyGreen,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("creator_metric_followers")
                        )
                        val formattedRate = String.format(Locale.US, "%.1f%%", metrics.engagementRatePercent)
                        _CreatorMetricTile(
                            titleHindi = "एंगेजमेंट",
                            subtitleEnglish = "Engagement ($formattedRate)",
                            valueText = formatMetricCount(metrics.engagementCount),
                            icon = Icons.Default.Favorite,
                            accentColor = LikeRedColor,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("creator_metric_engagement")
                        )
                    }

                    // Total Watch Time full-width metric card (reels watch seconds/minutes)
                    _CreatorMetricTile(
                        titleHindi = "Total Watch Time (कुल वॉच टाइम)",
                        subtitleEnglish = "Reels Watch Time • ${formatWatchTimeBreakdownLabel(metrics.totalWatchTimeSeconds)}",
                        valueText = formatWatchTimeLabel(metrics.totalWatchTimeSeconds),
                        icon = Icons.Default.Timer,
                        accentColor = DeepSaffron,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("creator_metric_watch_time")
                    )

                    // Anti-Fraud Tracking Transparency Note
                    Surface(
                        color = SoftGoldCream,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, WarmSandBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = "एंटी-फ्रॉड सुरक्षा",
                                tint = PrivacyGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "एंटी-फ्रॉड ट्रैकिंग: 24 घंटे में प्रति दर्शक केवल 1 यूनिक व्यू व रीच गिनी जाती है। स्वयं के व्यूज़ मोनेटाइज़ेशन में शामिल नहीं होते।",
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                color = TextDarkBrown
                            )
                        }
                    }
                }
            }
        }

        // 2. MONETIZATION ELIGIBILITY & PROGRESS SECTION
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("monetization_eligibility_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(
                width = 1.4.dp,
                color = if (metrics.isMonetizationUnlocked) PrivacyGreen else HeritageGold
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "मोनेटाइज़ेशन पात्रता",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Monetization Eligibility Progress",
                            color = TextMutedBrown,
                            fontSize = 11.sp
                        )
                    }
                    Surface(
                        color = if (metrics.isMonetizationUnlocked) PrivacyGreenTint else SoftGoldCream,
                        shape = RoundedCornerShape(50.dp),
                        border = BorderStroke(
                            1.dp,
                            if (metrics.isMonetizationUnlocked) PrivacyGreen else HeritageGold
                        )
                    ) {
                        Text(
                            text = "${metrics.completedTargetsCount} / 2 लक्ष्य पूर्ण",
                            color = if (metrics.isMonetizationUnlocked) PrivacyGreen else RoyalMaroon,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                HorizontalDivider(color = HeritageGold.copy(alpha = 0.4f))

                // Progress Bar 1: Followers Target (Dynamic from Super Admin settings)
                _MonetizationProgressRow(
                    title = "फ़ॉलोअर्स लक्ष्य (${formatMetricCount(metrics.effectiveFollowersTarget.toLong())})",
                    currentCountLabel = formatMetricCount(metrics.followersCount.toLong()),
                    targetCountLabel = formatMetricCount(metrics.effectiveFollowersTarget.toLong()),
                    progress = metrics.followersProgress,
                    isCompleted = metrics.isFollowersTargetMet,
                    messageHindi = metrics.followersProgressMessageHindi,
                    icon = Icons.Default.Group,
                    gradientColors = if (metrics.isFollowersTargetMet) {
                        listOf(PrivacyGreen, Color(0xFF2E7D32))
                    } else {
                        listOf(SaffronPrimary, HeritageGold)
                    },
                    testTag = "monetization_followers_progress"
                )

                // Progress Bar 2: Valid Reel Views Target (Dynamic from Super Admin settings)
                _MonetizationProgressRow(
                    title = "वैध रील व्यूज़ लक्ष्य (${formatMetricCount(metrics.effectiveViewsTarget)})",
                    currentCountLabel = formatMetricCount(metrics.validMonetizedViews),
                    targetCountLabel = formatMetricCount(metrics.effectiveViewsTarget),
                    progress = metrics.validViewsProgress,
                    isCompleted = metrics.isViewsTargetMet,
                    messageHindi = metrics.validViewsProgressMessageHindi,
                    icon = Icons.Default.PlayCircleFilled,
                    gradientColors = if (metrics.isViewsTargetMet) {
                        listOf(PrivacyGreen, Color(0xFF2E7D32))
                    } else {
                        listOf(RoyalMaroon, DeepSaffron)
                    },
                    testTag = "monetization_views_progress"
                )

                // Progress Bar 3: Total Watch Time Target (Valid Views ya Watch Time mein se koi ek poora ho)
                _MonetizationProgressRow(
                    title = "Total Watch Time लक्ष्य (${formatWatchTimeLabel(metrics.effectiveWatchTimeTargetSeconds)})",
                    currentCountLabel = formatWatchTimeLabel(metrics.totalWatchTimeSeconds),
                    targetCountLabel = formatWatchTimeLabel(metrics.effectiveWatchTimeTargetSeconds),
                    progress = metrics.watchTimeProgress,
                    isCompleted = metrics.isWatchTimeTargetMet,
                    messageHindi = metrics.watchTimeProgressMessageHindi,
                    icon = Icons.Default.Timer,
                    gradientColors = if (metrics.isWatchTimeTargetMet) {
                        listOf(PrivacyGreen, Color(0xFF2E7D32))
                    } else {
                        listOf(DeepSaffron, HeritageGold)
                    },
                    testTag = "monetization_watch_time_progress"
                )

                // Status & Error Banners
                if (!statusMessage.isNullOrBlank()) {
                    Surface(
                        color = PrivacyGreenTint,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PrivacyGreen),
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
                                tint = PrivacyGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = statusMessage,
                                color = PrivacyGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        color = Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFC62828)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage,
                            color = Color(0xFFC62828),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Application Action Section
                when (metrics.monetizationStatus) {
                    MonetizationStatus.APPROVED -> {
                        Surface(
                            color = PrivacyGreenTint,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, PrivacyGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("monetization_approved_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "मोनेटाइज़ेशन सक्रिय",
                                    tint = PrivacyGreen,
                                    modifier = Modifier.size(26.dp)
                                )
                                Column {
                                    Text(
                                        text = "मोनेटाइज़ेशन सक्रिय है!",
                                        color = PrivacyGreen,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "आपका क्रिएटर अकाउंट मोनेटाइज़ेशन के लिए स्वीकृत हो चुका है।",
                                        color = TextDarkBrown,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                    }

                    MonetizationStatus.PENDING -> {
                        Button(
                            onClick = {},
                            enabled = false,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                disabledContainerColor = SoftGoldCream,
                                disabledContentColor = RoyalMaroon
                            ),
                            border = BorderStroke(1.2.dp, HeritageGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("monetization_apply_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = DeepSaffron,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "आवेदन समीक्षाधीन है (Pending Review)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    else -> {
                        val isUnlocked = metrics.isMonetizationUnlocked
                        if (isUnlocked) {
                            // Unlocked status banner + active Turn ON Monetization toggle card
                            Surface(
                                color = PrivacyGreenTint,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.4.dp, PrivacyGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("monetization_unlocked_banner")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "मोनेटाइज़ेशन ऑन करें • अनलॉक ✅",
                                            color = PrivacyGreen,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "फ़ॉलोअर्स और वैध व्यूज़ / वॉच टाइम लक्ष्य पूरा हो गया है। टॉगल ऑन करके आवेदन करें।",
                                            color = TextDarkBrown,
                                            fontSize = 11.sp,
                                            lineHeight = 14.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Switch(
                                        checked = false,
                                        onCheckedChange = { turnOn ->
                                            if (turnOn && !isSubmittingApplication) {
                                                onSubmitApplication(payoutNote)
                                            }
                                        },
                                        enabled = !isSubmittingApplication,
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = PrivacyGreen,
                                            uncheckedThumbColor = Color.White,
                                            uncheckedTrackColor = PrivacyGreen.copy(alpha = 0.55f),
                                            uncheckedBorderColor = PrivacyGreen
                                        ),
                                        modifier = Modifier.testTag("monetization_turn_on_toggle")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = payoutNote,
                                onValueChange = { payoutNote = it.take(300) },
                                label = { Text("UPI / संपर्क नोट (वैकल्पिक)", fontSize = 12.sp) },
                                placeholder = { Text("उदा. आपका UPI ID या मोबाइल नंबर", fontSize = 12.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrivacyGreen,
                                    unfocusedBorderColor = HeritageGold
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("monetization_payout_note_input")
                            )
                        }

                        Button(
                            onClick = { onSubmitApplication(payoutNote) },
                            enabled = isUnlocked && !isSubmittingApplication,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrivacyGreen,
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFFEDE6DA),
                                disabledContentColor = TextMutedBrown
                            ),
                            border = if (isUnlocked) {
                                BorderStroke(1.2.dp, BrightGold)
                            } else {
                                BorderStroke(1.dp, WarmSandBorder)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("monetization_apply_button")
                        ) {
                            if (isSubmittingApplication) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "आवेदन जमा हो रहा है...",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp
                                )
                            } else {
                                Icon(
                                    imageVector = if (isUnlocked) Icons.Default.AutoAwesome else Icons.Default.Lock,
                                    contentDescription = if (isUnlocked) "अनलॉक" else "लॉक",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isUnlocked) {
                                        "मोनेटाइज़ेशन ऑन करें (Turn ON)"
                                    } else {
                                        "मोनेटाइज़ेशन बंद (लक्ष्य पूरा करें)"
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        if (!isUnlocked) {
                            Text(
                                text = "🔒 यह बटन/टॉगल तभी अनलॉक होगा जब ${formatMetricCount(metrics.effectiveFollowersTarget.toLong())} फ़ॉलोअर्स और ${formatMetricCount(metrics.effectiveViewsTarget)} वैध रील व्यूज़ या ${formatWatchTimeLabel(metrics.effectiveWatchTimeTargetSeconds)} वॉच टाइम लक्ष्य पूरा हो जाएगा।",
                                fontSize = 11.sp,
                                color = TextMutedBrown,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // 3. CREATOR WALLET & UPI WITHDRAWAL SECTION
        _CreatorWalletAndWithdrawalSection(
            creatorName = creatorName,
            metrics = metrics,
            isGlobalMonetizationEnabled = isGlobalMonetizationEnabled,
            payoutRequests = payoutRequests,
            isSubmittingPayout = isSubmittingPayout,
            onSubmitPayoutRequest = onSubmitPayoutRequest
        )

        // 4. LOCAL BRAND / SHOP PROMOTION (BRAND COLLAB) SECTION
        _LocalBrandCollabSection(
            defaultLocation = creatorLocation,
            isApprovedCreator = metrics.monetizationStatus == MonetizationStatus.APPROVED,
            offers = brandCollabOffers,
            isPostingOffer = isPostingBrandCollab,
            onPostOffer = onPostBrandCollabOffer,
            onAcceptOffer = onAcceptBrandCollabOffer
        )
    }
}

@Composable
private fun _CreatorMetricTile(
    titleHindi: String,
    subtitleEnglish: String,
    valueText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = IvoryBackground,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = titleHindi,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = titleHindi,
                    color = RoyalMaroon,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = valueText,
                color = TextDarkBrown,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitleEnglish,
                color = TextMutedBrown,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun _MonetizationProgressRow(
    title: String,
    currentCountLabel: String,
    targetCountLabel: String,
    progress: Float,
    isCompleted: Boolean,
    messageHindi: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gradientColors: List<Color>,
    testTag: String
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = testTag
    )
    val percent = (progress.coerceIn(0f, 1f) * 100f).toInt()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        color = if (isCompleted) PrivacyGreenTint.copy(alpha = 0.6f) else SoftGoldCream.copy(alpha = 0.55f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) PrivacyGreen else WarmSandBorder
        )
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
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Default.CheckCircle else icon,
                        contentDescription = title,
                        tint = if (isCompleted) PrivacyGreen else RoyalMaroon,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = title,
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = if (isCompleted) PrivacyGreen else RoyalMaroon,
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = "$percent%",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Styled Gradient Progress Track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFFEDE2CE))
            ) {
                if (animatedProgress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedProgress.coerceAtLeast(0.03f))
                            .clip(RoundedCornerShape(50.dp))
                            .background(Brush.horizontalGradient(colors = gradientColors))
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "वर्तमान: $currentCountLabel",
                    color = TextDarkBrown,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
                Text(
                    text = "लक्ष्य: $targetCountLabel",
                    color = TextMutedBrown,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                )
            }

            Text(
                text = messageHindi,
                color = if (isCompleted) PrivacyGreen else TextDarkBrown,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}

private fun formatShortDateHindi(millis: Long): String {
    if (millis <= 0L) return "अभी"
    return runCatching {
        SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(millis))
    }.getOrDefault("अभी")
}

@Composable
private fun _CreatorWalletAndWithdrawalSection(
    creatorName: String,
    metrics: CreatorMetrics,
    isGlobalMonetizationEnabled: Boolean,
    payoutRequests: List<PayoutRequest>,
    isSubmittingPayout: Boolean,
    onSubmitPayoutRequest: (upiId: String, accountHolderName: String, amountInr: Double) -> Unit
) {
    val isApproved = metrics.monetizationStatus == MonetizationStatus.APPROVED
    var showWithdrawForm by remember { mutableStateOf(false) }
    var upiIdInput by remember { mutableStateOf("") }
    var accountHolderInput by remember(creatorName) { mutableStateOf(creatorName) }
    var amountInput by remember(metrics.walletBalance) {
        mutableStateOf(
            if (metrics.walletBalance >= MonetizationConfig.MIN_WITHDRAWAL_INR) {
                String.format(Locale.US, "%.2f", metrics.walletBalance)
            } else {
                ""
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("creator_wallet_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(
            width = 1.4.dp,
            color = if (isApproved) PrivacyGreen else HeritageGold.copy(alpha = 0.7f)
        ),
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PrivacyGreenTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = "क्रिएटर वॉलेट",
                            tint = PrivacyGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "क्रिएटर वॉलेट व UPI निकासी",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Creator Wallet & Payouts",
                            color = TextMutedBrown,
                            fontSize = 11.sp
                        )
                    }
                }
                Surface(
                    color = if (isGlobalMonetizationEnabled) PrivacyGreenTint else Color(0xFFFFEBEE),
                    shape = RoundedCornerShape(50.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isGlobalMonetizationEnabled) PrivacyGreen else AlertCrimson
                    )
                ) {
                    Text(
                        text = if (isGlobalMonetizationEnabled) "दर: ${formatInrAmount(metrics.payoutPer1000Views)}/1K" else "बंद (OFF)",
                        color = if (isGlobalMonetizationEnabled) PrivacyGreen else AlertCrimson,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            if (!isGlobalMonetizationEnabled) {
                Surface(
                    color = Color(0xFFFFF3E0),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DeepSaffron),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "⚠️ सुपर एडमिन द्वारा ग्लोबल मोनेटाइज़ेशन अभी अस्थायी रूप से बंद (OFF) है। नए व्यूज़ की कमाई रुक गई है।",
                        color = RoyalMaroon,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (!isApproved) {
                Surface(
                    color = SoftGoldCream,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, WarmSandBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "वॉलेट लॉक",
                            tint = RoyalMaroon,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "मोनेटाइज़ेशन स्वीकृत (Approved) होते ही आपका लाइव वॉलेट बैलेंस, वैध व्यूज़ से कमाई और ₹500+ UPI निकासी सक्रिय हो जाएगी। अनुमानित कमाई अभी: ${formatInrAmount(metrics.estimatedEarningsFromValidViews)}",
                            color = TextDarkBrown,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            } else {
                // Live Wallet Hero Balance
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("creator_wallet_balance_box"),
                    shape = RoundedCornerShape(16.dp),
                    color = DeepMaroon
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(DeepMaroon, RoyalMaroon, Color(0xFF1B5E20))
                                )
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = "उपलब्ध वॉलेट बैलेंस (Wallet Balance)",
                                    color = BrightGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = formatInrAmount(metrics.walletBalance),
                                    color = Color.White,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.testTag("creator_wallet_balance_text")
                                )
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = "न्यूनतम ₹500",
                                    color = BrightGold,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = "अनुमानित व्यू कमाई",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 10.sp
                                    )
                                    Text(
                                        text = formatInrAmount(metrics.estimatedEarningsFromValidViews),
                                        color = BrightGold,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.testTag("creator_estimated_earnings_text")
                                    )
                                }
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = "कुल अर्जित",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 10.sp
                                    )
                                    Text(
                                        text = formatInrAmount(metrics.totalEarnedInr),
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = "कुल निकासी",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 10.sp
                                    )
                                    Text(
                                        text = formatInrAmount(metrics.totalWithdrawnInr),
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Minimum Withdrawal Progress Bar
                val withdrawProgress = (metrics.walletBalance / MonetizationConfig.MIN_WITHDRAWAL_INR)
                    .toFloat()
                    .coerceIn(0f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    LinearProgressIndicator(
                        progress = { withdrawProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50.dp)),
                        color = if (metrics.canWithdraw) PrivacyGreen else SaffronPrimary,
                        trackColor = Color(0xFFEDE2CE)
                    )
                    Text(
                        text = if (metrics.canWithdraw) {
                            "✅ निकासी योग्य! अब आप अपना पैसा सीधे UPI से निकाल सकते हैं।"
                        } else {
                            "UPI निकासी अनलॉक करने के लिए ${formatInrAmount(metrics.withdrawalRemainingInr)} और कमाएं (न्यूनतम ₹500.00)"
                        },
                        color = if (metrics.canWithdraw) PrivacyGreen else TextMutedBrown,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Withdraw Trigger Button
                Button(
                    onClick = { showWithdrawForm = !showWithdrawForm },
                    enabled = metrics.canWithdraw && !isSubmittingPayout,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrivacyGreen,
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFFEDE6DA),
                        disabledContentColor = TextMutedBrown
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("creator_withdraw_button")
                ) {
                    Icon(
                        imageVector = if (metrics.canWithdraw) Icons.Default.Payments else Icons.Default.Lock,
                        contentDescription = "UPI से पैसे निकालें",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (showWithdrawForm) "निकासी फॉर्म बंद करें" else "UPI से पैसे निकालें (Withdraw)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                }

                // Expandable UPI Withdrawal Form
                if (showWithdrawForm && metrics.canWithdraw) {
                    Surface(
                        color = IvoryBackground,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, PrivacyGreen.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("creator_withdraw_form")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "UPI भुगतान विवरण दर्ज करें",
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                            OutlinedTextField(
                                value = upiIdInput,
                                onValueChange = { upiIdInput = it.take(120) },
                                label = { Text("UPI ID (उदा. name@okaxis)", fontSize = 12.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("creator_withdraw_upi_input")
                            )
                            OutlinedTextField(
                                value = accountHolderInput,
                                onValueChange = { accountHolderInput = it.take(120) },
                                label = { Text("खाताधारक का पूरा नाम", fontSize = 12.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("creator_withdraw_holder_input")
                            )
                            OutlinedTextField(
                                value = amountInput,
                                onValueChange = { amountInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(12) },
                                label = { Text("निकासी राशि (₹500 - ${formatInrAmount(metrics.walletBalance)})", fontSize = 12.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.CurrencyRupee,
                                        contentDescription = null,
                                        tint = PrivacyGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("creator_withdraw_amount_input")
                            )
                            Button(
                                onClick = {
                                    val parsedAmount = amountInput.toDoubleOrNull() ?: metrics.walletBalance
                                    onSubmitPayoutRequest(upiIdInput, accountHolderInput, parsedAmount)
                                    showWithdrawForm = false
                                    upiIdInput = ""
                                },
                                enabled = !isSubmittingPayout && upiIdInput.contains("@") && accountHolderInput.trim().length >= 2,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("creator_withdraw_submit_button")
                            ) {
                                if (isSubmittingPayout) {
                                    CircularProgressIndicator(
                                        color = BrightGold,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "अनुरोध जमा करें",
                                        tint = BrightGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "UPI निकासी अनुरोध भेजें",
                                        color = BrightGold,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Withdrawal Requests History
            if (payoutRequests.isNotEmpty()) {
                HorizontalDivider(color = HeritageGold.copy(alpha = 0.4f))
                Text(
                    text = "निकासी इतिहास (${payoutRequests.size})",
                    color = RoyalMaroon,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
                payoutRequests.take(5).forEach { req ->
                    val statusColor = when (req.resolvedStatus) {
                        PayoutRequestStatus.PAID -> PrivacyGreen
                        PayoutRequestStatus.REJECTED -> AlertCrimson
                        PayoutRequestStatus.PENDING -> DeepSaffron
                    }
                    Surface(
                        color = IvoryBackground,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("creator_payout_item_${req.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatInrAmount(req.amountInr),
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                                Surface(
                                    color = statusColor.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(50.dp)
                                ) {
                                    Text(
                                        text = req.resolvedStatus.hindiLabel,
                                        color = statusColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = "UPI: ${req.upiId} • ${req.accountHolderName} • ${formatShortDateHindi(req.requestedAtMillis)}",
                                color = TextMutedBrown,
                                fontSize = 11.sp
                            )
                            if (req.utrReferenceId.isNotBlank()) {
                                Text(
                                    text = "UTR / Ref ID: ${req.utrReferenceId}",
                                    color = PrivacyGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (req.adminNote.isNotBlank()) {
                                Text(
                                    text = "नोट: ${req.adminNote}",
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
}

@Composable
private fun _LocalBrandCollabSection(
    defaultLocation: String,
    isApprovedCreator: Boolean,
    offers: List<BrandCollabOffer>,
    isPostingOffer: Boolean,
    onPostOffer: (
        businessName: String,
        location: String,
        title: String,
        description: String,
        contactPhone: String,
        totalBudgetInr: Double
    ) -> Unit,
    onAcceptOffer: (offerId: String) -> Unit
) {
    var showPostForm by remember { mutableStateOf(false) }
    var businessName by remember { mutableStateOf("") }
    var location by remember(defaultLocation) { mutableStateOf(defaultLocation) }
    var offerTitle by remember { mutableStateOf("") }
    var offerDescription by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }
    var budgetText by remember { mutableStateOf("1000") }

    val parsedBudget = budgetText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val previewAdminCommission = parsedBudget * (MonetizationConfig.ADMIN_BRAND_COMMISSION_PERCENT / 100.0)
    val previewCreatorShare = (parsedBudget - previewAdminCommission).coerceAtLeast(0.0)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("brand_collab_section_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.3.dp, SaffronPrimary.copy(alpha = 0.7f)),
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
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(SoftGoldCream),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = "लोकल ब्रांड व दुकान प्रमोशन",
                        tint = DeepSaffron,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "लोकल ब्रांड / दुकान प्रमोशन",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Brand Collab • 70% क्रिएटर / 30% एडमिन शेयर",
                        color = DeepSaffron,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            Surface(
                color = SoftGoldCream,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "समाज के व्यापारी अपनी दुकान या सेवा के लिए पेड रील प्रमोशन ऑफ़र पोस्ट कर सकते हैं। कुल बजट का 70% क्रिएटर को व 30% एडमिन प्लेटफ़ॉर्म कमीशन के रूप में निर्धारित है।",
                    color = TextDarkBrown,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }

            OutlinedButton(
                onClick = { showPostForm = !showPostForm },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.3.dp, SaffronPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("brand_collab_toggle_form_button")
            ) {
                Icon(
                    imageVector = if (showPostForm) Icons.Default.Close else Icons.Default.Add,
                    contentDescription = "प्रमोशन ऑफ़र पोस्ट करें",
                    tint = DeepSaffron,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (showPostForm) "ऑफ़र फॉर्म बंद करें" else "नया दुकान / ब्रांड प्रमोशन ऑफ़र पोस्ट करें",
                    color = RoyalMaroon,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp
                )
            }

            if (showPostForm) {
                Surface(
                    color = IvoryBackground,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("brand_collab_post_form")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        OutlinedTextField(
                            value = businessName,
                            onValueChange = { businessName = it.take(120) },
                            label = { Text("दुकान / ब्रांड का नाम *", fontSize = 12.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("brand_collab_business_name_input")
                        )
                        OutlinedTextField(
                            value = location,
                            onValueChange = { location = it.take(120) },
                            label = { Text("शहर / जिला / गाँव", fontSize = 12.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("brand_collab_location_input")
                        )
                        OutlinedTextField(
                            value = offerTitle,
                            onValueChange = { offerTitle = it.take(140) },
                            label = { Text("ऑफ़र शीर्षक (उदा. दीवाली साड़ी प्रमोशन रील) *", fontSize = 12.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("brand_collab_title_input")
                        )
                        OutlinedTextField(
                            value = offerDescription,
                            onValueChange = { offerDescription = it.take(500) },
                            label = { Text("प्रमोशन विवरण", fontSize = 12.sp) },
                            maxLines = 3,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("brand_collab_desc_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = budgetText,
                                onValueChange = { budgetText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(10) },
                                label = { Text("कुल बजट (₹) *", fontSize = 11.5.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("brand_collab_budget_input")
                            )
                            OutlinedTextField(
                                value = contactPhone,
                                onValueChange = { contactPhone = it.filter { ch -> ch.isDigit() || ch == '+' }.take(15) },
                                label = { Text("संपर्क नंबर", fontSize = 11.5.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("brand_collab_phone_input")
                            )
                        }

                        // Live 70 / 30 split preview
                        Surface(
                            color = PrivacyGreenTint,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, PrivacyGreen.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "क्रिएटर (70%): ${formatInrAmount(previewCreatorShare)}",
                                    color = PrivacyGreen,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp
                                )
                                Text(
                                    text = "एडमिन (30%): ${formatInrAmount(previewAdminCommission)}",
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onPostOffer(
                                    businessName,
                                    location,
                                    offerTitle,
                                    offerDescription,
                                    contactPhone,
                                    parsedBudget
                                )
                                showPostForm = false
                                businessName = ""
                                offerTitle = ""
                                offerDescription = ""
                                contactPhone = ""
                                budgetText = "1000"
                            },
                            enabled = !isPostingOffer &&
                                businessName.trim().length >= 2 &&
                                offerTitle.trim().length >= 3 &&
                                parsedBudget >= 100.0,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("brand_collab_submit_button")
                        ) {
                            if (isPostingOffer) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Text(
                                    text = "ऑफ़र प्रकाशित करें (Publish)",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.4f))

            if (offers.isEmpty()) {
                Text(
                    text = "अभी कोई सक्रिय ब्रांड प्रमोशन ऑफ़र उपलब्ध नहीं है। पहला ऑफ़र पोस्ट करने वाले व्यापारी बनें!",
                    color = TextMutedBrown,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            } else {
                offers.take(10).forEach { offer ->
                    val statusColor = when (offer.resolvedStatus) {
                        BrandCollabStatus.OPEN -> PrivacyGreen
                        BrandCollabStatus.ACCEPTED -> DeepSaffron
                        BrandCollabStatus.COMPLETED -> EmeraldVerified
                        BrandCollabStatus.CLOSED -> TextMutedBrown
                    }
                    Surface(
                        color = IvoryBackground,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("brand_collab_offer_${offer.id}")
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
                                        text = offer.businessName,
                                        color = RoyalMaroon,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (offer.businessLocation.isNotBlank()) {
                                        Text(
                                            text = "📍 ${offer.businessLocation}",
                                            color = TextMutedBrown,
                                            fontSize = 10.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Surface(
                                    color = statusColor.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(50.dp)
                                ) {
                                    Text(
                                        text = offer.resolvedStatus.hindiLabel,
                                        color = statusColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Text(
                                text = offer.offerTitleHindi,
                                color = TextDarkBrown,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            if (offer.offerDescriptionHindi.isNotBlank()) {
                                Text(
                                    text = offer.offerDescriptionHindi,
                                    color = TextMutedBrown,
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = SoftGoldCream,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                                        Text("कुल बजट", fontSize = 9.5.sp, color = TextMutedBrown)
                                        Text(
                                            formatInrAmount(offer.totalBudgetInr),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = RoyalMaroon
                                        )
                                    }
                                }
                                Surface(
                                    color = PrivacyGreenTint,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                                        Text("क्रिएटर (70%)", fontSize = 9.5.sp, color = PrivacyGreen)
                                        Text(
                                            formatInrAmount(offer.effectiveCreatorShareInr),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = PrivacyGreen
                                        )
                                    }
                                }
                                Surface(
                                    color = Color(0xFFFFF3E0),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                                        Text("एडमिन (30%)", fontSize = 9.5.sp, color = DeepSaffron)
                                        Text(
                                            formatInrAmount(offer.effectiveAdminCommissionInr),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DeepSaffron
                                        )
                                    }
                                }
                            }

                            if (offer.contactPhone.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Call,
                                        contentDescription = "संपर्क नंबर",
                                        tint = RoyalMaroon,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = offer.contactPhone,
                                        color = RoyalMaroon,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            if (offer.acceptedByCreatorName.isNotBlank()) {
                                Text(
                                    text = "✅ स्वीकारकर्ता क्रिएटर: ${offer.acceptedByCreatorName}",
                                    color = PrivacyGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else if (offer.resolvedStatus == BrandCollabStatus.OPEN) {
                                Button(
                                    onClick = { onAcceptOffer(offer.id) },
                                    enabled = isApprovedCreator,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PrivacyGreen,
                                        disabledContainerColor = Color(0xFFEDE6DA),
                                        disabledContentColor = TextMutedBrown
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("brand_collab_accept_${offer.id}")
                                ) {
                                    Text(
                                        text = if (isApprovedCreator) {
                                            "ऑफ़र स्वीकार करें (${formatInrAmount(offer.effectiveCreatorShareInr)})"
                                        } else {
                                            "स्वीकार करने हेतु मोनेटाइज़ेशन आवश्यक"
                                        },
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

// ============================================================================
// 7. REFER & EARN (DIRECT PLAY STORE INSTALL REFERRER & TWO-STAGE REWARDS)
// ============================================================================

@Composable
fun ReferAndEarnScreenDialog(
    userName: String,
    referralCode: String,
    referredByCode: String,
    referralWalletBalance: Double,
    referralTotalEarnedInr: Double,
    referralTotalWithdrawnInr: Double,
    myActiveDaysCount: Int,
    settings: ReferralSettings,
    referredMembers: List<ReferralMemberRecord>,
    payoutRequests: List<ReferralPayoutRequest>,
    isSubmittingPayout: Boolean,
    isApplyingReferralCode: Boolean,
    statusMessage: String?,
    errorMessage: String?,
    todayActiveSeconds: Long = 0L,
    todayPaidSeconds: Long = 0L,
    myTenDayActiveMinutes: Int = 0,
    myTotalActiveMinutes: Int = 0,
    timeUsageWalletBalance: Double = 0.0,
    timeUsageTotalEarnedInr: Double = 0.0,
    todayTimeEarningEstimateInr: Double = 0.0,
    isForegroundTimerRunning: Boolean = false,
    onShareWhatsAppOrSystem: (playStoreUrl: String, code: String) -> Unit,
    onOpenPlayStore: (code: String) -> Unit,
    onApplyManualReferralCode: (code: String) -> Unit,
    onSubmitReferralPayout: (upiId: String, accountHolderName: String, amountInr: Double) -> Unit,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val cleanCode = referralCode.trim().uppercase(Locale.US).ifBlank { "OAD00001" }
    val playStoreUrl = ReferralConfig.buildPlayStoreReferralUrl(cleanCode)
    val minWithdraw = settings.minWithdrawalAmount.coerceAtLeast(1.0)
    val combinedBalance = (referralWalletBalance + timeUsageWalletBalance).coerceAtLeast(0.0)
    val combinedTotalEarned = (referralTotalEarnedInr + timeUsageTotalEarnedInr).coerceAtLeast(0.0)
    val canWithdraw = combinedBalance >= minWithdraw
    val remainingToWithdraw = (minWithdraw - combinedBalance).coerceAtLeast(0.0)
    val withdrawProgress = (combinedBalance / minWithdraw).toFloat().coerceIn(0f, 1f)

    val todayMinutes = (todayActiveSeconds / 60L).toInt().coerceAtLeast(0)
    val maxPaidMins = settings.maxPaidMinutesPerDay.coerceAtLeast(1)
    val dailyPaidProgress = (maxOf(todayActiveSeconds, todayPaidSeconds).toFloat() / (maxPaidMins * 60f)).coerceIn(0f, 1f)
    val requiredDays = settings.requiredActiveDays.coerceAtLeast(1)
    val requiredRefMins = settings.requiredReferralActiveMinutes.coerceAtLeast(1)

    var showWithdrawForm by remember { mutableStateOf(false) }
    var showTermsExpanded by remember { mutableStateOf(true) }
    var upiIdInput by remember { mutableStateOf("") }
    var holderNameInput by remember(userName) { mutableStateOf(userName) }
    var amountInput by remember(combinedBalance) {
        mutableStateOf(
            if (combinedBalance >= minWithdraw) {
                String.format(Locale.US, "%.2f", combinedBalance)
            } else {
                ""
            }
        )
    }
    var manualCodeInput by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            color = IvoryBackground,
            modifier = Modifier
                .fillMaxSize()
                .testTag("refer_and_earn_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                // Top Royal Header
                Surface(
                    color = RoyalMaroon,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("refer_and_earn_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "वापस जाएं",
                                tint = BrightGold
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "रेफ़र और कमाएँ • एक्टिव टाइम कमाई",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "प्रति सदस्य ${formatWholeOrDecimalInr(settings.stage1ProfileReward)} + ${formatWholeOrDecimalInr(settings.stage2BonusReward)} • ${formatWholeOrDecimalInr(settings.timeEarningRatePerHour)}/घंटा",
                                color = BrightGold.copy(alpha = 0.92f),
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("refer_and_earn_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "रिफ्रेश करें",
                                tint = BrightGold
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Status / Error banners
                    if (!statusMessage.isNullOrBlank()) {
                        Surface(
                            color = PrivacyGreenTint,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, PrivacyGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = statusMessage,
                                color = PrivacyGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    if (!errorMessage.isNullOrBlank()) {
                        Surface(
                            color = Color(0xFFFFEBEE),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AlertCrimson),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage,
                                color = AlertCrimson,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // 1. LIVE "आज का सक्रिय समय (Today's Active Timer)" WIDGET
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("today_active_timer_card"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                        border = BorderStroke(1.4.dp, if (isForegroundTimerRunning) PrivacyGreen else HeritageGold),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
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
                                        color = if (isForegroundTimerRunning) PrivacyGreenTint else SoftGoldCream,
                                        shape = CircleShape
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Timer,
                                            contentDescription = "आज का सक्रिय समय",
                                            tint = if (isForegroundTimerRunning) PrivacyGreen else DeepSaffron,
                                            modifier = Modifier
                                                .padding(8.dp)
                                                .size(20.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "आज का सक्रिय समय (Today's Active Timer)",
                                            color = RoyalMaroon,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.5.sp
                                        )
                                        Text(
                                            text = ReferralConfig.todayCalendarDateKey(),
                                            color = TextMutedBrown,
                                            fontSize = 10.5.sp
                                        )
                                    }
                                }
                                Surface(
                                    color = if (isForegroundTimerRunning) PrivacyGreenTint else SoftGoldCream,
                                    shape = RoundedCornerShape(50.dp),
                                    border = BorderStroke(1.dp, if (isForegroundTimerRunning) PrivacyGreen else HeritageGold)
                                ) {
                                    Text(
                                        text = if (isForegroundTimerRunning) "● Chal raha hai" else "Ruka hai",
                                        color = if (isForegroundTimerRunning) PrivacyGreen else TextMutedBrown,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // Prominent HH:MM:SS Clock + Today's Live Time Earnings
                            Surface(
                                color = SoftGoldCream,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.8f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = ReferralConfig.formatSecondsAsHhMmSs(todayActiveSeconds),
                                            color = RoyalMaroon,
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.6.sp,
                                            modifier = Modifier.testTag("today_active_timer_clock")
                                        )
                                        Text(
                                            text = "आज: $todayMinutes / $maxPaidMins पेड मिनट",
                                            color = TextMutedBrown,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "आज की समय कमाई",
                                            color = PrivacyGreen,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = formatInrAmount(todayTimeEarningEstimateInr),
                                            color = PrivacyGreen,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.testTag("today_time_earning_text")
                                        )
                                        Text(
                                            text = "${formatWholeOrDecimalInr(settings.timeEarningRatePerHour)}/घंटा",
                                            color = TextMutedBrown,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }

                            LinearProgressIndicator(
                                progress = { dailyPaidProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50.dp)),
                                color = if (dailyPaidProgress >= 1f) PrivacyGreen else DeepSaffron,
                                trackColor = Color(0xFFEDE2CE)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = IvoryBackground,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, WarmSandBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "$requiredDays दिन का कुल समय",
                                            color = TextMutedBrown,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = ReferralConfig.formatMinutesAsHoursMinutesHindi(myTenDayActiveMinutes),
                                            color = RoyalMaroon,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.5.sp
                                        )
                                    }
                                }
                                Surface(
                                    color = IvoryBackground,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, WarmSandBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "कुल सक्रिय समय / दिन",
                                            color = TextMutedBrown,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${ReferralConfig.formatMinutesAsHoursMinutesHindi(myTotalActiveMinutes)} • $myActiveDaysCount दिन",
                                            color = RoyalMaroon,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. COMBINED DUAL-EARNINGS WALLET & WITHDRAWAL PROGRESS CARD
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("referral_wallet_card"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                        border = BorderStroke(1.4.dp, if (canWithdraw) PrivacyGreen else HeritageGold),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                                        )
                                    )
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AccountBalanceWallet,
                                                contentDescription = "कुल वॉलेट बैलेंस",
                                                tint = BrightGold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "कुल कमाई वॉलेट (Combined Wallet)",
                                                color = BrightGold,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                        Text(
                                            text = formatInrAmount(combinedBalance),
                                            color = Color.White,
                                            fontSize = 30.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.testTag("referral_wallet_balance_text")
                                        )
                                    }
                                    Surface(
                                        color = Color.White.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(50.dp),
                                        border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.6f))
                                    ) {
                                        Text(
                                            text = "न्यूनतम ${formatWholeOrDecimalInr(minWithdraw)}",
                                            color = BrightGold,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                // Dual Wallet Breakdown (Referral vs Time-Usage)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        color = Color.White.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Text("रेफ़रल कमाई", color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp)
                                            Text(
                                                text = formatInrAmount(referralWalletBalance),
                                                color = BrightGold,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.5.sp
                                            )
                                        }
                                    }
                                    Surface(
                                        color = Color.White.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Text("ऐप समय कमाई", color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp)
                                            Text(
                                                text = formatInrAmount(timeUsageWalletBalance),
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.5.sp
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        color = Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Text("कुल अर्जित", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
                                            Text(
                                                text = formatInrAmount(combinedTotalEarned),
                                                color = BrightGold,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 12.5.sp
                                            )
                                        }
                                    }
                                    Surface(
                                        color = Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Text("कुल निकासी", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
                                            Text(
                                                text = formatInrAmount(referralTotalWithdrawnInr),
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 12.5.sp
                                            )
                                        }
                                    }
                                    Surface(
                                        color = Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Text("रेफ़र सदस्य", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
                                            Text(
                                                text = "${referredMembers.size}",
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 12.5.sp
                                            )
                                        }
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LinearProgressIndicator(
                                    progress = { withdrawProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(50.dp)),
                                    color = if (canWithdraw) PrivacyGreen else SaffronPrimary,
                                    trackColor = Color(0xFFEDE2CE)
                                )
                                Text(
                                    text = if (canWithdraw) {
                                        "✅ बधाई! न्यूनतम सीमा पूरी हो गई है — अब UPI से पैसे निकालें।"
                                    } else {
                                        "निकासी के लिए ${formatInrAmount(remainingToWithdraw)} और कमाएँ (लक्ष्य: ${formatWholeOrDecimalInr(minWithdraw)})"
                                    },
                                    color = if (canWithdraw) PrivacyGreen else TextDarkBrown,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Button(
                                    onClick = { showWithdrawForm = !showWithdrawForm },
                                    enabled = canWithdraw && !isSubmittingPayout,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PrivacyGreen,
                                        contentColor = Color.White,
                                        disabledContainerColor = Color(0xFFEDE6DA),
                                        disabledContentColor = TextMutedBrown
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .testTag("referral_withdraw_button")
                                ) {
                                    Icon(
                                        imageVector = if (canWithdraw) Icons.Default.Payments else Icons.Default.Lock,
                                        contentDescription = "UPI से पैसे निकालें",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (showWithdrawForm) "फॉर्म बंद करें" else "UPI से पैसे निकालें",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp
                                    )
                                }

                                if (showWithdrawForm && canWithdraw) {
                                    Surface(
                                        color = IvoryBackground,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.2.dp, PrivacyGreen.copy(alpha = 0.65f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("referral_withdraw_form")
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(9.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = upiIdInput,
                                                onValueChange = { upiIdInput = it.take(120) },
                                                label = { Text("UPI ID (उदा. name@okaxis)", fontSize = 12.sp) },
                                                singleLine = true,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("referral_withdraw_upi_input")
                                            )
                                            OutlinedTextField(
                                                value = holderNameInput,
                                                onValueChange = { holderNameInput = it.take(120) },
                                                label = { Text("खाताधारक का पूरा नाम", fontSize = 12.sp) },
                                                singleLine = true,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("referral_withdraw_holder_input")
                                            )
                                            OutlinedTextField(
                                                value = amountInput,
                                                onValueChange = { amountInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(12) },
                                                label = { Text("निकासी राशि (${formatWholeOrDecimalInr(minWithdraw)} - ${formatInrAmount(combinedBalance)})", fontSize = 11.5.sp) },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("referral_withdraw_amount_input")
                                            )
                                            Button(
                                                onClick = {
                                                    val parsed = amountInput.toDoubleOrNull() ?: combinedBalance
                                                    onSubmitReferralPayout(upiIdInput, holderNameInput, parsed)
                                                    showWithdrawForm = false
                                                    upiIdInput = ""
                                                },
                                                enabled = !isSubmittingPayout && upiIdInput.contains("@") && holderNameInput.trim().length >= 2,
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .testTag("referral_withdraw_submit_button")
                                            ) {
                                                if (isSubmittingPayout) {
                                                    CircularProgressIndicator(
                                                        color = BrightGold,
                                                        strokeWidth = 2.dp,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                } else {
                                                    Text(
                                                        text = "अनुरोध जमा करें (Submit)",
                                                        color = BrightGold,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 13.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. LIVE REWARD BANNERS & SHARE DIRECT PLAY STORE LINK CARD
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                        border = BorderStroke(1.3.dp, HeritageGold)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "लाइव ऑफर व डायरेक्ट प्ले स्टोर लिंक शेयर करें",
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.5.sp
                            )

                            // Stage 1 + Stage 2 + Hourly Rate Banners
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = SoftGoldCream,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.7f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("स्टेज 1: प्रोफ़ाइल पूरी", color = RoyalMaroon, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        Text(
                                            text = "${formatWholeOrDecimalInr(settings.stage1ProfileReward)} तुरंत",
                                            color = DeepSaffron,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "नाम, फ़ोन, गाँव/शहर",
                                            color = TextMutedBrown,
                                            fontSize = 9.5.sp
                                        )
                                    }
                                }
                                Surface(
                                    color = PrivacyGreenTint,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, PrivacyGreen.copy(alpha = 0.6f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("स्टेज 2: $requiredDays दिन + $requiredRefMins मि.", color = PrivacyGreen, fontWeight = FontWeight.Bold, fontSize = 10.5.sp)
                                        Text(
                                            text = "${formatWholeOrDecimalInr(settings.stage2BonusReward)} बोनस",
                                            color = PrivacyGreen,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "दोनों शर्तें पूरी होने पर",
                                            color = TextMutedBrown,
                                            fontSize = 9.5.sp
                                        )
                                    }
                                }
                            }

                            Surface(
                                color = IvoryBackground,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, DeepSaffron.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = "समय कमाई दर",
                                        tint = DeepSaffron,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "एक्टिव टाइम कमाई: ${formatWholeOrDecimalInr(settings.timeEarningRatePerHour)}/घंटा • प्रतिदिन अधिकतम $maxPaidMins मिनट (${formatInrAmount(settings.maxDailyTimeEarningInr)}/दिन तक)",
                                        color = TextDarkBrown,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Surface(
                                color = SoftGoldCream,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, HeritageGold),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "आपका यूनिक रेफ़रल कोड",
                                        color = RoyalMaroon,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = cleanCode,
                                            color = DeepSaffron,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.5.sp,
                                            modifier = Modifier.testTag("referral_code_display_text")
                                        )
                                        IconButton(
                                            onClick = {
                                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                cb?.setPrimaryClip(ClipData.newPlainText("Referral Code", cleanCode))
                                                Toast.makeText(context, "रेफ़रल कोड $cleanCode कॉपी हुआ!", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.testTag("referral_code_copy_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = "कोड कॉपी करें",
                                                tint = RoyalMaroon,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = playStoreUrl,
                                        color = TextMutedBrown,
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Button(
                                onClick = { onShareWhatsAppOrSystem(playStoreUrl, cleanCode) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrivacyGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .testTag("share_referral_link_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "व्हाट्सएप पर शेयर करें",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "व्हाट्सएप / शेयर करें (ऑफ़र व नियमों सहित)",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp
                                )
                            }

                            OutlinedButton(
                                onClick = { onOpenPlayStore(cleanCode) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.2.dp, RoyalMaroon),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("open_play_store_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayCircleFilled,
                                    contentDescription = "गूगल प्ले स्टोर पर खोलें",
                                    tint = DeepSaffron,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "गूगल प्ले स्टोर पर खोलें",
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }

                    // 4. AUTOMATIC PLAY INSTALL REFERRER TRACKING STATUS (ZERO MANUAL ENTRY)
                    if (referredByCode.isBlank()) {
                        Surface(
                            color = SoftGoldCream,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, HeritageGold),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "📲 ऑटोमैटिक Play Store रेफ़रल ट्रैकिंग: जब कोई नया सदस्य आपके Play Store लिंक से ऐप इंस्टॉल करता है, तो ref= कोड अपने आप जुड़ जाता है — कोई कोड टाइप या पेस्ट करने की आवश्यकता नहीं है।",
                                color = RoyalMaroon,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        Surface(
                            color = PrivacyGreenTint,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, PrivacyGreen.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "✅ आपका खाता Play Store रेफ़रल कोड $referredByCode से स्वतः जुड़ा है • आपकी प्रगति: $myActiveDaysCount/$requiredDays दिन • $myTotalActiveMinutes/$requiredRefMins मिनट",
                                color = PrivacyGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // 5. LIVE LIST OF REFERRED MEMBERS (DAY + TIME PROGRESS)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("referred_members_list_card"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                        border = BorderStroke(1.2.dp, HeritageGold)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "मेरे रेफ़र से जुड़े सदस्य (${referredMembers.size})",
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )

                            if (referredMembers.isEmpty()) {
                                Text(
                                    text = "अभी तक कोई सदस्य आपके लिंक से नहीं जुड़ा है। ऊपर दिए गए बटन से व्हाट्सएप पर लिंक शेयर करें और प्रति सदस्य ${formatWholeOrDecimalInr(settings.totalPotentialRewardPerReferral)} तक कमाएँ!",
                                    color = TextMutedBrown,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp
                                )
                            } else {
                                referredMembers.forEach { member ->
                                    val streakProgress = member.streakProgressFraction(settings)
                                    val timeProgress = member.timeProgressFraction(settings)
                                    val isFullyDone = member.profileCompletedRewarded && member.activeDaysRewarded
                                    val activeDaysShown = member.distinctActiveDaysCount.coerceAtMost(requiredDays)
                                    val activeMinsShown = member.resolvedActiveMinutes.coerceAtMost(requiredRefMins)
                                    Surface(
                                        color = if (isFullyDone) PrivacyGreenTint.copy(alpha = 0.55f) else IvoryBackground,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isFullyDone) PrivacyGreen else WarmSandBorder
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("referred_member_item_${member.referredUid}")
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
                                                        text = member.referredName.ifBlank { "नया समाज सदस्य" },
                                                        color = RoyalMaroon,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 13.5.sp
                                                    )
                                                    if (member.referredLocation.isNotBlank()) {
                                                        Text(
                                                            text = "📍 ${member.referredLocation}",
                                                            color = TextMutedBrown,
                                                            fontSize = 10.5.sp
                                                        )
                                                    }
                                                }
                                                val totalEarnedFromThis = member.stage1AmountCredited + member.stage2AmountCredited
                                                Surface(
                                                    color = if (totalEarnedFromThis > 0.0) PrivacyGreenTint else SoftGoldCream,
                                                    shape = RoundedCornerShape(50.dp)
                                                ) {
                                                    Text(
                                                        text = "+${formatWholeOrDecimalInr(totalEarnedFromThis)}",
                                                        color = if (totalEarnedFromThis > 0.0) PrivacyGreen else DeepSaffron,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 11.5.sp,
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }

                                            // Day Progress Bar (e.g. 6/10 दिन)
                                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = "सक्रिय दिन प्रगति",
                                                        color = TextMutedBrown,
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                    Text(
                                                        text = "$activeDaysShown/$requiredDays दिन",
                                                        color = if (activeDaysShown >= requiredDays) PrivacyGreen else RoyalMaroon,
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.ExtraBold
                                                    )
                                                }
                                                LinearProgressIndicator(
                                                    progress = { streakProgress },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(50.dp)),
                                                    color = if (activeDaysShown >= requiredDays) PrivacyGreen else SaffronPrimary,
                                                    trackColor = Color(0xFFEDE2CE)
                                                )
                                            }

                                            // Time Progress Bar (e.g. 75/120 मिनट)
                                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = "सक्रिय समय प्रगति (Timer)",
                                                        color = TextMutedBrown,
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                    Text(
                                                        text = "$activeMinsShown/$requiredRefMins मिनट",
                                                        color = if (activeMinsShown >= requiredRefMins) PrivacyGreen else DeepSaffron,
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.ExtraBold
                                                    )
                                                }
                                                LinearProgressIndicator(
                                                    progress = { timeProgress },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(50.dp)),
                                                    color = if (activeMinsShown >= requiredRefMins) PrivacyGreen else RoyalMaroon,
                                                    trackColor = Color(0xFFEDE2CE)
                                                )
                                            }

                                            Text(
                                                text = member.stageProgressHindi(settings),
                                                color = TextDarkBrown,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                lineHeight = 15.5.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 6. DEDICATED "नियम व शर्तें (Terms & Conditions)" CARD
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("referral_terms_card"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                        border = BorderStroke(1.2.dp, RoyalMaroon.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showTermsExpanded = !showTermsExpanded }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Policy,
                                        contentDescription = "नियम व शर्तें",
                                        tint = RoyalMaroon,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "नियम व शर्तें (Terms & Conditions)",
                                        color = RoyalMaroon,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                }
                                Icon(
                                    imageVector = if (showTermsExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = if (showTermsExpanded) "छुपाएँ" else "देखें",
                                    tint = RoyalMaroon
                                )
                            }

                            if (showTermsExpanded) {
                                val liveNumericSummary =
                                    "लाइव नियम: स्टेज-1 ${formatWholeOrDecimalInr(settings.stage1ProfileReward)} • " +
                                        "स्टेज-2 ${formatWholeOrDecimalInr(settings.stage2BonusReward)} ($requiredDays दिन + $requiredRefMins मिनट) • " +
                                        "समय कमाई ${formatWholeOrDecimalInr(settings.timeEarningRatePerHour)}/घंटा (अधिकतम $maxPaidMins मिनट/दिन) • " +
                                        "न्यूनतम निकासी ${formatWholeOrDecimalInr(minWithdraw)}"
                                Surface(
                                    color = SoftGoldCream,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.75f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = liveNumericSummary,
                                        color = RoyalMaroon,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 15.5.sp,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                val customAdminLines = settings.termsAndConditionsText
                                    .lines()
                                    .map { it.trim() }
                                    .filter { it.isNotBlank() }
                                val rulesToShow = if (
                                    customAdminLines.isNotEmpty() &&
                                    settings.termsAndConditionsText.trim() != ReferralConfig.DEFAULT_TERMS_AND_CONDITIONS_TEXT.trim()
                                ) {
                                    customAdminLines
                                } else {
                                    listOf(
                                        "1. डायरेक्ट इंस्टॉल ट्रैकिंग: लिंक से Google Play Store खुलेगा और ref= कोड अपने आप जुड़ जाएगा। प्रति डिवाइस (ANDROID_ID) व मोबाइल नंबर केवल 1 रेफ़रल मान्य होगा।",
                                        "2. स्टेज-1 इनाम (${formatWholeOrDecimalInr(settings.stage1ProfileReward)}): रेफ़र किया गया सदस्य जब अपना पूरा नाम, सही मोबाइल नंबर और गाँव/शहर सेव करेगा, तभी यह राशि वॉलेट में आएगी।",
                                        "3. स्टेज-2 बोनस (${formatWholeOrDecimalInr(settings.stage2BonusReward)}): अतिरिक्त बोनस पाने के लिए दोनों शर्तें अनिवार्य हैं — कम से कम $requiredDays अलग-अलग दिन ऐप खोलना और कुल $requiredRefMins मिनट सक्रिय उपयोग करना।",
                                        "4. फ़ोरग्राउंड स्क्रीन-टाइम नियम: टाइमर (HH:MM:SS) केवल तभी चलता है जब ऐप स्क्रीन पर सक्रिय रूप से खुला हो। समय प्रतिदिन कैलेंडर तारीख (yyyy-MM-dd) के अनुसार रिकॉर्ड होता है और समय कमाई ${formatWholeOrDecimalInr(settings.timeEarningRatePerHour)}/घंटा की दर से अधिकतम $maxPaidMins मिनट/दिन तक सीमित है।",
                                        "5. UPI निकासी नियम: रेफ़रल कमाई + समय कमाई मिलाकर कुल बैलेंस ${formatWholeOrDecimalInr(minWithdraw)} होते ही UPI निकासी अनुरोध भेज सकते हैं। भुगतान एडमिन सत्यापन के बाद किया जाएगा। फर्जी/डुप्लीकेट खातों को ब्लॉक करने का अधिकार सुरक्षित है।"
                                    )
                                }
                                rulesToShow.forEach { rule ->
                                    Surface(
                                        color = IvoryBackground,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(0.8.dp, WarmSandBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = rule,
                                            color = TextDarkBrown,
                                            fontSize = 11.5.sp,
                                            lineHeight = 16.sp,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 7. REFERRAL WITHDRAWAL HISTORY
                    if (payoutRequests.isNotEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                            border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.7f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "निकासी इतिहास (${payoutRequests.size})",
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                                payoutRequests.take(10).forEach { req ->
                                    val statusColor = when (req.resolvedStatus) {
                                        PayoutRequestStatus.PAID -> PrivacyGreen
                                        PayoutRequestStatus.REJECTED -> AlertCrimson
                                        PayoutRequestStatus.PENDING -> DeepSaffron
                                    }
                                    Surface(
                                        color = IvoryBackground,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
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
                                                    text = formatInrAmount(req.amountInr),
                                                    color = RoyalMaroon,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.5.sp
                                                )
                                                Text(
                                                    text = req.resolvedStatus.hindiLabel,
                                                    color = statusColor,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.5.sp
                                                )
                                            }
                                            Text(
                                                text = "UPI: ${req.upiId} • ${formatShortDateHindi(req.requestedAtMillis)}",
                                                color = TextMutedBrown,
                                                fontSize = 11.sp
                                            )
                                            if (req.utrReferenceId.isNotBlank()) {
                                                Text(
                                                    text = "UTR: ${req.utrReferenceId}",
                                                    color = PrivacyGreen,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun OptionalReferralCodePromptDialog(
    isApplying: Boolean,
    errorMessage: String?,
    onApplyCode: (String) -> Unit,
    onSkip: () -> Unit
) {
    var codeInput by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onSkip,
        containerColor = CardPureWhite,
        title = {
            Text(
                text = "रेफ़रल कोड (वैकल्पिक)",
                color = RoyalMaroon,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "यदि आपको किसी समाज बंधु ने आमंत्रित किया है, तो उनका रेफ़रल कोड नीचे दर्ज करें (उदा. OAD8K4M2)।",
                    color = TextDarkBrown,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { codeInput = it.uppercase(Locale.US).take(16) },
                    label = { Text("रेफ़रल कोड (वैकल्पिक)", fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_setup_referral_code_input")
                )
                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        color = AlertCrimson,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onApplyCode(codeInput) },
                enabled = !isApplying && codeInput.trim().length >= 6,
                colors = ButtonDefaults.buttonColors(containerColor = PrivacyGreen),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("profile_setup_apply_referral_button")
            ) {
                Text(if (isApplying) "जांच हो रही है..." else "लागू करें", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onSkip,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("profile_setup_skip_referral_button")
            ) {
                Text("छोड़ें (Skip)", color = TextMutedBrown, fontWeight = FontWeight.Bold)
            }
        }
    )
}

// ============================================================================
// 9. DUAL IDENTITY: PROFESSIONAL PAGE SETUP & ANONYMOUS PUBLIC PAGE MODAL
// ============================================================================

@Composable
private fun _ProfessionalIdentityManagerCard(
    bridgeState: CreatorDashboardBridgeState
) {
    val identity = bridgeState.identity
    val existingPage = identity.myProfessionalPage
    val isProMode = identity.publishAsProfessionalPage && existingPage != null

    var usernameInput by remember(existingPage?.username) {
        mutableStateOf(existingPage?.normalizedHandle.orEmpty())
    }
    var pageTitleInput by remember(existingPage?.pageTitle) {
        mutableStateOf(existingPage?.pageTitle.orEmpty())
    }
    var pageCategoryInput by remember(existingPage?.pageCategory) {
        mutableStateOf(existingPage?.pageCategory?.ifBlank { ProfessionalPageHelper.DEFAULT_CATEGORIES.first() }
            ?: ProfessionalPageHelper.DEFAULT_CATEGORIES.first())
    }
    var pageBioInput by remember(existingPage?.pageBio) {
        mutableStateOf(existingPage?.pageBio.orEmpty())
    }
    var selectedAvatarUri by remember(existingPage?.pageAvatarUrl) {
        mutableStateOf(existingPage?.pageAvatarUrl.orEmpty())
    }
    var showCategoryMenu by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedAvatarUri = uri.toString()
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("professional_identity_manager_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.4.dp, if (isProMode) BrightGold else HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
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
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = "दोहरी पहचान सुरक्षा",
                        tint = if (isProMode) PrivacyGreen else RoyalMaroon,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "दोहरी पहचान (Dual Identity)",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp
                        )
                        Text(
                            text = "निजी खाता बनाम गुप्त प्रोफ़ेशनल पेज",
                            color = TextMutedBrown,
                            fontSize = 11.sp
                        )
                    }
                }
                if (existingPage != null) {
                    OutlinedButton(
                        onClick = {
                            CreatorDashboardLiveBridge.onOpenPublicProfessionalPage?.invoke(
                                existingPage.normalizedHandle,
                                existingPage.ownerUid,
                                existingPage.pageTitle
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, RoyalMaroon),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("preview_my_professional_page_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = "पब्लिक पेज प्रीव्यू",
                            tint = RoyalMaroon,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("पब्लिक पेज", color = RoyalMaroon, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                    }
                }
            }

            // Switcher Row
            Surface(
                color = if (isProMode) Color(0xFF2B0A13) else SoftGoldCream,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (isProMode) BrightGold else WarmSandBorder),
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isProMode) "🎭 सक्रिय: प्रोफ़ेशनल पेज (${existingPage!!.displayAtHandle})" else "👤 सक्रिय: निजी असली खाता",
                                color = if (isProMode) BrightGold else RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = if (isProMode) {
                                    "आपकी नई पोस्ट, रील और स्टोरी पर केवल @username और पेज नाम दिखेगा। असली नाम, फ़ोन व गोत्र पूरी तरह गुप्त रहेगा।"
                                } else {
                                    "स्विच ON करने पर आप अपनी असली पहचान छिपाकर प्रोफ़ेशनल पेज से सामग्री प्रकाशित कर सकते हैं।"
                                },
                                color = if (isProMode) Color.White.copy(alpha = 0.88f) else TextDarkBrown,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = isProMode,
                            enabled = existingPage != null,
                            onCheckedChange = { checked ->
                                CreatorDashboardLiveBridge.onTogglePublishIdentity?.invoke(checked)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = RoyalMaroon,
                                checkedTrackColor = BrightGold
                            ),
                            modifier = Modifier.testTag("dashboard_dual_identity_switch")
                        )
                    }
                }
            }

            // Anonymous Professional Page DM Inbox & Friend Requests Entry Button
            val proDmState by ProPageDmLiveBridge.state.collectAsState()
            val pendingProReqCount = proDmState.incomingPendingRequests.size
            Button(
                onClick = { ProPageDmLiveBridge.onOpenInbox?.invoke() },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalMaroon,
                    contentColor = BrightGold
                ),
                border = BorderStroke(1.2.dp, BrightGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("open_pro_dm_inbox_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Chat,
                    contentDescription = "प्रोफ़ेशनल DM इनबॉक्स",
                    tint = BrightGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (pendingProReqCount > 0) {
                        "प्रोफ़ेशनल DM इनबॉक्स व अनुरोध ($pendingProReqCount नए)"
                    } else {
                        "प्रोफ़ेशनल DM इनबॉक्स व अनुरोध"
                    },
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp
                )
            }

            if (!identity.professionalPageStatusMessage.isNullOrBlank()) {
                Surface(
                    color = PrivacyGreenTint,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PrivacyGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = identity.professionalPageStatusMessage,
                        color = PrivacyGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (!identity.professionalPageErrorMessage.isNullOrBlank()) {
                Surface(
                    color = Color(0xFFFFEBEE),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, AlertCrimson),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = identity.professionalPageErrorMessage,
                        color = AlertCrimson,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Avatar + Profile Form
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RoyalMemberAvatar(
                    initials = pageTitleInput.ifBlank { usernameInput }.firstOrNull()?.uppercaseChar()?.toString() ?: "P",
                    size = 58.dp,
                    photoUrl = selectedAvatarUri.takeIf { it.isNotBlank() }
                )
                OutlinedButton(
                    onClick = {
                        runCatching {
                            avatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SaffronPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("professional_page_avatar_picker_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = "पेज लोगो/फोटो चुनें",
                        tint = DeepSaffron,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (selectedAvatarUri.isBlank()) "पेज लोगो / फोटो चुनें" else "पेज फोटो बदलें",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            OutlinedTextField(
                value = usernameInput,
                onValueChange = { raw ->
                    usernameInput = ProfessionalPageHelper.normalizeUsername(raw)
                },
                label = { Text("यूनिक @username (उदा. suryavansh_studio)", fontSize = 12.sp) },
                prefix = { Text("@", color = RoyalMaroon, fontWeight = FontWeight.ExtraBold) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("professional_page_username_input")
            )

            OutlinedTextField(
                value = pageTitleInput,
                onValueChange = { pageTitleInput = it.take(80) },
                label = { Text("प्रोफ़ेशनल पेज का नाम (Page Title)", fontSize = 12.sp) },
                placeholder = { Text("उदा. राजपूत गौरव स्टूडियो", fontSize = 12.sp) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("professional_page_title_input")
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { showCategoryMenu = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("professional_page_category_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "श्रेणी: $pageCategoryInput",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "श्रेणी चुनें",
                            tint = RoyalMaroon
                        )
                    }
                }
                DropdownMenu(
                    expanded = showCategoryMenu,
                    onDismissRequest = { showCategoryMenu = false }
                ) {
                    ProfessionalPageHelper.DEFAULT_CATEGORIES.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat, fontSize = 13.sp) },
                            onClick = {
                                pageCategoryInput = cat
                                showCategoryMenu = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = pageBioInput,
                onValueChange = { pageBioInput = it.take(240) },
                label = { Text("पेज परिचय / बायो (Page Bio)", fontSize = 12.sp) },
                placeholder = { Text("इस पेज पर आप क्या साझा करेंगे? (निजी जानकारी न लिखें)", fontSize = 12.sp) },
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("professional_page_bio_input")
            )

            Button(
                onClick = {
                    CreatorDashboardLiveBridge.onSaveProfessionalPage?.invoke(
                        usernameInput,
                        pageTitleInput,
                        pageCategoryInput,
                        pageBioInput,
                        selectedAvatarUri.takeIf { it.isNotBlank() }
                    )
                },
                enabled = !identity.isSavingProfessionalPage && identity.canCreateProfessionalPage,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("professional_page_save_button")
            ) {
                if (identity.isSavingProfessionalPage) {
                    CircularProgressIndicator(
                        color = BrightGold,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("प्रोफ़ेशनल पेज सहेजा जा रहा है...", color = Color.White, fontWeight = FontWeight.Bold)
                } else {
                    Text(
                        text = if (existingPage == null) "प्रोफ़ेशनल पेज बनाएं (Create Page)" else "प्रोफ़ेशनल पेज अपडेट करें",
                        color = BrightGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
            }

            if (!identity.canCreateProfessionalPage) {
                Text(
                    text = "⚠️ प्रोफ़ेशनल पेज बनाने के लिए कृपया पहले साइन-इन और बायो-डाटा प्रोफ़ाइल पूरा करें।",
                    color = AlertCrimson,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun _PublicProfessionalPageModalHost(
    bridgeState: CreatorDashboardBridgeState
) {
    val inspectedPage = bridgeState.identity.selectedPublicPageToInspect ?: return
    val dmState by ProPageDmLiveBridge.state.collectAsState()
    val isFollowing = inspectedPage.normalizedHandle in bridgeState.identity.followedProfessionalUsernames
    val isOwnPage = bridgeState.creatorUid.isNotBlank() && inspectedPage.ownerUid == bridgeState.creatorUid
    val pagePosts = remember(bridgeState.identity.allPosts, inspectedPage.normalizedHandle) {
        bridgeState.identity.allPosts.filter { post ->
            ProfessionalPageHelper.matchesPostHandle(post, inspectedPage.normalizedHandle)
        }
    }
    val pageReels = remember(bridgeState.identity.allReels, inspectedPage.normalizedHandle) {
        bridgeState.identity.allReels.filter { reel ->
            ProfessionalPageHelper.matchesReelHandle(reel, inspectedPage.normalizedHandle)
        }
    }

    PublicProfessionalPageModalDialog(
        page = inspectedPage,
        isFollowing = isFollowing,
        isOwnPage = isOwnPage,
        isViewerSuperAdmin = bridgeState.identity.isViewerSuperAdmin,
        pagePosts = pagePosts,
        pageReels = pageReels,
        dmState = dmState,
        onToggleFollow = {
            CreatorDashboardLiveBridge.onToggleFollowProfessionalPage?.invoke(
                inspectedPage.normalizedHandle,
                inspectedPage.ownerUid
            )
        },
        onSendFriendRequest = {
            ProPageDmLiveBridge.onSendFriendRequest?.invoke(inspectedPage)
        },
        onRespondToRequest = { req, status ->
            ProPageDmLiveBridge.onRespondToRequest?.invoke(req, status)
        },
        onOpenChatForPage = {
            ProPageDmLiveBridge.onOpenChatForPage?.invoke(inspectedPage)
        },
        onDismiss = {
            CreatorDashboardLiveBridge.onClosePublicProfessionalPage?.invoke()
        }
    )
}

@Composable
fun PublicProfessionalPageModalDialog(
    page: ProfessionalPageProfile,
    isFollowing: Boolean,
    isOwnPage: Boolean,
    isViewerSuperAdmin: Boolean,
    pagePosts: List<SocialPost>,
    pageReels: List<SocialReel>,
    onToggleFollow: () -> Unit,
    onDismiss: () -> Unit,
    dmState: ProPageDmBridgeState = ProPageDmBridgeState(),
    onSendFriendRequest: () -> Unit = {},
    onRespondToRequest: (ProPageFriendRequest, ProPageRequestStatus) -> Unit = { _, _ -> },
    onOpenChatForPage: () -> Unit = {}
) {
    val resolvedPageGender = dmState.pageGenderByHandle[page.normalizedHandle].orEmpty().trim().uppercase()
    val viewerGender = dmState.viewerGender.trim().uppercase()
    val isFemalePage = resolvedPageGender == "FEMALE"
    val isCrossGenderBlocked = !isOwnPage && !isViewerSuperAdmin &&
        resolvedPageGender.isNotBlank() && viewerGender.isNotBlank() &&
        resolvedPageGender != viewerGender
    val isFemaleVerificationLocked = !isOwnPage && !isViewerSuperAdmin &&
        isFemalePage && !dmState.canAccessFemaleSection
    val existingRequest = remember(dmState.allRequests, dmState.viewerUid, page.ownerUid) {
        dmState.findRequestBetween(page.ownerUid)
    }
    val isAcceptedFriend = existingRequest?.status == ProPageRequestStatus.ACCEPTED
    val isIncomingPending = existingRequest != null &&
        existingRequest.status == ProPageRequestStatus.PENDING &&
        existingRequest.recipientUid == dmState.viewerUid
    val isOutgoingPending = existingRequest != null &&
        existingRequest.status == ProPageRequestStatus.PENDING &&
        existingRequest.senderUid == dmState.viewerUid
    val isBlockedRequest = existingRequest?.status == ProPageRequestStatus.BLOCKED
    val isFemaleContentLocked = !isOwnPage && !isViewerSuperAdmin && isFemalePage && !isAcceptedFriend
    val isPageContentLocked = isCrossGenderBlocked || isFemaleVerificationLocked || isFemaleContentLocked

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        _ApplyDialogFlagSecure(
            key = "female_pro_page_${page.normalizedHandle}",
            enabled = isFemalePage
        )
        Surface(
            color = IvoryBackground,
            modifier = Modifier
                .fillMaxSize()
                .testTag("public_professional_page_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Surface(
                    color = RoyalMaroon,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("public_professional_page_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "वापस जाएं",
                                tint = BrightGold
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = page.pageTitle.ifBlank { page.displayAtHandle },
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = buildString {
                                    append("${page.displayAtHandle} • प्रोफ़ेशनल पेज")
                                    if (isFemalePage) append(" • 🛡️ सुरक्षित महिला पेज")
                                },
                                color = BrightGold,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Status / Error banners from Pro DM bridge
                    if (!dmState.statusMessage.isNullOrBlank()) {
                        item {
                            Surface(
                                color = PrivacyGreenTint,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, PrivacyGreen),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = dmState.statusMessage,
                                    color = PrivacyGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                    if (!dmState.errorMessage.isNullOrBlank()) {
                        item {
                            Surface(
                                color = Color(0xFFFFEBEE),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color(0xFFC62828)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = dmState.errorMessage,
                                    color = Color(0xFFB71C1C),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }

                    // Header Card (STRICTLY NO REAL NAME, PHONE, GOTRA, OR PRIVATE PROFILE LINK)
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                            border = BorderStroke(1.3.dp, if (isFemalePage) Color(0xFFAD1457) else HeritageGold),
                            modifier = Modifier.fillMaxWidth()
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
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    RoyalMemberAvatar(
                                        initials = page.pageTitle.ifBlank { page.normalizedHandle }
                                            .firstOrNull()?.uppercaseChar()?.toString() ?: "P",
                                        size = 70.dp,
                                        photoUrl = page.pageAvatarUrl.takeIf { it.isNotBlank() }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = page.pageTitle.ifBlank { page.displayAtHandle },
                                            color = RoyalMaroon,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp
                                        )
                                        Text(
                                            text = page.displayAtHandle,
                                            color = DeepSaffron,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Surface(
                                                color = SoftGoldCream,
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(0.8.dp, HeritageGold)
                                            ) {
                                                Text(
                                                    text = page.pageCategory,
                                                    color = RoyalMaroon,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                            if (isFemalePage) {
                                                Surface(
                                                    color = Color(0xFFFCE4EC),
                                                    shape = RoundedCornerShape(8.dp),
                                                    border = BorderStroke(0.8.dp, Color(0xFFAD1457))
                                                ) {
                                                    Text(
                                                        text = "🛡️ स्क्रीनशॉट सुरक्षित",
                                                        color = Color(0xFF880E4F),
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (page.pageBio.isNotBlank() && !isCrossGenderBlocked && !isFemaleVerificationLocked) {
                                    Text(
                                        text = page.pageBio,
                                        color = TextDarkBrown,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp
                                    )
                                }

                                // 3 Public Reach & Follower Stats
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    _CreatorMetricTile(
                                        titleHindi = "फ़ॉलोअर्स",
                                        subtitleEnglish = "Followers",
                                        valueText = formatMetricCount(page.followersCount.toLong()),
                                        icon = Icons.Default.Group,
                                        accentColor = PrivacyGreen,
                                        modifier = Modifier.weight(1f)
                                    )
                                    _CreatorMetricTile(
                                        titleHindi = "रीच",
                                        subtitleEnglish = "Reach",
                                        valueText = formatMetricCount(page.totalReach),
                                        icon = Icons.Default.Visibility,
                                        accentColor = SaffronPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    _CreatorMetricTile(
                                        titleHindi = "रील व्यूज़",
                                        subtitleEnglish = "Reel Views",
                                        valueText = formatMetricCount(page.totalReelViews),
                                        icon = Icons.Default.PlayCircleFilled,
                                        accentColor = RoyalMaroon,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                // Real-time Posts & Reels Count Bar (@handle filtered)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        color = SoftGoldCream,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(0.9.dp, HeritageGold),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("public_page_posts_count_tile")
                                    ) {
                                        Text(
                                            text = "📸 पोस्ट्स: ${pagePosts.size}",
                                            color = RoyalMaroon,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
                                        )
                                    }
                                    Surface(
                                        color = SoftGoldCream,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(0.9.dp, HeritageGold),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("public_page_reels_count_tile")
                                    ) {
                                        Text(
                                            text = "🎬 रील्स: ${pageReels.size}",
                                            color = RoyalMaroon,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
                                        )
                                    }
                                }

                                if (!isOwnPage && !isCrossGenderBlocked && !isFemaleVerificationLocked) {
                                    Button(
                                        onClick = onToggleFollow,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isFollowing) SoftGoldCream else RoyalMaroon,
                                            contentColor = if (isFollowing) RoyalMaroon else BrightGold
                                        ),
                                        border = BorderStroke(1.2.dp, HeritageGold),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("public_page_follow_button")
                                    ) {
                                        Text(
                                            text = if (isFollowing) "✓ फॉलो कर रहे हैं (Following)" else "+ इस पेज को फॉलो करें (Follow)",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.5.sp
                                        )
                                    }

                                    // Friend / Chat Request & Anonymous DM Action Controls
                                    if (isFemalePage && !isViewerSuperAdmin) {
                                        when {
                                            isAcceptedFriend -> {
                                                Button(
                                                    onClick = onOpenChatForPage,
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = PrivacyGreen,
                                                        contentColor = Color.White
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .heightIn(min = 48.dp)
                                                        .testTag("public_page_open_dm_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.Chat,
                                                        contentDescription = "मैसेज करें",
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = "मैसेज करें (Anonymous DM)",
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 13.sp
                                                    )
                                                }
                                            }
                                            isIncomingPending -> {
                                                Surface(
                                                    color = SoftGoldCream,
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(1.dp, HeritageGold),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(10.dp),
                                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Text(
                                                            text = "${page.displayAtHandle} ने फ़्रेंड / चैट अनुरोध भेजा है",
                                                            color = RoyalMaroon,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.sp
                                                        )
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Button(
                                                                onClick = { onRespondToRequest(existingRequest, ProPageRequestStatus.ACCEPTED) },
                                                                colors = ButtonDefaults.buttonColors(containerColor = PrivacyGreen),
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .heightIn(min = 48.dp)
                                                                    .testTag("public_page_accept_req_btn")
                                                            ) {
                                                                Text("स्वीकार करें", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                                            }
                                                            OutlinedButton(
                                                                onClick = { onRespondToRequest(existingRequest, ProPageRequestStatus.DECLINED) },
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .heightIn(min = 48.dp)
                                                                    .testTag("public_page_decline_req_btn")
                                                            ) {
                                                                Text("अस्वीकार", fontSize = 11.5.sp, color = RoyalMaroon)
                                                            }
                                                            OutlinedButton(
                                                                onClick = { onRespondToRequest(existingRequest, ProPageRequestStatus.BLOCKED) },
                                                                border = BorderStroke(1.dp, Color(0xFFC62828)),
                                                                modifier = Modifier
                                                                    .heightIn(min = 48.dp)
                                                                    .testTag("public_page_block_req_btn")
                                                            ) {
                                                                Text("ब्लॉक", fontSize = 11.5.sp, color = Color(0xFFC62828))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            isOutgoingPending -> {
                                                Surface(
                                                    color = SoftGoldCream,
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(1.dp, HeritageGold),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = "⏳ अनुरोध भेजा गया (लंबित) — स्वीकृति मिलने पर पोस्ट, रील्स व DM खुलेंगे",
                                                        color = RoyalMaroon,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.padding(12.dp)
                                                    )
                                                }
                                            }
                                            isBlockedRequest -> {
                                                Surface(
                                                    color = Color(0xFFFFEBEE),
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(1.dp, Color(0xFFC62828)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = "⛔ यह फ़्रेंड/चैट अनुरोध ब्लॉक कर दिया गया है।",
                                                        color = Color(0xFFB71C1C),
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.padding(12.dp)
                                                    )
                                                }
                                            }
                                            else -> {
                                                Button(
                                                    onClick = onSendFriendRequest,
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = Color(0xFFAD1457),
                                                        contentColor = Color.White
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .heightIn(min = 48.dp)
                                                        .testTag("public_page_send_friend_request_btn")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Shield,
                                                        contentDescription = "अनुरोध भेजें",
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = "फ़्रेंड / चैट अनुरोध भेजें",
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 13.sp
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        // Verified same-gender Male page (or Super Admin): direct DM allowed
                                        Button(
                                            onClick = onOpenChatForPage,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = PrivacyGreen,
                                                contentColor = Color.White
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("public_page_open_dm_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                                contentDescription = "मैसेज करें",
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "मैसेज करें (Anonymous DM)",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }

                                // Anonymity Guarantee Banner
                                Surface(
                                    color = PrivacyGreenTint,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, PrivacyGreen),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "गोपनीय पहचान",
                                            tint = PrivacyGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "गोपनीय सुरक्षा: इस प्रोफ़ेशनल पेज के स्वामी का निजी नाम, मोबाइल नंबर और गोत्र सार्वजनिक रूप से पूरी तरह गुप्त है।",
                                            color = PrivacyGreen,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            lineHeight = 15.sp
                                        )
                                    }
                                }

                                // Super Admin-only Safety & Moderation Inspection Block
                                if (isViewerSuperAdmin && page.ownerUid.isNotBlank()) {
                                    Surface(
                                        color = Color(0xFFFFF3E0),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, DeepSaffron),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("super_admin_page_owner_audit_box")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Policy,
                                                contentDescription = "सुपर एडमिन सुरक्षा जांच",
                                                tint = DeepSaffron,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "सुपर एडमिन मॉडरेशन (केवल एडमिन को दृश्य): Owner UID = ${page.ownerUid} • Gender = ${resolvedPageGender.ifBlank { "UNKNOWN" }}",
                                                color = RoyalMaroon,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Strict Privacy / Gender / Request Lock States
                    if (isPageContentLocked) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (dmState.isDeviceSpoofFlagged || dmState.isFemalePrivacyBlocked || isCrossGenderBlocked) {
                                        Color(0xFFFFEBEE)
                                    } else {
                                        Color(0xFFFCE4EC)
                                    }
                                ),
                                border = BorderStroke(
                                    1.2.dp,
                                    if (dmState.isDeviceSpoofFlagged || dmState.isFemalePrivacyBlocked || isCrossGenderBlocked) {
                                        Color(0xFFC62828)
                                    } else {
                                        Color(0xFFAD1457)
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("public_page_privacy_lock_card")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (dmState.isDeviceSpoofFlagged || dmState.isFemalePrivacyBlocked) Icons.Default.Block else Icons.Default.Lock,
                                        contentDescription = "गोपनीय सुरक्षा लॉक",
                                        tint = if (dmState.isDeviceSpoofFlagged || dmState.isFemalePrivacyBlocked || isCrossGenderBlocked) {
                                            Color(0xFFC62828)
                                        } else {
                                            Color(0xFF880E4F)
                                        },
                                        modifier = Modifier.size(34.dp)
                                    )
                                    val lockTitle = when {
                                        isFemaleVerificationLocked && (dmState.isDeviceSpoofFlagged || dmState.isFemalePrivacyBlocked) ->
                                            "⛔ महिला सुरक्षा अलर्ट: एक्सेस अवरुद्ध"
                                        isFemaleVerificationLocked ->
                                            "🛡️ सुपर एडमिन सत्यापन आवश्यक"
                                        isCrossGenderBlocked ->
                                            "🔒 केवल समान लिंग (Same-Gender) के लिए"
                                        else ->
                                            "🔐 फ़्रेंड / चैट अनुरोध स्वीकृति आवश्यक"
                                    }
                                    val lockDesc = when {
                                        isFemaleVerificationLocked && (dmState.isDeviceSpoofFlagged || dmState.isFemalePrivacyBlocked) ->
                                            dmState.deviceSpoofReason.ifBlank {
                                                "एंटी-स्पूफिंग सुरक्षा के तहत इस डिवाइस/खाते से महिला प्रोफ़ेशनल सेक्शन प्रतिबंधित है। मैनुअल समीक्षा के लिए सुपर एडमिन से संपर्क करें।"
                                            }
                                        isFemaleVerificationLocked ->
                                            "महिला प्रोफ़ेशनल पेज और अनुरोध देखने के लिए सुपर एडमिन द्वारा आपका समाज एवं महिला सत्यापन (samajVerified + genderVerified) आवश्यक है।"
                                        isCrossGenderBlocked ->
                                            "सामाजिक सुरक्षा नियमों के अनुसार पुरुष केवल सत्यापित पुरुष पेज और महिलाएं केवल सत्यापित महिला पेज ही देख या मैसेज कर सकती हैं।"
                                        else ->
                                            "इस महिला प्रोफ़ेशनल पेज की पोस्ट, रील्स और Photo/Video DM केवल तभी खुलेंगे जब वे आपका फ़्रेंड/चैट अनुरोध स्वीकार करेंगी।"
                                    }
                                    Text(
                                        text = lockTitle,
                                        color = RoyalMaroon,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.5.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = lockDesc,
                                        color = TextDarkBrown,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        // Page Content Summary Header & 3-Column Grid (Reels + Posts)
                        item {
                            Text(
                                text = "${page.displayAtHandle} की पोस्ट व रील्स (${pagePosts.size + pageReels.size})",
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                modifier = Modifier.testTag("public_page_content_count_header")
                            )
                        }

                        if (pagePosts.isEmpty() && pageReels.isEmpty()) {
                            item {
                                Surface(
                                    color = CardPureWhite,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, WarmSandBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "इस प्रोफ़ेशनल पेज पर अभी कोई सार्वजनिक पोस्ट या रील प्रकाशित नहीं हुई है।",
                                        color = TextMutedBrown,
                                        fontSize = 12.5.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(20.dp)
                                    )
                                }
                            }
                        } else {
                            // 3-Column Reels Grid
                            if (pageReels.isNotEmpty()) {
                                val reelRows = pageReels.chunked(3)
                                items(reelRows.size, key = { idx -> "pro_reel_grid_row_$idx" }) { rowIndex ->
                                    val rowItems = reelRows[rowIndex]
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("public_page_reels_grid_row_$rowIndex"),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        rowItems.forEach { reel ->
                                            val thumbUrl = reel.thumbnailUrl.ifBlank {
                                                if (!reel.mediaType.equals("VIDEO", ignoreCase = true)) reel.mediaUrl else ""
                                            }
                                            Surface(
                                                color = RoyalMaroon,
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.7f)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(0.78f)
                                                    .testTag("public_page_reel_grid_item_${reel.id}")
                                            ) {
                                                Box(modifier = Modifier.fillMaxSize()) {
                                                    if (thumbUrl.isNotBlank()) {
                                                        AsyncImage(
                                                            model = thumbUrl,
                                                            contentDescription = reel.reelTitleHindi,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    } else {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .background(
                                                                    Brush.verticalGradient(
                                                                        listOf(RoyalMaroon, DeepMaroon)
                                                                    )
                                                                ),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.PlayCircleFilled,
                                                                contentDescription = reel.reelTitleHindi,
                                                                tint = BrightGold,
                                                                modifier = Modifier.size(30.dp)
                                                            )
                                                        }
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .align(Alignment.BottomCenter)
                                                            .background(Color.Black.copy(alpha = 0.58f))
                                                            .padding(horizontal = 5.dp, vertical = 4.dp)
                                                    ) {
                                                        Column {
                                                            Text(
                                                                text = reel.reelTitleHindi.ifBlank { "रील" },
                                                                color = Color.White,
                                                                fontSize = 9.5.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = "▶ ${reel.viewsCount} • ♥ ${reel.likesCount}",
                                                                color = BrightGold,
                                                                fontSize = 8.5.sp,
                                                                maxLines = 1
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        repeat(3 - rowItems.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            // 3-Column Posts Grid
                            if (pagePosts.isNotEmpty()) {
                                val postRows = pagePosts.chunked(3)
                                items(postRows.size, key = { idx -> "pro_post_grid_row_$idx" }) { rowIndex ->
                                    val rowItems = postRows[rowIndex]
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("public_page_posts_grid_row_$rowIndex"),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        rowItems.forEach { post ->
                                            val previewUrl = post.mediaUrl.takeIf { it.isNotBlank() }
                                            Surface(
                                                color = CardPureWhite,
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, WarmSandBorder),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(0.9f)
                                                    .testTag("public_page_post_grid_item_${post.id}")
                                            ) {
                                                Box(modifier = Modifier.fillMaxSize()) {
                                                    if (previewUrl != null) {
                                                        AsyncImage(
                                                            model = previewUrl,
                                                            contentDescription = post.bannerTitleHindi.ifBlank { post.captionHindi },
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    } else {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .background(SoftGoldCream)
                                                                .padding(6.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = post.bannerTitleHindi.ifBlank { post.captionHindi },
                                                                color = RoyalMaroon,
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                textAlign = TextAlign.Center,
                                                                maxLines = 4,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .align(Alignment.BottomCenter)
                                                            .background(Color.Black.copy(alpha = 0.55f))
                                                            .padding(horizontal = 5.dp, vertical = 3.dp)
                                                    ) {
                                                        Text(
                                                            text = "♥ ${post.likesCount} • ${post.viewsCount}",
                                                            color = Color.White,
                                                            fontSize = 8.5.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        repeat(3 - rowItems.size) {
                                            Spacer(modifier = Modifier.weight(1f))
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
}

// ============================================================================
// REAL-TIME ONLINE / OFFLINE USER PRESENCE COMPONENTS
// (Directory cards, Chat List & Header, Profile Pill — excludes anonymous Pages)
// ============================================================================

private val PresenceOnlineGreen = Color(0xFF2E7D32)
private val PresenceOnlineGreenBright = Color(0xFF4CAF50)
private val PresenceOnlineTint = Color(0xFFE8F5E9)
private val PresenceOfflineGrey = Color(0xFF757575)
private val PresenceOfflineDot = Color(0xFF9E9E9E)
private val PresenceOfflineTint = Color(0xFFF3F3F3)

@Composable
fun rememberPresenceNowMillis(intervalMs: Long = 15_000L): Long {
    val nowState by produceState(initialValue = System.currentTimeMillis(), key1 = intervalMs) {
        while (true) {
            kotlinx.coroutines.delay(intervalMs)
            value = System.currentTimeMillis()
        }
    }
    return nowState
}

@Composable
fun rememberIsUserTrulyOnline(
    uid: String,
    fallbackIsOnline: Boolean = false,
    fallbackLastSeen: Long = 0L
): Boolean {
    val presenceMap by UserPresenceLiveBridge.presenceByUid.collectAsState()
    val nowMillis = rememberPresenceNowMillis(intervalMs = 15_000L)
    return remember(uid, presenceMap, nowMillis, fallbackIsOnline, fallbackLastSeen) {
        val entry = presenceMap[uid]
        val isOnline = entry?.isOnline ?: fallbackIsOnline
        val lastSeen = entry?.lastSeen ?: fallbackLastSeen
        isOnline && lastSeen > 0L && (nowMillis - lastSeen) < 120_000L
    }
}

@Composable
fun UserPresenceDotLabel(
    isOnline: Boolean,
    modifier: Modifier = Modifier,
    onDarkBackground: Boolean = false,
    compact: Boolean = false,
    testTag: String? = null
) {
    val dotColor = when {
        isOnline && onDarkBackground -> PresenceOnlineGreenBright
        isOnline -> PresenceOnlineGreen
        onDarkBackground -> Color(0xFFBDBDBD)
        else -> PresenceOfflineDot
    }
    val textColor = when {
        isOnline && onDarkBackground -> Color(0xFFC8E6C9)
        isOnline -> PresenceOnlineGreen
        onDarkBackground -> Color(0xFFE0E0E0)
        else -> PresenceOfflineGrey
    }
    val statusText = if (isOnline) "Online" else "Offline"

    Row(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .semantics { contentDescription = "Status: $statusText" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 7.dp else 8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = statusText,
            color = textColor,
            fontSize = if (compact) 10.sp else 11.sp,
            fontWeight = if (isOnline) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun UserPresenceStatusPill(
    isOnline: Boolean,
    modifier: Modifier = Modifier,
    onDarkBackground: Boolean = false,
    compact: Boolean = false,
    testTag: String? = null
) {
    val dotColor = when {
        isOnline && onDarkBackground -> PresenceOnlineGreenBright
        isOnline -> PresenceOnlineGreen
        onDarkBackground -> Color(0xFFBDBDBD)
        else -> PresenceOfflineDot
    }
    val bgColor = when {
        isOnline && onDarkBackground -> PresenceOnlineGreenBright.copy(alpha = 0.2f)
        isOnline -> PresenceOnlineTint
        onDarkBackground -> Color.White.copy(alpha = 0.14f)
        else -> PresenceOfflineTint
    }
    val borderColor = when {
        isOnline && onDarkBackground -> PresenceOnlineGreenBright.copy(alpha = 0.8f)
        isOnline -> PresenceOnlineGreen.copy(alpha = 0.45f)
        onDarkBackground -> Color.White.copy(alpha = 0.35f)
        else -> PresenceOfflineDot.copy(alpha = 0.45f)
    }
    val textColor = when {
        isOnline && onDarkBackground -> Color(0xFFE8F5E9)
        isOnline -> PresenceOnlineGreen
        onDarkBackground -> Color(0xFFE0E0E0)
        else -> PresenceOfflineGrey
    }
    val statusText = if (isOnline) "Online" else "Offline"

    Surface(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .semantics { contentDescription = "User status $statusText" },
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(0.9.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 7.dp else 9.dp,
                vertical = if (compact) 2.5.dp else 4.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 7.dp else 8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = statusText,
                color = textColor,
                fontSize = if (compact) 10.sp else 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun DirectoryLivePresenceSection(
    members: List<SamajMember>,
    onMemberClick: (SamajMember) -> Unit,
    modifier: Modifier = Modifier
) {
    if (members.isEmpty()) return
    val presenceMap by UserPresenceLiveBridge.presenceByUid.collectAsState()
    val nowMillis = rememberPresenceNowMillis(intervalMs = 15_000L)
    var expanded by remember { mutableStateOf(true) }

    val membersWithStatus = remember(members, presenceMap, nowMillis) {
        members.map { member ->
            val p = presenceMap[member.uid]
            val onlineFlag = p?.isOnline ?: member.isOnline
            val lastSeenMs = p?.lastSeen ?: member.lastSeen
            val trulyOnline = onlineFlag && lastSeenMs > 0L && (nowMillis - lastSeenMs) < 120_000L
            member to trulyOnline
        }.sortedByDescending { it.second }
    }
    val onlineCount = remember(membersWithStatus) { membersWithStatus.count { it.second } }
    val offlineCount = membersWithStatus.size - onlineCount

    Surface(
        color = CardPureWhite,
        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.55f)),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("directory_live_presence_section")
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { expanded = !expanded }
                    .padding(vertical = 2.dp)
                    .testTag("directory_presence_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "लाइव सदस्य स्थिति",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                    UserPresenceStatusPill(
                        isOnline = true,
                        compact = true,
                        testTag = "directory_online_count_pill"
                    )
                    Text(
                        text = "$onlineCount",
                        color = PresenceOnlineGreen,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp
                    )
                    Text(
                        text = "• Offline $offlineCount",
                        color = PresenceOfflineGrey,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "छुपाएं" else "दिखाएं",
                    tint = RoyalMaroon,
                    modifier = Modifier.size(18.dp)
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 4.dp),
                    modifier = Modifier.testTag("directory_presence_member_cards")
                ) {
                    items(membersWithStatus, key = { (member, _) -> "dir_pres_${member.uid}" }) { (member, isOnline) ->
                        Surface(
                            modifier = Modifier
                                .width(126.dp)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onMemberClick(member) }
                                .testTag("directory_member_presence_card_${member.uid}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isOnline) PresenceOnlineTint.copy(alpha = 0.55f) else SoftGoldCream.copy(alpha = 0.55f),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isOnline) PresenceOnlineGreen.copy(alpha = 0.45f) else WarmSandBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Box {
                                    RoyalMemberAvatar(
                                        initials = member.avatarInitials,
                                        size = 34.dp,
                                        isVerified = member.isVerifiedMember,
                                        avatarStyleId = member.avatarStyleId,
                                        photoUrl = member.photoStatusLabel
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .align(Alignment.BottomEnd)
                                            .clip(CircleShape)
                                            .background(if (isOnline) PresenceOnlineGreen else PresenceOfflineDot)
                                            .border(1.5.dp, CardPureWhite, CircleShape)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = member.fullName,
                                        color = RoyalMaroon,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    UserPresenceDotLabel(
                                        isOnline = isOnline,
                                        compact = true,
                                        testTag = "directory_member_presence_label_${member.uid}"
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
fun ChatListLivePresenceStrip(
    rooms: List<ChatRoom>,
    onOpenRoom: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val directRooms = remember(rooms) {
        rooms.filter { it.type == ChatRoomType.DIRECT_MESSAGE && it.peerMember != null }
    }
    if (directRooms.isEmpty()) return

    val presenceMap by UserPresenceLiveBridge.presenceByUid.collectAsState()
    val nowMillis = rememberPresenceNowMillis(intervalMs = 15_000L)

    val sortedRooms = remember(directRooms, presenceMap, nowMillis) {
        directRooms.map { room ->
            val peer = room.peerMember
            val p = peer?.let { presenceMap[it.uid] }
            val onlineFlag = p?.isOnline ?: peer?.isOnline ?: false
            val lastSeenMs = p?.lastSeen ?: peer?.lastSeen ?: 0L
            val trulyOnline = onlineFlag && lastSeenMs > 0L && (nowMillis - lastSeenMs) < 120_000L
            room to trulyOnline
        }.sortedByDescending { it.second }
    }

    Surface(
        color = CardPureWhite,
        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.5f)),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("chat_list_live_presence_strip")
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            val onlineCount = sortedRooms.count { it.second }
            Text(
                text = "सक्रिय चैट स्थिति • $onlineCount Online",
                color = RoyalMaroon,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(sortedRooms, key = { (room, _) -> "chat_pres_${room.chatId}" }) { (room, isOnline) ->
                    val peer = room.peerMember
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenRoom(room.chatId) }
                            .testTag("chat_list_presence_item_${room.chatId}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isOnline) PresenceOnlineTint.copy(alpha = 0.55f) else SoftGoldCream.copy(alpha = 0.55f),
                        border = BorderStroke(
                            1.dp,
                            if (isOnline) PresenceOnlineGreen.copy(alpha = 0.45f) else WarmSandBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box {
                                RoyalMemberAvatar(
                                    initials = peer?.avatarInitials ?: "ओ",
                                    size = 32.dp,
                                    isVerified = peer?.isVerifiedMember ?: false,
                                    avatarStyleId = peer?.avatarStyleId ?: 0,
                                    photoUrl = peer?.photoStatusLabel
                                )
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(if (isOnline) PresenceOnlineGreen else PresenceOfflineDot)
                                        .border(1.4.dp, CardPureWhite, CircleShape)
                                )
                            }
                            Column {
                                Text(
                                    text = room.title,
                                    color = RoyalMaroon,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                UserPresenceDotLabel(
                                    isOnline = isOnline,
                                    compact = true,
                                    testTag = "chat_list_presence_label_${room.chatId}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatHeaderLivePresenceBar(
    room: ChatRoom,
    modifier: Modifier = Modifier
) {
    val presenceMap by UserPresenceLiveBridge.presenceByUid.collectAsState()
    val nowMillis = rememberPresenceNowMillis(intervalMs = 15_000L)

    val isDirect = room.type == ChatRoomType.DIRECT_MESSAGE
    val peer = room.peerMember
    val isPeerOnline = remember(peer, presenceMap, nowMillis) {
        if (peer == null) false else {
            val p = presenceMap[peer.uid]
            val onlineFlag = p?.isOnline ?: peer.isOnline
            val lastSeenMs = p?.lastSeen ?: peer.lastSeen
            onlineFlag && lastSeenMs > 0L && (nowMillis - lastSeenMs) < 120_000L
        }
    }
    val groupOnlineCount = remember(room.participantUids, presenceMap, nowMillis) {
        if (isDirect) 0 else room.participantUids.count { memberUid ->
            val p = presenceMap[memberUid]
            p != null && p.isOnline && p.lastSeen > 0L && (nowMillis - p.lastSeen) < 120_000L
        }
    }

    Surface(
        color = DeepMaroon,
        border = BorderStroke(0.8.dp, HeritageGold.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("chat_header_live_presence_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = room.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isDirect) {
                    UserPresenceDotLabel(
                        isOnline = isPeerOnline,
                        onDarkBackground = true,
                        compact = true,
                        testTag = "chat_header_presence_label"
                    )
                } else {
                    Text(
                        text = "$groupOnlineCount सदस्य अभी Online हैं",
                        color = if (groupOnlineCount > 0) Color(0xFFC8E6C9) else SoftGoldCream,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
            if (isDirect) {
                UserPresenceStatusPill(
                    isOnline = isPeerOnline,
                    onDarkBackground = true,
                    compact = true,
                    testTag = "chat_header_presence_pill"
                )
            }
        }
    }
}

// ============================================================================
// OFFICIAL APP PUBLIC ANNOUNCEMENTS PAGE (@oadrajputsamajapp) — ZERO ADMIN PII
// ============================================================================

@Composable
fun OfficialAppLogoAvatar(
    logoUrl: String?,
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val runtimeConfig by AppRuntimeConfigManager.configFlow.collectAsState()
    val disabled = runtimeConfig.disableSocialAvatars
    val cleanLogoUrl = logoUrl?.trim().orEmpty()
    // यदि लोगो URL खाली या अक्षम हो तो सुरक्षित ऐप लोगो ड्रॉएबल (या 'ओ' फ़ॉलबैक) दिखाएँ
    val useLocalLogoFallback = disabled || cleanLogoUrl.isBlank()

    Surface(
        shape = CircleShape,
        color = Color(0xFFE3F2FD),
        border = BorderStroke(1.5.dp, Color(0xFF1E88E5)),
        modifier = modifier.size(size)
    ) {
        if (useLocalLogoFallback) {
            val safeLogoPainter = com.example.ui.components.rememberSafeDrawablePainter(
                resId = R.drawable.ic_oad_rajput_logo,
                fallbackResId = R.drawable.ic_oad_rajput_logo
            )
            if (safeLogoPainter != null) {
                Image(
                    painter = safeLogoPainter,
                    contentDescription = OFFICIAL_APP_DISPLAY_NAME,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            } else {
                // ड्रॉएबल उपलब्ध न होने की स्थिति में 'ओ' अक्षर फ़ॉलबैक
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(RoyalMaroon),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "ओ",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = (size.value * 0.44f).sp
                    )
                }
            }
        } else {
            // लोगो URL मौजूद होने पर SafeImage द्वारा लोड और विफलता पर सुरक्षित ऐप लोगो फ़ॉलबैक
            com.example.ui.components.SafeImage(
                model = cleanLogoUrl,
                fallbackResId = R.drawable.ic_oad_rajput_logo,
                initials = null,
                contentDescription = OFFICIAL_APP_DISPLAY_NAME,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                shape = CircleShape
            )
        }
    }
}

@Composable
private fun _OfficialAppPublicPageModalHost() {
    val officialState by OfficialAppLiveBridge.state.collectAsState()
    if (!officialState.isShowingPublicPage) return
    OfficialAppPublicPageModalDialog(
        bridgeState = officialState,
        onDismiss = { OfficialAppLiveBridge.onCloseOfficialPublicPage?.invoke() }
    )
}

@Composable
fun OfficialAppPublicPageModalDialog(
    bridgeState: OfficialAppBridgeState,
    onDismiss: () -> Unit
) {
    val profile = bridgeState.profile
    val officialPosts = remember(bridgeState.allPosts, bridgeState.officialMetaByPostId) {
        OfficialAppHelper.sortPostsWithPinnedFirst(
            posts = bridgeState.allPosts.filter { OfficialAppHelper.isOfficialPost(it, bridgeState.officialMetaByPostId) },
            metaById = bridgeState.officialMetaByPostId
        )
    }
    val officialReels = remember(bridgeState.allReels, bridgeState.officialMetaByReelId) {
        OfficialAppHelper.sortReelsWithPinnedFirst(
            reels = bridgeState.allReels.filter { OfficialAppHelper.isOfficialReel(it, bridgeState.officialMetaByReelId) },
            metaById = bridgeState.officialMetaByReelId
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            color = IvoryBackground,
            modifier = Modifier
                .fillMaxSize()
                .testTag("official_app_public_page_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF0D47A1), Color(0xFF1976D2))
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 6.dp)
                    ) {
                        Text(
                            text = OFFICIAL_APP_USERNAME,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        MemberVerificationBadge(
                            isSuperAdmin = false,
                            hasBlueTick = true,
                            iconSize = 16.dp,
                            onDarkBackground = true,
                            blueTickTestTag = "official_page_header_blue_tick"
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_official_app_public_page")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "बंद करें",
                            tint = Color.White
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                            border = BorderStroke(1.2.dp, Color(0xFF90CAF9)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    OfficialAppLogoAvatar(
                                        logoUrl = profile.logoUrl.takeIf { it.isNotBlank() },
                                        size = 64.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Text(
                                                text = "Oad Rajput Samaj App ($OFFICIAL_APP_USERNAME) - Adhikarik Ghoshna",
                                                color = Color(0xFF0D47A1),
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            MemberVerificationBadge(
                                                isSuperAdmin = false,
                                                hasBlueTick = true,
                                                iconSize = 17.dp
                                            )
                                        }
                                        Text(
                                            text = "Adhikarik Ghoshna • $OFFICIAL_APP_USERNAME",
                                            color = Color(0xFF1565C0),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Satyapit Adhikarik Page",
                                            color = EmeraldVerified,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Text(
                                    text = profile.bioHindi,
                                    color = TextDarkBrown,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${officialPosts.size + officialReels.size}",
                                            color = Color(0xFF0D47A1),
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp
                                        )
                                        Text("घोषणाएँ", color = TextMutedBrown, fontSize = 11.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${profile.totalViews}",
                                            color = Color(0xFF0D47A1),
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp
                                        )
                                        Text("कुल व्यूज़", color = TextMutedBrown, fontSize = 11.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${profile.followersCount}",
                                            color = Color(0xFF0D47A1),
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp
                                        )
                                        Text("सदस्य रीच", color = TextMutedBrown, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "आधिकारिक पोस्ट (${officialPosts.size})",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                    if (officialPosts.isEmpty()) {
                        item {
                            Text(
                                text = "अभी कोई आधिकारिक पोस्ट प्रकाशित नहीं है।",
                                color = TextMutedBrown,
                                fontSize = 12.5.sp
                            )
                        }
                    } else {
                        itemsIndexed(officialPosts, key = { idx, item -> "off_post_${idx}_${item.id}" }) { _, post ->
                            val isPinned = OfficialAppHelper.isPinnedOfficialPost(post, bridgeState.officialMetaByPostId)
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                                border = BorderStroke(1.dp, if (isPinned) Color(0xFF1E88E5) else HeritageGold.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (isPinned) {
                                        Text(
                                            text = "📌 पिन की गई घोषणा",
                                            color = Color(0xFF1565C0),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Text(
                                        text = post.bannerTitleHindi.ifBlank { OFFICIAL_APP_DISPLAY_NAME },
                                        color = RoyalMaroon,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                    if (post.mediaUrl.isNotBlank() && isRenderableMediaUrl(post.mediaUrl)) {
                                        AsyncImage(
                                            model = post.mediaUrl,
                                            contentDescription = post.bannerTitleHindi.ifBlank { OFFICIAL_APP_DISPLAY_NAME },
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(180.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                    }
                                    Text(
                                        text = post.captionHindi,
                                        color = TextDarkBrown,
                                        fontSize = 12.5.sp
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "आधिकारिक रील्स (${officialReels.size})",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                    if (officialReels.isEmpty()) {
                        item {
                            Text(
                                text = "अभी कोई आधिकारिक वीडियो रील प्रकाशित नहीं है।",
                                color = TextMutedBrown,
                                fontSize = 12.5.sp
                            )
                        }
                    } else {
                        itemsIndexed(officialReels, key = { idx, item -> "off_reel_${idx}_${item.id}" }) { _, reel ->
                            val isPinned = OfficialAppHelper.isPinnedOfficialReel(reel, bridgeState.officialMetaByReelId)
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                                border = BorderStroke(1.dp, if (isPinned) Color(0xFF1E88E5) else HeritageGold.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val reelTitle = reel.reelTitleHindi.ifBlank { OFFICIAL_APP_DISPLAY_NAME }
                                    Text(
                                        text = if (isPinned) "📌 पिन की गई रील • $reelTitle" else "🎬 $reelTitle",
                                        color = Color(0xFF0D47A1),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp
                                    )
                                    Text(
                                        text = reel.captionHindi,
                                        color = TextDarkBrown,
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

// ============================================================================
// ANONYMOUS PROFESSIONAL PAGE DM INBOX, REQUESTS & PHOTO/VIDEO CHAT ROOM
// ============================================================================

@Composable
private fun _ApplyDialogFlagSecure(key: String, enabled: Boolean = true) {
    val view = LocalView.current
    DisposableEffect(key, enabled, view) {
        val window = (view.parent as? DialogWindowProvider)?.window
        if (enabled) {
            FlagSecureLiveBridge.acquire(key)
            window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            if (enabled) {
                FlagSecureLiveBridge.release(key)
                window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
    }
}

@Composable
private fun _ProPageDmModalHost() {
    val dmState by ProPageDmLiveBridge.state.collectAsState()
    val activeChatId = dmState.activeChatId
    if (!activeChatId.isNullOrBlank()) {
        val thread = remember(dmState.chatThreads, activeChatId) {
            dmState.chatThreads.firstOrNull { it.chatId == activeChatId }
        }
        ProPageChatRoomDialog(
            chatId = activeChatId,
            thread = thread,
            dmState = dmState,
            onSendMessage = { text, mediaUri ->
                ProPageDmLiveBridge.onSendMessage?.invoke(activeChatId, text, mediaUri)
            },
            onBlockChat = {
                ProPageDmLiveBridge.onBlockChat?.invoke(activeChatId)
            },
            onDismiss = {
                ProPageDmLiveBridge.onCloseActiveChat?.invoke()
            }
        )
    } else if (dmState.isShowingInbox) {
        ProPageDmInboxModalDialog(
            dmState = dmState,
            onOpenChatThread = { chatId -> ProPageDmLiveBridge.onOpenChatThread?.invoke(chatId) },
            onRespondToRequest = { req, status -> ProPageDmLiveBridge.onRespondToRequest?.invoke(req, status) },
            onSendFriendRequest = { page -> ProPageDmLiveBridge.onSendFriendRequest?.invoke(page) },
            onOpenPublicPage = { page ->
                CreatorDashboardLiveBridge.onOpenPublicProfessionalPage?.invoke(
                    page.normalizedHandle,
                    page.ownerUid,
                    page.pageTitle
                )
            },
            onDismiss = {
                ProPageDmLiveBridge.onClearMessages?.invoke()
                ProPageDmLiveBridge.onCloseInbox?.invoke()
            }
        )
    }
}

@Composable
fun ProPageDmInboxModalDialog(
    dmState: ProPageDmBridgeState,
    onOpenChatThread: (String) -> Unit,
    onRespondToRequest: (ProPageFriendRequest, ProPageRequestStatus) -> Unit,
    onSendFriendRequest: (ProfessionalPageProfile) -> Unit,
    onOpenPublicPage: (ProfessionalPageProfile) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=चैट्स, 1=अनुरोध, 2=डिस्कवर
    val viewerGender = dmState.viewerGender.trim().uppercase()
    val isFemaleViewer = viewerGender == "FEMALE"
    val discoverPages = remember(
        dmState.allPublicPages,
        dmState.pageGenderByHandle,
        dmState.pageVerifiedByHandle,
        dmState.viewerUid,
        viewerGender,
        dmState.isViewerSuperAdmin,
        dmState.canAccessFemaleSection
    ) {
        if (isFemaleViewer && !dmState.canAccessFemaleSection && !dmState.isViewerSuperAdmin) {
            emptyList()
        } else {
            dmState.allPublicPages.filter { page ->
                if (page.ownerUid == dmState.viewerUid) return@filter false
                if (dmState.isViewerSuperAdmin) return@filter true
                val pg = dmState.pageGenderByHandle[page.normalizedHandle].orEmpty().trim().uppercase()
                val verified = dmState.pageVerifiedByHandle[page.normalizedHandle] == true
                pg.isNotBlank() && pg == viewerGender && (if (pg == "FEMALE") verified else true)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        _ApplyDialogFlagSecure(key = "pro_dm_inbox", enabled = true)
        Surface(
            color = IvoryBackground,
            modifier = Modifier
                .fillMaxSize()
                .testTag("pro_dm_inbox_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Surface(color = RoyalMaroon, shadowElevation = 4.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("pro_dm_inbox_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "वापस जाएं",
                                tint = BrightGold
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "गुप्त प्रोफ़ेशनल DM इनबॉक्स",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "केवल @username • स्क्रीनशॉट ब्लॉक सक्रिय 🛡️",
                                color = BrightGold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // 3 Tabs: Chats / Requests / Discover
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SoftGoldCream)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf(
                        "चैट्स (${dmState.chatThreads.size})",
                        "अनुरोध (${dmState.incomingPendingRequests.size})",
                        "डिस्कवर (${discoverPages.size})"
                    )
                    tabs.forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Button(
                            onClick = { selectedTab = idx },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) RoyalMaroon else CardPureWhite,
                                contentColor = if (active) BrightGold else RoyalMaroon
                            ),
                            border = BorderStroke(1.dp, if (active) BrightGold else HeritageGold),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pro_dm_tab_$idx")
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (!dmState.statusMessage.isNullOrBlank()) {
                    Surface(
                        color = PrivacyGreenTint,
                        border = BorderStroke(1.dp, PrivacyGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = dmState.statusMessage,
                            color = PrivacyGreen,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                if (!dmState.errorMessage.isNullOrBlank()) {
                    Surface(
                        color = Color(0xFFFFEBEE),
                        border = BorderStroke(1.dp, Color(0xFFC62828)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = dmState.errorMessage,
                            color = Color(0xFFB71C1C),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (selectedTab) {
                        0 -> {
                            if (dmState.chatThreads.isEmpty()) {
                                item {
                                    Surface(
                                        color = CardPureWhite,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, WarmSandBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "अभी कोई गुप्त प्रोफ़ेशनल DM चैट नहीं है। 'डिस्कवर' से किसी पेज को फ़्रेंड अनुरोध भेजें या संदेश शुरू करें।",
                                            color = TextMutedBrown,
                                            fontSize = 12.5.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(20.dp)
                                        )
                                    }
                                }
                            } else {
                                items(dmState.chatThreads, key = { "pro_thread_${it.chatId}" }) { thread ->
                                    val peerUid = thread.participantUids.firstOrNull { it != dmState.viewerUid }.orEmpty()
                                    val peerUsername = thread.participantUsernames[peerUid].orEmpty().ifBlank { "anonymous" }
                                    val peerTitle = thread.participantPageTitles[peerUid].orEmpty().ifBlank { "@$peerUsername" }
                                    val peerAvatar = thread.participantAvatarUrls[peerUid].orEmpty()
                                    Card(
                                        onClick = { onOpenChatThread(thread.chatId) },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                                        border = BorderStroke(1.dp, if (thread.isBlocked) Color(0xFFC62828) else HeritageGold),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("pro_dm_thread_${thread.chatId}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            RoyalMemberAvatar(
                                                initials = peerTitle.firstOrNull()?.uppercaseChar()?.toString() ?: "P",
                                                size = 48.dp,
                                                photoUrl = peerAvatar.takeIf { it.isNotBlank() }
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = peerTitle,
                                                    color = RoyalMaroon,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 14.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "@$peerUsername",
                                                    color = DeepSaffron,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = when {
                                                        thread.isBlocked -> "⛔ चैट ब्लॉक की गई है"
                                                        thread.lastMessageText.isNotBlank() -> thread.lastMessageText
                                                        thread.lastMessageType == "IMAGE" -> "📷 फ़ोटो"
                                                        thread.lastMessageType == "VIDEO" -> "🎥 वीडियो"
                                                        else -> "संदेश भेजना शुरू करें..."
                                                    },
                                                    color = TextMutedBrown,
                                                    fontSize = 11.5.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                                contentDescription = "चैट खोलें",
                                                tint = RoyalMaroon
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            item {
                                Text(
                                    text = "प्राप्त अनुरोध (${dmState.incomingPendingRequests.size})",
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }
                            if (dmState.incomingPendingRequests.isEmpty()) {
                                item {
                                    Surface(
                                        color = CardPureWhite,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, WarmSandBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "कोई नया लंबित फ़्रेंड/चैट अनुरोध नहीं है।",
                                            color = TextMutedBrown,
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                }
                            } else {
                                items(dmState.incomingPendingRequests, key = { "in_req_${it.id}" }) { req ->
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                                        border = BorderStroke(1.dp, HeritageGold),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                RoyalMemberAvatar(
                                                    initials = req.senderPageTitle.ifBlank { req.senderUsername }
                                                        .firstOrNull()?.uppercaseChar()?.toString() ?: "P",
                                                    size = 44.dp,
                                                    photoUrl = req.senderAvatarUrl.takeIf { it.isNotBlank() }
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = req.senderPageTitle.ifBlank { "@${req.senderUsername}" },
                                                        color = RoyalMaroon,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 13.5.sp
                                                    )
                                                    Text(
                                                        text = "@${req.senderUsername} • गुप्त प्रोफ़ेशनल पेज",
                                                        color = DeepSaffron,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Button(
                                                    onClick = { onRespondToRequest(req, ProPageRequestStatus.ACCEPTED) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = PrivacyGreen),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                        .testTag("pro_req_accept_${req.id}")
                                                ) {
                                                    Text("स्वीकार करें", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                                }
                                                OutlinedButton(
                                                    onClick = { onRespondToRequest(req, ProPageRequestStatus.DECLINED) },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                        .testTag("pro_req_decline_${req.id}")
                                                ) {
                                                    Text("अस्वीकार", fontSize = 11.5.sp, color = RoyalMaroon)
                                                }
                                                OutlinedButton(
                                                    onClick = { onRespondToRequest(req, ProPageRequestStatus.BLOCKED) },
                                                    border = BorderStroke(1.dp, Color(0xFFC62828)),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("pro_req_block_${req.id}")
                                                ) {
                                                    Text("ब्लॉक", fontSize = 11.5.sp, color = Color(0xFFC62828))
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "भेजे गए अनुरोध (${dmState.outgoingRequests.size})",
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }
                            items(dmState.outgoingRequests, key = { "out_req_${it.id}" }) { req ->
                                Surface(
                                    color = CardPureWhite,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, WarmSandBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = req.recipientPageTitle.ifBlank { "@${req.recipientUsername}" },
                                                color = RoyalMaroon,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                            Text(
                                                text = "@${req.recipientUsername}",
                                                color = TextMutedBrown,
                                                fontSize = 11.sp
                                            )
                                        }
                                        Surface(
                                            color = when (req.status) {
                                                ProPageRequestStatus.ACCEPTED -> PrivacyGreenTint
                                                ProPageRequestStatus.BLOCKED -> Color(0xFFFFEBEE)
                                                else -> SoftGoldCream
                                            },
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = when (req.status) {
                                                    ProPageRequestStatus.ACCEPTED -> "✓ स्वीकृत"
                                                    ProPageRequestStatus.DECLINED -> "अस्वीकृत"
                                                    ProPageRequestStatus.BLOCKED -> "⛔ ब्लॉक"
                                                    ProPageRequestStatus.PENDING -> "⏳ लंबित"
                                                },
                                                color = when (req.status) {
                                                    ProPageRequestStatus.ACCEPTED -> PrivacyGreen
                                                    ProPageRequestStatus.BLOCKED -> Color(0xFFB71C1C)
                                                    else -> RoyalMaroon
                                                },
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            if (isFemaleViewer && !dmState.canAccessFemaleSection && !dmState.isViewerSuperAdmin) {
                                item {
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                                        border = BorderStroke(1.dp, Color(0xFFC62828)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(18.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Shield,
                                                contentDescription = "महिला सुरक्षा सत्यापन",
                                                tint = Color(0xFFC62828),
                                                modifier = Modifier.size(32.dp)
                                            )
                                            Text(
                                                text = if (dmState.isDeviceSpoofFlagged || dmState.isFemalePrivacyBlocked) {
                                                    "⛔ एंटी-स्पूफिंग अलर्ट: महिला सेक्शन अवरुद्ध"
                                                } else {
                                                    "🛡️ महिला सत्यापन लंबित (Super Admin Approval Required)"
                                                },
                                                color = Color(0xFFB71C1C),
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.5.sp,
                                                textAlign = TextAlign.Center
                                            )
                                            Text(
                                                text = dmState.deviceSpoofReason.ifBlank {
                                                    "सत्यापित महिला प्रोफ़ेशनल पेज देखने व फ़्रेंड अनुरोध भेजने के लिए सुपर एडमिन द्वारा समाज व जेंडर सत्यापन अनिवार्य है।"
                                                },
                                                color = TextDarkBrown,
                                                fontSize = 12.sp,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            } else if (discoverPages.isEmpty()) {
                                item {
                                    Surface(
                                        color = CardPureWhite,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, WarmSandBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "आपके लिए अभी कोई सत्यापित समान-लिंग प्रोफ़ेशनल पेज उपलब्ध नहीं है।",
                                            color = TextMutedBrown,
                                            fontSize = 12.5.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(20.dp)
                                        )
                                    }
                                }
                            } else {
                                items(discoverPages, key = { "disc_${it.normalizedHandle}" }) { page ->
                                    val req = dmState.findRequestBetween(page.ownerUid)
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                                        border = BorderStroke(1.dp, HeritageGold),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onOpenPublicPage(page) }
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            RoyalMemberAvatar(
                                                initials = page.pageTitle.ifBlank { page.normalizedHandle }
                                                    .firstOrNull()?.uppercaseChar()?.toString() ?: "P",
                                                size = 46.dp,
                                                photoUrl = page.pageAvatarUrl.takeIf { it.isNotBlank() }
                                            )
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
                                                    color = DeepSaffron,
                                                    fontSize = 11.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            if (req == null || req.status == ProPageRequestStatus.DECLINED) {
                                                Button(
                                                    onClick = { onSendFriendRequest(page) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("discover_req_btn_${page.normalizedHandle}")
                                                ) {
                                                    Text("अनुरोध", color = BrightGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            } else {
                                                Surface(
                                                    color = if (req.status == ProPageRequestStatus.ACCEPTED) PrivacyGreenTint else SoftGoldCream,
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        text = when (req.status) {
                                                            ProPageRequestStatus.ACCEPTED -> "✓ स्वीकृत"
                                                            ProPageRequestStatus.BLOCKED -> "ब्लॉक"
                                                            else -> "लंबित"
                                                        },
                                                        color = RoyalMaroon,
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
        }
    }
}

@Composable
fun ProPageChatRoomDialog(
    chatId: String,
    thread: ProPageChatThread?,
    dmState: ProPageDmBridgeState,
    onSendMessage: (text: String, mediaUri: String?) -> Unit,
    onBlockChat: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var draftText by remember(chatId) { mutableStateOf("") }
    var showBlockConfirm by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onSendMessage(draftText.trim(), uri.toString())
            draftText = ""
        }
    }
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onSendMessage(draftText.trim(), uri.toString())
            draftText = ""
        }
    }

    val peerUid = thread?.participantUids?.firstOrNull { it != dmState.viewerUid }.orEmpty()
    val peerUsername = thread?.participantUsernames?.get(peerUid).orEmpty().ifBlank { "anonymous" }
    val peerTitle = thread?.participantPageTitles?.get(peerUid).orEmpty().ifBlank { "@$peerUsername" }
    val peerAvatar = thread?.participantAvatarUrls?.get(peerUid).orEmpty()
    val isBlocked = thread?.isBlocked == true

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        _ApplyDialogFlagSecure(key = "pro_dm_chat_$chatId", enabled = true)
        Surface(
            color = IvoryBackground,
            modifier = Modifier
                .fillMaxSize()
                .testTag("pro_dm_chat_room_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                // Top Bar (STRICTLY anonymous @username / pageTitle / pageAvatarUrl ONLY)
                Surface(color = RoyalMaroon, shadowElevation = 4.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("pro_dm_chat_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "वापस जाएं",
                                tint = BrightGold
                            )
                        }
                        RoyalMemberAvatar(
                            initials = peerTitle.firstOrNull()?.uppercaseChar()?.toString() ?: "P",
                            size = 38.dp,
                            photoUrl = peerAvatar.takeIf { it.isNotBlank() }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = peerTitle,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "@$peerUsername • गुप्त DM 🛡️",
                                color = BrightGold,
                                fontSize = 10.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { showBlockConfirm = true },
                            modifier = Modifier.testTag("pro_dm_chat_block_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Block,
                                contentDescription = "ब्लॉक करें",
                                tint = Color(0xFFFFCDD2)
                            )
                        }
                    }
                }

                if (dmState.isUploadingMedia) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SoftGoldCream)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "मीडिया अपलोड हो रहा है... ${(dmState.uploadProgress * 100).toInt()}%",
                            color = RoyalMaroon,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        LinearProgressIndicator(
                            progress = { dmState.uploadProgress.coerceIn(0f, 1f) },
                            color = RoyalMaroon,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (!dmState.errorMessage.isNullOrBlank()) {
                    Surface(
                        color = Color(0xFFFFEBEE),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = dmState.errorMessage,
                            color = Color(0xFFB71C1C),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (dmState.activeChatMessages.isEmpty()) {
                        item {
                            Surface(
                                color = CardPureWhite,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, WarmSandBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "यह गुप्त प्रोफ़ेशनल DM चैट एंड-टू-एंड सुरक्षित है। असली नाम, नंबर व गोत्र कभी साझा नहीं होता।",
                                    color = TextMutedBrown,
                                    fontSize = 11.5.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(dmState.activeChatMessages, key = { "pmsg_${it.id}" }) { msg ->
                            val isMine = msg.senderUid == dmState.viewerUid
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    color = if (isMine) RoyalMaroon else CardPureWhite,
                                    shape = RoundedCornerShape(
                                        topStart = 14.dp,
                                        topEnd = 14.dp,
                                        bottomStart = if (isMine) 14.dp else 4.dp,
                                        bottomEnd = if (isMine) 4.dp else 14.dp
                                    ),
                                    border = if (isMine) null else BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f)),
                                    modifier = Modifier.width(260.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (!isMine) {
                                            Text(
                                                text = "@${msg.senderUsername.ifBlank { peerUsername }}",
                                                color = DeepSaffron,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (msg.messageType == "IMAGE" && msg.mediaUrl.isNotBlank()) {
                                            AsyncImage(
                                                model = msg.mediaUrl,
                                                contentDescription = "भेजी गई फ़ोटो",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(180.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                            )
                                        } else if (msg.messageType == "VIDEO" && msg.mediaUrl.isNotBlank()) {
                                            Surface(
                                                color = Color.Black.copy(alpha = 0.85f),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(140.dp)
                                                    .clickable {
                                                        runCatching {
                                                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                                                setDataAndType(Uri.parse(msg.mediaUrl), "video/*")
                                                            }
                                                            context.startActivity(intent)
                                                        }.onFailure {
                                                            Toast.makeText(context, "वीडियो चलाने में समस्या", Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                            ) {
                                                Column(
                                                    modifier = Modifier.fillMaxSize(),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.PlayCircleFilled,
                                                        contentDescription = "वीडियो चलाएं",
                                                        tint = BrightGold,
                                                        modifier = Modifier.size(44.dp)
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        text = "वीडियो चलाने के लिए टैप करें",
                                                        color = Color.White,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                        if (msg.text.isNotBlank()) {
                                            Text(
                                                text = msg.text,
                                                color = if (isMine) Color.White else TextDarkBrown,
                                                fontSize = 13.sp,
                                                lineHeight = 18.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Input Bar
                if (isBlocked) {
                    Surface(
                        color = Color(0xFFFFEBEE),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "⛔ यह प्रोफ़ेशनल DM चैट ब्लॉक है — नए संदेश नहीं भेजे जा सकते।",
                            color = Color(0xFFB71C1C),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    Surface(
                        color = CardPureWhite,
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                enabled = !dmState.isUploadingMedia,
                                onClick = {
                                    imagePickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.testTag("pro_dm_pick_image_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = "फ़ोटो भेजें",
                                    tint = RoyalMaroon
                                )
                            }
                            IconButton(
                                enabled = !dmState.isUploadingMedia,
                                onClick = {
                                    videoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                },
                                modifier = Modifier.testTag("pro_dm_pick_video_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Videocam,
                                    contentDescription = "वीडियो भेजें",
                                    tint = RoyalMaroon
                                )
                            }
                            OutlinedTextField(
                                value = draftText,
                                onValueChange = { draftText = it },
                                placeholder = { Text("गुप्त संदेश लिखें...", fontSize = 12.5.sp) },
                                maxLines = 3,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pro_dm_message_input")
                            )
                            IconButton(
                                enabled = draftText.isNotBlank() && !dmState.isUploadingMedia,
                                onClick = {
                                    val msg = draftText.trim()
                                    if (msg.isNotBlank()) {
                                        onSendMessage(msg, null)
                                        draftText = ""
                                    }
                                },
                                modifier = Modifier.testTag("pro_dm_send_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "भेजें",
                                    tint = if (draftText.isNotBlank()) RoyalMaroon else TextMutedBrown
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBlockConfirm) {
        AlertDialog(
            onDismissRequest = { showBlockConfirm = false },
            title = { Text("उपयोगकर्ता को ब्लॉक करें?", fontWeight = FontWeight.Bold, color = RoyalMaroon) },
            text = { Text("ब्लॉक करने पर यह गुप्त प्रोफ़ेशनल DM बंद हो जाएगा और भविष्य में कोई संदेश नहीं आ सकेगा।") },
            confirmButton = {
                Button(
                    onClick = {
                        showBlockConfirm = false
                        onBlockChat()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                ) {
                    Text("ब्लॉक करें", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBlockConfirm = false }) {
                    Text("रद्द करें", color = RoyalMaroon)
                }
            }
        )
    }
}





