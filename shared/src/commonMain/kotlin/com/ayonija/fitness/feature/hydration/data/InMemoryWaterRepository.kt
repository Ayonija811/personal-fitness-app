package com.ayonija.fitness.feature.hydration.data

import com.ayonija.fitness.feature.hydration.domain.WaterEntry
import com.ayonija.fitness.feature.hydration.domain.WaterRepository
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Temporary storage (lost when the app closes). Replaced by a SQLDelight repository later. */
class InMemoryWaterRepository(
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : WaterRepository {
    private val state = MutableStateFlow<List<WaterEntry>>(emptyList())
    private var nextId = 1L

    override val entries: Flow<List<WaterEntry>> = state.asStateFlow()

    override suspend fun add(amountMl: Int) {
        val entry = WaterEntry(id = nextId++, amountMl = amountMl, epochMillis = nowMillis())
        state.update { it + entry }
    }
}
