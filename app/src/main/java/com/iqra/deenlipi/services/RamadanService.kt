package com.iqra.deenlipi.services

import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.QuranDailyAyahProgressEntity
import com.iqra.deenlipi.data.QuranGoalEntity
import com.iqra.deenlipi.data.RamadanDayLogEntity
import java.util.Calendar
import java.util.Locale

enum class RamadanCountdownPhase(val titleBn: String) {
    BEFORE_SEHRI("সেহরির শেষ সময় বাকি"),
    FASTING_TO_IFTAR("ইফতারের বাকি"),
    AFTER_IFTAR_TO_TOMORROW_SEHRI("আগামীকালের সেহরির বাকি")
}

data class HijriDateInfo(
    val hijriYear: Int,
    val hijriMonth: Int,
    val hijriDay: Int,
    val monthNameBn: String,
    val isRamadanMonth: Boolean,
    val ramadanDay: Int?,
    val isLastTenNights: Boolean,
    val isOddNightQadrCandidate: Boolean,
    val formattedBn: String,
    val monthNameAr: String = "",
    val arabicYearFormatted: String = "${BengaliFormat.arabicNumber(hijriYear)} هـ",
    val arabicDateFormatted: String = ""
)

data class RamadanScheduleSummary(
    val locationLabelBn: String,
    val sehriEndsTimeBn12: String,
    val sehriCautionTimeBn12: String,
    val iftarTimeBn12: String,
    val tomorrowSehriTimeBn12: String,
    val todayFajrEpoch: Long,
    val todayMaghribEpoch: Long,
    val tomorrowFajrEpoch: Long,
    val phase: RamadanCountdownPhase,
    val targetEpochMillis: Long,
    val countdownSeconds: Long,
    val countdownTextBn: String,
    val fastingProgressFraction: Float
)

data class RamadanDaySchedule(
    val ramadanDay: Int, // 1..30
    val dateKey: String, // "YYYY-MM-DD" in Asia/Dhaka
    val englishDateFormattedBn: String, // e.g. "১৮ ফেব্রুয়ারি, ২০২৬"
    val dayOfWeekBn: String, // e.g. "বুধবার"
    val sehriEndsTimeBn12: String, // e.g. "ভোর ৫:০৪"
    val sehriCautionTimeBn12: String, // e.g. "ভোর ৪:৫৯" (সতর্কতামূলক ৫ মিনিট পূর্বে)
    val iftarTimeBn12: String, // e.g. "সন্ধ্যা ৫:৫৮"
    val fajrEpoch: Long,
    val maghribEpoch: Long,
    val isToday: Boolean,
    val isPassed: Boolean,
    val isLastTenNights: Boolean,
    val isOddNightCandidate: Boolean
)

data class RamadanDuaOrGuidance(
    val id: String,
    val titleBn: String,
    val arabicText: String,
    val pronunciationBn: String,
    val meaningOrNoteBn: String,
    val referenceBn: String,
    val hadithGradingBn: String
)

data class UpcomingRamadanCountdown(
    val daysRemaining: Int,
    val targetHijriYear: Int,
    val expectedStartDateKey: String,
    val expectedStartFormattedBn: String,
    val isCurrentlyRamadan: Boolean,
    val currentRamadanDay: Int?
)

data class RamadanOverallStats(
    val totalFastedDays: Int = 0,
    val totalSehriCount: Int = 0,
    val totalIftarDuaCount: Int = 0,
    val totalTaraweehSessions: Int = 0,
    val totalTaraweehRakat: Int = 0,
    val totalTahajjudNights: Int = 0,
    val totalCharityDays: Int = 0,
    val totalJuzCompleted: Int = 0,
    val khatamProgressFraction: Float = 0f,
    val recommendedDailyAyahsForKhatam: Int = 200
)

/**
 * Pure domain service for Ramadan astronomical Sehri/Iftar schedules,
 * crescent-sighting-adjustable Hijri calendar info, 30-Juz Khatam calculations,
 * and primary-source verified Ramadan Adhkar/Hadith guidance.
 */
object RamadanService {

