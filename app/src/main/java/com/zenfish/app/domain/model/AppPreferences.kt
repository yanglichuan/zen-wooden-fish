package com.zenfish.app.domain.model

/**
 * Immutable user preferences controlling appearance, audio, and interaction behavior.
 */
data class AppPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isHapticsEnabled: Boolean = true,
    val hapticStrength: HapticStrength = HapticStrength.MEDIUM,
    val isSoundEnabled: Boolean = true,
    val ambientVolume: Float = DEFAULT_AMBIENT_VOLUME,
    val autoTapBpm: Int = DEFAULT_AUTO_TAP_BPM,
    val isFloatingTextEnabled: Boolean = true,
    val isCritEnabled: Boolean = true,
    val isReducedMotion: Boolean = false
) {
    companion object {
        const val DEFAULT_AMBIENT_VOLUME: Float = 0.45f
        const val DEFAULT_AUTO_TAP_BPM: Int = 120
        const val MIN_AUTO_TAP_BPM: Int = 40
        const val MAX_AUTO_TAP_BPM: Int = 480
    }
}
