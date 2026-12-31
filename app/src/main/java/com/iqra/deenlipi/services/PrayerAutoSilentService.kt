package com.iqra.deenlipi.services

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import com.iqra.deenlipi.BuildConfig
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AppSettingsEntity
import java.util.Calendar
import java.util.TimeZone

data class PrayerAutoSilentConfig(
    val enabled: Boolean = false,
    val durationMinutes: Int = 20,
    val useCustomJamaatTimes: Boolean = true,
    val delayAfterWaqtMinutes: Int = 10,
    val fajrEnabled: Boolean = true,
    val dhuhrEnabled: Boolean = true,
    val asrEnabled: Boolean = true,
    val maghribEnabled: Boolean = true,
    val ishaEnabled: Boolean = true,
    val fajrJamaat24: String = "05:15",
    val dhuhrJamaat24: String = "13:15",
    val asrJamaat24: String = "16:30",
    val maghribJamaat24: String = "17:45",
    val ishaJamaat24: String = "20:00",
    val fajrEnd24: String = "05:45",
    val dhuhrEnd24: String = "13:45",
    val asrEnd24: String = "17:00",
    val maghribEnd24: String = "18:10",
    val ishaEnd24: String = "20:30",
    val overnightSilentEnabled: Boolean = false,
    val overnightStart24: String = "22:00",
    val overnightEnd24: String = "05:00",
    val syncWithMosque: Boolean = false,
    val fajrBeforeMin: Int = 5,
    val fajrAfterMin: Int = 20,
    val dhuhrBeforeMin: Int = 5,
    val dhuhrAfterMin: Int = 25,
    val asrBeforeMin: Int = 5,
    val asrAfterMin: Int = 15,
    val maghribBeforeMin: Int = 3,
    val maghribAfterMin: Int = 15,
    val ishaBeforeMin: Int = 5,
    val ishaAfterMin: Int = 25,
    val isCurrentlySilencedByApp: Boolean = false,
    val activeSilentEndEpochMs: Long = 0L
) {
    fun beforeMinutesFor(key: String): Int = when (key) {
        "fajr" -> fajrBeforeMin
        "dhuhr" -> dhuhrBeforeMin
        "asr" -> asrBeforeMin
        "maghrib" -> maghribBeforeMin
        "isha" -> ishaBeforeMin
        else -> 5
    }.coerceIn(0, 60)

    fun afterMinutesFor(key: String): Int = when (key) {
        "fajr" -> fajrAfterMin
        "dhuhr" -> dhuhrAfterMin
        "asr" -> asrAfterMin
        "maghrib" -> maghribAfterMin
        "isha" -> ishaAfterMin
        else -> 20
    }.coerceIn(5, 120)

    fun withBufferFor(key: String, beforeMin: Int, afterMin: Int): PrayerAutoSilentConfig {
        val b = beforeMin.coerceIn(0, 60)
        val a = afterMin.coerceIn(5, 120)
        return when (key) {
            "fajr" -> copy(fajrBeforeMin = b, fajrAfterMin = a)
            "dhuhr" -> copy(dhuhrBeforeMin = b, dhuhrAfterMin = a)
            "asr" -> copy(asrBeforeMin = b, asrAfterMin = a)
            "maghrib" -> copy(maghribBeforeMin = b, maghribAfterMin = a)
            "isha" -> copy(ishaBeforeMin = b, ishaAfterMin = a)
            else -> this
        }
    }

    /**
     * Computes effective (start24, end24, durationMin) for a waqt given the optional synced mosque
     * base Jamaat time. When [syncWithMosque] is true and a mosque time exists, each waqt uses its
     * own individual pre-prayer [beforeMinutesFor] and post-prayer [afterMinutesFor] buffer!
     */
    fun effectiveWindowFor(key: String, mosqueBaseJamaat24: String = ""): Triple<String, String, Int> {
        val baseJamaat = if (syncWithMosque && mosqueBaseJamaat24.isNotBlank()) mosqueBaseJamaat24 else ""
        if (baseJamaat.isNotBlank()) {
            val before = beforeMinutesFor(key)
            val after = afterMinutesFor(key)
            val start24 = PrayerAutoSilentService.shiftTime24(baseJamaat, -before)
            val end24 = PrayerAutoSilentService.shiftTime24(baseJamaat, after)
            return Triple(start24, end24, (before + after).coerceIn(5, 180))
        }
        return Triple(jamaatTimeFor(key), endTimeFor(key), durationMinutesFor(key))
    }
    fun isWaqtEnabled(key: String): Boolean = when (key) {
        "fajr" -> fajrEnabled
        "dhuhr" -> dhuhrEnabled
        "asr" -> asrEnabled
        "maghrib" -> maghribEnabled
        "isha" -> ishaEnabled
        else -> false
    }

    fun jamaatTimeFor(key: String): String = when (key) {
        "fajr" -> fajrJamaat24
        "dhuhr" -> dhuhrJamaat24
        "asr" -> asrJamaat24
        "maghrib" -> maghribJamaat24
        "isha" -> ishaJamaat24
        else -> "13:15"
    }

    fun endTimeFor(key: String): String = when (key) {
        "fajr" -> fajrEnd24
        "dhuhr" -> dhuhrEnd24
        "asr" -> asrEnd24
        "maghrib" -> maghribEnd24
        "isha" -> ishaEnd24
        else -> "13:45"
    }

    fun durationMinutesFor(key: String): Int {
        val sp = jamaatTimeFor(key).split(":")
        val ep = endTimeFor(key).split(":")
        val sH = sp.getOrNull(0)?.toIntOrNull() ?: return durationMinutes
        val sM = sp.getOrNull(1)?.toIntOrNull() ?: 0
        val eH = ep.getOrNull(0)?.toIntOrNull() ?: return durationMinutes
        val eM = ep.getOrNull(1)?.toIntOrNull() ?: 0
        val startMin = sH * 60 + sM
        val endMin = eH * 60 + eM
        if (startMin == endMin) return durationMinutes
        val diff = if (endMin > startMin) endMin - startMin else (24 * 60 - startMin) + endMin
        return diff.coerceIn(5, 180)
    }
}

