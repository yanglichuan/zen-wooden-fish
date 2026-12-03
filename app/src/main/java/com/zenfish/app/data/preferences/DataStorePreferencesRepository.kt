package com.zenfish.app.data.preferences

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.zenfish.app.domain.model.AppPreferences
import com.zenfish.app.domain.model.HapticStrength
import com.zenfish.app.domain.model.ThemeMode
import com.zenfish.app.domain.repository.PreferencesRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private const val PREFERENCES_STORE_NAME = "app_preferences"
private const val LOG_TAG = "PreferencesRepo"

private val Context.appPreferencesStore: DataStore<Preferences> by preferencesDataStore(
    name = PREFERENCES_STORE_NAME
)

/**
 * Jetpack DataStore implementation of [PreferencesRepository].
 */
class DataStorePreferencesRepository(
    private val context: Context
) : PreferencesRepository {

    override val preferencesFlow: Flow<AppPreferences> = context.appPreferencesStore.data
        .catch { exception ->
            if (exception is IOException) {
                Log.w(LOG_TAG, "Failed reading preferences; falling back to defaults.", exception)
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { stored ->
            AppPreferences(
                themeMode = ThemeMode.fromStorageKey(stored[KEY_THEME_MODE]),
                isHapticsEnabled = stored[KEY_IS_HAPTICS_ENABLED] ?: true,
                hapticStrength = HapticStrength.fromStorageKey(stored[KEY_HAPTIC_STRENGTH]),
                isSoundEnabled = stored[KEY_IS_SOUND_ENABLED] ?: true,
                ambientVolume = (stored[KEY_AMBIENT_VOLUME] ?: AppPreferences.DEFAULT_AMBIENT_VOLUME)
                    .coerceIn(0f, 1f),
                autoTapBpm = (stored[KEY_AUTO_TAP_BPM] ?: AppPreferences.DEFAULT_AUTO_TAP_BPM)
                    .coerceIn(AppPreferences.MIN_AUTO_TAP_BPM, AppPreferences.MAX_AUTO_TAP_BPM),
                isFloatingTextEnabled = stored[KEY_IS_FLOATING_TEXT_ENABLED] ?: true,
                isCritEnabled = stored[KEY_IS_CRIT_ENABLED] ?: true,
                isReducedMotion = stored[KEY_IS_REDUCED_MOTION] ?: false
            )
        }

    override suspend fun updateThemeMode(themeMode: ThemeMode) =
        editPreference(KEY_THEME_MODE, themeMode.storageKey, "themeMode")

    override suspend fun updateHapticsEnabled(isEnabled: Boolean) =
        editPreference(KEY_IS_HAPTICS_ENABLED, isEnabled, "isHapticsEnabled")

    override suspend fun updateHapticStrength(strength: HapticStrength) =
        editPreference(KEY_HAPTIC_STRENGTH, strength.storageKey, "hapticStrength")

    override suspend fun updateSoundEnabled(isEnabled: Boolean) =
        editPreference(KEY_IS_SOUND_ENABLED, isEnabled, "isSoundEnabled")

    override suspend fun updateAmbientVolume(volume: Float) =
        editPreference(KEY_AMBIENT_VOLUME, volume.coerceIn(0f, 1f), "ambientVolume")

    override suspend fun updateAutoTapBpm(bpm: Int) {
        val clamped = bpm.coerceIn(AppPreferences.MIN_AUTO_TAP_BPM, AppPreferences.MAX_AUTO_TAP_BPM)
        editPreference(KEY_AUTO_TAP_BPM, clamped, "autoTapBpm")
    }

    override suspend fun updateFloatingTextEnabled(isEnabled: Boolean) =
        editPreference(KEY_IS_FLOATING_TEXT_ENABLED, isEnabled, "isFloatingTextEnabled")

    override suspend fun updateCritEnabled(isEnabled: Boolean) =
        editPreference(KEY_IS_CRIT_ENABLED, isEnabled, "isCritEnabled")

    override suspend fun updateReducedMotion(isReduced: Boolean) =
        editPreference(KEY_IS_REDUCED_MOTION, isReduced, "isReducedMotion")

    private suspend fun <T> editPreference(
        key: Preferences.Key<T>,
        value: T,
        fieldName: String
    ) {
        try {
            context.appPreferencesStore.edit { mutablePreferences ->
                mutablePreferences[key] = value
            }
        } catch (exception: IOException) {
            Log.e(LOG_TAG, "Failed persisting $fieldName=$value", exception)
            throw exception
        }
    }

    private companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_IS_HAPTICS_ENABLED = booleanPreferencesKey("is_haptics_enabled")
        val KEY_HAPTIC_STRENGTH = stringPreferencesKey("haptic_strength")
        val KEY_IS_SOUND_ENABLED = booleanPreferencesKey("is_sound_enabled")
        val KEY_AMBIENT_VOLUME = floatPreferencesKey("ambient_volume")
        val KEY_AUTO_TAP_BPM = intPreferencesKey("auto_tap_bpm")
        val KEY_IS_FLOATING_TEXT_ENABLED = booleanPreferencesKey("is_floating_text_enabled")
        val KEY_IS_CRIT_ENABLED = booleanPreferencesKey("is_crit_enabled")
        val KEY_IS_REDUCED_MOTION = booleanPreferencesKey("is_reduced_motion")
    }
}
