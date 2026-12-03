package com.zenfish.app.data.audio

import com.zenfish.app.domain.model.SoundTimbre
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Pure Kotlin DSP waveform synthesizer generating crisp, click-free 16-bit PCM buffers
 * for wooden fish timbres, chimes, and feedback cues without external audio assets.
 */
object WaveformSynthesizer {

    const val SAMPLE_RATE: Int = 44_100
    private const val TWO_PI: Double = 2.0 * PI
    private const val MAX_SAMPLE_AMPLITUDE: Double = 28_000.0

    /** Pre-synthesizes all [SoundTimbre] PCM buffers once at initialization. */
    fun buildTimbreBank(): Map<SoundTimbre, ShortArray> {
        return SoundTimbre.entries.associateWith { timbre -> synthesizeTimbre(timbre) }
    }

    /** Generates a PCM buffer for a single [timbre]. */
    fun synthesizeTimbre(timbre: SoundTimbre): ShortArray {
        return when (timbre) {
            SoundTimbre.TEMPLE_WOOD -> synthesizeWoodHit(
                baseFreq = 455.0,
                overtoneFreq = 980.0,
                durationMs = 190,
                decayRate = 22.0
            )
            SoundTimbre.CRISP_BAMBOO -> synthesizeWoodHit(
                baseFreq = 690.0,
                overtoneFreq = 1490.0,
                durationMs = 125,
                decayRate = 34.0
            )
            SoundTimbre.ZEN_BOWL -> synthesizeSingingBowl(fundamental = 396.0, durationMs = 900)
            SoundTimbre.CYBER_SYNTH -> synthesizeCyberPluck(baseFreq = 528.0, durationMs = 240)
            SoundTimbre.RETRO_CHIP -> synthesizeRetroChip(durationMs = 160)
            SoundTimbre.CAVE_DROPLET -> synthesizeWaterDroplet(durationMs = 260)
        }
    }

    /** Generates a gentle metallic sparkle layered onto critical strikes. */
    fun synthesizeCritSparkle(): ShortArray {
        val sampleCount = (SAMPLE_RATE * 220) / 1000
        return ShortArray(sampleCount) { index ->
            val time = index.toDouble() / SAMPLE_RATE
            val attack = (time / 0.004).coerceIn(0.0, 1.0)
            val env = attack * exp(-time * 16.0)
            val shimmer = 0.55 * sin(TWO_PI * 1056.0 * time) +
                0.45 * sin(TWO_PI * 1584.0 * time)
            clampToPcm16(shimmer * env * 0.55)
        }
    }

    /** Generates a celebratory resonant temple bell for completing 108-bead rounds. */
    fun synthesizeGoalBell(): ShortArray {
        return synthesizeSingingBowl(fundamental = 528.0, durationMs = 1_150)
    }

    /** Generates a short bamboo cylinder shake sequence for fortune draws. */
    fun synthesizeFortuneRattle(): ShortArray {
        val durationMs = 480
        val sampleCount = (SAMPLE_RATE * durationMs) / 1000
        val buffer = DoubleArray(sampleCount)
        val hitOffsetsSec = listOf(0.02, 0.11, 0.21, 0.30, 0.39)
        hitOffsetsSec.forEachIndexed { hitIdx, offset ->
            val freq = 780.0 + (hitIdx % 3) * 140.0
            val startIndex = (offset * SAMPLE_RATE).toInt()
            val pulseSamples = (SAMPLE_RATE * 0.075).toInt()
            for (localIdx in 0 until pulseSamples) {
                val targetIdx = startIndex + localIdx
                if (targetIdx >= sampleCount) break
                val t = localIdx.toDouble() / SAMPLE_RATE
                val env = (t / 0.002).coerceIn(0.0, 1.0) * exp(-t * 48.0)
                val tone = sin(TWO_PI * freq * t) + 0.4 * sin(TWO_PI * freq * 1.9 * t)
                buffer[targetIdx] += tone * env * 0.65
            }
        }
        return ShortArray(sampleCount) { i -> clampToPcm16(buffer[i]) }
    }

