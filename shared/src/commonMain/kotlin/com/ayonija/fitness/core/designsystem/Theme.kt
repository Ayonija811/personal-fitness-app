package com.ayonija.fitness.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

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

/** App-wide theme. Light only for now; dark theme is a later addition. */
@Composable
fun FitMateTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = FitMateTypography,
        shapes = FitMateShapes,
        content = content,
    )
}
