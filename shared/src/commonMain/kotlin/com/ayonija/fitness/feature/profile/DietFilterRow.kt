package com.ayonija.fitness.feature.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ayonija.fitness.core.designsystem.components.FilterChipRow
import com.ayonija.fitness.feature.profile.domain.Diet

private val DIET_CHOICES = listOf(Diet.VEGETARIAN, Diet.EGGETARIAN, Diet.VEGAN, Diet.NON_VEGETARIAN)

private fun Diet.chipLabel(): String = when (this) {
    Diet.VEGETARIAN -> "🥬 Veg"
    Diet.EGGETARIAN -> "🥚 Veg + Egg"
    Diet.VEGAN -> "🌱 Vegan"
    Diet.NON_VEGETARIAN -> "🍗 Non-veg"
}

/** Lets people browse foods and recipes for a diet. It does not change the saved profile. */
@Composable
fun DietFilterRow(selected: Diet, onSelect: (Diet) -> Unit, modifier: Modifier = Modifier) {
    FilterChipRow(DIET_CHOICES.map { it.chipLabel() }, DIET_CHOICES.indexOf(selected), { onSelect(DIET_CHOICES[it]) }, modifier)
}
