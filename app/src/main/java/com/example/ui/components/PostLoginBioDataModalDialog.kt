package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.MemberGender
import com.example.model.SamajMember
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown

/**
 * Validates that the entered phone number is a valid 10-digit Indian mobile number
 * (accepts 10 digits like 9876543210, +919876543210, 919876543210, or 09876543210).
 */
object MobileNumberValidator {
    fun extractNationalTenDigits(raw: String?): String? {
        val digits = raw?.filter { it.isDigit() }.orEmpty()
        val tenDigits = when {
            digits.length == 10 -> digits
            digits.length == 12 && digits.startsWith("91") -> digits.substring(2)
            digits.length == 11 && digits.startsWith("0") -> digits.substring(1)
            else -> return null
        }
        return if (tenDigits.length == 10 && tenDigits.first() in '6'..'9') tenDigits else null
    }

    fun isValid(raw: String?): Boolean = extractNationalTenDigits(raw) != null

    fun validateErrorMessage(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isBlank()) {
            return "कृपया मोबाइल नंबर जोड़ें (Mobile number add karein)"
        }
        if (!isValid(trimmed)) {
            return "कृपया सही 10 अंकों का मान्य मोबाइल नंबर दर्ज करें (उदा. 9876543210)"
        }
        return null
    }
}

/**
 * Mandatory Post-OTP Login Bio-Data Update Modal Panel.
 * Opens immediately after OTP login when the user's bio-data or mobile number is incomplete.
 * Enforces mandatory 10-digit mobile number validation and preserves strict gender lock rules.
 */
