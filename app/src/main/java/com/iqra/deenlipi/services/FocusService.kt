package com.iqra.deenlipi.services

import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.ActiveFocusSessionEntity
import com.iqra.deenlipi.data.FocusSessionEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

enum class FocusCategory(
    val id: String,
    val titleBn: String,
    val shortTitleBn: String,
    val descriptionBn: String,
    val suggestedTopicsBn: List<String>
) {
    QURAN(
        id = "QURAN",
        titleBn = "কুরআন ফোকাস",
        shortTitleBn = "কুরআন",
        descriptionBn = "মনোযোগসহ কুরআন তিলাওয়াত ও অর্থ অনুধাবন",
        suggestedTopicsBn = listOf("দৈনিক তিলাওয়াত", "সূরা মুখস্থ", "তাদাব্বুর ও অর্থ পাঠ")
    ),
    STUDY(
        id = "STUDY",
        titleBn = "পড়াশোনা মোড",
        shortTitleBn = "পড়াশোনা",
        descriptionBn = "ইসলামী জ্ঞান, একাডেমিক পড়া বা দক্ষতা অর্জন",
        suggestedTopicsBn = listOf("হাদিস ও সীরাত পাঠ", "আরবি ভাষা চর্চা", "পরীক্ষার প্রস্তুতি", "নতুন দক্ষতা শেখা")
    ),
    WORK(
        id = "WORK",
        titleBn = "কাজ ও উৎপাদনশীলতা",
        shortTitleBn = "কাজ",
        descriptionBn = "গভীর মনোযোগে পেশাগত ও দৈনন্দিন দায়িত্ব পালন",
        suggestedTopicsBn = listOf("গুরুত্বপূর্ণ প্রজেক্ট", "রিপোর্ট বা লেখালেখি", "জরুরি দায়িত্ব সম্পন্ন")
    ),
    PERSONAL_GROWTH(
        id = "PERSONAL_GROWTH",
        titleBn = "আত্মউন্নয়ন",
        shortTitleBn = "আত্মউন্নয়ন",
        descriptionBn = "পরিকল্পনা, আত্মসমালোচনা ও ইতিবাচক অভ্যাস গঠন",
        suggestedTopicsBn = listOf("সাপ্তাহিক পরিকল্পনা", "আত্মসমালোচনা ও ডায়েরি", "বই পড়া ও চিন্তাভাবনা")
    ),
    CUSTOM(
        id = "CUSTOM",
        titleBn = "কাস্টম ফোকাস",
        shortTitleBn = "কাস্টম",
        descriptionBn = "আপনার নিজস্ব যেকোনো অর্থবহ ও কল্যাণকর কাজ",
        suggestedTopicsBn = listOf("পরিবার ও খেদমত", "নিরিবিলি চিন্তা", "বিশেষ কাজ")
    );

    companion object {
        fun fromId(id: String?): FocusCategory =
            entries.find { it.id == id } ?: CUSTOM
    }
}

object FocusSessionStatus {
    const val COMPLETED = "COMPLETED"
    const val CANCELLED = "CANCELLED"
}

object ActiveFocusStatus {
    const val RUNNING = "RUNNING"
    const val PAUSED = "PAUSED"
    const val AWAITING_COMPLETION = "AWAITING_COMPLETION"
}

object FocusSessionPhase {
    const val FOCUS = "FOCUS"
    const val SHORT_BREAK = "SHORT_BREAK"
    const val LONG_BREAK = "LONG_BREAK"

    fun isBreak(phase: String): Boolean = phase == SHORT_BREAK || phase == LONG_BREAK

    fun nextBreakPhase(completedCycles: Int, sessionsBeforeLongBreak: Int): String {
        val threshold = sessionsBeforeLongBreak.coerceIn(1, 12)
        return if (completedCycles > 0 && completedCycles % threshold == 0) {
            LONG_BREAK
        } else {
            SHORT_BREAK
        }
    }

    fun titleBn(phase: String): String = when (phase) {
        SHORT_BREAK -> "সংক্ষিপ্ত বিরতি"
        LONG_BREAK -> "দীর্ঘ বিরতি"
        else -> "গভীর মনোযোগ"
    }
}

data class FocusBreakSuggestion(
    val titleBn: String,
    val detailBn: String
)

data class FocusTimerSnapshot(
    val activeSession: ActiveFocusSessionEntity,
    val plannedSeconds: Int,
    val elapsedMs: Long,
    val remainingMs: Long,
    val elapsedSeconds: Int,
    val remainingSeconds: Int,
    val progressFraction: Float,
    val hasReachedTarget: Boolean
)

