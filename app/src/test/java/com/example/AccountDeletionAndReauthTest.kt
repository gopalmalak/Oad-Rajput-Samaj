package com.example

import android.content.Context
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.AccountDeletionGateway
import com.example.data.FirebaseSamajRepository
import com.example.model.AccountDeletionUiState
import com.example.ui.components.AccountReauthPromptDialog
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.SamajViewModel
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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
class AccountDeletionAndReauthTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    @Test
    fun `account deletion gateway cleans posts reels storage core docs before auth delete`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = FirebaseSamajRepository(context)
        val executionOrder = mutableListOf<String>()

        val fakeGateway = object : AccountDeletionGateway {
            override suspend fun deleteUserPosts(uid: String): Int {
                executionOrder += "posts:$uid"
                return 3
            }

            override suspend fun deleteUserReels(uid: String): Int {
                executionOrder += "reels:$uid"
                return 2
            }

            override suspend fun deleteUserStorageMedia(uid: String): Int {
                executionOrder += "storage:$uid"
                return 4
            }

            override suspend fun deleteCoreUserDocuments(uid: String): Int {
                executionOrder += "core:$uid"
                return 3
            }

            override suspend fun deleteFirebaseAuthUser(uid: String): Boolean {
                executionOrder += "auth:$uid"
                return true
            }
        }

        val result = repo.executeAccountDeletionWithGateway("user_uid_101", fakeGateway)
        assertTrue(result.isSuccess)
        val report = result.getOrThrow()
        assertEquals(3, report.deletedPostsCount)
        assertEquals(2, report.deletedReelsCount)
        assertEquals(4, report.deletedStorageFilesCount)
        assertEquals(3, report.deletedCoreDocsCount)
        assertTrue(report.authDeleted)
        assertEquals(
            listOf(
                "posts:user_uid_101",
                "reels:user_uid_101",
                "storage:user_uid_101",
                "core:user_uid_101",
                "auth:user_uid_101"
            ),
            executionOrder
        )
    }

    @Test
    fun `recent login required exception is propagated and triggers reauth prompt in viewmodel`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = FirebaseSamajRepository(context)

        val reauthGateway = object : AccountDeletionGateway {
            override suspend fun deleteUserPosts(uid: String): Int = 1
            override suspend fun deleteUserReels(uid: String): Int = 1
            override suspend fun deleteUserStorageMedia(uid: String): Int = 2
            override suspend fun deleteCoreUserDocuments(uid: String): Int = 3
            override suspend fun deleteFirebaseAuthUser(uid: String): Boolean {
                throw FirebaseAuthRecentLoginRequiredException(
                    "ERROR_REQUIRES_RECENT_LOGIN",
                    "This operation is sensitive and requires recent authentication."
                )
            }
        }

        val result = repo.executeAccountDeletionWithGateway("user_uid_202", reauthGateway)
        assertTrue(result.isFailure)
        val ex = result.exceptionOrNull()
        assertTrue(ex is FirebaseAuthRecentLoginRequiredException)

        val vm = SamajViewModel()
        assertTrue(vm.isRecentLoginRequiredThrowable(ex))
        assertTrue(vm.isRecentLoginRequiredThrowable(RuntimeException("wrapped", ex)))

        vm.applyAccountDeletionFailureState(
            throwable = ex,
            providerIds = listOf("google.com", "phone"),
            fallbackPhone = "+919876543210"
        )
        val deletionState = vm.uiState.value.accountDeletion
        assertTrue(deletionState.showReauthDialog)
        assertFalse(deletionState.isDeletingAccount)
        assertEquals("9876543210", deletionState.reauthPhoneInput)
        assertEquals(listOf("google.com", "phone"), deletionState.providerIds)

        vm.verifyReauthOtpAndDeleteAccount("12")
        assertTrue(vm.uiState.value.accountDeletion.reauthErrorHindi?.contains("OTP") == true)

        vm.dismissAccountReauthDialog()
        assertFalse(vm.uiState.value.accountDeletion.showReauthDialog)
        assertNull(vm.uiState.value.accountDeletion.reauthErrorHindi)
    }

    @Test
    fun `blank uid returns failure without calling gateway`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = FirebaseSamajRepository(context)
        var called = false

        val result = repo.executeAccountDeletionWithGateway(
            "   ",
            object : AccountDeletionGateway {
                override suspend fun deleteUserPosts(uid: String): Int {
                    called = true
                    return 0
                }
                override suspend fun deleteUserReels(uid: String): Int = 0
                override suspend fun deleteUserStorageMedia(uid: String): Int = 0
                override suspend fun deleteCoreUserDocuments(uid: String): Int = 0
                override suspend fun deleteFirebaseAuthUser(uid: String): Boolean = false
            }
        )
        assertTrue(result.isFailure)
        assertFalse(called)
    }

    @Test
    fun `account reauth prompt dialog renders google phone password options and cancel works`() {
        var cancelled = false
        val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        controller.get().setContent {
            MyApplicationTheme {
                AccountReauthPromptDialog(
                    state = AccountDeletionUiState(
                        showReauthDialog = true,
                        reauthReasonHindi = "कृपया अपनी पहचान पुनः सत्यापित करें।",
                        reauthErrorHindi = "परीक्षण त्रुटि संदेश",
                        reauthPhoneInput = "9876543210",
                        isReauthOtpSent = true,
                        reauthVerificationId = "verif_123",
                        providerIds = listOf("google.com", "phone", "password")
                    ),
                    defaultEmail = "member@example.com",
                    onReauthWithGoogleIdToken = {},
                    onSendPhoneOtp = { _, _ -> },
                    onVerifyPhoneOtp = {},
                    onReauthWithEmailPassword = { _, _ -> },
                    onError = {},
                    onDismiss = { cancelled = true }
                )
            }
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("account_reauth_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("reauth_error_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("reauth_google_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("reauth_send_otp_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("reauth_verify_otp_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("reauth_email_password_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("reauth_cancel_button").performScrollTo().performClick()

        composeRule.waitForIdle()
        assertTrue(cancelled)
        controller.pause().stop().destroy()
    }
}
