package com.iqra.deenlipi.config

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Single source of truth for brand identity, disclaimers, and feature flags.
 */
object AppConfig {
    const val APP_NAME = "Deenlipi"
    const val APP_NAME_BN = "দ্বীনলিপি"
    const val TAGLINE = "ছোট পদক্ষেপ। ধারাবাহিকতা। আত্মউন্নয়ন। সুন্দর জীবন।"
    const val APP_VERSION = "1.2.2"
    const val BACKUP_SCHEMA_VERSION = 16

    const val SCALE_DISCLAIMER =
        "এই হিসাব শুধু নিজের অভ্যাস ও কাজের মূল্যায়নের জন্য। আল্লাহর কাছে আমলের প্রকৃত মূল্য একমাত্র আল্লাহই জানেন।"
    const val HEART_DISCLAIMER =
        "প্রতীকী অভ্যাস-অগ্রগতির চিত্র — এটি ঈমান বা আধ্যাত্মিক অবস্থার পরিমাপক নয়।"
    const val PRAYER_DISCLAIMER =
        "গণনা করা সময় — স্থানীয় মসজিদের সময়সূচির সাথে মিলিয়ে নিন"
    const val SHARE_CARD_FOOTER =
        "ব্যক্তিগত অভ্যাস-ট্র্যাকিং, আমলের মাপ নয়"
    const val SHARE_CARD_BRAND_TAGLINE_BN =
        "দ্বীনলিপি — ইবাদত, আত্মশুদ্ধি ও সুন্দর জীবনের প্রতিদিনের সঙ্গী।"
    const val SHARE_CARD_INVITE_BN =
        "ভালো লাগলে প্রিয়জনদের সঙ্গে শেয়ার করুন।"
    const val SADAQAH_DISCLAIMER =
        "এই অ্যাপ শুধু আপনার সঞ্চয়ের হিসাব রাখে; এটি কোনো অর্থ সংগ্রহ, সংরক্ষণ বা বিতরণ করে না।"
    const val CHARTS_DISCLAIMER =
        "চার্টগুলো কেবল ব্যক্তিগত অভ্যাস ট্র্যাকিংয়ের জন্য, কোনো ধর্মীয় বিচার বা মানদণ্ড নয়।"
    const val VERIFIED_CONTENT_PLACEHOLDER =
        "যাচাইকৃত কনটেন্ট যুক্ত করার জন্য নির্ধারিত স্থান"
    const val PRIVACY_NOTE =
        "গোপনীয়তা নোট: আপনার ব্যক্তিগত ইবাদত, অভ্যাস, হিসাব ও ব্যাকআপ শুধু আপনার ফোনেই সংরক্ষিত থাকে। শুধুমাত্র আপনি নিজে রিজালুল ফজর মসজিদ কমিউনিটিতে যুক্ত হলে নাম, মসজিদের হাজিরা, চ্যাট ও নোটিশ নিরাপদ Firebase সার্ভারে সিঙ্ক হয়। অ্যাপ আনইনস্টল বা স্টোরেজ ক্লিয়ার করলে লোকাল ডেটা মুছে যেতে পারে, তাই নিয়মিত ব্যাকআপ রাখুন।"
    const val PRIVACY_POLICY_URL = "https://sites.google.com/view/deenlipi"
    const val TERMS_OF_SERVICE_URL = "https://sites.google.com/view/deenlipi-terms"
    const val PLAY_STORE_MARKET_URI = "market://details?id=com.iqra.deenlipi"
    const val PLAY_STORE_WEB_URL = "https://play.google.com/store/apps/details?id=com.iqra.deenlipi"
    const val SUPPORT_EMAIL = "iqrauserhelp@gmail.com"
}

/**
 * Feature flags module. Essential Islamic features are permanently free and never gated.
 */
object FeatureFlags {
    const val PRAYER_TIMES_FREE = true
    const val QURAN_PLACEHOLDER_FREE = true
    const val DUA_PLACEHOLDER_FREE = true
    const val TASBIH_FREE = true
    const val BASIC_HABITS_FREE = true
    const val CLOUD_SYNC_ENABLED = false
    const val DARK_THEME_ENABLED = true
}

/**
 * Bengali numeral, date, and Asia/Dhaka timezone formatting helpers.
 */
object BengaliFormat {
    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    private val arDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    val dhakaTimeZone: TimeZone = TimeZone.getTimeZone("Asia/Dhaka")

