package com.example.ui.screens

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
import com.example.config.BengaliFormat
import com.example.data.AppSettingsEntity
import com.example.data.GoalEntity
import com.example.data.QuranLastReadEntity
import com.example.data.RoutineEntity
import com.example.data.TaskEntity
import com.example.services.DigitalWellbeingDashboardState
import com.example.services.DigitalWellbeingFoundationService
import com.example.services.FocusCategory
import com.example.services.GoalWithComputedProgress
import com.example.services.QuranDailyProgressSummary
import com.example.state.DinlipiUiState
import com.example.ui.components.DinlipiDatePickerField
import com.example.ui.components.DinlipiTimePickerField
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkText
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.LightGreen
import com.example.ui.theme.MutedText
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SupportAmber
import com.example.ui.theme.SupportAmberLight

val GOAL_CATEGORIES_BN = listOf(
    "দ্বীন", "ক্যারিয়ার", "শিক্ষা", "আর্থিক", "স্বাস্থ্য", "পরিবার", "ব্যক্তিগত উন্নয়ন"
)

@Composable
fun MyLifeScreen(
    state: DinlipiUiState,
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
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> }
) {
    val subTabs = listOf("রুটিন", "কাজ", "লক্ষ্য", "ফোকাস")

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedSubTab.coerceIn(0, 3),
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            subTabs.forEachIndexed { index, label ->
                Tab(
                    selected = selectedSubTab == index,
                    onClick = { onSelectSubTab(index) },
                    modifier = Modifier.testTag("life_subtab_$index"),
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (selectedSubTab == index) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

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
            else -> FocusScreen(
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
    state: DinlipiUiState,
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
            itemsIndexed(sortedRoutines, key = { _, r -> r.id }) { index, routine ->
                val isFirst = index == 0
                val isLast = index == sortedRoutines.lastIndex
                val isDone = routine.id in completedIdsToday
                val status = resolveRoutineTimelineStatus(
                    routine = routine,
                    isDoneToday = isDone,
                    currentTime24 = state.currentTime24
                )
                val isCurrent = status == RoutineTimelineStatus.CURRENT
                val isNext = routine.id == nextRoutineId && !isCurrent

                val nodeColor = when (status) {
                    RoutineTimelineStatus.COMPLETED -> PrimaryGreen
                    RoutineTimelineStatus.CURRENT -> PrimaryGreen
                    RoutineTimelineStatus.UPCOMING -> SoftGold
                    RoutineTimelineStatus.MISSED -> SupportAmber
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .testTag("routine_timeline_row_${routine.id}")
                ) {
                    // Connected vertical timeline rail & node circle
                    Column(
                        modifier = Modifier
                            .width(28.dp)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .height(22.dp)
                                .background(
                                    if (isFirst) androidx.compose.ui.graphics.Color.Transparent
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                        )

                        Box(
                            modifier = Modifier
                                .size(if (isCurrent) 22.dp else 18.dp)
                                .clip(CircleShape)
                                .background(
                                    when (status) {
                                        RoutineTimelineStatus.COMPLETED -> PrimaryGreen
                                        RoutineTimelineStatus.CURRENT -> SoftGold
                                        RoutineTimelineStatus.UPCOMING -> MaterialTheme.colorScheme.surface
                                        RoutineTimelineStatus.MISSED -> SupportAmberLight
                                    }
                                )
                                .border(
                                    width = if (isCurrent) 3.dp else 2.dp,
                                    color = nodeColor,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when (status) {
                                RoutineTimelineStatus.COMPLETED -> Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "সম্পন্ন",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                                RoutineTimelineStatus.CURRENT -> Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.onPrimaryContainer)
                                )
                                else -> Unit
                            }
                        }

                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .weight(1f)
                                .background(
                                    if (isLast) androidx.compose.ui.graphics.Color.Transparent
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    val dashedModifier = if (isNext) {
                        Modifier.drawBehind {
                            drawRoundRect(
                                color = PrimaryGreen,
                                style = Stroke(
                                    width = 2.5f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                                ),
                                cornerRadius = CornerRadius(18.dp.toPx())
                            )
                        }
                    } else Modifier

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = if (isLast) 8.dp else 10.dp)
                    ) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                width = if (isCurrent) 1.5.dp else 1.dp,
                                color = if (isCurrent) PrimaryGreen else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(dashedModifier)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isDone,
                                    onCheckedChange = { onToggleRoutineToday(routine.id) },
                                    colors = CheckboxDefaults.colors(checkedColor = PrimaryGreen)
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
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
                                                RoutineTimelineStatus.UPCOMING -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)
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

                                    val daysLabel = routine.activeDaysList().joinToString(", ") {
                                        BengaliFormat.dayOfWeekNameBn(it)
                                    }
                                    Text(
                                        text = "দিন: $daysLabel",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    IconButton(onClick = {
                                        editingRoutine = routine
                                        showForm = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "সম্পাদনা", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { onDeleteRoutine(routine.id) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "মুছে ফেলুন", tint = SupportAmber)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        var title by remember(editingRoutine) { mutableStateOf(editingRoutine?.title ?: "") }
        var startTime by remember(editingRoutine) { mutableStateOf(editingRoutine?.startTime ?: "06:00") }
        var endTime by remember(editingRoutine) { mutableStateOf(editingRoutine?.endTime ?: "07:00") }
        var reminderOn by remember(editingRoutine) { mutableStateOf(editingRoutine?.reminderEnabled ?: false) }
        val selectedDays = remember(editingRoutine) {
            mutableStateListOf<Int>().apply {
                addAll(editingRoutine?.activeDaysList() ?: listOf(1, 2, 3, 4, 5, 6, 7))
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
                        DinlipiTimePickerField(
                            label = "শুরুর সময়",
                            selectedTime24 = startTime,
                            onTimeSelected = { startTime = it; errorMsg = null },
                            defaultHour = 6,
                            defaultMinute = 0,
                            fieldTag = "routine_start_time_picker"
                        )
                        DinlipiTimePickerField(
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
                                    if (selected && selectedDays.size > 1) {
                                        selectedDays.remove(dayIso)
                                    } else if (!selected) {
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
    state: DinlipiUiState,
    onSaveTask: (id: String?, title: String, deadline: String, priority: String, category: String, goalId: String?) -> Unit,
    onToggleTaskDone: (TaskEntity) -> Unit,
    onDeleteTask: (String) -> Unit
) {
    var selectedFilter by remember { mutableStateOf("TODAY") } // TODAY, UPCOMING, DONE, OVERDUE
    var showForm by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }

    val today = state.todayDate
    val todayTasks = state.tasks.filter { !it.done && it.deadline == today }
    val upcomingTasks = state.tasks.filter { !it.done && it.deadline > today }
    val doneTasks = state.tasks.filter { it.done }
    val overdueTasks = state.tasks.filter { !it.done && it.deadline < today }

    val displayedTasks = when (selectedFilter) {
        "TODAY" -> todayTasks
        "UPCOMING" -> upcomingTasks
        "DONE" -> doneTasks
        else -> overdueTasks
    }.sortedWith(
        compareBy<TaskEntity> {
            when (it.priority) {
                "MUST_DO" -> 0
                "SHOULD_DO" -> 1
                else -> 2
            }
        }.thenBy { it.deadline }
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
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = task.done,
                            onCheckedChange = { onToggleTaskDone(task) },
                            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (task.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                textDecoration = if (task.done) TextDecoration.LineThrough else null
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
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
                        IconButton(onClick = {
                            editingTask = task
                            showForm = true
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "সম্পাদনা", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onDeleteTask(task.id) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "মুছে ফেলুন", tint = SupportAmber)
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        var title by remember(editingTask) { mutableStateOf(editingTask?.title ?: "") }
        var deadline by remember(editingTask) { mutableStateOf(editingTask?.deadline ?: state.todayDate) }
        var priority by remember(editingTask) { mutableStateOf(editingTask?.priority ?: "MUST_DO") }
        var category by remember(editingTask) { mutableStateOf(editingTask?.category ?: "দ্বীন") }
        var goalId by remember(editingTask) { mutableStateOf(editingTask?.goalId ?: "") }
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
                    DinlipiDatePickerField(
                        label = "শেষ তারিখ",
                        selectedDateKey = deadline,
                        onDateSelected = { deadline = it },
                        optional = false,
                        fieldTag = "task_deadline_picker"
                    )
                    Text("অগ্রাধিকার:", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
    state: DinlipiUiState,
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
                    DinlipiDatePickerField(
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