    private fun synthesizeWoodHit(
        baseFreq: Double,
        overtoneFreq: Double,
        durationMs: Int,
        decayRate: Double
    ): ShortArray {
        val sampleCount = (SAMPLE_RATE * durationMs) / 1000
        var mainPhase = 0.0
        return ShortArray(sampleCount) { index ->
            val time = index.toDouble() / SAMPLE_RATE
            val attack = (time / 0.0025).coerceIn(0.0, 1.0)
            val pitchDrop = 1.0 + 0.28 * exp(-time * 95.0)
            val instantFreq = baseFreq * pitchDrop
            mainPhase += TWO_PI * instantFreq / SAMPLE_RATE

            val body = sin(mainPhase) * exp(-time * decayRate)
            val cavity = 0.48 * sin(TWO_PI * overtoneFreq * time) * exp(-time * (decayRate * 1.45))
            val malletKnock = 0.32 * sin(TWO_PI * (overtoneFreq * 1.65) * time) * exp(-time * 160.0)
            val sample = (body + cavity + malletKnock) * attack * 0.72
            clampToPcm16(sample)
        }
    }

    private fun synthesizeSingingBowl(fundamental: Double, durationMs: Int): ShortArray {
        val sampleCount = (SAMPLE_RATE * durationMs) / 1000
        return ShortArray(sampleCount) { index ->
            val time = index.toDouble() / SAMPLE_RATE
            val attack = (time / 0.006).coerceIn(0.0, 1.0)
            val p1 = 0.65 * sin(TWO_PI * fundamental * time) * exp(-time * 3.8)
            val p2 = 0.26 * sin(TWO_PI * (fundamental * 2.756) * time) * exp(-time * 6.5)
            val p3 = 0.14 * sin(TWO_PI * (fundamental * 5.404) * time) * exp(-time * 11.0)
            clampToPcm16((p1 + p2 + p3) * attack * 0.78)
        }
    }

    private fun synthesizeCyberPluck(baseFreq: Double, durationMs: Int): ShortArray {
        val sampleCount = (SAMPLE_RATE * durationMs) / 1000
        return ShortArray(sampleCount) { index ->
            val time = index.toDouble() / SAMPLE_RATE
            val attack = (time / 0.003).coerceIn(0.0, 1.0)
            val modIndex = 2.4 * exp(-time * 28.0)
            val fmCarrier = sin(TWO_PI * baseFreq * time + modIndex * sin(TWO_PI * (baseFreq * 2.0) * time))
            val subPunch = 0.45 * sin(TWO_PI * (baseFreq * 0.5) * time) * exp(-time * 26.0)
            val fifthShimmer = 0.25 * sin(TWO_PI * (baseFreq * 1.5) * time) * exp(-time * 14.0)
            val env = attack * exp(-time * 15.0)
            clampToPcm16((fmCarrier * env + subPunch + fifthShimmer) * 0.62)
        }
    }

    private fun synthesizeRetroChip(durationMs: Int): ShortArray {
        val sampleCount = (SAMPLE_RATE * durationMs) / 1000
        return ShortArray(sampleCount) { index ->
            val time = index.toDouble() / SAMPLE_RATE
            val attack = (time / 0.002).coerceIn(0.0, 1.0)
            val freq = if (time < 0.055) 784.0 else 1046.5
            val square = if (sin(TWO_PI * freq * time) >= 0.0) 1.0 else -1.0
            val triangleSub = 2.0 * kotlin.math.abs(2.0 * ((freq * 0.5 * time) % 1.0) - 1.0) - 1.0
            val env = attack * exp(-time * 22.0)
            clampToPcm16((0.45 * square + 0.35 * triangleSub) * env * 0.65)
        }
    }

    private fun synthesizeWaterDroplet(durationMs: Int): ShortArray {
        val sampleCount = (SAMPLE_RATE * durationMs) / 1000
        var phase = 0.0
        return ShortArray(sampleCount) { index ->
            val time = index.toDouble() / SAMPLE_RATE
            val attack = (time / 0.004).coerceIn(0.0, 1.0)
            val sweepFreq = 540.0 + 780.0 * (1.0 - exp(-time * 28.0))
            phase += TWO_PI * sweepFreq / SAMPLE_RATE
            val primary = sin(phase) * exp(-time * 16.0)
            val echo = if (time > 0.095) {
                val echoTime = time - 0.095
                0.32 * sin(TWO_PI * 1240.0 * echoTime) * exp(-echoTime * 18.0)
            } else {
                0.0
            }
            clampToPcm16((primary * attack + echo) * 0.72)
        }
    }

    private fun clampToPcm16(normalizedSample: Double): Short {
        val scaled = (normalizedSample * MAX_SAMPLE_AMPLITUDE).roundToInt()
        return scaled.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
}
