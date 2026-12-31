package com.iqra.deenlipi.services

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import java.util.Locale
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

enum class BreathingCuePhase {
    INHALE_START,
    HOLD_START,
    EXHALE_START,
    CYCLE_COMPLETE
}

object AppSoundFeedbackService {

    private const val QUIZ_SOUND_PREFS = "deenlipi_quiz_audio_prefs"
    private const val KEY_QUIZ_SOUND_ENABLED = "quiz_sound_enabled"
    private val mainHandler = Handler(Looper.getMainLooper())
    private var textToSpeech: TextToSpeech? = null
    private var isTtsInitialized = false
    private var isTtsInitializing = false
    private var quizVoicePlayer: MediaPlayer? = null

    fun isQuizSoundEnabled(context: Context): Boolean = runCatching {
        context.getSharedPreferences(QUIZ_SOUND_PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_QUIZ_SOUND_ENABLED, true)
    }.getOrDefault(true)

    fun setQuizSoundEnabled(context: Context, enabled: Boolean) {
        runCatching {
            context.getSharedPreferences(QUIZ_SOUND_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_QUIZ_SOUND_ENABLED, enabled)
                .apply()
            if (!enabled) {
                quizVoicePlayer?.let {
                    if (it.isPlaying) it.stop()
                    it.release()
                }
                quizVoicePlayer = null
                textToSpeech?.stop()
            }
        }
    }

    private fun isRingerNormal(context: Context): Boolean {
        return runCatching {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            audioManager?.ringerMode == AudioManager.RINGER_MODE_NORMAL
        }.getOrDefault(true)
    }

