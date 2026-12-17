package com.example

import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.example.billing.BlueTickBillingManager
import com.example.model.AppLanguage
import com.example.model.AppVersionControlConfig
import com.example.model.SamajLocalization
import com.example.model.SamajRepository
import com.example.ui.components.AdMobConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StartupResilienceTest {

    @Test
    fun `legacy type-mismatched shared preferences never crash language or repository startup`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Simulate corrupted/legacy preferences where boolean keys hold strings and JSON payloads are malformed
        context.getSharedPreferences("oad_rajput_samaj_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("selected_app_language_code", "unknown_legacy_code")
            .apply()

        assertEquals(AppLanguage.HINDI, SamajLocalization.loadSavedLanguage(context))

        val repoPrefs = context.getSharedPreferences("oad_rajput_samaj_repository_v1", Context.MODE_PRIVATE)
        repoPrefs.edit()
            .clear()
            .putString("user_active_donor", "true")
            .putInt("user_donor_allow_call", 0)
            .putString("blood_donors_json", "{corrupted-json-payload")
            .putString("matrimony_profiles_json", "not-an-array")
            .apply()

        SamajRepository.initPersistence(context)
        assertTrue(SamajRepository.isCurrentUserActiveDonorFlow.value)
        assertFalse(SamajRepository.currentUserAllowBloodCallFlow.value)
    }

    @Test
    fun `blue tick billing manager constructs and handles non-play environments safely`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = BlueTickBillingManager(
            context = context,
            onPurchaseReadyForVerification = {}
        )
        manager.connectAndQuery(listOf("blue_tick_membership"))
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        manager.release()
    }

    @Test
    fun `admob config prepares cache directories and dispatches init safely`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        AdMobConfig.prepareWebViewCacheDirectories(context)
        AdMobConfig.initializeSdkSafely(context)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun `version control defaults stay aligned with release version 17 and 1_0_17`() {
        val defaults = AppVersionControlConfig()
        assertEquals(17, BuildConfig.VERSION_CODE)
        assertEquals("1.0.17", BuildConfig.VERSION_NAME)
        assertEquals(BuildConfig.VERSION_CODE, defaults.currentClientVersionCode)
        assertEquals(BuildConfig.VERSION_NAME, defaults.latestPlayStoreVersionName)
    }
}
