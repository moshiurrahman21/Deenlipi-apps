package com.iqra.deenlipi

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.DawahCampaignEntity
import com.iqra.deenlipi.data.RijalulFajrAttendanceEntity
import com.iqra.deenlipi.data.RijalulFajrChildEntity
import com.iqra.deenlipi.services.Ayah
import com.iqra.deenlipi.services.DawahRijalulFajrService
import com.iqra.deenlipi.services.HafeziPageTurnSound
import com.iqra.deenlipi.services.MosqueCommunityProfile
import com.iqra.deenlipi.services.MosqueCommunityService
import com.iqra.deenlipi.services.RijalulCardMode
import com.iqra.deenlipi.services.RijalulCardTheme
import com.iqra.deenlipi.services.RijalulDailyDawahLogService
import com.iqra.deenlipi.services.RijalulFajrPhotoCardService
import com.iqra.deenlipi.services.RijalulPhotoCardInput
import com.iqra.deenlipi.services.SurahDetail
import com.iqra.deenlipi.ui.dialogs.AyahActionBottomSheet
import com.iqra.deenlipi.ui.screens.DawahRijalulFajrScreen
import com.iqra.deenlipi.ui.screens.HomeWidgetSetupPage
import com.iqra.deenlipi.ui.screens.PrayerAutoSilentPage
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import com.iqra.deenlipi.widget.DeenlipiHomeWidgetProvider
import com.iqra.deenlipi.widget.WidgetPinResult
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
class Sprint45V11UpgradesAndStudioTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun smartCardStudio_rendersNewMinimalistModesAcrossThemesAtHighRes() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val newModes = listOf(
            RijalulCardMode.ATTENDANCE_40_CARD,
            RijalulCardMode.FB_PROFILE_FRAME,
            RijalulCardMode.MOSQUE_WALL_POSTER
        )
        newModes.forEach { mode ->
            listOf(RijalulCardTheme.EMERALD_NOOR, RijalulCardTheme.IVORY_MINIMAL).forEach { theme ->
                val bmp = RijalulFajrPhotoCardService.renderCardBitmap(
                    context = context,
                    input = RijalulPhotoCardInput(
                        mode = mode,
                        theme = theme,
                        personName = "মো: আব্দুল্লাহ",
                        mosqueName = "বাখুন্ডা বাজার জামে মসজিদ",
                        currentDays = 24,
                        goalDays = 40,
                        streakDays = 14,
                        fajrTimeText = "ভোর ৫:১৫",
                        serialNumber = 1,
                        mosqueCode = "BKM-40"
                    )
                )
                assertEquals(RijalulFajrPhotoCardService.CARD_WIDTH, bmp.width)
                assertEquals(RijalulFajrPhotoCardService.CARD_HEIGHT, bmp.height)
                bmp.recycle()
            }
        }
    }

    @Test
    fun dailyDawahLogService_persistsDailyCountersMemberTalliesAndHistory() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val campId = "camp_quick_test"
        RijalulDailyDawahLogService.saveDailySummary(
            context = context,
            campaignId = campId,
            dateKey = "2026-12-06",
            targetCount = 10,
            totalInvitedCount = 8,
            totalAttendedCount = 5
        )
        val afterMember = RijalulDailyDawahLogService.recordMemberQuickDawah(
            context = context,
            campaignId = campId,
            dateKey = "2026-12-06",
            memberId = "m1",
            memberName = "হাফেজ মাহমুদ",
            addInvited = 2,
            addAttended = 1
        )
        assertEquals(10, afterMember.targetCount)
        assertEquals(10, afterMember.totalInvitedCount)
        assertEquals(6, afterMember.totalAttendedCount)
        assertEquals(2, RijalulDailyDawahLogService.getMemberTotalQuickInvited(context, campId, "m1"))

        val history = RijalulDailyDawahLogService.getHistory(context, campId, limit = 10)
        assertTrue(history.any { it.dateKey == "2026-12-06" && it.totalInvitedCount == 10 })
    }

    @Test
    fun mosqueCommunityService_persistsProfileNoticesAndComputesConsistency() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val saved = MosqueCommunityService.saveProfile(
            context = context,
            profile = MosqueCommunityProfile(
                mosqueName = "বাখুন্ডা বাজার জামে মসজিদ",
                district = "ফরিদপুর সদর",
                joinCode = "BKM-40",
                fajrJamaatTime = "৫:১৫"
            )
        )
        assertEquals("বাখুন্ডা বাজার জামে মসজিদ", saved.mosqueName)
        assertEquals("BKM-40", saved.joinCode)

        val notices = MosqueCommunityService.addNotice(context, "আগামীকাল ফজর ৫:১৫ মিনিটে", dateLabel = "2026-12-06")
        assertTrue(notices.any { it.message.contains("৫:১৫") })

        val pct = MosqueCommunityService.computeMosqueConsistencyPct(presentToday = 8, totalMembers = 10, avgStreakDays = 20.0)
        assertTrue("Consistency must be positive percentage", pct in 60..90)

        val waMsg = MosqueCommunityService.buildWhatsAppNoticeMessage(saved, "জামাতে আসুন")
        assertTrue(waMsg.contains("বাখুন্ডা বাজার জামে মসজিদ"))
        assertTrue(waMsg.contains("BKM-40"))
    }

    @Test
    fun hafeziPageTurnSound_persistsToggleAndWidgetHelperReturnsSafeCount() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        HafeziPageTurnSound.setSoundEnabled(context, false)
        assertFalse(HafeziPageTurnSound.isSoundEnabled(context))
        HafeziPageTurnSound.setSoundEnabled(context, true)
        assertTrue(HafeziPageTurnSound.isSoundEnabled(context))
        assertTrue(DeenlipiHomeWidgetProvider.getActiveWidgetCount(context) >= 0)
    }

    @Test
    fun composeUi_ayahActionSheetTriggersPlayAudioBeforeDismiss() {
        val events = mutableListOf<String>()
        val sampleSurah = SurahDetail(
            number = 1,
            nameAr = "الفاتحة",
            nameBn = "আল-ফাতিহা",
            nameEn = "Al-Fatihah",
            transliterationBn = "আল-ফাতিহা",
            meaningBn = "সূচনা",
            totalAyahs = 7,
            revelationType = "Meccan",
            revelationTypeBn = "মাক্কী",
            startPage = 1,
            ayahs = emptyList()
        )
        val sampleAyah = Ayah(
            number = 1,
            numberInSurah = 1,
            textAr = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            textBn = "পরম করুণাময় অসীম দয়ালু আল্লাহর নামে।",
            juz = 1,
            page = 1,
            sajda = false
        )
        composeRule.setContent {
            DeenlipiTheme {
                AyahActionBottomSheet(
                    surah = sampleSurah,
                    ayah = sampleAyah,
                    secondaryTranslationTitleBn = null,
                    secondaryTranslationText = null,
                    isBookmarked = false,
                    hasPrevAyah = false,
                    hasNextAyah = true,
                    canOpenMushafPdf = false,
                    onSelectPrevAyah = {},
                    onSelectNextAyah = {},
                    onPlayAudio = { events.add("PLAY") },
                    onToggleBookmark = { events.add("BOOKMARK") },
                    onOpenTafsir = { events.add("TAFSIR") },
                    onShareAsImage = {},
                    onOpenMushafPdf = {},
                    onOpenTranslationChooser = {},
                    onActionFeedback = {},
                    onDismiss = { events.add("DISMISS") }
                )
            }
        }

        composeRule.onNodeWithTag("ayah_sheet_play_btn").assertIsDisplayed().performClick()
        assertEquals(listOf("PLAY", "DISMISS"), events)
    }

    @Test
    fun composeUi_rijalulFajrSerialOrderFiltersExactGroupCountAndCommunityHub() {
        val camp = DawahCampaignEntity(id = "c1", title = "রিজালুল ফজর", mosqueOrArea = "বাখুন্ডা বাজার জামে মসজিদ")
        val m1 = RijalulFajrChildEntity(id = "m1", campaignId = "c1", childName = "আবদুল্লাহ", createdAt = 1000L, priorCompletedDays = 2)
        val m2 = RijalulFajrChildEntity(id = "m2", campaignId = "c1", childName = "মাহমুদ", createdAt = 2000L, priorCompletedDays = 30)
        val m3 = RijalulFajrChildEntity(id = "m3", campaignId = "c1", childName = "তাওহীদ", createdAt = 3000L, priorCompletedDays = 10)
        // Only m2 is present today -> exact present count must be 1 (NOT 3!)
        val att = listOf(
            RijalulFajrAttendanceEntity(
                id = "a1",
                childId = "m2",
                campaignId = "c1",
                dateKey = "2026-12-06",
                status = DawahRijalulFajrService.ATTENDANCE_PRESENT
            )
        )

        composeRule.setContent {
            DeenlipiTheme {
                DawahRijalulFajrScreen(
                    todayDateKey = "2026-12-06",
                    campaigns = listOf(camp),
                    children = listOf(m3, m1, m2), // Intentionally shuffled input
                    attendances = att,
                    contacts = emptyList()
                )
            }
        }

        // 1. Sequential 1-2-3 serial badges strictly match registration order (m1=#১, m2=#২, m3=#৩)
        composeRule.onNodeWithTag("dawah_hub_list").performScrollToNode(hasTestTag("rijalul_child_card_m1"))
        composeRule.onNodeWithTag("rijalul_child_rank_m1", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("rijalul_child_profile_m1").assertTextContains("#১", substring = true)
        composeRule.onNodeWithTag("dawah_hub_list").performScrollToNode(hasTestTag("rijalul_child_card_m2"))
        composeRule.onNodeWithTag("rijalul_child_rank_m2", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("rijalul_child_profile_m2").assertTextContains("#২", substring = true)

        // 2. Present filter shows ONLY m2 and hides m1
        composeRule.onNodeWithTag("dawah_hub_list").performScrollToNode(hasTestTag("rijalul_filter_PRESENT"))
        composeRule.onNodeWithTag("rijalul_filter_PRESENT").performClick()
        composeRule.onNodeWithTag("dawah_hub_list").performScrollToNode(hasTestTag("rijalul_child_card_m2"))
        assertTrue(composeRule.onAllNodesWithTag("rijalul_child_card_m2").fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithTag("rijalul_child_card_m1").fetchSemanticsNodes().isEmpty())

        // Reset filter to ALL
        composeRule.onNodeWithTag("rijalul_filter_ALL").performClick()

        // 3. Exact present count (1, not 3) passed to Group Photo Card dialog
        composeRule.onNodeWithTag("dawah_hub_list").performScrollToNode(hasTestTag("rijalul_group_photo_btn"))
        composeRule.onNodeWithTag("rijalul_group_photo_btn").performClick()
        composeRule.onNodeWithTag("rijalul_card_congregation_input").performScrollTo().assertTextContains("1")
        composeRule.onNodeWithTag("rijalul_photo_card_close_btn").performClick()

        // 4. Tab 1 shows Minimalist Dawah Summary Card (without bulky +/- calculator)
        composeRule.onNodeWithTag("dawah_tab_1").performClick()
        composeRule.onNodeWithTag("dawah_hub_list").performScrollToNode(hasTestTag("rijalul_minimal_dawah_summary"))
        composeRule.onNodeWithTag("rijalul_minimal_dawah_summary").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("rijalul_quick_dawah_card").fetchSemanticsNodes().isEmpty())

        // 5. Tab 2 shows Leaderboard & Mosque Community Hub
        composeRule.onNodeWithTag("dawah_tab_2").performClick()
        composeRule.onNodeWithTag("rijalul_leaderboard_card").assertIsDisplayed()
        composeRule.onNodeWithTag("dawah_hub_list").performScrollToNode(hasTestTag("rijalul_mosque_community_card"))
        composeRule.onNodeWithTag("mosque_notice_input").performTextInput("ফজরে সবাই আসবেন")
        composeRule.onNodeWithTag("mosque_notice_send_btn").performClick()
        composeRule.onNodeWithTag("dawah_hub_list").performScrollToNode(hasText("ফজরে সবাই আসবেন"))
        composeRule.onNodeWithText("ফজরে সবাই আসবেন").assertIsDisplayed()
    }

    @Test
    fun composeUi_homeWidgetSetupAndRedesignedAutoSilentPagesRenderCleanly() {
        var pinnedClicked = false
        composeRule.setContent {
            DeenlipiTheme {
                HomeWidgetSetupPage(
                    settings = AppSettingsEntity(),
                    onDismiss = {},
                    onPinWidgetOverride = {
                        pinnedClicked = true
                        WidgetPinResult.PIN_REQUESTED
                    }
                )
            }
        }
        composeRule.onNodeWithTag("widget_pin_now_btn").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(pinnedClicked)
    }

    @Test
    fun composeUi_prayerAutoSilentPageSupportsModesDurationsAndWaqtToggles() {
        var dismissed = false
        composeRule.setContent {
            DeenlipiTheme {
                PrayerAutoSilentPage(
                    settings = AppSettingsEntity(),
                    onDismiss = { dismissed = true }
                )
            }
        }
        composeRule.onNodeWithTag("prayer_auto_silent_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("auto_silent_mode_jamaat").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("auto_silent_waqt_fajr").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("auto_silent_start_fajr").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("auto_silent_end_fajr").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("auto_silent_done_btn").performClick()
        assertTrue(dismissed)
    }
}
