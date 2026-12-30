package com.example.data

import android.content.Context
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.SamajApplication
import com.example.model.SocialReel
import com.example.notifications.SamajNotificationHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestoreException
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

    @Volatile
    private var lastNotifPercent: Int = -10

    @Volatile
    private var lastNotifTimeMs: Long = 0L

    override suspend fun getForegroundInfo(): ForegroundInfo {
        val uploadId = inputData.getString(ReelUploadQueueManager.KEY_INPUT_UPLOAD_ID).orEmpty().trim()
        val itemTitle = ReelUploadQueueManager.getItem(applicationContext, uploadId)?.title.orEmpty()
        return buildForegroundInfo(
            uploadId = uploadId.ifBlank { "reel_upload" },
            reelTitle = itemTitle,
            progressPercent = 1,
            statusText = "रील बैकग्राउंड अपलोड शुरू हो रहा है..."
        )
    }

    private fun buildForegroundInfo(
        uploadId: String,
        reelTitle: String,
        progressPercent: Int,
        statusText: String
    ): ForegroundInfo {
        val notifId = SamajNotificationHelper.reelUploadNotificationId(uploadId)
        val notification = SamajNotificationHelper.buildReelUploadProgressNotification(
            context = applicationContext,
            uploadId = uploadId,
            reelTitle = reelTitle,
            progressPercent = progressPercent,
            statusText = statusText
        )
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(
                notifId,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            ForegroundInfo(notifId, notification)
        }
    }

    private suspend fun publishUploadProgress(
        uploadId: String,
        reelTitle: String,
        progressPercent: Int,
        statusText: String,
        forceNotification: Boolean = false
    ) {
        val clampedPct = progressPercent.coerceIn(0, 100)
        ReelUploadQueueManager.updateUploadProgress(
            context = applicationContext,
            id = uploadId,
            progressPercent = clampedPct,
            statusLabel = statusText
        )
        val now = System.currentTimeMillis()
        if (!forceNotification &&
            clampedPct < 99 &&
            clampedPct - lastNotifPercent < 2 &&
            (now - lastNotifTimeMs) < 650L
        ) {
            return
        }
        lastNotifPercent = clampedPct
        lastNotifTimeMs = now
        runCatching { setProgress(workDataOf("progress" to clampedPct)) }
        val fgInfo = buildForegroundInfo(uploadId, reelTitle, clampedPct, statusText)
        val promoted = runCatching {
            setForeground(fgInfo)
            true
        }.getOrDefault(false)
        if (!promoted) {
            SamajNotificationHelper.showReelUploadProgressNotification(
                context = applicationContext,
                uploadId = uploadId,
                reelTitle = reelTitle,
                progressPercent = clampedPct,
                statusText = statusText
            )
        }
    }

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
            // ForegroundService promote karein taaki app band hone ya screen badalne par bhi upload na ruke
            publishUploadProgress(
                uploadId = uploadId,
                reelTitle = item.title,
                progressPercent = 1,
                statusText = "वीडियो अपलोड की तैयारी हो रही है...",
                forceNotification = true
            )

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
                SamajNotificationHelper.showReelUploadSuccessNotification(applicationContext, uploadId, item.title)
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
                SamajNotificationHelper.showReelUploadErrorNotification(
                    applicationContext,
                    uploadId,
                    item.title,
                    "स्थानीय वीडियो फ़ाइल उपलब्ध नहीं मिली। कृपया गैलरी से दोबारा चुनें।"
                )
                return@withContext Result.failure()
            }
            // Agar file purane cacheDir mein ho to putFile se pehle filesDir/reel_uploads/<uploadId>.mp4 mein copy karein
            var localFile = if (ReelUploadQueueManager.isInsideDurableReelUploadsDir(applicationContext, rawLocalFile)) {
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
                val initErr = "Firebase प्रारंभ नहीं हो सका। इंटरनेट जाँचकर पुनः प्रयास करें।"
                if (runAttemptCount < MAX_AUTO_RETRIES) {
                    ReelUploadQueueManager.markWaitingRetry(applicationContext, uploadId, initErr)
                    return@withContext Result.retry()
                }
                ReelUploadQueueManager.markFailed(applicationContext, uploadId, initErr)
                SamajNotificationHelper.showReelUploadErrorNotification(applicationContext, uploadId, item.title, initErr)
                return@withContext Result.failure()
            }

            // -13020 Auth Guard: putFile() se pehle FirebaseAuth currentUser aur getIdToken(false) verify karein
            val authUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
            if (authUser == null) {
                val authErr = "लॉगिन सत्र समाप्त हो गया है। कृपया दोबारा साइन-इन करें। (-13020)"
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
                SamajNotificationHelper.showReelUploadErrorNotification(applicationContext, uploadId, item.title, authErr)
                return@withContext Result.failure()
            }
            // -13020 Auth Guard: getIdToken(false) aur zaroorat par silent getIdToken(true) refresh try karein
            var idToken = runCatching { authUser.getIdToken(false).await().token }.getOrNull()
            if (idToken.isNullOrBlank()) {
                idToken = runCatching { authUser.getIdToken(true).await().token }.getOrNull()
            }
            if (idToken.isNullOrBlank()) {
                val authErr = "सत्र रीफ़्रेश नहीं हो सका। कृपया दोबारा साइन-इन करें। (-13020)"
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
                SamajNotificationHelper.showReelUploadErrorNotification(applicationContext, uploadId, item.title, authErr)
                return@withContext Result.failure()
            }
            val uid = authUser.uid
            if (uid.isBlank() || (item.ownerUid.isNotBlank() && uid != item.ownerUid)) {
                val wrongAcct = "अपलोड पूरा करने के लिए कृपया उसी खाते से साइन-इन करें।"
                ReelUploadQueueManager.markFailed(applicationContext, uploadId, wrongAcct)
                SamajNotificationHelper.showReelUploadErrorNotification(applicationContext, uploadId, item.title, wrongAcct)
                return@withContext Result.failure()
            }

            ReelUploadQueueManager.markUploading(applicationContext, uploadId, "अपलोड शुरू हो रहा है...")

            // Optional light compression: sirf tab chalayein jab file > 25 MB ho aur abhi compress na hui ho
            var uploadBaseProgress = 5
            if (!item.compressedApplied && localFile.length() > ReelUploadQueueManager.LIGHT_COMPRESSION_THRESHOLD_BYTES) {
                uploadBaseProgress = 15
                publishUploadProgress(
                    uploadId = uploadId,
                    reelTitle = item.title,
                    progressPercent = 3,
                    statusText = "बड़ी वीडियो फ़ाइल को तेज़ अपलोड के लिए हल्का किया जा रहा है...",
                    forceNotification = true
                )
                localFile = ReelUploadQueueManager.maybeCompressLargeVideo(
                    context = applicationContext,
                    sourceFile = localFile,
                    uploadId = item.id
                ) { cmpPct ->
                    val scaledPct = 3 + ((cmpPct * 12) / 100)
                    ReelUploadQueueManager.updateUploadProgress(
                        context = applicationContext,
                        id = uploadId,
                        progressPercent = scaledPct,
                        statusLabel = "वीडियो हल्का किया जा रहा है ($cmpPct%)..."
                    )
                    SamajNotificationHelper.showReelUploadProgressNotification(
                        context = applicationContext,
                        uploadId = uploadId,
                        reelTitle = item.title,
                        progressPercent = scaledPct,
                        statusText = "वीडियो हल्का किया जा रहा है ($cmpPct%)..."
                    )
                }
                ReelUploadQueueManager.updateUploadProgress(
                    context = applicationContext,
                    id = uploadId,
                    progressPercent = 15,
                    statusLabel = "वीडियो अपलोड के लिए तैयार (15%)...",
                    compressedApplied = true
                )
                localFilePathForLog = localFile.absolutePath
            }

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
                val missingErr = "स्थानीय वीडियो फ़ाइल अपलोड शुरू होने से पहले उपलब्ध नहीं मिली।"
                ReelUploadQueueManager.markFailed(applicationContext, uploadId, missingErr)
                SamajNotificationHelper.showReelUploadErrorNotification(applicationContext, uploadId, item.title, missingErr)
                return@withContext Result.failure()
            }
            val verifiedFileUri = Uri.fromFile(localFile)
            Log.i(
                TAG,
                "Worker chunked resumable upload START: uploadId=$uploadId bucket=$lastUploadBucket remotePath=$lastUploadLogPath localUri=$verifiedFileUri size=${localFile.length()} attempt=${runAttemptCount + 1}"
            )
            val metadata = StorageMetadata.Builder()
                .setContentType(item.mimeType.ifBlank { "video/mp4" })
                .build()

            currentStage = "E3"
            publishUploadProgress(
                uploadId = uploadId,
                reelTitle = item.title,
                progressPercent = uploadBaseProgress,
                statusText = "वीडियो बैकग्राउंड में अपलोड हो रहा है ($uploadBaseProgress%)...",
                forceNotification = true
            )

            // Chunked resumable upload + exponential backoff retry + session URI persistence
            val uploadRangeSpan = 91 - uploadBaseProgress
            val latestSessionUri = ReelUploadQueueManager.getItem(applicationContext, uploadId)?.uploadSessionUri
            val uploadSnap = ReelUploadQueueManager.uploadFileChunkedResumable(
                storageRef = videoRef,
                localFileUri = verifiedFileUri,
                metadata = metadata,
                initialSessionUri = latestSessionUri,
                maxRetries = 3,
                onSessionUriUpdated = { sessionStr ->
                    ReelUploadQueueManager.updateUploadProgress(
                        context = applicationContext,
                        id = uploadId,
                        progressPercent = lastNotifPercent.coerceAtLeast(uploadBaseProgress),
                        uploadSessionUri = sessionStr
                    )
                },
                onProgress = { rawPct, _, _ ->
                    val overallPct = (uploadBaseProgress + ((rawPct * uploadRangeSpan) / 100)).coerceIn(uploadBaseProgress, 91)
                    val label = "वीडियो अपलोड हो रहा है ($overallPct%) — ऐप बंद करने पर भी जारी रहेगा"
                    ReelUploadQueueManager.updateUploadProgress(
                        context = applicationContext,
                        id = uploadId,
                        progressPercent = overallPct,
                        statusLabel = label
                    )
                    val now = System.currentTimeMillis()
                    if (overallPct >= 91 || overallPct - lastNotifPercent >= 2 || (now - lastNotifTimeMs) >= 650L) {
                        lastNotifPercent = overallPct
                        lastNotifTimeMs = now
                        setProgressAsync(workDataOf("progress" to overallPct))
                        setForegroundAsync(buildForegroundInfo(uploadId, item.title, overallPct, label))
                    }
                },
                onRetryWait = { attempt, delayMs ->
                    val waitSec = (delayMs / 1000L).coerceAtLeast(1L)
                    publishUploadProgress(
                        uploadId = uploadId,
                        reelTitle = item.title,
                        progressPercent = lastNotifPercent.coerceAtLeast(uploadBaseProgress),
                        statusText = "नेटवर्क अस्थिर — ${waitSec}s में पुनः प्रयास ($attempt/3)...",
                        forceNotification = true
                    )
                }
            )
            val uploadedRef = uploadSnap.storage
            lastUploadBucket = uploadedRef.bucket
            lastUploadLogPath = "gs://${uploadedRef.bucket}/${uploadedRef.path}"
            Log.i(
                TAG,
                "Worker putFile COMPLETE: path=$lastUploadLogPath, bytes=${uploadSnap.bytesTransferred}/${uploadSnap.totalByteCount}"
            )
            publishUploadProgress(
                uploadId = uploadId,
                reelTitle = item.title,
                progressPercent = 94,
                statusText = "थंबनेल और रील लिंक तैयार हो रहा है (94%)...",
                forceNotification = true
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
            publishUploadProgress(
                uploadId = uploadId,
                reelTitle = item.title,
                progressPercent = 97,
                statusText = "रील प्रकाशित हो रही है (97%)...",
                forceNotification = true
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
            SamajNotificationHelper.showReelUploadSuccessNotification(applicationContext, uploadId, item.title)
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
                SamajNotificationHelper.showReelUploadSuccessNotification(applicationContext, uploadId, item.title)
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
                SamajNotificationHelper.showReelUploadErrorNotification(applicationContext, uploadId, item.title, errMsg)
                return@withContext Result.failure()
            }
            val canRetry = runAttemptCount < MAX_AUTO_RETRIES &&
                ReelUploadQueueManager.isRetryableStorageOrNetworkError(t)
            if (canRetry) {
                ReelUploadQueueManager.markWaitingRetry(
                    context = applicationContext,
                    id = uploadId,
                    statusLabel = "नेटवर्क प्रतीक्षा — अपने-आप पुनः प्रयास जारी (${runAttemptCount + 1}/$MAX_AUTO_RETRIES)..."
                )
                SamajNotificationHelper.cancelReelUploadProgressNotification(applicationContext, uploadId)
                return@withContext Result.retry()
            }
            ReelUploadQueueManager.markFailed(
                context = applicationContext,
                id = uploadId,
                errorMessage = errMsg,
                incrementRetry = true
            )
            SamajNotificationHelper.showReelUploadErrorNotification(applicationContext, uploadId, item.title, errMsg)
            Result.failure()
        } finally {
            ReelUploadQueueManager.releaseUploadLock(uploadId)
        }
    }

    companion object {
        private const val TAG = "ReelUploadWorker"
        private const val MAX_AUTO_RETRIES = 4
    }
}
