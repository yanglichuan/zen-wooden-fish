package com.zenfish.app.ui.screens.records

import com.zenfish.app.domain.model.AchievementType
import com.zenfish.app.domain.model.CultivationRank
import com.zenfish.app.domain.model.DailyMeritPoint
import com.zenfish.app.domain.model.DailyQuestStatus
import com.zenfish.app.domain.model.DedicationWish

/**
 * Immutable UI state for the Cultivation Records, Quests, Badges, and Wish Wall screen.
 */
data class RecordsUiState(
    val rank: CultivationRank = CultivationRank.NOVICE,
    val nextRank: CultivationRank? = CultivationRank.BELL_KEEPER,
    val rankProgress: Float = 0f,
    val totalMerit: Int = 0,
    val meritBalance: Int = 0,
    val todayMerit: Int = 0,
    val totalTaps: Int = 0,
    val bestCombo: Int = 0,
    val completedGoalRounds: Int = 0,
    val recentDailyPoints: List<DailyMeritPoint> = emptyList(),
    val dailyQuests: List<DailyQuestStatus> = emptyList(),
    val unlockedAchievements: Set<AchievementType> = emptySet(),
    val wishes: List<DedicationWish> = emptyList(),
    val wishDraft: String = "",
    val selectedWishTag: String = "无Bug",
    val feedbackMessage: String? = null
)
