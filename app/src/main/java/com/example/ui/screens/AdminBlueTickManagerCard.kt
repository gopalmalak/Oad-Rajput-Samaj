package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.BlueTickPlan
import com.example.model.BlueTickPlansCatalog
import com.example.model.SamajMember
import com.example.ui.components.BlueTickVerifiedBadge
import com.example.ui.components.RoyalMemberAvatar
import com.example.ui.components.SuperAdminIdentity
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.IvoryBackground
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val AdminBlueTickColor = Color(0xFF1D9BF0)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminBlueTickManagerCard(
    samajViewModel: com.example.viewmodel.SamajViewModel,
    state: com.example.viewmodel.SamajUiState
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    var editingPlan by remember { mutableStateOf<BlueTickPlan?>(null) }
    var isCreatingNewPlan by remember { mutableStateOf(false) }

    var userSearchQuery by remember { mutableStateOf("") }
    var showOnlyActiveBlueTick by remember { mutableStateOf(false) }
    var selectedMemberForGrant by remember { mutableStateOf<SamajMember?>(null) }

    val mergedUsers = remember(state.allMembers, state.adminUsersByUid) {
        val byUid = linkedMapOf<String, SamajMember>()
        state.allMembers.forEach { byUid[it.uid] = it }
        state.adminUsersByUid.forEach { (uid, u) ->
            val existing = byUid[uid]
            byUid[uid] = if (existing == null) {
                u
            } else {
                existing.copy(
                    hasBlueTick = u.hasBlueTick || existing.hasBlueTick,
                    blueTickPlanId = u.blueTickPlanId.ifBlank { existing.blueTickPlanId },
                    blueTickPlanName = u.blueTickPlanName.ifBlank { existing.blueTickPlanName },
                    blueTickDurationDays = if (u.blueTickDurationDays > 0) u.blueTickDurationDays else existing.blueTickDurationDays,
                    blueTickStartAtMillis = if (u.blueTickStartAtMillis > 0L) u.blueTickStartAtMillis else existing.blueTickStartAtMillis,
                    blueTickExpiryAtMillis = if (u.blueTickExpiryAtMillis > 0L) u.blueTickExpiryAtMillis else existing.blueTickExpiryAtMillis,
                    blueTickGrantedBy = u.blueTickGrantedBy.ifBlank { existing.blueTickGrantedBy }
                )
            }
        }
        byUid.values.toList()
    }

    val filteredUsers = remember(mergedUsers, userSearchQuery, showOnlyActiveBlueTick) {
        val q = userSearchQuery.trim().lowercase()
        mergedUsers
            .filter { member ->
                val matchesActive = !showOnlyActiveBlueTick || member.isBlueTickActive()
                val matchesQuery = q.isEmpty() ||
                    member.fullName.lowercase().contains(q) ||
                    member.uid.lowercase().contains(q) ||
                    member.publicPhoneIfAllowed.lowercase().contains(q) ||
                    member.district.lowercase().contains(q) ||
                    member.gotraOrLineage.lowercase().contains(q)
                matchesActive && matchesQuery
            }
            .sortedWith(
                compareByDescending<SamajMember> { it.isBlueTickActive() }
                    .thenBy { it.fullName.lowercase() }
            )
            .take(50)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // =====================================================================
        // SECTION 1: BLUE TICK PLANS MANAGER (ADD / EDIT / ENABLE / DISABLE)
        // =====================================================================
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.2.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            tint = AdminBlueTickColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "ब्लू टिक प्लान प्रबंधक (Plans Manager)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.5.sp,
                                color = RoyalMaroon
                            )
                            Text(
                                text = "1 Month (30d), 6 Months (180d), 1 Year (365d) या कस्टम प्लान जोड़ें/बदलें",
                                fontSize = 11.sp,
                                color = TextMutedBrown
                            )
                        }
                    }

                    Button(
                        onClick = {
                            isCreatingNewPlan = true
                            editingPlan = BlueTickPlan(
                                id = "plan_custom_${System.currentTimeMillis()}",
                                name = "",
                                durationDays = 30,
                                priceInr = 49,
                                googlePlayProductId = BlueTickPlansCatalog.MEMBERSHIP_PRODUCT_ID,
                                googlePlayBasePlanId = "plan-custom",
                                isActive = true
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalMaroon,
                            contentColor = BrightGold
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("admin_add_blue_tick_plan_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Blue Tick Plan",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "नया प्लान",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                state.blueTickPlans.forEach { plan ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (plan.isActive) IvoryBackground else Color(0xFFF3EFEA),
                        border = BorderStroke(
                            1.dp,
                            if (plan.isActive) HeritageGold else Color.LightGray
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_plan_row_${plan.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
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
                                        fontSize = 13.5.sp,
                                        color = TextDarkBrown,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (plan.isActive) EmeraldVerified.copy(alpha = 0.14f) else AlertCrimson.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = if (plan.isActive) "Active" else "Disabled",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (plan.isActive) EmeraldVerified else AlertCrimson,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                val playLabel = listOf(plan.googlePlayProductId, plan.resolvedGooglePlayBasePlanId)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" / ")
                                Text(
                                    text = "${plan.formattedDurationHindi} • ${plan.formattedPrice} • Play: $playLabel",
                                    fontSize = 11.sp,
                                    color = TextMutedBrown
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        isCreatingNewPlan = false
                                        editingPlan = plan
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("admin_edit_plan_btn_${plan.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit ${plan.name}",
                                        tint = RoyalMaroon,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Switch(
                                    checked = plan.isActive,
                                    onCheckedChange = { checked ->
                                        samajViewModel.superAdminToggleBlueTickPlanActive(plan.id, checked)
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = AdminBlueTickColor
                                    ),
                                    modifier = Modifier.testTag("admin_toggle_plan_switch_${plan.id}")
                                )
                            }
                        }
                    }
                }
            }
        }

        // =====================================================================
        // SECTION 2: DIRECT USER BLUE TICK GRANT / REVOKE / EXPIRY MANAGER
        // =====================================================================
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.2.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "सदस्य ब्लू टिक नियंत्रण (Direct Grant / Revoke / Expiry)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp,
                    color = RoyalMaroon
                )
                Text(
                    text = "सक्रिय ब्लू टिक सदस्य: ${state.activeBlueTickMemberUids.size} • किसी भी सदस्य को सीधे ब्लू टिक दें, अवधि बढ़ाएँ या हटाएँ।",
                    fontSize = 11.sp,
                    color = TextMutedBrown
                )

                OutlinedTextField(
                    value = userSearchQuery,
                    onValueChange = { userSearchQuery = it },
                    placeholder = { Text("नाम, मोबाइल नंबर, जिला, गोत्र या UID खोजें...", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search User",
                            tint = RoyalMaroon
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_blue_tick_user_search_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showOnlyActiveBlueTick,
                        onClick = { showOnlyActiveBlueTick = false },
                        label = { Text("सभी सदस्य (${mergedUsers.size})", fontSize = 11.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalMaroon,
                            selectedLabelColor = BrightGold
                        ),
                        modifier = Modifier.testTag("admin_bt_filter_all")
                    )
                    FilterChip(
                        selected = showOnlyActiveBlueTick,
                        onClick = { showOnlyActiveBlueTick = true },
                        label = { Text("केवल ब्लू टिक (${mergedUsers.count { it.isBlueTickActive() }})", fontSize = 11.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AdminBlueTickColor,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("admin_bt_filter_active")
                    )
                }

                if (filteredUsers.isEmpty()) {
                    Text(
                        text = "खोज के अनुसार कोई सदस्य नहीं मिला।",
                        fontSize = 12.sp,
                        color = TextMutedBrown,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    filteredUsers.forEach { member ->
                        val isBlueTickActive = member.isBlueTickActive()
                        val isSuperAdmin = SuperAdminIdentity.isSuperAdminMember(
                            member = member,
                            verifiedSuperAdminUid = state.verifiedSuperAdminUid
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = IvoryBackground,
                            border = BorderStroke(
                                1.dp,
                                if (isBlueTickActive) AdminBlueTickColor.copy(alpha = 0.65f) else HeritageGold
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_bt_user_card_${member.uid}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    RoyalMemberAvatar(
                                        initials = member.avatarInitials,
                                        size = 42.dp,
                                        isVerified = member.isVerifiedMember || isBlueTickActive,
                                        avatarStyleId = member.avatarStyleId,
                                        photoUrl = member.photoStatusLabel
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Text(
                                                text = member.fullName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp,
                                                color = TextDarkBrown,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (isBlueTickActive && !isSuperAdmin) {
                                                BlueTickVerifiedBadge(iconSize = 14.dp)
                                            }
                                        }
                                        Text(
                                            text = listOfNotNull(
                                                member.district.takeIf { it.isNotBlank() },
                                                member.publicPhoneIfAllowed.takeIf { it.isNotBlank() }
                                            ).joinToString(" • ").ifBlank { "UID: ${member.uid.take(12)}" },
                                            fontSize = 11.sp,
                                            color = TextMutedBrown
                                        )
                                        if (isBlueTickActive) {
                                            val expLabel = if (member.blueTickExpiryAtMillis > 0L) {
                                                "${dateFormat.format(Date(member.blueTickExpiryAtMillis))} (${member.blueTickRemainingDays()} दिन शेष)"
                                            } else "सक्रिय"
                                            Text(
                                                text = "✓ ${member.blueTickPlanName.ifBlank { "Blue Tick" }} • समाप्ति: $expLabel",
                                                fontSize = 11.sp,
                                                color = AdminBlueTickColor,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { selectedMemberForGrant = member },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AdminBlueTickColor,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("admin_grant_bt_btn_${member.uid}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = if (isBlueTickActive) "Expiry बदलें / बढ़ाएँ" else "ब्लू टिक दें (Grant)",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (isBlueTickActive) {
                                        OutlinedButton(
                                            onClick = {
                                                samajViewModel.superAdminRevokeBlueTickFromUser(member.uid)
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, AlertCrimson),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("admin_revoke_bt_btn_${member.uid}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Block,
                                                contentDescription = "Revoke Blue Tick",
                                                tint = AlertCrimson,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "हटाएँ",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AlertCrimson
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Plan Dialog
    editingPlan?.let { targetPlan ->
        _AdminEditBlueTickPlanDialog(
            initialPlan = targetPlan,
            isNew = isCreatingNewPlan,
            onSave = { updated ->
                samajViewModel.superAdminSaveBlueTickPlan(updated)
                editingPlan = null
            },
            onDismiss = { editingPlan = null }
        )
    }

    // Grant / Custom Expiry Dialog
    selectedMemberForGrant?.let { member ->
        _AdminGrantBlueTickDialog(
            member = member,
            plans = state.blueTickPlans,
            onGrant = { selectedPlan, days ->
                samajViewModel.superAdminGrantBlueTickToUser(
                    targetUid = member.uid,
                    plan = selectedPlan,
                    customDurationDays = days
                )
                selectedMemberForGrant = null
            },
            onDismiss = { selectedMemberForGrant = null }
        )
    }
}

@Composable
private fun _AdminEditBlueTickPlanDialog(
    initialPlan: BlueTickPlan,
    isNew: Boolean,
    onSave: (BlueTickPlan) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialPlan.name) }
    var durationStr by remember { mutableStateOf(initialPlan.durationDays.toString()) }
    var priceStr by remember { mutableStateOf(initialPlan.priceInr.toString()) }
    var productId by remember { mutableStateOf(initialPlan.googlePlayProductId) }
    var basePlanId by remember { mutableStateOf(initialPlan.resolvedGooglePlayBasePlanId) }
    var badgeTag by remember { mutableStateOf(initialPlan.badgeTag) }
    var desc by remember { mutableStateOf(initialPlan.descriptionHindi) }
    var isActive by remember { mutableStateOf(initialPlan.isActive) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = IvoryBackground,
            border = BorderStroke(1.4.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isNew) "नया ब्लू टिक प्लान जोड़ें" else "ब्लू टिक प्लान संपादित करें",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = RoyalMaroon
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("प्लान नाम (जैसे 1 Month Blue Tick)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = durationStr,
                        onValueChange = { durationStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text("अवधि (दिन)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text("मूल्य (₹ INR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = productId,
                    onValueChange = { productId = it },
                    label = { Text("Google Play Product ID (blue_tick_membership)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = basePlanId,
                    onValueChange = { basePlanId = it },
                    label = { Text("Base Plan ID (जैसे plan-1-month / plan-6-months)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = badgeTag,
                    onValueChange = { badgeTag = it },
                    label = { Text("टैग (जैसे लोकप्रिय / बचत)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("विवरण (हिंदी)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "प्लान सक्रिय (Enabled)",
                        fontWeight = FontWeight.SemiBold,
                        color = TextDarkBrown
                    )
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = AdminBlueTickColor)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("रद्द करें")
                    }
                    Button(
                        onClick = {
                            val days = durationStr.toIntOrNull()?.coerceIn(1, 3660) ?: 30
                            val price = priceStr.toIntOrNull()?.coerceIn(0, 1000000) ?: 49
                            val cleanProduct = productId.trim().ifBlank { BlueTickPlansCatalog.MEMBERSHIP_PRODUCT_ID }
                            val cleanBasePlan = basePlanId.trim().ifBlank {
                                BlueTickPlansCatalog.inferBasePlanId(initialPlan.id, days)
                            }
                            onSave(
                                initialPlan.copy(
                                    name = name.trim().ifBlank { "$days Days Blue Tick" },
                                    durationDays = days,
                                    priceInr = price,
                                    googlePlayProductId = cleanProduct,
                                    googlePlayBasePlanId = cleanBasePlan,
                                    badgeTag = badgeTag.trim(),
                                    descriptionHindi = desc.trim(),
                                    isActive = isActive
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon, contentColor = BrightGold),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_save_plan_confirm_btn")
                    ) {
                        Text("सहेजें", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun _AdminGrantBlueTickDialog(
    member: SamajMember,
    plans: List<BlueTickPlan>,
    onGrant: (BlueTickPlan?, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedPlan by remember { mutableStateOf<BlueTickPlan?>(plans.firstOrNull()) }
    var customDaysInput by remember { mutableStateOf((plans.firstOrNull()?.durationDays ?: 30).toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = IvoryBackground,
            border = BorderStroke(1.4.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "ब्लू टिक दें / वैधता सेट करें",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = RoyalMaroon
                )
                Text(
                    text = "सदस्य: ${member.fullName}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = TextDarkBrown
                )
                HorizontalDivider(color = HeritageGold.copy(alpha = 0.5f))

                Text(
                    text = "त्वरित प्लान चुनें (30 / 180 / 365 दिन):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextMutedBrown
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    plans.forEach { plan ->
                        val isSelected = selectedPlan?.id == plan.id
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedPlan = plan
                                customDaysInput = plan.durationDays.toString()
                            },
                            label = {
                                Text(
                                    text = "${plan.durationDays}d (${plan.name})",
                                    fontSize = 11.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AdminBlueTickColor,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = customDaysInput,
                    onValueChange = {
                        customDaysInput = it.filter { ch -> ch.isDigit() }
                        if (customDaysInput.toIntOrNull() != selectedPlan?.durationDays) {
                            selectedPlan = null
                        }
                    },
                    label = { Text("कस्टम वैधता अवधि (दिनों की संख्या)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_grant_custom_days_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("रद्द करें")
                    }
                    Button(
                        onClick = {
                            val days = customDaysInput.toIntOrNull()?.coerceIn(1, 3660) ?: 30
                            onGrant(selectedPlan, days)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AdminBlueTickColor,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_grant_bt_confirm_btn")
                    ) {
                        Text("ब्लू टिक सक्रिय करें", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
