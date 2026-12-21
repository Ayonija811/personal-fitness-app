package com.ayonija.fitness.feature.history.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.history.domain.HistoryRepository
import com.ayonija.fitness.feature.history.domain.LogKind
import com.ayonija.fitness.feature.history.domain.WorkoutLogEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate

class SqlDelightHistoryRepository(database: FitMateDatabase) : HistoryRepository {
    private val queries = database.workoutLogQueries

    override val entries: Flow<List<WorkoutLogEntry>> =
        queries.selectAll().asFlow().mapToList(Dispatchers.Default).map { rows ->
            rows.mapNotNull { r ->
                // A row with an unreadable date or kind is skipped instead of crashing the screen.
                val date = runCatching { LocalDate.parse(r.dateIso) }.getOrNull() ?: return@mapNotNull null
                val kind = LogKind.entries.firstOrNull { it.name == r.kind } ?: return@mapNotNull null
                WorkoutLogEntry(r.id, date, r.epochMillis, kind, r.name, r.emoji, r.minutes.toInt(), r.kcal.toInt(), r.setsDone.toInt(), r.totalSets.toInt())
            }
        }

    override suspend fun add(entry: WorkoutLogEntry) {
        withContext(Dispatchers.Default) {
            queries.insertEntry(
                entry.date.toString(), entry.epochMillis, entry.kind.name, entry.name, entry.emoji,
                entry.minutes.toLong(), entry.kcal.toLong(), entry.setsDone.toLong(), entry.totalSets.toLong(),
            )
        }
    }

    override suspend fun delete(id: Long) {
        withContext(Dispatchers.Default) { queries.deleteEntry(id) }
    }
}
