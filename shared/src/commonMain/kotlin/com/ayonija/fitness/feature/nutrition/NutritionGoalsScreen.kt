package com.ayonija.fitness.feature.nutrition

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.ayonija.fitness.core.designsystem.FitMateColors
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.OutlineButton
import com.ayonija.fitness.core.designsystem.components.PrimaryButton
import com.ayonija.fitness.core.designsystem.components.ScreenHeader

/** Editable daily targets shown in the UI. */
data class NutritionGoals(val kcal: Int = 1500, val protein: Int = 75, val carbs: Int = 200, val fat: Int = 50)

/** Edit daily calorie and macro targets. Shows the recommendation and why, and lets the user override it. */
@Composable
fun NutritionGoalsScreen(state: GoalsUiState, onEvent: (GoalsEvent) -> Unit, onBack: () -> Unit) {
    var draft by remember(state.goals) { mutableStateOf(state.goals) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        ScreenHeader("Nutrition Goals", onBack = onBack)
        state.recommended?.let { rec ->
            FitCard {
                Text(if (state.isCustom) "Your custom targets are active" else "Recommended for you", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${rec.kcal} kcal • P ${rec.protein} g • C ${rec.carbs} g • F ${rec.fat} g",
                    style = MaterialTheme.typography.bodyLarge,
                    color = FitMateColors.Success,
                    modifier = Modifier.padding(vertical = Spacing.sm),
                )
                state.notes.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
        GoalStepper("Calories", "kcal", draft.kcal, 50, 1200, 4000) { draft = draft.copy(kcal = it) }
        GoalStepper("Protein", "g", draft.protein, 5, 30, 300) { draft = draft.copy(protein = it) }
        GoalStepper("Carbs", "g", draft.carbs, 5, 50, 600) { draft = draft.copy(carbs = it) }
        GoalStepper("Fats", "g", draft.fat, 5, 20, 200) { draft = draft.copy(fat = it) }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
        PrimaryButton("Save my targets", { onEvent(GoalsEvent.Save(draft)); onBack() })
        if (state.recommended != null) OutlineButton("Use recommended", { onEvent(GoalsEvent.UseRecommended); onBack() })
    }
}

@Composable
private fun GoalStepper(label: String, unit: String, value: Int, step: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    FitCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleMedium)
                Text("$value $unit", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("−", fontSize = 28.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { onChange((value - step).coerceAtLeast(min)) }.padding(Spacing.md))
            Text("+", fontSize = 28.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { onChange((value + step).coerceAtMost(max)) }.padding(Spacing.md))
        }
    }
}
