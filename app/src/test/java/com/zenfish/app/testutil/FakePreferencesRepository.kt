package com.zenfish.app.testutil

import com.zenfish.app.core.common.DispatcherProvider
import com.zenfish.app.core.common.TimeProvider
import com.zenfish.app.domain.model.AmbientSound
import com.zenfish.app.domain.model.AppPreferences
import com.zenfish.app.domain.model.DailyQuestType
import com.zenfish.app.domain.model.DedicationWish
import com.zenfish.app.domain.model.FortuneSlip
import com.zenfish.app.domain.model.HapticStrength
import com.zenfish.app.domain.model.MantraCategory
import com.zenfish.app.domain.model.SoundTimbre
import com.zenfish.app.domain.model.TapContext
import com.zenfish.app.domain.model.TapOutcome
import com.zenfish.app.domain.model.ThemeMode
import com.zenfish.app.domain.model.WoodenFishSkin
import com.zenfish.app.domain.model.WoodenFishState
import com.zenfish.app.domain.repository.PreferencesRepository
import com.zenfish.app.domain.repository.SanctuaryActionResult
import com.zenfish.app.domain.repository.WoodenFishRepository
import com.zenfish.app.domain.service.CultivationEngine
import com.zenfish.app.domain.service.HapticEngine
import com.zenfish.app.domain.service.HapticPulseType
import com.zenfish.app.domain.service.SoundEngine
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher

/**
 * Deterministic [DispatcherProvider] using a single test dispatcher for all lanes.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TestDispatcherProvider(
    private val dispatcher: CoroutineDispatcher = UnconfinedTestDispatcher()
) : DispatcherProvider {
    override val main: CoroutineDispatcher = dispatcher
    override val io: CoroutineDispatcher = dispatcher
    override val default: CoroutineDispatcher = dispatcher
}

/**
 * Controllable [TimeProvider] for testing time windows and daily rollovers.
 */
class FakeTimeProvider(
    var currentMillis: Long = 1_700_000_000_000L,
    var todayKey: String = "2026-12-03",
    var recentKeys: List<String> = listOf(
        "2026-11-27",
        "2026-11-28",
        "2026-11-29",
        "2026-11-30",
        "2026-12-01",
        "2026-12-02",
        "2026-12-03"
    )
) : TimeProvider {
    override fun nowMillis(): Long = currentMillis
    override fun todayDateKey(): String = todayKey
    override fun recentDateKeys(days: Int): List<String> = recentKeys.takeLast(days)
}

/**
 * Recording test double for [SoundEngine].
 */
class FakeSoundEngine : SoundEngine {
    val playedTaps = mutableListOf<Pair<SoundTimbre, Boolean>>()
    var goalBellsPlayed = 0
    var fortuneRattlesPlayed = 0
    var currentAmbient: AmbientSound = AmbientSound.NONE
    var currentVolume: Float = 0f

    override fun playTap(timbre: SoundTimbre, isCrit: Boolean) {
        playedTaps.add(timbre to isCrit)
    }

    override fun playGoalCompletionBell() {
        goalBellsPlayed++
    }

    override fun playFortuneRattle() {
        fortuneRattlesPlayed++
    }

    override fun setAmbientSound(sound: AmbientSound, volume: Float) {
        currentAmbient = sound
        currentVolume = volume
    }

    override fun pauseAmbient() = Unit
    override fun resumeAmbient() = Unit
    override fun release() = Unit
}

/**
 * Recording test double for [HapticEngine].
 */
class FakeHapticEngine : HapticEngine {
    val emittedPulses = mutableListOf<HapticPulseType>()

    override fun performPulse(
        pulseType: HapticPulseType,
        isEnabled: Boolean,
        strength: HapticStrength
    ) {
        if (isEnabled && strength != HapticStrength.OFF) {
            emittedPulses.add(pulseType)
        }
    }
}

/**
 * In-memory [PreferencesRepository] test double with configurable write-failure injection.
 */
class FakePreferencesRepository(
    initialPreferences: AppPreferences = AppPreferences()
) : PreferencesRepository {

    private val backingFlow = MutableStateFlow(initialPreferences)
    var shouldThrowOnWrite: Boolean = false

    override val preferencesFlow: Flow<AppPreferences> = backingFlow

    override suspend fun updateThemeMode(themeMode: ThemeMode) =
        mutate { copy(themeMode = themeMode) }

    override suspend fun updateHapticsEnabled(isEnabled: Boolean) =
        mutate { copy(isHapticsEnabled = isEnabled) }

    override suspend fun updateHapticStrength(strength: HapticStrength) =
        mutate { copy(hapticStrength = strength) }

    override suspend fun updateSoundEnabled(isEnabled: Boolean) =
        mutate { copy(isSoundEnabled = isEnabled) }

    override suspend fun updateAmbientVolume(volume: Float) =
        mutate { copy(ambientVolume = volume.coerceIn(0f, 1f)) }

    override suspend fun updateAutoTapBpm(bpm: Int) =
        mutate { copy(autoTapBpm = bpm) }

    override suspend fun updateFloatingTextEnabled(isEnabled: Boolean) =
        mutate { copy(isFloatingTextEnabled = isEnabled) }

    override suspend fun updateCritEnabled(isEnabled: Boolean) =
        mutate { copy(isCritEnabled = isEnabled) }

    override suspend fun updateReducedMotion(isReduced: Boolean) =
        mutate { copy(isReducedMotion = isReduced) }

    private fun mutate(transform: AppPreferences.() -> AppPreferences) {
        if (shouldThrowOnWrite) {
            throw IOException("Simulated write failure")
        }
        backingFlow.update { it.transform() }
    }
}

