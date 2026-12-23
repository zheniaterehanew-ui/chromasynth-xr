package com.apexspatial.chromasynthxr.model

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

enum class MusicalScale(val label: String, val rootMidi: Int, val intervals: IntArray) {
    PENTATONIC("Pentatonic", 57, intArrayOf(0, 3, 5, 7, 10, 12, 15, 17)),
    DORIAN("Dorian", 50, intArrayOf(0, 2, 3, 5, 7, 9, 10, 12)),
    PHRYGIAN("Phrygian", 52, intArrayOf(0, 1, 3, 5, 7, 8, 10, 12)),
    LYDIAN("Lydian", 53, intArrayOf(0, 2, 4, 6, 7, 9, 11, 12))
}

enum class TrackKind(val label: String, val shortLabel: String, val colorHex: Long) {
    KICK("Sub Kick", "KIK", 0xFFF43F5E),
    SNARE("Crisp Snare", "SNR", 0xFFF59E0B),
    BASS("Acid Bass", "BAS", 0xFF38BDF8),
    SYNTH("Halo Lead", "SYN", 0xFF2CE59B)
}

data class SynthPreset(
    val id: String,
    val name: String,
    val vibe: String,
    val bpm: Int,
    val scale: MusicalScale,
    val accentHex: Long,
    val kick: BooleanArray,
    val snare: BooleanArray,
    val bass: BooleanArray,
    val synth: BooleanArray,
    val melodyDegrees: IntArray
)

data class AcousticTelemetry(
    val activeVoices: Int,
    val stepEnergyPct: Int,
    val grooveDensityPct: Int,
    val fundamentalHz: Double,
    val stepDurationMs: Long
)

object SynthEngine {
    const val STEPS = 16

    private fun pat(bits: String): BooleanArray =
        BooleanArray(STEPS) { i -> bits.getOrNull(i) == 'x' }

    val PRESETS: List<SynthPreset> = listOf(
        SynthPreset(
            id = "cyberpunk",
            name = "Cyberpunk Pulse",
            vibe = "Neon Synthwave",
            bpm = 124,
            scale = MusicalScale.PHRYGIAN,
            accentHex = 0xFFF43F5E,
            kick = pat("x---x---x---x-x-"),
            snare = pat("----x-------x---"),
            bass = pat("x-xx--x-x-xx--x-"),
            synth = pat("x--x--x---x-x--x"),
            melodyDegrees = intArrayOf(0, 2, 3, 5, 4, 2, 1, 0, 5, 4, 3, 2, 6, 5, 3, 1)
        ),
        SynthPreset(
            id = "lofi",
            name = "Lo-Fi Nebula",
            vibe = "Warm Chillhop",
            bpm = 88,
            scale = MusicalScale.DORIAN,
            accentHex = 0xFF38BDF8,
            kick = pat("x-----x---x-----"),
            snare = pat("----x-------x--x"),
            bass = pat("x---x---x--x----"),
            synth = pat("x-x---x-x---x-x-"),
            melodyDegrees = intArrayOf(0, 2, 4, 6, 4, 3, 2, 1, 0, 4, 5, 6, 7, 5, 4, 2)
        ),
        SynthPreset(
            id = "deephouse",
            name = "Deep Orbit House",
            vibe = "Club 4-on-Floor",
            bpm = 122,
            scale = MusicalScale.PENTATONIC,
            accentHex = 0xFF2CE59B,
            kick = pat("x---x---x---x---"),
            snare = pat("----x-------x---"),
            bass = pat("--x---x---x--xx-"),
            synth = pat("--x-x--x--x-x---"),
            melodyDegrees = intArrayOf(0, 1, 3, 4, 2, 3, 5, 4, 0, 2, 4, 5, 7, 5, 3, 2)
        ),
        SynthPreset(
            id = "ambient",
            name = "Ambient Cosmos",
            vibe = "Ethereal Drift",
            bpm = 96,
            scale = MusicalScale.LYDIAN,
            accentHex = 0xFFF59E0B,
            kick = pat("x-------x-------"),
            snare = pat("--------x-------"),
            bass = pat("x-----x-----x---"),
            synth = pat("x--x-x--x--x-x--"),
            melodyDegrees = intArrayOf(0, 3, 4, 6, 7, 6, 4, 3, 1, 3, 5, 7, 6, 4, 2, 0)
        )
    )

