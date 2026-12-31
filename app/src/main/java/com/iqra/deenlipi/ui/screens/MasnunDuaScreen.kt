package com.iqra.deenlipi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import java.util.Calendar
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.HabitEntity
import com.iqra.deenlipi.services.DuaCategory
import com.iqra.deenlipi.services.InspirationQuote
import com.iqra.deenlipi.services.MasnunDuaItem
import com.iqra.deenlipi.services.MasnunDuaService
import com.iqra.deenlipi.services.QuoteCategory
import com.iqra.deenlipi.services.SampleDataFeature
import com.iqra.deenlipi.ui.components.SampleDataFeatureBanner
import com.iqra.deenlipi.ui.dialogs.ShareCardDialog
import com.iqra.deenlipi.ui.theme.arabicTextStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MasnunDuaScreen(
    favoriteDuaIds: Set<String>,
    habits: List<HabitEntity>,
    arabicFontStyleId: String = com.iqra.deenlipi.ui.theme.QuranArabicScriptStyle.INDOPAK.id,
    onToggleFavorite: (String) -> Unit,
    onAddDuaToAmal: (dua: MasnunDuaItem, dailyTarget: Int, updateIfExists: Boolean) -> Unit,
    onBack: () -> Unit = {},
    embeddedMode: Boolean = false,
    hasSampleData: Boolean = false,
    sampleRecordCount: Int = 0,
    onLoadSampleData: () -> Unit = {},
    onClearSampleData: () -> Unit = {}
) {
    val context = LocalContext.current
    val todayKey = remember { BengaliFormat.todayDateKey() }
    val dayOfYear = remember { Calendar.getInstance(BengaliFormat.dhakaTimeZone).get(Calendar.DAY_OF_YEAR) }
    val dailyDua = remember(dayOfYear) { MasnunDuaService.getDailyDua(dayOfYear) }

    val readPrefs = remember { context.getSharedPreferences("deenlipi_dua_read_prefs", android.content.Context.MODE_PRIVATE) }
    val readTodayIds = remember(todayKey) {
        val saved = readPrefs.getStringSet("read_$todayKey", emptySet()) ?: emptySet()
        mutableStateMapOf<String, Boolean>().apply { saved.forEach { put(it, true) } }
    }
    val duaTapCounts = remember(todayKey) {
        mutableStateMapOf<String, Int>().apply {
            MasnunDuaService.verifiedDuas.forEach { d ->
                val c = readPrefs.getInt("cnt_${todayKey}_${d.id}", 0)
                if (c > 0) put(d.id, c)
            }
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<DuaCategory?>(null) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var showBengaliMeaning by remember { mutableStateOf(true) }
    var arabicFontSizeSp by remember { mutableFloatStateOf(21f) }

    var detailDua by remember { mutableStateOf<MasnunDuaItem?>(null) }
    var targetDialogDua by remember { mutableStateOf<MasnunDuaItem?>(null) }
    var shareDuaQuote by remember { mutableStateOf<InspirationQuote?>(null) }

    val linkedHabitsByDuaId = remember(habits) {
        habits.filter { !it.archived && !it.sourceDuaId.isNullOrBlank() }
            .associateBy { it.sourceDuaId!! }
    }

    val filteredDuas = remember(searchQuery, selectedCategory, favoritesOnly, favoriteDuaIds) {
        MasnunDuaService.filterDuas(
            query = searchQuery,
            selectedCategory = selectedCategory,
            favoritesOnly = favoritesOnly,
            favoriteIds = favoriteDuaIds
        )
    }

    val duaListContent: @Composable (PaddingValues) -> Unit = { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .testTag("dua_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Clean Search, Category Dropdown & Compact Reading Controls
            item(key = "dua_scrollable_controls") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Search box
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("দোয়া, অর্থ বা হাদিস খুঁজুন...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "পরিষ্কার করুন")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dua_search_input")
                    )

                    // Category Dropdown + Favorites Toggle (clean, zero horizontal pill clutter)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = categoryDropdownExpanded,
                            onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = selectedCategory?.labelBn ?: "সব বিভাগ (${BengaliFormat.number(MasnunDuaService.verifiedDuas.size)})",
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
                                            "সব বিভাগ (${BengaliFormat.number(MasnunDuaService.verifiedDuas.size)})",
                                            fontWeight = if (selectedCategory == null && !favoritesOnly) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        selectedCategory = null
                                        favoritesOnly = false
                                        categoryDropdownExpanded = false
                                    },
                                    modifier = Modifier.testTag("dua_filter_all")
                                )
                                MasnunDuaService.categories.forEach { category ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                category.labelBn,
                                                fontWeight = if (selectedCategory == category && !favoritesOnly) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            favoritesOnly = false
                                            selectedCategory = category
                                            categoryDropdownExpanded = false
                                        },
                                        modifier = Modifier.testTag("dua_category_${category.id}")
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = { favoritesOnly = !favoritesOnly },
                            shape = RoundedCornerShape(12.dp),
                            color = if (favoritesOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (favoritesOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .height(54.dp)
                                .padding(top = 6.dp)
                                .testTag("dua_filter_favorites")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (favoritesOnly) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = "পছন্দের দোয়া",
                                    tint = if (favoritesOnly) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = BengaliFormat.number(favoriteDuaIds.size),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (favoritesOnly) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Compact Reading Controls Strip: Bengali Meaning Toggle + Arabic Font Size (+/-)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = showBengaliMeaning,
                            onClick = { showBengaliMeaning = !showBengaliMeaning },
                            label = {
                                Text(
                                    text = if (showBengaliMeaning) "অর্থ: চালু" else "অর্থ: বন্ধ",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            modifier = Modifier.testTag("dua_toggle_meaning_btn")
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "ফন্ট ${BengaliFormat.number(arabicFontSizeSp.toInt())}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = { arabicFontSizeSp = (arabicFontSizeSp - 2f).coerceAtLeast(16f) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(30.dp).testTag("dua_font_minus")
                            ) { Text("A−", style = MaterialTheme.typography.labelSmall) }
                            OutlinedButton(
                                onClick = { arabicFontSizeSp = (arabicFontSizeSp + 2f).coerceAtMost(32f) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(30.dp).testTag("dua_font_plus")
                            ) { Text("A+", style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                }
            }

            // Daily Dua Spotlight Card
            if (searchQuery.isBlank() && selectedCategory == null && !favoritesOnly) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dua_daily_spotlight")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "আজকের নির্বাচিত মাসনূন দোয়া",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    TextButton(
                                        onClick = { detailDua = dailyDua },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                    ) { Text("পড়ুন →", style = MaterialTheme.typography.labelSmall) }
                                }
                                Text(
                                    text = dailyDua.titleBn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = com.iqra.deenlipi.services.QuranService.formatArabicForHafeziDisplay(dailyDua.arabicText, arabicFontStyleId),
                                    style = arabicTextStyle(fontSize = 19.sp, styleId = arabicFontStyleId),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "সূত্র: ${dailyDua.referenceBn} (${dailyDua.hadithGradingBn})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }

            val isDuaFavoritesEmpty = favoriteDuaIds.isEmpty()
            if (hasSampleData || isDuaFavoritesEmpty) {
                item(key = "dua_sample_data_banner") {
                    SampleDataFeatureBanner(
                        feature = SampleDataFeature.MASNUN_DUA,
                        hasSampleData = hasSampleData,
                        isFeatureEmpty = isDuaFavoritesEmpty,
                        sampleRecordCount = sampleRecordCount,
                        onLoadSampleData = onLoadSampleData,
                        onClearSampleData = onClearSampleData
                    )
                }
            }

                item {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${BengaliFormat.number(filteredDuas.size)}টি প্রামাণ্য দোয়া (অফলাইনে পাঠযোগ্য)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                if (filteredDuas.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dua_empty_state")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (favoritesOnly && favoriteDuaIds.isEmpty()) {
                                        "এখনো কোনো দোয়া পছন্দের তালিকায় সংরক্ষিত হয়নি"
                                    } else {
                                        "এই অনুসন্ধানে কোনো দোয়া পাওয়া যায়নি"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedButton(
                                    onClick = {
                                        searchQuery = ""
                                        selectedCategory = null
                                        favoritesOnly = false
                                    }
                                ) {
                                    Text("সব দোয়া দেখুন")
                                }
                            }
                        }
                    }
                } else {
                    items(filteredDuas, key = { it.id }) { dua ->
                        val isFavorite = dua.id in favoriteDuaIds
                        val linkedHabit = linkedHabitsByDuaId[dua.id]
                        val isReadToday = readTodayIds[dua.id] == true
                        val currentCount = duaTapCounts[dua.id] ?: 0
                        DuaLibraryCard(
                            dua = dua,
                            isFavorite = isFavorite,
                            linkedHabit = linkedHabit,
                            arabicFontStyleId = arabicFontStyleId,
                            arabicFontSizeSp = arabicFontSizeSp,
                            showBengaliMeaning = showBengaliMeaning,
                            isReadToday = isReadToday,
                            readCount = currentCount,
                            onToggleReadToday = {
                                val next = !isReadToday
                                readTodayIds[dua.id] = next
                                val set = readTodayIds.filterValues { it }.keys.toSet()
                                readPrefs.edit().putStringSet("read_$todayKey", set).apply()
                            },
                            onIncrementCount = {
                                val nextCnt = currentCount + 1
                                duaTapCounts[dua.id] = nextCnt
                                readPrefs.edit().putInt("cnt_${todayKey}_${dua.id}", nextCnt).apply()
                                if (nextCnt >= dua.recommendedDailyTarget) {
                                    readTodayIds[dua.id] = true
                                    val set = readTodayIds.filterValues { it }.keys.toSet()
                                    readPrefs.edit().putStringSet("read_$todayKey", set).apply()
                                }
                            },
                            onToggleFavorite = { onToggleFavorite(dua.id) },
                            onViewDetails = { detailDua = dua },
                            onOpenAddToAmal = { targetDialogDua = dua },
                            onOpenShareCard = {
                                shareDuaQuote = InspirationQuote(
                                    id = "dua_${dua.id}",
                                    arabicText = dua.arabicText,
                                    bengaliText = dua.meaningBn,
                                    sourceBn = "${dua.titleBn} (${dua.referenceBn})",
                                    category = QuoteCategory.DUA,
                                    transliteration = dua.pronunciationBn
                                )
                            }
                        )
                    }
                }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }

    if (!embeddedMode) {
        Scaffold(
            modifier = Modifier.navigationBarsPadding(),
            contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                    title = {
                        Column {
                            Text(
                                text = "মাসনূন দোয়া সংকলন",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "যাচাইকৃত ${BengaliFormat.number(MasnunDuaService.verifiedDuas.size)}টি সহীহ ও হাসান দোয়া",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("dua_back_button")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "পিছনে"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        ) { innerPadding ->
            duaListContent(innerPadding)
        }
    } else {
        duaListContent(PaddingValues(0.dp))
    }

    detailDua?.let { selectedDua ->
        val linkedHabit = linkedHabitsByDuaId[selectedDua.id]
        val isFav = selectedDua.id in favoriteDuaIds
        DuaDetailsDialog(
            dua = selectedDua,
            isFavorite = isFav,
            linkedHabit = linkedHabit,
            arabicFontStyleId = arabicFontStyleId,
            onToggleFavorite = { onToggleFavorite(selectedDua.id) },
            onAddOrUpdateAmal = {
                detailDua = null
                targetDialogDua = selectedDua
            },
            onOpenShareCard = {
                shareDuaQuote = InspirationQuote(
                    id = "dua_${selectedDua.id}",
                    arabicText = selectedDua.arabicText,
                    bengaliText = selectedDua.meaningBn,
                    sourceBn = "${selectedDua.titleBn} (${selectedDua.referenceBn})",
                    category = QuoteCategory.DUA,
                    transliteration = selectedDua.pronunciationBn
                )
            },
            onDismiss = { detailDua = null }
        )
    }

    targetDialogDua?.let { duaToAdd ->
        val linkedHabit = linkedHabitsByDuaId[duaToAdd.id]
        AddDuaToAmalDialog(
            dua = duaToAdd,
            existingLinkedHabit = linkedHabit,
            onConfirm = { target ->
                onAddDuaToAmal(duaToAdd, target, true)
                targetDialogDua = null
            },
            onDismiss = { targetDialogDua = null }
        )
    }

    if (shareDuaQuote != null) {
        ShareCardDialog(
            initialQuote = shareDuaQuote,
            onDismiss = { shareDuaQuote = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DuaLibraryCard(
    dua: MasnunDuaItem,
    isFavorite: Boolean,
    linkedHabit: HabitEntity?,
    arabicFontStyleId: String,
    arabicFontSizeSp: Float = 21f,
    showBengaliMeaning: Boolean = true,
    isReadToday: Boolean = false,
    readCount: Int = 0,
    onToggleReadToday: () -> Unit = {},
    onIncrementCount: () -> Unit = {},
    onToggleFavorite: () -> Unit,
    onViewDetails: () -> Unit,
    onOpenAddToAmal: () -> Unit,
    onOpenShareCard: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (linkedHabit != null) 1.5.dp else 1.dp,
            color = if (linkedHabit != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dua_card_${dua.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dua.titleBn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = dua.category.labelBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = dua.hadithGradingBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (linkedHabit != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "আমলে যুক্ত · দৈনিক ${BengaliFormat.number(linkedHabit.dailyTarget)} বার",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("dua_fav_${dua.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isFavorite) "পছন্দ থেকে সরান" else "পছন্দে যোগ করুন",
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Arabic block (Imdadia Hafezi IndoPak / selected Arabic script)
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = com.iqra.deenlipi.services.QuranService.formatArabicForHafeziDisplay(dua.arabicText, arabicFontStyleId),
                    style = arabicTextStyle(
                        fontSize = arabicFontSizeSp.sp,
                        styleId = arabicFontStyleId
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Separate pronunciation
            Text(
                text = "উচ্চারণ:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = dua.pronunciationBn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (showBengaliMeaning) {
                Spacer(modifier = Modifier.height(8.dp))

                // Separate meaning
                Text(
                    text = "অর্থ:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = dua.meaningBn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "সূত্র: ${dua.referenceBn}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(14.dp))
            // Balanced 2-button primary interactive row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (dua.recommendedDailyTarget > 1) {
                    OutlinedButton(
                        onClick = onIncrementCount,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isReadToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isReadToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else androidx.compose.ui.graphics.Color.Transparent
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("dua_count_${dua.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (isReadToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isReadToday) "✓ ${BengaliFormat.number(readCount)}/${BengaliFormat.number(dua.recommendedDailyTarget)}" else "+১ (${BengaliFormat.number(readCount)}/${BengaliFormat.number(dua.recommendedDailyTarget)})",
                            maxLines = 1,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isReadToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onToggleReadToday,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isReadToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isReadToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else androidx.compose.ui.graphics.Color.Transparent
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("dua_read_${dua.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (isReadToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isReadToday) "পড়া হয়েছে" else "পড়া চিহ্নিত",
                            maxLines = 1,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isReadToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Button(
                    onClick = onOpenAddToAmal,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (linkedHabit != null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                        contentColor = if (linkedHabit != null) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("dua_add_amal_${dua.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.AddTask,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (linkedHabit != null) "লক্ষ্য আপডেট" else "আমলে যোগ",
                        maxLines = 1,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            Spacer(modifier = Modifier.height(4.dp))

            // Clean symmetrical utility bar: Details | Share Card (+ quick read mark for multi-count)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onViewDetails,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("dua_detail_${dua.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "বিস্তারিত",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = onOpenShareCard,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("dua_share_${dua.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "কার্ড শেয়ার",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (dua.recommendedDailyTarget > 1) {
                    TextButton(
                        onClick = onToggleReadToday,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("dua_read_${dua.id}")
                    ) {
                        Text(
                            text = if (isReadToday) "✓ সম্পন্ন" else "চিহ্নিত করুন",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isReadToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DuaDetailsDialog(
    dua: MasnunDuaItem,
    isFavorite: Boolean,
    linkedHabit: HabitEntity?,
    arabicFontStyleId: String,
    onToggleFavorite: () -> Unit,
    onAddOrUpdateAmal: () -> Unit,
    onOpenShareCard: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dua.titleBn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isFavorite) "পছন্দ থেকে সরান" else "পছন্দে যোগ করুন",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = com.iqra.deenlipi.services.QuranService.formatArabicForHafeziDisplay(dua.arabicText, arabicFontStyleId),
                        style = arabicTextStyle(
                            fontSize = 22.sp,
                            styleId = arabicFontStyleId
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
                Text(
                    text = "উচ্চারণ:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(text = dua.pronunciationBn, style = MaterialTheme.typography.bodyMedium)

                Text(
                    text = "অর্থ:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(text = dua.meaningBn, style = MaterialTheme.typography.bodyMedium)

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "কখন পড়বেন: ${dua.occasionBn}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ফযীলত: ${dua.benefitBn}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "সূত্র: ${dua.referenceBn} · মান: ${dua.hadithGradingBn}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onOpenShareCard,
                    modifier = Modifier.testTag("dua_detail_share_${dua.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("কার্ড শেয়ার")
                }
                Button(
                    onClick = onAddOrUpdateAmal,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(if (linkedHabit != null) "আমল লক্ষ্য আপডেট" else "আমলে যোগ করুন")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বন্ধ করুন")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddDuaToAmalDialog(
    dua: MasnunDuaItem,
    existingLinkedHabit: HabitEntity?,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val initialTarget = existingLinkedHabit?.dailyTarget ?: dua.recommendedDailyTarget
    var targetText by remember(dua.id, existingLinkedHabit?.dailyTarget) {
        mutableStateOf(initialTarget.toString())
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val presets = remember(dua.recommendedDailyTarget) {
        listOf(1, 3, 7, 33, 100, dua.recommendedDailyTarget).distinct().sorted()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existingLinkedHabit != null) {
                    "আমল লক্ষ্য আপডেট করুন"
                } else {
                    "আমল তালিকায় দোয়া যোগ করুন"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = dua.titleBn,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (existingLinkedHabit != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "এই দোয়াটি ইতিমধ্যেই আপনার আমল তালিকায় যুক্ত আছে। নতুন দৈনিক লক্ষ্য সংরক্ষণ করলে ডুপ্লিকেট ছাড়াই লক্ষ্য আপডেট হবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else {
                    Text(
                        text = "সুন্নাহ অনুযায়ী প্রস্তাবিত দৈনিক লক্ষ্য: ${BengaliFormat.number(dua.recommendedDailyTarget)} বার",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { preset ->
                        FilterChip(
                            selected = targetText.trim() == preset.toString(),
                            onClick = {
                                targetText = preset.toString()
                                errorMessage = null
                            },
                            label = { Text("${BengaliFormat.number(preset)} বার") },
                            modifier = Modifier.testTag("dua_target_preset_$preset")
                        )
                    }
                }

                OutlinedTextField(
                    value = targetText,
                    onValueChange = {
                        if (it.length <= 3) {
                            targetText = it
                            errorMessage = null
                        }
                    },
                    label = { Text("দৈনিক লক্ষ্য (১ থেকে ৯৯৯)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dua_target_input")
                )

                errorMessage?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = targetText.trim().toIntOrNull()
                    if (parsed == null || parsed !in 1..999) {
                        errorMessage = "দয়া করে ১ থেকে ৯৯৯ এর মধ্যে একটি সংখ্যা দিন"
                    } else {
                        onConfirm(parsed)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("dua_confirm_add_amal")
            ) {
                Text("সংরক্ষণ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}