/**
 * In-memory [WoodenFishRepository] test double mirroring domain mutations cleanly.
 */
class FakeWoodenFishRepository(
    initialState: WoodenFishState = WoodenFishState(lastActiveDateKey = "2026-12-03"),
    private val timeProvider: TimeProvider = FakeTimeProvider()
) : WoodenFishRepository {

    private val backingFlow = MutableStateFlow(initialState)
    var shouldThrowOnReset: Boolean = false

    override val stateFlow: Flow<WoodenFishState> = backingFlow

    override suspend fun recordTap(context: TapContext): TapOutcome {
        val outcome = CultivationEngine.processTap(
            rawState = backingFlow.value,
            context = context,
            todayDateKey = timeProvider.todayDateKey()
        )
        backingFlow.value = outcome.updatedState
        return outcome
    }

    override suspend fun selectOrUnlockSkin(
        skin: WoodenFishSkin
    ): SanctuaryActionResult<WoodenFishSkin> {
        val current = backingFlow.value
        if (skin in current.unlockedSkins) {
            backingFlow.value = current.copy(selectedSkin = skin)
            return SanctuaryActionResult.Success(skin)
        }
        if (current.meritBalance < skin.unlockCost) {
            return SanctuaryActionResult.Rejected("功德不足")
        }
        val candidate = current.copy(
            meritBalance = current.meritBalance - skin.unlockCost,
            unlockedSkins = current.unlockedSkins + skin,
            selectedSkin = skin
        )
        backingFlow.value = candidate.copy(
            unlockedAchievements = candidate.unlockedAchievements +
                CultivationEngine.evaluateNewAchievements(candidate)
        )
        return SanctuaryActionResult.Success(skin)
    }

    override suspend fun selectTimbre(timbre: SoundTimbre) {
        backingFlow.update { it.copy(selectedTimbre = timbre) }
    }

    override suspend fun selectAmbient(ambientSound: AmbientSound) {
        backingFlow.update { it.copy(selectedAmbient = ambientSound) }
    }

    override suspend fun selectMantraCategory(category: MantraCategory) {
        backingFlow.update { it.copy(selectedMantraCategory = category, mantraCursor = 0) }
    }

    override suspend fun addCustomMantra(phrase: String): SanctuaryActionResult<Unit> {
        val cleaned = phrase.trim()
        if (cleaned.isEmpty()) return SanctuaryActionResult.Rejected("词条不能为空")
        backingFlow.update {
            it.copy(
                customMantras = it.customMantras + cleaned,
                selectedMantraCategory = MantraCategory.CUSTOM
            )
        }
        return SanctuaryActionResult.Success(Unit)
    }

    override suspend fun removeCustomMantra(phrase: String) {
        backingFlow.update {
            if (it.customMantras.size <= 1) it
            else it.copy(customMantras = it.customMantras.filterNot { item -> item == phrase })
        }
    }

    override suspend fun updateGoalTarget(target: Int) {
        backingFlow.update { it.copy(goalTarget = target, goalProgress = 0) }
    }

    override suspend fun drawFortune(seedIndex: Int): SanctuaryActionResult<FortuneSlip> {
        val today = timeProvider.todayDateKey()
        val current = backingFlow.value
        val cost = if (current.lastFortuneDateKey != today) 0 else WoodenFishState.FORTUNE_DRAW_COST
        if (current.meritBalance < cost) {
            return SanctuaryActionResult.Rejected("功德不足")
        }
        val slip = CultivationEngine.generateFortuneSlip(seedIndex, today)
        backingFlow.value = current.copy(
            meritBalance = current.meritBalance - cost,
            fortuneHistory = listOf(slip) + current.fortuneHistory,
            lastFortuneDateKey = today
        )
        return SanctuaryActionResult.Success(slip)
    }

    override suspend fun claimDailyQuest(quest: DailyQuestType): SanctuaryActionResult<Int> {
        val today = timeProvider.todayDateKey()
        val current = backingFlow.value
        val status = CultivationEngine.evaluateDailyQuests(current, today)
            .firstOrNull { it.quest == quest }
        if (status == null || !status.canClaim) {
            return SanctuaryActionResult.Rejected("不可领取")
        }
        backingFlow.value = current.copy(
            totalMerit = current.totalMerit + quest.rewardMerit,
            meritBalance = current.meritBalance + quest.rewardMerit,
            todayMerit = current.todayMerit + quest.rewardMerit,
            claimedDailyQuests = current.claimedDailyQuests + quest
        )
        return SanctuaryActionResult.Success(quest.rewardMerit)
    }

    override suspend fun addDedicationWish(
        text: String,
        tag: String
    ): SanctuaryActionResult<Unit> {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return SanctuaryActionResult.Rejected("请输入祈愿内容")
        val current = backingFlow.value
        if (current.meritBalance < WoodenFishState.WISH_DEDICATION_COST) {
            return SanctuaryActionResult.Rejected("功德余额不足")
        }
        val wish = DedicationWish(
            id = "w-${current.wishes.size + 1}",
            text = cleaned,
            meritDedicated = WoodenFishState.WISH_DEDICATION_COST,
            createdAtMillis = timeProvider.nowMillis(),
            tag = tag
        )
        backingFlow.value = current.copy(
            meritBalance = current.meritBalance - WoodenFishState.WISH_DEDICATION_COST,
            todayWishCount = current.todayWishCount + 1,
            wishes = listOf(wish) + current.wishes
        )
        return SanctuaryActionResult.Success(Unit)
    }

    override suspend fun resetProgress() {
        if (shouldThrowOnReset) throw IOException("Simulated reset failure")
        backingFlow.value = WoodenFishState(lastActiveDateKey = timeProvider.todayDateKey())
    }
}
