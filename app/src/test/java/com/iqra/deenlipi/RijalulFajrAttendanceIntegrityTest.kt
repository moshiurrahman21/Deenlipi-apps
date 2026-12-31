package com.iqra.deenlipi

import com.iqra.deenlipi.data.RijalulFajrAttendanceEntity
import com.iqra.deenlipi.data.RijalulFajrChildEntity
import com.iqra.deenlipi.services.CloudMosqueCheckin
import com.iqra.deenlipi.services.CloudMosqueMember
import com.iqra.deenlipi.services.DawahRijalulFajrService
import com.iqra.deenlipi.services.MosqueCloudRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RijalulFajrAttendanceIntegrityTest {

    @Test
    fun baseDailyDateKeyRejectsMultiWaqtSuffixes() {
        assertTrue(MosqueCloudRepository.isBaseDailyDateKey("2026-12-03"))
        assertTrue(MosqueCloudRepository.isBaseDailyDateKey("2026-12-21"))
        assertFalse(MosqueCloudRepository.isBaseDailyDateKey("2026-12-21_dhuhr"))
        assertFalse(MosqueCloudRepository.isBaseDailyDateKey("2026-12-21_asr"))
        assertFalse(MosqueCloudRepository.isBaseDailyDateKey(""))
    }

    @Test
    fun dec3ToDec16IsExactly14DaysAndNoDuplicateInflation() {
        val checkins = mutableListOf<CloudMosqueCheckin>()
        for (day in 3..16) {
            val dk = "2026-12-${day.toString().padStart(2, '0')}"
            checkins.add(
                CloudMosqueCheckin(
                    id = "${dk}_u1",
                    uid = "u1",
                    dateKey = dk,
                    status = CloudMosqueMember.STATUS_PRESENT,
                    confirmationStatus = "CONFIRMED",
                    updatedAt = 1000L + day
                )
            )
            // Simulate duplicate/re-mark on the exact same date
            checkins.add(
                CloudMosqueCheckin(
                    id = "${dk}_u1",
                    uid = "u1",
                    dateKey = dk,
                    status = CloudMosqueMember.STATUS_PRESENT,
                    confirmationStatus = "CONFIRMED",
                    updatedAt = 2000L + day
                )
            )
        }
        // Add multi-waqt suffix records on Dec 16 — must NOT add extra days!
        checkins.add(
            CloudMosqueCheckin(
                id = "2026-12-16_dhuhr_u1",
                uid = "u1",
                dateKey = "2026-12-16_dhuhr",
                status = CloudMosqueMember.STATUS_PRESENT,
                confirmationStatus = "CONFIRMED",
                updatedAt = 5000L
            )
        )
        val (total, streak) = MosqueCloudRepository.computeExactStatsFromDailyCheckins(
            checkins = checkins,
            todayDateKey = "2026-12-16"
        )
        assertEquals(14, total)
        assertEquals(14, streak)
    }

    @Test
    fun dec3ToDec21IsExactly19Days() {
        val checkins = (3..21).map { day ->
            val dk = "2026-12-${day.toString().padStart(2, '0')}"
            CloudMosqueCheckin(
                id = "${dk}_u1",
                uid = "u1",
                dateKey = dk,
                status = CloudMosqueMember.STATUS_PRESENT,
                confirmationStatus = "CONFIRMED",
                updatedAt = 1000L + day
            )
        }
        val (total, streak) = MosqueCloudRepository.computeExactStatsFromDailyCheckins(
            checkins = checkins,
            todayDateKey = "2026-12-21"
        )
        assertEquals(19, total)
        assertEquals(19, streak)
    }

    @Test
    fun pendingCheckinNotCountedAndExcusedPreservesStreak() {
        val checkins = listOf(
            CloudMosqueCheckin("2026-12-18_u1", "u1", "2026-12-18", CloudMosqueMember.STATUS_PRESENT, confirmationStatus = "CONFIRMED", updatedAt = 1L),
            CloudMosqueCheckin("2026-12-19_u1", "u1", "2026-12-19", CloudMosqueMember.STATUS_EXCUSED, confirmationStatus = "CONFIRMED", updatedAt = 2L),
            CloudMosqueCheckin("2026-12-20_u1", "u1", "2026-12-20", CloudMosqueMember.STATUS_PRESENT, confirmationStatus = "CONFIRMED", updatedAt = 3L),
            CloudMosqueCheckin("2026-12-21_u1", "u1", "2026-12-21", CloudMosqueMember.STATUS_PRESENT, confirmationStatus = "PENDING", updatedAt = 4L)
        )
        val (total, streak) = MosqueCloudRepository.computeExactStatsFromDailyCheckins(
            checkins = checkins,
            todayDateKey = "2026-12-21"
        )
        assertEquals(2, total)
        assertEquals(2, streak)
    }

    @Test
    fun profileNonOverlappingPriorDaysNeverDoubleCounts() {
        val attendances = (16..21).map { day ->
            val dk = "2026-12-${day.toString().padStart(2, '0')}"
            RijalulFajrAttendanceEntity(
                id = "u1_$dk",
                campaignId = "c1",
                childId = "u1",
                dateKey = dk,
                status = DawahRijalulFajrService.ATTENDANCE_PRESENT,
                updatedAt = 1000L + day
            )
        }
        val cloudTotal = 18
        val loggedCount = attendances.count { it.status == DawahRijalulFajrService.ATTENDANCE_PRESENT }
        val nonOverlappingPrior = (cloudTotal - loggedCount).coerceAtLeast(0)
        val child = RijalulFajrChildEntity(
            id = "u1",
            campaignId = "c1",
            childName = "আব্দুল্লাহ",
            ageYears = 20,
            guardianNameAndArea = "",
            guardianPhone = "",
            fajrBuddyName = "",
            goalDays = 40,
            priorCompletedDays = nonOverlappingPrior,
            createdAt = 1796256000000L
        )
        val progress = DawahRijalulFajrService.computeChildProgress(child, attendances, "2026-12-21")
        assertEquals(18, progress.totalPresentDays)
    }

    @Test
    fun effectiveCampaignDaysElapsedCountsInclusiveDhakaCalendarDays() {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US).apply {
            timeZone = com.iqra.deenlipi.config.BengaliFormat.dhakaTimeZone
        }
        val dec3Morning = sdf.parse("2026-12-03 10:00")!!.time
        val dec16Morning = sdf.parse("2026-12-16 09:00")!!.time
        val dec22Morning = sdf.parse("2026-12-22 08:00")!!.time

        val mosqueDec3 = com.iqra.deenlipi.services.CloudMosque(
            joinCode = "TEST01",
            name = "Test Mosque",
            district = "Dhaka",
            fajrJamaatTime = "৫:১৫",
            adminUid = "admin1",
            campaignDaysElapsed = 0,
            campaignTargetDays = 40,
            createdAt = dec3Morning
        )
        assertEquals(20, mosqueDec3.effectiveCampaignDaysElapsed(dec22Morning))

        val mosqueDec16 = mosqueDec3.copy(campaignDaysElapsed = 13, createdAt = dec16Morning)
        assertEquals(20, mosqueDec16.effectiveCampaignDaysElapsed(dec22Morning))

        val mosqueCreatedToday = mosqueDec3.copy(campaignDaysElapsed = 0, createdAt = dec22Morning)
        assertEquals(1, mosqueCreatedToday.effectiveCampaignDaysElapsed(dec22Morning))
    }
}