    const val RAMADAN_SEHRI_ADVISORY_BN =
        "ফজরের ওয়াক্ত শুরুর সময়ই সেহরির শেষ সময়। সতর্কতামূলকভাবে ফজরের আজানের অন্তত ৫-১০ মিনিট আগে খাবার শেষ করা উত্তম; চূড়ান্ত নিশ্চিতের জন্য স্থানীয় মসজিদের সময়সূচি অনুসরণ করুন।"

    const val RAMADAN_TRACKING_DISCLAIMER_BN =
        "রমজান ট্র্যাকার কেবল নিজের ইবাদত, রোজা ও কুরআন খতমের ব্যক্তিগত শৃঙ্খলা সহজ করার সহায়ক ব্যবস্থা। কোনো ইবাদতের সওয়াব বা কবুল হওয়া একমাত্র আল্লাহ তাআলার নিকট।"

    // Standardized Hijri month names in Bengali (consistent primary transliteration; Jumada al-Akhirah standardized)
    private val hijriMonthNamesBn = listOf(
        "মুহাররম",
        "সফর",
        "রবিউল আউয়াল",
        "রবিউল আখির",
        "জুমাদাল উলা",
        "জুমাদাল আখিরাহ",
        "রজব",
        "শাবান",
        "রমজান",
        "শাওয়াল",
        "জিলকদ",
        "জিলহজ"
    )

    private val hijriMonthNamesAr = listOf(
        "مُحَرَّم",
        "صَفَر",
        "رَبِيعُ الأَوَّل",
        "رَبِيعُ الآخِر",
        "جُمَادَى الأُولَى",
        "جُمَادَى الآخِرَة",
        "رَجَب",
        "شَعْبَان",
        "رَمَضَان",
        "شَوَّال",
        "ذُو الْقَعْدَة",
        "ذُو الْحِجَّة"
    )

    /**
     * Verified primary-source references for Ramadan worship.
     * Note: Deliberately avoids any unverified or fabricated verbal Niyyah formula.
     */
    val verifiedRamadanGuidance: List<RamadanDuaOrGuidance> = listOf(
        RamadanDuaOrGuidance(
            id = "iftar_dua",
            titleBn = "ইফতারের পর সুন্নাহ দোয়া",
            arabicText = "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ",
            pronunciationBn = "যাহাবায যামাউ ওয়াবতাল্লাতিল উরূকু, ওয়া ছাবাতাল আজরু ইন শা-আল্লাহ।",
            meaningOrNoteBn = "পিপাসা দূর হয়েছে, শিরা-উপশিরা সিক্ত হয়েছে এবং ইন শা-আল্লাহ প্রতিদান স্থির হয়েছে।",
            referenceBn = "সুনান আবূ দাঊদ, হাদিস: ২৩৫৭",
            hadithGradingBn = "হাসান (শাইখ আলবানী — সহীহ আবূ দাঊদ: ২০৬৬)"
        ),
        RamadanDuaOrGuidance(
            id = "laylatul_qadr_dua",
            titleBn = "লাইলাতুল কদরের বিশেষ দোয়া",
            arabicText = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
            pronunciationBn = "আল্লাহুম্মা ইন্নাকা আফুউউন তুহিব্বুল আফওয়া ফা’ফু আন্নী।",
            meaningOrNoteBn = "হে আল্লাহ! নিশ্চয়ই আপনি ক্ষমাশীল, ক্ষমা করতে ভালোবাসেন; অতএব আমাকে ক্ষমা করে দিন।",
            referenceBn = "জামে আত-তিরমিযী, হাদিস: ৩৫১৩; সুনান ইবনে মাজাহ: ৩৮৫০",
            hadithGradingBn = "সহীহ (শাইখ আলবানী ও ইমাম তিরমিযী)"
        ),
        RamadanDuaOrGuidance(
            id = "sahoor_blessing",
            titleBn = "সাহরীর সুন্নাহ ও বরকত",
            arabicText = "تَسَحَّرُوا فَإِنَّ فِي السَّحُورِ بَرَكَةً",
            pronunciationBn = "তাসাহ্হারূ ফা-ইন্না ফিস-সাহূরি বারাকাহ।",
            meaningOrNoteBn = "তোমরা সাহরী খাও, কারণ সাহরীতে বরকত রয়েছে।",
            referenceBn = "সহীহ আল-বুখারী, হাদিস: ১৯২৩; সহীহ মুসলিম, হাদিস: ১০৯৫",
            hadithGradingBn = "সহীহ (মুত্তাফাকুন আলাইহি)"
        ),
        RamadanDuaOrGuidance(
            id = "niyyah_principle",
            titleBn = "রোজার নিয়্যত (অন্তরের সংকল্প)",
            arabicText = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ",
            pronunciationBn = "ইন্নামাল আ’মালু বিন-নিয়্যাত।",
            meaningOrNoteBn = "সকল আমল নিয়্যতের ওপর নির্ভরশীল। ফজরের আগে রোজা রাখার দৃঢ় অন্তরের সংকল্পই যথেষ্ট; হাদিসে মুখে পড়া নির্দিষ্ট কোনো আরবি নিয়্যত-বাক্য নির্ধারিত নেই।",
            referenceBn = "সহীহ আল-বুখারী, হাদিস: ১; সহীহ মুসলিম, হাদিস: ১৯০৭",
            hadithGradingBn = "সহীহ (মুত্তাফাকুন আলাইহি)"
        )
    )

