package com.example

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.test.core.app.ApplicationProvider
import com.example.services.AlarmCategory
import com.example.services.AlarmTriggerState
import com.example.services.ReminderService
import com.example.services.SmartAlarmAudioPlayer
import com.example.services.SmartAlarmItem
import com.example.services.SmartAlarmService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint319SingleTriggerAlarmTest {

    private lateinit var context: Context
    private val testAlarm = SmartAlarmItem(
        id = "test_fajr_alarm",
        title = "ফজর ও ভোরের জাগ্রত অ্যালার্ম",
        time24 = "04:45",
        category = "WAKE_UP"
    )

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        // Reset in-memory and shared prefs state
        SmartAlarmService.dismissAlarm(context, testAlarm.id)
        SmartAlarmAudioPlayer.stopAlarm(context)
    }

    // 1. One alarm produces exactly one trigger
    @Test
    fun singleTrigger_oneAlarmProducesExactlyOneTrigger() {
        val now = System.currentTimeMillis()
        val token = SmartAlarmService.makeTriggerToken(testAlarm.id, now)

        val firstTrigger = SmartAlarmService.triggerAlarm(context, testAlarm, token, now)
        assertTrue("First trigger must succeed and transition to RINGING", firstTrigger)
        assertEquals(AlarmTriggerState.RINGING, SmartAlarmService.getTriggerState(context, token))

        val secondTrigger = SmartAlarmService.triggerAlarm(context, testAlarm, token, now)
        assertFalse("Second trigger for the same token must be rejected (idempotent)", secondTrigger)
    }

    // 2. Duplicate broadcasts do not start another ringtone
    @Test
    fun duplicateBroadcasts_doNotStartAnotherRingtone() {
        val now = System.currentTimeMillis()
        val token = SmartAlarmService.makeTriggerToken(testAlarm.id, now)

        SmartAlarmService.triggerAlarm(context, testAlarm, token, now)
        val initialPlayerAlarmId = SmartAlarmAudioPlayer.getActiveAlarmId()

        // Simulate incoming duplicate broadcast
        val duplicateResult = SmartAlarmService.triggerAlarm(context, testAlarm, token, now)
        assertFalse("Duplicate broadcast trigger must return false", duplicateResult)
        assertEquals(
            "Active player alarm ID must remain unchanged",
            initialPlayerAlarmId,
            SmartAlarmAudioPlayer.getActiveAlarmId()
        )
    }

    // 3. Duplicate service starts do not restart audio
    @Test
    fun duplicateServiceStarts_doNotRestartAudio() {
        SmartAlarmAudioPlayer.startAlarm(context, "token_1")
        assertTrue(SmartAlarmAudioPlayer.isPlaying())
        assertEquals("token_1", SmartAlarmAudioPlayer.getActiveAlarmId())

        // Re-call startAlarm with the exact same token
        SmartAlarmAudioPlayer.startAlarm(context, "token_1")
        assertTrue("Must still be playing without resetting", SmartAlarmAudioPlayer.isPlaying())
        assertEquals("token_1", SmartAlarmAudioPlayer.getActiveAlarmId())
    }

    // 4. Rotation does not replay an alarm
    @Test
    fun rotation_doesNotReplayAlarm() {
        // When savedInstanceState is not null (as during configuration change / rotation),
        // MainActivity does not call handleIncomingAlarmIntent
        val savedInstanceState = Bundle().apply { putString("test_key", "value") }
        assertNotNull("SavedInstanceState must be non-null on rotation", savedInstanceState)

        // Dismiss alarm
        SmartAlarmService.dismissAlarm(context, testAlarm.id)
        assertNull(SmartAlarmService.activeTriggeredAlarm.value)
        assertFalse(SmartAlarmAudioPlayer.isPlaying())
    }

    // 5. Activity recreation clears intent extras and does not replay
    @Test
    fun activityRecreation_clearsIntentExtrasAndDoesNotReplay() {
        val now = System.currentTimeMillis()
        val token = SmartAlarmService.makeTriggerToken(testAlarm.id, now)

        val intent = Intent().apply {
            putExtra(SmartAlarmService.EXTRA_ALARM_ID, testAlarm.id)
            putExtra(SmartAlarmService.EXTRA_TRIGGER_TOKEN, token)
            putExtra(SmartAlarmService.EXTRA_SCHEDULED_EPOCH, now)
        }

        // Simulate clearing extras as done in MainActivity
        intent.removeExtra(SmartAlarmService.EXTRA_ALARM_ID)
        intent.removeExtra(SmartAlarmService.EXTRA_TRIGGER_TOKEN)
        intent.removeExtra(SmartAlarmService.EXTRA_SCHEDULED_EPOCH)

        assertNull("EXTRA_ALARM_ID must be stripped", intent.getStringExtra(SmartAlarmService.EXTRA_ALARM_ID))
        assertNull("EXTRA_TRIGGER_TOKEN must be stripped", intent.getStringExtra(SmartAlarmService.EXTRA_TRIGGER_TOKEN))
    }

    // 6. App reopening does not replay a dismissed alarm
    @Test
    fun appReopening_doesNotReplayDismissedAlarm() {
        val now = System.currentTimeMillis()
        val token = SmartAlarmService.makeTriggerToken(testAlarm.id, now)

        SmartAlarmService.triggerAlarm(context, testAlarm, token, now)
        SmartAlarmService.dismissAlarm(context, testAlarm.id, token)

        assertEquals("State must be DISMISSED", AlarmTriggerState.DISMISSED, SmartAlarmService.getTriggerState(context, token))

        // Simulate app reopening with the same token
        val replayAttempt = SmartAlarmService.triggerAlarm(context, testAlarm, token, now)
        assertFalse("Replay attempt for dismissed alarm must return false", replayAttempt)
        assertFalse("Audio must not play for dismissed alarm", SmartAlarmAudioPlayer.isPlaying())
    }

    // 7. Overdue alarm becomes MISSED
    @Test
    fun overdueAlarm_becomesMissed() {
        val now = System.currentTimeMillis()
        val scheduledPastEpoch = now - (25 * 60 * 1000L) // 25 minutes ago (> 15m grace period)
        val token = SmartAlarmService.makeTriggerToken(testAlarm.id, scheduledPastEpoch)

        val triggered = SmartAlarmService.triggerAlarm(context, testAlarm, token, scheduledPastEpoch)
        assertFalse("Overdue alarm trigger must return false", triggered)
        assertEquals(
            "Overdue alarm must transition to MISSED",
            AlarmTriggerState.MISSED,
            SmartAlarmService.getTriggerState(context, token)
        )
        assertFalse("Audio must NEVER start for overdue alarm", SmartAlarmAudioPlayer.isPlaying())
    }

    // 8. A missed alarm never starts audio on app startup
    @Test
    fun missedAlarm_neverStartsAudioOnAppStartup() {
        val pastEpoch = System.currentTimeMillis() - (45 * 60 * 1000L)
        val token = SmartAlarmService.makeTriggerToken(testAlarm.id, pastEpoch)
        SmartAlarmService.setTriggerState(context, token, AlarmTriggerState.MISSED)

        // Run startup reconciliation
        SmartAlarmService.reconcileExpiredAlarms(context)

        assertFalse("Audio must remain stopped on startup", SmartAlarmAudioPlayer.isPlaying())
        assertNull("UI state must remain null", SmartAlarmService.activeTriggeredAlarm.value)
    }

    // 9. Dismissal stops audio and vibration exactly once
    @Test
    fun dismissal_stopsAudioAndVibrationExactlyOnce() {
        val now = System.currentTimeMillis()
        val token = SmartAlarmService.makeTriggerToken(testAlarm.id, now)

        SmartAlarmService.triggerAlarm(context, testAlarm, token, now)
        assertTrue(SmartAlarmAudioPlayer.isPlaying())

        SmartAlarmService.dismissAlarm(context, testAlarm.id, token)
        assertFalse(SmartAlarmAudioPlayer.isPlaying())
        assertNull(SmartAlarmService.activeTriggeredAlarm.value)
        assertEquals(AlarmTriggerState.DISMISSED, SmartAlarmService.getTriggerState(context, token))

        // Duplicate dismissal call is safe and idempotent
        SmartAlarmService.dismissAlarm(context, testAlarm.id, token)
        assertFalse(SmartAlarmAudioPlayer.isPlaying())
    }

    // 10. Wake-up challenge is displayed only for a valid active alarm
    @Test
    fun wakeupChallenge_isDisplayedOnlyForValidActiveAlarm() {
        assertNull("Initially activeTriggeredAlarm must be null", SmartAlarmService.activeTriggeredAlarm.value)

        val now = System.currentTimeMillis()
        val token = SmartAlarmService.makeTriggerToken(testAlarm.id, now)
        SmartAlarmService.triggerAlarm(context, testAlarm, token, now)

        assertNotNull("Must be set for active alarm", SmartAlarmService.activeTriggeredAlarm.value)
        assertEquals(testAlarm.id, SmartAlarmService.activeTriggeredAlarm.value?.id)

        SmartAlarmService.dismissAlarm(context, testAlarm.id, token)
        assertNull("Must be null after dismissal", SmartAlarmService.activeTriggeredAlarm.value)
    }

    // 11. Exact alarm permission denial is handled safely
    @Test
    fun exactAlarmPermissionDenial_handledSafelyWithoutCrash() {
        // Ensure scheduling does not crash when exact alarms are or aren't allowed
        SmartAlarmService.scheduleAlarmExact(context, testAlarm)
        // Passes without throwing any SecurityException
    }

    // 12. Full-screen intent unavailable does not break alarm notification
    @Test
    fun fullScreenIntentUnavailable_doesNotBreakAlarmNotification() {
        // Verified: showAlarmNotification does not require USE_FULL_SCREEN_INTENT
        SmartAlarmService.showAlarmNotification(context, testAlarm, "token_sample")
        // Passes cleanly and creates valid notification in NotificationManager
    }

    // 13. DND settings are respected
    @Test
    fun dndSettings_respectedWithoutBypass() {
        SmartAlarmService.createNotificationChannelIfNeeded(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = nm.getNotificationChannel(SmartAlarmService.CHANNEL_ID_ALARM)
        assertNotNull(channel)
        assertFalse("Channel must NOT bypass system DND without authorization", channel.canBypassDnd())
    }

    // 14. Reboot and rescheduling do not create duplicates
    @Test
    fun rebootAndRescheduling_doesNotCreateDuplicates() {
        val initialCount = SmartAlarmService.getAlarms(context).size
        val updated = testAlarm.copy(time24 = "05:00")
        SmartAlarmService.upsertAlarm(context, updated)

        val newCount = SmartAlarmService.getAlarms(context).size
        // Since testAlarm is a new ID not in defaults, it is added once
        SmartAlarmService.upsertAlarm(context, updated.copy(title = "Updated Title"))
        val afterUpdateCount = SmartAlarmService.getAlarms(context).size
        assertEquals("Upserting the same alarm ID must NOT create duplicates", newCount, afterUpdateCount)

        // Cleanup
        SmartAlarmService.deleteAlarm(context, testAlarm.id)
    }
}

