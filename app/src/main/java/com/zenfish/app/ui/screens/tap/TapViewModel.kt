package com.zenfish.app.ui.screens.tap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zenfish.app.core.common.DispatcherProvider
import com.zenfish.app.core.common.TimeProvider
import com.zenfish.app.domain.model.AmbientSound
import com.zenfish.app.domain.model.AppPreferences
import com.zenfish.app.domain.model.CultivationRank
import com.zenfish.app.domain.model.MantraCategory
import com.zenfish.app.domain.model.TapContext
import com.zenfish.app.domain.model.TapMode
import com.zenfish.app.domain.model.WoodenFishState
import com.zenfish.app.domain.repository.PreferencesRepository
import com.zenfish.app.domain.repository.WoodenFishRepository
import com.zenfish.app.domain.service.CultivationEngine
import com.zenfish.app.domain.service.HapticEngine
import com.zenfish.app.domain.service.HapticPulseType
import com.zenfish.app.domain.service.SoundEngine
import com.zenfish.app.ui.components.FloatingPopupItem
import com.zenfish.app.ui.components.StageRipple
import com.zenfish.app.ui.components.StageSparkBurst
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.abs
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val STATE_SUBSCRIPTION_TIMEOUT_MS = 5_000L
private const val COMBO_TIMEOUT_MS = 1_800L
private const val GOLDEN_BLESSING_DURATION_MS = 6_000L
private const val CELEBRATION_BANNER_MS = 2_800L
private const val MAX_VISIBLE_POPUPS = 18
private const val MAX_VISIBLE_RIPPLES = 12
private const val POPUP_TTL_MS = 1_100L
private const val RIPPLE_TTL_MS = 750L
private const val BREATH_TARGET_PROGRESS = 0.4286f
private const val BREATH_TOLERANCE = 0.178f

/** Checks whether the breath guide halo is aligned with the sweet-spot target ring. */
fun isBreathRingAligned(breathProgress: Float): Boolean {
    return abs(breathProgress - BREATH_TARGET_PROGRESS) <= BREATH_TOLERANCE
}

/**
 * Coordinates real-time tapping, combo streaks, auto-tap scheduling, breath rhythm checks,
 * audio/haptic feedback, and transient stage visual effects.
 */
