package com.ayonija.fitness.feature.progress.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.progress.domain.WeightEntry
import com.ayonija.fitness.feature.progress.domain.WeightRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate

class SqlDelightWeightRepository(database: FitMateDatabase) : WeightRepository {
    private val queries = database.weightEntryQueries

    override val entries: Flow<List<WeightEntry>> =
        queries.selectAll().asFlow().mapToList(Dispatchers.Default).map { rows ->
            rows.mapNotNull { r -> runCatching { LocalDate.parse(r.dateIso) }.getOrNull()?.let { WeightEntry(it, r.kg) } }
        }

    override suspend fun save(entry: WeightEntry) {
        withContext(Dispatchers.Default) { queries.upsertEntry(entry.date.toString(), entry.kg) }
    }

    override suspend fun delete(entry: WeightEntry) {
        withContext(Dispatchers.Default) { queries.deleteEntry(entry.date.toString()) }
    }
}
