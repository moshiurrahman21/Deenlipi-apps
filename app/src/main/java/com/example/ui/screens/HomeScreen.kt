package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Brush
import com.example.config.AppConfig
import com.example.config.BengaliFormat
import com.example.data.AppSettingsEntity
import com.example.data.QuranLastReadEntity
import com.example.data.TaskEntity
import com.example.services.AmalAvailabilityService
import com.example.services.AsrJuristicOption
import com.example.services.BalanceScaleStatus
import com.example.services.CompleteDayPrayerTimeline
import com.example.services.DailyPrayerSchedule
import com.example.services.FocusCategory
import com.example.services.FocusTimerEngine
import com.example.services.IslamicCalendarDayInfo
import com.example.services.IslamicCalendarService
import com.example.services.IslamicInspirationShareService
import com.example.services.PrayerTimelineSlot
import com.example.services.PrayerTimesService
import com.example.state.DinlipiUiState
import com.example.ui.dialogs.MonthlyPrayerCalendarDialog
import com.example.ui.dialogs.ShareCardDialog
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DarkText
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.MutedText
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.QuranArabicFontFamily
import com.example.ui.theme.SoftGold
import com.example.ui.theme.arabicTextStyle
import com.example.ui.theme.SupportAmber
import com.example.ui.theme.SupportAmberLight
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

/**
 * Sprint 2.4 Minimalist Home Dashboard:
 * 1. Greeting and Date Header
 * 2. Next Prayer Info Card
 * 3. Compact Daily Progress
 * 4. Quran Continue Reading Card
 * 5. Daily Amal Shortcuts (Morning/Evening Adhkar & Digital Tasbih)
 * 6. Compact Symbolic Balance Scale (Height ~135dp, purely personal reflection)
 * 7. Daily Islamic Inspiration Card (with Share Card generator)
 */
