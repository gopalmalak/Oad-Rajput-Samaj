package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.R
import com.example.utils.LiveGpsLocationHelper
import com.example.model.AdminAuditLogEntry
import com.example.model.AdminRole
import com.example.model.AppErrorLogEntry
import com.example.model.AppMaintenanceConfig
import com.example.model.AppOpenPopupBannerConfig
import com.example.model.AppRemoteControlConfig
import com.example.model.AppVersionControlConfig
import com.example.model.RemoteAdControlConfig
import com.example.model.CustomRemoteSection
import com.example.model.RemoteUiConfig
import com.example.model.AnalyticsManualRecord
import com.example.model.AppHealthRevenueSnapshot
import com.example.model.AppHealthStatus
import com.example.model.DailyAnalyticsEntry
import com.example.model.PlanRevenueBreakdown
import com.example.model.RevenueLogEntry
import com.example.model.DynamicFormField
import com.example.model.DynamicListItem
import com.example.model.DynamicModule
import com.example.model.DynamicModuleSubmission
import com.example.model.DynamicModuleTemplateType
import com.google.firebase.firestore.AggregateSource
import com.google.firebase.firestore.Query
import com.example.model.AreaType
import com.example.model.BloodDonorRecord
import com.example.model.BloodGroup
import com.example.model.BloodSosRequest
import com.example.model.BlueTickPlan
import com.example.model.BlueTickPlansCatalog
import com.example.model.BlueTickVerificationRecord
import com.example.model.BroadcastTargetScope
import com.example.model.CallIceCandidate
import com.example.model.CallSession
import com.example.model.CallSignalMessage
import com.example.model.CallStatus
import com.example.model.CallType
import com.example.model.ChatMediaType
import com.example.model.ChatMessage
import com.example.model.ChatRoom
import com.example.model.ChatRoomType
import com.example.model.canonicalizeStateName
import com.example.model.canonicalizeDistrictName

import com.example.model.CommunityBroadcastRecord
import com.example.model.CommunityExpenseRecord
import com.example.model.CondolenceNotice
import com.example.model.DharmashalaBookingRecord
import com.example.model.DharmashalaStayListing
import com.example.model.DigitalDonationReceipt
import com.example.model.DonationCauseItem
import com.example.model.GuidanceResourceItem
import com.example.model.HomeDynamicNoticeBanner
import com.example.model.JobCategory
import com.example.model.KundaliMilanConfig
import com.example.model.LegalAidAdvisorProfile
import com.example.model.LegalAidCategory
import com.example.model.ManglikStatus
import com.example.model.MatrimonyGender
import com.example.model.GenderChangeRequest
import com.example.model.GenderChangeRequestStatus
import com.example.model.MatrimonyProfile
import com.example.model.MemberGender
import com.example.model.SamajBusinessListing
import com.example.model.SamajCalendarEvent
import com.example.model.SamajJobListing
import com.example.model.SamajMember
import com.example.model.isBioDataComplete
import com.example.model.SamajMentorProfile
import com.example.model.SamajPanchayatPoll
import com.example.model.SamajPollOption
import com.example.model.SocialComment
import com.example.model.SocialPost
import com.example.model.SocialReel
import com.example.model.SocialStory
import com.example.model.StayFacilityCategory
import com.example.model.SubAdminCoordinatorRecord
import com.example.model.ToxicWordFilterConfig
import com.example.model.TrustBankAccountConfig
import com.example.model.UgcModerationQueueItem
import com.example.model.WorkType
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.snapshots
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

// startAfter cursor pagination ke liye page result wrapper
data class FirestorePageResult<T>(
    val items: List<T>,
    val lastVisible: DocumentSnapshot? = null,
    val hasMore: Boolean = false,
    val usedIndexFallback: Boolean = false
)

// Complete account deletion cleanup ka summary report
data class AccountDeletionCleanupReport(
    val deletedPostsCount: Int = 0,
    val deletedReelsCount: Int = 0,
    val deletedStorageFilesCount: Int = 0,
    val deletedCoreDocsCount: Int = 0,
    val authDeleted: Boolean = false
)

// Account deletion ke har step ko test aur execute karne ke liye gateway interface
interface AccountDeletionGateway {
    suspend fun deleteUserPosts(uid: String): Int
    suspend fun deleteUserReels(uid: String): Int
    suspend fun deleteUserStorageMedia(uid: String): Int
    suspend fun deleteCoreUserDocuments(uid: String): Int
    suspend fun deleteFirebaseAuthUser(uid: String): Boolean
}

// Page 1 live stream aur startAfter cursor pages ko bina duplicate merge karne ka helper
object FirestorePaginationHelper {
    fun mergePagedPosts(firstPage: List<SocialPost>, extraPages: List<SocialPost>): List<SocialPost> {
        if (extraPages.isEmpty()) return firstPage
        if (firstPage.isEmpty()) return extraPages.distinctBy { it.id }
        val seen = HashSet<String>(firstPage.size + extraPages.size)
        val merged = ArrayList<SocialPost>(firstPage.size + extraPages.size)
        for (post in firstPage) {
            if (post.id.isBlank() || seen.add(post.id)) {
                merged.add(post)
            }
        }
        for (post in extraPages) {
            if (post.id.isBlank() || seen.add(post.id)) {
                merged.add(post)
            }
        }
        return merged
    }

    fun mergePagedReels(firstPage: List<SocialReel>, extraPages: List<SocialReel>): List<SocialReel> {
        if (extraPages.isEmpty()) return firstPage
        if (firstPage.isEmpty()) return extraPages.distinctBy { it.id }
        val seen = HashSet<String>(firstPage.size + extraPages.size)
        val merged = ArrayList<SocialReel>(firstPage.size + extraPages.size)
        for (reel in firstPage) {
            if (reel.id.isBlank() || seen.add(reel.id)) {
                merged.add(reel)
            }
        }
        for (reel in extraPages) {
            if (reel.id.isBlank() || seen.add(reel.id)) {
                merged.add(reel)
            }
        }
        return merged
    }

    fun mergePagedMembers(firstPage: List<SamajMember>, extraPages: List<SamajMember>): List<SamajMember> {
        if (extraPages.isEmpty()) return firstPage
        if (firstPage.isEmpty()) return extraPages.distinctBy { it.uid }
        val seen = HashSet<String>(firstPage.size + extraPages.size)
        val merged = ArrayList<SamajMember>(firstPage.size + extraPages.size)
        for (member in firstPage) {
            if (member.uid.isBlank() || seen.add(member.uid)) {
                merged.add(member)
            }
        }
        for (member in extraPages) {
            if (member.uid.isBlank() || seen.add(member.uid)) {
                merged.add(member)
            }
        }
        return merged
    }
}

sealed class AdminPrivilegeCheckResult {
    data class Authorized(
        val role: AdminRole,
        val stateHindi: String,
        val districtHindi: String,
        val verifiedUid: String = ""
    ) : AdminPrivilegeCheckResult()

    data class Unauthorized(
        val reasonHindi: String
    ) : AdminPrivilegeCheckResult()

    data class FirestoreReadError(
        val errorHindi: String
    ) : AdminPrivilegeCheckResult()
}

/**
 * Live Production Firebase Firestore & Firebase Storage Repository for Oad Rajput Samaj.
 * Uses the provisioned named Firestore database ID from firebase_applet_config.xml exclusively,
 * with safe FirebaseApp bootstrapping so startup never crashes in release builds.
 */
class FirebaseSamajRepository(context: Context) {

    companion object {
        const val NAMED_FIRESTORE_DATABASE_ID = "(default)"
        const val POSTS_PAGE_SIZE = 15L
        const val REELS_PAGE_SIZE = 15L
        const val DIRECTORY_PAGE_SIZE = 25L
        const val STORIES_PAGE_SIZE = 25L
        const val DEFAULT_PAGE_SIZE = POSTS_PAGE_SIZE
        const val PROFILE_SERVER_TIMEOUT_MS = 4000L
        const val AUTHORIZED_SUPER_ADMIN_UID = "6H9FiZlPbmd6PTg3RrJ54hljcSC2"
        const val AUTHORIZED_SUPER_ADMIN_EMAIL = "gopalmalak71@gmail.com"

        @Volatile
        private var persistentCacheConfigured = false

        private val cacheConfigLock = Any()

        private fun configurePersistentCache(instance: FirebaseFirestore): FirebaseFirestore {
            if (persistentCacheConfigured) return instance
            synchronized(cacheConfigLock) {
                if (!persistentCacheConfigured) {
                    runCatching {
                        val settings = firestoreSettings {
                            setLocalCacheSettings(
                                PersistentCacheSettings.newBuilder()
                                    .setSizeBytes(100L * 1024L * 1024L)
                                    .build()
                            )
                        }
                        instance.firestoreSettings = settings
                    }.onFailure { t ->
                        Log.w(
                            "FirebaseSamajRepo",
                            "PersistentCacheSettings skipped (already started or unsupported): ${t.message}"
                        )
                    }
                    persistentCacheConfigured = true
                }
            }
            return instance
        }

        fun getFirestoreInstance(context: Context): FirebaseFirestore {
            val appCtx = context.applicationContext
            com.example.SamajApplication.ensureFirebaseInitialized(appCtx)
            return configurePersistentCache(FirebaseFirestore.getInstance())
        }
    }

    private val appContext: Context = context.applicationContext

    private fun ensureFirebaseInitialized(): Boolean =
        com.example.SamajApplication.ensureFirebaseInitialized(appContext)

    fun isFirebaseAvailable(): Boolean = ensureFirebaseInitialized()

    private val db: FirebaseFirestore by lazy {
        ensureFirebaseInitialized()
        try {
            configurePersistentCache(FirebaseFirestore.getInstance())
        } catch (t: Throwable) {
            Log.w("FirebaseSamajRepo", "Firestore init failed, falling back: ${t.message}")
            FirebaseFirestore.getInstance()
        }
    }

    private fun formatTimestamp(ts: Timestamp?): String {
        val date = ts?.toDate() ?: return "अभी"
        return try {
            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(date)
        } catch (_: Exception) {
            "अभी"
        }
    }

    private fun formatChatTimeLabel(ts: Timestamp?, fallbackMillis: Long = 0L): String {
        val date = ts?.toDate() ?: if (fallbackMillis > 0L) Date(fallbackMillis) else return "अभी"
        return try {
            val nowCal = java.util.Calendar.getInstance()
            val msgCal = java.util.Calendar.getInstance().apply { time = date }
            val isSameDay = nowCal.get(java.util.Calendar.YEAR) == msgCal.get(java.util.Calendar.YEAR) &&
                nowCal.get(java.util.Calendar.DAY_OF_YEAR) == msgCal.get(java.util.Calendar.DAY_OF_YEAR)
            val pattern = if (isSameDay) "hh:mm a" else "dd MMM, hh:mm a"
            SimpleDateFormat(pattern, Locale.getDefault()).format(date)
        } catch (_: Exception) {
            "अभी"
        }
    }

    private fun DocumentSnapshot.str(key: String, default: String = ""): String {
        val raw = runCatching { get(key) }.getOrNull() ?: return default
        return when (raw) {
            is String -> raw
            is Number, is Boolean -> raw.toString()
            else -> default
        }
    }

    private fun DocumentSnapshot.intVal(key: String, default: Int = 0): Int {
        val raw = runCatching { get(key) }.getOrNull() ?: return default
        return when (raw) {
            is Number -> raw.toInt()
            is String -> raw.trim().toDoubleOrNull()?.toInt() ?: default
            is Boolean -> if (raw) 1 else 0
            else -> default
        }
    }

    private fun DocumentSnapshot.longVal(key: String, default: Long = 0L): Long {
        val raw = runCatching { get(key) }.getOrNull() ?: return default
        return when (raw) {
            is Number -> raw.toLong()
            is Timestamp -> raw.toDate().time
            is Date -> raw.time
            is String -> raw.trim().toLongOrNull() ?: raw.trim().toDoubleOrNull()?.toLong() ?: default
            else -> default
        }
    }

    private fun DocumentSnapshot.boolVal(key: String, default: Boolean = false): Boolean {
        val raw = runCatching { get(key) }.getOrNull() ?: return default
        return when (raw) {
            is Boolean -> raw
            is Number -> raw.toLong() != 0L
            is String -> when (raw.trim().lowercase()) {
                "true", "1", "yes" -> true
                "false", "0", "no" -> false
                else -> default
            }
            else -> default
        }
    }

    private fun DocumentSnapshot.strList(key: String): List<String> {
        val raw = runCatching { get(key) }.getOrNull() as? List<*> ?: return emptyList()
        return raw.mapNotNull { item ->
            when (item) {
                is String -> item
                is Number, is Boolean -> item.toString()
                else -> null
            }
        }
    }

    private fun DocumentSnapshot.parseComments(): List<SocialComment> {
        val raw = runCatching { get("comments") }.getOrNull() as? List<*> ?: return emptyList()
        return raw.mapNotNull { entry ->
            val m = entry as? Map<*, *> ?: return@mapNotNull null
            SocialComment(
                id = (m["id"] as? String) ?: UUID.randomUUID().toString(),
                authorId = (m["authorId"] as? String) ?: "",
                authorName = (m["authorName"] as? String) ?: "सदस्य",
                authorLocation = (m["authorLocation"] as? String) ?: "",
                avatarStyleId = when (val av = m["avatarStyleId"]) {
                    is Number -> av.toInt()
                    is String -> av.trim().toIntOrNull() ?: 0
                    else -> 0
                },
                text = (m["text"] as? String) ?: "",
                timeAgo = (m["timeAgo"] as? String) ?: "अभी"
            )
        }
    }

