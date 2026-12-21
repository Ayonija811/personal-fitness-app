package com.ayonija.fitness.feature.recipes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayonija.fitness.core.designsystem.FitMateColors
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.EmojiBadge
import com.ayonija.fitness.core.designsystem.components.FilterChipRow
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.ScreenHeader
import com.ayonija.fitness.core.designsystem.components.SectionTitle

data class Recipe(
    val emoji: String,
    val name: String,
    val minutes: Int,
    val kcal: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val meal: String,
    val ingredients: List<String>,
    val steps: List<String>,
)

val sampleRecipes = listOf(
    Recipe("🥗", "Veggie Bowl", 15, 320, 14, 42, 10, "Lunch",
        listOf("1 cup cooked quinoa", "1/2 cup chickpeas", "Mixed vegetables", "1 tbsp olive oil", "Lemon, salt, pepper"),
        listOf("Cook quinoa and let it cool.", "Chop vegetables and toss with chickpeas.", "Add quinoa, oil and lemon, mix well.")),
    Recipe("🥙", "Protein Salad", 10, 280, 22, 18, 12, "Lunch",
        listOf("100 g paneer cubes", "Cucumber, tomato, onion", "Sprouts", "Lemon, chaat masala"),
        listOf("Lightly pan-sear the paneer.", "Mix with chopped vegetables and sprouts.", "Season and serve fresh.")),
    Recipe("🍲", "Moong Dal Chilla", 20, 250, 15, 30, 7, "Breakfast",
        listOf("1/2 cup moong dal (soaked)", "Green chilli, ginger", "Chopped onion", "Salt, 1 tsp oil"),
        listOf("Grind soaked dal into a batter.", "Add spices and onion.", "Cook thin chillas on a hot pan.")),
    Recipe("🍳", "Egg Bhurji Wrap", 12, 300, 20, 25, 14, "Breakfast",
        listOf("2 eggs", "1 whole wheat roti", "Onion, tomato, chilli", "Salt, turmeric"),
        listOf("Scramble eggs with onion and tomato.", "Spoon onto a warm roti and roll.")),
    Recipe("🍛", "Paneer Tikka Bowl", 25, 380, 24, 30, 18, "Dinner",
        listOf("150 g paneer", "Curd and tikka masala", "Bell peppers", "1/2 cup rice"),
        listOf("Marinate paneer and peppers in curd and masala.", "Grill or pan-cook until charred.", "Serve over rice.")),
)

@Composable
fun RecipesScreen(onOpenRecipe: (Int) -> Unit) {
    var filter by remember { mutableIntStateOf(0) }
    val filters = listOf("All", "Breakfast", "Lunch", "Dinner")
    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.lg)) {
        ScreenHeader("Healthy Recipes", trailing = "🔍")
        FilterChipRow(filters, filter, { filter = it })
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = Spacing.lg, bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            sampleRecipes.forEachIndexed { index, r ->
                if (filter == 0 || r.meal == filters[filter]) {
                    FitCard(onClick = { onOpenRecipe(index) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            EmojiBadge(r.emoji, size = 72.dp)
                            Column(Modifier.weight(1f).padding(horizontal = Spacing.md)) {
                                Text(r.name, style = MaterialTheme.typography.titleMedium)
                                Text("${r.minutes} min • ${r.kcal} kcal", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("♡", fontSize = 22.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecipeDetailScreen(recipe: Recipe, onBack: () -> Unit) {
    var servings by remember { mutableIntStateOf(1) }
    var favourite by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        ScreenHeader(recipe.name, onBack = onBack, trailing = if (favourite) "♥" else "♡", onTrailing = { favourite = !favourite })
        Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) { EmojiBadge(recipe.emoji, size = 130.dp) }
        Text("${recipe.minutes} min • ${recipe.meal}", Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        FitCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Servings", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text("−", fontSize = 28.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(Spacing.sm).clickableIf { if (servings > 1) servings-- })
                Text("$servings", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = Spacing.md))
                Text("+", fontSize = 28.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(Spacing.sm).clickableIf { servings++ })
            }
        }
        SectionTitle("Nutrition (total)")
        FitCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                NutrientCell("${recipe.kcal * servings}", "kcal", FitMateColors.Calories)
                NutrientCell("${recipe.protein * servings} g", "Protein", FitMateColors.Success)
                NutrientCell("${recipe.carbs * servings} g", "Carbs", MaterialTheme.colorScheme.primary)
                NutrientCell("${recipe.fat * servings} g", "Fat", FitMateColors.Warning)
            }
        }
        SectionTitle("Ingredients")
        FitCard { recipe.ingredients.forEach { Text("• $it", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 2.dp)) } }
        SectionTitle("Steps")
        FitCard {
            recipe.steps.forEachIndexed { i, s -> Text("${i + 1}. $s", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 4.dp)) }
        }
        Text("Nutrition values are estimates and can be adjusted.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun NutrientCell(value: String, label: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun Modifier.clickableIf(onClick: () -> Unit): Modifier = this.then(Modifier.clickable(onClick = onClick))
