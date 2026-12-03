package com.zenfish.app.data.preferences

import com.zenfish.app.domain.model.AchievementType
import com.zenfish.app.domain.model.AmbientSound
import com.zenfish.app.domain.model.FortuneGrade
import com.zenfish.app.domain.model.FortuneSlip
import com.zenfish.app.domain.model.MantraCategory
import com.zenfish.app.domain.model.SoundTimbre
import com.zenfish.app.domain.model.WoodenFishSkin
import com.zenfish.app.domain.model.WoodenFishState
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WoodenFishStorageDtoTest {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Test
    fun `round-trip storage serialization preserves progression and skins`() {
        val domain = WoodenFishState(
            totalMerit = 420,
            meritBalance = 180,
            todayMerit = 42,
            selectedSkin = WoodenFishSkin.JADE_LOTUS,
            unlockedSkins = setOf(
                WoodenFishSkin.SANDALWOOD,
                WoodenFishSkin.CYBER_NEON,
                WoodenFishSkin.JADE_LOTUS
            ),
            selectedTimbre = SoundTimbre.ZEN_BOWL,
            selectedAmbient = AmbientSound.TEMPLE_WIND,
            selectedMantraCategory = MantraCategory.PROGRAMMER,
            unlockedAchievements = setOf(AchievementType.FIRST_TAP, AchievementType.TOTAL_108),
            fortuneHistory = listOf(
                FortuneSlip(
                    id = "slip_01",
                    grade = FortuneGrade.SUPREME,
                    title = "春风得意",
                    poem = "诗句",
                    luckyColor = "琥珀金",
                    luckyDirection = "正东",
                    goodFor = "上线",
                    avoidFor = "熬夜",
                    drawnDateKey = "2026-12-03"
                )
            )
        )

        val encoded = json.encodeToString(domain.toStorageDto())
        val decoded = json.decodeFromString<WoodenFishStorageDto>(encoded).toDomain()

        assertEquals(420, decoded.totalMerit)
        assertEquals(180, decoded.meritBalance)
        assertEquals(WoodenFishSkin.JADE_LOTUS, decoded.selectedSkin)
        assertEquals(SoundTimbre.ZEN_BOWL, decoded.selectedTimbre)
        assertEquals(AmbientSound.TEMPLE_WIND, decoded.selectedAmbient)
        assertTrue(AchievementType.TOTAL_108 in decoded.unlockedAchievements)
        assertEquals(1, decoded.fortuneHistory.size)
        assertEquals(FortuneGrade.SUPREME, decoded.fortuneHistory.first().grade)
    }
}
