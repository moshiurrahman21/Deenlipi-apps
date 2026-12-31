package com.iqra.deenlipi.services

import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.DawahCampaignEntity
import com.iqra.deenlipi.data.DawahContactEntity
import com.iqra.deenlipi.data.RijalulFajrAttendanceEntity
import com.iqra.deenlipi.data.RijalulFajrChildEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DawahChecklistOption(
    val id: String,
    val titleBn: String,
    val subtitleBn: String,
    val iconEmoji: String
)

data class DawahScriptTemplate(
    val id: String,
    val titleBn: String,
    val tagBn: String,
    val bodyBn: String
)

data class RijalulFajrChildProgress(
    val child: RijalulFajrChildEntity,
    val todayStatus: String?, // "PRESENT" | "EXCUSED" | "ABSENT" | null (pending)
    val totalPresentDays: Int,
    val excusedDays: Int,
    val currentStreakDays: Int,
    val goalDays: Int,
    val progressFraction: Float,
    val milestoneLabelBn: String,
    val isNearGoal: Boolean,
    val hasCompletedGoal: Boolean,
    val priorCompletedDays: Int = 0,
    val rankPosition: Int = 0,
    val rankTierBn: String = "নবীন বন্ধু 🌱",
    val bestStreakDays: Int = currentStreakDays,
    val missedDaysCount: Int = 0,
    val lastMissedDateKey: String? = null,
    val streakResetCount: Int = 0
)

data class RijalulFajrDayLog(
    val dateKey: String,
    val dayNumberBn: String,
    val shortDateBn: String,
    val weekdayBn: String,
    val status: String, // "PRESENT" | "EXCUSED" | "ABSENT" | "PENDING" | "NOT_JOINED"
    val streakDayNumber: Int = 0,
    val brokeStreak: Boolean = false
)

data class RijalulFajrStreakRun(
    val startDateKey: String,
    val endDateKey: String,
    val lengthDays: Int,
    val isCurrent: Boolean,
    val brokenByDateKey: String? = null
)

data class RijalulFajrMemberHistory(
    val progress: RijalulFajrChildProgress,
    val chronologicalLogs: List<RijalulFajrDayLog>,
    val streakRuns: List<RijalulFajrStreakRun>
)

data class RijalulFajrDayTurnout(
    val dateKey: String,
    val shortLabelBn: String,
    val presentCount: Int
)

data class DawahStageStat(
    val stageId: String,
    val labelBn: String,
    val count: Int
)

data class DawahDashboardSummary(
    val todayDawahCount: Int,
    val monthDawahCount: Int,
    val totalContactsCount: Int,
    val dueFollowUpsToday: Int,
    val visitedOrRegularCount: Int,
    val stageStats: List<DawahStageStat>,
    val dailyTarget: Int,
    val totalInviteTargets: Int = 0,
    val totalOutreachCount: Int = 0
)

object DawahRijalulFajrService {

    const val CAMPAIGN_RIJALUL_FAJR = "RIJALUL_FAJR"
    const val CAMPAIGN_MAHALLA_DAWAH = "MAHALLA_DAWAH"
    const val CAMPAIGN_PERSONAL_DAWAH = "PERSONAL_DAWAH"

    const val ATTENDANCE_PRESENT = "PRESENT"
    const val ATTENDANCE_EXCUSED = "EXCUSED"
    const val ATTENDANCE_ABSENT = "ABSENT"
    const val ATTENDANCE_PENDING = "PENDING"
    const val ATTENDANCE_NOT_JOINED = "NOT_JOINED"

    const val STAGE_NEW = "NEW"
    const val STAGE_INTERESTED = "INTERESTED"
    const val STAGE_VISITED_MOSQUE = "VISITED_MOSQUE"
    const val STAGE_REGULAR = "REGULAR"

    val STAGE_ORDER: List<String> = listOf(
        STAGE_NEW,
        STAGE_INTERESTED,
        STAGE_VISITED_MOSQUE,
        STAGE_REGULAR
    )

