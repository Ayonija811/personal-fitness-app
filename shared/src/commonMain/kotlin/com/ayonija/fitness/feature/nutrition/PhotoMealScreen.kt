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
import kotlinx.coroutines.delay

const val DAILY_KCAL_TARGET = 1500
const val KCAL_SO_FAR = 850

private class DetectedItem(val name: String, val kcal: Int, val protein: Int, val carbs: Int, val fat: Int, servings: Int = 1) {
    var servings by mutableIntStateOf(servings)
}

/**
 * Meal-by-photo flow (UI only). The photo and the detected items are placeholders:
 * real camera/gallery access and food recognition are not wired yet.
 */
@Composable
fun PhotoMealScreen(fromCamera: Boolean, onBack: () -> Unit, onSave: () -> Unit) {
    var analyzing by remember { mutableStateOf(true) }
    var meal by remember { mutableIntStateOf(1) }
    val items = remember {
        mutableStateListOf(
            DetectedItem("Paneer Paratha", 350, 12, 40, 16),
            DetectedItem("Curd (small bowl)", 90, 5, 7, 4),
            DetectedItem("Green Salad", 40, 2, 6, 1),
        )
    }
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
                val kcal = items.sumOf { it.kcal * it.servings }
                val protein = items.sumOf { it.protein * it.servings }
                val carbs = items.sumOf { it.carbs * it.servings }
                val fat = items.sumOf { it.fat * it.servings }
                val after = KCAL_SO_FAR + kcal
                val left = DAILY_KCAL_TARGET - after

                SectionTitle("We found ${items.size} items")
                items.forEach { item ->
                    FitCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.titleMedium)
                                Text("${item.kcal * item.servings} kcal (estimate)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("−", fontSize = 28.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { if (item.servings > 1) item.servings-- }.padding(Spacing.sm))
                            Text("${item.servings}", style = MaterialTheme.typography.titleMedium)
                            Text("+", fontSize = 28.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { item.servings++ }.padding(Spacing.sm))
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
                        Text("$after / $DAILY_KCAL_TARGET kcal", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Text(
                            if (left >= 0) "$left left" else "${-left} over",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (left >= 0) FitMateColors.Success else FitMateColors.Error,
                        )
                    }
                    FitLinearProgress(after.toFloat() / DAILY_KCAL_TARGET, Modifier.padding(top = Spacing.sm), if (left >= 0) FitMateColors.Success else FitMateColors.Error)
                    Text(
                        if (left >= 0) "Adding this keeps you within your target." else "This goes above today's target. Consider a lighter next meal.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = Spacing.sm),
                    )
                }

                Text("Add to", style = MaterialTheme.typography.titleMedium)
                FilterChipRow(listOf("Breakfast", "Lunch", "Dinner", "Snacks"), meal, { meal = it })
                Text(
                    "Values are estimates from the photo. Adjust portions if they look off.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Start,
                )
            }
            Spacer(Modifier.height(Spacing.sm))
        }
        if (!analyzing) PrimaryButton("Confirm & Add", onSave, Modifier.padding(vertical = Spacing.md))
    }
}

@Composable
private fun Total(value: String, label: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
