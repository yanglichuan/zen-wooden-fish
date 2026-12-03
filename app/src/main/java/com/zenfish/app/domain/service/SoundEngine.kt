package com.zenfish.app.domain.service

import com.zenfish.app.domain.model.AmbientSound
import com.zenfish.app.domain.model.SoundTimbre

/**
 * Synthesized acoustic engine playing wooden fish taps, chimes, and ambient loops.
 */
interface SoundEngine {
    /** Plays a tap sound in the selected [timbre], optionally accented for [isCrit]. */
    fun playTap(timbre: SoundTimbre, isCrit: Boolean = false)

    /** Plays a celebratory harmonic chime when a 108-bead goal round completes. */
    fun playGoalCompletionBell()

    /** Plays a crisp bamboo cylinder rattle when drawing a daily fortune slip. */
    fun playFortuneRattle()

    /** Starts or updates the continuous procedural ambient [sound] at [volume] (`0f..1f`). */
    fun setAmbientSound(sound: AmbientSound, volume: Float)

    /** Temporarily suspends active ambient playback when the app leaves foreground. */
    fun pauseAmbient()

    /** Resumes the configured ambient playback when returning to foreground. */
    fun resumeAmbient()

    /** Releases native audio resources. */
    fun release()
}
