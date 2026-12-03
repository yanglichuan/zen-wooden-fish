package com.zenfish.app.domain.repository

import com.zenfish.app.domain.model.AppPreferences
import com.zenfish.app.domain.model.HapticStrength
import com.zenfish.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

/**
 * Contract for observing and persisting user-level application preferences.
 */
interface PreferencesRepository {
    val preferencesFlow: Flow<AppPreferences>

    suspend fun updateThemeMode(themeMode: ThemeMode)
    suspend fun updateHapticsEnabled(isEnabled: Boolean)
    suspend fun updateHapticStrength(strength: HapticStrength)
    suspend fun updateSoundEnabled(isEnabled: Boolean)
    suspend fun updateAmbientVolume(volume: Float)
    suspend fun updateAutoTapBpm(bpm: Int)
    suspend fun updateFloatingTextEnabled(isEnabled: Boolean)
    suspend fun updateCritEnabled(isEnabled: Boolean)
    suspend fun updateReducedMotion(isReduced: Boolean)
}
