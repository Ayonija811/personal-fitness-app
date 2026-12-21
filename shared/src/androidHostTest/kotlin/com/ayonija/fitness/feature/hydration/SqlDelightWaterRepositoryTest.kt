package com.ayonija.fitness.feature.hydration

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.hydration.data.SqlDelightWaterRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class SqlDelightWaterRepositoryTest {
    private fun newRepo(clock: () -> Long): SqlDelightWaterRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        FitMateDatabase.Schema.create(driver)
        return SqlDelightWaterRepository(FitMateDatabase(driver), clock)
    }

    @Test
    fun startsEmpty() = runTest {
        assertTrue(newRepo { 1L }.entries.first().isEmpty())
    }

    @Test
    fun savesEntriesNewestFirstWithStableIds() = runTest {
        var now = 1_000L
        val repo = newRepo { now }
        repo.add(250)
        now = 2_000L
        repo.add(500)

        val entries = repo.entries.first()
        assertEquals(listOf(500, 250), entries.map { it.amountMl })
        assertEquals(listOf(2_000L, 1_000L), entries.map { it.epochMillis })
        assertEquals(2, entries.map { it.id }.toSet().size)
    }
}
