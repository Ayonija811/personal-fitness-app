package com.ayonija.fitness.feature.nutrition.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.nutrition.domain.NutritionGoalsRepository
import com.ayonija.fitness.feature.nutrition.domain.NutritionTargets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SqlDelightNutritionGoalsRepository(database: FitMateDatabase) : NutritionGoalsRepository {
    private val queries = database.nutritionGoalQueries

    override val custom: Flow<NutritionTargets?> =
        queries.selectOverride().asFlow().mapToOneOrNull(Dispatchers.Default).map { row ->
            row?.let { NutritionTargets(it.kcal.toInt(), it.proteinG.toInt(), it.carbsG.toInt(), it.fatG.toInt()) }
        }

    override suspend fun save(targets: NutritionTargets) {
        withContext(Dispatchers.Default) {
            queries.upsertOverride(targets.kcal.toLong(), targets.proteinG.toLong(), targets.carbsG.toLong(), targets.fatG.toLong())
        }
    }

    override suspend fun clear() {
        withContext(Dispatchers.Default) { queries.clearOverride() }
    }
}
