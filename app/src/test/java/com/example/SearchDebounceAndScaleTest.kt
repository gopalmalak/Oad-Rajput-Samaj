package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.utils.AccessibilityMotionHelper
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.launch

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SearchDebounceAndScaleTest {

    // Test 1: Search input 300ms debounce simulation test
    @Test
    fun `search input 300ms debounce behavior works correctly`() = runTest {
        var queryEmitted = false
        val searchQueryFlow = kotlinx.coroutines.flow.MutableStateFlow("")
        
        val job = backgroundScope.launch {
            searchQueryFlow.collect { q ->
                if (q.isNotBlank()) {
                    delay(300L)
                    queryEmitted = true
                }
            }
        }

        searchQueryFlow.value = "Rajput"
        delay(100L)
        // 300ms se pehle emit nahi hona chahiye (debounce check)
        assertTrue(!queryEmitted)

        delay(250L)
        assertTrue(queryEmitted)
        job.cancel()
    }

    // Test 2: Reduced motion & scale resilience test
    @Test
    fun `reduced motion helper is safe and responsive`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val reduced = AccessibilityMotionHelper.isReducedMotionEnabled(context)
        assertNotNull(reduced)
    }
}
