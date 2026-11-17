package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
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
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.config.AppConfig
import com.example.config.BengaliFormat
import com.example.data.AppSettingsEntity
import com.example.data.DhikrEntity
import com.example.data.HabitEntity
import com.example.data.QuranBookmarkEntity
import com.example.data.QuranDailyAyahProgressEntity
import com.example.data.QuranGoalEntity
import com.example.data.QuranHistoryEntity
import com.example.data.QuranLastReadEntity
import com.example.data.SavingsGoalEntity
import com.example.services.QuranDailyProgressSummary
import com.example.services.QuranProgressService
import com.example.services.QuranWeeklyDayProgress
import com.example.services.SurahMeta
import com.example.services.TasbihCompletionCueHelper
import com.example.ui.theme.arabicTextStyle
import com.example.state.DinlipiUiState
import com.example.ui.components.DinlipiDatePickerField
import com.example.ui.dialogs.ShareCardDialog
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkText
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.LightGreen
import com.example.ui.theme.LightGreenBorder
import com.example.ui.theme.MutedText
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SupportAmber

@Composable
fun AmalScreen(
    state: DinlipiUiState,
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    onRecordPrayer: (date: String, prayerKey: String, status: String, isJamaat: Boolean, note: String) -> Unit,
    onClearPrayerRecord: (date: String, prayerKey: String) -> Unit,
    onToggleSunnah: (date: String, sunnahKey: String, completed: Boolean) -> Unit,
    onToggleAfterPrayerAmal: (date: String, prayerKey: String, amalId: String, completed: Boolean) -> Unit = { _, _, _, _ -> },
    onUpdateSettings: ((AppSettingsEntity) -> AppSettingsEntity) -> Unit,
    onShowToast: (String) -> Unit,
    onSaveHabit: (id: String?, title: String, dailyTarget: Int) -> Unit,
    onDeleteHabit: (String) -> Unit,
    onAdjustHabitCount: (HabitEntity, Int) -> Unit,
    onSelectDistrict: (String) -> Unit,
    onIncrementTasbih: () -> Unit,
    onResetTasbih: () -> Unit,
    onUpdateTasbihConfig: (phrase: String, target: Int, vibrate: Boolean) -> Unit,
    onSaveSavingsGoal: (id: String?, title: String, targetAmount: Double, deadline: String) -> Unit,
    onAddSavingsDeposit: (goalId: String, amount: Double, note: String) -> Unit,
    onMarkSavingsGoalDonated: (SavingsGoalEntity) -> Unit,
    onDeleteSavingsGoal: (String) -> Unit,
    quranBookmarks: List<QuranBookmarkEntity> = emptyList(),
    quranHistory: List<QuranHistoryEntity> = emptyList(),
    quranLastRead: QuranLastReadEntity? = null,
    quranGoal: QuranGoalEntity = QuranGoalEntity(),
    onToggleQuranBookmark: (surahNumber: Int, ayahNumber: Int, surahNameBn: String, note: String) -> Unit = { _, _, _, _ -> },
    onUpdateQuranBookmarkNote: (surahNumber: Int, ayahNumber: Int, note: String) -> Unit = { _, _, _ -> },
    onDeleteQuranBookmark: (surahNumber: Int, ayahNumber: Int) -> Unit = { _, _ -> },
    onRecordQuranRead: (surahNumber: Int, ayahNumber: Int, surahNameBn: String, surahNameAr: String) -> Unit = { _, _, _, _ -> },
    onUpdateQuranGoal: (dailyTargetAyahs: Int, khatamTargetDays: Int, khatamStartDate: String) -> Unit = { _, _, _ -> },
    onUpdateQuranDisplaySettings: (arabicFontSize: Float, bengaliFontSize: Float, showTranslation: Boolean) -> Unit = { _, _, _ -> },
    onGoToMorningEveningAdhkar: (String) -> Unit = {},
    onGoToTasbih: () -> Unit = {},
    onOpenDuaLibrary: () -> Unit = {},
    onOpenJannahGarden: () -> Unit = {},
    onOpenIslamicAcademy: () -> Unit = {},
    onOpenShareCards: () -> Unit = {},
    onOpenRamadanMode: () -> Unit = {},
    onOpenAudioLibrary: (Int) -> Unit = {},
    onPlaySurahAudio: (SurahMeta) -> Unit = {},
    onPauseBackgroundAudio: () -> Unit = {},
    isGlobalAudioPlaying: Boolean = false,
    onSelectArabicFontStyle: (String) -> Unit = {},
    onIncrementActiveDhikr: (DhikrEntity) -> Unit = {},
    onResetActiveDhikr: (DhikrEntity) -> Unit = {},
    onSelectActiveDhikr: (String) -> Unit = {},
    onOpenHafeziPdf: ((Int?) -> Unit)? = null,
    quranDailyProgressEntries: List<QuranDailyAyahProgressEntity> = emptyList(),
    quranDailyProgressSummary: QuranDailyProgressSummary? = null,
    quranWeeklyProgress: List<QuranWeeklyDayProgress> = emptyList()
) {
    val subTabs = listOf("নামাজ", "কুরআন", "অভ্যাস", "ইসলামিক কর্নার", "সদকা সঞ্চয়")

    var activeReaderSurahNumber by remember { mutableStateOf<Int?>(null) }
    var activeReaderAyahNumber by remember { mutableStateOf(1) }
    var showShareCardDialog by remember { mutableStateOf(false) }
    var isHafeziPdfMode by rememberSaveable { mutableStateOf(false) }
    var hafeziPdfTargetPage by rememberSaveable { mutableStateOf<Int?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        if (!isHafeziPdfMode && activeReaderSurahNumber == null) {
            ScrollableTabRow(
                selectedTabIndex = selectedSubTab.coerceIn(0, 4),
                edgePadding = 12.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                subTabs.forEachIndexed { index, label ->
                    Tab(
                        selected = selectedSubTab == index,
                        onClick = {
                            if (index != 1) {
                                activeReaderSurahNumber = null
                                isHafeziPdfMode = false
                            }
                            onSelectSubTab(index)
                        },
                        modifier = Modifier.testTag("amal_subtab_$index"),
                        text = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (selectedSubTab == index) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }
        }

        when (selectedSubTab) {
            0 -> PrayerTrackerScreen(
                state = state,
                onRecordPrayer = onRecordPrayer,
                onClearPrayerRecord = onClearPrayerRecord,
                onToggleSunnah = onToggleSunnah,
                onToggleAfterPrayerAmal = onToggleAfterPrayerAmal,
                onSelectDistrict = onSelectDistrict,
                onUpdateSettings = onUpdateSettings,
                onShowToast = onShowToast
            )
            1 -> {
                if (activeReaderSurahNumber != null) {
                    val todaySurahReadSet = remember(quranDailyProgressEntries, activeReaderSurahNumber) {
                        QuranProgressService.todayReadAyahsForSurah(
                            entries = quranDailyProgressEntries,
                            surahNumber = activeReaderSurahNumber!!
                        )
                    }
                    QuranReaderScreen(
                        surahNumber = activeReaderSurahNumber!!,
                        initialAyahNumber = activeReaderAyahNumber,
                        bookmarks = quranBookmarks,
                        goal = quranGoal,
                        onBack = { activeReaderSurahNumber = null },
                        onNavigateSurah = { newSurah, newAyah ->
                            activeReaderSurahNumber = newSurah
                            activeReaderAyahNumber = newAyah
                        },
                        onToggleBookmark = onToggleQuranBookmark,
                        onRecordRead = onRecordQuranRead,
                        onUpdateDisplaySettings = onUpdateQuranDisplaySettings,
                        todayReadAyahNumbers = todaySurahReadSet,
                        arabicFontStyleId = state.settings.quranArabicFontStyle,
                        onSelectArabicFontStyle = onSelectArabicFontStyle,
                        onPauseBackgroundAudio = onPauseBackgroundAudio,
                        onOpenFullAudioLibrary = { onOpenAudioLibrary(0) },
                        isGlobalAudioPlaying = isGlobalAudioPlaying,
                        onOpenHafeziPdf = { page ->
                            if (onOpenHafeziPdf != null) {
                                onOpenHafeziPdf(page)
                            } else {
                                activeReaderSurahNumber = null
                                hafeziPdfTargetPage = page
                                isHafeziPdfMode = true
                            }
                        }
                    )
                } else if (isHafeziPdfMode) {
                    HafeziPdfReaderScreen(
                        initialPage = hafeziPdfTargetPage,
                        onBack = {
                            isHafeziPdfMode = false
                            hafeziPdfTargetPage = null
                        },
                        onSwitchToDigitalReader = { targetSurah ->
                            isHafeziPdfMode = false
                            hafeziPdfTargetPage = null
                            activeReaderSurahNumber = targetSurah
                            activeReaderAyahNumber = 1
                        }
                    )
                } else {
                    QuranHomeScreen(
                        lastRead = quranLastRead,
                        bookmarks = quranBookmarks,
                        history = quranHistory,
                        goal = quranGoal,
                        onOpenSurah = { s, a ->
                            activeReaderSurahNumber = s
                            activeReaderAyahNumber = a
                        },
                        onDeleteBookmark = onDeleteQuranBookmark,
                        onUpdateBookmarkNote = onUpdateQuranBookmarkNote,
                        onUpdateGoal = onUpdateQuranGoal,
                        dailyProgressSummary = quranDailyProgressSummary,
                        weeklyProgress = quranWeeklyProgress,
                        onOpenAudioLibrary = onOpenAudioLibrary,
                        onPlaySurahAudio = onPlaySurahAudio,
                        arabicFontStyleId = state.settings.quranArabicFontStyle,
                        onOpenHafeziPdf = { page ->
                            if (onOpenHafeziPdf != null) {
                                onOpenHafeziPdf(page)
                            } else {
                                hafeziPdfTargetPage = page
                                isHafeziPdfMode = true
                            }
                        }
                    )
                }
            }
            2 -> HabitTrackerSubScreen(
                state = state,
                onSaveHabit = onSaveHabit,
                onDeleteHabit = onDeleteHabit,
                onAdjustHabitCount = onAdjustHabitCount
            )
            3 -> IslamicCornerSubScreen(
                state = state,
                onSelectDistrict = onSelectDistrict,
                onIncrementTasbih = onIncrementTasbih,
                onResetTasbih = onResetTasbih,
                onUpdateTasbihConfig = onUpdateTasbihConfig,
                onOpenPrayerTracker = { onSelectSubTab(0) },
                onOpenQuran = { onSelectSubTab(1) },
                onGoToMorningEveningAdhkar = onGoToMorningEveningAdhkar,
                onGoToTasbih = onGoToTasbih,
                onOpenDuaLibrary = onOpenDuaLibrary,
                onOpenJannahGarden = onOpenJannahGarden,
                onOpenIslamicAcademy = onOpenIslamicAcademy,
                onOpenShareCards = { showShareCardDialog = true },
                onOpenRamadanMode = onOpenRamadanMode,
                onOpenAudioLibrary = onOpenAudioLibrary,
                onIncrementActiveDhikr = onIncrementActiveDhikr,
                onResetActiveDhikr = onResetActiveDhikr,
                onSelectActiveDhikr = onSelectActiveDhikr,
                onToggleTasbihSound = { enabled ->
                    onUpdateSettings { it.copy(tasbihCompletionSoundEnabled = enabled) }
                },
                onToggleTasbihVibration = { vib ->
                    onUpdateSettings { it.copy(tasbihVibration = vib) }
                }
            )
            else -> SadaqahSavingsSubScreen(
                state = state,
                onSaveSavingsGoal = onSaveSavingsGoal,
                onAddSavingsDeposit = onAddSavingsDeposit,
                onMarkSavingsGoalDonated = onMarkSavingsGoalDonated,
                onDeleteSavingsGoal = onDeleteSavingsGoal
            )
        }
    }

    if (showShareCardDialog) {
        ShareCardDialog(
            onDismiss = { showShareCardDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HabitTrackerSubScreen(
    state: DinlipiUiState,
    onSaveHabit: (id: String?, title: String, dailyTarget: Int) -> Unit,
    onDeleteHabit: (String) -> Unit,
    onAdjustHabitCount: (HabitEntity, Int) -> Unit
) {
    var showForm by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<HabitEntity?>(null) }

    val last7Dates = remember(state.todayDate) { BengaliFormat.lastNDates(7) }
    val last30Dates = remember(state.todayDate) { BengaliFormat.lastNDates(30).toSet() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "আমল ও অভ্যাস ট্র্যাকার",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "একটি ছোট অভ্যাস দিয়ে শুরু করুন। কোনো দিন বাদ গেলে হতাশ না হয়ে পরদিন আবার শুরু করুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            editingHabit = null
                            showForm = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("add_habit_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("অভ্যাস")
                    }
                }
            }
        }

        items(state.habits, key = { it.id }) { habit ->
            val logsForHabit = state.habitLogs.filter { it.habitId == habit.id }.associateBy { it.date }
            val todayCount = logsForHabit[state.todayDate]?.count ?: 0
            val isDoneToday = todayCount >= habit.dailyTarget
            val completed30Days = logsForHabit.values.count {
                it.date in last30Dates && it.count >= habit.dailyTarget
            }

            // Compute individual habit forgiving streak
            var habitStreak = 0
            val all30List = BengaliFormat.lastNDates(30)
            val startIdx = if (isDoneToday) all30List.lastIndex else all30List.lastIndex - 1
            for (i in startIdx downTo 0) {
                val d = all30List[i]
                if ((logsForHabit[d]?.count ?: 0) >= habit.dailyTarget) {
                    habitStreak++
                } else {
                    break
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = if (isDoneToday) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = habit.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isDoneToday) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "সম্পন্ন",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = "৩০ দিনে সম্পন্ন: ${BengaliFormat.number(completed30Days)} দিন · চলমান ধারা: ${BengaliFormat.number(habitStreak)} দিন",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!habit.sourceDuaId.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "মাসনূন দোয়া সংযুক্ত",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        IconButton(onClick = {
                            editingHabit = habit
                            showForm = true
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "সম্পাদনা", tint = MaterialTheme.colorScheme.primary)
                        }
                        if (state.habits.size > 1) {
                            IconButton(onClick = { onDeleteHabit(habit.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "মুছে ফেলুন", tint = SupportAmber)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // +/- Counter Controls & 7-Day Dots (responsive FlowRow wraps cleanly on narrow screens)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // 7-day dot strip
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            last7Dates.forEach { dKey ->
                                val dayDone = (logsForHabit[dKey]?.count ?: 0) >= habit.dailyTarget
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(if (dayDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = BengaliFormat.shortDayLabelBn(dKey),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (dayDone) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // +/- Counter
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clickable { onAdjustHabitCount(habit, -1) }
                                    .testTag("habit_minus_${habit.id}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Remove, contentDescription = "কমান", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }

                            Text(
                                text = "${BengaliFormat.number(todayCount)}/${BengaliFormat.number(habit.dailyTarget)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isDoneToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )

                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clickable { onAdjustHabitCount(habit, 1) }
                                    .testTag("habit_plus_${habit.id}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Add, contentDescription = "বাড়ান", tint = MaterialTheme.colorScheme.onPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        var title by remember(editingHabit) { mutableStateOf(editingHabit?.title ?: "") }
        var targetStr by remember(editingHabit) { mutableStateOf((editingHabit?.dailyTarget ?: 1).toString()) }
        var errorMsg by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (editingHabit == null) "নতুন অভ্যাস যোগ করুন" else "অভ্যাস সম্পাদনা") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; errorMsg = null },
                        label = { Text("অভ্যাসের নাম * (যেমন: ৫ ওয়াক্ত নামাজ)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("habit_title_input")
                    )
                    OutlinedTextField(
                        value = targetStr,
                        onValueChange = { targetStr = it; errorMsg = null },
                        label = { Text("দৈনিক লক্ষ্য সংখ্যা * (যেমন: ১ বা ৫)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorMsg != null) {
                        Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = targetStr.trim().toIntOrNull() ?: 0
                        when {
                            title.trim().isEmpty() -> errorMsg = "অভ্যাসের নাম লিখুন"
                            target < 1 -> errorMsg = "লক্ষ্য সংখ্যা অন্তত ১ হতে হবে"
                            else -> {
                                onSaveHabit(editingHabit?.id, title.trim(), target)
                                showForm = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("সংরক্ষণ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForm = false }) { Text("বাতিল") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IslamicCornerSubScreen(
    state: DinlipiUiState,
    onSelectDistrict: (String) -> Unit,
    onIncrementTasbih: () -> Unit,
    onResetTasbih: () -> Unit,
    onUpdateTasbihConfig: (phrase: String, target: Int, vibrate: Boolean) -> Unit,
    onOpenPrayerTracker: () -> Unit = {},
    onOpenQuran: () -> Unit = {},
    onGoToMorningEveningAdhkar: (String) -> Unit = {},
    onGoToTasbih: () -> Unit = {},
    onOpenDuaLibrary: () -> Unit = {},
    onOpenJannahGarden: () -> Unit = {},
    onOpenIslamicAcademy: () -> Unit = {},
    onOpenShareCards: () -> Unit = {},
    onOpenRamadanMode: () -> Unit = {},
    onOpenAudioLibrary: (Int) -> Unit = {},
    onIncrementActiveDhikr: (DhikrEntity) -> Unit = {},
    onResetActiveDhikr: (DhikrEntity) -> Unit = {},
    onSelectActiveDhikr: (String) -> Unit = {},
    onToggleTasbihSound: (Boolean) -> Unit = {},
    onToggleTasbihVibration: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    var showDistrictPicker by remember { mutableStateOf(false) }

    val tasbihPhrases = listOf(
        "সুবহানাল্লাহ",
        "আলহামদুলিল্লাহ",
        "আল্লাহু আকবার",
        "আস্তাগফিরুল্লাহ",
        "লা ইলাহা ইল্লাল্লাহ"
    )
    val tasbihTargets = listOf(33, 99, 100)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("islamic_corner_lazy_list"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 0. Quick Hub: Morning & Evening Adhkar and Smart Tasbih 2.0
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "আমল ও জিকির হাব",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onGoToMorningEveningAdhkar("MORNING") }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "সকাল-সন্ধ্যার জিকির",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "সহীহ দোয়া ও আমল",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Surface(
                            color = DeepEmerald,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onGoToTasbih() }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "স্মার্ট তাসবীহ ২.০",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftGold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "মাল্টি-জিকির ও ইতিহাস",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OffWhite.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 1. Islamic Tools & Learning Hub
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ইসলামিক জ্ঞান ও মিডিয়া",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Direct Audio Library Entry Tile in Islamic Corner
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("islamic_corner_audio_shortcut")
                            .clickable { onOpenAudioLibrary(0) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Headphones,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "কুরআন তিলাওয়াত ও ইসলামিক অডিও",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "১১৪ সূরা তিলাওয়াত, ওপেন-লাইসেন্সড নাশিদ ও আযান",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "খুলুন",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val plantedJannah = state.jannahPlants.count { it.isPlanted }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenJannahGarden() }
                            .testTag("amal_jannah_garden_entry")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Default.Park,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "জান্নাতের বাগান (প্রতীকী জিকির)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = if (plantedJannah > 0) "প্রামাণ্য জিকির ও রোপিত বৃক্ষ: ${BengaliFormat.number(plantedJannah)} টি" else "সহীহ হাদিসের আলোকে নির্ধারিত জিকির পাঠ করুন",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "জান্নাতের বাগান খুলুন",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenIslamicAcademy() }
                            .testTag("amal_academy_entry")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = SoftGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "ইসলামিক একাডেমি (কুইজ ও পাঠ)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "ঈমান, নামাজ ও কুরআন শিক্ষার ইন্টারেক্টিভ কোর্স",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "ইসলামিক একাডেমি খুলুন",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenShareCards() }
                            .testTag("amal_share_card_entry")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "ইসলামিক ও ঈদ কার্ড তৈরি করুন",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "কুরআন, হাদিস, দুআ ও ঈদের শুভেচ্ছা কার্ড সামাজিক মাধ্যমে শেয়ার",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "শেয়ার কার্ড তৈরি করুন",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 1. Unified Interactive Tasbih Counter (Synced with Smart Tasbih 2.0 DhikrEntity)
        item {
            val activeDhikr = state.dhikrs.firstOrNull { it.id == state.activeDhikrId }
                ?: state.dhikrs.firstOrNull()
            val currentCount = activeDhikr?.currentCount ?: state.settings.tasbihCount
            val currentTarget = activeDhikr?.targetCount ?: state.settings.tasbihTarget
            val activeArabic = activeDhikr?.arabicText.orEmpty()

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = DeepEmerald),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tasbih_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "স্মার্ট তাসবিহ কাউন্টার",
                            style = MaterialTheme.typography.titleLarge,
                            color = SoftGold,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = {
                                if (activeDhikr != null) onResetActiveDhikr(activeDhikr)
                                else onResetTasbih()
                            },
                            modifier = Modifier.testTag("tasbih_reset_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "রিসেট করুন", tint = SoftGold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Unified Zikr chips backed by DhikrEntity
                    if (state.dhikrs.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            state.dhikrs.take(6).forEach { dhikr ->
                                val selected = dhikr.id == activeDhikr?.id
                                Surface(
                                    color = if (selected) SoftGold else OffWhite.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.clickable { onSelectActiveDhikr(dhikr.id) }
                                ) {
                                    Text(
                                        text = dhikr.nameBn,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) DeepEmerald else OffWhite,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            tasbihPhrases.forEach { phrase ->
                                val selected = state.settings.tasbihPhrase == phrase
                                Surface(
                                    color = if (selected) SoftGold else OffWhite.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.clickable {
                                        onUpdateTasbihConfig(
                                            phrase,
                                            state.settings.tasbihTarget,
                                            state.settings.tasbihVibration
                                        )
                                    }
                                ) {
                                    Text(
                                        text = phrase,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) DeepEmerald else OffWhite,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (activeArabic.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = activeArabic,
                            style = arabicTextStyle(
                                fontSize = 23.sp,
                                styleId = state.settings.quranArabicFontStyle,
                                lineHeightMultiplier = 1.95f
                            ),
                            color = OffWhite,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Big Tap Circle (Synced live with Full-Screen DigitalTasbihScreen)
                    Surface(
                        shape = CircleShape,
                        color = PrimaryGreen,
                        border = BorderStroke(4.dp, SoftGold),
                        modifier = Modifier
                            .size(160.dp)
                            .clip(CircleShape)
                            .clickable {
                                val nextCount = currentCount + 1
                                if (state.settings.tasbihVibration) {
                                    triggerGentleHaptic(context)
                                }
                                if (TasbihCompletionCueHelper.shouldPlayCompletionCue(
                                        previousCount = currentCount,
                                        newCount = nextCount,
                                        targetCount = currentTarget,
                                        soundEnabled = state.settings.tasbihCompletionSoundEnabled
                                    )
                                ) {
                                    TasbihCompletionCueHelper.playGentleCompletionTone()
                                }
                                if (activeDhikr != null) {
                                    onIncrementActiveDhikr(activeDhikr)
                                } else {
                                    onIncrementTasbih()
                                }
                            }
                            .testTag("tasbih_tap_button")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = BengaliFormat.number(currentCount),
                                style = MaterialTheme.typography.headlineLarge,
                                color = OffWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (currentTarget > 0) "লক্ষ্য: ${BengaliFormat.number(currentTarget)}" else "সীমাহীন",
                                style = MaterialTheme.typography.labelMedium,
                                color = SoftGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "গণনা করতে ট্যাপ করুন",
                                style = MaterialTheme.typography.labelSmall,
                                color = OffWhite.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val tasbihSwitchColors = androidx.compose.material3.SwitchDefaults.colors(
                            checkedThumbColor = DeepEmerald,
                            checkedTrackColor = SoftGold,
                            uncheckedThumbColor = OffWhite,
                            uncheckedTrackColor = OffWhite.copy(alpha = 0.28f),
                            uncheckedBorderColor = OffWhite.copy(alpha = 0.55f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("কম্পন", style = MaterialTheme.typography.labelSmall, color = OffWhite)
                            Spacer(modifier = Modifier.width(6.dp))
                            Switch(
                                checked = state.settings.tasbihVibration,
                                onCheckedChange = { onToggleTasbihVibration(it) },
                                colors = tasbihSwitchColors
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("লক্ষ্য শব্দ", style = MaterialTheme.typography.labelSmall, color = OffWhite)
                            Spacer(modifier = Modifier.width(6.dp))
                            Switch(
                                checked = state.settings.tasbihCompletionSoundEnabled,
                                onCheckedChange = { onToggleTasbihSound(it) },
                                colors = tasbihSwitchColors
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(onClick = onGoToTasbih) {
                        Text(
                            text = "কাস্টম জিকির যোগ করুন / পূর্ণ স্ক্রিন মোড ➔",
                            color = SoftGold,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 2. Prayer Times Card
        item {
            PrayerTimesHomeCard(
                schedule = state.prayerSchedule,
                prayerRecords = state.prayerRecords,
                todayDate = state.todayDate,
                onOpenDistrictPicker = { showDistrictPicker = true },
                onGoToPrayerTracker = onOpenPrayerTracker
            )
        }

        // 3. Quran Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenQuran() },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.4f)),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = "আল-কুরআনুল কারীম",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "১১৪ সূরা • ৩০ পারা • বাংলা অনুবাদ ও অডিও",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenDuaLibrary() }
                    .testTag("islamic_corner_dua_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "দৈনিক মাসনূন দোয়া সংকলন",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${BengaliFormat.number(com.example.services.MasnunDuaService.verifiedDuas.size)}টি যাচাইকৃত দোয়া • অফলাইন ও আমলে যুক্ত করার সুবিধা",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenRamadanMode() }
                    .testTag("islamic_corner_ramadan_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "রমজান বিশেষ মোড",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "সেহরি-ইফতার কাউন্টডাউন, রোজা, তারাবিহ ও খতম ট্র্যাকার",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }

    if (showDistrictPicker) {
        DistrictSelectorDialog(
            currentDistrictId = state.settings.districtId,
            onSelect = {
                onSelectDistrict(it)
                showDistrictPicker = false
            },
            onDismiss = { showDistrictPicker = false }
        )
    }
}

@Composable
private fun SadaqahSavingsSubScreen(
    state: DinlipiUiState,
    onSaveSavingsGoal: (id: String?, title: String, targetAmount: Double, deadline: String) -> Unit,
    onAddSavingsDeposit: (goalId: String, amount: Double, note: String) -> Unit,
    onMarkSavingsGoalDonated: (SavingsGoalEntity) -> Unit,
    onDeleteSavingsGoal: (String) -> Unit
) {
    var showGoalForm by remember { mutableStateOf(false) }
    var depositForGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var confirmDonatedGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "সদকা সঞ্চয় ট্র্যাকার",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = AppConfig.SADAQAH_DISCLAIMER,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { showGoalForm = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .semantics { contentDescription = "নতুন সঞ্চয় লক্ষ্য যোগ করুন" }
                                .testTag("add_savings_goal_button")
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier
                                    .size(20.dp)
                                    .testTag("add_savings_goal_plus_icon")
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("নতুন লক্ষ্য", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        if (state.savingsGoals.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Savings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "কোনো সদকা সঞ্চয় লক্ষ্য নেই",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "প্রতিদিন বা প্রতি সপ্তাহে সামান্য অর্থ আলাদা করে সদকার জন্য জমানোর হিসাব রাখুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(state.savingsGoals, key = { it.id }) { goal ->
                val deposits = state.savingsDeposits.filter { it.savingsGoalId == goal.id }
                val savedSum = deposits.sumOf { it.amount }
                val progress = if (goal.targetAmount <= 0) 0f else (savedSum / goal.targetAmount).toFloat().coerceIn(0f, 1f)

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = goal.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "জমা: ${BengaliFormat.currency(savedSum)} / লক্ষ্য: ${BengaliFormat.currency(goal.targetAmount)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (goal.donated) {
                                Surface(color = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = "দান সম্পন্ন",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            IconButton(onClick = { onDeleteSavingsGoal(goal.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "মুছে ফেলুন", tint = SupportAmber)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )

                        if (!goal.donated) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { depositForGoal = goal },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("জমা")
                                }
                                OutlinedButton(
                                    onClick = { confirmDonatedGoal = goal },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("দান করেছি", color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        if (deposits.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "জমার বিবরণ (${BengaliFormat.number(deposits.size)} টি):",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            deposits.take(5).forEach { dep ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${BengaliFormat.formatReadableDateBn(dep.date)} ${if (dep.note.isNotBlank()) "· ${dep.note}" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = BengaliFormat.currency(dep.amount),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGoalForm) {
        var title by remember { mutableStateOf("") }
        var targetStr by remember { mutableStateOf("") }
        var deadline by remember { mutableStateOf("") }
        var errorMsg by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showGoalForm = false },
            title = { Text("নতুন সদকা সঞ্চয় লক্ষ্য") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; errorMsg = null },
                        label = { Text("লক্ষ্যের নাম * (যেমন: শীতবস্ত্র বিতরণ তহবিল)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = targetStr,
                        onValueChange = { targetStr = it; errorMsg = null },
                        label = { Text("লক্ষ্যমাত্রা (৳) *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    DinlipiDatePickerField(
                        label = "শেষ তারিখ (ঐচ্ছিক)",
                        selectedDateKey = deadline,
                        onDateSelected = { deadline = it },
                        optional = true,
                        placeholder = "ঐচ্ছিক — তারিখ বাছাই করুন",
                        fieldTag = "savings_deadline_picker"
                    )
                    if (errorMsg != null) {
                        Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = targetStr.trim().toDoubleOrNull() ?: 0.0
                        when {
                            title.trim().isEmpty() -> errorMsg = "লক্ষ্যের নাম লিখুন"
                            amount <= 0.0 -> errorMsg = "লক্ষ্যমাত্রা ০-এর বেশি হতে হবে"
                            else -> {
                                onSaveSavingsGoal(null, title.trim(), amount, deadline.trim())
                                showGoalForm = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("সংরক্ষণ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoalForm = false }) { Text("বাতিল") }
            }
        )
    }

    if (depositForGoal != null) {
        val goal = depositForGoal!!
        var amountStr by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var errorMsg by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { depositForGoal = null },
            title = { Text("জমা যোগ করুন: ${goal.title}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it; errorMsg = null },
                        label = { Text("জমার পরিমাণ (৳) *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("নোট (ঐচ্ছিক)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorMsg != null) {
                        Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountStr.trim().toDoubleOrNull() ?: 0.0
                        if (amt <= 0.0) {
                            errorMsg = "জমার পরিমাণ ০-এর বেশি হতে হবে"
                        } else {
                            onAddSavingsDeposit(goal.id, amt, note)
                            depositForGoal = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("জমা করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { depositForGoal = null }) { Text("বাতিল") }
            }
        )
    }

    if (confirmDonatedGoal != null) {
        val goal = confirmDonatedGoal!!
        AlertDialog(
            onDismissRequest = { confirmDonatedGoal = null },
            title = { Text("দান সম্পন্ন নিশ্চিতকরণ") },
            text = {
                Text("আপনি কি নিশ্চিত যে '${goal.title}'-এর জমাকৃত অর্থ সদকা হিসেবে প্রদান করেছেন?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onMarkSavingsGoalDonated(goal)
                        confirmDonatedGoal = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("হ্যাঁ, দান করেছি")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDonatedGoal = null }) { Text("না") }
            }
        )
    }
}

private fun triggerGentleHaptic(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(25L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v?.vibrate(VibrationEffect.createOneShot(25L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v?.vibrate(25L)
            }
        }
    } catch (_: Exception) {
        // Ignore if vibrator unavailable
    }
}
