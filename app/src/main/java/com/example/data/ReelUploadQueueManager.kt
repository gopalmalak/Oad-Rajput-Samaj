package com.example.data

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Presentation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.DefaultEncoderFactory
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.VideoEncoderSettings
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageException
import com.google.firebase.storage.StorageMetadata
import com.google.firebase.storage.StorageReference
import com.google.firebase.storage.UploadTask
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.random.Random

enum class ReelUploadStatus {
    PENDING,
    UPLOADING,
    FAILED,
    COMPLETED;

    companion object {
        fun fromString(raw: String?): ReelUploadStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: PENDING
    }
}

data class PendingReelUploadItem(
    val id: String,
    val draftId: String = "",
    val ownerUid: String,
    val localFilePath: String,
    val mimeType: String = "video/mp4",
    val ext: String = "mp4",
    val isOfficialAnnouncement: Boolean = false,
    val isPinnedTop: Boolean = false,
    val authorName: String = "",
    val authorLocation: String = "",
    val authorType: String = "PERSONAL",
    val proPageHandle: String = "",
    val authorAvatarUrl: String = "",
    val avatarStyleId: Int = 0,
    val title: String = "",
    val caption: String = "",
    val audioTrack: String = "",
    val visualThemeId: Int = 0,
    val useMaaJasmaPhoto: Boolean = false,
    val mediaFilterId: String = "none",
    val overlayText: String = "",
    val overlayEmoji: String = "",
    val overlayTextColorHex: String = "#FFFFFF",
    val overlayPosition: String = "BOTTOM",
    val audioArtistName: String = "",
    val audioPreviewUrl: String = "",
    val audioArtworkUrl: String = "",
    val status: ReelUploadStatus = ReelUploadStatus.PENDING,
    val errorMessage: String? = null,
    val retryCount: Int = 0,
    val uploadSessionUri: String = "",
    val progressPercent: Int = 0,
    val compressedApplied: Boolean = false,
    val statusLabel: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    fun hasValidLocalFile(context: Context): Boolean {
        val file = resolveSafeLocalFile(context) ?: return false
        return file.exists() && file.length() > 0L
    }

    fun resolveSafeLocalFile(context: Context): File? {
        if (localFilePath.isBlank()) return null
        return runCatching {
            val cacheReelsRoot = File(context.cacheDir, ReelUploadQueueManager.CACHE_REELS_DIR_NAME).canonicalFile
            val legacyPendingRoot = File(context.filesDir, ReelUploadQueueManager.PENDING_REELS_DIR_NAME).canonicalFile
            val candidate = File(localFilePath).canonicalFile
            val inCacheReels = candidate.path.startsWith(cacheReelsRoot.path + File.separator)
            val inLegacyDir = candidate.path.startsWith(legacyPendingRoot.path + File.separator)
            if (inCacheReels || inLegacyDir) candidate else null
        }.getOrNull()
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("draftId", draftId)
        put("ownerUid", ownerUid)
        put("localFilePath", localFilePath)
        put("mimeType", mimeType)
        put("ext", ext)
        put("isOfficialAnnouncement", isOfficialAnnouncement)
        put("isPinnedTop", isPinnedTop)
        put("authorName", authorName)
        put("authorLocation", authorLocation)
        put("authorType", authorType)
        put("proPageHandle", proPageHandle)
        put("authorAvatarUrl", authorAvatarUrl)
        put("avatarStyleId", avatarStyleId)
        put("title", title)
        put("caption", caption)
        put("audioTrack", audioTrack)
        put("visualThemeId", visualThemeId)
        put("useMaaJasmaPhoto", useMaaJasmaPhoto)
        put("mediaFilterId", mediaFilterId)
        put("overlayText", overlayText)
        put("overlayEmoji", overlayEmoji)
        put("overlayTextColorHex", overlayTextColorHex)
        put("overlayPosition", overlayPosition)
        put("audioArtistName", audioArtistName)
        put("audioPreviewUrl", audioPreviewUrl)
        put("audioArtworkUrl", audioArtworkUrl)
        put("status", status.name)
        put("errorMessage", errorMessage.orEmpty())
        put("retryCount", retryCount)
        put("uploadSessionUri", uploadSessionUri)
        put("progressPercent", progressPercent)
        put("compressedApplied", compressedApplied)
        put("statusLabel", statusLabel)
        put("createdAtMillis", createdAtMillis)
        put("updatedAtMillis", updatedAtMillis)
    }

    companion object {
        fun fromJson(obj: JSONObject?): PendingReelUploadItem? {
            if (obj == null) return null
            val id = obj.optString("id").trim()
            val path = obj.optString("localFilePath").trim()
            if (id.isBlank() || path.isBlank()) return null
            return PendingReelUploadItem(
                id = id,
                draftId = obj.optString("draftId").trim(),
                ownerUid = obj.optString("ownerUid").trim(),
                localFilePath = path,
                mimeType = obj.optString("mimeType", "video/mp4").ifBlank { "video/mp4" },
                ext = obj.optString("ext", "mp4").ifBlank { "mp4" },
                isOfficialAnnouncement = obj.optBoolean("isOfficialAnnouncement", false),
                isPinnedTop = obj.optBoolean("isPinnedTop", false),
                authorName = obj.optString("authorName"),
                authorLocation = obj.optString("authorLocation"),
                authorType = obj.optString("authorType", "PERSONAL").ifBlank { "PERSONAL" },
                proPageHandle = obj.optString("proPageHandle"),
                authorAvatarUrl = obj.optString("authorAvatarUrl"),
                avatarStyleId = obj.optInt("avatarStyleId", 0),
                title = obj.optString("title"),
                caption = obj.optString("caption"),
                audioTrack = obj.optString("audioTrack"),
                visualThemeId = obj.optInt("visualThemeId", 0),
                useMaaJasmaPhoto = obj.optBoolean("useMaaJasmaPhoto", false),
                mediaFilterId = obj.optString("mediaFilterId", "none"),
                overlayText = obj.optString("overlayText"),
                overlayEmoji = obj.optString("overlayEmoji"),
                overlayTextColorHex = obj.optString("overlayTextColorHex", "#FFFFFF"),
                overlayPosition = obj.optString("overlayPosition", "BOTTOM"),
                audioArtistName = obj.optString("audioArtistName"),
                audioPreviewUrl = obj.optString("audioPreviewUrl"),
                audioArtworkUrl = obj.optString("audioArtworkUrl"),
                status = ReelUploadStatus.fromString(obj.optString("status")),
                errorMessage = obj.optString("errorMessage").takeIf { it.isNotBlank() },
                retryCount = obj.optInt("retryCount", 0),
                uploadSessionUri = obj.optString("uploadSessionUri").trim(),
                progressPercent = obj.optInt("progressPercent", 0).coerceIn(0, 100),
                compressedApplied = obj.optBoolean("compressedApplied", false),
                statusLabel = obj.optString("statusLabel").trim(),
                createdAtMillis = obj.optLong("createdAtMillis", 0L),
                updatedAtMillis = obj.optLong("updatedAtMillis", 0L)
            )
        }
    }
}

/**
 * Durable upload queue for Reel videos persisted under `filesDir/reel_uploads/`.
 * Backed by SharedPreferences JSON and WorkManager so failed uploads can be retried
 * directly from the saved local copy without asking the user to pick from gallery again.
 */
