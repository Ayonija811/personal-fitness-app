package com.ayonija.fitness.feature.recipes.domain

import com.ayonija.fitness.feature.nutrition.domain.ObserveNutritionPlanUseCase
import com.ayonija.fitness.feature.nutrition.domain.ObserveTodayDiaryUseCase
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

interface RecipeFavoritesRepository {
    val ids: Flow<Set<String>>
    suspend fun setFavourite(id: String, favourite: Boolean)
}

class ToggleFavouriteUseCase(private val repository: RecipeFavoritesRepository) {
    suspend operator fun invoke(id: String, currentlyFavourite: Boolean) = repository.setFavourite(id, !currentlyFavourite)
}

/** Calories left today (daily target minus what is logged). Null until a profile exists; never below zero. */
class ObserveCaloriesLeftUseCase(
    private val plan: ObserveNutritionPlanUseCase,
    private val diary: ObserveTodayDiaryUseCase,
) {
    operator fun invoke(): Flow<Int?> = combine(plan(), diary()) { p, d ->
        p?.let { (it.active.kcal - d.totals.kcal.roundToInt()).coerceAtLeast(0) }
    }
}

/** True when the recipe's calories fit into what is left today. Null when there is no target to compare with. */
fun fitsCaloriesLeft(recipeKcal: Int, caloriesLeft: Int?): Boolean? = caloriesLeft?.let { recipeKcal <= it }
