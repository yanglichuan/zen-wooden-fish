package com.zenfish.app.ui.screens.tap

import com.zenfish.app.domain.model.AmbientSound
import com.zenfish.app.domain.model.CultivationRank
import com.zenfish.app.domain.model.MantraCategory
import com.zenfish.app.domain.model.SoundTimbre
import com.zenfish.app.domain.model.TapMode
import com.zenfish.app.domain.model.WoodenFishSkin
import com.zenfish.app.ui.components.FloatingPopupItem
import com.zenfish.app.ui.components.StageRipple
import com.zenfish.app.ui.components.StageSparkBurst

/**
 * Immutable UI state backing the main Wooden Fish sanctuary stage.
 */
data class TapUiState(
    val totalMerit: Int = 0,
    val meritBalance: Int = 0,
    val todayMerit: Int = 0,
    val todayTapCount: Int = 0,
    val comboCount: Int = 0,
    val comboMultiplier: Int = 1,
    val feverIntensity: Float = 0f,
    val rank: CultivationRank = CultivationRank.NOVICE,
    val selectedSkin: WoodenFishSkin = WoodenFishSkin.SANDALWOOD,
    val selectedTimbre: SoundTimbre = SoundTimbre.TEMPLE_WOOD,
    val selectedAmbient: AmbientSound = AmbientSound.NONE,
    val selectedMantraCategory: MantraCategory = MantraCategory.CLASSIC,
    val tapMode: TapMode = TapMode.FREE,
    val isAutoTapping: Boolean = false,
    val autoTapBpm: Int = 120,
    val goalProgress: Int = 0,
    val goalTarget: Int = 108,
    val isSoundEnabled: Boolean = true,
    val ambientVolume: Float = 0.45f,
    val isFloatingTextEnabled: Boolean = true,
    val isCritEnabled: Boolean = true,
    val isReducedMotion: Boolean = false,
    val isGoldenBlessingActive: Boolean = false,
    val goldenBlessingSecondsLeft: Int = 0,
    val strikeSequence: Long = 0L,
    val celebrationBanner: String? = null,
    val floatingPopups: List<FloatingPopupItem> = emptyList(),
    val ripples: List<StageRipple> = emptyList(),
    val sparks: List<StageSparkBurst> = emptyList()
)
