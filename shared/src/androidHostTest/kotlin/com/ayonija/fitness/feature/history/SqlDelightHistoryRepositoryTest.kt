package com.ayonija.fitness.feature.history

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.history.data.SqlDelightHistoryRepository
import com.ayonija.fitness.feature.history.domain.LogKind
import com.ayonija.fitness.feature.history.domain.WorkoutLogEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class SqlDelightHistoryRepositoryTest {
    private fun newDb(): FitMateDatabase {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        FitMateDatabase.Schema.create(driver)
        return FitMateDatabase(driver)
    }

    @Test
    fun savesReadsBackOldestFirstAndDeletes() = runTest {
        val repo = SqlDelightHistoryRepository(newDb())
        repo.add(WorkoutLogEntry(0, LocalDate(2026, 12, 22), 2_000, LogKind.ACTIVITY, "Walk", "🚶", 30, 110))
        repo.add(WorkoutLogEntry(0, LocalDate(2026, 12, 21), 1_000, LogKind.GYM, "Full Body", "🏋️", 40, 200, 9, 12))
        val all = repo.entries.first()
        assertEquals(listOf("Full Body", "Walk"), all.map { it.name })
        val gym = all.first()
        assertEquals(LocalDate(2026, 12, 21), gym.date)
        assertEquals(LogKind.GYM, gym.kind)
        assertEquals(9, gym.setsDone)
        assertEquals(12, gym.totalSets)
        assertEquals(200, gym.kcal)
        assertTrue(gym.id > 0)
        repo.delete(gym.id)
        assertEquals(listOf("Walk"), repo.entries.first().map { it.name })
    }
}