    private fun getVibrator(context: Context): Vibrator? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }.getOrNull()
    }

    /**
     * Initializes Android Text-to-Speech gracefully for Bengali ("আলহামদুলিল্লাহ").
     */
    fun initTts(context: Context) {
        if (textToSpeech != null || isTtsInitializing) return
        isTtsInitializing = true
        runCatching {
            val appContext = context.applicationContext
            textToSpeech = TextToSpeech(appContext) { status ->
                isTtsInitializing = false
                if (status == TextToSpeech.SUCCESS) {
                    val tts = textToSpeech ?: return@TextToSpeech
                    val bnLocale = Locale.forLanguageTag("bn-BD")
                    val available = tts.isLanguageAvailable(bnLocale)
                    if (available >= TextToSpeech.LANG_AVAILABLE) {
                        tts.language = bnLocale
                    } else {
                        val genericBn = Locale.forLanguageTag("bn")
                        if (tts.isLanguageAvailable(genericBn) >= TextToSpeech.LANG_AVAILABLE) {
                            tts.language = genericBn
                        }
                    }
                    tts.setPitch(1.05f)
                    tts.setSpeechRate(0.95f)
                    isTtsInitialized = true
                }
            }
        }
    }

    /**
     * Gentle tone for general task completion (Daily Goals, Lesson Finish, Focus Session, 3 Quls, Routine).
     */
    fun playTaskCompletionSound(context: Context, enabled: Boolean = true) {
        if (!enabled || !isRingerNormal(context)) return
        runCatching {
            val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 65)
            tone.startTone(ToneGenerator.TONE_PROP_ACK, 260)
            mainHandler.postDelayed({
                runCatching { tone.release() }
            }, 380L)
        }
    }

    /**
     * Affirmative feedback for correct quiz responses.
     */
    fun playQuizCorrect(
        context: Context,
        soundEnabled: Boolean = true,
        hapticEnabled: Boolean = true,
        spokenAlhamdulillahEnabled: Boolean = true
    ) {
        // 1. Sound Feedback
        if (soundEnabled && isRingerNormal(context)) {
            runCatching {
                val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 70)
                tone.startTone(ToneGenerator.TONE_PROP_ACK, 220)
                mainHandler.postDelayed({
                    runCatching { tone.release() }
                }, 350L)
            }
        }

        // 2. Haptic Feedback
        if (hapticEnabled) {
            performVibration(context, longArrayOf(0, 35))
        }

        // 3. Spoken "আলহামদুলিল্লাহ" Voice (respects soundEnabled & ringer mode)
        if (soundEnabled && spokenAlhamdulillahEnabled && isRingerNormal(context)) {
            speakAlhamdulillah(context)
        }
    }

    /**
     * Polite, gentle feedback for incorrect quiz responses (never harsh).
     */
    fun playQuizIncorrect(
        context: Context,
        soundEnabled: Boolean = true,
        hapticEnabled: Boolean = true
    ) {
        // 1. Gentle low-frequency tone
        if (soundEnabled && isRingerNormal(context)) {
            runCatching {
                val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 50)
                tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 160)
                mainHandler.postDelayed({
                    runCatching { tone.release() }
                }, 280L)
            }
        }

        // 2. Subtle double-tap vibration
        if (hapticEnabled) {
            performVibration(context, longArrayOf(0, 25, 40, 25))
        }
    }

    /**
     * Tactile tap feedback for 0/3 counters or tasbih clicks.
     */
    fun performHapticTap(context: Context, enabled: Boolean = true) {
        if (!enabled) return
        performVibration(context, longArrayOf(0, 20))
    }

    private fun performVibration(context: Context, pattern: LongArray) {
        runCatching {
            val vibrator = getVibrator(context) ?: return
            if (!vibrator.hasVibrator()) return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (pattern.size == 2) {
                    vibrator.vibrate(VibrationEffect.createOneShot(pattern[1], VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
                }
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, -1)
            }
        }
    }

    private fun speakAlhamdulillah(context: Context) {
        val playedBundled = runCatching {
            val afd = context.assets.openFd("tasbih_audio/alhamdulillah.mp3")
            runCatching {
                quizVoicePlayer?.let { prev ->
                    if (prev.isPlaying) prev.stop()
                    prev.release()
                }
            }
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnCompletionListener { finished ->
                    runCatching { finished.release() }
                    if (quizVoicePlayer === finished) quizVoicePlayer = null
                }
                setOnErrorListener { errored, _, _ ->
                    runCatching { errored.release() }
                    if (quizVoicePlayer === errored) quizVoicePlayer = null
                    true
                }
                prepare()
                start()
            }
            quizVoicePlayer = mp
            true
        }.getOrDefault(false)
        if (playedBundled) return

        runCatching {
            if (textToSpeech == null) {
                initTts(context)
            }
            val tts = textToSpeech
            if (tts != null && isTtsInitialized) {
                tts.speak("আলহামদুলিল্লাহ", TextToSpeech.QUEUE_FLUSH, null, "DEENLIPI_ALHAMDULILLAH")
            }
        }
    }

    /**
     * Plays a calm, soothing chime via PCM AudioTrack at 4-7-8 breathing phase transitions:
     * 0s (Inhale), 4s (Hold), 11s (Exhale), and 19s (8s End / Cycle Complete).
     */
    fun playBreathingPhaseCue(
        context: Context,
        phase: BreathingCuePhase,
        enabled: Boolean = true
    ) {
        if (!enabled || !isRingerNormal(context)) return
        thread(isDaemon = true) {
            runCatching {
                when (phase) {
                    BreathingCuePhase.INHALE_START -> playSoftTone(startHz = 396.0, endHz = 528.0, durationMs = 300, amplitude = 0.24)
                    BreathingCuePhase.HOLD_START -> playSoftTone(startHz = 528.0, endHz = 528.0, durationMs = 240, amplitude = 0.22)
                    BreathingCuePhase.EXHALE_START -> playSoftTone(startHz = 440.0, endHz = 330.0, durationMs = 340, amplitude = 0.22)
                    BreathingCuePhase.CYCLE_COMPLETE -> {
                        playSoftTone(startHz = 528.0, endHz = 528.0, durationMs = 160, amplitude = 0.22)
                        Thread.sleep(60)
                        playSoftTone(startHz = 660.0, endHz = 660.0, durationMs = 240, amplitude = 0.25)
                    }
                }
            }
        }
    }

    private fun playSoftTone(
        startHz: Double,
        endHz: Double,
        durationMs: Int,
        amplitude: Double
    ) {
        val sampleRate = 22050
        val totalSamples = (sampleRate * durationMs) / 1000
        if (totalSamples <= 0) return

        val pcm = ShortArray(totalSamples)
        var phaseRad = 0.0
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / totalSamples
            val freq = startHz + (endHz - startHz) * t
            phaseRad += 2.0 * PI * freq / sampleRate
            // Smooth Hann-like envelope avoids speaker clicks
            val envelope = sin(PI * t).pow(0.7)
            val sampleVal = (sin(phaseRad) * 0.8 + sin(phaseRad * 2.0) * 0.15) * envelope * amplitude
            pcm[i] = (sampleVal * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(totalSamples * 2)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        runCatching {
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 40L)
            track.stop()
        }
        runCatching { track.release() }
    }

    /**
     * Clean shutdown of resources.
     */
    fun shutdown() {
        runCatching {
            textToSpeech?.stop()
            textToSpeech?.shutdown()
            textToSpeech = null
            isTtsInitialized = false
            isTtsInitializing = false
        }
    }
}

