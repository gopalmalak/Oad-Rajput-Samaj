package com.example.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Real online music track metadata & HTTPS audio stream URL fetched live from the iTunes Search API.
 */
data class OnlineMusicTrack(
    val id: String,
    val title: String,
    val artist: String,
    val album: String = "",
    val artworkUrl: String = "",
    val previewUrl: String = "",
    val durationMillis: Long = 30_000L
) {
    val displayLabel: String
        get() = if (artist.isNotBlank()) "$title • $artist" else title

    val formattedDuration: String
        get() {
            val totalSecs = (durationMillis / 1000L).coerceAtLeast(1L)
            val mins = totalSecs / 60L
            val secs = totalSecs % 60L
            return String.format("%d:%02d", mins, secs)
        }
}

enum class TrendingMusicCategory(
    val id: String,
    val labelHindi: String,
    val searchQuery: String
) {
    TOP_TRENDING("TOP_TRENDING", "🔥 Top Trending", "bollywood top hits hindi"),
    RAJASTHANI("RAJASTHANI", "🚩 राजस्थानी", "rajasthani folk song"),
    DEVOTIONAL("DEVOTIONAL", "🙏 भक्ति / भजन", "mata bhajan aarti hindi"),
    BOLLYWOOD("BOLLYWOOD", "🎶 बॉलीवुड", "arijit singh hindi songs"),
    PUNJABI("PUNJABI", "🥁 पंजाबी / जोश", "punjabi trending songs")
}

/**
 * Live online music search & Top Trending catalog backed by the public HTTPS iTunes Search API (India).
 * Streams tracks directly over HTTPS without requiring users to download audio files to their device.
 */
object OnlineMusicRepository {
    private const val TAG = "OnlineMusicRepository"
    private const val ITUNES_SEARCH_BASE = "https://itunes.apple.com/search"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .callTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val categoryCache = ConcurrentHashMap<String, List<OnlineMusicTrack>>()

    fun clearCache() {
        categoryCache.clear()
    }

    suspend fun fetchTrendingTracks(
        category: TrendingMusicCategory = TrendingMusicCategory.TOP_TRENDING,
        forceRefresh: Boolean = false
    ): Result<List<OnlineMusicTrack>> {
        if (!forceRefresh) {
            categoryCache[category.id]?.takeIf { it.isNotEmpty() }?.let { cached ->
                return Result.success(cached)
            }
        }
        val result = queryItunesMusic(category.searchQuery, limit = 25)
        result.onSuccess { tracks ->
            if (tracks.isNotEmpty()) {
                categoryCache[category.id] = tracks
            }
        }
        return result
    }

    suspend fun searchTracks(query: String): Result<List<OnlineMusicTrack>> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) {
            return fetchTrendingTracks(TrendingMusicCategory.TOP_TRENDING)
        }
        return queryItunesMusic(trimmed, limit = 30)
    }

    private suspend fun queryItunesMusic(
        term: String,
        limit: Int
    ): Result<List<OnlineMusicTrack>> = withContext(Dispatchers.IO) {
        try {
            val encodedTerm = URLEncoder.encode(term, "UTF-8")
            val url = "$ITUNES_SEARCH_BASE?term=$encodedTerm&country=IN&media=music&entity=song&limit=$limit"
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", "OadRajputSamaj-Android/1.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("म्यूज़िक सर्वर त्रुटि (${response.code})। कृपया पुनः प्रयास करें।")
                    )
                }
                val bodyStr = response.body?.string().orEmpty()
                if (bodyStr.isBlank()) {
                    return@withContext Result.success(emptyList())
                }
                val root = JSONObject(bodyStr)
                val results = root.optJSONArray("results") ?: return@withContext Result.success(emptyList())
                val seenIds = HashSet<String>()
                val tracks = ArrayList<OnlineMusicTrack>(results.length())
                for (i in 0 until results.length()) {
                    val item = results.optJSONObject(i) ?: continue
                    val previewUrl = item.optString("previewUrl", "").trim()
                    if (!previewUrl.startsWith("https://", ignoreCase = true) &&
                        !previewUrl.startsWith("http://", ignoreCase = true)
                    ) {
                        continue
                    }
                    val trackId = item.optLong("trackId", 0L).takeIf { it > 0L }?.toString()
                        ?: "${item.optString("trackName")}_${item.optString("artistName")}_$i"
                    if (!seenIds.add(trackId)) continue

                    val trackName = item.optString("trackName", "").trim()
                    val artistName = item.optString("artistName", "").trim()
                    if (trackName.isBlank()) continue

                    val artworkRaw = item.optString("artworkUrl100", "")
                        .ifBlank { item.optString("artworkUrl60", "") }
                        .trim()
                    val albumName = item.optString("collectionName", "").trim()
                    val durationMs = item.optLong("trackTimeMillis", 30_000L).coerceAtLeast(1_000L)

                    tracks.add(
                        OnlineMusicTrack(
                            id = trackId,
                            title = trackName,
                            artist = artistName,
                            album = albumName,
                            artworkUrl = artworkRaw,
                            previewUrl = previewUrl,
                            durationMillis = durationMs
                        )
                    )
                }
                Result.success(tracks)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Music search failed for '$term': ${e.message}")
            Result.failure(
                IllegalStateException("इंटरनेट से गाने लोड नहीं हो सके। कृपया नेटवर्क जाँचें।")
            )
        }
    }
}
