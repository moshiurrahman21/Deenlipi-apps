package com.iqra.deenlipi

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.data.repositories.DeenlipiRepository
import com.iqra.deenlipi.state.DeenlipiViewModel
import com.iqra.deenlipi.ui.screens.MyLifeScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LifeCrudDebugTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun realViewModelAndRoom_routineAndTaskCrudUpdatesUiImmediately() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, DeenlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = DeenlipiRepository(db.dao())
            val viewModel = DeenlipiViewModel(repo)

            composeRule.setContent {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val subTab by viewModel.selectedLifeSubTab.collectAsStateWithLifecycle()
                DeenlipiTheme {
                    MyLifeScreen(
                        state = state,
                        selectedSubTab = subTab,
                        onSelectSubTab = { viewModel.selectLifeSubTab(it) },
                        onSaveRoutine = { id, t, s, e, d, r -> viewModel.saveRoutine(id, t, s, e, d, r) },
                        onToggleRoutineToday = { viewModel.toggleRoutineToday(it) },
                        onDeleteRoutine = { viewModel.deleteRoutine(it) },
                        onSaveTask = { id, t, d, p, c, g -> viewModel.saveTask(id, t, d, p, c, g) },
                        onToggleTaskDone = { viewModel.toggleTaskDone(it) },
                        onDeleteTask = { viewModel.deleteTask(it) } ,
                        onSaveGoal = { id, t, c, d, m, done -> viewModel.saveGoal(id, t, c, d, m, done) },
                        onToggleGoalDone = { viewModel.toggleGoalDone(it) },
                        onDeleteGoal = { viewModel.deleteGoal(it) }
                    )
                }
            }

            fun pumpUntil(label: String, timeoutMs: Long = 20_000L, predicate: () -> Boolean) {
                val deadlineMs = System.currentTimeMillis() + timeoutMs
                while (!predicate() && System.currentTimeMillis() < deadlineMs) {
                    org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
                    Thread.sleep(30)
                    composeRule.waitForIdle()
                }
                if (!predicate()) {
                    throw AssertionError("Timeout waiting for: $label")
                }
            }

            pumpUntil("viewModel initialized") { viewModel.uiState.value.isInitialized }

            // 1. Add a Routine via UI
            composeRule.onNodeWithTag("add_routine_button").performClick()
            composeRule.onNodeWithTag("routine_title_input").performTextInput("তাহাজ্জুদ ও তিলাওয়াত")
            composeRule.onNodeWithText("সংরক্ষণ করুন").performClick()
            pumpUntil("routine added to uiState") {
                viewModel.uiState.value.routines.any { it.title == "তাহাজ্জুদ ও তিলাওয়াত" }
            }

            composeRule.onNodeWithText("তাহাজ্জুদ ও তিলাওয়াত").assertIsDisplayed()
            assertEquals(1, viewModel.uiState.value.routines.size)

            // 2. Toggle Routine complete
            composeRule.onNode(androidx.compose.ui.test.isToggleable()).performClick()
            pumpUntil("routine completed in uiState") {
                viewModel.uiState.value.routineLogs.any { it.completed }
            }

            // 3. Delete Routine
            composeRule.onNodeWithContentDescription("মুছে ফেলুন").performClick()
            pumpUntil("routine deleted from uiState") {
                viewModel.uiState.value.routines.isEmpty()
            }

            // 4. Switch to Tasks tab & add Task
            composeRule.onNodeWithTag("life_subtab_1").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("add_task_button").performClick()
            composeRule.onNodeWithTag("task_title_input").performTextInput("পাঁচ পৃষ্ঠা পড়া")
            composeRule.onNodeWithText("সংরক্ষণ করুন").performClick()
            pumpUntil("task added to uiState") {
                viewModel.uiState.value.tasks.any { it.title == "পাঁচ পৃষ্ঠা পড়া" }
            }

            composeRule.onNodeWithText("পাঁচ পৃষ্ঠা পড়া").assertIsDisplayed()
            assertTrue(viewModel.uiState.value.tasks.any { it.title == "পাঁচ পৃষ্ঠা পড়া" })
        } finally {
            db.close()
        }
    }
}
