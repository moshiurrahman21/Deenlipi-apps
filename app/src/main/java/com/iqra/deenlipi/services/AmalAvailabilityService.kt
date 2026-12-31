package com.iqra.deenlipi.services

import com.iqra.deenlipi.config.BengaliFormat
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
     * Supports both same-day windows and overnight routines (e.g. 22:00 to 05:00).
     * Allows a grace window: 15 minutes before startTime to 30 minutes after endTime.
     */
    fun isRoutineAvailable(
        startTime24: String?,
        endTime24: String?,
        nowMillis: Long = System.currentTimeMillis(),
        daysOfWeek: List<Int>? = null
    ): AvailabilityResult {
        if (startTime24.isNullOrBlank()) {
            return AvailabilityResult(isAvailable = true)
        }
        val startMinutes = parseMinutes(startTime24) ?: return AvailabilityResult(isAvailable = true)
        val endMinutes = if (!endTime24.isNullOrBlank()) {
            parseMinutes(endTime24) ?: ((startMinutes + 60) % (24 * 60))
        } else {
            (startMinutes + 60) % (24 * 60)
        }

        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            timeInMillis = nowMillis
        }
        val currentMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val todayIsoDay = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            else -> 7
        }
        val yesterdayIsoDay = if (todayIsoDay == 1) 7 else todayIsoDay - 1

        val spanMinutes = (endMinutes - startMinutes).let { diff ->
            if (diff < 0) diff + (24 * 60) else diff
        }
        val isOvernight = endMinutes < startMinutes
        val windowStart = (startMinutes - 15).mod(24 * 60)
        val expandedSpan = (spanMinutes + 45).coerceAtMost(24 * 60 - 1)
        val distFromStart = (currentMinutes - windowStart).mod(24 * 60)
        val isTimeWithin = distFromStart <= expandedSpan

        val isDayAllowed = if (daysOfWeek.isNullOrEmpty()) {
            true
        } else if (isOvernight && currentMinutes <= endMinutes + 30) {
            yesterdayIsoDay in daysOfWeek || todayIsoDay in daysOfWeek
        } else {
            todayIsoDay in daysOfWeek
        }

        return if (isTimeWithin && isDayAllowed) {
            AvailabilityResult(isAvailable = true)
        } else {
            AvailabilityResult(
                isAvailable = false,
                reasonBn = UNAVAILABLE_MESSAGE_BN,
                availableWindowBn = "নির্ধারিত সময়: ${BengaliFormat.formatTime24ToBn12(startTime24)}" +
                        if (!endTime24.isNullOrBlank()) " – ${BengaliFormat.formatTime24ToBn12(endTime24)}" else ""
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
