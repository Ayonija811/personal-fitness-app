package com.ayonija.fitness.feature.history.domain

import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    /** Oldest first. */
    val entries: Flow<List<WorkoutLogEntry>>
    suspend fun add(entry: WorkoutLogEntry)
    suspend fun delete(id: Long)
}
