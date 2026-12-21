package com.ayonija.fitness.feature.nutrition.domain

import kotlinx.coroutines.flow.Flow

/** The user's own targets, if they have overridden the recommendation. */
interface NutritionGoalsRepository {
    val custom: Flow<NutritionTargets?>
    suspend fun save(targets: NutritionTargets)
    suspend fun clear()
}
