package com.iqra.deenlipi.services

import com.iqra.deenlipi.data.QuranDailyAyahProgressEntity
import java.util.TimeZone

data class QuranDailyProgressSummary(
    val dateKey: String,
    val targetAyahs: Int,
    val completedAyahs: Int,
    val remainingAyahs: Int,
    val progressFraction: Float,
    val isTargetMet: Boolean
)

data class QuranWeeklyDayProgress(
    val dateKey: String,
    val dayShortBn: String,
    val ayahsReadCount: Int
)

/**
 * Pure calculator for verified daily & weekly Quran Ayah reading progress.
 *
 * Strictly separates reading progress ("READING") from memorization progress ("MEMORIZATION")
 * and prevents double-counting when revisiting or scrolling past the same Ayah in a day.
 */
object QuranProgressService {

    const val PROGRESS_TYPE_READING = "READING"
    const val PROGRESS_TYPE_MEMORIZATION = "MEMORIZATION"

    fun buildEntryId(
        dateKey: String,
        surahNumber: Int,
        ayahNumber: Int,
        progressType: String = PROGRESS_TYPE_READING
    ): String = "${dateKey}_${surahNumber}_${ayahNumber}_$progressType"

    fun calculateDailySummary(
        entries: List<QuranDailyAyahProgressEntity>,
        dailyTargetAyahs: Int,
        todayDateKey: String = FocusAnalyticsService.localDateKey(System.currentTimeMillis())
    ): QuranDailyProgressSummary {
        val safeTarget = dailyTargetAyahs.coerceAtLeast(1)
        val completed = entries
            .asSequence()
            .filter { it.progressType == PROGRESS_TYPE_READING && it.dateKey == todayDateKey }
            .distinctBy { it.surahNumber to it.ayahNumber }
            .count()
        val remaining = (safeTarget - completed).coerceAtLeast(0)
        val progress = (completed.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)
        return QuranDailyProgressSummary(
            dateKey = todayDateKey,
            targetAyahs = safeTarget,
            completedAyahs = completed,
            remainingAyahs = remaining,
            progressFraction = progress,
            isTargetMet = completed >= safeTarget
        )
    }

    fun calculateWeeklyProgress(
        entries: List<QuranDailyAyahProgressEntity>,
        todayDateKey: String = FocusAnalyticsService.localDateKey(System.currentTimeMillis()),
        timeZone: TimeZone = TimeZone.getDefault()
    ): List<QuranWeeklyDayProgress> {
        val dates = FocusAnalyticsService.lastNDatesFromDateKey(todayDateKey, 7, timeZone)
        val readingByDate = entries
            .filter { it.progressType == PROGRESS_TYPE_READING }
            .groupBy { it.dateKey }
        return dates.map { (key, dayShort) ->
            val uniqueCount = readingByDate[key]
                .orEmpty()
                .distinctBy { it.surahNumber to it.ayahNumber }
                .count()
            QuranWeeklyDayProgress(
                dateKey = key,
                dayShortBn = dayShort,
                ayahsReadCount = uniqueCount
            )
        }
    }

    fun todayReadAyahsForSurah(
        entries: List<QuranDailyAyahProgressEntity>,
        surahNumber: Int,
        todayDateKey: String = FocusAnalyticsService.localDateKey(System.currentTimeMillis())
    ): Set<Int> {
        return entries
            .asSequence()
            .filter {
                it.progressType == PROGRESS_TYPE_READING &&
                    it.dateKey == todayDateKey &&
                    it.surahNumber == surahNumber
            }
            .map { it.ayahNumber }
            .toSet()
    }
}

