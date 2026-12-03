package com.zenfish.app.domain.service

import com.zenfish.app.domain.model.HapticStrength

/**
 * Tactile feedback events triggered across the wooden fish sanctuary.
 */
enum class HapticPulseType {
    TAP_NORMAL,
    TAP_CRIT,
    GOAL_COMPLETE,
    FORTUNE_DRAW
}

/**
 * Platform haptic abstraction decoupled from Android Vibrator APIs for unit testing.
 */
interface HapticEngine {
    /** Emits tactile feedback if [isEnabled] and [strength] != [HapticStrength.OFF]. */
    fun performPulse(
        pulseType: HapticPulseType,
        isEnabled: Boolean,
        strength: HapticStrength
    )
}
