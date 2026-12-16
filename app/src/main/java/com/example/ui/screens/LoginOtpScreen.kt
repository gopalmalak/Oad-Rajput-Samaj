package com.example.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.ClickableText
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GoogleSignInButton
import com.example.ui.components.KeystoreFingerprintExtractor
import com.example.ui.components.MaaJasmaDivinePortraitFrame
import com.example.ui.components.NonGovtEntityDisclaimerBanner
import com.example.ui.components.PhonePrivacyShieldBanner
import com.example.ui.components.PrivacyPolicyAndTermsDialog
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.IvoryBackground
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import com.example.viewmodel.SamajUiState

@Composable
fun LoginOtpScreen(
    uiState: SamajUiState,
    onPhoneChange: (String) -> Unit,
    onOtpChange: (String) -> Unit,
    onRequestOtp: () -> Unit,
    onVerifyOtp: () -> Unit,
    onResetPhoneStep: () -> Unit,
    onSkipToDemoApp: () -> Unit,
    onActivateSuperAdminMode: () -> Unit = {},
    onAuthenticateSuperAdminRoot: (String, String) -> Unit = { _, _ -> },
    onSendFirebaseOtp: ((phoneNumber: String, activity: Activity?) -> Unit)? = null,
    onResendFirebaseOtp: ((activity: Activity?) -> Unit)? = null,
    onVerifyFirebaseOtp: ((otpCode: String) -> Unit)? = null,
    onGoogleSignInSuccess: (uid: String, displayName: String?, email: String?) -> Unit = { _, _, _ -> },
    onGoogleSignInError: (String) -> Unit = {},
    onOpenAdminEmailLoginDialog: () -> Unit = {}
) {
    val context = LocalContext.current
    val currentActivity = remember(context) { KeystoreFingerprintExtractor.findActivity(context) }

    var isTermsAccepted by remember { mutableStateOf(true) }
    var showPrivacyPolicyModal by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.loginStatusToastHindi) {
        val msg = uiState.loginStatusToastHindi
        if (!msg.isNullOrBlank()) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    if (showPrivacyPolicyModal) {
        PrivacyPolicyAndTermsDialog(
            onDismiss = { showPrivacyPolicyModal = false }
        )
    }

    // No demo skip bypass: authenticated session (Google or Firebase Phone OTP) is required for live Firestore data.

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryBackground)
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        // 1. ROYAL HEADER WITH MAA JASMA DIVINE PORTRAIT
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DeepMaroon,
                            RoyalMaroon,
                            DeepSaffron,
                            SaffronPrimary
                        )
                    ),
                    shape = RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp)
                )
                .border(
                    width = 3.dp,
                    color = HeritageGold,
                    shape = RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp)
                )
                .windowInsetsPadding(
                    WindowInsets.statusBars
                        .union(WindowInsets.displayCutout)
                        .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                )
                .padding(top = 24.dp, bottom = 48.dp, start = 20.dp, end = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = 0.28f),
                    border = BorderStroke(1.dp, BrightGold)
                ) {
                    Text(
                        text = "॥ जय सती शिरोमणि माता जसमा ओडन ॥",
                        color = SoftGoldCream,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Custom Rajputi Jharokha Portrait of Maa Jasma
                MaaJasmaDivinePortraitFrame(
                    frameWidth = 160.dp,
                    frameHeight = 192.dp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "ओड राजपूत समाज ऐप",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "गौरवशाली इतिहास • समाज डायरेक्टरी • सुरक्षित चैट • डिजिटल बायो-डाटा",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = SoftGoldCream,
                        fontSize = 12.5.sp
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }

        // 2. MEMBER LOGIN CARD (GOOGLE SIGN-IN + MOBILE OTP FOR ALL SAMAJ MEMBERS)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .offset(y = (-26).dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.8.dp, HeritageGold),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "समाज सदस्य लॉगिन (Member Login)",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "सभी समाज सदस्य अपने Google खाते या मोबाइल नंबर (OTP) से आसानी से लॉगिन कर सकते हैं",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // PRIMARY PRODUCTION SIGN-IN: GOOGLE CREDENTIAL MANAGER
                GoogleSignInButton(
                    onAuthSuccess = onGoogleSignInSuccess,
                    onAuthError = onGoogleSignInError
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "— या मोबाइल नंबर (OTP) से सदस्य लॉगिन करें —",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = RoyalMaroon,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (uiState.loginStatusToastHindi != null) {
                    Surface(
                        color = Color(0xFFE8F5E9),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EmeraldVerified),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("login_firebase_status_banner")
                    ) {
                        Text(
                            text = uiState.loginStatusToastHindi,
                            color = EmeraldVerified,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (uiState.loginError != null) {
                    Surface(
                        color = Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFFEF5350)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                            .testTag("login_error_banner")
                    ) {
                        Text(
                            text = uiState.loginError,
                            color = Color(0xFFB71C1C),
                            fontSize = 12.5.sp,
                            modifier = Modifier.padding(10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (!uiState.isOtpStep) {
                    // STEP 1: 10-DIGIT MOBILE NUMBER INPUT FOR ALL SAMAJ MEMBERS
                    OutlinedTextField(
                        value = uiState.loginPhoneInput,
                        onValueChange = onPhoneChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_phone_input"),
                        label = { Text("मोबाइल नंबर (10-Digit Mobile Number)") },
                        placeholder = { Text("10-अंकों का मोबाइल नंबर") },
                        leadingIcon = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 12.dp, end = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhoneAndroid,
                                    contentDescription = "Phone",
                                    tint = SaffronPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "+91",
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalMaroon
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SaffronPrimary,
                            unfocusedBorderColor = HeritageGold
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    PhonePrivacyShieldBanner(
                        text = "गोपनीयता की गारंटी: आपका मोबाइल नंबर फायरबेस ऑथेंटिकेशन द्वारा सुरक्षित है और बिना अनुमति किसी को नहीं दिखेगा।"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Non-Government Entity Disclaimer Banner
                    NonGovtEntityDisclaimerBanner()

                    Spacer(modifier = Modifier.height(10.dp))

                    // Terms & Privacy Consent Checkbox
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mandatory_terms_consent_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isTermsAccepted,
                            onCheckedChange = { isTermsAccepted = it },
                            modifier = Modifier.testTag("terms_privacy_checkbox"),
                            colors = CheckboxDefaults.colors(
                                checkedColor = SaffronPrimary,
                                checkmarkColor = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        val consentText = buildAnnotatedString {
                            append("मैं ")
                            pushStringAnnotation(tag = "TERMS", annotation = "terms")
                            withStyle(
                                SpanStyle(
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline
                                )
                            ) {
                                append("नियम एवं शर्तें (Terms)")
                            }
                            pop()
                            append(" और ")
                            pushStringAnnotation(tag = "PRIVACY", annotation = "privacy")
                            withStyle(
                                SpanStyle(
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline
                                )
                            ) {
                                append("गोपनीयता नीति (Privacy Policy)")
                            }
                            pop()
                            append(" से सहमत हूँ।")
                        }
                        ClickableText(
                            text = consentText,
                            onClick = { offset ->
                                consentText.getStringAnnotations(tag = "TERMS", start = offset, end = offset).firstOrNull()?.let {
                                    showPrivacyPolicyModal = true
                                }
                                consentText.getStringAnnotations(tag = "PRIVACY", start = offset, end = offset).firstOrNull()?.let {
                                    showPrivacyPolicyModal = true
                                }
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.5.sp,
                                color = TextDarkBrown
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val isGetOtpRateLimited =
                        uiState.otpResendRemainingSeconds > 0 &&
                            uiState.loginPhoneInput.filter { it.isDigit() }.take(10) == uiState.lastOtpSentPhone

                    if (isGetOtpRateLimited) {
                        Surface(
                            color = Color(0xFFFFF8E1),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, HeritageGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .testTag("otp_rate_limit_banner_step1")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = "OTP Cooldown Timer",
                                    tint = DeepSaffron,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${uiState.otpResendRemainingSeconds}s में दोबारा OTP भेज सकते हैं",
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (onSendFirebaseOtp != null) {
                                onSendFirebaseOtp(uiState.loginPhoneInput, currentActivity)
                            } else {
                                onRequestOtp()
                            }
                        },
                        enabled = isTermsAccepted && !uiState.isSendingOtp && !isGetOtpRateLimited,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("get_otp_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                        border = BorderStroke(1.5.dp, HeritageGold)
                    ) {
                        if (uiState.isSendingOtp) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ओटीपी भेजा जा रहा है...",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else if (isGetOtpRateLimited) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = "Wait for cooldown"
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${uiState.otpResendRemainingSeconds}s में दोबारा OTP भेजें",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Sms,
                                contentDescription = "Get OTP"
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ओटीपी प्राप्त करें (Get OTP)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    // STEP 2: 6-DIGIT OTP INPUT + 60-SECOND RESEND COUNTDOWN TIMER
                    OutlinedTextField(
                        value = uiState.loginOtpInput,
                        onValueChange = onOtpChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_otp_input"),
                        label = { Text("6-अंकों का ओटीपी (Enter 6-Digit OTP)") },
                        placeholder = { Text("6-अंकों का OTP") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SaffronPrimary,
                            unfocusedBorderColor = HeritageGold
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Clear 60-second resend countdown indicator
                    val canResendOtp =
                        uiState.otpResendRemainingSeconds <= 0 && !uiState.isSendingOtp && !uiState.isVerifyingOtp
                    Surface(
                        color = if (uiState.otpResendRemainingSeconds > 0) Color(0xFFFFF8E1) else Color(0xFFE8F5E9),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (uiState.otpResendRemainingSeconds > 0) HeritageGold else EmeraldVerified
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("otp_resend_countdown_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (uiState.otpResendRemainingSeconds > 0) Icons.Default.Timer else Icons.Default.Refresh,
                                contentDescription = "OTP Resend Timer",
                                tint = if (uiState.otpResendRemainingSeconds > 0) DeepSaffron else EmeraldVerified,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (uiState.otpResendRemainingSeconds > 0) {
                                    "${uiState.otpResendRemainingSeconds}s में दोबारा OTP भेज सकते हैं"
                                } else {
                                    "अब आप OTP दोबारा भेज सकते हैं (Resend OTP उपलब्ध)"
                                },
                                color = if (uiState.otpResendRemainingSeconds > 0) RoyalMaroon else EmeraldVerified,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            if (onVerifyFirebaseOtp != null) {
                                onVerifyFirebaseOtp(uiState.loginOtpInput)
                            } else {
                                onVerifyOtp()
                            }
                        },
                        enabled = isTermsAccepted && !uiState.isVerifyingOtp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("verify_otp_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                        border = BorderStroke(1.5.dp, HeritageGold)
                    ) {
                        if (uiState.isVerifyingOtp) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "सत्यापित किया जा रहा है...",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Verify OTP"
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "सत्यापित करें और प्रवेश करें (Verify OTP)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onResetPhoneStep,
                            modifier = Modifier.testTag("change_phone_number_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Phone",
                                modifier = Modifier.size(16.dp),
                                tint = RoyalMaroon
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "मोबाइल नंबर बदलें",
                                color = RoyalMaroon,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            )
                        }

                        TextButton(
                            onClick = {
                                if (canResendOtp) {
                                    if (onResendFirebaseOtp != null) {
                                        onResendFirebaseOtp(currentActivity)
                                    } else {
                                        onRequestOtp()
                                    }
                                }
                            },
                            enabled = canResendOtp,
                            modifier = Modifier.testTag("resend_otp_button")
                        ) {
                            Icon(
                                imageVector = if (canResendOtp) Icons.Default.Refresh else Icons.Default.Timer,
                                contentDescription = "Resend OTP",
                                modifier = Modifier.size(16.dp),
                                tint = if (canResendOtp) DeepSaffron else Color.Gray
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (uiState.otpResendRemainingSeconds > 0) {
                                    "${uiState.otpResendRemainingSeconds}s प्रतीक्षा करें"
                                } else {
                                    "OTP दोबारा भेजें (Resend)"
                                },
                                color = if (canResendOtp) DeepSaffron else Color.Gray,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3. SEPARATE SUPER ADMIN EMAIL + PASSWORD LOGIN ACCESS (DOES NOT BLOCK MEMBER LOGIN)
                OutlinedButton(
                    onClick = onOpenAdminEmailLoginDialog,
                    enabled = isTermsAccepted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("super_admin_email_login_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, HeritageGold),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = DeepMaroon.copy(alpha = 0.06f),
                        contentColor = DeepMaroon
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Super Admin Email Password Login",
                        tint = SaffronPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "सुपर एडमिन लॉगिन (Email + Password)",
                        color = DeepMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 4. IN-APP PRIVACY POLICY & TERMS OF SERVICE VIEWER LINK
                TextButton(
                    onClick = { showPrivacyPolicyModal = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_privacy_policy_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Privacy Policy & Terms",
                        tint = DeepSaffron,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "गोपनीयता नीति (Privacy Policy) एवं नियम व शर्तें (Terms of Service)",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
