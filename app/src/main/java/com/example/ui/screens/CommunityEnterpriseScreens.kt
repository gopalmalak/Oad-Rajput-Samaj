package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.BloodGroup
import com.example.model.DharmashalaBookingRecord
import com.example.ui.components.MemberVerificationBadge
import com.example.ui.components.NonGovtEntityDisclaimerBanner
import com.example.ui.components.SuperAdminIdentity
import com.example.ui.components.SuperAdminVerifiedBadge
import com.example.model.DharmashalaStayListing
import com.example.model.DigitalDonationReceipt
import com.example.model.DigitalSamajIdCardMeta
import com.example.model.DonationCauseItem
import com.example.model.LegalAidAdvisorProfile
import com.example.model.LegalAidCategory
import com.example.model.SamajMember
import com.example.model.SamajPanchayatPoll
import com.example.model.StayFacilityCategory
import com.example.ui.components.MaaJasmaDivinePortraitFrame
import com.example.ui.components.RoyalMemberAvatar
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.IvoryBackground
import com.example.ui.theme.PrivacyGreen
import com.example.ui.theme.PrivacyGreenTint
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown
import com.example.viewmodel.SamajUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin

// ============================================================================
// MODULE 6: VERIFIED DIGITAL SAMAJ ID CARD (डिजिटल पहचान पत्र)
// ============================================================================