class TapViewModel(
    private val woodenFishRepository: WoodenFishRepository,
    private val preferencesRepository: PreferencesRepository,
    private val soundEngine: SoundEngine,
    private val hapticEngine: HapticEngine,
    private val timeProvider: TimeProvider,
    private val dispatchers: DispatcherProvider,
    private val randomProvider: () -> Float = { Random.nextFloat() }
) : ViewModel() {

    private data class EphemeralStageState(
        val tapMode: TapMode = TapMode.FREE,
        val isAutoTapping: Boolean = false,
        val comboCount: Int = 0,
        val strikeSequence: Long = 0L,
        val goldenBlessingUntilMillis: Long = 0L,
        val goldenBlessingSecondsLeft: Int = 0,
        val celebrationBanner: String? = null,
        val floatingPopups: List<FloatingPopupItem> = emptyList(),
        val ripples: List<StageRipple> = emptyList(),
        val sparks: List<StageSparkBurst> = emptyList()
    )

    private data class PendingTapCommand(
        val tapContext: TapContext,
        val originFractionX: Float,
        val originFractionY: Float,
        val timestampMillis: Long
    )

    private val ephemeralState = MutableStateFlow(EphemeralStageState())
    private val latestFishState = MutableStateFlow(WoodenFishState())
    private val latestPrefs = MutableStateFlow(AppPreferences())
    private val tapCommandQueue = Channel<PendingTapCommand>(Channel.UNLIMITED)
    private val idCounter = AtomicLong(0L)

    private var lastTapMillis = 0L
    private var comboResetJob: Job? = null
    private var autoTapJob: Job? = null
    private var blessingTimerJob: Job? = null
    private var bannerClearJob: Job? = null

    @Volatile
    private var currentBreathProgress = 0.5f

    val uiState: StateFlow<TapUiState> = combine(
        woodenFishRepository.stateFlow,
        preferencesRepository.preferencesFlow,
        ephemeralState
    ) { fishState, prefs, stage ->
        latestFishState.value = fishState
        latestPrefs.value = prefs

        val multiplier = CultivationEngine.resolveComboMultiplier(stage.comboCount)
        val feverIntensity = (stage.comboCount / 50f).coerceIn(0f, 1f)
        val isGoldenActive = stage.goldenBlessingSecondsLeft > 0

        TapUiState(
            totalMerit = fishState.totalMerit,
            meritBalance = fishState.meritBalance,
            todayMerit = fishState.todayMerit,
            todayTapCount = fishState.todayTapCount,
            comboCount = stage.comboCount,
            comboMultiplier = multiplier,
            feverIntensity = feverIntensity,
            rank = CultivationRank.forTotalMerit(fishState.totalMerit),
            selectedSkin = fishState.selectedSkin,
            selectedTimbre = fishState.selectedTimbre,
            selectedAmbient = fishState.selectedAmbient,
            selectedMantraCategory = fishState.selectedMantraCategory,
            tapMode = stage.tapMode,
            isAutoTapping = stage.isAutoTapping,
            autoTapBpm = prefs.autoTapBpm,
            goalProgress = fishState.goalProgress,
            goalTarget = fishState.goalTarget,
            isSoundEnabled = prefs.isSoundEnabled,
            ambientVolume = prefs.ambientVolume,
            isFloatingTextEnabled = prefs.isFloatingTextEnabled,
            isCritEnabled = prefs.isCritEnabled,
            isReducedMotion = prefs.isReducedMotion,
            isGoldenBlessingActive = isGoldenActive,
            goldenBlessingSecondsLeft = stage.goldenBlessingSecondsLeft,
            strikeSequence = stage.strikeSequence,
            celebrationBanner = stage.celebrationBanner,
            floatingPopups = stage.floatingPopups,
            ripples = stage.ripples,
            sparks = stage.sparks
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_SUBSCRIPTION_TIMEOUT_MS),
        initialValue = TapUiState()
    )

    init {
        startTapPersistenceWorker()
    }

    /** Updates the current normalized breath guide progress `[0f, 1f]` from the stage clock. */
    fun onBreathProgressChanged(progress: Float) {
        currentBreathProgress = progress.coerceIn(0f, 1f)
    }

    /** Processes an immediate user or auto-tap strike at normalized stage coordinates. */
    fun onTap(originFractionX: Float = 0.5f, originFractionY: Float = 0.48f) {
        val nowMillis = timeProvider.nowMillis()
        val prefs = latestPrefs.value
        val fishState = latestFishState.value
        val stage = ephemeralState.value

        val nextCombo = if (nowMillis - lastTapMillis <= COMBO_TIMEOUT_MS) {
            stage.comboCount + 1
        } else {
            1
        }
        lastTapMillis = nowMillis

        val isGoldenActive = stage.goldenBlessingUntilMillis > nowMillis
        val isBreathAligned = stage.tapMode == TapMode.BREATH_RHYTHM &&
            isBreathRingAligned(currentBreathProgress)

        val context = TapContext(
            comboCount = nextCombo,
            isGoldenBlessingActive = isGoldenActive,
            isBreathAligned = isBreathAligned,
            tapMode = stage.tapMode,
            isCritEnabled = prefs.isCritEnabled,
            critRoll = randomProvider()
        )

        if (prefs.isSoundEnabled) {
            soundEngine.playTap(fishState.selectedTimbre)
        }
        hapticEngine.performPulse(
            pulseType = HapticPulseType.TAP_NORMAL,
            isEnabled = prefs.isHapticsEnabled,
            strength = prefs.hapticStrength
        )

        ephemeralState.update { current ->
            current.copy(
                comboCount = nextCombo,
                strikeSequence = current.strikeSequence + 1
            )
        }
        scheduleComboReset()
        tapCommandQueue.trySend(
            PendingTapCommand(
                tapContext = context,
                originFractionX = originFractionX,
                originFractionY = originFractionY,
                timestampMillis = nowMillis
            )
        )
    }

    /** Switches the active stage [TapMode], automatically stopping auto-tap when leaving AUTO. */
    fun onSelectTapMode(mode: TapMode) {
        if (mode != TapMode.AUTO) {
            stopAutoTapLoop()
        }
        ephemeralState.update { it.copy(tapMode = mode) }
    }

    /** Toggles automatic rhythm tapping in [TapMode.AUTO]. */
    fun onToggleAutoTap() {
        val currentlyActive = ephemeralState.value.isAutoTapping
        if (currentlyActive) {
            stopAutoTapLoop()
        } else {
            startAutoTapLoop()
        }
    }

    /** Updates auto-tap tempo in beats per minute and restarts loop smoothly if active. */
    fun onSelectAutoTapBpm(bpm: Int) {
        viewModelScope.launch(dispatchers.main) {
            preferencesRepository.updateAutoTapBpm(bpm)
            if (ephemeralState.value.isAutoTapping) {
                startAutoTapLoop(overrideBpm = bpm)
            }
        }
    }

    /** Updates the target bead count for Goal 108 mode. */
    fun onSelectGoalTarget(target: Int) {
        viewModelScope.launch(dispatchers.main) {
            woodenFishRepository.updateGoalTarget(target)
        }
    }

    /** Toggles tap sound effects globally. */
    fun onToggleSound() {
        val next = !latestPrefs.value.isSoundEnabled
        viewModelScope.launch(dispatchers.main) {
            preferencesRepository.updateSoundEnabled(next)
        }
    }

    /** Updates the active background ambient soundscape. */
    fun onSelectAmbient(sound: AmbientSound) {
        viewModelScope.launch(dispatchers.main) {
            woodenFishRepository.selectAmbient(sound)
        }
    }

    /** Switches the active floating mantra phrase pack. */
    fun onSelectMantraCategory(category: MantraCategory) {
        viewModelScope.launch(dispatchers.main) {
            woodenFishRepository.selectMantraCategory(category)
        }
    }

    /** Dismisses any visible celebration toast banner. */
    fun onDismissBanner() {
        bannerClearJob?.cancel()
        ephemeralState.update { it.copy(celebrationBanner = null) }
    }

    /** Pauses auto-tap safely when navigating away or backgrounding. */
    fun pauseAutoTapIfRunning() {
        if (ephemeralState.value.isAutoTapping) {
            stopAutoTapLoop()
        }
    }

    override fun onCleared() {
        tapCommandQueue.close()
        autoTapJob?.cancel()
        comboResetJob?.cancel()
        blessingTimerJob?.cancel()
        bannerClearJob?.cancel()
        super.onCleared()
    }

    private fun startTapPersistenceWorker() {
        viewModelScope.launch(dispatchers.main) {
            for (command in tapCommandQueue) {
                val outcome = woodenFishRepository.recordTap(command.tapContext)
                applyTapOutcomeVisuals(command, outcome)
            }
        }
    }

    private fun applyTapOutcomeVisuals(
        command: PendingTapCommand,
        outcome: com.zenfish.app.domain.model.TapOutcome
    ) {
        val nowMillis = timeProvider.nowMillis()
        val prefs = latestPrefs.value
        val eventId = idCounter.incrementAndGet()

        if (outcome.isCrit && prefs.isSoundEnabled) {
            soundEngine.playTap(outcome.updatedState.selectedTimbre, isCrit = true)
            hapticEngine.performPulse(
                pulseType = HapticPulseType.TAP_CRIT,
                isEnabled = prefs.isHapticsEnabled,
                strength = prefs.hapticStrength
            )
        }

        if (outcome.isGoalRoundCompleted) {
            if (prefs.isSoundEnabled) soundEngine.playGoalCompletionBell()
            hapticEngine.performPulse(
                pulseType = HapticPulseType.GOAL_COMPLETE,
                isEnabled = prefs.isHapticsEnabled,
                strength = prefs.hapticStrength
            )
            showBanner("珠圆玉润！完成 ${outcome.updatedState.goalTarget} 遍持诵，额外 +18 功德")
        } else if (outcome.newlyUnlockedAchievements.isNotEmpty()) {
            val badge = outcome.newlyUnlockedAchievements.first()
            showBanner("解锁成就勋章「${badge.title}」")
        } else if (outcome.isGoldenBlessingTriggered) {
            activateGoldenBlessing(nowMillis)
            showBanner("福缘金光降临！6 秒内所有功德翻倍")
        }

        ephemeralState.update { current ->
            val freshRipples = current.ripples
                .filter { nowMillis - it.createdAtMillis < RIPPLE_TTL_MS }
                .takeLast(MAX_VISIBLE_RIPPLES - 1) +
                StageRipple(
                    id = eventId,
                    createdAtMillis = nowMillis,
                    isCrit = outcome.isCrit,
                    originFractionX = command.originFractionX,
                    originFractionY = command.originFractionY
                )

            val freshSparks = current.sparks
                .filter { nowMillis - it.createdAtMillis < RIPPLE_TTL_MS }
                .takeLast(MAX_VISIBLE_RIPPLES - 1) +
                StageSparkBurst(
                    id = eventId,
                    createdAtMillis = nowMillis,
                    isCrit = outcome.isCrit
                )

            val freshPopups = if (prefs.isFloatingTextEnabled) {
                val biasRange = ((eventId % 5).toInt() - 2) * 16
                current.floatingPopups
                    .filter { nowMillis - it.createdAtMillis < POPUP_TTL_MS }
                    .takeLast(MAX_VISIBLE_POPUPS - 1) +
                    FloatingPopupItem(
                        id = eventId,
                        text = outcome.floatingText,
                        createdAtMillis = nowMillis,
                        horizontalBiasDp = biasRange,
                        isCrit = outcome.isCrit
                    )
            } else {
                emptyList()
            }

            current.copy(
                ripples = freshRipples,
                sparks = freshSparks,
                floatingPopups = freshPopups
            )
        }
    }

    private fun scheduleComboReset() {
        comboResetJob?.cancel()
        comboResetJob = viewModelScope.launch(dispatchers.main) {
            delay(COMBO_TIMEOUT_MS)
            ephemeralState.update { it.copy(comboCount = 0) }
        }
    }

    private fun startAutoTapLoop(overrideBpm: Int? = null) {
        autoTapJob?.cancel()
        val effectiveBpm = (overrideBpm ?: latestPrefs.value.autoTapBpm)
            .coerceIn(AppPreferences.MIN_AUTO_TAP_BPM, AppPreferences.MAX_AUTO_TAP_BPM)
        val intervalMs = (60_000L / effectiveBpm).coerceAtLeast(100L)

        ephemeralState.update { it.copy(tapMode = TapMode.AUTO, isAutoTapping = true) }
        autoTapJob = viewModelScope.launch(dispatchers.main) {
            while (isActive) {
                onTap(originFractionX = 0.5f, originFractionY = 0.48f)
                delay(intervalMs)
            }
        }
    }

    private fun stopAutoTapLoop() {
        autoTapJob?.cancel()
        autoTapJob = null
        ephemeralState.update { it.copy(isAutoTapping = false) }
    }

    private fun activateGoldenBlessing(startMillis: Long) {
        val untilMillis = startMillis + GOLDEN_BLESSING_DURATION_MS
        blessingTimerJob?.cancel()
        ephemeralState.update {
            it.copy(
                goldenBlessingUntilMillis = untilMillis,
                goldenBlessingSecondsLeft = 6
            )
        }
        blessingTimerJob = viewModelScope.launch(dispatchers.main) {
            for (secondsLeft in 5 downTo 0) {
                delay(1_000L)
                ephemeralState.update { current ->
                    current.copy(
                        goldenBlessingSecondsLeft = secondsLeft,
                        goldenBlessingUntilMillis = if (secondsLeft == 0) 0L else current.goldenBlessingUntilMillis
                    )
                }
            }
        }
    }

    private fun showBanner(message: String) {
        bannerClearJob?.cancel()
        ephemeralState.update { it.copy(celebrationBanner = message) }
        bannerClearJob = viewModelScope.launch(dispatchers.main) {
            delay(CELEBRATION_BANNER_MS)
            ephemeralState.update { current ->
                if (current.celebrationBanner == message) {
                    current.copy(celebrationBanner = null)
                } else {
                    current
                }
            }
        }
    }
}
