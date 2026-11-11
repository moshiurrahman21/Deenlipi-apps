package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.config.AppConfig
import com.example.config.BengaliFormat
import com.example.data.PrayerRecordEntity
import com.example.data.TaskEntity
import com.example.services.DailyPrayerSchedule
import com.example.services.PrayerTimesService
import com.example.state.DinlipiUiState
import com.example.ui.components.BalanceScaleCard
import com.example.ui.components.JourneyHeartCard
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
import com.example.ui.theme.SupportAmber
import com.example.ui.theme.SupportAmberLight

import androidx.compose.material.icons.filled.WbSunny
import java.util.Calendar

@Composable
fun HomeScreen(
    state: DinlipiUiState,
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
    onGoToPrayerTracker: () -> Unit = {}
) {
    var showDistrictPicker by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            HomeHeaderBar(
                userName = state.settings.userName,
                todayReadableBn = state.todayReadableBn,
                onBellClick = onBellClick,
                onSettingsClick = onSettingsClick
            )
        }

        // Section A: Reminder Banner (only if something is pending & not dismissed today)
        val pendingItem = state.topPendingItem
        val bannerDismissedToday = state.settings.dismissedBannerDate == state.todayDate
        if (pendingItem != null && !bannerDismissedToday) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_reminder_banner"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SupportAmberLight),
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
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = pendingItem.subtitleBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OffWhite,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = onDismissBannerToday,
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("dismiss_banner_button")
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "আজকের জন্য বন্ধ করুন",
                                    tint = MutedText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = pendingItem.titleBn,
                            style = MaterialTheme.typography.titleMedium,
                            color = DarkText,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = pendingItem.motivationalMessageBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(
                            onClick = { onNavigateToPendingItem(pendingItem.targetTabIndex) },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("এখনই সম্পন্ন করুন →", color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Section B: "আমার আমলের প্রতিফলন" — Visual Balance Scale
        item {
            BalanceScaleCard(
                status = state.balanceScale,
                onSaveDeed = onSaveDeed,
                onDeleteDeed = onDeleteDeed
            )
        }

        // Section C: "অগ্রযাত্রার আলো" — Journey Heart (30-day journey)
        item {
            JourneyHeartCard(
                heartStatus = state.journeyHeart,
                onOpenShareCard = onOpenShareCard
            )
        }

        // Section C2: সকাল ও সন্ধ্যার বরকতময় আমল কর্নার (Morning & Evening Amal Entry Point)
        item {
            MorningEveningAmalHubCard(
                state = state,
                onGoToAmal = { onNavigateToPendingItem(2) }
            )
        }

        // Section D: নামাজের সময় (Prayer Times Card)
        item {
            PrayerTimesHomeCard(
                schedule = state.prayerSchedule,
                prayerRecords = state.prayerRecords,
                todayDate = state.todayDate,
                onOpenDistrictPicker = { showDistrictPicker = true },
                onGoToPrayerTracker = onGoToPrayerTracker
            )
        }

        // Section E: আজকের সারসংক্ষেপ (Compact Today's Summary)
        item {
            TodaySummaryCard(
                state = state,
                onToggleTaskDone = onToggleTaskDone,
                onGoToTasks = onGoToTasks
            )
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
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
private fun HomeHeaderBar(
    userName: String,
    todayReadableBn: String,
    onBellClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Brand Emblem
        Surface(
            color = DeepEmerald,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.size(46.dp)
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

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            val greeting = if (userName.isNotBlank()) {
                "আসসালামু আলাইকুম, ${userName.trim()}"
            } else {
                "আসসালামু আলাইকুম"
            }
            Text(
                text = greeting,
                style = MaterialTheme.typography.titleMedium,
                color = DeepEmerald,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${AppConfig.APP_NAME_BN} · $todayReadableBn",
                style = MaterialTheme.typography.bodySmall,
                color = MutedText
            )
        }

        IconButton(
            onClick = onBellClick,
            modifier = Modifier
                .size(48.dp)
                .testTag("header_bell_button")
        ) {
            Icon(
                imageVector = Icons.Default.NotificationsNone,
                contentDescription = "রিমাইন্ডার পরীক্ষা ও কেন্দ্র",
                tint = DeepEmerald
            )
        }

        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier
                .size(48.dp)
                .testTag("header_settings_button")
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "সেটিংস ও প্রোফাইল",
                tint = DeepEmerald
            )
        }
    }
}