/**
 * Local-only, privacy-safe Automatic Prayer Silent Mode service.
 * Uses Android's standard Notification Policy (Do Not Disturb) access to silence the phone
 * during prayer (either automatically at calculated Waqt start + optional delay, OR at the
 * user's custom Mosque Jamaat times) and reliably restores the previous ringer state afterward.
 */
object PrayerAutoSilentService {

    const val ACTION_PRAYER_SILENT_START = "com.iqra.deenlipi.ACTION_PRAYER_SILENT_START"
    const val ACTION_PRAYER_SILENT_END = "com.iqra.deenlipi.ACTION_PRAYER_SILENT_END"

    private const val PREFS_NAME = "deenlipi_prayer_auto_silent"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_DURATION_MIN = "duration_min"
    private const val KEY_USE_CUSTOM_JAMAAT = "use_custom_jamaat"
    private const val KEY_DELAY_AFTER_WAQT = "delay_after_waqt"
    private const val KEY_PREV_RINGER_MODE = "prev_ringer_mode"
    private const val KEY_PREV_INTERRUPTION = "prev_interruption_filter"
    private const val KEY_PREV_RING_VOL = "prev_ring_volume"
    private const val KEY_PREV_NOTIF_VOL = "prev_notif_volume"
    private const val KEY_IS_SILENCED = "is_silenced_by_app"
    private const val KEY_SILENT_END_MS = "silent_end_epoch_ms"
    private const val KEY_OVERNIGHT_ENABLED = "overnight_enabled"
    private const val KEY_OVERNIGHT_START = "overnight_start_24"
    private const val KEY_OVERNIGHT_END = "overnight_end_24"

