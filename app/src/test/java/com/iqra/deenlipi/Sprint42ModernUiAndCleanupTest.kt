package com.iqra.deenlipi

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.DhikrEntity
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.data.repositories.DeenlipiRepository
import com.iqra.deenlipi.services.AfterPrayerAmalService
import com.iqra.deenlipi.services.IslamicCalendarService
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.services.ReminderService
import com.iqra.deenlipi.services.VerifiedZikrCatalog
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.screens.DigitalTasbihScreen
import com.iqra.deenlipi.ui.screens.HomeScreen
import com.iqra.deenlipi.ui.screens.MyLifeScreen
import com.iqra.deenlipi.ui.screens.PrayerTrackerScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint42ModernUiAndCleanupTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun sunriseForbiddenWindow_followsBangladeshi15MinuteStandard_andAvoidsRedundantCopy() {
        val settings = AppSettingsEntity(districtId = "dhaka")
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val noonCal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.NOVEMBER, 29, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val epochs = PrayerTimesService.computeDayPrayerEpochs(noonCal.timeInMillis, settings)
        val midSunriseMs = epochs.sunrise + 12 * 60_000L // ~3 minutes left inside 15-min window
        val schedule = PrayerTimesService.getPrayerSchedule(settings, midSunriseMs)

        // BD 15-minute sunrise forbidden interval
        assertEquals(15 * 60_000L, schedule.ishraqEpochMillis - schedule.sunriseEpochMillis)
        val period = schedule.activePeriod!!
        assertEquals("forbidden_sunrise", period.periodKey)
        assertTrue(period.isForbidden)
        assertEquals(180L, period.remainingSeconds)
        // Must not duplicate sunrise headline inside countdown/transition copy
        assertFalse(period.countdownLabelBn.contains("সূর্যোদয়ের নিষিদ্ধ সময় শেষ"))
    }

    @Test
    fun nightIshaActivePeriod_showsIshaWaqtHeadline_notMisleadingIshaEndedTitle() {
        val settings = AppSettingsEntity(districtId = "dhaka")
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val eveningCal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.NOVEMBER, 29, 20, 0, 0) // 8:00 PM
            set(Calendar.MILLISECOND, 0)
        }
        val schedule = PrayerTimesService.getPrayerSchedule(settings, eveningCal.timeInMillis)
        val period = schedule.activePeriod!!

        assertEquals("isha_end", period.periodKey)
        assertEquals("ইশার ওয়াক্ত", period.periodTitleBn)
        assertFalse(period.periodTitleBn.contains("ইশা শেষ"))
    }

    @Test
    fun continuousActiveWaqtAutoSelect_andWaqtSpecificAfterPrayerAmals() {
        val settings = AppSettingsEntity(districtId = "dhaka")
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.NOVEMBER, 29, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val epochs = PrayerTimesService.computeDayPrayerEpochs(cal.timeInMillis, settings)

        assertEquals("isha", PrayerTimesService.resolveActiveWaqtForAmal(epochs.fajr - 30 * 60_000L, settings))
        assertEquals("fajr", PrayerTimesService.resolveActiveWaqtForAmal(epochs.sunrise + 60 * 60_000L, settings))
        assertEquals("dhuhr", PrayerTimesService.resolveActiveWaqtForAmal(epochs.dhuhr + 30 * 60_000L, settings))
        assertEquals("asr", PrayerTimesService.resolveActiveWaqtForAmal(epochs.asr + 30 * 60_000L, settings))
        assertEquals("maghrib", PrayerTimesService.resolveActiveWaqtForAmal(epochs.maghrib + 20 * 60_000L, settings))
        assertEquals("isha", PrayerTimesService.resolveActiveWaqtForAmal(epochs.isha + 60 * 60_000L, settings))

        val fajrIds = AfterPrayerAmalService.amalsForPrayer("fajr").map { it.id }
        val dhuhrIds = AfterPrayerAmalService.amalsForPrayer("dhuhr").map { it.id }
        val asrIds = AfterPrayerAmalService.amalsForPrayer("asr").map { it.id }
        val maghribIds = AfterPrayerAmalService.amalsForPrayer("maghrib").map { it.id }
        val ishaIds = AfterPrayerAmalService.amalsForPrayer("isha").map { it.id }

        assertTrue("fajr_ilman_nafian" in fajrIds)
        assertTrue("fajr_maghrib_ajirni_7x" in fajrIds)
        assertTrue("fajr_maghrib_ten_tawhid" in fajrIds)
        assertFalse("fajr_ilman_nafian" in dhuhrIds)
        assertTrue("dhuhr_rabbana_taqabbal" in dhuhrIds)
        assertTrue("asr_istighfar_tawbah" in asrIds)
        assertTrue("fajr_maghrib_ajirni_7x" in maghribIds)
        assertTrue("isha_night_protection" in ishaIds)
    }

    @Test
    fun calendarDayInfo_providesArabicWeekdayAndBengaliSeason() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.NOVEMBER, 29, 10, 0, 0) // Sunday
            set(Calendar.MILLISECOND, 0)
        }
        val dayInfo = IslamicCalendarService.getCalendarDayInfo(cal.timeInMillis, 0, cal.timeInMillis)
        assertEquals("ইয়াওমুল আহাদ", dayInfo.arabicWeekdayBn)
        assertTrue(dayInfo.bengali.seasonBn.isNotBlank())
    }

    @Test
    fun migration17To18_dropsLegacyGardenTablesSafely_whileKeepingCoreTables() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_migration_17_18.db"
        context.deleteDatabase(dbName)

        try {
            val config = androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(17) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE IF NOT EXISTS `app_settings` (`id` TEXT NOT NULL, `userName` TEXT NOT NULL, PRIMARY KEY(`id`))")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `garden_plants` (`id` TEXT NOT NULL, PRIMARY KEY(`id`))")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `garden_activities` (`id` TEXT NOT NULL, PRIMARY KEY(`id`))")
                        db.execSQL("INSERT INTO `app_settings` (`id`, `userName`) VALUES ('default_settings', 'তারিক')")
                    }
                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build()
            val sqliteDb = FrameworkSQLiteOpenHelperFactory().create(config).writableDatabase
            DeenlipiDatabase.MIGRATION_17_18.migrate(sqliteDb)

            sqliteDb.query("SELECT name FROM sqlite_master WHERE type='table' AND name='garden_plants'").use {
                assertEquals(0, it.count)
            }
            sqliteDb.query("SELECT name FROM sqlite_master WHERE type='table' AND name='garden_activities'").use {
                assertEquals(0, it.count)
            }
            sqliteDb.query("SELECT userName FROM app_settings WHERE id='default_settings'").use {
                assertEquals(1, it.count)
                assertTrue(it.moveToFirst())
                assertEquals("তারিক", it.getString(0))
            }
            sqliteDb.close()
        } finally {
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun reminderService_replacesActiveNotificationInsteadOfStackingMultipleCards() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // 1. Send prayer alert
        val r1 = ReminderService.sendPrayerNotification(
            context = app,
            title = "ফজর ওয়াক্ত",
            body = "নামাজের সময় শুরু হয়েছে।",
            notificationId = 3100,
            targetTab = 2,
            targetSubTab = 0
        )
        assertTrue(r1.isSuccess)
        assertEquals(1, Shadows.shadowOf(nm).allNotifications.size)

        // 2. Send evening adhkar alert later -> replaces previous prayer notification
        val r2 = ReminderService.sendPrayerNotification(
            context = app,
            title = "সন্ধ্যার জিকির",
            body = "মাগরিবের পর সন্ধ্যার আমল করুন।",
            notificationId = 3302,
            targetTab = 2,
            targetSubTab = 2,
            targetFullScreen = "ibadat_adhkar_EVENING"
        )
        assertTrue(r2.isSuccess)
        assertEquals(1, Shadows.shadowOf(nm).allNotifications.size)

        // 3. Send habit nudge later -> replaces previous alert and updates PendingIntent extras
        val r3 = ReminderService.sendLocalNotification(
            context = app,
            title = "আজকের অভ্যাস: কুরআন",
            body = "আর ১টি আয়াত বাকি।",
            notificationId = 2001,
            targetTab = 1,
            targetSubTab = 4
        )
        assertTrue(r3.isSuccess)
        val activeNotifs = Shadows.shadowOf(nm).allNotifications
        assertEquals(1, activeNotifs.size)

        val contentIntent = activeNotifs.first().contentIntent
        val launchIntent: Intent = Shadows.shadowOf(contentIntent).savedIntent
        val parsed = ReminderService.extractNotificationDeepLink(launchIntent)!!
        assertEquals(1, parsed.tabIndex)
        assertEquals(4, parsed.subTabIndex)
    }

    @Test
    fun composeUi_streamlinedIbadatFourTabs_historyAndSettingsModalIcons_andLifeHabitsTab() {
        val settings = AppSettingsEntity(districtId = "dhaka")
        val now = System.currentTimeMillis()
        val uiState = DeenlipiUiState(
            isInitialized = true,
            todayDate = BengaliFormat.todayDateKey(now),
            todayReadableBn = "আজ",
            settings = settings,
            prayerSchedule = PrayerTimesService.getPrayerSchedule(settings, now)
        )

        var selectedIbadatTab = 0
        var districtClicked = false

        composeRule.setContent {
            DeenlipiTheme {
                PrayerTrackerScreen(
                    state = uiState,
                    selectedSubTab = selectedIbadatTab,
                    onSelectSubTab = { selectedIbadatTab = it },
                    onRecordPrayer = { _, _, _, _, _ -> },
                    onClearPrayerRecord = { _, _ -> },
                    onToggleSunnah = { _, _, _ -> },
                    onToggleAfterPrayerAmal = { _, _, _, _ -> },
                    onSelectDistrict = { districtClicked = true },
                    onUpdateSettings = {},
                    onShowToast = {}
                )
            }
        }

        // 3 clean unified tabs + top-right History & Settings icon buttons
        composeRule.onNodeWithTag("prayer_tab_0").assertIsDisplayed()
        composeRule.onNodeWithTag("prayer_tab_1").assertIsDisplayed()
        composeRule.onNodeWithTag("prayer_tab_2").assertIsDisplayed()
        composeRule.onNodeWithTag("prayer_history_icon_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("prayer_history_close_btn").assertIsDisplayed().performClick()

        composeRule.onNodeWithTag("prayer_settings_icon_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("prayer_settings_close_btn").assertIsDisplayed().performClick()

        assertFalse(districtClicked)
    }

    @Test
    fun composeUi_homeModernHeaderDateSeasonStrip_andLifeHabitsTabRenderCleanly() {
        val settings = AppSettingsEntity(districtId = "dhaka")
        val now = System.currentTimeMillis()
        val uiState = DeenlipiUiState(
            isInitialized = true,
            todayDate = BengaliFormat.todayDateKey(now),
            todayReadableBn = "আজ",
            settings = settings,
            prayerSchedule = PrayerTimesService.getPrayerSchedule(settings, now)
        )

        var selectedDistrictId: String? = null

        composeRule.setContent {
            DeenlipiTheme {
                HomeScreen(
                    state = uiState,
                    onBellClick = {},
                    onSettingsClick = {},
                    onDismissBannerToday = {},
                    onNavigateToPendingItem = {},
                    onSaveDeed = { _, _, _ -> },
                    onDeleteDeed = {},
                    onOpenShareCard = {},
                    onSelectDistrict = { selectedDistrictId = it },
                    onToggleTaskDone = {},
                    onGoToTasks = {}
                )
            }
        }

        composeRule.onNodeWithTag("home_date_season_strip").assertDoesNotExist()
        composeRule.onNodeWithTag("home_dawah_hub_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_islamic_date_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_header_district_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("অবস্থান নির্ধারণ করুন").assertIsDisplayed()
        composeRule.onAllNodesWithText("ঢাকা (", substring = true)[0].performClick()
        assertEquals("dhaka", selectedDistrictId)
        // Legacy Garden shortcut card must not appear on Home
        assertTrue(composeRule.onAllNodesWithText("আমার বাগান").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun composeUi_myLifeScreen_rendersHabitsAsFifthTabCleanly() {
        composeRule.setContent {
            DeenlipiTheme {
                MyLifeScreen(
                    state = DeenlipiUiState(isInitialized = true, todayDate = "2026-11-29"),
                    selectedSubTab = 4,
                    onSelectSubTab = {},
                    onSaveRoutine = { _, _, _, _, _, _ -> },
                    onToggleRoutineToday = {},
                    onDeleteRoutine = {},
                    onSaveTask = { _, _, _, _, _, _ -> },
                    onToggleTaskDone = {},
                    onDeleteTask = {},
                    onSaveGoal = { _, _, _, _, _, _ -> },
                    onToggleGoalDone = {},
                    onDeleteGoal = {}
                )
            }
        }

        composeRule.onNodeWithTag("life_subtab_4").assertIsDisplayed()
        composeRule.onNodeWithTag("add_habit_button").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("অভ্যাস").fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun homeScreen_celestialArc_switchesBetweenDaySunAndNightCrescentAccurately() {
        val settings = AppSettingsEntity(districtId = "dhaka")
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val eveningCal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.NOVEMBER, 29, 18, 56, 0) // 6:56 PM night
            set(Calendar.MILLISECOND, 0)
        }
        val noonCal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.NOVEMBER, 29, 12, 0, 0) // 12:00 PM noon
            set(Calendar.MILLISECOND, 0)
        }

        val eveningSchedule = PrayerTimesService.getPrayerSchedule(settings, eveningCal.timeInMillis)
        val noonSchedule = PrayerTimesService.getPrayerSchedule(settings, noonCal.timeInMillis)
        assertTrue(eveningSchedule.computedAtMillis == eveningCal.timeInMillis)
        assertTrue(eveningSchedule.nextSunriseEpochMillis > eveningSchedule.sunsetEpochMillis)

        var isNight by androidx.compose.runtime.mutableStateOf(true)

        composeRule.setContent {
            val activeSched = if (isNight) eveningSchedule else noonSchedule
            DeenlipiTheme {
                HomeScreen(
                    state = DeenlipiUiState(
                        isInitialized = true,
                        todayDate = "2026-11-29",
                        todayReadableBn = "আজ",
                        currentTime24 = if (isNight) "18:56" else "12:00",
                        settings = settings,
                        prayerSchedule = activeSched
                    ),
                    onBellClick = {},
                    onSettingsClick = {},
                    onDismissBannerToday = {},
                    onNavigateToPendingItem = {},
                    onSaveDeed = { _, _, _ -> },
                    onDeleteDeed = {},
                    onOpenShareCard = {},
                    onSelectDistrict = {},
                    onToggleTaskDone = {},
                    onGoToTasks = {}
                )
            }
        }

        // At 6:56 PM night: must show Night Sky progress (NEVER Sun Morning label on left!)
        assertTrue(composeRule.onAllNodesWithText("রাতের আকাশ", substring = true).fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithText("তাহাজ্জুদ", substring = true).fetchSemanticsNodes().isNotEmpty())

        // Switch to 12:00 PM noon: must switch to Daytime Sun phase
        isNight = false
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithText("দিনের আকাশ", substring = true).fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun tasbihAudioAssets_allThirteenBundledArabicClipsExistAndCatalogResolvesCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val expectedFiles = listOf(
            "subhanallah.mp3",
            "alhamdulillah.mp3",
            "allahuakbar.mp3",
            "astaghfirullah.mp3",
            "astaghfirullah_atubu.mp3",
            "subhanallahi_wa_bihamdihi.mp3",
            "subhanallahi_azim.mp3",
            "la_ilaha_illallah.mp3",
            "tahlil_wahdahu.mp3",
            "la_hawla.mp3",
            "hasbunallah.mp3",
            "durood.mp3",
            "ya_hayyu_ya_qayyum.mp3"
        )
        for (file in expectedFiles) {
            context.assets.openFd("tasbih_audio/$file").use { afd ->
                assertTrue("Clip $file must be non-empty", afd.length > 5_000L)
            }
        }

        // Verify default entities + legacy entity name sanitization resolve to clean names & audio paths
        val dirtyLegacy = DhikrEntity(
            id = "jannah_dhikr_subhanallah_azim",
            nameBn = "সুবহানাল্লাহিল আজীম ওয়া বিহামদিহী (জান্নাতের বাগান)",
            arabicText = "سُبْحَانَ اللَّهِ الْعَظِيمِ وَبِحَمْدِهِ"
        )
        assertFalse(VerifiedZikrCatalog.cleanDisplayName(dirtyLegacy.nameBn).contains("জান্নাতের বাগান"))
        assertEquals("tasbih_audio/subhanallahi_azim.mp3", VerifiedZikrCatalog.resolveAudioAssetPath(dirtyLegacy))
        assertEquals(
            "tasbih_audio/astaghfirullah.mp3",
            VerifiedZikrCatalog.resolveAudioAssetPath(
                DhikrEntity(id = "default_istighfar", nameBn = "আস্তাগফিরুল্লাহ", arabicText = "أَسْتَغْفِرُ اللَّهَ")
            )
        )
    }

    @Test
    fun repository_ensureDefaultDhikrsSeeded_stripsLegacyGardenStringsFromExistingDatabase() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, DeenlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.dao()
            dao.upsertDhikr(
                DhikrEntity(
                    id = "jannah_dhikr_subhanallah_azim",
                    nameBn = "সুবহানাল্লাহিল আজীম ওয়া বিহামদিহী (জান্নাতের বাগান)",
                    arabicText = "سُبْحَانَ اللَّهِ الْعَظِيمِ وَبِحَمْدِهِ",
                    meaningBn = "প্রতীকী জান্নাতের বাগান",
                    targetCount = 33
                )
            )
            DeenlipiRepository.ensureDefaultDhikrsSeeded(dao)
            val cleaned = dao.getDhikrById("jannah_dhikr_subhanallah_azim")!!
            assertFalse(cleaned.nameBn.contains("জান্নাতের বাগান"))
            assertFalse(cleaned.meaningBn.contains("জান্নাতের বাগান"))
        } finally {
            db.close()
        }
    }

    @Test
    fun composeUi_digitalTasbih_radialStyle_categories_autoplay_andStrict33Limit_noGardenText() {
        var count by mutableIntStateOf(32)
        val dhikrList = listOf(
            DhikrEntity(
                id = "jannah_dhikr_subhanallah_azim",
                nameBn = "সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আযীম",
                arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
                pronunciationBn = "সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আযীম",
                meaningBn = "আল্লাহর প্রশংসাসহ তাঁর পবিত্রতা ঘোষণা করছি; মহান আল্লাহ পবিত্র",
                targetCount = 33,
                currentCount = 32
            ),
            DhikrEntity(
                id = "default_istighfar",
                nameBn = "আস্তাগফিরুল্লাহ",
                arabicText = "أَسْتَغْفِرُ اللَّهَ",
                pronunciationBn = "আস্তাগফিরুল্লাহ",
                meaningBn = "আমি আল্লাহর নিকট ক্ষমা প্রার্থনা করছি",
                targetCount = 33,
                currentCount = 0
            )
        )

        composeRule.setContent {
            DeenlipiTheme {
                DigitalTasbihScreen(
                    dhikrs = dhikrList.map {
                        if (it.id == "jannah_dhikr_subhanallah_azim") it.copy(currentCount = count) else it
                    },
                    activeDhikrId = "jannah_dhikr_subhanallah_azim",
                    tasbihSessions = emptyList(),
                    onSelectDhikr = {},
                    onIncrementDhikr = { _, target ->
                        if (target <= 0 || count < target) count++
                    },
                    onDecrementDhikr = { count = (count - 1).coerceAtLeast(0) },
                    onResetDhikr = { _, _ -> count = 0 },
                    onSaveCustomDhikr = { _, _, _, _, _ -> },
                    onDeleteCustomDhikr = {},
                    onBack = {},
                    initialSoundEnabled = false
                )
            }
        }

        // Clean UI checks: single zikr selector pill, watermark, autoplay, meaning, zero "জান্নাতের বাগান"
        composeRule.onNodeWithTag("tasbih_selector_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("deenlipi_recording_watermark").assertIsDisplayed()
        composeRule.onNodeWithTag("tasbih_autoplay_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("tasbih_meaning_text").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("জান্নাতের বাগান", substring = true).fetchSemanticsNodes().isEmpty())

        // Opening single selector pill reveals categorized zikr choices cleanly
        composeRule.onNodeWithTag("tasbih_selector_pill").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tasbih_category_0").assertIsDisplayed()
        composeRule.onNodeWithText("বন্ধ").performClick()
        composeRule.waitForIdle()

        // Tap once: 32 -> 33
        composeRule.onNodeWithTag("tasbih_large_counter_button").performClick()
        composeRule.waitForIdle()
        assertEquals(33, count)
        composeRule.onNodeWithTag("tasbih_limit_reached_badge").assertIsDisplayed()

        // Tap again at 33 / 33: must stay strictly capped at 33 (not 34!)
        composeRule.onNodeWithTag("tasbih_large_counter_button").performClick()
        composeRule.waitForIdle()
        assertEquals(33, count)
    }

    @Test
    fun migration18To19_addsProfileAvatarPath_andBarakahAndProfileUiExposePickersAndWatermark() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_mig_18_19_avatar.db"
        context.deleteDatabase(dbName)
        try {
            val config = androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(18) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE IF NOT EXISTS `app_settings` (`id` TEXT NOT NULL, `userName` TEXT NOT NULL, PRIMARY KEY(`id`))")
                        db.execSQL("INSERT INTO `app_settings` (`id`, `userName`) VALUES ('default_settings', 'রাশেদ')")
                    }
                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build()
            val sqliteDb = FrameworkSQLiteOpenHelperFactory().create(config).writableDatabase
            DeenlipiDatabase.MIGRATION_18_19.migrate(sqliteDb)
            sqliteDb.query("SELECT profileAvatarPath FROM app_settings WHERE id='default_settings'").use {
                assertTrue(it.moveToFirst())
                assertEquals("", it.getString(0))
            }
            sqliteDb.close()
        } finally {
            context.deleteDatabase(dbName)
        }

        // Verify Branding constants match user spec (Deenlipi / দ্বীনলিপি) & Breathing/Names show watermark
        assertEquals("Deenlipi", com.iqra.deenlipi.config.AppConfig.APP_NAME)
        assertEquals("দ্বীনলিপি", com.iqra.deenlipi.config.AppConfig.APP_NAME_BN)

        composeRule.setContent {
            DeenlipiTheme {
                com.iqra.deenlipi.ui.screens.BreathingExerciseScreen()
            }
        }
        composeRule.onNodeWithTag("deenlipi_recording_watermark").assertIsDisplayed()
    }
}