object ReelUploadQueueManager {
    private const val TAG = "ReelUploadQueueManager"
    const val PENDING_REELS_DIR_NAME = "reel_uploads"
    const val EXPECTED_STORAGE_BUCKET = "oad-rajput-samaj-84053.firebasestorage.app"
    private const val PREFS_NAME = "samaj_reel_upload_queue_prefs"
    private const val KEY_QUEUE_JSON = "pending_reel_uploads_json"
    private const val WORK_TAG = "samaj_reel_upload_work"
    const val KEY_INPUT_UPLOAD_ID = "upload_id"
    private const val TIMESTAMP_BUCKET_MILLIS = 15L * 60L * 1000L
    // Sirf 25 MB se badi video files par hi optional light compression chalayein taaki upload tez ho
    const val LIGHT_COMPRESSION_THRESHOLD_BYTES = 25L * 1024L * 1024L
    private const val LIGHT_COMPRESSION_TARGET_BITRATE_BPS = 2_200_000
    private const val LIGHT_COMPRESSION_TIMEOUT_MS = 90_000L

    private val activeUploadIds = ConcurrentHashMap.newKeySet<String>()
    private val lastPersistedProgressMap = ConcurrentHashMap<String, Int>()

    fun tryAcquireUploadLock(uploadId: String): Boolean {
        val clean = uploadId.trim()
        if (clean.isBlank()) return false
        return activeUploadIds.add(clean)
    }

    fun releaseUploadLock(uploadId: String) {
        val clean = uploadId.trim()
        if (clean.isNotBlank()) activeUploadIds.remove(clean)
    }

    fun isUploadActive(uploadId: String): Boolean {
        val clean = uploadId.trim()
        return clean.isNotBlank() && activeUploadIds.contains(clean)
    }

    fun cancelBackgroundWork(context: Context, uploadId: String) {
        val clean = uploadId.trim()
        if (clean.isBlank()) return
        runCatching {
            WorkManager.getInstance(context.applicationContext ?: context)
                .cancelUniqueWork(uniqueWorkName(clean))
        }
    }

    /**
     * app/google-services.json के storage_bucket (oad-rajput-samaj-84053.firebasestorage.app) के साथ
     * सत्यापित FirebaseStorage इंस्टेंस लौटाता है।
     */
    fun getConfiguredStorage(): FirebaseStorage {
        val defaultStorage = FirebaseStorage.getInstance()
        val defaultBucket = runCatching { defaultStorage.reference.bucket }
            .getOrNull()
            .orEmpty()
            .trim()
            .removePrefix("gs://")
            .trimEnd('/')
        if (defaultBucket.equals(EXPECTED_STORAGE_BUCKET, ignoreCase = true)) {
            Log.i(TAG, "Storage bucket confirmed: gs://$EXPECTED_STORAGE_BUCKET")
            return defaultStorage.apply {
                // Chunked resumable upload ke liye retry window badhayein taaki badi reels timeout na hon
                maxUploadRetryTimeMillis = 300_000L
                maxOperationRetryTimeMillis = 120_000L
            }
        }
        return runCatching {
            val forced = FirebaseStorage.getInstance("gs://$EXPECTED_STORAGE_BUCKET")
                .apply {
                    maxUploadRetryTimeMillis = 300_000L
                    maxOperationRetryTimeMillis = 120_000L
                }
            Log.i(TAG, "Storage bucket forced to expected: gs://${forced.reference.bucket} (default was=$defaultBucket)")
            forced
        }.onFailure { err ->
            Log.w(TAG, "Storage bucket override fallback (expected=$EXPECTED_STORAGE_BUCKET, default=$defaultBucket): ${err.message}")
        }.getOrDefault(defaultStorage.apply {
            maxUploadRetryTimeMillis = 300_000L
            maxOperationRetryTimeMillis = 120_000L
        })
    }

    /**
     * Sirf jab video file bahut badi ho (> 25 MB) tab Media3 Transformer se halka 720p/2.2Mbps
     * H.264 compression chalata hai. Fail hone ya fayda na milne par safely original file lauta deta hai.
     */
    @OptIn(UnstableApi::class)
    suspend fun maybeCompressLargeVideo(
        context: Context,
        sourceFile: File,
        uploadId: String,
        onProgress: (Int) -> Unit = {}
    ): File {
        if (!sourceFile.exists() || sourceFile.length() <= LIGHT_COMPRESSION_THRESHOLD_BYTES) {
            return sourceFile
        }
        val appContext = context.applicationContext ?: context
        val sourceSize = sourceFile.length()
        val (videoWidth, videoHeight, bitRate) = runCatching {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(sourceFile.absolutePath)
                val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
                val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
                val br = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toIntOrNull() ?: 0
                Triple(w, h, br)
            } finally {
                runCatching { retriever.release() }
            }
        }.getOrDefault(Triple(0, 0, 0))

        // Agar resolution pehle se <= 720p aur bitrate <= 2.4 Mbps hai to re-encode skip karein
        val shortSide = minOf(videoWidth, videoHeight)
        if (shortSide in 1..720 && bitRate in 1..2_400_000 && sourceSize <= 35L * 1024L * 1024L) {
            Log.i(TAG, "Light compression skipped (already optimal bitrate=$bitRate, shortSide=$shortSide): $uploadId")
            return sourceFile
        }

        val compressedTemp = File(getQueueDir(appContext), "${uploadId}_cmp.mp4")
        if (compressedTemp.exists()) runCatching { compressedTemp.delete() }

