package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AdminRole
import com.example.model.ChatRoom
import com.example.model.ChatRoomType
import com.example.model.SamajMember

/**
 * Authoritative Super Admin identity checker.
 * Strictly validates against verified Super Admin role (AdminRole.SUPER_ADMIN) and
 * the official Super Admin UID synchronized with Firestore `admin_config/super_admin`
 * and Firestore security rules. Never matches on spoofable display names.
 */
object SuperAdminIdentity {
    const val OFFICIAL_SUPER_ADMIN_UID = "6H9FiZlPbmd6PTg3RrJ54hljcSC2"
    const val OFFICIAL_SUPER_ADMIN_EMAIL = "gopalmalak71@gmail.com"
    const val OFFICIAL_SUPER_ADMIN_POST_AUTHOR_ID = "super_admin_official"

    fun isSuperAdminUid(
        uid: String?,
        verifiedSuperAdminUid: String = OFFICIAL_SUPER_ADMIN_UID
    ): Boolean {
        val clean = uid?.trim().orEmpty()
        if (clean.isBlank()) return false
        return clean == OFFICIAL_SUPER_ADMIN_UID ||
            clean == OFFICIAL_SUPER_ADMIN_POST_AUTHOR_ID ||
            (verifiedSuperAdminUid.isNotBlank() && clean == verifiedSuperAdminUid)
    }

    fun isSuperAdminMember(
        member: SamajMember?,
        verifiedSuperAdminUid: String = OFFICIAL_SUPER_ADMIN_UID
    ): Boolean {
        if (member == null) return false
        return member.adminRole == AdminRole.SUPER_ADMIN ||
            isSuperAdminUid(member.uid, verifiedSuperAdminUid)
    }

    fun isSuperAdminSession(
        currentUser: SamajMember,
        adminRole: AdminRole,
        isAdminLoggedIn: Boolean,
        firebaseAuthUid: String?,
        verifiedSuperAdminUid: String = OFFICIAL_SUPER_ADMIN_UID
    ): Boolean {
        return (isAdminLoggedIn && adminRole == AdminRole.SUPER_ADMIN) ||
            currentUser.adminRole == AdminRole.SUPER_ADMIN ||
            isSuperAdminUid(currentUser.uid, verifiedSuperAdminUid) ||
            isSuperAdminUid(firebaseAuthUid, verifiedSuperAdminUid)
    }

    fun isSuperAdminDirectChatPeer(
        room: ChatRoom,
        currentUserId: String,
        verifiedSuperAdminUid: String = OFFICIAL_SUPER_ADMIN_UID
    ): Boolean {
        if (room.type != ChatRoomType.DIRECT_MESSAGE) return false
        if (room.peerMember != null) {
            return isSuperAdminMember(room.peerMember, verifiedSuperAdminUid)
        }
        val otherPeerUid = room.participantUids.firstOrNull {
            it.isNotBlank() && it != currentUserId
        }
        return isSuperAdminUid(otherPeerUid, verifiedSuperAdminUid)
    }
}

private val VerifiedTickBlue = Color(0xFF1D9BF0)
private val SuperAdminHeartBlue = Color(0xFF0A84FF)
private val LightBadgePillBg = Color(0xFFE8F5FE)
private val LightBadgePillBorder = Color(0xFF1D9BF0).copy(alpha = 0.35f)
private val DarkBadgePillBg = Color.White.copy(alpha = 0.94f)
private val DarkBadgePillBorder = Color(0xFF64B5F6)

/**
 * Compact, high-clarity Blue Tick + Blue Heart (💙) official identity badge
 * rendered strictly beside verified Super Admin profiles, posts, reels, stories,
 * directory cards, comments, and chat messages/headers.
 */
@Composable
fun SuperAdminVerifiedBadge(
    modifier: Modifier = Modifier,
    iconSize: Dp = 15.dp,
    onDarkBackground: Boolean = false,
    testTag: String = "super_admin_verified_badge"
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (onDarkBackground) DarkBadgePillBg else LightBadgePillBg,
        border = BorderStroke(
            width = 0.8.dp,
            color = if (onDarkBackground) DarkBadgePillBorder else LightBadgePillBorder
        ),
        modifier = modifier
            .semantics(mergeDescendants = true) {
                contentDescription = "Verified Super Admin"
            }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = null,
                tint = VerifiedTickBlue,
                modifier = Modifier.size(iconSize)
            )
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = SuperAdminHeartBlue,
                modifier = Modifier.size((iconSize.value * 0.92f).dp)
            )
        }
    }
}

/**
 * Compact Blue Tick Verification Badge displayed beside active Blue Tick subscribers
 * across Profile, Posts, Reels, Stories, Comments, Directory, and Chat.
 */
@Composable
fun BlueTickVerifiedBadge(
    modifier: Modifier = Modifier,
    iconSize: Dp = 15.dp,
    onDarkBackground: Boolean = false,
    testTag: String = "blue_tick_verified_badge"
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (onDarkBackground) DarkBadgePillBg else LightBadgePillBg,
        border = BorderStroke(
            width = 0.8.dp,
            color = if (onDarkBackground) DarkBadgePillBorder else LightBadgePillBorder
        ),
        modifier = modifier
            .semantics(mergeDescendants = true) {
                contentDescription = "Verified Blue Tick Member"
            }
            .testTag(testTag)
    ) {
        Icon(
            imageVector = Icons.Filled.Verified,
            contentDescription = null,
            tint = VerifiedTickBlue,
            modifier = Modifier
                .padding(horizontal = 3.dp, vertical = 1.5.dp)
                .size(iconSize)
        )
    }
}

/**
 * Unified identity badge helper:
 * - Super Admin retains the official Blue Tick + Blue Heart badge.
 * - Active Blue Tick subscribers receive the Verified Blue Tick badge.
 */
@Composable
fun MemberVerificationBadge(
    isSuperAdmin: Boolean,
    hasBlueTick: Boolean,
    modifier: Modifier = Modifier,
    iconSize: Dp = 15.dp,
    onDarkBackground: Boolean = false,
    superAdminTestTag: String = "super_admin_verified_badge",
    blueTickTestTag: String = "blue_tick_verified_badge"
) {
    when {
        isSuperAdmin -> SuperAdminVerifiedBadge(
            modifier = modifier,
            iconSize = iconSize,
            onDarkBackground = onDarkBackground,
            testTag = superAdminTestTag
        )
        hasBlueTick -> BlueTickVerifiedBadge(
            modifier = modifier,
            iconSize = iconSize,
            onDarkBackground = onDarkBackground,
            testTag = blueTickTestTag
        )
    }
}

