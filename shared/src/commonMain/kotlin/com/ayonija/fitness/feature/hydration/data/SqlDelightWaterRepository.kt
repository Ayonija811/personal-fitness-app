package com.ayonija.fitness.feature.hydration.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.hydration.domain.WaterEntry
import com.ayonija.fitness.feature.hydration.domain.WaterRepository
import kotlin.time.Clock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Persistent water log backed by SQLite. Emits a new list whenever the table changes. */
class SqlDelightWaterRepository(
    database: FitMateDatabase,
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : WaterRepository {
    private val queries = database.waterEntryQueries

    override val entries: Flow<List<WaterEntry>> =
        queries.selectAll().asFlow().mapToList(Dispatchers.Default)
            .map { rows -> rows.map { WaterEntry(id = it.id, amountMl = it.amountMl.toInt(), epochMillis = it.epochMillis) } }

    override suspend fun add(amountMl: Int) {
        withContext(Dispatchers.Default) { queries.insertEntry(amountMl.toLong(), nowMillis()) }
    }
}
