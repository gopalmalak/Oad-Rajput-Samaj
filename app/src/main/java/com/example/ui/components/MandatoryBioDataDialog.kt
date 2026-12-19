package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AreaType
import com.example.model.LgdLocationRegistry
import com.example.model.MemberGender
import com.example.model.SamajMember
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.PrivacyGreen
import com.example.ui.theme.PrivacyGreenTint
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown

/**
 * Mandatory Bio-Data Dialog for first-time user onboarding.
 * Non-cancelable, keyboard-safe, validates all fields with Hindi inline error messages,
 * supports photo picker and LGD hierarchical cascading location selectors.
 */
@Composable
fun MandatoryBioDataDialog(
    currentUser: SamajMember,
    isPhoneVerifiedByAuth: Boolean = false,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onSaveBioData: (
        fullName: String,
        photoUrl: String,
        age: Int,
        gender: MemberGender,
        state: String,
        district: String,
        tehsil: String,
        areaType: AreaType,
        areaName: String,
        mobileNumber: String
    ) -> Unit
) {
    // Non-cancelable: intercept Back press completely
    BackHandler { /* Do nothing - modal cannot be dismissed */ }

    // Form Field States prefilled from currentUser if available
    var fullName by remember(currentUser.uid, currentUser.fullName) {
        mutableStateOf(currentUser.fullName.takeIf { it.isNotBlank() && it != "समाज सदस्य" }.orEmpty())
    }
    var photoUrl by remember(currentUser.uid, currentUser.photoUrl, currentUser.photoStatusLabel) {
        mutableStateOf(currentUser.photoUrl.ifBlank { currentUser.photoStatusLabel.orEmpty() })
    }
    var ageText by remember(currentUser.uid, currentUser.age) {
        mutableStateOf(if (currentUser.age > 0) currentUser.age.toString() else "")
    }
    var selectedGender by remember(currentUser.uid, currentUser.gender) {
        mutableStateOf(currentUser.gender)
    }

    val rawDefaultPhone = currentUser.publicPhoneIfAllowed.ifBlank { currentUser.mobileNumber }.trim()
    val prefilledTenDigits = MobileNumberValidator.extractNationalTenDigits(rawDefaultPhone)
        ?: rawDefaultPhone.filter { it.isDigit() }.takeLast(10)
    var phoneInput by remember(currentUser.uid, rawDefaultPhone) {
        mutableStateOf(prefilledTenDigits)
    }
    val isPhoneLocked = isPhoneVerifiedByAuth && MobileNumberValidator.isValid(prefilledTenDigits)

    // Location States
    var areaType by remember(currentUser.uid, currentUser.areaType) {
        mutableStateOf(currentUser.areaType)
    }
    var selectedState by remember(currentUser.uid, currentUser.state) {
        mutableStateOf(currentUser.state.ifBlank { "राजस्थान (Rajasthan)" })
    }
    var selectedDistrict by remember(currentUser.uid, currentUser.district) {
        mutableStateOf(currentUser.district.trim())
    }
    var tehsilInput by remember(currentUser.uid, currentUser.tehsilOrCity, currentUser.tehsil) {
        mutableStateOf(currentUser.tehsil.ifBlank { currentUser.tehsilOrCity }.trim())
    }
    var areaNameInput by remember(currentUser.uid, currentUser.villageOrWard, currentUser.areaName) {
        mutableStateOf(currentUser.areaName.ifBlank { currentUser.villageOrWard }.trim())
    }

    // LGD Lists
    val statesList = remember { LgdLocationRegistry.getStates() }
    val districtsList = remember { LgdLocationRegistry.getDistricts(selectedState) }

    var isStateManual by remember { mutableStateOf(selectedState.isNotBlank() && selectedState !in statesList) }
    var isDistrictManual by remember { mutableStateOf(districtsList.isEmpty() || (selectedDistrict.isNotBlank() && selectedDistrict !in districtsList)) }

    // Validation error states
    var fullNameError by remember { mutableStateOf<String?>(null) }
    var photoError by remember { mutableStateOf<String?>(null) }
    var ageError by remember { mutableStateOf<String?>(null) }
    var genderError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var locationError by remember { mutableStateOf<String?>(null) }

    // Photo picker launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            photoUrl = uri.toString()
            photoError = null
        }
    }

    Dialog(
        onDismissRequest = {},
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
                .background(Color.Black.copy(alpha = 0.7f))
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(2.dp, HeritageGold),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mandatory_biodata_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Royal Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                                )
                            )
                            .padding(horizontal = 18.dp, vertical = 18.dp)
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
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = BrightGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "ओड राजपूत समाज • अनिवार्य प्रोफ़ाइल पंजीकरण",
                                        color = BrightGold,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "अपनी पूरी जानकारी दर्ज करें",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "समुदाय डायरेक्टरी और सुरक्षित संचार के लिए सभी विवरण भरना अनिवार्य है।",
                                color = SoftGoldCream,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 17.sp
                            )
                        }
                    }

                    // Form Body
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (!errorMessage.isNullOrBlank()) {
                            Surface(
                                color = AlertCrimson.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, AlertCrimson)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ErrorOutline,
                                        contentDescription = null,
                                        tint = AlertCrimson,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = errorMessage,
                                        color = AlertCrimson,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // =====================================================
                        // 1. PROFILE PHOTO (Required)
                        // =====================================================
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "1. प्रोफ़ाइल फोटो (Required) *",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalMaroon
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Box(
                                modifier = Modifier
                                    .clickable {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                    .testTag("mandatory_photo_avatar_btn"),
                                contentAlignment = Alignment.BottomEnd
                            ) {
                                RoyalMemberAvatar(
                                    initials = fullName.trim().firstOrNull()?.toString() ?: "ओ",
                                    size = 96.dp,
                                    isVerified = currentUser.isVerifiedMember,
                                    avatarStyleId = if (photoUrl.isNotBlank()) 4 else 0,
                                    photoUrl = photoUrl.takeIf { it.isNotBlank() }
                                )

                                Surface(
                                    shape = CircleShape,
                                    color = SaffronPrimary,
                                    border = BorderStroke(2.dp, Color.White),
                                    shadowElevation = 4.dp,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.AddAPhoto,
                                            contentDescription = "फोटो चुनें",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            if (photoError != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = photoError!!,
                                    color = AlertCrimson,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // =====================================================
                        // 2. FULL NAME
                        // =====================================================
                        Column(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = {
                                    fullName = it
                                    fullNameError = null
                                },
                                label = { Text("पूरा नाम (Full Name) *") },
                                placeholder = { Text("उदा. कुंवर विक्रम सिंह ओड") },
                                singleLine = true,
                                isError = fullNameError != null,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = HeritageGold,
                                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.5f),
                                    focusedLabelColor = RoyalMaroon
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("mandatory_fullname_input")
                            )
                            if (fullNameError != null) {
                                Text(
                                    text = fullNameError!!,
                                    color = AlertCrimson,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                                )
                            }
                        }

                        // =====================================================
                        // 3. AGE (13 to 120)
                        // =====================================================
                        Column(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = ageText,
                                onValueChange = {
                                    ageText = it.filter { ch -> ch.isDigit() }
                                    ageError = null
                                },
                                label = { Text("आयु (Age in Years) *") },
                                placeholder = { Text("उदा. 25") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = ageError != null,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = HeritageGold,
                                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.5f),
                                    focusedLabelColor = RoyalMaroon
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("mandatory_age_input")
                            )
                            if (ageError != null) {
                                Text(
                                    text = ageError!!,
                                    color = AlertCrimson,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                                )
                            }
                        }

                        // =====================================================
                        // 4. GENDER (Male / Female Selection Chips)
                        // =====================================================
                        TogglesSectionGender(
                            selectedGender = selectedGender,
                            genderError = genderError,
                            onGenderSelected = {
                                selectedGender = it
                                genderError = null
                            }
                        )

                        // =====================================================
                        // 5. MOBILE NUMBER
                        // =====================================================
                        Column(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = phoneInput,
                                onValueChange = {
                                    if (!isPhoneLocked) {
                                        phoneInput = it.filter { ch -> ch.isDigit() }
                                        phoneError = null
                                    }
                                },
                                label = { Text("मोबाइल नंबर (Mobile Number) *") },
                                placeholder = { Text("10 अंकों का मोबाइल नंबर (उदा. 9876543210)") },
                                singleLine = true,
                                readOnly = isPhoneLocked,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                isError = phoneError != null,
                                trailingIcon = {
                                    if (isPhoneLocked) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "सत्यापित",
                                            tint = PrivacyGreen
                                        )
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = HeritageGold,
                                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.5f),
                                    focusedLabelColor = RoyalMaroon,
                                    disabledBorderColor = PrivacyGreen,
                                    disabledTextColor = TextDarkBrown
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("mandatory_phone_input")
                            )
                            if (isPhoneLocked) {
                                Text(
                                    text = "✔ यह मोबाइल नंबर आपके ओटीपी लॉगिन से सत्यापित है।",
                                    color = PrivacyGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                                )
                            }
                            if (phoneError != null) {
                                Text(
                                    text = phoneError!!,
                                    color = AlertCrimson,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                                )
                            }
                        }

                        // =====================================================
                        // 6. GEOGRAPHIC LOCATION (State, District, Area Type, Tehsil, Village/City)
                        // =====================================================
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(SoftGoldCream.copy(alpha = 0.4f))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "📍 भौगोलिक विवरण (Geographic Location) *",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalMaroon
                            )

                            // State Selector
                            _MandatoryStateSelector(
                                selectedState = selectedState,
                                statesList = statesList,
                                isStateManual = isStateManual,
                                onManualToggle = { manual ->
                                    isStateManual = manual
                                    if (manual) selectedState = ""
                                },
                                onStateSelected = { state ->
                                    selectedState = state
                                    val dList = LgdLocationRegistry.getDistricts(state)
                                    selectedDistrict = dList.firstOrNull() ?: ""
                                    isDistrictManual = dList.isEmpty()
                                }
                            )

                            // District Selector (with manual fallback)
                            _MandatoryDistrictSelector(
                                selectedState = selectedState,
                                selectedDistrict = selectedDistrict,
                                districtsList = districtsList,
                                isDistrictManual = isDistrictManual,
                                onManualToggle = { manual ->
                                    isDistrictManual = manual
                                    if (manual) selectedDistrict = ""
                                },
                                onDistrictSelected = { dist ->
                                    selectedDistrict = dist
                                }
                            )

                            // Area Type Toggle (Village vs City)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .border(1.2.dp, HeritageGold, RoundedCornerShape(12.dp))
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AreaType.entries.forEach { type ->
                                    val selected = areaType == type
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { areaType = type }
                                            .testTag("mandatory_areatype_${type.name.lowercase()}"),
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) SaffronPrimary else Color.Transparent
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = if (type == AreaType.RURAL) "ग्रामीण (Village)" else "शहरी (City)",
                                                color = if (selected) Color.White else RoyalMaroon,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp
                                            )
                                        }
                                    }
                                }
                            }

                            // Tehsil Input
                            OutlinedTextField(
                                value = tehsilInput,
                                onValueChange = { tehsilInput = it },
                                label = { Text("तहसील / ब्लॉक (Tehsil / Block) *") },
                                placeholder = { Text("उदा. पाटन / ब्यावर / आगर") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = HeritageGold,
                                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.5f),
                                    focusedLabelColor = RoyalMaroon
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Village / City Name Input (dynamic label)
                            val areaNameLabel = if (areaType == AreaType.RURAL) "गाँव का नाम (Village Name) *" else "वार्ड / शहर का नाम (Ward / City Name) *"
                            OutlinedTextField(
                                value = areaNameInput,
                                onValueChange = { areaNameInput = it },
                                label = { Text(areaNameLabel) },
                                placeholder = { Text(if (areaType == AreaType.RURAL) "उदा. धानोता" else "उदा. वार्ड नंबर 12") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = HeritageGold,
                                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.5f),
                                    focusedLabelColor = RoyalMaroon
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (locationError != null) {
                                Text(
                                    text = locationError!!,
                                    color = AlertCrimson,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // =====================================================
                        // 7. SUBMIT BUTTON ("Save and continue")
                        // =====================================================
                        Button(
                            onClick = {
                                // Validate all fields
                                val cleanName = fullName.trim()
                                val cleanPhone = phoneInput.trim()
                                val ageVal = ageText.toIntOrNull() ?: 0

                                var hasError = false
                                if (photoUrl.isBlank()) {
                                    photoError = "कृपया प्रोफ़ाइल फोटो चुनें (Profile photo required)"
                                    hasError = true
                                }
                                if (cleanName.isBlank() || cleanName == "समाज सदस्य") {
                                    fullNameError = "कृपया अपना पूरा नाम दर्ज करें"
                                    hasError = true
                                }
                                if (ageVal !in 13..120) {
                                    ageError = "आयु 13 से 120 वर्ष के बीच होनी चाहिए"
                                    hasError = true
                                }
                                if (selectedGender == MemberGender.UNSPECIFIED) {
                                    genderError = "कृपया अपना जेंडर चुनें (Male / Female)"
                                    hasError = true
                                }
                                val tenDigits = MobileNumberValidator.extractNationalTenDigits(cleanPhone)
                                if (tenDigits == null) {
                                    phoneError = MobileNumberValidator.validateErrorMessage(cleanPhone)
                                    hasError = true
                                }
                                if (selectedState.isBlank() || selectedDistrict.isBlank() || tehsilInput.isBlank() || areaNameInput.isBlank()) {
                                    locationError = "कृपया सभी भौगोलिक विवरण (राज्य, जिला, तहसील, गाँव/शहर) भरें"
                                    hasError = true
                                }

                                if (!hasError && tenDigits != null) {
                                    onSaveBioData(
                                        cleanName,
                                        photoUrl.trim(),
                                        ageVal,
                                        selectedGender,
                                        selectedState.trim(),
                                        selectedDistrict.trim(),
                                        tehsilInput.trim(),
                                        areaType,
                                        areaNameInput.trim(),
                                        tenDigits
                                    )
                                }
                            },
                            enabled = !isLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SaffronPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("mandatory_save_biodata_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.5.dp
                                )
                            } else {
                                Text(
                                    text = "सहेजें और आगे बढ़ें (Save and Continue)",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TogglesSectionGender(
    selectedGender: MemberGender,
    genderError: String?,
    onGenderSelected: (MemberGender) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "जेंडर (Gender) *",
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = RoyalMaroon
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf(MemberGender.MALE to "पुरुष (Male)", MemberGender.FEMALE to "महिला (Female)").forEach { (genderEnum, label) ->
                val selected = selectedGender == genderEnum
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onGenderSelected(genderEnum) }
                        .testTag("mandatory_gender_${genderEnum.name.lowercase()}"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) DeepMaroon else SoftGoldCream,
                    border = BorderStroke(1.4.dp, if (selected) HeritageGold else HeritageGold.copy(alpha = 0.5f))
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (selected) Color.White else TextDarkBrown,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
        if (genderError != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = genderError,
                color = AlertCrimson,
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

@Composable
private fun _MandatoryStateSelector(
    selectedState: String,
    statesList: List<String>,
    isStateManual: Boolean,
    onManualToggle: (Boolean) -> Unit,
    onStateSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "राज्य (State) *", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
            if (statesList.isNotEmpty()) {
                Surface(
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onManualToggle(!isStateManual) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isStateManual) SaffronPrimary else SoftGoldCream,
                    border = BorderStroke(1.dp, HeritageGold)
                ) {
                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isStateManual) Icons.AutoMirrored.Filled.List else Icons.Default.Keyboard,
                            contentDescription = null,
                            tint = if (isStateManual) Color.White else DeepSaffron,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (isStateManual) "सूची से चुनें" else "खुद टाइप करें",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isStateManual) Color.White else RoyalMaroon
                        )
                    }
                }
            }
        }

        if (isStateManual || statesList.isEmpty()) {
            OutlinedTextField(
                value = selectedState,
                onValueChange = onStateSelected,
                placeholder = { Text("राज्य का नाम दर्ज करें") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HeritageGold,
                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Box {
                Surface(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { expanded = true },
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    border = BorderStroke(1.2.dp, HeritageGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = selectedState.ifBlank { "राज्य चुनें..." }, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDarkBrown)
                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = DeepSaffron)
                    }
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    statesList.forEach { st ->
                        DropdownMenuItem(
                            text = { Text(st, fontWeight = FontWeight.Bold) },
                            onClick = {
                                onStateSelected(st)
                                expanded = false
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("➕ अन्य (खुद टाइप करें)", fontWeight = FontWeight.Bold, color = DeepSaffron) },
                        onClick = {
                            onManualToggle(true)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun _MandatoryDistrictSelector(
    selectedState: String,
    selectedDistrict: String,
    districtsList: List<String>,
    isDistrictManual: Boolean,
    onManualToggle: (Boolean) -> Unit,
    onDistrictSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "जिला (District) *", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
            if (districtsList.isNotEmpty()) {
                Surface(
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onManualToggle(!isDistrictManual) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isDistrictManual) SaffronPrimary else SoftGoldCream,
                    border = BorderStroke(1.dp, HeritageGold)
                ) {
                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isDistrictManual) Icons.AutoMirrored.Filled.List else Icons.Default.Keyboard,
                            contentDescription = null,
                            tint = if (isDistrictManual) Color.White else DeepSaffron,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (isDistrictManual) "सूची से चुनें" else "खुद टाइप करें",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDistrictManual) Color.White else RoyalMaroon
                        )
                    }
                }
            }
        }

        if (isDistrictManual || districtsList.isEmpty()) {
            OutlinedTextField(
                value = selectedDistrict,
                onValueChange = onDistrictSelected,
                placeholder = { Text("जिला का नाम दर्ज करें") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HeritageGold,
                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Box {
                Surface(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { expanded = true },
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    border = BorderStroke(1.2.dp, HeritageGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = selectedDistrict.ifBlank { "जिला चुनें..." }, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDarkBrown)
                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = DeepSaffron)
                    }
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    districtsList.forEach { dist ->
                        DropdownMenuItem(
                            text = { Text(dist, fontWeight = FontWeight.Bold) },
                            onClick = {
                                onDistrictSelected(dist)
                                expanded = false
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("➕ अन्य (खुद टाइप करें)", fontWeight = FontWeight.Bold, color = DeepSaffron) },
                        onClick = {
                            onManualToggle(true)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

/**
 * Full-screen Royal Heritage loading gate shown immediately after Firebase Auth sign-in
 * while fetching `users/{uid}` from Firestore. Blocks access to Home/Reels/Posts/Chats/Directory
 * and prevents flashing the form before the fetch completes.
 */
@Composable
fun BioDataGateLoadingScreen() {
    BackHandler { /* Gate active — block back navigation */ }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
            .testTag("biodata_gate_loading_screen"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(2.dp, HeritageGold),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = SoftGoldCream,
                    border = BorderStroke(1.5.dp, HeritageGold),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            color = SaffronPrimary,
                            strokeWidth = 3.5.dp,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
                Text(
                    text = "प्रोफ़ाइल जानकारी सत्यापित हो रही है...",
                    color = RoyalMaroon,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "कृपया प्रतीक्षा करें, आपका विवरण सर्वर से लोड किया जा रहा है।",
                    color = TextMutedBrown,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

/**
 * Full-screen Royal Heritage retry gate shown if fetching `users/{uid}` fails due to
 * poor internet or transient errors. Never bypasses the gate or overwrites existing data.
 */
@Composable
fun BioDataGateRetryScreen(
    errorMessageHindi: String?,
    onRetry: () -> Unit
) {
    BackHandler { /* Gate active — block back navigation */ }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
            .testTag("biodata_gate_retry_screen"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(2.dp, HeritageGold),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = AlertCrimson.copy(alpha = 0.12f),
                    border = BorderStroke(1.5.dp, AlertCrimson),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = "इंटरनेट कनेक्शन त्रुटि",
                            tint = AlertCrimson,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Text(
                    text = "कनेक्शन में समस्या आई",
                    color = RoyalMaroon,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = errorMessageHindi?.takeIf { it.isNotBlank() }
                        ?: "प्रोफ़ाइल जानकारी लोड नहीं हो सकी। कृपया अपना इंटरनेट कनेक्शन जांचें और पुनः प्रयास करें।",
                    color = TextMutedBrown,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("biodata_gate_retry_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "पुनः प्रयास करें (Retry)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Solid Royal Heritage backdrop rendered behind MandatoryBioDataDialog so the main app
 * (Home, Reels, Posts, Chats, Directory, and all AdMob placements) stays completely unmounted
 * until the user finishes mandatory onboarding.
 */
@Composable
fun BioDataGateLockedBackdrop() {
    BackHandler { /* Gate active — block back navigation */ }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    )
}