@Composable
fun VerifiedDigitalIdCardSection(
    uiState: SamajUiState,
    onToggleOrientation: () -> Unit,
    onDownloadOrShareCard: (String) -> Unit
) {
    val context = LocalContext.current
    val member = uiState.currentUser
    val meta = uiState.digitalIdCardMeta
    val bloodGroupLabel = uiState.currentUserBloodGroup.label

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("digital_id_card_section"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Orientation & Quick Controls Header
        item {
            Surface(
                color = CardPureWhite,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.2.dp, HeritageGold)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "सत्यापित डिजिटल समाज पहचान पत्र",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                        Text(
                            text = "समाज भवन, पाटन धाम धर्मशाला एवं महासम्मेलन में QR स्कैन द्वारा मान्य",
                            fontSize = 11.sp,
                            color = TextMutedBrown
                        )
                    }

                    OutlinedButton(
                        onClick = onToggleOrientation,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, SaffronPrimary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("toggle_id_orientation_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ScreenRotation,
                            contentDescription = null,
                            tint = SaffronPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (uiState.isDigitalIdHorizontal) "लंबवत (Vertical)" else "क्षैतिज (Horizontal)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon
                        )
                    }
                }
            }
        }

        // The Royal Digital Samaj ID Badge (Vertical or Horizontal)
        item {
            RoyalSamajDigitalIdBadge(
                member = member,
                bloodGroupLabel = bloodGroupLabel,
                meta = meta,
                isHorizontal = uiState.isDigitalIdHorizontal
            )
        }

        // Non-Government Disclaimer Banner (Policy Compliance)
        item {
            NonGovtEntityDisclaimerBanner()
        }

        // Download / Share Action Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        onDownloadOrShareCard("आपका डिजिटल पहचान पत्र (${meta.membershipIdNumber}) फोन में सुरक्षित कर लिया गया है!")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("download_digital_id_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalMaroon,
                        contentColor = Color.White
                    ),
                    border = BorderStroke(1.4.dp, BrightGold)
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        tint = BrightGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "कार्ड डाउनलोड करें",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }

                Button(
                    onClick = {
                        val shareText = buildString {
                            append("॥ जय सती शिरोमणि माता जसमा ओडन ॥\n")
                            append("👑 ओड राजपूत समाज — सत्यापित डिजिटल पहचान पत्र\n\n")
                            append("• सदस्य नाम: ${member.fullName}\n")
                            append("• सदस्यता क्रमांक: ${meta.membershipIdNumber}\n")
                            append("• गोत्र / वंश: ${member.gotraOrLineage}\n")
                            append("• ब्लड ग्रुप: $bloodGroupLabel\n")
                            append("• स्थान: ${member.villageOrWard}, ${member.district} (${member.state})\n")
                            append("• पद / कार्य: ${member.designation}\n")
                            append("• सत्यापन: ${meta.issuingAuthorityHindi} (गैर-सरकारी संस्था)\n\n")
                            append("[नोट: यह केवल ओड राजपूत समाज का आंतरिक सामुदायिक पहचान पत्र है, किसी भी सरकारी पहचान पत्र का विकल्प नहीं है।]\n\n")
                            append("📲 ओड राजपूत समाज ऐप डाउनलोड करें:\n")
                            append("https://play.google.com/store/apps/details?id=com.aistudio.oadrajputsamaj.kxmzpq")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(intent, "डिजिटल पहचान पत्र शेयर करें"))
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("share_digital_id_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronPrimary,
                        contentColor = Color.White
                    ),
                    border = BorderStroke(1.4.dp, HeritageGold)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "कार्ड शेयर करें",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Verification Benefits Info Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SoftGoldCream),
                border = BorderStroke(1.2.dp, HeritageGold)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "🛡️ डिजिटल समाज आईडी कार्ड के लाभ:",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "1. पाटन धाम (गुजरात), पुष्कर, हरिद्वार व उज्जैन समाज धर्मशालाओं में कक्ष बुकिंग पर विशेष प्राथमिकता।\n" +
                            "2. अखिल भारतीय ओड राजपूत महासम्मेलन एवं सामूहिक विवाह में त्वरित QR प्रवेश।\n" +
                            "3. आपातकालीन रक्तदान SOS एवं विधिक सहायता प्रकोष्ठ में सत्यापित सदस्य पहचान।",
                        fontSize = 12.sp,
                        color = TextDarkBrown,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun RoyalSamajDigitalIdBadge(
    member: SamajMember,
    bloodGroupLabel: String,
    meta: DigitalSamajIdCardMeta,
    isHorizontal: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("royal_digital_id_badge"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(2.6.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column {
            // Top Royal Suryavanshi Crest & Maa Jasma Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MaaJasmaDivinePortraitFrame(
                        frameWidth = 48.dp,
                        frameHeight = 60.dp,
                        showCaptionBanner = false
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "॥ सूर्यवंश-रघुवंश • जय सती माता जसमा ओडन ॥",
                            color = BrightGold,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "ओड राजपूत समाज — सामुदायिक सदस्यता कार्ड",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${meta.issuingAuthorityHindi} • गैर-सरकारी संस्था",
                            color = SoftGoldCream,
                            fontSize = 9.5.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    // Golden Suryavanshi Sun Emblem Badge
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.28f))
                            .border(1.5.dp, BrightGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "☀️",
                            fontSize = 20.sp
                        )
                    }
                }
            }

            // Gold Foil Strip with Unique Membership ID Number
            Surface(
                color = SoftGoldCream,
                border = BorderStroke(1.dp, HeritageGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Badge,
                            contentDescription = null,
                            tint = RoyalMaroon,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ID: ${meta.membershipIdNumber}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                    }
                    Surface(
                        color = PrivacyGreenTint,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, PrivacyGreen)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = PrivacyGreen,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "सत्यापित सदस्य",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrivacyGreen
                            )
                        }
                    }
                }
            }

            if (isHorizontal) {
                // Horizontal ID Layout
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(92.dp)
                    ) {
                        RoyalMemberAvatar(
                            initials = member.avatarInitials,
                            size = 68.dp,
                            isVerified = true,
                            avatarStyleId = member.avatarStyleId
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = Color(0xFFFFEBEE),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFFC62828))
                        ) {
                            Text(
                                text = "🩸 $bloodGroupLabel",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFC62828),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = member.fullName,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalMaroon,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            MemberVerificationBadge(
                                isSuperAdmin = SuperAdminIdentity.isSuperAdminMember(member),
                                hasBlueTick = member.isBlueTickActive(),
                                iconSize = 14.dp,
                                superAdminTestTag = "digital_id_horizontal_super_admin_badge",
                                blueTickTestTag = "digital_id_horizontal_blue_tick_badge"
                            )
                        }
                        Text(
                            text = member.designation,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepSaffron
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        _IdFieldLine("गोत्र / वंश:", member.gotraOrLineage)
                        _IdFieldLine("शिक्षा:", member.education)
                        _IdFieldLine("ग्राम / शहर:", "${member.villageOrWard}, ${member.tehsilOrCity}")
                        _IdFieldLine("जिला व राज्य:", "${member.district}, ${member.state}")
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        SimulatedSamajQrCodeBox(
                            seedText = meta.qrVerificationToken + member.uid,
                            boxSize = 78.dp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "समाज भवन प्रवेश QR",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon
                        )
                    }
                }
            } else {
                // Vertical Royal Badge Layout
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoyalMemberAvatar(
                            initials = member.avatarInitials,
                            size = 76.dp,
                            isVerified = member.isVerifiedMember,
                            avatarStyleId = member.avatarStyleId,
                            photoUrl = member.photoStatusLabel
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = member.fullName,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RoyalMaroon,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                MemberVerificationBadge(
                                    isSuperAdmin = SuperAdminIdentity.isSuperAdminMember(member),
                                    hasBlueTick = member.isBlueTickActive(),
                                    iconSize = 15.dp,
                                    superAdminTestTag = "digital_id_vertical_super_admin_badge",
                                    blueTickTestTag = "digital_id_vertical_blue_tick_badge"
                                )
                            }
                            Text(
                                text = member.designation,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepSaffron
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    color = SoftGoldCream,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, HeritageGold)
                                ) {
                                    Text(
                                        text = "गोत्र: ${member.gotraOrLineage}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RoyalMaroon,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Surface(
                                    color = Color(0xFFFFEBEE),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, Color(0xFFC62828))
                                ) {
                                    Text(
                                        text = "ब्लड ग्रुप: $bloodGroupLabel",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFC62828),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = HeritageGold.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            _IdFieldLine("सदस्यता क्र.:", meta.membershipIdNumber)
                            val ageEducationLabel = buildList {
                                if (member.age > 0) add("${member.age} वर्ष")
                                if (member.education.isNotBlank()) add(member.education)
                            }.joinToString(" • ").ifBlank { "-" }
                            _IdFieldLine("आयु / शिक्षा:", ageEducationLabel)
                            _IdFieldLine("ग्राम / वार्ड:", "${member.villageOrWard} (${member.tehsilOrCity})")
                            _IdFieldLine("जिला व राज्य:", "${member.district}, ${member.state}")
                            _IdFieldLine("कार्यस्थल:", member.workLocation)
                            _IdFieldLine("वैधता:", meta.validityLabelHindi)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            SimulatedSamajQrCodeBox(
                                seedText = meta.qrVerificationToken + member.uid,
                                boxSize = 88.dp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "स्कैन कर सत्यापित करें",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalMaroon
                            )
                        }
                    }
                }
            }

            // Bottom Community Seal Footer (Explicit Non-Government Entity Compliance)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalMaroon)
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "जारी तिथि: ${meta.issueDateHindi}",
                            color = SoftGoldCream,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "सामुदायिक मुहर: ${meta.authorizedSignatoryHindi} ✓ (गैर-सरकारी)",
                            color = BrightGold,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        text = "यह केवल समाज की आंतरिक पहचान के लिए है • सरकारी दस्तावेज नहीं",
                        color = SoftGoldCream.copy(alpha = 0.85f),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun _IdFieldLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextMutedBrown,
            modifier = Modifier.width(78.dp)
        )
        Text(
            text = value,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextDarkBrown,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun SimulatedSamajQrCodeBox(
    seedText: String,
    boxSize: Dp = 86.dp
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(1.8.dp, HeritageGold),
        modifier = Modifier.size(boxSize)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
        ) {
            val grid = 15
            val cellW = size.width / grid
            val cellH = size.height / grid
            val darkColor = Color(0xFF3E0A12)

            fun isFinderPattern(r: Int, c: Int): Boolean {
                val topLeft = r in 0..4 && c in 0..4
                val topRight = r in 0..4 && c in (grid - 5) until grid
                val bottomLeft = r in (grid - 5) until grid && c in 0..4
                return topLeft || topRight || bottomLeft
            }

            fun drawFinderSquare(startR: Int, startC: Int) {
                for (r in 0..4) {
                    for (c in 0..4) {
                        val border = r == 0 || r == 4 || c == 0 || c == 4
                        val center = r == 2 && c == 2
                        if (border || center) {
                            drawRect(
                                color = darkColor,
                                topLeft = Offset((startC + c) * cellW, (startR + r) * cellH),
                                size = Size(cellW * 0.95f, cellH * 0.95f)
                            )
                        }
                    }
                }
            }

            drawFinderSquare(0, 0)
            drawFinderSquare(0, grid - 5)
            drawFinderSquare(grid - 5, 0)

            val hash = seedText.hashCode()
            for (r in 0 until grid) {
                for (c in 0 until grid) {
                    if (!isFinderPattern(r, c)) {
                        val bit = ((r * 31 + c * 17 + hash) and 3) != 0
                        if (bit) {
                            drawRect(
                                color = darkColor,
                                topLeft = Offset(c * cellW, r * cellH),
                                size = Size(cellW * 0.9f, cellH * 0.9f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VerifiedDigitalIdCardModalDialog(
    member: SamajMember,
    bloodGroupLabel: String,
    meta: DigitalSamajIdCardMeta,
    isHorizontal: Boolean,
    onToggleOrientation: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var downloadedToast by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = IvoryBackground,
            border = BorderStroke(2.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🪪 डिजिटल समाज पहचान पत्र",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onToggleOrientation, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Default.ScreenRotation,
                                contentDescription = "Rotate ID",
                                tint = SaffronPrimary
                            )
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = RoyalMaroon
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                RoyalSamajDigitalIdBadge(
                    member = member,
                    bloodGroupLabel = bloodGroupLabel,
                    meta = meta,
                    isHorizontal = isHorizontal
                )

                Spacer(modifier = Modifier.height(8.dp))

                NonGovtEntityDisclaimerBanner()

                if (downloadedToast) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = PrivacyGreenTint,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, PrivacyGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "✓ डिजिटल पहचान पत्र (${meta.membershipIdNumber}) आपके डिवाइस में सेव हो गया है!",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrivacyGreen,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { downloadedToast = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, tint = BrightGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("डाउनलोड करें", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }

                    Button(
                        onClick = {
                            val shareText = "॥ जय माता जसमा ओडन ॥\nओड राजपूत समाज सत्यापित पहचान पत्र: ${member.fullName} (ID: ${meta.membershipIdNumber}, गोत्र: ${member.gotraOrLineage}, जिला: ${member.district})\n[नोट: यह एक निजी सामुदायिक पहचान पत्र है, किसी भी सरकारी पहचान पत्र का विकल्प नहीं है।]\n📲 ऐप: https://play.google.com/store/apps/details?id=com.aistudio.oadrajputsamaj.kxmzpq"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(intent, "कार्ड शेयर करें"))
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("शेयर करें", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

// ============================================================================
// MODULE 7: TRANSPARENT DONATION & DIGITAL RECEIPT SYSTEM (डिजिटल दान एवं ई-रसीद)
// ============================================================================

@Composable
fun TransparentDonationAndReceiptSection(
    uiState: SamajUiState,
    onDonateAndGenerateReceipt: (
        causeId: String,
        amountInr: Int,
        donorName: String,
        donorGotra: String,
        paymentMethodLabel: String,
        sankalpNote: String
    ) -> Unit,
    onDismissLatestReceipt: () -> Unit
) {
    var selectedCauseForUpiSheet by remember { mutableStateOf<DonationCauseItem?>(null) }
    var inspectedReceipt by remember { mutableStateOf<DigitalDonationReceipt?>(null) }

    val totalRaisedAllCauses = remember(uiState.donationCauses) {
        uiState.donationCauses.sumOf { it.raisedAmountInr }
    }
    val totalDonorsAllCauses = remember(uiState.donationCauses) {
        uiState.donationCauses.sumOf { it.donorsCount }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("donation_receipts_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. TRANSPARENT FUND DASHBOARD SUMMARY HEADER
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalMaroon),
                border = BorderStroke(1.6.dp, BrightGold)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🏛️ श्री पाटन धाम व समाज विकास पारदर्शी कोष",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BrightGold
                            )
                            Text(
                                text = "100% डिजिटल ऑडिटेड फंड • तुरंत आधिकारिक ई-रसीद प्राप्त करें",
                                fontSize = 11.5.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        Surface(
                            color = PrivacyGreen,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "80G मान्य",
                                color = Color.White,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.6f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "कुल एकत्रित समाज निधि",
                                    fontSize = 10.5.sp,
                                    color = SoftGoldCream
                                )
                                Text(
                                    text = _formatInrAmount(totalRaisedAllCauses),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BrightGold
                                )
                            }
                        }
                        Surface(
                            color = Color.Black.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.6f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "कुल भामाशाह व दानदाता",
                                    fontSize = 10.5.sp,
                                    color = SoftGoldCream
                                )
                                Text(
                                    text = "$totalDonorsAllCauses+ सदस्य",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. ACTIVE CAUSES WITH PROGRESS BARS
        if (uiState.donationCauses.isEmpty()) {
            item {
                com.example.ui.components.SamajEmptyStateCard(
                    titleHindi = "अभी कोई जानकारी उपलब्ध नहीं है",
                    subtitleHindi = "सक्रिय समाज ट्रस्ट एवं विकास कोष यहाँ लाइव प्रदर्शित होंगे।"
                )
            }
        } else {
            items(uiState.donationCauses, key = { it.id }) { cause ->
                _DonationCauseCard(
                    cause = cause,
                    onClickDonate = { selectedCauseForUpiSheet = cause }
                )
            }
        }

        // 3. ISSUED DIGITAL E-RECEIPTS HISTORY
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🧾 जारी की गईं डिजिटल ई-रसीदें (${uiState.donationReceipts.size})",
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = RoyalMaroon
                )
                Text(
                    text = "टैप कर रसीद देखें",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepSaffron
                )
            }
        }

        if (uiState.donationReceipts.isEmpty()) {
            item {
                com.example.ui.components.SamajEmptyStateCard(
                    titleHindi = "अभी कोई जानकारी उपलब्ध नहीं है",
                    subtitleHindi = "आपके द्वारा किए गए दान की डिजिटल ई-रसीदें यहाँ सुरक्षित रहेंगी।"
                )
            }
        } else {
            items(uiState.donationReceipts, key = { it.receiptNumber }) { receipt ->
                _CompactReceiptRowCard(
                    receipt = receipt,
                    onViewFullReceipt = { inspectedReceipt = receipt }
                )
            }
        }
    }

    // UPI Payment Bottom Sheet / Modal
    val causeToDonate = selectedCauseForUpiSheet
    if (causeToDonate != null) {
        _UpiDonationPaymentDialog(
            cause = causeToDonate,
            currentUser = uiState.currentUser,
            onDismiss = { selectedCauseForUpiSheet = null },
            onConfirmPayment = { amount, donorName, donorGotra, method, sankalp ->
                onDonateAndGenerateReceipt(
                    causeToDonate.id,
                    amount,
                    donorName,
                    donorGotra,
                    method,
                    sankalp
                )
                selectedCauseForUpiSheet = null
            }
        )
    }

    // Official Digital Receipt Modal (shown automatically after donation or when clicking a receipt)
    val activeReceipt = uiState.latestGeneratedReceipt ?: inspectedReceipt
    if (activeReceipt != null) {
        _OfficialDigitalReceiptDialog(
            receipt = activeReceipt,
            onDismiss = {
                inspectedReceipt = null
                onDismissLatestReceipt()
            }
        )
    }
}

@Composable
private fun _DonationCauseCard(
    cause: DonationCauseItem,
    onClickDonate: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = cause.progressFraction,
        label = "donation_progress"
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.4.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = SoftGoldCream,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, HeritageGold)
                ) {
                    Text(
                        text = cause.categoryBadgeHindi,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepSaffron,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = "👥 ${cause.donorsCount} दानदाता",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrivacyGreen
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = cause.titleHindi,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = RoyalMaroon
            )
            Text(
                text = "${cause.trustOrTempleNameHindi} • 📍 ${cause.locationHindi}",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextMutedBrown
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = cause.descriptionHindi,
                fontSize = 12.sp,
                color = TextDarkBrown,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Transparent Progress Bar: लक्ष्य vs एकत्रित राशि
            Surface(
                color = SoftGoldCream.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HeritageGold)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "एकत्रित: ${_formatInrAmount(cause.raisedAmountInr)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrivacyGreen
                        )
                        Text(
                            text = "लक्ष्य: ${_formatInrAmount(cause.targetAmountInr)} (${cause.progressPercentage}%)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = PrivacyGreen,
                        trackColor = Color(0xFFE0D6C3)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "UPI ID: ${cause.officialUpiId}",
                    fontSize = 11.sp,
                    color = TextMutedBrown,
                    fontWeight = FontWeight.SemiBold
                )

                Button(
                    onClick = onClickDonate,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("donate_btn_${cause.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.VolunteerActivism,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "दान करें व ई-रसीद लें",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun _CompactReceiptRowCard(
    receipt: DigitalDonationReceipt,
    onViewFullReceipt: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onViewFullReceipt() }
            .testTag("receipt_card_${receipt.receiptNumber}"),
        shape = RoundedCornerShape(14.dp),
        color = CardPureWhite,
        border = BorderStroke(1.2.dp, HeritageGold)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(PrivacyGreenTint)
                        .border(1.dp, PrivacyGreen, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = PrivacyGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${receipt.donorNameHindi} • ₹${receipt.amountInr}",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                    Text(
                        text = "रसीद क्र.: ${receipt.receiptNumber} • ${receipt.paymentMethodLabel}",
                        fontSize = 11.sp,
                        color = PrivacyGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = receipt.causeTitleHindi,
                        fontSize = 11.sp,
                        color = TextMutedBrown,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            OutlinedButton(
                onClick = onViewFullReceipt,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, SaffronPrimary),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text(
                    text = "ई-रसीद देखें",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalMaroon
                )
            }
        }
    }
}

@Composable
private fun _UpiDonationPaymentDialog(
    cause: DonationCauseItem,
    currentUser: SamajMember,
    onDismiss: () -> Unit,
    onConfirmPayment: (
        amountInr: Int,
        donorName: String,
        donorGotra: String,
        paymentMethodLabel: String,
        sankalpNote: String
    ) -> Unit
) {
    var amountText by remember { mutableStateOf("1100") }
    var donorName by remember { mutableStateOf(currentUser.fullName) }
    var donorGotra by remember { mutableStateOf(currentUser.gotraOrLineage) }
    var selectedUpiMethod by remember { mutableStateOf("Google Pay (GPay)") }
    var sankalpNote by remember { mutableStateOf("कुलदेवी माता जसमा चरणों में परिवार कल्याणार्थ भेंट") }

    val presetAmounts = listOf(501, 1100, 2100, 5100, 11000)
    val upiMethods = listOf(
        "Google Pay (GPay)",
        "PhonePe (UPI)",
        "Paytm (UPI)",
        "QR कोड स्कैन"
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(2.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🙏 डिजिटल समाज दान व UPI पेमेंट",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Text(
                    text = cause.titleHindi,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepSaffron
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "शुभ सहयोग राशि चुनें (Select Amount):",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalMaroon
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presetAmounts.forEach { preset ->
                        val selected = amountText == preset.toString()
                        FilterChip(
                            selected = selected,
                            onClick = { amountText = preset.toString() },
                            label = {
                                Text(
                                    text = "₹$preset",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SaffronPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("दान राशि (₹ INR)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "UPI माध्यम चुनें (GPay / PhonePe / Paytm / QR):",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalMaroon
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    upiMethods.forEach { method ->
                        val selected = selectedUpiMethod == method
                        FilterChip(
                            selected = selected,
                            onClick = { selectedUpiMethod = method },
                            label = { Text(method, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrivacyGreen,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                if (selectedUpiMethod.contains("QR")) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            SimulatedSamajQrCodeBox(
                                seedText = "upi://pay?pa=${cause.officialUpiId}&am=$amountText",
                                boxSize = 96.dp
                            )
                            Text(
                                text = "आधिकारिक ट्रस्ट UPI QR: ${cause.officialUpiId}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalMaroon
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = donorName,
                    onValueChange = { donorName = it },
                    label = { Text("भामाशाह / दानदाता का नाम") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = donorGotra,
                    onValueChange = { donorGotra = it },
                    label = { Text("गोत्र / वंश (रसीद पर छपेगा)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = sankalpNote,
                    onValueChange = { sankalpNote = it },
                    label = { Text("संकल्प / मंगल कामना संदेश") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        val amt = amountText.toIntOrNull() ?: 1100
                        onConfirmPayment(amt, donorName, donorGotra, selectedUpiMethod, sankalpNote)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirm_upi_donation_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrivacyGreen,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "✅ ₹${amountText.ifBlank { "1100" }} भुगतान करें व ई-रसीद प्राप्त करें",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun _OfficialDigitalReceiptDialog(
    receipt: DigitalDonationReceipt,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(2.4.dp, HeritageGold),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("official_digital_receipt_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                            )
                        )
                        .padding(12.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "॥ श्री सती शिरोमणि माता जसमा ओडन सदा सहायते ॥",
                            color = BrightGold,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "सामुदायिक डिजिटल दान ई-रसीद",
                            color = Color.White,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${receipt.trustNameHindi} (निजी सामुदायिक न्यास)",
                            color = SoftGoldCream,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "रसीद क्र.: ${receipt.receiptNumber}",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                    Surface(
                        color = PrivacyGreenTint,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, PrivacyGreen)
                    ) {
                        Text(
                            text = "✓ सत्यापित भुगतान",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrivacyGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = HeritageGold.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))

                _IdFieldLine("दानदाता नाम:", receipt.donorNameHindi)
                _IdFieldLine("गोत्र / वंश:", receipt.donorGotraHindi)
                _IdFieldLine("निवास स्थान:", receipt.donorLocationHindi)
                _IdFieldLine("कोष / प्रकल्प:", receipt.causeTitleHindi)
                _IdFieldLine("भुगतान माध्यम:", receipt.paymentMethodLabel)
                _IdFieldLine("UTR / ट्रांजेक्शन:", receipt.transactionRefId)
                _IdFieldLine("दिनांक व समय:", receipt.dateTimeHindi)

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    color = SoftGoldCream,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.4.dp, HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "प्राप्त सहयोग राशि (Amount Received)",
                                fontSize = 11.sp,
                                color = TextMutedBrown,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "₹${receipt.amountInr}/- (केवल)",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalMaroon
                            )
                        }

                        // Community Trust Digital Acknowledgement Badge (Non-Government)
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(RoyalMaroon.copy(alpha = 0.1f))
                                .border(2.dp, RoyalMaroon, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "पाटन धाम\nसामुदायिक\nरसीद ✓",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalMaroon,
                                textAlign = TextAlign.Center,
                                lineHeight = 10.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "संकल्प: \"${receipt.sankalpNoteHindi}\"",
                    fontSize = 11.5.sp,
                    color = TextDarkBrown,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, RoyalMaroon)
                    ) {
                        Text("बंद करें", fontWeight = FontWeight.Bold, color = RoyalMaroon)
                    }

                    Button(
                        onClick = {
                            val shareText = buildString {
                                append("🧾 श्री पाटन धाम एवं ओड राजपूत समाज — आधिकारिक दान ई-रसीद\n")
                                append("• रसीद संख्या: ${receipt.receiptNumber}\n")
                                append("• भामाशाह का नाम: ${receipt.donorNameHindi} (${receipt.donorGotraHindi})\n")
                                append("• सहयोग राशि: ₹${receipt.amountInr}/-\n")
                                append("• प्रकल्प: ${receipt.causeTitleHindi}\n")
                                append("• ट्रांजेक्शन क्र.: ${receipt.transactionRefId}\n")
                                append("॥ माता जसमा ओडन आपकी मनोकामना पूर्ण करें ॥")
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(intent, "ई-रसीद शेयर करें"))
                            }
                        },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(42.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ई-रसीद शेयर करें", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

private fun _formatInrAmount(amount: Long): String {
    return when {
        amount >= 1_00_000L -> {
            val lakhs = amount.toDouble() / 1_00_000.0
            "₹%.2f लाख".format(lakhs)
        }
        else -> "₹%,d".format(amount)
    }
}

// ============================================================================
// MODULE 8: DHARMASHALA & STUDENT HOSTEL BOOKING (धर्मशाला एवं छात्रावास बुकिंग)
// ============================================================================

@Composable
fun DharmashalaAndHostelBookingSection(
    uiState: SamajUiState,
    onSelectCategory: (StayFacilityCategory) -> Unit,
    onSelectCity: (String?) -> Unit,
    onBookFacility: (
        facilityId: String,
        guestName: String,
        checkInDate: String,
        checkOutDate: String,
        guestsOrBedsCount: Int,
        purpose: String
    ) -> Unit
) {
    val context = LocalContext.current
    var facilityForBookingModal by remember { mutableStateOf<DharmashalaStayListing?>(null) }

    val availableCities = remember(uiState.dharmashalaListings) {
        uiState.dharmashalaListings.map { it.cityHindi }.distinct()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dharmashala_booking_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. FILTER HEADER (Dharmashala vs Student Hostel + City chips)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(1.3.dp, HeritageGold)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "🏨 समाज धर्मशाला एवं विद्यार्थी छात्रावास नेटवर्क",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                    Text(
                        text = "पाटण धाम, पुष्कर, हरिद्वार, उज्जैन, जयपुर एवं कोटा में रियायती आवास बुकिंग",
                        fontSize = 11.5.sp,
                        color = TextMutedBrown
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Category chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StayFacilityCategory.entries.forEach { cat ->
                            val selected = uiState.selectedStayCategory == cat
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCategory(cat) },
                                label = {
                                    Text(
                                        text = cat.hindiLabel,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SaffronPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // City chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = uiState.selectedStayCityFilter == null,
                            onClick = { onSelectCity(null) },
                            label = { Text("सभी शहर", fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalMaroon,
                                selectedLabelColor = Color.White
                            )
                        )
                        availableCities.forEach { city ->
                            val selected = uiState.selectedStayCityFilter == city
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCity(if (selected) null else city) },
                                label = { Text("📍 $city", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalMaroon,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        // 2. MY CONFIRMED BOOKINGS SUMMARY
        if (uiState.dharmashalaBookings.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PrivacyGreenTint),
                    border = BorderStroke(1.3.dp, PrivacyGreen)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "✅ आपकी आरक्षित बुकिंग्स (${uiState.dharmashalaBookings.size})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrivacyGreen
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        uiState.dharmashalaBookings.take(2).forEach { bk ->
                            Surface(
                                color = CardPureWhite,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, PrivacyGreen.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "बुकिंग क्र.: ${bk.bookingRefId}",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = RoyalMaroon
                                        )
                                        Text(
                                            text = bk.statusBadgeHindi,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PrivacyGreen
                                        )
                                    }
                                    Text(
                                        text = "${bk.facilityNameHindi} (${bk.cityStateHindi})",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDarkBrown
                                    )
                                    Text(
                                        text = "📅 चेक-इन: ${bk.checkInDateHindi} → चेक-आउट: ${bk.checkOutDateHindi} • ${bk.totalEstimatedFeeLabel}",
                                        fontSize = 11.sp,
                                        color = TextMutedBrown
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. DHARMASHALA & HOSTEL CARDS
        if (uiState.filteredDharmashalaListings.isEmpty()) {
            item {
                com.example.ui.components.SamajEmptyStateCard(
                    titleHindi = "अभी कोई जानकारी उपलब्ध नहीं है",
                    subtitleHindi = "समाज धर्मशाला एवं छात्रावास सूची यहाँ लाइव अपडेट होगी।"
                )
            }
        } else {
            items(uiState.filteredDharmashalaListings, key = { it.id }) { facility ->
                _DharmashalaFacilityCard(
                    facility = facility,
                    onCallManager = {
                        val dialIntent = Intent(
                            Intent.ACTION_DIAL,
                            Uri.parse("tel:${facility.contactPhone.filter { ch -> ch.isDigit() || ch == '+' }}")
                        )
                        runCatching { context.startActivity(dialIntent) }
                    },
                    onBookClick = { facilityForBookingModal = facility }
                )
            }
        }
    }

    val activeFacility = facilityForBookingModal
    if (activeFacility != null) {
        _BookDharmashalaDialog(
            facility = activeFacility,
            defaultGuestName = uiState.currentUser.fullName,
            onDismiss = { facilityForBookingModal = null },
            onSubmitBooking = { guest, checkIn, checkOut, count, purpose ->
                onBookFacility(activeFacility.id, guest, checkIn, checkOut, count, purpose)
                facilityForBookingModal = null
            }
        )
    }
}

@Composable
private fun _DharmashalaFacilityCard(
    facility: DharmashalaStayListing,
    onCallManager: () -> Unit,
    onBookClick: () -> Unit
) {
    val isHostel = facility.category == StayFacilityCategory.STUDENT_HOSTEL
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.4.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (isHostel) Color(0xFFE3F2FD) else SoftGoldCream,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (isHostel) Color(0xFF1565C0) else HeritageGold)
                ) {
                    Text(
                        text = if (isHostel) "🎓 विद्यार्थी छात्रावास (Hostel)" else "🛕 समाज तीर्थ धर्मशाला",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isHostel) Color(0xFF1565C0) else DeepSaffron,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Surface(
                    color = PrivacyGreenTint,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, PrivacyGreen)
                ) {
                    Text(
                        text = "🟢 ${facility.availableRoomsOrBeds} कक्ष/बेड उपलब्ध",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrivacyGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = facility.nameHindi,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = RoyalMaroon
            )
            Text(
                text = "📍 ${facility.landmarkAddressHindi} (${facility.cityHindi}, ${facility.stateHindi})",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDarkBrown
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Amenities chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                facility.amenitiesHindi.forEach { amenity ->
                    Surface(
                        color = SoftGoldCream.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, HeritageGold)
                    ) {
                        Text(
                            text = "✓ $amenity",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = RoyalMaroon,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "💰 सहयोग शुल्क: ${facility.nominalTariffHindi}",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepSaffron
            )
            Text(
                text = "👤 प्रबंधक/वार्डन: ${facility.wardenOrManagerHindi} • ${facility.specialRuleHindi}",
                fontSize = 11.5.sp,
                color = TextMutedBrown
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCallManager,
                    modifier = Modifier
                        .weight(0.9f)
                        .height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, RoyalMaroon)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, tint = RoyalMaroon, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("प्रबंधक कॉल", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                }

                Button(
                    onClick = onBookClick,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(38.dp)
                        .testTag("book_facility_${facility.id}"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.Hotel, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("अभी बुक करें (Book Now)", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun _BookDharmashalaDialog(
    facility: DharmashalaStayListing,
    defaultGuestName: String,
    onDismiss: () -> Unit,
    onSubmitBooking: (
        guestName: String,
        checkInDate: String,
        checkOutDate: String,
        guestsOrBedsCount: Int,
        purpose: String
    ) -> Unit
) {
    var guestName by remember { mutableStateOf(defaultGuestName) }
    var checkInDate by remember { mutableStateOf("20 नवंबर 2026") }
    var checkOutDate by remember { mutableStateOf("22 नवंबर 2026") }
    var roomsCountText by remember { mutableStateOf("1") }
    var purposeText by remember {
        mutableStateOf(
            if (facility.category == StayFacilityCategory.STUDENT_HOSTEL) {
                "प्रतियोगी परीक्षा अध्ययन / कॉलेज सत्र प्रवेश"
            } else {
                "माता जसमा दर्शन एवं परिवार तीर्थ यात्रा"
            }
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(2.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🏨 कक्ष / छात्रावास बुकिंग फॉर्म",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Text(
                    text = "${facility.nameHindi} (${facility.cityHindi})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepSaffron
                )

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = guestName,
                    onValueChange = { guestName = it },
                    label = { Text("यात्री / विद्यार्थी का नाम") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = checkInDate,
                        onValueChange = { checkInDate = it },
                        label = { Text("चेक-इन दिनांक (Check-In)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = checkOutDate,
                        onValueChange = { checkOutDate = it },
                        label = { Text("चेक-आउट (Check-Out)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = roomsCountText,
                    onValueChange = { roomsCountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("कक्ष / बेड संख्या") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = purposeText,
                    onValueChange = { purposeText = it },
                    label = { Text("यात्रा / अध्ययन का उद्देश्य") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        onSubmitBooking(
                            guestName,
                            checkInDate,
                            checkOutDate,
                            roomsCountText.toIntOrNull() ?: 1,
                            purposeText
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("confirm_dharmashala_booking_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "✅ बुकिंग कन्फर्म करें",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

// ============================================================================
// MODULE 9: LEGAL & POLICE/ADMINISTRATIVE AID CELL (कानूनी व प्रशासनिक सहायता प्रकोष्ठ)
// ============================================================================

@Composable
fun LegalAndAdminAidCellSection(
    uiState: SamajUiState,
    onSelectCategory: (LegalAidCategory?) -> Unit,
    onRequestConsultation: (advisorId: String, caseSummaryNote: String) -> Unit
) {
    val context = LocalContext.current
    var advisorForConsultationModal by remember { mutableStateOf<LegalAidAdvisorProfile?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("legal_aid_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 0. NON-GOVERNMENT PEER GUIDANCE DISCLAIMER
        item {
            com.example.ui.components.NonGovtEntityDisclaimerBanner()
        }

        // 1. LEGAL & ADMINISTRATIVE HELPLINE HERO CARD
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalMaroon),
                border = BorderStroke(1.5.dp, BrightGold)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrightGold.copy(alpha = 0.2f))
                                .border(1.dp, BrightGold, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Gavel,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ओड राजपूत विधिक व प्रशासनिक सहायता प्रकोष्ठ",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BrightGold
                            )
                            Text(
                                text = "उच्च न्यायालय अधिवक्ता, सेवानिवृत्त पुलिस अधिकारी (DSP) एवं राजस्व विशेषज्ञों द्वारा निःशुल्क मार्गदर्शन",
                                fontSize = 11.5.sp,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Category filter chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = uiState.selectedLegalCategory == null,
                            onClick = { onSelectCategory(null) },
                            label = { Text("सभी प्रकोष्ठ (${uiState.legalAdvisors.size})", fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrightGold,
                                selectedLabelColor = RoyalMaroon,
                                containerColor = Color.White.copy(alpha = 0.14f),
                                labelColor = Color.White
                            )
                        )
                        LegalAidCategory.entries.forEach { cat ->
                            val selected = uiState.selectedLegalCategory == cat
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCategory(if (selected) null else cat) },
                                label = {
                                    Text(
                                        text = cat.shortBadge,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrightGold,
                                    selectedLabelColor = RoyalMaroon,
                                    containerColor = Color.White.copy(alpha = 0.14f),
                                    labelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        // 2. ADVISOR CARDS
        if (uiState.filteredLegalAdvisors.isEmpty()) {
            item {
                com.example.ui.components.SamajEmptyStateCard(
                    titleHindi = "अभी कोई जानकारी उपलब्ध नहीं है",
                    subtitleHindi = "सत्यापित विधिक एवं प्रशासनिक सलाहकार यहाँ प्रदर्शित होंगे।"
                )
            }
        } else {
            items(uiState.filteredLegalAdvisors, key = { it.id }) { advisor ->
                _LegalAdvisorCard(
                    advisor = advisor,
                    onCallHelpline = {
                        val dialIntent = Intent(
                            Intent.ACTION_DIAL,
                            Uri.parse("tel:${advisor.helplinePhone.filter { ch -> ch.isDigit() || ch == '+' }}")
                        )
                        runCatching { context.startActivity(dialIntent) }
                    },
                    onRequestConsultationClick = { advisorForConsultationModal = advisor }
                )
            }
        }
    }

    val activeAdvisor = advisorForConsultationModal
    if (activeAdvisor != null) {
        _RequestLegalConsultationDialog(
            advisor = activeAdvisor,
            onDismiss = { advisorForConsultationModal = null },
            onSubmit = { note ->
                onRequestConsultation(activeAdvisor.id, note)
                advisorForConsultationModal = null
            }
        )
    }
}

@Composable
private fun _LegalAdvisorCard(
    advisor: LegalAidAdvisorProfile,
    onCallHelpline: () -> Unit,
    onRequestConsultationClick: () -> Unit
) {
    val initials = advisor.fullNameHindi
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.take(1) }
        .ifEmpty { "LA" }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.4.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoyalMemberAvatar(
                    initials = initials,
                    size = 54.dp,
                    avatarStyleId = advisor.avatarStyleId
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = SoftGoldCream,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, HeritageGold)
                    ) {
                        Text(
                            text = advisor.category.hindiLabel,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepSaffron,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = advisor.fullNameHindi,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                    Text(
                        text = "${advisor.designationBadgeHindi} • ${advisor.experienceYears} वर्ष अनुभव",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDarkBrown
                    )
                    Text(
                        text = "🏛️ ${advisor.courtOrDepartmentHindi} (${advisor.cityStateHindi})",
                        fontSize = 11.5.sp,
                        color = TextMutedBrown
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                advisor.expertiseTopicsHindi.forEach { topic ->
                    Surface(
                        color = SoftGoldCream.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, HeritageGold)
                    ) {
                        Text(
                            text = "⚖️ $topic",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "🕒 परामर्श समय: ${advisor.freeConsultationWindowHindi}",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrivacyGreen
            )
            Text(
                text = "🤝 अब तक ${advisor.familiesHelpedCount}+ समाज परिवारों को विधिक मार्गदर्शन",
                fontSize = 11.sp,
                color = TextMutedBrown
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCallHelpline,
                    modifier = Modifier
                        .weight(0.95f)
                        .height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, RoyalMaroon)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, tint = RoyalMaroon, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("हेल्पलाइन कॉल", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                }

                Button(
                    onClick = onRequestConsultationClick,
                    modifier = Modifier
                        .weight(1.25f)
                        .height(38.dp)
                        .testTag("legal_consult_btn_${advisor.id}"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (advisor.hasRequestedConsultation) PrivacyGreen else SaffronPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (advisor.hasRequestedConsultation) "परामर्श दर्ज ✓" else "गोपनीय परामर्श लें",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun _RequestLegalConsultationDialog(
    advisor: LegalAidAdvisorProfile,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var issueTopic by remember {
        mutableStateOf(advisor.expertiseTopicsHindi.firstOrNull() ?: "पैतृक भूमि / दस्तावेज मार्गदर्शन")
    }
    var caseNote by remember {
        mutableStateOf("नमस्ते, मुझे समाज विधिक सहायता प्रकोष्ठ के अंतर्गत अपने प्रकरण में उचित कानूनी मार्गदर्शन की आवश्यकता है।")
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(2.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⚖️ गोपनीय विधिक परामर्श अनुरोध",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
                Text(
                    text = "विशेषज्ञ: ${advisor.fullNameHindi}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepSaffron
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = issueTopic,
                    onValueChange = { issueTopic = it },
                    label = { Text("प्रकरण का विषय (Subject)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = caseNote,
                    onValueChange = { caseNote = it },
                    label = { Text("संक्षिप्त विवरण (पूर्णतः गोपनीय रहेगा)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { onSubmit(issueTopic) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("परामर्श अनुरोध भेजें", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

// ============================================================================
// MODULE 10: DIGITAL COMMUNITY PANCHAYAT & POLLS (समाज विचार-मंथन व वोटिंग)
// ============================================================================

@Composable
fun CommunityPanchayatPollsSection(
    uiState: SamajUiState,
    onCastVote: (pollId: String, optionId: String) -> Unit,
    onCreateNewPoll: (
        titleHindi: String,
        categoryBadgeHindi: String,
        option1: String,
        option2: String,
        option3: String
    ) -> Unit
) {
    var showCreatePollModal by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("community_polls_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. PANCHAYAT HEADER + LAUNCH NEW POLL BUTTON
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SoftGoldCream),
                border = BorderStroke(1.5.dp, HeritageGold)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🗳️ डिजिटल समाज पंचायत व जनमत (Live Polls)",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                        Text(
                            text = "सामाजिक सुधार, सामूहिक विवाह नियम व महासम्मेलन पर अपना सीधा वोट दें",
                            fontSize = 11.5.sp,
                            color = TextDarkBrown
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { showCreatePollModal = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalMaroon,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("open_create_poll_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = BrightGold, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("नया पोल", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // 2. INTERACTIVE POLL CARDS
        if (uiState.panchayatPolls.isEmpty()) {
            item {
                com.example.ui.components.SamajEmptyStateCard(
                    titleHindi = "अभी कोई जानकारी उपलब्ध नहीं है",
                    subtitleHindi = "नया समाज जनमत प्रस्ताव शुरू करने के लिए ऊपर '+ नया पोल' बटन दबाएं।"
                )
            }
        } else {
            items(uiState.panchayatPolls, key = { it.id }) { poll ->
                _SamajPanchayatPollCard(
                    poll = poll,
                    onSelectOption = { optionId -> onCastVote(poll.id, optionId) }
                )
            }
        }
    }

    if (showCreatePollModal) {
        _CreateNewPollDialog(
            onDismiss = { showCreatePollModal = false },
            onSubmit = { title, badge, opt1, opt2, opt3 ->
                onCreateNewPoll(title, badge, opt1, opt2, opt3)
                showCreatePollModal = false
            }
        )
    }
}

@Composable
private fun _SamajPanchayatPollCard(
    poll: SamajPanchayatPoll,
    onSelectOption: (String) -> Unit
) {
    val totalVotes = poll.totalVotes

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.4.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = SoftGoldCream,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, HeritageGold)
                ) {
                    Text(
                        text = poll.categoryBadgeHindi,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepSaffron,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = "🗳️ कुल $totalVotes वोट",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PrivacyGreen
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = poll.titleHindi,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = RoyalMaroon,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = poll.proposedByCommitteeHindi,
                fontSize = 11.sp,
                color = TextMutedBrown,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Options with Interactive Live Percentage Progress Bars
            poll.options.forEach { option ->
                val isSelected = poll.selectedOptionId == option.optionId
                val pctFloat = (option.votesCount.toFloat() / totalVotes.toFloat()).coerceIn(0f, 1f)
                val pctInt = (pctFloat * 100f).toInt()
                val animatedPct by animateFloatAsState(targetValue = pctFloat, label = "poll_pct")

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectOption(option.optionId) }
                        .testTag("poll_option_${option.optionId}"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) PrivacyGreenTint else SoftGoldCream.copy(alpha = 0.45f),
                    border = BorderStroke(
                        width = if (isSelected) 1.6.dp else 1.dp,
                        color = if (isSelected) PrivacyGreen else HeritageGold
                    )
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = PrivacyGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = option.optionTextHindi,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = RoyalMaroon
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "$pctInt% (${option.votesCount})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSelected) PrivacyGreen else DeepSaffron
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { animatedPct },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (isSelected) PrivacyGreen else SaffronPrimary,
                            trackColor = Color(0xFFE5DEC9)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = SoftGoldCream.copy(alpha = 0.65f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, HeritageGold)
            ) {
                Text(
                    text = "📌 पंच-पटेल निष्कर्ष: ${poll.elderConsensusSummaryHindi}",
                    fontSize = 11.5.sp,
                    color = TextDarkBrown,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun _CreateNewPollDialog(
    onDismiss: () -> Unit,
    onSubmit: (
        titleHindi: String,
        categoryBadgeHindi: String,
        option1: String,
        option2: String,
        option3: String
    ) -> Unit
) {
    var titleHindi by remember { mutableStateOf("") }
    var categoryBadge by remember { mutableStateOf("⚖️ युवा एवं शिक्षा सुधार प्रस्ताव") }
    var opt1 by remember { mutableStateOf("✅ हाँ, पूर्ण समर्थन है") }
    var opt2 by remember { mutableStateOf("⚖️ आंशिक संशोधन के साथ लागू हो") }
    var opt3 by remember { mutableStateOf("🤔 जिला कार्यकारिणी में चर्चा हो") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(2.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🗳️ नया समाज पंचायत पोल रखें",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = titleHindi,
                    onValueChange = { titleHindi = it },
                    label = { Text("प्रस्ताव / प्रश्न लिखें (Poll Question)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = categoryBadge,
                    onValueChange = { categoryBadge = it },
                    label = { Text("श्रेणी (Category Tag)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = opt1,
                    onValueChange = { opt1 = it },
                    label = { Text("विकल्प 1") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = opt2,
                    onValueChange = { opt2 = it },
                    label = { Text("विकल्प 2") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = opt3,
                    onValueChange = { opt3 = it },
                    label = { Text("विकल्प 3") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (titleHindi.isNotBlank()) {
                            onSubmit(titleHindi, categoryBadge, opt1, opt2, opt3)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("पोल लाइव करें", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
