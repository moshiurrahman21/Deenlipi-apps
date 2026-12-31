package com.iqra.deenlipi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.GoalEntity
import com.iqra.deenlipi.data.HabitEntity
import com.iqra.deenlipi.data.QuranLastReadEntity
import com.iqra.deenlipi.data.RoutineEntity
import com.iqra.deenlipi.data.TaskEntity
import com.iqra.deenlipi.services.DigitalWellbeingDashboardState
import com.iqra.deenlipi.services.DigitalWellbeingFoundationService
import com.iqra.deenlipi.services.FocusCategory
import com.iqra.deenlipi.services.GoalWithComputedProgress
import com.iqra.deenlipi.services.QuranDailyProgressSummary
import com.iqra.deenlipi.services.SampleDataFeature
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.components.DeenlipiDatePickerField
import com.iqra.deenlipi.ui.components.DeenlipiTimePickerField
import com.iqra.deenlipi.ui.components.SampleDataFeatureBanner
import com.iqra.deenlipi.ui.theme.CardWhite
import com.iqra.deenlipi.ui.theme.DarkText
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.LightGreen
import com.iqra.deenlipi.ui.theme.MutedText
import com.iqra.deenlipi.ui.theme.OffWhite
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.ui.theme.SupportAmber
import com.iqra.deenlipi.ui.theme.SupportAmberLight

val GOAL_CATEGORIES_BN = listOf(
    "দ্বীন", "ক্যারিয়ার", "শিক্ষা", "আর্থিক", "স্বাস্থ্য", "পরিবার", "ব্যক্তিগত উন্নয়ন"
)

