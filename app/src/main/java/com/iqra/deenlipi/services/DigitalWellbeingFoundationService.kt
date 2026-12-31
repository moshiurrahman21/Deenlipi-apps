package com.iqra.deenlipi.services

import android.app.Activity
import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AppSettingsEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class RawAppUsageRecord(
    val packageName: String,
    val appName: String,
    val dateKey: String,
    val foregroundMillis: Long
)

data class AppUsageSummary(
    val packageName: String,
    val appName: String,
    val foregroundMillis: Long,
    val shareFraction: Float
)

data class WellbeingDailyPoint(
    val dateKey: String,
    val dayShortBn: String,
    val totalMillis: Long
)

data class WellbeingPeriodReport(
    val daysCount: Int,
    val totalMillis: Long,
    val dailyAverageMillis: Long,
    val activeDaysCount: Int,
    val distinctAppsCount: Int,
    val topApps: List<AppUsageSummary>,
    val dailyPoints: List<WellbeingDailyPoint>,
    val previousPeriodTotalMillis: Long?,
    val comparisonDeltaPercent: Int?,
    val hasSufficientComparisonData: Boolean
)

data class DigitalWellbeingDashboardState(
    val isFeatureEnabled: Boolean,
    val hasUsagePermission: Boolean,
    val isDataAvailable: Boolean,
    val todayReport: WellbeingPeriodReport,
    val weeklyReport: WellbeingPeriodReport,
    val monthlyReport: WellbeingPeriodReport,
    val dailyLimitMinutes: Int,
    val isDailyLimitReached: Boolean,
    val isLimitBannerDismissedToday: Boolean,
    val dataLimitationNoteBn: String,
    val privacyGuaranteeBn: String,
    val activeTimeZoneId: String
)

data class DigitalWellbeingFoundationStatus(
    val hasSystemUsagePermission: Boolean,
    val statusLabelBn: String,
    val privacyGuaranteeBn: String,
    val foundationScopeNoteBn: String
)

/**
 * Pure Digital Wellbeing usage analytics engine.
 * Works entirely from local UsageStats records with strict empty-state honesty
 * and device local timezone consistency.
 */
object DigitalWellbeingAnalytics {

    val PRESET_LIMIT_MINUTES = listOf(120, 180, 240)
    const val MIN_LIMIT_MINUTES = 15
    const val MAX_LIMIT_MINUTES = 720

    fun validateDailyLimitMinutes(minutes: Int): Result<Int> {
        return when {
            minutes < MIN_LIMIT_MINUTES -> Result.failure(
                IllegalArgumentException("দৈনিক ব্যবহারের লক্ষ্য কমপক্ষে ১৫ মিনিট হতে হবে।")
            )
            minutes > MAX_LIMIT_MINUTES -> Result.failure(
                IllegalArgumentException("দৈনিক ব্যবহারের লক্ষ্য সর্বোচ্চ ১২ ঘণ্টা (৭২০ মিনিট)।")
            )
            else -> Result.success(minutes)
        }
    }

    fun formatDurationBn(millis: Long): String {
        val safeSeconds = (millis.coerceAtLeast(0L) / 1000L).toInt()
        return FocusTimerEngine.formatDurationFromSecondsBn(safeSeconds)
    }

