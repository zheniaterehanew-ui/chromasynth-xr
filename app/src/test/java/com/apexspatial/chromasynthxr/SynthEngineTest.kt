package com.apexspatial.chromasynthxr

import com.apexspatial.chromasynthxr.model.MusicalScale
import com.apexspatial.chromasynthxr.model.SynthEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SynthEngineTest {
    @Test
    fun midiA4Is440Hz() {
        assertEquals(440.0, SynthEngine.midiToHz(69), 0.001)
        assertEquals(220.0, SynthEngine.midiToHz(57), 0.001)
    }

    @Test
    fun allFourPresetsHaveValid16StepPatterns() {
        assertEquals(4, SynthEngine.PRESETS.size)
        SynthEngine.PRESETS.forEach { preset ->
            assertEquals(16, preset.kick.size)
            assertEquals(16, preset.snare.size)
            assertEquals(16, preset.bass.size)
            assertEquals(16, preset.synth.size)
            assertEquals(16, preset.melodyDegrees.size)
            assertTrue("Preset ${preset.name} should have active kick steps", preset.kick.any { it })
        }
    }

    @Test
    fun pcmSynthesizerProducesNonZeroBoundedSignal() {
        val pcm = SynthEngine.synthesizeStepPcm(
            kickOn = true,
            snareOn = true,
            bassOn = true,
            synthOn = true,
            bassHz = SynthEngine.noteHzForStep(MusicalScale.PHRYGIAN, 0, -1),
            synthHz = SynthEngine.noteHzForStep(MusicalScale.PHRYGIAN, 3, 1)
        )
        assertTrue(pcm.size > 1500)
        assertTrue(pcm.any { it != 0.toShort() })
    }

    @Test
    fun telemetryCalculatesVoicesAndStepDuration() {
        val p = SynthEngine.PRESETS[0]
        val tel = SynthEngine.computeTelemetry(0, 120, p.scale, p.kick, p.snare, p.bass, p.synth, p.melodyDegrees)
        assertEquals(125L, tel.stepDurationMs)
        assertTrue(tel.activeVoices in 1..4)
        assertTrue(tel.grooveDensityPct in 1..100)
    }
}