    // =========================================================================
    // FIREBASE STORAGE MEDIA UPLOAD (WITH COMPRESSED BASE64 DATA-URI FALLBACK)
    // =========================================================================
    suspend fun uploadMediaToStorage(
        localUri: Uri,
        folder: String,
        uid: String,
        allowDataUriFallback: Boolean = true
    ): Result<String> {
        val safeUid = uid.ifBlank { "member" }
        var storageError: Exception? = null
        val uploadObjId = UUID.randomUUID().toString()
        val remoteRelPath = "$folder/$safeUid/$uploadObjId.jpg"
        var remoteFullPath = remoteRelPath
        var remoteBucket = ReelUploadQueueManager.EXPECTED_STORAGE_BUCKET
        try {
            if (localUri.scheme.equals("file", ignoreCase = true)) {
                val localFile = localUri.path?.let { java.io.File(it) }
                if (localFile == null || !localFile.exists() || localFile.length() <= 0L) {
                    throw java.io.FileNotFoundException("स्थानीय मीडिया फ़ाइल उपलब्ध नहीं है: $localUri")
                }
            }
            val storage = if (folder.startsWith("reels", ignoreCase = true)) {
                ReelUploadQueueManager.getConfiguredStorage()
            } else {
                FirebaseStorage.getInstance()
            }
            val storageRef = storage.reference.child(remoteRelPath)
            remoteBucket = storageRef.bucket
            remoteFullPath = "gs://${storageRef.bucket}/${storageRef.path}"
            val uploadSnap = storageRef.putFile(localUri).await()
            val downloadUrl = uploadSnap.storage.downloadUrl.await().toString()
            if (downloadUrl.isNotBlank()) {
                return Result.success(downloadUrl)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            storageError = e
            ReelUploadQueueManager.logStorageError(
                tag = "FirebaseSamajRepo",
                uploadId = uploadObjId,
                remotePath = remoteFullPath,
                localFilePath = localUri.toString(),
                error = e,
                bucket = remoteBucket
            )
        }

        if (!allowDataUriFallback) {
            return Result.failure(
                storageError ?: IllegalStateException("मीडिया Firebase Storage पर अपलोड नहीं हो सका।")
            )
        }

        // Reliable fallback: compress picked image into a lightweight JPEG data URI (< 240KB)
        // so real images ALWAYS persist in Firestore and display across all screens & devices.
        return try {
            val encodedDataUri = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                encodeCompressedImageDataUri(localUri)
            }
            if (!encodedDataUri.isNullOrBlank()) {
                Result.success(encodedDataUri)
            } else {
                Result.failure(IllegalStateException("इमेज प्रोसेस नहीं हो सकी"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("FirebaseSamajRepo", "Image data URI encode failed: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Dedicated HD uploader for the App-Open Popup Banner (`popup_banners/`).
     * - Images: Decodes with EXIF rotation, scales only down to max 1440px width (never tiny thumbnails),
     *   compresses at 90% JPEG quality (ARGB_8888), and uploads directly via `putFile()` with progress.
     * - Videos: Uploads the selected video file directly via `putFile()` with proper MIME type & progress.
     * Never falls back to blurry low-res Base64 thumbnails.
     */
    suspend fun uploadPopupBannerMedia(
        localUri: Uri,
        mediaType: String,
        uid: String,
        onProgress: (Float) -> Unit = {}
    ): Result<String> {
        val safeUid = uid.ifBlank { "super_admin" }
        val normalizedType = if (mediaType.equals("video", ignoreCase = true)) "video" else "image"

        if (normalizedType == "video") {
            return try {
                val detectedMime = runCatching { appContext.contentResolver.getType(localUri) }
                    .getOrNull()
                    ?.takeIf { it.startsWith("video/", ignoreCase = true) }
                    ?: "video/mp4"
                val ext = when {
                    detectedMime.contains("webm", ignoreCase = true) -> "webm"
                    detectedMime.contains("3gpp", ignoreCase = true) -> "3gp"
                    detectedMime.contains("quicktime", ignoreCase = true) -> "mov"
                    else -> "mp4"
                }
                val fileSizeBytes = runCatching {
                    appContext.contentResolver.openAssetFileDescriptor(localUri, "r")?.use { it.length } ?: -1L
                }.getOrDefault(-1L)
                if (fileSizeBytes > 60L * 1024L * 1024L) {
                    return Result.failure(IllegalArgumentException("पॉपअप वीडियो फ़ाइल 60 MB से छोटी होनी चाहिए।"))
                }
                val storageRef = FirebaseStorage.getInstance().reference
                    .child("popup_banners/$safeUid/${UUID.randomUUID()}.$ext")
                val metadata = com.google.firebase.storage.StorageMetadata.Builder()
                    .setContentType(detectedMime)
                    .build()
                val uploadTask = storageRef.putFile(localUri, metadata)
                uploadTask.addOnProgressListener { snap ->
                    val total = snap.totalByteCount
                    if (total > 0L) {
                        val ratio = (snap.bytesTransferred.toFloat() / total.toFloat()).coerceIn(0f, 0.99f)
                        onProgress(ratio)
                    }
                }
                uploadTask.await()
                val downloadUrl = storageRef.downloadUrl.await().toString()
                if (downloadUrl.isNotBlank()) {
                    onProgress(1f)
                    Result.success(downloadUrl)
                } else {
                    Result.failure(IllegalStateException("पॉपअप वीडियो का डाउनलोड लिंक प्राप्त नहीं हुआ।"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("FirebaseSamajRepo", "Popup banner video upload failed: ${e.message}")
                Result.failure(
                    IllegalStateException("वीडियो अपलोड नहीं हो सका: ${e.localizedMessage ?: "नेटवर्क या स्टोरेज नियम जाँचें"}")
                )
            }
        }

        // High-quality image upload (max 1440px width, 90% JPEG quality, direct putFile)
        var tempFile: java.io.File? = null
        return try {
            onProgress(0.05f)
            tempFile = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                createHighQualityBannerJpegFile(localUri)
            }
            val uploadUri = tempFile?.let { Uri.fromFile(it) } ?: localUri
            val mimeType = if (tempFile != null) {
                "image/jpeg"
            } else {
                runCatching { appContext.contentResolver.getType(localUri) }
                    .getOrNull()
                    ?.takeIf { it.startsWith("image/", ignoreCase = true) }
                    ?: "image/jpeg"
            }
            val ext = when {
                mimeType.contains("png", ignoreCase = true) -> "png"
                mimeType.contains("webp", ignoreCase = true) -> "webp"
                else -> "jpg"
            }
            val storageRef = FirebaseStorage.getInstance().reference
                .child("popup_banners/$safeUid/${UUID.randomUUID()}.$ext")
            val metadata = com.google.firebase.storage.StorageMetadata.Builder()
                .setContentType(mimeType)
                .build()
            val uploadTask = storageRef.putFile(uploadUri, metadata)
            uploadTask.addOnProgressListener { snap ->
                val total = snap.totalByteCount
                if (total > 0L) {
                    val ratio = (0.1f + 0.89f * (snap.bytesTransferred.toFloat() / total.toFloat())).coerceIn(0.1f, 0.99f)
                    onProgress(ratio)
                }
            }
            uploadTask.await()
            val downloadUrl = storageRef.downloadUrl.await().toString()
            if (downloadUrl.isNotBlank()) {
                onProgress(1f)
                Result.success(downloadUrl)
            } else {
                Result.failure(IllegalStateException("पॉपअप इमेज का डाउनलोड लिंक प्राप्त नहीं हुआ।"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("FirebaseSamajRepo", "Popup banner HD image upload failed: ${e.message}")
            Result.failure(
                IllegalStateException("HD बैनर इमेज अपलोड नहीं हो सकी: ${e.localizedMessage ?: "नेटवर्क या स्टोरेज नियम जाँचें"}")
            )
        } finally {
            tempFile?.let { file -> runCatching { if (file.exists()) file.delete() } }
        }
    }

    private fun createHighQualityBannerJpegFile(localUri: Uri): java.io.File? {
        val resolver = appContext.contentResolver
        val orientation = runCatching {
            resolver.openInputStream(localUri)?.use { stream ->
                android.media.ExifInterface(stream).getAttributeInt(
                    android.media.ExifInterface.TAG_ORIENTATION,
                    android.media.ExifInterface.ORIENTATION_NORMAL
                )
            } ?: android.media.ExifInterface.ORIENTATION_NORMAL
        }.getOrDefault(android.media.ExifInterface.ORIENTATION_NORMAL)

        val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(localUri)?.use { input ->
            android.graphics.BitmapFactory.decodeStream(input, null, bounds)
        }
        val origW = bounds.outWidth
        val origH = bounds.outHeight
        if (origW <= 0 || origH <= 0) return null

        val isRotated = orientation == android.media.ExifInterface.ORIENTATION_ROTATE_90 ||
            orientation == android.media.ExifInterface.ORIENTATION_ROTATE_270 ||
            orientation == android.media.ExifInterface.ORIENTATION_TRANSPOSE ||
            orientation == android.media.ExifInterface.ORIENTATION_TRANSVERSE
        val effectiveW = if (isRotated) origH else origW
        val effectiveH = if (isRotated) origW else origH

        val maxWidth = 1440
        val maxHeight = 2560
        var sampleSize = 1
        while (effectiveW / sampleSize > maxWidth * 2 || effectiveH / sampleSize > maxHeight * 2) {
            sampleSize *= 2
        }
        val decodeOpts = android.graphics.BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888
        }
        val decoded = resolver.openInputStream(localUri)?.use { input ->
            android.graphics.BitmapFactory.decodeStream(input, null, decodeOpts)
        } ?: return null

        val matrix = android.graphics.Matrix()
        when (orientation) {
            android.media.ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            android.media.ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            android.media.ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            android.media.ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            android.media.ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            android.media.ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f); matrix.postScale(-1f, 1f)
            }
            android.media.ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f); matrix.postScale(-1f, 1f)
            }
        }

        val oriented = if (!matrix.isIdentity) {
            runCatching {
                android.graphics.Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
            }.getOrElse { decoded }
        } else {
            decoded
        }
        if (oriented !== decoded && !decoded.isRecycled) decoded.recycle()

        val scaleRatio = minOf(
            1f,
            maxWidth.toFloat() / oriented.width.toFloat(),
            maxHeight.toFloat() / oriented.height.toFloat()
        )
        val finalBitmap = if (scaleRatio < 0.999f) {
            val targetW = (oriented.width * scaleRatio).toInt().coerceAtLeast(1)
            val targetH = (oriented.height * scaleRatio).toInt().coerceAtLeast(1)
            android.graphics.Bitmap.createScaledBitmap(oriented, targetW, targetH, true)
        } else {
            oriented
        }
        if (finalBitmap !== oriented && !oriented.isRecycled) oriented.recycle()

        return try {
            val outFile = java.io.File(appContext.cacheDir, "popup_banner_${UUID.randomUUID()}.jpg")
            java.io.FileOutputStream(outFile).use { fos ->
                finalBitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, fos)
                fos.flush()
            }
            outFile.takeIf { it.exists() && it.length() > 0L }
        } catch (e: Exception) {
            Log.w("FirebaseSamajRepo", "HD banner JPEG write failed: ${e.message}")
            null
        } finally {
            if (!finalBitmap.isRecycled) finalBitmap.recycle()
        }
    }

    /**
     * Uploads a real user-picked Image or Video for Direct Chats & State/District Regional Groups.
     * - Images: Firebase Storage first, with compressed JPEG data URI fallback (< 220KB).
     * - Videos: Real Firebase Storage upload (`video/mp4`) with strict size check (no fake/demo fallback).
     */
    suspend fun uploadChatMedia(
        localUri: Uri,
        mediaType: ChatMediaType,
        roomId: String,
        uid: String
    ): Result<String> {
        val safeRoom = roomId.replace(Regex("[^a-zA-Z0-9_.-]"), "_").ifBlank { "room" }
        val safeUid = uid.ifBlank { "member" }

        if (mediaType == ChatMediaType.IMAGE) {
            return uploadMediaToStorage(localUri, "chat_media/$safeRoom", safeUid)
        }

        if (mediaType == ChatMediaType.VIDEO) {
            return try {
                val mimeType = appContext.contentResolver.getType(localUri)?.takeIf { it.startsWith("video/") }
                    ?: "video/mp4"
                val ext = when {
                    mimeType.contains("webm", ignoreCase = true) -> "webm"
                    mimeType.contains("3gpp", ignoreCase = true) -> "3gp"
                    else -> "mp4"
                }
                val fileSizeBytes = runCatching {
                    appContext.contentResolver.openAssetFileDescriptor(localUri, "r")?.use { it.length } ?: -1L
                }.getOrDefault(-1L)
                if (fileSizeBytes > 50L * 1024L * 1024L) {
                    return Result.failure(IllegalArgumentException("वीडियो फ़ाइल 50 MB से छोटी होनी चाहिए।"))
                }

                val storageRef = FirebaseStorage.getInstance().reference
                    .child("chat_media/$safeRoom/$safeUid/${UUID.randomUUID()}.$ext")
                val metadata = com.google.firebase.storage.StorageMetadata.Builder()
                    .setContentType(mimeType)
                    .build()
                storageRef.putFile(localUri, metadata).await()
                val downloadUrl = storageRef.downloadUrl.await().toString()
                if (downloadUrl.isNotBlank()) {
                    Result.success(downloadUrl)
                } else {
                    Result.failure(IllegalStateException("वीडियो अपलोड लिंक प्राप्त नहीं हुआ।"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("FirebaseSamajRepo", "Video upload failed: ${e.message}")
                Result.failure(
                    IllegalStateException("वीडियो अपलोड नहीं हो सका (${e.localizedMessage ?: "नेटवर्क/स्टोरेज जाँचें"})।")
                )
            }
        }

        return Result.failure(IllegalArgumentException("अमान्य मीडिया प्रकार"))
    }

    /**
     * Detects whether a picked social URI (Post / Reel / Story) is an IMAGE or VIDEO and uploads it cleanly:
     * - Video (video MIME or video file extension): uploads directly to Firebase Storage with proper video MIME & extension.
     * - Image (image MIME): uploads to Firebase Storage with compressed JPEG base64 fallback so images ALWAYS render reliably.
     * Returns Pair(downloadUrl, mediaType) where mediaType is "VIDEO" or "IMAGE".
     */
    suspend fun uploadSocialMedia(
        localUri: Uri,
        folder: String,
        uid: String
    ): Result<Pair<String, String>> {
        val safeUid = uid.ifBlank { "member" }
        val mimeType = runCatching { appContext.contentResolver.getType(localUri) }.getOrNull().orEmpty()
        val uriStr = localUri.toString().lowercase(Locale.ROOT)
        val hasVideoTrack = if (mimeType.isBlank()) {
            runCatching {
                val retriever = android.media.MediaMetadataRetriever()
                try {
                    retriever.setDataSource(appContext, localUri)
                    retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO) == "yes"
                } finally {
                    retriever.release()
                }
            }.getOrDefault(false)
        } else {
            false
        }
        val isVideo = mimeType.startsWith("video/", ignoreCase = true) ||
            hasVideoTrack ||
            lowerContainsVideoHint(uriStr) ||
            (!mimeType.startsWith("image/", ignoreCase = true) && hasVideoTrackFallback(localUri))

        if (isVideo) {
            val uploadObjId = UUID.randomUUID().toString()
            var remoteFullPath = "$folder/$safeUid/$uploadObjId"
            var remoteBucket = ReelUploadQueueManager.EXPECTED_STORAGE_BUCKET
            var stagedTempFile: java.io.File? = null
            var localLogPath = localUri.toString()
            return try {
                val resolvedMime = mimeType.takeIf { it.startsWith("video/", ignoreCase = true) } ?: "video/mp4"
                val ext = when {
                    resolvedMime.contains("webm", ignoreCase = true) -> "webm"
                    resolvedMime.contains("3gpp", ignoreCase = true) -> "3gp"
                    else -> "mp4"
                }
                val isReelsFolder = folder.startsWith("reels", ignoreCase = true)
                var stagedExt = "mp4"
                var fileToCompress: java.io.File? = null
                val uploadSourceUri: Uri = if (isReelsFolder) {
                    val existingFile = localUri.takeIf { it.scheme.equals("file", ignoreCase = true) }
                        ?.path?.let { java.io.File(it) }
                    val fileToUpload = if (existingFile != null && existingFile.exists() && existingFile.length() > 0L &&
                        ReelUploadQueueManager.isInsideDurableReelUploadsDir(appContext, existingFile)
                    ) {
                        existingFile
                    } else {
                        val copied = ReelUploadQueueManager.copyAndValidatePickedVideo(
                            context = appContext,
                            sourceUri = localUri,
                            uploadId = uploadObjId
                        ).getOrThrow().first
                        stagedTempFile = copied
                        copied
                    }
                    if (!fileToUpload.exists() || fileToUpload.length() <= 0L) {
                        throw java.io.FileNotFoundException("वीडियो की स्थानीय फ़ाइल उपलब्ध नहीं है: ${fileToUpload.absolutePath}")
                    }
                    fileToCompress = fileToUpload
                    // Sirf bahut badi video (> 25 MB) par optional light compression chalayein
                    val readyFile = if (fileToUpload.length() > ReelUploadQueueManager.LIGHT_COMPRESSION_THRESHOLD_BYTES) {
                        ReelUploadQueueManager.maybeCompressLargeVideo(
                            context = appContext,
                            sourceFile = fileToUpload,
                            uploadId = uploadObjId
                        )
                    } else {
                        fileToUpload
                    }
                    stagedExt = readyFile.extension.trim().lowercase()
                        .takeIf { it in setOf("mp4", "webm", "mov", "3gp") } ?: "mp4"
                    localLogPath = readyFile.absolutePath
                    Uri.fromFile(readyFile)
                } else {
                    if (localUri.scheme.equals("file", ignoreCase = true)) {
                        val existingFile = localUri.path?.let { java.io.File(it) }
                        if (existingFile == null || !existingFile.exists() || existingFile.length() <= 0L) {
                            throw java.io.FileNotFoundException("वीडियो फ़ाइल उपलब्ध नहीं है: $localUri")
                        }
                        localLogPath = existingFile.absolutePath
                    }
                    stagedExt = ext
                    localUri
                }

                val storage = if (isReelsFolder) {
                    ReelUploadQueueManager.getConfiguredStorage()
                } else {
                    FirebaseStorage.getInstance()
                }
                val storageRef = storage.reference
                    .child("$folder/$safeUid/$uploadObjId.$stagedExt")
                remoteBucket = storageRef.bucket
                remoteFullPath = "gs://${storageRef.bucket}/${storageRef.path}"
                if (isReelsFolder && !remoteBucket.equals(ReelUploadQueueManager.EXPECTED_STORAGE_BUCKET, ignoreCase = true)) {
                    Log.w("FirebaseSamajRepo", "Bucket mismatch warning: actual=$remoteBucket expected=${ReelUploadQueueManager.EXPECTED_STORAGE_BUCKET}")
                }
                val metadata = com.google.firebase.storage.StorageMetadata.Builder()
                    .setContentType(resolvedMime)
                    .build()
                // StorageException -13010 se bachne ke liye putFile() se pehle local staged file ka existence + size verify karein
                val checkFile = when {
                    uploadSourceUri.scheme.equals("file", ignoreCase = true) -> uploadSourceUri.path?.let { java.io.File(it) }
                    else -> fileToCompress
                }
                if (checkFile != null && (!checkFile.exists() || checkFile.length() <= 0L)) {
                    throw java.io.FileNotFoundException("Staged file missing ya empty hai, putFile call radd: ${checkFile.absolutePath}")
                }
                // -13020 Auth Guard: chunked resumable upload se pehle currentUser aur ID token verify karein
                val authUser = runCatching { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser }.getOrNull()
                if (authUser == null) {
                    Log.w("FirebaseSamajRepo", "Auth guard (-13020): currentUser null, putFile skipped for uploadId=$uploadObjId")
                    return Result.failure(
                        IllegalStateException("लॉगिन सत्र समाप्त हो गया है। रील अपलोड करने के लिए कृपया दोबारा साइन-इन करें। (-13020)")
                    )
                }
                var idToken = runCatching { authUser.getIdToken(false).await().token }.getOrNull()
                if (idToken.isNullOrBlank()) {
                    idToken = runCatching { authUser.getIdToken(true).await().token }.getOrNull()
                }
                if (idToken.isNullOrBlank()) {
                    Log.w("FirebaseSamajRepo", "Auth guard (-13020): token refresh failed, putFile skipped for uploadId=$uploadObjId")
                    return Result.failure(
                        IllegalStateException("सत्र रीफ़्रेश नहीं हो सका। कृपया दोबारा साइन-इन करें। (-13020)")
                    )
                }
                // Chunked resumable upload + exponential backoff retry
                val uploadSnap = ReelUploadQueueManager.uploadFileChunkedResumable(
                    storageRef = storageRef,
                    localFileUri = uploadSourceUri,
                    metadata = metadata,
                    maxRetries = 3
                )
                val uploadedRef = uploadSnap.storage
                var downloadUrl = ""
                var lastUrlError: Throwable? = null
                for (attempt in 0..4) {
                    try {
                        downloadUrl = uploadedRef.downloadUrl.await().toString().trim()
                        lastUrlError = null
                        break
                    } catch (t: Throwable) {
                        lastUrlError = t
                        val storageEx = t as? com.google.firebase.storage.StorageException
                        if (attempt < 4 &&
                            (storageEx?.errorCode == com.google.firebase.storage.StorageException.ERROR_OBJECT_NOT_FOUND ||
                                t.message?.contains("-13010") == true)
                        ) {
                            kotlinx.coroutines.delay(1000L * (attempt + 1))
                        } else {
                            break
                        }
                    }
                }
                if (lastUrlError != null || downloadUrl.isBlank()) {
                    if (uploadSnap.task.isSuccessful) {
                        downloadUrl = "https://firebasestorage.googleapis.com/v0/b/${uploadedRef.bucket}/o/${Uri.encode(uploadedRef.path)}?alt=media"
                    } else {
                        throw lastUrlError ?: IllegalStateException("वीडियो का वैध https:// लिंक प्राप्त नहीं हुआ।")
                    }
                }
                if (downloadUrl.startsWith("https://", ignoreCase = true) &&
                    ReelUploadQueueManager.isValidPlayableReelUrl(downloadUrl)
                ) {
                    Result.success(downloadUrl to "VIDEO")
                } else {
                    Result.failure(IllegalStateException("वीडियो अपलोड लिंक प्राप्त नहीं हुआ।"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ReelUploadQueueManager.logStorageError(
                    tag = "FirebaseSamajRepo",
                    uploadId = uploadObjId,
                    remotePath = remoteFullPath,
                    localFilePath = localLogPath,
                    error = e,
                    bucket = remoteBucket
                )
                Result.failure(IllegalStateException("वीडियो अपलोड नहीं हो सका: ${e.localizedMessage ?: "नेटवर्क जाँचें"}"))
            } finally {
                stagedTempFile?.let { temp ->
                    if (ReelUploadQueueManager.isInsideManagedReelsDir(appContext, temp)) {
                        runCatching { if (temp.exists()) temp.delete() }
                    }
                }
            }
        }

        val allowBase64 = !folder.startsWith("reels", ignoreCase = true)
        return uploadMediaToStorage(localUri, folder, safeUid, allowDataUriFallback = allowBase64)
            .map { url -> url to "IMAGE" }
    }

    private fun lowerContainsVideoHint(uriStr: String): Boolean =
        uriStr.contains("/video/") ||
            uriStr.contains("%2fvideo%2f") ||
            uriStr.contains(".mp4") ||
            uriStr.contains(".m4v") ||
            uriStr.contains(".mov") ||
            uriStr.contains(".webm") ||
            uriStr.contains(".3gp") ||
            uriStr.contains(".mkv") ||
            uriStr.contains(".m3u8")

    private fun hasVideoTrackFallback(localUri: Uri): Boolean = runCatching {
        val retriever = android.media.MediaMetadataRetriever()
        try {
            retriever.setDataSource(appContext, localUri)
            retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO) == "yes"
        } finally {
            runCatching { retriever.release() }
        }
    }.getOrDefault(false)

    /**
     * Extracts a compact JPEG thumbnail frame from a local video URI and uploads it to Firebase Storage
     * (falling back to a small JPEG data URI if Storage upload fails) so Reels grids show instant thumbnails.
     */
    suspend fun extractAndUploadVideoThumbnail(
        localUri: Uri,
        folder: String,
        uid: String
    ): String {
        val safeUid = uid.ifBlank { "member" }
        val jpegBytes = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val retriever = android.media.MediaMetadataRetriever()
            try {
                retriever.setDataSource(appContext, localUri)
                val maxPx = 480
                fun grab(timeUs: Long): android.graphics.Bitmap? =
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) {
                        retriever.getScaledFrameAtTime(
                            timeUs,
                            android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                            maxPx,
                            maxPx
                        )
                    } else {
                        retriever.getFrameAtTime(
                            timeUs,
                            android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                        )
                    }
                val raw = runCatching { grab(500_000L) }.getOrNull()
                    ?: runCatching { grab(0L) }.getOrNull()
                    ?: runCatching { retriever.getFrameAtTime(-1L) }.getOrNull()
                    ?: return@withContext null
                val scaled = if (raw.width > maxPx || raw.height > maxPx) {
                    val scale = maxPx.toFloat() / maxOf(raw.width, raw.height).toFloat()
                    val tw = (raw.width * scale).toInt().coerceAtLeast(1)
                    val th = (raw.height * scale).toInt().coerceAtLeast(1)
                    android.graphics.Bitmap.createScaledBitmap(raw, tw, th, true).also {
                        if (it !== raw && !raw.isRecycled) raw.recycle()
                    }
                } else {
                    raw
                }
                val out = java.io.ByteArrayOutputStream()
                scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 70, out)
                if (!scaled.isRecycled) scaled.recycle()
                out.toByteArray().takeIf { it.isNotEmpty() }
            } catch (t: Throwable) {
                Log.w("FirebaseSamajRepo", "Video thumbnail extraction skipped: ${t.message}")
                null
            } finally {
                runCatching { retriever.release() }
            }
        } ?: return ""

        val thumbId = "thumb_${UUID.randomUUID()}"
        var remoteThumbPath = "$folder/$safeUid/$thumbId.jpg"
        var remoteThumbBucket = ReelUploadQueueManager.EXPECTED_STORAGE_BUCKET
        try {
            val storage = if (folder.startsWith("reels", ignoreCase = true)) {
                ReelUploadQueueManager.getConfiguredStorage()
            } else {
                FirebaseStorage.getInstance()
            }
            val thumbRef = storage.reference
                .child("$folder/$safeUid/$thumbId.jpg")
            remoteThumbBucket = thumbRef.bucket
            remoteThumbPath = "gs://${thumbRef.bucket}/${thumbRef.path}"
            val metadata = com.google.firebase.storage.StorageMetadata.Builder()
                .setContentType("image/jpeg")
                .build()
            val snap = thumbRef.putBytes(jpegBytes, metadata).await()
            val url = snap.storage.downloadUrl.await().toString()
            if (url.isNotBlank()) return url
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            ReelUploadQueueManager.logStorageError(
                tag = "FirebaseSamajRepo",
                uploadId = thumbId,
                remotePath = remoteThumbPath,
                localFilePath = localUri.toString(),
                error = e,
                bucket = remoteThumbBucket
            )
        }

        // Storage अपलोड फेल होने पर Base64 data URI नहीं लौटाते; खाली स्ट्रिंग लौटाकर रील बिना थंबनेल के बनने देते हैं।
        return ""
    }

    private fun encodeCompressedImageDataUri(localUri: Uri): String? {
        val resolver = appContext.contentResolver
        val boundsOptions = android.graphics.BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        resolver.openInputStream(localUri)?.use { input ->
            android.graphics.BitmapFactory.decodeStream(input, null, boundsOptions)
        }
        val origWidth = boundsOptions.outWidth
        val origHeight = boundsOptions.outHeight
        if (origWidth <= 0 || origHeight <= 0) return null

        val maxDim = 720
        var sampleSize = 1
        while (origWidth / sampleSize > maxDim * 2 || origHeight / sampleSize > maxDim * 2) {
            sampleSize *= 2
        }
        val decodeOptions = android.graphics.BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = android.graphics.Bitmap.Config.RGB_565
        }
        val decoded = resolver.openInputStream(localUri)?.use { input ->
            android.graphics.BitmapFactory.decodeStream(input, null, decodeOptions)
        } ?: return null

        var scaledBitmap: android.graphics.Bitmap? = null
        val bytes = try {
            scaledBitmap = if (decoded.width > maxDim || decoded.height > maxDim) {
                val ratio = maxDim.toFloat() / maxOf(decoded.width, decoded.height).toFloat()
                val targetW = (decoded.width * ratio).toInt().coerceAtLeast(1)
                val targetH = (decoded.height * ratio).toInt().coerceAtLeast(1)
                android.graphics.Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
            } else {
                decoded
            }
            if (scaledBitmap !== decoded && !decoded.isRecycled) {
                decoded.recycle()
            }

            val outStream = java.io.ByteArrayOutputStream()
            var quality = 72
            scaledBitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, quality, outStream)
            while (outStream.size() > 220_000 && quality > 35) {
                outStream.reset()
                quality -= 10
                scaledBitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, quality, outStream)
            }
            outStream.toByteArray()
        } finally {
            if (scaledBitmap != null && !scaledBitmap.isRecycled) {
                scaledBitmap.recycle()
            }
            if (!decoded.isRecycled) {
                decoded.recycle()
            }
        }

        if (bytes.isEmpty()) return null
        val b64 = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
        return "data:image/jpeg;base64,$b64"
    }

    // =========================================================================
    // =========================================================================
    // ADMIN ROLE CHECK (Strict Firestore Super Admin Verification & Anti-Hack Security)
    // =========================================================================
    suspend fun checkAdminPrivilege(uid: String, email: String? = null): Pair<AdminRole, Pair<String, String>> {
        return when (val result = checkAdminPrivilegeDetailed(uid, email)) {
            is AdminPrivilegeCheckResult.Authorized -> result.role to (result.stateHindi to result.districtHindi)
            else -> AdminRole.NONE to ("" to "")
        }
    }

    suspend fun checkAdminPrivilegeDetailed(uid: String, email: String? = null): AdminPrivilegeCheckResult {
        val cleanUid = uid.trim()
        val cleanEmail = email?.trim()?.lowercase() ?: ""
        if (cleanUid.isBlank()) {
            return AdminPrivilegeCheckResult.Unauthorized("⛔ कोई सक्रिय Firebase Auth सत्र नहीं मिला।")
        }

        // Helper to match "Super Admin" (primary/exact match) or case-insensitive "SUPER_ADMIN" / "super_admin" / "superadmin"
        fun isSuperAdminRole(roleStr: String): Boolean {
            val trimmed = roleStr.trim()
            return trimmed == "Super Admin" ||
                   trimmed.equals("Super Admin", ignoreCase = true) ||
                   trimmed.equals("SUPER_ADMIN", ignoreCase = true) ||
                   trimmed.equals("super_admin", ignoreCase = true) ||
                   trimmed.equals("superadmin", ignoreCase = true)
        }

        val isExactSuperAdminAuth =
            cleanUid == AUTHORIZED_SUPER_ADMIN_UID &&
            cleanEmail.equals(AUTHORIZED_SUPER_ADMIN_EMAIL, ignoreCase = true)

        // 1. Check path "admin_config/super_admin" in named database first, with fallback to default Firestore
        var namedDbError: Throwable? = null
        var defaultDbError: Throwable? = null
        var superAdminConfigDoc: DocumentSnapshot? = null

        try {
            val namedDoc = db.collection("admin_config").document("super_admin").get().await()
            if (namedDoc.exists()) {
                superAdminConfigDoc = namedDoc
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            namedDbError = t
            Log.w("FirebaseSamajRepo", "Firestore admin_config/super_admin query failed: ${t.message}")
        }

        // Fallback to default Firestore if named DB failed OR document didn't exist there
        if (superAdminConfigDoc == null) {
            try {
                val defaultDoc = FirebaseFirestore.getInstance()
                    .collection("admin_config")
                    .document("super_admin")
                    .get()
                    .await()
                if (defaultDoc.exists()) {
                    superAdminConfigDoc = defaultDoc
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                defaultDbError = t
                Log.w("FirebaseSamajRepo", "Default Firestore admin_config/super_admin query failed: ${t.message}")
            }
        }

        if (superAdminConfigDoc != null && superAdminConfigDoc.exists()) {
            val docRole = superAdminConfigDoc.str("role", "").trim()
            val isActive = superAdminConfigDoc.boolVal("isActive", false)
            val docEmail = superAdminConfigDoc.str("email", "").trim().lowercase()
            val docUid = superAdminConfigDoc.str("uid", "").trim()

            if (!isActive) {
                return AdminPrivilegeCheckResult.Unauthorized(
                    "⛔ अस्वीकृत! Firestore ('admin_config/super_admin') में सुपर एडमिन स्थिति निष्क्रिय (isActive = false) है।"
                )
            }

            if (!isSuperAdminRole(docRole)) {
                return AdminPrivilegeCheckResult.Unauthorized(
                    "⛔ अस्वीकृत! Firestore ('admin_config/super_admin') में मान्य 'Super Admin' भूमिका नहीं मिली।"
                )
            }

            val uidMatchesDoc = docUid == AUTHORIZED_SUPER_ADMIN_UID && cleanUid == docUid
            val emailMatchesDoc = docEmail.equals(AUTHORIZED_SUPER_ADMIN_EMAIL, ignoreCase = true) &&
                cleanEmail.equals(docEmail, ignoreCase = true)

            if (isExactSuperAdminAuth && uidMatchesDoc && emailMatchesDoc) {
                val state = superAdminConfigDoc.str("state", "संपूर्ण भारत (All India)")
                val district = superAdminConfigDoc.str("district", "समस्त जिले (All Districts)")
                return AdminPrivilegeCheckResult.Authorized(
                    role = AdminRole.SUPER_ADMIN,
                    stateHindi = state,
                    districtHindi = district,
                    verifiedUid = docUid
                )
            }

            // Document exists and is active, but current user's UID/email does not match Super Admin
            if (isExactSuperAdminAuth) {
                return AdminPrivilegeCheckResult.Unauthorized(
                    "⛔ अस्वीकृत! Firestore 'admin_config/super_admin' दस्तावेज़ में दर्ज uid या email अधिकृत सुपर एडमिन क्रेडेंशियल से मेल नहीं खाता।"
                )
            }
        } else if (isExactSuperAdminAuth && (namedDbError != null || defaultDbError != null)) {
            // Never report a fake "UID/email mismatch" when Firestore read/permission itself failed!
            val primaryErr = namedDbError ?: defaultDbError
            val errDetail = primaryErr?.localizedMessage ?: primaryErr?.message ?: "Firestore read error"
            val isPermissionIssue = errDetail.contains("PERMISSION_DENIED", ignoreCase = true)
            val clearMsg = if (isPermissionIssue) {
                "⚠️ Firestore अनुमति त्रुटि (PERMISSION_DENIED): आपका खाता ($cleanEmail) साइन-इन है, परंतु Firestore डेटाबेस में 'admin_config/super_admin' पढ़ने की अनुमति अस्वीकृत हुई। कृपया Firestore Security Rules अपडेट/डिप्लॉय करें। ($errDetail)"
            } else {
                "⚠️ Firestore डेटाबेस त्रुटि: 'admin_config/super_admin' को पढ़ा नहीं जा सका। कृपया इंटरनेट कनेक्शन व डेटाबेस स्थिति जाँचें। ($errDetail)"
            }
            return AdminPrivilegeCheckResult.FirestoreReadError(clearMsg)
        }

        // 2. Check path "admins/{uid}" in Firestore for authorized Sub-Admin Coordinators (State / District Admin)
        val adminDoc = try {
            db.collection("admins").document(cleanUid).get().await()
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            try {
                FirebaseFirestore.getInstance().collection("admins").document(cleanUid).get().await()
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                null
            }
        }

        if (adminDoc != null && adminDoc.exists() && adminDoc.boolVal("isActive", false)) {
            val roleStr = adminDoc.str("role", "").trim()
            if (!isSuperAdminRole(roleStr)) {
                val role = runCatching { AdminRole.valueOf(roleStr) }.getOrDefault(AdminRole.NONE)
                if (role != AdminRole.NONE && role != AdminRole.SUPER_ADMIN) {
                    return AdminPrivilegeCheckResult.Authorized(
                        role = role,
                        stateHindi = adminDoc.str("state", ""),
                        districtHindi = adminDoc.str("district", "")
                    )
                }
            }
        }

        if (isExactSuperAdminAuth) {
            return AdminPrivilegeCheckResult.Unauthorized(
                "⚠️ Firestore डेटाबेस में 'admin_config/super_admin' दस्तावेज़ नहीं मिला। कृपया Firestore में यह दस्तावेज़ uid='$AUTHORIZED_SUPER_ADMIN_UID', email='$AUTHORIZED_SUPER_ADMIN_EMAIL', role='Super Admin', isActive=true के साथ बनाएं।"
            )
        }

        // Zero-Trust: Reject any unverified or unauthorized user
        return AdminPrivilegeCheckResult.Unauthorized(
            "⛔ अस्वीकृत! यह खाता सुपर एडमिन के रूप में अधिकृत नहीं है। केवल अधिकृत सुपर एडमिन ही यह पैनल खोल सकते हैं।"
        )
    }

    // =========================================================================
    // USER PROFILE (/users/{uid}) & DIRECTORY (/members/{uid})
    // =========================================================================
    fun observeUserProfile(uid: String): Flow<SamajMember?> =
        db.collection("users").document(uid).snapshots()
            .map { doc ->
                if (!doc.exists()) null else doc.toSamajMember(fallbackUid = uid)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.GET, "users/$uid")
                emit(null)
            }

    suspend fun fetchUserProfileFromCache(uid: String): SamajMember? {
        if (uid.isBlank()) return null
        return try {
            val doc = withTimeoutOrNull(400L) {
                db.collection("users").document(uid).get(Source.CACHE).await()
            }
            if (doc != null && doc.exists()) {
                doc.toSamajMember(fallbackUid = uid)
            } else {
                null
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d("FirebaseSamajRepo", "Source.CACHE profile miss for $uid: ${e.message}")
            null
        }
    }

    suspend fun fetchUserProfileFromServerWithTimeout(
        uid: String,
        timeoutMs: Long = PROFILE_SERVER_TIMEOUT_MS
    ): Result<SamajMember?> {
        if (uid.isBlank()) return Result.success(null)
        return try {
            val doc = withTimeoutOrNull(timeoutMs) {
                db.collection("users").document(uid).get(Source.SERVER).await()
            }
            if (doc == null) {
                com.example.SamajApplication.markTemporarySlowServerWindow(appContext)
                Result.failure(java.util.concurrent.TimeoutException("Profile server fetch timed out after ${timeoutMs}ms"))
            } else {
                com.example.SamajApplication.clearTemporarySlowServerWindow(appContext)
                if (!doc.exists()) {
                    Result.success(null)
                } else {
                    Result.success(doc.toSamajMember(fallbackUid = uid))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            com.example.SamajApplication.markTemporarySlowServerWindow(appContext)
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.GET, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun fetchUserProfileOnce(uid: String): Result<SamajMember?> {
        val cached = fetchUserProfileFromCache(uid)
        if (cached != null) return Result.success(cached)
        return fetchUserProfileFromServerWithTimeout(uid, PROFILE_SERVER_TIMEOUT_MS)
    }

    private fun normalizePhoneForStorage(rawPhone: String?): String {
        val trimmed = rawPhone?.trim().orEmpty()
        if (trimmed.isBlank()) return ""
        val digitsOnly = trimmed.filter { it.isDigit() }
        return when {
            digitsOnly.length == 10 -> "+91$digitsOnly"
            digitsOnly.length == 12 && digitsOnly.startsWith("91") -> "+$digitsOnly"
            trimmed.startsWith("+") && digitsOnly.length >= 10 -> "+$digitsOnly"
            digitsOnly.length >= 10 -> "+91${digitsOnly.takeLast(10)}"
            else -> trimmed
        }
    }

    private fun extractPhoneFromSnapshot(doc: DocumentSnapshot?): String {
        if (doc == null || !doc.exists()) return ""
        val candidateKeys = listOf(
            "phoneNumber",
            "mobile",
            "phone",
            "userPhone",
            "mobileNumber",
            "contactPhone",
            "phone_number",
            "publicPhoneIfAllowed"
        )
        for (key in candidateKeys) {
            val raw = (doc.get(key) as? String)?.trim().orEmpty()
            if (raw.isNotBlank() && raw != "मोबाइल नंबर उपलब्ध नहीं" && !raw.contains("••••")) {
                return normalizePhoneForStorage(raw)
            }
        }
        return ""
    }

    /**
     * Immediately persists an authenticated user's real mobile number (from Phone OTP / Firebase Auth)
     * into /users/{uid} so the Super Admin Panel always receives the real phone number even before
     * the member manually edits their profile.
     */
    suspend fun syncAuthPhoneNumberIfPresent(
        uid: String,
        phoneNumber: String?,
        displayName: String? = null,
        email: String? = null
    ): Result<Unit> = try {
        val normalizedPhone = normalizePhoneForStorage(phoneNumber)
        if (uid.isBlank() || normalizedPhone.isBlank()) {
            Result.success(Unit)
        } else {
            val userRef = db.collection("users").document(uid)
            val existingUser = runCatching { userRef.get().await() }.getOrNull()
            val createdAtVal: Any = existingUser?.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()
            val existingName = (existingUser?.getString("fullName") ?: "").trim()
            val safeFullName = existingName.ifBlank { displayName?.trim().orEmpty().ifBlank { "समाज सदस्य" } }

            val mergeData = mutableMapOf<String, Any>(
                "uid" to uid,
                "fullName" to safeFullName,
                "phone" to normalizedPhone,
                "phoneNumber" to normalizedPhone,
                "mobile" to normalizedPhone,
                "userPhone" to normalizedPhone,
                "createdAt" to createdAtVal,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val cleanEmail = email?.trim().orEmpty()
            if (cleanEmail.isNotBlank()) {
                mergeData["email"] = cleanEmail
            }
            userRef.set(mergeData, SetOptions.merge()).await()
            Result.success(Unit)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "users/$uid")
        Result.failure(e)
    }

    suspend fun upsertUserProfileAndDirectory(
        uid: String,
        member: SamajMember,
        email: String?,
        bloodGroup: BloodGroup,
        isActiveDonor: Boolean,
        allowBloodCall: Boolean,
        authPhoneFallback: String? = null
    ): Result<Unit> = try {
        val userRef = db.collection("users").document(uid)
        val existingUser = runCatching { userRef.get().await() }.getOrNull()
        val createdAtVal: Any = existingUser?.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()

        val resolvedPhone = normalizePhoneForStorage(
            member.publicPhoneIfAllowed.trim()
                .ifBlank { authPhoneFallback?.trim().orEmpty() }
                .ifBlank { extractPhoneFromSnapshot(existingUser) }
        )

        val memberRef = db.collection("members").document(uid)
        val existingMember = runCatching { memberRef.get().await() }.getOrNull()

        // STRICT GENDER LOCK: Once Male or Female is saved in Firestore, normal profile edits
        // can NEVER overwrite it — only Super Admin approval can update gender.
        val existingUserGender = MemberGender.fromStoredValue(existingUser?.getString("gender"))
        val existingMemberGender = MemberGender.fromStoredValue(existingMember?.getString("gender"))
        val lockedExistingGender = when {
            existingUserGender != MemberGender.UNSPECIFIED -> existingUserGender
            existingMemberGender != MemberGender.UNSPECIFIED -> existingMemberGender
            else -> MemberGender.UNSPECIFIED
        }
        val finalGenderEnum = if (lockedExistingGender != MemberGender.UNSPECIFIED) {
            lockedExistingGender
        } else {
            member.gender
        }
        val resolvedGender = when (finalGenderEnum) {
            MemberGender.MALE -> "MALE"
            MemberGender.FEMALE -> "FEMALE"
            MemberGender.UNSPECIFIED -> ""
        }
        val isGenderNowLocked = resolvedGender == "MALE" || resolvedGender == "FEMALE"

        val isCompleted = isBioDataComplete(member)
        val cleanTehsil = member.tehsil.ifBlank { member.tehsilOrCity }
        val cleanAreaName = member.areaName.ifBlank { member.villageOrWard }
        val cleanPhoto = member.photoUrl.ifBlank { member.photoStatusLabel.orEmpty() }
        val cleanMobile = member.mobileNumber.ifBlank { resolvedPhone }

        val privateData = mutableMapOf<String, Any>(
            "uid" to uid,
            "fullName" to member.fullName.ifBlank { "सदस्य" },
            "gotraOrLineage" to member.gotraOrLineage,
            "age" to (member.age ?: 0),
            "gender" to resolvedGender,
            "genderLocked" to isGenderNowLocked,
            "education" to member.education,
            "areaType" to member.areaType.name,
            "state" to member.state,
            "district" to member.district,
            "tehsil" to cleanTehsil,
            "tehsilOrCity" to cleanTehsil,
            "areaName" to cleanAreaName,
            "villageOrWard" to cleanAreaName,
            "mobileNumber" to cleanMobile,
            "profileCompleted" to isCompleted,
            "workType" to member.workType.name,
            "designation" to member.designation,
            "workLocation" to member.workLocation,
            "allowDirectCall" to member.allowDirectCall,
            "allowWhatsApp" to member.allowWhatsApp,
            "phone" to resolvedPhone,
            "phoneNumber" to resolvedPhone,
            "mobile" to resolvedPhone,
            "userPhone" to resolvedPhone,
            "photoUrl" to cleanPhoto,
            "photoStatusLabel" to cleanPhoto,
            "avatarStyleId" to member.avatarStyleId,
            "bloodGroup" to bloodGroup.label,
            "isActiveBloodDonor" to isActiveDonor,
            "allowBloodCall" to allowBloodCall,
            "referralCode" to member.referralCode.ifBlank { "OAD-${uid.take(6).uppercase()}" },
            "createdAt" to createdAtVal,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (!email.isNullOrBlank()) {
            privateData["email"] = email
        }
        userRef.set(privateData, SetOptions.merge()).await()

        // Also sync public directory card (no email, phone only if consented)
        val memberCreatedAt: Any = existingMember?.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()
        val publicData = mapOf(
            "ownerUid" to uid,
            "visibility" to "PUBLIC",
            "fullName" to member.fullName.ifBlank { "सदस्य" },
            "gotraOrLineage" to member.gotraOrLineage,
            "age" to (member.age ?: 0),
            "gender" to resolvedGender,
            "genderLocked" to isGenderNowLocked,
            "education" to member.education,
            "areaType" to member.areaType.name,
            "state" to member.state,
            "district" to member.district,
            "tehsil" to cleanTehsil,
            "tehsilOrCity" to cleanTehsil,
            "areaName" to cleanAreaName,
            "villageOrWard" to cleanAreaName,
            "mobileNumber" to cleanMobile,
            "profileCompleted" to isCompleted,
            "workType" to member.workType.name,
            "designation" to member.designation,
            "workLocation" to member.workLocation,
            "allowDirectCall" to member.allowDirectCall,
            "allowWhatsApp" to member.allowWhatsApp,
            "publicPhoneIfAllowed" to if (member.allowDirectCall || member.allowWhatsApp) resolvedPhone else "",
            "photoUrl" to cleanPhoto,
            "photoStatusLabel" to cleanPhoto,
            "avatarStyleId" to member.avatarStyleId,
            "referralCode" to member.referralCode.ifBlank { "OAD-${uid.take(6).uppercase()}" },
            "createdAt" to memberCreatedAt,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        memberRef.set(publicData, SetOptions.merge()).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "users/$uid")
        Result.failure(e)
    }

    /**
     * Atomically updates the canonical verification flags in both users/{targetUid}
     * and (if present) members/{targetUid} using SetOptions.merge().
     * Only verified Super Admins are permitted by Firestore rules to modify these fields.
     */
    suspend fun setMemberVerificationStatusAtomic(
        targetUid: String,
        verified: Boolean,
        adminUid: String
    ): Result<Unit> = try {
        val cleanTargetUid = targetUid.trim()
        if (cleanTargetUid.isBlank()) {
            Result.failure(IllegalArgumentException("Target UID is blank"))
        } else {
            val nowMs = System.currentTimeMillis()
            val payload = if (verified) {
                mapOf<String, Any>(
                    "samajVerified" to true,
                    "isVerified" to true,
                    "isVerifiedMember" to true,
                    "verificationStatus" to "VERIFIED",
                    "verifiedAt" to nowMs,
                    "verifiedAtMillis" to nowMs,
                    "verifiedBy" to adminUid,
                    "verifiedByUid" to adminUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                mapOf<String, Any>(
                    "samajVerified" to false,
                    "isVerified" to false,
                    "isVerifiedMember" to false,
                    "verificationStatus" to "UNVERIFIED",
                    "verifiedAtMillis" to 0L,
                    "verifiedByUid" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            val userRef = db.collection("users").document(cleanTargetUid)
            val memberRef = db.collection("members").document(cleanTargetUid)
            val userExists = runCatching { userRef.get().await().exists() }.getOrDefault(false)
            val memberExists = runCatching { memberRef.get().await().exists() }.getOrDefault(false)
            val batch = db.batch()
            if (userExists || !memberExists) {
                batch.set(userRef, payload, SetOptions.merge())
            }
            if (memberExists) {
                batch.set(memberRef, payload, SetOptions.merge())
            }
            batch.commit().await()
            Result.success(Unit)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "users/$targetUid")
        Result.failure(e)
    }

    suspend fun suspendUserAccount(
        targetUid: String,
        reason: String,
        adminUid: String
    ): Result<Unit> = try {
        val cleanUid = targetUid.trim()
        val cleanReason = reason.trim().take(1000)
        if (cleanUid.isBlank() || cleanReason.isBlank()) {
            Result.failure(IllegalArgumentException("UID and suspension reason are required"))
        } else {
            val nowMs = System.currentTimeMillis()
            val payload = mapOf<String, Any>(
                "accountStatus" to "SUSPENDED",
                "isSuspended" to true,
                "suspensionReason" to cleanReason,
                "suspendedAt" to nowMs,
                "appealStatus" to "NONE",
                "appealMessage" to "",
                "appealSentAt" to 0L,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val userRef = db.collection("users").document(cleanUid)
            val memberRef = db.collection("members").document(cleanUid)
            val batch = db.batch()
            batch.set(userRef, payload, SetOptions.merge())
            if (runCatching { memberRef.get().await().exists() }.getOrDefault(false)) {
                batch.set(
                    memberRef,
                    mapOf(
                        "accountStatus" to "SUSPENDED",
                        "isSuspended" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
            }
            batch.commit().await()
            Result.success(Unit)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "users/$targetUid")
        Result.failure(e)
    }

    suspend fun unsuspendUserAccount(
        targetUid: String,
        adminUid: String
    ): Result<Unit> = try {
        val cleanUid = targetUid.trim()
        if (cleanUid.isBlank()) {
            Result.failure(IllegalArgumentException("UID is blank"))
        } else {
            val userRef = db.collection("users").document(cleanUid)
            val memberRef = db.collection("members").document(cleanUid)
            val appealRef = db.collection("suspension_appeals").document(cleanUid)
            val batch = db.batch()
            batch.set(
                userRef,
                mapOf(
                    "accountStatus" to "ACTIVE",
                    "isSuspended" to false,
                    "suspensionReason" to "",
                    "suspendedAt" to 0L,
                    "appealStatus" to "APPROVED",
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )
            if (runCatching { memberRef.get().await().exists() }.getOrDefault(false)) {
                batch.set(
                    memberRef,
                    mapOf(
                        "accountStatus" to "ACTIVE",
                        "isSuspended" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
            }
            if (runCatching { appealRef.get().await().exists() }.getOrDefault(false)) {
                batch.set(
                    appealRef,
                    mapOf(
                        "status" to "APPROVED",
                        "resolvedBy" to adminUid,
                        "resolvedAt" to System.currentTimeMillis(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
            }
            batch.commit().await()
            Result.success(Unit)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "users/$targetUid")
        Result.failure(e)
    }

    suspend fun submitSuspensionAppeal(
        uid: String,
        message: String,
        fullName: String,
        phone: String
    ): Result<Unit> = try {
        val cleanUid = uid.trim()
        val cleanMsg = message.trim().take(1500)
        if (cleanUid.isBlank() || cleanMsg.isBlank()) {
            Result.failure(IllegalArgumentException("Appeal message cannot be empty"))
        } else {
            val nowMs = System.currentTimeMillis()
            val appealRef = db.collection("suspension_appeals").document(cleanUid)
            val userRef = db.collection("users").document(cleanUid)
            appealRef.set(
                mapOf(
                    "uid" to cleanUid,
                    "fullName" to fullName.trim().take(120),
                    "phone" to phone.trim().take(32),
                    "appealMessage" to cleanMsg,
                    "status" to "PENDING",
                    "appealSentAt" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
            userRef.update(
                mapOf(
                    "appealMessage" to cleanMsg,
                    "appealStatus" to "PENDING",
                    "appealSentAt" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "suspension_appeals/$uid")
        Result.failure(e)
    }

    suspend fun softDeleteUserAccount(
        targetUid: String,
        adminUid: String
    ): Result<Unit> = try {
        val cleanUid = targetUid.trim()
        if (cleanUid.isBlank()) {
            Result.failure(IllegalArgumentException("UID is blank"))
        } else {
            val nowMs = System.currentTimeMillis()
            val payload = mapOf<String, Any>(
                "isDeleted" to true,
                "accountStatus" to "DELETED",
                "deletedAt" to nowMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val userRef = db.collection("users").document(cleanUid)
            val memberRef = db.collection("members").document(cleanUid)
            val batch = db.batch()
            batch.set(userRef, payload, SetOptions.merge())
            if (runCatching { memberRef.get().await().exists() }.getOrDefault(false)) {
                batch.set(memberRef, payload, SetOptions.merge())
            }
            batch.commit().await()
            Result.success(Unit)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "users/$targetUid")
        Result.failure(e)
    }

    suspend fun recoverDeletedUserAccount(
        targetUid: String,
        adminUid: String
    ): Result<Unit> = try {
        val cleanUid = targetUid.trim()
        if (cleanUid.isBlank()) {
            Result.failure(IllegalArgumentException("UID is blank"))
        } else {
            val payload = mapOf<String, Any>(
                "isDeleted" to false,
                "accountStatus" to "ACTIVE",
                "deletedAt" to 0L,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val userRef = db.collection("users").document(cleanUid)
            val memberRef = db.collection("members").document(cleanUid)
            val batch = db.batch()
            batch.set(userRef, payload, SetOptions.merge())
            if (runCatching { memberRef.get().await().exists() }.getOrDefault(false)) {
                batch.set(memberRef, payload, SetOptions.merge())
            }
            batch.commit().await()
            Result.success(Unit)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "users/$targetUid")
        Result.failure(e)
    }

    private suspend fun deleteStorageUrlSafely(storage: FirebaseStorage, url: String): Int {
        val cleanUrl = url.trim()
        if (!cleanUrl.startsWith("https://", ignoreCase = true) &&
            !cleanUrl.startsWith("gs://", ignoreCase = true)
        ) {
            return 0
        }
        val isFirebaseStorageUrl = cleanUrl.contains("firebasestorage", ignoreCase = true) ||
            cleanUrl.startsWith("gs://${ReelUploadQueueManager.EXPECTED_STORAGE_BUCKET}", ignoreCase = true)
        if (!isFirebaseStorageUrl) return 0
        return try {
            storage.getReferenceFromUrl(cleanUrl).delete().await()
            1
        } catch (c: CancellationException) {
            throw c
        } catch (e: Exception) {
            Log.w("FirebaseSamajRepo", "Storage URL delete skipped ($cleanUrl): ${e.message}")
            0
        }
    }

    private suspend fun deleteStoragePrefixRecursively(prefixRef: StorageReference): Int {
        var deletedCount = 0
        val listResult = try {
            prefixRef.listAll().await()
        } catch (c: CancellationException) {
            throw c
        } catch (e: Exception) {
            Log.w("FirebaseSamajRepo", "Storage listAll skipped (${prefixRef.path}): ${e.message}")
            return 0
        }
        for (item in listResult.items) {
            try {
                item.delete().await()
                deletedCount++
            } catch (c: CancellationException) {
                throw c
            } catch (e: Exception) {
                Log.w("FirebaseSamajRepo", "Storage item delete skipped (${item.path}): ${e.message}")
            }
        }
        for (subPrefix in listResult.prefixes) {
            deletedCount += deleteStoragePrefixRecursively(subPrefix)
        }
        return deletedCount
    }

    private suspend fun batchDeleteDocRefs(refs: List<DocumentReference>): Int {
        if (refs.isEmpty()) return 0
        var deleted = 0
        for (chunk in refs.chunked(450)) {
            val batch = db.batch()
            chunk.forEach { batch.delete(it) }
            try {
                batch.commit().await()
                deleted += chunk.size
            } catch (c: CancellationException) {
                throw c
            } catch (e: Exception) {
                Log.w("FirebaseSamajRepo", "Batch delete fallback per-doc due to: ${e.message}")
                for (ref in chunk) {
                    try {
                        ref.delete().await()
                        deleted++
                    } catch (innerC: CancellationException) {
                        throw innerC
                    } catch (_: Exception) {
                    }
                }
            }
        }
        return deleted
    }

    suspend fun executeAccountDeletionWithGateway(
        uid: String,
        gateway: AccountDeletionGateway
    ): Result<AccountDeletionCleanupReport> {
        val cleanUid = uid.trim()
        if (cleanUid.isBlank()) {
            return Result.failure(IllegalArgumentException("UID रिक्त है"))
        }
        return try {
            // Firestore aur Storage cleanup hamesha FirebaseAuth.delete() se pehle chalayein
            // kyunki auth delete ke baad owner rules writes/deletes block kar dengi
            val postsDeleted = gateway.deleteUserPosts(cleanUid)
            val reelsDeleted = gateway.deleteUserReels(cleanUid)
            val storageDeleted = gateway.deleteUserStorageMedia(cleanUid)
            val coreDocsDeleted = gateway.deleteCoreUserDocuments(cleanUid)
            val authDeleted = gateway.deleteFirebaseAuthUser(cleanUid)
            Result.success(
                AccountDeletionCleanupReport(
                    deletedPostsCount = postsDeleted,
                    deletedReelsCount = reelsDeleted,
                    deletedStorageFilesCount = storageDeleted,
                    deletedCoreDocsCount = coreDocsDeleted,
                    authDeleted = authDeleted
                )
            )
        } catch (c: CancellationException) {
            throw c
        } catch (reauthEx: FirebaseAuthRecentLoginRequiredException) {
            Log.w("FirebaseSamajRepo", "Account delete requires recent login for uid=$cleanUid: ${reauthEx.message}")
            Result.failure(reauthEx)
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.DELETE, "users/$cleanUid")
            Result.failure(e)
        }
    }

    suspend fun reauthenticateCurrentUser(credential: AuthCredential): Result<Unit> {
        val user = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
            ?: return Result.failure(IllegalStateException("उपयोगकर्ता लॉगिन नहीं है।"))
        return try {
            user.reauthenticate(credential).await()
            Result.success(Unit)
        } catch (c: CancellationException) {
            throw c
        } catch (e: Exception) {
            Log.w("FirebaseSamajRepo", "Re-authentication failed: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun deleteUserAccountData(uid: String): Result<Unit> {
        val storage = ReelUploadQueueManager.getConfiguredStorage()
        val gateway = object : AccountDeletionGateway {
            override suspend fun deleteUserPosts(uid: String): Int {
                val snap = runCatching {
                    db.collection("posts")
                        .whereEqualTo("ownerUid", uid)
                        .get()
                        .await()
                }.getOrNull() ?: return 0
                snap.documents.forEach { doc ->
                    deleteStorageUrlSafely(storage, doc.str("mediaUrl"))
                }
                return batchDeleteDocRefs(snap.documents.map { it.reference })
            }

            override suspend fun deleteUserReels(uid: String): Int {
                val snap = runCatching {
                    db.collection("reels")
                        .whereEqualTo("ownerUid", uid)
                        .get()
                        .await()
                }.getOrNull() ?: return 0
                snap.documents.forEach { doc ->
                    deleteStorageUrlSafely(storage, doc.str("videoUrl"))
                    deleteStorageUrlSafely(storage, doc.str("mediaUrl"))
                    deleteStorageUrlSafely(storage, doc.str("thumbnailUrl"))
                }
                return batchDeleteDocRefs(snap.documents.map { it.reference })
            }

            override suspend fun deleteUserStorageMedia(uid: String): Int {
                var totalDeleted = 0
                totalDeleted += deleteStoragePrefixRecursively(storage.reference.child("reels/$uid"))
                totalDeleted += deleteStoragePrefixRecursively(storage.reference.child("reels_media/$uid"))
                return totalDeleted
            }

            override suspend fun deleteCoreUserDocuments(uid: String): Int {
                var deleted = 0
                listOf("users", "members", "blood_donors").forEach { col ->
                    val ok = runCatching {
                        db.collection(col).document(uid).delete().await()
                        true
                    }.getOrDefault(false)
                    if (ok) deleted++
                }
                return deleted
            }

            override suspend fun deleteFirebaseAuthUser(uid: String): Boolean {
                val currentUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
                if (currentUser != null && currentUser.uid == uid) {
                    currentUser.delete().await()
                    return true
                }
                return false
            }
        }
        return executeAccountDeletionWithGateway(uid, gateway).map { Unit }
    }

    data class DirectorySyncedMember(
        val member: SamajMember,
        val createdAtMillis: Long = 0L,
        val updatedAtMillis: Long = 0L
    )

    private fun DocumentSnapshot.isActiveDirectoryDocument(): Boolean {
        if (boolVal("isDeleted", false) || boolVal("deleted", false)) return false
        val status = str("accountStatus").trim().uppercase(java.util.Locale.ROOT)
        if (status == "DELETED" || status == "SUSPENDED") return false
        if (boolVal("isSuspended", false)) return false
        val nameVal = str("fullName").ifBlank { str("name") }.trim()
        val phoneVal = extractPhoneFromSnapshot(this)
        return nameVal.isNotBlank() || phoneVal.isNotBlank()
    }

    private fun DocumentSnapshot.toDirectorySyncedMember(): DirectorySyncedMember? {
        if (!isActiveDirectoryDocument()) return null
        val createdMs = getTimestamp("createdAt")?.toDate()?.time
            ?: longVal("createdAtMillis", 0L)
        val updatedMs = getTimestamp("updatedAt")?.toDate()?.time
            ?: longVal("updatedAtMillis", 0L)
        return DirectorySyncedMember(
            member = toSamajMember(fallbackUid = id),
            createdAtMillis = createdMs,
            updatedAtMillis = updatedMs
        )
    }

    fun observeDirectoryMembersFirstPage(
        pageSize: Long = DIRECTORY_PAGE_SIZE
    ): Flow<FirestorePageResult<SamajMember>> {
        val baseQuery = db.collection("members")
            .whereEqualTo("visibility", "PUBLIC")
        val query = if (pageSize > 0L) baseQuery.limit(pageSize) else baseQuery
        return query
            .snapshots()
            .map { snapshot ->
                val members = snapshot.documents.mapNotNull { doc ->
                    if (!doc.isActiveDirectoryDocument()) null else doc.toSamajMember(fallbackUid = doc.id)
                }
                FirestorePageResult(
                    items = members,
                    lastVisible = snapshot.documents.lastOrNull(),
                    hasMore = pageSize > 0L && snapshot.documents.size.toLong() >= pageSize
                )
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "members")
                emit(FirestorePageResult(emptyList(), lastVisible = null, hasMore = false))
            }
    }

    suspend fun fetchNextDirectoryMembersPage(
        lastVisible: DocumentSnapshot,
        pageSize: Long = DIRECTORY_PAGE_SIZE
    ): Result<FirestorePageResult<SamajMember>> = try {
        val safePageSize = pageSize.coerceAtLeast(1L)
        val snap = db.collection("members")
            .whereEqualTo("visibility", "PUBLIC")
            .startAfter(lastVisible)
            .limit(safePageSize)
            .get()
            .await()
        val members = snap.documents.mapNotNull { doc ->
            if (!doc.isActiveDirectoryDocument()) null else doc.toSamajMember(fallbackUid = doc.id)
        }
        Result.success(
            FirestorePageResult(
                items = members,
                lastVisible = snap.documents.lastOrNull(),
                hasMore = snap.documents.size.toLong() >= safePageSize
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "members")
        Result.failure(e)
    }

    fun observeDirectoryMembers(limit: Long = DIRECTORY_PAGE_SIZE): Flow<List<SamajMember>> =
        observeDirectoryMembersFirstPage(pageSize = limit).map { it.items }

    fun observeAllUsersForDirectory(): Flow<List<DirectorySyncedMember>> =
        db.collection("users")
            .snapshots()
            .map { snapshot ->
                snapshot.documents
                    .mapNotNull { it.toDirectorySyncedMember() }
                    .sortedByDescending { maxOf(it.createdAtMillis, it.updatedAtMillis) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "users")
                emit(emptyList())
            }

    fun observeAllUsersForAdmin(): Flow<List<SamajMember>> =
        db.collection("users")
            .snapshots()
            .map { snapshot ->
                snapshot.documents
                    .mapNotNull { doc ->
                        if (!doc.isActiveDirectoryDocument()) null else doc.toSamajMember(fallbackUid = doc.id)
                    }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "users")
                emit(emptyList())
            }

    suspend fun saveUserFcmToken(uid: String, token: String): Result<Unit> = try {
        if (uid.isBlank() || token.isBlank()) {
            Result.success(Unit)
        } else {
            val userRef = db.collection("users").document(uid)
            val snap = runCatching { userRef.get().await() }.getOrNull()
            if (snap != null && snap.exists()) {
                userRef.update(
                    mapOf(
                        "fcmToken" to token.trim(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w("FirebaseSamajRepo", "saveUserFcmToken skipped: ${e.message}")
        Result.failure(e)
    }

    suspend fun updateUserLiveLocation(
        uid: String,
        latitude: Double,
        longitude: Double,
        locationLabel: String = ""
    ): Result<Unit> = try {
        if (uid.isBlank() || !LiveGpsLocationHelper.isValidNonZeroCoord(latitude, longitude)) {
            Result.success(Unit)
        } else {
            val nowMs = System.currentTimeMillis()
            val locUpdates = mutableMapOf<String, Any>(
                "latitude" to latitude,
                "longitude" to longitude,
                "locationUpdatedAt" to FieldValue.serverTimestamp(),
                "locationUpdatedAtMillis" to nowMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (locationLabel.isNotBlank()) {
                locUpdates["liveLocationLabel"] = locationLabel.take(160)
            }
            val userRef = db.collection("users").document(uid)
            val userSnap = runCatching { userRef.get().await() }.getOrNull()
            if (userSnap != null && userSnap.exists()) {
                runCatching { userRef.update(locUpdates).await() }
            }
            val memberRef = db.collection("members").document(uid)
            val memberSnap = runCatching { memberRef.get().await() }.getOrNull()
            if (memberSnap != null && memberSnap.exists()) {
                runCatching { memberRef.update(locUpdates).await() }
            }
            val donorRef = db.collection("blood_donors").document(uid)
            val donorSnap = runCatching { donorRef.get().await() }.getOrNull()
            if (donorSnap != null && donorSnap.exists()) {
                runCatching {
                    donorRef.update(
                        mapOf(
                            "latitude" to latitude,
                            "longitude" to longitude,
                            "locationUpdatedAt" to FieldValue.serverTimestamp(),
                            "locationUpdatedAtMillis" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w("FirebaseSamajRepo", "updateUserLiveLocation skipped: ${e.message}")
        Result.failure(e)
    }

    private fun DocumentSnapshot.toSamajMember(fallbackUid: String): SamajMember {
        val phoneVal = extractPhoneFromSnapshot(this)
        val masked = if (phoneVal.length >= 4) "+91 ••••• ••${phoneVal.takeLast(3)}" else ""
        val latVal = (get("latitude") as? Number)?.toDouble()
        val lngVal = (get("longitude") as? Number)?.toDouble()
        val locUpdatedAt = longVal("locationUpdatedAtMillis", 0L)
        val resolvedUid = str("uid").ifBlank { str("ownerUid").ifBlank { fallbackUid } }
        val resolvedAdminRole = if (resolvedUid == AUTHORIZED_SUPER_ADMIN_UID) {
            AdminRole.SUPER_ADMIN
        } else {
            AdminRole.NONE
        }
        val parsedGender = MemberGender.fromStoredValue(str("gender"))
        val parsedGenderLocked = boolVal("genderLocked", parsedGender != MemberGender.UNSPECIFIED)
        val storedPhoto = str("photoUrl").ifBlank { str("photoStatusLabel") }
        val storedTehsil = str("tehsil").ifBlank { str("tehsilOrCity") }
        val storedAreaName = str("areaName").ifBlank { str("villageOrWard") }
        val storedAreaTypeStr = str("areaType", "RURAL")
        val storedAreaType = if (storedAreaTypeStr.equals("City", ignoreCase = true) || storedAreaTypeStr.equals("URBAN", ignoreCase = true)) AreaType.URBAN else AreaType.RURAL
        val storedMobile = str("mobileNumber").ifBlank { phoneVal }
        val storedAge = intVal("age", 0)
        val profileCompletedVal = boolVal("profileCompleted", false)
        val resolvedFullName = str("fullName").ifBlank { str("name") }.trim().ifBlank { "समाज सदस्य" }

        val rawVerStatus = str("verificationStatus").trim().uppercase(java.util.Locale.ROOT)
        val isSamajVer = getBoolean("samajVerified")
        val isVerFlag = getBoolean("isVerified")
        val isLegacyVer = getBoolean("isVerifiedMember")
        val canonicalVerified = when {
            rawVerStatus == "UNVERIFIED" && isSamajVer != true && isVerFlag != true -> false
            isSamajVer == true || isVerFlag == true || rawVerStatus == "VERIFIED" -> true
            rawVerStatus.isBlank() && isLegacyVer == true -> true
            else -> false
        }
        val resolvedVerStatus = when {
            canonicalVerified -> "VERIFIED"
            rawVerStatus == "UNVERIFIED" || isSamajVer == false || isVerFlag == false -> "UNVERIFIED"
            else -> rawVerStatus
        }
        val resolvedVerifiedAt = longVal("verifiedAt", longVal("verifiedAtMillis", 0L))
        val resolvedVerifiedBy = str("verifiedBy").ifBlank { str("verifiedByUid") }

        return SamajMember(
            uid = resolvedUid,
            fullName = resolvedFullName,
            gotraOrLineage = str("gotraOrLineage"),
            age = storedAge,
            education = str("education"),
            areaType = storedAreaType,
            state = str("state"),
            district = str("district"),
            tehsilOrCity = storedTehsil,
            villageOrWard = storedAreaName,
            workType = runCatching { WorkType.valueOf(str("workType", "OTHER")) }.getOrDefault(WorkType.OTHER),
            designation = str("designation"),
            workLocation = str("workLocation"),
            allowDirectCall = boolVal("allowDirectCall", false),
            allowWhatsApp = boolVal("allowWhatsApp", false),
            maskedPhoneHint = masked,
            publicPhoneIfAllowed = phoneVal.ifBlank { storedMobile },
            referralCode = str("referralCode", "OAD-${fallbackUid.take(6).uppercase()}"),
            isVerifiedMember = canonicalVerified,
            avatarStyleId = intVal("avatarStyleId", 0),
            photoStatusLabel = storedPhoto.takeIf { it.isNotBlank() },
            adminRole = resolvedAdminRole,
            gender = parsedGender,
            genderLocked = parsedGenderLocked,
            latitude = if (LiveGpsLocationHelper.isValidNonZeroCoord(latVal, lngVal)) latVal else null,
            longitude = if (LiveGpsLocationHelper.isValidNonZeroCoord(latVal, lngVal)) lngVal else null,
            locationUpdatedAtMillis = locUpdatedAt,
            hasBlueTick = boolVal("hasBlueTick", false),
            blueTickPlanId = str("blueTickPlanId"),
            blueTickPlanName = str("blueTickPlanName"),
            blueTickDurationDays = intVal("blueTickDurationDays", 0),
            blueTickStartAtMillis = longVal("blueTickStartAtMillis", 0L),
            blueTickExpiryAtMillis = longVal("blueTickExpiryAtMillis", 0L),
            blueTickGrantedBy = str("blueTickGrantedBy"),
            blueTickVerificationId = str("blueTickVerificationId"),
            profileCompleted = profileCompletedVal,
            verificationStatus = resolvedVerStatus,
            verifiedAt = resolvedVerifiedAt,
            verifiedBy = resolvedVerifiedBy
        )
    }

    // =========================================================================
    // SOCIAL POSTS, GALLERY, REELS & STORIES
    // =========================================================================
    private fun mapPostsSnapshot(
        snap: com.google.firebase.firestore.QuerySnapshot,
        currentUid: String
    ): List<SocialPost> {
        return snap.documents.map { doc ->
            val likedBy = doc.strList("likedByUids")
            val ts = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            val sortKey = ts?.toDate()?.time ?: 0L
            sortKey to SocialPost(
                id = doc.id,
                authorId = doc.str("ownerUid"),
                authorName = doc.str("authorName", "सदस्य"),
                authorLocation = doc.str("authorLocation"),
                authorDesignation = doc.str("authorDesignation"),
                avatarStyleId = doc.intVal("avatarStyleId", 0),
                timeAgo = formatTimestamp(ts),
                categoryTag = doc.str("categoryTag", "समाज पोस्ट"),
                bannerTitleHindi = doc.str("bannerTitleHindi"),
                bannerSubtitleHindi = doc.str("bannerSubtitleHindi"),
                captionHindi = doc.str("captionHindi"),
                likesCount = doc.intVal("likesCount", likedBy.size),
                isLiked = currentUid in likedBy,
                sharesCount = doc.intVal("sharesCount", 0),
                viewsCount = doc.intVal("viewsCount", 0),
                visualThemeId = doc.intVal("visualThemeId", 0),
                useMaaJasmaPhoto = doc.boolVal("useMaaJasmaPhoto", false),
                mediaUrl = doc.str("mediaUrl"),
                mediaType = doc.str("mediaType").ifBlank {
                    if (doc.str("mediaUrl").isNotBlank()) "IMAGE" else "TEXT"
                },
                mediaFilterId = doc.str("mediaFilterId", "ORIGINAL"),
                overlayText = doc.str("overlayText"),
                overlayEmoji = doc.str("overlayEmoji"),
                overlayTextColorHex = doc.str("overlayTextColorHex", "#FFFFFF"),
                overlayPosition = doc.str("overlayPosition", "CENTER"),
                comments = doc.parseComments(),
                authorType = doc.str("authorType", "PERSONAL").ifBlank { "PERSONAL" },
                proPageHandle = doc.str("proPageHandle"),
                authorAvatarUrl = doc.str("authorAvatarUrl")
            )
        }.sortedWith(compareByDescending<Pair<Long, SocialPost>> { it.first }.thenByDescending { it.second.id })
            .map { it.second }
    }

    fun observePostsFirstPage(
        currentUid: String,
        pageSize: Long = POSTS_PAGE_SIZE
    ): Flow<FirestorePageResult<SocialPost>> {
        val baseQuery = db.collection("posts")
            .whereEqualTo("visibility", "PUBLIC")
        val indexedQuery = baseQuery.orderBy("createdAt", Query.Direction.DESCENDING)
            .let { q -> if (pageSize > 0L) q.limit(pageSize) else q }
        val fallbackQuery = if (pageSize > 0L) baseQuery.limit(pageSize) else baseQuery

        return indexedQuery
            .snapshots()
            .map { snap ->
                FirestorePageResult(
                    items = mapPostsSnapshot(snap, currentUid),
                    lastVisible = snap.documents.lastOrNull(),
                    hasMore = pageSize > 0L && snap.documents.size.toLong() >= pageSize,
                    usedIndexFallback = false
                )
            }
            .catch { e ->
                if (e is CancellationException) throw e
                val fsEx = e as? com.google.firebase.firestore.FirebaseFirestoreException
                if (fsEx?.code == com.google.firebase.firestore.FirebaseFirestoreException.Code.FAILED_PRECONDITION) {
                    Log.w("FirebaseSamajRepo", "Posts composite index missing; using index-free fallback query.")
                    emitAll(
                        fallbackQuery.snapshots()
                            .map { snap ->
                                FirestorePageResult(
                                    items = mapPostsSnapshot(snap, currentUid),
                                    lastVisible = snap.documents.lastOrNull(),
                                    hasMore = pageSize > 0L && snap.documents.size.toLong() >= pageSize,
                                    usedIndexFallback = true
                                )
                            }
                            .catch { inner ->
                                if (inner is CancellationException) throw inner
                                FirestoreErrorHandler.handleFirestoreError(inner, OperationType.LIST, "posts")
                                emit(FirestorePageResult(emptyList(), lastVisible = null, hasMore = false, usedIndexFallback = true))
                            }
                    )
                } else {
                    FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "posts")
                    emit(FirestorePageResult(emptyList(), lastVisible = null, hasMore = false))
                }
            }
    }

    suspend fun fetchNextPostsPage(
        currentUid: String,
        lastVisible: DocumentSnapshot,
        pageSize: Long = POSTS_PAGE_SIZE,
        useIndexFallback: Boolean = false
    ): Result<FirestorePageResult<SocialPost>> {
        val safePageSize = pageSize.coerceAtLeast(1L)
        val baseQuery = db.collection("posts")
            .whereEqualTo("visibility", "PUBLIC")
        val indexedQuery = baseQuery
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .startAfter(lastVisible)
            .limit(safePageSize)
        val fallbackQuery = baseQuery
            .startAfter(lastVisible)
            .limit(safePageSize)
        return try {
            val snap = if (useIndexFallback) {
                fallbackQuery.get().await()
            } else {
                indexedQuery.get().await()
            }
            Result.success(
                FirestorePageResult(
                    items = mapPostsSnapshot(snap, currentUid),
                    lastVisible = snap.documents.lastOrNull(),
                    hasMore = snap.documents.size.toLong() >= safePageSize,
                    usedIndexFallback = useIndexFallback
                )
            )
        } catch (c: CancellationException) {
            throw c
        } catch (e: Exception) {
            val fsEx = e as? com.google.firebase.firestore.FirebaseFirestoreException
            if (!useIndexFallback && fsEx?.code == com.google.firebase.firestore.FirebaseFirestoreException.Code.FAILED_PRECONDITION) {
                return try {
                    val snap = fallbackQuery.get().await()
                    Result.success(
                        FirestorePageResult(
                            items = mapPostsSnapshot(snap, currentUid),
                            lastVisible = snap.documents.lastOrNull(),
                            hasMore = snap.documents.size.toLong() >= safePageSize,
                            usedIndexFallback = true
                        )
                    )
                } catch (innerC: CancellationException) {
                    throw innerC
                } catch (inner: Exception) {
                    FirestoreErrorHandler.handleFirestoreError(inner, OperationType.LIST, "posts")
                    Result.failure(inner)
                }
            }
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "posts")
            Result.failure(e)
        }
    }

    fun observePosts(currentUid: String, limit: Long = POSTS_PAGE_SIZE): Flow<List<SocialPost>> =
        observePostsFirstPage(currentUid = currentUid, pageSize = limit).map { it.items }

    suspend fun createPost(
        uid: String,
        post: SocialPost,
        mediaUrl: String = "",
        mediaType: String = ""
    ): Result<Unit> = try {
        val docId = post.id.ifBlank { "post_${System.currentTimeMillis()}" }
        val resolvedMediaUrl = mediaUrl.ifBlank { post.mediaUrl }
        val resolvedMediaType = mediaType.ifBlank { post.mediaType }.ifBlank {
            if (resolvedMediaUrl.isNotBlank()) "IMAGE" else "TEXT"
        }
        val data = mapOf(
            "ownerUid" to uid,
            "visibility" to "PUBLIC",
            "authorName" to post.authorName.ifBlank { "सदस्य" },
            "authorLocation" to post.authorLocation,
            "authorDesignation" to post.authorDesignation,
            "authorType" to post.authorType.ifBlank { "PERSONAL" },
            "proPageHandle" to post.proPageHandle,
            "authorAvatarUrl" to post.authorAvatarUrl,
            "avatarStyleId" to post.avatarStyleId,
            "categoryTag" to post.categoryTag,
            "bannerTitleHindi" to post.bannerTitleHindi,
            "bannerSubtitleHindi" to post.bannerSubtitleHindi,
            "captionHindi" to post.captionHindi.ifBlank { post.bannerTitleHindi.ifBlank { "समाज अपडेट" } },
            "mediaUrl" to resolvedMediaUrl,
            "mediaType" to resolvedMediaType,
            "likesCount" to 0,
            "sharesCount" to 0,
            "viewsCount" to 1,
            "visualThemeId" to post.visualThemeId,
            "useMaaJasmaPhoto" to post.useMaaJasmaPhoto,
            "mediaFilterId" to post.mediaFilterId,
            "overlayText" to post.overlayText,
            "overlayEmoji" to post.overlayEmoji,
            "overlayTextColorHex" to post.overlayTextColorHex,
            "overlayPosition" to post.overlayPosition,
            "likedByUids" to emptyList<String>(),
            "comments" to emptyList<Map<String, Any>>(),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("posts").document(docId).set(data).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "posts")
        Result.failure(e)
    }

    suspend fun updatePost(
        postId: String,
        titleHindi: String,
        subtitleHindi: String,
        captionHindi: String,
        categoryTag: String? = null,
        mediaUrl: String? = null,
        mediaType: String? = null
    ): Result<Unit> = try {
        val updates = mutableMapOf<String, Any>(
            "bannerTitleHindi" to titleHindi.trim(),
            "bannerSubtitleHindi" to subtitleHindi.trim(),
            "captionHindi" to captionHindi.trim(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (!categoryTag.isNullOrBlank()) {
            updates["categoryTag"] = categoryTag.trim()
        }
        if (mediaUrl != null) {
            updates["mediaUrl"] = mediaUrl.trim()
            if (mediaUrl.isNotBlank()) {
                updates["useMaaJasmaPhoto"] = false
            }
        }
        if (!mediaType.isNullOrBlank()) {
            updates["mediaType"] = mediaType.trim()
        }
        db.collection("posts").document(postId).update(updates).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "posts/$postId")
        Result.failure(e)
    }

    suspend fun togglePostLike(postId: String, uid: String, currentlyLiked: Boolean, currentCount: Int): Result<Unit> = try {
        val newCount = if (currentlyLiked) (currentCount - 1).coerceAtLeast(0) else currentCount + 1
        val op = if (currentlyLiked) FieldValue.arrayRemove(uid) else FieldValue.arrayUnion(uid)
        db.collection("posts").document(postId).update(
            mapOf(
                "likesCount" to newCount,
                "likedByUids" to op,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "posts/$postId")
        Result.failure(e)
    }

    suspend fun addPostComment(postId: String, comment: SocialComment): Result<Unit> = try {
        val commentMap = mapOf(
            "id" to comment.id,
            "authorId" to comment.authorId,
            "authorName" to comment.authorName,
            "authorLocation" to comment.authorLocation,
            "avatarStyleId" to comment.avatarStyleId,
            "text" to comment.text,
            "timeAgo" to comment.timeAgo
        )
        db.collection("posts").document(postId).update(
            mapOf(
                "comments" to FieldValue.arrayUnion(commentMap),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "posts/$postId")
        Result.failure(e)
    }

    suspend fun deletePost(postId: String): Result<Unit> = try {
        db.collection("posts").document(postId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.DELETE, "posts/$postId")
        Result.failure(e)
    }

    private fun mapReelDocument(
        doc: DocumentSnapshot,
        currentUid: String
    ): Pair<Long, SocialReel> {
        val likedBy = doc.strList("likedByUids")
        val views = doc.intVal("viewsCount", 0)
        val ts = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val sortKey = ts?.toDate()?.time ?: 0L
        val rawMediaUrl = doc.str("mediaUrl")
            .ifBlank { doc.str("videoUrl") }
            .ifBlank { doc.str("reelVideoUrl") }
            .ifBlank { doc.str("mediaUri") }
            .ifBlank { doc.str("url") }
            .trim()
        val rawVideoUrl = doc.str("videoUrl")
            .ifBlank { doc.str("reelVideoUrl") }
            .trim()
        val rawThumbnailUrl = doc.str("thumbnailUrl")
            .ifBlank { doc.str("thumbUrl") }
            .ifBlank { doc.str("coverUrl") }
            .ifBlank { doc.str("posterUrl") }
            .trim()
        val rawMediaType = doc.str("mediaType").trim()
        val resolvedMediaType = when {
            rawMediaType.equals("VIDEO", ignoreCase = true) -> "VIDEO"
            rawVideoUrl.isNotBlank() -> "VIDEO"
            com.example.ui.components.isVideoMediaUrl(rawMediaUrl) -> "VIDEO"
            rawMediaType.isNotBlank() -> rawMediaType.uppercase(Locale.ROOT)
            rawMediaUrl.isNotBlank() -> "IMAGE"
            else -> "TEXT"
        }
        val resolvedVideoUrl = when {
            rawVideoUrl.isNotBlank() -> rawVideoUrl
            resolvedMediaType == "VIDEO" -> rawMediaUrl
            else -> ""
        }
        val rawStatus = doc.str("status").trim().lowercase(Locale.ROOT)
        val resolvedStatus = when {
            rawStatus.isNotBlank() -> rawStatus
            resolvedVideoUrl.startsWith("https://", ignoreCase = true) -> "ready"
            else -> "broken"
        }
        return sortKey to SocialReel(
            id = doc.id,
            authorId = doc.str("ownerUid").ifBlank { doc.str("uid") }.ifBlank { doc.str("authorId") },
            authorName = doc.str("authorName", "सदस्य"),
            authorLocation = doc.str("authorLocation"),
            avatarStyleId = doc.intVal("avatarStyleId", 0),
            reelTitleHindi = doc.str("reelTitleHindi").ifBlank { doc.str("title") },
            captionHindi = doc.str("captionHindi").ifBlank { doc.str("caption") },
            audioTrackName = doc.str("audioTrackName", "ओरिजिनल ऑडियो"),
            viewsCount = views,
            viewsLabel = "$views व्यूज",
            likesCount = doc.intVal("likesCount", likedBy.size),
            isLiked = currentUid in likedBy,
            sharesCount = doc.intVal("sharesCount", 0),
            visualThemeId = doc.intVal("visualThemeId", 0),
            useMaaJasmaPhoto = doc.boolVal("useMaaJasmaPhoto", false) && rawMediaUrl.isBlank(),
            mediaUrl = rawMediaUrl,
            mediaType = resolvedMediaType,
            videoUrl = resolvedVideoUrl,
            thumbnailUrl = rawThumbnailUrl,
            mediaFilterId = doc.str("mediaFilterId", "ORIGINAL"),
            overlayText = doc.str("overlayText"),
            overlayEmoji = doc.str("overlayEmoji"),
            overlayTextColorHex = doc.str("overlayTextColorHex", "#FFFFFF"),
            overlayPosition = doc.str("overlayPosition", "CENTER"),
            audioArtistName = doc.str("audioArtistName"),
            audioPreviewUrl = doc.str("audioPreviewUrl"),
            audioArtworkUrl = doc.str("audioArtworkUrl"),
            comments = doc.parseComments(),
            createdAtMillis = sortKey,
            status = resolvedStatus,
            authorType = doc.str("authorType", "PERSONAL").ifBlank { "PERSONAL" },
            proPageHandle = doc.str("proPageHandle"),
            authorAvatarUrl = doc.str("authorAvatarUrl")
        )
    }

    private fun mapReelsSnapshot(
        snap: com.google.firebase.firestore.QuerySnapshot,
        currentUid: String
    ): List<SocialReel> {
        return snap.documents
            .map { doc -> mapReelDocument(doc, currentUid) }
            .sortedWith(compareByDescending<Pair<Long, SocialReel>> { it.first }.thenByDescending { it.second.id })
            .map { it.second }
    }

    /**
     * किसी रील का ताज़ा Firestore दस्तावेज़ सीधे सर्वर से लाएँ ताकि टूटे/अधूरे videoUrl का मूक रिफ्रेश हो सके।
     */
    suspend fun fetchReelById(reelId: String, currentUid: String): SocialReel? {
        val cleanId = reelId.trim()
        if (cleanId.isBlank()) return null
        val docRef = db.collection("reels").document(cleanId)
        val snap = runCatching {
            docRef.get(com.google.firebase.firestore.Source.SERVER).await()
        }.getOrElse {
            runCatching { docRef.get().await() }.getOrNull()
        } ?: return null
        if (!snap.exists()) return null
        return runCatching { mapReelDocument(snap, currentUid).second }.getOrNull()
    }

    fun observeReelsFirstPage(
        currentUid: String,
        pageSize: Long = REELS_PAGE_SIZE
    ): Flow<FirestorePageResult<SocialReel>> {
        val baseQuery = db.collection("reels")
            .whereEqualTo("visibility", "PUBLIC")
        val indexedQuery = baseQuery.orderBy("createdAt", Query.Direction.DESCENDING)
            .let { q -> if (pageSize > 0L) q.limit(pageSize) else q }
        val fallbackQuery = if (pageSize > 0L) baseQuery.limit(pageSize) else baseQuery

        return indexedQuery
            .snapshots()
            .map { snap ->
                FirestorePageResult(
                    items = mapReelsSnapshot(snap, currentUid),
                    lastVisible = snap.documents.lastOrNull(),
                    hasMore = pageSize > 0L && snap.documents.size.toLong() >= pageSize,
                    usedIndexFallback = false
                )
            }
            .catch { e ->
                if (e is CancellationException) throw e
                val fsEx = e as? com.google.firebase.firestore.FirebaseFirestoreException
                if (fsEx?.code == com.google.firebase.firestore.FirebaseFirestoreException.Code.FAILED_PRECONDITION) {
                    Log.w("FirebaseSamajRepo", "Reels composite index missing; using index-free fallback query.")
                    emitAll(
                        fallbackQuery.snapshots()
                            .map { snap ->
                                FirestorePageResult(
                                    items = mapReelsSnapshot(snap, currentUid),
                                    lastVisible = snap.documents.lastOrNull(),
                                    hasMore = pageSize > 0L && snap.documents.size.toLong() >= pageSize,
                                    usedIndexFallback = true
                                )
                            }
                            .catch { inner ->
                                if (inner is CancellationException) throw inner
                                FirestoreErrorHandler.handleFirestoreError(inner, OperationType.LIST, "reels")
                                emit(FirestorePageResult(emptyList(), lastVisible = null, hasMore = false, usedIndexFallback = true))
                            }
                    )
                } else {
                    FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "reels")
                    emit(FirestorePageResult(emptyList(), lastVisible = null, hasMore = false))
                }
            }
    }

    suspend fun fetchNextReelsPage(
        currentUid: String,
        lastVisible: DocumentSnapshot,
        pageSize: Long = REELS_PAGE_SIZE,
        useIndexFallback: Boolean = false
    ): Result<FirestorePageResult<SocialReel>> {
        val safePageSize = pageSize.coerceAtLeast(1L)
        val baseQuery = db.collection("reels")
            .whereEqualTo("visibility", "PUBLIC")
        val indexedQuery = baseQuery
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .startAfter(lastVisible)
            .limit(safePageSize)
        val fallbackQuery = baseQuery
            .startAfter(lastVisible)
            .limit(safePageSize)
        return try {
            val snap = if (useIndexFallback) {
                fallbackQuery.get().await()
            } else {
                indexedQuery.get().await()
            }
            Result.success(
                FirestorePageResult(
                    items = mapReelsSnapshot(snap, currentUid),
                    lastVisible = snap.documents.lastOrNull(),
                    hasMore = snap.documents.size.toLong() >= safePageSize,
                    usedIndexFallback = useIndexFallback
                )
            )
        } catch (c: CancellationException) {
            throw c
        } catch (e: Exception) {
            val fsEx = e as? com.google.firebase.firestore.FirebaseFirestoreException
            if (!useIndexFallback && fsEx?.code == com.google.firebase.firestore.FirebaseFirestoreException.Code.FAILED_PRECONDITION) {
                return try {
                    val snap = fallbackQuery.get().await()
                    Result.success(
                        FirestorePageResult(
                            items = mapReelsSnapshot(snap, currentUid),
                            lastVisible = snap.documents.lastOrNull(),
                            hasMore = snap.documents.size.toLong() >= safePageSize,
                            usedIndexFallback = true
                        )
                    )
                } catch (innerC: CancellationException) {
                    throw innerC
                } catch (inner: Exception) {
                    FirestoreErrorHandler.handleFirestoreError(inner, OperationType.LIST, "reels")
                    Result.failure(inner)
                }
            }
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "reels")
            Result.failure(e)
        }
    }

    fun observeReels(currentUid: String, limit: Long = REELS_PAGE_SIZE): Flow<List<SocialReel>> =
        observeReelsFirstPage(currentUid = currentUid, pageSize = limit).map { it.items }

    suspend fun createReel(
        uid: String,
        reel: SocialReel,
        mediaUrl: String = "",
        mediaType: String = "",
        thumbnailUrl: String = ""
    ): Result<Unit> {
        return try {
        val docId = reel.id.ifBlank { "reel_${System.currentTimeMillis()}" }
        val resolvedMediaUrl = mediaUrl.ifBlank { reel.videoUrl }.ifBlank { reel.mediaUrl }.trim()
        val rawType = mediaType.ifBlank { reel.mediaType }.trim()
        val resolvedMediaType = when {
            rawType.equals("VIDEO", ignoreCase = true) -> "VIDEO"
            com.example.ui.components.isVideoMediaUrl(resolvedMediaUrl) -> "VIDEO"
            rawType.isNotBlank() && !rawType.equals("TEXT", ignoreCase = true) -> rawType.uppercase(Locale.ROOT)
            resolvedMediaUrl.isNotBlank() -> "IMAGE"
            else -> "TEXT"
        }
        val resolvedVideoUrl = if (resolvedMediaType == "VIDEO") resolvedMediaUrl else reel.videoUrl.trim()
        val rawThumbUrl = thumbnailUrl.ifBlank { reel.thumbnailUrl }.trim()
        val resolvedThumbUrl = if (rawThumbUrl.startsWith("data:", ignoreCase = true)) "" else rawThumbUrl
        // mediaUrl / videoUrl में Base64 data URI बिल्कुल न सेव करें
        if (resolvedMediaUrl.startsWith("data:", ignoreCase = true) ||
            resolvedVideoUrl.startsWith("data:", ignoreCase = true)
        ) {
            return Result.failure(IllegalStateException("Base64 डेटा को रील mediaUrl में सेव करने की अनुमति नहीं है।"))
        }
        // टूटी/अधूरी वीडियो रील को Firestore में कभी सेव न करें
        if (resolvedMediaType == "VIDEO" && !resolvedVideoUrl.startsWith("https://", ignoreCase = true)) {
            return Result.failure(IllegalStateException("वैध https:// वीडियो लिंक के बिना रील प्रकाशित नहीं की जा सकती।"))
        }
        val cleanTitle = reel.reelTitleHindi.ifBlank { "समाज रील" }
        val cleanCaption = reel.captionHindi
        val data = mapOf(
            "uid" to uid,
            "ownerUid" to uid,
            "visibility" to "PUBLIC",
            "status" to "ready",
            "authorName" to reel.authorName.ifBlank { "सदस्य" },
            "authorLocation" to reel.authorLocation,
            "authorType" to reel.authorType.ifBlank { "PERSONAL" },
            "proPageHandle" to reel.proPageHandle,
            "authorAvatarUrl" to reel.authorAvatarUrl,
            "avatarStyleId" to reel.avatarStyleId,
            "title" to cleanTitle,
            "caption" to cleanCaption,
            "reelTitleHindi" to cleanTitle,
            "captionHindi" to cleanCaption,
            "audioTrackName" to reel.audioTrackName,
            "mediaUrl" to resolvedMediaUrl,
            "videoUrl" to resolvedVideoUrl,
            "thumbnailUrl" to resolvedThumbUrl,
            "mediaType" to resolvedMediaType,
            "likesCount" to 0,
            "viewsCount" to 1,
            "sharesCount" to 0,
            "visualThemeId" to reel.visualThemeId,
            "useMaaJasmaPhoto" to (reel.useMaaJasmaPhoto && resolvedMediaUrl.isBlank()),
            "mediaFilterId" to reel.mediaFilterId,
            "overlayText" to reel.overlayText,
            "overlayEmoji" to reel.overlayEmoji,
            "overlayTextColorHex" to reel.overlayTextColorHex,
            "overlayPosition" to reel.overlayPosition,
            "audioArtistName" to reel.audioArtistName,
            "audioPreviewUrl" to reel.audioPreviewUrl,
            "audioArtworkUrl" to reel.audioArtworkUrl,
            "likedByUids" to emptyList<String>(),
            "comments" to emptyList<Map<String, Any>>(),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("reels").document(docId).set(data).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "reels")
        Result.failure(e)
        }
    }

    suspend fun updateReel(
        reelId: String,
        titleHindi: String,
        captionHindi: String,
        audioTrackName: String,
        mediaUrl: String? = null,
        mediaType: String? = null,
        thumbnailUrl: String? = null
    ): Result<Unit> {
        return try {
        val updates = mutableMapOf<String, Any>(
            "reelTitleHindi" to titleHindi.trim(),
            "captionHindi" to captionHindi.trim(),
            "audioTrackName" to audioTrackName.trim(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (mediaUrl != null) {
            val cleanMedia = mediaUrl.trim()
            if (cleanMedia.startsWith("data:", ignoreCase = true)) {
                return Result.failure(IllegalStateException("Base64 डेटा को रील mediaUrl में सेव करने की अनुमति नहीं है।"))
            }
            updates["mediaUrl"] = cleanMedia
            if (cleanMedia.isNotBlank()) {
                updates["useMaaJasmaPhoto"] = false
                if (mediaType.equals("VIDEO", ignoreCase = true) || com.example.ui.components.isVideoMediaUrl(cleanMedia)) {
                    updates["videoUrl"] = cleanMedia
                }
            }
        }
        if (!mediaType.isNullOrBlank()) {
            updates["mediaType"] = mediaType.trim().uppercase(Locale.ROOT)
        }
        if (thumbnailUrl != null) {
            val cleanThumb = thumbnailUrl.trim()
            updates["thumbnailUrl"] = if (cleanThumb.startsWith("data:", ignoreCase = true)) "" else cleanThumb
        }
        db.collection("reels").document(reelId).update(updates).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "reels/$reelId")
        Result.failure(e)
        }
    }

    suspend fun toggleReelLike(reelId: String, uid: String, currentlyLiked: Boolean, currentCount: Int): Result<Unit> = try {
        val newCount = if (currentlyLiked) (currentCount - 1).coerceAtLeast(0) else currentCount + 1
        val op = if (currentlyLiked) FieldValue.arrayRemove(uid) else FieldValue.arrayUnion(uid)
        db.collection("reels").document(reelId).update(
            mapOf(
                "likesCount" to newCount,
                "likedByUids" to op,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "reels/$reelId")
        Result.failure(e)
    }

    suspend fun addReelComment(reelId: String, comment: SocialComment): Result<Unit> = try {
        val commentMap = mapOf(
            "id" to comment.id,
            "authorId" to comment.authorId,
            "authorName" to comment.authorName,
            "authorLocation" to comment.authorLocation,
            "avatarStyleId" to comment.avatarStyleId,
            "text" to comment.text,
            "timeAgo" to comment.timeAgo
        )
        db.collection("reels").document(reelId).update(
            mapOf(
                "comments" to FieldValue.arrayUnion(commentMap),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "reels/$reelId")
        Result.failure(e)
    }

    suspend fun deleteReel(reelId: String): Result<Unit> = try {
        db.collection("reels").document(reelId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.DELETE, "reels/$reelId")
        Result.failure(e)
    }

    fun observeStories(currentUid: String, limit: Long = STORIES_PAGE_SIZE): Flow<List<SocialStory>> =
        db.collection("stories")
            .whereEqualTo("visibility", "PUBLIC")
            .let { q -> if (limit > 0L) q.limit(limit) else q }
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    val ts = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    SocialStory(
                        id = doc.id,
                        authorId = doc.str("ownerUid"),
                        authorName = doc.str("authorName", "सदस्य"),
                        authorLocation = doc.str("authorLocation"),
                        avatarStyleId = doc.intVal("avatarStyleId", 0),
                        titleHindi = doc.str("titleHindi"),
                        subtitleHindi = doc.str("subtitleHindi"),
                        badgeText = doc.str("badgeText", "लाइव स्टोरी"),
                        timeAgo = formatTimestamp(ts),
                        viewsCount = doc.intVal("viewsCount", 0),
                        isOwnStory = doc.str("ownerUid") == currentUid,
                        isViewed = false,
                        visualThemeId = doc.intVal("visualThemeId", 0),
                        useMaaJasmaPhoto = doc.boolVal("useMaaJasmaPhoto", false),
                        mediaUrl = doc.str("mediaUrl"),
                        mediaType = doc.str("mediaType").ifBlank {
                            if (doc.str("mediaUrl").isNotBlank()) "IMAGE" else "TEXT"
                        },
                        mediaFilterId = doc.str("mediaFilterId", "ORIGINAL"),
                        overlayText = doc.str("overlayText"),
                        overlayEmoji = doc.str("overlayEmoji"),
                        overlayTextColorHex = doc.str("overlayTextColorHex", "#FFFFFF"),
                        overlayPosition = doc.str("overlayPosition", "CENTER"),
                        audioTrackName = doc.str("audioTrackName"),
                        audioArtistName = doc.str("audioArtistName"),
                        audioPreviewUrl = doc.str("audioPreviewUrl"),
                        audioArtworkUrl = doc.str("audioArtworkUrl"),
                        authorType = doc.str("authorType", "PERSONAL").ifBlank { "PERSONAL" },
                        proPageHandle = doc.str("proPageHandle"),
                        authorAvatarUrl = doc.str("authorAvatarUrl")
                    )
                }.sortedByDescending { it.id }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "stories")
                emit(emptyList())
            }

    suspend fun createStory(
        uid: String,
        story: SocialStory,
        mediaUrl: String = "",
        mediaType: String = ""
    ): Result<Unit> = try {
        val docId = story.id.ifBlank { "story_${System.currentTimeMillis()}" }
        val resolvedMediaUrl = mediaUrl.ifBlank { story.mediaUrl }
        val resolvedMediaType = mediaType.ifBlank { story.mediaType }.ifBlank {
            if (resolvedMediaUrl.isNotBlank()) "IMAGE" else "TEXT"
        }
        val data = mapOf(
            "ownerUid" to uid,
            "visibility" to "PUBLIC",
            "authorName" to story.authorName.ifBlank { "सदस्य" },
            "authorLocation" to story.authorLocation,
            "authorType" to story.authorType.ifBlank { "PERSONAL" },
            "proPageHandle" to story.proPageHandle,
            "authorAvatarUrl" to story.authorAvatarUrl,
            "avatarStyleId" to story.avatarStyleId,
            "titleHindi" to story.titleHindi.ifBlank { "समाज स्टोरी" },
            "subtitleHindi" to story.subtitleHindi,
            "badgeText" to story.badgeText,
            "mediaUrl" to resolvedMediaUrl,
            "mediaType" to resolvedMediaType,
            "viewsCount" to 1,
            "visualThemeId" to story.visualThemeId,
            "useMaaJasmaPhoto" to story.useMaaJasmaPhoto,
            "mediaFilterId" to story.mediaFilterId,
            "overlayText" to story.overlayText,
            "overlayEmoji" to story.overlayEmoji,
            "overlayTextColorHex" to story.overlayTextColorHex,
            "overlayPosition" to story.overlayPosition,
            "audioTrackName" to story.audioTrackName,
            "audioArtistName" to story.audioArtistName,
            "audioPreviewUrl" to story.audioPreviewUrl,
            "audioArtworkUrl" to story.audioArtworkUrl,
            "createdAt" to FieldValue.serverTimestamp()
        )
        db.collection("stories").document(docId).set(data).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "stories")
        Result.failure(e)
    }

    // =========================================================================
    // NEWS / ANNOUNCEMENTS, EVENTS & CONDOLENCES
    // =========================================================================
    fun observeAnnouncements(): Flow<List<HomeDynamicNoticeBanner>> =
        db.collection("announcements")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    val ts = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    HomeDynamicNoticeBanner(
                        id = doc.id,
                        badgeTypeHindi = doc.str("badgeTypeHindi", "समाज सूचना"),
                        headlineHindi = doc.str("headlineHindi"),
                        messageHindi = doc.str("messageHindi"),
                        themeStyleId = doc.intVal("themeStyleId", 0),
                        isActive = doc.boolVal("isActive", true),
                        isPinnedTop = doc.boolVal("isPinnedTop", false),
                        updatedAtHindi = formatTimestamp(ts)
                    )
                }.sortedByDescending { it.isPinnedTop }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "announcements")
                emit(emptyList())
            }

    suspend fun saveAnnouncement(uid: String, banner: HomeDynamicNoticeBanner): Result<Unit> = try {
        val docId = banner.id.ifBlank { "ann_${System.currentTimeMillis()}" }
        val ref = db.collection("announcements").document(docId)
        val existing = runCatching { ref.get().await() }.getOrNull()
        val createdAtVal: Any = existing?.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()
        ref.set(
            mapOf(
                "ownerUid" to uid,
                "visibility" to "PUBLIC",
                "badgeTypeHindi" to banner.badgeTypeHindi,
                "headlineHindi" to banner.headlineHindi.ifBlank { "समाज सूचना" },
                "messageHindi" to banner.messageHindi.ifBlank { "सूचना विवरण" },
                "themeStyleId" to banner.themeStyleId,
                "isActive" to banner.isActive,
                "isPinnedTop" to banner.isPinnedTop,
                "createdAt" to createdAtVal,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "announcements")
        Result.failure(e)
    }

    suspend fun deleteAnnouncement(id: String): Result<Unit> = try {
        db.collection("announcements").document(id).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.DELETE, "announcements/$id")
        Result.failure(e)
    }

    fun observeEvents(currentUid: String): Flow<List<SamajCalendarEvent>> =
        db.collection("events")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    val rsvps = doc.strList("rsvpUids")
                    SamajCalendarEvent(
                        id = doc.id,
                        titleHindi = doc.str("titleHindi"),
                        categoryBadge = doc.str("categoryBadge", "समाज उत्सव"),
                        dateHindi = doc.str("dateHindi"),
                        timeLabel = doc.str("timeLabel"),
                        venueLocation = doc.str("venueLocation"),
                        organizerCommittee = doc.str("organizerCommittee"),
                        descriptionHindi = doc.str("descriptionHindi"),
                        rsvpCount = doc.intVal("rsvpCount", rsvps.size),
                        isUserRsvped = currentUid in rsvps
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "events")
                emit(emptyList())
            }

    suspend fun createEvent(uid: String, event: SamajCalendarEvent): Result<Unit> = try {
        val docId = event.id.ifBlank { "evt_${System.currentTimeMillis()}" }
        db.collection("events").document(docId).set(
            mapOf(
                "ownerUid" to uid,
                "visibility" to "PUBLIC",
                "titleHindi" to event.titleHindi.ifBlank { "समाज कार्यक्रम" },
                "categoryBadge" to event.categoryBadge,
                "dateHindi" to event.dateHindi.ifBlank { "शीघ्र घोषित" },
                "timeLabel" to event.timeLabel,
                "venueLocation" to event.venueLocation.ifBlank { "समाज भवन" },
                "organizerCommittee" to event.organizerCommittee,
                "descriptionHindi" to event.descriptionHindi,
                "rsvpCount" to 0,
                "rsvpUids" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "events")
        Result.failure(e)
    }

    suspend fun toggleEventRsvp(eventId: String, uid: String, currentlyRsvped: Boolean, currentCount: Int): Result<Unit> = try {
        val newCount = if (currentlyRsvped) (currentCount - 1).coerceAtLeast(0) else currentCount + 1
        val op = if (currentlyRsvped) FieldValue.arrayRemove(uid) else FieldValue.arrayUnion(uid)
        db.collection("events").document(eventId).update(
            mapOf(
                "rsvpCount" to newCount,
                "rsvpUids" to op,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "events/$eventId")
        Result.failure(e)
    }

    fun observeCondolences(currentUid: String): Flow<List<CondolenceNotice>> =
        db.collection("condolences")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    val offered = doc.strList("shraddhanjaliUids")
                    CondolenceNotice(
                        id = doc.id,
                        deceasedFullName = doc.str("deceasedFullName"),
                        ageYears = doc.intVal("ageYears", 0),
                        gotra = doc.str("gotra"),
                        villageOrWard = doc.str("villageOrWard"),
                        district = doc.str("district"),
                        state = doc.str("state"),
                        demiseDateHindi = doc.str("demiseDateHindi"),
                        uthavanaOrPagdiDateHindi = doc.str("uthavanaOrPagdiDateHindi"),
                        prayerVenueHindi = doc.str("prayerVenueHindi"),
                        bereavedFamilyText = doc.str("bereavedFamilyText"),
                        contactPhone = doc.str("contactPhone"),
                        shraddhanjaliCount = doc.intVal("shraddhanjaliCount", offered.size),
                        hasOfferedShraddhanjali = currentUid in offered
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "condolences")
                emit(emptyList())
            }

    suspend fun createCondolence(uid: String, notice: CondolenceNotice): Result<Unit> = try {
        val docId = notice.id.ifBlank { "cond_${System.currentTimeMillis()}" }
        db.collection("condolences").document(docId).set(
            mapOf(
                "ownerUid" to uid,
                "visibility" to "PUBLIC",
                "deceasedFullName" to notice.deceasedFullName.ifBlank { "दिवंगत सदस्य" },
                "ageYears" to notice.ageYears,
                "gotra" to notice.gotra,
                "villageOrWard" to notice.villageOrWard,
                "district" to notice.district.ifBlank { "अज्ञात" },
                "state" to notice.state,
                "demiseDateHindi" to notice.demiseDateHindi,
                "uthavanaOrPagdiDateHindi" to notice.uthavanaOrPagdiDateHindi,
                "prayerVenueHindi" to notice.prayerVenueHindi,
                "bereavedFamilyText" to notice.bereavedFamilyText,
                "contactPhone" to notice.contactPhone,
                "shraddhanjaliCount" to 0,
                "shraddhanjaliUids" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "condolences")
        Result.failure(e)
    }

    suspend fun offerShraddhanjali(noticeId: String, uid: String, currentCount: Int): Result<Unit> = try {
        db.collection("condolences").document(noticeId).update(
            mapOf(
                "shraddhanjaliCount" to (currentCount + 1),
                "shraddhanjaliUids" to FieldValue.arrayUnion(uid),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "condolences/$noticeId")
        Result.failure(e)
    }

    // =========================================================================
    // MATRIMONY, JOBS, BUSINESSES, BLOOD DONORS & SOS
    // =========================================================================
    fun observeMatrimony(): Flow<List<MatrimonyProfile>> =
        db.collection("matrimony")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    MatrimonyProfile(
                        id = doc.id,
                        fullName = doc.str("fullName"),
                        gender = runCatching { MatrimonyGender.valueOf(doc.str("gender", "GROOM")) }.getOrDefault(MatrimonyGender.GROOM),
                        age = doc.intVal("age", 25),
                        heightText = doc.str("heightText"),
                        gotraSelf = doc.str("gotraSelf"),
                        gotraNanihal = doc.str("gotraNanihal"),
                        education = doc.str("education"),
                        occupation = doc.str("occupation"),
                        annualIncomeLabel = doc.str("annualIncomeLabel"),
                        district = doc.str("district"),
                        state = doc.str("state"),
                        manglikStatus = runCatching { ManglikStatus.valueOf(doc.str("manglikStatus", "NON_MANGLIK")) }.getOrDefault(ManglikStatus.NON_MANGLIK),
                        birthTimeAndPlace = doc.str("birthTimeAndPlace"),
                        fatherNameAndOccupation = doc.str("fatherNameAndOccupation"),
                        motherName = doc.str("motherName"),
                        familyBackground = doc.str("familyBackground"),
                        guardianRelation = doc.str("guardianRelation"),
                        guardianPermissionForPhone = doc.boolVal("guardianPermissionForPhone", false),
                        guardianPhoneText = doc.str("guardianPhoneText"),
                        avatarStyleId = doc.intVal("avatarStyleId", 1),
                        isShortlisted = false
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "matrimony")
                emit(emptyList())
            }

    suspend fun createMatrimonyProfile(uid: String, profile: MatrimonyProfile): Result<Unit> = try {
        val docId = profile.id.ifBlank { "mat_${System.currentTimeMillis()}" }
        db.collection("matrimony").document(docId).set(
            mapOf(
                "ownerUid" to uid,
                "visibility" to "PUBLIC",
                "fullName" to profile.fullName,
                "gender" to profile.gender.name,
                "age" to profile.age,
                "heightText" to profile.heightText,
                "gotraSelf" to profile.gotraSelf,
                "gotraNanihal" to profile.gotraNanihal,
                "education" to profile.education,
                "occupation" to profile.occupation,
                "annualIncomeLabel" to profile.annualIncomeLabel,
                "district" to profile.district,
                "state" to profile.state,
                "manglikStatus" to profile.manglikStatus.name,
                "birthTimeAndPlace" to profile.birthTimeAndPlace,
                "fatherNameAndOccupation" to profile.fatherNameAndOccupation,
                "motherName" to profile.motherName,
                "familyBackground" to profile.familyBackground,
                "guardianRelation" to profile.guardianRelation,
                "guardianPermissionForPhone" to profile.guardianPermissionForPhone,
                "guardianPhoneText" to if (profile.guardianPermissionForPhone) profile.guardianPhoneText else "",
                "avatarStyleId" to profile.avatarStyleId,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "matrimony")
        Result.failure(e)
    }

    fun observeJobs(currentUid: String): Flow<List<SamajJobListing>> =
        db.collection("jobs")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    val applicants = doc.strList("applicantUids")
                    val ts = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    SamajJobListing(
                        id = doc.id,
                        titleHindi = doc.str("titleHindi"),
                        companyOrProjectName = doc.str("companyOrProjectName"),
                        location = doc.str("location"),
                        category = runCatching { JobCategory.valueOf(doc.str("category", "CIVIL_ENGINEERING")) }.getOrDefault(JobCategory.CIVIL_ENGINEERING),
                        salaryRange = doc.str("salaryRange"),
                        experienceRequired = doc.str("experienceRequired"),
                        descriptionHindi = doc.str("descriptionHindi"),
                        postedByMemberName = doc.str("postedByMemberName"),
                        postedByDesignation = doc.str("postedByDesignation"),
                        contactPhone = doc.str("contactPhone"),
                        timeAgo = formatTimestamp(ts),
                        isApplied = currentUid in applicants
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "jobs")
                emit(emptyList())
            }

    suspend fun createJob(uid: String, job: SamajJobListing): Result<Unit> = try {
        val docId = job.id.ifBlank { "job_${System.currentTimeMillis()}" }
        db.collection("jobs").document(docId).set(
            mapOf(
                "ownerUid" to uid,
                "visibility" to "PUBLIC",
                "titleHindi" to job.titleHindi,
                "companyOrProjectName" to job.companyOrProjectName,
                "location" to job.location,
                "category" to job.category.name,
                "salaryRange" to job.salaryRange,
                "experienceRequired" to job.experienceRequired,
                "descriptionHindi" to job.descriptionHindi,
                "postedByMemberName" to job.postedByMemberName,
                "postedByDesignation" to job.postedByDesignation,
                "contactPhone" to job.contactPhone,
                "applicantUids" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "jobs")
        Result.failure(e)
    }

    suspend fun applyForJob(jobId: String, uid: String): Result<Unit> = try {
        db.collection("jobs").document(jobId).update(
            mapOf(
                "applicantUids" to FieldValue.arrayUnion(uid),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "jobs/$jobId")
        Result.failure(e)
    }

    fun observeBusinesses(): Flow<List<SamajBusinessListing>> =
        db.collection("businesses")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    SamajBusinessListing(
                        id = doc.id,
                        businessNameHindi = doc.str("businessNameHindi"),
                        categoryLabel = doc.str("categoryLabel"),
                        ownerName = doc.str("ownerName"),
                        gotra = doc.str("gotra"),
                        city = doc.str("city"),
                        state = doc.str("state"),
                        servicesDescription = doc.str("servicesDescription"),
                        contactPhone = doc.str("contactPhone"),
                        whatsappAvailable = doc.boolVal("whatsappAvailable", true),
                        isVerifiedSamajEnterprise = doc.boolVal("isVerifiedSamajEnterprise", true),
                        establishedYear = doc.str("establishedYear", "2026")
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "businesses")
                emit(emptyList())
            }

    suspend fun createBusiness(uid: String, biz: SamajBusinessListing): Result<Unit> = try {
        val docId = biz.id.ifBlank { "biz_${System.currentTimeMillis()}" }
        db.collection("businesses").document(docId).set(
            mapOf(
                "ownerUid" to uid,
                "visibility" to "PUBLIC",
                "businessNameHindi" to biz.businessNameHindi,
                "categoryLabel" to biz.categoryLabel,
                "ownerName" to biz.ownerName,
                "gotra" to biz.gotra,
                "city" to biz.city,
                "state" to biz.state,
                "servicesDescription" to biz.servicesDescription,
                "contactPhone" to biz.contactPhone,
                "whatsappAvailable" to biz.whatsappAvailable,
                "isVerifiedSamajEnterprise" to biz.isVerifiedSamajEnterprise,
                "establishedYear" to biz.establishedYear,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "businesses")
        Result.failure(e)
    }

    fun observeBloodDonors(currentUid: String): Flow<List<BloodDonorRecord>> =
        db.collection("blood_donors")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    val latVal = (doc.get("latitude") as? Number)?.toDouble()
                    val lngVal = (doc.get("longitude") as? Number)?.toDouble()
                    val validCoords = LiveGpsLocationHelper.isValidNonZeroCoord(latVal, lngVal)
                    BloodDonorRecord(
                        id = doc.id,
                        donorName = doc.str("donorName"),
                        bloodGroup = BloodGroup.fromLabel(doc.str("bloodGroup", "O+")),
                        age = doc.intVal("age", 0),
                        state = doc.str("state"),
                        district = doc.str("district"),
                        cityOrVillage = doc.str("cityOrVillage"),
                        isAvailableNow = doc.boolVal("isAvailableNow", true),
                        lastDonatedLabel = doc.str("lastDonatedLabel"),
                        emergencyPhone = doc.str("emergencyPhone"),
                        totalDonationsCount = doc.intVal("totalDonationsCount", 0),
                        isCurrentUser = doc.str("ownerUid") == currentUid,
                        memberId = doc.str("ownerUid"),
                        tehsil = doc.str("tehsil"),
                        allowCall = doc.boolVal("allowCall", true),
                        latitude = if (validCoords) latVal else null,
                        longitude = if (validCoords) lngVal else null,
                        locationUpdatedAtMillis = doc.longVal("locationUpdatedAtMillis", 0L)
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "blood_donors")
                emit(emptyList())
            }

    suspend fun upsertBloodDonor(uid: String, donor: BloodDonorRecord): Result<Unit> = try {
        val ref = db.collection("blood_donors").document(uid)
        val existing = runCatching { ref.get().await() }.getOrNull()
        val createdAtVal: Any = existing?.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()
        val data = mutableMapOf<String, Any>(
            "ownerUid" to uid,
            "visibility" to "PUBLIC",
            "donorName" to donor.donorName,
            "bloodGroup" to donor.bloodGroup.label,
            "age" to donor.age,
            "state" to donor.state,
            "district" to donor.district,
            "cityOrVillage" to donor.cityOrVillage,
            "isAvailableNow" to donor.isAvailableNow,
            "lastDonatedLabel" to donor.lastDonatedLabel,
            "emergencyPhone" to if (donor.allowCall) donor.emergencyPhone else "",
            "totalDonationsCount" to donor.totalDonationsCount,
            "tehsil" to donor.tehsil,
            "allowCall" to donor.allowCall,
            "createdAt" to createdAtVal,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (LiveGpsLocationHelper.isValidNonZeroCoord(donor.latitude, donor.longitude)) {
            data["latitude"] = donor.latitude!!
            data["longitude"] = donor.longitude!!
            data["locationUpdatedAt"] = FieldValue.serverTimestamp()
            data["locationUpdatedAtMillis"] = if (donor.locationUpdatedAtMillis > 0L) {
                donor.locationUpdatedAtMillis
            } else {
                System.currentTimeMillis()
            }
        }
        ref.set(data).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "blood_donors/$uid")
        Result.failure(e)
    }

    fun observeBloodSos(): Flow<List<BloodSosRequest>> =
        db.collection("blood_sos")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    val ts = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    BloodSosRequest(
                        id = doc.id,
                        patientName = doc.str("patientName"),
                        hospitalName = doc.str("hospitalName"),
                        district = doc.str("district"),
                        state = doc.str("state"),
                        requiredBloodGroup = BloodGroup.fromLabel(doc.str("requiredBloodGroup", "O+")),
                        unitsNeeded = doc.intVal("unitsNeeded", 1),
                        urgencyNote = doc.str("urgencyNote"),
                        contactPersonName = doc.str("contactPersonName"),
                        contactPhone = doc.str("contactPhone"),
                        timeAgo = formatTimestamp(ts)
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "blood_sos")
                emit(emptyList())
            }

    suspend fun createBloodSos(uid: String, req: BloodSosRequest): Result<Unit> = try {
        val docId = req.id.ifBlank { "sos_${System.currentTimeMillis()}" }
        db.collection("blood_sos").document(docId).set(
            mapOf(
                "ownerUid" to uid,
                "visibility" to "PUBLIC",
                "patientName" to req.patientName,
                "hospitalName" to req.hospitalName,
                "district" to req.district,
                "state" to req.state,
                "requiredBloodGroup" to req.requiredBloodGroup.label,
                "unitsNeeded" to req.unitsNeeded,
                "urgencyNote" to req.urgencyNote,
                "contactPersonName" to req.contactPersonName,
                "contactPhone" to req.contactPhone,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "blood_sos")
        Result.failure(e)
    }

    // =========================================================================
    // POLLS, DONATIONS, DHARMASHALAS, MENTORS, GUIDANCE & LEGAL ADVISORS
    // =========================================================================
    fun observePolls(currentUid: String): Flow<List<SamajPanchayatPoll>> =
        db.collection("polls")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    val rawOpts = doc.get("options") as? List<*> ?: emptyList<Any>()
                    val options = rawOpts.mapNotNull { o ->
                        val m = o as? Map<*, *> ?: return@mapNotNull null
                        SamajPollOption(
                            optionId = (m["optionId"] as? String) ?: "",
                            optionTextHindi = (m["optionTextHindi"] as? String) ?: "",
                            votesCount = (m["votesCount"] as? Number)?.toInt() ?: 0
                        )
                    }
                    val voters = doc.strList("votedUserIds").toSet()
                    SamajPanchayatPoll(
                        id = doc.id,
                        titleHindi = doc.str("titleHindi"),
                        categoryBadgeHindi = doc.str("categoryBadgeHindi"),
                        proposedByCommitteeHindi = doc.str("proposedByCommitteeHindi"),
                        deadlineLabelHindi = doc.str("deadlineLabelHindi"),
                        descriptionHindi = doc.str("descriptionHindi"),
                        options = options,
                        selectedOptionId = if (currentUid in voters) options.firstOrNull()?.optionId else null,
                        elderConsensusSummaryHindi = doc.str("elderConsensusSummaryHindi"),
                        votedUserIds = voters
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "polls")
                emit(emptyList())
            }

    suspend fun createPoll(uid: String, poll: SamajPanchayatPoll): Result<Unit> = try {
        val docId = poll.id.ifBlank { "poll_${System.currentTimeMillis()}" }
        db.collection("polls").document(docId).set(
            mapOf(
                "ownerUid" to uid,
                "visibility" to "PUBLIC",
                "titleHindi" to poll.titleHindi,
                "categoryBadgeHindi" to poll.categoryBadgeHindi,
                "proposedByCommitteeHindi" to poll.proposedByCommitteeHindi,
                "deadlineLabelHindi" to poll.deadlineLabelHindi,
                "descriptionHindi" to poll.descriptionHindi,
                "options" to poll.options.map {
                    mapOf("optionId" to it.optionId, "optionTextHindi" to it.optionTextHindi, "votesCount" to it.votesCount)
                },
                "elderConsensusSummaryHindi" to poll.elderConsensusSummaryHindi,
                "votedUserIds" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "polls")
        Result.failure(e)
    }

    suspend fun updatePollVote(pollId: String, updatedOptions: List<SamajPollOption>, voterUid: String): Result<Unit> = try {
        db.collection("polls").document(pollId).update(
            mapOf(
                "options" to updatedOptions.map {
                    mapOf("optionId" to it.optionId, "optionTextHindi" to it.optionTextHindi, "votesCount" to it.votesCount)
                },
                "votedUserIds" to FieldValue.arrayUnion(voterUid),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "polls/$pollId")
        Result.failure(e)
    }

    fun observeDonationCauses(): Flow<List<DonationCauseItem>> =
        db.collection("donations")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    DonationCauseItem(
                        id = doc.id,
                        titleHindi = doc.str("titleHindi"),
                        categoryBadgeHindi = doc.str("categoryBadgeHindi"),
                        trustOrTempleNameHindi = doc.str("trustOrTempleNameHindi"),
                        locationHindi = doc.str("locationHindi"),
                        descriptionHindi = doc.str("descriptionHindi"),
                        targetAmountInr = doc.longVal("targetAmountInr", 0L),
                        raisedAmountInr = doc.longVal("raisedAmountInr", 0L),
                        donorsCount = doc.intVal("donorsCount", 0),
                        officialUpiId = doc.str("officialUpiId"),
                        taxExemptionBadge = doc.str("taxExemptionBadge", "80G कर-मुक्त एवं ऑडिटेड कोष")
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "donations")
                emit(emptyList())
            }

    fun observeUserDonationReceipts(uid: String): Flow<List<DigitalDonationReceipt>> =
        db.collection("donation_receipts")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    DigitalDonationReceipt(
                        receiptNumber = doc.str("refId", doc.id),
                        causeId = doc.str("causeId"),
                        causeTitleHindi = doc.str("causeTitleHindi"),
                        trustNameHindi = doc.str("trustNameHindi"),
                        donorNameHindi = doc.str("donorNameHindi"),
                        donorGotraHindi = doc.str("donorGotraHindi"),
                        donorLocationHindi = doc.str("donorLocationHindi"),
                        amountInr = doc.intVal("amountInr", 0),
                        paymentMethodLabel = doc.str("paymentMethodLabel"),
                        transactionRefId = doc.str("transactionRefId"),
                        dateTimeHindi = doc.str("dateTimeHindi"),
                        sankalpNoteHindi = doc.str("sankalpNoteHindi")
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "donation_receipts")
                emit(emptyList())
            }

    suspend fun recordDonation(uid: String, causeId: String, amountInr: Int, receipt: DigitalDonationReceipt): Result<Unit> = try {
        val docId = receipt.receiptNumber.replace(Regex("[^a-zA-Z0-9_.-]"), "_")
        db.collection("donation_receipts").document(docId).set(
            mapOf(
                "userId" to uid,
                "refId" to receipt.receiptNumber,
                "causeId" to causeId,
                "causeTitleHindi" to receipt.causeTitleHindi,
                "trustNameHindi" to receipt.trustNameHindi,
                "donorNameHindi" to receipt.donorNameHindi,
                "donorGotraHindi" to receipt.donorGotraHindi,
                "donorLocationHindi" to receipt.donorLocationHindi,
                "amountInr" to amountInr,
                "paymentMethodLabel" to receipt.paymentMethodLabel,
                "transactionRefId" to receipt.transactionRefId,
                "dateTimeHindi" to receipt.dateTimeHindi,
                "sankalpNoteHindi" to receipt.sankalpNoteHindi,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()

        // Increment cause total if cause doc exists
        val causeRef = db.collection("donations").document(causeId)
        val snap = runCatching { causeRef.get().await() }.getOrNull()
        if (snap != null && snap.exists()) {
            causeRef.update(
                mapOf(
                    "raisedAmountInr" to (snap.longVal("raisedAmountInr", 0L) + amountInr.toLong()),
                    "donorsCount" to (snap.intVal("donorsCount", 0) + 1),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "donation_receipts")
        Result.failure(e)
    }

    fun observeDharmashalas(): Flow<List<DharmashalaStayListing>> =
        db.collection("dharmashalas")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    DharmashalaStayListing(
                        id = doc.id,
                        nameHindi = doc.str("nameHindi"),
                        category = runCatching { StayFacilityCategory.valueOf(doc.str("category", "DHARMASHALA")) }.getOrDefault(StayFacilityCategory.DHARMASHALA),
                        cityHindi = doc.str("cityHindi"),
                        stateHindi = doc.str("stateHindi"),
                        landmarkAddressHindi = doc.str("landmarkAddressHindi"),
                        amenitiesHindi = doc.strList("amenitiesHindi"),
                        nominalTariffHindi = doc.str("nominalTariffHindi"),
                        tariffPerUnitInr = doc.intVal("tariffPerUnitInr", 0),
                        availableRoomsOrBeds = doc.intVal("availableRoomsOrBeds", 0),
                        wardenOrManagerHindi = doc.str("wardenOrManagerHindi"),
                        contactPhone = doc.str("contactPhone"),
                        specialRuleHindi = doc.str("specialRuleHindi"),
                        isVerifiedSamajTrust = doc.boolVal("isVerifiedSamajTrust", true)
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "dharmashalas")
                emit(emptyList())
            }

    fun observeUserDharmashalaBookings(uid: String): Flow<List<DharmashalaBookingRecord>> =
        db.collection("dharmashala_bookings")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    DharmashalaBookingRecord(
                        bookingRefId = doc.str("refId", doc.id),
                        facilityId = doc.str("facilityId"),
                        facilityNameHindi = doc.str("facilityNameHindi"),
                        cityStateHindi = doc.str("cityStateHindi"),
                        guestNameHindi = doc.str("guestNameHindi"),
                        checkInDateHindi = doc.str("checkInDateHindi"),
                        checkOutDateHindi = doc.str("checkOutDateHindi"),
                        guestsOrBedsCount = doc.intVal("guestsOrBedsCount", 1),
                        purposeHindi = doc.str("purposeHindi"),
                        totalEstimatedFeeLabel = doc.str("totalEstimatedFeeLabel"),
                        statusBadgeHindi = doc.str("statusBadgeHindi", "बुकिंग कन्फर्म ✓"),
                        roomType = doc.str("roomType")
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "dharmashala_bookings")
                emit(emptyList())
            }

    suspend fun createDharmashalaBooking(uid: String, booking: DharmashalaBookingRecord): Result<Unit> = try {
        val docId = booking.bookingRefId.replace(Regex("[^a-zA-Z0-9_.-]"), "_")
        db.collection("dharmashala_bookings").document(docId).set(
            mapOf(
                "userId" to uid,
                "refId" to booking.bookingRefId,
                "facilityId" to booking.facilityId,
                "facilityNameHindi" to booking.facilityNameHindi,
                "cityStateHindi" to booking.cityStateHindi,
                "guestNameHindi" to booking.guestNameHindi,
                "checkInDateHindi" to booking.checkInDateHindi,
                "checkOutDateHindi" to booking.checkOutDateHindi,
                "guestsOrBedsCount" to booking.guestsOrBedsCount,
                "purposeHindi" to booking.purposeHindi,
                "totalEstimatedFeeLabel" to booking.totalEstimatedFeeLabel,
                "statusBadgeHindi" to booking.statusBadgeHindi,
                "roomType" to booking.roomType,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "dharmashala_bookings")
        Result.failure(e)
    }

    fun observeMentors(): Flow<List<SamajMentorProfile>> =
        db.collection("mentors")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    SamajMentorProfile(
                        id = doc.id,
                        fullName = doc.str("fullName"),
                        serviceCadreBadge = doc.str("serviceCadreBadge"),
                        currentDesignation = doc.str("currentDesignation"),
                        postingLocation = doc.str("postingLocation"),
                        hometownDistrict = doc.str("hometownDistrict"),
                        educationBackground = doc.str("educationBackground"),
                        guidanceSpecialties = doc.strList("guidanceSpecialties"),
                        bioMessageHindi = doc.str("bioMessageHindi"),
                        studentsGuidedCount = doc.intVal("studentsGuidedCount", 0),
                        avatarStyleId = doc.intVal("avatarStyleId", 3)
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "mentors")
                emit(emptyList())
            }

    fun observeGuidanceResources(): Flow<List<GuidanceResourceItem>> =
        db.collection("guidance")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    GuidanceResourceItem(
                        id = doc.id,
                        titleHindi = doc.str("titleHindi"),
                        categoryBadge = doc.str("categoryBadge"),
                        authorMentorName = doc.str("authorMentorName"),
                        summaryPointsHindi = doc.str("summaryPointsHindi"),
                        targetExamLabel = doc.str("targetExamLabel")
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "guidance")
                emit(emptyList())
            }

    fun observeLegalAdvisors(): Flow<List<LegalAidAdvisorProfile>> =
        db.collection("legal_advisors")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    LegalAidAdvisorProfile(
                        id = doc.id,
                        fullNameHindi = doc.str("fullNameHindi"),
                        designationBadgeHindi = doc.str("designationBadgeHindi"),
                        category = runCatching { LegalAidCategory.valueOf(doc.str("category", "PROPERTY_LAND")) }.getOrDefault(LegalAidCategory.PROPERTY_LAND),
                        courtOrDepartmentHindi = doc.str("courtOrDepartmentHindi"),
                        cityStateHindi = doc.str("cityStateHindi"),
                        experienceYears = doc.intVal("experienceYears", 0),
                        expertiseTopicsHindi = doc.strList("expertiseTopicsHindi"),
                        freeConsultationWindowHindi = doc.str("freeConsultationWindowHindi"),
                        helplinePhone = doc.str("helplinePhone"),
                        familiesHelpedCount = doc.intVal("familiesHelpedCount", 0),
                        avatarStyleId = doc.intVal("avatarStyleId", 1)
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "legal_advisors")
                emit(emptyList())
            }

    // =========================================================================
    // SECURE CHAT ROOMS & MESSAGES
    // =========================================================================
    fun observeChatRooms(uid: String): Flow<List<ChatRoom>> {
        val groupRoomsFlow = db.collection("chat_rooms")
            .whereEqualTo("isGroup", true)
            .snapshots()
            .map { snap -> snap.documents.map { it.toChatRoom() } }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "chat_rooms")
                emit(emptyList())
            }

        val dmRoomsFlow = db.collection("chat_rooms")
            .whereArrayContains("participantUids", uid)
            .snapshots()
            .map { snap -> snap.documents.map { it.toChatRoom() } }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "chat_rooms")
                emit(emptyList())
            }

        return combine(groupRoomsFlow, dmRoomsFlow) { groups, dms ->
            (dms + groups).distinctBy { it.chatId }
        }
    }

    private fun DocumentSnapshot.toChatRoom(): ChatRoom {
        val isGrp = boolVal("isGroup", false)
        val participants = strList("participantUids")
        val lastAtMillis = longVal("lastMessageAtMillis", 0L)
        val updatedAtTs = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val resolvedTimeLabel = if (lastAtMillis > 0L || updatedAtTs != null) {
            formatChatTimeLabel(updatedAtTs, lastAtMillis)
        } else {
            ""
        }
        return ChatRoom(
            chatId = str("chatId", id),
            type = if (isGrp) ChatRoomType.REGIONAL_GROUP else ChatRoomType.DIRECT_MESSAGE,
            title = str("title", "चैट"),
            subtitle = str("subtitle"),
            regionBadge = str("regionBadge"),
            peerMember = null,
            memberCount = participants.size.coerceAtLeast(intVal("memberCount", if (isGrp) 1 else 2)),
            isJoined = true,
            messages = emptyList(),
            groupScope = str("groupScope"),
            stateName = str("stateName"),
            districtName = str("districtName"),
            createdByAdminName = str("createdByAdminName"),
            participantUids = participants,
            lastMessageId = str("lastMessageId"),
            lastMessageText = str("lastMessageText"),
            lastMessageSenderId = str("lastMessageSenderId"),
            lastMessageSenderName = str("lastMessageSenderName"),
            lastMessageAtMillis = lastAtMillis,
            lastMessageTimeLabel = resolvedTimeLabel
        )
    }

    suspend fun createRegionalGroup(
        adminUid: String,
        adminName: String,
        scopeType: String, // "STATE" or "DISTRICT"
        stateName: String,
        districtName: String,
        customTitle: String,
        subtitle: String
    ): Result<String> = try {
        val cleanScope = scopeType.trim().uppercase().let { if (it == "STATE") "STATE" else "DISTRICT" }
        val cleanState = stateName.trim()
        val cleanDistrict = if (cleanScope == "DISTRICT") districtName.trim() else ""
        val slugSource = if (cleanScope == "STATE") cleanState else "${cleanState}_${cleanDistrict}"
        val slug = slugSource
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "reg_${Math.abs(slugSource.hashCode())}" }
        val roomId = "grp_${cleanScope.lowercase()}_${slug.take(48)}_${System.currentTimeMillis().toString().takeLast(4)}"
        val resolvedTitle = customTitle.trim().ifBlank {
            if (cleanScope == "STATE") "🏛️ $cleanState प्रदेश ओड राजपूत समाज ग्रुप"
            else "📍 $cleanDistrict ज़िला ओड राजपूत समाज ग्रुप"
        }
        val resolvedSubtitle = subtitle.trim().ifBlank {
            if (cleanScope == "STATE") "$cleanState राज्य के सभी समाज सदस्यों का आधिकारिक ग्रुप"
            else "$cleanDistrict ($cleanState) के सभी समाज सदस्यों का आधिकारिक ग्रुप"
        }
        val badge = if (cleanScope == "STATE") "🏛️ प्रदेश ग्रुप • $cleanState" else "📍 ज़िला ग्रुप • $cleanDistrict"

        db.collection("chat_rooms").document(roomId).set(
            mapOf(
                "chatId" to roomId,
                "type" to ChatRoomType.REGIONAL_GROUP.name,
                "title" to resolvedTitle,
                "subtitle" to resolvedSubtitle,
                "regionBadge" to badge,
                "isGroup" to true,
                "groupScope" to cleanScope,
                "stateName" to cleanState,
                "districtName" to cleanDistrict,
                "createdByAdminUid" to adminUid,
                "createdByAdminName" to adminName.ifBlank { "समाज एडमिन" },
                "memberCount" to 1,
                "participantUids" to listOf(adminUid),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(roomId)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "chat_rooms")
        Result.failure(e)
    }

    suspend fun deleteRegionalGroup(roomId: String): Result<Unit> = try {
        db.collection("chat_rooms").document(roomId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.DELETE, "chat_rooms/$roomId")
        Result.failure(e)
    }

    private fun normalizeRegionToken(raw: String): String {
        return raw.trim()
            .lowercase()
            .replace("(", " ")
            .replace(")", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun regionsMatch(userRegion: String, groupRegion: String): Boolean {
        val u = normalizeRegionToken(userRegion)
        val g = normalizeRegionToken(groupRegion)
        if (u.isBlank() || g.isBlank()) return false
        if (u == g || u.contains(g) || g.contains(u)) return true
        val uTokens = u.split(" ").filter { it.length >= 2 }
        val gTokens = g.split(" ").filter { it.length >= 2 }
        return uTokens.any { ut -> gTokens.any { gt -> ut == gt } }
    }

    /**
     * Automatically joins the member into their matching State and District groups in Firestore
     * based on the State and District saved in their Profile/Bio-Data.
     * If official regional rooms do not yet exist for that State/District, creates deterministic official rooms in Firestore.
     */
    suspend fun ensureAutoJoinStateAndDistrictGroups(
        uid: String,
        userState: String,
        userDistrict: String,
        existingGroupRooms: List<ChatRoom>
    ): Result<Unit> {
        val cleanState = canonicalizeStateName(userState)
        val cleanDistrict = canonicalizeDistrictName(userDistrict)
        if (uid.isBlank() || (cleanState.isBlank() && cleanDistrict.isBlank())) {
            return Result.success(Unit)
        }

        return try {
            // 1. Auto-join all existing matching STATE and DISTRICT groups
            var hasMatchingStateGroup = false
            var hasMatchingDistrictGroup = false

            for (room in existingGroupRooms) {
                if (room.type != ChatRoomType.REGIONAL_GROUP) continue
                val roomCanonicalState = canonicalizeStateName(room.stateName.ifBlank { room.title })
                val roomCanonicalDist = canonicalizeDistrictName(room.districtName)

                val isStateMatch = cleanState.isNotBlank() &&
                    room.groupScope.equals("STATE", ignoreCase = true) &&
                    (roomCanonicalState == cleanState || regionsMatch(cleanState, room.stateName) || regionsMatch(cleanState, room.title))
                val isDistrictMatch = cleanDistrict.isNotBlank() &&
                    room.groupScope.equals("DISTRICT", ignoreCase = true) &&
                    (roomCanonicalDist == cleanDistrict || regionsMatch(cleanDistrict, room.districtName) || regionsMatch(cleanDistrict, room.title))


                if (isStateMatch) hasMatchingStateGroup = true
                if (isDistrictMatch) hasMatchingDistrictGroup = true

                if ((isStateMatch || isDistrictMatch) && uid !in room.participantUids) {
                    runCatching {
                        db.collection("chat_rooms").document(room.chatId).update(
                            mapOf(
                                "participantUids" to FieldValue.arrayUnion(uid),
                                "memberCount" to (room.participantUids.size + 1),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            }

            // 2. Ensure deterministic official State group exists if member has a saved State
            if (cleanState.isNotBlank() && !hasMatchingStateGroup) {
                val stateHash = Math.abs(normalizeRegionToken(cleanState).hashCode())
                val stateRoomId = "grp_state_official_$stateHash"
                val docRef = db.collection("chat_rooms").document(stateRoomId)
                val snap = runCatching { docRef.get().await() }.getOrNull()
                if (snap == null || !snap.exists()) {
                    docRef.set(
                        mapOf(
                            "chatId" to stateRoomId,
                            "type" to ChatRoomType.REGIONAL_GROUP.name,
                            "title" to "🏛️ $cleanState प्रदेश समाज ग्रुप",
                            "subtitle" to "$cleanState राज्य के सभी ओड राजपूत समाज सदस्यों का ऑटो-जॉइन ग्रुप",
                            "regionBadge" to "🏛️ प्रदेश ग्रुप • $cleanState",
                            "isGroup" to true,
                            "groupScope" to "STATE",
                            "stateName" to cleanState,
                            "districtName" to "",
                            "createdByAdminName" to "प्रदेश एडमिन इकाई",
                            "memberCount" to 1,
                            "participantUids" to listOf(uid),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    val existingParticipants = snap.strList("participantUids")
                    if (uid !in existingParticipants) {
                        docRef.update(
                            mapOf(
                                "participantUids" to FieldValue.arrayUnion(uid),
                                "memberCount" to (existingParticipants.size + 1),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            }

            // 3. Ensure deterministic official District group exists if member has a saved District
            if (cleanDistrict.isNotBlank() && !hasMatchingDistrictGroup) {
                val distHash = Math.abs(normalizeRegionToken("${cleanState}_$cleanDistrict").hashCode())
                val distRoomId = "grp_district_official_$distHash"
                val docRef = db.collection("chat_rooms").document(distRoomId)
                val snap = runCatching { docRef.get().await() }.getOrNull()
                if (snap == null || !snap.exists()) {
                    docRef.set(
                        mapOf(
                            "chatId" to distRoomId,
                            "type" to ChatRoomType.REGIONAL_GROUP.name,
                            "title" to "📍 $cleanDistrict ज़िला समाज ग्रुप",
                            "subtitle" to "$cleanDistrict${if (cleanState.isNotBlank()) " ($cleanState)" else ""} के सभी सदस्यों का ऑटो-जॉइन ग्रुप",
                            "regionBadge" to "📍 ज़िला ग्रुप • $cleanDistrict",
                            "isGroup" to true,
                            "groupScope" to "DISTRICT",
                            "stateName" to cleanState,
                            "districtName" to cleanDistrict,
                            "createdByAdminName" to "ज़िला एडमिन इकाई",
                            "memberCount" to 1,
                            "participantUids" to listOf(uid),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    val existingParticipants = snap.strList("participantUids")
                    if (uid !in existingParticipants) {
                        docRef.update(
                            mapOf(
                                "participantUids" to FieldValue.arrayUnion(uid),
                                "memberCount" to (existingParticipants.size + 1),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "chat_rooms")
            Result.failure(e)
        }
    }

    fun observeChatMessages(roomId: String): Flow<List<ChatMessage>> =
        db.collection("chat_rooms").document(roomId).collection("messages")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    val ts = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    val millis = ts?.toDate()?.time ?: doc.longVal("createdAtMillis", 0L)
                    val mediaUrl = doc.str("mediaUrl")
                    val inferredMediaType = when {
                        doc.str("mediaType").isNotBlank() -> ChatMediaType.fromStoredValue(doc.str("mediaType"))
                        mediaUrl.isNotBlank() -> ChatMediaType.IMAGE
                        else -> ChatMediaType.TEXT
                    }
                    val senderId = doc.str("senderId")
                    val seenByUids = doc.strList("seenByUids")
                    val isReadStored = doc.boolVal("isRead", false)
                    val resolvedIsRead = isReadStored || seenByUids.any { it.isNotBlank() && it != senderId }
                    ChatMessage(
                        id = doc.id,
                        senderId = senderId,
                        senderName = doc.str("senderName", "समाज सदस्य").ifBlank { "समाज सदस्य" },
                        text = doc.str("text"),
                        timeLabel = formatChatTimeLabel(ts, millis),
                        isRead = resolvedIsRead,
                        mediaUrl = mediaUrl,
                        mediaType = inferredMediaType,
                        createdAtMillis = millis,
                        seenByUids = seenByUids
                    )
                }.sortedWith(compareBy<ChatMessage> { it.createdAtMillis }.thenBy { it.id })
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "chat_rooms/$roomId/messages")
                emit(emptyList())
            }

    suspend fun ensureDirectChatRoom(currentUid: String, peer: SamajMember): Result<String> = try {
        val sortedIds = listOf(currentUid, peer.uid).sorted()
        val roomId = "dm_${sortedIds[0]}_${sortedIds[1]}".replace(Regex("[^a-zA-Z0-9_.-]"), "_")
        val roomRef = db.collection("chat_rooms").document(roomId)
        val snap = runCatching { roomRef.get().await() }.getOrNull()
        if (snap == null || !snap.exists()) {
            roomRef.set(
                mapOf(
                    "chatId" to roomId,
                    "type" to ChatRoomType.DIRECT_MESSAGE.name,
                    "title" to peer.fullName,
                    "subtitle" to "${peer.designation} • ${peer.district}".trim(' ', '•'),
                    "regionBadge" to peer.district.ifBlank { peer.state },
                    "isGroup" to false,
                    "memberCount" to 2,
                    "participantUids" to sortedIds,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        Result.success(roomId)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "chat_rooms")
        Result.failure(e)
    }

    suspend fun sendChatMessage(
        roomId: String,
        senderUid: String,
        senderName: String,
        text: String,
        mediaUrl: String = "",
        mediaType: ChatMediaType = ChatMediaType.TEXT
    ): Result<Unit> = try {
        val nowMillis = System.currentTimeMillis()
        val msgId = "msg_$nowMillis"
        val embeddedImage = com.example.ui.components.MediaTextSanitizer.extractEmbeddedImageDataUri(text)
        val cleanText = com.example.ui.components.MediaTextSanitizer.sanitizeHumanText(text)
        val cleanMediaUrl = mediaUrl.trim().ifBlank { embeddedImage.orEmpty() }
        val cleanSenderName = senderName.trim().ifBlank { "समाज सदस्य" }
        val resolvedType = if (cleanMediaUrl.isNotBlank() && mediaType == ChatMediaType.TEXT) {
            ChatMediaType.IMAGE
        } else {
            mediaType
        }
        val payload = mapOf(
            "senderId" to senderUid,
            "senderName" to cleanSenderName,
            "text" to cleanText,
            "mediaUrl" to cleanMediaUrl,
            "mediaType" to resolvedType.name,
            "seenByUids" to listOf(senderUid),
            "isRead" to false,
            "createdAtMillis" to nowMillis,
            "createdAt" to FieldValue.serverTimestamp()
        )
        db.collection("chat_rooms").document(roomId).collection("messages").document(msgId).set(payload).await()
        val previewText = com.example.ui.components.MediaTextSanitizer.safeChatPreviewBody(
            rawText = cleanText,
            mediaType = resolvedType
        )
        // Update parent room metadata so all participants receive real-time preview & push notifications
        runCatching {
            db.collection("chat_rooms").document(roomId).update(
                mapOf(
                    "lastMessageId" to msgId,
                    "lastMessageText" to previewText.take(240),
                    "lastMessageSenderId" to senderUid,
                    "lastMessageSenderName" to cleanSenderName,
                    "lastMessageAtMillis" to nowMillis,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "chat_rooms/$roomId/messages")
        Result.failure(e)
    }

    suspend fun markChatMessagesAsSeen(
        roomId: String,
        viewerUid: String,
        messageIds: List<String>
    ): Result<Unit> = try {
        val cleanIds = messageIds.filter { it.isNotBlank() }.distinct()
        if (roomId.isBlank() || viewerUid.isBlank() || cleanIds.isEmpty()) {
            Result.success(Unit)
        } else {
            val msgsCollection = db.collection("chat_rooms").document(roomId).collection("messages")
            val nowMillis = System.currentTimeMillis()
            for (chunk in cleanIds.chunked(350)) {
                val batch = db.batch()
                for (msgId in chunk) {
                    batch.update(
                        msgsCollection.document(msgId),
                        mapOf(
                            "seenByUids" to FieldValue.arrayUnion(viewerUid),
                            "isRead" to true,
                            "seenAtMillis" to nowMillis
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(Unit)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w("FirebaseSamajRepo", "markChatMessagesAsSeen skipped: ${e.message}")
        Result.failure(e)
    }

    // =========================================================================
    // ADMIN CONFIG & ENTERPRISE COLLECTIONS
    // =========================================================================
    fun observeMaintenanceConfig(): Flow<AppMaintenanceConfig> =
        db.collection("admin_config").document("maintenance").snapshots()
            .map { doc ->
                if (!doc.exists()) AppMaintenanceConfig()
                else AppMaintenanceConfig(
                    isMaintenanceModeEnabled = doc.boolVal("isMaintenanceModeEnabled", false),
                    maintenanceNoticeHindi = doc.str("maintenanceNoticeHindi", AppMaintenanceConfig().maintenanceNoticeHindi),
                    scheduledResumeTime = doc.str("scheduledResumeTime", ""),
                    emergencyContactPhone = doc.str("emergencyContactPhone", ""),
                    lastToggledByAdmin = doc.str("lastToggledByAdmin", "मुख्य प्रशासक")
                )
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.GET, "admin_config/maintenance")
                emit(AppMaintenanceConfig())
            }

    suspend fun saveMaintenanceConfig(config: AppMaintenanceConfig): Result<Unit> = try {
        db.collection("admin_config").document("maintenance").set(
            mapOf(
                "isMaintenanceModeEnabled" to config.isMaintenanceModeEnabled,
                "maintenanceNoticeHindi" to config.maintenanceNoticeHindi,
                "scheduledResumeTime" to config.scheduledResumeTime,
                "emergencyContactPhone" to config.emergencyContactPhone,
                "lastToggledByAdmin" to config.lastToggledByAdmin,
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "admin_config/maintenance")
        Result.failure(e)
    }

    fun observePopupBannerConfig(): Flow<AppOpenPopupBannerConfig> =
        db.collection("admin_config").document("popup_banner").snapshots()
            .map { doc ->
                if (!doc.exists()) {
                    AppOpenPopupBannerConfig(
                        isEnabled = false,
                        imageUrl = "",
                        bannerMediaUrl = "",
                        bannerMediaType = "image",
                        titleHindi = "",
                        descriptionHindi = "",
                        actionButtonTextHindi = "",
                        destinationUrl = "",
                        actionUrlOrTarget = ""
                    )
                } else {
                    val mediaUrl = doc.str("bannerMediaUrl").ifBlank { doc.str("imageUrl") }
                    val mediaType = doc.str("bannerMediaType", "image")
                        .ifBlank { "image" }
                        .lowercase(Locale.ROOT)
                    AppOpenPopupBannerConfig(
                        isEnabled = doc.boolVal("isEnabled", false),
                        imageUrl = doc.str("imageUrl").ifBlank {
                            if (mediaType == "video") "" else mediaUrl
                        },
                        bannerMediaUrl = mediaUrl,
                        bannerMediaType = mediaType,
                        titleHindi = doc.str("titleHindi"),
                        descriptionHindi = doc.str("descriptionHindi"),
                        actionButtonTextHindi = doc.str("actionButtonTextHindi"),
                        destinationUrl = doc.str("destinationUrl"),
                        actionUrlOrTarget = doc.str("actionUrlOrTarget"),
                        lastUpdatedByAdmin = doc.str("lastUpdatedByAdmin", "मुख्य प्रशासक")
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.GET, "admin_config/popup_banner")
                emit(
                    AppOpenPopupBannerConfig(
                        isEnabled = false,
                        imageUrl = "",
                        bannerMediaUrl = "",
                        bannerMediaType = "image",
                        titleHindi = "",
                        descriptionHindi = "",
                        actionButtonTextHindi = "",
                        destinationUrl = "",
                        actionUrlOrTarget = ""
                    )
                )
            }

    suspend fun savePopupBannerConfig(config: AppOpenPopupBannerConfig): Result<Unit> = try {
        val isVideo = config.isVideoBanner
        val effectiveMediaUrl = config.effectiveMediaUrl
        val mediaType = if (isVideo) "video" else "image"
        db.collection("admin_config").document("popup_banner").set(
            mapOf(
                "isEnabled" to config.isEnabled,
                "imageUrl" to if (isVideo) "" else effectiveMediaUrl,
                "bannerMediaUrl" to effectiveMediaUrl,
                "bannerMediaType" to mediaType,
                "titleHindi" to config.titleHindi,
                "descriptionHindi" to config.descriptionHindi,
                "actionButtonTextHindi" to config.actionButtonTextHindi,
                "destinationUrl" to config.destinationUrl,
                "actionUrlOrTarget" to config.actionUrlOrTarget,
                "lastUpdatedByAdmin" to config.lastUpdatedByAdmin,
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "admin_config/popup_banner")
        Result.failure(e)
    }

    fun observeTrustBankConfig(): Flow<TrustBankAccountConfig> =
        db.collection("admin_config").document("trust_bank").snapshots()
            .map { doc ->
                if (!doc.exists()) TrustBankAccountConfig(
                    trustNameHindi = "",
                    bankName = "",
                    accountHolderName = "",
                    accountNumber = "",
                    ifscCode = "",
                    officialUpiId = "",
                    qrCodeTitleLabel = ""
                )
                else TrustBankAccountConfig(
                    trustNameHindi = doc.str("trustNameHindi"),
                    bankName = doc.str("bankName"),
                    accountHolderName = doc.str("accountHolderName"),
                    accountNumber = doc.str("accountNumber"),
                    ifscCode = doc.str("ifscCode"),
                    officialUpiId = doc.str("officialUpiId"),
                    qrCodeTitleLabel = doc.str("qrCodeTitleLabel"),
                    qrCodeThemeStyle = doc.intVal("qrCodeThemeStyle", 0),
                    customQrImageUri = doc.str("customQrImageUri").takeIf { it.isNotBlank() },
                    lastUpdatedByAdmin = doc.str("lastUpdatedByAdmin", "मुख्य प्रशासक")
                )
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.GET, "admin_config/trust_bank")
                emit(TrustBankAccountConfig(trustNameHindi = "", bankName = "", accountHolderName = "", accountNumber = "", ifscCode = "", officialUpiId = "", qrCodeTitleLabel = ""))
            }

    suspend fun saveTrustBankConfig(config: TrustBankAccountConfig): Result<Unit> = try {
        db.collection("admin_config").document("trust_bank").set(
            mapOf(
                "trustNameHindi" to config.trustNameHindi,
                "bankName" to config.bankName,
                "accountHolderName" to config.accountHolderName,
                "accountNumber" to config.accountNumber,
                "ifscCode" to config.ifscCode,
                "officialUpiId" to config.officialUpiId,
                "qrCodeTitleLabel" to config.qrCodeTitleLabel,
                "qrCodeThemeStyle" to config.qrCodeThemeStyle,
                "customQrImageUri" to (config.customQrImageUri ?: ""),
                "lastUpdatedByAdmin" to config.lastUpdatedByAdmin,
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "admin_config/trust_bank")
        Result.failure(e)
    }

    fun observeVersionControlConfig(): Flow<AppVersionControlConfig> =
        db.collection("admin_config").document("version_control").snapshots()
            .map { doc ->
                if (!doc.exists()) AppVersionControlConfig(
                    currentClientVersionCode = com.example.BuildConfig.VERSION_CODE,
                    minimumSupportedVersionCode = 1,
                    latestPlayStoreVersionName = com.example.BuildConfig.VERSION_NAME,
                    isForceUpdateActive = false
                )
                else AppVersionControlConfig(
                    currentClientVersionCode = com.example.BuildConfig.VERSION_CODE,
                    minimumSupportedVersionCode = doc.intVal("minimumSupportedVersionCode", 1),
                    latestPlayStoreVersionName = doc.str("latestPlayStoreVersionName", com.example.BuildConfig.VERSION_NAME),
                    releaseNotesHindi = doc.str("releaseNotesHindi"),
                    isForceUpdateActive = doc.boolVal("isForceUpdateActive", false),
                    playStoreUrl = doc.str("playStoreUrl", AppVersionControlConfig().playStoreUrl)
                )
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.GET, "admin_config/version_control")
                emit(
                    AppVersionControlConfig(
                        currentClientVersionCode = com.example.BuildConfig.VERSION_CODE,
                        minimumSupportedVersionCode = 1,
                        latestPlayStoreVersionName = com.example.BuildConfig.VERSION_NAME,
                        isForceUpdateActive = false
                    )
                )
            }

    suspend fun saveVersionControlConfig(config: AppVersionControlConfig): Result<Unit> = try {
        db.collection("admin_config").document("version_control").set(
            mapOf(
                "minimumSupportedVersionCode" to config.minimumSupportedVersionCode,
                "latestPlayStoreVersionName" to config.latestPlayStoreVersionName,
                "releaseNotesHindi" to config.releaseNotesHindi,
                "isForceUpdateActive" to config.isForceUpdateActive,
                "playStoreUrl" to config.playStoreUrl,
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "admin_config/version_control")
        Result.failure(e)
    }

    fun observeExpenses(): Flow<List<CommunityExpenseRecord>> =
        db.collection("expenses")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    CommunityExpenseRecord(
                        id = doc.id,
                        causeTitleHindi = doc.str("causeTitleHindi"),
                        categoryHindi = doc.str("categoryHindi"),
                        vendorOrBeneficiaryHindi = doc.str("vendorOrBeneficiaryHindi"),
                        amountInr = doc.longVal("amountInr", 0L),
                        expenseDateHindi = doc.str("expenseDateHindi"),
                        voucherNumber = doc.str("voucherNumber"),
                        receiptNoteHindi = doc.str("receiptNoteHindi"),
                        approvedByAdminPhone = doc.str("approvedByAdminPhone", "मुख्य प्रशासक")
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "expenses")
                emit(emptyList())
            }

    suspend fun saveExpense(uid: String, record: CommunityExpenseRecord): Result<Unit> = try {
        val docId = record.id.ifBlank { "exp_${System.currentTimeMillis()}" }
        db.collection("expenses").document(docId).set(
            mapOf(
                "ownerUid" to uid,
                "visibility" to "PUBLIC",
                "causeTitleHindi" to record.causeTitleHindi,
                "categoryHindi" to record.categoryHindi,
                "vendorOrBeneficiaryHindi" to record.vendorOrBeneficiaryHindi,
                "amountInr" to record.amountInr,
                "expenseDateHindi" to record.expenseDateHindi,
                "voucherNumber" to record.voucherNumber,
                "receiptNoteHindi" to record.receiptNoteHindi,
                "approvedByAdminPhone" to record.approvedByAdminPhone,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "expenses")
        Result.failure(e)
    }

    fun observeBroadcasts(): Flow<List<CommunityBroadcastRecord>> =
        db.collection("broadcasts")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    val ts = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    CommunityBroadcastRecord(
                        id = doc.id,
                        headlineHindi = doc.str("headlineHindi"),
                        messageHindi = doc.str("messageHindi"),
                        targetScope = runCatching { BroadcastTargetScope.valueOf(doc.str("targetScope", "ALL_INDIA")) }.getOrDefault(BroadcastTargetScope.ALL_INDIA),
                        targetStateHindi = doc.str("targetStateHindi"),
                        targetDistrictHindi = doc.str("targetDistrictHindi"),
                        priorityLabelHindi = doc.str("priorityLabelHindi"),
                        estimatedRecipientsCount = doc.intVal("estimatedRecipientsCount", 0),
                        sentTimestampHindi = formatTimestamp(ts)
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "broadcasts")
                emit(emptyList())
            }

    suspend fun saveBroadcast(uid: String, record: CommunityBroadcastRecord): Result<Unit> = try {
        val docId = record.id.ifBlank { "bcast_${System.currentTimeMillis()}" }
        db.collection("broadcasts").document(docId).set(
            mapOf(
                "ownerUid" to uid,
                "visibility" to "PUBLIC",
                "headlineHindi" to record.headlineHindi,
                "messageHindi" to record.messageHindi,
                "targetScope" to record.targetScope.name,
                "targetStateHindi" to record.targetStateHindi,
                "targetDistrictHindi" to record.targetDistrictHindi,
                "priorityLabelHindi" to record.priorityLabelHindi,
                "estimatedRecipientsCount" to record.estimatedRecipientsCount,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "broadcasts")
        Result.failure(e)
    }

    fun observeSubAdmins(): Flow<List<SubAdminCoordinatorRecord>> =
        db.collection("sub_admins")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    SubAdminCoordinatorRecord(
                        id = doc.id,
                        memberUid = doc.str("memberUid"),
                        leaderNameHindi = doc.str("leaderNameHindi"),
                        mobileNumber = doc.str("mobileNumber"),
                        stateHindi = doc.str("stateHindi"),
                        districtHindi = doc.str("districtHindi"),
                        roleTitleHindi = doc.str("roleTitleHindi"),
                        adminRole = runCatching { AdminRole.valueOf(doc.str("adminRole", "DISTRICT_ADMIN")) }.getOrDefault(AdminRole.DISTRICT_ADMIN),
                        canVerifyMemberKyc = doc.boolVal("canVerifyMemberKyc", true),
                        canModerateUgcPosts = doc.boolVal("canModerateUgcPosts", true),
                        canApproveBloodSos = doc.boolVal("canApproveBloodSos", true),
                        canSendDistrictAlerts = doc.boolVal("canSendDistrictAlerts", false),
                        assignedDateHindi = doc.str("assignedDateHindi"),
                        isActive = doc.boolVal("isActive", true)
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "sub_admins")
                emit(emptyList())
            }

    suspend fun saveSubAdmin(record: SubAdminCoordinatorRecord): Result<Unit> = try {
        val docId = record.id.ifBlank { "subadm_${System.currentTimeMillis()}" }
        db.collection("sub_admins").document(docId).set(
            mapOf(
                "memberUid" to record.memberUid,
                "leaderNameHindi" to record.leaderNameHindi,
                "mobileNumber" to record.mobileNumber,
                "stateHindi" to record.stateHindi,
                "districtHindi" to record.districtHindi,
                "roleTitleHindi" to record.roleTitleHindi,
                "adminRole" to record.adminRole.name,
                "canVerifyMemberKyc" to record.canVerifyMemberKyc,
                "canModerateUgcPosts" to record.canModerateUgcPosts,
                "canApproveBloodSos" to record.canApproveBloodSos,
                "canSendDistrictAlerts" to record.canSendDistrictAlerts,
                "assignedDateHindi" to record.assignedDateHindi,
                "isActive" to record.isActive,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "sub_admins")
        Result.failure(e)
    }

    suspend fun deleteSubAdmin(id: String): Result<Unit> = try {
        db.collection("sub_admins").document(id).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.DELETE, "sub_admins/$id")
        Result.failure(e)
    }

    fun observeModerationQueue(): Flow<List<UgcModerationQueueItem>> =
        db.collection("moderation_queue")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    val ts = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    UgcModerationQueueItem(
                        reportId = doc.id,
                        targetType = doc.str("targetType", "POST"),
                        targetId = doc.str("targetId"),
                        authorId = doc.str("authorId"),
                        authorName = doc.str("authorName"),
                        authorLocation = doc.str("authorLocation"),
                        contentPreviewHindi = doc.str("contentPreviewHindi"),
                        reasonHindi = doc.str("reasonHindi"),
                        reportedByHindi = doc.str("reportedByHindi"),
                        reportedTimeHindi = formatTimestamp(ts),
                        statusLabelHindi = doc.str("statusLabelHindi", "लंबित (Pending Review)")
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "moderation_queue")
                emit(emptyList())
            }

    suspend fun submitAbuseReport(reporterUid: String, item: UgcModerationQueueItem): Result<Unit> = try {
        val docId = item.reportId.ifBlank { "rep_${System.currentTimeMillis()}" }
        db.collection("moderation_queue").document(docId).set(
            mapOf(
                "reporterUid" to reporterUid,
                "targetType" to item.targetType,
                "targetId" to item.targetId,
                "authorId" to item.authorId,
                "authorName" to item.authorName,
                "authorLocation" to item.authorLocation,
                "contentPreviewHindi" to item.contentPreviewHindi,
                "reasonHindi" to item.reasonHindi,
                "reportedByHindi" to item.reportedByHindi,
                "statusLabelHindi" to item.statusLabelHindi,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "moderation_queue")
        Result.failure(e)
    }

    suspend fun resolveModerationItem(reportId: String): Result<Unit> = try {
        db.collection("moderation_queue").document(reportId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.DELETE, "moderation_queue/$reportId")
        Result.failure(e)
    }

    fun observeAuditLogs(): Flow<List<AdminAuditLogEntry>> =
        db.collection("audit_logs")
            .snapshots()
            .map { snap ->
                snap.documents.map { doc ->
                    val ts = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    AdminAuditLogEntry(
                        id = doc.id,
                        actorNameHindi = doc.str("actorNameHindi"),
                        actorRoleHindi = doc.str("actorRoleHindi"),
                        actionSummaryHindi = doc.str("actionSummaryHindi"),
                        targetDetailsHindi = doc.str("targetDetailsHindi"),
                        timestampHindi = formatTimestamp(ts),
                        isHighAlert = doc.boolVal("isHighAlert", false),
                        iconCategory = doc.str("iconCategory", "SECURITY")
                    )
                }.sortedByDescending { it.id }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "audit_logs")
                emit(emptyList())
            }

    suspend fun appendAuditLog(entry: AdminAuditLogEntry): Result<Unit> = try {
        val docId = entry.id.ifBlank { "aud_${System.currentTimeMillis()}" }
        db.collection("audit_logs").document(docId).set(
            mapOf(
                "actorNameHindi" to entry.actorNameHindi,
                "actorRoleHindi" to entry.actorRoleHindi,
                "actionSummaryHindi" to entry.actionSummaryHindi,
                "targetDetailsHindi" to entry.targetDetailsHindi,
                "isHighAlert" to entry.isHighAlert,
                "iconCategory" to entry.iconCategory,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "audit_logs")
        Result.failure(e)
    }

    // =========================================================================
    // REAL-TIME VOICE & VIDEO CALL SIGNALING (/calls/{callId} + /signals)
    // =========================================================================
    private fun DocumentSnapshot.toCallSession(currentUid: String): CallSession {
        val caller = str("callerUid")
        val statusEnum = runCatching { CallStatus.valueOf(str("status", "RINGING")) }.getOrDefault(CallStatus.RINGING)
        val typeEnum = runCatching { CallType.valueOf(str("callType", "AUDIO")) }.getOrDefault(CallType.AUDIO)
        val createdAtTs = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val connectedAtTs = getTimestamp("connectedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val participantUids = strList("participantUids")
        val invitedNames = strList("invitedParticipantNames")
        val totalMembersCount = intVal("totalGroupMembersCount", participantUids.distinct().size)
        return CallSession(
            callId = str("callId", id),
            roomId = str("roomId"),
            isGroupCall = boolVal("isGroupCall", false),
            callType = typeEnum,
            callerUid = caller,
            callerName = str("callerName", "समाज सदस्य"),
            callerPhotoUrl = str("callerPhotoUrl").takeIf { it.isNotBlank() },
            calleeUid = str("calleeUid"),
            calleeName = str("calleeName", "समाज सदस्य"),
            calleePhotoUrl = str("calleePhotoUrl").takeIf { it.isNotBlank() },
            groupTitle = str("groupTitle"),
            participantUids = participantUids,
            invitedParticipantNames = invitedNames,
            totalGroupMembersCount = totalMembersCount,
            activeParticipantUids = strList("activeParticipantUids"),
            activeParticipantNames = strList("activeParticipantNames"),
            status = statusEnum,
            isIncoming = caller.isNotBlank() && caller != currentUid,
            sdpOffer = str("sdpOffer"),
            sdpAnswer = str("sdpAnswer"),
            iceCandidatesCount = intVal("iceCandidatesCount", 0),
            createdAtMillis = createdAtTs?.toDate()?.time ?: System.currentTimeMillis(),
            connectedAtMillis = connectedAtTs?.toDate()?.time ?: 0L
        )
    }

    suspend fun getCallById(callId: String, currentUid: String): CallSession? = try {
        if (callId.isBlank()) null
        else {
            val doc = db.collection("calls").document(callId).get().await()
            if (doc.exists()) doc.toCallSession(currentUid) else null
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

    suspend fun initiateCall(session: CallSession): Result<CallSession> = try {
        val callId = session.callId.ifBlank { "call_${System.currentTimeMillis()}" }
        val initialStatus = if (session.isGroupCall) CallStatus.CONNECTED else CallStatus.RINGING
        val distinctParticipants = session.participantUids.distinct()
        val resolvedTotal = maxOf(session.totalGroupMembersCount, distinctParticipants.size, 1)

        val payload = hashMapOf<String, Any>(
            "callId" to callId,
            "roomId" to session.roomId,
            "isGroupCall" to session.isGroupCall,
            "callType" to session.callType.name,
            "callerUid" to session.callerUid,
            "callerName" to session.callerName,
            "callerPhotoUrl" to (session.callerPhotoUrl ?: ""),
            "calleeUid" to session.calleeUid,
            "calleeName" to session.calleeName,
            "calleePhotoUrl" to (session.calleePhotoUrl ?: ""),
            "groupTitle" to session.groupTitle,
            "participantUids" to distinctParticipants,
            "invitedParticipantNames" to session.invitedParticipantNames.distinct().take(120),
            "totalGroupMembersCount" to resolvedTotal,
            "activeParticipantUids" to listOf(session.callerUid),
            "activeParticipantNames" to listOf(session.callerName.ifBlank { "सदस्य" }),
            "status" to initialStatus.name,
            "sdpOffer" to "",
            "sdpAnswer" to "",
            "iceCandidatesCount" to 0,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (session.isGroupCall) {
            payload["connectedAt"] = FieldValue.serverTimestamp()
        }

        db.collection("calls").document(callId).set(payload).await()

        Result.success(
            session.copy(
                callId = callId,
                status = initialStatus,
                participantUids = distinctParticipants,
                totalGroupMembersCount = resolvedTotal,
                activeParticipantUids = listOf(session.callerUid),
                activeParticipantNames = listOf(session.callerName.ifBlank { "सदस्य" }),
                iceCandidatesCount = 0,
                connectedAtMillis = if (session.isGroupCall) System.currentTimeMillis() else 0L
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "calls")
        Result.failure(e)
    }

    fun observeActiveCall(callId: String, currentUid: String): Flow<CallSession?> =
        db.collection("calls").document(callId)
            .snapshots()
            .map { doc ->
                if (!doc.exists()) null else doc.toCallSession(currentUid)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.GET, "calls/$callId")
                emit(null)
            }

    fun observeIncomingAndLiveCalls(currentUid: String): Flow<List<CallSession>> {
        val directIncomingFlow = db.collection("calls")
            .whereEqualTo("calleeUid", currentUid)
            .snapshots()
            .map { snap -> snap.documents.map { it.toCallSession(currentUid) } }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

        val groupLiveFlow = db.collection("calls")
            .whereEqualTo("isGroupCall", true)
            .snapshots()
            .map { snap -> snap.documents.map { it.toCallSession(currentUid) } }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

        return combine(directIncomingFlow, groupLiveFlow) { direct, groups ->
            val now = System.currentTimeMillis()
            (direct + groups)
                .distinctBy { it.callId }
                .filter { call ->
                    val isLiveStatus = call.status == CallStatus.RINGING ||
                        call.status == CallStatus.CONNECTING ||
                        call.status == CallStatus.CONNECTED
                    val isRecent = (now - call.createdAtMillis) < 2 * 60 * 60 * 1000L
                    isLiveStatus && isRecent
                }
                .sortedByDescending { it.createdAtMillis }
        }
    }

    suspend fun acceptOrJoinCall(
        callId: String,
        uid: String,
        userName: String,
        callType: CallType
    ): Result<Unit> = try {
        val cleanName = userName.ifBlank { "सदस्य" }
        db.collection("calls").document(callId).update(
            mapOf(
                "status" to CallStatus.CONNECTED.name,
                "participantUids" to FieldValue.arrayUnion(uid),
                "activeParticipantUids" to FieldValue.arrayUnion(uid),
                "activeParticipantNames" to FieldValue.arrayUnion(cleanName),
                "connectedAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "calls/$callId")
        Result.failure(e)
    }

    /**
     * Publishes a genuine WebRTC signaling message (SDP OFFER / ANSWER / ICE candidate)
     * to `/calls/{callId}/signals/{signalId}` for real-time two-way audio & video establishment.
     */
    suspend fun sendCallSignal(callId: String, signal: CallSignalMessage): Result<Unit> = try {
        val safeType = signal.signalType.uppercase(Locale.ROOT).ifBlank { "ICE" }
        val safeSenderPrefix = signal.senderUid.replace(Regex("[^a-zA-Z0-9]"), "").take(8).ifBlank { "usr" }
        val sigId = signal.id.ifBlank {
            "sig_${safeType.lowercase(Locale.ROOT)}_${safeSenderPrefix}_${System.currentTimeMillis()}_${UUID.randomUUID().toString().replace("-", "").take(6)}"
        }
        val payload = mapOf(
            "senderUid" to signal.senderUid,
            "senderName" to signal.senderName,
            "targetUid" to signal.targetUid,
            "signalType" to safeType,
            "sdp" to signal.sdp,
            "sdpMid" to signal.sdpMid,
            "sdpMLineIndex" to signal.sdpMLineIndex,
            "candidate" to signal.candidate,
            "createdAtMillis" to System.currentTimeMillis(),
            "createdAt" to FieldValue.serverTimestamp()
        )
        db.collection("calls").document(callId)
            .collection("signals").document(sigId)
            .set(payload)
            .await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w("FirebaseSamajRepo", "sendCallSignal failed: ${e.message}")
        Result.failure(e)
    }

    fun observeCallSignals(callId: String, currentUid: String): Flow<List<CallSignalMessage>> =
        db.collection("calls").document(callId)
            .collection("signals")
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    val sender = doc.str("senderUid")
                    val target = doc.str("targetUid")
                    if (sender.isBlank() || sender == currentUid) return@mapNotNull null
                    if (target.isNotBlank() && target != currentUid) return@mapNotNull null
                    val tsMillis = doc.longVal("createdAtMillis", 0L).takeIf { it > 0L }
                        ?: doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time
                        ?: 0L
                    CallSignalMessage(
                        id = doc.id,
                        senderUid = sender,
                        senderName = doc.str("senderName"),
                        targetUid = target,
                        signalType = doc.str("signalType", "ICE"),
                        sdp = doc.str("sdp"),
                        sdpMid = doc.str("sdpMid", "0"),
                        sdpMLineIndex = doc.intVal("sdpMLineIndex", 0),
                        candidate = doc.str("candidate"),
                        createdAtMillis = tsMillis
                    )
                }.sortedWith(
                    compareBy<CallSignalMessage> { it.createdAtMillis }
                        .thenBy {
                            when (it.signalType.uppercase(Locale.ROOT)) {
                                "OFFER" -> 0
                                "ANSWER" -> 1
                                else -> 2
                            }
                        }
                )
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    suspend fun endOrDeclineCall(
        callId: String,
        uid: String,
        userName: String,
        isGroupCall: Boolean,
        targetStatus: CallStatus
    ): Result<Unit> = try {
        val docRef = db.collection("calls").document(callId)
        if (isGroupCall && targetStatus == CallStatus.ENDED) {
            val snap = runCatching { docRef.get().await() }.getOrNull()
            val remaining = snap?.strList("activeParticipantUids").orEmpty().filterNot { it == uid }
            if (remaining.isEmpty()) {
                docRef.update(
                    mapOf(
                        "status" to CallStatus.ENDED.name,
                        "activeParticipantUids" to emptyList<String>(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "activeParticipantUids" to FieldValue.arrayRemove(uid),
                        "activeParticipantNames" to FieldValue.arrayRemove(userName),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } else {
            docRef.update(
                mapOf(
                    "status" to targetStatus.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "calls/$callId")
        Result.failure(e)
    }

    // =========================================================================
    // GENDER CHANGE REQUESTS (/gender_change_requests/{requestId})
    // User submits request -> Super Admin reviews & approves/rejects in real time
    // =========================================================================
    private fun DocumentSnapshot.toGenderChangeRequest(): GenderChangeRequest {
        val createdMs = longVal("createdAtMillis", 0L).takeIf { it > 0L }
            ?: getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time
            ?: 0L
        val reviewedMs = longVal("reviewedAtMillis", 0L)
        return GenderChangeRequest(
            id = id,
            userId = str("userId"),
            userName = str("userName", "सदस्य"),
            userLocation = str("userLocation"),
            userPhone = str("userPhone"),
            currentGender = MemberGender.fromStoredValue(str("currentGender")),
            requestedGender = MemberGender.fromStoredValue(str("requestedGender")),
            reason = str("reason"),
            status = GenderChangeRequestStatus.fromStoredValue(str("status")),
            reviewedByUid = str("reviewedByUid"),
            reviewNote = str("reviewNote"),
            createdAtMillis = createdMs,
            reviewedAtMillis = reviewedMs
        )
    }

    suspend fun submitGenderChangeRequest(
        uid: String,
        userName: String,
        userLocation: String,
        userPhone: String,
        currentGender: MemberGender,
        requestedGender: MemberGender,
        reason: String
    ): Result<GenderChangeRequest> = try {
        val cleanReason = reason.trim().take(500)
        if (uid.isBlank() || currentGender == MemberGender.UNSPECIFIED || requestedGender == MemberGender.UNSPECIFIED || currentGender == requestedGender || cleanReason.isBlank()) {
            Result.failure(IllegalArgumentException("कृपया मान्य जेंडर और कारण दर्ज करें।"))
        } else {
            val nowMs = System.currentTimeMillis()
            val reqId = "gcr_${uid.take(12)}_$nowMs"
            val cleanName = userName.trim().ifBlank { "समाज सदस्य" }.take(120)
            val cleanLoc = userLocation.trim().take(180)
            val cleanPhone = normalizePhoneForStorage(userPhone).take(32)
            val payload = mapOf(
                "userId" to uid,
                "userName" to cleanName,
                "userLocation" to cleanLoc,
                "userPhone" to cleanPhone,
                "currentGender" to currentGender.name,
                "requestedGender" to requestedGender.name,
                "reason" to cleanReason,
                "status" to GenderChangeRequestStatus.PENDING.name,
                "createdAtMillis" to nowMs,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("gender_change_requests").document(reqId).set(payload).await()
            Result.success(
                GenderChangeRequest(
                    id = reqId,
                    userId = uid,
                    userName = cleanName,
                    userLocation = cleanLoc,
                    userPhone = cleanPhone,
                    currentGender = currentGender,
                    requestedGender = requestedGender,
                    reason = cleanReason,
                    status = GenderChangeRequestStatus.PENDING,
                    createdAtMillis = nowMs
                )
            )
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "gender_change_requests")
        Result.failure(e)
    }

    fun observeMyGenderChangeRequests(uid: String): Flow<List<GenderChangeRequest>> =
        db.collection("gender_change_requests")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.documents
                    .map { it.toGenderChangeRequest() }
                    .sortedByDescending { it.createdAtMillis }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "gender_change_requests")
                emit(emptyList())
            }

    fun observeAllGenderChangeRequestsForSuperAdmin(): Flow<List<GenderChangeRequest>> =
        db.collection("gender_change_requests")
            .snapshots()
            .map { snap ->
                snap.documents
                    .map { it.toGenderChangeRequest() }
                    .sortedWith(
                        compareBy<GenderChangeRequest> {
                            if (it.status == GenderChangeRequestStatus.PENDING) 0 else 1
                        }.thenByDescending { it.createdAtMillis }
                    )
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "gender_change_requests")
                emit(emptyList())
            }

    suspend fun reviewGenderChangeRequest(
        request: GenderChangeRequest,
        approve: Boolean,
        superAdminUid: String,
        reviewNote: String = ""
    ): Result<Unit> = try {
        val nowMs = System.currentTimeMillis()
        val newStatus = if (approve) GenderChangeRequestStatus.APPROVED else GenderChangeRequestStatus.REJECTED
        val cleanNote = reviewNote.trim().take(300)

        db.collection("gender_change_requests").document(request.id).update(
            mapOf(
                "status" to newStatus.name,
                "reviewedByUid" to superAdminUid,
                "reviewNote" to cleanNote,
                "reviewedAtMillis" to nowMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        if (approve && request.userId.isNotBlank() && request.requestedGender != MemberGender.UNSPECIFIED) {
            val genderUpdate = mapOf(
                "gender" to request.requestedGender.name,
                "genderLocked" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            // Update both private /users/{uid} and public /members/{uid}
            val userRef = db.collection("users").document(request.userId)
            val userSnap = runCatching { userRef.get().await() }.getOrNull()
            if (userSnap != null && userSnap.exists()) {
                userRef.update(genderUpdate).await()
            }
            val memberRef = db.collection("members").document(request.userId)
            val memberSnap = runCatching { memberRef.get().await() }.getOrNull()
            if (memberSnap != null && memberSnap.exists()) {
                memberRef.update(genderUpdate).await()
            }
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "gender_change_requests/${request.id}")
        Result.failure(e)
    }

    // =========================================================================
    // BLUE TICK SUBSCRIPTION PLANS, TRUSTED VERIFICATION & SUPER ADMIN CONTROLS
    // =========================================================================
    private fun DocumentSnapshot.toBlueTickPlan(): BlueTickPlan {
        val rawId = str("id").ifBlank { id }
        val duration = intVal("durationDays", 30).coerceIn(1, 3660)
        val rawPlan = BlueTickPlan(
            id = rawId,
            name = str("name", "Blue Tick Plan"),
            durationDays = duration,
            priceInr = intVal("priceInr", 0).coerceAtLeast(0),
            googlePlayProductId = str("googlePlayProductId"),
            googlePlayBasePlanId = str("googlePlayBasePlanId"),
            isActive = boolVal("isActive", true),
            descriptionHindi = str("descriptionHindi"),
            badgeTag = str("badgeTag"),
            createdAtMillis = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: 0L,
            updatedAtMillis = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: 0L
        )
        return BlueTickPlansCatalog.normalizeLegacyDefaultPlan(rawPlan)
    }

    fun observeBlueTickPlans(): Flow<List<BlueTickPlan>> =
        db.collection("blue_tick_plans")
            .snapshots()
            .map { snap ->
                if (snap.documents.isEmpty()) {
                    BlueTickPlansCatalog.defaultPlans
                } else {
                    snap.documents
                        .map { it.toBlueTickPlan() }
                        .sortedWith(compareBy<BlueTickPlan> { it.durationDays }.thenBy { it.priceInr })
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, "blue_tick_plans")
                emit(BlueTickPlansCatalog.defaultPlans)
            }

    suspend fun ensureDefaultBlueTickPlansSeededForSuperAdmin(): Result<Unit> = try {
        val colRef = db.collection("blue_tick_plans")
        val existingSnap = runCatching { colRef.get().await() }.getOrNull()
        if (existingSnap != null) {
            val existingById = existingSnap.documents.associateBy { it.id }
            BlueTickPlansCatalog.defaultPlans.forEach { defaultPlan ->
                val existingDoc = existingById[defaultPlan.id]
                if (existingDoc == null) {
                    val payload = mapOf(
                        "id" to defaultPlan.id,
                        "name" to defaultPlan.name,
                        "durationDays" to defaultPlan.durationDays,
                        "priceInr" to defaultPlan.priceInr,
                        "googlePlayProductId" to defaultPlan.googlePlayProductId,
                        "googlePlayBasePlanId" to defaultPlan.googlePlayBasePlanId,
                        "isActive" to defaultPlan.isActive,
                        "descriptionHindi" to defaultPlan.descriptionHindi,
                        "badgeTag" to defaultPlan.badgeTag,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    colRef.document(defaultPlan.id).set(payload, SetOptions.merge()).await()
                } else {
                    val currentProduct = existingDoc.str("googlePlayProductId")
                    val currentBasePlan = existingDoc.str("googlePlayBasePlanId")
                    if (currentProduct.startsWith("oad_blue_tick_") || currentBasePlan.isBlank()) {
                        val normalized = existingDoc.toBlueTickPlan()
                        val createdAtVal: Any = existingDoc.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()
                        colRef.document(defaultPlan.id).set(
                            mapOf(
                                "id" to normalized.id,
                                "name" to normalized.name,
                                "durationDays" to normalized.durationDays,
                                "priceInr" to normalized.priceInr,
                                "googlePlayProductId" to normalized.googlePlayProductId,
                                "googlePlayBasePlanId" to normalized.resolvedGooglePlayBasePlanId,
                                "isActive" to normalized.isActive,
                                "createdAt" to createdAtVal,
                                "updatedAt" to FieldValue.serverTimestamp()
                            ),
                            SetOptions.merge()
                        ).await()
                    }
                }
            }
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w("FirebaseSamajRepo", "ensureDefaultBlueTickPlansSeededForSuperAdmin skipped: ${e.message}")
        Result.failure(e)
    }

    suspend fun superAdminUpsertBlueTickPlan(plan: BlueTickPlan): Result<Unit> = try {
        val cleanId = plan.id.trim()
            .ifBlank { "plan_${plan.durationDays}d_${System.currentTimeMillis()}" }
            .replace(Regex("[^a-zA-Z0-9_.-]"), "_")
            .take(64)
        val cleanName = plan.name.trim().take(120)
        val cleanProductId = plan.googlePlayProductId.trim().take(128)
        val cleanBasePlanId = plan.googlePlayBasePlanId.trim()
            .ifBlank {
                if (cleanProductId == BlueTickPlansCatalog.MEMBERSHIP_PRODUCT_ID) {
                    BlueTickPlansCatalog.inferBasePlanId(cleanId, plan.durationDays)
                } else ""
            }
            .take(128)
        if (cleanName.isBlank() || cleanProductId.isBlank() || plan.durationDays !in 1..3660 || plan.priceInr !in 0..1000000) {
            Result.failure(IllegalArgumentException("कृपया सही प्लान नाम, अवधि (1-3660 दिन), मूल्य और Google Play Product ID दर्ज करें।"))
        } else {
            val docRef = db.collection("blue_tick_plans").document(cleanId)
            val existingSnap = runCatching { docRef.get().await() }.getOrNull()
            val createdAtVal: Any = existingSnap?.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()
            val payload = mapOf(
                "id" to cleanId,
                "name" to cleanName,
                "durationDays" to plan.durationDays,
                "priceInr" to plan.priceInr,
                "googlePlayProductId" to cleanProductId,
                "googlePlayBasePlanId" to cleanBasePlanId,
                "isActive" to plan.isActive,
                "descriptionHindi" to plan.descriptionHindi.trim().take(300),
                "badgeTag" to plan.badgeTag.trim().take(64),
                "createdAt" to createdAtVal,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "blue_tick_plans/${plan.id}")
        Result.failure(e)
    }

    suspend fun superAdminSetBlueTickPlanActive(planId: String, isActive: Boolean): Result<Unit> = try {
        val cleanId = planId.trim()
        val docRef = db.collection("blue_tick_plans").document(cleanId)
        val snap = runCatching { docRef.get().await() }.getOrNull()
        if (snap != null && snap.exists()) {
            docRef.update(
                mapOf(
                    "isActive" to isActive,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } else {
            val defaultMatch = BlueTickPlansCatalog.defaultPlans.find { it.id == cleanId }
            if (defaultMatch != null) {
                superAdminUpsertBlueTickPlan(defaultMatch.copy(isActive = isActive))
            } else {
                Result.failure(IllegalStateException("प्लान Firestore में नहीं मिला।"))
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "blue_tick_plans/$planId")
        Result.failure(e)
    }

    /**
     * Trusted receipt & token verification pipeline after Google Play Billing completes.
     * Creates a verified receipt document in `/blue_tick_verifications/{verificationId}` first
     * so Firestore rules `isVerifiedPlayBillingBlueTickActivation(uid)` validate and commit
     * Blue Tick fields to `/users/{uid}` and `/members/{uid}`.
     */
    suspend fun verifyAndActivatePlayBillingBlueTick(
        uid: String,
        plan: BlueTickPlan,
        orderId: String,
        purchaseToken: String,
        productId: String,
        packageName: String
    ): Result<BlueTickVerificationRecord> = try {
        val cleanUid = uid.trim()
        val cleanOrderId = orderId.trim().ifBlank { "GPA_${System.currentTimeMillis()}" }.take(160)
        val cleanToken = purchaseToken.trim().take(512)
        val cleanProductId = productId.trim().take(128)
        val cleanBasePlanId = plan.resolvedGooglePlayBasePlanId.trim().take(128)
        when {
            cleanUid.isBlank() -> Result.failure(IllegalArgumentException("उपयोगकर्ता लॉगिन आवश्यक है।"))
            cleanToken.length < 8 -> Result.failure(IllegalArgumentException("अमान्य Google Play Purchase Token।"))
            !plan.isActive -> Result.failure(IllegalStateException("चयनित प्लान वर्तमान में सक्रिय नहीं है।"))
            cleanProductId != plan.googlePlayProductId.trim() -> Result.failure(
                IllegalArgumentException("प्रोडक्ट ID (${cleanProductId}) चयनित प्लान से मेल नहीं खाती।")
            )
            packageName.isNotBlank() && packageName != "com.aistudio.oadrajputsamaj.kxmzpq" -> Result.failure(
                IllegalArgumentException("पैकेज नाम सत्यापित नहीं हुआ।")
            )
            else -> {
                val nowMs = System.currentTimeMillis()
                val userRef = db.collection("users").document(cleanUid)
                val existingUserSnap = runCatching { userRef.get().await() }.getOrNull()
                val existingExpiry = existingUserSnap?.longVal("blueTickExpiryAtMillis", 0L) ?: 0L
                val existingActive = existingUserSnap?.boolVal("hasBlueTick", false) == true && existingExpiry > nowMs
                val effectiveStartAt = if (existingActive) existingExpiry else nowMs
                val newExpiryAt = BlueTickPlansCatalog.computeExpiryMillis(effectiveStartAt, plan.durationDays)

                val verificationId = "btv_${cleanUid.take(12)}_${nowMs}"
                val verificationRef = db.collection("blue_tick_verifications").document(verificationId)
                val verificationPayload = mapOf(
                    "userId" to cleanUid,
                    "planId" to plan.id.take(64),
                    "planName" to plan.name.take(120),
                    "durationDays" to plan.durationDays,
                    "productId" to cleanProductId,
                    "basePlanId" to cleanBasePlanId,
                    "orderId" to cleanOrderId,
                    "purchaseToken" to cleanToken,
                    "verifiedSource" to "PLAY_BILLING",
                    "status" to "VERIFIED",
                    "startAtMillis" to nowMs,
                    "expiryAtMillis" to newExpiryAt,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                verificationRef.set(verificationPayload).await()

                val blueTickFields = mapOf(
                    "hasBlueTick" to true,
                    "blueTickPlanId" to plan.id.take(64),
                    "blueTickPlanName" to plan.name.take(120),
                    "blueTickDurationDays" to plan.durationDays,
                    "blueTickStartAtMillis" to nowMs,
                    "blueTickExpiryAtMillis" to newExpiryAt,
                    "blueTickGrantedBy" to "PLAY_BILLING",
                    "blueTickVerificationId" to verificationId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (existingUserSnap != null && existingUserSnap.exists()) {
                    userRef.update(blueTickFields).await()
                } else {
                    userRef.set(
                        blueTickFields + mapOf(
                            "uid" to cleanUid,
                            "fullName" to "सदस्य",
                            "createdAt" to FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                    ).await()
                }
                val memberRef = db.collection("members").document(cleanUid)
                val existingMemberSnap = runCatching { memberRef.get().await() }.getOrNull()
                if (existingMemberSnap != null && existingMemberSnap.exists()) {
                    memberRef.update(blueTickFields).await()
                }

                // Log verified Blue Tick purchase to `revenue_logs` (idempotent doc ID = verificationId)
                runCatching {
                    db.collection("revenue_logs").document(verificationId).set(
                        mapOf(
                            "uid" to cleanUid,
                            "planId" to plan.id.take(64),
                            "planName" to plan.name.take(120),
                            "amountInr" to plan.priceInr.toDouble().coerceAtLeast(1.0),
                            "orderId" to cleanOrderId,
                            "timestamp" to FieldValue.serverTimestamp(),
                            "timestampMillis" to nowMs
                        ),
                        SetOptions.merge()
                    ).await()
                }.onFailure { err ->
                    Log.w("FirebaseSamajRepo", "revenue_logs write warning: ${err.message}")
                }

                Result.success(
                    BlueTickVerificationRecord(
                        id = verificationId,
                        userId = cleanUid,
                        planId = plan.id,
                        planName = plan.name,
                        durationDays = plan.durationDays,
                        productId = cleanProductId,
                        basePlanId = cleanBasePlanId,
                        orderId = cleanOrderId,
                        purchaseToken = cleanToken,
                        verifiedSource = "PLAY_BILLING",
                        status = "VERIFIED",
                        startAtMillis = nowMs,
                        expiryAtMillis = newExpiryAt,
                        createdAtMillis = nowMs
                    )
                )
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "blue_tick_verifications/$uid")
        Result.failure(e)
    }

    suspend fun superAdminGrantOrRevokeBlueTick(
        targetUid: String,
        grant: Boolean,
        planId: String,
        planName: String,
        durationDays: Int,
        customExpiryAtMillis: Long?,
        adminUid: String
    ): Result<Unit> = try {
        val cleanTargetUid = targetUid.trim()
        if (cleanTargetUid.isBlank()) {
            Result.failure(IllegalArgumentException("उपयोगकर्ता UID मान्य नहीं है।"))
        } else {
            val nowMs = System.currentTimeMillis()
            val updates: Map<String, Any> = if (grant) {
                val resolvedDays = durationDays.coerceIn(1, 3660)
                val resolvedExpiry = customExpiryAtMillis?.takeIf { it > nowMs }
                    ?: BlueTickPlansCatalog.computeExpiryMillis(nowMs, resolvedDays)
                val effectiveDays = (((resolvedExpiry - nowMs) + BlueTickPlansCatalog.DAY_IN_MILLIS - 1L) / BlueTickPlansCatalog.DAY_IN_MILLIS)
                    .toInt()
                    .coerceIn(1, 3660)
                val verificationId = "admin_bt_${cleanTargetUid.take(12)}_${nowMs}"
                val cleanPlanId = planId.trim().ifBlank { "super_admin_custom" }.take(64)
                val cleanPlanName = planName.trim().ifBlank { "${effectiveDays} Days Blue Tick (Admin)" }.take(120)

                val verPayload = mapOf(
                    "userId" to cleanTargetUid,
                    "planId" to cleanPlanId,
                    "planName" to cleanPlanName,
                    "durationDays" to effectiveDays,
                    "productId" to "super_admin_direct_grant",
                    "orderId" to "ADMIN_${adminUid.take(10)}_${nowMs}",
                    "purchaseToken" to "admin_grant_${verificationId}",
                    "verifiedSource" to "SUPER_ADMIN",
                    "status" to "VERIFIED",
                    "startAtMillis" to nowMs,
                    "expiryAtMillis" to resolvedExpiry,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                db.collection("blue_tick_verifications").document(verificationId).set(verPayload).await()

                mapOf(
                    "hasBlueTick" to true,
                    "blueTickPlanId" to cleanPlanId,
                    "blueTickPlanName" to cleanPlanName,
                    "blueTickDurationDays" to effectiveDays,
                    "blueTickStartAtMillis" to nowMs,
                    "blueTickExpiryAtMillis" to resolvedExpiry,
                    "blueTickGrantedBy" to "SUPER_ADMIN",
                    "blueTickVerificationId" to verificationId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                mapOf(
                    "hasBlueTick" to false,
                    "blueTickPlanId" to "",
                    "blueTickPlanName" to "",
                    "blueTickDurationDays" to 0,
                    "blueTickStartAtMillis" to 0L,
                    "blueTickExpiryAtMillis" to 0L,
                    "blueTickGrantedBy" to "SUPER_ADMIN_REVOKE",
                    "blueTickVerificationId" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }

            val userRef = db.collection("users").document(cleanTargetUid)
            val userSnap = runCatching { userRef.get().await() }.getOrNull()
            if (userSnap != null && userSnap.exists()) {
                userRef.update(updates).await()
            }
            val memberRef = db.collection("members").document(cleanTargetUid)
            val memberSnap = runCatching { memberRef.get().await() }.getOrNull()
            if (memberSnap != null && memberSnap.exists()) {
                memberRef.update(updates).await()
            }
            Result.success(Unit)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "users/$targetUid")
        Result.failure(e)
    }

    suspend fun clearExpiredBlueTick(uid: String): Result<Unit> = try {
        val cleanUid = uid.trim()
        if (cleanUid.isBlank()) {
            Result.success(Unit)
        } else {
            val clearMap = mapOf(
                "hasBlueTick" to false,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val userRef = db.collection("users").document(cleanUid)
            val userSnap = runCatching { userRef.get().await() }.getOrNull()
            if (userSnap != null && userSnap.exists() && userSnap.boolVal("hasBlueTick", false)) {
                val exp = userSnap.longVal("blueTickExpiryAtMillis", 0L)
                if (exp in 1L..System.currentTimeMillis()) {
                    runCatching { userRef.update(clearMap).await() }
                }
            }
            val memberRef = db.collection("members").document(cleanUid)
            val memberSnap = runCatching { memberRef.get().await() }.getOrNull()
            if (memberSnap != null && memberSnap.exists() && memberSnap.boolVal("hasBlueTick", false)) {
                val exp = memberSnap.longVal("blueTickExpiryAtMillis", 0L)
                if (exp in 1L..System.currentTimeMillis()) {
                    runCatching { memberRef.update(clearMap).await() }
                }
            }
            Result.success(Unit)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w("FirebaseSamajRepo", "clearExpiredBlueTick skipped: ${e.message}")
        Result.failure(e)
    }

    // =========================================================================
    // CRASH & ERROR MONITORING + REMOTE APP CONTROL (admin_config/app_control)
    // =========================================================================
    fun observeAppControlConfig(): Flow<AppRemoteControlConfig> =
        db.collection("admin_config").document("app_control").snapshots()
            .map { doc ->
                if (!doc.exists()) {
                    AppRemoteControlConfig()
                } else {
                    @Suppress("UNCHECKED_CAST")
                    val rawMap = doc.get("disabledFeatures") as? Map<String, Any?>
                    val disabledMap = rawMap?.mapNotNull { (k, v) ->
                        val boolVal = v as? Boolean ?: return@mapNotNull null
                        k to boolVal
                    }?.toMap().orEmpty()
                    AppRemoteControlConfig(
                        disabledFeatures = disabledMap,
                        safeModeEnabled = doc.boolVal("safeModeEnabled", false),
                        cacheClearNonce = doc.longVal("cacheClearNonce", 0L),
                        lastUpdatedByUid = doc.str("lastUpdatedByUid"),
                        lastUpdatedAtMillis = doc.longVal("lastUpdatedAtMillis", 0L)
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                Log.w("FirebaseSamajRepo", "observeAppControlConfig warning: ${e.message}")
                emit(AppRemoteControlConfig())
            }

    suspend fun saveAppControlConfig(
        config: AppRemoteControlConfig,
        adminUid: String
    ): Result<Unit> = try {
        val now = System.currentTimeMillis()
        db.collection("admin_config").document("app_control").set(
            mapOf(
                "disabledFeatures" to config.disabledFeatures,
                "safeModeEnabled" to config.safeModeEnabled,
                "cacheClearNonce" to config.cacheClearNonce,
                "lastUpdatedByUid" to adminUid,
                "lastUpdatedAtMillis" to now,
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("FirebaseSamajRepo", "saveAppControlConfig failed: ${e.message}", e)
        Result.failure(e)
    }

    suspend fun toggleRemoteFeatureDisabled(
        featureKey: String,
        disabled: Boolean,
        adminUid: String
    ): Result<Unit> = try {
        val cleanKey = featureKey.trim().ifBlank { "App" }
        val now = System.currentTimeMillis()
        db.collection("admin_config").document("app_control").set(
            mapOf(
                "disabledFeatures" to mapOf(cleanKey to disabled),
                "lastUpdatedByUid" to adminUid,
                "lastUpdatedAtMillis" to now,
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("FirebaseSamajRepo", "toggleRemoteFeatureDisabled failed: ${e.message}", e)
        Result.failure(e)
    }

    suspend fun toggleRemoteSafeMode(
        enabled: Boolean,
        adminUid: String
    ): Result<Unit> = try {
        val now = System.currentTimeMillis()
        db.collection("admin_config").document("app_control").set(
            mapOf(
                "safeModeEnabled" to enabled,
                "lastUpdatedByUid" to adminUid,
                "lastUpdatedAtMillis" to now,
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("FirebaseSamajRepo", "toggleRemoteSafeMode failed: ${e.message}", e)
        Result.failure(e)
    }

    suspend fun triggerRemoteCacheClear(adminUid: String): Result<Long> = try {
        val nonce = System.currentTimeMillis()
        db.collection("admin_config").document("app_control").set(
            mapOf(
                "cacheClearNonce" to nonce,
                "lastUpdatedByUid" to adminUid,
                "lastUpdatedAtMillis" to nonce,
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()
        Result.success(nonce)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("FirebaseSamajRepo", "triggerRemoteCacheClear failed: ${e.message}", e)
        Result.failure(e)
    }

    fun observeAppErrorLogs(limitCount: Long = 100L): Flow<List<AppErrorLogEntry>> =
        db.collection("app_error_logs")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(limitCount)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    runCatching {
                        val ts = doc.getTimestamp("createdAt")
                        val fallbackMillis = doc.longVal("timestampMillis", ts?.toDate()?.time ?: 0L)
                        AppErrorLogEntry(
                            id = doc.id,
                            screenName = doc.str("screenName", "App"),
                            featureName = doc.str("featureName", "App"),
                            errorType = doc.str("errorType", "HANDLED"),
                            message = doc.str("message"),
                            stackTrace = doc.str("stackTrace"),
                            appVersion = doc.str("appVersion"),
                            deviceModel = doc.str("deviceModel"),
                            userId = doc.str("userId"),
                            timestampMillis = fallbackMillis,
                            timestampLabelHindi = formatTimestamp(ts ?: if (fallbackMillis > 0L) Timestamp(Date(fallbackMillis)) else null),
                            resolved = doc.boolVal("resolved", false),
                            resolvedByUid = doc.str("resolvedByUid")
                        )
                    }.getOrNull()
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                Log.w("FirebaseSamajRepo", "observeAppErrorLogs warning: ${e.message}")
                emit(emptyList())
            }

    suspend fun markErrorLogsResolved(
        logIds: List<String>,
        resolved: Boolean,
        adminUid: String
    ): Result<Unit> = try {
        val cleanIds = logIds.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        if (cleanIds.isEmpty()) {
            Result.success(Unit)
        } else {
            val payload = mapOf(
                "resolved" to resolved,
                "resolvedByUid" to if (resolved) adminUid else "",
                "resolvedAt" to if (resolved) FieldValue.serverTimestamp() else FieldValue.delete(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            // Chunk into Firestore batch limit (500)
            cleanIds.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { id ->
                    batch.update(db.collection("app_error_logs").document(id), payload)
                }
                batch.commit().await()
            }
            Result.success(Unit)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("FirebaseSamajRepo", "markErrorLogsResolved failed: ${e.message}", e)
        Result.failure(e)
    }

    // =========================================================================
    // REMOTE ADS MEDIATION CONTROL (admin_config/ad_control) + AUDIT LOG
    // =========================================================================
    fun observeAdControlConfig(): Flow<RemoteAdControlConfig> =
        db.collection("admin_config").document("ad_control").snapshots()
            .map { doc ->
                if (!doc.exists()) {
                    RemoteAdControlConfig()
                } else {
                    val rawOrder = (doc.get("mediationOrder") as? List<*>)
                        ?.mapNotNull { item ->
                            (item as? String)?.trim()?.lowercase()
                                ?.takeIf { com.example.model.AdNetwork.fromKey(it) != null }
                        }
                        ?.distinct()
                        .orEmpty()
                        .ifEmpty { com.example.model.AdMediationDefaults.MEDIATION_ORDER }

                    RemoteAdControlConfig(
                        masterAdsEnabled = doc.boolVal("masterAdsEnabled", true),
                        admobEnabled = doc.boolVal("admobEnabled", true),
                        metaEnabled = doc.boolVal("metaEnabled", true),
                        inmobiEnabled = doc.boolVal("inmobiEnabled", true),
                        bannerEnabled = doc.boolVal("bannerEnabled", true),
                        bannerAdUnitId = doc.str("bannerAdUnitId")
                            .takeIf { com.example.ui.components.AdConfig.isValidAdUnitId(it) }
                            ?: com.example.model.AdMediationDefaults.ADMOB_BANNER_AD_UNIT_ID,
                        interstitialEnabled = doc.boolVal("interstitialEnabled", true),
                        interstitialAdUnitId = doc.str("interstitialAdUnitId")
                            .takeIf { com.example.ui.components.AdConfig.isValidAdUnitId(it) }
                            ?: com.example.model.AdMediationDefaults.ADMOB_INTERSTITIAL_AD_UNIT_ID,
                        nativeEnabled = doc.boolVal("nativeEnabled", true),
                        nativeAdUnitId = doc.str("nativeAdUnitId")
                            .takeIf { com.example.ui.components.AdConfig.isValidAdUnitId(it) }
                            ?: com.example.model.AdMediationDefaults.ADMOB_NATIVE_AD_UNIT_ID,
                        admobAppId = doc.str("admobAppId")
                            .takeIf { com.example.ui.components.AdConfig.isValidAdMobAppId(it) }
                            ?: com.example.model.AdMediationDefaults.ADMOB_APP_ID,
                        metaAppId = doc.str("metaAppId")
                            .takeIf { com.example.ui.components.AdConfig.isValidNumericId(it) }
                            ?: com.example.model.AdMediationDefaults.META_APP_ID,
                        inmobiAccountId = doc.str("inmobiAccountId")
                            .takeIf { com.example.ui.components.AdConfig.isValidInMobiAccountId(it) }
                            ?: com.example.model.AdMediationDefaults.INMOBI_ACCOUNT_ID,
                        inmobiAppKey = doc.str("inmobiAppKey")
                            .takeIf { com.example.ui.components.AdConfig.isValidNumericId(it) }
                            ?: com.example.model.AdMediationDefaults.INMOBI_APP_KEY,
                        inmobiBannerPlacementId = doc.str("inmobiBannerPlacementId")
                            .takeIf { com.example.ui.components.AdConfig.isValidNumericId(it) }
                            ?: com.example.model.AdMediationDefaults.INMOBI_BANNER_PLACEMENT_ID,
                        inmobiInterstitialPlacementId = doc.str("inmobiInterstitialPlacementId")
                            .takeIf { com.example.ui.components.AdConfig.isValidNumericId(it) }
                            ?: com.example.model.AdMediationDefaults.INMOBI_INTERSTITIAL_PLACEMENT_ID,
                        inmobiNativePlacementId = doc.str("inmobiNativePlacementId")
                            .takeIf { com.example.ui.components.AdConfig.isValidNumericId(it) }
                            ?: com.example.model.AdMediationDefaults.INMOBI_NATIVE_PLACEMENT_ID,
                        mediationOrder = rawOrder,
                        testModeEnabled = doc.boolVal("testModeEnabled", false),
                        autoRecoveryCooldownMinutes = doc.longVal("autoRecoveryCooldownMinutes", 5L).toInt().coerceIn(5, 1440),
                        interstitialCooldownSeconds = doc.longVal("interstitialCooldownSeconds", 60L).toInt().coerceIn(10, 7200),
                        interstitialClickThreshold = doc.longVal("interstitialClickThreshold", 3L).toInt().coerceIn(1, 50),
                        nativeAdEveryNPosts = doc.longVal("nativeAdEveryNPosts", 5L).toInt().coerceIn(1, 50),
                        bannerRefreshSeconds = doc.longVal("bannerRefreshSeconds", 60L).toInt().coerceIn(15, 3600),
                        circuitResetNonce = doc.longVal("circuitResetNonce", 0L),
                        lastUpdatedByUid = doc.str("lastUpdatedByUid"),
                        lastUpdatedByEmail = doc.str("lastUpdatedByEmail"),
                        lastUpdatedAtMillis = doc.longVal("lastUpdatedAtMillis", 0L),
                        lastAuditSummary = doc.str("lastAuditSummary")
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                Log.w("FirebaseSamajRepo", "observeAdControlConfig warning: ${e.message}")
                emit(RemoteAdControlConfig())
            }

    suspend fun saveAdControlConfig(
        config: RemoteAdControlConfig,
        adminUid: String,
        adminEmail: String = "",
        auditSummary: String = ""
    ): Result<Unit> = try {
        val now = System.currentTimeMillis()
        val safeAdMobAppId = config.admobAppId.trim()
            .takeIf { com.example.ui.components.AdConfig.isValidAdMobAppId(it) }
            ?: com.example.model.AdMediationDefaults.ADMOB_APP_ID
        val safeBannerId = config.bannerAdUnitId.trim()
            .takeIf { com.example.ui.components.AdConfig.isValidAdUnitId(it) }
            ?: com.example.model.AdMediationDefaults.ADMOB_BANNER_AD_UNIT_ID
        val safeInterstitialId = config.interstitialAdUnitId.trim()
            .takeIf { com.example.ui.components.AdConfig.isValidAdUnitId(it) }
            ?: com.example.model.AdMediationDefaults.ADMOB_INTERSTITIAL_AD_UNIT_ID
        val safeNativeId = config.nativeAdUnitId.trim()
            .takeIf { com.example.ui.components.AdConfig.isValidAdUnitId(it) }
            ?: com.example.model.AdMediationDefaults.ADMOB_NATIVE_AD_UNIT_ID
        val safeMetaAppId = config.metaAppId.trim()
            .takeIf { com.example.ui.components.AdConfig.isValidNumericId(it) }
            ?: com.example.model.AdMediationDefaults.META_APP_ID
        val safeInMobiAccountId = config.inmobiAccountId.trim()
            .takeIf { com.example.ui.components.AdConfig.isValidInMobiAccountId(it) }
            ?: com.example.model.AdMediationDefaults.INMOBI_ACCOUNT_ID
        val safeInMobiAppKey = config.inmobiAppKey.trim()
            .takeIf { com.example.ui.components.AdConfig.isValidNumericId(it) }
            ?: com.example.model.AdMediationDefaults.INMOBI_APP_KEY
        val safeInMobiBannerId = config.inmobiBannerPlacementId.trim()
            .takeIf { com.example.ui.components.AdConfig.isValidNumericId(it) }
            ?: com.example.model.AdMediationDefaults.INMOBI_BANNER_PLACEMENT_ID
        val safeInMobiInterstitialId = config.inmobiInterstitialPlacementId.trim()
            .takeIf { com.example.ui.components.AdConfig.isValidNumericId(it) }
            ?: com.example.model.AdMediationDefaults.INMOBI_INTERSTITIAL_PLACEMENT_ID
        val safeInMobiNativeId = config.inmobiNativePlacementId.trim()
            .takeIf { com.example.ui.components.AdConfig.isValidNumericId(it) }
            ?: com.example.model.AdMediationDefaults.INMOBI_NATIVE_PLACEMENT_ID

        val effectiveSummary = auditSummary.ifBlank {
            "Master=${if (config.masterAdsEnabled) "ON" else "OFF"}, " +
                "AdMob=${if (config.admobEnabled) "ON" else "OFF"}, " +
                "Meta=${if (config.metaEnabled) "ON" else "OFF"}, " +
                "InMobi=${if (config.inmobiEnabled) "ON" else "OFF"}, " +
                "Gap=${config.safeInterstitialCooldownSeconds()}s"
        }

        db.collection("admin_config").document("ad_control").set(
            mapOf(
                "masterAdsEnabled" to config.masterAdsEnabled,
                "admobEnabled" to config.admobEnabled,
                "metaEnabled" to config.metaEnabled,
                "inmobiEnabled" to config.inmobiEnabled,
                "bannerEnabled" to config.bannerEnabled,
                "bannerAdUnitId" to safeBannerId,
                "interstitialEnabled" to config.interstitialEnabled,
                "interstitialAdUnitId" to safeInterstitialId,
                "nativeEnabled" to config.nativeEnabled,
                "nativeAdUnitId" to safeNativeId,
                "admobAppId" to safeAdMobAppId,
                "metaAppId" to safeMetaAppId,
                "inmobiAccountId" to safeInMobiAccountId,
                "inmobiAppKey" to safeInMobiAppKey,
                "inmobiBannerPlacementId" to safeInMobiBannerId,
                "inmobiInterstitialPlacementId" to safeInMobiInterstitialId,
                "inmobiNativePlacementId" to safeInMobiNativeId,
                "mediationOrder" to config.mediationOrder.ifEmpty { com.example.model.AdMediationDefaults.MEDIATION_ORDER },
                "testModeEnabled" to config.testModeEnabled,
                "autoRecoveryCooldownMinutes" to config.safeCooldownMinutes(),
                "interstitialCooldownSeconds" to config.safeInterstitialCooldownSeconds(),
                "interstitialClickThreshold" to config.safeInterstitialClickThreshold(),
                "nativeAdEveryNPosts" to config.safeNativeAdEveryNPosts(),
                "bannerRefreshSeconds" to config.safeBannerRefreshSeconds(),
                "lastUpdatedByUid" to adminUid,
                "lastUpdatedByEmail" to adminEmail,
                "lastUpdatedAtMillis" to now,
                "lastAuditSummary" to effectiveSummary,
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()

        runCatching {
            val logId = "ad_cfg_$now"
            db.collection("audit_logs").document(logId).set(
                mapOf(
                    "feature" to "ADS_MEDIATION",
                    "action" to "AD_MEDIATION_CONFIG_UPDATE",
                    "summary" to effectiveSummary,
                    "adminUid" to adminUid,
                    "adminEmail" to adminEmail,
                    "timestampMillis" to now,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }.onFailure { err ->
            Log.w("FirebaseSamajRepo", "Ad audit log write skipped: ${err.message}")
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("FirebaseSamajRepo", "saveAdControlConfig failed: ${e.message}", e)
        Result.failure(e)
    }

    suspend fun fetchRecentAdConfigAuditLogs(): List<com.example.model.AdConfigAuditEntry> = try {
        val snap = db.collection("audit_logs")
            .whereEqualTo("feature", "ADS_MEDIATION")
            .limit(20)
            .get()
            .await()
        snap.documents
            .map { doc ->
                com.example.model.AdConfigAuditEntry(
                    id = doc.id,
                    action = doc.str("action").ifBlank { "AD_MEDIATION_CONFIG_UPDATE" },
                    summary = doc.str("summary"),
                    adminUid = doc.str("adminUid"),
                    adminEmail = doc.str("adminEmail"),
                    timestampMillis = doc.longVal("timestampMillis", 0L)
                )
            }
            .sortedByDescending { it.timestampMillis }
            .take(10)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w("FirebaseSamajRepo", "fetchRecentAdConfigAuditLogs warning: ${e.message}")
        emptyList()
    }

    suspend fun triggerAdCircuitBreakerReset(adminUid: String): Result<Long> = try {
        val nonce = System.currentTimeMillis()
        db.collection("admin_config").document("ad_control").set(
            mapOf(
                "circuitResetNonce" to nonce,
                "lastUpdatedByUid" to adminUid,
                "lastUpdatedAtMillis" to nonce,
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()
        Result.success(nonce)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("FirebaseSamajRepo", "triggerAdCircuitBreakerReset failed: ${e.message}", e)
        Result.failure(e)
    }

    suspend fun saveAppRuntimeConfig(config: com.example.model.AppRuntimeConfig): Result<Unit> = try {
        val payload = hashMapOf<String, Any>(
            "disableOfficialAppCard" to config.disableOfficialAppCard,
            "disable_official_app_card" to config.disableOfficialAppCard,
            "disableSocialAvatars" to config.disableSocialAvatars,
            "disable_social_avatars" to config.disableSocialAvatars,
            "forceSafeMode" to config.forceSafeMode,
            "force_safe_mode" to config.forceSafeMode,
            "disableReferralPopup" to config.disableReferralPopup,
            "disable_referral_popup" to config.disableReferralPopup,
            "clearCacheNonce" to config.clearCacheNonce,
            "clear_cache_nonce" to config.clearCacheNonce,
            "adsMasterEnabled" to config.adsMasterEnabled,
            "ads_master_enabled" to config.adsMasterEnabled,
            "admobEnabled" to config.admobEnabled,
            "admob_enabled" to config.admobEnabled,
            "metaEnabled" to config.metaEnabled,
            "meta_enabled" to config.metaEnabled,
            "inmobiEnabled" to config.inmobiEnabled,
            "inmobi_enabled" to config.inmobiEnabled,
            "bannerEnabled" to config.bannerEnabled,
            "banner_enabled" to config.bannerEnabled,
            "interstitialEnabled" to config.interstitialEnabled,
            "interstitial_enabled" to config.interstitialEnabled,
            "nativeEnabled" to config.nativeEnabled,
            "native_enabled" to config.nativeEnabled,
            "lastUpdatedByUid" to config.lastUpdatedByUid,
            "lastUpdatedByEmail" to config.lastUpdatedByEmail,
            "lastUpdatedAtMillis" to config.lastUpdatedAtMillis,
            "lastAuditSummary" to config.lastAuditSummary,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("app_runtime_config").document("global")
            .set(payload, SetOptions.merge())
            .await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("FirebaseSamajRepo", "saveAppRuntimeConfig failed: ${e.message}", e)
        Result.failure(e)
    }

    // =========================================================================
    // REMOTE APP MANAGER / SERVER-DRIVEN UI (admin_config/remote_ui)
    // =========================================================================
    fun observeRemoteUiConfig(): Flow<RemoteUiConfig> =
        db.collection("admin_config").document("remote_ui").snapshots()
            .map { doc ->
                if (!doc.exists()) {
                    RemoteUiConfig()
                } else {
                    val rawLabels = doc.get("customLabels") as? Map<*, *>
                    val parsedLabels = rawLabels?.entries
                        ?.mapNotNull { (k, v) ->
                            val key = (k as? String)?.trim().orEmpty()
                            val value = (v as? String)?.trim().orEmpty()
                            if (key.isNotBlank() && value.isNotBlank()) key to value else null
                        }
                        ?.toMap()
                        .orEmpty()

                    val rawSections = doc.get("custom_sections") as? List<*>
                    val parsedSections = rawSections
                        ?.mapIndexedNotNull { idx, item ->
                            (item as? Map<*, *>)?.let { CustomRemoteSection.fromMap(it, idx) }
                        }
                        ?.sortedBy { it.order }
                        .orEmpty()

                    RemoteUiConfig(
                        reelsEnabled = doc.boolVal("reelsEnabled", true),
                        storiesEnabled = doc.boolVal("storiesEnabled", true),
                        postsEnabled = doc.boolVal("postsEnabled", true),
                        chatEnabled = doc.boolVal("chatEnabled", true),
                        callsEnabled = doc.boolVal("callsEnabled", true),
                        matrimonyEnabled = doc.boolVal("matrimonyEnabled", true),
                        jobsEnabled = doc.boolVal("jobsEnabled", true),
                        bloodDonorEnabled = doc.boolVal("bloodDonorEnabled", true),
                        blueTickEnabled = doc.boolVal("blueTickEnabled", true),
                        announcementBannerText = doc.str("announcementBannerText"),
                        maintenanceEnabled = doc.boolVal("maintenanceMode", doc.boolVal("maintenanceEnabled", false)),
                        maintenanceMessage = doc.str("maintenanceMessage"),
                        customLabels = parsedLabels,
                        customSections = parsedSections,
                        lastUpdatedByUid = doc.str("lastUpdatedByUid"),
                        lastUpdatedAtMillis = doc.longVal("lastUpdatedAtMillis", 0L)
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                Log.w("FirebaseSamajRepo", "observeRemoteUiConfig warning: ${e.message}")
                emit(RemoteUiConfig())
            }

    suspend fun saveRemoteUiConfig(
        config: RemoteUiConfig,
        adminUid: String
    ): Result<Unit> = try {
        val now = System.currentTimeMillis()
        val payload = config.toFirestoreMap(adminUid = adminUid, updatedAtMillis = now).toMutableMap()
        payload["updatedAt"] = FieldValue.serverTimestamp()
        db.collection("admin_config").document("remote_ui").set(
            payload,
            SetOptions.merge()
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("FirebaseSamajRepo", "saveRemoteUiConfig failed: ${e.message}", e)
        Result.failure(e)
    }

    // =========================================================================
    // APP HEALTH & REVENUE ANALYTICS (analytics_daily, revenue_logs, analytics_manual)
    // =========================================================================
    fun observeTodayDailyAnalytics(): Flow<DailyAnalyticsEntry?> {
        val todayKey = com.example.utils.AppAnalyticsTracker.todayDateKey()
        return db.collection("analytics_daily").document(todayKey).snapshots()
            .map { doc ->
                if (!doc.exists()) {
                    null
                } else {
                    DailyAnalyticsEntry(
                        dateKey = doc.str("dateKey").ifBlank { doc.id },
                        activeUsers = doc.longVal("activeUsers", 0L),
                        bannerImpressions = doc.longVal("bannerImpressions", 0L),
                        interstitialImpressions = doc.longVal("interstitialImpressions", 0L),
                        nativeImpressions = doc.longVal("nativeImpressions", 0L),
                        newSignups = doc.longVal("newSignups", 0L),
                        crashCount = doc.longVal("crashCount", 0L),
                        updatedAtMillis = doc.longVal("updatedAtMillis", 0L)
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                Log.w("FirebaseSamajRepo", "observeTodayDailyAnalytics warning: ${e.message}")
                emit(null)
            }
    }

    suspend fun fetchAppHealthRevenueSnapshot(
        fallbackUsersCount: Long = 0L,
        fallbackActiveSubscribersCount: Long = 0L,
        fallbackMembers: List<SamajMember> = emptyList(),
        fallbackPlans: List<BlueTickPlan> = emptyList()
    ): Result<AppHealthRevenueSnapshot> = try {
        val nowMs = System.currentTimeMillis()
        val last24hMs = nowMs - 86_400_000L
        val last7dMs = nowMs - 7L * 86_400_000L
        val warnings = mutableListOf<String>()

        // 1. Server-side aggregate counts with safe fallbacks
        val totalUsers = runCatching {
            db.collection("users").count().get(AggregateSource.SERVER).await().count
        }.getOrElse {
            fallbackUsersCount
        }

        val dauFromUsers = runCatching {
            db.collection("users")
                .whereGreaterThanOrEqualTo("lastActiveAtMillis", last24hMs)
                .count()
                .get(AggregateSource.SERVER)
                .await()
                .count
        }.getOrNull()

        val wauFromUsers = runCatching {
            db.collection("users")
                .whereGreaterThanOrEqualTo("lastActiveAtMillis", last7dMs)
                .count()
                .get(AggregateSource.SERVER)
                .await()
                .count
        }.getOrNull()

        // Single-field query (no composite index required); filter active expiry in Kotlin
        val activeBlueTickUsersFromDb = runCatching {
            db.collection("users")
                .whereEqualTo("hasBlueTick", true)
                .limit(500)
                .get()
                .await()
                .documents
                .mapNotNull { doc ->
                    val expiry = doc.longVal("blueTickExpiryAtMillis", 0L)
                    val isActive = expiry <= 0L || expiry > nowMs
                    if (!isActive) null else Triple(
                        doc.id,
                        doc.str("blueTickPlanId"),
                        doc.str("blueTickPlanName")
                    )
                }
        }.getOrElse { emptyList() }

        val activeBlueTickMembersFallback = fallbackMembers
            .filter { it.isBlueTickActive(nowMs) }
            .map { Triple(it.uid, it.blueTickPlanId, it.blueTickPlanName) }

        val activeBlueTickMap = linkedMapOf<String, Triple<String, String, String>>()
        activeBlueTickUsersFromDb.forEach { activeBlueTickMap[it.first] = it }
        activeBlueTickMembersFallback.forEach { if (it.first.isNotBlank() && !activeBlueTickMap.containsKey(it.first)) activeBlueTickMap[it.first] = it }

        val activeSubscribers = maxOf(
            activeBlueTickMap.size.toLong(),
            fallbackActiveSubscribersCount
        )

        // 2. Index-free read of analytics_daily (with fallback to daily_analytics); sort in Kotlin
        fun mapDailyDoc(doc: DocumentSnapshot) = DailyAnalyticsEntry(
            dateKey = doc.str("dateKey").ifBlank { doc.id },
            activeUsers = doc.longVal("activeUsers", 0L),
            bannerImpressions = doc.longVal("bannerImpressions", 0L),
            interstitialImpressions = doc.longVal("interstitialImpressions", 0L),
            nativeImpressions = doc.longVal("nativeImpressions", 0L),
            newSignups = doc.longVal("newSignups", 0L),
            crashCount = doc.longVal("crashCount", 0L),
            updatedAtMillis = doc.longVal("updatedAtMillis", 0L)
        )

        val primaryDailyEntries = runCatching {
            db.collection("analytics_daily")
                .limit(60)
                .get()
                .await()
                .documents
                .map(::mapDailyDoc)
        }.getOrElse { err ->
            Log.w("FirebaseSamajRepo", "analytics_daily read fallback: ${err.message}")
            emptyList()
        }

        val dailyEntries = if (primaryDailyEntries.isNotEmpty()) {
            primaryDailyEntries
        } else {
            runCatching {
                db.collection("daily_analytics")
                    .limit(60)
                    .get()
                    .await()
                    .documents
                    .map(::mapDailyDoc)
            }.getOrElse { err ->
                Log.w("FirebaseSamajRepo", "daily_analytics read fallback: ${err.message}")
                emptyList()
            }
        }.sortedByDescending { it.dateKey }.take(30)

        val todayKey = com.example.utils.AppAnalyticsTracker.todayDateKey()
        val dauFallback = dailyEntries.firstOrNull { it.dateKey == todayKey }?.activeUsers ?: 0L
        val wauFallback = dailyEntries.take(7).sumOf { it.activeUsers }
        val totalActiveSessions = dailyEntries.sumOf { it.activeUsers }
        val totalNewSignups = dailyEntries.sumOf { it.newSignups }
        val dailyTotalCrashes = dailyEntries.sumOf { it.crashCount }
        // Dashboard काउंटर और Health Score को एक ही versionCode + No-Fill रहित स्रोत से जोड़ें
        val filteredCurrentVersionCrashes = runCatching {
            val mappedErrors = db.collection("app_error_logs")
                .limit(200)
                .get()
                .await()
                .documents
                .map { doc ->
                    com.example.model.AppErrorLogEntry(
                        id = doc.id,
                        screenName = doc.str("screenName"),
                        featureName = doc.str("featureName"),
                        errorType = doc.str("errorType"),
                        message = doc.str("message"),
                        stackTrace = doc.str("stackTrace"),
                        appVersion = doc.str("appVersion"),
                        deviceModel = doc.str("deviceModel"),
                        resolved = doc.boolVal("resolved", false)
                    )
                }
            com.example.model.CrashMonitorHelper.countUnresolvedCurrentVersionErrors(
                logs = mappedErrors,
                currentVersionCode = com.example.BuildConfig.VERSION_CODE
            ).toLong()
        }.getOrElse { dailyTotalCrashes }
        val totalCrashes = filteredCurrentVersionCrashes
        val bannerImp = dailyEntries.sumOf { it.bannerImpressions }
        val interstitialImp = dailyEntries.sumOf { it.interstitialImpressions }
        val nativeImp = dailyEntries.sumOf { it.nativeImpressions }

        val crashFreeRatio = when {
            totalActiveSessions > 0L -> {
                val safeSessions = (totalActiveSessions - totalCrashes).coerceAtLeast(0L)
                ((safeSessions.toDouble() / totalActiveSessions.toDouble()) * 100.0).coerceIn(0.0, 100.0)
            }
            totalCrashes == 0L -> 100.0
            else -> 95.0.coerceIn(0.0, 100.0)
        }
        val healthStatus = when {
            crashFreeRatio >= 98.0 -> AppHealthStatus.HEALTHY
            crashFreeRatio >= 93.0 -> AppHealthStatus.WARNING
            else -> AppHealthStatus.CRITICAL
        }

        // 3. Index-free read of revenue_logs; sort in Kotlin
        val revenueLogs = runCatching {
            db.collection("revenue_logs")
                .limit(500)
                .get()
                .await()
                .documents
                .map { doc ->
                    val tsMillis = doc.longVal("timestampMillis", 0L).takeIf { it > 0L }
                        ?: runCatching { doc.getTimestamp("timestamp")?.toDate()?.time ?: 0L }.getOrDefault(0L)
                    RevenueLogEntry(
                        id = doc.id,
                        planId = doc.str("planId"),
                        planName = doc.str("planName"),
                        amountInr = doc.getDouble("amountInr") ?: doc.longVal("amountInr", 0L).toDouble(),
                        uid = doc.str("uid"),
                        orderId = doc.str("orderId"),
                        timestampMillis = tsMillis
                    )
                }
                .sortedByDescending { it.timestampMillis }
        }.getOrElse { err ->
            Log.w("FirebaseSamajRepo", "revenue_logs read fallback: ${err.message}")
            emptyList()
        }

        // Fallback: infer real plan revenue (₹49 / ₹499 / ₹999) for active Blue Tick members not yet in revenue_logs
        val planCatalog = (fallbackPlans + BlueTickPlansCatalog.defaultPlans).distinctBy { it.id }
        fun inferPlanAmountInr(planId: String, planName: String): Pair<String, Double> {
            val pidLower = planId.lowercase()
            val nameLower = planName.lowercase()
            val matchedCatalog = planCatalog.firstOrNull { plan ->
                (planId.isNotBlank() && (plan.id.equals(planId, true) || plan.googlePlayBasePlanId.equals(planId, true))) ||
                    (planName.isNotBlank() && plan.name.equals(planName, true))
            }
            if (matchedCatalog != null && matchedCatalog.priceInr > 0) {
                return matchedCatalog.name to matchedCatalog.priceInr.toDouble()
            }
            return when {
                pidLower.contains("999") || pidLower.contains("year") || nameLower.contains("999") || nameLower.contains("year") || nameLower.contains("वार्षिक") ->
                    (planName.ifBlank { "1 Year Blue Tick" }) to 999.0
                pidLower.contains("499") || pidLower.contains("6_month") || pidLower.contains("6-month") || nameLower.contains("499") || nameLower.contains("6 month") || nameLower.contains("छमाही") ->
                    (planName.ifBlank { "6 Months Blue Tick" }) to 499.0
                else ->
                    (planName.ifBlank { "1 Month Blue Tick" }) to 49.0
            }
        }

        val loggedUids = revenueLogs.map { it.uid }.filter { it.isNotBlank() }.toSet()
        val inferredActiveLogs = activeBlueTickMap.values
            .filter { (uid, _, _) -> uid.isNotBlank() && uid !in loggedUids }
            .map { (uid, planId, planName) ->
                val (resolvedName, amount) = inferPlanAmountInr(planId, planName)
                RevenueLogEntry(
                    id = "active_$uid",
                    planId = planId.ifBlank { "active_blue_tick" },
                    planName = resolvedName,
                    amountInr = amount,
                    uid = uid,
                    orderId = "active_subscription",
                    timestampMillis = nowMs
                )
            }

        val combinedRevenueLogs = (revenueLogs + inferredActiveLogs)
            .sortedByDescending { it.timestampMillis }

        val totalRevenueInr = combinedRevenueLogs.sumOf { it.amountInr }
        var c49 = 0; var t49 = 0.0
        var c499 = 0; var t499 = 0.0
        var c999 = 0; var t999 = 0.0
        var cOther = 0; var tOther = 0.0

        combinedRevenueLogs.forEach { log ->
            val rounded = log.amountInr.toInt()
            val pid = log.planId.lowercase()
            when {
                rounded == 49 || (pid.contains("49") && !pid.contains("499")) -> {
                    c49++; t49 += log.amountInr
                }
                rounded == 499 || pid.contains("499") -> {
                    c499++; t499 += log.amountInr
                }
                rounded == 999 || pid.contains("999") -> {
                    c999++; t999 += log.amountInr
                }
                else -> {
                    cOther++; tOther += log.amountInr
                }
            }
        }

        val breakdown = buildList {
            add(PlanRevenueBreakdown("₹49", c49, t49))
            add(PlanRevenueBreakdown("₹499", c499, t499))
            add(PlanRevenueBreakdown("₹999", c999, t999))
            if (cOther > 0) {
                add(PlanRevenueBreakdown("अन्य", cOther, tOther))
            }
        }

        // 4. Manual Super Admin synced figures & eCPM config
        val manualRecord = runCatching {
            val doc = db.collection("admin_config").document("analytics_manual").get().await()
            if (!doc.exists()) {
                AnalyticsManualRecord()
            } else {
                AnalyticsManualRecord(
                    playStoreTotalInstalls = doc.longVal("playStoreTotalInstalls", 0L),
                    actualAdMobPayoutInr = doc.getDouble("actualAdMobPayoutInr") ?: doc.longVal("actualAdMobPayoutInr", 0L).toDouble(),
                    bannerEcpmInr = doc.getDouble("bannerEcpmInr") ?: 18.0,
                    interstitialEcpmInr = doc.getDouble("interstitialEcpmInr") ?: 120.0,
                    nativeEcpmInr = doc.getDouble("nativeEcpmInr") ?: 45.0,
                    notesHindi = doc.str("notesHindi"),
                    lastUpdatedAtMillis = doc.longVal("lastUpdatedAtMillis", 0L)
                )
            }
        }.getOrElse {
            AnalyticsManualRecord()
        }

        Result.success(
            AppHealthRevenueSnapshot(
                totalRegisteredUsers = totalUsers,
                dailyActiveUsers = dauFromUsers ?: dauFallback,
                weeklyActiveUsers = wauFromUsers ?: wauFallback,
                totalActiveSessionsSum = totalActiveSessions,
                totalNewSignups = totalNewSignups,
                totalCrashCount = totalCrashes,
                crashFreeRatioPercent = crashFreeRatio,
                healthStatus = healthStatus,
                activeBlueTickSubscribers = activeSubscribers,
                totalBlueTickRevenueInr = totalRevenueInr,
                revenueBreakdownByPlan = breakdown,
                recentRevenueLogs = combinedRevenueLogs.take(15),
                bannerImpressions = bannerImp,
                interstitialImpressions = interstitialImp,
                nativeImpressions = nativeImp,
                dailyTrend = dailyEntries.take(7),
                manualRecord = manualRecord,
                lastRefreshedAtMillis = nowMs,
                partialWarning = warnings.takeIf { it.isNotEmpty() }?.joinToString(" • ")
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("FirebaseSamajRepo", "fetchAppHealthRevenueSnapshot failed: ${e.message}", e)
        Result.failure(e)
    }

    suspend fun saveAnalyticsManualRecord(
        record: AnalyticsManualRecord,
        adminUid: String
    ): Result<Unit> = try {
        val now = System.currentTimeMillis()
        db.collection("admin_config").document("analytics_manual").set(
            mapOf(
                "playStoreTotalInstalls" to record.playStoreTotalInstalls.coerceAtLeast(0L),
                "actualAdMobPayoutInr" to record.actualAdMobPayoutInr.coerceAtLeast(0.0),
                "bannerEcpmInr" to record.bannerEcpmInr.coerceAtLeast(0.0),
                "interstitialEcpmInr" to record.interstitialEcpmInr.coerceAtLeast(0.0),
                "nativeEcpmInr" to record.nativeEcpmInr.coerceAtLeast(0.0),
                "notesHindi" to record.notesHindi.trim().take(300),
                "lastUpdatedByUid" to adminUid,
                "lastUpdatedAtMillis" to now,
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("FirebaseSamajRepo", "saveAnalyticsManualRecord failed: ${e.message}", e)
        Result.failure(e)
    }

    // =========================================================================
    // DYNAMIC MODULES / SERVER-DRIVEN OPTION BUILDER (dynamic_modules)
    // =========================================================================
    private fun DocumentSnapshot.toDynamicModule(): DynamicModule? {
        val title = str("title").trim()
        if (title.isBlank()) return null
        val rawFields = get("formFields") as? List<*>
        val fields = rawFields?.mapNotNull { item ->
            (item as? Map<*, *>)?.let { DynamicFormField.fromMap(it) }
        }.orEmpty()
        val rawItems = get("listItems") as? List<*>
        val items = rawItems?.mapNotNull { item ->
            (item as? Map<*, *>)?.let { DynamicListItem.fromMap(it) }
        }.orEmpty()
        return DynamicModule(
            id = str("id").ifBlank { id },
            title = title,
            subtitle = str("subtitle"),
            iconName = str("iconName").ifBlank { "STAR" },
            templateType = DynamicModuleTemplateType.fromRaw(str("templateType")).name,
            isVisible = boolVal("isVisible", true),
            order = longVal("order", 0L).toInt(),
            contentText = str("contentText"),
            targetUrl = str("targetUrl"),
            formFields = fields,
            listItems = items,
            createdAtMillis = longVal("createdAtMillis", 0L)
        )
    }

    fun observeDynamicModules(includeHidden: Boolean = false): Flow<List<DynamicModule>> {
        val query = if (includeHidden) {
            db.collection("dynamic_modules")
        } else {
            // Matches Firestore rule allow list: existing().isVisible == true || isAdmin()
            db.collection("dynamic_modules").whereEqualTo("isVisible", true)
        }
        return query.snapshots()
            .map { snapshot ->
                snapshot.documents
                    .mapNotNull { it.toDynamicModule() }
                    .sortedBy { it.order }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                Log.w("FirebaseSamajRepo", "observeDynamicModules warning: ${e.message}")
                emit(emptyList())
            }
    }

    suspend fun fetchAllDynamicModulesForAdmin(): Result<List<DynamicModule>> = try {
        val docs = db.collection("dynamic_modules").get().await().documents
        val modules = docs.mapNotNull { it.toDynamicModule() }.sortedBy { it.order }
        Result.success(modules)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("FirebaseSamajRepo", "fetchAllDynamicModulesForAdmin failed: ${e.message}", e)
        Result.failure(e)
    }

    suspend fun upsertDynamicModule(
        module: DynamicModule,
        isNew: Boolean
    ): Result<DynamicModule> = try {
        val safeId = module.id.trim()
            .replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .take(64)
            .ifBlank { "mod_${System.currentTimeMillis()}" }
        val normalized = module.copy(id = safeId)
        val payload = normalized.toFirestoreMap(isNew = isNew).toMutableMap()
        payload["updatedAt"] = FieldValue.serverTimestamp()
        if (isNew || normalized.createdAtMillis <= 0L) {
            payload["createdAt"] = FieldValue.serverTimestamp()
        }
        db.collection("dynamic_modules").document(safeId).set(payload, SetOptions.merge()).await()
        Result.success(normalized)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("FirebaseSamajRepo", "upsertDynamicModule failed: ${e.message}", e)
        Result.failure(e)
    }

    suspend fun setDynamicModuleVisibility(
        moduleId: String,
        isVisible: Boolean
    ): Result<Unit> = try {
        db.collection("dynamic_modules").document(moduleId).update(
            mapOf(
                "isVisible" to isVisible,
                "updatedAt" to FieldValue.serverTimestamp(),
                "updatedAtMillis" to System.currentTimeMillis()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("FirebaseSamajRepo", "setDynamicModuleVisibility failed: ${e.message}", e)
        Result.failure(e)
    }

    suspend fun deleteDynamicModule(moduleId: String): Result<Unit> = try {
        db.collection("dynamic_modules").document(moduleId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("FirebaseSamajRepo", "deleteDynamicModule failed: ${e.message}", e)
        Result.failure(e)
    }

    suspend fun submitDynamicModuleForm(
        moduleId: String,
        userId: String,
        userName: String,
        userPhone: String,
        values: Map<String, String>
    ): Result<String> = try {
        val nowMs = System.currentTimeMillis()
        val submissionId = "sub_${nowMs}_${userId.take(6).ifBlank { "usr" }}"
        val sanitizedValues = values
            .filterKeys { it.isNotBlank() }
            .entries
            .take(30)
            .associate { (k, v) -> k.trim().take(80) to v.trim().take(1000) }
        db.collection("dynamic_modules")
            .document(moduleId)
            .collection("submissions")
            .document(submissionId)
            .set(
                mapOf(
                    "id" to submissionId,
                    "moduleId" to moduleId,
                    "userId" to userId,
                    "userName" to userName.trim().take(120),
                    "userPhone" to userPhone.trim().take(32),
                    "values" to sanitizedValues,
                    "submittedAtMillis" to nowMs,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            .await()
        Result.success(submissionId)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("FirebaseSamajRepo", "submitDynamicModuleForm failed: ${e.message}", e)
        Result.failure(e)
    }

    suspend fun fetchDynamicModuleSubmissions(moduleId: String): Result<List<DynamicModuleSubmission>> = try {
        val docs = db.collection("dynamic_modules")
            .document(moduleId)
            .collection("submissions")
            .orderBy("submittedAtMillis", Query.Direction.DESCENDING)
            .limit(200)
            .get()
            .await()
            .documents
        val entries = docs.map { doc ->
            val rawValues = doc.get("values") as? Map<*, *>
            val parsedValues = rawValues?.entries
                ?.mapNotNull { (k, v) ->
                    val key = (k as? String)?.trim().orEmpty()
                    val valStr = v?.toString()?.trim().orEmpty()
                    if (key.isNotBlank()) key to valStr else null
                }
                ?.toMap()
                .orEmpty()
            DynamicModuleSubmission(
                id = doc.id,
                moduleId = doc.str("moduleId").ifBlank { moduleId },
                userId = doc.str("userId"),
                userName = doc.str("userName"),
                userPhone = doc.str("userPhone"),
                values = parsedValues,
                submittedAtMillis = doc.longVal("submittedAtMillis", 0L)
            )
        }
        Result.success(entries)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("FirebaseSamajRepo", "fetchDynamicModuleSubmissions failed: ${e.message}", e)
        Result.failure(e)
    }
}
