package com.ayonija.fitness.feature.nutrition.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.db.MealEntryRow
import com.ayonija.fitness.feature.nutrition.domain.MealEntry
import com.ayonija.fitness.feature.nutrition.domain.MealRepository
import com.ayonija.fitness.feature.nutrition.domain.MealType
import com.ayonija.fitness.feature.nutrition.domain.NutritionTotals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SqlDelightMealRepository(database: FitMateDatabase) : MealRepository {
    private val queries = database.mealEntryQueries

    override val entries: Flow<List<MealEntry>> =
        queries.selectAll().asFlow().mapToList(Dispatchers.Default).map { rows -> rows.map { it.toDomain() } }

    override suspend fun add(entry: MealEntry) {
        withContext(Dispatchers.Default) {
            queries.insertEntry(
                mealType = entry.mealType.name,
                foodId = entry.foodId,
                foodName = entry.foodName,
                emoji = entry.emoji,
                servings = entry.servings,
                kcal = entry.totals.kcal,
                proteinG = entry.totals.proteinG,
                carbsG = entry.totals.carbsG,
                fatG = entry.totals.fatG,
                fibreG = entry.totals.fibreG,
                epochMillis = entry.epochMillis,
            )
        }
    }

    override suspend fun delete(id: Long) {
        withContext(Dispatchers.Default) { queries.deleteEntry(id) }
    }
}

private fun MealEntryRow.toDomain() = MealEntry(
    id = id,
    mealType = MealType.valueOf(mealType),
    foodId = foodId,
    foodName = foodName,
    emoji = emoji,
    servings = servings,
    totals = NutritionTotals(kcal, proteinG, carbsG, fatG, fibreG),
    epochMillis = epochMillis,
)
