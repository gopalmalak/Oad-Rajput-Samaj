package com.example.data

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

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
    val ownerUid: String,
    val localFilePath: String,
    val mimeType: String = "video/mp4",
    val ext: String = "mp4",
    val isOfficialAnnouncement: Boolean = false,
    val isPinnedTop: Boolean = false,
    val authorName: String = "",
    val authorLocation: String = "",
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
            val pendingRoot = File(context.filesDir, ReelUploadQueueManager.PENDING_REELS_DIR_NAME).canonicalFile
            val candidate = File(localFilePath).canonicalFile
            if (candidate.path.startsWith(pendingRoot.path + File.separator)) candidate else null
        }.getOrNull()
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("ownerUid", ownerUid)
        put("localFilePath", localFilePath)
        put("mimeType", mimeType)
        put("ext", ext)
        put("isOfficialAnnouncement", isOfficialAnnouncement)
        put("isPinnedTop", isPinnedTop)
        put("authorName", authorName)
        put("authorLocation", authorLocation)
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
                ownerUid = obj.optString("ownerUid").trim(),
                localFilePath = path,
                mimeType = obj.optString("mimeType", "video/mp4").ifBlank { "video/mp4" },
                ext = obj.optString("ext", "mp4").ifBlank { "mp4" },
                isOfficialAnnouncement = obj.optBoolean("isOfficialAnnouncement", false),
                isPinnedTop = obj.optBoolean("isPinnedTop", false),
                authorName = obj.optString("authorName"),
                authorLocation = obj.optString("authorLocation"),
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
    private const val PREFS_NAME = "samaj_reel_upload_queue_prefs"
    private const val KEY_QUEUE_JSON = "pending_reel_uploads_json"
    private const val WORK_TAG = "samaj_reel_upload_work"
    const val KEY_INPUT_UPLOAD_ID = "upload_id"

    private val lock = Any()
    private val _queueFlow = MutableStateFlow<List<PendingReelUploadItem>>(emptyList())
    val queueFlow: StateFlow<List<PendingReelUploadItem>> = _queueFlow.asStateFlow()

    fun getQueueDir(context: Context): File {
        return File(context.applicationContext.filesDir, PENDING_REELS_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }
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

    fun markUploading(context: Context, id: String) {
        val appContext = context.applicationContext ?: context
        val updatedList = synchronized(lock) {
            val current = readListLocked(appContext).toMutableList()
            val idx = current.indexOfFirst { it.id == id }
            if (idx >= 0) {
                current[idx] = current[idx].copy(
                    status = ReelUploadStatus.UPLOADING,
                    errorMessage = null,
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
            clearOwnerStaleFailures = false
        )
    }

    fun markCompletedAndCleanupMatching(
        context: Context,
        uploadId: String,
        localFilePath: String? = null,
        ownerUid: String? = null,
        title: String? = null,
        caption: String? = null,
        deleteLocalFile: Boolean = true,
        clearOwnerStaleFailures: Boolean = true
    ) {
        val appContext = context.applicationContext ?: context
        val pendingRoot = runCatching { getQueueDir(appContext).canonicalFile }.getOrNull()
        val normalizedTargetPath = localFilePath?.trim()?.takeIf { it.isNotBlank() }?.let { raw ->
            runCatching { File(raw).canonicalPath }.getOrNull()
        }
        val normTitle = title?.trim().orEmpty()
        val normCaption = caption?.trim().orEmpty()
        val normOwner = ownerUid?.trim().orEmpty()

        val filesToDelete = mutableSetOf<File>()
        val idsToCancel = mutableSetOf<String>()

        val updatedList = synchronized(lock) {
            val current = readListLocked(appContext)
            val kept = mutableListOf<PendingReelUploadItem>()

            // पहले exact uploadId से स्थानीय कॉपी path भी खोज लें ताकि डुप्लीकेट draft साफ़ हों
            val exactItem = current.firstOrNull { it.id == uploadId }
            val effectiveTargetPath = normalizedTargetPath ?: exactItem?.resolveSafeLocalFile(appContext)?.canonicalPath

            if (deleteLocalFile && !effectiveTargetPath.isNullOrBlank() && pendingRoot != null) {
                runCatching {
                    val candidate = File(effectiveTargetPath).canonicalFile
                    if (candidate.path.startsWith(pendingRoot.path + File.separator)) {
                        filesToDelete.add(candidate)
                    }
                }
            }

            current.forEach { item ->
                val itemSafeFile = item.resolveSafeLocalFile(appContext)
                val isExactMatch = item.id == uploadId
                val isSameLocalFile = !effectiveTargetPath.isNullOrBlank() &&
                    itemSafeFile?.canonicalPath == effectiveTargetPath
                val isSameDraft = clearOwnerStaleFailures &&
                    item.status != ReelUploadStatus.UPLOADING &&
                    normOwner.isNotBlank() &&
                    item.ownerUid == normOwner &&
                    normTitle.isNotBlank() &&
                    item.title.trim().equals(normTitle, ignoreCase = true) &&
                    item.caption.trim().equals(normCaption, ignoreCase = true)
                val isStaleFailedMissingFile = clearOwnerStaleFailures &&
                    item.status == ReelUploadStatus.FAILED &&
                    !item.hasValidLocalFile(appContext)
                val isStaleOwnerMissingObjectErr = clearOwnerStaleFailures &&
                    item.status == ReelUploadStatus.FAILED &&
                    (normOwner.isBlank() || item.ownerUid == normOwner) &&
                    isStaleMissingFileError(item.errorMessage)

                val shouldRemove = item.status == ReelUploadStatus.COMPLETED ||
                    isExactMatch ||
                    isSameLocalFile ||
                    isSameDraft ||
                    isStaleFailedMissingFile ||
                    isStaleOwnerMissingObjectErr

                if (shouldRemove) {
                    idsToCancel.add(item.id)
                    if (deleteLocalFile && (isExactMatch || isSameLocalFile) && itemSafeFile != null) {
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

        // केवल उसी पूर्ण हुए uploadId/मैचिंग स्थानीय कॉपी को filesDir/reel_uploads/ के भीतर सुरक्षित रूप से हटाएँ
        filesToDelete.forEach { f ->
            runCatching {
                val safe = pendingRoot != null && f.canonicalPath.startsWith(pendingRoot.path + File.separator)
                if (safe && f.exists()) f.delete()
            }
        }
    }

    fun draftFingerprint(ownerUid: String, title: String, caption: String): String {
        val u = ownerUid.trim().lowercase()
        val t = title.trim().lowercase()
        val c = caption.trim().lowercase()
        if (u.isBlank() || t.isBlank()) return ""
        return "$u|$t|$c"
    }

    fun reconcileWithPublishedReels(
        context: Context,
        publishedReelIds: Set<String>,
        publishedDraftKeys: Set<String> = emptySet()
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
                val matchesPublishedId = item.id in publishedReelIds
                val matchesPublishedDraft = item.status != ReelUploadStatus.UPLOADING &&
                    fp.isNotBlank() && fp in publishedDraftKeys
                val isMissingFileStale = item.status == ReelUploadStatus.FAILED &&
                    (!item.hasValidLocalFile(appContext) || isStaleMissingFileError(item.errorMessage))

                if (item.status == ReelUploadStatus.COMPLETED ||
                    matchesPublishedId ||
                    matchesPublishedDraft ||
                    isMissingFileStale
                ) {
                    changed = true
                    idsToCancel.add(item.id)
                    if (matchesPublishedId || matchesPublishedDraft) {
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
                val safe = pendingRoot != null && f.canonicalPath.startsWith(pendingRoot.path + File.separator)
                if (safe && f.exists()) f.delete()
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
        queue.filter { it.status == ReelUploadStatus.PENDING || it.status == ReelUploadStatus.UPLOADING }
            .forEach { item ->
                if (item.hasValidLocalFile(appContext)) {
                    // पहले से चल रहे बैकग्राउंड अपलोड को दोबारा शुरू न करें (deduplicate)
                    scheduleWork(appContext, item.id, replaceExisting = false)
                } else {
                    markFailed(appContext, item.id, "स्थानीय वीडियो कॉपी उपलब्ध नहीं है।")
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
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30L, TimeUnit.SECONDS)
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
