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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
    onSendMessage: (String) -> Unit
) {
    val activeRoom = uiState.activeChatRoom

    if (activeRoom != null) {
        _ActiveChatConversationView(
            room = activeRoom,
            currentUserId = uiState.currentUser.uid,
            onBack = { onOpenChatRoom(null) },
            onSendMessage = onSendMessage
        )
    } else {
        _ChatInboxListView(
            uiState = uiState,
            onSelectSubTab = onSelectSubTab,
            onOpenChatRoom = onOpenChatRoom
        )
    }
}

@Composable
private fun _ChatInboxListView(
    uiState: SamajUiState,
    onSelectSubTab: (Int) -> Unit,
    onOpenChatRoom: (String?) -> Unit
) {
    val directRooms = uiState.chatRooms.filter { it.type == ChatRoomType.DIRECT_MESSAGE }
    val groupRooms = uiState.chatRooms.filter { it.type == ChatRoomType.REGIONAL_GROUP }
    val displayedRooms = if (uiState.selectedChatSubTab == 0) directRooms else groupRooms

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryBackground)
    ) {
        // 1. TOP SUB-TABS (1-ON-1 SECRET CHATS vs REGIONAL GROUPS) + PRIVACY SHIELD
        Surface(
            color = CardPureWhite,
            shadowElevation = 3.dp,
            border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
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
                        "व्यक्तिगत गुप्त चैट (${directRooms.size})",
                        "समाज ग्रुप चैट (${groupRooms.size})"
                    )
                    tabs.forEachIndexed { idx, title ->
                        val selected = uiState.selectedChatSubTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) SaffronPrimary else Color.Transparent)
                                .clickable { onSelectSubTab(idx) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                color = if (selected) Color.White else RoyalMaroon,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                PhonePrivacyShieldBanner(
                    text = if (uiState.selectedChatSubTab == 0) {
                        "इंस्टाग्राम जैसी सुरक्षित चैट: बिना मोबाइल नंबर दिखाए किसी भी समाज बंधु से बात करें।"
                    } else {
                        "राज्य, जिला और गाँव स्तरीय समाज ग्रुप: अपने क्षेत्र के समाज बंधुओं से जुड़ें।"
                    }
                )
            }
        }

        // 2. CHAT ROOM LIST
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("chat_room_list"),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (displayedRooms.isEmpty()) {
                item {
                    com.example.ui.components.SamajEmptyStateCard(
                        titleHindi = "अभी कोई जानकारी उपलब्ध नहीं है",
                        subtitleHindi = if (uiState.selectedChatSubTab == 0) {
                            "डायरेक्टरी से किसी भी समाज बंधु को चुनकर सुरक्षित चैट प्रारंभ करें।"
                        } else {
                            "अभी कोई सक्रिय क्षेत्रीय समाज ग्रुप उपलब्ध नहीं है।"
                        }
                    )
                }
            } else {
                items(displayedRooms, key = { it.chatId }) { room ->
                    _ChatRoomItemCard(
                        room = room,
                        onClick = { onOpenChatRoom(room.chatId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun _ChatRoomItemCard(
    room: ChatRoom,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.3.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (room.type == ChatRoomType.DIRECT_MESSAGE) {
                RoyalMemberAvatar(
                    initials = room.peerMember?.avatarInitials ?: "ओ",
                    size = 52.dp
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(colors = listOf(DeepMaroon, SaffronPrimary))
                        )
                        .border(2.dp, HeritageGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Groups,
                        contentDescription = "Group Chat",
                        tint = BrightGold,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = room.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = room.lastMessageTime,
                        fontSize = 11.sp,
                        color = DeepSaffron,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = room.subtitle,
                    fontSize = 11.5.sp,
                    color = TextMutedBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = room.lastMessagePreview,
                    fontSize = 13.sp,
                    color = TextDarkBrown,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = SoftGoldCream,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.8.dp, HeritageGold)
                    ) {
                        Text(
                            text = room.regionBadge,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = PrivacyGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "नंबर गोपनीय",
                            fontSize = 11.sp,
                            color = PrivacyGreen,
                            fontWeight = FontWeight.SemiBold
                        )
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
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit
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
        // 1. CONVERSATION HEADER WITH BACK BUTTON & OPTIONAL CALL/WHATSAPP ACTION
        Surface(
            color = RoyalMaroon,
            shadowElevation = 4.dp
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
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
                        size = 40.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = room.title,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = room.subtitle,
                            color = SoftGoldCream,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (room.type == ChatRoomType.DIRECT_MESSAGE && room.peerMember != null) {
                        val peer = room.peerMember
                        IconButton(
                            onClick = {
                                contactInfoNotice = if (peer.allowDirectCall || peer.allowWhatsApp) {
                                    "${peer.fullName} जी ने संपर्क अनुमति दी है: ${peer.publicPhoneIfAllowed}"
                                } else {
                                    "${peer.fullName} जी ने अपना मोबाइल नंबर गोपनीय रखा है। कृपया यहीं चैट में संदेश भेजें।"
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (peer.allowDirectCall) Icons.Default.Call else Icons.Default.Lock,
                                contentDescription = "Contact Privacy Status",
                                tint = if (peer.allowDirectCall) BrightGold else SoftGoldCream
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
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = PrivacyGreen,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = contactInfoNotice
                                ?: "सुरक्षित चैट: आपका मोबाइल नंबर गुप्त है। बिना अनुमति किसी को नहीं दिखता।",
                            fontSize = 11.5.sp,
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
            items(room.messages, key = { it.id }) { msg ->
                _ChatMessageBubble(
                    message = msg,
                    isMe = msg.senderId == currentUserId,
                    isGroup = room.type == ChatRoomType.REGIONAL_GROUP
                )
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