    fun toBengaliDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(bnDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Converts Western ASCII digits (0-9) to Eastern Arabic-Indic digits (٠-٩)
     * for authentic Hijri year & date rendering (e.g., 1448 -> ١٤٤٨ هـ).
     */
    fun toArabicDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(arDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun arabicNumber(value: Int): String = toArabicDigits(value.toString())

    fun number(value: Int): String = toBengaliDigits(value.toString())

    fun number(value: Long): String = toBengaliDigits(value.toString())

    fun currency(amount: Double): String {
        val formatted = if (amount % 1.0 == 0.0) {
            amount.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", amount)
        }
        return "৳" + toBengaliDigits(formatted)
    }

    fun todayDateKey(nowMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = dhakaTimeZone
        return sdf.format(Date(nowMillis))
    }

    fun dateKeyForOffsetDays(offsetDays: Int, baseMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance(dhakaTimeZone)
        cal.timeInMillis = baseMillis
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = dhakaTimeZone
        return sdf.format(cal.time)
    }

    fun lastNDates(count: Int, baseMillis: Long = System.currentTimeMillis()): List<String> {
        return ((count - 1) downTo 0).map { offset ->
            dateKeyForOffsetDays(-offset, baseMillis)
        }
    }

    fun formatReadableDateBn(dateKey: String): String {
        val parts = dateKey.split("-")
        if (parts.size != 3) return toBengaliDigits(dateKey)
        val year = parts[0]
        val month = parts[1].toIntOrNull() ?: 1
        val day = parts[2].toIntOrNull() ?: 1
        val monthNames = listOf(
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
        )
        val monthName = monthNames.getOrElse(month - 1) { "" }
        return "${number(day)} $monthName, ${toBengaliDigits(year)}"
    }

    fun shortDayLabelBn(dateKey: String): String {
        val parts = dateKey.split("-")
        if (parts.size != 3) return toBengaliDigits(dateKey)
        val day = parts[2].toIntOrNull() ?: 1
        return number(day)
    }

    fun dayOfWeekBn(cal: Calendar): String {
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> "শনিবার"
            Calendar.SUNDAY -> "রবিবার"
            Calendar.MONDAY -> "সোমবার"
            Calendar.TUESDAY -> "মঙ্গলবার"
            Calendar.WEDNESDAY -> "বুধবার"
            Calendar.THURSDAY -> "বৃহস্পতিবার"
            Calendar.FRIDAY -> "শুক্রবার"
            else -> ""
        }
    }

    fun dayOfWeekBn(dateKey: String): String {
        val parts = dateKey.split("-")
        if (parts.size != 3) return ""
        val y = parts[0].toIntOrNull() ?: return ""
        val m = parts[1].toIntOrNull() ?: return ""
        val d = parts[2].toIntOrNull() ?: return ""
        val cal = Calendar.getInstance(dhakaTimeZone).apply {
            set(y, m - 1, d, 12, 0, 0)
        }
        return dayOfWeekBn(cal)
    }

    fun getBengaliTimePeriod(hour24: Int, minute: Int = 0, prayerKey: String? = null): String {
        if (!prayerKey.isNullOrBlank()) {
            return when (prayerKey.lowercase(Locale.US)) {
                "fajr", "sehri" -> "ভোর"
                "sunrise", "ishraq", "chasht" -> if (hour24 < 6) "ভোর" else "সকাল"
                "dhuhr", "jummah" -> "দুপুর"
                "asr" -> "বিকেল"
                "maghrib", "iftar" -> "সন্ধ্যা"
                "isha", "tahajjud" -> "রাত"
                else -> getBengaliTimePeriod(hour24, minute, null)
            }
        }
        return when {
            // ভোর: ভোর ৪:০০ - ভোর ৫:৫৯
            hour24 in 4..5 -> "ভোর"
            // সকাল: সকাল ৬:০০ - সকাল ১১:৫৯
            hour24 in 6..11 -> "সকাল"
            // দুপুর: দুপুর ১২:০০ - দুপুর ৩:২৯
            hour24 in 12..14 || (hour24 == 15 && minute < 30) -> "দুপুর"
            // বিকেল: বিকেল ৩:৩০ - বিকেল ৫:২৯
            (hour24 == 15 && minute >= 30) || (hour24 == 16) || (hour24 == 17 && minute < 30) -> "বিকেল"
            // সন্ধ্যা: সন্ধ্যা ৫:৩০ - সন্ধ্যা ৭:২৯
            (hour24 == 17 && minute >= 30) || (hour24 == 18) || (hour24 == 19 && minute < 30) -> "সন্ধ্যা"
            // রাত: রাত ৭:৩০ - রাত ৩:৫৯
            else -> "রাত"
        }
    }

    fun formatHourBn(hour24: Int): String {
        val period = getBengaliTimePeriod(hour24, 0)
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return "$period ${number(hour12)}টা"
    }

    fun formatTime24ToBn12(time24: String, prayerKey: String? = null): String {
        val parts = time24.split(":")
        if (parts.size < 2) return toBengaliDigits(time24)
        val hour24 = parts[0].toIntOrNull() ?: 0
        val minute = parts[1].toIntOrNull() ?: 0
        val period = getBengaliTimePeriod(hour24, minute, prayerKey)
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val minStr = String.format(Locale.US, "%02d", minute)
        return "$period ${number(hour12)}:${toBengaliDigits(minStr)}"
    }

    fun formatCountdownBn(totalSeconds: Long): String {
        val clamped = totalSeconds.coerceAtLeast(0L)
        val hours = clamped / 3600
        val minutes = (clamped % 3600) / 60
        val seconds = clamped % 60
        return if (hours > 0) {
            "${number(hours)} ঘণ্টা ${number(minutes)} মি. ${number(seconds)} সে."
        } else {
            "${number(minutes)} মিনিট ${number(seconds)} সেকেন্ড"
        }
    }

    fun dayOfWeekIso(nowMillis: Long = System.currentTimeMillis()): Int {
        val cal = Calendar.getInstance(dhakaTimeZone)
        cal.timeInMillis = nowMillis
        // Convert Calendar (Sunday=1..Saturday=7) to 1=Monday..7=Sunday
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }

    fun dayOfWeekNameBn(dayIso: Int): String = when (dayIso) {
        1 -> "সোম"
        2 -> "মঙ্গল"
        3 -> "বুধ"
        4 -> "বৃহঃ"
        5 -> "শুক্র"
        6 -> "শনি"
        7 -> "রবি"
        else -> ""
    }
}
