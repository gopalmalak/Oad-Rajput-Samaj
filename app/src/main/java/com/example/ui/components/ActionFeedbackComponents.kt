package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val RoyalMaroonDark = Color(0xFF5C1D24)
val HeritageGold = Color(0xFFD4AF37)
val SuccessGreen = Color(0xFF2E7D32)
val ErrorRed = Color(0xFFC62828)

/**
 * Reusable Action Feedback State holder for save/submit/upload operations.
 */
class ActionFeedbackState {
    var isSaving by mutableStateOf(false)
        private set
    var loadingText by mutableStateOf("सेव हो रहा है...")
        private set
    var successMessage by mutableStateOf<String?>(null)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun startLoading(text: String = "सेव हो रहा है...") {
        isSaving = true
        loadingText = text
        successMessage = null
        errorMessage = null
    }

    fun onSuccess(msg: String = "सफलतापूर्वक सेव हो गया ✅") {
        isSaving = false
        successMessage = msg
        errorMessage = null
    }

    fun onError(err: String = "सेव नहीं हो सका, कृपया फिर प्रयास करें") {
        isSaving = false
        successMessage = null
        errorMessage = err
    }

    fun reset() {
        isSaving = false
        successMessage = null
        errorMessage = null
    }
}

@Composable
fun rememberActionFeedbackState(): ActionFeedbackState {
    return remember { ActionFeedbackState() }
}

/**
 * Reusable Loading Overlay for blocking screen interactions during save/submit.
 */
@Composable
fun ActionLoadingOverlay(
    isSaving: Boolean,
    loadingText: String = "सेव हो रहा है..."
) {
    if (isSaving) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(
                        color = HeritageGold,
                        modifier = Modifier.size(32.dp),
                        strokeWidth = 3.dp
                    )
                    Text(
                        text = loadingText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroonDark
                        )
                    )
                }
            }
        }
    }
}

/**
 * Reusable Toast/Snackbar Feedback effect for showing success or error messages.
 */
@Composable
fun ActionFeedbackHandler(
    successMessage: String?,
    errorMessage: String?,
    onDismiss: () -> Unit = {}
) {
    val context = LocalContext.current
    LaunchedEffect(successMessage) {
        successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            delay(2000)
            onDismiss()
        }
    }
    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            delay(3000)
            onDismiss()
        }
    }
}

/**
 * Reusable Button that shows circular loader when saving.
 */
@Composable
fun ActionLoadingButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isSaving: Boolean,
    loadingText: String = "सेव हो रहा है...",
    buttonText: String,
    containerColor: Color = RoyalMaroonDark,
    contentColor: Color = Color.White
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isSaving,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.6f),
            disabledContentColor = contentColor.copy(alpha = 0.6f)
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        if (isSaving) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = contentColor,
                strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = loadingText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        } else {
            Text(
                text = buttonText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
