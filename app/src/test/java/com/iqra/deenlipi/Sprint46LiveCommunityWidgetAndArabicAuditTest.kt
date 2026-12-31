package com.iqra.deenlipi

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.DawahCampaignEntity
import com.iqra.deenlipi.data.RijalulFajrAttendanceEntity
import com.iqra.deenlipi.data.RijalulFajrChildEntity
import com.iqra.deenlipi.data.catalog.ProphetCatalog
import com.iqra.deenlipi.services.AfterPrayerAmalService
import com.iqra.deenlipi.services.DawahRijalulFajrService
import com.iqra.deenlipi.services.IslamicAcademyService
import com.iqra.deenlipi.services.MasnunDuaService
import com.iqra.deenlipi.services.MosqueCloudRepository
import com.iqra.deenlipi.services.QrCodeUtility
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.RijalulDailyDawahLogService
import com.iqra.deenlipi.ui.screens.DawahRijalulFajrScreen
import com.iqra.deenlipi.ui.screens.HomeWidgetSetupPage
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import com.iqra.deenlipi.widget.DeenlipiHomeWidgetProvider
import com.iqra.deenlipi.widget.DeenlipiWidgetStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint46LiveCommunityWidgetAndArabicAuditTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val forbiddenArabicRegex = Regex("[\u0671\u06E2\u06E5]|\u064E\u0670")

    @Test
    fun sacredArabicAudit_surahIkhlasThreeQulAndAllCatalogsHaveZeroCorruptedIndoPakMarks() {
        // 1. Exact IndoPak / Muslim Bangla Surah Al-Ikhlas verification in AfterPrayerAmalService
        val muawwidhat = AfterPrayerAmalService.verifiedAmalList.first { it.id == "muawwidhat" }
        assertTrue(muawwidhat.arabicText.contains("قُلْ هُوَ اللّٰهُ اَحَدٌ ﴿١﴾"))
        assertTrue(muawwidhat.arabicText.contains("اَللّٰهُ الصَّمَدُ ﴿٢﴾"))
        assertTrue(muawwidhat.arabicText.contains("لَمْ يَلِدْ ۙ وَلَمْ يُوْلَدْ ﴿٣﴾"))
        assertTrue(muawwidhat.arabicText.contains("وَلَمْ يَكُنْ لَّهٗ كُفُوًا اَحَدٌ ﴿٤﴾"))

        val ikhlasCard = AfterPrayerAmalService.threeQulList.first { it.surahNumber == 112 }
        assertTrue(ikhlasCard.fullArabicText.contains("وَلَمْ يَكُنْ لَّهٗ كُفُوًا اَحَدٌ ﴿٤﴾"))
        assertFalse("Must not contain bare U+06DD separator without verse numbers", ikhlasCard.fullArabicText.contains("\u06DD"))

        // 2. Zero broken Uthmani / unmapped IndoPak marks across ALL religious catalogs
        AfterPrayerAmalService.verifiedAmalList.forEach { item ->
            assertFalse("AfterPrayerAmal ${item.id} has forbidden mark", forbiddenArabicRegex.containsMatchIn(item.arabicText))
        }
        AfterPrayerAmalService.threeQulList.forEach { item ->
            assertFalse("ThreeQul ${item.surahNumber} has forbidden mark", forbiddenArabicRegex.containsMatchIn(item.fullArabicText))
        }
        MasnunDuaService.verifiedDuas.forEach { item ->
            assertFalse("MasnunDua ${item.id} has forbidden mark", forbiddenArabicRegex.containsMatchIn(item.arabicText))
            assertFalse("MasnunDua ${item.id} must not use bare U+06DD", item.arabicText.contains("\u06DD"))
        }
        ProphetCatalog.prophets.forEach { p ->
            assertFalse("Prophet ${p.id} has forbidden mark", forbiddenArabicRegex.containsMatchIn(p.quranRefText))
        }
        IslamicAcademyService.getAllLessons().forEach { lesson ->
            lesson.slides.forEach { slide ->
                val ar = slide.arabicText.orEmpty()
                assertFalse("Academy lesson ${lesson.id} slide has forbidden mark", forbiddenArabicRegex.containsMatchIn(ar))
            }
        }

        // 3. QuranService formatter deduplicates repeated waqf marks & normalizes IndoPak glyphs
        val formattedIkhlas3 = QuranService.formatAyahArabicForDisplay(112, 3, "لَمْ يَلِدْۙ ۙ وَلَمْ يُوْلَدْۙ")
        assertFalse("Duplicate waqf marks must be collapsed", formattedIkhlas3.contains("ۙ ۙ"))
        val normalizedIkhlas4 = QuranService.formatArabicForHafeziDisplay("وَلَمْ يَكُن لَّهُۥ كُفُوًا أَحَدٌۢ")
        assertFalse(forbiddenArabicRegex.containsMatchIn(normalizedIkhlas4))
    }

    @Test
    fun qrCodeUtility_generatesScannableMosqueQrAndDecodesBackExactCode() {
        val payload = QrCodeUtility.buildMosqueQrPayload("bkm-402")
        assertEquals("DEENLIPI:MOSQUE:BKM402", payload)
        assertEquals("BKM402", QrCodeUtility.extractMosqueCodeFromPayload(payload))
        assertEquals("RF40", QrCodeUtility.extractMosqueCodeFromPayload("deenlipi://mosque/RF40"))

        val bmp = QrCodeUtility.generateQrBitmap(payload, sizePx = 280)
        assertNotNull("ZXing QR bitmap should be generated", bmp)
        assertEquals(280, bmp!!.width)
        assertEquals(280, bmp.height)

        val decodedRaw = QrCodeUtility.decodeQrFromBitmap(bmp)
        assertEquals(payload, decodedRaw)
        assertEquals("BKM402", QrCodeUtility.extractMosqueCodeFromPayload(decodedRaw.orEmpty()))
        bmp.recycle()
    }

    @Test
    fun homeWidgetStyles_persistsAllFourStylesAndUpdatesFromSetupPage() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DeenlipiWidgetStyle.entries.forEach { style ->
            DeenlipiHomeWidgetProvider.saveWidgetStyle(context, style)
            assertEquals(style, DeenlipiHomeWidgetProvider.getSavedWidgetStyle(context))
        }
        DeenlipiHomeWidgetProvider.saveWidgetStyle(context, DeenlipiWidgetStyle.EMERALD_ROYAL)

        composeRule.setContent {
            DeenlipiTheme {
                HomeWidgetSetupPage(
                    settings = AppSettingsEntity(),
                    onDismiss = {},
                    onShowToast = {}
                )
            }
        }

        composeRule.onNodeWithTag("widget_style_MIDNIGHT_DARK").assertIsDisplayed().performClick()
        assertEquals(DeenlipiWidgetStyle.MIDNIGHT_DARK, DeenlipiHomeWidgetProvider.getSavedWidgetStyle(context))

        composeRule.onNodeWithTag("widget_style_IVORY_MINIMAL").assertIsDisplayed().performClick()
        assertEquals(DeenlipiWidgetStyle.IVORY_MINIMAL, DeenlipiHomeWidgetProvider.getSavedWidgetStyle(context))
    }

    @Test
    fun memberDawahHistory_savesTodayTargetInvitedBroughtAndNextDayTargetAcrossDates() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        RijalulDailyDawahLogService.clearForTest(context)

        RijalulDailyDawahLogService.saveMemberDailyDawahDetail(
            context = context,
            campaignId = "camp_live_1",
            dateKey = "2026-06-09",
            memberId = "m1",
            memberName = "তানভীর",
            todayTarget = 3,
            invitedCount = 3,
            attendedCount = 2,
            nextDayTarget = 4
        )
        RijalulDailyDawahLogService.saveMemberDailyDawahDetail(
            context = context,
            campaignId = "camp_live_1",
            dateKey = "2026-06-10",
            memberId = "m1",
            memberName = "তানভীর",
            todayTarget = 4,
            invitedCount = 5,
            attendedCount = 3,
            nextDayTarget = 6
        )

        val history = RijalulDailyDawahLogService.getMemberDawahHistory(context, "camp_live_1", "m1")
        assertEquals(2, history.size)
        assertEquals("2026-06-10", history[0].dateKey)
        assertEquals(4, history[0].todayTarget)
        assertEquals(5, history[0].invitedCount)
        assertEquals(3, history[0].attendedCount)
        assertEquals(6, history[0].nextDayTarget)
        assertEquals("2026-06-09", history[1].dateKey)
        assertEquals(2, history[1].attendedCount)

        val imam = com.iqra.deenlipi.services.CloudMosqueMember(
            uid = "u_imam",
            displayName = "মাওলানা আবুল কালাম",
            titleBn = "খতিব ও ইমাম",
            role = com.iqra.deenlipi.services.CloudMosqueMember.ROLE_IMAM
        )
        assertEquals("খতিব ও ইমাম", imam.effectiveTitleBn())
        val fallbackMusalli = com.iqra.deenlipi.services.CloudMosqueMember(
            uid = "u_musalli",
            displayName = "তানভীর",
            role = com.iqra.deenlipi.services.CloudMosqueMember.ROLE_MUSALLI
        )
        assertEquals("মুসল্লি", fallbackMusalli.effectiveTitleBn())
    }

    @Test
    fun dawahScreen_markAllRequiresConfirmationSupportsUndoAndTracksInlineMemberDawahAndLiveCommunity() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        RijalulDailyDawahLogService.clearForTest(context)
        MosqueCloudRepository.clearConnection(context)

        val campaign = DawahCampaignEntity(
            id = "camp_s46",
            title = "রিজালুল ফজর ৪০ দিন",
            mosqueOrArea = "বাখুন্ডা বাজার জামে মসজিদ",
            targetDays = 40,
            dailyDawahTarget = 5,
            isActive = true
        )
        val child1 = RijalulFajrChildEntity(
            id = "c1",
            campaignId = "camp_s46",
            childName = "আব্দুল্লাহ",
            guardianPhone = "01711000001",
            dawahTargetCount = 3,
            createdAt = 100L
        )
        val child2 = RijalulFajrChildEntity(
            id = "c2",
            campaignId = "camp_s46",
            childName = "হুযাইফা",
            guardianPhone = "",
            dawahTargetCount = 2,
            createdAt = 200L
        )
        val initialAttendances = listOf(
            RijalulFajrAttendanceEntity(
                id = "a1",
                childId = "c1",
                campaignId = "camp_s46",
                dateKey = "2026-06-10",
                status = DawahRijalulFajrService.ATTENDANCE_PRESENT
            )
        )

        var markAllCalled = 0
        val restoredStatuses = mutableMapOf<String, String?>()

        composeRule.setContent {
            DeenlipiTheme {
                DawahRijalulFajrScreen(
                    campaigns = listOf(campaign),
                    children = listOf(child1, child2),
                    attendances = initialAttendances,
                    contacts = emptyList(),
                    checklists = emptyList(),
                    todayDateKey = "2026-06-10",
                    onMarkAllPresentToday = { _, _ -> markAllCalled++ },
                    onSetAttendance = { childId, _, _, status -> restoredStatuses[childId] = status }
                )
            }
        }

        // 1. Tapping "সবাই হাজির" opens confirmation dialog without firing immediately
        composeRule.onNodeWithTag("rijalul_mark_all_present_btn").performClick()
        composeRule.onNodeWithTag("rijalul_mark_all_confirm_dialog").assertIsDisplayed()
        assertEquals(0, markAllCalled)

        // Cancel keeps attendance untouched
        composeRule.onNodeWithTag("rijalul_mark_all_cancel_btn").performClick()
        assertEquals(0, markAllCalled)

        // Confirm fires callback and shows 1-tap Undo banner
        composeRule.onNodeWithTag("rijalul_mark_all_present_btn").performClick()
        composeRule.onNodeWithTag("rijalul_mark_all_confirm_btn").performClick()
        assertEquals(1, markAllCalled)
        composeRule.onNodeWithTag("rijalul_undo_mark_all_btn").assertIsDisplayed().performClick()
        assertEquals(DawahRijalulFajrService.ATTENDANCE_PRESENT, restoredStatuses["c1"])
        assertEquals(null, restoredStatuses["c2"])

        // 2. Inline per-member Dawah target/invited/brought/next-target dialog directly inside Attendance
        composeRule.onNodeWithTag("dawah_hub_list").performScrollToNode(hasTestTag("rijalul_child_card_c1"))
        composeRule.onNodeWithTag("rijalul_member_dawah_btn_c1").performClick()
        composeRule.onNodeWithTag("rijalul_member_dawah_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("member_dawah_invited_input").performTextClearance()
        composeRule.onNodeWithTag("member_dawah_invited_input").performTextInput("4")
        composeRule.onNodeWithTag("member_dawah_brought_input").performTextClearance()
        composeRule.onNodeWithTag("member_dawah_brought_input").performTextInput("2")
        composeRule.onNodeWithTag("member_dawah_next_target_input").performTextClearance()
        composeRule.onNodeWithTag("member_dawah_next_target_input").performTextInput("5")
        composeRule.onNodeWithTag("member_dawah_save_btn").performClick()

        val savedHistory = RijalulDailyDawahLogService.getMemberDawahHistory(context, "camp_s46", "c1")
        assertEquals(1, savedHistory.size)
        assertEquals(4, savedHistory.first().invitedCount)
        assertEquals(2, savedHistory.first().attendedCount)
        assertEquals(5, savedHistory.first().nextDayTarget)

        // 3. Callable filter shows only members with phone numbers
        composeRule.onNodeWithTag("dawah_hub_list").performScrollToNode(hasTestTag("rijalul_filter_CALLABLE"))
        composeRule.onNodeWithTag("rijalul_filter_CALLABLE").performClick()
        assertTrue(composeRule.onAllNodesWithTag("rijalul_child_card_c1").fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithTag("rijalul_child_card_c2").fetchSemanticsNodes().isEmpty())

        // 4. Open Live Mosque Community login portal with QR scan, personal title, Imam title & opt-in calling toggle
        composeRule.onNodeWithTag("dawah_hub_list").performScrollToNode(hasTestTag("rijalul_open_live_community_btn"))
        composeRule.onNodeWithTag("rijalul_open_live_community_btn").performClick()
        composeRule.onNodeWithTag("mosque_community_live_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_qr_scan_camera_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_qr_scan_gallery_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_join_title_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_join_share_phone_switch").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_connect_tab_create").performScrollTo().performClick()
        composeRule.onNodeWithTag("mosque_create_imam_name_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_create_imam_title_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_create_submit_btn").performScrollTo().assertIsDisplayed()
    }
}
