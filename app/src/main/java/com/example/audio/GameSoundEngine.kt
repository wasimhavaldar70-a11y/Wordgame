package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

/**
 * Custom polyphonic arcade-puzzle sound synthesizer for Word Hunt.
 * Blends warm kalimba/marimba transients, shimmering bell overtones, liquid bubble pitch-bends,
 * escalating streak harmonics, and lush celebratory fanfares for addictive replayable feel.
 */
class GameSoundEngine(private val context: Context) {

    @Volatile var soundEnabled: Boolean = true
    @Volatile var hapticsEnabled: Boolean = true

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 44100

    // Lush 10-note Major-9th pentatonic sparkle scale for hypnotic ascending letter glides
    private val kalimbaScaleHz = doubleArrayOf(
        523.25, // C5
        587.33, // D5
        659.25, // E5
        783.99, // G5
        880.00, // A5
        987.77, // B5 (dreamy Major 7th shimmer)
        1046.50, // C6
        1174.66, // D6
        1318.51, // E6
        1567.98  // G6
    )

    private enum class Timbre {
        KALIMBA,    // Warm woody pop attack + pure mellow decay
        BELL,       // Sparkling crystal overtones (1x, 2x, 3x, 4.2x bell shimmer)
        BUBBLE,     // Rising liquid pitch-sweep pop
        FANFARE,    // Rich warm polyphonic brass/marimba blend
        WOODBLOCK   // Crisp short percussive click
    }

    private data class Voice(
        val startMs: Int,
        val durationMs: Int,
        val startHz: Double,
        val endHz: Double = startHz,
        val volume: Float = 0.30f,
        val timbre: Timbre = Timbre.KALIMBA
    )

    /**
     * Tactile kalimba pluck + micro-bubble pop as the finger glides across each letter.
     */
    fun playLetterSelect(stepIndex: Int) {
        triggerHaptic(10L, 55)
        if (!soundEnabled) return
        val freq = kalimbaScaleHz[stepIndex.coerceIn(0, kalimbaScaleHz.lastIndex)]
        playPolyphonicAsync(
            listOf(
                Voice(0, 75, freq, freq * 1.015, 0.28f, Timbre.KALIMBA),
                Voice(0, 45, freq * 2.0, freq * 2.0, 0.08f, Timbre.BELL)
            )
        )
    }

    /**
     * Addictive liquid bubble-pop + escalating streak harmonic chord sweep!
     * Pitches higher with each consecutive word found so streaks feel exhilarating.
     */
    fun playWordFound(streak: Int) {
        triggerHaptic(32L, 145)
        if (!soundEnabled) return
        val semitoneShift = (streak - 1).coerceIn(0, 6)
        val pitchFactor = 2.0.pow(semitoneShift / 12.0)

        val voices = mutableListOf(
            // Juicy upward bubble-pop lead-in
            Voice(0, 55, 360.0 * pitchFactor, 760.0 * pitchFactor, 0.24f, Timbre.BUBBLE),
            // Lush major triad harp/kalimba ripple
            Voice(30, 170, 523.25 * pitchFactor, 523.25 * pitchFactor, 0.28f, Timbre.KALIMBA),
            Voice(75, 190, 659.25 * pitchFactor, 659.25 * pitchFactor, 0.28f, Timbre.KALIMBA),
            Voice(120, 250, 783.99 * pitchFactor, 783.99 * pitchFactor, 0.30f, Timbre.BELL),
            Voice(165, 320, 1046.50 * pitchFactor, 1046.50 * pitchFactor, 0.26f, Timbre.BELL)
        )
        // Extra high sparkle chime on 2x+ streaks!
        if (streak >= 2) {
            voices.add(Voice(210, 340, 1318.51 * pitchFactor, 1318.51 * pitchFactor, 0.22f, Timbre.BELL))
        }
        if (streak >= 4) {
            voices.add(Voice(250, 380, 1567.98 * pitchFactor, 1567.98 * pitchFactor, 0.22f, Timbre.BELL))
        }
        playPolyphonicAsync(voices)
    }

    /**
     * Unique fairy-wand crystal shimmer when the player clicks a Hint button.
     */
    fun playHintActivate() {
        triggerHaptic(28L, 125)
        if (!soundEnabled) return
        playPolyphonicAsync(
            listOf(
                Voice(0, 130, 620.0, 1480.0, 0.20f, Timbre.BUBBLE),
                Voice(65, 220, 1174.66, 1174.66, 0.26f, Timbre.BELL),
                Voice(125, 280, 1567.98, 1567.98, 0.28f, Timbre.BELL),
                Voice(185, 340, 2093.00, 2093.00, 0.20f, Timbre.BELL)
            )
        )
    }