/**
 * Pure time-based focus timer calculator & state transition engine.
 * Independent of UI and lifecycle; relies on elapsed monotonic clocks cleanly
 * so device wall-clock edits do not corrupt active sessions, while preserving
 * safe fallback across device reboots / process restarts.
 */
object FocusTimerEngine {

    const val MIN_DURATION_MINUTES = 1
    const val MAX_DURATION_MINUTES = 180
    const val MAX_BREAK_MINUTES = 90
    val PRESET_DURATIONS_MINUTES = listOf(25, 50)

    val breakSuggestions: List<FocusBreakSuggestion> = listOf(
        FocusBreakSuggestion("চোখকে বিশ্রাম দিন", "স্ক্রিন থেকে দৃষ্টি সরিয়ে দূরের দিকে অন্তত ২০ সেকেন্ড তাকান।"),
        FocusBreakSuggestion("শরীর স্ট্রেচ করুন", "ঘাড়, কাঁধ ও পিঠ হালকা প্রসারিত করে জড়তা দূর করুন।"),
        FocusBreakSuggestion("পানি পান করুন", "এক গ্লাস পানি পান করে শরীর সতেজ রাখুন।"),
        FocusBreakSuggestion("অল্প একটু হাঁটুন", "ঘরের ভেতরে বা বারান্দায় ২–৩ মিনিট হাঁটাহাঁটি করুন।"),
        FocusBreakSuggestion("ঐচ্ছিক জিকির বা দোয়া", "মন চাইলে সংক্ষিপ্ত শুকরিয়া বা দোয়া করতে পারেন (সম্পূর্ণ ঐচ্ছিক)।")
    )

    fun validateDurationMinutes(minutes: Int): Result<Int> {
        return when {
            minutes < MIN_DURATION_MINUTES -> Result.failure(
                IllegalArgumentException("ফোকাস সময় কমপক্ষে ১ মিনিট হতে হবে।")
            )
            minutes > MAX_DURATION_MINUTES -> Result.failure(
                IllegalArgumentException("একটি সেশনের সর্বোচ্চ সময়সীমা ১৮০ মিনিট।")
            )
            else -> Result.success(minutes)
        }
    }

    fun validateBreakMinutes(minutes: Int, isLongBreak: Boolean): Result<Int> {
        val max = if (isLongBreak) MAX_BREAK_MINUTES else 60
        return when {
            minutes < 1 -> Result.failure(IllegalArgumentException("বিরতির সময় কমপক্ষে ১ মিনিট হতে হবে।"))
            minutes > max -> Result.failure(IllegalArgumentException("বিরতির সর্বোচ্চ সময়সীমা ${BengaliFormat.number(max)} মিনিট।"))
            else -> Result.success(minutes)
        }
    }

    fun sanitizeTopicTitle(rawTitle: String, category: FocusCategory): String {
        val trimmed = rawTitle.trim().take(120)
        return trimmed.ifBlank { category.titleBn }
    }

    fun createActiveSession(
        category: FocusCategory,
        plannedMinutes: Int,
        topicTitle: String,
        relatedSurahNumber: Int? = null,
        relatedAyahNumber: Int? = null,
        relatedTaskId: String? = null,
        sessionPhase: String = FocusSessionPhase.FOCUS,
        pomodoroCycleCount: Int = 0,
        nowWallMs: Long = System.currentTimeMillis(),
        nowMonoMs: Long = currentMonotonicMs(nowWallMs)
    ): Result<ActiveFocusSessionEntity> {
        val validMinsResult = if (sessionPhase == FocusSessionPhase.FOCUS) {
            validateDurationMinutes(plannedMinutes)
        } else {
            validateBreakMinutes(plannedMinutes, sessionPhase == FocusSessionPhase.LONG_BREAK)
        }
        if (validMinsResult.isFailure) {
            return Result.failure(validMinsResult.exceptionOrNull()!!)
        }
        val safeMins = validMinsResult.getOrThrow()
        val safeTopic = sanitizeTopicTitle(topicTitle, category)
        return Result.success(
            ActiveFocusSessionEntity(
                id = "active_session",
                sessionUuid = UUID.randomUUID().toString(),
                category = category.id,
                topicTitle = safeTopic,
                relatedSurahNumber = relatedSurahNumber,
                relatedAyahNumber = relatedAyahNumber,
                relatedTaskId = relatedTaskId,
                plannedDurationSeconds = safeMins * 60,
                accumulatedElapsedMs = 0L,
                segmentStartWallMs = nowWallMs,
                segmentStartElapsedMs = nowMonoMs,
                startedAtMillis = nowWallMs,
                status = ActiveFocusStatus.RUNNING,
                sessionPhase = sessionPhase,
                pomodoroCycleCount = pomodoroCycleCount.coerceAtLeast(0),
                updatedAtMillis = nowWallMs
            )
        )
    }