    fun computeRamadanCalendarInfo(
        nowMillis: Long,
        hijriDayOffset: Int = 0
    ): HijriDateInfo {
        val safeOffset = hijriDayOffset.coerceIn(-2, 2)
        val adjustedMillis = nowMillis + (safeOffset * 86_400_000L)
        val resolvedTz = BengaliFormat.dhakaTimeZone
        val cal = Calendar.getInstance(resolvedTz).apply { timeInMillis = adjustedMillis }
        val gYear = cal.get(Calendar.YEAR)
        val gMonth = cal.get(Calendar.MONTH) + 1
        val gDay = cal.get(Calendar.DAY_OF_MONTH)

        val (hYear, hMonth, hDay) = gregorianToHijri(gYear, gMonth, gDay)
        val monthName = hijriMonthNamesBn.getOrElse(hMonth - 1) { "" }
        val monthNameAr = hijriMonthNamesAr.getOrElse(hMonth - 1) { "" }
        val isRamadan = hMonth == 9
        val ramadanDay = if (isRamadan) hDay.coerceIn(1, 30) else null
        val isLastTen = ramadanDay != null && ramadanDay >= 21
        val isOddNight = ramadanDay != null && ramadanDay in setOf(21, 23, 25, 27, 29)
        val formattedBn = "${BengaliFormat.number(hDay)} $monthName, ${BengaliFormat.number(hYear)} হিজরি"
        val arabicYearFormatted = "${BengaliFormat.arabicNumber(hYear)} هـ"
        val arabicDateFormatted = "${BengaliFormat.arabicNumber(hDay)} $monthNameAr $arabicYearFormatted"

        return HijriDateInfo(
            hijriYear = hYear,
            hijriMonth = hMonth,
            hijriDay = hDay,
            monthNameBn = monthName,
            isRamadanMonth = isRamadan,
            ramadanDay = ramadanDay,
            isLastTenNights = isLastTen,
            isOddNightQadrCandidate = isOddNight,
            formattedBn = formattedBn,
            monthNameAr = monthNameAr,
            arabicYearFormatted = arabicYearFormatted,
            arabicDateFormatted = arabicDateFormatted
        )
    }

