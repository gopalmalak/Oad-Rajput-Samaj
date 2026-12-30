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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageException
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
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

        // Single-flight guard: यदि डायरेक्ट अपलोड पहले से इसी uploadId पर चल रहा है तो डुप्लीकेट वर्क रोकें
        if (!ReelUploadQueueManager.tryAcquireUploadLock(uploadId)) {
            Log.i(TAG, "Single-flight guard: skipping duplicate worker run for uploadId=$uploadId")
            return@withContext Result.success()
        }

        var currentStage = "E3"
        var lastUploadLogPath = ""
        var lastUploadBucket = ReelUploadQueueManager.EXPECTED_STORAGE_BUCKET
        var localFilePathForLog = item.localFilePath
        return@withContext try {
            // Idempotent जाँच: यदि यही रील पहले ही Firestore में मौजूद है तो दोबारा अपलोड न करें
            if (ReelUploadQueueManager.checkExistingPublishedReel(applicationContext, item.id)) {
                ReelUploadQueueManager.markCompletedAndCleanupMatching(
                    context = applicationContext,
                    uploadId = uploadId,
                    draftId = item.draftId.ifBlank { item.id },
                    localFilePath = item.localFilePath,
                    ownerUid = item.ownerUid,
                    title = item.title,
                    caption = item.caption,
                    eventTimestampMillis = item.createdAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis(),
                    deleteLocalFile = true,
                    clearOwnerStaleFailures = true,
                    emitCompletionEvent = true
                )
                return@withContext Result.success()
            }

            val rawLocalFile = item.resolveSafeLocalFile(applicationContext)
            localFilePathForLog = rawLocalFile?.absolutePath ?: item.localFilePath
            if (rawLocalFile == null || !rawLocalFile.exists() || rawLocalFile.length() <= 0L) {
                // Storage SDK call bilkul na karein jab local file gayab ho
                Log.w(TAG, "Missing staging file before Storage upload: uploadId=$uploadId localFilePath=$localFilePathForLog")
                ReelUploadQueueManager.markCompletedAndCleanupMatching(
                    context = applicationContext,
                    uploadId = uploadId,
                    draftId = item.draftId.ifBlank { item.id },
                    deleteLocalFile = false,
                    clearOwnerStaleFailures = false,
                    emitCompletionEvent = false
                )
                return@withContext Result.failure()
            }
            // Agar file purane cacheDir mein ho to putFile se pehle filesDir/reel_uploads/<uploadId>.mp4 mein copy karein
            val localFile = if (ReelUploadQueueManager.isInsideDurableReelUploadsDir(applicationContext, rawLocalFile)) {
                rawLocalFile
            } else {
                ReelUploadQueueManager.copyAndValidatePickedVideo(
                    context = applicationContext,
                    sourceUri = Uri.fromFile(rawLocalFile),
                    uploadId = item.id
                ).getOrNull()?.first ?: rawLocalFile
            }
            localFilePathForLog = localFile.absolutePath

            if (!SamajApplication.ensureFirebaseInitialized(applicationContext)) {
                ReelUploadQueueManager.markFailed(
                    applicationContext,
                    uploadId,
                    "Firebase प्रारंभ नहीं हो सका। इंटरनेट जाँचकर पुनः प्रयास करें।"
                )
                return@withContext if (runAttemptCount < MAX_AUTO_RETRIES) Result.retry() else Result.failure()
            }

            // -13020 Auth Guard: putFile() se pehle FirebaseAuth currentUser aur getIdToken(false) verify karein
            val authUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
            if (authUser == null) {
                Log.w(TAG, "Auth guard (-13020): currentUser null, putFile skipped for uploadId=$uploadId")
                ReelUploadQueueManager.markCompletedAndCleanupMatching(
                    context = applicationContext,
                    uploadId = uploadId,
                    draftId = item.draftId.ifBlank { item.id },
                    ownerUid = item.ownerUid,
                    deleteLocalFile = false,
                    clearOwnerStaleFailures = true,
                    emitCompletionEvent = false
                )
                return@withContext Result.failure()
            }
            // -13020 Auth Guard: getIdToken(false) aur zaroorat par silent getIdToken(true) refresh try karein
            var idToken = runCatching { authUser.getIdToken(false).await().token }.getOrNull()
            if (idToken.isNullOrBlank()) {
                idToken = runCatching { authUser.getIdToken(true).await().token }.getOrNull()
            }
            if (idToken.isNullOrBlank()) {
                Log.w(TAG, "Auth guard (-13020): token refresh failed, putFile skipped for uploadId=$uploadId")
                ReelUploadQueueManager.markCompletedAndCleanupMatching(
                    context = applicationContext,
                    uploadId = uploadId,
                    draftId = item.draftId.ifBlank { item.id },
                    ownerUid = item.ownerUid,
                    deleteLocalFile = false,
                    clearOwnerStaleFailures = true,
                    emitCompletionEvent = false
                )
                return@withContext Result.failure()
            }
            val uid = authUser.uid
            if (uid.isBlank() || (item.ownerUid.isNotBlank() && uid != item.ownerUid)) {
                ReelUploadQueueManager.markFailed(
                    applicationContext,
                    uploadId,
                    "अपलोड पूरा करने के लिए कृपया उसी खाते से साइन-इन करें।"
                )
                return@withContext Result.failure()
            }

            ReelUploadQueueManager.markUploading(applicationContext, uploadId)

            val storage = ReelUploadQueueManager.getConfiguredStorage()
            val safeExt = localFile.extension.trim().lowercase()
                .takeIf { it in setOf("mp4", "webm", "mov", "3gp") }
                ?: item.ext.trim().lowercase().takeIf { it in setOf("mp4", "webm", "mov", "3gp") }
                ?: "mp4"
            val storagePath = "reels/$uid/${item.id}.$safeExt"
            val videoRef = storage.reference.child(storagePath)
            lastUploadBucket = videoRef.bucket
            lastUploadLogPath = "gs://${videoRef.bucket}/${videoRef.path}"
            if (!lastUploadBucket.equals(ReelUploadQueueManager.EXPECTED_STORAGE_BUCKET, ignoreCase = true)) {
                Log.w(TAG, "Bucket mismatch warning: actual=$lastUploadBucket expected=${ReelUploadQueueManager.EXPECTED_STORAGE_BUCKET}")
            }
            if (!localFile.exists() || localFile.length() <= 0L) {
                Log.w(TAG, "Staging file vanished right before putFile: uploadId=$uploadId localPath=${localFile.absolutePath}")
                ReelUploadQueueManager.markFailed(
                    applicationContext,
                    uploadId,
                    "स्थानीय वीडियो फ़ाइल अपलोड शुरू होने से पहले उपलब्ध नहीं मिली।"
                )
                return@withContext Result.failure()
            }
            val verifiedFileUri = Uri.fromFile(localFile)
            Log.i(
                TAG,
                "Worker reel upload START: uploadId=$uploadId bucket=$lastUploadBucket remotePath=$lastUploadLogPath localUri=$verifiedFileUri size=${localFile.length()} attempt=${runAttemptCount + 1}"
            )
            val metadata = StorageMetadata.Builder()
                .setContentType(item.mimeType.ifBlank { "video/mp4" })
                .build()

            currentStage = "E3"
            val uploadSnap = videoRef.putFile(verifiedFileUri, metadata).await()
            if (!uploadSnap.task.isComplete || !uploadSnap.task.isSuccessful) {
                throw (uploadSnap.error
                    ?: uploadSnap.task.exception
                    ?: IllegalStateException("वीडियो अपलोड पूरा नहीं हो सका।"))
            }
            uploadSnap.error?.let { throw it }
            if (uploadSnap.totalByteCount > 0L && uploadSnap.bytesTransferred < uploadSnap.totalByteCount) {
                throw IllegalStateException("वीडियो अपलोड अधूरा रह गया।")
            }
            val uploadedRef = uploadSnap.storage
            lastUploadBucket = uploadedRef.bucket
            lastUploadLogPath = "gs://${uploadedRef.bucket}/${uploadedRef.path}"
            Log.i(
                TAG,
                "Worker putFile COMPLETE: path=$lastUploadLogPath, bytes=${uploadSnap.bytesTransferred}/${uploadSnap.totalByteCount}"
            )
            var downloadUrl = ""
            var lastUrlError: Throwable? = null
            for (attempt in 0..4) {
                try {
                    downloadUrl = uploadedRef.downloadUrl.await().toString().trim()
                    lastUrlError = null
                    break
                } catch (t: Throwable) {
                    lastUrlError = t
                    val storageEx = t as? StorageException
                    if (attempt < 4 &&
                        (storageEx?.errorCode == StorageException.ERROR_OBJECT_NOT_FOUND ||
                         t.message?.contains("-13010") == true)
                    ) {
                        Log.w(TAG, "Worker downloadUrl transient -13010 at $lastUploadLogPath (attempt ${attempt + 1}), retrying...")
                        delay(1000L * (attempt + 1))
                    } else {
                        break
                    }
                }
            }
            if (lastUrlError != null || downloadUrl.isBlank()) {
                if (uploadSnap.task.isSuccessful) {
                    downloadUrl = "https://firebasestorage.googleapis.com/v0/b/${uploadedRef.bucket}/o/${Uri.encode(uploadedRef.path)}?alt=media"
                    Log.i(TAG, "Worker fallback to deterministic public downloadUrl for $lastUploadLogPath: $downloadUrl")
                } else {
                    throw lastUrlError ?: IllegalStateException("वीडियो का वैध https:// लिंक प्राप्त नहीं हुआ।")
                }
            }
            if (!downloadUrl.startsWith("https://", ignoreCase = true) ||
                !ReelUploadQueueManager.isValidPlayableReelUrl(downloadUrl)
            ) {
                downloadUrl = "https://firebasestorage.googleapis.com/v0/b/${uploadedRef.bucket}/o/${Uri.encode(uploadedRef.path)}?alt=media"
            }

            // पहले फ्रेम से थंबनेल बनाकर अपलोड करें (थंबनेल या उसका लिंक फेल होने पर भी रील खाली थंबनेल के साथ आगे बढ़ेगी)
            val thumbnailUrl = runCatching {
                ReelUploadQueueManager.extractAndUploadReelThumbnail(
                    videoFile = localFile,
                    uid = uid,
                    reelId = item.id
                ).trim().takeIf { it.startsWith("https://", ignoreCase = true) }.orEmpty()
            }.onFailure { thumbErr ->
                Log.w(TAG, "Worker thumbnail skipped safely for ${item.id}: ${thumbErr.message}")
            }.getOrDefault("")

            currentStage = "E4"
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
                    status = "ready",
                    authorType = item.authorType.ifBlank { "PERSONAL" },
                    proPageHandle = item.proPageHandle,
                    authorAvatarUrl = item.authorAvatarUrl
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
            val storageEx = t as? StorageException ?: t.cause as? StorageException
            val isNotFound13010 = storageEx?.errorCode == StorageException.ERROR_OBJECT_NOT_FOUND ||
                t.message?.contains("-13010") == true ||
                t.cause?.message?.contains("-13010") == true
            // Idempotent -13010 रिकवरी: यदि यही रील Firestore में पहले से मौजूद है तो एरर के बजाय success करें
            if (isNotFound13010 &&
                ReelUploadQueueManager.checkExistingPublishedReel(applicationContext, item.id)
            ) {
                ReelUploadQueueManager.markCompletedAndCleanupMatching(
                    context = applicationContext,
                    uploadId = uploadId,
                    draftId = item.draftId.ifBlank { item.id },
                    localFilePath = localFilePathForLog,
                    ownerUid = item.ownerUid,
                    title = item.title,
                    caption = item.caption,
                    eventTimestampMillis = item.createdAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis(),
                    deleteLocalFile = true,
                    clearOwnerStaleFailures = true,
                    emitCompletionEvent = true
                )
                Log.i(TAG, "Recovered -13010 idempotently (reel already published): uploadId=$uploadId bucket=$lastUploadBucket remotePath=$lastUploadLogPath")
                return@withContext Result.success()
            }
            ReelUploadQueueManager.logStorageError(
                tag = TAG,
                uploadId = uploadId,
                remotePath = lastUploadLogPath,
                localFilePath = localFilePathForLog,
                error = t,
                bucket = lastUploadBucket
            )
            val isAuth13020 = storageEx?.errorCode == StorageException.ERROR_NOT_AUTHENTICATED ||
                t.message?.contains("-13020") == true ||
                t.cause?.message?.contains("-13020") == true
            val errMsg = when {
                isAuth13020 -> {
                    "लॉगिन सत्र समाप्त हो गया है। कृपया दोबारा साइन-इन करें। (-13020)"
                }
                currentStage == "E4" -> {
                    val fsEx = t as? FirebaseFirestoreException ?: t.cause as? FirebaseFirestoreException
                    val realDetail = if (fsEx != null) {
                        "${fsEx.code.name}: ${fsEx.localizedMessage ?: "Firestore त्रुटि"}"
                    } else {
                        t.localizedMessage?.takeIf { it.isNotBlank() } ?: t.javaClass.simpleName
                    }
                    "Firestore में रील सेव नहीं हो सकी ($realDetail)। कृपया पुनः प्रयास करें। (E4)"
                }
                else -> {
                    val realDetail = if (storageEx != null) {
                        "Code ${storageEx.errorCode}: ${storageEx.localizedMessage ?: "Firebase Storage त्रुटि"}"
                    } else {
                        t.localizedMessage?.takeIf { it.isNotBlank() } ?: t.javaClass.simpleName
                    }
                    "Storage अपलोड फेल हुआ ($realDetail)। इंटरनेट या अनुमति जाँच कर पुनः प्रयास करें। (E3)"
                }
            }
            if (isAuth13020) {
                // Auth error par background auto-retry aur purana -13010/-13020 Retry spam mat rakhein
                ReelUploadQueueManager.markCompletedAndCleanupMatching(
                    context = applicationContext,
                    uploadId = uploadId,
                    draftId = item.draftId.ifBlank { item.id },
                    ownerUid = item.ownerUid,
                    deleteLocalFile = false,
                    clearOwnerStaleFailures = true,
                    emitCompletionEvent = false
                )
                return@withContext Result.failure()
            }
            ReelUploadQueueManager.markFailed(
                context = applicationContext,
                id = uploadId,
                errorMessage = errMsg,
                incrementRetry = true
            )
            // Keep local file in filesDir/reel_uploads/ for manual/automatic retry
            if (runAttemptCount < MAX_AUTO_RETRIES) Result.retry() else Result.failure()
        } finally {
            ReelUploadQueueManager.releaseUploadLock(uploadId)
        }
    }

    companion object {
        private const val TAG = "ReelUploadWorker"
        private const val MAX_AUTO_RETRIES = 2
    }
}
