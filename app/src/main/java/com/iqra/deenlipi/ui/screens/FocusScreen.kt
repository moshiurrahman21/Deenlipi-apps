package com.iqra.deenlipi.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.FocusSessionEntity
import com.iqra.deenlipi.data.QuranLastReadEntity
import com.iqra.deenlipi.services.ActiveFocusStatus
import com.iqra.deenlipi.services.DigitalWellbeingAnalytics
import com.iqra.deenlipi.services.DigitalWellbeingDashboardState
import com.iqra.deenlipi.services.DigitalWellbeingFoundationService
import com.iqra.deenlipi.services.FocusAnalyticsService
import com.iqra.deenlipi.services.FocusCategory
import com.iqra.deenlipi.services.FocusPeriodReport
import com.iqra.deenlipi.services.FocusSessionPhase
import com.iqra.deenlipi.services.FocusSessionStatus
import com.iqra.deenlipi.services.FocusTimerEngine
import com.iqra.deenlipi.services.QuranDailyProgressSummary
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.ReminderService
import com.iqra.deenlipi.services.SurahMeta
import com.iqra.deenlipi.services.WellbeingPeriodReport
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.components.DeenlipiEmptyState
import com.iqra.deenlipi.ui.theme.DarkPrimaryGreen
import com.iqra.deenlipi.ui.theme.DarkSoftGold
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.ui.theme.SoftGoldDark

private enum class FocusAnalyticsTab(val labelBn: String, val tagSuffix: String) {
    HISTORY("ইতিহাস", "HISTORY"),
    REPORTS("রিপোর্ট", "REPORTS"),
    WELLBEING("সুস্থতা", "WELLBEING")
}

