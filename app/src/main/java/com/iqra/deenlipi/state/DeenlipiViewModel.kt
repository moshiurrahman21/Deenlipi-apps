package com.iqra.deenlipi.state

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AcademyProgressEntity
import com.iqra.deenlipi.data.ActiveFocusSessionEntity
import com.iqra.deenlipi.data.AfterPrayerAmalLogEntity
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.BarakahTransactionEntity
import com.iqra.deenlipi.data.DawahCampaignEntity
import com.iqra.deenlipi.data.DawahContactEntity
import com.iqra.deenlipi.data.DawahDailyChecklistEntity
import com.iqra.deenlipi.data.DeedEntity
import com.iqra.deenlipi.data.DhikrEntity
import com.iqra.deenlipi.data.FocusSessionEntity
import com.iqra.deenlipi.data.GoalEntity
import com.iqra.deenlipi.data.HabitEntity
import com.iqra.deenlipi.data.HabitLogEntity
import com.iqra.deenlipi.data.InterestPurificationEntity
import com.iqra.deenlipi.data.MorningEveningAdhkarLogEntity
import com.iqra.deenlipi.data.PrayerRecordEntity
import com.iqra.deenlipi.data.QarzHasanaEntity
import com.iqra.deenlipi.data.QuranBookmarkEntity
import com.iqra.deenlipi.data.QuranDailyAyahProgressEntity
import com.iqra.deenlipi.data.QuranGoalEntity
import com.iqra.deenlipi.data.QuranHistoryEntity
import com.iqra.deenlipi.data.QuranLastReadEntity
import com.iqra.deenlipi.data.RamadanDayLogEntity
import com.iqra.deenlipi.data.ReviewEntity
import com.iqra.deenlipi.data.RijalulFajrAttendanceEntity
import com.iqra.deenlipi.data.RijalulFajrChildEntity
import com.iqra.deenlipi.data.RoutineEntity
import com.iqra.deenlipi.data.RoutineLogEntity
import com.iqra.deenlipi.data.SavingsDepositEntity
import com.iqra.deenlipi.data.SavingsGoalEntity
import com.iqra.deenlipi.data.SunnahRecordEntity
import com.iqra.deenlipi.data.TasbihSessionEntity
import com.iqra.deenlipi.data.TaskEntity
import com.iqra.deenlipi.data.repositories.DeenlipiRepository
import com.iqra.deenlipi.services.ActiveFocusStatus
import com.iqra.deenlipi.services.AcademyUserStats
import com.iqra.deenlipi.services.BackupPreviewSummary
import com.iqra.deenlipi.services.BackupRestoreService
import com.iqra.deenlipi.services.BalanceScaleStatus
import com.iqra.deenlipi.services.DailyPrayerSchedule
import com.iqra.deenlipi.services.DayChartMetric
import com.iqra.deenlipi.services.DigitalWellbeingAnalytics
import com.iqra.deenlipi.services.DigitalWellbeingDashboardState
import com.iqra.deenlipi.services.DigitalWellbeingFoundationService
import com.iqra.deenlipi.services.DeenlipiAudioController
import com.iqra.deenlipi.services.FocusAnalyticsService
import com.iqra.deenlipi.services.FocusCategory
import com.iqra.deenlipi.services.FocusDashboardSummary
import com.iqra.deenlipi.services.FocusSessionPhase
import com.iqra.deenlipi.services.FocusSessionStatus
import com.iqra.deenlipi.services.FocusTimerEngine
import com.iqra.deenlipi.services.FocusTimerSnapshot
import com.iqra.deenlipi.services.GamificationService
import com.iqra.deenlipi.services.GamificationSummary
import com.iqra.deenlipi.services.GoalWithComputedProgress
import com.iqra.deenlipi.services.HijriDateInfo
import com.iqra.deenlipi.services.IslamicAcademyService
import com.iqra.deenlipi.services.JourneyHeartStatus
import com.iqra.deenlipi.services.MasnunDuaItem
import com.iqra.deenlipi.services.PendingNudgeItem
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.services.QuranDailyProgressSummary
import com.iqra.deenlipi.services.QuranProgressService
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.QuranWeeklyDayProgress
import com.iqra.deenlipi.services.RamadanOverallStats
import com.iqra.deenlipi.services.RamadanScheduleSummary
import com.iqra.deenlipi.services.RamadanService
import com.iqra.deenlipi.services.ReflectionAnalyticsSummary
import com.iqra.deenlipi.services.ReflectionWellbeingService
import com.iqra.deenlipi.services.ReminderService
import com.iqra.deenlipi.services.SampleDataState
import com.iqra.deenlipi.services.SampleDataTracker
import com.iqra.deenlipi.services.ShareCardInput
import com.iqra.deenlipi.services.ShareCardRenderer
import com.iqra.deenlipi.services.ShareCardType
import com.iqra.deenlipi.services.StreakAndProgressService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class FocusPhaseCueEvent(
    val eventId: Long,
    val completedPhase: String,
    val activeNextSession: ActiveFocusSessionEntity? = null
)

data class DeenlipiUiState(
    val isInitialized: Boolean = false,
    val todayDate: String = BengaliFormat.todayDateKey(),
    val todayReadableBn: String = BengaliFormat.formatReadableDateBn(BengaliFormat.todayDateKey()),
    val currentTime24: String = "08:00",
    val settings: AppSettingsEntity = AppSettingsEntity(),
    val prayerSchedule: DailyPrayerSchedule = PrayerTimesService.getPrayerSchedule(AppSettingsEntity()),
    val balanceScale: BalanceScaleStatus = StreakAndProgressService.calculateBalanceScale(
        BengaliFormat.todayDateKey(), emptyList(), emptyList(), emptyList()
    ),
    val journeyHeart: JourneyHeartStatus = StreakAndProgressService.calculateJourneyHeart(
        BengaliFormat.todayDateKey(), emptyList(), emptyList()
    ),
    val habits: List<HabitEntity> = emptyList(),
    val habitLogs: List<HabitLogEntity> = emptyList(),
    val routines: List<RoutineEntity> = emptyList(),
    val routineLogs: List<RoutineLogEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val goalsWithProgress: List<GoalWithComputedProgress> = emptyList(),
    val reviews: List<ReviewEntity> = emptyList(),
    val savingsGoals: List<SavingsGoalEntity> = emptyList(),
    val savingsDeposits: List<SavingsDepositEntity> = emptyList(),
    val prayerRecords: List<PrayerRecordEntity> = emptyList(),
    val sunnahRecords: List<SunnahRecordEntity> = emptyList(),
    val afterPrayerAmalLogs: List<AfterPrayerAmalLogEntity> = emptyList(),
    val dhikrs: List<DhikrEntity> = emptyList(),
    val tasbihSessions: List<TasbihSessionEntity> = emptyList(),
    val morningEveningAdhkarLogs: List<MorningEveningAdhkarLogEntity> = emptyList(),
    val activeDhikrId: String? = null,
    val focusSessions: List<FocusSessionEntity> = emptyList(),
    val activeFocusSession: ActiveFocusSessionEntity? = null,
    val focusTimerSnapshot: FocusTimerSnapshot? = null,
    val focusSummary: FocusDashboardSummary = FocusAnalyticsService.computeDashboardSummary(emptyList()),
    val chart7Days: List<DayChartMetric> = emptyList(),
    val topPendingItem: PendingNudgeItem? = null,
    val gamificationSummary: GamificationSummary = GamificationSummary(),
    val ramadanCalendar: HijriDateInfo? = null,
    val ramadanSchedule: RamadanScheduleSummary? = null,
    val reflectionAnalytics: ReflectionAnalyticsSummary = ReflectionAnalyticsSummary()
)

enum class RamadanChecklistField {
    FASTING,
    SEHRI,
    IFTAR_DUA,
    TAHAJJUD,
    CHARITY
}

