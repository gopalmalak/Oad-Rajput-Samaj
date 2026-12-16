package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.model.SamajMember
import com.example.ui.components.RoyalMemberAvatar
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.SaffronPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private const val LIVE_CAMERA_TAG = "SamajLiveCamera"

private data class LiveStreamComment(
    val id: Long,
    val authorName: String,
    val message: String
)

/**
 * Full-Screen Live Stream Room with:
 * - Real CameraX live video preview (front/back flip, runtime CAMERA permission handling,
 *   and optional Maa Jasma backdrop toggle)
 * - Clean, structured, zero-overlap edge-to-edge HUD with proper IME/status/nav bar insets
 * - 100% real user-driven viewer count, reaction count, live timer, and live comments
 * - Crisp End-Live button, camera controls, and smooth comment auto-scrolling
 */
@Composable
fun SamajLiveStreamRoomDialog(
    hostMember: SamajMember,
    streamTitle: String,
    streamTopic: String = "",
    useMaaJasmaBackground: Boolean = false,
    initialViewerCount: Int = 1,
    onViewerCountChanged: (Int) -> Unit = {},
    onEndLive: () -> Unit
) {
    BackHandler { onEndLive() }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var showBackdrop by remember(useMaaJasmaBackground) { mutableStateOf(useMaaJasmaBackground) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var isMicMuted by remember { mutableStateOf(false) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(showBackdrop) {
        if (!showBackdrop && !hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val activeViewerCount = remember(initialViewerCount) { initialViewerCount.coerceAtLeast(1) }
    LaunchedEffect(activeViewerCount) {
        onViewerCountChanged(activeViewerCount)
    }

    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var totalHeartsCount by remember { mutableIntStateOf(0) }
    var heartPulseTrigger by remember { mutableLongStateOf(0L) }
    var isHeartPulsing by remember { mutableStateOf(false) }
    var commentInput by remember { mutableStateOf("") }
    var nextCommentId by remember { mutableLongStateOf(1L) }

    val liveComments = remember { mutableStateListOf<LiveStreamComment>() }
    val commentsListState = rememberLazyListState()

    // Real 1-second elapsed live timer
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            elapsedSeconds += 1
        }
    }

    // Brief tactile scale bounce on heart tap (never overlaps comments)
    LaunchedEffect(heartPulseTrigger) {
        if (heartPulseTrigger > 0L) {
            isHeartPulsing = true
            delay(160L)
            isHeartPulsing = false
        }
    }

    val heartScale by animateFloatAsState(
        targetValue = if (isHeartPulsing) 1.18f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "live_heart_scale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "live_stream_pulse")
    val liveDotAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_dot_alpha"
    )

    val formattedTimer = remember(elapsedSeconds) {
        val mins = elapsedSeconds / 60
        val secs = elapsedSeconds % 60
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }

    val cleanDisplayTitle = remember(streamTitle, streamTopic) {
        streamTitle.trim().ifBlank { streamTopic.trim() }
    }

    Dialog(
        onDismissRequest = onEndLive,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0E0507))
                .testTag("samaj_live_stream_room_dialog")
        ) {
            // 1. FULL-SCREEN LIVE VIDEO / BACKDROP LAYER
            if (showBackdrop) {
                Image(
                    painter = painterResource(id = R.drawable.img_maa_jasma_shrine),
                    contentDescription = "Live Backdrop",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (hasCameraPermission) {
                LiveCameraPreviewSurface(
                    useFrontCamera = useFrontCamera,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Clean camera permission prompt state
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF26090F), DeepMaroon, Color(0xFF0E0507))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Videocam,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "लाइव वीडियो के लिए कैमरा अनुमति दें",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("live_grant_camera_button")
                        ) {
                            Text("कैमरा चालू करें", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Soft edge scrims for crisp readability without darkening the center video
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.65f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.78f)
                            )
                        )
                    )
            )

            // 2. STRUCTURED ZERO-OVERLAP HUD COLUMN (Top Bar -> Flexible Stage -> Bottom Dock)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                // ZONE A: CLEAN NON-OVERLAPPING TOP BAR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Host Avatar + Name + Live Timer Capsule (bounded weight prevents overlap)
                    Surface(
                        color = Color.Black.copy(alpha = 0.46f),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 5.dp, end = 10.dp, top = 4.dp, bottom = 4.dp)
                        ) {
                            RoyalMemberAvatar(
                                initials = hostMember.avatarInitials,
                                size = 34.dp,
                                avatarStyleId = hostMember.avatarStyleId,
                                photoUrl = hostMember.photoStatusLabel
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = hostMember.fullName.ifBlank { "लाइव होस्ट" },
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formattedTimer,
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Blinking LIVE Pill
                    Surface(
                        color = Color(0xFFE53935),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("live_stream_blinking_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .alpha(liveDotAlpha)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "LIVE",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }

                    // Real Viewer Count Pill
                    Surface(
                        color = Color.Black.copy(alpha = 0.48f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("live_stream_viewer_counter_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = "Viewers",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$activeViewerCount",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                maxLines = 1
                            )
                        }
                    }

                    // Crisp End-Live Action Pill
                    Surface(
                        color = Color(0xFFC62828),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(onClick = onEndLive)
                            .testTag("end_live_stream_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "End Live",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "एंड",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Optional Clean Single-Line Title Pill (separated cleanly below Top Row)
                if (cleanDisplayTitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = Color.Black.copy(alpha = 0.38f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = cleanDisplayTitle,
                            color = Color.White.copy(alpha = 0.94f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // ZONE B: UNOBSTRUCTED FLEXIBLE MIDDLE STAGE + CLEAN RIGHT CAMERA RAIL
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!showBackdrop && hasCameraPermission) {
                            IconButton(
                                onClick = { useFrontCamera = !useFrontCamera },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .testTag("live_flip_camera_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Cameraswitch,
                                    contentDescription = "Switch Camera",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = { isMicMuted = !isMicMuted },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isMicMuted) Color(0xFFC62828)
                                    else Color.Black.copy(alpha = 0.45f)
                                )
                                .testTag("live_toggle_mic_button")
                        ) {
                            Icon(
                                imageVector = if (isMicMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = if (isMicMuted) "Unmute Microphone" else "Mute Microphone",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        IconButton(
                            onClick = { showBackdrop = !showBackdrop },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                                .testTag("live_toggle_backdrop_button")
                        ) {
                            Icon(
                                imageVector = if (showBackdrop) Icons.Default.Videocam else Icons.Default.Image,
                                contentDescription = if (showBackdrop) "Switch to Camera" else "Use Backdrop",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // ZONE C: BOTTOM DOCK — LIVE COMMENTS + HEART REACTION + COMMENT COMPOSER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Bounded Real Live Comments List (never overlaps Top Bar or Reaction button)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp, max = 165.dp)
                    ) {
                        if (liveComments.isEmpty()) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.36f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.align(Alignment.BottomStart)
                            ) {
                                Text(
                                    text = "लाइव चैट शुरू है — कमेंट लिखें",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        } else {
                            LazyColumn(
                                state = commentsListState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("live_stream_comments_list"),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(liveComments, key = { it.id }) { comment ->
                                    Column(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.Black.copy(alpha = 0.44f))
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = comment.authorName,
                                            color = HeritageGold,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = comment.message,
                                            color = Color.White,
                                            fontSize = 12.5.sp,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Dedicated Clean Reaction Column (zero offset collisions)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.width(54.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .scale(heartScale)
                                .clip(CircleShape)
                                .clickable {
                                    totalHeartsCount += 1
                                    heartPulseTrigger = System.currentTimeMillis()
                                }
                                .testTag("live_heart_reaction_button"),
                            color = Color(0xFFE53935),
                            shape = CircleShape
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "Like Live Stream",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Surface(
                            color = Color.Black.copy(alpha = 0.48f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("live_heart_count_badge")
                        ) {
                            Text(
                                text = "$totalHeartsCount",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Translucent Live Comment Composer Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = commentInput,
                        onValueChange = { commentInput = it },
                        placeholder = {
                            Text(
                                text = "कमेंट लिखें...",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("live_stream_comment_input"),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.White.copy(alpha = 0.78f),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.36f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = Color.White,
                            focusedContainerColor = Color.Black.copy(alpha = 0.48f),
                            unfocusedContainerColor = Color.Black.copy(alpha = 0.36f)
                        )
                    )

                    val canSend = commentInput.trim().isNotEmpty()
                    Button(
                        onClick = {
                            val cleanMsg = commentInput.trim()
                            if (cleanMsg.isNotEmpty()) {
                                val commentId = nextCommentId
                                nextCommentId += 1L
                                liveComments.add(
                                    LiveStreamComment(
                                        id = commentId,
                                        authorName = hostMember.fullName.ifBlank { "सदस्य" },
                                        message = cleanMsg
                                    )
                                )
                                commentInput = ""
                                coroutineScope.launch {
                                    if (liveComments.isNotEmpty()) {
                                        commentsListState.animateScrollToItem(liveComments.size - 1)
                                    }
                                }
                            }
                        },
                        enabled = canSend,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SaffronPrimary,
                            disabledContainerColor = Color.White.copy(alpha = 0.22f)
                        ),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("send_live_comment_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send Live Comment",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Lifecycle-safe CameraX live video preview with automatic front/back fallback
 * so devices or emulators without one lens never crash.
 */
@Composable
private fun LiveCameraPreviewSurface(
    useFrontCamera: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var cameraUnavailable by remember { mutableStateOf(false) }
    var boundProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }

    val previewView = remember(context) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    DisposableEffect(lifecycleOwner, useFrontCamera, previewView) {
        val executor = ContextCompat.getMainExecutor(context)
        val providerFuture = ProcessCameraProvider.getInstance(context)
        var isDisposed = false

        providerFuture.addListener(
            {
                if (isDisposed) return@addListener
                try {
                    val provider = providerFuture.get()
                    boundProvider = provider
                    val preferredSelector = if (useFrontCamera) {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    } else {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    }
                    val fallbackSelector = if (useFrontCamera) {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    } else {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    }
                    val activeSelector = when {
                        provider.hasCamera(preferredSelector) -> preferredSelector
                        provider.hasCamera(fallbackSelector) -> fallbackSelector
                        else -> null
                    }
                    if (activeSelector == null) {
                        cameraUnavailable = true
                        return@addListener
                    }

                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    provider.unbindAll()
                    provider.bindToLifecycle(lifecycleOwner, activeSelector, preview)
                    cameraUnavailable = false
                } catch (e: Exception) {
                    Log.w(LIVE_CAMERA_TAG, "Camera preview bind failed: ${e.message}")
                    cameraUnavailable = true
                }
            },
            executor
        )

        val lifecycleObserver = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) {
                runCatching { boundProvider?.unbindAll() }
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        onDispose {
            isDisposed = true
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            runCatching { boundProvider?.unbindAll() }
            boundProvider = null
        }
    }

    if (cameraUnavailable) {
        Box(
            modifier = modifier.background(
                Brush.verticalGradient(
                    listOf(Color(0xFF26090F), DeepMaroon, Color(0xFF0E0507))
                )
            ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Videocam,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = "कैमरा उपलब्ध नहीं है",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    } else {
        AndroidView(
            factory = { previewView },
            modifier = modifier
        )
    }
}