    /**
     * Cascading celestial glockenspiel wind-chime for Golden Words, Secret Words & Magic Letters!
     */
    fun playGoldenOrMagicSparkle() {
        triggerHaptic(48L, 185)
        if (!soundEnabled) return
        val cascade = doubleArrayOf(783.99, 987.77, 1174.66, 1318.51, 1567.98, 2093.00)
        val voices = cascade.mapIndexed { idx, hz ->
            Voice(
                startMs = idx * 45,
                durationMs = 260 + idx * 35,
                startHz = hz,
                endHz = hz,
                volume = 0.24f,
                timbre = Timbre.BELL
            )
        }
        playPolyphonicAsync(voices)
    }

    /**
     * Soft playful rubbery marimba bloop on an invalid swipe (gentle, never harsh).
     */
    fun playInvalidWord() {
        triggerHaptic(22L, 80)
        if (!soundEnabled) return
        playPolyphonicAsync(
            listOf(
                Voice(0, 95, 290.0, 215.0, 0.22f, Timbre.BUBBLE),
                Voice(80, 130, 210.0, 165.0, 0.20f, Timbre.KALIMBA)
            )
        )
    }

    /**
     * Crisp bright metallic double-clink like real arcade gold coins!
     */
    fun playCoinReward() {
        triggerHaptic(18L, 100)
        if (!soundEnabled) return
        playPolyphonicAsync(
            listOf(
                Voice(0, 110, 1975.53, 1975.53, 0.24f, Timbre.BELL),   // B6
                Voice(70, 280, 2637.02, 2637.02, 0.26f, Timbre.BELL),  // E7
                Voice(70, 200, 1318.51, 1318.51, 0.14f, Timbre.KALIMBA)
            )
        )
    }

    /**
     * Anticipation sparkle roll resolving into a joyful golden treasure chord!
     */
    fun playChestOpen() {
        triggerHaptic(60L, 210)
        if (!soundEnabled) return
        playPolyphonicAsync(
            listOf(
                Voice(0, 90, 523.25, 523.25, 0.22f, Timbre.KALIMBA),
                Voice(65, 90, 659.25, 659.25, 0.24f, Timbre.KALIMBA),
                Voice(130, 90, 783.99, 783.99, 0.26f, Timbre.KALIMBA),
                Voice(195, 110, 1046.50, 1046.50, 0.28f, Timbre.BELL),
                // Treasure burst chord
                Voice(280, 480, 523.25, 523.25, 0.24f, Timbre.FANFARE),
                Voice(280, 480, 659.25, 659.25, 0.22f, Timbre.FANFARE),
                Voice(280, 480, 783.99, 783.99, 0.24f, Timbre.FANFARE),
                Voice(290, 520, 1318.51, 1318.51, 0.26f, Timbre.BELL),
                Voice(340, 520, 1567.98, 1567.98, 0.22f, Timbre.BELL)
            )
        )
    }

    /**
     * Euphoric polyphonic arcade victory fanfare with sparkling bell cascade!
     */
    fun playLevelVictory() {
        triggerHaptic(80L, 220)
        if (!soundEnabled) return
        playPolyphonicAsync(
            listOf(
                // Bouncy fanfare melody: C5 - E5 - G5 - C6!
                Voice(0, 130, 523.25, 523.25, 0.28f, Timbre.FANFARE),
                Voice(105, 130, 659.25, 659.25, 0.28f, Timbre.FANFARE),
                Voice(210, 130, 783.99, 783.99, 0.30f, Timbre.FANFARE),
                // Triumphant final C-major-9 polyphonic chord
                Voice(320, 560, 523.25, 523.25, 0.24f, Timbre.FANFARE),
                Voice(320, 560, 659.25, 659.25, 0.22f, Timbre.FANFARE),
                Voice(320, 560, 783.99, 783.99, 0.24f, Timbre.FANFARE),
                Voice(320, 600, 1046.50, 1046.50, 0.28f, Timbre.BELL),
                // Shimmering fairy bell tail
                Voice(410, 440, 1318.51, 1318.51, 0.20f, Timbre.BELL),
                Voice(480, 460, 1567.98, 1567.98, 0.22f, Timbre.BELL)
            )
        )
    }

