package com.zenfish.app.domain.service

import com.zenfish.app.domain.model.AchievementType
import com.zenfish.app.domain.model.CultivationRank
import com.zenfish.app.domain.model.DailyMeritPoint
import com.zenfish.app.domain.model.DailyQuestStatus
import com.zenfish.app.domain.model.DailyQuestType
import com.zenfish.app.domain.model.FortuneGrade
import com.zenfish.app.domain.model.FortuneSlip
import com.zenfish.app.domain.model.MantraCategory
import com.zenfish.app.domain.model.TapContext
import com.zenfish.app.domain.model.TapMode
import com.zenfish.app.domain.model.TapOutcome
import com.zenfish.app.domain.model.WoodenFishSkin
import com.zenfish.app.domain.model.WoodenFishState

/**
 * Pure domain service encapsulating merit calculation, combo multipliers,
 * daily rollover, quest evaluation, achievements, and fortune slips.
 */
object CultivationEngine {

    private const val COMBO_TIER_2 = 10
    private const val COMBO_TIER_3 = 25
    private const val COMBO_TIER_5 = 50
    private const val CRIT_THRESHOLD = 0.08f
    private const val GOLDEN_BLESSING_THRESHOLD = 0.025f
    private const val CRIT_BONUS_MULTIPLIER = 2
    private const val BREATH_BONUS_MERIT = 3
    private const val GOAL_COMPLETION_BONUS = 18

    /** Ensures daily counters reset cleanly when crossing calendar days. */
    fun ensureCurrentDay(state: WoodenFishState, todayDateKey: String): WoodenFishState {
        if (state.lastActiveDateKey == todayDateKey) {
            return state
        }
        return state.copy(
            todayMerit = 0,
            todayTapCount = 0,
            todayBestCombo = 0,
            todayCompletedGoalRounds = 0,
            todayWishCount = 0,
            claimedDailyQuests = emptySet(),
            lastActiveDateKey = todayDateKey
        )
    }

    /** Computes the combo multiplier tier for a given streak length. */
    fun resolveComboMultiplier(comboCount: Int): Int {
        return when {
            comboCount >= COMBO_TIER_5 -> 5
            comboCount >= COMBO_TIER_3 -> 3
            comboCount >= COMBO_TIER_2 -> 2
            else -> 1
        }
    }

    /** Evaluates a wooden fish strike and produces an immutable [TapOutcome]. */
    fun processTap(
        rawState: WoodenFishState,
        context: TapContext,
        todayDateKey: String
    ): TapOutcome {
        val state = ensureCurrentDay(rawState, todayDateKey)
        val comboMultiplier = resolveComboMultiplier(context.comboCount)
        val isCrit = context.isCritEnabled && context.critRoll < CRIT_THRESHOLD
        val blessingTriggered = !context.isGoldenBlessingActive &&
            context.isCritEnabled &&
            context.critRoll < GOLDEN_BLESSING_THRESHOLD

        val baseMerit = if (context.tapMode == TapMode.BREATH_RHYTHM && context.isBreathAligned) {
            BREATH_BONUS_MERIT
        } else {
            1
        }
        val blessingFactor = if (context.isGoldenBlessingActive || blessingTriggered) 2 else 1
        val critFactor = if (isCrit) CRIT_BONUS_MULTIPLIER else 1
        val tapMerit = baseMerit * comboMultiplier * blessingFactor * critFactor

        val (nextGoalProgress, completedRound) = advanceGoalProgress(state, context.tapMode)
        val totalGained = tapMerit + if (completedRound) GOAL_COMPLETION_BONUS else 0

        val phrase = pickNextMantraPhrase(state)
        val floatingText = formatFloatingMantra(
            phrase = phrase,
            meritGained = tapMerit,
            isCrit = isCrit,
            isBreathAligned = context.tapMode == TapMode.BREATH_RHYTHM && context.isBreathAligned
        )

        val updatedHistory = state.dailyHistoryMap.toMutableMap().apply {
            this[todayDateKey] = (this[todayDateKey] ?: 0) + totalGained
        }.pruneOldDays(WoodenFishState.MAX_HISTORY_DAYS)

        val candidateState = state.copy(
            totalMerit = state.totalMerit + totalGained,
            meritBalance = state.meritBalance + totalGained,
            todayMerit = state.todayMerit + totalGained,
            todayTapCount = state.todayTapCount + 1,
            totalTaps = state.totalTaps + 1,
            bestCombo = maxOf(state.bestCombo, context.comboCount),
            todayBestCombo = maxOf(state.todayBestCombo, context.comboCount),
            completedGoalRounds = state.completedGoalRounds + if (completedRound) 1 else 0,
            todayCompletedGoalRounds = state.todayCompletedGoalRounds + if (completedRound) 1 else 0,
            goalProgress = nextGoalProgress,
            mantraCursor = state.mantraCursor + 1,
            dailyHistoryMap = updatedHistory
        )

        val newlyUnlocked = evaluateNewAchievements(candidateState)
        val finalState = candidateState.copy(
            unlockedAchievements = candidateState.unlockedAchievements + newlyUnlocked
        )

        return TapOutcome(
            updatedState = finalState,
            meritGained = totalGained,
            multiplier = comboMultiplier,
            isCrit = isCrit,
            isGoldenBlessingTriggered = blessingTriggered,
            isGoalRoundCompleted = completedRound,
            floatingText = floatingText,
            newlyUnlockedAchievements = newlyUnlocked
        )
    }

