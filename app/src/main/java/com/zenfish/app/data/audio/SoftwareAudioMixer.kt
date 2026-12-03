package com.zenfish.app.data.audio

import com.zenfish.app.domain.model.AmbientSound
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Pure Kotlin software audio mixer blending polyphonic tap voices with continuous
 * procedural ambient soundscapes using soft-limiting to prevent clipping.
 */
class SoftwareAudioMixer(
    private val sampleRate: Int = WaveformSynthesizer.SAMPLE_RATE
) {

    private data class ActiveVoice(
        val buffer: ShortArray,
        var cursor: Int = 0,
        val gain: Float = 1f
    )

    private val lock = Any()
    private val activeVoices = mutableListOf<ActiveVoice>()

    @Volatile
    private var ambientSound: AmbientSound = AmbientSound.NONE

    @Volatile
    private var ambientVolume: Float = 0.45f

    private var pinkB0 = 0.0
    private var pinkB1 = 0.0
    private var pinkB2 = 0.0
    private var omPhase = 0.0
    private var windPhase = 0.0
    private var chimeTimerSamples = 0
    private var chimePhase = 0.0
    private var chimeEnvelope = 0.0
    private var chimeFreq = 880.0
    private val random = Random(42)

    /** Enqueues a pre-synthesized PCM [buffer] for immediate polyphonic mixing. */
    fun enqueueVoice(buffer: ShortArray, gain: Float = 1f) {
        if (buffer.isEmpty()) return
        synchronized(lock) {
            if (activeVoices.size >= MAX_ACTIVE_VOICES) {
                activeVoices.removeAt(0)
            }
            activeVoices.add(ActiveVoice(buffer = buffer, gain = gain))
        }
    }

    /** Updates active ambient soundscape and volume `[0f, 1f]`. */
    fun configureAmbient(sound: AmbientSound, volume: Float) {
        ambientSound = sound
        ambientVolume = volume.coerceIn(0f, 1f)
    }

    /** Returns true when either active voices or a non-silent ambient loop require audio output. */
    fun hasActiveOutput(): Boolean {
        if (ambientSound != AmbientSound.NONE && ambientVolume > 0.01f) {
            return true
        }
        synchronized(lock) {
            return activeVoices.isNotEmpty()
        }
    }

    /** Mixes [frameCount] mono 16-bit PCM frames into [outputBuffer]. */
    fun mixFrames(outputBuffer: ShortArray, frameCount: Int = outputBuffer.size) {
        val voicesSnapshot = synchronized(lock) { activeVoices.toList() }
        val activeAmbient = ambientSound
        val ambGain = ambientVolume

        for (frame in 0 until frameCount) {
            var mixed = 0.0
            for (voice in voicesSnapshot) {
                if (voice.cursor < voice.buffer.size) {
                    val sampleNorm = voice.buffer[voice.cursor].toDouble() / Short.MAX_VALUE
                    mixed += sampleNorm * voice.gain
                    voice.cursor++
                }
            }
            if (activeAmbient != AmbientSound.NONE && ambGain > 0.01f) {
                mixed += nextAmbientSample(activeAmbient) * ambGain * 0.42
            }
            val limited = tanh(mixed * 0.95)
            outputBuffer[frame] = (limited * Short.MAX_VALUE)
                .roundToInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }

        synchronized(lock) {
            activeVoices.removeAll { it.cursor >= it.buffer.size }
        }
    }

    private fun nextAmbientSample(sound: AmbientSound): Double {
        return when (sound) {
            AmbientSound.NONE -> 0.0
            AmbientSound.GENTLE_RAIN -> nextPinkNoiseSample() * 0.72
            AmbientSound.TEMPLE_WIND -> nextTempleWindSample()
            AmbientSound.DEEP_OM -> nextOmDroneSample()
        }
    }

    private fun nextPinkNoiseSample(): Double {
        val white = random.nextDouble(-1.0, 1.0)
        pinkB0 = 0.99765 * pinkB0 + white * 0.0990460
        pinkB1 = 0.96300 * pinkB1 + white * 0.2965164
        pinkB2 = 0.57000 * pinkB2 + white * 1.0526913
        return ((pinkB0 + pinkB1 + pinkB2 + white * 0.1848) * 0.14).coerceIn(-1.0, 1.0)
    }

    private fun nextTempleWindSample(): Double {
        windPhase += (2.0 * PI * 0.12) / sampleRate
        if (windPhase > 2.0 * PI) windPhase -= 2.0 * PI
        val swell = 0.45 + 0.35 * sin(windPhase)
        val breeze = nextPinkNoiseSample() * swell

        chimeTimerSamples++
        if (chimeTimerSamples >= sampleRate * 3) {
            chimeTimerSamples = 0
            chimeFreq = CHIME_FREQS[random.nextInt(CHIME_FREQS.size)]
            chimeEnvelope = 0.45
        }
        var chime = 0.0
        if (chimeEnvelope > 0.001) {
            chimePhase += (2.0 * PI * chimeFreq) / sampleRate
            if (chimePhase > 2.0 * PI) chimePhase -= 2.0 * PI
            chime = sin(chimePhase) * chimeEnvelope
            chimeEnvelope *= exp(-1.8 / sampleRate)
        }
        return (breeze * 0.65 + chime * 0.45).coerceIn(-1.0, 1.0)
    }

    private fun nextOmDroneSample(): Double {
        omPhase += (2.0 * PI * 110.0) / sampleRate
        if (omPhase > 2.0 * PI * 8.0) omPhase -= 2.0 * PI * 8.0
        val breathLfo = 0.72 + 0.28 * sin(omPhase * 0.0025)
        val drone = 0.55 * sin(omPhase) +
            0.28 * sin(omPhase * 1.5) +
            0.17 * sin(omPhase * 2.0)
        return drone * breathLfo * 0.45
    }

    private companion object {
        const val MAX_ACTIVE_VOICES = 12
        val CHIME_FREQS = doubleArrayOf(784.0, 987.77, 1174.66, 1318.51)
    }
}