    fun computeScheduleSummary(
        nowMillis: Long,
        settings: AppSettingsEntity
    ): RamadanScheduleSummary {
        val resolved = PrayerTimesService.resolveLocation(settings)
        val todayEpochs = PrayerTimesService.computeDayPrayerEpochs(nowMillis, settings)
        val tomorrowEpochs = PrayerTimesService.computeDayPrayerEpochs(nowMillis + 86_400_000L, settings)

        val todayFajr = todayEpochs.fajr
        val todayMaghrib = todayEpochs.maghrib
        val tomorrowFajr = tomorrowEpochs.fajr

        val phase = when {
            nowMillis < todayFajr -> RamadanCountdownPhase.BEFORE_SEHRI
            nowMillis < todayMaghrib -> RamadanCountdownPhase.FASTING_TO_IFTAR
            else -> RamadanCountdownPhase.AFTER_IFTAR_TO_TOMORROW_SEHRI
        }

        val targetEpoch = when (phase) {
            RamadanCountdownPhase.BEFORE_SEHRI -> todayFajr
            RamadanCountdownPhase.FASTING_TO_IFTAR -> todayMaghrib
            RamadanCountdownPhase.AFTER_IFTAR_TO_TOMORROW_SEHRI -> tomorrowFajr
        }

        val countdownSec = ((targetEpoch - nowMillis) / 1000L).coerceAtLeast(0L)
        val fastingSpan = (todayMaghrib - todayFajr).coerceAtLeast(1L)
        val fastingProgress = when {
            nowMillis < todayFajr -> 0f
            nowMillis >= todayMaghrib -> 1f
            else -> ((nowMillis - todayFajr).toFloat() / fastingSpan.toFloat()).coerceIn(0f, 1f)
        }

        // Advisory caution time: 5 minutes prior to calculated Fajr start
        val sehriCautionEpoch = todayFajr - (5L * 60_000L)

        fun formatEpoch12Bn(epochMillis: Long, prayerKey: String? = null): String {
            val cal = Calendar.getInstance(resolved.timeZone).apply { timeInMillis = epochMillis }
            val time24 = String.format(
                Locale.US,
                "%02d:%02d",
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE)
            )
            return BengaliFormat.formatTime24ToBn12(time24, prayerKey)
        }

