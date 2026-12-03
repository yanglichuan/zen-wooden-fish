package com.zenfish.app.ui.screens.settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zenfish.app.core.common.DispatcherProvider
import com.zenfish.app.domain.model.HapticStrength
import com.zenfish.app.domain.model.ThemeMode
import com.zenfish.app.domain.repository.PreferencesRepository
import com.zenfish.app.domain.repository.WoodenFishRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val STATE_SUBSCRIPTION_TIMEOUT_MS = 5_000L
private const val LOG_TAG = "SettingsViewModel"

/**
 * Coordinates preference mutations, reset confirmation, and error reporting for [SettingsScreen].
 */
class SettingsViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val woodenFishRepository: WoodenFishRepository,
    private val dispatchers: DispatcherProvider
) : ViewModel() {

    private data class LocalSettingsFlags(
        val isResetConfirmVisible: Boolean = false,
        val statusMessage: String? = null,
        val errorMessage: String? = null
    )

    private val localFlags = MutableStateFlow(LocalSettingsFlags())

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesRepository.preferencesFlow,
        localFlags
    ) { preferences, flags ->
        SettingsUiState(
            themeMode = preferences.themeMode,
            isHapticsEnabled = preferences.isHapticsEnabled,
            hapticStrength = preferences.hapticStrength,
            isSoundEnabled = preferences.isSoundEnabled,
            ambientVolume = preferences.ambientVolume,
            autoTapBpm = preferences.autoTapBpm,
            isFloatingTextEnabled = preferences.isFloatingTextEnabled,
            isCritEnabled = preferences.isCritEnabled,
            isReducedMotion = preferences.isReducedMotion,
            isResetConfirmVisible = flags.isResetConfirmVisible,
            statusMessage = flags.statusMessage,
            errorMessage = flags.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_SUBSCRIPTION_TIMEOUT_MS),
        initialValue = SettingsUiState()
    )

    fun onThemeModeSelected(themeMode: ThemeMode) =
        persistChange("保存主题设置失败，请重试") {
            preferencesRepository.updateThemeMode(themeMode)
        }

    fun onHapticsToggled(isEnabled: Boolean) =
        persistChange("保存触感设置失败，请重试") {
            preferencesRepository.updateHapticsEnabled(isEnabled)
        }

    fun onHapticStrengthSelected(strength: HapticStrength) =
        persistChange("保存震动强度失败，请重试") {
            preferencesRepository.updateHapticStrength(strength)
        }

    fun onSoundToggled(isEnabled: Boolean) =
        persistChange("保存音效设置失败，请重试") {
            preferencesRepository.updateSoundEnabled(isEnabled)
        }

    fun onAmbientVolumeChanged(volume: Float) =
        persistChange("保存环境音音量失败，请重试") {
            preferencesRepository.updateAmbientVolume(volume)
        }

    fun onAutoTapBpmChanged(bpm: Int) =
        persistChange("保存自动敲击速度失败，请重试") {
            preferencesRepository.updateAutoTapBpm(bpm)
        }

    fun onFloatingTextToggled(isEnabled: Boolean) =
        persistChange("保存飘字开关失败，请重试") {
            preferencesRepository.updateFloatingTextEnabled(isEnabled)
        }

    fun onCritToggled(isEnabled: Boolean) =
        persistChange("保存暴击设置失败，请重试") {
            preferencesRepository.updateCritEnabled(isEnabled)
        }

    fun onReducedMotionToggled(isReduced: Boolean) =
        persistChange("保存减弱动画设置失败，请重试") {
            preferencesRepository.updateReducedMotion(isReduced)
        }

    fun onRequestResetProgress() {
        localFlags.update { it.copy(isResetConfirmVisible = true) }
    }

    fun onDismissResetDialog() {
        localFlags.update { it.copy(isResetConfirmVisible = false) }
    }

    fun onConfirmResetProgress() {
        viewModelScope.launch(dispatchers.main) {
            try {
                woodenFishRepository.resetProgress()
                localFlags.update {
                    it.copy(
                        isResetConfirmVisible = false,
                        statusMessage = "已清空功德与修行记录，重新出发",
                        errorMessage = null
                    )
                }
            } catch (exception: IOException) {
                Log.e(LOG_TAG, "Unable to reset wooden fish progress", exception)
                localFlags.update {
                    it.copy(
                        isResetConfirmVisible = false,
                        errorMessage = "重置失败，请重试"
                    )
                }
            }
        }
    }

    fun onDismissError() {
        localFlags.update { it.copy(errorMessage = null, statusMessage = null) }
    }

    private fun persistChange(errorMessage: String, block: suspend () -> Unit) {
        viewModelScope.launch(dispatchers.main) {
            try {
                block()
                localFlags.update { it.copy(errorMessage = null) }
            } catch (exception: IOException) {
                Log.e(LOG_TAG, errorMessage, exception)
                localFlags.update { it.copy(errorMessage = errorMessage) }
            }
        }
    }
}
