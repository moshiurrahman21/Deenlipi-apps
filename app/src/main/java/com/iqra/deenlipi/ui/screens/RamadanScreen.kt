package com.iqra.deenlipi.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.RamadanDayLogEntity
import com.iqra.deenlipi.services.HijriDateInfo
import com.iqra.deenlipi.services.InspirationQuote
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.RamadanOverallStats
import com.iqra.deenlipi.services.RamadanScheduleSummary
import com.iqra.deenlipi.services.RamadanService
import com.iqra.deenlipi.services.SampleDataFeature
import com.iqra.deenlipi.services.UpcomingRamadanCountdown
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.state.RamadanChecklistField
import com.iqra.deenlipi.ui.components.SampleDataFeatureBanner
import com.iqra.deenlipi.ui.dialogs.ShareCardDialog
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.ui.theme.SupportAmber
import com.iqra.deenlipi.ui.theme.arabicTextStyle
import kotlinx.coroutines.launch

/**
 * Quiet-luxury, minimalist Ramadan Mode screen.
 * Designed for instant readability: crisp hero countdown, Bento worship tiles,
 * visual Taraweeh bead tracker, collapsible verified Duas, and airy 30-day timetable.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RamadanScreen(
    state: DeenlipiUiState,
    ramadanLogs: List<RamadanDayLogEntity>,
    ramadanStats: RamadanOverallStats,
    onToggleRamadanMode: (Boolean) -> Unit,
    onAdjustHijriOffset: (Int) -> Unit,
    onToggleField: (dateKey: String, field: RamadanChecklistField, dayNo: Int?) -> Unit,
    onSetTaraweehRakat: (dateKey: String, rakat: Int, dayNo: Int?) -> Unit,
    onSetJuzCompleted: (dateKey: String, juz: Int, dayNo: Int?) -> Unit,
    onOpenQuranReader: () -> Unit,
    onSelectDistrict: ((String) -> Unit)? = null,
    onBack: () -> Unit,
    hasSampleData: Boolean = false,
    sampleRecordCount: Int = 0,
    onLoadSampleData: () -> Unit = {},
    onClearSampleData: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showShareDialog by remember { mutableStateOf(false) }
    var shareInitialQuote by remember { mutableStateOf<InspirationQuote?>(null) }
    var showDistrictDialog by remember { mutableStateOf(false) }
    var currentDistrictId by remember(state.settings.districtId) { mutableStateOf(state.settings.districtId) }
    var taraweehTarget by remember { mutableIntStateOf(20) }
    var expandedGuideId by remember { mutableStateOf<String?>(null) }

    val nowMillis = remember(state.todayDate, state.currentTime24) { System.currentTimeMillis() }
    val calendarInfo: HijriDateInfo = state.ramadanCalendar
        ?: RamadanService.computeRamadanCalendarInfo(nowMillis, state.settings.ramadanHijriDayOffset)
    val upcomingCountdown: UpcomingRamadanCountdown = remember(
        state.todayDate,
        state.settings.ramadanHijriDayOffset
    ) {
        RamadanService.computeUpcomingRamadanCountdown(
            nowMillis = nowMillis,
            hijriDayOffset = state.settings.ramadanHijriDayOffset
        )
    }
    val schedule: RamadanScheduleSummary = state.ramadanSchedule
        ?: RamadanService.computeScheduleSummary(nowMillis, state.settings)
    val todayLog = ramadanLogs.firstOrNull { it.dateKey == state.todayDate }
        ?: RamadanDayLogEntity(
            dateKey = state.todayDate,
            ramadanDayNumber = calendarInfo.ramadanDay
        )
    val arabicStyle = arabicTextStyle(
        fontSize = 20.sp,
        styleId = state.settings.quranArabicFontStyle
    )

    val full30Days = remember(
        currentDistrictId,
        state.settings.ramadanHijriDayOffset,
        state.settings.calculationMethod,
        state.settings.asrMethod
    ) {
        RamadanService.compute30DayRamadanSchedule(
            settings = state.settings,
            districtIdOverride = currentDistrictId,
            nowMillis = nowMillis
        )
    }

    val timetableListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                title = {
                    Column {
                        Text(
                            text = "মাহে রমজান",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = calendarInfo.formattedBn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("ramadan_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "ফিরে যান"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            shareInitialQuote = if (!upcomingCountdown.isCurrentlyRamadan) {
                                RamadanService.createRamadanCountdownQuote(
                                    countdown = upcomingCountdown,
                                    districtNameBn = schedule.locationLabelBn,
                                    todayHijriFormattedBn = calendarInfo.formattedBn
                                )
                            } else {
                                RamadanService.createTodaySehriIftarQuote(
                                    districtNameBn = schedule.locationLabelBn,
                                    ramadanDay = calendarInfo.ramadanDay,
                                    dateFormattedBn = BengaliFormat.formatReadableDateBn(state.todayDate),
                                    sehriEndsTimeBn = schedule.sehriEndsTimeBn12,
                                    iftarTimeBn = schedule.iftarTimeBn12
                                )
                            }
                            showShareDialog = true
                        },
                        modifier = Modifier.testTag("ramadan_share_card_top_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "রমজান কার্ড শেয়ার",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Switch(
                        checked = state.settings.ramadanModeEnabled,
                        onCheckedChange = onToggleRamadanMode,
                        modifier = Modifier
                            .scale(0.82f)
                            .padding(end = 6.dp)
                            .testTag("ramadan_mode_switch")
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Sleek Minimalist Segmented Pill Switcher
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("ramadan_tab_row")
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val tabs = listOf(
                        Triple(0, "আজকের আমল", "ramadan_tab_today"),
                        Triple(1, "৩০ দিনের সূচি", "ramadan_tab_calendar")
                    )
                    tabs.forEach { (idx, title, tag) ->
                        val active = selectedTab == idx
                        Surface(
                            color = if (active) MaterialTheme.colorScheme.surface else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                            shadowElevation = if (active) 1.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedTab = idx }
                                .testTag(tag)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            val isRamadanEmpty = ramadanLogs.isEmpty()
            if (hasSampleData || isRamadanEmpty) {
                SampleDataFeatureBanner(
                    feature = SampleDataFeature.RAMADAN,
                    hasSampleData = hasSampleData,
                    isFeatureEmpty = isRamadanEmpty,
                    sampleRecordCount = sampleRecordCount,
                    onLoadSampleData = onLoadSampleData,
                    onClearSampleData = onClearSampleData,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .testTag("ramadan_lazy_list"),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
                ) {
                    // 1. Minimalist Luxury Hero Card
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.42f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ramadan_countdown_card")
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(DeepEmerald, Color(0xFF0A4939), Color(0xFF0E6049))
                                            )
                                        )
                                ) {
                                    // Subtle geometric halo ornament in top-end corner
                                    Canvas(
                                        modifier = Modifier
                                            .matchParentSize()
                                    ) {
                                        val r = size.minDimension * 0.65f
                                        drawCircle(
                                            color = SoftGold.copy(alpha = 0.08f),
                                            radius = r,
                                            center = Offset(size.width * 0.92f, size.height * 0.12f),
                                            style = Stroke(width = 1.2.dp.toPx())
                                        )
                                        drawCircle(
                                            color = SoftGold.copy(alpha = 0.05f),
                                            radius = r * 0.62f,
                                            center = Offset(size.width * 0.92f, size.height * 0.12f),
                                            style = Stroke(width = 1.dp.toPx())
                                        )
                                    }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                color = SoftGold.copy(alpha = 0.18f),
                                                shape = RoundedCornerShape(50),
                                                border = BorderStroke(0.8.dp, SoftGold.copy(alpha = 0.42f))
                                            ) {
                                                val badgeText = if (calendarInfo.ramadanDay != null) {
                                                    "${BengaliFormat.number(calendarInfo.ramadanDay)} রমজান"
                                                } else {
                                                    "রমজান কাউন্টডাউন"
                                                }
                                                Text(
                                                    text = badgeText,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SoftGold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                            Text(
                                                text = schedule.locationLabelBn,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.85f)
                                            )
                                        }

                                        if (!upcomingCountdown.isCurrentlyRamadan) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("ramadan_days_remaining_banner"),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(verticalAlignment = Alignment.Bottom) {
                                                        Text(
                                                            text = BengaliFormat.number(upcomingCountdown.daysRemaining),
                                                            style = MaterialTheme.typography.displaySmall,
                                                            fontWeight = FontWeight.Black,
                                                            color = SoftGold
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = "দিন বাকি",
                                                            style = MaterialTheme.typography.titleMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.White,
                                                            modifier = Modifier.padding(bottom = 5.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = "সম্ভাব্য শুরু: ${upcomingCountdown.expectedStartFormattedBn}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.White.copy(alpha = 0.78f)
                                                    )
                                                }

                                                Surface(
                                                    onClick = {
                                                        shareInitialQuote = RamadanService.createRamadanCountdownQuote(
                                                            countdown = upcomingCountdown,
                                                            districtNameBn = schedule.locationLabelBn,
                                                            todayHijriFormattedBn = calendarInfo.formattedBn
                                                        )
                                                        showShareDialog = true
                                                    },
                                                    color = SoftGold,
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier.testTag("ramadan_share_countdown_btn")
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Share,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                        Text(
                                                            text = "শেয়ার",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        if (calendarInfo.isLastTenNights) {
                                            Surface(
                                                color = SoftGold.copy(alpha = 0.16f),
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(0.8.dp, SoftGold.copy(alpha = 0.4f)),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("ramadan_qadr_banner")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.NightsStay,
                                                        contentDescription = null,
                                                        tint = SoftGold,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = if (calendarInfo.isOddNightQadrCandidate) {
                                                            "শেষ দশকের বেজোড় রাত · লাইলাতুল কদরের সন্ধান"
                                                        } else {
                                                            "রমজানের শেষ দশক · নাজাত ও কিয়ামুল লাইল"
                                                        },
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Bottom
                                        ) {
                                            Column {
                                                Text(
                                                    text = schedule.phase.titleBn,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.75f)
                                                )
                                                Text(
                                                    text = schedule.countdownTextBn,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }

                                        LinearProgressIndicator(
                                            progress = { schedule.fastingProgressFraction },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(4.dp)),
                                            color = SoftGold,
                                            trackColor = Color.White.copy(alpha = 0.16f)
                                        )
                                    }
                                }

                                // Clean Minimalist Twin Sehri / Iftar Row + Utility Strip
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text(
                                                    text = "সেহরির শেষ",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = schedule.sehriEndsTimeBn12,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "সতর্কতা ${schedule.sehriCautionTimeBn12}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SupportAmber
                                                )
                                            }
                                        }
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text(
                                                    text = "ইফতার",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = schedule.iftarTimeBn12,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "পরবর্তী ${schedule.tomorrowSehriTimeBn12}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "চাঁদ: ${BengaliFormat.number(state.settings.ramadanHijriDayOffset)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Surface(
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable { onAdjustHijriOffset(-1) }
                                                    .testTag("ramadan_offset_minus")
                                            ) {
                                                Text(
                                                    text = "-১",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                                )
                                            }
                                            Surface(
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable { onAdjustHijriOffset(1) }
                                                    .testTag("ramadan_offset_plus")
                                            ) {
                                                Text(
                                                    text = "+১",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                                )
                                            }
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                val todayQuote = RamadanService.createTodaySehriIftarQuote(
                                                    districtNameBn = schedule.locationLabelBn,
                                                    ramadanDay = calendarInfo.ramadanDay,
                                                    dateFormattedBn = BengaliFormat.formatReadableDateBn(state.todayDate),
                                                    sehriEndsTimeBn = schedule.sehriEndsTimeBn12,
                                                    iftarTimeBn = schedule.iftarTimeBn12
                                                )
                                                shareInitialQuote = todayQuote
                                                showShareDialog = true
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("ramadan_share_today_schedule_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Share,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = "সময়সূচি শেয়ার",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Clean 3-Metric Progress Bento Strip
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ramadan_stats_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RamadanStatTile(
                                    label = "সিয়াম",
                                    value = "${BengaliFormat.number(ramadanStats.totalFastedDays)} দিন",
                                    modifier = Modifier.weight(1f)
                                )
                                RamadanStatTile(
                                    label = "তারাবিহ",
                                    value = "${BengaliFormat.number(ramadanStats.totalTaraweehRakat)} রাকাত",
                                    modifier = Modifier.weight(1f)
                                )
                                RamadanStatTile(
                                    label = "সদকা",
                                    value = "${BengaliFormat.number(ramadanStats.totalCharityDays)} দিন",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 3. Minimalist 2-Column Tactile Checklist Grid
                    item {
                        val checklistItems = listOf(
                            Triple("সিয়াম (রোজা)", todayLog.fastingCompleted, "ramadan_check_fasting" to RamadanChecklistField.FASTING),
                            Triple("সাহরী", todayLog.sehriHad, "ramadan_check_sehri" to RamadanChecklistField.SEHRI),
                            Triple("ইফতার দোয়া", todayLog.iftarSupplicated, "ramadan_check_iftar" to RamadanChecklistField.IFTAR_DUA),
                            Triple("তাহাজ্জুদ", todayLog.tahajjudDone, "ramadan_check_tahajjud" to RamadanChecklistField.TAHAJJUD),
                            Triple("দান-সদকা", todayLog.charityDone, "ramadan_check_charity" to RamadanChecklistField.CHARITY)
                        )
                        val doneCount = checklistItems.count { it.second }

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ramadan_today_checklist_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "আজকের আমল",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = "${BengaliFormat.number(doneCount)}/${BengaliFormat.number(checklistItems.size)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    maxItemsInEachRow = 2,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    checklistItems.forEach { (title, checked, tagPair) ->
                                        RamadanCheckPill(
                                            label = title,
                                            checked = checked,
                                            testTag = tagPair.first,
                                            onClick = { onToggleField(state.todayDate, tagPair.second, calendarInfo.ramadanDay) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Visual Bead-Track Taraweeh Hub
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ramadan_taraweeh_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "সালাতুত তারাবিহ",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${BengaliFormat.number(todayLog.taraweehRakat)} / ${BengaliFormat.number(taraweehTarget)} রাকাত",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    // Compact Target Toggle Pills
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Row(modifier = Modifier.padding(3.dp)) {
                                            listOf(8 to "৮", 20 to "২০").forEach { (targetVal, label) ->
                                                val chosen = taraweehTarget == targetVal
                                                Surface(
                                                    color = if (chosen) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                    shape = RoundedCornerShape(50),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(50))
                                                        .clickable { taraweehTarget = targetVal }
                                                        .testTag("ramadan_taraweeh_target_$targetVal")
                                                ) {
                                                    Text(
                                                        text = label,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (chosen) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Visual 2-rakat capsule track (intuitively shows progress without clutter)
                                val pairSegments = taraweehTarget / 2
                                val filledPairs = (todayLog.taraweehRakat / 2).coerceIn(0, pairSegments)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    repeat(pairSegments) { idx ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(7.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(
                                                    if (idx < filledPairs) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.surfaceVariant
                                                    }
                                                )
                                        )
                                    }
                                }

                                // +2 / -2 Controls
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            onSetTaraweehRakat(
                                                state.todayDate,
                                                (todayLog.taraweehRakat + 2).coerceAtMost(40),
                                                calendarInfo.ramadanDay
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .testTag("ramadan_taraweeh_plus2")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("+২ রাকাত", fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            onSetTaraweehRakat(
                                                state.todayDate,
                                                (todayLog.taraweehRakat - 2).coerceAtLeast(0),
                                                calendarInfo.ramadanDay
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .height(42.dp)
                                            .testTag("ramadan_taraweeh_minus2"),
                                        enabled = todayLog.taraweehRakat > 0
                                    ) {
                                        Text("−২", fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Subtle Presets Strip
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(0, 8, 12, 20).forEach { preset ->
                                        val isCurr = todayLog.taraweehRakat == preset
                                        Surface(
                                            color = if (isCurr) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(50))
                                                .clickable { onSetTaraweehRakat(state.todayDate, preset, calendarInfo.ramadanDay) }
                                                .testTag("ramadan_taraweeh_preset_$preset")
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(vertical = 5.dp)
                                            ) {
                                                Text(
                                                    text = if (preset == 0) "০" else "${BengaliFormat.number(preset)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (isCurr) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isCurr) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                // Concise Istirahah Pause Note after every 4 rakats
                                if (todayLog.taraweehRakat > 0 && todayLog.taraweehRakat % 4 == 0 && todayLog.taraweehRakat < taraweehTarget) {
                                    Surface(
                                        color = SoftGold.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(0.8.dp, SoftGold.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("ramadan_taraweeh_pause_card")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "ইস্তিরাহাত — ৪ রাকাত পর সংক্ষিপ্ত বিরতি",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "বিশ্রাম ও নীরব জিকির: সুবহানাল্লাহি ওয়া বিহামদিহি · আসতাগফিরুল্লাহ",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 5. Minimalist Quran Khatam Tracker
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ramadan_khatam_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "কুরআন খতম (৩০ পারা)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "দৈনিক লক্ষ্য ~${BengaliFormat.number(ramadanStats.recommendedDailyAyahsForKhatam)} আয়াত",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "${BengaliFormat.number(ramadanStats.totalJuzCompleted)}/৩০ পারা",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                LinearProgressIndicator(
                                    progress = { ramadanStats.khatamProgressFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                onSetJuzCompleted(
                                                    state.todayDate,
                                                    (todayLog.quranJuzCompleted - 1).coerceAtLeast(0),
                                                    calendarInfo.ramadanDay
                                                )
                                            },
                                            modifier = Modifier.size(34.dp).testTag("ramadan_juz_minus")
                                        ) {
                                            Icon(Icons.Default.Remove, contentDescription = "পারা কমান", modifier = Modifier.size(18.dp))
                                        }
                                        Text(
                                            text = "আজ ${BengaliFormat.number(todayLog.quranJuzCompleted)} পারা",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        IconButton(
                                            onClick = {
                                                onSetJuzCompleted(
                                                    state.todayDate,
                                                    (todayLog.quranJuzCompleted + 1).coerceAtMost(30),
                                                    calendarInfo.ramadanDay
                                                )
                                            },
                                            modifier = Modifier.size(34.dp).testTag("ramadan_juz_plus")
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = "পারা বাড়ান", modifier = Modifier.size(18.dp))
                                        }
                                    }

                                    Button(
                                        onClick = onOpenQuranReader,
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        modifier = Modifier.testTag("ramadan_open_quran_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("তিলাওয়াত", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    // 6. Clean Collapsible Accordion Duas (Zero Text Walls!)
                    item {
                        Text(
                            text = "মাসনূন দোয়া (ট্যাপ করে দেখুন)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    items(RamadanService.verifiedRamadanGuidance, key = { it.id }) { guide ->
                        val isExpanded = expandedGuideId == guide.id
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedGuideId = if (isExpanded) null else guide.id }
                                .testTag("ramadan_guide_${guide.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = guide.titleBn,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = guide.referenceBn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                AnimatedVisibility(visible = isExpanded) {
                                    Column(
                                        modifier = Modifier.padding(top = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                                        Text(
                                            text = QuranService.formatArabicForHafeziDisplay(
                                                guide.arabicText,
                                                state.settings.quranArabicFontStyle
                                            ),
                                            style = arabicStyle,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Text(
                                            text = guide.pronunciationBn,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = guide.meaningOrNoteBn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 7. Compact Single Advisory Chip
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ramadan_disclaimer_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "ফজরের ৫ মি. আগে সেহরি শেষ করুন · স্থানীয় চাঁদ দেখা অনুযায়ী তারিখ সমন্বয় করুন।",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                // TAB 1: CLEAN AIRY 30-DAY TIMETABLE
                LazyColumn(
                    state = timetableListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .testTag("ramadan_timetable_lazy_list"),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ramadan_timetable_district_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val districtObj = PrayerTimesService.getDistrictById(currentDistrictId)
                                val districtName = districtObj?.nameBn ?: "ঢাকা"

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "৩০ দিনের সময়সূচি",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "$districtName · করাচি মান · হানাফি",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = { showDistrictDialog = true },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("ramadan_district_selector_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(districtName, style = MaterialTheme.typography.labelSmall)
                                    }
                                }

                                val todayIndex = full30Days.indexOfFirst { it.isToday }
                                if (todayIndex >= 0) {
                                    Surface(
                                        onClick = {
                                            coroutineScope.launch {
                                                timetableListState.animateScrollToItem((todayIndex + 2).coerceAtLeast(0))
                                            }
                                        },
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("ramadan_jump_to_today_btn")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Today,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "আজকের দিন (${BengaliFormat.number(todayIndex + 1)} রমজান)",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "দিন",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(0.85f)
                            )
                            Text(
                                text = "তারিখ",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1.25f)
                            )
                            Text(
                                text = "সেহরি",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1.0f)
                            )
                            Text(
                                text = "ইফতার",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.9f)
                            )
                        }
                    }

                    items(full30Days, key = { it.ramadanDay }) { day ->
                        val isToday = day.isToday
                        Surface(
                            color = if (isToday) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            border = if (isToday) BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                            else if (day.isOddNightCandidate) BorderStroke(0.8.dp, SoftGold.copy(alpha = 0.45f))
                            else BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag(if (isToday) "ramadan_timetable_today_row" else "ramadan_timetable_row_${day.ramadanDay}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(0.85f)) {
                                    Text(
                                        text = "${BengaliFormat.number(day.ramadanDay)} রম.",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isToday) {
                                        Text(
                                            text = "আজ",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    } else if (day.isOddNightCandidate) {
                                        Text(
                                            text = "কদর",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SupportAmber
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1.25f)) {
                                    Text(
                                        text = day.englishDateFormattedBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (day.isPassed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = day.dayOfWeekBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Column(modifier = Modifier.weight(1.0f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = day.sehriEndsTimeBn12,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "সতর্ক ${day.sehriCautionTimeBn12}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = SupportAmber
                                    )
                                }

                                Text(
                                    text = day.iftarTimeBn12,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(0.9f)
                                )
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ramadan_timetable_footer_card")
                        ) {
                            Text(
                                text = "ফজরের ৫ মি. পূর্বে সতর্কতামূলক সেহরি সমাপ্তি · সূর্যাস্তের সাথেই ইফতার। স্থানীয় মসজিদের সময়সূচির সাথে মিলিয়ে নিন।",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDistrictDialog) {
        DistrictSelectorDialog(
            currentDistrictId = currentDistrictId,
            onSelect = { selectedId ->
                currentDistrictId = selectedId
                onSelectDistrict?.invoke(selectedId)
                showDistrictDialog = false
            },
            onDismiss = { showDistrictDialog = false }
        )
    }

    if (showShareDialog) {
        ShareCardDialog(
            initialQuote = shareInitialQuote,
            onDismiss = {
                showShareDialog = false
                shareInitialQuote = null
            }
        )
    }
}

@Composable
private fun RamadanCheckPill(
    label: String,
    checked: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        shape = RoundedCornerShape(12.dp),
        border = if (checked) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)) else null,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 4.dp)
            )
            Icon(
                imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = if (checked) "সম্পন্ন" else "বাকি",
                tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun RamadanStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
