package com.iqra.deenlipi.services

import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.DeedEntity
import com.iqra.deenlipi.data.GoalEntity
import com.iqra.deenlipi.data.HabitEntity
import com.iqra.deenlipi.data.HabitLogEntity
import com.iqra.deenlipi.data.RoutineEntity
import com.iqra.deenlipi.data.RoutineLogEntity
import com.iqra.deenlipi.data.TaskEntity

data class BalanceScaleStatus(
    val goodCount: Int,
    val correctionCount: Int,
    val completedHabitCountToday: Int,
    val manualGoodDeedsToday: List<DeedEntity>,
    val manualCorrectionsToday: List<DeedEntity>,
    val tiltDegrees: Float, // Negative = left pan down (good > correction), Positive = right pan down
    val motivationalLineBn: String
)

data class DayDotStatus(
    val dateKey: String,
    val dayNumberBn: String,
    val isCompleted: Boolean,
    val completionRatio: Float
)

data class JourneyHeartStatus(
    val dots30Days: List<DayDotStatus>,
    val completedDaysCount: Int,
    val currentStreak: Int,
    val bestStreak: Int,
    val progressPercent: Int,
    val glowIntensity: Float // 0f..1f blending today's completion + 30-day consistency
)

data class DayChartMetric(
    val dateKey: String,
    val shortLabelBn: String,
    val goodCount: Int,
    val correctionCount: Int,
    val routinePercent: Int,
    val tasksDoneCount: Int
)

data class GoalWithComputedProgress(
    val goal: GoalEntity,
    val linkedTaskCount: Int,
    val completedLinkedTaskCount: Int,
    val computedProgressPercent: Int
)

object StreakAndProgressService {

    /**
     * Computes Balance Scale counts for today.
     * Deduplicates any manual good deed whose normalized title matches an already-completed habit today,
     * preventing double-counting the same action.
     */
    fun calculateBalanceScale(
        todayDate: String,
        allDeeds: List<DeedEntity>,
        activeHabits: List<HabitEntity>,
        allHabitLogs: List<HabitLogEntity>
    ): BalanceScaleStatus {
        val logsByHabitToday = allHabitLogs
            .filter { it.date == todayDate }
            .associateBy { it.habitId }

        val completedHabitsToday = activeHabits.filter { habit ->
            val count = logsByHabitToday[habit.id]?.count ?: 0
            count >= habit.dailyTarget && habit.dailyTarget > 0
        }
        val completedHabitTitlesLower = completedHabitsToday
            .map { it.title.trim().lowercase() }
            .toSet()

        val todayDeeds = allDeeds.filter { it.date == todayDate }
        val manualGoodToday = todayDeeds.filter { it.type == "good" }
        val manualCorrectionToday = todayDeeds.filter { it.type == "correction" }

        // Only count manual good deeds that do not duplicate an already completed habit title today
        val deduplicatedManualGoodCount = manualGoodToday.count { deed ->
            deed.title.trim().lowercase() !in completedHabitTitlesLower
        }

        val totalGood = deduplicatedManualGoodCount + completedHabitsToday.size
        val totalCorrection = manualCorrectionToday.size
        val diff = totalGood - totalCorrection

        // Left pan goes down when diff > 0 (negative rotation angle in Canvas), clamped to [-15f, +15f]
        val tiltDegrees = (-diff * 3.5f).coerceIn(-15f, 15f)

        val message = when {
            totalGood == 0 && totalCorrection == 0 ->
                "আজকের একটি ছোট ভালো কাজ বা অভ্যাস দিয়ে দিনটি শুরু করুন।"
            diff > 0 ->
                "মাশাআল্লাহ! আজ আপনার ইতিবাচক অভ্যাস ও ভালো কাজের দিকটি এগিয়ে আছে। ধারাবাহিকতা ধরে রাখুন।"
            diff == 0 ->
                "ভারসাম্যপূর্ণ অবস্থানে আছেন — আজ আরও একটি ছোট ভালো কাজ যুক্ত করতে পারেন।"
            else ->
                "নিজের ভুল বা অভ্যাস চিহ্নিত করাও আত্মউন্নয়নের বড় পদক্ষেপ। ছোট একটি ভালো কাজ দিয়ে এগিয়ে যান।"
        }

        return BalanceScaleStatus(
            goodCount = totalGood,
            correctionCount = totalCorrection,
            completedHabitCountToday = completedHabitsToday.size,
            manualGoodDeedsToday = manualGoodToday,
            manualCorrectionsToday = manualCorrectionToday,
            tiltDegrees = tiltDegrees,
            motivationalLineBn = message
        )
    }

