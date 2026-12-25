package com.ayonija.fitness.feature.nutrition.domain

import com.ayonija.fitness.feature.profile.domain.Allergen
import com.ayonija.fitness.feature.profile.domain.FoodType

enum class MealType(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACKS("Snacks");

    companion object {
        /** Sensible default meal for the time of day (0-23). */
        fun forHour(hour: Int): MealType = when (hour) {
            in 4..10 -> BREAKFAST
            in 11..15 -> LUNCH
            in 16..18 -> SNACKS
            else -> DINNER
        }
    }
}

/** Nutrition for exactly one serving of [servingLabel]. Values are approximate estimates. */
data class FoodItem(
    val id: String,
    val name: String,
    val emoji: String,
    val servingLabel: String,
    val kcal: Double,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fibreG: Double,
    val type: FoodType = FoodType.VEGAN,
    val allergens: Set<Allergen> = emptySet(),
)

data class NutritionTotals(
    val kcal: Double = 0.0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val fibreG: Double = 0.0,
) {
    operator fun plus(other: NutritionTotals) = NutritionTotals(
        kcal + other.kcal, proteinG + other.proteinG, carbsG + other.carbsG, fatG + other.fatG, fibreG + other.fibreG,
    )

    companion object {
        val ZERO = NutritionTotals()

        /** Totals for [servings] servings of [food]. Plain multiplication, nothing estimated by AI. */
        fun of(food: FoodItem, servings: Double) = NutritionTotals(
            food.kcal * servings, food.proteinG * servings, food.carbsG * servings, food.fatG * servings, food.fibreG * servings,
        )
    }
}

/** A logged food. Name and totals are stored as a snapshot so history stays stable if the catalog changes. */
data class MealEntry(
    val id: Long,
    val mealType: MealType,
    val foodId: String,
    val foodName: String,
    val emoji: String,
    val servings: Double,
    val totals: NutritionTotals,
    val epochMillis: Long,
)

data class MealSection(val mealType: MealType, val entries: List<MealEntry>) {
    val kcal: Double get() = entries.sumOf { it.totals.kcal }
}

data class DiarySummary(val totals: NutritionTotals, val sections: List<MealSection>)
