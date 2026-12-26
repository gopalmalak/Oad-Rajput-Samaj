package com.example

import android.content.Context
import android.os.Looper
import androidx.activity.compose.setContent
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.model.PayoutRequestStatus
import com.example.model.ReferralConfig
import com.example.model.ReferralMemberRecord
import com.example.model.ReferralPayoutRequest
import com.example.model.ReferralSettings
import com.example.model.formatWholeOrDecimalInr
import com.example.ui.screens.OptionalReferralCodePromptDialog
import com.example.ui.screens.ReferAndEarnScreenDialog
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ReferralEarnState
import com.example.viewmodel.SamajUiState
import com.example.viewmodel.SamajViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppLaunchAndCrashAuditTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    @Test
    fun `application and main activity launch cleanly without crashing`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java)
        val activity = controller.create().start().resume().visible().get()
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertNotNull(activity)
        assertFalse(activity.isFinishing)

        // Exercise pause/stop/resume lifecycle (tests foreground timer + memory trim)
        controller.pause()
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        controller.resume()
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        controller.pause().stop().destroy()
        Shadows.shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun `samaj viewmodel initializes and foreground timer works safely`() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val vm = SamajViewModel()
        vm.syncWithRepository(ctx)
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Ensure foreground resume/pause doesn't crash even when signed out
        vm.onAppForegroundResumed()
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        vm.onAppForegroundResumed() // idempotent duplicate resume
        vm.onAppForegroundPaused()
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        assertFalse(vm.uiState.value.isForegroundTimerRunning)
        assertTrue(vm.uiState.value.effectiveMyReferralCode.isNotBlank())
    }

    @Test
    fun `referral config helpers handle edge cases safely`() {
        val code = ReferralConfig.generateUniqueReferralCode("uid_test_123")
        assertTrue("Expected OAD+5 chars, got $code", ReferralConfig.isStandardGeneratedCode(code))
        assertEquals(
            "https://play.google.com/store/apps/details?id=com.aistudio.oadrajputsamaj.kxmzpq&referrer=ref%3D$code",
            ReferralConfig.buildPlayStoreReferralUrl(code)
        )
        assertEquals(code, ReferralConfig.extractRefCodeFromReferrerString("ref%3D$code"))
        assertEquals(code, ReferralConfig.extractRefCodeFromReferrerString("utm_source=wa&ref=$code"))
        assertEquals("", ReferralConfig.extractRefCodeFromReferrerString(null))
        assertEquals("", ReferralConfig.extractRefCodeFromReferrerString(""))
        assertEquals("00:00:00", ReferralConfig.formatSecondsAsHhMmSs(-10L))
        assertEquals("01:02:03", ReferralConfig.formatSecondsAsHhMmSs(3723L))
        assertEquals("₹5", formatWholeOrDecimalInr(5.0))
        assertEquals("₹1.50", formatWholeOrDecimalInr(1.5))

        val settings = ReferralSettings()
        val msg = ReferralConfig.buildPlayStoreShareMessageHindi(code, settings)
        assertTrue(msg.contains(ReferralConfig.buildPlayStoreReferralUrl(code)))
        assertTrue(msg.contains("₹5"))
        assertTrue(msg.contains("₹10"))
    }

    @Test
    fun `refer and earn screen dialog renders cleanly with real data`() {
        val settings = ReferralSettings(
            stage1RewardAmount = 5.0,
            stage2BonusAmount = 10.0,
            requiredActiveDays = 10,
            requiredReferralActiveMinutes = 120,
            timeEarningRatePerHour = 1.50,
            maxPaidMinutesPerDay = 60,
            minWithdrawalAmount = 200.0
        )
        val member = ReferralMemberRecord(
            referredUid = "u1",
            referredName = "रमेश राजपूत",
            referredLocation = "अहमदाबाद",
            profileCompleted = true,
            profileCompletedRewarded = true,
            activeDates = listOf("2026-12-01", "2026-12-02", "2026-12-03"),
            totalActiveMinutes = 75,
            totalActiveSeconds = 4500L,
            stage1AmountCredited = 5.0
        )
        val payout = ReferralPayoutRequest(
            id = "p1",
            userUid = "me",
            userName = "गोपाल",
            upiId = "test@okaxis",
            accountHolderName = "Gopal",
            amountInr = 210.0,
            referralPortionInr = 180.0,
            timeUsagePortionInr = 30.0,
            status = PayoutRequestStatus.PENDING.name,
            requestedAtMillis = System.currentTimeMillis()
        )

        val controller = Robolectric.buildActivity(androidx.activity.ComponentActivity::class.java).setup()
        controller.get().setContent {
            MyApplicationTheme {
                ReferAndEarnScreenDialog(
                    userName = "गोपाल राजपूत",
                    referralCode = "OADAB234",
                    referredByCode = "",
                    referralWalletBalance = 180.0,
                    referralTotalEarnedInr = 180.0,
                    referralTotalWithdrawnInr = 0.0,
                    myActiveDaysCount = 5,
                    settings = settings,
                    referredMembers = listOf(member),
                    payoutRequests = listOf(payout),
                    isSubmittingPayout = false,
                    isApplyingReferralCode = false,
                    statusMessage = "सफल",
                    errorMessage = null,
                    todayActiveSeconds = 1865L,
                    todayPaidSeconds = 1800L,
                    myTenDayActiveMinutes = 140,
                    myTotalActiveMinutes = 200,
                    timeUsageWalletBalance = 30.0,
                    timeUsageTotalEarnedInr = 30.0,
                    todayTimeEarningEstimateInr = 0.78,
                    isForegroundTimerRunning = true,
                    onShareWhatsAppOrSystem = { _, _ -> },
                    onOpenPlayStore = {},
                    onApplyManualReferralCode = {},
                    onSubmitReferralPayout = { _, _, _ -> },
                    onRefresh = {},
                    onDismiss = {}
                )
            }
        }
        composeRule.waitForIdle()
        controller.pause().stop().destroy()
    }

    @Test
    fun `optional referral code dialog renders cleanly`() {
        val controller = Robolectric.buildActivity(androidx.activity.ComponentActivity::class.java).setup()
        controller.get().setContent {
            MyApplicationTheme {
                OptionalReferralCodePromptDialog(
                    isApplying = false,
                    errorMessage = null,
                    onApplyCode = {},
                    onSkip = {}
                )
            }
        }
        composeRule.waitForIdle()
        controller.pause().stop().destroy()
    }

    @Test
    fun `referral state and payout breakdown calculations are safe`() {
        val state = SamajUiState(
            referral = ReferralEarnState(
                referralSettings = ReferralSettings(),
                referralWalletBalance = 150.0,
                timeUsageWalletBalance = 55.0,
                adminAllReferrals = listOf(
                    ReferralMemberRecord(
                        referredUid = "ref_u1",
                        referredName = "अमित ओड",
                        referrerUid = "owner_1",
                        profileCompleted = true,
                        activeDates = listOf("2026-12-20", "2026-12-21"),
                        totalActiveMinutes = 45,
                        totalActiveSeconds = 2700L
                    )
                ),
                adminReferralPayoutRequests = listOf(
                    ReferralPayoutRequest(
                        id = "rp1",
                        userUid = "ref_u1",
                        userName = "अमित ओड",
                        upiId = "amit@ybl",
                        accountHolderName = "Amit Oad",
                        amountInr = 205.0,
                        referralPortionInr = 150.0,
                        timeUsagePortionInr = 55.0,
                        status = "PENDING",
                        requestedAtMillis = System.currentTimeMillis()
                    )
                )
            )
        )
        assertEquals(205.0, state.combinedEarningsWalletBalance, 0.001)
        assertTrue(state.canWithdrawReferral)
        assertEquals(45, state.totalAdminReferralActiveMinutes)
        assertEquals(1, state.pendingReferralPayoutRequestsCount)
    }
}
