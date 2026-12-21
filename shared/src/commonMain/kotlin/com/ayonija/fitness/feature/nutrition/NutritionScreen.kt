package com.ayonija.fitness.feature.nutrition

import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.ayonija.fitness.feature.nutrition.domain.MealType
import org.koin.compose.viewmodel.koinViewModel

/** Stateful entry point: today's diary comes from the ViewModel. */
@Composable
fun NutritionScreen(
    onAddFood: (MealType?) -> Unit,
    onPhotoMeal: (fromCamera: Boolean) -> Unit,
    onOpenGoals: () -> Unit,
    viewModel: NutritionViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    NutritionContent(state, viewModel::onEvent, onAddFood, onPhotoMeal, onOpenGoals)
}

@Composable
fun NutritionContent(
    state: NutritionUiState,
    onEvent: (NutritionEvent) -> Unit,
    onAddFood: (MealType?) -> Unit,
    onPhotoMeal: (fromCamera: Boolean) -> Unit,
    onOpenGoals: () -> Unit,
) {
    val goals = state.goals
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        ScreenHeader("Nutrition", trailing = "⚙️", onTrailing = onOpenGoals)
        Text("Today", Modifier.fillMaxWidth(), style = MaterialTheme.typography.titleMedium, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            ProgressRing(progress = state.eatenKcal.toFloat() / goals.kcal, size = 160.dp, strokeWidth = 12.dp, color = FitMateColors.Success) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${state.eatenKcal}", style = MaterialTheme.typography.headlineLarge)
                    Text("/ ${goals.kcal} kcal", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        MacroRow("Protein", state.proteinG, goals.protein, FitMateColors.Success)
        MacroRow("Carbs", state.carbsG, goals.carbs, Color(0xFF5B7CFA))
        MacroRow("Fats", state.fatG, goals.fat, FitMateColors.Warning)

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

        SectionTitle("Meals", action = "+ Add food", onAction = { onAddFood(null) })
        state.sections.forEach { section -> MealCard(section, onAdd = { onAddFood(section.mealType) }, onDelete = { onEvent(NutritionEvent.Delete(it)) }) }
        Text(
            "Calories and macros are estimates based on typical servings.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = Spacing.xl),
        )
    }
}

@Composable
private fun MealCard(section: MealSectionUi, onAdd: () -> Unit, onDelete: (Long) -> Unit) {
    FitCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(section.mealType.label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            if (section.kcal > 0) Text("${section.kcal} kcal", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("＋", fontSize = 22.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable(onClick = onAdd).padding(start = Spacing.md))
        }
        if (section.entries.isEmpty()) {
            Text("Nothing logged yet", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = Spacing.sm))
        }
        section.entries.forEach { entry ->
            Row(Modifier.fillMaxWidth().padding(top = Spacing.md), verticalAlignment = Alignment.CenterVertically) {
                EmojiBadge(entry.emoji, size = 44.dp)
                Column(Modifier.weight(1f).padding(horizontal = Spacing.md)) {
                    Text(entry.name, style = MaterialTheme.typography.bodyLarge)
                    Text("${entry.servingsLabel} serving • ${entry.kcal} kcal", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("✕", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable { onDelete(entry.id) }.padding(Spacing.sm))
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
