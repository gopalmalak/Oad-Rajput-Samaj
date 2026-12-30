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
import com.example.data.CreatorMetricsListenerHandles
import com.example.data.CreatorMetricsRepository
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
import com.example.model.ReferralConfig
import com.example.model.ReferralMemberRecord
import com.example.model.ReferralPayoutRequest
import com.example.model.ReferralSettings
import com.example.model.SamajLocalization
import com.example.model.formatMetricCount
import com.example.model.formatWatchTimeLabel
import com.example.model.formatWholeOrDecimalInr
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
import com.example.model.UserPresenceEntry
import com.example.model.UserPresenceLiveBridge
import com.example.model.WorkType
import com.example.model.isUserTrulyOnline
import com.example.model.YugaHistoryRecord
import android.os.Bundle
import com.example.SamajApplication
import com.example.data.AdminPrivilegeCheckResult
import com.example.data.FirebaseSamajRepository
import com.example.data.FirestorePaginationHelper
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.example.notifications.SamajNotificationHelper
import com.google.firebase.messaging.FirebaseMessaging
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import androidx.lifecycle.viewModelScope
import com.example.model.BrandCollabOffer
import com.example.model.CreatorDashboardBridgeState
import com.example.model.CreatorDashboardLiveBridge
import com.example.model.CreatorMetrics
import com.example.model.CreatorMonetizationConfig
import com.example.model.MonetizationApplication
import com.example.model.MonetizationConfig
import com.example.model.MonetizationStatus
import com.example.model.PayoutRequest
import com.example.model.PayoutRequestStatus
import com.example.model.ProfessionalIdentityBridgeData
import com.example.model.ProfessionalIdentityState
import com.example.model.ProfessionalPageHelper
import com.example.model.ProfessionalPageProfile
import com.example.model.OFFICIAL_APP_CATEGORY_TAG
import com.example.model.OFFICIAL_APP_DESIGNATION_PINNED
import com.example.model.OFFICIAL_APP_DESIGNATION_UNPINNED
import com.example.model.OFFICIAL_APP_DISPLAY_NAME
import com.example.model.OFFICIAL_APP_DOC_ID
import com.example.model.OFFICIAL_APP_USERNAME
import com.example.model.OfficialAnnouncementMeta
import com.example.model.OfficialAnnouncementNotification
import com.example.model.OfficialAppBridgeState
import com.example.model.OfficialAppHelper
import com.example.model.OfficialAppLiveBridge
import com.example.model.OfficialAppProfileConfig
import com.example.model.FlagSecureLiveBridge
import com.example.model.ProPageChatMessage
import com.example.model.ProPageChatThread
import com.example.model.ProPageDmBridgeState
import com.example.model.ProPageDmLiveBridge
import com.example.model.ProPageFriendRequest
import com.example.model.ProPageRequestStatus
import com.example.model.UserPrivacyVerificationRecord
import com.example.model.SuspendedUserAppealRecord
import com.example.model.DeletedAccountRecoveryRecord
import com.example.model.formatCompactViewsLabel
import com.example.model.formatInrAmount
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import com.example.model.AccountDeletionUiState
import com.example.model.AdMobUiState
import com.example.model.AdminConfigState
import com.example.model.AdminControlState
import com.example.model.AdminModulesState
import com.example.model.AppLoadingState
import com.example.model.AppVersionControlConfig as SamajAppVersionControlConfig
import com.example.model.AuthOnboardingState
import com.example.model.AuthProfileState
import com.example.model.BloodEventIdState
import com.example.model.BlueTickUiState
import com.example.model.ChatCallState
import com.example.model.DirectoryState
import com.example.model.DonationStayEmergencyState
import com.example.model.FeedContentState
import com.example.model.HistoryAndBlueTickState
import com.example.model.HistoryReaderState
import com.example.model.MatrimonyJobState

enum class MainTab(val hindiTitle: String, val englishSub: String) {
    HOME_HISTORY("गृह • सोशल फ़ीड व सेवा केंद्र", "Social Feed, Services & History"),
    REELS("रील्स (Reels)", "Vertical Reels Player"),
    DIRECTORY("समाज डायरेक्टरी", "Directory & Stats"),
    SECURE_CHAT("सुरक्षित चैट", "Secret Chat & Groups"),
    PROFILE_BIODATA("प्रोफाइल व बायो-डाटा", "Profile & Bio-Data")
}

typealias CreatorMonetizationState = com.example.model.CreatorMonetizationState
typealias ReferralEarnState = com.example.model.ReferralEarnState

data class SamajUiState(
    val auth: AuthProfileState = AuthProfileState(),
    val onboarding: AuthOnboardingState = AuthOnboardingState(),
    val loading: AppLoadingState = AppLoadingState(),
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
    val adminControl: AdminControlState = AdminControlState(
        verifiedSuperAdminUid = SamajViewModel.AUTHORIZED_SUPER_ADMIN_UID
    ),
    val adminConfig: AdminConfigState = AdminConfigState(
        versionControlConfig = SamajAppVersionControlConfig(
            currentClientVersionCode = BuildConfig.VERSION_CODE,
            minimumSupportedVersionCode = 1,
            latestPlayStoreVersionName = BuildConfig.VERSION_NAME,
            isForceUpdateActive = false
        ),
        simulatedClientVersionCode = BuildConfig.VERSION_CODE
    ),
    val adminModules: AdminModulesState = AdminModulesState(),
    val adMobMedia: AdMobUiState = AdMobUiState(),
    val feedContent: FeedContentState = FeedContentState(),
    val directory: DirectoryState = DirectoryState(),
    val chat: ChatCallState = ChatCallState(),
    val servicesA: MatrimonyJobState = MatrimonyJobState(),
    val servicesB: BloodEventIdState = BloodEventIdState(),
    val servicesC: DonationStayEmergencyState = DonationStayEmergencyState(),
    val monetization: CreatorMonetizationState = CreatorMonetizationState(),
    val referral: ReferralEarnState = ReferralEarnState(),
    val historyAndBlueTick: HistoryAndBlueTickState = HistoryAndBlueTickState(),
    val accountDeletion: AccountDeletionUiState = AccountDeletionUiState(),
    val loginError: String? = null,
    val loginStatusToastHindi: String? = null,
    val adminEmailAuthError: String? = null,
    val statusBannerMessage: String? = null,
    val selectedMemberBioModal: SamajMember? = null,
    val activeChapterDialog: HistoryChapter? = null
) {
    // --- Delegating read-only getters: auth ---
    val isShowingLoginScreen: Boolean get() = auth.isShowingLoginScreen
    val loginPhoneInput: String get() = auth.loginPhoneInput
    val loginOtpInput: String get() = auth.loginOtpInput
    val isOtpStep: Boolean get() = auth.isOtpStep
    val isSendingOtp: Boolean get() = auth.isSendingOtp
    val isVerifyingOtp: Boolean get() = auth.isVerifyingOtp
    val otpResendRemainingSeconds: Int get() = auth.otpResendRemainingSeconds
    val lastOtpSentPhone: String get() = auth.lastOtpSentPhone
    val firebaseVerificationId: String? get() = auth.firebaseVerificationId
    val firebaseAuthUid: String? get() = auth.firebaseAuthUid
    val firebaseAuthPhoneOrEmail: String? get() = auth.firebaseAuthPhoneOrEmail
    val isCurrentAuthPhoneVerified: Boolean get() = auth.isCurrentAuthPhoneVerified

    // --- Delegating read-only getters: onboarding ---
    val showKeystoreFingerprintDialog: Boolean get() = onboarding.showKeystoreFingerprintDialog
    val isAdminLoginModeOnOtpScreen: Boolean get() = onboarding.isAdminLoginModeOnOtpScreen
    val showAdminEmailLoginDialog: Boolean get() = onboarding.showAdminEmailLoginDialog
    val adminLoginEmailInput: String get() = onboarding.adminLoginEmailInput
    val adminLoginPasswordInput: String get() = onboarding.adminLoginPasswordInput
    val isAuthenticatingAdminEmail: Boolean get() = onboarding.isAuthenticatingAdminEmail
    val showPostLoginBioDataModal: Boolean get() = onboarding.showPostLoginBioDataModal
    val hasJustCompletedOtpLogin: Boolean get() = onboarding.hasJustCompletedOtpLogin
    val bioDataValidationError: String? get() = onboarding.bioDataValidationError
    val isFetchingUserProfileAfterAuth: Boolean get() = onboarding.isFetchingUserProfileAfterAuth
    val userProfileFetchFailed: Boolean get() = onboarding.userProfileFetchFailed
    val userProfileFetchErrorHindi: String? get() = onboarding.userProfileFetchErrorHindi
    val isMandatoryBioDataGateActive: Boolean get() = onboarding.isMandatoryBioDataGateActive
    val isSavingBioData: Boolean get() = onboarding.isSavingBioData

    // --- Delegating read-only getters: loading & shell ---
    val isLoadingFeed: Boolean get() = loading.isLoadingFeed
    val isLoadingDirectory: Boolean get() = loading.isLoadingDirectory
    val isLoadingEvents: Boolean get() = loading.isLoadingEvents
    val isLoadingProfile: Boolean get() = loading.isLoadingProfile
    val isLoadingAdmin: Boolean get() = loading.isLoadingAdmin
    val isRefreshing: Boolean get() = loading.isRefreshing
    val firestoreErrorMessage: String? get() = loading.firestoreErrorMessage
    val selectedProfileTab: Int get() = loading.selectedProfileTab
    val isEditingProfile: Boolean get() = loading.isEditingProfile
    val showReferralSheet: Boolean get() = loading.showReferralSheet
    val selectedLanguage: AppLanguage get() = loading.selectedLanguage
    val showSettingsScreen: Boolean get() = loading.showSettingsScreen

    // --- Delegating read-only getters: adminControl ---
    val isAdminLoggedIn: Boolean get() = adminControl.isAdminLoggedIn
    val isShowingAdminDashboard: Boolean get() = adminControl.isShowingAdminDashboard
    val adminRole: AdminRole get() = adminControl.adminRole
    val adminState: String get() = adminControl.adminState
    val adminDistrict: String get() = adminControl.adminDistrict
    val selectedAdminTab: Int get() = adminControl.selectedAdminTab
    val selectedEnterpriseSectionFilter: Int get() = adminControl.selectedEnterpriseSectionFilter
    val verifiedSuperAdminUid: String get() = adminControl.verifiedSuperAdminUid
    val subAdminCoordinators: List<SubAdminCoordinatorRecord> get() = adminControl.subAdminCoordinators
    val ugcModerationQueue: List<UgcModerationQueueItem> get() = adminControl.ugcModerationQueue
    val broadcastHistory: List<CommunityBroadcastRecord> get() = adminControl.broadcastHistory
    val exportedReportsLog: List<AdminDataExportReport> get() = adminControl.exportedReportsLog
    val activeExportPreviewReport: AdminDataExportReport? get() = adminControl.activeExportPreviewReport
    val blockedMemberIds: Set<String> get() = adminControl.blockedMemberIds
    val blockedAuthorNames: Set<String> get() = adminControl.blockedAuthorNames

    // --- Delegating read-only getters: adminConfig ---
    val homeDynamicBanners: List<HomeDynamicNoticeBanner> get() = adminConfig.homeDynamicBanners
    val trustBankConfig: TrustBankAccountConfig get() = adminConfig.trustBankConfig
    val invalidatedReceiptNumbers: Set<String> get() = adminConfig.invalidatedReceiptNumbers
    val kundaliMilanConfig: KundaliMilanConfig get() = adminConfig.kundaliMilanConfig
    val ugcAbuseReports: List<String> get() = adminConfig.ugcAbuseReports
    val adminPromptPreview: AdminPromptPreviewConfig get() = adminConfig.adminPromptPreview
    val maintenanceConfig: AppMaintenanceConfig get() = adminConfig.maintenanceConfig
    val versionControlConfig: AppVersionControlConfig get() = adminConfig.versionControlConfig
    val simulatedClientVersionCode: Int get() = adminConfig.simulatedClientVersionCode
    val adminUsersByUid: Map<String, SamajMember> get() = adminConfig.adminUsersByUid
    val communityExpenses: List<CommunityExpenseRecord> get() = adminConfig.communityExpenses
    val auditLogs: List<AdminAuditLogEntry> get() = adminConfig.auditLogs
    val appErrorLogs: List<AppErrorLogEntry> get() = adminConfig.appErrorLogs
    val appControlConfig: AppRemoteControlConfig get() = adminConfig.appControlConfig
    val remoteUiConfig: RemoteUiConfig get() = adminConfig.remoteUiConfig

    // --- Delegating read-only getters: adminModules ---
    val dynamicModules: List<DynamicModule> get() = adminModules.dynamicModules
    val adminAllDynamicModules: List<DynamicModule> get() = adminModules.adminAllDynamicModules
    val activeDynamicModule: DynamicModule? get() = adminModules.activeDynamicModule
    val isSubmittingDynamicForm: Boolean get() = adminModules.isSubmittingDynamicForm
    val dynamicFormStatusMessage: String? get() = adminModules.dynamicFormStatusMessage
    val dynamicModuleSubmissions: List<DynamicModuleSubmission> get() = adminModules.dynamicModuleSubmissions
    val isLoadingDynamicSubmissions: Boolean get() = adminModules.isLoadingDynamicSubmissions
    val dynamicSubmissionsError: String? get() = adminModules.dynamicSubmissionsError
    val dynamicSubmissionsModuleTitle: String get() = adminModules.dynamicSubmissionsModuleTitle
    val showDynamicSubmissionsDialog: Boolean get() = adminModules.showDynamicSubmissionsDialog
    val analyticsSnapshot: AppHealthRevenueSnapshot get() = adminModules.analyticsSnapshot
    val isLoadingAnalytics: Boolean get() = adminModules.isLoadingAnalytics
    val analyticsErrorMessage: String? get() = adminModules.analyticsErrorMessage
    val toxicWordFilterConfig: ToxicWordFilterConfig get() = adminModules.toxicWordFilterConfig
    val stateDemographics: List<StateDemographicMetric> get() = adminModules.stateDemographics

    // --- Delegating read-only getters: adMobMedia ---
    val adControlConfig: RemoteAdControlConfig get() = adMobMedia.adControlConfig
    val popupBannerConfig: AppOpenPopupBannerConfig get() = adMobMedia.popupBannerConfig
    val hasDismissedPopupBannerInSession: Boolean get() = adMobMedia.hasDismissedPopupBannerInSession
    val isUploadingPopupBanner: Boolean get() = adMobMedia.isUploadingPopupBanner
    val popupBannerUploadProgress: Float get() = adMobMedia.popupBannerUploadProgress
    val popupBannerUploadError: String? get() = adMobMedia.popupBannerUploadError
    val isUploadingReel: Boolean get() = adMobMedia.isUploadingReel
    val reelUploadProgress: Float get() = adMobMedia.reelUploadProgress
    val reelUploadError: String? get() = adMobMedia.reelUploadError
    val reelUploadStatusLabel: String get() = adMobMedia.reelUploadStatusLabel
    val pendingRetryCount: Int get() = adMobMedia.pendingRetryCount
    val backgroundReelQueue: List<com.example.data.PendingReelUploadItem> get() = adMobMedia.backgroundReelQueue
    val isUploadingChatMedia: Boolean get() = adMobMedia.isUploadingChatMedia

    // --- Delegating read-only getters: feedContent ---
    val homeFeedMode: Int get() = feedContent.homeFeedMode
    val stories: List<SocialStory> get() = feedContent.stories
    val posts: List<SocialPost> get() = feedContent.posts
    val reels: List<SocialReel> get() = feedContent.reels
    val brokenReels: List<SocialReel> get() = feedContent.brokenReels
    val followedAuthorIds: Set<String> get() = feedContent.followedAuthorIds
    val isFollowingProfileSelfDemo: Boolean get() = feedContent.isFollowingProfileSelfDemo
    val savedPostIds: Set<String> get() = feedContent.savedPostIds
    val baseFollowersCount: Int get() = feedContent.baseFollowersCount
    val baseFollowingCount: Int get() = feedContent.baseFollowingCount
    val focusedPostId: String? get() = feedContent.focusedPostId
    val focusedReelId: String? get() = feedContent.focusedReelId
    val isLoadingMorePosts: Boolean get() = feedContent.isLoadingMorePosts
    val hasMorePosts: Boolean get() = feedContent.hasMorePosts
    val customHistoryChapters: List<HistoryChapter> get() = feedContent.customHistoryChapters
    val customLineageKings: List<SuryavanshKingNode> get() = feedContent.customLineageKings
    val officialMetaByPostId: Map<String, OfficialAnnouncementMeta> get() = feedContent.officialMetaByPostId
    val officialMetaByReelId: Map<String, OfficialAnnouncementMeta> get() = feedContent.officialMetaByReelId
    val officialAppProfile: OfficialAppProfileConfig get() = adminControl.officialAppProfile
    val officialNotifications: List<OfficialAnnouncementNotification> get() = adminControl.officialNotifications
    val isLoadingOfficialAppDashboard: Boolean get() = adminControl.isLoadingOfficialAppDashboard
    val officialAppDashboardLoadError: String? get() = adminControl.officialAppDashboardLoadError
    val isPublishingOfficialAnnouncement: Boolean get() = adminControl.isPublishingOfficialAnnouncement
    val officialAnnouncementStatusMessage: String? get() = adminControl.officialAnnouncementStatusMessage
    val officialAnnouncementErrorMessage: String? get() = adminControl.officialAnnouncementErrorMessage
    val isShowingOfficialAppPublicPage: Boolean get() = adminControl.isShowingOfficialAppPublicPage

    // --- Delegating read-only getters: historyReader ---
    val selectedHistorySection: Int get() = historyAndBlueTick.selectedHistorySection
    val lineageSearchQuery: String get() = historyAndBlueTick.lineageSearchQuery
    val selectedLineageEra: LineageEraPart? get() = historyAndBlueTick.selectedLineageEra
    val expandedLineageEras: Set<LineageEraPart> get() = historyAndBlueTick.expandedLineageEras
    val readerFontScale: Float get() = historyAndBlueTick.readerFontScale

    // --- Delegating read-only getters: directory ---
    val allMembers: List<SamajMember> get() = directory.allMembers
    val filterAreaType: AreaType? get() = directory.filterAreaType
    val filterState: String? get() = directory.filterState
    val filterDistrict: String? get() = directory.filterDistrict
    val filterTehsilOrCity: String? get() = directory.filterTehsilOrCity
    val filterVillage: String? get() = directory.filterVillage
    val searchQuery: String get() = directory.searchQuery
    val isLoadingMoreDirectory: Boolean get() = directory.isLoadingMoreDirectory
    val hasMoreDirectory: Boolean get() = directory.hasMoreDirectory
    val precomputedFilteredMembers: List<SamajMember>? get() = directory.precomputedFilteredMembers

    // --- Delegating read-only getters: chat ---
    val chatRooms: List<ChatRoom> get() = chat.chatRooms
    val selectedChatSubTab: Int get() = chat.selectedChatSubTab
    val activeChatRoomId: String? get() = chat.activeChatRoomId
    val activeCallSession: CallSession? get() = chat.activeCallSession
    val incomingCallSession: CallSession? get() = chat.incomingCallSession
    val liveGroupCallsByRoomId: Map<String, CallSession> get() = chat.liveGroupCallsByRoomId
    val activeCallSignals: List<CallSignalMessage> get() = chat.activeCallSignals
    val wsSnapshot: WebSocketUiSnapshot get() = chat.wsSnapshot
    val proPageRequests: List<ProPageFriendRequest> get() = chat.proPageRequests
    val proPageChats: List<ProPageChatThread> get() = chat.proPageChats
    val activeProChatId: String? get() = chat.activeProChatId
    val activeProChatMessages: List<ProPageChatMessage> get() = chat.activeProChatMessages
    val isShowingProDmInbox: Boolean get() = chat.isShowingProDmInbox
    val isUploadingProChatMedia: Boolean get() = chat.isUploadingProChatMedia
    val proChatUploadProgress: Float get() = chat.proChatUploadProgress
    val proChatStatusMessage: String? get() = chat.proChatStatusMessage
    val proChatErrorMessage: String? get() = chat.proChatErrorMessage
    val pageGenderByHandle: Map<String, String> get() = chat.pageGenderByHandle
    val pageVerifiedByHandle: Map<String, Boolean> get() = chat.pageVerifiedByHandle
    val currentUserSamajVerified: Boolean get() = adminControl.currentUserSamajVerified
    val currentUserGenderVerified: Boolean get() = adminControl.currentUserGenderVerified
    val currentUserFemalePrivacyBlocked: Boolean get() = adminControl.currentUserFemalePrivacyBlocked
    val currentUserDeviceSpoofFlagged: Boolean get() = adminControl.currentUserDeviceSpoofFlagged
    val currentUserDeviceSpoofReason: String get() = adminControl.currentUserDeviceSpoofReason
    val privacyVerificationQueue: List<UserPrivacyVerificationRecord> get() = adminControl.privacyVerificationQueue
    val accountStatus: String get() = auth.accountStatus
    val isCurrentUserSuspended: Boolean get() = auth.isSuspended
    val isCurrentUserDeletedAccount: Boolean get() = auth.isDeletedAccount
    val currentUserSuspensionReason: String get() = auth.suspensionReason
    val currentUserSuspendedAt: Long get() = auth.suspendedAt
    val currentUserAppealMessage: String get() = auth.appealMessage
    val currentUserAppealStatus: String get() = auth.appealStatus
    val currentUserAppealSentAt: Long get() = auth.appealSentAt
    val isSubmittingAppeal: Boolean get() = auth.isSubmittingAppeal
    val appealStatusNotice: String? get() = auth.appealStatusNotice
    val suspendedUsersAndAppeals: List<SuspendedUserAppealRecord> get() = adminControl.suspendedUsersAndAppeals
    val deletedAccountsForRecovery: List<DeletedAccountRecoveryRecord> get() = adminControl.deletedAccountsForRecovery

    // --- Delegating read-only getters: servicesA ---
    val activeServiceModule: SamajServiceModule? get() = servicesA.activeServiceModule
    val matrimonyProfiles: List<MatrimonyProfile> get() = servicesA.matrimonyProfiles
    val matrimonyGenderFilter: MatrimonyGender? get() = servicesA.matrimonyGenderFilter
    val matrimonyMinAge: Int get() = servicesA.matrimonyMinAge
    val matrimonyMaxAge: Int get() = servicesA.matrimonyMaxAge
    val excludeSelfGotra: Boolean get() = servicesA.excludeSelfGotra
    val excludeNanihalGotra: Boolean get() = servicesA.excludeNanihalGotra
    val userSelfGotraForMatrimony: String get() = servicesA.userSelfGotraForMatrimony
    val userNanihalGotraForMatrimony: String get() = servicesA.userNanihalGotraForMatrimony
    val matrimonyManglikFilter: ManglikStatus? get() = servicesA.matrimonyManglikFilter
    val matrimonySearchQuery: String get() = servicesA.matrimonySearchQuery
    val jobsOrBusinessSubTab: Int get() = servicesA.jobsOrBusinessSubTab
    val jobListings: List<SamajJobListing> get() = servicesA.jobListings
    val businessListings: List<SamajBusinessListing> get() = servicesA.businessListings
    val selectedJobCategory: JobCategory? get() = servicesA.selectedJobCategory
    val jobBusinessSearchQuery: String get() = servicesA.jobBusinessSearchQuery

    // --- Delegating read-only getters: servicesB ---
    val bloodDonors: List<BloodDonorRecord> get() = servicesB.bloodDonors
    val bloodSosRequests: List<BloodSosRequest> get() = servicesB.bloodSosRequests
    val currentUserBloodGroup: BloodGroup get() = servicesB.currentUserBloodGroup
    val isCurrentUserActiveDonor: Boolean get() = servicesB.isCurrentUserActiveDonor
    val currentUserAllowBloodCall: Boolean get() = servicesB.currentUserAllowBloodCall
    val bloodFilterGroup: BloodGroup? get() = servicesB.bloodFilterGroup
    val bloodFilterState: String? get() = servicesB.bloodFilterState
    val bloodFilterDistrict: String? get() = servicesB.bloodFilterDistrict
    val bloodFilterTehsil: String? get() = servicesB.bloodFilterTehsil
    val eventsOrCondolenceSubTab: Int get() = servicesB.eventsOrCondolenceSubTab
    val calendarEvents: List<SamajCalendarEvent> get() = servicesB.calendarEvents
    val condolenceNotices: List<CondolenceNotice> get() = servicesB.condolenceNotices
    val mentorProfiles: List<SamajMentorProfile> get() = servicesB.mentorProfiles
    val guidanceResources: List<GuidanceResourceItem> get() = servicesB.guidanceResources
    val digitalIdCardMeta: DigitalSamajIdCardMeta get() = servicesB.digitalIdCardMeta
    val isDigitalIdHorizontal: Boolean get() = servicesB.isDigitalIdHorizontal
    val showDigitalIdModalInProfile: Boolean get() = servicesB.showDigitalIdModalInProfile

    // --- Delegating read-only getters: servicesC ---
    val donationCauses: List<DonationCauseItem> get() = servicesC.donationCauses
    val donationReceipts: List<DigitalDonationReceipt> get() = servicesC.donationReceipts
    val latestGeneratedReceipt: DigitalDonationReceipt? get() = servicesC.latestGeneratedReceipt
    val dharmashalaListings: List<DharmashalaStayListing> get() = servicesC.dharmashalaListings
    val dharmashalaBookings: List<DharmashalaBookingRecord> get() = servicesC.dharmashalaBookings
    val selectedStayCategory: StayFacilityCategory get() = servicesC.selectedStayCategory
    val selectedStayCityFilter: String? get() = servicesC.selectedStayCityFilter
    val legalAdvisors: List<LegalAidAdvisorProfile> get() = servicesC.legalAdvisors
    val selectedLegalCategory: LegalAidCategory? get() = servicesC.selectedLegalCategory
    val panchayatPolls: List<SamajPanchayatPoll> get() = servicesC.panchayatPolls
    val liveUserLocationLatLng: EmergencyLatLng? get() = servicesC.liveUserLocationLatLng
    val nearbyEmergencyHelpers: List<NearbyEmergencyHelper> get() = servicesC.nearbyEmergencyHelpers
    val selectedDistressReasonHindi: String get() = servicesC.selectedDistressReasonHindi
    val incomingEmergencyAlert: IncomingEmergencyAlert? get() = servicesC.incomingEmergencyAlert
    val activeEmergencyTrackingSession: LiveEmergencyTrackingSession? get() = servicesC.activeEmergencyTrackingSession
    val isShowingLiveTrackingFullScreen: Boolean get() = servicesC.isShowingLiveTrackingFullScreen
    val completedEmergencySessionsCount: Int get() = servicesC.completedEmergencySessionsCount

    // --- Delegating read-only getters: blueTick & gender ---
    val blueTickPlans: List<BlueTickPlan> get() = historyAndBlueTick.blueTickPlans
    val showBlueTickSubscriptionDialog: Boolean get() = historyAndBlueTick.showBlueTickSubscriptionDialog
    val isProcessingBlueTickPurchase: Boolean get() = historyAndBlueTick.isProcessingBlueTickPurchase
    val blueTickStatusMessage: String? get() = historyAndBlueTick.blueTickStatusMessage
    val billingSnapshot: BlueTickBillingSnapshot get() = historyAndBlueTick.billingSnapshot
    val myGenderChangeRequests: List<GenderChangeRequest> get() = historyAndBlueTick.myGenderChangeRequests
    val adminGenderChangeRequests: List<GenderChangeRequest> get() = historyAndBlueTick.adminGenderChangeRequests

    // --- Delegating read-only getters: monetization ---
    val creatorTotalReach: Long get() = monetization.creatorTotalReach
    val creatorTotalReelViews: Long get() = monetization.creatorTotalReelViews
    val creatorValidMonetizedViews: Long get() = monetization.creatorValidMonetizedViews
    val creatorTotalWatchTimeSeconds: Long get() = monetization.creatorTotalWatchTimeSeconds
    val creatorMonetizationStatus: MonetizationStatus get() = monetization.creatorMonetizationStatus
    val creatorMonetizationRequestId: String get() = monetization.creatorMonetizationRequestId
    val creatorMonetizationSubmittedAtMillis: Long get() = monetization.creatorMonetizationSubmittedAtMillis
    val creatorWalletBalance: Double get() = monetization.creatorWalletBalance
    val creatorTotalEarnedInr: Double get() = monetization.creatorTotalEarnedInr
    val creatorTotalWithdrawnInr: Double get() = monetization.creatorTotalWithdrawnInr
    val creatorMonetizationConfig: CreatorMonetizationConfig get() = monetization.creatorMonetizationConfig
    val myPayoutRequests: List<PayoutRequest> get() = monetization.myPayoutRequests
    val brandCollabOffers: List<BrandCollabOffer> get() = monetization.brandCollabOffers
    val adminMonetizationRequests: List<MonetizationApplication> get() = monetization.adminMonetizationRequests
    val adminPayoutRequests: List<PayoutRequest> get() = monetization.adminPayoutRequests
    val isSubmittingMonetizationRequest: Boolean get() = monetization.isSubmittingMonetizationRequest
    val isSubmittingPayoutRequest: Boolean get() = monetization.isSubmittingPayoutRequest
    val isPostingBrandCollab: Boolean get() = monetization.isPostingBrandCollab
    val isSavingMonetizationConfig: Boolean get() = monetization.isSavingMonetizationConfig
    val monetizationStatusMessage: String? get() = monetization.monetizationStatusMessage
    val monetizationErrorMessage: String? get() = monetization.monetizationErrorMessage
    val professionalIdentity: ProfessionalIdentityState get() = monetization.professionalIdentity
    val myProfessionalPage: ProfessionalPageProfile? get() = professionalIdentity.myProfessionalPage
    val publishAsProfessionalPage: Boolean get() = professionalIdentity.publishAsProfessionalPage
    val publicProfessionalPages: List<ProfessionalPageProfile> get() = professionalIdentity.publicProfessionalPages
    val followedProfessionalUsernames: Set<String> get() = professionalIdentity.followedProfessionalUsernames

    // --- Delegating read-only getters: referral ---
    val myReferralCode: String get() = referral.myReferralCode
    val referredByCode: String get() = referral.referredByCode
    val referralWalletBalance: Double get() = referral.referralWalletBalance
    val referralTotalEarnedInr: Double get() = referral.referralTotalEarnedInr
    val referralTotalWithdrawnInr: Double get() = referral.referralTotalWithdrawnInr
    val myActiveDates: List<String> get() = referral.myActiveDates
    val myProfileCompletedRewarded: Boolean get() = referral.myProfileCompletedRewarded
    val myActiveDaysRewarded: Boolean get() = referral.myActiveDaysRewarded
    val referralSettings: ReferralSettings get() = referral.referralSettings
    val referredMembers: List<ReferralMemberRecord> get() = referral.referredMembers
    val referralPayoutRequests: List<ReferralPayoutRequest> get() = referral.referralPayoutRequests
    val isSubmittingReferralPayout: Boolean get() = referral.isSubmittingReferralPayout
    val isApplyingReferralCode: Boolean get() = referral.isApplyingReferralCode
    val showPostProfileReferralCodePrompt: Boolean get() = referral.showPostProfileReferralCodePrompt
    val referralStatusMessage: String? get() = referral.referralStatusMessage
    val referralErrorMessage: String? get() = referral.referralErrorMessage
    val todayActiveSeconds: Long get() = referral.todayActiveSeconds
    val todayPaidSeconds: Long get() = referral.todayPaidSeconds
    val myTotalActiveSeconds: Long get() = referral.myTotalActiveSeconds
    val myDailyActiveSecondsMap: Map<String, Long> get() = referral.myDailyActiveSecondsMap
    val timeUsageWalletBalance: Double get() = referral.timeUsageWalletBalance
    val timeUsageTotalEarnedInr: Double get() = referral.timeUsageTotalEarnedInr
    val isForegroundTimerRunning: Boolean get() = referral.isForegroundTimerRunning
    val adminAllReferrals: List<ReferralMemberRecord> get() = referral.adminAllReferrals
    val adminReferralPayoutRequests: List<ReferralPayoutRequest> get() = referral.adminReferralPayoutRequests
    val blockedReferralUids: Set<String> get() = referral.blockedReferralUids
    val isSavingReferralSettings: Boolean get() = referral.isSavingReferralSettings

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
            val tehsilFilter = bloodFilterTehsil
            val matchesTehsil = tehsilFilter == null ||
                donor.tehsil.contains(tehsilFilter, ignoreCase = true) ||
                donor.cityOrVillage.contains(tehsilFilter, ignoreCase = true)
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

    val creatorMetrics: CreatorMetrics
        get() {
            val postViews = currentUserPosts.sumOf { it.viewsCount.toLong().coerceAtLeast(0L) }
            val reelViews = currentUserReels.sumOf { it.viewsCount.toLong().coerceAtLeast(0L) }
            val effectiveReelViews = maxOf(creatorTotalReelViews, reelViews)
            val effectiveReach = maxOf(creatorTotalReach, effectiveReelViews + postViews)
            val effectiveValidViews = creatorValidMonetizedViews.coerceAtLeast(0L)
            val postEngagement = currentUserPosts.sumOf {
                (it.likesCount.coerceAtLeast(0) + it.comments.size + it.sharesCount.coerceAtLeast(0)).toLong()
            }
            val reelEngagement = currentUserReels.sumOf {
                (it.likesCount.coerceAtLeast(0) + it.comments.size + it.sharesCount.coerceAtLeast(0)).toLong()
            }
            val totalEngagement = postEngagement + reelEngagement
            val engagementRate = if (effectiveReach > 0L) {
                ((totalEngagement.toFloat() / effectiveReach.toFloat()) * 100f).coerceIn(0f, 100f)
            } else {
                0f
            }
            val reqFollowers = creatorMonetizationConfig.followersTarget.coerceAtLeast(1)
            val reqViews = creatorMonetizationConfig.validReelViewsTarget.coerceAtLeast(1L)
            val reqWatchSeconds = MonetizationConfig.WATCH_TIME_TARGET_SECONDS
            val effectiveWatchSeconds = creatorTotalWatchTimeSeconds.coerceAtLeast(0L)
            val effectiveFollowers = maxOf(followersCount, myProfessionalPage?.followersCount ?: 0)
            // Followers (1,000) aur Valid Views YA Watch Time target poora hone par monetization unlock hoga
            val isUnlocked = effectiveFollowers >= reqFollowers &&
                (effectiveValidViews >= reqViews || effectiveWatchSeconds >= reqWatchSeconds)
            val resolvedStatus = when (creatorMonetizationStatus) {
                MonetizationStatus.PENDING,
                MonetizationStatus.APPROVED,
                MonetizationStatus.REJECTED -> creatorMonetizationStatus
                else -> if (isUnlocked) MonetizationStatus.ELIGIBLE else MonetizationStatus.LOCKED
            }
            return CreatorMetrics(
                totalReach = effectiveReach,
                totalReelViews = effectiveReelViews,
                validMonetizedViews = effectiveValidViews,
                totalWatchTimeSeconds = effectiveWatchSeconds,
                followersCount = effectiveFollowers,
                engagementCount = totalEngagement,
                engagementRatePercent = engagementRate,
                monetizationStatus = resolvedStatus,
                monetizationRequestId = creatorMonetizationRequestId,
                monetizationSubmittedAtMillis = creatorMonetizationSubmittedAtMillis,
                walletBalance = creatorWalletBalance.coerceAtLeast(0.0),
                totalEarnedInr = creatorTotalEarnedInr.coerceAtLeast(0.0),
                totalWithdrawnInr = creatorTotalWithdrawnInr.coerceAtLeast(0.0),
                payoutPer1000Views = creatorMonetizationConfig.payoutPer1000Views.coerceAtLeast(0.0),
                isGlobalMonetizationEnabled = creatorMonetizationConfig.isGlobalMonetizationEnabled,
                followersTarget = reqFollowers,
                validReelViewsTarget = reqViews,
                watchTimeTargetSeconds = reqWatchSeconds
            )
        }

    val pendingMonetizationRequestsCount: Int
        get() = adminMonetizationRequests.count { it.status.equals("PENDING", ignoreCase = true) }

    val pendingPayoutRequestsCount: Int
        get() = adminPayoutRequests.count { it.resolvedStatus == PayoutRequestStatus.PENDING }

    val effectiveMyReferralCode: String
        get() = myReferralCode.ifBlank {
            val uid = firebaseAuthUid.orEmpty().ifBlank { currentUser.uid }
            if (currentUser.referralCode.isNotBlank() && ReferralConfig.isStandardGeneratedCode(currentUser.referralCode)) {
                currentUser.referralCode.uppercase(Locale.US)
            } else if (uid.isNotBlank()) {
                ReferralConfig.generateUniqueReferralCode(uid)
            } else {
                currentUser.referralCode.ifBlank { "OAD00001" }
            }
        }

    val combinedEarningsWalletBalance: Double
        get() = (referralWalletBalance + timeUsageWalletBalance).coerceAtLeast(0.0)

    val combinedTotalEarnedInr: Double
        get() = (referralTotalEarnedInr + timeUsageTotalEarnedInr).coerceAtLeast(0.0)

    val todayActiveMinutes: Int
        get() = (todayActiveSeconds / 60L).toInt().coerceAtLeast(0)

    val myTotalActiveMinutes: Int
        get() = (myTotalActiveSeconds / 60L).toInt().coerceAtLeast(0)

    val myTenDayActiveMinutes: Int
        get() {
            val todayKey = ReferralConfig.todayCalendarDateKey()
            val windowDays = referralSettings.requiredActiveDays.coerceIn(1, 30)
            val recentKeys = ReferralConfig.recentCalendarDateKeys(windowDays)
            val totalSecs = recentKeys.sumOf { key ->
                val mapVal = myDailyActiveSecondsMap[key] ?: 0L
                if (key == todayKey) maxOf(mapVal, todayActiveSeconds) else mapVal
            }
            return (totalSecs / 60L).toInt().coerceAtLeast(0)
        }

    val todayTimeEarningEstimateInr: Double
        get() {
            val capSeconds = referralSettings.maxPaidMinutesPerDay.coerceAtLeast(1) * 60L
            val billableSeconds = maxOf(todayActiveSeconds, todayPaidSeconds).coerceAtMost(capSeconds)
            return (billableSeconds.toDouble() / 3600.0) * referralSettings.timeEarningRatePerHour.coerceAtLeast(0.0)
        }

    val canWithdrawReferral: Boolean
        get() = combinedEarningsWalletBalance >= referralSettings.minWithdrawalAmount.coerceAtLeast(1.0)

    val referralWithdrawalRemainingInr: Double
        get() = (referralSettings.minWithdrawalAmount - combinedEarningsWalletBalance).coerceAtLeast(0.0)

    val pendingReferralPayoutRequestsCount: Int
        get() = adminReferralPayoutRequests.count { it.resolvedStatus == PayoutRequestStatus.PENDING }

    val totalAdminReferralsCount: Int
        get() = adminAllReferrals.size

    val activeVerifiedReferralsCount: Int
        get() = adminAllReferrals.count {
            it.profileCompleted && !it.isBlocked && it.referredUid !in blockedReferralUids && it.referrerUid !in blockedReferralUids
        }

    val totalAdminReferralActiveMinutes: Int
        get() = adminAllReferrals.sumOf { it.resolvedActiveMinutes }

    val timeQualifiedReferralsCount: Int
        get() {
            val reqDays = referralSettings.requiredActiveDays.coerceAtLeast(1)
            val reqMins = referralSettings.requiredReferralActiveMinutes.coerceAtLeast(1)
            return adminAllReferrals.count {
                it.distinctActiveDaysCount >= reqDays && it.resolvedActiveMinutes >= reqMins && !it.isBlocked
            }
        }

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
            filterAreaType != null -> "क्षेत्र: ${filterAreaType?.hindiLabel}"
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

        const val PENDING_REELS_DIR_NAME = "reel_uploads"
        private const val PENDING_REEL_MAX_AGE_MS = 24L * 60L * 60L * 1000L

        @Volatile
        var pendingLocalVideoFile: java.io.File? = null

        @Volatile
        var pendingOriginalVideoUri: String? = null

        @Volatile
        var pendingReelUploadId: String? = null

        @Volatile
        var pendingReelUploadFileKey: String? = null

        @Volatile
        var globalForegroundHook: ((Boolean) -> Unit)? = null

        fun getPendingReelsDir(context: android.content.Context): java.io.File {
            return java.io.File(context.applicationContext.filesDir, PENDING_REELS_DIR_NAME).apply {
                if (!exists()) mkdirs()
            }
        }

        fun resolveOrCreatePendingReelId(
            context: android.content.Context?,
            uid: String,
            mediaKey: String,
            isOfficial: Boolean = false
        ): String {
            val normalizedKey = mediaKey.trim()
            val expectedPrefix = if (isOfficial) "official_reel_" else "reel_"
            val existingId = pendingReelUploadId?.takeIf { it.startsWith(expectedPrefix) }
            if (existingId != null) {
                val f = pendingLocalVideoFile
                if (f != null && f.exists() && f.length() > 0L) {
                    return existingId
                }
                if (normalizedKey.isNotBlank() && pendingReelUploadFileKey == normalizedKey) {
                    return existingId
                }
            }
            if (context != null && normalizedKey.isNotBlank()) {
                val queuedMatch = runCatching {
                    com.example.data.ReelUploadQueueManager.loadQueue(context).firstOrNull { q ->
                        q.ownerUid == uid &&
                            q.isOfficialAnnouncement == isOfficial &&
                            q.status != com.example.data.ReelUploadStatus.FAILED &&
                            (q.localFilePath == normalizedKey || runCatching {
                                java.io.File(q.localFilePath).canonicalPath == normalizedKey
                            }.getOrDefault(false))
                    }
                }.getOrNull()
                if (queuedMatch != null && queuedMatch.id.startsWith(expectedPrefix)) {
                    pendingReelUploadId = queuedMatch.id
                    pendingReelUploadFileKey = normalizedKey
                    return queuedMatch.id
                }
            }
            val createdId = "${expectedPrefix}${System.currentTimeMillis()}"
            pendingReelUploadId = createdId
            pendingReelUploadFileKey = normalizedKey.ifBlank { createdId }
            return createdId
        }

        fun clearPendingReelSelection(deleteFile: Boolean = false, forceClear: Boolean = false) {
            val f = pendingLocalVideoFile
            // फ़िल्टर स्क्रीन खुलने, बंद होने या स्क्रीन घूमने पर कॉपी फ़ाइल का रास्ता न हटाएँ;
            // केवल यूज़र द्वारा मीडिया हटाने (deleteFile = true) या अपलोड सफल होने (forceClear = true) पर ही साफ़ करें।
            if (!deleteFile && !forceClear && f != null && f.exists() && f.length() > 0L) {
                return
            }
            pendingLocalVideoFile = null
            pendingOriginalVideoUri = null
            pendingReelUploadId = null
            pendingReelUploadFileKey = null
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
    private val localRecentContentViews: ConcurrentHashMap<String, Long> = ConcurrentHashMap()

    @Transient
    private val creatorMetricsHandles = CreatorMetricsListenerHandles()

    @Transient
    private var adminMonetizationRequestsListener: ListenerRegistration? = null

    @Transient
    private var adminPayoutRequestsListener: ListenerRegistration? = null

    @Transient
    private var referralSettingsListener: ListenerRegistration? = null

    @Transient
    private var referredMembersListener: ListenerRegistration? = null

    @Transient
    private var referralPayoutRequestsListener: ListenerRegistration? = null

    @Transient
    private var adminReferralsListener: ListenerRegistration? = null

    @Transient
    private var foregroundTimerJob: Job? = null

    @Transient
    private var unsyncedForegroundSeconds: Long = 0L

    @Transient
    private var lastTimerDateKey: String = ""

    @Transient
    private var isAppInForeground: Boolean = false

    @Transient
    private var adminReferralPayoutsListener: ListenerRegistration? = null

    @Transient
    private var userPresenceListener: ListenerRegistration? = null

    @Transient
    private var presenceHeartbeatJob: Job? = null

    @Volatile
    private var latestPresenceByUid: Map<String, UserPresenceEntry> = emptyMap()

    @Volatile
    private var lastWrittenPresenceOnline: Boolean? = null

    @Volatile
    private var lastWrittenPresenceAtMillis: Long = 0L

    @Transient
    private var officialProfileListener: com.google.firebase.firestore.ListenerRegistration? = null

    @Transient
    private var officialNotificationsListener: com.google.firebase.firestore.ListenerRegistration? = null

    @Transient
    private var officialPostsMetaListener: com.google.firebase.firestore.ListenerRegistration? = null

    @Transient
    private var officialReelsMetaListener: com.google.firebase.firestore.ListenerRegistration? = null

    @Transient
    private var hasInitializedOfficialNotifs: Boolean = false

    @Transient
    private val knownOfficialNotifIds = mutableSetOf<String>()

    @Transient
    private var proRequestsInListener: ListenerRegistration? = null

    @Transient
    private var proRequestsOutListener: ListenerRegistration? = null

    @Transient
    private var proChatsListener: ListenerRegistration? = null

    @Transient
    private var proActiveChatMessagesListener: ListenerRegistration? = null

    @Transient
    private var privacyUsersListener: ListenerRegistration? = null

    @Transient
    private var selfPrivacyStatusListener: ListenerRegistration? = null

    @Transient
    private var suspensionAppealsListener: ListenerRegistration? = null

    @Transient
    private var latestAppealsByUid: Map<String, Map<String, Any?>> = emptyMap()

    @Transient
    private var latestRawUsersForModeration: List<com.google.firebase.firestore.DocumentSnapshot> = emptyList()

    @Transient
    private var latestIncomingProRequests: List<ProPageFriendRequest> = emptyList()

    @Transient
    private var latestOutgoingProRequests: List<ProPageFriendRequest> = emptyList()

    init {
        bindCreatorDashboardBridge()
        bindOfficialAppBridge()
        bindProPageDmBridge()
        globalForegroundHook = { foreground ->
            if (foreground) {
                onAppForegroundStarted()
                onAppForegroundResumed()
            } else {
                onAppBackgroundStopped()
            }
        }
    }

    private fun bindCreatorDashboardBridge() {
        CreatorDashboardLiveBridge.onRecordReelView = { reelId, creatorUid ->
            recordUniqueReelView(reelId, creatorUid)
        }
        CreatorDashboardLiveBridge.onRecordReelWatchSeconds = { reelId, creatorUid, watchedSeconds ->
            recordReelWatchSeconds(reelId, creatorUid, watchedSeconds)
        }
        CreatorDashboardLiveBridge.onRecordPostView = { postId, creatorUid ->
            recordUniquePostView(postId, creatorUid)
        }
        CreatorDashboardLiveBridge.onSubmitMonetizationRequest = { payoutNote ->
            submitMonetizationApplication(payoutNote)
        }
        CreatorDashboardLiveBridge.onSubmitPayoutRequest = { upiId, holderName, amount ->
            submitPayoutRequest(upiId, holderName, amount)
        }
        CreatorDashboardLiveBridge.onPostBrandCollabOffer = { businessName, location, title, desc, phone, budget ->
            postBrandCollabOffer(businessName, location, title, desc, phone, budget)
        }
        CreatorDashboardLiveBridge.onAcceptBrandCollabOffer = { offerId ->
            acceptBrandCollabOffer(offerId)
        }
        CreatorDashboardLiveBridge.onRefreshCreatorMetrics = {
            refreshCreatorMetrics()
        }
        CreatorDashboardLiveBridge.onClearStatusMessages = {
            clearMonetizationMessages()
        }
        CreatorDashboardLiveBridge.onSaveProfessionalPage = { username, pageTitle, pageCategory, pageBio, pageAvatarUri ->
            saveOrUpdateProfessionalPage(username, pageTitle, pageCategory, pageBio, pageAvatarUri)
        }
        CreatorDashboardLiveBridge.onTogglePublishIdentity = { useProfessionalPage ->
            setPublishAsProfessionalPage(useProfessionalPage)
        }
        CreatorDashboardLiveBridge.onToggleFollowProfessionalPage = { username, ownerUid ->
            toggleFollowProfessionalPage(username, ownerUid)
        }
        CreatorDashboardLiveBridge.onOpenPublicProfessionalPage = { username, ownerUidHint, fallbackTitle ->
            openPublicProfessionalPage(username, ownerUidHint, fallbackTitle)
        }
        CreatorDashboardLiveBridge.onClosePublicProfessionalPage = {
            closePublicProfessionalPage()
        }
        CreatorDashboardLiveBridge.onClearProfessionalPageMessages = {
            clearProfessionalPageMessages()
        }
        viewModelScope.launch {
            _uiState
                .map { state ->
                    val currentUid = state.firebaseAuthUid ?: state.currentUser.uid
                    val metricsNow = state.creatorMetrics
                    val enrichedPublicPages = state.publicProfessionalPages
                        .associate { page ->
                            val isOwnerPage = currentUid.isNotBlank() && page.ownerUid == currentUid
                            val finalPage = if (isOwnerPage) {
                                page.copy(
                                    followersCount = maxOf(page.followersCount, metricsNow.followersCount),
                                    totalReach = maxOf(page.totalReach, metricsNow.totalReach),
                                    totalReelViews = maxOf(page.totalReelViews, metricsNow.totalReelViews),
                                    validMonetizedViews = maxOf(page.validMonetizedViews, metricsNow.validMonetizedViews)
                                )
                            } else {
                                page
                            }
                            page.normalizedHandle to finalPage
                        }
                    val inspectedResolved = state.professionalIdentity.selectedPublicPageToInspect?.let { currentInspect ->
                        enrichedPublicPages[currentInspect.normalizedHandle] ?: currentInspect
                    }
                    CreatorDashboardBridgeState(
                        isActive = true,
                        creatorUid = currentUid,
                        creatorName = state.currentUser.fullName.ifBlank { "समाज सदस्य" },
                        creatorLocation = state.currentUser.formattedLocation,
                        metrics = metricsNow,
                        isGlobalMonetizationEnabled = state.creatorMonetizationConfig.isGlobalMonetizationEnabled,
                        payoutRequests = state.myPayoutRequests,
                        brandCollabOffers = state.brandCollabOffers,
                        isSubmittingApplication = state.isSubmittingMonetizationRequest,
                        isSubmittingPayout = state.isSubmittingPayoutRequest,
                        isPostingBrandCollab = state.isPostingBrandCollab,
                        statusMessage = state.monetizationStatusMessage,
                        errorMessage = state.monetizationErrorMessage,
                        identity = ProfessionalIdentityBridgeData(
                            myProfessionalPage = state.myProfessionalPage?.let { myPage ->
                                myPage.copy(
                                    followersCount = maxOf(myPage.followersCount, metricsNow.followersCount),
                                    totalReach = maxOf(myPage.totalReach, metricsNow.totalReach),
                                    totalReelViews = maxOf(myPage.totalReelViews, metricsNow.totalReelViews),
                                    validMonetizedViews = maxOf(myPage.validMonetizedViews, metricsNow.validMonetizedViews)
                                )
                            },
                            publishAsProfessionalPage = state.publishAsProfessionalPage && state.myProfessionalPage != null,
                            canCreateProfessionalPage = activeSignedInUid().isNotBlank() &&
                                (state.currentUser.isVerifiedMember || isBioDataComplete(state.currentUser)),
                            isSavingProfessionalPage = state.professionalIdentity.isSavingProfessionalPage,
                            professionalPageStatusMessage = state.professionalIdentity.professionalPageStatusMessage,
                            professionalPageErrorMessage = state.professionalIdentity.professionalPageErrorMessage,
                            publicProfessionalPagesByUsername = enrichedPublicPages,
                            followedProfessionalUsernames = state.followedProfessionalUsernames,
                            isViewerSuperAdmin = state.isCurrentUserVerifiedSuperAdmin || state.isAdminLoggedIn,
                            allPosts = state.posts,
                            allReels = state.reels,
                            selectedPublicPageToInspect = inspectedResolved
                        )
                    )
                }
                .distinctUntilChanged()
                .collect { bridgeState ->
                    CreatorDashboardLiveBridge.publishState(bridgeState)
                }
        }
    }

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

    private fun setAdminExitedToUserApp(
        exited: Boolean,
        context: android.content.Context? = appContextRef,
        uid: String? = null
    ) {
        hasExitedAdminDashboardToUserApp = exited
        val resolvedUid = uid?.takeIf { it.isNotBlank() }
            ?: runCatching { Firebase.auth.currentUser?.uid }.getOrNull()?.takeIf { it.isNotBlank() }
            ?: _uiState.value.firebaseAuthUid?.takeIf { it.isNotBlank() }
        SuperAdminSessionHelper.persistExitFlag(
            context = context,
            uid = resolvedUid,
            fallbackUid = AUTHORIZED_SUPER_ADMIN_UID,
            exited = exited
        )
    }

    private fun hasAdminExitedToUserApp(
        context: android.content.Context? = appContextRef,
        uid: String? = null
    ): Boolean {
        if (hasExitedAdminDashboardToUserApp) return true
        val resolvedUid = uid?.takeIf { it.isNotBlank() }
            ?: runCatching { Firebase.auth.currentUser?.uid }.getOrNull()?.takeIf { it.isNotBlank() }
            ?: _uiState.value.firebaseAuthUid?.takeIf { it.isNotBlank() }
        val persisted = SuperAdminSessionHelper.readExitFlag(
            context = context,
            uid = resolvedUid,
            fallbackUid = AUTHORIZED_SUPER_ADMIN_UID
        )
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
    private var reelsListenerJob: Job? = null
    private var reelQueueObserverJob: Job? = null

    @Transient
    private var directoryListenerJob: Job? = null

    @Transient
    private var usersDirectoryListenerJob: Job? = null

    @Transient
    private var directoryMergeJob: Job? = null

    @Volatile
    private var latestDirectoryMembersFromFirestore: List<SamajMember> = emptyList()

    @Volatile
    private var latestUsersForDirectory: List<FirebaseSamajRepository.DirectorySyncedMember> = emptyList()

    @Volatile
    private var directoryMembersLoadedOnce: Boolean = false

    @Volatile
    private var usersDirectoryLoadedOnce: Boolean = false

    @Volatile
    private var latestDirectoryHasMore: Boolean = false

    @Transient
    private var backgroundProfileSyncJob: Job? = null

    @Transient
    private var directoryFilterJob: Job? = null

    @Transient
    private var lastLoggedDirectorySearchQuery: String = ""

    @Transient
    private var hasObservedInitialTodayAnalytics: Boolean = false

    // Cursor pagination state: Page 1 live listener + startAfter appended pages
    @Volatile
    private var latestFirstPagePosts: List<SocialPost> = emptyList()

    @Volatile
    private var extraPagedPosts: List<SocialPost> = emptyList()

    @Volatile
    private var lastVisiblePostSnapshot: DocumentSnapshot? = null

    @Volatile
    private var postsUseIndexFallback: Boolean = false

    @Volatile
    private var hasMorePostsInternal: Boolean = true

    @Volatile
    private var latestFirstPageReels: List<SocialReel> = emptyList()

    @Volatile
    private var extraPagedReels: List<SocialReel> = emptyList()

    @Volatile
    private var lastVisibleReelSnapshot: DocumentSnapshot? = null

    @Volatile
    private var reelsUseIndexFallback: Boolean = false

    @Volatile
    private var hasMoreReelsInternal: Boolean = true

    @Volatile
    private var isLoadingMoreReelsInternal: Boolean = false

    @Volatile
    private var latestFirstPageDirectoryMembers: List<SamajMember> = emptyList()

    @Volatile
    private var extraPagedDirectoryMembers: List<SamajMember> = emptyList()

    @Volatile
    private var lastVisibleDirectorySnapshot: DocumentSnapshot? = null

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
                .putString("verificationStatus", member.verificationStatus)
                .putLong("verifiedAt", member.verifiedAt)
                .putString("verifiedBy", member.verifiedBy)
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
                profileCompleted = prefs.getBoolean("profileCompleted", false),
                verificationStatus = prefs.getString("verificationStatus", "").orEmpty(),
                verifiedAt = prefs.getLong("verifiedAt", 0L),
                verifiedBy = prefs.getString("verifiedBy", "").orEmpty()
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
            val trimmedQuery = snapshot.searchQuery.trim()
            if (trimmedQuery.isNotBlank() && trimmedQuery != lastLoggedDirectorySearchQuery) {
                lastLoggedDirectorySearchQuery = trimmedQuery
                logAnalyticsEvent(
                    name = "directory_searched",
                    params = mapOf(
                        "query_length" to trimmedQuery.length.toString(),
                        "result_count" to filtered.size.toString()
                    )
                )
            } else if (trimmedQuery.isBlank()) {
                lastLoggedDirectorySearchQuery = ""
            }
            _uiState.update { it.copy(
                directory = it.directory.copy(
                                                            precomputedFilteredMembers = filtered
                )
            ) }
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
        _uiState.update { it.copy(
            statusBannerMessage = messageHindi
        ) }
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
                        historyAndBlueTick = it.historyAndBlueTick.copy(
                                                                                    isProcessingBlueTickPurchase = false,
                            blueTickStatusMessage = message
                        )
                    )
                }
            }
        )
        billingManager = created
        viewModelScope.launch {
            created.snapshot.collect { snap ->
                _uiState.update { it.copy(
                    historyAndBlueTick = it.historyAndBlueTick.copy(
                                                                        billingSnapshot = snap
                    )
                ) }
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
                loading = it.loading.copy(
                                                            isLoadingFeed = false,
                    isLoadingDirectory = false,
                    isLoadingEvents = false,
                    isLoadingProfile = false,
                    firestoreErrorMessage = it.firestoreErrorMessage
            ?: "लाइव डेटा कनेक्शन में अस्थायी त्रुटि हुई। कृपया पुनः प्रयास करें।"
                )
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
                val withLang = state.copy(
                    loading = state.loading.copy(
                                                                        selectedLanguage = savedLang
                    )
                )
                if (cachedProfile != null && (withLang.currentUser.uid != cachedProfile.uid || withLang.currentUser.fullName.isBlank())) {
                    withLang.copy(
                        currentUser = cachedProfile,
                        auth = withLang.auth.copy(
                                                                                    firebaseAuthUid = cachedProfile.uid
                        ),
                        loading = withLang.loading.copy(
                                                                                    isLoadingProfile = false
                        )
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
                loading = it.loading.copy(
                    selectedLanguage = language
                ),
                statusBannerMessage = "🌐 भाषा बदली गई: ${language.nativeName} (${language.englishName})"
            )
        }
    }

    fun setShowSettingsScreen(show: Boolean) {
        _uiState.update {
            it.copy(
                loading = it.loading.copy(
                    showSettingsScreen = show
                ),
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
                currentTab = MainTab.PROFILE_BIODATA,
                loading = it.loading.copy(
                    showSettingsScreen = false,
                    selectedProfileTab = 1,
                    isEditingProfile = true
                ),
                servicesA = it.servicesA.copy(
                                                            activeServiceModule = null
                ),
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
                loading = it.loading.copy(
                    isRefreshing = true
                ),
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
                    loading = it.loading.copy(
                    isRefreshing = false
                ),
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
                currentTab = MainTab.REELS,
                adminControl = state.adminControl.copy(
                                                            isShowingAdminDashboard = false
                ),
                servicesA = state.servicesA.copy(
                                                            activeServiceModule = null
                ),
                loading = state.loading.copy(
                                                            showSettingsScreen = false
                ),
                feedContent = state.feedContent.copy(
                                                            focusedReelId = reelId ?: state.focusedReelId
                )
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
                    loading = it.loading.copy(
                                                                        isLoadingFeed = false,
                        isLoadingDirectory = false,
                        isLoadingEvents = false,
                        isLoadingProfile = false
                    )
                )
            }
            return
        }
        if (!repo.isFirebaseAvailable()) {
            Log.w("SamajViewModel", "FirebaseApp unavailable; skipping live listeners safely")
            _uiState.update {
                it.copy(
                    loading = it.loading.copy(
                                                                        isLoadingFeed = false,
                        isLoadingDirectory = false,
                        isLoadingEvents = false,
                        isLoadingProfile = false
                    )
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
                _uiState.update { it.copy(
                    chat = it.chat.copy(
                                                                        wsSnapshot = snap
                    )
                ) }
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
                currentUser = state.currentUser.copy(
                    uid = uid,
                    fullName = resolvedName,
                    publicPhoneIfAllowed = resolvedPhone,
                    maskedPhoneHint = resolvedMask,
                    referralCode = refCode
                ),
                auth = state.auth.copy(
                                                            firebaseAuthUid = uid,
                    firebaseAuthPhoneOrEmail = email ?: normalizedAuthPhone.ifBlank { uid }
                ),
                loading = state.loading.copy(
                    isLoadingFeed = state.feedContent.posts.isEmpty(),
                    isLoadingDirectory = true,
                    isLoadingEvents = true,
                    isLoadingProfile = true,
                    firestoreErrorMessage = null
                ),
                servicesB = state.servicesB.copy(
                                                            digitalIdCardMeta = state.digitalIdCardMeta.copy(
            membershipIdNumber = "OAD-${uid.take(8).uppercase()}",
            qrVerificationToken = "OADRAJPUT://VERIFY/${uid.take(12)}"
        )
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
                            loading = state.loading.copy(
                                                                                                isLoadingProfile = false
                            ),
                            onboarding = state.onboarding.copy(
                                                                                                showPostLoginBioDataModal = shouldShowModal,
                                hasJustCompletedOtpLogin = if (!incomplete) false else state.hasJustCompletedOtpLogin
                            )
                        )
                    } else {
                        state.copy(
                            loading = state.loading.copy(
                                                                                                isLoadingProfile = false
                            )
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

        // 1B. Live Creator Dashboard Metrics (users/{uid}) & Monetization Request Status
        attachCreatorMetricsListeners(context = context.applicationContext, uid = uid)

        // 1C. Real-Time Online / Offline Presence Listener (all authenticated users)
        UserPresenceLiveBridge.setCurrentUserUid(uid)
        attachUserPresenceListener(context = context.applicationContext)
        if (isAppInForeground) {
            startPresenceHeartbeat(uid)
        }

        // 2. Public Directory Members + Live Firestore Users (unified merge for ALL signed-in users)
        attachDirectoryListener(repo, uid)
        attachUsersDirectoryListener(repo)

        // 3. Posts (Paginated with offline-first cache), Reels (Paginated), Stories & Announcements
        attachOfficialAppListeners(uid)
        attachProPageDmAndPrivacyListeners(uid)
        attachPostsListener(repo, uid)
        // Feed Load Guard: यदि नेटवर्क धीमा हो या Firestore से जवाब में देरी हो तो 4s timeout चलाकर cached/fallback आइटम्स दिखाएँ
        activeListenerJobs += launchSafeSync {
            kotlinx.coroutines.delay(4000L)
            if (_uiState.value.isLoadingFeed) {
                Log.i("SamajViewModel", "Feed load guard timeout reached (4s): falling back to cached/sample posts")
                _uiState.update { st ->
                    val existingPosts = st.feedContent.posts
                    val fallbackPosts = if (existingPosts.isEmpty()) {
                        OfficialAppHelper.sortPostsWithPinnedFirst(
                            posts = com.example.model.SocialSampleRepository.initialPosts,
                            metaById = st.officialMetaByPostId
                        )
                    } else existingPosts
                    st.copy(
                        feedContent = st.feedContent.copy(
                            posts = fallbackPosts
                        ),
                        loading = st.loading.copy(
                            isLoadingFeed = false
                        )
                    )
                }
            }
        }
        attachReelsListener(repo, uid)
        attachReelQueueObservers()
        com.example.SamajApplication.onLoadMoreReelsHook = { loadMoreReels() }
        com.example.SamajApplication.onRefreshReelDocHook = { reelId, onResult ->
            refreshReelFromFirestore(reelId, onResult)
        }
        activeListenerJobs += launchSafeSync {
            repo.observeStories(uid).collect { stories ->
                _uiState.update { it.copy(
                    feedContent = it.feedContent.copy(
                                                                        stories = stories
                    )
                ) }
            }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeAnnouncements().collect { banners ->
                _uiState.update { it.copy(
                    adminConfig = it.adminConfig.copy(
                                                                        homeDynamicBanners = banners
                    )
                ) }
            }
        }

        // 4. Events & Condolences
        activeListenerJobs += launchSafeSync {
            repo.observeEvents(uid).collect { events ->
                _uiState.update { it.copy(
                    servicesB = it.servicesB.copy(
                                                                        calendarEvents = events
                    ),
                    loading = it.loading.copy(
                                                                        isLoadingEvents = false
                    )
                ) }
            }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeCondolences(uid).collect { notices ->
                _uiState.update { it.copy(
                    servicesB = it.servicesB.copy(
                                                                        condolenceNotices = notices
                    )
                ) }
            }
        }

        // 5. Community Utility Collections
        activeListenerJobs += launchSafeSync {
            repo.observeMatrimony().collect { list -> _uiState.update { it.copy(
                servicesA = it.servicesA.copy(
                                                            matrimonyProfiles = list
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeJobs(uid).collect { list -> _uiState.update { it.copy(
                servicesA = it.servicesA.copy(
                                                            jobListings = list
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeBusinesses().collect { list -> _uiState.update { it.copy(
                servicesA = it.servicesA.copy(
                                                            businessListings = list
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeBloodDonors(uid).collect { list ->
                val ownDonor = list.find { it.memberId == uid || it.isCurrentUser }
                _uiState.update {
                    it.copy(
                        servicesB = it.servicesB.copy(
                                                                                    bloodDonors = list,
                            isCurrentUserActiveDonor = ownDonor?.isAvailableNow ?: it.isCurrentUserActiveDonor,
                            currentUserBloodGroup = ownDonor?.bloodGroup ?: it.currentUserBloodGroup,
                            currentUserAllowBloodCall = ownDonor?.allowCall ?: it.currentUserAllowBloodCall
                        )
                    )
                }
            }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeBloodSos().collect { list -> _uiState.update { it.copy(
                servicesB = it.servicesB.copy(
                                                            bloodSosRequests = list
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observePolls(uid).collect { list -> _uiState.update { it.copy(
                servicesC = it.servicesC.copy(
                                                            panchayatPolls = list
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeDonationCauses().collect { list -> _uiState.update { it.copy(
                servicesC = it.servicesC.copy(
                                                            donationCauses = list
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeUserDonationReceipts(uid).collect { list -> _uiState.update { it.copy(
                servicesC = it.servicesC.copy(
                                                            donationReceipts = list
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeDharmashalas().collect { list -> _uiState.update { it.copy(
                servicesC = it.servicesC.copy(
                                                            dharmashalaListings = list
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeUserDharmashalaBookings(uid).collect { list -> _uiState.update { it.copy(
                servicesC = it.servicesC.copy(
                                                            dharmashalaBookings = list
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeMentors().collect { list -> _uiState.update { it.copy(
                servicesB = it.servicesB.copy(
                                                            mentorProfiles = list
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeGuidanceResources().collect { list -> _uiState.update { it.copy(
                servicesB = it.servicesB.copy(
                                                            guidanceResources = list
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeLegalAdvisors().collect { list -> _uiState.update { it.copy(
                servicesC = it.servicesC.copy(
                                                            legalAdvisors = list
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeMyGenderChangeRequests(uid).collect { list ->
                _uiState.update { it.copy(
                    historyAndBlueTick = it.historyAndBlueTick.copy(
                                                                        myGenderChangeRequests = list
                    )
                ) }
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
                    state.copy(
                        chat = state.chat.copy(
                                                                                    chatRooms = merged
                        )
                    )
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
                        chat = state.chat.copy(
                                                                                    liveGroupCallsByRoomId = groupCallsMap,
                            incomingCallSession = if (state.activeCallSession == null) directIncoming else null
                        )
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
            repo.observeMaintenanceConfig().collect { cfg -> _uiState.update { it.copy(
                adminConfig = it.adminConfig.copy(
                                                            maintenanceConfig = cfg
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observePopupBannerConfig().collect { cfg -> _uiState.update { it.copy(
                adMobMedia = it.adMobMedia.copy(
                                                            popupBannerConfig = cfg
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeTrustBankConfig().collect { cfg -> _uiState.update { it.copy(
                adminConfig = it.adminConfig.copy(
                                                            trustBankConfig = cfg
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeVersionControlConfig().collect { cfg -> _uiState.update { it.copy(
                adminConfig = it.adminConfig.copy(
                                                            versionControlConfig = cfg
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            com.example.utils.CrashLogger.flushPendingLogs()
            repo.observeAppControlConfig().collect { cfg ->
                _uiState.update { it.copy(
                    adminConfig = it.adminConfig.copy(
                                                                        appControlConfig = cfg
                    )
                ) }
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
                _uiState.update { it.copy(
                    adMobMedia = it.adMobMedia.copy(
                                                                        adControlConfig = cfg
                    )
                ) }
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
                        currentTab = safeTab,
                        adminConfig = state.adminConfig.copy(
                                                                                    remoteUiConfig = cfg
                        ),
                        feedContent = state.feedContent.copy(
                                                                                    homeFeedMode = safeMode
                        ),
                        servicesA = state.servicesA.copy(
                                                                                    activeServiceModule = safeModule
                        )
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
                        adminModules = state.adminModules.copy(
                                                                                    dynamicModules = modules,
                            activeDynamicModule = refreshedActive
                        )
                    )
                }
            }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeExpenses().collect { list -> _uiState.update { it.copy(
                adminConfig = it.adminConfig.copy(
                                                            communityExpenses = list
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeBroadcasts().collect { list -> _uiState.update { it.copy(
                adminControl = it.adminControl.copy(
                                                            broadcastHistory = list
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeBlueTickPlans().collect { plans ->
                _uiState.update { it.copy(
                    historyAndBlueTick = it.historyAndBlueTick.copy(
                                                                        blueTickPlans = plans
                    )
                ) }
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
                            currentUser = state.currentUser.copy(
                                adminRole = checkResult.role,
                                    adminState = checkResult.stateHindi,
                                    adminDistrict = checkResult.districtHindi
                            ),
                            adminControl = state.adminControl.copy(
                                                                                                isAdminLoggedIn = true,
                                isShowingAdminDashboard = when {
                        shouldOpenDashboard -> true
                        exitedToUserApp -> false
                        else -> state.isShowingAdminDashboard
                    },
                                adminRole = checkResult.role,
                                adminState = checkResult.stateHindi,
                                adminDistrict = checkResult.districtHindi,
                                verifiedSuperAdminUid = resolvedSuperUid
                            ),
                            onboarding = state.onboarding.copy(
                    showAdminEmailLoginDialog = if (shouldOpenDashboard) false else state.showAdminEmailLoginDialog
                ),
                            adminEmailAuthError = null,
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
                            onboarding = state.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
                            adminEmailAuthError = checkResult.errorHindi,
                            statusBannerMessage = checkResult.errorHindi
                        )
                    }
                }
                is AdminPrivilegeCheckResult.Unauthorized -> {
                    pendingOpenAdminDashboardAfterAuth = false
                    _uiState.update { state ->
                        state.copy(
                            currentUser = state.currentUser.copy(
                                adminRole = AdminRole.NONE
                            ),
                            adminControl = state.adminControl.copy(
                                                                                                isAdminLoggedIn = false,
                                isShowingAdminDashboard = false,
                                adminRole = AdminRole.NONE
                            )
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
                    state.copy(
                        adminConfig = state.adminConfig.copy(
                            adminUsersByUid = byUid
                        )
                    )
                }
                recomputeMergedDirectoryState(repo = repo, triggerSourceLabel = null)
            }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeSubAdmins().collect { list -> _uiState.update { it.copy(
                adminControl = it.adminControl.copy(
                                                            subAdminCoordinators = list
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeModerationQueue().collect { list -> _uiState.update { it.copy(
                adminControl = it.adminControl.copy(
                                                            ugcModerationQueue = list
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeAuditLogs().collect { list -> _uiState.update { it.copy(
                adminConfig = it.adminConfig.copy(
                                                            auditLogs = list
                )
            ) } }
        }
        activeListenerJobs += launchSafeSync {
            repo.observeAppErrorLogs().collect { list -> _uiState.update { it.copy(
                adminConfig = it.adminConfig.copy(
                                                            appErrorLogs = list
                )
            ) } }
        }
        if (_uiState.value.isCurrentUserVerifiedSuperAdmin || _uiState.value.adminRole == AdminRole.SUPER_ADMIN) {
            activeListenerJobs += launchSafeSync {
                repo.ensureDefaultBlueTickPlansSeededForSuperAdmin()
            }
            activeListenerJobs += launchSafeSync {
                repo.observeAllGenderChangeRequestsForSuperAdmin().collect { list ->
                    _uiState.update { it.copy(
                        historyAndBlueTick = it.historyAndBlueTick.copy(
                                                                                    adminGenderChangeRequests = list
                        )
                    ) }
                }
            }
        }
    }

    private fun normalizePhoneKeyForDedup(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.length >= 10 -> digits.takeLast(10)
            digits.length >= 6 -> digits
            else -> ""
        }
    }

    private fun mergeSamajMemberRecords(primary: SamajMember, secondary: SamajMember): SamajMember {
        val primaryActiveBlue = primary.hasBlueTick && !primary.isBlueTickExpired()
        val secondaryActiveBlue = secondary.hasBlueTick && !secondary.isBlueTickExpired()
        val hasValidBlueTick = primaryActiveBlue || secondaryActiveBlue
        val blueSource = when {
            secondaryActiveBlue -> secondary
            primaryActiveBlue -> primary
            else -> primary
        }
        val resolvedPhone = primary.publicPhoneIfAllowed.ifBlank { secondary.publicPhoneIfAllowed }
        val resolvedMask = primary.maskedPhoneHint.ifBlank { secondary.maskedPhoneHint }.ifBlank {
            if (resolvedPhone.length >= 4) "+91 ••••• ••${resolvedPhone.takeLast(3)}" else ""
        }
        val resolvedGender = if (primary.gender != MemberGender.UNSPECIFIED) primary.gender else secondary.gender
        val resolvedName = if (
            primary.fullName.isNotBlank() &&
            primary.fullName != "सदस्य" &&
            primary.fullName != "समाज सदस्य"
        ) {
            primary.fullName
        } else {
            secondary.fullName.ifBlank { primary.fullName }
        }
        return primary.copy(
            fullName = resolvedName,
            gotraOrLineage = primary.gotraOrLineage.ifBlank { secondary.gotraOrLineage },
            age = if (primary.age > 0) primary.age else secondary.age,
            education = primary.education.ifBlank { secondary.education },
            areaType = if (primary.state.isNotBlank() || primary.district.isNotBlank()) primary.areaType else secondary.areaType,
            state = primary.state.ifBlank { secondary.state },
            district = primary.district.ifBlank { secondary.district },
            tehsilOrCity = primary.tehsilOrCity.ifBlank { secondary.tehsilOrCity },
            villageOrWard = primary.villageOrWard.ifBlank { secondary.villageOrWard },
            workType = if (primary.workType != WorkType.OTHER) primary.workType else secondary.workType,
            designation = primary.designation.ifBlank { secondary.designation },
            workLocation = primary.workLocation.ifBlank { secondary.workLocation },
            allowDirectCall = primary.allowDirectCall || secondary.allowDirectCall,
            allowWhatsApp = primary.allowWhatsApp || secondary.allowWhatsApp,
            maskedPhoneHint = resolvedMask,
            publicPhoneIfAllowed = resolvedPhone,
            referralCode = primary.referralCode.ifBlank { secondary.referralCode },
            isVerifiedMember = run {
                val pStatus = primary.verificationStatus.trim().uppercase(Locale.ROOT)
                val sStatus = secondary.verificationStatus.trim().uppercase(Locale.ROOT)
                when {
                    sStatus == "VERIFIED" -> true
                    sStatus == "UNVERIFIED" && pStatus != "VERIFIED" -> false
                    sStatus == "UNVERIFIED" && secondary.verifiedAt >= primary.verifiedAt -> false
                    pStatus == "VERIFIED" -> true
                    pStatus == "UNVERIFIED" -> false
                    else -> primary.isVerifiedMember || secondary.isVerifiedMember
                }
            },
            verificationStatus = run {
                val pStatus = primary.verificationStatus.trim().uppercase(Locale.ROOT)
                val sStatus = secondary.verificationStatus.trim().uppercase(Locale.ROOT)
                when {
                    sStatus == "VERIFIED" || (sStatus == "UNVERIFIED" && secondary.verifiedAt >= primary.verifiedAt) -> sStatus
                    pStatus.isNotBlank() -> pStatus
                    else -> sStatus
                }
            },
            verifiedAt = maxOf(primary.verifiedAt, secondary.verifiedAt),
            verifiedBy = primary.verifiedBy.ifBlank { secondary.verifiedBy },
            avatarStyleId = if (primary.avatarStyleId != 0) primary.avatarStyleId else secondary.avatarStyleId,
            photoStatusLabel = primary.photoStatusLabel?.takeIf { it.isNotBlank() } ?: secondary.photoStatusLabel,
            adminRole = if (primary.adminRole != AdminRole.NONE) primary.adminRole else secondary.adminRole,
            adminState = primary.adminState.ifBlank { secondary.adminState },
            adminDistrict = primary.adminDistrict.ifBlank { secondary.adminDistrict },
            gender = resolvedGender,
            genderLocked = primary.genderLocked || secondary.genderLocked || (resolvedGender != MemberGender.UNSPECIFIED),
            latitude = primary.latitude ?: secondary.latitude,
            longitude = primary.longitude ?: secondary.longitude,
            locationUpdatedAtMillis = maxOf(primary.locationUpdatedAtMillis, secondary.locationUpdatedAtMillis),
            hasBlueTick = hasValidBlueTick,
            blueTickPlanId = if (hasValidBlueTick) blueSource.blueTickPlanId else "",
            blueTickPlanName = if (hasValidBlueTick) blueSource.blueTickPlanName else "",
            blueTickDurationDays = if (hasValidBlueTick) blueSource.blueTickDurationDays else 0,
            blueTickStartAtMillis = if (hasValidBlueTick) blueSource.blueTickStartAtMillis else 0L,
            blueTickExpiryAtMillis = if (hasValidBlueTick) blueSource.blueTickExpiryAtMillis else 0L,
            blueTickGrantedBy = if (hasValidBlueTick) blueSource.blueTickGrantedBy else "",
            blueTickVerificationId = if (hasValidBlueTick) blueSource.blueTickVerificationId else "",
            profileCompleted = primary.profileCompleted || secondary.profileCompleted,
            isOnline = if (primary.lastSeen >= secondary.lastSeen && primary.lastSeen > 0L) {
                primary.isOnline
            } else if (secondary.lastSeen > 0L) {
                secondary.isOnline
            } else {
                primary.isOnline || secondary.isOnline
            },
            lastSeen = maxOf(primary.lastSeen, secondary.lastSeen)
        )
    }

    private fun recomputeMergedDirectoryState(
        repo: FirebaseSamajRepository,
        triggerSourceLabel: String? = null
    ) {
        directoryMergeJob?.cancel()
        directoryMergeJob = launchSafeSync {
            val dirList = latestDirectoryMembersFromFirestore
            val usersList = latestUsersForDirectory
            val adminUsersSnapshot = _uiState.value.adminUsersByUid
            val isSuperAdminViewer = _uiState.value.isCurrentUserVerifiedSuperAdmin

            val (combinedMembers, stateCounts) = withContext(Dispatchers.Default) {
                val usersByUid = LinkedHashMap<String, SamajMember>(usersList.size)
                val usersByPhone = LinkedHashMap<String, SamajMember>(usersList.size)
                for (entry in usersList) {
                    val u = entry.member
                    if (u.uid.isNotBlank() && !usersByUid.containsKey(u.uid)) {
                        usersByUid[u.uid] = u
                    }
                    val phoneKey = normalizePhoneKeyForDedup(u.publicPhoneIfAllowed)
                    if (phoneKey.isNotBlank() && !usersByPhone.containsKey(phoneKey)) {
                        usersByPhone[phoneKey] = u
                    }
                }

                val seenUids = HashSet<String>()
                val seenPhones = HashSet<String>()
                val enrichedDirectory = ArrayList<SamajMember>(dirList.size)

                for (dirMember in dirList) {
                    val cleanDir = if (dirMember.isBlueTickExpired()) dirMember.copy(hasBlueTick = false) else dirMember
                    val dirPhoneKey = normalizePhoneKeyForDedup(cleanDir.publicPhoneIfAllowed)
                    if ((cleanDir.uid.isNotBlank() && cleanDir.uid in seenUids) ||
                        (dirPhoneKey.isNotBlank() && dirPhoneKey in seenPhones)
                    ) {
                        continue
                    }

                    val matchedUser = usersByUid[cleanDir.uid]
                        ?: if (dirPhoneKey.isNotBlank()) usersByPhone[dirPhoneKey] else null
                    val matchedAdmin = adminUsersSnapshot[cleanDir.uid]
                        ?: matchedUser?.uid?.let { adminUsersSnapshot[it] }

                    var merged = cleanDir
                    if (matchedUser != null) {
                        merged = mergeSamajMemberRecords(merged, matchedUser)
                    }
                    if (matchedAdmin != null && matchedAdmin !== matchedUser) {
                        merged = mergeSamajMemberRecords(merged, matchedAdmin)
                    }

                    if (merged.uid.isNotBlank()) seenUids.add(merged.uid)
                    matchedUser?.uid?.takeIf { it.isNotBlank() }?.let { seenUids.add(it) }
                    val mergedPhoneKey = normalizePhoneKeyForDedup(merged.publicPhoneIfAllowed)
                    if (mergedPhoneKey.isNotBlank()) seenPhones.add(mergedPhoneKey)
                    if (dirPhoneKey.isNotBlank()) seenPhones.add(dirPhoneKey)

                    enrichedDirectory.add(merged)
                }

                val extraUsers = ArrayList<SamajMember>()
                for (entry in usersList) {
                    val u = entry.member
                    val phoneKey = normalizePhoneKeyForDedup(u.publicPhoneIfAllowed)
                    val hasValidNameOrPhone = u.fullName.isNotBlank() &&
                        (u.fullName != "समाज सदस्य" && u.fullName != "सदस्य" || phoneKey.isNotBlank())
                    if (!hasValidNameOrPhone && phoneKey.isBlank()) continue
                    if (u.uid.isNotBlank() && u.uid in seenUids) continue
                    if (phoneKey.isNotBlank() && phoneKey in seenPhones) continue

                    var resolvedUser = if (u.isBlueTickExpired()) u.copy(hasBlueTick = false) else u
                    val adminMatch = adminUsersSnapshot[resolvedUser.uid]
                    if (adminMatch != null) {
                        resolvedUser = mergeSamajMemberRecords(resolvedUser, adminMatch)
                    }

                    if (resolvedUser.uid.isNotBlank()) seenUids.add(resolvedUser.uid)
                    if (phoneKey.isNotBlank()) seenPhones.add(phoneKey)
                    extraUsers.add(resolvedUser)
                }

                // Overlay real-time presence snapshot so directory/users refreshes never wipe isOnline/lastSeen
                val presenceSnapshot = latestPresenceByUid
                val mergedAll = (extraUsers + enrichedDirectory).map { member ->
                    val p = presenceSnapshot[member.uid]
                    if (p != null) member.copy(isOnline = p.isOnline, lastSeen = p.lastSeen) else member
                }
                val computedStats = mergedAll.groupBy { it.state.ifBlank { "अन्य राज्य" } }
                    .map { (st, list) ->
                        StateDemographicMetric(
                            stateNameHindi = st,
                            totalMembers = list.size,
                            youthCount = list.count { it.age in 18..35 },
                            govtOfficersCount = list.count { it.workType == WorkType.GOVERNMENT_JOB },
                            businessOwnersCount = list.count { it.workType == WorkType.BUSINESS },
                            matrimonyProfilesCount = 0,
                            bloodDonorsCount = 0,
                            percentageOfTotal = if (mergedAll.isEmpty()) 0f else (list.size * 100f / mergedAll.size)
                        )
                    }
                mergedAll to computedStats
            }

            if (isSuperAdminViewer) {
                dirList.forEach { dirMember ->
                    if (dirMember.isBlueTickExpired() && autoExpiredBlueTickClearedUids.add(dirMember.uid)) {
                        launchSafeSync { repo.clearExpiredBlueTick(dirMember.uid) }
                    }
                }
            }

            _uiState.update { state ->
                state.copy(
                    directory = state.directory.copy(
                        allMembers = combinedMembers,
                        isLoadingMoreDirectory = false,
                        hasMoreDirectory = latestDirectoryHasMore
                    ),
                    adminModules = state.adminModules.copy(
                        stateDemographics = stateCounts
                    ),
                    loading = state.loading.copy(
                        isLoadingDirectory = !(directoryMembersLoadedOnce || usersDirectoryLoadedOnce)
                    )
                )
            }
            scheduleDebouncedDirectoryFilter(debounceMs = 0L)
            if (triggerSourceLabel != null) {
                webSocketManager.markFirestoreLivePulse("$triggerSourceLabel (${combinedMembers.size})")
            }
        }
    }

    private fun attachUsersDirectoryListener(repo: FirebaseSamajRepository) {
        usersDirectoryListenerJob?.cancel()
        usersDirectoryListenerJob = launchSafeSync {
            repo.observeAllUsersForDirectory().collect { syncedUsers ->
                latestUsersForDirectory = syncedUsers
                usersDirectoryLoadedOnce = true
                recomputeMergedDirectoryState(
                    repo = repo,
                    triggerSourceLabel = "सदस्य डेटा लाइव अपडेट"
                )
            }
        }
    }

    private fun attachDirectoryListener(repo: FirebaseSamajRepository, uid: String) {
        directoryListenerJob?.cancel()
        latestFirstPageDirectoryMembers = emptyList()
        extraPagedDirectoryMembers = emptyList()
        lastVisibleDirectorySnapshot = null
        latestDirectoryHasMore = true
        directoryListenerJob = launchSafeSync {
            repo.observeDirectoryMembersFirstPage(pageSize = FirebaseSamajRepository.DIRECTORY_PAGE_SIZE)
                .collect { page ->
                    latestFirstPageDirectoryMembers = page.items
                    if (extraPagedDirectoryMembers.isEmpty()) {
                        lastVisibleDirectorySnapshot = page.lastVisible
                        latestDirectoryHasMore = page.hasMore
                    }
                    latestDirectoryMembersFromFirestore = FirestorePaginationHelper.mergePagedMembers(
                        firstPage = latestFirstPageDirectoryMembers,
                        extraPages = extraPagedDirectoryMembers
                    )
                    directoryMembersLoadedOnce = true
                    recomputeMergedDirectoryState(
                        repo = repo,
                        triggerSourceLabel = "सदस्य डायरेक्टरी लाइव अपडेट"
                    )
                }
        }
    }

    private fun publishMergedPostsToUi(
        mergedPosts: List<SocialPost>,
        hasMore: Boolean,
        isLoadingMore: Boolean = _uiState.value.isLoadingMorePosts
    ) {
        val sortedPosts = OfficialAppHelper.sortPostsWithPinnedFirst(
            posts = mergedPosts,
            metaById = _uiState.value.officialMetaByPostId
        )
        _uiState.update {
            it.copy(
                feedContent = it.feedContent.copy(
                    posts = sortedPosts,
                    isLoadingMorePosts = isLoadingMore,
                    hasMorePosts = hasMore
                ),
                loading = it.loading.copy(
                    isLoadingFeed = false
                )
            )
        }
        webSocketManager.markFirestoreLivePulse("पोस्ट फ़ीड लाइव सिंक (${sortedPosts.size})")
    }

    private fun attachPostsListener(repo: FirebaseSamajRepository, uid: String) {
        postsListenerJob?.cancel()
        latestFirstPagePosts = emptyList()
        extraPagedPosts = emptyList()
        lastVisiblePostSnapshot = null
        postsUseIndexFallback = false
        hasMorePostsInternal = true
        postsListenerJob = launchSafeSync {
            repo.observePostsFirstPage(uid, pageSize = FirebaseSamajRepository.POSTS_PAGE_SIZE)
                .collect { page ->
                    val ctx = appContextRef
                    latestFirstPagePosts = page.items
                    if (extraPagedPosts.isEmpty()) {
                        lastVisiblePostSnapshot = page.lastVisible
                        postsUseIndexFallback = page.usedIndexFallback
                        hasMorePostsInternal = page.hasMore
                    }
                    val mergedPosts = FirestorePaginationHelper.mergePagedPosts(
                        firstPage = latestFirstPagePosts,
                        extraPages = extraPagedPosts
                    )
                    if (!hasInitializedPostsForNotification) {
                        knownPostIdsForNotification.clear()
                        knownPostIdsForNotification.addAll(mergedPosts.map { it.id })
                        hasInitializedPostsForNotification = true
                    } else {
                        val freshPosts = mergedPosts.filter { it.id.isNotBlank() && it.id !in knownPostIdsForNotification }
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
                    publishMergedPostsToUi(
                        mergedPosts = mergedPosts,
                        hasMore = hasMorePostsInternal
                    )
                }
        }
    }

    private fun publishMergedReelsToUi(mergedReels: List<SocialReel>) {
        val ctx = appContextRef
        val sortedAllReels = OfficialAppHelper.sortReelsWithPinnedFirst(
            reels = mergedReels,
            metaById = _uiState.value.officialMetaByReelId
        )
        val readyReels = sortedAllReels.filter { isConfirmedPlayableReel(it) }
        val brokenList = sortedAllReels.filterNot { isConfirmedPlayableReel(it) }
        _uiState.update {
            it.copy(
                feedContent = it.feedContent.copy(
                    reels = readyReels,
                    brokenReels = brokenList
                )
            )
        }
        // केवल status="ready" और वैध https:// videoUrl वाली रील्स से ही queue cleanup ट्रिगर करें
        if (ctx != null) {
            val (publishedIds, publishedDraftKeys, publishedTitleTsKeys) = buildConfirmedPublishedReelSets(readyReels)
            viewModelScope.launch(Dispatchers.IO) {
                com.example.data.ReelUploadQueueManager.reconcileWithPublishedReels(
                    context = ctx,
                    publishedReelIds = publishedIds,
                    publishedDraftKeys = publishedDraftKeys,
                    publishedTitleTimestampKeys = publishedTitleTsKeys
                )
            }
        }
        webSocketManager.markFirestoreLivePulse("रील्स लाइव सिंक (${readyReels.size})")
    }

    private fun attachReelsListener(repo: FirebaseSamajRepository, uid: String) {
        reelsListenerJob?.cancel()
        latestFirstPageReels = emptyList()
        extraPagedReels = emptyList()
        lastVisibleReelSnapshot = null
        reelsUseIndexFallback = false
        hasMoreReelsInternal = true
        isLoadingMoreReelsInternal = false
        reelsListenerJob = launchSafeSync {
            repo.observeReelsFirstPage(uid, pageSize = FirebaseSamajRepository.REELS_PAGE_SIZE)
                .collect { page ->
                    val ctx = appContextRef
                    latestFirstPageReels = page.items
                    if (extraPagedReels.isEmpty()) {
                        lastVisibleReelSnapshot = page.lastVisible
                        reelsUseIndexFallback = page.usedIndexFallback
                        hasMoreReelsInternal = page.hasMore
                    }
                    val mergedReels = FirestorePaginationHelper.mergePagedReels(
                        firstPage = latestFirstPageReels,
                        extraPages = extraPagedReels
                    )
                    if (!hasInitializedReelsForNotification) {
                        knownReelIdsForNotification.clear()
                        knownReelIdsForNotification.addAll(mergedReels.map { it.id })
                        hasInitializedReelsForNotification = true
                    } else {
                        val freshReels = mergedReels.filter { it.id.isNotBlank() && it.id !in knownReelIdsForNotification }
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
                    isLoadingMoreReelsInternal = false
                    publishMergedReelsToUi(mergedReels)
                }
        }
    }

    private fun isConfirmedPlayableReel(reel: SocialReel): Boolean {
        val url = reel.videoUrl.trim()
        return reel.status.equals("ready", ignoreCase = true) &&
            url.startsWith("https://", ignoreCase = true) &&
            url.length > 12 &&
            url.none { it.isWhitespace() }
    }

    private fun buildConfirmedPublishedReelSets(
        reels: List<SocialReel>
    ): Triple<Set<String>, Set<String>, Set<String>> {
        val confirmedReels = reels.filter { isConfirmedPlayableReel(it) }
        val publishedIds = confirmedReels.map { it.id }.toSet()
        val publishedDraftKeys = confirmedReels.mapNotNull { r ->
            com.example.data.ReelUploadQueueManager.draftFingerprint(
                r.authorId,
                r.reelTitleHindi,
                r.captionHindi
            ).takeIf { it.isNotBlank() }
        }.toSet()
        val publishedTitleTsKeys = confirmedReels.flatMap { r ->
            com.example.data.ReelUploadQueueManager.titleTimestampFingerprintCandidates(
                r.authorId,
                r.reelTitleHindi,
                r.createdAtMillis
            )
        }.toSet()
        return Triple(publishedIds, publishedDraftKeys, publishedTitleTsKeys)
    }

    private fun attachReelQueueObservers() {
        reelQueueObserverJob?.cancel()
        reelQueueObserverJob = viewModelScope.launch {
            launch {
                com.example.data.ReelUploadQueueManager.queueFlow.collect { queue ->
                    val ctx = appContextRef
                    val currentOwnerUid = (_uiState.value.auth.firebaseAuthUid ?: _uiState.value.currentUser.uid).trim()
                    val (publishedIds, publishedDraftKeys, publishedTitleTsKeys) =
                        buildConfirmedPublishedReelSets(_uiState.value.reels)
                    val visibleQueue = queue.filter { item ->
                        val fp = com.example.data.ReelUploadQueueManager.draftFingerprint(
                            item.ownerUid,
                            item.title,
                            item.caption
                        )
                        val tsKey = com.example.data.ReelUploadQueueManager.titleTimestampFingerprint(
                            item.ownerUid,
                            item.title,
                            item.createdAtMillis.takeIf { it > 0L } ?: item.updatedAtMillis
                        )
                        val alreadyPublished = item.id in publishedIds ||
                            (item.draftId.isNotBlank() && item.draftId in publishedIds) ||
                            (fp.isNotBlank() && fp in publishedDraftKeys) ||
                            (tsKey.isNotBlank() && tsKey in publishedTitleTsKeys)
                        val matchesOwner = currentOwnerUid.isBlank() || item.ownerUid.isBlank() || item.ownerUid == currentOwnerUid
                        val validLocal = ctx == null || item.hasValidLocalFile(ctx)
                        matchesOwner &&
                            !alreadyPublished &&
                            item.status != com.example.data.ReelUploadStatus.COMPLETED &&
                            !com.example.data.ReelUploadQueueManager.isStaleMissingFileError(item.errorMessage) &&
                            validLocal
                    }
                    val retryableCount = visibleQueue.count { it.status == com.example.data.ReelUploadStatus.FAILED }
                    if (_uiState.value.adMobMedia.pendingRetryCount != retryableCount ||
                        _uiState.value.adMobMedia.backgroundReelQueue != visibleQueue
                    ) {
                        _uiState.update { st ->
                            st.copy(
                                adMobMedia = st.adMobMedia.copy(
                                    pendingRetryCount = retryableCount,
                                    backgroundReelQueue = visibleQueue
                                )
                            )
                        }
                    }
                }
            }
            launch {
                // Direct, WorkManager ya Retry — kisi bhi reel upload ke safal hote hi UI reset aur reel feed refresh chalayein
                com.example.data.ReelUploadQueueManager.lastCompletionEventFlow.collect { event ->
                    if (event != null) {
                        resetReelUploadUiState(statusBanner = "रील सफलतापूर्वक अपलोड हो गई!")
                        refreshReelFromFirestore(event.uploadId)
                        com.example.data.ReelUploadQueueManager.consumeCompletionEvent()
                    }
                }
            }
        }
    }

    /**
     * रील वीडियो लोड न होने पर पहले Firestore से ताज़ा दस्तावेज़ लाता है और वैध URL मिलते ही UI व queue सिंक करता है।
     */
    fun refreshReelFromFirestore(
        reelId: String,
        onResult: ((SocialReel?) -> Unit)? = null
    ) {
        val cleanId = reelId.trim()
        val repo = firebaseRepo
        val uid = activeSyncedUid ?: _uiState.value.currentUser.uid
        if (cleanId.isBlank() || repo == null) {
            onResult?.invoke(null)
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val freshReel = repo.fetchReelById(cleanId, uid)
            if (freshReel != null) {
                val updatedReels = _uiState.value.reels.let { existing ->
                    val replaced = existing.map { if (it.id == cleanId) freshReel else it }
                    if (existing.any { it.id == cleanId }) replaced else listOf(freshReel) + existing
                }
                _uiState.update { st ->
                    st.copy(
                        feedContent = st.feedContent.copy(
                            reels = OfficialAppHelper.sortReelsWithPinnedFirst(
                                reels = updatedReels,
                                metaById = st.officialMetaByReelId
                            )
                        )
                    )
                }
                val ctx = appContextRef
                if (ctx != null && isConfirmedPlayableReel(freshReel)) {
                    val (publishedIds, publishedDraftKeys, publishedTitleTsKeys) =
                        buildConfirmedPublishedReelSets(listOf(freshReel))
                    com.example.data.ReelUploadQueueManager.reconcileWithPublishedReels(
                        context = ctx,
                        publishedReelIds = publishedIds,
                        publishedDraftKeys = publishedDraftKeys,
                        publishedTitleTimestampKeys = publishedTitleTsKeys
                    )
                }
            }
            kotlinx.coroutines.withContext(Dispatchers.Main.immediate) {
                onResult?.invoke(freshReel)
            }
        }
    }

    fun loadMorePosts() {
        val state = _uiState.value
        val uid = activeSyncedUid ?: return
        val repo = firebaseRepo ?: return
        if (state.isLoadingFeed || state.isLoadingMorePosts || !state.hasMorePosts) return
        val cursor = lastVisiblePostSnapshot ?: run {
            hasMorePostsInternal = false
            _uiState.update {
                it.copy(
                    feedContent = it.feedContent.copy(
                        isLoadingMorePosts = false,
                        hasMorePosts = false
                    )
                )
            }
            return
        }
        _uiState.update {
            it.copy(
                feedContent = it.feedContent.copy(isLoadingMorePosts = true)
            )
        }
        launchSafeSync {
            val result = repo.fetchNextPostsPage(
                currentUid = uid,
                lastVisible = cursor,
                pageSize = FirebaseSamajRepository.POSTS_PAGE_SIZE,
                useIndexFallback = postsUseIndexFallback
            )
            result.onSuccess { page ->
                extraPagedPosts = FirestorePaginationHelper.mergePagedPosts(
                    firstPage = extraPagedPosts,
                    extraPages = page.items
                )
                if (page.lastVisible != null) {
                    lastVisiblePostSnapshot = page.lastVisible
                }
                postsUseIndexFallback = page.usedIndexFallback
                hasMorePostsInternal = page.hasMore && page.items.isNotEmpty()
                val merged = FirestorePaginationHelper.mergePagedPosts(
                    firstPage = latestFirstPagePosts,
                    extraPages = extraPagedPosts
                )
                publishMergedPostsToUi(
                    mergedPosts = merged,
                    hasMore = hasMorePostsInternal,
                    isLoadingMore = false
                )
            }.onFailure {
                _uiState.update {
                    it.copy(
                        feedContent = it.feedContent.copy(isLoadingMorePosts = false)
                    )
                }
            }
        }
    }

    fun loadMoreReels() {
        val uid = activeSyncedUid ?: return
        val repo = firebaseRepo ?: return
        if (isLoadingMoreReelsInternal || !hasMoreReelsInternal) return
        val cursor = lastVisibleReelSnapshot ?: run {
            hasMoreReelsInternal = false
            return
        }
        isLoadingMoreReelsInternal = true
        launchSafeSync {
            val result = repo.fetchNextReelsPage(
                currentUid = uid,
                lastVisible = cursor,
                pageSize = FirebaseSamajRepository.REELS_PAGE_SIZE,
                useIndexFallback = reelsUseIndexFallback
            )
            isLoadingMoreReelsInternal = false
            result.onSuccess { page ->
                extraPagedReels = FirestorePaginationHelper.mergePagedReels(
                    firstPage = extraPagedReels,
                    extraPages = page.items
                )
                if (page.lastVisible != null) {
                    lastVisibleReelSnapshot = page.lastVisible
                }
                reelsUseIndexFallback = page.usedIndexFallback
                hasMoreReelsInternal = page.hasMore && page.items.isNotEmpty()
                val merged = FirestorePaginationHelper.mergePagedReels(
                    firstPage = latestFirstPageReels,
                    extraPages = extraPagedReels
                )
                publishMergedReelsToUi(merged)
            }
        }
    }

    fun loadMoreDirectoryMembers() {
        val state = _uiState.value
        val repo = firebaseRepo ?: return
        if (state.isLoadingDirectory || state.isLoadingMoreDirectory || !state.hasMoreDirectory) return
        val cursor = lastVisibleDirectorySnapshot ?: run {
            latestDirectoryHasMore = false
            _uiState.update {
                it.copy(
                    directory = it.directory.copy(
                        isLoadingMoreDirectory = false,
                        hasMoreDirectory = false
                    )
                )
            }
            return
        }
        _uiState.update {
            it.copy(
                directory = it.directory.copy(isLoadingMoreDirectory = true)
            )
        }
        launchSafeSync {
            val result = repo.fetchNextDirectoryMembersPage(
                lastVisible = cursor,
                pageSize = FirebaseSamajRepository.DIRECTORY_PAGE_SIZE
            )
            result.onSuccess { page ->
                extraPagedDirectoryMembers = FirestorePaginationHelper.mergePagedMembers(
                    firstPage = extraPagedDirectoryMembers,
                    extraPages = page.items
                )
                if (page.lastVisible != null) {
                    lastVisibleDirectorySnapshot = page.lastVisible
                }
                latestDirectoryHasMore = page.hasMore && page.items.isNotEmpty()
                latestDirectoryMembersFromFirestore = FirestorePaginationHelper.mergePagedMembers(
                    firstPage = latestFirstPageDirectoryMembers,
                    extraPages = extraPagedDirectoryMembers
                )
                recomputeMergedDirectoryState(
                    repo = repo,
                    triggerSourceLabel = "सदस्य डायरेक्टरी अगला पेज"
                )
            }.onFailure {
                _uiState.update {
                    it.copy(
                        directory = it.directory.copy(isLoadingMoreDirectory = false)
                    )
                }
            }
        }
    }

    fun stopLiveFirestoreSync() {
        webSocketManager.disconnect()
        com.example.SamajApplication.onLoadMoreReelsHook = null
        com.example.SamajApplication.onRefreshReelDocHook = null
        activeListenerJobs.forEach { it.cancel() }
        activeListenerJobs.clear()
        postsListenerJob?.cancel()
        postsListenerJob = null
        reelsListenerJob?.cancel()
        reelsListenerJob = null
        reelQueueObserverJob?.cancel()
        reelQueueObserverJob = null
        directoryListenerJob?.cancel()
        directoryListenerJob = null
        usersDirectoryListenerJob?.cancel()
        usersDirectoryListenerJob = null
        directoryMergeJob?.cancel()
        directoryMergeJob = null
        latestDirectoryMembersFromFirestore = emptyList()
        latestUsersForDirectory = emptyList()
        directoryMembersLoadedOnce = false
        usersDirectoryLoadedOnce = false
        latestDirectoryHasMore = false
        directoryFilterJob?.cancel()
        directoryFilterJob = null
        backgroundProfileSyncJob?.cancel()
        backgroundProfileSyncJob = null
        latestFirstPagePosts = emptyList()
        extraPagedPosts = emptyList()
        lastVisiblePostSnapshot = null
        postsUseIndexFallback = false
        hasMorePostsInternal = true
        latestFirstPageReels = emptyList()
        extraPagedReels = emptyList()
        lastVisibleReelSnapshot = null
        reelsUseIndexFallback = false
        hasMoreReelsInternal = true
        isLoadingMoreReelsInternal = false
        latestFirstPageDirectoryMembers = emptyList()
        extraPagedDirectoryMembers = emptyList()
        lastVisibleDirectorySnapshot = null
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
        creatorMetricsHandles.clear()
        adminMonetizationRequestsListener?.remove()
        adminMonetizationRequestsListener = null
        adminPayoutRequestsListener?.remove()
        adminPayoutRequestsListener = null
        referralSettingsListener?.remove()
        referralSettingsListener = null
        referredMembersListener?.remove()
        referredMembersListener = null
        referralPayoutRequestsListener?.remove()
        referralPayoutRequestsListener = null
        adminReferralsListener?.remove()
        adminReferralsListener = null
        adminReferralPayoutsListener?.remove()
        adminReferralPayoutsListener = null
        userPresenceListener?.remove()
        userPresenceListener = null
        officialProfileListener?.remove()
        officialProfileListener = null
        officialNotificationsListener?.remove()
        officialNotificationsListener = null
        officialPostsMetaListener?.remove()
        officialPostsMetaListener = null
        officialReelsMetaListener?.remove()
        officialReelsMetaListener = null
        proRequestsInListener?.remove()
        proRequestsInListener = null
        proRequestsOutListener?.remove()
        proRequestsOutListener = null
        proChatsListener?.remove()
        proChatsListener = null
        proActiveChatMessagesListener?.remove()
        proActiveChatMessagesListener = null
        privacyUsersListener?.remove()
        privacyUsersListener = null
        selfPrivacyStatusListener?.remove()
        selfPrivacyStatusListener = null
        suspensionAppealsListener?.remove()
        suspensionAppealsListener = null
        latestAppealsByUid = emptyMap()
        latestRawUsersForModeration = emptyList()
        latestIncomingProRequests = emptyList()
        latestOutgoingProRequests = emptyList()
        hasInitializedOfficialNotifs = false
        knownOfficialNotifIds.clear()
        presenceHeartbeatJob?.cancel()
        presenceHeartbeatJob = null
        latestPresenceByUid = emptyMap()
        lastWrittenPresenceOnline = null
        lastWrittenPresenceAtMillis = 0L
        foregroundTimerJob?.cancel()
        foregroundTimerJob = null
        com.example.ui.components.SafeAdManager.isBioDataGateBlocked = false
    }

    fun signOutUser() {
        val currentLang = _uiState.value.selectedLanguage
        val signingOutUid = activeSignedInUid()
        val ctx = appContextRef
        isAppInForeground = false
        foregroundTimerJob?.cancel()
        foregroundTimerJob = null
        presenceHeartbeatJob?.cancel()
        presenceHeartbeatJob = null
        val pendingDelta = unsyncedForegroundSeconds
        unsyncedForegroundSeconds = 0L
        val pendingDateKey = lastTimerDateKey.ifBlank { ReferralConfig.todayCalendarDateKey() }
        if (ctx != null && pendingDelta > 0L) {
            com.example.SamajApplication.addPendingUnsyncedSeconds(ctx, pendingDateKey, pendingDelta)
        }
        cancelOtpResendTimer(clearLastPhone = true)
        pendingOpenAdminDashboardAfterAuth = false
        setAdminExitedToUserApp(exited = false)
        clearCachedUserProfileSummary(ctx)
        viewModelScope.launch {
            withContext(NonCancellable) {
                if (signingOutUid.isNotBlank()) {
                    if (ctx != null) {
                        val pendingMap = com.example.SamajApplication.getPendingUnsyncedSecondsMap(ctx)
                        pendingMap.forEach { (dKey, secs) ->
                            if (secs > 0L) {
                                runCatching {
                                    flushActiveTimeAndCreditUsageEarningsBlocking(signingOutUid, dKey, secs)
                                }
                            }
                        }
                        com.example.SamajApplication.clearAllPendingUnsyncedSeconds(ctx)
                    }
                    writeUserPresenceToFirestore(uid = signingOutUid, isOnline = false, force = true)
                }
                lastWrittenPresenceOnline = null
                lastWrittenPresenceAtMillis = 0L
                stopLiveFirestoreSync()
                UserPresenceLiveBridge.clear()
                runCatching { Firebase.auth.signOut() }
            }
            _uiState.value = SamajUiState(
                loading = AppLoadingState(
                    isLoadingFeed = false,
                    isLoadingDirectory = false,
                    isLoadingEvents = false,
                    isLoadingProfile = false,
                    selectedLanguage = currentLang
                )
            )
        }
    }

    override fun onCleared() {
        val activeUid = activeSignedInUid()
        val ctx = appContextRef
        val pendingDelta = unsyncedForegroundSeconds
        unsyncedForegroundSeconds = 0L
        if (ctx != null && pendingDelta > 0L) {
            val dKey = lastTimerDateKey.ifBlank { ReferralConfig.todayCalendarDateKey() }
            com.example.SamajApplication.addPendingUnsyncedSeconds(ctx, dKey, pendingDelta)
        }
        if (activeUid.isNotBlank()) {
            writeUserPresenceToFirestore(uid = activeUid, isOnline = false, force = true)
        }
        isAppInForeground = false
        presenceHeartbeatJob?.cancel()
        presenceHeartbeatJob = null
        foregroundTimerJob?.cancel()
        foregroundTimerJob = null
        cancelOtpResendTimer(clearLastPhone = true)
        stopLiveFirestoreSync()
        billingManager?.release()
        billingManager = null
        webSocketManager.release()
        appContextRef = null
        CreatorDashboardLiveBridge.clear()
        UserPresenceLiveBridge.clear()
        OfficialAppLiveBridge.clear()
        ProPageDmLiveBridge.clear()
        FlagSecureLiveBridge.clearAll()
        super.onCleared()
    }

    // ========================================================================
    // NAVIGATION & LOGIN / ONBOARDING FLOW
    // ========================================================================
    fun selectTab(tab: MainTab) {
        val remoteCfg = _uiState.value.remoteUiConfig
        if (tab == MainTab.REELS && !remoteCfg.reelsEnabled) {
            _uiState.update { it.copy(
                statusBannerMessage = "रील्स सेवा अभी अस्थायी रूप से बंद है।"
            ) }
            return
        }
        if (tab == MainTab.SECURE_CHAT && !remoteCfg.chatEnabled) {
            _uiState.update { it.copy(
                statusBannerMessage = "चैट सेवा अभी अस्थायी रूप से बंद है।"
            ) }
            return
        }
        if (tab != MainTab.SECURE_CHAT && _uiState.value.activeChatRoomId != null) {
            activeChatMessagesJob?.cancel()
            activeChatMessagesJob = null
        }
        _uiState.update {
            it.copy(
                currentTab = tab,
                servicesA = it.servicesA.copy(
                                                            activeServiceModule = null
                ),
                loading = it.loading.copy(
                    selectedProfileTab = if (tab == MainTab.PROFILE_BIODATA) 0 else it.selectedProfileTab,
                    isEditingProfile = if (tab == MainTab.PROFILE_BIODATA) false else it.isEditingProfile
                ),
                chat = it.chat.copy(
                                                            activeChatRoomId = if (tab != MainTab.SECURE_CHAT) null else it.activeChatRoomId
                ),
                statusBannerMessage = null
            )
        }
    }

    fun toggleKeystoreFingerprintDialog(show: Boolean) {
        _uiState.update { it.copy(
            onboarding = it.onboarding.copy(
                                                showKeystoreFingerprintDialog = show
            )
        ) }
    }

    fun dismissLoginStatusToast() {
        _uiState.update { it.copy(
            loginStatusToastHindi = null
        ) }
    }

    fun toggleLoginScreen(show: Boolean) {
        _uiState.update {
            it.copy(
                auth = it.auth.copy(
                    isShowingLoginScreen = show,
                    isOtpStep = false,
                    isSendingOtp = false,
                    isVerifyingOtp = false
                ),
                loginError = null,
                loginStatusToastHindi = null
            )
        }
    }

    fun updateLoginPhone(phone: String) {
        val digitsOnly = phone.filter { it.isDigit() }.take(10)
        _uiState.update { it.copy(
            auth = it.auth.copy(
                    loginPhoneInput = digitsOnly
                ),
            loginError = null
        ) }
    }

    fun updateLoginOtp(otp: String) {
        val digitsOnly = otp.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(
            auth = it.auth.copy(
                    loginOtpInput = digitsOnly
                ),
            loginError = null
        ) }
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
                auth = it.auth.copy(
                                                            otpResendRemainingSeconds = seconds,
                    lastOtpSentPhone = phone
                )
            )
        }
        otpCountdownJob = viewModelScope.launch {
            for (remaining in seconds downTo 1) {
                _uiState.update { it.copy(
                    auth = it.auth.copy(
                                                                        otpResendRemainingSeconds = remaining
                    )
                ) }
                delay(1000L)
            }
            _uiState.update { it.copy(
                auth = it.auth.copy(
                                                            otpResendRemainingSeconds = 0
                )
            ) }
        }
    }

    private fun cancelOtpResendTimer(clearLastPhone: Boolean = false) {
        otpCountdownJob?.cancel()
        otpCountdownJob = null
        _uiState.update {
            it.copy(
                auth = it.auth.copy(
                                                            otpResendRemainingSeconds = 0,
                    lastOtpSentPhone = if (clearLastPhone) "" else it.lastOtpSentPhone
                )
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
                    auth = it.auth.copy(
                    isSendingOtp = false
                ),
                    loginError = "कृपया 6, 7, 8 या 9 से शुरू होने वाला मान्य 10 अंकों का भारतीय मोबाइल नंबर दर्ज करें।"
                )
            }
            return
        }

        // Strict global 60-second OTP cooldown (cannot be bypassed by alternating phone numbers)
        val remainingCooldown = _uiState.value.otpResendRemainingSeconds
        if (remainingCooldown > 0) {
            _uiState.update {
                it.copy(
                    auth = it.auth.copy(
                    isSendingOtp = false
                ),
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
                    auth = it.auth.copy(
                    isSendingOtp = false
                ),
                    loginError = "⛔ सुरक्षा सीमा: बहुत अधिक OTP अनुरोध भेजे गए हैं। कृपया $waitMinutes मिनट बाद प्रयास करें या Google से साइन-इन करें।"
                )
            }
            return
        }

        if (activity == null) {
            _uiState.update {
                it.copy(
                    auth = it.auth.copy(
                    loginPhoneInput = cleanPhone,
                    isSendingOtp = false,
                    isOtpStep = false
                ),
                    loginError = "⚠️ SMS OTP भेजने के लिए सक्रिय स्क्रीन आवश्यक है। कृपया पुनः प्रयास करें या Google से साइन-इन करें।"
                )
            }
            return
        }

        // Ensure FirebaseApp is initialized (default google-services or manual FirebaseOptions fallback)
        SamajApplication.ensureFirebaseInitialized(activity)

        _uiState.update {
            it.copy(
                auth = it.auth.copy(
                    loginPhoneInput = cleanPhone,
                    isSendingOtp = true
                ),
                onboarding = it.onboarding.copy(
                                                            isAdminLoginModeOnOtpScreen = false
                ),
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
                    _uiState.update { it.copy(
                        auth = it.auth.copy(
                                                                                    loginOtpInput = autoSmsCode
                        )
                    ) }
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
                        auth = it.auth.copy(
                    isSendingOtp = false,
                    isOtpStep = false
                ),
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
                        auth = it.auth.copy(
                    isSendingOtp = false,
                    isOtpStep = true,
                    firebaseVerificationId = verificationId
                ),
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
                    auth = it.auth.copy(
                    isSendingOtp = false,
                    isOtpStep = false
                ),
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
                    auth = it.auth.copy(
                    isVerifyingOtp = false
                ),
                    loginError = "कृपया मान्य 10 अंकों का भारतीय मोबाइल नंबर दर्ज करें।"
                )
            }
            return
        }
        if (cleanOtp.length != 6) {
            _uiState.update {
                it.copy(
                    auth = it.auth.copy(
                    isVerifyingOtp = false
                ),
                    loginError = "कृपया 6 अंकों का ओटीपी दर्ज करें"
                )
            }
            return
        }

        val verificationId = _uiState.value.firebaseVerificationId
        if (verificationId.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    auth = it.auth.copy(
                    isVerifyingOtp = false,
                    isOtpStep = false,
                    loginOtpInput = ""
                ),
                    loginError = "⛔ OTP सत्र समाप्त हो गया है या अमान्य है। कृपया पहले नया OTP मँगवाएँ।"
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                auth = it.auth.copy(
                    isVerifyingOtp = true
                ),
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
                    auth = it.auth.copy(
                    isVerifyingOtp = false
                ),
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
                                    auth = it.auth.copy(
                    isVerifyingOtp = false
                ),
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
                                auth = it.auth.copy(
                    isVerifyingOtp = false,
                    firebaseVerificationId = if (exceededAttempts) null else it.firebaseVerificationId,
                    loginOtpInput = if (exceededAttempts) "" else it.loginOtpInput
                ),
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
                    auth = it.auth.copy(
                    isVerifyingOtp = false
                ),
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
            val hasCachedProfile = loadCachedUserProfileSummary(appContextRef, firebaseUid) != null
            val showLoadingNow = shouldGate && !hasCachedProfile
            it.copy(
                currentUser = updatedMember,
                auth = it.auth.copy(
                    isShowingLoginScreen = false,
                    isOtpStep = false,
                    isSendingOtp = false,
                    isVerifyingOtp = false,
                    firebaseAuthUid = firebaseUid,
                    firebaseAuthPhoneOrEmail = formattedPhone.ifBlank { "+91$phone" },
                    isCurrentAuthPhoneVerified = true
                ),
                onboarding = it.onboarding.copy(
                                                            isAdminLoginModeOnOtpScreen = false,
                    hasJustCompletedOtpLogin = shouldGate,
                    isFetchingUserProfileAfterAuth = showLoadingNow,
                    userProfileFetchFailed = false,
                    userProfileFetchErrorHindi = null,
                    isMandatoryBioDataGateActive = false,
                    showPostLoginBioDataModal = false,
                    bioDataValidationError = null
                ),
                adminControl = it.adminControl.copy(
                                                            isAdminLoggedIn = hasAdminAccess || it.isAdminLoggedIn,
                    isShowingAdminDashboard = hasAdminAccess,
                    adminRole = resolvedRole,
                    adminState = resolvedState,
                    adminDistrict = resolvedDistrict
                ),
                loginError = null,
                loginStatusToastHindi = toastHindi,
                statusBannerMessage = when {
            matchedCoordinator != null -> "👑 जय माता जसमा! ${resolvedRole.hindiBadge} (${matchedCoordinator.leaderNameHindi}) पैनल में आपका स्वागत है।"
            else -> toastHindi
        }
            )
        }
        maybeTriggerReferralPopupDirectly()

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
        logAnalyticsEvent(
            name = "user_login",
            params = mapOf(
                "method" to "phone_otp",
                "role" to resolvedRole.name
            )
        )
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
            val hasCachedProfile = loadCachedUserProfileSummary(appContextRef, uid) != null
            state.copy(
                currentUser = updatedMember,
                auth = state.auth.copy(
                    isShowingLoginScreen = false,
                    isOtpStep = false,
                    isSendingOtp = false,
                    isVerifyingOtp = false,
                    firebaseAuthUid = uid,
                    firebaseAuthPhoneOrEmail = email ?: uid,
                    isCurrentAuthPhoneVerified = false
                ),
                onboarding = state.onboarding.copy(
                                                            isAdminLoginModeOnOtpScreen = false,
                    hasJustCompletedOtpLogin = shouldGate,
                    isFetchingUserProfileAfterAuth = shouldGate && !hasCachedProfile,
                    userProfileFetchFailed = false,
                    userProfileFetchErrorHindi = null,
                    isMandatoryBioDataGateActive = false,
                    showPostLoginBioDataModal = false,
                    bioDataValidationError = null
                ),
                loginError = null,
                statusBannerMessage = "✅ Google अकाउंट (${email ?: updatedName}) से सफलतापूर्वक साइन-इन हो गया!"
            )
        }
        maybeTriggerReferralPopupDirectly()
        if (shouldGate) {
            checkAndFetchUserProfileAfterAuth(uid, forceRefresh = true)
        }
        logAnalyticsEvent(
            name = "user_login",
            params = mapOf(
                "method" to "google",
                "role" to AdminRole.NONE.name
            )
        )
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
                        state.copy(
                            adminControl = state.adminControl.copy(
                                                                                                isShowingAdminDashboard = false
                            )
                        )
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

    private fun applyResolvedUserProfileState(
        uid: String,
        profile: SamajMember?,
        persistToPrefs: Boolean
    ) {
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
        if (persistToPrefs && profile != null) {
            saveCachedUserProfileSummary(appContextRef, resolvedUser)
        }
        _uiState.update { state ->
            val hasAdmin = state.isShowingAdminDashboard || state.adminRole == AdminRole.SUPER_ADMIN
            val gateActive = !hasAdmin && !isComplete
            com.example.ui.components.SafeAdManager.isBioDataGateBlocked = gateActive
            state.copy(
                currentUser = if (state.isSavingBioData) state.currentUser else resolvedUser,
                onboarding = state.onboarding.copy(
                    isFetchingUserProfileAfterAuth = false,
                    userProfileFetchFailed = false,
                    userProfileFetchErrorHindi = null,
                    isMandatoryBioDataGateActive = gateActive,
                    showPostLoginBioDataModal = gateActive,
                    hasJustCompletedOtpLogin = gateActive
                ),
                auth = state.auth.copy(
                    isCurrentAuthPhoneVerified = isPhoneVerified,
                    firebaseAuthUid = uid
                )
            )
        }
        checkAndTriggerReferralPopupIfNeeded()
    }

    /**
     * रेफ़र और कमाएँ पॉपअप को ऐप रीओपन या अपडेट पर (वर्जन 1.0.38) स्वतः ट्रिगर करता है,
     * बशर्ते सुपर एडमिन किल-स्विच (disableReferralPopup) सक्रिय न हो।
     */
    private fun checkAndTriggerReferralPopupIfNeeded() {
        val cfg = com.example.ui.components.AppRuntimeConfigManager.getCurrentConfig()
        if (cfg.disableReferralPopup) return
        val uid = activeSignedInUid()
        if (uid.isBlank()) return
        val ctx = appContextRef
        if (ctx != null) {
            val prefs = ctx.getSharedPreferences("OadReferralPopupPrefs", android.content.Context.MODE_PRIVATE)
            val shown = prefs.getBoolean("referral_popup_shown_v1.0.38", false)
            if (!shown) {
                prefs.edit().putBoolean("referral_popup_shown_v1.0.38", true).apply()
                toggleReferralSheet(true)
            }
        } else {
            toggleReferralSheet(true)
        }
    }

    private fun maybeTriggerReferralPopupDirectly() {
        val cfg = com.example.ui.components.AppRuntimeConfigManager.getCurrentConfig()
        if (!cfg.disableReferralPopup) {
            toggleReferralSheet(true)
        }
    }

    private fun syncUserProfileFromServerSilently(uid: String, repo: FirebaseSamajRepository) {
        if (uid.isBlank()) return
        backgroundProfileSyncJob?.cancel()
        backgroundProfileSyncJob = viewModelScope.launch(Dispatchers.IO) {
            val result = repo.fetchUserProfileFromServerWithTimeout(
                uid = uid,
                timeoutMs = FirebaseSamajRepository.PROFILE_SERVER_TIMEOUT_MS
            )
            if (result.isSuccess) {
                val serverProfile = result.getOrNull()
                if (serverProfile != null) {
                    applyResolvedUserProfileState(uid = uid, profile = serverProfile, persistToPrefs = true)
                }
            }
        }
    }

    fun forceDismissProfileLoadingOnTimeout() {
        val stateNow = _uiState.value
        if (!stateNow.isFetchingUserProfileAfterAuth && !stateNow.userProfileFetchFailed) return
        val uid = activeSignedInUid()
        if (uid.isNotBlank()) {
            bioDataGateCheckedUid = uid
        }
        com.example.SamajApplication.markTemporarySlowServerWindow(appContextRef)
        val hasAdmin = stateNow.isShowingAdminDashboard || stateNow.adminRole == AdminRole.SUPER_ADMIN
        val isComplete = isBioDataComplete(stateNow.currentUser)
        val gateActive = !hasAdmin && !isComplete
        com.example.ui.components.SafeAdManager.isBioDataGateBlocked = gateActive
        _uiState.update { st ->
            st.copy(
                onboarding = st.onboarding.copy(
                    isFetchingUserProfileAfterAuth = false,
                    userProfileFetchFailed = false,
                    userProfileFetchErrorHindi = null,
                    isMandatoryBioDataGateActive = gateActive,
                    showPostLoginBioDataModal = gateActive,
                    hasJustCompletedOtpLogin = gateActive
                )
            )
        }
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
                    adminControl = it.adminControl.copy(
                                                                        isShowingAdminDashboard = if (keepDashboardHidden) false else it.isShowingAdminDashboard
                    ),
                    onboarding = it.onboarding.copy(
                                                                        isFetchingUserProfileAfterAuth = false,
                        userProfileFetchFailed = false,
                        userProfileFetchErrorHindi = null,
                        isMandatoryBioDataGateActive = false,
                        showPostLoginBioDataModal = false
                    )
                )
            }
            return
        }

        // 1. INSTANT CACHE-FIRST CHECK (< 5ms): SharedPreferences local profile
        val prefsCached = loadCachedUserProfileSummary(appContextRef, uid)
        if (prefsCached != null) {
            bioDataGateCheckedUid = uid
            applyResolvedUserProfileState(uid = uid, profile = prefsCached, persistToPrefs = false)
            val repo = firebaseRepo ?: appContextRef?.let { runCatching { ensureRepo(it) }.getOrNull() }
            if (repo != null && repo.isFirebaseAvailable()) {
                syncUserProfileFromServerSilently(uid, repo)
            }
            return
        }

        // 2. No SharedPreferences yet: check Firestore Source.CACHE first (< 100ms), then max 4s Server timeout
        bioDataGateFetchJob?.cancel()
        bioDataGateFetchJob = viewModelScope.launch {
            val repo = firebaseRepo ?: appContextRef?.let { runCatching { ensureRepo(it) }.getOrNull() }
            if (repo == null || !repo.isFirebaseAvailable()) {
                com.example.SamajApplication.markTemporarySlowServerWindow(appContextRef)
                bioDataGateCheckedUid = uid
                val existingComplete = isBioDataComplete(_uiState.value.currentUser)
                applyResolvedUserProfileState(
                    uid = uid,
                    profile = if (existingComplete) _uiState.value.currentUser else null,
                    persistToPrefs = false
                )
                return@launch
            }

            // Fast Firestore offline disk cache check before showing any loading indicator
            val firestoreCached = repo.fetchUserProfileFromCache(uid)
            if (firestoreCached != null) {
                bioDataGateCheckedUid = uid
                applyResolvedUserProfileState(uid = uid, profile = firestoreCached, persistToPrefs = true)
                syncUserProfileFromServerSilently(uid, repo)
                return@launch
            }

            // First-time login with zero local cache: show loading up to 4 seconds max
            com.example.ui.components.SafeAdManager.isBioDataGateBlocked = true
            _uiState.update {
                it.copy(
                    onboarding = it.onboarding.copy(
                        isFetchingUserProfileAfterAuth = true,
                        userProfileFetchFailed = false,
                        userProfileFetchErrorHindi = null,
                        isMandatoryBioDataGateActive = false,
                        showPostLoginBioDataModal = false
                    ),
                    auth = it.auth.copy(
                        isShowingLoginScreen = false,
                        firebaseAuthUid = uid
                    )
                )
            }

            val result = repo.fetchUserProfileFromServerWithTimeout(
                uid = uid,
                timeoutMs = FirebaseSamajRepository.PROFILE_SERVER_TIMEOUT_MS
            )
            bioDataGateCheckedUid = uid
            if (result.isSuccess) {
                applyResolvedUserProfileState(uid = uid, profile = result.getOrNull(), persistToPrefs = true)
            } else {
                // 4s Timeout or network error: NEVER block indefinitely! Dismiss loading and open Bio-Data/Home
                // while continuing server sync silently in the background.
                com.example.SamajApplication.markTemporarySlowServerWindow(appContextRef)
                val currentMem = _uiState.value.currentUser.takeIf { it.uid == uid && isBioDataComplete(it) }
                applyResolvedUserProfileState(uid = uid, profile = currentMem, persistToPrefs = false)
                syncUserProfileFromServerSilently(uid, repo)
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

        _uiState.update { it.copy(
            onboarding = it.onboarding.copy(
                isSavingBioData = true,
                bioDataValidationError = null
            )
        ) }

        viewModelScope.launch {
            val ctx = appContextRef
            val repo = firebaseRepo ?: ctx?.let { runCatching { ensureRepo(it) }.getOrNull() }
            if (repo == null) {
                _uiState.update {
                    it.copy(
                        onboarding = it.onboarding.copy(
                            isSavingBioData = false,
                            bioDataValidationError = "सर्वर से संपर्क नहीं हो पा रहा है। कृपया पुनः प्रयास करें।"
                        )
                    )
                }
                return@launch
            }

            // Never persist a local content:// or file:// URI to Firestore.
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
                            onboarding = it.onboarding.copy(
                                isSavingBioData = false,
                                bioDataValidationError = "❌ प्रोफ़ाइल फोटो अपलोड नहीं हो सकी। कृपया इंटरनेट जांचें या दूसरी फोटो चुनें।"
                            )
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
                val rawDb = ctx?.let { runCatching { FirebaseSamajRepository.getFirestoreInstance(it) }.getOrNull() }
                val autoRefCode = _uiState.value.referredByCode.trim()
                    .ifBlank { ctx?.let { com.example.SamajApplication.getPendingReferredByCode(it) }.orEmpty() }

                if (rawDb != null) {
                    val existingRefSnap = runCatching { rawDb.collection("referrals").document(uid).get().await() }.getOrNull()
                    if (existingRefSnap != null && existingRefSnap.exists()) {
                        runCatching {
                            rawDb.collection("referrals").document(uid)
                                .set(
                                    mapOf(
                                        "referredName" to currentMember.fullName.take(120),
                                        "referredPhone" to resolvedMobile,
                                        "referredLocation" to currentMember.formattedLocation.take(160),
                                        "profileCompleted" to true,
                                        "updatedAt" to FieldValue.serverTimestamp()
                                    ),
                                    SetOptions.merge()
                                ).await()
                        }
                    }
                }

                appContextRef?.let { ctxSafe ->
                    com.example.utils.AppAnalyticsTracker.trackNewSignup(ctxSafe, uid)
                }
                logAnalyticsEvent(
                    name = "profile_completed",
                    params = mapOf(
                        "state" to currentMember.state.take(40),
                        "district" to currentMember.district.take(40),
                        "area_type" to currentMember.areaType.name
                    )
                )
                bioDataGateCheckedUid = uid
                com.example.ui.components.SafeAdManager.isBioDataGateBlocked = false
                saveCachedUserProfileSummary(appContextRef, currentMember)
                _uiState.update {
                    it.copy(
                        currentUser = currentMember,
                        referral = it.referral.copy(
                            uiFlags = it.referral.uiFlags.copy(
                                showPostProfileReferralCodePrompt = false
                            )
                        ),
                        onboarding = it.onboarding.copy(
                            isSavingBioData = false,
                            isMandatoryBioDataGateActive = false,
                            showPostLoginBioDataModal = false,
                            hasJustCompletedOtpLogin = false,
                            bioDataValidationError = null
                        ),
                        statusBannerMessage = "✅ आपका बायो-डेटा सफलतापूर्वक सहेज लिया गया! जय माता जसमा 🙏"
                    )
                }
                if (_uiState.value.referredByCode.isBlank() && autoRefCode.isNotBlank()) {
                    applyReferralCodeIfEligible(rawCode = autoRefCode, isManualEntry = false)
                }
                checkAndCreditStage1ReferralReward(
                    uid = uid,
                    fullName = currentMember.fullName,
                    phone = resolvedMobile,
                    location = currentMember.formattedLocation
                )
                checkAndBindDeviceGenderHistory(
                    uid = uid,
                    gender = currentMember.genderStr,
                    phone = resolvedMobile
                )
            } else {
                _uiState.update {
                    it.copy(
                        onboarding = it.onboarding.copy(
                            isSavingBioData = false,
                            bioDataValidationError = "❌ सहेजने में विफल: ${result.exceptionOrNull()?.localizedMessage ?: "कृपया पुनः प्रयास करें"}"
                        )
                    )
                }
            }
        }
    }

    private fun isBioDataIncomplete(member: SamajMember): Boolean = !isBioDataComplete(member)

    fun onGoogleSignInError(errorHindi: String) {
        pendingOpenAdminDashboardAfterAuth = false
        _uiState.update {
            it.copy(
                onboarding = it.onboarding.copy(
                                                            isAuthenticatingAdminEmail = false
                ),
                loginError = "⚠️ Google Sign-In: $errorHindi"
            )
        }
    }

    fun resetOtpStep() {
        _uiState.update {
            it.copy(
                auth = it.auth.copy(
                    isOtpStep = false,
                    isSendingOtp = false,
                    isVerifyingOtp = false,
                    loginOtpInput = ""
                ),
                onboarding = it.onboarding.copy(
                                                            isAdminLoginModeOnOtpScreen = false
                ),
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
                onboarding = it.onboarding.copy(
                    isAdminLoginModeOnOtpScreen = false,
                    showAdminEmailLoginDialog = true
                ),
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
        _uiState.update { it.copy(
            onboarding = it.onboarding.copy(
                    adminLoginEmailInput = email
                ),
            adminEmailAuthError = null
        ) }
    }

    fun setAdminLoginPassword(password: String) {
        _uiState.update { it.copy(
            onboarding = it.onboarding.copy(
                    adminLoginPasswordInput = password
                ),
            adminEmailAuthError = null
        ) }
    }

    fun setShowAdminEmailLoginDialog(show: Boolean) {
        if (!show) {
            pendingOpenAdminDashboardAfterAuth = false
        }
        _uiState.update {
            it.copy(
                onboarding = it.onboarding.copy(
                    showAdminEmailLoginDialog = show,
                    isAuthenticatingAdminEmail = if (!show) false else it.isAuthenticatingAdminEmail,
                    adminLoginEmailInput = "",
                    adminLoginPasswordInput = ""
                ),
                adminEmailAuthError = null
            )
        }
    }

    fun dismissAdminEmailAuthError() {
        _uiState.update { it.copy(
            adminEmailAuthError = null
        ) }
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
            appContextRef = context.applicationContext
            SamajApplication.ensureFirebaseInitialized(context)
        }
        val currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()
        val repo = if (context != null) runCatching { ensureRepo(context) }.getOrNull() else firebaseRepo
        if (currentUser == null || repo == null) {
            _uiState.update {
                it.copy(
                    onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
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
                    onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
                    adminEmailAuthError = "⛔ अस्वीकृत! यह Google खाता (${currentUser.email}) सुपर एडमिन के रूप में अधिकृत नहीं है। केवल अधिकृत सुपर एडमिन ही यह पैनल खोल सकते हैं।"
                )
            }
            return
        }

        _uiState.update { it.copy(
            onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = true
                ),
            adminEmailAuthError = null
        ) }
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
                                onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
                                adminEmailAuthError = "⛔ अस्वीकृत! यह खाता सुपर एडमिन के रूप में अधिकृत नहीं है।"
                            )
                        }
                    }
                }
                is AdminPrivilegeCheckResult.FirestoreReadError -> {
                    pendingOpenAdminDashboardAfterAuth = false
                    _uiState.update {
                        it.copy(
                            onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
                            adminEmailAuthError = checkResult.errorHindi
                        )
                    }
                }
                is AdminPrivilegeCheckResult.Unauthorized -> {
                    pendingOpenAdminDashboardAfterAuth = false
                    _uiState.update {
                        it.copy(
                            onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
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
                    onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
                    adminEmailAuthError = "⏳ सुरक्षा लॉक: बहुत अधिक विफल प्रयासों के कारण एडमिन लॉगिन ${remainingSec}s के लिए अस्थायी रूप से रोका गया है।"
                )
            }
            return
        }

        if (cleanEmail.isBlank()) {
            _uiState.update {
                it.copy(
                    onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
                    adminEmailAuthError = "कृपया अपना अधिकृत सुपर एडमिन ईमेल दर्ज करें।"
                )
            }
            return
        }

        val emailPattern = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        if (!emailPattern.matches(cleanEmail)) {
            _uiState.update {
                it.copy(
                    onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
                    adminEmailAuthError = "कृपया सही ईमेल फॉर्मेट दर्ज करें (उदा. name@gmail.com)।"
                )
            }
            return
        }

        if (passwordInput.isBlank()) {
            _uiState.update {
                it.copy(
                    onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
                    adminEmailAuthError = "कृपया पासवर्ड दर्ज करें।"
                )
            }
            return
        }

        if (passwordInput.length < 6) {
            _uiState.update {
                it.copy(
                    onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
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
                    onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
                    adminEmailAuthError = "⛔ अस्वीकृत! यह ईमेल सुपर एडमिन के रूप में अधिकृत नहीं है। सामान्य सदस्य लॉगिन के लिए मुख्य स्क्रीन का उपयोग करें।"
                )
            }
            return
        }

        if (context != null) {
            appContextRef = context.applicationContext
            SamajApplication.ensureFirebaseInitialized(context)
        }

        val wasPreviouslySignedIn = runCatching { Firebase.auth.currentUser != null }.getOrDefault(false)
        pendingOpenAdminDashboardAfterAuth = true
        _uiState.update {
            it.copy(
                onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = true
                ),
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
                            onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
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
                            onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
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
                            onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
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
                                    onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false,
                    showAdminEmailLoginDialog = true
                ),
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
                                onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false,
                    showAdminEmailLoginDialog = true
                ),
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
                                onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false,
                    showAdminEmailLoginDialog = true
                ),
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
                        onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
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
                        onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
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
                        onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
                        adminEmailAuthError = msg
                    )
                }
            } catch (e: Exception) {
                pendingOpenAdminDashboardAfterAuth = false
                Log.e(TAG, "Super Admin email/password login failed", e)
                _uiState.update {
                    it.copy(
                        onboarding = it.onboarding.copy(
                    isAuthenticatingAdminEmail = false
                ),
                        adminEmailAuthError = "❌ सुपर एडमिन लॉगिन त्रुटि: ${e.localizedMessage ?: e.message ?: "कृपया इंटरनेट और क्रेडेंशियल जाँचें"}"
                    )
                }
            }
        }
    }

    private fun _grantSuperAdminSession(
        adminIdentifier: String,
        role: AdminRole = AdminRole.SUPER_ADMIN,
        stateHindi: String = SuperAdminSessionPayload.ALL_INDIA_LABEL,
        districtHindi: String = SuperAdminSessionPayload.ALL_DISTRICTS_LABEL,
        message: String
    ) {
        cancelOtpResendTimer(clearLastPhone = true)
        adminFailedLoginAttempts = 0
        adminLoginLockedUntilMillis = 0L
        val currentUid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
        val payload = SuperAdminSessionPayload(
            adminIdentifier = adminIdentifier,
            role = role,
            stateHindi = stateHindi,
            districtHindi = districtHindi,
            currentUid = currentUid,
            message = message
        )
        setAdminExitedToUserApp(exited = false, uid = currentUid)
        _uiState.update { state -> SuperAdminSessionHelper.applySessionGrant(state, payload) }
        logAnalyticsEvent(
            name = "user_login",
            params = mapOf(
                "method" to "admin",
                "role" to payload.effectiveRole.name
            )
        )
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
        val isSuperAdmin = SuperAdminSessionHelper.isAuthorizedSuperAdmin(
            isAdminLoggedIn = _uiState.value.isAdminLoggedIn,
            adminRole = _uiState.value.adminRole,
            authUid = currentAuthUid,
            authEmail = currentAuthEmail,
            authorizedUid = AUTHORIZED_SUPER_ADMIN_UID,
            authorizedEmail = AUTHORIZED_SUPER_ADMIN_EMAIL
        )
        if (!isSuperAdmin) {
            Log.w("SamajViewModel", "Unauthorized attempt to switch admin hierarchy role")
            return
        }
        val payload = AdminRoleSwitchPayload(
            role = role,
            stateHindi = stateHindi,
            districtHindi = districtHindi
        )
        _uiState.update { state -> SuperAdminSessionHelper.applyRoleSwitch(state, payload) }
    }

    fun setShowAdminDashboard(show: Boolean) {
        val currentAuthUid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
        val currentAuthEmail = runCatching { Firebase.auth.currentUser?.email?.trim()?.lowercase() }.getOrNull()
        if (!show) {
            setAdminExitedToUserApp(exited = true, uid = currentAuthUid)
            _uiState.update { state ->
                SuperAdminSessionHelper.applyDashboardVisibility(state, show = false, isAuthorized = false)
            }
            return
        }
        val currentState = _uiState.value
        val isAuthorized = SuperAdminSessionHelper.isAuthorizedForDashboard(
            isAdminLoggedIn = currentState.isAdminLoggedIn,
            adminRole = currentState.adminRole,
            authUid = currentAuthUid,
            authEmail = currentAuthEmail,
            authorizedUid = AUTHORIZED_SUPER_ADMIN_UID,
            authorizedEmail = AUTHORIZED_SUPER_ADMIN_EMAIL
        )
        if (isAuthorized) {
            setAdminExitedToUserApp(exited = false, uid = currentAuthUid)
        }
        _uiState.update { state ->
            SuperAdminSessionHelper.applyDashboardVisibility(state, show = true, isAuthorized = isAuthorized)
        }
    }

    fun logoutSuperAdmin() {
        setAdminExitedToUserApp(exited = false)
        _uiState.update { state -> SuperAdminSessionHelper.applyAdminLogout(state) }
    }

    fun selectAdminTab(tabIndex: Int) {
        _uiState.update { it.copy(
            adminControl = it.adminControl.copy(
                                                selectedAdminTab = tabIndex.coerceIn(0, 5)
            )
        ) }
    }

    fun selectEnterpriseSectionFilter(filterIndex: Int) {
        _uiState.update { it.copy(
            adminControl = it.adminControl.copy(
                                                selectedEnterpriseSectionFilter = filterIndex.coerceIn(0, 6)
            )
        ) }
    }

    // ========================================================================
    // HISTORY & KNOWLEDGE HUB ACTIONS (103-GEN LINEAGE + MAA JASMA)
    // ========================================================================
    fun selectHistorySection(index: Int) {
        _uiState.update { it.copy(
            historyAndBlueTick = it.historyAndBlueTick.copy(
                                                selectedHistorySection = index
            )
        ) }
    }

    fun updateLineageSearchQuery(query: String) {
        _uiState.update { it.copy(
            historyAndBlueTick = it.historyAndBlueTick.copy(
                                                lineageSearchQuery = query
            )
        ) }
    }

    fun selectLineageEraFilter(era: LineageEraPart?) {
        _uiState.update { state ->
            val updatedExpanded = if (era != null) state.expandedLineageEras + era else LineageEraPart.entries.toSet()
            state.copy(
                historyAndBlueTick = state.historyAndBlueTick.copy(
                                                            selectedLineageEra = era,
                    expandedLineageEras = updatedExpanded
                )
            )
        }
    }

    fun toggleLineageEraExpanded(era: LineageEraPart) {
        _uiState.update { state ->
            val current = state.expandedLineageEras
            val next = if (era in current) current - era else current + era
            state.copy(
                historyAndBlueTick = state.historyAndBlueTick.copy(
                                                            expandedLineageEras = next
                )
            )
        }
    }

    fun adjustReaderFontScale(delta: Float) {
        _uiState.update {
            val next = (it.readerFontScale + delta).coerceIn(0.85f, 1.45f)
            it.copy(
                historyAndBlueTick = it.historyAndBlueTick.copy(
                                                            readerFontScale = next
                )
            )
        }
    }

    fun openChapterDialog(chapter: HistoryChapter?) {
        _uiState.update { it.copy(
            activeChapterDialog = chapter
        ) }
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
                directory = it.directory.copy(
                                                            filterAreaType = areaType,
                    filterTehsilOrCity = null,
                    filterVillage = null
                )
            )
        }
        scheduleDebouncedDirectoryFilter(debounceMs = 0L)
    }

    fun setDirectoryStateFilter(state: String?) {
        _uiState.update {
            it.copy(
                directory = it.directory.copy(
                                                            filterState = state,
                    filterDistrict = null,
                    filterTehsilOrCity = null,
                    filterVillage = null
                )
            )
        }
        scheduleDebouncedDirectoryFilter(debounceMs = 0L)
    }

    fun setDirectoryDistrictFilter(district: String?) {
        _uiState.update {
            it.copy(
                directory = it.directory.copy(
                                                            filterDistrict = district,
                    filterTehsilOrCity = null,
                    filterVillage = null
                )
            )
        }
        scheduleDebouncedDirectoryFilter(debounceMs = 0L)
    }

    fun setDirectoryTehsilFilter(tehsilOrCity: String?) {
        _uiState.update {
            it.copy(
                directory = it.directory.copy(
                                                            filterTehsilOrCity = tehsilOrCity,
                    filterVillage = null
                )
            )
        }
        scheduleDebouncedDirectoryFilter(debounceMs = 0L)
    }

    fun setDirectoryVillageFilter(village: String?) {
        _uiState.update { it.copy(
            directory = it.directory.copy(
                                                filterVillage = village
            )
        ) }
        scheduleDebouncedDirectoryFilter(debounceMs = 0L)
    }

    fun setDirectorySearchQuery(query: String) {
        _uiState.update { it.copy(
            directory = it.directory.copy(
                                                searchQuery = query
            )
        ) }
        scheduleDebouncedDirectoryFilter(debounceMs = 250L)
    }

    fun clearDirectoryFilters() {
        _uiState.update {
            it.copy(
                directory = it.directory.copy(
                                                            filterAreaType = null,
                    filterState = null,
                    filterDistrict = null,
                    filterTehsilOrCity = null,
                    filterVillage = null,
                    searchQuery = ""
                )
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
        _uiState.update { it.copy(
            selectedMemberBioModal = member
        ) }
    }

    // ========================================================================
    // SECURE CHAT & GROUP MESSAGING ACTIONS
    // ========================================================================
    fun selectChatSubTab(index: Int) {
        _uiState.update { it.copy(
            chat = it.chat.copy(
                                                selectedChatSubTab = index
            )
        ) }
    }

    fun focusPostById(postId: String?) {
        _uiState.update { it.copy(
            feedContent = it.feedContent.copy(
                                                focusedPostId = postId
            )
        ) }
    }

    fun focusReelById(reelId: String?) {
        _uiState.update { it.copy(
            feedContent = it.feedContent.copy(
                                                focusedReelId = reelId
            )
        ) }
    }

    fun handleNotificationDeepLink(type: String, targetId: String) {
        if (targetId.isBlank() && !type.trim().equals(SamajNotificationHelper.TYPE_REEL_UPLOAD_QUEUE, ignoreCase = true)) return
        when (type.trim().uppercase()) {
            SamajNotificationHelper.TYPE_CHAT -> {
                _uiState.update {
                    it.copy(
                        currentTab = MainTab.SECURE_CHAT,
                        loading = it.loading.copy(
                                                                                    showSettingsScreen = false
                        ),
                        adminControl = it.adminControl.copy(
                                                                                    isShowingAdminDashboard = false
                        ),
                        servicesA = it.servicesA.copy(
                                                                                    activeServiceModule = null
                        ),
                        chat = it.chat.copy(
                                                                                    selectedChatSubTab = 0,
                            activeChatRoomId = targetId
                        )
                    )
                }
                openChatRoom(targetId)
            }
            SamajNotificationHelper.TYPE_GROUP_CHAT -> {
                _uiState.update {
                    it.copy(
                        currentTab = MainTab.SECURE_CHAT,
                        loading = it.loading.copy(
                                                                                    showSettingsScreen = false
                        ),
                        adminControl = it.adminControl.copy(
                                                                                    isShowingAdminDashboard = false
                        ),
                        servicesA = it.servicesA.copy(
                                                                                    activeServiceModule = null
                        ),
                        chat = it.chat.copy(
                                                                                    selectedChatSubTab = 1,
                            activeChatRoomId = targetId
                        )
                    )
                }
                openChatRoom(targetId)
            }
            SamajNotificationHelper.TYPE_POST -> {
                _uiState.update {
                    it.copy(
                        currentTab = MainTab.HOME_HISTORY,
                        loading = it.loading.copy(
                                                                                    showSettingsScreen = false
                        ),
                        adminControl = it.adminControl.copy(
                                                                                    isShowingAdminDashboard = false
                        ),
                        servicesA = it.servicesA.copy(
                                                                                    activeServiceModule = null
                        ),
                        feedContent = it.feedContent.copy(
                                                                                    homeFeedMode = 0,
                            focusedPostId = targetId
                        )
                    )
                }
            }
            SamajNotificationHelper.TYPE_REEL,
            SamajNotificationHelper.TYPE_REEL_UPLOAD_QUEUE -> {
                val isQueueLink = type.trim().equals(SamajNotificationHelper.TYPE_REEL_UPLOAD_QUEUE, ignoreCase = true)
                _uiState.update {
                    it.copy(
                        currentTab = MainTab.REELS,
                        loading = it.loading.copy(
                            showSettingsScreen = false
                        ),
                        adminControl = it.adminControl.copy(
                            isShowingAdminDashboard = false
                        ),
                        servicesA = it.servicesA.copy(
                            activeServiceModule = null
                        ),
                        feedContent = it.feedContent.copy(
                            focusedReelId = if (isQueueLink) null else targetId
                        )
                    )
                }
            }
        }
    }

    fun openChatRoom(chatId: String?) {
        _uiState.update { it.copy(
            chat = it.chat.copy(
                                                activeChatRoomId = chatId
            )
        ) }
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
                        state.copy(
                            chat = state.chat.copy(
                                                                                                chatRooms = updatedRooms
                            )
                        )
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
                    chat = it.chat.copy(
                                                                        selectedChatSubTab = 0,
                        activeChatRoomId = existingRoom.chatId
                    ),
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
                    currentTab = MainTab.SECURE_CHAT,
                    chat = it.chat.copy(
                                                                        chatRooms = listOf(newRoom) + it.chatRooms,
                        selectedChatSubTab = 0,
                        activeChatRoomId = newRoomId
                    ),
                    servicesA = it.servicesA.copy(
                                                                        activeServiceModule = null
                    ),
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
                    servicesA = it.servicesA.copy(
                                                                        activeServiceModule = null
                    ),
                    chat = it.chat.copy(
                                                                        selectedChatSubTab = 0,
                        activeChatRoomId = existingRoom.chatId
                    ),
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
                    currentTab = MainTab.SECURE_CHAT,
                    chat = it.chat.copy(
                                                                        chatRooms = listOf(newRoom) + it.chatRooms,
                        selectedChatSubTab = 0,
                        activeChatRoomId = roomId
                    ),
                    servicesA = it.servicesA.copy(
                                                                        activeServiceModule = null
                    ),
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
                    servicesA = it.servicesA.copy(
                                                                        activeServiceModule = null
                    ),
                    chat = it.chat.copy(
                                                                        selectedChatSubTab = 0,
                        activeChatRoomId = existingRoom.chatId
                    )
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
                    currentTab = MainTab.SECURE_CHAT,
                    chat = it.chat.copy(
                                                                        chatRooms = listOf(newRoom) + it.chatRooms,
                        selectedChatSubTab = 0,
                        activeChatRoomId = roomId
                    ),
                    servicesA = it.servicesA.copy(
                                                                        activeServiceModule = null
                    )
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
            state.copy(
                chat = state.chat.copy(
                                                            chatRooms = updatedRooms
                )
            )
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
            _uiState.update { it.copy(
                statusBannerMessage = "⚠️ कृपया पहले लॉगिन करें।"
            ) }
            return
        }

        val cleanCaption = sanitizeProfanity(
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(caption)
        )
        val isGroup = _uiState.value.activeChatRoom?.type == ChatRoomType.REGIONAL_GROUP

        _uiState.update {
            it.copy(
                adMobMedia = it.adMobMedia.copy(
                                                            isUploadingChatMedia = true
                ),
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
                            adMobMedia = it.adMobMedia.copy(
                                                                                                isUploadingChatMedia = false
                            ),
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
                            adMobMedia = it.adMobMedia.copy(
                                                                                                isUploadingChatMedia = false
                            ),
                            statusBannerMessage = "⚠️ मीडिया संदेश सहेजने में त्रुटि: ${err.localizedMessage ?: "पुनः प्रयास करें"}"
                        )
                    }
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        adMobMedia = it.adMobMedia.copy(
                                                                                    isUploadingChatMedia = false
                        ),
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
                it.copy(
                    statusBannerMessage = "⚠️ केवल प्रदेश एडमिन, ज़िला एडमिन या सुपर एडमिन ही नया राज्य/ज़िला ग्रुप बना सकते हैं।"
                )
            }
            return
        }
        val cleanScope = if (scopeType.equals("STATE", ignoreCase = true)) "STATE" else "DISTRICT"
        val cleanState = stateName.trim()
        val cleanDistrict = if (cleanScope == "DISTRICT") districtName.trim() else ""
        if (cleanState.isBlank() || (cleanScope == "DISTRICT" && cleanDistrict.isBlank())) {
            _uiState.update {
                it.copy(
                    statusBannerMessage = "कृपया ग्रुप बनाने के लिए मान्य राज्य और ज़िला दर्ज करें।"
                )
            }
            return
        }
        val repo = firebaseRepo
        val uid = state.firebaseAuthUid ?: state.currentUser.uid
        if (repo == null || uid.isBlank()) {
            _uiState.update { it.copy(
                statusBannerMessage = "कृपया पहले साइन-इन करें।"
            ) }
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
                    it.copy(
                        statusBannerMessage = "ग्रुप बनाने में त्रुटि: ${err.localizedMessage ?: "Firestore अनुमति जाँचें"}"
                    )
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
                        chat = it.chat.copy(
                                                                                    activeChatRoomId = if (it.activeChatRoomId == roomId) null else it.activeChatRoomId
                        ),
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
            _uiState.update { it.copy(
                statusBannerMessage = "कॉलिंग सेवा अभी अस्थायी रूप से बंद है।"
            ) }
            return
        }
        val myUid = state.firebaseAuthUid ?: state.currentUser.uid
        if (myUid.isBlank()) {
            _uiState.update { it.copy(
                statusBannerMessage = "कॉल शुरू करने के लिए कृपया साइन-इन करें।"
            ) }
            return
        }
        if (member.uid == myUid) {
            _uiState.update { it.copy(
                statusBannerMessage = "आप स्वयं को कॉल नहीं कर सकते।"
            ) }
            return
        }
        val repo = firebaseRepo
        if (repo == null) {
            _uiState.update { it.copy(
                statusBannerMessage = "लाइव कॉल सेवा अभी तैयार नहीं है। कृपया पुनः प्रयास करें।"
            ) }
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
                chat = it.chat.copy(
                                                            activeCallSession = draftSession,
                    incomingCallSession = null,
                    activeCallSignals = emptyList()
                ),
                selectedMemberBioModal = null
            )
        }
        viewModelScope.launch(safeSyncExceptionHandler) {
            repo.initiateCall(draftSession).onSuccess { liveSession ->
                _uiState.update { it.copy(
                    chat = it.chat.copy(
                                                                        activeCallSession = liveSession
                    )
                ) }
                observeLiveActiveCall(liveSession.callId, myUid)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        chat = it.chat.copy(
                                                                                    activeCallSession = null,
                            activeCallSignals = emptyList()
                        ),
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
            _uiState.update { it.copy(
                statusBannerMessage = "सदस्य विवरण उपलब्ध नहीं है — कॉल शुरू नहीं हो सकी।"
            ) }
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
            _uiState.update { it.copy(
                statusBannerMessage = "ग्रुप कॉल सेवा अभी अस्थायी रूप से बंद है।"
            ) }
            return
        }
        val myUid = state.firebaseAuthUid ?: state.currentUser.uid
        val repo = firebaseRepo
        if (myUid.isBlank() || repo == null) {
            _uiState.update { it.copy(
                statusBannerMessage = "ग्रुप कॉल के लिए कृपया साइन-इन करें।"
            ) }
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
                    chat = it.chat.copy(
                                                                        activeCallSession = joinedLocal,
                        incomingCallSession = null,
                        activeCallSignals = emptyList()
                    )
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
                                chat = it.chat.copy(
                                                                                                            activeCallSession = null,
                                    activeCallSignals = emptyList()
                                ),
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
        _uiState.update { it.copy(
            chat = it.chat.copy(
                                                activeCallSession = draftGroupCall,
                incomingCallSession = null,
                activeCallSignals = emptyList()
            )
        ) }
        viewModelScope.launch(safeSyncExceptionHandler) {
            repo.initiateCall(draftGroupCall).onSuccess { liveSession ->
                _uiState.update { it.copy(
                    chat = it.chat.copy(
                                                                        activeCallSession = liveSession
                    )
                ) }
                observeLiveActiveCall(liveSession.callId, myUid)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        chat = it.chat.copy(
                                                                                    activeCallSession = null,
                            activeCallSignals = emptyList()
                        ),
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
                    chat = s.chat.copy(
                                                                        activeCallSession = cur.copy(
                status = CallStatus.CONNECTED,
                connectedAtMillis = if (cur.connectedAtMillis > 0L) cur.connectedAtMillis else System.currentTimeMillis()
            )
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
                chat = it.chat.copy(
                                                            activeCallSession = connectedLocal,
                    incomingCallSession = null,
                    activeCallSignals = emptyList()
                )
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
                            chat = it.chat.copy(
                                                                                                activeCallSession = null,
                                activeCallSignals = emptyList()
                            ),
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
                    chat = it.chat.copy(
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
                )
            }
            observeLiveActiveCall(loaded.callId, myUid)
            repo.acceptOrJoinCall(loaded.callId, myUid, myName, loaded.callType)
                .onFailure {
                    appContextRef?.let { SamajCallForegroundService.stopCallService(it) }
                    activeCallJob?.cancel()
                    activeCallSignalsJob?.cancel()
                    _uiState.update { st -> st.copy(
                        chat = st.chat.copy(
                                                                                    activeCallSession = null,
                            activeCallSignals = emptyList()
                        )
                    ) }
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
        _uiState.update { it.copy(
            chat = it.chat.copy(
                                                incomingCallSession = null,
                activeCallSignals = emptyList()
            )
        ) }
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
        _uiState.update { it.copy(
            chat = it.chat.copy(
                                                incomingCallSession = null
            )
        ) }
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
        _uiState.update { it.copy(
            chat = it.chat.copy(
                                                activeCallSession = null,
                incomingCallSession = null,
                activeCallSignals = emptyList()
            )
        ) }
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
                _uiState.update { it.copy(
                    chat = it.chat.copy(
                                                                        activeCallSignals = signals
                    )
                ) }
            }
        }

        activeCallJob = launchSafeSync {
            repo.observeActiveCall(callId, currentUid).collect { liveCall ->
                if (liveCall == null) {
                    appContextRef?.let { SamajCallForegroundService.stopCallService(it) }
                    activeCallSignalsJob?.cancel()
                    activeCallSignalsJob = null
                    _uiState.update { it.copy(
                        chat = it.chat.copy(
                                                                                    activeCallSession = null,
                            activeCallSignals = emptyList()
                        )
                    ) }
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
                    currentState.copy(
                        chat = currentState.chat.copy(
                                                                                    activeCallSession = resolvedCall
                        )
                    )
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
                                chat = state.chat.copy(
                                                                                                            activeCallSession = null,
                                    activeCallSignals = emptyList()
                                ),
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
                loading = it.loading.copy(
                    selectedProfileTab = tabIndex,
                    isEditingProfile = (tabIndex == 2)
                ),
                statusBannerMessage = null
            )
        }
    }

    fun setEditingProfile(editing: Boolean) {
        _uiState.update {
            it.copy(
                loading = it.loading.copy(
                    isEditingProfile = editing,
                    selectedProfileTab = if (editing) 2 else if (it.selectedProfileTab == 2) 0 else it.selectedProfileTab
                ),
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
                directory = current.directory.copy(
                                                            allMembers = updatedDirectory
                ),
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
                saveCachedUserProfileSummary(appContextRef, finalUser)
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
                        directory = state.directory.copy(
                                                                                    allMembers = state.allMembers.map { m -> if (m.uid == finalUser.uid) finalUser else m }
                        ),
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
                    onboarding = it.onboarding.copy(
                                                                        bioDataValidationError = phoneValidationError
                    ),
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
                directory = current.directory.copy(
                                                            allMembers = updatedDirectory
                ),
                servicesB = current.servicesB.copy(
                                                            bloodDonors = updatedDonors
                ),
                loading = current.loading.copy(
                    isEditingProfile = false,
                    selectedProfileTab = 1
                ),
                onboarding = current.onboarding.copy(
                                                            showPostLoginBioDataModal = false,
                    hasJustCompletedOtpLogin = false,
                    bioDataValidationError = null
                ),
                statusBannerMessage = if (existingLockedGender == MemberGender.UNSPECIFIED && effectiveGenderLocked) {
            "✅ प्रोफाइल सहेजा गया और जेंडर (${effectiveGender.shortLabel}) सुरक्षित रूप से लॉक हो गया है!"
        } else {
            "✅ आपका प्रोफाइल, मोबाइल नंबर और लोकेशन रियल-टाइम में अपडेट हो गया है!"
        }
            )
        }
        maybeTriggerReferralPopupDirectly()
        saveCachedUserProfileSummary(appContextRef, updatedUser)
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
                checkAndCreditStage1ReferralReward(
                    uid = uid,
                    fullName = updatedUser.fullName,
                    phone = resolvedPhone,
                    location = updatedUser.formattedLocation
                )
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
            _uiState.update { it.copy(
                onboarding = it.onboarding.copy(
                                                            bioDataValidationError = "⛔ बायो-डाटा सहेजने के लिए कृपया पहले लॉगिन करें।"
                )
            ) }
            return
        }
        val current = _uiState.value.currentUser
        val phoneErr = com.example.ui.components.MobileNumberValidator.validateErrorMessage(phoneNumber)
        if (phoneErr != null) {
            _uiState.update { it.copy(
                onboarding = it.onboarding.copy(
                                                            bioDataValidationError = phoneErr
                )
            ) }
            return
        }
        if (fullName.trim().length < 2) {
            _uiState.update { it.copy(
                onboarding = it.onboarding.copy(
                                                            bioDataValidationError = "कृपया अपना पूरा नाम दर्ज करें"
                )
            ) }
            return
        }
        val effectiveGender = if (current.isGenderLocked) current.gender else gender
        if (effectiveGender == MemberGender.UNSPECIFIED) {
            _uiState.update { it.copy(
                onboarding = it.onboarding.copy(
                                                            bioDataValidationError = "कृपया पुरुष (Male) या महिला (Female) चुनें"
                )
            ) }
            return
        }
        if (state.trim().isBlank() || district.trim().isBlank()) {
            _uiState.update { it.copy(
                onboarding = it.onboarding.copy(
                                                            bioDataValidationError = "कृपया अपना राज्य (State) और जिला (District) दर्ज करें"
                )
            ) }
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
                onboarding = it.onboarding.copy(
                                                            showPostLoginBioDataModal = false,
                    hasJustCompletedOtpLogin = false,
                    bioDataValidationError = null
                ),
                loading = it.loading.copy(
                                                            selectedProfileTab = 0,
                    isEditingProfile = false
                )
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
                it.copy(
                    statusBannerMessage = "आपका जेंडर अभी सेट नहीं है — कृपया पहले प्रोफाइल एडिट में जेंडर चुनकर सहेजें।"
                )
            }
            return
        }
        if (requestedGender == MemberGender.UNSPECIFIED || requestedGender == currentGender) {
            _uiState.update {
                it.copy(
                    statusBannerMessage = "कृपया अपने वर्तमान जेंडर से अलग नया जेंडर चुनें।"
                )
            }
            return
        }
        if (cleanReason.length < 4) {
            _uiState.update {
                it.copy(
                    statusBannerMessage = "कृपया जेंडर बदलाव का स्पष्ट कारण दर्ज करें।"
                )
            }
            return
        }
        if (state.myGenderChangeRequests.any { it.status == GenderChangeRequestStatus.PENDING }) {
            _uiState.update {
                it.copy(
                    statusBannerMessage = "⏳ आपका एक जेंडर बदलाव अनुरोध पहले से ही सुपर एडमिन के पास लंबित है।"
                )
            }
            return
        }
        val repo = firebaseRepo
        if (repo == null || uid.isBlank()) {
            _uiState.update {
                it.copy(
                    statusBannerMessage = "कृपया अनुरोध भेजने के लिए लॉगिन करें।"
                )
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
                        historyAndBlueTick = s.historyAndBlueTick.copy(
                                                                                    myGenderChangeRequests = updatedList
                        ),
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
                it.copy(
                    statusBannerMessage = "🔒 केवल वेरीफाइड सुपर एडमिन ही जेंडर बदलाव अनुरोध स्वीकृत या अस्वीकृत कर सकते हैं।"
                )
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
                        currentUser = updatedCurrentUser,
                        historyAndBlueTick = s.historyAndBlueTick.copy(
                                                                                    adminGenderChangeRequests = updatedAdminReqs,
                            myGenderChangeRequests = updatedMyReqs
                        ),
                        directory = s.directory.copy(
                                                                                    allMembers = updatedMembers
                        ),
                        adminConfig = s.adminConfig.copy(
                                                                                    adminUsersByUid = updatedUsersMap
                        ),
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
        _uiState.update {
            it.copy(
                referral = it.referral.copy(
                    uiFlags = it.referral.uiFlags.copy(
                        referralStatusMessage = if (!show) null else it.referralStatusMessage,
                        referralErrorMessage = if (!show) null else it.referralErrorMessage
                    )
                ),
                loading = it.loading.copy(
                                                            showReferralSheet = show
                )
            )
        }
        if (show) {
            refreshReferralDashboardData()
        }
    }

    fun dismissPostProfileReferralPrompt() {
        _uiState.update { it.copy(
            referral = it.referral.copy(
                uiFlags = it.referral.uiFlags.copy(
                    showPostProfileReferralCodePrompt = false
                )
            )
        ) }
    }

    fun dismissStatusBanner() {
        _uiState.update { it.copy(
            statusBannerMessage = null
        ) }
    }

    // ========================================================================
    // SOCIAL MEDIA SUITE ACTIONS (STORIES, POSTS, REELS, FOLLOW, LIKES, COMMENTS)
    // ========================================================================
    fun selectHomeFeedMode(mode: Int) {
        val remoteCfg = _uiState.value.remoteUiConfig
        if (mode == 1 && !remoteCfg.reelsEnabled) {
            _uiState.update { it.copy(
                statusBannerMessage = "रील्स सेवा अभी अस्थायी रूप से बंद है।"
            ) }
            return
        }
        if (mode == 3 && !remoteCfg.storiesEnabled) {
            _uiState.update { it.copy(
                statusBannerMessage = "स्टोरीज़ सेवा अभी अस्थायी रूप से बंद है।"
            ) }
            return
        }
        _uiState.update { it.copy(
            feedContent = it.feedContent.copy(
                                                homeFeedMode = mode
            )
        ) }
    }

    fun toggleFollowAuthor(authorId: String) {
        _uiState.update { state ->
            if (authorId == state.currentUser.uid || authorId == "self_profile_follow") {
                state.copy(
                    feedContent = state.feedContent.copy(
                                                                        isFollowingProfileSelfDemo = !state.isFollowingProfileSelfDemo
                    )
                )
            } else {
                val updated = if (authorId in state.followedAuthorIds) {
                    state.followedAuthorIds - authorId
                } else {
                    state.followedAuthorIds + authorId
                }
                state.copy(
                    feedContent = state.feedContent.copy(
                                                                        followedAuthorIds = updated
                    )
                )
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
            state.copy(
                feedContent = state.feedContent.copy(
                                                            posts = updatedPosts
                )
            )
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
            state.copy(
                feedContent = state.feedContent.copy(
                                                            posts = updatedPosts
                )
            )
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
            state.copy(
                feedContent = state.feedContent.copy(
                                                            reels = updatedReels
                )
            )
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
            state.copy(
                feedContent = state.feedContent.copy(
                                                            reels = updatedReels
                )
            )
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
            state.copy(
                feedContent = state.feedContent.copy(
                                                            stories = updatedStories
                )
            )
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
        val stateNow = _uiState.value
        val user = stateNow.currentUser
        val activeProPage = if (stateNow.publishAsProfessionalPage) stateNow.myProfessionalPage else null
        val isProIdentity = activeProPage != null
        val resolvedAuthorType = if (isProIdentity) "PROFESSIONAL_PAGE" else "PERSONAL"
        val resolvedProHandle = if (isProIdentity) activeProPage!!.displayAtHandle else ""
        val resolvedAuthorAvatarUrl = if (isProIdentity) {
            activeProPage!!.pageAvatarUrl.trim()
        } else {
            user.photoStatusLabel?.trim().orEmpty().takeIf { it.startsWith("https://", ignoreCase = true) }.orEmpty()
        }
        val resolvedAuthorName = if (isProIdentity) {
            activeProPage!!.pageTitle.ifBlank { activeProPage.displayAtHandle }
        } else {
            user.fullName.ifBlank { "सदस्य" }
        }
        val resolvedAuthorLocation = if (isProIdentity) {
            "${activeProPage!!.displayAtHandle} • ${activeProPage.pageCategory}".trim(' ', '•')
        } else {
            "${user.district}, ${user.state}".trim(',', ' ')
        }
        val cleanTitle = com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(titleHindi)
            .ifBlank { "॥ जय सती शिरोमणि माता जसमा ओडन ॥" }
        val cleanSub = com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(subtitleHindi)
            .ifBlank {
                if (isProIdentity) "${activeProPage!!.displayAtHandle} की नई लाइव स्टोरी" else "ओड राजपूत समाज परिवार की ओर से हार्दिक शुभकामनाएं!"
            }
        val cleanOverlayText = sanitizeProfanity(
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(creativeOverlay.overlayText)
        )
        val cleanLocalMedia = mediaUri?.trim().orEmpty()
        val storyId = "story_${System.currentTimeMillis()}"
        val newStory = SocialStory(
            id = storyId,
            authorId = uid,
            authorName = resolvedAuthorName,
            authorLocation = resolvedAuthorLocation,
            avatarStyleId = user.avatarStyleId,
            titleHindi = cleanTitle,
            subtitleHindi = cleanSub,
            badgeText = if (isProIdentity) activeProPage!!.pageCategory else "लाइव स्टोरी (24h)",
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
            audioArtworkUrl = creativeOverlay.audioArtworkUrl.trim(),
            authorType = resolvedAuthorType,
            proPageHandle = resolvedProHandle,
            authorAvatarUrl = resolvedAuthorAvatarUrl
        )
        _uiState.update { state ->
            state.copy(
                feedContent = state.feedContent.copy(
                                                            stories = listOf(newStory) + state.stories
                ),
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
                        feedContent = state.feedContent.copy(
                                                                                    stories = state.stories.map { s -> if (s.id == storyId) finalStory else s }
                        ),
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
        val stateNow = _uiState.value
        val user = stateNow.currentUser
        val activeProPage = if (stateNow.publishAsProfessionalPage) stateNow.myProfessionalPage else null
        val isProIdentity = activeProPage != null
        val resolvedAuthorType = if (isProIdentity) "PROFESSIONAL_PAGE" else "PERSONAL"
        val resolvedProHandle = if (isProIdentity) activeProPage!!.displayAtHandle else ""
        val resolvedAuthorAvatarUrl = if (isProIdentity) {
            activeProPage!!.pageAvatarUrl.trim()
        } else {
            user.photoStatusLabel?.trim().orEmpty().takeIf { it.startsWith("https://", ignoreCase = true) }.orEmpty()
        }
        val resolvedAuthorName = if (isProIdentity) {
            activeProPage!!.pageTitle.ifBlank { activeProPage.displayAtHandle }
        } else {
            user.fullName.ifBlank { "सदस्य" }
        }
        val resolvedAuthorLocation = if (isProIdentity) {
            "${activeProPage!!.displayAtHandle} • ${activeProPage.pageCategory}".trim(' ', '•')
        } else {
            "${user.district}, ${user.state}".trim(',', ' ')
        }
        val resolvedAuthorDesignation = if (isProIdentity) {
            activeProPage!!.displayAtHandle
        } else {
            user.designation
        }
        val cleanTitle = sanitizeProfanity(
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(title)
                .ifBlank { "ओड राजपूत समाज नया संदेश" }
        )
        val cleanSub = sanitizeProfanity(
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(subtitle)
                .ifBlank {
                    if (isProIdentity) {
                        "${activeProPage!!.displayAtHandle} • ${activeProPage.pageCategory}"
                    } else {
                        "${user.district} से नया अपडेट".trim()
                    }
                }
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
            authorName = resolvedAuthorName,
            authorLocation = resolvedAuthorLocation,
            authorDesignation = resolvedAuthorDesignation,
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
            comments = emptyList(),
            authorType = resolvedAuthorType,
            proPageHandle = resolvedProHandle,
            authorAvatarUrl = resolvedAuthorAvatarUrl
        )
        _uiState.update { state ->
            state.copy(
                feedContent = state.feedContent.copy(
                                                            posts = listOf(newPost) + state.posts
                ),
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
                                it.copy(
                                    statusBannerMessage = "⚠️ मीडिया अपलोड त्रुटि: ${err.localizedMessage ?: "नेटवर्क जाँचें"}"
                                )
                            }
                        }
                    }
                }
                val finalPost = newPost.copy(
                    mediaUrl = finalMediaUrl,
                    mediaType = finalMediaType,
                    useMaaJasmaPhoto = useMaaJasmaPhoto && finalMediaUrl.isBlank()
                )
                val createPostResult = repo.createPost(uid, finalPost, finalMediaUrl, finalMediaType)
                if (createPostResult.isSuccess) {
                    logAnalyticsEvent(
                        name = "post_created",
                        params = mapOf(
                            "media_type" to finalMediaType,
                            "category" to finalPost.categoryTag.take(40)
                        )
                    )
                }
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
                        feedContent = state.feedContent.copy(
                                                                                    posts = state.posts.map { p -> if (p.id == postId) finalPost else p }
                        ),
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
                feedContent = state.feedContent.copy(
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
        }
                ),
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
                                feedContent = state.feedContent.copy(
                                                                                                            posts = state.posts.map { p ->
                            if (p.id == postId) p.copy(
                                mediaUrl = finalMediaUrl ?: p.mediaUrl,
                                mediaType = finalMediaType ?: p.mediaType
                            ) else p
                        }
                                ),
                                statusBannerMessage = "✅ पोस्ट सफलतापूर्वक अपडेट हो गई!"
                            )
                        }
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            statusBannerMessage = "⚠️ पोस्ट अपडेट करने में त्रुटि: ${err.localizedMessage ?: "कृपया पुनः प्रयास करें"}"
                        )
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
                feedContent = state.feedContent.copy(
                                                            posts = state.posts.filterNot { it.id == postId },
                    savedPostIds = state.savedPostIds - postId
                ),
                statusBannerMessage = "🗑️ पोस्ट स्थायी रूप से हटा दी गई है!"
            )
        }
        val repo = firebaseRepo
        if (repo != null) {
            viewModelScope.launch {
                repo.deletePost(postId).onFailure { err ->
                    _uiState.update {
                        it.copy(
                            statusBannerMessage = "⚠️ पोस्ट हटाने में त्रुटि: ${err.localizedMessage ?: "पुनः प्रयास करें"}"
                        )
                    }
                }
            }
        }
    }

    fun clearReelUploadError() {
        _uiState.update {
            it.copy(
                adMobMedia = it.adMobMedia.copy(
                    reelUploadError = null,
                    reelUploadProgress = if (!it.adMobMedia.isUploadingReel && it.adMobMedia.reelUploadProgress >= 1f) 0f else it.adMobMedia.reelUploadProgress
                )
            )
        }
    }

    fun resetReelUploadUiState(statusBanner: String? = null) {
        _uiState.update { state ->
            val currentBanner = state.statusBannerMessage.orEmpty()
            val shouldClearBanner = currentBanner.contains("रील अपलोड नहीं", ignoreCase = true) ||
                currentBanner.contains("रील फ़ाइल उपलब्ध नहीं", ignoreCase = true) ||
                currentBanner.contains("स्थानीय वीडियो कॉपी", ignoreCase = true) ||
                currentBanner.contains("Retry करें", ignoreCase = true) ||
                currentBanner.contains("-13010", ignoreCase = true) ||
                currentBanner.contains("-13020", ignoreCase = true) ||
                currentBanner.contains("Storage अपलोड फेल", ignoreCase = true) ||
                currentBanner.contains("(E3)", ignoreCase = true) ||
                currentBanner.contains("Session expire", ignoreCase = true) ||
                currentBanner.contains("लॉगिन सत्र", ignoreCase = true) ||
                currentBanner.contains("सत्र रीफ़्रेश", ignoreCase = true) ||
                currentBanner.contains("Retry", ignoreCase = true)
            state.copy(
                adMobMedia = state.adMobMedia.copy(
                    isUploadingReel = false,
                    reelUploadProgress = 0f,
                    reelUploadError = null,
                    reelUploadStatusLabel = "",
                    pendingRetryCount = 0
                ),
                statusBannerMessage = statusBanner ?: if (shouldClearBanner) null else state.statusBannerMessage
            )
        }
    }

    private class ReelUploadStageException(
        val errorCode: String,
        message: String,
        cause: Throwable? = null
    ) : IllegalStateException(message, cause)

    private fun copyUriToTempVideoFile(
        context: android.content.Context,
        sourceUri: android.net.Uri,
        ext: String,
        uploadId: String? = null
    ): java.io.File? {
        return try {
            val safeExt = ext.ifBlank { "mp4" }
            val resolvedId = uploadId?.trim().takeIf { !it.isNullOrBlank() }
                ?: pendingReelUploadId?.takeIf { it.isNotBlank() }
                ?: "reel_${System.currentTimeMillis()}"
            val outFile = com.example.data.ReelUploadQueueManager.getStagingFileForUpload(context, resolvedId, safeExt)
            if (sourceUri.scheme.equals("file", ignoreCase = true) &&
                sourceUri.path?.let { runCatching { java.io.File(it).canonicalPath == outFile.canonicalPath }.getOrDefault(false) } == true &&
                outFile.exists() && outFile.length() > 0L
            ) {
                val fullFile = java.io.File(outFile.absolutePath)
                pendingLocalVideoFile = fullFile
                pendingOriginalVideoUri = android.net.Uri.fromFile(fullFile).toString()
                pendingReelUploadId = resolvedId
                pendingReelUploadFileKey = runCatching { fullFile.canonicalPath }.getOrDefault(fullFile.absolutePath)
                return fullFile
            }
            val partFile = java.io.File(
                com.example.data.ReelUploadQueueManager.getQueueDir(context),
                "${resolvedId}.part"
            )
            val input = if (sourceUri.scheme.equals("file", ignoreCase = true)) {
                val path = sourceUri.path.orEmpty()
                if (path.isNotBlank()) java.io.FileInputStream(java.io.File(path)) else null
            } else {
                context.contentResolver.openInputStream(sourceUri)
            } ?: return null
            input.use { inStream ->
                java.io.FileOutputStream(partFile).use { outStream ->
                    val buffer = ByteArray(64 * 1024)
                    var totalCopied = 0L
                    while (true) {
                        val read = inStream.read(buffer)
                        if (read <= 0) break
                        totalCopied += read
                        if (totalCopied > 150L * 1024L * 1024L) {
                            runCatching { partFile.delete() }
                            throw IllegalArgumentException("वीडियो फ़ाइल 150 MB से छोटी होनी चाहिए।")
                        }
                        outStream.write(buffer, 0, read)
                    }
                    outStream.flush()
                }
            }
            if (!partFile.exists() || partFile.length() <= 0L) {
                runCatching { partFile.delete() }
                return null
            }
            if (outFile.exists()) runCatching { outFile.delete() }
            if (!partFile.renameTo(outFile)) {
                partFile.copyTo(outFile, overwrite = true)
                runCatching { partFile.delete() }
            }
            if (outFile.exists() && outFile.length() > 0L) {
                val fullFile = java.io.File(outFile.absolutePath)
                pendingLocalVideoFile = fullFile
                pendingOriginalVideoUri = android.net.Uri.fromFile(fullFile).toString()
                pendingReelUploadId = resolvedId
                pendingReelUploadFileKey = runCatching { fullFile.canonicalPath }.getOrDefault(fullFile.absolutePath)
                fullFile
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
        onUploadFailure: (String) -> Unit = {},
        onQueuedInBackground: (String) -> Unit = {}
    ) {
        // -13020 Auth Guard: upload shuru karne se pehle FirebaseAuth.currentUser zaroor verify karein
        val preAuthUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
        val uid = preAuthUser?.uid?.trim().orEmpty()
        if (preAuthUser == null || uid.isBlank()) {
            val authMsg = "🔐 लॉगिन सत्र समाप्त हो गया है। रील अपलोड करने के लिए कृपया दोबारा साइन-इन करें।"
            Log.w("SamajViewModel", "Auth guard (-13020): currentUser null before addNewReel, putFile blocked.")
            // Purana -13010/-13020 Retry banner reset karke seedha Devnagari login prompt dikhayein
            resetReelUploadUiState(statusBanner = authMsg)
            onUploadFailure(authMsg)
            return
        }
        if (_uiState.value.isUploadingReel) {
            return
        }
        val stateNowReel = _uiState.value
        val user = stateNowReel.currentUser
        val activeProPageReel = if (stateNowReel.publishAsProfessionalPage) stateNowReel.myProfessionalPage else null
        val isProReel = activeProPageReel != null
        val resolvedReelAuthorType = if (isProReel) "PROFESSIONAL_PAGE" else "PERSONAL"
        val resolvedReelProHandle = if (isProReel) activeProPageReel!!.displayAtHandle else ""
        val resolvedReelAuthorAvatarUrl = if (isProReel) {
            activeProPageReel!!.pageAvatarUrl.trim()
        } else {
            user.photoStatusLabel?.trim().orEmpty().takeIf { it.startsWith("https://", ignoreCase = true) }.orEmpty()
        }
        val resolvedReelAuthorName = if (isProReel) {
            activeProPageReel!!.pageTitle.ifBlank { activeProPageReel.displayAtHandle }
        } else {
            user.fullName.ifBlank { "सदस्य" }
        }
        val resolvedReelAuthorLocation = if (isProReel) {
            "${activeProPageReel!!.displayAtHandle} • ${activeProPageReel.pageCategory}".trim(' ', '•')
        } else {
            "${user.district}, ${user.state}".trim(',', ' ')
        }
        val rawCleanLocalMedia = mediaUri?.trim().orEmpty()
        val existingPendingForType = pendingLocalVideoFile?.takeIf { it.exists() && it.length() > 0L }
        val cleanLocalMedia = rawCleanLocalMedia.ifBlank {
            if (!useMaaJasmaPhoto && existingPendingForType != null) {
                android.net.Uri.fromFile(existingPendingForType).toString()
            } else {
                ""
            }
        }
        val initialReelMediaType = when {
            existingPendingForType != null && !useMaaJasmaPhoto -> "VIDEO"
            cleanLocalMedia.isBlank() -> "TEXT"
            com.example.ui.components.isVideoMediaUrl(cleanLocalMedia, null, appContextRef) -> "VIDEO"
            else -> "IMAGE"
        }
        val cleanOverlayText = sanitizeProfanity(
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(creativeOverlay.overlayText)
        )
        val reelMediaKey = existingPendingForType?.let {
            runCatching { it.canonicalPath }.getOrDefault(it.absolutePath)
        } ?: cleanLocalMedia.takeIf { it.startsWith("file://", ignoreCase = true) }?.let { raw ->
            runCatching {
                android.net.Uri.parse(raw).path?.let { java.io.File(it).canonicalPath }
            }.getOrNull()
        } ?: cleanLocalMedia
        val reelId = resolveOrCreatePendingReelId(
            context = appContextRef,
            uid = uid,
            mediaKey = reelMediaKey,
            isOfficial = false
        )
        val resolvedTitleHindi = sanitizeProfanity(
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(reelTitle)
        ).trim().ifBlank { "ओड़ राजपूत समाज रील" }
        val resolvedCaptionHindi = sanitizeProfanity(
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(caption)
        ).trim().ifBlank { "सती शिरोमणि माता जसमा ओडन एवं सूर्यवंशी क्षत्रिय गौरव। #OadRajput" }
        val newReel = SocialReel(
            id = reelId,
            authorId = uid,
            authorName = resolvedReelAuthorName,
            authorLocation = resolvedReelAuthorLocation,
            avatarStyleId = user.avatarStyleId,
            reelTitleHindi = resolvedTitleHindi,
            captionHindi = resolvedCaptionHindi,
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
            comments = emptyList(),
            authorType = resolvedReelAuthorType,
            proPageHandle = resolvedReelProHandle,
            authorAvatarUrl = resolvedReelAuthorAvatarUrl
        )
        pendingOpenAdminDashboardAfterAuth = false
        setAdminExitedToUserApp(exited = true, uid = uid)

        val repo = firebaseRepo
        if (repo == null) {
            val errMsg = "सर्वर कनेक्शन उपलब्ध नहीं है। कृपया इंटरनेट जाँच कर पुनः प्रयास करें।"
            _uiState.update { state ->
                state.copy(
                    adMobMedia = state.adMobMedia.copy(
                                                                        isUploadingReel = false,
                        reelUploadProgress = 0f,
                        reelUploadError = errMsg,
                        reelUploadStatusLabel = ""
                    ),
                    adminControl = state.adminControl.copy(
                                                                        isShowingAdminDashboard = false
                    ),
                    statusBannerMessage = "⚠️ $errMsg"
                )
            }
            onUploadFailure(errMsg)
            return
        }

        // Single-flight lock: एक uploadId के लिए केवल एक ही अपलोड (direct या WorkManager) चलेगा
        if (!com.example.data.ReelUploadQueueManager.tryAcquireUploadLock(reelId)) {
            Log.i("SamajViewModel", "Skipping duplicate direct upload; already active for uploadId=$reelId")
            return
        }
        appContextRef?.let { ctx ->
            com.example.data.ReelUploadQueueManager.cancelBackgroundWork(ctx, reelId)
        }

        // अपलोड पूरा होने और status="ready" + https:// videoUrl मिलने से पहले रील फीड में बिल्कुल न डालें
        _uiState.update { state ->
            state.copy(
                adminControl = state.adminControl.copy(
                    isShowingAdminDashboard = false
                ),
                adMobMedia = state.adMobMedia.copy(
                    isUploadingReel = true,
                    reelUploadProgress = 0.03f,
                    reelUploadError = null,
                    reelUploadStatusLabel = if (initialReelMediaType == "VIDEO") {
                        "वीडियो तैयार किया जा रहा है (3%)..."
                    } else if (initialReelMediaType == "IMAGE") {
                        "फोटो अपलोड हो रही है..."
                    } else {
                        "रील प्रकाशित हो रही है..."
                    }
                ),
                statusBannerMessage = "📤 रील अपलोड हो रही है — पूरा होने पर रील्स पेज में तुरंत दिखेगी..."
            )
        }

        viewModelScope.launch {
            var localVideoFileToDeleteOnSuccess: java.io.File? = null
            var verifiedVideoCanonicalPath: String? = null
            var uploadSucceeded = false
            var queuedItemId: String? = null
            var lockHeldByDirectUpload = true
            var currentUploadStage = "E1"
            var lastStorageUploadPath = ""
            var lastStorageBucket = com.example.data.ReelUploadQueueManager.EXPECTED_STORAGE_BUCKET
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

                if (initialReelMediaType.equals("VIDEO", ignoreCase = true) ||
                    localUri != null ||
                    trackedPendingFile != null
                ) {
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
                        currentUploadStage = "E1"
                        val verifiedVideoFile: java.io.File = run {
                            val durableDirPath = appCtx?.let {
                                runCatching { com.example.data.ReelUploadQueueManager.getQueueDir(it).canonicalPath }.getOrNull()
                            }
                            fun isInDurableStaging(f: java.io.File): Boolean {
                                val cPath = runCatching { f.canonicalPath }.getOrNull() ?: return false
                                return durableDirPath != null && cPath.startsWith(durableDirPath + java.io.File.separator)
                            }
                            // 1. Agar pendingLocalVideoFile filesDir/reel_uploads/ mein maujood aur non-empty hai, to wahi use karein
                            if (trackedPendingFile != null && trackedPendingFile.exists() && trackedPendingFile.length() > 0L) {
                                val fullTracked = java.io.File(trackedPendingFile.absolutePath)
                                if (appCtx != null && !isInDurableStaging(fullTracked)) {
                                    val staged = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        com.example.data.ReelUploadQueueManager.copyAndValidatePickedVideo(
                                            context = appCtx,
                                            sourceUri = android.net.Uri.fromFile(fullTracked),
                                            uploadId = reelId
                                        ).getOrNull()?.first
                                            ?: copyUriToTempVideoFile(appCtx, android.net.Uri.fromFile(fullTracked), "mp4", uploadId = reelId)
                                    }
                                    if (staged != null && staged.exists() && staged.length() > 0L) {
                                        localVideoFileToDeleteOnSuccess = staged
                                        return@run staged
                                    }
                                }
                                pendingLocalVideoFile = fullTracked
                                localVideoFileToDeleteOnSuccess = fullTracked
                                return@run fullTracked
                            }
                            // 2. यदि pendingLocalVideoFile खाली है लेकिन file:// Uri मिला है, तो उसे filesDir/reel_uploads/<uploadId>.mp4 में सुनिश्चित करें
                            if (localUri != null && localUri.scheme.equals("file", ignoreCase = true)) {
                                val filePath = localUri.path.orEmpty()
                                val candidate = if (filePath.isNotBlank()) java.io.File(filePath) else null
                                if (candidate != null && candidate.exists() && candidate.length() > 0L) {
                                    val fullCandidate = java.io.File(candidate.absolutePath)
                                    if (isInDurableStaging(fullCandidate)) {
                                        pendingLocalVideoFile = fullCandidate
                                        pendingOriginalVideoUri = android.net.Uri.fromFile(fullCandidate).toString()
                                        localVideoFileToDeleteOnSuccess = fullCandidate
                                        return@run fullCandidate
                                    } else if (appCtx != null) {
                                        val copiedToDurable = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                            com.example.data.ReelUploadQueueManager.copyAndValidatePickedVideo(
                                                context = appCtx,
                                                sourceUri = android.net.Uri.fromFile(fullCandidate),
                                                uploadId = reelId
                                            ).getOrNull()?.first
                                                ?: copyUriToTempVideoFile(appCtx, android.net.Uri.fromFile(fullCandidate), "mp4", uploadId = reelId)
                                        }
                                        if (copiedToDurable != null && copiedToDurable.exists() && copiedToDurable.length() > 0L) {
                                            localVideoFileToDeleteOnSuccess = copiedToDurable
                                            return@run copiedToDurable
                                        }
                                    }
                                    pendingLocalVideoFile = fullCandidate
                                    localVideoFileToDeleteOnSuccess = fullCandidate
                                    return@run fullCandidate
                                }
                            }
                            // 3. Agar pendingLocalVideoFile khali hai lekin video ka Uri mila hai, to abhi filesDir/reel_uploads/<uploadId>.mp4 mein copy banayein
                            val uriCandidate = fallbackContentUriStr?.let {
                                runCatching { android.net.Uri.parse(it) }.getOrNull()
                            } ?: localUri
                            if (appCtx != null && uriCandidate != null) {
                                val managerCopy = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                    com.example.data.ReelUploadQueueManager.copyAndValidatePickedVideo(
                                        context = appCtx,
                                        sourceUri = uriCandidate,
                                        uploadId = reelId
                                    ).getOrNull()?.first
                                }
                                val copied = managerCopy ?: run {
                                    val fileSize = runCatching {
                                        appCtx.contentResolver.openAssetFileDescriptor(uriCandidate, "r")?.use { it.length } ?: -1L
                                    }.getOrDefault(-1L)
                                    if (fileSize > 150L * 1024L * 1024L) {
                                        throw ReelUploadStageException("E1", "वीडियो फ़ाइल 150 MB से छोटी होनी चाहिए। (E1)")
                                    }
                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        copyUriToTempVideoFile(appCtx, uriCandidate, "mp4", uploadId = reelId)
                                    }
                                }
                                if (copied != null && copied.exists() && copied.length() > 0L) {
                                    val fullCopied = java.io.File(copied.absolutePath)
                                    pendingLocalVideoFile = fullCopied
                                    pendingOriginalVideoUri = android.net.Uri.fromFile(fullCopied).toString()
                                    pendingReelUploadId = reelId
                                    pendingReelUploadFileKey = runCatching { fullCopied.canonicalPath }.getOrDefault(fullCopied.absolutePath)
                                    localVideoFileToDeleteOnSuccess = fullCopied
                                    return@run fullCopied
                                }
                            }
                            throw ReelUploadStageException(
                                "E1",
                                "रील की वीडियो फ़ाइल उपलब्ध नहीं है। कृपया गैलरी से वीडियो दोबारा चुनें। (E1)"
                            )
                        }
                        if (!verifiedVideoFile.exists() || verifiedVideoFile.length() <= 0L) {
                            throw ReelUploadStageException(
                                "E2",
                                "वीडियो की स्थानीय फ़ाइल नहीं मिली या खाली है। कृपया गैलरी से दोबारा चुनें। (E2)"
                            )
                        }
                        val uploadUri = android.net.Uri.fromFile(verifiedVideoFile)
                        // filesDir/reel_uploads/<uploadId>.mp4 copy ke saath queue mein safe rakhein taaki background WorkManager aur Retry usi file se chale
                        val queueCtx = appContextRef
                        var stagedQueueItem: com.example.data.PendingReelUploadItem? = null
                        if (queueCtx != null) {
                            val canonicalPath = runCatching { verifiedVideoFile.canonicalPath }.getOrNull()
                            verifiedVideoCanonicalPath = canonicalPath
                            val stagedExt = verifiedVideoFile.extension.trim().lowercase()
                                .takeIf { it in setOf("mp4", "webm", "mov", "3gp") } ?: "mp4"
                            if (canonicalPath != null &&
                                com.example.data.ReelUploadQueueManager.isInsideDurableReelUploadsDir(queueCtx, verifiedVideoFile)
                            ) {
                                queuedItemId = reelId
                                val itemToQueue = com.example.data.PendingReelUploadItem(
                                    id = reelId,
                                    draftId = reelId,
                                    ownerUid = uid,
                                    localFilePath = canonicalPath,
                                    mimeType = videoMime,
                                    ext = stagedExt,
                                    isOfficialAnnouncement = false,
                                    authorName = resolvedReelAuthorName,
                                    authorLocation = resolvedReelAuthorLocation,
                                    authorType = resolvedReelAuthorType,
                                    proPageHandle = resolvedReelProHandle,
                                    authorAvatarUrl = resolvedReelAuthorAvatarUrl,
                                    avatarStyleId = user.avatarStyleId,
                                    title = newReel.reelTitleHindi,
                                    caption = newReel.captionHindi,
                                    audioTrack = newReel.audioTrackName,
                                    visualThemeId = visualThemeId,
                                    useMaaJasmaPhoto = false,
                                    mediaFilterId = newReel.mediaFilterId,
                                    overlayText = newReel.overlayText,
                                    overlayEmoji = newReel.overlayEmoji,
                                    overlayTextColorHex = newReel.overlayTextColorHex,
                                    overlayPosition = newReel.overlayPosition,
                                    audioArtistName = newReel.audioArtistName,
                                    audioPreviewUrl = newReel.audioPreviewUrl,
                                    audioArtworkUrl = newReel.audioArtworkUrl,
                                    status = com.example.data.ReelUploadStatus.PENDING,
                                    statusLabel = "बैकग्राउंड अपलोड शुरू हो रहा है..."
                                )
                                stagedQueueItem = itemToQueue
                                com.example.data.ReelUploadQueueManager.upsertItem(queueCtx, itemToQueue)
                            }
                        }
                        if (appCtx != null && com.example.data.ReelUploadQueueManager.checkExistingPublishedReel(appCtx, reelId)) {
                            Log.i("SamajViewModel", "Reel already published on Firestore before putFile: uploadId=$reelId")
                            uploadSucceeded = true
                            com.example.data.ReelUploadQueueManager.markCompletedAndCleanupMatching(
                                context = appCtx,
                                uploadId = queuedItemId ?: reelId,
                                draftId = reelId,
                                localFilePath = verifiedVideoCanonicalPath,
                                ownerUid = uid,
                                title = newReel.reelTitleHindi,
                                caption = newReel.captionHindi,
                                eventTimestampMillis = System.currentTimeMillis(),
                                deleteLocalFile = true,
                                clearOwnerStaleFailures = true,
                                emitCompletionEvent = true
                            )
                            refreshReelFromFirestore(reelId)
                            _uiState.update { st -> st.copy(currentTab = MainTab.REELS, feedContent = st.feedContent.copy(focusedReelId = reelId)) }
                            resetReelUploadUiState(statusBanner = "रील सफलतापूर्वक अपलोड हो गई!")
                            onUploadSuccess(reelId)
                            return@launch
                        }
                        // -13020 Auth Guard: queue ya putFile() se pehle currentUser, getIdToken(false) aur silent getIdToken(true) verify karein
                        val uploadAuthUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
                        if (uploadAuthUser == null) {
                            Log.w("SamajViewModel", "Auth guard (-13020): currentUser null right before putFile, uploadId=$reelId")
                            throw ReelUploadStageException(
                                "AUTH_13020",
                                "🔐 लॉगिन सत्र समाप्त हो गया है। रील अपलोड करने के लिए कृपया दोबारा साइन-इन करें।"
                            )
                        }
                        var verifiedIdToken = runCatching { uploadAuthUser.getIdToken(false).await().token }.getOrNull()
                        if (verifiedIdToken.isNullOrBlank()) {
                            verifiedIdToken = runCatching { uploadAuthUser.getIdToken(true).await().token }.getOrNull()
                        }
                        if (verifiedIdToken.isNullOrBlank()) {
                            Log.w("SamajViewModel", "Auth guard (-13020): token refresh failed right before putFile, uploadId=$reelId")
                            throw ReelUploadStageException(
                                "AUTH_13020",
                                "🔐 सत्र रीफ़्रेश नहीं हो सका। रील अपलोड करने के लिए कृपया दोबारा साइन-इन करें।"
                            )
                        }

                        // Video reel ko durable ForegroundService WorkManager queue par shift karein taaki screen exit ya app band karne par upload na ruke
                        if (queueCtx != null && stagedQueueItem != null) {
                            lockHeldByDirectUpload = false
                            com.example.data.ReelUploadQueueManager.releaseUploadLock(reelId)
                            val enqueued = com.example.data.ReelUploadQueueManager.enqueueBackgroundUpload(
                                queueCtx,
                                stagedQueueItem
                            )
                            if (enqueued) {
                                clearPendingReelSelection(deleteFile = false, forceClear = true)
                                _uiState.update { state ->
                                    state.copy(
                                        adMobMedia = state.adMobMedia.copy(
                                            isUploadingReel = false,
                                            reelUploadProgress = 0f,
                                            reelUploadError = null,
                                            reelUploadStatusLabel = ""
                                        ),
                                        statusBannerMessage = "📤 रील बैकग्राउंड में अपलोड हो रही है — आप दूसरी स्क्रीन या ऐप बंद कर सकते हैं"
                                    )
                                }
                                onQueuedInBackground(reelId)
                                return@launch
                            } else {
                                lockHeldByDirectUpload = com.example.data.ReelUploadQueueManager.tryAcquireUploadLock(reelId)
                            }
                        }

                        val storageInstance = com.example.data.ReelUploadQueueManager.getConfiguredStorage()
                        val remoteSafeExt = verifiedVideoFile.extension.trim().lowercase()
                            .takeIf { it in setOf("mp4", "webm", "mov", "3gp") } ?: "mp4"
                        val storageRelativePath = "reels/$uid/$reelId.$remoteSafeExt"
                        val videoRef = storageInstance.reference.child(storageRelativePath)
                        lastStorageBucket = videoRef.bucket
                        lastStorageUploadPath = "gs://${videoRef.bucket}/${videoRef.path}"
                        if (!lastStorageBucket.equals(com.example.data.ReelUploadQueueManager.EXPECTED_STORAGE_BUCKET, ignoreCase = true)) {
                            Log.w(
                                "SamajViewModel",
                                "Bucket mismatch warning: actual=$lastStorageBucket expected=${com.example.data.ReelUploadQueueManager.EXPECTED_STORAGE_BUCKET}"
                            )
                        }
                        if (!verifiedVideoFile.exists() || verifiedVideoFile.length() <= 0L) {
                            throw ReelUploadStageException(
                                "E2",
                                "वीडियो की स्थानीय फ़ाइल अपलोड शुरू होने से पहले गायब हो गई। कृपया दोबारा चुनें। (E2)"
                            )
                        }
                        Log.i(
                            "SamajViewModel",
                            "Reel video upload START (direct fallback): uploadId=$reelId bucket=$lastStorageBucket remotePath=$lastStorageUploadPath localUri=$uploadUri size=${verifiedVideoFile.length()}"
                        )
                        val metadata = com.google.firebase.storage.StorageMetadata.Builder()
                            .setContentType(videoMime)
                            .build()
                        _uiState.update {
                            it.copy(
                                adMobMedia = it.adMobMedia.copy(
                                    reelUploadProgress = 0.06f,
                                    reelUploadStatusLabel = "वीडियो अपलोड हो रहा है (6%)..."
                                )
                            )
                        }
                        currentUploadStage = "E3"
                        if (!verifiedVideoFile.exists() || verifiedVideoFile.length() <= 0L) {
                            throw ReelUploadStageException(
                                "E2",
                                "वीडियो की स्थानीय फ़ाइल उपलब्ध नहीं है या खाली है। (E2)"
                            )
                        }
                        val uploadSnapshot = com.example.data.ReelUploadQueueManager.uploadFileChunkedResumable(
                            storageRef = videoRef,
                            localFileUri = uploadUri,
                            metadata = metadata,
                            maxRetries = 3,
                            onProgress = { rawPct, _, _ ->
                                val pct = (0.06f + 0.80f * (rawPct / 100f)).coerceIn(0.06f, 0.86f)
                                _uiState.update { st ->
                                    st.copy(
                                        adMobMedia = st.adMobMedia.copy(
                                            reelUploadProgress = pct,
                                            reelUploadStatusLabel = "वीडियो अपलोड हो रहा है (${(pct * 100f).toInt()}%)..."
                                        )
                                    )
                                }
                            }
                        )
                        val uploadedStorageRef = uploadSnapshot.storage
                        val uploadedFullPath = "gs://${uploadedStorageRef.bucket}/${uploadedStorageRef.path}"
                        lastStorageBucket = uploadedStorageRef.bucket
                        lastStorageUploadPath = uploadedFullPath
                        Log.i(
                            "SamajViewModel",
                            "Reel putFile COMPLETE: path=$uploadedFullPath, bytes=${uploadSnapshot.bytesTransferred}/${uploadSnapshot.totalByteCount}"
                        )
                        var downloadUrl = ""
                        var lastDownloadUrlErr: Throwable? = null
                        for (attempt in 0..4) {
                            try {
                                downloadUrl = uploadedStorageRef.downloadUrl.await().toString().trim()
                                lastDownloadUrlErr = null
                                break
                            } catch (t: Throwable) {
                                lastDownloadUrlErr = t
                                val storageEx = t as? com.google.firebase.storage.StorageException
                                if (attempt < 4 &&
                                    (storageEx?.errorCode == com.google.firebase.storage.StorageException.ERROR_OBJECT_NOT_FOUND ||
                                     t.message?.contains("-13010") == true)
                                ) {
                                    Log.w(
                                        "SamajViewModel",
                                        "downloadUrl transient -13010 (attempt ${attempt + 1}) at $uploadedFullPath, retrying..."
                                    )
                                    kotlinx.coroutines.delay(1000L * (attempt + 1))
                                } else {
                                    break
                                }
                            }
                        }
                        if (lastDownloadUrlErr != null || downloadUrl.isBlank()) {
                            if (uploadSnapshot.task.isSuccessful) {
                                downloadUrl = "https://firebasestorage.googleapis.com/v0/b/${uploadedStorageRef.bucket}/o/${android.net.Uri.encode(uploadedStorageRef.path)}?alt=media"
                                Log.i("SamajViewModel", "Fallback to deterministic public downloadUrl for $uploadedFullPath: $downloadUrl")
                            } else {
                                throw lastDownloadUrlErr ?: ReelUploadStageException("E3", "वीडियो का वैध https:// लिंक प्राप्त नहीं हुआ। (E3)")
                            }
                        }
                        if (!downloadUrl.startsWith("https://", ignoreCase = true) ||
                            !com.example.data.ReelUploadQueueManager.isValidPlayableReelUrl(downloadUrl)
                        ) {
                            downloadUrl = "https://firebasestorage.googleapis.com/v0/b/${uploadedStorageRef.bucket}/o/${android.net.Uri.encode(uploadedStorageRef.path)}?alt=media"
                        }
                        finalMediaUrl = downloadUrl
                        _uiState.update {
                            it.copy(
                                adMobMedia = it.adMobMedia.copy(
                                    reelUploadProgress = 0.90f,
                                    reelUploadStatusLabel = "थंबनेल तैयार हो रहा है (90%)..."
                                )
                            )
                        }
                        // वीडियो के पहले फ्रेम से थंबनेल बनाएँ (थंबनेल अपलोड/लिंक फेल होने पर भी रील खाली थंबनेल के साथ आगे बढ़ेगी)
                        finalThumbnailUrl = runCatching {
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                com.example.data.ReelUploadQueueManager.extractAndUploadReelThumbnail(
                                    videoFile = verifiedVideoFile,
                                    uid = uid,
                                    reelId = reelId
                                )
                            }.trim().takeIf { it.startsWith("https://", ignoreCase = true) }.orEmpty()
                        }.onFailure { thumbErr ->
                            Log.w("SamajViewModel", "Thumbnail skipped safely for $reelId: ${thumbErr.message}")
                        }.getOrDefault("")
                    } else if (localUri != null) {
                        currentUploadStage = "E3"
                        _uiState.update {
                            it.copy(
                                adMobMedia = it.adMobMedia.copy(
                                    reelUploadProgress = 0.35f,
                                    reelUploadStatusLabel = "फोटो अपलोड हो रही है..."
                                )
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
                            finalThumbnailUrl = ""
                        }
                    }
                }

                _uiState.update {
                    it.copy(
                        adMobMedia = it.adMobMedia.copy(
                            reelUploadProgress = 0.96f,
                            reelUploadStatusLabel = "रील प्रकाशित हो रही है..."
                        )
                    )
                }

                val finalVideoUrl = if (finalMediaType.equals("VIDEO", ignoreCase = true)) finalMediaUrl else ""
                val finalReel = newReel.copy(
                    mediaUrl = finalMediaUrl,
                    mediaType = finalMediaType,
                    videoUrl = finalVideoUrl,
                    thumbnailUrl = finalThumbnailUrl,
                    useMaaJasmaPhoto = useMaaJasmaPhoto && finalMediaUrl.isBlank(),
                    status = "ready",
                    createdAtMillis = System.currentTimeMillis()
                )
                currentUploadStage = "E4"
                val createResult = repo.createReel(uid, finalReel, finalMediaUrl, finalMediaType, finalThumbnailUrl)
                if (createResult.isFailure) {
                    throw (createResult.exceptionOrNull()
                        ?: ReelUploadStageException("E4", "Firestore में रील सेव नहीं हो सकी। (E4)"))
                }
                logAnalyticsEvent(
                    name = "reel_posted",
                    params = mapOf(
                        "media_type" to finalMediaType,
                        "theme_id" to visualThemeId.toString()
                    )
                )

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
                        currentTab = MainTab.REELS,
                        feedContent = state.feedContent.copy(
                            reels = listOf(finalReel) + state.reels.filterNot { it.id == reelId },
                            focusedReelId = reelId
                        ),
                        adminControl = state.adminControl.copy(
                            isShowingAdminDashboard = false
                        ),
                        servicesA = state.servicesA.copy(
                            activeServiceModule = null
                        ),
                        loading = state.loading.copy(
                            showSettingsScreen = false
                        ),
                        adMobMedia = state.adMobMedia.copy(
                            isUploadingReel = false,
                            reelUploadProgress = 0f,
                            reelUploadError = null,
                            reelUploadStatusLabel = "",
                            pendingRetryCount = 0
                        ),
                        statusBannerMessage = "रील सफलतापूर्वक अपलोड हो गई!"
                    )
                }
                uploadSucceeded = true
                appContextRef?.let { ctx ->
                    com.example.data.ReelUploadQueueManager.markCompletedAndCleanupMatching(
                        context = ctx,
                        uploadId = queuedItemId ?: reelId,
                        draftId = reelId,
                        localFilePath = verifiedVideoCanonicalPath,
                        ownerUid = uid,
                        title = newReel.reelTitleHindi,
                        caption = newReel.captionHindi,
                        eventTimestampMillis = System.currentTimeMillis(),
                        deleteLocalFile = true,
                        clearOwnerStaleFailures = true,
                        emitCompletionEvent = true
                    )
                }
                resetReelUploadUiState(statusBanner = "रील सफलतापूर्वक अपलोड हो गई!")
                onUploadSuccess(reelId)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (t: Throwable) {
                val storageEx = t as? com.google.firebase.storage.StorageException
                    ?: t.cause as? com.google.firebase.storage.StorageException
                val localPathForLog = verifiedVideoCanonicalPath
                    ?: localVideoFileToDeleteOnSuccess?.absolutePath.orEmpty()
                val isNotFound13010 = storageEx?.errorCode == com.google.firebase.storage.StorageException.ERROR_OBJECT_NOT_FOUND ||
                    t.message?.contains("-13010") == true ||
                    t.cause?.message?.contains("-13010") == true
                if (storageEx != null || isNotFound13010) {
                    com.example.data.ReelUploadQueueManager.logStorageError(
                        tag = "SamajViewModel",
                        uploadId = reelId,
                        remotePath = lastStorageUploadPath,
                        localFilePath = localPathForLog,
                        error = t,
                        bucket = lastStorageBucket
                    )
                }
                // Idempotency guard: यदि -13010 आया और वही reelId/fingerprint पहले से feed या Firestore में मौजूद है,
                // तो त्रुटि दिखाने के बजाय इसे SUCCESS मानें और UI/queue हार्ड-रीसेट करें।
                if (isNotFound13010) {
                    val existsInLocalFeed = _uiState.value.reels.any { existing ->
                        val playable = com.example.data.ReelUploadQueueManager.isValidPlayableReelUrl(
                            existing.videoUrl.ifBlank { existing.mediaUrl }
                        )
                        playable && (
                            existing.id == reelId ||
                                (existing.authorId == uid &&
                                    existing.reelTitleHindi == newReel.reelTitleHindi &&
                                    existing.captionHindi == newReel.captionHindi)
                            )
                    }
                    val existsInFirestore = if (existsInLocalFeed) {
                        true
                    } else {
                        appContextRef?.let { ctx ->
                            com.example.data.ReelUploadQueueManager.checkExistingPublishedReel(ctx, reelId)
                        } ?: false
                    }
                    if (existsInFirestore) {
                        Log.i(
                            "SamajViewModel",
                            "Idempotent recovery for -13010: uploadId=$reelId bucket=$lastStorageBucket remotePath=$lastStorageUploadPath already published, treating as SUCCESS."
                        )
                        uploadSucceeded = true
                        appContextRef?.let { ctx ->
                            com.example.data.ReelUploadQueueManager.markCompletedAndCleanupMatching(
                                context = ctx,
                                uploadId = queuedItemId ?: reelId,
                                draftId = reelId,
                                localFilePath = verifiedVideoCanonicalPath,
                                ownerUid = uid,
                                title = newReel.reelTitleHindi,
                                caption = newReel.captionHindi,
                                eventTimestampMillis = System.currentTimeMillis(),
                                deleteLocalFile = true,
                                clearOwnerStaleFailures = true,
                                emitCompletionEvent = true
                            )
                        }
                        refreshReelFromFirestore(reelId)
                        _uiState.update { st -> st.copy(currentTab = MainTab.REELS, feedContent = st.feedContent.copy(focusedReelId = reelId)) }
                        resetReelUploadUiState(statusBanner = "रील सफलतापूर्वक अपलोड हो गई!")
                        onUploadSuccess(reelId)
                        return@launch
                    }
                }

                val isAuth13020 = storageEx?.errorCode == com.google.firebase.storage.StorageException.ERROR_NOT_AUTHENTICATED ||
                    t.message?.contains("-13020") == true ||
                    t.cause?.message?.contains("-13020") == true ||
                    (t is ReelUploadStageException && t.errorCode == "AUTH_13020")
                if (isAuth13020) {
                    val authMsg = "🔐 लॉगिन सत्र समाप्त हो गया है। रील अपलोड करने के लिए कृपया दोबारा साइन-इन करें।"
                    Log.w("SamajViewModel", "Auth guard (-13020): clearing stale Retry banner for uploadId=$reelId")
                    queuedItemId?.let { qId ->
                        appContextRef?.let { ctx ->
                            com.example.data.ReelUploadQueueManager.markCompletedAndCleanupMatching(
                                context = ctx,
                                uploadId = qId,
                                draftId = reelId,
                                ownerUid = uid,
                                deleteLocalFile = false,
                                clearOwnerStaleFailures = true,
                                emitCompletionEvent = false
                            )
                        }
                    }
                    resetReelUploadUiState(statusBanner = authMsg)
                    onUploadFailure(authMsg)
                    return@launch
                }

                val errMsg = when {
                    t is ReelUploadStageException -> t.message ?: "रील फ़ाइल त्रुटि (${t.errorCode})"
                    t is java.io.FileNotFoundException || currentUploadStage == "E2" -> {
                        val detail = t.localizedMessage?.takeIf { it.isNotBlank() } ?: "स्थानीय फ़ाइल नहीं मिली"
                        "वीडियो फ़ाइल उपलब्ध नहीं है ($detail)। कृपया गैलरी से दोबारा चुनें। (E2)"
                    }
                    currentUploadStage == "E3" -> {
                        val realDetail = if (storageEx != null) {
                            "Code ${storageEx.errorCode}: ${storageEx.localizedMessage ?: "Firebase Storage त्रुटि"}"
                        } else {
                            t.localizedMessage?.takeIf { it.isNotBlank() } ?: t.javaClass.simpleName
                        }
                        "Storage अपलोड फेल हुआ ($realDetail)। इंटरनेट या अनुमति जाँच कर पुनः प्रयास करें। (E3)"
                    }
                    currentUploadStage == "E4" -> {
                        val fsEx = t as? com.google.firebase.firestore.FirebaseFirestoreException
                            ?: t.cause as? com.google.firebase.firestore.FirebaseFirestoreException
                        val realDetail = if (fsEx != null) {
                            "${fsEx.code.name}: ${fsEx.localizedMessage ?: "Firestore त्रुटि"}"
                        } else {
                            t.localizedMessage?.takeIf { it.isNotBlank() } ?: t.javaClass.simpleName
                        }
                        "Firestore में रील सेव नहीं हो सकी ($realDetail)। कृपया पुनः प्रयास करें। (E4)"
                    }
                    else -> {
                        val detail = t.localizedMessage?.takeIf { it.isNotBlank() } ?: t.javaClass.simpleName
                        "वीडियो फ़ाइल तैयार नहीं हो सकी ($detail)। कृपया गैलरी से दोबारा चुनें। (E1)"
                    }
                }
                Log.w(
                    "SamajViewModel",
                    "Reel upload failed [$currentUploadStage] uploadId=$reelId path=$lastStorageUploadPath localFile=$localPathForLog (retained for Retry): $errMsg",
                    t
                )
                queuedItemId?.let { qId ->
                    appContextRef?.let { ctx ->
                        // Keep local video in filesDir/reel_uploads/ and schedule/allow Retry via WorkManager
                        com.example.data.ReelUploadQueueManager.markFailed(ctx, qId, errMsg)
                    }
                }
                _uiState.update { state ->
                    state.copy(
                        adMobMedia = state.adMobMedia.copy(
                            isUploadingReel = false,
                            reelUploadProgress = 0f,
                            reelUploadError = errMsg,
                            reelUploadStatusLabel = ""
                        ),
                        adminControl = state.adminControl.copy(
                            isShowingAdminDashboard = false
                        ),
                        statusBannerMessage = "⚠️ $errMsg"
                    )
                }
                onUploadFailure(errMsg)
            } finally {
                if (lockHeldByDirectUpload) {
                    com.example.data.ReelUploadQueueManager.releaseUploadLock(reelId)
                }
                // Delete managed local video file ONLY when upload actually succeeded.
                // On failure or background hand-off, retain it inside filesDir/reel_uploads/!
                if (uploadSucceeded) {
                    localVideoFileToDeleteOnSuccess?.let { file ->
                        val appCtx = appContextRef
                        val isManagedTempFile = appCtx != null &&
                            com.example.data.ReelUploadQueueManager.isInsideManagedReelsDir(appCtx, file)
                        if (isManagedTempFile) {
                            runCatching { if (file.exists()) file.delete() }
                        }
                    }
                    clearPendingReelSelection(deleteFile = false, forceClear = true)
                }
            }
        }
    }

    fun retryQueuedReelUpload(itemId: String) {
        val ctx = appContextRef ?: return
        if (com.example.data.ReelUploadQueueManager.isUploadActive(itemId)) {
            Log.i("SamajViewModel", "retryQueuedReelUpload skipped: upload already active for $itemId")
            return
        }
        val ok = com.example.data.ReelUploadQueueManager.retryItem(ctx, itemId)
        _uiState.update { st ->
            st.copy(
                adMobMedia = st.adMobMedia.copy(reelUploadError = if (ok) null else "स्थानीय वीडियो कॉपी उपलब्ध नहीं है। कृपया गैलरी से दोबारा चुनें।"),
                statusBannerMessage = if (ok) {
                    "🔄 रील बैकग्राउंड में (WorkManager) पुनः अपलोड हो रही है..."
                } else {
                    "⚠️ स्थानीय वीडियो कॉपी उपलब्ध नहीं है। कृपया गैलरी से दोबारा चुनें।"
                }
            )
        }
    }

    fun discardQueuedReelUpload(itemId: String) {
        val ctx = appContextRef ?: return
        com.example.data.ReelUploadQueueManager.discardItem(ctx, itemId)
        _uiState.update { st ->
            st.copy(
                adMobMedia = st.adMobMedia.copy(reelUploadError = null),
                statusBannerMessage = "लंबित रील अपलोड हटा दिया गया।"
            )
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
                feedContent = state.feedContent.copy(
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
        }
                ),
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
                                it.copy(
                                    statusBannerMessage = "⚠️ रील मीडिया अपलोड त्रुटि: ${err.localizedMessage ?: "नेटवर्क जाँचें"}"
                                )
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
                            feedContent = state.feedContent.copy(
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
                    }
                            ),
                            statusBannerMessage = "✅ रील सफलतापूर्वक अपडेट हो गई!"
                        )
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            statusBannerMessage = "⚠️ रील अपडेट करने में त्रुटि: ${err.localizedMessage ?: "पुनः प्रयास करें"}"
                        )
                    }
                }
            }
        }
    }

    fun deleteReel(reelId: String) {
        val targetReel = _uiState.value.reels.find { it.id == reelId }
            ?: _uiState.value.brokenReels.find { it.id == reelId }
        if (targetReel == null || !canModifyOwnedEntity(targetReel.authorId)) {
            rejectUnauthorizedAction("⛔ अनुमति अस्वीकृत: केवल रील के मालिक या सुपर एडमिन ही इसे हटा सकते हैं।")
            return
        }
        _uiState.update { state ->
            state.copy(
                feedContent = state.feedContent.copy(
                    reels = state.reels.filterNot { it.id == reelId },
                    brokenReels = state.brokenReels.filterNot { it.id == reelId }
                ),
                statusBannerMessage = "🗑️ रील स्थायी रूप से हटा दी गई है!"
            )
        }
        val repo = firebaseRepo
        if (repo != null) {
            viewModelScope.launch {
                repo.deleteReel(reelId).onFailure { err ->
                    _uiState.update {
                        it.copy(
                            statusBannerMessage = "⚠️ रील हटाने में त्रुटि: ${err.localizedMessage ?: "पुनः प्रयास करें"}"
                        )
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
            state.copy(
                feedContent = state.feedContent.copy(
                                                            savedPostIds = updated
                )
            )
        }
    }

    // ========================================================================
    // 5 COMMUNITY UTILITY MODULES ACTIONS (सेवा केंद्र / SAMAJ SERVICES)
    // ========================================================================
    fun openServiceModule(module: SamajServiceModule?) {
        val remoteCfg = _uiState.value.remoteUiConfig
        if (module == SamajServiceModule.MATRIMONY && !remoteCfg.matrimonyEnabled) {
            _uiState.update { it.copy(
                statusBannerMessage = "वैवाहिक केंद्र अभी अस्थायी रूप से बंद है।"
            ) }
            return
        }
        if (module == SamajServiceModule.JOBS_BUSINESS && !remoteCfg.jobsEnabled) {
            _uiState.update { it.copy(
                statusBannerMessage = "व्यापार व रोजगार सेवा अभी अस्थायी रूप से बंद है।"
            ) }
            return
        }
        if (module == SamajServiceModule.BLOOD_SOS && !remoteCfg.bloodDonorEnabled) {
            _uiState.update { it.copy(
                statusBannerMessage = "रक्तदान नेटवर्क अभी अस्थायी रूप से बंद है।"
            ) }
            return
        }
        _uiState.update {
            it.copy(
                servicesA = it.servicesA.copy(
                                                            activeServiceModule = module
                ),
                statusBannerMessage = null
            )
        }
    }

    // 1. MATRIMONY HUB ACTIONS (समाज वैवाहिक केंद्र)
    fun setMatrimonyGenderFilter(gender: MatrimonyGender?) {
        _uiState.update { it.copy(
            servicesA = it.servicesA.copy(
                                                matrimonyGenderFilter = gender
            )
        ) }
    }

    fun setMatrimonyAgeRange(minAge: Int, maxAge: Int) {
        _uiState.update { it.copy(
            servicesA = it.servicesA.copy(
                                                matrimonyMinAge = minAge,
                matrimonyMaxAge = maxAge
            )
        ) }
    }

    fun toggleExcludeSelfGotra(exclude: Boolean) {
        _uiState.update { it.copy(
            servicesA = it.servicesA.copy(
                                                excludeSelfGotra = exclude
            )
        ) }
    }

    fun toggleExcludeNanihalGotra(exclude: Boolean) {
        _uiState.update { it.copy(
            servicesA = it.servicesA.copy(
                                                excludeNanihalGotra = exclude
            )
        ) }
    }

    fun updateUserMatrimonyGotras(selfGotra: String, nanihalGotra: String) {
        _uiState.update {
            it.copy(
                servicesA = it.servicesA.copy(
                                                            userSelfGotraForMatrimony = selfGotra.trim().ifBlank { "चौहान" },
                    userNanihalGotraForMatrimony = nanihalGotra.trim().ifBlank { "भाटी" }
                )
            )
        }
    }

    fun setMatrimonyManglikFilter(status: ManglikStatus?) {
        _uiState.update { it.copy(
            servicesA = it.servicesA.copy(
                                                matrimonyManglikFilter = status
            )
        ) }
    }

    fun setMatrimonySearchQuery(query: String) {
        _uiState.update { it.copy(
            servicesA = it.servicesA.copy(
                                                matrimonySearchQuery = query
            )
        ) }
    }

    fun toggleMatrimonyShortlist(profileId: String) {
        val updated = SamajRepository.toggleMatrimonyShortlist(profileId)
        _uiState.update { state ->
            state.copy(
                servicesA = state.servicesA.copy(
                                                            matrimonyProfiles = updated
                )
            )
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
                servicesA = current.servicesA.copy(
                                                            matrimonyProfiles = updatedProfiles
                ),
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
        _uiState.update { it.copy(
            servicesA = it.servicesA.copy(
                                                jobsOrBusinessSubTab = subTab
            )
        ) }
    }

    fun setSelectedJobCategory(category: JobCategory?) {
        _uiState.update { it.copy(
            servicesA = it.servicesA.copy(
                                                selectedJobCategory = category
            )
        ) }
    }

    fun setJobBusinessSearchQuery(query: String) {
        _uiState.update { it.copy(
            servicesA = it.servicesA.copy(
                                                jobBusinessSearchQuery = query
            )
        ) }
    }

    fun applyForJob(jobId: String) {
        val updated = SamajRepository.markJobApplied(jobId)
        _uiState.update { state ->
            state.copy(
                servicesA = state.servicesA.copy(
                                                            jobListings = updated
                ),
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
                servicesA = state.servicesA.copy(
                                                            jobListings = updatedJobs
                ),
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
                servicesA = state.servicesA.copy(
                                                            businessListings = updatedBiz
                ),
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
                servicesB = state.servicesB.copy(
                                                            currentUserBloodGroup = bloodGroup,
                    isCurrentUserActiveDonor = isActiveDonor,
                    currentUserAllowBloodCall = allowCall,
                    bloodDonors = updatedDonors
                ),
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
                servicesB = it.servicesB.copy(
                                                            bloodFilterGroup = group,
                    bloodFilterState = stateName,
                    bloodFilterDistrict = districtName,
                    bloodFilterTehsil = tehsilName
                )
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
                servicesB = state.servicesB.copy(
                                                            bloodSosRequests = updatedSos
                ),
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
        _uiState.update { it.copy(
            servicesB = it.servicesB.copy(
                                                eventsOrCondolenceSubTab = subTab
            )
        ) }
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
            state.copy(
                servicesB = state.servicesB.copy(
                                                            calendarEvents = updated
                )
            )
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
                servicesB = state.servicesB.copy(
                                                            condolenceNotices = updated
                ),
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
                servicesB = state.servicesB.copy(
                                                            condolenceNotices = listOf(newNotice) + state.condolenceNotices
                ),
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
                servicesB = state.servicesB.copy(
                                                            mentorProfiles = updated
                ),
                statusBannerMessage = "मेंटर को आपका करियर मार्गदर्शन अनुरोध ('${studentTopicNote.ifBlank { "परीक्षा रणनीति" }}') भेज दिया गया है!"
            )
        }
    }

    // 6. VERIFIED DIGITAL SAMAJ ID CARD ACTIONS (डिजिटल पहचान पत्र)
    fun toggleDigitalIdOrientation() {
        _uiState.update { it.copy(
            servicesB = it.servicesB.copy(
                                                isDigitalIdHorizontal = !it.isDigitalIdHorizontal
            )
        ) }
    }

    fun setShowDigitalIdModalInProfile(show: Boolean) {
        _uiState.update { it.copy(
            servicesB = it.servicesB.copy(
                                                showDigitalIdModalInProfile = show
            )
        ) }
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
                servicesC = state.servicesC.copy(
                                                            donationCauses = updatedCauses,
                    donationReceipts = listOf(newReceipt) + state.donationReceipts,
                    latestGeneratedReceipt = newReceipt
                ),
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
        _uiState.update { it.copy(
            servicesC = it.servicesC.copy(
                                                latestGeneratedReceipt = null
            )
        ) }
    }

    // 8. DHARMASHALA & STUDENT HOSTEL BOOKING ACTIONS (धर्मशाला एवं छात्रावास बुकिंग)
    fun setStayCategoryFilter(category: StayFacilityCategory) {
        _uiState.update { it.copy(
            servicesC = it.servicesC.copy(
                                                selectedStayCategory = category
            )
        ) }
    }

    fun setStayCityFilter(city: String?) {
        _uiState.update { it.copy(
            servicesC = it.servicesC.copy(
                                                selectedStayCityFilter = city
            )
        ) }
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
                servicesC = state.servicesC.copy(
                                                            dharmashalaListings = updatedListings,
                    dharmashalaBookings = updatedBookings
                ),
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
        _uiState.update { it.copy(
            servicesC = it.servicesC.copy(
                                                selectedLegalCategory = category
            )
        ) }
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
                servicesC = state.servicesC.copy(
                                                            legalAdvisors = updated
                ),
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
                servicesC = state.servicesC.copy(
                                                            panchayatPolls = if (liveUpdated.isNotEmpty()) liveUpdated else updatedPolls
                ),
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
                servicesC = state.servicesC.copy(
                                                            panchayatPolls = listOf(newPoll) + state.panchayatPolls.filterNot { it.id == pollId }
                ),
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
                adminConfig = state.adminConfig.copy(
                                                            trustBankConfig = updatedConfig
                ),
                servicesC = state.servicesC.copy(
                                                            donationCauses = updatedCauses
                ),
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
                adminConfig = state.adminConfig.copy(
                                                            invalidatedReceiptNumbers = nextSet
                ),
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
                servicesC = state.servicesC.copy(
                                                            donationReceipts = listOf(newReceipt) + state.donationReceipts,
                    latestGeneratedReceipt = newReceipt
                ),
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
                adminConfig = state.adminConfig.copy(
                                                            kundaliMilanConfig = updatedCfg
                ),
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
                adminConfig = state.adminConfig.copy(
                                                            kundaliMilanConfig = updatedCfg
                ),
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
                adminConfig = state.adminConfig.copy(
                                                            kundaliMilanConfig = updatedCfg
                ),
                servicesA = state.servicesA.copy(
                                                            excludeSelfGotra = enforceSelfGotraExclusion,
                    excludeNanihalGotra = enforceNanihalGotraExclusion
                ),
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
                feedContent = state.feedContent.copy(
                                                            posts = state.posts.filterNot { it.id == postId }
                ),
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
                feedContent = state.feedContent.copy(
                                                            reels = state.reels.filterNot { it.id == reelId }
                ),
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
                feedContent = state.feedContent.copy(
                                                            stories = state.stories.filterNot { it.id == storyId }
                ),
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
                servicesB = state.servicesB.copy(
                                                            bloodDonors = state.bloodDonors.filterNot { it.id == donorId }
                ),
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
                adminControl = state.adminControl.copy(
                                                            blockedMemberIds = nextBlocked
                ),
                statusBannerMessage = msg
            )
        }
    }

    fun adminToggleVerifiedRajputiShield(memberUid: String) {
        if (!isVerifiedAdminSession()) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन या अधिकृत समाज सत्यापनकर्ता ही सदस्य को सत्यापित कर सकते हैं।")
            return
        }
        val adminUid = activeSignedInUid()
        val nowMs = System.currentTimeMillis()
        var targetName = "सदस्य"
        var newStatus = true
        _uiState.update { state ->
            val currentMember = state.allMembers.firstOrNull { it.uid == memberUid }
                ?: state.adminUsersByUid[memberUid]
                ?: if (state.currentUser.uid == memberUid) state.currentUser else null
            targetName = currentMember?.fullName?.ifBlank { "सदस्य" } ?: "सदस्य"
            newStatus = !(currentMember?.isVerifiedMember ?: false)
            val newStatusStr = if (newStatus) "VERIFIED" else "UNVERIFIED"
            val updatedMembers = state.allMembers.map { member ->
                if (member.uid == memberUid) {
                    member.copy(
                        isVerifiedMember = newStatus,
                        verificationStatus = newStatusStr,
                        verifiedAt = if (newStatus) nowMs else member.verifiedAt,
                        verifiedBy = if (newStatus) adminUid else member.verifiedBy
                    )
                } else {
                    member
                }
            }
            val updatedAdminUsers = state.adminUsersByUid.toMutableMap().apply {
                val existing = this[memberUid]
                if (existing != null) {
                    this[memberUid] = existing.copy(
                        isVerifiedMember = newStatus,
                        verificationStatus = newStatusStr,
                        verifiedAt = if (newStatus) nowMs else existing.verifiedAt,
                        verifiedBy = if (newStatus) adminUid else existing.verifiedBy
                    )
                }
            }
            val updatedCurrentUser = if (state.currentUser.uid == memberUid) {
                state.currentUser.copy(
                    isVerifiedMember = newStatus,
                    verificationStatus = newStatusStr,
                    verifiedAt = if (newStatus) nowMs else state.currentUser.verifiedAt,
                    verifiedBy = if (newStatus) adminUid else state.currentUser.verifiedBy
                ).also { saveCachedUserProfileSummary(appContextRef, it) }
            } else {
                state.currentUser
            }
            val updatedPrivacyQueue = state.adminControl.privacyVerificationQueue.map { rec ->
                if (rec.uid == memberUid) rec.copy(samajVerified = newStatus) else rec
            }
            state.copy(
                currentUser = updatedCurrentUser,
                directory = state.directory.copy(
                    allMembers = updatedMembers
                ),
                adminConfig = state.adminConfig.copy(
                    adminUsersByUid = updatedAdminUsers
                ),
                adminControl = state.adminControl.copy(
                    privacyVerificationQueue = updatedPrivacyQueue
                ),
                statusBannerMessage = if (newStatus) {
                    "🛡️ '$targetName' को समाज सत्यापन (Samaj Verified Shield) प्रदान किया गया!"
                } else {
                    "सदस्य '$targetName' का समाज सत्यापन हटा दिया गया है।"
                }
            )
        }
        val newStatusStr = if (newStatus) "VERIFIED" else "UNVERIFIED"
        latestUsersForDirectory = latestUsersForDirectory.map { entry ->
            if (entry.member.uid == memberUid) {
                entry.copy(
                    member = entry.member.copy(
                        isVerifiedMember = newStatus,
                        verificationStatus = newStatusStr,
                        verifiedAt = if (newStatus) nowMs else entry.member.verifiedAt,
                        verifiedBy = if (newStatus) adminUid else entry.member.verifiedBy
                    )
                )
            } else entry
        }
        latestDirectoryMembersFromFirestore = latestDirectoryMembersFromFirestore.map { member ->
            if (member.uid == memberUid) {
                member.copy(
                    isVerifiedMember = newStatus,
                    verificationStatus = newStatusStr,
                    verifiedAt = if (newStatus) nowMs else member.verifiedAt,
                    verifiedBy = if (newStatus) adminUid else member.verifiedBy
                )
            } else member
        }
        val repo = firebaseRepo ?: appContextRef?.let { FirebaseSamajRepository(it) } ?: return
        viewModelScope.launch {
            repo.setMemberVerificationStatusAtomic(
                targetUid = memberUid,
                verified = newStatus,
                adminUid = adminUid
            ).onFailure { t ->
                Log.w("SamajViewModel", "Atomic member verification write warning: ${t.message}")
            }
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
                feedContent = state.feedContent.copy(
                                                            customHistoryChapters = state.customHistoryChapters + newChapter
                ),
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
                feedContent = state.feedContent.copy(
                                                            customLineageKings = updatedList
                ),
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
                servicesB = state.servicesB.copy(
                                                            guidanceResources = listOf(newScheme) + state.guidanceResources
                ),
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
                adminConfig = state.adminConfig.copy(
                                                            adminPromptPreview = updatedPreview
                ),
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
                adminConfig = state.adminConfig.copy(
                                                            adminPromptPreview = state.adminPromptPreview.copy(
            stagedBannerHeadlineHindi = headline,
            stagedAnnouncementSubtextHindi = subtext,
            stagedCardTitleHindi = cardTitle,
            stagedCardBodyHindi = cardBody,
            stagedThemePresetId = themePresetId.coerceIn(0, 2)
        )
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
                feedContent = state.feedContent.copy(
                                                            posts = listOf(adminPost) + state.posts
                ),
                adminConfig = state.adminConfig.copy(
                                                            adminPromptPreview = preview.copy(
            isLiveAppliedToApp = true,
            appliedHistoryLogs = listOf(logEntry) + preview.appliedHistoryLogs
        )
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
                adminConfig = state.adminConfig.copy(
                                                            ugcAbuseReports = listOf(reportSummary) + state.ugcAbuseReports
                ),
                adminControl = state.adminControl.copy(
                                                            ugcModerationQueue = listOf(newQueueItem) + state.ugcModerationQueue
                ),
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
                adminControl = state.adminControl.copy(
                                                            subAdminCoordinators = listOf(newCoord) + state.subAdminCoordinators
                ),
                directory = state.directory.copy(
                                                            allMembers = updatedMembers
                ),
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
                    m.copy(
                        adminRole = AdminRole.NONE,
                            adminState = "",
                            adminDistrict = ""
                    )
                } else {
                    m
                }
            }
            state.copy(
                adminControl = state.adminControl.copy(
                                                            subAdminCoordinators = updated
                ),
                directory = state.directory.copy(
                                                            allMembers = updatedMembers
                ),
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
                state.copy(
                    statusBannerMessage = "⛔ स्टेट एडमिन केवल अपने निर्धारित राज्य ($assignedState) की पोस्ट ही हटा सकते हैं।"
                )
            } else {
                state.copy(
                    feedContent = state.feedContent.copy(
                                                                        posts = state.posts.filterNot { it.id == postId }
                    ),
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
                state.copy(
                    statusBannerMessage = "⛔ स्टेट एडमिन केवल अपने निर्धारित राज्य ($assignedState) की रील ही हटा सकते हैं।"
                )
            } else {
                state.copy(
                    feedContent = state.feedContent.copy(
                                                                        reels = state.reels.filterNot { it.id == reelId }
                    ),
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
                directory = state.directory.copy(
                    allMembers = updatedMembers
                ),
                statusBannerMessage = "✅ डिस्ट्रिक्ट एडमिन (${state.adminDistrict}) द्वारा '$fullName' का बायो-डाटा एवं KYC सत्यापन अपडेट कर दिया गया है!"
            )
        }
        val repo = firebaseRepo ?: appContextRef?.let { FirebaseSamajRepository(it) } ?: return
        val adminUid = activeSignedInUid()
        viewModelScope.launch {
            repo.setMemberVerificationStatusAtomic(
                targetUid = memberUid,
                verified = isVerified,
                adminUid = adminUid
            ).onFailure { t ->
                Log.w("SamajViewModel", "District admin verification write warning: ${t.message}")
            }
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
                adminControl = state.adminControl.copy(
                                                            subAdminCoordinators = updated
                ),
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
                adminControl = state.adminControl.copy(
                                                            ugcModerationQueue = remaining
                ),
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
                adminControl = state.adminControl.copy(
                                                            ugcModerationQueue = remainingQueue
                ),
                feedContent = state.feedContent.copy(
                                                            posts = updatedPosts,
                    reels = updatedReels
                ),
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
                adminControl = state.adminControl.copy(
                                                            ugcModerationQueue = remainingQueue
                ),
                feedContent = state.feedContent.copy(
                                                            posts = updatedPosts,
                    reels = updatedReels
                ),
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
                adminControl = state.adminControl.copy(
                                                            broadcastHistory = listOf(newBroadcast) + state.broadcastHistory
                ),
                adminConfig = state.adminConfig.copy(
                                                            homeDynamicBanners = listOf(autoBanner) + state.homeDynamicBanners
                ),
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
                adminControl = state.adminControl.copy(
                                                            exportedReportsLog = listOf(report) + state.exportedReportsLog,
                    activeExportPreviewReport = report
                ),
                statusBannerMessage = "📊 '${datasetType.hindiTitle}' की ${format.label} रिपोर्ट (${report.fileName}) सफलतापूर्वक तैयार हो गई है!"
            )
        }
    }

    fun adminDismissExportPreview() {
        _uiState.update { it.copy(
            adminControl = it.adminControl.copy(
                                                activeExportPreviewReport = null
            )
        ) }
    }

    // SYSTEM 5: Verification Badge Controller (Rajputi Shield KYC Bulk & Individual Actions)
    fun adminVerifyAllPendingMembersKyc() {
        _uiState.update { state ->
            val updatedMembers = state.allMembers.map { it.copy(isVerifiedMember = true) }
            val updatedCurrent = state.currentUser.copy(isVerifiedMember = true)
            state.copy(
                currentUser = updatedCurrent,
                directory = state.directory.copy(
                    allMembers = updatedMembers
                ),
                statusBannerMessage = "🛡️ सभी ${updatedMembers.size} समाज सदस्यों को सत्यापित राजपूती शील्ड (Verified KYC Badge) प्रदान कर दिया गया है!"
            )
        }
        val repo = firebaseRepo ?: appContextRef?.let { FirebaseSamajRepository(it) } ?: return
        val adminUid = activeSignedInUid()
        val pendingUids = _uiState.value.allMembers.mapNotNull { it.uid.takeIf { id -> id.isNotBlank() } }
        viewModelScope.launch {
            pendingUids.forEach { mUid ->
                repo.setMemberVerificationStatusAtomic(
                    targetUid = mUid,
                    verified = true,
                    adminUid = adminUid
                )
            }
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
                adminConfig = state.adminConfig.copy(
                                                            homeDynamicBanners = nextList
                ),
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
                adminConfig = state.adminConfig.copy(
                                                            homeDynamicBanners = updated
                ),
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
                adminConfig = state.adminConfig.copy(
                                                            homeDynamicBanners = updated
                ),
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
                adminConfig = state.adminConfig.copy(
                                                            homeDynamicBanners = remaining
                ),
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
                adminControl = state.adminControl.copy(
                                                            blockedMemberIds = nextBlockedIds,
                    blockedAuthorNames = nextBlockedNames
                ),
                feedContent = state.feedContent.copy(
                                                            posts = filteredPosts,
                    reels = filteredReels,
                    stories = filteredStories
                ),
                chat = state.chat.copy(
                                                            chatRooms = filteredChatRooms
                ),
                selectedMemberBioModal = nextModal,
                statusBannerMessage = "🚫 '$cleanName' को ब्लॉक कर दिया गया है। उनके सभी पोस्ट, रील्स व चैट संदेश हटा दिए गए हैं।"
            )
        }
    }

    internal fun isRecentLoginRequiredThrowable(throwable: Throwable?): Boolean {
        var cursor: Throwable? = throwable
        while (cursor != null) {
            if (cursor is FirebaseAuthRecentLoginRequiredException) return true
            cursor = cursor.cause
        }
        return false
    }

    internal fun applyAccountDeletionFailureState(
        throwable: Throwable?,
        providerIds: List<String> = emptyList(),
        fallbackPhone: String = ""
    ) {
        if (isRecentLoginRequiredThrowable(throwable)) {
            _uiState.update { st ->
                st.copy(
                    accountDeletion = AccountDeletionUiState(
                        isDeletingAccount = false,
                        showReauthDialog = true,
                        reauthReasonHindi = "सुरक्षा के लिए अकाउंट स्थायी रूप से डिलीट करने से पहले कृपया अपनी पहचान पुनः सत्यापित (Re-authenticate) करें।",
                        reauthErrorHindi = null,
                        reauthPhoneInput = fallbackPhone.filter { it.isDigit() }.takeLast(10),
                        providerIds = providerIds
                    )
                )
            }
        } else {
            val errMsg = throwable?.localizedMessage?.takeIf { it.isNotBlank() } ?: "कृपया पुनः प्रयास करें"
            _uiState.update { st ->
                st.copy(
                    accountDeletion = st.accountDeletion.copy(
                        isDeletingAccount = false,
                        isReauthenticating = false,
                        reauthErrorHindi = if (st.accountDeletion.showReauthDialog) "अकाउंट डिलीट विफल: $errMsg" else null
                    ),
                    statusBannerMessage = "अकाउंट डिलीट करने में त्रुटि: $errMsg"
                )
            }
        }
    }

    private fun finalizeDeletedAccountUiAndSession(deletedUid: String) {
        val ctx = appContextRef
        clearCachedUserProfileSummary(ctx)
        if (ctx != null && deletedUid.isNotBlank()) {
            com.example.data.ReelUploadQueueManager.queueFlow.value
                .filter { it.ownerUid == deletedUid }
                .forEach { item ->
                    runCatching { com.example.data.ReelUploadQueueManager.discardItem(ctx, item.id) }
                }
        }
        stopLiveFirestoreSync()
        UserPresenceLiveBridge.clear()
        runCatching { Firebase.auth.signOut() }
        _uiState.value = SamajUiState(
            auth = AuthProfileState(
                isShowingLoginScreen = true
            ),
            loading = AppLoadingState(
                isLoadingFeed = false,
                isLoadingDirectory = false,
                isLoadingEvents = false,
                isLoadingProfile = false
            ),
            statusBannerMessage = "आपका अकाउंट, बायो-डाटा, पोस्ट्स, रील्स, स्टोरेज मीडिया और चैट स्थायी रूप से डिलीट कर दिए गए हैं।"
        )
    }

    fun deleteCurrentUserAccountAndData() {
        if (_uiState.value.accountDeletion.isDeletingAccount) return
        val currentState = _uiState.value
        val currentUid = (currentState.firebaseAuthUid ?: currentState.currentUser.uid).trim()
        val repo = firebaseRepo
        _uiState.update {
            it.copy(
                accountDeletion = it.accountDeletion.copy(
                    isDeletingAccount = true,
                    reauthErrorHindi = null
                )
            )
        }
        viewModelScope.launch {
            val deleteResult = withContext(NonCancellable) {
                if (repo != null && currentUid.isNotBlank()) {
                    repo.deleteUserAccountData(currentUid)
                } else {
                    Result.success(Unit)
                }
            }
            if (deleteResult.isSuccess) {
                withContext(NonCancellable) {
                    finalizeDeletedAccountUiAndSession(currentUid)
                }
            } else {
                val authUser = runCatching { Firebase.auth.currentUser }.getOrNull()
                val providers = authUser?.providerData
                    ?.mapNotNull { it.providerId }
                    ?.filter { it.isNotBlank() && it != "firebase" }
                    .orEmpty()
                val phone = authUser?.phoneNumber.orEmpty().ifBlank { currentState.currentUser.publicPhoneIfAllowed }
                applyAccountDeletionFailureState(
                    throwable = deleteResult.exceptionOrNull(),
                    providerIds = providers,
                    fallbackPhone = phone
                )
            }
        }
    }

    fun dismissAccountReauthDialog() {
        _uiState.update {
            it.copy(
                accountDeletion = AccountDeletionUiState()
            )
        }
    }

    fun setAccountReauthError(message: String) {
        _uiState.update {
            it.copy(
                accountDeletion = it.accountDeletion.copy(
                    isReauthenticating = false,
                    isSendingReauthOtp = false,
                    reauthErrorHindi = message
                )
            )
        }
    }

    fun sendReauthOtpForAccountDeletion(phoneInput: String, activity: Activity?) {
        val cleanPhone = phoneInput.filter { it.isDigit() }.takeLast(10)
        if (!INDIAN_MOBILE_REGEX.matches(cleanPhone)) {
            setAccountReauthError("कृपया मान्य 10 अंकों का भारतीय मोबाइल नंबर दर्ज करें।")
            return
        }
        if (activity == null) {
            setAccountReauthError("SMS OTP भेजने के लिए सक्रिय स्क्रीन उपलब्ध नहीं है।")
            return
        }
        SamajApplication.ensureFirebaseInitialized(activity)
        _uiState.update {
            it.copy(
                accountDeletion = it.accountDeletion.copy(
                    reauthPhoneInput = cleanPhone,
                    isSendingReauthOtp = true,
                    reauthErrorHindi = null
                )
            )
        }
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                _uiState.update {
                    it.copy(
                        accountDeletion = it.accountDeletion.copy(isSendingReauthOtp = false)
                    )
                }
                reauthenticateAndDeleteAccount(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                _uiState.update {
                    it.copy(
                        accountDeletion = it.accountDeletion.copy(
                            isSendingReauthOtp = false,
                            reauthErrorHindi = "OTP भेजने में समस्या: ${e.localizedMessage ?: "कृपया पुनः प्रयास करें"}"
                        )
                    )
                }
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                _uiState.update {
                    it.copy(
                        accountDeletion = it.accountDeletion.copy(
                            isSendingReauthOtp = false,
                            isReauthOtpSent = true,
                            reauthVerificationId = verificationId,
                            reauthErrorHindi = null
                        )
                    )
                }
            }
        }
        val options = PhoneAuthOptions.newBuilder(Firebase.auth)
            .setPhoneNumber("+91$cleanPhone")
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    fun verifyReauthOtpAndDeleteAccount(otpCode: String) {
        val cleanOtp = otpCode.filter { it.isDigit() }.take(6)
        val verificationId = _uiState.value.accountDeletion.reauthVerificationId
        if (cleanOtp.length != 6 || verificationId.isNullOrBlank()) {
            setAccountReauthError("कृपया मान्य 6 अंकों का OTP दर्ज करें।")
            return
        }
        val credential = PhoneAuthProvider.getCredential(verificationId, cleanOtp)
        reauthenticateAndDeleteAccount(credential)
    }

    fun reauthenticateWithGoogleIdTokenAndDeleteAccount(idToken: String) {
        if (idToken.isBlank()) {
            setAccountReauthError("Google टोकन प्राप्त नहीं हो सका।")
            return
        }
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        reauthenticateAndDeleteAccount(credential)
    }

    fun reauthenticateWithEmailPasswordAndDeleteAccount(email: String, password: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.isBlank()) {
            setAccountReauthError("कृपया ईमेल और पासवर्ड दोनों दर्ज करें।")
            return
        }
        val credential = EmailAuthProvider.getCredential(cleanEmail, password)
        reauthenticateAndDeleteAccount(credential)
    }

    private fun reauthenticateAndDeleteAccount(credential: AuthCredential) {
        val repo = firebaseRepo ?: run {
            setAccountReauthError("डेटाबेस कनेक्शन उपलब्ध नहीं है।")
            return
        }
        val currentUid = (
            _uiState.value.firebaseAuthUid?.takeIf { it.isNotBlank() }
                ?: _uiState.value.currentUser.uid.takeIf { it.isNotBlank() }
                ?: runCatching { Firebase.auth.currentUser?.uid }.getOrNull().orEmpty()
            ).trim()
        _uiState.update {
            it.copy(
                accountDeletion = it.accountDeletion.copy(
                    isReauthenticating = true,
                    reauthErrorHindi = null
                )
            )
        }
        viewModelScope.launch {
            val reauthResult = withContext(NonCancellable) {
                repo.reauthenticateCurrentUser(credential)
            }
            if (reauthResult.isFailure) {
                val err = reauthResult.exceptionOrNull()?.localizedMessage ?: "पहचान सत्यापन विफल रहा।"
                _uiState.update {
                    it.copy(
                        accountDeletion = it.accountDeletion.copy(
                            isReauthenticating = false,
                            reauthErrorHindi = err
                        )
                    )
                }
                return@launch
            }
            val deleteResult = withContext(NonCancellable) {
                repo.deleteUserAccountData(currentUid)
            }
            if (deleteResult.isSuccess) {
                withContext(NonCancellable) {
                    finalizeDeletedAccountUiAndSession(currentUid)
                }
            } else {
                _uiState.update {
                    it.copy(
                        accountDeletion = it.accountDeletion.copy(
                            isReauthenticating = false,
                            reauthErrorHindi = deleteResult.exceptionOrNull()?.localizedMessage
                                ?: "अकाउंट डिलीट नहीं हो सका, कृपया पुनः प्रयास करें।"
                        )
                    )
                }
            }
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
                    adminModules = state.adminModules.copy(
                                                                        toxicWordFilterConfig = state.toxicWordFilterConfig.copy(
                totalFilteredAttempts = state.toxicWordFilterConfig.totalFilteredAttempts + 1
            )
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
                adminConfig = state.adminConfig.copy(
                                                            maintenanceConfig = updatedConfig
                ),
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
                adminConfig = state.adminConfig.copy(
                                                            versionControlConfig = nextConfig,
                    simulatedClientVersionCode = simulatedClientCode
                ),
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
                adminConfig = it.adminConfig.copy(
                                                            simulatedClientVersionCode = code
                ),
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
                adminConfig = state.adminConfig.copy(
                                                            communityExpenses = listOf(newExpense) + state.communityExpenses
                ),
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
                adminConfig = state.adminConfig.copy(
                                                            communityExpenses = state.communityExpenses.filterNot { it.id == expenseId }
                ),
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
            state.copy(
                adminConfig = state.adminConfig.copy(
                                                            auditLogs = listOf(newEntry) + state.auditLogs.take(50)
                )
            )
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
                adminConfig = state.adminConfig.copy(
                                                            auditLogs = emptyList()
                ),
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
                state.copy(
                    statusBannerMessage = "यह शब्द पहले से ही ब्लैकलिस्ट में मौजूद है।"
                )
            } else {
                state.copy(
                    adminModules = state.adminModules.copy(
                                                                        toxicWordFilterConfig = state.toxicWordFilterConfig.copy(
                blacklistedWords = existing + clean
            )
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
                adminModules = state.adminModules.copy(
                                                            toxicWordFilterConfig = state.toxicWordFilterConfig.copy(
            blacklistedWords = updated
        )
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
                adminModules = state.adminModules.copy(
                                                            toxicWordFilterConfig = state.toxicWordFilterConfig.copy(
            isFilterEnabled = enabled
        )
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
                adMobMedia = state.adMobMedia.copy(
                                                            popupBannerConfig = updated
                ),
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
                        adMobMedia = it.adMobMedia.copy(
                                                                                    isUploadingPopupBanner = false,
                            popupBannerUploadProgress = 0f,
                            popupBannerUploadError = "चयनित मीडिया फ़ाइल पढ़ी नहीं जा सकी।"
                        )
                    )
                }
                return
            }
            val uid = _uiState.value.firebaseAuthUid ?: "super_admin"
            _uiState.update {
                it.copy(
                    adMobMedia = it.adMobMedia.copy(
                                                                        isUploadingPopupBanner = true,
                        popupBannerUploadProgress = 0.02f,
                        popupBannerUploadError = null
                    ),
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
                            st.copy(
                                adMobMedia = st.adMobMedia.copy(
                                                                                                            popupBannerUploadProgress = progress.coerceIn(0f, 1f)
                                )
                            )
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
                                adMobMedia = st.adMobMedia.copy(
                                                                                                            popupBannerConfig = finalConfig,
                                    hasDismissedPopupBannerInSession = false,
                                    isUploadingPopupBanner = false,
                                    popupBannerUploadProgress = 1f,
                                    popupBannerUploadError = null
                                ),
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
                                adMobMedia = st.adMobMedia.copy(
                                                                                                            isUploadingPopupBanner = false,
                                    popupBannerUploadProgress = 0f,
                                    popupBannerUploadError = saveResult.exceptionOrNull()?.localizedMessage
                            ?: "Firestore में बैनर सहेजा नहीं जा सका।"
                                )
                            )
                        }
                    }
                }.onFailure { err ->
                    _uiState.update { st ->
                        st.copy(
                            adMobMedia = st.adMobMedia.copy(
                                                                                                isUploadingPopupBanner = false,
                                popupBannerUploadProgress = 0f,
                                popupBannerUploadError = err.localizedMessage ?: "मीडिया अपलोड विफल रहा।"
                            )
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
                adMobMedia = state.adMobMedia.copy(
                                                            popupBannerConfig = updated,
                    hasDismissedPopupBannerInSession = false,
                    popupBannerUploadError = null
                ),
                statusBannerMessage = "✨ होम पॉपअप घोषणा बैनर एवं डेस्टिनेशन लिंक सफलतापूर्वक अपडेट हो गया!"
            )
        }
        if (repo != null) {
            viewModelScope.launch {
                val saveRes = repo.savePopupBannerConfig(updated)
                if (saveRes.isFailure) {
                    _uiState.update { st ->
                        st.copy(
                            adMobMedia = st.adMobMedia.copy(
                                                                                                popupBannerUploadError = saveRes.exceptionOrNull()?.localizedMessage
                        ?: "Firestore में बैनर सहेजा नहीं जा सका।"
                            )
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
        _uiState.update { it.copy(
            adMobMedia = it.adMobMedia.copy(
                                                popupBannerUploadError = null
            )
        ) }
    }

    fun dismissPopupBannerForSession() {
        _uiState.update { it.copy(
            adMobMedia = it.adMobMedia.copy(
                                                hasDismissedPopupBannerInSession = true
            )
        ) }
    }

    fun resetPopupBannerSession() {
        _uiState.update { it.copy(
            adMobMedia = it.adMobMedia.copy(
                                                hasDismissedPopupBannerInSession = false
            )
        ) }
    }

    // ========================================================================
    // 8) TWO-WAY LIVE EMERGENCY LOCATION TRACKING & ROUTE ASSISTANCE SYSTEM
    // ========================================================================

    fun updateSelectedDistressReason(noteHindi: String) {
        _uiState.update {
            it.copy(
                servicesC = it.servicesC.copy(
                                                            selectedDistressReasonHindi = noteHindi.trim().ifBlank {
        EmergencyRadarSampleRepository.presetDistressReasonsHindi.first()
    }
                )
            )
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
                currentUser = state.currentUser.copy(
                    latitude = latitude,
                    longitude = longitude,
                    locationUpdatedAtMillis = System.currentTimeMillis()
                ),
                servicesC = state.servicesC.copy(
                                                            liveUserLocationLatLng = EmergencyLatLng(
            latitude = latitude,
            longitude = longitude,
            landmarkHindi = resolvedLabel
        )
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
                servicesC = it.servicesC.copy(
                                                            incomingEmergencyAlert = alert
                ),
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
                servicesC = it.servicesC.copy(
                                                            incomingEmergencyAlert = null,
                    activeEmergencyTrackingSession = session,
                    isShowingLiveTrackingFullScreen = true
                ),
                statusBannerMessage = "✅ ${alert.helperNameHindi} ने सहायता स्वीकार कर ली है! लाइव टू-वे नेविगेशन प्रारंभ।"
            )
        }
    }

    fun declineEmergencyAlert() {
        val declinedHelperName = _uiState.value.incomingEmergencyAlert?.helperNameHindi ?: "सहायक"
        _uiState.update {
            it.copy(
                servicesC = it.servicesC.copy(
                                                            incomingEmergencyAlert = null
                ),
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
            it.copy(
                servicesC = it.servicesC.copy(
                                                            activeEmergencyTrackingSession = updatedSession
                )
            )
        }
    }

    fun togglePauseLiveTrackingSimulation() {
        _uiState.update { state ->
            val session = state.activeEmergencyTrackingSession ?: return@update state
            state.copy(
                servicesC = state.servicesC.copy(
                                                            activeEmergencyTrackingSession = session.copy(
            isSimulationPaused = !session.isSimulationPaused
        )
                )
            )
        }
    }

    fun resetLiveTrackingSimulationToStart() {
        _uiState.update { state ->
            val session = state.activeEmergencyTrackingSession ?: return@update state
            val firstWp = session.routeWaypoints.firstOrNull()
            state.copy(
                servicesC = state.servicesC.copy(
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
                servicesC = state.servicesC.copy(
                                                            activeEmergencyTrackingSession = session.copy(
            isGpsPermissionGranted = granted,
            realDeviceGpsLocation = realLoc
        )
                )
            )
        }
    }

    fun setShowLiveTrackingFullScreen(show: Boolean) {
        _uiState.update { it.copy(
            servicesC = it.servicesC.copy(
                                                isShowingLiveTrackingFullScreen = show
            )
        ) }
    }

    fun endEmergencyTrackingSession() {
        _uiState.update { state ->
            state.copy(
                servicesC = state.servicesC.copy(
                                                            activeEmergencyTrackingSession = null,
                    isShowingLiveTrackingFullScreen = false,
                    completedEmergencySessionsCount = state.completedEmergencySessionsCount + 1
                ),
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
                    historyAndBlueTick = it.historyAndBlueTick.copy(
                                                                        showBlueTickSubscriptionDialog = false
                    ),
                    statusBannerMessage = "ब्लू टिक सदस्यता सेवा अभी अस्थायी रूप से बंद है।"
                )
            }
            return
        }
        _uiState.update {
            it.copy(
                historyAndBlueTick = it.historyAndBlueTick.copy(
                                                            showBlueTickSubscriptionDialog = show,
                    blueTickStatusMessage = if (show) null else it.blueTickStatusMessage
                )
            )
        }
        if (show) {
            refreshBlueTickStoreCatalog()
        }
    }

    fun dismissBlueTickStatusMessage() {
        _uiState.update { it.copy(
            historyAndBlueTick = it.historyAndBlueTick.copy(
                                                blueTickStatusMessage = null
            )
        ) }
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
                it.copy(
                    historyAndBlueTick = it.historyAndBlueTick.copy(
                                                                        blueTickStatusMessage = "⚠️ यह प्लान वर्तमान में सुपर एडमिन द्वारा बंद (Inactive) किया गया है।"
                    )
                )
            }
            return
        }
        val uid = _uiState.value.firebaseAuthUid ?: _uiState.value.currentUser.uid
        if (uid.isBlank()) {
            _uiState.update {
                it.copy(
                    historyAndBlueTick = it.historyAndBlueTick.copy(
                                                                        blueTickStatusMessage = "⚠️ ब्लू टिक प्लान खरीदने के लिए कृपया पहले लॉगिन करें।"
                    )
                )
            }
            return
        }
        if (activity == null) {
            _uiState.update {
                it.copy(
                    historyAndBlueTick = it.historyAndBlueTick.copy(
                                                                        blueTickStatusMessage = "⚠️ Google Play भुगतान स्क्रीन खोलने में समस्या आई। कृपया पुनः प्रयास करें।"
                    )
                )
            }
            return
        }

        lastPendingPurchasedPlanId = plan.id
        _uiState.update {
            it.copy(
                historyAndBlueTick = it.historyAndBlueTick.copy(
                                                            isProcessingBlueTickPurchase = true,
                    blueTickStatusMessage = "🔄 Google Play Billing के माध्यम से '${plan.name}' की भुगतान प्रक्रिया शुरू हो रही है..."
                )
            )
        }

        val bm = ensureBillingManager(activity)
        viewModelScope.launch {
            val result = bm.launchPurchase(activity = activity, plan = plan, userUid = uid)
            result.onFailure { err ->
                _uiState.update {
                    it.copy(
                        historyAndBlueTick = it.historyAndBlueTick.copy(
                                                                                    isProcessingBlueTickPurchase = false,
                            blueTickStatusMessage = "ℹ️ ${err.message ?: "Google Play Store अभी उपलब्ध नहीं है। आप बिना प्लान के भी पूरा ऐप उपयोग कर सकते हैं।"}"
                        )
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
                historyAndBlueTick = it.historyAndBlueTick.copy(
                                                            isProcessingBlueTickPurchase = true,
                    blueTickStatusMessage = "🔐 Google Play रसीद व बैकएंड सत्यापन जारी है..."
                )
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
                            currentUser = updatedUser,
                            historyAndBlueTick = state.historyAndBlueTick.copy(
                                                                                                isProcessingBlueTickPurchase = false,
                                blueTickStatusMessage = "✅ सत्यापन सफल! आपके अकाउंट पर '${record.planName}' ब्लू टिक बैज सक्रिय हो गया है।"
                            ),
                            directory = state.directory.copy(
                                                                                                allMembers = state.allMembers.map { m ->
                        if (m.uid == uid) updatedUser.copy(publicPhoneIfAllowed = m.publicPhoneIfAllowed) else m
                    }
                            ),
                            statusBannerMessage = "✅ ब्लू टिक बैज सक्रिय हो गया (${record.planName})!"
                        )
                    }
                }.onFailure { err ->
                    processedPurchaseTokens.remove(token)
                    _uiState.update {
                        it.copy(
                            historyAndBlueTick = it.historyAndBlueTick.copy(
                                                                                                isProcessingBlueTickPurchase = false,
                                blueTickStatusMessage = "❌ रसीद सत्यापन असफल: ${err.message ?: "कृपया पुनः प्रयास करें।"}"
                            )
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
                        historyAndBlueTick = it.historyAndBlueTick.copy(
                                                                                    isProcessingBlueTickPurchase = false,
                            blueTickStatusMessage = "❌ रसीद सत्यापन में अस्थायी त्रुटि: ${t.message ?: "कृपया पुनः प्रयास करें।"}"
                        )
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
                    it.copy(
                        statusBannerMessage = "❌ प्लान अपडेट विफल: ${err.message}"
                    )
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
                    it.copy(
                        statusBannerMessage = "✅ प्लान स्थिति बदली गई: $stateLabel"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "❌ प्लान स्थिति बदलने में त्रुटि: ${err.message}"
                    )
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
                        adminConfig = state.adminConfig.copy(
                                                                                    adminUsersByUid = updatedAdminMap
                        ),
                        directory = state.directory.copy(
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
                }
                        ),
                        statusBannerMessage = "✅ सदस्य को '$resolvedPlanName' ब्लू टिक प्रदान किया गया।"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "❌ ब्लू टिक प्रदान करने में त्रुटि: ${err.message}"
                    )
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
                        adminConfig = state.adminConfig.copy(
                                                                                    adminUsersByUid = updatedAdminMap
                        ),
                        directory = state.directory.copy(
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
                }
                        ),
                        statusBannerMessage = "🚫 सदस्य का ब्लू टिक हटा दिया (Revoke) गया है।"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "❌ ब्लू टिक हटाने में त्रुटि: ${err.message}"
                    )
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
                        adminConfig = state.adminConfig.copy(
                                                                                    appControlConfig = state.appControlConfig.copy(
                    disabledFeatures = updatedMap,
                    lastUpdatedByUid = adminUid,
                    lastUpdatedAtMillis = System.currentTimeMillis()
                )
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
                    it.copy(
                        statusBannerMessage = "❌ रिमोट मॉड्यूल कंट्रोल में त्रुटि: ${err.message}"
                    )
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
                        adminConfig = state.adminConfig.copy(
                                                                                    appControlConfig = state.appControlConfig.copy(
                    safeModeEnabled = enabled,
                    lastUpdatedByUid = adminUid,
                    lastUpdatedAtMillis = System.currentTimeMillis()
                )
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
                    it.copy(
                        statusBannerMessage = "❌ Safe Mode अपडेट में त्रुटि: ${err.message}"
                    )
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
                        adminConfig = state.adminConfig.copy(
                                                                                    appControlConfig = state.appControlConfig.copy(
                    cacheClearNonce = nonce,
                    lastUpdatedByUid = adminUid,
                    lastUpdatedAtMillis = nonce
                )
                        ),
                        statusBannerMessage = "🧹 रिमोट कैश-क्लियर फ्लैग भेज दिया गया! अगला ऐप खोलने पर सभी उपयोगकर्ताओं का कैश साफ होगा।"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "❌ कैश-क्लियर ट्रिगर करने में त्रुटि: ${err.message}"
                    )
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
                        adminConfig = state.adminConfig.copy(
                                                                                    appErrorLogs = state.appErrorLogs.map { entry ->
                    if (entry.id in idSet) {
                        entry.copy(
                            resolved = resolved,
                            resolvedByUid = if (resolved) adminUid else ""
                        )
                    } else entry
                }
                        ),
                        statusBannerMessage = if (resolved) {
                    "✅ यह एरर ग्रुप Resolved (हल) चिह्नित कर दिया गया।"
                } else {
                    "🔄 यह एरर ग्रुप पुनः सक्रिय (Reopened) कर दिया गया।"
                }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "❌ स्थिति अपडेट करने में त्रुटि: ${err.message}"
                    )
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
    private val _adConfigAuditLogsFlow = MutableStateFlow<List<com.example.model.AdConfigAuditEntry>>(emptyList())
    val adConfigAuditLogsFlow: StateFlow<List<com.example.model.AdConfigAuditEntry>> = _adConfigAuditLogsFlow.asStateFlow()

    fun refreshAdConfigAuditLogs() {
        val repo = firebaseRepo ?: appContextRef?.let { ensureRepo(it) } ?: return
        viewModelScope.launch {
            _adConfigAuditLogsFlow.value = repo.fetchRecentAdConfigAuditLogs()
        }
    }

    fun saveRemoteAdControlConfig(
        config: RemoteAdControlConfig,
        auditSummary: String = "",
        onResult: ((Result<Unit>) -> Unit)? = null
    ) {
        val repo = firebaseRepo ?: appContextRef?.let { ensureRepo(it) } ?: run {
            onResult?.invoke(Result.failure(IllegalStateException("सर्वर से कनेक्शन उपलब्ध नहीं है।")))
            return
        }
        val adminUid = currentAdminOrSuperUid()
        val adminEmail = runCatching { Firebase.auth.currentUser?.email.orEmpty() }.getOrDefault("")
        val now = System.currentTimeMillis()
        val effectiveSummary = auditSummary.ifBlank {
            "Master=${if (config.masterAdsEnabled) "ON" else "OFF"}, " +
                "AdMob=${if (config.admobEnabled) "ON" else "OFF"}, " +
                "Meta=${if (config.metaEnabled) "ON" else "OFF"}, " +
                "InMobi=${if (config.inmobiEnabled) "ON" else "OFF"}, " +
                "Banner=${if (config.bannerEnabled) "ON" else "OFF"}, " +
                "Int=${if (config.interstitialEnabled) "ON" else "OFF"}, " +
                "Native=${if (config.nativeEnabled) "ON" else "OFF"}, " +
                "Gap=${config.safeInterstitialCooldownSeconds()}s"
        }
        viewModelScope.launch {
            val result = repo.saveAdControlConfig(config, adminUid, adminEmail, effectiveSummary)
            result.onSuccess {
                val safeCfg = config.copy(
                    admobAppId = config.effectiveAdMobAppId(),
                    bannerAdUnitId = config.effectiveBannerAdUnitId(),
                    interstitialAdUnitId = config.effectiveInterstitialAdUnitId(),
                    nativeAdUnitId = config.effectiveNativeAdUnitId(),
                    metaAppId = config.effectiveMetaAppId(),
                    inmobiAccountId = config.effectiveInMobiAccountId(),
                    inmobiAppKey = config.effectiveInMobiAppKey(),
                    inmobiBannerPlacementId = config.effectiveInMobiPlacementId(AdType.BANNER),
                    inmobiInterstitialPlacementId = config.effectiveInMobiPlacementId(AdType.INTERSTITIAL),
                    inmobiNativePlacementId = config.effectiveInMobiPlacementId(AdType.NATIVE),
                    autoRecoveryCooldownMinutes = config.safeCooldownMinutes(),
                    interstitialCooldownSeconds = config.safeInterstitialCooldownSeconds(),
                    interstitialClickThreshold = config.safeInterstitialClickThreshold(),
                    nativeAdEveryNPosts = config.safeNativeAdEveryNPosts(),
                    bannerRefreshSeconds = config.safeBannerRefreshSeconds(),
                    lastUpdatedByUid = adminUid,
                    lastUpdatedByEmail = adminEmail,
                    lastUpdatedAtMillis = now,
                    lastAuditSummary = effectiveSummary
                )
                com.example.ui.components.AdConfigManager.publishConfig(appContextRef, safeCfg)
                _uiState.update {
                    it.copy(
                        adMobMedia = it.adMobMedia.copy(adControlConfig = safeCfg),
                        statusBannerMessage = "✅ Ads Mediation सेटिंग्स सफलतापूर्वक सेव हो गईं!"
                    )
                }
                refreshAdConfigAuditLogs()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "❌ Ads सेटिंग्स सहेजने में त्रुटि: ${err.message}"
                    )
                }
            }
            onResult?.invoke(result)
        }
    }

    fun saveAppRuntimeConfig(
        config: com.example.model.AppRuntimeConfig,
        auditSummary: String = "",
        onResult: ((Result<Unit>) -> Unit)? = null
    ) {
        val repo = firebaseRepo ?: appContextRef?.let { ensureRepo(it) } ?: run {
            onResult?.invoke(Result.failure(IllegalStateException("सर्वर से कनेक्शन उपलब्ध नहीं है।")))
            return
        }
        val adminUid = currentAdminOrSuperUid()
        val adminEmail = runCatching { Firebase.auth.currentUser?.email.orEmpty() }.getOrDefault("")
        val now = System.currentTimeMillis()
        val updated = config.copy(
            lastUpdatedByUid = adminUid,
            lastUpdatedByEmail = adminEmail,
            lastUpdatedAtMillis = now,
            lastAuditSummary = auditSummary.ifBlank { "Remote Kill-Switch & Safe Recovery updated" }
        )
        viewModelScope.launch(Dispatchers.IO) {
            val res = repo.saveAppRuntimeConfig(updated)
            if (res.isSuccess) {
                appContextRef?.let { ctx ->
                    com.example.ui.components.AppRuntimeConfigManager.publishConfig(ctx, updated, persistToCache = true, sourceLabel = "SUPER_ADMIN_EDIT")
                }
            }
            withContext(Dispatchers.Main) {
                onResult?.invoke(res)
            }
        }
    }

    fun triggerRemoteCacheClearNonce(onResult: ((Result<Long>) -> Unit)? = null) {
        val current = com.example.ui.components.AppRuntimeConfigManager.getCurrentConfig()
        val nextNonce = System.currentTimeMillis()
        val updated = current.copy(
            clearCacheNonce = nextNonce,
            lastAuditSummary = "Triggered remote image & temp cache clear (Nonce: $nextNonce)"
        )
        saveAppRuntimeConfig(updated, auditSummary = "Cleared cache via remote nonce $nextNonce") { res ->
            if (res.isSuccess) {
                onResult?.invoke(Result.success(nextNonce))
            } else {
                onResult?.invoke(Result.failure(res.exceptionOrNull() ?: Exception("Failed")))
            }
        }
    }

    fun toggleMasterAdsRemote(enabled: Boolean) {
        saveRemoteAdControlConfig(
            _uiState.value.adControlConfig.copy(masterAdsEnabled = enabled),
            auditSummary = "Master Ads -> ${if (enabled) "ON" else "OFF"}"
        )
    }

    fun toggleAdNetworkRemote(network: com.example.model.AdNetwork, enabled: Boolean) {
        val cur = _uiState.value.adControlConfig
        val updated = when (network) {
            com.example.model.AdNetwork.ADMOB -> cur.copy(admobEnabled = enabled)
            com.example.model.AdNetwork.META -> cur.copy(metaEnabled = enabled)
            com.example.model.AdNetwork.INMOBI -> cur.copy(inmobiEnabled = enabled)
        }
        saveRemoteAdControlConfig(
            updated,
            auditSummary = "Network ${network.shortLabel} -> ${if (enabled) "ON" else "OFF"}"
        )
    }

    fun toggleAdTypeRemote(adType: AdType, enabled: Boolean) {
        val cur = _uiState.value.adControlConfig
        val updated = when (adType) {
            AdType.BANNER -> cur.copy(bannerEnabled = enabled)
            AdType.INTERSTITIAL -> cur.copy(interstitialEnabled = enabled)
            AdType.NATIVE -> cur.copy(nativeEnabled = enabled)
        }
        saveRemoteAdControlConfig(
            updated,
            auditSummary = "Format ${adType.key.uppercase()} -> ${if (enabled) "ON" else "OFF"}"
        )
    }

    fun toggleAdTestModeRemote(enabled: Boolean) {
        saveRemoteAdControlConfig(
            _uiState.value.adControlConfig.copy(testModeEnabled = enabled),
            auditSummary = "Test/Debug Mode Guard -> ${if (enabled) "ON" else "OFF"}"
        )
    }

    fun resetAdControlToPermanentDefaults(onResult: ((Result<Unit>) -> Unit)? = null) {
        val defaults = _uiState.value.adControlConfig.withPermanentDefaults()
        saveRemoteAdControlConfig(
            defaults,
            auditSummary = "Reset to Permanent Defaults (AdMob + Meta + InMobi)",
            onResult = onResult
        )
    }

    fun resetAdCircuitBreakerRemote(adType: AdType? = null) {
        val repo = firebaseRepo ?: appContextRef?.let { ensureRepo(it) } ?: return
        val adminUid = currentAdminOrSuperUid()
        appContextRef?.let { ctx ->
            if (adType == null) {
                com.example.ui.components.SafeAdManager.resetAllAndTestLoadAds(ctx) { statusMsg ->
                    _uiState.update { it.copy(
                        statusBannerMessage = statusMsg
                    ) }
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
                        adMobMedia = state.adMobMedia.copy(
                                                                                    adControlConfig = state.adControlConfig.copy(
                    circuitResetNonce = nonce,
                    lastUpdatedByUid = adminUid,
                    lastUpdatedAtMillis = nonce
                )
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
                    it.copy(
                        statusBannerMessage = "⚠️ स्थानीय रीसेट हो गया, पर Firestore अपडेट विफल: ${err.message}"
                    )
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
                        adminConfig = it.adminConfig.copy(
                                                                                    remoteUiConfig = normalized
                        ),
                        statusBannerMessage = customSuccessMessage
                    ?: "✅ रिमोट ऐप सेटिंग्स Firestore ('admin_config/remote_ui') में सहेजी गईं!"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "❌ रिमोट ऐप सेटिंग्स सहेजने में त्रुटि: ${err.message}"
                    )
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
                    adminModules = it.adminModules.copy(
                                                                        isLoadingAnalytics = false,
                        analyticsErrorMessage = "सर्वर से संपर्क नहीं हो सका।"
                    )
                )
            }
            return
        }
        if (_uiState.value.isLoadingAnalytics) return
        _uiState.update { it.copy(
            adminModules = it.adminModules.copy(
                                                isLoadingAnalytics = true,
                analyticsErrorMessage = null
            )
        ) }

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
                        adminModules = it.adminModules.copy(
                                                                                    analyticsSnapshot = snapshot,
                            isLoadingAnalytics = false,
                            analyticsErrorMessage = snapshot.partialWarning
                        )
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        adminModules = it.adminModules.copy(
                                                                                    isLoadingAnalytics = false,
                            analyticsErrorMessage = "एनालिटिक्स लोड करने में त्रुटि: ${err.message ?: "नेटवर्क समस्या"}"
                        )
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
            hasObservedInitialTodayAnalytics = false
            repo.observeTodayDailyAnalytics().collect { todayEntry ->
                if (todayEntry == null) return@collect
                var bannerDeltaOut = 0L
                var interstitialDeltaOut = 0L
                var nativeDeltaOut = 0L
                _uiState.update { state ->
                    val snap = state.analyticsSnapshot
                    val others = snap.dailyTrend.filterNot { it.dateKey == todayEntry.dateKey }
                    val updatedTrend = (listOf(todayEntry) + others).sortedByDescending { it.dateKey }.take(7)
                    val previousToday = snap.dailyTrend.firstOrNull { it.dateKey == todayEntry.dateKey }
                    val bannerDelta = todayEntry.bannerImpressions - (previousToday?.bannerImpressions ?: 0L)
                    val interstitialDelta = todayEntry.interstitialImpressions - (previousToday?.interstitialImpressions ?: 0L)
                    val nativeDelta = todayEntry.nativeImpressions - (previousToday?.nativeImpressions ?: 0L)
                    bannerDeltaOut = bannerDelta
                    interstitialDeltaOut = interstitialDelta
                    nativeDeltaOut = nativeDelta
                    state.copy(
                        adminModules = state.adminModules.copy(
                                                                                    analyticsSnapshot = snap.copy(
                    bannerImpressions = (snap.bannerImpressions + bannerDelta).coerceAtLeast(todayEntry.bannerImpressions),
                    interstitialImpressions = (snap.interstitialImpressions + interstitialDelta).coerceAtLeast(todayEntry.interstitialImpressions),
                    nativeImpressions = (snap.nativeImpressions + nativeDelta).coerceAtLeast(todayEntry.nativeImpressions),
                    dailyTrend = updatedTrend,
                    lastRefreshedAtMillis = System.currentTimeMillis()
                )
                        )
                    )
                }
                if (hasObservedInitialTodayAnalytics) {
                    if (bannerDeltaOut > 0L) recordAdImpressionAnalytics("banner", "daily_sync")
                    if (interstitialDeltaOut > 0L) recordAdImpressionAnalytics("interstitial", "daily_sync")
                    if (nativeDeltaOut > 0L) recordAdImpressionAnalytics("native", "daily_sync")
                }
                hasObservedInitialTodayAnalytics = true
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
                        adminModules = state.adminModules.copy(
                                                                                    analyticsSnapshot = state.analyticsSnapshot.copy(
                    manualRecord = record.copy(lastUpdatedAtMillis = System.currentTimeMillis())
                )
                        ),
                        statusBannerMessage = "✅ सेटिंग्स सफलतापूर्वक सेव हो गईं!"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "❌ रिकॉर्ड सहेजने में त्रुटि: ${err.message}"
                    )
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
                adminModules = it.adminModules.copy(
                                                            activeDynamicModule = module,
                    dynamicFormStatusMessage = null
                )
            )
        }
    }

    fun clearDynamicFormStatus() {
        _uiState.update { it.copy(
            adminModules = it.adminModules.copy(
                                                dynamicFormStatusMessage = null
            )
        ) }
    }

    fun refreshAllDynamicModulesForAdmin() {
        val repo = firebaseRepo ?: appContextRef?.let { runCatching { ensureRepo(it) }.getOrNull() } ?: return
        viewModelScope.launch {
            repo.fetchAllDynamicModulesForAdmin().onSuccess { list ->
                _uiState.update { it.copy(
                    adminModules = it.adminModules.copy(
                                                                        adminAllDynamicModules = list
                    )
                ) }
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
                        adminModules = state.adminModules.copy(
                                                                                    adminAllDynamicModules = allList,
                            dynamicModules = visList
                        ),
                        statusBannerMessage = "✅ ऑप्शन \"${saved.title}\" लाइव प्रकाशित हो गया!"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "❌ ऑप्शन सहेजने में त्रुटि: ${err.message}"
                    )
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
                        adminModules = state.adminModules.copy(
                                                                                    adminAllDynamicModules = allList,
                            dynamicModules = allList.filter { it.isVisible }.sortedBy { it.order }
                        ),
                        statusBannerMessage = if (isVisible) "✅ ऑप्शन यूज़र्स के लिए दिखाया गया।" else "🙈 ऑप्शन यूज़र्स से छुपाया गया।"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "❌ स्थिति अपडेट विफल: ${err.message}"
                    )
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
                        adminModules = state.adminModules.copy(
                                                                                    adminAllDynamicModules = allList,
                            dynamicModules = allList.filter { it.isVisible }.sortedBy { it.order },
                            activeDynamicModule = if (state.activeDynamicModule?.id == moduleId) null else state.activeDynamicModule
                        ),
                        statusBannerMessage = "🗑️ ऑप्शन हटाया गया।"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "❌ हटाने में त्रुटि: ${err.message}"
                    )
                }
            }
        }
    }

    fun submitDynamicModuleForm(moduleId: String, values: Map<String, String>) {
        if (_uiState.value.isSubmittingDynamicForm) return
        val repo = firebaseRepo ?: appContextRef?.let { runCatching { ensureRepo(it) }.getOrNull() } ?: run {
            _uiState.update { it.copy(
                adminModules = it.adminModules.copy(
                                                            dynamicFormStatusMessage = "❌ सर्वर उपलब्ध नहीं है। कृपया इंटरनेट जांचें।"
                )
            ) }
            return
        }
        val state = _uiState.value
        val uid = state.firebaseAuthUid.orEmpty()
            .ifBlank { runCatching { Firebase.auth.currentUser?.uid }.getOrNull().orEmpty() }
        if (uid.isBlank()) {
            _uiState.update { it.copy(
                adminModules = it.adminModules.copy(
                                                            dynamicFormStatusMessage = "कृपया फ़ॉर्म जमा करने के लिए साइन-इन करें।"
                )
            ) }
            return
        }
        _uiState.update { it.copy(
            adminModules = it.adminModules.copy(
                                                isSubmittingDynamicForm = true,
                dynamicFormStatusMessage = null
            )
        ) }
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
                        adminModules = it.adminModules.copy(
                                                                                    isSubmittingDynamicForm = false,
                            dynamicFormStatusMessage = "SUCCESS: आपका फ़ॉर्म सफलतापूर्वक जमा हो गया है! धन्यवाद 🙏"
                        )
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        adminModules = it.adminModules.copy(
                                                                                    isSubmittingDynamicForm = false,
                            dynamicFormStatusMessage = "❌ जमा करने में त्रुटि: ${err.message ?: "कृपया पुनः प्रयास करें।"}"
                        )
                    )
                }
            }
        }
    }

    fun loadDynamicModuleSubmissions(module: DynamicModule) {
        val repo = firebaseRepo ?: appContextRef?.let { runCatching { ensureRepo(it) }.getOrNull() } ?: return
        _uiState.update {
            it.copy(
                adminModules = it.adminModules.copy(
                                                            showDynamicSubmissionsDialog = true,
                    isLoadingDynamicSubmissions = true,
                    dynamicSubmissionsError = null,
                    dynamicSubmissionsModuleTitle = module.title,
                    dynamicModuleSubmissions = emptyList()
                )
            )
        }
        viewModelScope.launch {
            repo.fetchDynamicModuleSubmissions(module.id).onSuccess { entries ->
                _uiState.update {
                    it.copy(
                        adminModules = it.adminModules.copy(
                                                                                    isLoadingDynamicSubmissions = false,
                            dynamicModuleSubmissions = entries
                        )
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        adminModules = it.adminModules.copy(
                                                                                    isLoadingDynamicSubmissions = false,
                            dynamicSubmissionsError = "एंट्रीज़ लोड करने में त्रुटि: ${err.message}"
                        )
                    )
                }
            }
        }
    }

    fun dismissDynamicSubmissionsDialog() {
        _uiState.update { it.copy(
            adminModules = it.adminModules.copy(
                                                showDynamicSubmissionsDialog = false
            )
        ) }
    }

    // ========================================================================
    // CREATOR DASHBOARD, ANTI-FRAUD UNIQUE VIEWS & MONETIZATION TRACKING
    // ========================================================================

    private fun applyCreatorMonetizationSnapshot(snapshot: com.google.firebase.firestore.DocumentSnapshot) {
        val parsed = CreatorMetricsRepository.parseCreatorMonetizationSnapshot(snapshot)
        _uiState.update { state ->
            CreatorMetricsRepository.applyCreatorMonetizationToState(state, parsed)
        }
        val proPage = parsed.parsedProPage
        if (proPage != null) {
            syncMyProfessionalPageMetricsToPublicDoc(
                page = proPage,
                followersCount = maxOf(proPage.followersCount, parsed.remoteFollowers ?: 0),
                totalReach = maxOf(proPage.totalReach, parsed.totalReach),
                totalReelViews = maxOf(proPage.totalReelViews, parsed.totalReelViews),
                validViews = maxOf(proPage.validMonetizedViews, parsed.validViews)
            )
        }
    }

    private fun applyReferralMetricsSnapshot(uid: String, snapshot: com.google.firebase.firestore.DocumentSnapshot) {
        val parsed = CreatorMetricsRepository.parseReferralMetricsSnapshot(uid, snapshot)
        _uiState.update { state ->
            CreatorMetricsRepository.applyReferralMetricsToState(state, parsed)
        }
        applyReferralTimerSnapshot(snapshot)
    }

    private fun applyReferralTimerSnapshot(snapshot: com.google.firebase.firestore.DocumentSnapshot) {
        val parsed = CreatorMetricsRepository.parseReferralTimerSnapshot(snapshot)
        _uiState.update { state ->
            CreatorMetricsRepository.applyReferralTimerToState(state, parsed)
        }
    }

    private fun attachCreatorMetricsListeners(context: android.content.Context, uid: String) {
        CreatorMetricsRepository.attachCreatorListeners(
            context = context,
            uid = uid,
            handles = creatorMetricsHandles,
            onUserMetrics = { snapshot ->
                applyCreatorMonetizationSnapshot(snapshot)
                applyReferralMetricsSnapshot(uid, snapshot)
            },
            onMonetizationRequest = { reqUpdate ->
                _uiState.update { state ->
                    state.copy(
                        monetization = state.monetization.copy(
                            creatorMonetizationStatus = reqUpdate.status,
                            creatorMonetizationRequestId = reqUpdate.requestId,
                            creatorMonetizationSubmittedAtMillis = reqUpdate.submittedAtMillis
                        )
                    )
                }
            },
            onMonetizationConfig = { cfg ->
                _uiState.update { state ->
                    state.copy(
                        monetization = state.monetization.copy(creatorMonetizationConfig = cfg)
                    )
                }
            },
            onPayoutRequests = { list ->
                _uiState.update { state ->
                    state.copy(
                        monetization = state.monetization.copy(myPayoutRequests = list)
                    )
                }
            },
            onBrandCollabs = { data ->
                val myUid = activeSignedInUid().ifBlank { _uiState.value.currentUser.uid }
                _uiState.update { state ->
                    CreatorMetricsRepository.applyBrandCollabsToState(state, data, myUid)
                }
            }
        )
        attachReferralListenersAndTrackDailyStreak(context = context, uid = uid)
    }

    fun refreshCreatorMetrics() {
        val ctx = appContextRef ?: return
        val uid = activeSignedInUid().ifBlank { _uiState.value.currentUser.uid }
        if (uid.isBlank()) return
        viewModelScope.launch(safeSyncExceptionHandler) {
            try {
                val result = CreatorMetricsRepository.fetchCreatorMetricsRefresh(ctx, uid)
                result.userMetrics?.let { metrics ->
                    _uiState.update { state ->
                        CreatorMetricsRepository.applyRefreshedMetricsToState(state, metrics)
                    }
                }
                result.requestUpdate?.let { reqUpdate ->
                    _uiState.update { state ->
                        state.copy(
                            monetization = state.monetization.copy(
                                creatorMonetizationStatus = reqUpdate.status,
                                creatorMonetizationRequestId = reqUpdate.requestId,
                                creatorMonetizationSubmittedAtMillis = reqUpdate.submittedAtMillis
                            )
                        )
                    }
                }
                result.configUpdate?.let { cfg ->
                    _uiState.update { state ->
                        state.copy(
                            monetization = state.monetization.copy(creatorMonetizationConfig = cfg)
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Creator metrics refresh warning: ${t.message}")
            }
        }
    }

    /**
     * Anti-Fraud Unique Reel View & Reach Tracker.
     * - Ignores creator viewing their own reel (never inflates validMonetizedViews, views, or reach).
     * - Records `reels/{reelId}/views/{viewerUid}` with a server timestamp so the same viewer
     *   only increments views, reach, and validMonetizedViews once per 24 hours.
     * - When global monetization is ON and the creator is approved, credits payoutPer1000Views / 1000.0
     *   to `walletBalance` and `totalEarnedInr`.
     */
    fun recordUniqueReelView(reelId: String, creatorUid: String) {
        val cleanReelId = reelId.trim()
        val cleanCreatorUid = creatorUid.trim()
        val viewerUid = activeSignedInUid().ifBlank { _uiState.value.currentUser.uid }.trim()
        if (cleanReelId.isBlank() || viewerUid.isBlank()) return

        // Anti-fraud: creator viewing their own reel does not increment views/reach/monetized views
        if (cleanCreatorUid.isBlank() || viewerUid == cleanCreatorUid) return

        val nowMillis = System.currentTimeMillis()
        val cacheKey = "REEL:$cleanReelId:$viewerUid"
        val lastLocal = localRecentContentViews[cacheKey] ?: 0L
        if (lastLocal > 0L && (nowMillis - lastLocal) < MonetizationConfig.VIEW_COOLDOWN_MILLIS) {
            return
        }

        val ctx = appContextRef ?: return
        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                val viewDocRef = db.collection("reels")
                    .document(cleanReelId)
                    .collection("views")
                    .document(viewerUid)

                val existingView = viewDocRef.get().await()
                val lastRemoteMillis = (existingView.get("lastViewedAtMillis") as? Number)?.toLong()
                    ?: (existingView.get("lastViewedAt") as? Timestamp)?.toDate()?.time
                    ?: 0L

                if (lastRemoteMillis > 0L && (nowMillis - lastRemoteMillis) < MonetizationConfig.VIEW_COOLDOWN_MILLIS) {
                    localRecentContentViews[cacheKey] = lastRemoteMillis
                    return@launch
                }

                // Mark locally before write to prevent duplicate concurrent writes
                localRecentContentViews[cacheKey] = nowMillis

                val monConfig = _uiState.value.creatorMonetizationConfig
                val creatorDocSnap = runCatching {
                    db.collection("users").document(cleanCreatorUid).get().await()
                }.getOrNull()
                val isCreatorApproved = creatorDocSnap?.getBoolean("isMonetizationApproved") == true
                val earningIncrementInr = if (monConfig.isGlobalMonetizationEnabled && isCreatorApproved) {
                    (monConfig.payoutPer1000Views.coerceAtLeast(0.0) / 1_000.0)
                } else {
                    0.0
                }

                val batch = db.batch()
                val viewPayload = hashMapOf<String, Any>(
                    "viewerUid" to viewerUid,
                    "reelId" to cleanReelId,
                    "creatorUid" to cleanCreatorUid,
                    "contentType" to "REEL",
                    "lastViewedAt" to FieldValue.serverTimestamp(),
                    "lastViewedAtMillis" to nowMillis,
                    "viewCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(viewDocRef, viewPayload, SetOptions.merge())

                batch.update(
                    db.collection("reels").document(cleanReelId),
                    mapOf(
                        "viewsCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val creatorMetricUpdates = hashMapOf<String, Any>(
                    "totalReach" to FieldValue.increment(1L),
                    "totalReelViews" to FieldValue.increment(1L),
                    "validMonetizedViews" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (earningIncrementInr > 0.0) {
                    creatorMetricUpdates["walletBalance"] = FieldValue.increment(earningIncrementInr)
                    creatorMetricUpdates["totalEarnedInr"] = FieldValue.increment(earningIncrementInr)
                }
                batch.set(
                    db.collection("users").document(cleanCreatorUid),
                    creatorMetricUpdates,
                    SetOptions.merge()
                )

                batch.commit().await()

                _uiState.update { state ->
                    val updatedReels = state.reels.map { reel ->
                        if (reel.id == cleanReelId) {
                            val nextViews = reel.viewsCount + 1
                            reel.copy(
                                viewsCount = nextViews,
                                viewsLabel = formatCompactViewsLabel(nextViews)
                            )
                        } else {
                            reel
                        }
                    }
                    state.copy(
                        feedContent = state.feedContent.copy(
                                                                                    reels = updatedReels
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Unique reel view tracking skipped for $cleanReelId: ${t.message}")
            }
        }
    }

    /**
     * Reels Watch Time Tracker (Firestore rules compliant).
     * - Self-view ya official reels ko skip karta hai (anti-fraud).
     * - Non-owner viewers users/{creatorUid} par custom key nahi likh sakte,
     *   isliye watched seconds reels/{reelId}/views/{viewerUid} mein safely save hote hain.
     */
    fun recordReelWatchSeconds(reelId: String, creatorUid: String, watchedSeconds: Long) {
        val cleanReelId = reelId.trim()
        val cleanCreatorUid = creatorUid.trim()
        val delta = watchedSeconds.coerceIn(0L, 180L)
        if (delta <= 0L || cleanReelId.isBlank() || cleanCreatorUid.isBlank()) return
        val matchedReel = _uiState.value.reels.firstOrNull { it.id == cleanReelId }
        if (matchedReel != null && OfficialAppHelper.isOfficialReel(matchedReel)) return
        val viewerUid = activeSignedInUid().ifBlank { _uiState.value.currentUser.uid }.trim()
        if (viewerUid.isBlank() || viewerUid == cleanCreatorUid) return

        val ctx = appContextRef ?: return
        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                val viewDocRef = db.collection("reels")
                    .document(cleanReelId)
                    .collection("views")
                    .document(viewerUid)
                viewDocRef.set(
                    mapOf(
                        "viewerUid" to viewerUid,
                        "reelId" to cleanReelId,
                        "creatorUid" to cleanCreatorUid,
                        "contentType" to "REEL",
                        "watchTimeSeconds" to FieldValue.increment(delta),
                        "lastWatchedAt" to FieldValue.serverTimestamp(),
                        "lastWatchedAtMillis" to System.currentTimeMillis(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                ).await()
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Reel watch time tracking skipped for $cleanReelId: ${t.message}")
            }
        }
    }

    /**
     * Anti-Fraud Unique Post View & Reach Tracker.
     * - Ignores creator viewing their own post.
     * - Records `posts/{postId}/views/{viewerUid}` with a server timestamp so the same viewer
     *   only increments post views and creator `totalReach` once per 24 hours.
     */
    fun recordUniquePostView(postId: String, creatorUid: String) {
        val cleanPostId = postId.trim()
        val cleanCreatorUid = creatorUid.trim()
        val viewerUid = activeSignedInUid().ifBlank { _uiState.value.currentUser.uid }.trim()
        if (cleanPostId.isBlank() || viewerUid.isBlank()) return
        if (cleanCreatorUid.isBlank() || viewerUid == cleanCreatorUid) return

        val nowMillis = System.currentTimeMillis()
        val cacheKey = "POST:$cleanPostId:$viewerUid"
        val lastLocal = localRecentContentViews[cacheKey] ?: 0L
        if (lastLocal > 0L && (nowMillis - lastLocal) < MonetizationConfig.VIEW_COOLDOWN_MILLIS) {
            return
        }

        val ctx = appContextRef ?: return
        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                val viewDocRef = db.collection("posts")
                    .document(cleanPostId)
                    .collection("views")
                    .document(viewerUid)

                val existingView = viewDocRef.get().await()
                val lastRemoteMillis = (existingView.get("lastViewedAtMillis") as? Number)?.toLong()
                    ?: (existingView.get("lastViewedAt") as? Timestamp)?.toDate()?.time
                    ?: 0L

                if (lastRemoteMillis > 0L && (nowMillis - lastRemoteMillis) < MonetizationConfig.VIEW_COOLDOWN_MILLIS) {
                    localRecentContentViews[cacheKey] = lastRemoteMillis
                    return@launch
                }

                localRecentContentViews[cacheKey] = nowMillis

                val batch = db.batch()
                val viewPayload = hashMapOf<String, Any>(
                    "viewerUid" to viewerUid,
                    "postId" to cleanPostId,
                    "creatorUid" to cleanCreatorUid,
                    "contentType" to "POST",
                    "lastViewedAt" to FieldValue.serverTimestamp(),
                    "lastViewedAtMillis" to nowMillis,
                    "viewCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(viewDocRef, viewPayload, SetOptions.merge())

                batch.update(
                    db.collection("posts").document(cleanPostId),
                    mapOf(
                        "viewsCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                batch.set(
                    db.collection("users").document(cleanCreatorUid),
                    mapOf(
                        "totalReach" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )

                batch.commit().await()

                _uiState.update { state ->
                    val updatedPosts = state.posts.map { post ->
                        if (post.id == cleanPostId) {
                            post.copy(viewsCount = post.viewsCount + 1)
                        } else {
                            post
                        }
                    }
                    state.copy(
                        feedContent = state.feedContent.copy(
                                                                                    posts = updatedPosts
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Unique post view tracking skipped for $cleanPostId: ${t.message}")
            }
        }
    }

    fun submitMonetizationApplication(payoutNote: String = "") {
        val uid = activeSignedInUid()
        if (uid.isBlank()) {
            _uiState.update {
                it.copy(
                    monetization = it.monetization.copy(
                        uiFlags = it.monetization.uiFlags.copy(
                            monetizationErrorMessage = "आवेदन करने के लिए कृपया पहले साइन-इन करें।"
                        )
                    )
                )
            }
            return
        }

        val stateNow = _uiState.value
        val metrics = stateNow.creatorMetrics

        if (!metrics.isMonetizationUnlocked) {
            _uiState.update {
                it.copy(
                    monetization = it.monetization.copy(
                        uiFlags = it.monetization.uiFlags.copy(
                            monetizationErrorMessage = "मोनेटाइज़ेशन ऑन करने के लिए ${formatMetricCount(metrics.effectiveFollowersTarget.toLong())} फ़ॉलोअर्स और ${formatMetricCount(metrics.effectiveViewsTarget)} वैध रील व्यूज़ या ${formatWatchTimeLabel(metrics.effectiveWatchTimeTargetSeconds)} वॉच टाइम पूरा करें।"
                        )
                    )
                )
            }
            return
        }

        if (metrics.monetizationStatus == MonetizationStatus.PENDING ||
            metrics.monetizationStatus == MonetizationStatus.APPROVED
        ) {
            return
        }

        val ctx = appContextRef ?: run {
            _uiState.update {
                it.copy(
                    monetization = it.monetization.copy(
                        uiFlags = it.monetization.uiFlags.copy(
                            monetizationErrorMessage = "कनेक्शन तैयार नहीं है। कृपया थोड़ी देर बाद प्रयास करें।"
                        )
                    )
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                monetization = it.monetization.copy(
                    uiFlags = it.monetization.uiFlags.copy(
                        isSubmittingMonetizationRequest = true,
                        monetizationErrorMessage = null,
                        monetizationStatusMessage = null
                    )
                )
            )
        }

        val requestId = "mon_$uid"
        val nowMillis = System.currentTimeMillis()
        val activePro = if (stateNow.publishAsProfessionalPage) stateNow.myProfessionalPage else null
        val payload = hashMapOf<String, Any>(
            "id" to requestId,
            "creatorUid" to uid,
            "creatorName" to (activePro?.let { "${it.pageTitle} (${it.displayAtHandle})" }
                ?: stateNow.currentUser.fullName.ifBlank { "समाज सदस्य" }),
            "creatorLocation" to (activePro?.pageCategory ?: stateNow.currentUser.formattedLocation),
            "followersCount" to metrics.followersCount,
            "totalReach" to metrics.totalReach,
            "totalReelViews" to metrics.totalReelViews,
            "validMonetizedViews" to metrics.validMonetizedViews,
            "totalWatchTimeSeconds" to metrics.totalWatchTimeSeconds,
            "engagementCount" to metrics.engagementCount,
            "engagementRatePercent" to metrics.engagementRatePercent.toDouble(),
            "status" to "PENDING",
            "payoutNote" to payoutNote.trim().take(300),
            "submittedAtMillis" to nowMillis,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                db.collection("monetization_requests")
                    .document(requestId)
                    .set(payload, SetOptions.merge())
                    .await()

                _uiState.update { state ->
                    state.copy(
                        monetization = state.monetization.copy(
                            creatorMonetizationStatus = MonetizationStatus.PENDING,
                            creatorMonetizationRequestId = requestId,
                            creatorMonetizationSubmittedAtMillis = nowMillis,
                            uiFlags = state.monetization.uiFlags.copy(
                                isSubmittingMonetizationRequest = false,
                                monetizationStatusMessage = "बधाई हो! आपका मोनेटाइज़ेशन आवेदन सफलतापूर्वक जमा हो गया है। समीक्षा के बाद इसे सक्रिय किया जाएगा।",
                                monetizationErrorMessage = null
                            )
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Monetization request submission failed: ${t.message}")
                _uiState.update { state ->
                    state.copy(
                        monetization = state.monetization.copy(
                            uiFlags = state.monetization.uiFlags.copy(
                                isSubmittingMonetizationRequest = false,
                                monetizationErrorMessage = "आवेदन जमा करने में त्रुटि हुई: ${t.message ?: "कृपया पुनः प्रयास करें।"}"
                            )
                        )
                    )
                }
            }
        }
    }

    fun clearMonetizationMessages() {
        _uiState.update {
            it.copy(
                monetization = it.monetization.copy(
                    uiFlags = it.monetization.uiFlags.copy(
                        monetizationStatusMessage = null,
                        monetizationErrorMessage = null
                    )
                )
            )
        }
    }

    // ========================================================================
    // DUAL IDENTITY (ANONYMOUS PUBLIC PROFESSIONAL PAGE & FOLLOW / REACH SYNC)
    // ========================================================================

    private fun syncMyProfessionalPageMetricsToPublicDoc(
        page: ProfessionalPageProfile,
        followersCount: Int,
        totalReach: Long,
        totalReelViews: Long,
        validViews: Long
    ) {
        val ctx = appContextRef ?: return
        val uid = activeSignedInUid().ifBlank { _uiState.value.currentUser.uid }
        if (uid.isBlank() || page.normalizedHandle.isBlank()) return
        val existingPublic = _uiState.value.publicProfessionalPages.firstOrNull {
            it.normalizedHandle == page.normalizedHandle
        }
        val alreadySynced = existingPublic != null &&
            existingPublic.followersCount == followersCount &&
            existingPublic.totalReach == totalReach &&
            existingPublic.totalReelViews == totalReelViews &&
            existingPublic.validMonetizedViews == validViews
        if (alreadySynced) return

        viewModelScope.launch {
            runCatching {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                db.collection("brand_collabs")
                    .document("propage_${page.normalizedHandle}")
                    .set(
                        hashMapOf<String, Any>(
                            "docType" to "PROFESSIONAL_PAGE",
                            "businessOwnerUid" to uid,
                            "username" to page.normalizedHandle,
                            "followersCount" to followersCount.coerceAtLeast(0),
                            "totalReach" to totalReach.coerceAtLeast(0L),
                            "totalReelViews" to totalReelViews.coerceAtLeast(0L),
                            "validMonetizedViews" to validViews.coerceAtLeast(0L),
                            "updatedAtMillis" to System.currentTimeMillis(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                    )
                    .await()
            }
        }
    }

    fun clearProfessionalPageMessages() {
        _uiState.update { state ->
            state.copy(
                monetization = state.monetization.copy(
                    professionalIdentity = state.professionalIdentity.copy(
                        professionalPageStatusMessage = null,
                        professionalPageErrorMessage = null
                    )
                )
            )
        }
    }

    fun setPublishAsProfessionalPage(useProfessionalPage: Boolean) {
        val stateNow = _uiState.value
        if (useProfessionalPage && stateNow.myProfessionalPage == null) {
            _uiState.update { state ->
                state.copy(
                    monetization = state.monetization.copy(
                        professionalIdentity = state.professionalIdentity.copy(
                            professionalPageErrorMessage = "पहले नीचे अपना प्रोफ़ेशनल पेज (@username) बनाएं।"
                        )
                    )
                )
            }
            return
        }
        if (useProfessionalPage && stateNow.myProfessionalPage?.isActive == false) {
            _uiState.update { state ->
                state.copy(
                    monetization = state.monetization.copy(
                        professionalIdentity = state.professionalIdentity.copy(
                            professionalPageErrorMessage = "आपका प्रोफ़ेशनल पेज अभी एडमिन द्वारा अस्थायी रूप से रोका गया है।"
                        )
                    )
                )
            }
            return
        }
        _uiState.update { state ->
            state.copy(
                monetization = state.monetization.copy(
                    professionalIdentity = state.professionalIdentity.copy(
                        publishAsProfessionalPage = useProfessionalPage,
                        professionalPageStatusMessage = if (useProfessionalPage) {
                            "🎭 अब आपकी नई पोस्ट, रील और स्टोरी केवल आपके गुप्त प्रोफ़ेशनल पेज (${state.myProfessionalPage?.displayAtHandle.orEmpty()}) से प्रकाशित होंगी।"
                        } else {
                            "👤 अब आपकी नई पोस्ट, रील और स्टोरी आपके निजी असली खाते से प्रकाशित होंगी।"
                        },
                        professionalPageErrorMessage = null
                    )
                ),
                statusBannerMessage = if (useProfessionalPage) {
                    "🎭 प्रोफ़ेशनल पेज पहचान सक्रिय — आपका असली नाम व नंबर सार्वजनिक रूप से छिपा रहेगा"
                } else {
                    "👤 निजी असली खाता पहचान सक्रिय"
                }
            )
        }
        val uid = activeSignedInUid().ifBlank { stateNow.currentUser.uid }
        val ctx = appContextRef
        if (uid.isNotBlank() && ctx != null && isBioDataComplete(stateNow.currentUser)) {
            viewModelScope.launch {
                runCatching {
                    val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                    val userRef = db.collection("users").document(uid)
                    if (userRef.get().await().exists()) {
                        userRef.update(
                            mapOf(
                                "publishAsProfessionalPage" to useProfessionalPage,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }.onFailure { err ->
                    Log.w("SamajViewModel", "publishAsProfessionalPage update skipped: ${err.message}")
                }
            }
        }
    }

    fun saveOrUpdateProfessionalPage(
        username: String,
        pageTitle: String,
        pageCategory: String,
        pageBio: String,
        pageAvatarUri: String?
    ) {
        val stateNow = _uiState.value
        val uid = activeSignedInUid().ifBlank { stateNow.currentUser.uid }
        if (uid.isBlank()) {
            _uiState.update { st ->
                st.copy(
                    monetization = st.monetization.copy(
                        professionalIdentity = st.professionalIdentity.copy(
                            professionalPageErrorMessage = "प्रोफ़ेशनल पेज बनाने के लिए पहले साइन-इन करें।"
                        )
                    )
                )
            }
            return
        }
        if (!stateNow.currentUser.isVerifiedMember && !isBioDataComplete(stateNow.currentUser)) {
            _uiState.update { st ->
                st.copy(
                    monetization = st.monetization.copy(
                        professionalIdentity = st.professionalIdentity.copy(
                            professionalPageErrorMessage = "प्रोफ़ेशनल पेज बनाने से पहले कृपया अपना बायो-डाटा प्रोफ़ाइल पूरा करें।"
                        )
                    )
                )
            }
            return
        }

        val cleanHandle = ProfessionalPageHelper.normalizeUsername(username)
        if (!ProfessionalPageHelper.isValidUsername(cleanHandle)) {
            _uiState.update { st ->
                st.copy(
                    monetization = st.monetization.copy(
                        professionalIdentity = st.professionalIdentity.copy(
                            professionalPageErrorMessage = "कृपया 3 से 28 अक्षरों का मान्य @username चुनें (केवल a-z, 0-9, _ या . का उपयोग करें)।"
                        )
                    )
                )
            }
            return
        }
        val cleanTitle = sanitizeProfanity(
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(pageTitle)
        ).trim().take(80)
        if (cleanTitle.length < 2) {
            _uiState.update { st ->
                st.copy(
                    monetization = st.monetization.copy(
                        professionalIdentity = st.professionalIdentity.copy(
                            professionalPageErrorMessage = "कृपया प्रोफ़ेशनल पेज का नाम (कम से कम 2 अक्षर) दर्ज करें।"
                        )
                    )
                )
            }
            return
        }
        val cleanCategory = pageCategory.trim().ifBlank { "डिजिटल क्रिएटर" }.take(60)
        val cleanBio = sanitizeProfanity(
            com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(pageBio)
        ).trim().take(240)
        val ctx = appContextRef ?: return

        _uiState.update { st ->
            st.copy(
                monetization = st.monetization.copy(
                    professionalIdentity = st.professionalIdentity.copy(
                        isSavingProfessionalPage = true,
                        professionalPageErrorMessage = null,
                        professionalPageStatusMessage = null
                    )
                )
            )
        }

        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                val targetDocId = "propage_$cleanHandle"
                val existingDoc = db.collection("brand_collabs").document(targetDocId).get().await()
                if (existingDoc.exists()) {
                    val ownerOfHandle = existingDoc.getString("businessOwnerUid").orEmpty()
                        .ifBlank { existingDoc.getString("ownerUid").orEmpty() }
                    if (ownerOfHandle.isNotBlank() && ownerOfHandle != uid) {
                        _uiState.update { st ->
                            st.copy(
                                monetization = st.monetization.copy(
                                    professionalIdentity = st.professionalIdentity.copy(
                                        isSavingProfessionalPage = false,
                                        professionalPageErrorMessage = "@$cleanHandle यूज़रनेम पहले से उपयोग में है। कृपया कोई अलग यूज़रनेम चुनें।"
                                    )
                                )
                            )
                        }
                        return@launch
                    }
                }

                var finalAvatarUrl = pageAvatarUri?.trim().orEmpty()
                if (finalAvatarUrl.startsWith("content://", ignoreCase = true) ||
                    finalAvatarUrl.startsWith("file://", ignoreCase = true)
                ) {
                    val uri = runCatching { android.net.Uri.parse(finalAvatarUrl) }.getOrNull()
                    val repo = firebaseRepo
                    if (uri != null && repo != null) {
                        repo.uploadSocialMedia(uri, "professional_avatars", uid)
                            .onSuccess { (uploadedUrl, _) -> finalAvatarUrl = uploadedUrl }
                            .onFailure { finalAvatarUrl = stateNow.myProfessionalPage?.pageAvatarUrl.orEmpty() }
                    } else {
                        finalAvatarUrl = stateNow.myProfessionalPage?.pageAvatarUrl.orEmpty()
                    }
                }

                val previousPage = stateNow.myProfessionalPage
                val nowMillis = System.currentTimeMillis()
                val metricsNow = stateNow.creatorMetrics
                val newPage = ProfessionalPageProfile(
                    ownerUid = uid,
                    username = cleanHandle,
                    pageTitle = cleanTitle,
                    pageCategory = cleanCategory,
                    pageBio = cleanBio,
                    pageAvatarUrl = finalAvatarUrl,
                    followersCount = metricsNow.followersCount,
                    totalReach = metricsNow.totalReach,
                    totalReelViews = metricsNow.totalReelViews,
                    validMonetizedViews = metricsNow.validMonetizedViews,
                    isActive = previousPage?.isActive ?: true,
                    createdAtMillis = previousPage?.createdAtMillis?.takeIf { it > 0L } ?: nowMillis,
                    updatedAtMillis = nowMillis
                )

                val publicDocPayload = hashMapOf<String, Any>(
                    "id" to targetDocId,
                    "docType" to "PROFESSIONAL_PAGE",
                    "businessOwnerUid" to uid,
                    "businessName" to cleanTitle,
                    "username" to cleanHandle,
                    "pageTitle" to cleanTitle,
                    "pageCategory" to cleanCategory,
                    "pageBio" to cleanBio,
                    "pageAvatarUrl" to finalAvatarUrl,
                    "followersCount" to newPage.followersCount,
                    "totalReach" to newPage.totalReach,
                    "totalReelViews" to newPage.totalReelViews,
                    "validMonetizedViews" to newPage.validMonetizedViews,
                    "isActive" to newPage.isActive,
                    "ownerGender" to stateNow.currentUser.genderStr.trim().uppercase(Locale.ROOT),
                    "isGenderVerified" to (stateNow.currentUserSamajVerified && stateNow.currentUserGenderVerified),
                    "createdAtMillis" to newPage.createdAtMillis,
                    "updatedAtMillis" to nowMillis,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                db.collection("brand_collabs").document(targetDocId).set(publicDocPayload, SetOptions.merge()).await()

                val previousHandle = previousPage?.normalizedHandle.orEmpty()
                if (previousHandle.isNotBlank() && previousHandle != cleanHandle) {
                    runCatching {
                        db.collection("brand_collabs").document("propage_$previousHandle").delete().await()
                    }
                }

                val privateProMap = hashMapOf<String, Any>(
                    "username" to cleanHandle,
                    "pageTitle" to cleanTitle,
                    "pageCategory" to cleanCategory,
                    "pageBio" to cleanBio,
                    "pageAvatarUrl" to finalAvatarUrl,
                    "followersCount" to newPage.followersCount,
                    "totalReach" to newPage.totalReach,
                    "totalReelViews" to newPage.totalReelViews,
                    "validMonetizedViews" to newPage.validMonetizedViews,
                    "isActive" to newPage.isActive,
                    "createdAtMillis" to newPage.createdAtMillis,
                    "updatedAtMillis" to nowMillis
                )
                db.collection("users").document(uid).set(
                    hashMapOf<String, Any>(
                        "professionalProfile" to privateProMap,
                        "publishAsProfessionalPage" to stateNow.publishAsProfessionalPage,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                ).await()

                _uiState.update { st ->
                    val updatedList = st.publicProfessionalPages
                        .filterNot { it.normalizedHandle == previousHandle || it.normalizedHandle == cleanHandle } + newPage
                    st.copy(
                        monetization = st.monetization.copy(
                            professionalIdentity = st.professionalIdentity.copy(
                                myProfessionalPage = newPage,
                                publicProfessionalPages = updatedList.sortedByDescending { it.followersCount },
                                isSavingProfessionalPage = false,
                                professionalPageStatusMessage = "✅ प्रोफ़ेशनल पेज @$cleanHandle सफलतापूर्वक सेव हो गया! सार्वजनिक दर्शकों को केवल पेज की पहचान दिखेगी, आपकी निजी जानकारी पूरी तरह गुप्त रहेगी।",
                                professionalPageErrorMessage = null
                            )
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Save professional page failed: ${t.message}")
                _uiState.update { st ->
                    st.copy(
                        monetization = st.monetization.copy(
                            professionalIdentity = st.professionalIdentity.copy(
                                isSavingProfessionalPage = false,
                                professionalPageErrorMessage = "प्रोफ़ेशनल पेज सेव करने में त्रुटि: ${t.localizedMessage ?: "कृपया पुनः प्रयास करें।"}"
                            )
                        )
                    )
                }
            }
        }
    }

    fun toggleFollowProfessionalPage(username: String, ownerUid: String) {
        val cleanHandle = ProfessionalPageHelper.normalizeUsername(username)
        if (cleanHandle.isBlank()) return
        val stateNow = _uiState.value
        val viewerUid = activeSignedInUid().ifBlank { stateNow.currentUser.uid }
        if (ownerUid.isNotBlank() && ownerUid == viewerUid) {
            _uiState.update { it.copy(statusBannerMessage = "आप स्वयं अपने प्रोफ़ेशनल पेज के क्रिएटर हैं।") }
            return
        }
        val wasFollowing = cleanHandle in stateNow.followedProfessionalUsernames
        val nextFollowed = if (wasFollowing) {
            stateNow.followedProfessionalUsernames - cleanHandle
        } else {
            stateNow.followedProfessionalUsernames + cleanHandle
        }
        val delta = if (wasFollowing) -1 else 1
        _uiState.update { st ->
            val updatedPages = st.publicProfessionalPages.map { p ->
                if (p.normalizedHandle == cleanHandle) {
                    p.copy(followersCount = (p.followersCount + delta).coerceAtLeast(0))
                } else p
            }
            val updatedInspect = st.professionalIdentity.selectedPublicPageToInspect?.let { cur ->
                if (cur.normalizedHandle == cleanHandle) {
                    cur.copy(followersCount = (cur.followersCount + delta).coerceAtLeast(0))
                } else cur
            }
            st.copy(
                monetization = st.monetization.copy(
                    professionalIdentity = st.professionalIdentity.copy(
                        followedProfessionalUsernames = nextFollowed,
                        publicProfessionalPages = updatedPages,
                        selectedPublicPageToInspect = updatedInspect
                    )
                )
            )
        }
        val ctx = appContextRef ?: return
        viewModelScope.launch {
            val db = runCatching { FirebaseSamajRepository.getFirestoreInstance(ctx) }.getOrNull() ?: return@launch
            if (viewerUid.isNotBlank() && isBioDataComplete(stateNow.currentUser)) {
                runCatching {
                    val viewerRef = db.collection("users").document(viewerUid)
                    if (viewerRef.get().await().exists()) {
                        viewerRef.update(
                            mapOf(
                                "followedProfessionalUsernames" to nextFollowed.toList(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }.onFailure { err ->
                    Log.w("SamajViewModel", "followedProfessionalUsernames update skipped: ${err.message}")
                }
            }
            if (ownerUid.isNotBlank()) {
                runCatching {
                    db.collection("users").document(ownerUid).update(
                        mapOf(
                            "followersCount" to FieldValue.increment(delta.toLong()),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }.onFailure { err ->
                    Log.w("SamajViewModel", "followersCount update skipped: ${err.message}")
                }
            }
        }
    }

    fun openPublicProfessionalPage(
        username: String,
        ownerUidHint: String = "",
        fallbackTitle: String = ""
    ) {
        val cleanHandle = ProfessionalPageHelper.normalizeUsername(username)
        val stateNow = _uiState.value
        val matched = stateNow.publicProfessionalPages.firstOrNull {
            (cleanHandle.isNotBlank() && it.normalizedHandle == cleanHandle) ||
                (cleanHandle.isBlank() && ownerUidHint.isNotBlank() && it.ownerUid == ownerUidHint)
        }
        val resolved = matched ?: ProfessionalPageProfile(
            ownerUid = ownerUidHint,
            username = cleanHandle.ifBlank { "creator_page" },
            pageTitle = fallbackTitle.ifBlank { "@${cleanHandle.ifBlank { "creator_page" }}" },
            pageCategory = "प्रोफ़ेशनल क्रिएटर पेज"
        )
        _uiState.update { st ->
            st.copy(
                monetization = st.monetization.copy(
                    professionalIdentity = st.professionalIdentity.copy(
                        selectedPublicPageToInspect = resolved
                    )
                )
            )
        }
        val ctx = appContextRef ?: return
        if (cleanHandle.isNotBlank()) {
            viewModelScope.launch {
                runCatching {
                    val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                    val doc = db.collection("brand_collabs").document("propage_$cleanHandle").get().await()
                    if (doc.exists()) {
                        val fresh = ProfessionalPageProfile(
                            ownerUid = doc.getString("businessOwnerUid").orEmpty()
                                .ifBlank { doc.getString("ownerUid").orEmpty() },
                            username = cleanHandle,
                            pageTitle = doc.getString("pageTitle").orEmpty().ifBlank { resolved.pageTitle },
                            pageCategory = doc.getString("pageCategory").orEmpty().ifBlank { resolved.pageCategory },
                            pageBio = doc.getString("pageBio").orEmpty(),
                            pageAvatarUrl = doc.getString("pageAvatarUrl").orEmpty(),
                            followersCount = (doc.get("followersCount") as? Number)?.toInt()?.coerceAtLeast(0)
                                ?: resolved.followersCount,
                            totalReach = (doc.get("totalReach") as? Number)?.toLong()?.coerceAtLeast(0L)
                                ?: resolved.totalReach,
                            totalReelViews = (doc.get("totalReelViews") as? Number)?.toLong()?.coerceAtLeast(0L)
                                ?: resolved.totalReelViews,
                            validMonetizedViews = (doc.get("validMonetizedViews") as? Number)?.toLong()?.coerceAtLeast(0L)
                                ?: resolved.validMonetizedViews,
                            isActive = doc.getBoolean("isActive") ?: true,
                            createdAtMillis = (doc.get("createdAtMillis") as? Number)?.toLong() ?: 0L,
                            updatedAtMillis = (doc.get("updatedAtMillis") as? Number)?.toLong() ?: 0L
                        )
                        _uiState.update { st ->
                            if (st.professionalIdentity.selectedPublicPageToInspect?.normalizedHandle == cleanHandle) {
                                st.copy(
                                    monetization = st.monetization.copy(
                                        professionalIdentity = st.professionalIdentity.copy(
                                            selectedPublicPageToInspect = fresh
                                        )
                                    )
                                )
                            } else st
                        }
                    }
                }
            }
        }
    }

    fun closePublicProfessionalPage() {
        _uiState.update { st ->
            st.copy(
                monetization = st.monetization.copy(
                    professionalIdentity = st.professionalIdentity.copy(
                        selectedPublicPageToInspect = null
                    )
                )
            )
        }
    }

    fun adminToggleProfessionalPageActive(page: ProfessionalPageProfile) {
        if (!_uiState.value.isCurrentUserVerifiedSuperAdmin && !_uiState.value.isAdminLoggedIn) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही प्रोफ़ेशनल पेज को नियंत्रित कर सकते हैं।")
            return
        }
        val cleanHandle = page.normalizedHandle
        if (cleanHandle.isBlank()) return
        val nextActive = !page.isActive
        val ctx = appContextRef ?: return
        viewModelScope.launch {
            runCatching {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                db.collection("brand_collabs").document("propage_$cleanHandle")
                    .update(
                        mapOf(
                            "isActive" to nextActive,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    .await()
            }.onSuccess {
                _uiState.update { st ->
                    st.copy(
                        monetization = st.monetization.copy(
                            professionalIdentity = st.professionalIdentity.copy(
                                publicProfessionalPages = st.publicProfessionalPages.map {
                                    if (it.normalizedHandle == cleanHandle) it.copy(isActive = nextActive) else it
                                }
                            )
                        ),
                        statusBannerMessage = if (nextActive) {
                            "✅ प्रोफ़ेशनल पेज @$cleanHandle सक्रिय कर दिया गया है।"
                        } else {
                            "⚠️ प्रोफ़ेशनल पेज @$cleanHandle अस्थायी रूप से निलंबित कर दिया गया है।"
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = "❌ पेज स्थिति बदलने में त्रुटि: ${err.message}")
                }
            }
        }
    }

    // ========================================================================
    // CREATOR WALLET WITHDRAWAL & BRAND COLLABORATION (USER SIDE)
    // ========================================================================

    fun submitPayoutRequest(
        upiId: String,
        accountHolderName: String,
        amountInr: Double
    ) {
        val uid = activeSignedInUid()
        if (uid.isBlank()) {
            _uiState.update { it.copy(
                monetization = it.monetization.copy(
                    uiFlags = it.monetization.uiFlags.copy(
                        monetizationErrorMessage = "निकासी के लिए कृपया पहले साइन-इन करें।"
                    )
                )
            ) }
            return
        }
        val stateNow = _uiState.value
        val metrics = stateNow.creatorMetrics
        val cleanUpi = upiId.trim()
        val cleanHolder = accountHolderName.trim()
        val requestedAmount = if (amountInr > 0.0) amountInr else metrics.walletBalance

        if (metrics.monetizationStatus != MonetizationStatus.APPROVED) {
            _uiState.update { it.copy(
                monetization = it.monetization.copy(
                    uiFlags = it.monetization.uiFlags.copy(
                        monetizationErrorMessage = "केवल स्वीकृत (Approved) क्रिएटर्स ही UPI निकासी का अनुरोध कर सकते हैं।"
                    )
                )
            ) }
            return
        }
        if (metrics.walletBalance < MonetizationConfig.MIN_WITHDRAWAL_INR) {
            _uiState.update {
                it.copy(
                    monetization = it.monetization.copy(
                        uiFlags = it.monetization.uiFlags.copy(
                            monetizationErrorMessage = "न्यूनतम निकासी सीमा ${formatInrAmount(MonetizationConfig.MIN_WITHDRAWAL_INR)} है। अभी आपका बैलेंस ${formatInrAmount(metrics.walletBalance)} है।"
                        )
                    )
                )
            }
            return
        }
        if (requestedAmount < MonetizationConfig.MIN_WITHDRAWAL_INR || requestedAmount > metrics.walletBalance) {
            _uiState.update {
                it.copy(
                    monetization = it.monetization.copy(
                        uiFlags = it.monetization.uiFlags.copy(
                            monetizationErrorMessage = "कृपया ${formatInrAmount(MonetizationConfig.MIN_WITHDRAWAL_INR)} से ${formatInrAmount(metrics.walletBalance)} के बीच सही राशि दर्ज करें।"
                        )
                    )
                )
            }
            return
        }
        if (cleanUpi.length < 5 || !cleanUpi.contains("@")) {
            _uiState.update { it.copy(
                monetization = it.monetization.copy(
                    uiFlags = it.monetization.uiFlags.copy(
                        monetizationErrorMessage = "कृपया सही UPI ID दर्ज करें (उदा. name@upi)।"
                    )
                )
            ) }
            return
        }
        if (cleanHolder.length < 2) {
            _uiState.update { it.copy(
                monetization = it.monetization.copy(
                    uiFlags = it.monetization.uiFlags.copy(
                        monetizationErrorMessage = "कृपया खाताधारक का पूरा नाम दर्ज करें।"
                    )
                )
            ) }
            return
        }

        val ctx = appContextRef ?: run {
            _uiState.update { it.copy(
                monetization = it.monetization.copy(
                    uiFlags = it.monetization.uiFlags.copy(
                        monetizationErrorMessage = "कनेक्शन तैयार नहीं है। कृपया थोड़ी देर बाद प्रयास करें।"
                    )
                )
            ) }
            return
        }

        _uiState.update {
            it.copy(
                monetization = it.monetization.copy(
                    uiFlags = it.monetization.uiFlags.copy(
                        isSubmittingPayoutRequest = true,
                        monetizationErrorMessage = null,
                        monetizationStatusMessage = null
                    )
                )
            )
        }

        val nowMillis = System.currentTimeMillis()
        val requestId = "pay_${uid.take(8)}_$nowMillis"
        val payload = hashMapOf<String, Any>(
            "id" to requestId,
            "creatorUid" to uid,
            "creatorName" to stateNow.currentUser.fullName.ifBlank { "समाज सदस्य" },
            "upiId" to cleanUpi.take(120),
            "accountHolderName" to cleanHolder.take(120),
            "amountInr" to requestedAmount,
            "status" to "PENDING",
            "utrReferenceId" to "",
            "adminNote" to "",
            "requestedAtMillis" to nowMillis,
            "processedAtMillis" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                db.collection("payout_requests")
                    .document(requestId)
                    .set(payload)
                    .await()

                _uiState.update { state ->
                    state.copy(
                        monetization = state.monetization.copy(
                            uiFlags = state.monetization.uiFlags.copy(
                                isSubmittingPayoutRequest = false,
                                monetizationStatusMessage = "आपका ${formatInrAmount(requestedAmount)} का UPI निकासी अनुरोध सफलतापूर्वक जमा हो गया है!",
                                monetizationErrorMessage = null
                            )
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Payout request submission failed: ${t.message}")
                _uiState.update { state ->
                    state.copy(
                        monetization = state.monetization.copy(
                            uiFlags = state.monetization.uiFlags.copy(
                                isSubmittingPayoutRequest = false,
                                monetizationErrorMessage = "निकासी अनुरोध जमा करने में त्रुटि: ${t.message ?: "कृपया पुनः प्रयास करें।"}"
                            )
                        )
                    )
                }
            }
        }
    }

    fun postBrandCollabOffer(
        businessName: String,
        location: String,
        title: String,
        description: String,
        contactPhone: String,
        totalBudgetInr: Double
    ) {
        val uid = activeSignedInUid()
        if (uid.isBlank()) {
            _uiState.update { it.copy(
                monetization = it.monetization.copy(
                    uiFlags = it.monetization.uiFlags.copy(
                        monetizationErrorMessage = "ऑफ़र पोस्ट करने के लिए पहले साइन-इन करें।"
                    )
                )
            ) }
            return
        }
        val cleanBiz = businessName.trim()
        val cleanTitle = title.trim()
        if (cleanBiz.length < 2 || cleanTitle.length < 3 || totalBudgetInr < 100.0) {
            _uiState.update {
                it.copy(
                    monetization = it.monetization.copy(
                        uiFlags = it.monetization.uiFlags.copy(
                            monetizationErrorMessage = "कृपया दुकान का नाम, ऑफ़र शीर्षक और कम से कम ₹100 बजट दर्ज करें।"
                        )
                    )
                )
            }
            return
        }
        val ctx = appContextRef ?: return

        val commissionPct = _uiState.value.creatorMonetizationConfig.platformCommissionPercent
            .coerceIn(0.0, 90.0)
        val adminCommissionInr = totalBudgetInr * (commissionPct / 100.0)
        val creatorShareInr = (totalBudgetInr - adminCommissionInr).coerceAtLeast(0.0)
        val nowMillis = System.currentTimeMillis()
        val offerId = "collab_${uid.take(6)}_$nowMillis"

        _uiState.update {
            it.copy(
                monetization = it.monetization.copy(
                    uiFlags = it.monetization.uiFlags.copy(
                        isPostingBrandCollab = true,
                        monetizationErrorMessage = null,
                        monetizationStatusMessage = null
                    )
                )
            )
        }

        val payload = hashMapOf<String, Any>(
            "id" to offerId,
            "businessName" to cleanBiz.take(120),
            "businessOwnerUid" to uid,
            "businessLocation" to location.trim().take(160),
            "offerTitleHindi" to cleanTitle.take(160),
            "offerDescriptionHindi" to description.trim().take(600),
            "contactPhone" to contactPhone.trim().take(24),
            "totalBudgetInr" to totalBudgetInr,
            "platformCommissionPercent" to commissionPct,
            "adminCommissionInr" to adminCommissionInr,
            "creatorShareInr" to creatorShareInr,
            "status" to "OPEN",
            "acceptedByCreatorUid" to "",
            "acceptedByCreatorName" to "",
            "createdAtMillis" to nowMillis,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                db.collection("brand_collabs")
                    .document(offerId)
                    .set(payload)
                    .await()

                _uiState.update {
                    it.copy(
                        monetization = it.monetization.copy(
                            uiFlags = it.monetization.uiFlags.copy(
                                isPostingBrandCollab = false,
                                monetizationStatusMessage = "ब्रांड कोलैब ऑफ़र प्रकाशित हुआ! क्रिएटर शेयर: ${formatInrAmount(creatorShareInr)} (70%) • प्लेटफ़ॉर्म कमीशन: ${formatInrAmount(adminCommissionInr)} (30%)"
                            )
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Brand collab offer post failed: ${t.message}")
                _uiState.update {
                    it.copy(
                        monetization = it.monetization.copy(
                            uiFlags = it.monetization.uiFlags.copy(
                                isPostingBrandCollab = false,
                                monetizationErrorMessage = "ऑफ़र पोस्ट करने में त्रुटि: ${t.message ?: "कृपया पुनः प्रयास करें।"}"
                            )
                        )
                    )
                }
            }
        }
    }

    fun acceptBrandCollabOffer(offerId: String) {
        val uid = activeSignedInUid()
        if (uid.isBlank() || offerId.isBlank()) return
        val stateNow = _uiState.value
        if (stateNow.creatorMetrics.monetizationStatus != MonetizationStatus.APPROVED) {
            _uiState.update { it.copy(
                monetization = it.monetization.copy(
                    uiFlags = it.monetization.uiFlags.copy(
                        monetizationErrorMessage = "ब्रांड कोलैब स्वीकार करने के लिए पहले मोनेटाइज़ेशन अप्रूवल प्राप्त करें।"
                    )
                )
            ) }
            return
        }
        val ctx = appContextRef ?: return
        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                db.collection("brand_collabs")
                    .document(offerId)
                    .update(
                        mapOf(
                            "status" to "ACCEPTED",
                            "acceptedByCreatorUid" to uid,
                            "acceptedByCreatorName" to stateNow.currentUser.fullName.ifBlank { "क्रिएटर" },
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    .await()
                _uiState.update {
                    it.copy(
                        monetization = it.monetization.copy(
                            uiFlags = it.monetization.uiFlags.copy(
                                monetizationStatusMessage = "ब्रांड कोलैब ऑफ़र स्वीकार कर लिया गया है! अब दुकानदार से संपर्क करके प्रमोशन रील बनाएं।"
                            )
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Accept brand collab failed: ${t.message}")
                _uiState.update {
                    it.copy(
                        monetization = it.monetization.copy(
                            uiFlags = it.monetization.uiFlags.copy(
                                monetizationErrorMessage = "ऑफ़र स्वीकार करने में त्रुटि: ${t.message ?: "कृपया पुनः प्रयास करें।"}"
                            )
                        )
                    )
                }
            }
        }
    }

    // ========================================================================
    // SUPER ADMIN MONETIZATION, PROFIT & PAYOUT CONTROLS
    // ========================================================================

    fun loadAdminMonetizationDashboard() {
        val ctx = appContextRef ?: return
        val db = runCatching { FirebaseSamajRepository.getFirestoreInstance(ctx) }.getOrNull() ?: return

        adminMonetizationRequestsListener?.remove()
        adminPayoutRequestsListener?.remove()

        runCatching {
            adminMonetizationRequestsListener = db.collection("monetization_requests")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w("SamajViewModel", "Admin monetization requests listener warning: ${error.message}")
                        return@addSnapshotListener
                    }
                    val list = snapshot?.documents.orEmpty().map { doc ->
                        MonetizationApplication(
                            id = doc.id,
                            creatorUid = doc.getString("creatorUid").orEmpty(),
                            creatorName = doc.getString("creatorName").orEmpty(),
                            creatorLocation = doc.getString("creatorLocation").orEmpty(),
                            followersCount = (doc.get("followersCount") as? Number)?.toInt() ?: 0,
                            totalReach = (doc.get("totalReach") as? Number)?.toLong() ?: 0L,
                            totalReelViews = (doc.get("totalReelViews") as? Number)?.toLong() ?: 0L,
                            validMonetizedViews = (doc.get("validMonetizedViews") as? Number)?.toLong() ?: 0L,
                            engagementCount = (doc.get("engagementCount") as? Number)?.toLong() ?: 0L,
                            engagementRatePercent = (doc.get("engagementRatePercent") as? Number)?.toDouble() ?: 0.0,
                            status = doc.getString("status") ?: "PENDING",
                            payoutNote = doc.getString("payoutNote").orEmpty(),
                            submittedAtMillis = (doc.get("submittedAtMillis") as? Number)?.toLong() ?: 0L
                        )
                    }.sortedByDescending { it.submittedAtMillis }
                    _uiState.update { it.copy(
                        monetization = it.monetization.copy(
                            adminMonetizationRequests = list
                        )
                    ) }
                }
        }.onFailure { t ->
            Log.w("SamajViewModel", "Failed to listen monetization_requests: ${t.message}")
        }

        runCatching {
            adminPayoutRequestsListener = db.collection("payout_requests")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w("SamajViewModel", "Admin payout requests listener warning: ${error.message}")
                        return@addSnapshotListener
                    }
                    val list = snapshot?.documents.orEmpty().map { doc ->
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
                    _uiState.update { it.copy(
                        monetization = it.monetization.copy(
                            adminPayoutRequests = list
                        )
                    ) }
                }
        }.onFailure { t ->
            Log.w("SamajViewModel", "Failed to listen payout_requests: ${t.message}")
        }
    }

    fun saveAdminMonetizationConfig(
        isGlobalEnabled: Boolean,
        payoutPer1000Views: Double,
        platformCommissionPercent: Double = MonetizationConfig.ADMIN_BRAND_COMMISSION_PERCENT,
        followersTarget: Int = MonetizationConfig.FOLLOWERS_TARGET,
        validReelViewsTarget: Long = MonetizationConfig.VALID_REEL_VIEWS_TARGET.toLong()
    ) {
        if (!_uiState.value.isCurrentUserVerifiedSuperAdmin && !_uiState.value.isAdminLoggedIn) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही मोनेटाइज़ेशन दरें बदल सकते हैं।")
            return
        }
        val ctx = appContextRef ?: return
        val adminUid = activeSignedInUid()
        val safeRate = payoutPer1000Views.coerceIn(0.0, 100.0)
        val safeCommission = platformCommissionPercent.coerceIn(0.0, 90.0)
        val safeFollowersTarget = followersTarget.coerceIn(1, 10_000_000)
        val safeViewsTarget = validReelViewsTarget.coerceIn(1L, 100_000_000L)
        val nowMillis = System.currentTimeMillis()

        _uiState.update { it.copy(
            monetization = it.monetization.copy(
                uiFlags = it.monetization.uiFlags.copy(
                    isSavingMonetizationConfig = true
                )
            )
        ) }

        val payload = hashMapOf<String, Any>(
            "isGlobalMonetizationEnabled" to isGlobalEnabled,
            "payoutPer1000Views" to safeRate,
            "platformCommissionPercent" to safeCommission,
            "followersTarget" to safeFollowersTarget,
            "validReelViewsTarget" to safeViewsTarget,
            "updatedByUid" to adminUid,
            "updatedAtMillis" to nowMillis,
            "updatedAt" to FieldValue.serverTimestamp()
        )

        val nextConfig = CreatorMonetizationConfig(
            isGlobalMonetizationEnabled = isGlobalEnabled,
            payoutPer1000Views = safeRate,
            platformCommissionPercent = safeCommission,
            followersTarget = safeFollowersTarget,
            validReelViewsTarget = safeViewsTarget,
            updatedByUid = adminUid,
            updatedAtMillis = nowMillis
        )
        val bannerText = "✅ मोनेटाइज़ेशन सेटिंग सेव हुई: ${formatInrAmount(safeRate)} / 1,000 व्यूज़ • लक्ष्य: ${formatMetricCount(safeFollowersTarget.toLong())} फ़ॉलोअर्स / ${formatMetricCount(safeViewsTarget)} व्यूज़"

        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                db.collection("admin_config")
                    .document(MonetizationConfig.ADMIN_CONFIG_DOC_ID)
                    .set(payload, SetOptions.merge())
                    .await()

                _uiState.update { state ->
                    state.copy(
                        monetization = state.monetization.copy(
                            creatorMonetizationConfig = nextConfig,
                            uiFlags = state.monetization.uiFlags.copy(
                                isSavingMonetizationConfig = false
                            )
                        ),
                        statusBannerMessage = bannerText
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Save monetization config failed: ${t.message}")
                _uiState.update {
                    it.copy(
                        monetization = it.monetization.copy(
                            uiFlags = it.monetization.uiFlags.copy(
                                isSavingMonetizationConfig = false
                            )
                        ),
                        statusBannerMessage = "❌ मोनेटाइज़ेशन सेटिंग सेव नहीं हुई: ${t.message}"
                    )
                }
            }
        }
    }

    fun approveMonetizationRequest(request: MonetizationApplication) {
        if (!_uiState.value.isCurrentUserVerifiedSuperAdmin && !_uiState.value.isAdminLoggedIn) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही आवेदन स्वीकृत कर सकते हैं।")
            return
        }
        val ctx = appContextRef ?: return
        val adminUid = activeSignedInUid()
        val nowMillis = System.currentTimeMillis()
        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                val batch = db.batch()
                batch.update(
                    db.collection("monetization_requests").document(request.id),
                    mapOf(
                        "status" to "APPROVED",
                        "reviewedByUid" to adminUid,
                        "reviewedAtMillis" to nowMillis,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (request.creatorUid.isNotBlank()) {
                    batch.set(
                        db.collection("users").document(request.creatorUid),
                        mapOf(
                            "isMonetizationApproved" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                    )
                }
                batch.commit().await()
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "✅ ${request.creatorName.ifBlank { "क्रिएटर" }} का मोनेटाइज़ेशन आवेदन स्वीकृत हो गया!"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Approve monetization request failed: ${t.message}")
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "❌ आवेदन स्वीकृत करने में त्रुटि: ${t.message}"
                    )
                }
            }
        }
    }

    fun rejectMonetizationRequest(request: MonetizationApplication, note: String = "") {
        if (!_uiState.value.isCurrentUserVerifiedSuperAdmin && !_uiState.value.isAdminLoggedIn) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही आवेदन अस्वीकृत कर सकते हैं।")
            return
        }
        val ctx = appContextRef ?: return
        val adminUid = activeSignedInUid()
        val nowMillis = System.currentTimeMillis()
        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                val batch = db.batch()
                batch.update(
                    db.collection("monetization_requests").document(request.id),
                    mapOf(
                        "status" to "REJECTED",
                        "reviewedByUid" to adminUid,
                        "reviewNote" to note.trim().take(300),
                        "reviewedAtMillis" to nowMillis,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (request.creatorUid.isNotBlank()) {
                    batch.set(
                        db.collection("users").document(request.creatorUid),
                        mapOf(
                            "isMonetizationApproved" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                    )
                }
                batch.commit().await()
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "⚠️ ${request.creatorName.ifBlank { "क्रिएटर" }} का मोनेटाइज़ेशन आवेदन अस्वीकृत किया गया।"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Reject monetization request failed: ${t.message}")
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "❌ आवेदन अस्वीकृत करने में त्रुटि: ${t.message}"
                    )
                }
            }
        }
    }

    fun markPayoutRequestPaid(request: PayoutRequest, utrReferenceId: String) {
        if (!_uiState.value.isCurrentUserVerifiedSuperAdmin && !_uiState.value.isAdminLoggedIn) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही पेआउट पूर्ण कर सकते हैं।")
            return
        }
        val cleanUtr = utrReferenceId.trim()
        if (cleanUtr.length < 4) {
            _uiState.update { it.copy(
                statusBannerMessage = "⚠️ भुगतान पूर्ण चिह्नित करने से पहले सही UTR / Reference ID दर्ज करें।"
            ) }
            return
        }
        val ctx = appContextRef ?: return
        val adminUid = activeSignedInUid()
        val nowMillis = System.currentTimeMillis()
        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                val userRef = db.collection("users").document(request.creatorUid)
                val payoutRef = db.collection("payout_requests").document(request.id)

                db.runTransaction { tx ->
                    val payoutSnap = tx.get(payoutRef)
                    val currentStatus = payoutSnap.getString("status") ?: "PENDING"
                    if (currentStatus.equals("PAID", ignoreCase = true)) {
                        return@runTransaction
                    }
                    val userSnap = tx.get(userRef)
                    val currentBalance = (userSnap.get("walletBalance") as? Number)?.toDouble() ?: 0.0
                    val currentWithdrawn = (userSnap.get("totalWithdrawnInr") as? Number)?.toDouble() ?: 0.0
                    val nextBalance = (currentBalance - request.amountInr).coerceAtLeast(0.0)
                    val nextWithdrawn = currentWithdrawn + request.amountInr

                    tx.update(
                        payoutRef,
                        mapOf(
                            "status" to "PAID",
                            "utrReferenceId" to cleanUtr.take(80),
                            "processedByUid" to adminUid,
                            "processedAtMillis" to nowMillis,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        userRef,
                        mapOf(
                            "walletBalance" to nextBalance,
                            "totalWithdrawnInr" to nextWithdrawn,
                            "updatedAt" to FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                    )
                }.await()

                _uiState.update {
                    it.copy(
                        statusBannerMessage = "✅ ${request.creatorName} को ${formatInrAmount(request.amountInr)} का भुगतान पूर्ण (UTR: $cleanUtr) व वॉलेट से कटौती हो गई!"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Mark payout paid failed: ${t.message}")
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "❌ पेआउट अपडेट करने में त्रुटि: ${t.message}"
                    )
                }
            }
        }
    }

    fun rejectPayoutRequest(request: PayoutRequest, note: String = "") {
        if (!_uiState.value.isCurrentUserVerifiedSuperAdmin && !_uiState.value.isAdminLoggedIn) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही पेआउट अस्वीकृत कर सकते हैं।")
            return
        }
        val ctx = appContextRef ?: return
        val adminUid = activeSignedInUid()
        val nowMillis = System.currentTimeMillis()
        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                db.collection("payout_requests")
                    .document(request.id)
                    .update(
                        mapOf(
                            "status" to "REJECTED",
                            "adminNote" to note.trim().take(300),
                            "processedByUid" to adminUid,
                            "processedAtMillis" to nowMillis,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    .await()
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "⚠️ ${request.creatorName} का ${formatInrAmount(request.amountInr)} निकासी अनुरोध अस्वीकृत किया गया।"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Reject payout failed: ${t.message}")
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "❌ पेआउट अस्वीकृत करने में त्रुटि: ${t.message}"
                    )
                }
            }
        }
    }

    // ========================================================================
    // REFER & EARN: INSTALL REFERRER, ANTI-FRAUD, 2-STAGE REWARDS & PAYOUTS
    // ========================================================================

    private fun attachReferralListenersAndTrackDailyStreak(context: android.content.Context, uid: String) {
        referralSettingsListener?.remove()
        referralSettingsListener = null
        referredMembersListener?.remove()
        referredMembersListener = null
        referralPayoutRequestsListener?.remove()
        referralPayoutRequestsListener = null

        val db = runCatching { FirebaseSamajRepository.getFirestoreInstance(context) }.getOrNull() ?: return

        // 1. Live Admin Referral Settings (stage1RewardAmount, stage2BonusAmount, requiredActiveDays, minWithdrawalAmount)
        runCatching {
            referralSettingsListener = db.collection("admin_config")
                .document(ReferralConfig.ADMIN_REFERRAL_CONFIG_DOC_ID)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w("SamajViewModel", "Referral settings listener warning: ${error.message}")
                        return@addSnapshotListener
                    }
                    if (snapshot == null || !snapshot.exists()) return@addSnapshotListener
                    val parsedSettings = CreatorMetricsRepository.parseReferralSettings(snapshot)
                    _uiState.update { state ->
                        state.copy(
                            referral = state.referral.copy(referralSettings = parsedSettings)
                        )
                    }
                }
        }.onFailure { t ->
            Log.w("SamajViewModel", "Failed to attach referral settings listener: ${t.message}")
        }

        // 2. Live list of all members referred by this user
        runCatching {
            referredMembersListener = db.collection("referrals")
                .whereEqualTo("referrerUid", uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w("SamajViewModel", "Referred members listener warning: ${error.message}")
                        return@addSnapshotListener
                    }
                    val list = CreatorMetricsRepository.parseReferredMembers(snapshot?.documents.orEmpty())
                    _uiState.update { state ->
                        state.copy(
                            referral = state.referral.copy(referredMembers = list)
                        )
                    }
                }
        }.onFailure { t ->
            Log.w("SamajViewModel", "Failed to attach referred members listener: ${t.message}")
        }

        // 3. Live referral UPI withdrawal history for this user
        runCatching {
            referralPayoutRequestsListener = db.collection("referral_payout_requests")
                .whereEqualTo("userUid", uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w("SamajViewModel", "Referral payout history listener warning: ${error.message}")
                        return@addSnapshotListener
                    }
                    val list = CreatorMetricsRepository.parseReferralPayoutRequests(snapshot?.documents.orEmpty())
                    _uiState.update { state ->
                        state.copy(
                            referral = state.referral.copy(referralPayoutRequests = list)
                        )
                    }
                }
        }.onFailure { t ->
            Log.w("SamajViewModel", "Failed to attach referral payout requests listener: ${t.message}")
        }

        // 4. Ensure unique referralCode (OAD + 5 chars), consume pending Play Install Referrer code, & record today's active streak
        activeListenerJobs += launchSafeSync {
            com.example.SamajApplication.pendingInstallReferrerCode.collect { pendingCode ->
                if (pendingCode.length >= 6 && _uiState.value.referredByCode.isBlank()) {
                    applyReferralCodeIfEligible(rawCode = pendingCode, isManualEntry = false)
                }
            }
        }
        viewModelScope.launch {
            ensureUserReferralCodeAndProcessReferrer(context = context, uid = uid)
            recordDailyReferralActiveOpen()
        }
    }

    private suspend fun ensureUserReferralCodeAndProcessReferrer(context: android.content.Context, uid: String) {
        val db = runCatching { FirebaseSamajRepository.getFirestoreInstance(context) }.getOrNull() ?: return
        try {
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val existingCode = snap.getString("referralCode")?.trim()?.uppercase(Locale.US).orEmpty()
            val resolvedCode = if (ReferralConfig.isStandardGeneratedCode(existingCode)) {
                existingCode
            } else {
                ReferralConfig.generateUniqueReferralCode(uid)
            }

            if (snap.exists() && existingCode != resolvedCode) {
                userRef.update(
                    mapOf(
                        "referralCode" to resolvedCode,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            context.getSharedPreferences(ReferralConfig.PREFS_NAME, android.content.Context.MODE_PRIVATE)
                .edit()
                .putString(ReferralConfig.KEY_CACHED_MY_REFERRAL_CODE, resolvedCode)
                .apply()

            _uiState.update { state ->
                state.copy(
                    currentUser = state.currentUser.copy(referralCode = resolvedCode),
                    referral = state.referral.copy(
                        myReferralCode = resolvedCode
                    )
                )
            }

            val existingReferredBy = snap.getString("referredByCode")?.trim()?.uppercase(Locale.US).orEmpty()
            val pendingRefCode = com.example.SamajApplication.getPendingReferredByCode(context)
            if (existingReferredBy.isBlank() && pendingRefCode.isNotBlank()) {
                applyReferralCodeIfEligible(rawCode = pendingRefCode, isManualEntry = false)
            } else if (existingReferredBy.isNotBlank() && pendingRefCode.isNotBlank()) {
                com.example.SamajApplication.clearPendingReferredByCode(context)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Log.w("SamajViewModel", "Ensure referral code failed: ${t.message}")
        }
    }

    fun refreshReferralDashboardData() {
        val uid = activeSignedInUid()
        val ctx = appContextRef ?: return
        if (uid.isBlank()) return
        viewModelScope.launch {
            ensureUserReferralCodeAndProcessReferrer(ctx, uid)
            recordDailyReferralActiveOpen()
        }
    }

    fun applyReferralCodeIfEligible(rawCode: String, isManualEntry: Boolean = true) {
        val uid = activeSignedInUid()
        val ctx = appContextRef ?: return
        if (uid.isBlank()) return

        val cleanCode = ReferralConfig.extractRefCodeFromReferrerString(rawCode)
            .ifBlank { rawCode.trim().uppercase(Locale.US).filter { it.isLetterOrDigit() || it == '-' } }

        if (cleanCode.length < 6) {
            if (isManualEntry) {
                _uiState.update {
                    it.copy(
                        referral = it.referral.copy(
                            uiFlags = it.referral.uiFlags.copy(
                                referralErrorMessage = "कृपया सही रेफ़रल कोड दर्ज करें (उदा. OAD8K4M2)।"
                            )
                        )
                    )
                }
            }
            return
        }

        val myOwnCode = _uiState.value.effectiveMyReferralCode
        if (cleanCode.equals(myOwnCode, ignoreCase = true)) {
            if (isManualEntry) {
                _uiState.update {
                    it.copy(
                        referral = it.referral.copy(
                            uiFlags = it.referral.uiFlags.copy(
                                referralErrorMessage = "आप स्वयं का रेफ़रल कोड उपयोग नहीं कर सकते।"
                            )
                        )
                    )
                }
            }
            com.example.SamajApplication.clearPendingReferredByCode(ctx)
            return
        }

        _uiState.update {
            it.copy(
                referral = it.referral.copy(
                    uiFlags = it.referral.uiFlags.copy(
                        isApplyingReferralCode = true,
                        referralErrorMessage = null,
                        referralStatusMessage = null
                    )
                )
            )
        }

        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                val myUserRef = db.collection("users").document(uid)
                val myUserSnap = myUserRef.get().await()

                val alreadyReferredBy = myUserSnap.getString("referredByCode")?.trim().orEmpty()
                if (alreadyReferredBy.isNotBlank()) {
                    com.example.SamajApplication.clearPendingReferredByCode(ctx)
                    _uiState.update {
                        it.copy(
                            referral = it.referral.copy(
                                referredByCode = alreadyReferredBy,
                                uiFlags = it.referral.uiFlags.copy(
                                    isApplyingReferralCode = false,
                                    showPostProfileReferralCodePrompt = false,
                                    referralErrorMessage = if (isManualEntry) "आपका अकाउंट पहले से कोड $alreadyReferredBy से जुड़ा है।" else null
                                )
                            )
                        )
                    }
                    return@launch
                }

                // Anti-fraud check 1: One referral per unique ANDROID_ID device
                val rawAndroidId = com.example.SamajApplication.getDeviceAndroidId(ctx)
                val deviceIdHash = ReferralConfig.sha256Hex(rawAndroidId)
                if (deviceIdHash.isNotBlank()) {
                    val deviceClaimSnap = db.collection("referral_claims")
                        .document("device_$deviceIdHash")
                        .get()
                        .await()
                    if (deviceClaimSnap.exists()) {
                        val claimedUid = deviceClaimSnap.getString("uid").orEmpty()
                        if (claimedUid != uid) {
                            com.example.SamajApplication.clearPendingReferredByCode(ctx)
                            _uiState.update {
                                it.copy(
                                    referral = it.referral.copy(
                                        uiFlags = it.referral.uiFlags.copy(
                                            isApplyingReferralCode = false,
                                            showPostProfileReferralCodePrompt = false,
                                            referralErrorMessage = if (isManualEntry) "इस मोबाइल डिवाइस से पहले ही एक रेफ़रल लाभ लिया जा चुका है।" else null
                                        )
                                    )
                                )
                            }
                            return@launch
                        }
                    }
                }

                // Anti-fraud check 2: One referral per unique normalized phone number
                val myPhone = normalizeIndianPhone(
                    _uiState.value.currentUser.publicPhoneIfAllowed
                        .ifBlank { myUserSnap.getString("phone").orEmpty() }
                )
                val phoneHash = if (myPhone.length >= 10) ReferralConfig.sha256Hex(myPhone) else ""
                if (phoneHash.isNotBlank()) {
                    val phoneClaimSnap = db.collection("referral_claims")
                        .document("phone_$phoneHash")
                        .get()
                        .await()
                    if (phoneClaimSnap.exists()) {
                        val claimedUid = phoneClaimSnap.getString("uid").orEmpty()
                        if (claimedUid != uid) {
                            com.example.SamajApplication.clearPendingReferredByCode(ctx)
                            _uiState.update {
                                it.copy(
                                    referral = it.referral.copy(
                                        uiFlags = it.referral.uiFlags.copy(
                                            isApplyingReferralCode = false,
                                            showPostProfileReferralCodePrompt = false,
                                            referralErrorMessage = if (isManualEntry) "इस मोबाइल नंबर से पहले ही एक रेफ़रल दर्ज किया जा चुका है।" else null
                                        )
                                    )
                                )
                            }
                            return@launch
                        }
                    }
                }

                // Look up referrer by referralCode
                val referrerQuery = db.collection("users")
                    .whereEqualTo("referralCode", cleanCode)
                    .limit(1)
                    .get()
                    .await()

                val referrerDoc = referrerQuery.documents.firstOrNull()
                if (referrerDoc == null) {
                    _uiState.update {
                        it.copy(
                            referral = it.referral.copy(
                                uiFlags = it.referral.uiFlags.copy(
                                    isApplyingReferralCode = false,
                                    referralErrorMessage = if (isManualEntry) "रेफ़रल कोड '$cleanCode' नहीं मिला। कृपया जांच कर पुनः प्रयास करें।" else null
                                )
                            )
                        )
                    }
                    return@launch
                }

                val referrerUid = referrerDoc.id
                if (referrerUid == uid) {
                    com.example.SamajApplication.clearPendingReferredByCode(ctx)
                    _uiState.update {
                        it.copy(
                            referral = it.referral.copy(
                                uiFlags = it.referral.uiFlags.copy(
                                    isApplyingReferralCode = false,
                                    referralErrorMessage = if (isManualEntry) "स्वयं का रेफ़रल कोड मान्य नहीं है।" else null
                                )
                            )
                        )
                    }
                    return@launch
                }

                val todayKey = ReferralConfig.todayCalendarDateKey()
                val nowMillis = System.currentTimeMillis()
                val currentUser = _uiState.value.currentUser
                val batch = db.batch()

                if (deviceIdHash.isNotBlank()) {
                    batch.set(
                        db.collection("referral_claims").document("device_$deviceIdHash"),
                        mapOf(
                            "uid" to uid,
                            "type" to "ANDROID_ID",
                            "referralCodeUsed" to cleanCode,
                            "createdAtMillis" to nowMillis
                        ),
                        SetOptions.merge()
                    )
                }
                if (phoneHash.isNotBlank()) {
                    batch.set(
                        db.collection("referral_claims").document("phone_$phoneHash"),
                        mapOf(
                            "uid" to uid,
                            "type" to "PHONE",
                            "referralCodeUsed" to cleanCode,
                            "createdAtMillis" to nowMillis
                        ),
                        SetOptions.merge()
                    )
                }

                batch.set(
                    myUserRef,
                    mapOf(
                        "referredByCode" to cleanCode,
                        "referredByUid" to referrerUid,
                        "deviceIdHash" to deviceIdHash,
                        "activeDates" to FieldValue.arrayUnion(todayKey),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )

                val referralDocRef = db.collection("referrals").document(uid)
                batch.set(
                    referralDocRef,
                    mapOf(
                        "referredUid" to uid,
                        "referredName" to currentUser.fullName.ifBlank { "समाज सदस्य" },
                        "referredPhone" to myPhone,
                        "referredLocation" to currentUser.formattedLocation,
                        "referrerUid" to referrerUid,
                        "referralCodeUsed" to cleanCode,
                        "deviceIdHash" to deviceIdHash,
                        "profileCompleted" to (!isBioDataIncomplete(currentUser)),
                        "profileCompletedRewarded" to false,
                        "activeDates" to FieldValue.arrayUnion(todayKey),
                        "activeDaysRewarded" to false,
                        "stage1AmountCredited" to 0.0,
                        "stage2AmountCredited" to 0.0,
                        "createdAtMillis" to nowMillis,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )

                batch.commit().await()
                com.example.SamajApplication.clearPendingReferredByCode(ctx)

                _uiState.update {
                    it.copy(
                        referral = it.referral.copy(
                            referredByCode = cleanCode,
                            uiFlags = it.referral.uiFlags.copy(
                                isApplyingReferralCode = false,
                                showPostProfileReferralCodePrompt = false,
                                referralStatusMessage = "✅ रेफ़रल कोड $cleanCode सफलतापूर्वक जुड़ गया!",
                                referralErrorMessage = null
                            )
                        )
                    )
                }

                // If user already completed profile, immediately check Stage 1 reward
                if (!isBioDataIncomplete(currentUser)) {
                    checkAndCreditStage1ReferralReward(
                        uid = uid,
                        fullName = currentUser.fullName,
                        phone = myPhone,
                        location = currentUser.formattedLocation
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Apply referral code failed: ${t.message}")
                _uiState.update {
                    it.copy(
                        referral = it.referral.copy(
                            uiFlags = it.referral.uiFlags.copy(
                                isApplyingReferralCode = false,
                                referralErrorMessage = if (isManualEntry) "कोड जोड़ने में त्रुटि: ${t.message ?: "कृपया पुनः प्रयास करें।"}" else null
                            )
                        )
                    )
                }
            }
        }
    }

    /**
     * Stage 1 Reward: Credits `stage1RewardAmount` (default ₹5) to referrer's `referralWalletBalance`
     * once the referred user saves a complete profile (name, phone, village/city).
     */
    private fun checkAndCreditStage1ReferralReward(
        uid: String,
        fullName: String,
        phone: String,
        location: String
    ) {
        val ctx = appContextRef ?: return
        val hasName = fullName.trim().length >= 2 && fullName.trim() != "समाज सदस्य"
        val cleanPhone = normalizeIndianPhone(phone)
        val hasPhone = cleanPhone.length >= 10
        val hasLocation = location.trim().isNotBlank()
        if (!hasName || !hasPhone || !hasLocation) return

        val settings = _uiState.value.referralSettings
        if (!settings.isReferralEnabled) return

        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                val phoneHash = ReferralConfig.sha256Hex(cleanPhone)
                if (phoneHash.isNotBlank()) {
                    val claimSnap = db.collection("referral_claims")
                        .document("phone_$phoneHash")
                        .get()
                        .await()
                    if (claimSnap.exists() && claimSnap.getString("uid").orEmpty() != uid) {
                        Log.w("SamajViewModel", "Stage 1 blocked: phone already claimed by another UID")
                        return@launch
                    }
                    db.collection("referral_claims")
                        .document("phone_$phoneHash")
                        .set(
                            mapOf(
                                "uid" to uid,
                                "type" to "PHONE",
                                "updatedAt" to FieldValue.serverTimestamp()
                            ),
                            SetOptions.merge()
                        ).await()
                }

                val referralRef = db.collection("referrals").document(uid)
                val userRef = db.collection("users").document(uid)
                val rewardAmount = settings.stage1RewardAmount.coerceAtLeast(0.0)

                val credited = db.runTransaction { tx ->
                    val refSnap = tx.get(referralRef)
                    if (!refSnap.exists()) return@runTransaction false
                    val referrerUid = refSnap.getString("referrerUid").orEmpty()
                    if (referrerUid.isBlank() || referrerUid == uid) return@runTransaction false
                    if (refSnap.getBoolean("isBlocked") == true) return@runTransaction false
                    val alreadyRewarded = refSnap.getBoolean("profileCompletedRewarded") == true
                    if (alreadyRewarded) return@runTransaction false

                    val referrerRef = db.collection("users").document(referrerUid)
                    val referrerSnap = tx.get(referrerRef)
                    if (referrerSnap.getBoolean("referralBlocked") == true) return@runTransaction false
                    val currentRefBalance = (referrerSnap.get("referralWalletBalance") as? Number)?.toDouble() ?: 0.0
                    val currentRefEarned = (referrerSnap.get("referralTotalEarnedInr") as? Number)?.toDouble() ?: 0.0

                    tx.update(
                        referralRef,
                        mapOf(
                            "referredName" to fullName.trim().take(120),
                            "referredPhone" to cleanPhone,
                            "referredLocation" to location.trim().take(160),
                            "profileCompleted" to true,
                            "profileCompletedRewarded" to true,
                            "stage1AmountCredited" to rewardAmount,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        userRef,
                        mapOf(
                            "profileCompletedRewarded" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                    )
                    tx.set(
                        referrerRef,
                        mapOf(
                            "referralWalletBalance" to (currentRefBalance + rewardAmount),
                            "referralTotalEarnedInr" to (currentRefEarned + rewardAmount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                    )
                    true
                }.await()

                if (credited) {
                    Log.i("SamajViewModel", "Stage 1 referral reward (${formatWholeOrDecimalInr(rewardAmount)}) credited for referred uid=$uid")
                    checkAndCreditStage2ReferralBonusIfEligible(uid)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Stage 1 referral reward warning: ${t.message}")
            }
        }
    }

    /**
     * Stage 2 Daily Active Streak Tracker: Adds today's calendar date (yyyy-MM-dd)
     * to `activeDates` once per day and automatically credits `stage2BonusAmount`
     * (default ₹10) once `activeDates.size >= requiredActiveDays` (default 10).
     */
    fun recordDailyReferralActiveOpen() {
        val uid = activeSignedInUid()
        val ctx = appContextRef ?: return
        if (uid.isBlank()) return

        val todayKey = ReferralConfig.todayCalendarDateKey()
        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                val userRef = db.collection("users").document(uid)
                val referralRef = db.collection("referrals").document(uid)

                if (userRef.get().await().exists()) {
                    userRef.update(
                        mapOf(
                            "activeDates" to FieldValue.arrayUnion(todayKey),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }

                val refSnap = referralRef.get().await()
                if (refSnap.exists()) {
                    referralRef.update(
                        mapOf(
                            "activeDates" to FieldValue.arrayUnion(todayKey),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    checkAndCreditStage2ReferralBonusIfEligible(uid)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Daily referral streak update warning: ${t.message}")
            }
        }
    }

    fun markCurrentUserOnlineIfForeground() {
        val uid = activeSignedInUid()
        if (uid.isNotBlank() && isAppInForeground) {
            UserPresenceLiveBridge.setCurrentUserUid(uid)
            startPresenceHeartbeat(uid)
        }
    }

    fun onAppForegroundStarted() {
        isAppInForeground = true
        val uid = activeSignedInUid()
        if (uid.isNotBlank()) {
            UserPresenceLiveBridge.setCurrentUserUid(uid)
            if (lastWrittenPresenceOnline != true || presenceHeartbeatJob?.isActive != true) {
                startPresenceHeartbeat(uid)
            }
        }
    }

    fun onAppBackgroundStopped() {
        isAppInForeground = false
        presenceHeartbeatJob?.cancel()
        presenceHeartbeatJob = null
        // ON_STOP / ऐप बंद होने पर Refer टाइमर तुरंत रोकें और बचे हुए pending seconds सेव/फ्लश करें
        pauseReferTimerAndFlushPending()
        val uid = activeSignedInUid()
        if (uid.isNotBlank()) {
            writeUserPresenceToFirestore(uid = uid, isOnline = false, force = false)
        }
    }

    private fun startPresenceHeartbeat(uid: String) {
        if (uid.isBlank()) return
        presenceHeartbeatJob?.cancel()
        writeUserPresenceToFirestore(uid = uid, isOnline = true, force = true)
        presenceHeartbeatJob = viewModelScope.launch {
            while (isAppInForeground) {
                delay(60_000L)
                if (!isAppInForeground) break
                val liveUid = activeSignedInUid().ifBlank { uid }
                if (liveUid.isNotBlank()) {
                    writeUserPresenceToFirestore(uid = liveUid, isOnline = true, force = true)
                }
            }
        }
    }

    private fun writeUserPresenceToFirestore(uid: String, isOnline: Boolean, force: Boolean = false) {
        if (uid.isBlank()) return
        val ctx = appContextRef ?: return
        val nowMs = System.currentTimeMillis()
        // एक ही तरह की लगातार offline राइट को रोकें ताकि डुप्लीकेट राइट न हों
        if (!force && !isOnline && lastWrittenPresenceOnline == false && (nowMs - lastWrittenPresenceAtMillis) < 3_000L) {
            return
        }
        lastWrittenPresenceOnline = isOnline
        lastWrittenPresenceAtMillis = nowMs

        // लोकल StateFlow व लाइव ब्रिज तुरंत अपडेट करें ताकि Profile/Chat UI बिना देरी के सिंक हो
        UserPresenceLiveBridge.updateSingleUser(uid = uid, isOnline = isOnline, lastSeen = nowMs)
        latestPresenceByUid = latestPresenceByUid.toMutableMap().apply {
            put(uid, UserPresenceEntry(uid = uid, isOnline = isOnline, lastSeen = nowMs))
        }
        _uiState.update { state ->
            if (state.currentUser.uid == uid) {
                state.copy(
                    currentUser = state.currentUser.copy(isOnline = isOnline, lastSeen = nowMs)
                )
            } else {
                state
            }
        }

        val db = runCatching { FirebaseSamajRepository.getFirestoreInstance(ctx) }.getOrNull() ?: return
        val userRef = db.collection("users").document(uid)
        // firestore.rules के अनुसार lastSeen numeric(int) और updatedAt serverTimestamp() सुरक्षित रूप से लिखें
        val payload = mapOf<String, Any>(
            "isOnline" to isOnline,
            "lastSeen" to nowMs,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        runCatching {
            userRef.update(payload)
                .addOnFailureListener { err ->
                    // राइट विफल होने पर केवल शांत लॉग करें और लोकल लाइव स्थिति को stale Offline न बनाएं
                    Log.d("SamajViewModel", "Presence write skipped safely for $uid: ${err.message}")
                }
        }
    }

    private fun attachUserPresenceListener(context: android.content.Context) {
        userPresenceListener?.remove()
        val db = runCatching { FirebaseSamajRepository.getFirestoreInstance(context) }.getOrNull() ?: return
        userPresenceListener = db.collection("users")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w("SamajViewModel", "User presence listener warning: ${error.message}")
                    return@addSnapshotListener
                }
                if (snapshot == null) return@addSnapshotListener
                val activeUid = activeSignedInUid()
                val inForeground = isAppInForeground
                val writtenAtMs = lastWrittenPresenceAtMillis
                val rawDocs = snapshot.documents
                // बड़ी users सूची की पार्सिंग को Main thread से हटाकर Default dispatcher पर चलाएँ
                viewModelScope.launch(Dispatchers.Default) {
                    val presenceMap = LinkedHashMap<String, UserPresenceEntry>(rawDocs.size)
                    for (doc in rawDocs) {
                        if (doc.getBoolean("isDeleted") == true || doc.getBoolean("deleted") == true) continue
                        val resolvedUid = doc.getString("uid")?.takeIf { it.isNotBlank() } ?: doc.id
                        val rawOnlineFlag = doc.getBoolean("isOnline") ?: false
                        val lastSeenMs = (doc.get("lastSeen") as? Number)?.toLong()
                            ?: runCatching { doc.getTimestamp("lastSeen")?.toDate()?.time }.getOrNull()
                            ?: 0L
                        // जब वर्तमान यूज़र foreground में सक्रिय हो तो पुराने/stale false snapshot से Offline ओवरराइट न करें
                        val onlineFlag = if (inForeground && activeUid.isNotBlank() && resolvedUid == activeUid) {
                            true
                        } else {
                            rawOnlineFlag
                        }
                        val resolvedLastSeen = if (inForeground && activeUid.isNotBlank() && resolvedUid == activeUid) {
                            maxOf(lastSeenMs, writtenAtMs)
                        } else {
                            lastSeenMs
                        }
                        presenceMap[resolvedUid] = UserPresenceEntry(
                            uid = resolvedUid,
                            isOnline = onlineFlag,
                            lastSeen = resolvedLastSeen
                        )
                    }
                    latestPresenceByUid = presenceMap
                    UserPresenceLiveBridge.publishPresenceMap(presenceMap)

                    _uiState.update { state ->
                        val myPresence = presenceMap[state.currentUser.uid]
                        val nextCurrentUser = if (myPresence != null) {
                            if (state.currentUser.isOnline != myPresence.isOnline || state.currentUser.lastSeen != myPresence.lastSeen) {
                                state.currentUser.copy(isOnline = myPresence.isOnline, lastSeen = myPresence.lastSeen)
                            } else {
                                state.currentUser
                            }
                        } else if (inForeground && activeUid.isNotBlank() && state.currentUser.uid == activeUid) {
                            val targetLastSeen = maxOf(state.currentUser.lastSeen, writtenAtMs)
                            if (!state.currentUser.isOnline || state.currentUser.lastSeen != targetLastSeen) {
                                state.currentUser.copy(isOnline = true, lastSeen = targetLastSeen)
                            } else {
                                state.currentUser
                            }
                        } else {
                            state.currentUser
                        }
                        var membersChanged = false
                        val nextMembers = state.directory.allMembers.map { member ->
                            val p = presenceMap[member.uid]
                            if (p != null && (member.isOnline != p.isOnline || member.lastSeen != p.lastSeen)) {
                                membersChanged = true
                                member.copy(isOnline = p.isOnline, lastSeen = p.lastSeen)
                            } else {
                                member
                            }
                        }
                        var roomsChanged = false
                        val nextRooms = state.chat.chatRooms.map { room ->
                            val peer = room.peerMember
                            val p = peer?.let { presenceMap[it.uid] }
                            if (peer != null && p != null && (peer.isOnline != p.isOnline || peer.lastSeen != p.lastSeen)) {
                                roomsChanged = true
                                room.copy(peerMember = peer.copy(isOnline = p.isOnline, lastSeen = p.lastSeen))
                            } else {
                                room
                            }
                        }
                        if (nextCurrentUser === state.currentUser && !membersChanged && !roomsChanged) {
                            state
                        } else {
                            state.copy(
                                currentUser = nextCurrentUser,
                                directory = if (membersChanged) state.directory.copy(allMembers = nextMembers) else state.directory,
                                chat = if (roomsChanged) state.chat.copy(chatRooms = nextRooms) else state.chat
                            )
                        }
                    }
                }
            }
    }

    /**
     * Foreground screen-time timer triggered ONLY on Lifecycle ON_RESUME.
     * Counts seconds strictly while the app is actively open on screen, keyed by `yyyy-MM-dd`.
     * Auto-flushes elapsed seconds and sustainable daily-capped Time-Usage Earnings every 60 seconds.
     */
    fun onAppForegroundResumed() {
        val ctx = appContextRef ?: return
        val todayKey = ReferralConfig.todayCalendarDateKey()
        val liveUid = activeSignedInUid()
        if (isAppInForeground && foregroundTimerJob?.isActive == true && lastTimerDateKey == todayKey) {
            if (liveUid.isNotBlank() && (lastWrittenPresenceOnline != true || presenceHeartbeatJob?.isActive != true)) {
                startPresenceHeartbeat(liveUid)
            }
            return
        }
        isAppInForeground = true
        lastTimerDateKey = todayKey
        if (liveUid.isNotBlank()) {
            UserPresenceLiveBridge.setCurrentUserUid(liveUid)
            if (lastWrittenPresenceOnline != true || presenceHeartbeatJob?.isActive != true) {
                startPresenceHeartbeat(liveUid)
            }
        }

        val cachedTodaySecs = com.example.SamajApplication.getDailyActiveSeconds(ctx, todayKey)
        val cachedTotalSecs = com.example.SamajApplication.getTotalActiveSecondsCached(ctx)
        val cachedPaidSecs = com.example.SamajApplication.getDailyPaidSeconds(ctx, todayKey)

        _uiState.update { state ->
            val nextToday = maxOf(state.todayActiveSeconds, cachedTodaySecs)
            val nextTotal = maxOf(state.myTotalActiveSeconds, cachedTotalSecs, nextToday)
            val nextMap = state.myDailyActiveSecondsMap.toMutableMap().apply {
                put(todayKey, maxOf(get(todayKey) ?: 0L, nextToday))
            }
            state.copy(
                referral = state.referral.copy(
                    timer = state.referral.timer.copy(
                        todayActiveSeconds = nextToday,
                        todayPaidSeconds = maxOf(state.todayPaidSeconds, cachedPaidSecs),
                        myTotalActiveSeconds = nextTotal,
                        myDailyActiveSecondsMap = nextMap,
                        isForegroundTimerRunning = true
                    )
                )
            )
        }

        foregroundTimerJob?.cancel()
        foregroundTimerJob = viewModelScope.launch {
            // Retry any persisted unsynced foreground seconds left from previous offline/killed session
            if (liveUid.isNotBlank()) {
                val pendingMap = com.example.SamajApplication.getPendingUnsyncedSecondsMap(ctx)
                pendingMap.forEach { (dKey, pendingSecs) ->
                    if (pendingSecs > 0L) {
                        flushActiveTimeAndCreditUsageEarnings(dKey, pendingSecs, alreadyPersisted = true)
                    }
                }
            }
            var secondsSinceLastFlush = 0L
            var secondsSincePersist = 0L
            while (isAppInForeground) {
                kotlinx.coroutines.delay(1_000L)
                if (!isAppInForeground) break
                val currentKey = ReferralConfig.todayCalendarDateKey()
                if (currentKey != lastTimerDateKey) {
                    // Midnight rollover — flush previous date first
                    val prevKey = lastTimerDateKey
                    val prevDelta = unsyncedForegroundSeconds
                    unsyncedForegroundSeconds = 0L
                    secondsSincePersist = 0L
                    if (prevDelta > 0L && prevKey.isNotBlank()) {
                        com.example.SamajApplication.addPendingUnsyncedSeconds(ctx, prevKey, prevDelta)
                        flushActiveTimeAndCreditUsageEarnings(prevKey, prevDelta, alreadyPersisted = true)
                    }
                    lastTimerDateKey = currentKey
                    val freshToday = com.example.SamajApplication.getDailyActiveSeconds(ctx, currentKey)
                    val freshPaid = com.example.SamajApplication.getDailyPaidSeconds(ctx, currentKey)
                    _uiState.update { st ->
                        st.copy(
                            referral = st.referral.copy(
                                timer = st.referral.timer.copy(
                                    todayActiveSeconds = freshToday,
                                    todayPaidSeconds = freshPaid
                                )
                            )
                        )
                    }
                }

                unsyncedForegroundSeconds++
                secondsSinceLastFlush++
                secondsSincePersist++
                com.example.SamajApplication.addDailyActiveSeconds(ctx, currentKey, 1L)
                if (secondsSincePersist >= 5L) {
                    com.example.SamajApplication.addPendingUnsyncedSeconds(ctx, currentKey, secondsSincePersist)
                    secondsSincePersist = 0L
                }

                _uiState.update { st ->
                    val nextToday = st.todayActiveSeconds + 1L
                    val nextTotal = st.myTotalActiveSeconds + 1L
                    val nextMap = st.myDailyActiveSecondsMap.toMutableMap().apply {
                        put(currentKey, nextToday)
                    }
                    st.copy(
                        referral = st.referral.copy(
                            timer = st.referral.timer.copy(
                                todayActiveSeconds = nextToday,
                                myTotalActiveSeconds = nextTotal,
                                myDailyActiveSecondsMap = nextMap,
                                isForegroundTimerRunning = true
                            )
                        )
                    )
                }

                if (secondsSinceLastFlush >= 60L) {
                    val deltaToFlush = unsyncedForegroundSeconds
                    unsyncedForegroundSeconds = 0L
                    if (secondsSincePersist > 0L) {
                        com.example.SamajApplication.addPendingUnsyncedSeconds(ctx, currentKey, secondsSincePersist)
                        secondsSincePersist = 0L
                    }
                    secondsSinceLastFlush = 0L
                    flushActiveTimeAndCreditUsageEarnings(currentKey, deltaToFlush, alreadyPersisted = true)
                }
            }
            if (secondsSincePersist > 0L) {
                val k = lastTimerDateKey.ifBlank { ReferralConfig.todayCalendarDateKey() }
                com.example.SamajApplication.addPendingUnsyncedSeconds(ctx, k, secondsSincePersist)
            }
        }
    }

    /**
     * Stops foreground screen-time ticker strictly on Lifecycle ON_PAUSE/ON_STOP and persists + flushes remaining seconds.
     */
    fun onAppForegroundPaused() {
        pauseReferTimerAndFlushPending()
    }

    private fun pauseReferTimerAndFlushPending() {
        foregroundTimerJob?.cancel()
        foregroundTimerJob = null
        _uiState.update {
            it.copy(
                referral = it.referral.copy(
                    timer = it.referral.timer.copy(
                        isForegroundTimerRunning = false
                    )
                )
            )
        }

        val ctx = appContextRef ?: return
        val dateKey = lastTimerDateKey.ifBlank { ReferralConfig.todayCalendarDateKey() }
        val delta = unsyncedForegroundSeconds
        unsyncedForegroundSeconds = 0L
        if (delta > 0L) {
            com.example.SamajApplication.addPendingUnsyncedSeconds(ctx, dateKey, delta)
            flushActiveTimeAndCreditUsageEarnings(dateKey, delta, alreadyPersisted = true)
        }
    }

    /**
     * Syncs foreground active seconds to Firestore `users/{uid}` (and `referrals/{uid}` if referred),
     * credits separate daily-capped Time-Usage Earnings (`timeUsageWalletBalance`), and checks Stage 2.
     * Persisted pending seconds are only cleared AFTER Firestore succeeds so offline pauses never lose time.
     */
    private fun flushActiveTimeAndCreditUsageEarnings(
        dateKey: String,
        deltaSeconds: Long,
        alreadyPersisted: Boolean = false
    ) {
        if (deltaSeconds <= 0L) return
        val uid = activeSignedInUid()
        val ctx = appContextRef ?: return
        if (uid.isBlank()) return
        if (!alreadyPersisted) {
            com.example.SamajApplication.addPendingUnsyncedSeconds(ctx, dateKey, deltaSeconds)
        }

        viewModelScope.launch(Dispatchers.IO) {
            flushActiveTimeAndCreditUsageEarningsBlocking(uid, dateKey, deltaSeconds)
        }
    }

    private suspend fun flushActiveTimeAndCreditUsageEarningsBlocking(
        uid: String,
        dateKey: String,
        deltaSeconds: Long
    ) {
        if (deltaSeconds <= 0L || uid.isBlank()) return
        val ctx = appContextRef ?: return
        val settings = _uiState.value.referralSettings
        val maxPaidSecondsPerDay = settings.maxPaidMinutesPerDay.coerceAtLeast(1) * 60L
        val hourlyRate = settings.timeEarningRatePerHour.coerceAtLeast(0.0)
        val localTodaySecs = com.example.SamajApplication.getDailyActiveSeconds(ctx, dateKey)
        val localTotalSecs = com.example.SamajApplication.getTotalActiveSecondsCached(ctx)

        try {
            val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
            val userRef = db.collection("users").document(uid)
            val referralRef = db.collection("referrals").document(uid)

            val resultPair = db.runTransaction { tx ->
                val userSnap = tx.get(userRef)
                val prevDaySecs = ((userSnap.get("dailyActiveSeconds") as? Map<*, *>)?.get(dateKey) as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L
                val prevPaidSecs = ((userSnap.get("dailyPaidSeconds") as? Map<*, *>)?.get(dateKey) as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L
                val prevTotalSecs = (userSnap.get("totalActiveSeconds") as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L
                val prevTimeWallet = (userSnap.get("timeUsageWalletBalance") as? Number)?.toDouble()?.coerceAtLeast(0.0) ?: 0.0
                val prevTimeEarned = (userSnap.get("timeUsageTotalEarnedInr") as? Number)?.toDouble()?.coerceAtLeast(0.0) ?: 0.0
                val isBlocked = userSnap.getBoolean("referralBlocked") == true

                val nextDaySecs = maxOf(prevDaySecs + deltaSeconds, localTodaySecs)
                val nextTotalSecs = maxOf(prevTotalSecs + deltaSeconds, localTotalSecs, nextDaySecs)
                val nextTotalMins = (nextTotalSecs / 60L).toInt()

                val eligiblePaidDelta = if (!isBlocked && settings.isReferralEnabled && hourlyRate > 0.0 && prevPaidSecs < maxPaidSecondsPerDay) {
                    minOf(deltaSeconds, maxPaidSecondsPerDay - prevPaidSecs).coerceAtLeast(0L)
                } else {
                    0L
                }
                val nextPaidSecs = prevPaidSecs + eligiblePaidDelta
                val earnedDeltaInr = (eligiblePaidDelta.toDouble() / 3600.0) * hourlyRate
                val nextTimeWallet = prevTimeWallet + earnedDeltaInr
                val nextTimeEarned = prevTimeEarned + earnedDeltaInr

                val updateMap = mutableMapOf<String, Any>(
                    "dailyActiveSeconds" to mapOf(dateKey to nextDaySecs),
                    "dailyPaidSeconds" to mapOf(dateKey to nextPaidSecs),
                    "totalActiveSeconds" to nextTotalSecs,
                    "totalActiveMinutes" to nextTotalMins,
                    "activeDates" to FieldValue.arrayUnion(dateKey),
                    "timeUsageWalletBalance" to nextTimeWallet,
                    "timeUsageTotalEarnedInr" to nextTimeEarned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                tx.set(userRef, updateMap, SetOptions.merge())

                Triple(nextDaySecs, nextPaidSecs, Pair(nextTimeWallet, nextTimeEarned))
            }.await()

            val (syncedDaySecs, syncedPaidSecs, wallets) = resultPair
            // Mark flushed delta consumed ONLY after Firestore transaction succeeds!
            com.example.SamajApplication.consumePendingUnsyncedSeconds(ctx, dateKey, deltaSeconds)
            com.example.SamajApplication.setDailyActiveSeconds(ctx, dateKey, syncedDaySecs)
            com.example.SamajApplication.setDailyPaidSeconds(ctx, dateKey, syncedPaidSecs)

            val isForCurrentToday = dateKey == ReferralConfig.todayCalendarDateKey()
            _uiState.update { st ->
                val nextTotal = maxOf(st.myTotalActiveSeconds, localTotalSecs, syncedDaySecs)
                val nextMap = st.myDailyActiveSecondsMap.toMutableMap().apply {
                    put(dateKey, maxOf(get(dateKey) ?: 0L, syncedDaySecs))
                }
                st.copy(
                    referral = st.referral.copy(
                        timeUsageWalletBalance = wallets.first,
                        timer = st.referral.timer.copy(
                            todayActiveSeconds = if (isForCurrentToday) maxOf(st.todayActiveSeconds, syncedDaySecs) else st.todayActiveSeconds,
                            todayPaidSeconds = if (isForCurrentToday) maxOf(st.todayPaidSeconds, syncedPaidSecs) else st.todayPaidSeconds,
                            myTotalActiveSeconds = nextTotal,
                            myDailyActiveSecondsMap = nextMap,
                            timeUsageTotalEarnedInr = maxOf(st.timeUsageTotalEarnedInr, wallets.second)
                        )
                    )
                )
            }

            // Also sync to `referrals/{uid}` if this user was referred, then evaluate Stage 2 bonus
            val refSnap = referralRef.get().await()
            if (refSnap.exists()) {
                val syncedTotalSecs = maxOf(_uiState.value.myTotalActiveSeconds, localTotalSecs, syncedDaySecs)
                referralRef.set(
                    mapOf(
                        "activeDates" to FieldValue.arrayUnion(dateKey),
                        "dailyActiveSeconds" to mapOf(dateKey to syncedDaySecs),
                        "totalActiveSeconds" to syncedTotalSecs,
                        "totalActiveMinutes" to (syncedTotalSecs / 60L).toInt(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                ).await()
                checkAndCreditStage2ReferralBonusIfEligible(uid)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Log.w("SamajViewModel", "Foreground active-time sync warning (pending kept for retry): ${t.message}")
        }
    }

    private suspend fun checkAndCreditStage2ReferralBonusIfEligible(uid: String) {
        val ctx = appContextRef ?: return
        val settings = _uiState.value.referralSettings
        if (!settings.isReferralEnabled) return
        val requiredDays = settings.requiredActiveDays.coerceAtLeast(1)
        val requiredMinutes = settings.requiredReferralActiveMinutes.coerceAtLeast(1)
        val bonusAmount = settings.stage2BonusReward

        try {
            val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
            val referralRef = db.collection("referrals").document(uid)
            val userRef = db.collection("users").document(uid)

            db.runTransaction { tx ->
                val refSnap = tx.get(referralRef)
                if (!refSnap.exists()) return@runTransaction false
                val referrerUid = refSnap.getString("referrerUid").orEmpty()
                if (referrerUid.isBlank() || referrerUid == uid) return@runTransaction false
                if (refSnap.getBoolean("isBlocked") == true) return@runTransaction false
                val alreadyBonusRewarded = refSnap.getBoolean("activeDaysRewarded") == true
                if (alreadyBonusRewarded) return@runTransaction false

                val dates = (refSnap.get("activeDates") as? List<*>)
                    ?.mapNotNull { it?.toString()?.takeIf { d -> d.isNotBlank() } }
                    ?.distinct()
                    .orEmpty()
                if (dates.size < requiredDays) return@runTransaction false

                // Stage 2 now requires BOTH requiredActiveDays AND requiredReferralActiveMinutes
                val totalActiveSecs = (refSnap.get("totalActiveSeconds") as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L
                val totalActiveMins = maxOf(
                    (refSnap.get("totalActiveMinutes") as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                    (totalActiveSecs / 60L).toInt()
                )
                if (totalActiveMins < requiredMinutes) return@runTransaction false

                val referrerRef = db.collection("users").document(referrerUid)
                val referrerSnap = tx.get(referrerRef)
                if (referrerSnap.getBoolean("referralBlocked") == true) return@runTransaction false
                val currentRefBalance = (referrerSnap.get("referralWalletBalance") as? Number)?.toDouble() ?: 0.0
                val currentRefEarned = (referrerSnap.get("referralTotalEarnedInr") as? Number)?.toDouble() ?: 0.0

                tx.update(
                    referralRef,
                    mapOf(
                        "activeDaysRewarded" to true,
                        "stage2AmountCredited" to bonusAmount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    userRef,
                    mapOf(
                        "activeDaysRewarded" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
                tx.set(
                    referrerRef,
                    mapOf(
                        "referralWalletBalance" to (currentRefBalance + bonusAmount),
                        "referralTotalEarnedInr" to (currentRefEarned + bonusAmount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
                true
            }.await()
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Log.w("SamajViewModel", "Stage 2 referral bonus warning: ${t.message}")
        }
    }

    fun submitReferralPayoutRequest(
        upiId: String,
        accountHolderName: String,
        amountInr: Double
    ) {
        val uid = activeSignedInUid()
        if (uid.isBlank()) {
            _uiState.update { it.copy(
                referral = it.referral.copy(
                    uiFlags = it.referral.uiFlags.copy(
                        referralErrorMessage = "निकासी के लिए पहले साइन-इन करें।"
                    )
                )
            ) }
            return
        }
        val stateNow = _uiState.value
        val minWithdraw = stateNow.referralSettings.minWithdrawalAmount.coerceAtLeast(1.0)
        val balance = stateNow.combinedEarningsWalletBalance
        val cleanUpi = upiId.trim()
        val cleanHolder = accountHolderName.trim()
        val requestedAmount = if (amountInr > 0.0) amountInr else balance

        if (balance < minWithdraw) {
            _uiState.update {
                it.copy(
                    referral = it.referral.copy(
                        uiFlags = it.referral.uiFlags.copy(
                            referralErrorMessage = "न्यूनतम निकासी सीमा ${formatWholeOrDecimalInr(minWithdraw)} है। अभी आपका कुल बैलेंस ${formatInrAmount(balance)} है।"
                        )
                    )
                )
            }
            return
        }
        if (requestedAmount < minWithdraw || requestedAmount > balance + 0.01) {
            _uiState.update {
                it.copy(
                    referral = it.referral.copy(
                        uiFlags = it.referral.uiFlags.copy(
                            referralErrorMessage = "कृपया ${formatWholeOrDecimalInr(minWithdraw)} से ${formatInrAmount(balance)} के बीच सही राशि दर्ज करें।"
                        )
                    )
                )
            }
            return
        }
        if (cleanUpi.length < 5 || !cleanUpi.contains("@")) {
            _uiState.update { it.copy(
                referral = it.referral.copy(
                    uiFlags = it.referral.uiFlags.copy(
                        referralErrorMessage = "कृपया सही UPI ID दर्ज करें (उदा. name@upi)।"
                    )
                )
            ) }
            return
        }
        if (cleanHolder.length < 2) {
            _uiState.update { it.copy(
                referral = it.referral.copy(
                    uiFlags = it.referral.uiFlags.copy(
                        referralErrorMessage = "कृपया खाताधारक का पूरा नाम दर्ज करें।"
                    )
                )
            ) }
            return
        }

        val ctx = appContextRef ?: return
        _uiState.update {
            it.copy(
                referral = it.referral.copy(
                    uiFlags = it.referral.uiFlags.copy(
                        isSubmittingReferralPayout = true,
                        referralErrorMessage = null,
                        referralStatusMessage = null
                    )
                )
            )
        }

        val refPortion = minOf(stateNow.referralWalletBalance, requestedAmount).coerceAtLeast(0.0)
        val timePortion = (requestedAmount - refPortion).coerceAtLeast(0.0)
        val nowMillis = System.currentTimeMillis()
        val reqId = "refpay_${uid.take(8)}_$nowMillis"
        val payload = hashMapOf<String, Any>(
            "id" to reqId,
            "userUid" to uid,
            "userName" to stateNow.currentUser.fullName.ifBlank { "समाज सदस्य" },
            "upiId" to cleanUpi.take(120),
            "accountHolderName" to cleanHolder.take(120),
            "amountInr" to requestedAmount,
            "referralPortionInr" to refPortion,
            "timeUsagePortionInr" to timePortion,
            "status" to "PENDING",
            "utrReferenceId" to "",
            "adminNote" to "",
            "requestedAtMillis" to nowMillis,
            "processedAtMillis" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                db.collection("referral_payout_requests")
                    .document(reqId)
                    .set(payload)
                    .await()

                _uiState.update {
                    it.copy(
                        referral = it.referral.copy(
                            uiFlags = it.referral.uiFlags.copy(
                                isSubmittingReferralPayout = false,
                                referralStatusMessage = "✅ ${formatInrAmount(requestedAmount)} का UPI निकासी अनुरोध जमा हो गया है!"
                            )
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Referral payout request failed: ${t.message}")
                _uiState.update {
                    it.copy(
                        referral = it.referral.copy(
                            uiFlags = it.referral.uiFlags.copy(
                                isSubmittingReferralPayout = false,
                                referralErrorMessage = "अनुरोध जमा करने में त्रुटि: ${t.message ?: "कृपया पुनः प्रयास करें।"}"
                            )
                        )
                    )
                }
            }
        }
    }

    // ========================================================================
    // SUPER ADMIN REFERRAL & EARN CONTROL & UPI PAYOUT MANAGEMENT
    // ========================================================================

    fun loadAdminReferralDashboard() {
        val ctx = appContextRef ?: return
        val db = runCatching { FirebaseSamajRepository.getFirestoreInstance(ctx) }.getOrNull() ?: return

        adminReferralsListener?.remove()
        adminReferralPayoutsListener?.remove()

        // Refresh referral settings once immediately
        runCatching {
            db.collection("admin_config")
                .document(ReferralConfig.ADMIN_REFERRAL_CONFIG_DOC_ID)
                .get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot == null || !snapshot.exists()) return@addOnSuccessListener
                    _uiState.update {
                        it.copy(
                            referral = it.referral.copy(
                                referralSettings = ReferralSettings(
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
                                termsAndConditionsText = snapshot.getString("termsAndConditionsText")
                                    ?.takeIf { it.isNotBlank() } ?: ReferralConfig.DEFAULT_TERMS_AND_CONDITIONS_TEXT,
                                updatedByUid = snapshot.getString("updatedByUid").orEmpty(),
                                updatedAtMillis = (snapshot.get("updatedAtMillis") as? Number)?.toLong() ?: 0L
                            )
                            )
                        )
                    }
                }
        }

        // Real-time all referrals list
        runCatching {
            adminReferralsListener = db.collection("referrals")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w("SamajViewModel", "Admin referrals listener warning: ${error.message}")
                        return@addSnapshotListener
                    }
                    val blockedSet = mutableSetOf<String>()
                    val list = snapshot?.documents.orEmpty().map { doc ->
                        val isBlocked = doc.getBoolean("isBlocked") == true
                        val refUid = doc.getString("referredUid") ?: doc.id
                        if (isBlocked && refUid.isNotBlank()) {
                            blockedSet.add(refUid)
                        }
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
                            referredUid = refUid,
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
                            isBlocked = isBlocked,
                            createdAtMillis = (doc.get("createdAtMillis") as? Number)?.toLong() ?: 0L
                        )
                    }.sortedByDescending { it.createdAtMillis }
                    _uiState.update { state ->
                        state.copy(
                            referral = state.referral.copy(
                                adminAllReferrals = list,
                                uiFlags = state.referral.uiFlags.copy(
                                    blockedReferralUids = state.blockedReferralUids + blockedSet
                                )
                            )
                        )
                    }
                }
        }.onFailure { t ->
            Log.w("SamajViewModel", "Failed to attach admin referrals listener: ${t.message}")
        }

        // Real-time referral UPI withdrawal requests
        runCatching {
            adminReferralPayoutsListener = db.collection("referral_payout_requests")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w("SamajViewModel", "Admin referral payouts listener warning: ${error.message}")
                        return@addSnapshotListener
                    }
                    val list = snapshot?.documents.orEmpty().map { doc ->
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
                    _uiState.update { it.copy(
                        referral = it.referral.copy(
                            adminReferralPayoutRequests = list
                        )
                    ) }
                }
        }.onFailure { t ->
            Log.w("SamajViewModel", "Failed to attach admin referral payouts listener: ${t.message}")
        }
    }

    fun saveAdminReferralSettings(
        isEnabled: Boolean,
        stage1RewardAmount: Double,
        requiredActiveDays: Int,
        requiredReferralActiveMinutes: Int = ReferralConfig.DEFAULT_REQUIRED_REFERRAL_ACTIVE_MINUTES,
        stage2BonusAmount: Double,
        timeEarningRatePerHour: Double = ReferralConfig.DEFAULT_TIME_EARNING_RATE_PER_HOUR_INR,
        maxPaidMinutesPerDay: Int = ReferralConfig.DEFAULT_MAX_PAID_MINUTES_PER_DAY,
        minWithdrawalAmount: Double,
        termsAndConditionsText: String = ReferralConfig.DEFAULT_TERMS_AND_CONDITIONS_TEXT
    ) {
        if (!_uiState.value.isCurrentUserVerifiedSuperAdmin && !_uiState.value.isAdminLoggedIn) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही रेफ़रल व टाइम कमाई सेटिंग्स बदल सकते हैं।")
            return
        }
        val ctx = appContextRef ?: return
        val adminUid = activeSignedInUid()
        val nowMillis = System.currentTimeMillis()
        val safeStage1 = stage1RewardAmount.coerceIn(0.0, 500.0)
        val safeDays = requiredActiveDays.coerceIn(1, 90)
        val safeReqMinutes = requiredReferralActiveMinutes.coerceIn(1, 10_000)
        val safeStage2 = stage2BonusAmount.coerceIn(0.0, 1_000.0)
        val safeHourlyRate = timeEarningRatePerHour.coerceIn(0.0, 200.0)
        val safeMaxPaidMins = maxPaidMinutesPerDay.coerceIn(1, 1_440)
        val safeMinWithdraw = minWithdrawalAmount.coerceIn(10.0, 10_000.0)
        val safeTerms = termsAndConditionsText.trim().take(2_500)
            .ifBlank { ReferralConfig.DEFAULT_TERMS_AND_CONDITIONS_TEXT }

        _uiState.update { it.copy(
            referral = it.referral.copy(
                uiFlags = it.referral.uiFlags.copy(
                    isSavingReferralSettings = true
                )
            )
        ) }

        val payload = hashMapOf<String, Any>(
            "isReferralEnabled" to isEnabled,
            "stage1RewardAmount" to safeStage1,
            "stage1ProfileReward" to safeStage1,
            "requiredActiveDays" to safeDays,
            "requiredReferralActiveMinutes" to safeReqMinutes,
            "stage2BonusAmount" to safeStage2,
            "stage2BonusReward" to safeStage2,
            "timeEarningRatePerHour" to safeHourlyRate,
            "maxPaidMinutesPerDay" to safeMaxPaidMins,
            "minWithdrawalAmount" to safeMinWithdraw,
            "termsAndConditionsText" to safeTerms,
            "updatedByUid" to adminUid,
            "updatedAtMillis" to nowMillis,
            "updatedAt" to FieldValue.serverTimestamp()
        )

        val nextSettings = ReferralSettings(
            isReferralEnabled = isEnabled,
            stage1RewardAmount = safeStage1,
            stage2BonusAmount = safeStage2,
            requiredActiveDays = safeDays,
            requiredReferralActiveMinutes = safeReqMinutes,
            timeEarningRatePerHour = safeHourlyRate,
            maxPaidMinutesPerDay = safeMaxPaidMins,
            minWithdrawalAmount = safeMinWithdraw,
            termsAndConditionsText = safeTerms,
            updatedByUid = adminUid,
            updatedAtMillis = nowMillis
        )
        val bannerText = "✅ रेफ़र व टाइम कमाई सेटिंग सेव हुई: ${if (isEnabled) "ON" else "OFF"} • स्टेज1: ${formatWholeOrDecimalInr(safeStage1)} • $safeDays दिन / $safeReqMinutes मिनट • बोनस: ${formatWholeOrDecimalInr(safeStage2)} • टाइम रेट: ${formatInrAmount(safeHourlyRate)}/घंटा ($safeMaxPaidMins मि./दिन)"

        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                db.collection("admin_config")
                    .document(ReferralConfig.ADMIN_REFERRAL_CONFIG_DOC_ID)
                    .set(payload, SetOptions.merge())
                    .await()

                _uiState.update { state ->
                    state.copy(
                        referral = state.referral.copy(
                            referralSettings = nextSettings,
                            uiFlags = state.referral.uiFlags.copy(
                                isSavingReferralSettings = false
                            )
                        ),
                        statusBannerMessage = bannerText
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Save referral settings failed: ${t.message}")
                _uiState.update {
                    it.copy(
                        referral = it.referral.copy(
                            uiFlags = it.referral.uiFlags.copy(
                                isSavingReferralSettings = false
                            )
                        ),
                        statusBannerMessage = "❌ रेफ़रल व टाइम सेटिंग सेव नहीं हुई: ${t.message}"
                    )
                }
            }
        }
    }

    fun toggleReferralUserBlocked(
        targetUid: String,
        displayName: String,
        block: Boolean
    ) {
        if (!_uiState.value.isCurrentUserVerifiedSuperAdmin && !_uiState.value.isAdminLoggedIn) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही किसी सदस्य को रेफ़रल पुरस्कार से ब्लॉक कर सकते हैं।")
            return
        }
        val cleanUid = targetUid.trim()
        if (cleanUid.isBlank()) return
        val ctx = appContextRef ?: return
        val adminUid = activeSignedInUid()
        val nowMillis = System.currentTimeMillis()

        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                val batch = db.batch()
                batch.set(
                    db.collection("users").document(cleanUid),
                    mapOf(
                        "referralBlocked" to block,
                        "referralBlockedByUid" to adminUid,
                        "referralBlockedAtMillis" to nowMillis,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
                batch.set(
                    db.collection("referrals").document(cleanUid),
                    mapOf(
                        "isBlocked" to block,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
                batch.commit().await()

                _uiState.update { state ->
                    val nextBlocked = if (block) {
                        state.blockedReferralUids + cleanUid
                    } else {
                        state.blockedReferralUids - cleanUid
                    }
                    state.copy(
                        referral = state.referral.copy(
                            adminAllReferrals = state.adminAllReferrals.map { rec ->
                            if (rec.referredUid == cleanUid) rec.copy(isBlocked = block) else rec
                        },
                            uiFlags = state.referral.uiFlags.copy(
                                blockedReferralUids = nextBlocked
                            )
                        ),
                        statusBannerMessage = if (block) {
                    "⛔ ${displayName.ifBlank { cleanUid }} को रेफ़रल पुरस्कारों से ब्लॉक कर दिया गया।"
                } else {
                    "✅ ${displayName.ifBlank { cleanUid }} को रेफ़रल पुरस्कारों के लिए पुनः अनब्लॉक किया गया।"
                }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Toggle referral blocked failed: ${t.message}")
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "❌ ब्लॉक स्थिति बदलने में त्रुटि: ${t.message}"
                    )
                }
            }
        }
    }

    fun markReferralPayoutPaid(request: ReferralPayoutRequest, utrReferenceId: String) {
        if (!_uiState.value.isCurrentUserVerifiedSuperAdmin && !_uiState.value.isAdminLoggedIn) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही रेफ़रल पेआउट पूर्ण कर सकते हैं।")
            return
        }
        val cleanUtr = utrReferenceId.trim()
        if (cleanUtr.length < 4) {
            _uiState.update { it.copy(
                statusBannerMessage = "⚠️ कृपया सही UTR / Transaction ID दर्ज करें।"
            ) }
            return
        }
        val ctx = appContextRef ?: return
        val adminUid = activeSignedInUid()
        val nowMillis = System.currentTimeMillis()

        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                val userRef = db.collection("users").document(request.userUid)
                val payoutRef = db.collection("referral_payout_requests").document(request.id)

                db.runTransaction { tx ->
                    val payoutSnap = tx.get(payoutRef)
                    val currentStatus = payoutSnap.getString("status") ?: "PENDING"
                    if (currentStatus.equals("PAID", ignoreCase = true)) {
                        return@runTransaction
                    }
                    val userSnap = tx.get(userRef)
                    val currentRefBalance = (userSnap.get("referralWalletBalance") as? Number)?.toDouble() ?: 0.0
                    val currentTimeBalance = (userSnap.get("timeUsageWalletBalance") as? Number)?.toDouble() ?: 0.0
                    val currentWithdrawn = (userSnap.get("referralTotalWithdrawnInr") as? Number)?.toDouble() ?: 0.0
                    val refDeduct = minOf(currentRefBalance, request.amountInr).coerceAtLeast(0.0)
                    val remainingToDeduct = (request.amountInr - refDeduct).coerceAtLeast(0.0)
                    val timeDeduct = minOf(currentTimeBalance, remainingToDeduct).coerceAtLeast(0.0)
                    val nextRefBalance = (currentRefBalance - refDeduct).coerceAtLeast(0.0)
                    val nextTimeBalance = (currentTimeBalance - timeDeduct).coerceAtLeast(0.0)
                    val nextWithdrawn = currentWithdrawn + request.amountInr

                    tx.update(
                        payoutRef,
                        mapOf(
                            "status" to "PAID",
                            "utrReferenceId" to cleanUtr.take(80),
                            "processedByUid" to adminUid,
                            "processedAtMillis" to nowMillis,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        userRef,
                        mapOf(
                            "referralWalletBalance" to nextRefBalance,
                            "timeUsageWalletBalance" to nextTimeBalance,
                            "referralTotalWithdrawnInr" to nextWithdrawn,
                            "updatedAt" to FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                    )
                }.await()

                _uiState.update {
                    it.copy(
                        statusBannerMessage = "✅ ${request.userName.ifBlank { "सदस्य" }} को ${formatInrAmount(request.amountInr)} का रेफ़रल भुगतान पूर्ण (UTR: $cleanUtr) व वॉलेट से कटौती हो गई!"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Mark referral payout paid failed: ${t.message}")
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "❌ रेफ़रल पेआउट अपडेट करने में त्रुटि: ${t.message}"
                    )
                }
            }
        }
    }

    fun rejectReferralPayout(request: ReferralPayoutRequest, note: String = "") {
        if (!_uiState.value.isCurrentUserVerifiedSuperAdmin && !_uiState.value.isAdminLoggedIn) {
            rejectUnauthorizedAction("⛔ केवल सुपर एडमिन ही रेफ़रल पेआउट अस्वीकृत कर सकते हैं।")
            return
        }
        val ctx = appContextRef ?: return
        val adminUid = activeSignedInUid()
        val nowMillis = System.currentTimeMillis()
        viewModelScope.launch {
            try {
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                db.collection("referral_payout_requests")
                    .document(request.id)
                    .update(
                        mapOf(
                            "status" to "REJECTED",
                            "adminNote" to note.trim().take(300),
                            "processedByUid" to adminUid,
                            "processedAtMillis" to nowMillis,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    .await()
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "⚠️ ${request.userName.ifBlank { "सदस्य" }} का ${formatInrAmount(request.amountInr)} रेफ़रल निकासी अनुरोध अस्वीकृत किया गया।"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "Reject referral payout failed: ${t.message}")
                _uiState.update {
                    it.copy(
                        statusBannerMessage = "❌ रेफ़रल पेआउट अस्वीकृत करने में त्रुटि: ${t.message}"
                    )
                }
            }
        }
    }

    fun logAnalyticsEvent(name: String, params: Map<String, String> = emptyMap()) {
        runCatching {
            val cleanName = name.trim().take(40)
            if (cleanName.isBlank()) return
            val ctx = appContextRef
                ?: runCatching { FirebaseApp.getInstance().applicationContext }.getOrNull()
                ?: return
            val bundle = Bundle().apply {
                params.forEach { (key, value) ->
                    val cleanKey = key.trim().take(40)
                    if (cleanKey.isNotBlank()) {
                        putString(cleanKey, value.take(100))
                    }
                }
            }
            FirebaseAnalytics.getInstance(ctx).logEvent(cleanName, bundle)
        }
    }

    fun recordAdImpressionAnalytics(adType: String, source: String = "app") {
        logAnalyticsEvent(
            name = "ad_impression_recorded",
            params = mapOf(
                "ad_type" to adType.trim().lowercase().ifBlank { "unknown" },
                "source" to source.trim().take(40).ifBlank { "app" }
            )
        )
    }

    // ========================================================================
    // OFFICIAL APP DASHBOARD (@oadrajputsamajapp) — ANONYMOUS BLUE TICK PAGE
    // ========================================================================
    private fun bindOfficialAppBridge() {
        OfficialAppLiveBridge.onOpenOfficialPublicPage = {
            openOfficialAppPublicPage()
        }
        OfficialAppLiveBridge.onCloseOfficialPublicPage = {
            closeOfficialAppPublicPage()
        }
        OfficialAppLiveBridge.onRecordOfficialView = { targetType, targetId ->
            recordOfficialAnnouncementView(targetType, targetId)
        }
        viewModelScope.launch {
            _uiState
                .map { state ->
                    val postsMeta = state.officialMetaByPostId
                    val reelsMeta = state.officialMetaByReelId
                    val officialPostsCount = maxOf(
                        postsMeta.size,
                        state.posts.count { OfficialAppHelper.isOfficialPost(it, postsMeta) }
                    )
                    val officialReelsCount = maxOf(
                        reelsMeta.size,
                        state.reels.count { OfficialAppHelper.isOfficialReel(it, reelsMeta) }
                    )
                    val computedTotalViews = (postsMeta.values.sumOf { it.viewsCount } +
                        reelsMeta.values.sumOf { it.viewsCount }).coerceAtLeast(state.officialAppProfile.totalViews)
                    val computedReach = maxOf(
                        state.officialAppProfile.totalReach,
                        computedTotalViews + (state.allMembers.size.toLong() * (officialPostsCount + officialReelsCount).coerceAtLeast(1))
                    )
                    OfficialAppBridgeState(
                        profile = state.officialAppProfile.copy(
                            displayName = OFFICIAL_APP_DISPLAY_NAME,
                            username = OFFICIAL_APP_USERNAME,
                            isBlueTickVerified = true,
                            totalViews = computedTotalViews,
                            totalReach = computedReach,
                            followersCount = maxOf(state.officialAppProfile.followersCount, state.allMembers.size.toLong()),
                            publishedPostsCount = officialPostsCount,
                            publishedReelsCount = officialReelsCount
                        ),
                        officialMetaByPostId = postsMeta,
                        officialMetaByReelId = reelsMeta,
                        officialNotifications = state.officialNotifications,
                        isShowingPublicPage = state.isShowingOfficialAppPublicPage,
                        allPosts = state.posts,
                        allReels = state.reels
                    )
                }
                .distinctUntilChanged()
                .collect { bridgeState ->
                    OfficialAppLiveBridge.publishState(bridgeState)
                }
        }
    }

    fun refreshOfficialAppDashboard() {
        val uid = activeSignedInUid()
        if (uid.isBlank()) {
            _uiState.update { state ->
                state.copy(
                    adminControl = state.adminControl.copy(
                        isLoadingOfficialAppDashboard = false,
                        officialAppDashboardLoadError = "कृपया पहले लॉगिन सत्र सत्यापित करें।"
                    )
                )
            }
            return
        }
        attachOfficialAppListeners(uid)
    }

    private fun officialAppDb(): com.google.firebase.firestore.FirebaseFirestore {
        val ctx = appContextRef
        return if (ctx != null) {
            FirebaseSamajRepository.getFirestoreInstance(ctx)
        } else {
            Firebase.firestore
        }
    }

    private fun attachOfficialAppListeners(uid: String) {
        if (uid.isBlank()) return
        val db = runCatching { officialAppDb() }.getOrElse { err ->
            _uiState.update { state ->
                state.copy(
                    adminControl = state.adminControl.copy(
                        isLoadingOfficialAppDashboard = false,
                        officialAppDashboardLoadError = "डेटाबेस प्रारंभ नहीं हुआ: ${err.localizedMessage ?: "पुनः प्रयास करें"}"
                    )
                )
            }
            return
        }

        _uiState.update { state ->
            state.copy(
                adminControl = state.adminControl.copy(
                    isLoadingOfficialAppDashboard = true,
                    officialAppDashboardLoadError = null
                )
            )
        }

        // 1. Official App Public Profile (admin_config/official_app_profile)
        officialProfileListener?.remove()
        officialProfileListener = db.collection("admin_config")
            .document(OFFICIAL_APP_DOC_ID)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.w("SamajViewModel", "official_app_profile listener warning: ${err.message}")
                    _uiState.update { state ->
                        state.copy(
                            adminControl = state.adminControl.copy(
                                isLoadingOfficialAppDashboard = false,
                                officialAppDashboardLoadError = err.localizedMessage ?: "प्रोफ़ाइल लोड नहीं हो सकी।"
                            )
                        )
                    }
                    return@addSnapshotListener
                }
                if (snap == null || !snap.exists()) {
                    _uiState.update { state ->
                        state.copy(
                            adminControl = state.adminControl.copy(
                                isLoadingOfficialAppDashboard = false,
                                officialAppDashboardLoadError = null
                            )
                        )
                    }
                    if (isVerifiedSuperAdminSession()) {
                        val defaultMap = hashMapOf<String, Any>(
                            "displayName" to OFFICIAL_APP_DISPLAY_NAME,
                            "username" to OFFICIAL_APP_USERNAME,
                            "logoUrl" to "",
                            "bioHindi" to OfficialAppProfileConfig().bioHindi,
                            "isBlueTickVerified" to true,
                            "totalReach" to 0L,
                            "totalViews" to 0L,
                            "followersCount" to _uiState.value.allMembers.size.toLong(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        runCatching {
                            db.collection("admin_config").document(OFFICIAL_APP_DOC_ID)
                                .set(defaultMap)
                                .addOnFailureListener { writeErr ->
                                    Log.w("SamajViewModel", "official_app_profile seed skipped: ${writeErr.message}")
                                }
                        }
                    }
                    return@addSnapshotListener
                }
                runCatching {
                    val updatedAtMs = runCatching { snap.getTimestamp("updatedAt")?.toDate()?.time }.getOrNull()
                        ?: (snap.get("updatedAtMillis") as? Number)?.toLong()
                        ?: 0L
                    val rawLogoUrl = (snap.get("logoUrl") as? String).orEmpty().trim()
                    val rawBioHindi = (snap.get("bioHindi") as? String)?.trim()?.takeIf { it.isNotBlank() }
                        ?: OfficialAppProfileConfig().bioHindi
                    val parsedProfile = OfficialAppProfileConfig(
                        displayName = OFFICIAL_APP_DISPLAY_NAME,
                        username = OFFICIAL_APP_USERNAME,
                        logoUrl = rawLogoUrl,
                        bioHindi = rawBioHindi,
                        isBlueTickVerified = true,
                        totalReach = (snap.get("totalReach") as? Number)?.toLong() ?: 0L,
                        totalViews = (snap.get("totalViews") as? Number)?.toLong() ?: 0L,
                        followersCount = (snap.get("followersCount") as? Number)?.toLong() ?: 0L,
                        updatedAtMillis = updatedAtMs
                    )
                    _uiState.update { state ->
                        state.copy(
                            adminControl = state.adminControl.copy(
                                officialAppProfile = parsedProfile,
                                isLoadingOfficialAppDashboard = false,
                                officialAppDashboardLoadError = null
                            )
                        )
                    }
                }.onFailure { parseErr ->
                    Log.w("SamajViewModel", "official_app_profile parse fallback: ${parseErr.message}")
                    _uiState.update { state ->
                        state.copy(
                            adminControl = state.adminControl.copy(
                                isLoadingOfficialAppDashboard = false,
                                officialAppDashboardLoadError = null
                            )
                        )
                    }
                }
            }

        // 2. Official Posts Metadata Listener (isOfficialAnnouncement == true)
        officialPostsMetaListener?.remove()
        officialPostsMetaListener = db.collection("posts")
            .whereEqualTo("isOfficialAnnouncement", true)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.w("SamajViewModel", "official posts meta listener warning: ${err.message}")
                    return@addSnapshotListener
                }
                val nextMeta = mutableMapOf<String, OfficialAnnouncementMeta>()
                snap?.documents?.forEach { doc ->
                    runCatching {
                        val createdMs = runCatching { doc.getTimestamp("createdAt")?.toDate()?.time }.getOrNull() ?: 0L
                        val commentsList = doc.get("comments") as? List<*>
                        nextMeta[doc.id] = OfficialAnnouncementMeta(
                            targetId = doc.id,
                            mediaType = "POST",
                            isOfficialAnnouncement = true,
                            isPinnedTop = (doc.get("isPinnedTop") as? Boolean) ?: false,
                            isBlueTickVerified = true,
                            authorName = OFFICIAL_APP_DISPLAY_NAME,
                            authorUsername = OFFICIAL_APP_USERNAME,
                            title = (doc.get("bannerTitleHindi") as? String).orEmpty(),
                            caption = (doc.get("captionHindi") as? String).orEmpty(),
                            mediaUrl = (doc.get("mediaUrl") as? String).orEmpty(),
                            viewsCount = (doc.get("viewsCount") as? Number)?.toLong() ?: 0L,
                            likesCount = (doc.get("likesCount") as? Number)?.toLong() ?: 0L,
                            commentsCount = commentsList?.size ?: 0,
                            createdAtMillis = createdMs
                        )
                    }
                }
                _uiState.update { state ->
                    val reSortedPosts = OfficialAppHelper.sortPostsWithPinnedFirst(
                        posts = state.posts,
                        metaById = nextMeta
                    )
                    state.copy(
                        feedContent = state.feedContent.copy(
                            posts = reSortedPosts,
                            officialMetaByPostId = nextMeta
                        )
                    )
                }
            }

        // 3. Official Reels Metadata Listener (isOfficialAnnouncement == true)
        officialReelsMetaListener?.remove()
        officialReelsMetaListener = db.collection("reels")
            .whereEqualTo("isOfficialAnnouncement", true)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.w("SamajViewModel", "official reels meta listener warning: ${err.message}")
                    return@addSnapshotListener
                }
                val nextMeta = mutableMapOf<String, OfficialAnnouncementMeta>()
                snap?.documents?.forEach { doc ->
                    runCatching {
                        val createdMs = runCatching { doc.getTimestamp("createdAt")?.toDate()?.time }.getOrNull() ?: 0L
                        val commentsList = doc.get("comments") as? List<*>
                        nextMeta[doc.id] = OfficialAnnouncementMeta(
                            targetId = doc.id,
                            mediaType = "REEL",
                            isOfficialAnnouncement = true,
                            isPinnedTop = (doc.get("isPinnedTop") as? Boolean) ?: false,
                            isBlueTickVerified = true,
                            authorName = OFFICIAL_APP_DISPLAY_NAME,
                            authorUsername = OFFICIAL_APP_USERNAME,
                            title = (doc.get("reelTitleHindi") as? String).orEmpty(),
                            caption = (doc.get("captionHindi") as? String).orEmpty(),
                            mediaUrl = (doc.get("mediaUrl") as? String).orEmpty(),
                            viewsCount = (doc.get("viewsCount") as? Number)?.toLong() ?: 0L,
                            likesCount = (doc.get("likesCount") as? Number)?.toLong() ?: 0L,
                            commentsCount = commentsList?.size ?: 0,
                            createdAtMillis = createdMs
                        )
                    }
                }
                _uiState.update { state ->
                    val reSortedReels = OfficialAppHelper.sortReelsWithPinnedFirst(
                        reels = state.reels,
                        metaById = nextMeta
                    )
                    state.copy(
                        feedContent = state.feedContent.copy(
                            reels = reSortedReels,
                            officialMetaByReelId = nextMeta
                        )
                    )
                }
            }

        // 4. Instant Community-Wide Official Notifications Listener
        officialNotificationsListener?.remove()
        officialNotificationsListener = db.collection("official_notifications")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(40)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.w("SamajViewModel", "official_notifications listener warning: ${err.message}")
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    runCatching {
                        val createdMs = runCatching { doc.getTimestamp("createdAt")?.toDate()?.time }.getOrNull() ?: 0L
                        OfficialAnnouncementNotification(
                            id = doc.id,
                            targetId = (doc.get("targetId") as? String).orEmpty(),
                            mediaType = (doc.get("mediaType") as? String).orEmpty().ifBlank { "POST" },
                            title = (doc.get("title") as? String).orEmpty(),
                            message = (doc.get("message") as? String).orEmpty(),
                            authorName = OFFICIAL_APP_DISPLAY_NAME,
                            authorUsername = OFFICIAL_APP_USERNAME,
                            isBlueTickVerified = true,
                            isPinnedTop = (doc.get("isPinnedTop") as? Boolean) ?: true,
                            createdAtMillis = createdMs
                        )
                    }.getOrNull()
                }.orEmpty()

                val ctx = appContextRef
                if (!hasInitializedOfficialNotifs) {
                    knownOfficialNotifIds.clear()
                    knownOfficialNotifIds.addAll(list.map { it.id })
                    hasInitializedOfficialNotifs = true
                } else {
                    val fresh = list.filter { it.id.isNotBlank() && it.id !in knownOfficialNotifIds }
                    fresh.forEach { notif ->
                        knownOfficialNotifIds.add(notif.id)
                        if (ctx != null && notif.targetId.isNotBlank()) {
                            runCatching {
                                SamajNotificationHelper.showOfficialAnnouncementNotification(
                                    context = ctx,
                                    targetId = notif.targetId,
                                    mediaType = notif.mediaType,
                                    title = notif.title,
                                    body = notif.message
                                )
                            }
                        }
                    }
                }

                _uiState.update { state ->
                    state.copy(
                        adminControl = state.adminControl.copy(
                            officialNotifications = list
                        )
                    )
                }
            }
    }

    fun openOfficialAppPublicPage() {
        _uiState.update { state ->
            state.copy(
                adminControl = state.adminControl.copy(
                    isShowingOfficialAppPublicPage = true
                )
            )
        }
    }

    fun closeOfficialAppPublicPage() {
        _uiState.update { state ->
            state.copy(
                adminControl = state.adminControl.copy(
                    isShowingOfficialAppPublicPage = false
                )
            )
        }
    }

    fun clearOfficialAnnouncementMessages() {
        _uiState.update { state ->
            state.copy(
                adminControl = state.adminControl.copy(
                    officialAnnouncementStatusMessage = null,
                    officialAnnouncementErrorMessage = null,
                    officialAppDashboardLoadError = null
                )
            )
        }
    }

    private fun recordOfficialAnnouncementView(targetType: String, targetId: String) {
        if (targetId.isBlank()) return
        val col = if (targetType.equals("REEL", ignoreCase = true)) "reels" else "posts"
        runCatching {
            officialAppDb().collection(col)
                .document(targetId)
                .update("viewsCount", FieldValue.increment(1L))
                .addOnFailureListener { err ->
                    Log.w("SamajViewModel", "recordOfficialAnnouncementView skipped: ${err.message}")
                }
        }
    }

    fun saveOfficialAppProfile(bioHindi: String, logoUrl: String) {
        if (!requireSuperAdminSession()) return
        val cleanBio = bioHindi.trim().ifBlank { OfficialAppProfileConfig().bioHindi }
        val cleanLogo = logoUrl.trim()
        viewModelScope.launch {
            runCatching {
                val payload = hashMapOf<String, Any>(
                    "displayName" to OFFICIAL_APP_DISPLAY_NAME,
                    "username" to OFFICIAL_APP_USERNAME,
                    "bioHindi" to cleanBio,
                    "logoUrl" to cleanLogo,
                    "isBlueTickVerified" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                officialAppDb().collection("admin_config")
                    .document(OFFICIAL_APP_DOC_ID)
                    .set(payload, com.google.firebase.firestore.SetOptions.merge())
                    .await()
            }.onSuccess {
                _uiState.update { state ->
                    state.copy(
                        adminControl = state.adminControl.copy(
                            officialAppProfile = state.officialAppProfile.copy(
                                bioHindi = cleanBio,
                                logoUrl = cleanLogo
                            ),
                            officialAnnouncementStatusMessage = "✅ ऑफ़िशियल ऐप पेज प्रोफ़ाइल सहेजी गई!",
                            officialAnnouncementErrorMessage = null
                        ),
                        statusBannerMessage = "✅ ऑफ़िशियल ऐप प्रोफ़ाइल (@oadrajputsamajapp) अपडेट हो गई!"
                    )
                }
                // प्रोफ़ाइल सहेजने के बाद डैशबोर्ड और पब्लिक कार्ड तुरंत रिफ्रेश करें
                refreshOfficialAppDashboard()
            }.onFailure { err ->
                _uiState.update { state ->
                    state.copy(
                        adminControl = state.adminControl.copy(
                            officialAnnouncementErrorMessage = "प्रोफ़ाइल सहेजने में त्रुटि: ${err.localizedMessage ?: "पुनः प्रयास करें"}"
                        )
                    )
                }
            }
        }
    }

    fun publishOfficialPhotoAnnouncement(
        title: String,
        subtitle: String,
        caption: String,
        visualThemeId: Int = 0,
        useMaaJasmaPhoto: Boolean = false,
        mediaUri: String? = null,
        isPinnedTop: Boolean = true
    ) {
        if (!requireSuperAdminSession()) return
        val uid = activeSignedInUid()
        if (uid.isBlank()) {
            rejectUnauthorizedAction("सुपर एडमिन सत्र सक्रिय नहीं है।")
            return
        }
        val cleanTitle = title.trim().ifBlank { "ओड राजपूत समाज ऐप — महत्वपूर्ण सूचना" }
        val cleanSubtitle = subtitle.trim().ifBlank { "$OFFICIAL_APP_USERNAME • आधिकारिक घोषणा" }
        val cleanCaption = caption.trim().ifBlank { cleanTitle }
        val postId = "official_post_${System.currentTimeMillis()}"
        val cleanLocalMedia = mediaUri?.trim().orEmpty()

        _uiState.update { state ->
            state.copy(
                adminControl = state.adminControl.copy(
                    isPublishingOfficialAnnouncement = true,
                    officialAnnouncementErrorMessage = null,
                    officialAnnouncementStatusMessage = "📤 ऑफ़िशियल फ़ोटो घोषणा प्रकाशित हो रही है..."
                )
            )
        }

        viewModelScope.launch {
            try {
                var finalMediaUrl = cleanLocalMedia
                var finalMediaType = if (cleanLocalMedia.isBlank()) "TEXT" else "IMAGE"
                val repo = firebaseRepo
                if (repo != null && (cleanLocalMedia.startsWith("content://") || cleanLocalMedia.startsWith("file://"))) {
                    val uri = runCatching { android.net.Uri.parse(cleanLocalMedia) }.getOrNull()
                    if (uri != null) {
                        repo.uploadSocialMedia(uri, "posts_media", uid)
                            .onSuccess { (uploadedUrl, detectedType) ->
                                finalMediaUrl = uploadedUrl
                                finalMediaType = detectedType
                            }
                            .onFailure { throw it }
                    }
                }

                val db = officialAppDb()
                val designationMarker = if (isPinnedTop) OFFICIAL_APP_DESIGNATION_PINNED else OFFICIAL_APP_DESIGNATION_UNPINNED
                val postData = hashMapOf<String, Any>(
                    "ownerUid" to uid, // Firestore ownership compliance only — never displayed publicly!
                    "visibility" to "PUBLIC",
                    "authorName" to OFFICIAL_APP_DISPLAY_NAME,
                    "authorUsername" to OFFICIAL_APP_USERNAME,
                    "authorLocation" to OFFICIAL_APP_USERNAME,
                    "authorDesignation" to designationMarker,
                    "categoryTag" to OFFICIAL_APP_CATEGORY_TAG,
                    "isOfficialAnnouncement" to true,
                    "isPinnedTop" to isPinnedTop,
                    "isBlueTickVerified" to true,
                    "bannerTitleHindi" to cleanTitle,
                    "bannerSubtitleHindi" to cleanSubtitle,
                    "captionHindi" to cleanCaption,
                    "mediaUrl" to finalMediaUrl,
                    "mediaType" to finalMediaType,
                    "visualThemeId" to visualThemeId,
                    "useMaaJasmaPhoto" to useMaaJasmaPhoto,
                    "likesCount" to 0,
                    "likedByUids" to emptyList<String>(),
                    "sharesCount" to 0,
                    "viewsCount" to 0,
                    "comments" to emptyList<Map<String, Any>>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                db.collection("posts").document(postId).set(postData).await()

                val notifId = "off_notif_${System.currentTimeMillis()}"
                val notifPayload = hashMapOf<String, Any>(
                    "targetId" to postId,
                    "mediaType" to "POST",
                    "title" to cleanTitle,
                    "message" to cleanCaption.take(240),
                    "authorName" to OFFICIAL_APP_DISPLAY_NAME,
                    "authorUsername" to OFFICIAL_APP_USERNAME,
                    "isBlueTickVerified" to true,
                    "isPinnedTop" to isPinnedTop,
                    "topic" to SamajNotificationHelper.TOPIC_ALL_SAMAJ_MEMBERS,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                db.collection("official_notifications").document(notifId).set(notifPayload).await()

                val newMeta = OfficialAnnouncementMeta(
                    targetId = postId,
                    mediaType = "POST",
                    isOfficialAnnouncement = true,
                    isPinnedTop = isPinnedTop,
                    isBlueTickVerified = true,
                    authorName = OFFICIAL_APP_DISPLAY_NAME,
                    authorUsername = OFFICIAL_APP_USERNAME,
                    title = cleanTitle,
                    caption = cleanCaption,
                    mediaUrl = finalMediaUrl,
                    createdAtMillis = System.currentTimeMillis()
                )
                _uiState.update { state ->
                    val nextMetaMap = state.officialMetaByPostId + (postId to newMeta)
                    state.copy(
                        adminControl = state.adminControl.copy(
                            isPublishingOfficialAnnouncement = false,
                            officialAnnouncementStatusMessage = "✅ ऑफ़िशियल फ़ोटो घोषणा सफलतापूर्वक प्रकाशित हुई और सभी सदस्यों को सूचना भेजी गई!",
                            officialAnnouncementErrorMessage = null
                        ),
                        feedContent = state.feedContent.copy(
                            officialMetaByPostId = nextMetaMap,
                            posts = OfficialAppHelper.sortPostsWithPinnedFirst(state.posts, nextMetaMap)
                        ),
                        statusBannerMessage = "✓ @oadrajputsamajapp की नई फ़ोटो घोषणा लाइव हुई!"
                    )
                }
                logAnalyticsEvent(
                    name = "official_announcement_published",
                    params = mapOf("type" to "photo", "pinned" to isPinnedTop.toString())
                )
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.e("SamajViewModel", "publishOfficialPhotoAnnouncement error: ${t.message}", t)
                _uiState.update { state ->
                    state.copy(
                        adminControl = state.adminControl.copy(
                            isPublishingOfficialAnnouncement = false,
                            officialAnnouncementErrorMessage = "घोषणा प्रकाशित नहीं हो सकी: ${t.localizedMessage ?: "नेटवर्क जाँचें"}"
                        )
                    )
                }
            }
        }
    }

    fun publishOfficialReelAnnouncement(
        title: String,
        caption: String,
        audioTrack: String = "",
        visualThemeId: Int = 0,
        useMaaJasmaPhoto: Boolean = false,
        mediaUri: String? = null,
        isPinnedTop: Boolean = true
    ) {
        if (!requireSuperAdminSession()) return
        val uid = activeSignedInUid()
        if (uid.isBlank()) {
            rejectUnauthorizedAction("सुपर एडमिन सत्र सक्रिय नहीं है।")
            return
        }
        val cleanTitle = title.trim().ifBlank { "ओड राजपूत समाज ऐप — ऑफ़िशियल वीडियो रील" }
        val cleanCaption = caption.trim().ifBlank { cleanTitle }
        val cleanAudio = audioTrack.trim().ifBlank { "ओड राजपूत समाज ऐप • ऑफ़िशियल" }
        val cleanLocalMedia = mediaUri?.trim().orEmpty()
        val appCtx = appContextRef
        val officialMediaKey = pendingLocalVideoFile?.takeIf { it.exists() && it.length() > 0L }?.let {
            runCatching { it.canonicalPath }.getOrDefault(it.absolutePath)
        } ?: cleanLocalMedia
        val reelId = resolveOrCreatePendingReelId(
            context = appCtx,
            uid = uid,
            mediaKey = officialMediaKey,
            isOfficial = true
        )

        if (!com.example.data.ReelUploadQueueManager.tryAcquireUploadLock(reelId)) {
            Log.i("SamajViewModel", "Skipping duplicate official reel upload for uploadId=$reelId")
            return
        }
        appCtx?.let { ctx ->
            com.example.data.ReelUploadQueueManager.cancelBackgroundWork(ctx, reelId)
        }

        _uiState.update { state ->
            state.copy(
                adminControl = state.adminControl.copy(
                    isPublishingOfficialAnnouncement = true,
                    officialAnnouncementErrorMessage = null,
                    officialAnnouncementStatusMessage = "📤 ऑफ़िशियल रील अपलोड हो रही है..."
                ),
                adMobMedia = state.adMobMedia.copy(
                    isUploadingReel = true,
                    reelUploadProgress = 0.05f,
                    reelUploadError = null,
                    reelUploadStatusLabel = "ऑफ़िशियल वीडियो रील अपलोड हो रही है..."
                )
            )
        }

        viewModelScope.launch {
            var localVideoFileToDeleteOnSuccess: java.io.File? = null
            var lastOfficialStoragePath = ""
            var lastOfficialStorageBucket = com.example.data.ReelUploadQueueManager.EXPECTED_STORAGE_BUCKET
            try {
                var finalMediaUrl = cleanLocalMedia
                var finalMediaType = when {
                    cleanLocalMedia.isBlank() -> "TEXT"
                    com.example.ui.components.isVideoMediaUrl(cleanLocalMedia, null, appCtx) -> "VIDEO"
                    else -> "IMAGE"
                }

                if (cleanLocalMedia.startsWith("content://") || cleanLocalMedia.startsWith("file://")) {
                    val localUri = runCatching { android.net.Uri.parse(cleanLocalMedia) }.getOrNull()
                    if (finalMediaType == "VIDEO") {
                        val ext = when {
                            cleanLocalMedia.endsWith(".webm", true) -> "webm"
                            cleanLocalMedia.endsWith(".mov", true) -> "mov"
                            cleanLocalMedia.endsWith(".3gp", true) -> "3gp"
                            else -> "mp4"
                        }
                        val videoMime = when (ext) {
                            "webm" -> "video/webm"
                            "mov" -> "video/quicktime"
                            "3gp" -> "video/3gpp"
                            else -> "video/mp4"
                        }
                        val verifiedFile = run {
                            val tracked = pendingLocalVideoFile?.takeIf { it.exists() && it.length() > 0L }
                            if (tracked != null) {
                                localVideoFileToDeleteOnSuccess = tracked
                                return@run tracked
                            }
                            if (localUri != null && localUri.scheme.equals("file", true)) {
                                val f = localUri.path?.let { java.io.File(it) }
                                if (f != null && f.exists() && f.length() > 0L) {
                                    localVideoFileToDeleteOnSuccess = f
                                    return@run f
                                }
                            }
                            if (appCtx != null && localUri != null) {
                                val copied = withContext(Dispatchers.IO) {
                                    copyUriToTempVideoFile(appCtx, localUri, ext, uploadId = reelId)
                                }
                                if (copied != null && copied.exists() && copied.length() > 0L) {
                                    localVideoFileToDeleteOnSuccess = copied
                                    return@run copied
                                }
                            }
                            throw IllegalStateException("वीडियो फ़ाइल पढ़ी नहीं जा सकी। कृपया दोबारा चुनें।")
                        }
                        if (!verifiedFile.exists() || verifiedFile.length() <= 0L) {
                            throw IllegalStateException("वीडियो फ़ाइल उपलब्ध नहीं है। कृपया दोबारा चुनें।")
                        }
                        if (appCtx != null && com.example.data.ReelUploadQueueManager.checkExistingPublishedReel(appCtx, reelId)) {
                            Log.i("SamajViewModel", "Official reel already published before putFile: uploadId=$reelId")
                            localVideoFileToDeleteOnSuccess?.let { f ->
                                if (com.example.data.ReelUploadQueueManager.isInsideManagedReelsDir(appCtx, f)) {
                                    runCatching { if (f.exists()) f.delete() }
                                }
                            }
                            clearPendingReelSelection(deleteFile = false, forceClear = true)
                            com.example.data.ReelUploadQueueManager.markCompletedAndCleanupMatching(
                                context = appCtx,
                                uploadId = reelId,
                                draftId = reelId,
                                ownerUid = uid,
                                title = cleanTitle,
                                caption = cleanCaption,
                                eventTimestampMillis = System.currentTimeMillis(),
                                deleteLocalFile = true,
                                clearOwnerStaleFailures = true,
                                emitCompletionEvent = true
                            )
                            refreshReelFromFirestore(reelId)
                            resetReelUploadUiState(statusBanner = "रील सफलतापूर्वक अपलोड हो गई!")
                            _uiState.update { state ->
                                state.copy(
                                    adminControl = state.adminControl.copy(
                                        isPublishingOfficialAnnouncement = false,
                                        officialAnnouncementStatusMessage = "रील सफलतापूर्वक अपलोड हो गई!",
                                        officialAnnouncementErrorMessage = null
                                    )
                                )
                            }
                            return@launch
                        }
                        val storageInstance = com.example.data.ReelUploadQueueManager.getConfiguredStorage()
                        val videoRef = storageInstance.reference
                            .child("reels/$uid/$reelId.mp4")
                        val fullOfficialPath = "gs://${videoRef.bucket}/${videoRef.path}"
                        lastOfficialStorageBucket = videoRef.bucket
                        lastOfficialStoragePath = fullOfficialPath
                        Log.i(
                            "SamajViewModel",
                            "Official reel upload START: uploadId=$reelId bucket=$lastOfficialStorageBucket remotePath=$fullOfficialPath localPath=${verifiedFile.absolutePath} size=${verifiedFile.length()}"
                        )
                        val metadata = com.google.firebase.storage.StorageMetadata.Builder()
                            .setContentType(videoMime)
                            .build()
                        if (!verifiedFile.exists() || verifiedFile.length() <= 0L) {
                            throw IllegalStateException("वीडियो फ़ाइल उपलब्ध नहीं है या खाली है। (E2)")
                        }
                        val uploadTask = videoRef.putFile(android.net.Uri.fromFile(verifiedFile), metadata)
                        uploadTask.addOnProgressListener { snap ->
                            val total = snap.totalByteCount
                            if (total > 0L) {
                                val pct = (0.06f + 0.84f * (snap.bytesTransferred.toFloat() / total.toFloat()))
                                    .coerceIn(0.06f, 0.90f)
                                _uiState.update { st ->
                                    st.copy(
                                        adMobMedia = st.adMobMedia.copy(
                                            reelUploadProgress = pct,
                                            reelUploadStatusLabel = "ऑफ़िशियल वीडियो अपलोड (${(pct * 100f).toInt()}%)..."
                                        )
                                    )
                                }
                            }
                        }
                        val uploadSnap = uploadTask.await()
                        if (!uploadSnap.task.isComplete || !uploadSnap.task.isSuccessful) {
                            throw (uploadSnap.error
                                ?: uploadSnap.task.exception
                                ?: IllegalStateException("ऑफ़िशियल वीडियो अपलोड पूरा नहीं हो सका। (E3)"))
                        }
                        uploadSnap.error?.let { throw it }
                        val uploadedOfficialRef = uploadSnap.storage
                        var downloaded = ""
                        var officialUrlErr: Throwable? = null
                        for (attempt in 0..4) {
                            try {
                                downloaded = uploadedOfficialRef.downloadUrl.await().toString().trim()
                                officialUrlErr = null
                                break
                            } catch (t: Throwable) {
                                officialUrlErr = t
                                val storageEx = t as? com.google.firebase.storage.StorageException
                                if (attempt < 4 &&
                                    (storageEx?.errorCode == com.google.firebase.storage.StorageException.ERROR_OBJECT_NOT_FOUND ||
                                     t.message?.contains("-13010") == true)
                                ) {
                                    kotlinx.coroutines.delay(1000L * (attempt + 1))
                                } else {
                                    break
                                }
                            }
                        }
                        if (officialUrlErr != null || downloaded.isBlank()) {
                            if (uploadSnap.task.isSuccessful) {
                                downloaded = "https://firebasestorage.googleapis.com/v0/b/${uploadedOfficialRef.bucket}/o/${android.net.Uri.encode(uploadedOfficialRef.path)}?alt=media"
                            } else {
                                throw officialUrlErr ?: IllegalStateException("वैध https:// वीडियो लिंक प्राप्त नहीं हुआ। (E3)")
                            }
                        }
                        if (!downloaded.startsWith("https://", ignoreCase = true)) {
                            downloaded = "https://firebasestorage.googleapis.com/v0/b/${uploadedOfficialRef.bucket}/o/${android.net.Uri.encode(uploadedOfficialRef.path)}?alt=media"
                        }
                        finalMediaUrl = downloaded
                        val officialThumbUrl = runCatching {
                            withContext(Dispatchers.IO) {
                                com.example.data.ReelUploadQueueManager.extractAndUploadReelThumbnail(
                                    videoFile = verifiedFile,
                                    uid = uid,
                                    reelId = reelId
                                )
                            }.trim().takeIf { it.startsWith("https://", ignoreCase = true) }.orEmpty()
                        }.getOrDefault("")
                        finalMediaUrl = downloaded
                        val db = officialAppDb()
                        val locationMarker = if (isPinnedTop) "$OFFICIAL_APP_USERNAME • PINNED" else OFFICIAL_APP_USERNAME
                        val reelData = hashMapOf<String, Any>(
                            "uid" to uid,
                            "ownerUid" to uid,
                            "visibility" to "PUBLIC",
                            "status" to "ready",
                            "authorName" to OFFICIAL_APP_DISPLAY_NAME,
                            "authorUsername" to OFFICIAL_APP_USERNAME,
                            "authorLocation" to locationMarker,
                            "isOfficialAnnouncement" to true,
                            "isPinnedTop" to isPinnedTop,
                            "isBlueTickVerified" to true,
                            "title" to cleanTitle,
                            "caption" to cleanCaption,
                            "reelTitleHindi" to cleanTitle,
                            "captionHindi" to cleanCaption,
                            "audioTrackName" to cleanAudio,
                            "mediaUrl" to finalMediaUrl,
                            "videoUrl" to finalMediaUrl,
                            "thumbnailUrl" to officialThumbUrl,
                            "mediaType" to "VIDEO",
                            "visualThemeId" to visualThemeId,
                            "useMaaJasmaPhoto" to false,
                            "likesCount" to 0,
                            "likedByUids" to emptyList<String>(),
                            "viewsCount" to 0,
                            "comments" to emptyList<Map<String, Any>>(),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        db.collection("reels").document(reelId).set(reelData).await()
                    } else {
                        val repo = firebaseRepo
                        if (localUri != null && repo != null) {
                            repo.uploadSocialMedia(localUri, "reels_media", uid)
                                .onSuccess { (uploadedUrl, detectedType) ->
                                    finalMediaUrl = uploadedUrl
                                    finalMediaType = detectedType
                                }
                                .onFailure { throw it }
                        }
                    }
                }

                val db = officialAppDb()
                if (finalMediaType != "VIDEO") {
                    val locationMarker = if (isPinnedTop) "$OFFICIAL_APP_USERNAME • PINNED" else OFFICIAL_APP_USERNAME
                    val reelData = hashMapOf<String, Any>(
                        "uid" to uid,
                        "ownerUid" to uid,
                        "visibility" to "PUBLIC",
                        "status" to "ready",
                        "authorName" to OFFICIAL_APP_DISPLAY_NAME,
                        "authorUsername" to OFFICIAL_APP_USERNAME,
                        "authorLocation" to locationMarker,
                        "isOfficialAnnouncement" to true,
                        "isPinnedTop" to isPinnedTop,
                        "isBlueTickVerified" to true,
                        "title" to cleanTitle,
                        "caption" to cleanCaption,
                        "reelTitleHindi" to cleanTitle,
                        "captionHindi" to cleanCaption,
                        "audioTrackName" to cleanAudio,
                        "mediaUrl" to finalMediaUrl,
                        "videoUrl" to finalMediaUrl,
                        "thumbnailUrl" to "",
                        "mediaType" to finalMediaType,
                        "visualThemeId" to visualThemeId,
                        "useMaaJasmaPhoto" to useMaaJasmaPhoto,
                        "likesCount" to 0,
                        "likedByUids" to emptyList<String>(),
                        "viewsCount" to 0,
                        "comments" to emptyList<Map<String, Any>>(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    db.collection("reels").document(reelId).set(reelData).await()
                }

                val notifId = "off_notif_${System.currentTimeMillis()}"
                val notifPayload = hashMapOf<String, Any>(
                    "targetId" to reelId,
                    "mediaType" to "REEL",
                    "title" to cleanTitle,
                    "message" to cleanCaption.take(240),
                    "authorName" to OFFICIAL_APP_DISPLAY_NAME,
                    "authorUsername" to OFFICIAL_APP_USERNAME,
                    "isBlueTickVerified" to true,
                    "isPinnedTop" to isPinnedTop,
                    "topic" to SamajNotificationHelper.TOPIC_ALL_SAMAJ_MEMBERS,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                db.collection("official_notifications").document(notifId).set(notifPayload).await()

                localVideoFileToDeleteOnSuccess?.let { f ->
                    runCatching { if (f.exists()) f.delete() }
                }
                clearPendingReelSelection(deleteFile = false, forceClear = true)

                val newMeta = OfficialAnnouncementMeta(
                    targetId = reelId,
                    mediaType = "REEL",
                    isOfficialAnnouncement = true,
                    isPinnedTop = isPinnedTop,
                    isBlueTickVerified = true,
                    authorName = OFFICIAL_APP_DISPLAY_NAME,
                    authorUsername = OFFICIAL_APP_USERNAME,
                    title = cleanTitle,
                    caption = cleanCaption,
                    mediaUrl = finalMediaUrl,
                    createdAtMillis = System.currentTimeMillis()
                )
                _uiState.update { state ->
                    val nextMetaMap = state.officialMetaByReelId + (reelId to newMeta)
                    state.copy(
                        adminControl = state.adminControl.copy(
                            isPublishingOfficialAnnouncement = false,
                            officialAnnouncementStatusMessage = "✅ ऑफ़िशियल वीडियो रील प्रकाशित हुई और सभी सदस्यों को सूचना भेजी गई!",
                            officialAnnouncementErrorMessage = null
                        ),
                        adMobMedia = state.adMobMedia.copy(
                            isUploadingReel = false,
                            reelUploadProgress = 0f,
                            reelUploadError = null,
                            reelUploadStatusLabel = "",
                            pendingRetryCount = 0
                        ),
                        feedContent = state.feedContent.copy(
                            officialMetaByReelId = nextMetaMap,
                            reels = OfficialAppHelper.sortReelsWithPinnedFirst(state.reels, nextMetaMap)
                        ),
                        statusBannerMessage = "✓ @oadrajputsamajapp की नई वीडियो रील लाइव हुई!"
                    )
                }
                appContextRef?.let { ctx ->
                    com.example.data.ReelUploadQueueManager.markCompletedAndCleanupMatching(
                        context = ctx,
                        uploadId = reelId,
                        draftId = reelId,
                        ownerUid = activeSyncedUid ?: _uiState.value.currentUser.uid,
                        title = cleanTitle,
                        caption = cleanCaption,
                        eventTimestampMillis = System.currentTimeMillis(),
                        deleteLocalFile = true,
                        clearOwnerStaleFailures = true,
                        emitCompletionEvent = false
                    )
                }
                logAnalyticsEvent(
                    name = "official_announcement_published",
                    params = mapOf("type" to "reel", "pinned" to isPinnedTop.toString())
                )
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (t: Throwable) {
                val storageEx = t as? com.google.firebase.storage.StorageException
                    ?: t.cause as? com.google.firebase.storage.StorageException
                val isNotFound13010 = storageEx?.errorCode == com.google.firebase.storage.StorageException.ERROR_OBJECT_NOT_FOUND ||
                    t.message?.contains("-13010") == true ||
                    t.cause?.message?.contains("-13010") == true
                if (storageEx != null || isNotFound13010) {
                    com.example.data.ReelUploadQueueManager.logStorageError(
                        tag = "SamajViewModel",
                        uploadId = reelId,
                        remotePath = lastOfficialStoragePath,
                        localFilePath = localVideoFileToDeleteOnSuccess?.absolutePath.orEmpty(),
                        error = t,
                        bucket = lastOfficialStorageBucket
                    )
                }
                if (isNotFound13010 &&
                    appCtx != null &&
                    com.example.data.ReelUploadQueueManager.checkExistingPublishedReel(appCtx, reelId)
                ) {
                    Log.i("SamajViewModel", "Official reel -13010 idempotent recovery: uploadId=$reelId bucket=$lastOfficialStorageBucket remotePath=$lastOfficialStoragePath already published.")
                    localVideoFileToDeleteOnSuccess?.let { f ->
                        if (com.example.data.ReelUploadQueueManager.isInsideManagedReelsDir(appCtx, f)) {
                            runCatching { if (f.exists()) f.delete() }
                        }
                    }
                    clearPendingReelSelection(deleteFile = false, forceClear = true)
                    com.example.data.ReelUploadQueueManager.markCompletedAndCleanupMatching(
                        context = appCtx,
                        uploadId = reelId,
                        draftId = reelId,
                        ownerUid = uid,
                        title = cleanTitle,
                        caption = cleanCaption,
                        eventTimestampMillis = System.currentTimeMillis(),
                        deleteLocalFile = true,
                        clearOwnerStaleFailures = true,
                        emitCompletionEvent = true
                    )
                    refreshReelFromFirestore(reelId)
                    resetReelUploadUiState(statusBanner = "रील सफलतापूर्वक अपलोड हो गई!")
                    _uiState.update { state ->
                        state.copy(
                            adminControl = state.adminControl.copy(
                                isPublishingOfficialAnnouncement = false,
                                officialAnnouncementStatusMessage = "रील सफलतापूर्वक अपलोड हो गई!",
                                officialAnnouncementErrorMessage = null
                            )
                        )
                    }
                    return@launch
                }
                Log.e("SamajViewModel", "publishOfficialReelAnnouncement error (uploadId=$reelId path=$lastOfficialStoragePath): ${t.message}", t)
                _uiState.update { state ->
                    state.copy(
                        adminControl = state.adminControl.copy(
                            isPublishingOfficialAnnouncement = false,
                            officialAnnouncementErrorMessage = "ऑफ़िशियल रील अपलोड त्रुटि: ${t.localizedMessage ?: "नेटवर्क जाँचें"}"
                        ),
                        adMobMedia = state.adMobMedia.copy(
                            isUploadingReel = false,
                            reelUploadError = t.localizedMessage ?: "वीडियो अपलोड विफल हुआ।",
                            reelUploadStatusLabel = ""
                        )
                    )
                }
            } finally {
                com.example.data.ReelUploadQueueManager.releaseUploadLock(reelId)
            }
        }
    }

    fun toggleOfficialAnnouncementPin(
        targetType: String,
        targetId: String,
        pinOnTop: Boolean
    ) {
        if (!requireSuperAdminSession()) return
        val isReel = targetType.equals("REEL", ignoreCase = true)
        val collection = if (isReel) "reels" else "posts"
        val designationValue = if (pinOnTop) {
            if (isReel) "$OFFICIAL_APP_USERNAME • PINNED" else OFFICIAL_APP_DESIGNATION_PINNED
        } else {
            if (isReel) OFFICIAL_APP_USERNAME else OFFICIAL_APP_DESIGNATION_UNPINNED
        }

        viewModelScope.launch {
            runCatching {
                val updates = if (isReel) {
                    mapOf<String, Any>(
                        "isPinnedTop" to pinOnTop,
                        "authorDesignation" to designationValue,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                } else {
                    mapOf<String, Any>(
                        "isPinnedTop" to pinOnTop,
                        "authorDesignation" to designationValue,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                }
                officialAppDb().collection(collection)
                    .document(targetId)
                    .update(updates)
                    .await()
            }.onSuccess {
                _uiState.update { state ->
                    if (isReel) {
                        val updatedMap = state.officialMetaByReelId.toMutableMap()
                        val existing = updatedMap[targetId]
                        if (existing != null) updatedMap[targetId] = existing.copy(isPinnedTop = pinOnTop)
                        state.copy(
                            feedContent = state.feedContent.copy(
                                officialMetaByReelId = updatedMap,
                                reels = OfficialAppHelper.sortReelsWithPinnedFirst(state.reels, updatedMap)
                            ),
                            adminControl = state.adminControl.copy(
                                officialAnnouncementStatusMessage = if (pinOnTop) "📌 रील सबसे ऊपर पिन कर दी गई!" else "रील अनपिन कर दी गई।"
                            )
                        )
                    } else {
                        val updatedMap = state.officialMetaByPostId.toMutableMap()
                        val existing = updatedMap[targetId]
                        if (existing != null) updatedMap[targetId] = existing.copy(isPinnedTop = pinOnTop)
                        state.copy(
                            feedContent = state.feedContent.copy(
                                officialMetaByPostId = updatedMap,
                                posts = OfficialAppHelper.sortPostsWithPinnedFirst(state.posts, updatedMap)
                            ),
                            adminControl = state.adminControl.copy(
                                officialAnnouncementStatusMessage = if (pinOnTop) "📌 घोषणा सबसे ऊपर पिन कर दी गई!" else "घोषणा अनपिन कर दी गई।"
                            )
                        )
                    }
                }
            }.onFailure { err ->
                _uiState.update { state ->
                    state.copy(
                        adminControl = state.adminControl.copy(
                            officialAnnouncementErrorMessage = "पिन स्थिति बदलने में त्रुटि: ${err.localizedMessage ?: "पुनः प्रयास करें"}"
                        )
                    )
                }
            }
        }
    }

    fun deleteOfficialAnnouncement(targetType: String, targetId: String) {
        if (!requireSuperAdminSession()) return
        val isReel = targetType.equals("REEL", ignoreCase = true)
        val collection = if (isReel) "reels" else "posts"
        viewModelScope.launch {
            runCatching {
                officialAppDb().collection(collection).document(targetId).delete().await()
            }.onSuccess {
                _uiState.update { state ->
                    if (isReel) {
                        state.copy(
                            feedContent = state.feedContent.copy(
                                reels = state.reels.filterNot { it.id == targetId },
                                officialMetaByReelId = state.officialMetaByReelId - targetId
                            ),
                            adminControl = state.adminControl.copy(
                                officialAnnouncementStatusMessage = "🗑️ ऑफ़िशियल रील हटा दी गई।"
                            )
                        )
                    } else {
                        state.copy(
                            feedContent = state.feedContent.copy(
                                posts = state.posts.filterNot { it.id == targetId },
                                officialMetaByPostId = state.officialMetaByPostId - targetId
                            ),
                            adminControl = state.adminControl.copy(
                                officialAnnouncementStatusMessage = "🗑️ ऑफ़िशियल फ़ोटो घोषणा हटा दी गई।"
                            )
                        )
                    }
                }
            }.onFailure { err ->
                _uiState.update { state ->
                    state.copy(
                        adminControl = state.adminControl.copy(
                            officialAnnouncementErrorMessage = "हटाने में त्रुटि: ${err.localizedMessage ?: "पुनः प्रयास करें"}"
                        )
                    )
                }
            }
        }
    }

    // ========================================================================
    // ANONYMOUS PROFESSIONAL PAGE DM, FRIEND REQUESTS & ANTI-SPOOFING PRIVACY
    // ========================================================================

    private fun getAndroidDeviceIdSafe(): String {
        val ctx = appContextRef ?: return ""
        return runCatching {
            android.provider.Settings.Secure.getString(
                ctx.contentResolver,
                android.provider.Settings.Secure.ANDROID_ID
            ).orEmpty().trim()
        }.getOrDefault("")
    }

    private fun bindProPageDmBridge() {
        ProPageDmLiveBridge.onOpenInbox = { openProPageDmInbox() }
        ProPageDmLiveBridge.onCloseInbox = { closeProPageDmInbox() }
        ProPageDmLiveBridge.onSendFriendRequest = { page -> sendProPageFriendRequest(page) }
        ProPageDmLiveBridge.onRespondToRequest = { req, status -> respondToProPageRequest(req, status) }
        ProPageDmLiveBridge.onOpenChatThread = { chatId -> openProPageChat(chatId) }
        ProPageDmLiveBridge.onOpenChatForPage = { page -> openProPageChatForPage(page) }
        ProPageDmLiveBridge.onCloseActiveChat = { closeActiveProChat() }
        ProPageDmLiveBridge.onSendMessage = { chatId, text, mediaUri -> sendProPageChatMessage(chatId, text, mediaUri) }
        ProPageDmLiveBridge.onBlockChat = { chatId -> blockProPageChat(chatId) }
        ProPageDmLiveBridge.onClearMessages = { clearProChatMessages() }

        viewModelScope.launch {
            _uiState
                .map { state ->
                    val viewerUid = state.firebaseAuthUid?.trim().orEmpty().ifBlank { state.currentUser.uid }
                    ProPageDmBridgeState(
                        viewerUid = viewerUid,
                        viewerGender = state.currentUser.genderStr.trim().uppercase(Locale.ROOT),
                        isSamajVerified = state.currentUserSamajVerified,
                        isGenderVerified = state.currentUserGenderVerified,
                        isFemalePrivacyBlocked = state.currentUserFemalePrivacyBlocked,
                        isDeviceSpoofFlagged = state.currentUserDeviceSpoofFlagged,
                        deviceSpoofReason = state.currentUserDeviceSpoofReason,
                        isViewerSuperAdmin = state.isCurrentUserVerifiedSuperAdmin || state.adminRole == AdminRole.SUPER_ADMIN,
                        pageGenderByHandle = state.pageGenderByHandle,
                        pageVerifiedByHandle = state.pageVerifiedByHandle,
                        allRequests = state.proPageRequests,
                        chatThreads = state.proPageChats,
                        activeChatId = state.activeProChatId,
                        activeChatMessages = state.activeProChatMessages,
                        isShowingInbox = state.isShowingProDmInbox,
                        isUploadingMedia = state.isUploadingProChatMedia,
                        uploadProgress = state.proChatUploadProgress,
                        statusMessage = state.proChatStatusMessage,
                        errorMessage = state.proChatErrorMessage,
                        allPublicPages = state.publicProfessionalPages
                    )
                }
                .distinctUntilChanged()
                .collect { bridgeState ->
                    ProPageDmLiveBridge.publishState(bridgeState)
                }
        }
    }

    private fun checkAndBindDeviceGenderHistory(uid: String, gender: String, phone: String) {
        if (uid.isBlank()) return
        val normalizedGender = gender.trim().uppercase(Locale.ROOT)
        if (normalizedGender != "MALE" && normalizedGender != "FEMALE") return
        val androidId = getAndroidDeviceIdSafe()
        if (androidId.isBlank()) return
        val cleanPhone = phone.filter { it.isDigit() }.takeLast(10)

        viewModelScope.launch {
            runCatching {
                val db = officialAppDb()
                val regRef = db.collection("device_gender_registry").document(androidId)
                val snap = regRef.get().await()
                if (!snap.exists()) {
                    val initMap = hashMapOf<String, Any>(
                        "androidId" to androidId,
                        "firstUid" to uid,
                        "firstGender" to normalizedGender,
                        "firstPhone" to cleanPhone,
                        "spoofFlagged" to false,
                        "flaggedUids" to emptyList<String>(),
                        "flaggedPhones" to emptyList<String>(),
                        "lastFlagReason" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    regRef.set(initMap).await()
                    val userRef = db.collection("users").document(uid)
                    if (runCatching { userRef.get().await().exists() }.getOrDefault(false)) {
                        userRef.update(
                            mapOf(
                                "registeredAndroidId" to androidId,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                } else {
                    val firstGender = snap.getString("firstGender").orEmpty().trim().uppercase(Locale.ROOT)
                    val firstPhone = snap.getString("firstPhone").orEmpty().trim()
                    val firstUid = snap.getString("firstUid").orEmpty().trim()
                    val isDifferentPhone = cleanPhone.isNotBlank() && firstPhone.isNotBlank() && cleanPhone != firstPhone
                    val isDifferentUid = firstUid.isNotBlank() && firstUid != uid
                    if (firstGender == "MALE" && normalizedGender == "FEMALE" && (isDifferentPhone || isDifferentUid)) {
                        val reason = "एंटी-स्पूफ़िंग अलर्ट: इस डिवाइस ($androidId) पर पहले एक पुरुष (MALE) खाता पंजीकृत था।"
                        regRef.update(
                            mapOf(
                                "spoofFlagged" to true,
                                "flaggedUids" to FieldValue.arrayUnion(uid),
                                "flaggedPhones" to FieldValue.arrayUnion(cleanPhone),
                                "lastFlagReason" to reason,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                        db.collection("users").document(uid).update(
                            mapOf(
                                "femalePrivacyBlocked" to true,
                                "deviceSpoofFlagged" to true,
                                "deviceSpoofReason" to reason,
                                "registeredAndroidId" to androidId,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                        _uiState.update { st ->
                            st.copy(
                                adminControl = st.adminControl.copy(
                                    currentUserFemalePrivacyBlocked = true,
                                    currentUserDeviceSpoofFlagged = true,
                                    currentUserDeviceSpoofReason = reason
                                )
                            )
                        }
                    }
                }
            }.onFailure { t ->
                Log.w("SamajViewModel", "device_gender_registry check warning: ${t.message}")
            }
        }
    }

    private fun attachProPageDmAndPrivacyListeners(uid: String) {
        val db = runCatching { officialAppDb() }.getOrNull() ?: return

        // 1. Live self verification & spoof status from users/{uid}
        selfPrivacyStatusListener?.remove()
        selfPrivacyStatusListener = db.collection("users").document(uid)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null || !snap.exists()) return@addSnapshotListener
                val parsed = CreatorMetricsRepository.parseSelfPrivacyStatus(snap)
                _uiState.update { st ->
                    CreatorMetricsRepository.applySelfPrivacyStatusToState(st, parsed)
                }
            }

        // 2. Sync gender & verification maps for all professional page owners + Super Admin review & recovery queues
        privacyUsersListener?.remove()
        privacyUsersListener = db.collection("users")
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                latestRawUsersForModeration = snap.documents
                val genderMap = mutableMapOf<String, String>()
                val verifiedMap = mutableMapOf<String, Boolean>()
                val reviewQueue = mutableListOf<UserPrivacyVerificationRecord>()
                snap.documents.forEach { doc ->
                    val g = doc.getString("gender").orEmpty().trim().uppercase(Locale.ROOT)
                    val sVer = doc.getBoolean("samajVerified") == true ||
                        doc.getBoolean("isVerified") == true ||
                        doc.getString("verificationStatus")?.equals("VERIFIED", ignoreCase = true) == true
                    val gVer = doc.getBoolean("genderVerified") ?: false
                    val blocked = doc.getBoolean("femalePrivacyBlocked") ?: false
                    val spoofFlagged = doc.getBoolean("deviceSpoofFlagged") ?: false
                    val spoofReason = doc.getString("deviceSpoofReason").orEmpty()
                    val androidId = doc.getString("registeredAndroidId").orEmpty()
                    val proProfile = doc.get("professionalProfile") as? Map<*, *>
                    val uname = (proProfile?.get("username") as? String).orEmpty()
                        .let { ProfessionalPageHelper.normalizeUsername(it) }
                    if (uname.isNotBlank()) {
                        if (g.isNotBlank()) genderMap[uname] = g
                        verifiedMap[uname] = if (g == "FEMALE") (sVer && gVer && !blocked && !spoofFlagged) else true
                    }
                    if (g == "FEMALE" || spoofFlagged || blocked) {
                        reviewQueue.add(
                            UserPrivacyVerificationRecord(
                                uid = doc.id,
                                fullName = doc.getString("fullName").orEmpty().ifBlank { "सदस्य" },
                                phone = doc.getString("publicPhoneIfAllowed").orEmpty()
                                    .ifBlank { doc.getString("phoneNumber").orEmpty() },
                                gender = g,
                                samajVerified = sVer,
                                genderVerified = gVer,
                                femalePrivacyBlocked = blocked,
                                deviceSpoofFlagged = spoofFlagged,
                                deviceSpoofReason = spoofReason,
                                registeredAndroidId = androidId,
                                updatedAtMillis = doc.getTimestamp("updatedAt")?.toDate()?.time ?: 0L
                            )
                        )
                    }
                }
                val sortedQueue = reviewQueue.sortedWith(
                    compareByDescending<UserPrivacyVerificationRecord> { it.deviceSpoofFlagged }
                        .thenByDescending { !it.genderVerified || !it.samajVerified }
                        .thenByDescending { it.updatedAtMillis }
                )
                _uiState.update { st ->
                    st.copy(
                        chat = st.chat.copy(
                            pageGenderByHandle = genderMap,
                            pageVerifiedByHandle = verifiedMap
                        ),
                        adminControl = st.adminControl.copy(
                            privacyVerificationQueue = sortedQueue
                        )
                    )
                }
                rebuildModerationQueuesFromLatestSnapshots()
            }

        // 2B. Super Admin listener for suspension_appeals collection
        suspensionAppealsListener?.remove()
        if (uid == AUTHORIZED_SUPER_ADMIN_UID) {
            suspensionAppealsListener = db.collection("suspension_appeals")
                .addSnapshotListener { snap, err ->
                    if (err != null || snap == null) return@addSnapshotListener
                    val map = mutableMapOf<String, Map<String, Any?>>()
                    snap.documents.forEach { d ->
                        d.data?.let { map[d.id] = it }
                    }
                    latestAppealsByUid = map
                    rebuildModerationQueuesFromLatestSnapshots()
                }
        }

        // 3. Incoming Friend / Chat Requests
        proRequestsInListener?.remove()
        proRequestsInListener = db.collection("pro_page_requests")
            .whereEqualTo("recipientUid", uid)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.w("SamajViewModel", "pro_page_requests in listener warning: ${err.message}")
                    return@addSnapshotListener
                }
                latestIncomingProRequests = snap?.documents?.mapNotNull { parseProPageRequestDoc(it) }.orEmpty()
                publishMergedProPageRequests()
            }

        // 4. Outgoing Friend / Chat Requests
        proRequestsOutListener?.remove()
        proRequestsOutListener = db.collection("pro_page_requests")
            .whereEqualTo("senderUid", uid)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.w("SamajViewModel", "pro_page_requests out listener warning: ${err.message}")
                    return@addSnapshotListener
                }
                latestOutgoingProRequests = snap?.documents?.mapNotNull { parseProPageRequestDoc(it) }.orEmpty()
                publishMergedProPageRequests()
            }

        // 5. Anonymous Professional Page DM Chat Threads
        proChatsListener?.remove()
        proChatsListener = db.collection("pro_page_chats")
            .whereArrayContains("participantUids", uid)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.w("SamajViewModel", "pro_page_chats listener warning: ${err.message}")
                    return@addSnapshotListener
                }
                val threads = snap?.documents?.mapNotNull { doc ->
                    val participants = (doc.get("participantUids") as? List<*>)
                        ?.mapNotNull { it as? String }.orEmpty()
                    val unames = (doc.get("participantUsernames") as? Map<*, *>)
                        ?.entries?.associate { (k, v) -> k.toString() to (v?.toString().orEmpty()) }.orEmpty()
                    val titles = (doc.get("participantPageTitles") as? Map<*, *>)
                        ?.entries?.associate { (k, v) -> k.toString() to (v?.toString().orEmpty()) }.orEmpty()
                    val avatars = (doc.get("participantAvatarUrls") as? Map<*, *>)
                        ?.entries?.associate { (k, v) -> k.toString() to (v?.toString().orEmpty()) }.orEmpty()
                    ProPageChatThread(
                        chatId = doc.id,
                        requestId = doc.getString("requestId").orEmpty(),
                        gender = doc.getString("gender").orEmpty(),
                        participantUids = participants,
                        participantUsernames = unames,
                        participantPageTitles = titles,
                        participantAvatarUrls = avatars,
                        lastMessageText = doc.getString("lastMessageText").orEmpty(),
                        lastMessageType = doc.getString("lastMessageType").orEmpty().ifBlank { "TEXT" },
                        lastMessageAtMillis = (doc.get("lastMessageAtMillis") as? Number)?.toLong() ?: 0L,
                        requestAccepted = doc.getBoolean("requestAccepted") ?: false,
                        isBlocked = doc.getBoolean("isBlocked") ?: false,
                        blockedByUid = doc.getString("blockedByUid").orEmpty()
                    )
                }.orEmpty().sortedByDescending { it.lastMessageAtMillis }
                _uiState.update { st ->
                    st.copy(chat = st.chat.copy(proPageChats = threads))
                }
            }

        // Run silent anti-spoofing check on sync if user already has a gender set
        val currentGender = _uiState.value.currentUser.genderStr
        val currentPhone = _uiState.value.currentUser.mobileNumber
            .ifBlank { _uiState.value.currentUser.publicPhoneIfAllowed }
        if (currentGender.isNotBlank()) {
            checkAndBindDeviceGenderHistory(uid, currentGender, currentPhone)
        }
    }

    private fun parseProPageRequestDoc(doc: com.google.firebase.firestore.DocumentSnapshot): ProPageFriendRequest? {
        val statusStr = doc.getString("status").orEmpty().uppercase(Locale.ROOT)
        val status = runCatching { ProPageRequestStatus.valueOf(statusStr) }
            .getOrDefault(ProPageRequestStatus.PENDING)
        return ProPageFriendRequest(
            id = doc.id,
            senderUid = doc.getString("senderUid").orEmpty(),
            senderUsername = doc.getString("senderUsername").orEmpty(),
            senderPageTitle = doc.getString("senderPageTitle").orEmpty(),
            senderAvatarUrl = doc.getString("senderAvatarUrl").orEmpty(),
            senderGender = doc.getString("senderGender").orEmpty(),
            recipientUid = doc.getString("recipientUid").orEmpty(),
            recipientUsername = doc.getString("recipientUsername").orEmpty(),
            recipientPageTitle = doc.getString("recipientPageTitle").orEmpty(),
            recipientAvatarUrl = doc.getString("recipientAvatarUrl").orEmpty(),
            recipientGender = doc.getString("recipientGender").orEmpty(),
            status = status,
            createdAtMillis = (doc.get("createdAtMillis") as? Number)?.toLong() ?: 0L,
            updatedAtMillis = (doc.get("updatedAtMillis") as? Number)?.toLong() ?: 0L
        )
    }

    private fun publishMergedProPageRequests() {
        val merged = (latestIncomingProRequests + latestOutgoingProRequests)
            .associateBy { it.id }
            .values
            .sortedByDescending { it.updatedAtMillis.coerceAtLeast(it.createdAtMillis) }
        _uiState.update { st ->
            st.copy(chat = st.chat.copy(proPageRequests = merged))
        }
    }

    fun openProPageDmInbox() {
        _uiState.update { st ->
            st.copy(
                chat = st.chat.copy(
                    isShowingProDmInbox = true,
                    proChatErrorMessage = null
                )
            )
        }
    }

    fun closeProPageDmInbox() {
        _uiState.update { st ->
            st.copy(
                chat = st.chat.copy(
                    isShowingProDmInbox = false,
                    activeProChatId = null
                )
            )
        }
        proActiveChatMessagesListener?.remove()
        proActiveChatMessagesListener = null
    }

    fun clearProChatMessages() {
        _uiState.update { st ->
            st.copy(
                chat = st.chat.copy(
                    proChatStatusMessage = null,
                    proChatErrorMessage = null
                )
            )
        }
    }

    fun sendProPageFriendRequest(targetPage: ProfessionalPageProfile) {
        val state = _uiState.value
        val uid = activeSignedInUid()
        if (uid.isBlank()) return
        if (targetPage.ownerUid.isBlank() || targetPage.ownerUid == uid) return

        val viewerGender = state.currentUser.genderStr.trim().uppercase(Locale.ROOT)
        val targetGender = state.pageGenderByHandle[targetPage.normalizedHandle]
            ?.trim()?.uppercase(Locale.ROOT).orEmpty()

        if (viewerGender != "MALE" && viewerGender != "FEMALE") {
            _uiState.update {
                it.copy(chat = it.chat.copy(proChatErrorMessage = "कृपया पहले अपनी प्रोफ़ाइल में जेंडर चुनें।"))
            }
            return
        }
        if (targetGender.isNotBlank() && viewerGender != targetGender) {
            _uiState.update {
                it.copy(chat = it.chat.copy(proChatErrorMessage = "सुरक्षा नीति: आप केवल समान जेंडर के प्रोफ़ेशनल पेज को ही अनुरोध भेज सकते हैं।"))
            }
            return
        }
        if (viewerGender == "FEMALE") {
            if (state.currentUserFemalePrivacyBlocked || state.currentUserDeviceSpoofFlagged) {
                _uiState.update {
                    it.copy(chat = it.chat.copy(proChatErrorMessage = "⛔ सुरक्षा रोक: आपके डिवाइस पर पूर्व में पुरुष खाता दर्ज होने के कारण महिला सेक्शन लॉक है। सुपर एडमिन समीक्षा की प्रतीक्षा करें।"))
                }
                return
            }
            if (!state.currentUserSamajVerified || !state.currentUserGenderVerified) {
                _uiState.update {
                    it.copy(chat = it.chat.copy(proChatErrorMessage = "🔒 महिला सुरक्षा नियम: अनुरोध भेजने के लिए सुपर एडमिन द्वारा समाज व जेंडर सत्यापन अनिवार्य है।"))
                }
                return
            }
        }

        val myPro = state.myProfessionalPage
        val myHandle = myPro?.normalizedHandle?.ifBlank { "member_${uid.take(6)}" } ?: "member_${uid.take(6)}"
        val myTitle = myPro?.pageTitle?.ifBlank { "@$myHandle" } ?: "@$myHandle"
        val myAvatar = myPro?.pageAvatarUrl.orEmpty()
        val pairId = listOf(uid, targetPage.ownerUid).sorted().joinToString("_")
        val reqId = "req_$pairId"
        val nowMs = System.currentTimeMillis()
        val effectiveTargetGender = targetGender.ifBlank { viewerGender }

        viewModelScope.launch {
            runCatching {
                val payload = hashMapOf<String, Any>(
                    "senderUid" to uid,
                    "senderUsername" to myHandle,
                    "senderPageTitle" to myTitle,
                    "senderAvatarUrl" to myAvatar,
                    "senderGender" to viewerGender,
                    "recipientUid" to targetPage.ownerUid,
                    "recipientUsername" to targetPage.normalizedHandle,
                    "recipientPageTitle" to targetPage.pageTitle.ifBlank { targetPage.displayAtHandle },
                    "recipientAvatarUrl" to targetPage.pageAvatarUrl,
                    "recipientGender" to effectiveTargetGender,
                    "status" to "PENDING",
                    "createdAtMillis" to nowMs,
                    "updatedAtMillis" to nowMs,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                Firebase.firestore.collection("pro_page_requests")
                    .document(reqId)
                    .set(payload)
                    .await()
            }.onSuccess {
                _uiState.update {
                    it.copy(chat = it.chat.copy(
                        proChatStatusMessage = "✅ फ़्रेंड / चैट अनुरोध भेजा गया! स्वीकार होने पर पेज व DM चैट खुल जाएगी।",
                        proChatErrorMessage = null
                    ))
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(chat = it.chat.copy(
                        proChatErrorMessage = "अनुरोध भेजने में त्रुटि: ${err.localizedMessage ?: "पुनः प्रयास करें"}"
                    ))
                }
            }
        }
    }

    fun respondToProPageRequest(request: ProPageFriendRequest, newStatus: ProPageRequestStatus) {
        val uid = activeSignedInUid()
        if (uid.isBlank() || request.id.isBlank()) return
        val nowMs = System.currentTimeMillis()

        viewModelScope.launch {
            runCatching {
                val db = Firebase.firestore
                db.collection("pro_page_requests")
                    .document(request.id)
                    .update(
                        mapOf(
                            "status" to newStatus.name,
                            "updatedAtMillis" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    .await()

                val chatId = "prochat_${listOf(request.senderUid, request.recipientUid).sorted().joinToString("_")}"
                if (newStatus == ProPageRequestStatus.ACCEPTED) {
                    val chatPayload = hashMapOf<String, Any>(
                        "requestId" to request.id,
                        "gender" to request.recipientGender.ifBlank { request.senderGender },
                        "participantUids" to listOf(request.senderUid, request.recipientUid).sorted(),
                        "participantUsernames" to mapOf(
                            request.senderUid to request.senderUsername,
                            request.recipientUid to request.recipientUsername
                        ),
                        "participantPageTitles" to mapOf(
                            request.senderUid to request.senderPageTitle,
                            request.recipientUid to request.recipientPageTitle
                        ),
                        "participantAvatarUrls" to mapOf(
                            request.senderUid to request.senderAvatarUrl,
                            request.recipientUid to request.recipientAvatarUrl
                        ),
                        "lastMessageText" to "अनुरोध स्वीकार हो गया! अब सुरक्षित चैट करें।",
                        "lastMessageType" to "TEXT",
                        "lastMessageAtMillis" to nowMs,
                        "requestAccepted" to true,
                        "isBlocked" to false,
                        "blockedByUid" to "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    db.collection("pro_page_chats").document(chatId).set(chatPayload, SetOptions.merge()).await()
                } else if (newStatus == ProPageRequestStatus.BLOCKED) {
                    runCatching {
                        db.collection("pro_page_chats").document(chatId).update(
                            mapOf(
                                "isBlocked" to true,
                                "blockedByUid" to uid,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            }.onSuccess {
                val msg = when (newStatus) {
                    ProPageRequestStatus.ACCEPTED -> "✅ अनुरोध स्वीकार किया गया — अब निजी प्रोफ़ेशनल DM खुल गया है!"
                    ProPageRequestStatus.DECLINED -> "अनुरोध अस्वीकार कर दिया गया।"
                    ProPageRequestStatus.BLOCKED -> "⛔ उपयोगकर्ता ब्लॉक कर दिया गया।"
                    else -> null
                }
                _uiState.update {
                    it.copy(chat = it.chat.copy(proChatStatusMessage = msg, proChatErrorMessage = null))
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(chat = it.chat.copy(
                        proChatErrorMessage = "अनुरोध अपडेट त्रुटि: ${err.localizedMessage ?: "पुनः प्रयास करें"}"
                    ))
                }
            }
        }
    }

    fun openProPageChatForPage(targetPage: ProfessionalPageProfile) {
        val state = _uiState.value
        val uid = activeSignedInUid()
        if (uid.isBlank() || targetPage.ownerUid.isBlank() || targetPage.ownerUid == uid) return
        val viewerGender = state.currentUser.genderStr.trim().uppercase(Locale.ROOT)
        val targetGender = state.pageGenderByHandle[targetPage.normalizedHandle]
            ?.trim()?.uppercase(Locale.ROOT).orEmpty().ifBlank { viewerGender }

        if (targetGender == "FEMALE") {
            val req = state.proPageRequests.firstOrNull {
                (it.senderUid == uid && it.recipientUid == targetPage.ownerUid) ||
                    (it.senderUid == targetPage.ownerUid && it.recipientUid == uid)
            }
            if (req?.status != ProPageRequestStatus.ACCEPTED) {
                _uiState.update {
                    it.copy(chat = it.chat.copy(proChatErrorMessage = "🔒 महिला प्रोफ़ेशनल पेज पर चैट करने से पहले फ़्रेंड/चैट अनुरोध स्वीकार होना अनिवार्य है।"))
                }
                return
            }
        }

        val chatId = "prochat_${listOf(uid, targetPage.ownerUid).sorted().joinToString("_")}"
        val existing = state.proPageChats.firstOrNull { it.chatId == chatId }
        if (existing != null) {
            openProPageChat(chatId)
            return
        }

        // For verified MALE-to-MALE pages, create anonymous DM thread automatically
        val myPro = state.myProfessionalPage
        val myHandle = myPro?.normalizedHandle?.ifBlank { "member_${uid.take(6)}" } ?: "member_${uid.take(6)}"
        val myTitle = myPro?.pageTitle?.ifBlank { "@$myHandle" } ?: "@$myHandle"
        val myAvatar = myPro?.pageAvatarUrl.orEmpty()
        val nowMs = System.currentTimeMillis()
        viewModelScope.launch {
            runCatching {
                val payload = hashMapOf<String, Any>(
                    "requestId" to "",
                    "gender" to targetGender,
                    "participantUids" to listOf(uid, targetPage.ownerUid).sorted(),
                    "participantUsernames" to mapOf(
                        uid to myHandle,
                        targetPage.ownerUid to targetPage.normalizedHandle
                    ),
                    "participantPageTitles" to mapOf(
                        uid to myTitle,
                        targetPage.ownerUid to targetPage.pageTitle.ifBlank { targetPage.displayAtHandle }
                    ),
                    "participantAvatarUrls" to mapOf(
                        uid to myAvatar,
                        targetPage.ownerUid to targetPage.pageAvatarUrl
                    ),
                    "lastMessageText" to "",
                    "lastMessageType" to "TEXT",
                    "lastMessageAtMillis" to nowMs,
                    "requestAccepted" to true,
                    "isBlocked" to false,
                    "blockedByUid" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                Firebase.firestore.collection("pro_page_chats")
                    .document(chatId)
                    .set(payload, SetOptions.merge())
                    .await()
            }.onSuccess {
                openProPageChat(chatId)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(chat = it.chat.copy(
                        proChatErrorMessage = "DM शुरू नहीं हो सकी: ${err.localizedMessage ?: "पुनः प्रयास करें"}"
                    ))
                }
            }
        }
    }

    fun openProPageChat(chatId: String) {
        if (chatId.isBlank()) return
        proActiveChatMessagesListener?.remove()
        _uiState.update { st ->
            st.copy(
                chat = st.chat.copy(
                    isShowingProDmInbox = true,
                    activeProChatId = chatId,
                    activeProChatMessages = emptyList(),
                    proChatErrorMessage = null
                )
            )
        }
        proActiveChatMessagesListener = Firebase.firestore
            .collection("pro_page_chats")
            .document(chatId)
            .collection("messages")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.ASCENDING)
            .limit(200)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.w("SamajViewModel", "pro chat messages listener warning: ${err.message}")
                    return@addSnapshotListener
                }
                val msgs = snap?.documents?.mapNotNull { doc ->
                    ProPageChatMessage(
                        id = doc.id,
                        chatId = chatId,
                        senderUid = doc.getString("senderUid").orEmpty(),
                        senderUsername = doc.getString("senderUsername").orEmpty(),
                        senderPageTitle = doc.getString("senderPageTitle").orEmpty(),
                        senderAvatarUrl = doc.getString("senderAvatarUrl").orEmpty(),
                        messageType = doc.getString("messageType").orEmpty().ifBlank { "TEXT" },
                        text = doc.getString("text").orEmpty(),
                        mediaUrl = doc.getString("mediaUrl").orEmpty(),
                        createdAtMillis = doc.getTimestamp("createdAt")?.toDate()?.time
                            ?: (doc.get("createdAtMillis") as? Number)?.toLong() ?: 0L
                    )
                }.orEmpty()
                _uiState.update { st ->
                    st.copy(chat = st.chat.copy(activeProChatMessages = msgs))
                }
            }
    }

    fun closeActiveProChat() {
        proActiveChatMessagesListener?.remove()
        proActiveChatMessagesListener = null
        _uiState.update { st ->
            st.copy(chat = st.chat.copy(activeProChatId = null, activeProChatMessages = emptyList()))
        }
    }

    fun sendProPageChatMessage(chatId: String, text: String, mediaUri: String? = null) {
        val uid = activeSignedInUid()
        if (uid.isBlank() || chatId.isBlank()) return
        val cleanText = text.trim()
        val cleanMedia = mediaUri?.trim().orEmpty()
        if (cleanText.isBlank() && cleanMedia.isBlank()) return

        val state = _uiState.value
        val myPro = state.myProfessionalPage
        val myHandle = myPro?.normalizedHandle?.ifBlank { "member_${uid.take(6)}" } ?: "member_${uid.take(6)}"
        val myTitle = myPro?.pageTitle?.ifBlank { "@$myHandle" } ?: "@$myHandle"
        val myAvatar = myPro?.pageAvatarUrl.orEmpty()
        val ctx = appContextRef

        viewModelScope.launch {
            var tempLocalFile: java.io.File? = null
            try {
                var finalMediaUrl = ""
                var messageType = "TEXT"
                if (cleanMedia.isNotBlank() && ctx != null) {
                    val uri = android.net.Uri.parse(cleanMedia)
                    val mime = runCatching { ctx.contentResolver.getType(uri) }.getOrNull().orEmpty()
                    val isVideo = mime.startsWith("video/", true) ||
                        com.example.ui.components.isVideoMediaUrl(cleanMedia, mime, ctx)
                    val ext = if (isVideo) {
                        when {
                            mime.contains("webm", true) -> "webm"
                            mime.contains("mov", true) || mime.contains("quicktime", true) -> "mov"
                            else -> "mp4"
                        }
                    } else {
                        when {
                            mime.contains("png", true) -> "png"
                            mime.contains("webp", true) -> "webp"
                            else -> "jpg"
                        }
                    }
                    messageType = if (isVideo) "VIDEO" else "IMAGE"

                    _uiState.update { st ->
                        st.copy(chat = st.chat.copy(isUploadingProChatMedia = true, proChatUploadProgress = 0.08f, proChatErrorMessage = null))
                    }

                    // Always copy selected media to local context.filesDir before uploading so streams never stall
                    val tempDir = java.io.File(ctx.filesDir, "pro_chat_temp").apply { mkdirs() }
                    val localCopy = java.io.File(tempDir, "dm_${System.currentTimeMillis()}.$ext")
                    tempLocalFile = localCopy
                    withContext(Dispatchers.IO) {
                        val input = ctx.contentResolver.openInputStream(uri)
                            ?: throw IllegalStateException("मीडिया फ़ाइल पढ़ी नहीं जा सकी।")
                        input.use { inS ->
                            java.io.FileOutputStream(localCopy).use { outS ->
                                val buf = ByteArray(64 * 1024)
                                while (true) {
                                    val read = inS.read(buf)
                                    if (read <= 0) break
                                    outS.write(buf, 0, read)
                                }
                                outS.flush()
                            }
                        }
                    }

                    val storage = com.google.firebase.storage.FirebaseStorage.getInstance()
                    storage.maxUploadRetryTimeMillis = 180_000L
                    val storageRef = storage.reference
                        .child("pro_chat_media/$chatId/${System.currentTimeMillis()}.$ext")
                    val contentType = if (isVideo) "video/$ext" else "image/$ext"
                    val metadata = com.google.firebase.storage.StorageMetadata.Builder()
                        .setContentType(contentType)
                        .build()
                    val uploadTask = storageRef.putFile(android.net.Uri.fromFile(localCopy), metadata)
                    uploadTask.addOnProgressListener { snap ->
                        val total = snap.totalByteCount
                        if (total > 0L) {
                            val pct = (0.1f + 0.85f * (snap.bytesTransferred.toFloat() / total.toFloat())).coerceIn(0.1f, 0.95f)
                            _uiState.update { st -> st.copy(chat = st.chat.copy(proChatUploadProgress = pct)) }
                        }
                    }
                    val uploadSnap = uploadTask.await()
                    if (uploadSnap.error != null) throw uploadSnap.error!!
                    finalMediaUrl = uploadSnap.storage.downloadUrl.await().toString()
                }

                val nowMs = System.currentTimeMillis()
                val msgId = "msg_${nowMs}"
                val msgPayload = hashMapOf<String, Any>(
                    "senderUid" to uid,
                    "senderUsername" to myHandle,
                    "senderPageTitle" to myTitle,
                    "senderAvatarUrl" to myAvatar,
                    "messageType" to messageType,
                    "text" to cleanText,
                    "mediaUrl" to finalMediaUrl,
                    "createdAtMillis" to nowMs,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                val db = Firebase.firestore
                db.collection("pro_page_chats")
                    .document(chatId)
                    .collection("messages")
                    .document(msgId)
                    .set(msgPayload)
                    .await()

                val preview = when {
                    cleanText.isNotBlank() -> cleanText.take(80)
                    messageType == "VIDEO" -> "🎥 वीडियो संदेश"
                    messageType == "IMAGE" -> "📸 फ़ोटो संदेश"
                    else -> "नया संदेश"
                }
                db.collection("pro_page_chats")
                    .document(chatId)
                    .update(
                        mapOf(
                            "lastMessageText" to preview,
                            "lastMessageType" to messageType,
                            "lastMessageAtMillis" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w("SamajViewModel", "sendProPageChatMessage error: ${t.message}")
                _uiState.update { st ->
                    st.copy(chat = st.chat.copy(proChatErrorMessage = "संदेश भेजने में त्रुटि: ${t.localizedMessage ?: "नेटवर्क जाँचें"}"))
                }
            } finally {
                // Always remove temporary local copy after upload finishes or fails
                tempLocalFile?.let { f -> runCatching { if (f.exists()) f.delete() } }
                _uiState.update { st ->
                    st.copy(chat = st.chat.copy(isUploadingProChatMedia = false, proChatUploadProgress = 0f))
                }
            }
        }
    }

    fun blockProPageChat(chatId: String) {
        val uid = activeSignedInUid()
        if (uid.isBlank() || chatId.isBlank()) return
        viewModelScope.launch {
            runCatching {
                Firebase.firestore.collection("pro_page_chats")
                    .document(chatId)
                    .update(
                        mapOf(
                            "isBlocked" to true,
                            "blockedByUid" to uid,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            }.onSuccess {
                _uiState.update { st ->
                    st.copy(chat = st.chat.copy(
                        proChatStatusMessage = "⛔ यह प्रोफ़ेशनल चैट ब्लॉक कर दी गई है।",
                        activeProChatId = null
                    ))
                }
            }
        }
    }

    fun adminVerifyUserFemalePrivacy(
        targetUid: String,
        approveGender: Boolean,
        blockFemaleAccess: Boolean,
        clearSpoofFlag: Boolean
    ) {
        if (!requireSuperAdminSession()) return
        if (targetUid.isBlank()) return
        val adminUid = activeSignedInUid()
        val nowMs = System.currentTimeMillis()
        viewModelScope.launch {
            runCatching {
                val updates = mutableMapOf<String, Any>(
                    "samajVerified" to approveGender,
                    "isVerified" to approveGender,
                    "isVerifiedMember" to approveGender,
                    "verificationStatus" to if (approveGender) "VERIFIED" else "UNVERIFIED",
                    "genderVerified" to approveGender,
                    "femalePrivacyBlocked" to blockFemaleAccess,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (approveGender) {
                    updates["verifiedAt"] = nowMs
                    updates["verifiedAtMillis"] = nowMs
                    updates["verifiedBy"] = adminUid
                    updates["verifiedByUid"] = adminUid
                }
                if (clearSpoofFlag) {
                    updates["deviceSpoofFlagged"] = false
                    updates["deviceSpoofReason"] = ""
                }
                val ctx = appContextRef ?: throw IllegalStateException("App context unavailable")
                val db = FirebaseSamajRepository.getFirestoreInstance(ctx)
                db.collection("users")
                    .document(targetUid)
                    .set(updates, SetOptions.merge())
                    .await()
                val memberRef = db.collection("members").document(targetUid)
                if (runCatching { memberRef.get().await().exists() }.getOrDefault(false)) {
                    val memberUpdates = mapOf<String, Any>(
                        "samajVerified" to approveGender,
                        "isVerified" to approveGender,
                        "isVerifiedMember" to approveGender,
                        "verificationStatus" to if (approveGender) "VERIFIED" else "UNVERIFIED",
                        "verifiedAtMillis" to if (approveGender) nowMs else 0L,
                        "verifiedByUid" to if (approveGender) adminUid else "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    runCatching { memberRef.set(memberUpdates, SetOptions.merge()).await() }
                }
            }.onSuccess {
                _uiState.update { st ->
                    val verStatus = if (approveGender) "VERIFIED" else "UNVERIFIED"
                    st.copy(
                        directory = st.directory.copy(
                            allMembers = st.directory.allMembers.map { m ->
                                if (m.uid == targetUid) {
                                    m.copy(
                                        isVerifiedMember = approveGender,
                                        verificationStatus = verStatus,
                                        verifiedAt = if (approveGender) nowMs else m.verifiedAt,
                                        verifiedBy = if (approveGender) adminUid else m.verifiedBy
                                    )
                                } else m
                            }
                        ),
                        statusBannerMessage = "✅ सदस्य महिला सुरक्षा सत्यापन स्थिति अपडेट हो गई!"
                    )
                }
            }.onFailure { err ->
                _uiState.update { st ->
                    st.copy(statusBannerMessage = "⚠️ अपडेट विफल: ${err.localizedMessage ?: "पुनः प्रयास करें"}")
                }
            }
        }
    }

    private fun rebuildModerationQueuesFromLatestSnapshots() {
        val suspendedList = mutableListOf<SuspendedUserAppealRecord>()
        val deletedList = mutableListOf<DeletedAccountRecoveryRecord>()
        val appealsByUid = latestAppealsByUid

        latestRawUsersForModeration.forEach { doc ->
            val docUid = doc.getString("uid")?.takeIf { it.isNotBlank() } ?: doc.id
            val fullName = doc.getString("fullName").orEmpty().ifBlank { "सदस्य" }
            val phone = doc.getString("publicPhoneIfAllowed").orEmpty()
                .ifBlank { doc.getString("phoneNumber").orEmpty() }
                .ifBlank { doc.getString("mobileNumber").orEmpty() }
                .ifBlank { doc.getString("phone").orEmpty() }
            val village = doc.getString("villageOrWard").orEmpty().ifBlank { doc.getString("areaName").orEmpty() }
            val district = doc.getString("district").orEmpty()
            val stateStr = doc.getString("state").orEmpty()
            val gotra = doc.getString("gotraOrLineage").orEmpty()
            val proProfile = doc.get("professionalProfile") as? Map<*, *>
            val username = (proProfile?.get("username") as? String).orEmpty()
            val acctStatus = doc.getString("accountStatus").orEmpty().trim().uppercase(Locale.ROOT)
            val isSusp = doc.getBoolean("isSuspended") == true || acctStatus == "SUSPENDED"
            val isDel = doc.getBoolean("isDeleted") == true || acctStatus == "DELETED"

            if (isDel) {
                val isVer = doc.getBoolean("samajVerified") == true ||
                    doc.getBoolean("isVerified") == true ||
                    doc.getString("verificationStatus")?.equals("VERIFIED", ignoreCase = true) == true
                deletedList.add(
                    DeletedAccountRecoveryRecord(
                        uid = docUid,
                        fullName = fullName,
                        phone = phone,
                        villageOrWard = village,
                        district = district,
                        state = stateStr,
                        gotra = gotra,
                        username = username,
                        deletedAt = (doc.get("deletedAt") as? Number)?.toLong() ?: 0L,
                        accountStatus = acctStatus.ifBlank { "DELETED" },
                        walletBalance = (doc.get("walletBalance") as? Number)?.toDouble() ?: 0.0,
                        isVerified = isVer
                    )
                )
            } else if (isSusp) {
                val appealMap = appealsByUid[docUid]
                val msg = (appealMap?.get("appealMessage") as? String)?.takeIf { it.isNotBlank() }
                    ?: doc.getString("appealMessage").orEmpty()
                val appealSt = (appealMap?.get("status") as? String)?.takeIf { it.isNotBlank() }
                    ?: doc.getString("appealStatus").orEmpty().ifBlank { "NONE" }
                val appealAt = ((appealMap?.get("appealSentAt") as? Number)?.toLong() ?: 0L)
                    .takeIf { it > 0L } ?: ((doc.get("appealSentAt") as? Number)?.toLong() ?: 0L)
                suspendedList.add(
                    SuspendedUserAppealRecord(
                        uid = docUid,
                        fullName = fullName,
                        phone = phone,
                        villageOrLocation = listOf(village, district, stateStr).filter { it.isNotBlank() }.joinToString(", "),
                        gotra = gotra,
                        username = username,
                        accountStatus = acctStatus.ifBlank { "SUSPENDED" },
                        isSuspended = true,
                        suspensionReason = doc.getString("suspensionReason").orEmpty(),
                        suspendedAt = (doc.get("suspendedAt") as? Number)?.toLong() ?: 0L,
                        appealMessage = msg,
                        appealStatus = appealSt.uppercase(Locale.ROOT),
                        appealSentAt = appealAt
                    )
                )
            }
        }

        val sortedSuspended = suspendedList.sortedWith(
            compareByDescending<SuspendedUserAppealRecord> { it.appealStatus == "PENDING" }
                .thenByDescending { it.appealSentAt }
                .thenByDescending { it.suspendedAt }
        )
        val sortedDeleted = deletedList.sortedByDescending { it.deletedAt }

        _uiState.update { st ->
            st.copy(
                adminControl = st.adminControl.copy(
                    suspendedUsersAndAppeals = sortedSuspended,
                    deletedAccountsForRecovery = sortedDeleted
                )
            )
        }
    }

    fun adminSuspendMemberAccount(memberUid: String, reason: String) {
        if (!requireSuperAdminSession()) return
        val cleanReason = reason.trim()
        if (memberUid.isBlank() || cleanReason.isBlank()) {
            _uiState.update { it.copy(statusBannerMessage = "⚠️ कृपया खाता सस्पेंड करने का स्पष्ट कारण लिखें।") }
            return
        }
        val repo = firebaseRepo ?: appContextRef?.let { FirebaseSamajRepository(it) } ?: return
        val adminUid = activeSignedInUid()
        viewModelScope.launch {
            repo.suspendUserAccount(memberUid, cleanReason, adminUid)
                .onSuccess {
                    _uiState.update { st ->
                        st.copy(
                            directory = st.directory.copy(
                                allMembers = st.directory.allMembers.filterNot { it.uid == memberUid }
                            ),
                            statusBannerMessage = "⛔ सदस्य का खाता सस्पेंड कर दिया गया है और कारण सेव हो गया है।"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { st ->
                        st.copy(statusBannerMessage = "⚠️ सस्पेंड विफल: ${err.localizedMessage ?: "पुनः प्रयास करें"}")
                    }
                }
        }
    }

    fun adminUnsuspendMemberAccount(memberUid: String) {
        if (!requireSuperAdminSession()) return
        if (memberUid.isBlank()) return
        val repo = firebaseRepo ?: appContextRef?.let { FirebaseSamajRepository(it) } ?: return
        val adminUid = activeSignedInUid()
        viewModelScope.launch {
            repo.unsuspendUserAccount(memberUid, adminUid)
                .onSuccess {
                    _uiState.update { st ->
                        st.copy(
                            adminControl = st.adminControl.copy(
                                suspendedUsersAndAppeals = st.adminControl.suspendedUsersAndAppeals.filterNot { it.uid == memberUid }
                            ),
                            statusBannerMessage = "✅ सस्पेंशन हटा दिया गया! सदस्य का खाता पुनः चालू हो गया है।"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { st ->
                        st.copy(statusBannerMessage = "⚠️ खाता चालू करने में त्रुटि: ${err.localizedMessage ?: "पुनः प्रयास करें"}")
                    }
                }
        }
    }

    fun adminSoftDeleteMemberAccount(memberUid: String) {
        if (!requireSuperAdminSession()) return
        if (memberUid.isBlank()) return
        val repo = firebaseRepo ?: appContextRef?.let { FirebaseSamajRepository(it) } ?: return
        val adminUid = activeSignedInUid()
        viewModelScope.launch {
            repo.softDeleteUserAccount(memberUid, adminUid)
                .onSuccess {
                    _uiState.update { st ->
                        st.copy(
                            directory = st.directory.copy(
                                allMembers = st.directory.allMembers.filterNot { it.uid == memberUid }
                            ),
                            statusBannerMessage = "🗑️ खाता सॉफ्ट-डिलीट हो गया। आप इसे 'डिलीट खाते व रिकवरी' टैब से कभी भी रिकवर कर सकते हैं।"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { st ->
                        st.copy(statusBannerMessage = "⚠️ सॉफ्ट-डिलीट विफल: ${err.localizedMessage ?: "पुनः प्रयास करें"}")
                    }
                }
        }
    }

    fun adminRecoverDeletedAccount(memberUid: String) {
        if (!requireSuperAdminSession()) return
        if (memberUid.isBlank()) return
        val repo = firebaseRepo ?: appContextRef?.let { FirebaseSamajRepository(it) } ?: return
        val adminUid = activeSignedInUid()
        viewModelScope.launch {
            repo.recoverDeletedUserAccount(memberUid, adminUid)
                .onSuccess {
                    _uiState.update { st ->
                        st.copy(
                            adminControl = st.adminControl.copy(
                                deletedAccountsForRecovery = st.adminControl.deletedAccountsForRecovery.filterNot { it.uid == memberUid }
                            ),
                            statusBannerMessage = "✅ खाता सफलतापूर्वक रिकवर कर दिया गया! सभी प्रोफ़ाइल, वॉलेट व सत्यापन डेटा सुरक्षित है।"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { st ->
                        st.copy(statusBannerMessage = "⚠️ रिकवरी विफल: ${err.localizedMessage ?: "पुनः प्रयास करें"}")
                    }
                }
        }
    }

    fun submitCurrentUserSuspensionAppeal(rawMessage: String) {
        val uid = activeSignedInUid().ifBlank { _uiState.value.currentUser.uid }
        val cleanMsg = rawMessage.trim()
        if (uid.isBlank() || cleanMsg.isBlank()) {
            _uiState.update {
                it.copy(
                    auth = it.auth.copy(
                        appealStatusNotice = "कृपया अपना अनुरोध संदेश लिखें।"
                    )
                )
            }
            return
        }
        val repo = firebaseRepo ?: appContextRef?.let { FirebaseSamajRepository(it) } ?: return
        val fullName = _uiState.value.currentUser.fullName.ifBlank { "समाज सदस्य" }
        val phone = _uiState.value.currentUser.publicPhoneIfAllowed
        _uiState.update {
            it.copy(
                auth = it.auth.copy(
                    isSubmittingAppeal = true,
                    appealStatusNotice = null
                )
            )
        }
        viewModelScope.launch {
            repo.submitSuspensionAppeal(uid, cleanMsg, fullName, phone)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            auth = it.auth.copy(
                                isSubmittingAppeal = false,
                                appealMessage = cleanMsg,
                                appealStatus = "PENDING",
                                appealSentAt = System.currentTimeMillis(),
                                appealStatusNotice = "✅ आपका अनुरोध सुपर एडमिन को भेज दिया गया है। समीक्षा के बाद आपका खाता पुनः चालू किया जा सकता है।"
                            )
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            auth = it.auth.copy(
                                isSubmittingAppeal = false,
                                appealStatusNotice = "⚠️ संदेश भेजने में समस्या: ${err.localizedMessage ?: "पुनः प्रयास करें"}"
                            )
                        )
                    }
                }
        }
    }
}





