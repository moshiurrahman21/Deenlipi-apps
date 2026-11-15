package com.example.ui.dialogs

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.services.InspirationQuote
import com.example.services.IslamicInspirationShareService
import com.example.services.QuoteCategory
import com.example.services.ShareCardRenderer
import com.example.services.ShareCardTemplate
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.MutedText
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SoftGold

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
    var isSaving by remember { mutableStateOf(false) }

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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 20.dp)
                .testTag("share_card_dialog_surface"),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.FormatQuote,
                            contentDescription = null,
                            tint = SoftGold,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        val dialogTitle = when (selectedQuote.category) {
                            QuoteCategory.EID -> "ঈদ মোবারক কার্ড তৈরি করুন"
                            QuoteCategory.RAMADAN -> "রমজান মোবারক কার্ড তৈরি করুন"
                            else -> "ইসলামিক কার্ড শেয়ার"
                        }
                        Text(
                            text = dialogTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("share_card_close_btn")) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Card Preview (Square 1:1 aspect ratio)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .testTag("share_card_preview_card"),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = "শেয়ার কার্ড প্রিভিউ",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Template Selector (5 Templates)
                Text(
                    text = "ডিজাইন টেমপ্লেট নির্বাচন করুন:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_card_templates_row")
                ) {
                    items(ShareCardTemplate.entries.toTypedArray()) { tmpl ->
                        val isSelected = tmpl == selectedTemplate
                        Surface(
                            color = if (isSelected) DeepEmerald else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) SoftGold else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .clickable { selectedTemplate = tmpl }
                                .testTag("template_${tmpl.id}")
                        ) {
                            Text(
                                text = tmpl.titleBn,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) SoftGold else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Category Filter Row
                Text(
                    text = "বিষয় বা বিভাগ:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_card_categories_row")
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategoryFilter == null,
                            onClick = { selectedCategoryFilter = null },
                            label = { Text("সব") },
                            modifier = Modifier.testTag("category_filter_all")
                        )
                    }
                    items(QuoteCategory.entries.toTypedArray()) { cat ->
                        FilterChip(
                            selected = selectedCategoryFilter == cat,
                            onClick = { selectedCategoryFilter = cat },
                            label = { Text(cat.labelBn) },
                            modifier = Modifier.testTag("category_filter_${cat.name}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Quote Selector (Curated list)
                Text(
                    text = "বাণী বা বার্তা নির্বাচন করুন:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_card_quotes_row")
                ) {
                    items(displayedQuotes) { q ->
                        val isSelected = q.id == selectedQuote.id
                        Surface(
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) SoftGold else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .clickable { selectedQuote = q }
                                .testTag("quote_${q.id}")
                        ) {
                            Text(
                                text = "${q.category.labelBn} (${q.sourceBn})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Contextual Note / Sender name
                val isGreeting = selectedQuote.category == QuoteCategory.EID || selectedQuote.category == QuoteCategory.RAMADAN
                OutlinedTextField(
                    value = customNote,
                    onValueChange = { customNote = it },
                    label = {
                        Text(if (isGreeting) "শুভেচ্ছা প্রেরকের নাম (ঐচ্ছিক)" else "ব্যক্তিগত অনুভূতি বা নোট (ঐচ্ছিক)")
                    },
                    placeholder = {
                        Text(if (isGreeting) "যেমন: মুসাফির ও পরিবার" else "যেমন: আলহামদুলিল্লাহ, আজকের দিনটি প্রশান্তিতে কাটুক।")
                    },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_card_custom_note_input")
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Action Buttons: Share & Save
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Save to Gallery
                    OutlinedButton(
                        onClick = {
                            isSaving = true
                            val result = ShareCardRenderer.saveBitmapToGallery(context, previewBitmap)
                            isSaving = false
                            result.fold(
                                onSuccess = { msg -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() },
                                onFailure = { err -> Toast.makeText(context, "গ্যালারিতে সংরক্ষণ ব্যর্থ হয়েছে: ${err.localizedMessage ?: "অনুমতি প্রয়োজন"}", Toast.LENGTH_SHORT).show() }
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_card_save_gallery_button"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(imageVector = Icons.Default.Download, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("গ্যালারিতে সংরক্ষণ", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                    }

                    // Share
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
                            .testTag("share_card_confirm_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ছবি শেয়ার করুন", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