@Composable
private fun MorningEveningAmalHubCard(
    state: DinlipiUiState,
    onGoToAmal: () -> Unit
) {
    val cal = remember { Calendar.getInstance(BengaliFormat.dhakaTimeZone) }
    val hour = cal.get(Calendar.HOUR_OF_DAY)
    val isMorning = hour in 4..13 // 04:00 to 13:59 (Morning to early afternoon)

    val todayDate = state.todayDate
    val fajrDone = state.prayerRecords.any { it.date == todayDate && it.prayerKey == "fajr" && it.status == "COMPLETED" }
    val maghribDone = state.prayerRecords.any { it.date == todayDate && it.prayerKey == "maghrib" && it.status == "COMPLETED" }
    val morningAmalsDone = state.afterPrayerAmalLogs.count { it.date == todayDate && it.prayerKey == "fajr" && it.completed }
    val eveningAmalsDone = state.afterPrayerAmalLogs.count { it.date == todayDate && (it.prayerKey == "maghrib" || it.prayerKey == "isha") && it.completed }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, if (isMorning) PrimaryGreen.copy(alpha = 0.4f) else SoftGold.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isMorning) Icons.Filled.WbSunny else Icons.Filled.AccessTime,
                        contentDescription = null,
                        tint = if (isMorning) SoftGold else PrimaryGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isMorning) "সকালের সূচনা ও বরকতময় আমল" else "সন্ধ্যার মূল্যায়ন ও মাসনূন আমল",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepEmerald
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isMorning) LightGreen else SupportAmberLight
                ) {
                    Text(
                        text = if (isMorning) "সকাল পর্ব" else "সন্ধ্যা পর্ব",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isMorning) PrimaryGreen else SupportAmber,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isMorning)
                    "ফজর নামাজ, সকালের মাসনূন জিকির ও কুরআন পাঠ দিয়ে দিনের বরকতময় সূচনা করুন।"
                else
                    "মাগরিব ও এশার নামাজ, সন্ধ্যার মাসনূন জিকির এবং সারাদিনের আমল আত্মসমালোচনা করুন।",
                style = MaterialTheme.typography.bodySmall,
                color = MutedText
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Badges row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Badge 1: Prayer status
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = OffWhite,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = if (isMorning) "ফজর নামাজ" else "মাগরিব নামাজ",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedText
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        val done = if (isMorning) fajrDone else maghribDone
                        Text(
                            text = if (done) "আদায় সম্পন্ন ✓" else "বাকি আছে",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (done) PrimaryGreen else SupportAmber
                        )
                    }
                }

                // Badge 2: Adhkar status
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = OffWhite,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = if (isMorning) "সকালের জিকির" else "সন্ধ্যার জিকির",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedText
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        val count = if (isMorning) morningAmalsDone else eveningAmalsDone
                        Text(
                            text = if (count > 0) "${BengaliFormat.number(count)} টি সম্পন্ন ✓" else "শুরু করুন",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (count > 0) PrimaryGreen else DeepEmerald
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onGoToAmal,
                border = BorderStroke(1.dp, PrimaryGreen),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isMorning) "সকালের আমল কর্নার খুলুন →" else "সন্ধ্যার আমল ও পর্যালোচনা খুলুন →",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun PrayerTimesHomeCard(
    schedule: DailyPrayerSchedule,
    prayerRecords: List<PrayerRecordEntity> = emptyList(),
    todayDate: String = "",
    onOpenDistrictPicker: () -> Unit,
    onGoToPrayerTracker: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_times_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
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
                Column {
                    Text(
                        text = "নামাজের সময়সূচি",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepEmerald,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${schedule.method.nameBn} · ${schedule.asrJuristic.nameBn}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedText
                    )
                }

                Surface(
                    color = LightGreen,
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
                            tint = PrimaryGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = schedule.district.nameBn,
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepEmerald
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Next Prayer + Live Countdown Banner
            Surface(
                color = DeepEmerald,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "পরবর্তী ওয়াক্ত: ${schedule.nextPrayerNameBn}",
                            style = MaterialTheme.typography.titleMedium,
                            color = SoftGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "সময়: ${schedule.nextPrayerTimeBn12}",
                            style = MaterialTheme.typography.bodySmall,
                            color = OffWhite.copy(alpha = 0.85f)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "বাকি সময়",
                            style = MaterialTheme.typography.labelSmall,
                            color = OffWhite.copy(alpha = 0.75f)
                        )
                        Text(
                            text = BengaliFormat.formatCountdownBn(schedule.countdownSeconds),
                            style = MaterialTheme.typography.titleSmall,
                            color = SoftGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sunrise row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "পাঁচ ওয়াক্ত ফরজ নামাজ",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.WbSunny,
                        contentDescription = null,
                        tint = SoftGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "সূর্যোদয়: ${schedule.sunriseTimeBn12}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedText
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 5 Daily Prayers List
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                schedule.prayers.forEach { prayer ->
                    val bgColor = when {
                        prayer.isNext -> LightGreen
                        else -> OffWhite
                    }
                    val textColor = when {
                        prayer.isNext -> DeepEmerald
                        prayer.isPassed -> MutedText.copy(alpha = 0.65f)
                        else -> DarkText
                    }
                    Surface(
                        color = bgColor,
                        shape = RoundedCornerShape(12.dp),
                        border = if (prayer.isNext) BorderStroke(1.5.dp, PrimaryGreen) else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                prayer.isNext -> PrimaryGreen
                                                prayer.isPassed -> LightGreenBorder
                                                else -> SoftGold
                                            }
                                        )
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = prayer.nameBn,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = textColor,
                                    fontWeight = if (prayer.isNext) FontWeight.Bold else FontWeight.Medium
                                )
                                if (prayer.isNext) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        color = PrimaryGreen,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "পরবর্তী",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OffWhite,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                val existingRecord = prayerRecords.find { it.date == todayDate && it.prayerKey == prayer.key }
                                if (existingRecord != null) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = when (existingRecord.status) {
                                            "COMPLETED" -> PrimaryGreen
                                            "QADA" -> SupportAmber
                                            else -> DangerRed
                                        },
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = when (existingRecord.status) {
                                                "COMPLETED" -> if (existingRecord.isJamaat) "জামাতে" else "আদায়"
                                                "QADA" -> "কাজা"
                                                else -> "ছুটেছে"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CardWhite,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = prayer.timeBn12,
                                style = MaterialTheme.typography.bodyMedium,
                                color = textColor,
                                fontWeight = if (prayer.isNext) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onGoToPrayerTracker,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "নামাজ ট্র্যাকার খুলুন ও ওয়াক্ত রেকর্ড করুন →",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = CardWhite
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = LightGreenBorder)
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = AppConfig.PRAYER_DISCLAIMER,
                style = MaterialTheme.typography.labelSmall,
                color = MutedText
            )
        }
    }
}