    private const val REQ_CODE_SILENT_START_BASE = 3600
    private const val REQ_CODE_OVERNIGHT_START = 3640
    private const val REQ_CODE_SILENT_END = 3650

    private val WAQT_KEYS = listOf(
        "fajr" to "ফজর",
        "dhuhr" to "যোহর",
        "asr" to "আসর",
        "maghrib" to "মাগরিব",
        "isha" to "ইশা"
    )

    fun hasDndPolicyAccess(context: Context): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            nm.isNotificationPolicyAccessGranted
        } else {
            true
        }
    }

    fun openDndPolicySettings(context: Context): Boolean {
        return runCatching {
            val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.isSuccess
    }

    fun getConfig(context: Context): PrayerAutoSilentConfig {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val endMs = p.getLong(KEY_SILENT_END_MS, 0L)
        val activeSilenced = p.getBoolean(KEY_IS_SILENCED, false) && endMs > System.currentTimeMillis()
        return PrayerAutoSilentConfig(
            enabled = p.getBoolean(KEY_ENABLED, false),
            durationMinutes = p.getInt(KEY_DURATION_MIN, 20).coerceIn(5, 60),
            useCustomJamaatTimes = p.getBoolean(KEY_USE_CUSTOM_JAMAAT, true),
            delayAfterWaqtMinutes = p.getInt(KEY_DELAY_AFTER_WAQT, 10).coerceIn(0, 45),
            fajrEnabled = p.getBoolean("waqt_fajr", true),
            dhuhrEnabled = p.getBoolean("waqt_dhuhr", true),
            asrEnabled = p.getBoolean("waqt_asr", true),
            maghribEnabled = p.getBoolean("waqt_maghrib", true),
            ishaEnabled = p.getBoolean("waqt_isha", true),
            fajrJamaat24 = p.getString("jamaat_fajr", "05:15") ?: "05:15",
            dhuhrJamaat24 = p.getString("jamaat_dhuhr", "13:15") ?: "13:15",
            asrJamaat24 = p.getString("jamaat_asr", "16:30") ?: "16:30",
            maghribJamaat24 = p.getString("jamaat_maghrib", "17:45") ?: "17:45",
            ishaJamaat24 = p.getString("jamaat_isha", "20:00") ?: "20:00",
            fajrEnd24 = p.getString("jamaat_end_fajr", "05:45") ?: "05:45",
            dhuhrEnd24 = p.getString("jamaat_end_dhuhr", "13:45") ?: "13:45",
            asrEnd24 = p.getString("jamaat_end_asr", "17:00") ?: "17:00",
            maghribEnd24 = p.getString("jamaat_end_maghrib", "18:10") ?: "18:10",
            ishaEnd24 = p.getString("jamaat_end_isha", "20:30") ?: "20:30",
            overnightSilentEnabled = p.getBoolean(KEY_OVERNIGHT_ENABLED, false),
            overnightStart24 = p.getString(KEY_OVERNIGHT_START, "22:00") ?: "22:00",
            overnightEnd24 = p.getString(KEY_OVERNIGHT_END, "05:00") ?: "05:00",
            syncWithMosque = p.getBoolean("sync_with_mosque", false),
            fajrBeforeMin = p.getInt("before_fajr", 5).coerceIn(0, 60),
            fajrAfterMin = p.getInt("after_fajr", 20).coerceIn(5, 120),
            dhuhrBeforeMin = p.getInt("before_dhuhr", 5).coerceIn(0, 60),
            dhuhrAfterMin = p.getInt("after_dhuhr", 25).coerceIn(5, 120),
            asrBeforeMin = p.getInt("before_asr", 5).coerceIn(0, 60),
            asrAfterMin = p.getInt("after_asr", 15).coerceIn(5, 120),
            maghribBeforeMin = p.getInt("before_maghrib", 3).coerceIn(0, 60),
            maghribAfterMin = p.getInt("after_maghrib", 15).coerceIn(5, 120),
            ishaBeforeMin = p.getInt("before_isha", 5).coerceIn(0, 60),
            ishaAfterMin = p.getInt("after_isha", 25).coerceIn(5, 120),
            isCurrentlySilencedByApp = activeSilenced,
            activeSilentEndEpochMs = if (activeSilenced) endMs else 0L
        )
    }

    fun saveConfig(context: Context, config: PrayerAutoSilentConfig): PrayerAutoSilentConfig {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, config.enabled)
            .putInt(KEY_DURATION_MIN, config.durationMinutes.coerceIn(5, 60))
            .putBoolean(KEY_USE_CUSTOM_JAMAAT, config.useCustomJamaatTimes)
            .putInt(KEY_DELAY_AFTER_WAQT, config.delayAfterWaqtMinutes.coerceIn(0, 45))
            .putBoolean("waqt_fajr", config.fajrEnabled)
            .putBoolean("waqt_dhuhr", config.dhuhrEnabled)
            .putBoolean("waqt_asr", config.asrEnabled)
            .putBoolean("waqt_maghrib", config.maghribEnabled)
            .putBoolean("waqt_isha", config.ishaEnabled)
            .putString("jamaat_fajr", config.fajrJamaat24)
            .putString("jamaat_dhuhr", config.dhuhrJamaat24)
            .putString("jamaat_asr", config.asrJamaat24)
            .putString("jamaat_maghrib", config.maghribJamaat24)
            .putString("jamaat_isha", config.ishaJamaat24)
            .putString("jamaat_end_fajr", config.fajrEnd24)
            .putString("jamaat_end_dhuhr", config.dhuhrEnd24)
            .putString("jamaat_end_asr", config.asrEnd24)
            .putString("jamaat_end_maghrib", config.maghribEnd24)
            .putString("jamaat_end_isha", config.ishaEnd24)
            .putBoolean(KEY_OVERNIGHT_ENABLED, config.overnightSilentEnabled)
            .putString(KEY_OVERNIGHT_START, config.overnightStart24)
            .putString(KEY_OVERNIGHT_END, config.overnightEnd24)
            .putBoolean("sync_with_mosque", config.syncWithMosque)
            .putInt("before_fajr", config.fajrBeforeMin.coerceIn(0, 60))
            .putInt("after_fajr", config.fajrAfterMin.coerceIn(5, 120))
            .putInt("before_dhuhr", config.dhuhrBeforeMin.coerceIn(0, 60))
            .putInt("after_dhuhr", config.dhuhrAfterMin.coerceIn(5, 120))
            .putInt("before_asr", config.asrBeforeMin.coerceIn(0, 60))
            .putInt("after_asr", config.asrAfterMin.coerceIn(5, 120))
            .putInt("before_maghrib", config.maghribBeforeMin.coerceIn(0, 60))
            .putInt("after_maghrib", config.maghribAfterMin.coerceIn(5, 120))
            .putInt("before_isha", config.ishaBeforeMin.coerceIn(0, 60))
            .putInt("after_isha", config.ishaAfterMin.coerceIn(5, 120))
            .apply()
        return getConfig(context)
    }

    /**
     * Shifts an "HH:mm" 24-hour time string by [deltaMinutes] cleanly across midnight boundaries.
     */
    fun shiftTime24(time24: String, deltaMinutes: Int): String {
        val parts = time24.trim().split(":")
        val h = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 5
        val m = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        val total = ((h * 60 + m + deltaMinutes) % (24 * 60) + (24 * 60)) % (24 * 60)
        return "%02d:%02d".format(total / 60, total % 60)
    }

    /**
     * Applies a mosque's synced 24h Jamaat timetable into the user's Auto-Silent windows ONLY when
     * [PrayerAutoSilentConfig.syncWithMosque] is enabled, preserving each waqt's individual
     * pre-prayer & post-prayer buffer minutes!
     */
    fun applySyncedMosqueJamaatSchedule(
        context: Context,
        fajr24: String,
        dhuhr24: String,
        asr24: String,
        maghrib24: String,
        isha24: String,
        settings: AppSettingsEntity
    ): PrayerAutoSilentConfig {
        val cur = getConfig(context)
        if (!cur.syncWithMosque) return cur
        val f = fajr24.ifBlank { cur.fajrJamaat24 }
        val d = dhuhr24.ifBlank { cur.dhuhrJamaat24 }
        val a = asr24.ifBlank { cur.asrJamaat24 }
        val m = maghrib24.ifBlank { cur.maghribJamaat24 }
        val i = isha24.ifBlank { cur.ishaJamaat24 }
        val (fStart, fEnd, _) = cur.effectiveWindowFor("fajr", f)
        val (dStart, dEnd, _) = cur.effectiveWindowFor("dhuhr", d)
        val (aStart, aEnd, _) = cur.effectiveWindowFor("asr", a)
        val (mStart, mEnd, _) = cur.effectiveWindowFor("maghrib", m)
        val (iStart, iEnd, _) = cur.effectiveWindowFor("isha", i)
        val updated = saveConfig(
            context,
            cur.copy(
                useCustomJamaatTimes = true,
                fajrJamaat24 = fStart, fajrEnd24 = fEnd,
                dhuhrJamaat24 = dStart, dhuhrEnd24 = dEnd,
                asrJamaat24 = aStart, asrEnd24 = aEnd,
                maghribJamaat24 = mStart, maghribEnd24 = mEnd,
                ishaJamaat24 = iStart, ishaEnd24 = iEnd
            )
        )
        syncAutoSilentAlarms(context, settings)
        return updated
    }

    /**
     * Switches phone to Silent / Alarms-only DND for [durationMinutes] and schedules automatic restore.
     */
    fun activateSilentNow(
        context: Context,
        durationMinutes: Int = getConfig(context).durationMinutes,
        waqtLabelBn: String = "নামাজ",
        exactEndEpochMs: Long? = null
    ): Result<Long> {
        if (!hasDndPolicyAccess(context)) {
            return Result.failure(IllegalStateException("অটো-সাইলেন্টের জন্য Do Not Disturb অনুমতি প্রয়োজন"))
        }
        return runCatching {
            val now = System.currentTimeMillis()
            val safeDuration = durationMinutes.coerceIn(5, 720)
            val endEpoch = if (exactEndEpochMs != null && exactEndEpochMs > now + 15_000L) {
                exactEndEpochMs
            } else if (exactEndEpochMs != null && exactEndEpochMs <= now + 15_000L) {
                // Window already expired (e.g., device was powered off) — ensure ringer is normal and skip silencing
                restoreRingerMode(context)
                return@runCatching now
            } else {
                now + safeDuration * 60_000L
            }

            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager

            // Preserve original user ringer, DND filter, and stream volumes when entering fresh silent window
            if (!prefs.getBoolean(KEY_IS_SILENCED, false)) {
                val prevRinger = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
                val prevRingVol = runCatching { audioManager?.getStreamVolume(AudioManager.STREAM_RING) ?: -1 }.getOrDefault(-1)
                val prevNotifVol = runCatching { audioManager?.getStreamVolume(AudioManager.STREAM_NOTIFICATION) ?: -1 }.getOrDefault(-1)
                val prevFilter = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && nm != null) {
                    nm.currentInterruptionFilter
                } else {
                    NotificationManager.INTERRUPTION_FILTER_ALL
                }
                prefs.edit()
                    .putInt(KEY_PREV_RINGER_MODE, prevRinger)
                    .putInt(KEY_PREV_RING_VOL, prevRingVol)
                    .putInt(KEY_PREV_NOTIF_VOL, prevNotifVol)
                    .putInt(KEY_PREV_INTERRUPTION, prevFilter)
                    .apply()
            }

            // OEM-safe multi-layer silence:
            // 1. Set ringerMode SILENT & mute STREAM_RING + STREAM_NOTIFICATION first
            //    (prevents Xiaomi/Samsung/Oppo/Vivo from overriding DND when ringerMode changes).
            // 2. Finally set INTERRUPTION_FILTER_NONE (Total Silence) so even repeat/starred callers cannot ring during Salah.
            runCatching { audioManager?.ringerMode = AudioManager.RINGER_MODE_SILENT }
            runCatching { audioManager?.setStreamVolume(AudioManager.STREAM_RING, 0, 0) }
            runCatching { audioManager?.setStreamVolume(AudioManager.STREAM_NOTIFICATION, 0, 0) }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                runCatching { audioManager?.adjustStreamVolume(AudioManager.STREAM_RING, AudioManager.ADJUST_MUTE, 0) }
                runCatching { audioManager?.adjustStreamVolume(AudioManager.STREAM_NOTIFICATION, AudioManager.ADJUST_MUTE, 0) }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && nm != null) {
                runCatching { nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_NONE) }
            }

            prefs.edit()
                .putBoolean(KEY_IS_SILENCED, true)
                .putLong(KEY_SILENT_END_MS, endEpoch)
                .apply()

            scheduleRestoreAlarm(context, endEpoch, waqtLabelBn)
            endEpoch
        }
    }

    /**
     * Restores the phone back to the user's pre-prayer ringer / DND mode.
     */
    fun restoreRingerMode(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val wasSilenced = prefs.getBoolean(KEY_IS_SILENCED, false)
        cancelRestoreAlarm(context)
        if (!wasSilenced) return false

        val prevRinger = prefs.getInt(KEY_PREV_RINGER_MODE, AudioManager.RINGER_MODE_NORMAL)
        val prevRingVol = prefs.getInt(KEY_PREV_RING_VOL, -1)
        val prevNotifVol = prefs.getInt(KEY_PREV_NOTIF_VOL, -1)
        val prevFilter = prefs.getInt(KEY_PREV_INTERRUPTION, NotificationManager.INTERRUPTION_FILTER_ALL)

        if (hasDndPolicyAccess(context)) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && nm != null) {
                runCatching { nm.setInterruptionFilter(prevFilter) }
            }
            runCatching { audioManager?.ringerMode = prevRinger }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                runCatching { audioManager?.adjustStreamVolume(AudioManager.STREAM_RING, AudioManager.ADJUST_UNMUTE, 0) }
                runCatching { audioManager?.adjustStreamVolume(AudioManager.STREAM_NOTIFICATION, AudioManager.ADJUST_UNMUTE, 0) }
            }
            if (prevRinger == AudioManager.RINGER_MODE_NORMAL) {
                if (prevRingVol > 0) {
                    runCatching { audioManager?.setStreamVolume(AudioManager.STREAM_RING, prevRingVol, 0) }
                }
                if (prevNotifVol > 0) {
                    runCatching { audioManager?.setStreamVolume(AudioManager.STREAM_NOTIFICATION, prevNotifVol, 0) }
                }
            }
        }

        prefs.edit()
            .putBoolean(KEY_IS_SILENCED, false)
            .putLong(KEY_SILENT_END_MS, 0L)
            .apply()
        return true
    }

    fun computeNextTriggerEpochForWaqt(
        waqtKey: String,
        config: PrayerAutoSilentConfig,
        settings: AppSettingsEntity,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        if (!config.isWaqtEnabled(waqtKey)) return null
        return if (config.useCustomJamaatTimes) {
            val time24 = config.jamaatTimeFor(waqtKey)
            val parts = time24.split(":")
            val hour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: return null
            val min = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
            val tz = PrayerTimesService.resolveLocation(settings).timeZone
            val cal = Calendar.getInstance(tz).apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, min)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (cal.timeInMillis <= nowMillis + 15_000L) {
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
            cal.timeInMillis
        } else {
            val delayMs = config.delayAfterWaqtMinutes.coerceIn(0, 45) * 60_000L
            val todayEpochs = PrayerTimesService.computeDayPrayerEpochs(nowMillis, settings)
            val tomorrowEpochs = PrayerTimesService.computeDayPrayerEpochs(nowMillis + 86_400_000L, settings)
            val todayTarget = epochForKey(todayEpochs, waqtKey) + delayMs
            val tomorrowTarget = epochForKey(tomorrowEpochs, waqtKey) + delayMs
            if (todayTarget > nowMillis + 15_000L) todayTarget else tomorrowTarget
        }
    }

    /**
     * Computes the next start epoch and duration (in minutes, clamped to 5..720) for the daily overnight
     * auto-silent schedule in [timeZone]. Handles midnight rollover cleanly (e.g. 22:00 -> 05:00).
     */
    fun computeNextOvernightWindow(
        start24: String,
        end24: String,
        timeZone: TimeZone = TimeZone.getDefault(),
        nowMillis: Long = System.currentTimeMillis()
    ): Pair<Long, Int>? {
        val startParts = start24.split(":")
        val endParts = end24.split(":")
        val sH = startParts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: return null
        val sM = startParts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        val eH = endParts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: return null
        val eM = endParts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0

        val startMinOfDay = sH * 60 + sM
        val endMinOfDay = eH * 60 + eM
        if (startMinOfDay == endMinOfDay) return null

        val durationMin = if (endMinOfDay > startMinOfDay) {
            endMinOfDay - startMinOfDay
        } else {
            (24 * 60 - startMinOfDay) + endMinOfDay
        }.coerceIn(5, 720)

        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, sH)
            set(Calendar.MINUTE, sM)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= nowMillis + 15_000L) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis to durationMin
    }

    fun syncAutoSilentAlarms(context: Context, settings: AppSettingsEntity) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        for (idx in WAQT_KEYS.indices) {
            cancelAlarm(context, alarmManager, ACTION_PRAYER_SILENT_START, REQ_CODE_SILENT_START_BASE + idx)
        }
        cancelAlarm(context, alarmManager, ACTION_PRAYER_SILENT_START, REQ_CODE_OVERNIGHT_START)

        val now = System.currentTimeMillis()
        // Self-heal: if an earlier silent window expired while the device was asleep/restarted, restore ringer now
        val rawPrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val storedEnd = rawPrefs.getLong(KEY_SILENT_END_MS, 0L)
        if (rawPrefs.getBoolean(KEY_IS_SILENCED, false) && storedEnd in 1L..now) {
            restoreRingerMode(context)
        }

        val config = getConfig(context)
        if ((!config.enabled && !config.overnightSilentEnabled) || !hasDndPolicyAccess(context)) return

        if (config.enabled) {
            val tz = PrayerTimesService.resolveLocation(settings).timeZone
            WAQT_KEYS.forEachIndexed { idx, (key, nameBn) ->
                val durMin = config.durationMinutesFor(key)
                // If user is currently inside this waqt's silent window and not yet silenced, engage immediately
                if (config.isWaqtEnabled(key) && !config.isCurrentlySilencedByApp) {
                    val todayStart: Long? = if (config.useCustomJamaatTimes) {
                        val sp = config.jamaatTimeFor(key).split(":")
                        val sH = sp.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23)
                        val sM = sp.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59)
                        if (sH != null && sM != null) {
                            Calendar.getInstance(tz).apply {
                                timeInMillis = now
                                set(Calendar.HOUR_OF_DAY, sH)
                                set(Calendar.MINUTE, sM)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }.timeInMillis
                        } else null
                    } else {
                        val delayMs = config.delayAfterWaqtMinutes.coerceIn(0, 45) * 60_000L
                        epochForKey(PrayerTimesService.computeDayPrayerEpochs(now, settings), key) + delayMs
                    }
                    if (todayStart != null) {
                        val effectiveDur = if (config.useCustomJamaatTimes) durMin else config.durationMinutes
                        val todayEnd = todayStart + effectiveDur * 60_000L
                        if (now in todayStart until (todayEnd - 15_000L)) {
                            activateSilentNow(
                                context = context,
                                durationMinutes = effectiveDur,
                                waqtLabelBn = nameBn,
                                exactEndEpochMs = todayEnd
                            )
                        }
                    }
                }

                val triggerAt = computeNextTriggerEpochForWaqt(key, config, settings, now) ?: return@forEachIndexed
                val exactEnd = triggerAt + durMin * 60_000L
                val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
                    action = ACTION_PRAYER_SILENT_START
                    putExtra("waqtKey", key)
                    putExtra("waqtNameBn", nameBn)
                    putExtra("durationMinutes", durMin)
                    putExtra("exactEndEpochMs", exactEnd)
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    REQ_CODE_SILENT_START_BASE + idx,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                scheduleAlarmSafely(context, alarmManager, triggerAt, pi)
            }
        }

        if (config.overnightSilentEnabled) {
            val tz = PrayerTimesService.resolveLocation(settings).timeZone
            val window = computeNextOvernightWindow(config.overnightStart24, config.overnightEnd24, tz, now)
            if (window != null) {
                val (startEpoch, durationMin) = window
                val exactEnd = startEpoch + durationMin * 60_000L
                val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
                    action = ACTION_PRAYER_SILENT_START
                    putExtra("waqtKey", "overnight")
                    putExtra("waqtNameBn", "রাতের সাইলেন্ট")
                    putExtra("durationMinutes", durationMin)
                    putExtra("exactEndEpochMs", exactEnd)
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    REQ_CODE_OVERNIGHT_START,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                scheduleAlarmSafely(context, alarmManager, startEpoch, pi)
            }
        }
    }

    private fun scheduleRestoreAlarm(context: Context, endEpochMs: Long, waqtLabelBn: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ACTION_PRAYER_SILENT_END
            putExtra("waqtNameBn", waqtLabelBn)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_CODE_SILENT_END,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleAlarmSafely(context, alarmManager, endEpochMs, pi)
    }

    private fun cancelRestoreAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        cancelAlarm(context, alarmManager, ACTION_PRAYER_SILENT_END, REQ_CODE_SILENT_END)
    }

    private fun scheduleAlarmSafely(
        context: Context,
        alarmManager: AlarmManager,
        triggerAt: Long,
        pi: PendingIntent
    ) {
        val canExact = ReminderService.canScheduleExactAlarms(context)
        try {
            if (canExact) {
                // setAlarmClock bypasses OEM Doze batching on Samsung/Xiaomi/Realme/Vivo for exact-to-the-minute silent start & end
                val showIntent = context.packageManager?.getLaunchIntentForPackage(context.packageName)?.let {
                    PendingIntent.getActivity(
                        context,
                        3699,
                        it,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                }
                alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAt, showIntent), pi)
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                } else {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                }
            }
        } catch (se: SecurityException) {
            if (BuildConfig.DEBUG) se.printStackTrace()
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                } else {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                }
            }
        }
    }

    private fun cancelAlarm(context: Context, alarmManager: AlarmManager, actionStr: String, reqCode: Int) {
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = actionStr
        }
        val pi = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    private fun epochForKey(epochs: DayPrayerEpochs, key: String): Long = when (key) {
        "fajr" -> epochs.fajrEpoch
        "dhuhr" -> epochs.dhuhrEpoch
        "asr" -> epochs.asrEpoch
        "maghrib" -> epochs.maghribEpoch
        else -> epochs.ishaEpoch
    }

    fun formatEndTimeBn(
        endEpochMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        if (endEpochMs <= 0L) return ""
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = endEpochMs }
        val h24 = "%02d:%02d".format(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
        return BengaliFormat.formatTime24ToBn12(h24)
    }
}
