package com.iqra.deenlipi.services

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates and plays a gentle, realistic soft paper page-turn rustle sound (~185ms)
 * for the Hafezi 15-Line Quran Mushaf reader — 100% offline, zero asset bloat,
 * non-blocking, and toggleable by the user.
 */
object HafeziPageTurnSound {

    private const val PREFS_NAME = "deenlipi_hafezi_pdf_prefs"
    private const val KEY_PAGE_SOUND_ENABLED = "page_turn_sound_enabled"
    private const val SAMPLE_RATE = 22_050

    @Volatile
    private var cachedPcm: ShortArray? = null

    fun isSoundEnabled(context: Context): Boolean {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_PAGE_SOUND_ENABLED, true)
    }

    fun setSoundEnabled(context: Context, enabled: Boolean) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PAGE_SOUND_ENABLED, enabled)
            .apply()
    }

    /**
     * Synthesizes a smooth, airy, soft Mushaf paper-leaf rustle using band-shaped
     * filtered noise with a realistic two-stage lift-and-settle envelope.
     */
    internal fun synthesizeSoftPaperTurnPcm(): ShortArray {
        cachedPcm?.let { return it }
        val durationSec = 0.19
        val totalSamples = (SAMPLE_RATE * durationSec).toInt()
        val pcm = ShortArray(totalSamples)
        val rng = Random(42_015)

        // Two-pole gentle low-pass + high-pass state to shape warm soft paper rustle (400Hz..2600Hz)
        var lp1 = 0.0
        var lp2 = 0.0
        var hpPrevIn = 0.0
        var hpPrevOut = 0.0

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / totalSamples.toDouble()
            // Smooth lift-swoosh-settle envelope (gentle fade in, airy peak around t=0.42, soft tail)
            val liftEnvelope = sin(PI * t)
            val swooshBump = 0.65 + 0.35 * exp(-((t - 0.38) * (t - 0.38)) / 0.045)
            val settleBump = 0.25 * exp(-((t - 0.78) * (t - 0.78)) / 0.018)
            val env = (liftEnvelope * swooshBump + settleBump * sin(PI * t)).coerceIn(0.0, 1.0)

            val white = rng.nextDouble(-1.0, 1.0)
            // Dynamic low-pass cutoff sweeps gently like a curling paper sheet
            val lpAlpha = 0.16 + 0.14 * sin(PI * t)
            lp1 += lpAlpha * (white - lp1)
            lp2 += lpAlpha * (lp1 - lp2)

            // Subtle high-pass to eliminate low muddy rumble
            val hpAlpha = 0.88
            val hp = hpAlpha * (hpPrevOut + lp2 - hpPrevIn)
            hpPrevIn = lp2
            hpPrevOut = hp

            // Gentle, non-intrusive volume (~26% peak) so it feels soothing like turning real paper
            val sample = (hp * env * 0.42 * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            pcm[i] = sample.toShort()
        }
        cachedPcm = pcm
        return pcm
    }

    fun playSoftPageTurn(context: Context) {
        if (!isSoundEnabled(context)) return
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val pcm = synthesizeSoftPaperTurnPcm()
                val byteLen = pcm.size * 2
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val format = AudioFormat.Builder()
                    .setSampleRate(SAMPLE_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
                val track = AudioTrack.Builder()
                    .setAudioAttributes(attrs)
                    .setAudioFormat(format)
                    .setBufferSizeInBytes(byteLen)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.setVolume(0.55f)
                track.play()
                // Release cleanly once the ~190ms sound finishes
                kotlinx.coroutines.delay(240L)
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }
}
