package com.example.model

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SocialComment(
    val id: String,
    val authorId: String = "",
    val authorName: String,
    val authorLocation: String,
    val avatarStyleId: Int,
    val text: String,
    val timeAgo: String
)

data class SocialStory(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorLocation: String,
    val avatarStyleId: Int,
    val titleHindi: String,
    val subtitleHindi: String,
    val badgeText: String,
    val timeAgo: String,
    val viewsCount: Int,
    val isOwnStory: Boolean = false,
    val isViewed: Boolean = false,
    val visualThemeId: Int = 0,
    val useMaaJasmaPhoto: Boolean = false,
    val mediaUrl: String = "",
    val mediaType: String = "TEXT",
    val mediaFilterId: String = "ORIGINAL",
    val overlayText: String = "",
    val overlayEmoji: String = "",
    val overlayTextColorHex: String = "#FFFFFF",
    val overlayPosition: String = "CENTER",
    val audioTrackName: String = "",
    val audioArtistName: String = "",
    val audioPreviewUrl: String = "",
    val audioArtworkUrl: String = "",
    val authorType: String = "PERSONAL",
    val proPageHandle: String = "",
    val authorAvatarUrl: String = ""
)

data class SocialPost(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorLocation: String,
    val authorDesignation: String,
    val avatarStyleId: Int,
    val timeAgo: String,
    val categoryTag: String,
    val bannerTitleHindi: String,
    val bannerSubtitleHindi: String,
    val captionHindi: String,
    val likesCount: Int,
    val isLiked: Boolean = false,
    val sharesCount: Int = 0,
    val viewsCount: Int = 0,
    val visualThemeId: Int = 0,
    val useMaaJasmaPhoto: Boolean = false,
    val mediaUrl: String = "",
    val mediaType: String = "TEXT",
    val mediaFilterId: String = "ORIGINAL",
    val overlayText: String = "",
    val overlayEmoji: String = "",
    val overlayTextColorHex: String = "#FFFFFF",
    val overlayPosition: String = "CENTER",
    val comments: List<SocialComment> = emptyList(),
    val authorType: String = "PERSONAL",
    val proPageHandle: String = "",
    val authorAvatarUrl: String = ""
)

data class SocialReel(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorLocation: String,
    val avatarStyleId: Int,
    val reelTitleHindi: String,
    val captionHindi: String,
    val audioTrackName: String,
    val viewsCount: Int,
    val viewsLabel: String, // e.g., "0 व्यूज"
    val likesCount: Int,
    val isLiked: Boolean = false,
    val sharesCount: Int = 0,
    val visualThemeId: Int = 0,
    val useMaaJasmaPhoto: Boolean = false,
    val mediaUrl: String = "",
    val mediaType: String = "TEXT",
    val videoUrl: String = "",
    val thumbnailUrl: String = "",
    val mediaFilterId: String = "ORIGINAL",
    val overlayText: String = "",
    val overlayEmoji: String = "",
    val overlayTextColorHex: String = "#FFFFFF",
    val overlayPosition: String = "CENTER",
    val audioArtistName: String = "",
    val audioPreviewUrl: String = "",
    val audioArtworkUrl: String = "",
    val comments: List<SocialComment> = emptyList(),
    val createdAtMillis: Long = 0L,
    val status: String = "ready",
    val authorType: String = "PERSONAL",
    val proPageHandle: String = "",
    val authorAvatarUrl: String = ""
)

/**
 * केवल वही रील फीड में दिखाएँ जिसका status="ready" हो और videoUrl https:// से शुरू होता हो।
 * खाली, content:// या file:// videoUrl वाली रील्स को अधूरा/टूटा माना जाता है।
 */
fun SocialReel.isReadyPlayableHttpsReel(): Boolean {
    val cleanUrl = videoUrl.trim()
    return status.equals("ready", ignoreCase = true) &&
        cleanUrl.startsWith("https://", ignoreCase = true) &&
        cleanUrl.length > 12 &&
        cleanUrl.none { it.isWhitespace() }
}

object SocialSampleRepository {

    val initialStories: List<SocialStory> = emptyList()

    val initialPosts: List<SocialPost> = emptyList()

    val initialReels: List<SocialReel> = emptyList()
}

// ============================================================================
// CREATOR DASHBOARD, ANTI-FRAUD UNIQUE VIEWS & MONETIZATION MODELS
// ============================================================================

object MonetizationConfig {
    const val FOLLOWERS_TARGET: Int = 1_000
    const val VALID_REEL_VIEWS_TARGET: Int = 10_000
    // Reels watch time target: 60 minutes (3,600 seconds)
    const val WATCH_TIME_TARGET_SECONDS: Long = 3_600L
    const val VIEW_COOLDOWN_MILLIS: Long = 24L * 60L * 60L * 1000L // 24 hours
    const val MIN_VIEW_DWELL_MILLIS: Long = 1_500L // anti-fraud dwell threshold
    const val WATCH_TIME_REPORT_INTERVAL_SECONDS: Long = 5L // har 5 sec mein active reel watch time report
    const val DEFAULT_PAYOUT_PER_1000_VIEWS_INR: Double = 2.50
    const val ESTIMATED_ADMOB_ECPM_INR: Double = 10.00 // ~75% retained by Admin at ₹2.50 payout
    const val ADMIN_BRAND_COMMISSION_PERCENT: Double = 30.0
    const val CREATOR_BRAND_SHARE_PERCENT: Double = 70.0
    const val MIN_WITHDRAWAL_INR: Double = 500.0
    const val ADMIN_CONFIG_DOC_ID: String = "creator_monetization"
}

