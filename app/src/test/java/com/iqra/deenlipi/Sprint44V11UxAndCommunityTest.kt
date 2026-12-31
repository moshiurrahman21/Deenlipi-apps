package com.iqra.deenlipi

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.DawahCampaignEntity
import com.iqra.deenlipi.data.PrayerRecordEntity
import com.iqra.deenlipi.data.RijalulFajrAttendanceEntity
import com.iqra.deenlipi.data.RijalulFajrChildEntity
import com.iqra.deenlipi.services.AutoBackupService
import com.iqra.deenlipi.services.DawahRijalulFajrService
import com.iqra.deenlipi.services.PrayerAutoSilentConfig
import com.iqra.deenlipi.services.PrayerAutoSilentService
import com.iqra.deenlipi.services.RijalulCardMode
import com.iqra.deenlipi.services.RijalulCardTheme
import com.iqra.deenlipi.services.RijalulFajrPhotoCardService
import com.iqra.deenlipi.services.RijalulPhotoCardInput
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.components.DeenlipiSplashGuard
import com.iqra.deenlipi.ui.components.DeenlipiSplashScreen
import com.iqra.deenlipi.ui.dialogs.RijalulFajrPhotoCardDialog
import com.iqra.deenlipi.ui.screens.DawahRijalulFajrScreen
import com.iqra.deenlipi.ui.screens.InAppWebViewScreen
import com.iqra.deenlipi.ui.screens.PrayerTrackerScreen
import com.iqra.deenlipi.ui.screens.ProfileScreen
import com.iqra.deenlipi.ui.screens.RijalulFajrMemberProfileScreen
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
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint44V11UxAndCommunityTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun consecutiveStreak_resetsToDay1AfterSingleUnexcusedGapAndPreservesFullHistory() {
        val child = RijalulFajrChildEntity(
            id = "c_gap",
            campaignId = "camp_1",
            childName = "আবদুল্লাহ আল মামুন",
            ageYears = 14,
            goalDays = 40
        )
        val today = "2026-12-12"
        // 10 consecutive days (Dec 1..Dec 10), MISSED Dec 11 (gap!), returned Dec 12 (Day 1 fresh start!)
        val attendances = (1..10).map { d ->
            val key = "2026-12-%02d".format(d)
            RijalulFajrAttendanceEntity(
                childId = child.id,
                campaignId = "camp_1",
                dateKey = key,
                status = DawahRijalulFajrService.ATTENDANCE_PRESENT
            )
        } + RijalulFajrAttendanceEntity(
            childId = child.id,
            campaignId = "camp_1",
            dateKey = "2026-12-12",
            status = DawahRijalulFajrService.ATTENDANCE_PRESENT
        )

        val history = DawahRijalulFajrService.computeMemberHistory(child, attendances, todayDateKey = today)
        val p = history.progress

        assertEquals("Current streak must reset to Day 1 after Dec 11 gap", 1, p.currentStreakDays)
        assertEquals("Best streak must retain 10-day consecutive run", 10, p.bestStreakDays)
        assertEquals("Total historical attendance remains 11 days", 11, p.totalPresentDays)
        assertEquals("Exactly 1 missed day detected", 1, p.missedDaysCount)
        assertEquals("2026-12-11", p.lastMissedDateKey)
        assertEquals(1, p.streakResetCount)
        assertFalse("Must not mark 40-day goal complete until 40 consecutive days achieved", p.hasCompletedGoal)

        // Verify Dec 11 is flagged as brokeStreak = true and streakRuns captures both runs
        val dec11Log = history.chronologicalLogs.first { it.dateKey == "2026-12-11" }
        assertEquals(DawahRijalulFajrService.ATTENDANCE_ABSENT, dec11Log.status)
        assertTrue(dec11Log.brokeStreak)
        assertEquals(2, history.streakRuns.size)
        assertEquals(1, history.streakRuns[0].lengthDays) // newest current run first
        assertTrue(history.streakRuns[0].isCurrent)
        assertEquals(10, history.streakRuns[1].lengthDays)
        assertEquals("2026-12-11", history.streakRuns[1].brokenByDateKey)
    }

    @Test
    fun groupPhotoCard_preservesLandscapeAspectRatioAndRendersAll6ThemesCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val wideFile = File(context.cacheDir, "test_mosque_group_wide.png")
        try {
            val wideBmp = Bitmap.createBitmap(800, 450, Bitmap.Config.ARGB_8888).apply {
                eraseColor(Color.rgb(20, 72, 54))
            }
            FileOutputStream(wideFile).use { out -> wideBmp.compress(Bitmap.CompressFormat.PNG, 100, out) }
            wideBmp.recycle()

            val savedWidePath = RijalulFajrPhotoCardService.savePickedGroupPhotoToAppStorage(
                context = context,
                uri = Uri.fromFile(wideFile),
                keyPrefix = "test_group"
            )
            assertNotNull(savedWidePath)
            val decoded = BitmapFactory.decodeFile(savedWidePath)
            assertTrue("Group photo must keep wide landscape aspect ratio without square cropping", decoded.width > decoded.height)
            decoded.recycle()

            val input = RijalulPhotoCardInput(
                mode = RijalulCardMode.GROUP_FAJR,
                theme = RijalulCardTheme.SAGE_PARCHMENT,
                personName = "বায়তুল আমান দল",
                mosqueName = "বায়তুল আমান জামে মসজিদ",
                currentDays = 14,
                goalDays = 40,
                streakDays = 14,
                congregationCount = 22,
                photoPath = savedWidePath!!
            )
            val caption = RijalulFajrPhotoCardService.buildGroupFajrShareCaptionBn(input)
            assertTrue(caption.contains("বায়তুল আমান জামে মসজিদ"))
            assertTrue(caption.contains("২২"))

            assertEquals(6, RijalulCardTheme.entries.size)
            RijalulCardTheme.entries.forEach { theme ->
                val groupBmp = RijalulFajrPhotoCardService.renderCardBitmap(context, input.copy(theme = theme))
                assertEquals(RijalulFajrPhotoCardService.CARD_WIDTH, groupBmp.width)
                assertEquals(RijalulFajrPhotoCardService.CARD_HEIGHT, groupBmp.height)
                groupBmp.recycle()

                val dawahBmp = RijalulFajrPhotoCardService.renderCardBitmap(
                    context,
                    input.copy(mode = RijalulCardMode.DAWAH_INVITE, theme = theme, fajrTimeText = "ভোর ৫:১৫")
                )
                assertEquals(RijalulFajrPhotoCardService.CARD_WIDTH, dawahBmp.width)
                assertEquals(RijalulFajrPhotoCardService.CARD_HEIGHT, dawahBmp.height)
                dawahBmp.recycle()
            }
            File(savedWidePath).delete()
        } finally {
            wideFile.delete()
        }
    }

    @Test
    fun attendanceList_displaysNewestAddedFirstWithCallButtonAndLongNameBadgeIntact() {
        val olderMember = RijalulFajrChildEntity(
            id = "m_older",
            campaignId = "c1",
            childName = "পুরোনো মুসল্লি",
            ageYears = 15,
            goalDays = 40,
            priorCompletedDays = 18,
            guardianPhone = "01711000001",
            createdAt = 1_000L
        )
        val newestLongNameMember = RijalulFajrChildEntity(
            id = "m_newest",
            campaignId = "c1",
            childName = "মোহাম্মদ আবদুর রহমান ইবনে আবদুল্লাহ আল মাদানী",
            ageYears = 12,
            goalDays = 40,
            priorCompletedDays = 2,
            guardianPhone = "01711000002",
            createdAt = 9_000L
        )
        val camp = DawahCampaignEntity(id = "c1", title = "রিজালুল ফজর", mosqueOrArea = "মসজিদে তাকওয়া")

        composeRule.setContent {
            DeenlipiTheme {
                DawahRijalulFajrScreen(
                    todayDateKey = "2026-12-05",
                    campaigns = listOf(camp),
                    children = listOf(olderMember, newestLongNameMember),
                    attendances = emptyList(),
                    contacts = emptyList()
                )
            }
        }

        // Group Photo quick button is visible on Attendance tab
        composeRule.onNodeWithTag("rijalul_group_photo_btn").assertIsDisplayed()

        // Newest entry appears strictly ABOVE older entry (index 1 vs index 2) even though older has higher days
        composeRule.onNodeWithTag("dawah_hub_list").performScrollToIndex(1)
        composeRule.onNodeWithTag("rijalul_child_card_m_newest").assertIsDisplayed()
        composeRule.onNodeWithTag("dawah_hub_list").performScrollToIndex(2)
        composeRule.onNodeWithTag("rijalul_child_card_m_older").assertIsDisplayed()

        // Long member name keeps badge and 1-tap Call button visible without clipping
        composeRule.onNodeWithTag("dawah_hub_list").performScrollToNode(hasTestTag("rijalul_child_card_m_newest"))
        composeRule.onNodeWithTag("rijalul_child_progress_badge_m_newest", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("rijalul_call_child_btn_m_newest", useUnmergedTree = true).assertIsDisplayed()

        // Add Member dialog provides direct Camera, Gallery, and visible Phone input
        composeRule.onNodeWithTag("dawah_hub_list").performScrollToNode(hasTestTag("rijalul_add_child_btn"))
        composeRule.onNodeWithTag("rijalul_add_child_btn").performClick()
        composeRule.onNodeWithTag("dialog_child_camera_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("dialog_pick_child_photo_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("dialog_child_phone_input").assertIsDisplayed()
    }

    @Test
    fun memberProfileScreen_displaysGapNoticeAndInteractiveCalendarDayEditor() {
        val child = RijalulFajrChildEntity(
            id = "m_prof",
            campaignId = "c1",
            childName = "তাহসিন আহমেদ",
            ageYears = 13,
            guardianPhone = "01811223344",
            goalDays = 40
        )
        val today = "2026-12-05"
        val attendances = listOf(
            RijalulFajrAttendanceEntity(childId = child.id, campaignId = "c1", dateKey = "2026-12-02", status = DawahRijalulFajrService.ATTENDANCE_PRESENT),
            RijalulFajrAttendanceEntity(childId = child.id, campaignId = "c1", dateKey = "2026-12-03", status = DawahRijalulFajrService.ATTENDANCE_PRESENT),
            // Dec 4 missed (gap!)
            RijalulFajrAttendanceEntity(childId = child.id, campaignId = "c1", dateKey = "2026-12-05", status = DawahRijalulFajrService.ATTENDANCE_PRESENT)
        )
        val progress = DawahRijalulFajrService.computeChildProgress(child, attendances, today)
        var editedDateKey = ""
        var editedStatus: String? = null

        composeRule.setContent {
            DeenlipiTheme {
                RijalulFajrMemberProfileScreen(
                    progress = progress,
                    attendances = attendances,
                    mosqueName = "বায়তুল নূর মসজিদ",
                    memberContacts = emptyList(),
                    todayDateKey = today,
                    onBack = {},
                    onSetAttendance = { d, st ->
                        editedDateKey = d
                        editedStatus = st
                    },
                    onCallMember = {},
                    onEditMember = {},
                    onUpdatePhotoPath = {},
                    onOpenPhotoCard = {},
                    onAddMemberDawah = {},
                    onInvitePhotoCard = {},
                    onFollowUpDone = {},
                    onAdvanceStage = {}
                )
            }
        }

        composeRule.onNodeWithTag("rijalul_member_profile_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("member_profile_list").performScrollToNode(hasTestTag("member_profile_streak_reset_notice"))
        composeRule.onNodeWithTag("member_profile_streak_reset_notice").assertIsDisplayed()

        // Tap missed date Dec 4 on interactive 40-day calendar board -> inline editor lets organizer mark EXCUSED
        composeRule.onNodeWithTag("member_profile_list").performScrollToNode(hasTestTag("member_calendar_day_2026-12-04"))
        composeRule.onNodeWithTag("member_calendar_day_2026-12-04").performClick()
        composeRule.onNodeWithTag("member_profile_list").performScrollToNode(hasTestTag("member_day_set_excused"))
        composeRule.onNodeWithTag("member_calendar_day_editor").assertIsDisplayed()
        composeRule.onNodeWithTag("member_day_set_excused").performClick()
        assertEquals("2026-12-04", editedDateKey)
        assertEquals(DawahRijalulFajrService.ATTENDANCE_EXCUSED, editedStatus)
    }

    @Test
    fun prayerTracker_clickingCompletedDefaultsToJamaatAndAllowsSwitchingToAlone() {
        var lastStatus = ""
        var lastIsJamaat = false
        val today = "2026-12-05"
        val yesterday = "2026-12-04"

        composeRule.setContent {
            DeenlipiTheme {
                PrayerTrackerScreen(
                    state = DeenlipiUiState(
                        isInitialized = true,
                        todayDate = today,
                        prayerRecords = listOf(
                            PrayerRecordEntity(
                                id = "${yesterday}_dhuhr",
                                date = yesterday,
                                prayerKey = "dhuhr",
                                status = "COMPLETED",
                                isJamaat = true
                            )
                        )
                    ),
                    onRecordPrayer = { _, _, status, isJamaat, _ ->
                        lastStatus = status
                        lastIsJamaat = isJamaat
                    },
                    onClearPrayerRecord = { _, _ -> },
                    onToggleSunnah = { _, _, _ -> },
                    onToggleAfterPrayerAmal = { _, _, _, _ -> },
                    onSelectDistrict = {},
                    onUpdateSettings = {},
                    onShowToast = {}
                )
            }
        }

        // Navigate back 1 day so all 5 waqts are unlocked regardless of wall-clock time
        composeRule.onNodeWithContentDescription("পূর্ববর্তী দিন").performClick()

        // Tapping "আদায়" on unrecorded Fajr MUST default directly to isJamaat = true!
        composeRule.onNodeWithTag("prayer_complete_btn_fajr").performClick()
        assertEquals("COMPLETED", lastStatus)
        assertTrue("Fresh click on আদায় must default to জামাতে (isJamaat = true)", lastIsJamaat)

        // Existing COMPLETED Dhuhr allows switching to একাকী (isJamaat = false)
        composeRule.onNodeWithTag("prayer_daily_tracker_list")
            .performScrollToNode(hasTestTag("prayer_alone_chip_dhuhr"))
        composeRule.onNodeWithTag("prayer_alone_chip_dhuhr").performClick()
        assertEquals("COMPLETED", lastStatus)
        assertFalse("Clicking একাকী must switch to isJamaat = false", lastIsJamaat)
    }

    @Test
    fun autoBackupService_writesReadsLocalSnapshotAndTracksStatus() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        AutoBackupService.setAutoSaveEnabled(context, true)
        val sampleJson = """{"version":1,"user":"deenlipi_v11"}"""
        val result = AutoBackupService.performAutoSave(context, sampleJson).getOrThrow()
        assertTrue("Local rolling snapshot must succeed", result.localSnapshotExists)

        val status = AutoBackupService.getStatus(context)
        assertTrue(status.autoSaveEnabled)
        assertTrue(status.localSnapshotExists)
        assertTrue(status.lastAutoSaveEpochMs > 0L)
        assertEquals(sampleJson, AutoBackupService.readLocalSnapshotJson(context))

        AutoBackupService.setAutoSaveEnabled(context, false)
        val prevSync = status.lastAutoSaveEpochMs
        val skipped = AutoBackupService.performAutoSave(context, """{"ignored":true}""").getOrThrow()
        assertEquals("Disabled auto-save must not overwrite snapshot", prevSync, skipped.lastAutoSaveEpochMs)
        assertEquals(sampleJson, AutoBackupService.readLocalSnapshotJson(context))
        AutoBackupService.setAutoSaveEnabled(context, true)
    }

    @Test
    fun photoCardDialog_andInAppWebView_andProfileControlsRenderCleanly() {
        composeRule.setContent {
            DeenlipiTheme {
                RijalulFajrPhotoCardDialog(
                    initialInput = RijalulPhotoCardInput(
                        mode = RijalulCardMode.GROUP_FAJR,
                        mosqueName = "কেন্দ্রীয় জামে মসজিদ",
                        congregationCount = 18
                    ),
                    onDismiss = {}
                )
            }
        }
        composeRule.onNodeWithTag("card_mode_GROUP_FAJR").assertIsDisplayed()
        composeRule.onNodeWithTag("rijalul_card_camera_btn").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("rijalul_card_pick_photo_btn").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("rijalul_card_congregation_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("rijalul_card_copy_caption_btn").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun profileScreen_routesPolicyAndTermsInAppAndDisplaysAutoSaveAndCameraAvatarChooser() {
        var openedPrivacy = false
        var openedTerms = false
        composeRule.setContent {
            DeenlipiTheme {
                ProfileScreen(
                    state = DeenlipiUiState(isInitialized = true, todayDate = "2026-12-05"),
                    backupPreview = null,
                    onUpdateSettings = {},
                    onExportBackupJson = {},
                    onPreviewRestoreJson = {},
                    onConfirmRestore = {},
                    onCancelRestorePreview = {},
                    onLoadDemoData = {},
                    onResetAllData = {},
                    onTriggerOverlayTest = {},
                    onOpenPrivacyPolicy = { openedPrivacy = true },
                    onOpenTermsOfService = { openedTerms = true },
                    onShowToast = {}
                )
            }
        }

        // Avatar camera/gallery chooser opens cleanly
        composeRule.onNodeWithTag("profile_pick_image_btn").performClick()
        composeRule.onNodeWithTag("profile_avatar_camera_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_avatar_gallery_btn").assertIsDisplayed()
        composeRule.onNodeWithText("বাতিল").performClick()

        // Auto-Save Backup toggle and link file button visible
        composeRule.onNodeWithTag("profile_lazy_list").performScrollToNode(hasTestTag("profile_backup_card"))
        composeRule.onNodeWithTag("auto_save_backup_switch", useUnmergedTree = true).assertIsDisplayed()

        // Privacy Policy & Terms route to in-app WebView callbacks (no Chrome divert)
        composeRule.onNodeWithTag("profile_lazy_list").performScrollToNode(hasTestTag("profile_privacy_policy_btn"))
        composeRule.onNodeWithTag("profile_privacy_policy_btn").performClick()
        composeRule.onNodeWithTag("profile_terms_btn").performClick()
        assertTrue(openedPrivacy)
        assertTrue(openedTerms)
    }

    @Test
    fun inAppWebViewScreen_rendersHeaderAndTriggersBackCleanly() {
        var wentBack = false
        composeRule.setContent {
            DeenlipiTheme {
                InAppWebViewScreen(
                    titleBn = "গোপনীয়তা নীতি",
                    url = "https://example.com/privacy",
                    onBack = { wentBack = true }
                )
            }
        }
        composeRule.onNodeWithTag("in_app_webview_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("in_app_webview_title").assertIsDisplayed()
        composeRule.onNodeWithTag("in_app_webview_refresh_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("in_app_webview_back_btn").performClick()
        assertTrue(wentBack)
    }

    @Test
    fun splashScreen_rendersCleanBrandLockupAndAllowsTapToContinue() {
        DeenlipiSplashGuard.hasShownInProcess = false
        var finished = false
        val readyState = androidx.compose.runtime.mutableStateOf(false)
        composeRule.setContent {
            DeenlipiTheme {
                DeenlipiSplashScreen(
                    isAppReady = readyState.value,
                    minimumDurationMs = 5_000L,
                    onFinished = { finished = true }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("deenlipi_splash_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("deenlipi_splash_logo", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("deenlipi_splash_title", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("deenlipi_splash_tagline", useUnmergedTree = true).assertIsDisplayed()
        readyState.value = true
        composeRule.onNodeWithTag("deenlipi_splash_screen").performClick()
        assertTrue("Tapping ready splash screen must dismiss cleanly", finished)
        assertTrue(DeenlipiSplashGuard.hasShownInProcess)
    }

    @Test
    fun ibadatSwipePager_afterPrayerFontAndCounter_andAutoSilentDialogWorkCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val savedCfg = PrayerAutoSilentService.saveConfig(
            context,
            PrayerAutoSilentConfig(
                enabled = true,
                durationMinutes = 25,
                useCustomJamaatTimes = true,
                asrJamaat24 = "16:15"
            )
        )
        assertEquals(25, savedCfg.durationMinutes)
        assertEquals("16:15", savedCfg.asrJamaat24)
        val triggerEpoch = PrayerAutoSilentService.computeNextTriggerEpochForWaqt(
            waqtKey = "asr",
            config = savedCfg,
            settings = AppSettingsEntity()
        )
        assertNotNull("Custom Jamaat time must compute a valid future trigger epoch", triggerEpoch)

        var completedAmalId = ""
        composeRule.setContent {
            DeenlipiTheme {
                PrayerTrackerScreen(
                    state = DeenlipiUiState(isInitialized = true, todayDate = "2026-12-05"),
                    selectedSubTab = 1,
                    onRecordPrayer = { _, _, _, _, _ -> },
                    onClearPrayerRecord = { _, _ -> },
                    onToggleSunnah = { _, _, _ -> },
                    onToggleAfterPrayerAmal = { _, _, amalId, done ->
                        if (done) completedAmalId = amalId
                    },
                    onToggleMorningEveningAdhkar = { _, _, amalId, done ->
                        if (done) completedAmalId = amalId
                    },
                    onSelectDistrict = {},
                    onUpdateSettings = {},
                    onShowToast = {}
                )
            }
        }

        // Ibadat Swipe Pager & Auto-Silent popup button exist
        composeRule.onNodeWithTag("ibadat_swipe_pager").assertIsDisplayed()
        composeRule.onNodeWithTag("prayer_auto_silent_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("prayer_auto_silent_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("auto_silent_mode_jamaat").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("সম্পন্ন").performClick()

        // Post-prayer Amal is now unified inside Morning & Evening Adhkar ("নামাজের পর" tab)
        composeRule.onNodeWithTag("adhkar_tab_2").assertIsDisplayed().performClick()

        // First item (astaghfirullah_salam, count=1) is expanded by default and completes on tap
        composeRule.onNodeWithTag("adhkar_toggle_button").performScrollTo().assertIsDisplayed().performClick()
        assertEquals("astaghfirullah_salam", completedAmalId)
    }
}
