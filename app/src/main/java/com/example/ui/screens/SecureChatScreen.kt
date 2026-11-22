package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.AdminRole
import com.example.model.CallSession
import com.example.model.CallType
import com.example.model.ChatMessage
import com.example.model.ChatRoom
import com.example.model.ChatRoomType
import com.example.ui.components.PhonePrivacyShieldBanner
import com.example.ui.components.RoyalMemberAvatar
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

@Composable
fun SecureChatScreen(
    uiState: SamajUiState,
    onSelectSubTab: (Int) -> Unit,
    onOpenChatRoom: (String?) -> Unit,
    onSendMessage: (String) -> Unit,
    onStartDirectCall: (ChatRoom, CallType) -> Unit = { _, _ -> },
    onStartOrJoinGroupCall: (ChatRoom, CallType) -> Unit = { _, _ -> },
    onCreateRegionalGroup: (scopeType: String, stateName: String, districtName: String, title: String, subtitle: String) -> Unit = { _, _, _, _, _ -> },
    onDeleteRegionalGroup: (String) -> Unit = {}
) {
    val activeRoom = uiState.activeChatRoom

    if (activeRoom != null) {
        val liveGroupCall = uiState.liveGroupCallsByRoomId[activeRoom.chatId]
        _ActiveChatConversationView(
            room = activeRoom,
            currentUserId = uiState.currentUser.uid,
            liveGroupCall = liveGroupCall,
            onBack = { onOpenChatRoom(null) },
            onSendMessage = onSendMessage,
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
                items(displayedRooms, key = { it.chatId }) { room ->
                    val liveGroupCall = uiState.liveGroupCallsByRoomId[room.chatId]
                    _ChatRoomItemCard(
                        room = room,
                        liveGroupCall = liveGroupCall,
                        canDelete = canManageGroups && room.type == ChatRoomType.REGIONAL_GROUP,
                        onClick = { onOpenChatRoom(room.chatId) },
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

@Composable
private fun _ChatRoomItemCard(
    room: ChatRoom,
    liveGroupCall: CallSession?,
    canDelete: Boolean,
    onClick: () -> Unit,
    onVoiceCall: () -> Unit,
    onVideoCall: () -> Unit,
    onDeleteGroup: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(
            width = if (liveGroupCall != null) 1.8.dp else 1.1.dp,
            color = if (liveGroupCall != null) PrivacyGreen else HeritageGold
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (room.type == ChatRoomType.DIRECT_MESSAGE) {
                    RoyalMemberAvatar(
                        initials = room.peerMember?.avatarInitials ?: "ओ",
                        size = 46.dp,
                        isVerified = room.peerMember?.isVerifiedMember ?: false,
                        avatarStyleId = room.peerMember?.avatarStyleId ?: 0,
                        photoUrl = room.peerMember?.photoStatusLabel
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(colors = listOf(DeepMaroon, SaffronPrimary)))
                            .border(1.8.dp, HeritageGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = "Group Chat",
                            tint = BrightGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = room.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = room.lastMessageTime,
                            fontSize = 10.5.sp,
                            color = DeepSaffron,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Text(
                        text = room.subtitle,
                        fontSize = 11.5.sp,
                        color = TextMutedBrown,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = room.lastMessagePreview,
                        fontSize = 12.5.sp,
                        color = TextDarkBrown,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
            }

            if (liveGroupCall != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    onClick = {
                        if (liveGroupCall.callType == CallType.VIDEO) onVideoCall() else onVoiceCall()
                    },
                    color = PrivacyGreen,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.PhoneInTalk, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Text(
                                text = "🔴 लाइव ग्रुप ${liveGroupCall.callType.hindiLabel} (${liveGroupCall.activeParticipantUids.size} जुड़े)",
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Text(
                            text = "जुड़ें →",
                            color = BrightGold,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = SoftGoldCream,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.8.dp, HeritageGold)
                    ) {
                        Text(
                            text = room.regionBadge.ifBlank { if (room.type == ChatRoomType.REGIONAL_GROUP) "समाज ग्रुप" else "गुप्त चैट" },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (room.type == ChatRoomType.REGIONAL_GROUP && room.isAutoJoined) {
                        Surface(
                            color = PrivacyGreenTint,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.8.dp, PrivacyGreen)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PrivacyGreen, modifier = Modifier.size(11.dp))
                                Text(
                                    text = "ऑटो-जॉइन",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PrivacyGreen
                                )
                            }
                        }
                    }
                    if (room.type == ChatRoomType.REGIONAL_GROUP && room.memberCount > 0) {
                        Text(
                            text = "${room.memberCount} सदस्य",
                            fontSize = 10.sp,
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
    liveGroupCall: CallSession?,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onStartVoiceCall: () -> Unit,
    onStartVideoCall: () -> Unit
) {
    BackHandler {
        onBack()
    }

    var messageText by remember { mutableStateOf("") }
    var contactInfoNotice by remember { mutableStateOf<String?>(null) }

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
                    RoyalMemberAvatar(
                        initials = room.peerMember?.avatarInitials ?: "ग्रुप",
                        size = 38.dp,
                        isVerified = room.peerMember?.isVerifiedMember ?: false,
                        photoUrl = room.peerMember?.photoStatusLabel
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = room.title,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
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

        // 2. MESSAGES LIST
        LazyColumn(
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
                            text = "जय माता जसमा! बातचीत शुरू करने के लिए नीचे पहला संदेश भेजें।",
                            color = TextMutedBrown,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(room.messages, key = { it.id }) { msg ->
                    _ChatMessageBubble(
                        message = msg,
                        isMe = msg.senderId == currentUserId,
                        isGroup = room.type == ChatRoomType.REGIONAL_GROUP
                    )
                }
            }
        }

        // 3. MESSAGE INPUT COMPOSER BAR
        Surface(
            color = CardPureWhite,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, HeritageGold)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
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
                        Text("जय माता जसमा! संदेश लिखें...", fontSize = 13.5.sp)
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
    isGroup: Boolean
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
            border = BorderStroke(1.dp, HeritageGold)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                if (isGroup && !isMe) {
                    Text(
                        text = message.senderName,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
                Text(
                    text = message.text,
                    fontSize = 14.5.sp,
                    color = if (isMe) Color.White else TextDarkBrown
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = message.timeLabel,
                        fontSize = 10.5.sp,
                        color = if (isMe) SoftGoldCream else TextMutedBrown
                    )
                    if (isMe) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = "Read",
                            tint = SoftGoldCream,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}
