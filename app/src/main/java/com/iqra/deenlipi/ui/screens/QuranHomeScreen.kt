package com.iqra.deenlipi.ui.screens

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.QuranBookmarkEntity
import com.iqra.deenlipi.data.QuranGoalEntity
import com.iqra.deenlipi.data.QuranHistoryEntity
import com.iqra.deenlipi.data.QuranLastReadEntity
import com.iqra.deenlipi.services.JuzMeta
import com.iqra.deenlipi.services.QuranDailyProgressSummary
import com.iqra.deenlipi.services.QuranProgressService
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.QuranWeeklyDayProgress
import com.iqra.deenlipi.services.SampleDataFeature
import com.iqra.deenlipi.services.SurahMeta
import com.iqra.deenlipi.ui.components.DeenlipiDatePickerField
import com.iqra.deenlipi.ui.components.SampleDataFeatureBanner
import com.iqra.deenlipi.ui.theme.CardWhite
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.LightGreen
import com.iqra.deenlipi.ui.theme.LightGreenBorder
import com.iqra.deenlipi.ui.theme.MutedText
import com.iqra.deenlipi.ui.theme.OffWhite
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.ui.theme.QuranArabicScriptStyle
import com.iqra.deenlipi.ui.theme.arabicTextStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuranHomeScreen(
    lastRead: QuranLastReadEntity?,
    bookmarks: List<QuranBookmarkEntity>,
    history: List<QuranHistoryEntity>,
    goal: QuranGoalEntity,
    onOpenSurah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onDeleteBookmark: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onUpdateBookmarkNote: (surahNumber: Int, ayahNumber: Int, note: String) -> Unit,
    onUpdateGoal: (dailyTargetAyahs: Int, khatamTargetDays: Int, khatamStartDate: String) -> Unit,
    dailyProgressSummary: QuranDailyProgressSummary? = null,
    weeklyProgress: List<QuranWeeklyDayProgress> = emptyList(),
    onOpenAudioLibrary: (initialTab: Int) -> Unit = {},
    onPlaySurahAudio: (SurahMeta) -> Unit = {},
    arabicFontStyleId: String = QuranArabicScriptStyle.INDOPAK.id,
    onOpenHafeziPdf: (targetPage: Int?) -> Unit = {},
    onOpenNooraniQuran: () -> Unit = {},
    hasSampleData: Boolean = false,
    sampleRecordCount: Int = 0,
    onLoadSampleData: () -> Unit = {},
    onClearSampleData: () -> Unit = {}
) {
    val context = LocalContext.current

    val surahsMeta = remember { QuranService.getSurahsMeta(context) }
    val juzMeta = remember { QuranService.getJuzMeta(context) }

    var selectedTab by remember { mutableIntStateOf(0) } // 0=Surah, 1=Juz, 2=Bookmark, 3=History & Goal
    val tabTitles = listOf("সূরা (১১৪)", "পারা (৩০)", "বুকমার্ক", "ইতিহাস ও লক্ষ্য")

    var searchQuery by remember { mutableStateOf("") }
    var showGoalDialog by remember { mutableStateOf(false) }

    var editingBookmark by remember { mutableStateOf<QuranBookmarkEntity?>(null) }
    var editNoteText by remember { mutableStateOf("") }

    // Pre-warm Hafezi PDF renderer on background thread to ensure instantaneous opening
    LaunchedEffect(Unit) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                com.iqra.deenlipi.services.HafeziPdfRendererService.ensureRenderer(context)
            } catch (_: Throwable) {
                // Silently ignore if already running
            }
        }
    }

    val filteredSurahs = remember(searchQuery, surahsMeta) {
        if (searchQuery.isBlank()) {
            surahsMeta
        } else {
            val q = searchQuery.trim().lowercase()
            surahsMeta.filter { s ->
                s.number.toString() == q ||
                BengaliFormat.number(s.number) == q ||
                s.nameBn.lowercase().contains(q) ||
                s.transliterationBn.lowercase().contains(q) ||
                s.nameEn.lowercase().contains(q) ||
                s.nameAr.contains(q) ||
                s.meaningBn.lowercase().contains(q)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("quran_home_lazy_column"),
            contentPadding = PaddingValues(bottom = 120.dp)
        ) {
            // 1. Continue Reading or Start Card
            item {
                ContinueReadingCard(
                    lastRead = lastRead,
                    onContinue = {
                        if (lastRead != null) {
                            onOpenSurah(lastRead.surahNumber, lastRead.ayahNumber)
                        } else {
                            onOpenSurah(1, 1)
                        }
                    }
                )
            }

            val isQuranDataEmpty = bookmarks.isEmpty() &&
                history.isEmpty() &&
                (dailyProgressSummary?.completedAyahs ?: 0) == 0 &&
                lastRead == null
            if (hasSampleData || isQuranDataEmpty) {
                item(key = "quran_sample_data_banner") {
                    SampleDataFeatureBanner(
                        feature = SampleDataFeature.QURAN,
                        hasSampleData = hasSampleData,
                        isFeatureEmpty = isQuranDataEmpty,
                        sampleRecordCount = sampleRecordCount,
                        onLoadSampleData = onLoadSampleData,
                        onClearSampleData = onClearSampleData,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            // 2. Dual Reading & Audio Cards (15-Line Hafezi left + Quran Recitation Audio right)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HafeziMushafBannerCard(
                        onOpenMusHaf = { onOpenHafeziPdf(null) },
                        modifier = Modifier.weight(1f)
                    )
                    QuranAudioBannerCard(
                        onOpenAudioLibrary = { onOpenAudioLibrary(0) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. Tab Selector
            item {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 12.dp,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 6.dp)
                ) {
                    tabTitles.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            modifier = Modifier.testTag("quran_tab_$index"),
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
            }

            // Tab Content
            when (selectedTab) {
                0 -> {
                    // Search bar for Surahs
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("quran_search_field"),
                            placeholder = { Text("সূরার নাম বা নম্বর দিয়ে খুঁজুন...") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Clear"
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    if (filteredSurahs.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "কোনো সূরা খুঁজে পাওয়া যায়নি",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(filteredSurahs, key = { it.number }) { surah ->
                            SurahListItem(
                                surah = surah,
                                arabicFontStyleId = arabicFontStyleId,
                                onPlayAudio = { onPlaySurahAudio(surah) },
                                onClick = { onOpenSurah(surah.number, 1) }
                            )
                        }
                    }
                }

                1 -> {
                    // 30 Juz List
                    items(juzMeta, key = { it.juzNumber }) { juz ->
                        JuzListItem(
                            juz = juz,
                            arabicFontStyleId = arabicFontStyleId,
                            onClick = { onOpenSurah(juz.startSurah, juz.startAyah) }
                        )
                    }
                }

                2 -> {
                    // Bookmarks List
                    if (bookmarks.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.Bookmark,
                                title = "কোনো বুকমার্ক সংরক্ষিত নেই",
                                description = "কুরআন পাঠের সময় আয়াতের পাশে বুকমার্ক আইকনে ট্যাপ করে বুকমার্ক যোগ করুন।"
                            )
                        }
                    } else {
                        items(bookmarks, key = { "${it.surahNumber}_${it.ayahNumber}" }) { b ->
                            BookmarkListItem(
                                bookmark = b,
                                onClick = { onOpenSurah(b.surahNumber, b.ayahNumber) },
                                onEditNote = {
                                    editingBookmark = b
                                    editNoteText = b.note
                                },
                                onDelete = { onDeleteBookmark(b.surahNumber, b.ayahNumber) }
                            )
                        }
                    }
                }

                3 -> {
                    // Daily Goal & Khatam Planner + Reading History
                    item {
                        QuranGoalAndKhatamCard(
                            goal = goal,
                            history = history,
                            dailyProgressSummary = dailyProgressSummary,
                            weeklyProgress = weeklyProgress,
                            onEditClick = { showGoalDialog = true }
                        )
                    }

                    if (history.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.History,
                                title = "পড়ার ইতিহাস নেই",
                                description = "আপনি যখন কুরআন তেলাওয়াত করবেন, আপনার পড়ার ইতিহাস এখানে সংরক্ষিত হবে।"
                            )
                        }
                    } else {
                        items(history, key = { it.id }) { h ->
                            HistoryListItem(
                                history = h,
                                onClick = { onOpenSurah(h.surahNumber, h.ayahNumber) }
                            )
                        }
                    }
                }
            }
        }
    }

    // --- Goal & Khatam Planner Dialog ---
    if (showGoalDialog) {
        var tempDailyTarget by remember { mutableStateOf(goal.dailyTargetAyahs.toString()) }
        var tempKhatamDays by remember { mutableStateOf(goal.khatamTargetDays.toString()) }
        var tempStartDate by remember {
            mutableStateOf(goal.khatamStartDate.ifBlank { BengaliFormat.todayDateKey() })
        }

        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            title = {
                Text(
                    text = "কুরআন পড়ার লক্ষ্য ও খতম পরিকল্পনা",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "দৈনিক পড়ার লক্ষ্য (আয়াতের সংখ্যা):",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = tempDailyTarget,
                        onValueChange = { tempDailyTarget = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("১০") }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "কুরআন খতম পরিকল্পনা (দিনের সংখ্যা):",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = tempKhatamDays,
                        onValueChange = { tempKhatamDays = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("৩০") }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    DeenlipiDatePickerField(
                        label = "খতম শুরুর তারিখ",
                        selectedDateKey = tempStartDate,
                        onDateSelected = { tempStartDate = it },
                        optional = false,
                        fieldTag = "khatam_start_date_picker"
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    val dailyForKhatam = (6236.0 / (tempKhatamDays.toIntOrNull() ?: 30)).toInt().coerceAtLeast(1)
                    Text(
                        text = "💡 খতম সম্পন্ন করতে দৈনিক প্রায় ${BengaliFormat.number(dailyForKhatam)}টি আয়াত পড়তে হবে।",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val daily = tempDailyTarget.toIntOrNull()?.coerceIn(1, 1000) ?: 10
                        val days = tempKhatamDays.toIntOrNull()?.coerceIn(1, 1000) ?: 30
                        val startDate = tempStartDate.ifBlank { BengaliFormat.todayDateKey() }
                        onUpdateGoal(daily, days, startDate)
                        showGoalDialog = false
                    }
                ) {
                    Text("সংরক্ষণ করুন", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }

    // --- Edit Bookmark Note Dialog ---
    editingBookmark?.let { b ->
        AlertDialog(
            onDismissRequest = { editingBookmark = null },
            title = {
                Text(
                    text = "নোট সম্পাদনা",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${b.surahNameBn} — আয়াত ${BengaliFormat.number(b.ayahNumber)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = editNoteText,
                        onValueChange = { editNoteText = it },
                        label = { Text("নোট") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateBookmarkNote(b.surahNumber, b.ayahNumber, editNoteText.trim())
                        editingBookmark = null
                    }
                ) {
                    Text("সংরক্ষণ করুন", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingBookmark = null }) {
                    Text("বাতিল")
                }
            }
        )
    }
}

@Composable
private fun HafeziMushafBannerCard(
    onOpenMusHaf: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lastPdfPage = remember { com.iqra.deenlipi.services.HafeziPdfRendererService.getLastReadPage(context) }
    val mushafPage = com.iqra.deenlipi.services.HafeziPageMapping.pdfPageToMushafPage(lastPdfPage)
    Card(
        modifier = modifier
            .clickable { onOpenMusHaf() }
            .testTag("hafezi_mushaf_banner_card"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Surface(
                    onClick = onOpenMusHaf,
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("open_hafezi_mushaf_btn")
                ) {
                    Text(
                        text = "খুলুন",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "১৫-লাইন হাফেজী",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (mushafPage != null) "পৃষ্ঠা ${BengaliFormat.number(mushafPage)}" else "অফলাইন মুসহাফ",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun QuranAudioBannerCard(
    onOpenAudioLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable { onOpenAudioLibrary() }
            .testTag("quran_audio_banner_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Headphones,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Surface(
                    onClick = onOpenAudioLibrary,
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.testTag("quran_audio_library_button")
                ) {
                    Text(
                        text = "শুনুন",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "তিলাওয়াত অডিও",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "১১৪ সূরার তিলাওয়াত",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ContinueReadingCard(
    lastRead: QuranLastReadEntity?,
    onContinue: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onContinue() },
        colors = CardDefaults.cardColors(containerColor = DeepEmerald),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (lastRead != null) "সর্বশেষ পাঠ" else "তিলাওয়াত শুরু করুন",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftGold,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = lastRead?.let { "${it.surahNameBn} · ${it.surahNameAr}" } ?: "সূরা আল-ফাতিহা",
                    style = MaterialTheme.typography.titleMedium,
                    color = OffWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = lastRead?.let { "আয়াত ${BengaliFormat.number(it.ayahNumber)}" } ?: "প্রথম আয়াত থেকে পড়ুন",
                    style = MaterialTheme.typography.bodySmall,
                    color = OffWhite.copy(alpha = 0.8f)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Surface(
                color = SoftGold,
                shape = CircleShape,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "পড়া চালিয়ে যান",
                        tint = DeepEmerald,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuranGoalAndKhatamCard(
    goal: QuranGoalEntity,
    history: List<QuranHistoryEntity>,
    dailyProgressSummary: QuranDailyProgressSummary? = null,
    weeklyProgress: List<QuranWeeklyDayProgress> = emptyList(),
    onEditClick: () -> Unit
) {
    val today = BengaliFormat.todayDateKey()
    val safeTarget = goal.dailyTargetAyahs.coerceAtLeast(1)
    val todayReadCount = dailyProgressSummary?.completedAyahs ?: history
        .filter { BengaliFormat.todayDateKey(it.readAt) == today }
        .distinctBy { it.surahNumber to it.ayahNumber }
        .count()
    val remainingAyahs = dailyProgressSummary?.remainingAyahs
        ?: (safeTarget - todayReadCount).coerceAtLeast(0)
    val dailyProgress = dailyProgressSummary?.progressFraction
        ?: (todayReadCount.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "দৈনিক লক্ষ্য ও খতম পরিকল্পনা",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(onClick = onEditClick, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "সম্পাদনা",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Daily Progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "আজকের পঠিত: ${BengaliFormat.number(todayReadCount)} / ${BengaliFormat.number(safeTarget)} আয়াত",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${BengaliFormat.number((dailyProgress * 100).toInt())}%",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = if (dailyProgress >= 1f) PrimaryGreen else MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { dailyProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = if (dailyProgress >= 1f) PrimaryGreen else SoftGold,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (remainingAyahs == 0) {
                    "মাশাআল্লাহ! আজকের পঠন লক্ষ্য পূর্ণ হয়েছে (পঠন ও মুখস্থ অগ্রগতি পৃথক)"
                } else {
                    "বাকি: ${BengaliFormat.number(remainingAyahs)} আয়াত · একই আয়াত পুনরায় পড়লে দ্বিগুণ গণনা হয় না"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (remainingAyahs == 0) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (weeklyProgress.isNotEmpty()) {
                val maxDayCount = (weeklyProgress.maxOfOrNull { it.ayahsReadCount } ?: 1).coerceAtLeast(1)
                val weeklyTotal = weeklyProgress.sumOf { it.ayahsReadCount }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "সাপ্তাহিক তিলাওয়াত অগ্রগতি",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "৭ দিনে ${BengaliFormat.number(weeklyTotal)} আয়াত",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    weeklyProgress.forEach { day ->
                        val ratio = if (day.ayahsReadCount > 0) {
                            (day.ayahsReadCount.toFloat() / maxDayCount.toFloat()).coerceIn(0.18f, 1f)
                        } else {
                            0.12f
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(14.dp)
                                    .height((28 * ratio).dp)
                                    .background(
                                        color = if (day.ayahsReadCount > 0) PrimaryGreen else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = day.dayShortBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Khatam Target note
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "খতম লক্ষ্য: ${BengaliFormat.number(goal.khatamTargetDays)} দিন",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val dailyNeeded = (6236.0 / goal.khatamTargetDays).toInt().coerceAtLeast(1)
                Text(
                    text = "প্রয়োজনীয় গতি: দিনে ~${BengaliFormat.number(dailyNeeded)} আয়াত",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuranAudioEntryCard(
    onOpenQuranRecitation: () -> Unit,
    onOpenNasheedCollection: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Headphones,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "তিলাওয়াত ও ইসলামিক অডিও",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "মুরাত্তাল সূরা ও ওপেন-লাইসেন্সড নাশিদ শুনুন",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .testTag("quran_home_open_recitation_btn")
                        .clickable { onOpenQuranRecitation() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "কুরআন তিলাওয়াত",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahListItem(
    surah: SurahMeta,
    arabicFontStyleId: String = QuranArabicScriptStyle.INDOPAK.id,
    onPlayAudio: () -> Unit = {},
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Surah Number Diamond/Badge
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f)),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = BengaliFormat.number(surah.number),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = surah.nameBn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (com.iqra.deenlipi.services.QuranService.isSajdahSurah(surah.number)) {
                            Surface(
                                color = SoftGold.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(0.6.dp, SoftGold.copy(alpha = 0.55f)),
                                modifier = Modifier.testTag("surah_sajdah_badge_${surah.number}")
                            ) {
                                Text(
                                    text = "۩ সিজদাহ",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = androidx.compose.ui.graphics.Color(0xFF8A6510),
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${surah.revelationTypeBn} · ${surah.meaningBn} · ${BengaliFormat.number(surah.totalAyahs)} আয়াত",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.widthIn(max = 116.dp)
                ) {
                    Text(
                        text = com.iqra.deenlipi.services.QuranService.formatArabicForHafeziDisplay(surah.nameAr, arabicFontStyleId),
                        style = arabicTextStyle(
                            fontSize = 16.sp,
                            styleId = arabicFontStyleId,
                            lineHeightMultiplier = 1.85f
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "পৃষ্ঠা ${BengaliFormat.number(surah.startPage)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                IconButton(
                    onClick = onPlayAudio,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("play_surah_audio_${surah.number}")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "তিলাওয়াত শুনুন",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun JuzListItem(
    juz: JuzMeta,
    arabicFontStyleId: String = QuranArabicScriptStyle.INDOPAK.id,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f)),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = BengaliFormat.number(juz.juzNumber),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "পারা ${BengaliFormat.number(juz.juzNumber)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${juz.startSurNameBnSafe(juz.startSurahNameBn)} ${BengaliFormat.number(juz.startAyah)} - ${juz.endSurahNameBn} ${BengaliFormat.number(juz.endAyah)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = com.iqra.deenlipi.services.QuranService.formatArabicForHafeziDisplay(juz.nameAr, arabicFontStyleId),
                style = arabicTextStyle(
                    fontSize = 18.sp,
                    styleId = arabicFontStyleId,
                    lineHeightMultiplier = 1.9f
                ),
                fontWeight = if (arabicFontStyleId == QuranArabicScriptStyle.UTHMANI.id) FontWeight.Normal else FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .widthIn(max = 120.dp)
            )
        }
    }
}

private fun JuzMeta.startSurNameBnSafe(name: String): String = name

@Composable
private fun BookmarkListItem(
    bookmark: QuranBookmarkEntity,
    onClick: () -> Unit,
    onEditNote: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = SoftGold.copy(alpha = 0.2f),
                    shape = CircleShape,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = SoftGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "${bookmark.surahNameBn} — আয়াত ${BengaliFormat.number(bookmark.ayahNumber)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (bookmark.note.isNotBlank()) {
                        Text(
                            text = "নোট: ${bookmark.note}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = BengaliFormat.formatReadableDateBn(BengaliFormat.todayDateKey(bookmark.createdAt)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEditNote, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "নোট লিখুন",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "মুছে ফেলুন",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryListItem(
    history: QuranHistoryEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "${history.surahNameBn} — আয়াত ${BengaliFormat.number(history.ayahNumber)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = BengaliFormat.formatReadableDateBn(BengaliFormat.todayDateKey(history.readAt)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun EmptyStateCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = CircleShape,
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
