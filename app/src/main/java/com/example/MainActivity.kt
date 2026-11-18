package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.DinlipiDatabase
import com.example.data.repositories.DinlipiRepository
import com.example.services.ActiveFocusStatus
import com.example.services.DinlipiAudioController
import com.example.services.FocusCategory
import com.example.services.FocusTimerEngine
import com.example.services.GardenType
import com.example.services.IslamicAcademyService
import com.example.services.NotificationDeepLink
import com.example.services.QuranService
import com.example.services.ReminderService
import com.example.services.AlarmTriggerState
import com.example.services.SmartAlarmAudioPlayer
import com.example.services.SmartAlarmService
import com.example.state.DinlipiViewModel
import com.example.state.RamadanChecklistField
import com.example.ui.components.FirstLaunchOnboardingDialog
import com.example.ui.components.InAppReminderOverlayDialog
import com.example.ui.dialogs.AlarmDismissChallengeDialog
import com.example.ui.screens.AmalScreen
import com.example.ui.screens.AudioAttributionScreen
import com.example.ui.screens.AudioLibraryScreen
import com.example.ui.screens.DigitalTasbihScreen
import com.example.ui.screens.FocusSessionScreen
import com.example.ui.screens.GardenScreen
import com.example.ui.screens.HafeziPdfReaderScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InteractiveLessonScreen
import com.example.ui.screens.IslamicAcademyScreen
import com.example.ui.screens.MasnunDuaScreen
import com.example.ui.screens.MiniAudioPlayerBar
import com.example.ui.screens.MorningEveningAdhkarScreen
import com.example.ui.screens.MyLifeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.ProphetLifestyleScreen
import com.example.ui.screens.RamadanScreen
import com.example.ui.theme.DinlipiTheme

class MainActivity : ComponentActivity() {
    private var pendingNotificationDeepLink by mutableStateOf<NotificationDeepLink?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Reconcile any expired or stale alarm records on app startup
        SmartAlarmService.reconcileExpiredAlarms(applicationContext)

        // Idempotent: Only process incoming alarm intent on fresh launch (never on rotation/recreation)
        if (savedInstanceState == null) {
            handleIncomingAlarmIntent(intent)
        }
        pendingNotificationDeepLink = ReminderService.extractNotificationDeepLink(intent)

        val database = DinlipiDatabase.getInstance(applicationContext)
        val repository = DinlipiRepository(database.dao())

