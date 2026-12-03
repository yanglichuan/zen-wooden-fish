package com.zenfish.app.ui.screens.records

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zenfish.app.core.common.DispatcherProvider
import com.zenfish.app.core.common.TimeProvider
import com.zenfish.app.domain.model.CultivationRank
import com.zenfish.app.domain.model.DailyQuestType
import com.zenfish.app.domain.repository.PreferencesRepository
import com.zenfish.app.domain.repository.SanctuaryActionResult
import com.zenfish.app.domain.repository.WoodenFishRepository
import com.zenfish.app.domain.service.CultivationEngine
import com.zenfish.app.domain.service.HapticEngine
import com.zenfish.app.domain.service.HapticPulseType
import com.zenfish.app.domain.service.SoundEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val STATE_SUBSCRIPTION_TIMEOUT_MS = 5_000L
private const val HISTORY_CHART_DAYS = 7

/**
 * Coordinates cultivation analytics, daily quest claims, achievements, and merit dedication wishes.
 */
class RecordsViewModel(
    private val woodenFishRepository: WoodenFishRepository,
    private val preferencesRepository: PreferencesRepository,
    private val soundEngine: SoundEngine,
    private val hapticEngine: HapticEngine,
    private val timeProvider: TimeProvider,
    private val dispatchers: DispatcherProvider
) : ViewModel() {

    private data class LocalRecordsState(
        val wishDraft: String = "",
        val selectedWishTag: String = "无Bug",
        val feedbackMessage: String? = null
    )

    private val localState = MutableStateFlow(LocalRecordsState())
    private var lastSoundEnabled = true
    private var lastHapticsEnabled = true
    private var lastHapticStrength = com.zenfish.app.domain.model.HapticStrength.MEDIUM

    val uiState: StateFlow<RecordsUiState> = combine(
        woodenFishRepository.stateFlow,
        preferencesRepository.preferencesFlow,
        localState
    ) { fishState, prefs, local ->
        lastSoundEnabled = prefs.isSoundEnabled
        lastHapticsEnabled = prefs.isHapticsEnabled
        lastHapticStrength = prefs.hapticStrength

        val todayKey = timeProvider.todayDateKey()
        val rank = CultivationRank.forTotalMerit(fishState.totalMerit)
        val nextRank = CultivationRank.nextRank(rank)
        val recentPoints = CultivationEngine.buildRecentDailyPoints(
            dailyHistoryMap = fishState.dailyHistoryMap,
            recentDateKeys = timeProvider.recentDateKeys(HISTORY_CHART_DAYS)
        )

        RecordsUiState(
            rank = rank,
            nextRank = nextRank,
            rankProgress = CultivationEngine.calculateRankProgress(fishState.totalMerit),
            totalMerit = fishState.totalMerit,
            meritBalance = fishState.meritBalance,
            todayMerit = fishState.todayMerit,
            totalTaps = fishState.totalTaps,
            bestCombo = fishState.bestCombo,
            completedGoalRounds = fishState.completedGoalRounds,
            recentDailyPoints = recentPoints,
            dailyQuests = CultivationEngine.evaluateDailyQuests(fishState, todayKey),
            unlockedAchievements = fishState.unlockedAchievements,
            wishes = fishState.wishes,
            wishDraft = local.wishDraft,
            selectedWishTag = local.selectedWishTag,
            feedbackMessage = local.feedbackMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_SUBSCRIPTION_TIMEOUT_MS),
        initialValue = RecordsUiState()
    )

    /** Claims reward merit for a completed daily [quest]. */
    fun onClaimQuest(quest: DailyQuestType) {
        viewModelScope.launch(dispatchers.main) {
            when (val result = woodenFishRepository.claimDailyQuest(quest)) {
                is SanctuaryActionResult.Success -> {
                    if (lastSoundEnabled) soundEngine.playGoalCompletionBell()
                    hapticEngine.performPulse(
                        HapticPulseType.TAP_CRIT,
                        lastHapticsEnabled,
                        lastHapticStrength
                    )
                    localState.update {
                        it.copy(feedbackMessage = "完成「${quest.title}」，获赠 +${result.value} 功德")
                    }
                }
                is SanctuaryActionResult.Rejected -> {
                    localState.update { it.copy(feedbackMessage = result.reason) }
                }
            }
        }
    }

    /** Updates draft wish input text. */
    fun onWishDraftChanged(text: String) {
        localState.update { it.copy(wishDraft = text) }
    }

    /** Selects a category tag for the upcoming dedication wish. */
    fun onSelectWishTag(tag: String) {
        localState.update { it.copy(selectedWishTag = tag) }
    }

    /** Submits a new prayer dedication wish by spending merit. */
    fun onSubmitWish() {
        val draft = localState.value.wishDraft
        val tag = localState.value.selectedWishTag
        viewModelScope.launch(dispatchers.main) {
            when (val result = woodenFishRepository.addDedicationWish(draft, tag)) {
                is SanctuaryActionResult.Success -> {
                    if (lastSoundEnabled) soundEngine.playGoalCompletionBell()
                    hapticEngine.performPulse(
                        HapticPulseType.GOAL_COMPLETE,
                        lastHapticsEnabled,
                        lastHapticStrength
                    )
                    localState.update {
                        it.copy(
                            wishDraft = "",
                            feedbackMessage = "愿力灯已点亮，功德回向成功"
                        )
                    }
                }
                is SanctuaryActionResult.Rejected -> {
                    localState.update { it.copy(feedbackMessage = result.reason) }
                }
            }
        }
    }

    /** Clears the transient status banner. */
    fun onDismissFeedback() {
        localState.update { it.copy(feedbackMessage = null) }
    }
}