    fun buildPeriodReport(
        records: List<RawAppUsageRecord>,
        endDateKey: String,
        daysCount: Int,
        timeZone: TimeZone = TimeZone.getDefault()
    ): WellbeingPeriodReport {
        val datePairs = FocusAnalyticsService.lastNDatesFromDateKey(endDateKey, daysCount, timeZone)
        val allowedDates = datePairs.map { it.first }.toSet()

        val currentRecords = records.filter {
            it.foregroundMillis > 0L && it.dateKey in allowedDates
        }
        val byDate = currentRecords.groupBy { it.dateKey }
        val dailyPoints = datePairs.map { (key, dayShort) ->
            val dayTotal = byDate[key].orEmpty().sumOf { it.foregroundMillis.coerceAtLeast(0L) }
            WellbeingDailyPoint(dateKey = key, dayShortBn = dayShort, totalMillis = dayTotal)
        }

        val totalMillis = currentRecords.sumOf { it.foregroundMillis.coerceAtLeast(0L) }
        val activeDaysCount = dailyPoints.count { it.totalMillis > 0L }
        val dailyAverageMillis = if (activeDaysCount > 0) totalMillis / activeDaysCount else 0L

        val appGrouped = currentRecords
            .groupBy { it.packageName }
            .map { (pkg, entries) ->
                val sum = entries.sumOf { it.foregroundMillis.coerceAtLeast(0L) }
                val label = entries.firstOrNull { it.appName.isNotBlank() }?.appName
                    ?: extractReadableAppName(pkg)
                AppUsageSummary(
                    packageName = pkg,
                    appName = label,
                    foregroundMillis = sum,
                    shareFraction = if (totalMillis > 0L) (sum.toFloat() / totalMillis.toFloat()).coerceIn(0f, 1f) else 0f
                )
            }
            .filter { it.foregroundMillis >= 1_000L }
            .sortedByDescending { it.foregroundMillis }

        // Compute previous window comparison ONLY if previous window actually has sufficient data
        val prevDates = computePreviousWindowDateKeys(endDateKey, daysCount, timeZone)
        val prevRecords = records.filter { it.foregroundMillis > 0L && it.dateKey in prevDates }
        val prevTotalMillis = prevRecords.sumOf { it.foregroundMillis.coerceAtLeast(0L) }
        val hasSufficientComparison = prevTotalMillis > 0L && totalMillis > 0L
        val deltaPercent = if (hasSufficientComparison) {
            (((totalMillis - prevTotalMillis).toDouble() / prevTotalMillis.toDouble()) * 100.0).toInt()
        } else {
            null
        }

        return WellbeingPeriodReport(
            daysCount = daysCount,
            totalMillis = totalMillis,
            dailyAverageMillis = dailyAverageMillis,
            activeDaysCount = activeDaysCount,
            distinctAppsCount = appGrouped.size,
            topApps = appGrouped,
            dailyPoints = dailyPoints,
            previousPeriodTotalMillis = if (hasSufficientComparison) prevTotalMillis else null,
            comparisonDeltaPercent = deltaPercent,
            hasSufficientComparisonData = hasSufficientComparison
        )
    }

    private fun computePreviousWindowDateKeys(
        endDateKey: String,
        daysCount: Int,
        timeZone: TimeZone
    ): Set<String> {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { this.timeZone = timeZone }
        val baseDate = runCatching { sdf.parse(endDateKey) }.getOrNull() ?: return emptySet()
        return ((2 * daysCount - 1) downTo daysCount).map { offset ->
            val cal = Calendar.getInstance(timeZone).apply {
                time = baseDate
                add(Calendar.DAY_OF_YEAR, -offset)
            }
            sdf.format(cal.time)
        }.toSet()
    }

    fun extractReadableAppName(packageName: String): String {
        val knownNames = mapOf(
            "com.whatsapp" to "WhatsApp",
            "com.google.android.youtube" to "YouTube",
            "com.facebook.katana" to "Facebook",
            "com.facebook.orca" to "Messenger",
            "com.instagram.android" to "Instagram",
            "com.android.chrome" to "Chrome",
            "org.telegram.messenger" to "Telegram",
            "com.zhiliaoapp.musically" to "TikTok",
            "com.twitter.android" to "X (Twitter)",
            "com.google.android.gm" to "Gmail"
        )
        knownNames[packageName]?.let { return it }
        val last = packageName.substringAfterLast('.').ifBlank { packageName }
        return last.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString() }
    }
}

/**
 * Permission-aware, privacy-first Digital Wellbeing service using Android UsageStatsManager.
 *
 * Strict privacy rules:
 * - Zero silent collection when disabled or unpermitted.
 * - Usage statistics remain 100% local on device and are never uploaded or logged.
 * - Never claims to block other apps or spy on private app contents.
 */
