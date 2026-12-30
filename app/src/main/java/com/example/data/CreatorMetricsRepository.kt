package com.example.data

import android.content.Context
import android.util.Log
import com.example.model.BrandCollabOffer
import com.example.model.CreatorMonetizationConfig
import com.example.model.MemberGender
import com.example.model.MonetizationConfig
import com.example.model.MonetizationStatus
import com.example.model.PayoutRequest
import com.example.model.ProfessionalPageHelper
import com.example.model.ProfessionalPageProfile
import com.example.model.ReferralConfig
import com.example.model.ReferralMemberRecord
import com.example.model.ReferralPayoutRequest
import com.example.model.ReferralSettings
import com.example.viewmodel.SamajUiState
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await
import java.util.Locale

data class CreatorMonetizationSnapshot(
    val totalReach: Long,
    val totalReelViews: Long,
    val validViews: Long,
    val totalWatchTimeSeconds: Long = 0L,
    val remoteFollowers: Int?,
    val walletBalance: Double,
    val totalEarned: Double,
    val totalWithdrawn: Double,
    val isApprovedFlag: Boolean,
    val parsedProPage: ProfessionalPageProfile?,
    val remotePublishAsPro: Boolean?,
    val remoteFollowedProSet: Set<String>?
)

data class ReferralMetricsSnapshot(
    val uid: String,
    val remoteReferralCode: String,
    val remoteReferredByCode: String,
    val walletBalance: Double,
    val totalEarned: Double,
    val totalWithdrawn: Double,
    val activeDates: List<String>,
    val stage1Done: Boolean,
    val stage2Done: Boolean,
    val timeUsageWalletBalance: Double
)

data class ReferralTimerSnapshot(
    val remoteTimeEarned: Double,
    val remoteTotalActiveSecs: Long,
    val remoteDailyMap: Map<String, Long>,
    val todayKeyNow: String,
    val remoteTodaySecs: Long,
    val remoteTodayPaidSecs: Long
)

data class MonetizationRequestStatusUpdate(
    val requestId: String,
    val status: MonetizationStatus,
    val submittedAtMillis: Long
)

data class BrandCollabsSnapshot(
    val offers: List<BrandCollabOffer>,
    val professionalPages: List<ProfessionalPageProfile>
)

data class SelfPrivacyStatusSnapshot(
    val samajVerified: Boolean,
    val genderVerified: Boolean,
    val femalePrivacyBlocked: Boolean,
    val deviceSpoofFlagged: Boolean,
    val deviceSpoofReason: String,
    val liveGender: String,
    val accountStatus: String,
    val isSuspended: Boolean,
    val isDeleted: Boolean,
    val suspensionReason: String,
    val suspendedAt: Long,
    val appealMessage: String,
    val appealStatus: String,
    val appealSentAt: Long
)

data class CreatorMetricsRefreshResult(
    val userMetrics: CreatorMonetizationSnapshot? = null,
    val requestUpdate: MonetizationRequestStatusUpdate? = null,
    val configUpdate: CreatorMonetizationConfig? = null
)

class CreatorMetricsListenerHandles(
    var creatorMetricsListener: ListenerRegistration? = null,
    var monetizationRequestListener: ListenerRegistration? = null,
    var monetizationConfigListener: ListenerRegistration? = null,
    var myPayoutRequestsListener: ListenerRegistration? = null,
    var brandCollabsListener: ListenerRegistration? = null
) {
    fun clear() {
        creatorMetricsListener?.remove()
        creatorMetricsListener = null
        monetizationRequestListener?.remove()
        monetizationRequestListener = null
        monetizationConfigListener?.remove()
        monetizationConfigListener = null
        myPayoutRequestsListener?.remove()
        myPayoutRequestsListener = null
        brandCollabsListener?.remove()
        brandCollabsListener = null
    }
}

/**
 * Repository & parser helper for Creator Metrics, Monetization, Referral, and
 * Self-Privacy Firestore snapshots. Returning immutable DTOs ensures every
 * `_uiState.update { ... }` lambda inside [com.example.viewmodel.SamajViewModel]
 * captures at most 1 reference instead of 10-19 Long/Double registers (preventing ART VerifyError).
 */
object CreatorMetricsRepository {

    private const val TAG = "CreatorMetricsRepo"

