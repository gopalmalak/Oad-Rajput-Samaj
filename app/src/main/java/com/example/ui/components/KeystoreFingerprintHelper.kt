package com.example.ui.components

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.BuildConfig
import com.example.R
import com.example.SamajApplication
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.IvoryBackground
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import java.security.MessageDigest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Data model holding programmatically extracted APK Signing Certificate info
 * (works automatically for both Debug and Release builds via PackageManager / SigningInfo).
 */
data class KeystoreSignatureInfo(
    val packageName: String,
    val buildTypeLabel: String,
    val sha1Fingerprint: String,
    val sha256Fingerprint: String,
    val firebaseProjectId: String,
    val firebaseApplicationId: String,
    val isWebClientIdConfigured: Boolean
)

/**
 * Helper object that reads the active app's signing certificate using Android's
 * PackageManager / SigningInfo APIs and formats SHA-1 and SHA-256 fingerprints.
 */
object KeystoreFingerprintExtractor {

    fun findActivity(context: Context): Activity? {
        var currentContext = context
        while (currentContext is ContextWrapper) {
            if (currentContext is Activity) return currentContext
            currentContext = currentContext.baseContext
        }
        return null
    }

    @Suppress("DEPRECATION", "PackageManagerGetSignatures")
    fun extractSigningFingerprints(context: Context): KeystoreSignatureInfo {
        val pkgName = context.packageName
        val buildType = if (BuildConfig.DEBUG) "DEBUG (डिबग बिल्ड)" else "RELEASE (रिलीज़ बिल्ड)"

        var sha1 = "उपलब्ध नहीं (Unavailable)"
        var sha256 = "उपलब्ध नहीं (Unavailable)"

        try {
            val packageManager = context.packageManager
            val signatures: Array<Signature>? = when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                    val pkgInfo = packageManager.getPackageInfo(
                        pkgName,
                        PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
                    )
                    val signingInfo = pkgInfo.signingInfo
                    if (signingInfo != null) {
                        if (signingInfo.hasMultipleSigners()) {
                            signingInfo.apkContentsSigners
                        } else {
                            signingInfo.signingCertificateHistory
                        }
                    } else {
                        null
                    }
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> {
                    val pkgInfo = packageManager.getPackageInfo(
                        pkgName,
                        PackageManager.GET_SIGNING_CERTIFICATES
                    )
                    val signingInfo = pkgInfo.signingInfo
                    if (signingInfo != null) {
                        if (signingInfo.hasMultipleSigners()) {
                            signingInfo.apkContentsSigners
                        } else {
                            signingInfo.signingCertificateHistory
                        }
                    } else {
                        null
                    }
                }
                else -> {
                    val pkgInfo = packageManager.getPackageInfo(
                        pkgName,
                        PackageManager.GET_SIGNATURES
                    )
                    pkgInfo.signatures
                }
            }

            val firstSig = signatures?.firstOrNull()
            if (firstSig != null) {
                val certBytes = firstSig.toByteArray()
                sha1 = computeHexDigest(certBytes, "SHA-1")
                sha256 = computeHexDigest(certBytes, "SHA-256")
            }
        } catch (e: Exception) {
            Log.e("KeystoreHelper", "Failed to read signing certificates", e)
        }

        val firebaseOptions = try {
            FirebaseOptions.fromResource(context)
        } catch (_: Exception) {
            null
        }

        val webClientConfigured = try {
            context.getString(R.string.default_web_client_id).isNotBlank()
        } catch (_: Exception) {
            false
        }

