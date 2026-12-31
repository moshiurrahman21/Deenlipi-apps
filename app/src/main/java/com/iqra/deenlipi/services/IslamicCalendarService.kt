package com.iqra.deenlipi.services

import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AppSettingsEntity
import java.util.Calendar
import java.util.Locale

data class BengaliDateInfo(
    val year: Int,
    val month: Int, // 1..12 (1=বৈশাখ .. 12=চৈত্র)
    val day: Int,
    val monthNameBn: String,
    val formattedBn: String,
    val seasonBn: String = ""
)

data class IslamicCalendarDayInfo(
    val dateKey: String,
    val gregorianYear: Int,
    val gregorianMonth: Int, // 1..12
    val gregorianDay: Int,
    val gregorianFormattedBn: String,
    val dayOfWeekBn: String,
    val hijri: HijriDateInfo,
    val bengali: BengaliDateInfo,
    val isToday: Boolean,
    val arabicWeekdayBn: String = ""
)

enum class PrayerTimelineCategory(val titleBn: String) {
    FARD("ফরজ নামাজের ওয়াক্ত"),
    NAFL("নফল ইবাদতের উপযুক্ত সময়"),
    FORBIDDEN("নিষিদ্ধ নামাজের সময়")
}

data class PrayerTimelineSlot(
    val key: String,
    val nameBn: String,
    val timeLabelBn: String,
    val rangeLabelBn: String,
    val category: PrayerTimelineCategory,
    val startEpochMillis: Long,
    val endEpochMillis: Long,
    val isActiveNow: Boolean,
    val isPassed: Boolean,
    val isNext: Boolean,
    val fiqhNoteBn: String = ""
)

data class CompleteDayPrayerTimeline(
    val calendarDay: IslamicCalendarDayInfo,
    val locationLabelBn: String,
    val methodNameBn: String,
    val asrJuristicNameBn: String,
    val currentWaqtNameBn: String,
    val isCurrentlyForbidden: Boolean,
    val sunriseTimeBn12: String,
    val sunsetTimeBn12: String,
    val fardPrayers: List<PrayerTimelineSlot>,
    val naflTimes: List<PrayerTimelineSlot>,
    val forbiddenTimes: List<PrayerTimelineSlot>
)

/**
 * Pure offline Islamic & Bengali Calendar + 3-Category Prayer Timeline engine.
 *
 * Standards:
 * - Hijri: Kuwaiti/Tabular Islamic calendar with user crescent-sighting adjustment (-2..+2 days).
 * - Bengali (বঙ্গাব্দ): Official Revised Bangla Academy Calendar (Bangladesh) where 1 Boishakh = 14 April.
 * - Forbidden prayer times: Sahih Muslim (831, Uqbah ibn Amir RA):
 *   1) Sunrise until sun rises ~1 spear height (~15 mins post-sunrise).
 *   2) Solar zenith / Istiwa (exact midday, ~10 mins before Dhuhr).
 *   3) Sunset yellowing window (~15 mins before sunset; excluding that day's Asr Fard).
 */
object IslamicCalendarService {

    const val FORBIDDEN_TIMES_REFERENCE_BN =
        "সূত্র: সহীহ মুসলিম, হাদিস: ৮৩১ (উকবা ইবনে আমির রা. — সূর্যোদয়, ঠিক মধ্যাহ্ন ও সূর্যাস্তের সময় নামাজ নিষিদ্ধ)"

    const val HIJRI_MOON_SIGHTING_NOTE_BN =
        "জ্যোতির্বিজ্ঞানভিত্তিক হিসাব — স্থানীয় চাঁদ দেখার ওপর নির্ভর করে তারিখ ±১ দিন ভিন্ন হতে পারে; প্রয়োজনে নিচে সমন্বয় করুন।"

    private val bengaliMonthNames = listOf(
        "বৈশাখ",
        "জ্যৈষ্ঠ",
        "আষাঢ়",
        "শ্রাবণ",
        "ভাদ্র",
        "আশ্বিন",
        "কার্তিক",
        "অগ্রহায়ণ",
        "পৌষ",
        "মাঘ",
        "ফাল্গুন",
        "চৈত্র"
    )

