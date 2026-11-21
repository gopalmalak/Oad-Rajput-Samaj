package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.SamajApplication
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown
import com.example.ui.theme.WarmSandSurface
import com.example.viewmodel.SamajUiState
import com.example.viewmodel.SamajViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

/**
 * Dedicated Super Admin Email + Password Login Dialog.
 * Authenticates via Firebase Auth (Email/Password) and verifies Super Admin role in Firestore
 * before opening the Super Admin Dashboard directly.
 */
@Composable
fun AdminEmailPasswordLoginDialog(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel,
    onDismiss: () -> Unit,
    onSwitchToOtpLogin: () -> Unit = {}
) {
    val context = LocalContext.current
    var isPasswordVisible by remember { mutableStateOf(false) }

    val currentUser = if (SamajApplication.ensureFirebaseInitialized(context)) {
        runCatching { Firebase.auth.currentUser }.getOrNull()
    } else {
        null
    }

    Dialog(
        onDismissRequest = {
            if (!uiState.isAuthenticatingAdminEmail) {
                onDismiss()
            }
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 20.dp)
                .testTag("admin_email_login_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = CardPureWhite,
            border = BorderStroke(2.dp, HeritageGold),
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = DeepMaroon,
                            border = BorderStroke(1.5.dp, BrightGold),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = "Super Admin Security",
                                    tint = BrightGold,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "सुपर एडमिन लॉगिन (Super Admin)",
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp
                            )
                            Text(
                                text = "Email + Password • Firebase Admin Verification",
                                color = TextMutedBrown,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            if (!uiState.isAuthenticatingAdminEmail) {
                                onDismiss()
                            }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = RoyalMaroon
                        )
                    }
                }

                HorizontalDivider(color = HeritageGold.copy(alpha = 0.4f))

                // Error Banner
                if (!uiState.adminEmailAuthError.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFFEBEE),
                        border = BorderStroke(1.dp, AlertCrimson),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_email_auth_error_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = uiState.adminEmailAuthError,
                                color = AlertCrimson,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = samajViewModel::dismissAdminEmailAuthError,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss Error",
                                    tint = AlertCrimson,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Info Banner
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = WarmSandSurface,
                    border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "🛡️ मुख्य प्रशासक प्रमाणीकरण (Chief Administrator)",
                            color = RoyalMaroon,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "अपना अधिकृत सुपर एडमिन ईमेल और पासवर्ड दर्ज करें। सफल सत्यापन के बाद सीधा सुपर एडमिन कंट्रोल पैनल खुलेगा।",
                            color = TextDarkBrown,
                            fontSize = 11.sp
                        )
                    }
                }

                // 1. SUPER ADMIN EMAIL INPUT
                OutlinedTextField(
                    value = uiState.adminLoginEmailInput,
                    onValueChange = samajViewModel::setAdminLoginEmail,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_email_input"),
                    label = { Text("सुपर एडमिन ईमेल (Super Admin Email)") },
                    placeholder = { Text("अपना अधिकृत सुपर एडमिन ईमेल दर्ज करें") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = "Admin Email",
                            tint = SaffronPrimary
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    enabled = !uiState.isAuthenticatingAdminEmail,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold
                    )
                )

                // 2. SUPER ADMIN PASSWORD INPUT
                OutlinedTextField(
                    value = uiState.adminLoginPasswordInput,
                    onValueChange = samajViewModel::setAdminLoginPassword,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input"),
                    label = { Text("पासवर्ड (Password)") },
                    placeholder = { Text("सुपर एडमिन पासवर्ड दर्ज करें") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Admin Password",
                            tint = SaffronPrimary
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = { isPasswordVisible = !isPasswordVisible },
                            modifier = Modifier.testTag("admin_password_visibility_toggle")
                        ) {
                            Icon(
                                imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (isPasswordVisible) "Hide Password" else "Show Password",
                                tint = RoyalMaroon
                            )
                        }
                    },
                    visualTransformation = if (isPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    enabled = !uiState.isAuthenticatingAdminEmail,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold
                    )
                )

                // 3. PRIMARY EMAIL + PASSWORD SUPER ADMIN LOGIN BUTTON
                Button(
                    onClick = {
                        samajViewModel.authenticateSuperAdminWithEmailAndPassword(
                            context = context,
                            emailInput = uiState.adminLoginEmailInput,
                            passwordInput = uiState.adminLoginPasswordInput
                        )
                    },
                    enabled = !uiState.isAuthenticatingAdminEmail,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("admin_email_login_submit_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepMaroon,
                        contentColor = BrightGold
                    ),
                    border = BorderStroke(1.5.dp, HeritageGold)
                ) {
                    if (uiState.isAuthenticatingAdminEmail) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = BrightGold,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "सुपर एडमिन सत्यापित हो रहा है...",
                            color = BrightGold,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Super Admin Login",
                            tint = BrightGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "सुपर एडमिन पैनल खोलें (Login)",
                            color = BrightGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                }

                HorizontalDivider(color = HeritageGold.copy(alpha = 0.3f))

                Text(
                    text = "— या अधिकृत Google खाते से सुपर एडमिन सत्यापित करें —",
                    color = TextMutedBrown,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                // 4. OPTIONAL GOOGLE ADMIN VERIFICATION (OPENS ADMIN PANEL DIRECTLY)
                if (currentUser == null) {
                    GoogleSignInButton(
                        onAuthSuccess = { uid, displayName, email ->
                            samajViewModel.markPendingAdminDashboardOpen()
                            samajViewModel.onGoogleSignInAuthenticated(uid, displayName, email)
                            samajViewModel.verifyCurrentGoogleUserAsAdmin(context)
                        },
                        onAuthError = { errorMsg ->
                            samajViewModel.onGoogleSignInError(errorMsg)
                        }
                    )
                } else {
                    OutlinedButton(
                        onClick = {
                            samajViewModel.markPendingAdminDashboardOpen()
                            samajViewModel.verifyCurrentGoogleUserAsAdmin(context)
                        },
                        enabled = !uiState.isAuthenticatingAdminEmail,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_verify_current_google_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, HeritageGold),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = RoyalMaroon
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Verify Signed-In Admin Account",
                            tint = SaffronPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "वर्तमान खाते (${currentUser.email ?: "Signed-In"}) से सत्यापित करें",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
