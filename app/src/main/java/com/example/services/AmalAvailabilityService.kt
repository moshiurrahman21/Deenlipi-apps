package com.example.services

import com.example.config.BengaliFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Service to manage time-based availability windows for scheduled Islamic amals and routines.
 *
 * Rules:
 * - Morning Adhkar: Fajr to Zawal/Dhuhr (default 04:00 to 13:00)
 * - Evening Adhkar: Asr to Night (default 15:00 to 24:00)
 * - Scheduled Routines: only actionable during their active time window
 * - Unscheduled voluntary deeds: always available without restriction
 */
object AmalAvailabilityService {

    const val MORNING_ADHKAR_START_HOUR = 4
    const val MORNING_ADHKAR_END_HOUR = 13 // up to Dhuhr/Zawal

    const val EVENING_ADHKAR_START_HOUR = 15 // from Asr onwards
    const val EVENING_ADHKAR_END_HOUR = 24 // until midnight

    const val UNAVAILABLE_MESSAGE_BN = "সময় হলে এই আমলটি সম্পন্ন করতে পারবেন।"

    data class AvailabilityResult(
        val isAvailable: Boolean,
        val reasonBn: String? = null,
        val availableWindowBn: String? = null
    )

    /**
     * Checks if Morning Adhkar can be marked completed at [nowMillis].
     */
    fun isMorningAdhkarAvailable(nowMillis: Long = System.currentTimeMillis()): AvailabilityResult {
        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            timeInMillis = nowMillis
        }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val isWithin = hour in MORNING_ADHKAR_START_HOUR until MORNING_ADHKAR_END_HOUR
        return if (isWithin) {
            AvailabilityResult(isAvailable = true)
        } else {
            AvailabilityResult(
                isAvailable = false,
                reasonBn = UNAVAILABLE_MESSAGE_BN,
                availableWindowBn = "ফজর থেকে জাওয়াল (সকাল ৪:০০ - দুপুর ১:০০)"
            )
        }
    }

    /**
     * Checks if Evening Adhkar can be marked completed at [nowMillis].
     */
    fun isEveningAdhkarAvailable(nowMillis: Long = System.currentTimeMillis()): AvailabilityResult {
        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            timeInMillis = nowMillis
        }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val isWithin = hour in EVENING_ADHKAR_START_HOUR until EVENING_ADHKAR_END_HOUR
        return if (isWithin) {
            AvailabilityResult(isAvailable = true)
        } else {
            AvailabilityResult(
                isAvailable = false,
                reasonBn = UNAVAILABLE_MESSAGE_BN,
                availableWindowBn = "আসর থেকে রাত (বিকেল ৩:০০ - রাত ১২:০০)"
            )
        }
    }

    /**
     * Checks if a scheduled routine with [startTime24] and optional [endTime24] is currently active.
     * If neither time is set, it's unscheduled and therefore always available.
     * Allows a grace window: 15 minutes before startTime to 60 minutes after endTime (or startTime if no endTime).
     */
    fun isRoutineAvailable(
        startTime24: String?,
        endTime24: String?,
        nowMillis: Long = System.currentTimeMillis()
    ): AvailabilityResult {
        if (startTime24.isNullOrBlank()) {
            return AvailabilityResult(isAvailable = true)
        }
        val startMinutes = parseMinutes(startTime24) ?: return AvailabilityResult(isAvailable = true)
        val endMinutes = if (!endTime24.isNullOrBlank()) {
            parseMinutes(endTime24) ?: (startMinutes + 60)
        } else {
            startMinutes + 60
        }

        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            timeInMillis = nowMillis
        }
        val currentMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

        // 15 minutes early allowed, up to endMinutes
        val earliestAllowed = (startMinutes - 15).coerceAtLeast(0)
        val latestAllowed = (endMinutes + 30).coerceAtMost(24 * 60)

        val isWithin = currentMinutes in earliestAllowed..latestAllowed
        return if (isWithin) {
            AvailabilityResult(isAvailable = true)
        } else {
            AvailabilityResult(
                isAvailable = false,
                reasonBn = UNAVAILABLE_MESSAGE_BN,
                availableWindowBn = "নির্ধারিত সময়: $startTime24" + if (!endTime24.isNullOrBlank()) " - $endTime24" else ""
            )
        }
    }

    private fun parseMinutes(time24: String): Int? {
        val parts = time24.trim().split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        return h * 60 + m
    }
}
