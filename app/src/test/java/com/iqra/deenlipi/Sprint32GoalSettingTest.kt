package com.iqra.deenlipi

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.data.GoalEntity
import com.iqra.deenlipi.data.repositories.DeenlipiRepository
import com.iqra.deenlipi.services.GoalWithComputedProgress
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.screens.BarakahLedgerScreen
import com.iqra.deenlipi.ui.screens.MyLifeScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint32GoalSettingTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun renderGoalsScreen(
        state: DeenlipiUiState = DeenlipiUiState(),
        darkTheme: Boolean = false,
        widthDp: Int = 360,
        fontScale: Float = 1.0f,
        onSaveGoal: (id: String?, title: String, category: String, deadline: String, manualProgress: Int, done: Boolean) -> Unit = { _, _, _, _, _, _ -> },
        onToggleGoalDone: (GoalEntity) -> Unit = {},
        onDeleteGoal: (String) -> Unit = {}
    ) {
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density = baseDensity.density, fontScale = fontScale)) {
                DeenlipiTheme(darkTheme = darkTheme) {
                    Box(
                        modifier = Modifier
                            .width(widthDp.dp)
                            .fillMaxHeight()
                    ) {
                        MyLifeScreen(
                            state = state,
                            selectedSubTab = 2,
                            onSelectSubTab = {},
                            onSaveRoutine = { _, _, _, _, _, _ -> },
                            onToggleRoutineToday = {},
                            onDeleteRoutine = {},
                            onSaveTask = { _, _, _, _, _, _ -> },
                            onToggleTaskDone = {},
                            onDeleteTask = {},
                            onSaveGoal = onSaveGoal,
                            onToggleGoalDone = onToggleGoalDone,
                            onDeleteGoal = onDeleteGoal
                        )
                    }
                }
            }
        }
    }

    @Test
    fun composeUi_goalsScreen_narrow320dpAndLargeFont_lightTheme_plusButtonAndEmptyCtaFullyVisible() {
        renderGoalsScreen(
            state = DeenlipiUiState(),
            darkTheme = false,
            widthDp = 320,
            fontScale = 1.35f
        )

        val addButton = composeRule.onNodeWithTag("add_goal_button")
        val plusIcon = composeRule.onNodeWithTag("add_goal_plus_icon", useUnmergedTree = true)
        val emptyCta = composeRule.onNodeWithTag("empty_add_goal_button")

        addButton.assertIsDisplayed().assertHasClickAction()
        plusIcon.assertIsDisplayed()

        val rootBounds = composeRule.onRoot().fetchSemanticsNode().boundsInRoot
        val buttonBounds = addButton.fetchSemanticsNode().boundsInRoot
        val iconBounds = plusIcon.fetchSemanticsNode().boundsInRoot

        assertTrue("Expected positive button width", buttonBounds.width > 0f)
        assertTrue(
            "Expected >= 48dp touch height, got px=${buttonBounds.height}",
            buttonBounds.height >= 47.5f * composeRule.density.density
        )
        assertTrue(
            "Add goal button clipped past right edge: buttonRight=${buttonBounds.right}, rootRight=${rootBounds.right}",
            buttonBounds.right <= rootBounds.right + 1f
        )
        assertTrue("Expected positive plus icon width", iconBounds.width > 0f)
        assertTrue("Expected positive plus icon height", iconBounds.height > 0f)
        assertTrue(
            "Plus icon should stay inside button bounds",
            iconBounds.left >= buttonBounds.left - 1f && iconBounds.right <= buttonBounds.right + 1f
        )

        emptyCta.performScrollTo().assertIsDisplayed().assertHasClickAction()
        emptyCta.performClick()
        composeRule.onNodeWithTag("goal_title_input").assertIsDisplayed()
        composeRule.onNodeWithTag("goal_save_button").assertIsDisplayed()
        composeRule.onNodeWithTag("goal_cancel_button").performClick()
        composeRule.onNodeWithTag("goal_title_input").assertDoesNotExist()
    }

    @Test
    fun composeUi_goalsScreen_darkTheme_plusIconDialogValidationAndCreateFlow() {
        var savedId: String? = "unexpected"
        var savedTitle = ""
        var savedCategory = ""
        var savedDone = true
        var saveCount = 0

        renderGoalsScreen(
            state = DeenlipiUiState(),
            darkTheme = true,
            widthDp = 320,
            onSaveGoal = { id, title, category, _, _, done ->
                saveCount++
                savedId = id
                savedTitle = title
                savedCategory = category
                savedDone = done
            }
        )

        composeRule.onNodeWithTag("add_goal_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("add_goal_plus_icon", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("goal_title_input").assertIsDisplayed()

        // Blank title validation should prevent saving
        composeRule.onNodeWithTag("goal_save_button").performClick()
        composeRule.onNodeWithText("লক্ষ্যের শিরোনাম লিখুন").assertIsDisplayed()
        assertEquals(0, saveCount)

        // Enter title, select category, and save
        composeRule.onNodeWithTag("goal_title_input").performTextInput("সূরা বাকারা হিফজ")
        composeRule.onNodeWithText("শিক্ষা").performClick()
        composeRule.onNodeWithTag("goal_save_button").performClick()

        assertEquals(1, saveCount)
        assertNull(savedId)
        assertEquals("সূরা বাকারা হিফজ", savedTitle)
        assertEquals("শিক্ষা", savedCategory)
        assertFalse(savedDone)
        composeRule.onNodeWithTag("goal_title_input").assertDoesNotExist()
    }

    @Test
    fun composeUi_goalsScreen_withExistingGoals_editToggleDoneAndDeleteTriggerCallbacks() {
        val g1 = GoalEntity(id = "g1", title = "দৈনিক কুরআন তিলাওয়াত", category = "দ্বীন", manualProgress = 40, done = false)
        val g2 = GoalEntity(id = "g2", title = "কোটলিন প্রজেক্ট সমাপ্তি", category = "ক্যারিয়ার", manualProgress = 25, done = false)
        val state = DeenlipiUiState(
            goalsWithProgress = listOf(
                GoalWithComputedProgress(goal = g1, linkedTaskCount = 0, completedLinkedTaskCount = 0, computedProgressPercent = 40),
                GoalWithComputedProgress(goal = g2, linkedTaskCount = 2, completedLinkedTaskCount = 1, computedProgressPercent = 50)
            )
        )

        var lastEditedTitle = ""
        var lastEditedId: String? = null
        var toggledGoal: GoalEntity? = null
        var deletedGoalId: String? = null

        renderGoalsScreen(
            state = state,
            darkTheme = true,
            widthDp = 320,
            onSaveGoal = { id, title, _, _, _, _ ->
                lastEditedId = id
                lastEditedTitle = title
            },
            onToggleGoalDone = { toggledGoal = it },
            onDeleteGoal = { deletedGoalId = it }
        )

        composeRule.onNodeWithText("দৈনিক কুরআন তিলাওয়াত").assertIsDisplayed()
        composeRule.onNodeWithTag("goals_lazy_column").performScrollToNode(hasText("কোটলিন প্রজেক্ট সমাপ্তি"))
        composeRule.onNodeWithText("কোটলিন প্রজেক্ট সমাপ্তি").assertIsDisplayed()

        // Edit existing goal g1
        composeRule.onNodeWithTag("goals_lazy_column").performScrollToNode(hasText("দৈনিক কুরআন তিলাওয়াত"))
        composeRule.onNodeWithTag("goal_edit_g1").performClick()
        composeRule.onNodeWithText("লক্ষ্য সম্পাদনা").assertIsDisplayed()
        composeRule.onNodeWithTag("goal_title_input").performTextReplacement("দৈনিক ১ পারা তিলাওয়াত")
        composeRule.onNodeWithTag("goal_save_button").performClick()
        assertEquals("g1", lastEditedId)
        assertEquals("দৈনিক ১ পারা তিলাওয়াত", lastEditedTitle)

        // Toggle done on g1 and delete g2
        composeRule.onNodeWithTag("goals_lazy_column").performScrollToNode(hasText("দৈনিক কুরআন তিলাওয়াত"))
        composeRule.onNodeWithTag("goal_toggle_done_g1").performClick()
        assertEquals("g1", toggledGoal?.id)

        composeRule.onNodeWithTag("goals_lazy_column").performScrollToNode(hasText("কোটলিন প্রজেক্ট সমাপ্তি"))
        composeRule.onNodeWithTag("goal_delete_g2").performClick()
        assertEquals("g2", deletedGoalId)
    }

    @Test
    fun composeUi_sadaqahSavingsGoalButton_narrow320dpDarkTheme_plusIconAndButtonVisible() {
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density = baseDensity.density, fontScale = 1.3f)) {
                DeenlipiTheme(darkTheme = true) {
                    Box(
                        modifier = Modifier
                            .width(320.dp)
                            .fillMaxHeight()
                    ) {
                        BarakahLedgerScreen(
                            transactions = emptyList(),
                            qarzEntries = emptyList(),
                            purifications = emptyList(),
                            savingsGoals = emptyList(),
                            savingsDeposits = emptyList(),
                            onAddTransaction = { _, _, _, _, _, _ -> },
                            onDeleteTransaction = {},
                            onAddQarzHasana = { _, _, _, _, _ -> },
                            onRecordQarzRepayment = { _, _ -> },
                            onDeleteQarzHasana = {},
                            onAddInterestPurification = { _, _ -> },
                            onClearAllPendingPurifications = {},
                            onDeletePurification = {},
                            onSaveSavingsGoal = { _, _, _, _ -> },
                            onAddSavingsDeposit = { _, _, _ -> },
                            onMarkSavingsGoalDonated = {},
                            onDeleteSavingsGoal = {}
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("barakah_segment_2").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("barakah_ledger_screen")
            .performScrollToNode(hasText("+ নতুন লক্ষ্য"))
        val addSavingsBtn = composeRule.onNodeWithText("+ নতুন লক্ষ্য")
        addSavingsBtn.assertIsDisplayed().assertHasClickAction()

        val rootBounds = composeRule.onRoot().fetchSemanticsNode().boundsInRoot
        val buttonBounds = addSavingsBtn.fetchSemanticsNode().boundsInRoot
        assertTrue(buttonBounds.right <= rootBounds.right + 1f)

        addSavingsBtn.performClick()
        composeRule.onNodeWithText("নতুন সদকা সঞ্চয় লক্ষ্য").assertIsDisplayed()
    }

    @Test
    fun roomPersistence_goalCrudPreservesExistingGoalsAndUnlinksTasksSafely() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, DeenlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.dao()
            val repo = DeenlipiRepository(dao)
            repo.ensureInitialized()

            // Create existing goal first
            repo.saveGoal(
                id = null,
                title = "পুরনো লক্ষ্য",
                category = "দ্বীন",
                deadline = "",
                manualProgress = 60,
                done = false
            )
            // Create second goal via goal creation flow
            repo.saveGoal(
                id = null,
                title = "নতুন হিফজ লক্ষ্য",
                category = "শিক্ষা",
                deadline = "2026-12-31",
                manualProgress = 20,
                done = false
            )

            val afterCreate = dao.getAllGoalsOnce()
            val legacyGoal = afterCreate.find { it.title == "পুরনো লক্ষ্য" }
            val createdGoal = afterCreate.find { it.title == "নতুন হিফজ লক্ষ্য" }
            assertNotNull("Legacy goal must still exist", legacyGoal)
            assertNotNull("New goal must be saved", createdGoal)

            // Edit createdGoal and verify createdAt is preserved
            val originalCreatedAt = createdGoal!!.createdAt
            repo.saveGoal(
                id = createdGoal.id,
                title = "নতুন হিফজ লক্ষ্য (আপডেটেড)",
                category = "দ্বীন",
                deadline = "2027-01-15",
                manualProgress = 55,
                done = false
            )
            val editedGoal = dao.getAllGoalsOnce().find { it.id == createdGoal.id }!!
            assertEquals("নতুন হিফজ লক্ষ্য (আপডেটেড)", editedGoal.title)
            assertEquals(55, editedGoal.manualProgress)
            assertEquals(originalCreatedAt, editedGoal.createdAt)

            // Toggle done -> marks done=true & manualProgress=100
            repo.toggleGoalDone(editedGoal)
            val doneGoal = dao.getAllGoalsOnce().find { it.id == createdGoal.id }!!
            assertTrue(doneGoal.done)
            assertEquals(100, doneGoal.manualProgress)

            // Link a task to createdGoal, then delete createdGoal -> task stays unlinked, legacyGoal untouched
            repo.saveTask(
                id = null,
                title = "হাদিস অধ্যয়ন",
                deadline = "2026-11-20",
                priority = "MUST_DO",
                category = "দ্বীন",
                goalId = createdGoal.id
            )
            assertTrue(dao.getAllTasksOnce().any { it.goalId == createdGoal.id })

            repo.deleteGoal(createdGoal.id)
            val goalsAfterDelete = dao.getAllGoalsOnce()
            assertNull(goalsAfterDelete.find { it.id == createdGoal.id })
            assertNotNull("Unrelated existing goal must remain intact", goalsAfterDelete.find { it.id == legacyGoal!!.id })

            val unlinkedTask = dao.getAllTasksOnce().find { it.title == "হাদিস অধ্যয়ন" }
            assertNotNull("Task linked to deleted goal must be preserved", unlinkedTask)
            assertNull("Deleted goal link must be cleared", unlinkedTask?.goalId)
        } finally {
            db.close()
        }
    }
}