@Composable
fun HomeScreen(
    state: DinlipiUiState,
    quranLastRead: QuranLastReadEntity? = null,
    onBellClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onDismissBannerToday: () -> Unit,
    onNavigateToPendingItem: (Int) -> Unit,
    onSaveDeed: (id: String?, type: String, title: String) -> Unit,
    onDeleteDeed: (id: String) -> Unit,
    onOpenShareCard: () -> Unit,
    onSelectDistrict: (String) -> Unit,
    onToggleTaskDone: (TaskEntity) -> Unit,
    onGoToTasks: () -> Unit,
    onGoToPrayerTracker: () -> Unit = {},
    onGoToQuran: () -> Unit = {},
    onGoToMorningEveningAdhkar: (String) -> Unit = {},
    onGoToTasbih: () -> Unit = {},
    onGoToDuaLibrary: () -> Unit = {},
    onGoToGarden: (String) -> Unit = {},
    onGoToFocus: () -> Unit = {},
    onQuickStartFocus: () -> Unit = {},
    onGoToGamification: () -> Unit = {},
    onGoToRamadanMode: () -> Unit = {},
    onGoToReflection: () -> Unit = {},
    onGoToIslamicAcademy: () -> Unit = {},
    onGoToProphetLifestyle: () -> Unit = {},
    onAdjustHijriOffset: (Int) -> Unit = {},
    onNavigateToPendingDestination: ((Int, Int) -> Unit)? = null
) {
    var showDistrictPicker by remember { mutableStateOf(false) }
    var showInspirationShareDialog by remember { mutableStateOf(false) }
    var showDetailedPrayerDialog by remember { mutableStateOf(false) }
    var showMonthlyCalendarDialog by remember { mutableStateOf(false) }

    val cal = remember { Calendar.getInstance(BengaliFormat.dhakaTimeZone) }
    val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
    val dailyQuote = remember(dayOfYear) { IslamicInspirationShareService.getDailyQuote(dayOfYear) }

    val nowMillis = remember(state.currentTime24, state.todayDate) { System.currentTimeMillis() }
    val todayTimeline = remember(state.todayDate, state.currentTime24, state.settings) {
        IslamicCalendarService.computeCompleteDayTimeline(
            targetDayMillis = nowMillis,
            settings = state.settings,
            nowMillis = nowMillis
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("home_lazy_list"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // --- 1. Minimalist Greeting Header ---
        item {
            Spacer(modifier = Modifier.height(4.dp))
            HomeHeaderBar(
                userName = state.settings.userName,
                todayReadableBn = state.todayReadableBn,
                hijriDateBn = todayTimeline.calendarDay.hijri.formattedBn,
                districtNameBn = state.prayerSchedule.locationLabelBn,
                onDistrictClick = { showDistrictPicker = true },
                onBellClick = onBellClick,
                onSettingsClick = onSettingsClick
            )
        }

        // --- 1B. Compact Islamic Date Card (Hijri + Bangla + English + Weekday -> Opens Monthly Calendar) ---
        item {
            HomeIslamicDateCard(
                dayInfo = todayTimeline.calendarDay,
                onOpenCalendar = { showMonthlyCalendarDialog = true }
            )
        }

        // Optional Reminder Banner (if top pending exists and not dismissed today)
        val pendingItem = state.topPendingItem
        val bannerDismissedToday = state.settings.dismissedBannerDate == state.todayDate
        if (pendingItem != null && !bannerDismissedToday) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_reminder_banner"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    border = BorderStroke(1.dp, SupportAmber.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = SupportAmber,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = pendingItem.subtitleBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OffWhite,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = onDismissBannerToday,
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("dismiss_banner_button")
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "আজকের জন্য বন্ধ করুন",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = pendingItem.titleBn,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = pendingItem.motivationalMessageBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(
                            onClick = {
                                if (onNavigateToPendingDestination != null) {
                                    onNavigateToPendingDestination(pendingItem.targetTabIndex, pendingItem.targetSubTabIndex)
                                } else {
                                    onNavigateToPendingItem(pendingItem.targetTabIndex)
                                }
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("এখনই সম্পন্ন করুন →", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // --- 2. Hero Next Prayer Card (Emerald, Countdown Ring & 5-Prayer Indicator Dots) ---
        item {
            NextPrayerHomeCard(
                schedule = state.prayerSchedule,
                currentTime24 = state.currentTime24,
                currentWaqtNameBn = todayTimeline.currentWaqtNameBn,
                isCurrentlyForbidden = todayTimeline.isCurrentlyForbidden,
                prayerRecords = state.prayerRecords,
                todayDate = state.todayDate,
                onDistrictClick = { showDistrictPicker = true },
                onCardClick = { onGoToPrayerTracker() },
                onOpenMonthlyCalendar = { showMonthlyCalendarDialog = true },
                onGoToPrayerTracker = onGoToPrayerTracker
            )
        }

        // --- 2A. Complete 3-Category Prayer Timeline Shortcut Banner (Fard / Nafl / Forbidden -> Monthly Calendar) ---
        item {
            HomeCompletePrayerTimelineCard(
                timeline = todayTimeline,
                onOpenMonthlyCalendar = { showMonthlyCalendarDialog = true }
            )
        }

        // --- 2B. Ramadan Special Mode Banner (when enabled or Ramadan month) ---
        if (state.settings.ramadanModeEnabled || state.ramadanCalendar?.isRamadanMonth == true) {
            item {
                HomeRamadanShortcutCard(
                    state = state,
                    onOpenRamadan = onGoToRamadanMode
                )
            }
        }

        // --- 3. Quran Continue Reading Card (Dual Action Buttons: [ডিজিটাল] & [হাফেজী]) ---
        item {
            QuranContinueReadingCard(
                lastRead = quranLastRead,
                onGoToQuran = onGoToQuran
            )
        }

        // --- 4. 4-Tile Daily Essentials Grid (2x2: Tasbih, Masnun Dua, Quiz & Academy, Deep Focus) ---
        item {
            val tasbihCount = state.tasbihSessions.firstOrNull { it.date == state.todayDate }?.count ?: 0
            val tasbihTarget = state.settings.tasbihTarget
            HomeDailyEssentialsGrid(
                tasbihCount = tasbihCount,
                tasbihTarget = tasbihTarget,
                onGoToTasbih = onGoToTasbih,
                onGoToDuaLibrary = onGoToDuaLibrary,
                onGoToIslamicAcademy = onGoToIslamicAcademy,
                onGoToFocus = onGoToFocus,
                onQuickStartFocus = onQuickStartFocus,
                state = state
            )
        }

        // --- 5. Jannah Garden Live Preview Card ("আমার বাগান") ---
        item {
            GardenHomeShortcutCard(
                state = state,
                onOpenGarden = { onGoToGarden(state.settings.preferredGarden) }
            )
        }

        // --- 6. Smart Wake-up Alarm Chip Preview Card ---
        item {
            HomeSmartAlarmCard(
                onCardClick = onSettingsClick
            )
        }

        // --- 7. Today's 5-Prayer Quick Tracker & Habit Progress Card ---
        item {
            DailyProgressSummaryCard(
                state = state,
                onGoToTasks = onGoToTasks,
                onGoToPrayerTracker = onGoToPrayerTracker
            )
        }

        // --- 8. Noor Gamification & Daily Missions Card ---
        item {
            HomeGamificationShortcutCard(
                state = state,
                onClick = onGoToGamification
            )
        }

        // --- 9. Daily Islamic Inspiration Card (Authentic Hadith + Share Studio) ---
        item {
            DailyInspirationCard(
                quote = dailyQuote,
                arabicFontStyleId = state.settings.quranArabicFontStyle,
                onShareClick = { showInspirationShareDialog = true }
            )
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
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

    if (showInspirationShareDialog) {
        ShareCardDialog(
            initialQuote = dailyQuote,
            onDismiss = { showInspirationShareDialog = false }
        )
    }

    if (showDetailedPrayerDialog) {
        val navPrayerTracker = onGoToPrayerTracker
        DetailedPrayerTimetableDialog(
            schedule = state.prayerSchedule,
            currentTime24 = state.currentTime24,
            settings = state.settings,
            onOpenDistrictPicker = {
                showDetailedPrayerDialog = false
                showDistrictPicker = true
            },
            onGoToPrayerTracker = {
                showDetailedPrayerDialog = false
                navPrayerTracker()
            },
            onDismiss = { showDetailedPrayerDialog = false }
        )
    }

    if (showMonthlyCalendarDialog) {
        MonthlyPrayerCalendarDialog(
            settings = state.settings,
            onAdjustHijriOffset = onAdjustHijriOffset,
            onDismiss = { showMonthlyCalendarDialog = false }
        )
    }
}

// ----------------------------------------------------------------------------
// 1. Header Bar
// ----------------------------------------------------------------------------
@Composable
private fun HomeHeaderBar(
    userName: String,
    todayReadableBn: String,
    hijriDateBn: String,
    districtNameBn: String,
    onDistrictClick: () -> Unit,
    onBellClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = DeepEmerald,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "দি",
                    style = MaterialTheme.typography.titleLarge,
                    color = SoftGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            val greeting = if (userName.isNotBlank()) {
                "আসসালামু আলাইকুম, ${userName.trim()}"
            } else {
                "আসসালামু আলাইকুম"
            }
            Text(
                text = greeting,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            // Date row: Gregorian + Hijri
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = todayReadableBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (hijriDateBn.isNotBlank()) {
                    Text(
                        text = " • ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Text(
                        text = hijriDateBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftGold,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            // District selector chip
            Spacer(modifier = Modifier.height(2.dp))
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.clickable { onDistrictClick() }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = districtNameBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        IconButton(
            onClick = onBellClick,
            modifier = Modifier
                .size(44.dp)
                .testTag("header_bell_button")
        ) {
            Icon(
                imageVector = Icons.Default.NotificationsNone,
                contentDescription = "নোটিফিকেশন",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }

        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier
                .size(44.dp)
                .testTag("header_settings_button")
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "সেটিংস",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

// ----------------------------------------------------------------------------
// 1B. Compact Islamic Date Card (Hijri + Bangla + English + Day -> Calendar)
// ----------------------------------------------------------------------------
@Composable
private fun HomeIslamicDateCard(
    dayInfo: IslamicCalendarDayInfo,
    onOpenCalendar: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_islamic_date_card")
            .clickable { onOpenCalendar() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // 1 & 2. Large Arabic/Hijri month + Hijri date & Arabic Year (١٤٤٨ هـ)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = dayInfo.hijri.monthNameBn,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${BengaliFormat.number(dayInfo.hijri.hijriDay)} • ${dayInfo.hijri.arabicYearFormatted}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                if (dayInfo.hijri.arabicDateFormatted.isNotBlank()) {
                    Text(
                        text = "${dayInfo.hijri.arabicDateFormatted} (${BengaliFormat.number(dayInfo.hijri.hijriYear)} হিজরি)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                // 3 & 4. Smaller Bengali month & date
                Text(
                    text = dayInfo.bengali.formattedBn,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                // 5 & 6. Gregorian date & Day of week
                Text(
                    text = "${dayInfo.dayOfWeekBn} • ${dayInfo.gregorianFormattedBn}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "পূর্ণ ইসলামিক ক্যালেন্ডার",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "ক্যালেন্ডার",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 2. Next Prayer Information Card
// ----------------------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NextPrayerHomeCard(
    schedule: DailyPrayerSchedule,
    currentTime24: String,
    currentWaqtNameBn: String = "",
    isCurrentlyForbidden: Boolean = false,
    prayerRecords: List<com.example.data.PrayerRecordEntity> = emptyList(),
    todayDate: String = "",
    onDistrictClick: () -> Unit,
    onCardClick: () -> Unit = {},
    onOpenMonthlyCalendar: () -> Unit = {},
    onGoToPrayerTracker: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_next_prayer_card")
            .pointerInput(Unit) {
                detectTapGestures {
                    onCardClick()
                }
            }
            .semantics {
                onClick(label = "নামাজ ট্র্যাকার ও বিস্তারিত সময়সূচী দেখুন") {
                    onCardClick()
                    true
                }
            },
        colors = CardDefaults.cardColors(containerColor = DeepEmerald),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isCurrentlyForbidden) Icons.Default.Warning else Icons.Default.Schedule,
                        contentDescription = null,
                        tint = if (isCurrentlyForbidden) Color(0xFFFFB4A9) else SoftGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = currentWaqtNameBn.ifBlank { "পরবর্তী নামাজ" },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isCurrentlyForbidden) Color(0xFFFFB4A9) else SoftGold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "এখন ${BengaliFormat.formatTime24ToBn12(currentTime24)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                // Asr Juristic badge (Location is displayed once cleanly in HomeHeaderBar — no duplicate location chip)
                Surface(
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (schedule.asrJuristic == AsrJuristicOption.HANAFI) "হানাফি" else "শাফেয়ী",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftGold,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val hours = schedule.countdownSeconds / 3600
            val minutes = (schedule.countdownSeconds % 3600) / 60
            val secs = schedule.countdownSeconds % 60
            val countdownText = when {
                hours > 0 -> "${BengaliFormat.number(hours.toInt())} ঘণ্টা ${BengaliFormat.number(minutes.toInt())} মি. ${BengaliFormat.number(secs.toInt())} সে."
                minutes > 0 -> "${BengaliFormat.number(minutes.toInt())} মিনিট ${BengaliFormat.number(secs.toInt())} সেকেন্ড"
                else -> "${BengaliFormat.number(secs.toInt())} সেকেন্ড"
            }
            val progressPct = BengaliFormat.number((schedule.intervalProgressFraction * 100f).toInt().coerceIn(0, 100))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "পরবর্তী ওয়াক্ত: ${schedule.nextPrayerNameBn}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "ওয়াক্ত শুরু: ${schedule.nextPrayerTimeBn12}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "বাকি আছে: $countdownText",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(66.dp)
                        .testTag("home_prayer_countdown_ring")
                ) {
                    val secondsRemainder = (schedule.countdownSeconds % 60).coerceAtLeast(0)
                    CircularProgressIndicator(
                        progress = {
                            if (schedule.countdownSeconds > 0) {
                                (secondsRemainder / 60f).coerceIn(0f, 1f)
                            } else {
                                schedule.intervalProgressFraction
                            }
                        },
                        color = SoftGold,
                        trackColor = Color.White.copy(alpha = 0.2f),
                        strokeWidth = 5.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(
                        text = "${BengaliFormat.number(secondsRemainder.toInt())} সে",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { schedule.intervalProgressFraction },
                color = SoftGold,
                trackColor = Color.White.copy(alpha = 0.18f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
            )

            if (schedule.previousPrayerNameBn.isNotBlank()) {
                Spacer(modifier = Modifier.height(5.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${schedule.previousPrayerNameBn} ➔ ${schedule.nextPrayerNameBn}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                    Text(
                        text = "ওয়াক্ত অগ্রগতি $progressPct%",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftGold.copy(alpha = 0.95f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
            Spacer(modifier = Modifier.height(8.dp))

            // Prayer indicator dots matching Master Prototype
            val todayDoneSet = remember(prayerRecords, todayDate) {
                prayerRecords.filter { it.date == todayDate && it.status == "COMPLETED" }.map { it.prayerKey }.toSet()
            }
            val fajrDone = todayDoneSet.contains("fajr")
            val dhuhrDone = todayDoneSet.contains("dhuhr")
            val asrDone = todayDoneSet.contains("asr")
            val maghribDone = todayDoneSet.contains("maghrib")
            val ishaDone = todayDoneSet.contains("isha")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (fajrDone) "● ফজর ✓" else if (schedule.nextPrayerNameBn.contains("ফজর")) "○ ফজর (বর্তমান)" else "○ ফজর",
                    fontSize = 10.sp,
                    fontWeight = if (fajrDone || schedule.nextPrayerNameBn.contains("ফজর")) FontWeight.Bold else FontWeight.Normal,
                    color = if (fajrDone) SoftGold else if (schedule.nextPrayerNameBn.contains("ফজর")) Color.White else Color.White.copy(alpha = 0.65f)
                )
                Text(
                    text = if (dhuhrDone) "● যোহর ✓" else if (schedule.nextPrayerNameBn.contains("যোহর") || schedule.nextPrayerNameBn.contains("জুমা")) "○ যোহর (বর্তমান)" else "○ যোহর",
                    fontSize = 10.sp,
                    fontWeight = if (dhuhrDone || schedule.nextPrayerNameBn.contains("যোহর") || schedule.nextPrayerNameBn.contains("জুমা")) FontWeight.Bold else FontWeight.Normal,
                    color = if (dhuhrDone) SoftGold else if (schedule.nextPrayerNameBn.contains("যোহর") || schedule.nextPrayerNameBn.contains("জুমা")) Color.White else Color.White.copy(alpha = 0.65f)
                )
                Text(
                    text = if (asrDone) "● আসর ✓" else if (schedule.nextPrayerNameBn.contains("আসর")) "○ আসর (বর্তমান)" else "○ আসর",
                    fontSize = 10.sp,
                    fontWeight = if (asrDone || schedule.nextPrayerNameBn.contains("আসর")) FontWeight.Bold else FontWeight.Normal,
                    color = if (asrDone) SoftGold else if (schedule.nextPrayerNameBn.contains("আসর")) Color.White else Color.White.copy(alpha = 0.65f)
                )
                Text(
                    text = if (maghribDone) "● মাগরিব ✓" else if (schedule.nextPrayerNameBn.contains("মাগরিব")) "○ মাগরিব (বর্তমান)" else "○ মাগরিব",
                    fontSize = 10.sp,
                    fontWeight = if (maghribDone || schedule.nextPrayerNameBn.contains("মাগরিব")) FontWeight.Bold else FontWeight.Normal,
                    color = if (maghribDone) SoftGold else if (schedule.nextPrayerNameBn.contains("মাগরিব")) Color.White else Color.White.copy(alpha = 0.65f)
                )
                Text(
                    text = if (ishaDone) "● ইশা ✓" else if (schedule.nextPrayerNameBn.contains("ইশা")) "○ ইশা (বর্তমান)" else "○ ইশা",
                    fontSize = 10.sp,
                    fontWeight = if (ishaDone || schedule.nextPrayerNameBn.contains("ইশা")) FontWeight.Bold else FontWeight.Normal,
                    color = if (ishaDone) SoftGold else if (schedule.nextPrayerNameBn.contains("ইশা")) Color.White else Color.White.copy(alpha = 0.65f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "নামাজ ট্র্যাকার →",
                    style = MaterialTheme.typography.labelMedium,
                    color = SoftGold,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onGoToPrayerTracker() }
                )
                Text(
                    text = "মাসিক ক্যালেন্ডার →",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.clickable { onOpenMonthlyCalendar() }
                )
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 2A. Complete 3-Category Prayer Timeline Card (Fard / Nafl / Forbidden)
// ----------------------------------------------------------------------------
@Composable
private fun HomeCompletePrayerTimelineCard(
    timeline: CompleteDayPrayerTimeline,
    onOpenMonthlyCalendar: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_prayer_timeline_card")
            .clickable { onOpenMonthlyCalendar() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("🕌", fontSize = 16.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "নামাজের পূর্ণাঙ্গ সময়সূচী (৩ বিভাগ)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "ফরজ, নফল ও ৩টি নিষিদ্ধ ওয়াক্তের সঠিক সময়",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (expanded) "সংকুচিত ▲" else "বিস্তারিত ▼",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { expanded = !expanded }
                            .testTag("home_timeline_expand_btn")
                    )
                    Text(
                        text = "দেখুন →",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Category A: ফরজ নামাজের ওয়াক্ত (Always compactly visible)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "ক. ফরজ নামাজের ওয়াক্ত",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                timeline.fardPrayers.forEach { slot ->
                    TimelineRowItem(slot = slot, isForbidden = false)
                }
            }

            if (expanded) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

                // Category B: নফল ইবাদতের উপযুক্ত সময়
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "খ. নফল ইবাদতের উপযুক্ত সময়",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    timeline.naflTimes.forEach { slot ->
                        TimelineRowItem(slot = slot, isForbidden = false, showRange = true)
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            // Category C: নিষিদ্ধ নামাজের সময় (Warning Style, compact when collapsed, full detail when expanded)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_forbidden_times_section")
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "সতর্কতা",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (expanded) "গ. নিষিদ্ধ নামাজের সময়" else "গ. নিষিদ্ধ সময় (সূর্যোদয় • জাওয়াল • সূর্যাস্ত)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (expanded) {
                        timeline.forbiddenTimes.forEach { slot ->
                            TimelineRowItem(slot = slot, isForbidden = true, showRange = true)
                        }
                        Text(
                            text = IslamicCalendarService.FORBIDDEN_TIMES_REFERENCE_BN,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "সূর্যোদয়: ${timeline.sunriseTimeBn12} • সূর্যাস্ত: ${timeline.sunsetTimeBn12} (বিস্তারিত দেখতে ট্যাপ করুন)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineRowItem(
    slot: PrayerTimelineSlot,
    isForbidden: Boolean,
    showRange: Boolean = false
) {
    val bgColor = when {
        slot.isActiveNow && isForbidden -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
        slot.isActiveNow -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
        slot.isNext -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
        else -> Color.Transparent
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isForbidden -> MaterialTheme.colorScheme.error
                            slot.isActiveNow -> MaterialTheme.colorScheme.primary
                            slot.isNext -> SoftGold
                            else -> MaterialTheme.colorScheme.outline
                        }
                    )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = slot.nameBn,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (slot.isActiveNow || slot.isNext) FontWeight.Bold else FontWeight.Medium,
                color = if (isForbidden) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
            if (slot.isActiveNow) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "• এখন",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isForbidden) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            } else if (slot.isNext) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "• পরবর্তী",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Text(
            text = if (showRange) slot.rangeLabelBn else slot.timeLabelBn,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (isForbidden) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )
    }
}

// ----------------------------------------------------------------------------
// 3. Compact Daily Progress & 5-Prayer Quick Tracker Snapshot
// ----------------------------------------------------------------------------
@Composable
private fun DailyProgressSummaryCard(
    state: DinlipiUiState,
    onGoToTasks: () -> Unit,
    onGoToPrayerTracker: () -> Unit = {}
) {
    val todayDoneSet = remember(state.prayerRecords, state.todayDate) {
        state.prayerRecords.filter { it.date == state.todayDate && it.status == "COMPLETED" }.map { it.prayerKey }.toSet()
    }
    val todayLogsByHabitId = state.habitLogs
        .filter { it.date == state.todayDate }
        .associateBy { it.habitId }
    val completedHabits = state.habits.count { habit ->
        (todayLogsByHabitId[habit.id]?.count ?: 0) >= habit.dailyTarget
    }
    val totalHabits = state.habits.size.coerceAtLeast(1)
    val habitProgress = (completedHabits.toFloat() / totalHabits).coerceIn(0f, 1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_daily_progress_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 5-Waqt Prayer Quick Tracker Snapshot Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "আজকের ৫ ওয়াক্ত নামাজ ট্র্যাকার",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${BengaliFormat.number(todayDoneSet.size)}/৫ ওয়াক্ত সম্পন্ন",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // 5 Prayer Quick Buttons Row (Fajr, Dhuhr, Asr, Maghrib, Isha)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "fajr" to "ফজর",
                    "dhuhr" to "যোহর",
                    "asr" to "আসর",
                    "maghrib" to "মাগরিব",
                    "isha" to "ইশা"
                ).forEach { (key, label) ->
                    val isDone = todayDoneSet.contains(key)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onGoToPrayerTracker() },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isDone) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(
                            1.dp,
                            if (isDone) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        )
                    ) {
                        Text(
                            text = if (isDone) "$label ✓" else label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isDone) FontWeight.Bold else FontWeight.Medium,
                            color = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

            // Habit progress bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "দৈনিক ভালো অভ্যাস (${BengaliFormat.number(completedHabits)}/${BengaliFormat.number(totalHabits)})",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "রুটিন দেখুন →",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onGoToTasks() }
                )
            }

            LinearProgressIndicator(
                progress = { habitProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

// ----------------------------------------------------------------------------
// 4. Quran Continue Reading Card (Matching Master Prototype with Dual Buttons)
// ----------------------------------------------------------------------------
@Composable
private fun QuranContinueReadingCard(
    lastRead: QuranLastReadEntity?,
    onGoToQuran: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_quran_continue_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("📖", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "কুরআন তিলাওয়াত চালিয়ে যান",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (lastRead != null) "সূরা ${BengaliFormat.number(lastRead.surahNumber)} • আয়াত ${BengaliFormat.number(lastRead.ayahNumber)}" else "১১৪টি সূরা • ৩০ জুয",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (lastRead != null) "সূরা ${lastRead.surahNameBn} (${lastRead.surahNameAr})" else "সূরা আল-ফাতিহা (মাক্কী)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (lastRead != null) "সর্বশেষ পড়া: পৃষ্ঠা ${BengaliFormat.number(lastRead.ayahNumber)} • আয়াত ${BengaliFormat.number(lastRead.ayahNumber)}" else "সর্বশেষ পড়া: পৃষ্ঠা ১ • আয়াত ৭",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = onGoToQuran,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.defaultMinSize(minWidth = 1.dp, minHeight = 32.dp)
                        ) {
                            Text(
                                text = "ডিজিটাল",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = onGoToQuran,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.defaultMinSize(minWidth = 1.dp, minHeight = 32.dp)
                        ) {
                            Text(
                                text = "হাফেজী",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 4B. 4-Tile Daily Essentials Grid (2x2 Grid Matching Master Prototype)
// ----------------------------------------------------------------------------
@Composable
private fun HomeDailyEssentialsGrid(
    tasbihCount: Int,
    tasbihTarget: Int,
    onGoToTasbih: () -> Unit,
    onGoToDuaLibrary: () -> Unit,
    onGoToIslamicAcademy: () -> Unit,
    onGoToFocus: () -> Unit,
    onQuickStartFocus: () -> Unit,
    state: DinlipiUiState
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "দৈনিক প্রয়োজনীয় আমল",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "ট্যাপ করে প্রবেশ করুন",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Tile 1: ডিজিটাল তাসবীহ
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onGoToTasbih() },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("📿", fontSize = 16.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "ডিজিটাল তাসবীহ",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${BengaliFormat.number(tasbihCount)}/${BengaliFormat.number(tasbihTarget)} বার",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Tile 2: মাসনূন দু'আ
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onGoToDuaLibrary() }
                    .testTag("home_dua_shortcut"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = SoftGold.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("🤲", fontSize = 16.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "মাসনূন দু'আ",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "৫৫টি সহীহ দুআ",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Tile 3: কুইজ ও একাডেমি
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onGoToIslamicAcademy() }
                    .testTag("home_islamic_academy_card"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("🧠", fontSize = 16.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "কুইজ ও একাডেমি",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "৬০ প্রশ্ন ও ১২ ইউনিট",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .testTag("home_academy_start_btn")
                            .clickable { onGoToIslamicAcademy() },
                        color = Color.Transparent
                    ) {
                        Text("→", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            // Tile 4: ডিপ ফোকাস
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onGoToFocus() }
                    .testTag("home_focus_shortcut_card"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = SoftGold.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("⏱️", fontSize = 16.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ডিপ ফোকাস",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "পমোডোরো টাইমার",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .testTag("home_focus_quick_start_button")
                            .clickable { onQuickStartFocus() },
                        color = Color.Transparent
                    ) {
                        Text("▶", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 4C. Smart Wake-up Alarm Chip Preview Card (Matching Master Prototype)
// ----------------------------------------------------------------------------
@Composable
private fun HomeSmartAlarmCard(
    onCardClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
            .testTag("home_smart_alarm_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("⏰", fontSize = 16.sp)
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "স্মার্ট ওয়েক-আপ অ্যালার্ম",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "ফজরের স্নুজ-প্রুফ ফেস-ওয়াইপ ও গণিত চ্যালেঞ্জ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "সক্রিয়",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 5. Daily Amal Shortcuts Card
// ----------------------------------------------------------------------------
@Composable
private fun DailyAmalShortcutsCard(
    currentTime24: String,
    onGoToMorningEveningAdhkar: (String) -> Unit,
    onGoToTasbih: () -> Unit,
    onGoToDuaLibrary: () -> Unit = {}
) {
    val currentHour = try {
        currentTime24.split(":")[0].toInt()
    } catch (_: Exception) { 8 }

    val isMorningWindow = currentHour in 4..12
    val isMiddayWindow = currentHour in 13..14
    val period = if (isMorningWindow) "MORNING" else "EVENING"
    val adhkarLabel = when {
        isMorningWindow -> "সকালের জিকির"
        isMiddayWindow -> "সকাল-সন্ধ্যার জিকির"
        else -> "সন্ধ্যার জিকির"
    }
    val adhkarTimeHint = when {
        isMorningWindow -> "ফজর থেকে জাওয়াল"
        isMiddayWindow -> "সকাল ও সন্ধ্যার জিকির"
        else -> "আসর থেকে রাত"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_amal_shortcuts_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text(
                text = "দৈনিক আমল শর্টকাট",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Adhkar shortcut
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onGoToMorningEveningAdhkar(period) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = adhkarLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = adhkarTimeHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Digital Tasbih shortcut
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onGoToTasbih() }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "ডিজিটাল তাসবীহ",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "আল্লাহর স্মরণ ও গণনা",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onGoToDuaLibrary() }
                    .testTag("home_dua_shortcut")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "মাসনূন দোয়া সংকলন",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "দৈনন্দিন যাচাইকৃত দোয়া ও আমলে যোগ করার সুবিধা",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = "দেখুন",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 5B. Compact Garden Entry Card ("আমার বাগান")
// ----------------------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GardenHomeShortcutCard(
    state: DinlipiUiState,
    onOpenGarden: () -> Unit
) {
    val jannahCount = state.jannahPlants.count { it.isPlanted }
    val lifeCount = state.lifeGrowthPlants.count { it.isModuleImplemented && it.activityCount > 0 }
    val treeVisualCount = (jannahCount + lifeCount).coerceIn(2, 6)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenGarden() }
            .testTag("home_garden_shortcut_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.2.dp, SoftGold.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Elevated Miniature Garden Identity Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF0E442F), Color(0xFF1B6B4A))
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Golden crescent halo
                    drawCircle(
                        color = SoftGold.copy(alpha = 0.2f),
                        radius = 22f,
                        center = Offset(w * 0.86f, h * 0.28f)
                    )
                    drawCircle(
                        color = SoftGold,
                        radius = 12f,
                        center = Offset(w * 0.86f, h * 0.28f)
                    )
                    drawCircle(
                        color = Color(0xFF0E442F),
                        radius = 10f,
                        center = Offset(w * 0.885f, h * 0.25f)
                    )

                    // Rolling meadow hills
                    val hillBack = Path().apply {
                        moveTo(0f, h * 0.72f)
                        quadraticTo(w * 0.35f, h * 0.48f, w * 0.75f, h * 0.68f)
                        lineTo(w, h * 0.60f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(hillBack, Color(0xFF165B3F))

                    val hillFront = Path().apply {
                        moveTo(0f, h * 0.82f)
                        quadraticTo(w * 0.45f, h * 0.65f, w, h * 0.80f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(hillFront, Color(0xFF28885E))

                    // Symbolic planted trees / sprouts
                    val positions = listOf(0.14f, 0.30f, 0.48f, 0.66f, 0.82f, 0.92f)
                    for (idx in 0 until treeVisualCount) {
                        val tx = w * positions[idx]
                        val ty = h * (0.76f + (idx % 2) * 0.04f)
                        drawLine(
                            color = Color(0xFF6D4C41),
                            start = Offset(tx, ty),
                            end = Offset(tx, ty - 26f),
                            strokeWidth = 4.5f,
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = Color(0xFF42B87F),
                            radius = 14f + (idx % 2) * 3f,
                            center = Offset(tx, ty - 34f)
                        )
                        drawCircle(
                            color = SoftGold.copy(alpha = 0.85f),
                            radius = 2.8f,
                            center = Offset(tx - 4f, ty - 36f)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = SoftGold.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "দিনলিপি বাগান · আমাদের বিশেষ অনুপ্রেরণা",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = SoftGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "আমার জান্নাত ও জীবনের বাগান",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (jannahCount == 0 && lifeCount == 0) {
                        "জিকির, তিলাওয়াত ও দৈনিক সুঅভ্যাসের ফসল রূপে গড়ে তুলুন আপনার নির্মল বাগান।"
                    } else {
                        "জান্নাতের বাগান: ${BengaliFormat.number(jannahCount)}টি গাছ · জীবনের বাগান: ${BengaliFormat.number(lifeCount)}টি চারা বিকশিত হচ্ছে।"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Park,
                            contentDescription = "আমার বাগান",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "প্রতিটি নেক অভ্যাসই কল্যাণময়",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Button(
                        onClick = onOpenGarden,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                    ) {
                        Text(
                            text = "বাগান দেখুন",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 5C. Compact Focus & Deep Work Card
// ----------------------------------------------------------------------------
@Composable
private fun FocusHomeShortcutCard(
    state: DinlipiUiState,
    onOpenFocus: () -> Unit,
    onQuickStart: () -> Unit
) {
    val activeSnap = state.focusTimerSnapshot
    val summary = state.focusSummary
    val subtitleText = when {
        activeSnap != null -> {
            val cat = FocusCategory.fromId(activeSnap.activeSession.category)
            "চলমান: ${cat.shortTitleBn} · ${FocusTimerEngine.formatClockBn(activeSnap.remainingSeconds)} বাকি"
        }
        summary.lastCompletedSession != null -> {
            val lastCat = FocusCategory.fromId(summary.lastCompletedSession.category)
            "আজ: ${FocusTimerEngine.formatDurationFromSecondsBn(summary.todayFocusSeconds)} · সর্বশেষ: ${lastCat.shortTitleBn}"
        }
        summary.todayFocusSeconds > 0 -> {
            "আজকের ফোকাস: ${FocusTimerEngine.formatDurationFromSecondsBn(summary.todayFocusSeconds)}"
        }
        else -> {
            "আজকের ফোকাস: ০ মি. · ২৫ মিনিটের সেশন শুরু করুন"
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenFocus() }
            .testTag("home_focus_shortcut_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "ফোকাস ও গভীর মনোযোগ",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "গভীর মনোযোগ (ফোকাস)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (activeSnap != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = if (activeSnap != null) onOpenFocus else onQuickStart,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("home_focus_quick_start_button")
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = if (activeSnap != null) "খুলুন" else "শুরু",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 5D. Islamic Knowledge Academy Card (Sprint 3.10)
// ----------------------------------------------------------------------------
@Composable
private fun HomeIslamicAcademyCard(
    onOpenAcademy: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) { detectTapGestures { onOpenAcademy() } }
            .semantics { onClick { onOpenAcademy(); true } }
            .testTag("home_islamic_academy_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = DeepEmerald,
                shape = CircleShape,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "ইসলামিক একাডেমি",
                        tint = SoftGold,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ইসলামিক একাডেমি",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "ঈমান, নামাজ ও কুরআনের সহজ পাঠ ও কুইজ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onOpenAcademy,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("home_academy_start_btn")
            ) {
                Text(
                    text = "শুরু করুন",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 6. Compact Symbolic Balance Scale (~135dp canvas, purely personal reflection)
// ----------------------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompactBalanceScaleCard(
    status: BalanceScaleStatus,
    onSaveDeed: (id: String?, type: String, title: String) -> Unit,
    onDeleteDeed: (id: String) -> Unit
) {
    var showAddDialogType by remember { mutableStateOf<String?>(null) } // "good" or "correction"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("compact_balance_scale_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "আমলের প্রতিফলন (আত্মপর্যালোচনা)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = status.motivationalLineBn,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sleek horizontal personal reflection indicator (replaces canvas scale)
            val totalDeeds = (status.goodCount + status.correctionCount).coerceAtLeast(1)
            val goodRatio = if (status.goodCount == 0 && status.correctionCount == 0) {
                0.5f
            } else {
                (status.goodCount.toFloat() / totalDeeds.toFloat()).coerceIn(0.08f, 0.92f)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .weight(goodRatio)
                        .fillMaxSize()
                        .background(PrimaryGreen)
                )
                Box(
                    modifier = Modifier
                        .weight(1f - goodRatio)
                        .fillMaxSize()
                        .background(SupportAmber)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "ভালো কাজ: ${BengaliFormat.number(status.goodCount)}টি",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "সংশোধনযোগ্য: ${BengaliFormat.number(status.correctionCount)}টি",
                    style = MaterialTheme.typography.labelSmall,
                    color = SupportAmber,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Good / Correction Deed Quick Add Buttons
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = PrimaryGreen.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.clickable { showAddDialogType = "good" }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ভালো কাজ (${BengaliFormat.number(status.goodCount)})",
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    color = DangerRed.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.clickable { showAddDialogType = "correction" }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = DangerRed, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "সংশোধন (${BengaliFormat.number(status.correctionCount)})",
                            style = MaterialTheme.typography.labelSmall,
                            color = DangerRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Humility Disclaimer (Strictly personal reflection metaphor)
            Text(
                text = "এটি শুধুমাত্র আপনার আত্মউন্নয়ন ও ভালো কাজের ধারাবাহিকতার ব্যক্তিগত প্রতিফলন। কোনো আধ্যাত্মিক হিসাব বা মিজানের মাপকাঠি নয়।",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }

    // Add Deed Dialog
    if (showAddDialogType != null) {
        val type = showAddDialogType!!
        val isGood = type == "good"
        var titleText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialogType = null },
            title = {
                Text(
                    text = if (isGood) "ভালো কাজ যুক্ত করুন" else "যা সংশোধন করতে চাই",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isGood) MaterialTheme.colorScheme.primary else DangerRed
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = titleText,
                        onValueChange = { titleText = it },
                        label = { Text("বিবরণ") },
                        placeholder = { Text(if (isGood) "যেমন: কাউকে হাসিমুখে সালাম দিয়েছি" else "যেমন: অহেতুক সময় নষ্ট করেছি") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clean = titleText.trim()
                        if (clean.isNotBlank()) {
                            onSaveDeed(null, type, clean)
                            showAddDialogType = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isGood) PrimaryGreen else DangerRed,
                        contentColor = OffWhite
                    )
                ) {
                    Text("সংরক্ষণ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialogType = null }) {
                    Text("বাতিল")
                }
            }
        )
    }
}

// ----------------------------------------------------------------------------
// 7. Daily Islamic Inspiration Card
// ----------------------------------------------------------------------------
@Composable
private fun DailyInspirationCard(
    quote: com.example.services.InspirationQuote,
    arabicFontStyleId: String = "INDOPAK",
    onShareClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_daily_inspiration_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.FormatQuote,
                        contentDescription = null,
                        tint = SoftGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "আজকের অনুপ্রেরণা (${quote.category.labelBn})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Surface(
                    color = SoftGold.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.clickable { onShareClick() }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "শেয়ার",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (!quote.arabicText.isNullOrBlank()) {
                Text(
                    text = quote.arabicText,
                    style = arabicTextStyle(
                        fontSize = 21.sp,
                        styleId = arabicFontStyleId,
                        lineHeightMultiplier = 1.95f
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            Text(
                text = "“${quote.bengaliText}”",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "— ${quote.sourceBn}",
                style = MaterialTheme.typography.labelSmall,
                color = SoftGold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onShareClick,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_open_card_studio_btn")
            ) {
                Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("ইসলামিক ও ঈদ কার্ড স্টুডিও খুলুন", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

// ----------------------------------------------------------------------------
// District Selector Dialog Helper
// ----------------------------------------------------------------------------
@Composable
fun DistrictSelectorDialog(
    currentDistrictId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val districts = remember { PrayerTimesService.districts }
    val filtered = remember(searchQuery) {
        if (searchQuery.isBlank()) districts
        else {
            val q = searchQuery.trim().lowercase()
            districts.filter { it.nameBn.contains(q) || it.divisionBn.contains(q) }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "জেলা নির্বাচন করুন",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("খুঁজুন (যেমন: ঢাকা, সিলেট)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(modifier = Modifier.height(240.dp)) {
                    items(filtered.size) { idx ->
                        val d = filtered[idx]
                        val isSelected = d.id == currentDistrictId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(d.id) }
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${d.nameBn} (${d.divisionBn})",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            if (isSelected) {
                                Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("বন্ধ করুন")
            }
        }
    )
}

// ----------------------------------------------------------------------------
// Full Prayer Times Card (Reusable by AmalScreen Islamic Corner)
// ----------------------------------------------------------------------------
@Composable
fun PrayerTimesHomeCard(
    schedule: DailyPrayerSchedule,
    prayerRecords: List<com.example.data.PrayerRecordEntity> = emptyList(),
    todayDate: String = "",
    onOpenDistrictPicker: () -> Unit,
    onGoToPrayerTracker: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_times_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "নামাজের সময়সূচি",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${schedule.method.nameBn} · ${schedule.asrJuristic.nameBn}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .clickable { onOpenDistrictPicker() }
                        .testTag("change_district_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = "জেলা পরিবর্তন",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = schedule.locationLabelBn,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Complete 7 times: Fajr, Sunrise, Ishraq Start, Dhuhr, Asr, Maghrib, Isha
            val full7Times = listOf(
                schedule.prayers.find { it.key == "fajr" }?.let { Triple(it.nameBn, it.timeBn12, it.isNext) },
                Triple("সূর্যোদয়", schedule.sunriseTimeBn12, false),
                Triple("ইশরাক শুরু", schedule.ishraqStartTimeBn12, false),
                schedule.prayers.find { it.key == "dhuhr" }?.let { Triple(it.nameBn, it.timeBn12, it.isNext) },
                schedule.prayers.find { it.key == "asr" }?.let { Triple(it.nameBn, it.timeBn12, it.isNext) },
                schedule.prayers.find { it.key == "maghrib" }?.let { Triple(it.nameBn, it.timeBn12, it.isNext) },
                schedule.prayers.find { it.key == "isha" }?.let { Triple(it.nameBn, it.timeBn12, it.isNext) }
            ).filterNotNull()

            full7Times.forEach { (nameBn, timeBn12, isNext) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = nameBn,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
                        color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = timeBn12,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
                        color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onGoToPrayerTracker,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("নামাজ ট্র্যাকার খুলুন →", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun HomeGamificationShortcutCard(
    state: DinlipiUiState,
    onClick: () -> Unit
) {
    val summary = state.gamificationSummary
    val doneDaily = summary.completedDailyCount
    val totalDaily = summary.dailyMissions.size.coerceAtLeast(1)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("home_gamification_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "ধাপ ${BengaliFormat.toBengaliDigits(summary.level.tier.toString())}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "নূর যাত্রা · ${summary.level.titleBn}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "দৈনিক মিশন: ${BengaliFormat.toBengaliDigits(doneDaily.toString())}/${BengaliFormat.toBengaliDigits(totalDaily.toString())} · মোট ${BengaliFormat.toBengaliDigits(summary.totalNoorPoints.toString())} নূর",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = "দেখুন →",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { summary.levelProgressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
            )
        }
    }
}

@Composable
private fun HomeRamadanShortcutCard(
    state: DinlipiUiState,
    onOpenRamadan: () -> Unit
) {
    val calendar = state.ramadanCalendar
    val schedule = state.ramadanSchedule
    val badge = if (calendar?.ramadanDay != null) {
        "রমজান · দিন ${BengaliFormat.number(calendar.ramadanDay)}"
    } else {
        "রমজান বিশেষ মোড"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenRamadan() }
            .testTag("home_ramadan_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.7f))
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
                    text = badge,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (schedule != null) {
                    Text(
                        text = "${schedule.phase.titleBn}: ${schedule.countdownTextBn}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "সেহরি: ${schedule.sehriEndsTimeBn12} · ইফতার: ${schedule.iftarTimeBn12}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = "খুলুন →",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun HomeReflectionWellbeingCard(
    state: DinlipiUiState,
    onClick: () -> Unit
) {
    val analytics = state.reflectionAnalytics
    val statusText = if (analytics.hasReviewedToday) {
        "আজকের মুহাসাবা সম্পন্ন হয়েছে"
    } else {
        "আজকের আত্মসমালোচনা ও শুকরিয়া লিখুন"
    }
    val streakBadge = if (analytics.currentStreakDays > 0) {
        "ধারাবাহিক: ${BengaliFormat.number(analytics.currentStreakDays)} দিন"
    } else {
        "মোট রিভিউ: ${BengaliFormat.number(analytics.totalReviews)} টি"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("home_reflection_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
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
                    text = "দৈনিক মুহাসাবা ও সুস্থতা",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = streakBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "রিভিউ →",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun DetailedPrayerTimetableDialog(
    schedule: DailyPrayerSchedule,
    currentTime24: String,
    settings: AppSettingsEntity? = null,
    onOpenDistrictPicker: () -> Unit,
    onGoToPrayerTracker: () -> Unit,
    onDismiss: () -> Unit
) {
    var dayOffset by remember { mutableIntStateOf(0) }
    val currentSchedule = remember(dayOffset, schedule, settings) {
        if (dayOffset == 0 || settings == null) {
            schedule
        } else {
            val targetMillis = System.currentTimeMillis() + (dayOffset * 86_400_000L)
            PrayerTimesService.getPrayerSchedule(settings, targetMillis)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        modifier = Modifier.testTag("detailed_prayer_timetable_dialog"),
        shape = RoundedCornerShape(24.dp),
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "দৈনিক পূর্ণাঙ্গ নামাজের সময়সূচি",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${currentSchedule.district.nameBn} জেলা · এখন ${BengaliFormat.formatTime24ToBn12(currentTime24)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Date Navigation Bar: [পূর্ববর্তী দিন] [আজ / আগামীকাল] [পরবর্তী দিন]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { dayOffset-- },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("আগের দিন", style = MaterialTheme.typography.labelSmall)
                    }

                    Surface(
                        color = if (dayOffset == 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.clickable { dayOffset = 0 }
                    ) {
                        Text(
                            text = when (dayOffset) {
                                0 -> "আজকের সময়সূচি"
                                1 -> "আগামীকাল"
                                -1 -> "গতকাল"
                                else -> if (dayOffset > 0) "+${BengaliFormat.number(dayOffset)} দিন" else "${BengaliFormat.number(dayOffset)} দিন"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (dayOffset == 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    OutlinedButton(
                        onClick = { dayOffset++ },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("পরের দিন", style = MaterialTheme.typography.labelSmall)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Next prayer summary banner (for today) or date banner (for other days)
                Surface(
                    color = DeepEmerald,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (dayOffset == 0) "পরবর্তী ওয়াক্ত: ${currentSchedule.nextPrayerNameBn}"
                                else "${currentSchedule.district.nameBn} জেলার ওয়াক্তসমূহ",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = SoftGold
                            )
                            Text(
                                text = if (dayOffset == 0) "সময়: ${currentSchedule.nextPrayerTimeBn12}"
                                else "মাযহাব: ${if (currentSchedule.asrJuristic == AsrJuristicOption.HANAFI) "হানাফী" else "শাফেয়ী"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White
                            )
                        }
                        if (dayOffset == 0) {
                            Surface(
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "বাকি ${BengaliFormat.formatCountdownBn(currentSchedule.countdownSeconds)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // List of 7 times with authentic Islamic distinction:
                // Fajr, Sunrise (Forbidden/Makruh prayer window begins), Ishraq Start (~18m post-sunrise when Makruh ends),
                // Dhuhr, Asr, Maghrib, Isha
                val nowMs = System.currentTimeMillis()
                val isSunriseActive = dayOffset == 0 && nowMs >= currentSchedule.sunriseEpochMillis && nowMs < currentSchedule.ishraqEpochMillis
                val isIshraqActive = dayOffset == 0 && nowMs >= currentSchedule.ishraqEpochMillis &&
                        (currentSchedule.prayers.find { it.key == "dhuhr" }?.epochMillis?.let { nowMs < it } ?: false)

                val timetableItems = listOf(
                    Triple("ফজর", currentSchedule.prayers.find { it.key == "fajr" }?.timeBn12 ?: "", dayOffset == 0 && currentSchedule.prayers.find { it.key == "fajr" }?.isNext == true),
                    Triple("সূর্যোদয় (মাকরূহ ওয়াক্ত শুরু)", currentSchedule.sunriseTimeBn12, isSunriseActive),
                    Triple("ইশরাক শুরু (সূর্যোদয়ের ১৮ মি. পর)", currentSchedule.ishraqStartTimeBn12, isIshraqActive),
                    Triple("জোহর", currentSchedule.prayers.find { it.key == "dhuhr" }?.timeBn12 ?: "", dayOffset == 0 && currentSchedule.prayers.find { it.key == "dhuhr" }?.isNext == true),
                    Triple("আসর (${if (currentSchedule.asrJuristic == AsrJuristicOption.HANAFI) "হানাফী" else "শাফেয়ী"})", currentSchedule.prayers.find { it.key == "asr" }?.timeBn12 ?: "", dayOffset == 0 && currentSchedule.prayers.find { it.key == "asr" }?.isNext == true),
                    Triple("মাগরিব", currentSchedule.prayers.find { it.key == "maghrib" }?.timeBn12 ?: "", dayOffset == 0 && currentSchedule.prayers.find { it.key == "maghrib" }?.isNext == true),
                    Triple("ইশা", currentSchedule.prayers.find { it.key == "isha" }?.timeBn12 ?: "", dayOffset == 0 && currentSchedule.prayers.find { it.key == "isha" }?.isNext == true)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    timetableItems.forEach { (name, timeBn, isNext) ->
                        val isSunriseItem = name.startsWith("সূর্যোদয়") && isNext
                        Surface(
                            color = when {
                                isSunriseItem -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                                isNext -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = when {
                                isSunriseItem -> BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                                isNext -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                else -> null
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = when {
                                            name.startsWith("সূর্যোদয়") || name.startsWith("ইশরাক") -> Icons.Default.WbSunny
                                            else -> Icons.Default.AccessTime
                                        },
                                        contentDescription = null,
                                        tint = when {
                                            isSunriseItem -> MaterialTheme.colorScheme.error
                                            isNext -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isNext) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            color = if (isSunriseItem) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = if (isSunriseItem) "মাকরূহ ওয়াক্ত" else "চলমান",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSunriseItem) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = timeBn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "• তাহাজ্জুদ: মাগরিব ও ফজরের মধ্যবর্তী রাতের সময়কে তিন ভাগ করে শেষ তৃতীয়াংশ হিসাব করা হয়েছে (সহীহ বুখারী: ১১৪৫)।",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "• ইসলামিক ফাউন্ডেশন বাংলাদেশ স্ট্যান্ডার্ড ও সতর্কতা সমন্বয়কৃত।",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Actions: Change District & Go to Prayer Tracker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenDistrictPicker,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("জেলা পরিবর্তন", style = MaterialTheme.typography.labelMedium)
                    }

                    Button(
                        onClick = onGoToPrayerTracker,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("নামাজ ট্র্যাকার →", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    )
}

@Composable
fun HomeProphetLifestyleCard(
    onOpen: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() }
            .testTag("home_prophet_lifestyle_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                    shape = CircleShape,
                    color = DeepEmerald,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = SoftGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "রাসূলুল্লাহ ﷺ-এর ২৪ ঘণ্টার রুটিন",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "তাহাজ্জুদ থেকে শয়ন · সহীহ হাদিসভিত্তিক জীবনধারা ও সুন্নাহ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = "দেখুন →",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
