package com.iqra.deenlipi.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.services.CompleteDayPrayerTimeline
import com.iqra.deenlipi.services.IslamicCalendarDayInfo
import com.iqra.deenlipi.services.IslamicCalendarService
import com.iqra.deenlipi.services.PrayerTimelineSlot
import com.iqra.deenlipi.ui.theme.DangerRed
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.SoftGold
import java.util.Calendar

@Composable
fun MonthlyPrayerCalendarDialog(
    settings: AppSettingsEntity,
    onAdjustHijriOffset: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val nowMillis = remember { System.currentTimeMillis() }
    val initCal = remember { Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply { timeInMillis = nowMillis } }

    var displayYear by remember { mutableIntStateOf(initCal.get(Calendar.YEAR)) }
    var displayMonth by remember { mutableIntStateOf(initCal.get(Calendar.MONTH) + 1) } // 1..12
    var selectedDayOfMonth by remember { mutableIntStateOf(initCal.get(Calendar.DAY_OF_MONTH)) }

    val monthDays = remember(displayYear, displayMonth, settings.ramadanHijriDayOffset) {
        IslamicCalendarService.computeMonthDays(
            year = displayYear,
            month1To12 = displayMonth,
            hijriDayOffset = settings.ramadanHijriDayOffset,
            nowMillis = nowMillis
        )
    }

    val clampedSelectedDay = selectedDayOfMonth.coerceIn(1, monthDays.size.coerceAtLeast(1))
    val selectedDayMillis = remember(displayYear, displayMonth, clampedSelectedDay) {
        Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(displayYear, displayMonth - 1, clampedSelectedDay, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    val selectedTimeline = remember(selectedDayMillis, settings) {
        IslamicCalendarService.computeCompleteDayTimeline(
            targetDayMillis = selectedDayMillis,
            settings = settings,
            nowMillis = nowMillis
        )
    }

    val firstOffset = remember(displayYear, displayMonth) {
        IslamicCalendarService.firstDaySaturdayOffset(displayYear, displayMonth)
    }

    val hijriMonthsHeader = remember(monthDays) {
        monthDays.map { "${it.hijri.monthNameBn} ${BengaliFormat.number(it.hijri.hijriYear)}" }
            .distinct()
            .joinToString(" – ")
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("monthly_prayer_calendar_dialog"),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ইসলামিক ও মাসিক নামাজের ক্যালেন্ডার",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${selectedTimeline.locationLabelBn} • ${selectedTimeline.asrJuristicNameBn}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("monthly_calendar_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "বন্ধ করুন",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Month Switcher + Hijri Adjustment
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (displayMonth == 1) {
                                                displayMonth = 12
                                                displayYear--
                                            } else {
                                                displayMonth--
                                            }
                                            selectedDayOfMonth = 1
                                        },
                                        modifier = Modifier.testTag("monthly_calendar_prev_month")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                            contentDescription = "পূর্ববর্তী মাস",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${IslamicCalendarService.gregorianMonthNameBn(displayMonth)}, ${BengaliFormat.number(displayYear)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = hijriMonthsHeader,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            if (displayMonth == 12) {
                                                displayMonth = 1
                                                displayYear++
                                            } else {
                                                displayMonth++
                                            }
                                            selectedDayOfMonth = 1
                                        },
                                        modifier = Modifier.testTag("monthly_calendar_next_month")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = "পরবর্তী মাস",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Weekday headers (Sat..Fri)
                                val weekHeaders = listOf("শনি", "রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র")
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    weekHeaders.forEachIndexed { idx, label ->
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            color = if (idx == 6) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Calendar Grid (6 rows max)
                                val totalCells = firstOffset + monthDays.size
                                val rows = (totalCells + 6) / 7
                                for (r in 0 until rows) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp)
                                    ) {
                                        for (c in 0 until 7) {
                                            val cellIdx = r * 7 + c
                                            val dayIdx = cellIdx - firstOffset
                                            if (dayIdx in monthDays.indices) {
                                                val dayItem = monthDays[dayIdx]
                                                val isSelected = dayItem.gregorianDay == clampedSelectedDay
                                                CalendarDayCell(
                                                    day = dayItem,
                                                    isSelected = isSelected,
                                                    onClick = { selectedDayOfMonth = dayItem.gregorianDay },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            } else {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                                Spacer(modifier = Modifier.height(8.dp))

                                // Hijri Crescent Manual Adjustment Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "হিজরি তারিখ সমন্বয় (চাঁদ দেখা)",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        val offsetSign = when {
                                            settings.ramadanHijriDayOffset > 0 -> "+${BengaliFormat.number(settings.ramadanHijriDayOffset)} দিন"
                                            settings.ramadanHijriDayOffset < 0 -> "${BengaliFormat.number(settings.ramadanHijriDayOffset)} দিন"
                                            else -> "ডিফল্ট (০ দিন)"
                                        }
                                        Text(
                                            text = "বর্তমান সমন্বয়: $offsetSign • ${IslamicCalendarService.HIJRI_MOON_SIGHTING_NOTE_BN}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = { onAdjustHijriOffset(-1) },
                                            enabled = settings.ramadanHijriDayOffset > -2,
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("-১ দিন", style = MaterialTheme.typography.labelSmall)
                                        }
                                        OutlinedButton(
                                            onClick = { onAdjustHijriOffset(1) },
                                            enabled = settings.ramadanHijriDayOffset < 2,
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("+১ দিন", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Selected Day Complete Header & Schedule
                    item {
                        SelectedDayPrayerScheduleCard(timeline = selectedTimeline)
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: IslamicCalendarDayInfo,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        day.isToday -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val fgColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        day.isToday -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }
    val subColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .padding(2.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(vertical = 6.dp)
            .testTag("calendar_day_${day.gregorianDay}"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = BengaliFormat.number(day.gregorianDay),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (isSelected || day.isToday) FontWeight.Bold else FontWeight.Medium,
                color = fgColor
            )
            Text(
                text = BengaliFormat.number(day.hijri.hijriDay),
                style = MaterialTheme.typography.labelSmall,
                color = subColor
            )
        }
    }
}

@Composable
private fun SelectedDayPrayerScheduleCard(
    timeline: CompleteDayPrayerTimeline
) {
    val day = timeline.calendarDay
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Date Identity Banner
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DeepEmerald),
            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "${day.hijri.formattedBn} (${day.hijri.arabicYearFormatted})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = SoftGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${day.bengali.formattedBn}  •  ${day.dayOfWeekBn}, ${day.gregorianFormattedBn}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.WbSunny,
                            contentDescription = null,
                            tint = SoftGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "সূর্যোদয়: ${timeline.sunriseTimeBn12}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Text(
                        text = "সূর্যাস্ত: ${timeline.sunsetTimeBn12}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        // Category A: Fard
        PrayerCategorySectionCard(
            title = "ক. ফরজ নামাজের ওয়াক্ত",
            badgeText = "৫ ওয়াক্ত",
            isForbidden = false,
            slots = timeline.fardPrayers
        )

        // Category B: Nafl
        PrayerCategorySectionCard(
            title = "খ. নফল ইবাদতের উপযুক্ত সময়",
            badgeText = "নফল",
            isForbidden = false,
            slots = timeline.naflTimes
        )

        // Category C: Forbidden
        PrayerCategorySectionCard(
            title = "গ. নিষিদ্ধ নামাজের সময়",
            badgeText = "সতর্কতা",
            isForbidden = true,
            slots = timeline.forbiddenTimes,
            footerNote = IslamicCalendarService.FORBIDDEN_TIMES_REFERENCE_BN
        )
    }
}

@Composable
private fun PrayerCategorySectionCard(
    title: String,
    badgeText: String,
    isForbidden: Boolean,
    slots: List<PrayerTimelineSlot>,
    footerNote: String? = null
) {
    val containerColor = if (isForbidden) {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val borderColor = if (isForbidden) {
        MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.outline
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isForbidden) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isForbidden) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = if (isForbidden) {
                        MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    }
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isForbidden) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            slots.forEachIndexed { idx, slot ->
                if (idx > 0) {
                    HorizontalDivider(
                        color = borderColor.copy(alpha = 0.4f),
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = slot.nameBn,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (slot.isActiveNow || slot.isNext) FontWeight.Bold else FontWeight.Medium,
                            color = if (isForbidden) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                        if (slot.fiqhNoteBn.isNotBlank()) {
                            Text(
                                text = slot.fiqhNoteBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isForbidden || slot.category.name == "NAFL") slot.rangeLabelBn else slot.timeLabelBn,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isForbidden) DangerRed else MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (!footerNote.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = footerNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
