package com.ayonija.fitness.feature.nutrition.domain

import kotlinx.coroutines.flow.Flow

interface MealRepository {
    val entries: Flow<List<MealEntry>>

    /** Saves a new entry; the repository assigns the id. */
    suspend fun add(entry: MealEntry)
    suspend fun delete(id: Long)
}
