package com.example.ui.components

import android.net.Uri
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import coil.compose.AsyncImage
import com.example.data.OnlineMusicRepository
import com.example.data.OnlineMusicTrack
import com.example.data.TrendingMusicCategory
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.PrivacyGreen
import com.example.ui.theme.SaffronPrimary
import kotlinx.coroutines.delay

/**
 * Headless Media3 ExoPlayer audio streamer for Reel, Story, and Preview music playback.
 * Streams HTTPS audio directly without downloading files to device storage, loops seamlessly,
 * and cleans up resources immediately on dispose.
 */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun BackgroundMusicStreamPlayer(
    audioUrl: String,
    isPlaying: Boolean,
    isMuted: Boolean = false,
    loop: Boolean = true,
    onPlaybackError: (() -> Unit)? = null
) {
    val cleanUrl = audioUrl.trim()
    if (cleanUrl.isBlank()) return

    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var exoPlayer by remember(cleanUrl) { mutableStateOf<ExoPlayer?>(null) }
    var isLifecycleActive by remember { mutableStateOf(true) }

    DisposableEffect(cleanUrl) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                Log.w("BackgroundMusicStream", "Music stream error: ${error.message}")
                onPlaybackError?.invoke()
            }
        }
        val player = runCatching {
            val loadControl = androidx.media3.exoplayer.DefaultLoadControl.Builder()
                .setBufferDurationsMs(2_000, 6_000, 800, 1_500)
                .setTargetBufferBytes(1 * 1024 * 1024)
                .setPrioritizeTimeOverSizeThresholds(false)
                .build()
            ExoPlayer.Builder(context.applicationContext)
                .setLoadControl(loadControl)
                .build()
                .apply {
                    setMediaItem(MediaItem.fromUri(Uri.parse(cleanUrl)))
                    repeatMode = if (loop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
                    playWhenReady = isPlaying && isLifecycleActive
                    volume = if (isMuted) 0f else 1f
                    addListener(listener)
                    prepare()
                }
        }.getOrNull()
        exoPlayer = player

        onDispose {
            runCatching {
                player?.removeListener(listener)
                player?.stop()
                player?.release()
            }
            exoPlayer = null
        }
    }

    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> {
                    isLifecycleActive = true
                    if (cleanUrl.isNotBlank() && isPlaying) {
                        runCatching {
                            if (exoPlayer?.playbackState == Player.STATE_IDLE) {
                                exoPlayer?.prepare()
                            }
                        }
                    }
                }
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> {
                    isLifecycleActive = false
                    runCatching { exoPlayer?.pause() }
                }
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> {
                    isLifecycleActive = false
                    runCatching {
                        exoPlayer?.pause()
                        exoPlayer?.stop()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(isPlaying, isLifecycleActive, exoPlayer) {
        val active = isPlaying && isLifecycleActive
        exoPlayer?.playWhenReady = active
        if (!active) {
            runCatching { exoPlayer?.pause() }
        }
    }

    LaunchedEffect(isMuted, exoPlayer) {
        exoPlayer?.volume = if (isMuted) 0f else 1f
    }
}

/**
 * Compact floating Instagram-style Music Pill displaying album art, song title, artist,
 * and an optional interactive mute/unmute or remove toggle.
 */
@Composable
fun AttachedMusicBadgePill(
    trackName: String,
    artistName: String,
    artworkUrl: String = "",
    isMuted: Boolean = false,
    onToggleMute: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (trackName.isBlank()) return
    val displayTitle = if (artistName.isNotBlank() && !trackName.contains(artistName, ignoreCase = true)) {
        "$trackName • $artistName"
    } else {
        trackName
    }

    Surface(
        color = Color.Black.copy(alpha = 0.62f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.48f)),
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable { onClick() } else Modifier
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(SaffronPrimary, DeepMaroon))),
                contentAlignment = Alignment.Center
            ) {
                if (artworkUrl.isNotBlank()) {
                    val context = LocalContext.current
                    val artRequest = remember(artworkUrl) {
                        buildBoundedImageRequest(context, artworkUrl, maxWidthPx = 96, maxHeightPx = 96)
                    }
                    AsyncImage(
                        model = artRequest,
                        contentDescription = trackName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = BrightGold,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Text(
                text = displayTitle,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )

            if (onToggleMute != null) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable { onToggleMute() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (isMuted) "Unmute Music" else "Mute Music",
                        tint = if (isMuted) Color(0xFFFF8A80) else BrightGold,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            if (onRemove != null) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable { onRemove() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove Music",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

/**
 * Instagram-style Full Music Picker Dialog with:
 * - Real-time Search Bar (search by song name or artist)
 * - "Top Trending Music" ready catalog + genre filter tabs
 * - Live in-row Audio Streaming Preview (ExoPlayer, zero download needed)
 * - One-tap Attach to Reel or Story
 */
@Composable
fun InstagramMusicPickerDialog(
    selectedPreviewUrl: String,
    selectedTrackName: String,
    onSelectTrack: (OnlineMusicTrack) -> Unit,
    onClearMusic: () -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(TrendingMusicCategory.TOP_TRENDING) }
    var tracks by remember { mutableStateOf<List<OnlineMusicTrack>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var retryNonce by remember { mutableStateOf(0) }
    var auditioningTrackId by remember { mutableStateOf<String?>(null) }
    var auditioningUrl by remember { mutableStateOf("") }

    // Stream live audio audition when user taps play on any track row
    BackgroundMusicStreamPlayer(
        audioUrl = auditioningUrl,
        isPlaying = auditioningTrackId != null && auditioningUrl.isNotBlank(),
        isMuted = false,
        loop = true,
        onPlaybackError = {
            auditioningTrackId = null
            auditioningUrl = ""
        }
    )

    // Load Top Trending or Search Results live from iTunes Search API
    LaunchedEffect(searchQuery, selectedCategory, retryNonce) {
        isLoading = true
        errorMessage = null
        if (searchQuery.isNotBlank()) {
            delay(350L) // Debounce user typing
            OnlineMusicRepository.searchTracks(searchQuery)
                .onSuccess { list ->
                    tracks = list
                    isLoading = false
                }
                .onFailure { err ->
                    errorMessage = err.message ?: "गाने लोड नहीं हो सके।"
                    isLoading = false
                }
        } else {
            OnlineMusicRepository.fetchTrendingTracks(
                category = selectedCategory,
                forceRefresh = retryNonce > 0
            ).onSuccess { list ->
                tracks = list
                isLoading = false
            }.onFailure { err ->
                errorMessage = err.message ?: "ट्रेंडिंग गाने लोड नहीं हो सके।"
                isLoading = false
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            auditioningTrackId = null
            auditioningUrl = ""
            OnlineMusicRepository.clearCache()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
            color = Color(0xFF14080B),
            border = BorderStroke(1.2.dp, HeritageGold.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.86f)
                .testTag("instagram_music_picker_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(SaffronPrimary, BrightGold))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "म्यूज़िक चुनें",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp
                            )
                            Text(
                                text = "सीधे स्ट्रीम करें • डाउनलोड की ज़रूरत नहीं",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_music_picker_btn")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Bar (Song / Artist name)
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "गाने या कलाकार (Artist) का नाम खोजें...",
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search Music",
                            tint = BrightGold
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear Search", tint = Color.White.copy(alpha = 0.7f))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold.copy(alpha = 0.4f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF231015),
                        unfocusedContainerColor = Color(0xFF1D0C10)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("music_search_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Top Trending & Genre Category Pills (shown when search box is empty)
                if (searchQuery.isBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TrendingMusicCategory.entries.forEach { cat ->
                            val isSelected = selectedCategory == cat
                            Surface(
                                color = if (isSelected) SaffronPrimary else Color(0xFF241116),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) BrightGold else HeritageGold.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier
                                    .clickable {
                                        selectedCategory = cat
                                        auditioningTrackId = null
                                        auditioningUrl = ""
                                    }
                                    .testTag("music_cat_${cat.id}")
                            ) {
                                Text(
                                    text = cat.labelHindi,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Currently Attached Music Strip with Remove option
                if (selectedPreviewUrl.isNotBlank() && selectedTrackName.isNotBlank()) {
                    Surface(
                        color = Color(0xFF1D3324),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PrivacyGreen.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color(0xFF69F0AE),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "जुड़ा हुआ: $selectedTrackName",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "हटाएं",
                                color = Color(0xFFFF8A80),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        auditioningTrackId = null
                                        auditioningUrl = ""
                                        onClearMusic()
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Section Label
                Text(
                    text = if (searchQuery.isNotBlank()) {
                        "खोज परिणाम: \"$searchQuery\""
                    } else {
                        "Top Trending Music • ${selectedCategory.labelHindi}"
                    },
                    color = BrightGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Results Area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when {
                        isLoading -> {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(color = SaffronPrimary, strokeWidth = 2.8.dp)
                                Text(
                                    text = "ऑनलाइन गाने लोड हो रहे हैं...",
                                    color = Color.White.copy(alpha = 0.75f),
                                    fontSize = 12.5.sp
                                )
                            }
                        }

                        errorMessage != null -> {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = errorMessage ?: "गाने लोड नहीं हो सके।",
                                    color = Color(0xFFFFAB91),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Button(
                                    onClick = { retryNonce++ },
                                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("पुनः प्रयास करें", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        tracks.isEmpty() -> {
                            Text(
                                text = "इस नाम से कोई गाना नहीं मिला। कृपया दूसरा नाम या कलाकार खोजें।",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(16.dp)
                            )
                        }

                        else -> {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 12.dp),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("music_tracks_list")
                            ) {
                                items(tracks, key = { it.id }) { track ->
                                    val isAuditioning = auditioningTrackId == track.id
                                    val isAttached = selectedPreviewUrl == track.previewUrl && selectedPreviewUrl.isNotBlank()
                                    _OnlineMusicTrackRow(
                                        track = track,
                                        isAuditioning = isAuditioning,
                                        isAttached = isAttached,
                                        onTogglePlay = {
                                            if (isAuditioning) {
                                                auditioningTrackId = null
                                                auditioningUrl = ""
                                            } else {
                                                auditioningTrackId = track.id
                                                auditioningUrl = track.previewUrl
                                            }
                                        },
                                        onSelect = {
                                            auditioningTrackId = null
                                            auditioningUrl = ""
                                            onSelectTrack(track)
                                            onDismiss()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun _OnlineMusicTrackRow(
    track: OnlineMusicTrack,
    isAuditioning: Boolean,
    isAttached: Boolean,
    onTogglePlay: () -> Unit,
    onSelect: () -> Unit
) {
    Surface(
        color = if (isAttached) Color(0xFF281A12) else Color(0xFF1E0E12),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isAttached || isAuditioning) 1.4.dp else 0.8.dp,
            color = when {
                isAttached -> BrightGold
                isAuditioning -> SaffronPrimary
                else -> Color.White.copy(alpha = 0.12f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onTogglePlay() }
            .testTag("music_track_row_${track.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Album Artwork + Live Play/Pause Overlay
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF2E141B))
                    .border(
                        1.dp,
                        if (isAuditioning) BrightGold else Color.Transparent,
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (track.artworkUrl.isNotBlank()) {
                    val context = LocalContext.current
                    val rowArtRequest = remember(track.artworkUrl) {
                        buildBoundedImageRequest(context, track.artworkUrl, maxWidthPx = 160, maxHeightPx = 160)
                    }
                    AsyncImage(
                        model = rowArtRequest,
                        contentDescription = track.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = if (isAuditioning) 0.48f else 0.28f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isAuditioning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isAuditioning) "Pause Preview" else "Play Preview",
                        tint = if (isAuditioning) BrightGold else Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Track Title + Artist Name + Duration
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = track.title,
                    color = if (isAuditioning) BrightGold else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOf(track.artist, track.formattedDuration)
                        .filter { it.isNotBlank() }
                        .joinToString(" • "),
                    color = Color.White.copy(alpha = 0.68f),
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isAuditioning) {
                    Text(
                        text = "▶ लाइव प्रीव्यू चल रहा है...",
                        color = Color(0xFF69F0AE),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Attach / Select Button
            Surface(
                color = if (isAttached) PrivacyGreen else SaffronPrimary,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .clickable { onSelect() }
                    .testTag("select_music_track_btn_${track.id}")
            ) {
                Text(
                    text = if (isAttached) "चुना ✓" else "जोड़ें",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                )
            }
        }
    }
}
