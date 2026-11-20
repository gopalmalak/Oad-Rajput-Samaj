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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown
import com.example.ui.theme.WarmSandSurface
import com.example.viewmodel.SamajUiState
import com.example.viewmodel.SamajViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

/**
 * Super Admin Verification Dialog backed exclusively by Google Sign-In & Firebase Firestore rules.
 */
@Composable
fun AdminEmailPasswordLoginDialog(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel,
    onDismiss: () -> Unit,
    onSwitchToOtpLogin: () -> Unit = {}
) {
    val currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()

    Dialog(
        onDismissRequest = onDismiss,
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
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                                    contentDescription = "Admin Security",
                                    tint = BrightGold,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "सुपर एडमिन पोर्टल (Super Admin)",
                                color = RoyalMaroon,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Google Account + Firestore Security Verification",
                                color = TextMutedBrown,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = RoyalMaroon
                        )
                    }
                }

                HorizontalDivider(color = HeritageGold.copy(alpha = 0.4f))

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
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss",
                                    tint = AlertCrimson,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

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
                            text = if (currentUser != null) {
                                "वर्तमान खाता: ${currentUser.email ?: currentUser.displayName ?: "Signed-In User"}\nप्रशासक अधिकार फायरबेस सुरक्षा नियमों से लाइव सत्यापित किए जाएंगे।"
                            } else {
                                "सुपर एडमिन कंसोल खोलने के लिए कृपया अपने अधिकृत Google खाते से साइन-इन करें।"
                            },
                            color = TextDarkBrown,
                            fontSize = 11.sp
                        )
                    }
                }

                if (currentUser == null) {
                    GoogleSignInButton(
                        onAuthSuccess = { uid, displayName, email ->
                            samajViewModel.onGoogleSignInAuthenticated(uid, displayName, email)
                            samajViewModel.verifyCurrentGoogleUserAsAdmin()
                        },
                        onAuthError = samajViewModel::onGoogleSignInError
                    )
                } else {
                    Button(
                        onClick = { samajViewModel.verifyCurrentGoogleUserAsAdmin() },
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
                                text = "अधिकार सत्यापित हो रहे हैं...",
                                color = BrightGold,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "एडमिन अधिकार सत्यापित करें (Verify Admin)",
                                color = BrightGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
