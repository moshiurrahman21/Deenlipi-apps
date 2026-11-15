package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Settings
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.data.AfterPrayerAmalLogEntity
import com.example.services.AfterPrayerAmalItem
import com.example.services.AfterPrayerAmalService
import com.example.services.AppSoundFeedbackService
import com.example.services.ThreeQulItem
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.config.AppConfig
import com.example.config.BengaliFormat
import com.example.data.AppSettingsEntity
import com.example.data.PrayerRecordEntity
import com.example.data.SunnahRecordEntity
import com.example.services.AsrJuristicOption
import com.example.services.BangladeshDistrict
import com.example.services.CalculationMethodOption
import com.example.services.PrayerAnalyticsService
import com.example.services.PrayerTimesService
import com.example.state.DinlipiUiState
import com.example.ui.components.DinlipiCard
import com.example.ui.components.DinlipiChip
import com.example.ui.components.DinlipiEmptyState
import com.example.ui.components.DinlipiSectionHeader
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DarkText
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.LightGreen
import com.example.ui.theme.LightGreenBorder
import com.example.ui.theme.MutedText
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SoftGold
import com.example.ui.theme.arabicTextStyle
import com.example.ui.theme.SupportAmber
import com.example.ui.theme.SupportAmberLight
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PrayerTrackerScreen(
    state: DinlipiUiState,
    onRecordPrayer: (date: String, prayerKey: String, status: String, isJamaat: Boolean, note: String) -> Unit,
    onClearPrayerRecord: (date: String, prayerKey: String) -> Unit,
    onToggleSunnah: (date: String, sunnahKey: String, completed: Boolean) -> Unit,
    onToggleAfterPrayerAmal: (date: String, prayerKey: String, amalId: String, completed: Boolean) -> Unit,
    onSelectDistrict: (districtId: String) -> Unit,
    onUpdateSettings: ((AppSettingsEntity) -> AppSettingsEntity) -> Unit,
    onShowToast: (String) -> Unit
) {
    var selectedDateKey by remember { mutableStateOf(state.todayDate) }
    var selectedMainTab by remember { mutableIntStateOf(0) } // 0 = আজকের ওয়াক্ত, 1 = নামাজের পরের আমল, 2 = ইতিহাস ও পরিসংখ্যান, 3 = সেটিংস
    var showDistrictDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("prayer_tracker_screen")
    ) {
        // Top Navigation Tab: [ ওয়াক্ত ট্র্যাকার | নামাজের পরের আমল | ইতিহাস ও পরিসংখ্যান | সময় সেটিংস ]
        ScrollableTabRow(
            selectedTabIndex = selectedMainTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            edgePadding = 16.dp
        ) {
            val tabs = listOf("ওয়াক্ত ট্র্যাকার", "নামাজের পরের আমল", "ইতিহাস ও পরিসংখ্যান", "সময় সেটিংস")
            tabs.forEachIndexed { index, label ->
                Tab(
                    selected = selectedMainTab == index,
                    onClick = { selectedMainTab = index },
                    modifier = Modifier.testTag("prayer_tab_$index"),
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (selectedMainTab == index) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        when (selectedMainTab) {
            0 -> PrayerDailyTrackerTab(
                selectedDateKey = selectedDateKey,
                onSelectDate = { selectedDateKey = it },
                state = state,
                onRecordPrayer = onRecordPrayer,
                onClearPrayerRecord = onClearPrayerRecord,
                onToggleSunnah = onToggleSunnah,
                onOpenDistrictPicker = { showDistrictDialog = true }
            )

            1 -> AfterPrayerAmalTab(
                selectedDateKey = selectedDateKey,
                state = state,
                onToggleAfterPrayerAmal = onToggleAfterPrayerAmal,
                onShowToast = onShowToast
            )

            2 -> PrayerHistoryAndAnalyticsTab(
                state = state,
                onSelectDateForEditing = { dateKey ->
                    selectedDateKey = dateKey
                    selectedMainTab = 0
                }
            )

            3 -> PrayerSettingsTab(
                state = state,
                onSelectDistrict = onSelectDistrict,
                onUpdateSettings = onUpdateSettings,
                onShowToast = onShowToast
            )
        }
    }

    if (showDistrictDialog) {
        PrayerDistrictPickerDialog(
            currentDistrictId = state.settings.districtId,
            onSelect = { distId ->
                onSelectDistrict(distId)
                showDistrictDialog = false
                onShowToast("জেলা সফলভাবে পরিবর্তন করা হয়েছে")
            },
            onDismiss = { showDistrictDialog = false }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 1. DAILY TRACKER TAB
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun PrayerDailyTrackerTab(
    selectedDateKey: String,
    onSelectDate: (String) -> Unit,
    state: DinlipiUiState,
    onRecordPrayer: (date: String, prayerKey: String, status: String, isJamaat: Boolean, note: String) -> Unit,
    onClearPrayerRecord: (date: String, prayerKey: String) -> Unit,
    onToggleSunnah: (date: String, sunnahKey: String, completed: Boolean) -> Unit,
    onOpenDistrictPicker: () -> Unit
) {
    var showSunnahSection by remember { mutableStateOf(false) }

    // Parse selected date epoch to compute accurate solar prayer times for that specific day
    val targetDaySchedule = remember(selectedDateKey, state.settings) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = BengaliFormat.dhakaTimeZone
        }
        val parsedDate = try { sdf.parse(selectedDateKey) } catch (e: Exception) { null }
        val targetMillis = parsedDate?.time ?: System.currentTimeMillis()
        PrayerTimesService.getPrayerSchedule(state.settings, targetMillis)
    }

    val dayOverview = remember(selectedDateKey, state.prayerRecords, state.sunnahRecords) {
        PrayerAnalyticsService.calculateDayOverview(
            selectedDateKey,
            state.prayerRecords,
            state.sunnahRecords
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            // Date Switcher Header
            DateSwitcherHeader(
                selectedDateKey = selectedDateKey,
                todayDateKey = state.todayDate,
                onSelectDate = onSelectDate
            )
        }

        // Live Waqt Banner (if viewing today)
        if (selectedDateKey == state.todayDate) {
            item {
                LiveWaqtCountdownBanner(
                    schedule = state.prayerSchedule,
                    onOpenDistrictPicker = onOpenDistrictPicker
                )
            }
        }

        // Day Summary Progress Card
        item {
            DayProgressCard(
                dayOverview = dayOverview,
                districtNameBn = targetDaySchedule.locationLabelBn
            )
        }

        // Section: 5 Obligatory Prayers
        item {
            DinlipiSectionHeader(title = "পাঁচ ওয়াক্ত ফরজ নামাজ")
        }

        items(PrayerAnalyticsService.OBLIGATORY_PRAYERS) { def ->
            val prayerTime = targetDaySchedule.prayers.find { it.key == def.key }
            val existingRecord = state.prayerRecords.find { it.date == selectedDateKey && it.prayerKey == def.key }

            ObligatoryPrayerCard(
                definition = def,
                timeBn12 = prayerTime?.timeBn12 ?: "--:--",
                record = existingRecord,
                isToday = (selectedDateKey == state.todayDate),
                prayerEpochMillis = prayerTime?.epochMillis,
                onRecord = { status, isJamaat, note ->
                    onRecordPrayer(selectedDateKey, def.key, status, isJamaat, note)
                },
                onClear = {
                    onClearPrayerRecord(selectedDateKey, def.key)
                }
            )
        }

        // Section: Optional Sunnah Prayers
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showSunnahSection = !showSunnahSection }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "সুন্নত ও নফল নামাজ (ঐচ্ছিক)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "${BengaliFormat.number(dayOverview.sunnahCount)}/${BengaliFormat.number(PrayerAnalyticsService.SUNNAH_PRAYERS.size)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "ফরজের পাশাপাশি অতিরিক্ত সওয়াব অর্জনের জন্য",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { showSunnahSection = !showSunnahSection }) {
                            Icon(
                                imageVector = if (showSunnahSection) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    AnimatedVisibility(visible = showSunnahSection) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                            PrayerAnalyticsService.SUNNAH_PRAYERS.forEach { sDef ->
                                val isDone = state.sunnahRecords.any { it.date == selectedDateKey && it.sunnahKey == sDef.key && it.completed }
                                SunnahPrayerRow(
                                    definition = sDef,
                                    completed = isDone,
                                    onToggle = { checked ->
                                        onToggleSunnah(selectedDateKey, sDef.key, checked)
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "নোট: সুন্নত রেকর্ড ফরজ নামাজের পরিসংখ্যান ও ধারাবাহিকতায় যুক্ত হয় না।",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DateSwitcherHeader(
    selectedDateKey: String,
    todayDateKey: String,
    onSelectDate: (String) -> Unit
) {
    val isToday = selectedDateKey == todayDateKey
    val readableDateBn = remember(selectedDateKey) {
        BengaliFormat.formatReadableDateBn(selectedDateKey)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    val prev = BengaliFormat.dateKeyForOffsetDays(-1, parseDateKeyMillis(selectedDateKey))
                    onSelectDate(prev)
                }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "পূর্ববর্তী দিন",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if (isToday) "আজ ($readableDateBn)" else readableDateBn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                if (!isToday) {
                    Text(
                        text = "আজকের দিনে যান",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryGreen,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable { onSelectDate(todayDateKey) }
                            .padding(top = 2.dp)
                    )
                }
            }

            IconButton(
                onClick = {
                    val next = BengaliFormat.dateKeyForOffsetDays(1, parseDateKeyMillis(selectedDateKey))
                    onSelectDate(next)
                }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "পরবর্তী দিন",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun LiveWaqtCountdownBanner(
    schedule: com.example.services.DailyPrayerSchedule,
    onOpenDistrictPicker: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AccessTime,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "পরবর্তী ওয়াক্ত: ${schedule.nextPrayerNameBn}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "সময়: ${schedule.nextPrayerTimeBn12} · বাকি: ${BengaliFormat.formatCountdownBn(schedule.countdownSeconds)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.WbSunny,
                        contentDescription = null,
                        tint = SoftGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "সূর্যোদয়: ${schedule.sunriseTimeBn12} (তথ্যমূলক)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { schedule.intervalProgressFraction },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.clickable { onOpenDistrictPicker() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = schedule.locationLabelBn,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun DayProgressCard(
    dayOverview: com.example.services.DayPrayerOverview,
    districtNameBn: String
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "দৈনিক ওয়াক্ত হিসাব",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "জেলা: $districtNameBn · ৫ ওয়াক্ত ফরজ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (dayOverview.allObligatoryCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${BengaliFormat.number(dayOverview.completedCount)} / ৫ আদায়",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (dayOverview.allObligatoryCompleted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Segmented 5-part visual indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (i in 0 until 5) {
                    val isDone = i < dayOverview.completedCount
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (isDone) PrimaryGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SummaryPill(label = "আদায়", count = dayOverview.completedCount, color = PrimaryGreen)
                SummaryPill(label = "জামাতে", count = dayOverview.jamaatCount, color = SoftGold)
                SummaryPill(label = "কাজা", count = dayOverview.qadaCount, color = SupportAmber)
                SummaryPill(label = "ছুটেছে", count = dayOverview.missedCount, color = DangerRed)
            }
        }
    }
}

@Composable
private fun SummaryPill(label: String, count: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "$label: ${BengaliFormat.number(count)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// OBLIGATORY PRAYER CARD WITH RECORDING CONTROLS
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun ObligatoryPrayerCard(
    definition: com.example.services.PrayerDefinition,
    timeBn12: String,
    record: PrayerRecordEntity?,
    isToday: Boolean = false,
    prayerEpochMillis: Long? = null,
    onRecord: (status: String, isJamaat: Boolean, note: String) -> Unit,
    onClear: () -> Unit
) {
    val status = record?.status ?: "NOT_RECORDED"
    val isJamaat = record?.isJamaat ?: false
    val currentNote = record?.note ?: ""
    var showNoteDialog by remember { mutableStateOf(false) }

    val now = System.currentTimeMillis()
    // Prayer completion restriction: disable "আদায়" if waqt has not started yet on today's date
    val isFutureWaqt = isToday && prayerEpochMillis != null && now < prayerEpochMillis

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = when (status) {
                "COMPLETED" -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                "QADA" -> SupportAmberLight.copy(alpha = 0.5f)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (status == "COMPLETED") 1.5.dp else 1.dp,
            color = when (status) {
                "COMPLETED" -> PrimaryGreen
                "QADA" -> SupportAmber
                "MISSED" -> DangerRed.copy(alpha = 0.6f)
                else -> MaterialTheme.colorScheme.outline
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Name (Bn + En), Time, Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusIndicatorDot(status = status)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = definition.nameBn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "· ${definition.nameEn}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "ওয়াক্ত: $timeBn12 · ${BengaliFormat.number(definition.rakatFard)} রাকাত ফরজ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Status Badge
                StatusBadge(status = status, isJamaat = isJamaat)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons Row: [ আদায় ] [ কাজা ] [ ছুটে গেছে ] [ মুছুন ]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Completed Button (Guarded: disabled for future waqts)
                Button(
                    onClick = { onRecord("COMPLETED", isJamaat, currentNote) },
                    enabled = !isFutureWaqt,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (status == "COMPLETED") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (status == "COMPLETED") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1.1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (isFutureWaqt) "ওয়াক্ত বাকি" else "আদায়",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                // Qada Button
                OutlinedButton(
                    onClick = { onRecord("QADA", false, currentNote) },
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (status == "QADA") SupportAmber else Color.Transparent,
                        contentColor = if (status == "QADA") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = BorderStroke(1.dp, if (status == "QADA") SupportAmber else MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    modifier = Modifier.weight(0.9f)
                ) {
                    Text(
                        text = "কাজা",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                // Missed Button
                OutlinedButton(
                    onClick = { onRecord("MISSED", false, currentNote) },
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (status == "MISSED") DangerRed else Color.Transparent,
                        contentColor = if (status == "MISSED") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = BorderStroke(1.dp, if (status == "MISSED") DangerRed else MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    modifier = Modifier.weight(0.95f)
                ) {
                    Text(
                        text = "ছুটেছে",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                // Note button
                IconButton(
                    onClick = { showNoteDialog = true },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ChatBubbleOutline,
                        contentDescription = "ব্যক্তিগত নোট",
                        tint = if (currentNote.isNotBlank()) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Clear/Undo if recorded
                if (status != "NOT_RECORDED") {
                    IconButton(
                        onClick = onClear,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "রেকর্ড মুছুন",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Future waqt informative indicator
            if (isFutureWaqt && status == "NOT_RECORDED") {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ওয়াক্ত শুরু হয়নি · ওয়াক্ত শুরু হলে আদায় সম্পন্ন করতে পারবেন",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Optional Personal Note Display
            if (currentNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showNoteDialog = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChatBubbleOutline,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "নোট: $currentNote",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "সম্পাদনা",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Jama'ah toggle details (Only if marked as COMPLETED)
            if (status == "COMPLETED") {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "কীভাবে আদায় করেছেন?",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = isJamaat,
                            onClick = { onRecord("COMPLETED", true, currentNote) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Groups,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("জামাতে", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )

                        FilterChip(
                            selected = !isJamaat,
                            onClick = { onRecord("COMPLETED", false, currentNote) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("একাকী", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }
        }
    }

    if (showNoteDialog) {
        var noteDraft by remember { mutableStateOf(currentNote) }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = {
                Text(
                    text = "${definition.nameBn} নামাজের ব্যক্তিগত নোট",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "নামাজের অবস্থা, জামাত, মসজিদে উপস্থিতি বা যেকোনো অনুভূতি লিখে রাখুন:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        placeholder = { Text("যেমন: প্রথম কাতারে জামাতে আদায় করেছি, আলহামদুলিল্লাহ।") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newStatus = if (status == "NOT_RECORDED") "COMPLETED" else status
                        onRecord(newStatus, isJamaat, noteDraft.trim())
                        showNoteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("সংরক্ষণ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }
}

@Composable
private fun StatusIndicatorDot(status: String) {
    val color = when (status) {
        "COMPLETED" -> PrimaryGreen
        "QADA" -> SupportAmber
        "MISSED" -> DangerRed
        else -> MutedText.copy(alpha = 0.4f)
    }
    Box(
        modifier = Modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun StatusBadge(status: String, isJamaat: Boolean) {
    when (status) {
        "COMPLETED" -> {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = PrimaryGreen.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, PrimaryGreen)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isJamaat) "জামাতে আদায়" else "একাকী আদায়",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                }
            }
        }

        "QADA" -> {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SupportAmberLight,
                border = BorderStroke(1.dp, SupportAmber)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        tint = SupportAmber,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "কাজা আদায়",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = SupportAmber
                    )
                }
            }
        }

        "MISSED" -> {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = DangerRed.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "ছুটে গেছে",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = DangerRed,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        else -> {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(
                    text = "রেকর্ড বাকি",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SunnahPrayerRow(
    definition: com.example.services.SunnahDefinition,
    completed: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onToggle(!completed) }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${definition.nameBn} (${BengaliFormat.number(definition.rakat)} রাকাত)",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (completed) FontWeight.Bold else FontWeight.Normal,
                color = if (completed) PrimaryGreen else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = definition.descriptionBn,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Checkbox(
            checked = completed,
            onCheckedChange = { onToggle(it) },
            colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.primary,
                checkmarkColor = MaterialTheme.colorScheme.onPrimary
            )
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 2. HISTORY & ANALYTICS TAB
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun PrayerHistoryAndAnalyticsTab(
    state: DinlipiUiState,
    onSelectDateForEditing: (String) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = সাপ্তাহিক, 1 = মাসিক, 2 = ক্যালেন্ডার

    val weeklySummary = remember(state.prayerRecords, state.sunnahRecords) {
        PrayerAnalyticsService.calculateWeeklySummary(
            baseMillis = System.currentTimeMillis(),
            allRecords = state.prayerRecords,
            allSunnahRecords = state.sunnahRecords
        )
    }

    val currentYearMonth = remember {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.US).apply {
            timeZone = BengaliFormat.dhakaTimeZone
        }
        sdf.format(Date())
    }
    var selectedYearMonth by remember(currentYearMonth) { mutableStateOf(currentYearMonth) }

    val monthlySummary = remember(selectedYearMonth, state.prayerRecords) {
        PrayerAnalyticsService.calculateMonthlySummary(
            yearMonth = selectedYearMonth,
            allRecords = state.prayerRecords
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DinlipiChip(label = "সাপ্তাহিক", selected = subTab == 0, onClick = { subTab = 0 })
                DinlipiChip(label = "মাসিক", selected = subTab == 1, onClick = { subTab = 1 })
                DinlipiChip(label = "ক্যালেন্ডার", selected = subTab == 2, onClick = { subTab = 2 })
            }
        }

        when (subTab) {
            0 -> {
                // Weekly view
                item {
                    WeeklySummaryCard(summary = weeklySummary)
                }

                item {
                    DinlipiSectionHeader(title = "বিগত ৭ দিনের ওয়াক্ত হিসাব")
                }

                items(weeklySummary.dailyOverviews.reversed()) { overview ->
                    DailyHistoryRow(
                        overview = overview,
                        records = state.prayerRecords.filter { it.date == overview.dateKey },
                        onClick = { onSelectDateForEditing(overview.dateKey) }
                    )
                }
            }

            1 -> {
                // Monthly view with month navigation
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    selectedYearMonth = PrayerAnalyticsService.shiftYearMonth(selectedYearMonth, -1)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "পূর্ববর্তী মাস",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = PrayerAnalyticsService.formatYearMonthBn(selectedYearMonth),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = {
                                    selectedYearMonth = PrayerAnalyticsService.shiftYearMonth(selectedYearMonth, 1)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "পরবর্তী মাস",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                item {
                    MonthlySummaryCard(summary = monthlySummary)
                }

                item {
                    PerPrayerBreakdownCard(summary = monthlySummary)
                }
            }

            2 -> {
                // Calendar view
                item {
                    PrayerCalendarViewCard(
                        yearMonth = selectedYearMonth,
                        allRecords = state.prayerRecords,
                        onSelectDate = onSelectDateForEditing,
                        onPreviousMonth = {
                            selectedYearMonth = PrayerAnalyticsService.shiftYearMonth(selectedYearMonth, -1)
                        },
                        onNextMonth = {
                            selectedYearMonth = PrayerAnalyticsService.shiftYearMonth(selectedYearMonth, 1)
                        }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun WeeklySummaryCard(summary: com.example.services.WeeklyPrayerSummary) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "সাপ্তাহিক ফরজ নামাজ ধারাবাহিকতা",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "বিগত ৭ দিনে ৩৫টি ফরজ নামাজের মধ্যে ${BengaliFormat.number(summary.completedCount)}টি আদায়",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Percentage Bar
            LinearProgressIndicator(
                progress = { summary.completionPercentage / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = PrimaryGreen,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "${BengaliFormat.number(summary.completionPercentage)}%",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                    Text("আদায় হার", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column {
                    Text(
                        text = "${BengaliFormat.number(summary.jamaatPercentage)}%",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = SoftGold
                    )
                    Text("জামাত হার", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column {
                    Text(
                        text = BengaliFormat.number(summary.qadaCount),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = SupportAmber
                    )
                    Text("কাজা", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column {
                    Text(
                        text = BengaliFormat.number(summary.missedCount),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = DangerRed
                    )
                    Text("ছুটেছে", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun DailyHistoryRow(
    overview: com.example.services.DayPrayerOverview,
    records: List<PrayerRecordEntity>,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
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
                    text = BengaliFormat.formatReadableDateBn(overview.dateKey),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${BengaliFormat.number(overview.completedCount)}/৫ আদায় · ${BengaliFormat.number(overview.jamaatCount)} জামাতে",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 5 mini badges representing Fajr, Dhuhr, Asr, Maghrib, Isha
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                PrayerAnalyticsService.OBLIGATORY_PRAYERS.forEach { pDef ->
                    val rec = records.find { it.prayerKey == pDef.key }
                    val color = when (rec?.status) {
                        "COMPLETED" -> PrimaryGreen
                        "QADA" -> SupportAmber
                        "MISSED" -> DangerRed
                        else -> MaterialTheme.colorScheme.outline
                    }
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = "সম্পাদনা",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun MonthlySummaryCard(summary: com.example.services.MonthlyPrayerSummary) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "চলতি মাসের ফরজ নামাজ হিসাব",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "মোট ওয়াক্ত: ${BengaliFormat.number(summary.totalPossiblePrayers)}টি · আদায়: ${BengaliFormat.number(summary.totalCompleted)}টি (${BengaliFormat.number(summary.completionPercentage)}%)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            LinearProgressIndicator(
                progress = { summary.completionPercentage / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = PrimaryGreen,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = BengaliFormat.number(summary.totalCompleted),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                    Text("মোট আদায়", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column {
                    Text(
                        text = BengaliFormat.number(summary.totalQada),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = SupportAmber
                    )
                    Text("মোট কাজা", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column {
                    Text(
                        text = BengaliFormat.number(summary.totalMissed),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = DangerRed
                    )
                    Text("মোট ছুটেছে", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun PerPrayerBreakdownCard(summary: com.example.services.MonthlyPrayerSummary) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "ওয়াক্তভিত্তিক আদায়ের পরিসংখ্যান",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            PrayerStatRow(nameBn = "ফজর", count = summary.fajrCompleted, totalDays = summary.totalDays)
            PrayerStatRow(nameBn = "যোহর", count = summary.dhuhrCompleted, totalDays = summary.totalDays)
            PrayerStatRow(nameBn = "আসর", count = summary.asrCompleted, totalDays = summary.totalDays)
            PrayerStatRow(nameBn = "মাগরিব", count = summary.maghribCompleted, totalDays = summary.totalDays)
            PrayerStatRow(nameBn = "ইশা", count = summary.ishaCompleted, totalDays = summary.totalDays)
        }
    }
}

@Composable
private fun PrayerStatRow(nameBn: String, count: Int, totalDays: Int) {
    val percent = if (totalDays > 0) ((count * 100) / totalDays) else 0
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = nameBn, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(
                text = "${BengaliFormat.number(count)}/${BengaliFormat.number(totalDays)} দিন (${BengaliFormat.number(percent)}%)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { percent / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = PrimaryGreen,
            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        )
    }
}

@Composable
private fun PrayerCalendarViewCard(
    yearMonth: String,
    allRecords: List<PrayerRecordEntity>,
    onSelectDate: (String) -> Unit,
    onPreviousMonth: (() -> Unit)? = null,
    onNextMonth: (() -> Unit)? = null
) {
    val daysInMonth = remember(yearMonth) { PrayerAnalyticsService.getDaysInMonth(yearMonth) }
    val leadingEmpty = remember(yearMonth) { PrayerAnalyticsService.getLeadingEmptyDaysInMonth(yearMonth) }
    val monthTitleBn = remember(yearMonth) { PrayerAnalyticsService.formatYearMonthBn(yearMonth) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                        text = "মাসিক ক্যালেন্ডার ওভারভিউ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = monthTitleBn,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("prayer_calendar_month_label")
                    )
                }
                if (onPreviousMonth != null && onNextMonth != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onPreviousMonth,
                            modifier = Modifier.testTag("prayer_calendar_prev_month")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "পূর্ববর্তী মাস",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = onNextMonth,
                            modifier = Modifier.testTag("prayer_calendar_next_month")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "পরবর্তী মাস",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "যেকোনো তারিখে ট্যাপ করে সেই দিনের ওয়াক্ত হিসাব দেখুন বা সম্পাদনা করুন।",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Days Grid
            val weekDayNames = listOf("সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি", "রবি")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                weekDayNames.forEach { w ->
                    Text(
                        text = w,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Calendar dates aligned with the actual first weekday of yearMonth
            val calendarCells: List<Int?> = List(leadingEmpty) { null } + (1..daysInMonth).toList()
            val chunkedRows = calendarCells.chunked(7)
            chunkedRows.forEach { rowCells ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (day in rowCells) {
                        if (day == null) {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                            )
                        } else {
                            val dayStr = if (day < 10) "0$day" else "$day"
                            val dateKey = "$yearMonth-$dayStr"
                            val dayRecords = allRecords.filter { it.date == dateKey }
                            val completedCount = dayRecords.count { it.status == "COMPLETED" }

                            val cellColor = when {
                                completedCount == 5 -> MaterialTheme.colorScheme.primary
                                completedCount in 1..4 -> SupportAmber
                                dayRecords.any { it.status == "MISSED" } -> DangerRed
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            val textColor = when {
                                completedCount == 5 -> MaterialTheme.colorScheme.onPrimary
                                completedCount in 1..4 || dayRecords.any { it.status == "MISSED" } -> Color.White
                                else -> MaterialTheme.colorScheme.onSurface
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(cellColor.copy(alpha = if (completedCount > 0) 0.9f else 0.4f))
                                    .clickable { onSelectDate(dateKey) }
                                    .testTag("prayer_calendar_day_$day"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = BengaliFormat.number(day),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (completedCount == 5) FontWeight.Bold else FontWeight.Normal,
                                    color = textColor
                                )
                            }
                        }
                    }
                    // Fill remaining empty trailing cells in final row
                    for (k in rowCells.size until 7) {
                        Spacer(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(PrimaryGreen))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("৫টি আদায়", style = MaterialTheme.typography.labelSmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(SupportAmber))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("১-৪টি আদায়", style = MaterialTheme.typography.labelSmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(DangerRed))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ছুটেছে", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 3. SETTINGS TAB
// ─────────────────────────────────────────────────────────────────────────────
// 2. AFTER-PRAYER AMAL TAB (নামাজের পরের সুন্নাহ আমল)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun AfterPrayerAmalTab(
    selectedDateKey: String,
    state: DinlipiUiState,
    onToggleAfterPrayerAmal: (date: String, prayerKey: String, amalId: String, completed: Boolean) -> Unit,
    onShowToast: (String) -> Unit
) {
    var selectedPrayerKey by remember {
        mutableStateOf<String>(
            state.prayerSchedule.nextPrayerKey.ifEmpty { "fajr" }
        )
    }

    val verifiedAmals = remember { AfterPrayerAmalService.verifiedAmalList }
    val prayerLogs = remember(selectedDateKey, selectedPrayerKey, state.afterPrayerAmalLogs) {
        state.afterPrayerAmalLogs.filter { it.date == selectedDateKey && it.prayerKey == selectedPrayerKey }
    }
    val completedAmalIds = remember(prayerLogs) {
        prayerLogs.filter { it.completed }.map { it.amalId }.toSet()
    }
    val completedCount = completedAmalIds.size
    val totalCount = verifiedAmals.size

    val prayerNameBn = when (selectedPrayerKey) {
        "fajr" -> "ফজর"
        "dhuhr" -> "যোহর"
        "asr" -> "আসর"
        "maghrib" -> "মাগরিব"
        "isha" -> "এশা"
        else -> "নামাজ"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            DinlipiSectionHeader(title = "নামাজের পরের মাসনূন আমল")
        }

        // Prayer Selection Chips: [ ফজর | যোহর | আসর | মাগরিব | এশা ]
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "ওয়াক্ত নির্বাচন করুন:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val prayers = listOf(
                            "fajr" to "ফজর",
                            "dhuhr" to "যোহর",
                            "asr" to "আসর",
                            "maghrib" to "মাগরিব",
                            "isha" to "এশা"
                        )
                        prayers.forEach { (key, label) ->
                            val isSelected = selectedPrayerKey == key
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedPrayerKey = key },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }
        }

        // Progress Overview Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$prayerNameBn নামাজের আমল অগ্রগতি",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${BengaliFormat.number(completedCount)}/${BengaliFormat.number(totalCount)} টি আমল সম্পন্ন হয়েছে",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { if (totalCount > 0) completedCount.toFloat() / totalCount else 0f },
                            color = PrimaryGreen,
                            trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    if (completedCount < totalCount) {
                        OutlinedButton(
                            onClick = {
                                verifiedAmals.forEach { item ->
                                    if (item.id !in completedAmalIds) {
                                        onToggleAfterPrayerAmal(selectedDateKey, selectedPrayerKey, item.id, true)
                                    }
                                }
                                onShowToast("সব আমল সম্পন্ন হিসেবে চিহ্নিত করা হয়েছে")
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen),
                            border = BorderStroke(1.dp, PrimaryGreen),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("সব সম্পন্ন", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // List of Authentic Hadith Amals
        items(verifiedAmals) { amal ->
            val isDone = amal.id in completedAmalIds
            if (amal.id == "muawwidhat" && (selectedPrayerKey == "fajr" || selectedPrayerKey == "maghrib")) {
                ThreeQulAfterPrayerCard(
                    isDone = isDone,
                    arabicFontStyleId = state.settings.quranArabicFontStyle,
                    prayerNameBn = prayerNameBn,
                    taskCompletionSoundEnabled = state.settings.taskCompletionSoundEnabled,
                    hapticEnabled = state.settings.quizFeedbackHapticEnabled,
                    onToggle = { done ->
                        onToggleAfterPrayerAmal(selectedDateKey, selectedPrayerKey, amal.id, done)
                    },
                    onShowToast = onShowToast
                )
            } else {
                AfterPrayerAmalCard(
                    amal = amal,
                    isDone = isDone,
                    arabicFontStyleId = state.settings.quranArabicFontStyle,
                    onToggle = { done ->
                        onToggleAfterPrayerAmal(selectedDateKey, selectedPrayerKey, amal.id, done)
                    }
                )
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "হাদীস নির্দেশিকা: প্রত্যেক ফরজ নামাজের পর রাসুলুল্লাহ (ﷺ) ও সাহাবায়ে কেরাম এই সকল মাসনূন দোয়া ও তাসবীহ নিয়মিত পাঠ করতেন। এগুলো আল্লাহ তায়ালার নৈকট্য ও অফুরন্ত সওয়াবের মাধ্যম।",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp),
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AfterPrayerAmalCard(
    amal: AfterPrayerAmalItem,
    isDone: Boolean,
    arabicFontStyleId: String = "INDOPAK",
    onToggle: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDone) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isDone) 1.5.dp else 1.dp,
            color = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Title & Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = amal.titleBn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = amal.targetCountLabelBn,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = amal.referenceBn,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Checkbox(
                    checked = isDone,
                    onCheckedChange = { onToggle(it) },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary,
                        checkmarkColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Arabic text (Uthmani / Clear Naskh style, Right-to-Left)
            Text(
                text = amal.arabicText,
                style = arabicTextStyle(
                    fontSize = 22.sp,
                    styleId = arabicFontStyleId,
                    lineHeightMultiplier = 1.95f
                ),
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(8.dp))

            // Pronunciation
            Text(
                text = "উচ্চারণ: ${amal.pronunciationBn}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Meaning
            Text(
                text = "অর্থ: ${amal.meaningBn}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ThreeQulAfterPrayerCard(
    isDone: Boolean,
    arabicFontStyleId: String = "INDOPAK",
    prayerNameBn: String,
    taskCompletionSoundEnabled: Boolean,
    hapticEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var countIkhlas by remember(isDone) { mutableIntStateOf(if (isDone) 3 else 0) }
    var countFalaq by remember(isDone) { mutableIntStateOf(if (isDone) 3 else 0) }
    var countNas by remember(isDone) { mutableIntStateOf(if (isDone) 3 else 0) }

    fun checkAndComplete(newIkhlas: Int, newFalaq: Int, newNas: Int) {
        if (newIkhlas >= 3 && newFalaq >= 3 && newNas >= 3) {
            if (!isDone) {
                onToggle(true)
                AppSoundFeedbackService.playTaskCompletionSound(context, taskCompletionSoundEnabled)
                onShowToast("আলহামদুলিল্লাহ! $prayerNameBn নামাজের ৩ কুল সম্পন্ন হয়েছে")
            }
        }
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDone) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isDone) 1.5.dp else 1.dp,
            color = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("three_qul_fajr_maghrib_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$prayerNameBn নামাজের পর ৩ কুল (৩ বার পাঠের সুন্নাহ)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "৩ বার করে",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "আবু দাউদ: ১৫২৩, ৫০৮২; তিরমিযী: ৩৫৭৫",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Checkbox(
                    checked = isDone,
                    onCheckedChange = { checked ->
                        if (checked) {
                            countIkhlas = 3
                            countFalaq = 3
                            countNas = 3
                            onToggle(true)
                            AppSoundFeedbackService.playTaskCompletionSound(context, taskCompletionSoundEnabled)
                            onShowToast("আলহামদুলিল্লাহ! ৩ কুল সম্পন্ন চিহ্নিত হয়েছে")
                        } else {
                            countIkhlas = 0
                            countFalaq = 0
                            countNas = 0
                            onToggle(false)
                        }
                    },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary,
                        checkmarkColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("three_qul_checkbox")
                )
            }

            Text(
                text = "হাদীস: রাসূলুল্লাহ (ﷺ) উকবা ইবনে আমির (রা.)-কে ফজর ও মাগরিবের পর সূরা ইখলাস, ফালাক ও নাস তিনবার পাঠ করার বিশেষ তাগিদ দিয়েছেন, যা সকল বিপদাপদ থেকে যথেষ্ট হয়।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Render each of the 3 Surahs
            AfterPrayerAmalService.threeQulList.forEach { surah ->
                val currentCount = when (surah.surahNumber) {
                    112 -> countIkhlas
                    113 -> countFalaq
                    114 -> countNas
                    else -> 0
                }
                val isSurahDone = currentCount >= 3

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSurahDone) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("three_qul_surah_${surah.surahNumber}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = surah.titleBn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSurahDone) PrimaryGreen else MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = if (isSurahDone) "✓ সম্পন্ন (${BengaliFormat.number(currentCount)}/৩)" else "${BengaliFormat.number(currentCount)}/৩ বার",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSurahDone) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        // Full Arabic text
                        Text(
                            text = surah.fullArabicText,
                            style = arabicTextStyle(
                                fontSize = 21.sp,
                                styleId = arabicFontStyleId,
                                lineHeightMultiplier = 1.95f
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "উচ্চারণ: ${surah.pronunciationBn}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "অর্থ: ${surah.meaningBn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = {
                                    when (surah.surahNumber) {
                                        112 -> {
                                            if (countIkhlas < 3) countIkhlas++
                                            AppSoundFeedbackService.performHapticTap(context, hapticEnabled)
                                            checkAndComplete(countIkhlas, countFalaq, countNas)
                                        }
                                        113 -> {
                                            if (countFalaq < 3) countFalaq++
                                            AppSoundFeedbackService.performHapticTap(context, hapticEnabled)
                                            checkAndComplete(countIkhlas, countFalaq, countNas)
                                        }
                                        114 -> {
                                            if (countNas < 3) countNas++
                                            AppSoundFeedbackService.performHapticTap(context, hapticEnabled)
                                            checkAndComplete(countIkhlas, countFalaq, countNas)
                                        }
                                    }
                                },
                                enabled = currentCount < 3,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSurahDone) PrimaryGreen else MaterialTheme.colorScheme.primary
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("three_qul_tap_${surah.surahNumber}")
                            ) {
                                Text(if (isSurahDone) "৩ বার পাঠ সম্পন্ন" else "পাঠ করেছি (${BengaliFormat.number(currentCount)}/৩)")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun detectGpsLocation(
    context: Context,
    onUpdateSettings: ((AppSettingsEntity) -> AppSettingsEntity) -> Unit,
    onShowToast: (String) -> Unit
) {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    if (locationManager == null) {
        onShowToast("লোকেশন সার্ভিস পাওয়া যায়নি")
        return
    }
    val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    if (!hasFine && !hasCoarse) {
        onShowToast("লোকেশন অনুমতি দেওয়া হয়নি")
        return
    }

    fun applyDetectedLocation(location: Location) {
        val nearest = PrayerTimesService.findNearestDistrict(location.latitude, location.longitude)
        val isInsideBangladesh = location.latitude in 20.3..26.7 && location.longitude in 88.0..92.8
        onUpdateSettings { current ->
            current.copy(
                districtId = nearest.id,
                useGpsCoordinates = true,
                gpsLatitude = location.latitude,
                gpsLongitude = location.longitude
            )
        }
        val coordsText = String.format(Locale.US, "%.4f, %.4f", location.latitude, location.longitude)
        if (isInsideBangladesh) {
            onShowToast("নির্ভুল GPS অবস্থান (${nearest.nameBn}, $coordsText) নির্ধারণ করা হয়েছে")
        } else {
            onShowToast("নির্ভুল GPS অবস্থান ($coordsText) নির্ধারণ করা হয়েছে")
        }
    }

    val lastKnown = try {
        val candidates = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                addIfNotNull(locationManager.getLastKnownLocation(LocationManager.FUSED_PROVIDER))
            }
            if (hasFine) {
                addIfNotNull(locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER))
            }
            addIfNotNull(locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER))
            addIfNotNull(locationManager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER))
        }
        candidates.maxByOrNull { it.time }
    } catch (_: SecurityException) {
        null
    }

    // Use a fresh cached fix immediately (< 5 min) or try live API 30+ getCurrentLocation when stale/missing.
    val isRecentFix = lastKnown != null && (System.currentTimeMillis() - lastKnown.time) in 0L..(5L * 60_000L)
    if (isRecentFix) {
        applyDetectedLocation(lastKnown)
        return
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val activeProvider = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                runCatching { locationManager.isProviderEnabled(LocationManager.FUSED_PROVIDER) }.getOrDefault(false) ->
                LocationManager.FUSED_PROVIDER
            hasFine && runCatching { locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ->
                LocationManager.GPS_PROVIDER
            runCatching { locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false) ->
                LocationManager.NETWORK_PROVIDER
            else -> null
        }
        if (activeProvider != null) {
            try {
                locationManager.getCurrentLocation(
                    activeProvider,
                    null,
                    ContextCompat.getMainExecutor(context)
                ) { fresh ->
                    when {
                        fresh != null -> applyDetectedLocation(fresh)
                        lastKnown != null -> applyDetectedLocation(lastKnown)
                        else -> onShowToast("বর্তমান অবস্থান পাওয়া যায়নি। ম্যানুয়ালি জেলা নির্বাচন করুন।")
                    }
                }
                return
            } catch (_: SecurityException) {
                // Fall back to lastKnown below.
            } catch (_: Exception) {
                // Fall back to lastKnown below.
            }
        }
    }

    if (lastKnown != null) {
        applyDetectedLocation(lastKnown)
    } else {
        onShowToast("বর্তমান অবস্থান পাওয়া যায়নি। ম্যানুয়ালি জেলা নির্বাচন করুন।")
    }
}

private fun MutableList<Location>.addIfNotNull(loc: Location?) {
    if (loc != null && loc.latitude.isFinite() && loc.longitude.isFinite()) {
        add(loc)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 3. SETTINGS TAB
// ─────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrayerSettingsTab(
    state: DinlipiUiState,
    onSelectDistrict: (districtId: String) -> Unit,
    onUpdateSettings: ((AppSettingsEntity) -> AppSettingsEntity) -> Unit,
    onShowToast: (String) -> Unit
) {
    var showDistrictDialog by remember { mutableStateOf(false) }
    var methodExpanded by remember { mutableStateOf(false) }
    var asrExpanded by remember { mutableStateOf(false) }

    val currentDistrict = PrayerTimesService.getDistrictById(state.settings.districtId)
    val currentMethod = CalculationMethodOption.fromId(state.settings.calculationMethod)
    val currentAsr = AsrJuristicOption.fromId(state.settings.asrMethod)
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fine = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarse = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fine || coarse) {
            detectGpsLocation(context, onUpdateSettings, onShowToast)
        } else {
            onShowToast("লোকেশন অনুমতি দেওয়া হয়নি। ম্যানুয়ালি জেলা নির্বাচন করুন।")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            DinlipiSectionHeader(title = "নামাজের হিসাব ও জেলা সেটিংস")
        }

        // District Selection Card with GPS Auto-Detect
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "অবস্থান ও জেলা",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val schedule = state.prayerSchedule
                        val isGpsActive = schedule.isUsingGpsCoordinates
                        val latDisplay = String.format(Locale.US, "%.4f", schedule.effectiveLatitude)
                        val lonDisplay = String.format(Locale.US, "%.4f", schedule.effectiveLongitude)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isGpsActive) {
                                    schedule.locationLabelBn
                                } else {
                                    "${currentDistrict.nameBn} (${currentDistrict.divisionBn} বিভাগ)"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isGpsActive) {
                                    "GPS স্থানাঙ্ক: $latDisplay, $lonDisplay (নিকটতম জেলা: ${currentDistrict.nameBn})"
                                } else {
                                    "জেলা স্থানাঙ্ক: $latDisplay, $lonDisplay"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                    val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                    if (hasFine || hasCoarse) {
                                        detectGpsLocation(context, onUpdateSettings, onShowToast)
                                    } else {
                                        permissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("অটো", style = MaterialTheme.typography.labelMedium)
                            }

                            Button(
                                onClick = { showDistrictDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("পরিবর্তন", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // Notification & Reminders Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "নামাজ ও আমল রিমাইন্ডার নোটিফিকেশন",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // 1. Prayer start notification
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ওয়াক্ত শুরু নোটিফিকেশন",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "প্রতিটি ফরজ ওয়াক্ত শুরুর সাথে সাথে মৃদু স্মরণ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.settings.prayerNotifEnabled,
                            onCheckedChange = { checked ->
                                onUpdateSettings { it.copy(prayerNotifEnabled = checked) }
                                onShowToast(if (checked) "ওয়াক্ত নোটিফিকেশন চালু করা হয়েছে" else "ওয়াক্ত নোটিফিকেশন বন্ধ করা হয়েছে")
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                    // 2. Prayer preparation notification (15m before)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ওয়াক্তের প্রস্তুতি রিমাইন্ডার (${BengaliFormat.number(state.settings.prayerPrepMinutesBefore)} মিনিট আগে)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "ওয়াক্ত শুরুর পূর্বে ওজু ও প্রস্তুতির জন্য আগাম স্মরণ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.settings.prayerPrepNotifEnabled,
                            onCheckedChange = { checked ->
                                onUpdateSettings { it.copy(prayerPrepNotifEnabled = checked) }
                                onShowToast(if (checked) "প্রস্তুতি রিমাইন্ডার চালু করা হয়েছে" else "প্রস্তুতি রিমাইন্ডার বন্ধ করা হয়েছে")
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                    // 3. Morning Amal Reminder
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "সকালবেলার মাসনূন জিকির ও আমল",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "ফজরের পর বরকতময় সকালের সূচনা ও আমল কর্নার",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.settings.morningAmalNotifEnabled,
                            onCheckedChange = { checked ->
                                onUpdateSettings { it.copy(morningAmalNotifEnabled = checked) }
                                onShowToast(if (checked) "সকালের আমল রিমাইন্ডার চালু করা হয়েছে" else "সকালের আমল রিমাইন্ডার বন্ধ করা হয়েছে")
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                    // 4. Evening Amal Reminder
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "সন্ধ্যাবেলার মাসনূন জিকির ও আমল",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "মাগরিব ও রাতের আমল এবং দিনের সার্বিক পর্যালোচনা",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.settings.eveningAmalNotifEnabled,
                            onCheckedChange = { checked ->
                                onUpdateSettings { it.copy(eveningAmalNotifEnabled = checked) }
                                onShowToast(if (checked) "সন্ধ্যার আমল রিমাইন্ডার চালু করা হয়েছে" else "সন্ধ্যার আমল রিমাইন্ডার বন্ধ করা হয়েছে")
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
        }

        // Calculation Method Dropdown
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "গণনা পদ্ধতি (Calculation Method)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    ExposedDropdownMenuBox(
                        expanded = methodExpanded,
                        onExpandedChange = { methodExpanded = !methodExpanded }
                    ) {
                        OutlinedTextField(
                            value = currentMethod.nameBn,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = methodExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = methodExpanded,
                            onDismissRequest = { methodExpanded = false }
                        ) {
                            CalculationMethodOption.entries.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt.nameBn) },
                                    onClick = {
                                        onUpdateSettings { it.copy(calculationMethod = opt.id) }
                                        methodExpanded = false
                                        onShowToast("হিসাব পদ্ধতি আপডেট হয়েছে")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Asr Juristic Method Dropdown
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "আসরের মাযহাব পদ্ধতি",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    ExposedDropdownMenuBox(
                        expanded = asrExpanded,
                        onExpandedChange = { asrExpanded = !asrExpanded }
                    ) {
                        OutlinedTextField(
                            value = currentAsr.nameBn,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = asrExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = asrExpanded,
                            onDismissRequest = { asrExpanded = false }
                        ) {
                            AsrJuristicOption.entries.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt.nameBn) },
                                    onClick = {
                                        onUpdateSettings { it.copy(asrMethod = opt.id) }
                                        asrExpanded = false
                                        onShowToast("আসর পদ্ধতি আপডেট হয়েছে")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Timezone Note
        item {
            Text(
                text = "সময় অঞ্চল: Asia/Dhaka (UTC+6)। গণনা করা সময় স্থানীয় মসজিদের সাথে কয়েক মিনিট পার্থক্য হতে পারে, কারণ প্রতিটি মসজিদ নিজস্ব জামাত ও আজানের সময় নির্ধারণ করে।",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showDistrictDialog) {
        PrayerDistrictPickerDialog(
            currentDistrictId = state.settings.districtId,
            onSelect = { distId ->
                onSelectDistrict(distId)
                showDistrictDialog = false
                onShowToast("জেলা সফলভাবে পরিবর্তন করা হয়েছে")
            },
            onDismiss = { showDistrictDialog = false }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// DISTRICT PICKER DIALOG (64 Bangladesh Districts)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun PrayerDistrictPickerDialog(
    currentDistrictId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            PrayerTimesService.districts
        } else {
            PrayerTimesService.districts.filter {
                it.nameBn.contains(searchQuery.trim(), ignoreCase = true) ||
                        it.divisionBn.contains(searchQuery.trim(), ignoreCase = true) ||
                        it.id.contains(searchQuery.trim(), ignoreCase = true)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("জেলা নির্বাচন করুন", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("খুঁজুন (যেমন: ঢাকা, সিলেট, খুলনা...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(filtered) { d ->
                        val isSelected = d.id == currentDistrictId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                .clickable { onSelect(d.id) }
                                .padding(vertical = 10.dp, horizontal = 12.dp),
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
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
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

private fun parseDateKeyMillis(dateKey: String): Long {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = BengaliFormat.dhakaTimeZone
    }
    return try {
        sdf.parse(dateKey)?.time ?: System.currentTimeMillis()
    } catch (e: Exception) {
        System.currentTimeMillis()
    }
}

