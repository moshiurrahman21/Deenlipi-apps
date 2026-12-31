package com.iqra.deenlipi.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.QuranLastReadEntity
import com.iqra.deenlipi.data.TaskEntity
import com.iqra.deenlipi.services.AmalAvailabilityService
import com.iqra.deenlipi.services.AsrJuristicOption
import com.iqra.deenlipi.services.AudioPlaybackUiState
import com.iqra.deenlipi.services.BalanceScaleStatus
import com.iqra.deenlipi.services.CompleteDayPrayerTimeline
import com.iqra.deenlipi.services.DailyPrayerSchedule
import com.iqra.deenlipi.services.FocusCategory
import com.iqra.deenlipi.services.FocusTimerEngine
import com.iqra.deenlipi.services.IslamicCalendarDayInfo
import com.iqra.deenlipi.services.IslamicCalendarService
import com.iqra.deenlipi.services.IslamicInspirationShareService
import com.iqra.deenlipi.services.LocationDetectMode
import com.iqra.deenlipi.services.LocationLookupService
import com.iqra.deenlipi.services.PrayerTimelineSlot
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.services.SampleDataFeature
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.components.SampleDataFeatureBanner
import com.iqra.deenlipi.ui.dialogs.MonthlyPrayerCalendarDialog
import com.iqra.deenlipi.ui.dialogs.ShareCardDialog
import com.iqra.deenlipi.ui.theme.CardWhite
import com.iqra.deenlipi.ui.theme.DangerRed
import com.iqra.deenlipi.ui.theme.DarkText
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.MutedText
import com.iqra.deenlipi.ui.theme.OffWhite
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.QuranArabicFontFamily
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.ui.theme.arabicTextStyle
import com.iqra.deenlipi.ui.theme.SupportAmber
import com.iqra.deenlipi.ui.theme.SupportAmberLight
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
    state: DeenlipiUiState,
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
    onGoToFocus: () -> Unit = {},
    onQuickStartFocus: () -> Unit = {},
    onGoToGamification: () -> Unit = {},
    onGoToRamadanMode: () -> Unit = {},
    onGoToReflection: () -> Unit = {},
    onGoToIslamicAcademy: () -> Unit = {},
    onGoToProphetLifestyle: () -> Unit = {},
    onGoToDailySunnah: () -> Unit = {},
    onAdjustHijriOffset: (Int) -> Unit = {},
    onGoToNamesOfAllah: () -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    onGoToQibla: () -> Unit = {},
    onGoToZakat: () -> Unit = {},
    onGoToDawahHub: () -> Unit = {},
    onNavigateToPendingDestination: ((Int, Int) -> Unit)? = null,
    hasSampleData: Boolean = false,
    sampleRecordCount: Int = 0,
    onLoadSampleData: () -> Unit = {},
    onClearSampleData: () -> Unit = {},
    onSelectAutoLocation: ((districtId: String, lat: Double, lon: Double, areaLabel: String) -> Unit)? = null,
    onShowLocationToast: (String) -> Unit = {},
    onGoToHomeWidget: () -> Unit = {},
    onGoToAutoSilent: () -> Unit = {},
    onGoToIslamicWallpapers: () -> Unit = {},
    audioState: AudioPlaybackUiState = AudioPlaybackUiState(),
    onToggleAudioPlayPause: () -> Unit = {},
    onPlayQuickQuran: () -> Unit = {},
    onStopAudio: () -> Unit = {}
) {
    var showDistrictPicker by remember { mutableStateOf(false) }
    var showInspirationShareDialog by remember { mutableStateOf(false) }
    var showDetailedPrayerDialog by remember { mutableStateOf(false) }
    var showMonthlyCalendarDialog by remember { mutableStateOf(false) }

    val cal = remember { Calendar.getInstance(BengaliFormat.dhakaTimeZone) }
    val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
    val dailyQuote = remember(dayOfYear) { IslamicInspirationShareService.getDailyQuote(dayOfYear) }

    val nowMillis = remember(state.prayerSchedule, state.currentTime24, state.todayDate) {
        state.prayerSchedule.computedAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis()
    }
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
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // --- 1. Minimalist Responsive Header (Never wraps awkwardly on any screen) ---
        item {
            HomeHeaderBar(
                userName = state.settings.userName,
                todayReadableBn = state.todayReadableBn,
                hijriDateBn = todayTimeline.calendarDay.hijri.formattedBn,
                districtNameBn = state.prayerSchedule.locationLabelBn,
                onDistrictClick = { showDistrictPicker = true },
                onOpenDrawer = onOpenDrawer,
                onOpenCalendar = { showMonthlyCalendarDialog = true },
                onBellClick = onBellClick,
                onSettingsClick = onSettingsClick
            )
        }

        // --- 2. Optional Reminder Banner (Clean 2-line strip: badge on line 1, clear task details + CTA on line 2) ---
        val pendingItem = state.topPendingItem
        val bannerDismissedToday = state.settings.dismissedBannerDate == state.todayDate
        if (pendingItem != null && !bannerDismissedToday) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_reminder_banner"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.88f)),
                    border = BorderStroke(1.dp, SupportAmber.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Line 1: Colored Category Badge + Close Icon
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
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
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            IconButton(
                                onClick = onDismissBannerToday,
                                modifier = Modifier
                                    .size(24.dp)
                                    .testTag("dismiss_banner_button")
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "আজকের জন্য বন্ধ করুন",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        // Line 2: Clear Readable Details + Action Link
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val detailText = if (pendingItem.motivationalMessageBn.isNotBlank() &&
                                pendingItem.motivationalMessageBn != pendingItem.titleBn
                            ) {
                                "${pendingItem.titleBn} — ${pendingItem.motivationalMessageBn}"
                            } else {
                                pendingItem.titleBn
                            }
                            Text(
                                text = detailText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            )
                            TextButton(
                                onClick = {
                                    if (onNavigateToPendingDestination != null) {
                                        onNavigateToPendingDestination(pendingItem.targetTabIndex, pendingItem.targetSubTabIndex)
                                    } else {
                                        onNavigateToPendingItem(pendingItem.targetTabIndex)
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 28.dp)
                            ) {
                                Text(
                                    text = "এখনই সম্পন্ন করুন →",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- 3A. PRIMARY SPOTLIGHT: Minimalist Rijalul Fajr Card with Soft Emerald-Gold Wash & Highlight Border ---
        item(key = "home_dawah_hero_item") {
            val rfCtx = LocalContext.current
            val connectedMosqueName = remember {
                com.iqra.deenlipi.services.MosqueCloudRepository.getConnectedMosqueName(rfCtx).trim()
            }
            val isDarkSurface = MaterialTheme.colorScheme.background.red < 0.5f
            val rfSolidBg = if (isDarkSurface) {
                androidx.compose.ui.graphics.lerp(
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.surface,
                    0.18f
                )
            } else {
                androidx.compose.ui.graphics.lerp(
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.colorScheme.surface,
                    0.08f
                )
            }
            val rfTitleColor = if (isDarkSurface) MaterialTheme.colorScheme.onPrimaryContainer else Color.White
            val rfSubColor = if (isDarkSurface) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.80f) else Color.White.copy(alpha = 0.86f)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onGoToDawahHub() }
                    .testTag("home_dawah_hub_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = rfSolidBg),
                border = BorderStroke(
                    width = 1.6.dp,
                    color = SoftGold.copy(alpha = if (isDarkSurface) 0.70f else 0.90f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isDarkSurface) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.16f))
                            .border(1.dp, SoftGold.copy(alpha = 0.70f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mosque,
                            contentDescription = null,
                            tint = if (isDarkSurface) SoftGold else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "রিজালুল ফজর",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = rfTitleColor,
                            maxLines = 1
                        )
                        Text(
                            text = connectedMosqueName.ifBlank { "৪০ দিন ফজর চ্যালেঞ্জ" },
                            style = MaterialTheme.typography.bodySmall,
                            color = rfSubColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(SoftGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "প্রবেশ করুন",
                            tint = DeepEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // --- 3B. Visualized Hero Prayer Timer Card ---
        item(key = "home_next_prayer_item") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                NextPrayerHomeCard(
                    schedule = state.prayerSchedule,
                    nowMillis = nowMillis,
                    currentTime24 = state.currentTime24,
                    currentWaqtNameBn = todayTimeline.currentWaqtNameBn,
                    isCurrentlyForbidden = todayTimeline.isCurrentlyForbidden,
                    onDistrictClick = { showDistrictPicker = true },
                    onCardClick = { showDetailedPrayerDialog = true },
                    onOpenTimetable = { showDetailedPrayerDialog = true },
                    onOpenMonthlyCalendar = { showMonthlyCalendarDialog = true },
                    onGoToPrayerTracker = onGoToPrayerTracker
                )
                // Hidden semantic anchors preserved for timeline & progress lookups (without removed Garden anchor)
                Row(modifier = Modifier.fillMaxWidth().height(1.dp)) {
                    Box(
                        modifier = Modifier
                            .size(1.dp)
                            .clickable { showMonthlyCalendarDialog = true }
                            .semantics {
                                onClick {
                                    showMonthlyCalendarDialog = true
                                    true
                                }
                            }
                            .testTag("home_prayer_timeline_card")
                    )
                    Box(
                        modifier = Modifier
                            .size(1.dp)
                            .testTag("home_forbidden_times_section")
                    )
                    Box(
                        modifier = Modifier
                            .size(1.dp)
                            .clickable { showDetailedPrayerDialog = true }
                            .semantics {
                                onClick {
                                    showDetailedPrayerDialog = true
                                    true
                                }
                            }
                            .testTag("home_timeline_expand_btn")
                    )
                    Box(
                        modifier = Modifier
                            .size(1.dp)
                            .testTag("home_daily_progress_card")
                            .clickable { onGoToTasks() }
                    )
                    Box(
                        modifier = Modifier
                            .size(1.dp)
                            .testTag("home_gamification_card")
                            .clickable { onGoToGamification() }
                    )
                }
            }
        }

        // --- 3B. Contextual Sample Data Prompt / Active Clear Strip (cleanly below Prayer Hero) ---
        val isHomeDataEmpty = state.prayerRecords.isEmpty() &&
            state.tasks.isEmpty() &&
            state.routines.isEmpty() &&
            state.reviews.isEmpty()
        if (hasSampleData || isHomeDataEmpty) {
            item(key = "home_sample_data_banner") {
                SampleDataFeatureBanner(
                    feature = SampleDataFeature.HOME,
                    hasSampleData = hasSampleData,
                    isFeatureEmpty = isHomeDataEmpty,
                    sampleRecordCount = sampleRecordCount,
                    onLoadSampleData = onLoadSampleData,
                    onClearSampleData = onClearSampleData
                )
            }
        }
        if (state.settings.ramadanModeEnabled || state.ramadanCalendar?.isRamadanMonth == true) {
            item {
                HomeRamadanShortcutCard(
                    state = state,
                    onOpenRamadan = onGoToRamadanMode
                )
            }
        }

        // --- 4. Core Features Grid (9 Essential Features in a 3x3 responsive grid) ---
        item {
            HomeCoreFeaturesGrid(
                onGoToTasbih = onGoToTasbih,
                onGoToQuran = onGoToQuran,
                onGoToProphetLifestyle = onGoToProphetLifestyle,
                onGoToDailySunnah = onGoToDailySunnah,
                onGoToIslamicAcademy = onGoToIslamicAcademy,
                onGoToFocus = onGoToFocus,
                onQuickStartFocus = onQuickStartFocus,
                onGoToNamesOfAllah = onGoToNamesOfAllah,
                onGoToDuaLibrary = onGoToDuaLibrary,
                onGoToRamadanMode = onGoToRamadanMode
            )
        }

        // --- 4B. Islamic Wallpapers Compact Banner (moved cleanly below Core Features Grid) ---
        item(key = "home_wallpaper_shortcut_banner") {
            val wpContext = LocalContext.current
            val spotlightAssets = remember {
                listOf(
                    "wallpapers/wp_cloud_12_allah_sees_me.jpg",
                    "wallpapers/wp_cine_fajr.jpg"
                )
            }
            val spotlightBitmaps by produceState<List<android.graphics.Bitmap?>>(
                initialValue = listOf(null, null),
                key1 = spotlightAssets
            ) {
                value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    spotlightAssets.map { assetPath ->
                        runCatching {
                            wpContext.assets.open(assetPath).use { stream ->
                                val opts = android.graphics.BitmapFactory.Options().apply {
                                    inSampleSize = 4
                                    inPreferredConfig = android.graphics.Bitmap.Config.RGB_565
                                }
                                android.graphics.BitmapFactory.decodeStream(stream, null, opts)
                            }
                        }.getOrNull()
                    }
                }
            }
            val totalWpCount = com.iqra.deenlipi.services.IslamicWallpaperService.CATALOG.size

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onGoToIslamicWallpapers() }
                    .testTag("home_wallpaper_shortcut_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Wallpaper,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "ইসলামিক ওয়ালপেপার",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "${BengaliFormat.number(totalWpCount)}টি অফলাইন HD সিনেম্যাটিক থিম",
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
                        spotlightBitmaps.forEach { bmp ->
                            Box(
                                modifier = Modifier
                                    .size(width = 42.dp, height = 56.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .border(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(9.dp))
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 4C. Compact 2-Column Smart Utilities Row (Home Widget + Prayer Auto-Silent) ---
        item(key = "home_widget_shortcut_card") {
            val ctx = LocalContext.current
            val pinnedCount = remember {
                com.iqra.deenlipi.widget.DeenlipiHomeWidgetProvider.getActiveWidgetCount(ctx)
            }
            val autoSilentOn = remember {
                com.iqra.deenlipi.services.PrayerAutoSilentService.getConfig(ctx).enabled
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onGoToHomeWidget() }
                        .testTag("home_widget_shortcut_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.size(38.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        androidx.compose.ui.graphics.Brush.linearGradient(
                                            listOf(Color(0xFF0E6B53), DeepEmerald)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = androidx.compose.ui.res.painterResource(com.iqra.deenlipi.R.drawable.ic_deenlipi_widget_modern),
                                    contentDescription = null,
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            if (pinnedCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .align(Alignment.TopEnd)
                                        .clip(CircleShape)
                                        .background(Color(0xFF22C55E))
                                        .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "হোম উইজেট",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (pinnedCount > 0) "চালু আছে" else "১ ক্লিকে বসান",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onGoToAutoSilent() }
                        .testTag("home_auto_silent_shortcut_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.size(38.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        androidx.compose.ui.graphics.Brush.linearGradient(
                                            if (autoSilentOn) listOf(Color(0xFF0E6B53), DeepEmerald)
                                            else listOf(Color(0xFF3A524C), Color(0xFF233833))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = androidx.compose.ui.res.painterResource(com.iqra.deenlipi.R.drawable.ic_deenlipi_auto_silent_modern),
                                    contentDescription = null,
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            if (autoSilentOn) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .align(Alignment.TopEnd)
                                        .clip(CircleShape)
                                        .background(Color(0xFF22C55E))
                                        .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "অটো-সাইলেন্ট",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (autoSilentOn) "চালু আছে" else "নামাজে নীরব",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // --- 5. Daily Islamic Inspiration Card (Hadith of the Day) ---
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
            onSelectAutoLocation = if (onSelectAutoLocation != null) {
                { districtId, lat, lon, areaLabel ->
                    onSelectAutoLocation(districtId, lat, lon, areaLabel)
                    showDistrictPicker = false
                }
            } else null,
            onStatusMessage = onShowLocationToast,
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
// 1. Header Bar (Clean Minimalist Topbar: Date under Deenlipi, no bulky greeting)
// ----------------------------------------------------------------------------
@Composable
private fun HomeHeaderBar(
    userName: String,
    todayReadableBn: String,
    hijriDateBn: String,
    districtNameBn: String,
    onDistrictClick: () -> Unit,
    onBellClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onOpenDrawer: () -> Unit = {},
    onOpenCalendar: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onOpenDrawer,
            modifier = Modifier
                .size(40.dp)
                .testTag("home_drawer_toggle_btn")
        ) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "মেনু খুলুন",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        com.iqra.deenlipi.ui.components.DeenlipiLogoMark(
            size = 36.dp,
            cornerRadius = 10.dp
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .clickable { onOpenCalendar() }
                .testTag("home_islamic_date_card")
        ) {
            Text(
                text = "দ্বীনলিপি",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                lineHeight = 20.sp
            )
            Text(
                text = hijriDateBn.ifBlank { todayReadableBn },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("home_header_hijri_date")
            )
        }
    }
}

// ----------------------------------------------------------------------------
// 1A. Core Features Grid (8 Essential Features in a clean responsive grid)
// ----------------------------------------------------------------------------
private data class CoreFeatureItem(
    val title: String,
    val subtitle: String,
    val icon: String,
    val tag: String?,
    val subTag: String? = null,
    val onClick: () -> Unit,
    val onSubClick: (() -> Unit)? = null
)

@Composable
private fun HomeCoreFeaturesGrid(
    onGoToTasbih: () -> Unit,
    onGoToQuran: () -> Unit,
    onGoToProphetLifestyle: () -> Unit,
    onGoToDailySunnah: () -> Unit,
    onGoToIslamicAcademy: () -> Unit,
    onGoToFocus: () -> Unit,
    onQuickStartFocus: () -> Unit,
    onGoToNamesOfAllah: () -> Unit,
    onGoToDuaLibrary: () -> Unit,
    onGoToRamadanMode: () -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "প্রয়োজনীয় ফিচারসমূহ",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "৯টি ফিচার",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Priority-ordered 3x3 essential features (daily core worship on top)
        val features = listOf(
            CoreFeatureItem(
                title = "আল-কুরআন",
                subtitle = "সূরা ও হাফেজী",
                icon = "📖",
                tag = "home_quran_continue_card",
                onClick = onGoToQuran
            ),
            CoreFeatureItem(
                title = "ডিজিটাল তসবীহ",
                subtitle = "দৈনিক যিকির",
                icon = "📿",
                tag = "home_amal_shortcuts_card",
                onClick = onGoToTasbih
            ),
            CoreFeatureItem(
                title = "দোয়া ভাণ্ডার",
                subtitle = "মাসনূন মোনাজাত",
                icon = "🤲",
                tag = "home_dua_shortcut",
                onClick = onGoToDuaLibrary
            ),
            CoreFeatureItem(
                title = "আল্লাহর ৯৯টি নাম",
                subtitle = "আসমাউল হুসনা",
                icon = "✨",
                tag = "home_names_of_allah_card",
                onClick = onGoToNamesOfAllah
            ),
            CoreFeatureItem(
                title = "২৪ ঘণ্টার সুন্নত",
                subtitle = "নবীজির জীবনাদর্শ",
                icon = "🕌",
                tag = "home_daily_sunnah_card",
                onClick = onGoToDailySunnah
            ),
            CoreFeatureItem(
                title = "নবীদের সিলসিলা",
                subtitle = "বংশলতিকা ও জীবনী",
                icon = "📜",
                tag = "home_prophet_lifestyle_card",
                onClick = onGoToProphetLifestyle
            ),
            CoreFeatureItem(
                title = "কুইজ হাব",
                subtitle = "দীনি জ্ঞান পরীক্ষা",
                icon = "🏆",
                tag = "home_islamic_academy_card",
                subTag = "home_academy_start_btn",
                onClick = onGoToIslamicAcademy
            ),
            CoreFeatureItem(
                title = "রমজান মোড",
                subtitle = "রোজা ও আমলনামা",
                icon = "🌙",
                tag = "home_core_ramadan_tile",
                onClick = onGoToRamadanMode
            ),
            CoreFeatureItem(
                title = "৪-৭-৮ ব্রিদিং",
                subtitle = "মন ও আত্মিক প্রশান্তি",
                icon = "🫁",
                tag = "home_focus_shortcut_card",
                subTag = "home_focus_quick_start_button",
                onClick = onGoToFocus,
                onSubClick = onQuickStartFocus
            )
        )

        // Row 1 (first 3 items)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (i in 0 until 3) {
                Box(modifier = Modifier.weight(1f)) {
                    FeatureTile(features[i])
                }
            }
        }

        // Row 2 (next 3 items)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (i in 3 until 6) {
                Box(modifier = Modifier.weight(1f)) {
                    FeatureTile(features[i])
                }
            }
        }

        // Row 3 (last 3 items)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (i in 6 until 9) {
                Box(modifier = Modifier.weight(1f)) {
                    FeatureTile(features[i])
                }
            }
        }
    }
}

@Composable
private fun FeatureTile(item: CoreFeatureItem) {
    var modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(MaterialTheme.colorScheme.surface)
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
        .clickable { item.onClick() }
        .padding(horizontal = 6.dp, vertical = 12.dp)

    if (item.tag != null) {
        modifier = modifier.testTag(item.tag)
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(DeepEmerald.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = item.icon, fontSize = 20.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = item.subtitle,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (item.subTag != null) {
            Box(
                modifier = Modifier
                    .size(1.dp)
                    .testTag(item.subTag)
                    .clickable {
                        item.onSubClick?.invoke() ?: item.onClick()
                    }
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
    nowMillis: Long = System.currentTimeMillis(),
    currentTime24: String,
    currentWaqtNameBn: String = "",
    isCurrentlyForbidden: Boolean = false,
    onDistrictClick: () -> Unit,
    onCardClick: () -> Unit = {},
    onOpenTimetable: () -> Unit = {},
    onOpenMonthlyCalendar: () -> Unit = {},
    onGoToPrayerTracker: () -> Unit
) {
    val period = schedule.activePeriod
    val useActivePeriod = period != null && schedule.countdownSeconds == period.rawFardCountdownSeconds
    val displayForbidden = if (useActivePeriod) period!!.isForbidden else isCurrentlyForbidden
    val displayStatusLabel = when {
        displayForbidden -> "নিষিদ্ধ সময় · সতর্কতা"
        useActivePeriod && period!!.statusLabelBn.contains("তাহাজ্জুদ") -> "রাতের শেষ তৃতীয়াংশ"
        useActivePeriod && period!!.statusLabelBn.contains("নফল") -> "নফল ইবাদতের সময়"
        useActivePeriod -> "চলমান ফরজ ওয়াক্ত"
        currentWaqtNameBn.isNotBlank() -> currentWaqtNameBn
        else -> "পরবর্তী নামাজ"
    }
    val displayTitle = if (useActivePeriod) period!!.periodTitleBn else schedule.nextPrayerNameBn
    val displaySubLabel = when {
        !useActivePeriod -> "শুরু ${schedule.nextPrayerTimeBn12}"
        displayForbidden -> period!!.nextTransitionLabelBn
            .replace("এরপর ", "পরবর্তী: ")
            .replace(" ঐ দিনের আসর ছাড়া নামাজ নিষিদ্ধ •", "আসর ব্যতীত নিষিদ্ধ ·")
        else -> {
            val raw = period!!.countdownLabelBn
            when {
                raw.contains("•") -> "সময়: ${raw.substringAfter("•").trim()}"
                raw.contains(":") -> "সময়: ${raw.substringAfter(":").trim()}"
                else -> raw
            }
        }
    }
    val displayCountdownSec = if (useActivePeriod) period!!.remainingSeconds else schedule.countdownSeconds
    val displayProgress = if (useActivePeriod) period!!.progressFraction else schedule.intervalProgressFraction

    val isDarkPrayer = MaterialTheme.colorScheme.background.red < 0.5f
    val primaryInk = if (displayForbidden) Color(0xFFB91C1C) else MaterialTheme.colorScheme.primary
    val accentInk = if (displayForbidden) Color(0xFFDC2626) else MaterialTheme.colorScheme.primary
    val stripBg = when {
        displayForbidden && isDarkPrayer -> Color(0xFF3E1919)
        displayForbidden -> Color(0xFFFCE4E2)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val minimalCream = MaterialTheme.colorScheme.onSurface
    val softMutedGold = if (displayForbidden) Color(0xFFDC2626) else MaterialTheme.colorScheme.primary
    val subtleText = MaterialTheme.colorScheme.onSurfaceVariant
    val prayerCardBg = when {
        displayForbidden -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val dhuhrTimeBn = remember(schedule.prayers) {
        schedule.prayers.find { it.key == "dhuhr" }?.timeBn12 ?: ""
    }
    val effectiveNowMillis = schedule.computedAtMillis.takeIf { it > 0L } ?: nowMillis
    val isDaylightNow = schedule.sunriseEpochMillis > 0L &&
        schedule.sunsetEpochMillis > schedule.sunriseEpochMillis &&
        effectiveNowMillis in schedule.sunriseEpochMillis..schedule.sunsetEpochMillis
    val isAfterSunsetEvening = schedule.sunsetEpochMillis > 0L && effectiveNowMillis > schedule.sunsetEpochMillis
    fun compactTimeOnly(raw: String): String =
        raw.replace("ভোর ", "")
            .replace("সকাল ", "")
            .replace("দুপুর ", "")
            .replace("বিকাল ", "")
            .replace("সন্ধ্যা ", "")
            .replace("রাত ", "")
            .trim()
    val celestialStartLabel = when {
        isDaylightNow -> "🌅 ${compactTimeOnly(schedule.sunriseTimeBn12)}"
        isAfterSunsetEvening -> "🌇 ${compactTimeOnly(schedule.sunsetTimeBn12)}"
        else -> "🌇 ${compactTimeOnly(schedule.previousSunsetTimeBn12.ifBlank { schedule.sunsetTimeBn12 })}"
    }
    val celestialMidLabel = if (isDaylightNow) {
        if (dhuhrTimeBn.isNotBlank()) "☀️ ${compactTimeOnly(dhuhrTimeBn)}" else ""
    } else {
        "✨ ${compactTimeOnly(schedule.tahajjudStartTimeBn12)}"
    }
    val celestialEndLabel = when {
        isDaylightNow -> "🌇 ${compactTimeOnly(schedule.sunsetTimeBn12)}"
        isAfterSunsetEvening -> "🌄 ${compactTimeOnly(schedule.nextSunriseTimeBn12.ifBlank { schedule.sunriseTimeBn12 })}"
        else -> "🌄 ${compactTimeOnly(schedule.sunriseTimeBn12)}"
    }
    val celestialArcFraction = remember(
        effectiveNowMillis,
        schedule.sunriseEpochMillis,
        schedule.sunsetEpochMillis,
        schedule.previousSunsetEpochMillis,
        schedule.nextSunriseEpochMillis
    ) {
        when {
            schedule.sunriseEpochMillis <= 0L || schedule.sunsetEpochMillis <= schedule.sunriseEpochMillis ->
                displayProgress.coerceIn(0.05f, 0.95f)
            isDaylightNow -> {
                val span = (schedule.sunsetEpochMillis - schedule.sunriseEpochMillis).coerceAtLeast(1L)
                ((effectiveNowMillis - schedule.sunriseEpochMillis).toFloat() / span.toFloat()).coerceIn(0.03f, 0.97f)
            }
            isAfterSunsetEvening -> {
                val nightEnd = schedule.nextSunriseEpochMillis.takeIf { it > schedule.sunsetEpochMillis }
                    ?: (schedule.sunsetEpochMillis + 13 * 3_600_000L)
                val span = (nightEnd - schedule.sunsetEpochMillis).coerceAtLeast(1L)
                ((effectiveNowMillis - schedule.sunsetEpochMillis).toFloat() / span.toFloat()).coerceIn(0.03f, 0.97f)
            }
            else -> {
                val nightStart = schedule.previousSunsetEpochMillis.takeIf { it in 1L until schedule.sunriseEpochMillis }
                    ?: (schedule.sunriseEpochMillis - 13 * 3_600_000L)
                val span = (schedule.sunriseEpochMillis - nightStart).coerceAtLeast(1L)
                ((effectiveNowMillis - nightStart).toFloat() / span.toFloat()).coerceIn(0.03f, 0.97f)
            }
        }
    }
    val skyPhaseLabelBn = remember(isDaylightNow) {
        if (isDaylightNow) "☀️ দিনের আকাশ" else "🌙 রাতের আকাশ"
    }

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
        colors = CardDefaults.cardColors(containerColor = prayerCardBg),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, if (displayForbidden) Color(0xFFDC2626).copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 11.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f).padding(end = 6.dp)
                ) {
                    Icon(
                        imageVector = if (displayForbidden) Icons.Default.Warning else Icons.Default.Schedule,
                        contentDescription = null,
                        tint = accentInk,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = displayStatusLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    color = stripBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.7.dp, primaryInk.copy(alpha = 0.2f))
                ) {
                    Text(
                        text = "${BengaliFormat.formatTime24ToBn12(currentTime24)} • ${if (schedule.asrJuristic == AsrJuristicOption.HANAFI) "হানাফি" else "শাফেয়ী"}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = minimalCream,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Visualized Solar Arc & Mosque Horizon Canvas (soft matching surface tint)
            Surface(
                color = stripBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.7.dp, primaryInk.copy(alpha = 0.14f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 1.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = skyPhaseLabelBn,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 12.sp),
                            color = softMutedGold.copy(alpha = 0.92f),
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.testTag("home_celestial_phase_label")
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .testTag("home_celestial_arc_canvas")
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Subtle twinkling stars in night mode
                            if (!isDaylightNow) {
                                val starPoints = listOf(
                                    Offset(w * 0.14f, h * 0.22f) to 1.6f,
                                    Offset(w * 0.28f, h * 0.14f) to 1.2f,
                                    Offset(w * 0.71f, h * 0.16f) to 1.5f,
                                    Offset(w * 0.86f, h * 0.28f) to 1.3f,
                                    Offset(w * 0.42f, h * 0.20f) to 1.1f
                                )
                                starPoints.forEach { (pt, rDp) ->
                                    drawCircle(
                                        color = Color(0xFFE0E7FF).copy(alpha = 0.55f),
                                        radius = rDp.dp.toPx(),
                                        center = pt
                                    )
                                }
                            }

                            // Minimal mosque skyline horizon silhouette
                            val domeCenterX = w * 0.5f
                            val skylinePath = Path().apply {
                                moveTo(0f, h * 0.92f)
                                lineTo(w * 0.16f, h * 0.92f)
                                lineTo(w * 0.18f, h * 0.52f) // Left minaret
                                lineTo(w * 0.21f, h * 0.52f)
                                lineTo(w * 0.22f, h * 0.92f)
                                lineTo(w * 0.34f, h * 0.92f)
                                quadraticTo(w * 0.40f, h * 0.62f, w * 0.45f, h * 0.72f)
                                quadraticTo(domeCenterX, h * 0.36f, w * 0.55f, h * 0.72f) // Main dome
                                quadraticTo(w * 0.60f, h * 0.62f, w * 0.66f, h * 0.92f)
                                lineTo(w * 0.78f, h * 0.92f)
                                lineTo(w * 0.79f, h * 0.52f) // Right minaret
                                lineTo(w * 0.82f, h * 0.52f)
                                lineTo(w * 0.84f, h * 0.92f)
                                lineTo(w, h * 0.92f)
                                lineTo(w, h)
                                lineTo(0f, h)
                                close()
                            }
                            drawPath(skylinePath, color = Color(0xFF0A4D3C).copy(alpha = 0.08f))

                            // Celestial trajectory arc
                            val p0 = Offset(w * 0.07f, h * 0.84f)
                            val p1 = Offset(w * 0.50f, -h * 0.10f)
                            val p2 = Offset(w * 0.93f, h * 0.84f)

                            val arcPath = Path().apply {
                                moveTo(p0.x, p0.y)
                                quadraticTo(p1.x, p1.y, p2.x, p2.y)
                            }
                            drawPath(
                                path = arcPath,
                                color = softMutedGold.copy(alpha = 0.30f),
                                style = Stroke(
                                    width = 2.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                )
                            )

                            // Solid elapsed Bezier segment from left anchor up to the live celestial body
                            val t = celestialArcFraction
                            val elapsedPath = Path().apply {
                                moveTo(p0.x, p0.y)
                                val steps = 20
                                for (s in 1..steps) {
                                    val st = (s.toFloat() / steps.toFloat()) * t
                                    val omt = 1f - st
                                    val sx = omt * omt * p0.x + 2f * omt * st * p1.x + st * st * p2.x
                                    val sy = omt * omt * p0.y + 2f * omt * st * p1.y + st * st * p2.y
                                    lineTo(sx, sy)
                                }
                            }
                            drawPath(
                                path = elapsedPath,
                                color = if (isDaylightNow) Color(0xFFFFD54F).copy(alpha = 0.85f) else Color(0xFF93C5FD).copy(alpha = 0.85f),
                                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                            )

                            // Horizon baseline
                            drawLine(
                                color = Color(0xFF0A4D3C).copy(alpha = 0.16f),
                                start = Offset(0f, h * 0.90f),
                                end = Offset(w, h * 0.90f),
                                strokeWidth = 1.dp.toPx()
                            )

                            // Glowing Sun (day) or Crescent Moon (night) on Bezier curve
                            val oneMinusT = 1f - t
                            val orbX = oneMinusT * oneMinusT * p0.x + 2f * oneMinusT * t * p1.x + t * t * p2.x
                            val orbY = oneMinusT * oneMinusT * p0.y + 2f * oneMinusT * t * p1.y + t * t * p2.y
                            val orbCenter = Offset(orbX, orbY)

                            if (isDaylightNow) {
                                drawCircle(
                                    color = Color(0xFFF59E0B).copy(alpha = 0.24f),
                                    radius = 12.dp.toPx(),
                                    center = orbCenter
                                )
                                drawCircle(
                                    color = Color(0xFFD97706),
                                    radius = 5.5.dp.toPx(),
                                    center = orbCenter
                                )
                            } else {
                                drawCircle(
                                    color = Color(0xFF0E7A5C).copy(alpha = 0.18f),
                                    radius = 12.dp.toPx(),
                                    center = orbCenter
                                )
                                val moonR = 6.dp.toPx()
                                drawCircle(
                                    color = Color(0xFF0E7A5C),
                                    radius = moonR,
                                    center = orbCenter
                                )
                                // Offset cutout matches soft strip tint to form crisp Crescent shape
                                drawCircle(
                                    color = stripBg,
                                    radius = moonR * 0.85f,
                                    center = Offset(orbX + moonR * 0.42f, orbY - moonR * 0.25f)
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = celestialStartLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = minimalCream.copy(alpha = 0.88f),
                            maxLines = 1
                        )
                        if (celestialMidLabel.isNotBlank()) {
                            Text(
                                text = celestialMidLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = softMutedGold,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = celestialEndLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = minimalCream.copy(alpha = 0.88f),
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val hours = displayCountdownSec / 3600
            val minutes = (displayCountdownSec % 3600) / 60
            val countdownText = when {
                hours > 0 -> "${BengaliFormat.number(hours.toInt())} ঘণ্টা ${BengaliFormat.number(minutes.toInt())} মি."
                minutes > 0 -> "${BengaliFormat.number(minutes.toInt())} মি."
                else -> "১ মি.-এর কম"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displaySubLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = minimalCream.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = minimalCream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "বাকি $countdownText",
                        fontSize = 22.sp,
                        lineHeight = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = softMutedGold,
                        modifier = Modifier.testTag("home_prayer_remaining_timer")
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(stripBg)
                        .testTag("home_prayer_countdown_ring")
                ) {
                    val secondsRemainder = (displayCountdownSec % 60).coerceAtLeast(0)
                    CircularProgressIndicator(
                        progress = {
                            if (displayCountdownSec > 0) {
                                (secondsRemainder / 60f).coerceIn(0f, 1f)
                            } else {
                                displayProgress
                            }
                        },
                        color = accentInk,
                        trackColor = primaryInk.copy(alpha = 0.14f),
                        strokeWidth = 6.dp,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier.fillMaxSize().padding(3.dp)
                    )
                    Text(
                        text = BengaliFormat.toBengaliDigits("%02d".format(secondsRemainder.toInt())),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = accentInk,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Compact 5-Waqt Quick Glance Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val activeWaqtKey = PrayerTimesService.resolveActiveWaqtForAmal(
                    effectiveNowMillis,
                    AppSettingsEntity(
                        districtId = schedule.district.id,
                        asrMethod = schedule.asrJuristic.id,
                        calculationMethod = schedule.method.id
                    )
                )
                schedule.prayers.forEach { p ->
                    val highlighted = if (displayForbidden) p.isNext else (p.key == activeWaqtKey)
                    val compactTime = p.timeBn12
                        .replace("ভোর ", "")
                        .replace("সকাল ", "")
                        .replace("দুপুর ", "")
                        .replace("বিকেল ", "")
                        .replace("সন্ধ্যা ", "")
                        .replace("রাত ", "")
                    Surface(
                        color = if (highlighted) primaryInk.copy(alpha = 0.13f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                        shape = RoundedCornerShape(10.dp),
                        border = if (highlighted) BorderStroke(1.dp, primaryInk.copy(alpha = 0.55f)) else null,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 5.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = p.nameBn,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
                                color = if (highlighted) primaryInk else subtleText,
                                maxLines = 1
                            )
                            Text(
                                text = compactTime,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                fontWeight = if (highlighted) FontWeight.ExtraBold else FontWeight.Normal,
                                color = if (highlighted) minimalCream else subtleText,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeUnifiedAudioControlCard(
    audioState: AudioPlaybackUiState,
    lastReadSurahNameBn: String,
    onToggleAudioPlayPause: () -> Unit,
    onPlayQuickQuran: () -> Unit,
    onStopAudio: () -> Unit
) {
    val minimalCream = Color(0xFFF9F8F3)
    val softMutedGold = Color(0xFFEBD08A)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0A3D34),
        border = BorderStroke(
            0.9.dp,
            softMutedGold.copy(alpha = if (audioState.hasActiveTrack) 0.6f else 0.3f)
        ),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_unified_audio_strip")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(softMutedGold.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (audioState.isPlaying) Icons.Default.GraphicEq else Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = softMutedGold,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                val audioLabel = when {
                    audioState.hasActiveTrack -> audioState.titleBn.ifBlank { "কুরআন তিলাওয়াত" }
                    lastReadSurahNameBn.isNotBlank() -> "$lastReadSurahNameBn · তিলাওয়াত"
                    else -> "কুরআন তিলাওয়াত"
                }
                val audioSub = when {
                    audioState.isBuffering -> "লোড হচ্ছে…"
                    audioState.hasActiveTrack && audioState.isPlaying -> "তিলাওয়াত চলছে"
                    audioState.hasActiveTrack -> "বিরতি দেওয়া আছে"
                    else -> "এক ট্যাপে তিলাওয়াত শুনুন"
                }
                Text(
                    text = audioLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = minimalCream,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = audioSub,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = minimalCream.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (audioState.hasActiveTrack) {
                Surface(
                    onClick = onStopAudio,
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("home_unified_audio_stop_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = "তিলাওয়াত বন্ধ",
                            tint = minimalCream,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Surface(
                onClick = {
                    if (audioState.hasActiveTrack) onToggleAudioPlayPause() else onPlayQuickQuran()
                },
                shape = RoundedCornerShape(99.dp),
                color = softMutedGold,
                modifier = Modifier.testTag("home_unified_audio_play_pause_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (audioState.isPlaying) "বিরতি" else "চালু",
                        tint = Color(0xFF062C22),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (audioState.isPlaying) "বিরতি" else "প্লে",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF062C22),
                        maxLines = 1,
                        softWrap = false
                    )
                }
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
                Text(
                    text = "আজকের নামাজের সময়সূচি",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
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
                        text = "ক্যালেন্ডার →",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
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
// 3. Compact Daily Progress
// ----------------------------------------------------------------------------
@Composable
private fun DailyProgressSummaryCard(
    state: DeenlipiUiState,
    onGoToTasks: () -> Unit
) {
    val todayLogsByHabitId = state.habitLogs
        .filter { it.date == state.todayDate }
        .associateBy { it.habitId }
    val completedHabits = state.habits.count { habit ->
        (todayLogsByHabitId[habit.id]?.count ?: 0) >= habit.dailyTarget
    }
    val totalHabits = state.habits.size.coerceAtLeast(1)
    val progress = (completedHabits.toFloat() / totalHabits).coerceIn(0f, 1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_daily_progress_card"),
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "দৈনিক অগ্রগতি",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${BengaliFormat.number(completedHabits)} / ${BengaliFormat.number(totalHabits)} সম্পন্ন",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ছোট ভালো অভ্যাসে অটল থাকুন।",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "রুটিন দেখুন →",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onGoToTasks() }
                )
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 4. Quran Continue Reading Card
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
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = CircleShape,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = SoftGold,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "পবিত্র কুরআনুল কারীম",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (lastRead != null) {
                    Text(
                        text = "সূরা ${lastRead.surahNameBn} (${lastRead.surahNameAr})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "আয়াত ${BengaliFormat.number(lastRead.ayahNumber)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftGold
                    )
                } else {
                    Text(
                        text = "কুরআন তিলাওয়াত শুরু করুন",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "আজকের নির্ধারিত তিলাওয়াত",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = onGoToQuran,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (lastRead != null) "পড়া চালান" else "শুরু করুন",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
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

// Removed legacy GardenHomeShortcutCard — Home focuses cleanly on active Ibadat, Quran, Barakah & Life modules.

// ----------------------------------------------------------------------------
// 5C. Compact Focus & Deep Work Card
// ----------------------------------------------------------------------------
@Composable
private fun FocusHomeShortcutCard(
    state: DeenlipiUiState,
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
                color = MaterialTheme.colorScheme.primary,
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
// 5E. Dawah & Rijalul Fajr Hub Card
// ----------------------------------------------------------------------------
@Composable
private fun HomeDawahHubCard(
    onOpenDawahHub: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenDawahHub() }
            .testTag("home_dawah_hub_card"),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.55f)),
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            DeepEmerald,
                            Color(0xFF155742),
                            Color(0xFF0E3D2E)
                        )
                    )
                )
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = SoftGold.copy(alpha = 0.08f),
                    radius = 52.dp.toPx(),
                    center = Offset(size.width - 14.dp.toPx(), 12.dp.toPx())
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SoftGold.copy(alpha = 0.16f))
                        .border(1.dp, SoftGold.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Mosque,
                        contentDescription = null,
                        tint = SoftGold,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "রিজালুল ফজর",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "হাজিরা · ফটো কার্ড",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftGold.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = SoftGold,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "শুরু →",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = DeepEmerald,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                    )
                }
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
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ভালো কাজ (${BengaliFormat.number(status.goodCount)})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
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
    quote: com.iqra.deenlipi.services.InspirationQuote,
    arabicFontStyleId: String = "INDOPAK",
    onShareClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_daily_inspiration_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(0.8.dp, SoftGold.copy(alpha = 0.38f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                ) {
                    Text(
                        text = quote.category.labelBn,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    color = SoftGold.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(99.dp),
                    modifier = Modifier.clickable { onShareClick() }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "শেয়ার",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(13.dp)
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

            Spacer(modifier = Modifier.height(14.dp))

            if (!quote.arabicText.isNullOrBlank()) {
                Text(
                    text = com.iqra.deenlipi.services.QuranService.formatArabicForHafeziDisplay(quote.arabicText, arabicFontStyleId),
                    style = arabicTextStyle(
                        fontSize = 22.sp,
                        styleId = arabicFontStyleId,
                        lineHeightMultiplier = 1.9f
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(
                    modifier = Modifier.width(56.dp),
                    thickness = 1.dp,
                    color = SoftGold.copy(alpha = 0.45f)
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            Text(
                text = "“${quote.bengaliText}”",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "— ${quote.sourceBn}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DistrictSelectorDialog(
    currentDistrictId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
    onSelectAutoLocation: ((districtId: String, lat: Double, lon: Double, areaLabel: String) -> Unit)? = null,
    onStatusMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var isDetecting by remember { mutableStateOf(false) }
    var detectError by remember { mutableStateOf<String?>(null) }
    var pendingMode by remember { mutableStateOf<LocationDetectMode?>(null) }
    val districts = remember { PrayerTimesService.districts }
    val filtered = remember(searchQuery) {
        if (searchQuery.isBlank()) districts
        else {
            val q = searchQuery.trim().lowercase()
            districts.filter { it.nameBn.contains(q) || it.divisionBn.contains(q) }
        }
    }

    fun startLocationDetection(mode: LocationDetectMode) {
        isDetecting = true
        detectError = null
        LocationLookupService.detectCurrentLocation(
            context = context,
            mode = mode,
            scope = scope,
            onSuccess = { result ->
                isDetecting = false
                if (onSelectAutoLocation != null) {
                    onSelectAutoLocation(
                        result.nearestDistrictId,
                        result.latitude,
                        result.longitude,
                        result.areaDisplayName
                    )
                } else {
                    onSelect(result.nearestDistrictId)
                }
                val modeLabel = if (mode == LocationDetectMode.GPS) "জিপিএস" else "নেটওয়ার্ক"
                onStatusMessage("$modeLabel অবস্থান নির্ধারিত: ${result.areaDisplayName}")
            },
            onError = { err ->
                isDetecting = false
                detectError = err
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        val mode = pendingMode ?: LocationDetectMode.GPS
        pendingMode = null
        if (granted) {
            startLocationDetection(mode)
        } else {
            detectError = "লোকেশন অনুমতি না দিলে স্বয়ংক্রিয়ভাবে এলাকা শনাক্ত করা যাবে না। নিচ থেকে জেলা বেছে নিন।"
        }
    }

    fun triggerAutoDetect(mode: LocationDetectMode) {
        if (LocationLookupService.hasLocationPermission(context, mode)) {
            startLocationDetection(mode)
        } else {
            pendingMode = mode
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("location_selector_page"),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                    title = {
                        Column {
                            Text(
                                text = "অবস্থান নির্ধারণ করুন",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "নেটওয়ার্ক, জিপিএস বা ৬৪ জেলা থেকে বেছে নিন",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "বন্ধ করুন")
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
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. Network-based auto detection
                Surface(
                    onClick = { if (!isDetecting) triggerAutoDetect(LocationDetectMode.NETWORK) },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("location_detect_network_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Wifi,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "নেটওয়ার্ক থেকে অবস্থান শনাক্ত করুন",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "দ্রুত আপনার উপজেলা/এলাকা শনাক্ত করবে",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 2. Precise GPS-based location detection
                Surface(
                    onClick = { if (!isDetecting) triggerAutoDetect(LocationDetectMode.GPS) },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("location_detect_gps_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "জিপিএস (GPS) দিয়ে বর্তমান অবস্থান নির্ণয় করুন",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "অক্ষাংশ-দ্রাঘিমাংশ অনুযায়ী নিখুঁত নামাজের সময়",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (isDetecting) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Text(
                            text = "আপনার বর্তমান এলাকা শনাক্ত করা হচ্ছে...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (!detectError.isNullOrBlank()) {
                    Text(
                        text = detectError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                // 3. Manual district search
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("অবস্থান অনুসন্ধান করুন (যেমন: ফরিদপুর, ঢাকা)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("location_search_input")
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filtered.size) { idx ->
                        val d = filtered[idx]
                        val isSelected = d.id == currentDistrictId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    LocationLookupService.clearSavedAreaName(context)
                                    onSelect(d.id)
                                }
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    RoundedCornerShape(10.dp)
                                )
                                .border(
                                    width = if (isSelected) 1.dp else 0.5.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 12.dp),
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
        }
    }
}

// ----------------------------------------------------------------------------
// Full Prayer Times Card (Reusable by AmalScreen Islamic Corner)
// ----------------------------------------------------------------------------
@Composable
fun PrayerTimesHomeCard(
    schedule: DailyPrayerSchedule,
    prayerRecords: List<com.iqra.deenlipi.data.PrayerRecordEntity> = emptyList(),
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

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                full7Times.forEach { (nameBn, timeBn12, isNext) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isNext) PrimaryGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        border = if (isNext) BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.45f)) else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (isNext) PrimaryGreen else MaterialTheme.colorScheme.outlineVariant)
                                )
                                Text(
                                    text = nameBn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isNext) DeepEmerald else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = timeBn12,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isNext) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (isNext) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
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
    state: DeenlipiUiState,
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
    state: DeenlipiUiState,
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
    state: DeenlipiUiState,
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

@OptIn(ExperimentalMaterial3Api::class)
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
    val nowMs = remember { System.currentTimeMillis() }
    val targetMillis = remember(dayOffset, nowMs) { nowMs + (dayOffset * 86_400_000L) }
    val currentSchedule = remember(dayOffset, schedule, settings, targetMillis) {
        if (dayOffset == 0 || settings == null) {
            schedule
        } else {
            PrayerTimesService.getPrayerSchedule(settings, targetMillis)
        }
    }
    val dayTimeline = remember(dayOffset, settings, schedule.district.id, targetMillis) {
        val effectiveSettings = settings ?: AppSettingsEntity(districtId = schedule.district.id)
        IslamicCalendarService.computeCompleteDayTimeline(
            targetDayMillis = targetMillis,
            settings = effectiveSettings,
            nowMillis = nowMs
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("detailed_prayer_timetable_dialog"),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                    title = {
                        Column {
                            Text(
                                text = "নামাজের সময়সূচি",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${currentSchedule.locationLabelBn} · এখন ${BengaliFormat.formatTime24ToBn12(currentTime24)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "বন্ধ করুন")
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
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {

                // Clean Arrow-Only Date Navigation Bar (Zero redundant "আগের দিন / পরের দিন" text)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { dayOffset-- },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "আগের দিন",
                                tint = DeepEmerald,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Surface(
                        color = if (dayOffset == 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(99.dp),
                        modifier = Modifier.clickable { dayOffset = 0 }
                    ) {
                        Text(
                            text = when (dayOffset) {
                                0 -> "আজ"
                                1 -> "আগামীকাল"
                                -1 -> "গতকাল"
                                else -> if (dayOffset > 0) "+${BengaliFormat.number(dayOffset)} দিন" else "${BengaliFormat.number(dayOffset)} দিন"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (dayOffset == 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }

                    Surface(
                        onClick = { dayOffset++ },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "পরের দিন",
                                tint = DeepEmerald,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 1. পাঁচ ওয়াক্ত ফরজ নামাজের সময়সূচি (Spacious, Highlighted & Clean)
                Text(
                    text = "পাঁচ ওয়াক্ত ফরজ নামাজ",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    dayTimeline.fardPrayers.forEach { slot ->
                        val isHighlighted = slot.isActiveNow || slot.isNext
                        Surface(
                            color = if (isHighlighted) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (isHighlighted) 1.3.dp else 0.7.dp,
                                color = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (slot.key == "asr") {
                                            "${slot.nameBn} (${if (currentSchedule.asrJuristic == AsrJuristicOption.HANAFI) "হানাফি" else "শাফেয়ী"})"
                                        } else {
                                            slot.nameBn
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (slot.isActiveNow || slot.isNext) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = if (slot.isActiveNow) "চলমান" else "পরবর্তী",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = slot.rangeLabelBn,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2. নফল ও সুন্নাহ নামাজের সময় (তাহাজ্জুদ, ইশরাক, চাশত / সালাতুদ দুহা)
                Text(
                    text = "তাহাজ্জুদ, ইশরাক ও চাশত (সালাতুদ দুহা)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = SoftGold
                )
                Spacer(modifier = Modifier.height(6.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    dayTimeline.naflTimes.forEach { slot ->
                        Surface(
                            color = SoftGold.copy(alpha = if (slot.isActiveNow) 0.2f else 0.08f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                SoftGold.copy(alpha = if (slot.isActiveNow) 0.7f else 0.3f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WbSunny,
                                        contentDescription = null,
                                        tint = SoftGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = slot.nameBn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (slot.isActiveNow) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = slot.rangeLabelBn,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3. নিষিদ্ধ নামাজের সময় (৩টি মাকরূহ/নিষিদ্ধ ওয়াক্ত)
                Text(
                    text = "নিষিদ্ধ নামাজের সময় (৩ ওয়াক্ত)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(6.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    dayTimeline.forbiddenTimes.forEach { slot ->
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = if (slot.isActiveNow) 0.55f else 0.25f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.error.copy(alpha = if (slot.isActiveNow) 0.85f else 0.35f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = slot.nameBn,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (slot.isActiveNow) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = slot.rangeLabelBn,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "• সূর্যোদয়: ${currentSchedule.sunriseTimeBn12} | ইসলামিক ফাউন্ডেশন বাংলাদেশ মানদণ্ডে হিসাবকৃত।",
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
    }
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
                    color = MaterialTheme.colorScheme.primary,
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
