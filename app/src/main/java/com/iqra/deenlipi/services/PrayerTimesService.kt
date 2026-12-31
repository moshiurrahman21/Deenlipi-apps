package com.iqra.deenlipi.services

import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AppSettingsEntity
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class BangladeshDistrict(
    val id: String,
    val nameBn: String,
    val divisionBn: String,
    val latitude: Double,
    val longitude: Double
)

enum class CalculationMethodOption(
    val id: String,
    val nameBn: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int = 0
) {
    KARACHI("KARACHI", "ইসলামিক ইউনিভার্সিটি, করাচি (বাংলাদেশ ডিফল্ট)", 18.0, 18.0),
    MWL("MWL", "মুসলিম ওয়ার্ল্ড লীগ (MWL)", 18.0, 17.0),
    ISNA("ISNA", "ইসলামিক সোসাইটি অব নর্থ আমেরিকা (ISNA)", 15.0, 15.0),
    UMM_AL_QURA("UMM_AL_QURA", "উম্মুল কুরা, মক্কা", 18.5, 0.0, 90),
    EGYPT("EGYPT", "ইজিপশিয়ান জেনারেল অথরিটি", 19.5, 17.5);

    companion object {
        fun fromId(id: String): CalculationMethodOption =
            entries.find { it.id == id } ?: KARACHI
    }
}

enum class AsrJuristicOption(val id: String, val nameBn: String, val shadowFactor: Int) {
    HANAFI("HANAFI", "হানাফি মাযহাব (বাংলাদেশ ডিফল্ট)", 2),
    SHAFI("SHAFI", "শাফেয়ী / অন্যান্য (স্ট্যান্ডার্ড)", 1);

    companion object {
        fun fromId(id: String): AsrJuristicOption =
            entries.find { it.id == id } ?: HANAFI
    }
}

data class SinglePrayerTime(
    val key: String,
    val nameBn: String,
    val time24: String,
    val timeBn12: String,
    val epochMillis: Long,
    val isPassed: Boolean,
    val isNext: Boolean
)

data class ActivePrayerPeriodInfo(
    val periodKey: String,
    val periodTitleBn: String,
    val statusLabelBn: String,
    val countdownLabelBn: String,
    val nextTransitionLabelBn: String,
    val remainingSeconds: Long,
    val progressFraction: Float,
    val isForbidden: Boolean,
    val rawFardCountdownSeconds: Long,
    val windowRangeBn: String = "",
    val startEpochMillis: Long = 0L,
    val endEpochMillis: Long = 0L
)

data class DailyPrayerSchedule(
    val district: BangladeshDistrict,
    val method: CalculationMethodOption,
    val asrJuristic: AsrJuristicOption,
    val prayers: List<SinglePrayerTime>,
    val nextPrayerNameBn: String,
    val nextPrayerTimeBn12: String,
    val countdownSeconds: Long,
    val sunriseTime24: String = "06:00",
    val sunriseTimeBn12: String = "ভোর ৬:০০",
    val sunriseEpochMillis: Long = 0L,
    val ishraqStartTime24: String = "06:15",
    val ishraqStartTimeBn12: String = "সকাল ৬:১৫",
    val ishraqEpochMillis: Long = 0L,
    val sunsetTimeBn12: String = "সন্ধ্যা ৫:১৫",
    val sunsetEpochMillis: Long = 0L,
    val previousSunsetEpochMillis: Long = 0L,
    val previousSunsetTimeBn12: String = "সন্ধ্যা ৫:১৫",
    val nextSunriseEpochMillis: Long = 0L,
    val nextSunriseTimeBn12: String = "ভোর ৬:০০",
    val computedAtMillis: Long = 0L,
    val isFallbackDemo: Boolean = false,
    val previousPrayerNameBn: String = "",
    val previousPrayerEpochMillis: Long = 0L,
    val nextPrayerEpochMillis: Long = 0L,
    val intervalProgressFraction: Float = 0f,
    val isUsingGpsCoordinates: Boolean = false,
    val effectiveLatitude: Double = district.latitude,
    val effectiveLongitude: Double = district.longitude,
    val locationLabelBn: String = district.nameBn,
    val timeZoneId: String = BengaliFormat.dhakaTimeZone.id,
    val tahajjudStartTime24: String = "02:00",
    val tahajjudStartTimeBn12: String = "রাত ২:০০",
    val tahajjudEndTime24: String = "05:00",
    val tahajjudEndTimeBn12: String = "ভোর ৫:০০",
    val tahajjudEpochMillis: Long = 0L,
    val activePeriod: ActivePrayerPeriodInfo? = null
) {
    val nextPrayerKey: String get() = prayers.find { it.isNext }?.key ?: "fajr"
}

data class ResolvedPrayerLocation(
    val district: BangladeshDistrict,
    val latitude: Double,
    val longitude: Double,
    val isPreciseGps: Boolean,
    val displayNameBn: String,
    val timeZone: TimeZone
)

data class DayPrayerEpochs(
    val fajr: Long,
    val sunrise: Long,
    val dhuhr: Long,
    val asr: Long,
    val maghrib: Long,
    val isha: Long
) {
    val fajrEpoch: Long get() = fajr
    val sunriseEpoch: Long get() = sunrise
    val ishraq: Long get() = sunrise + (15 * 60_000L)
    val ishraqEpoch: Long get() = ishraq
    val dhuhrEpoch: Long get() = dhuhr
    val asrEpoch: Long get() = asr
    val maghribEpoch: Long get() = maghrib
    val ishaEpoch: Long get() = isha
}

