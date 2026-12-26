package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.components.AdMobConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AdMobConfigTest {

    @Test
    fun `admob app id and ad unit ids resolve accurately from strings`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        assertEquals(
            "ca-app-pub-4698236314295289~8792021865",
            context.getString(R.string.admob_app_id)
        )
        assertEquals(
            "ca-app-pub-4698236314295289/3477657995",
            AdMobConfig.resolveBannerAdUnitId(context)
        )
        assertEquals(
            "ca-app-pub-4698236314295289/3477657995",
            AdMobConfig.resolveSecondaryBannerAdUnitId(context)
        )
        assertEquals(
            "ca-app-pub-4698236314295289/6418780987",
            AdMobConfig.resolveInterstitialAdUnitId(context)
        )
    }

    @Test
    fun `ad unit id validator rejects placeholders and accepts real units`() {
        assertTrue(AdMobConfig.isValidAdUnitId("ca-app-pub-4698236314295289/6418780987"))
        assertTrue(AdMobConfig.isValidAdUnitId("ca-app-pub-4698236314295289/2550679006"))
        assertFalse(AdMobConfig.isValidAdUnitId(""))
        assertFalse(AdMobConfig.isValidAdUnitId("[YAHAN_TEESRI_AD_UNIT_ID_DALEN]"))
        assertFalse(AdMobConfig.isValidAdUnitId("ca-app-pub-XXXXXXXXXXXXXXXX/ZZZZZZZZZZ"))
    }
}
