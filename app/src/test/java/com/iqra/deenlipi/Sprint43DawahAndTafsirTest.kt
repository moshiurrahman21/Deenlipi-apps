package com.iqra.deenlipi

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.data.DawahCampaignEntity
import com.iqra.deenlipi.data.DawahContactEntity
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.data.QuranGoalEntity
import com.iqra.deenlipi.data.RijalulFajrAttendanceEntity
import com.iqra.deenlipi.data.RijalulFajrChildEntity
import com.iqra.deenlipi.data.repositories.DeenlipiRepository
import com.iqra.deenlipi.services.BackupRestoreService
import com.iqra.deenlipi.services.DawahRijalulFajrService
import com.iqra.deenlipi.services.DeenlipiAudioCatalog
import com.iqra.deenlipi.services.RijalulCardMode
import com.iqra.deenlipi.services.RijalulCardTheme
import com.iqra.deenlipi.services.RijalulFajrPhotoCardService
import com.iqra.deenlipi.services.RijalulPhotoCardInput
import com.iqra.deenlipi.services.ShareCardRenderer
import com.iqra.deenlipi.services.GallerySaveOutcome
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.dialogs.RijalulFajrPhotoCardDialog
import com.iqra.deenlipi.ui.screens.DawahRijalulFajrScreen
import java.io.File
import java.io.FileOutputStream
import com.iqra.deenlipi.ui.screens.HomeScreen
import com.iqra.deenlipi.ui.screens.QuranReaderScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import kotlinx.coroutines.runBlocking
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
class Sprint43DawahAndTafsirTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rijalulFajrService_computesStreaksWithExcusedProtectionAndHistory() {
        val child = RijalulFajrChildEntity(
            id = "child_1",
            campaignId = "camp_1",
            childName = "ওমর ফারুক",
            ageYears = 10,
            goalDays = 40
        )
        val today = "2026-12-02"
        // 3 days present, 1 day EXCUSED in middle -> continuous streak remains 3 without breaking!
        val attendances = listOf(
            RijalulFajrAttendanceEntity(childId = "child_1", campaignId = "camp_1", dateKey = "2026-12-02", status = DawahRijalulFajrService.ATTENDANCE_PRESENT),
            RijalulFajrAttendanceEntity(childId = "child_1", campaignId = "camp_1", dateKey = "2026-12-01", status = DawahRijalulFajrService.ATTENDANCE_EXCUSED),
            RijalulFajrAttendanceEntity(childId = "child_1", campaignId = "camp_1", dateKey = "2026-11-30", status = DawahRijalulFajrService.ATTENDANCE_PRESENT),
            RijalulFajrAttendanceEntity(childId = "child_1", campaignId = "camp_1", dateKey = "2026-11-29", status = DawahRijalulFajrService.ATTENDANCE_PRESENT)
        )

        val progress = DawahRijalulFajrService.computeChildProgress(child, attendances, today)
        assertEquals(3, progress.totalPresentDays)
        assertEquals(1, progress.excusedDays)
        assertEquals(3, progress.currentStreakDays)
        assertEquals(DawahRijalulFajrService.ATTENDANCE_PRESENT, progress.todayStatus)

