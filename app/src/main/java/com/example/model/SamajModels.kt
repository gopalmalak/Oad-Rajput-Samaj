package com.example.model

import androidx.annotation.Keep
import com.example.billing.BlueTickBillingSnapshot
import com.example.data.WebSocketUiSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

fun canonicalizeStateName(raw: String): String {
    val clean = raw.trim().lowercase()
    return when {
        clean.contains("rajasthan") || clean.contains("राजस्थान") -> "राजस्थान (Rajasthan)"
        clean.contains("madhya pradesh") || clean.contains("mp") || clean.contains("मध्य प्रदेश") -> "मध्य प्रदेश (Madhya Pradesh)"
        clean.contains("gujarat") || clean.contains("गुजरात") -> "गुजरात (Gujarat)"
        clean.contains("haryana") || clean.contains("हरियाणा") -> "हरियाणा (Haryana)"
        clean.contains("delhi") || clean.contains("दिल्ली") -> "दिल्ली (Delhi)"
        clean.contains("uttar pradesh") || clean.contains("up") || clean.contains("उत्तर प्रदेश") -> "उत्तर प्रदेश (Uttar Pradesh)"
        clean.contains("maharashtra") || clean.contains("महाराष्ट्र") -> "महाराष्ट्र (Maharashtra)"
        clean.contains("punjab") || clean.contains("पंजाब") -> "पंजाब (Punjab)"
        else -> raw.trim().ifBlank { "राजस्थान (Rajasthan)" }
    }
}

fun canonicalizeDistrictName(rawDistrict: String): String {
    val clean = rawDistrict.trim().lowercase()
    return when {
        clean.contains("agar") || clean.contains("आगर") -> "आगर मालवा (Agar Malwa)"
        clean.contains("jhalawar") || clean.contains("झालावाड़") -> "झालावाड़ (Jhalawar)"
        clean.contains("jaipur") || clean.contains("जयपुर") -> "जयपुर (Jaipur)"
        clean.contains("jodhpur") || clean.contains("जोधपुर") -> "जोधपुर (Jodhpur)"
        clean.contains("udaipur") || clean.contains("उदयपुर") -> "उदयपुर (Udaipur)"
        clean.contains("patan") || clean.contains("पाटन") -> "पाटन (Patan)"
        clean.contains("ahmedabad") || clean.contains("अहमदाबाद") -> "अहमदाबाद (Ahmedabad)"
        clean.contains("hisar") || clean.contains("हिसार") -> "हिसार (Hisar)"
        clean.contains("karnal") || clean.contains("करनाल") -> "करनाल (Karnal)"
        clean.contains("ujjain") || clean.contains("उज्जैन") -> "उज्जैन (Ujjain)"
        else -> rawDistrict.trim()
    }
}

enum class AreaType(val hindiLabel: String, val englishLabel: String) {
    RURAL("ग्रामीण (Rural)", "Rural"),
    URBAN("शहरी (Urban)", "Urban")
}

enum class MemberGender(val hindiLabel: String, val englishLabel: String, val shortLabel: String) {
    UNSPECIFIED("चयनित नहीं (Not Selected)", "Not Selected", "अचयनित"),
    MALE("पुरुष (Male)", "Male", "पुरुष"),
    FEMALE("महिला (Female)", "Female", "महिला");

    companion object {
        fun fromStoredValue(raw: String?): MemberGender {
            val cleaned = raw?.trim().orEmpty()
            return when {
                cleaned.equals("MALE", ignoreCase = true) ||
                    cleaned.equals("पुरुष", ignoreCase = true) ||
                    cleaned.startsWith("पुरुष", ignoreCase = true) -> MALE
                cleaned.equals("FEMALE", ignoreCase = true) ||
                    cleaned.equals("महिला", ignoreCase = true) ||
                    cleaned.startsWith("महिला", ignoreCase = true) -> FEMALE
                else -> UNSPECIFIED
            }
        }
    }
}

enum class WorkType(val hindiLabel: String, val shortHindi: String) {
    GOVERNMENT_JOB("सरकारी नौकरी (Govt Job)", "सरकारी जॉब"),
    PRIVATE_JOB("प्राइवेट जॉब (Private Job)", "प्राइवेट जॉब"),
    BUSINESS("व्यवसाय / व्यापार (Business)", "व्यवसाय"),
    STUDENT("छात्र (Student)", "छात्र"),
    OTHER("अन्य (Other)", "अन्य")
}

enum class AdminRole(val hindiTitle: String, val englishTitle: String) {
    NONE("सामान्य सदस्य (Member)", "Regular Member"),
    SUPER_ADMIN("सुपर एडमिन (Super Admin)", "Super Admin (Chief Administrator)"),
    STATE_ADMIN("प्रदेश एडमिन (State Admin)", "State Admin"),
    DISTRICT_ADMIN("जिला एडमिन (District Admin)", "District Admin");

    val hindiBadge: String get() = hindiTitle
}

@Keep
data class SamajMember(
    val uid: String,
    val fullName: String,
    val gotraOrLineage: String = "",
    val age: Int = 0,
    val education: String = "",
    val areaType: AreaType = AreaType.RURAL,
    val state: String = "",
    val district: String = "",
    val tehsilOrCity: String = "",
    val villageOrWard: String = "",
    val workType: WorkType = WorkType.OTHER,
    val designation: String = "",
    val workLocation: String = "",
    val allowDirectCall: Boolean = false,
    val allowWhatsApp: Boolean = false,
    val maskedPhoneHint: String = "",
    val publicPhoneIfAllowed: String = "",
    val referralCode: String = "",
    val isVerifiedMember: Boolean = false,
    val avatarStyleId: Int = 0,
    val photoStatusLabel: String? = null,
    val adminRole: AdminRole = AdminRole.NONE,
    val adminState: String = "",
    val adminDistrict: String = "",
    val gender: MemberGender = MemberGender.UNSPECIFIED,
    val genderLocked: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationUpdatedAtMillis: Long = 0L,
    val hasBlueTick: Boolean = false,
    val blueTickPlanId: String = "",
    val blueTickPlanName: String = "",
    val blueTickDurationDays: Int = 0,
    val blueTickStartAtMillis: Long = 0L,
    val blueTickExpiryAtMillis: Long = 0L,
    val blueTickGrantedBy: String = "",
    val blueTickVerificationId: String = "",
    val profileCompleted: Boolean = false,
    val isOnline: Boolean = false,
    val lastSeen: Long = 0L,
    val verificationStatus: String = "",
    val verifiedAt: Long = 0L,
    val verifiedBy: String = ""
) {
    val isTrulyOnline: Boolean
        get() = isUserTrulyOnline(isOnline = isOnline, lastSeen = lastSeen)

    val photoUrl: String
        get() = photoStatusLabel.orEmpty()

    val genderStr: String
        get() = when (gender) {
            MemberGender.MALE -> "Male"
            MemberGender.FEMALE -> "Female"
            else -> ""
        }

    val tehsil: String
        get() = tehsilOrCity

    val areaName: String
        get() = villageOrWard

    val areaTypeStr: String
        get() = if (areaType == AreaType.URBAN) "City" else "Village"

    val mobileNumber: String
        get() = publicPhoneIfAllowed

    val ageNullable: Int?
        get() = age.takeIf { it > 0 }

    val isGenderLocked: Boolean
        get() = genderLocked || gender != MemberGender.UNSPECIFIED

    fun isBlueTickExpired(nowMillis: Long = System.currentTimeMillis()): Boolean =
        hasBlueTick && blueTickExpiryAtMillis > 0L && blueTickExpiryAtMillis <= nowMillis

    fun isBlueTickActive(nowMillis: Long = System.currentTimeMillis()): Boolean =
        hasBlueTick && (blueTickExpiryAtMillis <= 0L || blueTickExpiryAtMillis > nowMillis)

    fun blueTickRemainingDays(nowMillis: Long = System.currentTimeMillis()): Int {
        if (!isBlueTickActive(nowMillis) || blueTickExpiryAtMillis <= nowMillis) return 0
        val diffMs = blueTickExpiryAtMillis - nowMillis
        val dayMs = 24L * 60L * 60L * 1000L
        return ((diffMs + dayMs - 1L) / dayMs).toInt().coerceAtLeast(1)
    }

    val formattedLocation: String
        get() = listOf(areaName, tehsil, district, state)
            .filter { it.isNotBlank() }
            .joinToString(", ")

    val avatarInitials: String
        get() {
            val cleaned = fullName
                .replace("ठाकुर", "")
                .replace("कुंवर", "")
                .replace("श्रीमती", "")
                .replace("डॉ.", "")
                .trim()
            return cleaned.firstOrNull()?.toString() ?: "ओ"
        }
}

const val USER_ONLINE_TIMEOUT_MS: Long = 120_000L

/**
 * Returns true only when the user is marked online AND their lastSeen heartbeat is within 120 seconds,
 * preventing stale "Online" states if the network drops or the app is force-closed.
 */
fun isUserTrulyOnline(isOnline: Boolean, lastSeen: Long): Boolean =
    isOnline && lastSeen > 0L && (System.currentTimeMillis() - lastSeen) < USER_ONLINE_TIMEOUT_MS

@Keep
data class UserPresenceEntry(
    val uid: String = "",
    val isOnline: Boolean = false,
    val lastSeen: Long = 0L
) {
    val isTrulyOnline: Boolean
        get() = isUserTrulyOnline(isOnline = isOnline, lastSeen = lastSeen)
}

object UserPresenceLiveBridge {
    private val _presenceByUid = MutableStateFlow<Map<String, UserPresenceEntry>>(emptyMap())
    val presenceByUid: StateFlow<Map<String, UserPresenceEntry>> = _presenceByUid.asStateFlow()

    private val _currentUserUid = MutableStateFlow("")
    val currentUserUid: StateFlow<String> = _currentUserUid.asStateFlow()

    fun publishPresenceMap(map: Map<String, UserPresenceEntry>) {
        _presenceByUid.value = map
    }

    fun updateSingleUser(uid: String, isOnline: Boolean, lastSeen: Long) {
        if (uid.isBlank()) return
        val next = _presenceByUid.value.toMutableMap()
        next[uid] = UserPresenceEntry(uid = uid, isOnline = isOnline, lastSeen = lastSeen)
        _presenceByUid.value = next
    }

    fun setCurrentUserUid(uid: String) {
        _currentUserUid.value = uid
    }

    fun isUidTrulyOnline(uid: String, fallbackIsOnline: Boolean = false, fallbackLastSeen: Long = 0L): Boolean {
        val entry = _presenceByUid.value[uid]
        return if (entry != null) {
            isUserTrulyOnline(entry.isOnline, entry.lastSeen)
        } else {
            isUserTrulyOnline(fallbackIsOnline, fallbackLastSeen)
        }
    }

    fun clear() {
        _presenceByUid.value = emptyMap()
        _currentUserUid.value = ""
    }
}

// ============================================================================
// OFFICIAL APP DASHBOARD (@oadrajputsamajapp) — ANONYMOUS BLUE TICK IDENTITY
// ============================================================================

const val OFFICIAL_APP_DISPLAY_NAME = "ओड राजपूत समाज ऐप"
const val OFFICIAL_APP_USERNAME = "@oadrajputsamajapp"
const val OFFICIAL_APP_CATEGORY_TAG = "OFFICIAL_ANNOUNCEMENT"
const val OFFICIAL_APP_DESIGNATION_PINNED = "OFFICIAL_APP_PINNED"
const val OFFICIAL_APP_DESIGNATION_UNPINNED = "OFFICIAL_APP"
const val OFFICIAL_APP_DOC_ID = "official_app_profile"

data class OfficialAppProfileConfig(
    val displayName: String = OFFICIAL_APP_DISPLAY_NAME,
    val username: String = OFFICIAL_APP_USERNAME,
    val logoUrl: String = "",
    val bioHindi: String = "ओड राजपूत समाज ऐप का आधिकारिक घोषणा मंच। समाज की महत्वपूर्ण सूचनाएँ, नए अपडेट और विशेष संदेश सबसे पहले यहाँ।",
    val isBlueTickVerified: Boolean = true,
    val totalReach: Long = 0L,
    val totalViews: Long = 0L,
    val followersCount: Long = 0L,
    val publishedPostsCount: Int = 0,
    val publishedReelsCount: Int = 0,
    val updatedAtMillis: Long = 0L
)

