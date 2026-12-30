package com.example

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.example.data.PendingReelUploadItem
import com.example.data.ReelUploadQueueManager
import com.example.data.ReelUploadStatus
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ReelUploadResilienceTest {

    // Test 1: Exponential backoff aur jitter retry helper ka test
    @Test
    fun `exponential backoff and jitter retry handles transient network errors safely`() = runTest {
        var attempts = 0
        val result = ReelUploadQueueManager.executeWithExponentialBackoff(
            maxRetries = 3,
            initialDelayMs = 10L,
            maxDelayMs = 50L,
            shouldRetry = { it is IOException },
            onRetryScheduled = { attempt, delayMs, _ ->
                attempts = attempt
                assertTrue(delayMs >= 10L)
            },
            block = { attempt ->
                if (attempt < 2) {
                    throw IOException("Transient network error")
                }
                "success_after_${attempt}_attempts"
            }
        )
        assertEquals("success_after_2_attempts", result)
        assertEquals(2, attempts)
    }

    // Test 2: Failed upload dead-letter queue (DLQ) / readable failed queue management test
    @Test
    fun `failed upload items persist in queue with error message and can be discarded safely`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val uploadId = "test_upload_dlq_101"
        val tempSource = File(context.cacheDir, "source_video.mp4").apply {
            parentFile?.mkdirs()
            writeText("fake video bytes for testing")
        }

        val stagedPair = ReelUploadQueueManager.copyAndValidatePickedVideo(
            context = context,
            sourceUri = Uri.fromFile(tempSource),
            uploadId = uploadId
        ).getOrThrow()

        val stagedFile = stagedPair.first
        assertTrue(stagedFile.exists())

        val item = PendingReelUploadItem(
            id = uploadId,
            ownerUid = "user_uid_101",
            localFilePath = stagedFile.absolutePath,
            title = "Oad Samaj Test Reel",
            status = ReelUploadStatus.PENDING
        )

        // Queue mein item upsert karein
        ReelUploadQueueManager.upsertItem(context, item)
        var loadedItem = ReelUploadQueueManager.getItem(context, uploadId)
        assertNotNull(loadedItem)
        assertEquals(ReelUploadStatus.PENDING, loadedItem?.status)

        // Mark failed (Dead-letter queue / readable failed queue simulation)
        val testErrMsg = "Upload fail hua: Network timeout (-13010)"
        ReelUploadQueueManager.markFailed(context, uploadId, testErrMsg, incrementRetry = true)

        loadedItem = ReelUploadQueueManager.getItem(context, uploadId)
        assertNotNull(loadedItem)
        assertEquals(ReelUploadStatus.FAILED, loadedItem?.status)
        assertEquals(testErrMsg, loadedItem?.errorMessage)
        assertEquals(1, loadedItem?.retryCount)

        // Discard item test (Cleanup local file and queue entry)
        ReelUploadQueueManager.discardItem(context, uploadId)
        val finalItem = ReelUploadQueueManager.getItem(context, uploadId)
        assertTrue(finalItem == null || finalItem.status == ReelUploadStatus.COMPLETED)
        assertFalse(stagedFile.exists())
    }

    // Test 3: Auth session refresh / -13020 error classification test
    @Test
    fun `auth and storage error classification correctly identifies non retryable auth errors`() {
        val authError = RuntimeException("User is not authenticated (-13020)")
        assertFalse(ReelUploadQueueManager.isRetryableStorageOrNetworkError(authError))

        val networkError = IOException("Socket timeout while uploading chunk")
        assertTrue(ReelUploadQueueManager.isRetryableStorageOrNetworkError(networkError))
    }
}