        val history = DawahRijalulFajrService.computeAttendanceHistory(attendances, "camp_1", days = 14, todayDateKey = today)
        assertEquals(14, history.size)
        assertEquals(1, history.last().presentCount)
        assertEquals(0, history[history.size - 2].presentCount) // Excused does not count as present turnout
        assertEquals(1, history[history.size - 3].presentCount)
    }

    @Test
    fun dawahSummary_computesPipelineFollowUpsAndStages() {
        val today = "2026-12-02"
        val contacts = listOf(
            DawahContactEntity(id = "c1", personName = "তানভীর ভাই", stage = DawahRijalulFajrService.STAGE_NEW, followUpDateKey = "2026-12-02", lastContactDateKey = "2026-12-02", createdDateKey = "2026-12-02"),
            DawahContactEntity(id = "c2", personName = "সুমন ভাই", stage = DawahRijalulFajrService.STAGE_INTERESTED, followUpDateKey = "2026-12-01", lastContactDateKey = "2026-12-01", createdDateKey = "2026-12-01"),
            DawahContactEntity(id = "c3", personName = "কামাল ভাই", stage = DawahRijalulFajrService.STAGE_REGULAR, followUpDateKey = "", lastContactDateKey = "2026-12-02", createdDateKey = "2026-12-01")
        )

        val summary = DawahRijalulFajrService.computeDawahSummary(contacts, dailyTarget = 4, todayDateKey = today)
        assertEquals(2, summary.todayDawahCount)
        assertEquals(3, summary.monthDawahCount)
        assertEquals(2, summary.dueFollowUpsToday)
        assertEquals(1, summary.visitedOrRegularCount)
        assertEquals(4, summary.dailyTarget)
    }

    @Test
    fun repositoryAndMigration19To20_persistsAndBackupsDawahAndRijalulFajrCleanly() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val migDbName = "test_mig_19_20_dawah.db"
        context.deleteDatabase(migDbName)
        try {
            val config = androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(migDbName)
                .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(19) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE IF NOT EXISTS `app_settings` (`id` TEXT NOT NULL, `userName` TEXT NOT NULL, `profileAvatarPath` TEXT NOT NULL DEFAULT '', PRIMARY KEY(`id`))")
                        db.execSQL("INSERT INTO `app_settings` (`id`, `userName`, `profileAvatarPath`) VALUES ('default_settings', 'তারেক', '')")
                    }
                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build()
            val sqliteDb = FrameworkSQLiteOpenHelperFactory().create(config).writableDatabase
            DeenlipiDatabase.MIGRATION_19_20.migrate(sqliteDb)
            sqliteDb.query("SELECT name FROM sqlite_master WHERE type='table' AND name IN ('dawah_campaigns','rijalul_fajr_children','rijalul_fajr_attendance','dawah_contacts','dawah_daily_checklists')").use { cursor ->
                assertEquals(5, cursor.count)
            }
            sqliteDb.close()
        } finally {
            context.deleteDatabase(migDbName)
        }

        val db = Room.inMemoryDatabaseBuilder(context, DeenlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.dao()
            val repo = DeenlipiRepository(dao)
            repo.ensureInitialized()

            val campaigns = dao.getAllDawahCampaignsOnce()
            assertTrue(campaigns.isNotEmpty())
            val campId = campaigns.first().id

            val child = repo.registerRijalulFajrChild(
                campaignId = campId,
                childName = "রাফি আহমেদ",
                ageYears = 9,
                guardianNameAndArea = "কামাল ভাই, ৩ নং রোড",
                guardianPhone = "",
                fajrBuddyName = "আরিয়ান",
                goalDays = 40,
                markTodayPresent = true
            )
            val contact = repo.saveDawahContact(
                campaignId = campId,
                personName = "নাসির ভাই",
                relationOrArea = "প্রতিবেশী / মহল্লা",
                dawahTopic = "জামাতে নামাজের আহ্বান",
                stage = DawahRijalulFajrService.STAGE_NEW,
                followUpDateKey = "2026-12-03",
                note = "মাগরিবের পরে দেখা করার কথা"
            )
            val advanced = repo.advanceDawahContactStage(contact.id)
            assertEquals(DawahRijalulFajrService.STAGE_INTERESTED, advanced?.stage)

            val json = BackupRestoreService.exportBackupJson(dao)
            val preview = BackupRestoreService.validateAndPreviewBackup(json).getOrThrow()
            assertEquals(1, preview.payload.rijalulFajrChildren.size)
            assertEquals(1, preview.payload.dawahContacts.size)

            dao.clearAllUserDataAndSeedDefaultHabit(
                defaultHabit = com.iqra.deenlipi.data.HabitEntity(title = "ফজরের নামাজ"),
                resetSettings = com.iqra.deenlipi.data.AppSettingsEntity()
            )
            assertTrue(dao.getAllRijalulFajrChildrenOnce().isEmpty())

            BackupRestoreService.applyRestore(dao, preview.payload)
            assertEquals(child.childName, dao.getAllRijalulFajrChildrenOnce().single().childName)
            assertEquals(DawahRijalulFajrService.STAGE_INTERESTED, dao.getAllDawahContactsOnce().single().stage)
        } finally {
            db.close()
        }
    }

    @Test
    fun nasheedsRemovedFromAudioCatalog_onlyVerifiedAdhansRemain() {
        assertFalse(DeenlipiAudioCatalog.NASHEED_TRACKS.any { it.id.startsWith("nasheed_") })
        assertEquals(listOf("adhan_aaqib_azeez", "adhan_maahur_saeed"), DeenlipiAudioCatalog.NASHEED_TRACKS.map { it.id })
    }

    @Test
    fun composeUi_dawahHubAndHomeCardWorkCleanly() {
        var openedDawahFromHome = false
        var addedChildName = ""
        val sampleCampaign = DawahCampaignEntity(
            id = "c_demo",
            title = "বায়তুল আমান ৪০ দিন রিজালুল ফজর",
            mosqueOrArea = "বায়তুল আমান মসজিদ"
        )

        composeRule.setContent {
            DeenlipiTheme {
                HomeScreen(
                    state = DeenlipiUiState(isInitialized = true, todayDate = "2026-12-02"),
                    onBellClick = {},
                    onSettingsClick = {},
                    onDismissBannerToday = {},
                    onNavigateToPendingItem = {},
                    onSaveDeed = { _, _, _ -> },
                    onDeleteDeed = {},
                    onOpenShareCard = {},
                    onSelectDistrict = {},
                    onToggleTaskDone = {},
                    onGoToTasks = {},
                    onGoToDawahHub = { openedDawahFromHome = true }
                )
            }
        }

        // Rijalul Fajr & Dawah hero card is now prominent right at the top of Home (date strip removed)
        composeRule.onNodeWithTag("home_date_season_strip").assertDoesNotExist()
        composeRule.onNodeWithTag("home_dawah_hub_card").assertIsDisplayed().performClick()
        assertTrue(openedDawahFromHome)
    }

    @Test
    fun composeUi_dawahScreenDialogsAndTabsRenderInteractiveControls() {
        var recordedChildName = ""
        val camp = DawahCampaignEntity(id = "c1", title = "মহল্লা মসজিদ রিজালুল ফজর")
        composeRule.setContent {
            DeenlipiTheme {
                DawahRijalulFajrScreen(
                    todayDateKey = "2026-12-02",
                    campaigns = listOf(camp),
                    children = emptyList(),
                    contacts = emptyList(),
                    onRegisterChild = { _, name, _, _, _, _, _ -> recordedChildName = name }
                )
            }
        }

        composeRule.onNodeWithTag("dawah_hub_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("dawah_hub_list")
            .performScrollToNode(hasTestTag("rijalul_add_child_btn"))
        composeRule.onNodeWithTag("rijalul_add_child_btn").performClick()
        composeRule.onNodeWithTag("dialog_child_name_input").performTextInput("সাআদ")
        composeRule.onNodeWithTag("dialog_save_child_btn").performClick()
        assertEquals("সাআদ", recordedChildName)

        composeRule.onNodeWithTag("dawah_tab_1").performClick()
        composeRule.onNodeWithTag("dawah_hub_list")
            .performScrollToNode(hasTestTag("dawah_add_contact_btn"))
        composeRule.onNodeWithTag("dawah_add_contact_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("dawah_tab_2").performClick()
        composeRule.onNodeWithTag("dawah_hub_list")
            .performScrollToNode(hasTestTag("dawah_add_campaign_btn"))
        composeRule.onNodeWithTag("dawah_add_campaign_btn").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("dawah_tab_3").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun migration20To21_andEditUpdateChildAndDawahContactPreserveHistoryCleanly() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val migDbName = "test_mig_20_21_rijalul.db"
        context.deleteDatabase(migDbName)
        try {
            val config = androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(migDbName)
                .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(20) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE IF NOT EXISTS `rijalul_fajr_children` (`id` TEXT NOT NULL, `campaignId` TEXT NOT NULL, `childName` TEXT NOT NULL, `ageYears` INTEGER NOT NULL, `guardianNameAndArea` TEXT NOT NULL, `guardianPhone` TEXT NOT NULL, `fajrBuddyName` TEXT NOT NULL, `goalDays` INTEGER NOT NULL, `isActive` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `dawah_contacts` (`id` TEXT NOT NULL, `campaignId` TEXT NOT NULL, `personName` TEXT NOT NULL, `relationOrArea` TEXT NOT NULL, `dawahTopic` TEXT NOT NULL, `stage` TEXT NOT NULL, `followUpDateKey` TEXT NOT NULL, `lastContactDateKey` TEXT NOT NULL, `createdDateKey` TEXT NOT NULL, `note` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                        db.execSQL("INSERT INTO `rijalul_fajr_children` (`id`,`campaignId`,`childName`,`ageYears`,`guardianNameAndArea`,`guardianPhone`,`fajrBuddyName`,`goalDays`,`isActive`,`createdAt`,`updatedAt`) VALUES ('ch1','camp1','আরিয়ান',10,'সেলিম ভাই','','',40,1,100,100)")
                        db.execSQL("INSERT INTO `dawah_contacts` (`id`,`campaignId`,`personName`,`relationOrArea`,`dawahTopic`,`stage`,`followUpDateKey`,`lastContactDateKey`,`createdDateKey`,`note`,`createdAt`,`updatedAt`) VALUES ('dc1','camp1','তানভীর','প্রতিবেশী','নামাজ','NEW','2026-12-03','2026-12-02','2026-12-02','',100,100)")
                    }
                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build()
            val sqliteDb = FrameworkSQLiteOpenHelperFactory().create(config).writableDatabase
            DeenlipiDatabase.MIGRATION_20_21.migrate(sqliteDb)
            sqliteDb.query("SELECT photoPath FROM rijalul_fajr_children WHERE id='ch1'").use { c ->
                assertTrue(c.moveToFirst())
                assertEquals("", c.getString(0))
            }
            sqliteDb.query("SELECT guardianName, phoneNumber, inviteTargetCount, outreachCount FROM dawah_contacts WHERE id='dc1'").use { c ->
                assertTrue(c.moveToFirst())
                assertEquals("", c.getString(0))
                assertEquals(1, c.getInt(2))
                assertEquals(1, c.getInt(3))
            }
            sqliteDb.close()
        } finally {
            context.deleteDatabase(migDbName)
        }

        val db = Room.inMemoryDatabaseBuilder(context, DeenlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = DeenlipiRepository(db.dao())
            repo.ensureInitialized()
            val campId = db.dao().getAllDawahCampaignsOnce().first().id

            val child = repo.registerRijalulFajrChild(
                campaignId = campId,
                childName = "সাইদ",
                ageYears = 11,
                guardianNameAndArea = "রফিক",
                guardianPhone = "01710001122",
                fajrBuddyName = "হাসান",
                goalDays = 40,
                photoPath = "/tmp/sample.jpg",
                markTodayPresent = true
            )
            val updatedChild = repo.updateRijalulFajrChild(
                childId = child.id,
                childName = "সাইদ আহমদ",
                ageYears = 12,
                guardianNameAndArea = "রফিকুল ইসলাম",
                guardianPhone = "01710009999",
                fajrBuddyName = "ওমর",
                goalDays = 40,
                photoPath = "/tmp/updated.jpg"
            )!!
            assertEquals("সাইদ আহমদ", updatedChild.childName)
            assertEquals("/tmp/updated.jpg", updatedChild.photoPath)

            val contact = repo.saveDawahContact(
                campaignId = campId,
                personName = "নাবিল ভাই",
                relationOrArea = "প্রতিবেশী",
                dawahTopic = "জামাতে ফজর",
                stage = DawahRijalulFajrService.STAGE_NEW,
                followUpDateKey = "2026-12-03",
                note = "প্রথম দাওয়াত",
                guardianName = "কামাল সাহেব",
                phoneNumber = "01811223344",
                inviteTargetCount = 5
            )
            val editedContact = repo.updateDawahContact(
                contactId = contact.id,
                personName = "নাবিল হোসেন",
                guardianName = "হাজী কামাল",
                phoneNumber = "01811229999",
                relationOrArea = "বন্ধু",
                dawahTopic = "রিজালুল ফজর",
                stage = DawahRijalulFajrService.STAGE_INTERESTED,
                inviteTargetCount = 7,
                followUpDateKey = "2026-12-04",
                note = "আপডেট নোট"
            )!!
            assertEquals("নাবিল হোসেন", editedContact.personName)
            assertEquals("হাজী কামাল", editedContact.guardianName)
            assertEquals("01811229999", editedContact.phoneNumber)
            assertEquals(7, editedContact.inviteTargetCount)

            val summary = DawahRijalulFajrService.computeDawahSummary(listOf(editedContact), dailyTarget = 3, todayDateKey = "2026-12-03")
            assertEquals(7, summary.totalInviteTargets)
            assertEquals(1, summary.totalOutreachCount)
        } finally {
            db.close()
        }
    }

    @Test
    fun rijalulFajrPhotoCardService_rendersAllModesThemesAndPersistsPhoto() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sourceImg = File(context.cacheDir, "test_avatar_src.png")
        try {
            val bmp = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888).apply {
                eraseColor(Color.rgb(25, 110, 75))
            }
            FileOutputStream(sourceImg).use { out ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val savedPath = RijalulFajrPhotoCardService.savePickedPhotoToAppStorage(
                context = context,
                uri = Uri.fromFile(sourceImg),
                keyPrefix = "unit_test_kid"
            )
            assertTrue("Picked photo must persist inside app files dir", savedPath != null && File(savedPath).exists())

            RijalulCardMode.entries.forEach { mode ->
                RijalulCardTheme.entries.forEach { theme ->
                    val rendered = RijalulFajrPhotoCardService.renderCardBitmap(
                        context = context,
                        input = RijalulPhotoCardInput(
                            mode = mode,
                            theme = theme,
                            personName = "ওমর ফারুক",
                            mosqueName = "তিলপাপাড়া জামে মসজিদ",
                            currentDays = if (mode == RijalulCardMode.CERTIFICATE_40) 40 else 18,
                            goalDays = 40,
                            streakDays = 18,
                            photoPath = savedPath ?: ""
                        )
                    )
                    if (mode == RijalulCardMode.CERTIFICATE_40) {
                        assertEquals(RijalulFajrPhotoCardService.CERT_WIDTH, rendered.width)
                        assertEquals(RijalulFajrPhotoCardService.CERT_HEIGHT, rendered.height)
                    } else {
                        assertEquals(RijalulFajrPhotoCardService.CARD_WIDTH, rendered.width)
                        assertEquals(RijalulFajrPhotoCardService.CARD_HEIGHT, rendered.height)
                    }
                }
            }
            if (savedPath != null) File(savedPath).delete()
        } finally {
            sourceImg.delete()
        }
    }

    @Test
    fun composeUi_rijalulPhotoCardDialogSwitchesModesThemesAndDisplaysControls() {
        var closed = false
        composeRule.setContent {
            DeenlipiTheme {
                RijalulFajrPhotoCardDialog(
                    initialInput = RijalulPhotoCardInput(
                        personName = "ওমর",
                        mosqueName = "মহল্লা মসজিদ",
                        currentDays = 15,
                        goalDays = 40
                    ),
                    onDismiss = { closed = true }
                )
            }
        }

        composeRule.onNodeWithTag("rijalul_photo_card_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("rijalul_photo_card_preview").assertIsDisplayed()
        composeRule.onNodeWithTag("card_mode_DAWAH_INVITE").performClick()
        composeRule.onNodeWithTag("card_mode_CERTIFICATE_40").performClick()
        composeRule.onNodeWithTag("card_theme_IVORY_MINIMAL").performClick()
        composeRule.onNodeWithTag("rijalul_card_name_input").performScrollTo()
        composeRule.onNodeWithTag("rijalul_card_name_input").performTextClearance()
        composeRule.onNodeWithTag("rijalul_card_name_input").performTextInput("সাআদ")
        composeRule.onNodeWithTag("rijalul_card_save_gallery_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("rijalul_card_share_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("rijalul_photo_card_close_btn").performClick()
        assertTrue(closed)
    }

    @Test
    fun composeUi_dawahScreenOpensPhotoCardFromChildAndCertTab() {
        val child = RijalulFajrChildEntity(id = "ch_hero", campaignId = "c1", childName = "তালহা", ageYears = 11, goalDays = 40)
        val camp = DawahCampaignEntity(id = "c1", title = "মসজিদ ক্যাম্পেইন", mosqueOrArea = "বায়তুল আমান মসজিদ")
        composeRule.setContent {
            DeenlipiTheme {
                DawahRijalulFajrScreen(
                    todayDateKey = "2026-12-03",
                    campaigns = listOf(camp),
                    children = listOf(child),
                    attendances = emptyList(),
                    contacts = emptyList()
                )
            }
        }

        composeRule.onNodeWithTag("rijalul_open_card_studio_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("rijalul_photo_card_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("rijalul_photo_card_close_btn").performClick()

        composeRule.onNodeWithTag("dawah_hub_list")
            .performScrollToNode(hasTestTag("rijalul_child_card_btn_ch_hero"))
        composeRule.onNodeWithTag("rijalul_child_card_btn_ch_hero").performClick()
        composeRule.onNodeWithTag("rijalul_photo_card_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("rijalul_photo_card_close_btn").performClick()

        composeRule.onNodeWithTag("dawah_tab_2").performClick()
        composeRule.onNodeWithTag("dawah_hub_list")
            .performScrollToNode(hasTestTag("rijalul_open_cert_card_btn"))
        composeRule.onNodeWithTag("rijalul_open_cert_card_btn").performClick()
        composeRule.onNodeWithTag("rijalul_photo_card_dialog").assertIsDisplayed()
    }

    @Test
    fun composeUi_dawahUnifiedEntrySavesAndOpensInvitePhotoCardInOneStep() {
        var savedContactName = ""
        val camp = DawahCampaignEntity(id = "c1", title = "মসজিদ ক্যাম্পেইন", mosqueOrArea = "বায়তুল আমান মসজিদ")
        composeRule.setContent {
            DeenlipiTheme {
                DawahRijalulFajrScreen(
                    todayDateKey = "2026-12-03",
                    campaigns = listOf(camp),
                    children = emptyList(),
                    attendances = emptyList(),
                    contacts = emptyList(),
                    onSaveDawahContactFull = { _, name, _, _, _, _, _, _, _, _ ->
                        savedContactName = name
                    }
                )
            }
        }

        composeRule.onNodeWithTag("dawah_tab_1").performClick()
        composeRule.onNodeWithTag("dawah_add_contact_btn").performClick()
        composeRule.onNodeWithTag("dialog_dawah_name_input").performTextInput("নাবিল ভাই")
        composeRule.onNodeWithTag("dialog_save_and_card_dawah_btn").performClick()
        assertEquals("নাবিল ভাই", savedContactName)
        composeRule.onNodeWithTag("rijalul_photo_card_dialog").assertIsDisplayed()
    }

    @Test
    fun composeUi_quranReaderRendersCleanlyWithoutTafsirButtonOrDialog() {
        composeRule.setContent {
            DeenlipiTheme {
                QuranReaderScreen(
                    surahNumber = 1,
                    initialAyahNumber = 1,
                    bookmarks = emptyList(),
                    goal = QuranGoalEntity(),
                    onRecordRead = { _, _, _, _ -> },
                    onToggleBookmark = { _, _, _, _ -> },
                    onUpdateDisplaySettings = { _, _, _ -> },
                    onNavigateSurah = { _, _ -> },
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ayah_lazy_column").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("ayah_tafsir_btn_1").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("তাফসীর", substring = true).fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun rankingAndPriorDaysImmutability_andMigration21To22_workEndToEnd() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val migDbName = "test_mig_21_22_${System.currentTimeMillis()}.db"
        try {
            val helperConfig = androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(migDbName)
                .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(21) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `rijalul_fajr_children` (
                                `id` TEXT NOT NULL PRIMARY KEY,
                                `campaignId` TEXT NOT NULL,
                                `childName` TEXT NOT NULL,
                                `ageYears` INTEGER NOT NULL,
                                `guardianNameAndArea` TEXT NOT NULL,
                                `guardianPhone` TEXT NOT NULL,
                                `fajrBuddyName` TEXT NOT NULL,
                                `goalDays` INTEGER NOT NULL,
                                `photoPath` TEXT NOT NULL,
                                `isActive` INTEGER NOT NULL,
                                `createdAt` INTEGER NOT NULL,
                                `updatedAt` INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `dawah_contacts` (
                                `id` TEXT NOT NULL PRIMARY KEY,
                                `campaignId` TEXT NOT NULL,
                                `personName` TEXT NOT NULL,
                                `guardianName` TEXT NOT NULL,
                                `phoneNumber` TEXT NOT NULL,
                                `relationOrArea` TEXT NOT NULL,
                                `dawahTopic` TEXT NOT NULL,
                                `stage` TEXT NOT NULL,
                                `inviteTargetCount` INTEGER NOT NULL,
                                `outreachCount` INTEGER NOT NULL,
                                `followUpDateKey` TEXT NOT NULL,
                                `lastContactDateKey` TEXT NOT NULL,
                                `createdDateKey` TEXT NOT NULL,
                                `note` TEXT NOT NULL,
                                `createdAt` INTEGER NOT NULL,
                                `updatedAt` INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build()
            val sqliteDb = FrameworkSQLiteOpenHelperFactory().create(helperConfig).writableDatabase
            DeenlipiDatabase.MIGRATION_21_22.migrate(sqliteDb)
            sqliteDb.query("PRAGMA table_info(`rijalul_fajr_children`)").use { c ->
                val cols = mutableSetOf<String>()
                while (c.moveToNext()) cols.add(c.getString(1))
                assertTrue(cols.contains("priorCompletedDays"))
                assertTrue(cols.contains("dawahTargetCount"))
            }
            sqliteDb.query("PRAGMA table_info(`dawah_contacts`)").use { c ->
                val cols = mutableSetOf<String>()
                while (c.moveToNext()) cols.add(c.getString(1))
                assertTrue(cols.contains("inviterChildId"))
            }
            sqliteDb.close()
        } finally {
            context.deleteDatabase(migDbName)
        }

        val db = Room.inMemoryDatabaseBuilder(context, DeenlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = DeenlipiRepository(db.dao())
            repo.ensureInitialized()
            val campId = db.dao().getAllDawahCampaignsOnce().first().id

            // Register member with 5 prior days (locked after registration) and beginner with 0 prior days
            val senior = repo.registerRijalulFajrChild(
                campaignId = campId,
                childName = "সালেহ",
                ageYears = 13,
                guardianNameAndArea = "মসজিদ পাড়া",
                guardianPhone = "",
                fajrBuddyName = "",
                goalDays = 40,
                photoPath = "",
                markTodayPresent = true,
                priorCompletedDays = 5,
                dawahTargetCount = 7
            )
            assertEquals(5, senior.priorCompletedDays)
            assertEquals(7, senior.dawahTargetCount)

            // Attempting update must NEVER alter priorCompletedDays
            val afterEdit = repo.updateRijalulFajrChild(
                childId = senior.id,
                childName = "সালেহ আহমদ",
                ageYears = 14,
                guardianNameAndArea = "মসজিদ পাড়া",
                guardianPhone = "01711000000",
                fajrBuddyName = "তালহা",
                goalDays = 40,
                photoPath = "",
                dawahTargetCount = 10
            )!!
            assertEquals("সালেহ আহমদ", afterEdit.childName)
            assertEquals(5, afterEdit.priorCompletedDays)
            assertEquals(10, afterEdit.dawahTargetCount)

            val beginner = repo.registerRijalulFajrChild(
                campaignId = campId,
                childName = "আদনান",
                ageYears = 10,
                guardianNameAndArea = "উত্তর পাড়া",
                guardianPhone = "",
                fajrBuddyName = "",
                goalDays = 40,
                markTodayPresent = true,
                priorCompletedDays = 0,
                dawahTargetCount = 5
            )

            // Save a contact linked to senior as inviter
            val invited = repo.saveDawahContact(
                campaignId = campId,
                personName = "রাফি",
                relationOrArea = "প্রতিবেশী",
                dawahTopic = "জামাতে ফজর",
                stage = DawahRijalulFajrService.STAGE_INTERESTED,
                followUpDateKey = "2026-12-05",
                note = "আগ্রহী",
                inviterChildId = senior.id
            )
            assertEquals(senior.id, invited.inviterChildId)

            val todayKey = com.iqra.deenlipi.config.BengaliFormat.todayDateKey()
            val allAttendance = db.dao().getAllRijalulFajrAttendancesOnce()
            val ranked = DawahRijalulFajrService.rankChildrenProgress(
                listOf(
                    DawahRijalulFajrService.computeChildProgress(beginner, allAttendance, todayKey),
                    DawahRijalulFajrService.computeChildProgress(afterEdit, allAttendance, todayKey)
                )
            )
            assertEquals(afterEdit.id, ranked[0].child.id)
            assertEquals(1, ranked[0].rankPosition)
            assertEquals(6, ranked[0].totalPresentDays)
            assertEquals(6, ranked[0].currentStreakDays)
            assertEquals(beginner.id, ranked[1].child.id)
            assertEquals(2, ranked[1].rankPosition)
            assertEquals(1, ranked[1].totalPresentDays)
        } finally {
            db.close()
        }
    }

    @Test
    fun savedMosqueImamAuthorityPrefs_andCertificateBitmapRendering_workCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        RijalulFajrPhotoCardService.saveMosqueName(context, "তাকওয়া জামে মসজিদ")
        RijalulFajrPhotoCardService.saveFajrTime(context, "ভোর ৫:২০")
        RijalulFajrPhotoCardService.saveImamName(context, "মাওলানা আব্দুর রহমান")
        RijalulFajrPhotoCardService.saveIssuerAuthority(context, "রিজালুল ফজর পরিচালনা পর্ষদ")

        assertEquals("তাকওয়া জামে মসজিদ", RijalulFajrPhotoCardService.getSavedMosqueName(context))
        assertEquals("ভোর ৫:২০", RijalulFajrPhotoCardService.getSavedFajrTime(context))
        assertEquals("মাওলানা আব্দুর রহমান", RijalulFajrPhotoCardService.getSavedImamName(context))
        assertEquals("রিজালুল ফজর পরিচালনা পর্ষদ", RijalulFajrPhotoCardService.getSavedIssuerAuthority(context))

        val certBmp = RijalulFajrPhotoCardService.renderCardBitmap(
            context,
            RijalulPhotoCardInput(
                mode = RijalulCardMode.CERTIFICATE_40,
                theme = RijalulCardTheme.EMERALD_NOOR,
                personName = "সাইফুর রহমান",
                mosqueName = RijalulFajrPhotoCardService.getSavedMosqueName(context),
                currentDays = 40,
                goalDays = 40,
                streakDays = 40,
                imamName = RijalulFajrPhotoCardService.getSavedImamName(context),
                issuerAuthority = RijalulFajrPhotoCardService.getSavedIssuerAuthority(context),
                campaignTitle = "রিজালুল ফজর · পর্ব ১",
                rankNumber = 1,
                rankTierBn = "ফজরের বীর 🏆"
            )
        )
        assertEquals(RijalulFajrPhotoCardService.CERT_WIDTH, certBmp.width)
        assertEquals(RijalulFajrPhotoCardService.CERT_HEIGHT, certBmp.height)
        certBmp.recycle()

        // Gallery permission helper returns false cleanly on SDK 34+ scoped MediaStore
        assertFalse(ShareCardRenderer.needsLegacyGalleryWritePermission(context))
    }

    @Test
    fun composeUi_memberProfileDawahHistory_andLockedPriorDaysOnEdit_workCleanly() {
        val senior = RijalulFajrChildEntity(
            id = "ch_senior",
            campaignId = "c1",
            childName = "সালেহ",
            ageYears = 13,
            goalDays = 40,
            priorCompletedDays = 10,
            dawahTargetCount = 6
        )
        val beginner = RijalulFajrChildEntity(
            id = "ch_beg",
            campaignId = "c1",
            childName = "রাফিদ",
            ageYears = 9,
            goalDays = 40,
            priorCompletedDays = 0,
            dawahTargetCount = 4
        )
        val contact = DawahContactEntity(
            id = "dc_hist",
            campaignId = "c1",
            inviterChildId = "ch_senior",
            personName = "হামজা ভাই",
            stage = DawahRijalulFajrService.STAGE_INTERESTED,
            lastContactDateKey = "2026-12-03",
            createdDateKey = "2026-12-03"
        )
        val camp = DawahCampaignEntity(id = "c1", title = "মসজিদ ক্যাম্পেইন", mosqueOrArea = "বায়তুল আমান মসজিদ")

        composeRule.setContent {
            DeenlipiTheme {
                DawahRijalulFajrScreen(
                    todayDateKey = "2026-12-03",
                    campaigns = listOf(camp),
                    children = listOf(beginner, senior),
                    attendances = emptyList(),
                    contacts = listOf(contact)
                )
            }
        }

        // Verify rank badges rendered
        composeRule.onNodeWithTag("dawah_hub_list").performScrollToNode(hasTestTag("rijalul_child_card_ch_senior"))
        composeRule.onNodeWithTag("rijalul_child_rank_ch_senior", useUnmergedTree = true).assertIsDisplayed()

        // Tap senior profile -> opens dedicated full-screen interactive Member Profile page
        composeRule.onNodeWithTag("rijalul_child_profile_ch_senior").performClick()
        composeRule.onNodeWithTag("rijalul_member_profile_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("member_profile_list")
            .performScrollToNode(hasTestTag("member_dawah_progress_count"))
        composeRule.onNodeWithTag("member_dawah_progress_count").assertIsDisplayed()
        composeRule.onNodeWithTag("member_profile_list")
            .performScrollToNode(hasTestTag("member_dawah_history_item_dc_hist"))
        composeRule.onNodeWithTag("member_dawah_history_item_dc_hist").assertIsDisplayed()

        // Navigate back to Attendance list & test Edit dialog hides editable prior-days field (shows locked pill)
        composeRule.onNodeWithTag("member_profile_back_btn").performClick()
        composeRule.onNodeWithTag("dawah_hub_list").performScrollToNode(hasTestTag("rijalul_child_card_ch_senior"))
        composeRule.onNodeWithTag("rijalul_edit_child_btn_ch_senior", useUnmergedTree = true).performClick()
        composeRule.onNodeWithTag("dialog_child_prior_locked_label").performScrollTo().assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("dialog_child_prior_days_input").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithText("বাতিল").performClick()

        // New child dialog DOES show editable prior-days input once
        composeRule.onNodeWithTag("dawah_hub_list").performScrollToNode(hasTestTag("rijalul_add_child_btn"))
        composeRule.onNodeWithTag("rijalul_add_child_btn").performClick()
        composeRule.onNodeWithTag("dialog_child_prior_days_input").performScrollTo().assertIsDisplayed()
    }
}
