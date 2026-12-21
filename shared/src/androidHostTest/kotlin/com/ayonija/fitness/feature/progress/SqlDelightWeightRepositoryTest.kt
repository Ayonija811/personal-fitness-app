package com.ayonija.fitness.feature.progress

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.progress.data.SqlDelightWeightRepository
import com.ayonija.fitness.feature.progress.domain.WeightEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class SqlDelightWeightRepositoryTest {
    private fun repo(): SqlDelightWeightRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        FitMateDatabase.Schema.create(driver)
        return SqlDelightWeightRepository(FitMateDatabase(driver))
    }

    @Test
    fun oneEntryPerDayOrderedOldestFirstAndDeletable() = runTest {
        val r = repo()
        r.save(WeightEntry(LocalDate(2026, 12, 22), 60.2))
        r.save(WeightEntry(LocalDate(2026, 12, 20), 61.0))
        r.save(WeightEntry(LocalDate(2026, 12, 22), 59.9)) // replaces
        assertEquals(listOf(61.0, 59.9), r.entries.first().map { it.kg })
        assertEquals(LocalDate(2026, 12, 20), r.entries.first().first().date)
        r.delete(WeightEntry(LocalDate(2026, 12, 20), 61.0))
        assertEquals(listOf(59.9), r.entries.first().map { it.kg })
    }
}