@Composable
fun PostLoginBioDataModalDialog(
    currentUser: SamajMember,
    serverValidationError: String? = null,
    onSaveBioData: (
        fullName: String,
        phoneNumber: String,
        gender: MemberGender,
        gotra: String,
        age: Int,
        state: String,
        district: String,
        villageOrCity: String,
        education: String
    ) -> Unit
) {
    val isGenderLocked = currentUser.isGenderLocked
    val initialName = currentUser.fullName.takeIf { it.isNotBlank() && it != "समाज सदस्य" }.orEmpty()

    var fullName by remember(currentUser.uid, currentUser.fullName) {
        mutableStateOf(initialName)
    }
    var phoneInput by remember(currentUser.uid, currentUser.publicPhoneIfAllowed) {
        mutableStateOf(currentUser.publicPhoneIfAllowed.trim())
    }
    var selectedGender by remember(currentUser.uid, currentUser.gender) {
        mutableStateOf(currentUser.gender)
    }
    var gotra by remember(currentUser.uid, currentUser.gotraOrLineage) {
        mutableStateOf(currentUser.gotraOrLineage.trim())
    }
    var ageText by remember(currentUser.uid, currentUser.age) {
        mutableStateOf(if (currentUser.age > 0) currentUser.age.toString() else "")
    }
    var stateInput by remember(currentUser.uid, currentUser.state) {
        mutableStateOf(currentUser.state.trim())
    }
    var districtInput by remember(currentUser.uid, currentUser.district) {
        mutableStateOf(currentUser.district.trim())
    }
    var villageOrCityInput by remember(currentUser.uid, currentUser.villageOrWard, currentUser.tehsilOrCity) {
        mutableStateOf(currentUser.villageOrWard.ifBlank { currentUser.tehsilOrCity }.trim())
    }
    var educationInput by remember(currentUser.uid, currentUser.education) {
        mutableStateOf(currentUser.education.trim())
    }

    var fullNameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var genderError by remember { mutableStateOf<String?>(null) }
    var ageError by remember { mutableStateOf<String?>(null) }
    var locationError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = { /* Mandatory onboarding modal — user must save valid mobile & bio-data to continue */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f))
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(2.dp, HeritageGold),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("post_login_biodata_modal")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Royal Heritage Header Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                                )
                            )
                            .padding(horizontal = 18.dp, vertical = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = BrightGold.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, BrightGold)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = "सदस्य बायो-डेटा सत्यापन",
                                        tint = BrightGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "ओड राजपूत समाज • बायो-डेटा अपडेट",
                                        color = BrightGold,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "अपना बायो-डेटा और मोबाइल नंबर जोड़ें",
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "आगे बढ़ने के लिए मान्य 10 अंकों का मोबाइल नंबर और मुख्य बायो-डेटा जानकारी भरना अनिवार्य है।",
                                color = SoftGoldCream,
                                fontSize = 11.8.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    // Scrollable Bio-Data Form Body
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 1. MANDATORY MOBILE NUMBER FIELD (TOP PRIORITY)
                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { raw ->
                                phoneInput = raw.filter { it.isDigit() || it == '+' }.take(13)
                                phoneError = null
                            },
                            label = { Text("मोबाइल नंबर (Mobile Number) *") },
                            placeholder = { Text("उदा. 9876543210 या +919876543210") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.PhoneAndroid,
                                    contentDescription = "मोबाइल नंबर",
                                    tint = if (phoneError != null) AlertCrimson else SaffronPrimary
                                )
                            },
                            isError = phoneError != null,
                            supportingText = {
                                if (phoneError != null) {
                                    Text(
                                        text = phoneError ?: "",
                                        color = AlertCrimson,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.testTag("post_login_phone_error")
                                    )
                                } else {
                                    Text(
                                        text = "अनिवार्य: सही 10 अंकों का मोबाइल नंबर दर्ज करें।",
                                        color = TextMutedBrown,
                                        fontSize = 11.sp
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                unfocusedBorderColor = HeritageGold,
                                errorBorderColor = AlertCrimson
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("post_login_phone_input")
                        )

                        // 2. FULL NAME FIELD
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it.take(100)
                                fullNameError = null
                            },
                            label = { Text("पूरा नाम (Full Name) *") },
                            placeholder = { Text("उदा. ठाकुर राजवीर सिंह ओड") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Badge,
                                    contentDescription = "पूरा नाम",
                                    tint = SaffronPrimary
                                )
                            },
                            isError = fullNameError != null,
                            supportingText = fullNameError?.let { err ->
                                {
                                    Text(
                                        text = err,
                                        color = AlertCrimson,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                unfocusedBorderColor = HeritageGold,
                                errorBorderColor = AlertCrimson
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("post_login_full_name_input")
                        )

                        // 3. STRICT GENDER FIELD (LOCKED READ-ONLY IF ALREADY SET)
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = if (isGenderLocked) {
                                    "लिंग (Gender — 🔒 Locked / बदला नहीं जा सकता)"
                                } else {
                                    "लिंग चुनें (Gender — Male / Female) *"
                                },
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalMaroon,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )

                            if (isGenderLocked) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SoftGoldCream.copy(alpha = 0.8f),
                                    border = BorderStroke(1.2.dp, HeritageGold),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("post_login_gender_locked_display")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "जेंडर लॉक है",
                                            tint = RoyalMaroon,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${currentUser.gender.hindiLabel} • लॉक्ड (बदला नहीं जा सकता)",
                                            color = RoyalMaroon,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    listOf(MemberGender.MALE, MemberGender.FEMALE).forEach { genderOption ->
                                        val isSelected = selectedGender == genderOption
                                        val accentBg = if (genderOption == MemberGender.MALE) Color(0xFF1565C0) else Color(0xFFAD1457)
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable {
                                                    selectedGender = genderOption
                                                    genderError = null
                                                }
                                                .testTag("post_login_gender_${genderOption.name.lowercase()}"),
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isSelected) accentBg else SoftGoldCream.copy(alpha = 0.65f),
                                            border = BorderStroke(
                                                width = if (isSelected) 1.8.dp else 1.2.dp,
                                                color = if (isSelected) DeepMaroon else HeritageGold
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = if (genderOption == MemberGender.MALE) "♂ पुरुष (Male)" else "♀ महिला (Female)",
                                                    color = if (isSelected) Color.White else RoyalMaroon,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 12.5.sp
                                                )
                                            }
                                        }
                                    }
                                }
                                if (genderError != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = genderError ?: "",
                                        color = AlertCrimson,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "⚠️ एक बार सहेजने के बाद जेंडर स्थायी रूप से लॉक हो जाएगा।",
                                        color = TextMutedBrown,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        // 4. GOTRA & AGE ROW
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = gotra,
                                onValueChange = { gotra = it.take(80) },
                                label = { Text("गोत्र / वंश (Gotra)") },
                                placeholder = { Text("चौहान / सोलंकी") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SaffronPrimary,
                                    unfocusedBorderColor = HeritageGold
                                ),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .testTag("post_login_gotra_input")
                            )
                            OutlinedTextField(
                                value = ageText,
                                onValueChange = { raw ->
                                    ageText = raw.filter { it.isDigit() }.take(3)
                                    ageError = null
                                },
                                label = { Text("आयु (Age)") },
                                placeholder = { Text("28") },
                                isError = ageError != null,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SaffronPrimary,
                                    unfocusedBorderColor = HeritageGold,
                                    errorBorderColor = AlertCrimson
                                ),
                                modifier = Modifier
                                    .weight(0.7f)
                                    .testTag("post_login_age_input")
                            )
                        }
                        if (ageError != null) {
                            Text(
                                text = ageError ?: "",
                                color = AlertCrimson,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // 5. STATE & DISTRICT ROW
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = stateInput,
                                onValueChange = {
                                    stateInput = it.take(80)
                                    locationError = null
                                },
                                label = { Text("राज्य (State) *") },
                                placeholder = { Text("राजस्थान") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = SaffronPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SaffronPrimary,
                                    unfocusedBorderColor = HeritageGold
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("post_login_state_input")
                            )
                            OutlinedTextField(
                                value = districtInput,
                                onValueChange = {
                                    districtInput = it.take(80)
                                    locationError = null
                                },
                                label = { Text("जिला (District) *") },
                                placeholder = { Text("जयपुर") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SaffronPrimary,
                                    unfocusedBorderColor = HeritageGold
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("post_login_district_input")
                            )
                        }
                        if (locationError != null) {
                            Text(
                                text = locationError ?: "",
                                color = AlertCrimson,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // 6. VILLAGE / CITY & EDUCATION
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = villageOrCityInput,
                                onValueChange = { villageOrCityInput = it.take(100) },
                                label = { Text("गाँव / शहर") },
                                placeholder = { Text("गाँव या शहर") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SaffronPrimary,
                                    unfocusedBorderColor = HeritageGold
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("post_login_village_input")
                            )
                            OutlinedTextField(
                                value = educationInput,
                                onValueChange = { educationInput = it.take(100) },
                                label = { Text("शिक्षा") },
                                placeholder = { Text("स्नातक") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.School,
                                        contentDescription = null,
                                        tint = SaffronPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SaffronPrimary,
                                    unfocusedBorderColor = HeritageGold
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("post_login_education_input")
                            )
                        }

                        // Prominent Combined Validation Error Banner right above Save CTA
                        val topErrorMessage = phoneError
                            ?: fullNameError
                            ?: genderError
                            ?: ageError
                            ?: locationError
                            ?: serverValidationError
                        if (!topErrorMessage.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = AlertCrimson.copy(alpha = 0.1f),
                                border = BorderStroke(1.2.dp, AlertCrimson),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("post_login_validation_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ErrorOutline,
                                        contentDescription = "त्रुटि",
                                        tint = AlertCrimson,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = topErrorMessage,
                                        color = AlertCrimson,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }

                        // Primary Save & Continue CTA Button
                        Button(
                            onClick = {
                                val pErr = MobileNumberValidator.validateErrorMessage(phoneInput)
                                val nErr = if (fullName.trim().length < 2) {
                                    "कृपया अपना पूरा नाम दर्ज करें"
                                } else null
                                val effectiveGender = if (isGenderLocked) currentUser.gender else selectedGender
                                val gErr = if (effectiveGender == MemberGender.UNSPECIFIED) {
                                    "कृपया पुरुष (Male) या महिला (Female) चुनें"
                                } else null
                                val trimmedAge = ageText.trim()
                                val parsedAge = if (trimmedAge.isBlank()) {
                                    0
                                } else {
                                    trimmedAge.toIntOrNull()
                                }
                                val aErr = if (trimmedAge.isNotBlank() && (parsedAge == null || parsedAge !in 1..120)) {
                                    "कृपया मान्य आयु (1 से 120 वर्ष) दर्ज करें"
                                } else null
                                val locErr = if (stateInput.trim().isBlank() || districtInput.trim().isBlank()) {
                                    "कृपया अपना राज्य (State) और जिला (District) दर्ज करें"
                                } else null

                                phoneError = pErr
                                fullNameError = nErr
                                genderError = gErr
                                ageError = aErr
                                locationError = locErr

                                if (pErr != null || nErr != null || gErr != null || aErr != null || locErr != null) {
                                    return@Button
                                }

                                onSaveBioData(
                                    fullName.trim(),
                                    phoneInput.trim(),
                                    effectiveGender,
                                    gotra.trim(),
                                    parsedAge ?: 0,
                                    stateInput.trim(),
                                    districtInput.trim(),
                                    villageOrCityInput.trim(),
                                    educationInput.trim()
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("post_login_save_biodata_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = "बायो-डेटा सहेजें",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "बायो-डेटा सहेजें और आगे बढ़ें",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
