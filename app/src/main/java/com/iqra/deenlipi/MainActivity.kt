package com.iqra.deenlipi

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.data.repositories.DeenlipiRepository
import com.iqra.deenlipi.services.ActiveFocusStatus
import com.iqra.deenlipi.services.AutoBackupService
import com.iqra.deenlipi.services.DeenlipiAudioController
import com.iqra.deenlipi.services.FeedbackAndRatingService
import com.iqra.deenlipi.services.FocusCategory
import com.iqra.deenlipi.services.FocusTimerEngine
import com.iqra.deenlipi.services.IslamicAcademyService
import com.iqra.deenlipi.services.LocationLookupService
import com.iqra.deenlipi.services.MosqueCloudRepository
import com.iqra.deenlipi.services.NetworkConnectivityObserver
import com.iqra.deenlipi.services.NotificationDeepLink
import com.iqra.deenlipi.workers.SyncWorker
import com.iqra.deenlipi.services.QuranProgressService
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.ReminderService
import com.iqra.deenlipi.services.RijalulFajrPhotoCardService
import com.iqra.deenlipi.widget.DeenlipiHomeWidgetProvider
import com.iqra.deenlipi.state.DeenlipiViewModel
import com.iqra.deenlipi.state.RamadanChecklistField
import com.iqra.deenlipi.ui.components.FirstLaunchOnboardingDialog
import com.iqra.deenlipi.ui.components.InAppReminderOverlayDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.ui.components.DeenlipiDrawerMenu
import com.iqra.deenlipi.ui.components.DeenlipiSplashGuard
import com.iqra.deenlipi.ui.components.DeenlipiSplashScreen
import com.iqra.deenlipi.ui.components.SampleDataClearConfirmDialog
import com.iqra.deenlipi.ui.components.SampleDataLoadConfirmDialog
import com.iqra.deenlipi.ui.dialogs.QiblaCompassDialog
import com.iqra.deenlipi.ui.dialogs.ZakatCalculatorDialog
import com.iqra.deenlipi.ui.screens.DistrictSelectorDialog
import com.iqra.deenlipi.ui.screens.FeedbackAndRatingPage
import com.iqra.deenlipi.ui.screens.HomeWidgetSetupPage
import com.iqra.deenlipi.ui.screens.InAppWebViewScreen
import com.iqra.deenlipi.ui.screens.IslamicQuizHubScreen
import com.iqra.deenlipi.ui.screens.IslamicWallpaperScreen
import com.iqra.deenlipi.ui.screens.AmalScreen
import com.iqra.deenlipi.ui.screens.AudioAttributionScreen
import com.iqra.deenlipi.ui.screens.AudioLibraryScreen
import com.iqra.deenlipi.ui.screens.BarakahLedgerScreen
import com.iqra.deenlipi.ui.screens.BreathingExerciseScreen
import com.iqra.deenlipi.ui.screens.DawahRijalulFajrScreen
import com.iqra.deenlipi.ui.screens.DigitalTasbihScreen
import com.iqra.deenlipi.ui.screens.FocusSessionScreen
import com.iqra.deenlipi.ui.screens.HafeziPdfReaderScreen
import com.iqra.deenlipi.ui.screens.HomeScreen
import com.iqra.deenlipi.ui.screens.InteractiveLessonScreen
import com.iqra.deenlipi.ui.screens.IslamicAcademyScreen
import com.iqra.deenlipi.ui.screens.IslamicLearningHubScreen
import com.iqra.deenlipi.ui.screens.MasnunDuaScreen
import com.iqra.deenlipi.ui.screens.MiniAudioPlayerBar
import com.iqra.deenlipi.ui.screens.MorningEveningAdhkarScreen
import com.iqra.deenlipi.ui.screens.MyLifeScreen
import com.iqra.deenlipi.ui.screens.NamesOfAllahScreen
import com.iqra.deenlipi.ui.screens.NooraniQuranScreen
import com.iqra.deenlipi.ui.screens.PrayerAutoSilentPage
import com.iqra.deenlipi.ui.screens.ProfileScreen
import com.iqra.deenlipi.ui.screens.ProgressScreen
import com.iqra.deenlipi.ui.screens.ProphetLifestyleScreen
import com.iqra.deenlipi.ui.screens.ProphetsGenealogyScreen
import com.iqra.deenlipi.ui.screens.QuranHomeScreen
import com.iqra.deenlipi.ui.screens.QuranReaderScreen
import com.iqra.deenlipi.ui.screens.RamadanScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import com.iqra.deenlipi.ui.theme.QuranArabicScriptStyle

