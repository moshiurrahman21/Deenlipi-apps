package com.iqra.deenlipi

import com.iqra.deenlipi.services.PrayerAutoSilentConfig
import com.iqra.deenlipi.services.PrayerAutoSilentService
import org.junit.Assert.assertEquals
import org.junit.Test

class MosqueAutoSilentSyncTest {

    @Test
    fun shiftTime24HandlesNormalAndMidnightRollover() {
        assertEquals("06:00", PrayerAutoSilentService.shiftTime24("06:10", -10))
        assertEquals("06:30", PrayerAutoSilentService.shiftTime24("06:10", 20))
        assertEquals("00:10", PrayerAutoSilentService.shiftTime24("23:55", 15))
        assertEquals("23:55", PrayerAutoSilentService.shiftTime24("00:05", -10))
    }

    @Test
    fun syncedModeUsesIndividualPerWaqtPreAndPostBuffers() {
        val cfg = PrayerAutoSilentConfig(
            enabled = true,
            syncWithMosque = true,
            fajrBeforeMin = 10,
            fajrAfterMin = 20,
            asrBeforeMin = 5,
            asrAfterMin = 15,
            maghribBeforeMin = 3,
            maghribAfterMin = 12
        )
        assertEquals(Triple("06:00", "06:30", 30), cfg.effectiveWindowFor("fajr", "06:10"))
        assertEquals(Triple("16:10", "16:30", 20), cfg.effectiveWindowFor("asr", "16:15"))
        assertEquals(Triple("17:42", "17:57", 15), cfg.effectiveWindowFor("maghrib", "17:45"))
    }

    @Test
    fun personalModeIgnoresMosqueJamaatSchedule() {
        val cfg = PrayerAutoSilentConfig(
            enabled = true,
            syncWithMosque = false,
            asrJamaat24 = "16:00",
            asrEnd24 = "16:25",
            asrBeforeMin = 5,
            asrAfterMin = 15
        )
        assertEquals(Triple("16:00", "16:25", 25), cfg.effectiveWindowFor("asr", "16:45"))
    }

    @Test
    fun imamAsrUpdateShiftsSyncedUsersWindowPreservingBuffers() {
        val cfg = PrayerAutoSilentConfig(
            enabled = true,
            syncWithMosque = true,
            asrBeforeMin = 5,
            asrAfterMin = 15
        )
        val beforeUpdate = cfg.effectiveWindowFor("asr", "16:00")
        val afterUpdate = cfg.effectiveWindowFor("asr", "16:15")
        assertEquals(Triple("15:55", "16:15", 20), beforeUpdate)
        assertEquals(Triple("16:10", "16:30", 20), afterUpdate)
    }
}