class DeenlipiViewModel(
    private val repository: DeenlipiRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(0) // 0=Home, 1=MyLife, 2=Amal, 3=Progress, 4=Profile
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _selectedLifeSubTab = MutableStateFlow(0) // 0=Routine, 1=Tasks, 2=Goals
    val selectedLifeSubTab: StateFlow<Int> = _selectedLifeSubTab.asStateFlow()

    private val _selectedAmalSubTab = MutableStateFlow(0) // 0=Habits, 1=IslamicCorner, 2=Sadaqah
    val selectedAmalSubTab: StateFlow<Int> = _selectedAmalSubTab.asStateFlow()

    private val _selectedProgressSubTab = MutableStateFlow(0) // 0=Charts, 1=Share, 2=DailyReview
    val selectedProgressSubTab: StateFlow<Int> = _selectedProgressSubTab.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _showOverlayNudge = MutableStateFlow(false)
    val showOverlayNudge: StateFlow<Boolean> = _showOverlayNudge.asStateFlow()

    private val _backupPreview = MutableStateFlow<BackupPreviewSummary?>(null)
    val backupPreview: StateFlow<BackupPreviewSummary?> = _backupPreview.asStateFlow()

    val quranBookmarks: StateFlow<List<QuranBookmarkEntity>> = repository.quranBookmarksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quranHistory: StateFlow<List<QuranHistoryEntity>> = repository.quranHistoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quranLastRead: StateFlow<QuranLastReadEntity?> = repository.quranLastReadFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val favoriteDuaIds: StateFlow<Set<String>> = repository.favoriteDuasFlow
        .map { list -> list.map { it.duaId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val ramadanLogs: StateFlow<List<RamadanDayLogEntity>> = repository.ramadanDayLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ramadanStats: StateFlow<RamadanOverallStats> = combine(
        repository.ramadanDayLogsFlow,
        repository.quranGoalFlow,
        repository.quranDailyAyahProgressFlow
    ) { logs, goal, ayahs ->
        RamadanService.computeOverallStats(logs, goal, ayahs)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        RamadanOverallStats()
    )

    val quranGoal: StateFlow<QuranGoalEntity> = repository.quranGoalFlow
        .combine(MutableStateFlow(Unit)) { goal, _ ->
            goal ?: QuranGoalEntity()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QuranGoalEntity())

    val quranDailyAyahProgress: StateFlow<List<QuranDailyAyahProgressEntity>> =
        repository.quranDailyAyahProgressFlow
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val afterPrayerAmalLogs: StateFlow<List<AfterPrayerAmalLogEntity>> = repository.afterPrayerAmalLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val academyProgress: StateFlow<List<AcademyProgressEntity>> = repository.academyProgressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val barakahTransactions: StateFlow<List<BarakahTransactionEntity>> = repository.barakahTransactionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val qarzHasanaEntries: StateFlow<List<QarzHasanaEntity>> = repository.qarzHasanaFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val interestPurifications: StateFlow<List<InterestPurificationEntity>> = repository.interestPurificationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dawahCampaigns: StateFlow<List<DawahCampaignEntity>> = repository.dawahCampaignsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rijalulFajrChildren: StateFlow<List<RijalulFajrChildEntity>> = repository.rijalulFajrChildrenFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rijalulFajrAttendances: StateFlow<List<RijalulFajrAttendanceEntity>> = repository.rijalulFajrAttendancesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dawahContacts: StateFlow<List<DawahContactEntity>> = repository.dawahContactsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dawahChecklists: StateFlow<List<DawahDailyChecklistEntity>> = repository.dawahChecklistsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val academyStats: StateFlow<AcademyUserStats> = repository.academyProgressFlow
        .map { IslamicAcademyService.computeUserStats(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AcademyUserStats(0, 0, 0, 0))

    private val _activeDhikrId = MutableStateFlow<String?>(null)
    val activeDhikrId: StateFlow<String?> = _activeDhikrId.asStateFlow()

    private val _clockTickMillis = MutableStateFlow(System.currentTimeMillis())
    private var autoCompletedUuidGuard: String? = null

    private val localDateKeyFlow = _clockTickMillis
        .map { FocusAnalyticsService.localDateKey(it, TimeZone.getDefault()) }
        .distinctUntilChanged()

    val quranDailyProgressSummary: StateFlow<QuranDailyProgressSummary> = combine(
        quranDailyAyahProgress,
        quranGoal,
        localDateKeyFlow
    ) { entries, goal, todayKey ->
        QuranProgressService.calculateDailySummary(
            entries = entries,
            dailyTargetAyahs = goal.dailyTargetAyahs,
            todayDateKey = todayKey
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        QuranProgressService.calculateDailySummary(emptyList(), 10)
    )

    val quranWeeklyProgress: StateFlow<List<QuranWeeklyDayProgress>> = combine(
        quranDailyAyahProgress,
        localDateKeyFlow
    ) { entries, todayKey ->
        QuranProgressService.calculateWeeklyProgress(
            entries = entries,
            todayDateKey = todayKey,
            timeZone = TimeZone.getDefault()
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        QuranProgressService.calculateWeeklyProgress(emptyList())
    )

    private val _wellbeingState = MutableStateFlow(DigitalWellbeingFoundationService.emptyDashboardState())
    val wellbeingState: StateFlow<DigitalWellbeingDashboardState> = _wellbeingState.asStateFlow()

    private val _focusPhaseCueEvent = MutableStateFlow<FocusPhaseCueEvent?>(null)
    val focusPhaseCueEvent: StateFlow<FocusPhaseCueEvent?> = _focusPhaseCueEvent.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            // Recover any session that finished while app process was dead
            val recovered = repository.getActiveFocusSessionOnce()
            if (recovered != null && recovered.status == ActiveFocusStatus.RUNNING) {
                val nowWall = System.currentTimeMillis()
                val snap = FocusTimerEngine.computeSnapshot(
                    recovered,
                    nowWallMs = nowWall,
                    nowMonoMs = FocusTimerEngine.currentMonotonicMs(nowWall)
                )
                if (snap.hasReachedTarget) {
                    autoCompletedUuidGuard = recovered.sessionUuid
                    repository.moveActiveFocusToCompletion(nowWall, FocusTimerEngine.currentMonotonicMs(nowWall))
                }
            }
        }
        // Single 1-second ticker for live prayer countdown, routine highlight, & time-based focus engine
        viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val nowWall = System.currentTimeMillis()
                _clockTickMillis.value = nowWall
                val active = uiState.value.activeFocusSession
                if (active != null && active.status == ActiveFocusStatus.RUNNING) {
                    val nowMono = FocusTimerEngine.currentMonotonicMs(nowWall)
                    val snap = FocusTimerEngine.computeSnapshot(active, nowWall, nowMono)
                    if (snap.hasReachedTarget && autoCompletedUuidGuard != active.sessionUuid) {
                        autoCompletedUuidGuard = active.sessionUuid
                        val settings = uiState.value.settings
                        if (active.sessionPhase == FocusSessionPhase.FOCUS &&
                            settings.pomodoroEnabled &&
                            settings.pomodoroAutoStartBreak
                        ) {
                            repository.moveActiveFocusToCompletion(nowWall, nowMono)
                            val savedResult = repository.finalizeActiveFocusSession(
                                status = FocusSessionStatus.COMPLETED,
                                reflectionNote = "",
                                nowWallMs = nowWall,
                                nowMonoMs = nowMono
                            )
                            if (savedResult.isSuccess) {
                                val nextCycleCount = active.pomodoroCycleCount + 1
                                val nextBreakPhase = FocusSessionPhase.nextBreakPhase(
                                    completedCycles = nextCycleCount,
                                    sessionsBeforeLongBreak = settings.pomodoroSessionsBeforeLongBreak
                                )
                                val breakMinutes = if (nextBreakPhase == FocusSessionPhase.LONG_BREAK) {
                                    settings.pomodoroLongBreakMinutes
                                } else {
                                    settings.pomodoroShortBreakMinutes
                                }
                                val breakResult = repository.startPomodoroBreakSession(
                                    phase = nextBreakPhase,
                                    breakMinutes = breakMinutes,
                                    completedCycleCount = nextCycleCount,
                                    baseCategory = FocusCategory.fromId(active.category),
                                    nowWallMs = nowWall,
                                    nowMonoMs = nowMono
                                )
                                autoCompletedUuidGuard = null
                                _focusPhaseCueEvent.value = FocusPhaseCueEvent(
                                    eventId = nowWall,
                                    completedPhase = FocusSessionPhase.FOCUS,
                                    activeNextSession = breakResult.getOrNull()
                                )
                                showToast("ফোকাস সম্পন্ন! বিশ্রামের বিরতি শুরু হয়েছে")
                            }
                        } else {
                            repository.moveActiveFocusToCompletion(nowWall, nowMono)
                            _focusPhaseCueEvent.value = FocusPhaseCueEvent(
                                eventId = nowWall,
                                completedPhase = active.sessionPhase,
                                activeNextSession = null
                            )
                        }
                    }
                }
            }
        }
    }

    private val coreDataFlow = combine(
        repository.settingsFlow,
        repository.deedsFlow,
        repository.habitsFlow,
        repository.habitLogsFlow,
        repository.goalsFlow
    ) { settings, deeds, habits, habitLogs, goals ->
        CoreDataPart1(
            settings = settings ?: AppSettingsEntity(),
            isInitialized = settings != null,
            deeds = deeds,
            habits = habits,
            habitLogs = habitLogs,
            goals = goals
        )
    }

    private val secondaryDataFlow = combine(
        combine(repository.tasksFlow, repository.routinesFlow, repository.routineLogsFlow) { t, r, rl ->
            Triple(t, r, rl)
        },
        combine(repository.reviewsFlow, repository.savingsGoalsFlow, repository.savingsDepositsFlow) { rev, sg, sd ->
            Triple(rev, sg, sd)
        },
        combine(repository.prayerRecordsFlow, repository.sunnahRecordsFlow, repository.afterPrayerAmalLogsFlow) { p, s, a ->
            Triple(p, s, a)
        },
        combine(repository.dhikrsFlow, repository.tasbihSessionsFlow, repository.morningEveningAdhkarLogsFlow) { d, ts, m ->
            Triple(d, ts, m)
        },
        repository.quranHistoryFlow
    ) { (tasks, routines, routineLogs), (reviews, savingsGoals, savingsDeposits), (prayerRecords, sunnahRecords, afterPrayerAmalLogs), (dhikrs, tasbihSessions, morningEveningAdhkarLogs), quranHistory ->
        CoreDataPart2(
            tasks = tasks,
            routines = routines,
            routineLogs = routineLogs,
            reviews = reviews,
            savingsGoals = savingsGoals,
            savingsDeposits = savingsDeposits,
            prayerRecords = prayerRecords,
            sunnahRecords = sunnahRecords,
            afterPrayerAmalLogs = afterPrayerAmalLogs,
            dhikrs = dhikrs,
            tasbihSessions = tasbihSessions,
            morningEveningAdhkarLogs = morningEveningAdhkarLogs,
            quranHistory = quranHistory
        )
    }

    private val focusDataFlow = combine(
        repository.focusSessionsFlow,
        repository.activeFocusSessionFlow,
        repository.quranDailyAyahProgressFlow
    ) { focusSessions, activeSession, quranDailyProgress ->
        Triple(focusSessions, activeSession, quranDailyProgress)
    }

    private val databaseMetricsFlow = combine(
        coreDataFlow,
        secondaryDataFlow,
        focusDataFlow
    ) { p1, p2, (focusSessions, activeFocusSession, quranDailyProgress) ->
        val nowMillis = System.currentTimeMillis()
        val today = BengaliFormat.todayDateKey(nowMillis)
        val balanceScale = StreakAndProgressService.calculateBalanceScale(
            todayDate = today,
            allDeeds = p1.deeds,
            activeHabits = p1.habits,
            allHabitLogs = p1.habitLogs
        )
        val journeyHeart = StreakAndProgressService.calculateJourneyHeart(
            todayDate = today,
            activeHabits = p1.habits,
            allHabitLogs = p1.habitLogs,
            nowMillis = nowMillis
        )
        val goalsWithProgress = StreakAndProgressService.computeGoalsWithProgress(p1.goals, p2.tasks)
        val chart7Days = StreakAndProgressService.calculate7DayChartMetrics(
            allDeeds = p1.deeds,
            activeHabits = p1.habits,
            allHabitLogs = p1.habitLogs,
            allRoutines = p2.routines,
            allRoutineLogs = p2.routineLogs,
            allTasks = p2.tasks,
            nowMillis = nowMillis
        )
        val topPending = ReminderService.findTopPendingItem(
            todayDate = today,
            tasks = p2.tasks,
            routines = p2.routines,
            routineLogs = p2.routineLogs,
            habits = p1.habits,
            habitLogs = p1.habitLogs
        )
        val localFocusDateKey = FocusAnalyticsService.localDateKey(nowMillis)
        val focusSummary = FocusAnalyticsService.computeDashboardSummary(
            allSessions = focusSessions,
            todayDateKey = localFocusDateKey
        )
        val gamificationSummary = GamificationService.computeSummary(
            todayDate = today,
            prayerRecords = p2.prayerRecords,
            sunnahRecords = p2.sunnahRecords,
            quranHistory = p2.quranHistory,
            quranDailyAyahProgress = quranDailyProgress,
            afterPrayerAmalLogs = p2.afterPrayerAmalLogs,
            morningEveningAdhkarLogs = p2.morningEveningAdhkarLogs,
            tasbihSessions = p2.tasbihSessions,
            habits = p1.habits,
            habitLogs = p1.habitLogs,
            deeds = p1.deeds,
            routineLogs = p2.routineLogs,
            tasks = p2.tasks,
            goals = p1.goals,
            focusSessions = focusSessions,
            savingsDeposits = p2.savingsDeposits,
            reviews = p2.reviews,
            journeyHeart = journeyHeart,
            nowMillis = nowMillis
        )
        DatabaseDerivedMetrics(
            p1 = p1,
            p2 = p2,
            focusSessions = focusSessions,
            activeFocusSession = activeFocusSession,
            quranDailyProgress = quranDailyProgress,
            focusSummary = focusSummary,
            focusCalculationDate = localFocusDateKey,
            calculationDate = today,
            todayReadableBn = BengaliFormat.formatReadableDateBn(today),
            balanceScale = balanceScale,
            journeyHeart = journeyHeart,
            goalsWithProgress = goalsWithProgress,
            chart7Days = chart7Days,
            topPendingItem = topPending,
            gamificationSummary = gamificationSummary
        )
    }.flowOn(Dispatchers.Default)

    val uiState: StateFlow<DeenlipiUiState> = combine(
        databaseMetricsFlow,
        _clockTickMillis
    ) { dbMetrics, nowMillis ->
        val today = BengaliFormat.todayDateKey(nowMillis)
        val effectiveMetrics = if (today != dbMetrics.calculationDate) {
            val p1 = dbMetrics.p1
            val p2 = dbMetrics.p2
            val balanceScale = StreakAndProgressService.calculateBalanceScale(
                todayDate = today,
                allDeeds = p1.deeds,
                activeHabits = p1.habits,
                allHabitLogs = p1.habitLogs
            )
            val journeyHeart = StreakAndProgressService.calculateJourneyHeart(
                todayDate = today,
                activeHabits = p1.habits,
                allHabitLogs = p1.habitLogs,
                nowMillis = nowMillis
            )
            val chart7Days = StreakAndProgressService.calculate7DayChartMetrics(
                allDeeds = p1.deeds,
                activeHabits = p1.habits,
                allHabitLogs = p1.habitLogs,
                allRoutines = p2.routines,
                allRoutineLogs = p2.routineLogs,
                allTasks = p2.tasks,
                nowMillis = nowMillis
            )
            val topPending = ReminderService.findTopPendingItem(
                todayDate = today,
                tasks = p2.tasks,
                routines = p2.routines,
                routineLogs = p2.routineLogs,
                habits = p1.habits,
                habitLogs = p1.habitLogs
            )
            val gamificationSummary = GamificationService.computeSummary(
                todayDate = today,
                prayerRecords = p2.prayerRecords,
                sunnahRecords = p2.sunnahRecords,
                quranHistory = p2.quranHistory,
                quranDailyAyahProgress = dbMetrics.quranDailyProgress,
                afterPrayerAmalLogs = p2.afterPrayerAmalLogs,
                morningEveningAdhkarLogs = p2.morningEveningAdhkarLogs,
                tasbihSessions = p2.tasbihSessions,
                habits = p1.habits,
                habitLogs = p1.habitLogs,
                deeds = p1.deeds,
                routineLogs = p2.routineLogs,
                tasks = p2.tasks,
                goals = p1.goals,
                focusSessions = dbMetrics.focusSessions,
                savingsDeposits = p2.savingsDeposits,
                reviews = p2.reviews,
                journeyHeart = journeyHeart,
                nowMillis = nowMillis
            )
            dbMetrics.copy(
                calculationDate = today,
                todayReadableBn = BengaliFormat.formatReadableDateBn(today),
                balanceScale = balanceScale,
                journeyHeart = journeyHeart,
                chart7Days = chart7Days,
                topPendingItem = topPending,
                gamificationSummary = gamificationSummary
            )
        } else {
            dbMetrics
        }

        val timeSdf = SimpleDateFormat("HH:mm", Locale.US).apply {
            timeZone = BengaliFormat.dhakaTimeZone
        }
        val currentTime24 = timeSdf.format(Date(nowMillis))
        val prayerSchedule = PrayerTimesService.getPrayerSchedule(effectiveMetrics.p1.settings, nowMillis)
        val localFocusToday = FocusAnalyticsService.localDateKey(nowMillis)
        val effectiveFocusSummary = if (localFocusToday != effectiveMetrics.focusCalculationDate) {
            FocusAnalyticsService.computeDashboardSummary(effectiveMetrics.focusSessions, localFocusToday)
        } else {
            effectiveMetrics.focusSummary
        }
        val activeFocus = effectiveMetrics.activeFocusSession
        val focusSnapshot = activeFocus?.let {
            FocusTimerEngine.computeSnapshot(
                session = it,
                nowWallMs = nowMillis,
                nowMonoMs = FocusTimerEngine.currentMonotonicMs(nowMillis)
            )
        }

        val ramadanCalendar = RamadanService.computeRamadanCalendarInfo(
            nowMillis = nowMillis,
            hijriDayOffset = effectiveMetrics.p1.settings.ramadanHijriDayOffset
        )
        val ramadanSchedule = RamadanService.computeScheduleSummary(
            nowMillis = nowMillis,
            settings = effectiveMetrics.p1.settings
        )
        val reflectionAnalytics = ReflectionWellbeingService.computeAnalytics(
            reviews = effectiveMetrics.p2.reviews,
            todayDateKey = today
        )

        DeenlipiUiState(
            isInitialized = effectiveMetrics.p1.isInitialized,
            todayDate = today,
            todayReadableBn = effectiveMetrics.todayReadableBn,
            currentTime24 = currentTime24,
            settings = effectiveMetrics.p1.settings,
            prayerSchedule = prayerSchedule,
            balanceScale = effectiveMetrics.balanceScale,
            journeyHeart = effectiveMetrics.journeyHeart,
            habits = effectiveMetrics.p1.habits,
            habitLogs = effectiveMetrics.p1.habitLogs,
            routines = effectiveMetrics.p2.routines,
            routineLogs = effectiveMetrics.p2.routineLogs,
            tasks = effectiveMetrics.p2.tasks,
            goalsWithProgress = effectiveMetrics.goalsWithProgress,
            reviews = effectiveMetrics.p2.reviews,
            savingsGoals = effectiveMetrics.p2.savingsGoals,
            savingsDeposits = effectiveMetrics.p2.savingsDeposits,
            prayerRecords = effectiveMetrics.p2.prayerRecords,
            sunnahRecords = effectiveMetrics.p2.sunnahRecords,
            afterPrayerAmalLogs = effectiveMetrics.p2.afterPrayerAmalLogs,
            dhikrs = effectiveMetrics.p2.dhikrs,
            tasbihSessions = effectiveMetrics.p2.tasbihSessions,
            morningEveningAdhkarLogs = effectiveMetrics.p2.morningEveningAdhkarLogs,
            activeDhikrId = _activeDhikrId.value
                ?: effectiveMetrics.p2.dhikrs.firstOrNull { it.id == "default_subhanallah" || it.id == "subhanallah" }?.id
                ?: effectiveMetrics.p2.dhikrs.firstOrNull()?.id,
            focusSessions = effectiveMetrics.focusSessions,
            activeFocusSession = activeFocus,
            focusTimerSnapshot = focusSnapshot,
            focusSummary = effectiveFocusSummary,
            chart7Days = effectiveMetrics.chart7Days,
            topPendingItem = effectiveMetrics.topPendingItem,
            gamificationSummary = effectiveMetrics.gamificationSummary,
            ramadanCalendar = ramadanCalendar,
            ramadanSchedule = ramadanSchedule,
            reflectionAnalytics = reflectionAnalytics
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DeenlipiUiState()
    )

    private val coreSampleCountFlow = combine(
        uiState,
        repository.deedsFlow
    ) { s, deeds ->
        deeds.count { SampleDataTracker.isDemoId(it.id) } +
            s.habits.count { SampleDataTracker.isDemoId(it.id) } +
            s.routines.count { SampleDataTracker.isDemoId(it.id) } +
            s.tasks.count { SampleDataTracker.isDemoId(it.id) } +
            s.goalsWithProgress.count { SampleDataTracker.isDemoId(it.goal.id) } +
            s.reviews.count { SampleDataTracker.isDemoId(it.id) } +
            s.savingsGoals.count { SampleDataTracker.isDemoId(it.id) } +
            s.prayerRecords.count { SampleDataTracker.isDemoId(it.id) } +
            s.sunnahRecords.count { SampleDataTracker.isDemoId(it.id) } +
            s.afterPrayerAmalLogs.count { SampleDataTracker.isDemoId(it.id) } +
            s.tasbihSessions.count { SampleDataTracker.isDemoId(it.id) } +
            s.morningEveningAdhkarLogs.count { SampleDataTracker.isDemoId(it.id) } +
            s.focusSessions.count { SampleDataTracker.isDemoId(it.id) }
    }

    private val barakahSampleCountFlow = combine(
        barakahTransactions,
        qarzHasanaEntries,
        interestPurifications
    ) { txs, qarz, purifications ->
        txs.count { SampleDataTracker.isDemoId(it.id) } +
            qarz.count { SampleDataTracker.isDemoId(it.id) } +
            purifications.count { SampleDataTracker.isDemoId(it.id) }
    }

    private val dawahSampleCountFlow = combine(
        rijalulFajrChildren,
        dawahContacts,
        dawahChecklists
    ) { children, contacts, checklists ->
        children.count { SampleDataTracker.isDemoId(it.id) } +
            contacts.count { SampleDataTracker.isDemoId(it.id) } +
            checklists.count { SampleDataTracker.isDemoId(it.id) }
    }

    private val quranRamadanSampleCountFlow = combine(
        quranBookmarks,
        quranHistory,
        quranDailyAyahProgress,
        ramadanLogs
    ) { bookmarks, history, dailyAyahs, ramadan ->
        bookmarks.count { SampleDataTracker.isDemoId(it.id) } +
            history.count { SampleDataTracker.isDemoId(it.id) } +
            dailyAyahs.count { SampleDataTracker.isDemoId(it.id) } +
            ramadan.count { it.note.startsWith(SampleDataTracker.DEMO_NOTE_TAG) }
    }

    val sampleDataState: StateFlow<SampleDataState> = combine(
        coreSampleCountFlow,
        barakahSampleCountFlow,
        dawahSampleCountFlow,
        quranRamadanSampleCountFlow
    ) { coreCount, barakahCount, dawahCount, quranRamadanCount ->
        val total = coreCount + barakahCount + dawahCount + quranRamadanCount
        SampleDataState(
            hasSampleData = total > 0,
            sampleRecordCount = total
        )
    }.distinctUntilChanged().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SampleDataState()
    )

    fun selectTab(index: Int) {
        _selectedTab.value = index.coerceIn(0, 4)
    }

    fun selectLifeSubTab(index: Int) {
        _selectedLifeSubTab.value = index.coerceIn(0, 4)
    }

    fun selectAmalSubTab(index: Int) {
        _selectedAmalSubTab.value = index.coerceIn(0, 3)
    }

    fun recordPrayer(date: String, prayerKey: String, status: String, isJamaat: Boolean = false, note: String? = null) {
        viewModelScope.launch {
            repository.recordPrayer(date, prayerKey, status, isJamaat, note)
        }
    }

    fun toggleAfterPrayerAmal(
        date: String,
        prayerKey: String,
        amalId: String,
        completed: Boolean,
        count: Int = 1
    ) {
        viewModelScope.launch {
            repository.toggleAfterPrayerAmal(date, prayerKey, amalId, completed, count)
        }
    }

    fun clearPrayerRecord(date: String, prayerKey: String) {
        viewModelScope.launch {
            repository.clearPrayerRecord(date, prayerKey)
        }
    }

    fun toggleSunnah(date: String, sunnahKey: String, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleSunnah(date, sunnahKey, completed)
        }
    }

    fun selectDhikr(id: String) {
        _activeDhikrId.value = id
    }

    fun incrementDhikrCount(dhikr: DhikrEntity, targetCount: Int = dhikr.targetCount) {
        if (_activeDhikrId.value.isNullOrBlank()) {
            _activeDhikrId.value = dhikr.id
        }
        viewModelScope.launch {
            // Respect target limit when positive: stop cleanly at limit (e.g., 33/33)
            if (targetCount > 0 && dhikr.currentCount >= targetCount) return@launch
            val newCount = dhikr.currentCount + 1
            repository.updateDhikrCount(dhikr.id, newCount)
            if (targetCount > 0 && newCount == targetCount) {
                // Record completed target session
                repository.recordTasbihSession(
                    dhikrId = dhikr.id,
                    dhikrNameBn = dhikr.nameBn,
                    date = BengaliFormat.todayDateKey(),
                    count = targetCount,
                    target = targetCount
                )
            }
        }
    }

    fun decrementDhikrCount(dhikr: DhikrEntity) {
        viewModelScope.launch {
            val newCount = (dhikr.currentCount - 1).coerceAtLeast(0)
            repository.updateDhikrCount(dhikr.id, newCount)
        }
    }

    fun resetDhikrSession(dhikr: DhikrEntity, targetCount: Int = dhikr.targetCount) {
        viewModelScope.launch {
            if (dhikr.currentCount > 0) {
                repository.recordTasbihSession(
                    dhikrId = dhikr.id,
                    dhikrNameBn = dhikr.nameBn,
                    date = BengaliFormat.todayDateKey(),
                    count = dhikr.currentCount,
                    target = targetCount
                )
            }
            repository.resetDhikrSession(dhikr.id)
        }
    }

    fun saveCustomDhikr(
        nameBn: String,
        arabicText: String,
        pronunciationBn: String,
        meaningBn: String,
        targetCount: Int = 33
    ) {
        viewModelScope.launch {
            val savedId = repository.saveDhikr(
                id = null,
                nameBn = nameBn,
                arabicText = arabicText,
                pronunciationBn = pronunciationBn,
                meaningBn = meaningBn,
                targetCount = targetCount
            )
            _activeDhikrId.value = savedId
            _toastMessage.value = "নতুন জিকির যোগ করা হয়েছে"
        }
    }

    fun updateDhikrTarget(dhikr: DhikrEntity, targetCount: Int) {
        viewModelScope.launch {
            repository.saveDhikr(
                id = dhikr.id,
                nameBn = dhikr.nameBn,
                arabicText = dhikr.arabicText,
                pronunciationBn = dhikr.pronunciationBn,
                meaningBn = dhikr.meaningBn,
                targetCount = targetCount.coerceAtLeast(0)
            )
            showToast(
                if (targetCount > 0) "লক্ষ্য ${BengaliFormat.number(targetCount)} এ আপডেট হয়েছে"
                else "সীমাহীন জিকির মোড চালু হয়েছে"
            )
        }
    }

    fun deleteCustomDhikr(dhikrId: String) {
        viewModelScope.launch {
            repository.deleteDhikr(dhikrId)
            _toastMessage.value = "জিকিরটি মুছে ফেলা হয়েছে"
        }
    }

    fun toggleMorningEveningAdhkar(
        date: String,
        period: String,
        adhkarId: String,
        completed: Boolean
    ) {
        viewModelScope.launch {
            repository.toggleMorningEveningAdhkar(date, period, adhkarId, completed)
        }
    }

    fun selectProgressSubTab(index: Int) {
        _selectedProgressSubTab.value = index.coerceIn(0, 3)
    }

    fun navigateToModuleDestination(tabIndex: Int, subTabIndex: Int? = null) {
        val safeTab = tabIndex.coerceIn(0, 4)
        _selectedTab.value = safeTab
        if (subTabIndex != null) {
            when (safeTab) {
                1 -> _selectedLifeSubTab.value = subTabIndex.coerceIn(0, 4)
                2 -> _selectedAmalSubTab.value = subTabIndex.coerceIn(0, 3)
                3 -> _selectedProgressSubTab.value = subTabIndex.coerceIn(0, 2)
            }
        }
    }

    fun navigateToGamification() {
        navigateToModuleDestination(tabIndex = 3, subTabIndex = 2)
    }

    // --- Ramadan Special Mode Actions (Sprint 3.5) ---
    fun toggleRamadanMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(ramadanModeEnabled = enabled) }
            showToast(if (enabled) "রমজান বিশেষ মোড সক্রিয় হয়েছে" else "রমজান বিশেষ মোড বন্ধ হয়েছে")
        }
    }

    fun adjustRamadanHijriOffset(delta: Int) {
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(ramadanHijriDayOffset = (it.ramadanHijriDayOffset + delta).coerceIn(-2, 2))
            }
        }
    }

    fun toggleRamadanChecklistField(
        dateKey: String,
        field: RamadanChecklistField,
        ramadanDayNumber: Int?
    ) {
        viewModelScope.launch {
            repository.updateRamadanDay(dateKey, ramadanDayNumber) { log ->
                when (field) {
                    RamadanChecklistField.FASTING -> log.copy(fastingCompleted = !log.fastingCompleted)
                    RamadanChecklistField.SEHRI -> log.copy(sehriHad = !log.sehriHad)
                    RamadanChecklistField.IFTAR_DUA -> log.copy(iftarSupplicated = !log.iftarSupplicated)
                    RamadanChecklistField.TAHAJJUD -> log.copy(tahajjudDone = !log.tahajjudDone)
                    RamadanChecklistField.CHARITY -> log.copy(charityDone = !log.charityDone)
                }
            }
        }
    }

    fun setRamadanTaraweehRakat(dateKey: String, rakat: Int, ramadanDayNumber: Int?) {
        viewModelScope.launch {
            repository.updateRamadanDay(dateKey, ramadanDayNumber) { log ->
                log.copy(taraweehRakat = rakat.coerceIn(0, 40))
            }
        }
    }

    fun setRamadanJuzCompleted(dateKey: String, juz: Int, ramadanDayNumber: Int?) {
        viewModelScope.launch {
            repository.updateRamadanDay(dateKey, ramadanDayNumber) { log ->
                log.copy(quranJuzCompleted = juz.coerceIn(0, 30))
            }
        }
    }

    fun navigateToShare30DayCard() {
        _selectedTab.value = 3
        _selectedProgressSubTab.value = 1
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun triggerInAppOverlayCheck() {
        val state = uiState.value
        if (state.topPendingItem != null) {
            _showOverlayNudge.value = true
        } else {
            showToast("আলহামদুলিল্লাহ, এই মুহূর্তে কোনো কাজ বাকি নেই!")
        }
    }

    fun dismissOverlayNudge() {
        _showOverlayNudge.value = false
    }

    fun completeOnboarding(
        userName: String,
        districtId: String,
        firstHabitTitle: String,
        firstHabitTarget: Int,
        context: Context? = null,
        loadSampleData: Boolean = false
    ) {
        viewModelScope.launch {
            try {
                repository.updateSettings { current ->
                    current.copy(
                        userName = userName.trim(),
                        districtId = districtId,
                        onboardingCompleted = true
                    )
                }
                if (firstHabitTitle.isNotBlank()) {
                    repository.saveHabit(
                        id = "default_fajr_habit",
                        title = firstHabitTitle.trim(),
                        dailyTarget = firstHabitTarget.coerceAtLeast(1),
                        firstHabitReplace = true
                    )
                }
                if (loadSampleData) {
                    repository.loadDemoData(context)
                }
                if (context != null) {
                    ReminderService.syncScheduledReminders(context, repository.getSettings())
                }
                showToast(
                    if (loadSampleData) {
                        "স্বাগতম! সব ফিচারে কার্যকরী নমুনা ডেটা লোড হয়েছে — যেকোনো সময় ১ ট্যাপে মুছতে পারবেন।"
                    } else {
                        "দ্বীনলিপিতে আপনাকে স্বাগতম!"
                    }
                )
            } catch (e: Exception) {
                showToast(e.message ?: "ত্রুটি ঘটেছে")
            }
        }
    }

    fun dismissBannerForToday() {
        viewModelScope.launch {
            val today = uiState.value.todayDate
            repository.updateSettings { it.copy(dismissedBannerDate = today) }
        }
    }

    // --- Deed Actions ---
    fun saveDeed(id: String?, type: String, title: String) {
        viewModelScope.launch {
            try {
                val today = uiState.value.todayDate
                repository.saveDeed(id = id, date = today, type = type, title = title)
                showToast(if (id == null) "তালিকায় যুক্ত হয়েছে" else "আপডেট করা হয়েছে")
            } catch (e: Exception) {
                showToast(e.message ?: "শিরোনাম লিখুন")
            }
        }
    }

    fun deleteDeed(id: String) {
        viewModelScope.launch {
            repository.deleteDeed(id)
            showToast("মুছে ফেলা হয়েছে")
        }
    }

    // --- Habit Actions ---
    fun saveHabit(id: String?, title: String, dailyTarget: Int) {
        viewModelScope.launch {
            try {
                repository.saveHabit(id = id, title = title, dailyTarget = dailyTarget)
                showToast("অভ্যাস সংরক্ষিত হয়েছে")
            } catch (e: Exception) {
                showToast(e.message ?: "অভ্যাসের তথ্য যাচাই করুন")
            }
        }
    }

    fun deleteHabit(id: String) {
        viewModelScope.launch {
            repository.deleteHabit(id)
            showToast("অভ্যাস মুছে ফেলা হয়েছে")
        }
    }

    fun adjustHabitCount(habit: HabitEntity, delta: Int) {
        viewModelScope.launch {
            val today = uiState.value.todayDate
            repository.adjustHabitCount(
                habitId = habit.id,
                date = today,
                delta = delta,
                maxTarget = habit.dailyTarget
            )
        }
    }

    // --- Masnun Dua Actions ---
    fun toggleFavoriteDua(duaId: String) {
        viewModelScope.launch {
            val added = repository.toggleFavoriteDua(duaId)
            showToast(if (added) "পছন্দের দোয়ায় সংরক্ষিত হয়েছে" else "পছন্দের তালিকা থেকে সরানো হয়েছে")
        }
    }

    fun addDuaToAmal(dua: MasnunDuaItem, dailyTarget: Int, updateIfExists: Boolean = false) {
        viewModelScope.launch {
            try {
                when (val res = repository.addDuaToAmalList(dua, dailyTarget, updateIfExists)) {
                    is DeenlipiRepository.AddDuaToAmalResult.Added -> {
                        showToast("‘${res.habit.title}’ আমল তালিকায় যুক্ত হয়েছে")
                    }
                    is DeenlipiRepository.AddDuaToAmalResult.UpdatedTarget -> {
                        showToast("‘${res.habit.title}’-এর দৈনিক লক্ষ্য আপডেট হয়েছে")
                    }
                    is DeenlipiRepository.AddDuaToAmalResult.AlreadyLinked -> {
                        showToast("এই দোয়াটি ইতিমধ্যেই আমল তালিকায় যুক্ত আছে")
                    }
                }
            } catch (e: Exception) {
                showToast(e.message ?: "দোয়াটি আমলে যুক্ত করা যায়নি")
            }
        }
    }

    // --- Routine Actions ---
    fun saveRoutine(
        id: String?,
        title: String,
        startTime: String,
        endTime: String,
        daysOfWeek: List<Int>,
        reminderEnabled: Boolean
    ) {
        viewModelScope.launch {
            try {
                repository.saveRoutine(id, title, startTime, endTime, daysOfWeek, reminderEnabled)
                showToast("রুটিন সংরক্ষিত হয়েছে")
            } catch (e: Exception) {
                showToast(e.message ?: "রুটিনের সময় সঠিক নয়")
            }
        }
    }

    fun toggleRoutineToday(routineId: String) {
        viewModelScope.launch {
            repository.toggleRoutineCompletion(routineId, uiState.value.todayDate)
        }
    }

    fun deleteRoutine(id: String) {
        viewModelScope.launch {
            repository.deleteRoutine(id)
            showToast("রুটিন মুছে ফেলা হয়েছে")
        }
    }

    // --- Task Actions ---
    fun saveTask(
        id: String?,
        title: String,
        deadline: String,
        priority: String,
        category: String,
        goalId: String?
    ) {
        viewModelScope.launch {
            try {
                repository.saveTask(id, title, deadline, priority, category, goalId)
                showToast("কাজ সংরক্ষিত হয়েছে")
            } catch (e: Exception) {
                showToast(e.message ?: "কাজের শিরোনাম লিখুন")
            }
        }
    }

    fun toggleTaskDone(task: TaskEntity) {
        viewModelScope.launch {
            repository.toggleTaskDone(task)
        }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch {
            repository.deleteTask(id)
            showToast("কাজ মুছে ফেলা হয়েছে")
        }
    }

    // --- Goal Actions ---
    fun saveGoal(
        id: String?,
        title: String,
        category: String,
        deadline: String,
        manualProgress: Int,
        done: Boolean
    ) {
        viewModelScope.launch {
            try {
                repository.saveGoal(id, title, category, deadline, manualProgress, done)
                showToast("লক্ষ্য সংরক্ষিত হয়েছে")
            } catch (e: Exception) {
                showToast(e.message ?: "লক্ষ্যের শিরোনাম লিখুন")
            }
        }
    }

    fun toggleGoalDone(goal: GoalEntity) {
        viewModelScope.launch {
            repository.toggleGoalDone(goal)
        }
    }

    fun deleteGoal(id: String) {
        viewModelScope.launch {
            repository.deleteGoal(id)
            showToast("লক্ষ্য মুছে ফেলা হয়েছে")
        }
    }

    // --- Tasbih Actions ---
    fun incrementTasbih() {
        viewModelScope.launch {
            repository.updateSettings { it.copy(tasbihCount = it.tasbihCount + 1) }
        }
    }

    fun resetTasbih() {
        viewModelScope.launch {
            repository.updateSettings { it.copy(tasbihCount = 0) }
            showToast("তাসবিহ কাউন্টার শূন্য করা হয়েছে")
        }
    }

    fun updateTasbihConfig(phrase: String, target: Int, vibrate: Boolean) {
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(
                    tasbihPhrase = phrase.ifBlank { "সুবহানাল্লাহ" },
                    tasbihTarget = target.coerceAtLeast(1),
                    tasbihVibration = vibrate
                )
            }
        }
    }

    // --- Sadaqah Savings Actions ---
    fun saveSavingsGoal(id: String?, title: String, targetAmount: Double, deadline: String) {
        viewModelScope.launch {
            try {
                repository.saveSavingsGoal(id, title, targetAmount, deadline)
                showToast("সদকা সঞ্চয় লক্ষ্য সংরক্ষিত হয়েছে")
            } catch (e: Exception) {
                showToast(e.message ?: "সঠিক তথ্য দিন")
            }
        }
    }

    fun addSavingsDeposit(goalId: String, amount: Double, note: String) {
        viewModelScope.launch {
            try {
                repository.addSavingsDeposit(goalId, amount, uiState.value.todayDate, note)
                showToast("সঞ্চয় জমা যুক্ত হয়েছে")
            } catch (e: Exception) {
                showToast(e.message ?: "সঠিক পরিমাণ দিন")
            }
        }
    }

    fun markSavingsGoalDonated(goal: SavingsGoalEntity) {
        viewModelScope.launch {
            repository.markSavingsGoalDonated(goal)
            showToast("আলহামদুলিল্লাহ, দান সম্পন্ন হিসেবে চিহ্নিত হয়েছে")
        }
    }

    fun deleteSavingsGoal(id: String) {
        viewModelScope.launch {
            repository.deleteSavingsGoal(id)
            showToast("সদকা লক্ষ্য মুছে ফেলা হয়েছে")
        }
    }

    // --- Daily Review Actions ---
    fun saveReview(
        id: String?,
        date: String,
        goodDone: String,
        toCorrect: String,
        timeUsedProperly: String,
        importantTasksFinished: String,
        improveTomorrow: String,
        privateNote: String,
        moodLevel: Int = 0,
        gratitudeNote: String = ""
    ) {
        viewModelScope.launch {
            repository.saveReview(
                id = id,
                date = date,
                goodDone = goodDone,
                toCorrect = toCorrect,
                timeUsedProperly = timeUsedProperly,
                importantTasksFinished = importantTasksFinished,
                improveTomorrow = improveTomorrow,
                privateNote = privateNote,
                moodLevel = moodLevel,
                gratitudeNote = gratitudeNote
            )
            showToast("দৈনিক রিভিউ সংরক্ষিত হয়েছে")
        }
    }

    fun convertImprovementToTask(rawTitle: String) {
        val cleanTitle = rawTitle.trim()
        if (cleanTitle.isEmpty()) {
            showToast("প্রথমে আগামীকালের উন্নতির লক্ষ্যটি লিখুন")
            return
        }
        viewModelScope.launch {
            val added = repository.convertImprovementToTask(cleanTitle, uiState.value.todayDate)
            showToast(
                if (added) "আগামীকালের কাজে যোগ করা হয়েছে"
                else "আগামীকালের কাজে এই লক্ষ্যটি ইতোমধ্যে যোগ করা আছে"
            )
        }
    }

    fun convertImprovementToHabit(rawTitle: String) {
        val cleanTitle = rawTitle.trim()
        if (cleanTitle.isEmpty()) {
            showToast("প্রথমে উন্নতির বিষয়টি লিখুন")
            return
        }
        viewModelScope.launch {
            val added = repository.convertImprovementToHabit(cleanTitle)
            showToast(
                if (added) "দৈনিক অভ্যাসে যোগ করা হয়েছে"
                else "এই নামে একটি সক্রিয় অভ্যাস আগে থেকেই আছে"
            )
        }
    }

    fun deleteReview(id: String) {
        viewModelScope.launch {
            repository.deleteReview(id)
            showToast("রিভিউ মুছে ফেলা হয়েছে")
        }
    }

    // --- Settings & Profile Actions ---
    fun updateSettings(
        context: Context? = null,
        transform: (AppSettingsEntity) -> AppSettingsEntity
    ) {
        viewModelScope.launch {
            repository.updateSettings(transform)
            if (context != null) {
                val updated = repository.getSettings()
                ReminderService.syncScheduledReminders(context, updated)
                runCatching {
                    com.iqra.deenlipi.widget.DeenlipiHomeWidgetProvider.refreshAllWidgets(context)
                }
            }
        }
    }

    // --- Backup, Restore, Demo & Reset ---
    fun exportBackupJson(onReady: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val json = BackupRestoreService.exportBackupJson(repository.getDaoForBackup())
                onReady(json)
            } catch (e: Exception) {
                showToast("ব্যাকআপ তৈরি করতে সমস্যা হয়েছে: ${e.localizedMessage}")
            }
        }
    }

    fun previewRestoreJson(rawJson: String) {
        val result = BackupRestoreService.validateAndPreviewBackup(rawJson)
        result.onSuccess { preview ->
            _backupPreview.value = preview
        }.onFailure { err ->
            showToast(err.message ?: "ব্যাকআপ ফাইলটি সঠিক নয়")
        }
    }

    fun cancelRestorePreview() {
        _backupPreview.value = null
    }

    private suspend fun syncStateAfterDataReplacement(context: Context?) {
        autoCompletedUuidGuard = null
        _focusPhaseCueEvent.value = null
        _showOverlayNudge.value = false
        val currentSettings = repository.getSettings()
        if (context != null) {
            val appContext = context.applicationContext
            ReminderService.syncScheduledReminders(appContext, currentSettings)
            val refreshedWellbeing = withContext(Dispatchers.IO) {
                DigitalWellbeingFoundationService.loadDashboardState(appContext, currentSettings)
            }
            _wellbeingState.value = refreshedWellbeing
            DeenlipiAudioController.restoreSavedStateIfIdle(
                lastAudioType = currentSettings.lastAudioType,
                lastAudioTrackId = currentSettings.lastAudioTrackId,
                lastAudioReciterId = currentSettings.lastAudioReciterId,
                lastAudioSurahNumber = currentSettings.lastAudioSurahNumber,
                lastAudioPositionMs = currentSettings.lastAudioPositionMs,
                surahs = withContext(Dispatchers.IO) { QuranService.getSurahsMeta(appContext) }
            )
        } else {
            _wellbeingState.value = DigitalWellbeingFoundationService.emptyDashboardState(
                settings = currentSettings,
                hasPermission = false
            )
        }
    }

    fun confirmRestoreBackup(context: Context? = null) {
        val preview = _backupPreview.value ?: return
        viewModelScope.launch {
            try {
                DeenlipiAudioController.stopPlayback(context, clearBookmark = true)
                if (context != null) {
                    ReminderService.cancelFocusCompletionAlert(context)
                }
                BackupRestoreService.applyRestore(repository.getDaoForBackup(), preview.payload)
                _backupPreview.value = null
                syncStateAfterDataReplacement(context)
                showToast("সফলভাবে ব্যাকআপ রিস্টোর করা হয়েছে!")
            } catch (e: Exception) {
                showToast("রিস্টোর ব্যর্থ হয়েছে: ${e.localizedMessage}")
            }
        }
    }

    fun loadDemoData(context: Context? = null) {
        viewModelScope.launch {
            repository.loadDemoData(context)
            showToast("সব ফিচারে কার্যকরী নমুনা ডেটা লোড হয়েছে — যেকোনো সময় ১ ট্যাপে মুছে ফেলতে পারবেন!")
        }
    }

    fun clearSampleData(context: Context? = null) {
        viewModelScope.launch {
            repository.clearSampleData(context)
            showToast("সব নমুনা ডেটা মুছে ফেলা হয়েছে — আপনার নিজের ডেটা সম্পূর্ণ নিরাপদ আছে!")
        }
    }

    fun resetAllData(context: Context? = null) {
        viewModelScope.launch {
            DeenlipiAudioController.stopPlayback(context, clearBookmark = true)
            if (context != null) {
                ReminderService.cancelFocusCompletionAlert(context)
            }
            repository.resetToFreshStart()
            syncStateAfterDataReplacement(context)
            showToast("সব ডেটা রিসেট করে নতুন যাত্রা শুরু করা হয়েছে")
        }
    }

    fun buildShareCardInput(cardType: ShareCardType): ShareCardInput {
        val s = uiState.value
        val weeklyHabitsCompleted = s.chart7Days.sumOf { it.goodCount }
        val weeklyTasksCompleted = s.chart7Days.sumOf { it.tasksDoneCount }
        return ShareCardInput(
            type = cardType,
            userName = s.settings.userName,
            includeName = s.settings.shareIncludeName,
            currentStreak = s.journeyHeart.currentStreak,
            bestStreak = s.journeyHeart.bestStreak,
            completedDays30 = s.journeyHeart.completedDaysCount,
            dots30 = s.journeyHeart.dots30Days.map { it.isCompleted },
            challengeTitle = s.settings.challengeTitle,
            challengeCompletedDays = s.journeyHeart.completedDaysCount.coerceAtMost(s.settings.challengeDays),
            challengeTotalDays = s.settings.challengeDays,
            weeklyHabitsCompleted = weeklyHabitsCompleted,
            weeklyTasksCompleted = weeklyTasksCompleted,
            dateLabelBn = s.todayReadableBn
        )
    }

    // --- Quran Operations ---
    fun toggleQuranBookmark(
        surahNumber: Int,
        ayahNumber: Int,
        surahNameBn: String,
        note: String = ""
    ) {
        viewModelScope.launch {
            repository.toggleQuranBookmark(surahNumber, ayahNumber, surahNameBn, note)
        }
    }

    fun updateQuranBookmarkNote(
        surahNumber: Int,
        ayahNumber: Int,
        note: String
    ) {
        viewModelScope.launch {
            repository.updateQuranBookmarkNote(surahNumber, ayahNumber, note)
            showToast("নোট সংরক্ষিত হয়েছে")
        }
    }

    fun deleteQuranBookmark(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            repository.deleteQuranBookmark(surahNumber, ayahNumber)
            showToast("বুকমার্ক সরানো হয়েছে")
        }
    }

    fun recordQuranRead(
        surahNumber: Int,
        ayahNumber: Int,
        surahNameBn: String,
        surahNameAr: String
    ) {
        viewModelScope.launch {
            repository.recordQuranRead(surahNumber, ayahNumber, surahNameBn, surahNameAr)
        }
    }

    fun updateQuranGoal(
        dailyTargetAyahs: Int,
        khatamTargetDays: Int,
        khatamStartDate: String
    ) {
        viewModelScope.launch {
            repository.updateQuranGoal(dailyTargetAyahs, khatamTargetDays, khatamStartDate)
            showToast("কুরআন পড়ার লক্ষ্য আপডেট করা হয়েছে")
        }
    }

    fun updateQuranDisplaySettings(
        arabicFontSize: Float,
        bengaliFontSize: Float,
        showTranslation: Boolean
    ) {
        viewModelScope.launch {
            repository.updateQuranDisplaySettings(arabicFontSize, bengaliFontSize, showTranslation)
        }
    }

    fun updateQuranArabicFontStyle(styleId: String) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(quranArabicFontStyle = styleId) }
        }
    }

    fun toggleTasbihCompletionSound(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(tasbihCompletionSoundEnabled = enabled) }
        }
    }

    fun persistLastAudioPlayback(
        typeId: String,
        trackId: String,
        reciterId: String,
        surahNumber: Int,
        positionMs: Long
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateSettings {
                it.copy(
                    lastAudioType = typeId,
                    lastAudioTrackId = trackId,
                    lastAudioReciterId = reciterId,
                    lastAudioSurahNumber = surahNumber.coerceIn(1, 114),
                    lastAudioPositionMs = positionMs.coerceAtLeast(0L)
                )
            }
        }
    }

    // --- Focus & Deep Work Actions ---
    fun consumeFocusPhaseCueEvent(eventId: Long) {
        if (_focusPhaseCueEvent.value?.eventId == eventId) {
            _focusPhaseCueEvent.value = null
        }
    }

    fun startFocusSession(
        context: Context? = null,
        category: FocusCategory,
        plannedMinutes: Int,
        topicTitle: String,
        relatedSurahNumber: Int? = null,
        relatedAyahNumber: Int? = null,
        relatedTaskId: String? = null,
        pomodoroCycleCount: Int = 0,
        onStarted: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val nowWall = System.currentTimeMillis()
            val nowMono = FocusTimerEngine.currentMonotonicMs(nowWall)
            val result = repository.startFocusSession(
                category = category,
                plannedMinutes = plannedMinutes,
                topicTitle = topicTitle,
                relatedSurahNumber = relatedSurahNumber,
                relatedAyahNumber = relatedAyahNumber,
                relatedTaskId = relatedTaskId,
                pomodoroCycleCount = pomodoroCycleCount,
                nowWallMs = nowWall,
                nowMonoMs = nowMono
            )
            result.onSuccess { session ->
                autoCompletedUuidGuard = null
                if (context != null) {
                    val settings = uiState.value.settings
                    val endMs = FocusTimerEngine.targetEndWallMs(session, nowWall, nowMono)
                    if (endMs != null) {
                        ReminderService.scheduleFocusCompletionAlert(
                            context = context,
                            targetEndWallMs = endMs,
                            sessionUuid = session.sessionUuid,
                            categoryTitleBn = category.titleBn,
                            settings = settings,
                            sessionPhase = session.sessionPhase
                        )
                    }
                }
                onStarted()
            }.onFailure { err ->
                showToast(err.message ?: "ফোকাস সেশন শুরু করা যায়নি")
            }
        }
    }

    fun pauseFocusSession(context: Context? = null) {
        viewModelScope.launch {
            val nowWall = System.currentTimeMillis()
            repository.pauseActiveFocusSession(nowWall, FocusTimerEngine.currentMonotonicMs(nowWall))
            if (context != null) {
                ReminderService.cancelFocusCompletionAlert(context)
            }
        }
    }

    fun resumeFocusSession(context: Context? = null) {
        viewModelScope.launch {
            val nowWall = System.currentTimeMillis()
            val nowMono = FocusTimerEngine.currentMonotonicMs(nowWall)
            val resumed = repository.resumeActiveFocusSession(nowWall, nowMono)
            if (context != null && resumed != null && resumed.status == ActiveFocusStatus.RUNNING) {
                val endMs = FocusTimerEngine.targetEndWallMs(resumed, nowWall, nowMono)
                if (endMs != null) {
                    ReminderService.scheduleFocusCompletionAlert(
                        context = context,
                        targetEndWallMs = endMs,
                        sessionUuid = resumed.sessionUuid,
                        categoryTitleBn = FocusCategory.fromId(resumed.category).titleBn,
                        settings = uiState.value.settings,
                        sessionPhase = resumed.sessionPhase
                    )
                }
            }
        }
    }

    fun finishFocusSessionEarly(context: Context? = null) {
        viewModelScope.launch {
            val nowWall = System.currentTimeMillis()
            val nowMono = FocusTimerEngine.currentMonotonicMs(nowWall)
            uiState.value.activeFocusSession?.let { autoCompletedUuidGuard = it.sessionUuid }
            repository.moveActiveFocusToCompletion(nowWall, nowMono)
            if (context != null) {
                ReminderService.cancelFocusCompletionAlert(context)
            }
        }
    }

    fun finalizeFocusSession(
        context: Context? = null,
        status: String,
        reflectionNote: String = "",
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val nowWall = System.currentTimeMillis()
            val nowMono = FocusTimerEngine.currentMonotonicMs(nowWall)
            if (context != null) {
                ReminderService.cancelFocusCompletionAlert(context)
            }
            val result = repository.finalizeActiveFocusSession(
                status = status,
                reflectionNote = reflectionNote,
                nowWallMs = nowWall,
                nowMonoMs = nowMono
            )
            result.onSuccess { saved ->
                autoCompletedUuidGuard = null
                if (saved.status == FocusSessionStatus.COMPLETED) {
                    showToast("আলহামদুলিল্লাহ, ফোকাস সেশন সংরক্ষিত হয়েছে")
                } else {
                    showToast("সেশন বাতিল করা হয়েছে — যখন সুবিধা হয় আবার শুরু করুন")
                }
                onDone()
            }.onFailure { err ->
                showToast(err.message ?: "সেশন সংরক্ষণ করা যায়নি")
            }
        }
    }

    fun saveFocusAndStartBreak(
        context: Context? = null,
        reflectionNote: String = ""
    ) {
        viewModelScope.launch {
            val active = uiState.value.activeFocusSession ?: return@launch
            val settings = uiState.value.settings
            val nowWall = System.currentTimeMillis()
            val nowMono = FocusTimerEngine.currentMonotonicMs(nowWall)
            if (context != null) {
                ReminderService.cancelFocusCompletionAlert(context)
            }
            val finalized = repository.finalizeActiveFocusSession(
                status = FocusSessionStatus.COMPLETED,
                reflectionNote = reflectionNote,
                nowWallMs = nowWall,
                nowMonoMs = nowMono
            )
            finalized.onSuccess {
                val nextCycleCount = active.pomodoroCycleCount + 1
                val breakPhase = FocusSessionPhase.nextBreakPhase(
                    completedCycles = nextCycleCount,
                    sessionsBeforeLongBreak = settings.pomodoroSessionsBeforeLongBreak
                )
                val breakMinutes = if (breakPhase == FocusSessionPhase.LONG_BREAK) {
                    settings.pomodoroLongBreakMinutes
                } else {
                    settings.pomodoroShortBreakMinutes
                }
                val started = repository.startPomodoroBreakSession(
                    phase = breakPhase,
                    breakMinutes = breakMinutes,
                    completedCycleCount = nextCycleCount,
                    baseCategory = FocusCategory.fromId(active.category),
                    nowWallMs = nowWall,
                    nowMonoMs = nowMono
                )
                autoCompletedUuidGuard = null
                started.onSuccess { breakSession ->
                    if (context != null) {
                        val endMs = FocusTimerEngine.targetEndWallMs(breakSession, nowWall, nowMono)
                        if (endMs != null) {
                            ReminderService.scheduleFocusCompletionAlert(
                                context = context,
                                targetEndWallMs = endMs,
                                sessionUuid = breakSession.sessionUuid,
                                categoryTitleBn = breakSession.topicTitle,
                                settings = settings,
                                sessionPhase = breakSession.sessionPhase
                            )
                        }
                    }
                    showToast("ফোকাস সংরক্ষিত — এখন শান্তির বিরতি শুরু হয়েছে")
                }
            }.onFailure { err ->
                showToast(err.message ?: "বিরতি শুরু করা যায়নি")
            }
        }
    }

    fun extendActiveBreak(context: Context? = null, addMinutes: Int = 5) {
        viewModelScope.launch {
            val nowWall = System.currentTimeMillis()
            val nowMono = FocusTimerEngine.currentMonotonicMs(nowWall)
            val updated = repository.extendActiveBreak(addMinutes, nowWall, nowMono)
            if (updated != null && context != null) {
                val endMs = FocusTimerEngine.targetEndWallMs(updated, nowWall, nowMono)
                if (endMs != null) {
                    ReminderService.scheduleFocusCompletionAlert(
                        context = context,
                        targetEndWallMs = endMs,
                        sessionUuid = updated.sessionUuid,
                        categoryTitleBn = updated.topicTitle,
                        settings = uiState.value.settings,
                        sessionPhase = updated.sessionPhase
                    )
                }
            }
            if (updated != null) {
                autoCompletedUuidGuard = null
                showToast("বিরতি আরও ${BengaliFormat.number(addMinutes)} মিনিট বাড়ানো হয়েছে")
            }
        }
    }

    fun finishOrSkipBreak(
        context: Context? = null,
        startNextFocus: Boolean = false,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val active = uiState.value.activeFocusSession
            val settings = uiState.value.settings
            if (context != null) {
                ReminderService.cancelFocusCompletionAlert(context)
            }
            repository.completeOrSkipActiveBreak()
            autoCompletedUuidGuard = null
            if (startNextFocus && active != null) {
                val focusMinutes = settings.pomodoroFocusMinutes.coerceIn(5, 180)
                val cat = FocusCategory.fromId(active.category)
                val nowWall = System.currentTimeMillis()
                val nowMono = FocusTimerEngine.currentMonotonicMs(nowWall)
                val started = repository.startFocusSession(
                    category = cat,
                    plannedMinutes = focusMinutes,
                    topicTitle = cat.titleBn,
                    pomodoroCycleCount = active.pomodoroCycleCount,
                    nowWallMs = nowWall,
                    nowMonoMs = nowMono
                )
                started.onSuccess { session ->
                    if (context != null) {
                        val endMs = FocusTimerEngine.targetEndWallMs(session, nowWall, nowMono)
                        if (endMs != null) {
                            ReminderService.scheduleFocusCompletionAlert(
                                context = context,
                                targetEndWallMs = endMs,
                                sessionUuid = session.sessionUuid,
                                categoryTitleBn = cat.titleBn,
                                settings = settings,
                                sessionPhase = session.sessionPhase
                            )
                        }
                    }
                    showToast("পরবর্তী ফোকাস সেশন শুরু হয়েছে")
                }
            } else {
                onDone()
            }
        }
    }

    fun updatePomodoroSettings(
        enabled: Boolean,
        focusMinutes: Int,
        shortBreakMinutes: Int,
        longBreakMinutes: Int,
        sessionsBeforeLongBreak: Int,
        autoStartBreak: Boolean,
        soundEnabled: Boolean,
        vibrationEnabled: Boolean,
        breakReminderEnabled: Boolean
    ) {
        val validFocus = FocusTimerEngine.validateDurationMinutes(focusMinutes)
        if (validFocus.isFailure) {
            showToast(validFocus.exceptionOrNull()?.message ?: "সঠিক ফোকাস সময় দিন")
            return
        }
        val validShort = FocusTimerEngine.validateBreakMinutes(shortBreakMinutes, isLongBreak = false)
        if (validShort.isFailure) {
            showToast(validShort.exceptionOrNull()?.message ?: "সঠিক সংক্ষিপ্ত বিরতির সময় দিন")
            return
        }
        val validLong = FocusTimerEngine.validateBreakMinutes(longBreakMinutes, isLongBreak = true)
        if (validLong.isFailure) {
            showToast(validLong.exceptionOrNull()?.message ?: "সঠিক দীর্ঘ বিরতির সময় দিন")
            return
        }
        val safeCycles = sessionsBeforeLongBreak.coerceIn(2, 8)
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(
                    pomodoroEnabled = enabled,
                    pomodoroFocusMinutes = validFocus.getOrThrow(),
                    pomodoroShortBreakMinutes = validShort.getOrThrow(),
                    pomodoroLongBreakMinutes = validLong.getOrThrow(),
                    pomodoroSessionsBeforeLongBreak = safeCycles,
                    pomodoroAutoStartBreak = autoStartBreak,
                    pomodoroSoundEnabled = soundEnabled,
                    pomodoroVibrationEnabled = vibrationEnabled,
                    pomodoroBreakReminderEnabled = breakReminderEnabled
                )
            }
            showToast("পোমোডোরো ও ফোকাস সেটিংস সংরক্ষিত হয়েছে")
        }
    }

    fun deleteFocusSession(sessionId: String) {
        viewModelScope.launch {
            repository.deleteFocusSession(sessionId)
            showToast("সেশনের রেকর্ড মুছে ফেলা হয়েছে")
        }
    }

    fun updateFocusGoalMinutes(goalMinutes: Int) {
        val safeGoal = goalMinutes.coerceIn(10, 480)
        viewModelScope.launch {
            repository.updateSettings { it.copy(focusDailyGoalMinutes = safeGoal) }
            showToast("দৈনিক ফোকাস লক্ষ্য হালনাগাদ হয়েছে")
        }
    }

    // --- Digital Wellbeing Actions (Local Only, Opt-In) ---
    fun refreshDigitalWellbeing(context: Context) {
        viewModelScope.launch {
            val appContext = context.applicationContext
            val settings = repository.getSettings()
            val state = withContext(Dispatchers.IO) {
                DigitalWellbeingFoundationService.loadDashboardState(appContext, settings)
            }
            _wellbeingState.value = state
            val todayKey = FocusAnalyticsService.localDateKey(System.currentTimeMillis())
            if (state.hasUsagePermission && state.isFeatureEnabled && state.isDailyLimitReached) {
                val notified = ReminderService.sendWellbeingLimitNotification(
                    context = appContext,
                    settings = settings,
                    dailyLimitMinutes = state.dailyLimitMinutes,
                    todayDateKey = todayKey
                )
                if (notified) {
                    repository.markWellbeingLimitNotifiedToday(todayKey)
                }
            }
        }
    }

    fun setWellbeingEnabled(context: Context, enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(wellbeingEnabled = enabled) }
            refreshDigitalWellbeing(context)
            showToast(
                if (enabled) "ডিজিটাল সুস্থতা সক্রিয় হয়েছে"
                else "ডিজিটাল সুস্থতা ডেটা পড়া বন্ধ করা হয়েছে"
            )
        }
    }

    fun updateWellbeingDailyLimit(context: Context, limitMinutes: Int) {
        val valid = DigitalWellbeingAnalytics.validateDailyLimitMinutes(limitMinutes)
        if (valid.isFailure) {
            showToast(valid.exceptionOrNull()?.message ?: "সঠিক দৈনিক সীমা নির্বাচন করুন")
            return
        }
        val safeMinutes = valid.getOrThrow()
        viewModelScope.launch {
            repository.updateSettings { it.copy(wellbeingDailyLimitMinutes = safeMinutes) }
            refreshDigitalWellbeing(context)
            showToast("দৈনিক স্ক্রিন-টাইম সীমা হালনাগাদ হয়েছে")
        }
    }

    fun setWellbeingLimitReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(wellbeingLimitReminderEnabled = enabled) }
        }
    }

    fun dismissWellbeingBannerToday() {
        viewModelScope.launch {
            val todayKey = FocusAnalyticsService.localDateKey(System.currentTimeMillis())
            repository.dismissWellbeingBannerToday(todayKey)
        }
    }

    fun resetWellbeingPreferences(context: Context) {
        viewModelScope.launch {
            repository.resetWellbeingPreferences()
            val appContext = context.applicationContext
            _wellbeingState.value = DigitalWellbeingFoundationService.emptyDashboardState(
                settings = AppSettingsEntity(wellbeingEnabled = false),
                hasPermission = DigitalWellbeingFoundationService.hasUsageStatsAccess(appContext)
            )
            showToast("ডিজিটাল সুস্থতার পছন্দসমূহ রিসেট করা হয়েছে")
        }
    }

    // --- Islamic Knowledge Academy (Sprint 3.10) ---
    fun completeAcademyLesson(
        lessonId: String,
        unitId: String,
        scorePercent: Int,
        xpEarned: Int,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            repository.recordAcademyLessonCompletion(
                lessonId = lessonId,
                unitId = unitId,
                scorePercent = scorePercent,
                xpEarned = xpEarned
            )
            val bnXp = BengaliFormat.number(xpEarned)
            showToast("মাশাআল্লাহ! আপনি $bnXp নূর পয়েন্ট অর্জন করেছেন")
            onSuccess?.invoke()
        }
    }

    // --- Barakah Financial Ledger, Qarz-e-Hasana & Purification ---
    fun addBarakahTransaction(
        type: String,
        title: String,
        categoryTag: String,
        iconEmoji: String,
        amount: Double,
        isUnnecessary: Boolean = false,
        dateKey: String = BengaliFormat.todayDateKey()
    ) {
        viewModelScope.launch {
            runCatching {
                repository.addBarakahTransaction(
                    type = type,
                    title = title,
                    categoryTag = categoryTag,
                    iconEmoji = iconEmoji,
                    amount = amount,
                    isUnnecessary = isUnnecessary,
                    dateKey = dateKey
                )
            }.onSuccess {
                showToast("হিসাব সংরক্ষণ হয়েছে")
            }.onFailure { err ->
                showToast(err.message ?: "সঠিক তথ্য দিয়ে চেষ্টা করুন")
            }
        }
    }

    fun deleteBarakahTransaction(id: String) {
        viewModelScope.launch {
            repository.deleteBarakahTransaction(id)
            showToast("হিসাব মুছে ফেলা হয়েছে")
        }
    }

    fun addQarzHasana(
        personName: String,
        direction: String,
        totalAmount: Double,
        dueDateText: String = "",
        note: String = ""
    ) {
        viewModelScope.launch {
            runCatching {
                repository.addQarzHasana(
                    personName = personName,
                    direction = direction,
                    totalAmount = totalAmount,
                    dueDateText = dueDateText,
                    note = note
                )
            }.onSuccess {
                showToast("করযে হাসানা সংরক্ষিত হয়েছে")
            }.onFailure { err ->
                showToast(err.message ?: "সঠিক তথ্য দিয়ে চেষ্টা করুন")
            }
        }
    }

    fun recordQarzRepayment(id: String, payAmount: Double) {
        viewModelScope.launch {
            runCatching {
                repository.recordQarzRepayment(id, payAmount)
            }.onSuccess { updated ->
                if (updated != null) {
                    showToast(
                        if (updated.settled) "আলহামদুলিল্লাহ! পরিশোধ সম্পূর্ণ হয়েছে"
                        else "পরিশোধ হিসাব আপডেট হয়েছে"
                    )
                }
            }.onFailure { err ->
                showToast(err.message ?: "সঠিক টাকার পরিমাণ লিখুন")
            }
        }
    }

    fun deleteQarzHasana(id: String) {
        viewModelScope.launch {
            repository.deleteQarzHasana(id)
            showToast("করযে হাসানা তালিকা থেকে মুছে ফেলা হয়েছে")
        }
    }

    fun addInterestPurification(sourceTitle: String, amount: Double) {
        viewModelScope.launch {
            runCatching {
                repository.addInterestPurification(sourceTitle, amount)
            }.onSuccess {
                showToast("শোধন তালিকাভুক্ত হয়েছে")
            }.onFailure { err ->
                showToast(err.message ?: "সঠিক পরিমাণ লিখুন")
            }
        }
    }

    fun clearAllPendingInterestPurifications() {
        viewModelScope.launch {
            repository.clearAllPendingInterestPurifications()
            showToast("আলহামদুলিল্লাহ! শোধন সম্পন্ন হিসেবে চিহ্নিত হয়েছে")
        }
    }

    fun deleteInterestPurification(id: String) {
        viewModelScope.launch {
            repository.deleteInterestPurification(id)
        }
    }

    // =========================================================================
    // Dawah Outreach CRM & Rijalul Fajr Youth Hub Actions
    // =========================================================================

    fun saveDawahCampaign(
        title: String,
        campaignType: String,
        mosqueOrArea: String,
        targetDays: Int,
        dailyDawahTarget: Int,
        rewardSummary: String,
        sponsorNote: String,
        carryOverFromCampaignId: String? = null
    ) {
        viewModelScope.launch {
            runCatching {
                repository.saveDawahCampaign(
                    title = title,
                    campaignType = campaignType,
                    mosqueOrArea = mosqueOrArea,
                    targetDays = targetDays,
                    dailyDawahTarget = dailyDawahTarget,
                    rewardSummary = rewardSummary,
                    sponsorNote = sponsorNote,
                    carryOverFromCampaignId = carryOverFromCampaignId
                )
            }.onSuccess {
                showToast("নতুন ক্যাম্পেইন চালু হয়েছে!")
            }.onFailure { err ->
                showToast(err.message ?: "ক্যাম্পেইনের তথ্য দিন")
            }
        }
    }

    fun toggleDawahCampaignActive(campaign: DawahCampaignEntity) {
        viewModelScope.launch {
            repository.toggleCampaignActive(campaign)
        }
    }

    fun deleteDawahCampaign(id: String) {
        viewModelScope.launch {
            repository.deleteDawahCampaign(id)
            showToast("ক্যাম্পেইন মুছে ফেলা হয়েছে")
        }
    }

    fun registerRijalulFajrChild(
        campaignId: String,
        childName: String,
        ageYears: Int,
        guardianNameAndArea: String,
        guardianPhone: String,
        fajrBuddyName: String,
        goalDays: Int,
        photoPath: String = "",
        markTodayPresent: Boolean = true,
        priorCompletedDays: Int = 0,
        dawahTargetCount: Int = 5
    ) {
        viewModelScope.launch {
            runCatching {
                repository.registerRijalulFajrChild(
                    campaignId = campaignId,
                    childName = childName,
                    ageYears = ageYears,
                    guardianNameAndArea = guardianNameAndArea,
                    guardianPhone = guardianPhone,
                    fajrBuddyName = fajrBuddyName,
                    goalDays = goalDays,
                    photoPath = photoPath,
                    markTodayPresent = markTodayPresent,
                    priorCompletedDays = priorCompletedDays,
                    dawahTargetCount = dawahTargetCount
                )
            }.onSuccess { child ->
                showToast("${child.childName}-কে রিজালুল ফজরে যুক্ত করা হয়েছে!")
            }.onFailure { err ->
                showToast(err.message ?: "নাম লিখুন")
            }
        }
    }

    fun updateRijalulFajrChild(
        childId: String,
        childName: String,
        ageYears: Int,
        guardianNameAndArea: String,
        guardianPhone: String,
        fajrBuddyName: String,
        goalDays: Int,
        photoPath: String,
        dawahTargetCount: Int? = null
    ) {
        viewModelScope.launch {
            runCatching {
                repository.updateRijalulFajrChild(
                    childId = childId,
                    childName = childName,
                    ageYears = ageYears,
                    guardianNameAndArea = guardianNameAndArea,
                    guardianPhone = guardianPhone,
                    fajrBuddyName = fajrBuddyName,
                    goalDays = goalDays,
                    photoPath = photoPath,
                    dawahTargetCount = dawahTargetCount
                )
            }.onSuccess { updated ->
                if (updated != null) {
                    showToast("${updated.childName}-এর তথ্য হালনাগাদ হয়েছে")
                }
            }.onFailure { err ->
                showToast(err.message ?: "তথ্য হালনাগাদ করা যায়নি")
            }
        }
    }

    fun setRijalulFajrAttendance(
        childId: String,
        campaignId: String,
        dateKey: String,
        status: String?,
        morningSnackGiven: Boolean = false
    ) {
        viewModelScope.launch {
            repository.setRijalulFajrAttendance(
                childId = childId,
                campaignId = campaignId,
                dateKey = dateKey,
                status = status,
                morningSnackGiven = morningSnackGiven
            )
            if (status == com.iqra.deenlipi.services.DawahRijalulFajrService.ATTENDANCE_EXCUSED) {
                showToast("ওযর/অসুস্থতা চিহ্নিত — স্ট্রিক সুরক্ষিত থাকবে")
            }
        }
    }

    fun markAllChildrenPresentToday(campaignId: String, dateKey: String) {
        viewModelScope.launch {
            val count = repository.markAllChildrenPresentToday(campaignId, dateKey)
            showToast(
                if (count > 0) "${BengaliFormat.number(count)} জনকে আজকের ফজরে হাজির দেওয়া হয়েছে!"
                else "সবাই ইতোমধ্যেই আজ হাজির আছে"
            )
        }
    }

    fun deleteRijalulFajrChild(childId: String) {
        viewModelScope.launch {
            repository.deleteRijalulFajrChild(childId)
            showToast("শিশুর তথ্য তালিকা থেকে সরানো হয়েছে")
        }
    }

    fun saveDawahContact(
        campaignId: String,
        personName: String,
        relationOrArea: String,
        dawahTopic: String,
        stage: String,
        followUpDateKey: String,
        note: String,
        guardianName: String = "",
        phoneNumber: String = "",
        inviteTargetCount: Int = 1,
        inviterChildId: String = ""
    ) {
        viewModelScope.launch {
            runCatching {
                repository.saveDawahContact(
                    campaignId = campaignId,
                    personName = personName,
                    relationOrArea = relationOrArea,
                    dawahTopic = dawahTopic,
                    stage = stage,
                    followUpDateKey = followUpDateKey,
                    note = note,
                    guardianName = guardianName,
                    phoneNumber = phoneNumber,
                    inviteTargetCount = inviteTargetCount,
                    inviterChildId = inviterChildId
                )
            }.onSuccess {
                showToast("দাওয়াহ হিসাব সংরক্ষিত হয়েছে (+১)!")
            }.onFailure { err ->
                showToast(err.message ?: "ব্যক্তির পরিচয় লিখুন")
            }
        }
    }

    fun updateDawahContact(
        contactId: String,
        personName: String,
        guardianName: String,
        phoneNumber: String,
        relationOrArea: String,
        dawahTopic: String,
        stage: String,
        inviteTargetCount: Int,
        followUpDateKey: String,
        note: String,
        inviterChildId: String? = null
    ) {
        viewModelScope.launch {
            runCatching {
                repository.updateDawahContact(
                    contactId = contactId,
                    personName = personName,
                    guardianName = guardianName,
                    phoneNumber = phoneNumber,
                    relationOrArea = relationOrArea,
                    dawahTopic = dawahTopic,
                    stage = stage,
                    inviteTargetCount = inviteTargetCount,
                    followUpDateKey = followUpDateKey,
                    note = note,
                    inviterChildId = inviterChildId
                )
            }.onSuccess { updated ->
                if (updated != null) {
                    showToast("${updated.personName}-এর দাওয়াহ তথ্য আপডেট হয়েছে")
                }
            }.onFailure { err ->
                showToast(err.message ?: "দাওয়াহ তথ্য আপডেট করা যায়নি")
            }
        }
    }

    fun advanceDawahContactStage(contactId: String) {
        viewModelScope.launch {
            val updated = repository.advanceDawahContactStage(contactId)
            if (updated != null) {
                showToast("${updated.personName} → ${com.iqra.deenlipi.services.DawahRijalulFajrService.stageLabelBn(updated.stage)}")
            }
        }
    }

    fun markDawahFollowUpDone(contactId: String, nextFollowUpDateKey: String) {
        viewModelScope.launch {
            repository.markDawahFollowUpDone(contactId, nextFollowUpDateKey)
            showToast("ফলো-আপ আপডেট সম্পন্ন!")
        }
    }

    fun deleteDawahContact(contactId: String) {
        viewModelScope.launch {
            repository.deleteDawahContact(contactId)
            showToast("দাওয়াহ রেকর্ড মুছে ফেলা হয়েছে")
        }
    }

    fun toggleDawahChecklist(campaignId: String, dateKey: String, itemId: String, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleDawahChecklist(campaignId, dateKey, itemId, completed)
        }
    }

    fun loadSampleDawahStarterData(campaignId: String) {
        viewModelScope.launch {
            repository.loadSampleDawahStarterData(campaignId)
            showToast("বাংলাদেশি রিজালুল ফজর ও দাওয়াহ নমুনা তালিকা লোড হয়েছে!")
        }
    }

    companion object {
        fun provideFactory(repository: DeenlipiRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DeenlipiViewModel(repository) as T
                }
            }
    }
}

