package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.model.AdminRole
import com.example.model.CallSession
import com.example.model.CallType
import com.example.model.ChatMediaType
import com.example.model.ChatMessage
import com.example.model.ChatRoom
import com.example.model.ChatRoomType
import com.example.ui.components.FullScreenProfileImageDialog
import com.example.ui.components.MemberVerificationBadge
import com.example.ui.components.PhonePrivacyShieldBanner
import com.example.ui.components.ProfileImageViewerPayload
import com.example.ui.components.RoyalMemberAvatar
import com.example.ui.components.SuperAdminIdentity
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
import java.io.File

@Composable
fun SecureChatScreen(
    uiState: SamajUiState,
    onSelectSubTab: (Int) -> Unit,
    onOpenChatRoom: (String?) -> Unit,
    onSendMessage: (String) -> Unit,
    onSendMediaMessage: (Uri, ChatMediaType, String) -> Unit = { _, _, _ -> },
    onStartDirectCall: (ChatRoom, CallType) -> Unit = { _, _ -> },
    onStartOrJoinGroupCall: (ChatRoom, CallType) -> Unit = { _, _ -> },
    onCreateRegionalGroup: (scopeType: String, stateName: String, districtName: String, title: String, subtitle: String) -> Unit = { _, _, _, _, _ -> },
    onDeleteRegionalGroup: (String) -> Unit = {},
    onReportChat: (contentType: String, contentId: String, authorName: String, reason: String) -> Unit = { _, _, _, _ -> },
    onBlockChatUser: (userId: String, userName: String) -> Unit = { _, _ -> }
) {
    val activeRoom = uiState.activeChatRoom

    if (activeRoom != null) {
        val liveGroupCall = uiState.liveGroupCallsByRoomId[activeRoom.chatId]
        _ActiveChatConversationView(
            room = activeRoom,
            currentUserId = uiState.firebaseAuthUid?.takeIf { it.isNotBlank() } ?: uiState.currentUser.uid,
            verifiedSuperAdminUid = uiState.verifiedSuperAdminUid,
            blueTickMemberIds = uiState.activeBlueTickMemberUids,
            isUploadingMedia = uiState.isUploadingChatMedia,
            liveGroupCall = liveGroupCall,
            onBack = { onOpenChatRoom(null) },
            onSendMessage = onSendMessage,
            onSendMediaMessage = onSendMediaMessage,
            onStartVoiceCall = {
                if (activeRoom.type == ChatRoomType.REGIONAL_GROUP) {
                    onStartOrJoinGroupCall(activeRoom, CallType.AUDIO)
                } else {
                    onStartDirectCall(activeRoom, CallType.AUDIO)
                }
            },
            onStartVideoCall = {
                if (activeRoom.type == ChatRoomType.REGIONAL_GROUP) {
                    onStartOrJoinGroupCall(activeRoom, CallType.VIDEO)
                } else {
                    onStartDirectCall(activeRoom, CallType.VIDEO)
                }
            },
            onReportChat = { reason ->
                val targetType = if (activeRoom.type == ChatRoomType.REGIONAL_GROUP) "GROUP_CHAT" else "DIRECT_CHAT"
                onReportChat(targetType, activeRoom.chatId, activeRoom.title, reason)
            },
            onBlockChatPeer = {
                val peerId = activeRoom.peerMember?.uid.orEmpty()
                val peerName = activeRoom.peerMember?.fullName ?: activeRoom.title
                onBlockChatUser(peerId, peerName)
                onOpenChatRoom(null)
            }
        )
    } else {
        _ChatInboxListView(
            uiState = uiState,
            onSelectSubTab = onSelectSubTab,
            onOpenChatRoom = onOpenChatRoom,
            onStartDirectCall = onStartDirectCall,
            onStartOrJoinGroupCall = onStartOrJoinGroupCall,
            onCreateRegionalGroup = onCreateRegionalGroup,
            onDeleteRegionalGroup = onDeleteRegionalGroup
        )
    }
}

