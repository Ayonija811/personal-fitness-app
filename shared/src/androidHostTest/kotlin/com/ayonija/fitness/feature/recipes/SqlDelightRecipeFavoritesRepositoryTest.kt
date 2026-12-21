package com.ayonija.fitness.feature.recipes

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.recipes.data.SqlDelightRecipeFavoritesRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class SqlDelightRecipeFavoritesRepositoryTest {
    @Test
    fun addRemoveAndDuplicateAdds() = runTest {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        FitMateDatabase.Schema.create(driver)
        val repo = SqlDelightRecipeFavoritesRepository(FitMateDatabase(driver))
        assertEquals(emptySet(), repo.ids.first())
        repo.setFavourite("a", true)
        repo.setFavourite("a", true) // adding twice must not fail or duplicate
        repo.setFavourite("b", true)
        assertEquals(setOf("a", "b"), repo.ids.first())
        repo.setFavourite("a", false)
        repo.setFavourite("zzz", false) // removing something not saved is harmless
        assertEquals(setOf("b"), repo.ids.first())
    }
}