object DigitalWellbeingFoundationService {

    const val PRIVACY_GUARANTEE_BN =
        "দ্বীনলিপি আপনার অনুমতি ছাড়া কোনো অ্যাপ ব্যবহারের তথ্য সংগ্রহ করে না। সমস্ত Usage ডেটা কেবল আপনার ফোনের ভেতরেই স্থানীয়ভাবে হিসাব করা হয় — কখনো সার্ভারে বা ক্লাউডে পাঠানো হয় না।"

    const val DATA_LIMITATION_NOTE_BN =
        "সীমাবদ্ধতা: অ্যান্ড্রয়েডের UsageStats সিস্টেম প্রদত্ত আনুমানিক হিসাব দেয়; স্ক্রিন লক, ব্যাকগ্রাউন্ড সিস্টেম প্রসেস ও ডিভাইস ভেদে সামান্য পার্থক্য হতে পারে। দ্বীনলিপি কোনো অন্য অ্যাপ ব্লক বা ফোর্স-স্টপ করে না।"

    @Suppress("DEPRECATION")
    fun hasUsageStatsAccess(context: Context): Boolean {
        return try {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                appOps.unsafeCheckOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            } else {
                appOps.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            }
            mode == AppOpsManager.MODE_ALLOWED
        } catch (_: Throwable) {
            false
        }
    }

    fun inspectFoundationStatus(context: Context): DigitalWellbeingFoundationStatus {
        val granted = hasUsageStatsAccess(context)
        return DigitalWellbeingFoundationStatus(
            hasSystemUsagePermission = granted,
            statusLabelBn = if (granted) {
                "সিস্টেম Usage Access অনুমতি সক্রিয়"
            } else {
                "বাহ্যিক অ্যাপ ব্যবহারের অনুমতি দেওয়া হয়নি"
            },
            privacyGuaranteeBn = PRIVACY_GUARANTEE_BN,
            foundationScopeNoteBn = DATA_LIMITATION_NOTE_BN
        )
    }

    fun openUsageAccessSettings(context: Context): Result<Unit> {
        val addNewTask = context !is Activity
        val packageUri = Uri.parse("package:${context.packageName}")
        val candidates = listOf(
            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply { data = packageUri },
            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        for (intent in candidates) {
            if (addNewTask) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val handled = runCatching {
                context.packageManager?.let { intent.resolveActivity(it) } != null
            }.getOrDefault(false)
            if (handled) {
                return runCatching {
                    context.startActivity(intent)
                }
            }
        }
        return Result.failure(IllegalStateException("এই ডিভাইসে Usage Access সেটিংস স্ক্রিন খোলা যায়নি।"))
    }

    fun createSoundOrDndSettingsIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_SOUND_SETTINGS)
        } else {
            Intent(Settings.ACTION_SETTINGS)
        }
    }

    fun emptyDashboardState(
        settings: AppSettingsEntity = AppSettingsEntity(),
        hasPermission: Boolean = false,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): DigitalWellbeingDashboardState {
        val todayKey = FocusAnalyticsService.localDateKey(nowMillis, timeZone)
        return DigitalWellbeingDashboardState(
            isFeatureEnabled = settings.wellbeingEnabled,
            hasUsagePermission = hasPermission,
            isDataAvailable = false,
            todayReport = DigitalWellbeingAnalytics.buildPeriodReport(emptyList(), todayKey, 1, timeZone),
            weeklyReport = DigitalWellbeingAnalytics.buildPeriodReport(emptyList(), todayKey, 7, timeZone),
            monthlyReport = DigitalWellbeingAnalytics.buildPeriodReport(emptyList(), todayKey, 30, timeZone),
            dailyLimitMinutes = settings.wellbeingDailyLimitMinutes,
            isDailyLimitReached = false,
            isLimitBannerDismissedToday = settings.wellbeingBannerDismissedDate == todayKey,
            dataLimitationNoteBn = DATA_LIMITATION_NOTE_BN,
            privacyGuaranteeBn = PRIVACY_GUARANTEE_BN,
            activeTimeZoneId = timeZone.id
        )
    }

    fun loadDashboardState(
        context: Context,
        settings: AppSettingsEntity,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): DigitalWellbeingDashboardState {
        val todayKey = FocusAnalyticsService.localDateKey(nowMillis, timeZone)
        val hasPerm = hasUsageStatsAccess(context)
        val featureEnabled = settings.wellbeingEnabled

        if (!featureEnabled || !hasPerm) {
            return emptyDashboardState(settings, hasPerm, nowMillis, timeZone)
        }

        val queryResult = queryLocalUsageRecords(
            context = context,
            daysLookback = 60,
            nowMillis = nowMillis,
            timeZone = timeZone
        )
        val records = queryResult.getOrDefault(emptyList())
        val todayReport = DigitalWellbeingAnalytics.buildPeriodReport(records, todayKey, 1, timeZone)
        val weeklyReport = DigitalWellbeingAnalytics.buildPeriodReport(records, todayKey, 7, timeZone)
        val monthlyReport = DigitalWellbeingAnalytics.buildPeriodReport(records, todayKey, 30, timeZone)

        val limitMs = settings.wellbeingDailyLimitMinutes.coerceAtLeast(15) * 60_000L
        val limitReached = todayReport.totalMillis >= limitMs && todayReport.totalMillis > 0L

        return DigitalWellbeingDashboardState(
            isFeatureEnabled = true,
            hasUsagePermission = true,
            isDataAvailable = queryResult.isSuccess && records.isNotEmpty(),
            todayReport = todayReport,
            weeklyReport = weeklyReport,
            monthlyReport = monthlyReport,
            dailyLimitMinutes = settings.wellbeingDailyLimitMinutes,
            isDailyLimitReached = limitReached,
            isLimitBannerDismissedToday = settings.wellbeingBannerDismissedDate == todayKey,
            dataLimitationNoteBn = DATA_LIMITATION_NOTE_BN,
            privacyGuaranteeBn = PRIVACY_GUARANTEE_BN,
            activeTimeZoneId = timeZone.id
        )
    }

    /**
     * Queries local Android UsageStatsManager for up to [daysLookback] days.
     * Uses exact event boundaries first for local-timezone accuracy, with daily bucket fallback.
     */
    fun queryLocalUsageRecords(
        context: Context,
        daysLookback: Int = 60,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Result<List<RawAppUsageRecord>> {
        if (!hasUsageStatsAccess(context)) {
            return Result.failure(SecurityException("Usage Access অনুমতি নেই"))
        }
        return try {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
                ?: return Result.failure(IllegalStateException("এই ডিভাইসে UsageStatsManager উপলব্ধ নয়"))

            val calStart = Calendar.getInstance(timeZone).apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.DAY_OF_YEAR, -(daysLookback - 1))
            }
            val startMillis = calStart.timeInMillis

            val dailyMap = mutableMapOf<Pair<String, String>, Long>()
            val labelCache = mutableMapOf<String, String>()

            fun resolveLabel(pkg: String): String = labelCache.getOrPut(pkg) {
                runCatching {
                    val pm = context.packageManager
                    val appInfo = pm.getApplicationInfo(pkg, 0)
                    pm.getApplicationLabel(appInfo).toString()
                }.getOrDefault(DigitalWellbeingAnalytics.extractReadableAppName(pkg))
            }

            // 1. Aggregate via UsageEvents when available for accurate local-midnight splitting
            val events = usm.queryEvents(startMillis, nowMillis)
            if (events != null) {
                val activeStartByPkg = mutableMapOf<String, Long>()
                val event = UsageEvents.Event()
                val resumedType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    UsageEvents.Event.ACTIVITY_RESUMED
                } else {
                    @Suppress("DEPRECATION")
                    UsageEvents.Event.MOVE_TO_FOREGROUND
                }
                val pausedType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    UsageEvents.Event.ACTIVITY_PAUSED
                } else {
                    @Suppress("DEPRECATION")
                    UsageEvents.Event.MOVE_TO_BACKGROUND
                }

                while (events.hasNextEvent()) {
                    events.getNextEvent(event)
                    val pkg = event.packageName ?: continue
                    val ts = event.timeStamp
                    when (event.eventType) {
                        resumedType -> {
                            activeStartByPkg[pkg] = ts
                        }
                        pausedType, UsageEvents.Event.ACTIVITY_STOPPED -> {
                            val openedAt = activeStartByPkg.remove(pkg)
                            if (openedAt != null && ts > openedAt) {
                                addIntervalAcrossLocalDays(
                                    pkg = pkg,
                                    startMs = openedAt,
                                    endMs = ts,
                                    timeZone = timeZone,
                                    target = dailyMap
                                )
                            }
                        }
                        UsageEvents.Event.SCREEN_NON_INTERACTIVE -> {
                            // Close all currently open foreground sessions on screen off
                            activeStartByPkg.entries.forEach { (openPkg, openTs) ->
                                if (ts > openTs) {
                                    addIntervalAcrossLocalDays(openPkg, openTs, ts, timeZone, dailyMap)
                                }
                            }
                            activeStartByPkg.clear()
                        }
                    }
                }
            }

            // 2. Fallback / supplement via daily intervals for older days where raw events rolled off (~7-10 days on Android)
            val earliestEventWindowCal = Calendar.getInstance(timeZone).apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, -7)
            }
            val eventDatesPresent = dailyMap.keys.map { it.second }.toSet()
            val statsList = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startMillis, nowMillis)
            if (statsList != null) {
                for (stat in statsList) {
                    val fgMs = stat.totalTimeInForeground
                    if (fgMs < 1_000L || stat.packageName.isNullOrBlank()) continue
                    val midTs = if (stat.firstTimeStamp > 0L && stat.lastTimeStamp >= stat.firstTimeStamp) {
                        (stat.firstTimeStamp + stat.lastTimeStamp) / 2L
                    } else {
                        stat.lastTimeUsed
                    }
                    if (midTs <= 0L) continue
                    val dateKey = FocusAnalyticsService.localDateKey(midTs, timeZone)
                    val isRecentEventDay = dateKey in eventDatesPresent || midTs >= earliestEventWindowCal.timeInMillis
                    if (!isRecentEventDay || dateKey !in eventDatesPresent) {
                        val mapKey = stat.packageName to dateKey
                        val existing = dailyMap[mapKey] ?: 0L
                        if (fgMs > existing) {
                            dailyMap[mapKey] = fgMs
                        }
                    }
                }
            }

            val result = dailyMap.entries
                .filter { it.value >= 1_000L }
                .map { (key, ms) ->
                    RawAppUsageRecord(
                        packageName = key.first,
                        appName = resolveLabel(key.first),
                        dateKey = key.second,
                        foregroundMillis = ms
                    )
                }
            Result.success(result)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    internal fun addIntervalAcrossLocalDays(
        pkg: String,
        startMs: Long,
        endMs: Long,
        timeZone: TimeZone,
        target: MutableMap<Pair<String, String>, Long>
    ) {
        if (endMs <= startMs) return
        // Clip pathological missing-pause gaps > 8 hours cleanly
        val safeEnd = minOf(endMs, startMs + 8 * 3600_000L)
        var cursor = startMs
        while (cursor < safeEnd) {
            val dateKey = FocusAnalyticsService.localDateKey(cursor, timeZone)
            val nextMidnight = Calendar.getInstance(timeZone).apply {
                timeInMillis = cursor
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.DAY_OF_YEAR, 1)
            }.timeInMillis
            val segmentEnd = minOf(safeEnd, nextMidnight)
            val delta = (segmentEnd - cursor).coerceAtLeast(0L)
            if (delta > 0L) {
                val k = pkg to dateKey
                target[k] = (target[k] ?: 0L) + delta
            }
            cursor = segmentEnd
        }
    }
}
