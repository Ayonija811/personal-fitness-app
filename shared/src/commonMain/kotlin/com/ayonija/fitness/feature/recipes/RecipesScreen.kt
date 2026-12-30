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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ayonija.fitness.feature.profile.DietFilterRow
import com.ayonija.fitness.feature.profile.domain.Allergen
import com.ayonija.fitness.feature.profile.domain.Diet
import com.ayonija.fitness.feature.profile.domain.FoodType
import com.ayonija.fitness.feature.profile.domain.allows
import com.ayonija.fitness.feature.recipes.domain.fitsCaloriesLeft
import org.koin.compose.viewmodel.koinViewModel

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
    val type: FoodType = FoodType.VEGAN,
    val allergens: Set<Allergen> = emptySet(),
) {
    /** Stable key for saving favourites. Derived from the name, so keep names unique. */
    val id: String get() = name.lowercase().filter { it.isLetterOrDigit() || it == ' ' }.trim().replace(' ', '_')
}

val sampleRecipes = listOf(
    Recipe("🥗", "Veggie Bowl", 15, 320, 14, 42, 10, "Lunch",
        listOf("1 cup cooked quinoa", "1/2 cup chickpeas", "Mixed vegetables", "1 tbsp olive oil", "Lemon, salt, pepper"),
        listOf("Cook quinoa and let it cool.", "Chop vegetables and toss with chickpeas.", "Add quinoa, oil and lemon, mix well.")),
    Recipe("🥙", "Protein Salad", 10, 280, 22, 18, 12, "Lunch",
        listOf("100 g paneer cubes", "Cucumber, tomato, onion", "Sprouts", "Lemon, chaat masala"),
        listOf("Lightly pan-sear the paneer.", "Mix with chopped vegetables and sprouts.", "Season and serve fresh."), FoodType.VEGETARIAN, setOf(Allergen.DAIRY)),
    Recipe("🍲", "Moong Dal Chilla", 20, 250, 15, 30, 7, "Breakfast",
        listOf("1/2 cup moong dal (soaked)", "Green chilli, ginger", "Chopped onion", "Salt, 1 tsp oil"),
        listOf("Grind soaked dal into a batter.", "Add spices and onion.", "Cook thin chillas on a hot pan.")),
    Recipe("🍳", "Egg Bhurji Wrap", 12, 300, 20, 25, 14, "Breakfast",
        listOf("2 eggs", "1 whole wheat roti", "Onion, tomato, chilli", "Salt, turmeric"),
        listOf("Scramble eggs with onion and tomato.", "Spoon onto a warm roti and roll."), FoodType.EGG, setOf(Allergen.EGG, Allergen.GLUTEN)),
    Recipe("🍛", "Paneer Tikka Bowl", 25, 380, 24, 30, 18, "Dinner",
        listOf("150 g paneer", "Curd and tikka masala", "Bell peppers", "1/2 cup rice"),
        listOf("Marinate paneer and peppers in curd and masala.", "Grill or pan-cook until charred.", "Serve over rice."), FoodType.VEGETARIAN, setOf(Allergen.DAIRY)),
    Recipe("🍗", "Grilled Chicken Salad", 20, 340, 34, 14, 16, "Lunch",
        listOf("150 g chicken breast", "Lettuce, cucumber, tomato", "1 tbsp olive oil", "Lemon, pepper, salt"),
        listOf("Season and grill the chicken until cooked through.", "Slice and place over chopped vegetables.", "Dress with oil and lemon."), FoodType.NON_VEG),
    Recipe("🍛", "Chicken Curry & Roti", 35, 460, 36, 38, 17, "Dinner",
        listOf("150 g chicken", "Onion, tomato, ginger-garlic", "Curry spices, 1 tsp oil", "2 whole wheat rotis"),
        listOf("Cook the onion, tomato and spices into a masala.", "Add chicken and simmer until tender.", "Serve with warm rotis."), FoodType.NON_VEG, setOf(Allergen.GLUTEN)),
    Recipe("🐟", "Fish & Veggies", 25, 300, 30, 10, 14, "Dinner",
        listOf("150 g fish fillet", "Zucchini, beans, carrot", "1 tsp oil", "Lemon, turmeric, salt"),
        listOf("Marinate fish with turmeric, salt and lemon.", "Pan-sear 3-4 minutes per side.", "Saute the vegetables and serve together."), FoodType.NON_VEG, setOf(Allergen.FISH)),
    Recipe("🥣", "Oats Banana Bowl", 10, 320, 12, 52, 8, "Breakfast",
        listOf("1/2 cup oats", "1 cup milk", "1 banana, sliced", "1 tsp honey", "Cinnamon"),
        listOf("Cook oats in milk for 4-5 minutes.", "Top with banana, honey and cinnamon."), FoodType.VEGETARIAN, setOf(Allergen.DAIRY, Allergen.GLUTEN)),
    Recipe("🥞", "Besan Chilla with Curd", 15, 280, 14, 30, 11, "Breakfast",
        listOf("1/2 cup besan", "Onion, tomato, green chilli", "Ajwain, salt", "1/2 cup curd"),
        listOf("Mix besan with water and spices into a batter.", "Cook thin chillas on a hot pan.", "Serve with curd."), FoodType.VEGETARIAN, setOf(Allergen.DAIRY)),
    Recipe("🥣", "Vegetable Poha", 15, 280, 6, 48, 7, "Breakfast",
        listOf("1 cup thick poha", "Onion, peas, carrot", "1 tbsp peanuts", "Mustard seeds, curry leaves, turmeric", "Lemon"),
        listOf("Rinse poha and let it soften.", "Temper mustard seeds, curry leaves and peanuts.", "Add vegetables and poha, cook 3 minutes, finish with lemon."), FoodType.VEGAN, setOf(Allergen.PEANUT)),
    Recipe("🍘", "Idli Sambar", 20, 260, 10, 48, 3, "Breakfast",
        listOf("3 idlis", "1 bowl sambar", "Coconut chutney (small)"),
        listOf("Steam the idlis until soft.", "Serve hot with sambar and chutney.")),
    Recipe("🍚", "Rajma Rice Bowl", 30, 450, 16, 78, 8, "Lunch",
        listOf("1 bowl cooked rajma", "1 cup cooked rice", "Onion, tomato, spices", "Salad on the side"),
        listOf("Cook onion-tomato masala and add boiled rajma.", "Simmer 10 minutes.", "Serve over rice with salad.")),
    Recipe("🍲", "Dal Roti Plate", 25, 420, 17, 68, 8, "Lunch",
        listOf("1 bowl dal", "2 whole wheat rotis", "Cucumber salad", "Lemon"),
        listOf("Cook dal with a simple tadka.", "Make fresh rotis.", "Serve with salad."), FoodType.VEGAN, setOf(Allergen.GLUTEN)),
    Recipe("🥗", "Chole Salad Bowl", 15, 340, 15, 48, 9, "Lunch",
        listOf("1 cup boiled chickpeas", "Onion, tomato, cucumber", "Lemon, chaat masala", "Coriander"),
        listOf("Toss chickpeas with chopped vegetables.", "Season with lemon and chaat masala.")),
    Recipe("🍱", "Chicken Tikka Wrap", 25, 450, 32, 42, 17, "Lunch",
        listOf("100 g chicken tikka", "1 whole wheat roti", "Onion, cucumber, mint chutney", "Curd for the marinade"),
        listOf("Marinate chicken in curd and spices, then grill.", "Place on a roti with salad and chutney and roll."), FoodType.NON_VEG, setOf(Allergen.DAIRY, Allergen.GLUTEN)),
    Recipe("🥘", "Tofu Stir Fry", 20, 290, 20, 14, 17, "Dinner",
        listOf("150 g tofu cubes", "Capsicum, broccoli, carrot", "1 tsp soy sauce", "Garlic, 1 tsp oil"),
        listOf("Sear tofu until golden.", "Stir-fry vegetables on high heat.", "Add tofu and soy sauce and toss."), FoodType.VEGAN, setOf(Allergen.SOY)),
    Recipe("🥬", "Palak Paneer & Roti", 30, 480, 22, 40, 26, "Dinner",
        listOf("100 g paneer", "2 cups spinach, blanched", "Onion, tomato, garlic", "2 rotis"),
        listOf("Blend blanched spinach into a puree.", "Cook onion-tomato masala, add puree and paneer.", "Serve with rotis."), FoodType.VEGETARIAN, setOf(Allergen.DAIRY, Allergen.GLUTEN)),
    Recipe("🍳", "Egg Fried Rice", 20, 420, 15, 60, 13, "Dinner",
        listOf("1 cup cooked rice", "2 eggs", "Spring onion, carrot, beans", "1 tsp soy sauce, 1 tsp oil"),
        listOf("Scramble the eggs and set aside.", "Stir-fry vegetables, add rice and sauce.", "Fold in the eggs."), FoodType.EGG, setOf(Allergen.EGG, Allergen.SOY)),
    Recipe("🥗", "Sprouts Chaat", 10, 150, 9, 24, 2, "Snacks",
        listOf("1 cup moong sprouts", "Onion, tomato, cucumber", "Lemon, chaat masala", "Coriander"),
        listOf("Steam the sprouts lightly.", "Mix with chopped vegetables and seasoning.")),
    Recipe("🥛", "Fruit & Nut Yogurt Bowl", 5, 220, 9, 28, 8, "Snacks",
        listOf("3/4 cup curd", "1/2 apple, chopped", "5 almonds or walnuts, chopped", "1 tsp honey"),
        listOf("Spoon curd into a bowl.", "Top with fruit, nuts and honey."), FoodType.VEGETARIAN, setOf(Allergen.DAIRY, Allergen.TREE_NUT)),
)

