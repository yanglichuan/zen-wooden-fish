package com.zenfish.app.domain.repository

import com.zenfish.app.domain.model.AmbientSound
import com.zenfish.app.domain.model.DailyQuestType
import com.zenfish.app.domain.model.FortuneSlip
import com.zenfish.app.domain.model.MantraCategory
import com.zenfish.app.domain.model.SoundTimbre
import com.zenfish.app.domain.model.TapContext
import com.zenfish.app.domain.model.TapOutcome
import com.zenfish.app.domain.model.WoodenFishSkin
import com.zenfish.app.domain.model.WoodenFishState
import kotlinx.coroutines.flow.Flow

/**
 * Domain error codes for explicit, testable repository mutation results.
 */
sealed class SanctuaryActionResult<out T> {
    data class Success<T>(val value: T) : SanctuaryActionResult<T>()
    data class Rejected(val reason: String) : SanctuaryActionResult<Nothing>()
}

/**
 * Contract for persisting wooden fish progression, skins, quests, wishes, and fortunes.
 */
interface WoodenFishRepository {
    val stateFlow: Flow<WoodenFishState>

    /** Processes and persists a tap strike, returning the resulting [TapOutcome]. */
    suspend fun recordTap(context: TapContext): TapOutcome

    /** Equips an unlocked skin or unlocks it by deducting merit balance. */
    suspend fun selectOrUnlockSkin(skin: WoodenFishSkin): SanctuaryActionResult<WoodenFishSkin>

    /** Switches the active tap sound [timbre]. */
    suspend fun selectTimbre(timbre: SoundTimbre)

    /** Switches the active background [ambientSound]. */
    suspend fun selectAmbient(ambientSound: AmbientSound)

    /** Switches the active floating mantra [category]. */
    suspend fun selectMantraCategory(category: MantraCategory)

    /** Adds a custom floating phrase if non-blank and within limit. */
    suspend fun addCustomMantra(phrase: String): SanctuaryActionResult<Unit>

    /** Removes a custom floating phrase by text. */
    suspend fun removeCustomMantra(phrase: String)

    /** Updates the target bead count for Goal 108 mode. */
    suspend fun updateGoalTarget(target: Int)

    /** Draws a daily fortune slip (free once per day, or spends merit for extra draws). */
    suspend fun drawFortune(seedIndex: Int): SanctuaryActionResult<FortuneSlip>

    /** Claims reward merit for a completed daily [quest]. */
    suspend fun claimDailyQuest(quest: DailyQuestType): SanctuaryActionResult<Int>

    /** Dedicates merit to pin a wish card onto the prayer wall. */
    suspend fun addDedicationWish(text: String, tag: String): SanctuaryActionResult<Unit>

    /** Resets all cultivation progression back to defaults. */
    suspend fun resetProgress()
}