        val handlerThread = HandlerThread("SamajReelCompress_${uploadId.take(12)}")
        var transformerRef: Transformer? = null
        return try {
            handlerThread.start()
            val workerHandler = Handler(handlerThread.looper)
            val completion = CompletableDeferred<Boolean>()

            workerHandler.post {
                runCatching {
                    val encoderFactory = DefaultEncoderFactory.Builder(appContext)
                        .setRequestedVideoEncoderSettings(
                            VideoEncoderSettings.Builder()
                                .setBitrate(LIGHT_COMPRESSION_TARGET_BITRATE_BPS)
                                .build()
                        )
                        .build()

                    val effects = if (shortSide > 720) {
                        val targetHeight = if (videoHeight > videoWidth && videoWidth > 0) {
                            ((720L * videoHeight.toLong()) / videoWidth.toLong()).toInt().and(1.inv()).coerceAtLeast(720)
                        } else {
                            720
                        }
                        Effects(emptyList(), listOf(Presentation.createForHeight(targetHeight)))
                    } else {
                        Effects.EMPTY
                    }

                    val editedMediaItem = EditedMediaItem.Builder(
                        MediaItem.fromUri(Uri.fromFile(sourceFile))
                    ).setEffects(effects).build()

                    val transformer = Transformer.Builder(appContext)
                        .setVideoMimeType(MimeTypes.VIDEO_H264)
                        .setEncoderFactory(encoderFactory)
                        .setLooper(handlerThread.looper)
                        .addListener(object : Transformer.Listener {
                            override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                                if (!completion.isCompleted) completion.complete(true)
                            }

                            override fun onError(
                                composition: Composition,
                                exportResult: ExportResult,
                                exportException: ExportException
                            ) {
                                Log.w(TAG, "Light compression error for $uploadId: ${exportException.message}")
                                if (!completion.isCompleted) completion.complete(false)
                            }
                        })
                        .build()
                    transformerRef = transformer
                    transformer.start(editedMediaItem, compressedTemp.absolutePath)

                    val progressHolder = ProgressHolder()
                    val pollRunnable = object : Runnable {
                        override fun run() {
                            if (completion.isCompleted) return
                            val state = transformer.getProgress(progressHolder)
                            if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                                onProgress(progressHolder.progress.coerceIn(0, 100))
                            }
                            workerHandler.postDelayed(this, 350L)
                        }
                    }
                    workerHandler.postDelayed(pollRunnable, 350L)
                }.onFailure { err ->
                    Log.w(TAG, "Light compression init failed for $uploadId: ${err.message}")
                    if (!completion.isCompleted) completion.complete(false)
                }
            }

            val ok = withTimeoutOrNull(LIGHT_COMPRESSION_TIMEOUT_MS) { completion.await() } ?: run {
                Log.w(TAG, "Light compression timed out for $uploadId; falling back to original")
                workerHandler.post { runCatching { transformerRef?.cancel() } }
                false
            }

            val outLen = if (ok && compressedTemp.exists()) compressedTemp.length() else 0L
            // Kam se kam 12% size kam ho tabhi compressed copy replace karein
            if (ok && outLen in 1L until (sourceSize * 88L / 100L)) {
                val backupFile = File(getQueueDir(appContext), "${uploadId}_orig_bak.mp4")
                val replaced = runCatching {
                    if (backupFile.exists()) backupFile.delete()
                    val backedUp = sourceFile.renameTo(backupFile)
                    val moved = compressedTemp.renameTo(sourceFile)
                    if (moved) {
                        runCatching { if (backupFile.exists()) backupFile.delete() }
                        true
                    } else {
                        if (backedUp && !sourceFile.exists()) {
                            runCatching { backupFile.renameTo(sourceFile) }
                        }
                        false
                    }
                }.getOrDefault(false)
                if (replaced && sourceFile.exists() && sourceFile.length() > 0L) {
                    Log.i(TAG, "Light compression success for $uploadId: $sourceSize -> ${sourceFile.length()} bytes")
                    onProgress(100)
                    return sourceFile
                }
            }
            runCatching { if (compressedTemp.exists()) compressedTemp.delete() }
            sourceFile
        } catch (ce: CancellationException) {
            runCatching { if (compressedTemp.exists()) compressedTemp.delete() }
            throw ce
        } catch (t: Throwable) {
            Log.w(TAG, "Light compression skipped for $uploadId: ${t.message}")
            runCatching { if (compressedTemp.exists()) compressedTemp.delete() }
            sourceFile
        } finally {
            runCatching { handlerThread.quitSafely() }
        }
    }

    /**
     * Decide karein ki kaunsa error transient network/server issue hai (retryable)
     * aur kaunsa auth/missing-file error hai (fail-fast).
     */
    fun isRetryableStorageOrNetworkError(error: Throwable): Boolean {
        if (error is CancellationException) return false
        val storageEx = error as? StorageException ?: error.cause as? StorageException
        if (storageEx != null) {
            return when (storageEx.errorCode) {
                StorageException.ERROR_NOT_AUTHENTICATED,
                StorageException.ERROR_NOT_AUTHORIZED,
                StorageException.ERROR_QUOTA_EXCEEDED,
                StorageException.ERROR_PROJECT_NOT_FOUND,
                StorageException.ERROR_BUCKET_NOT_FOUND -> false
                else -> true
            }
        }
        val msg = error.message.orEmpty()
        if (msg.contains("-13020") || msg.contains("AUTH_13020") || msg.contains("-13021")) {
            return false
        }
        if (error is FileNotFoundException || error is IllegalArgumentException) {
            return false
        }
        return error is IOException ||
            msg.contains("timeout", ignoreCase = true) ||
            msg.contains("network", ignoreCase = true) ||
            msg.contains("connection", ignoreCase = true) ||
            msg.contains("reset", ignoreCase = true) ||
            msg.contains("unavailable", ignoreCase = true) ||
            msg.contains("retry", ignoreCase = true)
    }

    /**
     * Exponential backoff retry helper: network glitches par bina turant fail hue dubara try karta hai.
     */
    suspend fun <T> executeWithExponentialBackoff(
        maxRetries: Int = 3,
        initialDelayMs: Long = 1_500L,
        maxDelayMs: Long = 12_000L,
        backoffMultiplier: Double = 2.0,
        shouldRetry: (Throwable) -> Boolean = ::isRetryableStorageOrNetworkError,
        onRetryScheduled: suspend (attempt: Int, delayMs: Long, error: Throwable) -> Unit = { _, _, _ -> },
        block: suspend (attempt: Int) -> T
    ): T {
        var attempt = 0
        var currentDelay = initialDelayMs
        while (true) {
            try {
                return block(attempt)
            } catch (t: Throwable) {
                if (t is CancellationException || attempt >= maxRetries || !shouldRetry(t)) {
                    throw t
                }
                val jitter = Random.nextLong(100L, 450L)
                val waitMs = (currentDelay + jitter).coerceAtMost(maxDelayMs)
                onRetryScheduled(attempt + 1, waitMs, t)
                delay(waitMs)
                currentDelay = (currentDelay * backoffMultiplier).toLong().coerceAtMost(maxDelayMs)
                attempt++
            }
        }
    }

    /**
     * Chunked resumable Firebase Storage upload helper:
     * - Progress se uploadSessionUri capture karke persist karta hai taaki retry par upload wahi se resume ho.
     * - Har retry se pehle Auth token (-13020 guard) verify karta hai.
     * - Stale session URI (-13010 / 404 / 410) par session reset karke clean fresh upload chalata hai.
     */
    suspend fun uploadFileChunkedResumable(
        storageRef: StorageReference,
        localFileUri: Uri,
        metadata: StorageMetadata,
        initialSessionUri: String? = null,
        maxRetries: Int = 3,
        onSessionUriUpdated: (String) -> Unit = {},
        onProgress: (percent: Int, bytesTransferred: Long, totalBytes: Long) -> Unit = { _, _, _ -> },
        onRetryWait: suspend (attempt: Int, delayMs: Long) -> Unit = { _, _ -> }
    ): UploadTask.TaskSnapshot {
        var activeSessionUri: Uri? = initialSessionUri
            ?.trim()
            ?.takeIf { it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true) }
            ?.let { runCatching { Uri.parse(it) }.getOrNull() }

        return executeWithExponentialBackoff(
            maxRetries = maxRetries,
            onRetryScheduled = { attempt, delayMs, err ->
                val storageErr = err as? StorageException ?: err.cause as? StorageException
                val isSessionStale = storageErr?.errorCode == StorageException.ERROR_OBJECT_NOT_FOUND ||
                    storageErr?.httpResultCode in setOf(404, 410) ||
                    err.message?.contains("-13010") == true
                if (activeSessionUri != null && isSessionStale) {
                    activeSessionUri = null
                    onSessionUriUpdated("")
                }
                onRetryWait(attempt, delayMs)
            }
        ) { _ ->
            // Har attempt se pehle FirebaseAuth session aur ID token verify karein (-13020 guard)
            val authUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
                ?: throw IllegalStateException("लॉगिन सत्र समाप्त हो गया है। कृपया दोबारा साइन-इन करें। (-13020)")
            var idToken = runCatching { authUser.getIdToken(false).await().token }.getOrNull()
            if (idToken.isNullOrBlank()) {
                idToken = runCatching { authUser.getIdToken(true).await().token }.getOrNull()
            }
            if (idToken.isNullOrBlank()) {
                throw IllegalStateException("सत्र रीफ़्रेश नहीं हो सका। कृपया दोबारा साइन-इन करें। (-13020)")
            }

            val task = activeSessionUri?.let { resumeUri ->
                Log.i(TAG, "Resuming chunked upload via saved uploadSessionUri for ${storageRef.path}")
                storageRef.putFile(localFileUri, metadata, resumeUri)
            } ?: storageRef.putFile(localFileUri, metadata)

            var lastCapturedSession = activeSessionUri?.toString().orEmpty()
            task.addOnProgressListener { snap ->
                val sessionStr = snap.uploadSessionUri?.toString().orEmpty()
                if (sessionStr.isNotBlank() && sessionStr != lastCapturedSession) {
                    lastCapturedSession = sessionStr
                    activeSessionUri = snap.uploadSessionUri
                    onSessionUriUpdated(sessionStr)
                }
                val total = snap.totalByteCount
                if (total > 0L) {
                    val pct = ((snap.bytesTransferred.toDouble() / total.toDouble()) * 100.0)
                        .toInt()
                        .coerceIn(0, 100)
                    onProgress(pct, snap.bytesTransferred, total)
                }
            }

            val snap = task.await()
            if (!snap.task.isComplete || !snap.task.isSuccessful) {
                throw (snap.error ?: snap.task.exception ?: IllegalStateException("वीडियो अपलोड पूरा नहीं हो सका।"))
            }
            snap.error?.let { throw it }
            if (snap.totalByteCount > 0L && snap.bytesTransferred < snap.totalByteCount) {
                throw IOException("वीडियो अपलोड अधूरा रह गया (${snap.bytesTransferred}/${snap.totalByteCount})।")
            }
            snap
        }
    }

    fun logStorageError(
        tag: String,
        uploadId: String,
        remotePath: String,
        localFilePath: String,
        error: Throwable,
        bucket: String = EXPECTED_STORAGE_BUCKET
    ) {
        val storageEx = error as? StorageException ?: error.cause as? StorageException
        val codeLabel = storageEx?.errorCode?.toString() ?: "N/A"
        val resolvedBucket = bucket.trim().ifBlank {
            remotePath.removePrefix("gs://").substringBefore('/').ifBlank { EXPECTED_STORAGE_BUCKET }
        }
        Log.e(
            tag,
            "StorageError code=$codeLabel uploadId=$uploadId bucket=$resolvedBucket remotePath=$remotePath localPath=$localFilePath msg=${error.localizedMessage ?: error.message}",
            error
        )
    }

    /**
     * यदि -13010 आए और वही reelId Firestore में पहले ही status="ready" + https:// videoUrl के साथ मौजूद है,
     * तो डुप्लीकेट एरर दिखाने के बजाय इसे सफल मानने के लिए सत्यापन करें।
     */
    suspend fun checkExistingPublishedReel(
        context: Context,
        reelId: String
    ): Boolean {
        val cleanId = reelId.trim()
        if (cleanId.isBlank()) return false
        return runCatching {
            val db = FirebaseSamajRepository.getFirestoreInstance(context.applicationContext ?: context)
            val docRef = db.collection("reels").document(cleanId)
            val doc = runCatching {
                docRef.get(com.google.firebase.firestore.Source.SERVER).await()
            }.getOrElse {
                docRef.get().await()
            }
            if (!doc.exists()) return@runCatching false
            val status = doc.getString("status").orEmpty().trim()
            val videoUrl = doc.getString("videoUrl").orEmpty().trim()
                .ifBlank { doc.getString("mediaUrl").orEmpty().trim() }
            val ready = status.isBlank() || status.equals("ready", ignoreCase = true)
            ready && videoUrl.startsWith("https://", ignoreCase = true) && isValidPlayableReelUrl(videoUrl)
        }.getOrDefault(false)
    }

    data class ReelUploadCompletionEvent(
        val uploadId: String,
        val completedAtMillis: Long = System.currentTimeMillis()
    )

    private val lock = Any()
    private val _queueFlow = MutableStateFlow<List<PendingReelUploadItem>>(emptyList())
    val queueFlow: StateFlow<List<PendingReelUploadItem>> = _queueFlow.asStateFlow()

    private val _lastCompletionEventFlow = MutableStateFlow<ReelUploadCompletionEvent?>(null)
    val lastCompletionEventFlow: StateFlow<ReelUploadCompletionEvent?> = _lastCompletionEventFlow.asStateFlow()

    fun consumeCompletionEvent() {
        _lastCompletionEventFlow.value = null
    }

    /**
     * जांचें कि URL सचमुच वैध और प्ले करने योग्य http/https रील लिंक है या नहीं।
     * खाली या अधूरे URL पर न तो queue cleanup ट्रिगर होगा और न ही अधूरा प्लेबैक चलेगा।
     */
    fun isValidPlayableReelUrl(rawUrl: String?): Boolean {
        val trimmed = rawUrl?.trim().orEmpty()
        if (trimmed.length < 12) return false
        if (trimmed.any { it.isWhitespace() }) return false
        val lower = trimmed.lowercase()
        if (lower == "null" || lower == "undefined" || lower.contains("pending") && !lower.startsWith("http")) {
            return false
        }
        if (!lower.startsWith("https://") && !lower.startsWith("http://")) return false
        return runCatching {
            val uri = android.net.Uri.parse(trimmed)
            val host = uri.host.orEmpty()
            host.isNotBlank() && host.contains('.')
        }.getOrElse {
            trimmed.substringAfter("://", "").substringBefore('/').contains('.')
        }
    }

    const val CACHE_REELS_DIR_NAME = "reels"

    fun getQueueDir(context: Context): File {
        return File(context.applicationContext.filesDir, PENDING_REELS_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }
    }

    fun getStagingFileForUpload(context: Context, uploadId: String, ext: String = "mp4"): File {
        val safeId = uploadId.trim().replace(Regex("[^a-zA-Z0-9_.-]"), "_").ifBlank {
            "reel_${System.currentTimeMillis()}"
        }
        val safeExt = ext.trim().lowercase().takeIf { it in setOf("mp4", "webm", "mov", "3gp") } ?: "mp4"
        return File(getQueueDir(context), "$safeId.$safeExt")
    }

    /**
     * Strictly verify karein ki file durable folder filesDir/reel_uploads/ mein hi hai.
     */
    fun isInsideDurableReelUploadsDir(context: Context, file: File): Boolean {
        return runCatching {
            val canonical = file.canonicalFile
            val durableRoot = File(context.applicationContext.filesDir, PENDING_REELS_DIR_NAME).canonicalFile
            canonical.path.startsWith(durableRoot.path + File.separator)
        }.getOrDefault(false)
    }

    /**
     * Kya yeh file app ke surakshit reel folder (filesDir/reel_uploads/ ya purana cacheDir/reels/) mein hai?
     */
    fun isInsideManagedReelsDir(context: Context, file: File): Boolean {
        return runCatching {
            val canonical = file.canonicalFile
            val durableRoot = File(context.applicationContext.filesDir, PENDING_REELS_DIR_NAME).canonicalFile
            val legacyCacheRoot = File(context.applicationContext.cacheDir, CACHE_REELS_DIR_NAME).canonicalFile
            canonical.path.startsWith(durableRoot.path + File.separator) ||
                canonical.path.startsWith(legacyCacheRoot.path + File.separator)
        }.getOrDefault(false)
    }

    /**
     * गैलरी से वीडियो चुनते ही तुरंत ContentResolver से filesDir/reel_uploads/<uploadId>.mp4 में
     * असली अपरिवर्तनीय (immutable) फ़ाइल कॉपी करें और जांचें कि फाइल मौजूद है, साइज > 0 है और mimeType "video/" से शुरू होता है।
     */
    fun copyAndValidatePickedVideo(
        context: Context,
        sourceUri: android.net.Uri,
        uploadId: String? = null,
        maxBytes: Long = 150L * 1024L * 1024L
    ): Result<Pair<File, String>> = runCatching {
        val appContext = context.applicationContext ?: context
        // जहां संभव हो persistable read permission ले लें
        runCatching {
            appContext.contentResolver.takePersistableUriPermission(
                sourceUri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val detectedMime = runCatching {
            appContext.contentResolver.getType(sourceUri)
        }.getOrNull().orEmpty().trim()
        val rawStr = sourceUri.toString().lowercase()
        val resolvedMime = when {
            detectedMime.startsWith("video/", ignoreCase = true) -> detectedMime
            rawStr.endsWith(".webm") -> "video/webm"
            rawStr.endsWith(".mov") -> "video/quicktime"
            rawStr.endsWith(".3gp") -> "video/3gpp"
            rawStr.endsWith(".mp4") -> "video/mp4"
            detectedMime.isNotBlank() && !detectedMime.startsWith("video/", ignoreCase = true) -> {
                throw IllegalArgumentException("यह वीडियो फ़ाइल नहीं है ($detectedMime)। कृपया सही वीडियो चुनें।")
            }
            else -> "video/mp4"
        }
        val ext = when {
            resolvedMime.contains("webm", ignoreCase = true) -> "webm"
            resolvedMime.contains("3gpp", ignoreCase = true) -> "3gp"
            resolvedMime.contains("quicktime", ignoreCase = true) -> "mov"
            else -> "mp4"
        }

        // StorageException -13010 se bachne ke liye har picked video ko filesDir/reel_uploads/<uploadId>.mp4 mein stage karein
        val resolvedUploadId = uploadId?.trim().takeIf { !it.isNullOrBlank() }
            ?: "reel_${System.currentTimeMillis()}"
        val destFile = getStagingFileForUpload(appContext, resolvedUploadId, "mp4")
        // Agar wahi durable file pehle se staged aur non-empty hai to dobara copy na karein
        if (sourceUri.scheme.equals("file", ignoreCase = true) &&
            sourceUri.path?.let { runCatching { File(it).canonicalPath == destFile.canonicalPath }.getOrDefault(false) } == true &&
            isInsideDurableReelUploadsDir(appContext, destFile) &&
            destFile.exists() && destFile.length() > 0L
        ) {
            Log.i(TAG, "Reusing verified staged reel: uploadId=$resolvedUploadId path=${destFile.absolutePath} bytes=${destFile.length()}")
            return@runCatching destFile to resolvedMime
        }

        val tempFile = File(getQueueDir(appContext), "${resolvedUploadId}.part")
        val inputStream = if (sourceUri.scheme.equals("file", ignoreCase = true)) {
            val path = sourceUri.path.orEmpty()
            if (path.isNotBlank()) java.io.FileInputStream(File(path)) else null
        } else {
            appContext.contentResolver.openInputStream(sourceUri)
        } ?: throw IllegalStateException("वीडियो फ़ाइल पढ़ी नहीं जा सकी। कृपया गैलरी से दूसरा वीडियो चुनें।")

        inputStream.use { input ->
            java.io.FileOutputStream(tempFile).use { output ->
                val buffer = ByteArray(64 * 1024)
                var totalBytes = 0L
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    totalBytes += read
                    if (totalBytes > maxBytes) {
                        runCatching { tempFile.delete() }
                        throw IllegalArgumentException("वीडियो फ़ाइल 150 MB से छोटी होनी चाहिए।")
                    }
                    output.write(buffer, 0, read)
                }
                output.flush()
            }
        }

        if (!tempFile.exists() || tempFile.length() <= 0L) {
            runCatching { tempFile.delete() }
            throw IllegalStateException("वीडियो कॉपी अधूरी रही या फ़ाइल खाली है। कृपया दूसरा वीडियो चुनें।")
        }
        if (destFile.exists()) runCatching { destFile.delete() }
        if (!tempFile.renameTo(destFile)) {
            tempFile.copyTo(destFile, overwrite = true)
            runCatching { tempFile.delete() }
        }

        if (!destFile.exists() || destFile.length() <= 0L) {
            runCatching { destFile.delete() }
            throw IllegalStateException("वीडियो कॉपी अधूरी रही या फ़ाइल खाली है। कृपया दूसरा वीडियो चुनें।")
        }
        if (!resolvedMime.startsWith("video/", ignoreCase = true)) {
            runCatching { destFile.delete() }
            throw IllegalArgumentException("चयनित फ़ाइल वैध वीडियो (video/*) नहीं है।")
        }
        Log.i(TAG, "Staged reel video: uploadId=$resolvedUploadId localFilePath=${destFile.absolutePath} bytes=${destFile.length()}")
        destFile to resolvedMime
    }

    /**
     * वीडियो के पहले फ्रेम से थंबनेल JPEG बनाकर Firebase Storage में reels/{uid}/{reelId}_thumb.jpg पर अपलोड करें।
     * थंबनेल विफल होने पर भी रील अपलोड बिल्कुल नहीं रुकेगा (सुरक्षित रूप से खाली स्ट्रिंग लौटाता है)।
     */
    suspend fun extractAndUploadReelThumbnail(
        videoFile: File,
        uid: String,
        reelId: String
    ): String {
        if (!videoFile.exists() || videoFile.length() <= 0L || uid.isBlank() || reelId.isBlank()) {
            return ""
        }
        return runCatching {
            val retriever = android.media.MediaMetadataRetriever()
            val frame = try {
                retriever.setDataSource(videoFile.absolutePath)
                retriever.getFrameAtTime(0L, android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: retriever.getFrameAtTime(500_000L, android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            } finally {
                runCatching { retriever.release() }
            } ?: return@runCatching ""

            val maxDim = 720
            val scaled = if (frame.width > maxDim || frame.height > maxDim) {
                val scale = maxDim.toFloat() / maxOf(frame.width, frame.height).toFloat()
                android.graphics.Bitmap.createScaledBitmap(
                    frame,
                    (frame.width * scale).toInt().coerceAtLeast(1),
                    (frame.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else frame

            val outStream = java.io.ByteArrayOutputStream()
            scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 80, outStream)
            val jpegBytes = outStream.toByteArray()
            if (scaled !== frame) runCatching { scaled.recycle() }
            runCatching { frame.recycle() }
            if (jpegBytes.isEmpty()) return@runCatching ""

            val thumbRef = getConfiguredStorage().reference
                .child("reels/$uid/${reelId}_thumb.jpg")
            val remoteThumbPath = "gs://${thumbRef.bucket}/${thumbRef.path}"
            val meta = com.google.firebase.storage.StorageMetadata.Builder()
                .setContentType("image/jpeg")
                .build()
            val snap = com.google.android.gms.tasks.Tasks.await(thumbRef.putBytes(jpegBytes, meta))
            val url = com.google.android.gms.tasks.Tasks.await(snap.storage.downloadUrl).toString().trim()
            if (url.startsWith("https://", ignoreCase = true)) url else {
                Log.w(TAG, "Thumbnail downloadUrl invalid for uploadId=$reelId remotePath=$remoteThumbPath")
                ""
            }
        }.onFailure { t ->
            logStorageError(
                tag = TAG,
                uploadId = reelId,
                remotePath = "gs://$EXPECTED_STORAGE_BUCKET/reels/$uid/${reelId}_thumb.jpg",
                localFilePath = videoFile.absolutePath,
                error = t,
                bucket = EXPECTED_STORAGE_BUCKET
            )
            Log.w(TAG, "थंबनेल बनाना/अपलोड छोड़ दिया गया (रील अपलोड जारी रहेगा): ${t.message}")
        }.getOrDefault("")
    }

    fun loadQueue(context: Context): List<PendingReelUploadItem> {
        val appContext = context.applicationContext ?: context
        val staleIdsToCancel = mutableListOf<String>()
        val loaded = synchronized(lock) {
            val rawList = readListLocked(appContext)
            val kept = mutableListOf<PendingReelUploadItem>()
            rawList.forEach { item ->
                val isCompleted = item.status == ReelUploadStatus.COMPLETED
                val isMissingFileFailure = item.status == ReelUploadStatus.FAILED && !item.hasValidLocalFile(appContext)
                if (isCompleted || isMissingFileFailure) {
                    staleIdsToCancel.add(item.id)
                } else {
                    kept.add(item)
                }
            }
            if (kept.size != rawList.size) {
                writeListLocked(appContext, kept)
            }
            kept.toList()
        }
        staleIdsToCancel.forEach { staleId ->
            runCatching { WorkManager.getInstance(appContext).cancelUniqueWork(uniqueWorkName(staleId)) }
        }
        _queueFlow.value = loaded
        return loaded
    }

    fun getItem(context: Context, id: String): PendingReelUploadItem? {
        if (id.isBlank()) return null
        val appContext = context.applicationContext ?: context
        return synchronized(lock) {
            readListLocked(appContext).firstOrNull { it.id == id }
        }
    }

    fun upsertItem(context: Context, item: PendingReelUploadItem) {
        val appContext = context.applicationContext ?: context
        val updatedList = synchronized(lock) {
            val current = readListLocked(appContext).toMutableList()
            val idx = current.indexOfFirst { it.id == item.id }
            val stamped = item.copy(updatedAtMillis = System.currentTimeMillis())
            if (idx >= 0) {
                current[idx] = stamped
            } else {
                current.add(0, stamped)
            }
            val active = current.filter { it.status != ReelUploadStatus.COMPLETED }
            writeListLocked(appContext, active)
            active
        }
        _queueFlow.value = updatedList
    }

    fun markFailed(context: Context, id: String, errorMessage: String, incrementRetry: Boolean = false) {
        val appContext = context.applicationContext ?: context
        val updatedList = synchronized(lock) {
            val current = readListLocked(appContext).toMutableList()
            val idx = current.indexOfFirst { it.id == id }
            if (idx >= 0) {
                val existing = current[idx]
                current[idx] = existing.copy(
                    status = ReelUploadStatus.FAILED,
                    errorMessage = errorMessage.take(240),
                    retryCount = if (incrementRetry) existing.retryCount + 1 else existing.retryCount,
                    updatedAtMillis = System.currentTimeMillis()
                )
                writeListLocked(appContext, current)
            }
            current.filter { it.status != ReelUploadStatus.COMPLETED }
        }
        _queueFlow.value = updatedList
    }

    fun markUploading(context: Context, id: String, statusLabel: String = "") {
        val appContext = context.applicationContext ?: context
        val updatedList = synchronized(lock) {
            val current = readListLocked(appContext).toMutableList()
            val idx = current.indexOfFirst { it.id == id }
            if (idx >= 0) {
                current[idx] = current[idx].copy(
                    status = ReelUploadStatus.UPLOADING,
                    errorMessage = null,
                    statusLabel = statusLabel.ifBlank { current[idx].statusLabel },
                    updatedAtMillis = System.currentTimeMillis()
                )
                writeListLocked(appContext, current)
            }
            current.filter { it.status != ReelUploadStatus.COMPLETED }
        }
        _queueFlow.value = updatedList
    }

    // Live 0-100% upload progress aur uploadSessionUri ko queueFlow mein update aur disk par throttle-save karein
    fun updateUploadProgress(
        context: Context,
        id: String,
        progressPercent: Int,
        statusLabel: String = "",
        uploadSessionUri: String? = null,
        compressedApplied: Boolean? = null
    ) {
        val appContext = context.applicationContext ?: context
        val clampedPct = progressPercent.coerceIn(0, 100)
        val lastSavedPct = lastPersistedProgressMap[id] ?: -10
        val shouldPersistNow = uploadSessionUri != null ||
            compressedApplied != null ||
            kotlin.math.abs(clampedPct - lastSavedPct) >= 5 ||
            clampedPct >= 99

        val updatedList = synchronized(lock) {
            val current = _queueFlow.value.ifEmpty { readListLocked(appContext) }.toMutableList()
            val idx = current.indexOfFirst { it.id == id }
            if (idx >= 0) {
                val existing = current[idx]
                val nextItem = existing.copy(
                    status = ReelUploadStatus.UPLOADING,
                    errorMessage = null,
                    progressPercent = clampedPct,
                    statusLabel = statusLabel.ifBlank { existing.statusLabel },
                    uploadSessionUri = uploadSessionUri ?: existing.uploadSessionUri,
                    compressedApplied = compressedApplied ?: existing.compressedApplied,
                    updatedAtMillis = System.currentTimeMillis()
                )
                current[idx] = nextItem
                if (shouldPersistNow) {
                    lastPersistedProgressMap[id] = clampedPct
                    writeListLocked(appContext, current)
                }
            }
            current.filter { it.status != ReelUploadStatus.COMPLETED }
        }
        _queueFlow.value = updatedList
    }

    // Automatic WorkManager backoff retry ke dauraan card ko FAILED dikhane ke bajay PENDING status rakhein
    fun markWaitingRetry(
        context: Context,
        id: String,
        statusLabel: String,
        incrementRetry: Boolean = true
    ) {
        val appContext = context.applicationContext ?: context
        val updatedList = synchronized(lock) {
            val current = readListLocked(appContext).toMutableList()
            val idx = current.indexOfFirst { it.id == id }
            if (idx >= 0) {
                val existing = current[idx]
                current[idx] = existing.copy(
                    status = ReelUploadStatus.PENDING,
                    errorMessage = null,
                    statusLabel = statusLabel,
                    retryCount = if (incrementRetry) existing.retryCount + 1 else existing.retryCount,
                    updatedAtMillis = System.currentTimeMillis()
                )
                writeListLocked(appContext, current)
            }
            current.filter { it.status != ReelUploadStatus.COMPLETED }
        }
        _queueFlow.value = updatedList
    }

    fun markCompletedAndCleanup(context: Context, id: String, deleteLocalFile: Boolean = true) {
        markCompletedAndCleanupMatching(
            context = context,
            uploadId = id,
            deleteLocalFile = deleteLocalFile,
            clearOwnerStaleFailures = false,
            emitCompletionEvent = false
        )
    }

    fun markCompletedAndCleanupMatching(
        context: Context,
        uploadId: String,
        draftId: String? = null,
        localFilePath: String? = null,
        ownerUid: String? = null,
        title: String? = null,
        caption: String? = null,
        eventTimestampMillis: Long = System.currentTimeMillis(),
        deleteLocalFile: Boolean = true,
        clearOwnerStaleFailures: Boolean = true,
        emitCompletionEvent: Boolean = true
    ) {
        val appContext = context.applicationContext ?: context
        val pendingRoot = runCatching { getQueueDir(appContext).canonicalFile }.getOrNull()
        val normalizedTargetPath = localFilePath?.trim()?.takeIf { it.isNotBlank() }?.let { raw ->
            runCatching { File(raw).canonicalPath }.getOrNull()
        }
        val normDraftId = draftId?.trim().orEmpty()
        val normTitle = title?.trim().orEmpty()
        val normCaption = caption?.trim().orEmpty()
        val normOwner = ownerUid?.trim().orEmpty()
        val targetTimeKeys = titleTimestampFingerprintCandidates(normOwner, normTitle, eventTimestampMillis)

        val filesToDelete = mutableSetOf<File>()
        val idsToCancel = mutableSetOf<String>()

        val updatedList = synchronized(lock) {
            val current = readListLocked(appContext)
            val kept = mutableListOf<PendingReelUploadItem>()

            // पहले exact uploadId / draftId से स्थानीय कॉपी path भी खोज लें ताकि सभी डुप्लीकेट साफ़ हों
            val exactItem = current.firstOrNull {
                it.id == uploadId || (normDraftId.isNotBlank() && (it.draftId == normDraftId || it.id == normDraftId))
            }
            val effectiveTargetPath = normalizedTargetPath ?: exactItem?.resolveSafeLocalFile(appContext)?.canonicalPath

            if (deleteLocalFile && !effectiveTargetPath.isNullOrBlank()) {
                runCatching {
                    val candidate = File(effectiveTargetPath).canonicalFile
                    if (isInsideManagedReelsDir(appContext, candidate)) {
                        filesToDelete.add(candidate)
                    }
                }
            }

            current.forEach { item ->
                val itemSafeFile = item.resolveSafeLocalFile(appContext)
                val isExactMatch = item.id == uploadId ||
                    (item.draftId.isNotBlank() && item.draftId == uploadId)
                val isDraftIdMatch = normDraftId.isNotBlank() &&
                    (item.draftId == normDraftId || item.id == normDraftId)
                val isSameLocalFile = !effectiveTargetPath.isNullOrBlank() &&
                    itemSafeFile?.canonicalPath == effectiveTargetPath
                val itemFp = draftFingerprint(item.ownerUid, item.title, item.caption)
                val itemTsKey = titleTimestampFingerprint(item.ownerUid, item.title, item.createdAtMillis.takeIf { it > 0L } ?: item.updatedAtMillis)
                val isDraftFpMatch = normDraftId.isNotBlank() && item.draftId == normDraftId
                val isFingerprintMatch = itemFp.isNotBlank() && itemFp == draftFingerprint(normOwner, normTitle, normCaption)
                val isTsMatch = itemTsKey.isNotBlank() && itemTsKey in targetTimeKeys
                val isMissingFile = !item.hasValidLocalFile(appContext)
                // Upload success ya auth-reset par usi owner ke purane -13010 / -13020 / missing-file Retry cards saaf karein
                val isOwnerStaleFailure = clearOwnerStaleFailures &&
                    normOwner.isNotBlank() &&
                    item.ownerUid == normOwner &&
                    item.status == ReelUploadStatus.FAILED &&
                    (isStaleMissingFileError(item.errorMessage) ||
                        item.errorMessage?.contains("-13010", ignoreCase = true) == true ||
                        item.errorMessage?.contains("-13020", ignoreCase = true) == true)
                val isActiveNow = isUploadActive(item.id)

                val shouldRemove = !isActiveNow && (
                    item.status == ReelUploadStatus.COMPLETED ||
                    isExactMatch ||
                    isDraftIdMatch ||
                    isSameLocalFile ||
                    isDraftFpMatch ||
                    isFingerprintMatch ||
                    isTsMatch ||
                    isMissingFile ||
                    isOwnerStaleFailure
                )

                if (shouldRemove) {
                    idsToCancel.add(item.id)
                    if (deleteLocalFile &&
                        (isExactMatch || isDraftIdMatch || isSameLocalFile) &&
                        itemSafeFile != null
                    ) {
                        filesToDelete.add(itemSafeFile)
                    }
                } else {
                    kept.add(item)
                }
            }

            writeListLocked(appContext, kept)
            kept.toList()
        }

        idsToCancel.forEach { id ->
            runCatching { WorkManager.getInstance(appContext).cancelUniqueWork(uniqueWorkName(id)) }
        }
        _queueFlow.value = updatedList

        // केवल उसी पूर्ण हुए uploadId/मैचिंग स्थानीय कॉपी को सुरक्षित रील फ़ोल्डर से हटाएँ (सक्रिय अपलोड कभी नहीं)
        filesToDelete.forEach { f ->
            runCatching {
                if (isInsideManagedReelsDir(appContext, f) && f.exists()) f.delete()
            }
        }

        if (emitCompletionEvent && uploadId.isNotBlank()) {
            _lastCompletionEventFlow.value = ReelUploadCompletionEvent(
                uploadId = uploadId,
                completedAtMillis = System.currentTimeMillis()
            )
        }
    }

    fun draftFingerprint(ownerUid: String, title: String, caption: String): String {
        val u = ownerUid.trim().lowercase()
        val t = title.trim().lowercase()
        val c = caption.trim().lowercase()
        if (u.isBlank() || t.isBlank()) return ""
        return "$u|$t|$c"
    }

    fun titleTimestampFingerprint(ownerUid: String, title: String, timestampMillis: Long): String {
        val u = ownerUid.trim().lowercase()
        val t = title.trim().lowercase()
        if (u.isBlank() || t.isBlank() || timestampMillis <= 0L) return ""
        val bucket = timestampMillis / TIMESTAMP_BUCKET_MILLIS
        return "$u|$t|ts_$bucket"
    }

    fun titleTimestampFingerprintCandidates(
        ownerUid: String,
        title: String,
        timestampMillis: Long
    ): Set<String> {
        val u = ownerUid.trim().lowercase()
        val t = title.trim().lowercase()
        if (u.isBlank() || t.isBlank() || timestampMillis <= 0L) return emptySet()
        val bucket = timestampMillis / TIMESTAMP_BUCKET_MILLIS
        return setOf(
            "$u|$t|ts_${bucket - 1}",
            "$u|$t|ts_$bucket",
            "$u|$t|ts_${bucket + 1}"
        )
    }

    fun reconcileWithPublishedReels(
        context: Context,
        publishedReelIds: Set<String>,
        publishedDraftKeys: Set<String> = emptySet(),
        publishedTitleTimestampKeys: Set<String> = emptySet()
    ) {
        val appContext = context.applicationContext ?: context
        val pendingRoot = runCatching { getQueueDir(appContext).canonicalFile }.getOrNull()
        val filesToDelete = mutableSetOf<File>()
        val idsToCancel = mutableSetOf<String>()
        var changed = false

        val updatedList = synchronized(lock) {
            val current = readListLocked(appContext)
            if (current.isEmpty()) return@synchronized emptyList()
            val kept = mutableListOf<PendingReelUploadItem>()
            current.forEach { item ->
                val fp = draftFingerprint(item.ownerUid, item.title, item.caption)
                val tsKey = titleTimestampFingerprint(
                    item.ownerUid,
                    item.title,
                    item.createdAtMillis.takeIf { it > 0L } ?: item.updatedAtMillis
                )
                val matchesPublishedId = item.id in publishedReelIds ||
                    (item.draftId.isNotBlank() && item.draftId in publishedReelIds)
                val matchesPublishedDraft = item.status != ReelUploadStatus.UPLOADING &&
                    fp.isNotBlank() && fp in publishedDraftKeys
                val matchesPublishedTitleTs = item.status != ReelUploadStatus.UPLOADING &&
                    tsKey.isNotBlank() && tsKey in publishedTitleTimestampKeys
                val isMissingFileStale = item.status == ReelUploadStatus.FAILED &&
                    (!item.hasValidLocalFile(appContext) || isStaleMissingFileError(item.errorMessage))

                val isActivelyUploading = isUploadActive(item.id)
                if (!isActivelyUploading && (
                    item.status == ReelUploadStatus.COMPLETED ||
                    matchesPublishedId ||
                    matchesPublishedDraft ||
                    matchesPublishedTitleTs ||
                    isMissingFileStale
                )) {
                    changed = true
                    idsToCancel.add(item.id)
                    if (matchesPublishedId) {
                        item.resolveSafeLocalFile(appContext)?.let { filesToDelete.add(it) }
                    }
                } else {
                    kept.add(item)
                }
            }
            if (changed) {
                writeListLocked(appContext, kept)
            }
            kept.toList()
        }

        if (!changed) return
        idsToCancel.forEach { id ->
            runCatching { WorkManager.getInstance(appContext).cancelUniqueWork(uniqueWorkName(id)) }
        }
        _queueFlow.value = updatedList
        filesToDelete.forEach { f ->
            runCatching {
                if (isInsideManagedReelsDir(appContext, f) && f.exists()) f.delete()
            }
        }
    }

    fun isStaleMissingFileError(message: String?): Boolean {
        val m = message?.trim().orEmpty()
        if (m.isBlank()) return false
        return m.contains("does not exist", ignoreCase = true) ||
            m.contains("object does not exist", ignoreCase = true) ||
            m.contains("file missing", ignoreCase = true) ||
            m.contains("not found", ignoreCase = true) ||
            m.contains("उपलब्ध नहीं", ignoreCase = true) ||
            m.contains("समाप्त हो गई", ignoreCase = true)
    }

    fun discardItem(context: Context, id: String) {
        val appContext = context.applicationContext ?: context
        runCatching {
            WorkManager.getInstance(appContext).cancelUniqueWork(uniqueWorkName(id))
        }
        markCompletedAndCleanup(appContext, id, deleteLocalFile = true)
    }

    fun enqueueBackgroundUpload(context: Context, item: PendingReelUploadItem): Boolean {
        val appContext = context.applicationContext ?: context
        if (isUploadActive(item.id)) {
            Log.i(TAG, "Single-flight guard: skipping duplicate enqueue for active uploadId=${item.id}")
            return true
        }
        if (!item.hasValidLocalFile(appContext)) {
            markFailed(appContext, item.id, "स्थानीय वीडियो कॉपी उपलब्ध नहीं है। कृपया गैलरी से दोबारा चुनें।")
            return false
        }
        upsertItem(
            appContext,
            item.copy(
                status = ReelUploadStatus.PENDING,
                errorMessage = null
            )
        )
        return scheduleWork(appContext, item.id, replaceExisting = false)
    }

    fun retryItem(context: Context, id: String): Boolean {
        val appContext = context.applicationContext ?: context
        if (isUploadActive(id)) {
            Log.i(TAG, "Single-flight guard: uploadId=$id already active, skipping duplicate Retry work")
            return true
        }
        val item = getItem(appContext, id) ?: return false
        if (!item.hasValidLocalFile(appContext)) {
            markFailed(appContext, id, "स्थानीय वीडियो कॉपी समाप्त हो गई है। कृपया गैलरी से दोबारा चुनें।")
            return false
        }
        upsertItem(
            appContext,
            item.copy(
                status = ReelUploadStatus.PENDING,
                errorMessage = null,
                retryCount = item.retryCount + 1
            )
        )
        return scheduleWork(appContext, id, replaceExisting = true)
    }

    fun resumeIncompleteUploads(context: Context) {
        val appContext = context.applicationContext ?: context
        val queue = loadQueue(appContext)
        val staleCutoffMs = System.currentTimeMillis() - 24L * 60L * 60L * 1000L
        queue.filter { it.status == ReelUploadStatus.PENDING || it.status == ReelUploadStatus.UPLOADING }
            .forEach { item ->
                if (isUploadActive(item.id)) return@forEach
                val isExpired = item.updatedAtMillis > 0L && item.updatedAtMillis < staleCutoffMs
                if (!isExpired && item.hasValidLocalFile(appContext)) {
                    // पहले से चल रहे बैकग्राउंड अपलोड को दोबारा शुरू न करें (deduplicate)
                    scheduleWork(appContext, item.id, replaceExisting = false)
                } else {
                    // गायब फ़ाइल या 24 घंटे से पुरानी अधूरी एंट्री को हटाएँ ताकि नए अपलोड में न मिले
                    markCompletedAndCleanup(appContext, item.id, deleteLocalFile = false)
                }
            }
    }

    private fun scheduleWork(context: Context, id: String, replaceExisting: Boolean = false): Boolean {
        return runCatching {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = OneTimeWorkRequestBuilder<ReelUploadWorker>()
                .setConstraints(constraints)
                .setInputData(workDataOf(KEY_INPUT_UPLOAD_ID to id))
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15L, TimeUnit.SECONDS)
                .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                .addTag(WORK_TAG)
                .build()
            val policy = if (replaceExisting) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP
            WorkManager.getInstance(context)
                .enqueueUniqueWork(uniqueWorkName(id), policy, request)
            true
        }.onFailure { t ->
            Log.w(TAG, "WorkManager enqueue warning for $id: ${t.message}")
        }.getOrDefault(false)
    }

    private fun uniqueWorkName(id: String): String = "reel_upload_$id"

    private fun readListLocked(context: Context): List<PendingReelUploadItem> {
        return runCatching {
            val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_QUEUE_JSON, null)
                .orEmpty()
            if (raw.isBlank()) return emptyList()
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    PendingReelUploadItem.fromJson(arr.optJSONObject(i))?.let { add(it) }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun writeListLocked(context: Context, items: List<PendingReelUploadItem>) {
        runCatching {
            val arr = JSONArray()
            items.take(25).forEach { arr.put(it.toJson()) }
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_QUEUE_JSON, arr.toString())
                .apply()
        }.onFailure { t ->
            Log.w(TAG, "Queue persist warning: ${t.message}")
        }
    }
}