    private val gregorianMonthNamesBn = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    fun gregorianMonthNameBn(month1To12: Int): String =
        gregorianMonthNamesBn.getOrElse(month1To12 - 1) { "" }

    fun isGregorianLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    /**
     * Converts a Gregorian date to the official Revised Bangladesh Bangla Academy Calendar (বঙ্গাব্দ).
     * Month lengths: Boishakh..Ashwin = 31 days (6 months), Kartik..Magh = 30 days (4 months),
     * Falgun = 29 days (30 in leap year), Choitro = 30 days.
     * Pohela Boishakh always falls on April 14.
     */
    fun gregorianToBengali(gYear: Int, gMonth: Int, gDay: Int): BengaliDateInfo {
        val tz = BengaliFormat.dhakaTimeZone
        val targetCal = Calendar.getInstance(tz).apply {
            set(gYear, gMonth - 1, gDay, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val boishakhYear = if (gMonth > 4 || (gMonth == 4 && gDay >= 14)) gYear else gYear - 1
        val pohelaCal = Calendar.getInstance(tz).apply {
            set(boishakhYear, Calendar.APRIL, 14, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val bengaliYear = boishakhYear - 593
        var daysSincePohela = ((targetCal.timeInMillis - pohelaCal.timeInMillis) / 86_400_000L).toInt()
        if (daysSincePohela < 0) daysSincePohela = 0

        // Falgun falls in February/March of (boishakhYear + 1)
        val falgunDays = if (isGregorianLeapYear(boishakhYear + 1)) 30 else 29
        val monthLengths = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, falgunDays, 30)

        var bMonth = 1
        var remaining = daysSincePohela
        for (i in monthLengths.indices) {
            if (remaining < monthLengths[i]) {
                bMonth = i + 1
                break
            }
            remaining -= monthLengths[i]
            if (i == monthLengths.lastIndex) {
                bMonth = 12
                remaining = monthLengths[i] - 1
            }
        }
        val bDay = remaining + 1
        val monthName = bengaliMonthNames.getOrElse(bMonth - 1) { "বৈশাখ" }
        val season = when (bMonth) {
            1, 2 -> "গ্রীষ্মকাল"
            3, 4 -> "বর্ষাকাল"
            5, 6 -> "শরৎকাল"
            7, 8 -> "হেমন্তকাল"
            9, 10 -> "শীতকাল"
            else -> "বসন্তকাল"
        }
        val formatted = "${BengaliFormat.number(bDay)} $monthName, ${BengaliFormat.number(bengaliYear)} বঙ্গাব্দ"
        return BengaliDateInfo(
            year = bengaliYear,
            month = bMonth,
            day = bDay,
            monthNameBn = monthName,
            formattedBn = formatted,
            seasonBn = season
        )
    }

    private fun arabicWeekdayBn(cal: Calendar): String = when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.SUNDAY -> "ইয়াওমুল আহাদ"
        Calendar.MONDAY -> "ইয়াওমুল ইছনাইন"
        Calendar.TUESDAY -> "ইয়াওমুছ ছুলাছা"
        Calendar.WEDNESDAY -> "ইয়াওমুল আরবিআ"
        Calendar.THURSDAY -> "ইয়াওমুল খামীস"
        Calendar.FRIDAY -> "ইয়াওমুল জুমুআহ"
        Calendar.SATURDAY -> "ইয়াওমুস সাবত"
        else -> ""
    }

    fun getCalendarDayInfo(
        targetMillis: Long,
        hijriDayOffset: Int = 0,
        nowMillis: Long = System.currentTimeMillis()
    ): IslamicCalendarDayInfo {
        val tz = BengaliFormat.dhakaTimeZone
        val cal = Calendar.getInstance(tz).apply { timeInMillis = targetMillis }
        val gYear = cal.get(Calendar.YEAR)
        val gMonth = cal.get(Calendar.MONTH) + 1
        val gDay = cal.get(Calendar.DAY_OF_MONTH)
        val dateKey = String.format(Locale.US, "%04d-%02d-%02d", gYear, gMonth, gDay)
        val todayKey = BengaliFormat.todayDateKey(nowMillis)

        val hijri = RamadanService.computeRamadanCalendarInfo(targetMillis, hijriDayOffset)
        val bengali = gregorianToBengali(gYear, gMonth, gDay)

        return IslamicCalendarDayInfo(
            dateKey = dateKey,
            gregorianYear = gYear,
            gregorianMonth = gMonth,
            gregorianDay = gDay,
            gregorianFormattedBn = BengaliFormat.formatReadableDateBn(dateKey),
            dayOfWeekBn = BengaliFormat.dayOfWeekBn(cal),
            hijri = hijri,
            bengali = bengali,
            isToday = dateKey == todayKey,
            arabicWeekdayBn = arabicWeekdayBn(cal)
        )
    }

    /**
     * Generates all days for a Gregorian month (1..12) with Hijri & Bengali dates for the Monthly Calendar grid.
     */
    fun computeMonthDays(
        year: Int,
        month1To12: Int,
        hijriDayOffset: Int = 0,
        nowMillis: Long = System.currentTimeMillis()
    ): List<IslamicCalendarDayInfo> {
        val tz = BengaliFormat.dhakaTimeZone
        val cal = Calendar.getInstance(tz).apply {
            set(year, month1To12 - 1, 1, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (1..maxDay).map { day ->
            cal.set(Calendar.DAY_OF_MONTH, day)
            getCalendarDayInfo(cal.timeInMillis, hijriDayOffset, nowMillis)
        }
    }

    /**
     * Returns 0-based weekday offset for the 1st day of the month where Saturday = 0 .. Friday = 6
     * (standard Bangladesh calendar grid: শনি, রবি, সোম, মঙ্গল, বুধ, বৃহঃ, শুক্র).
     */
    fun firstDaySaturdayOffset(year: Int, month1To12: Int): Int {
        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(year, month1To12 - 1, 1, 12, 0, 0)
        }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> 0
            Calendar.SUNDAY -> 1
            Calendar.MONDAY -> 2
            Calendar.TUESDAY -> 3
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 5
            Calendar.FRIDAY -> 6
            else -> 0
        }
    }

    /**
     * Computes the complete 3-category daily prayer timeline (Fard, Nafl, Forbidden) for any date.
     */
    fun computeCompleteDayTimeline(
        targetDayMillis: Long,
        settings: AppSettingsEntity,
        nowMillis: Long = System.currentTimeMillis()
    ): CompleteDayPrayerTimeline {
        val resolved = PrayerTimesService.resolveLocation(settings)
        val tz = resolved.timeZone
        val method = CalculationMethodOption.fromId(settings.calculationMethod)
        val asrJuristic = AsrJuristicOption.fromId(settings.asrMethod)

        val dayInfo = getCalendarDayInfo(targetDayMillis, settings.ramadanHijriDayOffset, nowMillis)
        val epochs = PrayerTimesService.computeDayPrayerEpochs(targetDayMillis, settings)
        val nextDayEpochs = PrayerTimesService.computeDayPrayerEpochs(targetDayMillis + 86_400_000L, settings)

        fun fmt(epoch: Long, key: String? = null): String {
            val c = Calendar.getInstance(tz).apply { timeInMillis = epoch }
            val t24 = String.format(Locale.US, "%02d:%02d", c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))
            return BengaliFormat.formatTime24ToBn12(t24, key)
        }

        // Core astronomical boundaries
        val fajrStart = epochs.fajr
        val sunrise = epochs.sunrise
        val sunriseForbiddenEnd = sunrise + 15 * 60_000L      // ~15 min after sunrise
        val ishraqStart = sunrise + 15 * 60_000L              // Starts immediately after sunrise makruh window
        val ishraqEnd = sunrise + 45 * 60_000L
        val dhuhrStart = epochs.dhuhr
        val zawalForbiddenStart = dhuhrStart - 10 * 60_000L   // ~10 min before Dhuhr (solar zenith / Istiwa)
        val chashtStart = ishraqEnd                           // Duha / Chasht prime window until Zawal
        val chashtEnd = zawalForbiddenStart
        val asrStart = epochs.asr
        val sunset = epochs.maghrib - 1 * 60_000L             // Maghrib adds +1m safety precaution past sunset
        val sunsetForbiddenStart = sunset - 15 * 60_000L      // ~15 min before sunset (yellowing sun)
        val maghribStart = epochs.maghrib
        val ishaStart = epochs.isha
        val nextFajr = nextDayEpochs.fajr
        val nightDuration = (nextFajr - maghribStart).coerceAtLeast(1L)
        val tahajjudStart = maghribStart + (nightDuration * 2L / 3L)
        val tahajjudEnd = nextFajr

        val isToday = dayInfo.isToday

        val rawFard = listOf(
            Triple("fajr", "ফজর", Pair(fajrStart, sunrise)),
            Triple("dhuhr", "যোহর", Pair(dhuhrStart, asrStart)),
            Triple("asr", "আসর", Pair(asrStart, sunset)),
            Triple("maghrib", "মাগরিব", Pair(maghribStart, ishaStart)),
            Triple("isha", "ইশা", Pair(ishaStart, nextFajr))
        )
        val nextFardKey = if (isToday) rawFard.firstOrNull { it.third.first > nowMillis }?.first else null

        val fardSlots = rawFard.map { (key, name, bounds) ->
            val (start, end) = bounds
            PrayerTimelineSlot(
                key = key,
                nameBn = name,
                timeLabelBn = fmt(start, key),
                rangeLabelBn = "${fmt(start, key)} – ${fmt(end, key)}",
                category = PrayerTimelineCategory.FARD,
                startEpochMillis = start,
                endEpochMillis = end,
                isActiveNow = isToday && nowMillis in start until end,
                isPassed = isToday && nowMillis >= end,
                isNext = key == nextFardKey
            )
        }

        val naflSlots = listOf(
            PrayerTimelineSlot(
                key = "ishraq",
                nameBn = "ইশরাক",
                timeLabelBn = fmt(ishraqStart, "ishraq"),
                rangeLabelBn = "${fmt(ishraqStart, "ishraq")} – ${fmt(ishraqEnd, "ishraq")}",
                category = PrayerTimelineCategory.NAFL,
                startEpochMillis = ishraqStart,
                endEpochMillis = ishraqEnd,
                isActiveNow = isToday && nowMillis in ishraqStart until ishraqEnd,
                isPassed = isToday && nowMillis >= ishraqEnd,
                isNext = false,
                fiqhNoteBn = "সূর্যোদয়ের প্রায় ১৫ মিনিট পর থেকে ২ বা ৪ রাকাত নফল (তিরমিযী: ৫৮৬)"
            ),
            PrayerTimelineSlot(
                key = "chasht",
                nameBn = "চাশত / দুহা",
                timeLabelBn = fmt(chashtStart, "chasht"),
                rangeLabelBn = "${fmt(chashtStart, "chasht")} – ${fmt(chashtEnd, "dhuhr")}",
                category = PrayerTimelineCategory.NAFL,
                startEpochMillis = chashtStart,
                endEpochMillis = chashtEnd,
                isActiveNow = isToday && nowMillis in chashtStart until chashtEnd,
                isPassed = isToday && nowMillis >= chashtEnd,
                isNext = false,
                fiqhNoteBn = "সূর্য উত্তপ্ত হওয়া থেকে জাওয়ালের পূর্ব পর্যন্ত ২ থেকে ৮ রাকাত (সহীহ মুসলিম: ৭২০)"
            ),
            PrayerTimelineSlot(
                key = "tahajjud",
                nameBn = "তাহাজ্জুদ",
                timeLabelBn = fmt(tahajjudStart, "tahajjud"),
                rangeLabelBn = "${fmt(tahajjudStart, "tahajjud")} – ${fmt(tahajjudEnd, "fajr")}",
                category = PrayerTimelineCategory.NAFL,
                startEpochMillis = tahajjudStart,
                endEpochMillis = tahajjudEnd,
                isActiveNow = isToday && nowMillis in tahajjudStart until tahajjudEnd,
                isPassed = false,
                isNext = false,
                fiqhNoteBn = "রাতের শেষ তৃতীয়াংশ থেকে ফজর শুরুর আগ পর্যন্ত (সহীহ বুখারী: ১১৪৫)"
            )
        )

        val forbiddenSlots = listOf(
            PrayerTimelineSlot(
                key = "forbidden_sunrise",
                nameBn = "সূর্যোদয়ের নিষিদ্ধ সময়",
                timeLabelBn = "${fmt(sunrise, "sunrise")} – ${fmt(sunriseForbiddenEnd, "ishraq")}",
                rangeLabelBn = "${fmt(sunrise, "sunrise")} – ${fmt(sunriseForbiddenEnd, "ishraq")}",
                category = PrayerTimelineCategory.FORBIDDEN,
                startEpochMillis = sunrise,
                endEpochMillis = sunriseForbiddenEnd,
                isActiveNow = isToday && nowMillis in sunrise until sunriseForbiddenEnd,
                isPassed = isToday && nowMillis >= sunriseForbiddenEnd,
                isNext = false,
                fiqhNoteBn = "সূর্য উদিত হয়ে এক বর্শা পরিমাণ উপরে ওঠা পর্যন্ত সকল নামাজ নিষিদ্ধ।"
            ),
            PrayerTimelineSlot(
                key = "forbidden_zawal",
                nameBn = "ঠিক মধ্যাহ্ন (জাওয়াল)",
                timeLabelBn = "${fmt(zawalForbiddenStart, "dhuhr")} – ${fmt(dhuhrStart, "dhuhr")}",
                rangeLabelBn = "${fmt(zawalForbiddenStart, "dhuhr")} – ${fmt(dhuhrStart, "dhuhr")}",
                category = PrayerTimelineCategory.FORBIDDEN,
                startEpochMillis = zawalForbiddenStart,
                endEpochMillis = dhuhrStart,
                isActiveNow = isToday && nowMillis in zawalForbiddenStart until dhuhrStart,
                isPassed = isToday && nowMillis >= dhuhrStart,
                isNext = false,
                fiqhNoteBn = "সূর্য ঠিক মধ্যাকাশে স্থির থাকাকালীন নামাজ পড়া নিষিদ্ধ।"
            ),
            PrayerTimelineSlot(
                key = "forbidden_sunset",
                nameBn = "সূর্যাস্তের নিষিদ্ধ সময়",
                timeLabelBn = "${fmt(sunsetForbiddenStart, "asr")} – ${fmt(sunset, "maghrib")}",
                rangeLabelBn = "${fmt(sunsetForbiddenStart, "asr")} – ${fmt(sunset, "maghrib")}",
                category = PrayerTimelineCategory.FORBIDDEN,
                startEpochMillis = sunsetForbiddenStart,
                endEpochMillis = sunset,
                isActiveNow = isToday && nowMillis in sunsetForbiddenStart until sunset,
                isPassed = isToday && nowMillis >= sunset,
                isNext = false,
                fiqhNoteBn = "সূর্য হলুদ হয়ে অস্ত যাওয়া পর্যন্ত নিষিদ্ধ (তবে ঐ দিনের আসরের ফরজ আদায় করা যাবে)।"
            )
        )

        val activeForbidden = forbiddenSlots.firstOrNull { it.isActiveNow }
        val activeFard = fardSlots.firstOrNull { it.isActiveNow }
        val activeNafl = naflSlots.firstOrNull { it.isActiveNow }

        val currentWaqtName = when {
            !isToday -> "নির্বাচিত দিনের সময়সূচি"
            activeForbidden != null -> "নিষিদ্ধ সময় (${activeForbidden.nameBn.removeSuffix(" নিষিদ্ধ সময়")})"
            activeFard != null -> "${activeFard.nameBn} ওয়াক্ত চলছে"
            activeNafl != null -> "${activeNafl.nameBn} (নফল সময়)"
            nowMillis < fajrStart -> "রাতের শেষ অংশ / তাহাজ্জুদ"
            else -> "ইশা / রাতের ওয়াক্ত"
        }

        return CompleteDayPrayerTimeline(
            calendarDay = dayInfo,
            locationLabelBn = resolved.displayNameBn,
            methodNameBn = method.nameBn,
            asrJuristicNameBn = asrJuristic.nameBn,
            currentWaqtNameBn = currentWaqtName,
            isCurrentlyForbidden = activeForbidden != null,
            sunriseTimeBn12 = fmt(sunrise, "sunrise"),
            sunsetTimeBn12 = fmt(sunset, "maghrib"),
            fardPrayers = fardSlots,
            naflTimes = naflSlots,
            forbiddenTimes = forbiddenSlots
        )
    }
}
