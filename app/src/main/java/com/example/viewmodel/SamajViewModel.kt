package com.example.viewmodel

import android.app.Activity
import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.BuildConfig
import com.example.utils.LiveGpsLocationHelper
import java.util.concurrent.ConcurrentHashMap
import com.example.model.AdminAuditLogEntry
import com.example.model.AdminDataExportReport
import com.example.model.AdminEnterpriseSampleRepository
import com.example.model.AdminExportDatasetType
import com.example.model.AdminExportFormat
import com.example.model.AdminPromptPreviewConfig
import com.example.data.RealtimeEventType
import com.example.data.RealtimeSyncEvent
import com.example.data.RealtimeWebSocketManager
import com.example.data.WebSocketUiSnapshot
import com.example.model.AppErrorLogEntry
import com.example.model.AppLanguage
import com.example.model.AppMaintenanceConfig
import com.example.model.AppOpenPopupBannerConfig
import com.example.model.AppRemoteControlConfig
import com.example.model.AppVersionControlConfig
import com.example.model.AdType
import com.example.model.AreaType
import com.example.model.RemoteAdControlConfig
import com.example.model.CustomRemoteSection
import com.example.model.RemoteUiConfig
import com.example.model.AnalyticsManualRecord
import com.example.model.AppHealthRevenueSnapshot
import com.example.model.DynamicModule
import com.example.model.DynamicModuleSubmission
import com.example.model.BloodDonorRecord
import com.example.model.BloodGroup
import com.example.model.BloodSosRequest
import com.example.model.BlueTickPlan
import com.example.model.BlueTickPlansCatalog
import com.example.billing.BlueTickBillingManager
import com.example.billing.BlueTickBillingSnapshot
import com.android.billingclient.api.Purchase
import com.example.call.SamajCallForegroundService
import com.example.model.BroadcastTargetScope
import com.example.model.CallSession
import com.example.model.CallSignalMessage
import com.example.model.CallStatus
import com.example.model.CallType
import com.example.model.ChatMediaType
import com.example.model.ChatMessage
import com.example.model.ChatRoom
import com.example.model.ChatRoomType
import com.example.model.canonicalizeStateName
import com.example.model.canonicalizeDistrictName

import com.example.model.GenderChangeRequest
import com.example.model.GenderChangeRequestStatus
import com.example.model.MemberGender
import com.example.model.SamajLocalization
import com.example.model.CommunityBroadcastRecord
import com.example.model.CommunityEnterpriseSampleRepository
import com.example.model.CommunityExpenseRecord
import com.example.model.CommunityUtilitySampleRepository
import com.example.model.CondolenceNotice
import com.example.model.AdminRole
import com.example.model.DharmashalaBookingRecord
import com.example.model.DharmashalaStayListing
import com.example.model.DigitalDonationReceipt
import com.example.model.DigitalSamajIdCardMeta
import com.example.model.DonationCauseItem
import com.example.model.EmergencyLatLng
import com.example.model.EmergencyRadarSampleRepository
import com.example.model.EmergencyRouteWaypoint
import com.example.model.GuidanceResourceItem
import com.example.model.HistoryChapter
import com.example.model.HomeDynamicNoticeBanner
import com.example.model.IncomingEmergencyAlert
import com.example.model.JobCategory
import com.example.model.KundaliGunaScoreReport
import com.example.model.KundaliMilanConfig
import com.example.model.LegalAidAdvisorProfile
import com.example.model.LegalAidCategory
import com.example.model.LgdLocationRegistry
import com.example.model.LineageEraPart
import com.example.model.LiveEmergencyTrackingSession
import com.example.model.ManglikStatus
import com.example.model.MatrimonyGender
import com.example.model.MatrimonyProfile
import com.example.model.NearbyEmergencyHelper
import com.example.model.RoyalKingRecord
import com.example.model.SamajBusinessListing
import com.example.model.SamajCalendarEvent
import com.example.model.SamajJobListing
import com.example.model.SamajMember
import com.example.model.isBioDataComplete
import com.example.model.SamajMentorProfile
import com.example.model.SamajPanchayatPoll
import com.example.model.SamajPollOption
import com.example.model.SamajRepository
import com.example.model.SamajSampleRepository
import com.example.model.SamajServiceModule
import com.example.model.SocialComment
import com.example.model.SocialPost
import com.example.model.SocialReel
import com.example.model.SocialSampleRepository
import com.example.model.SocialStory
import com.example.model.StateDemographicMetric
import com.example.model.StayFacilityCategory
import com.example.model.SubAdminCoordinatorRecord
import com.example.model.SuryavanshKingNode
import com.example.model.SuryavanshLineageRepository
import com.example.model.ToxicWordFilterConfig
import com.example.model.TrustBankAccountConfig
import com.example.model.UgcModerationQueueItem
import com.example.model.WorkType
import com.example.model.YugaHistoryRecord
import com.example.SamajApplication
import com.example.data.AdminPrivilegeCheckResult
import com.example.data.FirebaseSamajRepository
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import com.example.notifications.SamajNotificationHelper
import com.google.firebase.messaging.FirebaseMessaging
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

enum class MainTab(val hindiTitle: String, val englishSub: String) {
    HOME_HISTORY("गृह • सोशल फ़ीड व सेवा केंद्र", "Social Feed, Services & History"),
    REELS("रील्स (Reels)", "Vertical Reels Player"),
    DIRECTORY("समाज डायरेक्टरी", "Directory & Stats"),
    SECURE_CHAT("सुरक्षित चैट", "Secret Chat & Groups"),
    PROFILE_BIODATA("प्रोफाइल व बायो-डाटा", "Profile & Bio-Data")
}

data class SamajUiState(
    val isShowingLoginScreen: Boolean = false,
    val loginPhoneInput: String = "",
    val loginOtpInput: String = "",
    val isOtpStep: Boolean = false,
    val loginError: String? = null,
    val loginStatusToastHindi: String? = null,
    val isSendingOtp: Boolean = false,
    val isVerifyingOtp: Boolean = false,
    val otpResendRemainingSeconds: Int = 0,
    val lastOtpSentPhone: String = "",
    val firebaseVerificationId: String? = null,
    val firebaseAuthUid: String? = null,
    val firebaseAuthPhoneOrEmail: String? = null,
    val showKeystoreFingerprintDialog: Boolean = false,
    val isAdminLoginModeOnOtpScreen: Boolean = false,
    val showAdminEmailLoginDialog: Boolean = false,
    val adminLoginEmailInput: String = "",
    val adminLoginPasswordInput: String = "",
    val isAuthenticatingAdminEmail: Boolean = false,
    val adminEmailAuthError: String? = null,
    val showPostLoginBioDataModal: Boolean = false,
    val hasJustCompletedOtpLogin: Boolean = false,
    val bioDataValidationError: String? = null,
    val isFetchingUserProfileAfterAuth: Boolean = false,
    val userProfileFetchFailed: Boolean = false,
    val userProfileFetchErrorHindi: String? = null,
    val isMandatoryBioDataGateActive: Boolean = false,
    val isSavingBioData: Boolean = false,
    val isCurrentAuthPhoneVerified: Boolean = false,

    // Live Firestore Loading & Error States
    val isLoadingFeed: Boolean = true,
    val isLoadingDirectory: Boolean = true,
    val isLoadingEvents: Boolean = true,
    val isLoadingProfile: Boolean = true,
    val isLoadingAdmin: Boolean = false,
    val firestoreErrorMessage: String? = null,

    // ========================================================================
    // SUPER ADMIN PANEL & CONTENT MANAGEMENT CONSOLE STATE
    // ========================================================================
    val isAdminLoggedIn: Boolean = false,
    val isShowingAdminDashboard: Boolean = false,
    val adminRole: AdminRole = AdminRole.NONE,
    val adminState: String = "",
    val adminDistrict: String = "",
    val selectedAdminTab: Int = 0,
    val selectedEnterpriseSectionFilter: Int = 0,
    val subAdminCoordinators: List<SubAdminCoordinatorRecord> = emptyList(),
    val ugcModerationQueue: List<UgcModerationQueueItem> = emptyList(),
    val broadcastHistory: List<CommunityBroadcastRecord> = emptyList(),
    val exportedReportsLog: List<AdminDataExportReport> = emptyList(),
    val activeExportPreviewReport: AdminDataExportReport? = null,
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
    val blockedMemberIds: Set<String> = emptySet(),
    val blockedAuthorNames: Set<String> = emptySet(),
    val ugcAbuseReports: List<String> = emptyList(),
    val adminPromptPreview: AdminPromptPreviewConfig = AdminPromptPreviewConfig(
        showDynamicAnnouncementOnHome = false,
        appliedHistoryLogs = emptyList()
    ),
    val customHistoryChapters: List<HistoryChapter> = SamajSampleRepository.maaJasmaChapters,
    val customLineageKings: List<SuryavanshKingNode> = SuryavanshLineageRepository.all103Generations,

    // 6 Core Administrative Systems State
    val maintenanceConfig: AppMaintenanceConfig = AppMaintenanceConfig(),
    val versionControlConfig: AppVersionControlConfig = AppVersionControlConfig(
        currentClientVersionCode = BuildConfig.VERSION_CODE,
        minimumSupportedVersionCode = 1,
        latestPlayStoreVersionName = BuildConfig.VERSION_NAME,
        isForceUpdateActive = false
    ),
    val simulatedClientVersionCode: Int = BuildConfig.VERSION_CODE,
    val isRefreshing: Boolean = false,
    val adminUsersByUid: Map<String, SamajMember> = emptyMap(),
    val liveUserLocationLatLng: EmergencyLatLng? = null,
    val communityExpenses: List<CommunityExpenseRecord> = emptyList(),
    val auditLogs: List<AdminAuditLogEntry> = emptyList(),
    val appErrorLogs: List<AppErrorLogEntry> = emptyList(),
    val appControlConfig: AppRemoteControlConfig = AppRemoteControlConfig(),
    val adControlConfig: RemoteAdControlConfig = RemoteAdControlConfig(),
    val remoteUiConfig: RemoteUiConfig = RemoteUiConfig(),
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
    val stateDemographics: List<StateDemographicMetric> = emptyList(),

    // App-Open Announcement Popup Banner State (Disabled until live admin config enables it)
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

    val currentTab: MainTab = MainTab.HOME_HISTORY,
    val currentUser: SamajMember = SamajMember(
        uid = "",
        fullName = "",
        gotraOrLineage = "",
        age = 0,
        education = "",
        areaType = AreaType.RURAL,
        state = "",
        district = "",
        tehsilOrCity = "",
        villageOrWard = "",
        workType = WorkType.OTHER,
        designation = "",
        workLocation = "",
        allowDirectCall = false,
        allowWhatsApp = false,
        maskedPhoneHint = "",
        publicPhoneIfAllowed = "",
        referralCode = "",
        isVerifiedMember = false,
        avatarStyleId = 0
    ),
    val allMembers: List<SamajMember> = emptyList(),

    // ========================================================================
    // 5 COMMUNITY UTILITY MODULES STATE (सेवा केंद्र / SAMAJ SERVICES)
    // ========================================================================
    val activeServiceModule: SamajServiceModule? = null,

    // 1. Matrimony Hub (समाज वैवाहिक केंद्र)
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

    // 2. Job & Business Exchange (व्यापार व रोजगार हब)
    val jobsOrBusinessSubTab: Int = 0,
    val jobListings: List<SamajJobListing> = emptyList(),
    val businessListings: List<SamajBusinessListing> = emptyList(),
    val selectedJobCategory: JobCategory? = null,
    val jobBusinessSearchQuery: String = "",

    // 3. Emergency Blood Donor Network (आपातकालीन रक्तदान SOS)
    val bloodDonors: List<BloodDonorRecord> = emptyList(),
    val bloodSosRequests: List<BloodSosRequest> = emptyList(),
    val currentUserBloodGroup: BloodGroup = BloodGroup.O_POS,
    val isCurrentUserActiveDonor: Boolean = false,
    val currentUserAllowBloodCall: Boolean = false,
    val bloodFilterGroup: BloodGroup? = null,
    val bloodFilterState: String? = null,
    val bloodFilterDistrict: String? = null,
    val bloodFilterTehsil: String? = null,

    // 4. Events & Condolence Board (समाज कैलेंडर, उत्सव व शोक संदेश)
    val eventsOrCondolenceSubTab: Int = 0,
    val calendarEvents: List<SamajCalendarEvent> = emptyList(),
    val condolenceNotices: List<CondolenceNotice> = emptyList(),

    // 5. Education & Administrative Mentorship (शिक्षा व प्रशासनिक मार्गदर्शन)
    val mentorProfiles: List<SamajMentorProfile> = emptyList(),
    val guidanceResources: List<GuidanceResourceItem> = emptyList(),

    // 6. Verified Digital Samaj ID Card (डिजिटल पहचान पत्र)
    val digitalIdCardMeta: DigitalSamajIdCardMeta = DigitalSamajIdCardMeta(
        membershipIdNumber = "",
        issueDateHindi = "",
        qrVerificationToken = ""
    ),
    val isDigitalIdHorizontal: Boolean = false,
    val showDigitalIdModalInProfile: Boolean = false,

    // 7. Transparent Donation & Digital Receipt System (डिजिटल दान एवं ई-रसीद)
    val donationCauses: List<DonationCauseItem> = emptyList(),
    val donationReceipts: List<DigitalDonationReceipt> = emptyList(),
    val latestGeneratedReceipt: DigitalDonationReceipt? = null,

    // 8. Dharmashala & Student Hostel Booking (धर्मशाला एवं छात्रावास बुकिंग)
    val dharmashalaListings: List<DharmashalaStayListing> = emptyList(),
    val dharmashalaBookings: List<DharmashalaBookingRecord> = emptyList(),
    val selectedStayCategory: StayFacilityCategory = StayFacilityCategory.ALL,
    val selectedStayCityFilter: String? = null,

    // 9. Legal & Police/Administrative Aid Cell (कानूनी व प्रशासनिक सहायता प्रकोष्ठ)
    val legalAdvisors: List<LegalAidAdvisorProfile> = emptyList(),
    val selectedLegalCategory: LegalAidCategory? = null,

    // 10. Digital Community Panchayat & Polls (समाज विचार-मंथन व वोटिंग)
    val panchayatPolls: List<SamajPanchayatPoll> = emptyList(),

    // 11. Two-Way Live Emergency Location Tracking & Route Assistance System
    val nearbyEmergencyHelpers: List<NearbyEmergencyHelper> = emptyList(),
    val selectedDistressReasonHindi: String = EmergencyRadarSampleRepository.presetDistressReasonsHindi.first(),
    val incomingEmergencyAlert: IncomingEmergencyAlert? = null,
    val activeEmergencyTrackingSession: LiveEmergencyTrackingSession? = null,
    val isShowingLiveTrackingFullScreen: Boolean = false,
    val completedEmergencySessionsCount: Int = 0,

    // ========================================================================
    // SOCIAL MEDIA SUITE STATE (STORIES, POSTS, REELS, FOLLOW)
    // ========================================================================
    val homeFeedMode: Int = 0,
    val stories: List<SocialStory> = emptyList(),
    val posts: List<SocialPost> = emptyList(),
    val reels: List<SocialReel> = emptyList(),
    val followedAuthorIds: Set<String> = emptySet(),
    val isFollowingProfileSelfDemo: Boolean = false,
    val savedPostIds: Set<String> = emptySet(),
    val baseFollowersCount: Int = 0,
    val baseFollowingCount: Int = 0,

    // History & Knowledge Hub State
    val selectedHistorySection: Int = 0,
    val lineageSearchQuery: String = "",
    val selectedLineageEra: LineageEraPart? = null,
    val expandedLineageEras: Set<LineageEraPart> = LineageEraPart.entries.toSet(),
    val readerFontScale: Float = 1.0f,
    val activeChapterDialog: HistoryChapter? = null,

    // Directory Filter State
    val filterAreaType: AreaType? = null,
    val filterState: String? = null,
    val filterDistrict: String? = null,
    val filterTehsilOrCity: String? = null,
    val filterVillage: String? = null,
    val searchQuery: String = "",
    val selectedMemberBioModal: SamajMember? = null,

    // Chat & Real-Time In-App Call State
    val chatRooms: List<ChatRoom> = emptyList(),
    val selectedChatSubTab: Int = 0,
    val activeChatRoomId: String? = null,
    val activeCallSession: CallSession? = null,
    val incomingCallSession: CallSession? = null,
    val liveGroupCallsByRoomId: Map<String, CallSession> = emptyMap(),
    val activeCallSignals: List<CallSignalMessage> = emptyList(),

    // Profile & Bio-Data Editor State
    val selectedProfileTab: Int = 0,
    val isEditingProfile: Boolean = false,
    val showReferralSheet: Boolean = false,
    val statusBannerMessage: String? = null,

    // Real-Time WebSocket, Settings & State/Region Language State
    val selectedLanguage: AppLanguage = AppLanguage.HINDI,
    val showSettingsScreen: Boolean = false,
    val wsSnapshot: WebSocketUiSnapshot = WebSocketUiSnapshot(),
    val isUploadingChatMedia: Boolean = false,
    val focusedPostId: String? = null,
    val focusedReelId: String? = null,
    val verifiedSuperAdminUid: String = SamajViewModel.AUTHORIZED_SUPER_ADMIN_UID,
    val myGenderChangeRequests: List<GenderChangeRequest> = emptyList(),
    val adminGenderChangeRequests: List<GenderChangeRequest> = emptyList(),

    // Blue Tick Subscription Plans & Play Billing State
    val blueTickPlans: List<BlueTickPlan> = BlueTickPlansCatalog.defaultPlans,
    val showBlueTickSubscriptionDialog: Boolean = false,
    val isProcessingBlueTickPurchase: Boolean = false,
    val blueTickStatusMessage: String? = null,
    val billingSnapshot: BlueTickBillingSnapshot = BlueTickBillingSnapshot(),

    // Pagination & Off-Main Filtering State
    val isLoadingMorePosts: Boolean = false,
    val hasMorePosts: Boolean = true,
    val isLoadingMoreDirectory: Boolean = false,
    val hasMoreDirectory: Boolean = true,
    val precomputedFilteredMembers: List<SamajMember>? = null
) {
    val activeBlueTickMemberUids: Set<String>
        get() = buildSet {
            val now = System.currentTimeMillis()
            if (currentUser.uid.isNotBlank() && currentUser.isBlueTickActive(now)) {
                add(currentUser.uid)
            }
            allMembers.forEach { member ->
                if (member.uid.isNotBlank() && member.isBlueTickActive(now)) {
                    add(member.uid)
                }
            }
            adminUsersByUid.values.forEach { user ->
                if (user.uid.isNotBlank() && user.isBlueTickActive(now)) {
                    add(user.uid)
                }
            }
        }

    fun isMemberBlueTickActive(uid: String): Boolean = uid.trim() in activeBlueTickMemberUids

    val pendingGenderChangeRequestsCount: Int
        get() = adminGenderChangeRequests.count { it.status == GenderChangeRequestStatus.PENDING }

    val isCurrentUserVerifiedSuperAdmin: Boolean
        get() = com.example.ui.components.SuperAdminIdentity.isSuperAdminSession(
            currentUser = currentUser,
            adminRole = adminRole,
            isAdminLoggedIn = isAdminLoggedIn,
            firebaseAuthUid = firebaseAuthUid,
            verifiedSuperAdminUid = verifiedSuperAdminUid
        )

    val localizedStrings get() = SamajLocalization.strings(selectedLanguage)

    // All India Live Counts ONLY (Male / Female / Total — strictly from live Firestore directory)
    val allIndiaTotalMembersCount: Int
        get() = allMembers.count { it.uid !in blockedMemberIds && it.fullName !in blockedAuthorNames }

    val allIndiaMaleCount: Int
        get() = allMembers.count {
            it.uid !in blockedMemberIds && it.fullName !in blockedAuthorNames && it.gender == MemberGender.MALE
        }

    val allIndiaFemaleCount: Int
        get() = allMembers.count {
            it.uid !in blockedMemberIds && it.fullName !in blockedAuthorNames && it.gender == MemberGender.FEMALE
        }
    val popupBannerEnabled: Boolean get() = popupBannerConfig.isEnabled
    val popupBannerImageUrl: String get() = popupBannerConfig.imageUrl
    val popupBannerMediaUrl: String get() = popupBannerConfig.effectiveMediaUrl
    val popupBannerMediaType: String get() = popupBannerConfig.bannerMediaType
    val popupBannerTitle: String get() = popupBannerConfig.titleHindi
    val popupBannerDescription: String get() = popupBannerConfig.descriptionHindi
    val popupBannerActionLabel: String get() = popupBannerConfig.actionButtonTextHindi
    val popupBannerActionUrl: String get() = popupBannerConfig.effectiveDestinationUrl
    val popupBannerDestinationUrl: String get() = popupBannerConfig.effectiveDestinationUrl

    // Filtered Matrimony Profiles (with Gotra Exclusion, Gender, Age, Manglik, Admin Rejection Filter, and Search)
    val filteredMatrimonyProfiles: List<MatrimonyProfile>
        get() = matrimonyProfiles.filter { profile ->
            val notRejectedByAdmin = profile.id !in kundaliMilanConfig.rejectedProfileIds
            val matchesGender = matrimonyGenderFilter == null || profile.gender == matrimonyGenderFilter
            val matchesAge = profile.age in matrimonyMinAge..matrimonyMaxAge
            val matchesManglik = matrimonyManglikFilter == null || profile.manglikStatus == matrimonyManglikFilter
            val selfGotraAllowed = !(excludeSelfGotra && kundaliMilanConfig.enforceSelfGotraExclusion) ||
                (!profile.gotraSelf.equals(userSelfGotraForMatrimony, ignoreCase = true) &&
                    !profile.gotraNanihal.equals(userSelfGotraForMatrimony, ignoreCase = true))
            val nanihalGotraAllowed = !(excludeNanihalGotra && kundaliMilanConfig.enforceNanihalGotraExclusion) ||
                (!profile.gotraSelf.equals(userNanihalGotraForMatrimony, ignoreCase = true) &&
                    !profile.gotraNanihal.equals(userNanihalGotraForMatrimony, ignoreCase = true))
            val q = matrimonySearchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                profile.fullName.lowercase().contains(q) ||
                profile.education.lowercase().contains(q) ||
                profile.occupation.lowercase().contains(q) ||
                profile.district.lowercase().contains(q) ||
                profile.gotraSelf.lowercase().contains(q)
            notRejectedByAdmin && matchesGender && matchesAge && matchesManglik && selfGotraAllowed && nanihalGotraAllowed && matchesQuery
        }

    // Filtered Active Blood Donors (by State, District, Tehsil, and Blood Group)
    val filteredBloodDonors: List<BloodDonorRecord>
        get() = bloodDonors.filter { donor ->
            val matchesGroup = bloodFilterGroup == null || donor.bloodGroup == bloodFilterGroup
            val matchesState = bloodFilterState == null || donor.state == bloodFilterState
            val matchesDistrict = bloodFilterDistrict == null || donor.district == bloodFilterDistrict
            val matchesTehsil = bloodFilterTehsil == null ||
                donor.tehsil.contains(bloodFilterTehsil, ignoreCase = true) ||
                donor.cityOrVillage.contains(bloodFilterTehsil, ignoreCase = true)
            donor.isAvailableNow && matchesGroup && matchesState && matchesDistrict && matchesTehsil
        }

    // Dynamic Followers & Following counts that immediately reflect Follow/Unfollow actions across the app
    val followersCount: Int
        get() = baseFollowersCount + followedAuthorIds.size + (if (isFollowingProfileSelfDemo) 1 else 0)

    val followingCount: Int
        get() = baseFollowingCount + followedAuthorIds.size + (if (isFollowingProfileSelfDemo) 1 else 0)

    // User's own uploaded content (posts and vertical reels) for Instagram-style profile grid
    val currentUserPosts: List<SocialPost>
        get() = posts.filter { it.authorId == currentUser.uid || it.authorId == "usr_current_01" || it.authorId == "user_current_101" }

    val currentUserReels: List<SocialReel>
        get() = reels.filter { it.authorId == currentUser.uid || it.authorId == "usr_current_01" || it.authorId == "user_current_101" }

    val savedPosts: List<SocialPost>
        get() = posts.filter { it.id in savedPostIds }

    val userTotalContentCount: Int
        get() = currentUserPosts.size + currentUserReels.size

    val activeChatRoom: ChatRoom?
        get() = chatRooms.find { it.chatId == activeChatRoomId }

    val filteredMembers: List<SamajMember>
        get() {
            precomputedFilteredMembers?.let { return it }
            return computeFilteredMembers()
        }

    fun computeFilteredMembers(): List<SamajMember> {
        // Strict Bio-Data Gender Privacy Rule:
        // - Unspecified gender -> show NO bio-data until user selects Male or Female in profile
        // - Male logged-in user -> ONLY Male bio-data
        // - Female logged-in user -> ONLY Female bio-data
        val viewerGender = currentUser.gender
        if (viewerGender == MemberGender.UNSPECIFIED) return emptyList()
        val q = searchQuery.trim().lowercase()

        return allMembers.filter { member ->
            val notBlocked = member.uid !in blockedMemberIds && member.fullName !in blockedAuthorNames
            val matchesGenderPrivacy = member.gender == viewerGender
            val matchesArea = filterAreaType == null || member.areaType == filterAreaType
            val matchesState = filterState == null || member.state == filterState
            val matchesDistrict = filterDistrict == null || member.district == filterDistrict
            val matchesTehsil = filterTehsilOrCity == null || member.tehsilOrCity == filterTehsilOrCity
            val matchesVillage = filterVillage == null || member.villageOrWard == filterVillage
            val matchesQuery = q.isEmpty() ||
                member.fullName.lowercase().contains(q) ||
                member.designation.lowercase().contains(q) ||
                member.workLocation.lowercase().contains(q) ||
                member.state.lowercase().contains(q) ||
                member.district.lowercase().contains(q) ||
                member.tehsilOrCity.lowercase().contains(q) ||
                member.villageOrWard.lowercase().contains(q) ||
                member.gotraOrLineage.lowercase().contains(q)

            notBlocked && matchesGenderPrivacy && matchesArea && matchesState && matchesDistrict && matchesTehsil && matchesVillage && matchesQuery
        }
    }

    val activeRegionStatsTitle: String
        get() = when {
            filterVillage != null -> "गाँव/वार्ड: $filterVillage"
            filterTehsilOrCity != null -> "तहसील/शहर: $filterTehsilOrCity"
            filterDistrict != null -> "जिला: $filterDistrict"
            filterState != null -> "राज्य: $filterState"
            filterAreaType != null -> "क्षेत्र: ${filterAreaType.hindiLabel}"
            else -> "संपूर्ण भारत ओड राजपूत समाज (All India)"
        }

    // Filtered Dharmashalas & Student Hostels
    val filteredDharmashalaListings: List<DharmashalaStayListing>
        get() = dharmashalaListings.filter { item ->
            val matchesCat = selectedStayCategory == StayFacilityCategory.ALL || item.category == selectedStayCategory
            val matchesCity = selectedStayCityFilter == null || item.cityHindi == selectedStayCityFilter
            matchesCat && matchesCity
        }

    // Filtered Legal & Police/Admin Advisors
    val filteredLegalAdvisors: List<LegalAidAdvisorProfile>
        get() = legalAdvisors.filter { advisor ->
            selectedLegalCategory == null || advisor.category == selectedLegalCategory
        }
}

class SamajViewModel : ViewModel() {

    companion object {
        private const val TAG = "SamajPhoneAuth"
        const val SUPER_ADMIN_CONFIG_PATH = "admin_config/super_admin"
        const val AUTHORIZED_SUPER_ADMIN_UID = "6H9FiZlPbmd6PTg3RrJ54hljcSC2"
        const val AUTHORIZED_SUPER_ADMIN_EMAIL = "gopalmalak71@gmail.com"
        const val OTP_RESEND_COOLDOWN_SECONDS = 60
        const val OTP_RATE_WINDOW_MILLIS = 15L * 60L * 1000L
        const val OTP_MAX_REQUESTS_PER_WINDOW = 5
        const val OTP_MAX_VERIFY_ATTEMPTS = 5
        const val ADMIN_MAX_LOGIN_ATTEMPTS = 5
        const val ADMIN_LOCKOUT_MILLIS = 60_000L
        private val INDIAN_MOBILE_REGEX = Regex("^[6-9][0-9]{9}$")

        const val PENDING_REELS_DIR_NAME = "pending_reels"
        private const val PENDING_REEL_MAX_AGE_MS = 24L * 60L * 60L * 1000L

        @Volatile
        var pendingLocalVideoFile: java.io.File? = null

        @Volatile
        var pendingOriginalVideoUri: String? = null

        fun getPendingReelsDir(context: android.content.Context): java.io.File {
            return java.io.File(context.filesDir, PENDING_REELS_DIR_NAME).apply {
                if (!exists()) mkdirs()
            }
        }

        fun clearPendingReelSelection(deleteFile: Boolean = false) {
            val f = pendingLocalVideoFile
            pendingLocalVideoFile = null
            pendingOriginalVideoUri = null
            if (deleteFile && f != null) {
                runCatching { if (f.exists()) f.delete() }
            }
        }

        fun cleanupOldPendingReels(context: android.content.Context) {
            runCatching {
                val dir = java.io.File(context.filesDir, PENDING_REELS_DIR_NAME)
                if (!dir.exists() || !dir.isDirectory) return
                val cutoff = System.currentTimeMillis() - PENDING_REEL_MAX_AGE_MS
                dir.listFiles()?.forEach { file ->
                    if (file.isFile && file.lastModified() < cutoff) {
                        runCatching { file.delete() }
                    }
                }
            }
        }
    }

    private val _uiState = MutableStateFlow(SamajUiState())
    val uiState: StateFlow<SamajUiState> = _uiState.asStateFlow()

    @Transient
    private val otpRequestTimestampsMillis = mutableListOf<Long>()

    @Transient
    private var otpFailedVerifyAttempts: Int = 0

    @Transient
    private var adminFailedLoginAttempts: Int = 0

    @Transient
    private var adminLoginLockedUntilMillis: Long = 0L

    @Transient
    private var forceResendToken: PhoneAuthProvider.ForceResendingToken? = null

    @Transient
    private var otpCountdownJob: Job? = null

    @Transient
    private var pendingOpenAdminDashboardAfterAuth: Boolean = false

    @Transient
    private var hasExitedAdminDashboardToUserApp: Boolean = false

    private fun adminExitPrefs(context: android.content.Context?) =
        context?.applicationContext?.getSharedPreferences("admin_dashboard_prefs", android.content.Context.MODE_PRIVATE)

    private fun adminExitPrefKey(uid: String?): String =
        "super_admin_exited_to_user_app_${uid?.takeIf { it.isNotBlank() } ?: AUTHORIZED_SUPER_ADMIN_UID}"

    private fun setAdminExitedToUserApp(
        exited: Boolean,
        context: android.content.Context? = appContextRef,
        uid: String? = null
    ) {
        hasExitedAdminDashboardToUserApp = exited
        val resolvedUid = uid?.takeIf { it.isNotBlank() }
            ?: runCatching { Firebase.auth.currentUser?.uid }.getOrNull()?.takeIf { it.isNotBlank() }
            ?: _uiState.value.firebaseAuthUid?.takeIf { it.isNotBlank() }
        runCatching {
            val prefs = adminExitPrefs(context) ?: return@runCatching
            val editor = prefs.edit()
            if (exited) {
                editor.putBoolean(adminExitPrefKey(resolvedUid), true)
            } else {
                editor.remove(adminExitPrefKey(resolvedUid))
                editor.remove(adminExitPrefKey(AUTHORIZED_SUPER_ADMIN_UID))
            }
            editor.apply()
        }
    }

    private fun hasAdminExitedToUserApp(
        context: android.content.Context? = appContextRef,
        uid: String? = null
    ): Boolean {
        if (hasExitedAdminDashboardToUserApp) return true
        val resolvedUid = uid?.takeIf { it.isNotBlank() }
            ?: runCatching { Firebase.auth.currentUser?.uid }.getOrNull()?.takeIf { it.isNotBlank() }
            ?: _uiState.value.firebaseAuthUid?.takeIf { it.isNotBlank() }
        val persisted = runCatching {
            adminExitPrefs(context)?.getBoolean(adminExitPrefKey(resolvedUid), false) ?: false
        }.getOrDefault(false)
        if (persisted) {
            hasExitedAdminDashboardToUserApp = true
        }
        return persisted
    }

    @Transient
    private var firebaseRepo: FirebaseSamajRepository? = null

    @Transient
    private val activeListenerJobs = mutableListOf<Job>()

    @Transient
    private var postsListenerJob: Job? = null

    @Transient
    private var directoryListenerJob: Job? = null

    @Transient
    private var directoryFilterJob: Job? = null

    @Transient
    private var postsPageLimit: Long = FirebaseSamajRepository.DEFAULT_PAGE_SIZE

    @Transient
    private var directoryPageLimit: Long = FirebaseSamajRepository.DEFAULT_PAGE_SIZE

    private fun profileCachePrefs(context: android.content.Context?) =
        context?.applicationContext?.getSharedPreferences("samaj_local_profile_cache", android.content.Context.MODE_PRIVATE)

    private fun saveCachedUserProfileSummary(context: android.content.Context?, member: SamajMember) {
        val prefs = profileCachePrefs(context) ?: return
        if (member.uid.isBlank()) return
        runCatching {
            val safePhoto = member.photoStatusLabel?.takeIf { it.length <= 32_768 }.orEmpty()
            prefs.edit()
                .putString("uid", member.uid)
                .putString("fullName", member.fullName)
                .putString("gotraOrLineage", member.gotraOrLineage)
                .putInt("age", member.age)
                .putString("education", member.education)
                .putString("areaType", member.areaType.name)
                .putString("state", member.state)
                .putString("district", member.district)
                .putString("tehsilOrCity", member.tehsilOrCity)
                .putString("villageOrWard", member.villageOrWard)
                .putString("workType", member.workType.name)
                .putString("designation", member.designation)
                .putString("workLocation", member.workLocation)
                .putBoolean("allowDirectCall", member.allowDirectCall)
                .putBoolean("allowWhatsApp", member.allowWhatsApp)
                .putString("maskedPhoneHint", member.maskedPhoneHint)
                .putString("publicPhoneIfAllowed", member.publicPhoneIfAllowed)
                .putString("referralCode", member.referralCode)
                .putBoolean("isVerifiedMember", member.isVerifiedMember)
                .putInt("avatarStyleId", member.avatarStyleId)
                .putString("photoStatusLabel", safePhoto)
                .putString("gender", member.gender.name)
                .putBoolean("genderLocked", member.genderLocked)
                .putBoolean("hasBlueTick", member.hasBlueTick)
                .putString("blueTickPlanId", member.blueTickPlanId)
                .putString("blueTickPlanName", member.blueTickPlanName)
                .putLong("blueTickExpiryAtMillis", member.blueTickExpiryAtMillis)
                .putBoolean("profileCompleted", member.profileCompleted)
                .apply()
        }
    }

    private fun loadCachedUserProfileSummary(context: android.content.Context?, uid: String): SamajMember? {
        if (uid.isBlank()) return null
        val prefs = profileCachePrefs(context) ?: return null
        return runCatching {
            val cachedUid = prefs.getString("uid", "").orEmpty()
            if (cachedUid != uid) return@runCatching null
            val cachedName = prefs.getString("fullName", "").orEmpty()
            if (cachedName.isBlank()) return@runCatching null
            val cachedPhoto = prefs.getString("photoStatusLabel", "").orEmpty().takeIf { it.isNotBlank() }
            SamajMember(
                uid = cachedUid,
                fullName = cachedName,
                gotraOrLineage = prefs.getString("gotraOrLineage", "").orEmpty(),
                age = prefs.getInt("age", 0),
                education = prefs.getString("education", "").orEmpty(),
                areaType = runCatching {
                    AreaType.valueOf(prefs.getString("areaType", AreaType.RURAL.name).orEmpty())
                }.getOrDefault(AreaType.RURAL),
                state = prefs.getString("state", "").orEmpty(),
                district = prefs.getString("district", "").orEmpty(),
                tehsilOrCity = prefs.getString("tehsilOrCity", "").orEmpty(),
                villageOrWard = prefs.getString("villageOrWard", "").orEmpty(),
                workType = runCatching {
                    WorkType.valueOf(prefs.getString("workType", WorkType.OTHER.name).orEmpty())
                }.getOrDefault(WorkType.OTHER),
                designation = prefs.getString("designation", "").orEmpty(),
                workLocation = prefs.getString("workLocation", "").orEmpty(),
                allowDirectCall = prefs.getBoolean("allowDirectCall", false),
                allowWhatsApp = prefs.getBoolean("allowWhatsApp", false),
                maskedPhoneHint = prefs.getString("maskedPhoneHint", "").orEmpty(),
                publicPhoneIfAllowed = prefs.getString("publicPhoneIfAllowed", "").orEmpty(),
                referralCode = prefs.getString("referralCode", "OAD-${uid.take(6).uppercase()}").orEmpty(),
                isVerifiedMember = prefs.getBoolean("isVerifiedMember", false),
                avatarStyleId = prefs.getInt("avatarStyleId", 0),
                photoStatusLabel = cachedPhoto,
                gender = runCatching {
                    MemberGender.valueOf(prefs.getString("gender", MemberGender.UNSPECIFIED.name).orEmpty())
                }.getOrDefault(MemberGender.UNSPECIFIED),
                genderLocked = prefs.getBoolean("genderLocked", false),
                hasBlueTick = prefs.getBoolean("hasBlueTick", false),
                blueTickPlanId = prefs.getString("blueTickPlanId", "").orEmpty(),
                blueTickPlanName = prefs.getString("blueTickPlanName", "").orEmpty(),
                blueTickExpiryAtMillis = prefs.getLong("blueTickExpiryAtMillis", 0L),
                profileCompleted = prefs.getBoolean("profileCompleted", false)
            )
        }.getOrNull()
    }

    private fun clearCachedUserProfileSummary(context: android.content.Context?) {
        runCatching { profileCachePrefs(context)?.edit()?.clear()?.apply() }
    }

    private fun scheduleDebouncedDirectoryFilter(debounceMs: Long = 250L) {
        directoryFilterJob?.cancel()
        directoryFilterJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)
            val snapshot = _uiState.value
            val filtered = withContext(Dispatchers.Default) {
                snapshot.computeFilteredMembers()
            }
            _uiState.update { it.copy(precomputedFilteredMembers = filtered) }
        }
    }

    private fun activeSignedInUid(): String {
        val liveUid = runCatching { Firebase.auth.currentUser?.uid?.trim() }.getOrNull().orEmpty()
        if (liveUid.isNotBlank()) return liveUid
        return _uiState.value.firebaseAuthUid?.trim().orEmpty()
    }

    private fun isVerifiedSuperAdminSession(): Boolean {
        val state = _uiState.value
        val activeUid = activeSignedInUid()
        if (activeUid.isBlank()) return false
        val verifiedUid = state.verifiedSuperAdminUid.ifBlank { AUTHORIZED_SUPER_ADMIN_UID }
        return activeUid == verifiedUid ||
            activeUid == AUTHORIZED_SUPER_ADMIN_UID ||
            (state.isAdminLoggedIn && state.adminRole == AdminRole.SUPER_ADMIN)
    }

    private fun requireSuperAdminSession(): Boolean {
        if (isVerifiedSuperAdminSession()) return true
        rejectUnauthorizedAction("केवल सत्यापित सुपर एडमिन ही ब्लू टिक सेटिंग्स बदल सकते हैं।")
        return false
    }

    private fun isVerifiedAdminSession(): Boolean {
        val state = _uiState.value
        val activeUid = activeSignedInUid()
        if (activeUid.isBlank()) return false
        return isVerifiedSuperAdminSession() || (state.isAdminLoggedIn && state.adminRole != AdminRole.NONE)
    }

    private fun canModifyOwnedEntity(ownerUid: String): Boolean {
        if (isVerifiedSuperAdminSession()) return true
        val activeUid = activeSignedInUid()
        val cleanOwner = ownerUid.trim()
        return activeUid.isNotBlank() && cleanOwner.isNotBlank() && cleanOwner == activeUid
    }

    private fun rejectUnauthorizedAction(messageHindi: String) {
        Log.w(TAG, "Blocked unauthorized action: $messageHindi")
        _uiState.update { it.copy(statusBannerMessage = messageHindi) }
    }

    @Transient
    private var activeChatMessagesJob: Job? = null

    @Transient
    private var activeCallJob: Job? = null

    @Transient
    private var activeCallSignalsJob: Job? = null

    @Transient
    private var appContextRef: android.content.Context? = null

    @Transient
    private var lastAutoJoinKey: String? = null

    @Transient
    private var activeSyncedUid: String? = null

    @Transient
    private var bioDataGateCheckedUid: String? = null

    @Transient
    private var bioDataGateFetchJob: Job? = null

    @Transient
    private val webSocketManager = RealtimeWebSocketManager()

    @Transient
    private var hasInitializedPostsForNotification: Boolean = false

    @Transient
    private val knownPostIdsForNotification = mutableSetOf<String>()

    @Transient
    private var hasInitializedReelsForNotification: Boolean = false

    @Transient
    private val knownReelIdsForNotification = mutableSetOf<String>()

    @Transient
    private var hasInitializedRoomsForNotification: Boolean = false

    @Transient
    private val notifiedRoomMessageIds = mutableMapOf<String, String>()

    @Transient
    private val subscribedGroupTopicIds = mutableSetOf<String>()

    @Transient
    private var billingManager: BlueTickBillingManager? = null

    @Transient
    private val autoExpiredBlueTickClearedUids: MutableSet<String> = ConcurrentHashMap.newKeySet()

    @Transient
    private val processedPurchaseTokens: MutableSet<String> = ConcurrentHashMap.newKeySet()

    @Transient
    private var lastPendingPurchasedPlanId: String? = null

    private fun ensureBillingManager(context: android.content.Context): BlueTickBillingManager {
        val existing = billingManager
        if (existing != null) return existing
        val created = BlueTickBillingManager(
            context = context.applicationContext,
            onPurchaseReadyForVerification = { purchase ->
                onPlayBillingPurchaseReceived(purchase)
            },
            onBillingStatusEvent = { message ->
                _uiState.update {
                    it.copy(
                        isProcessingBlueTickPurchase = false,
                        blueTickStatusMessage = message
                    )
                }
            }
        )
        billingManager = created
        viewModelScope.launch {
            created.snapshot.collect { snap ->
                _uiState.update { it.copy(billingSnapshot = snap) }
            }
        }
        return created
    }

    private fun formatNowChatTimeLabel(): String =
        runCatching { SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()) }
            .getOrDefault("अभी")

    val suryavanshLineageList: List<SuryavanshKingNode>
        get() = _uiState.value.customLineageKings

    val maaJasmaChapters: List<HistoryChapter>
        get() = _uiState.value.customHistoryChapters

    val yugaHistoryList: List<YugaHistoryRecord> = SamajSampleRepository.yugaHistoryList
    val royalKingsList: List<RoyalKingRecord> = SamajSampleRepository.royalKingsList

    private val safeSyncExceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Log.w("SamajViewModel", "Safe Firestore sync caught exception: ${throwable.message}")
        _uiState.update {
            it.copy(
                isLoadingFeed = false,
                isLoadingDirectory = false,
                isLoadingEvents = false,
                isLoadingProfile = false,
                firestoreErrorMessage = it.firestoreErrorMessage
                    ?: "लाइव डेटा कनेक्शन में अस्थायी त्रुटि हुई। कृपया पुनः प्रयास करें।"
            )
        }
    }

    private fun launchSafeSync(block: suspend () -> Unit): Job =
        viewModelScope.launch(safeSyncExceptionHandler) {
            try {
                block()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Safe sync collector warning: ${t.message}")
            }
        }

    private fun ensureRepo(context: android.content.Context): FirebaseSamajRepository {
        val existing = firebaseRepo
        if (existing != null) return existing
        val created = FirebaseSamajRepository(context.applicationContext)
        firebaseRepo = created
        return created
    }

    fun syncWithRepository(context: android.content.Context) {
        val appCtx = context.applicationContext ?: context
        appContextRef = appCtx
        val currentFirebaseUser = runCatching { Firebase.auth.currentUser }.getOrNull()

        viewModelScope.launch {
            val (savedLang, cachedProfile) = withContext(Dispatchers.IO) {
                val lang = runCatching { SamajLocalization.loadSavedLanguage(appCtx) }
                    .onFailure { t -> Log.w("SamajViewModel", "Language load warning: ${t.message}") }
                    .getOrDefault(AppLanguage.HINDI)
                runCatching { ensureRepo(appCtx) }
                    .onFailure { t -> Log.w("SamajViewModel", "ensureRepo startup warning: ${t.message}") }
                runCatching { SamajRepository.initPersistence(appCtx) }
                    .onFailure { t -> Log.w("SamajViewModel", "Local persistence init warning: ${t.message}") }
                runCatching { cleanupOldPendingReels(appCtx) }
                    .onFailure { t -> Log.w("SamajViewModel", "Pending reels cleanup warning: ${t.message}") }
                val cached = currentFirebaseUser?.uid?.takeIf { it.isNotBlank() }?.let { uid ->
                    loadCachedUserProfileSummary(appCtx, uid)
                }
                lang to cached
            }

            _uiState.update { state ->
                val withLang = state.copy(selectedLanguage = savedLang)
                if (cachedProfile != null && (withLang.currentUser.uid != cachedProfile.uid || withLang.currentUser.fullName.isBlank())) {
                    withLang.copy(
                        currentUser = cachedProfile,
                        firebaseAuthUid = cachedProfile.uid,
                        isLoadingProfile = false
                    )
                } else {
                    withLang
                }
            }

            runCatching {
                val bm = ensureBillingManager(appCtx)
                val productIds = _uiState.value.blueTickPlans
                    .filter { it.isActive }
                    .map { it.googlePlayProductId }
                bm.connectAndQuery(productIds)
            }.onFailure { t ->
                Log.w("SamajViewModel", "ensureBillingManager startup warning: ${t.message}")
            }

            if (currentFirebaseUser != null && currentFirebaseUser.uid.isNotBlank()) {
                startLiveFirestoreSync(
                    context = appCtx,
                    uid = currentFirebaseUser.uid,
                    displayName = currentFirebaseUser.displayName,
                    email = currentFirebaseUser.email
                )
            }
        }
    }

    fun setAppLanguage(context: android.content.Context, language: AppLanguage) {
        runCatching { SamajLocalization.saveLanguage(context, language) }
        _uiState.update {
            it.copy(
                selectedLanguage = language,
                statusBannerMessage = "🌐 भाषा बदली गई: ${language.nativeName} (${language.englishName})"
            )
        }
    }

    fun setShowSettingsScreen(show: Boolean) {
        _uiState.update {
            it.copy(
                showSettingsScreen = show,
                statusBannerMessage = if (show) null else it.statusBannerMessage
            )
        }
    }

    fun reconnectRealtimeWebSocket() {
        val uid = _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        if (uid.isNotBlank()) {
            webSocketManager.connect(uid)
            webSocketManager.publishEvent(
                RealtimeSyncEvent(
                    type = RealtimeEventType.SYNC_REFRESH,
                    senderUid = uid,
                    summaryHindi = "मैनुअल वेबसॉकेट पुनः कनेक्शन"
                )
            )
        }
    }

    fun openProfileToSelectGender() {
        _uiState.update {
            it.copy(
                showSettingsScreen = false,
                activeServiceModule = null,
                currentTab = MainTab.PROFILE_BIODATA,
                selectedProfileTab = 1,
                isEditingProfile = true,
                statusBannerMessage = "कृपया नीचे पुरुष (Male) या महिला (Female) चुनकर प्रोफ़ाइल सहेजें।"
            )
        }
    }

    /**
     * Immediately refreshes all live Firebase Firestore streams & WebSocket channel (feed, directory, profile, chat, admin).
     */
    fun forceRefreshAllData(context: android.content.Context) {
        val currentFirebaseUser = runCatching { Firebase.auth.currentUser }.getOrNull()
        val uid = currentFirebaseUser?.uid ?: _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        if (!_uiState.value.isShowingAdminDashboard) {
            pendingOpenAdminDashboardAfterAuth = false
            setAdminExitedToUserApp(exited = true, context = context, uid = uid)
        }
        _uiState.update {
            it.copy(
                isRefreshing = true,
                statusBannerMessage = "🔄 WebSocket व Firebase से लाइव डेटा ताज़ा (Refresh) किया जा रहा है..."
            )
        }
        if (uid.isNotBlank()) {
            activeSyncedUid = null
            startLiveFirestoreSync(
                context = context,
                uid = uid,
                displayName = currentFirebaseUser?.displayName ?: _uiState.value.currentUser.fullName,
                email = currentFirebaseUser?.email,
                isBackgroundRefresh = true
            )
            webSocketManager.reconnect()
            webSocketManager.publishEvent(
                RealtimeSyncEvent(
                    type = RealtimeEventType.SYNC_REFRESH,
                    senderUid = uid,
                    summaryHindi = "लाइव सिंक रिफ्रेश"
                )
            )
        }
        viewModelScope.launch {
            kotlinx.coroutines.delay(900L)
            _uiState.update {
                it.copy(
                    isRefreshing = false,
                    statusBannerMessage = "✅ लाइव डेटा व WebSocket कनेक्शन सफलतापूर्वक ताज़ा हो गया!"
                )
            }
        }
    }

    /**
     * Explicitly keeps the live user app visible on the Reels tab after posting/uploading a Reel,
     * ensuring background admin-claim or profile reloads never redirect a Super Admin to the Admin Panel.
     */
    fun keepLiveAppOnReelsTab(reelId: String? = null) {
        val uid = activeSignedInUid()
        pendingOpenAdminDashboardAfterAuth = false
        setAdminExitedToUserApp(exited = true, uid = uid.ifBlank { null })
        _uiState.update { state ->
            state.copy(
                isShowingAdminDashboard = false,
                activeServiceModule = null,
                showSettingsScreen = false,
                currentTab = MainTab.REELS,
                focusedReelId = reelId ?: state.focusedReelId
            )
        }
    }

    /**
     * Starts real-time Firestore listeners exclusively for an authenticated Firebase user.
     * Cancels any prior session listeners cleanly before attaching new ones.
     */
    fun startLiveFirestoreSync(
        context: android.content.Context,
        uid: String,
        displayName: String?,
        email: String?,
        isBackgroundRefresh: Boolean = false
    ) {
        if (uid.isBlank()) return
        appContextRef = context.applicationContext
        val repo = try {
            ensureRepo(context)
        } catch (t: Throwable) {
            Log.w("SamajViewModel", "Firestore repository creation failed: ${t.message}")
            _uiState.update {
                it.copy(
                    isLoadingFeed = false,
                    isLoadingDirectory = false,
                    isLoadingEvents = false,
                    isLoadingProfile = false
                )
            }
            return
        }
        if (!repo.isFirebaseAvailable()) {
            Log.w("SamajViewModel", "FirebaseApp unavailable; skipping live listeners safely")
            _uiState.update {
                it.copy(
                    isLoadingFeed = false,
                    isLoadingDirectory = false,
                    isLoadingEvents = false,
                    isLoadingProfile = false
                )
            }
            return
        }
        if (activeSyncedUid == uid && activeListenerJobs.isNotEmpty()) return

        stopLiveFirestoreSync()
        activeSyncedUid = uid

        // Lightweight session-throttled activity analytics ping (users/{uid} + analytics_daily)
        com.example.utils.AppAnalyticsTracker.trackSessionActiveIfNeeded(context, uid)

        // 0. Connect Real-Time WebSocket Engine (Heartbeat + Auto-Reconnect + Live Event Bus)
        runCatching { webSocketManager.connect(uid) }
        activeListenerJobs += launchSafeSync {
            webSocketManager.snapshot.collect { snap ->
                _uiState.update { it.copy(wsSnapshot = snap) }
            }
        }
        activeListenerJobs += launchSafeSync {
            webSocketManager.incomingEvents.collect { evt ->
                if (evt.type != RealtimeEventType.HEARTBEAT) {
                    runCatching {
                        webSocketManager.markFirestoreLivePulse(evt.summaryHindi.ifBlank { "लाइव अपडेट सिंक हुआ" })
                    }
                }
            }
        }

        // 0B. Register FCM Token so background / lock-screen calls ring even when app is closed
        runCatching {
            FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                if (!token.isNullOrBlank()) {
                    viewModelScope.launch(safeSyncExceptionHandler) {
                        runCatching { repo.saveUserFcmToken(uid, token) }
                    }
                }
            }
        }

        val authPhoneRaw = runCatching { Firebase.auth.currentUser?.phoneNumber }.getOrNull()?.trim().orEmpty()
        val normalizedAuthPhone = normalizeIndianPhone(authPhoneRaw)
        if (normalizedAuthPhone.isNotBlank()) {
            activeListenerJobs += launchSafeSync {
                repo.syncAuthPhoneNumberIfPresent(
                    uid = uid,
                    phoneNumber = normalizedAuthPhone,
                    displayName = displayName ?: _uiState.value.currentUser.fullName,
                    email = email
                )
            }
        }

        _uiState.update { state ->
            val resolvedName = state.currentUser.fullName.ifBlank { displayName?.takeIf { it.isNotBlank() } ?: "समाज सदस्य" }
            val refCode = state.currentUser.referralCode.ifBlank { "OAD-${uid.take(6).uppercase()}" }
            val resolvedPhone = state.currentUser.publicPhoneIfAllowed.trim().ifBlank { normalizedAuthPhone }
            val resolvedMask = if (resolvedPhone.length >= 4) "+91 ••••• ••${resolvedPhone.takeLast(3)}" else state.currentUser.maskedPhoneHint
            state.copy(
                firebaseAuthUid = uid,
                firebaseAuthPhoneOrEmail = email ?: normalizedAuthPhone.ifBlank { uid },
                isLoadingFeed = true,
                isLoadingDirectory = true,
                isLoadingEvents = true,
                isLoadingProfile = true,
                firestoreErrorMessage = null,
                currentUser = state.currentUser.copy(
                    uid = uid,
                    fullName = resolvedName,
                    publicPhoneIfAllowed = resolvedPhone,
                    maskedPhoneHint = resolvedMask,
                    referralCode = refCode
                ),
                digitalIdCardMeta = state.digitalIdCardMeta.copy(
                    membershipIdNumber = "OAD-${uid.take(8).uppercase()}",
                    qrVerificationToken = "OADRAJPUT://VERIFY/${uid.take(12)}"
                )
            )
        }

        // 1. User Private Profile
        activeListenerJobs += launchSafeSync {
            repo.observeUserProfile(uid).collect { profile ->
                val isProfileBlueTickExpired = profile?.isBlueTickExpired() == true
                if (profile != null && isProfileBlueTickExpired && autoExpiredBlueTickClearedUids.add(uid)) {
                    launchSafeSync { repo.clearExpiredBlueTick(uid) }
                }
                _uiState.update { state ->
                    if (profile != null) {
                        val mergedPhone = profile.publicPhoneIfAllowed.trim()
                            .ifBlank { normalizedAuthPhone }
                            .ifBlank { state.currentUser.publicPhoneIfAllowed.trim() }
                        val mergedMask = if (mergedPhone.length >= 4) {
                            "+91 ••••• ••${mergedPhone.takeLast(3)}"
                        } else {
                            profile.maskedPhoneHint
                        }
                        val resolvedUserAdminRole = if (
                            profile.adminRole == AdminRole.SUPER_ADMIN ||
                            state.adminRole == AdminRole.SUPER_ADMIN ||
                            com.example.ui.components.SuperAdminIdentity.isSuperAdminUid(profile.uid, state.verifiedSuperAdminUid)
                        ) {
                            AdminRole.SUPER_ADMIN
                        } else {
                            state.adminRole
                        }
                        val hydratedMember = profile.copy(
                            publicPhoneIfAllowed = mergedPhone,
                            maskedPhoneHint = mergedMask,
                            adminRole = resolvedUserAdminRole,
                            adminState = state.adminState,
                            adminDistrict = state.adminDistrict,
                            hasBlueTick = if (isProfileBlueTickExpired) false else profile.hasBlueTick
                        )
                        val gateControlled = state.isFetchingUserProfileAfterAuth ||
                            state.userProfileFetchFailed ||
                            state.isMandatoryBioDataGateActive ||
                            state.isSavingBioData
                        val incomplete = !isBioDataComplete(hydratedMember)
                        val shouldShowModal = when {
                            gateControlled -> state.showPostLoginBioDataModal
                            state.isShowingLoginScreen || state.isShowingAdminDashboard -> false
                            else -> false
                        }
                        saveCachedUserProfileSummary(appContextRef, hydratedMember)
                        state.copy(
                            currentUser = if (state.isSavingBioData) state.currentUser else hydratedMember,
                            isLoadingProfile = false,
                            showPostLoginBioDataModal = shouldShowModal,
                            hasJustCompletedOtpLogin = if (!incomplete) false else state.hasJustCompletedOtpLogin
                        )
                    } else {
                        state.copy(
                            isLoadingProfile = false
                        )
                    }
                }
                scheduleDebouncedDirectoryFilter(debounceMs = 0L)
                if (profile != null && profile.publicPhoneIfAllowed.isBlank() && normalizedAuthPhone.isNotBlank()) {
                    repo.syncAuthPhoneNumberIfPresent(
                        uid = uid,
                        phoneNumber = normalizedAuthPhone,
                        displayName = profile.fullName,
                        email = email
                    )
                }
                if (profile != null && (profile.state.isNotBlank() || profile.district.isNotBlank())) {
                    triggerAutoJoinRegionalGroups(
                        uid = uid,
                        stateName = profile.state,
                        districtName = profile.district,
                        force = false
                    )
                }
            }
        }

        // 2. Public Directory Members (Paginated with offline-first cache + Dispatchers.Default merging)
        attachDirectoryListener(repo, uid)

        // 3. Posts (Paginated with offline-first cache), Reels, Stories & Announcements (News)
        attachPostsListener(repo, uid)
        activeListenerJobs += launchSafeSync {
            repo.observeReels(uid).collect { reels ->
                val ctx = appContextRef
                if (!hasInitializedReelsForNotification) {
                    knownReelIdsForNotification.clear()
                    knownReelIdsForNotification.addAll(reels.map { it.id })
                    hasInitializedReelsForNotification = true
                } else {
                    val freshReels = reels.filter { it.id.isNotBlank() && it.id !in knownReelIdsForNotification }
                    freshReels.forEach { newReel ->
                        knownReelIdsForNotification.add(newReel.id)
                        if (ctx != null && newReel.authorId.isNotBlank() && newReel.authorId != uid) {
                            SamajNotificationHelper.showNewReelNotification(
                                context = ctx,
                                reelId = newReel.id,
                                authorName = newReel.authorName,
                                reelTitle = newReel.reelTitleHindi
                            )
                        }
                    }
                }
                _uiState.update { it.copy(reels = reels) }
                webSocketManager.markFirestoreLivePulse("रील्स लाइव सिंक (${reels.size})")
            }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeStories(uid).collect { stories ->
                _uiState.update { it.copy(stories = stories) }
            }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeAnnouncements().collect { banners ->
                _uiState.update { it.copy(homeDynamicBanners = banners) }
            }
        }

        // 4. Events & Condolences
        activeListenerJobs += launchSafeSync {
            repo.observeEvents(uid).collect { events ->
                _uiState.update { it.copy(calendarEvents = events, isLoadingEvents = false) }
            }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeCondolences(uid).collect { notices ->
                _uiState.update { it.copy(condolenceNotices = notices) }
            }
        }

        // 5. Community Utility Collections
        activeListenerJobs += launchSafeSync {
            repo.observeMatrimony().collect { list -> _uiState.update { it.copy(matrimonyProfiles = list) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeJobs(uid).collect { list -> _uiState.update { it.copy(jobListings = list) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeBusinesses().collect { list -> _uiState.update { it.copy(businessListings = list) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeBloodDonors(uid).collect { list ->
                val ownDonor = list.find { it.memberId == uid || it.isCurrentUser }
                _uiState.update {
                    it.copy(
                        bloodDonors = list,
                        isCurrentUserActiveDonor = ownDonor?.isAvailableNow ?: it.isCurrentUserActiveDonor,
                        currentUserBloodGroup = ownDonor?.bloodGroup ?: it.currentUserBloodGroup,
                        currentUserAllowBloodCall = ownDonor?.allowCall ?: it.currentUserAllowBloodCall
                    )
                }
            }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeBloodSos().collect { list -> _uiState.update { it.copy(bloodSosRequests = list) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observePolls(uid).collect { list -> _uiState.update { it.copy(panchayatPolls = list) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeDonationCauses().collect { list -> _uiState.update { it.copy(donationCauses = list) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeUserDonationReceipts(uid).collect { list -> _uiState.update { it.copy(donationReceipts = list) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeDharmashalas().collect { list -> _uiState.update { it.copy(dharmashalaListings = list) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeUserDharmashalaBookings(uid).collect { list -> _uiState.update { it.copy(dharmashalaBookings = list) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeMentors().collect { list -> _uiState.update { it.copy(mentorProfiles = list) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeGuidanceResources().collect { list -> _uiState.update { it.copy(guidanceResources = list) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeLegalAdvisors().collect { list -> _uiState.update { it.copy(legalAdvisors = list) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeMyGenderChangeRequests(uid).collect { list ->
                _uiState.update { it.copy(myGenderChangeRequests = list) }
            }
        }

        // 6. Chat Rooms (Direct Messages + Auto-Joined State & District Groups)
        activeListenerJobs += launchSafeSync {
            repo.observeChatRooms(uid).collect { rooms ->
                _uiState.update { state ->
                    val uState = canonicalizeStateName(state.currentUser.state)
                    val uDistrict = canonicalizeDistrictName(state.currentUser.district)

                    val regionalRoomsMap = mutableMapOf<String, ChatRoom>()
                    val otherRooms = mutableListOf<ChatRoom>()

                    for (liveRoom in rooms) {
                        if (liveRoom.type == ChatRoomType.REGIONAL_GROUP) {
                            val scope = liveRoom.groupScope.ifBlank { if (liveRoom.districtName.isNotBlank()) "DISTRICT" else "STATE" }
                            val cState = canonicalizeStateName(liveRoom.stateName.ifBlank { liveRoom.title })
                            val cDist = canonicalizeDistrictName(liveRoom.districtName)
                            val key = if (scope.equals("DISTRICT", ignoreCase = true) && cDist.isNotBlank()) {
                                "DISTRICT_${cState}_$cDist"
                            } else {
                                "STATE_$cState"
                            }

                            val existingMsgs = state.chatRooms.find { it.chatId == liveRoom.chatId }?.messages.orEmpty()
                            val roomCState = canonicalizeStateName(liveRoom.stateName.ifBlank { liveRoom.title })
                            val roomCDist = canonicalizeDistrictName(liveRoom.districtName)

                            val stateMatched = liveRoom.groupScope.equals("STATE", ignoreCase = true) &&
                                (roomCState == uState || matchesUserRegion(uState, liveRoom.stateName) || matchesUserRegion(uState, liveRoom.title))
                            val distMatched = liveRoom.groupScope.equals("DISTRICT", ignoreCase = true) &&
                                (roomCDist == uDistrict || matchesUserRegion(uDistrict, liveRoom.districtName) || matchesUserRegion(uDistrict, liveRoom.title))
                            val isRegionalAutoJoined = stateMatched || distMatched || (uid in liveRoom.participantUids)

                            val updatedLiveRoom = liveRoom.copy(
                                messages = existingMsgs,
                                isAutoJoined = isRegionalAutoJoined
                            )

                            val existingMapped = regionalRoomsMap[key]
                            if (existingMapped == null) {
                                regionalRoomsMap[key] = updatedLiveRoom
                            } else {
                                val mergedParticipants = (existingMapped.participantUids + updatedLiveRoom.participantUids).distinct()
                                val mergedCount = maxOf(existingMapped.memberCount, updatedLiveRoom.memberCount, mergedParticipants.size)
                                val mergedMessages = (existingMapped.messages + updatedLiveRoom.messages).distinctBy { it.id }
                                val newestLastRoom = if (updatedLiveRoom.lastMessageAtMillis >= existingMapped.lastMessageAtMillis) {
                                    updatedLiveRoom
                                } else {
                                    existingMapped
                                }
                                regionalRoomsMap[key] = existingMapped.copy(
                                    participantUids = mergedParticipants,
                                    memberCount = mergedCount,
                                    messages = mergedMessages,
                                    isAutoJoined = existingMapped.isAutoJoined || updatedLiveRoom.isAutoJoined,
                                    lastMessageId = newestLastRoom.lastMessageId,
                                    lastMessageText = newestLastRoom.lastMessageText,
                                    lastMessageSenderId = newestLastRoom.lastMessageSenderId,
                                    lastMessageSenderName = newestLastRoom.lastMessageSenderName,
                                    lastMessageAtMillis = newestLastRoom.lastMessageAtMillis,
                                    lastMessageTimeLabel = newestLastRoom.lastMessageTimeLabel
                                )
                            }
                        } else {
                            otherRooms.add(liveRoom)
                        }
                    }

                    val merged = (otherRooms + regionalRoomsMap.values).sortedWith(
                        compareByDescending<ChatRoom> { it.type == ChatRoomType.REGIONAL_GROUP && it.isAutoJoined }
                            .thenByDescending { it.groupScope.equals("DISTRICT", ignoreCase = true) }
                            .thenByDescending { it.groupScope.equals("STATE", ignoreCase = true) }
                    )
                    state.copy(chatRooms = merged)
                }

                // Subscribe to FCM topics for Posts, Reels, Direct Messages, and Joined Regional Groups
                val mergedRooms = _uiState.value.chatRooms
                val joinedGroupIds = mergedRooms
                    .filter { it.type == ChatRoomType.REGIONAL_GROUP && (it.isAutoJoined || uid in it.participantUids) }
                    .map { it.chatId }
                val newTopicsToSubscribe = joinedGroupIds.filter { it !in subscribedGroupTopicIds }
                if (newTopicsToSubscribe.isNotEmpty() || subscribedGroupTopicIds.isEmpty()) {
                    subscribedGroupTopicIds.addAll(newTopicsToSubscribe)
                    SamajNotificationHelper.subscribeToCommunityTopics(uid, joinedGroupIds)
                }

                // Trigger real-time notifications for newly arrived Personal & Regional Group chat messages
                val ctx = appContextRef
                val openRoomId = _uiState.value.activeChatRoomId
                if (!hasInitializedRoomsForNotification) {
                    notifiedRoomMessageIds.clear()
                    mergedRooms.forEach { room ->
                        if (room.lastMessageId.isNotBlank()) {
                            notifiedRoomMessageIds[room.chatId] = room.lastMessageId
                        }
                    }
                    hasInitializedRoomsForNotification = true
                } else {
                    mergedRooms.forEach { room ->
                        val latestMsgId = room.lastMessageId
                        if (latestMsgId.isNotBlank() && notifiedRoomMessageIds[room.chatId] != latestMsgId) {
                            notifiedRoomMessageIds[room.chatId] = latestMsgId
                            val senderUid = room.lastMessageSenderId
                            if (ctx != null &&
                                senderUid.isNotBlank() &&
                                senderUid != uid &&
                                openRoomId != room.chatId
                            ) {
                                if (room.type == ChatRoomType.DIRECT_MESSAGE) {
                                    SamajNotificationHelper.showPersonalChatNotification(
                                        context = ctx,
                                        chatId = room.chatId,
                                        senderName = room.lastMessageSenderName.ifBlank { room.title },
                                        messagePreview = room.lastMessageText
                                    )
                                } else if (room.type == ChatRoomType.REGIONAL_GROUP && (room.isAutoJoined || uid in room.participantUids)) {
                                    SamajNotificationHelper.showGroupChatNotification(
                                        context = ctx,
                                        chatId = room.chatId,
                                        groupTitle = room.title,
                                        senderName = room.lastMessageSenderName,
                                        messagePreview = room.lastMessageText
                                    )
                                }
                            }
                        }
                    }
                }

                val u = _uiState.value.currentUser
                if (u.state.isNotBlank() || u.district.isNotBlank()) {
                    triggerAutoJoinRegionalGroups(uid = uid, stateName = u.state, districtName = u.district, force = false)
                }
            }
        }

        // 6B. Real-Time In-App Voice & Video Call Signaling (Incoming Direct Calls + Live Group Calls)
        activeListenerJobs += launchSafeSync {
            repo.observeIncomingAndLiveCalls(uid).collect { liveCalls ->
                val groupCallsMap = liveCalls
                    .filter { it.isGroupCall && it.roomId.isNotBlank() && (it.status == CallStatus.CONNECTED || it.status == CallStatus.RINGING) }
                    .associateBy { it.roomId }
                val directIncoming = liveCalls.firstOrNull {
                    it.callerUid != uid &&
                        it.status == CallStatus.RINGING &&
                        ((!it.isGroupCall && it.calleeUid == uid) ||
                            (it.isGroupCall && uid in it.participantUids && uid !in it.activeParticipantUids))
                }
                _uiState.update { state ->
                    state.copy(
                        liveGroupCallsByRoomId = groupCallsMap,
                        incomingCallSession = if (state.activeCallSession == null) directIncoming else null
                    )
                }
                val ctx = appContextRef
                val currentActive = _uiState.value.activeCallSession
                if (ctx != null) {
                    if (currentActive == null && directIncoming != null && directIncoming.status == CallStatus.RINGING) {
                        SamajCallForegroundService.startIncomingCall(
                            context = ctx,
                            callId = directIncoming.callId,
                            callerName = directIncoming.callerName.ifBlank { "समाज सदस्य" },
                            callType = directIncoming.callType.name,
                            isGroupCall = directIncoming.isGroupCall,
                            groupTitle = directIncoming.groupTitle
                        )
                    } else if (currentActive == null && directIncoming == null) {
                        SamajCallForegroundService.stopCallService(ctx)
                    }
                }
            }
        }

        // 7. Public App Configs & Expenses / Broadcasts
        activeListenerJobs += launchSafeSync {
            repo.observeMaintenanceConfig().collect { cfg -> _uiState.update { it.copy(maintenanceConfig = cfg) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observePopupBannerConfig().collect { cfg -> _uiState.update { it.copy(popupBannerConfig = cfg) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeTrustBankConfig().collect { cfg -> _uiState.update { it.copy(trustBankConfig = cfg) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeVersionControlConfig().collect { cfg -> _uiState.update { it.copy(versionControlConfig = cfg) } }
        }
        activeListenerJobs += launchSafeSync {
            com.example.utils.CrashLogger.flushPendingLogs()
            repo.observeAppControlConfig().collect { cfg ->
                _uiState.update { it.copy(appControlConfig = cfg) }
                appContextRef?.let { ctx ->
                    com.example.utils.CrashLogger.handleRemoteCacheClearIfNeeded(ctx, cfg.cacheClearNonce)
                }
            }
        }
        activeListenerJobs += launchSafeSync {
            appContextRef?.let { ctx ->
                com.example.ui.components.AdConfigManager.startListening(ctx)
            }
            com.example.ui.components.AdConfigManager.configFlow.collect { cfg ->
                _uiState.update { it.copy(adControlConfig = cfg) }
            }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeRemoteUiConfig().collect { cfg ->
                _uiState.update { state ->
                    val safeTab = when {
                        state.currentTab == MainTab.REELS && !cfg.reelsEnabled -> MainTab.HOME_HISTORY
                        state.currentTab == MainTab.SECURE_CHAT && !cfg.chatEnabled -> MainTab.HOME_HISTORY
                        else -> state.currentTab
                    }
                    val safeMode = when {
                        state.homeFeedMode == 1 && !cfg.reelsEnabled -> 0
                        state.homeFeedMode == 3 && !cfg.storiesEnabled -> 0
                        else -> state.homeFeedMode
                    }
                    val safeModule = when {
                        state.activeServiceModule == SamajServiceModule.MATRIMONY && !cfg.matrimonyEnabled -> null
                        state.activeServiceModule == SamajServiceModule.JOBS_BUSINESS && !cfg.jobsEnabled -> null
                        state.activeServiceModule == SamajServiceModule.BLOOD_SOS && !cfg.bloodDonorEnabled -> null
                        else -> state.activeServiceModule
                    }
                    state.copy(
                        remoteUiConfig = cfg,
                        currentTab = safeTab,
                        homeFeedMode = safeMode,
                        activeServiceModule = safeModule
                    )
                }
            }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeDynamicModules(includeHidden = false).collect { modules ->
                _uiState.update { state ->
                    val refreshedActive = state.activeDynamicModule?.let { cur ->
                        modules.firstOrNull { it.id == cur.id } ?: cur
                    }
                    state.copy(
                        dynamicModules = modules,
                        activeDynamicModule = refreshedActive
                    )
                }
            }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeExpenses().collect { list -> _uiState.update { it.copy(communityExpenses = list) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeBroadcasts().collect { list -> _uiState.update { it.copy(broadcastHistory = list) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeBlueTickPlans().collect { plans ->
                _uiState.update { it.copy(blueTickPlans = plans) }
                appContextRef?.let { ctx ->
                    runCatching {
                        ensureBillingManager(ctx).connectAndQuery(
                            plans.filter { it.isActive }.map { it.googlePlayProductId }
                        )
                    }
                }
            }
        }

        // 8. Check Authoritative Admin Privilege (and attach admin-only streams ONLY if authorized)
        activeListenerJobs += launchSafeSync {
            when (val checkResult = repo.checkAdminPrivilegeDetailed(uid, email)) {
                is AdminPrivilegeCheckResult.Authorized -> {
                    val isSuperAdmin = checkResult.role == AdminRole.SUPER_ADMIN
                    val explicitlyRequestedAdminOpen = pendingOpenAdminDashboardAfterAuth && !isBackgroundRefresh
                    if (explicitlyRequestedAdminOpen) {
                        setAdminExitedToUserApp(exited = false, context = context, uid = uid)
                    }
                    if (!isBackgroundRefresh) {
                        pendingOpenAdminDashboardAfterAuth = false
                    }
                    val exitedToUserApp = hasAdminExitedToUserApp(context, uid)
                    val shouldOpenDashboard = explicitlyRequestedAdminOpen && !exitedToUserApp
                    val resolvedSuperUid = if (isSuperAdmin && checkResult.verifiedUid.isNotBlank()) {
                        checkResult.verifiedUid
                    } else {
                        _uiState.value.verifiedSuperAdminUid
                    }
                    _uiState.update { state ->
                        state.copy(
                            isAdminLoggedIn = true,
                            isShowingAdminDashboard = when {
                                shouldOpenDashboard -> true
                                exitedToUserApp -> false
                                else -> state.isShowingAdminDashboard
                            },
                            showAdminEmailLoginDialog = if (shouldOpenDashboard) false else state.showAdminEmailLoginDialog,
                            adminEmailAuthError = null,
                            adminRole = checkResult.role,
                            adminState = checkResult.stateHindi,
                            adminDistrict = checkResult.districtHindi,
                            verifiedSuperAdminUid = resolvedSuperUid,
                            currentUser = state.currentUser.copy(
                                adminRole = checkResult.role,
                                adminState = checkResult.stateHindi,
                                adminDistrict = checkResult.districtHindi
                            ),
                            statusBannerMessage = if (isSuperAdmin && shouldOpenDashboard) {
                                "🛡️ सुपर एडमिन प्रमाणित! कंट्रोल पैनल सक्रिय है।"
                            } else {
                                state.statusBannerMessage
                            }
                        )
                    }
                    attachAdminOnlyListeners(repo)
                }
                is AdminPrivilegeCheckResult.FirestoreReadError -> {
                    pendingOpenAdminDashboardAfterAuth = false
                    _uiState.update { state ->
                        state.copy(
                            isAuthenticatingAdminEmail = false,
                            adminEmailAuthError = checkResult.errorHindi,
                            statusBannerMessage = checkResult.errorHindi
                        )
                    }
                }
                is AdminPrivilegeCheckResult.Unauthorized -> {
                    pendingOpenAdminDashboardAfterAuth = false
                    _uiState.update { state ->
                        state.copy(
                            isAdminLoggedIn = false,
                            isShowingAdminDashboard = false,
                            adminRole = AdminRole.NONE,
                            currentUser = state.currentUser.copy(adminRole = AdminRole.NONE)
                        )
                    }
                }
            }
        }
    }

    private fun attachAdminOnlyListeners(repo: FirebaseSamajRepository) {
        activeListenerJobs += launchSafeSync {
            repo.observeAllUsersForAdmin().collect { users ->
                val byUid = users.associateBy { it.uid }
                users.forEach { u ->
                    if (u.isBlueTickExpired() && autoExpiredBlueTickClearedUids.add(u.uid)) {
                        launchSafeSync { repo.clearExpiredBlueTick(u.uid) }
                    }
                }
                _uiState.update { state ->
                    val existingUids = state.allMembers.map { it.uid }.toSet()
                    val enrichedDirectory = state.allMembers.map { m ->
                        val u = byUid[m.uid]
                        if (u != null) {
                            val isExpired = u.isBlueTickExpired()
                            m.copy(
                                publicPhoneIfAllowed = u.publicPhoneIfAllowed.ifBlank { m.publicPhoneIfAllowed },
                                maskedPhoneHint = u.maskedPhoneHint.ifBlank { m.maskedPhoneHint },
                                gender = if (m.gender == MemberGender.UNSPECIFIED) u.gender else m.gender,
                                hasBlueTick = if (isExpired) false else u.hasBlueTick,
                                blueTickPlanId = u.blueTickPlanId,
                                blueTickPlanName = u.blueTickPlanName,
                                blueTickDurationDays = u.blueTickDurationDays,
                                blueTickStartAtMillis = u.blueTickStartAtMillis,
                                blueTickExpiryAtMillis = u.blueTickExpiryAtMillis,
                                blueTickGrantedBy = u.blueTickGrantedBy,
                                blueTickVerificationId = u.blueTickVerificationId
                            )
                        } else {
                            m
                        }
                    }
                    val extraUsers = users.filter { it.uid !in existingUids }
                    state.copy(
                        adminUsersByUid = byUid,
                        allMembers = enrichedDirectory + extraUsers
                    )
                }
            }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeSubAdmins().collect { list -> _uiState.update { it.copy(subAdminCoordinators = list) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeModerationQueue().collect { list -> _uiState.update { it.copy(ugcModerationQueue = list) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeAuditLogs().collect { list -> _uiState.update { it.copy(auditLogs = list) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeAppErrorLogs().collect { list -> _uiState.update { it.copy(appErrorLogs = list) } }
        }
        if (_uiState.value.isCurrentUserVerifiedSuperAdmin || _uiState.value.adminRole == AdminRole.SUPER_ADMIN) {
            activeListenerJobs += launchSafeSync {
                repo.ensureDefaultBlueTickPlansSeededForSuperAdmin()
            }
            activeListenerJobs += launchSafeSync {
                repo.observeAllGenderChangeRequestsForSuperAdmin().collect { list ->
                    _uiState.update { it.copy(adminGenderChangeRequests = list) }
                }
            }
        }
    }

    private fun attachDirectoryListener(repo: FirebaseSamajRepository, uid: String) {
        directoryListenerJob?.cancel()
        val currentLimit = directoryPageLimit
        directoryListenerJob = launchSafeSync {
            repo.observeDirectoryMembers(limit = currentLimit).collect { members ->
                val stateCounts = withContext(Dispatchers.Default) {
                    members.groupBy { it.state.ifBlank { "अन्य राज्य" } }
                        .map { (st, list) ->
                            StateDemographicMetric(
                                stateNameHindi = st,
                                totalMembers = list.size,
                                youthCount = list.count { it.age in 18..35 },
                                govtOfficersCount = list.count { it.workType == WorkType.GOVERNMENT_JOB },
                                businessOwnersCount = list.count { it.workType == WorkType.BUSINESS },
                                matrimonyProfilesCount = 0,
                                bloodDonorsCount = 0,
                                percentageOfTotal = if (members.isEmpty()) 0f else (list.size * 100f / members.size)
                            )
                        }
                }
                if (_uiState.value.isCurrentUserVerifiedSuperAdmin) {
                    members.forEach { dirMember ->
                        if (dirMember.isBlueTickExpired() && autoExpiredBlueTickClearedUids.add(dirMember.uid)) {
                            launchSafeSync { repo.clearExpiredBlueTick(dirMember.uid) }
                        }
                    }
                }
                val adminUsersSnapshot = _uiState.value.adminUsersByUid
                val mergedMembers = withContext(Dispatchers.Default) {
                    members.map { dirMember ->
                        val adminUser = adminUsersSnapshot[dirMember.uid]
                        val cleanExpired = if (dirMember.isBlueTickExpired()) {
                            dirMember.copy(hasBlueTick = false)
                        } else {
                            dirMember
                        }
                        if (adminUser != null) {
                            val adminExpired = adminUser.isBlueTickExpired()
                            cleanExpired.copy(
                                publicPhoneIfAllowed = adminUser.publicPhoneIfAllowed.ifBlank { cleanExpired.publicPhoneIfAllowed },
                                maskedPhoneHint = adminUser.maskedPhoneHint.ifBlank { cleanExpired.maskedPhoneHint },
                                hasBlueTick = if (adminExpired) false else (adminUser.hasBlueTick || cleanExpired.hasBlueTick),
                                blueTickPlanId = adminUser.blueTickPlanId.ifBlank { cleanExpired.blueTickPlanId },
                                blueTickPlanName = adminUser.blueTickPlanName.ifBlank { cleanExpired.blueTickPlanName },
                                blueTickDurationDays = if (adminUser.blueTickDurationDays > 0) adminUser.blueTickDurationDays else cleanExpired.blueTickDurationDays,
                                blueTickStartAtMillis = if (adminUser.blueTickStartAtMillis > 0L) adminUser.blueTickStartAtMillis else cleanExpired.blueTickStartAtMillis,
                                blueTickExpiryAtMillis = if (adminUser.blueTickExpiryAtMillis > 0L) adminUser.blueTickExpiryAtMillis else cleanExpired.blueTickExpiryAtMillis,
                                blueTickGrantedBy = adminUser.blueTickGrantedBy.ifBlank { cleanExpired.blueTickGrantedBy },
                                blueTickVerificationId = adminUser.blueTickVerificationId.ifBlank { cleanExpired.blueTickVerificationId }
                            )
                        } else {
                            cleanExpired
                        }
                    }
                }
                val hasMore = members.size >= currentLimit
                _uiState.update { state ->
                    state.copy(
                        allMembers = mergedMembers,
                        stateDemographics = stateCounts,
                        isLoadingDirectory = false,
                        isLoadingMoreDirectory = false,
                        hasMoreDirectory = hasMore
                    )
                }
                scheduleDebouncedDirectoryFilter(debounceMs = 0L)
                webSocketManager.markFirestoreLivePulse("सदस्य डायरेक्टरी लाइव अपडेट (${members.size})")
            }
        }
    }

    private fun attachPostsListener(repo: FirebaseSamajRepository, uid: String) {
        postsListenerJob?.cancel()
        val currentLimit = postsPageLimit
        postsListenerJob = launchSafeSync {
            repo.observePosts(uid, limit = currentLimit).collect { posts ->
                val ctx = appContextRef
                if (!hasInitializedPostsForNotification) {
                    knownPostIdsForNotification.clear()
                    knownPostIdsForNotification.addAll(posts.map { it.id })
                    hasInitializedPostsForNotification = true
                } else {
                    val freshPosts = posts.filter { it.id.isNotBlank() && it.id !in knownPostIdsForNotification }
                    freshPosts.forEach { newPost ->
                        knownPostIdsForNotification.add(newPost.id)
                        if (ctx != null && newPost.authorId.isNotBlank() && newPost.authorId != uid) {
                            SamajNotificationHelper.showNewPostNotification(
                                context = ctx,
                                postId = newPost.id,
                                authorName = newPost.authorName,
                                postTitle = newPost.bannerTitleHindi,
                                captionPreview = newPost.captionHindi
                            )
                        }
                    }
                }
                val hasMore = posts.size >= currentLimit
                _uiState.update {
                    it.copy(
                        posts = posts,
                        isLoadingFeed = false,
                        isLoadingMorePosts = false,
                        hasMorePosts = hasMore
                    )
                }
                webSocketManager.markFirestoreLivePulse("पोस्ट फ़ीड लाइव सिंक (${posts.size})")
            }
        }
    }

    fun loadMorePosts() {
        val state = _uiState.value
        val uid = activeSyncedUid ?: return
        val repo = firebaseRepo ?: return
        if (state.isLoadingFeed || state.isLoadingMorePosts || !state.hasMorePosts) return
        postsPageLimit += FirebaseSamajRepository.DEFAULT_PAGE_SIZE
        _uiState.update { it.copy(isLoadingMorePosts = true) }
        attachPostsListener(repo, uid)
    }

    fun loadMoreDirectoryMembers() {
        val state = _uiState.value
        val uid = activeSyncedUid ?: return
        val repo = firebaseRepo ?: return
        if (state.isLoadingDirectory || state.isLoadingMoreDirectory || !state.hasMoreDirectory) return
        directoryPageLimit += FirebaseSamajRepository.DEFAULT_PAGE_SIZE
        _uiState.update { it.copy(isLoadingMoreDirectory = true) }
        attachDirectoryListener(repo, uid)
    }

    fun stopLiveFirestoreSync() {
        webSocketManager.disconnect()
        activeListenerJobs.forEach { it.cancel() }
        activeListenerJobs.clear()
        postsListenerJob?.cancel()
        postsListenerJob = null
        directoryListenerJob?.cancel()
        directoryListenerJob = null
        directoryFilterJob?.cancel()
        directoryFilterJob = null
        postsPageLimit = FirebaseSamajRepository.DEFAULT_PAGE_SIZE
        directoryPageLimit = FirebaseSamajRepository.DEFAULT_PAGE_SIZE
        activeChatMessagesJob?.cancel()
        activeChatMessagesJob = null
        activeCallJob?.cancel()
        activeCallJob = null
        activeCallSignalsJob?.cancel()
        activeCallSignalsJob = null
        appContextRef?.let { SamajCallForegroundService.stopCallService(it) }
        lastAutoJoinKey = null
        activeSyncedUid = null
        hasInitializedPostsForNotification = false
        knownPostIdsForNotification.clear()
        hasInitializedReelsForNotification = false
        knownReelIdsForNotification.clear()
        hasInitializedRoomsForNotification = false
        notifiedRoomMessageIds.clear()
        subscribedGroupTopicIds.clear()
        autoExpiredBlueTickClearedUids.clear()
        bioDataGateFetchJob?.cancel()
        bioDataGateFetchJob = null
        bioDataGateCheckedUid = null
        com.example.ui.components.SafeAdManager.isBioDataGateBlocked = false
    }

    fun signOutUser() {
        val currentLang = _uiState.value.selectedLanguage
        cancelOtpResendTimer(clearLastPhone = true)
        pendingOpenAdminDashboardAfterAuth = false
        setAdminExitedToUserApp(exited = false)
        clearCachedUserProfileSummary(appContextRef)
        viewModelScope.launch {
            withContext(NonCancellable) {
                stopLiveFirestoreSync()
                runCatching { Firebase.auth.signOut() }
            }
            _uiState.value = SamajUiState(
                isLoadingFeed = false,
                isLoadingDirectory = false,
                isLoadingEvents = false,
                isLoadingProfile = false,
                selectedLanguage = currentLang
            )
        }
    }

    override fun onCleared() {
        cancelOtpResendTimer(clearLastPhone = true)
        stopLiveFirestoreSync()
        billingManager?.release()
        billingManager = null
        webSocketManager.release()
        appContextRef = null
        super.onCleared()
    }

    // ========================================================================
    // NAVIGATION & LOGIN / ONBOARDING FLOW
    // ========================================================================
    fun selectTab(tab: MainTab) {
        val remoteCfg = _uiState.value.remoteUiConfig
        if (tab == MainTab.REELS && !remoteCfg.reelsEnabled) {
            _uiState.update { it.copy(statusBannerMessage = "रील्स सेवा अभी अस्थायी रूप से बंद है।") }
            return
        }
        if (tab == MainTab.SECURE_CHAT && !remoteCfg.chatEnabled) {
            _uiState.update { it.copy(statusBannerMessage = "चैट सेवा अभी अस्थायी रूप से बंद है।") }
            return
        }
        if (tab != MainTab.SECURE_CHAT && _uiState.value.activeChatRoomId != null) {
            activeChatMessagesJob?.cancel()
            activeChatMessagesJob = null
        }
        _uiState.update {
            it.copy(
                currentTab = tab,
                activeServiceModule = null,
                selectedProfileTab = if (tab == MainTab.PROFILE_BIODATA) 0 else it.selectedProfileTab,
                isEditingProfile = if (tab == MainTab.PROFILE_BIODATA) false else it.isEditingProfile,
                activeChatRoomId = if (tab != MainTab.SECURE_CHAT) null else it.activeChatRoomId,
                statusBannerMessage = null
            )
        }
    }

    fun toggleKeystoreFingerprintDialog(show: Boolean) {
        _uiState.update { it.copy(showKeystoreFingerprintDialog = show) }
    }

    fun dismissLoginStatusToast() {
        _uiState.update { it.copy(loginStatusToastHindi = null) }
    }

    fun toggleLoginScreen(show: Boolean) {
        _uiState.update {
            it.copy(
                isShowingLoginScreen = show,
                isOtpStep = false,
                isSendingOtp = false,
                isVerifyingOtp = false,
                loginError = null,
                loginStatusToastHindi = null
            )
        }
    }

    fun updateLoginPhone(phone: String) {
        val digitsOnly = phone.filter { it.isDigit() }.take(10)
        _uiState.update { it.copy(loginPhoneInput = digitsOnly, loginError = null) }
    }

    fun updateLoginOtp(otp: String) {
        val digitsOnly = otp.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(loginOtpInput = digitsOnly, loginError = null) }
    }

    /**
     * Legacy no-arg helper delegating to [sendOtp].
     */
    fun requestOtp() {
        sendOtp(phoneNumber = _uiState.value.loginPhoneInput, activity = null, isResend = false)
    }

    private fun startOtpResendTimer(phone: String, seconds: Int = OTP_RESEND_COOLDOWN_SECONDS) {
        otpCountdownJob?.cancel()
        _uiState.update {
            it.copy(
                otpResendRemainingSeconds = seconds,
                lastOtpSentPhone = phone
            )
        }
        otpCountdownJob = viewModelScope.launch {
            for (remaining in seconds downTo 1) {
                _uiState.update { it.copy(otpResendRemainingSeconds = remaining) }
                delay(1000L)
            }
            _uiState.update { it.copy(otpResendRemainingSeconds = 0) }
        }
    }

    private fun cancelOtpResendTimer(clearLastPhone: Boolean = false) {
        otpCountdownJob?.cancel()
        otpCountdownJob = null
        _uiState.update {
            it.copy(
                otpResendRemainingSeconds = 0,
                lastOtpSentPhone = if (clearLastPhone) "" else it.lastOtpSentPhone
            )
        }
    }

    /**
     * Firebase PhoneAuthProvider: Sends or resends a 6-digit SMS OTP to `+91<phoneNumber>`
     * for ANY Samaj member (normal member or admin) with a strict 60-second resend rate limit.
     * Admin privileges are verified separately for admin actions and never block normal member login.
     */
    fun sendOtp(
        phoneNumber: String = _uiState.value.loginPhoneInput,
        activity: Activity? = null,
        isResend: Boolean = false
    ) {
        val cleanPhone = phoneNumber.filter { it.isDigit() }.take(10)
        if (!INDIAN_MOBILE_REGEX.matches(cleanPhone)) {
            _uiState.update {
                it.copy(
                    loginError = "कृपया 6, 7, 8 या 9 से शुरू होने वाला मान्य 10 अंकों का भारतीय मोबाइल नंबर दर्ज करें।",
                    isSendingOtp = false
                )
            }
            return
        }

        // Strict global 60-second OTP cooldown (cannot be bypassed by alternating phone numbers)
        val remainingCooldown = _uiState.value.otpResendRemainingSeconds
        if (remainingCooldown > 0) {
            _uiState.update {
                it.copy(
                    isSendingOtp = false,
                    loginError = "⏳ ${remainingCooldown}s में दोबारा OTP भेज सकते हैं। कृपया टाइमर समाप्त होने की प्रतीक्षा करें।"
                )
            }
            return
        }

        // Sliding-window rate limit: max 5 OTP requests per 15 minutes
        val nowMillis = System.currentTimeMillis()
        otpRequestTimestampsMillis.removeAll { nowMillis - it > OTP_RATE_WINDOW_MILLIS }
        if (otpRequestTimestampsMillis.size >= OTP_MAX_REQUESTS_PER_WINDOW) {
            val oldestAge = nowMillis - (otpRequestTimestampsMillis.firstOrNull() ?: nowMillis)
            val waitMinutes = (((OTP_RATE_WINDOW_MILLIS - oldestAge).coerceAtLeast(60_000L)) / 60_000L).coerceAtLeast(1L)
            _uiState.update {
                it.copy(
                    isSendingOtp = false,
                    loginError = "⛔ सुरक्षा सीमा: बहुत अधिक OTP अनुरोध भेजे गए हैं। कृपया $waitMinutes मिनट बाद प्रयास करें या Google से साइन-इन करें।"
                )
            }
            return
        }

        if (activity == null) {
            _uiState.update {
                it.copy(
                    loginPhoneInput = cleanPhone,
                    isSendingOtp = false,
                    isOtpStep = false,
                    loginError = "⚠️ SMS OTP भेजने के लिए सक्रिय स्क्रीन आवश्यक है। कृपया पुनः प्रयास करें या Google से साइन-इन करें।"
                )
            }
            return
        }

        // Ensure FirebaseApp is initialized (default google-services or manual FirebaseOptions fallback)
        SamajApplication.ensureFirebaseInitialized(activity)

        _uiState.update {
            it.copy(
                loginPhoneInput = cleanPhone,
                isSendingOtp = true,
                isAdminLoginModeOnOtpScreen = false,
                loginError = null,
                loginStatusToastHindi = if (isResend) {
                    "🔄 +91 $cleanPhone पर फायरबेस से ओटीपी पुनः भेजा जा रहा है..."
                } else {
                    "⏳ +91 $cleanPhone पर फायरबेस SMS ओटीपी भेजा जा रहा है..."
                }
            )
        }

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                Log.d(TAG, "onVerificationCompleted: Instant/Auto SMS verification succeeded")
                val autoSmsCode = credential.smsCode
                if (!autoSmsCode.isNullOrBlank()) {
                    _uiState.update { it.copy(loginOtpInput = autoSmsCode) }
                }
                signInWithPhoneAuthCredential(credential, cleanPhone)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Log.w(TAG, "onVerificationFailed: ${e.message}", e)
                val hindiErrorReason = when (e) {
                    is FirebaseAuthInvalidCredentialsException ->
                        "अमान्य मोबाइल नंबर प्रारूप (+91$cleanPhone)। कृपया 10 अंकों का सही नंबर जाँचें।"
                    is FirebaseTooManyRequestsException ->
                        "इस नंबर पर अत्यधिक ओटीपी अनुरोध भेजे गए हैं (SMS Quota)। कृपया 60s बाद प्रयास करें या ऊपर 'Google से साइन-इन करें' चुनें।"
                    else ->
                        "SMS OTP भेजने में समस्या: ${e.localizedMessage ?: "Firebase Phone Auth / Play Integrity जाँच"}। त्वरित लॉगिन के लिए ऊपर 'Google से साइन-इन करें' बटन का उपयोग करें।"
                }
                _uiState.update {
                    it.copy(
                        isSendingOtp = false,
                        isOtpStep = false,
                        loginError = hindiErrorReason,
                        loginStatusToastHindi = null
                    )
                }
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                Log.d(TAG, "onCodeSent: verificationId received")
                forceResendToken = token
                otpFailedVerifyAttempts = 0
                otpRequestTimestampsMillis.add(System.currentTimeMillis())
                _uiState.update {
                    it.copy(
                        isSendingOtp = false,
                        isOtpStep = true,
                        firebaseVerificationId = verificationId,
                        loginError = null,
                        loginStatusToastHindi = if (isResend) {
                            "✅ +91 $cleanPhone पर नया 6-अंकों का फायरबेस OTP पुनः भेज दिया गया है!"
                        } else {
                            "✅ +91 $cleanPhone पर 6-अंकों का फायरबेस OTP सफलतापूर्वक भेज दिया गया है!"
                        }
                    )
                }
                // Start 60-second cooldown immediately after OTP is sent
                startOtpResendTimer(cleanPhone, OTP_RESEND_COOLDOWN_SECONDS)
            }
        }

        try {
            val formattedE164Phone = "+91$cleanPhone"
            val optionsBuilder = PhoneAuthOptions.newBuilder(Firebase.auth)
                .setPhoneNumber(formattedE164Phone)
                .setTimeout(OTP_RESEND_COOLDOWN_SECONDS.toLong(), TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(callbacks)

            if (isResend && forceResendToken != null) {
                optionsBuilder.setForceResendingToken(forceResendToken!!)
            }

            PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
        } catch (e: Exception) {
            Log.e(TAG, "PhoneAuthProvider.verifyPhoneNumber exception", e)
            _uiState.update {
                it.copy(
                    isSendingOtp = false,
                    isOtpStep = false,
                    loginError = "SMS OTP सेवा उपलब्ध नहीं हो सकी: ${e.localizedMessage ?: "Firebase त्रुटि"}। कृपया ऊपर 'Google से साइन-इन करें' का उपयोग करें।",
                    loginStatusToastHindi = null
                )
            }
        }
    }

    /**
     * Resends OTP using stored `ForceResendingToken` only after the 60-second countdown reaches 0.
     */
    fun resendOtp(activity: Activity?) {
        val remaining = _uiState.value.otpResendRemainingSeconds
        if (remaining > 0) {
            _uiState.update {
                it.copy(
                    loginError = "⏳ ${remaining}s में दोबारा OTP भेज सकते हैं।"
                )
            }
            return
        }
        sendOtp(
            phoneNumber = _uiState.value.loginPhoneInput,
            activity = activity,
            isResend = true
        )
    }

    /**
     * Legacy no-arg helper delegating to [verifyOtp].
     */
    fun verifyOtpAndLogin() {
        verifyOtp(_uiState.value.loginOtpInput)
    }

    /**
     * Verifies the 6-digit OTP code using `PhoneAuthProvider.getCredential(verificationId, code)`
     * and signs in with `FirebaseAuth.signInWithCredential(credential)` for any Samaj member.
     */
    fun verifyOtp(code: String = _uiState.value.loginOtpInput) {
        if (_uiState.value.isVerifyingOtp) return
        val cleanOtp = code.filter { it.isDigit() }.take(6)
        val phone = _uiState.value.loginPhoneInput.filter { it.isDigit() }.take(10)
        if (!INDIAN_MOBILE_REGEX.matches(phone)) {
            _uiState.update {
                it.copy(
                    loginError = "कृपया मान्य 10 अंकों का भारतीय मोबाइल नंबर दर्ज करें।",
                    isVerifyingOtp = false
                )
            }
            return
        }
        if (cleanOtp.length != 6) {
            _uiState.update {
                it.copy(
                    loginError = "कृपया 6 अंकों का ओटीपी दर्ज करें",
                    isVerifyingOtp = false
                )
            }
            return
        }

        val verificationId = _uiState.value.firebaseVerificationId
        if (verificationId.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    isVerifyingOtp = false,
                    isOtpStep = false,
                    loginOtpInput = "",
                    loginError = "⛔ OTP सत्र समाप्त हो गया है या अमान्य है। कृपया पहले नया OTP मँगवाएँ।"
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                isVerifyingOtp = true,
                loginError = null,
                loginStatusToastHindi = "🔐 फायरबेस के साथ ओटीपी सत्यापित किया जा रहा है..."
            )
        }
        try {
            val credential = PhoneAuthProvider.getCredential(verificationId, cleanOtp)
            signInWithPhoneAuthCredential(credential, phone)
        } catch (e: Exception) {
            Log.e(TAG, "Error creating PhoneAuthCredential", e)
            _uiState.update {
                it.copy(
                    isVerifyingOtp = false,
                    loginError = "❌ ओटीपी सत्यापन में त्रुटि: ${e.localizedMessage ?: "कृपया पुनः प्रयास करें"}"
                )
            }
        }
    }

    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential, phone: String) {
        try {
            Firebase.auth.signInWithCredential(credential)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val firebaseUser = task.result?.user
                        val verifiedUid = firebaseUser?.uid?.trim().orEmpty()
                        if (verifiedUid.isBlank()) {
                            _uiState.update {
                                it.copy(
                                    isVerifyingOtp = false,
                                    loginError = "❌ प्रमाणीकरण सत्र सत्यापित नहीं हो सका। कृपया पुनः प्रयास करें।",
                                    loginStatusToastHindi = null
                                )
                            }
                            return@addOnCompleteListener
                        }
                        otpFailedVerifyAttempts = 0
                        completeAuthenticatedSession(
                            phone = phone,
                            firebaseUid = verifiedUid,
                            toastHindi = "✅ फायरबेस ओटीपी सत्यापन सफल! जय माता जसमा 🙏"
                        )
                    } else {
                        val ex = task.exception
                        Log.w(TAG, "signInWithCredential failed", ex)
                        otpFailedVerifyAttempts += 1
                        val exceededAttempts = otpFailedVerifyAttempts >= OTP_MAX_VERIFY_ATTEMPTS
                        val errorMsg = when {
                            exceededAttempts ->
                                "⛔ बहुत अधिक गलत OTP प्रयास ($OTP_MAX_VERIFY_ATTEMPTS/$OTP_MAX_VERIFY_ATTEMPTS)। सुरक्षा के लिए यह OTP अमान्य कर दिया गया है—कृपया नया OTP मँगवाएँ।"
                            ex is FirebaseAuthInvalidCredentialsException ->
                                "❌ दर्ज किया गया ओटीपी कोड अमान्य है (${OTP_MAX_VERIFY_ATTEMPTS - otpFailedVerifyAttempts} प्रयास शेष)। कृपया सही 6-अंकों का OTP डालें।"
                            else ->
                                "❌ ओटीपी सत्यापन विफल: ${ex?.localizedMessage ?: "कृपया पुनः प्रयास करें या Google से साइन-इन करें"}"
                        }
                        _uiState.update {
                            it.copy(
                                isVerifyingOtp = false,
                                firebaseVerificationId = if (exceededAttempts) null else it.firebaseVerificationId,
                                loginOtpInput = if (exceededAttempts) "" else it.loginOtpInput,
                                loginError = errorMsg,
                                loginStatusToastHindi = null
                            )
                        }
                    }
                }
        } catch (e: Exception) {
            Log.e(TAG, "Firebase signInWithCredential call failed", e)
            _uiState.update {
                it.copy(
                    isVerifyingOtp = false,
                    loginError = "❌ फायरबेस प्रमाणीकरण विफल: ${e.localizedMessage ?: "कृपया Google से साइन-इन करें"}"
                )
            }
        }
    }

    private fun normalizeIndianPhone(raw: String?): String {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isBlank()) return ""
        val digits = trimmed.filter { it.isDigit() }
        return when {
            digits.length == 10 -> "+91$digits"
            digits.length == 12 && digits.startsWith("91") -> "+$digits"
            trimmed.startsWith("+") && digits.length >= 10 -> "+$digits"
            digits.length >= 10 -> "+91${digits.takeLast(10)}"
            else -> trimmed
        }
    }

    private fun completeAuthenticatedSession(
        phone: String,
        firebaseUid: String,
        toastHindi: String
    ) {
        cancelOtpResendTimer(clearLastPhone = true)
        val formattedPhone = normalizeIndianPhone(phone)
        val maskedHint = if (formattedPhone.length >= 4) "+91 ••••• ••${formattedPhone.takeLast(3)}" else ""
        val matchedCoordinator = _uiState.value.subAdminCoordinators.find {
            it.isActive && it.mobileNumber.filter { ch -> ch.isDigit() }.takeLast(10) == phone
        }
        val resolvedRole = if (matchedCoordinator != null && matchedCoordinator.adminRole != AdminRole.SUPER_ADMIN) {
            matchedCoordinator.adminRole
        } else {
            AdminRole.NONE
        }
        val resolvedState = matchedCoordinator?.stateHindi ?: _uiState.value.adminState
        val resolvedDistrict = matchedCoordinator?.districtHindi ?: _uiState.value.adminDistrict
        val hasAdminAccess = matchedCoordinator != null && resolvedRole != AdminRole.NONE

        val shouldGate = !hasAdminAccess
        if (shouldGate) {
            com.example.ui.components.SafeAdManager.isBioDataGateBlocked = true
        }
        _uiState.update {
            val updatedMember = it.currentUser.copy(
                uid = firebaseUid.ifBlank { it.currentUser.uid },
                publicPhoneIfAllowed = formattedPhone.ifBlank { it.currentUser.publicPhoneIfAllowed },
                maskedPhoneHint = maskedHint.ifBlank { it.currentUser.maskedPhoneHint },
                adminRole = resolvedRole,
                adminState = resolvedState,
                adminDistrict = resolvedDistrict
            )
            it.copy(
                isShowingLoginScreen = false,
                isOtpStep = false,
                isSendingOtp = false,
                isVerifyingOtp = false,
                isAdminLoginModeOnOtpScreen = false,
                loginError = null,
                loginStatusToastHindi = toastHindi,
                firebaseAuthUid = firebaseUid,
                firebaseAuthPhoneOrEmail = formattedPhone.ifBlank { "+91$phone" },
                isAdminLoggedIn = hasAdminAccess || it.isAdminLoggedIn,
                isShowingAdminDashboard = hasAdminAccess,
                adminRole = resolvedRole,
                adminState = resolvedState,
                adminDistrict = resolvedDistrict,
                hasJustCompletedOtpLogin = shouldGate,
                isFetchingUserProfileAfterAuth = shouldGate,
                userProfileFetchFailed = false,
                userProfileFetchErrorHindi = null,
                isMandatoryBioDataGateActive = false,
                showPostLoginBioDataModal = false,
                isCurrentAuthPhoneVerified = true,
                bioDataValidationError = null,
                currentUser = updatedMember,
                statusBannerMessage = when {
                    matchedCoordinator != null -> "👑 जय माता जसमा! ${resolvedRole.hindiBadge} (${matchedCoordinator.leaderNameHindi}) पैनल में आपका स्वागत है।"
                    else -> toastHindi
                }
            )
        }

        // Persist the OTP mobile number to Firestore /users/{uid} immediately
        val repo = firebaseRepo
        if (repo != null && firebaseUid.isNotBlank() && formattedPhone.isNotBlank()) {
            viewModelScope.launch {
                val firebaseUser = runCatching { Firebase.auth.currentUser }.getOrNull()
                repo.syncAuthPhoneNumberIfPresent(
                    uid = firebaseUid,
                    phoneNumber = formattedPhone,
                    displayName = firebaseUser?.displayName ?: _uiState.value.currentUser.fullName,
                    email = firebaseUser?.email
                )
            }
        }

        if (shouldGate) {
            checkAndFetchUserProfileAfterAuth(firebaseUid, forceRefresh = true)
        }
    }

    fun onGoogleSignInAuthenticated(uid: String, displayName: String?, email: String?) {
        cancelOtpResendTimer(clearLastPhone = true)
        val shouldGate = !_uiState.value.isShowingAdminDashboard &&
            uid != AUTHORIZED_SUPER_ADMIN_UID
        if (shouldGate) {
            com.example.ui.components.SafeAdManager.isBioDataGateBlocked = true
        }
        _uiState.update { state ->
            val updatedName = if (!displayName.isNullOrBlank()) displayName else state.currentUser.fullName
            val updatedMember = state.currentUser.copy(uid = uid, fullName = updatedName)
            state.copy(
                isShowingLoginScreen = false,
                isOtpStep = false,
                isSendingOtp = false,
                isVerifyingOtp = false,
                isAdminLoginModeOnOtpScreen = false,
                loginError = null,
                firebaseAuthUid = uid,
                firebaseAuthPhoneOrEmail = email ?: uid,
                hasJustCompletedOtpLogin = shouldGate,
                isFetchingUserProfileAfterAuth = shouldGate,
                userProfileFetchFailed = false,
                userProfileFetchErrorHindi = null,
                isMandatoryBioDataGateActive = false,
                showPostLoginBioDataModal = false,
                isCurrentAuthPhoneVerified = false,
                bioDataValidationError = null,
                currentUser = updatedMember,
                statusBannerMessage = "✅ Google अकाउंट (${email ?: updatedName}) से सफलतापूर्वक साइन-इन हो गया!"
            )
        }
        if (shouldGate) {
            checkAndFetchUserProfileAfterAuth(uid, forceRefresh = true)
        }
    }

    fun checkAndFetchUserProfileAfterAuthIfNeeded(
        context: android.content.Context,
        uid: String
    ) {
        if (uid.isBlank()) return
        appContextRef = context.applicationContext
        // Do not block Super Admin portal access, and never force Admin dashboard back open after exiting to user app
        if (uid == AUTHORIZED_SUPER_ADMIN_UID || _uiState.value.isShowingAdminDashboard) {
            bioDataGateCheckedUid = uid
            com.example.ui.components.SafeAdManager.isBioDataGateBlocked = false
            if (hasAdminExitedToUserApp(context, uid)) {
                _uiState.update { state ->
                    if (state.isShowingAdminDashboard) {
                        state.copy(isShowingAdminDashboard = false)
                    } else {
                        state
                    }
                }
            }
            return
        }
        if (bioDataGateCheckedUid == uid || _uiState.value.isFetchingUserProfileAfterAuth) return
        checkAndFetchUserProfileAfterAuth(uid, forceRefresh = false)
    }

    fun checkAndFetchUserProfileAfterAuth(uid: String, forceRefresh: Boolean = true) {
        if (uid.isBlank()) return
        if (!forceRefresh && bioDataGateCheckedUid == uid) return
        if (uid == AUTHORIZED_SUPER_ADMIN_UID || _uiState.value.isShowingAdminDashboard) {
            bioDataGateCheckedUid = uid
            com.example.ui.components.SafeAdManager.isBioDataGateBlocked = false
            val keepDashboardHidden = hasAdminExitedToUserApp(appContextRef, uid) || !_uiState.value.isShowingAdminDashboard
            _uiState.update {
                it.copy(
                    isShowingAdminDashboard = if (keepDashboardHidden) false else it.isShowingAdminDashboard,
                    isFetchingUserProfileAfterAuth = false,
                    userProfileFetchFailed = false,
                    userProfileFetchErrorHindi = null,
                    isMandatoryBioDataGateActive = false,
                    showPostLoginBioDataModal = false
                )
            }
            return
        }

        bioDataGateFetchJob?.cancel()
        com.example.ui.components.SafeAdManager.isBioDataGateBlocked = true
        _uiState.update {
            it.copy(
                isFetchingUserProfileAfterAuth = true,
                userProfileFetchFailed = false,
                userProfileFetchErrorHindi = null,
                isMandatoryBioDataGateActive = false,
                showPostLoginBioDataModal = false,
                isShowingLoginScreen = false,
                firebaseAuthUid = uid
            )
        }
        bioDataGateFetchJob = viewModelScope.launch {
            val repo = firebaseRepo ?: appContextRef?.let { runCatching { ensureRepo(it) }.getOrNull() }
            if (repo == null || !repo.isFirebaseAvailable()) {
                com.example.ui.components.SafeAdManager.isBioDataGateBlocked = true
                _uiState.update {
                    it.copy(
                        isFetchingUserProfileAfterAuth = false,
                        userProfileFetchFailed = true,
                        userProfileFetchErrorHindi = "इंटरनेट या सर्वर से कनेक्शन स्थापित नहीं हो सका। कृपया पुनः प्रयास करें।",
                        isMandatoryBioDataGateActive = false,
                        firebaseAuthUid = uid
                    )
                }
                return@launch
            }

            val result = repo.fetchUserProfileOnce(uid)
            if (result.isSuccess) {
                bioDataGateCheckedUid = uid
                val profile = result.getOrNull()
                val firebaseUser = runCatching { Firebase.auth.currentUser }.getOrNull()
                val authPhoneNumber = firebaseUser?.phoneNumber?.trim().orEmpty()
                val isPhoneVerified = authPhoneNumber.isNotBlank() ||
                    firebaseUser?.providerData?.any { it.providerId == "phone" } == true

                val prefilledPhone = authPhoneNumber.ifBlank {
                    profile?.publicPhoneIfAllowed.orEmpty()
                }.ifBlank {
                    _uiState.value.currentUser.publicPhoneIfAllowed
                }
                val prefilledName = profile?.fullName?.takeIf { it.isNotBlank() && it != "समाज सदस्य" }
                    ?: firebaseUser?.displayName?.takeIf { it.isNotBlank() }
                    ?: _uiState.value.currentUser.fullName

                val resolvedUser = (profile ?: _uiState.value.currentUser.copy(uid = uid)).copy(
                    uid = uid,
                    fullName = prefilledName,
                    publicPhoneIfAllowed = prefilledPhone,
                    maskedPhoneHint = if (prefilledPhone.length >= 4) "+91 ••••• ••${prefilledPhone.takeLast(3)}" else profile?.maskedPhoneHint.orEmpty()
                )
                val isComplete = profile != null && isBioDataComplete(resolvedUser)

                _uiState.update { state ->
                    val hasAdmin = state.isShowingAdminDashboard || state.adminRole == AdminRole.SUPER_ADMIN
                    val gateActive = !hasAdmin && !isComplete
                    com.example.ui.components.SafeAdManager.isBioDataGateBlocked = gateActive
                    state.copy(
                        isFetchingUserProfileAfterAuth = false,
                        userProfileFetchFailed = false,
                        userProfileFetchErrorHindi = null,
                        isMandatoryBioDataGateActive = gateActive,
                        isCurrentAuthPhoneVerified = isPhoneVerified,
                        currentUser = resolvedUser,
                        firebaseAuthUid = uid,
                        showPostLoginBioDataModal = gateActive,
                        hasJustCompletedOtpLogin = gateActive
                    )
                }
            } else {
                com.example.ui.components.SafeAdManager.isBioDataGateBlocked = true
                _uiState.update {
                    it.copy(
                        isFetchingUserProfileAfterAuth = false,
                        userProfileFetchFailed = true,
                        userProfileFetchErrorHindi = "प्रोफ़ाइल जानकारी लोड करने में त्रुटि आई। कृपया अपना इंटरनेट कनेक्शन जांचकर पुनः प्रयास करें।",
                        isMandatoryBioDataGateActive = false
                    )
                }
            }
        }
    }

    fun retryUserProfileFetchAfterAuth() {
        val uid = _uiState.value.firebaseAuthUid.orEmpty()
            .ifBlank { runCatching { Firebase.auth.currentUser?.uid }.getOrNull().orEmpty() }
        if (uid.isNotBlank()) {
            checkAndFetchUserProfileAfterAuth(uid, forceRefresh = true)
        }
    }

    fun saveMandatoryBioData(
        fullName: String,
        photoUrl: String,
        age: Int,
        gender: MemberGender,
        state: String,
        district: String,
        tehsil: String,
        areaType: AreaType,
        areaName: String,
        mobileNumber: String
    ) {
        if (_uiState.value.isSavingBioData) return
        val uid = _uiState.value.firebaseAuthUid.orEmpty()
            .ifBlank { runCatching { Firebase.auth.currentUser?.uid }.getOrNull().orEmpty() }
        if (uid.isBlank()) return

        _uiState.update { it.copy(isSavingBioData = true, bioDataValidationError = null) }

        viewModelScope.launch {
            val repo = firebaseRepo ?: appContextRef?.let { runCatching { ensureRepo(it) }.getOrNull() }
            if (repo == null) {
                _uiState.update {
                    it.copy(
                        isSavingBioData = false,
                        bioDataValidationError = "सर्वर से संपर्क नहीं हो पा रहा है। कृपया पुनः प्रयास करें।"
                    )
                }
                return@launch
            }

            // Never persist a local content:// or file:// URI to Firestore.
            // Upload to Firebase Storage first, with compressed JPEG Base64 fallback (< 240KB).
            val trimmedPhoto = photoUrl.trim()
            val finalPhotoUrl = if (trimmedPhoto.startsWith("content://") || trimmedPhoto.startsWith("file://")) {
                val uploadResult = runCatching {
                    repo.uploadMediaToStorage(
                        localUri = android.net.Uri.parse(trimmedPhoto),
                        folder = "profile_photos",
                        uid = uid
                    )
                }.getOrElse { Result.failure(it) }
                if (uploadResult.isFailure || uploadResult.getOrNull().isNullOrBlank()) {
                    _uiState.update {
                        it.copy(
                            isSavingBioData = false,
                            bioDataValidationError = "❌ प्रोफ़ाइल फोटो अपलोड नहीं हो सकी। कृपया इंटरनेट जांचें या दूसरी फोटो चुनें।"
                        )
                    }
                    return@launch
                }
                uploadResult.getOrThrow()
            } else {
                trimmedPhoto
            }

            val firebaseUser = runCatching { Firebase.auth.currentUser }.getOrNull()
            val authPhone = firebaseUser?.phoneNumber?.trim().orEmpty()
            val resolvedMobile = if (authPhone.isNotBlank()) {
                normalizeIndianPhone(authPhone)
            } else {
                normalizeIndianPhone(mobileNumber)
            }

            val currentMember = _uiState.value.currentUser.copy(
                uid = uid,
                fullName = fullName.trim(),
                photoStatusLabel = finalPhotoUrl,
                avatarStyleId = 4,
                age = age,
                gender = gender,
                genderLocked = gender != MemberGender.UNSPECIFIED,
                state = state.trim(),
                district = district.trim(),
                tehsilOrCity = tehsil.trim(),
                villageOrWard = areaName.trim(),
                areaType = areaType,
                publicPhoneIfAllowed = resolvedMobile,
                maskedPhoneHint = if (resolvedMobile.length >= 4) "+91 ••••• ••${resolvedMobile.takeLast(3)}" else "",
                profileCompleted = true
            )

            val result = repo.upsertUserProfileAndDirectory(
                uid = uid,
                member = currentMember,
                email = firebaseUser?.email,
                bloodGroup = _uiState.value.currentUserBloodGroup,
                isActiveDonor = _uiState.value.isCurrentUserActiveDonor,
                allowBloodCall = _uiState.value.currentUserAllowBloodCall,
                authPhoneFallback = resolvedMobile
            )

            if (result.isSuccess) {
                appContextRef?.let { ctx ->
                    com.example.utils.AppAnalyticsTracker.trackNewSignup(ctx, uid)
                }
                bioDataGateCheckedUid = uid
                com.example.ui.components.SafeAdManager.isBioDataGateBlocked = false
                _uiState.update {
                    it.copy(
                        isSavingBioData = false,
                        isMandatoryBioDataGateActive = false,
                        showPostLoginBioDataModal = false,
                        hasJustCompletedOtpLogin = false,
                        bioDataValidationError = null,
                        currentUser = currentMember,
                        statusBannerMessage = "✅ प्रोफ़ाइल पंजीकरण सफल! जय माता जसमा 🙏"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isSavingBioData = false,
                        bioDataValidationError = "❌ सहेजने में विफल: ${result.exceptionOrNull()?.localizedMessage ?: "कृपया पुनः प्रयास करें"}"
                    )
                }
            }
        }
    }

    private fun isBioDataIncomplete(member: SamajMember): Boolean {
        val hasValidPhone = com.example.ui.components.MobileNumberValidator.isValid(member.publicPhoneIfAllowed)
        val hasRealName = member.fullName.trim().length >= 2 && member.fullName.trim() != "समाज सदस्य"
        val hasGender = member.gender != MemberGender.UNSPECIFIED
        val hasLocation = member.state.trim().isNotBlank() && member.district.trim().isNotBlank()
        return !hasValidPhone || !hasRealName || !hasGender || !hasLocation
    }

    fun onGoogleSignInError(errorHindi: String) {
        pendingOpenAdminDashboardAfterAuth = false
        _uiState.update {
            it.copy(
                isAuthenticatingAdminEmail = false,
                loginError = "⚠️ Google Sign-In: $errorHindi"
            )
        }
    }

    fun resetOtpStep() {
        _uiState.update {
            it.copy(
                isOtpStep = false,
                isSendingOtp = false,
                isVerifyingOtp = false,
                isAdminLoginModeOnOtpScreen = false,
                loginOtpInput = "",
                loginError = null,
                loginStatusToastHindi = null
            )
        }
    }

    /**
     * Marks that the upcoming authentication originated from the Super Admin Portal,
     * so AdminDashboardScreen opens immediately upon verified admin sign-in.
     */
    fun markPendingAdminDashboardOpen() {
        pendingOpenAdminDashboardAfterAuth = true
        setAdminExitedToUserApp(exited = false)
    }

    /**
     * Opens the dedicated Super Admin Email + Password login dialog without restricting normal member login.
     */
    fun activateSuperAdminLoginOnOtpScreen() {
        _uiState.update {
            it.copy(
                isAdminLoginModeOnOtpScreen = false,
                showAdminEmailLoginDialog = true,
                adminEmailAuthError = null,
                loginError = null
            )
        }
    }

    /**
     * Verifies Super Admin role dynamically via Firebase Auth + Named Firestore DB.
     */
    fun authenticateSuperAdminRoot(phoneInput: String, otpInput: String) {
        verifyCurrentGoogleUserAsAdmin()
    }

    fun setAdminLoginEmail(email: String) {
        _uiState.update { it.copy(adminLoginEmailInput = email, adminEmailAuthError = null) }
    }

    fun setAdminLoginPassword(password: String) {
        _uiState.update { it.copy(adminLoginPasswordInput = password, adminEmailAuthError = null) }
    }

    fun setShowAdminEmailLoginDialog(show: Boolean) {
        if (!show) {
            pendingOpenAdminDashboardAfterAuth = false
        }
        _uiState.update {
            it.copy(
                showAdminEmailLoginDialog = show,
                adminEmailAuthError = null,
                isAuthenticatingAdminEmail = if (!show) false else it.isAuthenticatingAdminEmail,
                adminLoginEmailInput = "",
                adminLoginPasswordInput = ""
            )
        }
    }

    fun dismissAdminEmailAuthError() {
        _uiState.update { it.copy(adminEmailAuthError = null) }
    }

    /**
     * Authoritative Super Admin verification via signed-in Firebase account & named Firestore rules.
     * Enforces strict 4-condition check:
     * 1. Firebase Auth authenticated session
     * 2. UID == "6H9FiZlPbmd6PTg3RrJ54hljcSC2"
     * 3. Email == "gopalmalak71@gmail.com"
     * 4. Firestore "admin_config/super_admin" isActive == true & role == "Super Admin"
     */
    fun verifyCurrentGoogleUserAsAdmin(context: android.content.Context? = null) {
        if (context != null) {
            SamajApplication.ensureFirebaseInitialized(context)
        }
        val currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()
        val repo = if (context != null) runCatching { ensureRepo(context) }.getOrNull() else firebaseRepo
        if (currentUser == null || repo == null) {
            _uiState.update {
                it.copy(
                    isAuthenticatingAdminEmail = false,
                    adminEmailAuthError = "कृपया अपना अधिकृत सुपर एडमिन ईमेल और पासवर्ड दर्ज करें या अपने अधिकृत Google खाते से साइन-इन करें।"
                )
            }
            return
        }

        val cleanUid = currentUser.uid.trim()
        val cleanEmail = currentUser.email?.trim()?.lowercase().orEmpty()

        // Anti-hack check: Reject unauthorized users immediately
        if (cleanUid != AUTHORIZED_SUPER_ADMIN_UID || !cleanEmail.equals(AUTHORIZED_SUPER_ADMIN_EMAIL, ignoreCase = true)) {
            pendingOpenAdminDashboardAfterAuth = false
            _uiState.update {
                it.copy(
                    isAuthenticatingAdminEmail = false,
                    adminEmailAuthError = "⛔ अस्वीकृत! यह Google खाता (${currentUser.email}) सुपर एडमिन के रूप में अधिकृत नहीं है। केवल अधिकृत सुपर एडमिन ही यह पैनल खोल सकते हैं।"
                )
            }
            return
        }

        _uiState.update { it.copy(isAuthenticatingAdminEmail = true, adminEmailAuthError = null) }
        viewModelScope.launch {
            when (val checkResult = repo.checkAdminPrivilegeDetailed(cleanUid, cleanEmail)) {
                is AdminPrivilegeCheckResult.Authorized -> {
                    if (checkResult.role == AdminRole.SUPER_ADMIN) {
                        pendingOpenAdminDashboardAfterAuth = false
                        attachAdminOnlyListeners(repo)
                        _grantSuperAdminSession(
                            adminIdentifier = currentUser.email ?: currentUser.uid,
                            role = checkResult.role,
                            stateHindi = checkResult.stateHindi,
                            districtHindi = checkResult.districtHindi,
                            message = "🛡️ मुख्य प्रशासक प्रमाणित! सुपर एडमिन कंट्रोल पैनल सक्रिय है।"
                        )
                    } else {
                        pendingOpenAdminDashboardAfterAuth = false
                        _uiState.update {
                            it.copy(
                                isAuthenticatingAdminEmail = false,
                                adminEmailAuthError = "⛔ अस्वीकृत! यह खाता सुपर एडमिन के रूप में अधिकृत नहीं है।"
                            )
                        }
                    }
                }
                is AdminPrivilegeCheckResult.FirestoreReadError -> {
                    pendingOpenAdminDashboardAfterAuth = false
                    _uiState.update {
                        it.copy(
                            isAuthenticatingAdminEmail = false,
                            adminEmailAuthError = checkResult.errorHindi
                        )
                    }
                }
                is AdminPrivilegeCheckResult.Unauthorized -> {
                    pendingOpenAdminDashboardAfterAuth = false
                    _uiState.update {
                        it.copy(
                            isAuthenticatingAdminEmail = false,
                            adminEmailAuthError = checkResult.reasonHindi
                        )
                    }
                }
            }
        }
    }

    /**
     * Dedicated Super Admin Email + Password login flow via Firebase Auth + Firestore Admin Verification.
     * Enforces strict 4-condition check:
     * 1. Firebase Auth authenticated session
     * 2. UID == "6H9FiZlPbmd6PTg3RrJ54hljcSC2"
     * 3. Email == "gopalmalak71@gmail.com"
     * 4. Firestore "admin_config/super_admin" isActive == true & role == "Super Admin"
     */
    fun authenticateSuperAdminWithEmailAndPassword(
        context: android.content.Context? = null,
        emailInput: String = _uiState.value.adminLoginEmailInput,
        passwordInput: String = _uiState.value.adminLoginPasswordInput
    ) {
        val cleanEmail = emailInput.trim()

        val nowMillis = System.currentTimeMillis()
        if (nowMillis < adminLoginLockedUntilMillis) {
            val remainingSec = ((adminLoginLockedUntilMillis - nowMillis) / 1000L).coerceAtLeast(1L)
            _uiState.update {
                it.copy(
                    isAuthenticatingAdminEmail = false,
                    adminEmailAuthError = "⏳ सुरक्षा लॉक: बहुत अधिक विफल प्रयासों के कारण एडमिन लॉगिन ${remainingSec}s के लिए अस्थायी रूप से रोका गया है।"
                )
            }
            return
        }

        if (cleanEmail.isBlank()) {
            _uiState.update {
                it.copy(
                    isAuthenticatingAdminEmail = false,
                    adminEmailAuthError = "कृपया अपना अधिकृत सुपर एडमिन ईमेल दर्ज करें।"
                )
            }
            return
        }

        val emailPattern = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        if (!emailPattern.matches(cleanEmail)) {
            _uiState.update {
                it.copy(
                    isAuthenticatingAdminEmail = false,
                    adminEmailAuthError = "कृपया सही ईमेल फॉर्मेट दर्ज करें (उदा. name@gmail.com)।"
                )
            }
            return
        }

        if (passwordInput.isBlank()) {
            _uiState.update {
                it.copy(
                    isAuthenticatingAdminEmail = false,
                    adminEmailAuthError = "कृपया पासवर्ड दर्ज करें।"
                )
            }
            return
        }

        if (passwordInput.length < 6) {
            _uiState.update {
                it.copy(
                    isAuthenticatingAdminEmail = false,
                    adminEmailAuthError = "कृपया कम से कम 6 अक्षरों का पासवर्ड दर्ज करें।"
                )
            }
            return
        }

        // Anti-hack check: Only the authorized super admin email can initiate super admin login
        if (!cleanEmail.equals(AUTHORIZED_SUPER_ADMIN_EMAIL, ignoreCase = true)) {
            adminFailedLoginAttempts += 1
            if (adminFailedLoginAttempts >= ADMIN_MAX_LOGIN_ATTEMPTS) {
                adminLoginLockedUntilMillis = System.currentTimeMillis() + ADMIN_LOCKOUT_MILLIS
                adminFailedLoginAttempts = 0
            }
            _uiState.update {
                it.copy(
                    isAuthenticatingAdminEmail = false,
                    adminEmailAuthError = "⛔ अस्वीकृत! यह ईमेल सुपर एडमिन के रूप में अधिकृत नहीं है। सामान्य सदस्य लॉगिन के लिए मुख्य स्क्रीन का उपयोग करें।"
                )
            }
            return
        }

        if (context != null) {
            SamajApplication.ensureFirebaseInitialized(context)
        }

        val wasPreviouslySignedIn = runCatching { Firebase.auth.currentUser != null }.getOrDefault(false)
        pendingOpenAdminDashboardAfterAuth = true
        _uiState.update {
            it.copy(
                isAuthenticatingAdminEmail = true,
                adminEmailAuthError = null
            )
        }

        viewModelScope.launch {
            try {
                val authResult = Firebase.auth
                    .signInWithEmailAndPassword(cleanEmail, passwordInput)
                    .await()
                val signedInUser = authResult.user
                if (signedInUser == null) {
                    pendingOpenAdminDashboardAfterAuth = false
                    _uiState.update {
                        it.copy(
                            isAuthenticatingAdminEmail = false,
                            adminEmailAuthError = "❌ Firebase प्रमाणीकरण पूरा नहीं हो सका। कृपया पुनः प्रयास करें।"
                        )
                    }
                    return@launch
                }

                val signedInUid = signedInUser.uid.trim()
                val signedInEmail = signedInUser.email?.trim()?.lowercase().orEmpty()

                // Anti-hack check: UID and Email must match authorized super admin credentials
                if (signedInUid != AUTHORIZED_SUPER_ADMIN_UID || !signedInEmail.equals(AUTHORIZED_SUPER_ADMIN_EMAIL, ignoreCase = true)) {
                    pendingOpenAdminDashboardAfterAuth = false
                    runCatching { Firebase.auth.signOut() }
                    _uiState.update {
                        it.copy(
                            isAuthenticatingAdminEmail = false,
                            adminEmailAuthError = "⛔ सुरक्षा अलर्ट: यूज़र UID या ईमेल अधिकृत सुपर एडमिन क्रेडेंशियल से मेल नहीं खाता। एक्सेस तुरंत ब्लॉक कर दिया गया है।"
                        )
                    }
                    return@launch
                }

                val repo = if (context != null) ensureRepo(context) else firebaseRepo
                if (repo == null) {
                    pendingOpenAdminDashboardAfterAuth = false
                    _uiState.update {
                        it.copy(
                            isAuthenticatingAdminEmail = false,
                            adminEmailAuthError = "❌ डेटाबेस कनेक्शन तैयार नहीं है। कृपया पुनः प्रयास करें।"
                        )
                    }
                    return@launch
                }

                // Strict Firestore Verification in path admin_config/super_admin
                when (val checkResult = repo.checkAdminPrivilegeDetailed(signedInUid, signedInEmail)) {
                    is AdminPrivilegeCheckResult.Authorized -> {
                        if (checkResult.role == AdminRole.SUPER_ADMIN) {
                            pendingOpenAdminDashboardAfterAuth = false
                            attachAdminOnlyListeners(repo)
                            _grantSuperAdminSession(
                                adminIdentifier = signedInUser.email ?: cleanEmail,
                                role = checkResult.role,
                                stateHindi = checkResult.stateHindi,
                                districtHindi = checkResult.districtHindi,
                                message = "🛡️ सुपर एडमिन लॉगिन सफल! (${signedInUser.email ?: cleanEmail}) — कंट्रोल पैनल सक्रिय है।"
                            )
                        } else {
                            pendingOpenAdminDashboardAfterAuth = false
                            if (!wasPreviouslySignedIn) {
                                runCatching { Firebase.auth.signOut() }
                            }
                            _uiState.update {
                                it.copy(
                                    isAuthenticatingAdminEmail = false,
                                    showAdminEmailLoginDialog = true,
                                    adminEmailAuthError = "⛔ अस्वीकृत! यह खाता सुपर एडमिन के रूप में अधिकृत नहीं है।"
                                )
                            }
                        }
                    }
                    is AdminPrivilegeCheckResult.FirestoreReadError -> {
                        pendingOpenAdminDashboardAfterAuth = false
                        // Show clear Firestore read/permission error instead of fake UID/email mismatch
                        _uiState.update {
                            it.copy(
                                isAuthenticatingAdminEmail = false,
                                showAdminEmailLoginDialog = true,
                                adminEmailAuthError = checkResult.errorHindi
                            )
                        }
                    }
                    is AdminPrivilegeCheckResult.Unauthorized -> {
                        pendingOpenAdminDashboardAfterAuth = false
                        if (!wasPreviouslySignedIn) {
                            runCatching { Firebase.auth.signOut() }
                        }
                        _uiState.update {
                            it.copy(
                                isAuthenticatingAdminEmail = false,
                                showAdminEmailLoginDialog = true,
                                adminEmailAuthError = checkResult.reasonHindi
                            )
                        }
                    }
                }
            } catch (e: FirebaseAuthInvalidUserException) {
                pendingOpenAdminDashboardAfterAuth = false
                adminFailedLoginAttempts += 1
                if (adminFailedLoginAttempts >= ADMIN_MAX_LOGIN_ATTEMPTS) {
                    adminLoginLockedUntilMillis = System.currentTimeMillis() + ADMIN_LOCKOUT_MILLIS
                    adminFailedLoginAttempts = 0
                }
                _uiState.update {
                    it.copy(
                        isAuthenticatingAdminEmail = false,
                        adminEmailAuthError = "❌ Firebase Auth त्रुटि (${e.errorCode}): यह ईमेल खाता Firebase Auth में पंजीकृत नहीं है।"
                    )
                }
            } catch (e: FirebaseAuthInvalidCredentialsException) {
                pendingOpenAdminDashboardAfterAuth = false
                adminFailedLoginAttempts += 1
                if (adminFailedLoginAttempts >= ADMIN_MAX_LOGIN_ATTEMPTS) {
                    adminLoginLockedUntilMillis = System.currentTimeMillis() + ADMIN_LOCKOUT_MILLIS
                    adminFailedLoginAttempts = 0
                }
                _uiState.update {
                    it.copy(
                        isAuthenticatingAdminEmail = false,
                        adminEmailAuthError = "❌ Firebase Auth त्रुटि (${e.errorCode}): ईमेल या पासवर्ड गलत है।"
                    )
                }
            } catch (e: FirebaseAuthException) {
                pendingOpenAdminDashboardAfterAuth = false
                val msg = if (e.errorCode.equals("ERROR_OPERATION_NOT_ALLOWED", ignoreCase = true)) {
                    "⚠️ Firebase Console → Authentication → Sign-in method में 'Email/Password' विकल्प सक्षम करें, या नीचे Google से सुपर एडमिन सत्यापित करें। (${e.errorCode})"
                } else {
                    "❌ Firebase Auth त्रुटि (${e.errorCode}): ${e.localizedMessage ?: "सुपर एडमिन लॉगिन विफल"}"
                }
                _uiState.update {
                    it.copy(
                        isAuthenticatingAdminEmail = false,
                        adminEmailAuthError = msg
                    )
                }
            } catch (e: Exception) {
                pendingOpenAdminDashboardAfterAuth = false
                Log.e(TAG, "Super Admin email/password login failed", e)
                _uiState.update {
                    it.copy(
                        isAuthenticatingAdminEmail = false,
                        adminEmailAuthError = "❌ सुपर एडमिन लॉगिन त्रुटि: ${e.localizedMessage ?: e.message ?: "कृपया इंटरनेट और क्रेडेंशियल जाँचें"}"
                    )
                }
            }
        }
    }

    private fun _grantSuperAdminSession(
        adminIdentifier: String,
        role: AdminRole = AdminRole.SUPER_ADMIN,
        stateHindi: String = "संपूर्ण भारत (All India)",
        districtHindi: String = "समस्त जिले (All Districts)",
        message: String
    ) {
        cancelOtpResendTimer(clearLastPhone = true)
        adminFailedLoginAttempts = 0
        adminLoginLockedUntilMillis = 0L
        val effectiveRole = if (role == AdminRole.NONE) AdminRole.SUPER_ADMIN else role
        val resolvedState = stateHindi.ifBlank { "संपूर्ण भारत (All India)" }
        val resolvedDistrict = districtHindi.ifBlank { "समस्त जिले (All Districts)" }
        val currentUid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
        setAdminExitedToUserApp(exited = false, uid = currentUid)
        _uiState.update {
            it.copy(
                isAuthenticatingAdminEmail = false,
                adminEmailAuthError = null,
                adminLoginEmailInput = "",
                adminLoginPasswordInput = "",
                showAdminEmailLoginDialog = false,
                isAdminLoggedIn = true,
                isShowingAdminDashboard = true,
                adminRole = effectiveRole,
                adminState = resolvedState,
                adminDistrict = resolvedDistrict,
                firebaseAuthUid = currentUid ?: it.firebaseAuthUid,
                firebaseAuthPhoneOrEmail = adminIdentifier,
                verifiedSuperAdminUid = if (effectiveRole == AdminRole.SUPER_ADMIN && !currentUid.isNullOrBlank()) {
                    currentUid
                } else {
                    it.verifiedSuperAdminUid
                },
                currentUser = it.currentUser.copy(
                    adminRole = effectiveRole,
                    adminState = resolvedState,
                    adminDistrict = resolvedDistrict
                ),
                isShowingLoginScreen = false,
                isOtpStep = false,
                isAdminLoginModeOnOtpScreen = false,
                loginError = null,
                statusBannerMessage = message
            )
        }
    }

    /**
     * Switches between SUPER_ADMIN, STATE_ADMIN, and DISTRICT_ADMIN hierarchy views.
     * Strictly restricted to the authorized Super Admin.
     */
    fun switchAdminRoleView(
        role: AdminRole,
        stateHindi: String = _uiState.value.adminState,
        districtHindi: String = _uiState.value.adminDistrict
    ) {
        val currentAuthUid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
        val currentAuthEmail = runCatching { Firebase.auth.currentUser?.email?.trim()?.lowercase() }.getOrNull()
        val isSuperAdmin = _uiState.value.isAdminLoggedIn &&
                _uiState.value.adminRole == AdminRole.SUPER_ADMIN &&
                currentAuthUid == AUTHORIZED_SUPER_ADMIN_UID &&
                currentAuthEmail.equals(AUTHORIZED_SUPER_ADMIN_EMAIL, ignoreCase = true)

        if (!isSuperAdmin) {
            Log.w("SamajViewModel", "Unauthorized attempt to switch admin hierarchy role")
            return
        }

        _uiState.update { state ->
            val effectiveRole = if (role == AdminRole.NONE) AdminRole.SUPER_ADMIN else role
            state.copy(
                isAdminLoggedIn = true,
                adminRole = effectiveRole,
                adminState = stateHindi,
                adminDistrict = districtHindi,
                currentUser = state.currentUser.copy(
                    adminRole = effectiveRole,
                    adminState = stateHindi,
                    adminDistrict = districtHindi
                ),
                statusBannerMessage = "👑 एडमिन पदानुक्रम मोड बदला गया: ${effectiveRole.hindiBadge} (${if (effectiveRole == AdminRole.DISTRICT_ADMIN) "$districtHindi, $stateHindi" else stateHindi})"
            )
        }
    }

    fun setShowAdminDashboard(show: Boolean) {
        val currentAuthUid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
        val currentAuthEmail = runCatching { Firebase.auth.currentUser?.email?.trim()?.lowercase() }.getOrNull()
        if (!show) {
            setAdminExitedToUserApp(exited = true, uid = currentAuthUid)
            _uiState.update { state -> state.copy(isShowingAdminDashboard = false) }
            return
        }

        val currentState = _uiState.value
        val isAuthorized = currentState.isAdminLoggedIn &&
                currentState.adminRole != AdminRole.NONE &&
                currentAuthUid != null &&
                (currentState.adminRole != AdminRole.SUPER_ADMIN || (currentAuthUid == AUTHORIZED_SUPER_ADMIN_UID && currentAuthEmail.equals(AUTHORIZED_SUPER_ADMIN_EMAIL, ignoreCase = true)))

        if (isAuthorized) {
            setAdminExitedToUserApp(exited = false, uid = currentAuthUid)
        }
        _uiState.update { state ->
            if (!isAuthorized) {
                // Keep normal member login unobstructed; verify admin privileges via Admin Portal dialog
                state.copy(
                    isShowingAdminDashboard = false,
                    showAdminEmailLoginDialog = true,
                    isAdminLoginModeOnOtpScreen = false,
                    adminLoginEmailInput = "",
                    adminLoginPasswordInput = "",
                    adminEmailAuthError = null
                )
            } else {
                state.copy(isShowingAdminDashboard = true)
            }
        }
    }

    fun logoutSuperAdmin() {
        setAdminExitedToUserApp(exited = false)
        _uiState.update {
            it.copy(
                isAdminLoggedIn = false,
                isShowingAdminDashboard = false,
                adminRole = AdminRole.NONE,
                currentUser = it.currentUser.copy(adminRole = AdminRole.NONE),
                statusBannerMessage = "एडमिन सत्र सुरक्षित रूप से लॉगआउट कर दिया गया है।"
            )
        }
    }

    fun selectAdminTab(tabIndex: Int) {
        _uiState.update { it.copy(selectedAdminTab = tabIndex.coerceIn(0, 5)) }
    }

    fun selectEnterpriseSectionFilter(filterIndex: Int) {
        _uiState.update { it.copy(selectedEnterpriseSectionFilter = filterIndex.coerceIn(0, 6)) }
    }

    // ========================================================================
    // HISTORY & KNOWLEDGE HUB ACTIONS (103-GEN LINEAGE + MAA JASMA)
    // ========================================================================
    fun selectHistorySection(index: Int) {
        _uiState.update { it.copy(selectedHistorySection = index) }
    }

    fun updateLineageSearchQuery(query: String) {
        _uiState.update { it.copy(lineageSearchQuery = query) }
    }

    fun selectLineageEraFilter(era: LineageEraPart?) {
        _uiState.update { state ->
            val updatedExpanded = if (era != null) state.expandedLineageEras + era else LineageEraPart.entries.toSet()
            state.copy(
                selectedLineageEra = era,
                expandedLineageEras = updatedExpanded
            )
        }
    }

    fun toggleLineageEraExpanded(era: LineageEraPart) {
        _uiState.update { state ->
            val current = state.expandedLineageEras
            val next = if (era in current) current - era else current + era
            state.copy(expandedLineageEras = next)
        }
    }

    fun adjustReaderFontScale(delta: Float) {
        _uiState.update {
            val next = (it.readerFontScale + delta).coerceIn(0.85f, 1.45f)
            it.copy(readerFontScale = next)
        }
    }

    fun openChapterDialog(chapter: HistoryChapter?) {
        _uiState.update { it.copy(activeChapterDialog = chapter) }
    }

    // ========================================================================
    // DIRECTORY SEARCH & CASCADING LOCATION FILTERS (LGD + CUSTOM)
    // ========================================================================
    fun getAvailableStates(): List<String> {
        val memberStates = _uiState.value.allMembers.map { it.state }.filter { it.isNotBlank() }
        return (LgdLocationRegistry.getStates() + memberStates).distinct()
    }

    fun getAvailableDistricts(state: String?): List<String> {
        if (state.isNullOrBlank()) return emptyList()
        val memberDistricts = _uiState.value.allMembers
            .filter { it.state == state }
            .map { it.district }
            .filter { it.isNotBlank() }
        return (LgdLocationRegistry.getDistricts(state) + memberDistricts).distinct()
    }

    fun getAvailableTehsilsOrCities(state: String?, district: String?, areaType: AreaType?): List<String> {
        if (state.isNullOrBlank() || district.isNullOrBlank()) return emptyList()
        val ruralBlocks = LgdLocationRegistry.getRuralBlocks(state, district)
        val urbanCities = LgdLocationRegistry.getUrbanCities(state, district)
        val memberTehsils = _uiState.value.allMembers
            .filter { it.state == state && it.district == district && (areaType == null || it.areaType == areaType) }
            .map { it.tehsilOrCity }
            .filter { it.isNotBlank() }
        val base = when (areaType) {
            AreaType.RURAL -> ruralBlocks
            AreaType.URBAN -> urbanCities
            null -> (ruralBlocks + urbanCities).distinct()
        }
        return (base + memberTehsils).distinct()
    }

    fun getAvailableVillages(state: String?, district: String?, tehsil: String?): List<String> {
        if (state.isNullOrBlank() || district.isNullOrBlank() || tehsil.isNullOrBlank()) return emptyList()
        val ruralVillages = LgdLocationRegistry.getRuralVillages(state, district, tehsil)
        val urbanWards = LgdLocationRegistry.getUrbanWards(state, district, tehsil)
        val memberVillages = _uiState.value.allMembers
            .filter { it.state == state && it.district == district && it.tehsilOrCity == tehsil }
            .map { it.villageOrWard }
            .filter { it.isNotBlank() }
        val preset = if (ruralVillages.isNotEmpty()) ruralVillages else urbanWards
        return (preset + memberVillages).distinct()
    }

    fun setDirectoryAreaFilter(areaType: AreaType?) {
        _uiState.update {
            it.copy(
                filterAreaType = areaType,
                filterTehsilOrCity = null,
                filterVillage = null
            )
        }
        scheduleDebouncedDirectoryFilter(debounceMs = 0L)
    }

    fun setDirectoryStateFilter(state: String?) {
        _uiState.update {
            it.copy(
                filterState = state,
                filterDistrict = null,
                filterTehsilOrCity = null,
                filterVillage = null
            )
        }
        scheduleDebouncedDirectoryFilter(debounceMs = 0L)
    }

    fun setDirectoryDistrictFilter(district: String?) {
        _uiState.update {
            it.copy(
                filterDistrict = district,
                filterTehsilOrCity = null,
                filterVillage = null
            )
        }
        scheduleDebouncedDirectoryFilter(debounceMs = 0L)
    }

    fun setDirectoryTehsilFilter(tehsilOrCity: String?) {
        _uiState.update {
            it.copy(
                filterTehsilOrCity = tehsilOrCity,
                filterVillage = null
            )
        }
        scheduleDebouncedDirectoryFilter(debounceMs = 0L)
    }

    fun setDirectoryVillageFilter(village: String?) {
        _uiState.update { it.copy(filterVillage = village) }
        scheduleDebouncedDirectoryFilter(debounceMs = 0L)
    }

    fun setDirectorySearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        scheduleDebouncedDirectoryFilter(debounceMs = 250L)
    }

    fun clearDirectoryFilters() {
        _uiState.update {
            it.copy(
                filterAreaType = null,
                filterState = null,
                filterDistrict = null,
                filterTehsilOrCity = null,
                filterVillage = null,
                searchQuery = ""
            )
        }
        scheduleDebouncedDirectoryFilter(debounceMs = 0L)
    }

    fun showMemberBioModal(member: SamajMember?) {
        if (member != null) {
            val stateNow = _uiState.value
            val isSuperAdmin = stateNow.isCurrentUserVerifiedSuperAdmin
            val viewerGender = stateNow.currentUser.gender
            if (!isSuperAdmin && member.uid != stateNow.currentUser.uid) {
                if (viewerGender == MemberGender.UNSPECIFIED || member.gender != viewerGender) {
                    _uiState.update {
                        it.copy(
                            selectedMemberBioModal = null,
                            statusBannerMessage = "🔒 गोपनीयता नियम: सामान्य सदस्य केवल अपने ही जेंडर का बायो-डेटा देख सकते हैं।"
                        )
                    }
                    return
                }
            }
        }
        _uiState.update { it.copy(selectedMemberBioModal = member) }
    }

    // ========================================================================
    // SECURE CHAT & GROUP MESSAGING ACTIONS
    // ========================================================================
    fun selectChatSubTab(index: Int) {
        _uiState.update { it.copy(selectedChatSubTab = index) }
    }

    fun focusPostById(postId: String?) {
        _uiState.update { it.copy(focusedPostId = postId) }
    }

    fun focusReelById(reelId: String?) {
        _uiState.update { it.copy(focusedReelId = reelId) }
    }

    fun handleNotificationDeepLink(type: String, targetId: String) {
        if (targetId.isBlank()) return
        when (type.trim().uppercase()) {
            SamajNotificationHelper.TYPE_CHAT -> {
                _uiState.update {
                    it.copy(
                        showSettingsScreen = false,
                        isShowingAdminDashboard = false,
                        activeServiceModule = null,
                        currentTab = MainTab.SECURE_CHAT,
                        selectedChatSubTab = 0,
                        activeChatRoomId = targetId
                    )
                }
                openChatRoom(targetId)
            }
            SamajNotificationHelper.TYPE_GROUP_CHAT -> {
                _uiState.update {
                    it.copy(
                        showSettingsScreen = false,
                        isShowingAdminDashboard = false,
                        activeServiceModule = null,
                        currentTab = MainTab.SECURE_CHAT,
                        selectedChatSubTab = 1,
                        activeChatRoomId = targetId
                    )
                }
                openChatRoom(targetId)
            }
            SamajNotificationHelper.TYPE_POST -> {
                _uiState.update {
                    it.copy(
                        showSettingsScreen = false,
                        isShowingAdminDashboard = false,
                        activeServiceModule = null,
                        currentTab = MainTab.HOME_HISTORY,
                        homeFeedMode = 0,
                        focusedPostId = targetId
                    )
                }
            }
            SamajNotificationHelper.TYPE_REEL -> {
                _uiState.update {
                    it.copy(
                        showSettingsScreen = false,
                        isShowingAdminDashboard = false,
                        activeServiceModule = null,
                        currentTab = MainTab.REELS,
                        focusedReelId = targetId
                    )
                }
            }
        }
    }

    fun openChatRoom(chatId: String?) {
        _uiState.update { it.copy(activeChatRoomId = chatId) }
        activeChatMessagesJob?.cancel()
        activeChatMessagesJob = null
        val repo = firebaseRepo
        if (!chatId.isNullOrBlank() && repo != null) {
            activeChatMessagesJob = viewModelScope.launch(safeSyncExceptionHandler) {
                repo.observeChatMessages(chatId).collect { liveMessages ->
                    _uiState.update { state ->
                        val updatedRooms = state.chatRooms.map { room ->
                            if (room.chatId == chatId) room.copy(messages = liveMessages) else room
                        }
                        state.copy(chatRooms = updatedRooms)
                    }
                    val viewerUid = _uiState.value.firebaseAuthUid?.takeIf { it.isNotBlank() }
                        ?: _uiState.value.currentUser.uid
                    if (viewerUid.isNotBlank()) {
                        val unseenIds = liveMessages
                            .filter { msg ->
                                msg.id.isNotBlank() &&
                                    msg.senderId.isNotBlank() &&
                                    msg.senderId != viewerUid &&
                                    viewerUid !in msg.seenByUids
                            }
                            .map { it.id }
                        if (unseenIds.isNotEmpty()) {
                            launchSafeSync {
                                repo.markChatMessagesAsSeen(
                                    roomId = chatId,
                                    viewerUid = viewerUid,
                                    messageIds = unseenIds
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun startOrOpenDirectChatWith(member: SamajMember) {
        val currentUser = _uiState.value.currentUser
        val existingRoom = _uiState.value.chatRooms.find {
            it.type == ChatRoomType.DIRECT_MESSAGE && it.peerMember?.uid == member.uid
        }

        if (existingRoom != null) {
            openChatRoom(existingRoom.chatId)
            _uiState.update {
                it.copy(
                    currentTab = MainTab.SECURE_CHAT,
                    selectedChatSubTab = 0,
                    activeChatRoomId = existingRoom.chatId,
                    selectedMemberBioModal = null
                )
            }
        } else {
            val sortedIds = listOf(currentUser.uid, member.uid).sorted()
            val newRoomId = "dm_${sortedIds[0]}_${sortedIds[1]}".replace(Regex("[^a-zA-Z0-9_.-]"), "_")
            val newRoom = ChatRoom(
                chatId = newRoomId,
                type = ChatRoomType.DIRECT_MESSAGE,
                title = member.fullName,
                subtitle = "${member.designation} • ${member.villageOrWard}, ${member.district}",
                regionBadge = member.district,
                peerMember = member,
                messages = emptyList()
            )
            _uiState.update {
                it.copy(
                    chatRooms = listOf(newRoom) + it.chatRooms,
                    currentTab = MainTab.SECURE_CHAT,
                    activeServiceModule = null,
                    selectedChatSubTab = 0,
                    activeChatRoomId = newRoomId,
                    selectedMemberBioModal = null
                )
            }
            val repo = firebaseRepo
            val uid = _uiState.value.firebaseAuthUid ?: currentUser.uid
            if (repo != null && uid.isNotBlank()) {
                viewModelScope.launch {
                    repo.ensureDirectChatRoom(uid, member).onSuccess { createdId ->
                        openChatRoom(createdId)
                    }
                }
            }
        }
    }

    /**
     * Immediately opens a 1-on-1 Secret Chat room with a specific Blood Donor from the Emergency Blood SOS screen.
     */
    fun startOrOpenDirectChatWithBloodDonor(donor: BloodDonorRecord) {
        val currentUser = _uiState.value.currentUser
        val cleanName = donor.donorName.replace(" (आप)", "").trim()
        val peerMember = _uiState.value.allMembers.find {
            it.uid == donor.memberId || it.fullName.contains(cleanName, ignoreCase = true)
        } ?: SamajMember(
            uid = donor.memberId,
            fullName = cleanName,
            gotraOrLineage = "ओड राजपूत रक्तदाता (${donor.bloodGroup.label})",
            age = donor.age,
            education = "सत्यापित समाज रक्तदाता",
            areaType = AreaType.URBAN,
            state = donor.state,
            district = donor.district,
            tehsilOrCity = donor.tehsil,
            villageOrWard = donor.cityOrVillage,
            workType = WorkType.OTHER,
            designation = "सक्रिय रक्तदाता (${donor.bloodGroup.label})",
            workLocation = "${donor.district}, ${donor.state}",
            allowDirectCall = donor.allowCall,
            allowWhatsApp = true,
            publicPhoneIfAllowed = donor.contactPhone,
            avatarStyleId = 1
        )

        val roomId = "dm_blood_${currentUser.uid}_${donor.id}"
        val existingRoom = _uiState.value.chatRooms.find {
            it.chatId == roomId || (it.type == ChatRoomType.DIRECT_MESSAGE && it.peerMember?.uid == peerMember.uid)
        }

        if (existingRoom != null) {
            _uiState.update {
                it.copy(
                    currentTab = MainTab.SECURE_CHAT,
                    activeServiceModule = null,
                    selectedChatSubTab = 0,
                    activeChatRoomId = existingRoom.chatId,
                    selectedMemberBioModal = null,
                    statusBannerMessage = "${donor.donorName} (${donor.bloodGroup.label}) के साथ गुप्त चैट कक्ष खुल गया है।"
                )
            }
        } else {
            val newRoom = ChatRoom(
                chatId = roomId,
                type = ChatRoomType.DIRECT_MESSAGE,
                title = "${donor.donorName} • 🩸 ${donor.bloodGroup.label}",
                subtitle = "रक्तदाता • ${donor.cityOrVillage}, ${donor.district} (${donor.state})",
                regionBadge = donor.bloodGroup.label,
                peerMember = peerMember,
                messages = listOf(
                    ChatMessage(
                        id = "sos_chat_${System.currentTimeMillis()}",
                        senderId = currentUser.uid,
                        senderName = currentUser.fullName,
                        text = "जय माता जसमा जी की ${cleanName} जी! आपातकालीन रक्तदान SOS डायरेक्टरी से संपर्क कर रहा हूँ। ब्लड ग्रुप ${donor.bloodGroup.label} (${donor.district}) हेतु आपकी सहायता चाहिए।",
                        timeLabel = "अभी"
                    )
                )
            )
            _uiState.update {
                it.copy(
                    chatRooms = listOf(newRoom) + it.chatRooms,
                    currentTab = MainTab.SECURE_CHAT,
                    activeServiceModule = null,
                    selectedChatSubTab = 0,
                    activeChatRoomId = roomId,
                    selectedMemberBioModal = null,
                    statusBannerMessage = "${donor.donorName} (${donor.bloodGroup.label}) के साथ 1-on-1 गुप्त चैट शुरू हो गई है।"
                )
            }
        }
    }

    /**
     * Immediately opens a 1-on-1 Secret Chat room with a Matrimony candidate's guardian.
     */
    fun startOrOpenDirectChatWithMatrimonyGuardian(profile: MatrimonyProfile) {
        val currentUser = _uiState.value.currentUser
        val roomId = "dm_matrimony_${currentUser.uid}_${profile.id}"
        val existingRoom = _uiState.value.chatRooms.find { it.chatId == roomId }
        if (existingRoom != null) {
            _uiState.update {
                it.copy(
                    currentTab = MainTab.SECURE_CHAT,
                    activeServiceModule = null,
                    selectedChatSubTab = 0,
                    activeChatRoomId = existingRoom.chatId
                )
            }
        } else {
            val peerMember = SamajMember(
                uid = "guardian_${profile.id}",
                fullName = "${profile.candidateName} (${profile.guardianRelation})",
                gotraOrLineage = "स्वगोत्र: ${profile.gotra} | ननिहाल: ${profile.maternalGotra}",
                age = profile.age,
                education = profile.education,
                areaType = AreaType.URBAN,
                state = profile.state,
                district = profile.district,
                tehsilOrCity = profile.district,
                villageOrWard = profile.district,
                workType = WorkType.PRIVATE_JOB,
                designation = profile.occupation,
                workLocation = "${profile.district}, ${profile.state}",
                allowDirectCall = profile.guardianPermissionForPhone,
                allowWhatsApp = profile.guardianPermissionForPhone,
                publicPhoneIfAllowed = profile.guardianPhone,
                avatarStyleId = profile.avatarStyleId
            )
            val newRoom = ChatRoom(
                chatId = roomId,
                type = ChatRoomType.DIRECT_MESSAGE,
                title = "अभिभावक: ${profile.candidateName}",
                subtitle = "वैवाहिक चर्चा • गोत्र: ${profile.gotra} • ${profile.district}",
                regionBadge = profile.district,
                peerMember = peerMember,
                messages = listOf(
                    ChatMessage(
                        id = "mat_msg_${System.currentTimeMillis()}",
                        senderId = currentUser.uid,
                        senderName = currentUser.fullName,
                        text = "जय सती माता जसमा जी की! समाज वैवाहिक केंद्र पर '${profile.candidateName}' (${profile.education}) का बायो-डाटा देखा। परिवार एवं कुंडली मिलान हेतु चर्चा करना चाहते हैं।",
                        timeLabel = "अभी"
                    )
                )
            )
            _uiState.update {
                it.copy(
                    chatRooms = listOf(newRoom) + it.chatRooms,
                    currentTab = MainTab.SECURE_CHAT,
                    activeServiceModule = null,
                    selectedChatSubTab = 0,
                    activeChatRoomId = roomId
                )
            }
        }
    }

    fun sendChatMessage(text: String) {
        val trimmed = text.trim()
        val roomId = _uiState.value.activeChatRoomId ?: return
        val sanitizedInput = com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(trimmed)
        if (sanitizedInput.isEmpty()) return
        val cleanText = sanitizeProfanity(sanitizedInput)
        val currentUser = _uiState.value.currentUser
        val uid = _uiState.value.firebaseAuthUid?.takeIf { it.isNotBlank() } ?: currentUser.uid
        val senderDisplayName = currentUser.fullName.trim().ifBlank { "समाज सदस्य" }
        val nowMillis = System.currentTimeMillis()
        val nowTimeLabel = formatNowChatTimeLabel()
        val isGroup = _uiState.value.activeChatRoom?.type == ChatRoomType.REGIONAL_GROUP
        val newMessage = ChatMessage(
            id = "msg_$nowMillis",
            senderId = uid,
            senderName = senderDisplayName,
            text = cleanText,
            timeLabel = nowTimeLabel,
            isRead = false,
            seenByUids = if (uid.isNotBlank()) listOf(uid) else emptyList(),
            mediaUrl = "",
            mediaType = ChatMediaType.TEXT,
            createdAtMillis = nowMillis
        )

        _uiState.update { state ->
            val updatedRooms = state.chatRooms.map { room ->
                if (room.chatId == roomId) {
                    room.copy(
                        messages = room.messages + newMessage,
                        lastMessageId = newMessage.id,
                        lastMessageText = cleanText,
                        lastMessageSenderId = uid,
                        lastMessageSenderName = senderDisplayName,
                        lastMessageAtMillis = nowMillis,
                        lastMessageTimeLabel = nowTimeLabel
                    )
                } else {
                    room
                }
            }
            state.copy(chatRooms = updatedRooms)
        }
        val repo = firebaseRepo
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch {
                repo.sendChatMessage(
                    roomId = roomId,
                    senderUid = uid,
                    senderName = senderDisplayName,
                    text = cleanText,
                    mediaUrl = "",
                    mediaType = ChatMediaType.TEXT
                )
                webSocketManager.publishEvent(
                    RealtimeSyncEvent(
                        type = if (isGroup) RealtimeEventType.GROUP_MESSAGE else RealtimeEventType.CHAT_MESSAGE,
                        entityId = roomId,
                        senderUid = uid,
                        summaryHindi = if (isGroup) "ग्रुप चैट नया संदेश" else "नया चैट संदेश"
                    )
                )
            }
        }
    }

    /**
     * Uploads and sends a real user-selected Image or Video in either Direct Chat or State/District Group Chat.
     */
    fun sendChatMediaMessage(
        mediaUri: android.net.Uri,
        mediaType: ChatMediaType,
        caption: String = ""
    ) {
        val roomId = _uiState.value.activeChatRoomId ?: return
        val currentUser = _uiState.value.currentUser
        val uid = _uiState.value.firebaseAuthUid ?: currentUser.uid
        val repo = firebaseRepo
        if (repo == null || uid.isBlank()) {
            _uiState.update { it.copy(statusBannerMessage = "⚠️ कृपया पहले लॉगिन करें।") }
            return
        }

        val cleanCaption = sanitizeProfanity(
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(caption)
        )
        val isGroup = _uiState.value.activeChatRoom?.type == ChatRoomType.REGIONAL_GROUP

        _uiState.update {
            it.copy(
                isUploadingChatMedia = true,
                statusBannerMessage = if (mediaType == ChatMediaType.VIDEO) {
                    "🎬 वीडियो अपलोड व भेजा जा रहा है..."
                } else {
                    "📷 फ़ोटो अपलोड व भेजी जा रही है..."
                }
            )
        }

        viewModelScope.launch {
            val uploadResult = repo.uploadChatMedia(
                localUri = mediaUri,
                mediaType = mediaType,
                roomId = roomId,
                uid = uid
            )
            uploadResult.onSuccess { uploadedUrl ->
                val sendRes = repo.sendChatMessage(
                    roomId = roomId,
                    senderUid = uid,
                    senderName = currentUser.fullName.ifBlank { "सदस्य" },
                    text = cleanCaption,
                    mediaUrl = uploadedUrl,
                    mediaType = mediaType
                )
                sendRes.onSuccess {
                    webSocketManager.publishEvent(
                        RealtimeSyncEvent(
                            type = if (isGroup) RealtimeEventType.GROUP_MESSAGE else RealtimeEventType.CHAT_MESSAGE,
                            entityId = roomId,
                            senderUid = uid,
                            summaryHindi = if (mediaType == ChatMediaType.VIDEO) "नया वीडियो भेजा गया" else "नई फ़ोटो भेजी गई"
                        )
                    )
                    _uiState.update {
                        it.copy(
                            isUploadingChatMedia = false,
                            statusBannerMessage = if (mediaType == ChatMediaType.VIDEO) {
                                "✅ वीडियो सफलतापूर्वक भेजा गया!"
                            } else {
                                "✅ फ़ोटो सफलतापूर्वक भेजी गई!"
                            }
                        )
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isUploadingChatMedia = false,
                            statusBannerMessage = "⚠️ मीडिया संदेश सहेजने में त्रुटि: ${err.localizedMessage ?: "पुनः प्रयास करें"}"
                        )
                    }
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isUploadingChatMedia = false,
                        statusBannerMessage = "⚠️ ${err.localizedMessage ?: "मीडिया अपलोड नहीं हो सका।"}"
                    )
                }
            }
        }
    }

    // ========================================================================
    // STATE & DISTRICT ADMIN GROUPS + AUTOMATIC REGIONAL GROUP AUTO-JOIN
    // ========================================================================
    private fun normalizeRegionForMatch(raw: String): String =
        raw.trim().lowercase().replace("(", " ").replace(")", " ").replace(Regex("\\s+"), " ").trim()

    private fun matchesUserRegion(userVal: String, groupVal: String): Boolean {
        val u = normalizeRegionForMatch(userVal)
        val g = normalizeRegionForMatch(groupVal)
        if (u.isBlank() || g.isBlank()) return false
        if (u == g || u.contains(g) || g.contains(u)) return true
        val uTokens = u.split(" ").filter { it.length >= 2 }
        val gTokens = g.split(" ").filter { it.length >= 2 }
        return uTokens.any { ut -> gTokens.any { gt -> ut == gt } }
    }

    private fun triggerAutoJoinRegionalGroups(
        uid: String,
        stateName: String,
        districtName: String,
        force: Boolean = false
    ) {
        val cleanState = stateName.trim()
        val cleanDistrict = districtName.trim()
        if (uid.isBlank() || (cleanState.isBlank() && cleanDistrict.isBlank())) return
        val key = "$uid|${normalizeRegionForMatch(cleanState)}|${normalizeRegionForMatch(cleanDistrict)}"
        if (!force && lastAutoJoinKey == key) return
        lastAutoJoinKey = key
        val repo = firebaseRepo ?: return
        viewModelScope.launch(safeSyncExceptionHandler) {
            val currentGroups = _uiState.value.chatRooms.filter { it.type == ChatRoomType.REGIONAL_GROUP }
            repo.ensureAutoJoinStateAndDistrictGroups(
                uid = uid,
                userState = cleanState,
                userDistrict = cleanDistrict,
                existingGroupRooms = currentGroups
            )
        }
    }

    fun createRegionalCommunityGroup(
        scopeType: String,
        stateName: String,
        districtName: String,
        title: String,
        subtitle: String
    ) {
        val state = _uiState.value
        val canCreate = state.isAdminLoggedIn ||
            state.adminRole == AdminRole.SUPER_ADMIN ||
            state.adminRole == AdminRole.STATE_ADMIN ||
            state.adminRole == AdminRole.DISTRICT_ADMIN
        if (!canCreate) {
            _uiState.update {
                it.copy(statusBannerMessage = "⚠️ केवल प्रदेश एडमिन, ज़िला एडमिन या सुपर एडमिन ही नया राज्य/ज़िला ग्रुप बना सकते हैं।")
            }
            return
        }
        val cleanScope = if (scopeType.equals("STATE", ignoreCase = true)) "STATE" else "DISTRICT"
        val cleanState = stateName.trim()
        val cleanDistrict = if (cleanScope == "DISTRICT") districtName.trim() else ""
        if (cleanState.isBlank() || (cleanScope == "DISTRICT" && cleanDistrict.isBlank())) {
            _uiState.update {
                it.copy(statusBannerMessage = "कृपया ग्रुप बनाने के लिए मान्य राज्य और ज़िला दर्ज करें।")
            }
            return
        }
        val repo = firebaseRepo
        val uid = state.firebaseAuthUid ?: state.currentUser.uid
        if (repo == null || uid.isBlank()) {
            _uiState.update { it.copy(statusBannerMessage = "कृपया पहले साइन-इन करें।") }
            return
        }
        viewModelScope.launch(safeSyncExceptionHandler) {
            val roleHindi = when (state.adminRole) {
                AdminRole.SUPER_ADMIN -> "सुपर एडमिन"
                AdminRole.STATE_ADMIN -> "प्रदेश एडमिन"
                AdminRole.DISTRICT_ADMIN -> "ज़िला एडमिन"
                else -> "समाज एडमिन"
            }
            val adminDisplay = state.currentUser.fullName.ifBlank { roleHindi }
            repo.createRegionalGroup(
                adminUid = uid,
                adminName = adminDisplay,
                scopeType = cleanScope,
                stateName = cleanState,
                districtName = cleanDistrict,
                customTitle = title,
                subtitle = subtitle
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        statusBannerMessage = if (cleanScope == "STATE") {
                            "✅ '$cleanState' प्रदेश समाज ग्रुप बन गया! इस राज्य के सदस्य स्वतः जुड़ जाएंगे।"
                        } else {
                            "✅ '$cleanDistrict' ज़िला समाज ग्रुप बन गया! इस ज़िले के सदस्य स्वतः जुड़ जाएंगे।"
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = "ग्रुप बनाने में त्रुटि: ${err.localizedMessage ?: "Firestore अनुमति जाँचें"}")
                }
            }
        }
    }

    fun deleteRegionalCommunityGroup(roomId: String) {
        if (!isVerifiedAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल अधिकृत एडमिन ही क्षेत्रीय समाज ग्रुप हटा सकते हैं।")
            return
        }
        val repo = firebaseRepo ?: return
        viewModelScope.launch(safeSyncExceptionHandler) {
            repo.deleteRegionalGroup(roomId).onSuccess {
                _uiState.update {
                    it.copy(
                        activeChatRoomId = if (it.activeChatRoomId == roomId) null else it.activeChatRoomId,
                        statusBannerMessage = "🗑️ क्षेत्रीय समाज ग्रुप हटा दिया गया।"
                    )
                }
            }
        }
    }

    // ========================================================================
    // REAL-TIME IN-APP VOICE CALL & LIVE VIDEO CALL (FIRESTORE SIGNALING)
    // ========================================================================
    fun startDirectCall(member: SamajMember, callType: CallType) {
        val state = _uiState.value
        if (!state.remoteUiConfig.callsEnabled) {
            _uiState.update { it.copy(statusBannerMessage = "कॉलिंग सेवा अभी अस्थायी रूप से बंद है।") }
            return
        }
        val myUid = state.firebaseAuthUid ?: state.currentUser.uid
        if (myUid.isBlank()) {
            _uiState.update { it.copy(statusBannerMessage = "कॉल शुरू करने के लिए कृपया साइन-इन करें।") }
            return
        }
        if (member.uid == myUid) {
            _uiState.update { it.copy(statusBannerMessage = "आप स्वयं को कॉल नहीं कर सकते।") }
            return
        }
        val repo = firebaseRepo
        if (repo == null) {
            _uiState.update { it.copy(statusBannerMessage = "लाइव कॉल सेवा अभी तैयार नहीं है। कृपया पुनः प्रयास करें।") }
            return
        }
        val sortedIds = listOf(myUid, member.uid).sorted()
        val dmRoomId = "dm_${sortedIds[0]}_${sortedIds[1]}".replace(Regex("[^a-zA-Z0-9_.-]"), "_")
        val myName = state.currentUser.fullName.ifBlank { "समाज सदस्य" }
        val safeUidPrefix = myUid.replace(Regex("[^a-zA-Z0-9]"), "").take(8).ifBlank { "usr" }
        val draftSession = CallSession(
            callId = "call_${System.currentTimeMillis()}_$safeUidPrefix",
            roomId = dmRoomId,
            isGroupCall = false,
            callType = callType,
            callerUid = myUid,
            callerName = myName,
            callerPhotoUrl = state.currentUser.photoStatusLabel,
            calleeUid = member.uid,
            calleeName = member.fullName.ifBlank { "समाज सदस्य" },
            calleePhotoUrl = member.photoStatusLabel,
            participantUids = listOf(myUid, member.uid),
            activeParticipantUids = listOf(myUid),
            activeParticipantNames = listOf(myName),
            status = CallStatus.RINGING,
            isIncoming = false
        )
        _uiState.update {
            it.copy(
                activeCallSession = draftSession,
                incomingCallSession = null,
                activeCallSignals = emptyList(),
                selectedMemberBioModal = null
            )
        }
        viewModelScope.launch(safeSyncExceptionHandler) {
            repo.initiateCall(draftSession).onSuccess { liveSession ->
                _uiState.update { it.copy(activeCallSession = liveSession) }
                observeLiveActiveCall(liveSession.callId, myUid)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        activeCallSession = null,
                        activeCallSignals = emptyList(),
                        statusBannerMessage = "कॉल कनेक्ट नहीं हो सकी: ${err.localizedMessage ?: "नेटवर्क त्रुटि"}"
                    )
                }
            }
        }
    }

    fun startDirectCallFromChatRoom(room: ChatRoom, callType: CallType) {
        val peer = room.peerMember
        if (peer != null) {
            startDirectCall(peer, callType)
            return
        }
        val myUid = _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        val otherUid = room.participantUids.firstOrNull { it != myUid }
        if (otherUid.isNullOrBlank()) {
            _uiState.update { it.copy(statusBannerMessage = "सदस्य विवरण उपलब्ध नहीं है — कॉल शुरू नहीं हो सकी।") }
            return
        }
        val matchedMember = _uiState.value.allMembers.find { it.uid == otherUid }
            ?: SamajMember(
                uid = otherUid,
                fullName = room.title,
                gotraOrLineage = "",
                age = 0,
                education = "",
                areaType = AreaType.RURAL,
                state = room.stateName,
                district = room.districtName,
                tehsilOrCity = "",
                villageOrWard = "",
                workType = WorkType.OTHER,
                designation = "",
                workLocation = "",
                allowDirectCall = false,
                allowWhatsApp = false
            )
        startDirectCall(matchedMember, callType)
    }

    fun startOrJoinGroupCall(room: ChatRoom, callType: CallType) {
        val state = _uiState.value
        if (!state.remoteUiConfig.callsEnabled) {
            _uiState.update { it.copy(statusBannerMessage = "ग्रुप कॉल सेवा अभी अस्थायी रूप से बंद है।") }
            return
        }
        val myUid = state.firebaseAuthUid ?: state.currentUser.uid
        val repo = firebaseRepo
        if (myUid.isBlank() || repo == null) {
            _uiState.update { it.copy(statusBannerMessage = "ग्रुप कॉल के लिए कृपया साइन-इन करें।") }
            return
        }
        val myName = state.currentUser.fullName.ifBlank { "समाज सदस्य" }
        val existingLiveCall = state.liveGroupCallsByRoomId[room.chatId]
        if (existingLiveCall != null) {
            val joinedLocal = existingLiveCall.copy(
                status = CallStatus.CONNECTED,
                isIncoming = false,
                participantUids = (existingLiveCall.participantUids + myUid).distinct(),
                activeParticipantUids = (existingLiveCall.activeParticipantUids + myUid).distinct(),
                activeParticipantNames = (existingLiveCall.activeParticipantNames + myName).distinct(),
                connectedAtMillis = if (existingLiveCall.connectedAtMillis > 0L) existingLiveCall.connectedAtMillis else System.currentTimeMillis()
            )
            _uiState.update {
                it.copy(
                    activeCallSession = joinedLocal,
                    incomingCallSession = null,
                    activeCallSignals = emptyList()
                )
            }
            // Start observing live call & signals immediately so zero offers/ICE are missed
            observeLiveActiveCall(existingLiveCall.callId, myUid)
            appContextRef?.let { ctx ->
                SamajCallForegroundService.startOngoingCall(
                    context = ctx,
                    callId = existingLiveCall.callId,
                    peerTitle = existingLiveCall.groupTitle.ifBlank { room.title.ifBlank { "समाज ग्रुप कॉल" } },
                    callType = existingLiveCall.callType.name,
                    isGroupCall = true
                )
            }
            viewModelScope.launch(safeSyncExceptionHandler) {
                repo.acceptOrJoinCall(existingLiveCall.callId, myUid, myName, existingLiveCall.callType)
                    .onFailure { err ->
                        appContextRef?.let { SamajCallForegroundService.stopCallService(it) }
                        _uiState.update {
                            it.copy(
                                activeCallSession = null,
                                activeCallSignals = emptyList(),
                                statusBannerMessage = "ग्रुप कॉल से जुड़ने में त्रुटि: ${err.localizedMessage ?: "नेटवर्क त्रुटि"}"
                            )
                        }
                    }
            }
            return
        }

        // Compute real regional group members count & names for State/District Group Calls
        val regionalMembers = state.allMembers.filter { member ->
            val stateMatch = room.stateName.isBlank() ||
                member.state.equals(room.stateName, ignoreCase = true) ||
                member.state.contains(room.stateName, ignoreCase = true) ||
                room.stateName.contains(member.state, ignoreCase = true)
            val districtMatch = room.districtName.isBlank() ||
                member.district.equals(room.districtName, ignoreCase = true) ||
                member.district.contains(room.districtName, ignoreCase = true) ||
                room.districtName.contains(member.district, ignoreCase = true)
            when {
                room.groupScope.equals("DISTRICT", ignoreCase = true) -> stateMatch && districtMatch
                room.groupScope.equals("STATE", ignoreCase = true) -> stateMatch
                else -> member.uid in room.participantUids
            }
        }
        val participants = (room.participantUids + regionalMembers.map { it.uid } + myUid)
            .filter { it.isNotBlank() }
            .distinct()
        val invitedNames = (regionalMembers.map { it.fullName } + myName)
            .filter { it.isNotBlank() }
            .distinct()
        val resolvedTotalCount = maxOf(participants.size, invitedNames.size, 1)
        val safeRoomPrefix = room.chatId.replace(Regex("[^a-zA-Z0-9_.-]"), "_").take(28).ifBlank { "room" }

        val draftGroupCall = CallSession(
            callId = "gcall_${safeRoomPrefix}_${System.currentTimeMillis()}",
            roomId = room.chatId,
            isGroupCall = true,
            callType = callType,
            callerUid = myUid,
            callerName = myName,
            callerPhotoUrl = state.currentUser.photoStatusLabel,
            calleeUid = "",
            calleeName = room.title,
            groupTitle = room.title,
            participantUids = participants,
            invitedParticipantNames = invitedNames,
            totalGroupMembersCount = resolvedTotalCount,
            activeParticipantUids = listOf(myUid),
            activeParticipantNames = listOf(myName),
            status = CallStatus.CONNECTED,
            isIncoming = false,
            connectedAtMillis = System.currentTimeMillis()
        )
        _uiState.update { it.copy(activeCallSession = draftGroupCall, incomingCallSession = null, activeCallSignals = emptyList()) }
        viewModelScope.launch(safeSyncExceptionHandler) {
            repo.initiateCall(draftGroupCall).onSuccess { liveSession ->
                _uiState.update { it.copy(activeCallSession = liveSession) }
                observeLiveActiveCall(liveSession.callId, myUid)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        activeCallSession = null,
                        activeCallSignals = emptyList(),
                        statusBannerMessage = "ग्रुप कॉल शुरू नहीं हो सकी: ${err.localizedMessage ?: "नेटवर्क त्रुटि"}"
                    )
                }
            }
        }
    }

    fun sendWebRtcCallSignal(signal: CallSignalMessage) {
        val state = _uiState.value
        val activeCallId = state.activeCallSession?.callId.orEmpty()
        val repo = firebaseRepo ?: return
        val myUid = (state.firebaseAuthUid ?: state.currentUser.uid).ifBlank { signal.senderUid }
        if (activeCallId.isBlank() || myUid.isBlank()) return
        val authAlignedSignal = signal.copy(senderUid = myUid)
        viewModelScope.launch(safeSyncExceptionHandler) {
            repo.sendCallSignal(activeCallId, authAlignedSignal)
        }
    }

    fun onWebRtcPeerConnected() {
        val state = _uiState.value
        val active = state.activeCallSession ?: return
        if (active.status == CallStatus.CONNECTING || active.status == CallStatus.RINGING) {
            _uiState.update { s ->
                val cur = s.activeCallSession ?: return@update s
                s.copy(
                    activeCallSession = cur.copy(
                        status = CallStatus.CONNECTED,
                        connectedAtMillis = if (cur.connectedAtMillis > 0L) cur.connectedAtMillis else System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun refreshOngoingCallForegroundService() {
        val ctx = appContextRef ?: return
        val active = _uiState.value.activeCallSession ?: return
        val myUid = _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        if (active.status == CallStatus.CONNECTED || active.status == CallStatus.CONNECTING) {
            SamajCallForegroundService.startOngoingCall(
                context = ctx,
                callId = active.callId,
                peerTitle = active.groupTitle.ifBlank {
                    if (active.callerUid == myUid) active.calleeName else active.callerName
                }.ifBlank { "समाज कॉल" },
                callType = active.callType.name,
                isGroupCall = active.isGroupCall,
                forceRefresh = true
            )
        }
    }

    fun acceptIncomingCall() {
        val state = _uiState.value
        val session = state.incomingCallSession ?: state.activeCallSession ?: return
        val myUid = state.firebaseAuthUid ?: state.currentUser.uid
        val myName = state.currentUser.fullName.ifBlank { "समाज सदस्य" }
        val repo = firebaseRepo ?: return
        if (myUid.isBlank()) return

        appContextRef?.let { ctx ->
            SamajCallForegroundService.startOngoingCall(
                context = ctx,
                callId = session.callId,
                peerTitle = session.groupTitle.ifBlank { session.callerName.ifBlank { "समाज कॉल" } },
                callType = session.callType.name,
                isGroupCall = session.isGroupCall
            )
        }

        val nowMs = System.currentTimeMillis()
        val connectedLocal = session.copy(
            status = CallStatus.CONNECTED,
            participantUids = (session.participantUids + myUid).distinct(),
            activeParticipantUids = (session.activeParticipantUids + myUid).distinct(),
            activeParticipantNames = (session.activeParticipantNames + myName).distinct(),
            connectedAtMillis = if (session.connectedAtMillis > 0L) session.connectedAtMillis else nowMs
        )
        _uiState.update {
            it.copy(
                activeCallSession = connectedLocal,
                incomingCallSession = null,
                activeCallSignals = emptyList()
            )
        }
        // Start observing live signals immediately BEFORE/ALONGSIDE Firestore update so caller's OFFER is never missed
        observeLiveActiveCall(session.callId, myUid)

        viewModelScope.launch(safeSyncExceptionHandler) {
            repo.acceptOrJoinCall(session.callId, myUid, myName, session.callType)
                .onFailure { err ->
                    appContextRef?.let { SamajCallForegroundService.stopCallService(it) }
                    activeCallJob?.cancel()
                    activeCallSignalsJob?.cancel()
                    _uiState.update {
                        it.copy(
                            activeCallSession = null,
                            activeCallSignals = emptyList(),
                            statusBannerMessage = "कॉल उठाने में त्रुटि: ${err.localizedMessage ?: "नेटवर्क त्रुटि"}"
                        )
                    }
                }
        }
    }

    fun acceptIncomingCallById(callId: String) {
        if (callId.isBlank()) return
        val state = _uiState.value
        if (state.incomingCallSession?.callId == callId || state.activeCallSession?.callId == callId) {
            acceptIncomingCall()
            return
        }
        val myUid = state.firebaseAuthUid ?: state.currentUser.uid
        val myName = state.currentUser.fullName.ifBlank { "समाज सदस्य" }
        val repo = firebaseRepo ?: return
        if (myUid.isBlank()) return

        viewModelScope.launch(safeSyncExceptionHandler) {
            val loaded = repo.getCallById(callId, myUid) ?: return@launch
            appContextRef?.let { ctx ->
                SamajCallForegroundService.startOngoingCall(
                    context = ctx,
                    callId = loaded.callId,
                    peerTitle = loaded.groupTitle.ifBlank { loaded.callerName.ifBlank { "समाज कॉल" } },
                    callType = loaded.callType.name,
                    isGroupCall = loaded.isGroupCall
                )
            }
            val nowMs = System.currentTimeMillis()
            _uiState.update {
                it.copy(
                    activeCallSession = loaded.copy(
                        status = CallStatus.CONNECTED,
                        participantUids = (loaded.participantUids + myUid).distinct(),
                        activeParticipantUids = (loaded.activeParticipantUids + myUid).distinct(),
                        activeParticipantNames = (loaded.activeParticipantNames + myName).distinct(),
                        connectedAtMillis = if (loaded.connectedAtMillis > 0L) loaded.connectedAtMillis else nowMs
                    ),
                    incomingCallSession = null,
                    activeCallSignals = emptyList()
                )
            }
            observeLiveActiveCall(loaded.callId, myUid)
            repo.acceptOrJoinCall(loaded.callId, myUid, myName, loaded.callType)
                .onFailure {
                    appContextRef?.let { SamajCallForegroundService.stopCallService(it) }
                    activeCallJob?.cancel()
                    activeCallSignalsJob?.cancel()
                    _uiState.update { st -> st.copy(activeCallSession = null, activeCallSignals = emptyList()) }
                }
        }
    }

    fun declineIncomingCall() {
        val state = _uiState.value
        val session = state.incomingCallSession ?: return
        val myUid = state.firebaseAuthUid ?: state.currentUser.uid
        val myName = state.currentUser.fullName.ifBlank { "समाज सदस्य" }
        val repo = firebaseRepo
        appContextRef?.let { SamajCallForegroundService.stopCallService(it) }
        _uiState.update { it.copy(incomingCallSession = null, activeCallSignals = emptyList()) }
        if (repo != null && myUid.isNotBlank()) {
            viewModelScope.launch(safeSyncExceptionHandler) {
                repo.endOrDeclineCall(
                    callId = session.callId,
                    uid = myUid,
                    userName = myName,
                    isGroupCall = session.isGroupCall,
                    targetStatus = CallStatus.DECLINED
                )
            }
        }
    }

    fun declineIncomingCallById(callId: String) {
        if (callId.isBlank()) return
        appContextRef?.let { SamajCallForegroundService.stopCallService(it) }
        val state = _uiState.value
        if (state.incomingCallSession?.callId == callId) {
            declineIncomingCall()
            return
        }
        val myUid = state.firebaseAuthUid ?: state.currentUser.uid
        val myName = state.currentUser.fullName.ifBlank { "समाज सदस्य" }
        val repo = firebaseRepo ?: return
        _uiState.update { it.copy(incomingCallSession = null) }
        if (myUid.isNotBlank()) {
            viewModelScope.launch(safeSyncExceptionHandler) {
                repo.endOrDeclineCall(
                    callId = callId,
                    uid = myUid,
                    userName = myName,
                    isGroupCall = false,
                    targetStatus = CallStatus.DECLINED
                )
            }
        }
    }

    fun endActiveCall() {
        val state = _uiState.value
        val session = state.activeCallSession ?: return
        val myUid = state.firebaseAuthUid ?: state.currentUser.uid
        val myName = state.currentUser.fullName.ifBlank { "समाज सदस्य" }
        val repo = firebaseRepo
        activeCallJob?.cancel()
        activeCallJob = null
        activeCallSignalsJob?.cancel()
        activeCallSignalsJob = null
        appContextRef?.let { SamajCallForegroundService.stopCallService(it) }
        _uiState.update { it.copy(activeCallSession = null, incomingCallSession = null, activeCallSignals = emptyList()) }
        if (repo != null && myUid.isNotBlank()) {
            val targetStatus = if (session.isIncoming && session.status == CallStatus.RINGING) {
                CallStatus.DECLINED
            } else {
                CallStatus.ENDED
            }
            viewModelScope.launch(safeSyncExceptionHandler) {
                repo.endOrDeclineCall(
                    callId = session.callId,
                    uid = myUid,
                    userName = myName,
                    isGroupCall = session.isGroupCall,
                    targetStatus = targetStatus
                )
            }
        }
    }

    private fun observeLiveActiveCall(callId: String, currentUid: String) {
        val repo = firebaseRepo ?: return
        activeCallJob?.cancel()
        activeCallSignalsJob?.cancel()

        activeCallSignalsJob = launchSafeSync {
            repo.observeCallSignals(callId, currentUid).collect { signals ->
                _uiState.update { it.copy(activeCallSignals = signals) }
            }
        }

        activeCallJob = launchSafeSync {
            repo.observeActiveCall(callId, currentUid).collect { liveCall ->
                if (liveCall == null) {
                    appContextRef?.let { SamajCallForegroundService.stopCallService(it) }
                    activeCallSignalsJob?.cancel()
                    activeCallSignalsJob = null
                    _uiState.update { it.copy(activeCallSession = null, activeCallSignals = emptyList()) }
                    return@collect
                }
                _uiState.update { currentState ->
                    val existing = currentState.activeCallSession
                    // Never regress locally accepted CONNECTED state back to stale RINGING snapshot before server ACK
                    val resolvedCall = if (
                        existing != null &&
                        existing.callId == liveCall.callId &&
                        existing.status == CallStatus.CONNECTED &&
                        liveCall.status == CallStatus.RINGING &&
                        currentUid in existing.activeParticipantUids
                    ) {
                        liveCall.copy(
                            status = CallStatus.CONNECTED,
                            activeParticipantUids = (liveCall.activeParticipantUids + currentUid).distinct(),
                            activeParticipantNames = (liveCall.activeParticipantNames + existing.activeParticipantNames).distinct(),
                            connectedAtMillis = if (liveCall.connectedAtMillis > 0L) liveCall.connectedAtMillis else existing.connectedAtMillis
                        )
                    } else {
                        liveCall
                    }
                    currentState.copy(activeCallSession = resolvedCall)
                }
                if (liveCall.status == CallStatus.CONNECTED) {
                    appContextRef?.let { ctx ->
                        SamajCallForegroundService.startOngoingCall(
                            context = ctx,
                            callId = liveCall.callId,
                            peerTitle = liveCall.groupTitle.ifBlank {
                                if (liveCall.callerUid == currentUid) liveCall.calleeName else liveCall.callerName
                            }.ifBlank { "समाज कॉल" },
                            callType = liveCall.callType.name,
                            isGroupCall = liveCall.isGroupCall
                        )
                    }
                }
                if (liveCall.status == CallStatus.ENDED || liveCall.status == CallStatus.DECLINED || liveCall.status == CallStatus.MISSED) {
                    appContextRef?.let { SamajCallForegroundService.stopCallService(it) }
                    delay(1200L)
                    activeCallSignalsJob?.cancel()
                    activeCallSignalsJob = null
                    _uiState.update { state ->
                        if (state.activeCallSession?.callId == callId) {
                            state.copy(
                                activeCallSession = null,
                                activeCallSignals = emptyList(),
                                statusBannerMessage = when (liveCall.status) {
                                    CallStatus.DECLINED -> "कॉल अस्वीकार कर दी गई।"
                                    CallStatus.MISSED -> "कॉल का उत्तर नहीं मिला।"
                                    else -> "कॉल समाप्त हुई।"
                                }
                            )
                        } else {
                            state
                        }
                    }
                }
            }
        }
    }

    // ========================================================================
    // PROFILE & BIO-DATA SETUP / UPDATE
    // ========================================================================
    fun selectProfileTab(tabIndex: Int) {
        _uiState.update {
            it.copy(
                selectedProfileTab = tabIndex,
                isEditingProfile = (tabIndex == 2),
                statusBannerMessage = null
            )
        }
    }

    fun setEditingProfile(editing: Boolean) {
        _uiState.update {
            it.copy(
                isEditingProfile = editing,
                selectedProfileTab = if (editing) 2 else if (it.selectedProfileTab == 2) 0 else it.selectedProfileTab,
                statusBannerMessage = null
            )
        }
    }

    fun updateProfilePhoto(styleId: Int, statusLabel: String) {
        val uid = activeSignedInUid()
        if (uid.isBlank()) {
            rejectUnauthorizedAction("⛔ प्रोफाइल फोटो अपडेट करने के लिए कृपया लॉगिन करें।")
            return
        }
        val currentState = _uiState.value
        val updatedUser = currentState.currentUser.copy(
            uid = uid,
            avatarStyleId = styleId,
            photoStatusLabel = statusLabel
        )
        _uiState.update { current ->
            val updatedDirectory = current.allMembers.map {
                if (it.uid == uid) updatedUser else it
            }
            current.copy(
                currentUser = updatedUser,
                allMembers = updatedDirectory,
                statusBannerMessage = "प्रोफाइल फोटो अपडेट हो रही है..."
            )
        }
        val repo = firebaseRepo
        if (repo != null) {
            viewModelScope.launch {
                var finalPhotoUrl = statusLabel
                if (statusLabel.startsWith("content://") || statusLabel.startsWith("file://")) {
                    val uri = runCatching { android.net.Uri.parse(statusLabel) }.getOrNull()
                    if (uri != null) {
                        repo.uploadMediaToStorage(uri, "profile_photos", uid).onSuccess { url ->
                            finalPhotoUrl = url
                        }
                    }
                }
                val finalUser = updatedUser.copy(photoStatusLabel = finalPhotoUrl)
                val email = runCatching { Firebase.auth.currentUser?.email }.getOrNull()
                repo.upsertUserProfileAndDirectory(
                    uid = uid,
                    member = finalUser,
                    email = email,
                    bloodGroup = _uiState.value.currentUserBloodGroup,
                    isActiveDonor = _uiState.value.isCurrentUserActiveDonor,
                    allowBloodCall = _uiState.value.currentUserAllowBloodCall
                )
                _uiState.update { state ->
                    state.copy(
                        currentUser = finalUser,
                        allMembers = state.allMembers.map { m -> if (m.uid == finalUser.uid) finalUser else m },
                        statusBannerMessage = "✅ प्रोफाइल फोटो सफलतापूर्वक सहेजी गई!"
                    )
                }
            }
        }
    }

    fun saveUpdatedProfile(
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
        avatarStyleId: Int = _uiState.value.currentUser.avatarStyleId,
        photoStatusLabel: String? = _uiState.value.currentUser.photoStatusLabel,
        phoneNumber: String = _uiState.value.currentUser.publicPhoneIfAllowed,
        gender: MemberGender = _uiState.value.currentUser.gender
    ) {
        val activeUid = activeSignedInUid()
        if (activeUid.isBlank()) {
            rejectUnauthorizedAction("⛔ प्रोफाइल अपडेट करने के लिए पहले साइन-इन करना आवश्यक है।")
            return
        }
        val cleanState = state.trim().ifBlank { _uiState.value.currentUser.state }
        val cleanDistrict = district.trim().ifBlank { _uiState.value.currentUser.district }
        val cleanTehsilOrCity = tehsilOrCity.trim().ifBlank { _uiState.value.currentUser.tehsilOrCity }
        val cleanVillageOrWard = villageOrWard.trim().ifBlank { _uiState.value.currentUser.villageOrWard }
        val authPhone = runCatching { Firebase.auth.currentUser?.phoneNumber }.getOrNull().orEmpty()

        // MANDATORY MOBILE NUMBER VALIDATION: Block save if phone is blank or not a valid 10-digit Indian number
        val phoneValidationError = com.example.ui.components.MobileNumberValidator.validateErrorMessage(phoneNumber)
        if (phoneValidationError != null) {
            _uiState.update {
                it.copy(
                    bioDataValidationError = phoneValidationError,
                    statusBannerMessage = "⚠️ $phoneValidationError"
                )
            }
            return
        }

        val resolvedPhone = normalizeIndianPhone(phoneNumber.trim())
        val resolvedMaskedPhone = if (resolvedPhone.length >= 4) {
            "+91 ••••• ••${resolvedPhone.takeLast(3)}"
        } else {
            _uiState.value.currentUser.maskedPhoneHint
        }

        // Register both preset and manually typed values in LGD Registry for global directory filtering
        LgdLocationRegistry.registerCustomLocation(
            areaType = areaType,
            state = cleanState,
            district = cleanDistrict,
            tehsilOrCity = cleanTehsilOrCity,
            villageOrWard = cleanVillageOrWard
        )

        // STRICT GENDER LOCK: Once Male or Female is saved once, normal users can NEVER
        // modify their gender directly from Profile / Bio-Data edit.
        val existingLockedGender = _uiState.value.currentUser.gender
        val effectiveGender = if (existingLockedGender != MemberGender.UNSPECIFIED) {
            existingLockedGender
        } else {
            gender
        }
        val effectiveGenderLocked = effectiveGender != MemberGender.UNSPECIFIED

        val updatedUser = _uiState.value.currentUser.copy(
            fullName = fullName.trim().ifBlank { _uiState.value.currentUser.fullName },
            gotraOrLineage = gotra.trim().ifBlank { "चौहान (ओड राजपूत)" },
            age = age,
            gender = effectiveGender,
            genderLocked = effectiveGenderLocked,
            education = education.trim().ifBlank { "स्नातक (Graduate)" },
            areaType = areaType,
            state = cleanState,
            district = cleanDistrict,
            tehsilOrCity = cleanTehsilOrCity,
            villageOrWard = cleanVillageOrWard,
            workType = workType,
            designation = designation.trim().ifBlank { "समाज सदस्य" },
            workLocation = workLocation.trim().ifBlank { cleanDistrict },
            allowDirectCall = allowDirectCall,
            allowWhatsApp = allowWhatsApp,
            publicPhoneIfAllowed = resolvedPhone,
            maskedPhoneHint = resolvedMaskedPhone,
            avatarStyleId = avatarStyleId,
            photoStatusLabel = photoStatusLabel
        )

        _uiState.update { current ->
            val existsInDirectory = current.allMembers.any { it.uid == updatedUser.uid }
            val updatedDirectory = if (existsInDirectory) {
                current.allMembers.map { if (it.uid == updatedUser.uid) updatedUser else it }
            } else {
                listOf(updatedUser) + current.allMembers
            }
            val updatedDonors = SamajRepository.upsertCurrentUserBloodDonor(
                user = updatedUser,
                bloodGroup = current.currentUserBloodGroup,
                isAvailable = current.isCurrentUserActiveDonor,
                allowCall = current.currentUserAllowBloodCall
            )
            current.copy(
                currentUser = updatedUser,
                allMembers = updatedDirectory,
                bloodDonors = updatedDonors,
                isEditingProfile = false,
                selectedProfileTab = 1,
                showPostLoginBioDataModal = false,
                hasJustCompletedOtpLogin = false,
                bioDataValidationError = null,
                statusBannerMessage = if (existingLockedGender == MemberGender.UNSPECIFIED && effectiveGenderLocked) {
                    "✅ प्रोफाइल सहेजा गया और जेंडर (${effectiveGender.shortLabel}) सुरक्षित रूप से लॉक हो गया है!"
                } else {
                    "✅ आपका प्रोफाइल, मोबाइल नंबर और लोकेशन रियल-टाइम में अपडेट हो गया है!"
                }
            )
        }
        val repo = firebaseRepo
        val uid = _uiState.value.firebaseAuthUid ?: updatedUser.uid
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch {
                val email = runCatching { Firebase.auth.currentUser?.email }.getOrNull()
                repo.upsertUserProfileAndDirectory(
                    uid = uid,
                    member = updatedUser,
                    email = email,
                    bloodGroup = _uiState.value.currentUserBloodGroup,
                    isActiveDonor = _uiState.value.isCurrentUserActiveDonor,
                    allowBloodCall = _uiState.value.currentUserAllowBloodCall,
                    authPhoneFallback = authPhone
                )
                webSocketManager.publishEvent(
                    RealtimeSyncEvent(
                        type = RealtimeEventType.PROFILE_UPDATED,
                        entityId = uid,
                        senderUid = uid,
                        summaryHindi = "प्रोफ़ाइल / बायो-डेटा लाइव अपडेट"
                    )
                )
                if (cleanState.isNotBlank() || cleanDistrict.isNotBlank()) {
                    triggerAutoJoinRegionalGroups(
                        uid = uid,
                        stateName = cleanState,
                        districtName = cleanDistrict,
                        force = true
                    )
                }
            }
        }
    }

    /**
     * Saves mandatory Bio-Data & Mobile Number submitted from the Post-OTP Login Modal Panel.
     * Refuses to save or dismiss if mobile number or required bio-data fields are invalid.
     */
    fun savePostLoginBioData(
        fullName: String,
        phoneNumber: String,
        gender: MemberGender,
        gotra: String,
        age: Int,
        state: String,
        district: String,
        villageOrCity: String,
        education: String
    ) {
        if (activeSignedInUid().isBlank()) {
            _uiState.update { it.copy(bioDataValidationError = "⛔ बायो-डाटा सहेजने के लिए कृपया पहले लॉगिन करें।") }
            return
        }
        val current = _uiState.value.currentUser
        val phoneErr = com.example.ui.components.MobileNumberValidator.validateErrorMessage(phoneNumber)
        if (phoneErr != null) {
            _uiState.update { it.copy(bioDataValidationError = phoneErr) }
            return
        }
        if (fullName.trim().length < 2) {
            _uiState.update { it.copy(bioDataValidationError = "कृपया अपना पूरा नाम दर्ज करें") }
            return
        }
        val effectiveGender = if (current.isGenderLocked) current.gender else gender
        if (effectiveGender == MemberGender.UNSPECIFIED) {
            _uiState.update { it.copy(bioDataValidationError = "कृपया पुरुष (Male) या महिला (Female) चुनें") }
            return
        }
        if (state.trim().isBlank() || district.trim().isBlank()) {
            _uiState.update { it.copy(bioDataValidationError = "कृपया अपना राज्य (State) और जिला (District) दर्ज करें") }
            return
        }

        saveUpdatedProfile(
            fullName = fullName.trim(),
            gotra = gotra.trim().ifBlank { current.gotraOrLineage },
            age = if (age > 0) age else current.age,
            education = education.trim().ifBlank { current.education },
            areaType = current.areaType,
            state = state.trim(),
            district = district.trim(),
            tehsilOrCity = villageOrCity.trim().ifBlank { current.tehsilOrCity.ifBlank { district.trim() } },
            villageOrWard = villageOrCity.trim().ifBlank { current.villageOrWard },
            workType = current.workType,
            designation = current.designation,
            workLocation = current.workLocation.ifBlank { district.trim() },
            allowDirectCall = current.allowDirectCall,
            allowWhatsApp = current.allowWhatsApp,
            avatarStyleId = current.avatarStyleId,
            photoStatusLabel = current.photoStatusLabel,
            phoneNumber = phoneNumber.trim(),
            gender = effectiveGender
        )
        _uiState.update {
            it.copy(
                showPostLoginBioDataModal = false,
                hasJustCompletedOtpLogin = false,
                bioDataValidationError = null,
                selectedProfileTab = 0,
                isEditingProfile = false
            )
        }
    }

    /**
     * Allows a member whose gender is already locked to submit a formal Gender Change Request
     * to the Super Admin panel instead of editing gender directly.
     */
    fun submitGenderChangeRequest(requestedGender: MemberGender, reason: String) {
        val state = _uiState.value
        val currentUser = state.currentUser
        val currentGender = currentUser.gender
        val cleanReason = reason.trim()
        val uid = state.firebaseAuthUid ?: currentUser.uid

        if (currentGender == MemberGender.UNSPECIFIED) {
            _uiState.update {
                it.copy(statusBannerMessage = "आपका जेंडर अभी सेट नहीं है — कृपया पहले प्रोफाइल एडिट में जेंडर चुनकर सहेजें।")
            }
            return
        }
        if (requestedGender == MemberGender.UNSPECIFIED || requestedGender == currentGender) {
            _uiState.update {
                it.copy(statusBannerMessage = "कृपया अपने वर्तमान जेंडर से अलग नया जेंडर चुनें।")
            }
            return
        }
        if (cleanReason.length < 4) {
            _uiState.update {
                it.copy(statusBannerMessage = "कृपया जेंडर बदलाव का स्पष्ट कारण दर्ज करें।")
            }
            return
        }
        if (state.myGenderChangeRequests.any { it.status == GenderChangeRequestStatus.PENDING }) {
            _uiState.update {
                it.copy(statusBannerMessage = "⏳ आपका एक जेंडर बदलाव अनुरोध पहले से ही सुपर एडमिन के पास लंबित है।")
            }
            return
        }
        val repo = firebaseRepo
        if (repo == null || uid.isBlank()) {
            _uiState.update {
                it.copy(statusBannerMessage = "कृपया अनुरोध भेजने के लिए लॉगिन करें।")
            }
            return
        }

        val locationText = listOf(
            currentUser.villageOrWard,
            currentUser.tehsilOrCity,
            currentUser.district,
            currentUser.state
        ).filter { it.isNotBlank() }.joinToString(", ")

        viewModelScope.launch {
            val result = repo.submitGenderChangeRequest(
                uid = uid,
                userName = currentUser.fullName.ifBlank { "समाज सदस्य" },
                userLocation = locationText,
                userPhone = currentUser.publicPhoneIfAllowed,
                currentGender = currentGender,
                requestedGender = requestedGender,
                reason = cleanReason
            )
            result.onSuccess { createdReq ->
                _uiState.update { s ->
                    val updatedList = listOf(createdReq) + s.myGenderChangeRequests.filterNot { it.id == createdReq.id }
                    s.copy(
                        myGenderChangeRequests = updatedList,
                        statusBannerMessage = "✅ जेंडर बदलाव अनुरोध सुपर एडमिन को भेज दिया गया है। स्वीकृति के बाद आपका जेंडर अपडेट होगा।"
                    )
                }
            }.onFailure { err ->
                _uiState.update { s ->
                    s.copy(
                        statusBannerMessage = "अनुरोध भेजने में समस्या आई: ${err.localizedMessage ?: "कृपया पुनः प्रयास करें।"}"
                    )
                }
            }
        }
    }

    /**
     * Super Admin only: Approve or Reject a member's Gender Change Request.
     * Approval atomically updates gender + genderLocked=true on both /users/{uid} and /members/{uid}.
     */
    fun superAdminReviewGenderChangeRequest(
        request: GenderChangeRequest,
        approve: Boolean,
        reviewNote: String = ""
    ) {
        val state = _uiState.value
        if (!state.isCurrentUserVerifiedSuperAdmin) {
            _uiState.update {
                it.copy(statusBannerMessage = "🔒 केवल वेरीफाइड सुपर एडमिन ही जेंडर बदलाव अनुरोध स्वीकृत या अस्वीकृत कर सकते हैं।")
            }
            return
        }
        val repo = firebaseRepo ?: return
        val superAdminUid = state.firebaseAuthUid ?: state.verifiedSuperAdminUid

        viewModelScope.launch {
            val result = repo.reviewGenderChangeRequest(
                request = request,
                approve = approve,
                superAdminUid = superAdminUid,
                reviewNote = reviewNote
            )
            result.onSuccess {
                val nowMs = System.currentTimeMillis()
                val finalStatus = if (approve) GenderChangeRequestStatus.APPROVED else GenderChangeRequestStatus.REJECTED
                _uiState.update { s ->
                    val updatedAdminReqs = s.adminGenderChangeRequests.map { item ->
                        if (item.id == request.id) {
                            item.copy(
                                status = finalStatus,
                                reviewedByUid = superAdminUid,
                                reviewNote = reviewNote.trim(),
                                reviewedAtMillis = nowMs
                            )
                        } else item
                    }
                    val updatedMyReqs = s.myGenderChangeRequests.map { item ->
                        if (item.id == request.id) {
                            item.copy(
                                status = finalStatus,
                                reviewedByUid = superAdminUid,
                                reviewNote = reviewNote.trim(),
                                reviewedAtMillis = nowMs
                            )
                        } else item
                    }
                    val updatedMembers = if (approve) {
                        s.allMembers.map { m ->
                            if (m.uid == request.userId) {
                                m.copy(gender = request.requestedGender, genderLocked = true)
                            } else m
                        }
                    } else s.allMembers
                    val updatedUsersMap = if (approve && s.adminUsersByUid.containsKey(request.userId)) {
                        val existing = s.adminUsersByUid[request.userId]
                        if (existing != null) {
                            s.adminUsersByUid + (request.userId to existing.copy(
                                gender = request.requestedGender,
                                genderLocked = true
                            ))
                        } else s.adminUsersByUid
                    } else s.adminUsersByUid
                    val updatedCurrentUser = if (approve && (s.currentUser.uid == request.userId || s.firebaseAuthUid == request.userId)) {
                        s.currentUser.copy(gender = request.requestedGender, genderLocked = true)
                    } else s.currentUser

                    s.copy(
                        adminGenderChangeRequests = updatedAdminReqs,
                        myGenderChangeRequests = updatedMyReqs,
                        allMembers = updatedMembers,
                        adminUsersByUid = updatedUsersMap,
                        currentUser = updatedCurrentUser,
                        statusBannerMessage = if (approve) {
                            "✅ ${request.userName} का जेंडर सफलतापूर्वक ${request.requestedGender.hindiLabel} में अपडेट व लॉक कर दिया गया।"
                        } else {
                            "❌ ${request.userName} का जेंडर बदलाव अनुरोध अस्वीकृत कर दिया गया।"
                        }
                    )
                }
                recordAuditLog(
                    actionSummary = if (approve) "जेंडर बदलाव अनुरोध स्वीकृत" else "जेंडर बदलाव अनुरोध अस्वीकृत",
                    targetDetails = "${request.userName} (${request.currentGender.shortLabel} → ${request.requestedGender.shortLabel})",
                    isHighAlert = true,
                    iconCategory = "SECURITY"
                )
            }.onFailure { err ->
                _uiState.update { s ->
                    s.copy(
                        statusBannerMessage = "जेंडर अनुरोध अपडेट करने में त्रुटि: ${err.localizedMessage ?: "पुनः प्रयास करें।"}"
                    )
                }
            }
        }
    }

    fun toggleReferralSheet(show: Boolean) {
        _uiState.update { it.copy(showReferralSheet = show) }
    }

    fun dismissStatusBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    // ========================================================================
    // SOCIAL MEDIA SUITE ACTIONS (STORIES, POSTS, REELS, FOLLOW, LIKES, COMMENTS)
    // ========================================================================
    fun selectHomeFeedMode(mode: Int) {
        val remoteCfg = _uiState.value.remoteUiConfig
        if (mode == 1 && !remoteCfg.reelsEnabled) {
            _uiState.update { it.copy(statusBannerMessage = "रील्स सेवा अभी अस्थायी रूप से बंद है।") }
            return
        }
        if (mode == 3 && !remoteCfg.storiesEnabled) {
            _uiState.update { it.copy(statusBannerMessage = "स्टोरीज़ सेवा अभी अस्थायी रूप से बंद है।") }
            return
        }
        _uiState.update { it.copy(homeFeedMode = mode) }
    }

    fun toggleFollowAuthor(authorId: String) {
        _uiState.update { state ->
            if (authorId == state.currentUser.uid || authorId == "self_profile_follow") {
                state.copy(isFollowingProfileSelfDemo = !state.isFollowingProfileSelfDemo)
            } else {
                val updated = if (authorId in state.followedAuthorIds) {
                    state.followedAuthorIds - authorId
                } else {
                    state.followedAuthorIds + authorId
                }
                state.copy(followedAuthorIds = updated)
            }
        }
    }

    fun togglePostLike(postId: String) {
        val target = _uiState.value.posts.find { it.id == postId }
        _uiState.update { state ->
            val updatedPosts = state.posts.map { post ->
                if (post.id == postId) {
                    val nowLiked = !post.isLiked
                    val nextLikes = if (nowLiked) post.likesCount + 1 else (post.likesCount - 1).coerceAtLeast(0)
                    post.copy(isLiked = nowLiked, likesCount = nextLikes)
                } else {
                    post
                }
            }
            state.copy(posts = updatedPosts)
        }
        val repo = firebaseRepo
        val uid = _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        if (repo != null && target != null && uid.isNotBlank()) {
            viewModelScope.launch {
                repo.togglePostLike(postId, uid, target.isLiked, target.likesCount)
            }
        }
    }

    fun addPostComment(postId: String, commentText: String) {
        val authorUid = activeSignedInUid()
        if (authorUid.isBlank()) {
            rejectUnauthorizedAction("⛔ टिप्पणी जोड़ने के लिए पहले साइन-इन करें।")
            return
        }
        val cleanText = sanitizeProfanity(
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(commentText)
        ).take(500)
        if (cleanText.isEmpty()) return
        val stateNow = _uiState.value
        val newComment = SocialComment(
            id = "c_${System.currentTimeMillis()}",
            authorId = authorUid,
            authorName = stateNow.currentUser.fullName.ifBlank { "सदस्य" },
            authorLocation = "${stateNow.currentUser.district}, ${stateNow.currentUser.state}".trim(',', ' '),
            avatarStyleId = stateNow.currentUser.avatarStyleId,
            text = cleanText,
            timeAgo = "अभी"
        )
        _uiState.update { state ->
            val updatedPosts = state.posts.map { post ->
                if (post.id == postId) {
                    post.copy(comments = post.comments + newComment)
                } else {
                    post
                }
            }
            state.copy(posts = updatedPosts)
        }
        firebaseRepo?.let { repo ->
            viewModelScope.launch { repo.addPostComment(postId, newComment) }
        }
    }

    fun toggleReelLike(reelId: String) {
        val target = _uiState.value.reels.find { it.id == reelId }
        _uiState.update { state ->
            val updatedReels = state.reels.map { reel ->
                if (reel.id == reelId) {
                    val nowLiked = !reel.isLiked
                    val nextLikes = if (nowLiked) reel.likesCount + 1 else (reel.likesCount - 1).coerceAtLeast(0)
                    reel.copy(isLiked = nowLiked, likesCount = nextLikes)
                } else {
                    reel
                }
            }
            state.copy(reels = updatedReels)
        }
        val repo = firebaseRepo
        val uid = _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        if (repo != null && target != null && uid.isNotBlank()) {
            viewModelScope.launch {
                repo.toggleReelLike(reelId, uid, target.isLiked, target.likesCount)
            }
        }
    }

    fun addReelComment(reelId: String, commentText: String) {
        val authorUid = activeSignedInUid()
        if (authorUid.isBlank()) {
            rejectUnauthorizedAction("⛔ रील पर टिप्पणी करने के लिए पहले साइन-इन करें।")
            return
        }
        val cleanText = sanitizeProfanity(
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(commentText)
        ).take(500)
        if (cleanText.isEmpty()) return
        val stateNow = _uiState.value
        val newComment = SocialComment(
            id = "rc_${System.currentTimeMillis()}",
            authorId = authorUid,
            authorName = stateNow.currentUser.fullName.ifBlank { "सदस्य" },
            authorLocation = "${stateNow.currentUser.district}, ${stateNow.currentUser.state}".trim(',', ' '),
            avatarStyleId = stateNow.currentUser.avatarStyleId,
            text = cleanText,
            timeAgo = "अभी"
        )
        _uiState.update { state ->
            val updatedReels = state.reels.map { reel ->
                if (reel.id == reelId) {
                    reel.copy(comments = reel.comments + newComment)
                } else {
                    reel
                }
            }
            state.copy(reels = updatedReels)
        }
        firebaseRepo?.let { repo ->
            viewModelScope.launch { repo.addReelComment(reelId, newComment) }
        }
    }

    fun markStoryViewed(storyId: String) {
        _uiState.update { state ->
            val updatedStories = state.stories.map { story ->
                if (story.id == storyId) {
                    story.copy(
                        isViewed = true,
                        viewsCount = story.viewsCount + 1
                    )
                } else {
                    story
                }
            }
            state.copy(stories = updatedStories)
        }
    }

    fun publishOwnStory(
        titleHindi: String,
        subtitleHindi: String,
        useMaaJasmaPhoto: Boolean,
        mediaUri: String? = null,
        creativeOverlay: com.example.ui.components.MediaCreativeOverlayConfig = com.example.ui.components.MediaCreativeOverlayConfig()
    ) {
        val uid = activeSignedInUid()
        if (uid.isBlank()) {
            rejectUnauthorizedAction("⛔ स्टोरी साझा करने के लिए पहले साइन-इन करें।")
            return
        }
        val user = _uiState.value.currentUser
        val cleanTitle = com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(titleHindi)
            .ifBlank { "॥ जय सती शिरोमणि माता जसमा ओडन ॥" }
        val cleanSub = com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(subtitleHindi)
            .ifBlank { "ओड राजपूत समाज परिवार की ओर से हार्दिक शुभकामनाएं!" }
        val cleanOverlayText = sanitizeProfanity(
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(creativeOverlay.overlayText)
        )
        val cleanLocalMedia = mediaUri?.trim().orEmpty()
        val storyId = "story_${System.currentTimeMillis()}"
        val newStory = SocialStory(
            id = storyId,
            authorId = uid,
            authorName = user.fullName.ifBlank { "सदस्य" },
            authorLocation = "${user.district}, ${user.state}".trim(',', ' '),
            avatarStyleId = user.avatarStyleId,
            titleHindi = cleanTitle,
            subtitleHindi = cleanSub,
            badgeText = "लाइव स्टोरी (24h)",
            timeAgo = "अभी अपलोड हुई",
            viewsCount = 1,
            isOwnStory = true,
            isViewed = false,
            visualThemeId = 0,
            useMaaJasmaPhoto = useMaaJasmaPhoto && cleanLocalMedia.isBlank(),
            mediaUrl = cleanLocalMedia,
            mediaType = if (cleanLocalMedia.isNotBlank()) "IMAGE" else "TEXT",
            mediaFilterId = creativeOverlay.mediaFilterId.ifBlank { "ORIGINAL" },
            overlayText = cleanOverlayText,
            overlayEmoji = creativeOverlay.overlayEmoji.trim(),
            overlayTextColorHex = creativeOverlay.overlayTextColorHex.ifBlank { "#FFFFFF" },
            overlayPosition = creativeOverlay.overlayPosition.ifBlank { "CENTER" },
            audioTrackName = creativeOverlay.audioTrackName.trim(),
            audioArtistName = creativeOverlay.audioArtistName.trim(),
            audioPreviewUrl = creativeOverlay.audioPreviewUrl.trim(),
            audioArtworkUrl = creativeOverlay.audioArtworkUrl.trim()
        )
        _uiState.update { state ->
            state.copy(
                stories = listOf(newStory) + state.stories,
                statusBannerMessage = if (cleanLocalMedia.isNotBlank()) {
                    "📤 आपकी स्टोरी मीडिया अपलोड हो रहा है..."
                } else {
                    "आपकी २४ घंटे की लाइव स्टोरी सफलतापूर्वक प्रकाशित हो गई है!"
                }
            )
        }
        val repo = firebaseRepo
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch {
                var finalMediaUrl = cleanLocalMedia
                var finalMediaType = if (cleanLocalMedia.isNotBlank()) "IMAGE" else "TEXT"
                if (cleanLocalMedia.startsWith("content://") || cleanLocalMedia.startsWith("file://")) {
                    val uri = runCatching { android.net.Uri.parse(cleanLocalMedia) }.getOrNull()
                    if (uri != null) {
                        repo.uploadSocialMedia(uri, "stories_media", uid).onSuccess { (uploadedUrl, detectedType) ->
                            finalMediaUrl = uploadedUrl
                            finalMediaType = detectedType
                        }.onFailure {
                            finalMediaUrl = ""
                            finalMediaType = "TEXT"
                        }
                    }
                }
                val finalStory = newStory.copy(
                    mediaUrl = finalMediaUrl,
                    mediaType = finalMediaType,
                    useMaaJasmaPhoto = useMaaJasmaPhoto && finalMediaUrl.isBlank()
                )
                repo.createStory(uid, finalStory, finalMediaUrl, finalMediaType)
                _uiState.update { state ->
                    state.copy(
                        stories = state.stories.map { s -> if (s.id == storyId) finalStory else s },
                        statusBannerMessage = "✅ आपकी २४ घंटे की लाइव स्टोरी सफलतापूर्वक प्रकाशित हो गई है!"
                    )
                }
            }
        }
    }

    fun addNewFeedPost(
        title: String,
        subtitle: String,
        caption: String,
        categoryTag: String,
        visualThemeId: Int,
        useMaaJasmaPhoto: Boolean,
        mediaUri: String? = null,
        creativeOverlay: com.example.ui.components.MediaCreativeOverlayConfig = com.example.ui.components.MediaCreativeOverlayConfig()
    ) {
        val uid = activeSignedInUid()
        if (uid.isBlank()) {
            rejectUnauthorizedAction("⛔ नई पोस्ट प्रकाशित करने के लिए पहले साइन-इन करें।")
            return
        }
        val user = _uiState.value.currentUser
        val cleanTitle = sanitizeProfanity(
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(title)
                .ifBlank { "ओड राजपूत समाज नया संदेश" }
        )
        val cleanSub = sanitizeProfanity(
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(subtitle)
                .ifBlank { "${user.district} से नया अपडेट".trim() }
        )
        val cleanCap = sanitizeProfanity(
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(caption)
                .ifBlank { "जय सती शिरोमणि माता जसमा ओडन! समाज परिवार के लिए नया संदेश।" }
        )
        val cleanOverlayText = sanitizeProfanity(
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(creativeOverlay.overlayText)
        )
        val cleanLocalMedia = mediaUri?.trim().orEmpty()
        val initialPostMediaType = when {
            cleanLocalMedia.isBlank() -> "TEXT"
            com.example.ui.components.isVideoMediaUrl(cleanLocalMedia, null, appContextRef) -> "VIDEO"
            else -> "IMAGE"
        }
        val postId = "post_${System.currentTimeMillis()}"

        val newPost = SocialPost(
            id = postId,
            authorId = uid,
            authorName = user.fullName.ifBlank { "सदस्य" },
            authorLocation = "${user.district}, ${user.state}".trim(',', ' '),
            authorDesignation = user.designation,
            avatarStyleId = user.avatarStyleId,
            timeAgo = "अभी-अभी",
            categoryTag = categoryTag.trim(),
            bannerTitleHindi = cleanTitle,
            bannerSubtitleHindi = cleanSub,
            captionHindi = cleanCap,
            likesCount = 0,
            isLiked = false,
            sharesCount = 0,
            viewsCount = 1,
            visualThemeId = visualThemeId,
            useMaaJasmaPhoto = useMaaJasmaPhoto && cleanLocalMedia.isBlank(),
            mediaUrl = cleanLocalMedia,
            mediaType = initialPostMediaType,
            mediaFilterId = creativeOverlay.mediaFilterId.ifBlank { "ORIGINAL" },
            overlayText = cleanOverlayText,
            overlayEmoji = creativeOverlay.overlayEmoji.trim(),
            overlayTextColorHex = creativeOverlay.overlayTextColorHex.ifBlank { "#FFFFFF" },
            overlayPosition = creativeOverlay.overlayPosition.ifBlank { "CENTER" },
            comments = emptyList()
        )
        _uiState.update { state ->
            state.copy(
                posts = listOf(newPost) + state.posts,
                statusBannerMessage = if (cleanLocalMedia.isNotBlank()) {
                    "📤 आपकी फोटो/वीडियो पोस्ट अपलोड हो रही है..."
                } else {
                    "✅ आपकी पोस्ट सफलतापूर्वक समाज फ़ीड में प्रकाशित हो गई है!"
                }
            )
        }
        val repo = firebaseRepo
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch {
                var finalMediaUrl = cleanLocalMedia
                var finalMediaType = initialPostMediaType
                if (cleanLocalMedia.startsWith("content://") || cleanLocalMedia.startsWith("file://")) {
                    val uri = runCatching { android.net.Uri.parse(cleanLocalMedia) }.getOrNull()
                    if (uri != null) {
                        repo.uploadSocialMedia(uri, "posts_media", uid).onSuccess { (uploadedUrl, detectedType) ->
                            finalMediaUrl = uploadedUrl
                            finalMediaType = detectedType
                        }.onFailure { err ->
                            finalMediaUrl = ""
                            finalMediaType = "TEXT"
                            _uiState.update {
                                it.copy(statusBannerMessage = "⚠️ मीडिया अपलोड त्रुटि: ${err.localizedMessage ?: "नेटवर्क जाँचें"}")
                            }
                        }
                    }
                }
                val finalPost = newPost.copy(
                    mediaUrl = finalMediaUrl,
                    mediaType = finalMediaType,
                    useMaaJasmaPhoto = useMaaJasmaPhoto && finalMediaUrl.isBlank()
                )
                repo.createPost(uid, finalPost, finalMediaUrl, finalMediaType)
                webSocketManager.publishEvent(
                    RealtimeSyncEvent(
                        type = RealtimeEventType.POST_UPDATED,
                        entityId = postId,
                        senderUid = uid,
                        summaryHindi = "नई समाज पोस्ट प्रकाशित"
                    )
                )
                _uiState.update { state ->
                    state.copy(
                        posts = state.posts.map { p -> if (p.id == postId) finalPost else p },
                        statusBannerMessage = "✅ आपकी पोस्ट सफलतापूर्वक प्रकाशित हो गई है!"
                    )
                }
            }
        }
    }

    fun editFeedPost(
        postId: String,
        title: String,
        subtitle: String,
        caption: String,
        categoryTag: String? = null,
        newMediaUri: String? = null
    ) {
        val targetPost = _uiState.value.posts.find { it.id == postId }
        if (targetPost == null || !canModifyOwnedEntity(targetPost.authorId)) {
            rejectUnauthorizedAction("⛔ अनुमति अस्वीकृत: केवल पोस्ट के मालिक या सुपर एडमिन ही इसे संपादित कर सकते हैं।")
            return
        }
        val cleanTitle = sanitizeProfanity(com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(title))
        val cleanSub = sanitizeProfanity(com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(subtitle))
        val cleanCap = sanitizeProfanity(com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(caption))
        val cleanNewMedia = newMediaUri?.trim()
        _uiState.update { state ->
            state.copy(
                posts = state.posts.map { post ->
                    if (post.id == postId) {
                        post.copy(
                            bannerTitleHindi = cleanTitle.ifBlank { post.bannerTitleHindi },
                            bannerSubtitleHindi = cleanSub,
                            captionHindi = cleanCap.ifBlank { post.captionHindi },
                            categoryTag = categoryTag?.trim()?.takeIf { it.isNotBlank() } ?: post.categoryTag,
                            mediaUrl = cleanNewMedia ?: post.mediaUrl,
                            useMaaJasmaPhoto = if (!cleanNewMedia.isNullOrBlank()) false else post.useMaaJasmaPhoto
                        )
                    } else post
                },
                statusBannerMessage = if (!cleanNewMedia.isNullOrBlank() && (cleanNewMedia.startsWith("content://") || cleanNewMedia.startsWith("file://"))) {
                    "📤 पोस्ट और नया मीडिया अपडेट हो रहा है..."
                } else {
                    "✅ पोस्ट सफलतापूर्वक अपडेट हो गई!"
                }
            )
        }
        val repo = firebaseRepo
        val uid = activeSignedInUid()
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch {
                var finalMediaUrl: String? = cleanNewMedia
                var finalMediaType: String? = null
                if (!cleanNewMedia.isNullOrBlank() && (cleanNewMedia.startsWith("content://") || cleanNewMedia.startsWith("file://"))) {
                    val uri = runCatching { android.net.Uri.parse(cleanNewMedia) }.getOrNull()
                    if (uri != null) {
                        repo.uploadSocialMedia(uri, "posts_media", uid).onSuccess { (uploadedUrl, detectedType) ->
                            finalMediaUrl = uploadedUrl
                            finalMediaType = detectedType
                        }.onFailure {
                            finalMediaUrl = null
                        }
                    }
                }
                repo.updatePost(
                    postId = postId,
                    titleHindi = cleanTitle,
                    subtitleHindi = cleanSub,
                    captionHindi = cleanCap,
                    categoryTag = categoryTag,
                    mediaUrl = finalMediaUrl,
                    mediaType = finalMediaType
                ).onSuccess {
                    if (finalMediaUrl != null) {
                        _uiState.update { state ->
                            state.copy(
                                posts = state.posts.map { p ->
                                    if (p.id == postId) p.copy(
                                        mediaUrl = finalMediaUrl ?: p.mediaUrl,
                                        mediaType = finalMediaType ?: p.mediaType
                                    ) else p
                                },
                                statusBannerMessage = "✅ पोस्ट सफलतापूर्वक अपडेट हो गई!"
                            )
                        }
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(statusBannerMessage = "⚠️ पोस्ट अपडेट करने में त्रुटि: ${err.localizedMessage ?: "कृपया पुनः प्रयास करें"}")
                    }
                }
            }
        }
    }

    fun deleteFeedPost(postId: String) {
        val targetPost = _uiState.value.posts.find { it.id == postId }
        if (targetPost == null || !canModifyOwnedEntity(targetPost.authorId)) {
            rejectUnauthorizedAction("⛔ अनुमति अस्वीकृत: केवल पोस्ट के मालिक या सुपर एडमिन ही इसे हटा सकते हैं।")
            return
        }
        _uiState.update { state ->
            state.copy(
                posts = state.posts.filterNot { it.id == postId },
                savedPostIds = state.savedPostIds - postId,
                statusBannerMessage = "🗑️ पोस्ट स्थायी रूप से हटा दी गई है!"
            )
        }
        val repo = firebaseRepo
        if (repo != null) {
            viewModelScope.launch {
                repo.deletePost(postId).onFailure { err ->
                    _uiState.update {
                        it.copy(statusBannerMessage = "⚠️ पोस्ट हटाने में त्रुटि: ${err.localizedMessage ?: "पुनः प्रयास करें"}")
                    }
                }
            }
        }
    }

    fun clearReelUploadError() {
        _uiState.update { it.copy(reelUploadError = null) }
    }

    private fun copyUriToTempVideoFile(
        context: android.content.Context,
        sourceUri: android.net.Uri,
        ext: String
    ): java.io.File? {
        return try {
            val pendingDir = getPendingReelsDir(context)
            val safeExt = ext.ifBlank { "mp4" }
            val outFile = java.io.File(pendingDir, "reel_${System.currentTimeMillis()}.$safeExt")
            val input = context.contentResolver.openInputStream(sourceUri) ?: return null
            input.use { inStream ->
                java.io.FileOutputStream(outFile).use { outStream ->
                    val buffer = ByteArray(64 * 1024)
                    var totalCopied = 0L
                    while (true) {
                        val read = inStream.read(buffer)
                        if (read <= 0) break
                        totalCopied += read
                        if (totalCopied > 150L * 1024L * 1024L) {
                            runCatching { outFile.delete() }
                            throw IllegalArgumentException("वीडियो फ़ाइल 150 MB से छोटी होनी चाहिए।")
                        }
                        outStream.write(buffer, 0, read)
                    }
                    outStream.flush()
                }
            }
            if (outFile.exists() && outFile.length() > 0L) {
                outFile
            } else {
                runCatching { outFile.delete() }
                null
            }
        } catch (e: IllegalArgumentException) {
            throw e
        } catch (t: Throwable) {
            Log.w("SamajViewModel", "Pending video copy warning: ${t.message}")
            null
        }
    }

    fun addNewReel(
        reelTitle: String,
        caption: String,
        audioTrack: String,
        visualThemeId: Int,
        useMaaJasmaPhoto: Boolean,
        mediaUri: String? = null,
        creativeOverlay: com.example.ui.components.MediaCreativeOverlayConfig = com.example.ui.components.MediaCreativeOverlayConfig(),
        onUploadSuccess: (String) -> Unit = {},
        onUploadFailure: (String) -> Unit = {}
    ) {
        val uid = activeSignedInUid()
        if (uid.isBlank()) {
            val msg = "नई रील प्रकाशित करने के लिए पहले साइन-इन करें।"
            rejectUnauthorizedAction("⛔ $msg")
            onUploadFailure(msg)
            return
        }
        if (_uiState.value.isUploadingReel) {
            return
        }
        val user = _uiState.value.currentUser
        val cleanLocalMedia = mediaUri?.trim().orEmpty()
        val initialReelMediaType = when {
            cleanLocalMedia.isBlank() -> "TEXT"
            com.example.ui.components.isVideoMediaUrl(cleanLocalMedia, null, appContextRef) -> "VIDEO"
            else -> "IMAGE"
        }
        val cleanOverlayText = sanitizeProfanity(
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(creativeOverlay.overlayText)
        )
        val reelId = "reel_${System.currentTimeMillis()}"
        val newReel = SocialReel(
            id = reelId,
            authorId = uid,
            authorName = user.fullName.ifBlank { "सदस्य" },
            authorLocation = "${user.district}, ${user.state}".trim(',', ' '),
            avatarStyleId = user.avatarStyleId,
            reelTitleHindi = sanitizeProfanity(
                com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(reelTitle)
                    .ifBlank { "ओड राजपूत समाज गौरव रील" }
            ),
            captionHindi = sanitizeProfanity(
                com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(caption)
                    .ifBlank { "सती शिरोमणि माता जसमा ओडन एवं सूर्यवंशी क्षत्रिय गौरव। #OadRajput" }
            ),
            audioTrackName = creativeOverlay.audioTrackName.trim()
                .ifBlank { audioTrack.trim() }
                .ifBlank { "ओरिजिनल ऑडियो" },
            viewsCount = 1,
            viewsLabel = "1 व्यू",
            likesCount = 0,
            isLiked = false,
            sharesCount = 0,
            visualThemeId = visualThemeId,
            useMaaJasmaPhoto = useMaaJasmaPhoto && cleanLocalMedia.isBlank(),
            mediaUrl = cleanLocalMedia,
            mediaType = initialReelMediaType,
            mediaFilterId = creativeOverlay.mediaFilterId.ifBlank { "ORIGINAL" },
            overlayText = cleanOverlayText,
            overlayEmoji = creativeOverlay.overlayEmoji.trim(),
            overlayTextColorHex = creativeOverlay.overlayTextColorHex.ifBlank { "#FFFFFF" },
            overlayPosition = creativeOverlay.overlayPosition.ifBlank { "CENTER" },
            audioArtistName = creativeOverlay.audioArtistName.trim(),
            audioPreviewUrl = creativeOverlay.audioPreviewUrl.trim(),
            audioArtworkUrl = creativeOverlay.audioArtworkUrl.trim(),
            comments = emptyList()
        )
        pendingOpenAdminDashboardAfterAuth = false
        setAdminExitedToUserApp(exited = true, uid = uid)

        val repo = firebaseRepo
        if (repo == null) {
            val errMsg = "सर्वर कनेक्शन उपलब्ध नहीं है। कृपया इंटरनेट जाँच कर पुनः प्रयास करें।"
            _uiState.update { state ->
                state.copy(
                    isUploadingReel = false,
                    reelUploadProgress = 0f,
                    reelUploadError = errMsg,
                    reelUploadStatusLabel = "",
                    isShowingAdminDashboard = false,
                    statusBannerMessage = "⚠️ $errMsg"
                )
            }
            onUploadFailure(errMsg)
            return
        }

        _uiState.update { state ->
            state.copy(
                isShowingAdminDashboard = false,
                isUploadingReel = true,
                reelUploadProgress = 0.03f,
                reelUploadError = null,
                reelUploadStatusLabel = if (initialReelMediaType == "VIDEO") {
                    "वीडियो तैयार किया जा रहा है..."
                } else if (initialReelMediaType == "IMAGE") {
                    "फोटो अपलोड हो रही है..."
                } else {
                    "रील प्रकाशित हो रही है..."
                },
                statusBannerMessage = "📤 आपकी रील अपलोड हो रही है..."
            )
        }

        viewModelScope.launch {
            var localVideoFileToDeleteOnSuccess: java.io.File? = null
            try {
                var finalMediaUrl = cleanLocalMedia
                var finalMediaType = initialReelMediaType
                var finalThumbnailUrl = ""
                val localUri = if (cleanLocalMedia.startsWith("content://", ignoreCase = true) ||
                    cleanLocalMedia.startsWith("file://", ignoreCase = true)
                ) {
                    runCatching { android.net.Uri.parse(cleanLocalMedia) }.getOrNull()
                } else null
                val trackedPendingFile = pendingLocalVideoFile?.takeIf { it.exists() && it.length() > 0L }
                val fallbackContentUriStr = pendingOriginalVideoUri?.takeIf {
                    it.startsWith("content://", ignoreCase = true)
                } ?: cleanLocalMedia.takeIf { it.startsWith("content://", ignoreCase = true) }

                if (localUri != null || trackedPendingFile != null) {
                    val appCtx = appContextRef
                    val resolvedMime = appCtx?.let { ctx ->
                        val probeUri = localUri ?: fallbackContentUriStr?.let { runCatching { android.net.Uri.parse(it) }.getOrNull() }
                        probeUri?.let { runCatching { ctx.contentResolver.getType(it) }.getOrNull() }
                    }.orEmpty()
                    val isVideo = trackedPendingFile != null ||
                        initialReelMediaType.equals("VIDEO", ignoreCase = true) ||
                        resolvedMime.startsWith("video/", ignoreCase = true)

                    if (isVideo) {
                        finalMediaType = "VIDEO"
                        val pathHint = trackedPendingFile?.absolutePath
                            ?: localUri?.takeIf { it.scheme.equals("file", ignoreCase = true) }?.path.orEmpty()
                        val videoMime = resolvedMime.takeIf { it.startsWith("video/", ignoreCase = true) }
                            ?: when {
                                pathHint.endsWith(".webm", ignoreCase = true) -> "video/webm"
                                pathHint.endsWith(".3gp", ignoreCase = true) -> "video/3gpp"
                                pathHint.endsWith(".mov", ignoreCase = true) -> "video/quicktime"
                                else -> "video/mp4"
                            }
                        val ext = when {
                            videoMime.contains("webm", ignoreCase = true) -> "webm"
                            videoMime.contains("3gpp", ignoreCase = true) -> "3gp"
                            videoMime.contains("quicktime", ignoreCase = true) -> "mov"
                            else -> "mp4"
                        }
                        val verifiedVideoFile: java.io.File = run {
                            // 1. Prefer verified persistent file in pending_reels
                            if (trackedPendingFile != null) {
                                localVideoFileToDeleteOnSuccess = trackedPendingFile
                                return@run trackedPendingFile
                            }
                            // 2. If passed URI is explicitly file://, verify that real local file (never content://!)
                            if (localUri != null && localUri.scheme.equals("file", ignoreCase = true)) {
                                val filePath = localUri.path.orEmpty()
                                val candidate = if (filePath.isNotBlank()) java.io.File(filePath) else null
                                if (candidate != null && candidate.exists() && candidate.length() > 0L) {
                                    localVideoFileToDeleteOnSuccess = candidate
                                    pendingLocalVideoFile = candidate
                                    return@run candidate
                                }
                            }
                            // 3. Fallback copy from original content:// URI via ContentResolver before showing any error
                            val contentUri = fallbackContentUriStr?.let {
                                runCatching { android.net.Uri.parse(it) }.getOrNull()
                            }
                            if (appCtx != null && contentUri != null && contentUri.scheme.equals("content", ignoreCase = true)) {
                                val fileSize = runCatching {
                                    appCtx.contentResolver.openAssetFileDescriptor(contentUri, "r")?.use { it.length } ?: -1L
                                }.getOrDefault(-1L)
                                if (fileSize > 150L * 1024L * 1024L) {
                                    throw IllegalArgumentException("वीडियो फ़ाइल 150 MB से छोटी होनी चाहिए।")
                                }
                                val copied = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                    copyUriToTempVideoFile(appCtx, contentUri, ext)
                                }
                                if (copied != null && copied.exists() && copied.length() > 0L) {
                                    pendingLocalVideoFile = copied
                                    localVideoFileToDeleteOnSuccess = copied
                                    return@run copied
                                }
                            }
                            throw IllegalStateException("वीडियो फ़ाइल उपलब्ध नहीं है। कृपया गैलरी से दोबारा चुनें।")
                        }
                        val uploadUri = android.net.Uri.fromFile(verifiedVideoFile)
                        val videoRef = com.google.firebase.storage.FirebaseStorage.getInstance().reference
                            .child("reels/videos/${uid}_${System.currentTimeMillis()}.$ext")
                        val metadata = com.google.firebase.storage.StorageMetadata.Builder()
                            .setContentType(videoMime)
                            .build()
                        _uiState.update {
                            it.copy(
                                reelUploadProgress = 0.06f,
                                reelUploadStatusLabel = "वीडियो अपलोड हो रहा है..."
                            )
                        }
                        val uploadTask = videoRef.putFile(uploadUri, metadata)
                        uploadTask.addOnProgressListener { snap ->
                            val total = snap.totalByteCount
                            if (total > 0L) {
                                val pct = (0.06f + 0.84f * (snap.bytesTransferred.toFloat() / total.toFloat()))
                                    .coerceIn(0.06f, 0.90f)
                                _uiState.update { st ->
                                    st.copy(
                                        reelUploadProgress = pct,
                                        reelUploadStatusLabel = "वीडियो अपलोड हो रहा है (${(pct * 100f).toInt()}%)..."
                                    )
                                }
                            }
                        }
                        val uploadSnapshot = uploadTask.await()
                        if (uploadSnapshot.error != null) {
                            throw uploadSnapshot.error!!
                        }
                        if (uploadSnapshot.totalByteCount > 0L && uploadSnapshot.bytesTransferred < uploadSnapshot.totalByteCount) {
                            throw IllegalStateException("वीडियो अपलोड अधूरा रह गया। कृपया पुनः प्रयास करें।")
                        }
                        val downloadUrl = try {
                            videoRef.downloadUrl.await().toString()
                        } catch (se: com.google.firebase.storage.StorageException) {
                            if (se.errorCode == com.google.firebase.storage.StorageException.ERROR_OBJECT_NOT_FOUND) {
                                Log.w("SamajViewModel", "Retrying downloadUrl once after brief propagation delay for ${videoRef.path} (bucket=${videoRef.bucket})")
                                kotlinx.coroutines.delay(500L)
                                videoRef.downloadUrl.await().toString()
                            } else {
                                throw se
                            }
                        }
                        if (downloadUrl.isBlank()) {
                            throw IllegalStateException("वीडियो का डाउनलोड लिंक प्राप्त नहीं हुआ।")
                        }
                        finalMediaUrl = downloadUrl

                        _uiState.update {
                            it.copy(
                                reelUploadProgress = 0.93f,
                                reelUploadStatusLabel = "थंबनेल तैयार हो रहा है..."
                            )
                        }
                        finalThumbnailUrl = runCatching {
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                repo.extractAndUploadVideoThumbnail(uploadUri, "reels/videos", uid)
                            }
                        }.getOrDefault("")
                    } else if (localUri != null) {
                        _uiState.update {
                            it.copy(
                                reelUploadProgress = 0.35f,
                                reelUploadStatusLabel = "फोटो अपलोड हो रही है..."
                            )
                        }
                        var uploadErr: Throwable? = null
                        repo.uploadSocialMedia(localUri, "reels_media", uid)
                            .onSuccess { (uploadedUrl, detectedType) ->
                                finalMediaUrl = uploadedUrl
                                finalMediaType = detectedType
                            }
                            .onFailure { err ->
                                uploadErr = err
                            }
                        if (uploadErr != null) {
                            throw uploadErr!!
                        }
                        if (finalMediaType.equals("VIDEO", ignoreCase = true)) {
                            finalThumbnailUrl = runCatching {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                    repo.extractAndUploadVideoThumbnail(localUri, "reels/videos", uid)
                                }
                            }.getOrDefault("")
                        }
                    }
                }

                _uiState.update {
                    it.copy(
                        reelUploadProgress = 0.96f,
                        reelUploadStatusLabel = "रील प्रकाशित हो रही है..."
                    )
                }

                val finalVideoUrl = if (finalMediaType.equals("VIDEO", ignoreCase = true)) finalMediaUrl else ""
                val finalReel = newReel.copy(
                    mediaUrl = finalMediaUrl,
                    mediaType = finalMediaType,
                    videoUrl = finalVideoUrl,
                    thumbnailUrl = finalThumbnailUrl,
                    useMaaJasmaPhoto = useMaaJasmaPhoto && finalMediaUrl.isBlank()
                )
                val createResult = repo.createReel(uid, finalReel, finalMediaUrl, finalMediaType, finalThumbnailUrl)
                if (createResult.isFailure) {
                    throw (createResult.exceptionOrNull()
                        ?: IllegalStateException("Firestore में रील सेव नहीं हो सकी।"))
                }

                // Delete local pending video file ONLY after Firestore write succeeds
                localVideoFileToDeleteOnSuccess?.let { file ->
                    val appCtx = appContextRef
                    val pendingRoot = appCtx?.let { getPendingReelsDir(it).absolutePath }
                    val cacheRoot = appCtx?.cacheDir?.absolutePath
                    val isManagedTempFile = (pendingRoot != null && file.absolutePath.startsWith(pendingRoot)) ||
                        (cacheRoot != null && file.absolutePath.startsWith(cacheRoot))
                    if (isManagedTempFile) {
                        runCatching { if (file.exists()) file.delete() }
                    }
                }
                clearPendingReelSelection(deleteFile = false)

                webSocketManager.publishEvent(
                    RealtimeSyncEvent(
                        type = RealtimeEventType.REEL_UPDATED,
                        entityId = reelId,
                        senderUid = uid,
                        summaryHindi = "नई समाज रील प्रकाशित"
                    )
                )
                pendingOpenAdminDashboardAfterAuth = false
                setAdminExitedToUserApp(exited = true, uid = uid)
                _uiState.update { state ->
                    state.copy(
                        reels = listOf(finalReel) + state.reels.filterNot { it.id == reelId },
                        isShowingAdminDashboard = false,
                        activeServiceModule = null,
                        showSettingsScreen = false,
                        currentTab = MainTab.REELS,
                        focusedReelId = reelId,
                        isUploadingReel = false,
                        reelUploadProgress = 1f,
                        reelUploadError = null,
                        reelUploadStatusLabel = "",
                        statusBannerMessage = "✅ आपकी रील सफलतापूर्वक प्रकाशित हो गई है!"
                    )
                }
                onUploadSuccess(reelId)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (t: Throwable) {
                val errMsg = t.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "नेटवर्क या स्टोरेज अनुमति जाँच कर पुनः प्रयास करें।"
                Log.w("SamajViewModel", "Reel upload failed safely: $errMsg", t)
                _uiState.update { state ->
                    state.copy(
                        isUploadingReel = false,
                        reelUploadProgress = 0f,
                        reelUploadError = errMsg,
                        reelUploadStatusLabel = "",
                        isShowingAdminDashboard = false,
                        statusBannerMessage = "⚠️ रील अपलोड नहीं हो सकी: $errMsg"
                    )
                }
                onUploadFailure(errMsg)
            }
        }
    }

    fun editReel(
        reelId: String,
        title: String,
        caption: String,
        audioTrack: String,
        newMediaUri: String? = null
    ) {
        val targetReel = _uiState.value.reels.find { it.id == reelId }
        if (targetReel == null || !canModifyOwnedEntity(targetReel.authorId)) {
            rejectUnauthorizedAction("⛔ अनुमति अस्वीकृत: केवल रील के मालिक या सुपर एडमिन ही इसे संपादित कर सकते हैं।")
            return
        }
        val cleanTitle = sanitizeProfanity(com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(title))
        val cleanCap = sanitizeProfanity(com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(caption))
        val cleanAudio = audioTrack.trim()
        val cleanNewMedia = newMediaUri?.trim()
        val optimisticIsVideo = !cleanNewMedia.isNullOrBlank() &&
            com.example.ui.components.isVideoMediaUrl(cleanNewMedia, null, appContextRef)
        _uiState.update { state ->
            state.copy(
                reels = state.reels.map { reel ->
                    if (reel.id == reelId) {
                        reel.copy(
                            reelTitleHindi = cleanTitle.ifBlank { reel.reelTitleHindi },
                            captionHindi = cleanCap.ifBlank { reel.captionHindi },
                            audioTrackName = cleanAudio.ifBlank { reel.audioTrackName },
                            mediaUrl = cleanNewMedia ?: reel.mediaUrl,
                            videoUrl = when {
                                cleanNewMedia.isNullOrBlank() -> reel.videoUrl
                                optimisticIsVideo -> cleanNewMedia
                                else -> ""
                            },
                            mediaType = when {
                                cleanNewMedia.isNullOrBlank() -> reel.mediaType
                                optimisticIsVideo -> "VIDEO"
                                else -> "IMAGE"
                            },
                            useMaaJasmaPhoto = if (!cleanNewMedia.isNullOrBlank()) false else reel.useMaaJasmaPhoto
                        )
                    } else reel
                },
                statusBannerMessage = if (!cleanNewMedia.isNullOrBlank() && (cleanNewMedia.startsWith("content://") || cleanNewMedia.startsWith("file://"))) {
                    "📤 रील और नया वीडियो/इमेज अपडेट हो रहा है..."
                } else {
                    "✅ रील सफलतापूर्वक अपडेट हो गई!"
                }
            )
        }
        val repo = firebaseRepo
        val uid = activeSignedInUid()
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch {
                var finalMediaUrl: String? = cleanNewMedia
                var finalMediaType: String? = null
                var finalThumbnailUrl: String? = null
                if (!cleanNewMedia.isNullOrBlank() && (cleanNewMedia.startsWith("content://") || cleanNewMedia.startsWith("file://"))) {
                    val uri = runCatching { android.net.Uri.parse(cleanNewMedia) }.getOrNull()
                    if (uri != null) {
                        repo.uploadSocialMedia(uri, "reels_media", uid).onSuccess { (uploadedUrl, detectedType) ->
                            finalMediaUrl = uploadedUrl
                            finalMediaType = detectedType
                        }.onFailure { err ->
                            finalMediaUrl = null
                            _uiState.update {
                                it.copy(statusBannerMessage = "⚠️ रील मीडिया अपलोड त्रुटि: ${err.localizedMessage ?: "नेटवर्क जाँचें"}")
                            }
                            return@launch
                        }
                        if (finalMediaType.equals("VIDEO", ignoreCase = true)) {
                            finalThumbnailUrl = runCatching {
                                repo.extractAndUploadVideoThumbnail(uri, "reels_media", uid)
                            }.getOrNull()?.takeIf { it.isNotBlank() }
                        }
                    }
                }
                repo.updateReel(
                    reelId = reelId,
                    titleHindi = cleanTitle,
                    captionHindi = cleanCap,
                    audioTrackName = cleanAudio,
                    mediaUrl = finalMediaUrl,
                    mediaType = finalMediaType,
                    thumbnailUrl = finalThumbnailUrl
                ).onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            reels = state.reels.map { r ->
                                if (r.id == reelId) {
                                    val updatedUrl = finalMediaUrl ?: r.mediaUrl
                                    val updatedType = finalMediaType ?: r.mediaType
                                    val updatedVideoUrl = if (updatedType.equals("VIDEO", ignoreCase = true)) updatedUrl else r.videoUrl
                                    r.copy(
                                        mediaUrl = updatedUrl,
                                        videoUrl = updatedVideoUrl,
                                        mediaType = updatedType,
                                        thumbnailUrl = finalThumbnailUrl ?: r.thumbnailUrl
                                    )
                                } else r
                            },
                            statusBannerMessage = "✅ रील सफलतापूर्वक अपडेट हो गई!"
                        )
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(statusBannerMessage = "⚠️ रील अपडेट करने में त्रुटि: ${err.localizedMessage ?: "पुनः प्रयास करें"}")
                    }
                }
            }
        }
    }

    fun deleteReel(reelId: String) {
        val targetReel = _uiState.value.reels.find { it.id == reelId }
        if (targetReel == null || !canModifyOwnedEntity(targetReel.authorId)) {
            rejectUnauthorizedAction("⛔ अनुमति अस्वीकृत: केवल रील के मालिक या सुपर एडमिन ही इसे हटा सकते हैं।")
            return
        }
        _uiState.update { state ->
            state.copy(
                reels = state.reels.filterNot { it.id == reelId },
                statusBannerMessage = "🗑️ रील स्थायी रूप से हटा दी गई है!"
            )
        }
        val repo = firebaseRepo
        if (repo != null) {
            viewModelScope.launch {
                repo.deleteReel(reelId).onFailure { err ->
                    _uiState.update {
                        it.copy(statusBannerMessage = "⚠️ रील हटाने में त्रुटि: ${err.localizedMessage ?: "पुनः प्रयास करें"}")
                    }
                }
            }
        }
    }

    fun toggleSavePost(postId: String) {
        _uiState.update { state ->
            val updated = if (postId in state.savedPostIds) {
                state.savedPostIds - postId
            } else {
                state.savedPostIds + postId
            }
            state.copy(savedPostIds = updated)
        }
    }

    // ========================================================================
    // 5 COMMUNITY UTILITY MODULES ACTIONS (सेवा केंद्र / SAMAJ SERVICES)
    // ========================================================================
    fun openServiceModule(module: SamajServiceModule?) {
        val remoteCfg = _uiState.value.remoteUiConfig
        if (module == SamajServiceModule.MATRIMONY && !remoteCfg.matrimonyEnabled) {
            _uiState.update { it.copy(statusBannerMessage = "वैवाहिक केंद्र अभी अस्थायी रूप से बंद है।") }
            return
        }
        if (module == SamajServiceModule.JOBS_BUSINESS && !remoteCfg.jobsEnabled) {
            _uiState.update { it.copy(statusBannerMessage = "व्यापार व रोजगार सेवा अभी अस्थायी रूप से बंद है।") }
            return
        }
        if (module == SamajServiceModule.BLOOD_SOS && !remoteCfg.bloodDonorEnabled) {
            _uiState.update { it.copy(statusBannerMessage = "रक्तदान नेटवर्क अभी अस्थायी रूप से बंद है।") }
            return
        }
        _uiState.update {
            it.copy(
                activeServiceModule = module,
                statusBannerMessage = null
            )
        }
    }

    // 1. MATRIMONY HUB ACTIONS (समाज वैवाहिक केंद्र)
    fun setMatrimonyGenderFilter(gender: MatrimonyGender?) {
        _uiState.update { it.copy(matrimonyGenderFilter = gender) }
    }

    fun setMatrimonyAgeRange(minAge: Int, maxAge: Int) {
        _uiState.update { it.copy(matrimonyMinAge = minAge, matrimonyMaxAge = maxAge) }
    }

    fun toggleExcludeSelfGotra(exclude: Boolean) {
        _uiState.update { it.copy(excludeSelfGotra = exclude) }
    }

    fun toggleExcludeNanihalGotra(exclude: Boolean) {
        _uiState.update { it.copy(excludeNanihalGotra = exclude) }
    }

    fun updateUserMatrimonyGotras(selfGotra: String, nanihalGotra: String) {
        _uiState.update {
            it.copy(
                userSelfGotraForMatrimony = selfGotra.trim().ifBlank { "चौहान" },
                userNanihalGotraForMatrimony = nanihalGotra.trim().ifBlank { "भाटी" }
            )
        }
    }

    fun setMatrimonyManglikFilter(status: ManglikStatus?) {
        _uiState.update { it.copy(matrimonyManglikFilter = status) }
    }

    fun setMatrimonySearchQuery(query: String) {
        _uiState.update { it.copy(matrimonySearchQuery = query) }
    }

    fun toggleMatrimonyShortlist(profileId: String) {
        val updated = SamajRepository.toggleMatrimonyShortlist(profileId)
        _uiState.update { state ->
            state.copy(matrimonyProfiles = updated)
        }
    }

    fun registerMatrimonyProfile(
        fullName: String,
        gender: MatrimonyGender,
        age: Int,
        heightText: String,
        gotraSelf: String,
        gotraNanihal: String,
        education: String,
        occupation: String,
        annualIncome: String,
        district: String,
        state: String,
        manglikStatus: ManglikStatus,
        birthDetails: String,
        fatherDetails: String,
        motherName: String,
        familyBackground: String,
        allowGuardianPhone: Boolean,
        guardianPhone: String
    ) {
        val newProfile = MatrimonyProfile(
            id = "mat_${System.currentTimeMillis()}",
            fullName = fullName.trim().ifBlank { "कुंवर/कुंवरी ओड राजपूत" },
            gender = gender,
            age = age.coerceIn(18, 50),
            heightText = heightText.trim().ifBlank { "5'7\"" },
            gotraSelf = gotraSelf.trim().ifBlank { "राठौड़" },
            gotraNanihal = gotraNanihal.trim().ifBlank { "परमार" },
            education = education.trim().ifBlank { "स्नातक (Graduate)" },
            occupation = occupation.trim().ifBlank { "प्राइवेट / राजकीय सेवा" },
            annualIncomeLabel = annualIncome.trim().ifBlank { "₹8.0 लाख / वार्षिक" },
            district = district.trim().ifBlank { _uiState.value.currentUser.district },
            state = state.trim().ifBlank { _uiState.value.currentUser.state },
            manglikStatus = manglikStatus,
            birthTimeAndPlace = birthDetails.trim().ifBlank { "कुंडली मिलान हेतु उपलब्ध" },
            fatherNameAndOccupation = fatherDetails.trim().ifBlank { "प्रतिष्ठित समाज सदस्य" },
            motherName = motherName.trim().ifBlank { "गृहिणी" },
            familyBackground = familyBackground.trim().ifBlank { "संस्कारी एवं शिक्षित ओड राजपूत परिवार।" },
            guardianRelation = "अभिभावक (माता-पिता)",
            guardianPermissionForPhone = allowGuardianPhone,
            guardianPhoneText = if (allowGuardianPhone) guardianPhone.trim() else "अभिभावक अनुमति के बाद दृश्य",
            avatarStyleId = if (gender == MatrimonyGender.GROOM) 1 else 3,
            isShortlisted = true
        )
        val updatedProfiles = SamajRepository.addMatrimonyProfile(newProfile)
        _uiState.update { current ->
            current.copy(
                matrimonyProfiles = updatedProfiles,
                statusBannerMessage = "वैवाहिक बायो-डाटा (${newProfile.candidateName}) सफलतापूर्वक पंजीकृत होकर सूची में जुड़ गया है!"
            )
        }
        val repo = firebaseRepo
        val uid = _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch { repo.createMatrimonyProfile(uid, newProfile) }
        }
    }

    // 2. JOB & BUSINESS EXCHANGE ACTIONS (व्यापार व रोजगार हब)
    fun setJobsOrBusinessSubTab(subTab: Int) {
        _uiState.update { it.copy(jobsOrBusinessSubTab = subTab) }
    }

    fun setSelectedJobCategory(category: JobCategory?) {
        _uiState.update { it.copy(selectedJobCategory = category) }
    }

    fun setJobBusinessSearchQuery(query: String) {
        _uiState.update { it.copy(jobBusinessSearchQuery = query) }
    }

    fun applyForJob(jobId: String) {
        val updated = SamajRepository.markJobApplied(jobId)
        _uiState.update { state ->
            state.copy(
                jobListings = updated,
                statusBannerMessage = "आपका आवेदन और बायो-डाटा नियोक्ता को सफलतापूर्वक भेज दिया गया है!"
            )
        }
        val repo = firebaseRepo
        val uid = _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch { repo.applyForJob(jobId, uid) }
        }
    }

    fun postNewJobListing(
        titleHindi: String,
        companyName: String,
        location: String,
        category: JobCategory,
        salaryRange: String,
        experience: String,
        descriptionHindi: String,
        contactPhone: String
    ) {
        val user = _uiState.value.currentUser
        val newJob = SamajJobListing(
            id = "job_${System.currentTimeMillis()}",
            titleHindi = titleHindi.trim().ifBlank { "साइट इंजीनियर / सुपरवाइजर आवश्यकता" },
            companyOrProjectName = companyName.trim().ifBlank { "${user.fullName} एंटरप्राइजेज" },
            location = location.trim().ifBlank { "${user.district}, ${user.state}" },
            category = category,
            salaryRange = salaryRange.trim().ifBlank { "₹25,000 – ₹40,000 / माह" },
            experienceRequired = experience.trim().ifBlank { "फ्रेशर / अनुभवी" },
            descriptionHindi = descriptionHindi.trim().ifBlank { "ओड राजपूत समाज के युवाओं को विशेष प्राथमिकता।" },
            postedByMemberName = user.fullName,
            postedByDesignation = user.designation,
            contactPhone = contactPhone.trim(),
            timeAgo = "अभी प्रकाशित"
        )
        val updatedJobs = SamajRepository.addJobPosting(newJob)
        _uiState.update { state ->
            state.copy(
                jobListings = updatedJobs,
                statusBannerMessage = "नया रोजगार विज्ञापन ('${newJob.titleHindi}') तुरंत सूची में जोड़ दिया गया है!"
            )
        }
        val repo = firebaseRepo
        val uid = _uiState.value.firebaseAuthUid ?: user.uid
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch { repo.createJob(uid, newJob) }
        }
    }

    fun postNewBusinessListing(
        businessName: String,
        categoryLabel: String,
        city: String,
        stateName: String,
        servicesDescription: String,
        contactPhone: String
    ) {
        val user = _uiState.value.currentUser
        val newBiz = SamajBusinessListing(
            id = "biz_${System.currentTimeMillis()}",
            businessNameHindi = businessName.trim().ifBlank { "माँ जसमा कंस्ट्रक्शन & ट्रेडर्स" },
            categoryLabel = categoryLabel.trim().ifBlank { "व्यापार एवं सेवाएं" },
            ownerName = user.fullName,
            gotra = user.gotraOrLineage,
            city = city.trim().ifBlank { user.district },
            state = stateName.trim().ifBlank { user.state },
            servicesDescription = servicesDescription.trim().ifBlank { "समाज बंधुओं के लिए उच्च गुणवत्ता की सेवाएं एवं विशेष छूट।" },
            contactPhone = contactPhone.trim(),
            whatsappAvailable = true,
            isVerifiedSamajEnterprise = true,
            establishedYear = "2026"
        )
        val updatedBiz = SamajRepository.addBusinessListing(newBiz)
        _uiState.update { state ->
            state.copy(
                businessListings = updatedBiz,
                statusBannerMessage = "आपका प्रतिष्ठान ('${newBiz.businessName}') समाज व्यापार निर्देशिका में तुरंत जुड़ गया है!"
            )
        }
        val repo = firebaseRepo
        val uid = _uiState.value.firebaseAuthUid ?: user.uid
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch { repo.createBusiness(uid, newBiz) }
        }
    }

    // 3. EMERGENCY BLOOD DONOR NETWORK ACTIONS (आपातकालीन रक्तदान SOS)
    fun updateCurrentUserBloodDonorProfile(
        bloodGroup: BloodGroup,
        isActiveDonor: Boolean,
        allowCall: Boolean = _uiState.value.currentUserAllowBloodCall
    ) {
        val currentUser = _uiState.value.currentUser
        val updatedDonors = SamajRepository.upsertCurrentUserBloodDonor(
            user = currentUser,
            bloodGroup = bloodGroup,
            isAvailable = isActiveDonor,
            allowCall = allowCall
        )
        _uiState.update { state ->
            state.copy(
                currentUserBloodGroup = bloodGroup,
                isCurrentUserActiveDonor = isActiveDonor,
                currentUserAllowBloodCall = allowCall,
                bloodDonors = updatedDonors,
                statusBannerMessage = if (isActiveDonor) {
                    "रक्तदाता पंजीकरण सक्रिय: '${currentUser.fullName}' (${bloodGroup.label} • ${currentUser.district}, ${currentUser.state}) अब आपातकालीन रक्तदाता सूची में लाइव हैं!"
                } else {
                    "आपकी रक्तदाता उपलब्धता स्थिति 'निष्क्रिय' के रूप में अपडेट कर दी गई है।"
                }
            )
        }
        val repo = firebaseRepo
        val uid = _uiState.value.firebaseAuthUid ?: currentUser.uid
        val ownRecord = updatedDonors.firstOrNull { it.isCurrentUser || it.memberId == currentUser.uid }
        if (repo != null && uid.isNotBlank() && ownRecord != null) {
            val validCoords = LiveGpsLocationHelper.isValidNonZeroCoord(
                currentUser.latitude,
                currentUser.longitude
            )
            val syncedRecord = ownRecord.copy(
                memberId = uid,
                latitude = if (validCoords) currentUser.latitude else null,
                longitude = if (validCoords) currentUser.longitude else null,
                locationUpdatedAtMillis = if (validCoords) currentUser.locationUpdatedAtMillis else 0L
            )
            viewModelScope.launch { repo.upsertBloodDonor(uid, syncedRecord) }
        }
    }

    fun setBloodDonorFilters(
        group: BloodGroup?,
        stateName: String?,
        districtName: String?,
        tehsilName: String? = null
    ) {
        _uiState.update {
            it.copy(
                bloodFilterGroup = group,
                bloodFilterState = stateName,
                bloodFilterDistrict = districtName,
                bloodFilterTehsil = tehsilName
            )
        }
    }

    fun postBloodSosRequest(
        patientName: String,
        hospitalName: String,
        district: String,
        stateName: String,
        bloodGroup: BloodGroup,
        unitsNeeded: Int,
        urgencyNote: String,
        contactPhone: String
    ) {
        val user = _uiState.value.currentUser
        val newSos = BloodSosRequest(
            id = "sos_${System.currentTimeMillis()}",
            patientName = patientName.trim().ifBlank { "आपातकालीन मरीज" },
            hospitalName = hospitalName.trim().ifBlank { "जिला चिकित्सालय" },
            district = district.trim().ifBlank { user.district },
            state = stateName.trim().ifBlank { user.state },
            requiredBloodGroup = bloodGroup,
            unitsNeeded = unitsNeeded.coerceAtLeast(1),
            urgencyNote = urgencyNote.trim().ifBlank { "अति आवश्यक: तुरंत रक्तदान हेतु संपर्क करें।" },
            contactPersonName = user.fullName,
            contactPhone = contactPhone.trim(),
            timeAgo = "अभी (आपातकालीन SOS)"
        )
        val updatedSos = SamajRepository.addBloodSosRequest(newSos)
        _uiState.update { state ->
            state.copy(
                bloodSosRequests = updatedSos,
                statusBannerMessage = "आपातकालीन रक्तदान SOS अलर्ट समाज नेटवर्क में प्रसारित कर दिया गया है!"
            )
        }
        val repo = firebaseRepo
        val uid = _uiState.value.firebaseAuthUid ?: user.uid
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch { repo.createBloodSos(uid, newSos) }
        }
    }

    // 4. EVENTS & CONDOLENCE BOARD ACTIONS (उत्सव कैलेंडर व शोक संदेश)
    fun setEventsOrCondolenceSubTab(subTab: Int) {
        _uiState.update { it.copy(eventsOrCondolenceSubTab = subTab) }
    }

    fun toggleEventRsvp(eventId: String) {
        val currentEvent = _uiState.value.calendarEvents.find { it.id == eventId }
        val wasRsvped = currentEvent?.isUserRsvped ?: false
        val oldCount = currentEvent?.rsvpCount ?: 0
        _uiState.update { state ->
            val updated = state.calendarEvents.map { ev ->
                if (ev.id == eventId) {
                    val nextRsvp = !ev.isUserRsvped
                    val nextCount = if (nextRsvp) ev.rsvpCount + 1 else (ev.rsvpCount - 1).coerceAtLeast(0)
                    ev.copy(isUserRsvped = nextRsvp, rsvpCount = nextCount)
                } else {
                    ev
                }
            }
            state.copy(calendarEvents = updated)
        }
        val repo = firebaseRepo
        val uid = _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch { repo.toggleEventRsvp(eventId, uid, wasRsvped, oldCount) }
        }
    }

    fun offerShraddhanjali(noticeId: String) {
        val currentNotice = _uiState.value.condolenceNotices.find { it.id == noticeId }
        val alreadyOffered = currentNotice?.hasOfferedShraddhanjali ?: false
        val oldCount = currentNotice?.shraddhanjaliCount ?: 0
        _uiState.update { state ->
            val updated = state.condolenceNotices.map { item ->
                if (item.id == noticeId && !item.hasOfferedShraddhanjali) {
                    item.copy(
                        hasOfferedShraddhanjali = true,
                        shraddhanjaliCount = item.shraddhanjaliCount + 1
                    )
                } else {
                    item
                }
            }
            state.copy(
                condolenceNotices = updated,
                statusBannerMessage = "ईश्वर दिवंगत पुण्यात्मा को श्रीचरणों में स्थान दें। ॐ शांति 🙏"
            )
        }
        val repo = firebaseRepo
        val uid = _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        if (!alreadyOffered && repo != null && uid.isNotBlank()) {
            viewModelScope.launch { repo.offerShraddhanjali(noticeId, uid, oldCount) }
        }
    }

    fun postCondolenceNotice(
        deceasedName: String,
        ageYears: Int,
        gotra: String,
        villageOrCity: String,
        district: String,
        stateName: String,
        demiseDateHindi: String,
        uthavanaDateHindi: String,
        prayerVenueHindi: String,
        bereavedFamilyText: String,
        contactPhone: String
    ) {
        val newNotice = CondolenceNotice(
            id = "cond_${System.currentTimeMillis()}",
            deceasedFullName = deceasedName.trim().ifBlank { "स्व. समाज वरिष्ठ सदस्य" },
            ageYears = ageYears.coerceIn(1, 115),
            gotra = gotra.trim().ifBlank { "ओड राजपूत" },
            villageOrWard = villageOrCity.trim().ifBlank { _uiState.value.currentUser.villageOrWard },
            district = district.trim().ifBlank { _uiState.value.currentUser.district },
            state = stateName.trim().ifBlank { _uiState.value.currentUser.state },
            demiseDateHindi = demiseDateHindi.trim().ifBlank { "दिनांक: आज" },
            uthavanaOrPagdiDateHindi = uthavanaDateHindi.trim().ifBlank { "उठावना व पगड़ी रस्म: शीघ्र सूचित किया जाएगा" },
            prayerVenueHindi = prayerVenueHindi.trim().ifBlank { "निज निवास / समाज भवन" },
            bereavedFamilyText = bereavedFamilyText.trim().ifBlank { "शोकाकुल: समस्त परिवार" },
            contactPhone = contactPhone.trim().ifBlank { "" },
            shraddhanjaliCount = 1,
            hasOfferedShraddhanjali = true
        )
        _uiState.update { state ->
            state.copy(
                condolenceNotices = listOf(newNotice) + state.condolenceNotices,
                statusBannerMessage = "शोक संदेश एवं उठावना सूचना समाज बोर्ड पर दर्ज हो गई है।"
            )
        }
        val repo = firebaseRepo
        val uid = _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch { repo.createCondolence(uid, newNotice) }
        }
    }

    // 5. EDUCATION & ADMINISTRATIVE MENTORSHIP ACTIONS (शिक्षा एवं प्रशासनिक मार्गदर्शन)
    fun requestMentorGuidance(mentorId: String, studentTopicNote: String) {
        _uiState.update { state ->
            val updated = state.mentorProfiles.map { mentor ->
                if (mentor.id == mentorId) {
                    mentor.copy(
                        hasRequestedGuidance = true,
                        studentsGuidedCount = mentor.studentsGuidedCount + 1
                    )
                } else {
                    mentor
                }
            }
            state.copy(
                mentorProfiles = updated,
                statusBannerMessage = "मेंटर को आपका करियर मार्गदर्शन अनुरोध ('${studentTopicNote.ifBlank { "परीक्षा रणनीति" }}') भेज दिया गया है!"
            )
        }
    }

    // 6. VERIFIED DIGITAL SAMAJ ID CARD ACTIONS (डिजिटल पहचान पत्र)
    fun toggleDigitalIdOrientation() {
        _uiState.update { it.copy(isDigitalIdHorizontal = !it.isDigitalIdHorizontal) }
    }

    fun setShowDigitalIdModalInProfile(show: Boolean) {
        _uiState.update { it.copy(showDigitalIdModalInProfile = show) }
    }

    // 7. TRANSPARENT DONATION & DIGITAL RECEIPT ACTIONS (डिजिटल दान एवं ई-रसीद)
    fun makeContributionAndGenerateReceipt(
        causeId: String,
        amountInr: Int,
        donorName: String,
        donorGotra: String,
        paymentMethodLabel: String,
        sankalpNote: String
    ) {
        val cleanAmount = amountInr.coerceAtLeast(11)
        val currentState = _uiState.value
        val targetCause = currentState.donationCauses.find { it.id == causeId }
            ?: currentState.donationCauses.firstOrNull()
        val resolvedCauseId = targetCause?.id ?: causeId.ifBlank { "samaj_general_fund" }
        val resolvedCauseTitle = targetCause?.titleHindi ?: "अखिल भारतीय ओड राजपूत समाज विकास कोष"
        val resolvedTrustName = targetCause?.trustOrTempleNameHindi
            ?: currentState.trustBankConfig.trustNameHindi
        val receiptNum = "OAD-RCPT-2026-${(1000..9999).random()}"
        val utrNum = "UPI-${(100000000000L..999999999999L).random()}"
        val newReceipt = DigitalDonationReceipt(
            receiptNumber = receiptNum,
            causeId = resolvedCauseId,
            causeTitleHindi = resolvedCauseTitle,
            trustNameHindi = resolvedTrustName,
            donorNameHindi = donorName.trim().ifBlank { currentState.currentUser.fullName },
            donorGotraHindi = donorGotra.trim().ifBlank { currentState.currentUser.gotraOrLineage },
            donorLocationHindi = "${currentState.currentUser.district}, ${currentState.currentUser.state}",
            amountInr = cleanAmount,
            paymentMethodLabel = paymentMethodLabel,
            transactionRefId = utrNum,
            dateTimeHindi = "आज • अभी सत्यापित (Instant E-Receipt)",
            sankalpNoteHindi = sankalpNote.trim().ifBlank { "कुलदेवी सती शिरोमणि माता जसमा ओडन के चरणों में सादर समर्पित।" }
        )
        _uiState.update { state ->
            val updatedCauses = state.donationCauses.map { cause ->
                if (cause.id == resolvedCauseId) {
                    cause.copy(
                        raisedAmountInr = cause.raisedAmountInr + cleanAmount.toLong(),
                        donorsCount = cause.donorsCount + 1
                    )
                } else {
                    cause
                }
            }
            state.copy(
                donationCauses = updatedCauses,
                donationReceipts = listOf(newReceipt) + state.donationReceipts,
                latestGeneratedReceipt = newReceipt,
                statusBannerMessage = "₹$cleanAmount का दान सफल! आधिकारिक डिजिटल ई-रसीद ($receiptNum) जारी कर दी गई है।"
            )
        }
        val repo = firebaseRepo
        val uid = _uiState.value.firebaseAuthUid ?: currentState.currentUser.uid
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch { repo.recordDonation(uid, resolvedCauseId, cleanAmount, newReceipt) }
        }
    }

    fun dismissLatestReceiptModal() {
        _uiState.update { it.copy(latestGeneratedReceipt = null) }
    }

    // 8. DHARMASHALA & STUDENT HOSTEL BOOKING ACTIONS (धर्मशाला एवं छात्रावास बुकिंग)
    fun setStayCategoryFilter(category: StayFacilityCategory) {
        _uiState.update { it.copy(selectedStayCategory = category) }
    }

    fun setStayCityFilter(city: String?) {
        _uiState.update { it.copy(selectedStayCityFilter = city) }
    }

    fun bookDharmashalaOrHostel(
        facilityId: String,
        guestName: String,
        checkInDate: String,
        checkOutDate: String,
        guestsOrBedsCount: Int,
        purpose: String
    ) {
        val cleanGuest = guestName.trim().ifBlank { _uiState.value.currentUser.fullName }
        val cleanIn = checkInDate.trim().ifBlank { "आगामी सोमवार" }
        val cleanOut = checkOutDate.trim().ifBlank { "आगामी बुधवार" }
        val cleanPurpose = purpose.trim().ifBlank { "माता जसमा दर्शन / शैक्षणिक प्रवास" }
        val (updatedListings, updatedBookings) = SamajRepository.createDharmashalaBooking(
            facilityId = facilityId,
            guestName = cleanGuest,
            checkInDate = cleanIn,
            checkOutDate = cleanOut,
            guestsOrBedsCount = guestsOrBedsCount,
            purpose = cleanPurpose
        )
        val latestBooking = updatedBookings.firstOrNull()
        val latestRef = latestBooking?.bookingRefId ?: "BK-OAD"
        val facilityName = latestBooking?.bhavanName ?: "धर्मशाला"
        _uiState.update { state ->
            state.copy(
                dharmashalaListings = updatedListings,
                dharmashalaBookings = updatedBookings,
                statusBannerMessage = "बुकिंग कन्फर्म ($latestRef): $facilityName में आपका कक्ष/बेड तुरंत आरक्षित हो गया है!"
            )
        }
        val repo = firebaseRepo
        val uid = _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        if (repo != null && uid.isNotBlank() && latestBooking != null) {
            viewModelScope.launch { repo.createDharmashalaBooking(uid, latestBooking) }
        }
    }

    // 9. LEGAL & POLICE/ADMINISTRATIVE AID ACTIONS (कानूनी व प्रशासनिक सहायता प्रकोष्ठ)
    fun setLegalAidCategoryFilter(category: LegalAidCategory?) {
        _uiState.update { it.copy(selectedLegalCategory = category) }
    }

    fun requestLegalAidConsultation(advisorId: String, caseSummaryNote: String) {
        _uiState.update { state ->
            val updated = state.legalAdvisors.map { adv ->
                if (adv.id == advisorId) {
                    adv.copy(
                        hasRequestedConsultation = true,
                        familiesHelpedCount = adv.familiesHelpedCount + 1
                    )
                } else {
                    adv
                }
            }
            state.copy(
                legalAdvisors = updated,
                statusBannerMessage = "गोपनीय विधिक/प्रशासनिक परामर्श अनुरोध ('${caseSummaryNote.ifBlank { "कानूनी मार्गदर्शन" }}') दर्ज हो गया है!"
            )
        }
    }

    // 10. DIGITAL COMMUNITY PANCHAYAT & POLLS ACTIONS (समाज विचार-मंथन व वोटिंग)
    fun castVoteInPoll(pollId: String, optionId: String) {
        val voterId = _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        val updatedPolls = SamajRepository.castVoteInPoll(pollId, optionId, voterId)
        val liveUpdated = _uiState.value.panchayatPolls.map { poll ->
            if (poll.id == pollId && voterId !in poll.votedUserIds) {
                poll.copy(
                    options = poll.options.map { opt ->
                        if (opt.optionId == optionId) opt.copy(votesCount = opt.votesCount + 1) else opt
                    },
                    selectedOptionId = optionId,
                    votedUserIds = poll.votedUserIds + voterId
                )
            } else {
                poll
            }
        }
        val targetPoll = liveUpdated.find { it.id == pollId }
        _uiState.update { state ->
            state.copy(
                panchayatPolls = if (liveUpdated.isNotEmpty()) liveUpdated else updatedPolls,
                statusBannerMessage = "आपका मत (Vote) डिजिटल समाज पंचायत में सफलतापूर्वक दर्ज हो गया है!"
            )
        }
        val repo = firebaseRepo
        if (repo != null && voterId.isNotBlank() && targetPoll != null) {
            viewModelScope.launch { repo.updatePollVote(pollId, targetPoll.options, voterId) }
        }
    }

    fun createNewCommunityPoll(
        titleHindi: String,
        categoryBadgeHindi: String,
        option1: String,
        option2: String,
        option3: String
    ) {
        val pollId = "poll_${System.currentTimeMillis()}"
        val voterId = _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        val newPoll = SamajPanchayatPoll(
            id = pollId,
            titleHindi = titleHindi.trim().ifBlank { "समाज शिक्षा एवं युवा रोजगार पर नया पंचायती प्रस्ताव" },
            categoryBadgeHindi = categoryBadgeHindi.trim().ifBlank { "⚖️ समाज जनमत प्रस्ताव" },
            proposedByCommitteeHindi = "प्रस्तावकर्ता: ${_uiState.value.currentUser.fullName} (${_uiState.value.currentUser.district})",
            deadlineLabelHindi = "अभी लाइव • नया समाज जनमत",
            descriptionHindi = "समाज बंधुओं के प्रत्यक्ष डिजिटल मतदान हेतु प्रस्तुत प्रस्ताव।",
            options = listOf(
                SamajPollOption("${pollId}_1", option1.trim().ifBlank { "✅ पूर्ण सहमत (100% समर्थन)" }, 1),
                SamajPollOption("${pollId}_2", option2.trim().ifBlank { "⚖️ आंशिक संशोधन के साथ सहमत" }, 0),
                SamajPollOption("${pollId}_3", option3.trim().ifBlank { "🤔 पंचायत बैठक में चर्चा हो" }, 0)
            ),
            selectedOptionId = "${pollId}_1",
            elderConsensusSummaryHindi = "नया प्रस्ताव लाइव हो चुका है—सभी समाज बंधु अपना मत दर्ज करें।",
            votedUserIds = setOf(voterId)
        )
        val updatedPolls = SamajRepository.addPollRecord(newPoll)
        _uiState.update { state ->
            state.copy(
                panchayatPolls = listOf(newPoll) + state.panchayatPolls.filterNot { it.id == pollId },
                statusBannerMessage = "नया समाज पंचायत पोल सफलतापूर्वक प्रकाशित कर दिया गया है!"
            )
        }
        val repo = firebaseRepo
        if (repo != null && voterId.isNotBlank()) {
            viewModelScope.launch { repo.createPoll(voterId, newPoll) }
        }
    }

    // ========================================================================
    // 12. SUPER ADMIN PANEL & CONTENT MANAGEMENT CONSOLE ACTIONS
    // ========================================================================

    // TAB A: दान व ट्रस्ट खाता प्रबंधन (Donation & Bank Account Manager)
    fun adminUpdateTrustBankAccount(
        trustNameHindi: String,
        bankName: String,
        accountHolderName: String,
        accountNumber: String,
        ifscCode: String,
        officialUpiId: String,
        qrCodeTitleLabel: String,
        qrCodeThemeStyle: Int,
        customQrImageUri: String? = _uiState.value.trustBankConfig.customQrImageUri
    ) {
        val cleanUpi = officialUpiId.trim().ifBlank { "maajasma.patandham@sbi" }
        val cleanTrust = trustNameHindi.trim().ifBlank { _uiState.value.trustBankConfig.trustNameHindi }
        val updatedConfig = TrustBankAccountConfig(
            trustNameHindi = cleanTrust,
            bankName = bankName.trim().ifBlank { _uiState.value.trustBankConfig.bankName },
            accountHolderName = accountHolderName.trim().ifBlank { _uiState.value.trustBankConfig.accountHolderName },
            accountNumber = accountNumber.trim().ifBlank { _uiState.value.trustBankConfig.accountNumber },
            ifscCode = ifscCode.trim().uppercase().ifBlank { _uiState.value.trustBankConfig.ifscCode },
            officialUpiId = cleanUpi,
            qrCodeTitleLabel = qrCodeTitleLabel.trim().ifBlank { _uiState.value.trustBankConfig.qrCodeTitleLabel },
            qrCodeThemeStyle = qrCodeThemeStyle.coerceIn(0, 2),
            customQrImageUri = customQrImageUri,
            lastUpdatedByAdmin = "सुपर एडमिन पोर्टल • अभी अपडेटेड"
        )
        _uiState.update { state ->
            // Also propagate the updated official UPI ID & trust name to the primary temple cause
            val updatedCauses = state.donationCauses.mapIndexed { index, cause ->
                if (index == 0) {
                    cause.copy(
                        trustOrTempleNameHindi = cleanTrust,
                        officialUpiId = cleanUpi
                    )
                } else {
                    cause
                }
            }
            state.copy(
                trustBankConfig = updatedConfig,
                donationCauses = updatedCauses,
                statusBannerMessage = "🏦 ट्रस्ट बैंक खाता, IFSC (${updatedConfig.ifscCode}), UPI ($cleanUpi) और QR कोड सफलतापूर्वक अपडेट हो गए हैं!"
            )
        }
        val repo = firebaseRepo
        if (repo != null) {
            viewModelScope.launch { repo.saveTrustBankConfig(updatedConfig) }
        }
    }

    fun adminToggleInvalidateDonationReceipt(receiptNumber: String) {
        _uiState.update { state ->
            val nextSet = if (receiptNumber in state.invalidatedReceiptNumbers) {
                state.invalidatedReceiptNumbers - receiptNumber
            } else {
                state.invalidatedReceiptNumbers + receiptNumber
            }
            val actionWord = if (receiptNumber in nextSet) "अमान्य (Invalidated)" else "पुनः सत्यापित (Re-validated)"
            state.copy(
                invalidatedReceiptNumbers = nextSet,
                statusBannerMessage = "रसीद संख्या $receiptNumber को एडमिन द्वारा '$actionWord' चिन्हित किया गया।"
            )
        }
    }

    fun adminGenerateOfficialDonationReceipt(
        donorName: String,
        donorGotra: String,
        donorLocation: String,
        amountInr: Int,
        transactionId: String,
        causeTitle: String
    ) {
        val cleanAmount = amountInr.coerceAtLeast(11)
        val receiptNum = "OAD-ADM-2026-${(1000..9999).random()}"
        val cleanTxn = transactionId.trim().ifBlank { "UPI-ADM-${(100000000L..999999999L).random()}" }
        val newReceipt = DigitalDonationReceipt(
            receiptNumber = receiptNum,
            causeId = "cause_patan_mandir",
            causeTitleHindi = causeTitle.trim().ifBlank { "पाटन धाम माता जसमा मंदिर एवं समाज विकास कोष" },
            trustNameHindi = _uiState.value.trustBankConfig.trustNameHindi,
            donorNameHindi = donorName.trim().ifBlank { "दानदाता समाज सदस्य" },
            donorGotraHindi = donorGotra.trim().ifBlank { "ओड राजपूत (सूर्यवंश)" },
            donorLocationHindi = donorLocation.trim().ifBlank { "राजस्थान / गुजरात" },
            amountInr = cleanAmount,
            paymentMethodLabel = "सुपर एडमिन वेरीफाइड (बैंक/UPI)",
            transactionRefId = cleanTxn,
            dateTimeHindi = "आज • एडमिन द्वारा जारी",
            sankalpNoteHindi = "सुपर एडमिन कंसोल द्वारा सत्यापित एवं जारी आधिकारिक डिजिटल रसीद।"
        )
        _uiState.update { state ->
            state.copy(
                donationReceipts = listOf(newReceipt) + state.donationReceipts,
                latestGeneratedReceipt = newReceipt,
                statusBannerMessage = "✅ एडमिन द्वारा नई ई-रसीद ($receiptNum • ₹$cleanAmount) सफलतापूर्वक जनरेट की गई!"
            )
        }
    }

    // TAB B: वैवाहिक व कुंडली मिलान नियंत्रण (Matrimony & Kundali Milan Console)
    fun adminApproveMatrimonyProfile(profileId: String) {
        _uiState.update { state ->
            val cfg = state.kundaliMilanConfig
            val updatedCfg = cfg.copy(
                approvedProfileIds = cfg.approvedProfileIds + profileId,
                rejectedProfileIds = cfg.rejectedProfileIds - profileId
            )
            state.copy(
                kundaliMilanConfig = updatedCfg,
                statusBannerMessage = "✅ वैवाहिक बायो-डाटा को सुपर एडमिन द्वारा 'सत्यापित एवं स्वीकृत (Approved)' कर दिया गया है।"
            )
        }
    }

    fun adminRejectMatrimonyProfile(profileId: String) {
        _uiState.update { state ->
            val cfg = state.kundaliMilanConfig
            val updatedCfg = cfg.copy(
                rejectedProfileIds = cfg.rejectedProfileIds + profileId,
                approvedProfileIds = cfg.approvedProfileIds - profileId
            )
            state.copy(
                kundaliMilanConfig = updatedCfg,
                statusBannerMessage = "🚫 संदिग्ध/अपूर्ण वैवाहिक प्रोफाइल को अस्वीकृत (Rejected) कर सार्वजनिक सूची से हटा दिया गया है।"
            )
        }
    }

    fun adminUpdateKundaliMilanRules(
        minRequiredGuna: Int,
        enforceSelfGotraExclusion: Boolean,
        enforceNanihalGotraExclusion: Boolean,
        strictManglikCompatibility: Boolean,
        requireNadiDoshaCheck: Boolean
    ) {
        _uiState.update { state ->
            val updatedCfg = state.kundaliMilanConfig.copy(
                minRequiredGuna = minRequiredGuna.coerceIn(12, 32),
                enforceSelfGotraExclusion = enforceSelfGotraExclusion,
                enforceNanihalGotraExclusion = enforceNanihalGotraExclusion,
                strictManglikCompatibility = strictManglikCompatibility,
                requireNadiDoshaCheck = requireNadiDoshaCheck
            )
            state.copy(
                kundaliMilanConfig = updatedCfg,
                excludeSelfGotra = enforceSelfGotraExclusion,
                excludeNanihalGotra = enforceNanihalGotraExclusion,
                statusBannerMessage = "🔮 अष्टकूट ३६ गुण एवं गोत्र मिलान नियम (न्यूनतम ${updatedCfg.minRequiredGuna}/36 गुण) अपडेट कर दिए गए हैं!"
            )
        }
    }

    fun evaluateAshtakootKundaliMatch(
        groomProfile: MatrimonyProfile,
        brideProfile: MatrimonyProfile
    ): KundaliGunaScoreReport {
        val cfg = _uiState.value.kundaliMilanConfig
        val sameSelfGotra = groomProfile.gotraSelf.equals(brideProfile.gotraSelf, ignoreCase = true)
        val sameNanihalGotra = groomProfile.gotraNanihal.equals(brideProfile.gotraNanihal, ignoreCase = true) ||
            groomProfile.gotraSelf.equals(brideProfile.gotraNanihal, ignoreCase = true) ||
            brideProfile.gotraSelf.equals(groomProfile.gotraNanihal, ignoreCase = true)

        val gotraValid = (!cfg.enforceSelfGotraExclusion || !sameSelfGotra) &&
            (!cfg.enforceNanihalGotraExclusion || !sameNanihalGotra)

        val manglikCompatible = if (!cfg.strictManglikCompatibility) {
            true
        } else {
            groomProfile.manglikStatus == brideProfile.manglikStatus ||
                groomProfile.manglikStatus == ManglikStatus.ANSHIK ||
                brideProfile.manglikStatus == ManglikStatus.ANSHIK
        }

        // Deterministic Ashtakoot calculation based on candidate IDs & attributes
        val seed = (groomProfile.fullName.hashCode() xor brideProfile.fullName.hashCode()).let { if (it < 0) -it else it }
        val varna = 1
        val vashya = 1 + (seed % 2)
        val tara = 2 + (seed % 2)
        val yoni = 2 + ((seed / 3) % 3)
        val maitri = 3 + ((seed / 5) % 3)
        val gana = 4 + ((seed / 7) % 3)
        val bhakoot = 5 + ((seed / 11) % 3)
        val nadi = if (sameSelfGotra) 0 else (6 + ((seed / 13) % 3))
        val total = (varna + vashya + tara + yoni + maitri + gana + bhakoot + nadi).coerceIn(14, 34)

        val verdict = when {
            !gotraValid -> "❌ अमान्य मिलान: स्वगोत्र / ननिहाल गोत्र समानता दोष (ओड राजपूत परंपरा विरुद्ध)"
            !manglikCompatible -> "⚠️ मांगलिक दोष असंतुलन: विशेष शांति पूजा/परामर्श आवश्यक ($total/36 गुण)"
            total < cfg.minRequiredGuna -> "⚠️ गुण कम हैं ($total/36 — न्यूनतम ${cfg.minRequiredGuna} गुण आवश्यक)"
            total >= 27 -> "✅ सर्वोत्तम राजसी मिलान ($total/36 गुण • गोत्र व मांगलिक पूर्णतः शुभ)"
            else -> "✅ उत्तम शास्त्र-सम्मत वैवाहिक मिलान ($total/36 गुण • शुभ)"
        }

        return KundaliGunaScoreReport(
            groomName = groomProfile.fullName,
            brideName = brideProfile.fullName,
            groomGotra = "${groomProfile.gotraSelf} (ननिहाल: ${groomProfile.gotraNanihal})",
            brideGotra = "${brideProfile.gotraSelf} (ननिहाल: ${brideProfile.gotraNanihal})",
            groomManglik = groomProfile.manglikStatus.hindiLabel,
            brideManglik = brideProfile.manglikStatus.hindiLabel,
            varnaGuna = varna,
            vashyaGuna = vashya,
            taraGuna = tara,
            yoniGuna = yoni,
            grahaMaitriGuna = maitri,
            ganaGuna = gana,
            bhakootGuna = bhakoot,
            nadiGuna = nadi,
            gotraValid = gotraValid,
            manglikCompatible = manglikCompatible,
            verdictHindi = verdict
        )
    }

    // TAB C: ऑल-कंटेंट मॉडरेटर (Universal Content Controller - Super Admin Only)
    fun adminDeletePost(postId: String) {
        if (!isVerifiedSuperAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल सत्यापित सुपर एडमिन ही अन्य सदस्यों की पोस्ट हटा सकते हैं।")
            return
        }
        _uiState.update { state ->
            state.copy(
                posts = state.posts.filterNot { it.id == postId },
                statusBannerMessage = "🗑️ सुपर एडमिन ने पोस्ट को समाज फ़ीड से स्थायी रूप से हटा दिया है।"
            )
        }
        val repo = firebaseRepo
        if (repo != null) {
            viewModelScope.launch { repo.deletePost(postId) }
        }
    }

    fun adminDeleteReel(reelId: String) {
        if (!isVerifiedSuperAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल सत्यापित सुपर एडमिन ही अन्य सदस्यों की रील हटा सकते हैं।")
            return
        }
        _uiState.update { state ->
            state.copy(
                reels = state.reels.filterNot { it.id == reelId },
                statusBannerMessage = "🗑️ सुपर एडमिन ने रील को रील्स प्लेयर से स्थायी रूप से हटा दिया है।"
            )
        }
        val repo = firebaseRepo
        if (repo != null) {
            viewModelScope.launch { repo.deleteReel(reelId) }
        }
    }

    fun adminDeleteStory(storyId: String) {
        val targetStory = _uiState.value.stories.find { it.id == storyId }
        if (targetStory == null || !canModifyOwnedEntity(targetStory.authorId)) {
            rejectUnauthorizedAction("⛔ केवल स्टोरी के मालिक या सुपर एडमिन ही इसे हटा सकते हैं।")
            return
        }
        _uiState.update { state ->
            state.copy(
                stories = state.stories.filterNot { it.id == storyId },
                statusBannerMessage = "🗑️ स्टोरी को सुरक्षित रूप से हटा दिया गया है।"
            )
        }
    }

    fun adminDeleteBloodDonor(donorId: String) {
        if (!isVerifiedAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल अधिकृत एडमिन ही रक्तदाता प्रविष्टि हटा सकते हैं।")
            return
        }
        _uiState.update { state ->
            state.copy(
                bloodDonors = state.bloodDonors.filterNot { it.id == donorId },
                statusBannerMessage = "🗑️ रक्तदाता प्रविष्टि को एडमिन द्वारा सूची से हटा दिया गया है।"
            )
        }
    }

    fun adminToggleBlockMember(memberUid: String) {
        if (!isVerifiedAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल अधिकृत एडमिन ही सदस्य को ब्लॉक या अनब्लॉक कर सकते हैं।")
            return
        }
        _uiState.update { state ->
            val nextBlocked = if (memberUid in state.blockedMemberIds) {
                state.blockedMemberIds - memberUid
            } else {
                state.blockedMemberIds + memberUid
            }
            val memberName = state.allMembers.find { it.uid == memberUid }?.fullName ?: "सदस्य"
            val msg = if (memberUid in nextBlocked) {
                "🚫 '$memberName' को ब्लॉक कर डायरेक्टरी से प्रतिबंधित कर दिया गया है।"
            } else {
                "✅ '$memberName' को अनब्लॉक कर पुनः डायरेक्टरी में बहाल कर दिया गया है।"
            }
            state.copy(
                blockedMemberIds = nextBlocked,
                statusBannerMessage = msg
            )
        }
    }

    fun adminToggleVerifiedRajputiShield(memberUid: String) {
        _uiState.update { state ->
            var targetName = "सदस्य"
            var newStatus = true
            val updatedMembers = state.allMembers.map { member ->
                if (member.uid == memberUid) {
                    targetName = member.fullName
                    newStatus = !member.isVerifiedMember
                    member.copy(isVerifiedMember = newStatus)
                } else {
                    member
                }
            }
            val updatedCurrentUser = if (state.currentUser.uid == memberUid) {
                state.currentUser.copy(isVerifiedMember = newStatus)
            } else {
                state.currentUser
            }
            state.copy(
                allMembers = updatedMembers,
                currentUser = updatedCurrentUser,
                statusBannerMessage = if (newStatus) {
                    "🛡️ '$targetName' को सत्यापित राजपूती शील्ड बैज (Verified Rajputi Shield) प्रदान किया गया!"
                } else {
                    "सदस्य '$targetName' का सत्यापित शील्ड बैज हटा दिया गया है।"
                }
            )
        }
    }

    fun adminAddHistoryChapter(
        titleHindi: String,
        subtitleHindi: String,
        eraBadge: String,
        keyHighlight: String,
        bodyParagraph: String
    ) {
        _uiState.update { state ->
            val nextNum = state.customHistoryChapters.size + 1
            val newChapter = HistoryChapter(
                id = "ch_admin_${System.currentTimeMillis()}",
                chapterNumber = nextNum,
                titleHindi = titleHindi.trim().ifBlank { "अध्याय $nextNum: ओड राजपूत शौर्य एवं विरासत" },
                subtitleHindi = subtitleHindi.trim().ifBlank { "सुपर एडमिन द्वारा जोड़ा गया ऐतिहासिक दस्तावेज़" },
                eraBadge = eraBadge.trim().ifBlank { "ऐतिहासिक गौरव काल" },
                keyHighlight = keyHighlight.trim().ifBlank { "कुलदेवी माता जसमा एवं सूर्यवंशी क्षत्रिय परंपरा का अमिट प्रमाण।" },
                paragraphs = listOf(
                    bodyParagraph.trim().ifBlank {
                        "ओड राजपूत समाज का इतिहास त्याग, धर्मनिष्ठा और स्थापत्य शौर्य से परिपूर्ण है। सुपर एडमिन पैनल के माध्यम से यह नया अध्याय समाज के युवाओं के ज्ञानवर्धन हेतु प्रकाशित किया गया है।"
                    }
                )
            )
            state.copy(
                customHistoryChapters = state.customHistoryChapters + newChapter,
                statusBannerMessage = "📜 नया इतिहास अध्याय ('${newChapter.titleHindi}') सफलतापूर्वक जोड़ा गया!"
            )
        }
    }

    fun adminAddLineageKing(
        generationNumber: Int,
        kingNameHindi: String,
        fatherNameHindi: String,
        sonNameHindi: String,
        eraPart: LineageEraPart,
        specialNoteHindi: String
    ) {
        _uiState.update { state ->
            val cleanGen = generationNumber.coerceAtLeast(1)
            val newKing = SuryavanshKingNode(
                generationNumber = cleanGen,
                nameHindi = kingNameHindi.trim().ifBlank { "महाराजा सूर्यवंश (${cleanGen}वीं पीढ़ी)" },
                fatherNameHindi = fatherNameHindi.trim().ifBlank { "पूर्ववर्ती सूर्यवंशी सम्राट" },
                sonNameHindi = sonNameHindi.trim().ifBlank { "उत्तराधिकारी राजकुमार" },
                eraPart = eraPart,
                specialNoteHindi = specialNoteHindi.trim().ifBlank { "सुपर एडमिन द्वारा वंशावली में जोड़ा गया विशेष राजवंश विवरण।" },
                searchKeywords = kingNameHindi.trim().lowercase()
            )
            val updatedList = (state.customLineageKings + newKing).sortedBy { it.generationNumber }
            state.copy(
                customLineageKings = updatedList,
                statusBannerMessage = "👑 सूर्यवंश वंशावली में पीढ़ी #$cleanGen ('${newKing.nameHindi}') सफलतापूर्वक जोड़ दी गई है!"
            )
        }
    }

    fun adminAddGovernmentScheme(
        schemeTitleHindi: String,
        categoryBadge: String,
        ministryOrAuthority: String,
        summaryBenefitsHindi: String,
        eligibilityLabel: String
    ) {
        _uiState.update { state ->
            val newScheme = GuidanceResourceItem(
                id = "scheme_adm_${System.currentTimeMillis()}",
                titleHindi = schemeTitleHindi.trim().ifBlank { "ओड राजपूत युवा स्वरोजगार एवं छात्रवृत्ति जानकारी 2026" },
                categoryBadge = categoryBadge.trim().ifBlank { "📚 जन-कल्याण एवं छात्रवृत्ति जानकारी" },
                authorMentorName = ministryOrAuthority.trim().ifBlank { "समाज शिक्षा एवं मार्गदर्शन डेस्क (सामुदायिक सूचना — गैर-सरकारी)" },
                summaryPointsHindi = summaryBenefitsHindi.trim().ifBlank { "समाज के विद्यार्थियों व उद्यमियों हेतु जन-कल्याण एवं छात्रवृत्ति योजनाओं की सार्वजनिक जानकारी। कृपया आधिकारिक विवरण संबंधित पोर्टल से सत्यापित करें।" },
                targetExamLabel = eligibilityLabel.trim().ifBlank { "पात्रता: समस्त समाज विद्यार्थी एवं युवा" }
            )
            state.copy(
                guidanceResources = listOf(newScheme) + state.guidanceResources,
                statusBannerMessage = "📚 नई छात्रवृत्ति/योजना जानकारी ('${newScheme.titleHindi}') शिक्षा व मार्गदर्शन केंद्र में लाइव कर दी गई है!"
            )
        }
    }

    // 12. SUPER ADMIN PANEL & CONTENT MANAGEMENT CONSOLE ACTIONS
    fun adminSimulatePromptInPreview(
        promptText: String,
        themePresetId: Int = _uiState.value.adminPromptPreview.stagedThemePresetId
    ) {
        val cleanPrompt = promptText.trim()
        if (cleanPrompt.isEmpty()) return

        _uiState.update { state ->
            val lower = cleanPrompt.lowercase()
            val nextTheme = when {
                lower.contains("केसरिया") || lower.contains("saffron") || lower.contains("भगवा") -> 1
                lower.contains("नेवी") || lower.contains("navy") || lower.contains("नीला") || lower.contains("blue") -> 2
                lower.contains("मैरून") || lower.contains("maroon") || lower.contains("रॉयल") -> 0
                else -> themePresetId
            }

            val generatedHeadline = when {
                cleanPrompt.length <= 75 -> "॥ $cleanPrompt ॥"
                else -> "॥ ${cleanPrompt.take(72)}... ॥"
            }

            val updatedPreview = state.adminPromptPreview.copy(
                currentPromptInput = cleanPrompt,
                stagedBannerHeadlineHindi = generatedHeadline,
                stagedAnnouncementSubtextHindi = "सुपर एडमिन लाइव प्रॉम्प्ट द्वारा जनरेटेड अपडेट • मुख्य प्रशासक",
                stagedCardTitleHindi = "⚡ AI स्टूडियो प्रॉम्प्ट लाइव कार्ड",
                stagedCardBodyHindi = cleanPrompt,
                stagedThemePresetId = nextTheme,
                showDynamicAnnouncementOnHome = true,
                isLiveAppliedToApp = false
            )
            state.copy(
                adminPromptPreview = updatedPreview,
                statusBannerMessage = "✨ प्रॉम्प्ट आउटपुट लाइव प्रिव्यू कैनवास में तैयार है! जांच कर 'लाइव ऐप में लागू करें' दबाएँ।"
            )
        }
    }

    fun adminUpdateStagedPreviewFields(
        headline: String,
        subtext: String,
        cardTitle: String,
        cardBody: String,
        themePresetId: Int
    ) {
        _uiState.update { state ->
            state.copy(
                adminPromptPreview = state.adminPromptPreview.copy(
                    stagedBannerHeadlineHindi = headline,
                    stagedAnnouncementSubtextHindi = subtext,
                    stagedCardTitleHindi = cardTitle,
                    stagedCardBodyHindi = cardBody,
                    stagedThemePresetId = themePresetId.coerceIn(0, 2)
                )
            )
        }
    }

    fun adminApplyPromptPreviewToLiveApp() {
        _uiState.update { state ->
            val preview = state.adminPromptPreview
            val logEntry = "✅ लागू किया गया: \"${preview.stagedCardBodyHindi.take(60)}\" (थीम मोड #${preview.stagedThemePresetId + 1})"
            // Also publish as a pinned Super Admin announcement post at the top of the Home Timeline Feed
            val adminPost = SocialPost(
                id = "post_admin_prompt_${System.currentTimeMillis()}",
                authorId = "super_admin_official",
                authorName = "🛡️ सुपर एडमिन घोषणा (Chief Administrator)",
                authorLocation = "अखिल भारतीय ओड राजपूत महासभा मुख्यालय",
                authorDesignation = "मास्टर रूट एडमिन एवं मुख्य ट्रस्टी",
                avatarStyleId = 2,
                timeAgo = "अभी (एडमिन लाइव अपडेट)",
                categoryTag = "🛡️ एडमिन आधिकारिक घोषणा",
                bannerTitleHindi = preview.stagedBannerHeadlineHindi,
                bannerSubtitleHindi = preview.stagedAnnouncementSubtextHindi,
                captionHindi = "${preview.stagedCardTitleHindi}: ${preview.stagedCardBodyHindi}",
                likesCount = 108,
                isLiked = true,
                sharesCount = 21,
                viewsCount = 540,
                visualThemeId = preview.stagedThemePresetId,
                useMaaJasmaPhoto = true,
                comments = emptyList()
            )
            state.copy(
                posts = listOf(adminPost) + state.posts,
                adminPromptPreview = preview.copy(
                    isLiveAppliedToApp = true,
                    appliedHistoryLogs = listOf(logEntry) + preview.appliedHistoryLogs
                ),
                statusBannerMessage = "🚀 सुपर एडमिन प्रॉम्प्ट परिवर्तन लाइव ऐप और होम फ़ीड के शीर्ष बैनर पर सफलतापूर्वक लागू कर दिए गए हैं!"
            )
        }
    }

    // ========================================================================
    // 13. GOOGLE PLAY STORE POLICY COMPLIANCE: UGC REPORTING, BLOCKING & ACCOUNT DELETION
    // ========================================================================
    fun reportUgcContent(
        targetType: String,
        targetId: String,
        authorName: String,
        reason: String
    ) {
        val reportSummary = "🚨 [$targetType • ID:$targetId] यूज़र: $authorName | कारण: $reason"
        val currentState = _uiState.value
        val targetPost = currentState.posts.find { it.id == targetId }
        val targetReel = currentState.reels.find { it.id == targetId }
        val resolvedAuthorId = targetPost?.authorId ?: targetReel?.authorId ?: "reported_usr_${System.currentTimeMillis()}"
        val resolvedLocation = targetPost?.authorLocation ?: targetReel?.authorLocation ?: "भारत"
        val snippet = when {
            targetPost != null -> "पोस्ट: ${targetPost.bannerTitleHindi.ifBlank { targetPost.captionHindi }.take(95)}"
            targetReel != null -> "रील: ${targetReel.reelTitleHindi.ifBlank { targetReel.captionHindi }.take(95)}"
            else -> "$targetType सामग्री (ID: $targetId) — यूज़र द्वारा फ्लैग किया गया"
        }
        val newQueueItem = UgcModerationQueueItem(
            reportId = "rep_${System.currentTimeMillis()}",
            targetType = targetType.uppercase(),
            targetId = targetId,
            authorId = resolvedAuthorId,
            authorName = authorName.ifBlank { "अज्ञात यूज़र" },
            authorLocation = resolvedLocation,
            contentPreviewHindi = snippet,
            reasonHindi = reason,
            reportedByHindi = "${currentState.currentUser.fullName} (${currentState.currentUser.district})",
            reportedTimeHindi = "अभी (लाइव रिपोर्ट)"
        )
        _uiState.update { state ->
            state.copy(
                ugcAbuseReports = listOf(reportSummary) + state.ugcAbuseReports,
                ugcModerationQueue = listOf(newQueueItem) + state.ugcModerationQueue,
                statusBannerMessage = "धन्यवाद, आपकी रिपोर्ट एडमिन टीम को भेज दी गई है।"
            )
        }
        val repo = firebaseRepo
        val uid = _uiState.value.firebaseAuthUid ?: currentState.currentUser.uid
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch { repo.submitAbuseReport(uid, newQueueItem) }
        }
    }

    // ========================================================================
    // 14. SUPER ADMIN 6 ENTERPRISE CONTROL SYSTEMS ACTIONS
    // ========================================================================

    // SYSTEM 1: Sub-Admin & District Coordinator Manager (उप-एडमिन एवं जिला समन्वयक प्रबंधन)
    // Exclusive to Super Admin Portal
    fun adminAssignSubAdminCoordinator(
        leaderNameHindi: String,
        mobileNumber: String,
        stateHindi: String,
        districtHindi: String,
        roleTitleHindi: String,
        canVerifyMemberKyc: Boolean,
        canModerateUgcPosts: Boolean,
        canApproveBloodSos: Boolean,
        canSendDistrictAlerts: Boolean,
        adminRole: AdminRole = AdminRole.DISTRICT_ADMIN
    ) {
        val cleanName = leaderNameHindi.trim().ifBlank { "कुंवर समाज पदाधिकारी" }
        val cleanPhone = mobileNumber.trim()
        val cleanState = stateHindi.trim().ifBlank { "राजस्थान (Rajasthan)" }
        val cleanDistrict = districtHindi.trim().ifBlank { "जयपुर (Jaipur)" }
        val defaultTitle = if (adminRole == AdminRole.STATE_ADMIN) {
            "प्रदेश अध्यक्ष एवं स्टेट एडमिन (State Admin)"
        } else {
            "जिला एडमिन एवं संयोजक (District Admin)"
        }
        val cleanRole = roleTitleHindi.trim().ifBlank { defaultTitle }

        val newCoord = SubAdminCoordinatorRecord(
            id = "subadm_${System.currentTimeMillis()}",
            memberUid = "coord_${System.currentTimeMillis()}",
            leaderNameHindi = cleanName,
            mobileNumber = cleanPhone,
            stateHindi = cleanState,
            districtHindi = cleanDistrict,
            adminRole = adminRole,
            roleTitleHindi = cleanRole,
            canVerifyMemberKyc = canVerifyMemberKyc,
            canModerateUgcPosts = canModerateUgcPosts,
            canApproveBloodSos = canApproveBloodSos,
            canSendDistrictAlerts = canSendDistrictAlerts,
            assignedByMasterPhone = "सुपर एडमिन पोर्टल",
            assignedDateHindi = "आज नियुक्त • मुख्य प्रशासक द्वारा सत्यापित",
            isActive = true
        )
        _uiState.update { state ->
            val updatedMembers = state.allMembers.map { m ->
                if (m.fullName.equals(cleanName, ignoreCase = true) || m.publicPhoneIfAllowed.contains(cleanPhone.takeLast(10))) {
                    m.copy(
                        adminRole = adminRole,
                        adminState = cleanState,
                        adminDistrict = cleanDistrict
                    )
                } else {
                    m
                }
            }
            state.copy(
                subAdminCoordinators = listOf(newCoord) + state.subAdminCoordinators,
                allMembers = updatedMembers,
                statusBannerMessage = "👑 मुख्य प्रशासक द्वारा '$cleanName' को $cleanDistrict ($cleanState) हेतु '${adminRole.hindiBadge}' नियुक्त कर दिया गया है!"
            )
        }
        val repo = firebaseRepo
        if (repo != null) {
            viewModelScope.launch { repo.saveSubAdmin(newCoord) }
        }
    }

    fun adminRevokeSubAdminCoordinator(coordinatorId: String) {
        _uiState.update { state ->
            val target = state.subAdminCoordinators.find { it.id == coordinatorId }
            val updated = state.subAdminCoordinators.filterNot { it.id == coordinatorId }
            val updatedMembers = state.allMembers.map { m ->
                if (m.uid == target?.memberUid || m.fullName == target?.leaderNameHindi) {
                    m.copy(adminRole = AdminRole.NONE, adminState = "", adminDistrict = "")
                } else {
                    m
                }
            }
            state.copy(
                subAdminCoordinators = updated,
                allMembers = updatedMembers,
                statusBannerMessage = "🚫 मुख्य प्रशासक द्वारा '${target?.leaderNameHindi ?: "उप-एडमिन"}' (${target?.districtHindi.orEmpty()}) के ${target?.adminRole?.hindiBadge ?: "एडमिन"} अधिकार निरस्त (Revoked) कर दिए गए हैं।"
            )
        }
        val repo = firebaseRepo
        if (repo != null) {
            viewModelScope.launch { repo.deleteSubAdmin(coordinatorId) }
        }
    }

    // STATE ADMIN EXCLUSIVE ACTIONS (Restricted to verified Super Admin or assigned State Admin)
    fun stateAdminDeletePost(postId: String) {
        if (!isVerifiedAdminSession() || (_uiState.value.adminRole != AdminRole.SUPER_ADMIN && _uiState.value.adminRole != AdminRole.STATE_ADMIN)) {
            rejectUnauthorizedAction("⛔ केवल सत्यापित स्टेट एडमिन या सुपर एडमिन ही यह कार्यवाही कर सकते हैं।")
            return
        }
        _uiState.update { state ->
            val assignedState = state.adminState
            val stateShort = assignedState.substringBefore(" ").trim()
            val targetPost = state.posts.find { it.id == postId }
            val matchesState = isVerifiedSuperAdminSession() ||
                (stateShort.isNotBlank() && (
                    targetPost?.authorLocation?.contains(stateShort, ignoreCase = true) == true ||
                    targetPost?.captionHindi?.contains(stateShort, ignoreCase = true) == true
                ))
            if (!matchesState) {
                state.copy(statusBannerMessage = "⛔ स्टेट एडमिन केवल अपने निर्धारित राज्य ($assignedState) की पोस्ट ही हटा सकते हैं।")
            } else {
                state.copy(
                    posts = state.posts.filterNot { it.id == postId },
                    statusBannerMessage = "🗑️ स्टेट एडमिन ($assignedState) ने अवांछित पोस्ट को राज्य फ़ीड से हटा दिया है।"
                )
            }
        }
    }

    fun stateAdminDeleteReel(reelId: String) {
        if (!isVerifiedAdminSession() || (_uiState.value.adminRole != AdminRole.SUPER_ADMIN && _uiState.value.adminRole != AdminRole.STATE_ADMIN)) {
            rejectUnauthorizedAction("⛔ केवल सत्यापित स्टेट एडमिन या सुपर एडमिन ही यह कार्यवाही कर सकते हैं।")
            return
        }
        _uiState.update { state ->
            val assignedState = state.adminState
            val stateShort = assignedState.substringBefore(" ").trim()
            val targetReel = state.reels.find { it.id == reelId }
            val matchesState = isVerifiedSuperAdminSession() ||
                (stateShort.isNotBlank() && (
                    targetReel?.authorLocation?.contains(stateShort, ignoreCase = true) == true ||
                    targetReel?.captionHindi?.contains(stateShort, ignoreCase = true) == true
                ))
            if (!matchesState) {
                state.copy(statusBannerMessage = "⛔ स्टेट एडमिन केवल अपने निर्धारित राज्य ($assignedState) की रील ही हटा सकते हैं।")
            } else {
                state.copy(
                    reels = state.reels.filterNot { it.id == reelId },
                    statusBannerMessage = "🗑️ स्टेट एडमिन ($assignedState) ने अवांछित रील को हटा दिया है।"
                )
            }
        }
    }

    fun stateAdminSendAnnouncement(headlineHindi: String, messageHindi: String) {
        val stateName = _uiState.value.adminState
        adminSendMassBroadcast(
            headlineHindi = headlineHindi.ifBlank { "🏛️ $stateName प्रदेश समाज आधिकारिक सूचना" },
            messageHindi = messageHindi.ifBlank { "$stateName के समस्त ओड राजपूत समाज बंधुओं के लिए प्रदेश कार्यकारिणी की विशेष सूचना।" },
            targetScope = BroadcastTargetScope.SPECIFIC_STATE,
            stateName = stateName,
            districtName = "सभी जिले ($stateName)",
            isHighPriority = true
        )
    }

    // DISTRICT ADMIN EXCLUSIVE ACTIONS (Restricted to assigned adminDistrict)
    fun districtAdminUpdateMemberBio(
        memberUid: String,
        fullName: String,
        gotra: String,
        designation: String,
        education: String,
        isVerified: Boolean
    ) {
        _uiState.update { state ->
            val updatedMembers = state.allMembers.map { m ->
                if (m.uid == memberUid) {
                    m.copy(
                        fullName = fullName.trim().ifBlank { m.fullName },
                        gotraOrLineage = gotra.trim().ifBlank { m.gotraOrLineage },
                        designation = designation.trim().ifBlank { m.designation },
                        education = education.trim().ifBlank { m.education },
                        isVerifiedMember = isVerified
                    )
                } else {
                    m
                }
            }
            state.copy(
                allMembers = updatedMembers,
                statusBannerMessage = "✅ डिस्ट्रिक्ट एडमिन (${state.adminDistrict}) द्वारा '$fullName' का बायो-डाटा एवं KYC सत्यापन अपडेट कर दिया गया है!"
            )
        }
    }

    fun adminToggleSubAdminPermission(
        coordinatorId: String,
        permissionKey: String // "KYC", "UGC", "BLOOD", "ALERT"
    ) {
        _uiState.update { state ->
            var targetName = "जिला एडमिन"
            val updated = state.subAdminCoordinators.map { coord ->
                if (coord.id == coordinatorId) {
                    targetName = coord.leaderNameHindi
                    when (permissionKey) {
                        "KYC" -> coord.copy(canVerifyMemberKyc = !coord.canVerifyMemberKyc)
                        "UGC" -> coord.copy(canModerateUgcPosts = !coord.canModerateUgcPosts)
                        "BLOOD" -> coord.copy(canApproveBloodSos = !coord.canApproveBloodSos)
                        "ALERT" -> coord.copy(canSendDistrictAlerts = !coord.canSendDistrictAlerts)
                        else -> coord
                    }
                } else {
                    coord
                }
            }
            state.copy(
                subAdminCoordinators = updated,
                statusBannerMessage = "⚙️ '$targetName' के जिला एडमिन अधिकार ($permissionKey Permission) अपडेट कर दिए गए हैं।"
            )
        }
    }

    // SYSTEM 2: Reported Content & Abuse Queue (UGC Moderation Desk)
    // Action 1: "रद्द करें (Dismiss)"
    fun adminDismissUgcReport(reportId: String) {
        _uiState.update { state ->
            val item = state.ugcModerationQueue.find { it.reportId == reportId }
            val remaining = state.ugcModerationQueue.filterNot { it.reportId == reportId }
            state.copy(
                ugcModerationQueue = remaining,
                statusBannerMessage = "✅ रिपोर्ट (${item?.authorName ?: reportId}) की जांच कर 'रद्द (Dismissed)' कर दिया गया है।"
            )
        }
        val repo = firebaseRepo
        if (repo != null) {
            viewModelScope.launch { repo.resolveModerationItem(reportId) }
        }
    }

    // Action 2: "पोस्ट हटाएं (Delete Post)"
    fun adminDeleteReportedContent(reportId: String) {
        if (!isVerifiedAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल सत्यापित एडमिन ही रिपोर्टेड कंटेंट हटा सकते हैं।")
            return
        }
        val item = _uiState.value.ugcModerationQueue.find { it.reportId == reportId }
        val targetId = item?.targetId.orEmpty()
        _uiState.update { state ->
            val remainingQueue = state.ugcModerationQueue.filterNot { it.reportId == reportId }
            val updatedPosts = state.posts
                .filterNot { it.id == targetId }
                .map { post ->
                    post.copy(comments = post.comments.filterNot { c -> c.id == targetId })
                }
            val updatedReels = state.reels
                .filterNot { it.id == targetId }
                .map { reel ->
                    reel.copy(comments = reel.comments.filterNot { c -> c.id == targetId })
                }
            state.copy(
                ugcModerationQueue = remainingQueue,
                posts = updatedPosts,
                reels = updatedReels,
                statusBannerMessage = "🗑️ रिपोर्टेड ${item?.targetType ?: "कंटेंट"} ('${item?.authorName.orEmpty()}') को तुरंत हटा (Deleted) दिया गया है!"
            )
        }
        val repo = firebaseRepo
        if (repo != null) {
            viewModelScope.launch {
                repo.resolveModerationItem(reportId)
                if (targetId.isNotBlank()) {
                    if (item?.targetType == "REEL") repo.deleteReel(targetId) else repo.deletePost(targetId)
                }
            }
        }
    }

    // Action 3: "यूजर ब्लॉक करें (Ban User)"
    fun adminBanReportedUser(reportId: String) {
        if (!isVerifiedAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल सत्यापित एडमिन ही रिपोर्टेड सदस्य को प्रतिबंधित कर सकते हैं।")
            return
        }
        val item = _uiState.value.ugcModerationQueue.find { it.reportId == reportId }
        val authorId = item?.authorId ?: ""
        val authorName = item?.authorName ?: "रिपोर्टेड यूज़र"
        val targetId = item?.targetId ?: ""

        // Remove all posts, reels, stories, comments & chats by this user + ban ID/Name
        blockUserAndHideContent(targetUserId = authorId, targetUserName = authorName)

        // Also remove the specific reported item & any other reports from this banned user in the queue
        _uiState.update { state ->
            val remainingQueue = state.ugcModerationQueue.filterNot {
                it.reportId == reportId ||
                    (authorId.isNotEmpty() && it.authorId == authorId) ||
                    it.authorName.equals(authorName, ignoreCase = true)
            }
            val updatedPosts = state.posts.filterNot { it.id == targetId }
            val updatedReels = state.reels.filterNot { it.id == targetId }
            state.copy(
                ugcModerationQueue = remainingQueue,
                posts = updatedPosts,
                reels = updatedReels,
                statusBannerMessage = "🚫 यूजर '$authorName' को स्थायी रूप से प्रतिबंधित (Banned) कर दिया गया है और उनकी सभी पोस्ट/रील हटा दी गई हैं!"
            )
        }
        val repo = firebaseRepo
        if (repo != null) {
            viewModelScope.launch { repo.resolveModerationItem(reportId) }
        }
    }

    // SYSTEM 3: Mass Community Broadcast & Push Notification Sender
    fun adminSendMassBroadcast(
        headlineHindi: String,
        messageHindi: String,
        targetScope: BroadcastTargetScope,
        stateName: String,
        districtName: String,
        isHighPriority: Boolean
    ) {
        val cleanHeadline = headlineHindi.trim().ifBlank { "🚩 अखिल भारतीय ओड राजपूत महासभा विशेष सूचना" }
        val cleanMsg = messageHindi.trim().ifBlank { "सभी समाज बंधुओं से अनुरोध है कि आगामी बैठक एवं समाज जनगणना में सक्रिय भागीदारी निभाएं।" }
        val cleanState = when (targetScope) {
            BroadcastTargetScope.ALL_INDIA -> "संपूर्ण भारत (All India)"
            else -> stateName.trim().ifBlank { "राजस्थान" }
        }
        val cleanDistrict = when (targetScope) {
            BroadcastTargetScope.SPECIFIC_DISTRICT -> districtName.trim().ifBlank { "जयपुर" }
            BroadcastTargetScope.SPECIFIC_STATE -> "सभी जिले ($cleanState)"
            BroadcastTargetScope.ALL_INDIA -> "समस्त जिले (अखिल भारतीय)"
        }
        val recipients = when (targetScope) {
            BroadcastTargetScope.ALL_INDIA -> 18450 + (_uiState.value.allMembers.size * 12)
            BroadcastTargetScope.SPECIFIC_STATE -> 6240
            BroadcastTargetScope.SPECIFIC_DISTRICT -> 1890
        }
        val priorityLabel = if (isHighPriority) {
            "🚨 अति आवश्यक पुश अलर्ट (High-Priority FCM)"
        } else {
            "📢 आधिकारिक समाज ब्रॉडकास्ट"
        }

        val newBroadcast = CommunityBroadcastRecord(
            id = "bcast_${System.currentTimeMillis()}",
            headlineHindi = cleanHeadline,
            messageHindi = cleanMsg,
            targetScope = targetScope,
            targetStateHindi = cleanState,
            targetDistrictHindi = cleanDistrict,
            priorityLabelHindi = priorityLabel,
            estimatedRecipientsCount = recipients,
            sentTimestampHindi = "अभी भेजा गया • लाइव पुश डिलीवर"
        )

        // Also optionally reflect high-priority broadcast as an active top notice banner so users see it immediately
        val autoBanner = HomeDynamicNoticeBanner(
            id = "hb_bcast_${System.currentTimeMillis()}",
            badgeTypeHindi = if (isHighPriority) "🚨 सुपर एडमिन लाइव ब्रॉडकास्ट" else "📢 समाज सूचना (${cleanDistrict})",
            headlineHindi = cleanHeadline,
            messageHindi = cleanMsg,
            themeStyleId = if (isHighPriority) 2 else 0,
            isActive = true,
            isPinnedTop = isHighPriority,
            updatedAtHindi = "अभी ब्रॉडकास्ट किया गया ($recipients सदस्य)"
        )

        _uiState.update { state ->
            state.copy(
                broadcastHistory = listOf(newBroadcast) + state.broadcastHistory,
                homeDynamicBanners = listOf(autoBanner) + state.homeDynamicBanners,
                statusBannerMessage = "📲 पुश नोटिफिकेशन '$cleanHeadline' सफलतापूर्वक $recipients समाज सदस्यों ($cleanDistrict) को प्रसारित कर दिया गया है!"
            )
        }
        val repo = firebaseRepo
        val uid = _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch {
                repo.saveBroadcast(uid, newBroadcast)
                repo.saveAnnouncement(uid, autoBanner)
            }
        }
    }

    // SYSTEM 4: Excel/PDF Data Exporter
    fun adminExportTabularData(
        datasetType: AdminExportDatasetType,
        format: AdminExportFormat
    ) {
        _uiState.update { state ->
            val timestamp = "आज • ${java.text.SimpleDateFormat("dd-MM-yyyy HH:mm", java.util.Locale.US).format(java.util.Date())}"
            val report = when (datasetType) {
                AdminExportDatasetType.DIRECTORY_MEMBERS -> {
                    val activeMembers = state.allMembers.filterNot { it.uid in state.blockedMemberIds }
                    val headers = listOf("क्र.", "सदस्य का नाम", "गोत्र", "पद/व्यवसाय", "जिला व राज्य", "KYC शील्ड")
                    val rows = activeMembers.mapIndexed { idx, m ->
                        listOf(
                            "${idx + 1}",
                            m.fullName,
                            m.gotraOrLineage,
                            m.designation,
                            "${m.district}, ${m.state}",
                            if (m.isVerifiedMember) "Verified ✓" else "Pending"
                        )
                    }
                    val verifiedCount = activeMembers.count { it.isVerifiedMember }
                    AdminDataExportReport(
                        exportId = "exp_dir_${System.currentTimeMillis()}",
                        datasetType = datasetType,
                        format = format,
                        fileName = "OadRajput_Directory_Members_2026${format.extension}",
                        generatedAtHindi = timestamp,
                        totalRecords = activeMembers.size,
                        tableHeaders = headers,
                        tableRows = rows,
                        summaryNoteHindi = "कुल सक्रिय सदस्य: ${activeMembers.size} | राजपूती शील्ड सत्यापित (KYC): $verifiedCount | ब्लॉक: ${state.blockedMemberIds.size}"
                    )
                }

                AdminExportDatasetType.BLOOD_DONORS -> {
                    val headers = listOf("क्र.", "रक्तदाता नाम", "ब्लड ग्रुप", "तहसील/शहर", "जिला व राज्य", "संपर्क नंबर")
                    val rows = state.bloodDonors.mapIndexed { idx, d ->
                        listOf(
                            "${idx + 1}",
                            d.donorName,
                            d.bloodGroup.label,
                            d.tehsil,
                            "${d.district}, ${d.state}",
                            d.emergencyPhone
                        )
                    }
                    val availableNow = state.bloodDonors.count { it.isAvailableNow }
                    AdminDataExportReport(
                        exportId = "exp_blood_${System.currentTimeMillis()}",
                        datasetType = datasetType,
                        format = format,
                        fileName = "OadRajput_BloodDonors_SOS_2026${format.extension}",
                        generatedAtHindi = timestamp,
                        totalRecords = state.bloodDonors.size,
                        tableHeaders = headers,
                        tableRows = rows,
                        summaryNoteHindi = "कुल पंजीकृत रक्तदाता: ${state.bloodDonors.size} | आपातकालीन उपलब्ध (Active): $availableNow"
                    )
                }

                AdminExportDatasetType.DONATION_ACCOUNTS -> {
                    val headers = listOf("रसीद क्र.", "दानदाता नाम", "गोत्र व शहर", "राशि (₹)", "भुगतान माध्यम / UTR", "स्थिति")
                    val rows = state.donationReceipts.map { r ->
                        val isInvalid = r.receiptNumber in state.invalidatedReceiptNumbers
                        listOf(
                            r.receiptNumber,
                            r.donorNameHindi,
                            "${r.donorGotraHindi} • ${r.donorLocationHindi}",
                            "₹${r.amountInr}",
                            "${r.paymentMethodLabel} (${r.transactionRefId})",
                            if (isInvalid) "अमान्य (Invalid)" else "सत्यापित (80G)"
                        )
                    }
                    val totalValidInr = state.donationReceipts
                        .filterNot { it.receiptNumber in state.invalidatedReceiptNumbers }
                        .sumOf { it.amountInr }
                    AdminDataExportReport(
                        exportId = "exp_don_${System.currentTimeMillis()}",
                        datasetType = datasetType,
                        format = format,
                        fileName = "OadRajput_TrustDonations_Audit_2026${format.extension}",
                        generatedAtHindi = timestamp,
                        totalRecords = state.donationReceipts.size,
                        tableHeaders = headers,
                        tableRows = rows,
                        summaryNoteHindi = "ट्रस्ट बैंक: ${state.trustBankConfig.bankName} (A/C: ${state.trustBankConfig.accountNumber}) | कुल सत्यापित रसीद योग: ₹$totalValidInr"
                    )
                }
            }

            state.copy(
                exportedReportsLog = listOf(report) + state.exportedReportsLog,
                activeExportPreviewReport = report,
                statusBannerMessage = "📊 '${datasetType.hindiTitle}' की ${format.label} रिपोर्ट (${report.fileName}) सफलतापूर्वक तैयार हो गई है!"
            )
        }
    }

    fun adminDismissExportPreview() {
        _uiState.update { it.copy(activeExportPreviewReport = null) }
    }

    // SYSTEM 5: Verification Badge Controller (Rajputi Shield KYC Bulk & Individual Actions)
    fun adminVerifyAllPendingMembersKyc() {
        _uiState.update { state ->
            val updatedMembers = state.allMembers.map { it.copy(isVerifiedMember = true) }
            val updatedCurrent = state.currentUser.copy(isVerifiedMember = true)
            state.copy(
                allMembers = updatedMembers,
                currentUser = updatedCurrent,
                statusBannerMessage = "🛡️ सभी ${updatedMembers.size} समाज सदस्यों को सत्यापित राजपूती शील्ड (Verified KYC Badge) प्रदान कर दिया गया है!"
            )
        }
    }

    // SYSTEM 6: Home Dynamic Banner & Notice Controller
    fun adminAddHomeDynamicBanner(
        badgeTypeHindi: String,
        headlineHindi: String,
        messageHindi: String,
        themeStyleId: Int,
        isPinnedTop: Boolean
    ) {
        val cleanBadge = badgeTypeHindi.trim().ifBlank { "🚨 सुपर एडमिन विशेष सूचना" }
        val cleanHeadline = headlineHindi.trim().ifBlank { "अखिल भारतीय ओड राजपूत समाज — महत्वपूर्ण आधिकारिक घोषणा" }
        val cleanMsg = messageHindi.trim().ifBlank { "समाज के सभी सदस्यों से अनुरोध है कि अपनी प्रोफाइल व गोत्र विवरण अपडेट रखें।" }

        val newBanner = HomeDynamicNoticeBanner(
            id = "hb_${System.currentTimeMillis()}",
            badgeTypeHindi = cleanBadge,
            headlineHindi = cleanHeadline,
            messageHindi = cleanMsg,
            themeStyleId = themeStyleId.coerceIn(0, 2),
            isActive = true,
            isPinnedTop = isPinnedTop,
            updatedAtHindi = "अभी जोड़ा गया • मुख्य प्रशासक"
        )

        _uiState.update { state ->
            val nextList = if (isPinnedTop) {
                listOf(newBanner) + state.homeDynamicBanners
            } else {
                state.homeDynamicBanners + newBanner
            }
            state.copy(
                homeDynamicBanners = nextList,
                statusBannerMessage = "🏛️ नया होम डायनामिक बैनर ('${cleanHeadline.take(38)}...') यूजर की होम स्क्रीन पर लाइव कर दिया गया है!"
            )
        }
        val repo = firebaseRepo
        val uid = _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch { repo.saveAnnouncement(uid, newBanner) }
        }
    }

    fun adminToggleHomeBannerActive(bannerId: String) {
        _uiState.update { state ->
            var targetTitle = "बैनर"
            var nextActive = true
            val updated = state.homeDynamicBanners.map { banner ->
                if (banner.id == bannerId) {
                    targetTitle = banner.headlineHindi.take(30)
                    nextActive = !banner.isActive
                    banner.copy(isActive = nextActive)
                } else {
                    banner
                }
            }
            state.copy(
                homeDynamicBanners = updated,
                statusBannerMessage = if (nextActive) {
                    "✅ होम बैनर '$targetTitle...' को पुनः सक्रिय (Active) कर दिया गया है।"
                } else {
                    "⏸️ होम बैनर '$targetTitle...' को होम स्क्रीन से छुपा (Hidden) दिया गया है।"
                }
            )
        }
    }

    fun adminToggleHomeBannerPinned(bannerId: String) {
        _uiState.update { state ->
            val updated = state.homeDynamicBanners
                .map { banner ->
                    if (banner.id == bannerId) {
                        banner.copy(isPinnedTop = !banner.isPinnedTop)
                    } else {
                        banner
                    }
                }
                .sortedByDescending { it.isPinnedTop }
            state.copy(
                homeDynamicBanners = updated,
                statusBannerMessage = "📌 होम नोटिस बैनर की पिन प्राथमिकता (Pin Priority) अपडेट कर दी गई है।"
            )
        }
    }

    fun adminDeleteHomeBanner(bannerId: String) {
        if (!isVerifiedAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल अधिकृत एडमिन ही होम नोटिस बैनर हटा सकते हैं।")
            return
        }
        _uiState.update { state ->
            val remaining = state.homeDynamicBanners.filterNot { it.id == bannerId }
            state.copy(
                homeDynamicBanners = remaining,
                statusBannerMessage = "🗑️ होम नोटिस बैनर को स्थायी रूप से हटा दिया गया है।"
            )
        }
        val repo = firebaseRepo
        if (repo != null) {
            viewModelScope.launch { repo.deleteAnnouncement(bannerId) }
        }
    }

    fun blockUserAndHideContent(
        targetUserId: String,
        targetUserName: String
    ) {
        val cleanId = targetUserId.trim()
        val cleanName = targetUserName.trim()
        _uiState.update { state ->
            val nextBlockedIds = if (cleanId.isNotEmpty()) state.blockedMemberIds + cleanId else state.blockedMemberIds
            val nextBlockedNames = if (cleanName.isNotEmpty()) state.blockedAuthorNames + cleanName else state.blockedAuthorNames

            val filteredPosts = state.posts
                .filterNot { post ->
                    (cleanId.isNotEmpty() && post.authorId == cleanId) ||
                        (cleanName.isNotEmpty() && post.authorName.equals(cleanName, ignoreCase = true))
                }
                .map { post ->
                    post.copy(
                        comments = post.comments.filterNot { comment ->
                            cleanName.isNotEmpty() && comment.authorName.equals(cleanName, ignoreCase = true)
                        }
                    )
                }

            val filteredReels = state.reels
                .filterNot { reel ->
                    (cleanId.isNotEmpty() && reel.authorId == cleanId) ||
                        (cleanName.isNotEmpty() && reel.authorName.equals(cleanName, ignoreCase = true))
                }
                .map { reel ->
                    reel.copy(
                        comments = reel.comments.filterNot { comment ->
                            cleanName.isNotEmpty() && comment.authorName.equals(cleanName, ignoreCase = true)
                        }
                    )
                }

            val filteredStories = state.stories.filterNot { story ->
                !story.isOwnStory && (
                    (cleanId.isNotEmpty() && story.id == cleanId) ||
                        (cleanName.isNotEmpty() && story.authorName.equals(cleanName, ignoreCase = true))
                    )
            }

            val filteredChatRooms = state.chatRooms
                .filterNot { room ->
                    room.type == ChatRoomType.DIRECT_MESSAGE && (
                        (cleanId.isNotEmpty() && room.peerMember?.uid == cleanId) ||
                            (cleanName.isNotEmpty() && room.title.contains(cleanName, ignoreCase = true))
                        )
                }
                .map { room ->
                    room.copy(
                        messages = room.messages.filterNot { msg ->
                            (cleanId.isNotEmpty() && msg.senderId == cleanId) ||
                                (cleanName.isNotEmpty() && msg.senderName.equals(cleanName, ignoreCase = true))
                        }
                    )
                }

            val nextModal = state.selectedMemberBioModal?.takeUnless { modalMember ->
                (cleanId.isNotEmpty() && modalMember.uid == cleanId) ||
                    (cleanName.isNotEmpty() && modalMember.fullName.equals(cleanName, ignoreCase = true))
            }

            state.copy(
                blockedMemberIds = nextBlockedIds,
                blockedAuthorNames = nextBlockedNames,
                posts = filteredPosts,
                reels = filteredReels,
                stories = filteredStories,
                chatRooms = filteredChatRooms,
                selectedMemberBioModal = nextModal,
                statusBannerMessage = "🚫 '$cleanName' को ब्लॉक कर दिया गया है। उनके सभी पोस्ट, रील्स व चैट संदेश हटा दिए गए हैं।"
            )
        }
    }

    fun deleteCurrentUserAccountAndData() {
        val currentState = _uiState.value
        val currentUid = currentState.firebaseAuthUid ?: currentState.currentUser.uid
        val repo = firebaseRepo
        viewModelScope.launch {
            withContext(NonCancellable) {
                if (repo != null && currentUid.isNotBlank()) {
                    repo.deleteUserAccountData(currentUid)
                }
                stopLiveFirestoreSync()
                runCatching { Firebase.auth.signOut() }
            }
            _uiState.value = SamajUiState(
                isShowingLoginScreen = true,
                isLoadingFeed = false,
                isLoadingDirectory = false,
                isLoadingEvents = false,
                isLoadingProfile = false,
                statusBannerMessage = "आपका अकाउंट, बायो-डाटा, पोस्ट्स और चैट स्थायी रूप से डिलीट कर दिए गए हैं।"
            )
        }
    }

    // ========================================================================
    // 6 CORE ENTERPRISE ADMINISTRATIVE SYSTEMS (SUPER ADMIN)
    // ========================================================================

    // 1) Profanity & Toxic Word Sanitizer
    fun sanitizeProfanity(text: String): String {
        val config = _uiState.value.toxicWordFilterConfig
        if (!config.isFilterEnabled || text.isBlank()) return text
        var result = text
        var filteredAny = false
        for (toxicWord in config.blacklistedWords) {
            val trimmed = toxicWord.trim()
            if (trimmed.isNotEmpty()) {
                val regex = Regex("(?i)\\b${Regex.escape(trimmed)}\\b|${Regex.escape(trimmed)}")
                if (regex.containsMatchIn(result)) {
                    filteredAny = true
                    result = regex.replace(result) { config.replacementMask }
                }
            }
        }
        if (filteredAny) {
            _uiState.update { state ->
                state.copy(
                    toxicWordFilterConfig = state.toxicWordFilterConfig.copy(
                        totalFilteredAttempts = state.toxicWordFilterConfig.totalFilteredAttempts + 1
                    )
                )
            }
        }
        return result
    }

    // 2) Maintenance Mode & App Kill-Switch
    fun toggleMaintenanceMode(
        enabled: Boolean,
        noticeHindi: String = "समाज ऐप मेंटेनेंस एवं डेटाबेस अपग्रेड कार्य प्रगति पर है, कृपया थोड़ी देर बाद पुनः प्रयास करें।",
        resumeTimeHindi: String = "आज सायं 08:00 बजे"
    ) {
        if (!isVerifiedSuperAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही मेंटेनेंस मोड बदल सकते हैं।")
            return
        }
        val updatedConfig = _uiState.value.maintenanceConfig.copy(
            isMaintenanceModeEnabled = enabled,
            maintenanceNoticeHindi = noticeHindi.ifBlank { _uiState.value.maintenanceConfig.maintenanceNoticeHindi },
            scheduledResumeTime = resumeTimeHindi.ifBlank { _uiState.value.maintenanceConfig.scheduledResumeTime },
            lastToggledByAdmin = "मुख्य प्रशासक"
        )
        _uiState.update { state ->
            state.copy(
                maintenanceConfig = updatedConfig,
                statusBannerMessage = if (enabled) {
                    "🚨 मेंटेनेंस मोड सक्रिय (ON)! सामान्य उपयोगकर्ताओं के लिए ऐप सुरक्षित रोक दिया गया है।"
                } else {
                    "✅ मेंटेनेंस मोड बंद (OFF)! ऐप सभी समाज सदस्यों के लिए सामान्य रूप से लाइव है।"
                }
            )
        }
        val repo = firebaseRepo
        if (repo != null) {
            viewModelScope.launch { repo.saveMaintenanceConfig(updatedConfig) }
        }
        recordAuditLog(
            actorName = "मुख्य प्रशासक",
            actorRole = "सुपर एडमिन पोर्टल",
            actionSummary = if (enabled) "मेंटेनेंस मोड सक्षम (App Kill-Switch ON)" else "मेंटेनेंस मोड बंद (App Live)",
            targetDetails = "नोटिस: ${noticeHindi.take(40)}... अपेक्षित समय: $resumeTimeHindi",
            isHighAlert = true,
            iconCategory = "SECURITY"
        )
    }

    // 3) Force Update Version Controller
    fun updateVersionPolicy(
        minVersionCode: Int,
        latestVersionName: String,
        releaseNotesHindi: String,
        simulatedClientCode: Int
    ) {
        if (!isVerifiedSuperAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही ऐप वर्जन नीति अपडेट कर सकते हैं।")
            return
        }
        val nextConfig = _uiState.value.versionControlConfig.copy(
            minimumSupportedVersionCode = minVersionCode.coerceAtLeast(1),
            latestPlayStoreVersionName = latestVersionName.ifBlank { BuildConfig.VERSION_NAME },
            releaseNotesHindi = releaseNotesHindi.ifBlank { "नवीनतम सुरक्षा व वंशावली अपडेट" }
        )
        _uiState.update { state ->
            state.copy(
                versionControlConfig = nextConfig,
                simulatedClientVersionCode = simulatedClientCode,
                statusBannerMessage = "📲 ऐप वर्जन नियंत्रण नीति अपडेट! न्यूनतम आवश्यक वर्जन: $minVersionCode ($latestVersionName)"
            )
        }
        val repo = firebaseRepo
        if (repo != null) {
            viewModelScope.launch { repo.saveVersionControlConfig(nextConfig) }
        }
        recordAuditLog(
            actorName = "मुख्य प्रशासक",
            actorRole = "सुपर एडमिन पोर्टल",
            actionSummary = "फोर्स अपडेट नीति परिवर्तित",
            targetDetails = "Min Code: $minVersionCode, Latest: $latestVersionName",
            isHighAlert = false,
            iconCategory = "SETTINGS"
        )
    }

    fun setSimulatedClientVersionCode(code: Int) {
        _uiState.update {
            it.copy(
                simulatedClientVersionCode = code,
                statusBannerMessage = "⚙️ डेमो टेस्ट: क्लाइंट वर्जन कोड बदलकर $code कर दिया गया है।"
            )
        }
    }

    // 4) Expense Ledger & Financial Transparency
    fun addCommunityExpense(
        causeTitleHindi: String,
        categoryHindi: String,
        vendorOrBeneficiaryHindi: String,
        amountInr: Long,
        voucherNumber: String,
        receiptNoteHindi: String
    ) {
        if (!isVerifiedSuperAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही समाज व्यय लेजर में वाउचर दर्ज कर सकते हैं।")
            return
        }
        val cleanTitle = causeTitleHindi.trim().ifBlank { "समाज विकास एवं मंदिर विस्तार व्यय" }
        val cleanCat = categoryHindi.trim().ifBlank { "🏛️ मंदिर निर्माण व जीर्णोद्धार" }
        val cleanVendor = vendorOrBeneficiaryHindi.trim().ifBlank { "अधिकृत वेंडर / लाभार्थी" }
        val cleanVoucher = voucherNumber.trim().ifBlank { "EXP-${System.currentTimeMillis() % 100000}" }
        val cleanNote = receiptNoteHindi.trim().ifBlank { "समिति एवं सुपर एडमिन द्वारा स्वीकृत ऑडिटेड वाउचर।" }

        val newExpense = CommunityExpenseRecord(
            id = "exp_${System.currentTimeMillis()}",
            causeTitleHindi = cleanTitle,
            categoryHindi = cleanCat,
            vendorOrBeneficiaryHindi = cleanVendor,
            amountInr = amountInr.coerceAtLeast(100L),
            expenseDateHindi = "आज • ${System.currentTimeMillis() % 1000}",
            voucherNumber = cleanVoucher,
            receiptNoteHindi = cleanNote,
            approvedByAdminPhone = "मुख्य प्रशासक"
        )

        _uiState.update { state ->
            state.copy(
                communityExpenses = listOf(newExpense) + state.communityExpenses,
                statusBannerMessage = "💰 व्यय वाउचर #$cleanVoucher (₹$amountInr) सफलतापूर्वक लेजर में दर्ज कर दिया गया है!"
            )
        }
        val repo = firebaseRepo
        val uid = activeSignedInUid()
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch { repo.saveExpense(uid, newExpense) }
        }

        recordAuditLog(
            actorName = "मुख्य प्रशासक",
            actorRole = "सुपर एडमिन पोर्टल",
            actionSummary = "नया व्यय वाउचर दर्ज ($cleanVoucher)",
            targetDetails = "$cleanTitle: ₹$amountInr ($cleanCat)",
            isHighAlert = false,
            iconCategory = "FINANCE"
        )
    }

    fun deleteCommunityExpense(expenseId: String) {
        if (!isVerifiedSuperAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही व्यय वाउचर हटा सकते हैं।")
            return
        }
        _uiState.update { state ->
            val target = state.communityExpenses.find { it.id == expenseId }
            state.copy(
                communityExpenses = state.communityExpenses.filterNot { it.id == expenseId },
                statusBannerMessage = "🗑️ व्यय वाउचर #${target?.voucherNumber ?: expenseId} लेजर से हटा दिया गया है।"
            )
        }
        recordAuditLog(
            actorName = "मुख्य प्रशासक",
            actorRole = "सुपर एडमिन पोर्टल",
            actionSummary = "व्यय वाउचर हटाया गया",
            targetDetails = "Voucher ID: $expenseId",
            isHighAlert = true,
            iconCategory = "FINANCE"
        )
    }

    // 5) Admin Audit Trail (Security Log)
    fun recordAuditLog(
        actorName: String = "मुख्य प्रशासक",
        actorRole: String = "सुपर एडमिन पोर्टल",
        actionSummary: String,
        targetDetails: String,
        isHighAlert: Boolean = false,
        iconCategory: String = "SECURITY"
    ) {
        val newEntry = AdminAuditLogEntry(
            id = "aud_${System.currentTimeMillis()}",
            actorNameHindi = actorName,
            actorRoleHindi = actorRole,
            actionSummaryHindi = actionSummary,
            targetDetailsHindi = targetDetails,
            timestampHindi = "अभी • लाइव",
            isHighAlert = isHighAlert,
            iconCategory = iconCategory
        )
        _uiState.update { state ->
            state.copy(auditLogs = listOf(newEntry) + state.auditLogs.take(50))
        }
        val repo = firebaseRepo
        if (repo != null && _uiState.value.isAdminLoggedIn) {
            viewModelScope.launch { repo.appendAuditLog(newEntry) }
        }
    }

    fun clearAuditLogs() {
        if (!isVerifiedSuperAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही ऑडिट लॉग्स प्रबंधित कर सकते हैं।")
            return
        }
        _uiState.update { state ->
            state.copy(
                auditLogs = emptyList(),
                statusBannerMessage = "सुरक्षा ऑडिट लॉग्स खाली कर दिए गए हैं।"
            )
        }
    }

    // 6) In-App Profanity & Toxic Word Blacklist Filter
    fun addToxicBlacklistWord(word: String) {
        if (!isVerifiedSuperAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही ब्लैकलिस्ट अपडेट कर सकते हैं।")
            return
        }
        val clean = word.trim().lowercase()
        if (clean.isBlank()) return
        _uiState.update { state ->
            val existing = state.toxicWordFilterConfig.blacklistedWords
            if (clean in existing.map { it.lowercase() }) {
                state.copy(statusBannerMessage = "यह शब्द पहले से ही ब्लैकलिस्ट में मौजूद है।")
            } else {
                state.copy(
                    toxicWordFilterConfig = state.toxicWordFilterConfig.copy(
                        blacklistedWords = existing + clean
                    ),
                    statusBannerMessage = "🛡️ शब्द '$clean' को टॉक्सिक ब्लैकलिस्ट में जोड़ दिया गया है।"
                )
            }
        }
        recordAuditLog(
            actorName = "मुख्य प्रशासक",
            actorRole = "सुपर एडमिन पोर्टल",
            actionSummary = "ब्लैकलिस्ट में नया शब्द जोड़ा",
            targetDetails = "शब्द: '$clean'",
            isHighAlert = false,
            iconCategory = "SECURITY"
        )
    }

    fun removeToxicBlacklistWord(word: String) {
        if (!isVerifiedSuperAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही ब्लैकलिस्ट अपडेट कर सकते हैं।")
            return
        }
        _uiState.update { state ->
            val updated = state.toxicWordFilterConfig.blacklistedWords.filterNot {
                it.equals(word, ignoreCase = true)
            }
            state.copy(
                toxicWordFilterConfig = state.toxicWordFilterConfig.copy(
                    blacklistedWords = updated
                ),
                statusBannerMessage = "शब्द '$word' को ब्लैकलिस्ट से हटा दिया गया है।"
            )
        }
        recordAuditLog(
            actorName = "मुख्य प्रशासक",
            actorRole = "सुपर एडमिन पोर्टल",
            actionSummary = "ब्लैकलिस्ट से शब्द हटाया",
            targetDetails = "शब्द: '$word'",
            isHighAlert = false,
            iconCategory = "SECURITY"
        )
    }

    fun toggleToxicFilterEnabled(enabled: Boolean) {
        if (!isVerifiedSuperAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही टॉक्सिक फिल्टर नियंत्रित कर सकते हैं।")
            return
        }
        _uiState.update { state ->
            state.copy(
                toxicWordFilterConfig = state.toxicWordFilterConfig.copy(
                    isFilterEnabled = enabled
                ),
                statusBannerMessage = if (enabled) "🛡️ इन-ऐप टॉक्सिक वर्ड फिल्टर सक्रिय (ON)!" else "⚠️ टॉक्सिक वर्ड फिल्टर निष्क्रिय (OFF)!"
            )
        }
        recordAuditLog(
            actorName = "मुख्य प्रशासक",
            actorRole = "सुपर एडमिन पोर्टल",
            actionSummary = if (enabled) "टॉक्सिक फिल्टर सक्षम (ON)" else "टॉक्सिक फिल्टर बंद (OFF)",
            targetDetails = "सार्वजनिक पोस्ट व चैट फिल्टर स्थिति",
            isHighAlert = !enabled,
            iconCategory = "SECURITY"
        )
    }

    // ========================================================================
    // 7) APP-OPEN ANNOUNCEMENT POPUP BANNER SYSTEM (SUPER ADMIN CONTROLLED)
    // ========================================================================
    fun togglePopupBannerEnabled(enabled: Boolean) {
        if (!isVerifiedSuperAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही पॉपअप बैनर नियंत्रित कर सकते हैं।")
            return
        }
        val updated = _uiState.value.popupBannerConfig.copy(isEnabled = enabled)
        _uiState.update { state ->
            state.copy(
                popupBannerConfig = updated,
                statusBannerMessage = if (enabled) {
                    "📢 होम ऐप-ओपन पॉपअप बैनर सक्रिय (ON) कर दिया गया है!"
                } else {
                    "होम ऐप-ओपन पॉपअप बैनर निष्क्रिय (OFF) कर दिया गया है।"
                }
            )
        }
        val repo = firebaseRepo
        if (repo != null) {
            viewModelScope.launch { repo.savePopupBannerConfig(updated) }
        }
        recordAuditLog(
            actorName = "मुख्य प्रशासक",
            actorRole = "सुपर एडमिन पोर्टल",
            actionSummary = if (enabled) "होम पॉपअप बैनर सक्षम (ON)" else "होम पॉपअप बैनर बंद (OFF)",
            targetDetails = "होम स्क्रीन ऐप-ओपन घोषणा पॉपअप स्थिति",
            isHighAlert = false,
            iconCategory = "SETTINGS"
        )
    }

    fun updatePopupBannerConfig(
        enabled: Boolean,
        imageUrl: String,
        titleHindi: String,
        descriptionHindi: String,
        actionLabelHindi: String,
        actionUrl: String,
        destinationUrl: String = actionUrl,
        mediaType: String = "image",
        bannerMediaUrl: String = imageUrl
    ) {
        if (!isVerifiedSuperAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही पॉपअप बैनर कॉन्फ़िगरेशन बदल सकते हैं।")
            return
        }
        if (_uiState.value.isUploadingPopupBanner) {
            return
        }
        val cleanMedia = bannerMediaUrl.trim().ifBlank { imageUrl.trim() }.ifBlank {
            _uiState.value.popupBannerConfig.effectiveMediaUrl
        }
        val resolvedType = if (
            mediaType.equals("video", ignoreCase = true) ||
            cleanMedia.lowercase().let { lower ->
                lower.contains(".mp4") || lower.contains(".webm") || lower.contains(".mov") ||
                    lower.contains(".m4v") || lower.contains(".3gp") || lower.contains("/video/") ||
                    lower.contains("%2fvideo%2f")
            }
        ) {
            "video"
        } else {
            "image"
        }
        val cleanTitle = titleHindi.trim().ifBlank { "॥ समाज विशेष घोषणा ॥" }
        val cleanDesc = descriptionHindi.trim().ifBlank { "अखिल भारतीय ओड राजपूत समाज नवीनतम सूचना।" }
        val cleanActionLabel = actionLabelHindi.trim().ifBlank { "अधिक जानकारी देखें" }
        val cleanDestinationUrl = destinationUrl.trim().ifBlank { actionUrl.trim() }
        val isLocalUpload = cleanMedia.startsWith("content://", ignoreCase = true) ||
            cleanMedia.startsWith("file://", ignoreCase = true)

        val repo = firebaseRepo
        if (repo != null && isLocalUpload) {
            val uri = runCatching { android.net.Uri.parse(cleanMedia) }.getOrNull()
            if (uri == null) {
                _uiState.update {
                    it.copy(
                        isUploadingPopupBanner = false,
                        popupBannerUploadProgress = 0f,
                        popupBannerUploadError = "चयनित मीडिया फ़ाइल पढ़ी नहीं जा सकी।"
                    )
                }
                return
            }
            val uid = _uiState.value.firebaseAuthUid ?: "super_admin"
            _uiState.update {
                it.copy(
                    isUploadingPopupBanner = true,
                    popupBannerUploadProgress = 0.02f,
                    popupBannerUploadError = null,
                    statusBannerMessage = if (resolvedType == "video") {
                        "⏳ HD पॉपअप वीडियो Firebase Storage में अपलोड हो रहा है..."
                    } else {
                        "⏳ HD पॉपअप इमेज (1440px, 90% क्वालिटी) अपलोड हो रही है..."
                    }
                )
            }
            viewModelScope.launch {
                val uploadResult = repo.uploadPopupBannerMedia(
                    localUri = uri,
                    mediaType = resolvedType,
                    uid = uid,
                    onProgress = { progress ->
                        _uiState.update { st ->
                            st.copy(popupBannerUploadProgress = progress.coerceIn(0f, 1f))
                        }
                    }
                )
                uploadResult.onSuccess { uploadedUrl ->
                    val finalConfig = _uiState.value.popupBannerConfig.copy(
                        isEnabled = enabled,
                        imageUrl = if (resolvedType == "video") "" else uploadedUrl,
                        bannerMediaUrl = uploadedUrl,
                        bannerMediaType = resolvedType,
                        titleHindi = cleanTitle,
                        descriptionHindi = cleanDesc,
                        actionButtonTextHindi = cleanActionLabel,
                        destinationUrl = cleanDestinationUrl,
                        actionUrlOrTarget = cleanDestinationUrl,
                        lastUpdatedByAdmin = "मुख्य प्रशासक"
                    )
                    val saveResult = repo.savePopupBannerConfig(finalConfig)
                    if (saveResult.isSuccess) {
                        _uiState.update { st ->
                            st.copy(
                                popupBannerConfig = finalConfig,
                                hasDismissedPopupBannerInSession = false,
                                isUploadingPopupBanner = false,
                                popupBannerUploadProgress = 1f,
                                popupBannerUploadError = null,
                                statusBannerMessage = if (resolvedType == "video") {
                                    "✅ HD पॉपअप वीडियो व विवरण लाइव सहेजा गया!"
                                } else {
                                    "✅ HD पॉपअप बैनर फोटो व विवरण लाइव सहेजा गया!"
                                }
                            )
                        }
                        recordAuditLog(
                            actorName = "मुख्य प्रशासक",
                            actorRole = "सुपर एडमिन पोर्टल",
                            actionSummary = "होम पॉपअप बैनर (${resolvedType.uppercase()}) व लिंक अपडेट",
                            targetDetails = "${cleanTitle.take(30)} -> $cleanDestinationUrl",
                            isHighAlert = false,
                            iconCategory = "SETTINGS"
                        )
                    } else {
                        _uiState.update { st ->
                            st.copy(
                                isUploadingPopupBanner = false,
                                popupBannerUploadProgress = 0f,
                                popupBannerUploadError = saveResult.exceptionOrNull()?.localizedMessage
                                    ?: "Firestore में बैनर सहेजा नहीं जा सका।"
                            )
                        }
                    }
                }.onFailure { err ->
                    _uiState.update { st ->
                        st.copy(
                            isUploadingPopupBanner = false,
                            popupBannerUploadProgress = 0f,
                            popupBannerUploadError = err.localizedMessage ?: "मीडिया अपलोड विफल रहा।"
                        )
                    }
                }
            }
            return
        }

        val updated = _uiState.value.popupBannerConfig.copy(
            isEnabled = enabled,
            imageUrl = if (resolvedType == "video") "" else cleanMedia,
            bannerMediaUrl = cleanMedia,
            bannerMediaType = resolvedType,
            titleHindi = cleanTitle,
            descriptionHindi = cleanDesc,
            actionButtonTextHindi = cleanActionLabel,
            destinationUrl = cleanDestinationUrl,
            actionUrlOrTarget = cleanDestinationUrl,
            lastUpdatedByAdmin = "मुख्य प्रशासक"
        )
        _uiState.update { state ->
            state.copy(
                popupBannerConfig = updated,
                hasDismissedPopupBannerInSession = false,
                popupBannerUploadError = null,
                statusBannerMessage = "✨ होम पॉपअप घोषणा बैनर एवं डेस्टिनेशन लिंक सफलतापूर्वक अपडेट हो गया!"
            )
        }
        if (repo != null) {
            viewModelScope.launch {
                val saveRes = repo.savePopupBannerConfig(updated)
                if (saveRes.isFailure) {
                    _uiState.update { st ->
                        st.copy(
                            popupBannerUploadError = saveRes.exceptionOrNull()?.localizedMessage
                                ?: "Firestore में बैनर सहेजा नहीं जा सका।"
                        )
                    }
                }
            }
        }
        recordAuditLog(
            actorName = "मुख्य प्रशासक",
            actorRole = "सुपर एडमिन पोर्टल",
            actionSummary = "होम पॉपअप बैनर सामग्री व लिंक अपडेट",
            targetDetails = "${cleanTitle.take(30)} -> $cleanDestinationUrl",
            isHighAlert = false,
            iconCategory = "SETTINGS"
        )
    }

    fun clearPopupBannerUploadError() {
        _uiState.update { it.copy(popupBannerUploadError = null) }
    }

    fun dismissPopupBannerForSession() {
        _uiState.update { it.copy(hasDismissedPopupBannerInSession = true) }
    }

    fun resetPopupBannerSession() {
        _uiState.update { it.copy(hasDismissedPopupBannerInSession = false) }
    }

    // ========================================================================
    // 8) TWO-WAY LIVE EMERGENCY LOCATION TRACKING & ROUTE ASSISTANCE SYSTEM
    // ========================================================================

    fun updateSelectedDistressReason(noteHindi: String) {
        _uiState.update {
            it.copy(selectedDistressReasonHindi = noteHindi.trim().ifBlank {
                EmergencyRadarSampleRepository.presetDistressReasonsHindi.first()
            })
        }
    }

    fun updateLiveUserGpsLocation(latitude: Double, longitude: Double, landmarkHindi: String) {
        if (!LiveGpsLocationHelper.isValidNonZeroCoord(latitude, longitude)) return
        val resolvedLabel = landmarkHindi.ifBlank {
            val u = _uiState.value.currentUser
            listOf(u.villageOrWard, u.tehsilOrCity, u.district)
                .filter { it.isNotBlank() }
                .joinToString(", ")
                .ifBlank { "लाइव GPS लोकेशन (${"%.4f".format(latitude)}, ${"%.4f".format(longitude)})" }
        }
        _uiState.update { state ->
            state.copy(
                liveUserLocationLatLng = EmergencyLatLng(
                    latitude = latitude,
                    longitude = longitude,
                    landmarkHindi = resolvedLabel
                ),
                currentUser = state.currentUser.copy(
                    latitude = latitude,
                    longitude = longitude,
                    locationUpdatedAtMillis = System.currentTimeMillis()
                )
            )
        }
        val uid = _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        val repo = firebaseRepo
        if (repo != null && uid.isNotBlank()) {
            viewModelScope.launch(safeSyncExceptionHandler) {
                repo.updateUserLiveLocation(uid, latitude, longitude, resolvedLabel)
            }
        }
    }

    fun dispatchEmergencySignalToHelper(
        helper: NearbyEmergencyHelper,
        customDistressNoteHindi: String? = null
    ) {
        val state = _uiState.value
        val currentUser = state.currentUser
        val note = customDistressNoteHindi?.trim()?.takeIf { it.isNotBlank() }
            ?: state.selectedDistressReasonHindi

        val userAreaLabel = listOf(currentUser.villageOrWard, currentUser.tehsilOrCity, currentUser.district, currentUser.state)
            .filter { it.isNotBlank() }
            .joinToString(", ")
            .ifBlank { "सक्रिय GPS लोकेशन" }

        val distressedLocation = state.liveUserLocationLatLng ?: EmergencyLatLng(
            latitude = 0.0,
            longitude = 0.0,
            landmarkHindi = userAreaLabel
        )

        val alert = IncomingEmergencyAlert(
            alertId = "sos_live_${System.currentTimeMillis()}",
            distressedUserId = currentUser.uid,
            distressedUserNameHindi = currentUser.fullName.ifBlank { "समाज सदस्य" },
            distressedUserGotraHindi = currentUser.gotraOrLineage,
            distressedUserBloodGroup = state.currentUserBloodGroup.label,
            distressedUserPhone = currentUser.publicPhoneIfAllowed,
            distressedUserAvatarStyle = currentUser.avatarStyleId,
            distressedUserPhotoUri = currentUser.photoStatusLabel,
            distressedLandmarkHindi = distressedLocation.landmarkHindi,
            helperId = helper.id,
            helperNameHindi = helper.helperNameHindi,
            helperDesignationHindi = helper.designationHindi,
            helperPhone = helper.contactPhone,
            helperVehicleHindi = helper.vehicleTypeHindi,
            helperIsCarPin = helper.isDrivingCar,
            exactDistanceMeters = helper.distanceMeters,
            exactDistanceLabelHindi = helper.distanceLabelHindi,
            distressNoteHindi = note,
            distressedLocation = distressedLocation,
            helperStartLocation = helper.helperLocation,
            routeWaypoints = helper.routeWaypointsToUser,
            dispatchedTimeHindi = "अभी लाइव • उच्च प्राथमिकता आपातकालीन SOS"
        )

        _uiState.update {
            it.copy(
                incomingEmergencyAlert = alert,
                statusBannerMessage = "🚨 ${helper.helperNameHindi} को आपातकालीन कॉल व लाइव लोकेशन सिग्नल भेजा गया!"
            )
        }
    }

    fun dispatchEmergencySignalToBloodDonor(
        donor: BloodDonorRecord,
        customDistressNoteHindi: String? = null
    ) {
        val baseLoc = _uiState.value.liveUserLocationLatLng ?: EmergencyLatLng(
            latitude = 0.0,
            longitude = 0.0,
            landmarkHindi = listOf(donor.tehsil, donor.district, donor.state).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "रक्तदाता स्थान" }
        )
        val donorLoc = EmergencyLatLng(
            latitude = baseLoc.latitude,
            longitude = baseLoc.longitude,
            landmarkHindi = listOf(donor.tehsil, donor.district, donor.state).filter { it.isNotBlank() }.joinToString(", ")
        )
        val mappedHelper = NearbyEmergencyHelper(
            id = "donor_hlp_${donor.id}",
            helperNameHindi = donor.donorName,
            gotraHindi = "रक्तदाता (${donor.bloodGroup.label})",
            designationHindi = "सक्रिय रक्तदाता • ${listOf(donor.tehsil, donor.district).filter { it.isNotBlank() }.joinToString(", ")}",
            bloodGroupLabel = donor.bloodGroup.label,
            distanceMeters = 0,
            distanceLabelHindi = listOf(donor.tehsil, donor.district).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "पंजीकृत रक्तदाता" },
            etaMinutes = 0,
            vehicleTypeHindi = "आपातकालीन रक्तदाता सहायता",
            isDrivingCar = true,
            currentLandmarkHindi = listOf(donor.tehsil, donor.district).filter { it.isNotBlank() }.joinToString(", "),
            contactPhone = donor.contactPhone,
            avatarStyleId = 1,
            helperLocation = donorLoc,
            routeWaypointsToUser = listOf(
                EmergencyRouteWaypoint(
                    point = donorLoc,
                    distanceFromStartMeters = 0,
                    instructionHindi = "रक्तदाता से संपर्क कर अस्पताल पहुँचें",
                    roadNameHindi = donor.district.ifBlank { "निकटतम मार्ग" }
                )
            )
        )
        val note = customDistressNoteHindi?.takeIf { it.isNotBlank() }
            ?: "🩸 आपातकालीन रक्त (${donor.bloodGroup.label}) व तत्काल सहायता की आवश्यकता — कृपया लाइव लोकेशन पर पधारें।"
        dispatchEmergencySignalToHelper(mappedHelper, note)
    }

    fun acceptEmergencyAlertAndStartNavigation() {
        val alert = _uiState.value.incomingEmergencyAlert ?: return
        val firstWaypoint = alert.routeWaypoints.firstOrNull()
        val session = LiveEmergencyTrackingSession(
            sessionId = "trk_${System.currentTimeMillis()}",
            distressedUserNameHindi = alert.distressedUserNameHindi,
            distressedUserPhone = alert.distressedUserPhone,
            distressedUserGotraHindi = alert.distressedUserGotraHindi,
            distressedUserBloodGroup = alert.distressedUserBloodGroup,
            distressedUserAvatarStyle = alert.distressedUserAvatarStyle,
            distressedUserPhotoUri = alert.distressedUserPhotoUri,
            distressedLandmarkHindi = alert.distressedLandmarkHindi,
            distressedLocation = alert.distressedLocation,
            helperId = alert.helperId,
            helperNameHindi = alert.helperNameHindi,
            helperDesignationHindi = alert.helperDesignationHindi,
            helperPhone = alert.helperPhone,
            helperVehicleHindi = alert.helperVehicleHindi,
            helperIsCarPin = alert.helperIsCarPin,
            helperStartLocation = alert.helperStartLocation,
            helperCurrentLocation = alert.helperStartLocation,
            routeWaypoints = alert.routeWaypoints,
            routeProgressFraction = 0.0f,
            initialDistanceMeters = alert.exactDistanceMeters,
            remainingDistanceMeters = alert.exactDistanceMeters,
            etaMinutes = ((alert.exactDistanceMeters / 280.0).toInt()).coerceAtLeast(1),
            currentTurnInstructionHindi = firstWaypoint?.instructionHindi
                ?: "नेविगेशन प्रारंभ — मुख्य मार्ग से पीड़ित सदस्य की ओर बढ़ें",
            currentRoadNameHindi = firstWaypoint?.roadNameHindi ?: "NH-27 सर्विस रोड",
            helperSpeedKmh = if (alert.helperIsCarPin) 38 else 32,
            helperBearingDegrees = 42f,
            distressNoteHindi = alert.distressNoteHindi,
            isSimulationPaused = false,
            hasArrived = false
        )

        _uiState.update {
            it.copy(
                incomingEmergencyAlert = null,
                activeEmergencyTrackingSession = session,
                isShowingLiveTrackingFullScreen = true,
                statusBannerMessage = "✅ ${alert.helperNameHindi} ने सहायता स्वीकार कर ली है! लाइव टू-वे नेविगेशन प्रारंभ।"
            )
        }
    }

    fun declineEmergencyAlert() {
        val declinedHelperName = _uiState.value.incomingEmergencyAlert?.helperNameHindi ?: "सहायक"
        _uiState.update {
            it.copy(
                incomingEmergencyAlert = null,
                statusBannerMessage = "❌ $declinedHelperName अभी अनुपलब्ध हैं। कृपया रडार से अन्य नजदीकी सहायक चुनें।"
            )
        }
    }

    fun advanceLiveEmergencyRouteStep(stepDelta: Float = 0.032f) {
        val currentSession = _uiState.value.activeEmergencyTrackingSession ?: return
        if (currentSession.isSimulationPaused || currentSession.hasArrived) return

        val newFraction = (currentSession.routeProgressFraction + stepDelta).coerceIn(0f, 1f)
        val waypoints = currentSession.routeWaypoints
        val totalSegments = (waypoints.size - 1).coerceAtLeast(1)
        val scaledPos = newFraction * totalSegments
        val segIndex = scaledPos.toInt().coerceIn(0, totalSegments - 1)
        val localT = (scaledPos - segIndex).coerceIn(0f, 1f)

        val startWp = waypoints.getOrElse(segIndex) { waypoints.first() }
        val endWp = waypoints.getOrElse((segIndex + 1).coerceAtMost(waypoints.lastIndex)) { waypoints.last() }

        val interpLat = startWp.point.latitude + (endWp.point.latitude - startWp.point.latitude) * localT
        val interpLng = startWp.point.longitude + (endWp.point.longitude - startWp.point.longitude) * localT

        val dLat = endWp.point.latitude - startWp.point.latitude
        val dLng = endWp.point.longitude - startWp.point.longitude
        val bearingRad = kotlin.math.atan2(dLng, dLat)
        val bearingDeg = ((Math.toDegrees(bearingRad).toFloat() + 360f) % 360f)

        val remainingMeters = ((1f - newFraction) * currentSession.initialDistanceMeters).toInt().coerceAtLeast(0)
        val arrived = newFraction >= 0.995f || remainingMeters <= 8
        val dynamicEta = when {
            arrived -> 0
            remainingMeters <= 220 -> 1
            remainingMeters <= 520 -> 2
            remainingMeters <= 850 -> 3
            else -> 4
        }

        val activeWaypointForInstruction = if (arrived) waypoints.last() else startWp

        val updatedSession = currentSession.copy(
            helperCurrentLocation = EmergencyLatLng(
                latitude = if (arrived) currentSession.distressedLocation.latitude else interpLat,
                longitude = if (arrived) currentSession.distressedLocation.longitude else interpLng,
                landmarkHindi = activeWaypointForInstruction.point.landmarkHindi
            ),
            routeProgressFraction = if (arrived) 1f else newFraction,
            remainingDistanceMeters = if (arrived) 0 else remainingMeters,
            etaMinutes = dynamicEta,
            currentTurnInstructionHindi = activeWaypointForInstruction.instructionHindi,
            currentRoadNameHindi = activeWaypointForInstruction.roadNameHindi,
            helperSpeedKmh = if (arrived) 0 else if (currentSession.helperIsCarPin) 38 else 30,
            helperBearingDegrees = bearingDeg,
            hasArrived = arrived
        )

        _uiState.update {
            it.copy(activeEmergencyTrackingSession = updatedSession)
        }
    }

    fun togglePauseLiveTrackingSimulation() {
        _uiState.update { state ->
            val session = state.activeEmergencyTrackingSession ?: return@update state
            state.copy(
                activeEmergencyTrackingSession = session.copy(
                    isSimulationPaused = !session.isSimulationPaused
                )
            )
        }
    }

    fun resetLiveTrackingSimulationToStart() {
        _uiState.update { state ->
            val session = state.activeEmergencyTrackingSession ?: return@update state
            val firstWp = session.routeWaypoints.firstOrNull()
            state.copy(
                activeEmergencyTrackingSession = session.copy(
                    helperCurrentLocation = session.helperStartLocation,
                    routeProgressFraction = 0f,
                    remainingDistanceMeters = session.initialDistanceMeters,
                    etaMinutes = ((session.initialDistanceMeters / 280.0).toInt()).coerceAtLeast(1),
                    currentTurnInstructionHindi = firstWp?.instructionHindi
                        ?: "नेविगेशन पुनः प्रारंभ — मुख्य मार्ग से आगे बढ़ें",
                    currentRoadNameHindi = firstWp?.roadNameHindi ?: "NH-27 सर्विस रोड",
                    helperSpeedKmh = if (session.helperIsCarPin) 38 else 32,
                    hasArrived = false,
                    isSimulationPaused = false
                )
            )
        }
    }

    fun updateLiveTrackingGpsPermissionStatus(
        granted: Boolean,
        realLat: Double? = null,
        realLng: Double? = null
    ) {
        _uiState.update { state ->
            val session = state.activeEmergencyTrackingSession ?: return@update state
            val realLoc = if (realLat != null && realLng != null) {
                EmergencyLatLng(realLat, realLng, "डिवाइस लाइव GPS")
            } else {
                session.realDeviceGpsLocation
            }
            state.copy(
                activeEmergencyTrackingSession = session.copy(
                    isGpsPermissionGranted = granted,
                    realDeviceGpsLocation = realLoc
                )
            )
        }
    }

    fun setShowLiveTrackingFullScreen(show: Boolean) {
        _uiState.update { it.copy(isShowingLiveTrackingFullScreen = show) }
    }

    fun endEmergencyTrackingSession() {
        _uiState.update { state ->
            state.copy(
                activeEmergencyTrackingSession = null,
                isShowingLiveTrackingFullScreen = false,
                completedEmergencySessionsCount = state.completedEmergencySessionsCount + 1,
                statusBannerMessage = "✅ सहायता पूर्ण हुई (End Tracking Session) — लाइव लोकेशन शेयरिंग समाप्त कर दी गई है।"
            )
        }
    }

    // =========================================================================
    // BLUE TICK SUBSCRIPTION SYSTEM, PLAY BILLING VERIFICATION & ADMIN CONTROLS
    // =========================================================================
    fun setShowBlueTickSubscriptionDialog(show: Boolean) {
        if (show && !_uiState.value.remoteUiConfig.blueTickEnabled) {
            _uiState.update {
                it.copy(
                    showBlueTickSubscriptionDialog = false,
                    statusBannerMessage = "ब्लू टिक सदस्यता सेवा अभी अस्थायी रूप से बंद है।"
                )
            }
            return
        }
        _uiState.update {
            it.copy(
                showBlueTickSubscriptionDialog = show,
                blueTickStatusMessage = if (show) null else it.blueTickStatusMessage
            )
        }
        if (show) {
            refreshBlueTickStoreCatalog()
        }
    }

    fun dismissBlueTickStatusMessage() {
        _uiState.update { it.copy(blueTickStatusMessage = null) }
    }

    fun refreshBlueTickStoreCatalog() {
        val ctx = appContextRef ?: return
        val productIds = _uiState.value.blueTickPlans
            .filter { it.isActive }
            .map { it.googlePlayProductId }
        runCatching {
            ensureBillingManager(ctx).connectAndQuery(productIds)
        }
    }

    fun purchaseBlueTickPlan(activity: Activity?, plan: BlueTickPlan) {
        if (!plan.isActive) {
            _uiState.update {
                it.copy(blueTickStatusMessage = "⚠️ यह प्लान वर्तमान में सुपर एडमिन द्वारा बंद (Inactive) किया गया है।")
            }
            return
        }
        val uid = _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        if (uid.isBlank()) {
            _uiState.update {
                it.copy(blueTickStatusMessage = "⚠️ ब्लू टिक प्लान खरीदने के लिए कृपया पहले लॉगिन करें।")
            }
            return
        }
        if (activity == null) {
            _uiState.update {
                it.copy(blueTickStatusMessage = "⚠️ Google Play भुगतान स्क्रीन खोलने में समस्या आई। कृपया पुनः प्रयास करें।")
            }
            return
        }

        lastPendingPurchasedPlanId = plan.id
        _uiState.update {
            it.copy(
                isProcessingBlueTickPurchase = true,
                blueTickStatusMessage = "🔄 Google Play Billing के माध्यम से '${plan.name}' की भुगतान प्रक्रिया शुरू हो रही है..."
            )
        }

        val bm = ensureBillingManager(activity)
        viewModelScope.launch {
            val result = bm.launchPurchase(activity = activity, plan = plan, userUid = uid)
            result.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isProcessingBlueTickPurchase = false,
                        blueTickStatusMessage = "ℹ️ ${err.message ?: "Google Play Store अभी उपलब्ध नहीं है। आप बिना प्लान के भी पूरा ऐप उपयोग कर सकते हैं।"}"
                    )
                }
            }
        }
    }

    private fun onPlayBillingPurchaseReceived(purchase: Purchase) {
        val token = purchase.purchaseToken.trim()
        if (token.isBlank() || token in processedPurchaseTokens) return
        val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
            ?: _uiState.value.firebaseAuthUid
            ?: _uiState.value.currentUser.uid
        if (uid.isNullOrBlank()) return

        val repo = firebaseRepo ?: appContextRef?.let { runCatching { ensureRepo(it) }.getOrNull() } ?: return
        val purchasedProductIds = purchase.products
        val catalog = (_uiState.value.blueTickPlans + BlueTickPlansCatalog.defaultPlans).distinctBy { it.id }
        val profileHint = runCatching { purchase.accountIdentifiers?.obfuscatedProfileId.orEmpty() }.getOrDefault("")
        val hintedPlanId = profileHint.substringBefore('|').trim()
        val hintedBasePlanId = profileHint.substringAfter('|', "").trim()
        val pendingPlanId = lastPendingPurchasedPlanId?.trim().orEmpty()

        val matchedPlan = catalog.firstOrNull { plan ->
            hintedPlanId.isNotBlank() &&
                plan.id == hintedPlanId &&
                (purchasedProductIds.isEmpty() || plan.googlePlayProductId in purchasedProductIds)
        } ?: catalog.firstOrNull { plan ->
            hintedBasePlanId.isNotBlank() &&
                plan.resolvedGooglePlayBasePlanId.equals(hintedBasePlanId, ignoreCase = true) &&
                (purchasedProductIds.isEmpty() || plan.googlePlayProductId in purchasedProductIds)
        } ?: catalog.firstOrNull { plan ->
            pendingPlanId.isNotBlank() &&
                plan.id == pendingPlanId &&
                (purchasedProductIds.isEmpty() || plan.googlePlayProductId in purchasedProductIds)
        } ?: catalog.firstOrNull { plan ->
            pendingPlanId.isNotBlank() && plan.id == pendingPlanId
        } ?: catalog.firstOrNull { plan ->
            plan.googlePlayProductId in purchasedProductIds
        } ?: return

        lastPendingPurchasedPlanId = null
        val matchedProductId = purchasedProductIds.firstOrNull { it == matchedPlan.googlePlayProductId }
            ?: matchedPlan.googlePlayProductId

        if (!processedPurchaseTokens.add(token)) return
        _uiState.update {
            it.copy(
                isProcessingBlueTickPurchase = true,
                blueTickStatusMessage = "🔐 Google Play रसीद व बैकएंड सत्यापन जारी है..."
            )
        }

        viewModelScope.launch {
            try {
                val verifyResult = repo.verifyAndActivatePlayBillingBlueTick(
                    uid = uid,
                    plan = matchedPlan,
                    orderId = purchase.orderId ?: "",
                    purchaseToken = token,
                    productId = matchedProductId,
                    packageName = purchase.packageName
                )
                verifyResult.onSuccess { record ->
                    runCatching { billingManager?.acknowledgePurchase(token) }
                    _uiState.update { state ->
                        val updatedUser = state.currentUser.copy(
                            hasBlueTick = true,
                            blueTickPlanId = record.planId,
                            blueTickPlanName = record.planName,
                            blueTickDurationDays = record.durationDays,
                            blueTickStartAtMillis = record.startAtMillis,
                            blueTickExpiryAtMillis = record.expiryAtMillis,
                            blueTickGrantedBy = "PLAY_BILLING",
                            blueTickVerificationId = record.id
                        )
                        state.copy(
                            isProcessingBlueTickPurchase = false,
                            currentUser = updatedUser,
                            allMembers = state.allMembers.map { m ->
                                if (m.uid == uid) updatedUser.copy(publicPhoneIfAllowed = m.publicPhoneIfAllowed) else m
                            },
                            blueTickStatusMessage = "✅ सत्यापन सफल! आपके अकाउंट पर '${record.planName}' ब्लू टिक बैज सक्रिय हो गया है।",
                            statusBannerMessage = "✅ ब्लू टिक बैज सक्रिय हो गया (${record.planName})!"
                        )
                    }
                }.onFailure { err ->
                    processedPurchaseTokens.remove(token)
                    _uiState.update {
                        it.copy(
                            isProcessingBlueTickPurchase = false,
                            blueTickStatusMessage = "❌ रसीद सत्यापन असफल: ${err.message ?: "कृपया पुनः प्रयास करें।"}"
                        )
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                processedPurchaseTokens.remove(token)
                throw e
            } catch (t: Throwable) {
                processedPurchaseTokens.remove(token)
                Log.w("SamajViewModel", "onPlayBillingPurchaseReceived error: ${t.message}")
                _uiState.update {
                    it.copy(
                        isProcessingBlueTickPurchase = false,
                        blueTickStatusMessage = "❌ रसीद सत्यापन में अस्थायी त्रुटि: ${t.message ?: "कृपया पुनः प्रयास करें।"}"
                    )
                }
            }
        }
    }

    fun superAdminSaveBlueTickPlan(plan: BlueTickPlan) {
        if (!requireSuperAdminSession()) return
        val repo = firebaseRepo ?: return
        viewModelScope.launch {
            val res = repo.superAdminUpsertBlueTickPlan(plan)
            res.onSuccess {
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "✅ ब्लू टिक प्लान '${plan.name}' (${plan.durationDays} दिन • ${plan.formattedPrice}) सहेजा गया।"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = "❌ प्लान अपडेट विफल: ${err.message}")
                }
            }
        }
    }

    fun superAdminToggleBlueTickPlanActive(planId: String, isActive: Boolean) {
        if (!requireSuperAdminSession()) return
        val repo = firebaseRepo ?: return
        viewModelScope.launch {
            val res = repo.superAdminSetBlueTickPlanActive(planId, isActive)
            res.onSuccess {
                val stateLabel = if (isActive) "सक्रिय (Enabled)" else "बंद (Disabled)"
                _uiState.update {
                    it.copy(statusBannerMessage = "✅ प्लान स्थिति बदली गई: $stateLabel")
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = "❌ प्लान स्थिति बदलने में त्रुटि: ${err.message}")
                }
            }
        }
    }

    fun superAdminGrantBlueTickToUser(
        targetUid: String,
        plan: BlueTickPlan?,
        customDurationDays: Int? = null,
        customExpiryAtMillis: Long? = null
    ) {
        if (!requireSuperAdminSession()) return
        val repo = firebaseRepo ?: return
        val adminUid = _uiState.value.firebaseAuthUid ?: _uiState.value.verifiedSuperAdminUid
        val resolvedDays = (customDurationDays ?: plan?.durationDays ?: 30).coerceIn(1, 3660)
        val resolvedPlanId = plan?.id ?: "super_admin_${resolvedDays}d"
        val resolvedPlanName = plan?.name ?: "$resolvedDays Days Blue Tick (Admin)"

        viewModelScope.launch {
            val res = repo.superAdminGrantOrRevokeBlueTick(
                targetUid = targetUid,
                grant = true,
                planId = resolvedPlanId,
                planName = resolvedPlanName,
                durationDays = resolvedDays,
                customExpiryAtMillis = customExpiryAtMillis,
                adminUid = adminUid
            )
            res.onSuccess {
                val nowMs = System.currentTimeMillis()
                val expiry = customExpiryAtMillis?.takeIf { it > nowMs }
                    ?: BlueTickPlansCatalog.computeExpiryMillis(nowMs, resolvedDays)
                _uiState.update { state ->
                    val updatedAdminMap = state.adminUsersByUid.toMutableMap()
                    updatedAdminMap[targetUid]?.let { existing ->
                        updatedAdminMap[targetUid] = existing.copy(
                            hasBlueTick = true,
                            blueTickPlanId = resolvedPlanId,
                            blueTickPlanName = resolvedPlanName,
                            blueTickDurationDays = resolvedDays,
                            blueTickStartAtMillis = nowMs,
                            blueTickExpiryAtMillis = expiry,
                            blueTickGrantedBy = "SUPER_ADMIN"
                        )
                    }
                    state.copy(
                        adminUsersByUid = updatedAdminMap,
                        allMembers = state.allMembers.map { m ->
                            if (m.uid == targetUid) {
                                m.copy(
                                    hasBlueTick = true,
                                    blueTickPlanId = resolvedPlanId,
                                    blueTickPlanName = resolvedPlanName,
                                    blueTickDurationDays = resolvedDays,
                                    blueTickStartAtMillis = nowMs,
                                    blueTickExpiryAtMillis = expiry,
                                    blueTickGrantedBy = "SUPER_ADMIN"
                                )
                            } else m
                        },
                        currentUser = if (state.currentUser.uid == targetUid) {
                            state.currentUser.copy(
                                hasBlueTick = true,
                                blueTickPlanId = resolvedPlanId,
                                blueTickPlanName = resolvedPlanName,
                                blueTickDurationDays = resolvedDays,
                                blueTickStartAtMillis = nowMs,
                                blueTickExpiryAtMillis = expiry,
                                blueTickGrantedBy = "SUPER_ADMIN"
                            )
                        } else state.currentUser,
                        statusBannerMessage = "✅ सदस्य को '$resolvedPlanName' ब्लू टिक प्रदान किया गया।"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = "❌ ब्लू टिक प्रदान करने में त्रुटि: ${err.message}")
                }
            }
        }
    }

    fun superAdminRevokeBlueTickFromUser(targetUid: String) {
        if (!requireSuperAdminSession()) return
        val repo = firebaseRepo ?: return
        val adminUid = _uiState.value.firebaseAuthUid ?: _uiState.value.verifiedSuperAdminUid
        viewModelScope.launch {
            val res = repo.superAdminGrantOrRevokeBlueTick(
                targetUid = targetUid,
                grant = false,
                planId = "",
                planName = "",
                durationDays = 0,
                customExpiryAtMillis = null,
                adminUid = adminUid
            )
            res.onSuccess {
                _uiState.update { state ->
                    val updatedAdminMap = state.adminUsersByUid.toMutableMap()
                    updatedAdminMap[targetUid]?.let { existing ->
                        updatedAdminMap[targetUid] = existing.copy(
                            hasBlueTick = false,
                            blueTickPlanId = "",
                            blueTickPlanName = "",
                            blueTickDurationDays = 0,
                            blueTickStartAtMillis = 0L,
                            blueTickExpiryAtMillis = 0L,
                            blueTickGrantedBy = "SUPER_ADMIN_REVOKE"
                        )
                    }
                    state.copy(
                        adminUsersByUid = updatedAdminMap,
                        allMembers = state.allMembers.map { m ->
                            if (m.uid == targetUid) {
                                m.copy(
                                    hasBlueTick = false,
                                    blueTickPlanId = "",
                                    blueTickPlanName = "",
                                    blueTickDurationDays = 0,
                                    blueTickStartAtMillis = 0L,
                                    blueTickExpiryAtMillis = 0L,
                                    blueTickGrantedBy = "SUPER_ADMIN_REVOKE"
                                )
                            } else m
                        },
                        currentUser = if (state.currentUser.uid == targetUid) {
                            state.currentUser.copy(
                                hasBlueTick = false,
                                blueTickPlanId = "",
                                blueTickPlanName = "",
                                blueTickDurationDays = 0,
                                blueTickStartAtMillis = 0L,
                                blueTickExpiryAtMillis = 0L,
                                blueTickGrantedBy = "SUPER_ADMIN_REVOKE"
                            )
                        } else state.currentUser,
                        statusBannerMessage = "🚫 सदस्य का ब्लू टिक हटा दिया (Revoke) गया है।"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = "❌ ब्लू टिक हटाने में त्रुटि: ${err.message}")
                }
            }
        }
    }

    // =========================================================================
    // CRASH & BUG MONITOR — SUPER ADMIN REMOTE QUICK FIX ACTIONS
    // =========================================================================
    fun toggleRemoteFeatureDisabled(featureKey: String, disabled: Boolean) {
        val repo = firebaseRepo ?: appContextRef?.let { ensureRepo(it) } ?: return
        val adminUid = currentAdminOrSuperUid()
        viewModelScope.launch {
            repo.toggleRemoteFeatureDisabled(featureKey, disabled, adminUid).onSuccess {
                _uiState.update { state ->
                    val updatedMap = state.appControlConfig.disabledFeatures.toMutableMap().apply {
                        put(featureKey, disabled)
                    }
                    state.copy(
                        appControlConfig = state.appControlConfig.copy(
                            disabledFeatures = updatedMap,
                            lastUpdatedByUid = adminUid,
                            lastUpdatedAtMillis = System.currentTimeMillis()
                        ),
                        statusBannerMessage = if (disabled) {
                            "🛡️ '$featureKey' मॉड्यूल रिमोटली बंद (Safe Mode) कर दिया गया है।"
                        } else {
                            "✅ '$featureKey' मॉड्यूल पुनः चालू कर दिया गया है।"
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = "❌ रिमोट मॉड्यूल कंट्रोल में त्रुटि: ${err.message}")
                }
            }
        }
    }

    fun toggleRemoteSafeMode(enabled: Boolean) {
        val repo = firebaseRepo ?: appContextRef?.let { ensureRepo(it) } ?: return
        val adminUid = currentAdminOrSuperUid()
        viewModelScope.launch {
            repo.toggleRemoteSafeMode(enabled, adminUid).onSuccess {
                _uiState.update { state ->
                    state.copy(
                        appControlConfig = state.appControlConfig.copy(
                            safeModeEnabled = enabled,
                            lastUpdatedByUid = adminUid,
                            lastUpdatedAtMillis = System.currentTimeMillis()
                        ),
                        statusBannerMessage = if (enabled) {
                            "🛡️ ग्लोबल Safe Mode चालू कर दिया गया है।"
                        } else {
                            "✅ ग्लोबल Safe Mode बंद कर दिया गया है।"
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = "❌ Safe Mode अपडेट में त्रुटि: ${err.message}")
                }
            }
        }
    }

    fun triggerRemoteCacheClearForAllUsers() {
        val repo = firebaseRepo ?: appContextRef?.let { ensureRepo(it) } ?: return
        val adminUid = currentAdminOrSuperUid()
        viewModelScope.launch {
            repo.triggerRemoteCacheClear(adminUid).onSuccess { nonce ->
                appContextRef?.let { ctx ->
                    com.example.utils.CrashLogger.handleRemoteCacheClearIfNeeded(ctx, nonce)
                }
                _uiState.update { state ->
                    state.copy(
                        appControlConfig = state.appControlConfig.copy(
                            cacheClearNonce = nonce,
                            lastUpdatedByUid = adminUid,
                            lastUpdatedAtMillis = nonce
                        ),
                        statusBannerMessage = "🧹 रिमोट कैश-क्लियर फ्लैग भेज दिया गया! अगला ऐप खोलने पर सभी उपयोगकर्ताओं का कैश साफ होगा।"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = "❌ कैश-क्लियर ट्रिगर करने में त्रुटि: ${err.message}")
                }
            }
        }
    }

    fun markCrashGroupResolved(logIds: List<String>, resolved: Boolean) {
        val repo = firebaseRepo ?: appContextRef?.let { ensureRepo(it) } ?: return
        val adminUid = currentAdminOrSuperUid()
        viewModelScope.launch {
            repo.markErrorLogsResolved(logIds, resolved, adminUid).onSuccess {
                val idSet = logIds.toSet()
                _uiState.update { state ->
                    state.copy(
                        appErrorLogs = state.appErrorLogs.map { entry ->
                            if (entry.id in idSet) {
                                entry.copy(
                                    resolved = resolved,
                                    resolvedByUid = if (resolved) adminUid else ""
                                )
                            } else entry
                        },
                        statusBannerMessage = if (resolved) {
                            "✅ यह एरर ग्रुप Resolved (हल) चिह्नित कर दिया गया।"
                        } else {
                            "🔄 यह एरर ग्रुप पुनः सक्रिय (Reopened) कर दिया गया।"
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = "❌ स्थिति अपडेट करने में त्रुटि: ${err.message}")
                }
            }
        }
    }

    private fun currentAdminOrSuperUid(): String =
        _uiState.value.verifiedSuperAdminUid
            .ifBlank { _uiState.value.firebaseAuthUid.orEmpty() }
            .ifBlank { runCatching { Firebase.auth.currentUser?.uid.orEmpty() }.getOrDefault("") }

    // =========================================================================
    // ADMOB REMOTE CONTROL & CIRCUIT BREAKER ACTIONS (admin_config/ad_control)
    // =========================================================================
    fun saveRemoteAdControlConfig(
        config: RemoteAdControlConfig,
        onResult: ((Result<Unit>) -> Unit)? = null
    ) {
        val repo = firebaseRepo ?: appContextRef?.let { ensureRepo(it) } ?: run {
            onResult?.invoke(Result.failure(IllegalStateException("सर्वर से कनेक्शन उपलब्ध नहीं है।")))
            return
        }
        val adminUid = currentAdminOrSuperUid()
        viewModelScope.launch {
            val result = repo.saveAdControlConfig(config, adminUid)
            result.onSuccess {
                val safeCfg = config.copy(
                    bannerAdUnitId = config.bannerAdUnitId.trim().takeIf { it.isEmpty() || com.example.ui.components.AdConfig.isValidAdUnitId(it) }.orEmpty(),
                    interstitialAdUnitId = config.interstitialAdUnitId.trim().takeIf { it.isEmpty() || com.example.ui.components.AdConfig.isValidAdUnitId(it) }.orEmpty(),
                    nativeAdUnitId = config.nativeAdUnitId.trim().takeIf { it.isEmpty() || com.example.ui.components.AdConfig.isValidAdUnitId(it) }.orEmpty(),
                    autoRecoveryCooldownMinutes = config.safeCooldownMinutes(),
                    interstitialCooldownSeconds = config.safeInterstitialCooldownSeconds(),
                    interstitialClickThreshold = config.safeInterstitialClickThreshold(),
                    nativeAdEveryNPosts = config.safeNativeAdEveryNPosts(),
                    bannerRefreshSeconds = config.safeBannerRefreshSeconds(),
                    lastUpdatedByUid = adminUid,
                    lastUpdatedAtMillis = System.currentTimeMillis()
                )
                com.example.ui.components.AdConfigManager.publishConfig(appContextRef, safeCfg)
                _uiState.update {
                    it.copy(
                        adControlConfig = safeCfg,
                        statusBannerMessage = "✅ सेटिंग्स सफलतापूर्वक सेव हो गईं!"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = "❌ AdMob सेटिंग्स सहेजने में त्रुटि: ${err.message}")
                }
            }
            onResult?.invoke(result)
        }
    }

    fun toggleMasterAdsRemote(enabled: Boolean) {
        saveRemoteAdControlConfig(_uiState.value.adControlConfig.copy(masterAdsEnabled = enabled))
    }

    fun toggleAdTypeRemote(adType: AdType, enabled: Boolean) {
        val cur = _uiState.value.adControlConfig
        val updated = when (adType) {
            AdType.BANNER -> cur.copy(bannerEnabled = enabled)
            AdType.INTERSTITIAL -> cur.copy(interstitialEnabled = enabled)
            AdType.NATIVE -> cur.copy(nativeEnabled = enabled)
        }
        saveRemoteAdControlConfig(updated)
    }

    fun resetAdCircuitBreakerRemote(adType: AdType? = null) {
        val repo = firebaseRepo ?: appContextRef?.let { ensureRepo(it) } ?: return
        val adminUid = currentAdminOrSuperUid()
        appContextRef?.let { ctx ->
            if (adType == null) {
                com.example.ui.components.SafeAdManager.resetAllAndTestLoadAds(ctx) { statusMsg ->
                    _uiState.update { it.copy(statusBannerMessage = statusMsg) }
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        runCatching {
                            android.widget.Toast.makeText(ctx, statusMsg, android.widget.Toast.LENGTH_LONG).show()
                        }
                    }
                }
            } else {
                com.example.ui.components.SafeAdManager.resetCircuitBreaker(ctx, adType)
            }
        }
        viewModelScope.launch {
            repo.triggerAdCircuitBreakerReset(adminUid).onSuccess { nonce ->
                _uiState.update { state ->
                    state.copy(
                        adControlConfig = state.adControlConfig.copy(
                            circuitResetNonce = nonce,
                            lastUpdatedByUid = adminUid,
                            lastUpdatedAtMillis = nonce
                        ),
                        statusBannerMessage = if (adType == null) {
                            "🔄 सभी Ad सर्किट ब्रेकर रीसेट हो गए! Banner, Interstitial व Native टेस्ट-लोड हो रहे हैं।"
                        } else {
                            "🔄 ${adType.labelHindi} सर्किट ब्रेकर रीसेट कर दिया गया।"
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = "⚠️ स्थानीय रीसेट हो गया, पर Firestore अपडेट विफल: ${err.message}")
                }
            }
        }
    }

    // =========================================================================
    // REMOTE APP MANAGER / SERVER-DRIVEN UI ACTIONS (admin_config/remote_ui)
    // =========================================================================
    fun saveRemoteUiConfig(
        config: RemoteUiConfig,
        customSuccessMessage: String? = null
    ) {
        val repo = firebaseRepo ?: appContextRef?.let { ensureRepo(it) } ?: return
        val adminUid = currentAdminOrSuperUid()
        viewModelScope.launch {
            repo.saveRemoteUiConfig(config, adminUid).onSuccess {
                val now = System.currentTimeMillis()
                val normalized = config.copy(
                    customSections = config.customSections
                        .sortedBy { it.order }
                        .mapIndexed { idx, s -> s.copy(order = idx) },
                    lastUpdatedByUid = adminUid,
                    lastUpdatedAtMillis = now
                )
                _uiState.update {
                    it.copy(
                        remoteUiConfig = normalized,
                        statusBannerMessage = customSuccessMessage
                            ?: "✅ रिमोट ऐप सेटिंग्स Firestore ('admin_config/remote_ui') में सहेजी गईं!"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = "❌ रिमोट ऐप सेटिंग्स सहेजने में त्रुटि: ${err.message}")
                }
            }
        }
    }

    fun toggleRemoteUiFlag(flagKey: String, enabled: Boolean) {
        val cur = _uiState.value.remoteUiConfig
        val updated = when (flagKey) {
            "reelsEnabled" -> cur.copy(reelsEnabled = enabled)
            "storiesEnabled" -> cur.copy(storiesEnabled = enabled)
            "postsEnabled" -> cur.copy(postsEnabled = enabled)
            "chatEnabled" -> cur.copy(chatEnabled = enabled)
            "callsEnabled" -> cur.copy(callsEnabled = enabled)
            "matrimonyEnabled" -> cur.copy(matrimonyEnabled = enabled)
            "jobsEnabled" -> cur.copy(jobsEnabled = enabled)
            "bloodDonorEnabled" -> cur.copy(bloodDonorEnabled = enabled)
            "blueTickEnabled" -> cur.copy(blueTickEnabled = enabled)
            "maintenanceEnabled" -> cur.copy(maintenanceEnabled = enabled)
            else -> cur
        }
        saveRemoteUiConfig(updated)
    }

    fun upsertRemoteCustomSection(section: CustomRemoteSection) {
        val cur = _uiState.value.remoteUiConfig
        val existingIdx = cur.customSections.indexOfFirst { it.id == section.id }
        val updatedList = if (existingIdx >= 0) {
            cur.customSections.toMutableList().apply {
                this[existingIdx] = section
            }
        } else {
            cur.customSections + section.copy(order = cur.customSections.size)
        }
        saveRemoteUiConfig(
            cur.copy(customSections = updatedList.sortedBy { it.order }.mapIndexed { idx, s -> s.copy(order = idx) }),
            customSuccessMessage = "✅ कस्टम सेक्शन \"${section.title}\" सहेजा गया!"
        )
    }

    fun deleteRemoteCustomSection(sectionId: String) {
        val cur = _uiState.value.remoteUiConfig
        val updatedList = cur.customSections
            .filterNot { it.id == sectionId }
            .sortedBy { it.order }
            .mapIndexed { idx, s -> s.copy(order = idx) }
        saveRemoteUiConfig(
            cur.copy(customSections = updatedList),
            customSuccessMessage = "🗑️ कस्टम सेक्शन हटाया गया।"
        )
    }

    fun moveRemoteCustomSection(sectionId: String, moveUp: Boolean) {
        val cur = _uiState.value.remoteUiConfig
        val sorted = cur.customSections.sortedBy { it.order }.toMutableList()
        val idx = sorted.indexOfFirst { it.id == sectionId }
        if (idx < 0) return
        val targetIdx = if (moveUp) idx - 1 else idx + 1
        if (targetIdx !in sorted.indices) return
        val item = sorted.removeAt(idx)
        sorted.add(targetIdx, item)
        val reindexed = sorted.mapIndexed { i, s -> s.copy(order = i) }
        saveRemoteUiConfig(cur.copy(customSections = reindexed))
    }

    // =========================================================================
    // APP HEALTH & REVENUE ANALYTICS (Super Admin Dashboard)
    // =========================================================================
    fun refreshAppHealthRevenueAnalytics() {
        val repo = firebaseRepo ?: appContextRef?.let { runCatching { ensureRepo(it) }.getOrNull() } ?: run {
            _uiState.update {
                it.copy(
                    isLoadingAnalytics = false,
                    analyticsErrorMessage = "सर्वर से संपर्क नहीं हो सका।"
                )
            }
            return
        }
        if (_uiState.value.isLoadingAnalytics) return
        _uiState.update { it.copy(isLoadingAnalytics = true, analyticsErrorMessage = null) }

        viewModelScope.launch {
            val stateNow = _uiState.value
            val result = repo.fetchAppHealthRevenueSnapshot(
                fallbackUsersCount = stateNow.allMembers.size.toLong(),
                fallbackActiveSubscribersCount = stateNow.activeBlueTickMemberUids.size.toLong(),
                fallbackMembers = stateNow.allMembers,
                fallbackPlans = stateNow.blueTickPlans
            )
            result.onSuccess { snapshot ->
                _uiState.update {
                    it.copy(
                        analyticsSnapshot = snapshot,
                        isLoadingAnalytics = false,
                        analyticsErrorMessage = snapshot.partialWarning
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoadingAnalytics = false,
                        analyticsErrorMessage = "एनालिटिक्स लोड करने में त्रुटि: ${err.message ?: "नेटवर्क समस्या"}"
                    )
                }
            }
        }
    }

    private var todayAnalyticsObserverJob: Job? = null

    fun startLiveTodayAnalyticsObserver() {
        val repo = firebaseRepo ?: appContextRef?.let { runCatching { ensureRepo(it) }.getOrNull() } ?: return
        todayAnalyticsObserverJob?.cancel()
        todayAnalyticsObserverJob = viewModelScope.launch {
            repo.observeTodayDailyAnalytics().collect { todayEntry ->
                if (todayEntry == null) return@collect
                _uiState.update { state ->
                    val snap = state.analyticsSnapshot
                    val others = snap.dailyTrend.filterNot { it.dateKey == todayEntry.dateKey }
                    val updatedTrend = (listOf(todayEntry) + others).sortedByDescending { it.dateKey }.take(7)
                    val previousToday = snap.dailyTrend.firstOrNull { it.dateKey == todayEntry.dateKey }
                    val bannerDelta = todayEntry.bannerImpressions - (previousToday?.bannerImpressions ?: 0L)
                    val interstitialDelta = todayEntry.interstitialImpressions - (previousToday?.interstitialImpressions ?: 0L)
                    val nativeDelta = todayEntry.nativeImpressions - (previousToday?.nativeImpressions ?: 0L)
                    state.copy(
                        analyticsSnapshot = snap.copy(
                            bannerImpressions = (snap.bannerImpressions + bannerDelta).coerceAtLeast(todayEntry.bannerImpressions),
                            interstitialImpressions = (snap.interstitialImpressions + interstitialDelta).coerceAtLeast(todayEntry.interstitialImpressions),
                            nativeImpressions = (snap.nativeImpressions + nativeDelta).coerceAtLeast(todayEntry.nativeImpressions),
                            dailyTrend = updatedTrend,
                            lastRefreshedAtMillis = System.currentTimeMillis()
                        )
                    )
                }
            }
        }
    }

    fun stopLiveTodayAnalyticsObserver() {
        todayAnalyticsObserverJob?.cancel()
        todayAnalyticsObserverJob = null
    }

    fun saveAnalyticsManualRecord(
        record: AnalyticsManualRecord,
        onResult: ((Result<Unit>) -> Unit)? = null
    ) {
        val repo = firebaseRepo ?: appContextRef?.let { runCatching { ensureRepo(it) }.getOrNull() } ?: run {
            onResult?.invoke(Result.failure(IllegalStateException("सर्वर से कनेक्शन उपलब्ध नहीं है।")))
            return
        }
        val adminUid = currentAdminOrSuperUid()
        viewModelScope.launch {
            val result = repo.saveAnalyticsManualRecord(record, adminUid)
            result.onSuccess {
                _uiState.update { state ->
                    state.copy(
                        analyticsSnapshot = state.analyticsSnapshot.copy(
                            manualRecord = record.copy(lastUpdatedAtMillis = System.currentTimeMillis())
                        ),
                        statusBannerMessage = "✅ सेटिंग्स सफलतापूर्वक सेव हो गईं!"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = "❌ रिकॉर्ड सहेजने में त्रुटि: ${err.message}")
                }
            }
            onResult?.invoke(result)
        }
    }

    // =========================================================================
    // DYNAMIC MODULES / SERVER-DRIVEN OPTION BUILDER ACTIONS
    // =========================================================================
    fun openDynamicModule(module: DynamicModule?) {
        _uiState.update {
            it.copy(
                activeDynamicModule = module,
                dynamicFormStatusMessage = null
            )
        }
    }

    fun clearDynamicFormStatus() {
        _uiState.update { it.copy(dynamicFormStatusMessage = null) }
    }

    fun refreshAllDynamicModulesForAdmin() {
        val repo = firebaseRepo ?: appContextRef?.let { runCatching { ensureRepo(it) }.getOrNull() } ?: return
        viewModelScope.launch {
            repo.fetchAllDynamicModulesForAdmin().onSuccess { list ->
                _uiState.update { it.copy(adminAllDynamicModules = list) }
            }.onFailure { err ->
                Log.w("SamajViewModel", "fetchAllDynamicModulesForAdmin warning: ${err.message}")
            }
        }
    }

    fun upsertDynamicModule(module: DynamicModule, isNew: Boolean = false) {
        val repo = firebaseRepo ?: appContextRef?.let { runCatching { ensureRepo(it) }.getOrNull() } ?: return
        viewModelScope.launch {
            repo.upsertDynamicModule(module, isNew = isNew).onSuccess { saved ->
                _uiState.update { state ->
                    val allList = (state.adminAllDynamicModules.filterNot { it.id == saved.id } + saved)
                        .sortedBy { it.order }
                    val visList = allList.filter { it.isVisible }
                    state.copy(
                        adminAllDynamicModules = allList,
                        dynamicModules = visList,
                        statusBannerMessage = "✅ ऑप्शन \"${saved.title}\" लाइव प्रकाशित हो गया!"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = "❌ ऑप्शन सहेजने में त्रुटि: ${err.message}")
                }
            }
        }
    }

    fun toggleDynamicModuleVisibility(moduleId: String, isVisible: Boolean) {
        val repo = firebaseRepo ?: appContextRef?.let { runCatching { ensureRepo(it) }.getOrNull() } ?: return
        viewModelScope.launch {
            repo.setDynamicModuleVisibility(moduleId, isVisible).onSuccess {
                _uiState.update { state ->
                    val allList = state.adminAllDynamicModules.map {
                        if (it.id == moduleId) it.copy(isVisible = isVisible) else it
                    }
                    state.copy(
                        adminAllDynamicModules = allList,
                        dynamicModules = allList.filter { it.isVisible }.sortedBy { it.order },
                        statusBannerMessage = if (isVisible) "✅ ऑप्शन यूज़र्स के लिए दिखाया गया।" else "🙈 ऑप्शन यूज़र्स से छुपाया गया।"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = "❌ स्थिति अपडेट विफल: ${err.message}")
                }
            }
        }
    }

    fun deleteDynamicModule(moduleId: String) {
        val repo = firebaseRepo ?: appContextRef?.let { runCatching { ensureRepo(it) }.getOrNull() } ?: return
        viewModelScope.launch {
            repo.deleteDynamicModule(moduleId).onSuccess {
                _uiState.update { state ->
                    val allList = state.adminAllDynamicModules.filterNot { it.id == moduleId }
                    state.copy(
                        adminAllDynamicModules = allList,
                        dynamicModules = allList.filter { it.isVisible }.sortedBy { it.order },
                        activeDynamicModule = if (state.activeDynamicModule?.id == moduleId) null else state.activeDynamicModule,
                        statusBannerMessage = "🗑️ ऑप्शन हटाया गया।"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = "❌ हटाने में त्रुटि: ${err.message}")
                }
            }
        }
    }

    fun submitDynamicModuleForm(moduleId: String, values: Map<String, String>) {
        if (_uiState.value.isSubmittingDynamicForm) return
        val repo = firebaseRepo ?: appContextRef?.let { runCatching { ensureRepo(it) }.getOrNull() } ?: run {
            _uiState.update { it.copy(dynamicFormStatusMessage = "❌ सर्वर उपलब्ध नहीं है। कृपया इंटरनेट जांचें।") }
            return
        }
        val state = _uiState.value
        val uid = state.firebaseAuthUid.orEmpty()
            .ifBlank { runCatching { Firebase.auth.currentUser?.uid }.getOrNull().orEmpty() }
        if (uid.isBlank()) {
            _uiState.update { it.copy(dynamicFormStatusMessage = "कृपया फ़ॉर्म जमा करने के लिए साइन-इन करें।") }
            return
        }
        _uiState.update { it.copy(isSubmittingDynamicForm = true, dynamicFormStatusMessage = null) }
        viewModelScope.launch {
            repo.submitDynamicModuleForm(
                moduleId = moduleId,
                userId = uid,
                userName = state.currentUser.fullName.ifBlank { "समाज सदस्य" },
                userPhone = state.currentUser.publicPhoneIfAllowed,
                values = values
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        isSubmittingDynamicForm = false,
                        dynamicFormStatusMessage = "SUCCESS: आपका फ़ॉर्म सफलतापूर्वक जमा हो गया है! धन्यवाद 🙏"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSubmittingDynamicForm = false,
                        dynamicFormStatusMessage = "❌ जमा करने में त्रुटि: ${err.message ?: "कृपया पुनः प्रयास करें।"}"
                    )
                }
            }
        }
    }

    fun loadDynamicModuleSubmissions(module: DynamicModule) {
        val repo = firebaseRepo ?: appContextRef?.let { runCatching { ensureRepo(it) }.getOrNull() } ?: return
        _uiState.update {
            it.copy(
                showDynamicSubmissionsDialog = true,
                isLoadingDynamicSubmissions = true,
                dynamicSubmissionsError = null,
                dynamicSubmissionsModuleTitle = module.title,
                dynamicModuleSubmissions = emptyList()
            )
        }
        viewModelScope.launch {
            repo.fetchDynamicModuleSubmissions(module.id).onSuccess { entries ->
                _uiState.update {
                    it.copy(
                        isLoadingDynamicSubmissions = false,
                        dynamicModuleSubmissions = entries
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoadingDynamicSubmissions = false,
                        dynamicSubmissionsError = "एंट्रीज़ लोड करने में त्रुटि: ${err.message}"
                    )
                }
            }
        }
    }

    fun dismissDynamicSubmissionsDialog() {
        _uiState.update { it.copy(showDynamicSubmissionsDialog = false) }
    }
}



