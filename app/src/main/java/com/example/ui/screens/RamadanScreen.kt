package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.config.BengaliFormat
import com.example.data.RamadanDayLogEntity
import com.example.services.HijriDateInfo
import com.example.services.InspirationQuote
import com.example.services.PrayerTimesService
import com.example.services.RamadanOverallStats
import com.example.services.RamadanScheduleSummary
import com.example.services.RamadanService
import com.example.state.DinlipiUiState
import com.example.state.RamadanChecklistField
import com.example.ui.dialogs.ShareCardDialog
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SupportAmber
import com.example.ui.theme.arabicTextStyle
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RamadanScreen(
    state: DinlipiUiState,
    ramadanLogs: List<RamadanDayLogEntity>,
    ramadanStats: RamadanOverallStats,
    onToggleRamadanMode: (Boolean) -> Unit,
    onAdjustHijriOffset: (Int) -> Unit,
    onToggleField: (dateKey: String, field: RamadanChecklistField, dayNo: Int?) -> Unit,
    onSetTaraweehRakat: (dateKey: String, rakat: Int, dayNo: Int?) -> Unit,
    onSetJuzCompleted: (dateKey: String, juz: Int, dayNo: Int?) -> Unit,
    onOpenQuranReader: () -> Unit,
    onSelectDistrict: ((String) -> Unit)? = null,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showShareDialog by remember { mutableStateOf(false) }
    var shareInitialQuote by remember { mutableStateOf<InspirationQuote?>(null) }
    var showDistrictDialog by remember { mutableStateOf(false) }
    var currentDistrictId by remember(state.settings.districtId) { mutableStateOf(state.settings.districtId) }
    var taraweehTarget by remember { mutableIntStateOf(20) }

    val calendarInfo: HijriDateInfo = state.ramadanCalendar
        ?: RamadanService.computeRamadanCalendarInfo(System.currentTimeMillis(), state.settings.ramadanHijriDayOffset)
    val schedule: RamadanScheduleSummary = state.ramadanSchedule
        ?: RamadanService.computeScheduleSummary(System.currentTimeMillis(), state.settings)
    val todayLog = ramadanLogs.firstOrNull { it.dateKey == state.todayDate }
        ?: RamadanDayLogEntity(
            dateKey = state.todayDate,
            ramadanDayNumber = calendarInfo.ramadanDay
        )
    val arabicStyle = arabicTextStyle(
        fontSize = 22.sp,
        styleId = state.settings.quranArabicFontStyle
    )

    // Compute the full 30-day Ramadan schedule for the selected district
    val full30Days = remember(
        currentDistrictId,
        state.settings.ramadanHijriDayOffset,
        state.settings.calculationMethod,
        state.settings.asrMethod
    ) {
        RamadanService.compute30DayRamadanSchedule(
            settings = state.settings,
            districtIdOverride = currentDistrictId,
            nowMillis = System.currentTimeMillis()
        )
    }

    val timetableListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "রমজান বিশেষ মোড",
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
                        modifier = Modifier.testTag("ramadan_share_card_top_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "রমজান কার্ড শেয়ার করুন",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Switch(
                        checked = state.settings.ramadanModeEnabled,
                        onCheckedChange = onToggleRamadanMode,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("ramadan_mode_switch")
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Tab Row: Today's Worship vs 30-Day Timetable
            TabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ramadan_tab_row"),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            text = "আজকের রোজা ও আমল",
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    modifier = Modifier.testTag("ramadan_tab_today")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            text = "৩০ দিনের সময়সূচি",
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    modifier = Modifier.testTag("ramadan_tab_calendar")
                )
            }

            if (selectedTab == 0) {
                // TAB 0: TODAY'S FASTING & WORSHIP
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .testTag("ramadan_lazy_list"),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    // 1. Live Sehri & Iftar Countdown Hero Card
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ramadan_countdown_card")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        val badgeText = if (calendarInfo.ramadanDay != null) {
                                            "পবিত্র রমজান · দিন ${BengaliFormat.number(calendarInfo.ramadanDay)}"
                                        } else {
                                            "রমজান প্রস্তুতি ও নফল সিয়াম"
                                        }
                                        Text(
                                            text = badgeText,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                    Text(
                                        text = schedule.locationLabelBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (calendarInfo.isLastTenNights) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Surface(
                                        color = SupportAmber.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, SupportAmber.copy(alpha = 0.4f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("ramadan_qadr_banner")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.NightsStay,
                                                contentDescription = null,
                                                tint = SupportAmber,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (calendarInfo.isOddNightQadrCandidate) {
                                                    "শেষ দশকের বেজোড় রাত — লাইলাতুল কদরের বিশেষ ইবাদত ও ক্ষমা প্রার্থনার রাত"
                                                } else {
                                                    "রমজানের শেষ দশক (নাজাত) — ইতিকাফ, কিয়ামুল লাইল ও তিলাওয়াত বাড়িয়ে দিন"
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = schedule.phase.titleBn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = schedule.countdownTextBn,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { schedule.fastingProgressFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "সেহরির শেষ (ফজর)",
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
                                                text = "সতর্কতা: ${schedule.sehriCautionTimeBn12}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SupportAmber
                                            )
                                        }
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "ইফতারের সময় (মাগরিব)",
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
                                                text = "আগামী ফজর: ${schedule.tomorrowSehriTimeBn12}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Moon sighting adjustment (+/- 2 days)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "চাঁদ দেখা সমন্বয়: ${BengaliFormat.number(state.settings.ramadanHijriDayOffset)} দিন",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = { onAdjustHijriOffset(-1) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.testTag("ramadan_offset_minus")
                                        ) {
                                            Text("-১ দিন", style = MaterialTheme.typography.labelSmall)
                                        }
                                        OutlinedButton(
                                            onClick = { onAdjustHijriOffset(1) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.testTag("ramadan_offset_plus")
                                        ) {
                                            Text("+১ দিন", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Share Today's Schedule Card Button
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
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ramadan_share_today_schedule_btn"),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "আজকের সেহরি ও ইফতার কার্ড শেয়ার করুন",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // 2. Today's Fasting & Worship Checklist
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ramadan_today_checklist_card")
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "আজকের রমজান আমল (${state.todayReadableBn})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                RamadanCheckRow(
                                    label = "আজ রোজা রাখা হয়েছে (সিয়াম)",
                                    checked = todayLog.fastingCompleted,
                                    testTag = "ramadan_check_fasting",
                                    onClick = { onToggleField(state.todayDate, RamadanChecklistField.FASTING, calendarInfo.ramadanDay) }
                                )
                                RamadanCheckRow(
                                    label = "সাহরী গ্রহণ করা হয়েছে",
                                    checked = todayLog.sehriHad,
                                    testTag = "ramadan_check_sehri",
                                    onClick = { onToggleField(state.todayDate, RamadanChecklistField.SEHRI, calendarInfo.ramadanDay) }
                                )
                                RamadanCheckRow(
                                    label = "ইফতার ও সুন্নাহ দোয়া সম্পন্ন",
                                    checked = todayLog.iftarSupplicated,
                                    testTag = "ramadan_check_iftar",
                                    onClick = { onToggleField(state.todayDate, RamadanChecklistField.IFTAR_DUA, calendarInfo.ramadanDay) }
                                )
                                RamadanCheckRow(
                                    label = "তাহাজ্জুদ / শেষ রাতের দোয়া",
                                    checked = todayLog.tahajjudDone,
                                    testTag = "ramadan_check_tahajjud",
                                    onClick = { onToggleField(state.todayDate, RamadanChecklistField.TAHAJJUD, calendarInfo.ramadanDay) }
                                )
                                RamadanCheckRow(
                                    label = "আজকের রমজান সদকা / কল্যাণ",
                                    checked = todayLog.charityDone,
                                    testTag = "ramadan_check_charity",
                                    onClick = { onToggleField(state.todayDate, RamadanChecklistField.CHARITY, calendarInfo.ramadanDay) }
                                )
                            }
                        }
                    }

                    // 3. Inclusive Taraweeh Counter Hub
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ramadan_taraweeh_card")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "সালাতুত তারাবিহ (রাকাত ট্র্যাকার)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "ব্যক্তিগত লক্ষ্য: ${BengaliFormat.number(taraweehTarget)} রাকাত",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "${BengaliFormat.number(todayLog.taraweehRakat)}/${BengaliFormat.number(taraweehTarget)} রাকাত",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { (todayLog.taraweehRakat.toFloat() / taraweehTarget).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Target Selection Chips (8 or 20)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "লক্ষ্য:",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FilterChip(
                                        selected = taraweehTarget == 8,
                                        onClick = { taraweehTarget = 8 },
                                        label = { Text("৮ রাকাত") },
                                        modifier = Modifier.testTag("ramadan_taraweeh_target_8")
                                    )
                                    FilterChip(
                                        selected = taraweehTarget == 20,
                                        onClick = { taraweehTarget = 20 },
                                        label = { Text("২০ রাকাত") },
                                        modifier = Modifier.testTag("ramadan_taraweeh_target_20")
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // +2 increment & -2 decrement buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            onSetTaraweehRakat(
                                                state.todayDate,
                                                (todayLog.taraweehRakat + 2).coerceAtMost(40),
                                                calendarInfo.ramadanDay
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("ramadan_taraweeh_plus2"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "+২ রাকাত আদায় করেছি",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            onSetTaraweehRakat(
                                                state.todayDate,
                                                (todayLog.taraweehRakat - 2).coerceAtLeast(0),
                                                calendarInfo.ramadanDay
                                            )
                                        },
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("ramadan_taraweeh_minus2"),
                                        enabled = todayLog.taraweehRakat > 0
                                    ) {
                                        Text("−২", fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Presets (0, 8, 12, 20)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(0, 8, 12, 20).forEach { preset ->
                                        FilterChip(
                                            selected = todayLog.taraweehRakat == preset,
                                            onClick = { onSetTaraweehRakat(state.todayDate, preset, calendarInfo.ramadanDay) },
                                            label = { Text(if (preset == 0) "রিসেট (০)" else "${BengaliFormat.number(preset)} রাকাত") },
                                            modifier = Modifier.testTag("ramadan_taraweeh_preset_$preset")
                                        )
                                    }
                                }

                                // 4-Rakat Istirahah / Break Reminder
                                if (todayLog.taraweehRakat > 0 && todayLog.taraweehRakat % 4 == 0 && todayLog.taraweehRakat < taraweehTarget) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Surface(
                                        color = SoftGold.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("ramadan_taraweeh_pause_card")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "৪ রাকাত সমাপ্ত — সংক্ষিপ্ত বিরতি (ইস্তিরাহাত)",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "তারাবিহের প্রতি ৪ রাকাত পর কিছুক্ষণ বিশ্রাম নেওয়া এবং তাসবীহ, তাহলীল ও দোয়া করা মুস্তাহাব। এটি ব্যক্তিগত বিশ্রামের সময়; হাদিসে নির্দিষ্ট কোনো সমবেত দোয়া নেই।",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "প্রস্তাবিত তাসবীহ: 'সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আজিম' অথবা 'আস্তাগফিরুল্লাহ' পাঠ করুন।",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "তারাবিহ ব্যক্তিগত নফল/সুন্নাহ ইবাদত। নির্ভরযোগ্য উলামায়ে কেরামের মধ্যে ৮ বা ২০ রাকাত—উভয় আমলই প্রচলিত ও সম্মানিত।",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // 4. Quran Khatam Tracker
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ramadan_khatam_card")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "রমজান কুরআন খতম পরিকল্পনা (৩০ পারা)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "দৈনিক প্রস্তাবিত লক্ষ্য: ~${BengaliFormat.number(ramadanStats.recommendedDailyAyahsForKhatam)} আয়াত",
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
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { ramadanStats.khatamProgressFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                onSetJuzCompleted(
                                                    state.todayDate,
                                                    (todayLog.quranJuzCompleted - 1).coerceAtLeast(0),
                                                    calendarInfo.ramadanDay
                                                )
                                            },
                                            modifier = Modifier.testTag("ramadan_juz_minus")
                                        ) {
                                            Icon(Icons.Default.Remove, contentDescription = "পারা কমান")
                                        }
                                        Text(
                                            text = "আজ: ${BengaliFormat.number(todayLog.quranJuzCompleted)} পারা",
                                            style = MaterialTheme.typography.bodyMedium,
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
                                            modifier = Modifier.testTag("ramadan_juz_plus")
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = "পারা বাড়ান")
                                        }
                                    }
                                    Button(
                                        onClick = onOpenQuranReader,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier.testTag("ramadan_open_quran_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("তিলাওয়াত", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    // 5. Overall Ramadan Summary Stats
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ramadan_stats_card")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "রমজান সামগ্রিক অগ্রগতি",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RamadanStatTile(
                                        label = "রোজা",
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
                    }

                    // 6. Verified Ramadan Duas & Primary Hadith References
                    item {
                        Text(
                            text = "প্রামাণ্য রমজান দোয়া ও দিকনির্দেশনা",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    items(RamadanService.verifiedRamadanGuidance, key = { it.id }) { guide ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ramadan_guide_${guide.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = guide.titleBn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = guide.arabicText,
                                    style = arabicStyle,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "উচ্চারণ: ${guide.pronunciationBn}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = guide.meaningOrNoteBn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "সূত্র: ${guide.referenceBn} · ${guide.hadithGradingBn}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // 7. Advisories & Ethical Disclaimer
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ramadan_disclaimer_card")
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = RamadanService.RAMADAN_SEHRI_ADVISORY_BN,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = RamadanService.RAMADAN_TRACKING_DISCLAIMER_BN,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                // TAB 1: 30-DAY RAMADAN TIMETABLE
                LazyColumn(
                    state = timetableListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .testTag("ramadan_timetable_lazy_list"),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    // 1. District Selection & Jump Controls
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ramadan_timetable_district_card")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                val districtObj = PrayerTimesService.getDistrictById(currentDistrictId)
                                val districtName = districtObj?.nameBn ?: "ঢাকা"

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "৩০ দিনের সেহরি ও ইফতার ক্যালেন্ডার",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "নির্বাচিত জেলা: $districtName (${districtObj?.divisionBn ?: ""} বিভাগ)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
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
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("জেলা পরিবর্তন", style = MaterialTheme.typography.labelSmall)
                                    }
                                }

                                // Quick Jump to Today's Fast
                                val todayIndex = full30Days.indexOfFirst { it.isToday }
                                if (todayIndex >= 0) {
                                    Button(
                                        onClick = {
                                            coroutineScope.launch {
                                                timetableListState.animateScrollToItem((todayIndex + 2).coerceAtLeast(0))
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("ramadan_jump_to_today_btn"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.primary
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Today,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "আজকের রোজা (${BengaliFormat.number(todayIndex + 1)}ম দিন)-এ যান",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "হিসাব মান: ইসলামিক ইউনিভার্সিটি, করাচি (ফজর ১৮°, ইশা ১৮° — ইসলামিক ফাউন্ডেশন বাংলাদেশ মান অনুরূপ) · হানাফি মাযহাব · সেহরি সতর্কতা: ৫ মিনিট পূর্বে সমাপ্তি।",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 2. Table Column Headers
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "রমজান",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(0.9f)
                                )
                                Text(
                                    text = "তারিখ ও বার",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1.3f)
                                )
                                Text(
                                    text = "সেহরি শেষ",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1.0f)
                                )
                                Text(
                                    text = "ইফতার",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(0.9f)
                                )
                            }
                        }
                    }

                    // 3. 30 Timetable Rows
                    items(full30Days, key = { it.ramadanDay }) { day ->
                        val isToday = day.isToday
                        Surface(
                            color = if (isToday) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else if (day.isLastTenNights) SupportAmber.copy(alpha = 0.08f)
                            else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(10.dp),
                            border = if (isToday) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                            else if (day.isLastTenNights) BorderStroke(1.dp, SupportAmber.copy(alpha = 0.35f))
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
                                Column(modifier = Modifier.weight(0.9f)) {
                                    Text(
                                        text = "${BengaliFormat.number(day.ramadanDay)} রমজান",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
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
                                            text = "কদর সম্ভাব্য",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SupportAmber
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1.3f)) {
                                    Text(
                                        text = day.englishDateFormattedBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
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
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "সতর্ক: ${day.sehriCautionTimeBn12}",
                                        style = MaterialTheme.typography.labelSmall,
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

                    // 4. Timetable Explanatory Advisory Footer
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ramadan_timetable_footer_card")
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "সময়সূচি সংক্রান্ত প্রামাণ্য জ্ঞাতব্য:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "১. সুবহে সাদিক (ফজর ওয়াক্ত শুরু)-এর সাথে সাথেই সেহরির সময় শেষ হয়। সতর্কতার খাতিরে ফজরের আজানের অন্তত ৫ মিনিট পূর্বে সেহরি শেষ করার পরামর্শ দেওয়া হয়েছে।\n২. সূর্যাস্তের সঙ্গে সঙ্গেই মাগরিব ওয়াক্ত শুরু এবং ইফতারের নির্ধারিত সময়।\n৩. স্থানীয় চাঁদ দেখা ও জেলাভিত্তিক মসজিদের সময়সূচির সাথে সমন্বয় করে নিতে পারেন।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // District Selector Dialog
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

    // Share Card Studio Dialog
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
private fun RamadanCheckRow(
    label: String,
    checked: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = if (checked) "সম্পন্ন" else "বাকি",
                tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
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
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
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