/**
 * Astronomical solar prayer-time engine in Asia/Dhaka timezone (UTC+6).
 * District center coordinates sourced from standard Bangladesh geographical dataset (BBS / GeoNames).
 */
object PrayerTimesService {

    val districts: List<BangladeshDistrict> = listOf(
        // ঢাকা বিভাগ
        BangladeshDistrict("dhaka", "ঢাকা", "ঢাকা", 23.8103, 90.4125),
        BangladeshDistrict("gazipur", "গাজীপুর", "ঢাকা", 23.9999, 90.4203),
        BangladeshDistrict("narayanganj", "নারায়ণগঞ্জ", "ঢাকা", 23.6238, 90.5000),
        BangladeshDistrict("tangail", "টাঙ্গাইল", "ঢাকা", 24.2513, 89.9167),
        BangladeshDistrict("manikganj", "মানিকগঞ্জ", "ঢাকা", 23.8644, 90.0047),
        BangladeshDistrict("munshiganj", "মুন্সিগঞ্জ", "ঢাকা", 23.5422, 90.5305),
        BangladeshDistrict("narsingdi", "নরসিংদী", "ঢাকা", 23.9322, 90.7154),
        BangladeshDistrict("faridpur", "ফরিদপুর", "ঢাকা", 23.6070, 89.8429),
        BangladeshDistrict("gopalganj", "গোপালগঞ্জ", "ঢাকা", 23.0051, 89.8266),
        BangladeshDistrict("madaripur", "মাদারীপুর", "ঢাকা", 23.1641, 90.1897),
        BangladeshDistrict("rajbari", "রাজবাড়ী", "ঢাকা", 23.7574, 89.6445),
        BangladeshDistrict("shariatpur", "শরীয়তপুর", "ঢাকা", 23.2423, 90.4348),
        BangladeshDistrict("kishoreganj", "কিশোরগঞ্জ", "ঢাকা", 24.4449, 90.7766),
        // চট্টগ্রাম বিভাগ
        BangladeshDistrict("chattogram", "চট্টগ্রাম", "চট্টগ্রাম", 22.3569, 91.7832),
        BangladeshDistrict("coxsbazar", "কক্সবাজার", "চট্টগ্রাম", 21.4272, 92.0058),
        BangladeshDistrict("cumilla", "কুমিল্লা", "চট্টগ্রাম", 23.4607, 91.1809),
        BangladeshDistrict("noakhali", "নোয়াখালী", "চট্টগ্রাম", 22.8696, 91.0995),
        BangladeshDistrict("feni", "ফেনী", "চট্টগ্রাম", 23.0159, 91.3976),
        BangladeshDistrict("brahmanbaria", "ব্রাহ্মণবাড়িয়া", "চট্টগ্রাম", 23.9571, 91.1119),
        BangladeshDistrict("chandpur", "চাঁদপুর", "চট্টগ্রাম", 23.2333, 90.6713),
        BangladeshDistrict("lakshmipur", "লক্ষ্মীপুর", "চট্টগ্রাম", 22.9447, 90.8282),
        BangladeshDistrict("rangamati", "রাঙ্গামাটি", "চট্টগ্রাম", 22.6533, 92.1789),
        BangladeshDistrict("khagrachhari", "খাগড়াছড়ি", "চট্টগ্রাম", 23.1193, 91.9847),
        BangladeshDistrict("bandarban", "বান্দরবান", "চট্টগ্রাম", 22.1953, 92.2184),
        // রাজশাহী বিভাগ
        BangladeshDistrict("rajshahi", "রাজশাহী", "রাজশাহী", 24.3745, 88.6042),
        BangladeshDistrict("bogura", "বগুড়া", "রাজশাহী", 24.8465, 89.3773),
        BangladeshDistrict("pabna", "পাবনা", "রাজশাহী", 24.0064, 89.2372),
        BangladeshDistrict("sirajganj", "সিরাজগঞ্জ", "রাজশাহী", 24.4534, 89.7007),
        BangladeshDistrict("natore", "নাটোর", "রাজশাহী", 24.4206, 89.0003),
        BangladeshDistrict("naogaon", "নওগাঁ", "রাজশাহী", 24.7936, 88.9318),
        BangladeshDistrict("chapainawabganj", "চাঁপাইনবাবগঞ্জ", "রাজশাহী", 24.5965, 88.2775),
        BangladeshDistrict("joypurhat", "জয়পুরহাট", "রাজশাহী", 25.0968, 89.0227),
        // খুলনা বিভাগ
        BangladeshDistrict("khulna", "খুলনা", "খুলনা", 22.8456, 89.5403),
        BangladeshDistrict("jashore", "যশোর", "খুলনা", 23.1664, 89.2081),
        BangladeshDistrict("kushtia", "কুষ্টিয়া", "খুলনা", 23.9013, 89.1204),
        BangladeshDistrict("satkhira", "সাতক্ষীরা", "খুলনা", 22.7185, 89.0705),
        BangladeshDistrict("bagerhat", "বাগেরহাট", "খুলনা", 22.6516, 89.7859),
        BangladeshDistrict("jhenaidah", "ঝিনাইদহ", "খুলনা", 23.5450, 89.1726),
        BangladeshDistrict("magura", "মাগুরা", "খুলনা", 23.4873, 89.4199),
        BangladeshDistrict("narail", "নড়াইল", "খুলনা", 23.1725, 89.5127),
        BangladeshDistrict("chuadanga", "চুয়াডাঙ্গা", "খুলনা", 23.6402, 88.8418),
        BangladeshDistrict("meherpur", "মেহেরপুর", "খুলনা", 23.7622, 88.6318),
        // সিলেট বিভাগ
        BangladeshDistrict("sylhet", "সিলেট", "সিলেট", 24.8949, 91.8687),
        BangladeshDistrict("moulvibazar", "মৌলভীবাজার", "সিলেট", 24.4829, 91.7774),
        BangladeshDistrict("habiganj", "হবিগঞ্জ", "সিলেট", 24.3749, 91.4155),
        BangladeshDistrict("sunamganj", "সুনামগঞ্জ", "সিলেট", 25.0658, 91.3950),
        // বরিশাল বিভাগ
        BangladeshDistrict("barishal", "বরিশাল", "বরিশাল", 22.7010, 90.3535),
        BangladeshDistrict("patuakhali", "পটুয়াখালী", "বরিশাল", 22.3596, 90.3299),
        BangladeshDistrict("bhola", "ভোলা", "বরিশাল", 22.6859, 90.6482),
        BangladeshDistrict("pirojpur", "পিরোজপুর", "বরিশাল", 22.5841, 89.9720),
        BangladeshDistrict("barguna", "বরগুনা", "বরিশাল", 22.1592, 90.1256),
        BangladeshDistrict("jhalokati", "ঝালকাঠি", "বরিশাল", 22.6406, 90.1987),
        // রংপুর বিভাগ
        BangladeshDistrict("rangpur", "রংপুর", "রংপুর", 25.7439, 89.2752),
        BangladeshDistrict("dinajpur", "দিনাজপুর", "রংপুর", 25.6217, 88.6354),
        BangladeshDistrict("kurigram", "কুড়িগ্রাম", "রংপুর", 25.8054, 89.6362),
        BangladeshDistrict("gaibandha", "গাইবান্ধা", "রংপুর", 25.3288, 89.5281),
        BangladeshDistrict("nilphamari", "নীলফামারী", "রংপুর", 25.9318, 88.8560),
        BangladeshDistrict("panchagarh", "পঞ্চগড়", "রংপুর", 26.3411, 88.5542),
        BangladeshDistrict("thakurgaon", "ঠাকুরগাঁও", "রংপুর", 26.0337, 88.4617),
        BangladeshDistrict("lalmonirhat", "লালমনিরহাট", "রংপুর", 25.9923, 89.2847),
        // ময়মনসিংহ বিভাগ
        BangladeshDistrict("mymensingh", "ময়মনসিংহ", "ময়মনসিংহ", 24.7471, 90.4203),
        BangladeshDistrict("jamalpur", "জামালপুর", "ময়মনসিংহ", 24.9375, 89.9378),
        BangladeshDistrict("netrokona", "নেত্রকোনা", "ময়মনসিংহ", 24.8709, 90.7279),
        BangladeshDistrict("sherpur", "শেরপুর", "ময়মনসিংহ", 25.0205, 90.0153)
    )

