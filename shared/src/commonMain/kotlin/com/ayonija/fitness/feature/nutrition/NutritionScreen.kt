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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

/** Editable daily targets. Owned by the app so Nutrition and the Goals screen stay in sync. */
data class NutritionGoals(val kcal: Int = 1500, val protein: Int = 75, val carbs: Int = 200, val fat: Int = 50)

private data class LoggedFood(val emoji: String, val name: String, val kcal: Int)
private data class MealSection(val title: String, val foods: List<LoggedFood>)

// Dummy data. 250 + 350 + 250 = 850 kcal, matching the ring.
private val todaysMeals = listOf(
    MealSection("Breakfast", listOf(LoggedFood("🥣", "Poha", 250))),
    MealSection("Lunch", listOf(LoggedFood("🍛", "Paneer Paratha", 350))),
    MealSection("Dinner", emptyList()),
    MealSection("Snacks", listOf(LoggedFood("🥜", "Fruits & Nuts", 250))),
)

@Composable
fun NutritionScreen(goals: NutritionGoals, onAddFood: () -> Unit, onPhotoMeal: (fromCamera: Boolean) -> Unit, onOpenGoals: () -> Unit) {
    val eaten = todaysMeals.sumOf { section -> section.foods.sumOf { it.kcal } }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        ScreenHeader("Nutrition", trailing = "⚙️", onTrailing = onOpenGoals)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("‹", fontSize = 28.sp)
            Text("Today, 17 Dec", style = MaterialTheme.typography.titleMedium)
            Text("›", fontSize = 28.sp)
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            ProgressRing(progress = eaten.toFloat() / goals.kcal, size = 160.dp, strokeWidth = 12.dp, color = FitMateColors.Success) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$eaten", style = MaterialTheme.typography.headlineLarge)
                    Text("/ ${goals.kcal} kcal", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        MacroRow("Protein", 45, goals.protein, FitMateColors.Success)
        MacroRow("Carbs", 80, goals.carbs, Color(0xFF5B7CFA))
        MacroRow("Fats", 28, goals.fat, FitMateColors.Warning)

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
        todaysMeals.forEach { section -> MealCard(section, onAddFood) }
    }
}

@Composable
private fun MealCard(section: MealSection, onAdd: () -> Unit) {
    FitCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(section.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            val total = section.foods.sumOf { it.kcal }
            if (total > 0) Text("$total kcal", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("＋", fontSize = 22.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable(onClick = onAdd).padding(start = Spacing.md))
        }
        if (section.foods.isEmpty()) {
            Text("Nothing logged yet", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = Spacing.sm))
        }
        section.foods.forEach { food ->
            Row(Modifier.fillMaxWidth().padding(top = Spacing.md), verticalAlignment = Alignment.CenterVertically) {
                EmojiBadge(food.emoji, size = 44.dp)
                Text(food.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f).padding(horizontal = Spacing.md))
                Text("${food.kcal} kcal", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
