package com.zenfish.app.data.audio

import com.zenfish.app.domain.model.AmbientSound
import com.zenfish.app.domain.model.SoundTimbre
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WaveformSynthesizerTest {

    @Test
    fun `all timbres and special cues synthesize non-silent bounded PCM buffers`() {
        val bank = WaveformSynthesizer.buildTimbreBank()
        assertEquals(SoundTimbre.entries.size, bank.size)

        bank.values.forEach { buffer ->
            assertTrue(buffer.isNotEmpty())
            val peak = buffer.maxOf { abs(it.toInt()) }
            assertTrue("Expected audible peak but got $peak", peak > 1_000)
        }

        assertTrue(WaveformSynthesizer.synthesizeGoalBell().isNotEmpty())
        assertTrue(WaveformSynthesizer.synthesizeFortuneRattle().isNotEmpty())
        assertTrue(WaveformSynthesizer.synthesizeCritSparkle().isNotEmpty())
    }

    @Test
    fun `software mixer blends polyphonic voices and ambient safely`() {
        val mixer = SoftwareAudioMixer()
        assertFalse(mixer.hasActiveOutput())

        val hit = WaveformSynthesizer.synthesizeTimbre(SoundTimbre.TEMPLE_WOOD)
        repeat(8) { mixer.enqueueVoice(hit, gain = 1.0f) }
        mixer.configureAmbient(AmbientSound.GENTLE_RAIN, volume = 0.8f)

        assertTrue(mixer.hasActiveOutput())
        val output = ShortArray(512)
        mixer.mixFrames(output)
        assertTrue(output.any { it != 0.toShort() })
    }
}
