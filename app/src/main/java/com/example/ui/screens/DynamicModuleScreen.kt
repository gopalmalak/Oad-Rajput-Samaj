package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DynamicFormFieldType
import com.example.model.DynamicModule
import com.example.model.DynamicModuleTemplateType
import com.example.model.RemoteUiRouteValidator
import com.example.ui.theme.AlertCrimson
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DynamicModuleScreen(
    module: DynamicModule,
    isSubmitting: Boolean,
    statusMessage: String?,
    onBack: () -> Unit,
    onSubmitForm: (Map<String, String>) -> Unit,
    onClearStatus: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val template = module.resolvedTemplate()

    Scaffold(
        containerColor = IvoryBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = module.title,
                            color = BrightGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (module.subtitle.isNotBlank()) {
                            Text(
                                text = module.subtitle,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("dynamic_module_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "वापस",
                            tint = BrightGold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RoyalMaroon)
            )
        }
    ) { innerPadding ->
        when (template) {
            DynamicModuleTemplateType.INFO_PAGE -> {
                _DynamicInfoPageBody(
                    module = module,
                    onOpenSafeUrl = { url -> openSafeExternalUrl(context, url) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }

            DynamicModuleTemplateType.FORM_SYSTEM -> {
                _DynamicFormSystemBody(
                    module = module,
                    isSubmitting = isSubmitting,
                    statusMessage = statusMessage,
                    onSubmit = onSubmitForm,
                    onResetStatus = onClearStatus,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .imePadding()
                )
            }

            DynamicModuleTemplateType.LIST_DIRECTORY -> {
                _DynamicListDirectoryBody(
                    module = module,
                    onDialPhone = { phone -> openSafeDialer(context, phone) },
                    onOpenSafeUrl = { url -> openSafeExternalUrl(context, url) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }

            DynamicModuleTemplateType.WEB_LINK -> {
                _DynamicWebLinkBody(
                    module = module,
                    onOpenSafeUrl = { url -> openSafeExternalUrl(context, url) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun _DynamicInfoPageBody(
    module: DynamicModule,
    onOpenSafeUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, BrightGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(DeepMaroon, RoyalMaroon)))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = BrightGold.copy(alpha = 0.2f),
                    border = BorderStroke(1.5.dp, BrightGold),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = remoteSectionIconVector(module.iconName),
                            contentDescription = module.title,
                            tint = BrightGold,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(module.title, color = BrightGold, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    if (module.subtitle.isNotBlank()) {
                        Text(module.subtitle, color = Color.White.copy(alpha = 0.9f), fontSize = 12.5.sp)
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.2.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = module.contentText.ifBlank { "इस सेक्शन की विस्तृत जानकारी शीघ्र जोड़ी जाएगी।" },
                color = TextDarkBrown,
                fontSize = 14.5.sp,
                lineHeight = 22.sp,
                modifier = Modifier.padding(16.dp)
            )
        }

        if (RemoteUiRouteValidator.isExternalHttpUrl(module.targetUrl)) {
            Button(
                onClick = { onOpenSafeUrl(module.targetUrl) },
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("विवरण लिंक खोलें", color = Color.White, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun _DynamicFormSystemBody(
    module: DynamicModule,
    isSubmitting: Boolean,
    statusMessage: String?,
    onSubmit: (Map<String, String>) -> Unit,
    onResetStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val values = remember(module.id) { mutableStateMapOf<String, String>() }
    val fieldErrors = remember(module.id) { mutableStateMapOf<String, String>() }
    val isSuccess = statusMessage?.startsWith("SUCCESS:") == true

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isSuccess) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                border = BorderStroke(1.5.dp, EmeraldVerified),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dynamic_form_success_card")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "सफल",
                        tint = EmeraldVerified,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = statusMessage.orEmpty().removePrefix("SUCCESS:").trim(),
                        color = EmeraldVerified,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Button(
                        onClick = {
                            values.clear()
                            fieldErrors.clear()
                            onResetStatus()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("नया फ़ॉर्म भरें", color = BrightGold, fontWeight = FontWeight.Bold)
                    }
                }
            }
            return@Column
        }

        if (module.contentText.isNotBlank()) {
            Surface(
                color = SoftGoldCream,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HeritageGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = module.contentText,
                    fontSize = 12.5.sp,
                    color = TextDarkBrown,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.2.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (module.formFields.isEmpty()) {
                    Text(
                        text = "इस फ़ॉर्म में अभी कोई फ़ील्ड कॉन्फ़िगर नहीं है।",
                        fontSize = 13.sp,
                        color = TextMutedBrown
                    )
                } else {
                    module.formFields.forEachIndexed { idx, field ->
                        val key = field.label.ifBlank { "field_$idx" }
                        val fieldType = field.resolvedType()
                        val keyboard = when (fieldType) {
                            DynamicFormFieldType.NUMBER -> KeyboardType.Number
                            DynamicFormFieldType.PHONE -> KeyboardType.Phone
                            else -> KeyboardType.Text
                        }
                        val err = fieldErrors[key]
                        OutlinedTextField(
                            value = values[key].orEmpty(),
                            onValueChange = { input ->
                                val filtered = if (fieldType == DynamicFormFieldType.PHONE) {
                                    input.filter { it.isDigit() || it == '+' }.take(13)
                                } else {
                                    input
                                }
                                values[key] = filtered
                                fieldErrors.remove(key)
                            },
                            label = {
                                Text(if (field.required) "${field.label} *" else field.label)
                            },
                            isError = err != null,
                            supportingText = err?.let { { Text(it, color = AlertCrimson, fontSize = 11.sp) } },
                            singleLine = fieldType != DynamicFormFieldType.MULTILINE,
                            minLines = if (fieldType == DynamicFormFieldType.MULTILINE) 3 else 1,
                            maxLines = if (fieldType == DynamicFormFieldType.MULTILINE) 5 else 1,
                            keyboardOptions = KeyboardOptions(keyboardType = keyboard),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalMaroon,
                                unfocusedBorderColor = HeritageGold,
                                focusedLabelColor = RoyalMaroon
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dynamic_form_field_$idx")
                        )
                    }

                    statusMessage?.takeIf { !isSuccess }?.let { errMsg ->
                        Text(
                            text = errMsg,
                            color = AlertCrimson,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = {
                            fieldErrors.clear()
                            var valid = true
                            module.formFields.forEach { field ->
                                val v = values[field.label].orEmpty().trim()
                                if (field.required && v.isBlank()) {
                                    fieldErrors[field.label] = "कृपया \"${field.label}\" भरें।"
                                    valid = false
                                } else if (field.resolvedType() == DynamicFormFieldType.PHONE && v.isNotBlank() && v.count { it.isDigit() } < 10) {
                                    fieldErrors[field.label] = "कृपया सही 10 अंकों का मोबाइल नंबर लिखें।"
                                    valid = false
                                }
                            }
                            if (valid) {
                                onSubmit(values.toMap())
                            }
                        },
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("dynamic_form_submit_btn")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                color = BrightGold,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(Icons.Default.Send, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("फ़ॉर्म जमा करें", color = BrightGold, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun _DynamicListDirectoryBody(
    module: DynamicModule,
    onDialPhone: (String) -> Unit,
    onOpenSafeUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    val filteredItems = remember(module.listItems, query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) {
            module.listItems
        } else {
            module.listItems.filter {
                it.title.lowercase().contains(q) ||
                    it.subtitle.lowercase().contains(q) ||
                    it.phoneOrLink.lowercase().contains(q)
            }
        }
    }

    Column(modifier = modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("सूची में खोजें...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = RoyalMaroon) },
            trailingIcon = {
                if (query.isNotBlank()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "साफ़ करें")
                    }
                }
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalMaroon,
                unfocusedBorderColor = HeritageGold
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (filteredItems.isEmpty()) {
            Surface(
                color = CardPureWhite,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, HeritageGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (module.listItems.isEmpty()) "अभी इस सूची में कोई आइटम नहीं जोड़ा गया है।" else "कोई मेल खाता परिणाम नहीं मिला।",
                    color = TextMutedBrown,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredItems) { item ->
                    val isUrl = RemoteUiRouteValidator.isExternalHttpUrl(item.phoneOrLink)
                    val isPhone = !isUrl && item.phoneOrLink.count { it.isDigit() } >= 6
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                        border = BorderStroke(1.dp, HeritageGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = RoyalMaroon)
                                if (item.subtitle.isNotBlank()) {
                                    Text(item.subtitle, fontSize = 12.sp, color = TextDarkBrown)
                                }
                                if (item.phoneOrLink.isNotBlank()) {
                                    Text(item.phoneOrLink, fontSize = 11.sp, color = TextMutedBrown, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            if (isPhone) {
                                IconButton(
                                    onClick = { onDialPhone(item.phoneOrLink) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Surface(shape = CircleShape, color = EmeraldVerified, modifier = Modifier.size(38.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Call, contentDescription = "कॉल करें", tint = Color.White, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                            } else if (isUrl) {
                                IconButton(
                                    onClick = { onOpenSafeUrl(item.phoneOrLink) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Surface(shape = CircleShape, color = DeepSaffron, modifier = Modifier.size(38.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "लिंक खोलें", tint = Color.White, modifier = Modifier.size(18.dp))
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
}

@Composable
private fun _DynamicWebLinkBody(
    module: DynamicModule,
    onOpenSafeUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isValid = RemoteUiRouteValidator.isExternalHttpUrl(module.targetUrl)
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Surface(
            shape = CircleShape,
            color = SoftGoldCream,
            border = BorderStroke(2.dp, HeritageGold),
            modifier = Modifier.size(72.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Link, contentDescription = null, tint = RoyalMaroon, modifier = Modifier.size(36.dp))
            }
        }
        Text(module.title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = RoyalMaroon)
        if (module.subtitle.isNotBlank()) {
            Text(module.subtitle, fontSize = 13.sp, color = TextDarkBrown)
        }
        if (module.contentText.isNotBlank()) {
            Text(module.contentText, fontSize = 12.5.sp, color = TextMutedBrown)
        }
        Surface(
            color = CardPureWhite,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (isValid) module.targetUrl else "अमान्य या खाली लिंक (केवल https:// या http:// समर्थित)",
                fontSize = 12.sp,
                color = if (isValid) DeepSaffron else AlertCrimson,
                modifier = Modifier.padding(12.dp)
            )
        }
        Button(
            onClick = { onOpenSafeUrl(module.targetUrl) },
            enabled = isValid,
            colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("ब्राउज़र में सुरक्षित खोलें", color = BrightGold, fontWeight = FontWeight.ExtraBold)
        }
    }
}

private fun openSafeExternalUrl(context: android.content.Context, rawUrl: String) {
    val clean = rawUrl.trim()
    if (!RemoteUiRouteValidator.isExternalHttpUrl(clean)) return
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(clean))
        context.startActivity(intent)
    }
}

private fun openSafeDialer(context: android.content.Context, rawPhone: String) {
    val digits = rawPhone.filter { it.isDigit() || it == '+' }.take(16)
    if (digits.count { it.isDigit() } < 6) return
    runCatching {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits"))
        context.startActivity(intent)
    }
}