enum class MonetizationStatus(val hindiLabel: String) {
    LOCKED("लॉक — लक्ष्य पूरा करें"),
    ELIGIBLE("अनलॉक — आवेदन के लिए तैयार"),
    PENDING("समीक्षाधीन (Pending)"),
    APPROVED("सक्रिय (Approved)"),
    REJECTED("अस्वीकृत (Rejected)");

    companion object {
        fun fromStoredValue(raw: String?): MonetizationStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: LOCKED
    }
}

fun formatMetricCount(value: Long): String =
    String.format(Locale.US, "%,d", value.coerceAtLeast(0L))

fun formatInrAmount(amount: Double): String =
    "₹${String.format(Locale.US, "%,.2f", amount.coerceAtLeast(0.0))}"

fun formatCompactViewsLabel(views: Int): String {
    val safe = views.coerceAtLeast(0)
    return when {
        safe >= 1_000_000 -> "${String.format(Locale.US, "%.1f", safe / 1_000_000.0).removeSuffix(".0")}M व्यूज"
        safe >= 1_000 -> "${String.format(Locale.US, "%.1f", safe / 1_000.0).removeSuffix(".0")}K व्यूज"
        else -> "$safe व्यूज"
    }
}

// Watch seconds ko compact format mein dikhane ke liye helper (jaise 45s, 12m 30s, 2h 15m)
fun formatWatchTimeLabel(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val hours = safe / 3_600L
    val minutes = (safe % 3_600L) / 60L
    val seconds = safe % 60L
    return when {
        hours > 0L -> if (minutes > 0L) "${hours}h ${minutes}m" else "${hours}h"
        minutes > 0L -> if (seconds > 0L) "${minutes}m ${seconds}s" else "${minutes}m"
        else -> "${seconds}s"
    }
}

// Watch seconds ka detailed minutes aur seconds breakdown
fun formatWatchTimeBreakdownLabel(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val totalMinutes = safe / 60L
    val remSeconds = safe % 60L
    return "${formatMetricCount(totalMinutes)} min • ${remSeconds} sec (${formatMetricCount(safe)}s)"
}

