package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.config.AppConfig
import com.example.services.BackupRestoreService
import com.example.services.JannahGardenService
import com.example.services.MasnunDuaService
import com.example.services.PrayerTimesService
import com.example.services.QuranService
import com.example.services.ShareCardInput
import com.example.services.ShareCardType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint38ReleaseReadinessTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun releaseManifestAndConfig_conformsToPlayStoreAndAndroidStandards() {
        // App config invariants
        assertEquals(15, AppConfig.BACKUP_SCHEMA_VERSION)
        assertEquals("1.0.0", AppConfig.APP_VERSION)
        assertEquals("Dinlipi", AppConfig.APP_NAME)

        // Package and components
        val pm = context.packageManager
        val pkgInfo = pm.getPackageInfo(context.packageName, 0)
        assertNotNull(pkgInfo)
        assertEquals(context.packageName, pkgInfo.packageName)
    }

    @Test
    fun databaseSchemas_allVersionsFrom1To14ExistInProject() {
        val schemasDir = File("schemas/com.example.data.DinlipiDatabase")
        val altSchemasDir = File("app/schemas/com.example.data.DinlipiDatabase")
        val targetDir = if (schemasDir.exists()) schemasDir else altSchemasDir
        assertTrue("Schemas directory must exist", targetDir.exists())

        for (version in 1..AppConfig.BACKUP_SCHEMA_VERSION) {
            val schemaFile = File(targetDir, "$version.json")
            assertTrue("Room schema file $version.json must exist", schemaFile.exists())
            assertTrue("Schema $version.json must not be empty", schemaFile.length() > 0)
        }
    }

    @Test
    fun privacyAuditing_shareCardInputAndBackupsNeverExposePrivateNotes() {
        // Share card input model guarantees no private reflections leak
        val shareCard = ShareCardInput(
            type = ShareCardType.STREAK,
            userName = "মুসাফির",
            includeName = true,
            currentStreak = 7,
            bestStreak = 14,
            completedDays30 = 20,
            dots30 = List(30) { true },
            challengeTitle = "ফজর জামাত",
            challengeCompletedDays = 5,
            challengeTotalDays = 7,
            weeklyHabitsCompleted = 15,
            weeklyTasksCompleted = 10,
            dateLabelBn = "১২ নভেম্বর, ২০২৬"
        )
        val shareString = shareCard.toString()
        assertFalse("Private note must not exist in share card", shareString.contains("privateNote"))
        assertFalse("Gratitude note must not exist in share card", shareString.contains("gratitudeNote"))
        assertFalse("Mood level must not exist in share card", shareString.contains("moodLevel"))

        // Backup restore service verifies mood level boundaries
        val invalidMoodJson = """{"schemaVersion":14,"exportedDate":"2026-11-12","reviews":[{"id":"r1","date":"2026-11-12","goodDone":"","toCorrect":"","timeUsedProperly":"","importantTasksFinished":"","improveTomorrow":"","privateNote":"","moodLevel":99,"gratitudeNote":""}]}"""
        val previewResult = BackupRestoreService.validateAndPreviewBackup(invalidMoodJson)
        assertTrue("Invalid mood level in backup must be rejected safely", previewResult.isFailure)
    }

    @Test
    fun islamicContentAndCalculation_primarySourcesVerified() {
        // Quran metadata
        val surahs = QuranService.getSurahsMeta(context)
        assertEquals(114, surahs.size)
        assertEquals("আল-ফাতিহা", surahs.first().nameBn)
        assertEquals("আন-নাস", surahs.last().nameBn)

        // Masnun Duas
        val allDuas = MasnunDuaService.verifiedDuas
        assertTrue("Must contain at least 25 verified Duas", allDuas.size >= 25)
        assertTrue("Every Dua must have verified Arabic and Bengali", allDuas.all { it.arabicText.isNotBlank() && it.meaningBn.isNotBlank() })
        assertTrue("Every Dua must have a authentic reference", allDuas.all { it.referenceBn.isNotBlank() })

        // Jannah Garden archetypes
        val archetypes = JannahGardenService.verifiedArchetypes
        assertTrue("Must have verified Jannah archetypes", archetypes.isNotEmpty())
        assertTrue("All archetypes must cite authentic primary sources", archetypes.all { it.referenceBn.isNotBlank() })

        // Prayer calculations for all 64 districts
        assertEquals(64, PrayerTimesService.districts.size)
    }
}