        return RamadanScheduleSummary(
            locationLabelBn = resolved.displayNameBn,
            sehriEndsTimeBn12 = formatEpoch12Bn(todayFajr, "sehri"),
            sehriCautionTimeBn12 = formatEpoch12Bn(sehriCautionEpoch, "sehri"),
            iftarTimeBn12 = formatEpoch12Bn(todayMaghrib, "iftar"),
            tomorrowSehriTimeBn12 = formatEpoch12Bn(tomorrowFajr, "sehri"),
            todayFajrEpoch = todayFajr,
            todayMaghribEpoch = todayMaghrib,
            tomorrowFajrEpoch = tomorrowFajr,
            phase = phase,
            targetEpochMillis = targetEpoch,
            countdownSeconds = countdownSec,
            countdownTextBn = BengaliFormat.formatCountdownBn(countdownSec),
            fastingProgressFraction = fastingProgress
        )
    }

    fun computeOverallStats(
        logs: List<RamadanDayLogEntity>,
        quranGoal: QuranGoalEntity?,
        quranDailyAyahProgress: List<QuranDailyAyahProgressEntity>
    ): RamadanOverallStats {
        val totalJuz = logs.sumOf { it.quranJuzCompleted.coerceIn(0, 30) }.coerceIn(0, 30)
        val targetDays = (quranGoal?.khatamTargetDays ?: 30).coerceIn(1, 365)
        // Total Ayahs in Al-Quran = 6236
        val recommendedAyahsPerDay = ((6236 + targetDays - 1) / targetDays).coerceAtLeast(1)
        val readingProgressCount = quranDailyAyahProgress.size
        val ayahFraction = (readingProgressCount.toFloat() / 6236f).coerceIn(0f, 1f)
        val juzFraction = (totalJuz.toFloat() / 30f).coerceIn(0f, 1f)

        return RamadanOverallStats(
            totalFastedDays = logs.count { it.fastingCompleted },
            totalSehriCount = logs.count { it.sehriHad },
            totalIftarDuaCount = logs.count { it.iftarSupplicated },
            totalTaraweehSessions = logs.count { it.taraweehRakat > 0 },
            totalTaraweehRakat = logs.sumOf { it.taraweehRakat.coerceAtLeast(0) },
            totalTahajjudNights = logs.count { it.tahajjudDone },
            totalCharityDays = logs.count { it.charityDone },
            totalJuzCompleted = totalJuz,
            khatamProgressFraction = maxOf(juzFraction, ayahFraction),
            recommendedDailyAyahsForKhatam = recommendedAyahsPerDay
        )
    }

    /**
     * Finds the start date (Day 1) of the current or nearest upcoming Ramadan.
     */
    fun findRamadanStartDate(
        nowMillis: Long,
        hijriDayOffset: Int = 0
    ): Calendar {
        val tz = BengaliFormat.dhakaTimeZone
        val todayCal = Calendar.getInstance(tz).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val currentInfo = computeRamadanCalendarInfo(todayCal.timeInMillis, hijriDayOffset)
        if (currentInfo.isRamadanMonth && currentInfo.ramadanDay != null) {
            val startCal = todayCal.clone() as Calendar
            startCal.add(Calendar.DAY_OF_YEAR, -(currentInfo.ramadanDay - 1))
            return startCal
        }

        val targetHYear = if (currentInfo.hijriMonth < 9) currentInfo.hijriYear else currentInfo.hijriYear + 1
        val searchOffsets = (0..365) + (-1 downTo -365)

        for (offset in searchOffsets) {
            val testCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
            val info = computeRamadanCalendarInfo(testCal.timeInMillis, hijriDayOffset)
            if (info.hijriYear == targetHYear && info.hijriMonth == 9 && info.hijriDay == 1) {
                return testCal
            }
        }

        for (offset in searchOffsets) {
            val testCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
            val info = computeRamadanCalendarInfo(testCal.timeInMillis, hijriDayOffset)
            if (info.hijriMonth == 9 && info.hijriDay == 1) {
                return testCal
            }
        }

        return todayCal
    }

    /**
     * Computes live days remaining until the upcoming 1st Ramadan (with crescent offset support),
     * or returns day-in-Ramadan status if Ramadan is currently active.
     */
    fun computeUpcomingRamadanCountdown(
        nowMillis: Long = System.currentTimeMillis(),
        hijriDayOffset: Int = 0
    ): UpcomingRamadanCountdown {
        val currentInfo = computeRamadanCalendarInfo(nowMillis, hijriDayOffset)
        val tz = BengaliFormat.dhakaTimeZone
        val todayCal = Calendar.getInstance(tz).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startCal = findRamadanStartDate(nowMillis, hijriDayOffset)
        val startKey = String.format(
            Locale.US,
            "%04d-%02d-%02d",
            startCal.get(Calendar.YEAR),
            startCal.get(Calendar.MONTH) + 1,
            startCal.get(Calendar.DAY_OF_MONTH)
        )
        val startFormatted = BengaliFormat.formatReadableDateBn(startKey)

        if (currentInfo.isRamadanMonth && currentInfo.ramadanDay != null) {
            return UpcomingRamadanCountdown(
                daysRemaining = 0,
                targetHijriYear = currentInfo.hijriYear,
                expectedStartDateKey = startKey,
                expectedStartFormattedBn = startFormatted,
                isCurrentlyRamadan = true,
                currentRamadanDay = currentInfo.ramadanDay
            )
        }

        val startInfo = computeRamadanCalendarInfo(startCal.timeInMillis, hijriDayOffset)
        val diffMillis = (startCal.timeInMillis - todayCal.timeInMillis).coerceAtLeast(0L)
        val daysRemaining = ((diffMillis + 43_200_000L) / 86_400_000L).toInt().coerceAtLeast(1)

        return UpcomingRamadanCountdown(
            daysRemaining = daysRemaining,
            targetHijriYear = startInfo.hijriYear,
            expectedStartDateKey = startKey,
            expectedStartFormattedBn = startFormatted,
            isCurrentlyRamadan = false,
            currentRamadanDay = null
        )
    }

    /**
     * Builds a shareable 1080x1080 InspirationQuote displaying the live Upcoming Ramadan Countdown.
     */
    fun createRamadanCountdownQuote(
        countdown: UpcomingRamadanCountdown,
        districtNameBn: String,
        todayHijriFormattedBn: String
    ): InspirationQuote {
        return if (countdown.isCurrentlyRamadan) {
            val dayNo = countdown.currentRamadanDay ?: 1
            InspirationQuote(
                id = "ramadan_countdown_0",
                arabicText = "شَهْرُ رَمَضَانَ الَّذِي أُنزِلَ فِيهِ الْقُرْآنُ",
                bengaliText = "পবিত্র মাহে রমজানের আজ ${BengaliFormat.number(dayNo)}-তম দিন চলছে।\nইবাদত, কুরআন ও দোয়ায় মুখরিত হোক প্রতিটি মুহূর্ত।",
                sourceBn = "$districtNameBn · $todayHijriFormattedBn",
                category = QuoteCategory.RAMADAN,
                transliteration = "শাহরু রামাদানাল্লাযী উনযিলা ফীহিল কুরআন"
            )
        } else {
            val daysBn = BengaliFormat.number(countdown.daysRemaining)
            val hYearBn = BengaliFormat.number(countdown.targetHijriYear)
            InspirationQuote(
                id = "ramadan_countdown_${countdown.daysRemaining}",
                arabicText = "اللَّهُمَّ بَلِّغْنَا رَمَضَانَ",
                bengaliText = "পবিত্র মাহে রমজানের আর মাত্র $daysBn দিন বাকি\nসম্ভাব্য শুরু: ${countdown.expectedStartFormattedBn} ($hYearBn হিজরি)\nআত্মশুদ্ধি ও ইবাদতের প্রস্তুতি শুরু হোক আজ থেকেই।",
                sourceBn = "$districtNameBn · $todayHijriFormattedBn",
                category = QuoteCategory.RAMADAN,
                transliteration = "আল্লাহুম্মা বাল্লিগনা রামাদান"
            )
        }
    }

    /**
     * Computes the complete 30-day Sehri & Iftar timetable for any district in Bangladesh.
     */
    fun compute30DayRamadanSchedule(
        settings: AppSettingsEntity,
        districtIdOverride: String? = null,
        nowMillis: Long = System.currentTimeMillis()
    ): List<RamadanDaySchedule> {
        val effectiveSettings = if (!districtIdOverride.isNullOrBlank() && districtIdOverride != settings.districtId) {
            settings.copy(districtId = districtIdOverride, useGpsCoordinates = false)
        } else {
            settings
        }

        val resolved = PrayerTimesService.resolveLocation(effectiveSettings)
        val method = CalculationMethodOption.fromId(effectiveSettings.calculationMethod)
        val asrJuristic = AsrJuristicOption.fromId(effectiveSettings.asrMethod)
        val tz = resolved.timeZone

        val startCal = findRamadanStartDate(nowMillis, effectiveSettings.ramadanHijriDayOffset)
        val todayKey = BengaliFormat.todayDateKey(nowMillis)

        val scheduleList = ArrayList<RamadanDaySchedule>(30)

        for (dayIndex in 0 until 30) {
            val dayCal = (startCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, dayIndex)
            }
            val y = dayCal.get(Calendar.YEAR)
            val m = dayCal.get(Calendar.MONTH) + 1
            val d = dayCal.get(Calendar.DAY_OF_MONTH)
            val dateKey = String.format(Locale.US, "%04d-%02d-%02d", y, m, d)

            val epochs = PrayerTimesService.computeDayPrayerEpochs(dayCal, resolved, method, asrJuristic, effectiveSettings)
            val fajr = epochs.fajr
            val maghrib = epochs.maghrib
            val cautionEpoch = fajr - (5L * 60_000L)

            fun formatEpoch12Bn(epochMillis: Long, prayerKey: String? = null): String {
                val cal = Calendar.getInstance(tz).apply { timeInMillis = epochMillis }
                val time24 = String.format(
                    Locale.US,
                    "%02d:%02d",
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE)
                )
                return BengaliFormat.formatTime24ToBn12(time24, prayerKey)
            }

            val ramadanDay = dayIndex + 1
            val isLastTen = ramadanDay >= 21
            val isOdd = ramadanDay in setOf(21, 23, 25, 27, 29)
            val isToday = (dateKey == todayKey)
            val isPassed = (maghrib < nowMillis)

            scheduleList.add(
                RamadanDaySchedule(
                    ramadanDay = ramadanDay,
                    dateKey = dateKey,
                    englishDateFormattedBn = BengaliFormat.formatReadableDateBn(dateKey),
                    dayOfWeekBn = BengaliFormat.dayOfWeekBn(dayCal),
                    sehriEndsTimeBn12 = formatEpoch12Bn(fajr, "sehri"),
                    sehriCautionTimeBn12 = formatEpoch12Bn(cautionEpoch, "sehri"),
                    iftarTimeBn12 = formatEpoch12Bn(maghrib, "iftar"),
                    fajrEpoch = fajr,
                    maghribEpoch = maghrib,
                    isToday = isToday,
                    isPassed = isPassed,
                    isLastTenNights = isLastTen,
                    isOddNightCandidate = isOdd
                )
            )
        }

        return scheduleList
    }

    /**
     * Builds a shareable 1080x1080 InspirationQuote for today's Sehri & Iftar timetable.
     */
    fun createTodaySehriIftarQuote(
        districtNameBn: String,
        ramadanDay: Int?,
        dateFormattedBn: String,
        sehriEndsTimeBn: String,
        iftarTimeBn: String,
        senderName: String? = null
    ): InspirationQuote {
        val dayTitle = if (ramadanDay != null) {
            "পবিত্র রমজান · দিন ${BengaliFormat.number(ramadanDay)}"
        } else {
            "পবিত্র মাহে রমজান"
        }
        val content = "আজকের সেহরি শেষ: $sehriEndsTimeBn | ইফতার: $iftarTimeBn\n$districtNameBn জেলা · $dayTitle ($dateFormattedBn)"
        return InspirationQuote(
            id = "ramadan_today_sehri_iftar",
            arabicText = "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ",
            bengaliText = content,
            sourceBn = "সুনান আবূ দাঊদ: ২৩৫৭ (ইফতারের সুন্নাহ দোয়া)",
            category = QuoteCategory.RAMADAN,
            transliteration = "যাহাবায যামাউ ওয়াবতাল্লাতিল উরূকু, ওয়া ছাবাতাল আজরু ইন শা-আল্লাহ"
        )
    }

    /**
     * Tabular Islamic / Kuwaiti astronomical algorithm for Gregorian -> Hijri conversion.
     */
    internal fun gregorianToHijri(year: Int, month: Int, day: Int): Triple<Int, Int, Int> {
        var y = year
        var m = month
        val d = day
        val jd: Long = if (y > 1582 || (y == 1582 && m > 10) || (y == 1582 && m == 10 && d > 14)) {
            ((1461L * (y + 4800L + (m - 14L) / 12L)) / 4L) +
                ((367L * (m - 2L - 12L * ((m - 14L) / 12L))) / 12L) -
                ((3L * ((y + 4900L + (m - 14L) / 12L) / 100L)) / 4L) +
                d - 32075L
        } else {
            367L * y - ((7L * (y + 5001L + (m - 9L) / 7L)) / 4L) +
                ((275L * m) / 9L) + d + 1729777L
        }

        val l = jd - 1948440L + 10632L
        val n = (l - 1L) / 10631L
        val l2 = l - 10631L * n + 354L
        val j = ((10985L - l2) / 5316L) * ((50L * l2) / 17719L) +
            (l2 / 5670L) * ((43L * l2) / 15238L)
        val l3 = l2 - ((30L - j) / 15L) * ((17719L * j) / 50L) -
            (j / 16L) * ((15238L * j) / 43L) + 29L
        val hMonth = ((24L * l3) / 709L).toInt().coerceIn(1, 12)
        val hDay = (l3 - (709L * hMonth) / 24L).toInt().coerceIn(1, 30)
        val hYear = (30L * n + j - 30L).toInt()
        return Triple(hYear, hMonth, hDay)
    }
}
