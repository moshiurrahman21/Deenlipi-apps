package com.iqra.deenlipi

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.data.BarakahTransactionEntity
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.data.InterestPurificationEntity
import com.iqra.deenlipi.data.QarzHasanaEntity
import com.iqra.deenlipi.data.repositories.DeenlipiRepository
import com.iqra.deenlipi.services.BackupRestoreService
import com.iqra.deenlipi.services.BarakahService
import com.iqra.deenlipi.ui.components.DeenlipiDrawerMenu
import com.iqra.deenlipi.ui.screens.BarakahLedgerScreen
import com.iqra.deenlipi.ui.screens.BreathingExerciseScreen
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint41BarakahSakeenahTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun barakahService_computesAccurateSummaryMonthScopingAndZakatNisab() {
        val txs = listOf(
            BarakahTransactionEntity(
                id = "t1",
                type = BarakahService.TX_INCOME,
                title = "বেতন",
                categoryTag = "হালাল আয়",
                amount = 50_000.0,
                dateKey = "2026-11-05"
            ),
            BarakahTransactionEntity(
                id = "t2",
                type = BarakahService.TX_EXPENSE,
                title = "বাজার",
                categoryTag = "প্রয়োজন",
                amount = 10_000.0,
                isUnnecessary = false,
                dateKey = "2026-11-10"
            ),
            BarakahTransactionEntity(
                id = "t3",
                type = BarakahService.TX_EXPENSE,
                title = "অতিরিক্ত কফি",
                categoryTag = "অপ্রয়োজনীয়",
                amount = 2_000.0,
                isUnnecessary = true,
                dateKey = "2026-11-12"
            ),
            BarakahTransactionEntity(
                id = "t4",
                type = BarakahService.TX_SADAQAH,
                title = "এতিমখানা দান",
                categoryTag = "সদকা",
                amount = 2_500.0,
                dateKey = "2026-11-15"
            ),
            BarakahTransactionEntity(
                id = "t_old",
                type = BarakahService.TX_INCOME,
                title = "অক্টোবর বোনাস",
                categoryTag = "হালাল আয়",
                amount = 99_000.0,
                dateKey = "2026-10-20"
            )
        )

        val qarz = listOf(
            QarzHasanaEntity(
                id = "q1",
                personName = "তারিক",
                direction = BarakahService.QARZ_GIVEN,
                totalAmount = 8_000.0,
                paidAmount = 3_000.0
            ),
            QarzHasanaEntity(
                id = "q2",
                personName = "সাদিক",
                direction = BarakahService.QARZ_TAKEN,
                totalAmount = 5_000.0,
                paidAmount = 2_000.0
            )
        )

        val purifications = listOf(
            InterestPurificationEntity(id = "p1", sourceTitle = "ব্যাংক সুদ", amount = 350.0, cleared = false, dateKey = "2026-11-02"),
            InterestPurificationEntity(id = "p2", sourceTitle = "পুরোনো সুদ", amount = 200.0, cleared = true, dateKey = "2026-10-05")
        )

        val novSummary = BarakahService.computeSummary(txs, qarz, purifications, "2026-11")
        assertEquals(50_000.0, novSummary.totalIncome, 0.01)
        assertEquals(12_000.0, novSummary.totalExpense, 0.01)
        assertEquals(10_000.0, novSummary.necessaryExpense, 0.01)
        assertEquals(2_000.0, novSummary.unnecessaryExpense, 0.01)
        assertEquals(2_500.0, novSummary.totalSadaqah, 0.01)
        assertEquals(35_500.0, novSummary.netBalance, 0.01)
        assertEquals(5.0, novSummary.sadaqahPercentOfIncome, 0.01)
        assertEquals(100, novSummary.needRatioPct + novSummary.sadaqahRatioPct + novSummary.israfRatioPct)
        assertEquals(5_000.0, novSummary.qarzReceivableRemaining, 0.01)
        assertEquals(3_000.0, novSummary.qarzPayableRemaining, 0.01)
        assertEquals(350.0, novSummary.pendingPurificationAmount, 0.01)

        assertEquals("2026-10", BarakahService.shiftMonthKey("2026-11", -1))
        assertEquals("2027-01", BarakahService.shiftMonthKey("2026-12", 1))
        assertTrue(BarakahService.formatMonthYearBn("2026-11").contains("নভেম্বর"))

        val zakatOk = BarakahService.computeZakat(cashAndBank = 250_000.0, goldAndBusinessAssets = 150_000.0, shortTermDebts = 0.0)
        assertEquals(400_000.0, zakatOk.netWealth, 0.01)
        assertEquals(10_000.0, zakatOk.zakatPayable, 0.01)
        assertTrue(zakatOk.meetsSilverNisabEstimate)

        val zakatBelow = BarakahService.computeZakat(cashAndBank = 40_000.0, goldAndBusinessAssets = 0.0)
        assertFalse(zakatBelow.meetsSilverNisabEstimate)
    }

    @Test
    fun migration16To17_andRepositoryAndBackupRoundtrip_preserveAllBarakahData() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_migration_16_17.db"
        context.deleteDatabase(dbName)

        val config = androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(16) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS `app_settings` (`id` TEXT NOT NULL, `userName` TEXT NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("INSERT INTO `app_settings` (`id`, `userName`) VALUES ('default_settings', 'মামুন')")
                }
                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            })
            .build()
        val sqliteDb = FrameworkSQLiteOpenHelperFactory().create(config).writableDatabase
        DeenlipiDatabase.MIGRATION_16_17.migrate(sqliteDb)
        // Verify tables exist right after migration
        sqliteDb.query("SELECT * FROM barakah_transactions").use { assertEquals(0, it.count) }
        sqliteDb.query("SELECT * FROM qarz_hasana_entries").use { assertEquals(0, it.count) }
        sqliteDb.query("SELECT * FROM interest_purifications").use { assertEquals(0, it.count) }
        sqliteDb.close()
        context.deleteDatabase(dbName)

        val db = Room.inMemoryDatabaseBuilder(context, DeenlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = DeenlipiRepository(db.dao())
        repo.ensureInitialized()

        repo.addBarakahTransaction(
            type = BarakahService.TX_INCOME,
            title = "বেতন",
            categoryTag = "হালাল আয়",
            iconEmoji = "💼",
            amount = 40_000.0,
            dateKey = "2026-11-28"
        )
        val qarz = repo.addQarzHasana(
            personName = "তারিক",
            direction = BarakahService.QARZ_GIVEN,
            totalAmount = 2_000.0,
            dueDateText = "৩০ ডিসেম্বর"
        )
        val afterPartial = repo.recordQarzRepayment(qarz.id, 500.0)
        assertNotNull(afterPartial)
        assertEquals(500.0, afterPartial!!.paidAmount, 0.01)
        assertFalse(afterPartial.settled)

        val afterFull = repo.recordQarzRepayment(qarz.id, 5_000.0) // clamps cleanly
        assertNotNull(afterFull)
        assertEquals(2_000.0, afterFull!!.paidAmount, 0.01)
        assertTrue(afterFull.settled)

        repo.addInterestPurification("ব্যাংক সুদ", 120.0, "2026-11-28")
        val exported = BackupRestoreService.exportBackupJson(db.dao())
        val preview = BackupRestoreService.validateAndPreviewBackup(exported)
        assertTrue("Barakah backup must validate cleanly", preview.isSuccess)
        val payload = preview.getOrThrow().payload
        assertEquals(1, payload.barakahTransactions.size)
        assertEquals(1, payload.qarzHasanaEntries.size)
        assertEquals(1, payload.interestPurifications.size)

        repo.clearAllPendingInterestPurifications()
        assertEquals(1, db.dao().getAllInterestPurificationsOnce().count { it.cleared })

        // Re-apply restore from earlier snapshot and verify pending purification returns
        BackupRestoreService.applyRestore(db.dao(), payload)
        assertEquals(0, db.dao().getAllInterestPurificationsOnce().count { it.cleared })
        db.close()
    }

    @Test
    fun barakahLedgerScreen_rendersCleanlyAndSupportsPrivacyAndSegments() {
        val sampleTxs = listOf(
            BarakahTransactionEntity(
                id = "t1",
                type = BarakahService.TX_INCOME,
                title = "মাসিক বেতন",
                categoryTag = "হালাল আয়",
                iconEmoji = "💼",
                amount = 65_000.0,
                dateKey = "2026-11-28"
            )
        )
        composeRule.setContent {
            DeenlipiTheme {
                BarakahLedgerScreen(
                    transactions = sampleTxs,
                    qarzEntries = emptyList(),
                    purifications = emptyList(),
                    savingsGoals = emptyList(),
                    savingsDeposits = emptyList(),
                    todayDateKey = "2026-11-28",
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

        composeRule.onNodeWithTag("barakah_ledger_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("barakah_vault_card").assertIsDisplayed()
        composeRule.onNodeWithTag("barakah_net_balance").assertTextEquals("৳৬৫০০০")
        assertTrue(composeRule.onAllNodesWithText("৳৬৫০০০").fetchSemanticsNodes().isNotEmpty())

        // Privacy mask hides currency text cleanly
        composeRule.onNodeWithTag("barakah_privacy_toggle").performClick()
        composeRule.onNodeWithTag("barakah_net_balance").assertTextEquals("৳ •••••")

        // Switch to Qarz-e-Hasana & Zakat segments
        composeRule.onNodeWithTag("barakah_segment_1").performClick()
        composeRule.onNodeWithTag("barakah_ledger_screen").performScrollToNode(androidx.compose.ui.test.hasTestTag("barakah_add_qarz_btn"))
        composeRule.onNodeWithTag("barakah_add_qarz_btn").assertIsDisplayed()

        composeRule.onNodeWithTag("barakah_segment_2").performClick()
        composeRule.onNodeWithTag("barakah_ledger_screen").performScrollToNode(hasText("সহজ যাকাত হিসাব (২.৫%)"))
        composeRule.onNodeWithText("সহজ যাকাত হিসাব (২.৫%)").assertIsDisplayed()
    }

    @Test
    fun breathingScreen_remainsPureWithoutSakeenahFirstAidMode() {
        composeRule.setContent {
            DeenlipiTheme {
                BreathingExerciseScreen()
            }
        }

        composeRule.onNodeWithTag("breathing_exercise_card").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("💚 সাকীনাহ").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun drawerMenu_exposesMovedEducationItems() {
        var clickedQuiz = false
        var clickedLifestyle = false
        var clickedAcademyHub = false

        composeRule.setContent {
            DeenlipiTheme {
                DeenlipiDrawerMenu(
                    userName = "আব্দুল্লাহ",
                    districtName = "ঢাকা",
                    darkThemeEnabled = false,
                    onCloseDrawer = {},
                    onOpenQibla = {},
                    onOpenZakat = {},
                    onOpenDistricts = {},
                    onOpenProphetsGenealogy = {},
                    onOpenQuizHub = { clickedQuiz = true },
                    onOpenProphetLifestyle = { clickedLifestyle = true },
                    onOpenIslamicLearningHub = { clickedAcademyHub = true },
                    onOpenBackupRestore = {},
                    onOpenSettings = {},
                    onToggleDarkTheme = {}
                )
            }
        }

        composeRule.onNodeWithText("ইসলামিক কুইজ").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithText("সুন্নাহ জীবনাদর্শ").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithText("নূরানী একাডেমি").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(clickedQuiz)
        assertTrue(clickedLifestyle)
        assertTrue(clickedAcademyHub)
    }
}