private data class CoreDataPart1(
    val settings: AppSettingsEntity,
    val isInitialized: Boolean,
    val deeds: List<DeedEntity>,
    val habits: List<HabitEntity>,
    val habitLogs: List<HabitLogEntity>,
    val goals: List<GoalEntity>
)

private data class CoreDataPart2(
    val tasks: List<TaskEntity>,
    val routines: List<RoutineEntity>,
    val routineLogs: List<RoutineLogEntity>,
    val reviews: List<ReviewEntity>,
    val savingsGoals: List<SavingsGoalEntity>,
    val savingsDeposits: List<SavingsDepositEntity>,
    val prayerRecords: List<PrayerRecordEntity>,
    val sunnahRecords: List<SunnahRecordEntity>,
    val afterPrayerAmalLogs: List<AfterPrayerAmalLogEntity>,
    val dhikrs: List<DhikrEntity>,
    val tasbihSessions: List<TasbihSessionEntity>,
    val morningEveningAdhkarLogs: List<MorningEveningAdhkarLogEntity>,
    val quranHistory: List<QuranHistoryEntity>
)

private data class DatabaseDerivedMetrics(
    val p1: CoreDataPart1,
    val p2: CoreDataPart2,
    val focusSessions: List<FocusSessionEntity>,
    val activeFocusSession: ActiveFocusSessionEntity?,
    val quranDailyProgress: List<QuranDailyAyahProgressEntity>,
    val focusSummary: FocusDashboardSummary,
    val focusCalculationDate: String,
    val calculationDate: String,
    val todayReadableBn: String,
    val balanceScale: BalanceScaleStatus,
    val journeyHeart: JourneyHeartStatus,
    val goalsWithProgress: List<GoalWithComputedProgress>,
    val chart7Days: List<DayChartMetric>,
    val topPendingItem: PendingNudgeItem?,
    val gamificationSummary: GamificationSummary
)
