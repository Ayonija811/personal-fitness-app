package com.ayonija.fitness.feature.nutrition

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.EmojiBadge
import com.ayonija.fitness.core.designsystem.components.FilterChipRow
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.FitTextField
import com.ayonija.fitness.core.designsystem.components.PrimaryButton
import com.ayonija.fitness.core.designsystem.components.ScreenHeader
import com.ayonija.fitness.feature.nutrition.domain.MealType
import kotlin.math.roundToInt
import com.ayonija.fitness.feature.profile.DietFilterRow
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AddFoodScreen(initialMeal: MealType?, onBack: () -> Unit, viewModel: AddFoodViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(initialMeal) { initialMeal?.let { viewModel.onEvent(AddFoodEvent.MealChanged(it)) } }
    LaunchedEffect(state.added) { if (state.added) onBack() }
    AddFoodContent(state, viewModel::onEvent, onBack)
}

@Composable
fun AddFoodContent(state: AddFoodUiState, onEvent: (AddFoodEvent) -> Unit, onBack: () -> Unit) {
    val meals = MealType.entries
    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.lg)) {
        ScreenHeader("Add Food", onBack = onBack)
        FilterChipRow(meals.map { it.label }, meals.indexOf(state.mealType), { onEvent(AddFoodEvent.MealChanged(meals[it])) })
        Spacer(Modifier.height(Spacing.sm))
        DietFilterRow(state.diet, { onEvent(AddFoodEvent.DietChanged(it)) })
        if (state.avoid.isNotEmpty()) {
            Row(Modifier.padding(top = Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (state.showHidden) "Showing foods with: ${state.avoid.joinToString { it.label }}"
                    else "Hiding foods with: ${state.avoid.joinToString { it.label }}",
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f),
                )
                Text(
                    if (state.showHidden) "Hide again" else "Show anyway", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { onEvent(AddFoodEvent.ToggleShowHidden) }.padding(Spacing.sm),
                )
            }
        }
        Column(Modifier.padding(top = Spacing.md)) {
            FitTextField(state.query, { onEvent(AddFoodEvent.QueryChanged(it)) }, "Search food (e.g. dal, roti, idli)", "🔍")
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = Spacing.md, bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            state.results.forEach { food ->
                FitCard(onClick = { onEvent(AddFoodEvent.SelectFood(food)) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EmojiBadge(food.emoji, size = 44.dp)
                        Column(Modifier.weight(1f).padding(horizontal = Spacing.md)) {
                            Text(food.name, style = MaterialTheme.typography.titleMedium)
                            Text("${food.servingLabel} • ${food.kcal.roundToInt()} kcal", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(if (state.selected?.id == food.id) "✓" else "+", fontSize = 22.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            if (state.results.isEmpty()) Text("No foods found", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        state.selected?.let { food ->
            val preview = state.preview
            FitCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(food.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${state.servings.let(::formatServings)} × ${food.servingLabel} = ${preview?.kcal?.roundToInt() ?: 0} kcal (estimate)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (preview != null) {
                            Text(
                                "P ${preview.proteinG.roundToInt()} g • C ${preview.carbsG.roundToInt()} g • F ${preview.fatG.roundToInt()} g",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Text("−", fontSize = 28.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { onEvent(AddFoodEvent.ChangeServings(-0.5)) }.padding(Spacing.sm))
                    Text(formatServings(state.servings), style = MaterialTheme.typography.titleMedium)
                    Text("+", fontSize = 28.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { onEvent(AddFoodEvent.ChangeServings(0.5)) }.padding(Spacing.sm))
                }
            }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
            PrimaryButton("Add to ${state.mealType.label}", { onEvent(AddFoodEvent.Add) }, Modifier.padding(vertical = Spacing.md))
        }
    }
}