    fun midiToHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69.0) / 12.0)

    fun noteHzForStep(scale: MusicalScale, degree: Int, octaveShift: Int = 0): Double {
        val idx = degree.coerceIn(0, scale.intervals.lastIndex)
        return midiToHz(scale.rootMidi + scale.intervals[idx] + octaveShift * 12)
    }

    fun stepDurationMs(bpm: Int): Long {
        val safeBpm = bpm.coerceIn(60, 180)
        return (60_000L / (safeBpm * 4L)).coerceAtLeast(80L)
    }

    fun computeTelemetry(
        step: Int,
        bpm: Int,
        scale: MusicalScale,
        kick: BooleanArray,
        snare: BooleanArray,
        bass: BooleanArray,
        synth: BooleanArray,
        melodyDegrees: IntArray
    ): AcousticTelemetry {
        val s = ((step % STEPS) + STEPS) % STEPS
        val voices = (if (kick[s]) 1 else 0) +
            (if (snare[s]) 1 else 0) +
            (if (bass[s]) 1 else 0) +
            (if (synth[s]) 1 else 0)

        val totalActive = (0 until STEPS).sumOf { i ->
            (if (kick[i]) 1 else 0) +
                (if (snare[i]) 1 else 0) +
                (if (bass[i]) 1 else 0) +
                (if (synth[i]) 1 else 0)
        }
        val densityPct = ((totalActive * 100.0) / (STEPS * 4.0)).toInt().coerceIn(0, 100)
        val energyPct = ((voices * 23) + (if (kick[s]) 8 else 0)).coerceIn(0, 100)
        val hz = noteHzForStep(scale, melodyDegrees[s], if (synth[s]) 1 else 0)

        return AcousticTelemetry(
            activeVoices = voices,
            stepEnergyPct = energyPct,
            grooveDensityPct = densityPct,
            fundamentalHz = hz,
            stepDurationMs = stepDurationMs(bpm)
        )
    }

    /**
     * Synthesizes a 16-bit mono PCM buffer for one step of the 4-track engine.
     * Pure Kotlin math — zero bundled audio assets required.
     */
    fun synthesizeStepPcm(
        kickOn: Boolean,
        snareOn: Boolean,
        bassOn: Boolean,
        synthOn: Boolean,
        bassHz: Double,
        synthHz: Double,
        sampleRate: Int = 22050,
        durationMs: Int = 115
    ): ShortArray {
        val samples = (sampleRate * durationMs) / 1000
        val out = ShortArray(samples)
        val rng = Random(42)

        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate.toDouble()
            var mix = 0.0

            if (kickOn) {
                val freq = 48.0 + 110.0 * exp(-t * 28.0)
                val env = exp(-t * 18.0)
                mix += sin(2.0 * PI * freq * t) * env * 0.55
            }
            if (snareOn) {
                val env = exp(-t * 24.0)
                val noise = (rng.nextDouble() * 2.0 - 1.0) * 0.35
                val body = sin(2.0 * PI * 195.0 * t) * 0.25
                mix += (noise + body) * env
            }
            if (bassOn) {
                val env = exp(-t * 9.0)
                val saw = sin(2.0 * PI * bassHz * t) + 0.35 * sin(4.0 * PI * bassHz * t)
                mix += saw * env * 0.32
            }
            if (synthOn) {
                val env = (1.0 - exp(-t * 90.0)) * exp(-t * 11.0)
                val tone = sin(2.0 * PI * synthHz * t) + 0.4 * sin(2.0 * PI * (synthHz * 1.5) * t)
                mix += tone * env * 0.34
            }

            val clamped = mix.coerceIn(-0.95, 0.95)
            out[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }
}

/**
 * Lightweight fail-safe Android AudioTrack wrapper so audio works live on PICO headsets
 * while never throwing on headless or muted emulators.
 */
class LiveAudioPlayer(private val sampleRate: Int = 22050) {
    private var track: AudioTrack? = null

    fun playPcm(pcm: ShortArray) {
        try {
            if (track == null) {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(pcm.size * 2)
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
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
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                track?.play()
            }
            track?.write(pcm, 0, pcm.size, AudioTrack.WRITE_NON_BLOCKING)
        } catch (_: Throwable) {
            // Safe no-op if emulator audio device is unavailable
        }
    }

    fun release() {
        try {
            track?.stop()
            track?.release()
        } catch (_: Throwable) {
            // ignore
        } finally {
            track = null
        }
    }
}
