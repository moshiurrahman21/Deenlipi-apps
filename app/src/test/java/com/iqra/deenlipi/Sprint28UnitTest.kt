package com.iqra.deenlipi

import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.RoutineEntity
import com.iqra.deenlipi.services.AudioContentType
import com.iqra.deenlipi.services.BackupRestoreService
import com.iqra.deenlipi.services.DeenlipiAudioCatalog
import com.iqra.deenlipi.services.DeenlipiAudioController
import com.iqra.deenlipi.services.DeenlipiBackupPayload
import com.iqra.deenlipi.services.IslamicInspirationShareService
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.services.TasbihCompletionCueHelper
import com.iqra.deenlipi.services.VerifiedZikrCatalog
import com.iqra.deenlipi.ui.components.DeenlipiPickerHelper
import com.iqra.deenlipi.ui.screens.RoutineTimelineStatus
import com.iqra.deenlipi.ui.screens.resolveRoutineTimelineStatus
import com.iqra.deenlipi.ui.theme.QuranArabicScriptStyle
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class Sprint28UnitTest {

    @Test
    fun pickerHelper_utcDateRoundTripAndTimeParsing_preserveExactValues() {
        val sampleDates = listOf("2026-11-11", "2024-02-29", "2026-01-01", "2026-12-31")
        sampleDates.forEach { key ->
            val millis = DeenlipiPickerHelper.dateKeyToUtcMillis(key)
            assertTrue("Expected non-null UTC millis for $key", millis != null)
            assertEquals(key, DeenlipiPickerHelper.utcMillisToDateKey(millis!!))
        }

        assertNull(DeenlipiPickerHelper.dateKeyToUtcMillis("not-a-date"))
        assertNull(DeenlipiPickerHelper.dateKeyToUtcMillis("2026-02-30"))

        assertEquals(6 to 0, DeenlipiPickerHelper.parseTime24("06:00"))
        assertEquals(22 to 45, DeenlipiPickerHelper.parseTime24("22:45"))
        assertEquals(5 to 15, DeenlipiPickerHelper.parseTime24("bad-input", fallbackHour = 5, fallbackMinute = 15))
        assertEquals("05:09", DeenlipiPickerHelper.formatTime24(5, 9))
        assertEquals("23:59", DeenlipiPickerHelper.formatTime24(30, 99))
    }

    @Test
    fun audioCatalog_recitersAndLicensedNasheedsAreCompleteAndValid() {
        assertEquals(8, DeenlipiAudioCatalog.RECITERS.size)
        val alafasy = DeenlipiAudioCatalog.findReciter("alafasy")
        assertTrue(alafasy.buildSurahUrl(1).endsWith("/001.mp3"))
        assertTrue(alafasy.buildSurahUrl(114).endsWith("/114.mp3"))

        // Copyright safety & user preference: Nasheed songs removed, keeping only 2 verified CC BY-SA 4.0 Adhans.
        assertEquals(2, DeenlipiAudioCatalog.NASHEED_TRACKS.size)
        assertEquals(2, DeenlipiAudioCatalog.QUARANTINED_UNVERIFIED_TRACKS.size)
        assertFalse(DeenlipiAudioCatalog.NASHEED_TRACKS.any { it.id.startsWith("nasheed_") })
        DeenlipiAudioCatalog.NASHEED_TRACKS.forEach { track ->
            assertTrue(track.streamUrl.startsWith("https://"))
            assertTrue(track.durationSeconds > 0)
            assertTrue(track.licenseLabel.isNotBlank())
            assertTrue(track.attributionNoteBn.isNotBlank())
        }

        assertEquals("০৩:০৯", DeenlipiAudioController.formatDurationMsBn(189_000L))
        assertEquals("১:০৫:০২", DeenlipiAudioController.formatDurationMsBn(3902_000L))
    }

    @Test
    fun prayerCountdown_computesPreviousNextAndIntervalProgressAcrossMidnight() {
        val dhaka = TimeZone.getTimeZone("Asia/Dhaka")
        val settings = AppSettingsEntity(districtId = "dhaka")

        // Mid-day at 13:30 (between Dhuhr and Asr)
        val middayCal = Calendar.getInstance(dhaka).apply {
            set(2026, Calendar.NOVEMBER, 11, 13, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val middaySchedule = PrayerTimesService.getPrayerSchedule(settings, middayCal.timeInMillis)
        assertTrue(middaySchedule.previousPrayerNameBn.isNotBlank())
        assertTrue(middaySchedule.nextPrayerEpochMillis > middayCal.timeInMillis)
        assertTrue(middaySchedule.previousPrayerEpochMillis <= middayCal.timeInMillis)
        assertTrue(middaySchedule.intervalProgressFraction in 0.0f..1.0f)

        // Late night at 23:30 (after Isha -> next is tomorrow's Fajr)
        val nightCal = Calendar.getInstance(dhaka).apply {
            set(2026, Calendar.NOVEMBER, 11, 23, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nightSchedule = PrayerTimesService.getPrayerSchedule(settings, nightCal.timeInMillis)
        assertEquals("ইশা", nightSchedule.previousPrayerNameBn)
        assertEquals("ফজর (আগামীকাল)", nightSchedule.nextPrayerNameBn)
        assertTrue(nightSchedule.intervalProgressFraction in 0.01f..0.99f)

        // Pre-dawn at 03:30 (before today's Fajr -> previous was yesterday's Isha)
        val preDawnCal = Calendar.getInstance(dhaka).apply {
            set(2026, Calendar.NOVEMBER, 11, 3, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val preDawnSchedule = PrayerTimesService.getPrayerSchedule(settings, preDawnCal.timeInMillis)
        assertEquals("ইশা (গতকাল)", preDawnSchedule.previousPrayerNameBn)
        assertEquals("ফজর", preDawnSchedule.nextPrayerNameBn)
        assertTrue(preDawnSchedule.intervalProgressFraction in 0.1f..0.99f)
    }

    @Test
    fun tasbihCompletionCue_firesOnceAtTargetBoundaryAndFiltersVerifiedZikrs() {
        assertFalse(TasbihCompletionCueHelper.shouldPlayCompletionCue(31, 32, 33, true))
        assertTrue(TasbihCompletionCueHelper.shouldPlayCompletionCue(32, 33, 33, true))
        assertFalse(TasbihCompletionCueHelper.shouldPlayCompletionCue(33, 34, 33, true))
        assertTrue(TasbihCompletionCueHelper.shouldPlayCompletionCue(65, 66, 33, true))
        // Decrementing or staying unchanged must NEVER play completion sound
        assertFalse(TasbihCompletionCueHelper.shouldPlayCompletionCue(34, 33, 33, true))
        assertFalse(TasbihCompletionCueHelper.shouldPlayCompletionCue(33, 33, 33, true))
        // Unlimited or muted must never play
        assertFalse(TasbihCompletionCueHelper.shouldPlayCompletionCue(32, 33, 0, true))
        assertFalse(TasbihCompletionCueHelper.shouldPlayCompletionCue(32, 33, 33, false))

        assertTrue(VerifiedZikrCatalog.filterSuggestions("সুবহান").isNotEmpty())
        assertTrue(VerifiedZikrCatalog.filterSuggestions("আস্তাগ").any { it.id == "astaghfirullah" })
    }

    @Test
    fun routineTimelineStatus_coversCompletedCurrentUpcomingMissedAndMidnightWrap() {
        val morning = RoutineEntity(id = "r1", title = "কুরআন তিলাওয়াত", startTime = "06:00", endTime = "07:00")
        assertEquals(RoutineTimelineStatus.UPCOMING, resolveRoutineTimelineStatus(morning, false, "05:30"))
        assertEquals(RoutineTimelineStatus.CURRENT, resolveRoutineTimelineStatus(morning, false, "06:30"))
        assertEquals(RoutineTimelineStatus.MISSED, resolveRoutineTimelineStatus(morning, false, "08:00"))
        assertEquals(RoutineTimelineStatus.COMPLETED, resolveRoutineTimelineStatus(morning, true, "08:00"))

        val nightWrap = RoutineEntity(id = "r2", title = "রাতের দোয়া", startTime = "23:30", endTime = "01:00")
        assertEquals(RoutineTimelineStatus.UPCOMING, resolveRoutineTimelineStatus(nightWrap, false, "14:00"))
        assertEquals(RoutineTimelineStatus.CURRENT, resolveRoutineTimelineStatus(nightWrap, false, "23:45"))
    }

    @Test
    fun shareCaptionAndBackupV10Validation_includeDeenlipiBrandingAndValidateAudioBounds() {
        val quote = IslamicInspirationShareService.curatedQuotes.first { !it.arabicText.isNullOrBlank() }
        val caption = IslamicInspirationShareService.buildInspirationShareCaption(quote, "আলহামদুলিল্লাহ")
        assertTrue(caption.contains(quote.arabicText!!))
        assertTrue(caption.contains(quote.bengaliText))
        assertTrue(caption.contains("${AppConfig.APP_NAME_BN} · ${AppConfig.APP_NAME}"))
        assertTrue(caption.contains(AppConfig.SHARE_CARD_BRAND_TAGLINE_BN))
        assertTrue(caption.contains(AppConfig.SHARE_CARD_INVITE_BN))
        assertTrue(caption.contains("আলহামদুলিল্লাহ"))

        assertEquals(QuranArabicScriptStyle.HAFIZI, QuranArabicScriptStyle.fromId("HAFIZI"))
        assertEquals(QuranArabicScriptStyle.UTHMANI, QuranArabicScriptStyle.fromId("UNKNOWN"))

        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(DeenlipiBackupPayload::class.java)

        val validV10 = DeenlipiBackupPayload(
            schemaVersion = 10,
            settings = AppSettingsEntity(
                quranArabicFontStyle = "HAFIZI",
                lastAudioType = AudioContentType.QURAN_SURAH.id,
                lastAudioSurahNumber = 36,
                lastAudioPositionMs = 45_000L
            )
        )
        assertTrue(BackupRestoreService.validateAndPreviewBackup(adapter.toJson(validV10)).isSuccess)

        val badSurah = validV10.copy(settings = validV10.settings.copy(lastAudioSurahNumber = 150))
        assertTrue(BackupRestoreService.validateAndPreviewBackup(adapter.toJson(badSurah)).isFailure)

        val badPos = validV10.copy(settings = validV10.settings.copy(lastAudioPositionMs = -5L))
        assertTrue(BackupRestoreService.validateAndPreviewBackup(adapter.toJson(badPos)).isFailure)
    }
}

