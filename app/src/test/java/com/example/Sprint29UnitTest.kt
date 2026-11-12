package com.example

import com.example.config.AppConfig
import com.example.data.AppSettingsEntity
import com.example.services.AfterPrayerAmalService
import com.example.services.AudioAuditStatus
import com.example.services.BackupRestoreService
import com.example.services.DinlipiAudioCatalog
import com.example.services.DinlipiBackupPayload
import com.example.services.PrayerTimesService
import com.example.services.QuranService
import com.example.services.SurahMeta
import com.example.services.VerifiedZikrCatalog
import com.example.ui.theme.QuranArabicScriptStyle
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class Sprint29UnitTest {

    private fun buildSynthetic114SurahMeta(): List<SurahMeta> = (1..114).map { number ->
        SurahMeta(
            number = number,
            nameAr = "سورة $number",
            nameBn = "সূরা $number",
            nameEn = "Surah $number",
            transliterationBn = "Surah $number",
            meaningBn = "অর্থ $number",
            totalAyahs = 7,
            revelationType = "Meccan",
            revelationTypeBn = "মাক্কী",
            startPage = number,
            startJuz = ((number - 1) / 4) + 1
        )
    }

    @Test
    fun audioCatalog_validateQuranCatalog_verifiesAll342EntriesAreUniqueHttps() {
        val surahs = buildSynthetic114SurahMeta()
        val result = DinlipiAudioCatalog.validateQuranCatalog(surahs)

        assertTrue("Expected zero catalog errors but got: ${result.errors}", result.isValid)
        assertEquals(3, result.reciterCount)
        assertEquals(114, result.surahCount)
        assertEquals(342, result.totalEntries)
        assertEquals(342, result.uniqueUrlCount)

        val entries = DinlipiAudioCatalog.allQuranAudioEntries(surahs)
        assertEquals(342, entries.size)
        assertEquals(
            "https://download.quranicaudio.com/quran/mishaari_raashid_al_3afaasee/001.mp3",
            entries.first { it.reciterId == "alafasy" && it.surahNumber == 1 }.streamUrl
        )
        assertEquals(
            "https://download.quranicaudio.com/quran/abdul_basit_murattal/114.mp3",
            entries.last { it.reciterId == "abdul_basit" && it.surahNumber == 114 }.streamUrl
        )

        val emptyValidation = DinlipiAudioCatalog.validateQuranCatalog(emptyList())
        assertFalse(emptyValidation.isValid)
        assertTrue(emptyValidation.errors.isNotEmpty())
    }

    @Test
    fun audioCatalog_nasheedAuditQuarantinesUnverifiedTracksAndPreservesFullAttribution() {
        val activeIds = DinlipiAudioCatalog.NASHEED_TRACKS.map { it.id }.toSet()
        val quarantinedIds = DinlipiAudioCatalog.QUARANTINED_UNVERIFIED_TRACKS.map { it.id }.toSet()

        assertEquals(4, DinlipiAudioCatalog.NASHEED_TRACKS.size)
        assertEquals(2, DinlipiAudioCatalog.QUARANTINED_UNVERIFIED_TRACKS.size)
        assertTrue(activeIds.intersect(quarantinedIds).isEmpty())
        assertTrue(quarantinedIds.contains("nasheed_praise_before_dawn"))
        assertTrue(quarantinedIds.contains("adhan_call_to_worship"))

        DinlipiAudioCatalog.NASHEED_TRACKS.forEach { track ->
            assertTrue("Creator blank for ${track.id}", track.creatorCredit.isNotBlank())
            assertTrue("Original filename blank for ${track.id}", track.originalFilename.isNotBlank())
            assertTrue("License URL invalid for ${track.id}", track.licenseUrl.startsWith("https://creativecommons.org/"))
            assertTrue("Source page URL invalid for ${track.id}", track.sourcePageUrl.startsWith("https://commons.wikimedia.org/"))
            assertTrue("Stream URL invalid for ${track.id}", track.streamUrl.startsWith("https://upload.wikimedia.org/"))
            assertTrue("Expected verified status for ${track.id}", track.auditStatus != AudioAuditStatus.UNVERIFIED)
        }

        DinlipiAudioCatalog.QUARANTINED_UNVERIFIED_TRACKS.forEach { quarantined ->
            assertEquals(AudioAuditStatus.UNVERIFIED, quarantined.auditStatus)
            assertTrue(quarantined.auditNotesBn.isNotBlank())
        }
    }

    @Test
    fun quranPresentation_bismillahDisplayHelpersNeverMutateFatihaOrTawbahAndAvoidDuplication() {
        assertFalse(QuranService.shouldShowHeaderBismillah(1))
        assertFalse(QuranService.shouldShowHeaderBismillah(9))
        assertTrue(QuranService.shouldShowHeaderBismillah(2))
        assertTrue(QuranService.shouldShowHeaderBismillah(95))
        assertTrue(QuranService.shouldShowHeaderBismillah(114))

        val fatihaFirstAyah = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
        assertEquals(
            fatihaFirstAyah,
            QuranService.formatAyahArabicForDisplay(1, 1, fatihaFirstAyah)
        )

        val baqarahFirstAyah = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ الٓمٓ"
        assertEquals(
            "الٓمٓ",
            QuranService.formatAyahArabicForDisplay(2, 1, baqarahFirstAyah)
        )

        // Surahs 95 and 97 encode idgham shadda on initial Ba ("بِّسْمِ") in raw Uthmani text.
        val tinFirstAyah = "بِّسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ وَٱلتِّينِ وَٱلزَّيْتُونِ"
        assertEquals(
            "وَٱلتِّينِ وَٱلزَّيْتُونِ",
            QuranService.formatAyahArabicForDisplay(95, 1, tinFirstAyah)
        )

        val tawbahFirstAyah = "بَرَآءَةٌ مِّنَ ٱللَّهِ وَرَسُولِهِۦٓ"
        assertEquals(
            tawbahFirstAyah,
            QuranService.formatAyahArabicForDisplay(9, 1, tawbahFirstAyah)
        )

        val secondAyah = "ذَٰلِكَ ٱلْكِتَٰبُ لَا رَيْبَ فِيهِ"
        assertEquals(
            secondAyah,
            QuranService.formatAyahArabicForDisplay(2, 2, secondAyah)
        )
    }

    @Test
    fun prayerTimes_preciseGpsCoordinatesShiftSolarTimesAndSupportNonBdLocations() {
        val dhakaTz = TimeZone.getTimeZone("Asia/Dhaka")
        val middayDhaka = Calendar.getInstance(dhakaTz).apply {
            set(2026, Calendar.NOVEMBER, 11, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val districtOnly = AppSettingsEntity(districtId = "dhaka", useGpsCoordinates = false)
        val coxsBazarGps = AppSettingsEntity(
            districtId = "dhaka",
            useGpsCoordinates = true,
            gpsLatitude = 21.4272,
            gpsLongitude = 92.0058
        )

        val districtSchedule = PrayerTimesService.getPrayerSchedule(districtOnly, middayDhaka)
        val gpsSchedule = PrayerTimesService.getPrayerSchedule(coxsBazarGps, middayDhaka)

        assertFalse(districtSchedule.isUsingGpsCoordinates)
        assertTrue(gpsSchedule.isUsingGpsCoordinates)
        assertEquals(21.4272, gpsSchedule.effectiveLatitude, 0.0001)
        assertEquals(92.0058, gpsSchedule.effectiveLongitude, 0.0001)
        assertTrue(gpsSchedule.locationLabelBn.contains("GPS"))

        val districtFajr = districtSchedule.prayers.first { it.key == "fajr" }.epochMillis
        val gpsFajr = gpsSchedule.prayers.first { it.key == "fajr" }.epochMillis
        assertTrue("Expected Cox's Bazar east GPS Fajr earlier than Dhaka", gpsFajr != districtFajr)

        // Outside Bangladesh coordinates should compute non-crashing ordered prayer windows
        val makkahSettings = AppSettingsEntity(
            districtId = "dhaka",
            useGpsCoordinates = true,
            gpsLatitude = 21.4225,
            gpsLongitude = 39.8262
        )
        val makkahSchedule = PrayerTimesService.getPrayerSchedule(makkahSettings, middayDhaka)
        assertTrue(makkahSchedule.isUsingGpsCoordinates)
        assertEquals("বর্তমান অবস্থান (GPS)", makkahSchedule.locationLabelBn)
        val epochs = makkahSchedule.prayers.map { it.epochMillis }
        assertTrue("Fajr < Dhuhr < Asr < Maghrib < Isha", epochs.zipWithNext().all { (a, b) -> a < b })

        // High latitude (>48.5 deg) flags high-latitude approximation warning while returning 5 finite prayer times
        val highLatSettings = AppSettingsEntity(
            districtId = "dhaka",
            useGpsCoordinates = true,
            gpsLatitude = 55.9533,
            gpsLongitude = -3.1883
        )
        val highLatSchedule = PrayerTimesService.getPrayerSchedule(highLatSettings, middayDhaka)
        assertTrue(highLatSchedule.isFallbackDemo)
        assertTrue(highLatSchedule.prayers.size == 5)

        // Malformed NaN GPS falls back to selected district safely
        val nanGpsSettings = AppSettingsEntity(
            districtId = "dhaka",
            useGpsCoordinates = true,
            gpsLatitude = Double.NaN,
            gpsLongitude = 90.4
        )
        val fallbackSchedule = PrayerTimesService.getPrayerSchedule(nanGpsSettings, middayDhaka)
        assertFalse(fallbackSchedule.isUsingGpsCoordinates)
    }

    @Test
    fun islamicContent_verifiedZikrAndAfterPrayerAmalIntegrityChecks() {
        val allahuAkbar = VerifiedZikrCatalog.SUGGESTIONS.first { it.id == "allahuakbar" }
        assertEquals(34, allahuAkbar.recommendedTarget)
        assertTrue(allahuAkbar.referenceBn.contains("৫৯৬"))
        assertTrue(allahuAkbar.hadithGradingBn.contains("সহীহ"))

        val yaHayyu = VerifiedZikrCatalog.SUGGESTIONS.first { it.id == "ya_hayyu_ya_qayyum" }
        assertTrue(yaHayyu.referenceBn.contains("৩৫২৪"))
        assertFalse(yaHayyu.meaningBn.contains("সবচেয়ে বড়") || yaHayyu.meaningBn.contains("সর্বশ্রেষ্ঠ"))

        val qulAmal = AfterPrayerAmalService.verifiedAmalList.first { it.id == "muawwidhat" }
        assertFalse("After-prayer Qul Surahs must not be truncated with '...'", qulAmal.arabicText.contains("..."))
        assertTrue(qulAmal.arabicText.contains("قُلْ هُوَ ٱللَّهُ أَحَدٌ"))
        assertTrue(qulAmal.arabicText.contains("قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ"))
        assertTrue(qulAmal.arabicText.contains("قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ"))

        assertEquals(QuranArabicScriptStyle.HAFIZI, QuranArabicScriptStyle.fromId("HAFIZI"))
        assertTrue(QuranArabicScriptStyle.HAFIZI.labelBn.contains("Scheherazade"))
    }

    @Test
    fun backupRestore_v11ValidGpsPassesAndOutOfBoundsGpsIsRejected() {
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(DinlipiBackupPayload::class.java)

        val validPayload = DinlipiBackupPayload(
            schemaVersion = AppConfig.BACKUP_SCHEMA_VERSION,
            settings = AppSettingsEntity(
                districtId = "sylhet",
                useGpsCoordinates = true,
                gpsLatitude = 24.8949,
                gpsLongitude = 91.8687
            )
        )
        val validPreview = BackupRestoreService.validateAndPreviewBackup(adapter.toJson(validPayload))
        assertTrue(validPreview.isSuccess)
        assertEquals(AppConfig.BACKUP_SCHEMA_VERSION, validPreview.getOrNull()?.payload?.schemaVersion)
        assertEquals(true, validPreview.getOrNull()?.payload?.settings?.useGpsCoordinates)

        val invalidLatPayload = validPayload.copy(
            settings = validPayload.settings.copy(gpsLatitude = 91.5)
        )
        val invalidLatResult = BackupRestoreService.validateAndPreviewBackup(adapter.toJson(invalidLatPayload))
        assertTrue(invalidLatResult.isFailure)

        val invalidLonPayload = validPayload.copy(
            settings = validPayload.settings.copy(gpsLongitude = -181.2)
        )
        val invalidLonResult = BackupRestoreService.validateAndPreviewBackup(adapter.toJson(invalidLonPayload))
        assertTrue(invalidLonResult.isFailure)
    }
}
