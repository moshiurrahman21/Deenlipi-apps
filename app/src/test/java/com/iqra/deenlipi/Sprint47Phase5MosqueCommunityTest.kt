package com.iqra.deenlipi

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertContentDescriptionEquals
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
import com.iqra.deenlipi.services.CloudMosque
import com.iqra.deenlipi.services.CloudMosqueCampaign
import com.iqra.deenlipi.services.CloudMosqueCheckin
import com.iqra.deenlipi.services.CloudMosqueMember
import com.iqra.deenlipi.services.MosqueCloudRepository
import com.iqra.deenlipi.services.MosqueCommunityService
import com.iqra.deenlipi.ui.components.CreateMosqueCampaignDialog
import com.iqra.deenlipi.ui.components.MosqueCampaignChallengeSection
import com.iqra.deenlipi.ui.screens.MosqueCommunityLiveScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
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
class Sprint47Phase5MosqueCommunityTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val today = "2026-12-13"

    private fun sampleMosque(): CloudMosque = CloudMosque(
        joinCode = "FAJR99",
        name = "বাইতুল আমান জামে মসজিদ",
        district = "ঢাকা",
        fajrJamaatTime = "০৫:১০",
        adminUid = "imam_1",
        adminMemberId = "imam_1",
        deputyUids = listOf("deputy_1"),
        memberCount = 3,
        todayDateKey = today,
        presentTodayCount = 1,
        consistencyPct = 33
    )

    private fun sampleMembers(): List<CloudMosqueMember> = listOf(
        CloudMosqueMember(
            uid = "imam_1",
            displayName = "মাওলানা হামিদুল হক",
            titleBn = "ইমাম",
            role = CloudMosqueMember.ROLE_IMAM,
            serialNumber = 1,
            streakDays = 10,
            totalPresentDays = 40,
            lastPresentDateKey = today,
            todayDateKey = today,
            todayStatus = CloudMosqueMember.STATUS_PRESENT
        ),
        CloudMosqueMember(
            uid = "musalli_1",
            displayName = "আবদুল করিম",
            titleBn = "মুসল্লি",
            role = CloudMosqueMember.ROLE_MUSALLI,
            serialNumber = 2,
            streakDays = 4,
            totalPresentDays = 12,
            lastPresentDateKey = "2026-12-12",
            todayDateKey = today,
            todayStatus = CloudMosqueMember.STATUS_PENDING
        ),
        CloudMosqueMember(
            uid = "musalli_2",
            displayName = "তারেক রহমান",
            titleBn = "মুসল্লি",
            role = CloudMosqueMember.ROLE_MUSALLI,
            serialNumber = 3,
            streakDays = 0,
            totalPresentDays = 3,
            lastPresentDateKey = "2026-12-10",
            todayDateKey = today,
            todayStatus = CloudMosqueMember.STATUS_ABSENT
        )
    )

    @Test
    fun managerSeesPendingBadgeFilterAndApproveButton_andCompactStatusDotReplacesSwitchBar() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        MosqueCloudRepository.setPortalOnlineMode(context, true)
        var dismissed = false

        val checkins = mapOf(
            "musalli_1" to CloudMosqueCheckin(
                id = "${today}_musalli_1",
                uid = "musalli_1",
                dateKey = today,
                status = CloudMosqueMember.STATUS_PENDING,
                submittedByUid = "musalli_1",
                confirmationStatus = CloudMosqueMember.STATUS_PENDING
            )
        )

        composeRule.setContent {
            DeenlipiTheme(darkTheme = false) {
                MosqueCommunityLiveScreen(
                    todayDateKey = today,
                    defaultMosqueName = "বাইতুল আমান জামে মসজিদ",
                    initialOverrideMosque = sampleMosque(),
                    initialOverrideMembers = sampleMembers(),
                    initialOverrideMyUid = "imam_1",
                    initialOverrideCheckins = checkins,
                    initialOverrideCampaigns = listOf(
                        CloudMosqueCampaign(
                            id = "camp_1",
                            title = "ফজর ৪০ দিন জামাত",
                            startDateKey = today,
                            endDateKey = "2027-01-21",
                            selectedPrayers = listOf("fajr", "isha"),
                            participantIds = listOf("imam_1", "musalli_1"),
                            targetDays = 40,
                            rewardSummary = "বিশেষ ক্রেস্ট"
                        )
                    ),
                    overrideOnlineState = true,
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeRule.waitForIdle()
        // Compact TopAppBar Green radio-dot icon replaces stacked OfflineOnlinePortalSwitchBar
        composeRule.onNodeWithTag("mosque_portal_status_dot")
            .assertIsDisplayed()
            .assertContentDescriptionEquals("অনলাইন")
        assertTrue(composeRule.onAllNodesWithTag("rijalul_offline_online_switch_bar").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("no_internet_portal_card").fetchSemanticsNodes().isEmpty())

        // Filter to PENDING members and verify badge + 1-tap staff approve button
        composeRule.onNodeWithTag("mosque_attendance_list")
            .performScrollToNode(hasTestTag("mosque_filter_PENDING"))
        composeRule.onNodeWithTag("mosque_filter_PENDING").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mosque_attendance_list")
            .performScrollToNode(hasTestTag("mosque_member_card_musalli_1"))
        composeRule.onNodeWithTag("mosque_member_pending_badge_musalli_1").assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_attendance_list")
            .performScrollToNode(hasTestTag("mosque_member_approve_btn_musalli_1"))
        composeRule.onNodeWithTag("mosque_member_approve_btn_musalli_1").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("mosque_member_card_imam_1").fetchSemanticsNodes().isEmpty())

        // Clicking Green dot toggles back to offline khata cleanly
        composeRule.onNodeWithTag("mosque_portal_status_dot").performClick()
        composeRule.waitForIdle()
        assertTrue(dismissed)
        assertFalse(MosqueCloudRepository.isPortalOnlineMode(context))
    }

    @Test
    fun ordinaryMusalliDoesNotSeeStaffApproveButton_andOfflineShowsCompactGreyDot() {
        composeRule.setContent {
            DeenlipiTheme(darkTheme = false) {
                MosqueCommunityLiveScreen(
                    todayDateKey = today,
                    defaultMosqueName = "বাইতুল আমান জামে মসজিদ",
                    initialOverrideMosque = sampleMosque(),
                    initialOverrideMembers = sampleMembers(),
                    initialOverrideMyUid = "musalli_1",
                    initialOverrideCheckins = emptyMap(),
                    overrideOnlineState = false,
                    onDismiss = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mosque_portal_status_dot")
            .assertIsDisplayed()
            .assertContentDescriptionEquals("অফলাইন")
        assertTrue(composeRule.onAllNodesWithTag("no_internet_portal_card").fetchSemanticsNodes().isEmpty())

        // Musalli must NOT see staff approve button for pending attendance
        assertTrue(composeRule.onAllNodesWithTag("mosque_member_approve_btn_musalli_1").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun mosqueCampaignChallengeSectionAndCreateDialog_createMultiPrayerCampaign() {
        var createdTitle = ""
        var createdPrayers: List<String> = emptyList()
        var createdDays = 0
        var createdReward = ""

        composeRule.setContent {
            DeenlipiTheme(darkTheme = false) {
                var showDialog by remember { mutableStateOf(false) }
                MosqueCampaignChallengeSection(
                    campaigns = listOf(
                        CloudMosqueCampaign(
                            id = "c_live",
                            title = "৫ ওয়াক্ত জামাত চ্যালেঞ্জ",
                            startDateKey = today,
                            endDateKey = "2026-12-20",
                            selectedPrayers = listOf("fajr", "dhuhr", "asr", "maghrib", "isha"),
                            targetDays = 7,
                            rewardSummary = "সার্টিফিকেট"
                        )
                    ),
                    members = sampleMembers(),
                    todayDateKey = today,
                    isManager = true,
                    onOpenCreateDialog = { showDialog = true }
                )
                if (showDialog) {
                    CreateMosqueCampaignDialog(
                        members = sampleMembers(),
                        todayDateKey = today,
                        onCreate = { title, prayers, _, days, reward ->
                            createdTitle = title
                            createdPrayers = prayers
                            createdDays = days
                            createdReward = reward
                            showDialog = false
                        },
                        onDismiss = { showDialog = false }
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mosque_campaign_card_c_live").assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_campaign_create_btn").performClick()

        composeRule.onNodeWithTag("mosque_campaign_title_input").performTextClearance()
        composeRule.onNodeWithTag("mosque_campaign_title_input").performTextInput("সপ্তাহব্যাপী ফজর ও আসর")
        composeRule.onNodeWithTag("mosque_campaign_prayer_asr").performClick()
        composeRule.onNodeWithTag("mosque_campaign_days_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("mosque_campaign_days_input").performTextInput("14")
        composeRule.onNodeWithTag("mosque_campaign_submit_btn").performScrollTo().performClick()

        assertEquals("সপ্তাহব্যাপী ফজর ও আসর", createdTitle)
        assertTrue("fajr" in createdPrayers)
        assertTrue("asr" in createdPrayers)
        assertEquals(14, createdDays)
        assertTrue(createdReward.isNotBlank())
    }

    @Test
    fun mosqueRankingScore_rewardsActiveVolumeTurnoutAndConsistencyFairly() {
        val noor0Of1 = MosqueCommunityService.computeMosqueRankingScore(0, 1, 0)
        val faridpur2Of3 = MosqueCommunityService.computeMosqueRankingScore(2, 3, 50)
        val bakhunda6Of22 = MosqueCommunityService.computeMosqueRankingScore(6, 22, 27)
        val tiny5Of5 = MosqueCommunityService.computeMosqueRankingScore(5, 5, 100)
        val active20Of25 = MosqueCommunityService.computeMosqueRankingScore(20, 25, 80)
        val large300Of500 = MosqueCommunityService.computeMosqueRankingScore(300, 500, 60)

        assertEquals(0.0, noor0Of1, 0.001)
        assertTrue("Expected Bakhunda (6/22)=$bakhunda6Of22 > Faridpur (2/3)=$faridpur2Of3", bakhunda6Of22 > faridpur2Of3)
        assertTrue("Expected 300/500=$large300Of500 > 20/25=$active20Of25 > 5/5=$tiny5Of5", large300Of500 > active20Of25 && active20Of25 > tiny5Of5)
        assertTrue("Expected 5/5=$tiny5Of5 > 6/22=$bakhunda6Of22", tiny5Of5 > bakhunda6Of22)
    }
}
