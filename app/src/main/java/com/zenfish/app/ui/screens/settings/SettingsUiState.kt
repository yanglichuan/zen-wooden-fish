package com.zenfish.app.ui.screens.settings

import com.zenfish.app.domain.model.AppPreferences
import com.zenfish.app.domain.model.HapticStrength
import com.zenfish.app.domain.model.ThemeMode

/**
 * Immutable UI state backing [SettingsScreen].
 */
data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isHapticsEnabled: Boolean = true,
    val hapticStrength: HapticStrength = HapticStrength.MEDIUM,
    val isSoundEnabled: Boolean = true,
    val ambientVolume: Float = AppPreferences.DEFAULT_AMBIENT_VOLUME,
    val autoTapBpm: Int = AppPreferences.DEFAULT_AUTO_TAP_BPM,
    val isFloatingTextEnabled: Boolean = true,
    val isCritEnabled: Boolean = true,
    val isReducedMotion: Boolean = false,
    val isResetConfirmVisible: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)
