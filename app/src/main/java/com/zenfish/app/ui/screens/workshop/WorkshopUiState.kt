package com.zenfish.app.ui.screens.workshop

import com.zenfish.app.domain.model.AmbientSound
import com.zenfish.app.domain.model.FortuneSlip
import com.zenfish.app.domain.model.MantraCategory
import com.zenfish.app.domain.model.SoundTimbre
import com.zenfish.app.domain.model.WoodenFishSkin

/**
 * Immutable UI state for the Workshop, Skins, Soundscapes, Mantras, and Fortune screen.
 */
data class WorkshopUiState(
    val meritBalance: Int = 0,
    val selectedSkin: WoodenFishSkin = WoodenFishSkin.SANDALWOOD,
    val unlockedSkins: Set<WoodenFishSkin> = setOf(
        WoodenFishSkin.SANDALWOOD,
        WoodenFishSkin.CYBER_NEON
    ),
    val selectedTimbre: SoundTimbre = SoundTimbre.TEMPLE_WOOD,
    val selectedAmbient: AmbientSound = AmbientSound.NONE,
    val ambientVolume: Float = 0.45f,
    val isSoundEnabled: Boolean = true,
    val selectedMantraCategory: MantraCategory = MantraCategory.CLASSIC,
    val customMantras: List<String> = emptyList(),
    val isFreeFortuneAvailable: Boolean = true,
    val fortuneHistory: List<FortuneSlip> = emptyList(),
    val activeFortuneDialogSlip: FortuneSlip? = null,
    val customMantraInput: String = "",
    val feedbackMessage: String? = null
)
