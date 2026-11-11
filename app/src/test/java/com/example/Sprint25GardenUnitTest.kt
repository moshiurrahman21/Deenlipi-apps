package com.example

import com.example.data.AppSettingsEntity
import com.example.data.DeedEntity
import com.example.data.GardenActivityEntity
import com.example.data.GardenPlantEntity
import com.example.data.GoalEntity
import com.example.data.HabitLogEntity
import com.example.data.MorningEveningAdhkarLogEntity
import com.example.data.PrayerRecordEntity
import com.example.data.QuranHistoryEntity
import com.example.data.RoutineLogEntity
import com.example.data.SavingsDepositEntity
import com.example.data.SunnahRecordEntity
import com.example.data.TaskEntity
import com.example.services.BackupRestoreService
import com.example.services.DinlipiBackupPayload
import com.example.services.GardenType
import com.example.services.GrowthStage
import com.example.services.JannahGardenService
import com.example.services.LifeGrowthService
import com.example.services.PlantVisualType
import com.squareup.moshi.Moshi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Sprint25GardenUnitTest {

    @Test
    fun jannahGarden_hasFiveVerifiedArchetypesWithAuthenticMetadata() {
        val archetypes = JannahGardenService.verifiedArchetypes
        assertEquals(5, archetypes.size)
        assertTrue(JannahGardenService.JANNAH_DISCLAIMER_BN.contains("প্রতীকী"))
        assertTrue(JannahGardenService.JANNAH_DISCLAIMER_BN.contains("আমল কবুল"))

        archetypes.forEach { arch ->
            assertTrue("plantId blank", arch.plantId.isNotBlank())
            assertTrue("relatedDhikrId blank", arch.relatedDhikrId.isNotBlank())
            assertTrue("arabicText blank", arch.arabicText.isNotBlank())
            assertTrue("pronunciationBn blank", arch.pronunciationBn.isNotBlank())
            assertTrue("meaningBn blank", arch.meaningBn.isNotBlank())
            assertTrue("referenceBn blank", arch.referenceBn.isNotBlank())
            assertTrue("hadithGradingBn blank", arch.hadithGradingBn.isNotBlank())
            assertTrue("scholarlyNotesBn blank", arch.scholarlyNotesBn.isNotBlank())
        }
    }

    @Test
    fun jannahGarden_strictGateRejectsGenericCustomAndOtherModules() {
        val expectedEligible = listOf(
            "jannah_dhikr_subhanallah_azim",
            "jannah_dhikr_subhanallah",
            "jannah_dhikr_alhamdulillah",
            "jannah_dhikr_lailaha_illallah",
            "jannah_dhikr_allahu_akbar"
        )
        expectedEligible.forEach { id ->
            assertTrue("Expected eligible: $id", JannahGardenService.isEligibleDhikrId(id))
            assertNotNull(JannahGardenService.findArchetypeByDhikrId(id))
        }

        val forbidden = listOf(
            null,
            "",
            "   ",
            "default_subhanallah",
            "default_alhamdulillah",
            "default_allahu_akbar",
            "default_hawqala",
            "default_durood",
            "custom_dhikr_1",
            "quran_reading",
            "prayer_fajr",
            "habit_1"
        )
        forbidden.forEach { id ->
            assertFalse("Expected forbidden: $id", JannahGardenService.isEligibleDhikrId(id))
        }
    }

    @Test
    fun jannahGarden_emptyStateAndSymbolicStageProgression() {
        val emptyStates = JannahGardenService.buildJannahPlantStates(emptyList(), emptyList())
        assertEquals(5, emptyStates.size)
        assertTrue(emptyStates.all { !it.isPlanted && it.recordedCount == 0 && it.stage == GrowthStage.DORMANT })

        assertEquals(GrowthStage.DORMANT, JannahGardenService.calculateSymbolicStage(0))
        assertEquals(GrowthStage.SEED, JannahGardenService.calculateSymbolicStage(1))
        assertEquals(GrowthStage.SEED, JannahGardenService.calculateSymbolicStage(2))
        assertEquals(GrowthStage.SPROUT, JannahGardenService.calculateSymbolicStage(3))
        assertEquals(GrowthStage.SPROUT, JannahGardenService.calculateSymbolicStage(9))
        assertEquals(GrowthStage.GROWING, JannahGardenService.calculateSymbolicStage(10))
        assertEquals(GrowthStage.GROWING, JannahGardenService.calculateSymbolicStage(32))
        assertEquals(GrowthStage.MATURE, JannahGardenService.calculateSymbolicStage(33))
        assertEquals(GrowthStage.MATURE, JannahGardenService.calculateSymbolicStage(120))
    }

    @Test
    fun lifeGrowthGarden_emptyStateNeverFakesDataAndFocusExplicitlyPending() {
        val states = LifeGrowthService.buildLifeGrowthStates(
            quranHistory = emptyList(),
            prayerRecords = emptyList(),
            sunnahRecords = emptyList(),
            morningEveningAdhkarLogs = emptyList(),
            afterPrayerAmalLogs = emptyList(),
            tasbihSessions = emptyList(),
            habitLogs = emptyList(),
            savingsDeposits = emptyList(),
            deeds = emptyList(),
            routineLogs = emptyList(),
            tasks = emptyList(),
            goals = emptyList(),
            persistedPlants = emptyList()
        )
        assertEquals(9, states.size)

        val focus = states.first { it.categoryKey == "FOCUS" }
        assertFalse("Focus must NOT claim implemented", focus.isModuleImplemented)
        assertEquals(0, focus.activityCount)
        assertEquals(GrowthStage.DORMANT, focus.stage)
        assertTrue(focus.pendingMessageBn?.contains("আসন্ন") == true)

        states.filter { it.categoryKey != "FOCUS" }.forEach { plant ->
            assertTrue(plant.isModuleImplemented)
            assertEquals(0, plant.activityCount)
            assertEquals(GrowthStage.DORMANT, plant.stage)
        }
    }

    @Test
    fun lifeGrowthGarden_mapsRealModuleRecordsAndIgnoresMissedOrZeroRecords() {
        val states = LifeGrowthService.buildLifeGrowthStates(
            quranHistory = listOf(
                QuranHistoryEntity(surahNumber = 1, ayahNumber = 1, surahNameBn = "আল-ফাতিহা", readAt = 1000L),
                QuranHistoryEntity(surahNumber = 1, ayahNumber = 2, surahNameBn = "আল-ফাতিহা", readAt = 2000L),
                QuranHistoryEntity(surahNumber = 1, ayahNumber = 3, surahNameBn = "আল-ফাতিহা", readAt = 3000L)
            ),
            prayerRecords = listOf(
                PrayerRecordEntity(id = "p1", date = "2026-11-11", prayerKey = "fajr", status = "COMPLETED", updatedAt = 1000L),
                PrayerRecordEntity(id = "p2", date = "2026-11-11", prayerKey = "dhuhr", status = "MISSED", updatedAt = 1000L)
            ),
            sunnahRecords = listOf(
                SunnahRecordEntity(id = "s1", date = "2026-11-11", sunnahKey = "fajr_sunnah", completed = true, updatedAt = 1000L),
                SunnahRecordEntity(id = "s2", date = "2026-11-11", sunnahKey = "dhuhr_sunnah_pre", completed = false, updatedAt = 1000L)
            ),
            morningEveningAdhkarLogs = listOf(
                MorningEveningAdhkarLogEntity(id = "m1", date = "2026-11-11", period = "MORNING", adhkarId = "a1", completed = true),
                MorningEveningAdhkarLogEntity(id = "m2", date = "2026-11-11", period = "EVENING", adhkarId = "a2", completed = false)
            ),
            afterPrayerAmalLogs = emptyList(),
            tasbihSessions = emptyList(),
            habitLogs = listOf(
                HabitLogEntity(id = "hl1", habitId = "h1", date = "2026-11-11", count = 1, updatedAt = 1000L),
                HabitLogEntity(id = "hl2", habitId = "h2", date = "2026-11-11", count = 0, updatedAt = 1000L)
            ),
            savingsDeposits = listOf(
                SavingsDepositEntity(id = "sd1", savingsGoalId = "sg1", date = "2026-11-11", amount = 50.0, note = "সদকা")
            ),
            deeds = listOf(
                DeedEntity(id = "d1", date = "2026-11-11", type = "good", title = "উপকার")
            ),
            routineLogs = listOf(
                RoutineLogEntity(id = "rl1", routineId = "rb1", date = "2026-11-11", completed = true)
            ),
            tasks = listOf(
                TaskEntity(id = "t1", title = "কুরআন তাদাব্বুর", category = "শিক্ষা", deadline = "2026-11-11", done = true),
                TaskEntity(id = "t2", title = "সাধারণ কাজ", category = "দৈনন্দিন", deadline = "2026-11-11", done = true)
            ),
            goals = listOf(
                GoalEntity(id = "g1", title = "সূরা মুখস্থ", category = "শিক্ষা", done = true),
                GoalEntity(id = "g2", title = "ফিটনেস", category = "স্বাস্থ্য", done = true)
            ),
            persistedPlants = emptyList()
        )

        val quran = states.first { it.categoryKey == "QURAN" }
        assertEquals(3, quran.activityCount)
        assertEquals(GrowthStage.SPROUT, quran.stage)

        val prayer = states.first { it.categoryKey == "PRAYER" }
        assertEquals(2, prayer.activityCount) // 1 completed fard + 1 completed sunnah; missed ignored
        assertEquals(GrowthStage.SEED, prayer.stage)

        val adhkar = states.first { it.categoryKey == "ADHKAR" }
        assertEquals(1, adhkar.activityCount)

        val habits = states.first { it.categoryKey == "HABITS" }
        assertEquals(1, habits.activityCount) // count = 0 ignored

        val charity = states.first { it.categoryKey == "CHARITY" }
        assertEquals(2, charity.activityCount) // 1 deposit + 1 good deed

        val study = states.first { it.categoryKey == "STUDY" }
        assertEquals(2, study.activityCount) // study task + study goal

        val planning = states.first { it.categoryKey == "PLANNING" }
        assertEquals(2, planning.activityCount) // 1 routine log + 1 non-study task

        val goals = states.first { it.categoryKey == "GOALS" }
        assertEquals(2, goals.activityCount)
    }

    @Test
    fun lifeGrowthGarden_nonPunitiveRetentionPreservesStageWhenActivityPositive() {
        val persistedMature = listOf(
            GardenPlantEntity(
                id = "life_plant_habit",
                gardenType = GardenType.LIFE.id,
                plantType = PlantVisualType.HABIT_BAMBOO.id,
                category = "HABITS",
                title = "সুন্দর অভ্যাস চারা",
                growthStage = GrowthStage.MATURE.id,
                totalActionsCount = 20,
                updatedAt = 5000L
            )
        )
        val states = LifeGrowthService.buildLifeGrowthStates(
            quranHistory = emptyList(),
            prayerRecords = emptyList(),
            sunnahRecords = emptyList(),
            morningEveningAdhkarLogs = emptyList(),
            afterPrayerAmalLogs = emptyList(),
            tasbihSessions = emptyList(),
            habitLogs = listOf(
                HabitLogEntity(id = "hl1", habitId = "h1", date = "2026-11-11", count = 1, updatedAt = 6000L)
            ),
            savingsDeposits = emptyList(),
            deeds = emptyList(),
            routineLogs = emptyList(),
            tasks = emptyList(),
            goals = emptyList(),
            persistedPlants = persistedMature
        )
        val habits = states.first { it.categoryKey == "HABITS" }
        assertEquals(GrowthStage.MATURE, habits.stage)
    }

    @Test
    fun backupRestore_validateAndPreviewPreservesV7GardenFieldsAndSchemaCompatibility() {
        val plant = GardenPlantEntity(
            id = "jannah_plant_palm_azim",
            gardenType = GardenType.JANNAH.id,
            plantType = PlantVisualType.DATE_PALM.id,
            category = "jannah_plant_palm_azim",
            title = "প্রতীকী খেজুর বৃক্ষ",
            relatedDhikrId = "jannah_dhikr_subhanallah_azim",
            growthStage = GrowthStage.SPROUT.id,
            totalActionsCount = 5,
            updatedAt = 123456L
        )
        val activity = GardenActivityEntity(
            id = "act_1",
            gardenType = GardenType.JANNAH.id,
            category = "jannah_plant_palm_azim",
            activityType = "VERIFIED_DHIKR",
            activityCount = 5,
            activityDate = "2026-11-11",
            dedupKey = "jannah:jannah_dhikr_subhanallah_azim:2026-11-11:1",
            createdAt = 123456L
        )
        val settings = AppSettingsEntity(
            gardenAnimationEnabled = false,
            gardenReminderEnabled = true,
            preferredGarden = GardenType.LIFE.id
        )

        val payload = DinlipiBackupPayload(
            schemaVersion = 7,
            settings = settings,
            gardenPlants = listOf(plant),
            gardenActivities = listOf(activity)
        )
        val json = Moshi.Builder().build().adapter(DinlipiBackupPayload::class.java).toJson(payload)

        val preview = BackupRestoreService.validateAndPreviewBackup(json)
        assertTrue("Expected valid backup: ${preview.exceptionOrNull()}", preview.isSuccess)
        val parsed = preview.getOrThrow().payload
        assertEquals(1, parsed.gardenPlants.size)
        assertEquals("jannah_plant_palm_azim", parsed.gardenPlants[0].id)
        assertEquals(false, parsed.settings.gardenAnimationEnabled)
        assertEquals(true, parsed.settings.gardenReminderEnabled)
        assertEquals(GardenType.LIFE.id, parsed.settings.preferredGarden)
        assertEquals(1, parsed.gardenActivities.size)
        assertEquals("act_1", parsed.gardenActivities[0].id)
    }
}
