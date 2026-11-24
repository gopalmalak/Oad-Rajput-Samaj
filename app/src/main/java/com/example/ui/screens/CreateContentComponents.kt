package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import kotlinx.coroutines.delay
import com.example.model.SamajMember
import com.example.ui.components.CommunityGuidelinesAgreementCheckbox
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
 * Material 3 Bottom Sheet for the complete Content Creation Flow:
 * - 📸 नई पोस्ट डालें (Feed Post with Title, Caption, Tag, Media/Maa Jasma)
 * - 🎬 नई रील डालें (Vertical Reel with Title, Audio, Simulated Duration & Views)
 * - ⭕ स्टोरी डालें (24-hour Story creator)
 */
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
        mediaUri: String?
    ) -> Unit,
    onPublishReel: (
        title: String,
        caption: String,
        audioTrack: String,
        visualThemeId: Int,
        useMaaJasmaPhoto: Boolean,
        mediaUri: String?
    ) -> Unit,
    onPublishStory: (
        title: String,
        subtitle: String,
        useMaaJasmaPhoto: Boolean,
        mediaUri: String?
    ) -> Unit,
    onStartLiveStream: (
        streamTitle: String,
        streamTopic: String,
        useMaaJasmaPhoto: Boolean
    ) -> Unit = { _, _, _ -> },
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedContentType by remember { mutableIntStateOf(initialTab.coerceIn(0, 3)) }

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
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "नया कंटेंट तैयार करें (Create Content)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.5.sp
                        )
                    )
                    Text(
                        text = "ओड राजपूत समाज के डिजिटल मंच पर साझा करें",
                        fontSize = 12.sp,
                        color = TextMutedBrown
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_create_content_sheet")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = RoyalMaroon)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4-Mode Content Selector (Post | Reel | Story | Go Live)
            Surface(
                color = CardPureWhite,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.4.dp, HeritageGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val tabs = listOf(
                        Triple(0, "📸 नई पोस्ट", "Feed Post"),
                        Triple(1, "🎬 नई रील", "Short Reel"),
                        Triple(2, "⭕ स्टोरी", "24h Story"),
                        Triple(3, "🔴 लाइव शुरू करें", "Go Live")
                    )

                    tabs.forEach { (typeIdx, labelHindi, labelEn) ->
                        val isSelected = selectedContentType == typeIdx
                        val activeBgColor = if (typeIdx == 3 && isSelected) Color(0xFFC62828) else if (isSelected) SaffronPrimary else Color.Transparent
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(activeBgColor)
                                .clickable { selectedContentType = typeIdx }
                                .padding(vertical = 8.dp, horizontal = 2.dp)
                                .testTag("create_tab_$typeIdx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = labelHindi,
                                    color = if (isSelected) Color.White else if (typeIdx == 3) Color(0xFFC62828) else RoyalMaroon,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.2.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = labelEn,
                                    color = if (isSelected) SoftGoldCream else TextMutedBrown,
                                    fontSize = 9.5.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Content Form Switcher
            when (selectedContentType) {
                0 -> {
                    _CreateFeedPostForm(
                        currentUser = currentUser,
                        onSubmit = { title, subtitle, caption, category, visualTheme, useMaaJasma, mediaUri ->
                            onPublishFeedPost(title, subtitle, caption, category, visualTheme, useMaaJasma, mediaUri)
                            onDismiss()
                        },
                        onCancel = onDismiss
                    )
                }
                1 -> {
                    _CreateReelForm(
                        currentUser = currentUser,
                        onSubmit = { title, caption, audio, visualTheme, useMaaJasma, mediaUri ->
                            onPublishReel(title, caption, audio, visualTheme, useMaaJasma, mediaUri)
                            onDismiss()
                        },
                        onCancel = onDismiss
                    )
                }
                2 -> {
                    _CreateStoryForm(
                        currentUser = currentUser,
                        onSubmit = { title, subtitle, useMaaJasma, mediaUri ->
                            onPublishStory(title, subtitle, useMaaJasma, mediaUri)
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
    onSubmit: (
        title: String,
        subtitle: String,
        caption: String,
        categoryTag: String,
        visualThemeId: Int,
        useMaaJasmaPhoto: Boolean,
        mediaUri: String?
    ) -> Unit,
    onCancel: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var caption by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("समाज समाचार एवं एकता") }
    var visualThemeId by remember { mutableIntStateOf(0) }
    var useMaaJasmaPhoto by remember { mutableStateOf(false) }
    var selectedMediaUri by remember { mutableStateOf<String?>(null) }
    val customGalleryPhotoPicked = !selectedMediaUri.isNullOrBlank()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedMediaUri = uri.toString()
            useMaaJasmaPhoto = false
            visualThemeId = 1
        }
    }

    val categories = listOf(
        "कुलदेवी दर्शन एवं इतिहास",
        "समाज समाचार एवं एकता",
        "शिक्षा एवं युवा मार्गदर्शन",
        "सूर्यवंश-रघुवंश वंशावली",
        "प्रतिभा सम्मान समारोह",
        "वैवाहिक परिचय व रिश्ते"
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Author Preview Snippet
        Surface(
            color = SoftGoldCream.copy(alpha = 0.7f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoyalMemberAvatar(
                    initials = currentUser.avatarInitials,
                    size = 44.dp,
                    isVerified = currentUser.isVerifiedMember,
                    avatarStyleId = currentUser.avatarStyleId,
                    photoUrl = currentUser.photoStatusLabel
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentUser.fullName,
                        fontWeight = FontWeight.Bold,
                        color = RoyalMaroon,
                        fontSize = 13.5.sp
                    )
                    Text(
                        text = "${currentUser.designation} • ${currentUser.district}, ${currentUser.state}",
                        fontSize = 11.5.sp,
                        color = TextMutedBrown
                    )
                }
                Surface(
                    color = PrivacyGreen.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, PrivacyGreen)
                ) {
                    Text(
                        text = "लाइव पोस्ट",
                        color = PrivacyGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Post Title
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("पोस्ट का मुख्य शीर्षक (Headline)") },
            placeholder = { Text("उदा. जयपुर में ओड राजपूत समाज युवा सम्मेलन एवं सम्मान") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("post_title_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SaffronPrimary,
                unfocusedBorderColor = HeritageGold,
                focusedContainerColor = CardPureWhite,
                unfocusedContainerColor = CardPureWhite
            ),
            singleLine = true
        )

        // Post Caption / Description
        OutlinedTextField(
            value = caption,
            onValueChange = { caption = it },
            label = { Text("संदेश / विवरण (Hindi Caption & Details)") },
            placeholder = { Text("समाज बंधुओं के साथ साझा करने योग्य विवरण, विचार या कार्यक्रम की जानकारी यहाँ लिखें...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(115.dp)
                .testTag("post_caption_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SaffronPrimary,
                unfocusedBorderColor = HeritageGold,
                focusedContainerColor = CardPureWhite,
                unfocusedContainerColor = CardPureWhite
            ),
            maxLines = 5
        )

        // Category Tag Selector
        Column {
            Text(
                text = "श्रेणी / टैग चुनें (Select Category):",
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                color = RoyalMaroon
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = selectedCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 11.5.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaffronPrimary,
                            selectedLabelColor = Color.White
                        ),
                        border = BorderStroke(1.dp, if (isSelected) SaffronPrimary else HeritageGold)
                    )
                }
            }
        }

        // Visual / Image Selector Section
        Column {
            Text(
                text = "फोटो / दृश्य शैली चुनें (Choose Image/Theme):",
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                color = RoyalMaroon
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Option 1: Sati Shiromani Maa Jasma Shrine Murti
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            useMaaJasmaPhoto = true
                            visualThemeId = 0
                            selectedMediaUri = null
                        }
                        .testTag("choose_maa_jasma_photo"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (useMaaJasmaPhoto) SoftGoldCream else CardPureWhite
                    ),
                    border = BorderStroke(
                        width = if (useMaaJasmaPhoto) 2.dp else 1.dp,
                        color = if (useMaaJasmaPhoto) SaffronPrimary else HeritageGold
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MaaJasmaDivinePortraitFrame(
                            frameWidth = 54.dp,
                            frameHeight = 68.dp,
                            showCaptionBanner = false
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "माता जसमा फोटो",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = RoyalMaroon,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Option 2: Royal Suryavansh Crest Banner
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            useMaaJasmaPhoto = false
                            visualThemeId = 1
                            selectedMediaUri = null
                        }
                        .testTag("choose_suryavansh_theme"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (!useMaaJasmaPhoto && visualThemeId == 1 && !customGalleryPhotoPicked) SoftGoldCream else CardPureWhite
                    ),
                    border = BorderStroke(
                        width = if (!useMaaJasmaPhoto && visualThemeId == 1 && !customGalleryPhotoPicked) 2.dp else 1.dp,
                        color = if (!useMaaJasmaPhoto && visualThemeId == 1 && !customGalleryPhotoPicked) SaffronPrimary else HeritageGold
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(RoyalMaroon, DeepSaffron))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.WbSunny, contentDescription = null, tint = BrightGold, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "सूर्यवंश गोल्ड बैनर",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = RoyalMaroon,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Option 3: Gallery Photo / Video Picker
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                            )
                        }
                        .testTag("choose_gallery_photo"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (customGalleryPhotoPicked) SoftGoldCream else CardPureWhite
                    ),
                    border = BorderStroke(
                        width = if (customGalleryPhotoPicked) 2.dp else 1.dp,
                        color = if (customGalleryPhotoPicked) PrivacyGreen else HeritageGold
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (customGalleryPhotoPicked) PrivacyGreen.copy(alpha = 0.15f) else SoftGoldCream),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedMediaUri != null) {
                                AsyncImage(
                                    model = com.example.ui.components.toCoilImageModel(selectedMediaUri!!),
                                    contentDescription = "चुनी गई पोस्ट मीडिया",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.AddAPhoto,
                                    contentDescription = null,
                                    tint = SaffronPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (customGalleryPhotoPicked) "मीडिया चुना ✓" else "फोटो / वीडियो",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = if (customGalleryPhotoPicked) PrivacyGreen else RoyalMaroon,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            if (selectedMediaUri != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.5.dp, PrivacyGreen, RoundedCornerShape(14.dp))
                ) {
                    AsyncImage(
                        model = com.example.ui.components.toCoilImageModel(selectedMediaUri!!),
                        contentDescription = "पोस्ट फोटो पूर्वावलोकन",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clickable { selectedMediaUri = null }
                    ) {
                        Text(
                            text = "✕ हटाएं",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        var acceptedGuidelines by remember { mutableStateOf(true) }

        CommunityGuidelinesAgreementCheckbox(
            isAccepted = acceptedGuidelines,
            onAcceptedChange = { acceptedGuidelines = it },
            testTag = "community_guidelines_checkbox"
        )

        Spacer(modifier = Modifier.height(6.dp))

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
                    val cleanSub = "${currentUser.district.ifBlank { "समाज" }} से साझा किया गया"
                    val cleanCaption = caption.trim().ifBlank { "॥ जय सती शिरोमणि माता जसमा ओडन ॥ समाज एकता एवं प्रगति की मंगलकामना।" }
                    onSubmit(cleanTitle, cleanSub, cleanCaption, selectedCategory, visualThemeId, useMaaJasmaPhoto, selectedMediaUri)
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
                Text("पोस्ट करें (Publish)", fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Form 1: Short Video / Reel Upload
 */
@Composable
private fun _CreateReelForm(
    currentUser: SamajMember,
    onSubmit: (
        title: String,
        caption: String,
        audioTrack: String,
        visualThemeId: Int,
        useMaaJasmaPhoto: Boolean,
        mediaUri: String?
    ) -> Unit,
    onCancel: () -> Unit
) {
    var reelTitle by remember { mutableStateOf("") }
    var reelCaption by remember { mutableStateOf("") }
    var selectedAudioTrack by remember { mutableStateOf("🎵 माता जसमा भजन एवं राजपूती गौरव धुन • मूल ऑडियो") }
    var simulatedDuration by remember { mutableStateOf("30 सेकंड") }
    var visualThemeId by remember { mutableIntStateOf(0) }
    var useMaaJasmaPhoto by remember { mutableStateOf(false) }
    var selectedReelMediaUri by remember { mutableStateOf<String?>(null) }

    val reelMediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedReelMediaUri = uri.toString()
            useMaaJasmaPhoto = false
        }
    }

    val audioOptions = listOf(
        "🎵 माता जसमा भजन एवं राजपूती गौरव धुन • मूल ऑडियो",
        "🎵 सूर्यवंश शंखनाद एवं वीर रस वाद्य • ऐतिहासिक ट्रैक",
        "🎵 केसरिया बालम पधारो म्हारे देश • राजपूती फोक",
        "🎵 राजपूताना शौर्य गाथा • इंस्ट्रूमेंटल"
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Reel Title
        OutlinedTextField(
            value = reelTitle,
            onValueChange = { reelTitle = it },
            label = { Text("रील का शीर्षक (Reel Title)") },
            placeholder = { Text("उदा. सती माता जसमा धाम से महाआरती दर्शन") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reel_title_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SaffronPrimary,
                unfocusedBorderColor = HeritageGold,
                focusedContainerColor = CardPureWhite,
                unfocusedContainerColor = CardPureWhite
            ),
            singleLine = true
        )

        // Caption & Hashtags
        OutlinedTextField(
            value = reelCaption,
            onValueChange = { reelCaption = it },
            label = { Text("कैप्शन और हैशटैग्स (Caption & Tags)") },
            placeholder = { Text("उदा. पाटण के पावन धाम से कुलदेवी के दिव्य दर्शन। #MaaJasma #OadRajput #Suryavansh") },
            modifier = Modifier
                .fillMaxWidth()
                .height(95.dp)
                .testTag("reel_caption_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SaffronPrimary,
                unfocusedBorderColor = HeritageGold,
                focusedContainerColor = CardPureWhite,
                unfocusedContainerColor = CardPureWhite
            ),
            maxLines = 4
        )

        // Audio Track Selector
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MusicNote, contentDescription = null, tint = DeepSaffron, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "ऑडियो ट्रैक चुनें (Background Music):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = RoyalMaroon
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            audioOptions.forEach { track ->
                val isSelected = selectedAudioTrack == track
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedAudioTrack = track },
                    color = if (isSelected) SoftGoldCream else CardPureWhite,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) SaffronPrimary else HeritageGold
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = track,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) RoyalMaroon else TextDarkBrown,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Icon(Icons.Default.Check, contentDescription = "Selected", tint = PrivacyGreen, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Simulated Duration & Theme Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "वीडियो अवधि:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("15 सेकंड", "30 सेकंड", "60 सेकंड").forEach { dur ->
                        val isSelected = simulatedDuration == dur
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) SaffronPrimary else CardPureWhite,
                            border = BorderStroke(1.dp, if (isSelected) SaffronPrimary else HeritageGold),
                            modifier = Modifier.clickable { simulatedDuration = dur }
                        ) {
                            Text(
                                text = dur,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else TextDarkBrown,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Visual Theme Toggle (Maa Jasma vs Royal Sunburst)
            Surface(
                color = SoftGoldCream,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HeritageGold),
                modifier = Modifier
                    .clickable {
                        useMaaJasmaPhoto = !useMaaJasmaPhoto
                        visualThemeId = if (useMaaJasmaPhoto) 0 else 1
                    }
                    .padding(8.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (useMaaJasmaPhoto) "माता जसमा थीम ✓" else "सूर्यवंश थीम ✓",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = RoyalMaroon
                    )
                    Text(text = "बदलने हेतु टैप करें", fontSize = 10.sp, color = TextMutedBrown)
                }
            }
        }

        // Live Views Simulation Badge
        Surface(
            color = PrivacyGreen.copy(alpha = 0.08f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, PrivacyGreen.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.PlayCircleFilled, contentDescription = null, tint = PrivacyGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "अपलोड होते ही यह रील पूरे समाज के 'रील्स प्लेयर' और आपकी प्रोफाइल में लाइव दिखेगी।",
                    fontSize = 11.5.sp,
                    color = PrivacyGreen,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        var acceptedGuidelines by remember { mutableStateOf(true) }

        CommunityGuidelinesAgreementCheckbox(
            isAccepted = acceptedGuidelines,
            onAcceptedChange = { acceptedGuidelines = it },
            testTag = "community_guidelines_reel_checkbox"
        )

        // Reel Gallery Media Picker (Zero-permission Photo Picker)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    reelMediaPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                    )
                }
                .testTag("choose_reel_gallery_media"),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (selectedReelMediaUri != null) SoftGoldCream else CardPureWhite
            ),
            border = BorderStroke(
                width = if (selectedReelMediaUri != null) 1.8.dp else 1.2.dp,
                color = if (selectedReelMediaUri != null) PrivacyGreen else HeritageGold
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (selectedReelMediaUri != null) Icons.Default.CheckCircle else Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        tint = if (selectedReelMediaUri != null) PrivacyGreen else SaffronPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selectedReelMediaUri != null) "रील मीडिया चुना गया ✓ (बदलने हेतु टैप करें)" else "गैलरी से रील फोटो / वीडियो चुनें",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (selectedReelMediaUri != null) PrivacyGreen else RoyalMaroon
                        )
                        Text(
                            text = "चुना गया मीडिया Firebase Storage में अपलोड होकर रील्स फ़ीड में लाइव दिखेगा",
                            fontSize = 11.sp,
                            color = TextMutedBrown
                        )
                    }
                }
                if (selectedReelMediaUri != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        AsyncImage(
                            model = com.example.ui.components.toCoilImageModel(selectedReelMediaUri!!),
                            contentDescription = "रील मीडिया पूर्वावलोकन",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            color = Color.Black.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .clickable { selectedReelMediaUri = null }
                        ) {
                            Text(
                                text = "✕ हटाएं",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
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
                Text("रद्द करें")
            }

            Button(
                onClick = {
                    val cleanTitle = reelTitle.trim().ifBlank { "ओड राजपूत समाज गौरव रील" }
                    val cleanCaption = reelCaption.trim().ifBlank { "सती शिरोमणि माता जसमा ओडन एवं सूर्यवंशी क्षत्रिय गौरव। #MaaJasma #OadRajput" }
                    onSubmit(cleanTitle, cleanCaption, selectedAudioTrack, visualThemeId, useMaaJasmaPhoto, selectedReelMediaUri)
                },
                enabled = acceptedGuidelines,
                modifier = Modifier
                    .weight(1.5f)
                    .height(48.dp)
                    .testTag("publish_reel_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
            ) {
                Icon(Icons.Default.Movie, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("रील प्रकाशित करें", fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Form 2: 24h Temporary Story Creator
 */
@Composable
private fun _CreateStoryForm(
    currentUser: SamajMember,
    onSubmit: (
        title: String,
        subtitle: String,
        useMaaJasmaPhoto: Boolean,
        mediaUri: String?
    ) -> Unit,
    onCancel: () -> Unit
) {
    var storyTitle by remember { mutableStateOf("॥ जय सती शिरोमणि माता जसमा ओडन ॥") }
    var storySubtitle by remember { mutableStateOf("ओड राजपूत समाज परिवार की ओर से हार्दिक शुभकामनाएं!") }
    var useMaaJasmaPhoto by remember { mutableStateOf(false) }
    var selectedStoryMediaUri by remember { mutableStateOf<String?>(null) }

    val storyMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedStoryMediaUri = uri.toString()
            useMaaJasmaPhoto = false
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        OutlinedTextField(
            value = storyTitle,
            onValueChange = { storyTitle = it },
            label = { Text("स्टोरी शीर्षक (Story Headline)") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("story_title_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SaffronPrimary,
                unfocusedBorderColor = HeritageGold,
                focusedContainerColor = CardPureWhite,
                unfocusedContainerColor = CardPureWhite
            ),
            singleLine = true
        )

        OutlinedTextField(
            value = storySubtitle,
            onValueChange = { storySubtitle = it },
            label = { Text("संदेश / उप-शीर्षक (Story Message)") },
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .testTag("story_subtitle_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SaffronPrimary,
                unfocusedBorderColor = HeritageGold,
                focusedContainerColor = CardPureWhite,
                unfocusedContainerColor = CardPureWhite
            ),
            maxLines = 3
        )

        // Gallery Photo / Video Picker for Story
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    storyMediaPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                    )
                }
                .testTag("choose_story_gallery_media"),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (selectedStoryMediaUri != null) SoftGoldCream else CardPureWhite
            ),
            border = BorderStroke(
                width = if (selectedStoryMediaUri != null) 1.8.dp else 1.2.dp,
                color = if (selectedStoryMediaUri != null) PrivacyGreen else HeritageGold
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (selectedStoryMediaUri != null) Icons.Default.CheckCircle else Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        tint = if (selectedStoryMediaUri != null) PrivacyGreen else SaffronPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selectedStoryMediaUri != null) "स्टोरी फोटो / वीडियो चुना गया ✓" else "गैलरी से स्टोरी फोटो या वीडियो चुनें",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (selectedStoryMediaUri != null) PrivacyGreen else RoyalMaroon
                        )
                        Text(
                            text = "असली फोटो/वीडियो स्टोरी व्यूअर में साफ़ दिखाई देगा",
                            fontSize = 11.sp,
                            color = TextMutedBrown
                        )
                    }
                }
                if (selectedStoryMediaUri != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        AsyncImage(
                            model = com.example.ui.components.toCoilImageModel(selectedStoryMediaUri!!),
                            contentDescription = "स्टोरी पूर्वावलोकन",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            color = Color.Black.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .clickable { selectedStoryMediaUri = null }
                        ) {
                            Text(
                                text = "✕ हटाएं",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CardPureWhite)
                .border(1.dp, HeritageGold, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "माता जसमा मंदिर पावन फोटो संलग्न करें",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = RoyalMaroon
                )
                Text(
                    text = "स्टोरी में कुलदेवी का भव्य विग्रह प्रदर्शित होगा",
                    fontSize = 11.5.sp,
                    color = TextMutedBrown
                )
            }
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

        Spacer(modifier = Modifier.height(4.dp))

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
                    val cleanTitle = storyTitle.trim().ifBlank { "॥ जय सती शिरोमणि माता जसमा ओडन ॥" }
                    val cleanSub = storySubtitle.trim().ifBlank { "ओड राजपूत समाज की २४-घंटे की लाइव स्टोरी।" }
                    onSubmit(cleanTitle, cleanSub, useMaaJasmaPhoto, selectedStoryMediaUri)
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
 * Form 3: 🔴 लाइव शुरू करें (Go Live Setup Form)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun _CreateGoLiveForm(
    currentUser: SamajMember,
    onStartLive: (streamTitle: String, streamTopic: String, useMaaJasmaPhoto: Boolean) -> Unit,
    onCancel: () -> Unit
) {
    var streamTitle by remember {
        mutableStateOf("॥ जय माता जसमा ओडन — समाज लाइव संवाद व महाआरती ॥")
    }
    var selectedTopic by remember {
        mutableStateOf("🚩 कुलदेवी महाआरती व दर्शन")
    }
    var useMaaJasmaBackground by remember { mutableStateOf(true) }
    var acceptedGuidelines by remember { mutableStateOf(true) }

    val topics = listOf(
        "🚩 कुलदेवी महाआरती व दर्शन",
        "🤝 समाज महासभा संवाद",
        "⚔️ सूर्यवंश गौरव चर्चा",
        "🎓 युवा मार्गदर्शन लाइव"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live Host Preview Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.8.dp, Color(0xFFC62828)),
            colors = CardDefaults.cardColors(containerColor = DeepMaroon)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF4A0E0E), DeepMaroon, RoyalMaroon)
                        )
                    )
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color(0xFFD32F2F),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, BrightGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Videocam,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "🔴 LIVE STUDIO PREVIEW",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Text(
                            text = "होस्ट: ${currentUser.fullName}",
                            color = BrightGold,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = streamTitle.ifBlank { "॥ जय माता जसमा ओडन — समाज लाइव संवाद ॥" },
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    )

                    Text(
                        text = "विषय: $selectedTopic • रीयल-टाइम हिंदी कमेंट्स व हार्ट रिएक्शन सक्रिय",
                        color = SoftGoldCream,
                        fontSize = 11.5.sp
                    )
                }
            }
        }

        OutlinedTextField(
            value = streamTitle,
            onValueChange = { streamTitle = it },
            label = { Text("लाइव स्ट्रीम शीर्षक (Live Stream Title) *") },
            placeholder = { Text("उदा. पाटण धाम महाआरती व समाज संवाद") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("go_live_title_input"),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFC62828),
                unfocusedBorderColor = HeritageGold,
                focusedContainerColor = CardPureWhite,
                unfocusedContainerColor = CardPureWhite
            )
        )

        Text(
            text = "लाइव प्रसारण श्रेणी चुनें (Select Live Category):",
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            color = RoyalMaroon
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            topics.forEach { topic ->
                val isSelected = selectedTopic == topic
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedTopic = topic },
                    label = {
                        Text(
                            text = topic,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFC62828),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CardPureWhite)
                .border(1.dp, HeritageGold, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "माता जसमा / राजपूती बैकग्राउंड व्यूफाइंडर",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = RoyalMaroon
                )
                Text(
                    text = "कैमरा व्यूफाइंडर के साथ पावन मंदिर व केसरिया फ्रेम दिखाएं",
                    fontSize = 11.5.sp,
                    color = TextMutedBrown
                )
            }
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
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("रद्द करें")
            }

            Button(
                onClick = {
                    val cleanTitle = streamTitle.trim().ifBlank {
                        "॥ जय माता जसमा ओडन — समाज लाइव संवाद व महाआरती ॥"
                    }
                    onStartLive(cleanTitle, selectedTopic, useMaaJasmaBackground)
                },
                enabled = acceptedGuidelines,
                modifier = Modifier
                    .weight(1.7f)
                    .height(50.dp)
                    .testTag("start_go_live_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
            ) {
                Icon(Icons.Default.LiveTv, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("🔴 लाइव शुरू करें (Go Live)", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

private data class LiveCommentItem(
    val id: Int,
    val authorHindi: String,
    val districtHindi: String,
    val messageHindi: String
)

private data class FloatingHeartParticle(
    val id: Long,
    val emoji: String,
    val horizontalOffsetDp: Int
)

/**
 * Full-Screen Host / Community Live Streaming Simulator:
 * - Full-screen camera viewfinder overlay with Maa Jasma / Rajputi background (`R.drawable.img_maa_jasma_shrine`)
 * - Top header with blinking "🔴 LIVE" pill badge, live viewer counter ("156 जुड़े हैं"), and "एंड लाइव (End Live)" button
 * - Bottom overlay with floating real-time Hindi comments ("जय माता जसमा", "जय एकलिंग जी") and animated heart reactions
 */
@Composable
fun SamajLiveStreamRoomDialog(
    hostMember: SamajMember,
    streamTitle: String,
    streamTopic: String,
    useMaaJasmaBackground: Boolean = true,
    initialViewerCount: Int = 156,
    onViewerCountChanged: (Int) -> Unit = {},
    onEndLive: () -> Unit
) {
    BackHandler { onEndLive() }

    var viewerCount by remember { mutableIntStateOf(initialViewerCount) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var totalHeartsCount by remember { mutableIntStateOf(428) }
    var commentInput by remember { mutableStateOf("") }

    val liveComments = remember {
        mutableStateListOf(
            LiveCommentItem(1, "ठाकुर विक्रम सिंह ओड", "चित्तौड़गढ़", "जय माता जसमा 🙏 कुलदेवी की सदा जय हो!"),
            LiveCommentItem(2, "इंजी. महेन्द्र सिंह राठौड़", "पाटण (गुजरात)", "जय एकलिंग जी 🚩 हर हर महादेव!"),
            LiveCommentItem(3, "डॉ. कविता ओड राजपूत", "जयपुर", "सूर्यवंश-रघुवंश ओड राजपूत समाज की एकता अमर रहे 🙏"),
            LiveCommentItem(4, "कैप्टन भंवर सिंह सोलंकी", "जोधपुर", "जय माता जसमा! बहुत सुंदर सीधा प्रसारण 🚩"),
            LiveCommentItem(5, "ठाकुर देवेन्द्र सिंह चौहान", "रोहतक", "जय श्री राम! समाज के सभी भाइयों को सादर प्रणाम 🙏")
        )
    }

    val incomingAutoComments = remember {
        listOf(
            Triple("रविन्द्र सिंह पंवार", "उदयपुर", "जय माता जसमा 🙏 पाटण धाम की जय!"),
            Triple("किरण कंवर भाटी", "बीकानेर", "जय एकलिंग जी 🚩 समाज गौरव अमर रहे!"),
            Triple("अर्जुन सिंह गहलोत", "अहमदाबाद", "जय सूर्यवंशी ओड राजपूत समाज ❤️🙏"),
            Triple("सुरेन्द्र सिंह तंवर", "हिसार", "माता जसमा ओडन का आशीर्वाद सब पर बना रहे 🚩"),
            Triple("भानुप्रताप सिंह सिसोदिया", "भीलवाड़ा", "जय माता जसमा! जय राजपूताना 🚩")
        )
    }

    val floatingHearts = remember {
        mutableStateListOf(
            FloatingHeartParticle(1L, "❤️", -18),
            FloatingHeartParticle(2L, "🙏", 12),
            FloatingHeartParticle(3L, "🚩", -4)
        )
    }

    val commentsListState = rememberLazyListState()

    // Blinking animation for "🔴 LIVE" pill badge
    val infiniteTransition = rememberInfiniteTransition(label = "live_stream_pulse")
    val liveDotAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_dot_alpha"
    )
    val floatingHeartOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -36f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heart_float_offset"
    )

    // Periodically simulate incoming Hindi community comments, viewer count updates, and timer
    LaunchedEffect(Unit) {
        var autoIdx = 0
        while (true) {
            delay(2500L)
            elapsedSeconds += 2
            val delta = listOf(1, 2, 3, -1, 2, 4).random()
            viewerCount = (viewerCount + delta).coerceAtLeast(142)
            onViewerCountChanged(viewerCount)

            val (author, dist, msg) = incomingAutoComments[autoIdx % incomingAutoComments.size]
            autoIdx++
            liveComments.add(
                LiveCommentItem(
                    id = liveComments.size + 1,
                    authorHindi = author,
                    districtHindi = dist,
                    messageHindi = msg
                )
            )
            totalHeartsCount += (2..6).random()
            if (liveComments.isNotEmpty()) {
                commentsListState.animateScrollToItem(liveComments.size - 1)
            }
        }
    }

    val formattedTimer = remember(elapsedSeconds) {
        val mins = elapsedSeconds / 60
        val secs = elapsedSeconds % 60
        String.format("%02d:%02d", mins, secs)
    }

    Dialog(
        onDismissRequest = onEndLive,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF140505))
                .testTag("samaj_live_stream_room_dialog")
        ) {
            // 1. FULL-SCREEN CAMERA VIEWFINDER OVERLAY WITH MAA JASMA / RAJPUTI BACKGROUND
            if (useMaaJasmaBackground) {
                Image(
                    painter = painterResource(id = R.drawable.img_maa_jasma_shrine),
                    contentDescription = "Maa Jasma Live Viewfinder Background",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.55f)
                )
            }

            // Rich Royal Rajputi Camera Viewfinder Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.72f),
                                DeepMaroon.copy(alpha = 0.35f),
                                DeepSaffron.copy(alpha = 0.28f),
                                Color.Black.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            // Center Camera Viewfinder Reticle & Divine Portrait Crest
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MaaJasmaDivinePortraitFrame(
                    frameWidth = 148.dp,
                    frameHeight = 182.dp,
                    showCaptionBanner = true
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = Color.Black.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, BrightGold)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = streamTitle,
                            color = BrightGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$streamTopic • लाइव कैमरा स्ट्रीमिंग चालू है ($formattedTimer)",
                            color = SoftGoldCream,
                            fontSize = 11.5.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // 2. TOP HEADER: BLINKING "🔴 LIVE" PILL BADGE, LIVE VIEWER COUNTER ("156 जुड़े हैं"), AND "एंड लाइव (End Live)" BUTTON
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 14.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Host Avatar + Name Pill
                    Surface(
                        color = Color.Black.copy(alpha = 0.58f),
                        shape = RoundedCornerShape(26.dp),
                        border = BorderStroke(1.2.dp, HeritageGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RoyalMemberAvatar(
                                initials = hostMember.avatarInitials,
                                size = 34.dp,
                                avatarStyleId = hostMember.avatarStyleId
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = hostMember.fullName,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${hostMember.district}, ${hostMember.state}",
                                    color = BrightGold,
                                    fontSize = 10.5.sp
                                )
                            }
                        }
                    }

                    // Blinking "🔴 LIVE" Pill Badge + Viewer Counter ("156 जुड़े हैं")
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = Color(0xFFD32F2F),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.2.dp, BrightGold),
                            modifier = Modifier.testTag("live_stream_blinking_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .alpha(liveDotAlpha)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "🔴 LIVE",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp
                                )
                            }
                        }

                        Surface(
                            color = Color.Black.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, HeritageGold),
                            modifier = Modifier.testTag("live_stream_viewer_counter_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = BrightGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "$viewerCount जुड़े हैं",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Second Header Row: Stream Topic Pill + "एंड लाइव (End Live)" Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = DeepMaroon.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = "📡 सीधा प्रसारण • ❤️ $totalHeartsCount आशीर्वाद",
                            color = SoftGoldCream,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Button(
                        onClick = onEndLive,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB71C1C)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("end_live_stream_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "End Live",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "एंड लाइव (End Live)",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }

            // 3. BOTTOM OVERLAY: FLOATING REAL-TIME HINDI COMMENTS + ANIMATED HEART REACTIONS + COMMENT INPUT
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 14.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Scrolling Live Hindi Comments Feed
                    LazyColumn(
                        state = commentsListState,
                        modifier = Modifier
                            .weight(1f)
                            .height(190.dp)
                            .testTag("live_stream_comments_list"),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(liveComments, key = { it.id }) { comment ->
                            Surface(
                                color = Color.Black.copy(alpha = 0.58f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.8.dp, HeritageGold.copy(alpha = 0.55f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = comment.authorHindi,
                                            color = BrightGold,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.5.sp
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "• ${comment.districtHindi}",
                                            color = SoftGoldCream.copy(alpha = 0.85f),
                                            fontSize = 10.sp
                                        )
                                    }
                                    Text(
                                        text = comment.messageHindi,
                                        color = Color.White,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Floating Heart Reactions Column
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        floatingHearts.takeLast(4).forEachIndexed { idx, heart ->
                            Text(
                                text = heart.emoji,
                                fontSize = (20 + (idx * 2)).sp,
                                modifier = Modifier.offset(
                                    x = heart.horizontalOffsetDp.dp,
                                    y = (floatingHeartOffset * (0.6f + idx * 0.2f)).dp
                                )
                            )
                        }

                        // Quick Reaction Button (❤️ / 🙏 / 🚩)
                        Surface(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .clickable {
                                    totalHeartsCount += 1
                                    floatingHearts.add(
                                        FloatingHeartParticle(
                                            id = System.currentTimeMillis(),
                                            emoji = listOf("❤️", "🙏", "🚩", "✨").random(),
                                            horizontalOffsetDp = (-16..16).random()
                                        )
                                    )
                                }
                                .testTag("live_heart_reaction_button"),
                            color = Color(0xFFD32F2F),
                            shape = CircleShape,
                            border = BorderStroke(1.8.dp, BrightGold),
                            shadowElevation = 6.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "Send Heart Reaction",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Text(
                            text = "$totalHeartsCount",
                            color = BrightGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Quick Jai Maa Jasma / Jai Ekling Ji Reaction Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val quickBlessings = listOf(
                        "जय माता जसमा 🙏",
                        "जय एकलिंग जी 🚩",
                        "जय सूर्यवंश राजपूत समाज ⚔️",
                        "पाटण धाम की जय हो ✨"
                    )
                    quickBlessings.forEachIndexed { idx, blessing ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    liveComments.add(
                                        LiveCommentItem(
                                            id = liveComments.size + 1,
                                            authorHindi = hostMember.fullName,
                                            districtHindi = hostMember.district,
                                            messageHindi = blessing
                                        )
                                    )
                                    totalHeartsCount += 2
                                }
                                .testTag("live_quick_blessing_chip_$idx"),
                            color = Color.Black.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, BrightGold)
                        ) {
                            Text(
                                text = blessing,
                                color = SoftGoldCream,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Live Comment Composer Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = commentInput,
                        onValueChange = { commentInput = it },
                        placeholder = {
                            Text(
                                text = "लाइव कमेंट लिखें (जय माता जसमा / जय एकलिंग जी)...",
                                color = SoftGoldCream.copy(alpha = 0.75f),
                                fontSize = 12.sp
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("live_stream_comment_input"),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrightGold,
                            unfocusedBorderColor = HeritageGold,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color.Black.copy(alpha = 0.65f),
                            unfocusedContainerColor = Color.Black.copy(alpha = 0.55f)
                        )
                    )

                    Button(
                        onClick = {
                            val cleanMsg = commentInput.trim().ifBlank { "जय माता जसमा 🙏 जय एकलिंग जी 🚩" }
                            liveComments.add(
                                LiveCommentItem(
                                    id = liveComments.size + 1,
                                    authorHindi = hostMember.fullName,
                                    districtHindi = hostMember.district,
                                    messageHindi = cleanMsg
                                )
                            )
                            commentInput = ""
                            totalHeartsCount += 1
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("send_live_comment_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send Live Comment",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

