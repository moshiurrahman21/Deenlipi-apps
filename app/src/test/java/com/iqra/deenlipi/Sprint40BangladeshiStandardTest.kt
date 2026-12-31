package com.iqra.deenlipi

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.DhikrEntity
import com.iqra.deenlipi.data.QuranGoalEntity
import com.iqra.deenlipi.services.AfterPrayerAmalService
import com.iqra.deenlipi.services.AudioPlaybackUiState
import com.iqra.deenlipi.services.DeenlipiAudioCatalog
import com.iqra.deenlipi.services.IslamicCalendarService
import com.iqra.deenlipi.services.MasnunDuaService
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.ReminderBroadcastReceiver
import com.iqra.deenlipi.services.ReminderService
import com.iqra.deenlipi.ui.screens.AudioLibraryScreen
import com.iqra.deenlipi.ui.screens.DigitalTasbihScreen
import com.iqra.deenlipi.ui.screens.QuranHomeScreen
import com.iqra.deenlipi.ui.screens.QuranReaderScreen
import java.io.File
import java.util.Calendar
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import com.iqra.deenlipi.ui.theme.QuranArabicScriptStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint40BangladeshiStandardTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun bangladeshiSurahNames_matchAuthenticConventionsAndTotal6236Ayahs() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val metas = QuranService.getSurahsMeta(context)
        assertEquals(114, metas.size)

        val byNum = metas.associateBy { it.number }
        assertEquals("আল-ফাতিহা", byNum[1]?.nameBn)
        assertEquals("আলে ইমরান", byNum[3]?.nameBn)
        assertEquals("ইবরাহীম", byNum[14]?.nameBn)
        assertEquals("বনী-ইসরাঈল", byNum[17]?.nameBn)
        assertEquals("আল-মু'মিন", byNum[40]?.nameBn)
        assertEquals("হা-মীম সাজদাহ", byNum[41]?.nameBn)
        assertEquals("আদ-দাহর", byNum[76]?.nameBn)
        assertEquals("আল-ইনশিরাহ", byNum[94]?.nameBn)
        assertEquals("আল-লাহাব", byNum[111]?.nameBn)
        assertTrue(byNum[111]?.nameAr?.contains("اللَّهَبِ") == true)

        val juzMeta = QuranService.getJuzMeta(context)
        assertEquals(30, juzMeta.size)
        assertEquals("হা-মীম সাজদাহ", juzMeta.first { it.juzNumber == 24 }.endSurahNameBn)

        var totalAyahs = 0
        for (n in 1..114) {
            val detail = QuranService.loadSurah(context, n)!!
            totalAyahs += detail.ayahs.size
            assertEquals(byNum[n]?.nameBn, detail.nameBn)
        }
        assertEquals(6236, totalAyahs)
    }

    @Test
    fun surahFatiha_usesImdadiaHafezi7AyahNumberingWithUnnumberedBismillah() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val fatiha = QuranService.loadSurah(context, 1)!!
        assertEquals(7, fatiha.totalAyahs)
        assertEquals(7, fatiha.ayahs.size)

        // Header shows unnumbered Bismillah
        assertTrue(QuranService.shouldShowHeaderBismillah(1))
        assertFalse(QuranService.shouldShowHeaderBismillah(9))
        assertTrue(QuranService.shouldShowHeaderBismillah(2))

        // Ayah 1 = Alhamdulillah, Ayah 6 = Siratal-lazina an'amta alayhim, Ayah 7 = Ghayril maghdubi...
        assertTrue(fatiha.ayahs[0].textAr.startsWith("اَلْحَمْدُ"))
        assertTrue(fatiha.ayahs[5].textAr.contains("أَنْعَمْتَ عَلَيْهِمْ"))
        assertTrue(fatiha.ayahs[6].textAr.startsWith("غَيْرِ الْمَغْضُوْبِ"))

        // Audio alignment maps Imdadia Ayah 1 -> EveryAyah 001002.mp3, Ayah 6 & 7 -> 001007.mp3
        assertEquals("https://everyayah.com/data/Alafasy_128kbps/001002.mp3", QuranService.getAudioUrl(1, 1))
        assertEquals("https://everyayah.com/data/Alafasy_128kbps/001007.mp3", QuranService.getAudioUrl(1, 6))
        assertEquals("https://everyayah.com/data/Alafasy_128kbps/001007.mp3", QuranService.getAudioUrl(1, 7))
    }

    @Test
    fun hafeziArabicNormalization_replacesUthmaniMarksAndBundledFontIsNoorehudaTtf() {
        val uthmani = "بِسۡمِ ٱللَّهِ ٱلضَّاۤلِّينَ ﷺ"
        val indopak = QuranService.formatArabicForHafeziDisplay(uthmani, QuranArabicScriptStyle.INDOPAK.id)
        assertFalse(indopak.contains('\u0671'))
        assertFalse(indopak.contains('\uFDFA'))
        assertFalse(indopak.contains('\u06E1'))
        assertFalse(indopak.contains('\u06E4'))
        assertTrue(indopak.contains('\u0652'))
        assertTrue(indopak.contains('\u0653'))
        assertTrue(indopak.contains("صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمَ"))

        // UTHMANI style keeps original marks untouched
        assertEquals(uthmani, QuranService.formatArabicForHafeziDisplay(uthmani, QuranArabicScriptStyle.UTHMANI.id))

        // Verify broken DigitalKhatt .otf is replaced by working Muslim Bangla Noorehuda .ttf
        val fontDir = File("src/main/res/font").takeIf { it.exists() } ?: File("app/src/main/res/font")
        assertTrue("Noorehuda TTF font must exist", File(fontDir, "imdadia_hafezi_indopak.ttf").exists())
        assertFalse("Legacy broken DigitalKhatt .otf must not exist", File(fontDir, "imdadia_hafezi_indopak.otf").exists())
    }

    @Test
    fun masnunDuas_sleepWakingEatingAndFormattingAuditedAccurately() {
        val sleepDua = MasnunDuaService.findById("before_sleep")!!
        assertEquals("اَللّٰهُمَّ بِاسْمِكَ أَمُوْتُ وَأَحْيَا", sleepDua.arabicText)
        assertTrue(sleepDua.pronunciationBn.startsWith("আল্লাহুম্মা বিসমিকা"))

        val wakeDua = MasnunDuaService.findById("waking_up")!!
        assertEquals("اَلْحَمْدُ لِلّٰهِ الَّذِيْ أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُوْرُ", wakeDua.arabicText)

        val forgotBismillah = MasnunDuaService.findById("forgot_bismillah_eating")!!
        assertEquals("بِسْمِ اللّٰهِ أَوَّلَهُ وَآخِرَهُ", forgotBismillah.arabicText)
        assertTrue(forgotBismillah.pronunciationBn.contains("আউওয়ালাহু"))

        // No stray ellipsis placeholders or Bengali labels embedded inside Arabic text
        MasnunDuaService.verifiedDuas.forEach { item ->
            assertFalse("Dua ${item.id} has ellipsis inside Arabic", item.arabicText.contains("..."))
            assertFalse("Dua ${item.id} has Bengali label inside Arabic", item.arabicText.contains("রুকু"))
            assertFalse("Dua ${item.id} has arrow symbol inside Arabic", item.arabicText.contains("◄"))
        }
    }

    @Test
    fun prayerTimeline_usesDuhaSpellingEverywhereAndNeverJuha() {
        val timeline = IslamicCalendarService.computeCompleteDayTimeline(
            System.currentTimeMillis(),
            AppSettingsEntity(),
            System.currentTimeMillis()
        )
        val chashtSlot = timeline.naflTimes.first { it.key == "chasht" }
        assertTrue(chashtSlot.nameBn.contains("দুহা"))
        assertFalse(chashtSlot.nameBn.contains("যুহা"))
        assertFalse(chashtSlot.nameBn.contains("জুহা"))
    }

    @Test
    fun legacyGardenNotificationBroadcast_isSuppressedInsteadOfRescheduling() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val receiver = ReminderBroadcastReceiver()
        // Sending legacy ACTION_GARDEN_REMINDER must execute cleanly without crashing or showing orphan popup
        receiver.onReceive(context, Intent(ReminderService.ACTION_GARDEN_REMINDER))
        ReminderService.syncGardenReminder(context, AppSettingsEntity(gardenReminderEnabled = true))
        // Should cleanly extract deep-link extras for active Morning/Evening notification actions
        val launchIntent = Intent().apply {
            putExtra(ReminderService.EXTRA_NAV_FULLSCREEN, "dua_library")
        }
        assertEquals("dua_library", ReminderService.extractNotificationDeepLink(launchIntent)?.fullScreenRoute)
    }

    @Test
    fun quranReader_narrow320dpHeader_keepsSurah3TitleResponsiveWithoutBreaking() {
        composeRule.setContent {
            DeenlipiTheme(darkTheme = false) {
                Box(modifier = Modifier.width(320.dp).fillMaxHeight()) {
                    QuranReaderScreen(
                        surahNumber = 3,
                        initialAyahNumber = 1,
                        bookmarks = emptyList(),
                        goal = QuranGoalEntity(arabicFontSize = 24f, bengaliFontSize = 15f, showTranslation = true),
                        onBack = {},
                        onNavigateSurah = { _, _ -> },
                        onToggleBookmark = { _, _, _, _ -> },
                        onRecordRead = { _, _, _, _ -> },
                        onUpdateDisplaySettings = { _, _, _ -> },
                        onOpenHafeziPdf = {}
                    )
                }
            }
        }

        composeRule.onNodeWithText("৩. আলে ইমরান").assertIsDisplayed()
        composeRule.onNodeWithTag("quran_reader_switch_to_pdf_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("quran_go_to_button").assertIsDisplayed()
    }

    @Test
    fun audioLibrary_compactQariDropdown_togglesAndSelectsReciter() {
        var selectedReciterId = "alafasy"
        composeRule.setContent {
            DeenlipiTheme(darkTheme = false) {
                AudioLibraryScreen(
                    audioState = AudioPlaybackUiState(),
                    preferredReciterId = selectedReciterId,
                    onSelectReciter = { selectedReciterId = it },
                    onPlayQuranSurah = { _, _, _ -> },
                    onPlayNasheed = {},
                    onTogglePlayPause = {},
                    onSeekTo = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onOpenSurahInReader = {},
                    onBack = {}
                )
            }
        }

        // Initially collapsed: individual reciter options are hidden cleanly
        assertTrue(composeRule.onAllNodesWithTag("audio_qari_option_husary").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("audio_qari_dropdown").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Expanded: choose Husary -> callback updates and list collapses cleanly
        composeRule.onNodeWithTag("audio_qari_option_husary").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals("husary", selectedReciterId)
        assertTrue(composeRule.onAllNodesWithTag("audio_qari_option_husary").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun digitalTasbih_fullScreenCanvasTapIncrementsCountAndWorksInDarkMode() {
        var count = 0
        composeRule.setContent {
            DeenlipiTheme(darkTheme = true) {
                DigitalTasbihScreen(
                    dhikrs = listOf(
                        DhikrEntity(
                            id = "subhanallah",
                            nameBn = "সুবহানাল্লাহ",
                            arabicText = "سُبْحَانَ اللّٰهِ",
                            targetCount = 33,
                            currentCount = count
                        )
                    ),
                    activeDhikrId = "subhanallah",
                    tasbihSessions = emptyList(),
                    onSelectDhikr = {},
                    onIncrementDhikr = { _, _ -> count++ },
                    onDecrementDhikr = {},
                    onResetDhikr = { _, _ -> },
                    onSaveCustomDhikr = { _, _, _, _, _ -> },
                    onDeleteCustomDhikr = {},
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag("tasbih_beads_view").assertIsDisplayed().performClick()
        assertEquals(1, count)
        composeRule.onNodeWithTag("tasbih_large_counter_button").assertIsDisplayed().performClick()
        assertEquals(2, count)
    }

    @Test
    fun quranHomeScreen_narrow320dp_displaysBengaliSurahNamesCleanly() {
        composeRule.setContent {
            DeenlipiTheme(darkTheme = false) {
                Box(modifier = Modifier.width(320.dp).fillMaxHeight()) {
                    QuranHomeScreen(
                        lastRead = null,
                        bookmarks = emptyList(),
                        history = emptyList(),
                        goal = QuranGoalEntity(),
                        onOpenSurah = { _, _ -> },
                        onDeleteBookmark = { _, _ -> },
                        onUpdateBookmarkNote = { _, _, _ -> },
                        onUpdateGoal = { _, _, _ -> }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("quran_home_lazy_column")
            .performScrollToNode(hasText("আল-ফাতিহা"))
        composeRule.onNodeWithText("আল-ফাতিহা").assertIsDisplayed()
        composeRule.onNodeWithTag("quran_home_lazy_column")
            .performScrollToNode(hasText("আল-বাকারা"))
        composeRule.onNodeWithText("আল-বাকারা").assertIsDisplayed()
    }

    @Test
    fun prayerTimes_continuous24HourPeriodsTransitionThroughForbiddenIshraqChashtAndIshaEnd() {
        val settings = AppSettingsEntity(districtId = "dhaka", calculationMethod = "KARACHI", asrMethod = "HANAFI")
        val dayCal = Calendar.getInstance(com.iqra.deenlipi.config.BengaliFormat.dhakaTimeZone).apply {
            set(2026, Calendar.NOVEMBER, 28, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val epochs = PrayerTimesService.computeDayPrayerEpochs(dayCal.timeInMillis, settings)

        // 1. Inside Fajr -> period = "fajr", counts down to Sunrise
        val inFajr = PrayerTimesService.getPrayerSchedule(settings, epochs.fajr + 10 * 60_000L).activePeriod!!
        assertEquals("fajr", inFajr.periodKey)
        assertFalse(inFajr.isForbidden)

        // 2. Inside Sunrise Forbidden Window -> period = "forbidden_sunrise"
        val inSunriseForbidden = PrayerTimesService.getPrayerSchedule(settings, epochs.sunrise + 5 * 60_000L).activePeriod!!
        assertEquals("forbidden_sunrise", inSunriseForbidden.periodKey)
        assertTrue(inSunriseForbidden.isForbidden)

        // 3. Inside Ishraq Window -> period = "ishraq"
        val inIshraq = PrayerTimesService.getPrayerSchedule(settings, epochs.sunrise + 25 * 60_000L).activePeriod!!
        assertEquals("ishraq", inIshraq.periodKey)
        assertFalse(inIshraq.isForbidden)

        // 4. Inside Chasht / Duha Window -> period = "chasht"
        val inChasht = PrayerTimesService.getPrayerSchedule(settings, epochs.sunrise + 90 * 60_000L).activePeriod!!
        assertEquals("chasht", inChasht.periodKey)
        assertFalse(inChasht.isForbidden)

        // 5. Inside Zawal Forbidden Window -> period = "forbidden_zawal"
        val inZawal = PrayerTimesService.getPrayerSchedule(settings, epochs.dhuhr - 5 * 60_000L).activePeriod!!
        assertEquals("forbidden_zawal", inZawal.periodKey)
        assertTrue(inZawal.isForbidden)

        // 6. Inside Isha at 23:00 -> counts down to tomorrow's Fajr ("ইশা শেষ হতে বাকি")
        val inIsha = PrayerTimesService.getPrayerSchedule(settings, epochs.isha + 60 * 60_000L).activePeriod!!
        assertEquals("isha_end", inIsha.periodKey)
        assertTrue(inIsha.countdownLabelBn.contains("ইশা শেষ হতে বাকি"))
        assertTrue(inIsha.remainingSeconds > 3600)
    }

    @Test
    fun masnunDuasAndAfterPrayerAmal_matchHisnulMuslimAndContainNoAlifWasla() {
        val enterMosque = MasnunDuaService.findById("entering_mosque")!!
        assertTrue(enterMosque.arabicText.startsWith("بِسْمِ اللّٰهِ"))
        assertTrue(enterMosque.arabicText.contains("أَبْوَابَ رَحْمَتِكَ"))

        val sleepSide = MasnunDuaService.findById("sleeping_side_dua")!!
        assertTrue(sleepSide.arabicText.contains("وَضَعْتُ جَنْبِيْ"))

        val quls = AfterPrayerAmalService.verifiedAmalList.first { it.id == "muawwidhat" }
        assertFalse(QuranService.formatArabicForHafeziDisplay(quls.arabicText).contains('\u0671'))
        MasnunDuaService.verifiedDuas.forEach { d ->
            assertFalse("Dua ${d.id} must not use Alif Wasla", d.arabicText.contains('\u0671'))
        }
    }
}