    @Volatile
    private var resolvedCustomAreaNameBn: String? = null

    fun setResolvedCustomAreaName(areaName: String?) {
        resolvedCustomAreaNameBn = areaName?.trim()?.takeIf { it.isNotBlank() }
    }

    fun getDistrictById(id: String): BangladeshDistrict =
        districts.find { it.id == id } ?: districts.first()

    /**
     * Resolves exact prayer calculation location and timezone.
     * Uses persisted precise GPS coordinates when enabled and valid; otherwise uses selected district centroid.
     */
    fun resolveLocation(settings: AppSettingsEntity): ResolvedPrayerLocation {
        val selectedDistrict = getDistrictById(settings.districtId)
        val lat = settings.gpsLatitude
        val lon = settings.gpsLongitude
        val hasValidGps = settings.useGpsCoordinates &&
            lat != null && lon != null &&
            lat.isFinite() && lon.isFinite() &&
            lat in -90.0..90.0 && lon in -180.0..180.0

        return if (hasValidGps) {
            val safeLat = lat!!
            val safeLon = lon!!
            val nearest = findNearestDistrict(safeLat, safeLon)
            val isInsideBangladesh = safeLat in 20.3..26.7 && safeLon in 88.0..92.8
            val tz = if (isInsideBangladesh) BengaliFormat.dhakaTimeZone else TimeZone.getDefault()
            val customArea = resolvedCustomAreaNameBn
            val label = when {
                !customArea.isNullOrBlank() -> customArea
                isInsideBangladesh -> "${nearest.nameBn} (নির্ভুল GPS)"
                else -> "বর্তমান অবস্থান (GPS)"
            }
            ResolvedPrayerLocation(
                district = nearest,
                latitude = safeLat,
                longitude = safeLon,
                isPreciseGps = true,
                displayNameBn = label,
                timeZone = tz
            )
        } else {
            ResolvedPrayerLocation(
                district = selectedDistrict,
                latitude = selectedDistrict.latitude,
                longitude = selectedDistrict.longitude,
                isPreciseGps = false,
                displayNameBn = selectedDistrict.nameBn,
                timeZone = BengaliFormat.dhakaTimeZone
            )
        }
    }

