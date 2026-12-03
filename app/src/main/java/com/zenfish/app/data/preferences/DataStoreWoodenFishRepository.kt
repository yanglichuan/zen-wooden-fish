package com.zenfish.app.data.preferences

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.zenfish.app.core.common.TimeProvider
import com.zenfish.app.domain.model.AchievementType
import com.zenfish.app.domain.model.AmbientSound
import com.zenfish.app.domain.model.DailyQuestType
import com.zenfish.app.domain.model.DedicationWish
import com.zenfish.app.domain.model.FortuneSlip
import com.zenfish.app.domain.model.MantraCategory
import com.zenfish.app.domain.model.SoundTimbre
import com.zenfish.app.domain.model.TapContext
import com.zenfish.app.domain.model.TapOutcome
import com.zenfish.app.domain.model.WoodenFishSkin
import com.zenfish.app.domain.model.WoodenFishState
import com.zenfish.app.domain.repository.SanctuaryActionResult
import com.zenfish.app.domain.repository.WoodenFishRepository
import com.zenfish.app.domain.service.CultivationEngine
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val STATE_STORE_NAME = "wooden_fish_state"
private const val LOG_TAG = "WoodenFishRepo"
private const val MAX_CUSTOM_MANTRAS = 12
private const val MAX_MANTRA_LENGTH = 16
private const val MAX_WISH_LENGTH = 80

private val Context.woodenFishStore: DataStore<Preferences> by preferencesDataStore(
    name = STATE_STORE_NAME
)

/**
 * DataStore + JSON implementation of [WoodenFishRepository].
 */