    fun stageLabelBn(stage: String): String = when (stage) {
        STAGE_NEW -> "নতুন পরিচয়"
        STAGE_INTERESTED -> "আগ্রহী"
        STAGE_VISITED_MOSQUE -> "মসজিদে এসেছে"
        STAGE_REGULAR -> "নিয়মিত জামাতে"
        else -> "নতুন পরিচয়"
    }

    fun nextStage(currentStage: String): String {
        val idx = STAGE_ORDER.indexOf(currentStage)
        return if (idx in 0 until STAGE_ORDER.lastIndex) STAGE_ORDER[idx + 1] else STAGE_REGULAR
    }

    fun campaignTypeLabelBn(type: String): String = when (type) {
        CAMPAIGN_RIJALUL_FAJR -> "রিজালুল ফজর"
        CAMPAIGN_MAHALLA_DAWAH -> "মহল্লা দাওয়াহ"
        CAMPAIGN_PERSONAL_DAWAH -> "ব্যক্তিগত দাওয়াহ"
        else -> "ক্যাম্পেইন"
    }

    val RELATION_PRESETS: List<String> = listOf(
        "প্রতিবেশী / মহল্লা",
        "বন্ধু / সহপাঠী",
        "সহকর্মী / ব্যবসায়ী",
        "পরিবার / আত্মীয়",
        "পথচারী / শ্রমজীবী ভাই"
    )

    val TOPIC_PRESETS: List<String> = listOf(
        "জামাতে নামাজের আহ্বান",
        "রিজালুল ফজরে সন্তানকে পাঠানো",
        "জুমআর নামাজ ও তালীম",
        "সদাচরণ ও কুরআন/বই হাদিয়া",
        "অমুসলিম ভাইয়ের সাথে দ্বীনি পরিচয়"
    )

    val MOSQUE_MORNING_CHECKLIST: List<DawahChecklistOption> = listOf(
        DawahChecklistOption(
            id = "MORNING_SNACK",
            titleBn = "ফজরের পর বুট-মুড়ি / খেজুর বা নাশতা বিতরণ",
            subtitleBn = "শিশুদের উৎসাহ ধরে রাখতে হালকা নাস্তার আয়োজন",
            iconEmoji = "🥖"
        ),
        DawahChecklistOption(
            id = "MUKTAB_TALIM",
            titleBn = "১০ মিনিট মকতব / সূরা ও আদব তালীম",
            subtitleBn = "ছোট সূরা, দোয়া ও মা-বাবার প্রতি আচরণ শিক্ষা",
            iconEmoji = "📖"
        ),
        DawahChecklistOption(
            id = "BUDDY_CHECK",
            titleBn = "‘ফজরের সখা’ জুটি যাচাই",
            subtitleBn = "পাশের বাড়ির বন্ধুকে জাগিয়ে একসাথে মসজিদে আসা",
            iconEmoji = "🤝"
        ),
        DawahChecklistOption(
            id = "GUARDIAN_PING",
            titleBn = "অনুপস্থিত শিশুর অভিভাবককে খোঁজ নেওয়ার বার্তা",
            subtitleBn = "যেন কোনো শিশু অসুস্থ বা অবহেলায় বাদ না পড়ে",
            iconEmoji = "💌"
        )
    )