        setContent {
            val viewModel: DinlipiViewModel = viewModel(
                factory = DinlipiViewModel.provideFactory(repository)
            )
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            DinlipiTheme(darkTheme = state.settings.darkThemeEnabled) {
                DinlipiAppRoot(
                    viewModel = viewModel,
                    pendingNotificationLink = pendingNotificationDeepLink,
                    onConsumeNotificationLink = {
                        pendingNotificationDeepLink = null
                        ReminderService.clearNotificationDeepLinkExtras(intent)
                        clearAlarmIntentExtras(intent)
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingAlarmIntent(intent)
        val extracted = ReminderService.extractNotificationDeepLink(intent)
        if (extracted != null) {
            pendingNotificationDeepLink = extracted
        }
    }

    private fun handleIncomingAlarmIntent(intent: Intent?) {
        if (intent == null) return
        val alarmId = intent.getStringExtra(SmartAlarmService.EXTRA_ALARM_ID)
            ?: intent.getStringExtra("id")
        if (alarmId.isNullOrBlank()) return

        val triggerToken = intent.getStringExtra(SmartAlarmService.EXTRA_TRIGGER_TOKEN)
        val scheduledEpoch = intent.getLongExtra(SmartAlarmService.EXTRA_SCHEDULED_EPOCH, 0L)

        // Clear intent extras immediately to prevent replay on activity rotation or reopening
        clearAlarmIntentExtras(intent)

        val target = SmartAlarmService.getAlarms(applicationContext).find { it.id == alarmId }
            ?: SmartAlarmService.getDefaultAlarms().find { it.id == alarmId }
            ?: return

        // 1. If this exact alarm is already active in the UI, do not restart audio
        if (SmartAlarmService.activeTriggeredAlarm.value?.id == target.id) {
            return
        }

        // 2. If token is provided and already DISMISSED or MISSED: do not replay
        if (triggerToken != null) {
            val state = SmartAlarmService.getTriggerState(applicationContext, triggerToken)
            if (state == AlarmTriggerState.DISMISSED || state == AlarmTriggerState.MISSED) {
                return
            }
        }

        // 3. Overdue check: if scheduled time passed beyond grace period (15m), do not ring
        val now = System.currentTimeMillis()
        if (scheduledEpoch > 0L && now - scheduledEpoch > SmartAlarmService.ALARM_DELIVERY_GRACE_PERIOD_MS) {
            if (triggerToken != null) {
                SmartAlarmService.setTriggerState(applicationContext, triggerToken, AlarmTriggerState.MISSED)
            }
            return
        }

        // 4. If audio is actively ringing from background receiver (user tapped notification):
        if (SmartAlarmAudioPlayer.isPlaying()) {
            SmartAlarmService.setActiveAlarmForUi(target)
            return
        }

        // 5. Otherwise trigger cleanly (e.g. in-app test run)
        SmartAlarmService.triggerAlarm(applicationContext, target, triggerToken, scheduledEpoch)
    }

    private fun clearAlarmIntentExtras(intent: Intent?) {
        if (intent == null) return
        intent.removeExtra(SmartAlarmService.EXTRA_ALARM_ID)
        intent.removeExtra("id")
        intent.removeExtra(SmartAlarmService.EXTRA_TRIGGER_TOKEN)
        intent.removeExtra(SmartAlarmService.EXTRA_SCHEDULED_EPOCH)
    }
}

private data class BottomNavItem(
    val labelBn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@Composable
fun DinlipiAppRoot(
    viewModel: DinlipiViewModel,
    pendingNotificationLink: NotificationDeepLink? = null,
    onConsumeNotificationLink: () -> Unit = {}
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedLifeSubTab by viewModel.selectedLifeSubTab.collectAsStateWithLifecycle()
    val selectedAmalSubTab by viewModel.selectedAmalSubTab.collectAsStateWithLifecycle()
    val selectedProgressSubTab by viewModel.selectedProgressSubTab.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val showOverlayNudge by viewModel.showOverlayNudge.collectAsStateWithLifecycle()
    val backupPreview by viewModel.backupPreview.collectAsStateWithLifecycle()

    val quranBookmarks by viewModel.quranBookmarks.collectAsStateWithLifecycle()
    val quranHistory by viewModel.quranHistory.collectAsStateWithLifecycle()
    val quranLastRead by viewModel.quranLastRead.collectAsStateWithLifecycle()
    val quranGoal by viewModel.quranGoal.collectAsStateWithLifecycle()
    val favoriteDuaIds by viewModel.favoriteDuaIds.collectAsStateWithLifecycle()
    val ramadanLogs by viewModel.ramadanLogs.collectAsStateWithLifecycle()
    val ramadanStats by viewModel.ramadanStats.collectAsStateWithLifecycle()
    val quranDailyAyahProgress by viewModel.quranDailyAyahProgress.collectAsStateWithLifecycle()
    val quranDailyProgressSummary by viewModel.quranDailyProgressSummary.collectAsStateWithLifecycle()
    val quranWeeklyProgress by viewModel.quranWeeklyProgress.collectAsStateWithLifecycle()
    val wellbeingState by viewModel.wellbeingState.collectAsStateWithLifecycle()
    val academyProgress by viewModel.academyProgress.collectAsStateWithLifecycle()
    val academyStats by viewModel.academyStats.collectAsStateWithLifecycle()
    val focusPhaseCueEvent by viewModel.focusPhaseCueEvent.collectAsStateWithLifecycle()
    val audioState by DinlipiAudioController.uiState.collectAsStateWithLifecycle()
    val activeTriggeredAlarm by SmartAlarmService.activeTriggeredAlarm.collectAsStateWithLifecycle()
    val surahsMeta = remember { QuranService.getSurahsMeta(context) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    LaunchedEffect(focusPhaseCueEvent) {
        val event = focusPhaseCueEvent ?: return@LaunchedEffect
        ReminderService.playFocusCompletionCue(
            context = context,
            soundEnabled = state.settings.pomodoroSoundEnabled,
            vibrationEnabled = state.settings.pomodoroVibrationEnabled
        )
        val nextSession = event.activeNextSession
        if (nextSession != null && nextSession.status == ActiveFocusStatus.RUNNING) {
            val nowWall = System.currentTimeMillis()
            val endMs = FocusTimerEngine.targetEndWallMs(
                session = nextSession,
                nowWallMs = nowWall,
                nowMonoMs = FocusTimerEngine.currentMonotonicMs(nowWall)
            )
            if (endMs != null) {
                ReminderService.scheduleFocusCompletionAlert(
                    context = context,
                    targetEndWallMs = endMs,
                    sessionUuid = nextSession.sessionUuid,
                    categoryTitleBn = nextSession.topicTitle,
                    settings = state.settings,
                    sessionPhase = nextSession.sessionPhase
                )
            }
        }
        viewModel.consumeFocusPhaseCueEvent(event.eventId)
    }

    var activeFullScreen by remember { mutableStateOf<String?>(null) }
    var attributionReturnScreen by remember { mutableStateOf<String?>(null) }
    var askedAudioNotifPermission by remember { mutableStateOf(false) }

    val audioNotifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Audio playback proceeds regardless; media notification displays if granted */ }

    fun requestAudioNotificationIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !askedAudioNotifPermission &&
            !ReminderService.hasNotificationPermission(context)
        ) {
            askedAudioNotifPermission = true
            audioNotifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    var wasStoppedInBackground by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    wasStoppedInBackground = true
                    DinlipiAudioController.persistCurrentPositionSnapshot()
                }
                Lifecycle.Event.ON_START -> {
                    if (wasStoppedInBackground) {
                        wasStoppedInBackground = false
                        DinlipiAudioController.reconnectIfServiceRunning(
                            context = context,
                            restoreMiniPlayer = true
                        )
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            DinlipiAudioController.releaseController()
            if ((context as? Activity)?.isChangingConfigurations != true) {
                DinlipiAudioController.setPersistCallback(null)
            }
        }
    }

    LaunchedEffect(state.isInitialized) {
        DinlipiAudioController.setPersistCallback { type, trackId, reciterId, surahNum, posMs ->
            viewModel.persistLastAudioPlayback(type.id, trackId, reciterId, surahNum, posMs)
        }
        if (state.isInitialized) {
            val isConfigChange = (context as? Activity)?.isChangingConfigurations == true
            DinlipiAudioController.reconnectIfServiceRunning(
                context = context,
                restoreMiniPlayer = !isConfigChange
            )
            DinlipiAudioController.restoreSavedStateIfIdle(
                lastAudioType = state.settings.lastAudioType,
                lastAudioTrackId = state.settings.lastAudioTrackId,
                lastAudioReciterId = state.settings.lastAudioReciterId,
                lastAudioSurahNumber = state.settings.lastAudioSurahNumber,
                lastAudioPositionMs = state.settings.lastAudioPositionMs,
                surahs = surahsMeta
            )
            // One-time Sprint 3.0 upgrade from legacy UTHMANI default to Indo-Pak Lateef script
            val fontPrefs = context.getSharedPreferences("dinlipi_font_migration_prefs", android.content.Context.MODE_PRIVATE)
            if (!fontPrefs.getBoolean("sprint_30_indopak_migrated", false)) {
                fontPrefs.edit().putBoolean("sprint_30_indopak_migrated", true).apply()
                if (state.settings.quranArabicFontStyle == com.example.ui.theme.QuranArabicScriptStyle.UTHMANI.id) {
                    viewModel.updateQuranArabicFontStyle(com.example.ui.theme.QuranArabicScriptStyle.INDOPAK.id)
                }
            }
            // Ensure scheduled prayer, gentle, garden & running focus alarms stay registered across app launches
            ReminderService.syncScheduledReminders(context, state.settings)
            val activeFocus = state.activeFocusSession
            if (activeFocus != null && activeFocus.status == ActiveFocusStatus.RUNNING) {
                val nowWall = System.currentTimeMillis()
                val endMs = FocusTimerEngine.targetEndWallMs(
                    session = activeFocus,
                    nowWallMs = nowWall,
                    nowMonoMs = FocusTimerEngine.currentMonotonicMs(nowWall)
                )
                if (endMs != null && endMs > nowWall + 1_000L) {
                    ReminderService.scheduleFocusCompletionAlert(
                        context = context,
                        targetEndWallMs = endMs,
                        sessionUuid = activeFocus.sessionUuid,
                        categoryTitleBn = FocusCategory.fromId(activeFocus.category).titleBn,
                        settings = state.settings,
                        sessionPhase = activeFocus.sessionPhase
                    )
                }
            }
        }
        if (state.isInitialized && state.activeFocusSession?.status == ActiveFocusStatus.AWAITING_COMPLETION) {
            activeFullScreen = "focus_session"
        }
    }

    LaunchedEffect(state.isInitialized, pendingNotificationLink) {
        val link = pendingNotificationLink ?: return@LaunchedEffect
        if (!state.isInitialized) return@LaunchedEffect
        if (link.tabIndex != null) {
            viewModel.navigateToModuleDestination(link.tabIndex, link.subTabIndex)
        }
        val targetFull = link.fullScreenRoute
        activeFullScreen = when {
            targetFull == "focus_session" && state.activeFocusSession == null -> {
                viewModel.navigateToModuleDestination(1, 3)
                null
            }
            !targetFull.isNullOrBlank() -> targetFull
            else -> null
        }
        onConsumeNotificationLink()
    }

    // Handle system Back button on full-screen modals or non-Home tabs
    BackHandler(enabled = activeFullScreen != null) {
        if (activeFullScreen == "audio_attribution") {
            activeFullScreen = attributionReturnScreen
            attributionReturnScreen = null
        } else {
            activeFullScreen = null
        }
    }

    BackHandler(enabled = activeFullScreen == null && selectedTab != 0) {
        viewModel.selectTab(0)
    }

    val navItems = remember {
        listOf(
            BottomNavItem("হোম", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            BottomNavItem("জীবন", Icons.AutoMirrored.Filled.EventNote, Icons.AutoMirrored.Outlined.EventNote, "nav_life"),
            BottomNavItem("আমল", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "nav_amal"),
            BottomNavItem("অগ্রগতি", Icons.Filled.Assessment, Icons.Outlined.Assessment, "nav_progress"),
            BottomNavItem("প্রোফাইল", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            val isHafeziReaderActive = activeFullScreen?.startsWith("hafezi_pdf") == true
            if (!isHafeziReaderActive) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    MiniAudioPlayerBar(
                        audioState = audioState,
                        onOpenAudioLibrary = { activeFullScreen = "audio_library_0" },
                        onTogglePlayPause = { DinlipiAudioController.togglePlayPause(context, surahsMeta) },
                        onRetry = { DinlipiAudioController.retryCurrentTrack(context, surahsMeta) },
                        onSkipNext = { DinlipiAudioController.skipToNext(context, surahsMeta) },
                        onDismiss = { DinlipiAudioController.dismissMiniPlayer() },
                        onStop = { DinlipiAudioController.stopPlayback(context) }
                    )
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 6.dp
                    ) {
                        navItems.forEachIndexed { index, item ->
                            val selected = selectedTab == index
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    activeFullScreen = null
                                    viewModel.selectTab(index)
                                },
                                modifier = Modifier.testTag(item.tag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.labelBn
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.labelBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        val isHafeziReaderActive = activeFullScreen?.startsWith("hafezi_pdf") == true
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isHafeziReaderActive) Modifier else Modifier.padding(innerPadding)
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            // Centered max-width 520.dp container for responsive tablet/desktop ergonomics (except full-screen PDF reader)
            Box(
                modifier = Modifier
                    .then(
                        if (isHafeziReaderActive) Modifier.fillMaxSize() else Modifier.widthIn(max = 520.dp).fillMaxWidth()
                    )
            ) {
                if (activeFullScreen != null) {
                    when {
                        activeFullScreen!!.startsWith("adhkar") -> {
                            val period = if (activeFullScreen == "adhkar_EVENING") "EVENING" else "MORNING"
                            MorningEveningAdhkarScreen(
                                initialPeriod = period,
                                todayDate = state.todayDate,
                                adhkarLogs = state.morningEveningAdhkarLogs,
                                arabicFontStyleId = state.settings.quranArabicFontStyle,
                                onToggleAdhkar = { date, p, id, comp ->
                                    viewModel.toggleMorningEveningAdhkar(date, p, id, comp)
                                },
                                onBack = { activeFullScreen = null }
                            )
                        }
                        activeFullScreen == "tasbih" -> {
                            DigitalTasbihScreen(
                                dhikrs = state.dhikrs,
                                activeDhikrId = state.activeDhikrId,
                                tasbihSessions = state.tasbihSessions,
                                onSelectDhikr = { viewModel.selectDhikr(it) },
                                onIncrementDhikr = { d, t -> viewModel.incrementDhikrCount(d, t) },
                                onDecrementDhikr = { d -> viewModel.decrementDhikrCount(d) },
                                onResetDhikr = { d, t -> viewModel.resetDhikrSession(d, t) },
                                onSaveCustomDhikr = { n, ar, pr, m, t -> viewModel.saveCustomDhikr(n, ar, pr, m, t) },
                                onDeleteCustomDhikr = { viewModel.deleteCustomDhikr(it) },
                                onBack = { activeFullScreen = null },
                                initialSoundEnabled = state.settings.tasbihCompletionSoundEnabled,
                                initialHapticEnabled = state.settings.tasbihVibration,
                                arabicFontStyleId = state.settings.quranArabicFontStyle,
                                onUpdateDhikrTarget = { d, t -> viewModel.updateDhikrTarget(d, t) },
                                onToggleSoundEnabled = { enabled -> viewModel.toggleTasbihCompletionSound(enabled) },
                                onToggleHapticEnabled = { vib ->
                                    viewModel.updateSettings { it.copy(tasbihVibration = vib) }
                                }
                            )
                        }
                        activeFullScreen == "focus_session" -> {
                            FocusSessionScreen(
                                snapshot = state.focusTimerSnapshot,
                                darkThemeEnabled = state.settings.darkThemeEnabled,
                                quranBookmarks = quranBookmarks,
                                quranGoal = quranGoal,
                                onPause = { viewModel.pauseFocusSession(context) },
                                onResume = { viewModel.resumeFocusSession(context) },
                                onFinishEarly = { viewModel.finishFocusSessionEarly(context) },
                                onFinalize = { finalStatus, note ->
                                    viewModel.finalizeFocusSession(
                                        context = context,
                                        status = finalStatus,
                                        reflectionNote = note,
                                        onDone = { activeFullScreen = null }
                                    )
                                },
                                onToggleQuranBookmark = { s, a, name, note ->
                                    viewModel.toggleQuranBookmark(s, a, name, note)
                                },
                                onRecordQuranRead = { s, a, nameBn, nameAr ->
                                    viewModel.recordQuranRead(s, a, nameBn, nameAr)
                                },
                                onUpdateQuranDisplaySettings = { ar, bn, tr ->
                                    viewModel.updateQuranDisplaySettings(ar, bn, tr)
                                },
                                onBackToDashboard = { activeFullScreen = null },
                                quranDailySummary = quranDailyProgressSummary,
                                quranDailyProgressEntries = quranDailyAyahProgress,
                                pomodoroEnabled = state.settings.pomodoroEnabled,
                                onSaveAndStartBreak = { note ->
                                    viewModel.saveFocusAndStartBreak(context, note)
                                },
                                onExtendBreak = {
                                    viewModel.extendActiveBreak(context)
                                },
                                onSkipOrFinishBreak = { startNext ->
                                    viewModel.finishOrSkipBreak(
                                        context = context,
                                        startNextFocus = startNext,
                                        onDone = {
                                            if (!startNext) activeFullScreen = null
                                        }
                                    )
                                },
                                arabicFontStyleId = state.settings.quranArabicFontStyle,
                                onSelectArabicFontStyle = { styleId ->
                                    viewModel.updateQuranArabicFontStyle(styleId)
                                },
                                onPauseBackgroundAudio = { DinlipiAudioController.pauseIfPlaying() },
                                onOpenFullAudioLibrary = { activeFullScreen = "audio_library_0" },
                                isGlobalAudioPlaying = audioState.isPlaying
                            )
                        }
                        activeFullScreen!!.startsWith("garden") -> {
                            val initType = if (activeFullScreen == "garden_LIFE") {
                                GardenType.LIFE
                            } else {
                                GardenType.JANNAH
                            }
                            GardenScreen(
                                state = state,
                                initialGardenType = initType,
                                onRecordVerifiedJannahDhikr = { dhikrId ->
                                    viewModel.recordVerifiedJannahDhikr(dhikrId)
                                },
                                onUpdateSettings = { transform ->
                                    viewModel.updateSettings(context, transform)
                                },
                                onNavigateToModule = { tabIdx, subTabIdx ->
                                    activeFullScreen = null
                                    viewModel.navigateToModuleDestination(tabIdx, subTabIdx)
                                },
                                onSyncLifeSnapshot = { viewModel.syncLifeGrowthSnapshot() },
                                onShowToast = { viewModel.showToast(it) },
                                onBack = { activeFullScreen = null }
                            )
                        }
                        activeFullScreen!!.startsWith("audio_library") -> {
                            val initTab = if (activeFullScreen == "audio_library_1") 1 else 0
                            AudioLibraryScreen(
                                audioState = audioState,
                                preferredReciterId = state.settings.lastAudioReciterId.ifBlank { "alafasy" },
                                arabicFontStyleId = state.settings.quranArabicFontStyle,
                                initialTab = initTab,
                                onSelectReciter = { reciterId ->
                                    viewModel.updateSettings { it.copy(lastAudioReciterId = reciterId) }
                                },
                                onPlayQuranSurah = { surah, all, recId ->
                                    requestAudioNotificationIfNeeded()
                                    DinlipiAudioController.playQuranSurah(context, surah, all, recId)
                                },
                                onPlayNasheed = { track ->
                                    requestAudioNotificationIfNeeded()
                                    DinlipiAudioController.playNasheedTrack(context, track)
                                },
                                onTogglePlayPause = {
                                    DinlipiAudioController.togglePlayPause(context, surahsMeta)
                                },
                                onRetry = {
                                    DinlipiAudioController.retryCurrentTrack(context, surahsMeta)
                                },
                                onSeekTo = { posMs -> DinlipiAudioController.seekTo(posMs) },
                                onSkipNext = { DinlipiAudioController.skipToNext(context, surahsMeta) },
                                onSkipPrevious = { DinlipiAudioController.skipToPrevious(context, surahsMeta) },
                                onStop = { DinlipiAudioController.stopPlayback(context) },
                                onOpenSurahInReader = { _ ->
                                    activeFullScreen = null
                                    viewModel.selectTab(2)
                                    viewModel.selectAmalSubTab(1)
                                },
                                onOpenAttribution = {
                                    attributionReturnScreen = activeFullScreen
                                    activeFullScreen = "audio_attribution"
                                },
                                onBack = { activeFullScreen = null },
                                onResumeBookmark = {
                                    requestAudioNotificationIfNeeded()
                                    DinlipiAudioController.resumeFromBookmark(context, surahsMeta)
                                },
                                onDismissBookmark = {
                                    DinlipiAudioController.dismissResumeBookmark()
                                }
                            )
                        }
                        activeFullScreen == "audio_attribution" -> {
                            AudioAttributionScreen(
                                onBack = {
                                    activeFullScreen = attributionReturnScreen
                                    attributionReturnScreen = null
                                }
                            )
                        }
                        activeFullScreen == "dua_library" -> {
                            MasnunDuaScreen(
                                favoriteDuaIds = favoriteDuaIds,
                                habits = state.habits,
                                arabicFontStyleId = state.settings.quranArabicFontStyle,
                                onToggleFavorite = { duaId -> viewModel.toggleFavoriteDua(duaId) },
                                onAddDuaToAmal = { dua, target, updateIfExists ->
                                    viewModel.addDuaToAmal(dua, target, updateIfExists)
                                },
                                onBack = { activeFullScreen = null }
                            )
                        }
                        activeFullScreen == "ramadan_mode" -> {
                            RamadanScreen(
                                state = state,
                                ramadanLogs = ramadanLogs,
                                ramadanStats = ramadanStats,
                                onToggleRamadanMode = { enabled -> viewModel.toggleRamadanMode(enabled) },
                                onAdjustHijriOffset = { delta -> viewModel.adjustRamadanHijriOffset(delta) },
                                onToggleField = { dateKey, field, dayNo ->
                                    viewModel.toggleRamadanChecklistField(dateKey, field, dayNo)
                                },
                                onSetTaraweehRakat = { dateKey, rakat, dayNo ->
                                    viewModel.setRamadanTaraweehRakat(dateKey, rakat, dayNo)
                                },
                                onSetJuzCompleted = { dateKey, juz, dayNo ->
                                    viewModel.setRamadanJuzCompleted(dateKey, juz, dayNo)
                                },
                                onOpenQuranReader = {
                                    activeFullScreen = null
                                    viewModel.selectTab(2)
                                    viewModel.selectAmalSubTab(1)
                                },
                                onSelectDistrict = { distId ->
                                    viewModel.updateSettings(context) { it.copy(districtId = distId, useGpsCoordinates = false) }
                                },
                                onBack = { activeFullScreen = null }
                            )
                        }
                        activeFullScreen == "academy" -> {
                            IslamicAcademyScreen(
                                stats = academyStats,
                                progressList = academyProgress,
                                onOpenLesson = { lessonId ->
                                    activeFullScreen = "academy_lesson_$lessonId"
                                },
                                onBack = { activeFullScreen = null }
                            )
                        }
                        activeFullScreen!!.startsWith("academy_lesson_") -> {
                            val lessonId = activeFullScreen!!.removePrefix("academy_lesson_")
                            val lesson = IslamicAcademyService.getLessonById(lessonId)
                            if (lesson != null) {
                                InteractiveLessonScreen(
                                    lesson = lesson,
                                    arabicFontStyleId = state.settings.quranArabicFontStyle,
                                    quizSoundEnabled = state.settings.quizFeedbackSoundEnabled,
                                    quizVoiceEnabled = state.settings.quizSpokenAlhamdulillahEnabled,
                                    quizHapticEnabled = state.settings.quizFeedbackHapticEnabled,
                                    taskCompletionSoundEnabled = state.settings.taskCompletionSoundEnabled,
                                    onLessonCompleted = { score, xp ->
                                        viewModel.completeAcademyLesson(
                                            lessonId = lesson.id,
                                            unitId = lesson.unitId,
                                            scorePercent = score,
                                            xpEarned = xp
                                        )
                                    },
                                    onClose = { activeFullScreen = "academy" }
                                )
                            } else {
                                activeFullScreen = "academy"
                            }
                        }
                        activeFullScreen == "prophet_lifestyle" -> {
                            ProphetLifestyleScreen(
                                todayDateKey = state.todayDate,
                                onBack = { activeFullScreen = null }
                            )
                        }
                        activeFullScreen!!.startsWith("hafezi_pdf") -> {
                            val targetPage = activeFullScreen!!.removePrefix("hafezi_pdf_").toIntOrNull()
                            HafeziPdfReaderScreen(
                                initialPage = targetPage,
                                onBack = { activeFullScreen = null },
                                onSwitchToDigitalReader = { targetSurah ->
                                    activeFullScreen = null
                                    viewModel.selectTab(2)
                                    viewModel.selectAmalSubTab(1)
                                }
                            )
                        }
                    }
                } else {
                    when (selectedTab) {
                        0 -> HomeScreen(
                            state = state,
                            quranLastRead = quranLastRead,
                            onBellClick = { viewModel.triggerInAppOverlayCheck() },
                            onSettingsClick = { viewModel.selectTab(4) },
                            onDismissBannerToday = { viewModel.dismissBannerForToday() },
                            onNavigateToPendingItem = { tabIdx -> viewModel.selectTab(tabIdx) },
                            onSaveDeed = { id, type, title -> viewModel.saveDeed(id, type, title) },
                            onDeleteDeed = { id -> viewModel.deleteDeed(id) },
                            onOpenShareCard = { viewModel.navigateToShare30DayCard() },
                            onSelectDistrict = { distId ->
                                viewModel.updateSettings(context) { it.copy(districtId = distId, useGpsCoordinates = false) }
                            },
                            onToggleTaskDone = { task -> viewModel.toggleTaskDone(task) },
                            onGoToTasks = {
                                viewModel.selectTab(1)
                                viewModel.selectLifeSubTab(1)
                            },
                            onGoToPrayerTracker = {
                                viewModel.selectTab(2)
                                viewModel.selectAmalSubTab(0)
                            },
                            onGoToQuran = {
                                viewModel.selectTab(2)
                                viewModel.selectAmalSubTab(1)
                            },
                            onGoToMorningEveningAdhkar = { period ->
                                activeFullScreen = "adhkar_$period"
                            },
                            onGoToTasbih = {
                                activeFullScreen = "tasbih"
                            },
                            onGoToDuaLibrary = {
                                activeFullScreen = "dua_library"
                            },
                            onGoToGarden = { preferred ->
                                activeFullScreen = if (preferred == GardenType.LIFE.id) "garden_LIFE" else "garden_JANNAH"
                            },
                            onGoToFocus = {
                                if (state.activeFocusSession != null) {
                                    activeFullScreen = "focus_session"
                                } else {
                                    viewModel.selectTab(1)
                                    viewModel.selectLifeSubTab(3)
                                }
                            },
                            onQuickStartFocus = {
                                if (state.activeFocusSession != null) {
                                    activeFullScreen = "focus_session"
                                } else {
                                    viewModel.startFocusSession(
                                        context = context,
                                        category = FocusCategory.STUDY,
                                        plannedMinutes = 25,
                                        topicTitle = "গভীর মনোযোগ সেশন",
                                        onStarted = { activeFullScreen = "focus_session" }
                                    )
                                }
                            },
                            onGoToGamification = {
                                viewModel.navigateToGamification()
                            },
                            onGoToRamadanMode = {
                                activeFullScreen = "ramadan_mode"
                            },
                            onGoToIslamicAcademy = {
                                activeFullScreen = "academy"
                            },
                            onGoToProphetLifestyle = {
                                activeFullScreen = "prophet_lifestyle"
                            },
                            onAdjustHijriOffset = { delta ->
                                viewModel.adjustRamadanHijriOffset(delta)
                            },
                            onGoToReflection = {},
                            onNavigateToPendingDestination = { tabIdx, subTabIdx ->
                                viewModel.navigateToModuleDestination(tabIdx, subTabIdx)
                            }
                        )

                    1 -> MyLifeScreen(
                        state = state,
                        selectedSubTab = selectedLifeSubTab,
                        onSelectSubTab = { viewModel.selectLifeSubTab(it) },
                        onSaveRoutine = { id, title, start, end, days, rem ->
                            viewModel.saveRoutine(id, title, start, end, days, rem)
                        },
                        onToggleRoutineToday = { viewModel.toggleRoutineToday(it) },
                        onDeleteRoutine = { viewModel.deleteRoutine(it) },
                        onSaveTask = { id, title, deadline, priority, cat, goalId ->
                            viewModel.saveTask(id, title, deadline, priority, cat, goalId)
                        },
                        onToggleTaskDone = { viewModel.toggleTaskDone(it) },
                        onDeleteTask = { viewModel.deleteTask(it) },
                        onSaveGoal = { id, title, cat, deadline, manual, done ->
                            viewModel.saveGoal(id, title, cat, deadline, manual, done)
                        },
                        onToggleGoalDone = { viewModel.toggleGoalDone(it) },
                        onDeleteGoal = { viewModel.deleteGoal(it) },
                        quranLastRead = quranLastRead,
                        onStartFocusSession = { cat, mins, topic, surahNo, ayahNo, taskId ->
                            viewModel.startFocusSession(
                                context = context,
                                category = cat,
                                plannedMinutes = mins,
                                topicTitle = topic,
                                relatedSurahNumber = surahNo,
                                relatedAyahNumber = ayahNo,
                                relatedTaskId = taskId,
                                onStarted = { activeFullScreen = "focus_session" }
                            )
                        },
                        onOpenActiveFocusSession = { activeFullScreen = "focus_session" },
                        onDeleteFocusSession = { viewModel.deleteFocusSession(it) },
                        onUpdateFocusGoalMinutes = { viewModel.updateFocusGoalMinutes(it) },
                        onUpdateSettings = { transform -> viewModel.updateSettings(context, transform) },
                        onShowToast = { viewModel.showToast(it) },
                        wellbeingState = wellbeingState,
                        quranDailySummary = quranDailyProgressSummary,
                        onRefreshWellbeing = { viewModel.refreshDigitalWellbeing(context) },
                        onSetWellbeingEnabled = { enabled -> viewModel.setWellbeingEnabled(context, enabled) },
                        onUpdateWellbeingDailyLimit = { mins -> viewModel.updateWellbeingDailyLimit(context, mins) },
                        onSetWellbeingLimitReminderEnabled = { enabled ->
                            viewModel.setWellbeingLimitReminderEnabled(enabled)
                        },
                        onDismissWellbeingBannerToday = { viewModel.dismissWellbeingBannerToday() },
                        onResetWellbeingPreferences = { viewModel.resetWellbeingPreferences(context) },
                        onUpdatePomodoroSettings = { en, fMin, sMin, lMin, cycles, autoBrk, snd, vib, brkRem ->
                            viewModel.updatePomodoroSettings(
                                enabled = en,
                                focusMinutes = fMin,
                                shortBreakMinutes = sMin,
                                longBreakMinutes = lMin,
                                sessionsBeforeLongBreak = cycles,
                                autoStartBreak = autoBrk,
                                soundEnabled = snd,
                                vibrationEnabled = vib,
                                breakReminderEnabled = brkRem
                            )
                        }
                    )

                    2 -> AmalScreen(
                        state = state,
                        selectedSubTab = selectedAmalSubTab,
                        onSelectSubTab = { viewModel.selectAmalSubTab(it) },
                        onRecordPrayer = { date, prayerKey, status, isJamaat, note ->
                            viewModel.recordPrayer(date, prayerKey, status, isJamaat, note)
                        },
                        onClearPrayerRecord = { date, prayerKey ->
                            viewModel.clearPrayerRecord(date, prayerKey)
                        },
                        onToggleSunnah = { date, sunnahKey, completed ->
                            viewModel.toggleSunnah(date, sunnahKey, completed)
                        },
                        onToggleAfterPrayerAmal = { date, prayerKey, amalId, completed ->
                            viewModel.toggleAfterPrayerAmal(date, prayerKey, amalId, completed)
                        },
                        onUpdateSettings = { transform ->
                            viewModel.updateSettings(context, transform)
                        },
                        onShowToast = { viewModel.showToast(it) },
                        onSaveHabit = { id, title, target -> viewModel.saveHabit(id, title, target) },
                        onDeleteHabit = { viewModel.deleteHabit(it) },
                        onAdjustHabitCount = { habit, delta -> viewModel.adjustHabitCount(habit, delta) },
                        onSelectDistrict = { distId ->
                            viewModel.updateSettings(context) { it.copy(districtId = distId, useGpsCoordinates = false) }
                        },
                        onIncrementTasbih = { viewModel.incrementTasbih() },
                        onResetTasbih = { viewModel.resetTasbih() },
                        onUpdateTasbihConfig = { phrase, target, vib ->
                            viewModel.updateTasbihConfig(phrase, target, vib)
                        },
                        onSaveSavingsGoal = { id, title, targetAmt, deadline ->
                            viewModel.saveSavingsGoal(id, title, targetAmt, deadline)
                        },
                        onAddSavingsDeposit = { goalId, amt, note ->
                            viewModel.addSavingsDeposit(goalId, amt, note)
                        },
                        onMarkSavingsGoalDonated = { viewModel.markSavingsGoalDonated(it) },
                        onDeleteSavingsGoal = { viewModel.deleteSavingsGoal(it) },
                        quranBookmarks = quranBookmarks,
                        quranHistory = quranHistory,
                        quranLastRead = quranLastRead,
                        quranGoal = quranGoal,
                        onToggleQuranBookmark = { s, a, name, note ->
                            viewModel.toggleQuranBookmark(s, a, name, note)
                        },
                        onUpdateQuranBookmarkNote = { s, a, note ->
                            viewModel.updateQuranBookmarkNote(s, a, note)
                        },
                        onDeleteQuranBookmark = { s, a ->
                            viewModel.deleteQuranBookmark(s, a)
                        },
                        onRecordQuranRead = { s, a, nameBn, nameAr ->
                            viewModel.recordQuranRead(s, a, nameBn, nameAr)
                        },
                        onUpdateQuranGoal = { d, k, start ->
                            viewModel.updateQuranGoal(d, k, start)
                        },
                        onUpdateQuranDisplaySettings = { ar, bn, tr ->
                            viewModel.updateQuranDisplaySettings(ar, bn, tr)
                        },
                        onGoToMorningEveningAdhkar = { period ->
                            activeFullScreen = "adhkar_$period"
                        },
                        onGoToTasbih = {
                            activeFullScreen = "tasbih"
                        },
                        onOpenDuaLibrary = {
                            activeFullScreen = "dua_library"
                        },
                        onOpenJannahGarden = {
                            activeFullScreen = "garden_JANNAH"
                        },
                        onOpenIslamicAcademy = {
                            activeFullScreen = "academy"
                        },
                        onOpenRamadanMode = {
                            activeFullScreen = "ramadan_mode"
                        },
                        onOpenAudioLibrary = { tabIdx ->
                            activeFullScreen = if (tabIdx == 1) "audio_library_1" else "audio_library_0"
                        },
                        onPlaySurahAudio = { surahMeta ->
                            requestAudioNotificationIfNeeded()
                            DinlipiAudioController.playQuranSurah(
                                context = context,
                                surah = surahMeta,
                                allSurahs = surahsMeta,
                                reciterId = state.settings.lastAudioReciterId.ifBlank { "alafasy" }
                            )
                        },
                        onPauseBackgroundAudio = { DinlipiAudioController.pauseIfPlaying() },
                        isGlobalAudioPlaying = audioState.isPlaying,
                        onSelectArabicFontStyle = { styleId ->
                            viewModel.updateQuranArabicFontStyle(styleId)
                        },
                        onIncrementActiveDhikr = { d -> viewModel.incrementDhikrCount(d) },
                        onResetActiveDhikr = { d -> viewModel.resetDhikrSession(d) },
                        onSelectActiveDhikr = { id -> viewModel.selectDhikr(id) },
                        onOpenHafeziPdf = { page ->
                            activeFullScreen = if (page != null) "hafezi_pdf_$page" else "hafezi_pdf_"
                        },
                        quranDailyProgressEntries = quranDailyAyahProgress,
                        quranDailyProgressSummary = quranDailyProgressSummary,
                        quranWeeklyProgress = quranWeeklyProgress
                    )

                    3 -> ProgressScreen(
                        state = state,
                        selectedSubTab = selectedProgressSubTab,
                        onSelectSubTab = { viewModel.selectProgressSubTab(it) },
                        buildShareCardInput = { viewModel.buildShareCardInput(it) },
                        onToggleShareIncludeName = { inc ->
                            viewModel.updateSettings(context) { it.copy(shareIncludeName = inc) }
                        },
                        onUpdateChallenge = { title, days ->
                            viewModel.updateSettings(context) {
                                it.copy(challengeTitle = title, challengeDays = days)
                            }
                        },
                        onSaveReview = { id, date, g, c, time, tasks, imp, note ->
                            viewModel.saveReview(id, date, g, c, time, tasks, imp, note)
                        },
                        onDeleteReview = { viewModel.deleteReview(it) },
                        onShowToast = { viewModel.showToast(it) },
                        onOpenLifeGarden = {
                            activeFullScreen = "garden_LIFE"
                        },
                        onOpenJannahGarden = {
                            activeFullScreen = "garden_JANNAH"
                        },
                        onNavigateToModule = { tabIndex, subTabIndex ->
                            viewModel.selectTab(tabIndex)
                            when (tabIndex) {
                                1 -> viewModel.selectLifeSubTab(subTabIndex)
                                2 -> viewModel.selectAmalSubTab(subTabIndex)
                                3 -> viewModel.selectProgressSubTab(subTabIndex)
                            }
                        },
                        wellbeingState = wellbeingState,
                        onSaveReviewEnhanced = { id, date, g, c, time, tasks, imp, note, mood, gratitude ->
                            viewModel.saveReview(id, date, g, c, time, tasks, imp, note, mood, gratitude)
                        },
                        onConvertImprovementToTask = { viewModel.convertImprovementToTask(it) },
                        onConvertImprovementToHabit = { viewModel.convertImprovementToHabit(it) }
                    )

                    else -> ProfileScreen(
                        state = state,
                        backupPreview = backupPreview,
                        onUpdateSettings = { transform -> viewModel.updateSettings(context, transform) },
                        onExportBackupJson = { cb -> viewModel.exportBackupJson(cb) },
                        onPreviewRestoreJson = { raw -> viewModel.previewRestoreJson(raw) },
                        onConfirmRestore = { viewModel.confirmRestoreBackup(context) },
                        onCancelRestorePreview = { viewModel.cancelRestorePreview() },
                        onLoadDemoData = { viewModel.loadDemoData() },
                        onResetAllData = { viewModel.resetAllData(context) },
                        onTriggerOverlayTest = { viewModel.triggerInAppOverlayCheck() },
                        onOpenAttribution = {
                            attributionReturnScreen = null
                            activeFullScreen = "audio_attribution"
                        },
                        onShowToast = { viewModel.showToast(it) }
                    )
                }
            }
        }
    }
    }

    // First-Launch Onboarding Modal (only shown once when onboardingCompleted == false)
    if (state.isInitialized && !state.settings.onboardingCompleted) {
        FirstLaunchOnboardingDialog(
            onComplete = { name, districtId, habitTitle, habitTarget ->
                viewModel.completeOnboarding(name, districtId, habitTitle, habitTarget, context)
            }
        )
    }

    // Gentle In-App Full-Screen Reminder Overlay
    val pending = state.topPendingItem
    if (showOverlayNudge && pending != null) {
        InAppReminderOverlayDialog(
            pendingItem = pending,
            onDoNow = {
                viewModel.dismissOverlayNudge()
                viewModel.navigateToModuleDestination(pending.targetTabIndex, pending.targetSubTabIndex)
            },
            onSnooze = {
                viewModel.dismissOverlayNudge()
                viewModel.showToast("ইনশাআল্লাহ পরে আবার মনে করিয়ে দেওয়া হবে")
            }
        )
    }

    // Smart Wake-up Alarm Challenge Dialog (Continuous Ringing + Sunnah Face-Wiping + Math Challenge)
    if (activeTriggeredAlarm != null) {
        AlarmDismissChallengeDialog(
            alarm = activeTriggeredAlarm!!,
            onDismissAlarm = {
                val alarmId = activeTriggeredAlarm?.id ?: ""
                SmartAlarmService.dismissAlarm(context, alarmId)
                viewModel.showToast("আলহামদুলিল্লাহ, ওয়েক-আপ অ্যালার্ম সফলভাবে সম্পন্ন হয়েছে")
            }
        )
    }
}