@Composable
private fun TodaySummaryCard(
    state: DinlipiUiState,
    onToggleTaskDone: (TaskEntity) -> Unit,
    onGoToTasks: () -> Unit
) {
    // Top 3 important tasks for today (Must Do first)
    val topTasks = state.tasks
        .filter { it.deadline <= state.todayDate || !it.done }
        .sortedWith(
            compareBy<TaskEntity> { it.done }
                .thenBy {
                    when (it.priority) {
                        "MUST_DO" -> 0
                        "SHOULD_DO" -> 1
                        else -> 2
                    }
                }
                .thenBy { it.deadline }
        )
        .take(3)

    val todayRoutineCompleted = state.routineLogs.count { it.date == state.todayDate && it.completed }
    val totalRoutines = state.routines.size
    val routineRatio = if (totalRoutines == 0) 0f else (todayRoutineCompleted.toFloat() / totalRoutines.toFloat()).coerceIn(0f, 1f)

    val todayLogsByHabit = state.habitLogs.filter { it.date == state.todayDate }.associateBy { it.habitId }
    val todayHabitsCompleted = state.habits.count { h ->
        (todayLogsByHabit[h.id]?.count ?: 0) >= h.dailyTarget
    }
    val totalHabits = state.habits.size
    val amalRatio = if (totalHabits == 0) 0f else (todayHabitsCompleted.toFloat() / totalHabits.toFloat()).coerceIn(0f, 1f)

    val nextRoutine = state.routines
        .sortedBy { it.startTime }
        .firstOrNull { it.startTime >= state.currentTime24 }
        ?: state.routines.minByOrNull { it.startTime }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("today_summary_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "আজকের সারসংক্ষেপ",
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepEmerald,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onGoToTasks) {
                    Text("সব দেখুন", color = PrimaryGreen)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Routine & Amal Progress Bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("রুটিন অগ্রগতি", style = MaterialTheme.typography.labelMedium, color = DarkText)
                        Text(
                            "${BengaliFormat.number(todayRoutineCompleted)}/${BengaliFormat.number(totalRoutines)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = PrimaryGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { routineRatio },
                        color = PrimaryGreen,
                        trackColor = LightGreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("আমল অগ্রগতি", style = MaterialTheme.typography.labelMedium, color = DarkText)
                        Text(
                            "${BengaliFormat.number(todayHabitsCompleted)}/${BengaliFormat.number(totalHabits)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = PrimaryGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { amalRatio },
                        color = SoftGold,
                        trackColor = LightGreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Next Scheduled Routine Activity
            Surface(
                color = LightGreen,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    if (nextRoutine != null) {
                        Column {
                            Text(
                                text = "পরবর্তী নির্ধারিত রুটিন: ${nextRoutine.title}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DeepEmerald,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${BengaliFormat.formatTime24ToBn12(nextRoutine.startTime)} – ${BengaliFormat.formatTime24ToBn12(nextRoutine.endTime)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedText
                            )
                        }
                    } else {
                        Text(
                            text = "রুটিন যুক্ত করা হয়নি — 'আমার জীবন' ট্যাব থেকে রুটিন তৈরি করুন",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "আজকের প্রধান ৩টি কাজ",
                style = MaterialTheme.typography.titleSmall,
                color = DeepEmerald,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))

            if (topTasks.isEmpty()) {
                Surface(
                    color = OffWhite,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "আজকের জন্য কোনো কাজ তালিকাভুক্ত নেই। একটি ছোট কাজ যুক্ত করে শুরু করুন!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    topTasks.forEach { task ->
                        Surface(
                            color = OffWhite,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = task.done,
                                    onCheckedChange = { onToggleTaskDone(task) },
                                    colors = CheckboxDefaults.colors(checkedColor = PrimaryGreen)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (task.done) MutedText else DarkText,
                                        textDecoration = if (task.done) TextDecoration.LineThrough else null
                                    )
                                    Text(
                                        text = priorityNameBn(task.priority),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (task.priority == "MUST_DO") SupportAmber else PrimaryGreen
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

fun priorityNameBn(priority: String): String = when (priority) {
    "MUST_DO" -> "অবশ্যই করণীয়"
    "SHOULD_DO" -> "করা উচিত"
    else -> "ঐচ্ছিক"
}

@Composable
fun DistrictSelectorDialog(
    currentDistrictId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("বাংলাদেশের জেলা নির্বাচন করুন", style = MaterialTheme.typography.titleMedium)
        },
        text = {
            LazyColumn(modifier = Modifier.height(360.dp)) {
                items(PrayerTimesService.districts.size) { idx ->
                    val d = PrayerTimesService.districts[idx]
                    val isSelected = d.id == currentDistrictId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(d.id) }
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isSelected) PrimaryGreen else MutedText
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = d.nameBn,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = DarkText
                            )
                            Text(
                                text = "${d.divisionBn} বিভাগ",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedText
                            )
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