    /**
     * Calculates the 5 daily prayer times and next-prayer countdown for the given timestamp.
     */
    fun getPrayerSchedule(
        settings: AppSettingsEntity,
        nowMillis: Long = System.currentTimeMillis()
    ): DailyPrayerSchedule {
        val resolved = resolveLocation(settings)
        val method = CalculationMethodOption.fromId(settings.calculationMethod)
        val asrJuristic = AsrJuristicOption.fromId(settings.asrMethod)
        val tz = resolved.timeZone

        val cal = Calendar.getInstance(tz)
        cal.timeInMillis = nowMillis

        val todayEpochs = computeDayPrayerEpochs(cal, resolved, method, asrJuristic, settings)

        val tomorrowCal = Calendar.getInstance(tz)
        tomorrowCal.timeInMillis = nowMillis
        tomorrowCal.add(Calendar.DAY_OF_YEAR, 1)
        val tomorrowEpochs = computeDayPrayerEpochs(tomorrowCal, resolved, method, asrJuristic, settings)

        val rawList = listOf(
            Triple("fajr", "ফজর", todayEpochs.fajr),
            Triple("dhuhr", "যোহর", todayEpochs.dhuhr),
            Triple("asr", "আসর", todayEpochs.asr),
            Triple("maghrib", "মাগরিব", todayEpochs.maghrib),
            Triple("isha", "ইশা", todayEpochs.isha)
        )

        val nextTodayIndex = rawList.indexOfFirst { it.third > nowMillis }

        val prayers = rawList.mapIndexed { index, (key, nameBn, epoch) ->
            val time24 = formatEpochToTime24(epoch, tz)
            SinglePrayerTime(
                key = key,
                nameBn = nameBn,
                time24 = time24,
                timeBn12 = BengaliFormat.formatTime24ToBn12(time24, key),
                epochMillis = epoch,
                isPassed = epoch <= nowMillis,
                isNext = index == nextTodayIndex
            )
        }

        val nextPrayerName: String
        val nextPrayerTimeBn: String
        val nextTargetMillis: Long
        val previousPrayerName: String
        val previousPrayerMillis: Long

        if (nextTodayIndex == 0) {
            val yesterdayCal = Calendar.getInstance(tz)
            yesterdayCal.timeInMillis = nowMillis
            yesterdayCal.add(Calendar.DAY_OF_YEAR, -1)
            val yesterdayEpochs = computeDayPrayerEpochs(yesterdayCal, resolved, method, asrJuristic, settings)
            val nextItem = prayers[0]
            nextPrayerName = nextItem.nameBn
            nextPrayerTimeBn = nextItem.timeBn12
            nextTargetMillis = nextItem.epochMillis
            previousPrayerName = "ইশা (গতকাল)"
            previousPrayerMillis = yesterdayEpochs.isha
        } else if (nextTodayIndex > 0) {
            val nextItem = prayers[nextTodayIndex]
            val prevItem = prayers[nextTodayIndex - 1]
            nextPrayerName = nextItem.nameBn
            nextPrayerTimeBn = nextItem.timeBn12
            nextTargetMillis = nextItem.epochMillis
            previousPrayerName = prevItem.nameBn
            previousPrayerMillis = prevItem.epochMillis
        } else {
            // After Isha -> Next prayer is tomorrow's Fajr
            val tomorrowFajrEpoch = tomorrowEpochs.fajr
            val tomorrowFajr24 = formatEpochToTime24(tomorrowFajrEpoch, tz)
            nextPrayerName = "ফজর (আগামীকাল)"
            nextPrayerTimeBn = BengaliFormat.formatTime24ToBn12(tomorrowFajr24, "fajr")
            nextTargetMillis = tomorrowFajrEpoch
            previousPrayerName = prayers.last().nameBn
            previousPrayerMillis = prayers.last().epochMillis
        }

        val countdownSec = ((nextTargetMillis - nowMillis) / 1000L).coerceAtLeast(0L)
        val spanMillis = (nextTargetMillis - previousPrayerMillis).coerceAtLeast(1L)
        val elapsedMillis = (nowMillis - previousPrayerMillis).coerceIn(0L, spanMillis)
        val progressFraction = (elapsedMillis.toFloat() / spanMillis.toFloat()).coerceIn(0f, 1f)
        val sunrise24 = formatEpochToTime24(todayEpochs.sunrise, tz)
        val sunriseBn12 = BengaliFormat.formatTime24ToBn12(sunrise24, "sunrise")
        val ishraqEpoch = todayEpochs.sunrise + (15 * 60_000L) // BD / Islamic Foundation standard: ~15 mins post-sunrise
        val ishraq24 = formatEpochToTime24(ishraqEpoch, tz)
        val ishraqBn12 = BengaliFormat.formatTime24ToBn12(ishraq24, "ishraq")
        val highLatApprox = abs(resolved.latitude) > 48.5

        // Tahajjud calculation: last third of the night between Maghrib and tomorrow's Fajr
        val nightDurationMillis = (tomorrowEpochs.fajr - todayEpochs.maghrib).coerceAtLeast(1L)
        val tahajjudEpoch = todayEpochs.maghrib + (nightDurationMillis * 2L / 3L)
        val tahajjudStart24 = formatEpochToTime24(tahajjudEpoch, tz)
        val tahajjudStartBn12 = BengaliFormat.formatTime24ToBn12(tahajjudStart24, "tahajjud")
        val tahajjudEnd24 = formatEpochToTime24(tomorrowEpochs.fajr, tz)
        val tahajjudEndBn12 = BengaliFormat.formatTime24ToBn12(tahajjudEnd24, "fajr")

        // Continuous 24h period state machine for Home Card (zero-duplicate copy, 15m sunrise window, clear night Isha -> Tahajjud -> Fajr)
        val yesterdayCal = Calendar.getInstance(tz).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -1)
        }
        val yesterdayEpochs = computeDayPrayerEpochs(yesterdayCal, resolved, method, asrJuristic, settings)

        fun fmtTimeBn(epoch: Long, key: String): String =
            BengaliFormat.formatTime24ToBn12(formatEpochToTime24(epoch, tz), key)

        val sunriseForbiddenEnd = ishraqEpoch
        val ishraqEnd = todayEpochs.sunrise + 45 * 60_000L
        val chashtStart = ishraqEnd
        val zawalForbiddenStart = todayEpochs.dhuhr - 10 * 60_000L
        val sunset = todayEpochs.maghrib - 1 * 60_000L
        val sunsetBn12 = fmtTimeBn(sunset, "maghrib")
        val sunsetForbiddenStart = sunset - 15 * 60_000L
        val prevSunset = yesterdayEpochs.maghrib - 1 * 60_000L
        val prevSunsetBn12 = fmtTimeBn(prevSunset, "maghrib")
        val nextSunrise = tomorrowEpochs.sunrise
        val nextSunriseBn12 = fmtTimeBn(nextSunrise, "sunrise")

        val yesterdayNightDuration = (todayEpochs.fajr - yesterdayEpochs.maghrib).coerceAtLeast(1L)
        val earlyMorningTahajjudStart = yesterdayEpochs.maghrib + (yesterdayNightDuration * 2L / 3L)

        fun buildPeriod(
            key: String,
            titleBn: String,
            statusLabelBn: String,
            countdownLabelBn: String,
            nextTransitionLabelBn: String,
            startMs: Long,
            endMs: Long,
            isForbidden: Boolean,
            windowRangeBn: String
        ): ActivePrayerPeriodInfo {
            val remSec = ((endMs - nowMillis) / 1000L).coerceAtLeast(0L)
            val span = (endMs - startMs).coerceAtLeast(1L)
            val frac = ((nowMillis - startMs).toFloat() / span.toFloat()).coerceIn(0f, 1f)
            return ActivePrayerPeriodInfo(
                periodKey = key,
                periodTitleBn = titleBn,
                statusLabelBn = statusLabelBn,
                countdownLabelBn = countdownLabelBn,
                nextTransitionLabelBn = nextTransitionLabelBn,
                remainingSeconds = remSec,
                progressFraction = frac,
                isForbidden = isForbidden,
                rawFardCountdownSeconds = countdownSec,
                windowRangeBn = windowRangeBn,
                startEpochMillis = startMs,
                endEpochMillis = endMs
            )
        }

        val activePeriod = when {
            nowMillis < todayEpochs.fajr -> {
                val yesterdayIshaBn = fmtTimeBn(yesterdayEpochs.isha, "isha")
                val fajrTimeBn = fmtTimeBn(todayEpochs.fajr, "fajr")
                val inTahajjud = nowMillis >= earlyMorningTahajjudStart
                val earlyTahajjudBn = fmtTimeBn(earlyMorningTahajjudStart, "tahajjud")
                buildPeriod(
                    key = "isha_end",
                    titleBn = if (inTahajjud) "তাহাজ্জুদ ও ইশার শেষ অংশ" else "ইশার ওয়াক্ত",
                    statusLabelBn = if (inTahajjud) "রাতের শেষ তৃতীয়াংশ · তাহাজ্জুদ" else "চলমান: রাতের ফরজ ওয়াক্ত",
                    countdownLabelBn = "ইশা শেষ হতে বাকি • $yesterdayIshaBn – $fajrTimeBn",
                    nextTransitionLabelBn = if (inTahajjud) {
                        "পরবর্তী ওয়াক্ত: ফজর শুরু $fajrTimeBn • সূর্যোদয় $sunriseBn12"
                    } else {
                        "তাহাজ্জুদ শুরু $earlyTahajjudBn • ফজর $fajrTimeBn"
                    },
                    startMs = yesterdayEpochs.isha,
                    endMs = todayEpochs.fajr,
                    isForbidden = false,
                    windowRangeBn = "$yesterdayIshaBn – $fajrTimeBn"
                )
            }
            nowMillis < todayEpochs.sunrise -> {
                val fajrBn = fmtTimeBn(todayEpochs.fajr, "fajr")
                buildPeriod(
                    key = "fajr",
                    titleBn = "ফজর",
                    statusLabelBn = "চলমান ফরজ ওয়াক্ত",
                    countdownLabelBn = "ওয়াক্তের সময়সীমা: $fajrBn – $sunriseBn12",
                    nextTransitionLabelBn = "সূর্যোদয় নিষিদ্ধ: $sunriseBn12 – $ishraqBn12 • ইশরাক $ishraqBn12",
                    startMs = todayEpochs.fajr,
                    endMs = todayEpochs.sunrise,
                    isForbidden = false,
                    windowRangeBn = "$fajrBn – $sunriseBn12"
                )
            }
            nowMillis < sunriseForbiddenEnd -> {
                buildPeriod(
                    key = "forbidden_sunrise",
                    titleBn = "সূর্যোদয় (নিষিদ্ধ সময়)",
                    statusLabelBn = "সতর্কতা · মাকরূহ সময়",
                    countdownLabelBn = "সময়সীমা: $sunriseBn12 – $ishraqBn12",
                    nextTransitionLabelBn = "এরপর ইশরাক শুরু হবে $ishraqBn12",
                    startMs = todayEpochs.sunrise,
                    endMs = sunriseForbiddenEnd,
                    isForbidden = true,
                    windowRangeBn = "$sunriseBn12 – $ishraqBn12"
                )
            }
            nowMillis < ishraqEnd -> {
                val chashtBn = fmtTimeBn(chashtStart, "chasht")
                val dhuhrBn = fmtTimeBn(todayEpochs.dhuhr, "dhuhr")
                buildPeriod(
                    key = "ishraq",
                    titleBn = "ইশরাক",
                    statusLabelBn = "নফল ইবাদতের সময়",
                    countdownLabelBn = "সময়সীমা: $ishraqBn12 – $chashtBn",
                    nextTransitionLabelBn = "এরপর চাশত $chashtBn • যোহর শুরু $dhuhrBn",
                    startMs = sunriseForbiddenEnd,
                    endMs = ishraqEnd,
                    isForbidden = false,
                    windowRangeBn = "$ishraqBn12 – $chashtBn"
                )
            }
            nowMillis < zawalForbiddenStart -> {
                val chashtBn = fmtTimeBn(chashtStart, "chasht")
                val zawalBn = fmtTimeBn(zawalForbiddenStart, "dhuhr")
                val dhuhrBn = fmtTimeBn(todayEpochs.dhuhr, "dhuhr")
                buildPeriod(
                    key = "chasht",
                    titleBn = "চাশত / দুহা",
                    statusLabelBn = "নফল ইবাদতের সময়",
                    countdownLabelBn = "সময়সীমা: $chashtBn – $zawalBn",
                    nextTransitionLabelBn = "মধ্যাহ্ন নিষিদ্ধ: $zawalBn – $dhuhrBn • যোহর $dhuhrBn",
                    startMs = chashtStart,
                    endMs = zawalForbiddenStart,
                    isForbidden = false,
                    windowRangeBn = "$chashtBn – $zawalBn"
                )
            }
            nowMillis < todayEpochs.dhuhr -> {
                val zawalBn = fmtTimeBn(zawalForbiddenStart, "dhuhr")
                val dhuhrBn = fmtTimeBn(todayEpochs.dhuhr, "dhuhr")
                buildPeriod(
                    key = "forbidden_zawal",
                    titleBn = "মধ্যাহ্ন (জাওয়াল) নিষিদ্ধ",
                    statusLabelBn = "সতর্কতা · মাকরূহ সময়",
                    countdownLabelBn = "সময়সীমা: $zawalBn – $dhuhrBn",
                    nextTransitionLabelBn = "এরপর যোহর শুরু হবে $dhuhrBn",
                    startMs = zawalForbiddenStart,
                    endMs = todayEpochs.dhuhr,
                    isForbidden = true,
                    windowRangeBn = "$zawalBn – $dhuhrBn"
                )
            }
            nowMillis < todayEpochs.asr -> {
                val dhuhrBn = fmtTimeBn(todayEpochs.dhuhr, "dhuhr")
                val asrBn = fmtTimeBn(todayEpochs.asr, "asr")
                buildPeriod(
                    key = "dhuhr",
                    titleBn = "যোহর",
                    statusLabelBn = "চলমান ফরজ ওয়াক্ত",
                    countdownLabelBn = "ওয়াক্তের সময়সীমা: $dhuhrBn – $asrBn",
                    nextTransitionLabelBn = "পরবর্তী ওয়াক্ত: আসর শুরু $asrBn",
                    startMs = todayEpochs.dhuhr,
                    endMs = todayEpochs.asr,
                    isForbidden = false,
                    windowRangeBn = "$dhuhrBn – $asrBn"
                )
            }
            nowMillis < sunsetForbiddenStart -> {
                val asrBn = fmtTimeBn(todayEpochs.asr, "asr")
                val maghribBn = fmtTimeBn(todayEpochs.maghrib, "maghrib")
                val sunsetForbBn = fmtTimeBn(sunsetForbiddenStart, "asr")
                buildPeriod(
                    key = "asr",
                    titleBn = "আসর",
                    statusLabelBn = "চলমান ফরজ ওয়াক্ত",
                    countdownLabelBn = "স্বাভাবিক ওয়াক্ত: $asrBn – $sunsetForbBn",
                    nextTransitionLabelBn = "সূর্যাস্ত নিষিদ্ধ: $sunsetForbBn – $sunsetBn12 • মাগরিব $maghribBn",
                    startMs = todayEpochs.asr,
                    endMs = sunsetForbiddenStart,
                    isForbidden = false,
                    windowRangeBn = "$asrBn – $sunsetForbBn"
                )
            }
            nowMillis < todayEpochs.maghrib -> {
                val sunsetForbBn = fmtTimeBn(sunsetForbiddenStart, "asr")
                val maghribBn = fmtTimeBn(todayEpochs.maghrib, "maghrib")
                buildPeriod(
                    key = "forbidden_sunset",
                    titleBn = "সূর্যাস্তের নিষিদ্ধ সময়",
                    statusLabelBn = "সতর্কতা · মাকরূহ সময়",
                    countdownLabelBn = "সময়সীমা: $sunsetForbBn – $maghribBn",
                    nextTransitionLabelBn = "ঐ দিনের আসর ছাড়া নামাজ নিষিদ্ধ • মাগরিব $maghribBn",
                    startMs = sunsetForbiddenStart,
                    endMs = todayEpochs.maghrib,
                    isForbidden = true,
                    windowRangeBn = "$sunsetForbBn – $maghribBn"
                )
            }
            nowMillis < todayEpochs.isha -> {
                val maghribBn = fmtTimeBn(todayEpochs.maghrib, "maghrib")
                val ishaBn = fmtTimeBn(todayEpochs.isha, "isha")
                buildPeriod(
                    key = "maghrib",
                    titleBn = "মাগরিব",
                    statusLabelBn = "চলমান ফরজ ওয়াক্ত",
                    countdownLabelBn = "ওয়াক্তের সময়সীমা: $maghribBn – $ishaBn",
                    nextTransitionLabelBn = "পরবর্তী ওয়াক্ত: ইশা শুরু $ishaBn",
                    startMs = todayEpochs.maghrib,
                    endMs = todayEpochs.isha,
                    isForbidden = false,
                    windowRangeBn = "$maghribBn – $ishaBn"
                )
            }
            else -> {
                val ishaBn = fmtTimeBn(todayEpochs.isha, "isha")
                val inTahajjud = nowMillis >= tahajjudEpoch
                buildPeriod(
                    key = "isha_end",
                    titleBn = if (inTahajjud) "তাহাজ্জুদ ও ইশার শেষ অংশ" else "ইশার ওয়াক্ত",
                    statusLabelBn = if (inTahajjud) "রাতের শেষ তৃতীয়াংশ · তাহাজ্জুদ" else "চলমান রাতের ফরজ ওয়াক্ত",
                    countdownLabelBn = "ইশা শেষ হতে বাকি • $ishaBn – $tahajjudEndBn12",
                    nextTransitionLabelBn = "তাহাজ্জুদ $tahajjudStartBn12 • ফজর শুরু $tahajjudEndBn12",
                    startMs = todayEpochs.isha,
                    endMs = tomorrowEpochs.fajr,
                    isForbidden = false,
                    windowRangeBn = "$ishaBn – $tahajjudEndBn12"
                )
            }
        }

        return DailyPrayerSchedule(
            district = resolved.district,
            method = method,
            asrJuristic = asrJuristic,
            prayers = prayers,
            nextPrayerNameBn = nextPrayerName,
            nextPrayerTimeBn12 = nextPrayerTimeBn,
            countdownSeconds = countdownSec,
            sunriseTime24 = sunrise24,
            sunriseTimeBn12 = sunriseBn12,
            sunriseEpochMillis = todayEpochs.sunrise,
            ishraqStartTime24 = ishraq24,
            ishraqStartTimeBn12 = ishraqBn12,
            ishraqEpochMillis = ishraqEpoch,
            sunsetTimeBn12 = sunsetBn12,
            sunsetEpochMillis = sunset,
            previousSunsetEpochMillis = prevSunset,
            previousSunsetTimeBn12 = prevSunsetBn12,
            nextSunriseEpochMillis = nextSunrise,
            nextSunriseTimeBn12 = nextSunriseBn12,
            computedAtMillis = nowMillis,
            isFallbackDemo = highLatApprox,
            previousPrayerNameBn = previousPrayerName,
            previousPrayerEpochMillis = previousPrayerMillis,
            nextPrayerEpochMillis = nextTargetMillis,
            intervalProgressFraction = progressFraction,
            isUsingGpsCoordinates = resolved.isPreciseGps,
            effectiveLatitude = resolved.latitude,
            effectiveLongitude = resolved.longitude,
            locationLabelBn = resolved.displayNameBn,
            timeZoneId = tz.id,
            tahajjudStartTime24 = tahajjudStart24,
            tahajjudStartTimeBn12 = tahajjudStartBn12,
            tahajjudEndTime24 = tahajjudEnd24,
            tahajjudEndTimeBn12 = tahajjudEndBn12,
            tahajjudEpochMillis = tahajjudEpoch,
            activePeriod = activePeriod
        )
    }

    /**
     * Resolves which Fard prayer window is continuously active for After-Prayer Amal auto-selection:
     * - Fajr start until Dhuhr start -> "fajr"
     * - Dhuhr start until Asr start -> "dhuhr"
     * - Asr start until Maghrib start -> "asr"
     * - Maghrib start until Isha start -> "maghrib"
     * - Isha start until tomorrow Fajr start (and pre-Fajr midnight hours) -> "isha"
     */
    fun resolveActiveWaqtForAmal(
        nowMillis: Long = System.currentTimeMillis(),
        settings: AppSettingsEntity
    ): String {
        val epochs = computeDayPrayerEpochs(nowMillis, settings)
        return when {
            nowMillis < epochs.fajr -> "isha"
            nowMillis < epochs.dhuhr -> "fajr"
            nowMillis < epochs.asr -> "dhuhr"
            nowMillis < epochs.maghrib -> "asr"
            nowMillis < epochs.isha -> "maghrib"
            else -> "isha"
        }
    }

    fun computeDayPrayerEpochs(
        nowMillis: Long,
        settings: AppSettingsEntity
    ): DayPrayerEpochs {
        val resolved = resolveLocation(settings)
        val cal = Calendar.getInstance(resolved.timeZone).apply { timeInMillis = nowMillis }
        val method = CalculationMethodOption.fromId(settings.calculationMethod)
        val asrJuristic = AsrJuristicOption.fromId(settings.asrMethod)
        return computeDayPrayerEpochs(cal, resolved, method, asrJuristic, settings)
    }

    internal fun computeDayPrayerEpochs(
        dayCal: Calendar,
        location: ResolvedPrayerLocation,
        method: CalculationMethodOption,
        asrJuristic: AsrJuristicOption,
        settings: AppSettingsEntity
    ): DayPrayerEpochs {
        val year = dayCal.get(Calendar.YEAR)
        val month = dayCal.get(Calendar.MONTH) + 1
        val day = dayCal.get(Calendar.DAY_OF_MONTH)
        val tz = location.timeZone

        val midnightCal = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val baseMillis = midnightCal.timeInMillis
        val timeZoneHours = tz.getOffset(baseMillis + 12 * 3_600_000L) / 3_600_000.0

        val jd = julianDate(year, month, day) - location.longitude / (15.0 * 24.0)
        val (decl, eqTime) = sunPosition(jd + 0.5)

        val dhuhrHours = 12.0 + timeZoneHours - (location.longitude / 15.0) - eqTime

        val fajrArc = hourAngle(location.latitude, decl, -method.fajrAngle)
        val sunriseArc = hourAngle(location.latitude, decl, -0.833)
        val maghribArc = sunriseArc

        // Asr altitude angle based on shadow factor (1 for Shafi, 2 for Hanafi)
        val latRad = degToRad(location.latitude)
        val declRad = degToRad(decl)
        val asrAltRad = atan(1.0 / (asrJuristic.shadowFactor + tan(abs(latRad - declRad))))
        val asrAltDeg = radToDeg(asrAltRad)
        val asrArc = hourAngle(location.latitude, decl, asrAltDeg)

        val fajrHours = dhuhrHours - fajrArc
        val sunriseHours = dhuhrHours - sunriseArc
        // Add 2 minutes safety precaution past solar zenith for Dhuhr
        val dhuhrAdjustedHours = dhuhrHours + (2.0 / 60.0)
        val asrHours = dhuhrHours + asrArc
        val maghribHours = dhuhrHours + maghribArc + (1.0 / 60.0)
        val ishaHours = if (method.ishaMinutesAfterMaghrib > 0) {
            maghribHours + (method.ishaMinutesAfterMaghrib / 60.0)
        } else {
            dhuhrHours + hourAngle(location.latitude, decl, -method.ishaAngle)
        }

        fun hoursToEpoch(hours: Double, offsetMinutes: Int): Long {
            val totalMinutes = Math.round(hours * 60.0).toInt() + offsetMinutes
            return baseMillis + totalMinutes * 60_000L
        }

        return DayPrayerEpochs(
            fajr = hoursToEpoch(fajrHours, settings.fajrOffsetMin),
            sunrise = hoursToEpoch(sunriseHours, 0),
            dhuhr = hoursToEpoch(dhuhrAdjustedHours, settings.dhuhrOffsetMin),
            asr = hoursToEpoch(asrHours, settings.asrOffsetMin),
            maghrib = hoursToEpoch(maghribHours, settings.maghribOffsetMin),
            isha = hoursToEpoch(ishaHours, settings.ishaOffsetMin)
        )
    }

    /**
     * Determines closest Bangladesh district among 64 districts based on user coordinate.
     */
    fun findNearestDistrict(latitude: Double, longitude: Double): BangladeshDistrict {
        var closest = districts.first()
        var minDistance = Double.MAX_VALUE
        for (d in districts) {
            val dist = haversineDistanceKm(latitude, longitude, d.latitude, d.longitude)
            if (dist < minDistance) {
                minDistance = dist
                closest = d
            }
        }
        return closest
    }

    private fun haversineDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Earth radius in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return r * c
    }

    private fun formatEpochToTime24(
        epochMillis: Long,
        tz: TimeZone = BengaliFormat.dhakaTimeZone
    ): String {
        val cal = Calendar.getInstance(tz)
        cal.timeInMillis = epochMillis
        val h = cal.get(Calendar.HOUR_OF_DAY)
        val m = cal.get(Calendar.MINUTE)
        return String.format(java.util.Locale.US, "%02d:%02d", h, m)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(degToRad(g)) + 0.020 * sin(degToRad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = radToDeg(atan2(cos(degToRad(e)) * sin(degToRad(l)), cos(degToRad(l)))) / 15.0
        val eqTime = q / 15.0 - fixHour(ra)
        val decl = radToDeg(asin(sin(degToRad(e)) * sin(degToRad(l))))
        return Pair(decl, eqTime)
    }

    private fun hourAngle(lat: Double, decl: Double, altitudeDeg: Double): Double {
        val latRad = degToRad(lat)
        val declRad = degToRad(decl)
        val altRad = degToRad(altitudeDeg)
        val cosVal = (sin(altRad) - sin(latRad) * sin(declRad)) / (cos(latRad) * cos(declRad))
        val clamped = cosVal.coerceIn(-1.0, 1.0)
        return radToDeg(acos(clamped)) / 15.0
    }

    private fun degToRad(d: Double): Double = (d * PI) / 180.0
    private fun radToDeg(r: Double): Double = (r * 180.0) / PI
    private fun fixAngle(a: Double): Double {
        val mod = a % 360.0
        return if (mod < 0) mod + 360.0 else mod
    }
    private fun fixHour(h: Double): Double {
        val mod = h % 24.0
        return if (mod < 0) mod + 24.0 else mod
    }
}