@Keep
@IgnoreExtraProperties
data class CreatorMetrics(
    val totalReach: Long = 0L,
    val totalReelViews: Long = 0L,
    val validMonetizedViews: Long = 0L,
    val totalWatchTimeSeconds: Long = 0L,
    val followersCount: Int = 0,
    val engagementCount: Long = 0L,
    val engagementRatePercent: Float = 0f,
    val monetizationStatus: MonetizationStatus = MonetizationStatus.LOCKED,
    val monetizationRequestId: String = "",
    val monetizationSubmittedAtMillis: Long = 0L,
    val walletBalance: Double = 0.0,
    val totalEarnedInr: Double = 0.0,
    val totalWithdrawnInr: Double = 0.0,
    val payoutPer1000Views: Double = MonetizationConfig.DEFAULT_PAYOUT_PER_1000_VIEWS_INR,
    val isGlobalMonetizationEnabled: Boolean = true,
    val followersTarget: Int = MonetizationConfig.FOLLOWERS_TARGET,
    val validReelViewsTarget: Long = MonetizationConfig.VALID_REEL_VIEWS_TARGET.toLong(),
    val watchTimeTargetSeconds: Long = MonetizationConfig.WATCH_TIME_TARGET_SECONDS
) {
    val effectiveFollowersTarget: Int
        get() = followersTarget.coerceAtLeast(1)

    val effectiveViewsTarget: Long
        get() = validReelViewsTarget.coerceAtLeast(1L)

    val effectiveWatchTimeTargetSeconds: Long
        get() = watchTimeTargetSeconds.coerceAtLeast(1L)

    val estimatedEarningsFromValidViews: Double
        get() = (validMonetizedViews.toDouble() / 1_000.0) * payoutPer1000Views.coerceAtLeast(0.0)

    val canWithdraw: Boolean
        get() = monetizationStatus == MonetizationStatus.APPROVED &&
            walletBalance >= MonetizationConfig.MIN_WITHDRAWAL_INR

    val withdrawalRemainingInr: Double
        get() = (MonetizationConfig.MIN_WITHDRAWAL_INR - walletBalance).coerceAtLeast(0.0)

    val followersRemaining: Int
        get() = (effectiveFollowersTarget - followersCount).coerceAtLeast(0)

    val validViewsRemaining: Long
        get() = (effectiveViewsTarget - validMonetizedViews).coerceAtLeast(0L)

    val watchTimeRemainingSeconds: Long
        get() = (effectiveWatchTimeTargetSeconds - totalWatchTimeSeconds).coerceAtLeast(0L)

    val followersProgress: Float
        get() = (followersCount.toFloat() / effectiveFollowersTarget.toFloat()).coerceIn(0f, 1f)

    val validViewsProgress: Float
        get() = (validMonetizedViews.toFloat() / effectiveViewsTarget.toFloat()).coerceIn(0f, 1f)

    val watchTimeProgress: Float
        get() = (totalWatchTimeSeconds.toFloat() / effectiveWatchTimeTargetSeconds.toFloat()).coerceIn(0f, 1f)

    val isFollowersTargetMet: Boolean
        get() = followersCount >= effectiveFollowersTarget

    val isViewsTargetMet: Boolean
        get() = validMonetizedViews >= effectiveViewsTarget

    val isWatchTimeTargetMet: Boolean
        get() = totalWatchTimeSeconds >= effectiveWatchTimeTargetSeconds

    // Valid Views YA Watch Time dono mein se koi ek poora hone par view/watch criteria poora mana jayega
    val isViewsOrWatchTimeMet: Boolean
        get() = isViewsTargetMet || isWatchTimeTargetMet

    val isMonetizationUnlocked: Boolean
        get() = isFollowersTargetMet && isViewsOrWatchTimeMet

    val completedTargetsCount: Int
        get() = (if (isFollowersTargetMet) 1 else 0) + (if (isViewsOrWatchTimeMet) 1 else 0)

    val followersProgressMessageHindi: String
        get() {
            val done = formatMetricCount(followersCount.toLong())
            val remaining = formatMetricCount(followersRemaining.toLong())
            val target = formatMetricCount(effectiveFollowersTarget.toLong())
            return if (isFollowersTargetMet) {
                "पूर्ण: $done फ़ॉलोअर्स • शेष: 0 — मोनेटाइज़ेशन के लिए $target फ़ॉलोअर्स का लक्ष्य पूर्ण! ✅"
            } else {
                "पूर्ण: $done फ़ॉलोअर्स • शेष: $remaining फ़ॉलोअर्स — मोनेटाइज़ेशन ऑन करने के लिए $target का लक्ष्य पूरा करें"
            }
        }

    val validViewsProgressMessageHindi: String
        get() {
            val done = formatMetricCount(validMonetizedViews)
            val remaining = formatMetricCount(validViewsRemaining)
            val target = formatMetricCount(effectiveViewsTarget)
            return if (isViewsTargetMet) {
                "पूर्ण: $done व्यूज़ • शेष: 0 — मोनेटाइज़ेशन के लिए $target व्यूज़ का लक्ष्य पूर्ण! ✅"
            } else {
                "पूर्ण: $done व्यूज़ • शेष: $remaining व्यूज़ — मोनेटाइज़ेशन ऑन करने के लिए $target का लक्ष्य पूरा करें"
            }
        }

    val watchTimeProgressMessageHindi: String
        get() {
            val done = formatWatchTimeLabel(totalWatchTimeSeconds)
            val remaining = formatWatchTimeLabel(watchTimeRemainingSeconds)
            val target = formatWatchTimeLabel(effectiveWatchTimeTargetSeconds)
            return if (isWatchTimeTargetMet) {
                "Poora hua: $done watch time • Shesh: 0 — $target ka target complete! ✅"
            } else {
                "Poora hua: $done • Shesh: $remaining — Valid Views ya $target watch time poora karein"
            }
        }
}

@Keep
@IgnoreExtraProperties
data class UniqueContentViewRecord(
    val viewerUid: String = "",
    val contentId: String = "",
    val contentType: String = "REEL",
    val creatorUid: String = "",
    val lastViewedAtMillis: Long = 0L,
    val viewCount: Long = 1L
)

