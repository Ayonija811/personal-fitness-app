package com.ayonija.fitness.feature.workout.domain

import kotlinx.coroutines.flow.Flow

interface WeekRepository {
    /** Emits [WeekAdjustments] (empty when nothing was changed) for the week starting on [weekStart] (ISO date of the Monday). */
    fun observe(weekStart: String): Flow<WeekAdjustments>
    suspend fun save(weekStart: String, adjustments: WeekAdjustments)
    suspend fun clear(weekStart: String)
}