@Composable
fun MyLifeScreen(
    state: DeenlipiUiState,
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    onSaveRoutine: (id: String?, title: String, start: String, end: String, days: List<Int>, reminder: Boolean) -> Unit,
    onToggleRoutineToday: (String) -> Unit,
    onDeleteRoutine: (String) -> Unit,
    onSaveTask: (id: String?, title: String, deadline: String, priority: String, category: String, goalId: String?) -> Unit,
    onToggleTaskDone: (TaskEntity) -> Unit,
    onDeleteTask: (String) -> Unit,
    onSaveGoal: (id: String?, title: String, category: String, deadline: String, manualProgress: Int, done: Boolean) -> Unit,
    onToggleGoalDone: (GoalEntity) -> Unit,
    onDeleteGoal: (String) -> Unit,
    quranLastRead: QuranLastReadEntity? = null,
    onStartFocusSession: (
        category: FocusCategory,
        plannedMinutes: Int,
        topicTitle: String,
        relatedSurahNumber: Int?,
        relatedAyahNumber: Int?,
        relatedTaskId: String?
    ) -> Unit = { _, _, _, _, _, _ -> },
    onOpenActiveFocusSession: () -> Unit = {},
    onDeleteFocusSession: (String) -> Unit = {},
    onUpdateFocusGoalMinutes: (Int) -> Unit = {},
    onUpdateSettings: ((AppSettingsEntity) -> AppSettingsEntity) -> Unit = {},
    onShowToast: (String) -> Unit = {},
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
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onSaveHabit: (id: String?, title: String, dailyTarget: Int) -> Unit = { _, _, _ -> },
    onDeleteHabit: (String) -> Unit = {},
    onAdjustHabitCount: (HabitEntity, Int) -> Unit = { _, _ -> },
    hasSampleData: Boolean = false,
    sampleRecordCount: Int = 0,
    onLoadSampleData: () -> Unit = {},
    onClearSampleData: () -> Unit = {}
) {
    val subTabs = listOf("রুটিন", "কাজ", "লক্ষ্য", "ফোকাস", "অভ্যাস")

    Column(modifier = Modifier.fillMaxSize()) {
        // Modern Capsule Sub-Tab Switcher
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(subTabs) { index, label ->
                val isSelected = selectedSubTab.coerceIn(0, subTabs.size - 1) == index
                Surface(
                    onClick = { onSelectSubTab(index) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("life_subtab_$index")
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (selectedSubTab) {
                0 -> RoutineSubScreen(
                    state = state,
                    onSaveRoutine = onSaveRoutine,
                    onToggleRoutineToday = onToggleRoutineToday,
                    onDeleteRoutine = onDeleteRoutine
                )
                1 -> TasksSubScreen(
                    state = state,
                    onSaveTask = onSaveTask,
                    onToggleTaskDone = onToggleTaskDone,
                    onDeleteTask = onDeleteTask
                )
                2 -> GoalsSubScreen(
                    state = state,
                    onSaveGoal = onSaveGoal,
                    onToggleGoalDone = onToggleGoalDone,
                    onDeleteGoal = onDeleteGoal
                )
                3 -> FocusScreen(
                    state = state,
                    quranLastRead = quranLastRead,
                    onStartFocusSession = onStartFocusSession,
                    onOpenActiveSession = onOpenActiveFocusSession,
                    onDeleteSession = onDeleteFocusSession,
                    onUpdateGoalMinutes = onUpdateFocusGoalMinutes,
                    onUpdateSettings = onUpdateSettings,
                    onShowToast = onShowToast,
                    wellbeingState = wellbeingState,
                    quranDailySummary = quranDailySummary,
                    onRefreshWellbeing = onRefreshWellbeing,
                    onSetWellbeingEnabled = onSetWellbeingEnabled,
                    onUpdateWellbeingDailyLimit = onUpdateWellbeingDailyLimit,
                    onSetWellbeingLimitReminderEnabled = onSetWellbeingLimitReminderEnabled,
                    onDismissWellbeingBannerToday = onDismissWellbeingBannerToday,
                    onResetWellbeingPreferences = onResetWellbeingPreferences,
                    onUpdatePomodoroSettings = onUpdatePomodoroSettings
                )
                else -> HabitTrackerSection(
                    state = state,
                    onSaveHabit = onSaveHabit,
                    onDeleteHabit = onDeleteHabit,
                    onAdjustHabitCount = onAdjustHabitCount
                )
            }
        }

        val isLifeDataEmpty = state.routines.isEmpty() &&
            state.tasks.isEmpty() &&
            state.goalsWithProgress.isEmpty() &&
            state.focusSessions.isEmpty() &&
            state.habits.none { it.id != "default_fajr_habit" }
        if (hasSampleData || isLifeDataEmpty) {
            SampleDataFeatureBanner(
                feature = SampleDataFeature.MY_LIFE,
                hasSampleData = hasSampleData,
                isFeatureEmpty = isLifeDataEmpty,
                sampleRecordCount = sampleRecordCount,
                onLoadSampleData = onLoadSampleData,
                onClearSampleData = onClearSampleData,
                compact = true,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

enum class RoutineTimelineStatus(val labelBn: String) {
    COMPLETED("সম্পন্ন"),
    CURRENT("এখন চলছে"),
    UPCOMING("আসন্ন"),
    MISSED("অসম্পূর্ণ")
}

fun resolveRoutineTimelineStatus(
    routine: RoutineEntity,
    isDoneToday: Boolean,
    currentTime24: String
): RoutineTimelineStatus {
    if (isDoneToday) return RoutineTimelineStatus.COMPLETED
    if (routine.isCurrentlyActive(currentTime24)) return RoutineTimelineStatus.CURRENT
    return if (routine.startTime <= routine.endTime) {
        if (currentTime24 < routine.startTime) RoutineTimelineStatus.UPCOMING else RoutineTimelineStatus.MISSED
    } else {
        if (currentTime24 < routine.startTime && currentTime24 > routine.endTime) {
            RoutineTimelineStatus.UPCOMING
        } else {
            RoutineTimelineStatus.MISSED
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoutineSubScreen(
    state: DeenlipiUiState,
    onSaveRoutine: (id: String?, title: String, start: String, end: String, days: List<Int>, reminder: Boolean) -> Unit,
    onToggleRoutineToday: (String) -> Unit,
    onDeleteRoutine: (String) -> Unit
) {
    var showForm by remember { mutableStateOf(false) }
    var editingRoutine by remember { mutableStateOf<RoutineEntity?>(null) }

    val completedIdsToday = state.routineLogs
        .filter { it.date == state.todayDate && it.completed }
        .map { it.routineId }
        .toSet()

    val sortedRoutines = state.routines.sortedBy { it.startTime }
    val currentRoutineId = sortedRoutines.firstOrNull {
        it.isCurrentlyActive(state.currentTime24)
    }?.id
    val nextRoutineId = sortedRoutines.firstOrNull {
        it.startTime > state.currentTime24
    }?.id

    val completedCount = sortedRoutines.count { it.id in completedIdsToday }
    val totalCount = sortedRoutines.size
    val progressRatio = if (totalCount == 0) 0f else (completedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            Text(
                                text = "দৈনিক রুটিন টাইমলাইন",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "আজ সম্পন্ন: ${BengaliFormat.number(completedCount)} / ${BengaliFormat.number(totalCount)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = {
                                editingRoutine = null
                                showForm = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("add_routine_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("নতুন রুটিন", maxLines = 1, softWrap = false)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progressRatio },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        if (sortedRoutines.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "আপনার নিজস্ব দৈনিক রুটিন তৈরি করুন",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "সকাল, পড়াশোনা, কাজ বা ইবাদতের সময়সূচি যোগ করে দিনটি সুন্দরভাবে সাজান।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            itemsIndexed(sortedRoutines, key = { _, r -> r.id }) { _, routine ->
                val isDone = routine.id in completedIdsToday
                val status = resolveRoutineTimelineStatus(
                    routine = routine,
                    isDoneToday = isDone,
                    currentTime24 = state.currentTime24
                )
                val isCurrent = status == RoutineTimelineStatus.CURRENT
                val isNext = routine.id == nextRoutineId && !isCurrent
                val schemePrimary = MaterialTheme.colorScheme.primary
                val accentColor = when (status) {
                    RoutineTimelineStatus.COMPLETED -> schemePrimary
                    RoutineTimelineStatus.CURRENT -> schemePrimary
                    RoutineTimelineStatus.UPCOMING -> SoftGold
                    RoutineTimelineStatus.MISSED -> SupportAmber
                }

                val dashedModifier = if (isNext) {
                    Modifier.drawBehind {
                        drawRoundRect(
                            color = schemePrimary,
                            style = Stroke(
                                width = 2.5f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                            ),
                            cornerRadius = CornerRadius(18.dp.toPx())
                        )
                    }
                } else Modifier

                Card(
                    onClick = { onToggleRoutineToday(routine.id) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrent) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(
                        width = if (isCurrent) 1.5.dp else 1.dp,
                        color = if (isCurrent) {
                            PrimaryGreen
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .then(dashedModifier)
                        .testTag("routine_timeline_row_${routine.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(42.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(accentColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Checkbox(
                            checked = isDone,
                            onCheckedChange = { onToggleRoutineToday(routine.id) },
                            colors = CheckboxDefaults.colors(checkedColor = PrimaryGreen),
                            modifier = Modifier.testTag("routine_checkbox_${routine.id}")
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = when (status) {
                                        RoutineTimelineStatus.COMPLETED -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                        RoutineTimelineStatus.CURRENT -> MaterialTheme.colorScheme.primary
                                        RoutineTimelineStatus.UPCOMING -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                                        RoutineTimelineStatus.MISSED -> MaterialTheme.colorScheme.tertiaryContainer
                                    }
                                ) {
                                    Text(
                                        text = if (isNext && status == RoutineTimelineStatus.UPCOMING) "পরবর্তী · আসন্ন" else status.labelBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = when (status) {
                                            RoutineTimelineStatus.CURRENT -> MaterialTheme.colorScheme.onPrimary
                                            RoutineTimelineStatus.COMPLETED -> MaterialTheme.colorScheme.primary
                                            RoutineTimelineStatus.UPCOMING -> MaterialTheme.colorScheme.onSurface
                                            RoutineTimelineStatus.MISSED -> MaterialTheme.colorScheme.onTertiaryContainer
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                ) {
                                    Text(
                                        text = "${BengaliFormat.formatTime24ToBn12(routine.startTime)} – ${BengaliFormat.formatTime24ToBn12(routine.endTime)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Text(
                                text = routine.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = if (isDone) TextDecoration.LineThrough else null
                            )

                            val daysList = routine.activeDaysList()
                            val daysLabel = if (daysList.isEmpty() || daysList.size == 7) {
                                "প্রতিদিন"
                            } else {
                                daysList.joinToString(", ") { BengaliFormat.dayOfWeekNameBn(it) }
                            }
                            Text(
                                text = "দিন: $daysLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            IconButton(
                                onClick = {
                                    editingRoutine = routine
                                    showForm = true
                                },
                                modifier = Modifier.testTag("routine_edit_${routine.id}")
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "সম্পাদনা", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(
                                onClick = { onDeleteRoutine(routine.id) },
                                modifier = Modifier.testTag("routine_delete_${routine.id}")
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "মুছে ফেলুন", tint = SupportAmber)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        var title by remember(showForm, editingRoutine?.id) { mutableStateOf(editingRoutine?.title ?: "") }
        var startTime by remember(showForm, editingRoutine?.id) { mutableStateOf(editingRoutine?.startTime ?: "06:00") }
        var endTime by remember(showForm, editingRoutine?.id) { mutableStateOf(editingRoutine?.endTime ?: "07:00") }
        var reminderOn by remember(showForm, editingRoutine?.id) { mutableStateOf(editingRoutine?.reminderEnabled ?: false) }
        val selectedDays = remember(showForm, editingRoutine?.id) {
            mutableStateListOf<Int>().apply {
                if (editingRoutine != null) {
                    addAll(editingRoutine!!.activeDaysList())
                }
            }
        }
        var errorMsg by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showForm = false },
            title = {
                Text(if (editingRoutine == null) "নতুন রুটিন যোগ করুন" else "রুটিন সম্পাদনা")
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; errorMsg = null },
                        label = { Text("রুটিনের শিরোনাম *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("routine_title_input")
                    )

                    // Habit to Daily Routine Integration (Sprint 3.16)
                    if (state.habits.isNotEmpty()) {
                        Text(
                            text = "অভ্যাস থেকে সরাসরি রুটিনে নির্বাচন করুন:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            state.habits.take(6).forEach { habit ->
                                val isSelected = title == habit.title
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        title = habit.title
                                        reminderOn = true
                                        errorMsg = null
                                    },
                                    label = { Text(habit.title, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DeenlipiTimePickerField(
                            label = "শুরুর সময়",
                            selectedTime24 = startTime,
                            onTimeSelected = { startTime = it; errorMsg = null },
                            defaultHour = 6,
                            defaultMinute = 0,
                            fieldTag = "routine_start_time_picker"
                        )
                        DeenlipiTimePickerField(
                            label = "শেষ সময়",
                            selectedTime24 = endTime,
                            onTimeSelected = { endTime = it; errorMsg = null },
                            defaultHour = 7,
                            defaultMinute = 0,
                            fieldTag = "routine_end_time_picker"
                        )
                    }
                    Text("সপ্তাহের দিন:", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..7).forEach { dayIso ->
                            val selected = dayIso in selectedDays
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    if (selected) {
                                        selectedDays.remove(dayIso)
                                    } else {
                                        selectedDays.add(dayIso)
                                    }
                                },
                                label = { Text(BengaliFormat.dayOfWeekNameBn(dayIso)) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("রিমাইন্ডার চালু", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = reminderOn, onCheckedChange = { reminderOn = it })
                    }
                    if (errorMsg != null) {
                        Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val timeRegex = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")
                        when {
                            title.trim().isEmpty() -> errorMsg = "রুটিনের শিরোনাম লিখুন"
                            !timeRegex.matches(startTime.trim()) || !timeRegex.matches(endTime.trim()) ->
                                errorMsg = "সময় ২৪-ঘণ্টা ফরম্যাটে লিখুন (যেমন 06:00 বা 18:30)"
                            endTime.trim() == startTime.trim() ->
                                errorMsg = "শুরু ও শেষ সময় একই হতে পারে না"
                            else -> {
                                onSaveRoutine(
                                    editingRoutine?.id,
                                    title.trim(),
                                    startTime.trim(),
                                    endTime.trim(),
                                    selectedDays.toList(),
                                    reminderOn
                                )
                                showForm = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("সংরক্ষণ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForm = false }) { Text("বাতিল") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TasksSubScreen(
    state: DeenlipiUiState,
    onSaveTask: (id: String?, title: String, deadline: String, priority: String, category: String, goalId: String?) -> Unit,
    onToggleTaskDone: (TaskEntity) -> Unit,
    onDeleteTask: (String) -> Unit
) {
    var selectedFilter by remember { mutableStateOf("ALL") } // ALL, TODAY, UPCOMING, DONE, OVERDUE
    var showForm by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }

    val today = state.todayDate
    val allTasks = state.tasks
    val todayTasks = state.tasks.filter { !it.done && it.deadline == today }
    val upcomingTasks = state.tasks.filter { !it.done && it.deadline > today }
    val doneTasks = state.tasks.filter { it.done }
    val overdueTasks = state.tasks.filter { !it.done && it.deadline < today }

    val displayedTasks = when (selectedFilter) {
        "ALL" -> allTasks
        "TODAY" -> todayTasks
        "UPCOMING" -> upcomingTasks
        "DONE" -> doneTasks
        else -> overdueTasks
    }.sortedWith(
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "আমার কাজের তালিকা",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
                Button(
                    onClick = {
                        editingTask = null
                        showForm = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("add_task_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("নতুন কাজ", maxLines = 1, softWrap = false)
                }
            }
        }

        // Filter Chips with Bengali Counts
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf(
                    Triple("ALL", "সব", allTasks.size),
                    Triple("TODAY", "আজ", todayTasks.size),
                    Triple("UPCOMING", "আসন্ন", upcomingTasks.size),
                    Triple("DONE", "সম্পন্ন", doneTasks.size),
                    Triple("OVERDUE", "মেয়াদোত্তীর্ণ", overdueTasks.size)
                )
                filters.forEach { (key, labelBn, count) ->
                    FilterChip(
                        selected = selectedFilter == key,
                        onClick = { selectedFilter = key },
                        label = {
                            Text("$labelBn (${BengaliFormat.number(count)})")
                        },
                        modifier = Modifier.testTag("task_filter_$key"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        if (displayedTasks.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.TaskAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "এই বিভাগে কোনো কাজ নেই",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "নতুন কাজ যোগ করুন এবং লক্ষ্যের সাথে সংযুক্ত করুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(displayedTasks, key = { it.id }) { task ->
                val linkedGoal = state.goalsWithProgress.find { it.goal.id == task.goalId }?.goal
                Card(
                    onClick = { onToggleTaskDone(task) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (task.done) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("task_card_${task.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = task.done,
                            onCheckedChange = { onToggleTaskDone(task) },
                            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("task_checkbox_${task.id}")
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (task.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                textDecoration = if (task.done) TextDecoration.LineThrough else null
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    color = if (task.priority == "MUST_DO") MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = priorityNameBn(task.priority),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (task.priority == "MUST_DO") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = BengaliFormat.formatReadableDateBn(task.deadline),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (linkedGoal != null) {
                                Text(
                                    text = "লক্ষ্য: ${linkedGoal.title}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                editingTask = task
                                showForm = true
                            },
                            modifier = Modifier.testTag("task_edit_${task.id}")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "সম্পাদনা", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(
                            onClick = { onDeleteTask(task.id) },
                            modifier = Modifier.testTag("task_delete_${task.id}")
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "মুছে ফেলুন", tint = SupportAmber)
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        var title by remember(showForm, editingTask?.id) { mutableStateOf(editingTask?.title ?: "") }
        var deadline by remember(showForm, editingTask?.id) { mutableStateOf(editingTask?.deadline ?: state.todayDate) }
        var priority by remember(showForm, editingTask?.id) { mutableStateOf(editingTask?.priority ?: "MUST_DO") }
        var category by remember(showForm, editingTask?.id) { mutableStateOf(editingTask?.category ?: "দ্বীন") }
        var goalId by remember(showForm, editingTask?.id) { mutableStateOf(editingTask?.goalId ?: "") }
        var goalDropdownExpanded by remember { mutableStateOf(false) }
        var errorMsg by remember { mutableStateOf<String?>(null) }

        val selectedGoalTitle = state.goalsWithProgress.find { it.goal.id == goalId }?.goal?.title ?: "কোনো লক্ষ্য সংযুক্ত নয়"

        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (editingTask == null) "নতুন কাজ যোগ করুন" else "কাজ সম্পাদনা") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; errorMsg = null },
                        label = { Text("কাজের শিরোনাম *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("task_title_input")
                    )
                    DeenlipiDatePickerField(
                        label = "শেষ তারিখ",
                        selectedDateKey = deadline,
                        onDateSelected = { deadline = it },
                        optional = false,
                        fieldTag = "task_deadline_picker"
                    )
                    Text("অগ্রাধিকার:", style = MaterialTheme.typography.labelMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            "MUST_DO" to "অবশ্যই করণীয়",
                            "SHOULD_DO" to "করা উচিত",
                            "OPTIONAL" to "ঐচ্ছিক"
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = priority == key,
                                onClick = { priority = key },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = goalDropdownExpanded,
                        onExpandedChange = { goalDropdownExpanded = !goalDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedGoalTitle,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("লক্ষ্যের সাথে যুক্ত করুন (ঐচ্ছিক)") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = goalDropdownExpanded)
                            },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = goalDropdownExpanded,
                            onDismissRequest = { goalDropdownExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("কোনো লক্ষ্য সংযুক্ত নয়") },
                                onClick = {
                                    goalId = ""
                                    goalDropdownExpanded = false
                                }
                            )
                            state.goalsWithProgress.forEach { gw ->
                                DropdownMenuItem(
                                    text = { Text("${gw.goal.title} (${gw.goal.category})") },
                                    onClick = {
                                        goalId = gw.goal.id
                                        category = gw.goal.category
                                        goalDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    if (errorMsg != null) {
                        Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.trim().isEmpty()) {
                            errorMsg = "কাজের শিরোনাম লিখুন"
                        } else {
                            onSaveTask(
                                editingTask?.id,
                                title.trim(),
                                deadline.trim().ifEmpty { state.todayDate },
                                priority,
                                category,
                                goalId.ifBlank { null }
                            )
                            selectedFilter = "ALL"
                            showForm = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("সংরক্ষণ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForm = false }) { Text("বাতিল") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoalsSubScreen(
    state: DeenlipiUiState,
    onSaveGoal: (id: String?, title: String, category: String, deadline: String, manualProgress: Int, done: Boolean) -> Unit,
    onToggleGoalDone: (GoalEntity) -> Unit,
    onDeleteGoal: (String) -> Unit
) {
    var showForm by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<GoalWithComputedProgress?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("goals_lazy_column"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Text(
                        text = "জীবনের লক্ষ্যসমূহ",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ছোট কাজগুলো সম্পন্ন হলে যুক্ত লক্ষ্যের অগ্রগতি স্বয়ংক্রিয়ভাবে বাড়ে",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        editingGoal = null
                        showForm = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .semantics { contentDescription = "নতুন লক্ষ্য যোগ করুন" }
                        .testTag("add_goal_button")
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .size(20.dp)
                            .testTag("add_goal_plus_icon")
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("লক্ষ্য", maxLines = 1, softWrap = false)
                }
            }
        }

        if (state.goalsWithProgress.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Flag,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "এখনও কোনো লক্ষ্য নির্ধারণ করা হয়নি",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "দ্বীন, শিক্ষা, ক্যারিয়ার বা পরিবারের জন্য একটি লক্ষ্য তৈরি করুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedButton(
                            onClick = {
                                editingGoal = null
                                showForm = true
                            },
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("empty_add_goal_button")
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("নতুন লক্ষ্য তৈরি করুন", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        } else {
            items(state.goalsWithProgress, key = { it.goal.id }) { item ->
                val goal = item.goal
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FlowRow(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = goal.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                if (goal.deadline.isNotBlank()) {
                                    Text(
                                        text = "মেয়াদ: ${BengaliFormat.formatReadableDateBn(goal.deadline)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onToggleGoalDone(goal) },
                                modifier = Modifier.testTag("goal_toggle_done_${goal.id}")
                            ) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = "সম্পন্ন চিহ্নিত করুন",
                                    tint = if (goal.done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                )
                            }
                            IconButton(
                                onClick = {
                                    editingGoal = item
                                    showForm = true
                                },
                                modifier = Modifier.testTag("goal_edit_${goal.id}")
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "সম্পাদনা", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(
                                onClick = { onDeleteGoal(goal.id) },
                                modifier = Modifier.testTag("goal_delete_${goal.id}")
                            ) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = "মুছে ফেলুন",
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }

                        Text(
                            text = goal.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val sourceNote = if (item.linkedTaskCount > 0) {
                                "যুক্ত কাজ: ${BengaliFormat.number(item.completedLinkedTaskCount)}/${BengaliFormat.number(item.linkedTaskCount)} সম্পন্ন (স্বয়ংক্রিয়)"
                            } else {
                                "ম্যানুয়াল অগ্রগতি"
                            }
                            Text(sourceNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "${BengaliFormat.number(item.computedProgressPercent)}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (item.computedProgressPercent / 100f).coerceIn(0f, 1f) },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
        }
    }

    if (showForm) {
        val currentGoal = editingGoal?.goal
        var title by remember(currentGoal) { mutableStateOf(currentGoal?.title ?: "") }
        var category by remember(currentGoal) { mutableStateOf(currentGoal?.category ?: GOAL_CATEGORIES_BN.first()) }
        var deadline by remember(currentGoal) { mutableStateOf(currentGoal?.deadline ?: "") }
        var manualProgress by remember(currentGoal) { mutableFloatStateOf((currentGoal?.manualProgress ?: 0).toFloat()) }
        var errorMsg by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showForm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(if (currentGoal == null) "নতুন লক্ষ্য তৈরি করুন" else "লক্ষ্য সম্পাদনা") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; errorMsg = null },
                        label = { Text("লক্ষ্যের শিরোনাম *") },
                        singleLine = true,
                        isError = errorMsg != null,
                        supportingText = errorMsg?.let { msg ->
                            {
                                Text(
                                    text = msg,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.testTag("goal_error_text")
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("goal_title_input")
                    )
                    Text("বিভাগ নির্বাচন করুন:", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GOAL_CATEGORIES_BN.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                    DeenlipiDatePickerField(
                        label = "লক্ষ্যমাত্রার তারিখ (ঐচ্ছিক)",
                        selectedDateKey = deadline,
                        onDateSelected = { deadline = it },
                        optional = true,
                        placeholder = "ঐচ্ছিক — তারিখ বাছাই করুন",
                        fieldTag = "goal_deadline_picker"
                    )
                    if ((editingGoal?.linkedTaskCount ?: 0) == 0) {
                        Text(
                            text = "ম্যানুয়াল অগ্রগতি: ${BengaliFormat.number(manualProgress.toInt())}%",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Slider(
                            value = manualProgress,
                            onValueChange = { manualProgress = it },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    } else {
                        Text(
                            text = "এই লক্ষ্যের সাথে কাজ যুক্ত আছে, তাই কাজের অগ্রগতি থেকে স্বয়ংক্রিয়ভাবে হিসাব হচ্ছে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.trim().isEmpty()) {
                            errorMsg = "লক্ষ্যের শিরোনাম লিখুন"
                        } else {
                            onSaveGoal(
                                currentGoal?.id,
                                title.trim(),
                                category,
                                deadline.trim(),
                                manualProgress.toInt(),
                                currentGoal?.done ?: false
                            )
                            showForm = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("goal_save_button")
                ) {
                    Text("সংরক্ষণ করুন")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showForm = false },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("goal_cancel_button")
                ) { Text("বাতিল") }
            }
        )
    }
}

private fun priorityNameBn(priority: String): String = when (priority) {
    "MUST_DO" -> "অবশ্যই করণীয়"
    "SHOULD_DO" -> "করা উচিত"
    else -> "করলে ভালো"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HabitTrackerSection(
    state: DeenlipiUiState,
    onSaveHabit: (id: String?, title: String, dailyTarget: Int) -> Unit,
    onDeleteHabit: (String) -> Unit,
    onAdjustHabitCount: (HabitEntity, Int) -> Unit
) {
    var showForm by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<HabitEntity?>(null) }

    val last7Dates = remember(state.todayDate) { BengaliFormat.lastNDates(7) }
    val last30Dates = remember(state.todayDate) { BengaliFormat.lastNDates(30).toSet() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("life_habits_list"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "আমল ও অভ্যাস ট্র্যাকার",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "একটি ছোট অভ্যাস দিয়ে শুরু করুন। কোনো দিন বাদ গেলে হতাশ না হয়ে পরদিন আবার শুরু করুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            editingHabit = null
                            showForm = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("add_habit_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("অভ্যাস")
                    }
                }
            }
        }

        items(state.habits, key = { it.id }) { habit ->
            val logsForHabit = state.habitLogs.filter { it.habitId == habit.id }.associateBy { it.date }
            val todayCount = logsForHabit[state.todayDate]?.count ?: 0
            val isDoneToday = todayCount >= habit.dailyTarget
            val completed30Days = logsForHabit.values.count {
                it.date in last30Dates && it.count >= habit.dailyTarget
            }

            var habitStreak = 0
            val all30List = BengaliFormat.lastNDates(30)
            val startIdx = if (isDoneToday) all30List.lastIndex else all30List.lastIndex - 1
            for (i in startIdx downTo 0) {
                val d = all30List[i]
                if ((logsForHabit[d]?.count ?: 0) >= habit.dailyTarget) {
                    habitStreak++
                } else {
                    break
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = if (isDoneToday) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = habit.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isDoneToday) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "সম্পন্ন",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = "৩০ দিনে সম্পন্ন: ${BengaliFormat.number(completed30Days)} দিন · চলমান ধারা: ${BengaliFormat.number(habitStreak)} দিন",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!habit.sourceDuaId.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "মাসনূন দোয়া সংযুক্ত",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        IconButton(onClick = {
                            editingHabit = habit
                            showForm = true
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "সম্পাদনা", tint = MaterialTheme.colorScheme.primary)
                        }
                        if (state.habits.size > 1) {
                            IconButton(onClick = { onDeleteHabit(habit.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "মুছে ফেলুন", tint = SupportAmber)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            last7Dates.forEach { dKey ->
                                val dayDone = (logsForHabit[dKey]?.count ?: 0) >= habit.dailyTarget
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(if (dayDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = BengaliFormat.shortDayLabelBn(dKey),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (dayDone) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clickable { onAdjustHabitCount(habit, -1) }
                                    .testTag("habit_minus_${habit.id}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Remove, contentDescription = "কমান", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }

                            Text(
                                text = "${BengaliFormat.number(todayCount)}/${BengaliFormat.number(habit.dailyTarget)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isDoneToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )

                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clickable { onAdjustHabitCount(habit, 1) }
                                    .testTag("habit_plus_${habit.id}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Add, contentDescription = "বাড়ান", tint = MaterialTheme.colorScheme.onPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        var title by remember(editingHabit) { mutableStateOf(editingHabit?.title ?: "") }
        var targetStr by remember(editingHabit) { mutableStateOf((editingHabit?.dailyTarget ?: 1).toString()) }
        var errorMsg by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (editingHabit == null) "নতুন অভ্যাস যোগ করুন" else "অভ্যাস সম্পাদনা") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; errorMsg = null },
                        label = { Text("অভ্যাসের নাম * (যেমন: ৫ ওয়াক্ত নামাজ)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("habit_title_input")
                    )
                    OutlinedTextField(
                        value = targetStr,
                        onValueChange = { targetStr = it; errorMsg = null },
                        label = { Text("দৈনিক লক্ষ্য সংখ্যা * (যেমন: ১ বা ৫)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorMsg != null) {
                        Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = targetStr.trim().toIntOrNull() ?: 0
                        when {
                            title.trim().isEmpty() -> errorMsg = "অভ্যাসের নাম লিখুন"
                            target < 1 -> errorMsg = "লক্ষ্য সংখ্যা অন্তত ১ হতে হবে"
                            else -> {
                                onSaveHabit(editingHabit?.id, title.trim(), target)
                                showForm = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("সংরক্ষণ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForm = false }) { Text("বাতিল") }
            }
        )
    }
}
