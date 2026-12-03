package com.zenfish.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Extended semantic color tokens supplementing Material 3 [androidx.compose.material3.ColorScheme].
 */
@Immutable
data class AppColors(
    val canvasBackground: Color,
    val cardSurface: Color,
    val cardBorder: Color,
    val elevatedSurface: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val accent: Color,
    val accentSoft: Color,
    val jadeAccent: Color,
    val goldGlow: Color,
    val lotusTint: Color,
    val success: Color,
    val warning: Color,
    val danger: Color
)

/**
 * Curated Zen Rice-Paper (Light) and Obsidian Temple (Dark) palette tokens.
 */
object AppPalette {
    val Light = AppColors(
        canvasBackground = Color(0xFFF7F2E8),
        cardSurface = Color(0xFFFFFDF9),
        cardBorder = Color(0xFFE5DAC7),
        elevatedSurface = Color(0xFFEFE6D5),
        inkPrimary = Color(0xFF1E1915),
        inkSecondary = Color(0xFF62574B),
        inkMuted = Color(0xFF9A8E80),
        accent = Color(0xFFB45309),
        accentSoft = Color(0xFFFEF3C7),
        jadeAccent = Color(0xFF0F766E),
        goldGlow = Color(0xFFD97706),
        lotusTint = Color(0xFFBE185D),
        success = Color(0xFF059669),
        warning = Color(0xFFD97706),
        danger = Color(0xFFDC2626)
    )

    val Dark = AppColors(
        canvasBackground = Color(0xFF080A10),
        cardSurface = Color(0xFF111622),
        cardBorder = Color(0xFF1F2A3E),
        elevatedSurface = Color(0xFF182032),
        inkPrimary = Color(0xFFF8F4EC),
        inkSecondary = Color(0xFFA0AEC0),
        inkMuted = Color(0xFF64748B),
        accent = Color(0xFFF59E0B),
        accentSoft = Color(0xFF2B2110),
        jadeAccent = Color(0xFF2DD4BF),
        goldGlow = Color(0xFFFBBF24),
        lotusTint = Color(0xFFF472B6),
        success = Color(0xFF34D399),
        warning = Color(0xFFFBBF24),
        danger = Color(0xFFF87171)
    )
}