data class OfficialAnnouncementMeta(
    val targetId: String = "",
    val mediaType: String = "POST", // "POST" or "REEL"
    val isOfficialAnnouncement: Boolean = true,
    val isPinnedTop: Boolean = true,
    val isBlueTickVerified: Boolean = true,
    val authorName: String = OFFICIAL_APP_DISPLAY_NAME,
    val authorUsername: String = OFFICIAL_APP_USERNAME,
    val title: String = "",
    val caption: String = "",
    val mediaUrl: String = "",
    val viewsCount: Long = 0L,
    val likesCount: Long = 0L,
    val commentsCount: Int = 0,
    val createdAtMillis: Long = 0L
)

data class OfficialAnnouncementNotification(
    val id: String = "",
    val targetId: String = "",
    val mediaType: String = "POST", // "POST" or "REEL"
    val title: String = "",
    val message: String = "",
    val authorName: String = OFFICIAL_APP_DISPLAY_NAME,
    val authorUsername: String = OFFICIAL_APP_USERNAME,
    val isBlueTickVerified: Boolean = true,
    val isPinnedTop: Boolean = true,
    val createdAtMillis: Long = 0L
)

data class OfficialAppBridgeState(
    val profile: OfficialAppProfileConfig = OfficialAppProfileConfig(),
    val officialMetaByPostId: Map<String, OfficialAnnouncementMeta> = emptyMap(),
    val officialMetaByReelId: Map<String, OfficialAnnouncementMeta> = emptyMap(),
    val officialNotifications: List<OfficialAnnouncementNotification> = emptyList(),
    val isShowingPublicPage: Boolean = false,
    val allPosts: List<SocialPost> = emptyList(),
    val allReels: List<SocialReel> = emptyList()
)

object OfficialAppHelper {
    fun isOfficialPost(
        post: SocialPost,
        metaById: Map<String, OfficialAnnouncementMeta> = emptyMap()
    ): Boolean {
        if (metaById[post.id]?.isOfficialAnnouncement == true) return true
        return post.categoryTag.equals(OFFICIAL_APP_CATEGORY_TAG, ignoreCase = true) ||
            post.authorLocation.contains(OFFICIAL_APP_USERNAME, ignoreCase = true) ||
            post.authorDesignation.equals(OFFICIAL_APP_DESIGNATION_PINNED, ignoreCase = true) ||
            post.authorDesignation.equals(OFFICIAL_APP_DESIGNATION_UNPINNED, ignoreCase = true) ||
            post.authorName.trim() == OFFICIAL_APP_DISPLAY_NAME
    }

    fun isPinnedOfficialPost(
        post: SocialPost,
        metaById: Map<String, OfficialAnnouncementMeta> = emptyMap()
    ): Boolean {
        if (!isOfficialPost(post, metaById)) return false
        val meta = metaById[post.id]
        if (meta != null) return meta.isPinnedTop
        return post.authorDesignation.equals(OFFICIAL_APP_DESIGNATION_PINNED, ignoreCase = true)
    }

    fun isOfficialReel(
        reel: SocialReel,
        metaById: Map<String, OfficialAnnouncementMeta> = emptyMap()
    ): Boolean {
        if (metaById[reel.id]?.isOfficialAnnouncement == true) return true
        return reel.authorLocation.contains(OFFICIAL_APP_USERNAME, ignoreCase = true) ||
            reel.authorName.trim() == OFFICIAL_APP_DISPLAY_NAME
    }

    fun isPinnedOfficialReel(
        reel: SocialReel,
        metaById: Map<String, OfficialAnnouncementMeta> = emptyMap()
    ): Boolean {
        if (!isOfficialReel(reel, metaById)) return false
        val meta = metaById[reel.id]
        if (meta != null) return meta.isPinnedTop
        return reel.authorLocation.contains("PINNED", ignoreCase = true)
    }

    fun sortPostsWithPinnedFirst(
        posts: List<SocialPost>,
        metaById: Map<String, OfficialAnnouncementMeta>
    ): List<SocialPost> {
        if (posts.isEmpty()) return posts
        val pinned = mutableListOf<SocialPost>()
        val rest = mutableListOf<SocialPost>()
        posts.forEach { post ->
            if (isPinnedOfficialPost(post, metaById)) {
                pinned.add(post)
            } else {
                rest.add(post)
            }
        }
        return if (pinned.isEmpty()) posts else (pinned + rest)
    }

    fun sortReelsWithPinnedFirst(
        reels: List<SocialReel>,
        metaById: Map<String, OfficialAnnouncementMeta>
    ): List<SocialReel> {
        if (reels.isEmpty()) return reels
        val pinned = mutableListOf<SocialReel>()
        val rest = mutableListOf<SocialReel>()
        reels.forEach { reel ->
            if (isPinnedOfficialReel(reel, metaById)) {
                pinned.add(reel)
            } else {
                rest.add(reel)
            }
        }
        return if (pinned.isEmpty()) reels else (pinned + rest)
    }
}

object OfficialAppLiveBridge {
    private val _state = MutableStateFlow(OfficialAppBridgeState())
    val state: StateFlow<OfficialAppBridgeState> = _state.asStateFlow()

    var onOpenOfficialPublicPage: (() -> Unit)? = null
    var onCloseOfficialPublicPage: (() -> Unit)? = null
    var onRecordOfficialView: ((targetType: String, targetId: String) -> Unit)? = null

    fun publishState(next: OfficialAppBridgeState) {
        _state.value = next
    }

    fun clear() {
        _state.value = OfficialAppBridgeState()
        onOpenOfficialPublicPage = null
        onCloseOfficialPublicPage = null
        onRecordOfficialView = null
    }
}

// ============================================================================
// ANONYMOUS PROFESSIONAL PAGE DM, FRIEND REQUESTS & FEMALE PRIVACY PROTECTION
// ============================================================================

enum class ProPageRequestStatus {
    PENDING,
    ACCEPTED,
    DECLINED,
    BLOCKED
}

