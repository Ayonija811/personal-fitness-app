package com.ayonija.fitness

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ayonija.fitness.core.designsystem.FitMateColors
import com.ayonija.fitness.core.designsystem.FitMateTheme
import com.ayonija.fitness.core.designsystem.Spacing

@Composable
@Preview
fun App() {
    FitMateTheme {
        DesignTokensPreview()
    }
}

/** Temporary screen to eyeball colors and type. Replaced by real screens later. */
@Composable
private fun DesignTokensPreview() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeContentPadding()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Text("FitMate", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
        Text("Be Healthier. Happier.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Text("Colors", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Swatch(FitMateColors.Purple700)
            Swatch(FitMateColors.Purple500)
            Swatch(FitMateColors.Purple300)
            Swatch(FitMateColors.Purple100)
            Swatch(FitMateColors.Purple50)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Swatch(FitMateColors.Success)
            Swatch(FitMateColors.Warning)
            Swatch(FitMateColors.Water)
            Swatch(FitMateColors.Calories)
            Swatch(FitMateColors.Error)
        }

        Text("Typography", style = MaterialTheme.typography.titleLarge)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Text("Headline Medium", style = MaterialTheme.typography.headlineMedium)
            Text("Title Medium", style = MaterialTheme.typography.titleMedium)
            Text("Body Large text for reading", style = MaterialTheme.typography.bodyLarge)
            Text("Body Medium secondary text", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Label Small", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun Swatch(color: Color) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .background(color, RoundedCornerShape(12.dp))
            .background(Color.Transparent),
    )
}