@Composable
private fun _ChatInboxListView(
    uiState: SamajUiState,
    onSelectSubTab: (Int) -> Unit,
    onOpenChatRoom: (String?) -> Unit,
    onStartDirectCall: (ChatRoom, CallType) -> Unit,
    onStartOrJoinGroupCall: (ChatRoom, CallType) -> Unit,
    onCreateRegionalGroup: (scopeType: String, stateName: String, districtName: String, title: String, subtitle: String) -> Unit,
    onDeleteRegionalGroup: (String) -> Unit
) {
    val directRooms = uiState.chatRooms.filter { it.type == ChatRoomType.DIRECT_MESSAGE }
    val groupRooms = uiState.chatRooms.filter { it.type == ChatRoomType.REGIONAL_GROUP }
    val displayedRooms = if (uiState.selectedChatSubTab == 0) directRooms else groupRooms
    val canManageGroups = uiState.isAdminLoggedIn || uiState.adminRole != AdminRole.NONE
    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var fullScreenProfileImage by remember { mutableStateOf<ProfileImageViewerPayload?>(null) }
    val inboxContext = LocalContext.current

    fullScreenProfileImage?.let { viewer ->
        FullScreenProfileImageDialog(
            imageUrl = viewer.imageUrl,
            userName = viewer.userName,
            onDismiss = { fullScreenProfileImage = null }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryBackground)
    ) {
        // 1. TOP SUB-TABS (1-ON-1 SECRET CHATS vs STATE/DISTRICT GROUPS) + PRIVACY SHIELD
        Surface(
            color = CardPureWhite,
            shadowElevation = 3.dp,
            border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SoftGoldCream)
                        .border(1.4.dp, HeritageGold, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val tabs = listOf(
                        "व्यक्तिगत चैट (${directRooms.size})",
                        "राज्य / ज़िला ग्रुप (${groupRooms.size})"
                    )
                    tabs.forEachIndexed { idx, title ->
                        val selected = uiState.selectedChatSubTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) SaffronPrimary else Color.Transparent)
                                .clickable { onSelectSubTab(idx) }
                                .padding(vertical = 9.dp)
                                .testTag("chat_subtab_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                color = if (selected) Color.White else RoyalMaroon,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                PhonePrivacyShieldBanner(
                    text = if (uiState.selectedChatSubTab == 0) {
                        "सुरक्षित चैट व इन-ऐप वॉइस/वीडियो कॉल: बिना मोबाइल नंबर दिखाए समाज बंधुओं से जुड़ें।"
                    } else {
                        val uState = uiState.currentUser.state.ifBlank { "सेट नहीं" }
                        val uDist = uiState.currentUser.district.ifBlank { "सेट नहीं" }
                        "ऑटो-जॉइन सक्रिय: राज्य ($uState) व ज़िला ($uDist) के समाज ग्रुप स्वतः जुड़ते हैं — ग्रुप वॉइस/वीडियो कॉल उपलब्ध!"
                    }
                )

                if (uiState.selectedChatSubTab == 1 && canManageGroups) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { showCreateGroupDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("chat_create_regional_group_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "नया राज्य / ज़िला समाज ग्रुप बनाएं (Admin)",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // 2. CHAT ROOM LIST
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("chat_room_list"),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            if (displayedRooms.isEmpty()) {
                item {
                    com.example.ui.components.SamajEmptyStateCard(
                        titleHindi = "अभी कोई जानकारी उपलब्ध नहीं है",
                        subtitleHindi = if (uiState.selectedChatSubTab == 0) {
                            "डायरेक्टरी से किसी भी समाज बंधु को चुनकर सुरक्षित चैट या वॉइस/वीडियो कॉल प्रारंभ करें।"
                        } else {
                            "प्रोफाइल में अपना राज्य व ज़िला सहेजें — आप स्वतः अपने प्रदेश और ज़िला समाज ग्रुप में जुड़ जाएंगे।"
                        }
                    )
                }
            } else {
                items(
                    items = displayedRooms,
                    key = { it.chatId },
                    contentType = { it.type.name }
                ) { room ->
                    val liveGroupCall = uiState.liveGroupCallsByRoomId[room.chatId]
                    val currentUid = uiState.firebaseAuthUid?.takeIf { it.isNotBlank() } ?: uiState.currentUser.uid
                    _ChatRoomItemCard(
                        room = room,
                        isSuperAdminPeer = SuperAdminIdentity.isSuperAdminDirectChatPeer(
                            room = room,
                            currentUserId = currentUid,
                            verifiedSuperAdminUid = uiState.verifiedSuperAdminUid
                        ),
                        isBlueTickPeer = isBlueTickDirectChatPeer(
                            room = room,
                            currentUserId = currentUid,
                            blueTickMemberIds = uiState.activeBlueTickMemberUids
                        ),
                        liveGroupCall = liveGroupCall,
                        canDelete = canManageGroups && room.type == ChatRoomType.REGIONAL_GROUP,
                        onClick = { onOpenChatRoom(room.chatId) },
                        onPeerAvatarClick = {
                            if (room.type == ChatRoomType.DIRECT_MESSAGE) {
                                openProfileImageViewer(
                                    context = inboxContext,
                                    imageUrl = room.peerMember?.photoStatusLabel,
                                    userName = room.peerMember?.fullName ?: room.title
                                ) { fullScreenProfileImage = it }
                            }
                        },
                        onVoiceCall = {
                            if (room.type == ChatRoomType.REGIONAL_GROUP) {
                                onStartOrJoinGroupCall(room, CallType.AUDIO)
                            } else {
                                onStartDirectCall(room, CallType.AUDIO)
                            }
                        },
                        onVideoCall = {
                            if (room.type == ChatRoomType.REGIONAL_GROUP) {
                                onStartOrJoinGroupCall(room, CallType.VIDEO)
                            } else {
                                onStartDirectCall(room, CallType.VIDEO)
                            }
                        },
                        onDeleteGroup = { onDeleteRegionalGroup(room.chatId) }
                    )
                }
            }
        }
    }

    if (showCreateGroupDialog) {
        _CreateRegionalGroupDialog(
            defaultState = uiState.adminState.ifBlank { uiState.currentUser.state.ifBlank { "राजस्थान" } },
            defaultDistrict = uiState.adminDistrict.ifBlank { uiState.currentUser.district },
            defaultScope = if (uiState.adminRole == AdminRole.STATE_ADMIN) "STATE" else "DISTRICT",
            onDismiss = { showCreateGroupDialog = false },
            onCreate = { scope, st, dist, title, subtitle ->
                onCreateRegionalGroup(scope, st, dist, title, subtitle)
                showCreateGroupDialog = false
            }
        )
    }
}

private fun isBlueTickDirectChatPeer(
    room: ChatRoom,
    currentUserId: String,
    blueTickMemberIds: Set<String>
): Boolean {
    if (room.type != ChatRoomType.DIRECT_MESSAGE) return false
    val peer = room.peerMember
    if (peer != null) {
        return peer.isBlueTickActive() || peer.uid in blueTickMemberIds
    }
    val otherPeerUid = room.participantUids.firstOrNull {
        it.isNotBlank() && it != currentUserId
    } ?: return false
    return otherPeerUid in blueTickMemberIds
}

@Composable
private fun _ChatRoomItemCard(
    room: ChatRoom,
    isSuperAdminPeer: Boolean = false,
    isBlueTickPeer: Boolean = false,
    liveGroupCall: CallSession?,
    canDelete: Boolean,
    onClick: () -> Unit,
    onPeerAvatarClick: () -> Unit = {},
    onVoiceCall: () -> Unit,
    onVideoCall: () -> Unit,
    onDeleteGroup: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(
            width = if (liveGroupCall != null) 1.6.dp else 1.dp,
            color = if (liveGroupCall != null) PrivacyGreen else HeritageGold.copy(alpha = 0.8f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (room.type == ChatRoomType.DIRECT_MESSAGE) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable { onPeerAvatarClick() }
                            .testTag("chat_inbox_avatar_${room.chatId}")
                    ) {
                        RoyalMemberAvatar(
                            initials = room.peerMember?.avatarInitials ?: "ओ",
                            size = 40.dp,
                            isVerified = room.peerMember?.isVerifiedMember ?: false,
                            avatarStyleId = room.peerMember?.avatarStyleId ?: 0,
                            photoUrl = room.peerMember?.photoStatusLabel
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(colors = listOf(DeepMaroon, SaffronPrimary)))
                            .border(1.5.dp, HeritageGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = "Group Chat",
                            tint = BrightGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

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
                                text = room.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            MemberVerificationBadge(
                                isSuperAdmin = isSuperAdminPeer,
                                hasBlueTick = isBlueTickPeer,
                                iconSize = 13.dp,
                                superAdminTestTag = "chat_list_super_admin_badge_${room.chatId}",
                                blueTickTestTag = "chat_list_blue_tick_badge_${room.chatId}"
                            )
                        }
                        Text(
                            text = room.lastMessageTime,
                            fontSize = 10.sp,
                            color = DeepSaffron,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Text(
                        text = room.subtitle,
                        fontSize = 11.sp,
                        color = TextMutedBrown,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = room.lastMessagePreview,
                        fontSize = 11.5.sp,
                        color = TextDarkBrown,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            if (liveGroupCall != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    onClick = {
                        if (liveGroupCall.callType == CallType.VIDEO) onVideoCall() else onVoiceCall()
                    },
                    color = PrivacyGreen,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Default.PhoneInTalk, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Text(
                                text = "🔴 लाइव ग्रुप ${liveGroupCall.callType.hindiLabel} (${liveGroupCall.activeParticipantUids.size} जुड़े)",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Text(
                            text = "जुड़ें →",
                            color = BrightGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    val badgeText = room.regionBadge.ifBlank { if (room.type == ChatRoomType.REGIONAL_GROUP) "समाज ग्रुप" else "गुप्त चैट" }
                    val shortBadge = if (badgeText.contains("•")) badgeText.substringAfter("•").trim() else badgeText
                    Surface(
                        color = SoftGoldCream,
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(0.6.dp, HeritageGold)
                    ) {
                        Text(
                            text = shortBadge,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.5.dp)
                        )
                    }
                    if (room.type == ChatRoomType.REGIONAL_GROUP && room.isAutoJoined) {
                        Surface(
                            color = PrivacyGreenTint,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(0.6.dp, PrivacyGreen)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PrivacyGreen, modifier = Modifier.size(10.dp))
                                Text(
                                    text = "ऑटो-जॉइन",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PrivacyGreen
                                )
                            }
                        }
                    }
                    if (room.type == ChatRoomType.REGIONAL_GROUP && room.memberCount > 0) {
                        Text(
                            text = "${room.memberCount} सदस्य",
                            fontSize = 9.5.sp,
                            color = TextMutedBrown,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Quick Voice & Video Call Icons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onVoiceCall,
                        shape = CircleShape,
                        color = PrivacyGreenTint,
                        border = BorderStroke(1.dp, PrivacyGreen),
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("chat_card_voice_call_${room.chatId}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "वॉइस कॉल",
                                tint = PrivacyGreen,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                    Surface(
                        onClick = onVideoCall,
                        shape = CircleShape,
                        color = SoftGoldCream,
                        border = BorderStroke(1.dp, RoyalMaroon),
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("chat_card_video_call_${room.chatId}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Videocam,
                                contentDescription = "वीडियो कॉल",
                                tint = RoyalMaroon,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                    if (canDelete) {
                        IconButton(
                            onClick = onDeleteGroup,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "ग्रुप हटाएं",
                                tint = Color(0xFFC62828),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun _ActiveChatConversationView(
    room: ChatRoom,
    currentUserId: String,
    verifiedSuperAdminUid: String = SuperAdminIdentity.OFFICIAL_SUPER_ADMIN_UID,
    blueTickMemberIds: Set<String> = emptySet(),
    isUploadingMedia: Boolean,
    liveGroupCall: CallSession?,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onSendMediaMessage: (Uri, ChatMediaType, String) -> Unit,
    onStartVoiceCall: () -> Unit,
    onStartVideoCall: () -> Unit,
    onReportChat: (String) -> Unit = {},
    onBlockChatPeer: () -> Unit = {}
) {
    BackHandler {
        onBack()
    }

    val context = LocalContext.current
    var messageText by remember { mutableStateOf("") }
    var contactInfoNotice by remember { mutableStateOf<String?>(null) }
    var previewImageUrl by remember { mutableStateOf<String?>(null) }
    var playingVideoUrl by remember { mutableStateOf<String?>(null) }
    var pendingCameraImageUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraAction by remember { mutableStateOf<String?>(null) } // "PHOTO" or "VIDEO"
    var pendingCameraVideoUri by remember { mutableStateOf<Uri?>(null) }
    val listState = rememberLazyListState()

    // Auto-scroll to newest real-time message immediately on arrival
    LaunchedEffect(room.messages.size) {
        if (room.messages.isNotEmpty()) {
            listState.animateScrollToItem(room.messages.lastIndex)
        }
    }

    // Zero-permission Android Photo Picker for Gallery Images
    val galleryImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val caption = messageText.trim()
            messageText = ""
            onSendMediaMessage(uri, ChatMediaType.IMAGE, caption)
        }
    }

    // Zero-permission Android Photo Picker for Gallery Videos
    val galleryVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val caption = messageText.trim()
            messageText = ""
            onSendMediaMessage(uri, ChatMediaType.VIDEO, caption)
        }
    }

    // Camera Photo Capture via FileProvider
    val cameraPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraImageUri
        pendingCameraImageUri = null
        if (success && uri != null) {
            val caption = messageText.trim()
            messageText = ""
            onSendMediaMessage(uri, ChatMediaType.IMAGE, caption)
        }
    }

    // Camera Video Capture via FileProvider
    val cameraVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        val uri = pendingCameraVideoUri
        pendingCameraVideoUri = null
        if (success && uri != null) {
            val caption = messageText.trim()
            messageText = ""
            onSendMediaMessage(uri, ChatMediaType.VIDEO, caption)
        }
    }

    fun launchCameraPhoto() {
        val dir = File(context.cacheDir, "chat_media").apply { mkdirs() }
        val file = File(dir, "cam_img_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        pendingCameraImageUri = uri
        cameraPhotoLauncher.launch(uri)
    }

    fun launchCameraVideo() {
        val dir = File(context.cacheDir, "chat_media").apply { mkdirs() }
        val file = File(dir, "cam_vid_${System.currentTimeMillis()}.mp4")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        pendingCameraVideoUri = uri
        cameraVideoLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val action = pendingCameraAction
        pendingCameraAction = null
        if (granted) {
            if (action == "VIDEO") launchCameraVideo() else launchCameraPhoto()
        } else {
            Toast.makeText(context, "कैमरा अनुमति आवश्यक है — आप गैलरी से फ़ोटो/वीडियो भेज सकते हैं।", Toast.LENGTH_SHORT).show()
        }
    }

    fun requestCameraAndCapture(kind: String) {
        val hasCameraPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasCameraPerm) {
            if (kind == "VIDEO") launchCameraVideo() else launchCameraPhoto()
        } else {
            pendingCameraAction = kind
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var fullScreenProfileImage by remember { mutableStateOf<ProfileImageViewerPayload?>(null) }

    fullScreenProfileImage?.let { viewer ->
        FullScreenProfileImageDialog(
            imageUrl = viewer.imageUrl,
            userName = viewer.userName,
            onDismiss = { fullScreenProfileImage = null }
        )
    }

    // Full-screen Image Preview Dialog
    if (previewImageUrl != null) {
        Dialog(
            onDismissRequest = { previewImageUrl = null },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.94f))
                    .clickable { previewImageUrl = null },
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.runtime.DisposableEffect(previewImageUrl) {
                    onDispose {
                        com.example.SamajApplication.releaseMemoryCaches(context, clearAds = false)
                    }
                }
                val fullScreenModel = remember(previewImageUrl) {
                    com.example.ui.components.buildBoundedImageRequest(
                        context = context,
                        url = previewImageUrl.orEmpty(),
                        maxWidthPx = 1080,
                        maxHeightPx = 1080,
                        preferRgb565 = true
                    )
                }
                AsyncImage(
                    model = fullScreenModel,
                    contentDescription = "Full Image",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .displayCutoutPadding()
                        .padding(12.dp)
                )
                IconButton(
                    onClick = { previewImageUrl = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .displayCutoutPadding()
                        .padding(16.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }

    // Full-screen In-App Video Player Dialog (Lifecycle-safe VideoView cleanup on pause/stop/dismiss)
    if (playingVideoUrl != null) {
        val videoLifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
        var videoViewRef by remember(playingVideoUrl) { mutableStateOf<VideoView?>(null) }

        androidx.compose.runtime.DisposableEffect(videoLifecycleOwner, playingVideoUrl) {
            val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                when (event) {
                    androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> runCatching { videoViewRef?.pause() }
                    androidx.lifecycle.Lifecycle.Event.ON_STOP -> runCatching {
                        videoViewRef?.stopPlayback()
                        videoViewRef?.suspend()
                    }
                    else -> Unit
                }
            }
            videoLifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                videoLifecycleOwner.lifecycle.removeObserver(observer)
                runCatching {
                    videoViewRef?.stopPlayback()
                    videoViewRef?.suspend()
                }
                videoViewRef = null
                com.example.SamajApplication.releaseMemoryCaches(context, clearAds = false)
            }
        }

        Dialog(
            onDismissRequest = { playingVideoUrl = null },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            BackHandler { playingVideoUrl = null }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            val controller = MediaController(ctx)
                            controller.setAnchorView(this)
                            setMediaController(controller)
                            setVideoURI(Uri.parse(playingVideoUrl))
                            setOnPreparedListener { mp ->
                                mp.isLooping = false
                                start()
                            }
                            setOnErrorListener { _, _, _ ->
                                Toast.makeText(ctx, "वीडियो लोड करने में समस्या हुई।", Toast.LENGTH_SHORT).show()
                                true
                            }
                            videoViewRef = this
                        }
                    },
                    onRelease = { vv ->
                        runCatching {
                            vv.stopPlayback()
                            vv.suspend()
                        }
                        if (videoViewRef === vv) {
                            videoViewRef = null
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                )
                IconButton(
                    onClick = { playingVideoUrl = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .displayCutoutPadding()
                        .padding(16.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                        .testTag("chat_video_player_close_btn")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close Video", tint = Color.White)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryBackground)
    ) {
        // 1. CONVERSATION HEADER WITH BACK BUTTON & REAL VOICE / LIVE VIDEO CALL BUTTONS
        Surface(
            color = RoyalMaroon,
            shadowElevation = 4.dp
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Chats",
                            tint = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(enabled = room.type == ChatRoomType.DIRECT_MESSAGE) {
                                openProfileImageViewer(
                                    context = context,
                                    imageUrl = room.peerMember?.photoStatusLabel,
                                    userName = room.peerMember?.fullName ?: room.title
                                ) { payload ->
                                    fullScreenProfileImage = payload
                                }
                            }
                            .testTag("chat_header_avatar_button")
                    ) {
                        RoyalMemberAvatar(
                            initials = room.peerMember?.avatarInitials ?: "ग्रुप",
                            size = 38.dp,
                            isVerified = room.peerMember?.isVerifiedMember ?: false,
                            photoUrl = room.peerMember?.photoStatusLabel
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        val isPeerSuperAdmin = SuperAdminIdentity.isSuperAdminDirectChatPeer(
                            room = room,
                            currentUserId = currentUserId,
                            verifiedSuperAdminUid = verifiedSuperAdminUid
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = room.title,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            val isPeerBlueTick = isBlueTickDirectChatPeer(
                                room = room,
                                currentUserId = currentUserId,
                                blueTickMemberIds = blueTickMemberIds
                            )
                            MemberVerificationBadge(
                                isSuperAdmin = isPeerSuperAdmin,
                                hasBlueTick = isPeerBlueTick,
                                iconSize = 13.dp,
                                onDarkBackground = true,
                                superAdminTestTag = "chat_header_super_admin_badge_${room.chatId}",
                                blueTickTestTag = "chat_header_blue_tick_badge_${room.chatId}"
                            )
                        }
                        Text(
                            text = if (room.type == ChatRoomType.REGIONAL_GROUP && room.memberCount > 0) {
                                "${room.memberCount} सदस्य • ${room.regionBadge}"
                            } else {
                                room.subtitle
                            },
                            color = SoftGoldCream,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Real In-App Voice Call Button
                    IconButton(
                        onClick = onStartVoiceCall,
                        modifier = Modifier.testTag("chat_header_voice_call_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "वॉइस कॉल करें",
                            tint = BrightGold
                        )
                    }

                    // Real In-App Live Video Call Button
                    IconButton(
                        onClick = onStartVideoCall,
                        modifier = Modifier.testTag("chat_header_video_call_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Videocam,
                            contentDescription = "वीडियो कॉल करें",
                            tint = BrightGold
                        )
                    }

                    if (room.type == ChatRoomType.DIRECT_MESSAGE && room.peerMember != null) {
                        val peer = room.peerMember
                        IconButton(
                            onClick = {
                                contactInfoNotice = if (peer.allowDirectCall || peer.allowWhatsApp) {
                                    "${peer.fullName} जी ने संपर्क अनुमति दी है: ${peer.publicPhoneIfAllowed}"
                                } else {
                                    "${peer.fullName} जी ने अपना मोबाइल नंबर गोपनीय रखा है। आप यहीं से सुरक्षित इन-ऐप वॉइस/वीडियो कॉल कर सकते हैं।"
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Contact Privacy Status",
                                tint = SoftGoldCream,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    // UGC Safety & Reporting Menu for Direct / Group Conversations
                    com.example.ui.components.UgcThreeDotsMenuButton(
                        targetContentLabel = "चैट: ${room.title}",
                        targetUserName = room.peerMember?.fullName ?: room.title,
                        onReportSubmitted = onReportChat,
                        onBlockUserConfirmed = onBlockChatPeer,
                        iconTint = Color.White,
                        containerColor = Color.Transparent,
                        testTagPrefix = "chat_ugc_menu_${room.chatId}"
                    )
                }

                // Active Live Group Call Join Bar
                if (liveGroupCall != null) {
                    Surface(
                        onClick = {
                            if (liveGroupCall.callType == CallType.VIDEO) onStartVideoCall() else onStartVoiceCall()
                        },
                        color = PrivacyGreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_active_group_call_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.PhoneInTalk, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "🟢 लाइव ग्रुप ${liveGroupCall.callType.hindiLabel} चल रही है (${liveGroupCall.activeParticipantUids.size} सदस्य)",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = "जुड़ें (Join)",
                                color = BrightGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // Privacy Status Strip inside Conversation
                Surface(
                    color = PrivacyGreenTint,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = PrivacyGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = contactInfoNotice
                                ?: if (room.type == ChatRoomType.REGIONAL_GROUP) {
                                    "आधिकारिक क्षेत्रीय समाज ग्रुप • ऊपर कॉल/वीडियो आइकन से ग्रुप कॉल करें।"
                                } else {
                                    "सुरक्षित चैट व कॉल: आपका मोबाइल नंबर गुप्त है — ऊपर से सीधे वॉइस या वीडियो कॉल करें।"
                                },
                            fontSize = 11.sp,
                            color = PrivacyGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // 2. MESSAGES LIST (Auto-scrolls live on incoming messages)
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (room.messages.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "जय माता जसमा! बातचीत शुरू करने के लिए नीचे संदेश, फ़ोटो या वीडियो भेजें।",
                            color = TextMutedBrown,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(
                    items = room.messages,
                    key = { it.id },
                    contentType = { msg -> "${msg.mediaType.name}_${msg.senderId == currentUserId}" }
                ) { msg ->
                    _ChatMessageBubble(
                        message = msg,
                        isMe = msg.senderId == currentUserId,
                        isGroup = room.type == ChatRoomType.REGIONAL_GROUP,
                        isSuperAdminSender = SuperAdminIdentity.isSuperAdminUid(msg.senderId, verifiedSuperAdminUid),
                        isBlueTickSender = msg.senderId in blueTickMemberIds,
                        onOpenImage = { url -> previewImageUrl = url },
                        onPlayVideo = { url -> playingVideoUrl = url }
                    )
                }
            }
        }

        // 3. MESSAGE & MEDIA (IMAGE / VIDEO / CAMERA) COMPOSER BAR
        Surface(
            color = CardPureWhite,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, HeritageGold)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (isUploadingMedia) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = SaffronPrimary,
                        trackColor = SoftGoldCream
                    )
                }
                // Quick Media Action Chips (Gallery Photo, Gallery Video, Camera Photo)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            if (!isUploadingMedia) {
                                galleryImagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = SoftGoldCream,
                        border = BorderStroke(1.dp, HeritageGold),
                        modifier = Modifier.testTag("chat_pick_image_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "फ़ोटो भेजें",
                                tint = SaffronPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "फ़ोटो",
                                color = RoyalMaroon,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            if (!isUploadingMedia) {
                                galleryVideoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = SoftGoldCream,
                        border = BorderStroke(1.dp, HeritageGold),
                        modifier = Modifier.testTag("chat_pick_video_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VideoLibrary,
                                contentDescription = "वीडियो भेजें",
                                tint = RoyalMaroon,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "वीडियो",
                                color = RoyalMaroon,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            if (!isUploadingMedia) {
                                requestCameraAndCapture("PHOTO")
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = SoftGoldCream,
                        border = BorderStroke(1.dp, HeritageGold),
                        modifier = Modifier.testTag("chat_camera_photo_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "कैमरा फ़ोटो",
                                tint = DeepSaffron,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "कैमरा",
                                color = RoyalMaroon,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .imePadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input"),
                        placeholder = {
                            Text("जय माता जसमा! संदेश या कैप्शन लिखें...", fontSize = 13.sp)
                        },
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SaffronPrimary,
                            unfocusedBorderColor = HeritageGold
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (messageText.isNotBlank()) {
                                onSendMessage(messageText)
                                messageText = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SaffronPrimary)
                            .testTag("chat_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send Message",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun _CreateRegionalGroupDialog(
    defaultState: String,
    defaultDistrict: String,
    defaultScope: String,
    onDismiss: () -> Unit,
    onCreate: (scopeType: String, stateName: String, districtName: String, title: String, subtitle: String) -> Unit
) {
    var scopeType by remember { mutableStateOf(defaultScope) }
    var stateInput by remember { mutableStateOf(defaultState) }
    var districtInput by remember { mutableStateOf(defaultDistrict) }
    var titleInput by remember { mutableStateOf("") }
    var subtitleInput by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CardPureWhite,
            border = BorderStroke(1.8.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "🏛️ नया राज्य / ज़िला समाज ग्रुप बनाएं",
                    color = RoyalMaroon,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
                Text(
                    text = "चयनित राज्य या ज़िले के सभी सदस्य अपनी प्रोफाइल लोकेशन के आधार पर स्वतः इस ग्रुप में जुड़ जाएंगे।",
                    color = TextMutedBrown,
                    fontSize = 11.5.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = scopeType == "STATE",
                        onClick = { scopeType = "STATE" },
                        label = { Text("🏛️ राज्य ग्रुप (State)", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalMaroon,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = scopeType == "DISTRICT",
                        onClick = { scopeType = "DISTRICT" },
                        label = { Text("📍 ज़िला ग्रुप (District)", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaffronPrimary,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = stateInput,
                    onValueChange = { stateInput = it },
                    label = { Text("राज्य का नाम (State) *") },
                    placeholder = { Text("उदा. राजस्थान / गुजरात / हरियाणा") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                if (scopeType == "DISTRICT") {
                    OutlinedTextField(
                        value = districtInput,
                        onValueChange = { districtInput = it },
                        label = { Text("ज़िले का नाम (District) *") },
                        placeholder = { Text("उदा. जयपुर / जोधपुर / पाटण") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text("ग्रुप का नाम (वैकल्पिक)") },
                    placeholder = {
                        Text(
                            if (scopeType == "STATE") "उदा. राजस्थान प्रदेश ओड राजपूत समाज"
                            else "उदा. जयपुर ज़िला ओड राजपूत समाज"
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = subtitleInput,
                    onValueChange = { subtitleInput = it },
                    label = { Text("ग्रुप विवरण / उद्देश्य (वैकल्पिक)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("रद्द करें")
                    }
                    Button(
                        onClick = {
                            if (stateInput.isNotBlank() && (scopeType == "STATE" || districtInput.isNotBlank())) {
                                onCreate(scopeType, stateInput, districtInput, titleInput, subtitleInput)
                            }
                        },
                        enabled = stateInput.isNotBlank() && (scopeType == "STATE" || districtInput.isNotBlank()),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("confirm_create_regional_group_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                    ) {
                        Text("ग्रुप बनाएं", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun _ChatMessageBubble(
    message: ChatMessage,
    isMe: Boolean,
    isGroup: Boolean,
    isSuperAdminSender: Boolean = false,
    isBlueTickSender: Boolean = false,
    onOpenImage: (String) -> Unit,
    onPlayVideo: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isMe) 16.dp else 4.dp,
                bottomEnd = if (isMe) 4.dp else 16.dp
            ),
            color = if (isMe) SaffronPrimary else CardPureWhite,
            border = BorderStroke(1.dp, HeritageGold),
            modifier = Modifier.widthIn(max = 290.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
            ) {
                val cleanSenderName = message.senderName.trim().ifBlank {
                    if (isMe) "आप" else "समाज सदस्य"
                }
                val displaySenderName = if (isMe) {
                    if (cleanSenderName == "आप") "आप" else "आप • $cleanSenderName"
                } else {
                    cleanSenderName
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(bottom = 3.dp)
                ) {
                    Text(
                        text = displaySenderName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isMe) BrightGold else RoyalMaroon,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .testTag("chat_msg_sender_${message.id}")
                    )
                    MemberVerificationBadge(
                        isSuperAdmin = isSuperAdminSender,
                        hasBlueTick = isBlueTickSender,
                        iconSize = 11.dp,
                        onDarkBackground = isMe,
                        superAdminTestTag = "chat_msg_super_admin_badge_${message.id}",
                        blueTickTestTag = "chat_msg_blue_tick_badge_${message.id}"
                    )
                }

                val resolvedChatImageUrl = remember(message.mediaType, message.mediaUrl, message.text) {
                    when {
                        message.mediaType == ChatMediaType.IMAGE && com.example.ui.components.isRenderableMediaUrl(message.mediaUrl) ->
                            message.mediaUrl
                        message.mediaUrl.isBlank() ->
                            com.example.ui.components.MediaTextSanitizer.extractEmbeddedImageDataUri(message.text).orEmpty()
                        else -> ""
                    }
                }
                val cleanChatText = remember(message.text) {
                    com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(message.text)
                }

                // REAL IMAGE MESSAGE PREVIEW (Clickable for Full-Screen Zoom)
                if (resolvedChatImageUrl.isNotBlank()) {
                    com.example.ui.components.RobustRemoteMediaImage(
                        url = resolvedChatImageUrl,
                        contentDescription = "Shared Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 140.dp, max = 230.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, HeritageGold.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                            .clickable { onOpenImage(resolvedChatImageUrl) }
                            .testTag("chat_image_bubble_${message.id}")
                    )
                    if (cleanChatText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }

                // REAL VIDEO MESSAGE CARD (Tap to Play Inside App)
                if (message.mediaType == ChatMediaType.VIDEO && message.mediaUrl.isNotBlank()) {
                    Surface(
                        onClick = { onPlayVideo(message.mediaUrl) },
                        shape = RoundedCornerShape(12.dp),
                        color = DeepMaroon,
                        border = BorderStroke(1.2.dp, BrightGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                            .testTag("chat_video_bubble_${message.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(DeepMaroon, RoyalMaroon.copy(alpha = 0.92f))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayCircleFilled,
                                    contentDescription = "वीडियो चलाएं",
                                    tint = BrightGold,
                                    modifier = Modifier.size(46.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "🎬 वीडियो चलाएं (Play Video)",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                    if (cleanChatText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }

                if (cleanChatText.isNotBlank()) {
                    com.example.ui.components.ExpandableSamajText(
                        text = cleanChatText,
                        color = if (isMe) Color.White else TextDarkBrown,
                        fontSize = 14.5.sp,
                        lineHeight = 20.sp,
                        collapsedMaxLines = 6,
                        expandLabelColor = if (isMe) BrightGold else DeepSaffron,
                        testTag = "chat_msg_expand_${message.id}"
                    )
                }

                Spacer(modifier = Modifier.height(5.dp))
                val isSeen = message.isSeenByOther(message.senderId)
                val seenOthersCount = message.seenOthersCount(message.senderId)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = message.timeLabel.ifBlank { "अभी" },
                        fontSize = 10.5.sp,
                        color = if (isMe) SoftGoldCream else TextMutedBrown,
                        modifier = Modifier.testTag("chat_msg_time_${message.id}")
                    )
                    if (isMe) {
                        Spacer(modifier = Modifier.width(5.dp))
                        if (isSeen) {
                            Surface(
                                color = Color.White.copy(alpha = 0.94f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("chat_msg_seen_tick_${message.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DoneAll,
                                        contentDescription = "देखा गया (Seen)",
                                        tint = Color(0xFF0288D1),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    if (isGroup && seenOthersCount > 0) {
                                        Text(
                                            text = "$seenOthersCount",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF0288D1)
                                        )
                                    }
                                }
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = "भेजा गया (Sent)",
                                tint = SoftGoldCream.copy(alpha = 0.9f),
                                modifier = Modifier
                                    .size(14.dp)
                                    .testTag("chat_msg_unseen_tick_${message.id}")
                            )
                        }
                    }
                }
            }
        }
    }
}
