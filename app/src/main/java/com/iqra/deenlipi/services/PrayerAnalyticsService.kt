package com.iqra.deenlipi.services

import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.PrayerRecordEntity
import com.iqra.deenlipi.data.SunnahRecordEntity
import java.util.Calendar

data class PrayerDefinition(
    val key: String,
    val nameBn: String,
    val nameEn: String,
    val rakatFard: Int
)

data class SunnahDefinition(
    val key: String,
    val nameBn: String,
    val nameEn: String,
    val rakat: Int,
    val descriptionBn: String
)

data class DayPrayerOverview(
    val dateKey: String,
    val completedCount: Int,
    val missedCount: Int,
    val qadaCount: Int,
    val unrecordedCount: Int,
    val jamaatCount: Int,
    val sunnahCount: Int,
    val allObligatoryCompleted: Boolean
)

data class WeeklyPrayerSummary(
    val totalObligatoryDays: Int, // usually 7
    val totalObligatoryPrayers: Int, // usually 35
    val completedCount: Int,
    val qadaCount: Int,
    val missedCount: Int,
    val jamaatCount: Int,
    val completionPercentage: Int,
    val jamaatPercentage: Int,
    val dailyOverviews: List<DayPrayerOverview>
)

data class MonthlyPrayerSummary(
    val yearMonth: String, // YYYY-MM
    val totalDays: Int,
    val totalPossiblePrayers: Int,
    val totalCompleted: Int,
    val totalQada: Int,
    val totalMissed: Int,
    val completionPercentage: Int,
    val fajrCompleted: Int,
    val dhuhrCompleted: Int,
    val asrCompleted: Int,
    val maghribCompleted: Int,
    val ishaCompleted: Int
)

object PrayerAnalyticsService {

    val OBLIGATORY_PRAYERS = listOf(
        PrayerDefinition("fajr", "ফজর", "Fajr", 2),
        PrayerDefinition("dhuhr", "যোহর", "Dhuhr", 4),
        PrayerDefinition("asr", "আসর", "Asr", 4),
        PrayerDefinition("maghrib", "মাগরিব", "Maghrib", 3),
        PrayerDefinition("isha", "ইশা", "Isha", 4)
    )

    val SUNNAH_PRAYERS = listOf(
        SunnahDefinition("fajr_sunnah", "ফজর সুন্নত", "Fajr Sunnah", 2, "ফরজের পূর্বে ২ রাকাত (সুন্নতে মুয়াক্কাদা)"),
        SunnahDefinition("dhuhr_sunnah_pre", "যোহর পূর্ববর্তী সুন্নত", "Dhuhr Pre-Sunnah", 4, "ফরজের পূর্বে ৪ রাকাত (সুন্নতে মুয়াক্কাদা)"),
        SunnahDefinition("dhuhr_sunnah_post", "যোহর পরবর্তী সুন্নত", "Dhuhr Post-Sunnah", 2, "ফরজের পরে ২ রাকাত (সুন্নতে মুয়াক্কাদা)"),
        SunnahDefinition("asr_sunnah", "আসর পূর্ববর্তী সুন্নত", "Asr Pre-Sunnah", 4, "ফরজের পূর্বে ৪ রাকাত (সুন্নতে গায়রে মুয়াক্কাদা)"),
        SunnahDefinition("maghrib_sunnah", "মাগরিব পরবর্তী সুন্নত", "Maghrib Post-Sunnah", 2, "ফরজের পরে ২ রাকাত (সুন্নতে মুয়াক্কাদা)"),
        SunnahDefinition("isha_sunnah", "ইশা পরবর্তী সুন্নত", "Isha Post-Sunnah", 2, "ফরজের পরে ২ রাকাত (সুন্নতে মুয়াক্কাদা)"),
        SunnahDefinition("witr", "বিতর", "Witr", 3, "ইশার পর ৩ রাকাত (ওয়াজিব)"),
        SunnahDefinition("tahajjud", "তাহাজ্জুদ", "Tahajjud", 2, "রাতের শেষ তৃতীয়াংশে নফল নামাজ"),
        SunnahDefinition("duha", "চাশত / সালাতুত দুহা", "Duha / Chasht", 2, "সূর্যোদয়ের পর নফল নামাজ")
    )

    fun calculateDayOverview(
        dateKey: String,
        records: List<PrayerRecordEntity>,
        sunnahRecords: List<SunnahRecordEntity>
    ): DayPrayerOverview {
        val dayRecords = records.filter { it.date == dateKey }
        var completed = 0
        var missed = 0
        var qada = 0
        var jamaat = 0

        OBLIGATORY_PRAYERS.forEach { def ->
            val rec = dayRecords.find { it.prayerKey == def.key }
            when (rec?.status) {
                "COMPLETED" -> {
                    completed++
                    if (rec.isJamaat) jamaat++
                }
                "MISSED" -> missed++
                "QADA" -> qada++
            }
        }

        val unrecorded = (5 - (completed + missed + qada)).coerceAtLeast(0)
        val sunnahCount = sunnahRecords.count { it.date == dateKey && it.completed }

        return DayPrayerOverview(
            dateKey = dateKey,
            completedCount = completed,
            missedCount = missed,
            qadaCount = qada,
            unrecordedCount = unrecorded,
            jamaatCount = jamaat,
            sunnahCount = sunnahCount,
            allObligatoryCompleted = completed == 5
        )
    }

