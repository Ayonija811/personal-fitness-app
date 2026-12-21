package com.ayonija.fitness.feature.hydration.domain

import kotlinx.coroutines.flow.Flow

/** Storage contract. The in-memory version is replaced by SQLDelight later without touching callers. */
interface WaterRepository {
    val entries: Flow<List<WaterEntry>>
    suspend fun add(amountMl: Int)
}