    fun extendActiveBreak(
        session: ActiveFocusSessionEntity,
        addMinutes: Int = 5,
        nowWallMs: Long = System.currentTimeMillis(),
        nowMonoMs: Long = currentMonotonicMs(nowWallMs)
    ): ActiveFocusSessionEntity {
        if (session.sessionPhase == FocusSessionPhase.FOCUS || addMinutes <= 0) return session
        val snap = computeSnapshot(session, nowWallMs, nowMonoMs)
        val newPlannedSeconds = (snap.plannedSeconds + addMinutes * 60)
            .coerceAtMost(MAX_BREAK_MINUTES * 60)
        return session.copy(
            plannedDurationSeconds = newPlannedSeconds,
            accumulatedElapsedMs = snap.elapsedMs,
            segmentStartWallMs = if (session.status == ActiveFocusStatus.PAUSED) null else nowWallMs,
            segmentStartElapsedMs = if (session.status == ActiveFocusStatus.PAUSED) null else nowMonoMs,
            status = if (session.status == ActiveFocusStatus.PAUSED) ActiveFocusStatus.PAUSED else ActiveFocusStatus.RUNNING,
            updatedAtMillis = nowWallMs
        )
    }

    fun computeSnapshot(
        session: ActiveFocusSessionEntity,
        nowWallMs: Long = System.currentTimeMillis(),
        nowMonoMs: Long = currentMonotonicMs(nowWallMs)
    ): FocusTimerSnapshot {
        val safePlannedSec = session.plannedDurationSeconds.coerceAtLeast(60)
        val plannedMs = safePlannedSec * 1000L

        val segmentDeltaMs = if (session.status == ActiveFocusStatus.RUNNING) {
            val monoStart = session.segmentStartElapsedMs
            val wallStart = session.segmentStartWallMs
            val currentBootWallMs = nowWallMs - nowMonoMs
            val startedBeforeCurrentBoot = wallStart != null && wallStart < (currentBootWallMs - 5_000L)
            when {
                // Same-boot monotonic measurement: immune to system clock adjustments
                !startedBeforeCurrentBoot && monoStart != null && nowMonoMs >= monoStart ->
                    (nowMonoMs - monoStart).coerceAtLeast(0L)
                // Cross-reboot recovery fallback (handles both low uptime and uptime > monoStart)
                wallStart != null && nowWallMs >= wallStart ->
                    (nowWallMs - wallStart).coerceAtLeast(0L)
                else -> 0L
            }
        } else {
            0L
        }

        val elapsedMs = (session.accumulatedElapsedMs.coerceAtLeast(0L) + segmentDeltaMs)
            .coerceIn(0L, plannedMs)
        val remainingMs = (plannedMs - elapsedMs).coerceAtLeast(0L)
        val elapsedSec = (elapsedMs / 1000L).toInt().coerceIn(0, safePlannedSec)
        val remainingSec = if (remainingMs == 0L) {
            0
        } else {
            ((remainingMs + 999L) / 1000L).toInt().coerceIn(1, safePlannedSec)
        }
        val progress = if (plannedMs > 0L) {
            (elapsedMs.toFloat() / plannedMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        val reachedTarget = session.status == ActiveFocusStatus.AWAITING_COMPLETION || remainingMs == 0L

        return FocusTimerSnapshot(
            activeSession = session,
            plannedSeconds = safePlannedSec,
            elapsedMs = elapsedMs,
            remainingMs = remainingMs,
            elapsedSeconds = elapsedSec,
            remainingSeconds = remainingSec,
            progressFraction = progress,
            hasReachedTarget = reachedTarget
        )
    }

    fun pause(
        session: ActiveFocusSessionEntity,
        nowWallMs: Long = System.currentTimeMillis(),
        nowMonoMs: Long = currentMonotonicMs(nowWallMs)
    ): ActiveFocusSessionEntity {
        if (session.status != ActiveFocusStatus.RUNNING) return session
        val snap = computeSnapshot(session, nowWallMs, nowMonoMs)
        return session.copy(
            accumulatedElapsedMs = snap.elapsedMs,
            segmentStartWallMs = null,
            segmentStartElapsedMs = null,
            status = if (snap.hasReachedTarget) ActiveFocusStatus.AWAITING_COMPLETION else ActiveFocusStatus.PAUSED,
            updatedAtMillis = nowWallMs
        )
    }

    fun resume(
        session: ActiveFocusSessionEntity,
        nowWallMs: Long = System.currentTimeMillis(),
        nowMonoMs: Long = currentMonotonicMs(nowWallMs)
    ): ActiveFocusSessionEntity {
        if (session.status != ActiveFocusStatus.PAUSED) return session
        val snap = computeSnapshot(session, nowWallMs, nowMonoMs)
        if (snap.hasReachedTarget) {
            return session.copy(
                accumulatedElapsedMs = snap.elapsedMs,
                segmentStartWallMs = null,
                segmentStartElapsedMs = null,
                status = ActiveFocusStatus.AWAITING_COMPLETION,
                updatedAtMillis = nowWallMs
            )
        }
        return session.copy(
            segmentStartWallMs = nowWallMs,
            segmentStartElapsedMs = nowMonoMs,
            status = ActiveFocusStatus.RUNNING,
            updatedAtMillis = nowWallMs
        )
    }

    fun moveToAwaitingCompletion(
        session: ActiveFocusSessionEntity,
        nowWallMs: Long = System.currentTimeMillis(),
        nowMonoMs: Long = FocusTimerEngine.currentMonotonicMs(nowWallMs)
    ): ActiveFocusSessionEntity {
        if (session.status == ActiveFocusStatus.AWAITING_COMPLETION) return session
        val snap = computeSnapshot(session, nowWallMs, nowMonoMs)
        return session.copy(
            accumulatedElapsedMs = snap.elapsedMs,
            segmentStartWallMs = null,
            segmentStartElapsedMs = null,
            status = ActiveFocusStatus.AWAITING_COMPLETION,
            updatedAtMillis = nowWallMs
        )
    }

    fun buildFinalizedSessionEntity(
        active: ActiveFocusSessionEntity,
        finalStatus: String,
        reflectionNote: String,
        nowWallMs: Long = System.currentTimeMillis(),
        nowMonoMs: Long = FocusTimerEngine.currentMonotonicMs(nowWallMs),
        timeZone: TimeZone = TimeZone.getDefault()
    ): FocusSessionEntity {
        val snap = computeSnapshot(active, nowWallMs, nowMonoMs)
        val actualSec = if (finalStatus == FocusSessionStatus.COMPLETED && snap.hasReachedTarget) {
            snap.plannedSeconds
        } else {
            snap.elapsedSeconds.coerceAtLeast(0)
        }
        return FocusSessionEntity(
            id = active.sessionUuid,
            category = active.category,
            topicTitle = active.topicTitle,
            relatedSurahNumber = active.relatedSurahNumber,
            relatedAyahNumber = active.relatedAyahNumber,
            relatedTaskId = active.relatedTaskId,
            plannedDurationMinutes = (snap.plannedSeconds / 60).coerceAtLeast(1),
            actualDurationSeconds = actualSec,
            startedAtMillis = active.startedAtMillis,
            endedAtMillis = nowWallMs,
            dateKey = FocusAnalyticsService.localDateKey(nowWallMs, timeZone),
            status = finalStatus,
            reflectionNote = reflectionNote.trim().take(500),
            dedupKey = "FOCUS_SESSION:${active.sessionUuid}",
            createdAt = nowWallMs
        )
    }

    fun targetEndWallMs(
        session: ActiveFocusSessionEntity,
        nowWallMs: Long = System.currentTimeMillis(),
        nowMonoMs: Long = FocusTimerEngine.currentMonotonicMs(nowWallMs)
    ): Long? {
        if (session.status != ActiveFocusStatus.RUNNING) return null
        val snap = computeSnapshot(session, nowWallMs, nowMonoMs)
        return nowWallMs + snap.remainingMs
    }

    fun formatClockBn(totalSeconds: Int): String {
        val clamped = totalSeconds.coerceAtLeast(0)
        val mins = clamped / 60
        val secs = clamped % 60
        return BengaliFormat.toBengaliDigits(String.format(Locale.US, "%02d:%02d", mins, secs))
    }

    fun formatDurationFromSecondsBn(totalSeconds: Int): String {
        val safeSec = totalSeconds.coerceAtLeast(0)
        if (safeSec == 0) return "০ মি."
        if (safeSec < 60) return "${BengaliFormat.number(safeSec)} সে."
        val totalMinutes = safeSec / 60
        val remSec = safeSec % 60
        return if (totalMinutes < 60) {
            if (remSec > 0 && totalMinutes < 5) {
                "${BengaliFormat.number(totalMinutes)} মি. ${BengaliFormat.number(remSec)} সে."
            } else {
                "${BengaliFormat.number(totalMinutes)} মি."
            }
        } else {
            val hours = totalMinutes / 60
            val mins = totalMinutes % 60
            if (mins == 0) {
                "${BengaliFormat.number(hours)} ঘণ্টা"
            } else {
                "${BengaliFormat.number(hours)} ঘণ্টা ${BengaliFormat.number(mins)} মি."
            }
        }
    }

    fun currentMonotonicMs(fallbackWallMs: Long = System.currentTimeMillis()): Long {
        return try {
            android.os.SystemClock.elapsedRealtime()
        } catch (_: Throwable) {
            // Pure JVM unit tests without Robolectric
            fallbackWallMs
        }
    }
}

data class FocusDailyChartPoint(
    val dateKey: String,
    val dayShortBn: String,
    val totalSeconds: Int,
    val totalMinutes: Int,
    val completedCount: Int
)

data class FocusCategoryBreakdown(
    val category: FocusCategory,
    val totalSeconds: Int,
    val totalMinutes: Int,
    val completedCount: Int,
    val shareFraction: Float
)

data class FocusPeriodReport(
    val daysCount: Int,
    val totalSeconds: Int,
    val totalMinutes: Int,
    val completedCount: Int,
    val averageSessionMinutes: Int,
    val mostProductiveCategory: FocusCategory?,
    val categoryBreakdown: List<FocusCategoryBreakdown>,
    val dailyPoints: List<FocusDailyChartPoint>
)

data class FocusDashboardSummary(
    val todayDateKey: String,
    val todayFocusSeconds: Int,
    val todayFocusMinutes: Int,
    val todayCompletedCount: Int,
    val recentSessions: List<FocusSessionEntity>,
    val lastCompletedSession: FocusSessionEntity?,
    val weeklyReport: FocusPeriodReport,
    val monthlyReport: FocusPeriodReport
)

/**
 * Computes Focus reports strictly from genuine persisted COMPLETED sessions.
 * Cancelled sessions are strictly excluded from completion statistics.
 * Uses the device's local timezone consistently.
 */
object FocusAnalyticsService {

    private val shortDayNamesBn = mapOf(
        Calendar.SATURDAY to "শনি",
        Calendar.SUNDAY to "রবি",
        Calendar.MONDAY to "সোম",
        Calendar.TUESDAY to "মঙ্গল",
        Calendar.WEDNESDAY to "বুধ",
        Calendar.THURSDAY to "বৃহঃ",
        Calendar.FRIDAY to "শুক্র"
    )

    fun localDateKey(
        epochMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = timeZone
        return sdf.format(Date(epochMillis))
    }

    fun formatLocalTimeBn(
        epochMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val cal = Calendar.getInstance(timeZone)
        cal.timeInMillis = epochMillis
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val period = when {
            hour24 < 5 -> "রাত"
            hour24 < 12 -> "সকাল"
            hour24 < 16 -> "দুপুর"
            hour24 < 18 -> "বিকাল"
            hour24 < 20 -> "সন্ধ্যা"
            else -> "রাত"
        }
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return "$period ${BengaliFormat.toBengaliDigits(String.format(Locale.US, "%d:%02d", hour12, minute))}"
    }

    fun formatLocalReadableDateBn(
        dateKey: String,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val monthsBn = listOf(
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
        )
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { this.timeZone = timeZone }
            val date = sdf.parse(dateKey) ?: return BengaliFormat.toBengaliDigits(dateKey)
            val cal = Calendar.getInstance(timeZone).apply { time = date }
            val day = BengaliFormat.number(cal.get(Calendar.DAY_OF_MONTH))
            val month = monthsBn[cal.get(Calendar.MONTH)]
            "$day $month"
        } catch (_: Exception) {
            BengaliFormat.toBengaliDigits(dateKey)
        }
    }

    fun lastNDatesFromDateKey(
        endDateKey: String,
        count: Int,
        timeZone: TimeZone = TimeZone.getDefault()
    ): List<Pair<String, String>> {
        val safeCount = count.coerceAtLeast(1)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { this.timeZone = timeZone }
        val baseDate = runCatching { sdf.parse(endDateKey) }.getOrNull() ?: Date()
        return ((safeCount - 1) downTo 0).map { offset ->
            val cal = Calendar.getInstance(timeZone).apply {
                time = baseDate
                add(Calendar.DAY_OF_YEAR, -offset)
            }
            val key = sdf.format(cal.time)
            val shortDay = shortDayNamesBn[cal.get(Calendar.DAY_OF_WEEK)] ?: ""
            key to shortDay
        }
    }

    fun computeDashboardSummary(
        allSessions: List<FocusSessionEntity>,
        todayDateKey: String = localDateKey(System.currentTimeMillis()),
        timeZone: TimeZone = TimeZone.getDefault()
    ): FocusDashboardSummary {
        val completedSessions = allSessions
            .filter { it.status == FocusSessionStatus.COMPLETED }
            .sortedByDescending { it.endedAtMillis }

        val todayCompleted = completedSessions.filter { it.dateKey == todayDateKey }
        val todaySeconds = todayCompleted.sumOf { it.actualDurationSeconds.coerceAtLeast(0) }

        val weeklyReport = buildPeriodReport(
            completedSessions = completedSessions,
            endDateKey = todayDateKey,
            daysCount = 7,
            timeZone = timeZone
        )
        val monthlyReport = buildPeriodReport(
            completedSessions = completedSessions,
            endDateKey = todayDateKey,
            daysCount = 30,
            timeZone = timeZone
        )

        return FocusDashboardSummary(
            todayDateKey = todayDateKey,
            todayFocusSeconds = todaySeconds,
            todayFocusMinutes = todaySeconds / 60,
            todayCompletedCount = todayCompleted.size,
            recentSessions = allSessions.sortedByDescending { it.endedAtMillis }.take(8),
            lastCompletedSession = completedSessions.firstOrNull(),
            weeklyReport = weeklyReport,
            monthlyReport = monthlyReport
        )
    }

    fun buildPeriodReport(
        completedSessions: List<FocusSessionEntity>,
        endDateKey: String,
        daysCount: Int,
        timeZone: TimeZone = TimeZone.getDefault()
    ): FocusPeriodReport {
        val datePairs = lastNDatesFromDateKey(endDateKey, daysCount, timeZone)
        val allowedDates = datePairs.map { it.first }.toSet()
        val periodSessions = completedSessions.filter {
            it.status == FocusSessionStatus.COMPLETED && it.dateKey in allowedDates
        }
        val byDate = periodSessions.groupBy { it.dateKey }
        val dailyPoints = datePairs.map { (dateKey, dayShort) ->
            val list = byDate[dateKey].orEmpty()
            val secs = list.sumOf { it.actualDurationSeconds.coerceAtLeast(0) }
            FocusDailyChartPoint(
                dateKey = dateKey,
                dayShortBn = dayShort,
                totalSeconds = secs,
                totalMinutes = secs / 60,
                completedCount = list.size
            )
        }

        val totalSeconds = periodSessions.sumOf { it.actualDurationSeconds.coerceAtLeast(0) }
        val totalMinutes = totalSeconds / 60
        val completedCount = periodSessions.size
        val averageMinutes = if (completedCount > 0) (totalSeconds / completedCount) / 60 else 0

        val byCategory = periodSessions.groupBy { FocusCategory.fromId(it.category) }
        val breakdown = FocusCategory.entries.mapNotNull { cat ->
            val list = byCategory[cat].orEmpty()
            if (list.isEmpty()) return@mapNotNull null
            val catSec = list.sumOf { it.actualDurationSeconds.coerceAtLeast(0) }
            FocusCategoryBreakdown(
                category = cat,
                totalSeconds = catSec,
                totalMinutes = catSec / 60,
                completedCount = list.size,
                shareFraction = if (totalSeconds > 0) (catSec.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f) else 0f
            )
        }.sortedByDescending { it.totalSeconds }

        return FocusPeriodReport(
            daysCount = daysCount,
            totalSeconds = totalSeconds,
            totalMinutes = totalMinutes,
            completedCount = completedCount,
            averageSessionMinutes = averageMinutes,
            mostProductiveCategory = breakdown.firstOrNull()?.category,
            categoryBreakdown = breakdown,
            dailyPoints = dailyPoints
        )
    }
}
