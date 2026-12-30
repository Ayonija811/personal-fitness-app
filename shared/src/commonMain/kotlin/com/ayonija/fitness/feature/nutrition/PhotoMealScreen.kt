package com.ayonija.fitness.feature.nutrition

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.saveable.rememberSaveable
import com.ayonija.fitness.core.designsystem.components.OutlineButton
import com.ayonija.fitness.core.designsystem.components.FitTextField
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
    val picker = rememberPhotoPicker { viewModel.onEvent(PhotoMealEvent.PhotoPicked(it)) }
    val open = { camera: Boolean ->
        viewModel.onEvent(PhotoMealEvent.PickerOpened)
        picker.launch(camera)
    }
    var opened by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!opened) {
            opened = true
            open(fromCamera)
        }
    }
    PhotoMealContent(fromCamera, state, viewModel::onEvent, onBack, onPick = open)
}

/**
 * Meal-by-photo flow. Free on-device recognition suggests foods; the user confirms or edits them.
 * Nutrition numbers come from the food catalog, never from the photo.
 */
@Composable
fun PhotoMealContent(
    fromCamera: Boolean,
    state: PhotoMealUiState,
    onEvent: (PhotoMealEvent) -> Unit,
    onBack: () -> Unit,
    onPick: (fromCamera: Boolean) -> Unit = {},
) {
    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.lg)) {
        ScreenHeader(if (fromCamera) "Snap Your Meal" else "Meal from Photo", onBack = onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Box(
                Modifier.fillMaxWidth().height(200.dp).background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.large).clip(MaterialTheme.shapes.large),
                contentAlignment = Alignment.Center,
            ) {
                val photo = state.photo
                if (photo != null) {
                    Image(photo, contentDescription = "Your meal", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Text(if (fromCamera) "📸" else "🖼️", fontSize = 56.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                OutlineButton("📷 Camera", { onPick(true) }, Modifier.weight(1f))
                OutlineButton("🖼️ Gallery", { onPick(false) }, Modifier.weight(1f))
            }

            if (state.analyzing) {
                FitCard {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🔍 Analyzing your meal…", style = MaterialTheme.typography.titleMedium)
                        Text("Done on your phone, nothing is uploaded", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        FitLinearProgress(0.6f, Modifier.padding(top = Spacing.md))
                    }
                }
            } else if (!state.analysed) {
                Text("Take or pick a photo of your meal. We suggest foods and you confirm them.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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

                SectionTitle(if (items.isEmpty()) "We could not recognise the food" else "We think we found ${items.size} item${if (items.size == 1) "" else "s"}")
                Text(
                    if (items.isEmpty()) "Search below to add what you ate." else "Remove anything that is wrong, or search to add what is missing.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                items.forEachIndexed { index, item ->
                    FitCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(item.food.name, style = MaterialTheme.typography.titleMedium)
                                Text("${item.totals.kcal.roundToInt()} kcal · ${formatServings(item.servings)} x ${item.food.servingLabel} (estimate)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("✕", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable { onEvent(PhotoMealEvent.Remove(index)) }.padding(Spacing.sm))
                            Text("−", fontSize = 28.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { onEvent(PhotoMealEvent.ChangeServings(index, -1.0)) }.padding(Spacing.sm))
                            Text(formatServings(item.servings), style = MaterialTheme.typography.titleMedium)
                            Text("+", fontSize = 28.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { onEvent(PhotoMealEvent.ChangeServings(index, 1.0)) }.padding(Spacing.sm))
                        }
                    }
                }

                FitTextField(state.query, { onEvent(PhotoMealEvent.QueryChanged(it)) }, "Add a food (e.g. dal, roti)", "🔍")
                state.searchResults.forEach { food ->
                    FitCard(Modifier.clickable { onEvent(PhotoMealEvent.AddFood(food)) }) {
                        Text("+ ${food.name} · ${food.kcal.roundToInt()} kcal / ${food.servingLabel}", style = MaterialTheme.typography.bodyLarge)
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
                    "Foods are suggested from the photo and may be wrong. Calories come from our food list; adjust portions if they look off.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Start,
                )
            }
            Spacer(Modifier.height(Spacing.sm))
        }
        if (state.analysed && !state.analyzing && state.items.isNotEmpty()) PrimaryButton("Confirm & Add", { onEvent(PhotoMealEvent.Confirm) }, Modifier.padding(vertical = Spacing.md))
    }
}

@Composable
private fun Total(value: String, label: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
