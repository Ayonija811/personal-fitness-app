package com.ayonija.fitness.feature.progress.domain

import kotlinx.coroutines.flow.Flow

interface WeightRepository {
    /** Oldest first, one entry per day. */
    val entries: Flow<List<WeightEntry>>
    suspend fun save(entry: WeightEntry)
    suspend fun delete(entry: WeightEntry)
}
