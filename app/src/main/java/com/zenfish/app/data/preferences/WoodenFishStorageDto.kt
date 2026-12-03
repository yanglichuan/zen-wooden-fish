package com.zenfish.app.data.preferences

import com.zenfish.app.domain.model.AchievementType
import com.zenfish.app.domain.model.AmbientSound
import com.zenfish.app.domain.model.DailyQuestType
import com.zenfish.app.domain.model.DedicationWish
import com.zenfish.app.domain.model.FortuneGrade
import com.zenfish.app.domain.model.FortuneSlip
import com.zenfish.app.domain.model.MantraCategory
import com.zenfish.app.domain.model.SoundTimbre
import com.zenfish.app.domain.model.WoodenFishSkin
import com.zenfish.app.domain.model.WoodenFishState
import kotlinx.serialization.Serializable

/**
 * Serialized storage representation of [WoodenFishState] decoupling domain models from JSON schema.
 */
@Serializable
data class WoodenFishStorageDto(
    val totalMerit: Int = 0,
    val meritBalance: Int = 0,
    val todayMerit: Int = 0,
    val todayTapCount: Int = 0,
    val totalTaps: Int = 0,
    val bestCombo: Int = 0,
    val todayBestCombo: Int = 0,
    val completedGoalRounds: Int = 0,
    val todayCompletedGoalRounds: Int = 0,
    val todayWishCount: Int = 0,
    val selectedSkin: String = WoodenFishSkin.SANDALWOOD.storageKey,
    val unlockedSkins: List<String> = listOf(
        WoodenFishSkin.SANDALWOOD.storageKey,
        WoodenFishSkin.CYBER_NEON.storageKey
    ),
    val selectedTimbre: String = SoundTimbre.TEMPLE_WOOD.storageKey,
    val selectedAmbient: String = AmbientSound.NONE.storageKey,
    val selectedMantraCategory: String = MantraCategory.CLASSIC.storageKey,
    val customMantras: List<String> = listOf("万事胜意", "Bug 清零", "平安喜乐"),
    val mantraCursor: Int = 0,
    val goalTarget: Int = WoodenFishState.DEFAULT_GOAL_TARGET,
    val goalProgress: Int = 0,
    val lastActiveDateKey: String = "",
    val dailyHistoryMap: Map<String, Int> = emptyMap(),
    val claimedDailyQuests: List<String> = emptyList(),
    val unlockedAchievements: List<String> = emptyList(),
    val fortuneHistory: List<FortuneSlipDto> = emptyList(),
    val lastFortuneDateKey: String = "",
    val wishes: List<DedicationWishDto> = emptyList()
)

@Serializable
data class FortuneSlipDto(
    val id: String,
    val grade: String,
    val title: String,
    val poem: String,
    val luckyColor: String,
    val luckyDirection: String,
    val goodFor: String,
    val avoidFor: String,
    val drawnDateKey: String
)

@Serializable
data class DedicationWishDto(
    val id: String,
    val text: String,
    val meritDedicated: Int,
    val createdAtMillis: Long,
    val tag: String
)