    fun calculateWeeklySummary(
        baseMillis: Long = System.currentTimeMillis(),
        allRecords: List<PrayerRecordEntity>,
        allSunnahRecords: List<SunnahRecordEntity>
    ): WeeklyPrayerSummary {
        val dateKeys = BengaliFormat.lastNDates(7, baseMillis)
        val overviews = dateKeys.map { calculateDayOverview(it, allRecords, allSunnahRecords) }

        val totalPrayers = 7 * 5
        val completed = overviews.sumOf { it.completedCount }
        val qada = overviews.sumOf { it.qadaCount }
        val missed = overviews.sumOf { it.missedCount }
        val jamaat = overviews.sumOf { it.jamaatCount }

        val completionPercent = if (totalPrayers > 0) ((completed * 100) / totalPrayers) else 0
        val jamaatPercent = if (completed > 0) ((jamaat * 100) / completed) else 0

        return WeeklyPrayerSummary(
            totalObligatoryDays = 7,
            totalObligatoryPrayers = totalPrayers,
            completedCount = completed,
            qadaCount = qada,
            missedCount = missed,
            jamaatCount = jamaat,
            completionPercentage = completionPercent,
            jamaatPercentage = jamaatPercent,
            dailyOverviews = overviews
        )
    }

    fun calculateMonthlySummary(
        yearMonth: String, // e.g. "2026-11"
        allRecords: List<PrayerRecordEntity>
    ): MonthlyPrayerSummary {
        val monthRecords = allRecords.filter { it.date.startsWith(yearMonth) }
        val daysInMonth = getDaysInMonth(yearMonth)
        val totalPossible = daysInMonth * 5

        var totalCompleted = 0
        var totalQada = 0
        var totalMissed = 0
        var fajr = 0
        var dhuhr = 0
        var asr = 0
        var maghrib = 0
        var isha = 0

        monthRecords.forEach { rec ->
            when (rec.status) {
                "COMPLETED" -> {
                    totalCompleted++
                    when (rec.prayerKey) {
                        "fajr" -> fajr++
                        "dhuhr" -> dhuhr++
                        "asr" -> asr++
                        "maghrib" -> maghrib++
                        "isha" -> isha++
                    }
                }
                "QADA" -> totalQada++
                "MISSED" -> totalMissed++
            }
        }

        val percent = if (totalPossible > 0) ((totalCompleted * 100) / totalPossible) else 0

        return MonthlyPrayerSummary(
            yearMonth = yearMonth,
            totalDays = daysInMonth,
            totalPossiblePrayers = totalPossible,
            totalCompleted = totalCompleted,
            totalQada = totalQada,
            totalMissed = totalMissed,
            completionPercentage = percent,
            fajrCompleted = fajr,
            dhuhrCompleted = dhuhr,
            asrCompleted = asr,
            maghribCompleted = maghrib,
            ishaCompleted = isha
        )
    }

    fun getDaysInMonth(yearMonth: String): Int {
        val parts = yearMonth.split("-")
        if (parts.size != 2) return 30
        val year = parts[0].toIntOrNull() ?: 2026
        val month = parts[1].toIntOrNull() ?: 11
        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone)
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month - 1)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    /**
     * Returns the number of blank leading calendar cells (0 = Monday .. 6 = Sunday)
     * before Day 1 of [yearMonth] for a Monday-first ("সোম..রবি") calendar grid.
     */
    fun getLeadingEmptyDaysInMonth(yearMonth: String): Int {
        val parts = yearMonth.split("-")
        if (parts.size != 2) return 0
        val year = parts[0].toIntOrNull() ?: return 0
        val month = parts[1].toIntOrNull()?.coerceIn(1, 12) ?: return 0
        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
    }

    /**
     * Shifts a "yyyy-MM" string by [deltaMonths] using the Dhaka calendar timezone.
     */
    fun shiftYearMonth(yearMonth: String, deltaMonths: Int): String {
        val parts = yearMonth.split("-")
        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone)
        val year = parts.getOrNull(0)?.toIntOrNull() ?: cal.get(Calendar.YEAR)
        val month = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 12) ?: (cal.get(Calendar.MONTH) + 1)
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month - 1)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.add(Calendar.MONTH, deltaMonths)
        val outYear = cal.get(Calendar.YEAR).toString().padStart(4, '0')
        val outMonth = (cal.get(Calendar.MONTH) + 1).toString().padStart(2, '0')
        return "$outYear-$outMonth"
    }

    /**
     * Formats "yyyy-MM" into a readable Bengali month and year label (e.g., "নভেম্বর ২০২৬").
     */
    fun formatYearMonthBn(yearMonth: String): String {
        val parts = yearMonth.split("-")
        if (parts.size != 2) return yearMonth
        val yearStr = parts[0]
        val month = parts[1].toIntOrNull() ?: return yearMonth
        val monthNames = listOf(
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
        )
        val monthBn = monthNames.getOrNull(month - 1) ?: parts[1]
        val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        val yearBn = buildString(yearStr.length) {
            for (ch in yearStr) {
                if (ch in '0'..'9') append(bengaliDigits[ch - '0']) else append(ch)
            }
        }
        return "$monthBn $yearBn"
    }
}

