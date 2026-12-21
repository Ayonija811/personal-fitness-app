package com.ayonija.fitness.feature.recipes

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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.EmojiBadge
import com.ayonija.fitness.core.designsystem.components.FilterChipRow
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.ScreenHeader

private data class Recipe(val emoji: String, val name: String, val minutes: Int, val kcal: Int, val meal: String)

private val recipes = listOf(
    Recipe("🥗", "Veggie Bowl", 15, 320, "Lunch"),
    Recipe("🥙", "Protein Salad", 10, 280, "Lunch"),
    Recipe("🍲", "Moong Dal Chilla", 20, 250, "Breakfast"),
    Recipe("🍳", "Egg Bhurji Wrap", 12, 300, "Breakfast"),
    Recipe("🍛", "Paneer Tikka Bowl", 25, 380, "Dinner"),
)

@Composable
fun RecipesScreen() {
    var filter by remember { mutableIntStateOf(0) }
    val filters = listOf("All", "Breakfast", "Lunch", "Dinner")
    val shown = if (filter == 0) recipes else recipes.filter { it.meal == filters[filter] }
    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.lg)) {
        ScreenHeader("Healthy Recipes", trailing = "🔍")
        FilterChipRow(filters, filter, { filter = it })
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(top = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            shown.forEach { r ->
                FitCard {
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