    /** Formats a floating merit popup label respecting negative-prefix phrases like `"Bug -"`. */
    fun formatFloatingMantra(
        phrase: String,
        meritGained: Int,
        isCrit: Boolean,
        isBreathAligned: Boolean
    ): String {
        val baseText = if (phrase.endsWith("-")) {
            "$phrase$meritGained"
        } else {
            "$phrase +$meritGained"
        }
        return when {
            isCrit -> "$baseText ✨暴击"
            isBreathAligned -> "$baseText · 心流"
            else -> baseText
        }
    }

    /** Picks the active mantra phrase based on [WoodenFishState.mantraCursor]. */
    fun pickNextMantraPhrase(state: WoodenFishState): String {
        val pool = resolveMantraPool(state)
        return pool[state.mantraCursor.mod(pool.size)]
    }

    /** Returns the effective list of phrases for the current mantra category. */
    fun resolveMantraPool(state: WoodenFishState): List<String> {
        val categoryPhrases = state.selectedMantraCategory.phrases
        if (state.selectedMantraCategory == MantraCategory.CUSTOM) {
            return state.customMantras.ifEmpty { listOf("功德") }
        }
        return categoryPhrases.ifEmpty { listOf("功德") }
    }

    /** Evaluates all permanent achievements unlocked by [state]. */
    fun evaluateNewAchievements(state: WoodenFishState): List<AchievementType> {
        val unlocked = state.unlockedAchievements
        val earned = mutableListOf<AchievementType>()

        fun check(type: AchievementType, condition: Boolean) {
            if (type !in unlocked && condition) {
                earned.add(type)
            }
        }

        check(AchievementType.FIRST_TAP, state.totalTaps >= 1)
        check(AchievementType.COMBO_30, state.bestCombo >= 30)
        check(AchievementType.TOTAL_108, state.totalMerit >= 108)
        check(AchievementType.TOTAL_1000, state.totalMerit >= 1000)
        check(
            AchievementType.COLLECT_ALL_SKINS,
            state.unlockedSkins.containsAll(WoodenFishSkin.entries)
        )
        check(AchievementType.FORTUNE_SEEKER, state.fortuneHistory.size >= 3)
        check(
            AchievementType.BUG_FREE_BLESSING,
            state.totalTaps >= 1 && state.selectedMantraCategory == MantraCategory.PROGRAMMER
        )
        check(AchievementType.WISH_MAKER, state.wishes.isNotEmpty())
        return earned
    }

    /** Builds daily quest progress rows for the active day. */
    fun evaluateDailyQuests(
        rawState: WoodenFishState,
        todayDateKey: String
    ): List<DailyQuestStatus> {
        val state = ensureCurrentDay(rawState, todayDateKey)
        return DailyQuestType.entries.map { quest ->
            val progress = resolveQuestProgress(state, quest, todayDateKey)
            DailyQuestStatus(
                quest = quest,
                currentProgress = progress.coerceAtMost(quest.targetCount),
                isCompleted = progress >= quest.targetCount,
                isClaimed = quest in state.claimedDailyQuests
            )
        }
    }

