package com.zenfish.app.domain.service

import com.zenfish.app.domain.model.AchievementType
import com.zenfish.app.domain.model.CultivationRank
import com.zenfish.app.domain.model.DailyQuestType
import com.zenfish.app.domain.model.MantraCategory
import com.zenfish.app.domain.model.TapContext
import com.zenfish.app.domain.model.TapMode
import com.zenfish.app.domain.model.TapOutcome
import com.zenfish.app.domain.model.WoodenFishSkin
import com.zenfish.app.domain.model.WoodenFishState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CultivationEngineTest {

    @Test
    fun `combo multipliers scale cleanly across tiers`() {
        assertEquals(1, CultivationEngine.resolveComboMultiplier(1))
        assertEquals(1, CultivationEngine.resolveComboMultiplier(9))
        assertEquals(2, CultivationEngine.resolveComboMultiplier(10))
        assertEquals(3, CultivationEngine.resolveComboMultiplier(25))
        assertEquals(5, CultivationEngine.resolveComboMultiplier(50))
    }

    @Test
    fun `processTap computes crit, golden blessing, and goal completion bonuses`() {
        val initial = WoodenFishState(
            totalMerit = 100,
            meritBalance = 100,
            goalTarget = 27,
            goalProgress = 26,
            lastActiveDateKey = "2026-12-03"
        )
        val outcome: TapOutcome = CultivationEngine.processTap(
            rawState = initial,
            context = TapContext(
                comboCount = 12, // 2x multiplier
                isGoldenBlessingActive = false,
                isBreathAligned = false,
                tapMode = TapMode.GOAL_108,
                isCritEnabled = true,
                critRoll = 0.01f // triggers both crit (2x) and golden blessing (2x)
            ),
            todayDateKey = "2026-12-03"
        )

        // 1 * 2 (combo) * 2 (blessing) * 2 (crit) = 8 + 18 goal completion = 26
        assertTrue(outcome.isCrit)
        assertTrue(outcome.isGoldenBlessingTriggered)
        assertTrue(outcome.isGoalRoundCompleted)
        assertEquals(26, outcome.meritGained)
        assertEquals(0, outcome.updatedState.goalProgress)
        assertEquals(1, outcome.updatedState.completedGoalRounds)
        assertEquals(126, outcome.updatedState.totalMerit)
        assertTrue(AchievementType.FIRST_TAP in outcome.newlyUnlockedAchievements)
        assertTrue(AchievementType.TOTAL_108 in outcome.newlyUnlockedAchievements)
    }

    @Test
    fun `negative suffix mantra formats cleanly without double sign`() {
        val text = CultivationEngine.formatFloatingMantra(
            phrase = "Bug -",
            meritGained = 3,
            isCrit = false,
            isBreathAligned = true
        )
        assertEquals("Bug -3 · 心流", text)
    }

    @Test
    fun `day rollover resets daily stats while preserving lifetime totals`() {
        val yesterday = WoodenFishState(
            totalMerit = 500,
            meritBalance = 240,
            todayMerit = 90,
            todayTapCount = 45,
            todayBestCombo = 20,
            claimedDailyQuests = setOf(DailyQuestType.TAP_COUNT_30),
            lastActiveDateKey = "2026-12-02"
        )

        val rolled = CultivationEngine.ensureCurrentDay(yesterday, "2026-12-03")
        assertEquals(500, rolled.totalMerit)
        assertEquals(240, rolled.meritBalance)
        assertEquals(0, rolled.todayMerit)
        assertEquals(0, rolled.todayTapCount)
        assertEquals(0, rolled.todayBestCombo)
        assertTrue(rolled.claimedDailyQuests.isEmpty())
        assertEquals("2026-12-03", rolled.lastActiveDateKey)
    }

    @Test
    fun `programmer mantra tap unlocks bug free achievement`() {
        val state = WoodenFishState(
            selectedMantraCategory = MantraCategory.PROGRAMMER,
            lastActiveDateKey = "2026-12-03"
        )
        val outcome = CultivationEngine.processTap(
            rawState = state,
            context = TapContext(
                comboCount = 1,
                isGoldenBlessingActive = false,
                isBreathAligned = false,
                tapMode = TapMode.FREE,
                isCritEnabled = false,
                critRoll = 0.99f
            ),
            todayDateKey = "2026-12-03"
        )
        assertTrue(AchievementType.BUG_FREE_BLESSING in outcome.updatedState.unlockedAchievements)
        assertFalse(outcome.isCrit)
    }

    @Test
    fun `rank progress and collect-all-skins evaluation behave at boundaries`() {
        assertEquals(CultivationRank.NOVICE, CultivationRank.forTotalMerit(0))
        assertEquals(CultivationRank.DIGITAL_SAGE, CultivationRank.forTotalMerit(3500))
        assertEquals(1f, CultivationEngine.calculateRankProgress(3500), 0.001f)
        assertEquals(0.5f, CultivationEngine.calculateRankProgress(30), 0.001f)

        val fullSkinsState = WoodenFishState(
            unlockedSkins = WoodenFishSkin.entries.toSet()
        )
        val badges = CultivationEngine.evaluateNewAchievements(fullSkinsState)
        assertTrue(AchievementType.COLLECT_ALL_SKINS in badges)
    }
}