class DataStoreWoodenFishRepository(
    private val context: Context,
    private val timeProvider: TimeProvider
) : WoodenFishRepository {

    private val jsonCodec = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override val stateFlow: Flow<WoodenFishState> = context.woodenFishStore.data
        .catch { exception ->
            if (exception is IOException) {
                Log.w(LOG_TAG, "Failed reading wooden fish state; using defaults.", exception)
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val decoded = decodeState(preferences[KEY_STATE_JSON])
            CultivationEngine.ensureCurrentDay(decoded, timeProvider.todayDateKey())
        }

    override suspend fun recordTap(context: TapContext): TapOutcome {
        lateinit var outcome: TapOutcome
        mutateState { current ->
            outcome = CultivationEngine.processTap(
                rawState = current,
                context = context,
                todayDateKey = timeProvider.todayDateKey()
            )
            outcome.updatedState
        }
        return outcome
    }

    override suspend fun selectOrUnlockSkin(
        skin: WoodenFishSkin
    ): SanctuaryActionResult<WoodenFishSkin> {
        var result: SanctuaryActionResult<WoodenFishSkin> =
            SanctuaryActionResult.Rejected("操作失败")

        mutateState { current ->
            if (skin in current.unlockedSkins) {
                result = SanctuaryActionResult.Success(skin)
                return@mutateState current.copy(selectedSkin = skin)
            }
            if (current.meritBalance < skin.unlockCost) {
                val deficit = skin.unlockCost - current.meritBalance
                result = SanctuaryActionResult.Rejected("还差 $deficit 点功德即可解锁「${skin.displayName}」")
                return@mutateState current
            }
            val updatedSkins = current.unlockedSkins + skin
            val candidate = current.copy(
                meritBalance = current.meritBalance - skin.unlockCost,
                unlockedSkins = updatedSkins,
                selectedSkin = skin
            )
            val newBadges = CultivationEngine.evaluateNewAchievements(candidate)
            result = SanctuaryActionResult.Success(skin)
            candidate.copy(unlockedAchievements = candidate.unlockedAchievements + newBadges)
        }
        return result
    }

    override suspend fun selectTimbre(timbre: SoundTimbre) {
        mutateState { current -> current.copy(selectedTimbre = timbre) }
    }

    override suspend fun selectAmbient(ambientSound: AmbientSound) {
        mutateState { current -> current.copy(selectedAmbient = ambientSound) }
    }

    override suspend fun selectMantraCategory(category: MantraCategory) {
        mutateState { current ->
            current.copy(selectedMantraCategory = category, mantraCursor = 0)
        }
    }

    override suspend fun addCustomMantra(phrase: String): SanctuaryActionResult<Unit> {
        val cleaned = phrase.trim()
        if (cleaned.isEmpty()) {
            return SanctuaryActionResult.Rejected("词条不能为空")
        }
        if (cleaned.length > MAX_MANTRA_LENGTH) {
            return SanctuaryActionResult.Rejected("词条最多 $MAX_MANTRA_LENGTH 个字")
        }
        var result: SanctuaryActionResult<Unit> = SanctuaryActionResult.Success(Unit)
        mutateState { current ->
            if (cleaned in current.customMantras) {
                result = SanctuaryActionResult.Rejected("该词条已存在")
                return@mutateState current
            }
            if (current.customMantras.size >= MAX_CUSTOM_MANTRAS) {
                result = SanctuaryActionResult.Rejected("自定义词条最多保留 $MAX_CUSTOM_MANTRAS 条")
                return@mutateState current
            }
            current.copy(
                customMantras = current.customMantras + cleaned,
                selectedMantraCategory = MantraCategory.CUSTOM
            )
        }
        return result
    }

    override suspend fun removeCustomMantra(phrase: String) {
        mutateState { current ->
            if (current.customMantras.size <= 1) return@mutateState current
            current.copy(customMantras = current.customMantras.filterNot { it == phrase })
        }
    }

    override suspend fun updateGoalTarget(target: Int) {
        val clamped = target.coerceIn(9, 1080)
        mutateState { current ->
            current.copy(goalTarget = clamped, goalProgress = 0)
        }
    }

    override suspend fun drawFortune(seedIndex: Int): SanctuaryActionResult<FortuneSlip> {
        val todayKey = timeProvider.todayDateKey()
        var result: SanctuaryActionResult<FortuneSlip> = SanctuaryActionResult.Rejected("抽签失败")

        mutateState { current ->
            val daySynced = CultivationEngine.ensureCurrentDay(current, todayKey)
            val isFreeDaily = daySynced.lastFortuneDateKey != todayKey
            val cost = if (isFreeDaily) 0 else WoodenFishState.FORTUNE_DRAW_COST
            if (daySynced.meritBalance < cost) {
                result = SanctuaryActionResult.Rejected(
                    "今日免费签已抽，再抽一次需要 $cost 功德"
                )
                return@mutateState daySynced
            }

            val slip = CultivationEngine.generateFortuneSlip(seedIndex, todayKey)
            val updatedHistory = (listOf(slip) + daySynced.fortuneHistory)
                .take(WoodenFishState.MAX_FORTUNE_HISTORY)
            val candidate = daySynced.copy(
                meritBalance = daySynced.meritBalance - cost,
                fortuneHistory = updatedHistory,
                lastFortuneDateKey = todayKey
            )
            val newBadges = CultivationEngine.evaluateNewAchievements(candidate)
            result = SanctuaryActionResult.Success(slip)
            candidate.copy(unlockedAchievements = candidate.unlockedAchievements + newBadges)
        }
        return result
    }

    override suspend fun claimDailyQuest(quest: DailyQuestType): SanctuaryActionResult<Int> {
        val todayKey = timeProvider.todayDateKey()
        var result: SanctuaryActionResult<Int> = SanctuaryActionResult.Rejected("暂不可领取")

        mutateState { current ->
            val daySynced = CultivationEngine.ensureCurrentDay(current, todayKey)
            val statuses = CultivationEngine.evaluateDailyQuests(daySynced, todayKey)
            val targetStatus = statuses.firstOrNull { it.quest == quest }
            if (targetStatus == null || !targetStatus.canClaim) {
                result = SanctuaryActionResult.Rejected("任务尚未完成或已领取")
                return@mutateState daySynced
            }
            val reward = quest.rewardMerit
            val updatedHistory = daySynced.dailyHistoryMap.toMutableMap().apply {
                this[todayKey] = (this[todayKey] ?: 0) + reward
            }
            val candidate = daySynced.copy(
                totalMerit = daySynced.totalMerit + reward,
                meritBalance = daySynced.meritBalance + reward,
                todayMerit = daySynced.todayMerit + reward,
                dailyHistoryMap = updatedHistory,
                claimedDailyQuests = daySynced.claimedDailyQuests + quest
            )
            val newBadges = CultivationEngine.evaluateNewAchievements(candidate)
            result = SanctuaryActionResult.Success(reward)
            candidate.copy(unlockedAchievements = candidate.unlockedAchievements + newBadges)
        }
        return result
    }

    override suspend fun addDedicationWish(
        text: String,
        tag: String
    ): SanctuaryActionResult<Unit> {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) {
            return SanctuaryActionResult.Rejected("请输入祈愿内容")
        }
        if (cleaned.length > MAX_WISH_LENGTH) {
            return SanctuaryActionResult.Rejected("祈愿内容请控制在 $MAX_WISH_LENGTH 字以内")
        }

        val todayKey = timeProvider.todayDateKey()
        var result: SanctuaryActionResult<Unit> = SanctuaryActionResult.Success(Unit)

        mutateState { current ->
            val daySynced = CultivationEngine.ensureCurrentDay(current, todayKey)
            val cost = WoodenFishState.WISH_DEDICATION_COST
            if (daySynced.meritBalance < cost) {
                result = SanctuaryActionResult.Rejected("功德余额不足 $cost，多敲几下木鱼再来回向吧")
                return@mutateState daySynced
            }
            val wish = DedicationWish(
                id = UUID.randomUUID().toString(),
                text = cleaned,
                meritDedicated = cost,
                createdAtMillis = timeProvider.nowMillis(),
                tag = tag.ifBlank { "心愿" }
            )
            val candidate = daySynced.copy(
                meritBalance = daySynced.meritBalance - cost,
                todayWishCount = daySynced.todayWishCount + 1,
                wishes = (listOf(wish) + daySynced.wishes).take(WoodenFishState.MAX_WISH_COUNT)
            )
            val newBadges = CultivationEngine.evaluateNewAchievements(candidate)
            candidate.copy(unlockedAchievements = candidate.unlockedAchievements + newBadges)
        }
        return result
    }

    override suspend fun resetProgress() {
        mutateState {
            WoodenFishState(lastActiveDateKey = timeProvider.todayDateKey())
        }
    }

    private suspend fun mutateState(transform: (WoodenFishState) -> WoodenFishState) {
        try {
            context.woodenFishStore.edit { preferences ->
                val current = decodeState(preferences[KEY_STATE_JSON])
                val updated = transform(current)
                preferences[KEY_STATE_JSON] = jsonCodec.encodeToString(updated.toStorageDto())
            }
        } catch (exception: IOException) {
            Log.e(LOG_TAG, "Failed persisting wooden fish state", exception)
            throw exception
        }
    }

    private fun decodeState(rawJson: String?): WoodenFishState {
        if (rawJson.isNullOrBlank()) {
            return WoodenFishState(lastActiveDateKey = timeProvider.todayDateKey())
        }
        return try {
            jsonCodec.decodeFromString<WoodenFishStorageDto>(rawJson).toDomain()
        } catch (exception: SerializationException) {
            Log.w(LOG_TAG, "Corrupted wooden fish state JSON; resetting to defaults.", exception)
            WoodenFishState(lastActiveDateKey = timeProvider.todayDateKey())
        } catch (exception: IllegalArgumentException) {
            Log.w(LOG_TAG, "Invalid wooden fish state JSON; resetting to defaults.", exception)
            WoodenFishState(lastActiveDateKey = timeProvider.todayDateKey())
        }
    }

    private companion object {
        val KEY_STATE_JSON = stringPreferencesKey("state_json")
    }
}