    val DAWAH_SCRIPTS: List<DawahScriptTemplate> = listOf(
        DawahScriptTemplate(
            id = "script_guardian_check",
            titleBn = "অভিভাবককে সন্তানের ফজরে না আসায় মিষ্টি খোঁজ বার্তা",
            tagBn = "রিজালুল ফজর · অভিভাবক",
            bodyBn = "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ। আমাদের মসজিদের রিজালুল ফজর উদ্যোগ থেকে বলছি। প্রিয় বন্ধু আজ ফজরের জামাতে আসতে পারেনি। আশা করি সে সুস্থ ও ভালো আছে। আগামীকাল ফজরে ইনশাআল্লাহ আবার তার অপেক্ষায় থাকব — জাযাকাল্লাহু খাইরান।"
        ),
        DawahScriptTemplate(
            id = "script_friend_prayer",
            titleBn = "বন্ধু বা সহকর্মীকে জামাতে / ফজরে ডাকার আন্তরিক কথা",
            tagBn = "ব্যক্তিগত দাওয়াহ · নামাজ",
            bodyBn = "আসসালামু আলাইকুম ভাই, অনেক দিন একসাথে বসে কথা হয় না। ভাবলাম কাল ফজরে বা আসরে মসজিদে নামাজটা একসাথে পড়ে একটু চা খাব — আপনার সাথে দেখা হলে মনটা ভালো লাগবে ইনশাআল্লাহ।"
        ),
        DawahScriptTemplate(
            id = "script_neighbor_invite",
            titleBn = "প্রতিবেশী অভিভাবককে ‘রিজালুল ফজর’ ক্যাম্পেইনে আমন্ত্রণ",
            tagBn = "মহল্লা ক্যাম্পেইন",
            bodyBn = "ভাই, আমাদের মসজিদে শিশুদের মোবাইল আসক্তি কমিয়ে ফজরের নামাজ ও আদব শেখাতে ‘রিজালুল ফজর’ শুরু হয়েছে — ফজরের পর হালকা নাশতা ও ৪০ দিন পূর্ণ করলে সুন্দর উপহারের ব্যবস্থা আছে। আপনার সন্তানকেও কাল ফজরে সাথে নিয়ে আসবেন নাকি?"
        ),
        DawahScriptTemplate(
            id = "script_hikmah_adab",
            titleBn = "দাওয়াতের কুরআনি মূলনীতি (সূরা আন-নাহল: ১২৫)",
            tagBn = "কুরআন ও আদব",
            bodyBn = "“আপন পালনকর্তার পথের প্রতি আহ্বান করুন প্রজ্ঞা (হিকমাহ) ও উত্তম উপদেশের মাধ্যমে এবং তাদের সাথে উত্তম পন্থায় আলোচনা করুন।” (সূরা আন-নাহল, ১৬:১২৫) — কঠোরতা বা ভর্ৎসনা নয়, হাসিমুখ ও ভালোবাসাই দাওয়াতের শক্তি।"
        )
    )

