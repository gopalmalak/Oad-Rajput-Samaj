package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WbSunny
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.R
import com.example.model.ProfessionalPageProfile
import com.example.model.SamajMember
import com.example.ui.components.RoyalMemberAvatar
import com.example.ui.components.CommunityGuidelinesAgreementCheckbox
import com.example.ui.components.InstagramStyleMediaEditorSection
import com.example.ui.components.MaaJasmaDivinePortraitFrame
import com.example.ui.components.MediaCreativeOverlayConfig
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
 * Material 3 Bottom Sheet for the complete Content Creation Flow:
 * - 📸 नई पोस्ट डालें (Feed Post with Title, Caption, Media/Maa Jasma)
 * - 🎬 नई रील डालें (Vertical Reel/Video of any duration with Title, Caption & Audio)
 * - ⭕ स्टोरी डालें (24-hour Story creator)
 */
/**
 * Personal Account <-> Professional Page 1-tap switcher pill/card.
 * Dono ProfileBioDataScreen aur CreateContentBottomSheet mein reuse hota hai.
 */
@Composable
fun AccountIdentitySwitcherCard(
    personalUser: SamajMember,
    professionalPage: ProfessionalPageProfile?,
    isProfessionalSelected: Boolean,
    onSelectProfessional: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    compact: Boolean = false,
    testTagPrefix: String = "account_switcher"
) {
    val activeHandle = professionalPage?.displayAtHandle.orEmpty()
    val proLabel = if (activeHandle.isNotBlank()) "Professional Page $activeHandle" else "Professional Page"
    val personalShortName = personalUser.fullName.trim().ifBlank { "Personal" }
    val activeSubtitle = if (isProfessionalSelected && professionalPage != null) {
        "Nayi Post, Reel aur Story ${professionalPage.pageTitle.ifBlank { activeHandle }} ($activeHandle) se publish hongi"
    } else {
        "Nayi Post, Reel aur Story aapke Personal naam ($personalShortName) se publish hongi"
    }

    // Profile header ke liye slim ek-line pill layout; Create sheet mein full subtitle dikhega
    Surface(
        color = CardPureWhite,
        shape = RoundedCornerShape(if (compact) 12.dp else 14.dp),
        border = BorderStroke(
            1.2.dp,
            if (isProfessionalSelected) RoyalMaroon.copy(alpha = 0.7f) else HeritageGold
        ),
        shadowElevation = if (compact) 1.dp else 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) 6.dp else 10.dp, vertical = if (compact) 5.dp else 8.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 0.dp else 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SoftGoldCream)
                    .border(1.dp, HeritageGold.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val personalSelected = !isProfessionalSelected
                Surface(
                    color = if (personalSelected) SaffronPrimary else Color.Transparent,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = enabled) { onSelectProfessional(false) }
                        .testTag("${testTagPrefix}_personal_pill")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (compact) 8.dp else 8.dp, vertical = if (compact) 6.dp else 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        RoyalMemberAvatar(
                            initials = personalUser.avatarInitials,
                            size = if (compact) 20.dp else 24.dp,
                            avatarStyleId = personalUser.avatarStyleId,
                            photoUrl = personalUser.photoStatusLabel
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        if (compact) {
                            Text(
                                text = "Personal",
                                color = if (personalSelected) Color.White else RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = "Personal",
                                    color = if (personalSelected) Color.White else RoyalMaroon,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = personalShortName,
                                    color = if (personalSelected) Color.White.copy(alpha = 0.9f) else TextMutedBrown,
                                    fontSize = 9.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Surface(
                    color = if (isProfessionalSelected) RoyalMaroon else Color.Transparent,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1.15f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = enabled) { onSelectProfessional(true) }
                        .testTag("${testTagPrefix}_pro_page_pill")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (compact) 8.dp else 8.dp, vertical = if (compact) 6.dp else 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (professionalPage != null) {
                            RoyalMemberAvatar(
                                initials = professionalPage.pageTitle.ifBlank { professionalPage.normalizedHandle }
                                    .firstOrNull()?.uppercaseChar()?.toString() ?: "P",
                                size = if (compact) 20.dp else 24.dp,
                                photoUrl = professionalPage.pageAvatarUrl.takeIf { it.isNotBlank() }
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Storefront,
                                contentDescription = "Professional Page",
                                tint = if (isProfessionalSelected) BrightGold else RoyalMaroon,
                                modifier = Modifier.size(if (compact) 16.dp else 18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        if (compact) {
                            Text(
                                text = if (activeHandle.isNotBlank()) "Pro • $activeHandle" else "Professional Page",
                                color = if (isProfessionalSelected) BrightGold else RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = if (isProfessionalSelected && activeHandle.isNotBlank()) {
                                        "Pro • $activeHandle"
                                    } else {
                                        proLabel
                                    },
                                    color = if (isProfessionalSelected) BrightGold else RoyalMaroon,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (professionalPage != null) {
                                        professionalPage.pageTitle.ifBlank { activeHandle }
                                    } else {
                                        "Pehle @username banayein"
                                    },
                                    color = if (isProfessionalSelected) Color.White.copy(alpha = 0.9f) else TextMutedBrown,
                                    fontSize = 9.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            if (!compact) {
                Text(
                    text = activeSubtitle,
                    color = if (isProfessionalSelected) RoyalMaroon else TextMutedBrown,
                    fontSize = 10.5.sp,
                    fontWeight = if (isProfessionalSelected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateContentBottomSheet(
    currentUser: SamajMember,
    initialTab: Int = 0, // 0: Post, 1: Reel, 2: Story, 3: Go Live
    onPublishFeedPost: (
        title: String,
        subtitle: String,
        caption: String,
        categoryTag: String,
        visualThemeId: Int,
        useMaaJasmaPhoto: Boolean,
        mediaUri: String?,
        creativeOverlay: MediaCreativeOverlayConfig
    ) -> Unit,
    onPublishReel: (
        title: String,
        caption: String,
        audioTrack: String,
        visualThemeId: Int,
        useMaaJasmaPhoto: Boolean,
        mediaUri: String?,
        creativeOverlay: MediaCreativeOverlayConfig
    ) -> Unit,
    onPublishStory: (
        title: String,
        subtitle: String,
        useMaaJasmaPhoto: Boolean,
        mediaUri: String?,
        creativeOverlay: MediaCreativeOverlayConfig
    ) -> Unit,
    onStartLiveStream: (
        streamTitle: String,
        streamTopic: String,
        useMaaJasmaPhoto: Boolean
    ) -> Unit = { _, _, _ -> },
    isUploadingReel: Boolean = false,
    reelUploadProgress: Float = 0f,
    reelUploadError: String? = null,
    reelUploadStatusLabel: String = "",
    publishedReelIds: Set<String> = emptySet(),
    publishedDraftKeys: Set<String> = emptySet(),
    publishedTitleTimestampKeys: Set<String> = emptySet(),
    pendingRetryCount: Int = 0,
    onClearReelUploadError: () -> Unit = {},
    isOfficialMode: Boolean = false,
    officialPinTop: Boolean = true,
    onOfficialPinTopChange: ((Boolean) -> Unit)? = null,
    myProfessionalPage: ProfessionalPageProfile? = null,
    publishAsProfessionalPage: Boolean = false,
    onTogglePublishAsProfessionalPage: (Boolean) -> Unit = {},
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedContentType by remember {
        mutableIntStateOf(if (isOfficialMode) initialTab.coerceIn(0, 1) else initialTab.coerceIn(0, 3))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = IvoryBackground,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(42.dp)
                    .height(4.5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(HeritageGold)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Clean Minimal Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isOfficialMode) "ऑफ़िशियल घोषणा बनाएं" else "नया बनाएं",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                )

                // Upload screen band karne par background upload cancel nahi hoga
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_create_content_sheet")
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close",
                        tint = RoyalMaroon
                    )
                }
            }

            if (isOfficialMode) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = Color(0xFFE3F2FD),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, Color(0xFF1E88E5)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("official_publish_identity_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            com.example.ui.components.MemberVerificationBadge(
                                isSuperAdmin = false,
                                hasBlueTick = true,
                                iconSize = 18.dp,
                                blueTickTestTag = "official_create_blue_tick"
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = com.example.model.OFFICIAL_APP_DISPLAY_NAME,
                                    color = Color(0xFF0D47A1),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp
                                )
                                Text(
                                    text = "${com.example.model.OFFICIAL_APP_USERNAME} • व्यक्तिगत पहचान पूरी तरह गोपनीय रहेगी",
                                    color = Color(0xFF1565C0),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        if (onOfficialPinTopChange != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "📌 सभी की फ़ीड में सबसे ऊपर पिन करें",
                                    color = TextDarkBrown,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = officialPinTop,
                                    onCheckedChange = onOfficialPinTopChange,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = Color(0xFF1E88E5)
                                    ),
                                    modifier = Modifier.testTag("official_pin_top_switch")
                                )
                            }
                        }
                    }
                }
            } else {
                // Personal <-> Professional Page 1-tap Account Switcher pill/card
                Spacer(modifier = Modifier.height(8.dp))
                AccountIdentitySwitcherCard(
                    personalUser = currentUser,
                    professionalPage = myProfessionalPage,
                    isProfessionalSelected = publishAsProfessionalPage && myProfessionalPage != null,
                    enabled = !isUploadingReel,
                    onSelectProfessional = onTogglePublishAsProfessionalPage,
                    testTagPrefix = "create_switcher"
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Clean Mode Pill Selector (पोस्ट | रील | स्टोरी | लाइव — or फ़ोटो | रील in Official Mode)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF3ECE4))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = if (isOfficialMode) {
                    listOf(
                        0 to "फ़ोटो घोषणा",
                        1 to "वीडियो रील घोषणा"
                    )
                } else {
                    listOf(
                        0 to "पोस्ट",
                        1 to "रील",
                        2 to "स्टोरी",
                        3 to "लाइव"
                    )
                }

                tabs.forEach { (typeIdx, label) ->
                    val isSelected = selectedContentType == typeIdx
                    val activeBgColor = if (typeIdx == 3 && isSelected) Color(0xFFC62828) else if (isSelected) SaffronPrimary else Color.Transparent
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(activeBgColor)
                            .clickable(enabled = !isUploadingReel) { selectedContentType = typeIdx }
                            .padding(vertical = 10.dp)
                            .testTag("create_tab_$typeIdx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) Color.White else if (typeIdx == 3) Color(0xFFC62828) else RoyalMaroon,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Content Form Switcher
            when (selectedContentType) {
                0 -> {
                    _CreateFeedPostForm(
                        currentUser = currentUser,
                        isOfficialMode = isOfficialMode,
                        professionalPage = myProfessionalPage,
                        isProfessionalSelected = publishAsProfessionalPage && myProfessionalPage != null,
                        onSubmit = { title, subtitle, caption, category, visualTheme, useMaaJasma, mediaUri, creativeOverlay ->
                            onPublishFeedPost(title, subtitle, caption, category, visualTheme, useMaaJasma, mediaUri, creativeOverlay)
                            onDismiss()
                        },
                        onCancel = onDismiss
                    )
                }
                1 -> {
                    _CreateReelForm(
                        currentUser = currentUser,
                        isOfficialMode = isOfficialMode,
                        isUploading = isUploadingReel,
                        uploadProgress = reelUploadProgress,
                        uploadError = reelUploadError,
                        uploadStatusLabel = reelUploadStatusLabel,
                        publishedReelIds = publishedReelIds,
                        publishedDraftKeys = publishedDraftKeys,
                        publishedTitleTimestampKeys = publishedTitleTimestampKeys,
                        pendingRetryCount = pendingRetryCount,
                        onClearError = onClearReelUploadError,
                        onSubmit = { title, caption, audio, visualTheme, useMaaJasma, mediaUri, creativeOverlay ->
                            onPublishReel(title, caption, audio, visualTheme, useMaaJasma, mediaUri, creativeOverlay)
                        },
                        onCancel = onDismiss
                    )
                }
                2 -> {
                    _CreateStoryForm(
                        currentUser = currentUser,
                        onSubmit = { title, subtitle, useMaaJasma, mediaUri, creativeOverlay ->
                            onPublishStory(title, subtitle, useMaaJasma, mediaUri, creativeOverlay)
                            onDismiss()
                        },
                        onCancel = onDismiss
                    )
                }
                3 -> {
                    _CreateGoLiveForm(
                        currentUser = currentUser,
                        onStartLive = { title, topic, useMaaJasma ->
                            onStartLiveStream(title, topic, useMaaJasma)
                            onDismiss()
                        },
                        onCancel = onDismiss
                    )
                }
            }
        }
    }
}

/**
 * Form 0: Feed Post Creation
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun _CreateFeedPostForm(
    currentUser: SamajMember,
    isOfficialMode: Boolean = false,
    professionalPage: ProfessionalPageProfile? = null,
    isProfessionalSelected: Boolean = false,
    onSubmit: (
        title: String,
        subtitle: String,
        caption: String,
        categoryTag: String,
        visualThemeId: Int,
        useMaaJasmaPhoto: Boolean,
        mediaUri: String?,
        creativeOverlay: MediaCreativeOverlayConfig
    ) -> Unit,
    onCancel: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var caption by remember { mutableStateOf("") }
    var visualThemeId by remember { mutableIntStateOf(0) }
    var useMaaJasmaPhoto by remember { mutableStateOf(false) }
    var selectedMediaUri by remember { mutableStateOf<String?>(null) }
    var creativeOverlay by remember { mutableStateOf(MediaCreativeOverlayConfig()) }

    val pickerContext = androidx.compose.ui.platform.LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                pickerContext.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            selectedMediaUri = uri.toString()
            useMaaJasmaPhoto = false
            visualThemeId = 1
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Instagram-style Live Preview + Filter / Emoji / Text Overlay Editor
        InstagramStyleMediaEditorSection(
            mediaUri = selectedMediaUri,
            useMaaJasmaPhoto = useMaaJasmaPhoto,
            previewAspectRatio = 1.05f,
            config = creativeOverlay,
            onConfigChange = { creativeOverlay = it },
            onPickMediaClick = {
                runCatching {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                    )
                }
            },
            onRemoveMediaClick = { selectedMediaUri = null },
            testTagPrefix = "post_editor"
        )

        // Quick Maa Jasma Photo toggle for devotional posts
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CardPureWhite)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "माता जसमा दर्शन फोटो",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = RoyalMaroon
            )
            Switch(
                checked = useMaaJasmaPhoto,
                onCheckedChange = {
                    useMaaJasmaPhoto = it
                    if (it) {
                        selectedMediaUri = null
                        visualThemeId = 0
                    }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = SaffronPrimary
                )
            )
        }

        // Post Title
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            placeholder = { Text("शीर्षक लिखें...") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("post_title_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SaffronPrimary,
                unfocusedBorderColor = HeritageGold.copy(alpha = 0.55f),
                focusedContainerColor = CardPureWhite,
                unfocusedContainerColor = CardPureWhite
            ),
            singleLine = true
        )

        // Post Caption
        OutlinedTextField(
            value = caption,
            onValueChange = { caption = it },
            placeholder = { Text("कैप्शन लिखें...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .testTag("post_caption_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SaffronPrimary,
                unfocusedBorderColor = HeritageGold.copy(alpha = 0.55f),
                focusedContainerColor = CardPureWhite,
                unfocusedContainerColor = CardPureWhite
            ),
            maxLines = 4
        )

        var acceptedGuidelines by remember { mutableStateOf(true) }

        CommunityGuidelinesAgreementCheckbox(
            isAccepted = acceptedGuidelines,
            onAcceptedChange = { acceptedGuidelines = it },
            testTag = "community_guidelines_checkbox"
        )

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("रद्द करें")
            }

            Button(
                onClick = {
                    val cleanTitle = title.trim().ifBlank { "ओड राजपूत समाज संदेश" }
                    val cleanSub = when {
                        isOfficialMode -> "Adhikarik Ghoshna"
                        isProfessionalSelected && professionalPage != null ->
                            "${professionalPage.displayAtHandle} • ${professionalPage.pageCategory}".trim(' ', '•')
                        else -> "${currentUser.district}, ${currentUser.state}".trim(',', ' ')
                    }
                    val cleanCaption = caption.trim().ifBlank { "॥ जय सती शिरोमणि माता जसमा ओडन ॥ समाज एकता एवं प्रगति की मंगलकामना।" }
                    onSubmit(cleanTitle, cleanSub, cleanCaption, "", visualThemeId, useMaaJasmaPhoto, selectedMediaUri, creativeOverlay)
                },
                enabled = acceptedGuidelines,
                modifier = Modifier
                    .weight(1.5f)
                    .height(48.dp)
                    .testTag("publish_post_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
            ) {
                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("पोस्ट करें", fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Form 1: Video / Reel Upload with Instagram-style Filter, Emoji & Text Overlay Editor
 */
@Composable
private fun _CreateReelForm(
    currentUser: SamajMember,
    isOfficialMode: Boolean = false,
    isUploading: Boolean = false,
    uploadProgress: Float = 0f,
    uploadError: String? = null,
    uploadStatusLabel: String = "",
    publishedReelIds: Set<String> = emptySet(),
    publishedDraftKeys: Set<String> = emptySet(),
    publishedTitleTimestampKeys: Set<String> = emptySet(),
    pendingRetryCount: Int = 0,
    onClearError: () -> Unit = {},
    onSubmit: (
        title: String,
        caption: String,
        audioTrack: String,
        visualThemeId: Int,
        useMaaJasmaPhoto: Boolean,
        mediaUri: String?,
        creativeOverlay: MediaCreativeOverlayConfig
    ) -> Unit,
    onCancel: () -> Unit
) {
    var reelTitle by remember { mutableStateOf("") }
    var reelCaption by remember { mutableStateOf("") }
    var visualThemeId by remember { mutableIntStateOf(0) }
    var useMaaJasmaPhoto by remember { mutableStateOf(false) }
    var selectedReelMediaUri by remember { mutableStateOf<String?>(null) }
    var creativeOverlay by remember { mutableStateOf(MediaCreativeOverlayConfig()) }

    val pickerContext = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
    var localVideoFile by remember { mutableStateOf<java.io.File?>(null) }
    var selectedVideoContentUri by remember { mutableStateOf<String?>(null) }
    var currentSessionUploadId by remember { mutableStateOf<String?>(null) }
    var isPreparingVideo by remember { mutableStateOf(false) }
    var localPrepareError by remember { mutableStateOf<String?>(null) }
    var hasAttemptedUploadInSession by remember { mutableStateOf(false) }
    val queuedReelUploads by com.example.data.ReelUploadQueueManager.queueFlow.collectAsStateWithLifecycle()
    val completionEvent by com.example.data.ReelUploadQueueManager.lastCompletionEventFlow.collectAsStateWithLifecycle()
    var wasUploading by remember { mutableStateOf(isUploading) }

    // CreateReelForm खुलते ही stale errorBanner, retryQueueCard व pendingRetryCount हार्ड-रीसेट करें
    LaunchedEffect(pickerContext) {
        com.example.data.ReelUploadQueueManager.reconcileWithPublishedReels(
            context = pickerContext,
            publishedReelIds = publishedReelIds,
            publishedDraftKeys = publishedDraftKeys,
            publishedTitleTimestampKeys = publishedTitleTimestampKeys
        )
        com.example.data.ReelUploadQueueManager.loadQueue(pickerContext)
        if (!isUploading) {
            localPrepareError = null
            hasAttemptedUploadInSession = false
            onClearError()
        }
    }

    // यदि कोई कतारबद्ध रील/ड्राफ्ट पहले ही फ़ीड में प्रकाशित हो चुकी है तो उसे तुरंत auto-delete करें
    LaunchedEffect(
        queuedReelUploads,
        publishedReelIds,
        publishedDraftKeys,
        publishedTitleTimestampKeys,
        pickerContext
    ) {
        if (queuedReelUploads.isNotEmpty() &&
            (publishedReelIds.isNotEmpty() || publishedDraftKeys.isNotEmpty() || publishedTitleTimestampKeys.isNotEmpty())
        ) {
            com.example.data.ReelUploadQueueManager.reconcileWithPublishedReels(
                context = pickerContext,
                publishedReelIds = publishedReelIds,
                publishedDraftKeys = publishedDraftKeys,
                publishedTitleTimestampKeys = publishedTitleTimestampKeys
            )
        }
    }

    // अपलोड सफल होने पर errorBanner, retryQueueCard, pendingRetryCount व draft state तुरंत साफ़ करें
    LaunchedEffect(completionEvent, isUploading, uploadProgress, uploadError) {
        val finishedCleanly = wasUploading && !isUploading && uploadError.isNullOrBlank()
        wasUploading = isUploading
        val completedByEvent = completionEvent != null
        val completedByProgress = !isUploading && uploadProgress >= 1f && uploadError.isNullOrBlank()
        if (completedByEvent || completedByProgress || (finishedCleanly && hasAttemptedUploadInSession)) {
            localPrepareError = null
            hasAttemptedUploadInSession = false
            reelTitle = ""
            reelCaption = ""
            visualThemeId = 0
            useMaaJasmaPhoto = false
            selectedReelMediaUri = null
            selectedVideoContentUri = null
            localVideoFile = null
            currentSessionUploadId = null
            creativeOverlay = MediaCreativeOverlayConfig()
            com.example.viewmodel.SamajViewModel.clearPendingReelSelection(deleteFile = false, forceClear = true)
            onClearError()
            if (completedByEvent) {
                com.example.data.ReelUploadQueueManager.consumeCompletionEvent()
            }
        }
    }

    val reelMediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onClearError()
            localPrepareError = null
            hasAttemptedUploadInSession = false
            runCatching {
                pickerContext.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val mimeType = runCatching {
                pickerContext.contentResolver.getType(uri)
            }.getOrNull().orEmpty()
            val isVideo = mimeType.startsWith("video/", ignoreCase = true) ||
                uri.toString().contains("/video/", ignoreCase = true) ||
                com.example.ui.components.isVideoMediaUrl(uri.toString(), mimeType, pickerContext)

            if (isVideo) {
                com.example.viewmodel.SamajViewModel.pendingLocalVideoFile = null
                localVideoFile = null
                selectedVideoContentUri = null
                useMaaJasmaPhoto = false
                isPreparingVideo = true
                val uploadPrefix = if (isOfficialMode) "official_reel_" else "reel_"
                val pickedUploadId = "${uploadPrefix}${System.currentTimeMillis()}"
                currentSessionUploadId = pickedUploadId
                coroutineScope.launch {
                    val copyResult = withContext(Dispatchers.IO) {
                        com.example.data.ReelUploadQueueManager.copyAndValidatePickedVideo(
                            context = pickerContext,
                            sourceUri = uri,
                            uploadId = pickedUploadId
                        )
                    }
                    isPreparingVideo = false
                    copyResult
                        .onSuccess { (copiedFile, _) ->
                            val copiedUri = android.net.Uri.fromFile(copiedFile).toString()
                            val canonicalKey = runCatching { copiedFile.canonicalPath }.getOrDefault(copiedFile.absolutePath)
                            localVideoFile = copiedFile
                            selectedVideoContentUri = copiedUri
                            currentSessionUploadId = pickedUploadId
                            com.example.viewmodel.SamajViewModel.pendingReelUploadId = pickedUploadId
                            com.example.viewmodel.SamajViewModel.pendingReelUploadFileKey = canonicalKey
                            com.example.viewmodel.SamajViewModel.pendingLocalVideoFile = copiedFile
                            com.example.viewmodel.SamajViewModel.pendingOriginalVideoUri = copiedUri
                            selectedReelMediaUri = copiedUri
                            localPrepareError = null
                        }
                        .onFailure { err ->
                            localVideoFile = null
                            selectedVideoContentUri = null
                            currentSessionUploadId = null
                            com.example.viewmodel.SamajViewModel.pendingReelUploadId = null
                            com.example.viewmodel.SamajViewModel.pendingReelUploadFileKey = null
                            com.example.viewmodel.SamajViewModel.pendingLocalVideoFile = null
                            com.example.viewmodel.SamajViewModel.pendingOriginalVideoUri = null
                            selectedReelMediaUri = null
                            localPrepareError = err.localizedMessage?.takeIf { it.isNotBlank() }
                                ?: "वीडियो तैयार करने में त्रुटि हुई। कृपया सही वीडियो दोबारा चुनें।"
                        }
                }
            } else {
                localVideoFile = null
                selectedVideoContentUri = null
                currentSessionUploadId = null
                com.example.viewmodel.SamajViewModel.clearPendingReelSelection(deleteFile = true, forceClear = true)
                selectedReelMediaUri = uri.toString()
                useMaaJasmaPhoto = false
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Instagram Reels Studio Editor (Vertical Preview + Filters + Emoji + Text + Trending/Search Music)
        InstagramStyleMediaEditorSection(
            mediaUri = selectedReelMediaUri,
            useMaaJasmaPhoto = useMaaJasmaPhoto,
            previewAspectRatio = 0.85f,
            config = creativeOverlay,
            onConfigChange = { creativeOverlay = it },
            onPickMediaClick = {
                if (!isUploading && !isPreparingVideo) {
                    runCatching {
                        reelMediaPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                        )
                    }
                }
            },
            onRemoveMediaClick = {
                if (!isUploading) {
                    localVideoFile?.let { file ->
                        val isManaged = com.example.data.ReelUploadQueueManager.isInsideManagedReelsDir(pickerContext, file) ||
                            file.absolutePath.startsWith(pickerContext.cacheDir.absolutePath)
                        if (isManaged) {
                            runCatching { if (file.exists()) file.delete() }
                        }
                    }
                    localVideoFile = null
                    selectedVideoContentUri = null
                    currentSessionUploadId = null
                    com.example.viewmodel.SamajViewModel.clearPendingReelSelection(deleteFile = true, forceClear = true)
                    selectedReelMediaUri = null
                    localPrepareError = null
                }
            },
            enableMusicPicker = true,
            testTagPrefix = "reel_editor"
        )

        // Reel Title
        OutlinedTextField(
            value = reelTitle,
            onValueChange = { reelTitle = it },
            placeholder = { Text("रील का शीर्षक...") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reel_title_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SaffronPrimary,
                unfocusedBorderColor = HeritageGold.copy(alpha = 0.55f),
                focusedContainerColor = CardPureWhite,
                unfocusedContainerColor = CardPureWhite
            ),
            singleLine = true
        )

        // Caption
        OutlinedTextField(
            value = reelCaption,
            onValueChange = { reelCaption = it },
            placeholder = { Text("कैप्शन लिखें...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .testTag("reel_caption_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SaffronPrimary,
                unfocusedBorderColor = HeritageGold.copy(alpha = 0.55f),
                focusedContainerColor = CardPureWhite,
                unfocusedContainerColor = CardPureWhite
            ),
            maxLines = 4
        )

        var acceptedGuidelines by remember { mutableStateOf(true) }

        CommunityGuidelinesAgreementCheckbox(
            isAccepted = acceptedGuidelines,
            onAcceptedChange = { acceptedGuidelines = it },
            testTag = "community_guidelines_reel_checkbox"
        )

        if (isPreparingVideo) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SoftGoldCream,
                border = BorderStroke(1.dp, HeritageGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "वीडियो तैयार किया जा रहा है...",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                    LinearProgressIndicator(
                        color = SaffronPrimary,
                        trackColor = CardPureWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }
            }
        }

        if (isUploading) {
            val pct = (uploadProgress * 100f).toInt().coerceIn(0, 100)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SoftGoldCream,
                border = BorderStroke(1.2.dp, HeritageGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reel_upload_progress_card")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uploadStatusLabel.ifBlank { "वीडियो अपलोड हो रहा है..." },
                            color = RoyalMaroon,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$pct%",
                            color = DeepSaffron,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                    LinearProgressIndicator(
                        progress = { uploadProgress.coerceIn(0.03f, 1f) },
                        color = SaffronPrimary,
                        trackColor = CardPureWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Text(
                        text = "आप इस स्क्रीन से बाहर जा सकते हैं या ऐप बंद कर सकते हैं — अपलोड बैकग्राउंड में चलता रहेगा।",
                        color = TextMutedBrown,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Background queue mein chal rahe uploads ki live status card dikhayein
        val activeQueuedItems = remember(queuedReelUploads, currentUser.uid) {
            queuedReelUploads.filter { item ->
                val matchesOwner = currentUser.uid.isBlank() || item.ownerUid == currentUser.uid
                matchesOwner && (item.status == com.example.data.ReelUploadStatus.PENDING ||
                    item.status == com.example.data.ReelUploadStatus.UPLOADING)
            }
        }
        if (!isUploading && activeQueuedItems.isNotEmpty()) {
            val activeItem = activeQueuedItems.first()
            val qPct = activeItem.progressPercent.coerceIn(1, 100)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SoftGoldCream,
                border = BorderStroke(1.2.dp, HeritageGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reel_background_queue_progress_card")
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
                            text = "📤 ${activeItem.title.ifBlank { "रील बैकग्राउंड अपलोड" }}",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$qPct%",
                            color = DeepSaffron,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (qPct / 100f).coerceIn(0.02f, 1f) },
                        color = SaffronPrimary,
                        trackColor = CardPureWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Text(
                        text = activeItem.statusLabel.ifBlank { "बैकग्राउंड में अपलोड जारी है — आप बाहर जा सकते हैं।" },
                        color = TextMutedBrown,
                        fontSize = 11.sp
                    )
                }
            }
        }

        val isJustCompleted = !isUploading && uploadProgress >= 1f && uploadError.isNullOrBlank()
        // जब तक वर्तमान सत्र में नया अपलोड वास्तव में विफल न हो, stale "Object does not exist / रील फ़ाइल उपलब्ध नहीं है" बैनर न दिखाएँ
        // और यदि वही reelId / draft पहले से published मिल जाए तो एरर बैनर बिल्कुल न दिखाएँ
        val isReelAlreadyPublished = currentSessionUploadId?.let { id ->
            publishedReelIds.contains(id) || publishedDraftKeys.contains(id)
        } ?: false
        val visibleUploadError = if (isReelAlreadyPublished) null else uploadError?.takeIf { err ->
            val isStaleErr = com.example.data.ReelUploadQueueManager.isStaleMissingFileError(err) ||
                err.contains("-13010")
            !isStaleErr || (hasAttemptedUploadInSession && pendingRetryCount > 0)
        }
        val combinedError = if (isJustCompleted || isReelAlreadyPublished) null else (localPrepareError?.takeIf { it.isNotBlank() } ?: visibleUploadError)
        if (!combinedError.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFFEBEE),
                border = BorderStroke(1.2.dp, Color(0xFFC62828)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reel_upload_error_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "⚠️ $combinedError",
                        color = Color(0xFFC62828),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        localPrepareError = null
                        hasAttemptedUploadInSession = false
                        onClearError()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "त्रुटि हटाएं",
                            tint = Color(0xFFC62828),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // यदि Reels feed में वही ID / draftId / title+timestamp पहले से मौजूद है या नया अपलोड फेल नहीं हुआ है, तो Retry कार्ड कभी न दिखाएँ
        val failedOnlyItems = remember(
            queuedReelUploads,
            publishedReelIds,
            publishedDraftKeys,
            publishedTitleTimestampKeys,
            currentUser.uid,
            currentSessionUploadId,
            pickerContext
        ) {
            val activeSessionId = currentSessionUploadId?.trim().orEmpty()
            queuedReelUploads.filter { item ->
                val fp = com.example.data.ReelUploadQueueManager.draftFingerprint(
                    item.ownerUid,
                    item.title,
                    item.caption
                )
                val tsKey = com.example.data.ReelUploadQueueManager.titleTimestampFingerprint(
                    item.ownerUid,
                    item.title,
                    item.createdAtMillis.takeIf { it > 0L } ?: item.updatedAtMillis
                )
                val alreadyPublished = item.id in publishedReelIds ||
                    (item.draftId.isNotBlank() && item.draftId in publishedReelIds) ||
                    (fp.isNotBlank() && fp in publishedDraftKeys) ||
                    (tsKey.isNotBlank() && tsKey in publishedTitleTimestampKeys)
                val matchesActiveSession = activeSessionId.isBlank() ||
                    item.id == activeSessionId ||
                    item.draftId == activeSessionId
                val matchesOwner = currentUser.uid.isBlank() || item.ownerUid == currentUser.uid
                item.status == com.example.data.ReelUploadStatus.FAILED &&
                    matchesOwner &&
                    matchesActiveSession &&
                    !alreadyPublished &&
                    !com.example.data.ReelUploadQueueManager.isStaleMissingFileError(item.errorMessage) &&
                    item.hasValidLocalFile(pickerContext)
            }
        }
        val effectiveRetryBadgeCount = if (pendingRetryCount > 0) {
            minOf(pendingRetryCount, failedOnlyItems.size)
        } else {
            failedOnlyItems.size
        }
        if (!isUploading && !isJustCompleted && hasAttemptedUploadInSession && effectiveRetryBadgeCount > 0 && failedOnlyItems.isNotEmpty()) {
            val latestQueued = failedOnlyItems.first()
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SoftGoldCream,
                border = BorderStroke(1.2.dp, HeritageGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reel_upload_queue_retry_card")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "📁 रील अपलोड विफल — बिना दोबारा चुने Retry करें ($effectiveRetryBadgeCount)",
                        color = RoyalMaroon,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (!latestQueued.errorMessage.isNullOrBlank()) {
                        Text(
                            text = latestQueued.errorMessage,
                            color = DeepSaffron,
                            fontSize = 11.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                localPrepareError = null
                                hasAttemptedUploadInSession = true
                                onClearError()
                                val started = com.example.data.ReelUploadQueueManager.retryItem(
                                    pickerContext,
                                    latestQueued.id
                                )
                                if (!started) {
                                    com.example.data.ReelUploadQueueManager.discardItem(pickerContext, latestQueued.id)
                                    localPrepareError = "स्थानीय वीडियो कॉपी उपलब्ध नहीं है। कृपया गैलरी से दोबारा चुनें।"
                                }
                            },
                            enabled = !isUploading,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reel_queue_retry_button"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "पुनः अपलोड करें",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry करें", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                com.example.data.ReelUploadQueueManager.discardItem(
                                    pickerContext,
                                    latestQueued.id
                                )
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reel_queue_discard_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("हटाएँ", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (isUploading) "पीछे जाएँ" else "बंद करें")
            }

            Button(
                onClick = {
                    if (isUploading || isPreparingVideo) return@Button
                    localPrepareError = null
                    hasAttemptedUploadInSession = true
                    onClearError()
                    val cleanTitle = reelTitle.trim().ifBlank { "ओड राजपूत समाज रील" }
                    val cleanCaption = reelCaption.trim().ifBlank { "॥ जय माता जसमा ओडन ॥" }
                    val resolvedTrackLabel = creativeOverlay.audioTrackName.ifBlank { "ओरिजिनल ऑडियो" }
                    val currentLocal = localVideoFile
                        ?: com.example.viewmodel.SamajViewModel.pendingLocalVideoFile
                    val submitUri = when {
                        currentLocal != null && currentLocal.exists() && currentLocal.length() > 0L -> {
                            com.example.viewmodel.SamajViewModel.pendingLocalVideoFile = currentLocal
                            com.example.viewmodel.SamajViewModel.pendingOriginalVideoUri =
                                selectedVideoContentUri ?: android.net.Uri.fromFile(currentLocal).toString()
                            android.net.Uri.fromFile(currentLocal).toString()
                        }
                        !selectedVideoContentUri.isNullOrBlank() -> {
                            com.example.viewmodel.SamajViewModel.pendingOriginalVideoUri = selectedVideoContentUri
                            selectedVideoContentUri
                        }
                        else -> {
                            com.example.viewmodel.SamajViewModel.clearPendingReelSelection(deleteFile = false)
                            selectedReelMediaUri
                        }
                    }
                    onSubmit(cleanTitle, cleanCaption, resolvedTrackLabel, visualThemeId, useMaaJasmaPhoto, submitUri, creativeOverlay)
                },
                enabled = acceptedGuidelines && !isUploading && !isPreparingVideo,
                modifier = Modifier
                    .weight(1.5f)
                    .height(48.dp)
                    .testTag("publish_reel_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
            ) {
                Icon(Icons.Default.Movie, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        isUploading -> "अपलोड हो रहा है..."
                        isPreparingVideo -> "तैयार हो रहा है..."
                        else -> "रील डालें"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Form 2: 24h Temporary Story Creator with Instagram-style Filter, Emoji & Text Overlay Editor
 */
@Composable
private fun _CreateStoryForm(
    currentUser: SamajMember,
    onSubmit: (
        title: String,
        subtitle: String,
        useMaaJasmaPhoto: Boolean,
        mediaUri: String?,
        creativeOverlay: MediaCreativeOverlayConfig
    ) -> Unit,
    onCancel: () -> Unit
) {
    var storyTitle by remember { mutableStateOf("") }
    var storySubtitle by remember { mutableStateOf("") }
    var useMaaJasmaPhoto by remember { mutableStateOf(false) }
    var selectedStoryMediaUri by remember { mutableStateOf<String?>(null) }
    var creativeOverlay by remember { mutableStateOf(MediaCreativeOverlayConfig()) }

    val storyMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedStoryMediaUri = uri.toString()
            useMaaJasmaPhoto = false
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Instagram Story Studio Editor (Vertical Preview + Filters + Emoji + Text + Trending/Search Music)
        InstagramStyleMediaEditorSection(
            mediaUri = selectedStoryMediaUri,
            useMaaJasmaPhoto = useMaaJasmaPhoto,
            previewAspectRatio = 0.85f,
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
            testTagPrefix = "story_editor"
        )

        OutlinedTextField(
            value = storyTitle,
            onValueChange = { storyTitle = it },
            placeholder = { Text("शीर्षक लिखें...") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("story_title_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SaffronPrimary,
                unfocusedBorderColor = HeritageGold.copy(alpha = 0.55f),
                focusedContainerColor = CardPureWhite,
                unfocusedContainerColor = CardPureWhite
            ),
            singleLine = true
        )

        OutlinedTextField(
            value = storySubtitle,
            onValueChange = { storySubtitle = it },
            placeholder = { Text("कैप्शन लिखें...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .testTag("story_subtitle_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SaffronPrimary,
                unfocusedBorderColor = HeritageGold.copy(alpha = 0.55f),
                focusedContainerColor = CardPureWhite,
                unfocusedContainerColor = CardPureWhite
            ),
            maxLines = 3
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CardPureWhite)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "माता जसमा दर्शन फोटो",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = RoyalMaroon
            )
            Switch(
                checked = useMaaJasmaPhoto,
                onCheckedChange = {
                    useMaaJasmaPhoto = it
                    if (it) selectedStoryMediaUri = null
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = SaffronPrimary
                )
            )
        }

        var acceptedGuidelines by remember { mutableStateOf(true) }

        CommunityGuidelinesAgreementCheckbox(
            isAccepted = acceptedGuidelines,
            onAcceptedChange = { acceptedGuidelines = it },
            testTag = "community_guidelines_story_checkbox"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("रद्द करें")
            }

            Button(
                onClick = {
                    val cleanTitle = storyTitle.trim().ifBlank { "॥ जय माता जसमा ओडन ॥" }
                    onSubmit(cleanTitle, storySubtitle.trim(), useMaaJasmaPhoto, selectedStoryMediaUri, creativeOverlay)
                },
                enabled = acceptedGuidelines,
                modifier = Modifier
                    .weight(1.5f)
                    .height(48.dp)
                    .testTag("publish_story_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
            ) {
                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("स्टोरी लगाएं", fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Form 3: लाइव शुरू करें (Clean Go Live Setup — camera-first, minimal fields)
 */
@Composable
private fun _CreateGoLiveForm(
    currentUser: SamajMember,
    onStartLive: (streamTitle: String, streamTopic: String, useMaaJasmaPhoto: Boolean) -> Unit,
    onCancel: () -> Unit
) {
    var streamTitle by remember { mutableStateOf("") }
    var useMaaJasmaBackground by remember { mutableStateOf(false) }
    var acceptedGuidelines by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = streamTitle,
            onValueChange = { streamTitle = it },
            placeholder = { Text("लाइव का शीर्षक लिखें (वैकल्पिक)...") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("go_live_title_input"),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFC62828),
                unfocusedBorderColor = HeritageGold.copy(alpha = 0.55f),
                focusedContainerColor = CardPureWhite,
                unfocusedContainerColor = CardPureWhite
            )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CardPureWhite)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "कैमरे की जगह माता जसमा बैकग्राउंड",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = RoyalMaroon,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = useMaaJasmaBackground,
                onCheckedChange = { useMaaJasmaBackground = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFFC62828)
                )
            )
        }

        CommunityGuidelinesAgreementCheckbox(
            isAccepted = acceptedGuidelines,
            onAcceptedChange = { acceptedGuidelines = it },
            testTag = "community_guidelines_live_checkbox"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("रद्द करें")
            }

            Button(
                onClick = {
                    val cleanTitle = streamTitle.trim()
                    onStartLive(cleanTitle, "", useMaaJasmaBackground)
                },
                enabled = acceptedGuidelines,
                modifier = Modifier
                    .weight(1.7f)
                    .height(48.dp)
                    .testTag("start_go_live_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
            ) {
                Icon(Icons.Default.LiveTv, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("लाइव शुरू करें", fontWeight = FontWeight.Bold)
            }
        }
    }
}


