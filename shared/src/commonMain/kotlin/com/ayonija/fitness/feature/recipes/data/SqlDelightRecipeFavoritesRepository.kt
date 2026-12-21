package com.ayonija.fitness.feature.recipes.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.recipes.domain.RecipeFavoritesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SqlDelightRecipeFavoritesRepository(database: FitMateDatabase) : RecipeFavoritesRepository {
    private val queries = database.recipeFavoriteQueries

    override val ids: Flow<Set<String>> = queries.selectAll().asFlow().mapToList(Dispatchers.Default).map { it.toSet() }

    override suspend fun setFavourite(id: String, favourite: Boolean) {
        withContext(Dispatchers.Default) {
            if (favourite) queries.insertFavorite(id) else queries.deleteFavorite(id)
        }
    }
}