    /**
     * Computes 30-day Journey Heart metrics.
     * Missed days NEVER erase past achievements or reduce total completed days.
     */
    fun calculateJourneyHeart(
        todayDate: String,
        activeHabits: List<HabitEntity>,
        allHabitLogs: List<HabitLogEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): JourneyHeartStatus {
        val last30Dates = BengaliFormat.lastNDates(30, nowMillis)
        val logsByDate = allHabitLogs.groupBy { it.date }

        val dots = last30Dates.map { dateKey ->
            val dayLogs = logsByDate[dateKey].orEmpty().associateBy { it.habitId }
            val completedOnDay = if (activeHabits.isEmpty()) {
                0
            } else {
                activeHabits.count { habit ->
                    (dayLogs[habit.id]?.count ?: 0) >= habit.dailyTarget
                }
            }
            val ratio = if (activeHabits.isEmpty()) {
                0f
            } else {
                (completedOnDay.toFloat() / activeHabits.size.toFloat()).coerceIn(0f, 1f)
            }
            DayDotStatus(
                dateKey = dateKey,
                dayNumberBn = BengaliFormat.shortDayLabelBn(dateKey),
                isCompleted = completedOnDay > 0,
                completionRatio = ratio
            )
        }

        val completedDays = dots.count { it.isCompleted }
        val progressPercent = ((completedDays * 100f) / 30f).toInt().coerceIn(0, 100)

        // Forgiving streak calculation: if today isn't completed yet, count backwards from yesterday so today's in-progress state doesn't punish the user
        var currentStreak = 0
        val startIndex = if (dots.lastOrNull()?.isCompleted == true) {
            dots.lastIndex
        } else {
            dots.lastIndex - 1
        }
        for (i in startIndex downTo 0) {
            if (dots[i].isCompleted) {
                currentStreak++
            } else {
                break
            }
        }

        var bestStreak = 0
        var running = 0
        for (dot in dots) {
            if (dot.isCompleted) {
                running++
                if (running > bestStreak) bestStreak = running
            } else {
                running = 0
            }
        }

        val todayRatio = dots.lastOrNull { it.dateKey == todayDate }?.completionRatio ?: 0f
        val consistencyRatio = completedDays / 30f
        val glow = (0.15f + (todayRatio * 0.45f) + (consistencyRatio * 0.40f)).coerceIn(0.15f, 1.0f)

        return JourneyHeartStatus(
            dots30Days = dots,
            completedDaysCount = completedDays,
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            progressPercent = progressPercent,
            glowIntensity = glow
        )
    }

    /**
     * Computes 7-day bar chart metrics and 30-day aggregates.
     */
    fun calculate7DayChartMetrics(
        allDeeds: List<DeedEntity>,
        activeHabits: List<HabitEntity>,
        allHabitLogs: List<HabitLogEntity>,
        allRoutines: List<RoutineEntity>,
        allRoutineLogs: List<RoutineLogEntity>,
        allTasks: List<TaskEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<DayChartMetric> {
        val last7Dates = BengaliFormat.lastNDates(7, nowMillis)
        return last7Dates.map { dateKey ->
            val scaleForDay = calculateBalanceScale(dateKey, allDeeds, activeHabits, allHabitLogs)
            val routineLogsOnDay = allRoutineLogs.count { it.date == dateKey && it.completed }
            val routinePct = if (allRoutines.isEmpty()) {
                0
            } else {
                ((routineLogsOnDay * 100) / allRoutines.size).coerceIn(0, 100)
            }
            val tasksDoneOnDay = allTasks.count { task ->
                task.done && task.deadline == dateKey
            }
            DayChartMetric(
                dateKey = dateKey,
                shortLabelBn = BengaliFormat.shortDayLabelBn(dateKey),
                goodCount = scaleForDay.goodCount,
                correctionCount = scaleForDay.correctionCount,
                routinePercent = routinePct,
                tasksDoneCount = tasksDoneOnDay
            )
        }
    }

    /**
     * Auto-calculates goal progress from linked tasks when linked tasks exist;
     * otherwise uses manualProgress (or 100% if marked done).
     */
    fun computeGoalsWithProgress(
        goals: List<GoalEntity>,
        tasks: List<TaskEntity>
    ): List<GoalWithComputedProgress> {
        val tasksByGoal = tasks.filter { !it.goalId.isNullOrBlank() }.groupBy { it.goalId }
        return goals.map { goal ->
            val linked = tasksByGoal[goal.id].orEmpty()
            val completedLinked = linked.count { it.done }
            val progress = when {
                goal.done -> 100
                linked.isNotEmpty() -> ((completedLinked * 100) / linked.size).coerceIn(0, 100)
                else -> goal.manualProgress.coerceIn(0, 100)
            }
            GoalWithComputedProgress(
                goal = goal,
                linkedTaskCount = linked.size,
                completedLinkedTaskCount = completedLinked,
                computedProgressPercent = progress
            )
        }
    }
}
