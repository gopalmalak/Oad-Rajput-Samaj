package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.model.AccountDeletionUiState
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.IvoryBackground
import com.example.ui.theme.PrivacyGreen
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown
import com.example.ui.theme.WarmSandSurface

/**
 * Public Live URL for Google Play Child Safety Standards Compliance (CSAE Zero-Tolerance Policy)
 */
const val CHILD_SAFETY_STANDARDS_URL = "https://gopalmalak.github.io/Oad-Rajput-Samaj/docs/child-safety.html"

/**
 * 1. GOOGLE PLAY UGC POLICY: 3-DOTS (⋮) CONTEXT MENU FOR CONTENT REPORTING & USER BLOCKING
 * Placed on every Social Post card, Reel overlay, Comment item, and Member Profile.
 */
@Composable
fun UgcThreeDotsMenuButton(
    targetContentLabel: String,
    targetUserName: String,
    onReportSubmitted: (reason: String) -> Unit,
    onBlockUserConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = RoyalMaroon,
    containerColor: Color = Color.Transparent,
    testTagPrefix: String = "ugc_context_menu",
    canEditDelete: Boolean = false,
    onEditClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var menuExpanded by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showBlockConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        IconButton(
            onClick = { menuExpanded = true },
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(containerColor)
                .testTag("${testTagPrefix}_button")
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "विकल्प (More Options)",
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            modifier = Modifier
                .background(CardPureWhite)
                .border(1.2.dp, HeritageGold, RoundedCornerShape(12.dp))
        ) {
            if (canEditDelete && onEditClick != null) {
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = "✏️ संपादित करें (Edit)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp,
                                color = RoyalMaroon
                            )
                            Text(
                                text = "शीर्षक, कैप्शन या विवरण अपडेट करें",
                                fontSize = 10.5.sp,
                                color = TextMutedBrown
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Content",
                            tint = SaffronPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onEditClick()
                    },
                    modifier = Modifier.testTag("${testTagPrefix}_edit_item")
                )
                HorizontalDivider(color = HeritageGold.copy(alpha = 0.4f))
            }

            if (canEditDelete && onDeleteClick != null) {
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = "🗑️ हटाएं (Delete)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp,
                                color = AlertCrimson
                            )
                            Text(
                                text = "यह सामग्री Firestore व ऐप से स्थायी रूप से हट जाएगी",
                                fontSize = 10.5.sp,
                                color = TextMutedBrown
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.DeleteForever,
                            contentDescription = "Delete Content",
                            tint = AlertCrimson,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        showDeleteConfirmDialog = true
                    },
                    modifier = Modifier.testTag("${testTagPrefix}_delete_item")
                )
                HorizontalDivider(color = HeritageGold.copy(alpha = 0.4f))
            }

            DropdownMenuItem(
                text = {
                    Column {
                        Text(
                            text = "🚨 रिपोर्ट करें (Report Abuse / Inappropriate Content)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            color = AlertCrimson
                        )
                        Text(
                            text = "बाल सुरक्षा (CSAE), स्पैम, अभद्र भाषा, अनुचित मीडिया या फर्जी प्रोफाइल",
                            fontSize = 10.5.sp,
                            color = TextMutedBrown
                        )
                    }
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.ReportProblem,
                        contentDescription = "Report Abuse",
                        tint = AlertCrimson,
                        modifier = Modifier.size(20.dp)
                    )
                },
                onClick = {
                    menuExpanded = false
                    showReportDialog = true
                },
                modifier = Modifier.testTag("${testTagPrefix}_report_item")
            )

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.4f))

            DropdownMenuItem(
                text = {
                    Column {
                        Text(
                            text = "🚫 ब्लॉक करें (Block User)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            color = RoyalMaroon
                        )
                        Text(
                            text = "'$targetUserName' के सभी पोस्ट, रील्स व चैट तुरंत छुपाएँ",
                            fontSize = 10.5.sp,
                            color = TextMutedBrown
                        )
                    }
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Block,
                        contentDescription = "Block User",
                        tint = RoyalMaroon,
                        modifier = Modifier.size(20.dp)
                    )
                },
                onClick = {
                    menuExpanded = false
                    showBlockConfirmDialog = true
                },
                modifier = Modifier.testTag("${testTagPrefix}_block_item")
            )
        }
    }

    if (showDeleteConfirmDialog && onDeleteClick != null) {
        Dialog(onDismissRequest = { showDeleteConfirmDialog = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardPureWhite,
                border = BorderStroke(2.dp, HeritageGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.DeleteForever,
                            contentDescription = null,
                            tint = AlertCrimson,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "सामग्री हटाएं (Delete)?",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = RoyalMaroon
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "क्या आप '$targetContentLabel' को स्थायी रूप से हटाना चाहते हैं? यह क्रिया पूर्ववत नहीं की जा सकती।",
                        fontSize = 13.sp,
                        color = TextDarkBrown,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showDeleteConfirmDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, HeritageGold)
                        ) {
                            Text("रद्द करें", color = RoyalMaroon, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                showDeleteConfirmDialog = false
                                onDeleteClick()
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("${testTagPrefix}_confirm_delete_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteForever,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("हाँ, हटाएं", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }

    if (showReportDialog) {
        ReportAbuseDialog(
            targetContentLabel = targetContentLabel,
            targetUserName = targetUserName,
            onDismiss = { showReportDialog = false },
            onConfirmReport = { selectedReason ->
                showReportDialog = false
                val isCsaeReport = selectedReason.contains("Child Safety", ignoreCase = true) ||
                    selectedReason.contains("CSAE", ignoreCase = true) ||
                    selectedReason.contains("बच्चों की सुरक्षा")
                val escalatedReason = if (isCsaeReport && !selectedReason.startsWith("[URGENT CSAE")) {
                    "[URGENT CSAE • सर्वोच्च प्राथमिकता] $selectedReason"
                } else {
                    selectedReason
                }
                onReportSubmitted(escalatedReason)
                val toastMessage = if (isCsaeReport) {
                    "🚨 बच्चों की सुरक्षा (CSAE) की रिपोर्ट सर्वोच्च प्राथमिकता पर सुपर एडमिन टीम को भेज दी गई है।"
                } else {
                    "धन्यवाद, आपकी रिपोर्ट एडमिन टीम को भेज दी गई है।"
                }
                Toast.makeText(
                    context,
                    toastMessage,
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }

    if (showBlockConfirmDialog) {
        Dialog(onDismissRequest = { showBlockConfirmDialog = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardPureWhite,
                border = BorderStroke(2.dp, HeritageGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Block,
                            contentDescription = null,
                            tint = AlertCrimson,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "🚫 यूज़र को ब्लॉक करें (Block User)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = RoyalMaroon
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "क्या आप '$targetUserName' को ब्लॉक करना चाहते हैं?\n\n" +
                            "• इस यूज़र के सभी सोशल पोस्ट, रील्स, कमेंट्स और चैट संदेश आपकी स्क्रीन से तुरंत हटा दिए जाएंगे।\n" +
                            "• यह ब्लॉक एडमिन सुरक्षा लॉग में भी दर्ज हो जाएगा।",
                        fontSize = 13.sp,
                        color = TextDarkBrown,
                        lineHeight = 19.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showBlockConfirmDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, HeritageGold)
                        ) {
                            Text("रद्द करें", color = RoyalMaroon, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                showBlockConfirmDialog = false
                                onBlockUserConfirmed()
                                Toast.makeText(
                                    context,
                                    "🚫 '$targetUserName' को ब्लॉक कर दिया गया है।",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("confirm_block_user_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Block,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("हाँ, ब्लॉक करें", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dialog allowing the user to select an abuse reason (Spam, Harassment, Inappropriate Media, Fake Profile)
 * and submit it to the Super Admin Moderation Queue.
 */
@Composable
fun ReportAbuseDialog(
    targetContentLabel: String,
    targetUserName: String,
    onDismiss: () -> Unit,
    onConfirmReport: (String) -> Unit
) {
    val reasons = listOf(
        "Child Safety / CSAE Violation (बच्चों की सुरक्षा का उल्लंघन)",
        "स्पैम या भ्रामक प्रचार (Spam)",
        "सरकारी चिह्न/मुहर का दुरुपयोग या सरकारी प्रतिरूपण (Govt Seal / Impersonation)",
        "भ्रामक या गैर-कानूनी सामग्री (Deceptive / Illegal Content)",
        "उत्पीड़न या अभद्र भाषा (Harassment)",
        "अनुचित फोटो या वीडियो (Inappropriate Media)",
        "फर्जी प्रोफाइल या गलत पहचान (Fake Profile)"
    )
    var selectedReason by remember { mutableStateOf(reasons.first()) }
    var extraNote by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardPureWhite,
            border = BorderStroke(2.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ReportProblem,
                            contentDescription = null,
                            tint = AlertCrimson,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "🚨 सामग्री की रिपोर्ट करें",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = RoyalMaroon
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = RoyalMaroon)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    color = SoftGoldCream.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "रिपोर्ट का विषय: $targetContentLabel",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = RoyalMaroon
                        )
                        Text(
                            text = "संबंधित यूज़र: $targetUserName",
                            fontSize = 11.5.sp,
                            color = TextMutedBrown
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "कृपया रिपोर्ट करने का कारण चुनें (Select Reason):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = RoyalMaroon
                )

                Spacer(modifier = Modifier.height(6.dp))

                reasons.forEachIndexed { index, reason ->
                    val isSelected = selectedReason == reason
                    val isCsaeOption = index == 0
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedReason = reason }
                            .testTag("report_reason_option_$index"),
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            isCsaeOption && isSelected -> Color(0xFFFFEBEE)
                            isCsaeOption -> Color(0xFFFFF5F5)
                            isSelected -> SoftGoldCream
                            else -> IvoryBackground
                        },
                        border = BorderStroke(
                            width = if (isSelected || isCsaeOption) 1.5.dp else 1.dp,
                            color = when {
                                isCsaeOption -> AlertCrimson
                                isSelected -> SaffronPrimary
                                else -> HeritageGold.copy(alpha = 0.6f)
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedReason = reason },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = if (isCsaeOption) AlertCrimson else SaffronPrimary
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = reason,
                                fontSize = 12.5.sp,
                                fontWeight = if (isSelected || isCsaeOption) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (isCsaeOption) AlertCrimson else TextDarkBrown
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = extraNote,
                    onValueChange = { extraNote = it },
                    label = { Text("अतिरिक्त विवरण (वैकल्पिक)") },
                    placeholder = { Text("यदि कोई अन्य जानकारी हो तो यहाँ लिखें...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("report_extra_note_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("रद्द करें", color = RoyalMaroon)
                    }
                    Button(
                        onClick = {
                            val fullReason = if (extraNote.isNotBlank()) {
                                "$selectedReason — (${extraNote.trim()})"
                            } else {
                                selectedReason
                            }
                            onConfirmReport(fullReason)
                        },
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("submit_abuse_report_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                    ) {
                        Text(
                            text = "रिपोर्ट सबमिट करें",
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * 2. GOOGLE DATA SAFETY POLICY: ACCOUNT & DATA DELETION FLOW + PRIVACY POLICY LINK CARD
 * Placed in ProfileBioDataScreen.kt under Privacy / Settings.
 */
@Composable
fun AccountDeletionAndPrivacyComplianceCard(
    onOpenPrivacyPolicyDialog: () -> Unit,
    onConfirmDeleteAccountAndData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showDeleteConfirmModal by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardPureWhite,
        border = BorderStroke(1.5.dp, HeritageGold),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = RoyalMaroon,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "गोपनीयता, डेटा सुरक्षा एवं अकाउंट नियंत्रण",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp,
                        color = RoyalMaroon
                    )
                    Text(
                        text = "Google Play Data Safety & User Privacy Controls",
                        fontSize = 11.5.sp,
                        color = TextMutedBrown
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 1. In-App Privacy Policy & Terms of Service Viewer Button
            OutlinedButton(
                onClick = onOpenPrivacyPolicyDialog,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_privacy_policy_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.4.dp, RoyalMaroon),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SoftGoldCream.copy(alpha = 0.65f),
                    contentColor = RoyalMaroon
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Policy,
                    contentDescription = "Privacy Policy",
                    tint = DeepSaffron,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "गोपनीयता नीति (Privacy Policy) एवं नियम व शर्तें (Terms of Service)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.5.sp,
                    color = RoyalMaroon,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 1b. Child Safety Standards & CSAE Zero-Tolerance Policy Web Link
            OutlinedButton(
                onClick = {
                    runCatching {
                        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(CHILD_SAFETY_STANDARDS_URL)).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(browserIntent)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_child_safety_policy_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.4.dp, AlertCrimson),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color(0xFFFFEBEE),
                    contentColor = AlertCrimson
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Child Safety Standards",
                    tint = AlertCrimson,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "बाल सुरक्षा मानक नीति (Child Safety Standards Policy)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.5.sp,
                    color = AlertCrimson,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Prominent Red Outlined Button for Account & Data Deletion
            OutlinedButton(
                onClick = { showDeleteConfirmModal = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("delete_account_and_data_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.8.dp, AlertCrimson),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color(0xFFFFEBEE),
                    contentColor = AlertCrimson
                )
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteForever,
                    contentDescription = "Delete Account & Data",
                    tint = AlertCrimson,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "⚠️ मेरा अकाउंट एवं डेटा डिलीट करें (Delete Account & Data)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = AlertCrimson
                )
            }
        }
    }

    if (showDeleteConfirmModal) {
        Dialog(onDismissRequest = { showDeleteConfirmModal = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardPureWhite,
                border = BorderStroke(2.dp, AlertCrimson),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = AlertCrimson,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "⚠️ अकाउंट एवं संपूर्ण डेटा स्थायी रूप से हटाएँ?",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp,
                            color = AlertCrimson
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        color = Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "डिलीट की पुष्टि करने पर निम्नलिखित डेटा स्थायी रूप से हट जाएगा:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = RoyalMaroon
                            )
                            Text(
                                text = "• आपका व्यक्तिगत बायो-डाटा कार्ड, गोत्र व पता समाज डायरेक्टरी से हट जाएगा।",
                                fontSize = 12.sp,
                                color = TextDarkBrown
                            )
                            Text(
                                text = "• आपके द्वारा अपलोड किए गए सभी सोशल पोस्ट्स, रील्स, स्टोरीज और रक्तदाता रिकॉर्ड मिटा दिए जाएंगे।",
                                fontSize = 12.sp,
                                color = TextDarkBrown
                            )
                            Text(
                                text = "• आपके सभी व्यक्तिगत चैट संदेश और लॉगिन सेशन समाप्त हो जाएंगे और आपको लॉगिन स्क्रीन पर भेज दिया जाएगा।",
                                fontSize = 12.sp,
                                color = TextDarkBrown
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showDeleteConfirmModal = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, RoyalMaroon)
                        ) {
                            Text("रद्द करें (Cancel)", color = RoyalMaroon, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                showDeleteConfirmModal = false
                                Toast.makeText(
                                    context,
                                    "आपका अकाउंट व डेटा हटाने की प्रक्रिया शुरू की जा रही है...",
                                    Toast.LENGTH_SHORT
                                ).show()
                                onConfirmDeleteAccountAndData()
                            },
                            modifier = Modifier
                                .weight(1.35f)
                                .testTag("confirm_delete_account_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteForever,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "स्थायी डिलीट करें",
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 3. IN-APP PRIVACY POLICY & TERMS OF SERVICE VIEWER DIALOG
 * Displays complete privacy statement:
 * - Phone number encryption and hidden-number chat guarantee.
 * - Explanation of data collected (Name, Gotra, Location, Work type).
 * - Affirmation that community data is strictly private and never sold to third parties.
 * - UGC Safety & Account Deletion rights.
 */
@Composable
fun PrivacyPolicyAndTermsDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CardPureWhite,
            border = BorderStroke(2.2.dp, HeritageGold),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 600.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Royal Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                            )
                        )
                        .padding(horizontal = 18.dp, vertical = 14.dp)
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
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "गोपनीयता नीति एवं नियम व शर्तें",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.5.sp
                                )
                                Text(
                                    text = "Privacy, Terms & Child Safety • Oad Rajput Samaj",
                                    color = SoftGoldCream,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = BrightGold
                            )
                        }
                    }
                }

                // Scrollable Policy Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    _PolicySectionBlock(
                        badgeTitle = "0. गैर-सरकारी संस्था अस्वीकरण (Non-Government Entity Disclaimer)",
                        bodyHindi = "अस्वीकरण (Disclaimer): यह ऐप केवल ओड राजपूत समाज के सामुदायिक एवं सांस्कृतिक जुड़ाव के लिए बनाया गया एक निजी प्लेटफॉर्म है। इसका किसी भी सरकारी विभाग या संस्था से कोई संबंध नहीं है। ऐप में किसी भी सरकारी चिह्न, राष्ट्रीय प्रतीक या आधिकारिक सरकारी मुहर का उपयोग नहीं किया जाता है और न ही किसी उपयोगकर्ता को ऐसा करने की अनुमति है। (This app is a private community initiative, is NOT affiliated with any government entity, and strictly prohibits misuse of government seals or emblems)."
                    )

                    _PolicySectionBlock(
                        badgeTitle = "1. मोबाइल नंबर एन्क्रिप्शन एवं गुप्त चैट गारंटी (Phone Number Encryption & Hidden-Number Chat)",
                        bodyHindi = "• ओड राजपूत समाज ऐप में आपका 10-अंकों का मोबाइल नंबर उच्च-स्तरीय एन्क्रिप्शन (SHA-256 / टोकनाइजेशन) के साथ सुरक्षित रखा जाता है।\n" +
                            "• 'सुरक्षित समाज चैट (Secret Chat)' में बिना आपका मोबाइल नंबर प्रकट किए समाज बंधुओं से संवाद करने की पूर्ण गारंटी है।\n" +
                            "• आपका फोन नंबर केवल तभी दिखेगा जब आप स्वयं 'प्रोफाइल गोपनीयता सेटिंग्स' में 'सीधे कॉल की अनुमति (Allow Direct Call)' या 'आपातकालीन रक्तदान कॉल' को चालू (ON) करेंगे।"
                    )

                    _PolicySectionBlock(
                        badgeTitle = "2. एकत्रित किए जाने वाले डेटा का विवरण (Explanation of Data Collected)",
                        bodyHindi = "समाज डायरेक्टरी, वंशावली और आपातकालीन सेवा केंद्र के सुचारू संचालन हेतु केवल निम्नलिखित आवश्यक जानकारी एकत्रित की जाती है:\n" +
                            "• पूरा नाम एवं आयु (Full Name & Age)\n" +
                            "• गोत्र / सूर्यवंश-रघुवंश शाखा (Gotra & Lineage)\n" +
                            "• भौगोलिक स्थान: राज्य, जिला, तहसील/शहर एवं गाँव/वार्ड (State, District, Tehsil & Village)\n" +
                            "• कार्य का प्रकार, पद एवं शैक्षणिक योग्यता (Work Type, Designation & Education)\n" +
                            "• वैकल्पिक रक्त समूह (Blood Group for Emergency SOS)"
                    )

                    _PolicySectionBlock(
                        badgeTitle = "3. तृतीय-पक्ष डेटा सुरक्षा व शून्य-बिक्री वचन (Strictly Private — Never Sold to Third Parties)",
                        bodyHindi = "• हम स्पष्ट रूप से वचन देते हैं कि ओड राजपूत समाज के किसी भी सदस्य का व्यक्तिगत डेटा, बायो-डाटा, फोटो या संपर्क सूत्र पूर्णतः निजी एवं सुरक्षित है।\n" +
                            "• यह डेटा किसी भी तृतीय-पक्ष विज्ञापन कंपनी, डेटा ब्रोकर या बाहरी संस्था को कभी भी बेचा, साझा या किराए पर नहीं दिया जाता है।"
                    )

                    _PolicySectionBlock(
                        badgeTitle = "4. यूज़र-जनरेटेड कंटेंट (UGC) मर्यादा एवं रिपोर्ट/ब्लॉक नियम (Google Play UGC & Deceptive Behavior Policy)",
                        bodyHindi = "• समाज फ़ीड, रील्स, स्टोरी या चैट में किसी भी प्रकार की अभद्र भाषा, सरकारी चिह्न/मुहर का अनुचित प्रयोग, सरकारी प्रतिरूपण, भ्रामक दावा, गैर-कानूनी सामग्री, स्पैम या अनुचित मीडिया पोस्ट करना सख्त वर्जित है।\n" +
                            "• प्रत्येक पोस्ट, रील, स्टोरी, कमेंट, चैट और प्रोफाइल पर 3-डॉटेड (⋮) मेनू में '🚨 रिपोर्ट करें' और '🚫 ब्लॉक करें' की सुविधा उपलब्ध है। उल्लंघन करने वाली सामग्री और खाते पर एडमिन द्वारा त्वरित कार्रवाई एवं प्रतिबंध लगाया जाता है।"
                    )

                    _PolicySectionBlock(
                        badgeTitle = "5. अकाउंट एवं डेटा स्थायी रूप से डिलीट करने का अधिकार (Account & Data Deletion Right)",
                        bodyHindi = "• Google Play Data Safety नीति के अंतर्गत प्रत्येक सदस्य को किसी भी समय अपना अकाउंट और संपूर्ण व्यक्तिगत डेटा हटाने का पूर्ण अधिकार है।\n" +
                            "• आप 'प्रोफाइल व बायो-डाटा' स्क्रीन में जाकर '⚠️ मेरा अकाउंट एवं डेटा डिलीट करें' बटन दबाकर अपना बायो-डाटा, पोस्ट्स और चैट तुरंत स्थायी रूप से डिलीट कर सकते हैं।"
                    )

                    _PolicySectionBlock(
                        badgeTitle = "6. बाल सुरक्षा मानक एवं CSAE शून्य-सहिष्णुता नीति (Child Safety Standards & CSAE Policy)",
                        bodyHindi = "• Oad Rajput Samaj (डेवलपर: Oad Rajput Samaj) बाल यौन शोषण एवं दुर्व्यवहार (CSAE) तथा CSAM के विरुद्ध सख्त शून्य-सहिष्णुता नीति (Zero-Tolerance Policy) का पालन करता है।\n" +
                            "• 18 वर्ष से कम उम्र के किसी भी बच्चे से संबंधित अनुचित सामग्री, ग्रूमिंग, उत्पीड़न या शोषण को किसी भी पोस्ट, रील, स्टोरी, कमेंट, चैट या प्रोफाइल में बिल्कुल बर्दाश्त नहीं किया जाएगा।\n" +
                            "• रिपोर्ट कैसे करें: किसी भी सामग्री या यूज़र के ⋮ मेनू → '🚨 रिपोर्ट करें' → 'Child Safety / CSAE Violation (बच्चों की सुरक्षा का उल्लंघन)' चुनकर तुरंत सर्वोच्च प्राथमिकता पर रिपोर्ट करें।\n" +
                            "• त्वरित कार्रवाई: पुष्टि होने पर सुपर एडमिन द्वारा ऐसी सामग्री को तुरंत स्थायी रूप से हटाया जाता है, दोषी खाते को बैन किया जाता है और कानून अनुसार संबंधित कानूनी अधिकारियों (cybercrime.gov.in / POCSO एजेंसियों) को सूचना दी जाती है।\n" +
                            "• बाल सुरक्षा प्रतिनिधि संपर्क (Child Safety Contact): gopalmalak71@gmail.com — गंभीर शिकायतों पर 24 घंटे के भीतर कार्रवाई।\n" +
                            "• आधिकारिक ऑनलाइन नीति लिंक (Live Policy): $CHILD_SAFETY_STANDARDS_URL"
                    )

                    OutlinedButton(
                        onClick = {
                            runCatching {
                                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(CHILD_SAFETY_STANDARDS_URL)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(browserIntent)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("dialog_child_safety_web_link_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, AlertCrimson),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xFFFFEBEE),
                            contentColor = AlertCrimson
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = AlertCrimson,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "🌐 बाल सुरक्षा मानक ऑनलाइन पढ़ें (Live Policy Link)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = AlertCrimson
                        )
                    }
                }

                HorizontalDivider(color = HeritageGold.copy(alpha = 0.5f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("close_privacy_policy_dialog_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "मैंने गोपनीयता नीति एवं शर्तें पढ़ ली हैं (I Understand)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun _PolicySectionBlock(
    badgeTitle: String,
    bodyHindi: String
) {
    Surface(
        color = SoftGoldCream.copy(alpha = 0.55f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, HeritageGold),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = badgeTitle,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = RoyalMaroon
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = bodyHindi,
                fontSize = 12.sp,
                color = TextDarkBrown,
                lineHeight = 18.sp
            )
        }
    }
}

/**
 * 4. COMMUNITY GUIDELINES FIRST-TIME POST AGREEMENT CHECKBOX
 * Shown before publishing a new Post, Reel, or Story via the "+" creator modal.
 */
@Composable
fun CommunityGuidelinesAgreementCheckbox(
    isAccepted: Boolean,
    onAcceptedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "community_guidelines_checkbox"
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isAccepted) SoftGoldCream.copy(alpha = 0.7f) else Color(0xFFFFF8E1),
        border = BorderStroke(
            width = 1.3.dp,
            color = if (isAccepted) PrivacyGreen else SaffronPrimary
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onAcceptedChange(!isAccepted) }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isAccepted,
                onCheckedChange = onAcceptedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = PrivacyGreen,
                    uncheckedColor = RoyalMaroon,
                    checkmarkColor = Color.White
                )
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "मैं समाज की मर्यादा और नियमों के पालन की सहमति देता हूँ।",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp,
                    color = RoyalMaroon
                )
                Text(
                    text = "बाल सुरक्षा (CSAE), अभद्र, भ्रामक, गैर-कानूनी सामग्री या सरकारी चिह्न/मुहर के दुरुपयोग पर सामग्री तुरंत हटाई जाएगी व खाता स्थायी रूप से ब्लॉक होगा।",
                    fontSize = 10.5.sp,
                    color = TextMutedBrown
                )
            }
            Icon(
                imageVector = Icons.Default.Gavel,
                contentDescription = null,
                tint = if (isAccepted) PrivacyGreen else DeepSaffron,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Google Play Non-Government Entity Compliance Disclaimer Banner.
 * Clearly informs users that this application is a private cultural community platform
 * and has no affiliation with or endorsement from any government agency or department.
 */
@Composable
fun NonGovtEntityDisclaimerBanner(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("non_govt_disclaimer_banner"),
        shape = RoundedCornerShape(12.dp),
        color = WarmSandSurface,
        border = BorderStroke(1.2.dp, HeritageGold.copy(alpha = 0.85f))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Disclaimer",
                tint = DeepSaffron,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "अस्वीकरण (Disclaimer):",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = DeepMaroon
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "यह ऐप केवल ओड राजपूत समाज के सामुदायिक एवं सांस्कृतिक जुड़ाव के लिए बनाया गया एक निजी प्लेटफॉर्म है। इसका किसी भी सरकारी विभाग या संस्था से कोई सीधा संबंध नहीं है।",
                    fontSize = 10.5.sp,
                    color = TextDarkBrown,
                    lineHeight = 14.5.sp
                )
            }
        }
    }
}

/**
 * FirebaseAuthRecentLoginRequiredException aane par user ko clean Re-Authentication prompt dikhata hai,
 * taaki Google Sign-In, Phone OTP ya Email/Password se dobara verify hokar account delete poora ho sake.
 */
@Composable
fun AccountReauthPromptDialog(
    state: AccountDeletionUiState,
    defaultEmail: String = "",
    onReauthWithGoogleIdToken: (String) -> Unit,
    onSendPhoneOtp: (phone: String, activity: android.app.Activity?) -> Unit,
    onVerifyPhoneOtp: (otp: String) -> Unit,
    onReauthWithEmailPassword: (email: String, password: String) -> Unit,
    onError: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val activity = remember(context) { KeystoreFingerprintExtractor.findActivity(context) }
    var phoneInput by remember(state.reauthPhoneInput) {
        mutableStateOf(state.reauthPhoneInput.filter { it.isDigit() }.takeLast(10))
    }
    var otpInput by remember { mutableStateOf("") }
    var emailInput by remember(defaultEmail) { mutableStateOf(defaultEmail) }
    var passwordInput by remember { mutableStateOf("") }
    var isGoogleLaunchBusy by remember { mutableStateOf(false) }

    val hasPasswordProvider = remember(state.providerIds, defaultEmail) {
        state.providerIds.any { it == "password" } || defaultEmail.isNotBlank()
    }
    val hasPhoneProvider = remember(state.providerIds, state.reauthPhoneInput) {
        state.providerIds.isEmpty() || state.providerIds.any { it == "phone" } || state.reauthPhoneInput.isNotBlank()
    }
    val hasGoogleProvider = remember(state.providerIds) {
        state.providerIds.isEmpty() || state.providerIds.any { it == "google.com" }
    }
    val isBusy = state.isReauthenticating || state.isSendingReauthOtp || state.isDeletingAccount || isGoogleLaunchBusy

    Dialog(onDismissRequest = { if (!isBusy) onDismiss() }) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardPureWhite,
            border = BorderStroke(2.dp, AlertCrimson),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("account_reauth_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "पुनः प्रमाणीकरण आवश्यक",
                        tint = AlertCrimson,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "सुरक्षा सत्यापन आवश्यक (Re-Authenticate)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp,
                        color = AlertCrimson
                    )
                }

                Text(
                    text = state.reauthReasonHindi.ifBlank {
                        "आपका लॉगिन सत्र पुराना हो गया है। अकाउंट स्थायी रूप से डिलीट करने से पहले कृपया अपनी पहचान पुनः सत्यापित करें।"
                    },
                    fontSize = 12.5.sp,
                    color = TextDarkBrown,
                    lineHeight = 18.sp
                )

                if (!state.reauthErrorHindi.isNullOrBlank()) {
                    Surface(
                        color = Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reauth_error_banner")
                    ) {
                        Text(
                            text = state.reauthErrorHindi,
                            color = AlertCrimson,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (hasGoogleProvider) {
                    Button(
                        onClick = {
                            val clientId = runCatching {
                                context.getString(R.string.default_web_client_id).trim()
                            }.getOrDefault("")
                            if (clientId.isBlank()) {
                                onError("Google Sign-In कॉन्फ़िगरेशन उपलब्ध नहीं है।")
                                return@Button
                            }
                            isGoogleLaunchBusy = true
                            val credentialManager = CredentialManager.create(context)
                            val option = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
                            val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
                            coroutineScope.launch {
                                try {
                                    val result = credentialManager.getCredential(activity ?: context, request)
                                    val credential = result.credential
                                    if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                                        val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
                                        isGoogleLaunchBusy = false
                                        onReauthWithGoogleIdToken(token)
                                    } else {
                                        isGoogleLaunchBusy = false
                                        onError("Google क्रेडेंशियल सत्यापित नहीं हो सका।")
                                    }
                                } catch (c: CancellationException) {
                                    isGoogleLaunchBusy = false
                                    throw c
                                } catch (_: GetCredentialCancellationException) {
                                    isGoogleLaunchBusy = false
                                } catch (e: Exception) {
                                    isGoogleLaunchBusy = false
                                    onError(e.localizedMessage ?: "Google पुनः सत्यापन विफल रहा।")
                                }
                            }
                        },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("reauth_google_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon)
                    ) {
                        Text(
                            text = "Google से पुनः सत्यापित करें और डिलीट करें",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }
                }

                if (hasPhoneProvider) {
                    HorizontalDivider(color = HeritageGold.copy(alpha = 0.5f))
                    Text(
                        text = "या मोबाइल OTP द्वारा पुनः सत्यापित करें:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = RoyalMaroon
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { raw -> phoneInput = raw.filter { it.isDigit() }.take(10) },
                        label = { Text("10-अंकों का मोबाइल नंबर (+91)") },
                        singleLine = true,
                        enabled = !isBusy,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reauth_phone_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SaffronPrimary,
                            unfocusedBorderColor = HeritageGold
                        )
                    )
                    OutlinedButton(
                        onClick = { onSendPhoneOtp(phoneInput, activity) },
                        enabled = !isBusy && phoneInput.length == 10,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("reauth_send_otp_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, SaffronPrimary)
                    ) {
                        Text(
                            text = if (state.isReauthOtpSent) "OTP पुनः भेजें" else "सत्यापन OTP भेजें",
                            color = DeepSaffron,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (state.isReauthOtpSent || !state.reauthVerificationId.isNullOrBlank()) {
                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = { raw -> otpInput = raw.filter { it.isDigit() }.take(6) },
                            label = { Text("6-अंकों का OTP दर्ज करें") },
                            singleLine = true,
                            enabled = !isBusy,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reauth_otp_input")
                        )
                        Button(
                            onClick = { onVerifyPhoneOtp(otpInput) },
                            enabled = !isBusy && otpInput.length == 6,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("reauth_verify_otp_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson)
                        ) {
                            Text(
                                text = "OTP सत्यापित करें और अकाउंट डिलीट करें",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (hasPasswordProvider) {
                    HorizontalDivider(color = HeritageGold.copy(alpha = 0.5f))
                    Text(
                        text = "ईमेल व पासवर्ड से पुनः सत्यापित करें:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = RoyalMaroon
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("ईमेल") },
                        singleLine = true,
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reauth_email_input")
                    )
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("पासवर्ड") },
                        singleLine = true,
                        enabled = !isBusy,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reauth_password_input")
                    )
                    Button(
                        onClick = { onReauthWithEmailPassword(emailInput, passwordInput) },
                        enabled = !isBusy && emailInput.isNotBlank() && passwordInput.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("reauth_email_password_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson)
                    ) {
                        Text(
                            text = "पासवर्ड से सत्यापित करें और डिलीट करें",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (isBusy) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = AlertCrimson,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "सत्यापन व डेटा सफाई जारी है...",
                            fontSize = 12.sp,
                            color = TextMutedBrown
                        )
                    }
                }

                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("reauth_cancel_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, RoyalMaroon)
                ) {
                    Text(
                        text = "रद्द करें (Cancel)",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
