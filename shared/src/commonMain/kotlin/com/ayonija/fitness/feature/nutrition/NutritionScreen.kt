package com.ayonija.fitness.feature.nutrition

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayonija.fitness.core.designsystem.FitMateColors
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.EmojiBadge
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.FitLinearProgress
import com.ayonija.fitness.core.designsystem.components.OutlineButton
import com.ayonija.fitness.core.designsystem.components.PrimaryButton
import com.ayonija.fitness.core.designsystem.components.ProgressRing
import com.ayonija.fitness.core.designsystem.components.ScreenHeader
import com.ayonija.fitness.core.designsystem.components.SectionTitle

@Composable
fun NutritionScreen(onAddFood: () -> Unit, onPhotoMeal: (fromCamera: Boolean) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        ScreenHeader("Nutrition", trailing = "⚙️")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("‹", fontSize = 28.sp)
            Text("Today, 17 Dec", style = MaterialTheme.typography.titleMedium)
            Text("›", fontSize = 28.sp)
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            ProgressRing(progress = 850f / 1500f, size = 160.dp, strokeWidth = 12.dp, color = FitMateColors.Success) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("850", style = MaterialTheme.typography.headlineLarge)
                    Text("/ 1500 kcal", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        MacroRow("Protein", 45, 75, FitMateColors.Success)
        MacroRow("Carbs", 80, 200, Color(0xFF5B7CFA))
        MacroRow("Fats", 28, 50, FitMateColors.Warning)

        FitCard {
            Text("📸 Add a meal with a photo", style = MaterialTheme.typography.titleMedium)
            Text(
                "We'll find what's on your plate and check it against today's target.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = Spacing.sm),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                PrimaryButton("📷 Take Photo", { onPhotoMeal(true) }, Modifier.weight(1f))
                OutlineButton("🖼️ Gallery", { onPhotoMeal(false) }, Modifier.weight(1f))
            }
        }

        SectionTitle("Meals", action = "+ Add manually", onAction = onAddFood)
        FitCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmojiBadge("🍛")
                Column(Modifier.weight(1f).padding(horizontal = Spacing.md)) {
                    Text("Lunch", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Paneer Paratha", style = MaterialTheme.typography.titleMedium)
                    Text("350 kcal", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("›", fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun MacroRow(name: String, value: Int, goal: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Row(Modifier.fillMaxWidth()) {
            Text(name, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            Text("$value g / $goal g", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        FitLinearProgress(value.toFloat() / goal, color = color)
    }
}
