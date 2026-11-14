package com.example.services

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import java.util.Locale

object AppSoundFeedbackService {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var textToSpeech: TextToSpeech? = null
    private var isTtsInitialized = false
    private var isTtsInitializing = false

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

        // 3. Spoken "আলহামদুলিল্লাহ" Voice
        if (spokenAlhamdulillahEnabled) {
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
        runCatching {
            if (textToSpeech == null) {
                initTts(context)
            }
            val tts = textToSpeech
            if (tts != null && isTtsInitialized) {
                tts.speak("আলহামদুলিল্লাহ", TextToSpeech.QUEUE_FLUSH, null, "DINLIPI_ALHAMDULILLAH")
            }
        }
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

