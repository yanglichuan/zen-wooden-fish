package com.zenfish.app.domain.model

/**
 * Daily quest definitions automatically tracked across user interactions.
 */
enum class DailyQuestType(
    val storageKey: String,
    val title: String,
    val description: String,
    val targetCount: Int,
    val rewardMerit: Int
) {
    TAP_COUNT_30("tap_30", "晨课三十叩", "今日累计敲击木鱼 30 次", 30, 20),
    COMBO_15("combo_15", "心流连击", "达成一次 15 连击以上", 15, 25),
    DRAW_FORTUNE("draw_fortune", "今日问卜", "抽取一次每日灵签", 1, 15),
    COMPLETE_GOAL_ROUND("complete_goal", "珠圆玉润", "在定数持诵模式下完成一轮", 1, 35),
    DEDICATE_WISH("dedicate_wish", "一念回向", "在祈愿墙发布一条功德回向", 1, 20);

    companion object {
        /** Resolves a persisted key into [DailyQuestType], or null when unknown. */
        fun fromStorageKey(rawKey: String?): DailyQuestType? {
            return entries.firstOrNull { it.storageKey == rawKey }
        }
    }
}

/**
 * Snapshot of a daily quest with computed completion and claim flags.
 */
data class DailyQuestStatus(
    val quest: DailyQuestType,
    val currentProgress: Int,
    val isCompleted: Boolean,
    val isClaimed: Boolean
) {
    val canClaim: Boolean
        get() = isCompleted && !isClaimed
}

/**
 * Permanent milestone badges earned across all sessions.
 */
enum class AchievementType(
    val storageKey: String,
    val title: String,
    val description: String
) {
    FIRST_TAP("first_tap", "初叩禅音", "完成第一次木鱼敲击"),
    COMBO_30("combo_30", "指尖如飞", "单次连续敲击达到 30 连击"),
    TOTAL_108("total_108", "百八清净", "累计功德突破 108"),
    TOTAL_1000("total_1000", "千锤百炼", "累计功德突破 1000"),
    COLLECT_ALL_SKINS("collect_skins", "法器藏家", "解锁全部 6 款木鱼皮肤"),
    FORTUNE_SEEKER("fortune_seeker", "灵签问禅", "累计抽取 3 次每日灵签"),
    BUG_FREE_BLESSING("bug_free", "代码无 Bug", "使用「码农护体」词库敲击过木鱼"),
    WISH_MAKER("wish_maker", "愿力灯明", "在祈愿墙写下至少一条心愿");

    companion object {
        /** Resolves a persisted key into [AchievementType], or null when unknown. */
        fun fromStorageKey(rawKey: String?): AchievementType? {
            return entries.firstOrNull { it.storageKey == rawKey }
        }
    }
}

/**
 * Fortune slip luck tiers.
 */
enum class FortuneGrade(val label: String) {
    SUPREME("上上签 · 大吉"),
    HIGH("上签 · 吉"),
    MEDIUM("中吉 · 顺遂"),
    PEACE("禅意 · 平和")
}

/**
 * Illustrated fortune slip drawn from the daily bamboo cylinder.
 */
data class FortuneSlip(
    val id: String,
    val grade: FortuneGrade,
    val title: String,
    val poem: String,
    val luckyColor: String,
    val luckyDirection: String,
    val goodFor: String,
    val avoidFor: String,
    val drawnDateKey: String
)

/**
 * A user-authored wish blessed by dedicating spendable merit.
 */
data class DedicationWish(
    val id: String,
    val text: String,
    val meritDedicated: Int,
    val createdAtMillis: Long,
    val tag: String
)

/**
 * One day's aggregated merit value for charting recent history.
 */
data class DailyMeritPoint(
    val dateKey: String,
    val shortLabel: String,
    val merit: Int
)

/**
 * Complete persisted progression and configuration state of the Wooden Fish sanctuary.
 */
data class WoodenFishState(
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
    val selectedSkin: WoodenFishSkin = WoodenFishSkin.SANDALWOOD,
    val unlockedSkins: Set<WoodenFishSkin> = setOf(
        WoodenFishSkin.SANDALWOOD,
        WoodenFishSkin.CYBER_NEON
    ),
    val selectedTimbre: SoundTimbre = SoundTimbre.TEMPLE_WOOD,
    val selectedAmbient: AmbientSound = AmbientSound.NONE,
    val selectedMantraCategory: MantraCategory = MantraCategory.CLASSIC,
    val customMantras: List<String> = listOf("万事胜意", "Bug 清零", "平安喜乐"),
    val mantraCursor: Int = 0,
    val goalTarget: Int = DEFAULT_GOAL_TARGET,
    val goalProgress: Int = 0,
    val lastActiveDateKey: String = "",
    val dailyHistoryMap: Map<String, Int> = emptyMap(),
    val claimedDailyQuests: Set<DailyQuestType> = emptySet(),
    val unlockedAchievements: Set<AchievementType> = emptySet(),
    val fortuneHistory: List<FortuneSlip> = emptyList(),
    val lastFortuneDateKey: String = "",
    val wishes: List<DedicationWish> = emptyList()
) {
    companion object {
        const val DEFAULT_GOAL_TARGET: Int = 108
        const val FORTUNE_DRAW_COST: Int = 10
        const val WISH_DEDICATION_COST: Int = 20
        const val MAX_HISTORY_DAYS: Int = 14
        const val MAX_FORTUNE_HISTORY: Int = 30
        const val MAX_WISH_COUNT: Int = 50
    }
}

/**
 * Contextual inputs for evaluating a single wooden fish strike.
 */
data class TapContext(
    val comboCount: Int,
    val isGoldenBlessingActive: Boolean,
    val isBreathAligned: Boolean,
    val tapMode: TapMode,
    val isCritEnabled: Boolean,
    val critRoll: Float
)

/**
 * Pure domain outcome returned after processing a wooden fish tap.
 */
data class TapOutcome(
    val updatedState: WoodenFishState,
    val meritGained: Int,
    val multiplier: Int,
    val isCrit: Boolean,
    val isGoldenBlessingTriggered: Boolean,
    val isGoalRoundCompleted: Boolean,
    val floatingText: String,
    val newlyUnlockedAchievements: List<AchievementType>
)