/** Converts persisted [WoodenFishStorageDto] into pure domain [WoodenFishState]. */
fun WoodenFishStorageDto.toDomain(): WoodenFishState {
    val unlocked = unlockedSkins
        .map(WoodenFishSkin::fromStorageKey)
        .toMutableSet()
        .apply {
            add(WoodenFishSkin.SANDALWOOD)
            add(WoodenFishSkin.CYBER_NEON)
        }
    return WoodenFishState(
        totalMerit = totalMerit.coerceAtLeast(0),
        meritBalance = meritBalance.coerceAtLeast(0),
        todayMerit = todayMerit.coerceAtLeast(0),
        todayTapCount = todayTapCount.coerceAtLeast(0),
        totalTaps = totalTaps.coerceAtLeast(0),
        bestCombo = bestCombo.coerceAtLeast(0),
        todayBestCombo = todayBestCombo.coerceAtLeast(0),
        completedGoalRounds = completedGoalRounds.coerceAtLeast(0),
        todayCompletedGoalRounds = todayCompletedGoalRounds.coerceAtLeast(0),
        todayWishCount = todayWishCount.coerceAtLeast(0),
        selectedSkin = WoodenFishSkin.fromStorageKey(selectedSkin),
        unlockedSkins = unlocked,
        selectedTimbre = SoundTimbre.fromStorageKey(selectedTimbre),
        selectedAmbient = AmbientSound.fromStorageKey(selectedAmbient),
        selectedMantraCategory = MantraCategory.fromStorageKey(selectedMantraCategory),
        customMantras = customMantras.filter { it.isNotBlank() }.ifEmpty { listOf("万事胜意") },
        mantraCursor = mantraCursor.coerceAtLeast(0),
        goalTarget = goalTarget.coerceIn(9, 1080),
        goalProgress = goalProgress.coerceAtLeast(0),
        lastActiveDateKey = lastActiveDateKey,
        dailyHistoryMap = dailyHistoryMap,
        claimedDailyQuests = claimedDailyQuests
            .mapNotNull(DailyQuestType::fromStorageKey)
            .toSet(),
        unlockedAchievements = unlockedAchievements
            .mapNotNull(AchievementType::fromStorageKey)
            .toSet(),
        fortuneHistory = fortuneHistory.map { it.toDomain() },
        lastFortuneDateKey = lastFortuneDateKey,
        wishes = wishes.map { it.toDomain() }
    )
}

/** Converts pure domain [WoodenFishState] into serializable [WoodenFishStorageDto]. */
fun WoodenFishState.toStorageDto(): WoodenFishStorageDto {
    return WoodenFishStorageDto(
        totalMerit = totalMerit,
        meritBalance = meritBalance,
        todayMerit = todayMerit,
        todayTapCount = todayTapCount,
        totalTaps = totalTaps,
        bestCombo = bestCombo,
        todayBestCombo = todayBestCombo,
        completedGoalRounds = completedGoalRounds,
        todayCompletedGoalRounds = todayCompletedGoalRounds,
        todayWishCount = todayWishCount,
        selectedSkin = selectedSkin.storageKey,
        unlockedSkins = unlockedSkins.map { it.storageKey },
        selectedTimbre = selectedTimbre.storageKey,
        selectedAmbient = selectedAmbient.storageKey,
        selectedMantraCategory = selectedMantraCategory.storageKey,
        customMantras = customMantras,
        mantraCursor = mantraCursor,
        goalTarget = goalTarget,
        goalProgress = goalProgress,
        lastActiveDateKey = lastActiveDateKey,
        dailyHistoryMap = dailyHistoryMap,
        claimedDailyQuests = claimedDailyQuests.map { it.storageKey },
        unlockedAchievements = unlockedAchievements.map { it.storageKey },
        fortuneHistory = fortuneHistory.map { it.toDto() },
        lastFortuneDateKey = lastFortuneDateKey,
        wishes = wishes.map { it.toDto() }
    )
}

private fun FortuneSlipDto.toDomain(): FortuneSlip {
    val parsedGrade = FortuneGrade.entries.firstOrNull { it.name == grade } ?: FortuneGrade.PEACE
    return FortuneSlip(
        id = id,
        grade = parsedGrade,
        title = title,
        poem = poem,
        luckyColor = luckyColor,
        luckyDirection = luckyDirection,
        goodFor = goodFor,
        avoidFor = avoidFor,
        drawnDateKey = drawnDateKey
    )
}

private fun FortuneSlip.toDto(): FortuneSlipDto {
    return FortuneSlipDto(
        id = id,
        grade = grade.name,
        title = title,
        poem = poem,
        luckyColor = luckyColor,
        luckyDirection = luckyDirection,
        goodFor = goodFor,
        avoidFor = avoidFor,
        drawnDateKey = drawnDateKey
    )
}

private fun DedicationWishDto.toDomain(): DedicationWish {
    return DedicationWish(
        id = id,
        text = text,
        meritDedicated = meritDedicated,
        createdAtMillis = createdAtMillis,
        tag = tag
    )
}

private fun DedicationWish.toDto(): DedicationWishDto {
    return DedicationWishDto(
        id = id,
        text = text,
        meritDedicated = meritDedicated,
        createdAtMillis = createdAtMillis,
        tag = tag
    )
}
