package com.zenfish.app.ui.screens.workshop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zenfish.app.core.common.DispatcherProvider
import com.zenfish.app.core.common.TimeProvider
import com.zenfish.app.domain.model.AmbientSound
import com.zenfish.app.domain.model.FortuneSlip
import com.zenfish.app.domain.model.MantraCategory
import com.zenfish.app.domain.model.SoundTimbre
import com.zenfish.app.domain.model.WoodenFishSkin
import com.zenfish.app.domain.repository.PreferencesRepository
import com.zenfish.app.domain.repository.SanctuaryActionResult
import com.zenfish.app.domain.repository.WoodenFishRepository
import com.zenfish.app.domain.service.HapticEngine
import com.zenfish.app.domain.service.HapticPulseType
import com.zenfish.app.domain.service.SoundEngine
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val STATE_SUBSCRIPTION_TIMEOUT_MS = 5_000L

/**
 * Coordinates skin equipping/unlocking, acoustic previews, mantra customization,
 * and daily fortune draws.
 */
class WorkshopViewModel(
    private val woodenFishRepository: WoodenFishRepository,
    private val preferencesRepository: PreferencesRepository,
    private val soundEngine: SoundEngine,
    private val hapticEngine: HapticEngine,
    private val timeProvider: TimeProvider,
    private val dispatchers: DispatcherProvider,
    private val fortuneSeedProvider: () -> Int = { Random.nextInt(0, 1_000_000) }
) : ViewModel() {

    private data class LocalWorkshopState(
        val customMantraInput: String = "",
        val activeFortuneDialogSlip: FortuneSlip? = null,
        val feedbackMessage: String? = null
    )

    private val localState = MutableStateFlow(LocalWorkshopState())
    private var lastSoundEnabled = true
    private var lastHapticsEnabled = true
    private var lastHapticStrength = com.zenfish.app.domain.model.HapticStrength.MEDIUM

    val uiState: StateFlow<WorkshopUiState> = combine(
        woodenFishRepository.stateFlow,
        preferencesRepository.preferencesFlow,
        localState
    ) { fishState, prefs, local ->
        lastSoundEnabled = prefs.isSoundEnabled
        lastHapticsEnabled = prefs.isHapticsEnabled
        lastHapticStrength = prefs.hapticStrength

        val todayKey = timeProvider.todayDateKey()
        WorkshopUiState(
            meritBalance = fishState.meritBalance,
            selectedSkin = fishState.selectedSkin,
            unlockedSkins = fishState.unlockedSkins,
            selectedTimbre = fishState.selectedTimbre,
            selectedAmbient = fishState.selectedAmbient,
            ambientVolume = prefs.ambientVolume,
            isSoundEnabled = prefs.isSoundEnabled,
            selectedMantraCategory = fishState.selectedMantraCategory,
            customMantras = fishState.customMantras,
            isFreeFortuneAvailable = fishState.lastFortuneDateKey != todayKey,
            fortuneHistory = fishState.fortuneHistory,
            activeFortuneDialogSlip = local.activeFortuneDialogSlip,
            customMantraInput = local.customMantraInput,
            feedbackMessage = local.feedbackMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_SUBSCRIPTION_TIMEOUT_MS),
        initialValue = WorkshopUiState()
    )

    /** Equips an owned skin or unlocks it using spendable merit. */
    fun onSkinClicked(skin: WoodenFishSkin) {
        viewModelScope.launch(dispatchers.main) {
            when (val result = woodenFishRepository.selectOrUnlockSkin(skin)) {
                is SanctuaryActionResult.Success -> {
                    hapticEngine.performPulse(
                        HapticPulseType.TAP_NORMAL,
                        lastHapticsEnabled,
                        lastHapticStrength
                    )
                    if (lastSoundEnabled) {
                        soundEngine.playTap(skin.recommendedTimbre)
                    }
                    localState.update {
                        it.copy(feedbackMessage = "已切换为「${skin.displayName}」")
                    }
                }
                is SanctuaryActionResult.Rejected -> {
                    localState.update { it.copy(feedbackMessage = result.reason) }
                }
            }
        }
    }

    /** Equips [timbre] and immediately previews its synthesized acoustic tone. */
    fun onSelectTimbre(timbre: SoundTimbre) {
        viewModelScope.launch(dispatchers.main) {
            woodenFishRepository.selectTimbre(timbre)
            if (lastSoundEnabled) {
                soundEngine.playTap(timbre)
            }
            localState.update { it.copy(feedbackMessage = "已切换音色「${timbre.displayName}」") }
        }
    }

    /** Switches the continuous background ambient soundscape. */
    fun onSelectAmbient(sound: AmbientSound) {
        viewModelScope.launch(dispatchers.main) {
            woodenFishRepository.selectAmbient(sound)
        }
    }

    /** Adjusts the continuous ambient soundscape volume `[0f, 1f]`. */
    fun onAmbientVolumeChanged(volume: Float) {
        viewModelScope.launch(dispatchers.main) {
            preferencesRepository.updateAmbientVolume(volume)
        }
    }

    /** Selects a floating mantra pack. */
    fun onSelectMantraCategory(category: MantraCategory) {
        viewModelScope.launch(dispatchers.main) {
            woodenFishRepository.selectMantraCategory(category)
        }
    }

    /** Updates draft text for a new custom mantra phrase. */
    fun onCustomMantraInputChanged(value: String) {
        localState.update { it.copy(customMantraInput = value) }
    }

    /** Saves the draft custom mantra phrase and activates [MantraCategory.CUSTOM]. */
    fun onAddCustomMantra() {
        val draft = localState.value.customMantraInput
        viewModelScope.launch(dispatchers.main) {
            when (val result = woodenFishRepository.addCustomMantra(draft)) {
                is SanctuaryActionResult.Success -> {
                    localState.update {
                        it.copy(
                            customMantraInput = "",
                            feedbackMessage = "已添加自定义词条并启用"
                        )
                    }
                }
                is SanctuaryActionResult.Rejected -> {
                    localState.update { it.copy(feedbackMessage = result.reason) }
                }
            }
        }
    }

    /** Removes a saved custom mantra phrase. */
    fun onRemoveCustomMantra(phrase: String) {
        viewModelScope.launch(dispatchers.main) {
            woodenFishRepository.removeCustomMantra(phrase)
        }
    }

    /** Draws a daily fortune slip and displays the result modal. */
    fun onDrawFortune() {
        viewModelScope.launch(dispatchers.main) {
            when (val result = woodenFishRepository.drawFortune(fortuneSeedProvider())) {
                is SanctuaryActionResult.Success -> {
                    if (lastSoundEnabled) {
                        soundEngine.playFortuneRattle()
                    }
                    hapticEngine.performPulse(
                        HapticPulseType.FORTUNE_DRAW,
                        lastHapticsEnabled,
                        lastHapticStrength
                    )
                    localState.update {
                        it.copy(
                            activeFortuneDialogSlip = result.value,
                            feedbackMessage = null
                        )
                    }
                }
                is SanctuaryActionResult.Rejected -> {
                    localState.update { it.copy(feedbackMessage = result.reason) }
                }
            }
        }
    }

    /** Re-opens a historical [FortuneSlip] in the detail modal. */
    fun onInspectFortuneSlip(slip: FortuneSlip) {
        localState.update { it.copy(activeFortuneDialogSlip = slip) }
    }

    /** Closes the fortune slip detail modal. */
    fun onDismissFortuneDialog() {
        localState.update { it.copy(activeFortuneDialogSlip = null) }
    }

    /** Clears the transient status toast. */
    fun onDismissFeedback() {
        localState.update { it.copy(feedbackMessage = null) }
    }
}