    fun shiftDateKey(dateKey: String, deltaDays: Int): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = BengaliFormat.dhakaTimeZone
            isLenient = false
        }
        val parsed = runCatching { sdf.parse(dateKey) }.getOrNull() ?: return BengaliFormat.todayDateKey()
        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            time = parsed
            add(Calendar.DAY_OF_YEAR, deltaDays)
        }
        return sdf.format(cal.time)
    }

    private val SHORT_MONTHS_BN = arrayOf(
        "জানু", "ফেব্রু", "মার্চ", "এপ্রি", "মে", "জুন",
        "জুলা", "আগ", "সেপ্টে", "অক্টো", "নভে", "ডিসে"
    )

    private val WEEKDAYS_BN = arrayOf(
        "", "রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি"
    )

    fun shortDateLabelBn(dateKey: String): String {
        val parts = dateKey.split("-")
        if (parts.size != 3) return dateKey
        val day = parts[2].toIntOrNull() ?: return dateKey
        return BengaliFormat.number(day)
    }

    fun formatShortDateBn(dateKey: String): String {
        val parts = dateKey.split("-")
        if (parts.size != 3) return dateKey
        val monthIdx = (parts[1].toIntOrNull() ?: 1) - 1
        val day = parts[2].toIntOrNull() ?: return dateKey
        val monthBn = SHORT_MONTHS_BN.getOrElse(monthIdx) { "" }
        return "${BengaliFormat.number(day)} $monthBn"
    }

    fun weekdayShortBn(dateKey: String): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = BengaliFormat.dhakaTimeZone
            isLenient = false
        }
        val parsed = runCatching { sdf.parse(dateKey) }.getOrNull() ?: return ""
        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply { time = parsed }
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        return WEEKDAYS_BN.getOrElse(dow) { "" }
    }

    internal fun daysBetween(startDateKey: String, endDateKey: String): Int {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = BengaliFormat.dhakaTimeZone
            isLenient = false
        }
        val start = runCatching { sdf.parse(startDateKey) }.getOrNull() ?: return 0
        val end = runCatching { sdf.parse(endDateKey) }.getOrNull() ?: return 0
        val diffMs = end.time - start.time
        return (diffMs / 86_400_000L).toInt()
    }

    fun milestoneBadgeForDays(consecutiveDays: Int, goalDays: Int): String {
        val safeGoal = goalDays.coerceAtLeast(1)
        return when {
            consecutiveDays >= safeGoal -> "ফজরের বীর · ৪০ দিন সম্পন্ন"
            consecutiveDays >= (safeGoal * 0.75f).toInt().coerceAtLeast(1) -> "চূড়ান্ত ধাপ"
            consecutiveDays >= (safeGoal * 0.50f).toInt().coerceAtLeast(1) -> "অর্ধেক অতিক্রম"
            consecutiveDays >= 10 -> "নিয়মিত ধারাবাহিক"
            else -> "ফজর সাথী"
        }
    }

    fun rankTierLabelBn(totalPresentDays: Int, streakDays: Int, goalDays: Int): String {
        val safeGoal = goalDays.coerceAtLeast(7)
        return when {
            streakDays >= safeGoal -> "ফজরের বীর"
            streakDays >= (safeGoal * 0.62f).toInt().coerceAtLeast(15) -> "আলোকিত প্রহরী"
            streakDays >= 10 || totalPresentDays >= 15 -> "নিয়মিত সাথী"
            streakDays >= 3 || totalPresentDays >= 3 -> "উদ্যমী মুসাফির"
            else -> "নবীন সাথী"
        }
    }

    /**
     * Computes complete authentic 40-day consecutive Fajr challenge analytics and chronological
     * day-by-day history for a member:
     * - PRESENT increments active consecutive streak.
     * - EXCUSED (sickness/travel) preserves the streak without incrementing or breaking it.
     * - ABSENT or any unlogged past day after joining breaks the consecutive streak (resets to 0),
     *   so the next PRESENT day restarts cleanly from Day 1, while historical totals and best streak
     *   remain intact for the interactive profile timeline.
     */
    fun computeMemberHistory(
        child: RijalulFajrChildEntity,
        attendanceRecords: List<RijalulFajrAttendanceEntity>,
        todayDateKey: String = BengaliFormat.todayDateKey(),
        calendarWindowDays: Int = 40
    ): RijalulFajrMemberHistory {
        val childRecords = attendanceRecords.filter { it.childId == child.id && it.dateKey <= todayDateKey }
        val statusByDate = childRecords.associate { it.dateKey to it.status }

        val safePrior = child.priorCompletedDays.coerceIn(0, 365)
        val loggedPresentCount = childRecords.count { it.status == ATTENDANCE_PRESENT }
        val presentCount = safePrior + loggedPresentCount
        val excusedCount = childRecords.count { it.status == ATTENDANCE_EXCUSED }
        val todayStatus = statusByDate[todayDateKey]

        val rawJoinKey = BengaliFormat.todayDateKey(child.createdAt)
        val joinDateKey = if (rawJoinKey > todayDateKey) todayDateKey else rawJoinKey
        val earliestRecordKey = childRecords.minOfOrNull { it.dateKey }
        val rawStartKey = if (earliestRecordKey != null && earliestRecordKey < joinDateKey) earliestRecordKey else joinDateKey
        val maxLookbackKey = shiftDateKey(todayDateKey, -180)
        val effectiveStartKey = if (rawStartKey < maxLookbackKey) maxLookbackKey else rawStartKey

        val spanDays = daysBetween(effectiveStartKey, todayDateKey).coerceIn(0, 180)
        var runningStreak = safePrior
        var bestStreak = safePrior
        var missedCount = 0
        var lastMissedDate: String? = null
        var streakResets = 0

        var activeRunStart: String? = if (safePrior > 0) effectiveStartKey else null
        var lastPresentDate: String? = if (safePrior > 0) effectiveStartKey else null

        val activeLogsByDate = linkedMapOf<String, RijalulFajrDayLog>()
        val streakRuns = mutableListOf<RijalulFajrStreakRun>()

        for (offset in 0..spanDays) {
            val dKey = shiftDateKey(effectiveStartKey, offset)
            val rawStatus = statusByDate[dKey]
            val log = when {
                rawStatus == ATTENDANCE_PRESENT -> {
                    runningStreak++
                    if (activeRunStart == null) activeRunStart = dKey
                    lastPresentDate = dKey
                    if (runningStreak > bestStreak) bestStreak = runningStreak
                    RijalulFajrDayLog(
                        dateKey = dKey,
                        dayNumberBn = shortDateLabelBn(dKey),
                        shortDateBn = formatShortDateBn(dKey),
                        weekdayBn = weekdayShortBn(dKey),
                        status = ATTENDANCE_PRESENT,
                        streakDayNumber = runningStreak,
                        brokeStreak = false
                    )
                }
                rawStatus == ATTENDANCE_EXCUSED -> {
                    RijalulFajrDayLog(
                        dateKey = dKey,
                        dayNumberBn = shortDateLabelBn(dKey),
                        shortDateBn = formatShortDateBn(dKey),
                        weekdayBn = weekdayShortBn(dKey),
                        status = ATTENDANCE_EXCUSED,
                        streakDayNumber = runningStreak,
                        brokeStreak = false
                    )
                }
                rawStatus == ATTENDANCE_ABSENT || (rawStatus == null && dKey < todayDateKey) -> {
                    val didBreak = runningStreak > 0
                    if (didBreak) {
                        streakRuns.add(
                            RijalulFajrStreakRun(
                                startDateKey = activeRunStart ?: dKey,
                                endDateKey = lastPresentDate ?: dKey,
                                lengthDays = runningStreak,
                                isCurrent = false,
                                brokenByDateKey = dKey
                            )
                        )
                        streakResets++
                    }
                    runningStreak = 0
                    activeRunStart = null
                    missedCount++
                    lastMissedDate = dKey
                    RijalulFajrDayLog(
                        dateKey = dKey,
                        dayNumberBn = shortDateLabelBn(dKey),
                        shortDateBn = formatShortDateBn(dKey),
                        weekdayBn = weekdayShortBn(dKey),
                        status = ATTENDANCE_ABSENT,
                        streakDayNumber = 0,
                        brokeStreak = didBreak
                    )
                }
                else -> {
                    // Today is pending (not yet marked): keep active streak intact until end of day
                    RijalulFajrDayLog(
                        dateKey = dKey,
                        dayNumberBn = shortDateLabelBn(dKey),
                        shortDateBn = formatShortDateBn(dKey),
                        weekdayBn = weekdayShortBn(dKey),
                        status = ATTENDANCE_PENDING,
                        streakDayNumber = runningStreak,
                        brokeStreak = false
                    )
                }
            }
            activeLogsByDate[dKey] = log
        }

        if (runningStreak > 0) {
            streakRuns.add(
                RijalulFajrStreakRun(
                    startDateKey = activeRunStart ?: effectiveStartKey,
                    endDateKey = lastPresentDate ?: todayDateKey,
                    lengthDays = runningStreak,
                    isCurrent = true,
                    brokenByDateKey = null
                )
            )
        }

        // Build full chronological window (at least calendarWindowDays, or full active history if longer)
        val safeWindow = calendarWindowDays.coerceIn(14, 90)
        val windowStartKey = shiftDateKey(todayDateKey, -(safeWindow - 1))
        val displayStartKey = if (effectiveStartKey < windowStartKey) effectiveStartKey else windowStartKey
        val displaySpan = daysBetween(displayStartKey, todayDateKey).coerceIn(0, 180)
        val chronologicalLogs = (0..displaySpan).map { offset ->
            val dKey = shiftDateKey(displayStartKey, offset)
            activeLogsByDate[dKey] ?: RijalulFajrDayLog(
                dateKey = dKey,
                dayNumberBn = shortDateLabelBn(dKey),
                shortDateBn = formatShortDateBn(dKey),
                weekdayBn = weekdayShortBn(dKey),
                status = ATTENDANCE_NOT_JOINED,
                streakDayNumber = 0,
                brokeStreak = false
            )
        }

        val safeGoal = child.goalDays.coerceIn(7, 365)
        val hasCompletedGoal = bestStreak >= safeGoal || runningStreak >= safeGoal
        val effectiveChallengeDays = if (hasCompletedGoal) safeGoal else runningStreak
        val fraction = (effectiveChallengeDays.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)
        val nearThreshold = (safeGoal * 0.75f).toInt().coerceAtLeast(1)

        val progress = RijalulFajrChildProgress(
            child = child,
            todayStatus = todayStatus,
            totalPresentDays = presentCount,
            excusedDays = excusedCount,
            currentStreakDays = runningStreak,
            goalDays = safeGoal,
            progressFraction = fraction,
            milestoneLabelBn = milestoneBadgeForDays(effectiveChallengeDays, safeGoal),
            isNearGoal = !hasCompletedGoal && runningStreak >= nearThreshold,
            hasCompletedGoal = hasCompletedGoal,
            priorCompletedDays = safePrior,
            rankPosition = 0,
            rankTierBn = rankTierLabelBn(presentCount, runningStreak, safeGoal),
            bestStreakDays = bestStreak,
            missedDaysCount = missedCount,
            lastMissedDateKey = lastMissedDate,
            streakResetCount = streakResets
        )
        return RijalulFajrMemberHistory(
            progress = progress,
            chronologicalLogs = chronologicalLogs,
            streakRuns = streakRuns.reversed()
        )
    }

    fun computeChildProgress(
        child: RijalulFajrChildEntity,
        attendanceRecords: List<RijalulFajrAttendanceEntity>,
        todayDateKey: String = BengaliFormat.todayDateKey()
    ): RijalulFajrChildProgress {
        return computeMemberHistory(child, attendanceRecords, todayDateKey).progress
    }

    /**
     * Sorts members by consecutive streak & consistency (regular attendees first, beginners below)
     * and assigns 1-based leaderboard rank positions.
     */
    fun rankChildrenProgress(list: List<RijalulFajrChildProgress>): List<RijalulFajrChildProgress> {
        val sorted = list.sortedWith(
            compareByDescending<RijalulFajrChildProgress> { it.currentStreakDays }
                .thenByDescending { it.bestStreakDays }
                .thenByDescending { it.totalPresentDays }
                .thenByDescending { if (it.todayStatus == ATTENDANCE_PRESENT) 1 else 0 }
                .thenBy { it.child.childName.lowercase(Locale.getDefault()) }
        )
        return sorted.mapIndexed { index, item ->
            item.copy(
                rankPosition = index + 1,
                rankTierBn = rankTierLabelBn(item.totalPresentDays, item.currentStreakDays, item.goalDays)
            )
        }
    }

    fun computeAttendanceHistory(
        attendanceRecords: List<RijalulFajrAttendanceEntity>,
        campaignId: String? = null,
        days: Int = 14,
        todayDateKey: String = BengaliFormat.todayDateKey()
    ): List<RijalulFajrDayTurnout> {
        val safeDays = days.coerceIn(7, 30)
        val scoped = if (campaignId.isNullOrBlank()) {
            attendanceRecords
        } else {
            attendanceRecords.filter { it.campaignId == campaignId }
        }
        val countByDate = scoped
            .filter { it.status == ATTENDANCE_PRESENT }
            .groupingBy { it.dateKey }
            .eachCount()

        return (safeDays - 1 downTo 0).map { daysAgo ->
            val dKey = shiftDateKey(todayDateKey, -daysAgo)
            RijalulFajrDayTurnout(
                dateKey = dKey,
                shortLabelBn = shortDateLabelBn(dKey),
                presentCount = countByDate[dKey] ?: 0
            )
        }
    }

    fun computeDawahSummary(
        contacts: List<DawahContactEntity>,
        dailyTarget: Int = 3,
        todayDateKey: String = BengaliFormat.todayDateKey()
    ): DawahDashboardSummary {
        val monthPrefix = todayDateKey.take(7)
        val todayCount = contacts.count {
            it.createdDateKey == todayDateKey || it.lastContactDateKey == todayDateKey
        }
        val monthCount = contacts.count {
            it.createdDateKey.startsWith(monthPrefix) || it.lastContactDateKey.startsWith(monthPrefix)
        }
        val dueFollowUps = contacts.count {
            it.stage != STAGE_REGULAR &&
                it.followUpDateKey.isNotBlank() &&
                it.followUpDateKey <= todayDateKey
        }
        val visitedOrRegular = contacts.count {
            it.stage == STAGE_VISITED_MOSQUE || it.stage == STAGE_REGULAR
        }
        val stageStats = STAGE_ORDER.map { stageId ->
            DawahStageStat(
                stageId = stageId,
                labelBn = stageLabelBn(stageId),
                count = contacts.count { it.stage == stageId }
            )
        }
        val totalTargets = contacts.sumOf { it.inviteTargetCount.coerceAtLeast(1) }
        val totalOutreach = contacts.sumOf { it.outreachCount.coerceAtLeast(1) }
        return DawahDashboardSummary(
            todayDawahCount = todayCount,
            monthDawahCount = monthCount,
            totalContactsCount = contacts.size,
            dueFollowUpsToday = dueFollowUps,
            visitedOrRegularCount = visitedOrRegular,
            stageStats = stageStats,
            dailyTarget = dailyTarget.coerceIn(1, 50),
            totalInviteTargets = totalTargets,
            totalOutreachCount = totalOutreach
        )
    }

    fun buildGuardianAbsenceMessage(
        childName: String,
        guardianNameAndArea: String,
        mosqueName: String
    ): String {
        val safeMosque = mosqueName.ifBlank { "আমাদের মসজিদ" }
        val guardianLine = if (guardianNameAndArea.isBlank()) "" else " (${guardianNameAndArea})"
        return "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ$guardianLine। $safeMosque-এর রিজালুল ফজর টিম থেকে বলছি — আমাদের প্রিয় $childName আজ ফজরের জামাতে আসতে পারেনি। আশা করি সে সুস্থ ও ভালো আছে। কাল ফজরে ইনশাআল্লাহ আবার তার অপেক্ষায় থাকব!"
    }

    fun buildHonorCertificateText(
        progress: RijalulFajrChildProgress,
        campaign: DawahCampaignEntity?
    ): String {
        val child = progress.child
        val mosque = campaign?.mosqueOrArea?.ifBlank { "মহল্লা মসজিদ" } ?: "মহল্লা মসজিদ"
        val remaining = (progress.goalDays - progress.totalPresentDays).coerceAtLeast(0)
        val milestoneMsg = if (remaining == 0) {
            "৪০+ ফজরের লক্ষ্য সফলভাবে পূর্ণ করে ‘ফজরের বীর’ উপাধি অর্জন করেছে!"
        } else {
            "মোট ${BengaliFormat.number(progress.totalPresentDays)} দিন ফজর জামাতে অংশ নিয়েছে (লক্ষ্যে পৌঁছাতে আর মাত্র ${BengaliFormat.number(remaining)} দিন বাকি)!"
        }
        return buildString {
            appendLine("بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ")
            appendLine("🏆 রিজালুল ফজর · কৃতিত্ব ও সম্মাননা সনদ")
            appendLine("নাম: ${child.childName} (${BengaliFormat.number(child.ageYears)} বছর)")
            appendLine("উদ্যোগ / মসজিদ: $mosque")
            appendLine("অর্জন: $milestoneMsg")
            appendLine("টানা ধারাবাহিকতা: ${BengaliFormat.number(progress.currentStreakDays)} দিন · অবস্থান: ${progress.milestoneLabelBn}")
            appendLine("— দ্বীনলিপি (Deenlipi)")
        }.trim()
    }
}
