package com.iqra.deenlipi.ui.dialogs

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.iqra.deenlipi.services.InspirationQuote
import com.iqra.deenlipi.services.IslamicInspirationShareService
import com.iqra.deenlipi.services.QuoteCategory
import com.iqra.deenlipi.services.ShareCardRenderer
import com.iqra.deenlipi.services.ShareCardTemplate
import com.iqra.deenlipi.ui.theme.SoftGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareCardDialog(
    initialQuote: InspirationQuote? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedTemplate by remember { mutableStateOf(ShareCardTemplate.EMERALD_GOLD) }

    val allQuotes = remember(initialQuote) {
        if (initialQuote != null && IslamicInspirationShareService.curatedQuotes.none { it.id == initialQuote.id }) {
            listOf(initialQuote) + IslamicInspirationShareService.curatedQuotes
        } else {
            IslamicInspirationShareService.curatedQuotes
        }
    }

    var selectedQuote by remember {
        mutableStateOf(initialQuote ?: allQuotes.first())
    }

    var selectedCategoryFilter by remember {
        mutableStateOf<QuoteCategory?>(initialQuote?.category)
    }

    var customNote by remember { mutableStateOf("") }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var templateDropdownExpanded by remember { mutableStateOf(false) }
    var quoteDropdownExpanded by remember { mutableStateOf(false) }

    val displayedQuotes = remember(allQuotes, selectedCategoryFilter) {
        if (selectedCategoryFilter == null) allQuotes
        else allQuotes.filter { it.category == selectedCategoryFilter }
    }

    // Live preview bitmap
    val previewBitmap = remember(selectedTemplate, selectedQuote, customNote) {
        IslamicInspirationShareService.renderInspirationBitmap(
            context = context,
            quote = selectedQuote,
            template = selectedTemplate,
            customNote = customNote.ifBlank { null }
        )
    }

    val saveToGalleryWithPermission = rememberGallerySaveAction { msg ->
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        val safeInsets = com.iqra.deenlipi.ui.components.rememberSafeDialogInsets()
        val dialogTitle = when (selectedQuote.category) {
            QuoteCategory.EID -> "ঈদ মোবারক কার্ড"
            QuoteCategory.RAMADAN -> "রমজান মোবারক কার্ড"
            else -> "ইসলামিক কার্ড"
        }
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(top = safeInsets.top, bottom = safeInsets.bottom)
                .imePadding()
                .testTag("share_card_dialog_surface"),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FormatQuote,
                                contentDescription = null,
                                tint = SoftGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = dialogTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("share_card_close_btn")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "বন্ধ করুন",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { saveToGalleryWithPermission(previewBitmap) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("share_card_save_gallery_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "সংরক্ষণ",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }

                            Button(
                                onClick = {
                                    val caption = IslamicInspirationShareService.buildInspirationShareCaption(
                                        quote = selectedQuote,
                                        customNote = customNote
                                    )
                                    ShareCardRenderer.shareBitmapCard(context, previewBitmap, caption)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("share_card_confirm_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "শেয়ার করুন",
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Row 1: Minimalist 2-column Dropdowns (Category + Design Template)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Category Dropdown
                    ExposedDropdownMenuBox(
                        expanded = categoryDropdownExpanded,
                        onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_card_categories_row")
                    ) {
                        OutlinedTextField(
                            value = selectedCategoryFilter?.labelBn ?: "সব বিভাগ",
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            label = { Text("বিভাগ", maxLines = 1, softWrap = false) },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded)
                            },
                            shape = RoundedCornerShape(12.dp),
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = categoryDropdownExpanded,
                            onDismissRequest = { categoryDropdownExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "সব বিভাগ",
                                        fontWeight = if (selectedCategoryFilter == null) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    selectedCategoryFilter = null
                                    categoryDropdownExpanded = false
                                },
                                modifier = Modifier.testTag("category_filter_all")
                            )
                            QuoteCategory.entries.forEach { cat ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            cat.labelBn,
                                            fontWeight = if (selectedCategoryFilter == cat) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        selectedCategoryFilter = cat
                                        val firstInCat = allQuotes.firstOrNull { it.category == cat }
                                        if (firstInCat != null && selectedQuote.category != cat) {
                                            selectedQuote = firstInCat
                                        }
                                        categoryDropdownExpanded = false
                                    },
                                    modifier = Modifier.testTag("category_filter_${cat.name}")
                                )
                            }
                        }
                    }

                    // Design Template Dropdown
                    val shortTemplateName: (ShareCardTemplate) -> String = { tmpl ->
                        when (tmpl) {
                            ShareCardTemplate.EMERALD_GOLD -> "সবুজ-সোনালী"
                            ShareCardTemplate.WARM_CREAM -> "উষ্ণ সাদা"
                            ShareCardTemplate.DARK_CALLIGRAPHY -> "রজনী ডার্ক"
                            ShareCardTemplate.GEOMETRIC -> "জ্যামিতিক"
                            ShareCardTemplate.DAWN_GRADIENT -> "ভোরের আলো"
                        }
                    }
                    ExposedDropdownMenuBox(
                        expanded = templateDropdownExpanded,
                        onExpandedChange = { templateDropdownExpanded = !templateDropdownExpanded },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_card_templates_row")
                    ) {
                        OutlinedTextField(
                            value = shortTemplateName(selectedTemplate),
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            label = { Text("ডিজাইন", maxLines = 1, softWrap = false) },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = templateDropdownExpanded)
                            },
                            shape = RoundedCornerShape(12.dp),
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = templateDropdownExpanded,
                            onDismissRequest = { templateDropdownExpanded = false }
                        ) {
                            ShareCardTemplate.entries.forEach { tmpl ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            tmpl.titleBn,
                                            fontWeight = if (tmpl == selectedTemplate) FontWeight.Bold else FontWeight.Normal,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    },
                                    onClick = {
                                        selectedTemplate = tmpl
                                        templateDropdownExpanded = false
                                    },
                                    modifier = Modifier.testTag("template_${tmpl.id}")
                                )
                            }
                        }
                    }
                }

                // Row 2: Quote Dropdown
                ExposedDropdownMenuBox(
                    expanded = quoteDropdownExpanded,
                    onExpandedChange = { quoteDropdownExpanded = !quoteDropdownExpanded },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_card_quotes_row")
                ) {
                    OutlinedTextField(
                        value = selectedQuote.bengaliText,
                        onValueChange = {},
                        readOnly = true,
                        singleLine = true,
                        label = { Text("পছন্দের বাণী", maxLines = 1, softWrap = false) },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = quoteDropdownExpanded)
                        },
                        shape = RoundedCornerShape(12.dp),
                        textStyle = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = quoteDropdownExpanded,
                        onDismissRequest = { quoteDropdownExpanded = false }
                    ) {
                        displayedQuotes.forEach { q ->
                            DropdownMenuItem(
                                text = {
                                    Column(modifier = Modifier.padding(vertical = 2.dp)) {
                                        Text(
                                            text = q.bengaliText,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = if (q.id == selectedQuote.id) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${q.category.labelBn} · ${q.sourceBn}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                },
                                onClick = {
                                    selectedQuote = q
                                    quoteDropdownExpanded = false
                                },
                                modifier = Modifier.testTag("quote_${q.id}")
                            )
                        }
                    }
                }

                // Center Hero: Clean Live 1:1 Card Preview
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .testTag("share_card_preview_card"),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = "শেয়ার কার্ড প্রিভিউ",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Subtle optional note / sender name
                val isGreeting = selectedQuote.category == QuoteCategory.EID || selectedQuote.category == QuoteCategory.RAMADAN
                OutlinedTextField(
                    value = customNote,
                    onValueChange = { customNote = it },
                    label = {
                        Text(if (isGreeting) "প্রেরকের নাম (ঐচ্ছিক)" else "ছোট নোট (ঐচ্ছিক)")
                    },
                    placeholder = {
                        Text(if (isGreeting) "যেমন: আপনার নাম বা পরিবার" else "যেমন: জাযাকাল্লাহু খাইর")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_card_custom_note_input")
                )
            }
        }
    }
}
