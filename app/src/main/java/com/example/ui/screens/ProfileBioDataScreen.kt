package com.example.ui.screens

import com.example.ui.components.*


import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.AreaType
import com.example.model.BloodGroup
import com.example.model.GenderChangeRequest
import com.example.model.GenderChangeRequestStatus
import com.example.model.LgdLocationRegistry
import com.example.model.MemberGender
import com.example.model.ProfessionalPageHelper
import com.example.model.SamajMember
import com.example.model.WorkType
import com.example.ui.components.AccountDeletionAndPrivacyComplianceCard
import com.example.ui.components.BlueTickVerifiedBadge
import com.example.ui.components.FullScreenProfileImageDialog
import com.example.ui.components.KeystoreFingerprintDialog
import com.example.ui.components.MemberVerificationBadge
import com.example.ui.components.PrivacyPolicyAndTermsDialog
import com.example.ui.components.ProfileImageViewerPayload
import com.example.ui.components.RoyalMemberAvatar
import com.example.ui.components.RoyalSectionCard
import com.example.ui.components.SuperAdminVerifiedBadge
import com.example.ui.components.openProfileImageViewer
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

private const val MANUAL_ENTRY_KEY = "___MANUAL_TYPE___"

@Composable
fun ProfileBioDataScreen(
    uiState: SamajUiState,
    onSetEditingMode: (Boolean) -> Unit,
    onUpdateProfilePhoto: (styleId: Int, label: String) -> Unit,
    onToggleProfileFollow: () -> Unit,
    onSaveProfile: (
        fullName: String,
        gotra: String,
        age: Int,
        education: String,
        areaType: AreaType,
        state: String,
        district: String,
        tehsilOrCity: String,
        villageOrWard: String,
        workType: WorkType,
        designation: String,
        workLocation: String,
        allowDirectCall: Boolean,
        allowWhatsApp: Boolean,
        avatarStyleId: Int,
        photoStatusLabel: String?,
        phoneNumber: String,
        gender: MemberGender
    ) -> Unit,
    onOpenReferralSheet: () -> Unit,
    onPreviewOtpLoginScreen: () -> Unit,
    onSelectProfileTab: (Int) -> Unit = {},
    onOpenCreateContentSheet: () -> Unit = {},
    onTogglePostLike: (String) -> Unit = {},
    onAddPostComment: (String, String) -> Unit = { _, _ -> },
    onToggleReelLike: (String) -> Unit = {},
    onAddReelComment: (String, String) -> Unit = { _, _ -> },
    onEditPost: (postId: String, title: String, subtitle: String, caption: String, newMediaUri: String?) -> Unit = { _, _, _, _, _ -> },
    onDeletePost: (String) -> Unit = {},
    onEditReel: (reelId: String, title: String, caption: String, audioTrack: String, newMediaUri: String?) -> Unit = { _, _, _, _, _ -> },
    onDeleteReel: (String) -> Unit = {},
    onSharePost: () -> Unit = {},
    onToggleDigitalIdOrientation: () -> Unit = {},
    onSetShowDigitalIdModal: (Boolean) -> Unit = {},
    onUpdateBloodDonorStatus: (BloodGroup, Boolean, Boolean) -> Unit = { _, _, _ -> },
    onSubmitGenderChangeRequest: (requestedGender: MemberGender, reason: String) -> Unit = { _, _ -> },
    onOpenBlueTickSubscription: () -> Unit = {},
    onTogglePublishAsProfessionalPage: (Boolean) -> Unit = {},
    onDeleteAccountAndData: () -> Unit = {}
) {
    // 0: मेरी पोस्ट्स व रील्स (Instagram 3-Column Grid ONLY), 1: डिजिटल बायो-डाटा कार्ड (Card ONLY), 2: प्रोफाइल एडिट (Village/District Form ONLY)
    val activeProfileTab = if (uiState.isEditingProfile) 2 else uiState.selectedProfileTab
    var showDigitalIdCardModal by remember { mutableStateOf(false) }
    var showPrivacyPolicyModal by remember { mutableStateOf(false) }
    var fullScreenProfileImage by remember { mutableStateOf<ProfileImageViewerPayload?>(null) }
    val profileContext = LocalContext.current

    fullScreenProfileImage?.let { viewer ->
        FullScreenProfileImageDialog(
            imageUrl = viewer.imageUrl,
            userName = viewer.userName,
            onDismiss = { fullScreenProfileImage = null }
        )
    }

    if (showPrivacyPolicyModal) {
        PrivacyPolicyAndTermsDialog(
            onDismiss = { showPrivacyPolicyModal = false }
        )
    }

    if (showDigitalIdCardModal || uiState.showDigitalIdModalInProfile) {
        val currentUserBloodGroup = uiState.currentUserBloodGroup.label
        VerifiedDigitalIdCardModalDialog(
            member = uiState.currentUser,
            bloodGroupLabel = currentUserBloodGroup,
            meta = uiState.digitalIdCardMeta,
            isHorizontal = uiState.isDigitalIdHorizontal,
            onToggleOrientation = onToggleDigitalIdOrientation,
            onDismiss = {
                showDigitalIdCardModal = false
                onSetShowDigitalIdModal(false)
            }
        )
    }

    // Profile ke har tab mein ek hi LazyColumn use kiya gaya hai taaki header aur niche ka content saath scroll kare (koi nested scroll block nahi)
    val renderProfileTopHeaderCard: @Composable () -> Unit = {
        _ProfileTopDashboardHeaderCard(
            uiState = uiState,
            activeProfileTab = activeProfileTab,
            onTogglePublishAsProfessionalPage = onTogglePublishAsProfessionalPage,
            onToggleProfileFollow = onToggleProfileFollow,
            onSelectProfileTab = onSelectProfileTab,
            onSetEditingMode = onSetEditingMode,
            onOpenAvatarViewer = { avatarUrl, displayName ->
                openProfileImageViewer(
                    context = profileContext,
                    imageUrl = avatarUrl,
                    userName = displayName
                ) { fullScreenProfileImage = it }
            }
        )
    }

    when (activeProfileTab) {
        2 -> {
            // MODE 2: PROFILE & VILLAGE/DISTRICT LOCATION EDITOR FORM (Single LazyColumn)
            _ProfileSetupEditorForm(
                headerContent = renderProfileTopHeaderCard,
                currentUser = uiState.currentUser,
                myGenderChangeRequests = uiState.myGenderChangeRequests,
                statusMessage = uiState.statusBannerMessage,
                onUpdateProfilePhoto = onUpdateProfilePhoto,
                onCancel = {
                    onSelectProfileTab(0)
                    onSetEditingMode(false)
                },
                onSaveProfile = onSaveProfile,
                onSubmitGenderChangeRequest = onSubmitGenderChangeRequest,
                onOpenPrivacyPolicy = { showPrivacyPolicyModal = true },
                onDeleteAccountAndData = onDeleteAccountAndData
            )
        }
        1 -> {
            // MODE 1: DIGITAL BIO-DATA CARD (Single LazyColumn)
            _DigitalBioDataView(
                headerContent = renderProfileTopHeaderCard,
                user = uiState.currentUser,
                myGenderChangeRequests = uiState.myGenderChangeRequests,
                isSuperAdmin = uiState.isCurrentUserVerifiedSuperAdmin,
                bloodGroup = uiState.currentUserBloodGroup,
                isActiveBloodDonor = uiState.isCurrentUserActiveDonor,
                allowBloodCall = uiState.currentUserAllowBloodCall,
                statusMessage = uiState.statusBannerMessage,
                onUpdateBloodDonorStatus = onUpdateBloodDonorStatus,
                onSubmitGenderChangeRequest = onSubmitGenderChangeRequest,
                onEditProfile = {
                    onSelectProfileTab(2)
                    onSetEditingMode(true)
                },
                onOpenDigitalIdCard = { showDigitalIdCardModal = true },
                onOpenReferralSheet = onOpenReferralSheet,
                onPreviewOtpLoginScreen = onPreviewOtpLoginScreen,
                onOpenPrivacyPolicy = { showPrivacyPolicyModal = true },
                onDeleteAccountAndData = onDeleteAccountAndData,
                onViewProfileImage = {
                    openProfileImageViewer(
                        context = profileContext,
                        imageUrl = uiState.currentUser.photoStatusLabel,
                        userName = uiState.currentUser.fullName
                    ) { fullScreenProfileImage = it }
                }
            )
        }
        else -> {
            // MODE 0: Ek hi unified LazyColumn jisme compact top switcher, bio actions, blood donor card aur Posts/Reels grid saath scroll hote hain
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(IvoryBackground)
                    .testTag("instagram_profile_content_list"),
                contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "profile_top_header") {
                    Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                        renderProfileTopHeaderCard()
                    }
                }

                // Bio Summary & Quick Action Bar
                item(key = "profile_bio_actions_section") {
                    Surface(
                        color = CardPureWhite,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (uiState.currentUser.designation.isNotBlank()) {
                                        "${uiState.currentUser.fullName} • ${uiState.currentUser.designation}"
                                    } else {
                                        uiState.currentUser.fullName
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    color = RoyalMaroon,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                MemberVerificationBadge(
                                    isSuperAdmin = uiState.isCurrentUserVerifiedSuperAdmin,
                                    hasBlueTick = uiState.currentUser.isBlueTickActive(),
                                    iconSize = 13.dp,
                                    superAdminTestTag = "profile_bio_super_admin_badge",
                                    blueTickTestTag = "profile_bio_blue_tick_badge"
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "🚩 ओड राजपूत समाज | कुलदेवी सती शिरोमणि माता जसमा ओडन",
                                fontSize = 11.5.sp,
                                color = DeepSaffron,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Bio Actions Row (48.dp min touch target ke saath)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onOpenCreateContentSheet,
                                    modifier = Modifier
                                        .weight(1.25f)
                                        .heightIn(min = 48.dp)
                                        .testTag("profile_create_content_button"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "नया पोस्ट / रील",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        onSelectProfileTab(1)
                                        onSetEditingMode(false)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.2.dp, HeritageGold),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "बायो-डाटा",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RoyalMaroon,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        onSelectProfileTab(2)
                                        onSetEditingMode(true)
                                    },
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.2.dp, SaffronPrimary),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp), tint = DeepSaffron)
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "एडिट",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepSaffron,
                                        maxLines = 1
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Verified Digital Samaj ID Card Button
                            Button(
                                onClick = { showDigitalIdCardModal = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("view_samaj_id_card_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalMaroon,
                                    contentColor = BrightGold
                                ),
                                border = BorderStroke(1.5.dp, BrightGold),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "🪪 डिजिटल पहचान पत्र देखें / डाउनलोड करें (View Samaj ID Card)",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BrightGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            val isBlueTickActive = uiState.currentUser.isBlueTickActive()
                            OutlinedButton(
                                onClick = onOpenBlueTickSubscription,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_blue_tick_subscription_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isBlueTickActive) Color(0xFFEAF6FF) else CardPureWhite,
                                    contentColor = Color(0xFF1565C0)
                                ),
                                border = BorderStroke(1.2.dp, Color(0xFF1D9BF0)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                BlueTickVerifiedBadge(iconSize = 14.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBlueTickActive) {
                                        val rem = uiState.currentUser.blueTickRemainingDays()
                                        "✓ ब्लू टिक सक्रिय (${uiState.currentUser.blueTickPlanName.ifBlank { "Verified" }} • $rem दिन शेष)"
                                    } else {
                                        "✓ ब्लू टिक बैज प्राप्त करें (1 माह / 6 माह / 1 वर्ष प्लान)"
                                    },
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0D47A1),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Bio actions se alag spaced Blood Donor Card (clean gap aur padding ke saath)
                item(key = "profile_blood_donor_section") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                    ) {
                        _ActiveBloodDonorRegistrationCard(
                            bloodGroup = uiState.currentUserBloodGroup,
                            isActiveDonor = uiState.isCurrentUserActiveDonor,
                            allowBloodCall = uiState.currentUserAllowBloodCall,
                            userLocationLabel = "${uiState.currentUser.tehsilOrCity}, ${uiState.currentUser.district} (${uiState.currentUser.state})",
                            onUpdateBloodDonorStatus = onUpdateBloodDonorStatus
                        )
                    }
                }

                // Instagram Profile Content Grid (3-column square posts, vertical reels, and saved items — no nested scroll)
                item(key = "profile_media_grid_section") {
                    if (uiState.isLoadingProfile) {
                        com.example.ui.components.SamajLoadingIndicator(
                            messageHindi = "प्रोफाइल जानकारी लोड हो रही है...",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    } else {
                        InstagramProfileContentGrid(
                            currentUser = uiState.currentUser,
                            activeUserUid = uiState.firebaseAuthUid ?: uiState.currentUser.uid,
                            isAdmin = uiState.isCurrentUserVerifiedSuperAdmin,
                            verifiedSuperAdminUid = uiState.verifiedSuperAdminUid,
                            blueTickMemberIds = uiState.activeBlueTickMemberUids,
                            userPosts = uiState.currentUserPosts,
                            userReels = uiState.currentUserReels,
                            savedPosts = uiState.savedPosts,
                            onTogglePostLike = onTogglePostLike,
                            onAddPostComment = onAddPostComment,
                            onToggleReelLike = onToggleReelLike,
                            onAddReelComment = onAddReelComment,
                            onEditPost = onEditPost,
                            onDeletePost = onDeletePost,
                            onEditReel = onEditReel,
                            onDeleteReel = onDeleteReel,
                            onOpenCreateContent = onOpenCreateContentSheet,
                            onSharePost = onSharePost
                        )
                    }
                }

                // Google Play Data Safety: Privacy Policy & Account/Data Deletion Card
                item(key = "profile_privacy_compliance_card") {
                    AccountDeletionAndPrivacyComplianceCard(
                        onOpenPrivacyPolicyDialog = { showPrivacyPolicyModal = true },
                        onConfirmDeleteAccountAndData = onDeleteAccountAndData,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun _ProfileTopDashboardHeaderCard(
    uiState: SamajUiState,
    activeProfileTab: Int,
    onTogglePublishAsProfessionalPage: (Boolean) -> Unit,
    onToggleProfileFollow: () -> Unit,
    onSelectProfileTab: (Int) -> Unit,
    onSetEditingMode: (Boolean) -> Unit,
    onOpenAvatarViewer: (avatarUrl: String?, displayName: String) -> Unit
) {
    val activeProPage = if (uiState.publishAsProfessionalPage) uiState.myProfessionalPage else null
    val isProHeaderActive = activeProPage != null
    val proContentCount = remember(uiState.posts, uiState.reels, activeProPage?.normalizedHandle) {
        val handle = activeProPage?.normalizedHandle.orEmpty()
        if (handle.isBlank()) 0
        else {
            uiState.posts.count { ProfessionalPageHelper.matchesPostHandle(it, handle) } +
                uiState.reels.count { ProfessionalPageHelper.matchesReelHandle(it, handle) }
        }
    }
    val headerDisplayName = if (isProHeaderActive) {
        activeProPage!!.pageTitle.ifBlank { activeProPage.displayAtHandle }
    } else {
        uiState.currentUser.fullName
    }
    val headerSubline = if (isProHeaderActive) {
        "${activeProPage!!.displayAtHandle} • ${activeProPage.pageCategory}".trim(' ', '•')
    } else {
        "${uiState.currentUser.district}, ${uiState.currentUser.state}".trim(',', ' ')
    }
    val headerAvatarUrl = if (isProHeaderActive) {
        activeProPage!!.pageAvatarUrl.takeIf { it.isNotBlank() }
    } else {
        uiState.currentUser.photoStatusLabel
    }
    val headerInitials = if (isProHeaderActive) {
        headerDisplayName.firstOrNull()?.uppercaseChar()?.toString() ?: "P"
    } else {
        uiState.currentUser.avatarInitials
    }

    Surface(
        color = CardPureWhite,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Compact Personal <-> Pro (@handle) switcher
            AccountIdentitySwitcherCard(
                personalUser = uiState.currentUser,
                professionalPage = uiState.myProfessionalPage,
                isProfessionalSelected = isProHeaderActive,
                onSelectProfessional = onTogglePublishAsProfessionalPage,
                compact = true,
                testTagPrefix = "profile_switcher"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onOpenAvatarViewer(headerAvatarUrl, headerDisplayName) }
                            .testTag("profile_header_avatar_button")
                    ) {
                        RoyalMemberAvatar(
                            initials = headerInitials,
                            size = 46.dp,
                            isVerified = !isProHeaderActive && uiState.currentUser.isVerifiedMember,
                            avatarStyleId = uiState.currentUser.avatarStyleId,
                            photoUrl = headerAvatarUrl
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = headerDisplayName,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = RoyalMaroon,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (!isProHeaderActive) {
                                MemberVerificationBadge(
                                    isSuperAdmin = uiState.isCurrentUserVerifiedSuperAdmin,
                                    hasBlueTick = uiState.currentUser.isBlueTickActive(),
                                    iconSize = 14.dp,
                                    superAdminTestTag = "profile_header_super_admin_badge",
                                    blueTickTestTag = "profile_header_blue_tick_badge"
                                )
                            }
                        }
                        Text(
                            text = headerSubline,
                            fontSize = 11.sp,
                            color = if (isProHeaderActive) DeepSaffron else TextMutedBrown,
                            fontWeight = if (isProHeaderActive) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        DynamicFollowButton(
                            isFollowing = uiState.isFollowingProfileSelfDemo,
                            onClick = onToggleProfileFollow,
                            compact = true,
                            testTag = "profile_header_follow_button"
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(SoftGoldCream.copy(alpha = 0.7f))
                        .border(1.dp, HeritageGold, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    _ProfileStatMetric(
                        count = "${if (isProHeaderActive) proContentCount else uiState.userTotalContentCount}",
                        label = "पोस्ट/रील्स",
                        tag = "profile_posts_count"
                    )
                    _ProfileStatMetric(
                        count = "${uiState.followersCount}",
                        label = "फॉलोअर्स",
                        tag = "profile_followers_count"
                    )
                    _ProfileStatMetric(
                        count = "${uiState.followingCount}",
                        label = "फॉलोइंग",
                        tag = "profile_following_count"
                    )
                }
            }

            // 3-Mode Switcher Bar (48.dp touch target ke saath)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SoftGoldCream)
                    .border(1.3.dp, HeritageGold, RoundedCornerShape(12.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val modeTabs = listOf(
                    Triple(0, "📸 पोस्ट्स व रील्स", "mode_posts_grid_tab"),
                    Triple(1, "👑 बायो-डाटा कार्ड", "mode_biodata_card_tab"),
                    Triple(2, "✏️ प्रोफाइल एडिट", "mode_profile_setup_tab")
                )

                modeTabs.forEach { (modeIdx, label, tag) ->
                    val isSelected = activeProfileTab == modeIdx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (isSelected) SaffronPrimary else Color.Transparent)
                            .clickable {
                                onSelectProfileTab(modeIdx)
                                onSetEditingMode(modeIdx == 2)
                            }
                            .padding(horizontal = 4.dp, vertical = 8.dp)
                            .testTag(tag),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) Color.White else RoyalMaroon,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun _ProfileStatMetric(
    count: String,
    label: String,
    tag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.testTag(tag)
    ) {
        Text(
            text = count,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            color = RoyalMaroon,
            maxLines = 1
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = DeepSaffron,
            maxLines = 1
        )
    }
}

/**
 * Interactive Profile & Bio-Data Setup Screen with:
 * 1. Professional Profile Picture Upload Section ("फोटो अपलोड करें") + Mock/System Picker
 * 2. Full Name & Personal Details
 * 3. Rural/Urban Dynamic Location System with BOTH Dropdowns AND "अन्य / खुद टाइप करें" Manual Typing
 * 4. Complete Professional Details (Govt/Private/Business/Student + Post + Workplace)
 */
@Composable
private fun _ProfileSetupEditorForm(
    headerContent: @Composable () -> Unit = {},
    currentUser: SamajMember,
    myGenderChangeRequests: List<GenderChangeRequest> = emptyList(),
    statusMessage: String?,
    onUpdateProfilePhoto: (styleId: Int, label: String) -> Unit,
    onCancel: () -> Unit,
    onSaveProfile: (
        fullName: String,
        gotra: String,
        age: Int,
        education: String,
        areaType: AreaType,
        state: String,
        district: String,
        tehsilOrCity: String,
        villageOrWard: String,
        workType: WorkType,
        designation: String,
        workLocation: String,
        allowDirectCall: Boolean,
        allowWhatsApp: Boolean,
        avatarStyleId: Int,
        photoStatusLabel: String?,
        phoneNumber: String,
        gender: MemberGender
    ) -> Unit,
    onSubmitGenderChangeRequest: (requestedGender: MemberGender, reason: String) -> Unit = { _, _ -> },
    onOpenPrivacyPolicy: () -> Unit = {},
    onDeleteAccountAndData: () -> Unit = {}
) {
    val feedbackState = rememberActionFeedbackState()
    ActionFeedbackHandler(
        successMessage = feedbackState.successMessage,
        errorMessage = feedbackState.errorMessage
    )
    BackHandler { onCancel() }

    var avatarStyleId by remember(currentUser.avatarStyleId) {
        mutableIntStateOf(currentUser.avatarStyleId)
    }
    var photoStatusLabel by remember(currentUser.photoStatusLabel) {
        mutableStateOf(currentUser.photoStatusLabel)
    }
    var showPhotoPickerModal by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker launcher
    val systemPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            avatarStyleId = 4
            val uriString = uri.toString()
            photoStatusLabel = uriString
            onUpdateProfilePhoto(4, uriString)
        }
    }

    // Personal Details State
    var fullName by remember { mutableStateOf(currentUser.fullName) }
    var gotra by remember { mutableStateOf(currentUser.gotraOrLineage) }
    var education by remember { mutableStateOf(currentUser.education) }
    var phoneInput by remember(currentUser.publicPhoneIfAllowed) {
        mutableStateOf(currentUser.publicPhoneIfAllowed.trim())
    }
    var ageText by remember(currentUser.age) {
        mutableStateOf(if (currentUser.age > 0) currentUser.age.toString() else "")
    }
    var ageError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var selectedGender by remember(currentUser.gender) {
        mutableStateOf(currentUser.gender)
    }
    var genderError by remember { mutableStateOf<String?>(null) }
    var showGenderChangeRequestDialog by remember { mutableStateOf(false) }
    val isGenderLocked = currentUser.isGenderLocked
    val pendingGenderRequest = myGenderChangeRequests.firstOrNull { it.status == GenderChangeRequestStatus.PENDING }
    val latestGenderRequest = myGenderChangeRequests.firstOrNull()

    if (showGenderChangeRequestDialog && isGenderLocked) {
        _GenderChangeRequestDialog(
            currentGender = currentUser.gender,
            onDismiss = { showGenderChangeRequestDialog = false },
            onSubmit = { requestedGender, reason ->
                onSubmitGenderChangeRequest(requestedGender, reason)
                showGenderChangeRequestDialog = false
            }
        )
    }

    // Dynamic Rural / Urban Location State (LGD Cascading + Manual Typing Fallback)
    var areaType by remember { mutableStateOf(currentUser.areaType) }
    var selectedState by remember { mutableStateOf(currentUser.state) }
    var selectedDistrict by remember { mutableStateOf(currentUser.district) }
    var selectedTehsilOrCity by remember { mutableStateOf(currentUser.tehsilOrCity) }
    var selectedVillageOrWard by remember { mutableStateOf(currentUser.villageOrWard) }

    // Lookup available LGD dropdown lists based on current cascading State -> District -> Block/City
    val statesList = LgdLocationRegistry.getStates()
    val districtsList = LgdLocationRegistry.getDistricts(selectedState)
    val ruralBlocksList = LgdLocationRegistry.getRuralBlocks(selectedState, selectedDistrict)
    val ruralVillagesList = LgdLocationRegistry.getRuralVillages(selectedState, selectedDistrict, selectedTehsilOrCity)
    val urbanCitiesList = LgdLocationRegistry.getUrbanCities(selectedState, selectedDistrict)
    val urbanWardsPresetList = LgdLocationRegistry.getUrbanWards(selectedState, selectedDistrict, selectedTehsilOrCity)

    // Explicit manual-typing mode flags for each level of the hierarchy
    var isStateManual by remember {
        mutableStateOf(selectedState.isNotBlank() && selectedState !in statesList)
    }
    var isDistrictManual by remember {
        mutableStateOf(districtsList.isEmpty() || (selectedDistrict.isNotBlank() && selectedDistrict !in districtsList))
    }
    var isTehsilManual by remember {
        val activeList = if (areaType == AreaType.RURAL) ruralBlocksList else urbanCitiesList
        mutableStateOf(activeList.isEmpty() || (selectedTehsilOrCity.isNotBlank() && selectedTehsilOrCity !in activeList))
    }
    var isVillageManual by remember {
        val activeList = if (areaType == AreaType.RURAL) ruralVillagesList else urbanWardsPresetList
        mutableStateOf(activeList.isEmpty() || (selectedVillageOrWard.isNotBlank() && selectedVillageOrWard !in activeList))
    }

    // Professional Details State
    var workType by remember { mutableStateOf(currentUser.workType) }
    var designation by remember { mutableStateOf(currentUser.designation) }
    var workLocation by remember { mutableStateOf(currentUser.workLocation) }

    // Privacy Settings State
    var allowDirectCall by remember { mutableStateOf(currentUser.allowDirectCall) }
    var allowWhatsApp by remember { mutableStateOf(currentUser.allowWhatsApp) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryBackground)
            .imePadding()
            .testTag("profile_setup_form_list"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "profile_top_header") {
            headerContent()
        }
        if (statusMessage != null) {
            item {
                Surface(
                    color = PrivacyGreenTint,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, PrivacyGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = PrivacyGreen
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = statusMessage,
                            color = PrivacyGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // =====================================================================
        // 1. PROFILE PICTURE UPLOAD & PERSONAL DETAILS SECTION
        // =====================================================================
        item {
            RoyalSectionCard(
                title = "1. प्रोफाइल फोटो एवं व्यक्तिगत जानकारी",
                subtitle = "अपनी फोटो अपलोड करें और पूरा नाम दर्ज करें",
                icon = Icons.Default.PhotoCamera
            ) {
                // Clickable Circular Profile Picture Upload Section
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .clickable { showPhotoPickerModal = true }
                            .testTag("upload_photo_avatar_button"),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        RoyalMemberAvatar(
                            initials = fullName.trim().firstOrNull()?.toString() ?: "ओ",
                            size = 104.dp,
                            isVerified = currentUser.isVerifiedMember,
                            avatarStyleId = avatarStyleId,
                            photoUrl = photoStatusLabel
                        )

                        // Camera / Plus Floating Action Badge
                        Surface(
                            shape = CircleShape,
                            color = SaffronPrimary,
                            border = BorderStroke(2.dp, Color.White),
                            shadowElevation = 4.dp,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AddAPhoto,
                                    contentDescription = "फोटो अपलोड करें",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Explicit "फोटो अपलोड करें" Button
                    OutlinedButton(
                        onClick = { showPhotoPickerModal = true },
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.4.dp, SaffronPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SoftGoldCream,
                            contentColor = RoyalMaroon
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("upload_photo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = "Upload Photo",
                            tint = DeepSaffron,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (photoStatusLabel != null) {
                                "फोटो बदलें (Change Photo)"
                            } else {
                                "फोटो अपलोड करें (Upload Photo)"
                            },
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }

                    // Attached Photo Confirmation Pill
                    if (photoStatusLabel != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = PrivacyGreenTint,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, PrivacyGreen.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = PrivacyGreen,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = com.example.ui.components.MediaTextSanitizer.safeProfilePhotoStatusText(photoStatusLabel),
                                    color = PrivacyGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Full Name Input
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("पूरा नाम (Full Name) *") },
                    placeholder = { Text("उदा. ठाकुर राजवीर सिंह ओड") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Badge,
                            contentDescription = null,
                            tint = SaffronPrimary
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_full_name_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // EXPLICIT GENDER SELECTION (ONE-TIME LOCKED AFTER FIRST SAVE)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isGenderLocked) {
                                "लिंग (Gender — Locked / बदला नहीं जा सकता)"
                            } else {
                                "लिंग चुनें (Gender — Male / Female) *"
                            },
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                        if (isGenderLocked) {
                            Surface(
                                color = SoftGoldCream,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, HeritageGold)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "जेंडर लॉक है",
                                        tint = RoyalMaroon,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Locked",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = RoyalMaroon
                                    )
                                }
                            }
                        }
                    }

                    if (isGenderLocked) {
                        // STRICT READ-ONLY LOCKED DISPLAY — Direct gender editing is completely disabled
                        val lockedAccent = if (currentUser.gender == MemberGender.MALE) Color(0xFF1565C0) else Color(0xFFAD1457)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_gender_locked_card"),
                            shape = RoundedCornerShape(14.dp),
                            color = SoftGoldCream.copy(alpha = 0.72f),
                            border = BorderStroke(1.4.dp, HeritageGold)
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
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = lockedAccent
                                        ) {
                                            Text(
                                                text = if (currentUser.gender == MemberGender.MALE) {
                                                    "♂ पुरुष (Male)"
                                                } else {
                                                    "♀ महिला (Female)"
                                                },
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.sp,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                        Text(
                                            text = "🔒 लॉक्ड (Read-Only)",
                                            color = RoyalMaroon,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }

                                Text(
                                    text = "एक बार जेंडर सहेजने के बाद सुरक्षा व बायो-डेटा प्राइवेसी के लिए इसे सीधे बदला नहीं जा सकता। केवल सुपर एडमिन स्वीकृति से ही जेंडर अपडेट हो सकता है।",
                                    color = TextMutedBrown,
                                    fontSize = 11.2.sp,
                                    lineHeight = 16.sp
                                )

                                if (latestGenderRequest != null) {
                                    val statusColor = when (latestGenderRequest.status) {
                                        GenderChangeRequestStatus.PENDING -> DeepSaffron
                                        GenderChangeRequestStatus.APPROVED -> PrivacyGreen
                                        GenderChangeRequestStatus.REJECTED -> Color(0xFFC62828)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = statusColor.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                                            Text(
                                                text = when (latestGenderRequest.status) {
                                                    GenderChangeRequestStatus.PENDING ->
                                                        "⏳ अनुरोध लंबित: ${latestGenderRequest.currentGender.shortLabel} → ${latestGenderRequest.requestedGender.shortLabel} (सुपर एडमिन समीक्षाधीन)"
                                                    GenderChangeRequestStatus.APPROVED ->
                                                        "✅ पिछला जेंडर अनुरोध स्वीकृत (${latestGenderRequest.requestedGender.hindiLabel})"
                                                    GenderChangeRequestStatus.REJECTED ->
                                                        "❌ पिछला जेंडर अनुरोध अस्वीकृत"
                                                },
                                                color = statusColor,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp
                                            )
                                            if (latestGenderRequest.reviewNote.isNotBlank()) {
                                                Text(
                                                    text = "एडमिन टिप्पणी: ${latestGenderRequest.reviewNote}",
                                                    color = TextDarkBrown,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                    }
                                }

                                OutlinedButton(
                                    onClick = { showGenderChangeRequestDialog = true },
                                    enabled = pendingGenderRequest == null,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        1.2.dp,
                                        if (pendingGenderRequest == null) RoyalMaroon else HeritageGold
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("open_gender_change_request_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "जेंडर बदलाव अनुरोध",
                                        tint = if (pendingGenderRequest == null) RoyalMaroon else TextMutedBrown,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (pendingGenderRequest == null) {
                                            "जेंडर बदलाव अनुरोध (Gender Change Request)"
                                        } else {
                                            "⏳ जेंडर बदलाव अनुरोध सुपर एडमिन के पास लंबित है"
                                        },
                                        color = if (pendingGenderRequest == null) RoyalMaroon else TextMutedBrown,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    } else {
                        // FIRST-TIME SELECTION ONLY (Locks immediately upon Save)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf(MemberGender.MALE, MemberGender.FEMALE).forEach { genderOption ->
                                val isSelected = selectedGender == genderOption
                                val accentBg = if (genderOption == MemberGender.MALE) Color(0xFF1565C0) else Color(0xFFAD1457)
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            selectedGender = genderOption
                                            genderError = null
                                        }
                                        .testTag("profile_gender_${genderOption.name.lowercase()}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) accentBg else SoftGoldCream.copy(alpha = 0.65f),
                                    border = BorderStroke(
                                        width = if (isSelected) 1.8.dp else 1.2.dp,
                                        color = if (isSelected) DeepMaroon else HeritageGold
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = if (genderOption == MemberGender.MALE) "♂ पुरुष (Male)" else "♀ महिला (Female)",
                                            color = if (isSelected) Color.White else RoyalMaroon,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                        if (genderError != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = genderError ?: "",
                                color = Color(0xFFC62828),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "⚠️ ध्यान दें: एक बार जेंडर सहेजने के बाद यह स्थायी रूप से लॉक हो जाएगा। पुरुष सदस्यों को केवल पुरुष और महिला सदस्यों को केवल महिला बायो-डेटा दिखते हैं।",
                                color = TextMutedBrown,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Gotra & Education Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = gotra,
                        onValueChange = { gotra = it },
                        label = { Text("गोत्र / वंश (Gotra)") },
                        placeholder = { Text("चौहान / सोलंकी / राठौड़") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SaffronPrimary,
                            unfocusedBorderColor = HeritageGold
                        )
                    )

                    OutlinedTextField(
                        value = education,
                        onValueChange = { education = it },
                        label = { Text("शिक्षा (Education)") },
                        placeholder = { Text("B.Tech / M.A. / MBA") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SaffronPrimary,
                            unfocusedBorderColor = HeritageGold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Numeric Age Input Field (Persisted to Firestore & Reflected Live Everywhere)
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(3)
                        ageText = digits
                        val parsed = digits.toIntOrNull()
                        ageError = when {
                            digits.isBlank() -> null
                            parsed == null || parsed !in 1..120 -> "कृपया मान्य आयु (1 से 120 वर्ष) दर्ज करें"
                            else -> null
                        }
                    },
                    label = { Text("आयु / उम्र (Age - वर्ष)") },
                    placeholder = { Text("उदा. 28") },
                    isError = ageError != null,
                    supportingText = {
                        if (ageError != null) {
                            Text(text = ageError ?: "", color = Color(0xFFC62828), fontSize = 11.5.sp)
                        } else {
                            Text(
                                text = "सहेजने पर यह आयु आपकी प्रोफाइल, बायो-डाटा कार्ड, डिजिटल ID और डायरेक्टरी में लाइव अपडेट होगी।",
                                fontSize = 11.sp,
                                color = TextMutedBrown
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_age_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Real Mobile Number Input Field — MANDATORY (Saved to Firestore for Super Admin & Consented Directory)
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { raw ->
                        phoneInput = raw.filter { it.isDigit() || it == '+' }.take(13)
                        phoneError = null
                    },
                    label = { Text("मोबाइल नंबर (Mobile Number) *") },
                    placeholder = { Text("उदा. 9876543210 या +919876543210") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = "मोबाइल नंबर",
                            tint = if (phoneError != null) Color(0xFFC62828) else SaffronPrimary
                        )
                    },
                    isError = phoneError != null,
                    supportingText = {
                        if (phoneError != null) {
                            Text(
                                text = phoneError ?: "",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC62828),
                                modifier = Modifier.testTag("profile_phone_error")
                            )
                        } else {
                            Text(
                                text = "अनिवार्य: सही 10 अंकों का वास्तविक मोबाइल नंबर दर्ज करें।",
                                fontSize = 11.sp,
                                color = TextMutedBrown
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_phone_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold,
                        errorBorderColor = Color(0xFFC62828)
                    )
                )
            }
        }

        // =====================================================================
        // 2. INDIA LGD HIERARCHICAL LOCATION SYSTEM (CASCADING + MANUAL FALLBACK)
        // =====================================================================
        item {
            RoyalSectionCard(
                title = "2. भौगोलिक जानकारी (LGD Location System)",
                subtitle = "राज्य → जिला → ब्लॉक/शहर → गाँव/वार्ड चुनें या '${LgdLocationRegistry.ADD_MANUALLY_OPTION}' से टाइप करें",
                icon = Icons.Default.LocationOn
            ) {
                // Rural vs Urban Toggle Switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SoftGoldCream)
                        .border(1.4.dp, HeritageGold, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AreaType.entries.forEach { type ->
                        val selected = areaType == type
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) SaffronPrimary else Color.Transparent)
                                .clickable {
                                    areaType = type
                                    if (!isStateManual && !isDistrictManual) {
                                        if (type == AreaType.RURAL) {
                                            val blocks = LgdLocationRegistry.getRuralBlocks(selectedState, selectedDistrict)
                                            val firstBlock = blocks.firstOrNull() ?: ""
                                            selectedTehsilOrCity = firstBlock
                                            selectedVillageOrWard =
                                                LgdLocationRegistry.getRuralVillages(selectedState, selectedDistrict, firstBlock)
                                                    .firstOrNull() ?: ""
                                            isTehsilManual = blocks.isEmpty()
                                            isVillageManual = false
                                        } else {
                                            val cities = LgdLocationRegistry.getUrbanCities(selectedState, selectedDistrict)
                                            val firstCity = cities.firstOrNull() ?: ""
                                            selectedTehsilOrCity = firstCity
                                            selectedVillageOrWard =
                                                LgdLocationRegistry.getUrbanWards(selectedState, selectedDistrict, firstCity)
                                                    .firstOrNull() ?: ""
                                            isTehsilManual = cities.isEmpty()
                                            isVillageManual = false
                                        }
                                    }
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp)
                                .testTag("area_toggle_${type.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (type == AreaType.RURAL) {
                                    Icons.Default.Agriculture
                                } else {
                                    Icons.Default.LocationCity
                                },
                                contentDescription = null,
                                tint = if (selected) Color.White else RoyalMaroon,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = type.hindiLabel,
                                color = if (selected) Color.White else RoyalMaroon,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // LEVEL 1: STATE (राज्य) — Cascading Dropdown + Manual Fallback
                _HybridDropdownOrManualField(
                    fieldTitle = "1. राज्य (State) *",
                    manualPlaceholder = "अपना राज्य यहाँ टाइप करें (उदा. पंजाब / महाराष्ट्र / उत्तराखंड)",
                    currentValue = selectedState,
                    dropdownOptions = statesList,
                    isManualMode = isStateManual,
                    onManualModeChange = { manual ->
                        isStateManual = manual
                        if (manual) {
                            if (selectedState in statesList) selectedState = ""
                            isDistrictManual = true
                            selectedDistrict = ""
                            isTehsilManual = true
                            selectedTehsilOrCity = ""
                            isVillageManual = true
                            selectedVillageOrWard = ""
                        } else if (statesList.isNotEmpty()) {
                            val firstState = statesList.first()
                            selectedState = firstState
                            val dList = LgdLocationRegistry.getDistricts(firstState)
                            val firstDist = dList.firstOrNull() ?: ""
                            selectedDistrict = firstDist
                            isDistrictManual = false
                            if (areaType == AreaType.RURAL) {
                                val bList = LgdLocationRegistry.getRuralBlocks(firstState, firstDist)
                                val firstBlock = bList.firstOrNull() ?: ""
                                selectedTehsilOrCity = firstBlock
                                selectedVillageOrWard = LgdLocationRegistry.getRuralVillages(firstState, firstDist, firstBlock).firstOrNull() ?: ""
                            } else {
                                val cList = LgdLocationRegistry.getUrbanCities(firstState, firstDist)
                                val firstCity = cList.firstOrNull() ?: ""
                                selectedTehsilOrCity = firstCity
                                selectedVillageOrWard = LgdLocationRegistry.getUrbanWards(firstState, firstDist, firstCity).firstOrNull() ?: ""
                            }
                            isTehsilManual = false
                            isVillageManual = false
                        }
                    },
                    onPresetSelected = { newState ->
                        selectedState = newState
                        isStateManual = false
                        val knownDistricts = LgdLocationRegistry.getDistricts(newState)
                        if (knownDistricts.isNotEmpty()) {
                            val firstDist = knownDistricts.first()
                            selectedDistrict = firstDist
                            isDistrictManual = false
                            if (areaType == AreaType.RURAL) {
                                val blocks = LgdLocationRegistry.getRuralBlocks(newState, firstDist)
                                val firstBlock = blocks.firstOrNull() ?: ""
                                selectedTehsilOrCity = firstBlock
                                isTehsilManual = blocks.isEmpty()
                                val villages = LgdLocationRegistry.getRuralVillages(newState, firstDist, firstBlock)
                                selectedVillageOrWard = villages.firstOrNull() ?: ""
                                isVillageManual = villages.isEmpty()
                            } else {
                                val cities = LgdLocationRegistry.getUrbanCities(newState, firstDist)
                                val firstCity = cities.firstOrNull() ?: ""
                                selectedTehsilOrCity = firstCity
                                isTehsilManual = cities.isEmpty()
                                val wards = LgdLocationRegistry.getUrbanWards(newState, firstDist, firstCity)
                                selectedVillageOrWard = wards.firstOrNull() ?: ""
                                isVillageManual = false
                            }
                        } else {
                            selectedDistrict = ""
                            isDistrictManual = true
                            selectedTehsilOrCity = ""
                            isTehsilManual = true
                            selectedVillageOrWard = ""
                            isVillageManual = true
                        }
                    },
                    onManualTextChanged = { typedState ->
                        selectedState = typedState
                    },
                    testTagPrefix = "location_state"
                )

                Spacer(modifier = Modifier.height(14.dp))

                // LEVEL 2: DISTRICT (जिला) — Cascading Dropdown + Manual Fallback
                _HybridDropdownOrManualField(
                    fieldTitle = "2. जिला (District) *",
                    manualPlaceholder = "अपना जिला यहाँ टाइप करें (उदा. बाड़मेर / कच्छ / झज्जर)",
                    currentValue = selectedDistrict,
                    dropdownOptions = districtsList,
                    isManualMode = isDistrictManual,
                    onManualModeChange = { manual ->
                        isDistrictManual = manual
                        if (manual) {
                            if (selectedDistrict in districtsList) selectedDistrict = ""
                            isTehsilManual = true
                            selectedTehsilOrCity = ""
                            isVillageManual = true
                            selectedVillageOrWard = ""
                        } else if (districtsList.isNotEmpty()) {
                            val firstDist = districtsList.first()
                            selectedDistrict = firstDist
                            if (areaType == AreaType.RURAL) {
                                val bList = LgdLocationRegistry.getRuralBlocks(selectedState, firstDist)
                                val firstBlock = bList.firstOrNull() ?: ""
                                selectedTehsilOrCity = firstBlock
                                selectedVillageOrWard = LgdLocationRegistry.getRuralVillages(selectedState, firstDist, firstBlock).firstOrNull() ?: ""
                            } else {
                                val cList = LgdLocationRegistry.getUrbanCities(selectedState, firstDist)
                                val firstCity = cList.firstOrNull() ?: ""
                                selectedTehsilOrCity = firstCity
                                selectedVillageOrWard = LgdLocationRegistry.getUrbanWards(selectedState, firstDist, firstCity).firstOrNull() ?: ""
                            }
                            isTehsilManual = false
                            isVillageManual = false
                        }
                    },
                    onPresetSelected = { newDist ->
                        selectedDistrict = newDist
                        isDistrictManual = false
                        if (areaType == AreaType.RURAL) {
                            val knownBlocks = LgdLocationRegistry.getRuralBlocks(selectedState, newDist)
                            if (knownBlocks.isNotEmpty()) {
                                val firstBlock = knownBlocks.first()
                                selectedTehsilOrCity = firstBlock
                                isTehsilManual = false
                                val villages = LgdLocationRegistry.getRuralVillages(selectedState, newDist, firstBlock)
                                selectedVillageOrWard = villages.firstOrNull() ?: ""
                                isVillageManual = villages.isEmpty()
                            } else {
                                selectedTehsilOrCity = ""
                                isTehsilManual = true
                                selectedVillageOrWard = ""
                                isVillageManual = true
                            }
                        } else {
                            val knownCities = LgdLocationRegistry.getUrbanCities(selectedState, newDist)
                            if (knownCities.isNotEmpty()) {
                                val firstCity = knownCities.first()
                                selectedTehsilOrCity = firstCity
                                isTehsilManual = false
                                val wards = LgdLocationRegistry.getUrbanWards(selectedState, newDist, firstCity)
                                selectedVillageOrWard = wards.firstOrNull() ?: ""
                                isVillageManual = false
                            } else {
                                selectedTehsilOrCity = ""
                                isTehsilManual = true
                            }
                        }
                    },
                    onManualTextChanged = { typedDist ->
                        selectedDistrict = typedDist
                    },
                    testTagPrefix = "location_district"
                )

                Spacer(modifier = Modifier.height(14.dp))

                // LEVEL 3 & 4: RURAL MODE vs URBAN MODE CASCADING FIELDS
                if (areaType == AreaType.RURAL) {
                    // RURAL LEVEL 3: Block / Tehsil
                    _HybridDropdownOrManualField(
                        fieldTitle = "3. ब्लॉक / तहसील (Block / Tehsil) *",
                        manualPlaceholder = "अपना ब्लॉक या तहसील टाइप करें (उदा. शाहपुरा / डीसा / आष्टा)",
                        currentValue = selectedTehsilOrCity,
                        dropdownOptions = ruralBlocksList,
                        isManualMode = isTehsilManual,
                        onManualModeChange = { manual ->
                            isTehsilManual = manual
                            if (manual) {
                                if (selectedTehsilOrCity in ruralBlocksList) selectedTehsilOrCity = ""
                                isVillageManual = true
                                selectedVillageOrWard = ""
                            } else if (ruralBlocksList.isNotEmpty()) {
                                val firstBlock = ruralBlocksList.first()
                                selectedTehsilOrCity = firstBlock
                                val villages = LgdLocationRegistry.getRuralVillages(selectedState, selectedDistrict, firstBlock)
                                selectedVillageOrWard = villages.firstOrNull() ?: ""
                                isVillageManual = villages.isEmpty()
                            }
                        },
                        onPresetSelected = { newBlock ->
                            selectedTehsilOrCity = newBlock
                            isTehsilManual = false
                            val knownVillages = LgdLocationRegistry.getRuralVillages(selectedState, selectedDistrict, newBlock)
                            if (knownVillages.isNotEmpty()) {
                                selectedVillageOrWard = knownVillages.first()
                                isVillageManual = false
                            } else {
                                selectedVillageOrWard = ""
                                isVillageManual = true
                            }
                        },
                        onManualTextChanged = { typedBlock ->
                            selectedTehsilOrCity = typedBlock
                        },
                        testTagPrefix = "location_rural_block"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // RURAL LEVEL 4: Village Name
                    _HybridDropdownOrManualField(
                        fieldTitle = "4. गाँव का नाम (Village / Gram Panchayat) *",
                        manualPlaceholder = "अपने गाँव का नाम यहाँ टाइप करें (उदा. रामपुरा ओडान / खेजड़ली)",
                        currentValue = selectedVillageOrWard,
                        dropdownOptions = ruralVillagesList,
                        isManualMode = isVillageManual,
                        onManualModeChange = { manual ->
                            isVillageManual = manual
                            if (manual && selectedVillageOrWard in ruralVillagesList) {
                                selectedVillageOrWard = ""
                            } else if (!manual && ruralVillagesList.isNotEmpty()) {
                                selectedVillageOrWard = ruralVillagesList.first()
                            }
                        },
                        onPresetSelected = { chosenVillage ->
                            selectedVillageOrWard = chosenVillage
                            isVillageManual = false
                        },
                        onManualTextChanged = { typedVillage ->
                            selectedVillageOrWard = typedVillage
                        },
                        testTagPrefix = "location_rural_village"
                    )
                } else {
                    // URBAN LEVEL 3: City / Town / Nagarpalika Name
                    _HybridDropdownOrManualField(
                        fieldTitle = "3. नगर / शहर का नाम (City / Town / ULB) *",
                        manualPlaceholder = "अपने शहर या कस्बे का नाम टाइप करें (उदा. ब्यावर / पालनपुर / रोहतक)",
                        currentValue = selectedTehsilOrCity,
                        dropdownOptions = urbanCitiesList,
                        isManualMode = isTehsilManual,
                        onManualModeChange = { manual ->
                            isTehsilManual = manual
                            if (manual) {
                                if (selectedTehsilOrCity in urbanCitiesList) selectedTehsilOrCity = ""
                                isVillageManual = true
                                selectedVillageOrWard = ""
                            } else if (urbanCitiesList.isNotEmpty()) {
                                val firstCity = urbanCitiesList.first()
                                selectedTehsilOrCity = firstCity
                                selectedVillageOrWard = LgdLocationRegistry.getUrbanWards(selectedState, selectedDistrict, firstCity).firstOrNull() ?: ""
                                isVillageManual = false
                            }
                        },
                        onPresetSelected = { chosenCity ->
                            selectedTehsilOrCity = chosenCity
                            isTehsilManual = false
                            val wards = LgdLocationRegistry.getUrbanWards(selectedState, selectedDistrict, chosenCity)
                            if (wards.isNotEmpty()) {
                                selectedVillageOrWard = wards.first()
                                isVillageManual = false
                            }
                        },
                        onManualTextChanged = { typedCity ->
                            selectedTehsilOrCity = typedCity
                        },
                        testTagPrefix = "location_urban_city"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // URBAN LEVEL 4: Ward / Nagarpalika / Locality
                    _HybridDropdownOrManualField(
                        fieldTitle = "4. वार्ड / नगरपालिका / कॉलोनी (Ward / Locality) *",
                        manualPlaceholder = "वार्ड नं., नगरपालिका या कॉलोनी टाइप करें (उदा. वार्ड 15, राजपूत कॉलोनी)",
                        currentValue = selectedVillageOrWard,
                        dropdownOptions = urbanWardsPresetList,
                        isManualMode = isVillageManual,
                        onManualModeChange = { manual ->
                            isVillageManual = manual
                            if (manual && selectedVillageOrWard in urbanWardsPresetList) {
                                selectedVillageOrWard = ""
                            } else if (!manual && urbanWardsPresetList.isNotEmpty()) {
                                selectedVillageOrWard = urbanWardsPresetList.first()
                            }
                        },
                        onPresetSelected = { chosenWard ->
                            selectedVillageOrWard = chosenWard
                            isVillageManual = false
                        },
                        onManualTextChanged = { typedWard ->
                            selectedVillageOrWard = typedWard
                        },
                        testTagPrefix = "location_urban_ward"
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // LIVE LGD PROFILE DATA OBJECT SUMMARY BOX
                Surface(
                    color = SoftGoldCream.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = DeepSaffron,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "चयनित प्रोफाइल पता (Mapped to Profile Data Object):",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalMaroon
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = buildString {
                                append(if (areaType == AreaType.RURAL) "[ग्रामीण] " else "[शहरी] ")
                                append(selectedVillageOrWard.ifBlank { "(गाँव/वार्ड लिखें)" })
                                append(" → ")
                                append(selectedTehsilOrCity.ifBlank { "(ब्लॉक/शहर लिखें)" })
                                append(" → ")
                                append(selectedDistrict.ifBlank { "(जिला लिखें)" })
                                append(" → ")
                                append(selectedState.ifBlank { "(राज्य लिखें)" })
                            },
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDarkBrown
                        )
                    }
                }
            }
        }

        // =====================================================================
        // 3. COMPLETE PROFESSIONAL DETAILS SECTION
        // =====================================================================
        item {
            RoyalSectionCard(
                title = "3. व्यावसायिक जानकारी (Professional Details)",
                subtitle = "प्राइवेट जॉब / सरकारी नौकरी / व्यवसाय, पद और कार्यस्थल",
                icon = Icons.Default.Work
            ) {
                // Work Type Selector Chips / Dropdown
                Text(
                    text = "कार्य का प्रकार चुनें (Select Work Type) *",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalMaroon,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Occupation Type Grid Buttons
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val workRows = WorkType.entries.chunked(2)
                    workRows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { type ->
                                val isSelected = workType == type
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { workType = type },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) SaffronPrimary else SoftGoldCream.copy(alpha = 0.6f),
                                    border = BorderStroke(
                                        width = if (isSelected) 1.6.dp else 1.dp,
                                        color = if (isSelected) DeepMaroon else HeritageGold
                                    )
                                ) {
                                    Text(
                                        text = type.hindiLabel,
                                        color = if (isSelected) Color.White else RoyalMaroon,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                                    )
                                }
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Post / Designation Field
                OutlinedTextField(
                    value = designation,
                    onValueChange = { designation = it },
                    label = {
                        Text(
                            if (workType == WorkType.STUDENT) {
                                "कोर्स / परीक्षा की तैयारी (Course / Exam) *"
                            } else {
                                "पद का नाम (Post / Designation) *"
                            }
                        )
                    },
                    placeholder = {
                        Text(
                            when (workType) {
                                WorkType.GOVERNMENT_JOB -> "उदा. सहायक अभियंता (PWD) / उप-निरीक्षक"
                                WorkType.PRIVATE_JOB -> "उदा. सीनियर सॉफ्टवेयर इंजीनियर / मैनेजर"
                                WorkType.BUSINESS -> "उदा. संचालक / डायरेक्टर (मां जसमा कंस्ट्रक्शन)"
                                WorkType.STUDENT -> "उदा. B.Tech / UPSC-RAS अभ्यर्थी"
                                WorkType.OTHER -> "अपना कार्य विवरण लिखें"
                            }
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Badge,
                            contentDescription = null,
                            tint = SaffronPrimary
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_designation_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Current Workplace / Company / Department Location Field
                OutlinedTextField(
                    value = workLocation,
                    onValueChange = { workLocation = it },
                    label = { Text("वर्तमान कार्यस्थल (Company / Dept & City) *") },
                    placeholder = { Text("उदा. सार्वजनिक निर्माण विभाग, जयपुर / TCS अहमदाबाद") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Work,
                            contentDescription = null,
                            tint = SaffronPrimary
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_workplace_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold
                    )
                )
            }
        }

        // =====================================================================
        // 4. PHONE PRIVACY SETTINGS SECTION
        // =====================================================================
        item {
            RoyalSectionCard(
                title = "4. गोपनीयता सेटिंग्स (Phone Privacy)",
                icon = Icons.Default.Shield
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "सीधे कॉल की अनुमति दें (Allow Direct Call)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                        Text(
                            text = "बंद रखने पर चैट में आपका मोबाइल नंबर गोपनीय रहेगा।",
                            fontSize = 12.sp,
                            color = TextMutedBrown
                        )
                    }
                    Switch(
                        checked = allowDirectCall,
                        onCheckedChange = { allowDirectCall = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = SaffronPrimary
                        )
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = HeritageGold.copy(alpha = 0.5f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "व्हाट्सएप संपर्क की अनुमति दें (Allow WhatsApp)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                        Text(
                            text = "अनुमति देने पर समाज बंधु व्हाट्सएप पर संदेश भेज सकेंगे।",
                            fontSize = 12.sp,
                            color = TextMutedBrown
                        )
                    }
                    Switch(
                        checked = allowWhatsApp,
                        onCheckedChange = { allowWhatsApp = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = SaffronPrimary
                        )
                    )
                }
            }
        }

        // =====================================================================
        // 5. SAVE BIO-DATA & PREVIEW CARD BUTTON
        // =====================================================================
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val formError = phoneError ?: genderError ?: ageError
                if (formError != null) {
                    Surface(
                        color = Color(0xFFC62828).copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, Color(0xFFC62828)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_form_validation_error_banner")
                    ) {
                        Text(
                            text = "⚠️ $formError",
                            color = Color(0xFFC62828),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }

                ActionLoadingButton(
                    onClick = {
                        val mobileErr = com.example.ui.components.MobileNumberValidator.validateErrorMessage(phoneInput)
                        if (mobileErr != null) {
                            phoneError = mobileErr
                            return@ActionLoadingButton
                        }
                        val trimmedAge = ageText.trim()
                        val resolvedAge = if (trimmedAge.isBlank()) {
                            0
                        } else {
                            val parsed = trimmedAge.toIntOrNull()
                            if (parsed == null || parsed !in 1..120) {
                                ageError = "कृपया मान्य आयु (1 से 120 वर्ष) दर्ज करें"
                                return@ActionLoadingButton
                            }
                            parsed
                        }
                        val finalGenderToSave = if (isGenderLocked) currentUser.gender else selectedGender
                        if (finalGenderToSave == MemberGender.UNSPECIFIED) {
                            genderError = "कृपया बायो-डेटा प्राइवेसी के लिए पुरुष (Male) या महिला (Female) चुनें"
                            return@ActionLoadingButton
                        }
                        phoneError = null
                        ageError = null
                        genderError = null
                        feedbackState.startLoading("प्रोफाइल और बायो-डेटा सेव हो रहा है...")
                        onSaveProfile(
                            fullName,
                            gotra,
                            resolvedAge,
                            education,
                            areaType,
                            selectedState,
                            selectedDistrict,
                            selectedTehsilOrCity,
                            selectedVillageOrWard,
                            workType,
                            designation,
                            workLocation,
                            allowDirectCall,
                            allowWhatsApp,
                            avatarStyleId,
                            photoStatusLabel,
                            phoneInput.trim(),
                            finalGenderToSave
                        )
                        feedbackState.onSuccess("सफलतापूर्वक प्रोफाइल सेव हो गया ✅")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_profile_button"),
                    isSaving = feedbackState.isSaving,
                    loadingText = feedbackState.loadingText,
                    buttonText = "प्रोफाइल सहेजें और बायो-डाटा कार्ड देखें (Save)",
                    containerColor = SaffronPrimary
                )
            }
        }
        item {
            ActionLoadingOverlay(
                isSaving = feedbackState.isSaving,
                loadingText = feedbackState.loadingText
            )
        }

        // =====================================================================
        // 6. GOOGLE PLAY DATA SAFETY: PRIVACY POLICY & ACCOUNT DELETION
        // =====================================================================

        item {
            AccountDeletionAndPrivacyComplianceCard(
                onOpenPrivacyPolicyDialog = onOpenPrivacyPolicy,
                onConfirmDeleteAccountAndData = onDeleteAccountAndData
            )
        }
    }

    // =========================================================================
    // PROFILE PHOTO PICKER MODAL (Mock Portraits + System Gallery Picker)
    // =========================================================================
    if (showPhotoPickerModal) {
        Dialog(onDismissRequest = { showPhotoPickerModal = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardPureWhite,
                border = BorderStroke(2.dp, HeritageGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "प्रोफाइल फोटो अपलोड करें",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        IconButton(onClick = { showPhotoPickerModal = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = RoyalMaroon)
                        }
                    }

                    Text(
                        text = "अपनी प्रोफाइल के लिए राजपूती पोर्ट्रेट चुनें या फोन गैलरी से फोटो अपलोड करें:",
                        fontSize = 12.5.sp,
                        color = TextMutedBrown
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    val presetOptions = listOf(
                        Triple(1, "केसरिया साफा राजपूत पोर्ट्रेट", "राजपूती केसरिया पगड़ी अवतार"),
                        Triple(2, "जोधपुरी रॉयल गोल्ड पोर्ट्रेट", "शाही जोधपुरी साफा एवं क्रेस्ट"),
                        Triple(3, "प्रोफेशनल ऑफिसर पोर्ट्रेट", "आधुनिक फॉर्मल राजपूत प्रोफाइल")
                    )

                    presetOptions.forEach { (styleId, title, subtitle) ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    avatarStyleId = styleId
                                    photoStatusLabel = title
                                    onUpdateProfilePhoto(styleId, title)
                                    showPhotoPickerModal = false
                                }
                                .testTag("photo_preset_$styleId"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (avatarStyleId == styleId) SoftGoldCream else IvoryBackground,
                            border = BorderStroke(
                                width = if (avatarStyleId == styleId) 1.8.dp else 1.dp,
                                color = if (avatarStyleId == styleId) SaffronPrimary else HeritageGold
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RoyalMemberAvatar(
                                    initials = fullName.firstOrNull()?.toString() ?: "ओ",
                                    size = 46.dp,
                                    avatarStyleId = styleId
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        fontWeight = FontWeight.Bold,
                                        color = RoyalMaroon,
                                        fontSize = 13.5.sp
                                    )
                                    Text(
                                        text = subtitle,
                                        fontSize = 11.5.sp,
                                        color = TextMutedBrown
                                    )
                                }
                                if (avatarStyleId == styleId) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = PrivacyGreen
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // System Gallery Picker Button
                    Button(
                        onClick = {
                            showPhotoPickerModal = false
                            systemPhotoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("फोन गैलरी से फोटो चुनें (Device Gallery)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Reusable LGD Hybrid Location Field:
 * - Displays a cascading dropdown list of official LGD locations for that level.
 * - Appends `LgdLocationRegistry.ADD_MANUALLY_OPTION` ("➕ अन्य (खुद टाइप करें) / Add Manually") at the bottom of every single dropdown menu.
 * - Immediately displays a clean Material 3 `OutlinedTextField` when "➕ अन्य (खुद टाइप करें) / Add Manually" is clicked OR when the data is not in the preset list.
 */
@Composable
private fun _HybridDropdownOrManualField(
    fieldTitle: String,
    manualPlaceholder: String,
    currentValue: String,
    dropdownOptions: List<String>,
    isManualMode: Boolean,
    onManualModeChange: (Boolean) -> Unit,
    onPresetSelected: (String) -> Unit,
    onManualTextChanged: (String) -> Unit,
    testTagPrefix: String
) {
    var expanded by remember { mutableStateOf(false) }
    val showManualInput = isManualMode || dropdownOptions.isEmpty()

    Column(modifier = Modifier.fillMaxWidth()) {
        // Header Row: Field Label + Quick Toggle between LGD Preset List & Manual Typing
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = fieldTitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = RoyalMaroon
            )

            if (dropdownOptions.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onManualModeChange(!isManualMode) }
                        .testTag("${testTagPrefix}_toggle_manual"),
                    shape = RoundedCornerShape(8.dp),
                    color = if (showManualInput) SaffronPrimary else SoftGoldCream,
                    border = BorderStroke(1.dp, HeritageGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (showManualInput) Icons.Default.List else Icons.Default.Keyboard,
                            contentDescription = null,
                            tint = if (showManualInput) Color.White else DeepSaffron,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (showManualInput) "LGD सूची से चुनें" else "➕ अन्य (खुद टाइप करें)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (showManualInput) Color.White else RoyalMaroon
                        )
                    }
                }
            }
        }

        // Dropdown Selector Box (always shown when preset options exist; also allows switching directly to Manual Typing)
        if (dropdownOptions.isNotEmpty()) {
            Box {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { expanded = true }
                        .testTag("${testTagPrefix}_dropdown"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (showManualInput) SoftGoldCream.copy(alpha = 0.35f) else SoftGoldCream.copy(alpha = 0.6f),
                    border = BorderStroke(
                        width = if (showManualInput) 1.dp else 1.4.dp,
                        color = if (showManualInput) SaffronPrimary else HeritageGold
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (showManualInput) {
                                LgdLocationRegistry.ADD_MANUALLY_OPTION
                            } else {
                                currentValue.ifBlank { "सूची से चुनें (Select from LGD List)..." }
                            },
                            fontWeight = FontWeight.Bold,
                            color = if (showManualInput) DeepSaffron else TextDarkBrown,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = DeepSaffron
                        )
                    }
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    dropdownOptions.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = option,
                                    fontWeight = if (option == currentValue && !showManualInput) {
                                        FontWeight.ExtraBold
                                    } else {
                                        FontWeight.Medium
                                    },
                                    color = if (option == currentValue && !showManualInput) {
                                        RoyalMaroon
                                    } else {
                                        TextDarkBrown
                                    }
                                )
                            },
                            onClick = {
                                expanded = false
                                onPresetSelected(option)
                            }
                        )
                    }
                    HorizontalDivider(color = HeritageGold.copy(alpha = 0.6f))
                    // Universal Manual Fallback Option at the bottom of EVERY dropdown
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
                            onManualModeChange(true)
                        }
                    )
                }
            }
        }

        // Clean Material 3 OutlinedTextField displayed immediately when "➕ अन्य (खुद टाइप करें) / Add Manually" is selected or preset list is empty
        AnimatedVisibility(visible = showManualInput) {
            OutlinedTextField(
                value = currentValue,
                onValueChange = onManualTextChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (dropdownOptions.isNotEmpty()) 8.dp else 0.dp)
                    .testTag("${testTagPrefix}_manual_input"),
                label = { Text("मैनुअल प्रविष्टि (Type Manually)") },
                placeholder = { Text(manualPlaceholder, fontSize = 12.5.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = SaffronPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    if (currentValue.isNotEmpty()) {
                        IconButton(onClick = { onManualTextChanged("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = HeritageGold,
                    focusedContainerColor = CardPureWhite,
                    unfocusedContainerColor = CardPureWhite
                )
            )
        }
    }
}

@Composable
private fun _ActiveBloodDonorRegistrationCard(
    bloodGroup: BloodGroup,
    isActiveDonor: Boolean,
    allowBloodCall: Boolean,
    userLocationLabel: String,
    onUpdateBloodDonorStatus: (BloodGroup, Boolean, Boolean) -> Unit
) {
    var expandedBloodDropdown by remember { mutableStateOf(false) }
    val sosRed = Color(0xFFB71C1C)
    val sosSoftBg = Color(0xFFFFEBEE)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isActiveDonor) sosSoftBg else SoftGoldCream.copy(alpha = 0.6f),
        border = BorderStroke(1.5.dp, if (isActiveDonor) sosRed else HeritageGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_blood_donor_card")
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
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isActiveDonor) sosRed else RoyalMaroon)
                            .border(1.5.dp, BrightGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = bloodGroup.label,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "मैं रक्तदान के लिए उपलब्ध हूँ",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                        Text(
                            text = "Register as Active Blood Donor • $userLocationLabel",
                            fontSize = 10.5.sp,
                            color = if (isActiveDonor) sosRed else TextMutedBrown,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Switch(
                    checked = isActiveDonor,
                    onCheckedChange = { checked ->
                        onUpdateBloodDonorStatus(bloodGroup, checked, allowBloodCall)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = PrivacyGreen
                    ),
                    modifier = Modifier.testTag("profile_blood_donor_switch")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Blood Group Dropdown + Emergency Call Permission Row (48.dp touch target)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1.15f)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CardPureWhite,
                        border = BorderStroke(1.2.dp, sosRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { expandedBloodDropdown = true }
                            .testTag("profile_blood_group_dropdown")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Bloodtype,
                                    contentDescription = null,
                                    tint = sosRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ब्लड ग्रुप: ${bloodGroup.label}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RoyalMaroon,
                                    maxLines = 1
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Select Blood Group",
                                tint = RoyalMaroon
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = expandedBloodDropdown,
                        onDismissRequest = { expandedBloodDropdown = false },
                        modifier = Modifier.background(CardPureWhite)
                    ) {
                        BloodGroup.entries.forEach { bg ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "🩸 ब्लड ग्रुप ${bg.label}",
                                        fontWeight = if (bg == bloodGroup) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = if (bg == bloodGroup) sosRed else TextDarkBrown
                                    )
                                },
                                onClick = {
                                    expandedBloodDropdown = false
                                    onUpdateBloodDonorStatus(bg, isActiveDonor, allowBloodCall)
                                }
                            )
                        }
                    }
                }

                // Direct Emergency Call Toggle Chip
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (allowBloodCall) PrivacyGreenTint else CardPureWhite,
                    border = BorderStroke(1.dp, if (allowBloodCall) PrivacyGreen else HeritageGold),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable {
                            onUpdateBloodDonorStatus(bloodGroup, isActiveDonor, !allowBloodCall)
                        }
                        .testTag("profile_blood_allow_call_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (allowBloodCall) PrivacyGreen else TextMutedBrown,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (allowBloodCall) "📞 SOS कॉल चालू" else "💬 केवल गुप्त चैट",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (allowBloodCall) PrivacyGreen else TextDarkBrown,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun _DigitalBioDataView(
    headerContent: @Composable () -> Unit = {},
    user: SamajMember,
    myGenderChangeRequests: List<GenderChangeRequest> = emptyList(),
    isSuperAdmin: Boolean = false,
    bloodGroup: BloodGroup,
    isActiveBloodDonor: Boolean,
    allowBloodCall: Boolean,
    statusMessage: String?,
    onUpdateBloodDonorStatus: (BloodGroup, Boolean, Boolean) -> Unit,
    onSubmitGenderChangeRequest: (requestedGender: MemberGender, reason: String) -> Unit = { _, _ -> },
    onEditProfile: () -> Unit,
    onOpenDigitalIdCard: () -> Unit,
    onOpenReferralSheet: () -> Unit,
    onPreviewOtpLoginScreen: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit = {},
    onDeleteAccountAndData: () -> Unit = {},
    onViewProfileImage: () -> Unit = {}
) {
    var showBioGenderChangeDialog by remember { mutableStateOf(false) }
    val hasPendingGenderReq = myGenderChangeRequests.any { it.status == GenderChangeRequestStatus.PENDING }

    if (showBioGenderChangeDialog && user.isGenderLocked) {
        _GenderChangeRequestDialog(
            currentGender = user.gender,
            onDismiss = { showBioGenderChangeDialog = false },
            onSubmit = { requestedGender, reason ->
                onSubmitGenderChangeRequest(requestedGender, reason)
                showBioGenderChangeDialog = false
            }
        )
    }

    BackHandler {
        onEditProfile()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryBackground)
            .testTag("profile_biodata_list"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "profile_top_header") {
            headerContent()
        }
        if (statusMessage != null) {
            item {
                Surface(
                    color = SoftGoldCream,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, SaffronPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = PrivacyGreen
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = statusMessage,
                            color = RoyalMaroon,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // 1. ROYAL DIGITAL BIO-DATA CARD (Section 4.2 of PRD)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(2.2.dp, HeritageGold),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column {
                    // Royal Crest Header inside Bio-Data Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                                )
                            )
                            .padding(vertical = 18.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "॥ श्री गणेशाय नमः • जय माता जसमा ओडन ॥",
                                color = BrightGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "ओड राजपूत समाज — डिजिटल बायो-डाटा कार्ड",
                                color = Color.White,
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onViewProfileImage() }
                                    .testTag("biodata_card_avatar_button")
                            ) {
                                RoyalMemberAvatar(
                                    initials = user.avatarInitials,
                                    size = 80.dp,
                                    isVerified = user.isVerifiedMember,
                                    avatarStyleId = user.avatarStyleId,
                                    photoUrl = user.photoStatusLabel
                                )
                            }

                            val hasRealPhoto = com.example.ui.components.isRenderableMediaUrl(user.photoStatusLabel)
                            if (hasRealPhoto) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    color = Color.Black.copy(alpha = 0.28f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, BrightGold)
                                ) {
                                    Text(
                                        text = "✓ प्रोफ़ाइल फोटो सत्यापित",
                                        color = SoftGoldCream,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = user.fullName.ifBlank { "समाज सदस्य" },
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                MemberVerificationBadge(
                                    isSuperAdmin = isSuperAdmin,
                                    hasBlueTick = user.isBlueTickActive(),
                                    iconSize = 16.dp,
                                    onDarkBackground = true,
                                    superAdminTestTag = "biodata_card_super_admin_badge",
                                    blueTickTestTag = "biodata_card_blue_tick_badge"
                                )
                            }
                            val subtitleText = listOfNotNull(
                                user.gender.takeIf { it != MemberGender.UNSPECIFIED }?.hindiLabel,
                                user.gotraOrLineage.takeIf { it.isNotBlank() },
                                user.age.takeIf { it > 0 }?.let { "आयु $it वर्ष" }
                            ).joinToString(" • ")
                            if (subtitleText.isNotBlank()) {
                                Text(
                                    text = subtitleText,
                                    color = SoftGoldCream,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Bio-Data Sections
                    Column(modifier = Modifier.padding(18.dp)) {
                        _BioSectionHeader("व्यक्तिगत एवं शैक्षणिक विवरण (Personal & Education)")
                        _BioDetailRow("पूरा नाम (Full Name)", user.fullName)
                        _BioDetailRow(
                            "लिंग (Gender)",
                            if (user.isGenderLocked) {
                                "${user.gender.hindiLabel} (🔒 लॉक्ड)"
                            } else {
                                user.gender.hindiLabel
                            }
                        )
                        if (user.isGenderLocked) {
                            OutlinedButton(
                                onClick = { showBioGenderChangeDialog = true },
                                enabled = !hasPendingGenderReq,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, HeritageGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .height(48.dp)
                                    .testTag("biodata_gender_change_request_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "जेंडर बदलाव अनुरोध",
                                    tint = if (!hasPendingGenderReq) RoyalMaroon else TextMutedBrown,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (!hasPendingGenderReq) {
                                        "जेंडर बदलाव अनुरोध भेजें (Gender Change Request)"
                                    } else {
                                        "⏳ जेंडर बदलाव अनुरोध लंबित है"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (!hasPendingGenderReq) RoyalMaroon else TextMutedBrown
                                )
                            }
                        }
                        if (user.age > 0) {
                            _BioDetailRow("आयु (Age)", "${user.age} वर्ष")
                        }
                        _BioDetailRow("गोत्र / वंश (Lineage)", user.gotraOrLineage)
                        _BioDetailRow("शिक्षा (Qualification)", user.education)

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = HeritageGold.copy(alpha = 0.6f)
                        )

                        _BioSectionHeader("भौगोलिक विवरण — ${user.areaType.hindiLabel}")
                        _BioDetailRow("राज्य (State)", user.state)
                        _BioDetailRow("जिला (District)", user.district)
                        _BioDetailRow(
                            if (user.areaType == AreaType.RURAL) "ब्लॉक / तहसील" else "शहर / नगर का नाम",
                            user.tehsilOrCity
                        )
                        _BioDetailRow(
                            if (user.areaType == AreaType.RURAL) "गाँव का नाम (Village)" else "वार्ड / नगरपालिका",
                            user.villageOrWard
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = HeritageGold.copy(alpha = 0.6f)
                        )

                        _BioSectionHeader("व्यावसायिक विवरण (Professional Details)")
                        _BioDetailRow("कार्य का प्रकार", user.workType.hindiLabel)
                        _BioDetailRow("पद का नाम (Post)", user.designation)
                        _BioDetailRow("वर्तमान कार्यस्थल", user.workLocation)

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = HeritageGold.copy(alpha = 0.6f)
                        )

                        _BioSectionHeader("संपर्क एवं गोपनीयता स्थिति (Privacy Status)")
                        _BioDetailRow(
                            "सीधे कॉल की अनुमति",
                            if (user.allowDirectCall) "हाँ (${user.publicPhoneIfAllowed})" else "बंद (केवल ऐप में गुप्त चैट)"
                        )
                        _BioDetailRow(
                            "व्हाट्सएप अनुमति",
                            if (user.allowWhatsApp) "अनुमति है" else "बंद (नंबर गोपनीय)"
                        )
                    }
                }
            }
        }

        // 1.5 ACTIVE BLOOD DONOR REGISTRATION SWITCH IN BIO-DATA VIEW
        item {
            _ActiveBloodDonorRegistrationCard(
                bloodGroup = bloodGroup,
                isActiveDonor = isActiveBloodDonor,
                allowBloodCall = allowBloodCall,
                userLocationLabel = "${user.tehsilOrCity}, ${user.district} (${user.state})",
                onUpdateBloodDonorStatus = onUpdateBloodDonorStatus
            )
        }

        // 2. EDIT PROFILE & SHARE BIO-DATA / PLAY STORE REFERRAL ACTION BUTTONS
        item {
            val context = LocalContext.current
            val appId = "com.aistudio.oadrajputsamaj.kxmzpq"
            val playStoreReferralUrl = "https://play.google.com/store/apps/details?id=$appId&referrer=${user.referralCode}"

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onOpenDigitalIdCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("biodata_view_samaj_id_card_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalMaroon,
                        contentColor = BrightGold
                    ),
                    border = BorderStroke(1.8.dp, BrightGold)
                ) {
                    Text(
                        text = "🪪 डिजिटल पहचान पत्र देखें / डाउनलोड करें (View Samaj ID Card)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp,
                        color = BrightGold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onEditProfile,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("edit_profile_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                        border = BorderStroke(1.2.dp, HeritageGold)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("प्रोफाइल संपादित करें", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            val shareText = "॥ जय सती शिरोमणि माता जसमा ओडन ॥\n\n" +
                                "ओड राजपूत समाज के गौरवशाली इतिहास, १०३ पीढ़ी सूर्यवंश-रघुवंश वंशावली, डायरेक्टरी और सुरक्षित चैट से जुड़ने के लिए नीचे दिए गए लिंक से ऐप डाउनलोड करें:\n\n" +
                                "📲 प्ले स्टोर से डाउनलोड करें:\n" +
                                "$playStoreReferralUrl\n\n" +
                                "मेरा रेफरल कोड: ${user.referralCode}"

                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "समाज बंधुओं को आमंत्रित करें"))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("biodata_share_app_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, RoyalMaroon)
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = null,
                            tint = RoyalMaroon,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "बायो-डाटा / ऐप शेयर",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Direct Play Store Action Button inside Bio-Data Screen
                OutlinedButton(
                    onClick = {
                        val marketUri = Uri.parse("market://details?id=$appId&referrer=${user.referralCode}")
                        val webFallbackUri = Uri.parse(playStoreReferralUrl)
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, marketUri).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            })
                        } catch (_: ActivityNotFoundException) {
                            context.startActivity(Intent(Intent.ACTION_VIEW, webFallbackUri).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            })
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("profile_open_play_store_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.4.dp, HeritageGold),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SoftGoldCream,
                        contentColor = RoyalMaroon
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Open on Play Store",
                        tint = DeepSaffron,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "गूगल प्ले स्टोर पर खोलें ($appId)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = RoyalMaroon
                    )
                }
            }
        }

        // 3. SWITCH TO OTP LOGIN SCREEN PREVIEW CARD
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SoftGoldCream),
                border = BorderStroke(1.2.dp, HeritageGold)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PhoneAndroid,
                        contentDescription = null,
                        tint = DeepSaffron,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "मोबाइल नंबर + ओटीपी लॉगिन स्क्रीन",
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "माता जसमा के चित्र के साथ ऑनबोर्डिंग स्क्रीन देखें",
                            fontSize = 12.sp,
                            color = TextMutedBrown
                        )
                    }
                    OutlinedButton(
                        onClick = onPreviewOtpLoginScreen,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, RoyalMaroon)
                    ) {
                        Text("लॉगिन देखें", color = RoyalMaroon, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 4. GOOGLE PLAY DATA SAFETY: PRIVACY POLICY & ACCOUNT / DATA DELETION CARD
        item {
            AccountDeletionAndPrivacyComplianceCard(
                onOpenPrivacyPolicyDialog = onOpenPrivacyPolicy,
                onConfirmDeleteAccountAndData = onDeleteAccountAndData
            )
        }
    }
}

@Composable
private fun _BioSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        ),
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun _BioDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = TextMutedBrown,
            modifier = Modifier.weight(0.44f)
        )
        Text(
            text = value,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextDarkBrown,
            modifier = Modifier.weight(0.56f)
        )
    }
}

@Composable
private fun _GenderChangeRequestDialog(
    currentGender: MemberGender,
    onDismiss: () -> Unit,
    onSubmit: (requestedGender: MemberGender, reason: String) -> Unit
) {
    val targetGender = if (currentGender == MemberGender.MALE) MemberGender.FEMALE else MemberGender.MALE
    var reasonText by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.8.dp, HeritageGold),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("gender_change_request_dialog")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "जेंडर बदलाव अनुरोध",
                            tint = RoyalMaroon,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "जेंडर बदलाव अनुरोध",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "बंद करें",
                            tint = TextMutedBrown
                        )
                    }
                }

                Text(
                    text = "सुरक्षा नियम के कारण जेंडर सीधे नहीं बदला जा सकता। आपका अनुरोध सीधे सुपर एडमिन पैनल में सत्यापन हेतु भेजा जाएगा।",
                    fontSize = 12.sp,
                    color = TextMutedBrown,
                    lineHeight = 17.sp
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SoftGoldCream.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("वर्तमान जेंडर (Locked):", fontSize = 12.sp, color = TextMutedBrown)
                            Text(
                                text = currentGender.hindiLabel,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalMaroon
                            )
                        }
                        HorizontalDivider(color = HeritageGold.copy(alpha = 0.4f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("नया अनुरोधित जेंडर:", fontSize = 12.sp, color = TextMutedBrown)
                            Text(
                                text = targetGender.hindiLabel,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrivacyGreen
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = reasonText,
                    onValueChange = {
                        reasonText = it.take(400)
                        validationError = null
                    },
                    label = { Text("बदलाव का कारण (Reason) *") },
                    placeholder = { Text("उदा. प्रोफाइल बनाते समय गलती से गलत जेंडर चुन लिया गया था") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gender_change_reason_input")
                )

                if (validationError != null) {
                    Text(
                        text = validationError ?: "",
                        color = Color(0xFFC62828),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, HeritageGold),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cancel_gender_change_request_btn")
                    ) {
                        Text("रद्द करें", color = RoyalMaroon, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            if (reasonText.trim().length < 4) {
                                validationError = "कृपया बदलाव का स्पष्ट कारण दर्ज करें (कम से कम 4 अक्षर)।"
                                return@Button
                            }
                            onSubmit(targetGender, reasonText.trim())
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("submit_gender_change_request_btn")
                    ) {
                        Text(
                            text = "अनुरोध भेजें",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