    fun parseCreatorMonetizationSnapshot(snapshot: DocumentSnapshot): CreatorMonetizationSnapshot {
        val totalReach = (snapshot.get("totalReach") as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L
        val totalReelViews = (snapshot.get("totalReelViews") as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L
        val validViews = (snapshot.get("validMonetizedViews") as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L
        val remoteFollowers = (snapshot.get("followersCount") as? Number)?.toInt()?.coerceAtLeast(0)
        val walletBalance = (snapshot.get("walletBalance") as? Number)?.toDouble()?.coerceAtLeast(0.0) ?: 0.0
        val totalEarned = (snapshot.get("totalEarnedInr") as? Number)?.toDouble()?.coerceAtLeast(0.0) ?: 0.0
        val totalWithdrawn = (snapshot.get("totalWithdrawnInr") as? Number)?.toDouble()?.coerceAtLeast(0.0) ?: 0.0
        val isApprovedFlag = snapshot.getBoolean("isMonetizationApproved") == true

        val proMap = snapshot.get("professionalProfile") as? Map<*, *>
        val parsedProPage = proMap?.let { map ->
            val uname = ProfessionalPageHelper.normalizeUsername(map["username"]?.toString().orEmpty())
            if (uname.isNotBlank()) {
                ProfessionalPageProfile(
                    ownerUid = snapshot.id,
                    username = uname,
                    pageTitle = map["pageTitle"]?.toString().orEmpty(),
                    pageCategory = map["pageCategory"]?.toString().orEmpty().ifBlank { "डिजिटल क्रिएटर" },
                    pageBio = map["pageBio"]?.toString().orEmpty(),
                    pageAvatarUrl = map["pageAvatarUrl"]?.toString().orEmpty(),
                    followersCount = remoteFollowers ?: (map["followersCount"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                    totalReach = maxOf(totalReach, (map["totalReach"] as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L),
                    totalReelViews = maxOf(totalReelViews, (map["totalReelViews"] as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L),
                    validMonetizedViews = maxOf(validViews, (map["validMonetizedViews"] as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L),
                    isActive = (map["isActive"] as? Boolean) ?: true,
                    createdAtMillis = (map["createdAtMillis"] as? Number)?.toLong() ?: 0L,
                    updatedAtMillis = (map["updatedAtMillis"] as? Number)?.toLong() ?: 0L
                )
            } else {
                null
            }
        }
        val remotePublishAsPro = snapshot.getBoolean("publishAsProfessionalPage")
        val proWatchSeconds = (proMap?.get("totalWatchTimeSeconds") as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L
        val directWatchSeconds = maxOf(
            (snapshot.get("totalWatchTimeSeconds") as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L,
            (snapshot.get("totalWatchSeconds") as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L
        )
        val totalWatchTimeSeconds = maxOf(directWatchSeconds, proWatchSeconds)
        val remoteFollowedProSet = (snapshot.get("followedProfessionalUsernames") as? List<*>)
            ?.mapNotNull {
                ProfessionalPageHelper.normalizeUsername(it?.toString().orEmpty()).takeIf { s -> s.isNotBlank() }
            }
            ?.toSet()

        return CreatorMonetizationSnapshot(
            totalReach = totalReach,
            totalReelViews = totalReelViews,
            validViews = validViews,
            totalWatchTimeSeconds = totalWatchTimeSeconds,
            remoteFollowers = remoteFollowers,
            walletBalance = walletBalance,
            totalEarned = totalEarned,
            totalWithdrawn = totalWithdrawn,
            isApprovedFlag = isApprovedFlag,
            parsedProPage = parsedProPage,
            remotePublishAsPro = remotePublishAsPro,
            remoteFollowedProSet = remoteFollowedProSet
        )
    }

    fun applyCreatorMonetizationToState(
        state: SamajUiState,
        data: CreatorMonetizationSnapshot
    ): SamajUiState {
        val resolvedMyPro = data.parsedProPage ?: state.myProfessionalPage
        val updatedPublicList = if (resolvedMyPro != null) {
            val livePage = resolvedMyPro.copy(
                followersCount = maxOf(
                    resolvedMyPro.followersCount,
                    data.remoteFollowers ?: state.baseFollowersCount
                ),
                totalReach = maxOf(resolvedMyPro.totalReach, data.totalReach),
                totalReelViews = maxOf(resolvedMyPro.totalReelViews, data.totalReelViews),
                validMonetizedViews = maxOf(resolvedMyPro.validMonetizedViews, data.validViews)
            )
            val replaced = state.publicProfessionalPages.any {
                it.normalizedHandle == livePage.normalizedHandle
            }
            if (replaced) {
                state.publicProfessionalPages.map {
                    if (it.normalizedHandle == livePage.normalizedHandle) {
                        livePage.copy(isActive = it.isActive)
                    } else {
                        it
                    }
                }
            } else {
                state.publicProfessionalPages + livePage
            }
        } else {
            state.publicProfessionalPages
        }
        val updatedFeed = if (data.remoteFollowers != null && data.remoteFollowers != state.baseFollowersCount) {
            state.feedContent.copy(baseFollowersCount = data.remoteFollowers)
        } else {
            state.feedContent
        }
        return state.copy(
            monetization = state.monetization.copy(
                creatorTotalReach = maxOf(data.totalReach, 0L),
                creatorTotalReelViews = maxOf(data.totalReelViews, 0L),
                creatorValidMonetizedViews = maxOf(data.validViews, 0L),
                creatorTotalWatchTimeSeconds = maxOf(state.creatorTotalWatchTimeSeconds, data.totalWatchTimeSeconds),
                creatorWalletBalance = data.walletBalance,
                creatorTotalEarnedInr = data.totalEarned,
                creatorTotalWithdrawnInr = data.totalWithdrawn,
                creatorMonetizationStatus = if (data.isApprovedFlag) {
                    MonetizationStatus.APPROVED
                } else {
                    state.creatorMonetizationStatus
                },
                professionalIdentity = state.professionalIdentity.copy(
                    myProfessionalPage = resolvedMyPro,
                    publishAsProfessionalPage = data.remotePublishAsPro ?: state.publishAsProfessionalPage,
                    followedProfessionalUsernames = data.remoteFollowedProSet ?: state.followedProfessionalUsernames,
                    publicProfessionalPages = updatedPublicList
                )
            ),
            feedContent = updatedFeed
        )
    }

    fun applyRefreshedMetricsToState(
        state: SamajUiState,
        data: CreatorMonetizationSnapshot
    ): SamajUiState {
        val nextFollowers = if (data.remoteFollowers != null && data.remoteFollowers > state.baseFollowersCount) {
            data.remoteFollowers
        } else {
            state.baseFollowersCount
        }
        return state.copy(
            monetization = state.monetization.copy(
                creatorTotalReach = data.totalReach,
                creatorTotalReelViews = data.totalReelViews,
                creatorValidMonetizedViews = data.validViews,
                creatorTotalWatchTimeSeconds = maxOf(state.creatorTotalWatchTimeSeconds, data.totalWatchTimeSeconds),
                creatorWalletBalance = data.walletBalance,
                creatorTotalEarnedInr = data.totalEarned,
                creatorTotalWithdrawnInr = data.totalWithdrawn,
                creatorMonetizationStatus = if (data.isApprovedFlag) {
                    MonetizationStatus.APPROVED
                } else {
                    state.creatorMonetizationStatus
                }
            ),
            feedContent = state.feedContent.copy(baseFollowersCount = nextFollowers)
        )
    }

    fun parseReferralMetricsSnapshot(uid: String, snapshot: DocumentSnapshot): ReferralMetricsSnapshot {
        return ReferralMetricsSnapshot(
            uid = uid,
            remoteReferralCode = snapshot.getString("referralCode")?.trim()?.uppercase(Locale.US).orEmpty(),
            remoteReferredByCode = snapshot.getString("referredByCode")?.trim()?.uppercase(Locale.US).orEmpty(),
            walletBalance = (snapshot.get("referralWalletBalance") as? Number)?.toDouble()?.coerceAtLeast(0.0) ?: 0.0,
            totalEarned = (snapshot.get("referralTotalEarnedInr") as? Number)?.toDouble()?.coerceAtLeast(0.0) ?: 0.0,
            totalWithdrawn = (snapshot.get("referralTotalWithdrawnInr") as? Number)?.toDouble()?.coerceAtLeast(0.0) ?: 0.0,
            activeDates = (snapshot.get("activeDates") as? List<*>)
                ?.mapNotNull { it?.toString()?.takeIf { s -> s.isNotBlank() } }
                ?.distinct()
                .orEmpty(),
            stage1Done = snapshot.getBoolean("profileCompletedRewarded") == true,
            stage2Done = snapshot.getBoolean("activeDaysRewarded") == true,
            timeUsageWalletBalance = (snapshot.get("timeUsageWalletBalance") as? Number)?.toDouble()?.coerceAtLeast(0.0) ?: 0.0
        )
    }

    fun applyReferralMetricsToState(state: SamajUiState, data: ReferralMetricsSnapshot): SamajUiState {
        val resolvedCode = if (ReferralConfig.isStandardGeneratedCode(data.remoteReferralCode)) {
            data.remoteReferralCode
        } else {
            state.myReferralCode.ifBlank { ReferralConfig.generateUniqueReferralCode(data.uid) }
        }
        return state.copy(
            currentUser = state.currentUser.copy(referralCode = resolvedCode),
            referral = state.referral.copy(
                myReferralCode = resolvedCode,
                referredByCode = data.remoteReferredByCode.ifBlank { state.referredByCode },
                referralWalletBalance = data.walletBalance,
                referralTotalEarnedInr = data.totalEarned,
                referralTotalWithdrawnInr = data.totalWithdrawn,
                myActiveDates = data.activeDates,
                myProfileCompletedRewarded = data.stage1Done,
                myActiveDaysRewarded = data.stage2Done,
                timeUsageWalletBalance = data.timeUsageWalletBalance
            )
        )
    }

    fun parseReferralTimerSnapshot(snapshot: DocumentSnapshot): ReferralTimerSnapshot {
        val remoteTimeEarned = (snapshot.get("timeUsageTotalEarnedInr") as? Number)?.toDouble()?.coerceAtLeast(0.0) ?: 0.0
        val remoteTotalActiveSecs = (snapshot.get("totalActiveSeconds") as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L
        val remoteDailyMapRaw = snapshot.get("dailyActiveSeconds") as? Map<*, *>
        val remoteDailyMap = remoteDailyMapRaw?.entries?.mapNotNull { (k, v) ->
            val key = k?.toString()?.takeIf { s -> s.isNotBlank() } ?: return@mapNotNull null
            val secs = (v as? Number)?.toLong()?.coerceAtLeast(0L) ?: return@mapNotNull null
            key to secs
        }?.toMap().orEmpty()
        val remotePaidMapRaw = snapshot.get("dailyPaidSeconds") as? Map<*, *>
        val todayKeyNow = ReferralConfig.todayCalendarDateKey()
        val remoteTodaySecs = remoteDailyMap[todayKeyNow] ?: 0L
        val remoteTodayPaidSecs = (remotePaidMapRaw?.get(todayKeyNow) as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L
        return ReferralTimerSnapshot(
            remoteTimeEarned = remoteTimeEarned,
            remoteTotalActiveSecs = remoteTotalActiveSecs,
            remoteDailyMap = remoteDailyMap,
            todayKeyNow = todayKeyNow,
            remoteTodaySecs = remoteTodaySecs,
            remoteTodayPaidSecs = remoteTodayPaidSecs
        )
    }

    fun applyReferralTimerToState(state: SamajUiState, data: ReferralTimerSnapshot): SamajUiState {
        val mergedDailyMap = state.myDailyActiveSecondsMap.toMutableMap().apply {
            data.remoteDailyMap.forEach { (k, v) ->
                put(k, maxOf(get(k) ?: 0L, v))
            }
        }
        val resolvedTodaySecs = maxOf(state.todayActiveSeconds, data.remoteTodaySecs)
        val resolvedTotalSecs = maxOf(state.myTotalActiveSeconds, data.remoteTotalActiveSecs)
        mergedDailyMap[data.todayKeyNow] = maxOf(mergedDailyMap[data.todayKeyNow] ?: 0L, resolvedTodaySecs)
        return state.copy(
            referral = state.referral.copy(
                timer = state.referral.timer.copy(
                    timeUsageTotalEarnedInr = maxOf(state.timeUsageTotalEarnedInr, data.remoteTimeEarned),
                    todayActiveSeconds = resolvedTodaySecs,
                    todayPaidSeconds = maxOf(state.todayPaidSeconds, data.remoteTodayPaidSecs),
                    myTotalActiveSeconds = resolvedTotalSecs,
                    myDailyActiveSecondsMap = mergedDailyMap
                )
            )
        )
    }

    fun parseMonetizationRequestUpdate(snapshot: DocumentSnapshot): MonetizationRequestStatusUpdate {
        return MonetizationRequestStatusUpdate(
            requestId = snapshot.id,
            status = MonetizationStatus.fromStoredValue(snapshot.getString("status")),
            submittedAtMillis = (snapshot.get("submittedAtMillis") as? Number)?.toLong() ?: 0L
        )
    }

    fun parseMonetizationConfig(snapshot: DocumentSnapshot): CreatorMonetizationConfig {
        return CreatorMonetizationConfig(
            isGlobalMonetizationEnabled = snapshot.getBoolean("isGlobalMonetizationEnabled") ?: true,
            payoutPer1000Views = (snapshot.get("payoutPer1000Views") as? Number)?.toDouble()
                ?.coerceAtLeast(0.0) ?: MonetizationConfig.DEFAULT_PAYOUT_PER_1000_VIEWS_INR,
            platformCommissionPercent = (snapshot.get("platformCommissionPercent") as? Number)?.toDouble()
                ?.coerceIn(0.0, 90.0) ?: MonetizationConfig.ADMIN_BRAND_COMMISSION_PERCENT,
            followersTarget = (snapshot.get("followersTarget") as? Number)?.toInt()
                ?.coerceIn(1, 10_000_000) ?: MonetizationConfig.FOLLOWERS_TARGET,
            validReelViewsTarget = (snapshot.get("validReelViewsTarget") as? Number)?.toLong()
                ?.coerceIn(1L, 100_000_000L) ?: MonetizationConfig.VALID_REEL_VIEWS_TARGET.toLong(),
            updatedByUid = snapshot.getString("updatedByUid").orEmpty(),
            updatedAtMillis = (snapshot.get("updatedAtMillis") as? Number)?.toLong() ?: 0L
        )
    }

    fun parsePayoutRequests(docs: List<DocumentSnapshot>): List<PayoutRequest> {
        return docs.map { doc ->
            PayoutRequest(
                id = doc.id,
                creatorUid = doc.getString("creatorUid").orEmpty(),
                creatorName = doc.getString("creatorName").orEmpty(),
                upiId = doc.getString("upiId").orEmpty(),
                accountHolderName = doc.getString("accountHolderName").orEmpty(),
                amountInr = (doc.get("amountInr") as? Number)?.toDouble() ?: 0.0,
                status = doc.getString("status") ?: "PENDING",
                utrReferenceId = doc.getString("utrReferenceId").orEmpty(),
                adminNote = doc.getString("adminNote").orEmpty(),
                requestedAtMillis = (doc.get("requestedAtMillis") as? Number)?.toLong() ?: 0L,
                processedAtMillis = (doc.get("processedAtMillis") as? Number)?.toLong() ?: 0L
            )
        }.sortedByDescending { it.requestedAtMillis }
    }

    fun parseBrandCollabsSnapshot(docs: List<DocumentSnapshot>): BrandCollabsSnapshot {
        val offerList = mutableListOf<BrandCollabOffer>()
        val proPagesList = mutableListOf<ProfessionalPageProfile>()
        docs.forEach { doc ->
            val docType = doc.getString("docType").orEmpty()
            if (docType == "PROFESSIONAL_PAGE" || doc.id.startsWith("propage_")) {
                val uname = ProfessionalPageHelper.normalizeUsername(
                    doc.getString("username").orEmpty().ifBlank { doc.id.removePrefix("propage_") }
                )
                if (uname.isNotBlank()) {
                    proPagesList.add(
                        ProfessionalPageProfile(
                            ownerUid = doc.getString("businessOwnerUid").orEmpty()
                                .ifBlank { doc.getString("ownerUid").orEmpty() },
                            username = uname,
                            pageTitle = doc.getString("pageTitle").orEmpty(),
                            pageCategory = doc.getString("pageCategory").orEmpty().ifBlank { "डिजिटल क्रिएटर" },
                            pageBio = doc.getString("pageBio").orEmpty(),
                            pageAvatarUrl = doc.getString("pageAvatarUrl").orEmpty(),
                            followersCount = (doc.get("followersCount") as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                            totalReach = (doc.get("totalReach") as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L,
                            totalReelViews = (doc.get("totalReelViews") as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L,
                            validMonetizedViews = (doc.get("validMonetizedViews") as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L,
                            isActive = doc.getBoolean("isActive") ?: true,
                            createdAtMillis = (doc.get("createdAtMillis") as? Number)?.toLong() ?: 0L,
                            updatedAtMillis = (doc.get("updatedAtMillis") as? Number)?.toLong() ?: 0L
                        )
                    )
                }
            } else {
                val budget = (doc.get("totalBudgetInr") as? Number)?.toDouble() ?: 0.0
                val commissionPct = (doc.get("platformCommissionPercent") as? Number)?.toDouble()
                    ?: MonetizationConfig.ADMIN_BRAND_COMMISSION_PERCENT
                val adminComm = (doc.get("adminCommissionInr") as? Number)?.toDouble()
                    ?: (budget * (commissionPct / 100.0))
                val creatorShare = (doc.get("creatorShareInr") as? Number)?.toDouble()
                    ?: (budget - adminComm).coerceAtLeast(0.0)
                offerList.add(
                    BrandCollabOffer(
                        id = doc.id,
                        businessName = doc.getString("businessName").orEmpty(),
                        businessOwnerUid = doc.getString("businessOwnerUid").orEmpty(),
                        businessLocation = doc.getString("businessLocation").orEmpty(),
                        offerTitleHindi = doc.getString("offerTitleHindi").orEmpty(),
                        offerDescriptionHindi = doc.getString("offerDescriptionHindi").orEmpty(),
                        contactPhone = doc.getString("contactPhone").orEmpty(),
                        totalBudgetInr = budget,
                        platformCommissionPercent = commissionPct,
                        adminCommissionInr = adminComm,
                        creatorShareInr = creatorShare,
                        status = doc.getString("status") ?: "OPEN",
                        acceptedByCreatorUid = doc.getString("acceptedByCreatorUid").orEmpty(),
                        acceptedByCreatorName = doc.getString("acceptedByCreatorName").orEmpty(),
                        createdAtMillis = (doc.get("createdAtMillis") as? Number)?.toLong() ?: 0L
                    )
                )
            }
        }
        return BrandCollabsSnapshot(
            offers = offerList.sortedByDescending { it.createdAtMillis },
            professionalPages = proPagesList.sortedByDescending { it.followersCount }
        )
    }

    fun applyBrandCollabsToState(
        state: SamajUiState,
        data: BrandCollabsSnapshot,
        myUid: String
    ): SamajUiState {
        val myFoundPage = data.professionalPages.firstOrNull {
            myUid.isNotBlank() && it.ownerUid == myUid
        } ?: state.myProfessionalPage
        val inspected = state.professionalIdentity.selectedPublicPageToInspect?.let { cur ->
            data.professionalPages.firstOrNull { it.normalizedHandle == cur.normalizedHandle } ?: cur
        }
        return state.copy(
            monetization = state.monetization.copy(
                brandCollabOffers = data.offers,
                professionalIdentity = state.professionalIdentity.copy(
                    myProfessionalPage = myFoundPage,
                    publicProfessionalPages = data.professionalPages,
                    selectedPublicPageToInspect = inspected
                )
            )
        )
    }

    fun parseReferralSettings(snapshot: DocumentSnapshot): ReferralSettings {
        val termsText = snapshot.getString("termsAndConditionsText")
            ?.takeIf { it.isNotBlank() } ?: ReferralConfig.DEFAULT_TERMS_AND_CONDITIONS_TEXT
        return ReferralSettings(
            isReferralEnabled = snapshot.getBoolean("isReferralEnabled") ?: true,
            stage1RewardAmount = (snapshot.get("stage1RewardAmount") as? Number)?.toDouble()
                ?.coerceAtLeast(0.0) ?: ReferralConfig.DEFAULT_STAGE1_REWARD_INR,
            stage2BonusAmount = (snapshot.get("stage2BonusAmount") as? Number)?.toDouble()
                ?.coerceAtLeast(0.0) ?: ReferralConfig.DEFAULT_STAGE2_BONUS_INR,
            requiredActiveDays = (snapshot.get("requiredActiveDays") as? Number)?.toInt()
                ?.coerceAtLeast(1) ?: ReferralConfig.DEFAULT_REQUIRED_ACTIVE_DAYS,
            requiredReferralActiveMinutes = (snapshot.get("requiredReferralActiveMinutes") as? Number)?.toInt()
                ?.coerceAtLeast(1) ?: ReferralConfig.DEFAULT_REQUIRED_REFERRAL_ACTIVE_MINUTES,
            timeEarningRatePerHour = (snapshot.get("timeEarningRatePerHour") as? Number)?.toDouble()
                ?.coerceAtLeast(0.0) ?: ReferralConfig.DEFAULT_TIME_EARNING_RATE_PER_HOUR_INR,
            maxPaidMinutesPerDay = (snapshot.get("maxPaidMinutesPerDay") as? Number)?.toInt()
                ?.coerceAtLeast(1) ?: ReferralConfig.DEFAULT_MAX_PAID_MINUTES_PER_DAY,
            minWithdrawalAmount = (snapshot.get("minWithdrawalAmount") as? Number)?.toDouble()
                ?.coerceAtLeast(1.0) ?: ReferralConfig.DEFAULT_MIN_WITHDRAWAL_INR,
            termsAndConditionsText = termsText,
            updatedByUid = snapshot.getString("updatedByUid").orEmpty(),
            updatedAtMillis = (snapshot.get("updatedAtMillis") as? Number)?.toLong() ?: 0L
        )
    }

    fun parseReferredMembers(docs: List<DocumentSnapshot>): List<ReferralMemberRecord> {
        return docs.map { doc ->
            val activeSecs = (doc.get("totalActiveSeconds") as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L
            val activeMins = (doc.get("totalActiveMinutes") as? Number)?.toInt()?.coerceAtLeast(0)
                ?: (activeSecs / 60L).toInt()
            val dailyMapRaw = doc.get("dailyActiveSeconds") as? Map<*, *>
            val dailyMap = dailyMapRaw?.entries?.mapNotNull { (k, v) ->
                val key = k?.toString()?.takeIf { s -> s.isNotBlank() } ?: return@mapNotNull null
                val sVal = (v as? Number)?.toLong()?.coerceAtLeast(0L) ?: return@mapNotNull null
                key to sVal
            }?.toMap().orEmpty()
            ReferralMemberRecord(
                referredUid = doc.getString("referredUid") ?: doc.id,
                referredName = doc.getString("referredName").orEmpty(),
                referredPhone = doc.getString("referredPhone").orEmpty(),
                referredLocation = doc.getString("referredLocation").orEmpty(),
                referrerUid = doc.getString("referrerUid").orEmpty(),
                referralCodeUsed = doc.getString("referralCodeUsed").orEmpty(),
                deviceIdHash = doc.getString("deviceIdHash").orEmpty(),
                profileCompleted = doc.getBoolean("profileCompleted") == true,
                profileCompletedRewarded = doc.getBoolean("profileCompletedRewarded") == true,
                activeDates = (doc.get("activeDates") as? List<*>)
                    ?.mapNotNull { it?.toString()?.takeIf { d -> d.isNotBlank() } }
                    ?.distinct()
                    .orEmpty(),
                totalActiveMinutes = activeMins,
                totalActiveSeconds = activeSecs,
                dailyActiveSecondsMap = dailyMap,
                activeDaysRewarded = doc.getBoolean("activeDaysRewarded") == true,
                stage1AmountCredited = (doc.get("stage1AmountCredited") as? Number)?.toDouble() ?: 0.0,
                stage2AmountCredited = (doc.get("stage2AmountCredited") as? Number)?.toDouble() ?: 0.0,
                isBlocked = doc.getBoolean("isBlocked") == true,
                createdAtMillis = (doc.get("createdAtMillis") as? Number)?.toLong() ?: 0L
            )
        }.sortedByDescending { it.createdAtMillis }
    }

    fun parseReferralPayoutRequests(docs: List<DocumentSnapshot>): List<ReferralPayoutRequest> {
        return docs.map { doc ->
            ReferralPayoutRequest(
                id = doc.id,
                userUid = doc.getString("userUid").orEmpty(),
                userName = doc.getString("userName").orEmpty(),
                upiId = doc.getString("upiId").orEmpty(),
                accountHolderName = doc.getString("accountHolderName").orEmpty(),
                amountInr = (doc.get("amountInr") as? Number)?.toDouble() ?: 0.0,
                referralPortionInr = (doc.get("referralPortionInr") as? Number)?.toDouble() ?: 0.0,
                timeUsagePortionInr = (doc.get("timeUsagePortionInr") as? Number)?.toDouble() ?: 0.0,
                status = doc.getString("status") ?: "PENDING",
                utrReferenceId = doc.getString("utrReferenceId").orEmpty(),
                adminNote = doc.getString("adminNote").orEmpty(),
                requestedAtMillis = (doc.get("requestedAtMillis") as? Number)?.toLong() ?: 0L,
                processedAtMillis = (doc.get("processedAtMillis") as? Number)?.toLong() ?: 0L
            )
        }.sortedByDescending { it.requestedAtMillis }
    }

    fun parseSelfPrivacyStatus(snap: DocumentSnapshot): SelfPrivacyStatusSnapshot {
        val acctStatus = snap.getString("accountStatus").orEmpty().trim().uppercase(Locale.ROOT).ifBlank { "ACTIVE" }
        return SelfPrivacyStatusSnapshot(
            samajVerified = snap.getBoolean("samajVerified") == true ||
                snap.getBoolean("isVerified") == true ||
                snap.getString("verificationStatus")?.equals("VERIFIED", ignoreCase = true) == true,
            genderVerified = snap.getBoolean("genderVerified") ?: false,
            femalePrivacyBlocked = snap.getBoolean("femalePrivacyBlocked") ?: false,
            deviceSpoofFlagged = snap.getBoolean("deviceSpoofFlagged") ?: false,
            deviceSpoofReason = snap.getString("deviceSpoofReason").orEmpty(),
            liveGender = snap.getString("gender").orEmpty().trim().uppercase(Locale.ROOT),
            accountStatus = acctStatus,
            isSuspended = snap.getBoolean("isSuspended") == true || acctStatus == "SUSPENDED",
            isDeleted = snap.getBoolean("isDeleted") == true || acctStatus == "DELETED",
            suspensionReason = snap.getString("suspensionReason").orEmpty(),
            suspendedAt = (snap.get("suspendedAt") as? Number)?.toLong() ?: 0L,
            appealMessage = snap.getString("appealMessage").orEmpty(),
            appealStatus = snap.getString("appealStatus").orEmpty().trim().uppercase(Locale.ROOT).ifBlank { "NONE" },
            appealSentAt = (snap.get("appealSentAt") as? Number)?.toLong() ?: 0L
        )
    }

    fun applySelfPrivacyStatusToState(
        state: SamajUiState,
        data: SelfPrivacyStatusSnapshot
    ): SamajUiState {
        val nextUser = if (data.liveGender == "MALE" || data.liveGender == "FEMALE") {
            val parsedGender = if (data.liveGender == "FEMALE") MemberGender.FEMALE else MemberGender.MALE
            state.currentUser.copy(gender = parsedGender)
        } else {
            state.currentUser
        }
        return state.copy(
            currentUser = nextUser,
            auth = state.auth.copy(
                accountStatus = data.accountStatus,
                isSuspended = data.isSuspended,
                isDeletedAccount = data.isDeleted,
                suspensionReason = data.suspensionReason,
                suspendedAt = data.suspendedAt,
                appealMessage = data.appealMessage,
                appealStatus = data.appealStatus,
                appealSentAt = data.appealSentAt
            ),
            adminControl = state.adminControl.copy(
                currentUserSamajVerified = data.samajVerified,
                currentUserGenderVerified = data.genderVerified,
                currentUserFemalePrivacyBlocked = data.femalePrivacyBlocked,
                currentUserDeviceSpoofFlagged = data.deviceSpoofFlagged,
                currentUserDeviceSpoofReason = data.deviceSpoofReason
            )
        )
    }

    fun attachCreatorListeners(
        context: Context,
        uid: String,
        handles: CreatorMetricsListenerHandles,
        onUserMetrics: (DocumentSnapshot) -> Unit,
        onMonetizationRequest: (MonetizationRequestStatusUpdate) -> Unit,
        onMonetizationConfig: (CreatorMonetizationConfig) -> Unit,
        onPayoutRequests: (List<PayoutRequest>) -> Unit,
        onBrandCollabs: (BrandCollabsSnapshot) -> Unit
    ) {
        handles.clear()
        val db = runCatching { FirebaseSamajRepository.getFirestoreInstance(context) }.getOrNull() ?: return

        runCatching {
            handles.creatorMetricsListener = db.collection("users")
                .document(uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Creator metrics listener warning: ${error.message}")
                        return@addSnapshotListener
                    }
                    if (snapshot == null || !snapshot.exists()) return@addSnapshotListener
                    onUserMetrics(snapshot)
                }
        }.onFailure { t ->
            Log.w(TAG, "Failed to attach creator metrics listener: ${t.message}")
        }

        val requestId = "mon_$uid"
        runCatching {
            handles.monetizationRequestListener = db.collection("monetization_requests")
                .document(requestId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Monetization request listener warning: ${error.message}")
                        return@addSnapshotListener
                    }
                    if (snapshot == null || !snapshot.exists()) return@addSnapshotListener
                    onMonetizationRequest(parseMonetizationRequestUpdate(snapshot))
                }
        }.onFailure { t ->
            Log.w(TAG, "Failed to attach monetization request listener: ${t.message}")
        }

        runCatching {
            handles.monetizationConfigListener = db.collection("admin_config")
                .document(MonetizationConfig.ADMIN_CONFIG_DOC_ID)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Monetization config listener warning: ${error.message}")
                        return@addSnapshotListener
                    }
                    if (snapshot == null || !snapshot.exists()) return@addSnapshotListener
                    onMonetizationConfig(parseMonetizationConfig(snapshot))
                }
        }.onFailure { t ->
            Log.w(TAG, "Failed to attach monetization config listener: ${t.message}")
        }

        runCatching {
            handles.myPayoutRequestsListener = db.collection("payout_requests")
                .whereEqualTo("creatorUid", uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "My payout requests listener warning: ${error.message}")
                        return@addSnapshotListener
                    }
                    onPayoutRequests(parsePayoutRequests(snapshot?.documents.orEmpty()))
                }
        }.onFailure { t ->
            Log.w(TAG, "Failed to attach my payout requests listener: ${t.message}")
        }

        runCatching {
            handles.brandCollabsListener = db.collection("brand_collabs")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Brand collabs listener warning: ${error.message}")
                        return@addSnapshotListener
                    }
                    onBrandCollabs(parseBrandCollabsSnapshot(snapshot?.documents.orEmpty()))
                }
        }.onFailure { t ->
            Log.w(TAG, "Failed to attach brand collabs listener: ${t.message}")
        }
    }

    suspend fun fetchCreatorMetricsRefresh(context: Context, uid: String): CreatorMetricsRefreshResult {
        val db = FirebaseSamajRepository.getFirestoreInstance(context)
        val userSnap = db.collection("users").document(uid).get().await()
        val userMetrics = if (userSnap.exists()) parseCreatorMonetizationSnapshot(userSnap) else null

        val reqSnap = db.collection("monetization_requests").document("mon_$uid").get().await()
        val reqUpdate = if (reqSnap.exists()) parseMonetizationRequestUpdate(reqSnap) else null

        val cfgSnap = db.collection("admin_config").document(MonetizationConfig.ADMIN_CONFIG_DOC_ID).get().await()
        val cfgUpdate = if (cfgSnap.exists()) parseMonetizationConfig(cfgSnap) else null

        return CreatorMetricsRefreshResult(
            userMetrics = userMetrics,
            requestUpdate = reqUpdate,
            configUpdate = cfgUpdate
        )
    }
}