    /**
     * Crisp woodblock countdown tick during final 10 seconds of timed Word Rush challenges.
     */
    fun playTimerTick(urgent: Boolean = false) {
        if (!soundEnabled) return
        val hz = if (urgent) 1180.0 else 880.0
        playPolyphonicAsync(
            listOf(Voice(0, 45, hz, hz * 0.92, if (urgent) 0.24f else 0.16f, Timbre.WOODBLOCK))
        )
    }

    /**
     * Gentle empathetic descending chord when timer runs out.
     */
    fun playLevelFailure() {
        triggerHaptic(65L, 150)
        if (!soundEnabled) return
        playPolyphonicAsync(
            listOf(
                Voice(0, 160, 440.00, 440.00, 0.25f, Timbre.KALIMBA),
                Voice(140, 160, 392.00, 392.00, 0.24f, Timbre.KALIMBA),
                Voice(280, 290, 329.63, 311.13, 0.25f, Timbre.KALIMBA)
            )
        )
    }

    private fun playPolyphonicAsync(voices: List<Voice>) {
        scope.launch {
            try {
                val totalDurationMs = voices.maxOfOrNull { it.startMs + it.durationMs } ?: return@launch
                val totalSamples = (sampleRate * totalDurationMs) / 1000
                if (totalSamples <= 0) return@launch

                val mix = FloatArray(totalSamples)

                for (voice in voices) {
                    val startSample = (sampleRate * voice.startMs) / 1000
                    val count = (sampleRate * voice.durationMs) / 1000
                    if (count <= 0) continue

                    var phase = 0.0
                    for (i in 0 until count) {
                        val idx = startSample + i
                        if (idx >= totalSamples) break

                        val progress = i.toDouble() / count.toDouble()
                        val freq = voice.startHz + (voice.endHz - voice.startHz) * progress
                        phase += (2.0 * PI * freq) / sampleRate

                        val sampleVal = when (voice.timbre) {
                            Timbre.KALIMBA -> {
                                val attack = minOf(1.0, i / 70.0)
                                val decay = exp(-5.2 * progress)
                                // Warm woody fundamental + soft octave + subtle mallet click
                                val click = if (i < 90) sin(phase * 4.5) * exp(-i / 24.0) * 0.35 else 0.0
                                (sin(phase) + 0.22 * sin(phase * 2.0) + click) * attack * decay
                            }
                            Timbre.BELL -> {
                                val attack = minOf(1.0, i / 45.0)
                                val decay = exp(-4.0 * progress)
                                // Shimmering crystalline bell partials
                                val body = sin(phase) +
                                    0.35 * sin(phase * 2.0) * exp(-2.0 * progress) +
                                    0.18 * sin(phase * 3.01) * exp(-3.5 * progress) +
                                    0.10 * sin(phase * 4.24) * exp(-5.0 * progress)
                                body * attack * decay
                            }
                            Timbre.BUBBLE -> {
                                val attack = minOf(1.0, i / 40.0)
                                val decay = exp(-4.5 * progress)
                                sin(phase) * attack * decay
                            }
                            Timbre.FANFARE -> {
                                val attack = minOf(1.0, i / 140.0)
                                val decay = exp(-2.6 * progress)
                                val rich = sin(phase) +
                                    0.38 * sin(phase * 2.0) +
                                    0.18 * sin(phase * 3.0) +
                                    0.08 * sin(phase * 4.0)
                                rich * attack * decay * 0.72
                            }
                            Timbre.WOODBLOCK -> {
                                val attack = minOf(1.0, i / 18.0)
                                val decay = exp(-11.0 * progress)
                                (sin(phase) + 0.4 * sin(phase * 2.75)) * attack * decay
                            }
                        }

                        mix[idx] += (sampleVal * voice.volume).toFloat()
                    }
                }

                // Soft-clip limiter so polyphonic chords stay lush, warm, and never distort
                val pcm = ShortArray(totalSamples) { i ->
                    val clamped = mix[i].coerceIn(-0.95f, 0.95f)
                    (clamped * Short.MAX_VALUE).toInt().toShort()
                }

                val byteCount = pcm.size * 2
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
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
                    .setBufferSizeInBytes(maxOf(byteCount, minBuf))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                Thread.sleep(totalDurationMs.toLong() + 80L)
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // Gracefully ignore audio errors on headless/test environments
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun triggerHaptic(durationMs: Long, amplitude: Int) {
        if (!hapticsEnabled) return
        try {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
                } else {
                    vibrator.vibrate(durationMs)
                }
            }
        } catch (_: Throwable) {
            // Safe fallback
        }
    }
}
