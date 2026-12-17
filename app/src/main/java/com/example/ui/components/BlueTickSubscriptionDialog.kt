package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.billing.BlueTickBillingSnapshot
import com.example.model.BlueTickPlan
import com.example.model.SamajMember
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.IvoryBackground
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BlueTickAccent = Color(0xFF1D9BF0)
private val BlueTickSoftBg = Color(0xFFEAF6FF)

@Composable
fun BlueTickSubscriptionDialog(
    currentUser: SamajMember,
    plans: List<BlueTickPlan>,
    billingSnapshot: BlueTickBillingSnapshot,
    isProcessingPurchase: Boolean,
    statusMessage: String?,
    onDismissStatus: () -> Unit,
    onPurchasePlan: (BlueTickPlan) -> Unit,
    onRefreshStore: () -> Unit,
    onDismiss: () -> Unit
) {
    val activePlans = remember(plans) { plans.filter { it.isActive } }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val hasActiveTick = currentUser.isBlueTickActive()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = IvoryBackground,
            border = BorderStroke(1.5.dp, HeritageGold),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 660.dp)
                .testTag("blue_tick_subscription_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(DeepMaroon, RoyalMaroon, Color(0xFF155D96))
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = "Blue Tick Badge",
                                        tint = BlueTickAccent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "ओड राजपूत ब्लू टिक प्लान",
                                    color = BrightGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.5.sp
                                )
                                Text(
                                    text = "प्रोफ़ाइल, पोस्ट, रील, डायरेक्टरी व चैट में वेरिफाइड पहचान",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 11.sp,
                                    maxLines = 2
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("blue_tick_dialog_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Blue Tick Dialog",
                                tint = Color.White
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Current Status Card
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (hasActiveTick) BlueTickSoftBg else CardPureWhite
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (hasActiveTick) BlueTickAccent else HeritageGold
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (hasActiveTick) Icons.Filled.Verified else Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (hasActiveTick) BlueTickAccent else EmeraldVerified,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (hasActiveTick) {
                                        "आपका ब्लू टिक सक्रिय है"
                                    } else {
                                        "सामान्य निःशुल्क अकाउंट सक्रिय"
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    color = TextDarkBrown
                                )
                            }
                            if (hasActiveTick) {
                                val planLabel = currentUser.blueTickPlanName.ifBlank { "Verified Blue Tick" }
                                val startStr = if (currentUser.blueTickStartAtMillis > 0L) {
                                    dateFormat.format(Date(currentUser.blueTickStartAtMillis))
                                } else "-"
                                val expStr = if (currentUser.blueTickExpiryAtMillis > 0L) {
                                    dateFormat.format(Date(currentUser.blueTickExpiryAtMillis))
                                } else "सक्रिय"
                                val remDays = currentUser.blueTickRemainingDays()
                                Text(
                                    text = "प्लान: $planLabel (${currentUser.blueTickDurationDays} दिन)",
                                    fontSize = 12.sp,
                                    color = TextDarkBrown,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "प्रारंभ: $startStr • समाप्ति: $expStr" +
                                        if (remDays > 0) " ($remDays दिन शेष)" else "",
                                    fontSize = 11.5.sp,
                                    color = TextMutedBrown
                                )
                            } else {
                                Text(
                                    text = "ब्लू टिक प्लान पूरी तरह वैकल्पिक है — बिना प्लान खरीदे भी आप ऐप की सभी सुविधाओं (फ़ीड, रील, डायरेक्टरी, चैट, बायो-डाटा) का सामान्य रूप से उपयोग कर सकते हैं।",
                                    fontSize = 11.5.sp,
                                    color = TextMutedBrown,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    // Status message banner
                    val banner = statusMessage ?: billingSnapshot.statusMessage
                    if (!banner.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BlueTickSoftBg,
                            border = BorderStroke(1.dp, BlueTickAccent.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = banner,
                                    fontSize = 11.5.sp,
                                    color = TextDarkBrown,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                if (statusMessage != null) {
                                    IconButton(
                                        onClick = onDismissStatus,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Dismiss status",
                                            modifier = Modifier.size(16.dp),
                                            tint = TextMutedBrown
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (isProcessingPurchase) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.4.dp,
                                color = BlueTickAccent
                            )
                            Text(
                                text = "Google Play भुगतान व सत्यापन प्रोसेस हो रहा है...",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextDarkBrown
                            )
                        }
                    }

                    Text(
                        text = "उपलब्ध ब्लू टिक सब्सक्रिप्शन प्लान",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = RoyalMaroon
                    )

                    if (activePlans.isEmpty()) {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                            border = BorderStroke(1.dp, HeritageGold),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "सुपर एडमिन द्वारा वर्तमान में सभी सब्सक्रिप्शन प्लान अस्थायी रूप से रोके गए हैं। ऐप की सभी सेवाएँ सामान्य रूप से चल रही हैं।",
                                fontSize = 12.sp,
                                color = TextMutedBrown,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        activePlans.forEach { plan ->
                            val resolvedBasePlan = plan.resolvedGooglePlayBasePlanId
                            val storeInfo = billingSnapshot.lookupStoreProduct(
                                productId = plan.googlePlayProductId,
                                basePlanId = resolvedBasePlan
                            )
                            val displayPrice = storeInfo?.formattedPrice?.takeIf { it.isNotBlank() }
                                ?: plan.formattedPrice

                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                                border = BorderStroke(1.2.dp, HeritageGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("blue_tick_plan_card_${plan.id}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = plan.name,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 14.sp,
                                                    color = TextDarkBrown,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (plan.badgeTag.isNotBlank()) {
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = BlueTickSoftBg,
                                                        border = BorderStroke(0.8.dp, BlueTickAccent)
                                                    ) {
                                                        Text(
                                                            text = plan.badgeTag,
                                                            fontSize = 9.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = BlueTickAccent,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            val playIdMeta = listOf(plan.googlePlayProductId, resolvedBasePlan)
                                                .filter { it.isNotBlank() }
                                                .joinToString(" • ")
                                            Text(
                                                text = "अवधि: ${plan.formattedDurationHindi} • $playIdMeta",
                                                fontSize = 11.sp,
                                                color = TextMutedBrown
                                            )
                                        }
                                        Text(
                                            text = displayPrice,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 17.sp,
                                            color = RoyalMaroon
                                        )
                                    }

                                    if (plan.descriptionHindi.isNotBlank()) {
                                        Text(
                                            text = plan.descriptionHindi,
                                            fontSize = 11.5.sp,
                                            color = TextDarkBrown.copy(alpha = 0.85f),
                                            lineHeight = 16.sp
                                        )
                                    }

                                    Button(
                                        onClick = { onPurchasePlan(plan) },
                                        enabled = !isProcessingPurchase,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = BlueTickAccent,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("subscribe_plan_btn_${plan.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (hasActiveTick) {
                                                "अवधि बढ़ाएँ ($displayPrice • Google Play)"
                                            } else {
                                                "सब्सक्राइब करें ($displayPrice • Google Play)"
                                            },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = HeritageGold.copy(alpha = 0.45f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRefreshStore,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, HeritageGold),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("blue_tick_refresh_store_btn")
                        ) {
                            Text(
                                text = "Play Store सिंक",
                                color = TextDarkBrown,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, RoyalMaroon),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("blue_tick_continue_free_btn")
                        ) {
                            Text(
                                text = "बाद में (ऐप चलाएँ)",
                                color = RoyalMaroon,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
