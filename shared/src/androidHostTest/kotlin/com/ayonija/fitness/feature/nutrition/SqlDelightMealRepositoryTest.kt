package com.ayonija.fitness.feature.nutrition

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.nutrition.data.SqlDelightMealRepository
import com.ayonija.fitness.feature.nutrition.domain.FoodCatalog
import com.ayonija.fitness.feature.nutrition.domain.MealEntry
import com.ayonija.fitness.feature.nutrition.domain.MealType
import com.ayonija.fitness.feature.nutrition.domain.NutritionTotals
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class SqlDelightMealRepositoryTest {
    private fun newRepo(): SqlDelightMealRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        FitMateDatabase.Schema.create(driver)
        return SqlDelightMealRepository(FitMateDatabase(driver))
    }

    private fun entry(foodId: String, servings: Double, at: Long, meal: MealType = MealType.LUNCH): MealEntry {
        val food = FoodCatalog.byId(foodId)!!
        return MealEntry(0, meal, food.id, food.name, food.emoji, servings, NutritionTotals.of(food, servings), at)
    }

    @Test
    fun savesAndReadsBackEveryField() = runTest {
        val repo = newRepo()
        repo.add(entry("dal", 1.5, 1_000))
        val saved = repo.entries.first().single()
        assertEquals("dal", saved.foodId)
        assertEquals(MealType.LUNCH, saved.mealType)
        assertEquals(1.5, saved.servings, 0.0001)
        assertEquals(225.0, saved.totals.kcal, 0.0001)
        assertEquals(1_000L, saved.epochMillis)
        assertTrue(saved.id > 0)
    }

    @Test
    fun ordersOldestFirstAndDeletes() = runTest {
        val repo = newRepo()
        repo.add(entry("roti", 1.0, 2_000))
        repo.add(entry("dal", 1.0, 1_000))
        val all = repo.entries.first()
        assertEquals(listOf("dal", "roti"), all.map { it.foodId })
        repo.delete(all.first().id)
        assertEquals(listOf("roti"), repo.entries.first().map { it.foodId })
    }
}
