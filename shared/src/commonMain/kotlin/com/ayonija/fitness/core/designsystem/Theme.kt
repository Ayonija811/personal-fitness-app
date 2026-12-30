package com.ayonija.fitness.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.ayonija.fitness.feature.settings.domain.ThemeMode

private val LightColors = lightColorScheme(
    primary = FitMateColors.Purple500,
    onPrimary = FitMateColors.White,
    primaryContainer = FitMateColors.Purple100,
    onPrimaryContainer = FitMateColors.Purple700,
    background = FitMateColors.Purple50,
    onBackground = FitMateColors.Ink900,
    surface = FitMateColors.White,
    onSurface = FitMateColors.Ink900,
    surfaceVariant = FitMateColors.Purple100,
    onSurfaceVariant = FitMateColors.Ink500,
    outline = FitMateColors.Line,
    error = FitMateColors.Error,
)

private val DarkColors = darkColorScheme(
    primary = FitMateColors.Purple300,
    onPrimary = FitMateColors.DarkInk,
    primaryContainer = FitMateColors.DarkContainer,
    onPrimaryContainer = FitMateColors.Purple100,
    background = FitMateColors.DarkBackground,
    onBackground = FitMateColors.DarkText,
    surface = FitMateColors.DarkSurface,
    onSurface = FitMateColors.DarkText,
    surfaceVariant = FitMateColors.DarkContainer,
    onSurfaceVariant = FitMateColors.DarkTextSecondary,
    outline = FitMateColors.DarkLine,
    error = FitMateColors.ErrorLight,
)

/** True when the dark palette should be used for the saved choice (System follows the phone). */
@Composable
fun isDarkFor(mode: ThemeMode): Boolean = when (mode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

@Composable
fun FitMateTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = FitMateTypography,
        shapes = FitMateShapes,
        content = content,
    )
}
