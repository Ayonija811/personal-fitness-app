package com.ayonija.fitness.feature.nutrition

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.nutrition.data.SqlDelightNutritionGoalsRepository
import com.ayonija.fitness.feature.nutrition.domain.NutritionTargets
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class SqlDelightNutritionGoalsRepositoryTest {
    private fun newRepo(): SqlDelightNutritionGoalsRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        FitMateDatabase.Schema.create(driver)
        return SqlDelightNutritionGoalsRepository(FitMateDatabase(driver))
    }

    @Test
    fun noOverrideByDefault() = runTest { assertNull(newRepo().custom.first()) }

    @Test
    fun savesReplacesAndClears() = runTest {
        val repo = newRepo()
        repo.save(NutritionTargets(1800, 90, 200, 60))
        assertEquals(NutritionTargets(1800, 90, 200, 60), repo.custom.first())
        repo.save(NutritionTargets(2000, 100, 250, 65))
        assertEquals(NutritionTargets(2000, 100, 250, 65), repo.custom.first())
        repo.clear()
        assertNull(repo.custom.first())
    }
}
