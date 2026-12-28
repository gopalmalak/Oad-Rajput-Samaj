package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.SamajApplication
import com.example.model.SocialReel
import com.example.notifications.SamajNotificationHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * WorkManager background worker that uploads persisted Reel videos from
 * `filesDir/reel_uploads/` to Firebase Storage + Firestore.
 * Keeps the local video copy on failure so the user can retry without re-picking from gallery.
 */
class ReelUploadWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val uploadId = inputData.getString(ReelUploadQueueManager.KEY_INPUT_UPLOAD_ID).orEmpty().trim()
        if (uploadId.isBlank()) {
            return@withContext Result.failure()
        }

        val item = ReelUploadQueueManager.getItem(applicationContext, uploadId)
            ?: return@withContext Result.success()

        val localFile = item.resolveSafeLocalFile(applicationContext)
        if (localFile == null || !localFile.exists() || localFile.length() <= 0L) {
            // अनाथ/गायब लोकल फाइल वाली stale एंट्री को कतार से साफ़ करें ताकि झूठा Retry कार्ड न दिखे
            ReelUploadQueueManager.markCompletedAndCleanupMatching(
                context = applicationContext,
                uploadId = uploadId,
                draftId = item.draftId.ifBlank { item.id },
                deleteLocalFile = false,
                clearOwnerStaleFailures = false,
                emitCompletionEvent = false
            )
            Log.w(TAG, "Removed stale queued reel with missing local file: $uploadId")
            return@withContext Result.failure()
        }

        if (!SamajApplication.ensureFirebaseInitialized(applicationContext)) {
            ReelUploadQueueManager.markFailed(
                applicationContext,
                uploadId,
                "Firebase प्रारंभ नहीं हो सका। इंटरनेट जाँचकर पुनः प्रयास करें।"
            )
            return@withContext if (runAttemptCount < MAX_AUTO_RETRIES) Result.retry() else Result.failure()
        }

        val activeUid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull().orEmpty()
        val uid = activeUid.ifBlank { item.ownerUid }
        if (uid.isBlank() || (activeUid.isNotBlank() && item.ownerUid.isNotBlank() && activeUid != item.ownerUid)) {
            ReelUploadQueueManager.markFailed(
                applicationContext,
                uploadId,
                "अपलोड पूरा करने के लिए कृपया उसी खाते से साइन-इन करें।"
            )
            return@withContext Result.failure()
        }

        ReelUploadQueueManager.markUploading(applicationContext, uploadId)

        return@withContext try {
            val storage = FirebaseStorage.getInstance().apply {
                maxUploadRetryTimeMillis = 180_000L
            }
            val safeExt = item.ext.lowercase().takeIf { it in setOf("mp4", "webm", "mov", "3gp") } ?: "mp4"
            val storagePath = "reels/$uid/${item.id}.mp4"
            val videoRef = storage.reference.child(storagePath)
            val metadata = StorageMetadata.Builder()
                .setContentType(item.mimeType.ifBlank { "video/mp4" })
                .build()

            val uploadSnap = videoRef.putFile(Uri.fromFile(localFile), metadata).await()
            uploadSnap.error?.let { throw it }
            if (uploadSnap.totalByteCount > 0L && uploadSnap.bytesTransferred < uploadSnap.totalByteCount) {
                throw IllegalStateException("वीडियो अपलोड अधूरा रह गया।")
            }
            val downloadUrl = uploadSnap.storage.downloadUrl.await().toString().trim()
            if (!downloadUrl.startsWith("https://", ignoreCase = true) ||
                !ReelUploadQueueManager.isValidPlayableReelUrl(downloadUrl)
            ) {
                throw IllegalStateException("वीडियो का वैध https:// लिंक प्राप्त नहीं हुआ।")
            }

            // पहले फ्रेम से थंबनेल बनाकर अपलोड करें (थंबनेल फेल होने पर भी रील अपलोड नहीं रुकेगा)
            val thumbnailUrl = ReelUploadQueueManager.extractAndUploadReelThumbnail(
                videoFile = localFile,
                uid = uid,
                reelId = item.id
            )

            if (item.isOfficialAnnouncement) {
                val db = FirebaseSamajRepository.getFirestoreInstance(applicationContext)
                val locationMarker = if (item.isPinnedTop) "${item.authorLocation} • PINNED" else item.authorLocation
                val reelData = hashMapOf<String, Any>(
                    "uid" to uid,
                    "ownerUid" to uid,
                    "visibility" to "PUBLIC",
                    "status" to "ready",
                    "authorName" to item.authorName.ifBlank { "@oadrajputsamajapp" },
                    "authorUsername" to "@oadrajputsamajapp",
                    "authorLocation" to locationMarker.ifBlank { "@oadrajputsamajapp" },
                    "isOfficialAnnouncement" to true,
                    "isPinnedTop" to item.isPinnedTop,
                    "isBlueTickVerified" to true,
                    "title" to item.title.ifBlank { "ओड राजपूत समाज रील" },
                    "caption" to item.caption,
                    "reelTitleHindi" to item.title.ifBlank { "ओड राजपूत समाज रील" },
                    "captionHindi" to item.caption,
                    "audioTrackName" to item.audioTrack.ifBlank { "ओरिजिनल ऑडियो" },
                    "mediaUrl" to downloadUrl,
                    "videoUrl" to downloadUrl,
                    "thumbnailUrl" to thumbnailUrl,
                    "mediaType" to "VIDEO",
                    "visualThemeId" to item.visualThemeId,
                    "useMaaJasmaPhoto" to false,
                    "likesCount" to 0,
                    "likedByUids" to emptyList<String>(),
                    "viewsCount" to 0,
                    "comments" to emptyList<Map<String, Any>>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                db.collection("reels").document(item.id).set(reelData).await()
                val notifId = "off_notif_${item.id}"
                val notifPayload = hashMapOf<String, Any>(
                    "targetId" to item.id,
                    "mediaType" to "REEL",
                    "title" to item.title.ifBlank { "ओड राजपूत समाज रील" },
                    "message" to item.caption.take(240),
                    "authorName" to item.authorName.ifBlank { "@oadrajputsamajapp" },
                    "authorUsername" to "@oadrajputsamajapp",
                    "isBlueTickVerified" to true,
                    "isPinnedTop" to item.isPinnedTop,
                    "topic" to SamajNotificationHelper.TOPIC_ALL_SAMAJ_MEMBERS,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                db.collection("official_notifications").document(notifId).set(notifPayload).await()
            } else {
                val repo = FirebaseSamajRepository(applicationContext)
                val reel = SocialReel(
                    id = item.id,
                    authorId = uid,
                    authorName = item.authorName.ifBlank { "सदस्य" },
                    authorLocation = item.authorLocation,
                    avatarStyleId = item.avatarStyleId,
                    reelTitleHindi = item.title.ifBlank { "समाज रील" },
                    captionHindi = item.caption,
                    audioTrackName = item.audioTrack.ifBlank { "ओरिजिनल ऑडियो" },
                    viewsCount = 1,
                    viewsLabel = "1 व्यू",
                    likesCount = 0,
                    mediaUrl = downloadUrl,
                    videoUrl = downloadUrl,
                    thumbnailUrl = thumbnailUrl,
                    mediaType = "VIDEO",
                    visualThemeId = item.visualThemeId,
                    useMaaJasmaPhoto = false,
                    mediaFilterId = item.mediaFilterId,
                    overlayText = item.overlayText,
                    overlayEmoji = item.overlayEmoji,
                    overlayTextColorHex = item.overlayTextColorHex,
                    overlayPosition = item.overlayPosition,
                    audioArtistName = item.audioArtistName,
                    audioPreviewUrl = item.audioPreviewUrl,
                    audioArtworkUrl = item.audioArtworkUrl,
                    status = "ready"
                )
                val createRes = repo.createReel(
                    uid = uid,
                    reel = reel,
                    mediaUrl = downloadUrl,
                    mediaType = "VIDEO",
                    thumbnailUrl = thumbnailUrl
                )
                if (createRes.isFailure) {
                    throw (createRes.exceptionOrNull()
                        ?: IllegalStateException("Firestore में रील सेव नहीं हो सकी।"))
                }
            }

            // अपलोड + Firestore पुष्टि होने पर uploadId, draftId, localFilePath और title+timestamp मैच वाली सभी एंट्री साफ़ करें
            ReelUploadQueueManager.markCompletedAndCleanupMatching(
                context = applicationContext,
                uploadId = uploadId,
                draftId = item.draftId.ifBlank { item.id },
                localFilePath = localFile.canonicalPath,
                ownerUid = uid,
                title = item.title,
                caption = item.caption,
                eventTimestampMillis = item.createdAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis(),
                deleteLocalFile = true,
                clearOwnerStaleFailures = true,
                emitCompletionEvent = true
            )
            Log.i(TAG, "Background reel upload succeeded: $uploadId")
            Result.success()
        } catch (t: Throwable) {
            val errMsg = t.localizedMessage?.takeIf { it.isNotBlank() }
                ?: "नेटवर्क बाधित हुआ — स्थानीय कॉपी सुरक्षित है, कृपया पुनः प्रयास करें।"
            Log.w(TAG, "Background reel upload failed (attempt=${runAttemptCount + 1}): $errMsg")
            ReelUploadQueueManager.markFailed(
                context = applicationContext,
                id = uploadId,
                errorMessage = errMsg,
                incrementRetry = true
            )
            // Keep local file in filesDir/reel_uploads/ for manual/automatic retry
            if (runAttemptCount < MAX_AUTO_RETRIES) Result.retry() else Result.failure()
        }
    }

    companion object {
        private const val TAG = "ReelUploadWorker"
        private const val MAX_AUTO_RETRIES = 2
    }
}
