package com.ayonija.fitness.feature.profile

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.profile.data.SqlDelightProfileRepository
import com.ayonija.fitness.feature.profile.domain.Goal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class SqlDelightProfileRepositoryTest {
    private fun newRepo(): SqlDelightProfileRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        FitMateDatabase.Schema.create(driver)
        return SqlDelightProfileRepository(FitMateDatabase(driver))
    }

    @Test
    fun emptyUntilSaved() = runTest {
        assertNull(newRepo().profile.first())
    }

    @Test
    fun roundTripsEveryField() = runTest {
        val repo = newRepo()
        repo.save(sampleProfile())
        assertEquals(sampleProfile(), repo.profile.first())
    }

    @Test
    fun savingAgainReplacesTheSingleProfile() = runTest {
        val repo = newRepo()
        repo.save(sampleProfile())
        repo.save(sampleProfile(age = 30, goal = Goal.STRENGTH))
        assertEquals(sampleProfile(age = 30, goal = Goal.STRENGTH), repo.profile.first())
    }
}