@Keep
@IgnoreExtraProperties
data class MonetizationApplication(
    val id: String = "",
    val creatorUid: String = "",
    val creatorName: String = "",
    val creatorLocation: String = "",
    val followersCount: Int = 0,
    val totalReach: Long = 0L,
    val totalReelViews: Long = 0L,
    val validMonetizedViews: Long = 0L,
    val engagementCount: Long = 0L,
    val engagementRatePercent: Double = 0.0,
    val status: String = "PENDING",
    val payoutNote: String = "",
    val submittedAtMillis: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class CreatorMonetizationConfig(
    val isGlobalMonetizationEnabled: Boolean = true,
    val payoutPer1000Views: Double = MonetizationConfig.DEFAULT_PAYOUT_PER_1000_VIEWS_INR,
    val platformCommissionPercent: Double = MonetizationConfig.ADMIN_BRAND_COMMISSION_PERCENT,
    val followersTarget: Int = MonetizationConfig.FOLLOWERS_TARGET,
    val validReelViewsTarget: Long = MonetizationConfig.VALID_REEL_VIEWS_TARGET.toLong(),
    val updatedByUid: String = "",
    val updatedAtMillis: Long = 0L
) {
    val estimatedProfitMarginPercent: Int
        get() {
            val base = MonetizationConfig.ESTIMATED_ADMOB_ECPM_INR
            val margin = ((base - payoutPer1000Views) / base) * 100.0
            return margin.toInt().coerceIn(0, 100)
        }
}

enum class PayoutRequestStatus(val hindiLabel: String) {
    PENDING("प्रतीक्षारत (Pending)"),
    PAID("भुगतान पूर्ण (Paid)"),
    REJECTED("अस्वीकृत (Rejected)");

    companion object {
        fun fromStoredValue(raw: String?): PayoutRequestStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class PayoutRequest(
    val id: String = "",
    val creatorUid: String = "",
    val creatorName: String = "",
    val upiId: String = "",
    val accountHolderName: String = "",
    val amountInr: Double = 0.0,
    val status: String = "PENDING",
    val utrReferenceId: String = "",
    val adminNote: String = "",
    val requestedAtMillis: Long = 0L,
    val processedAtMillis: Long = 0L
) {
    val resolvedStatus: PayoutRequestStatus
        get() = PayoutRequestStatus.fromStoredValue(status)
}

enum class BrandCollabStatus(val hindiLabel: String) {
    OPEN("उपलब्ध (Open)"),
    ACCEPTED("स्वीकृत (Accepted)"),
    COMPLETED("पूर्ण (Completed)"),
    CLOSED("बंद (Closed)");

    companion object {
        fun fromStoredValue(raw: String?): BrandCollabStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: OPEN
    }
}

@Keep
@IgnoreExtraProperties
data class BrandCollabOffer(
    val id: String = "",
    val businessName: String = "",
    val businessOwnerUid: String = "",
    val businessLocation: String = "",
    val offerTitleHindi: String = "",
    val offerDescriptionHindi: String = "",
    val contactPhone: String = "",
    val totalBudgetInr: Double = 0.0,
    val platformCommissionPercent: Double = MonetizationConfig.ADMIN_BRAND_COMMISSION_PERCENT,
    val adminCommissionInr: Double = 0.0,
    val creatorShareInr: Double = 0.0,
    val status: String = "OPEN",
    val acceptedByCreatorUid: String = "",
    val acceptedByCreatorName: String = "",
    val createdAtMillis: Long = 0L
) {
    val resolvedStatus: BrandCollabStatus
        get() = BrandCollabStatus.fromStoredValue(status)

    val effectiveAdminCommissionInr: Double
        get() = if (adminCommissionInr > 0.0) adminCommissionInr else (totalBudgetInr * (platformCommissionPercent / 100.0))

    val effectiveCreatorShareInr: Double
        get() = if (creatorShareInr > 0.0) creatorShareInr else (totalBudgetInr - effectiveAdminCommissionInr).coerceAtLeast(0.0)
}

@Keep
@IgnoreExtraProperties
data class ProfessionalPageProfile(
    val ownerUid: String = "",
    val username: String = "",
    val pageTitle: String = "",
    val pageCategory: String = "डिजिटल क्रिएटर",
    val pageBio: String = "",
    val pageAvatarUrl: String = "",
    val followersCount: Int = 0,
    val totalReach: Long = 0L,
    val totalReelViews: Long = 0L,
    val validMonetizedViews: Long = 0L,
    val isActive: Boolean = true,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
) {
    val normalizedHandle: String
        get() = username.trim().lowercase(Locale.US).removePrefix("@")

    val displayAtHandle: String
        get() = if (normalizedHandle.isBlank()) "" else "@$normalizedHandle"
}

object ProfessionalPageHelper {
    val DEFAULT_CATEGORIES: List<String> = listOf(
        "डिजिटल क्रिएटर",
        "समाज इतिहास व संस्कृति",
        "शिक्षा व मार्गदर्शन",
        "भक्ति व दर्शन",
        "कला व मनोरंजन",
        "समाज समाचार व अपडेट",
        "व्यापार व उद्यम"
    )

    fun normalizeUsername(raw: String): String {
        return raw.trim()
            .lowercase(Locale.US)
            .removePrefix("@")
            .filter { it in 'a'..'z' || it in '0'..'9' || it == '_' || it == '.' }
            .take(28)
    }

    fun isValidUsername(raw: String): Boolean {
        val clean = normalizeUsername(raw)
        return clean.matches(Regex("^[a-z0-9][a-z0-9_.]{2,27}$"))
    }

    fun isProfessionalIdentityPost(post: SocialPost): Boolean {
        return post.authorType.equals("PROFESSIONAL_PAGE", ignoreCase = true) ||
            post.proPageHandle.trim().startsWith("@") ||
            post.authorDesignation.trim().startsWith("@") ||
            post.authorLocation.trim().startsWith("@")
    }

    fun isProfessionalIdentityReel(reel: SocialReel): Boolean {
        return reel.authorType.equals("PROFESSIONAL_PAGE", ignoreCase = true) ||
            reel.proPageHandle.trim().startsWith("@") ||
            reel.authorLocation.trim().startsWith("@")
    }

    fun isProfessionalIdentityStory(story: SocialStory): Boolean {
        return story.authorType.equals("PROFESSIONAL_PAGE", ignoreCase = true) ||
            story.proPageHandle.trim().startsWith("@") ||
            story.authorLocation.trim().startsWith("@")
    }

    fun extractProfessionalUsername(
        location: String,
        designation: String = "",
        proPageHandle: String = ""
    ): String {
        val raw = when {
            proPageHandle.trim().startsWith("@") -> proPageHandle.trim()
            proPageHandle.isNotBlank() -> "@${proPageHandle.trim()}"
            designation.trim().startsWith("@") -> designation.trim()
            location.trim().startsWith("@") -> location.trim()
            else -> ""
        }
        if (raw.isBlank()) return ""
        val firstToken = raw.substringAfter("@")
            .substringBefore(" ")
            .substringBefore("•")
            .trim()
        return normalizeUsername(firstToken)
    }

    fun matchesPostHandle(post: SocialPost, targetHandle: String): Boolean {
        val cleanTarget = normalizeUsername(targetHandle)
        if (cleanTarget.isBlank()) return false
        return isProfessionalIdentityPost(post) &&
            extractProfessionalUsername(post.authorLocation, post.authorDesignation, post.proPageHandle) == cleanTarget
    }

    fun matchesReelHandle(reel: SocialReel, targetHandle: String): Boolean {
        val cleanTarget = normalizeUsername(targetHandle)
        if (cleanTarget.isBlank()) return false
        return isProfessionalIdentityReel(reel) &&
            extractProfessionalUsername(reel.authorLocation, "", reel.proPageHandle) == cleanTarget
    }
}

data class ProfessionalIdentityBridgeData(
    val myProfessionalPage: ProfessionalPageProfile? = null,
    val publishAsProfessionalPage: Boolean = false,
    val canCreateProfessionalPage: Boolean = true,
    val isSavingProfessionalPage: Boolean = false,
    val professionalPageStatusMessage: String? = null,
    val professionalPageErrorMessage: String? = null,
    val publicProfessionalPagesByUsername: Map<String, ProfessionalPageProfile> = emptyMap(),
    val followedProfessionalUsernames: Set<String> = emptySet(),
    val isViewerSuperAdmin: Boolean = false,
    val allPosts: List<SocialPost> = emptyList(),
    val allReels: List<SocialReel> = emptyList(),
    val selectedPublicPageToInspect: ProfessionalPageProfile? = null
)

data class CreatorDashboardBridgeState(
    val isActive: Boolean = false,
    val creatorUid: String = "",
    val creatorName: String = "",
    val creatorLocation: String = "",
    val metrics: CreatorMetrics = CreatorMetrics(),
    val isGlobalMonetizationEnabled: Boolean = true,
    val payoutRequests: List<PayoutRequest> = emptyList(),
    val brandCollabOffers: List<BrandCollabOffer> = emptyList(),
    val isSubmittingApplication: Boolean = false,
    val isSubmittingPayout: Boolean = false,
    val isPostingBrandCollab: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val identity: ProfessionalIdentityBridgeData = ProfessionalIdentityBridgeData()
)

/**
 * Lightweight in-memory bridge connecting SamajViewModel creator metrics & actions
 * to SocialMediaComponents without modifying ProfileBioDataScreen or HomeHistoryScreen.
 * Holds no Activity or Context references and is cleared in ViewModel.onCleared().
 */
object CreatorDashboardLiveBridge {
    private val _state = MutableStateFlow(CreatorDashboardBridgeState())
    val state: StateFlow<CreatorDashboardBridgeState> = _state.asStateFlow()

    @Volatile
    var onRecordReelView: ((reelId: String, creatorUid: String) -> Unit)? = null

    @Volatile
    var onRecordReelWatchSeconds: ((reelId: String, creatorUid: String, watchedSeconds: Long) -> Unit)? = null

    @Volatile
    var onRecordPostView: ((postId: String, creatorUid: String) -> Unit)? = null

    @Volatile
    var onSubmitMonetizationRequest: ((payoutNote: String) -> Unit)? = null

    @Volatile
    var onSubmitPayoutRequest: ((upiId: String, accountHolderName: String, amountInr: Double) -> Unit)? = null

    @Volatile
    var onPostBrandCollabOffer: ((
        businessName: String,
        location: String,
        title: String,
        description: String,
        contactPhone: String,
        totalBudgetInr: Double
    ) -> Unit)? = null

    @Volatile
    var onAcceptBrandCollabOffer: ((offerId: String) -> Unit)? = null

    @Volatile
    var onRefreshCreatorMetrics: (() -> Unit)? = null

    @Volatile
    var onClearStatusMessages: (() -> Unit)? = null

    @Volatile
    var onSaveProfessionalPage: ((
        username: String,
        pageTitle: String,
        pageCategory: String,
        pageBio: String,
        pageAvatarUri: String?
    ) -> Unit)? = null

    @Volatile
    var onTogglePublishIdentity: ((useProfessionalPage: Boolean) -> Unit)? = null

    @Volatile
    var onToggleFollowProfessionalPage: ((username: String, ownerUid: String) -> Unit)? = null

    @Volatile
    var onOpenPublicProfessionalPage: ((username: String, ownerUidHint: String, fallbackTitle: String) -> Unit)? = null

    @Volatile
    var onClosePublicProfessionalPage: (() -> Unit)? = null

    @Volatile
    var onClearProfessionalPageMessages: (() -> Unit)? = null

    fun publishState(newState: CreatorDashboardBridgeState) {
        _state.value = newState
    }

    fun clear() {
        onRecordReelView = null
        onRecordReelWatchSeconds = null
        onRecordPostView = null
        onSubmitMonetizationRequest = null
        onSubmitPayoutRequest = null
        onPostBrandCollabOffer = null
        onAcceptBrandCollabOffer = null
        onRefreshCreatorMetrics = null
        onClearStatusMessages = null
        onSaveProfessionalPage = null
        onTogglePublishIdentity = null
        onToggleFollowProfessionalPage = null
        onOpenPublicProfessionalPage = null
        onClosePublicProfessionalPage = null
        onClearProfessionalPageMessages = null
        _state.value = CreatorDashboardBridgeState()
    }
}

// ============================================================================
// REFER & EARN (DIRECT PLAY STORE INSTALL REFERRER & TWO-STAGE REWARDS)
// ============================================================================

object ReferralConfig {
    const val PLAY_STORE_PACKAGE_ID: String = "com.aistudio.oadrajputsamaj.kxmzpq"
    const val ADMIN_REFERRAL_CONFIG_DOC_ID: String = "referral_settings"
    const val DEFAULT_STAGE1_REWARD_INR: Double = 5.0
    const val DEFAULT_STAGE2_BONUS_INR: Double = 10.0
    const val DEFAULT_REQUIRED_ACTIVE_DAYS: Int = 10
    const val DEFAULT_REQUIRED_REFERRAL_ACTIVE_MINUTES: Int = 120
    const val DEFAULT_TIME_EARNING_RATE_PER_HOUR_INR: Double = 1.50
    const val DEFAULT_MAX_PAID_MINUTES_PER_DAY: Int = 60
    const val DEFAULT_MIN_WITHDRAWAL_INR: Double = 200.0
    const val DEFAULT_TERMS_AND_CONDITIONS_TEXT: String =
        "1. डायरेक्ट Play Store लिंक (ref=) से इंस्टॉल और प्रति डिवाइस (ANDROID_ID) व मोबाइल नंबर केवल एक रेफ़रल मान्य है।\n" +
            "2. स्टेज-1 इनाम पूरा नाम, मोबाइल नंबर और गाँव/शहर सेव करने पर मिलेगा।\n" +
            "3. स्टेज-2 बोनस के लिए निर्धारित सक्रिय दिन और कुल सक्रिय मिनट दोनों पूरे करना अनिवार्य है।\n" +
            "4. समय केवल तभी गिनेगा जब ऐप स्क्रीन पर सक्रिय खुला हो (प्रतिदिन तय मिनट सीमा तक)।\n" +
            "5. न्यूनतम निकासी सीमा पूरी होने पर UPI अनुरोध एडमिन सत्यापन के बाद भुगतान किया जाएगा।"

    const val PREFS_NAME: String = "samaj_referral_prefs"
    const val KEY_PENDING_REFERRER_CODE: String = "pending_referrer_code"
    const val KEY_INSTALL_REFERRER_CHECKED: String = "install_referrer_checked"
    const val KEY_DEVICE_ANDROID_ID: String = "device_android_id"
    const val KEY_CACHED_MY_REFERRAL_CODE: String = "cached_my_referral_code"
    const val KEY_DAILY_ACTIVE_SECONDS_PREFIX: String = "daily_active_sec_"
    const val KEY_DAILY_PAID_SECONDS_PREFIX: String = "daily_paid_sec_"
    const val KEY_TOTAL_LOCAL_ACTIVE_SECONDS: String = "total_local_active_sec"
    const val KEY_PENDING_UNSYNCED_SECONDS_PREFIX: String = "pending_unsynced_sec_"
    const val KEY_PENDING_UNSYNCED_DATES: String = "pending_unsynced_dates"

    private const val CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    /**
     * Generates a deterministic, unique-per-user referral code in the format `OAD` + 5 alphanumeric chars.
     */
    fun generateUniqueReferralCode(seedUid: String): String {
        val cleanSeed = seedUid.trim().ifBlank { System.nanoTime().toString() }
        val digest = runCatching {
            java.security.MessageDigest.getInstance("SHA-256")
                .digest(cleanSeed.toByteArray(Charsets.UTF_8))
        }.getOrNull()

        val sb = StringBuilder("OAD")
        for (i in 0 until 5) {
            val rawByte = if (digest != null && i < digest.size) {
                digest[i].toInt() and 0xFF
            } else {
                (cleanSeed.hashCode() ushr (i * 5)) and 0xFF
            }
            sb.append(CODE_ALPHABET[rawByte % CODE_ALPHABET.length])
        }
        return sb.toString()
    }

    /**
     * Builds the direct Google Play Store share URL using `referrer=ref%3D<referralCode>`.
     */
    fun buildPlayStoreReferralUrl(referralCode: String): String {
        val cleanCode = referralCode.trim().uppercase(Locale.US)
        return "https://play.google.com/store/apps/details?id=$PLAY_STORE_PACKAGE_ID&referrer=ref%3D$cleanCode"
    }

    /**
     * Builds the native `market://` URI so clicking opens Google Play Store directly.
     */
    fun buildMarketReferralUriString(referralCode: String): String {
        val cleanCode = referralCode.trim().uppercase(Locale.US)
        return "market://details?id=$PLAY_STORE_PACKAGE_ID&referrer=ref%3D$cleanCode"
    }

    /**
     * Extracts the `ref=` value from a Play Install Referrer string (raw or URL-encoded).
     */
    fun extractRefCodeFromReferrerString(rawReferrer: String?): String {
        if (rawReferrer.isNullOrBlank()) return ""
        val decoded = runCatching {
            java.net.URLDecoder.decode(rawReferrer.trim(), "UTF-8")
        }.getOrDefault(rawReferrer.trim())

        val candidate = when {
            decoded.contains("ref=", ignoreCase = true) -> {
                decoded.split("&")
                    .firstOrNull { it.trim().startsWith("ref=", ignoreCase = true) }
                    ?.substringAfter("=")
                    .orEmpty()
            }
            decoded.startsWith("OAD", ignoreCase = true) -> decoded.substringBefore("&")
            else -> ""
        }
        val cleaned = candidate.trim().uppercase(Locale.US).filter { it.isLetterOrDigit() || it == '-' }
        return if (cleaned.length >= 6) cleaned.take(20) else ""
    }

    fun isStandardGeneratedCode(raw: String?): Boolean {
        val clean = raw?.trim()?.uppercase(Locale.US).orEmpty()
        return clean.matches(Regex("^OAD[A-Z0-9]{5}$"))
    }

    fun sha256Hex(input: String): String {
        val clean = input.trim().lowercase(Locale.US)
        if (clean.isBlank()) return ""
        return runCatching {
            val bytes = java.security.MessageDigest.getInstance("SHA-256")
                .digest(clean.toByteArray(Charsets.UTF_8))
            bytes.joinToString("") { "%02x".format(it) }
        }.getOrDefault("")
    }

    fun todayCalendarDateKey(): String {
        return java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
    }

    /**
     * Returns the last [daysCount] calendar date keys (`yyyy-MM-dd`) ending today.
     */
    fun recentCalendarDateKeys(daysCount: Int = DEFAULT_REQUIRED_ACTIVE_DAYS): List<String> {
        val safeDays = daysCount.coerceIn(1, 90)
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = java.util.Calendar.getInstance()
        return (0 until safeDays).map { offset ->
            val copy = cal.clone() as java.util.Calendar
            copy.add(java.util.Calendar.DAY_OF_YEAR, -offset)
            sdf.format(copy.time)
        }
    }

    /**
     * Formats seconds strictly as `HH:MM:SS` for the live foreground screen-time widget.
     */
    fun formatSecondsAsHhMmSs(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val hrs = safe / 3600L
        val mins = (safe % 3600L) / 60L
        val secs = safe % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
    }

    fun formatMinutesAsHoursMinutesHindi(totalMinutes: Int): String {
        val safe = totalMinutes.coerceAtLeast(0)
        val hrs = safe / 60
        val mins = safe % 60
        return when {
            hrs > 0 && mins > 0 -> "$hrs घंटे $mins मिनट"
            hrs > 0 -> "$hrs घंटे"
            else -> "$mins मिनट"
        }
    }

    /**
     * Builds the pre-filled Hindi/English WhatsApp & Share message with live Admin-configured
     * rewards, 10-day + active-time condition, key Terms, and direct Google Play Store link.
     */
    fun buildPlayStoreShareMessageHindi(
        referralCode: String,
        settings: ReferralSettings
    ): String {
        val cleanCode = referralCode.trim().uppercase(Locale.US).ifBlank { "OAD00001" }
        val playStoreUrl = buildPlayStoreReferralUrl(cleanCode)
        val s1 = formatWholeOrDecimalInr(settings.stage1ProfileReward)
        val s2 = formatWholeOrDecimalInr(settings.stage2BonusReward)
        val days = settings.requiredActiveDays.coerceAtLeast(1)
        val reqMins = settings.requiredReferralActiveMinutes.coerceAtLeast(1)
        val hourlyRate = formatWholeOrDecimalInr(settings.timeEarningRatePerHour)
        val dailyCap = settings.maxPaidMinutesPerDay.coerceAtLeast(1)
        val minWithdraw = formatWholeOrDecimalInr(settings.minWithdrawalAmount)

        return buildString {
            appendLine("॥ जय सती शिरोमणि माता जसमा ओडन ॥")
            appendLine()
            appendLine("ओड राजपूत समाज ऐप (Oad Rajput Samaj App) से जुड़ें — इतिहास, १०३ पीढ़ी वंशावली, डायरेक्टरी और चैट के साथ ही कमाई भी करें!")
            appendLine()
            appendLine("🎁 रेफ़र और कमाएँ + एक्टिव टाइम कमाई (Live Rewards):")
            appendLine("• स्टेज 1 (प्रोफ़ाइल पूरी करने पर): $s1")
            appendLine("• स्टेज 2 ($days दिन + $reqMins मिनट सक्रिय उपयोग पर): $s2 अतिरिक्त बोनस")
            appendLine("• ऐप समय कमाई (Time Earning): $hourlyRate/घंटा (प्रतिदिन अधिकतम $dailyCap मिनट तक)")
            appendLine("• न्यूनतम UPI निकासी: $minWithdraw")
            appendLine()
            appendLine("📲 सीधे गूगल प्ले स्टोर से डाउनलोड करें (Direct Play Store Link):")
            appendLine(playStoreUrl)
            appendLine()
            appendLine("मेरा रेफ़रल कोड (Referral Code): $cleanCode")
            appendLine()
            append("नियम व शर्तें: प्रति डिवाइस (ANDROID_ID) व मोबाइल नंबर केवल एक रेफ़रल मान्य है। समय तभी गिनेगा जब ऐप स्क्रीन पर खुला हो।")
        }
    }
}

@Keep
@IgnoreExtraProperties
data class ReferralSettings(
    val isReferralEnabled: Boolean = true,
    val stage1RewardAmount: Double = ReferralConfig.DEFAULT_STAGE1_REWARD_INR,
    val stage2BonusAmount: Double = ReferralConfig.DEFAULT_STAGE2_BONUS_INR,
    val requiredActiveDays: Int = ReferralConfig.DEFAULT_REQUIRED_ACTIVE_DAYS,
    val requiredReferralActiveMinutes: Int = ReferralConfig.DEFAULT_REQUIRED_REFERRAL_ACTIVE_MINUTES,
    val timeEarningRatePerHour: Double = ReferralConfig.DEFAULT_TIME_EARNING_RATE_PER_HOUR_INR,
    val maxPaidMinutesPerDay: Int = ReferralConfig.DEFAULT_MAX_PAID_MINUTES_PER_DAY,
    val minWithdrawalAmount: Double = ReferralConfig.DEFAULT_MIN_WITHDRAWAL_INR,
    val termsAndConditionsText: String = ReferralConfig.DEFAULT_TERMS_AND_CONDITIONS_TEXT,
    val updatedByUid: String = "",
    val updatedAtMillis: Long = 0L
) {
    val stage1ProfileReward: Double
        get() = stage1RewardAmount.coerceAtLeast(0.0)

    val stage2BonusReward: Double
        get() = stage2BonusAmount.coerceAtLeast(0.0)

    val totalPotentialRewardPerReferral: Double
        get() = stage1ProfileReward + stage2BonusReward

    val maxDailyTimeEarningInr: Double
        get() = (maxPaidMinutesPerDay.coerceAtLeast(0).toDouble() / 60.0) * timeEarningRatePerHour.coerceAtLeast(0.0)
}

@Keep
@IgnoreExtraProperties
data class ReferralMemberRecord(
    val referredUid: String = "",
    val referredName: String = "",
    val referredPhone: String = "",
    val referredLocation: String = "",
    val referrerUid: String = "",
    val referralCodeUsed: String = "",
    val deviceIdHash: String = "",
    val profileCompleted: Boolean = false,
    val profileCompletedRewarded: Boolean = false,
    val activeDates: List<String> = emptyList(),
    val totalActiveMinutes: Int = 0,
    val totalActiveSeconds: Long = 0L,
    val dailyActiveSecondsMap: Map<String, Long> = emptyMap(),
    val activeDaysRewarded: Boolean = false,
    val stage1AmountCredited: Double = 0.0,
    val stage2AmountCredited: Double = 0.0,
    val isBlocked: Boolean = false,
    val createdAtMillis: Long = 0L
) {
    val distinctActiveDaysCount: Int
        get() = activeDates.filter { it.isNotBlank() }.distinct().size

    val resolvedActiveMinutes: Int
        get() = maxOf(totalActiveMinutes, (totalActiveSeconds / 60L).toInt()).coerceAtLeast(0)

    fun stageProgressHindi(settings: ReferralSettings): String {
        val requiredDays = settings.requiredActiveDays.coerceAtLeast(1)
        val requiredMins = settings.requiredReferralActiveMinutes.coerceAtLeast(1)
        val activeCount = distinctActiveDaysCount.coerceAtMost(requiredDays)
        val activeMins = resolvedActiveMinutes.coerceAtMost(requiredMins)
        val s1Amt = formatWholeOrDecimalInr(if (stage1AmountCredited > 0.0) stage1AmountCredited else settings.stage1ProfileReward)
        val s2Amt = formatWholeOrDecimalInr(if (stage2AmountCredited > 0.0) stage2AmountCredited else settings.stage2BonusReward)

        return when {
            profileCompletedRewarded && activeDaysRewarded ->
                "प्रोफ़ाइल पूरी ($s1Amt मिले) • $activeCount/$requiredDays दिन • $activeMins/$requiredMins मिनट — बोनस $s2Amt भी मिले! ✅"
            profileCompletedRewarded ->
                "प्रोफ़ाइल पूरी ($s1Amt मिले) • $activeCount/$requiredDays दिन • $activeMins/$requiredMins मिनट — दोनों पूरे होते ही $s2Amt और मिलेंगे"
            else ->
                "प्रोफ़ाइल अधूरी (पूरी होते ही $s1Amt मिलेंगे) • $activeCount/$requiredDays दिन • $activeMins/$requiredMins मिनट"
        }
    }

    fun streakProgressFraction(settings: ReferralSettings): Float {
        val required = settings.requiredActiveDays.coerceAtLeast(1)
        return (distinctActiveDaysCount.toFloat() / required.toFloat()).coerceIn(0f, 1f)
    }

    fun timeProgressFraction(settings: ReferralSettings): Float {
        val required = settings.requiredReferralActiveMinutes.coerceAtLeast(1)
        return (resolvedActiveMinutes.toFloat() / required.toFloat()).coerceIn(0f, 1f)
    }
}

fun formatWholeOrDecimalInr(amount: Double): String {
    val safe = amount.coerceAtLeast(0.0)
    return if (safe % 1.0 == 0.0) {
        "₹${safe.toLong()}"
    } else {
        formatInrAmount(safe)
    }
}

@Keep
@IgnoreExtraProperties
data class ReferralPayoutRequest(
    val id: String = "",
    val userUid: String = "",
    val userName: String = "",
    val upiId: String = "",
    val accountHolderName: String = "",
    val amountInr: Double = 0.0,
    val referralPortionInr: Double = 0.0,
    val timeUsagePortionInr: Double = 0.0,
    val status: String = "PENDING",
    val utrReferenceId: String = "",
    val adminNote: String = "",
    val requestedAtMillis: Long = 0L,
    val processedAtMillis: Long = 0L
) {
    val resolvedStatus: PayoutRequestStatus
        get() = PayoutRequestStatus.fromStoredValue(status)
}