    /** Computes fraction `[0f, 1f]` towards the next [CultivationRank]. */
    fun calculateRankProgress(totalMerit: Int): Float {
        val current = CultivationRank.forTotalMerit(totalMerit)
        val next = CultivationRank.nextRank(current) ?: return 1f
        val span = (next.requiredTotalMerit - current.requiredTotalMerit).coerceAtLeast(1)
        val progress = (totalMerit - current.requiredTotalMerit).coerceIn(0, span)
        return progress.toFloat() / span.toFloat()
    }

    /** Maps the recent date keys into chart points with compact `MM/dd` labels. */
    fun buildRecentDailyPoints(
        dailyHistoryMap: Map<String, Int>,
        recentDateKeys: List<String>
    ): List<DailyMeritPoint> {
        return recentDateKeys.map { dateKey ->
            val shortLabel = if (dateKey.length >= 10) {
                dateKey.substring(5, 10).replace('-', '/')
            } else {
                dateKey
            }
            DailyMeritPoint(
                dateKey = dateKey,
                shortLabel = shortLabel,
                merit = dailyHistoryMap[dateKey] ?: 0
            )
        }
    }

    /** Selects a fortune slip from the curated catalog using [seedIndex]. */
    fun generateFortuneSlip(seedIndex: Int, todayDateKey: String): FortuneSlip {
        val template = FORTUNE_CATALOG[seedIndex.mod(FORTUNE_CATALOG.size)]
        return template.copy(drawnDateKey = todayDateKey)
    }

    private fun advanceGoalProgress(
        state: WoodenFishState,
        tapMode: TapMode
    ): Pair<Int, Boolean> {
        if (tapMode != TapMode.GOAL_108) {
            return state.goalProgress to false
        }
        val target = state.goalTarget.coerceAtLeast(1)
        val incremented = state.goalProgress + 1
        return if (incremented >= target) {
            0 to true
        } else {
            incremented to false
        }
    }

    private fun resolveQuestProgress(
        state: WoodenFishState,
        quest: DailyQuestType,
        todayDateKey: String
    ): Int {
        return when (quest) {
            DailyQuestType.TAP_COUNT_30 -> state.todayTapCount
            DailyQuestType.COMBO_15 -> state.todayBestCombo
            DailyQuestType.DRAW_FORTUNE -> if (state.lastFortuneDateKey == todayDateKey) 1 else 0
            DailyQuestType.COMPLETE_GOAL_ROUND -> state.todayCompletedGoalRounds
            DailyQuestType.DEDICATE_WISH -> state.todayWishCount
        }
    }

    private fun MutableMap<String, Int>.pruneOldDays(maxEntries: Int): Map<String, Int> {
        if (size <= maxEntries) return toMap()
        val keysToKeep = keys.sorted().takeLast(maxEntries).toSet()
        return filterKeys { it in keysToKeep }
    }

