package com.iqra.deenlipi.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.os.Build
import android.os.SystemClock
import android.widget.RemoteViews
import androidx.annotation.VisibleForTesting
import androidx.core.content.ContextCompat
import com.iqra.deenlipi.MainActivity
import com.iqra.deenlipi.R
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.services.AudioPlaybackUiState
import com.iqra.deenlipi.services.DeenlipiAudioController
import com.iqra.deenlipi.services.IslamicCalendarService
import com.iqra.deenlipi.services.LocationLookupService
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.services.QuranService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class DeenlipiWidgetSnapshot(
    val hijriDateBn: String,
    val bengaliDateBn: String,
    val gregorianDateBn: String,
    val sunriseBn: String,
    val sunsetBn: String,
    val locationNameBn: String,
    val waqtLineBn: String,
    val remainingSeconds: Long = 0L,
    val countdownLabelBn: String = "",
    val countdownFormattedBn: String = "",
    val fajrTimeBn: String = "০৫:১৩",
    val dhuhrTimeBn: String = "১১:৫৬",
    val asrTimeBn: String = "০৩:৪০",
    val maghribTimeBn: String = "০৫:১৭",
    val ishaTimeBn: String = "০৬:৩৬",
    val activeWaqtKey: String = "fajr",
    val activeWaqtNameBn: String = "ফজর"
)

enum class WidgetPinResult {
    PIN_REQUESTED,
    UNSUPPORTED_LAUNCHER,
    FAILED
}

enum class DeenlipiWidgetStyle(
    val id: String,
    val titleBn: String,
    val isDark: Boolean
) {
    EMERALD_ROYAL("EMERALD_ROYAL", "রয়্যাল এমেরাল্ড", true),
    IVORY_MINIMAL("IVORY_MINIMAL", "সাদা মিনিমাল", false),
    MIDNIGHT_DARK("MIDNIGHT_DARK", "তাহাজ্জুদ ডার্ক", true),
    DAWN_GOLD("DAWN_GOLD", "সোনালি ফজর", true);

    companion object {
        fun fromId(id: String?): DeenlipiWidgetStyle =
            entries.firstOrNull { it.id == id } ?: EMERALD_ROYAL
    }
}

/**
 * Resizable Android Home Screen Widget displaying Hijri/Bengali/Gregorian dates,
 * sunrise & sunset, user's exact locality, active prayer waqt & range, and 5 quick-launch shortcuts.
 */
class DeenlipiHomeWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        if (appWidgetIds.isEmpty()) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateWidgetIdsSync(context.applicationContext, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult?.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val appContext = context.applicationContext
        when (intent.action) {
            ACTION_WIDGET_TASBIH_TAP -> {
                incrementWidgetTasbih(appContext)
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val manager = AppWidgetManager.getInstance(appContext)
                        val ids = manager.getAppWidgetIds(
                            ComponentName(appContext, DeenlipiHomeWidgetProvider::class.java)
                        )
                        if (ids.isNotEmpty()) {
                            updateWidgetIdsSync(appContext, manager, ids)
                        }
                    } finally {
                        pendingResult?.finish()
                    }
                }
            }
            ACTION_WIDGET_REFRESH -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val manager = AppWidgetManager.getInstance(appContext)
                        val ids = manager.getAppWidgetIds(
                            ComponentName(appContext, DeenlipiHomeWidgetProvider::class.java)
                        )
                        if (ids.isNotEmpty()) {
                            updateWidgetIdsSync(appContext, manager, ids)
                        }
                    } finally {
                        pendingResult?.finish()
                    }
                }
            }
            ACTION_WIDGET_AUDIO_PREV, ACTION_WIDGET_AUDIO_NEXT -> {
                val delta = if (intent.action == ACTION_WIDGET_AUDIO_NEXT) 1 else -1
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val surahs = QuranService.getSurahsMeta(appContext)
                        val dao = DeenlipiDatabase.getInstance(appContext).dao()
                        val settings = runCatching { dao.getSettingsOnce() }.getOrNull()
                        val lastRead = runCatching { dao.getQuranLastReadOnce() }.getOrNull()
                        withContext(Dispatchers.Main) {
                            val current = DeenlipiAudioController.uiState.value
                            val baseSurahNo = current.surahNumber.takeIf { it in 1..114 }
                                ?: lastRead?.surahNumber?.takeIf { it in 1..114 }
                                ?: 1
                            val nextNo = ((baseSurahNo - 1 + delta + 114) % 114) + 1
                            val target = surahs.firstOrNull { it.number == nextNo } ?: surahs.firstOrNull()
                            if (target != null) {
                                DeenlipiAudioController.playQuranSurah(
                                    context = appContext,
                                    surah = target,
                                    allSurahs = surahs,
                                    reciterId = settings?.lastAudioReciterId?.ifBlank { "alafasy" } ?: "alafasy"
                                )
                            }
                        }
                        val manager = AppWidgetManager.getInstance(appContext)
                        val ids = manager.getAppWidgetIds(
                            ComponentName(appContext, DeenlipiHomeWidgetProvider::class.java)
                        )
                        if (ids.isNotEmpty()) {
                            updateWidgetIdsSync(appContext, manager, ids)
                        }
                    } finally {
                        pendingResult?.finish()
                    }
                }
            }
            ACTION_WIDGET_AUDIO_TOGGLE -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val surahs = QuranService.getSurahsMeta(appContext)
                        val dao = DeenlipiDatabase.getInstance(appContext).dao()
                        val settings = runCatching { dao.getSettingsOnce() }.getOrNull()
                        val lastRead = runCatching { dao.getQuranLastReadOnce() }.getOrNull()
                        withContext(Dispatchers.Main) {
                            val current = DeenlipiAudioController.uiState.value
                            if (current.hasActiveTrack) {
                                DeenlipiAudioController.togglePlayPause(appContext, surahs)
                            } else {
                                val target = surahs.firstOrNull { it.number == (lastRead?.surahNumber ?: 1) }
                                    ?: surahs.firstOrNull()
                                if (target != null) {
                                    DeenlipiAudioController.playQuranSurah(
                                        context = appContext,
                                        surah = target,
                                        allSurahs = surahs,
                                        reciterId = settings?.lastAudioReciterId?.ifBlank { "alafasy" } ?: "alafasy"
                                    )
                                }
                            }
                        }
                        val manager = AppWidgetManager.getInstance(appContext)
                        val ids = manager.getAppWidgetIds(
                            ComponentName(appContext, DeenlipiHomeWidgetProvider::class.java)
                        )
                        if (ids.isNotEmpty()) {
                            updateWidgetIdsSync(appContext, manager, ids)
                        }
                    } finally {
                        pendingResult?.finish()
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_WIDGET_REFRESH = "com.iqra.deenlipi.action.WIDGET_REFRESH"
        const val ACTION_WIDGET_TASBIH_TAP = "com.iqra.deenlipi.action.WIDGET_TASBIH_TAP"
        const val ACTION_WIDGET_AUDIO_TOGGLE = "com.iqra.deenlipi.action.WIDGET_AUDIO_TOGGLE"
        const val ACTION_WIDGET_AUDIO_PREV = "com.iqra.deenlipi.action.WIDGET_AUDIO_PREV"
        const val ACTION_WIDGET_AUDIO_NEXT = "com.iqra.deenlipi.action.WIDGET_AUDIO_NEXT"
        const val EXTRA_WIDGET_DESTINATION = "extra_widget_destination"

        const val DEST_HOME = "home"
        const val DEST_QURAN = "quran"
        const val DEST_PRAYER = "prayer"
        const val DEST_RIJALUL_FAJR = "rijalul_fajr"
        const val DEST_DUA = "dua"
        const val DEST_TASBIH = "tasbih"

        private const val WIDGET_PREFS = "deenlipi_home_widget_prefs"
        private const val KEY_WIDGET_STYLE = "widget_style_id"
        private const val KEY_TASBIH_STAGE = "widget_tasbih_stage"
        private const val KEY_TASBIH_COUNT = "widget_tasbih_count"

        private val WIDGET_TASBIH_STAGES = listOf(
            "সুবহানাল্লাহ" to 33,
            "আলহামদুলিল্লাহ" to 33,
            "আল্লাহু আকবার" to 34
        )

        fun getWidgetTasbihState(context: Context): Triple<String, Int, Int> {
            val prefs = context.applicationContext.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
            val stageIdx = prefs.getInt(KEY_TASBIH_STAGE, 0).coerceIn(0, WIDGET_TASBIH_STAGES.lastIndex)
            val (phrase, target) = WIDGET_TASBIH_STAGES[stageIdx]
            val count = prefs.getInt(KEY_TASBIH_COUNT, 0).coerceIn(0, target)
            return Triple(phrase, count, target)
        }

        fun incrementWidgetTasbih(context: Context) {
            val prefs = context.applicationContext.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
            var stageIdx = prefs.getInt(KEY_TASBIH_STAGE, 0).coerceIn(0, WIDGET_TASBIH_STAGES.lastIndex)
            val target = WIDGET_TASBIH_STAGES[stageIdx].second
            var count = prefs.getInt(KEY_TASBIH_COUNT, 0) + 1
            if (count > target) {
                stageIdx = (stageIdx + 1) % WIDGET_TASBIH_STAGES.size
                count = 1
            }
            prefs.edit()
                .putInt(KEY_TASBIH_STAGE, stageIdx)
                .putInt(KEY_TASBIH_COUNT, count)
                .apply()
        }

        fun getSavedWidgetStyle(context: Context): DeenlipiWidgetStyle {
            val saved = context.applicationContext
                .getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
                .getString(KEY_WIDGET_STYLE, DeenlipiWidgetStyle.EMERALD_ROYAL.id)
            return DeenlipiWidgetStyle.fromId(saved)
        }

        fun saveWidgetStyle(context: Context, style: DeenlipiWidgetStyle) {
            context.applicationContext
                .getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_WIDGET_STYLE, style.id)
                .apply()
            refreshAllWidgets(context)
        }

        fun formatRemainingCountdownBn(seconds: Long): String {
            val safe = seconds.coerceAtLeast(0L)
            val hrs = safe / 3600L
            val mins = (safe % 3600L) / 60L
            val secs = safe % 60L
            val clock = if (hrs > 0) {
                "%02d:%02d:%02d".format(hrs, mins, secs)
            } else {
                "%02d:%02d".format(mins, secs)
            }
            return "বাকি ${BengaliFormat.toBengaliDigits(clock)}"
        }

        /**
         * Pure, unit-testable snapshot calculator shared by the widget and tests.
         */
        fun buildSnapshot(
            settings: AppSettingsEntity,
            nowMillis: Long = System.currentTimeMillis()
        ): DeenlipiWidgetSnapshot {
            val timeline = IslamicCalendarService.computeCompleteDayTimeline(
                targetDayMillis = nowMillis,
                settings = settings,
                nowMillis = nowMillis
            )
            val schedule = PrayerTimesService.getPrayerSchedule(settings, nowMillis)
            val activeFard = timeline.fardPrayers.firstOrNull { it.isActiveNow }
            val nextFard = timeline.fardPrayers.firstOrNull { it.isNext }
            val activePeriod = schedule.activePeriod
            val remainingSec = (activePeriod?.remainingSeconds ?: schedule.countdownSeconds).coerceAtLeast(0L)
            val countdownLabel = activePeriod?.countdownLabelBn ?: "পরবর্তী ${schedule.nextPrayerNameBn} বাকি"

            val waqtLine = when {
                timeline.isCurrentlyForbidden ->
                    "${timeline.currentWaqtNameBn} · পরবর্তী ${schedule.nextPrayerNameBn}"
                activeFard != null ->
                    "${activeFard.nameBn} ${activeFard.rangeLabelBn}"
                else ->
                    "পরবর্তী ${schedule.nextPrayerNameBn} ${schedule.nextPrayerTimeBn12}"
            }

            fun compactTimeBn(raw: String): String = raw
                .replace("ভোর ", "")
                .replace("সকাল ", "")
                .replace("দুপুর ", "")
                .replace("বিকেল ", "")
                .replace("সন্ধ্যা ", "")
                .replace("রাত ", "")
                .trim()

            val prayerMap = schedule.prayers.associateBy { it.key }
            val resolvedActiveKey = when {
                activeFard != null -> activeFard.key
                nextFard != null -> nextFard.key
                else -> schedule.prayers.firstOrNull { it.isNext }?.key ?: "fajr"
            }
            val resolvedActiveNameBn = prayerMap[resolvedActiveKey]?.nameBn ?: schedule.nextPrayerNameBn

            return DeenlipiWidgetSnapshot(
                hijriDateBn = timeline.calendarDay.hijri.formattedBn,
                bengaliDateBn = timeline.calendarDay.bengali.formattedBn,
                gregorianDateBn = "${timeline.calendarDay.dayOfWeekBn}, ${timeline.calendarDay.gregorianFormattedBn}",
                sunriseBn = "সূর্যোদয় ${compactTimeBn(timeline.sunriseTimeBn12)}",
                sunsetBn = "সূর্যাস্ত ${compactTimeBn(timeline.sunsetTimeBn12)}",
                locationNameBn = timeline.locationLabelBn,
                waqtLineBn = waqtLine,
                remainingSeconds = remainingSec,
                countdownLabelBn = countdownLabel,
                countdownFormattedBn = formatRemainingCountdownBn(remainingSec),
                fajrTimeBn = compactTimeBn(prayerMap["fajr"]?.timeBn12.orEmpty()),
                dhuhrTimeBn = compactTimeBn(prayerMap["dhuhr"]?.timeBn12.orEmpty()),
                asrTimeBn = compactTimeBn(prayerMap["asr"]?.timeBn12.orEmpty()),
                maghribTimeBn = compactTimeBn(prayerMap["maghrib"]?.timeBn12.orEmpty()),
                ishaTimeBn = compactTimeBn(prayerMap["isha"]?.timeBn12.orEmpty()),
                activeWaqtKey = resolvedActiveKey,
                activeWaqtNameBn = resolvedActiveNameBn
            )
        }

        fun getActiveWidgetCount(context: Context): Int {
            return runCatching {
                val appContext = context.applicationContext
                val manager = AppWidgetManager.getInstance(appContext)
                manager.getAppWidgetIds(
                    ComponentName(appContext, DeenlipiHomeWidgetProvider::class.java)
                ).size
            }.getOrDefault(0)
        }

        fun isDirectPinSupported(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            return runCatching {
                val manager = AppWidgetManager.getInstance(context.applicationContext)
                manager.isRequestPinAppWidgetSupported
            }.getOrDefault(false)
        }

        /**
         * Requests Android launcher (API 26+) to show the native 1-tap "Add widget to Home screen"
         * dialog directly from inside the app so users don't have to hunt through launcher widgets.
         */
        fun requestPinHomeWidget(context: Context): WidgetPinResult {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                return WidgetPinResult.UNSUPPORTED_LAUNCHER
            }
            return runCatching {
                val appContext = context.applicationContext
                val manager = AppWidgetManager.getInstance(appContext)
                if (!manager.isRequestPinAppWidgetSupported) {
                    return WidgetPinResult.UNSUPPORTED_LAUNCHER
                }
                val provider = ComponentName(appContext, DeenlipiHomeWidgetProvider::class.java)
                val pinnedCallbackIntent = Intent(appContext, DeenlipiHomeWidgetProvider::class.java).apply {
                    action = ACTION_WIDGET_REFRESH
                }
                val successCallback = PendingIntent.getBroadcast(
                    appContext,
                    4198,
                    pinnedCallbackIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val accepted = manager.requestPinAppWidget(provider, null, successCallback)
                if (accepted) WidgetPinResult.PIN_REQUESTED else WidgetPinResult.UNSUPPORTED_LAUNCHER
            }.getOrDefault(WidgetPinResult.FAILED)
        }

        fun refreshAllWidgets(context: Context) {
            val appContext = context.applicationContext
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    val manager = AppWidgetManager.getInstance(appContext)
                    val ids = manager.getAppWidgetIds(
                        ComponentName(appContext, DeenlipiHomeWidgetProvider::class.java)
                    )
                    if (ids.isNotEmpty()) {
                        updateWidgetIdsSync(appContext, manager, ids)
                    }
                }
            }
        }

        private suspend fun updateWidgetIdsSync(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            LocationLookupService.syncCachedAreaToPrayerService(context)
            val settings = runCatching {
                DeenlipiDatabase.getInstance(context).dao().getSettingsOnce()
            }.getOrNull() ?: AppSettingsEntity()

            val snapshot = buildSnapshot(settings, System.currentTimeMillis())
            val style = getSavedWidgetStyle(context)
            val audioState = DeenlipiAudioController.uiState.value

            appWidgetIds.forEach { widgetId ->
                val views = buildRemoteViews(context, snapshot, style, audioState)
                appWidgetManager.updateAppWidget(widgetId, views)
            }
            // Schedule an exact boundary refresh so Chronometer NEVER counts into negative numbers (-00:47)
            scheduleBoundaryRefresh(context, snapshot.remainingSeconds)
        }

        private fun scheduleBoundaryRefresh(context: Context, remainingSeconds: Long) {
            runCatching {
                val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
                val delayMs = (remainingSeconds.coerceAtLeast(15L) * 1000L) + 1500L
                val triggerAt = System.currentTimeMillis() + delayMs
                val intent = Intent(context, DeenlipiHomeWidgetProvider::class.java).apply {
                    action = ACTION_WIDGET_REFRESH
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    4199,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (com.iqra.deenlipi.services.ReminderService.canScheduleExactAlarms(context)) {
                        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                    } else {
                        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                    }
                } else {
                    am.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                }
            }
        }

        @VisibleForTesting
        internal fun buildRemoteViews(
            context: Context,
            snapshot: DeenlipiWidgetSnapshot,
            style: DeenlipiWidgetStyle,
            audioState: AudioPlaybackUiState = DeenlipiAudioController.uiState.value
        ): RemoteViews {
            val rootBgRes = when (style) {
                DeenlipiWidgetStyle.EMERALD_ROYAL -> R.drawable.bg_widget_style_emerald
                DeenlipiWidgetStyle.IVORY_MINIMAL -> R.drawable.bg_widget_deenlipi_card
                DeenlipiWidgetStyle.MIDNIGHT_DARK -> R.drawable.bg_widget_style_midnight
                DeenlipiWidgetStyle.DAWN_GOLD -> R.drawable.bg_widget_style_dawn
            }
            val waqtBgRes = if (style.isDark) R.drawable.bg_widget_waqt_strip_dark else R.drawable.bg_widget_waqt_strip
            val pillBgRes = if (style.isDark) R.drawable.bg_widget_icon_pill_dark else R.drawable.bg_widget_icon_pill
            val primaryColor = if (style.isDark) android.graphics.Color.parseColor("#FFFFFF") else android.graphics.Color.parseColor("#08352E")
            val accentColor = when (style) {
                DeenlipiWidgetStyle.EMERALD_ROYAL -> android.graphics.Color.parseColor("#DFC186")
                DeenlipiWidgetStyle.MIDNIGHT_DARK -> android.graphics.Color.parseColor("#E7C888")
                DeenlipiWidgetStyle.DAWN_GOLD -> android.graphics.Color.parseColor("#FBE0A2")
                DeenlipiWidgetStyle.IVORY_MINIMAL -> android.graphics.Color.parseColor("#08352E")
            }
            val mutedColor = if (style.isDark) android.graphics.Color.parseColor("#D6E7E0") else android.graphics.Color.parseColor("#475569")
            val sunriseColor = if (style.isDark) accentColor else android.graphics.Color.parseColor("#9A6B00")
            val locColor = if (style.isDark) accentColor else android.graphics.Color.parseColor("#0F6B50")
            val iconTintColor = if (style.isDark) android.graphics.Color.parseColor("#FFF8E8") else android.graphics.Color.parseColor("#0B4D40")
            val countdownColor = if (style.isDark) accentColor else android.graphics.Color.parseColor("#9A6B00")
            val countdownBaseElapsed = SystemClock.elapsedRealtime() + (snapshot.remainingSeconds.coerceAtLeast(1L) * 1000L)
            val audioStatusLabel = if (audioState.hasActiveTrack) {
                audioState.titleBn.ifBlank { "সূরা আল-ফাতিহা" }
            } else {
                "সূরা আল-ফাতিহা"
            }

            val waqtColumns = listOf(
                Triple("fajr", R.id.widget_waqt_col_fajr, R.id.widget_lbl_fajr to R.id.widget_time_fajr),
                Triple("dhuhr", R.id.widget_waqt_col_dhuhr, R.id.widget_lbl_dhuhr to R.id.widget_time_dhuhr),
                Triple("asr", R.id.widget_waqt_col_asr, R.id.widget_lbl_asr to R.id.widget_time_asr),
                Triple("maghrib", R.id.widget_waqt_col_maghrib, R.id.widget_lbl_maghrib to R.id.widget_time_maghrib),
                Triple("isha", R.id.widget_waqt_col_isha, R.id.widget_lbl_isha to R.id.widget_time_isha)
            )
            val activePillBg = if (style.isDark) R.drawable.bg_widget_icon_pill_dark else R.drawable.bg_widget_icon_pill

            val (tasbihPhrase, tasbihCount, tasbihTarget) = getWidgetTasbihState(context)
            val roundedLogoBitmap = createRoundedLogoBitmap(context)

            return RemoteViews(context.packageName, R.layout.widget_deenlipi_home).apply {
                if (roundedLogoBitmap != null) {
                    setImageViewBitmap(R.id.widget_brand_logo, roundedLogoBitmap)
                }
                setInt(R.id.widget_root, "setBackgroundResource", rootBgRes)
                setInt(R.id.widget_countdown_box, "setBackgroundResource", waqtBgRes)
                setInt(R.id.widget_tasbih_box, "setBackgroundResource", waqtBgRes)
                setInt(R.id.widget_next_waqts_strip, "setBackgroundResource", 0)
                setInt(R.id.widget_next_waqt_1_box, "setBackgroundResource", waqtBgRes)
                setInt(R.id.widget_next_waqt_2_box, "setBackgroundResource", waqtBgRes)
                setInt(R.id.widget_audio_strip, "setBackgroundResource", waqtBgRes)
                listOf(
                    R.id.widget_btn_quran,
                    R.id.widget_btn_tasbih,
                    R.id.widget_btn_dua,
                    R.id.widget_btn_rijalul
                ).forEach { btnId ->
                    setInt(btnId, "setBackgroundResource", pillBgRes)
                    setTextColor(btnId, primaryColor)
                }

                // Theme-matched crisp icon tinting
                listOf(
                    R.id.widget_refresh_btn,
                    R.id.widget_audio_icon,
                    R.id.widget_btn_audio_toggle
                ).forEach { iconId ->
                    setInt(iconId, "setColorFilter", iconTintColor)
                }

                // Highlight active prayer waqt column cleanly like Muslim Bangla
                waqtColumns.forEach { (key, colId, textPair) ->
                    val isActive = key == snapshot.activeWaqtKey
                    setInt(colId, "setBackgroundResource", if (isActive) activePillBg else 0)
                    setTextColor(textPair.first, if (isActive) locColor else mutedColor)
                    setTextColor(textPair.second, if (isActive) accentColor else primaryColor)
                }

                setTextColor(R.id.widget_hijri_date, accentColor)
                setTextColor(R.id.widget_bengali_date, mutedColor)
                setTextColor(R.id.widget_gregorian_date, mutedColor)
                setTextColor(R.id.widget_sunrise, sunriseColor)
                setTextColor(R.id.widget_location, locColor)
                setTextColor(R.id.widget_current_waqt, primaryColor)
                setTextColor(R.id.widget_waqt_countdown, countdownColor)
                setTextColor(R.id.widget_tasbih_phrase, primaryColor)
                setTextColor(R.id.widget_tasbih_count, accentColor)
                setTextColor(R.id.widget_audio_status_text, primaryColor)
                setTextColor(R.id.widget_btn_audio_prev, iconTintColor)
                setTextColor(R.id.widget_btn_audio_next, iconTintColor)

                setTextViewText(R.id.widget_hijri_date, snapshot.hijriDateBn)
                setTextViewText(R.id.widget_bengali_date, snapshot.bengaliDateBn)
                setTextViewText(R.id.widget_gregorian_date, snapshot.gregorianDateBn)
                setTextViewText(R.id.widget_sunrise, snapshot.sunriseBn)
                setTextViewText(R.id.widget_sunset, snapshot.sunsetBn)
                setTextViewText(R.id.widget_location, snapshot.locationNameBn)
                setTextViewText(R.id.widget_time_fajr, snapshot.fajrTimeBn)
                setTextViewText(R.id.widget_time_dhuhr, snapshot.dhuhrTimeBn)
                setTextViewText(R.id.widget_time_asr, snapshot.asrTimeBn)
                setTextViewText(R.id.widget_time_maghrib, snapshot.maghribTimeBn)
                setTextViewText(R.id.widget_time_isha, snapshot.ishaTimeBn)
                setTextViewText(R.id.widget_current_waqt, "${snapshot.activeWaqtNameBn} বাকি")
                setTextViewText(R.id.widget_tasbih_phrase, tasbihPhrase)
                setTextViewText(
                    R.id.widget_tasbih_count,
                    "${BengaliFormat.number(tasbihCount)} / ${BengaliFormat.number(tasbihTarget)}"
                )
                val orderedPrayers = listOf(
                    Triple("fajr", "ফজর", snapshot.fajrTimeBn),
                    Triple("dhuhr", "যোহর", snapshot.dhuhrTimeBn),
                    Triple("asr", "আসর", snapshot.asrTimeBn),
                    Triple("maghrib", "মাগরিব", snapshot.maghribTimeBn),
                    Triple("isha", "ইশা", snapshot.ishaTimeBn)
                )
                val activeIdx = orderedPrayers.indexOfFirst { it.first == snapshot.activeWaqtKey }.coerceAtLeast(0)
                val next1 = orderedPrayers[(activeIdx + 1) % orderedPrayers.size]
                val next2 = orderedPrayers[(activeIdx + 2) % orderedPrayers.size]
                setTextColor(R.id.widget_next_waqt_1_label, mutedColor)
                setTextColor(R.id.widget_next_waqt_2_label, mutedColor)
                setTextColor(R.id.widget_next_waqt_1, accentColor)
                setTextColor(R.id.widget_next_waqt_2, primaryColor)
                setTextViewText(R.id.widget_next_waqt_1_label, next1.second)
                setTextViewText(R.id.widget_next_waqt_1, next1.third)
                setTextViewText(R.id.widget_next_waqt_2_label, next2.second)
                setTextViewText(R.id.widget_next_waqt_2, next2.third)
                setOnClickPendingIntent(R.id.widget_next_waqt_1_box, createDestinationPendingIntent(context, DEST_PRAYER, 4107))
                setOnClickPendingIntent(R.id.widget_next_waqt_2_box, createDestinationPendingIntent(context, DEST_PRAYER, 4108))
                setTextViewText(R.id.widget_audio_status_text, audioStatusLabel)
                setImageViewResource(
                    R.id.widget_btn_audio_toggle,
                    if (audioState.isPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play
                )
                setChronometer(R.id.widget_waqt_countdown, countdownBaseElapsed, "%s", true)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    setChronometerCountDown(R.id.widget_waqt_countdown, true)
                }

                setOnClickPendingIntent(R.id.widget_root, createDestinationPendingIntent(context, DEST_HOME, 4100))
                setOnClickPendingIntent(R.id.widget_countdown_box, createDestinationPendingIntent(context, DEST_PRAYER, 4101))
                setOnClickPendingIntent(R.id.widget_waqt_strip, createDestinationPendingIntent(context, DEST_PRAYER, 4102))
                setOnClickPendingIntent(R.id.widget_btn_quran, createDestinationPendingIntent(context, DEST_QURAN, 4103))
                setOnClickPendingIntent(R.id.widget_btn_tasbih, createDestinationPendingIntent(context, DEST_TASBIH, 4104))
                setOnClickPendingIntent(R.id.widget_btn_dua, createDestinationPendingIntent(context, DEST_DUA, 4105))
                setOnClickPendingIntent(R.id.widget_btn_rijalul, createDestinationPendingIntent(context, DEST_RIJALUL_FAJR, 4106))

                val tasbihTapPending = PendingIntent.getBroadcast(
                    context,
                    4194,
                    Intent(context, DeenlipiHomeWidgetProvider::class.java).apply { action = ACTION_WIDGET_TASBIH_TAP },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_tasbih_box, tasbihTapPending)

                val audioToggleIntent = Intent(context, DeenlipiHomeWidgetProvider::class.java).apply {
                    action = ACTION_WIDGET_AUDIO_TOGGLE
                }
                val audioTogglePending = PendingIntent.getBroadcast(
                    context,
                    4197,
                    audioToggleIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_btn_audio_toggle, audioTogglePending)

                val audioPrevPending = PendingIntent.getBroadcast(
                    context,
                    4195,
                    Intent(context, DeenlipiHomeWidgetProvider::class.java).apply { action = ACTION_WIDGET_AUDIO_PREV },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_btn_audio_prev, audioPrevPending)

                val audioNextPending = PendingIntent.getBroadcast(
                    context,
                    4196,
                    Intent(context, DeenlipiHomeWidgetProvider::class.java).apply { action = ACTION_WIDGET_AUDIO_NEXT },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_btn_audio_next, audioNextPending)

                val refreshIntent = Intent(context, DeenlipiHomeWidgetProvider::class.java).apply {
                    action = ACTION_WIDGET_REFRESH
                }
                val refreshPending = PendingIntent.getBroadcast(
                    context,
                    4199,
                    refreshIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_refresh_btn, refreshPending)
            }
        }

        /**
         * Pre-renders the Deenlipi app logo into a crisp rounded-corner Bitmap (~24% corner radius)
         * so Android launchers display smooth curved corners reliably without relying on clipToOutline.
         */
        private fun createRoundedLogoBitmap(context: Context): Bitmap? {
            return runCatching {
                val drawable = ContextCompat.getDrawable(context, R.mipmap.ic_launcher)
                    ?: ContextCompat.getDrawable(context, R.drawable.ic_deenlipi_logo)
                    ?: return null
                val sizePx = 144
                val src = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
                val srcCanvas = Canvas(src)
                drawable.setBounds(0, 0, sizePx, sizePx)
                drawable.draw(srcCanvas)

                val out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(out)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG)
                val rect = RectF(0f, 0f, sizePx.toFloat(), sizePx.toFloat())
                val radius = sizePx * 0.26f
                canvas.drawRoundRect(rect, radius, radius, paint)
                paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
                canvas.drawBitmap(src, 0f, 0f, paint)
                src.recycle()
                out
            }.getOrNull()
        }

        private fun createDestinationPendingIntent(
            context: Context,
            destination: String,
            requestCode: Int
        ): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_WIDGET_DESTINATION, destination)
            }
            return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
