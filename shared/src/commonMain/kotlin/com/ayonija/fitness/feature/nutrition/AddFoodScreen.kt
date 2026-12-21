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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.EmojiBadge
import com.ayonija.fitness.core.designsystem.components.FilterChipRow
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.FitTextField
import com.ayonija.fitness.core.designsystem.components.PrimaryButton
import com.ayonija.fitness.core.designsystem.components.ScreenHeader

private data class Food(val emoji: String, val name: String, val serving: String, val kcal: Int)

private val foods = listOf(
    Food("🍲", "Dal (cooked)", "1 bowl", 150),
    Food("🫓", "Roti", "1 piece", 100),
    Food("🧀", "Paneer Bhurji", "1 serving", 220),
    Food("🍘", "Idli", "2 pieces", 120),
    Food("🍚", "Rice (cooked)", "1 cup", 200),
    Food("🥣", "Poha", "1 plate", 250),
    Food("🫘", "Rajma", "1 bowl", 210),
    Food("🥚", "Boiled Egg", "1 egg", 78),
)

@Composable
fun AddFoodScreen(onBack: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var meal by remember { mutableIntStateOf(1) }
    var selected by remember { mutableStateOf<Food?>(null) }
    var servings by remember { mutableIntStateOf(1) }
    val meals = listOf("Breakfast", "Lunch", "Dinner", "Snacks")
    val results = foods.filter { it.name.contains(query, ignoreCase = true) }

    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.lg)) {
        ScreenHeader("Add Food", onBack = onBack)
        FilterChipRow(meals, meal, { meal = it })
        Column(Modifier.padding(top = Spacing.md)) { FitTextField(query, { query = it }, "Search food (e.g. dal, roti)", "🔍") }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = Spacing.md, bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            results.forEach { f ->
                FitCard(onClick = { selected = f; servings = 1 }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EmojiBadge(f.emoji, size = 44.dp)
                        Column(Modifier.weight(1f).padding(horizontal = Spacing.md)) {
                            Text(f.name, style = MaterialTheme.typography.titleMedium)
                            Text("${f.serving} • ${f.kcal} kcal", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(if (selected == f) "✓" else "+", fontSize = 22.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            if (results.isEmpty()) Text("No foods found", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        selected?.let { food ->
            FitCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(food.name, style = MaterialTheme.typography.titleMedium)
                        Text("${food.kcal * servings} kcal (estimate)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("−", fontSize = 28.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { if (servings > 1) servings-- }.padding(Spacing.sm))
                    Text("$servings", style = MaterialTheme.typography.titleMedium)
                    Text("+", fontSize = 28.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { servings++ }.padding(Spacing.sm))
                }
            }
            PrimaryButton("Add to ${meals[meal]}", onBack, Modifier.padding(top = Spacing.md))
        }
        Column(Modifier.fillMaxWidth().padding(bottom = Spacing.md)) {}
    }
}