        return KeystoreSignatureInfo(
            packageName = pkgName,
            buildTypeLabel = buildType,
            sha1Fingerprint = sha1,
            sha256Fingerprint = sha256,
            firebaseProjectId = firebaseOptions?.projectId ?: "oad-rajput-samaj-84053",
            firebaseApplicationId = firebaseOptions?.applicationId ?: "1:507532524254:android:ab9908c9fe6ee7314ee04f",
            isWebClientIdConfigured = webClientConfigured
        )
    }

    private fun computeHexDigest(bytes: ByteArray, algorithm: String): String {
        val digest = MessageDigest.getInstance(algorithm).digest(bytes)
        return digest.joinToString(":") { byte ->
            String.format("%02X", byte)
        }
    }

    fun copyToClipboard(context: Context, label: String, value: String, toastMessageHindi: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, value))
        Toast.makeText(context, toastMessageHindi, Toast.LENGTH_SHORT).show()
    }

    /**
     * Logs the app's SHA-1 and SHA-256 keystore fingerprints strictly to internal Android Logcat
     * so developer tooling is never exposed on public user login or header screens.
     */
    fun logFingerprintsInternally(context: Context) {
        val info = extractSigningFingerprints(context)
        Log.i(
            "KeystoreHelper",
            "Internal Signing Certificate [${info.buildTypeLabel}] pkg=${info.packageName} | SHA-1=${info.sha1Fingerprint} | SHA-256=${info.sha256Fingerprint} | projectId=${info.firebaseProjectId}"
        )
    }
}

/**
 * Interactive Material 3 Dialog that displays the app's live Keystore SHA-1 & SHA-256
 * fingerprints (read directly via PackageManager / SigningInfo for both Debug & Release builds)
 * along with one-tap Copy buttons and `google-services.json` configuration details.
 */
