package com.example.services

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.util.Log

/**
 * Manages continuous alarm playback and vibration for Dinlipi Smart Wake-Up Alarms.
 * Plays looping alarm ringtone on the USAGE_ALARM stream and vibrates until dismissed.
 */
object SmartAlarmAudioPlayer {
    private const val TAG = "SmartAlarmAudioPlayer"
    private const val AUTO_STOP_DELAY_MS = 10 * 60 * 1000L // 10 minutes maximum alarm duration

    private val lock = Any()
    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var isPlaying = false
    private var activeAlarmId: String? = null

    private val handler = Handler(Looper.getMainLooper())
    private var autoStopRunnable: Runnable? = null

    fun isPlaying(): Boolean = synchronized(lock) { isPlaying }
    fun getActiveAlarmId(): String? = synchronized(lock) { activeAlarmId }

    fun startAlarm(context: Context, alarmId: String) {
        synchronized(lock) {
            val appContext = context.applicationContext

            if (isPlaying && activeAlarmId == alarmId) {
                Log.d(TAG, "Alarm $alarmId is already actively ringing")
                return
            }

            // Stop any existing playback first
            stopInternal(appContext)

            activeAlarmId = alarmId
            isPlaying = true

            // 1. Acquire WakeLock so CPU stays active during alarm
            runCatching {
                val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
                wakeLock = powerManager?.newWakeLock(
                    PowerManager.PARTIAL_WAKE_LOCK,
                    "dinlipi:SmartAlarmWakeLock"
                )?.apply {
                    setReferenceCounted(false)
                    acquire(AUTO_STOP_DELAY_MS)
                }
            }.onFailure { Log.w(TAG, "Could not acquire WakeLock: ${it.message}") }

            // 2. Start looping alarm audio
            runCatching {
                val alarmUri: Uri = RingtoneManager.getActualDefaultRingtoneUri(appContext, RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                    ?: Settings.System.DEFAULT_ALARM_ALERT_URI

                mediaPlayer = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    setDataSource(appContext, alarmUri)
                    isLooping = true
                    prepare()
                    start()
                }
                Log.i(TAG, "Smart alarm ringtone started for alarm: $alarmId")
            }.onFailure { err ->
                Log.e(TAG, "Failed to start MediaPlayer for alarm: ${err.message}", err)
                // Fallback attempt: system default notification/ringtone
                runCatching {
                    val fallbackUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    mediaPlayer = MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ALARM)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                        )
                        setDataSource(appContext, fallbackUri)
                        isLooping = true
                        prepare()
                        start()
                    }
                }
            }

            // 3. Start repeating vibration
            startVibration(appContext)

            // 4. Schedule automatic timeout (10 min safety)
            autoStopRunnable?.let { handler.removeCallbacks(it) }
            val runnable = Runnable {
                Log.i(TAG, "Auto-stopping alarm $alarmId after timeout")
                stopAlarm(appContext)
            }
            autoStopRunnable = runnable
            handler.postDelayed(runnable, AUTO_STOP_DELAY_MS)
        }
    }

    fun stopAlarm(context: Context) {
        synchronized(lock) {
            val appContext = context.applicationContext
            stopInternal(appContext)
            Log.i(TAG, "Smart alarm stopped and released")
        }
    }

    private fun stopInternal(context: Context) {
        autoStopRunnable?.let {
            handler.removeCallbacks(it)
            autoStopRunnable = null
        }

        runCatching {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.reset()
                it.release()
            }
        }.onFailure { Log.w(TAG, "Error releasing MediaPlayer: ${it.message}") }
        mediaPlayer = null

        stopVibration(context)

        runCatching {
            wakeLock?.let {
                if (it.isHeld) {
                    it.release()
                }
            }
        }.onFailure { Log.w(TAG, "Error releasing WakeLock: ${it.message}") }
        wakeLock = null

        isPlaying = false
        activeAlarmId = null
    }

    private fun startVibration(context: Context) {
        runCatching {
            val pattern = longArrayOf(0, 1000, 600, 1000, 600, 1000)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                val vibrator = vibratorManager?.defaultVibrator
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(pattern, 0)
                }
            }
        }.onFailure { Log.w(TAG, "Could not start vibration: ${it.message}") }
    }

    private fun stopVibration(context: Context) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.cancel()
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                vibrator?.cancel()
            }
        }.onFailure { Log.w(TAG, "Could not cancel vibration: ${it.message}") }
    }
}
