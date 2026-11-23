package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.android.play.core.ktx.bytesDownloaded
import com.google.android.play.core.ktx.installStatus
import com.google.android.play.core.ktx.isFlexibleUpdateAllowed
import com.google.android.play.core.ktx.totalBytesToDownload
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PlayInAppUpdateUiState(
    val isChecking: Boolean = false,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val isUpdateDownloaded: Boolean = false,
    val isPromptDismissedForSession: Boolean = false,
    val availableVersionCode: Int? = null,
    val lastStatusNote: String? = null
)

/**
 * Crash-safe Google Play In-App Update (Flexible Flow) controller.
 *
 * - Runs completely non-blocking background downloads via Play Store (`AppUpdateType.FLEXIBLE`).
 * - Never blocks the app when the user taps "Later" / cancels the update prompt.
 * - Never crashes on sideloaded APKs, emulators, Play Store unavailable, or offline errors.
 */
class PlayInAppUpdateController(
    context: Context,
    private val updateResultLauncher: ActivityResultLauncher<IntentSenderRequest>
) {
    companion object {
        private const val TAG = "PlayInAppUpdate"
    }

    private val appUpdateManager: AppUpdateManager? = runCatching {
        AppUpdateManagerFactory.create(context.applicationContext)
    }.onFailure { err ->
        Log.w(TAG, "AppUpdateManager unavailable (non-Play environment): ${err.message}")
    }.getOrNull()

    private val _uiState = MutableStateFlow(PlayInAppUpdateUiState())
    val uiState: StateFlow<PlayInAppUpdateUiState> = _uiState.asStateFlow()

    @Volatile
    private var isListenerRegistered = false

    @Volatile
    private var hasDeclinedFlexiblePromptInSession = false

    private val installStateUpdatedListener = InstallStateUpdatedListener { state ->
        runCatching {
            when (state.installStatus) {
                InstallStatus.PENDING -> {
                    _uiState.update {
                        it.copy(
                            isDownloading = true,
                            isUpdateDownloaded = false,
                            downloadProgress = 0f,
                            lastStatusNote = "अपडेट डाउनलोड प्रारंभ हो रहा है..."
                        )
                    }
                }

                InstallStatus.DOWNLOADING -> {
                    val total = state.totalBytesToDownload
                    val downloaded = state.bytesDownloaded
                    val fraction = if (total > 0L) {
                        (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    _uiState.update {
                        it.copy(
                            isDownloading = true,
                            isUpdateDownloaded = false,
                            downloadProgress = fraction,
                            lastStatusNote = "बैकग्राउंड में अपडेट डाउनलोड हो रहा है..."
                        )
                    }
                }

                InstallStatus.DOWNLOADED -> {
                    _uiState.update {
                        it.copy(
                            isDownloading = false,
                            downloadProgress = 1f,
                            isUpdateDownloaded = true,
                            isPromptDismissedForSession = false,
                            lastStatusNote = "नया अपडेट डाउनलोड हो गया है — रीस्टार्ट के लिए तैयार"
                        )
                    }
                }

                InstallStatus.INSTALLED -> {
                    unregisterListenerSafely()
                    _uiState.update {
                        it.copy(
                            isDownloading = false,
                            isUpdateDownloaded = false,
                            isPromptDismissedForSession = false,
                            lastStatusNote = "ऐप सफलतापूर्वक अपडेट हो गया"
                        )
                    }
                }

                InstallStatus.CANCELED -> {
                    unregisterListenerSafely()
                    hasDeclinedFlexiblePromptInSession = true
                    _uiState.update {
                        it.copy(
                            isDownloading = false,
                            isUpdateDownloaded = false,
                            lastStatusNote = null
                        )
                    }
                }

                InstallStatus.FAILED -> {
                    unregisterListenerSafely()
                    Log.w(TAG, "Flexible update install failed with errorCode=${state.installErrorCode()}")
                    _uiState.update {
                        it.copy(
                            isDownloading = false,
                            isUpdateDownloaded = false,
                            lastStatusNote = null
                        )
                    }
                }

                else -> Unit
            }
        }.onFailure { err ->
            Log.w(TAG, "InstallStateUpdatedListener error ignored safely: ${err.message}")
        }
    }

    /**
     * Checks Google Play for an available Flexible update.
     * Safe to invoke on launch or manually from Settings; never throws or blocks UI.
     */
    fun checkForFlexibleUpdate(
        isManualCheck: Boolean = false,
        onManualCheckResult: ((String) -> Unit)? = null
    ) {
        val manager = appUpdateManager
        if (manager == null) {
            if (isManualCheck) {
                onManualCheckResult?.invoke("गूगल प्ले अपडेट सेवा इस डिवाइस पर उपलब्ध नहीं है।")
            }
            return
        }

        if (!isManualCheck && hasDeclinedFlexiblePromptInSession) {
            onResumeCheck()
            return
        }

        _uiState.update { it.copy(isChecking = true) }

        runCatching {
            manager.appUpdateInfo
                .addOnSuccessListener { appUpdateInfo ->
                    _uiState.update { it.copy(isChecking = false) }
                    runCatching {
                        when {
                            appUpdateInfo.installStatus == InstallStatus.DOWNLOADED -> {
                                _uiState.update {
                                    it.copy(
                                        isDownloading = false,
                                        isUpdateDownloaded = true,
                                        isPromptDismissedForSession = false,
                                        availableVersionCode = appUpdateInfo.availableVersionCode()
                                    )
                                }
                                if (isManualCheck) {
                                    onManualCheckResult?.invoke("नया अपडेट डाउनलोड हो चुका है। इंस्टॉल/रीस्टार्ट के लिए तैयार है।")
                                }
                            }

                            appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                                appUpdateInfo.isFlexibleUpdateAllowed -> {
                                _uiState.update {
                                    it.copy(
                                        availableVersionCode = appUpdateInfo.availableVersionCode(),
                                        isPromptDismissedForSession = false
                                    )
                                }
                                registerListenerSafely()
                                val options = AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
                                val started = manager.startUpdateFlowForResult(
                                    appUpdateInfo,
                                    updateResultLauncher,
                                    options
                                )
                                if (!started) {
                                    Log.w(TAG, "Play flexible update flow did not launch (non-fatal)")
                                }
                            }

                            else -> {
                                if (isManualCheck) {
                                    onManualCheckResult?.invoke("✅ आपका ऐप पहले से नवीनतम संस्करण पर है।")
                                }
                            }
                        }
                    }.onFailure { err ->
                        Log.w(TAG, "Error handling AppUpdateInfo (non-fatal): ${err.message}")
                        if (isManualCheck) {
                            onManualCheckResult?.invoke("अपडेट जाँच पूरी नहीं हो सकी, ऐप सामान्य रूप से चालू है।")
                        }
                    }
                }
                .addOnFailureListener { err ->
                    _uiState.update { it.copy(isChecking = false) }
                    // Expected on sideloaded APKs, debug builds, or devices without Play Store
                    Log.w(TAG, "Play in-app update check skipped safely: ${err.message}")
                    if (isManualCheck) {
                        onManualCheckResult?.invoke("गूगल प्ले स्टोर से अपडेट उपलब्ध नहीं है या ऐप Play Store से इंस्टॉल नहीं है।")
                    }
                }
        }.onFailure { err ->
            _uiState.update { it.copy(isChecking = false) }
            Log.w(TAG, "Play in-app update request threw safely: ${err.message}")
            if (isManualCheck) {
                onManualCheckResult?.invoke("अपडेट सेवा उपलब्ध नहीं है।")
            }
        }
    }

    /**
     * Handles ActivityResult from Google Play Flexible Update prompt.
     * If user taps "No thanks / Later" (RESULT_CANCELED), app continues unblocked.
     */
    fun onUpdateFlowResult(resultCode: Int) {
        when (resultCode) {
            Activity.RESULT_OK -> {
                Log.i(TAG, "User accepted flexible update download in background")
            }

            Activity.RESULT_CANCELED -> {
                // User chose "Later" / dismissed Play prompt — never block the app.
                hasDeclinedFlexiblePromptInSession = true
                unregisterListenerSafely()
                _uiState.update {
                    it.copy(
                        isDownloading = false,
                        isPromptDismissedForSession = true
                    )
                }
                Log.i(TAG, "User selected Later/Cancel on flexible update; continuing app normally")
            }

            else -> {
                unregisterListenerSafely()
                _uiState.update { it.copy(isDownloading = false) }
                Log.w(TAG, "Flexible update flow returned non-OK resultCode=$resultCode; continuing normally")
            }
        }
    }

    /**
     * Re-checks on Activity.onResume() whether a background Flexible download completed
     * while the app was backgrounded, and surfaces the install/restart banner if needed.
     */
    fun onResumeCheck() {
        val manager = appUpdateManager ?: return
        runCatching {
            manager.appUpdateInfo
                .addOnSuccessListener { appUpdateInfo ->
                    runCatching {
                        if (appUpdateInfo.installStatus == InstallStatus.DOWNLOADED) {
                            _uiState.update { state ->
                                state.copy(
                                    isDownloading = false,
                                    downloadProgress = 1f,
                                    isUpdateDownloaded = true,
                                    availableVersionCode = appUpdateInfo.availableVersionCode()
                                )
                            }
                        }
                    }
                }
                .addOnFailureListener { err ->
                    Log.w(TAG, "onResume Play update check ignored safely: ${err.message}")
                }
        }.onFailure { err ->
            Log.w(TAG, "onResume Play update check failed safely: ${err.message}")
        }
    }

    /**
     * Triggers Google Play to install the already-downloaded Flexible update and restart the app.
     */
    fun completeDownloadedUpdate() {
        val manager = appUpdateManager ?: return
        runCatching {
            manager.completeUpdate()
                .addOnFailureListener { err ->
                    Log.w(TAG, "completeUpdate failed safely: ${err.message}")
                    _uiState.update { it.copy(isPromptDismissedForSession = true) }
                }
        }.onFailure { err ->
            Log.w(TAG, "completeUpdate threw safely: ${err.message}")
            _uiState.update { it.copy(isPromptDismissedForSession = true) }
        }
    }

    /**
     * User tapped "Later" on the ready-to-install banner — dismisses prompt without blocking app usage.
     */
    fun dismissInstallPromptForLater() {
        hasDeclinedFlexiblePromptInSession = true
        _uiState.update { it.copy(isPromptDismissedForSession = true) }
    }

    fun release() {
        unregisterListenerSafely()
    }

    private fun registerListenerSafely() {
        if (isListenerRegistered) return
        val manager = appUpdateManager ?: return
        runCatching {
            manager.registerListener(installStateUpdatedListener)
            isListenerRegistered = true
        }.onFailure { err ->
            Log.w(TAG, "Failed to register install listener safely: ${err.message}")
        }
    }

    private fun unregisterListenerSafely() {
        if (!isListenerRegistered) return
        val manager = appUpdateManager ?: return
        runCatching {
            manager.unregisterListener(installStateUpdatedListener)
        }.onFailure { err ->
            Log.w(TAG, "Failed to unregister install listener safely: ${err.message}")
        }
        isListenerRegistered = false
    }
}

/**
 * Non-blocking bottom-floating UI banner for Google Play Flexible In-App Updates.
 * Shows compact download progress during background download, and a clear
 * "Later" / "Install & Restart" prompt once `InstallStatus.DOWNLOADED` is reached.
 */
@Composable
fun PlayFlexibleUpdateOverlayBanner(
    state: PlayInAppUpdateUiState,
    onLaterClick: () -> Unit,
    onInstallAndRestartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val showDownloadedPrompt = state.isUpdateDownloaded && !state.isPromptDismissedForSession
    val showDownloadingPill = state.isDownloading && !showDownloadedPrompt

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = showDownloadingPill,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 })
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DeepMaroon.copy(alpha = 0.96f),
                border = BorderStroke(1.2.dp, HeritageGold),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("play_update_downloading_banner")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDownload,
                            contentDescription = "अपडेट डाउनलोड हो रहा है",
                            tint = BrightGold,
                            modifier = Modifier.size(18.dp)
                        )
                        val percent = (state.downloadProgress * 100).toInt().coerceIn(0, 100)
                        Text(
                            text = if (percent > 0) {
                                "नया ऐप अपडेट डाउनलोड हो रहा है ($percent%) — आप ऐप का उपयोग जारी रख सकते हैं"
                            } else {
                                "नया ऐप अपडेट बैकग्राउंड में डाउनलोड हो रहा है..."
                            },
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (state.downloadProgress > 0f) {
                        LinearProgressIndicator(
                            progress = { state.downloadProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = BrightGold,
                            trackColor = Color.White.copy(alpha = 0.25f)
                        )
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = BrightGold,
                            trackColor = Color.White.copy(alpha = 0.25f)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showDownloadedPrompt,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it })
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(1.8.dp, HeritageGold),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("play_update_ready_banner")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, BrightGold),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.SystemUpdate,
                                    contentDescription = "Update Ready",
                                    tint = BrightGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "नया अपडेट तैयार है (Update Ready)",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "नवीनतम सुविधाएँ लागू करने के लिए ऐप इंस्टॉल व रीस्टार्ट करें।",
                                color = SoftGoldCream,
                                fontSize = 11.5.sp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onLaterClick,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, HeritageGold),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("play_update_later_button")
                        ) {
                            Text(
                                text = "बाद में (Later)",
                                color = RoyalMaroon,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        Button(
                            onClick = onInstallAndRestartClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1.35f)
                                .heightIn(min = 48.dp)
                                .testTag("play_update_restart_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "इंस्टॉल / रीस्टार्ट करें",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
