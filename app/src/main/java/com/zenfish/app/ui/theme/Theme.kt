package com.zenfish.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.zenfish.app.domain.model.ThemeMode

val LocalAppColors = staticCompositionLocalOf { AppPalette.Light }

private val LightMaterialScheme = lightColorScheme(
    primary = AppPalette.Light.accent,
    onPrimary = AppPalette.Light.cardSurface,
    primaryContainer = AppPalette.Light.accentSoft,
    onPrimaryContainer = AppPalette.Light.accent,
    secondary = AppPalette.Light.jadeAccent,
    onSecondary = AppPalette.Light.cardSurface,
    secondaryContainer = AppPalette.Light.accentSoft,
    onSecondaryContainer = AppPalette.Light.accent,
    background = AppPalette.Light.canvasBackground,
    onBackground = AppPalette.Light.inkPrimary,
    surface = AppPalette.Light.cardSurface,
    onSurface = AppPalette.Light.inkPrimary,
    surfaceVariant = AppPalette.Light.elevatedSurface,
    onSurfaceVariant = AppPalette.Light.inkSecondary,
    surfaceContainerHighest = AppPalette.Light.elevatedSurface,
    outline = AppPalette.Light.cardBorder,
    error = AppPalette.Light.danger
)

private val DarkMaterialScheme = darkColorScheme(
    primary = AppPalette.Dark.accent,
    onPrimary = AppPalette.Dark.canvasBackground,
    primaryContainer = AppPalette.Dark.accentSoft,
    onPrimaryContainer = AppPalette.Dark.accent,
    secondary = AppPalette.Dark.jadeAccent,
    onSecondary = AppPalette.Dark.canvasBackground,
    secondaryContainer = AppPalette.Dark.accentSoft,
    onSecondaryContainer = AppPalette.Dark.accent,
    background = AppPalette.Dark.canvasBackground,
    onBackground = AppPalette.Dark.inkPrimary,
    surface = AppPalette.Dark.cardSurface,
    onSurface = AppPalette.Dark.inkPrimary,
    surfaceVariant = AppPalette.Dark.elevatedSurface,
    onSurfaceVariant = AppPalette.Dark.inkSecondary,
    surfaceContainerHighest = AppPalette.Dark.elevatedSurface,
    outline = AppPalette.Dark.cardBorder,
    error = AppPalette.Dark.danger
)

/**
 * Resolves whether dark mode should be active for a given [ThemeMode].
 */
@Composable
fun rememberIsDarkTheme(themeMode: ThemeMode): Boolean {
    return when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
}

/**
 * Root Compose theme providing Material 3 colors, typography, and [LocalAppColors].
 */
@Composable
fun ZenFishTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDarkTheme = rememberIsDarkTheme(themeMode)
    val extendedColors = if (isDarkTheme) AppPalette.Dark else AppPalette.Light
    val materialScheme = if (isDarkTheme) DarkMaterialScheme else LightMaterialScheme

    CompositionLocalProvider(LocalAppColors provides extendedColors) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = AppTypography,
            content = content
        )
    }
}
