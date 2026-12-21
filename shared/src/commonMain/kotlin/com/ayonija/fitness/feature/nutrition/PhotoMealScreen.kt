package com.ayonija.fitness.feature.nutrition

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayonija.fitness.core.designsystem.FitMateColors
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.FilterChipRow
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.FitLinearProgress
import com.ayonija.fitness.core.designsystem.components.PrimaryButton
import com.ayonija.fitness.core.designsystem.components.ScreenHeader
import com.ayonija.fitness.core.designsystem.components.SectionTitle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ayonija.fitness.feature.nutrition.domain.MealType
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PhotoMealScreen(
    fromCamera: Boolean,
    onBack: () -> Unit,
    onSave: () -> Unit,
    viewModel: PhotoMealViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) { if (state.saved) onSave() }
    PhotoMealContent(fromCamera, state, viewModel::onEvent, onBack)
}

/**
 * Meal-by-photo flow. The photo and the detected items are placeholders (camera/gallery and
 * recognition are not wired yet), but the target, today's intake and saving are real.
 */
@Composable
fun PhotoMealContent(fromCamera: Boolean, state: PhotoMealUiState, onEvent: (PhotoMealEvent) -> Unit, onBack: () -> Unit) {
    var analyzing by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1800)
        analyzing = false
    }

    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.lg)) {
        ScreenHeader(if (fromCamera) "Snap Your Meal" else "Meal from Gallery", onBack = onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Box(
                Modifier.fillMaxWidth().height(200.dp).background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.large),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (fromCamera) "📸" else "🖼️", fontSize = 56.sp)
                    Text("Photo preview (camera/gallery coming soon)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (analyzing) {
                FitCard {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🔍 Analyzing your meal…", style = MaterialTheme.typography.titleMedium)
                        Text("Finding what's on your plate", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        FitLinearProgress(0.6f, Modifier.padding(top = Spacing.md))
                    }
                }
            } else {
                val items = state.items
                val totals = state.mealTotals
                val kcal = totals.kcal.roundToInt()
                val protein = totals.proteinG.roundToInt()
                val carbs = totals.carbsG.roundToInt()
                val fat = totals.fatG.roundToInt()
                val after = state.afterKcal
                val left = state.leftKcal
                val target = state.targetKcal

                SectionTitle("We found ${items.size} items")
                items.forEachIndexed { index, item ->
                    FitCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(item.food.name, style = MaterialTheme.typography.titleMedium)
                                Text("${item.totals.kcal.roundToInt()} kcal · ${formatServings(item.servings)} x ${item.food.servingLabel} (estimate)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("−", fontSize = 28.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { onEvent(PhotoMealEvent.ChangeServings(index, -1.0)) }.padding(Spacing.sm))
                            Text(formatServings(item.servings), style = MaterialTheme.typography.titleMedium)
                            Text("+", fontSize = 28.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { onEvent(PhotoMealEvent.ChangeServings(index, 1.0)) }.padding(Spacing.sm))
                        }
                    }
                }

                SectionTitle("This meal")
                FitCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Total("$kcal", "kcal", FitMateColors.Calories)
                        Total("$protein g", "Protein", FitMateColors.Success)
                        Total("$carbs g", "Carbs", MaterialTheme.colorScheme.primary)
                        Total("$fat g", "Fat", FitMateColors.Warning)
                    }
                }

                SectionTitle("Your daily target")
                FitCard {
                    Row(Modifier.fillMaxWidth()) {
                        Text("$after / $target kcal", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Text(
                            if (left >= 0) "$left left" else "${-left} over",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (left >= 0) FitMateColors.Success else FitMateColors.Error,
                        )
                    }
                    FitLinearProgress(after.toFloat() / target, Modifier.padding(top = Spacing.sm), if (left >= 0) FitMateColors.Success else FitMateColors.Error)
                    Text(
                        if (left >= 0) "Adding this keeps you within your target." else "This goes above today's target. Consider a lighter next meal.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = Spacing.sm),
                    )
                }

                Text("Add to", style = MaterialTheme.typography.titleMedium)
                FilterChipRow(MealType.entries.map { it.label }, MealType.entries.indexOf(state.mealType), { onEvent(PhotoMealEvent.MealChanged(MealType.entries[it])) })
                Text(
                    "Values are estimates from the photo. Adjust portions if they look off.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Start,
                )
            }
            Spacer(Modifier.height(Spacing.sm))
        }
        if (!analyzing) PrimaryButton("Confirm & Add", { onEvent(PhotoMealEvent.Confirm) }, Modifier.padding(vertical = Spacing.md))
    }
}

@Composable
private fun Total(value: String, label: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
