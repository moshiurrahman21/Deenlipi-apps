package com.iqra.deenlipi.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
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
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.launch
import com.iqra.deenlipi.services.PrayerAutoSilentConfig
import com.iqra.deenlipi.services.PrayerAutoSilentService
import com.iqra.deenlipi.ui.components.DeenlipiTimePickerField
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.iqra.deenlipi.data.AfterPrayerAmalLogEntity
import com.iqra.deenlipi.services.AfterPrayerAmalItem
import com.iqra.deenlipi.services.AfterPrayerAmalService
import com.iqra.deenlipi.services.AppSoundFeedbackService
import com.iqra.deenlipi.services.ThreeQulItem
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.PrayerRecordEntity
import com.iqra.deenlipi.data.SunnahRecordEntity
import com.iqra.deenlipi.services.AsrJuristicOption
import com.iqra.deenlipi.services.BangladeshDistrict
import com.iqra.deenlipi.services.CalculationMethodOption
import com.iqra.deenlipi.services.MasnunDuaItem
import com.iqra.deenlipi.services.PrayerAnalyticsService
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.services.SampleDataFeature
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.components.DeenlipiCard
import com.iqra.deenlipi.ui.components.DeenlipiChip
import com.iqra.deenlipi.ui.components.DeenlipiEmptyState
import com.iqra.deenlipi.ui.components.DeenlipiSectionHeader
import com.iqra.deenlipi.ui.components.SampleDataFeatureBanner
import com.iqra.deenlipi.ui.theme.CardWhite
import com.iqra.deenlipi.ui.theme.DangerRed
import com.iqra.deenlipi.ui.theme.DarkText
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.LightGreen
import com.iqra.deenlipi.ui.theme.LightGreenBorder
import com.iqra.deenlipi.ui.theme.MutedText
import com.iqra.deenlipi.ui.theme.OffWhite
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.ui.theme.arabicTextStyle
import com.iqra.deenlipi.ui.theme.SupportAmber
import com.iqra.deenlipi.ui.theme.SupportAmberLight
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PrayerTrackerScreen(
    state: DeenlipiUiState,
    selectedSubTab: Int = 0,
    onSelectSubTab: (Int) -> Unit = {},
    favoriteDuaIds: Set<String> = emptySet(),
    initialAdhkarPeriod: String = "MORNING",
    onRecordPrayer: (date: String, prayerKey: String, status: String, isJamaat: Boolean, note: String) -> Unit,
    onClearPrayerRecord: (date: String, prayerKey: String) -> Unit,
    onToggleSunnah: (date: String, sunnahKey: String, completed: Boolean) -> Unit,
    onToggleAfterPrayerAmal: (date: String, prayerKey: String, amalId: String, completed: Boolean) -> Unit,
    onToggleMorningEveningAdhkar: (date: String, period: String, adhkarId: String, completed: Boolean) -> Unit = { _, _, _, _ -> },
    onToggleFavoriteDua: (String) -> Unit = {},
    onAddDuaToAmal: (dua: MasnunDuaItem, dailyTarget: Int, updateIfExists: Boolean) -> Unit = { _, _, _ -> },
    onSelectDistrict: (districtId: String) -> Unit,
    onUpdateSettings: ((AppSettingsEntity) -> AppSettingsEntity) -> Unit,
    onShowToast: (String) -> Unit,
    hasSampleData: Boolean = false,
    sampleRecordCount: Int = 0,
    onLoadSampleData: () -> Unit = {},
    onClearSampleData: () -> Unit = {},
    onImmersiveSubpageChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var activeIbadatFullPage by rememberSaveable { mutableStateOf<Int?>(null) } // null: হাব, 1: সকাল-সন্ধ্যা ও আমল, 2: মাসনুন দোয়া, 0: ওয়াক্ত ট্র্যাকার

    LaunchedEffect(activeIbadatFullPage) {
        onImmersiveSubpageChange(activeIbadatFullPage != null)
    }
    DisposableEffect(Unit) {
        onDispose { onImmersiveSubpageChange(false) }
    }
    BackHandler(enabled = activeIbadatFullPage != null) {
        activeIbadatFullPage = null
    }
    var selectedDateKey by rememberSaveable { mutableStateOf(state.todayDate) }
    var activeAdhkarPeriod by rememberSaveable(initialAdhkarPeriod) { mutableStateOf(initialAdhkarPeriod) }
    val pagerState = rememberPagerState(
        initialPage = selectedSubTab.coerceIn(0, 2),
        pageCount = { 3 }
    )
    val tabRowState = rememberLazyListState()

    LaunchedEffect(selectedSubTab) {
        val target = selectedSubTab.coerceIn(0, 2)
        if (pagerState.currentPage != target) {
            pagerState.scrollToPage(target)
        }
    }
    LaunchedEffect(pagerState.currentPage) {
        onSelectSubTab(pagerState.currentPage)
        runCatching { tabRowState.animateScrollToItem(pagerState.currentPage) }
    }

    var showDistrictDialog by remember { mutableStateOf(false) }
    var showHistoryModal by remember { mutableStateOf(false) }
    var showSettingsModal by remember { mutableStateOf(false) }
    var showAutoSilentDialog by rememberSaveable { mutableStateOf(false) }
    var autoSilentConfig by remember { mutableStateOf(PrayerAutoSilentService.getConfig(context)) }

    fun selectTab(index: Int) {
        val clamped = index.coerceIn(0, 2)
        onSelectSubTab(clamped)
        coroutineScope.launch {
            pagerState.animateScrollToPage(clamped)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("prayer_tracker_screen")
    ) {
        // Hide "ইবাদত ও সালাত" TopBar completely when inside any subpage (clean immersive experience)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = if (activeIbadatFullPage == null) 1.dp else 0.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (activeIbadatFullPage == null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ইবাদত ও সালাত",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "ওয়াক্ত ট্র্যাকার · নামাজের আমল · দোয়া ও জিকির",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (autoSilentConfig.enabled || autoSilentConfig.isCurrentlySilencedByApp) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        autoSilentConfig = PrayerAutoSilentService.getConfig(context)
                                        showAutoSilentDialog = true
                                    }
                                    .testTag("prayer_auto_silent_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = androidx.compose.ui.res.painterResource(com.iqra.deenlipi.R.drawable.ic_deenlipi_auto_silent_modern),
                                        contentDescription = "নামাজে অটো-সাইলেন্ট",
                                        tint = if (autoSilentConfig.enabled || autoSilentConfig.isCurrentlySilencedByApp) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .clickable { showHistoryModal = true }
                                    .testTag("prayer_history_icon_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = "ইতিহাস ও পরিসংখ্যান",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .clickable { showSettingsModal = true }
                                    .testTag("prayer_settings_icon_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "নামাজের সময় ও সেটিংস",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    val pageTitle = when (activeIbadatFullPage) {
                        1 -> "সকাল-সন্ধ্যা ও আমল"
                        2 -> "মাসনূন দোয়া"
                        else -> "ওয়াক্ত ট্র্যাকার"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = { activeIbadatFullPage = null },
                            modifier = Modifier.testTag("ibadat_subpage_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                        }
                        Text(
                            text = pageTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Clean Full-Page Interactive Ibadat Hub vs Dedicated Full-Screen Pages
        if (activeIbadatFullPage == null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("ibadat_swipe_pager"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val hubItems = listOf(
                    Triple(1, "সকাল-সন্ধ্যা ও আমল", "সহিহ হাদিসের সকাল-সন্ধ্যা ও নামাজের পরের আমল"),
                    Triple(2, "মাসনুন দোয়া", "দৈনন্দিন প্রামাণ্য দোয়া ও জিকির"),
                    Triple(0, "ওয়াক্ত ট্র্যাকার", "৫ ওয়াক্ত ফরজ, সুন্নাহ ও দৈনিক হিসাব")
                )
                hubItems.forEach { (pageId, titleBn, subtitleBn) ->
                    Surface(
                        onClick = { activeIbadatFullPage = pageId },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("prayer_tab_$pageId")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (pageId) {
                                        1 -> Icons.Default.WbSunny
                                        2 -> Icons.Default.AutoAwesome
                                        else -> Icons.Default.CheckCircle
                                    },
                                    contentDescription = titleBn,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = titleBn,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = subtitleBn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (activeIbadatFullPage) {
                    0 -> PrayerDailyTrackerTab(
                        selectedDateKey = selectedDateKey,
                        onSelectDate = { selectedDateKey = it },
                        state = state,
                        onRecordPrayer = onRecordPrayer,
                        onClearPrayerRecord = onClearPrayerRecord,
                        onToggleSunnah = onToggleSunnah,
                        onOpenDistrictPicker = { showDistrictDialog = true },
                        onGoToAfterPrayerAmal = {
                            activeAdhkarPeriod = "AFTER_PRAYER"
                            activeIbadatFullPage = 1
                        },
                        hasSampleData = hasSampleData,
                        sampleRecordCount = sampleRecordCount,
                        onLoadSampleData = onLoadSampleData,
                        onClearSampleData = onClearSampleData
                    )

                    1 -> MorningEveningAdhkarScreen(
                        initialPeriod = activeAdhkarPeriod,
                        todayDate = state.todayDate,
                        adhkarLogs = state.morningEveningAdhkarLogs,
                        arabicFontStyleId = state.settings.quranArabicFontStyle,
                        onToggleAdhkar = onToggleMorningEveningAdhkar,
                        embeddedMode = true
                    )

                    else -> MasnunDuaScreen(
                        favoriteDuaIds = favoriteDuaIds,
                        habits = state.habits,
                        arabicFontStyleId = state.settings.quranArabicFontStyle,
                        onToggleFavorite = onToggleFavoriteDua,
                        onAddDuaToAmal = onAddDuaToAmal,
                        embeddedMode = true,
                        hasSampleData = hasSampleData,
                        sampleRecordCount = sampleRecordCount,
                        onLoadSampleData = onLoadSampleData,
                        onClearSampleData = onClearSampleData
                    )
                }
            }
        }
    }

    if (showAutoSilentDialog) {
        PrayerAutoSilentPage(
            settings = state.settings,
            initialConfig = autoSilentConfig,
            onDismiss = { showAutoSilentDialog = false },
            onConfigUpdated = { updated ->
                autoSilentConfig = updated
            },
            onShowToast = onShowToast
        )
    }

    if (showHistoryModal) {
        Dialog(
            onDismissRequest = { showHistoryModal = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize().navigationBarsPadding(),
                color = MaterialTheme.colorScheme.background
            ) {
                Scaffold(
                    contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                    topBar = {
                        TopAppBar(
                            windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                            title = {
                                Text(
                                    text = "ইতিহাস ও পরিসংখ্যান",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            navigationIcon = {
                                IconButton(
                                    onClick = { showHistoryModal = false },
                                    modifier = Modifier.testTag("prayer_history_close_btn")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "বন্ধ করুন")
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                        )
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        PrayerHistoryAndAnalyticsTab(
                            state = state,
                            onSelectDateForEditing = { dateKey ->
                                selectedDateKey = dateKey
                                showHistoryModal = false
                                selectTab(0)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showSettingsModal) {
        Dialog(
            onDismissRequest = { showSettingsModal = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize().navigationBarsPadding(),
                color = MaterialTheme.colorScheme.background
            ) {
                Scaffold(
                    contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                    topBar = {
                        TopAppBar(
                            windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                            title = {
                                Text(
                                    text = "নামাজের সময় ও সেটিংস",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            navigationIcon = {
                                IconButton(
                                    onClick = { showSettingsModal = false },
                                    modifier = Modifier.testTag("prayer_settings_close_btn")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "বন্ধ করুন")
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                        )
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        PrayerSettingsTab(
                            state = state,
                            onSelectDistrict = onSelectDistrict,
                            onUpdateSettings = onUpdateSettings,
                            onShowToast = onShowToast
                        )
                    }
                }
            }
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
    state: DeenlipiUiState,
    onRecordPrayer: (date: String, prayerKey: String, status: String, isJamaat: Boolean, note: String) -> Unit,
    onClearPrayerRecord: (date: String, prayerKey: String) -> Unit,
    onToggleSunnah: (date: String, sunnahKey: String, completed: Boolean) -> Unit,
    onOpenDistrictPicker: () -> Unit,
    onGoToAfterPrayerAmal: () -> Unit = {},
    hasSampleData: Boolean = false,
    sampleRecordCount: Int = 0,
    onLoadSampleData: () -> Unit = {},
    onClearSampleData: () -> Unit = {}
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
            .padding(horizontal = 16.dp)
            .testTag("prayer_daily_tracker_list"),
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

        // Section: 5 Obligatory Prayers (Clean Minimalist Muslim Day Style)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "পাঁচ ওয়াক্ত ফরজ নামাজ",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "${BengaliFormat.number(dayOverview.completedCount)} / ৫ আদায় সম্পন্ন",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        val isFutureDate = selectedDateKey > state.todayDate
        if (isFutureDate) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("prayer_future_date_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "আগামী দিনের সময়সূচি — ওয়াক্ত হলে নামাজ রেকর্ড করতে পারবেন",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(PrayerAnalyticsService.OBLIGATORY_PRAYERS) { def ->
            val prayerTime = targetDaySchedule.prayers.find { it.key == def.key }
            val existingRecord = state.prayerRecords.find { it.date == selectedDateKey && it.prayerKey == def.key }

            ObligatoryPrayerCard(
                definition = def,
                timeBn12 = prayerTime?.timeBn12 ?: "--:--",
                record = existingRecord,
                isToday = (selectedDateKey == state.todayDate),
                isFutureDate = isFutureDate,
                prayerEpochMillis = prayerTime?.epochMillis,
                onRecord = { status, isJamaat, note ->
                    onRecordPrayer(selectedDateKey, def.key, status, isJamaat, note)
                },
                onClear = {
                    onClearPrayerRecord(selectedDateKey, def.key)
                }
            )
        }

        val isPrayerDataEmpty = state.prayerRecords.isEmpty() &&
            state.sunnahRecords.isEmpty() &&
            state.afterPrayerAmalLogs.isEmpty()
        if (hasSampleData || isPrayerDataEmpty) {
            item(key = "prayer_sample_data_banner") {
                SampleDataFeatureBanner(
                    feature = SampleDataFeature.PRAYER_IBADAT,
                    hasSampleData = hasSampleData,
                    isFeatureEmpty = isPrayerDataEmpty,
                    sampleRecordCount = sampleRecordCount,
                    onLoadSampleData = onLoadSampleData,
                    onClearSampleData = onClearSampleData
                )
            }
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
                                    enabled = !isFutureDate,
                                    onToggle = { checked ->
                                        if (!isFutureDate) {
                                            onToggleSunnah(selectedDateKey, sDef.key, checked)
                                        }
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

        // Section: Clean Post-Prayer Amal Shortcut (Muslim Day Minimalist Style)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onGoToAfterPrayerAmal() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "📿", fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "নামাজের পরের সুন্নতি আমল",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "আয়াতুল কুরসি, তসবিহে ফাতেমি ও ৩ কুল",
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

    Surface(
        shape = RoundedCornerShape(99.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    val prev = BengaliFormat.dateKeyForOffsetDays(-1, parseDateKeyMillis(selectedDateKey))
                    onSelectDate(prev)
                },
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "পূর্ববর্তী দিন",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clickable(enabled = !isToday) { onSelectDate(todayDateKey) }
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = if (isToday) "আজ · $readableDateBn" else readableDateBn,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!isToday) {
                    Text(
                        text = "(আজ)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            IconButton(
                onClick = {
                    val next = BengaliFormat.dateKeyForOffsetDays(1, parseDateKeyMillis(selectedDateKey))
                    onSelectDate(next)
                },
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "পরবর্তী দিন",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun LiveWaqtCountdownBanner(
    schedule: com.iqra.deenlipi.services.DailyPrayerSchedule,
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
    dayOverview: com.iqra.deenlipi.services.DayPrayerOverview,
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
    definition: com.iqra.deenlipi.services.PrayerDefinition,
    timeBn12: String,
    record: PrayerRecordEntity?,
    isToday: Boolean = false,
    isFutureDate: Boolean = false,
    prayerEpochMillis: Long? = null,
    onRecord: (status: String, isJamaat: Boolean, note: String) -> Unit,
    onClear: () -> Unit
) {
    val status = record?.status ?: "NOT_RECORDED"
    val isJamaat = record?.isJamaat ?: false
    val currentNote = record?.note ?: ""
    var showNoteDialog by remember { mutableStateOf(false) }

    val now = System.currentTimeMillis()
    // Strict prayer logging guard: block ALL actions (Completed, Qada, Missed, Note) for future dates or upcoming waqts today
    val isFutureWaqt = isToday && prayerEpochMillis != null && now < prayerEpochMillis
    val isFutureLocked = isFutureDate || isFutureWaqt

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = when (status) {
                "COMPLETED" -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                "QADA" -> SupportAmber.copy(alpha = 0.12f)
                "MISSED" -> DangerRed.copy(alpha = 0.09f)
                else -> if (isFutureLocked) {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                } else {
                    MaterialTheme.colorScheme.surface
                }
            }
        ),
        border = BorderStroke(
            width = if (status == "COMPLETED") 1.4.dp else 1.dp,
            color = when (status) {
                "COMPLETED" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                "QADA" -> SupportAmber.copy(alpha = 0.75f)
                "MISSED" -> DangerRed.copy(alpha = 0.55f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = if (isFutureLocked) 0.45f else 0.8f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_card_${definition.key}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 15.dp, vertical = 14.dp)) {
            // Header Row: Name + Time (weighted) | Non-overlapping Single-Line Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    StatusIndicatorDot(status = status)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = definition.nameBn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isFutureLocked && status == "NOT_RECORDED") {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "· ${definition.nameEn}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "$timeBn12 · ${BengaliFormat.number(definition.rakatFard)} রাকাত ফরজ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Single-line pill badge (never wraps or overlaps on narrow screens)
                StatusBadge(
                    status = status,
                    isJamaat = isJamaat,
                    isFutureLocked = isFutureLocked
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons Row: [ আদায় ] [ কাজা ] [ ছুটেছে ] [ নোট ] [ মুছুন ]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Completed Button (strictly disabled until waqt starts; defaults to Jamaat on fresh tap)
                Button(
                    onClick = {
                        val defaultJamaat = if (status == "COMPLETED") isJamaat else true
                        onRecord("COMPLETED", defaultJamaat, currentNote)
                    },
                    enabled = !isFutureLocked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (status == "COMPLETED") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (status == "COMPLETED") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.48f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("prayer_complete_btn_${definition.key}")
                ) {
                    Icon(
                        imageVector = if (isFutureLocked) Icons.Filled.AccessTime else Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (isFutureLocked) "বাকি" else "আদায়",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                // Qada Button (strictly disabled for future date / upcoming waqt)
                OutlinedButton(
                    onClick = { onRecord("QADA", false, currentNote) },
                    enabled = !isFutureLocked,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (status == "QADA") SupportAmber else Color.Transparent,
                        contentColor = if (status == "QADA") Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledContainerColor = Color.Transparent,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                    ),
                    border = BorderStroke(
                        1.dp,
                        when {
                            isFutureLocked -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            status == "QADA" -> SupportAmber
                            else -> MaterialTheme.colorScheme.outline
                        }
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("prayer_qada_btn_${definition.key}")
                ) {
                    Text(
                        text = "কাজা",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                // Missed Button (strictly disabled for future date / upcoming waqt)
                OutlinedButton(
                    onClick = { onRecord("MISSED", false, currentNote) },
                    enabled = !isFutureLocked,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (status == "MISSED") DangerRed else Color.Transparent,
                        contentColor = if (status == "MISSED") Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledContainerColor = Color.Transparent,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                    ),
                    border = BorderStroke(
                        1.dp,
                        when {
                            isFutureLocked -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            status == "MISSED" -> DangerRed
                            else -> MaterialTheme.colorScheme.outline
                        }
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(0.95f)
                        .testTag("prayer_missed_btn_${definition.key}")
                ) {
                    Text(
                        text = "ছুটেছে",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                // Note button (also guarded for future prayers)
                IconButton(
                    onClick = { showNoteDialog = true },
                    enabled = !isFutureLocked,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ChatBubbleOutline,
                        contentDescription = "ব্যক্তিগত নোট",
                        tint = when {
                            isFutureLocked -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            currentNote.isNotBlank() -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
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

            // Concise upcoming waqt cue
            if (isFutureLocked && status == "NOT_RECORDED") {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isFutureDate) "আগামী দিনের নামাজ · সময় হলে রেকর্ড চালু হবে" else "ওয়াক্ত শুরু হলে রেকর্ড চালু হবে",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
                            tint = MaterialTheme.colorScheme.primary,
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
                            ),
                            modifier = Modifier.testTag("prayer_jamaat_chip_${definition.key}")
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
                            ),
                            modifier = Modifier.testTag("prayer_alone_chip_${definition.key}")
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
private fun StatusBadge(
    status: String,
    isJamaat: Boolean,
    isFutureLocked: Boolean = false
) {
    when (status) {
        "COMPLETED" -> {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.75f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isJamaat) "জামাতে আদায়" else "একাকী আদায়",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        "QADA" -> {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = SupportAmber.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, SupportAmber.copy(alpha = 0.75f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        tint = SupportAmber,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "কাজা আদায়",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = SupportAmber,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        "MISSED" -> {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = DangerRed.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.55f))
            ) {
                Text(
                    text = "ছুটে গেছে",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = DangerRed,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }

        else -> {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isFutureLocked) {
                        Icon(
                            imageVector = Icons.Filled.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = if (isFutureLocked) "সময় বাকি" else "রেকর্ড বাকি",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun SunnahPrayerRow(
    definition: com.iqra.deenlipi.services.SunnahDefinition,
    completed: Boolean,
    enabled: Boolean = true,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled) { onToggle(!completed) }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${definition.nameBn} (${BengaliFormat.number(definition.rakat)} রাকাত)",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (completed) FontWeight.Bold else FontWeight.Normal,
                color = when {
                    !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                    completed -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
            Text(
                text = definition.descriptionBn,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.55f)
            )
        }

        Checkbox(
            checked = completed,
            enabled = enabled,
            onCheckedChange = { if (enabled) onToggle(it) },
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
    state: DeenlipiUiState,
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
            .padding(horizontal = 16.dp)
            .testTag("prayer_history_list"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DeenlipiChip(label = "সাপ্তাহিক", selected = subTab == 0, onClick = { subTab = 0 })
                DeenlipiChip(label = "মাসিক", selected = subTab == 1, onClick = { subTab = 1 })
                DeenlipiChip(label = "ক্যালেন্ডার", selected = subTab == 2, onClick = { subTab = 2 })
            }
        }

        when (subTab) {
            0 -> {
                // Weekly view
                item {
                    WeeklySummaryCard(summary = weeklySummary)
                }

                item {
                    DeenlipiSectionHeader(title = "বিগত ৭ দিনের ওয়াক্ত হিসাব")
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
private fun WeeklySummaryCard(summary: com.iqra.deenlipi.services.WeeklyPrayerSummary) {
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
                color = MaterialTheme.colorScheme.primary,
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
                        color = MaterialTheme.colorScheme.primary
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
    overview: com.iqra.deenlipi.services.DayPrayerOverview,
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
private fun MonthlySummaryCard(summary: com.iqra.deenlipi.services.MonthlyPrayerSummary) {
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
                color = MaterialTheme.colorScheme.primary,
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
                        color = MaterialTheme.colorScheme.primary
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
private fun PerPrayerBreakdownCard(summary: com.iqra.deenlipi.services.MonthlyPrayerSummary) {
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
            color = MaterialTheme.colorScheme.primary,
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
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AfterPrayerAmalTab(
    selectedDateKey: String,
    state: DeenlipiUiState,
    onToggleAfterPrayerAmal: (date: String, prayerKey: String, amalId: String, completed: Boolean) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val readerPrefs = remember { context.getSharedPreferences("deenlipi_amal_reader_prefs", Context.MODE_PRIVATE) }
    var fontScale by remember {
        mutableStateOf(readerPrefs.getFloat("amal_font_scale", 1.0f).coerceIn(0.85f, 1.45f))
    }
    fun updateFontScale(delta: Float) {
        val next = (fontScale + delta).coerceIn(0.85f, 1.45f)
        fontScale = next
        readerPrefs.edit().putFloat("amal_font_scale", next).apply()
    }

    val autoWaqtKey = remember(state.currentTime24, state.settings) {
        PrayerTimesService.resolveActiveWaqtForAmal(
            nowMillis = System.currentTimeMillis(),
            settings = state.settings
        )
    }
    var userOverrideWaqt by remember(autoWaqtKey) { mutableStateOf<String?>(null) }
    val selectedPrayerKey = userOverrideWaqt ?: autoWaqtKey

    val verifiedAmals = remember(selectedPrayerKey) {
        AfterPrayerAmalService.amalsForPrayer(selectedPrayerKey)
    }
    val prayerLogs = remember(selectedDateKey, selectedPrayerKey, state.afterPrayerAmalLogs) {
        state.afterPrayerAmalLogs.filter { it.date == selectedDateKey && it.prayerKey == selectedPrayerKey }
    }
    val completedAmalIds = remember(prayerLogs) {
        prayerLogs.filter { it.completed }.map { it.amalId }.toSet()
    }
    val completedCount = verifiedAmals.count { it.id in completedAmalIds }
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
            .padding(horizontal = 16.dp)
            .testTag("after_prayer_amal_list"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "নামাজের পরের মাসনূন আমল",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                // Clean, compact Arabic & Bengali Font Size Adjuster
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 2.dp, vertical = 1.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = fontScale > 0.86f) { updateFontScale(-0.10f) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("amal_font_decrease_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "অ-",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (fontScale > 0.86f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        }
                        Text(
                            text = "${BengaliFormat.number((fontScale * 100).toInt())}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .testTag("amal_font_scale_label")
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = fontScale < 1.44f) { updateFontScale(+0.10f) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("amal_font_increase_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "অ+",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (fontScale < 1.44f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }
        }

        // Prayer Selection Chips: [ ফজর | যোহর | আসর | মাগরিব | এশা ] (Auto-locks to current ongoing Waqt)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ওয়াক্ত নির্বাচন করুন:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (userOverrideWaqt == null) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "চলমান ওয়াক্ত স্বয়ংক্রিয়",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                onClick = { userOverrideWaqt = key },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("after_prayer_waqt_$key")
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
                            color = MaterialTheme.colorScheme.primary,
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
        items(verifiedAmals, key = { "${selectedPrayerKey}_${it.id}" }) { amal ->
            val isDone = amal.id in completedAmalIds
            if (amal.id == "muawwidhat" && (selectedPrayerKey == "fajr" || selectedPrayerKey == "maghrib")) {
                ThreeQulAfterPrayerCard(
                    isDone = isDone,
                    arabicFontStyleId = state.settings.quranArabicFontStyle,
                    prayerNameBn = prayerNameBn,
                    taskCompletionSoundEnabled = state.settings.taskCompletionSoundEnabled,
                    hapticEnabled = state.settings.quizFeedbackHapticEnabled,
                    fontScale = fontScale,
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
                    fontScale = fontScale,
                    hapticEnabled = state.settings.quizFeedbackHapticEnabled,
                    taskCompletionSoundEnabled = state.settings.taskCompletionSoundEnabled,
                    resetKey = "${selectedDateKey}_${selectedPrayerKey}_${amal.id}",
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
    fontScale: Float = 1.0f,
    hapticEnabled: Boolean = true,
    taskCompletionSoundEnabled: Boolean = true,
    resetKey: String = amal.id,
    onToggle: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val effectiveCounterTarget = when {
        amal.recommendedCount >= 3 -> amal.recommendedCount
        amal.id == "astaghfirullah_salam" -> 3
        else -> 1
    }
    var tapCount by rememberSaveable(resetKey) {
        mutableIntStateOf(if (isDone && effectiveCounterTarget >= 3) effectiveCounterTarget else 0)
    }
    LaunchedEffect(isDone) {
        if (effectiveCounterTarget >= 3) {
            if (isDone && tapCount < effectiveCounterTarget) tapCount = effectiveCounterTarget
            if (!isDone && tapCount >= effectiveCounterTarget) tapCount = 0
        }
    }

    val scaledArabicSp = (22f * fontScale).sp
    val scaledBengaliSp = (13.5f * fontScale).sp
    val scaledBengaliLineSp = (20.5f * fontScale).sp

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDone) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isDone) 1.5.dp else 0.9.dp,
            color = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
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
                                text = amal.targetCountLabelBn,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                softWrap = false,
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
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Checkbox(
                    checked = isDone,
                    onCheckedChange = { checked ->
                        if (effectiveCounterTarget >= 3) {
                            tapCount = if (checked) effectiveCounterTarget else 0
                        }
                        onToggle(checked)
                    },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary,
                        checkmarkColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Arabic text (customizable font size, Right-to-Left)
            Text(
                text = com.iqra.deenlipi.services.QuranService.formatArabicForHafeziDisplay(amal.arabicText, arabicFontStyleId),
                style = arabicTextStyle(
                    fontSize = scaledArabicSp,
                    styleId = arabicFontStyleId,
                    lineHeightMultiplier = 1.95f
                ),
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))

            // Pronunciation (scaled)
            Text(
                text = "উচ্চারণ: ${amal.pronunciationBn}",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = scaledBengaliSp,
                    lineHeight = scaledBengaliLineSp
                ),
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Meaning (scaled)
            Text(
                text = "অর্থ: ${amal.meaningBn}",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = scaledBengaliSp,
                    lineHeight = scaledBengaliLineSp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Compact Inline Tap Counter for repeated dhikrs (3x, 7x, 10x, 100x)
            if (effectiveCounterTarget >= 3) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (tapCount >= effectiveCounterTarget) {
                            "সম্পন্ন (${BengaliFormat.number(effectiveCounterTarget)}/${BengaliFormat.number(effectiveCounterTarget)})"
                        } else {
                            "পড়ার হিসাব রাখুন"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (tapCount >= effectiveCounterTarget) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (tapCount >= effectiveCounterTarget) FontWeight.SemiBold else FontWeight.Normal
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (tapCount > 0) {
                            IconButton(
                                onClick = {
                                    tapCount = 0
                                    if (isDone) onToggle(false)
                                },
                                modifier = Modifier
                                    .size(30.dp)
                                    .testTag("amal_counter_reset_${amal.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "রিসেট",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Button(
                            onClick = {
                                val next = (tapCount + 1).coerceAtMost(effectiveCounterTarget)
                                tapCount = next
                                AppSoundFeedbackService.performHapticTap(context, hapticEnabled)
                                if (next >= effectiveCounterTarget && !isDone) {
                                    onToggle(true)
                                    AppSoundFeedbackService.playTaskCompletionSound(context, taskCompletionSoundEnabled)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (tapCount >= effectiveCounterTarget) PrimaryGreen else MaterialTheme.colorScheme.primaryContainer,
                                contentColor = if (tapCount >= effectiveCounterTarget) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("amal_counter_btn_${amal.id}")
                        ) {
                            Text(
                                text = "${BengaliFormat.number(tapCount)} / ${BengaliFormat.number(effectiveCounterTarget)}",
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
}

@Composable
private fun ThreeQulAfterPrayerCard(
    isDone: Boolean,
    arabicFontStyleId: String = "INDOPAK",
    prayerNameBn: String,
    taskCompletionSoundEnabled: Boolean,
    hapticEnabled: Boolean,
    fontScale: Float = 1.0f,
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

                        // Full Arabic text (scales with user font preference)
                        Text(
                            text = com.iqra.deenlipi.services.QuranService.formatArabicForHafeziDisplay(surah.fullArabicText, arabicFontStyleId),
                            style = arabicTextStyle(
                                fontSize = (21f * fontScale).sp,
                                styleId = arabicFontStyleId,
                                lineHeightMultiplier = 1.95f
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "উচ্চারণ: ${surah.pronunciationBn}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = (13.5f * fontScale).sp,
                                lineHeight = (20.5f * fontScale).sp
                            ),
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "অর্থ: ${surah.meaningBn}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = (13.5f * fontScale).sp,
                                lineHeight = (20.5f * fontScale).sp
                            ),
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
    state: DeenlipiUiState,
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
            .padding(horizontal = 16.dp)
            .testTag("prayer_settings_list"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            DeenlipiSectionHeader(title = "নামাজের হিসাব ও জেলা সেটিংস")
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
                                text = "সকালের মাসনূন দোয়া ও তসবীহ",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "ফজরের পর মাসনূন দোয়া ও ডিজিটাল তসবীহ স্মরণ",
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
                                text = "সন্ধ্যার কুরআন ও মাসনূন দোয়া",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "মাগরিবের পর কুরআন তিলাওয়াত ও মাসনূন দোয়ার স্মরণ",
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
    DistrictSelectorDialog(
        currentDistrictId = currentDistrictId,
        onSelect = onSelect,
        onDismiss = onDismiss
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

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun PrayerAutoSilentDialog(
    initialConfig: PrayerAutoSilentConfig,
    settings: AppSettingsEntity,
    onDismiss: () -> Unit,
    onConfigUpdated: (PrayerAutoSilentConfig) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var config by remember(initialConfig) { mutableStateOf(initialConfig) }
    val hasDndAccess = PrayerAutoSilentService.hasDndPolicyAccess(context)

    fun saveAndSync(updated: PrayerAutoSilentConfig) {
        val persisted = PrayerAutoSilentService.saveConfig(context, updated)
        PrayerAutoSilentService.syncAutoSilentAlarms(context, settings)
        config = persisted
        onConfigUpdated(persisted)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("prayer_auto_silent_dialog"),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                    title = {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "নামাজের সময় অটো-সাইলেন্ট",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "জামাতের সময় ফোন সাইলেন্ট থাকবে, পরে নিজেই সাউন্ড ফিরবে",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                        }
                    },
                    actions = {
                        TextButton(onClick = onDismiss) {
                            Text("সম্পন্ন", fontWeight = FontWeight.Bold)
                        }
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // DND Permission Banner when not yet granted
                if (!hasDndAccess) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SupportAmber.copy(alpha = 0.12f),
                        border = BorderStroke(0.8.dp, SupportAmber.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "ফোন সাইলেন্ট করতে Android-এর ‘Do Not Disturb’ অনুমতি একবার চালু করতে হবে।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedButton(
                                onClick = { PrayerAutoSilentService.openDndPolicySettings(context) },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auto_silent_grant_dnd_btn")
                            ) {
                                Text("অনুমতি দিন (Settings)", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                // Master Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "স্বয়ংক্রিয় সাইলেন্ট চালু",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (config.enabled) "নির্ধারিত সময়ে নিজেই সাইলেন্ট হবে" else "বর্তমানে বন্ধ আছে",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = config.enabled,
                        onCheckedChange = { wantEnable ->
                            if (wantEnable && !PrayerAutoSilentService.hasDndPolicyAccess(context)) {
                                PrayerAutoSilentService.openDndPolicySettings(context)
                                onShowToast("আগে Settings থেকে দ্বীনলিপির Do Not Disturb অনুমতি চালু করুন")
                            } else {
                                saveAndSync(config.copy(enabled = wantEnable))
                                onShowToast(
                                    if (wantEnable) "নামাজে অটো-সাইলেন্ট সক্রিয় হয়েছে"
                                    else "অটো-সাইলেন্ট বন্ধ করা হয়েছে"
                                )
                            }
                        },
                        modifier = Modifier.testTag("auto_silent_master_switch")
                    )
                }

                // Instant 1-Tap Mosque Silent / Restore Button
                if (config.isCurrentlySilencedByApp) {
                    Button(
                        onClick = {
                            PrayerAutoSilentService.restoreRingerMode(context)
                            val updated = PrayerAutoSilentService.getConfig(context)
                            config = updated
                            onConfigUpdated(updated)
                            onShowToast("ফোনের স্বাভাবিক সাউন্ড ফিরে এসেছে")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auto_silent_restore_now_btn")
                    ) {
                        Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "এখনই সাউন্ড ফেরত দিন (${PrayerAutoSilentService.formatEndTimeBn(config.activeSilentEndEpochMs)} পর্যন্ত)",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            val res = PrayerAutoSilentService.activateSilentNow(
                                context = context,
                                durationMinutes = config.durationMinutes,
                                waqtLabelBn = "মসজিদ"
                            )
                            res.onSuccess {
                                val updated = PrayerAutoSilentService.getConfig(context)
                                config = updated
                                onConfigUpdated(updated)
                                onShowToast("${BengaliFormat.number(config.durationMinutes)} মিনিটের জন্য ফোন সাইলেন্ট হয়েছে")
                            }.onFailure {
                                PrayerAutoSilentService.openDndPolicySettings(context)
                                onShowToast("আগে Do Not Disturb অনুমতি দিন")
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auto_silent_now_btn")
                    ) {
                        Icon(Icons.Default.NotificationsOff, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "এখনই ${BengaliFormat.number(config.durationMinutes)} মি. সাইলেন্ট (মসজিদ মোড)",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                // Clean Per-Waqt Start & End Custom Jamaat Silent Schedule
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("auto_silent_mode_jamaat")
                ) {
                    Text(
                        text = "প্রতিটি ওয়াক্তে সাইলেন্ট শুরু ও শেষের সময় নির্ধারণ করুন",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "নিজ মসজিদের জামাত অনুযায়ী শুরু এবং শেষ সময় ট্যাপ করে ঠিক করুন",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    WaqtSilentRow(
                        waqtKey = "fajr",
                        label = "ফজর",
                        checked = config.fajrEnabled,
                        startTime24 = config.fajrJamaat24,
                        endTime24 = config.fajrEnd24,
                        durationMin = config.durationMinutesFor("fajr"),
                        onCheckedChange = { saveAndSync(config.copy(fajrEnabled = it, useCustomJamaatTimes = true)) },
                        onStartSelected = { saveAndSync(config.copy(fajrJamaat24 = it, useCustomJamaatTimes = true)) },
                        onEndSelected = { saveAndSync(config.copy(fajrEnd24 = it, useCustomJamaatTimes = true)) }
                    )
                    WaqtSilentRow(
                        waqtKey = "dhuhr",
                        label = "যোহর",
                        checked = config.dhuhrEnabled,
                        startTime24 = config.dhuhrJamaat24,
                        endTime24 = config.dhuhrEnd24,
                        durationMin = config.durationMinutesFor("dhuhr"),
                        onCheckedChange = { saveAndSync(config.copy(dhuhrEnabled = it, useCustomJamaatTimes = true)) },
                        onStartSelected = { saveAndSync(config.copy(dhuhrJamaat24 = it, useCustomJamaatTimes = true)) },
                        onEndSelected = { saveAndSync(config.copy(dhuhrEnd24 = it, useCustomJamaatTimes = true)) }
                    )
                    WaqtSilentRow(
                        waqtKey = "asr",
                        label = "আসর",
                        checked = config.asrEnabled,
                        startTime24 = config.asrJamaat24,
                        endTime24 = config.asrEnd24,
                        durationMin = config.durationMinutesFor("asr"),
                        onCheckedChange = { saveAndSync(config.copy(asrEnabled = it, useCustomJamaatTimes = true)) },
                        onStartSelected = { saveAndSync(config.copy(asrJamaat24 = it, useCustomJamaatTimes = true)) },
                        onEndSelected = { saveAndSync(config.copy(asrEnd24 = it, useCustomJamaatTimes = true)) }
                    )
                    WaqtSilentRow(
                        waqtKey = "maghrib",
                        label = "মাগরিব",
                        checked = config.maghribEnabled,
                        startTime24 = config.maghribJamaat24,
                        endTime24 = config.maghribEnd24,
                        durationMin = config.durationMinutesFor("maghrib"),
                        onCheckedChange = { saveAndSync(config.copy(maghribEnabled = it, useCustomJamaatTimes = true)) },
                        onStartSelected = { saveAndSync(config.copy(maghribJamaat24 = it, useCustomJamaatTimes = true)) },
                        onEndSelected = { saveAndSync(config.copy(maghribEnd24 = it, useCustomJamaatTimes = true)) }
                    )
                    WaqtSilentRow(
                        waqtKey = "isha",
                        label = "ইশা",
                        checked = config.ishaEnabled,
                        startTime24 = config.ishaJamaat24,
                        endTime24 = config.ishaEnd24,
                        durationMin = config.durationMinutesFor("isha"),
                        onCheckedChange = { saveAndSync(config.copy(ishaEnabled = it, useCustomJamaatTimes = true)) },
                        onStartSelected = { saveAndSync(config.copy(ishaJamaat24 = it, useCustomJamaatTimes = true)) },
                        onEndSelected = { saveAndSync(config.copy(ishaEnd24 = it, useCustomJamaatTimes = true)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WaqtSilentRow(
    waqtKey: String,
    label: String,
    checked: Boolean,
    startTime24: String,
    endTime24: String,
    durationMin: Int,
    onCheckedChange: (Boolean) -> Unit,
    onStartSelected: (String) -> Unit,
    onEndSelected: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (checked) 0.45f else 0.22f),
        border = BorderStroke(0.7.dp, if (checked) PrimaryGreen.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("auto_silent_waqt_card_$waqtKey")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = onCheckedChange,
                        colors = CheckboxDefaults.colors(checkedColor = PrimaryGreen)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = PrimaryGreen.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "${BengaliFormat.number(durationMin)} মি.",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            if (checked) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val sParts = startTime24.split(":")
                    val eParts = endTime24.split(":")
                    Box(modifier = Modifier.weight(1f)) {
                        DeenlipiTimePickerField(
                            label = "শুরু",
                            selectedTime24 = startTime24,
                            onTimeSelected = onStartSelected,
                            defaultHour = sParts.getOrNull(0)?.toIntOrNull() ?: 5,
                            defaultMinute = sParts.getOrNull(1)?.toIntOrNull() ?: 15
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        DeenlipiTimePickerField(
                            label = "শেষ",
                            selectedTime24 = endTime24,
                            onTimeSelected = onEndSelected,
                            defaultHour = eParts.getOrNull(0)?.toIntOrNull() ?: 5,
                            defaultMinute = eParts.getOrNull(1)?.toIntOrNull() ?: 45
                        )
                    }
                }
            }
        }
    }
}