data class ProPageFriendRequest(
    val id: String = "",
    val senderUid: String = "",
    val senderUsername: String = "",
    val senderPageTitle: String = "",
    val senderAvatarUrl: String = "",
    val senderGender: String = "",
    val recipientUid: String = "",
    val recipientUsername: String = "",
    val recipientPageTitle: String = "",
    val recipientAvatarUrl: String = "",
    val recipientGender: String = "",
    val status: ProPageRequestStatus = ProPageRequestStatus.PENDING,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

data class ProPageChatThread(
    val chatId: String = "",
    val requestId: String = "",
    val gender: String = "",
    val participantUids: List<String> = emptyList(),
    val participantUsernames: Map<String, String> = emptyMap(),
    val participantPageTitles: Map<String, String> = emptyMap(),
    val participantAvatarUrls: Map<String, String> = emptyMap(),
    val lastMessageText: String = "",
    val lastMessageType: String = "TEXT",
    val lastMessageAtMillis: Long = 0L,
    val requestAccepted: Boolean = false,
    val isBlocked: Boolean = false,
    val blockedByUid: String = ""
)

data class ProPageChatMessage(
    val id: String = "",
    val chatId: String = "",
    val senderUid: String = "",
    val senderUsername: String = "",
    val senderPageTitle: String = "",
    val senderAvatarUrl: String = "",
    val messageType: String = "TEXT", // "TEXT", "IMAGE", "VIDEO"
    val text: String = "",
    val mediaUrl: String = "",
    val createdAtMillis: Long = 0L
)

data class UserPrivacyVerificationRecord(
    val uid: String = "",
    val fullName: String = "",
    val phone: String = "",
    val gender: String = "",
    val samajVerified: Boolean = false,
    val genderVerified: Boolean = false,
    val femalePrivacyBlocked: Boolean = false,
    val deviceSpoofFlagged: Boolean = false,
    val deviceSpoofReason: String = "",
    val registeredAndroidId: String = "",
    val updatedAtMillis: Long = 0L
)

data class ProPageDmBridgeState(
    val viewerUid: String = "",
    val viewerGender: String = "",
    val isSamajVerified: Boolean = false,
    val isGenderVerified: Boolean = false,
    val isFemalePrivacyBlocked: Boolean = false,
    val isDeviceSpoofFlagged: Boolean = false,
    val deviceSpoofReason: String = "",
    val isViewerSuperAdmin: Boolean = false,
    val pageGenderByHandle: Map<String, String> = emptyMap(),
    val pageVerifiedByHandle: Map<String, Boolean> = emptyMap(),
    val allRequests: List<ProPageFriendRequest> = emptyList(),
    val chatThreads: List<ProPageChatThread> = emptyList(),
    val activeChatId: String? = null,
    val activeChatMessages: List<ProPageChatMessage> = emptyList(),
    val isShowingInbox: Boolean = false,
    val isUploadingMedia: Boolean = false,
    val uploadProgress: Float = 0f,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val allPublicPages: List<ProfessionalPageProfile> = emptyList()
) {
    val canAccessFemaleSection: Boolean
        get() = isViewerSuperAdmin || (
            viewerGender.equals("FEMALE", ignoreCase = true) &&
                isSamajVerified &&
                isGenderVerified &&
                !isFemalePrivacyBlocked &&
                !isDeviceSpoofFlagged
            )

    val incomingPendingRequests: List<ProPageFriendRequest>
        get() = allRequests.filter {
            it.recipientUid == viewerUid && it.status == ProPageRequestStatus.PENDING
        }

    val outgoingRequests: List<ProPageFriendRequest>
        get() = allRequests.filter { it.senderUid == viewerUid }

    fun findRequestBetween(otherUid: String): ProPageFriendRequest? {
        if (viewerUid.isBlank() || otherUid.isBlank()) return null
        return allRequests.firstOrNull {
            (it.senderUid == viewerUid && it.recipientUid == otherUid) ||
                (it.senderUid == otherUid && it.recipientUid == viewerUid)
        }
    }
}

object ProPageDmLiveBridge {
    private val _state = MutableStateFlow(ProPageDmBridgeState())
    val state: StateFlow<ProPageDmBridgeState> = _state.asStateFlow()

    var onOpenInbox: (() -> Unit)? = null
    var onCloseInbox: (() -> Unit)? = null
    var onSendFriendRequest: ((ProfessionalPageProfile) -> Unit)? = null
    var onRespondToRequest: ((ProPageFriendRequest, ProPageRequestStatus) -> Unit)? = null
    var onOpenChatThread: ((String) -> Unit)? = null
    var onOpenChatForPage: ((ProfessionalPageProfile) -> Unit)? = null
    var onCloseActiveChat: (() -> Unit)? = null
    var onSendMessage: ((chatId: String, text: String, mediaUri: String?) -> Unit)? = null
    var onBlockChat: ((String) -> Unit)? = null
    var onClearMessages: (() -> Unit)? = null

    fun publishState(next: ProPageDmBridgeState) {
        _state.value = next
    }

    fun clear() {
        _state.value = ProPageDmBridgeState()
        onOpenInbox = null
        onCloseInbox = null
        onSendFriendRequest = null
        onRespondToRequest = null
        onOpenChatThread = null
        onOpenChatForPage = null
        onCloseActiveChat = null
        onSendMessage = null
        onBlockChat = null
        onClearMessages = null
    }
}

/**
 * Dynamic screenshot/screen-recording lock bridge observed by MainActivity.
 * Keeps FLAG_SECURE enabled whenever any Female Professional Page or Pro DM screen is visible.
 */
object FlagSecureLiveBridge {
    private val activeKeys = mutableSetOf<String>()
    private val _isSecureActive = MutableStateFlow(false)
    val isSecureActive: StateFlow<Boolean> = _isSecureActive.asStateFlow()

    @Synchronized
    fun acquire(key: String) {
        if (key.isBlank()) return
        activeKeys.add(key)
        _isSecureActive.value = activeKeys.isNotEmpty()
    }

    @Synchronized
    fun release(key: String) {
        activeKeys.remove(key)
        _isSecureActive.value = activeKeys.isNotEmpty()
    }

    @Synchronized
    fun clearAll() {
        activeKeys.clear()
        _isSecureActive.value = false
    }
}

fun isBioDataComplete(profile: SamajMember): Boolean {
    val photo = profile.photoUrl.trim()
    val name = profile.fullName.trim()
    val memberAge = profile.age
    val gen = profile.genderStr.trim()
    val st = profile.state.trim()
    val dist = profile.district.trim()
    val teh = profile.tehsil.trim()
    val aType = profile.areaTypeStr.trim()
    val aName = profile.areaName.trim()
    val mobile = profile.mobileNumber.trim()

    val validPhoto = photo.isNotBlank()
    val validName = name.isNotBlank() && name != "समाज सदस्य"
    val validAge = memberAge in 13..120
    val validGender = gen.equals("Male", ignoreCase = true) || gen.equals("Female", ignoreCase = true)
    val validLocation = st.isNotBlank() && dist.isNotBlank() && teh.isNotBlank() && aName.isNotBlank()
    val validAreaType = aType.equals("Village", ignoreCase = true) || aType.equals("City", ignoreCase = true)
    val rawDigits = mobile.filter { it.isDigit() }
    val normalizedTenDigits = when {
        rawDigits.length == 10 -> rawDigits
        rawDigits.length == 12 && rawDigits.startsWith("91") -> rawDigits.substring(2)
        rawDigits.length == 11 && rawDigits.startsWith("0") -> rawDigits.substring(1)
        else -> mobile
    }
    val validMobile = normalizedTenDigits.matches(Regex("^[6-9][0-9]{9}$"))

    return validPhoto && validName && validAge && validGender && validLocation && validAreaType && validMobile
}

data class BlueTickPlan(
    val id: String,
    val name: String,
    val durationDays: Int,
    val priceInr: Int,
    val googlePlayProductId: String,
    val googlePlayBasePlanId: String = "",
    val isActive: Boolean = true,
    val descriptionHindi: String = "",
    val badgeTag: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
) {
    val resolvedGooglePlayBasePlanId: String
        get() = BlueTickPlansCatalog.inferBasePlanId(
            planId = id,
            durationDays = durationDays,
            explicitBasePlanId = googlePlayBasePlanId
        )

    val storeCatalogKey: String
        get() = BlueTickPlansCatalog.catalogKey(
            productId = googlePlayProductId,
            basePlanId = resolvedGooglePlayBasePlanId
        )

    val formattedPrice: String
        get() = if (priceInr <= 0) "निःशुल्क" else "₹$priceInr"

    val formattedDurationHindi: String
        get() = when (durationDays) {
            30 -> "1 माह (30 दिन)"
            180 -> "6 माह (180 दिन)"
            365 -> "1 वर्ष (365 दिन)"
            else -> "$durationDays दिन"
        }
}

data class BlueTickVerificationRecord(
    val id: String,
    val userId: String,
    val planId: String,
    val planName: String,
    val durationDays: Int,
    val productId: String,
    val basePlanId: String = "",
    val orderId: String,
    val purchaseToken: String,
    val verifiedSource: String,
    val status: String,
    val startAtMillis: Long,
    val expiryAtMillis: Long,
    val createdAtMillis: Long
)

object BlueTickPlansCatalog {
    const val DAY_IN_MILLIS = 24L * 60L * 60L * 1000L
    const val MEMBERSHIP_PRODUCT_ID = "blue_tick_membership"
    const val BASE_PLAN_1_MONTH = "plan-1-month"
    const val BASE_PLAN_6_MONTHS = "plan-6-months"
    const val BASE_PLAN_1_YEAR = "plan-1-year"

    val defaultPlans: List<BlueTickPlan> = listOf(
        BlueTickPlan(
            id = "plan_1_month",
            name = "1 Month Blue Tick",
            durationDays = 30,
            priceInr = 49,
            googlePlayProductId = MEMBERSHIP_PRODUCT_ID,
            googlePlayBasePlanId = BASE_PLAN_1_MONTH,
            isActive = true,
            descriptionHindi = "प्रोफ़ाइल, पोस्ट, रील, डायरेक्टरी व चैट में 30 दिनों तक वेरिफाइड ब्लू टिक बैज।",
            badgeTag = "मासिक प्लान"
        ),
        BlueTickPlan(
            id = "plan_6_months",
            name = "6 Months Blue Tick",
            durationDays = 180,
            priceInr = 499,
            googlePlayProductId = MEMBERSHIP_PRODUCT_ID,
            googlePlayBasePlanId = BASE_PLAN_6_MONTHS,
            isActive = true,
            descriptionHindi = "180 दिनों तक निरंतर वेरिफाइड ब्लू टिक पहचान और समाज में विश्वसनीयता।",
            badgeTag = "लोकप्रिय (बचत)"
        ),
        BlueTickPlan(
            id = "plan_1_year",
            name = "1 Year Blue Tick",
            durationDays = 365,
            priceInr = 999,
            googlePlayProductId = MEMBERSHIP_PRODUCT_ID,
            googlePlayBasePlanId = BASE_PLAN_1_YEAR,
            isActive = true,
            descriptionHindi = "पूरे 365 दिनों के लिए वार्षिक वेरिफाइड ब्लू टिक सदस्यता प्लान।",
            badgeTag = "सर्वश्रेष्ठ मूल्य"
        )
    )

    fun catalogKey(productId: String, basePlanId: String = ""): String {
        val cleanProduct = productId.trim()
        val cleanBase = basePlanId.trim()
        return if (cleanProduct.isNotBlank() && cleanBase.isNotBlank()) {
            "$cleanProduct:$cleanBase"
        } else {
            cleanProduct
        }
    }

    fun inferBasePlanId(planId: String, durationDays: Int, explicitBasePlanId: String = ""): String {
        val cleanExplicit = explicitBasePlanId.trim()
        if (cleanExplicit.isNotBlank()) return cleanExplicit
        return when {
            planId == "plan_1_month" || durationDays == 30 -> BASE_PLAN_1_MONTH
            planId == "plan_6_months" || durationDays == 180 -> BASE_PLAN_6_MONTHS
            planId == "plan_1_year" || durationDays == 365 -> BASE_PLAN_1_YEAR
            else -> ""
        }
    }

    fun normalizeLegacyDefaultPlan(plan: BlueTickPlan): BlueTickPlan {
        val product = plan.googlePlayProductId.trim()
        val base = plan.googlePlayBasePlanId.trim()
        return when {
            product == "oad_blue_tick_1m" || (plan.id == "plan_1_month" && base.isBlank()) -> {
                plan.copy(
                    durationDays = if (plan.durationDays <= 0) 30 else plan.durationDays,
                    priceInr = if (plan.priceInr == 99 || plan.priceInr <= 0) 49 else plan.priceInr,
                    googlePlayProductId = MEMBERSHIP_PRODUCT_ID,
                    googlePlayBasePlanId = BASE_PLAN_1_MONTH
                )
            }
            product == "oad_blue_tick_6m" || (plan.id == "plan_6_months" && base.isBlank()) -> {
                plan.copy(
                    durationDays = if (plan.durationDays <= 0) 180 else plan.durationDays,
                    priceInr = if (plan.priceInr <= 0) 499 else plan.priceInr,
                    googlePlayProductId = MEMBERSHIP_PRODUCT_ID,
                    googlePlayBasePlanId = BASE_PLAN_6_MONTHS
                )
            }
            product == "oad_blue_tick_1y" || (plan.id == "plan_1_year" && base.isBlank()) -> {
                plan.copy(
                    durationDays = if (plan.durationDays <= 0) 365 else plan.durationDays,
                    priceInr = if (plan.priceInr == 899 || plan.priceInr <= 0) 999 else plan.priceInr,
                    googlePlayProductId = MEMBERSHIP_PRODUCT_ID,
                    googlePlayBasePlanId = BASE_PLAN_1_YEAR
                )
            }
            product == MEMBERSHIP_PRODUCT_ID && base.isBlank() -> {
                plan.copy(
                    googlePlayBasePlanId = inferBasePlanId(
                        planId = plan.id,
                        durationDays = plan.durationDays,
                        explicitBasePlanId = base
                    )
                )
            }
            else -> plan
        }
    }

    fun computeExpiryMillis(startAtMillis: Long, durationDays: Int): Long {
        val safeDays = durationDays.coerceIn(1, 3660).toLong()
        return startAtMillis + (safeDays * DAY_IN_MILLIS)
    }
}

enum class GenderChangeRequestStatus(val hindiLabel: String) {
    PENDING("प्रतीक्षारत (Pending)"),
    APPROVED("स्वीकृत (Approved)"),
    REJECTED("अस्वीकृत (Rejected)");

    companion object {
        fun fromStoredValue(raw: String?): GenderChangeRequestStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: PENDING
    }
}

data class GenderChangeRequest(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userLocation: String = "",
    val userPhone: String = "",
    val currentGender: MemberGender = MemberGender.UNSPECIFIED,
    val requestedGender: MemberGender = MemberGender.UNSPECIFIED,
    val reason: String = "",
    val status: GenderChangeRequestStatus = GenderChangeRequestStatus.PENDING,
    val reviewedByUid: String = "",
    val reviewNote: String = "",
    val createdAtMillis: Long = 0L,
    val reviewedAtMillis: Long = 0L
)

data class HistoryChapter(
    val id: String,
    val chapterNumber: Int,
    val titleHindi: String,
    val subtitleHindi: String,
    val eraBadge: String,
    val keyHighlight: String,
    val paragraphs: List<String>
)

data class YugaHistoryRecord(
    val id: String,
    val yugaNameHindi: String,
    val periodSubtitle: String,
    val headline: String,
    val description: String,
    val keyContributions: List<String>
)

data class RoyalKingRecord(
    val id: String,
    val kingName: String,
    val dynastyTitle: String,
    val reignRegion: String,
    val era: String,
    val legacySummary: String,
    val monumentsAndForts: String
)

enum class ChatRoomType {
    DIRECT_MESSAGE,
    REGIONAL_GROUP
}

enum class ChatMediaType {
    TEXT,
    IMAGE,
    VIDEO;

    companion object {
        fun fromStoredValue(raw: String?): ChatMediaType =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: TEXT
    }
}

data class ChatMessage(
    val id: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val timeLabel: String,
    val isRead: Boolean = false,
    val mediaUrl: String = "",
    val mediaType: ChatMediaType = ChatMediaType.TEXT,
    val createdAtMillis: Long = 0L,
    val seenByUids: List<String> = emptyList()
) {
    fun isSeenByOther(senderUid: String): Boolean {
        if (isRead) return true
        return seenByUids.any { it.isNotBlank() && it != senderUid }
    }

    fun seenOthersCount(senderUid: String): Int =
        seenByUids.count { it.isNotBlank() && it != senderUid }
}

data class ChatRoom(
    val chatId: String,
    val type: ChatRoomType,
    val title: String,
    val subtitle: String,
    val regionBadge: String,
    val peerMember: SamajMember? = null,
    val memberCount: Int = 2,
    val isJoined: Boolean = true,
    val messages: List<ChatMessage>,
    val groupScope: String = "",
    val stateName: String = "",
    val districtName: String = "",
    val createdByAdminName: String = "",
    val isAutoJoined: Boolean = false,
    val participantUids: List<String> = emptyList(),
    val lastMessageId: String = "",
    val lastMessageText: String = "",
    val lastMessageSenderId: String = "",
    val lastMessageSenderName: String = "",
    val lastMessageAtMillis: Long = 0L,
    val lastMessageTimeLabel: String = ""
) {
    val lastMessagePreview: String
        get() {
            val last = messages.lastOrNull()
            if (last != null) {
                val body = com.example.ui.components.MediaTextSanitizer.safeChatPreviewBody(
                    rawText = last.text,
                    mediaType = last.mediaType
                )
                return if (last.senderName.isNotBlank()) "${last.senderName}: $body" else body
            }
            if (lastMessageText.isNotBlank()) {
                val safeBody = com.example.ui.components.MediaTextSanitizer.safeChatPreviewBody(
                    rawText = lastMessageText,
                    mediaType = ChatMediaType.TEXT
                )
                return if (lastMessageSenderName.isNotBlank()) {
                    "$lastMessageSenderName: $safeBody"
                } else {
                    safeBody
                }
            }
            return "जय माता जसमा जी की! संवाद शुरू करें..."
        }

    val lastMessageTime: String
        get() = messages.lastOrNull()?.timeLabel?.ifBlank { null }
            ?: lastMessageTimeLabel.ifBlank { "अभी" }
}

object SamajSampleRepository {

    // Cascading Rural Hierarchy: State -> District -> Block/Tehsil -> Villages
    val ruralLocations: Map<String, Map<String, Map<String, List<String>>>> = mapOf(
        "राजस्थान (Rajasthan)" to mapOf(
            "जयपुर (Jaipur)" to mapOf(
                "सांगानेर (Sanganer)" to listOf("मुहाना (Muhana)", "भांकरोटा (Bhankrota)", "गोनेर (Goner)", "नेवटा (Nevta)"),
                "आमेर (Amber)" to listOf("अचरोल (Achrol)", "कूकस (Kukas)", "जालसू (Jalsu)", "चंदवाजी (Chandwaji)")
            ),
            "जोधपुर (Jodhpur)" to mapOf(
                "मंडोर (Mandore)" to listOf("दईजर (Daijar)", "केरू (Keru)", "बंबोर (Bambor)"),
                "ओसियां (Osian)" to listOf("तिंवरी (Tiwari)", "मथानिया (Mathania)", "भेड (Bhed)")
            ),
            "उदयपुर (Udaipur)" to mapOf(
                "गिर्वा (Girwa)" to listOf("बड़गांव (Badgaon)", "सीसारमा (Sisarma)", "देबारी (Debari)")
            )
        ),
        "गुजरात (Gujarat)" to mapOf(
            "पाटन (Patan)" to mapOf(
                "पाटन तालुका (Patan Taluka)" to listOf("अनावाड़ा (Anavada)", "बालीसाणा (Balisana)", "डेर (Der)", "रुणी (Runi)"),
                "सिद्धपुर (Sidhpur)" to listOf("काकोशी (Kakoshi)", "कल्याणा (Kalyana)", "मेत्राणा (Metrana)")
            ),
            "अहमदाबाद (Ahmedabad)" to mapOf(
                "सानंद (Sanand)" to listOf("छारोड़ी (Chharodi)", "बोल (Bol)", "गोराज (Goraj)")
            )
        ),
        "हरियाणा (Haryana)" to mapOf(
            "हिसार (Hisar)" to mapOf(
                "हांसी (Hansi)" to listOf("सोरखी (Sorkhi)", "उमरा (Umra)", "ढाणी (Dhani)")
            ),
            "करनाल (Karnal)" to mapOf(
                "घरौंडा (Gharaunda)" to listOf("कोहंड (Kohand)", "बरसत (Barsat)")
            )
        ),
        "मध्य प्रदेश (Madhya Pradesh)" to mapOf(
            "उज्जैन (Ujjain)" to mapOf(
                "घट्टिया (Ghatiya)" to listOf("पानबिहार (Panbihar)", "कालूहेड़ा (Kaluheda)")
            )
        )
    )

    // Cascading Urban Hierarchy: State -> District -> Cities/Towns
    val urbanLocations: Map<String, Map<String, List<String>>> = mapOf(
        "राजस्थान (Rajasthan)" to mapOf(
            "जयपुर (Jaipur)" to listOf("जयपुर नगर निगम (Jaipur City)", "चौमू (Chomu)", "बगरू (Bagru)"),
            "जोधपुर (Jodhpur)" to listOf("जोधपुर शहर (Jodhpur City)", "फलोदी (Phalodi)", "बिलाड़ा (Bilara)"),
            "उदयपुर (Udaipur)" to listOf("उदयपुर सिटी (Udaipur City)", "फतहनगर (Fatehnagar)")
        ),
        "गुजरात (Gujarat)" to mapOf(
            "पाटन (Patan)" to listOf("पाटन शहर (Patan City)", "सिद्धपुर नगर (Sidhpur Town)", "राधनपुर (Radhanpur)"),
            "अहमदाबाद (Ahmedabad)" to listOf("अहमदाबाद महानगर (AMC)", "बोपल (Bopal)", "साबरमती (Sabarmati)")
        ),
        "हरियाणा (Haryana)" to mapOf(
            "हिसार (Hisar)" to listOf("हिसार सिटी (Hisar City)", "हांसी नगर (Hansi Town)"),
            "करनाल (Karnal)" to listOf("करनाल शहर (Karnal City)", "तरावड़ी (Taraori)")
        ),
        "मध्य प्रदेश (Madhya Pradesh)" to mapOf(
            "उज्जैन (Ujjain)" to listOf("उज्जैन नगर निगम (Ujjain City)", "नागदा (Nagda)")
        )
    )

    // Complete Life Story of Sati Shiromani Mata Jasma Odan (Section 4.3 of PRD)
    val maaJasmaChapters: List<HistoryChapter> = listOf(
        HistoryChapter(
            id = "jasma_ch1",
            chapterNumber = 1,
            titleHindi = "सती शिरोमणि माता जसमा ओडन: दिव्य जन्म एवं प्रारंभिक जीवन",
            subtitleHindi = "ओड राजपूत कुल की कुलदेवी एवं स्वाभिमान की अमर प्रतीक",
            eraBadge = "११वीं - १२वीं शताब्दी • मालवा एवं गुजरात",
            keyHighlight = "माता जसमा बचपन से ही धर्मनिष्ठ, सत्यव्रती और ओड राजपूत क्षत्रिय संस्कारों में पली-बढ़ीं।",
            paragraphs = listOf(
                "सती शिरोमणि माता जसमा ओडन का जन्म ओड राजपूत क्षत्रिय कुल में हुआ था। उनके पिता एवं पूर्वज प्राचीन जल-दुर्ग, विशाल सरोवर, बावड़ियों और राजभवनों के निर्माण व संरक्षण के लिए संपूर्ण भारतवर्ष में प्रसिद्ध थे।",
                "माता जसमा का विवाह ओड राजपूत समाज के वीर और स्वाभिमानी योद्धा-शिल्पी रूपा ओड (अथवा उनके कुल के प्रमुख सरदार) के साथ संपन्न हुआ। वे न केवल अद्वितीय सौंदर्य की धनी थीं, अपितु अपने पतिव्रत धर्म, साहस और समाज के सम्मान के प्रति अटूट निष्ठा रखती थीं।"
            )
        ),
        HistoryChapter(
            id = "jasma_ch2",
            chapterNumber = 2,
            titleHindi = "पाटन का सहस्रलिंग तालाब और राजा सिद्धराज जयसिंह",
            subtitleHindi = "अन्हिलवाड़ पाटन (गुजरात) में सहस्रलिंग महासरोवर का ऐतिहासिक निर्माण",
            eraBadge = "अन्हिलवाड़ पाटन, गुजरात",
            keyHighlight = "ओड राजपूत समाज के हजारों श्रमवीरों और शिल्पियों ने पाटन में विश्व-प्रसिद्ध सहस्रलिंग तालाब का निर्माण किया।",
            paragraphs = listOf(
                "गुजरात के चालुक्य सम्राट सिद्धराज जयसिंह ने अपनी राजधानी अन्हिलवाड़ पाटन में 'सहस्रलिंग तालाब' के निर्माण के लिए ओड राजपूत समाज के कुशल शिल्पियों और योद्धाओं को आमंत्रित किया।",
                "माता जसमा ओडन भी अपने पति और समाज के काफिले के साथ पाटन पधारीं। जब राजा सिद्धराज जयसिंह सरोवर के निर्माण कार्य का निरीक्षण करने आया, तो माता जसमा के दिव्य तेज और रूप को देखकर मोहित हो गया और उसने माता जसमा के समक्ष राजमहल की रानी बनने का अनुचित प्रस्ताव रखा।"
            )
        ),
        HistoryChapter(
            id = "jasma_ch3",
            chapterNumber = 3,
            titleHindi = "राजा के अहंकार का मर्दन और धर्म की रक्षा",
            subtitleHindi = "राजसिंहासन के प्रलोभन को ठुकराकर नारी स्वाभिमान का शंखनाद",
            eraBadge = "धर्म बनाम राजसत्ता",
            keyHighlight = "“ओड राजपूत की बेटी और बहू अपने धर्म के आगे सोने के सिंहासन को धूल समझती है।”",
            paragraphs = listOf(
                "माता जसमा ओडन ने राजा सिद्धराज जयसिंह के प्रस्ताव को निर्भीकता से ठुकरा दिया और स्पष्ट कहा कि एक ओड राजपूत क्षत्राणी के लिए उसका सतीत्व, उसका परिवार और समाज का स्वाभिमान किसी भी साम्राज्य से बढ़कर है।",
                "जब राजा ने बलप्रयोग और अन्याय का सहारा लेने का प्रयास किया और ओड समाज के वीरों ने अपने सम्मान की रक्षा के लिए संघर्ष किया, तब माता जसमा ने अन्याय के आगे झुकने के बजाय सर्वोच्च बलिदान का मार्ग चुना।"
            )
        ),
        HistoryChapter(
            id = "jasma_ch4",
            chapterNumber = 4,
            titleHindi = "महान सतीत्व, शाप और अमर गौरव गाथा",
            subtitleHindi = "सती माता जसमा का आत्मोत्सर्ग और लोक-संस्कृति में अमरत्व",
            eraBadge = "अमर बलिदान • पाटन धाम",
            keyHighlight = "माता जसमा के सतीत्व के तेज से सहस्रलिंग तालाब जलविहीन हो गया और राजा का अहंकार चूर-चूर हुआ।",
            paragraphs = listOf(
                "अपने सतीत्व और ओड राजपूत समाज के गौरव की रक्षा हेतु माता जसमा ओडन ने अग्नि-समाधि (सती धर्म) धारण की। लोक-इतिहास के अनुसार, सती होते समय उनके सत्य के तेज से राजा सिद्धराज का सहस्रलिंग सरोवर सूख गया और उसके अहंकार का अंत हुआ।",
                "आज भी गुजरात, राजस्थान, हरियाणा, मध्य प्रदेश और संपूर्ण भारत में माता जसमा ओडन को 'सती शिरोमणि' और कुलदेवी के रूप में पूजा जाता है। पाटन में सहस्रलिंग तालाब के तट पर स्थित माता जसमा का मंदिर करोड़ों समाज बंधुओं की आस्था का केंद्र है।"
            )
        )
    )

    // Oad Rajput Samaj History Across Yugas (Section 4.3 of PRD)
    val yugaHistoryList: List<YugaHistoryRecord> = listOf(
        YugaHistoryRecord(
            id = "origin_oad",
            yugaNameHindi = "'ओड राजपूत' नाम की उत्पत्ति और क्षत्रिय मूल",
            periodSubtitle = "वैदिक एवं प्राचीन क्षत्रिय परंपरा",
            headline = "शस्त्र और स्थापत्य दोनों में निपुण सूर्यवंशी/चंद्रवंशी क्षत्रिय परंपरा",
            description = "ऐतिहासिक ग्रंथों और वंशावली के अनुसार 'ओड' शब्द की उत्पत्ति प्राचीन 'ओड्र/उड़ीसा-मालवा-मरुधरा' के क्षत्रिय शासकों एवं दुर्ग-निर्माता राजपूतों से हुई। युद्धकाल में अग्रिम मोर्चे पर खाई, दुर्ग, प्राचीर और जल-संरचना बनाने तथा शस्त्रों से राज्य की रक्षा करने के कारण इन्हें 'ओड राजपूत' कहा गया।",
            keyContributions = listOf(
                "अभेद्य गिरि-दुर्ग, जल-दुर्ग और राजप्रासादों का निर्माण एवं सैन्य संरक्षण",
                "मरुभूमि में बावड़ियों, सरोवरों और नहरों द्वारा जल-क्रांति का नेतृत्व",
                "क्षत्रिय कुल की मर्यादा, गोत्र-परंपरा और मातृभूमि के प्रति अटूट निष्ठा"
            )
        ),
        YugaHistoryRecord(
            id = "treta_yuga",
            yugaNameHindi = "त्रेता युग (Treta Yuga) में भूमिका",
            periodSubtitle = "रामायण काल एवं सूर्यवंशी साम्राज्य",
            headline = "अयोध्या के राजमार्गों, सरोवरों और सेतु-निर्माण परंपरा से जुड़ाव",
            description = "त्रेता युग में सूर्यवंशी राजाओं के शासनकाल में नगर-नियोजन, विशाल यज्ञशालाओं, जल-सरोवरों और सैन्य मार्गों के निर्माण में ओड क्षत्रिय पूर्वजों का विशेष योगदान रहा। राजा भागीरथ के जल-प्रवाह अभियान में भी ओड पूर्वजों ने भूमि और तटबंध निर्माण का कार्य किया, जिससे समाज में 'भागीरथी ओड' परंपरा भी प्रचलित हुई।",
            keyContributions = listOf(
                "महाराजा भागीरथ के पथ-प्रदर्शन में नदी-तटबंध व नहर निर्माण की परंपरा",
                "प्राचीन कोसल और पंचाल राज्यों में दुर्ग व सरोवर स्थापत्य",
                "धर्म और मर्यादा की रक्षा के लिए सूर्यवंशी सेनाओं में सहभागिता"
            )
        ),
        YugaHistoryRecord(
            id = "dwapara_yuga",
            yugaNameHindi = "द्वापर युग (Dwapara Yuga) में भूमिका",
            periodSubtitle = "महाभारत काल • इंद्रप्रस्थ एवं द्वारका",
            headline = "इंद्रप्रस्थ के दुर्ग-प्राचीर और कुरुक्षेत्र की सैन्य व्यूह-रचना",
            description = "द्वापर युग में पांडवों की राजधानी इंद्रप्रस्थ के जल-सरोवरों, राजमार्गों और सुरक्षा प्राचीरों के निर्माण तथा महाभारत युद्ध के दौरान सैन्य शिविरों और सुरक्षा खाइयों के निर्माण में ओड क्षत्रियों की महत्वपूर्ण भूमिका रही।",
            keyContributions = listOf(
                "खांडवप्रस्थ को भव्य इंद्रप्रस्थ बनाने में भूमि व जल-संरचना का योगदान",
                "द्वारका और आनर्त प्रदेश (गुजरात) के प्राचीन जल-दुर्गों का सुदृढ़ीकरण",
                "धर्मयुद्ध में पांडव पक्ष के सैन्य अभियांत्रिकी मोर्चे का संचालन"
            )
        ),
        YugaHistoryRecord(
            id = "kali_yuga",
            yugaNameHindi = "कलयुग एवं मध्यकालीन राजपूत काल",
            periodSubtitle = "राजपूताना, गुजरात, मालवा और उत्तर भारत",
            headline = "चित्तौड़, रणथंभौर, पाटन और कुंभलगढ़ से लेकर आधुनिक भारत तक",
            description = "मध्यकाल में मेवाड़, मारवाड़, ढूंढाड़, गुजरात और मालवा के विशाल किलों, बावड़ियों (रानी की वाव, सहस्रलिंग तालाब, चांद बावड़ी) और सुरक्षा दीवारों में ओड राजपूत समाज के राजाओं, सरदारों और शिल्पियों का अमूल्य योगदान रहा। आधुनिक युग में समाज के युवा प्रशासन, सेना, इंजीनियरिंग और व्यापार में देश का नाम रोशन कर रहे हैं।",
            keyContributions = listOf(
                "राजपूताना के अभेद्य दुर्गों और ऐतिहासिक बावड़ियों का निर्माण व रक्षण",
                "सती शिरोमणि माता जसमा ओडन का सर्वोच्च बलिदान और स्वाभिमान आंदोलन",
                "आधुनिक भारत में शिक्षा, प्रशासन (IAS/IPS/RAS), सेना और उद्योग में अग्रणी योगदान"
            )
        )
    )

    // Great Kings & Leaders of Oad Rajput Lineage (Section 4.3 of PRD)
    val royalKingsList: List<RoyalKingRecord> = listOf(
        RoyalKingRecord(
            id = "king_1",
            kingName = "महाराजा ओडण देव (राजा ओड्रसेन)",
            dynastyTitle = "आदि संस्थापक • ओड क्षत्रिय राजवंश",
            reignRegion = "प्राचीन उड्र-मालवा एवं मरुधरा क्षेत्र",
            era = "प्राचीन काल",
            legacySummary = "इनके पराक्रम और प्रजा-वत्सल शासन के नाम से ही समाज की पहचान 'ओड राजपूत' के रूप में सुदृढ़ हुई। इन्होंने अपने राज्य में सैकड़ों जल-दुर्गों और अकाल-राहत सरोवरों की स्थापना की।",
            monumentsAndForts = "प्राचीन ओड्रगढ़ दुर्ग एवं सहस्र-सरोवर श्रृंखला"
        ),
        RoyalKingRecord(
            id = "king_2",
            kingName = "राजा भागीरथ सिंह ओड (वंश परंपरा)",
            dynastyTitle = "जल-स्थापत्य एवं दुर्ग शिरोमणि",
            reignRegion = "उत्तर एवं पश्चिमी भारत",
            era = "पौराणिक एवं प्रारंभिक ऐतिहासिक काल",
            legacySummary = "दुर्गम पर्वतों को काटकर नदियों और नहरों की धारा मोड़ने की विद्या के कारण ओड राजपूत समाज स्वयं को भागीरथ परंपरा का गौरवशाली उत्तराधिकारी मानता है।",
            monumentsAndForts = "प्राचीन नहर तंत्र एवं पर्वतीय जल-दुर्ग"
        ),
        RoyalKingRecord(
            id = "king_3",
            kingName = "राव रूपाजी ओड एवं सरदार जसवंत सिंह",
            dynastyTitle = "स्वाभिमान रक्षक • पाटन-मालवा गढ़पति",
            reignRegion = "मालवा, मेवाड़ एवं पाटन (गुजरात)",
            era = "१२वीं शताब्दी",
            legacySummary = "सती शिरोमणि माता जसमा ओडन के कालखंड में समाज की आन-बान-शान के लिए पाटन की शाही सेना से लोहा लेने वाले वीर ओड राजपूत योद्धा, जिनके नाम से समाज के अनेक गोत्र और शाखाएँ आगे बढ़ीं।",
            monumentsAndForts = "सहस्रलिंग सरोवर पाटन एवं मालवा के गढ़"
        ),
        RoyalKingRecord(
            id = "king_4",
            kingName = "राणा संग्राम सिंह ओड (गढ़-नायक)",
            dynastyTitle = "दुर्ग रक्षक एवं सैन्य सेनापति",
            reignRegion = "मेवाड़ एवं मारवाड़ (राजस्थान)",
            era = "१५वीं - १६वीं शताब्दी",
            legacySummary = "राजपूताना के युद्धों में किलों की प्राचीर निर्माण, सुरंग व्यूह-रचना और युद्ध मोर्चे पर अदम्य साहस दिखाने वाले प्रसिद्ध ओड राजपूत सेनानायक।",
            monumentsAndForts = "मेवाड़-मारवाड़ के पर्वतीय दुर्ग एवं बावड़ियाँ"
        )
    )

    // Current Logged-In User Default Profile
    val defaultCurrentUser = SamajMember(
        uid = "usr_current_01",
        fullName = "ठाकुर राजवीर सिंह ओड",
        gotraOrLineage = "चौहान (ओड राजपूत)",
        age = 29,
        education = "B.Tech (Civil Engineering), RTU",
        areaType = AreaType.RURAL,
        state = "राजस्थान (Rajasthan)",
        district = "जयपुर (Jaipur)",
        tehsilOrCity = "सांगानेर (Sanganer)",
        villageOrWard = "मुहाना (Muhana)",
        workType = WorkType.GOVERNMENT_JOB,
        designation = "सहायक अभियंता (AEn - PWD)",
        workLocation = "जयपुर, राजस्थान",
        allowDirectCall = false,
        allowWhatsApp = true,
        maskedPhoneHint = "+91 ••••• ••210",
        publicPhoneIfAllowed = "+91 98290 11210",
        referralCode = "OAD-RAJVEER01"
    )

    // Realistic Community Directory Members across States, Districts, Villages & Cities
    val initialDirectoryMembers: List<SamajMember> = listOf(
        defaultCurrentUser,
        SamajMember(
            uid = "usr_02",
            fullName = "कुंवर विक्रम सिंह ओड",
            gotraOrLineage = "सोलंकी (ओड राजपूत)",
            age = 32,
            education = "MBA (Finance), Gujarat University",
            areaType = AreaType.RURAL,
            state = "गुजरात (Gujarat)",
            district = "पाटन (Patan)",
            tehsilOrCity = "पाटन तालुका (Patan Taluka)",
            villageOrWard = "अनावाड़ा (Anavada)",
            workType = WorkType.BUSINESS,
            designation = "निदेशक (मां जसमा इंफ्रास्ट्रक्चर प्रा. लि.)",
            workLocation = "पाटन एवं अहमदाबाद, गुजरात",
            allowDirectCall = true,
            allowWhatsApp = true,
            publicPhoneIfAllowed = "+91 98250 77441",
            adminRole = AdminRole.STATE_ADMIN,
            adminState = "गुजरात (Gujarat)",
            adminDistrict = "पाटन (Patan)"
        ),
        SamajMember(
            uid = "usr_03",
            fullName = "डॉ. पूनम कंवर ओड",
            gotraOrLineage = "राठौड़ (ओड राजपूत)",
            age = 28,
            education = "MBBS, MD (SMS Medical College)",
            areaType = AreaType.URBAN,
            state = "राजस्थान (Rajasthan)",
            district = "जयपुर (Jaipur)",
            tehsilOrCity = "जयपुर नगर निगम (Jaipur City)",
            villageOrWard = "वार्ड 18, वैशाली नगर",
            workType = WorkType.GOVERNMENT_JOB,
            designation = "चिकित्सा अधिकारी (Medical Officer)",
            workLocation = "एसएमएस अस्पताल, जयपुर",
            allowDirectCall = false,
            allowWhatsApp = false
        ),
        SamajMember(
            uid = "usr_04",
            fullName = "इं. महेंद्र सिंह ओड",
            gotraOrLineage = "पंवार (ओड राजपूत)",
            age = 27,
            education = "B.Tech (Computer Science)",
            areaType = AreaType.RURAL,
            state = "राजस्थान (Rajasthan)",
            district = "जयपुर (Jaipur)",
            tehsilOrCity = "सांगानेर (Sanganer)",
            villageOrWard = "मुहाना (Muhana)",
            workType = WorkType.PRIVATE_JOB,
            designation = "सीनियर सॉफ्टवेयर आर्किटेक्ट",
            workLocation = "इन्फोसिस कैंपस, जयपुर",
            allowDirectCall = false,
            allowWhatsApp = true,
            publicPhoneIfAllowed = "+91 97845 33901",
            adminRole = AdminRole.DISTRICT_ADMIN,
            adminState = "राजस्थान (Rajasthan)",
            adminDistrict = "जयपुर (Jaipur)"
        ),
        SamajMember(
            uid = "usr_05",
            fullName = "ठाकुर भंवरलाल सिंह ओड",
            gotraOrLineage = "भाटी (ओड राजपूत)",
            age = 54,
            education = "M.A. (History), JNVU Jodhpur",
            areaType = AreaType.RURAL,
            state = "राजस्थान (Rajasthan)",
            district = "जोधपुर (Jodhpur)",
            tehsilOrCity = "मंडोर (Mandore)",
            villageOrWard = "दईजर (Daijar)",
            workType = WorkType.GOVERNMENT_JOB,
            designation = "प्रधानाचार्य (Principal - राजकीय उच्च माध्यमिक विद्यालय)",
            workLocation = "मंडोर, जोधपुर",
            allowDirectCall = true,
            allowWhatsApp = true,
            publicPhoneIfAllowed = "+91 94141 88220",
            adminRole = AdminRole.STATE_ADMIN,
            adminState = "राजस्थान (Rajasthan)",
            adminDistrict = "जोधपुर (Jodhpur)"
        ),
        SamajMember(
            uid = "usr_06",
            fullName = "कुंवर हर्षवर्धन ओड",
            gotraOrLineage = "चौहान (ओड राजपूत)",
            age = 22,
            education = "UPSC / RAS मुख्य परीक्षा अभ्यर्थी (B.A. Hons)",
            areaType = AreaType.RURAL,
            state = "राजस्थान (Rajasthan)",
            district = "जयपुर (Jaipur)",
            tehsilOrCity = "आमेर (Amber)",
            villageOrWard = "अचरोल (Achrol)",
            workType = WorkType.STUDENT,
            designation = "सिविल सेवा प्रतियोगी छात्र (UPSC Aspirant)",
            workLocation = "गोपालपुरा बाईपास, जयपुर",
            allowDirectCall = false,
            allowWhatsApp = false
        ),
        SamajMember(
            uid = "usr_07",
            fullName = "सेठ दिलीप भाई ओड",
            gotraOrLineage = "सोलंकी (ओड राजपूत)",
            age = 41,
            education = "B.Com, LLB",
            areaType = AreaType.URBAN,
            state = "गुजरात (Gujarat)",
            district = "अहमदाबाद (Ahmedabad)",
            tehsilOrCity = "अहमदाबाद महानगर (AMC)",
            villageOrWard = "वार्ड 12, बोपल-घाटलोडिया",
            workType = WorkType.BUSINESS,
            designation = "चेयरमैन (राजपूत बिल्डकॉन एंड स्टोन एक्सपोर्ट्स)",
            workLocation = "एसजी हाईवे, अहमदाबाद",
            allowDirectCall = true,
            allowWhatsApp = true,
            publicPhoneIfAllowed = "+91 98980 65112"
        ),
        SamajMember(
            uid = "usr_08",
            fullName = "सूबेदार मेजर रणवीर सिंह ओड",
            gotraOrLineage = "तंवर (ओड राजपूत)",
            age = 46,
            education = "स्नातक (भारतीय थल सेना)",
            areaType = AreaType.RURAL,
            state = "हरियाणा (Haryana)",
            district = "हिसार (Hisar)",
            tehsilOrCity = "हांसी (Hansi)",
            villageOrWard = "सोरखी (Sorkhi)",
            workType = WorkType.GOVERNMENT_JOB,
            designation = "सूबेदार मेजर (भारतीय सेना - राजपूताना राइफल्स)",
            workLocation = "हिसार सैन्य छावनी, हरियाणा",
            allowDirectCall = false,
            allowWhatsApp = true,
            publicPhoneIfAllowed = "+91 94162 44091"
        ),
        SamajMember(
            uid = "usr_09",
            fullName = "श्रीमती अंजलि सिंह ओड",
            gotraOrLineage = "सिसोदिया (ओड राजपूत)",
            age = 31,
            education = "M.Tech (Structural Engineering)",
            areaType = AreaType.URBAN,
            state = "राजस्थान (Rajasthan)",
            district = "उदयपुर (Udaipur)",
            tehsilOrCity = "उदयपुर सिटी (Udaipur City)",
            villageOrWard = "वार्ड 7, हिरण मगरी सेक्टर-4",
            workType = WorkType.PRIVATE_JOB,
            designation = "प्रोजेक्ट मैनेजर (L&T Construction)",
            workLocation = "उदयपुर, राजस्थान",
            allowDirectCall = false,
            allowWhatsApp = false
        ),
        SamajMember(
            uid = "usr_10",
            fullName = "ठाकुर देवेंद्र सिंह ओड",
            gotraOrLineage = "परमार (ओड राजपूत)",
            age = 36,
            education = "M.Sc. (Agriculture)",
            areaType = AreaType.RURAL,
            state = "मध्य प्रदेश (Madhya Pradesh)",
            district = "उज्जैन (Ujjain)",
            tehsilOrCity = "घट्टिया (Ghatiya)",
            villageOrWard = "पानबिहार (Panbihar)",
            workType = WorkType.BUSINESS,
            designation = "संचालक (मालवा एग्रो एवं सीड्स कंपनी)",
            workLocation = "उज्जैन, मध्य प्रदेश",
            allowDirectCall = true,
            allowWhatsApp = true,
            publicPhoneIfAllowed = "+91 94250 91234",
            adminRole = AdminRole.DISTRICT_ADMIN,
            adminState = "मध्य प्रदेश (Madhya Pradesh)",
            adminDistrict = "उज्जैन (Ujjain)"
        )
    )

    // Initial Secure 1-on-1 & Regional Group Chat Rooms (Section 4.5 of PRD)
    fun buildInitialChatRooms(members: List<SamajMember>): List<ChatRoom> {
        val vikram = members.find { it.uid == "usr_02" } ?: members.first()
        val poonam = members.find { it.uid == "usr_03" } ?: members.first()
        val mahendra = members.find { it.uid == "usr_04" } ?: members.first()
        val bhanwar = members.find { it.uid == "usr_05" } ?: members.first()

        return listOf(
            // 1-on-1 Direct Chats (Instagram-style with Hidden Phone Numbers)
            ChatRoom(
                chatId = "dm_usr_current_01_usr_02",
                type = ChatRoomType.DIRECT_MESSAGE,
                title = vikram.fullName,
                subtitle = "${vikram.designation} • ${vikram.villageOrWard}, ${vikram.district}",
                regionBadge = "पाटन, गुजरात",
                peerMember = vikram,
                messages = listOf(
                    ChatMessage(
                        id = "m1",
                        senderId = vikram.uid,
                        senderName = vikram.fullName,
                        text = "जय माता जसमा जी की भाई साहब! अगले माह पाटन धाम में समाज का वार्षिक महासम्मेलन आयोजित हो रहा है।",
                        timeLabel = "10:15 AM"
                    ),
                    ChatMessage(
                        id = "m2",
                        senderId = "usr_current_01",
                        senderName = "ठाकुर राजवीर सिंह ओड",
                        text = "जय माता जसमा जी की विक्रम भाई! जयपुर जिले और सांगानेर ब्लॉक से हम ५० से अधिक समाज बंधु साथ पधार रहे हैं।",
                        timeLabel = "10:18 AM"
                    ),
                    ChatMessage(
                        id = "m3",
                        senderId = vikram.uid,
                        senderName = vikram.fullName,
                        text = "बहुत ही हर्ष की बात है! पाटन धर्मशाला में सभी के ठहरने की उत्तम व्यवस्था कर दी गई है।",
                        timeLabel = "10:21 AM"
                    )
                )
            ),
            ChatRoom(
                chatId = "dm_usr_current_01_usr_04",
                type = ChatRoomType.DIRECT_MESSAGE,
                title = mahendra.fullName,
                subtitle = "${mahendra.designation} • ${mahendra.villageOrWard}, ${mahendra.district}",
                regionBadge = "मुहाना, जयपुर",
                peerMember = mahendra,
                messages = listOf(
                    ChatMessage(
                        id = "m4",
                        senderId = mahendra.uid,
                        senderName = mahendra.fullName,
                        text = "राम-राम राजवीर जी! मैंने डायरेक्टरी में देखा आप भी मुहाना (सांगानेर) से हैं। इस रविवार गाँव की बैठक में मिलते हैं।",
                        timeLabel = "कल"
                    ),
                    ChatMessage(
                        id = "m5",
                        senderId = "usr_current_01",
                        senderName = "ठाकुर राजवीर सिंह ओड",
                        text = "जय माता जसमा जी की महेंद्र भाई! बिल्कुल, रविवार सुबह १० बजे समाज भवन में मिलते हैं।",
                        timeLabel = "कल"
                    )
                )
            ),
            ChatRoom(
                chatId = "dm_usr_current_01_usr_03",
                type = ChatRoomType.DIRECT_MESSAGE,
                title = poonam.fullName,
                subtitle = "${poonam.designation} • ${poonam.tehsilOrCity}",
                regionBadge = "जयपुर शहर",
                peerMember = poonam,
                messages = listOf(
                    ChatMessage(
                        id = "m6",
                        senderId = poonam.uid,
                        senderName = poonam.fullName,
                        text = "नमस्कार भाई साहब, जयपुर में समाज के बुजुर्गों के लिए निःशुल्क स्वास्थ्य शिविर के आयोजन हेतु आपका मार्गदर्शन चाहिए।",
                        timeLabel = "सोमवार"
                    )
                )
            ),
            ChatRoom(
                chatId = "dm_usr_current_01_usr_05",
                type = ChatRoomType.DIRECT_MESSAGE,
                title = bhanwar.fullName,
                subtitle = "${bhanwar.designation} • ${bhanwar.district}",
                regionBadge = "मंडोर, जोधपुर",
                peerMember = bhanwar,
                messages = listOf(
                    ChatMessage(
                        id = "m7",
                        senderId = bhanwar.uid,
                        senderName = bhanwar.fullName,
                        text = "जय माता जसमा! मारवाड़ क्षेत्र के प्राचीन ओड राजपूत वंशावली दस्तावेज मैंने संकलित किए हैं।",
                        timeLabel = "रविवार"
                    )
                )
            ),

            // Regional Community Group Chats (State / District / Village Level - Section 4.5)
            ChatRoom(
                chatId = "grp_rj_jaipur_samaj",
                type = ChatRoomType.REGIONAL_GROUP,
                title = "जयपुर जिला ओड राजपूत समाज ग्रुप",
                subtitle = "जिला स्तरीय समूह • सांगानेर, आमेर एवं जयपुर महानगर",
                regionBadge = "जिला ग्रुप • 418 सदस्य",
                memberCount = 418,
                isJoined = true,
                messages = listOf(
                    ChatMessage(
                        id = "gm1",
                        senderId = "usr_04",
                        senderName = "इं. महेंद्र सिंह ओड",
                        text = "सभी समाज बंधुओं को सूचित किया जाता है कि आगामी पूर्णिमा को माता जसमा की महाआरती एवं प्रतिभा सम्मान समारोह आयोजित होगा।",
                        timeLabel = "11:05 AM"
                    ),
                    ChatMessage(
                        id = "gm2",
                        senderId = "usr_03",
                        senderName = "डॉ. पूनम कंवर ओड",
                        text = "समारोह में १०वीं और १२वीं में ८५% से अधिक अंक लाने वाले समाज के छात्र-छात्राओं को सम्मानित किया जाएगा।",
                        timeLabel = "11:30 AM"
                    )
                )
            ),
            ChatRoom(
                chatId = "grp_gj_patan_dham",
                type = ChatRoomType.REGIONAL_GROUP,
                title = "पाटन धाम माता जसमा सेवा मंडल (अखिल भारतीय)",
                subtitle = "राष्ट्रीय समूह • सहस्रलिंग तालाब पाटन धाम यात्रा एवं इतिहास",
                regionBadge = "राष्ट्रीय ग्रुप • 1,280 सदस्य",
                memberCount = 1280,
                isJoined = true,
                messages = listOf(
                    ChatMessage(
                        id = "gm3",
                        senderId = "usr_02",
                        senderName = "कुंवर विक्रम सिंह ओड",
                        text = "जय सती शिरोमणि माता जसमा! पाटन मंदिर परिसर में नए यात्री निवास का निर्माण कार्य पूर्ण हो चुका है।",
                        timeLabel = "09:40 AM"
                    )
                )
            ),
            ChatRoom(
                chatId = "grp_youth_career",
                type = ChatRoomType.REGIONAL_GROUP,
                title = "ओड राजपूत युवा रोजगार एवं प्रशासनिक ग्रुप",
                subtitle = "युवा नेटवर्किंग • सरकारी नौकरी, UPSC/RAS एवं व्यापार मार्गदर्शन",
                regionBadge = "युवा ग्रुप • 865 सदस्य",
                memberCount = 865,
                isJoined = true,
                messages = listOf(
                    ChatMessage(
                        id = "gm4",
                        senderId = "usr_06",
                        senderName = "कुंवर हर्षवर्धन ओड",
                        text = "जयपुर में RAS और इंजीनियरिंग की तैयारी करने वाले युवाओं के लिए निःशुल्क टेस्ट सीरीज और नोट्स उपलब्ध हैं।",
                        timeLabel = "कल"
                    )
                )
            )
        )
    }
}

// ============================================================================
// NESTED UI STATE DATA CLASSES (Each < 18 fields to eliminate ART VerifyError)
// ============================================================================

data class AuthProfileState(
    val isShowingLoginScreen: Boolean = false,
    val loginPhoneInput: String = "",
    val loginOtpInput: String = "",
    val isOtpStep: Boolean = false,
    val isSendingOtp: Boolean = false,
    val isVerifyingOtp: Boolean = false,
    val otpResendRemainingSeconds: Int = 0,
    val lastOtpSentPhone: String = "",
    val firebaseVerificationId: String? = null,
    val firebaseAuthUid: String? = null,
    val firebaseAuthPhoneOrEmail: String? = null,
    val isCurrentAuthPhoneVerified: Boolean = false,
    val accountStatus: String = "ACTIVE",
    val isSuspended: Boolean = false,
    val isDeletedAccount: Boolean = false,
    val suspensionReason: String = "",
    val suspendedAt: Long = 0L,
    val appealMessage: String = "",
    val appealStatus: String = "NONE",
    val appealSentAt: Long = 0L,
    val isSubmittingAppeal: Boolean = false,
    val appealStatusNotice: String? = null
)

data class SuspendedUserAppealRecord(
    val uid: String = "",
    val fullName: String = "",
    val phone: String = "",
    val villageOrLocation: String = "",
    val gotra: String = "",
    val username: String = "",
    val accountStatus: String = "SUSPENDED",
    val isSuspended: Boolean = true,
    val suspensionReason: String = "",
    val suspendedAt: Long = 0L,
    val appealMessage: String = "",
    val appealStatus: String = "NONE",
    val appealSentAt: Long = 0L
)

data class DeletedAccountRecoveryRecord(
    val uid: String = "",
    val fullName: String = "",
    val phone: String = "",
    val villageOrWard: String = "",
    val district: String = "",
    val state: String = "",
    val gotra: String = "",
    val username: String = "",
    val deletedAt: Long = 0L,
    val accountStatus: String = "DELETED",
    val walletBalance: Double = 0.0,
    val isVerified: Boolean = false
)

data class AuthOnboardingState(
    val showKeystoreFingerprintDialog: Boolean = false,
    val isAdminLoginModeOnOtpScreen: Boolean = false,
    val showAdminEmailLoginDialog: Boolean = false,
    val adminLoginEmailInput: String = "",
    val adminLoginPasswordInput: String = "",
    val isAuthenticatingAdminEmail: Boolean = false,
    val showPostLoginBioDataModal: Boolean = false,
    val hasJustCompletedOtpLogin: Boolean = false,
    val bioDataValidationError: String? = null,
    val isFetchingUserProfileAfterAuth: Boolean = false,
    val userProfileFetchFailed: Boolean = false,
    val userProfileFetchErrorHindi: String? = null,
    val isMandatoryBioDataGateActive: Boolean = false,
    val isSavingBioData: Boolean = false
)

data class AppLoadingState(
    val isLoadingFeed: Boolean = true,
    val isLoadingDirectory: Boolean = true,
    val isLoadingEvents: Boolean = true,
    val isLoadingProfile: Boolean = true,
    val isLoadingAdmin: Boolean = false,
    val isRefreshing: Boolean = false,
    val firestoreErrorMessage: String? = null,
    val selectedProfileTab: Int = 0,
    val isEditingProfile: Boolean = false,
    val showReferralSheet: Boolean = false,
    val selectedLanguage: AppLanguage = AppLanguage.HINDI,
    val showSettingsScreen: Boolean = false
)

data class AdminControlState(
    val isAdminLoggedIn: Boolean = false,
    val isShowingAdminDashboard: Boolean = false,
    val adminRole: AdminRole = AdminRole.NONE,
    val adminState: String = "",
    val adminDistrict: String = "",
    val selectedAdminTab: Int = 0,
    val selectedEnterpriseSectionFilter: Int = 0,
    val verifiedSuperAdminUid: String = "",
    val subAdminCoordinators: List<SubAdminCoordinatorRecord> = emptyList(),
    val ugcModerationQueue: List<UgcModerationQueueItem> = emptyList(),
    val broadcastHistory: List<CommunityBroadcastRecord> = emptyList(),
    val exportedReportsLog: List<AdminDataExportReport> = emptyList(),
    val activeExportPreviewReport: AdminDataExportReport? = null,
    val blockedMemberIds: Set<String> = emptySet(),
    val blockedAuthorNames: Set<String> = emptySet(),
    val officialAppProfile: OfficialAppProfileConfig = OfficialAppProfileConfig(),
    val officialNotifications: List<OfficialAnnouncementNotification> = emptyList(),
    val isLoadingOfficialAppDashboard: Boolean = false,
    val officialAppDashboardLoadError: String? = null,
    val isPublishingOfficialAnnouncement: Boolean = false,
    val officialAnnouncementStatusMessage: String? = null,
    val officialAnnouncementErrorMessage: String? = null,
    val isShowingOfficialAppPublicPage: Boolean = false,
    val currentUserSamajVerified: Boolean = false,
    val currentUserGenderVerified: Boolean = false,
    val currentUserFemalePrivacyBlocked: Boolean = false,
    val currentUserDeviceSpoofFlagged: Boolean = false,
    val currentUserDeviceSpoofReason: String = "",
    val privacyVerificationQueue: List<UserPrivacyVerificationRecord> = emptyList(),
    val suspendedUsersAndAppeals: List<SuspendedUserAppealRecord> = emptyList(),
    val deletedAccountsForRecovery: List<DeletedAccountRecoveryRecord> = emptyList()
)

data class AdminConfigState(
    val homeDynamicBanners: List<HomeDynamicNoticeBanner> = emptyList(),
    val trustBankConfig: TrustBankAccountConfig = TrustBankAccountConfig(
        trustNameHindi = "",
        bankName = "",
        accountHolderName = "",
        accountNumber = "",
        ifscCode = "",
        officialUpiId = "",
        qrCodeTitleLabel = ""
    ),
    val invalidatedReceiptNumbers: Set<String> = emptySet(),
    val kundaliMilanConfig: KundaliMilanConfig = KundaliMilanConfig(approvedProfileIds = emptySet()),
    val ugcAbuseReports: List<String> = emptyList(),
    val adminPromptPreview: AdminPromptPreviewConfig = AdminPromptPreviewConfig(
        showDynamicAnnouncementOnHome = false,
        appliedHistoryLogs = emptyList()
    ),
    val maintenanceConfig: AppMaintenanceConfig = AppMaintenanceConfig(),
    val versionControlConfig: AppVersionControlConfig = AppVersionControlConfig(
        currentClientVersionCode = 1,
        minimumSupportedVersionCode = 1,
        latestPlayStoreVersionName = "",
        isForceUpdateActive = false
    ),
    val simulatedClientVersionCode: Int = 1,
    val adminUsersByUid: Map<String, SamajMember> = emptyMap(),
    val communityExpenses: List<CommunityExpenseRecord> = emptyList(),
    val auditLogs: List<AdminAuditLogEntry> = emptyList(),
    val appErrorLogs: List<AppErrorLogEntry> = emptyList(),
    val appControlConfig: AppRemoteControlConfig = AppRemoteControlConfig(),
    val remoteUiConfig: RemoteUiConfig = RemoteUiConfig()
)

data class AdminModulesState(
    val dynamicModules: List<DynamicModule> = emptyList(),
    val adminAllDynamicModules: List<DynamicModule> = emptyList(),
    val activeDynamicModule: DynamicModule? = null,
    val isSubmittingDynamicForm: Boolean = false,
    val dynamicFormStatusMessage: String? = null,
    val dynamicModuleSubmissions: List<DynamicModuleSubmission> = emptyList(),
    val isLoadingDynamicSubmissions: Boolean = false,
    val dynamicSubmissionsError: String? = null,
    val dynamicSubmissionsModuleTitle: String = "",
    val showDynamicSubmissionsDialog: Boolean = false,
    val analyticsSnapshot: AppHealthRevenueSnapshot = AppHealthRevenueSnapshot(),
    val isLoadingAnalytics: Boolean = false,
    val analyticsErrorMessage: String? = null,
    val toxicWordFilterConfig: ToxicWordFilterConfig = ToxicWordFilterConfig(totalFilteredAttempts = 0),
    val stateDemographics: List<StateDemographicMetric> = emptyList()
)

data class AdMobUiState(
    val adControlConfig: RemoteAdControlConfig = RemoteAdControlConfig(),
    val popupBannerConfig: AppOpenPopupBannerConfig = AppOpenPopupBannerConfig(
        isEnabled = false,
        imageUrl = "",
        bannerMediaUrl = "",
        bannerMediaType = "image",
        titleHindi = "",
        descriptionHindi = "",
        actionButtonTextHindi = "",
        destinationUrl = "",
        actionUrlOrTarget = ""
    ),
    val hasDismissedPopupBannerInSession: Boolean = false,
    val isUploadingPopupBanner: Boolean = false,
    val popupBannerUploadProgress: Float = 0f,
    val popupBannerUploadError: String? = null,
    val isUploadingReel: Boolean = false,
    val reelUploadProgress: Float = 0f,
    val reelUploadError: String? = null,
    val reelUploadStatusLabel: String = "",
    val pendingRetryCount: Int = 0,
    val backgroundReelQueue: List<com.example.data.PendingReelUploadItem> = emptyList(),
    val isUploadingChatMedia: Boolean = false
)

data class FeedContentState(
    val homeFeedMode: Int = 0,
    val stories: List<SocialStory> = emptyList(),
    val posts: List<SocialPost> = emptyList(),
    val reels: List<SocialReel> = emptyList(),
    val brokenReels: List<SocialReel> = emptyList(),
    val followedAuthorIds: Set<String> = emptySet(),
    val isFollowingProfileSelfDemo: Boolean = false,
    val savedPostIds: Set<String> = emptySet(),
    val baseFollowersCount: Int = 0,
    val baseFollowingCount: Int = 0,
    val focusedPostId: String? = null,
    val focusedReelId: String? = null,
    val isLoadingMorePosts: Boolean = false,
    val hasMorePosts: Boolean = true,
    val customHistoryChapters: List<HistoryChapter> = SamajSampleRepository.maaJasmaChapters,
    val customLineageKings: List<SuryavanshKingNode> = SuryavanshLineageRepository.all103Generations,
    val officialMetaByPostId: Map<String, OfficialAnnouncementMeta> = emptyMap(),
    val officialMetaByReelId: Map<String, OfficialAnnouncementMeta> = emptyMap()
)

data class HistoryReaderState(
    val selectedHistorySection: Int = 0,
    val lineageSearchQuery: String = "",
    val selectedLineageEra: LineageEraPart? = null,
    val expandedLineageEras: Set<LineageEraPart> = LineageEraPart.entries.toSet(),
    val readerFontScale: Float = 1.0f,
    val activeChapterDialog: HistoryChapter? = null
)

data class DirectoryState(
    val allMembers: List<SamajMember> = emptyList(),
    val filterAreaType: AreaType? = null,
    val filterState: String? = null,
    val filterDistrict: String? = null,
    val filterTehsilOrCity: String? = null,
    val filterVillage: String? = null,
    val searchQuery: String = "",
    val isLoadingMoreDirectory: Boolean = false,
    val hasMoreDirectory: Boolean = true,
    val precomputedFilteredMembers: List<SamajMember>? = null
)

data class ChatCallState(
    val chatRooms: List<ChatRoom> = emptyList(),
    val selectedChatSubTab: Int = 0,
    val activeChatRoomId: String? = null,
    val activeCallSession: CallSession? = null,
    val incomingCallSession: CallSession? = null,
    val liveGroupCallsByRoomId: Map<String, CallSession> = emptyMap(),
    val activeCallSignals: List<CallSignalMessage> = emptyList(),
    val wsSnapshot: WebSocketUiSnapshot = WebSocketUiSnapshot(),
    val proPageRequests: List<ProPageFriendRequest> = emptyList(),
    val proPageChats: List<ProPageChatThread> = emptyList(),
    val activeProChatId: String? = null,
    val activeProChatMessages: List<ProPageChatMessage> = emptyList(),
    val isShowingProDmInbox: Boolean = false,
    val isUploadingProChatMedia: Boolean = false,
    val proChatUploadProgress: Float = 0f,
    val proChatStatusMessage: String? = null,
    val proChatErrorMessage: String? = null,
    val pageGenderByHandle: Map<String, String> = emptyMap(),
    val pageVerifiedByHandle: Map<String, Boolean> = emptyMap()
)

data class MatrimonyJobState(
    val activeServiceModule: SamajServiceModule? = null,
    val matrimonyProfiles: List<MatrimonyProfile> = emptyList(),
    val matrimonyGenderFilter: MatrimonyGender? = null,
    val matrimonyMinAge: Int = 21,
    val matrimonyMaxAge: Int = 35,
    val excludeSelfGotra: Boolean = true,
    val excludeNanihalGotra: Boolean = true,
    val userSelfGotraForMatrimony: String = "",
    val userNanihalGotraForMatrimony: String = "",
    val matrimonyManglikFilter: ManglikStatus? = null,
    val matrimonySearchQuery: String = "",
    val jobsOrBusinessSubTab: Int = 0,
    val jobListings: List<SamajJobListing> = emptyList(),
    val businessListings: List<SamajBusinessListing> = emptyList(),
    val selectedJobCategory: JobCategory? = null,
    val jobBusinessSearchQuery: String = ""
)

data class BloodEventIdState(
    val bloodDonors: List<BloodDonorRecord> = emptyList(),
    val bloodSosRequests: List<BloodSosRequest> = emptyList(),
    val currentUserBloodGroup: BloodGroup = BloodGroup.O_POS,
    val isCurrentUserActiveDonor: Boolean = false,
    val currentUserAllowBloodCall: Boolean = false,
    val bloodFilterGroup: BloodGroup? = null,
    val bloodFilterState: String? = null,
    val bloodFilterDistrict: String? = null,
    val bloodFilterTehsil: String? = null,
    val eventsOrCondolenceSubTab: Int = 0,
    val calendarEvents: List<SamajCalendarEvent> = emptyList(),
    val condolenceNotices: List<CondolenceNotice> = emptyList(),
    val mentorProfiles: List<SamajMentorProfile> = emptyList(),
    val guidanceResources: List<GuidanceResourceItem> = emptyList(),
    val digitalIdCardMeta: DigitalSamajIdCardMeta = DigitalSamajIdCardMeta(
        membershipIdNumber = "",
        issueDateHindi = "",
        qrVerificationToken = ""
    ),
    val isDigitalIdHorizontal: Boolean = false,
    val showDigitalIdModalInProfile: Boolean = false
)

data class DonationStayEmergencyState(
    val donationCauses: List<DonationCauseItem> = emptyList(),
    val donationReceipts: List<DigitalDonationReceipt> = emptyList(),
    val latestGeneratedReceipt: DigitalDonationReceipt? = null,
    val dharmashalaListings: List<DharmashalaStayListing> = emptyList(),
    val dharmashalaBookings: List<DharmashalaBookingRecord> = emptyList(),
    val selectedStayCategory: StayFacilityCategory = StayFacilityCategory.ALL,
    val selectedStayCityFilter: String? = null,
    val legalAdvisors: List<LegalAidAdvisorProfile> = emptyList(),
    val selectedLegalCategory: LegalAidCategory? = null,
    val panchayatPolls: List<SamajPanchayatPoll> = emptyList(),
    val liveUserLocationLatLng: EmergencyLatLng? = null,
    val nearbyEmergencyHelpers: List<NearbyEmergencyHelper> = emptyList(),
    val selectedDistressReasonHindi: String = EmergencyRadarSampleRepository.presetDistressReasonsHindi.first(),
    val incomingEmergencyAlert: IncomingEmergencyAlert? = null,
    val activeEmergencyTrackingSession: LiveEmergencyTrackingSession? = null,
    val isShowingLiveTrackingFullScreen: Boolean = false,
    val completedEmergencySessionsCount: Int = 0
)

data class CreatorMonetizationUiFlags(
    val isSubmittingMonetizationRequest: Boolean = false,
    val isSubmittingPayoutRequest: Boolean = false,
    val isPostingBrandCollab: Boolean = false,
    val isSavingMonetizationConfig: Boolean = false,
    val monetizationStatusMessage: String? = null,
    val monetizationErrorMessage: String? = null
)

data class ProfessionalIdentityState(
    val myProfessionalPage: ProfessionalPageProfile? = null,
    val publishAsProfessionalPage: Boolean = false,
    val isSavingProfessionalPage: Boolean = false,
    val professionalPageStatusMessage: String? = null,
    val professionalPageErrorMessage: String? = null,
    val publicProfessionalPages: List<ProfessionalPageProfile> = emptyList(),
    val followedProfessionalUsernames: Set<String> = emptySet(),
    val selectedPublicPageToInspect: ProfessionalPageProfile? = null
)

data class CreatorMonetizationState(
    val creatorTotalReach: Long = 0L,
    val creatorTotalReelViews: Long = 0L,
    val creatorValidMonetizedViews: Long = 0L,
    // Reels watch time tracking (seconds mein)
    val creatorTotalWatchTimeSeconds: Long = 0L,
    val creatorMonetizationStatus: MonetizationStatus = MonetizationStatus.LOCKED,
    val creatorMonetizationRequestId: String = "",
    val creatorMonetizationSubmittedAtMillis: Long = 0L,
    val creatorWalletBalance: Double = 0.0,
    val creatorTotalEarnedInr: Double = 0.0,
    val creatorTotalWithdrawnInr: Double = 0.0,
    val creatorMonetizationConfig: CreatorMonetizationConfig = CreatorMonetizationConfig(),
    val myPayoutRequests: List<PayoutRequest> = emptyList(),
    val brandCollabOffers: List<BrandCollabOffer> = emptyList(),
    val adminMonetizationRequests: List<MonetizationApplication> = emptyList(),
    val adminPayoutRequests: List<PayoutRequest> = emptyList(),
    val uiFlags: CreatorMonetizationUiFlags = CreatorMonetizationUiFlags(),
    val professionalIdentity: ProfessionalIdentityState = ProfessionalIdentityState()
) {
    val isSubmittingMonetizationRequest: Boolean get() = uiFlags.isSubmittingMonetizationRequest
    val isSubmittingPayoutRequest: Boolean get() = uiFlags.isSubmittingPayoutRequest
    val isPostingBrandCollab: Boolean get() = uiFlags.isPostingBrandCollab
    val isSavingMonetizationConfig: Boolean get() = uiFlags.isSavingMonetizationConfig
    val monetizationStatusMessage: String? get() = uiFlags.monetizationStatusMessage
    val monetizationErrorMessage: String? get() = uiFlags.monetizationErrorMessage
}

data class ReferralTimerState(
    val todayActiveSeconds: Long = 0L,
    val todayPaidSeconds: Long = 0L,
    val myTotalActiveSeconds: Long = 0L,
    val myDailyActiveSecondsMap: Map<String, Long> = emptyMap(),
    val timeUsageTotalEarnedInr: Double = 0.0,
    val isForegroundTimerRunning: Boolean = false
)

data class ReferralUiFlagsState(
    val isSubmittingReferralPayout: Boolean = false,
    val isApplyingReferralCode: Boolean = false,
    val showPostProfileReferralCodePrompt: Boolean = false,
    val referralStatusMessage: String? = null,
    val referralErrorMessage: String? = null,
    val blockedReferralUids: Set<String> = emptySet(),
    val isSavingReferralSettings: Boolean = false
)

data class ReferralEarnState(
    val myReferralCode: String = "",
    val referredByCode: String = "",
    val referralWalletBalance: Double = 0.0,
    val referralTotalEarnedInr: Double = 0.0,
    val referralTotalWithdrawnInr: Double = 0.0,
    val myActiveDates: List<String> = emptyList(),
    val myProfileCompletedRewarded: Boolean = false,
    val myActiveDaysRewarded: Boolean = false,
    val referralSettings: ReferralSettings = ReferralSettings(),
    val referredMembers: List<ReferralMemberRecord> = emptyList(),
    val referralPayoutRequests: List<ReferralPayoutRequest> = emptyList(),
    val timeUsageWalletBalance: Double = 0.0,
    val adminAllReferrals: List<ReferralMemberRecord> = emptyList(),
    val adminReferralPayoutRequests: List<ReferralPayoutRequest> = emptyList(),
    val timer: ReferralTimerState = ReferralTimerState(),
    val uiFlags: ReferralUiFlagsState = ReferralUiFlagsState()
) {
    val isSubmittingReferralPayout: Boolean get() = uiFlags.isSubmittingReferralPayout
    val isApplyingReferralCode: Boolean get() = uiFlags.isApplyingReferralCode
    val showPostProfileReferralCodePrompt: Boolean get() = uiFlags.showPostProfileReferralCodePrompt
    val referralStatusMessage: String? get() = uiFlags.referralStatusMessage
    val referralErrorMessage: String? get() = uiFlags.referralErrorMessage
    val blockedReferralUids: Set<String> get() = uiFlags.blockedReferralUids
    val isSavingReferralSettings: Boolean get() = uiFlags.isSavingReferralSettings
    val todayActiveSeconds: Long get() = timer.todayActiveSeconds
    val todayPaidSeconds: Long get() = timer.todayPaidSeconds
    val myTotalActiveSeconds: Long get() = timer.myTotalActiveSeconds
    val myDailyActiveSecondsMap: Map<String, Long> get() = timer.myDailyActiveSecondsMap
    val timeUsageTotalEarnedInr: Double get() = timer.timeUsageTotalEarnedInr
    val isForegroundTimerRunning: Boolean get() = timer.isForegroundTimerRunning
}

data class BlueTickUiState(
    val blueTickPlans: List<BlueTickPlan> = BlueTickPlansCatalog.defaultPlans,
    val showBlueTickSubscriptionDialog: Boolean = false,
    val isProcessingBlueTickPurchase: Boolean = false,
    val blueTickStatusMessage: String? = null,
    val billingSnapshot: BlueTickBillingSnapshot = BlueTickBillingSnapshot(),
    val myGenderChangeRequests: List<GenderChangeRequest> = emptyList(),
    val adminGenderChangeRequests: List<GenderChangeRequest> = emptyList()
)

data class HistoryAndBlueTickState(
    val selectedHistorySection: Int = 0,
    val lineageSearchQuery: String = "",
    val selectedLineageEra: LineageEraPart? = null,
    val expandedLineageEras: Set<LineageEraPart> = LineageEraPart.entries.toSet(),
    val readerFontScale: Float = 1.0f,
    val blueTickPlans: List<BlueTickPlan> = BlueTickPlansCatalog.defaultPlans,
    val showBlueTickSubscriptionDialog: Boolean = false,
    val isProcessingBlueTickPurchase: Boolean = false,
    val blueTickStatusMessage: String? = null,
    val billingSnapshot: BlueTickBillingSnapshot = BlueTickBillingSnapshot(),
    val myGenderChangeRequests: List<GenderChangeRequest> = emptyList(),
    val adminGenderChangeRequests: List<GenderChangeRequest> = emptyList()
)

// Account deletion aur re-auth dialog ka UI state
data class AccountDeletionUiState(
    val isDeletingAccount: Boolean = false,
    val showReauthDialog: Boolean = false,
    val reauthReasonHindi: String = "",
    val reauthErrorHindi: String? = null,
    val isReauthenticating: Boolean = false,
    val reauthPhoneInput: String = "",
    val reauthVerificationId: String? = null,
    val isSendingReauthOtp: Boolean = false,
    val isReauthOtpSent: Boolean = false,
    val providerIds: List<String> = emptyList()
)