class MainActivity : ComponentActivity() {
    private var pendingNotificationDeepLink by mutableStateOf<NotificationDeepLink?>(null)
    private var pendingSharedPhotoPath by mutableStateOf<String?>(null)
    private var pendingWidgetDestination by mutableStateOf<String?>(null)
    private var isTasbihScreenActive by mutableStateOf(false)
    private var tasbihVolumeDownTick by mutableIntStateOf(0)

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= android.content.ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            com.iqra.deenlipi.services.IslamicWallpaperService.clearThumbnailCache()
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (isTasbihScreenActive && keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            tasbihVolumeDownTick++
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun extractWidgetDestination(incoming: Intent?): String? {
        return incoming?.getStringExtra(DeenlipiHomeWidgetProvider.EXTRA_WIDGET_DESTINATION)
            ?.takeIf { it.isNotBlank() }
            ?: incoming?.getStringExtra("shortcut_destination")
                ?.takeIf { it == "dawah_hub" }
                ?.let { DeenlipiHomeWidgetProvider.DEST_RIJALUL_FAJR }
    }

    private fun handleSharedImageIntent(incoming: Intent?) {
        if (incoming?.action != Intent.ACTION_SEND) return
        if (incoming.type?.startsWith("image/") != true) return
        val uri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            incoming.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            incoming.getParcelableExtra(Intent.EXTRA_STREAM)
        }
        if (uri != null) {
            // Copy/decode the shared image off the main thread to avoid UI jank / ANR on large photos.
            lifecycleScope.launch(Dispatchers.IO) {
                val saved = runCatching {
                    RijalulFajrPhotoCardService.savePickedGroupPhotoToAppStorage(
                        context = applicationContext,
                        uri = uri,
                        keyPrefix = "shared_social"
                    )
                }.getOrNull()
                if (!saved.isNullOrBlank()) {
                    withContext(Dispatchers.Main) { pendingSharedPhotoPath = saved }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        LocationLookupService.syncCachedAreaToPrayerService(applicationContext)
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching {
                QuranService.getSurahsMeta(applicationContext)
                QuranService.getJuzMeta(applicationContext)
            }
        }
        FeedbackAndRatingService.recordAppLaunch(applicationContext)
        pendingNotificationDeepLink = ReminderService.extractNotificationDeepLink(intent)
        pendingWidgetDestination = extractWidgetDestination(intent)
        handleSharedImageIntent(intent)

        val database = DeenlipiDatabase.getInstance(applicationContext)
        val repository = DeenlipiRepository(database.dao())

        setContent {
            val viewModel: DeenlipiViewModel = viewModel(
                factory = DeenlipiViewModel.provideFactory(repository)
            )
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) {
                com.iqra.deenlipi.ui.theme.DeenlipiThemePrefs.load(applicationContext)
            }
            val selectedPalette by com.iqra.deenlipi.ui.theme.DeenlipiThemePrefs.paletteFlow.collectAsStateWithLifecycle()
            var showSplash by rememberSaveable { mutableStateOf(!DeenlipiSplashGuard.hasShownInProcess) }
            DeenlipiTheme(darkTheme = state.settings.darkThemeEnabled, palette = selectedPalette) {
                Box(modifier = Modifier.fillMaxSize()) {
                    DeenlipiAppRoot(
                        viewModel = viewModel,
                        pendingNotificationLink = pendingNotificationDeepLink,
                        onConsumeNotificationLink = {
                            pendingNotificationDeepLink = null
                            ReminderService.clearNotificationDeepLinkExtras(intent)
                        },
                        pendingSharedPhotoPath = pendingSharedPhotoPath,
                        onConsumeSharedPhotoPath = { pendingSharedPhotoPath = null },
                        pendingWidgetDestination = pendingWidgetDestination,
                        onConsumeWidgetDestination = {
                            pendingWidgetDestination = null
                            intent?.removeExtra(DeenlipiHomeWidgetProvider.EXTRA_WIDGET_DESTINATION)
                        },
                        tasbihVolumeDownTick = tasbihVolumeDownTick,
                        onTasbihScreenActiveChange = { isTasbihScreenActive = it }
                    )
                    if (showSplash) {
                        DeenlipiSplashScreen(
                            isAppReady = state.isInitialized,
                            onFinished = { showSplash = false }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val extracted = ReminderService.extractNotificationDeepLink(intent)
        if (extracted != null) {
            pendingNotificationDeepLink = extracted
        }
        val widgetDest = extractWidgetDestination(intent)
        if (widgetDest != null) {
            pendingWidgetDestination = widgetDest
        }
        handleSharedImageIntent(intent)
    }
}

private data class BottomNavItem(
    val labelBn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeenlipiAppRoot(
    viewModel: DeenlipiViewModel,
    pendingNotificationLink: NotificationDeepLink? = null,
    onConsumeNotificationLink: () -> Unit = {},
    pendingSharedPhotoPath: String? = null,
    onConsumeSharedPhotoPath: () -> Unit = {},
    pendingWidgetDestination: String? = null,
    onConsumeWidgetDestination: () -> Unit = {},
    tasbihVolumeDownTick: Int = 0,
    onTasbihScreenActiveChange: (Boolean) -> Unit = {}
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
    val barakahTransactions by viewModel.barakahTransactions.collectAsStateWithLifecycle()
    val qarzHasanaEntries by viewModel.qarzHasanaEntries.collectAsStateWithLifecycle()
    val interestPurifications by viewModel.interestPurifications.collectAsStateWithLifecycle()
    val dawahCampaigns by viewModel.dawahCampaigns.collectAsStateWithLifecycle()
    val rijalulFajrChildren by viewModel.rijalulFajrChildren.collectAsStateWithLifecycle()
    val rijalulFajrAttendances by viewModel.rijalulFajrAttendances.collectAsStateWithLifecycle()
    val dawahContacts by viewModel.dawahContacts.collectAsStateWithLifecycle()
    val dawahChecklists by viewModel.dawahChecklists.collectAsStateWithLifecycle()
    val sampleDataState by viewModel.sampleDataState.collectAsStateWithLifecycle()
    val focusPhaseCueEvent by viewModel.focusPhaseCueEvent.collectAsStateWithLifecycle()
    val audioState by DeenlipiAudioController.uiState.collectAsStateWithLifecycle()
    val surahsMeta = remember { QuranService.getSurahsMeta(context) }

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    var showQiblaDialog by remember { mutableStateOf(false) }
    var showZakatDialog by remember { mutableStateOf(false) }
    var showDrawerDistrictDialog by remember { mutableStateOf(false) }
    var showDrawerSampleLoadDialog by remember { mutableStateOf(false) }
    var showDrawerSampleClearDialog by remember { mutableStateOf(false) }
    var showFeedbackRatingPage by remember { mutableStateOf(false) }
    var feedbackIsPeriodicPrompt by remember { mutableStateOf(false) }
    var showHomeWidgetSetupPage by remember { mutableStateOf(false) }
    var showPrayerAutoSilentPage by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        SyncWorker.enqueueSyncWorker(context)
        NetworkConnectivityObserver.observeIsConnected(context).collect { connected ->
            if (connected) {
                SyncWorker.enqueueImmediateSync(context)
            }
        }
    }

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

    var activeFullScreen by rememberSaveable { mutableStateOf<String?>(null) }
    var attributionReturnScreen by rememberSaveable { mutableStateOf<String?>(null) }
    var activeWebViewTitle by rememberSaveable { mutableStateOf("") }
    var activeWebViewUrl by rememberSaveable { mutableStateOf("") }
    var webViewReturnScreen by rememberSaveable { mutableStateOf<String?>(null) }
    var activeSharedPhotoForDawah by rememberSaveable { mutableStateOf<String?>(null) }
    var askedAudioNotifPermission by rememberSaveable { mutableStateOf(false) }
    var activeQuranTabSurahNumber by rememberSaveable { mutableStateOf<Int?>(null) }
    var activeQuranTabAyahNumber by rememberSaveable { mutableStateOf(1) }
    var ibadatAdhkarInitialPeriod by rememberSaveable { mutableStateOf("MORNING") }
    var isIbadatSubpageOpen by rememberSaveable { mutableStateOf(false) }

    fun openInAppWebPage(title: String, url: String, returnTo: String? = null) {
        activeWebViewTitle = title
        activeWebViewUrl = url
        webViewReturnScreen = returnTo
        activeFullScreen = "in_app_webview"
    }

    LaunchedEffect(pendingSharedPhotoPath) {
        if (!pendingSharedPhotoPath.isNullOrBlank()) {
            activeSharedPhotoForDawah = pendingSharedPhotoPath
            activeFullScreen = "dawah_hub"
            onConsumeSharedPhotoPath()
        }
    }

    // Periodic non-intrusive feedback & smart Play Store rating check-in (triggers only after 2+ days & 3+ launches)
    LaunchedEffect(state.isInitialized, state.settings.onboardingCompleted) {
        if (!state.isInitialized || !state.settings.onboardingCompleted) return@LaunchedEffect
        if (pendingNotificationLink != null || pendingWidgetDestination != null) return@LaunchedEffect
        delay(2_200L)
        if (activeFullScreen == null && FeedbackAndRatingService.shouldShowPeriodicPrompt(context)) {
            FeedbackAndRatingService.markPromptShown(context)
            feedbackIsPeriodicPrompt = true
            showFeedbackRatingPage = true
        }
    }

    LaunchedEffect(state.isInitialized, pendingWidgetDestination) {
        val dest = pendingWidgetDestination ?: return@LaunchedEffect
        if (!state.isInitialized) return@LaunchedEffect
        when (dest) {
            DeenlipiHomeWidgetProvider.DEST_QURAN -> {
                activeFullScreen = null
                viewModel.selectTab(2)
            }
            DeenlipiHomeWidgetProvider.DEST_PRAYER -> {
                activeFullScreen = null
                viewModel.selectTab(1)
                viewModel.selectAmalSubTab(0)
            }
            DeenlipiHomeWidgetProvider.DEST_RIJALUL_FAJR -> {
                activeFullScreen = "dawah_hub"
            }
            DeenlipiHomeWidgetProvider.DEST_DUA -> {
                activeFullScreen = "dua_library"
            }
            DeenlipiHomeWidgetProvider.DEST_TASBIH -> {
                activeFullScreen = "tasbih"
            }
            else -> {
                activeFullScreen = null
                viewModel.selectTab(0)
            }
        }
        onConsumeWidgetDestination()
    }

    fun applyManualDistrict(distId: String, showFeedbackToast: Boolean = false) {
        LocationLookupService.clearSavedAreaName(context)
        viewModel.updateSettings(context) { it.copy(districtId = distId, useGpsCoordinates = false) }
        if (showFeedbackToast) {
            viewModel.showToast("জেলা সফলভাবে পরিবর্তন করা হয়েছে")
        }
    }

    fun applyAutoLocation(distId: String, lat: Double, lon: Double, areaLabel: String) {
        LocationLookupService.saveAreaName(context, areaLabel)
        viewModel.updateSettings(context) {
            it.copy(
                districtId = distId,
                useGpsCoordinates = true,
                gpsLatitude = lat,
                gpsLongitude = lon
            )
        }
        viewModel.showToast("লোকেশন আপডেট হয়েছে: $areaLabel")
    }

    // Quiet debounced Auto-Save Backup whenever core user data changes
    val autoBackupSignature = remember(
        state.isInitialized,
        state.prayerRecords.size,
        state.prayerRecords.maxOfOrNull { it.updatedAt } ?: 0L,
        state.habits.size,
        state.tasks.size,
        state.goalsWithProgress.size,
        state.routines.size,
        state.reviews.size,
        rijalulFajrChildren.size,
        rijalulFajrAttendances.size,
        dawahContacts.size,
        quranBookmarks.size,
        state.settings.userName,
        state.settings.districtId
    ) {
        listOf(
            state.prayerRecords.size,
            state.prayerRecords.maxOfOrNull { it.updatedAt } ?: 0L,
            state.habits.size,
            state.tasks.size,
            state.goalsWithProgress.size,
            state.routines.size,
            state.reviews.size,
            rijalulFajrChildren.size,
            rijalulFajrAttendances.size,
            dawahContacts.size,
            quranBookmarks.size,
            state.settings.userName,
            state.settings.districtId
        ).joinToString("|")
    }
    LaunchedEffect(state.isInitialized, autoBackupSignature) {
        if (!state.isInitialized) return@LaunchedEffect
        if (!AutoBackupService.getStatus(context).autoSaveEnabled) return@LaunchedEffect
        delay(2_500L)
        viewModel.exportBackupJson { json ->
            coroutineScope.launch {
                withContext(Dispatchers.IO) {
                    AutoBackupService.performAutoSave(context, json)
                }
            }
        }
    }

    // Maps logical module indices (0=Home, 1=Life, 2=Ibadat, 3=Progress, 4=Profile, 5=Quran, 6=Barakah)
    // to 5-Tab Bottom Navigation (0=হোম, 1=ইবাদত, 2=কুরআন, 3=বারাকাহ, 4=জীবন) + Overlays
    fun navigateToLegacyModule(legacyTab: Int, subTab: Int? = null) {
        when (legacyTab) {
            0 -> {
                activeFullScreen = null
                viewModel.selectTab(0)
            }
            1 -> {
                activeFullScreen = null
                viewModel.selectTab(4)
                if (subTab != null) viewModel.selectLifeSubTab(subTab.coerceIn(0, 4))
            }
            2 -> {
                activeFullScreen = null
                viewModel.selectTab(1)
                if (subTab != null) viewModel.selectAmalSubTab(subTab.coerceIn(0, 3))
            }
            3 -> {
                if (subTab != null) viewModel.selectProgressSubTab(subTab)
                activeFullScreen = "progress"
            }
            4 -> {
                activeFullScreen = "profile"
            }
            5 -> {
                activeFullScreen = null
                viewModel.selectTab(2)
            }
            6 -> {
                activeFullScreen = null
                viewModel.selectTab(3)
            }
            else -> {
                activeFullScreen = null
                viewModel.selectTab(0)
            }
        }
    }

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
                    DeenlipiAudioController.persistCurrentPositionSnapshot()
                }
                Lifecycle.Event.ON_START -> {
                    if (wasStoppedInBackground) {
                        wasStoppedInBackground = false
                        DeenlipiAudioController.reconnectIfServiceRunning(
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
            DeenlipiAudioController.releaseController()
            if ((context as? Activity)?.isChangingConfigurations != true) {
                DeenlipiAudioController.setPersistCallback(null)
            }
        }
    }

    LaunchedEffect(state.isInitialized) {
        DeenlipiAudioController.setPersistCallback { type, trackId, reciterId, surahNum, posMs ->
            viewModel.persistLastAudioPlayback(type.id, trackId, reciterId, surahNum, posMs)
        }
        if (state.isInitialized) {
            val isConfigChange = (context as? Activity)?.isChangingConfigurations == true
            DeenlipiAudioController.reconnectIfServiceRunning(
                context = context,
                restoreMiniPlayer = !isConfigChange
            )
            DeenlipiAudioController.restoreSavedStateIfIdle(
                lastAudioType = state.settings.lastAudioType,
                lastAudioTrackId = state.settings.lastAudioTrackId,
                lastAudioReciterId = state.settings.lastAudioReciterId,
                lastAudioSurahNumber = state.settings.lastAudioSurahNumber,
                lastAudioPositionMs = state.settings.lastAudioPositionMs,
                surahs = surahsMeta
            )
            // One-time Sprint 3.0 upgrade from legacy UTHMANI default to Indo-Pak Lateef script
            val fontPrefs = context.getSharedPreferences("deenlipi_font_migration_prefs", android.content.Context.MODE_PRIVATE)
            if (!fontPrefs.getBoolean("sprint_30_indopak_migrated", false)) {
                fontPrefs.edit().putBoolean("sprint_30_indopak_migrated", true).apply()
                if (state.settings.quranArabicFontStyle == com.iqra.deenlipi.ui.theme.QuranArabicScriptStyle.UTHMANI.id) {
                    viewModel.updateQuranArabicFontStyle(com.iqra.deenlipi.ui.theme.QuranArabicScriptStyle.INDOPAK.id)
                }
            }
            // Ensure scheduled prayer, gentle, garden & running focus alarms stay registered across app launches
            ReminderService.syncScheduledReminders(context, state.settings)
            LocationLookupService.syncCachedAreaToPrayerService(context)
            runCatching { MosqueCloudRepository.startUrgentNoticeMonitor(context) }
            runCatching { DeenlipiHomeWidgetProvider.refreshAllWidgets(context) }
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
            navigateToLegacyModule(link.tabIndex, link.subTabIndex)
        }
        val targetFull = link.fullScreenRoute
        when {
            targetFull == "ibadat_adhkar_MORNING" -> {
                ibadatAdhkarInitialPeriod = "MORNING"
                activeFullScreen = null
                viewModel.selectTab(1)
                viewModel.selectAmalSubTab(2)
            }
            targetFull == "ibadat_adhkar_EVENING" -> {
                ibadatAdhkarInitialPeriod = "EVENING"
                activeFullScreen = null
                viewModel.selectTab(1)
                viewModel.selectAmalSubTab(2)
            }
            targetFull?.startsWith("garden") == true -> {
                activeFullScreen = null
                viewModel.selectTab(0)
            }
            targetFull == "focus_session" && state.activeFocusSession == null -> {
                navigateToLegacyModule(1, 3)
            }
            !targetFull.isNullOrBlank() -> {
                activeFullScreen = targetFull
            }
        }
        onConsumeNotificationLink()
    }

    // Handle system Back button on full-screen modals or non-Home tabs
    BackHandler(enabled = activeFullScreen != null) {
        when (activeFullScreen) {
            "audio_attribution" -> {
                activeFullScreen = attributionReturnScreen
                attributionReturnScreen = null
            }
            "in_app_webview" -> {
                activeFullScreen = webViewReturnScreen
                webViewReturnScreen = null
            }
            else -> {
                activeFullScreen = null
            }
        }
    }

    BackHandler(enabled = activeFullScreen == null && selectedTab != 0) {
        if (selectedTab == 2 && activeQuranTabSurahNumber != null) {
            activeQuranTabSurahNumber = null
        } else {
            viewModel.selectTab(0)
        }
    }

    // Final 5-Tab Bottom Navigation: হোম • ইবাদত • কুরআন • বারাকাহ • জীবন
    val navItems = remember {
        listOf(
            BottomNavItem("হোম", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            BottomNavItem("ইবাদত", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "nav_amal"),
            BottomNavItem("কুরআন", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_quran"),
            BottomNavItem("বারাকাহ", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_barakah"),
            BottomNavItem("জীবন", Icons.AutoMirrored.Filled.EventNote, Icons.AutoMirrored.Outlined.EventNote, "nav_life")
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = activeFullScreen == null,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                drawerTonalElevation = 4.dp
            ) {
                DeenlipiDrawerMenu(
                    userName = state.settings.userName,
                    profileAvatarPath = state.settings.profileAvatarPath,
                    districtName = PrayerTimesService.resolveLocation(state.settings).displayNameBn,
                    darkThemeEnabled = state.settings.darkThemeEnabled,
                    onCloseDrawer = { coroutineScope.launch { drawerState.close() } },
                    onOpenQibla = { showQiblaDialog = true },
                    onOpenZakat = { showZakatDialog = true },
                    onOpenDistricts = { showDrawerDistrictDialog = true },
                    onOpenHomeWidget = { showHomeWidgetSetupPage = true },
                    onOpenAutoSilent = { showPrayerAutoSilentPage = true },
                    onOpenIslamicWallpapers = { activeFullScreen = "islamic_wallpapers" },
                    onOpenProphetsGenealogy = { activeFullScreen = "prophets_genealogy" },
                    onOpenQuizHub = { activeFullScreen = "quiz_hub" },
                    onOpenProphetLifestyle = { activeFullScreen = "prophet_lifestyle" },
                    onOpenIslamicLearningHub = { activeFullScreen = "islamic_learning_hub" },
                    onOpenDawahHub = { activeFullScreen = "dawah_hub" },
                    onOpenBackupRestore = { activeFullScreen = "profile" },
                    onOpenSettings = { activeFullScreen = "profile" },
                    onToggleDarkTheme = { isDark ->
                        viewModel.updateSettings(context) { it.copy(darkThemeEnabled = isDark) }
                    },
                    onRateApp = {
                        feedbackIsPeriodicPrompt = false
                        showFeedbackRatingPage = true
                    },
                    onOpenPrivacyPolicy = {
                        openInAppWebPage(
                            title = "গোপনীয়তা নীতি",
                            url = AppConfig.PRIVACY_POLICY_URL,
                            returnTo = null
                        )
                    },
                    hasSampleData = sampleDataState.hasSampleData,
                    onRequestSampleDataAction = {
                        if (sampleDataState.hasSampleData) {
                            showDrawerSampleClearDialog = true
                        } else {
                            showDrawerSampleLoadDialog = true
                        }
                    }
                )
            }
        }
    ) {
        var isBottomNavVisible by remember { mutableStateOf(true) }
        val bottomNavScrollConnection = remember {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (available.y < -14f) {
                        isBottomNavVisible = false
                    } else if (available.y > 14f) {
                        isBottomNavVisible = true
                    }
                    return Offset.Zero
                }
            }
        }
        LaunchedEffect(selectedTab, activeFullScreen) {
            isBottomNavVisible = true
            if (selectedTab != 1) isIbadatSubpageOpen = false
        }
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(bottomNavScrollConnection),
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
                        onTogglePlayPause = { DeenlipiAudioController.togglePlayPause(context, surahsMeta) },
                        onRetry = { DeenlipiAudioController.retryCurrentTrack(context, surahsMeta) },
                        onSkipNext = { DeenlipiAudioController.skipToNext(context, surahsMeta) },
                        onDismiss = { DeenlipiAudioController.dismissMiniPlayer() },
                        onStop = { DeenlipiAudioController.stopPlayback(context) }
                    )
                    AnimatedVisibility(
                        visible = activeFullScreen == null && isBottomNavVisible && !(selectedTab == 1 && isIbadatSubpageOpen),
                        enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
                        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom)
                    ) {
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
        }
    ) { innerPadding ->
        val isHafeziReaderActive = activeFullScreen?.startsWith("hafezi_pdf") == true
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isHafeziReaderActive) Modifier
                    else Modifier
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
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
                            LaunchedEffect(Unit) { onTasbihScreenActiveChange(true) }
                            androidx.compose.runtime.DisposableEffect(Unit) {
                                onDispose { onTasbihScreenActiveChange(false) }
                            }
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
                                },
                                hasSampleData = sampleDataState.hasSampleData,
                                onLoadSampleData = { viewModel.loadDemoData(context) },
                                onClearSampleData = { viewModel.clearSampleData(context) },
                                volumeDownTick = tasbihVolumeDownTick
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
                                onPauseBackgroundAudio = { DeenlipiAudioController.pauseIfPlaying() },
                                onOpenFullAudioLibrary = { activeFullScreen = "audio_library_0" },
                                isGlobalAudioPlaying = audioState.isPlaying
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
                                    DeenlipiAudioController.playQuranSurah(context, surah, all, recId)
                                },
                                onPlayNasheed = { track ->
                                    requestAudioNotificationIfNeeded()
                                    DeenlipiAudioController.playNasheedTrack(context, track)
                                },
                                onTogglePlayPause = {
                                    DeenlipiAudioController.togglePlayPause(context, surahsMeta)
                                },
                                onRetry = {
                                    DeenlipiAudioController.retryCurrentTrack(context, surahsMeta)
                                },
                                onSeekTo = { posMs -> DeenlipiAudioController.seekTo(posMs) },
                                onSkipNext = { DeenlipiAudioController.skipToNext(context, surahsMeta) },
                                onSkipPrevious = { DeenlipiAudioController.skipToPrevious(context, surahsMeta) },
                                onStop = { DeenlipiAudioController.stopPlayback(context) },
                                onOpenSurahInReader = { surahNum ->
                                    activeFullScreen = null
                                    activeQuranTabSurahNumber = surahNum
                                    activeQuranTabAyahNumber = 1
                                    viewModel.selectTab(2)
                                },
                                onOpenAttribution = {
                                    attributionReturnScreen = activeFullScreen
                                    activeFullScreen = "audio_attribution"
                                },
                                onBack = { activeFullScreen = null },
                                onResumeBookmark = {
                                    requestAudioNotificationIfNeeded()
                                    DeenlipiAudioController.resumeFromBookmark(context, surahsMeta)
                                },
                                onDismissBookmark = {
                                    DeenlipiAudioController.dismissResumeBookmark()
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
                                onBack = { activeFullScreen = null },
                                hasSampleData = sampleDataState.hasSampleData,
                                sampleRecordCount = sampleDataState.sampleRecordCount,
                                onLoadSampleData = { viewModel.loadDemoData(context) },
                                onClearSampleData = { viewModel.clearSampleData(context) }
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
                                },
                                onSelectDistrict = { distId ->
                                    viewModel.updateSettings(context) { it.copy(districtId = distId, useGpsCoordinates = false) }
                                },
                                onBack = { activeFullScreen = null },
                                hasSampleData = sampleDataState.hasSampleData,
                                sampleRecordCount = sampleDataState.sampleRecordCount,
                                onLoadSampleData = { viewModel.loadDemoData(context) },
                                onClearSampleData = { viewModel.clearSampleData(context) }
                            )
                        }
                        activeFullScreen == "academy" -> {
                            IslamicAcademyScreen(
                                stats = academyStats,
                                progressList = academyProgress,
                                onOpenLesson = { lessonId ->
                                    activeFullScreen = "academy_lesson_$lessonId"
                                },
                                onBack = { activeFullScreen = null },
                                hasSampleData = sampleDataState.hasSampleData,
                                sampleRecordCount = sampleDataState.sampleRecordCount,
                                onLoadSampleData = { viewModel.loadDemoData(context) },
                                onClearSampleData = { viewModel.clearSampleData(context) }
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
                                arabicFontStyleId = state.settings.quranArabicFontStyle,
                                onBack = { activeFullScreen = null },
                                onSwitchToDigitalReader = { targetSurah ->
                                    activeFullScreen = null
                                    activeQuranTabSurahNumber = targetSurah
                                    activeQuranTabAyahNumber = 1
                                    viewModel.selectTab(2)
                                }
                            )
                        }
                        activeFullScreen == "noorani_quran" -> {
                            NooraniQuranScreen(
                                onOpenSurahInNooraniStyle = { surahNo ->
                                    viewModel.updateQuranArabicFontStyle(QuranArabicScriptStyle.INDOPAK.id)
                                    activeFullScreen = null
                                    activeQuranTabSurahNumber = surahNo
                                    activeQuranTabAyahNumber = 1
                                    viewModel.selectTab(2)
                                },
                                onBack = { activeFullScreen = null }
                            )
                        }
                                                activeFullScreen == "quiz_hub" -> {
                            IslamicQuizHubScreen(
                                currentStreakDays = academyStats.currentStreakDays,
                                totalXp = academyStats.totalXp,
                                academyProgress = academyProgress,
                                completedLessonsCount = academyStats.completedLessonsCount,
                                revisionDueCount = academyStats.revisionDueCount,
                                onBack = { activeFullScreen = null }
                            )
                        }
                        activeFullScreen == "names_of_allah" -> {
                            NamesOfAllahScreen(
                                onBack = { activeFullScreen = null }
                            )
                        }
                        activeFullScreen == "islamic_wallpapers" -> {
                            IslamicWallpaperScreen(
                                onBack = { activeFullScreen = null },
                                onShowToast = { msg -> viewModel.showToast(msg) }
                            )
                        }
                        activeFullScreen == "prophets_genealogy" -> {
                            ProphetsGenealogyScreen(
                                onBack = { activeFullScreen = null }
                            )
                        }
                        activeFullScreen == "islamic_learning_hub" -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                TopAppBar(
                                    windowInsets = WindowInsets(0, 0, 0, 0),
                                    title = {
                                        Text(
                                            text = "ইসলামিক শিক্ষা ও একাডেমি",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    navigationIcon = {
                                        IconButton(onClick = { activeFullScreen = null }) {
                                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                                        }
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                                )
                                IslamicLearningHubScreen(
                                    academyStats = academyStats,
                                    academyProgress = academyProgress,
                                    todayDateKey = state.todayDate,
                                    onOpenAcademyLesson = { lessonId ->
                                        activeFullScreen = "academy_lesson_$lessonId"
                                    },
                                    onOpenFullAcademy = {
                                        activeFullScreen = "academy"
                                    },
                                    onOpenProphetLifestyle = {
                                        activeFullScreen = "prophet_lifestyle"
                                    }
                                )
                            }
                        }
                        activeFullScreen == "breathing_exercise" -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                TopAppBar(
                                    windowInsets = WindowInsets(0, 0, 0, 0),
                                    title = {
                                        Text(
                                            text = "৪-৭-৮ শ্বাস প্রশ্বাসের ব্যায়াম",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    navigationIcon = {
                                        IconButton(
                                            onClick = { activeFullScreen = null }
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                                        }
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                                )
                                BreathingExerciseScreen(modifier = Modifier.fillMaxSize())
                            }
                        }
                        activeFullScreen == "dawah_hub" -> {
                            DawahRijalulFajrScreen(
                                todayDateKey = state.todayDate,
                                defaultUserName = state.settings.userName,
                                campaigns = dawahCampaigns,
                                children = rijalulFajrChildren,
                                attendances = rijalulFajrAttendances,
                                contacts = dawahContacts,
                                checklists = dawahChecklists,
                                onRegisterChild = { campId, name, age, guardian, phone, buddy, goal ->
                                    viewModel.registerRijalulFajrChild(campId, name, age, guardian, phone, buddy, goal)
                                },
                                onRegisterChildWithPhoto = { campId, name, age, guardian, phone, buddy, goal, photoPath ->
                                    viewModel.registerRijalulFajrChild(campId, name, age, guardian, phone, buddy, goal, photoPath)
                                },
                                onUpdateChild = { childId, name, age, guardian, phone, buddy, goal, photoPath ->
                                    viewModel.updateRijalulFajrChild(childId, name, age, guardian, phone, buddy, goal, photoPath)
                                },
                                onRegisterChildWithDetails = { campId, name, age, guardian, phone, buddy, goal, photoPath, priorDays, dawahTarget ->
                                    viewModel.registerRijalulFajrChild(
                                        campaignId = campId,
                                        childName = name,
                                        ageYears = age,
                                        guardianNameAndArea = guardian,
                                        guardianPhone = phone,
                                        fajrBuddyName = buddy,
                                        goalDays = goal,
                                        photoPath = photoPath,
                                        markTodayPresent = true,
                                        priorCompletedDays = priorDays,
                                        dawahTargetCount = dawahTarget
                                    )
                                },
                                onUpdateChildWithTarget = { childId, name, age, guardian, phone, buddy, goal, photoPath, dawahTarget ->
                                    viewModel.updateRijalulFajrChild(
                                        childId = childId,
                                        childName = name,
                                        ageYears = age,
                                        guardianNameAndArea = guardian,
                                        guardianPhone = phone,
                                        fajrBuddyName = buddy,
                                        goalDays = goal,
                                        photoPath = photoPath,
                                        dawahTargetCount = dawahTarget
                                    )
                                },
                                onSaveDawahContactWithInviter = { campId, inviterId, name, guardian, phone, rel, topic, stage, inviteTarget, followUp, note ->
                                    viewModel.saveDawahContact(
                                        campaignId = campId,
                                        personName = name,
                                        relationOrArea = rel,
                                        dawahTopic = topic,
                                        stage = stage,
                                        followUpDateKey = followUp,
                                        note = note,
                                        guardianName = guardian,
                                        phoneNumber = phone,
                                        inviteTargetCount = inviteTarget,
                                        inviterChildId = inviterId
                                    )
                                },
                                onStartNewCampaign = { title, type, area, targetDays, dailyTarget, reward, sponsor, carryOverId ->
                                    viewModel.saveDawahCampaign(title, type, area, targetDays, dailyTarget, reward, sponsor, carryOverId)
                                },
                                onSetAttendance = { childId, campId, dateKey, status ->
                                    viewModel.setRijalulFajrAttendance(childId, campId, dateKey, status)
                                },
                                onMarkAllPresentToday = { campId, dateKey ->
                                    viewModel.markAllChildrenPresentToday(campId, dateKey)
                                },
                                onDeleteChild = { childId ->
                                    viewModel.deleteRijalulFajrChild(childId)
                                },
                                onSaveDawahContact = { campId, name, rel, topic, stage, followUp, note ->
                                    viewModel.saveDawahContact(campId, name, rel, topic, stage, followUp, note)
                                },
                                onSaveDawahContactFull = { campId, name, guardian, phone, rel, topic, stage, inviteTarget, followUp, note ->
                                    viewModel.saveDawahContact(
                                        campaignId = campId,
                                        personName = name,
                                        relationOrArea = rel,
                                        dawahTopic = topic,
                                        stage = stage,
                                        followUpDateKey = followUp,
                                        note = note,
                                        guardianName = guardian,
                                        phoneNumber = phone,
                                        inviteTargetCount = inviteTarget
                                    )
                                },
                                onUpdateDawahContact = { contactId, name, guardian, phone, rel, topic, stage, inviteTarget, followUp, note ->
                                    viewModel.updateDawahContact(
                                        contactId = contactId,
                                        personName = name,
                                        guardianName = guardian,
                                        phoneNumber = phone,
                                        relationOrArea = rel,
                                        dawahTopic = topic,
                                        stage = stage,
                                        inviteTargetCount = inviteTarget,
                                        followUpDateKey = followUp,
                                        note = note
                                    )
                                },
                                onAdvanceDawahStage = { contactId ->
                                    viewModel.advanceDawahContactStage(contactId)
                                },
                                onMarkFollowUpDone = { contactId, nextDate ->
                                    viewModel.markDawahFollowUpDone(contactId, nextDate)
                                },
                                onDeleteDawahContact = { contactId ->
                                    viewModel.deleteDawahContact(contactId)
                                },
                                onSaveCampaign = { title, type, area, targetDays, dailyTarget, reward, sponsor ->
                                    viewModel.saveDawahCampaign(title, type, area, targetDays, dailyTarget, reward, sponsor)
                                },
                                onDeleteCampaign = { campId ->
                                    viewModel.deleteDawahCampaign(campId)
                                },
                                onToggleChecklist = { campId, dateKey, itemId, completed ->
                                    viewModel.toggleDawahChecklist(campId, dateKey, itemId, completed)
                                },
                                onLoadSampleTemplate = { campId ->
                                    viewModel.loadSampleDawahStarterData(campId)
                                },
                                onOpenBarakahFund = {
                                    activeFullScreen = null
                                    viewModel.selectTab(3)
                                },
                                onShowToast = { msg -> viewModel.showToast(msg) },
                                onBack = { activeFullScreen = null },
                                initialSharedPhotoPath = activeSharedPhotoForDawah,
                                onConsumeSharedPhoto = { activeSharedPhotoForDawah = null },
                                hasSampleData = sampleDataState.hasSampleData,
                                sampleRecordCount = sampleDataState.sampleRecordCount,
                                onLoadAllSampleData = { viewModel.loadDemoData(context) },
                                onClearSampleData = { viewModel.clearSampleData(context) }
                            )
                        }
                        activeFullScreen == "in_app_webview" -> {
                            InAppWebViewScreen(
                                titleBn = activeWebViewTitle.ifBlank { "গোপনীয়তা নীতি" },
                                url = activeWebViewUrl.ifBlank { AppConfig.PRIVACY_POLICY_URL },
                                onBack = {
                                    activeFullScreen = webViewReturnScreen
                                    webViewReturnScreen = null
                                }
                            )
                        }
                        activeFullScreen == "progress" -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                TopAppBar(
                                    windowInsets = WindowInsets(0, 0, 0, 0),
                                    title = {
                                        Text(
                                            text = "দৈনিক অগ্রগতি ও বিশ্লেষণ",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    navigationIcon = {
                                        IconButton(
                                            onClick = { activeFullScreen = null },
                                            modifier = Modifier.testTag("progress_overlay_back_btn")
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                                        }
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                                )
                                ProgressScreen(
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
                                    onNavigateToModule = { tabIndex, subTabIndex ->
                                        navigateToLegacyModule(tabIndex, subTabIndex)
                                    },
                                    wellbeingState = wellbeingState,
                                    onSaveReviewEnhanced = { id, date, g, c, time, tasks, imp, note, mood, gratitude ->
                                        viewModel.saveReview(id, date, g, c, time, tasks, imp, note, mood, gratitude)
                                    },
                                    onConvertImprovementToTask = { viewModel.convertImprovementToTask(it) },
                                    onConvertImprovementToHabit = { viewModel.convertImprovementToHabit(it) },
                                    hasSampleData = sampleDataState.hasSampleData,
                                    sampleRecordCount = sampleDataState.sampleRecordCount,
                                    onLoadSampleData = { viewModel.loadDemoData(context) },
                                    onClearSampleData = { viewModel.clearSampleData(context) }
                                )
                            }
                        }
                        activeFullScreen == "profile" -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                TopAppBar(
                                    windowInsets = WindowInsets(0, 0, 0, 0),
                                    title = {
                                        Text(
                                            text = "প্রোফাইল ও সেটিংস",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    navigationIcon = {
                                        IconButton(
                                            onClick = { activeFullScreen = null },
                                            modifier = Modifier.testTag("profile_overlay_back_btn")
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                                        }
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                                )
                                ProfileScreen(
                                    state = state,
                                    backupPreview = backupPreview,
                                    onUpdateSettings = { transform -> viewModel.updateSettings(context, transform) },
                                    onExportBackupJson = { cb -> viewModel.exportBackupJson(cb) },
                                    onPreviewRestoreJson = { raw -> viewModel.previewRestoreJson(raw) },
                                    onConfirmRestore = { viewModel.confirmRestoreBackup(context) },
                                    onCancelRestorePreview = { viewModel.cancelRestorePreview() },
                                    onLoadDemoData = { viewModel.loadDemoData(context) },
                                    onResetAllData = { viewModel.resetAllData(context) },
                                    onTriggerOverlayTest = { viewModel.triggerInAppOverlayCheck() },
                                    onOpenAttribution = {
                                        attributionReturnScreen = "profile"
                                        activeFullScreen = "audio_attribution"
                                    },
                                    onOpenPrivacyPolicy = {
                                        openInAppWebPage(
                                            title = "গোপনীয়তা নীতি",
                                            url = AppConfig.PRIVACY_POLICY_URL,
                                            returnTo = "profile"
                                        )
                                    },
                                    onOpenTermsOfService = {
                                        openInAppWebPage(
                                            title = "ব্যবহারের শর্তাবলি",
                                            url = AppConfig.TERMS_OF_SERVICE_URL,
                                            returnTo = "profile"
                                        )
                                    },
                                    onShowToast = { viewModel.showToast(it) },
                                    hasSampleData = sampleDataState.hasSampleData,
                                    sampleRecordCount = sampleDataState.sampleRecordCount,
                                    onClearSampleData = { viewModel.clearSampleData(context) },
                                    onOpenHomeWidget = { showHomeWidgetSetupPage = true },
                                    onOpenAutoSilent = { showPrayerAutoSilentPage = true }
                                )
                            }
                        }
                    }
                } else {
                    when (selectedTab) {
                        0 -> HomeScreen(
                            state = state,
                            quranLastRead = quranLastRead,
                            onBellClick = { viewModel.triggerInAppOverlayCheck() },
                            onSettingsClick = { activeFullScreen = "profile" },
                            onDismissBannerToday = { viewModel.dismissBannerForToday() },
                            onNavigateToPendingItem = { tabIdx -> navigateToLegacyModule(tabIdx, null) },
                            onSaveDeed = { id, type, title -> viewModel.saveDeed(id, type, title) },
                            onDeleteDeed = { id -> viewModel.deleteDeed(id) },
                            onOpenShareCard = {
                                viewModel.selectProgressSubTab(0)
                                activeFullScreen = "progress"
                            },
                            onSelectDistrict = { distId ->
                                applyManualDistrict(distId)
                            },
                            onSelectAutoLocation = { distId, lat, lon, areaLabel ->
                                applyAutoLocation(distId, lat, lon, areaLabel)
                            },
                            onShowLocationToast = { msg -> viewModel.showToast(msg) },
                            onGoToHomeWidget = { showHomeWidgetSetupPage = true },
                            onGoToAutoSilent = { showPrayerAutoSilentPage = true },
                            onGoToIslamicWallpapers = { activeFullScreen = "islamic_wallpapers" },
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                            onToggleTaskDone = { task -> viewModel.toggleTaskDone(task) },
                            onGoToTasks = {
                                viewModel.selectTab(4)
                                viewModel.selectLifeSubTab(1)
                            },
                            onGoToPrayerTracker = {
                                viewModel.selectTab(1)
                                viewModel.selectAmalSubTab(0)
                            },
                            onGoToQuran = {
                                viewModel.selectTab(2)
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
                            onGoToFocus = {
                                activeFullScreen = "breathing_exercise"
                            },
                            onQuickStartFocus = {
                                activeFullScreen = "breathing_exercise"
                            },
                            onGoToGamification = {
                                viewModel.selectProgressSubTab(2)
                                activeFullScreen = "progress"
                            },
                            onGoToRamadanMode = {
                                activeFullScreen = "ramadan_mode"
                            },
                            onGoToIslamicAcademy = {
                                activeFullScreen = "quiz_hub"
                            },
                            onGoToProphetLifestyle = {
                                activeFullScreen = "prophets_genealogy"
                            },
                            onGoToDailySunnah = {
                                activeFullScreen = "prophet_lifestyle"
                            },
                            onAdjustHijriOffset = { delta ->
                                viewModel.adjustRamadanHijriOffset(delta)
                            },
                            onGoToReflection = {
                                viewModel.selectProgressSubTab(1)
                                activeFullScreen = "progress"
                            },
                            onGoToNamesOfAllah = {
                                activeFullScreen = "names_of_allah"
                            },
                            onGoToQibla = {
                                showQiblaDialog = true
                            },
                            onGoToZakat = {
                                showZakatDialog = true
                            },
                            onGoToDawahHub = {
                                activeFullScreen = "dawah_hub"
                            },
                            onNavigateToPendingDestination = { tabIdx, subTabIdx ->
                                navigateToLegacyModule(tabIdx, subTabIdx)
                            },
                            hasSampleData = sampleDataState.hasSampleData,
                            sampleRecordCount = sampleDataState.sampleRecordCount,
                            onLoadSampleData = { viewModel.loadDemoData(context) },
                            onClearSampleData = { viewModel.clearSampleData(context) },
                            audioState = audioState,
                            onToggleAudioPlayPause = {
                                requestAudioNotificationIfNeeded()
                                DeenlipiAudioController.togglePlayPause(context, surahsMeta)
                            },
                            onPlayQuickQuran = {
                                requestAudioNotificationIfNeeded()
                                val all = surahsMeta.ifEmpty { QuranService.getSurahsMeta(context) }
                                val target = all.firstOrNull { it.number == (quranLastRead?.surahNumber ?: 1) }
                                    ?: all.firstOrNull()
                                if (target != null) {
                                    DeenlipiAudioController.playQuranSurah(
                                        context = context,
                                        surah = target,
                                        allSurahs = all,
                                        reciterId = state.settings.lastAudioReciterId.ifBlank { "alafasy" }
                                    )
                                } else {
                                    viewModel.selectTab(2)
                                }
                            },
                            onStopAudio = { DeenlipiAudioController.stopPlayback(context) }
                        )

                        1 -> {
                            val defaultAdhkarPeriod = remember(state.currentTime24) {
                                val h = state.currentTime24.substringBefore(":").toIntOrNull() ?: 8
                                if (h in 4..13) "MORNING" else "EVENING"
                            }
                            AmalScreen(
                                state = state,
                                selectedSubTab = selectedAmalSubTab,
                                onSelectSubTab = { viewModel.selectAmalSubTab(it) },
                                favoriteDuaIds = favoriteDuaIds,
                                initialAdhkarPeriod = if (selectedAmalSubTab == 2) ibadatAdhkarInitialPeriod else defaultAdhkarPeriod,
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
                                onToggleMorningEveningAdhkar = { date, period, id, comp ->
                                    viewModel.toggleMorningEveningAdhkar(date, period, id, comp)
                                },
                                onToggleFavoriteDua = { duaId ->
                                    viewModel.toggleFavoriteDua(duaId)
                                },
                                onAddDuaToAmal = { dua, target, update ->
                                    viewModel.addDuaToAmal(dua, target, update)
                                },
                                onSelectDistrict = { distId ->
                                    viewModel.updateSettings(context) { it.copy(districtId = distId, useGpsCoordinates = false) }
                                },
                                onUpdateSettings = { transform ->
                                    viewModel.updateSettings(context, transform)
                                },
                                onShowToast = { viewModel.showToast(it) },
                                hasSampleData = sampleDataState.hasSampleData,
                                sampleRecordCount = sampleDataState.sampleRecordCount,
                                onLoadSampleData = { viewModel.loadDemoData(context) },
                                onClearSampleData = { viewModel.clearSampleData(context) },
                                onImmersiveSubpageChange = { isIbadatSubpageOpen = it }
                            )
                        }

                        2 -> {
                            // Dedicated Top-Level Quran Tab (Hafezi 15-Line PDF, Noorani Quran & Qaida, Digital Reader)
                            if (activeQuranTabSurahNumber != null) {
                                val todaySurahReadSet = remember(quranDailyAyahProgress, activeQuranTabSurahNumber) {
                                    QuranProgressService.todayReadAyahsForSurah(
                                        entries = quranDailyAyahProgress,
                                        surahNumber = activeQuranTabSurahNumber!!
                                    )
                                }
                                QuranReaderScreen(
                                    surahNumber = activeQuranTabSurahNumber!!,
                                    initialAyahNumber = activeQuranTabAyahNumber,
                                    bookmarks = quranBookmarks,
                                    goal = quranGoal,
                                    onBack = { activeQuranTabSurahNumber = null },
                                    onNavigateSurah = { newSurah, newAyah ->
                                        activeQuranTabSurahNumber = newSurah
                                        activeQuranTabAyahNumber = newAyah
                                    },
                                    onToggleBookmark = { s, a, name, note ->
                                        viewModel.toggleQuranBookmark(s, a, name, note)
                                    },
                                    onRecordRead = { s, a, nameBn, nameAr ->
                                        viewModel.recordQuranRead(s, a, nameBn, nameAr)
                                    },
                                    onUpdateDisplaySettings = { ar, bn, tr ->
                                        viewModel.updateQuranDisplaySettings(ar, bn, tr)
                                    },
                                    todayReadAyahNumbers = todaySurahReadSet,
                                    arabicFontStyleId = state.settings.quranArabicFontStyle,
                                    onSelectArabicFontStyle = { styleId ->
                                        viewModel.updateQuranArabicFontStyle(styleId)
                                    },
                                    onPauseBackgroundAudio = { DeenlipiAudioController.pauseIfPlaying() },
                                    onOpenFullAudioLibrary = { activeFullScreen = "audio_library_0" },
                                    isGlobalAudioPlaying = audioState.isPlaying,
                                    onOpenHafeziPdf = { page ->
                                        activeFullScreen = "hafezi_pdf_$page"
                                    }
                                )
                            } else {
                                QuranHomeScreen(
                                    lastRead = quranLastRead,
                                    bookmarks = quranBookmarks,
                                    history = quranHistory,
                                    goal = quranGoal,
                                    onOpenSurah = { s, a ->
                                        activeQuranTabSurahNumber = s
                                        activeQuranTabAyahNumber = a
                                    },
                                    onDeleteBookmark = { s, a -> viewModel.deleteQuranBookmark(s, a) },
                                    onUpdateBookmarkNote = { s, a, note -> viewModel.updateQuranBookmarkNote(s, a, note) },
                                    onUpdateGoal = { d, k, start -> viewModel.updateQuranGoal(d, k, start) },
                                    dailyProgressSummary = quranDailyProgressSummary,
                                    weeklyProgress = quranWeeklyProgress,
                                    onOpenAudioLibrary = { tabIdx ->
                                        activeFullScreen = if (tabIdx == 1) "audio_library_1" else "audio_library_0"
                                    },
                                    onPlaySurahAudio = { surahMeta ->
                                        requestAudioNotificationIfNeeded()
                                        DeenlipiAudioController.playQuranSurah(
                                            context = context,
                                            surah = surahMeta,
                                            allSurahs = surahsMeta,
                                            reciterId = state.settings.lastAudioReciterId.ifBlank { "alafasy" }
                                        )
                                    },
                                    arabicFontStyleId = state.settings.quranArabicFontStyle,
                                    onOpenHafeziPdf = { page ->
                                        activeFullScreen = if (page != null) "hafezi_pdf_$page" else "hafezi_pdf_"
                                    },
                                    onOpenNooraniQuran = {
                                        activeFullScreen = "noorani_quran"
                                    },
                                    hasSampleData = sampleDataState.hasSampleData,
                                    sampleRecordCount = sampleDataState.sampleRecordCount,
                                    onLoadSampleData = { viewModel.loadDemoData(context) },
                                    onClearSampleData = { viewModel.clearSampleData(context) }
                                )
                            }
                        }

                        3 -> BarakahLedgerScreen(
                            transactions = barakahTransactions,
                            qarzEntries = qarzHasanaEntries,
                            purifications = interestPurifications,
                            savingsGoals = state.savingsGoals,
                            savingsDeposits = state.savingsDeposits,
                            todayDateKey = state.todayDate,
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                            onAddTransaction = { type, title, tag, emoji, amt, isUnnec ->
                                viewModel.addBarakahTransaction(
                                    type = type,
                                    title = title,
                                    categoryTag = tag,
                                    iconEmoji = emoji,
                                    amount = amt,
                                    isUnnecessary = isUnnec,
                                    dateKey = state.todayDate
                                )
                            },
                            onDeleteTransaction = { viewModel.deleteBarakahTransaction(it) },
                            onAddQarzHasana = { person, dir, amt, due, note ->
                                viewModel.addQarzHasana(person, dir, amt, due, note)
                            },
                            onRecordQarzRepayment = { id, amt ->
                                viewModel.recordQarzRepayment(id, amt)
                            },
                            onDeleteQarzHasana = { viewModel.deleteQarzHasana(it) },
                            onAddInterestPurification = { source, amt ->
                                viewModel.addInterestPurification(source, amt)
                            },
                            onClearAllPendingPurifications = { viewModel.clearAllPendingInterestPurifications() },
                            onDeletePurification = { viewModel.deleteInterestPurification(it) },
                            onSaveSavingsGoal = { id, title, targetAmt, deadline ->
                                viewModel.saveSavingsGoal(id, title, targetAmt, deadline)
                            },
                            onAddSavingsDeposit = { goalId, amt, note ->
                                viewModel.addSavingsDeposit(goalId, amt, note)
                            },
                            onMarkSavingsGoalDonated = { viewModel.markSavingsGoalDonated(it) },
                            onDeleteSavingsGoal = { viewModel.deleteSavingsGoal(it) },
                            onOpenBackupSettings = { activeFullScreen = "profile" },
                            hasSampleData = sampleDataState.hasSampleData,
                            sampleRecordCount = sampleDataState.sampleRecordCount,
                            onLoadSampleData = { viewModel.loadDemoData(context) },
                            onClearSampleData = { viewModel.clearSampleData(context) }
                        )

                        else -> MyLifeScreen(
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
                            },
                            onSaveHabit = { id, title, target -> viewModel.saveHabit(id, title, target) },
                            onDeleteHabit = { viewModel.deleteHabit(it) },
                            onAdjustHabitCount = { habit, delta -> viewModel.adjustHabitCount(habit, delta) },
                            hasSampleData = sampleDataState.hasSampleData,
                            sampleRecordCount = sampleDataState.sampleRecordCount,
                            onLoadSampleData = { viewModel.loadDemoData(context) },
                            onClearSampleData = { viewModel.clearSampleData(context) }
                        )
                    }
                }
            }
        }
    }

    }

    if (showQiblaDialog) {
        val resolvedLoc = PrayerTimesService.resolveLocation(state.settings)
        QiblaCompassDialog(
            districtName = resolvedLoc.displayNameBn,
            latitude = resolvedLoc.latitude,
            longitude = resolvedLoc.longitude,
            onDismiss = { showQiblaDialog = false }
        )
    }

    if (showZakatDialog) {
        ZakatCalculatorDialog(
            onDismiss = { showZakatDialog = false }
        )
    }

    if (showDrawerDistrictDialog) {
        DistrictSelectorDialog(
            currentDistrictId = state.settings.districtId,
            onSelect = { distId ->
                applyManualDistrict(distId, showFeedbackToast = true)
                showDrawerDistrictDialog = false
            },
            onSelectAutoLocation = { distId, lat, lon, areaLabel ->
                applyAutoLocation(distId, lat, lon, areaLabel)
                showDrawerDistrictDialog = false
            },
            onStatusMessage = { msg -> viewModel.showToast(msg) },
            onDismiss = { showDrawerDistrictDialog = false }
        )
    }

    if (showDrawerSampleLoadDialog) {
        SampleDataLoadConfirmDialog(
            onConfirm = {
                showDrawerSampleLoadDialog = false
                viewModel.loadDemoData(context)
            },
            onDismiss = { showDrawerSampleLoadDialog = false }
        )
    }

    if (showHomeWidgetSetupPage) {
        HomeWidgetSetupPage(
            settings = state.settings,
            onDismiss = { showHomeWidgetSetupPage = false },
            onShowToast = { msg -> viewModel.showToast(msg) }
        )
    }

    if (showPrayerAutoSilentPage) {
        PrayerAutoSilentPage(
            settings = state.settings,
            onDismiss = { showPrayerAutoSilentPage = false },
            onShowToast = { msg -> viewModel.showToast(msg) }
        )
    }

    if (showFeedbackRatingPage) {
        FeedbackAndRatingPage(
            isPeriodicPrompt = feedbackIsPeriodicPrompt,
            onDismiss = { showFeedbackRatingPage = false },
            onShowToast = { msg -> viewModel.showToast(msg) }
        )
    }

    if (showDrawerSampleClearDialog) {
        SampleDataClearConfirmDialog(
            onConfirm = {
                showDrawerSampleClearDialog = false
                viewModel.clearSampleData(context)
            },
            onDismiss = { showDrawerSampleClearDialog = false }
        )
    }

    // First-Launch Onboarding Modal (only shown once when onboardingCompleted == false)
    if (state.isInitialized && !state.settings.onboardingCompleted) {
        FirstLaunchOnboardingDialog(
            onComplete = { name, districtId, habitTitle, habitTarget ->
                viewModel.completeOnboarding(name, districtId, habitTitle, habitTarget, context)
            },
            onCompleteWithSampleOption = { name, districtId, habitTitle, habitTarget, includeSample ->
                viewModel.completeOnboarding(
                    userName = name,
                    districtId = districtId,
                    firstHabitTitle = habitTitle,
                    firstHabitTarget = habitTarget,
                    context = context,
                    loadSampleData = includeSample
                )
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
                navigateToLegacyModule(pending.targetTabIndex, pending.targetSubTabIndex)
            },
            onSnooze = {
                viewModel.dismissOverlayNudge()
                viewModel.showToast("ইনশাআল্লাহ পরে আবার মনে করিয়ে দেওয়া হবে")
            }
        )
    }
}
