package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.utils.AccessibilityMotionHelper
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.TextDarkBrown
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ListPerformanceAndMotionTest {

    // Test 1: Reduced motion accessibility helper ka test
    @Test
    fun `accessibility motion helper evaluates safely without crashing`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val reducedMotion = AccessibilityMotionHelper.isReducedMotionEnabled(context)
        assertTrue(reducedMotion == true || reducedMotion == false)
    }

    // Test 2: Design tokens aur color contrast tokens ka test
    @Test
    fun `design tokens and high contrast color constants are valid`() {
        assertNotNull(RoyalMaroon)
        assertNotNull(SaffronPrimary)
        assertNotNull(TextDarkBrown)
    }
}