@Composable
fun FocusScreen(
    state: DeenlipiUiState,
    quranLastRead: QuranLastReadEntity?,
    onStartFocusSession: (
        category: FocusCategory,
        plannedMinutes: Int,
        topicTitle: String,
        relatedSurahNumber: Int?,
        relatedAyahNumber: Int?,
        relatedTaskId: String?
    ) -> Unit,
    onOpenActiveSession: () -> Unit,
    onDeleteSession: (String) -> Unit,
    onUpdateGoalMinutes: (Int) -> Unit,
    onUpdateSettings: ((AppSettingsEntity) -> AppSettingsEntity) -> Unit,
    onShowToast: (String) -> Unit,
    wellbeingState: DigitalWellbeingDashboardState = DigitalWellbeingFoundationService.emptyDashboardState(),
    quranDailySummary: QuranDailyProgressSummary? = null,
    onRefreshWellbeing: () -> Unit = {},
    onSetWellbeingEnabled: (Boolean) -> Unit = {},
    onUpdateWellbeingDailyLimit: (Int) -> Unit = {},
    onSetWellbeingLimitReminderEnabled: (Boolean) -> Unit = {},
    onDismissWellbeingBannerToday: () -> Unit = {},
    onResetWellbeingPreferences: () -> Unit = {},
    onUpdatePomodoroSettings: (
        enabled: Boolean,
        focusMins: Int,
        shortBreakMins: Int,
        longBreakMins: Int,
        cyclesBeforeLong: Int,
        autoStartBreak: Boolean,
        sound: Boolean,
        vibration: Boolean,
        breakReminder: Boolean
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> }
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDark = state.settings.darkThemeEnabled
    val emeraldAccent = if (isDark) DarkPrimaryGreen else PrimaryGreen
    val goldAccent = if (isDark) DarkSoftGold else SoftGoldDark

    var showAnalyticsDialog by remember { mutableStateOf(false) }
    var activeAnalyticsTab by remember { mutableStateOf(FocusAnalyticsTab.HISTORY) }
    var selectedCategory by remember { mutableStateOf(FocusCategory.STUDY) }
    var selectedDurationMinutes by remember(state.settings.pomodoroEnabled, state.settings.pomodoroFocusMinutes) {
        mutableIntStateOf(
            if (state.settings.pomodoroEnabled) state.settings.pomodoroFocusMinutes.coerceIn(5, 180) else 25
        )
    }
    var startDialogCategory by remember { mutableStateOf<FocusCategory?>(null) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showPomodoroDialog by remember { mutableStateOf(false) }
    var selectedSessionDetail by remember { mutableStateOf<FocusSessionEntity?>(null) }
    var pendingDeleteSession by remember { mutableStateOf<FocusSessionEntity?>(null) }

    LaunchedEffect(showAnalyticsDialog, activeAnalyticsTab) {
        if (showAnalyticsDialog && activeAnalyticsTab == FocusAnalyticsTab.WELLBEING) {
            onRefreshWellbeing()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onRefreshWellbeing()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val surahs = remember { runCatching { QuranService.getSurahsMeta(context) }.getOrDefault(emptyList()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("focus_screen")
    ) {
        // Minimalist quiet Focus header (history/reports/wellbeing tucked cleanly in modal)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "গভীর মনোযোগ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "আজ ${BengaliFormat.number(state.focusSummary.todayFocusMinutes)} মি. · লক্ষ্য ${BengaliFormat.number(state.settings.focusDailyGoalMinutes)} মি.",
                        style = MaterialTheme.typography.labelSmall,
                        color = emeraldAccent,
                        modifier = Modifier
                            .clickable { showGoalDialog = true }
                            .padding(top = 2.dp)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showPomodoroDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "পোমোডোরো সেটিংস",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { showAnalyticsDialog = true },
                        modifier = Modifier.testTag("focus_history_reports_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = "ইতিহাস ও রিপোর্ট",
                            tint = emeraldAccent
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

        // Active / Paused / Awaiting Completion Banner
        val activeSnap = state.focusTimerSnapshot
        if (activeSnap != null) {
            val activeCat = FocusCategory.fromId(activeSnap.activeSession.category)
            val isBreak = FocusSessionPhase.isBreak(activeSnap.activeSession.sessionPhase)
            val isAwaiting = activeSnap.activeSession.status == ActiveFocusStatus.AWAITING_COMPLETION || activeSnap.hasReachedTarget
            val statusLabel = when {
                isBreak && isAwaiting -> "বিরতি সম্পন্ন — পরবর্তী ফোকাস শুরু করুন"
                isBreak && activeSnap.activeSession.status == ActiveFocusStatus.PAUSED -> "বিরতি থামানো · ${FocusTimerEngine.formatClockBn(activeSnap.remainingSeconds)} বাকি"
                isBreak -> "শান্তির বিরতি · ${FocusTimerEngine.formatClockBn(activeSnap.remainingSeconds)} বাকি"
                isAwaiting -> "সেশন সমাপ্ত — সংরক্ষণ করুন"
                activeSnap.activeSession.status == ActiveFocusStatus.PAUSED -> "বিরতিতে · ${FocusTimerEngine.formatClockBn(activeSnap.remainingSeconds)} বাকি"
                else -> "চলমান · ${FocusTimerEngine.formatClockBn(activeSnap.remainingSeconds)} বাকি"
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clickable { onOpenActiveSession() }
                    .testTag("focus_active_banner"),
                colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF103025) else DeepEmerald),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = SoftGold.copy(alpha = 0.2f),
                        shape = CircleShape,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (activeSnap.activeSession.status == ActiveFocusStatus.PAUSED) Icons.Default.Pause else Icons.Default.Timer,
                                contentDescription = null,
                                tint = SoftGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${activeCat.titleBn} · ${activeSnap.activeSession.topicTitle}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = SoftGold,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Button(
                        onClick = onOpenActiveSession,
                        colors = ButtonDefaults.buttonColors(containerColor = SoftGold, contentColor = DeepEmerald),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(if (isAwaiting) "সংরক্ষণ" else "খুলুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        FocusMinimalistCanvas(
            selectedCategory = selectedCategory,
            onSelectCategory = { selectedCategory = it },
            selectedDurationMinutes = selectedDurationMinutes,
            onSelectDurationMinutes = { selectedDurationMinutes = it },
            pomodoroEnabled = state.settings.pomodoroEnabled,
            hasActiveSession = state.activeFocusSession != null,
            emeraldAccent = emeraldAccent,
            goldAccent = goldAccent,
            isDark = isDark,
            onInstantStart = {
                if (state.activeFocusSession != null) {
                    onOpenActiveSession()
                } else {
                    onStartFocusSession(
                        selectedCategory,
                        selectedDurationMinutes,
                        "${selectedCategory.titleBn} · ${BengaliFormat.number(selectedDurationMinutes)} মি.",
                        null,
                        null,
                        null
                    )
                }
            },
            onCustomStartClick = {
                if (state.activeFocusSession != null) {
                    onOpenActiveSession()
                } else {
                    startDialogCategory = selectedCategory
                }
            }
        )
    }

    if (showAnalyticsDialog) {
        FocusAnalyticsModalDialog(
            activeTab = activeAnalyticsTab,
            onSelectTab = { activeAnalyticsTab = it },
            state = state,
            wellbeingState = wellbeingState,
            emeraldAccent = emeraldAccent,
            goldAccent = goldAccent,
            isDark = isDark,
            onDismiss = { showAnalyticsDialog = false },
            onSessionClick = {
                showAnalyticsDialog = false
                selectedSessionDetail = it
            },
            onRefreshWellbeing = onRefreshWellbeing,
            onSetWellbeingEnabled = onSetWellbeingEnabled,
            onUpdateWellbeingDailyLimit = onUpdateWellbeingDailyLimit,
            onSetWellbeingLimitReminderEnabled = onSetWellbeingLimitReminderEnabled,
            onDismissWellbeingBannerToday = onDismissWellbeingBannerToday,
            onResetWellbeingPreferences = onResetWellbeingPreferences,
            onShowToast = onShowToast
        )
    }

    if (showPomodoroDialog) {
        PomodoroConfigDialog(
            settings = state.settings,
            emeraldAccent = emeraldAccent,
            onDismiss = { showPomodoroDialog = false },
            onSave = { en, fMin, sMin, lMin, cycles, autoBrk, snd, vib, brkRem ->
                onUpdatePomodoroSettings(en, fMin, sMin, lMin, cycles, autoBrk, snd, vib, brkRem)
                showPomodoroDialog = false
            }
        )
    }

    // Start Focus Dialog (Category + Mode Configuration + Presets + Custom Duration + Notif Opt-in)
    if (startDialogCategory != null) {
        StartFocusSessionDialog(
            initialCategory = startDialogCategory!!,
            settings = state.settings,
            surahs = surahs,
            lastRead = quranLastRead,
            activeTasks = state.tasks.filter { !it.done },
            emeraldAccent = emeraldAccent,
            onDismiss = { startDialogCategory = null },
            onUpdateSettings = onUpdateSettings,
            onShowToast = onShowToast,
            onStart = { category, mins, topic, surahNo, ayahNo, taskId ->
                startDialogCategory = null
                onStartFocusSession(category, mins, topic, surahNo, ayahNo, taskId)
            }
        )
    }

    // Edit Focus Goal & Completion Notification Dialog
    if (showGoalDialog) {
        FocusGoalAndSettingsDialog(
            settings = state.settings,
            emeraldAccent = emeraldAccent,
            onDismiss = { showGoalDialog = false },
            onSave = { goalMins, notifEnabled ->
                onUpdateGoalMinutes(goalMins)
                onUpdateSettings { it.copy(focusCompletionNotifEnabled = notifEnabled) }
                showGoalDialog = false
            },
            onShowToast = onShowToast
        )
    }

    // Session Detail Dialog
    if (selectedSessionDetail != null) {
        val detail = selectedSessionDetail!!
        val cat = FocusCategory.fromId(detail.category)
        val isCompleted = detail.status == FocusSessionStatus.COMPLETED
        AlertDialog(
            onDismissRequest = { selectedSessionDetail = null },
            title = {
                Text(
                    text = "${cat.titleBn} · বিস্তারিত",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = detail.topicTitle.ifBlank { cat.titleBn },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "তারিখ ও সময়: ${FocusAnalyticsService.formatLocalReadableDateBn(detail.dateKey)}, ${FocusAnalyticsService.formatLocalTimeBn(detail.endedAtMillis)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "পরিকল্পিত সময়: ${BengaliFormat.number(detail.plannedDurationMinutes)} মি.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "প্রকৃত মনোযোগ: ${FocusTimerEngine.formatDurationFromSecondsBn(detail.actualDurationSeconds)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = emeraldAccent
                    )
                    Text(
                        text = "অবস্থা: ${if (isCompleted) "সম্পন্ন" else "বাতিল (পরিসংখ্যানে গণনা হয়নি)"}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (detail.reflectionNote.isNotBlank()) {
                        HorizontalDivider()
                        Text(
                            text = "প্রতিফলন নোট:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = detail.reflectionNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedSessionDetail = null }) {
                    Text("বন্ধ করুন", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingDeleteSession = detail
                        selectedSessionDetail = null
                    }
                ) {
                    Text("মুছে ফেলুন", color = MaterialTheme.colorScheme.error)
                }
            }
        )
    }

    // Confirm Delete Session Dialog
    if (pendingDeleteSession != null) {
        val target = pendingDeleteSession!!
        AlertDialog(
            onDismissRequest = { pendingDeleteSession = null },
            title = { Text("সেশন রেকর্ড মুছে ফেলবেন?") },
            text = {
                Text("এই রেকর্ডটি মুছে দিলে আপনার ফোকাস পরিসংখ্যান ও জীবনের বাগানের হিসাব স্বয়ংক্রিয়ভাবে হালনাগাদ হবে।")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSession(target.id)
                        pendingDeleteSession = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("হ্যাঁ, মুছে ফেলুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteSession = null }) {
                    Text("থাক")
                }
            }
        )
    }
}

@Composable
private fun FocusHomeDashboardContent(
    state: DeenlipiUiState,
    emeraldAccent: Color,
    goldAccent: Color,
    isDark: Boolean,
    onQuickStartClick: () -> Unit,
    onCategoryShortcutClick: (FocusCategory) -> Unit,
    onEditGoalClick: () -> Unit,
    onOpenPomodoroSettings: () -> Unit = {},
    quranDailySummary: QuranDailyProgressSummary? = null,
    onViewReportsClick: () -> Unit,
    onViewHistoryClick: () -> Unit,
    onSessionClick: (FocusSessionEntity) -> Unit
) {
    val summary = state.focusSummary
    val goalMins = state.settings.focusDailyGoalMinutes.coerceAtLeast(10)
    val todayMins = summary.todayFocusMinutes
    val progress = (summary.todayFocusSeconds.toFloat() / (goalMins * 60f)).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("focus_dashboard_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Hero Focus Summary + Quick Start Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("focus_hero_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.45f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ফোকাস মোড",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "আজ ${FocusTimerEngine.formatDurationFromSecondsBn(summary.todayFocusSeconds)} · ${BengaliFormat.number(summary.todayCompletedCount)} সেশন",
                                style = MaterialTheme.typography.labelMedium,
                                color = emeraldAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(
                                onClick = onOpenPomodoroSettings,
                                color = goldAccent.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.45f)),
                                modifier = Modifier.testTag("focus_pomodoro_settings_button")
                            ) {
                                Text(
                                    text = if (state.settings.pomodoroEnabled) {
                                        "${BengaliFormat.number(state.settings.pomodoroFocusMinutes)}/${BengaliFormat.number(state.settings.pomodoroShortBreakMinutes)} মি."
                                    } else {
                                        "পোমোডোরো"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = goldAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            IconButton(
                                onClick = onEditGoalClick,
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("focus_goal_edit_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "ফোকাস লক্ষ্য ও সেটিংস",
                                    tint = emeraldAccent
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Minimalist Central Interactive Focus Circle Theme
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                onClick = onQuickStartClick,
                                shape = CircleShape,
                                color = emeraldAccent.copy(alpha = 0.1f),
                                border = BorderStroke(2.5.dp, if (state.activeFocusSession != null) goldAccent else emeraldAccent),
                                modifier = Modifier.size(116.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = if (state.activeFocusSession != null) Icons.Default.Timer else Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            tint = if (state.activeFocusSession != null) goldAccent else emeraldAccent,
                                            modifier = Modifier.size(34.dp)
                                        )
                                        Text(
                                            text = if (state.activeFocusSession != null) "চলমান" else "${BengaliFormat.number(state.settings.pomodoroFocusMinutes.coerceAtLeast(15))} মি.",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = onQuickStartClick,
                                colors = ButtonDefaults.buttonColors(containerColor = emeraldAccent),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 46.dp)
                                    .testTag("focus_quick_start_button")
                            ) {
                                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (state.activeFocusSession != null) "চলমান সেশনে ফিরে যান" else "ফোকাস শুরু করুন",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "দৈনিক লক্ষ্য: ${BengaliFormat.number(goalMins)} মি.",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${BengaliFormat.number(todayMins)} / ${BengaliFormat.number(goalMins)} মি.",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = emeraldAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = emeraldAccent,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    if (quranDailySummary != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "আজকের কুরআন পাঠ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${BengaliFormat.number(quranDailySummary.completedAyahs)} / ${BengaliFormat.number(quranDailySummary.targetAyahs)} আয়াত",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = goldAccent
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Focus Category Shortcuts
        item {
            Text(
                text = "ফোকাস মোড নির্বাচন করুন",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(FocusCategory.entries) { category ->
                    FocusCategoryShortcutCard(
                        category = category,
                        emeraldAccent = emeraldAccent,
                        goldAccent = goldAccent,
                        onClick = { onCategoryShortcutClick(category) }
                    )
                }
            }
        }

        // 3. Weekly Focus Overview
        item {
            val weekly = summary.weeklyReport
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onViewReportsClick() }
                    .testTag("focus_weekly_overview_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "সাপ্তাহিক ফোকাস সংক্ষেপ",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "রিপোর্ট →",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = emeraldAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (weekly.completedCount > 0) {
                            "গত ৭ দিনে মোট ${FocusTimerEngine.formatDurationFromSecondsBn(weekly.totalSeconds)} · ${BengaliFormat.number(weekly.completedCount)} টি সম্পন্ন সেশন"
                        } else {
                            "গত ৭ দিনে এখনো কোনো সম্পন্ন সেশন নেই"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (weekly.dailyPoints.any { it.totalSeconds > 0 }) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FocusWeeklyMiniBarRow(
                            report = weekly,
                            barColor = emeraldAccent,
                            trackColor = if (isDark) Color(0xFF233B30) else Color(0xFFE7EFE9)
                        )
                    }
                }
            }
        }

        // 4. Recent Focus Sessions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "সাম্প্রতিক সেশন",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (summary.recentSessions.isNotEmpty()) {
                    TextButton(onClick = onViewHistoryClick) {
                        Text("সব দেখুন", color = emeraldAccent, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        if (summary.recentSessions.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("focus_empty_state")
                ) {
                    DeenlipiEmptyState(
                        icon = Icons.Default.SelfImprovement,
                        title = "শান্ত ও গভীর মনোযোগে কাজ শুরু করুন",
                        subtitle = "কুরআন তিলাওয়াত, পড়াশোনা বা গুরুত্বপূর্ণ কাজের জন্য উপরের বাটনে ট্যাপ করে প্রথম সেশন শুরু করুন।",
                        ctaLabel = "প্রথম সেশন শুরু করুন",
                        onCtaClick = onQuickStartClick
                    )
                }
            }
        } else {
            items(summary.recentSessions.take(5), key = { it.id }) { session ->
                FocusSessionHistoryCard(
                    session = session,
                    emeraldAccent = emeraldAccent,
                    onClick = { onSessionClick(session) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FocusMinimalistCanvas(
    selectedCategory: FocusCategory,
    onSelectCategory: (FocusCategory) -> Unit,
    selectedDurationMinutes: Int,
    onSelectDurationMinutes: (Int) -> Unit,
    pomodoroEnabled: Boolean,
    hasActiveSession: Boolean,
    emeraldAccent: Color,
    goldAccent: Color,
    isDark: Boolean,
    onInstantStart: () -> Unit,
    onCustomStartClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("focus_dashboard_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(FocusCategory.entries) { category ->
                    val isSelected = selectedCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectCategory(category) },
                        leadingIcon = {
                            Icon(
                                imageVector = categoryIcon(category),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = category.shortTitleBn,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        modifier = Modifier.testTag("focus_mode_pill_${category.name}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = emeraldAccent,
                            selectedLeadingIconColor = emeraldAccent
                        )
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = emeraldAccent.copy(alpha = if (isDark) 0.32f else 0.18f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("focus_hero_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = emeraldAccent.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(99.dp)
                    ) {
                        Text(
                            text = if (pomodoroEnabled) {
                                "${selectedCategory.titleBn} · পোমোডোরো"
                            } else {
                                "${selectedCategory.titleBn} · গভীর মনোযোগ"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = emeraldAccent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }

                    // Serene focal timer ring
                    Box(
                        modifier = Modifier.size(116.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val outerTrackColor = emeraldAccent.copy(alpha = if (isDark) 0.2f else 0.12f)
                        val activeRingColor = emeraldAccent
                        val innerRingColor = goldAccent.copy(alpha = 0.55f)
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokePx = 7.dp.toPx()
                            drawArc(
                                color = outerTrackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                            val sweepFraction = (selectedDurationMinutes.coerceIn(5, 90) / 60f).coerceIn(0.25f, 1f)
                            drawArc(
                                color = activeRingColor,
                                startAngle = -90f,
                                sweepAngle = 360f * sweepFraction,
                                useCenter = false,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                            drawCircle(
                                color = innerRingColor,
                                radius = size.minDimension / 2f - 12.dp.toPx(),
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = categoryIcon(selectedCategory),
                                contentDescription = null,
                                tint = emeraldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${BengaliFormat.number(selectedDurationMinutes)}:০০",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Light,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "মিনিট",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Quick duration presets
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(FocusTimerEngine.PRESET_DURATIONS_MINUTES) { preset ->
                            val selected = selectedDurationMinutes == preset
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectDurationMinutes(preset) },
                                label = {
                                    Text(
                                        text = "${BengaliFormat.number(preset)} মি.",
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = emeraldAccent,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = onCustomStartClick,
                                label = { Text("কাস্টম") },
                                modifier = Modifier.testTag("focus_inline_custom_chip")
                            )
                        }
                    }

                    Button(
                        onClick = onInstantStart,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = emeraldAccent,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("focus_instant_start_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (hasActiveSession) "চলমান সেশন খুলুন" else "মনোযোগ শুরু করুন",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    TextButton(
                        onClick = onCustomStartClick,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 36.dp)
                            .testTag("focus_quick_start_button")
                    ) {
                        Text(
                            text = "বিষয়, সূরা বা কাস্টম সময় নির্ধারণ করুন",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = emeraldAccent,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusAnalyticsModalDialog(
    activeTab: FocusAnalyticsTab,
    onSelectTab: (FocusAnalyticsTab) -> Unit,
    state: DeenlipiUiState,
    wellbeingState: DigitalWellbeingDashboardState,
    emeraldAccent: Color,
    goldAccent: Color,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onSessionClick: (FocusSessionEntity) -> Unit,
    onRefreshWellbeing: () -> Unit,
    onSetWellbeingEnabled: (Boolean) -> Unit,
    onUpdateWellbeingDailyLimit: (Int) -> Unit,
    onSetWellbeingLimitReminderEnabled: (Boolean) -> Unit,
    onDismissWellbeingBannerToday: () -> Unit,
    onResetWellbeingPreferences: () -> Unit,
    onShowToast: (String) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f)
                .testTag("focus_analytics_modal")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ফোকাস ইতিহাস ও বিশ্লেষণ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("focus_analytics_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "বন্ধ করুন"
                        )
                    }
                }

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(FocusAnalyticsTab.entries) { tab ->
                        val selected = activeTab == tab
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectTab(tab) },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .testTag("focus_subview_${tab.tagSuffix}"),
                            label = {
                                Text(
                                    text = tab.labelBn,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = emeraldAccent
                            )
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (activeTab) {
                        FocusAnalyticsTab.HISTORY -> FocusHistoryContent(
                            sessions = state.focusSessions,
                            todayDateKey = state.focusSummary.todayDateKey,
                            emeraldAccent = emeraldAccent,
                            onSessionClick = onSessionClick
                        )
                        FocusAnalyticsTab.REPORTS -> FocusReportsContent(
                            state = state,
                            emeraldAccent = emeraldAccent,
                            goldAccent = goldAccent,
                            isDark = isDark
                        )
                        FocusAnalyticsTab.WELLBEING -> DigitalWellbeingDashboardContent(
                            state = state,
                            wellbeingState = wellbeingState,
                            emeraldAccent = emeraldAccent,
                            goldAccent = goldAccent,
                            isDark = isDark,
                            onRefreshWellbeing = onRefreshWellbeing,
                            onSetWellbeingEnabled = onSetWellbeingEnabled,
                            onUpdateWellbeingDailyLimit = onUpdateWellbeingDailyLimit,
                            onSetWellbeingLimitReminderEnabled = onSetWellbeingLimitReminderEnabled,
                            onDismissWellbeingBannerToday = onDismissWellbeingBannerToday,
                            onResetWellbeingPreferences = onResetWellbeingPreferences,
                            onShowToast = onShowToast
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusHistoryContent(
    sessions: List<FocusSessionEntity>,
    todayDateKey: String,
    emeraldAccent: Color,
    onSessionClick: (FocusSessionEntity) -> Unit
) {
    var selectedFilter by remember { mutableStateOf<FocusCategory?>(null) }

    val filtered = remember(sessions, selectedFilter) {
        if (selectedFilter == null) sessions
        else sessions.filter { it.category == selectedFilter!!.id }
    }
    val todaySessions = remember(filtered, todayDateKey) {
        filtered.filter { it.dateKey == todayDateKey }
    }
    val previousSessions = remember(filtered, todayDateKey) {
        filtered.filter { it.dateKey != todayDateKey }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("focus_history_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                        label = { Text("সব (${BengaliFormat.number(sessions.size)})") }
                    )
                }
                items(FocusCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedFilter == cat,
                        onClick = { selectedFilter = if (selectedFilter == cat) null else cat },
                        label = { Text(cat.shortTitleBn) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DeenlipiEmptyState(
                        icon = Icons.Default.History,
                        title = "কোনো সেশন পাওয়া যায়নি",
                        subtitle = if (selectedFilter != null) {
                            "${selectedFilter!!.shortTitleBn} বিভাগে কোনো সেশন রেকর্ড নেই।"
                        } else {
                            "আপনার সম্পন্ন ও বাতিলকৃত ফোকাস সেশনের ইতিহাস এখানে সংরক্ষিত থাকবে।"
                        }
                    )
                }
            }
        } else {
            if (todaySessions.isNotEmpty()) {
                item {
                    Text(
                        text = "আজ (${BengaliFormat.number(todaySessions.size)})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = emeraldAccent
                    )
                }
                items(todaySessions, key = { it.id }) { session ->
                    FocusSessionHistoryCard(
                        session = session,
                        emeraldAccent = emeraldAccent,
                        onClick = { onSessionClick(session) }
                    )
                }
            }

            if (previousSessions.isNotEmpty()) {
                item {
                    Text(
                        text = "পূর্ববর্তী সেশনসমূহ (${BengaliFormat.number(previousSessions.size)})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(previousSessions, key = { it.id }) { session ->
                    FocusSessionHistoryCard(
                        session = session,
                        emeraldAccent = emeraldAccent,
                        onClick = { onSessionClick(session) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FocusReportsContent(
    state: DeenlipiUiState,
    emeraldAccent: Color,
    goldAccent: Color,
    isDark: Boolean
) {
    var isMonthly by remember { mutableStateOf(false) }
    val report = if (isMonthly) state.focusSummary.monthlyReport else state.focusSummary.weeklyReport

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("focus_reports_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !isMonthly,
                    onClick = { isMonthly = false },
                    label = { Text("সাপ্তাহিক (৭ দিন)") },
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                )
                FilterChip(
                    selected = isMonthly,
                    onClick = { isMonthly = true },
                    label = { Text("মাসিক (৩০ দিন)") },
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                )
            }
        }

        if (report.completedCount == 0) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DeenlipiEmptyState(
                        icon = Icons.Default.BarChart,
                        title = "রিপোর্টের জন্য এখনো কোনো সম্পন্ন সেশন নেই",
                        subtitle = "বাতিলকৃত সেশন সম্পন্ন-পরিসংখ্যানে গণনা করা হয় না। একটি ফোকাস সেশন সম্পন্ন করলে এখানে প্রকৃত বিশ্লেষণ দেখা যাবে।"
                    )
                }
            }
        } else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FocusStatBox(
                            label = "মোট ফোকাস",
                            value = FocusTimerEngine.formatDurationFromSecondsBn(report.totalSeconds),
                            accentColor = emeraldAccent,
                            modifier = Modifier.weight(1f)
                        )
                        FocusStatBox(
                            label = "সম্পন্ন সেশন",
                            value = "${BengaliFormat.number(report.completedCount)} টি",
                            accentColor = goldAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FocusStatBox(
                            label = "গড় সময় / সেশন",
                            value = "${BengaliFormat.number(report.averageSessionMinutes)} মি.",
                            accentColor = emeraldAccent,
                            modifier = Modifier.weight(1f)
                        )
                        FocusStatBox(
                            label = "সর্বোচ্চ মনোযোগ",
                            value = report.mostProductiveCategory?.shortTitleBn ?: "—",
                            accentColor = goldAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Daily Trend Chart
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isMonthly) "৩০ দিনের দৈনিক প্রবণতা" else "৭ দিনের দৈনিক প্রবণতা",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FocusWeeklyMiniBarRow(
                            report = report,
                            barColor = emeraldAccent,
                            trackColor = if (isDark) Color(0xFF233B30) else Color(0xFFE7EFE9),
                            showLabels = !isMonthly
                        )
                    }
                }
            }

            // Category Breakdown
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "ক্যাটাগরি অনুযায়ী সময় ব্যয়",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        report.categoryBreakdown.forEach { item ->
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${item.category.shortTitleBn} (${BengaliFormat.number(item.completedCount)} সেশন)",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = FocusTimerEngine.formatDurationFromSecondsBn(item.totalSeconds),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = emeraldAccent
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { item.shareFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = emeraldAccent,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "নোট: সকল পরিসংখ্যান কেবল আপনার লোকাল ডিভাইসে সংরক্ষিত সম্পন্ন সেশন থেকে হিসাব করা হয়েছে। বাতিলকৃত সেশন এখানে অন্তর্ভুক্ত নয়।",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DigitalWellbeingFoundationContent(
    state: DeenlipiUiState,
    emeraldAccent: Color,
    goldAccent: Color
) {
    val context = LocalContext.current
    val foundation = remember { DigitalWellbeingFoundationService.inspectFoundationStatus(context) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("focus_wellbeing_foundation"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = emeraldAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ডিজিটাল সুস্থতা ও গোপনীয়তা (ভিত্তি)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = foundation.privacyGuaranteeBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "অনুমতি অবস্থা",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = emeraldAccent
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = foundation.statusLabelBn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Text(
                        text = foundation.foundationScopeNoteBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "স্ক্রিন-আসক্তি কমানোর বাস্তব অভ্যাস",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "আজ আপনার সচেতন গভীর মনোযোগের সময়: ${FocusTimerEngine.formatDurationFromSecondsBn(state.focusSummary.todayFocusSeconds)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = emeraldAccent
                    )
                    Text(
                        text = "• গভীর মনোযোগের সময় ফোনের সিস্টেম Do Not Disturb (DND) চালু রাখুন।\n• কুরআন ও পড়াশোনার সময় অন্য সামাজিক অ্যাপের নোটিফিকেশন দূরে রাখুন।\n• দ্বীনলিপি কোনো অযাচিত Accessibility বা ব্যাকগ্রাউন্ড স্পাই অনুমতি ব্যবহার করে না।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(DigitalWellbeingFoundationService.createSoundOrDndSettingsIntent())
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("ফোনের সাউন্ড ও নীরব সেটিংস খুলুন", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusStatBox(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FocusCategoryShortcutCard(
    category: FocusCategory,
    emeraldAccent: Color,
    goldAccent: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(126.dp)
            .clickable { onClick() }
            .testTag("focus_category_${category.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = categoryIcon(category),
                        contentDescription = category.titleBn,
                        tint = if (category == FocusCategory.QURAN) goldAccent else emeraldAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = category.shortTitleBn,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "শুরু করুন →",
                style = MaterialTheme.typography.labelSmall,
                color = emeraldAccent,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun FocusSessionHistoryCard(
    session: FocusSessionEntity,
    emeraldAccent: Color,
    onClick: () -> Unit
) {
    val category = FocusCategory.fromId(session.category)
    val isCompleted = session.status == FocusSessionStatus.COMPLETED
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("focus_history_item_${session.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (isCompleted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                shape = CircleShape,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = categoryIcon(category),
                        contentDescription = null,
                        tint = if (isCompleted) emeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.topicTitle.ifBlank { category.titleBn },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${category.shortTitleBn} · ${FocusAnalyticsService.formatLocalReadableDateBn(session.dateKey)}, ${FocusAnalyticsService.formatLocalTimeBn(session.endedAtMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (session.reflectionNote.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = session.reflectionNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = FocusTimerEngine.formatDurationFromSecondsBn(session.actualDurationSeconds),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isCompleted) emeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    color = if (isCompleted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (isCompleted) "সম্পন্ন" else "বাতিল",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCompleted) emeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FocusWeeklyMiniBarRow(
    report: FocusPeriodReport,
    barColor: Color,
    trackColor: Color,
    showLabels: Boolean = true
) {
    val maxSecs = (report.dailyPoints.maxOfOrNull { it.totalSeconds } ?: 0).coerceAtLeast(60)
    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
        ) {
            val count = report.dailyPoints.size.coerceAtLeast(1)
            val gap = 4.dp.toPx()
            val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(3f)
            report.dailyPoints.forEachIndexed { idx, pt ->
                val x = idx * (barWidth + gap)
                // Background track
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                if (pt.totalSeconds > 0) {
                    val ratio = (pt.totalSeconds.toFloat() / maxSecs.toFloat()).coerceIn(0.08f, 1f)
                    val h = size.height * ratio
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, size.height - h),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
        }
        if (showLabels && report.dailyPoints.size <= 7) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                report.dailyPoints.forEach { pt ->
                    Text(
                        text = pt.dayShortBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StartFocusSessionDialog(
    initialCategory: FocusCategory,
    settings: AppSettingsEntity,
    surahs: List<SurahMeta>,
    lastRead: QuranLastReadEntity?,
    activeTasks: List<com.iqra.deenlipi.data.TaskEntity>,
    emeraldAccent: Color,
    onDismiss: () -> Unit,
    onUpdateSettings: ((AppSettingsEntity) -> AppSettingsEntity) -> Unit,
    onShowToast: (String) -> Unit,
    onStart: (
        category: FocusCategory,
        minutes: Int,
        topicTitle: String,
        relatedSurahNumber: Int?,
        relatedAyahNumber: Int?,
        relatedTaskId: String?
    ) -> Unit
) {
    val context = LocalContext.current
    var category by remember { mutableStateOf(initialCategory) }
    var selectedPresetMinutes by remember {
        mutableIntStateOf(
            if (settings.pomodoroEnabled) settings.pomodoroFocusMinutes.coerceIn(5, 180) else 25
        )
    }
    var isCustomDuration by remember { mutableStateOf(false) }
    var customMinutesText by remember { mutableStateOf("40") }
    var topicInput by remember(initialCategory) { mutableStateOf("") }
    var selectedSurahNumber by remember { mutableIntStateOf(lastRead?.surahNumber ?: 1) }
    var selectedAyahNumber by remember { mutableIntStateOf(lastRead?.ayahNumber ?: 1) }
    var selectedTaskId by remember { mutableStateOf<String?>(null) }
    var showSurahPicker by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val hasPerm = ReminderService.hasNotificationPermission(context)
    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUpdateSettings { it.copy(focusCompletionNotifEnabled = true) }
            onShowToast("ফোকাস সমাপ্তি নোটিফিকেশন চালু হয়েছে")
        } else {
            onUpdateSettings { it.copy(focusCompletionNotifEnabled = false) }
        }
    }

    val chosenSurahMeta = remember(surahs, selectedSurahNumber) {
        surahs.find { it.number == selectedSurahNumber }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "নতুন ফোকাস সেশন শুরু করুন",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("ক্যাটাগরি / মোড:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FocusCategory.entries.forEach { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = {
                                category = item
                                errorMessage = null
                                if (item != FocusCategory.WORK) selectedTaskId = null
                            },
                            label = { Text(item.shortTitleBn) }
                        )
                    }
                }

                if (category == FocusCategory.QURAN) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "নির্বাচিত সূরা: ${chosenSurahMeta?.nameBn ?: "আল-ফাতিহা"} (আয়াত ${BengaliFormat.number(selectedAyahNumber)})",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = emeraldAccent
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (lastRead != null) {
                                    OutlinedButton(
                                        onClick = {
                                            selectedSurahNumber = lastRead.surahNumber
                                            selectedAyahNumber = lastRead.ayahNumber
                                        },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("শেষ অবস্থান", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { showSurahPicker = true },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("সূরা পরিবর্তন", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                } else {
                    if (category == FocusCategory.WORK && activeTasks.isNotEmpty()) {
                        Text("চলমান কাজ থেকে বেছে নিন (ঐচ্ছিক):", style = MaterialTheme.typography.labelSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            activeTasks.take(3).forEach { t ->
                                FilterChip(
                                    selected = selectedTaskId == t.id,
                                    onClick = {
                                        selectedTaskId = t.id
                                        topicInput = t.title
                                    },
                                    label = { Text(t.title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                )
                            }
                        }
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            category.suggestedTopicsBn.forEach { sug ->
                                FilterChip(
                                    selected = topicInput == sug,
                                    onClick = { topicInput = sug },
                                    label = { Text(sug, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = topicInput,
                        onValueChange = { topicInput = it },
                        label = {
                            Text(
                                when (category) {
                                    FocusCategory.STUDY -> "পড়ার বিষয় বা অধ্যায়"
                                    FocusCategory.WORK -> "কাজের উদ্দেশ্য"
                                    FocusCategory.PERSONAL_GROWTH -> "আত্মউন্নয়নের বিষয়"
                                    else -> "ফোকাসের বিষয় লিখুন"
                                }
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("focus_topic_input")
                    )
                }

                Text("সময়সীমা:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FocusTimerEngine.PRESET_DURATIONS_MINUTES.forEach { preset ->
                        FilterChip(
                            selected = !isCustomDuration && selectedPresetMinutes == preset,
                            onClick = {
                                isCustomDuration = false
                                selectedPresetMinutes = preset
                                errorMessage = null
                            },
                            label = { Text("${BengaliFormat.number(preset)} মি.") }
                        )
                    }
                    FilterChip(
                        selected = isCustomDuration,
                        onClick = {
                            isCustomDuration = true
                            errorMessage = null
                        },
                        label = { Text("কাস্টম") },
                        modifier = Modifier.testTag("focus_duration_custom_chip")
                    )
                }

                if (isCustomDuration) {
                    OutlinedTextField(
                        value = customMinutesText,
                        onValueChange = {
                            customMinutesText = it
                            errorMessage = null
                        },
                        label = { Text("মিনিট (১ থেকে ১৮০)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("focus_custom_minutes_input")
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "শেষে মৃদু নোটিফিকেশন",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = settings.focusCompletionNotifEnabled,
                        onCheckedChange = { want ->
                            if (want && !hasPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            onUpdateSettings { it.copy(focusCompletionNotifEnabled = want) }
                        }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val requestedMins = if (isCustomDuration) {
                        customMinutesText.trim().toIntOrNull() ?: -1
                    } else {
                        selectedPresetMinutes
                    }
                    val valid = FocusTimerEngine.validateDurationMinutes(requestedMins)
                    if (valid.isFailure) {
                        errorMessage = valid.exceptionOrNull()?.message ?: "সঠিক মিনিট লিখুন"
                        return@Button
                    }
                    val finalTopic = if (category == FocusCategory.QURAN) {
                        chosenSurahMeta?.nameBn ?: "কুরআন তিলাওয়াত"
                    } else {
                        FocusTimerEngine.sanitizeTopicTitle(topicInput, category)
                    }
                    onStart(
                        category,
                        valid.getOrThrow(),
                        finalTopic,
                        if (category == FocusCategory.QURAN) selectedSurahNumber else null,
                        if (category == FocusCategory.QURAN) selectedAyahNumber else null,
                        selectedTaskId
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = emeraldAccent,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("focus_dialog_start_button")
            ) {
                Text("শুরু করুন", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )

    if (showSurahPicker) {
        var surahQuery by remember { mutableStateOf("") }
        val filtered = remember(surahs, surahQuery) {
            if (surahQuery.isBlank()) surahs
            else {
                val q = surahQuery.trim().lowercase()
                surahs.filter {
                    it.number.toString() == q ||
                        it.nameBn.lowercase().contains(q) ||
                        it.nameEn.lowercase().contains(q)
                }
            }
        }
        AlertDialog(
            onDismissRequest = { showSurahPicker = false },
            title = { Text("সূরা নির্বাচন করুন") },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = surahQuery,
                        onValueChange = { surahQuery = it },
                        placeholder = { Text("সূরার নাম বা নম্বর...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.height(240.dp)) {
                        items(filtered, key = { it.number }) { s ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedSurahNumber = s.number
                                        selectedAyahNumber = 1
                                        showSurahPicker = false
                                    }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${BengaliFormat.number(s.number)}. ${s.nameBn}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (s.number == selectedSurahNumber) FontWeight.Bold else FontWeight.Normal,
                                    color = if (s.number == selectedSurahNumber) emeraldAccent else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${BengaliFormat.number(s.totalAyahs)} আয়াত",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSurahPicker = false }) { Text("বন্ধ") }
            }
        )
    }
}

@Composable
private fun FocusGoalAndSettingsDialog(
    settings: AppSettingsEntity,
    emeraldAccent: Color,
    onDismiss: () -> Unit,
    onSave: (goalMinutes: Int, notifEnabled: Boolean) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var goalText by remember { mutableStateOf(settings.focusDailyGoalMinutes.toString()) }
    var notifEnabled by remember { mutableStateOf(settings.focusCompletionNotifEnabled) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val hasPerm = ReminderService.hasNotificationPermission(context)
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifEnabled = granted
        if (!granted) {
            onShowToast("নোটিফিকেশন অনুমতি দেওয়া হয়নি")
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ফোকাস লক্ষ্য ও সেটিংস", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = goalText,
                    onValueChange = {
                        goalText = it
                        errorMsg = null
                    },
                    label = { Text("দৈনিক ফোকাস লক্ষ্য (মিনিট)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("সেশন সমাপ্তির নোটিফিকেশন", style = MaterialTheme.typography.bodyMedium)
                        Text("সময় শেষ হলে মৃদু নোটিফিকেশন দেখাবে", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = notifEnabled && hasPerm,
                        onCheckedChange = { want ->
                            if (want && !hasPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                notifEnabled = want
                            }
                        }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val mins = goalText.trim().toIntOrNull()
                    if (mins == null || mins !in 10..480) {
                        errorMsg = "দৈনিক লক্ষ্য ১০ থেকে ৪৮০ মিনিটের মধ্যে দিন।"
                        return@Button
                    }
                    onSave(mins, notifEnabled)
                },
                colors = ButtonDefaults.buttonColors(containerColor = emeraldAccent)
            ) {
                Text("সংরক্ষণ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

private fun categoryIcon(category: FocusCategory): ImageVector = when (category) {
    FocusCategory.QURAN -> Icons.AutoMirrored.Filled.MenuBook
    FocusCategory.STUDY -> Icons.Default.School
    FocusCategory.WORK -> Icons.Default.WorkOutline
    FocusCategory.PERSONAL_GROWTH -> Icons.Default.Psychology
    FocusCategory.CUSTOM -> Icons.Default.Timer
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DigitalWellbeingDashboardContent(
    state: DeenlipiUiState,
    wellbeingState: DigitalWellbeingDashboardState,
    emeraldAccent: Color,
    goldAccent: Color,
    isDark: Boolean,
    onRefreshWellbeing: () -> Unit,
    onSetWellbeingEnabled: (Boolean) -> Unit,
    onUpdateWellbeingDailyLimit: (Int) -> Unit,
    onSetWellbeingLimitReminderEnabled: (Boolean) -> Unit,
    onDismissWellbeingBannerToday: () -> Unit,
    onResetWellbeingPreferences: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val settings = state.settings
    var selectedPeriodIndex by remember { mutableIntStateOf(0) } // 0 = Today, 1 = 7d, 2 = 30d
    var customLimitInput by remember(settings.wellbeingDailyLimitMinutes) {
        mutableStateOf(settings.wellbeingDailyLimitMinutes.toString())
    }
    var limitErrorText by remember { mutableStateOf<String?>(null) }

    val selectedReport: WellbeingPeriodReport = when (selectedPeriodIndex) {
        1 -> wellbeingState.weeklyReport
        2 -> wellbeingState.monthlyReport
        else -> wellbeingState.todayReport
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("focus_wellbeing_foundation")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("focus_wellbeing_dashboard"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Privacy Control & Opt-in Header Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = emeraldAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "ডিজিটাল সুস্থতা ও স্ক্রিন ব্যবহার",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "সম্পূর্ণ অফলাইন — কোনো তথ্য বাইরে পাঠানো হয় না",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = settings.wellbeingEnabled,
                                onCheckedChange = { want ->
                                    onSetWellbeingEnabled(want)
                                },
                                modifier = Modifier.testTag("wellbeing_opt_in_switch")
                            )
                        }

                        Text(
                            text = "দ্বীনলিপি কখনোই গোপনে সংগ্রহ করে না — আপনি চাইলে যেকোনো সময় এটি বন্ধ রাখতে পারেন এবং সব তথ্য শুধু ফোনের ভেতরেই থাকে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

        // 2. Disabled / Opted-out State
        if (!settings.wellbeingEnabled) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wellbeing_disabled_state")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ডিজিটাল সুস্থতা বর্তমানে বন্ধ রয়েছে",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "উপরের সুইচটি চালু করলে আপনার ফোনের প্রকৃত দৈনিক স্ক্রিন-টাইম, শীর্ষ ব্যবহৃত অ্যাপ ও সাপ্তাহিক প্রবণতা দেখতে পারবেন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else if (!wellbeingState.hasUsagePermission) {
            // 3. Clear Permission Onboarding State
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wellbeing_permission_needed_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Usage Access অনুমতি প্রয়োজন",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "আপনার ডিভাইসের প্রকৃত অ্যাপ-ব্যবহার সময় দেখানোর জন্য অ্যান্ড্রয়েড সিস্টেমের Usage Access অনুমতি প্রয়োজন। দ্বীনলিপি কখনোই কাল্পনিক বা অনুমানভিত্তিক স্ক্রিন-টাইম দেখায় না।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "• দ্বীনলিপি কোনো মেসেজ, পাসওয়ার্ড বা পর্দার লেখা পড়ে না\n• শুধু ফোনের সিস্টেম UsageStats সারসংক্ষেপ লোকালি দেখায়\n• ফিরে এলেই অনুমতি স্বয়ংক্রিয়ভাবে যাচাই হবে",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    DigitalWellbeingFoundationService.openUsageAccessSettings(context)
                                        .onFailure {
                                            onShowToast(it.message ?: "সিস্টেম সেটিংস খোলা যায়নি")
                                        }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = emeraldAccent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("wellbeing_grant_permission_button")
                            ) {
                                Text("অনুমতি দিন", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onRefreshWellbeing,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("পুনঃযাচাই")
                            }
                        }
                    }
                }
            }
        } else {
            // 4. Gentle Dismissible Daily Limit Banner (if exceeded today and not dismissed)
            val todayKey = FocusAnalyticsService.localDateKey(System.currentTimeMillis())
            val bannerDismissedToday = wellbeingState.isLimitBannerDismissedToday ||
                settings.wellbeingBannerDismissedDate == todayKey
            if (wellbeingState.isDailyLimitReached && !bannerDismissedToday) {
                item {
                    Surface(
                        color = if (isDark) Color(0xFF2B2412) else Color(0xFFFFF8E6),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wellbeing_limit_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "আজকের সচেতনতা স্মরণ",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = goldAccent
                            )
                            Text(
                                text = "আজকের আনুমানিক স্ক্রিন ব্যবহার (${DigitalWellbeingAnalytics.formatDurationBn(wellbeingState.todayReport.totalMillis)}) আপনার নির্ধারিত ${BengaliFormat.number(wellbeingState.dailyLimitMinutes)} মিনিটের সীমা ছাড়িয়েছে। চাইলে চোখকে কিছুক্ষণ বিশ্রাম দিতে পারেন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            TextButton(
                                onClick = onDismissWellbeingBannerToday,
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) {
                                Text("আজকের জন্য বন্ধ করুন", color = emeraldAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 5. Period Switcher (Today / 7d / 30d) + Core Metrics Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("আজকের হিসাব", "৭ দিন", "৩০ দিন").forEachIndexed { idx, label ->
                                FilterChip(
                                    selected = selectedPeriodIndex == idx,
                                    onClick = { selectedPeriodIndex = idx },
                                    modifier = Modifier.testTag("wellbeing_period_$idx"),
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = emeraldAccent
                                    )
                                )
                            }
                        }

                        val hasAnyUsage = selectedReport.totalMillis > 0L
                        if (!hasAnyUsage) {
                            Text(
                                text = "এই সময়সীমায় কোনো ফোরগ্রাউন্ড অ্যাপ ব্যবহারের রেকর্ড পাওয়া যায়নি।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.testTag("wellbeing_empty_usage_text")
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FocusStatBox(
                                    label = if (selectedPeriodIndex == 0) "আজকের স্ক্রিন সময়" else "মোট স্ক্রিন সময়",
                                    value = DigitalWellbeingAnalytics.formatDurationBn(selectedReport.totalMillis),
                                    accentColor = emeraldAccent,
                                    modifier = Modifier.weight(1f)
                                )
                                FocusStatBox(
                                    label = "ব্যবহৃত অ্যাপ",
                                    value = "${BengaliFormat.number(selectedReport.distinctAppsCount)} টি",
                                    accentColor = goldAccent,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (selectedPeriodIndex == 0) {
                                val limitProgress = (wellbeingState.todayReport.totalMillis.toFloat() /
                                    (wellbeingState.dailyLimitMinutes.coerceAtLeast(1) * 60_000f)).coerceIn(0f, 1f)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "দৈনিক সীমা: ${BengaliFormat.number(wellbeingState.dailyLimitMinutes)} মি.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${BengaliFormat.number((limitProgress * 100).toInt())}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (wellbeingState.isDailyLimitReached) goldAccent else emeraldAccent
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { limitProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = if (wellbeingState.isDailyLimitReached) goldAccent else emeraldAccent,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            } else {
                                Text(
                                    text = "দৈনিক গড় (রেকর্ডকৃত দিন): ${DigitalWellbeingAnalytics.formatDurationBn(selectedReport.dailyAverageMillis)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = emeraldAccent
                                )
                            }

                            // Honest Period Comparison (only when previous window has real recorded data)
                            val pct = selectedReport.comparisonDeltaPercent
                            Text(
                                text = when {
                                    !selectedReport.hasSufficientComparisonData || pct == null ->
                                        "পূর্ববর্তী সময়ের পর্যাপ্ত ডেটা না থাকায় তুলনা দেখানো হচ্ছে না।"
                                    pct > 0 ->
                                        "পূর্ববর্তী সময়ের তুলনায় ব্যবহার ${BengaliFormat.number(pct)}% বেশি।"
                                    pct < 0 ->
                                        "পূর্ববর্তী সময়ের তুলনায় ব্যবহার ${BengaliFormat.number(-pct)}% কম।"
                                    else ->
                                        "ব্যবহার পূর্ববর্তী সময়ের প্রায় সমান।"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 6. Multi-day Trend Bar View (shown for 7d and 30d when usage exists)
            if (selectedPeriodIndex > 0 && selectedReport.totalMillis > 0L) {
                item {
                    val maxPointMs = (selectedReport.dailyPoints.maxOfOrNull { it.totalMillis } ?: 1L)
                        .coerceAtLeast(1L)
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (selectedPeriodIndex == 1) "৭ দিনের দৈনিক প্রবণতা" else "৩০ দিনের ব্যবহার চিত্র",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val displayPoints = if (selectedPeriodIndex == 2) {
                                selectedReport.dailyPoints.takeLast(14)
                            } else {
                                selectedReport.dailyPoints
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(78.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                displayPoints.forEach { pt ->
                                    val ratio = if (pt.totalMillis > 0L) {
                                        (pt.totalMillis.toFloat() / maxPointMs.toFloat()).coerceIn(0.14f, 1f)
                                    } else {
                                        0.08f
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.75f)
                                                .height((56 * ratio).dp)
                                                .background(
                                                    color = if (pt.totalMillis > 0L) emeraldAccent else MaterialTheme.colorScheme.surfaceVariant,
                                                    shape = RoundedCornerShape(4.dp)
                                                )
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        if (displayPoints.size <= 7) {
                                            Text(
                                                text = pt.dayShortBn,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 7. Top Used Apps Breakdown
            if (selectedReport.topApps.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "সর্বাধিক ব্যবহৃত অ্যাপসমূহ",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            selectedReport.topApps.take(10).forEachIndexed { idx, app ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${BengaliFormat.number(idx + 1)}. ${app.appName}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${DigitalWellbeingAnalytics.formatDurationBn(app.foregroundMillis)} (${BengaliFormat.number((app.shareFraction * 100).toInt())}%)",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (idx == 0) goldAccent else emeraldAccent
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { app.shareFraction.coerceIn(0.02f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = if (idx == 0) goldAccent else emeraldAccent,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 8. Daily Usage Limit Preferences (Soft Guidance ONLY — never claims blocking)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "দৈনিক ব্যবহারের সচেতন সীমা",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(120 to "২ ঘণ্টা", 180 to "৩ ঘণ্টা", 240 to "৪ ঘণ্টা").forEach { (mins, label) ->
                                FilterChip(
                                    selected = settings.wellbeingDailyLimitMinutes == mins,
                                    onClick = {
                                        limitErrorText = null
                                        customLimitInput = mins.toString()
                                        onUpdateWellbeingDailyLimit(mins)
                                    },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = customLimitInput,
                                onValueChange = {
                                    customLimitInput = it
                                    limitErrorText = null
                                },
                                label = { Text("কাস্টম (মিনিট)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val mins = customLimitInput.trim().toIntOrNull() ?: -1
                                    val valid = DigitalWellbeingAnalytics.validateDailyLimitMinutes(mins)
                                    if (valid.isFailure) {
                                        limitErrorText = valid.exceptionOrNull()?.message
                                    } else {
                                        limitErrorText = null
                                        onUpdateWellbeingDailyLimit(valid.getOrThrow())
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = emeraldAccent),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("সেট")
                            }
                        }
                        if (limitErrorText != null) {
                            Text(
                                text = limitErrorText!!,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("সীমা অতিক্রম করলে দৈনিক স্মরণ (দিনে ১ বার)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                Text("নীরব ঘণ্টায় স্মরণ পাঠানো হয় না", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = settings.wellbeingLimitReminderEnabled,
                                onCheckedChange = onSetWellbeingLimitReminderEnabled
                            )
                        }
                    }
                }
            }
        }

        // 9. Honest Limitations, System DND & Reset Preferences
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "তথ্যের সীমাবদ্ধতা ও বাস্তব নিয়ন্ত্রণ",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "• অ্যান্ড্রয়েডের UsageStats API সাধারণত সীমিত দিনের ইতিহাস রাখে ও কিছু ডিভাইসে স্প্লিট-স্ক্রিন বা সিস্টেম অ্যাপ ভিন্নভাবে গণনা হতে পারে।\n• দ্বীনলিপি কোনো অ্যাপ জোরপূর্বক ব্লক করে না — শুধু সচেতনতা ও ফোকাসে সহায়তা করে।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(DigitalWellbeingFoundationService.createSoundOrDndSettingsIntent())
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.defaultMinSize(minHeight = 46.dp)
                        ) {
                            Text("ফোনের DND সেটিংস")
                        }
                        OutlinedButton(
                            onClick = onResetWellbeingPreferences,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 46.dp)
                                .testTag("wellbeing_reset_preferences_button")
                        ) {
                            Text("সুস্থতা পছন্দ রিসেট")
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun PomodoroConfigDialog(
    settings: AppSettingsEntity,
    emeraldAccent: Color,
    onDismiss: () -> Unit,
    onSave: (
        enabled: Boolean,
        focusMins: Int,
        shortBreakMins: Int,
        longBreakMins: Int,
        cyclesBeforeLong: Int,
        autoStartBreak: Boolean,
        sound: Boolean,
        vibration: Boolean,
        breakReminder: Boolean
    ) -> Unit
) {
    var enabled by remember { mutableStateOf(settings.pomodoroEnabled) }
    var focusText by remember { mutableStateOf(settings.pomodoroFocusMinutes.toString()) }
    var shortText by remember { mutableStateOf(settings.pomodoroShortBreakMinutes.toString()) }
    var longText by remember { mutableStateOf(settings.pomodoroLongBreakMinutes.toString()) }
    var cyclesText by remember { mutableStateOf(settings.pomodoroSessionsBeforeLongBreak.toString()) }
    var autoBreak by remember { mutableStateOf(settings.pomodoroAutoStartBreak) }
    var sound by remember { mutableStateOf(settings.pomodoroSoundEnabled) }
    var vibration by remember { mutableStateOf(settings.pomodoroVibrationEnabled) }
    var breakReminder by remember { mutableStateOf(settings.pomodoroBreakReminderEnabled) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("পোমোডোরো ও বিরতি কনফিগারেশন", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("পোমোডোরো চক্র চালু করুন", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = focusText,
                        onValueChange = { focusText = it; errorMsg = null },
                        label = { Text("ফোকাস (মি.)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = shortText,
                        onValueChange = { shortText = it; errorMsg = null },
                        label = { Text("ছোট বিরতি") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = longText,
                        onValueChange = { longText = it; errorMsg = null },
                        label = { Text("দীর্ঘ বিরতি") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = cyclesText,
                        onValueChange = { cyclesText = it; errorMsg = null },
                        label = { Text("চক্র (সেশন)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("স্বয়ংক্রিয় বিরতি শুরু", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Switch(checked = autoBreak, onCheckedChange = { autoBreak = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("সমাপ্তিতে শব্দ সংকেত", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Switch(checked = sound, onCheckedChange = { sound = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("হালকা ভাইব্রেশন", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Switch(checked = vibration, onCheckedChange = { vibration = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("বিরতি সমাপ্তি রিমাইন্ডার", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Switch(checked = breakReminder, onCheckedChange = { breakReminder = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val fMin = focusText.trim().toIntOrNull() ?: -1
                    val sMin = shortText.trim().toIntOrNull() ?: -1
                    val lMin = longText.trim().toIntOrNull() ?: -1
                    val cycles = cyclesText.trim().toIntOrNull() ?: -1
                    val validFocus = FocusTimerEngine.validateDurationMinutes(fMin)
                    val validShort = FocusTimerEngine.validateBreakMinutes(sMin, isLongBreak = false)
                    val validLong = FocusTimerEngine.validateBreakMinutes(lMin, isLongBreak = true)
                    if (validFocus.isFailure) {
                        errorMsg = validFocus.exceptionOrNull()?.message
                        return@Button
                    }
                    if (validShort.isFailure) {
                        errorMsg = validShort.exceptionOrNull()?.message
                        return@Button
                    }
                    if (validLong.isFailure) {
                        errorMsg = validLong.exceptionOrNull()?.message
                        return@Button
                    }
                    if (cycles !in 2..8) {
                        errorMsg = "চক্র সংখ্যা ২ থেকে ৮ সেশনের মধ্যে দিন।"
                        return@Button
                    }
                    onSave(
                        enabled,
                        validFocus.getOrThrow(),
                        validShort.getOrThrow(),
                        validLong.getOrThrow(),
                        cycles,
                        autoBreak,
                        sound,
                        vibration,
                        breakReminder
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = emeraldAccent)
            ) {
                Text("সংরক্ষণ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