    private val FORTUNE_CATALOG: List<FortuneSlip> = listOf(
        FortuneSlip(
            id = "slip_01",
            grade = FortuneGrade.SUPREME,
            title = "春风得意 · 万象更新",
            poem = "云开雾散见青天，一叩清音福自绵。\n莫问前程多少事，心灯长明照流年。",
            luckyColor = "琥珀金",
            luckyDirection = "正东",
            goodFor = "上线发布、重构核心模块、开启新计划",
            avoidFor = "自我怀疑、熬夜刷手机",
            drawnDateKey = ""
        ),
        FortuneSlip(
            id = "slip_02",
            grade = FortuneGrade.SUPREME,
            title = "莲开彼岸 · 功德圆满",
            poem = "静水深流意自闲，千锤百炼始成仙。\n今朝若有凌云志，稳步前行胜万千。",
            luckyColor = "翡翠碧",
            luckyDirection = "东南",
            goodFor = "深度专注、攻克疑难 Bug、学习新框架",
            avoidFor = "急躁提交未经测试的代码",
            drawnDateKey = ""
        ),
        FortuneSlip(
            id = "slip_03",
            grade = FortuneGrade.HIGH,
            title = "松风鹤影 · 灵感泉涌",
            poem = "松下清风拂面来，灵台澄澈绝尘埃。\n偶然妙手成佳句，不用苦思自花开。",
            luckyColor = "月牙白",
            luckyDirection = "正南",
            goodFor = "架构设计、写文档、优雅封装工具类",
            avoidFor = "过度设计、钻牛角尖",
            drawnDateKey = ""
        ),
        FortuneSlip(
            id = "slip_04",
            grade = FortuneGrade.HIGH,
            title = "玉润珠圆 · 贵人相助",
            poem = "寒潭映月影分明，竹杖芒鞋轻胜马。\n同行自有知音客，半盏清茶话平生。",
            luckyColor = "琉璃青",
            luckyDirection = "西南",
            goodFor = "团队协作、Code Review、真诚沟通",
            avoidFor = "单打独斗、拒绝反馈",
            drawnDateKey = ""
        ),
        FortuneSlip(
            id = "slip_05",
            grade = FortuneGrade.MEDIUM,
            title = "守正笃行 · 厚积薄发",
            poem = "山重水复莫惊慌，细雨润物自无声。\n今日所积点滴力，他年必作满堂春。",
            luckyColor = "檀木棕",
            luckyDirection = "西北",
            goodFor = "补充单元测试、清理技术债、整理桌面",
            avoidFor = "临时抱佛脚、频繁切换上下文",
            drawnDateKey = ""
        ),
        FortuneSlip(
            id = "slip_06",
            grade = FortuneGrade.MEDIUM,
            title = "知足常乐 · 细水长流",
            poem = "半窗日影茶烟袅，几声木鱼万虑消。\n世事何须求十全，且喜今宵月色好。",
            luckyColor = "苍穹蓝",
            luckyDirection = "正北",
            goodFor = "按时下班、散步听雨、早睡养生",
            avoidFor = "内耗焦虑、无意义加班",
            drawnDateKey = ""
        ),
        FortuneSlip(
            id = "slip_07",
            grade = FortuneGrade.SUPREME,
            title = "星汉灿烂 · 喜事临门",
            poem = "银河倒泻入梦来，金钟轻响百花开。\n好风频借青云力，捷报不久上高台。",
            luckyColor = "星耀紫",
            luckyDirection = "东北",
            goodFor = "面试答辩、产品演示、大胆表白想法",
            avoidFor = "犹豫拖延、错失良机",
            drawnDateKey = ""
        ),
        FortuneSlip(
            id = "slip_08",
            grade = FortuneGrade.PEACE,
            title = "静观其变 · 从容以待",
            poem = "潮起潮落皆有时，风止浪静看游鱼。\n暂收锋芒养神气，待得天时再展翅。",
            luckyColor = "素宣灰",
            luckyDirection = "正西",
            goodFor = "复盘总结、备份数据、呼吸冥想",
            avoidFor = "盲目跟风、周五傍晚改线上配置",
            drawnDateKey = ""
        ),
        FortuneSlip(
            id = "slip_09",
            grade = FortuneGrade.HIGH,
            title = "金榜题名 · 智慧增上",
            poem = "十年磨剑未曾闲，一朝试锋寒光现。\n心如止水无杂念，下笔如有神助篇。",
            luckyColor = "朱砂红",
            luckyDirection = "东南",
            goodFor = "备考刷题、撰写方案、总结经验",
            avoidFor = "走马观花、眼高手低",
            drawnDateKey = ""
        ),
        FortuneSlip(
            id = "slip_10",
            grade = FortuneGrade.MEDIUM,
            title = "柳暗花明 · 转危为安",
            poem = "莫道山路曲折多，转过山腰见平川。\n旧疾已随流水去，新程正好挂云帆。",
            luckyColor = "青瓷绿",
            luckyDirection = "正东",
            goodFor = "排查陈年疑难杂症、精简流程",
            avoidFor = "忽视告警日志、侥幸心理",
            drawnDateKey = ""
        )
    )
}
