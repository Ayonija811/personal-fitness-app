package com.ayonija.fitness.feature.recipes

import com.ayonija.fitness.feature.recipes.domain.RecipeFavoritesRepository
import com.ayonija.fitness.feature.recipes.domain.ToggleFavouriteUseCase
import com.ayonija.fitness.feature.recipes.domain.fitsCaloriesLeft
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

private class FakeFavourites : RecipeFavoritesRepository {
    val state = MutableStateFlow<Set<String>>(emptySet())
    override val ids: Flow<Set<String>> = state
    override suspend fun setFavourite(id: String, favourite: Boolean) { state.value = if (favourite) state.value + id else state.value - id }
}

class RecipeFavouritesTest {
    @Test
    fun recipeIdsAreUniqueAndStable() {
        val ids = sampleRecipes.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertEquals("moong_dal_chilla", sampleRecipes.first { it.name == "Moong Dal Chilla" }.id)
        assertTrue(ids.all { id -> id.all { it.isLowerCase() || it.isDigit() || it == '_' } })
    }

    @Test
    fun toggleAddsThenRemoves() = runTest {
        val repo = FakeFavourites()
        val toggle = ToggleFavouriteUseCase(repo)
        toggle("veggie_bowl", currentlyFavourite = false)
        assertEquals(setOf("veggie_bowl"), repo.ids.first())
        toggle("veggie_bowl", currentlyFavourite = true)
        assertTrue(repo.ids.first().isEmpty())
    }

    @Test
    fun fitCheckUsesCaloriesLeft() {
        assertEquals(true, fitsCaloriesLeft(300, 300)) // exactly equal still fits
        assertEquals(false, fitsCaloriesLeft(301, 300))
        assertEquals(false, fitsCaloriesLeft(100, 0))
        assertNull(fitsCaloriesLeft(300, null))
    }
}