/** Recipes a person on [diet] can eat, keeping their position in [sampleRecipes] so navigation by index still works. */
fun recipesFor(diet: Diet, avoid: Set<Allergen> = emptySet()): List<IndexedValue<Recipe>> =
    sampleRecipes.withIndex().filter { diet.allows(it.value.type) && it.value.allergens.none { a -> a in avoid } }

@Composable
fun RecipesScreen(onOpenRecipe: (Int) -> Unit, viewModel: RecipesViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val diet = state.diet
    var filter by remember { mutableIntStateOf(0) }
    val filters = listOf("All", "Breakfast", "Lunch", "Dinner", "Snacks", "♥ Favourites")
    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.lg)) {
        ScreenHeader("Healthy Recipes", trailing = "🔍")
        FilterChipRow(filters, filter, { filter = it })
        DietFilterRow(diet, viewModel::setDiet, Modifier.padding(top = Spacing.sm))
        if (state.avoid.isNotEmpty()) {
            Text(
                "Hiding recipes with: ${state.avoid.joinToString { it.label }}",
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = Spacing.xs),
            )
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = Spacing.lg, bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            val shown = recipesFor(diet, state.avoid).filter {
                when (filter) {
                    0 -> true
                    filters.lastIndex -> it.value.id in state.favourites
                    else -> it.value.meal == filters[filter]
                }
            }
            if (shown.isEmpty()) {
                Text(if (filter == filters.lastIndex) "Tap the ♡ on a recipe to save it here." else "No recipes for this diet and meal yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            shown.forEach { (index, r) ->
                run {
                    FitCard(onClick = { onOpenRecipe(index) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            EmojiBadge(r.emoji, size = 72.dp)
                            Column(Modifier.weight(1f).padding(horizontal = Spacing.md)) {
                                Text(r.name, style = MaterialTheme.typography.titleMedium)
                                Text("${r.minutes} min • ${r.kcal} kcal", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                FitBadge(r.kcal, state.caloriesLeft)
                            }
                            Text(
                                if (r.id in state.favourites) "♥" else "♡", fontSize = 24.sp, color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable { viewModel.toggleFavourite(r) }.padding(Spacing.sm),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecipeDetailScreen(recipe: Recipe, onBack: () -> Unit, viewModel: RecipesViewModel = koinViewModel()) {
    var servings by remember { mutableIntStateOf(1) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val favourite = recipe.id in state.favourites
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        ScreenHeader(recipe.name, onBack = onBack, trailing = if (favourite) "♥" else "♡", onTrailing = { viewModel.toggleFavourite(recipe) })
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
        FitBadge(recipe.kcal * servings, state.caloriesLeft, detailed = true)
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

/** Shows whether the recipe fits the calories left today. Hidden when there is no daily target yet. */
@Composable
private fun FitBadge(kcal: Int, caloriesLeft: Int?, detailed: Boolean = false) {
    val fits = fitsCaloriesLeft(kcal, caloriesLeft) ?: return
    val text = when {
        fits && detailed -> "✓ Fits your calories left today ($caloriesLeft kcal)"
        fits -> "✓ Fits today"
        detailed -> "More than your calories left today ($caloriesLeft kcal)"
        else -> "More than calories left"
    }
    Text(
        text, style = MaterialTheme.typography.labelSmall,
        color = if (fits) FitMateColors.Success else MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