@Composable
fun KeystoreFingerprintDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val signatureInfo = remember(context) {
        KeystoreFingerprintExtractor.extractSigningFingerprints(context)
    }
    var copiedFeedbackText by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .testTag("keystore_fingerprint_dialog"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = IvoryBackground),
            border = BorderStroke(2.dp, HeritageGold),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "🔑 Keystore SHA-1 & SHA-256 फिंगरप्रिंट",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.5.sp
                                )
                                Text(
                                    text = "PackageManager / SigningInfo से स्वतः प्राप्त (Debug & Release)",
                                    color = SoftGoldCream,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_keystore_dialog_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = BrightGold
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (copiedFeedbackText != null) {
                        Surface(
                            color = Color(0xFFE8F5E9),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, EmeraldVerified),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldVerified,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = copiedFeedbackText!!,
                                    color = EmeraldVerified,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }

                    // Package Name & Build Type Card
                    Surface(
                        color = CardPureWhite,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, HeritageGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "📦 पैकेज नाम (Application ID):",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextMutedBrown
                                )
                                Surface(
                                    color = SoftGoldCream,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, HeritageGold)
                                ) {
                                    Text(
                                        text = signatureInfo.buildTypeLabel,
                                        color = RoyalMaroon,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = signatureInfo.packageName,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = RoyalMaroon
                            )
                        }
                    }

                    // SHA-1 Fingerprint Card with Copy Button
                    _FingerprintCopyCard(
                        titleHindi = "🔐 SHA-1 सर्टिफिकेट फिंगरप्रिंट (Firebase Phone Auth / OAuth):",
                        fingerprintValue = signatureInfo.sha1Fingerprint,
                        copyButtonLabel = "SHA-1 कॉपी करें (Copy SHA-1)",
                        testTag = "copy_sha1_button",
                        onCopy = {
                            KeystoreFingerprintExtractor.copyToClipboard(
                                context = context,
                                label = "SHA-1 Fingerprint",
                                value = signatureInfo.sha1Fingerprint,
                                toastMessageHindi = "✅ SHA-1 फिंगरप्रिंट क्लिपबोर्ड पर कॉपी हो गया!"
                            )
                            copiedFeedbackText = "✅ SHA-1 कॉपी किया गया: ${signatureInfo.sha1Fingerprint}"
                        }
                    )

                    // SHA-256 Fingerprint Card with Copy Button
                    _FingerprintCopyCard(
                        titleHindi = "🛡️ SHA-256 सर्टिफिकेट फिंगरप्रिंट (Play Integrity / SafetyNet):",
                        fingerprintValue = signatureInfo.sha256Fingerprint,
                        copyButtonLabel = "SHA-256 कॉपी करें (Copy SHA-256)",
                        testTag = "copy_sha256_button",
                        onCopy = {
                            KeystoreFingerprintExtractor.copyToClipboard(
                                context = context,
                                label = "SHA-256 Fingerprint",
                                value = signatureInfo.sha256Fingerprint,
                                toastMessageHindi = "✅ SHA-256 फिंगरप्रिंट क्लिपबोर्ड पर कॉपी हो गया!"
                            )
                            copiedFeedbackText = "✅ SHA-256 कॉपी किया गया!"
                        }
                    )

                    // Copy Both Button
                    Button(
                        onClick = {
                            val combined = buildString {
                                appendLine("Package Name: ${signatureInfo.packageName}")
                                appendLine("Build Type: ${signatureInfo.buildTypeLabel}")
                                appendLine("SHA-1: ${signatureInfo.sha1Fingerprint}")
                                appendLine("SHA-256: ${signatureInfo.sha256Fingerprint}")
                                appendLine("Firebase Project ID: ${signatureInfo.firebaseProjectId}")
                            }
                            KeystoreFingerprintExtractor.copyToClipboard(
                                context = context,
                                label = "Firebase Keystore Fingerprints",
                                value = combined,
                                toastMessageHindi = "✅ SHA-1, SHA-256 व पैकेज विवरण कॉपी हो गए!"
                            )
                            copiedFeedbackText = "✅ संपूर्ण विवरण (Package + SHA-1 + SHA-256) कॉपी हो गया!"
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("copy_all_fingerprints_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                        border = BorderStroke(1.2.dp, BrightGold)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy All",
                            tint = BrightGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "📋 सभी फिंगरप्रिंट एक साथ कॉपी करें (Copy All)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }

                    HorizontalDivider(color = HeritageGold.copy(alpha = 0.5f))

                    // Firebase google-services.json Status & Setup Guide Card
                    Surface(
                        color = SoftGoldCream,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, HeritageGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = EmeraldVerified,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Firebase & google-services.json स्थिति (Active)",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = RoyalMaroon
                                )
                            }

                            Text(
                                text = "• Project ID: ${signatureInfo.firebaseProjectId}\n" +
                                    "• App ID: ${signatureInfo.firebaseApplicationId}\n" +
                                    "• फ़ाइल स्थान (File Path): app/google-services.json\n" +
                                    "• OAuth / Web Client ID: ${if (signatureInfo.isWebClientIdConfigured) "✅ सक्रिय (Configured)" else "⚠️ जाँच करें"}",
                                fontSize = 11.5.sp,
                                color = TextDarkBrown,
                                fontWeight = FontWeight.Medium
                            )

                            Text(
                                text = "💡 निर्देश: ऊपर से SHA-1 और SHA-256 कॉपी करके Firebase Console → Project Settings → Your Apps (${signatureInfo.packageName}) → 'Add fingerprint' में पेस्ट करें और नया google-services.json डाउनलोड करके 'app/google-services.json' में रखें।",
                                fontSize = 11.sp,
                                color = RoyalMaroon,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, RoyalMaroon)
                    ) {
                        Text(
                            text = "बंद करें (Close)",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun _FingerprintCopyCard(
    titleHindi: String,
    fingerprintValue: String,
    copyButtonLabel: String,
    testTag: String,
    onCopy: () -> Unit
) {
    Surface(
        color = CardPureWhite,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.4.dp, HeritageGold),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = titleHindi,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                color = RoyalMaroon
            )

            Surface(
                color = Color(0xFF231111),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = fingerprintValue,
                    color = BrightGold,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Button(
                onClick = onCopy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .testTag(testTag),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = copyButtonLabel,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = copyButtonLabel,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

// ============================================================================
// GOOGLE SIGN-IN VIA JETPACK CREDENTIAL MANAGER (GetSignInWithGoogleOption)
// ============================================================================

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: (uid: String, displayName: String?, email: String?) -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (!SamajApplication.ensureFirebaseInitialized(context)) {
        onUnauthenticated()
        return
    }
    val existingUser = try {
        Firebase.auth.currentUser
    } catch (_: Exception) {
        null
    }
    if (existingUser != null) {
        onAuthSuccess(existingUser.uid, existingUser.displayName, existingUser.email)
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id).trim()
    } catch (e: Exception) {
        onUnauthenticated()
        return
    }
    if (clientId.isBlank()) {
        onUnauthenticated()
        return
    }

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val result = credentialManager.getCredential(context, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                if (!SamajApplication.ensureFirebaseInitialized(context)) {
                    onUnauthenticated()
                    return@launch
                }
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                val authResult = Firebase.auth.signInWithCredential(authCredential).await()
                val user = authResult.user
                onAuthSuccess(user?.uid ?: "google_user", user?.displayName, user?.email)
            } else {
                onUnauthenticated()
            }
        } catch (e: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: (uid: String, displayName: String?, email: String?) -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    if (!SamajApplication.ensureFirebaseInitialized(context)) {
        onAuthError("Firebase प्रारंभ नहीं हो सका। कृपया ऐप को पुनः खोलें या google-services.json सत्यापित करें।")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id).trim()
    } catch (e: Exception) {
        onAuthError("Google Sign-In कॉन्फ़िगरेशन: default_web_client_id उपलब्ध नहीं है")
        return
    }
    if (clientId.isBlank()) {
        onAuthError("Google Sign-In कॉन्फ़िगरेशन: default_web_client_id रिक्त है")
        return
    }

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val activityContext = KeystoreFingerprintExtractor.findActivity(context) ?: context
            val result = credentialManager.getCredential(activityContext, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                if (!SamajApplication.ensureFirebaseInitialized(activityContext)) {
                    onAuthError("Firebase प्रारंभ नहीं हुआ है। कृपया पुनः प्रयास करें।")
                    return@launch
                }
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                val authResult = Firebase.auth.signInWithCredential(authCredential).await()
                val user = authResult.user
                onAuthSuccess(user?.uid ?: "google_user", user?.displayName, user?.email)
            } else {
                onAuthError("अप्रत्याशित क्रेडेंशियल प्रकार (Unexpected credential type)")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Google Sign-In विफल रहा")
        }
    }
}

fun signOutFromFirebaseAndCredentialManager(
    context: Context,
    onSignOutComplete: () -> Unit,
    scope: CoroutineScope
) {
    try {
        if (SamajApplication.ensureFirebaseInitialized(context)) {
            Firebase.auth.signOut()
        }
    } catch (_: Exception) {}
    val credentialManager = CredentialManager.create(context)
    scope.launch {
        try {
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.e("Auth", "Failed to clear credential state", e)
        } finally {
            onSignOutComplete()
        }
    }
}

@Composable
fun GoogleSignInButton(
    onAuthSuccess: (uid: String, displayName: String?, email: String?) -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }

    OutlinedButton(
        onClick = {
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { uid, name, email ->
                    isLoading = false
                    onAuthSuccess(uid, name, email)
                },
                onAuthError = { errorMsg ->
                    isLoading = false
                    onAuthError(errorMsg)
                },
                scope = coroutineScope,
                onAuthCancelled = {
                    isLoading = false
                }
            )
        },
        enabled = !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("google_sign_in_button"),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, HeritageGold),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SoftGoldCream,
            contentColor = RoyalMaroon
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = RoyalMaroon,
                strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Google से जुड़ रहा है...", fontWeight = FontWeight.Bold)
        } else {
            Icon(
                imageVector = Icons.Default.Key,
                contentDescription = "Sign in with Google",
                tint = DeepSaffron,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Google अकाउंट से साइन-इन करें (Sign in with Google)",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = RoyalMaroon
            )
        }
    }
}
