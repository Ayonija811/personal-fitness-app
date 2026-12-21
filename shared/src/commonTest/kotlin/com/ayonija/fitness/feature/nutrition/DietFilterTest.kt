package com.ayonija.fitness.feature.nutrition

import com.ayonija.fitness.feature.nutrition.domain.FoodCatalog
import com.ayonija.fitness.feature.profile.domain.Diet
import com.ayonija.fitness.feature.profile.domain.FoodType
import com.ayonija.fitness.feature.profile.domain.allows
import com.ayonija.fitness.feature.recipes.recipesFor
import com.ayonija.fitness.feature.recipes.sampleRecipes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DietFilterTest {
    @Test
    fun dietRulesAreNestedFromStrictToOpen() {
        assertTrue(Diet.VEGAN.allows(FoodType.VEGAN))
        assertFalse(Diet.VEGAN.allows(FoodType.VEGETARIAN)) // dairy is not vegan
        assertTrue(Diet.VEGETARIAN.allows(FoodType.VEGETARIAN))
        assertFalse(Diet.VEGETARIAN.allows(FoodType.EGG))
        assertTrue(Diet.EGGETARIAN.allows(FoodType.EGG))
        assertFalse(Diet.EGGETARIAN.allows(FoodType.NON_VEG))
        FoodType.entries.forEach { assertTrue(Diet.NON_VEGETARIAN.allows(it)) }
    }

    @Test
    fun meatAndEggNeverShowForVegetarians() {
        val veg = FoodCatalog.forDiet(Diet.VEGETARIAN).map { it.id }
        listOf("chicken_curry", "fish_curry", "boiled_egg", "egg_bhurji").forEach { assertFalse(it in veg, it) }
        assertTrue("paneer_bhurji" in veg && "curd" in veg && "dal" in veg)
    }

    @Test
    fun eggetarianGetsEggsButNotMeat() {
        val ids = FoodCatalog.forDiet(Diet.EGGETARIAN).map { it.id }
        assertTrue("boiled_egg" in ids)
        assertFalse("chicken_curry" in ids)
    }

    @Test
    fun veganExcludesDairyEggAndMeat() {
        val vegan = FoodCatalog.forDiet(Diet.VEGAN).map { it.id }
        listOf("paneer_bhurji", "curd", "milk", "tea", "buttermilk", "khichdi", "boiled_egg", "chicken_curry").forEach { assertFalse(it in vegan, it) }
        assertTrue("roti" in vegan && "rice" in vegan && "tofu" in vegan)
    }

    @Test
    fun nonVegGetsEverything() {
        assertEquals(FoodCatalog.all, FoodCatalog.forDiet(Diet.NON_VEGETARIAN))
    }

    /** Guards against forgetting to tag a new animal-based food: such names must not be classed as vegan. */
    @Test
    fun animalProductNamesAreNeverTaggedVegan() {
        val animalWords = listOf("paneer", "curd", "milk", "buttermilk", "egg", "chicken", "fish", "mutton", "tea with milk", "ghee")
        FoodCatalog.all.filter { f -> animalWords.any { f.name.contains(it, ignoreCase = true) } }
            .forEach { assertTrue(it.type != FoodType.VEGAN, "${it.name} is tagged vegan") }
    }

    @Test
    fun searchRespectsDiet() {
        assertTrue(FoodCatalog.search("chicken", Diet.VEGETARIAN).isEmpty())
        assertEquals(1, FoodCatalog.search("chicken", Diet.NON_VEGETARIAN).size)
        assertTrue(FoodCatalog.search("", Diet.VEGAN).size < FoodCatalog.all.size)
    }

    @Test
    fun recipesFollowDietAndKeepTheirIndex() {
        val veg = recipesFor(Diet.VEGETARIAN)
        assertTrue(veg.isNotEmpty())
        assertTrue(veg.none { it.value.type == FoodType.EGG || it.value.type == FoodType.NON_VEG })
        veg.forEach { assertEquals(sampleRecipes[it.index], it.value) }
        assertEquals(sampleRecipes.size, recipesFor(Diet.NON_VEGETARIAN).size)
        assertTrue(recipesFor(Diet.NON_VEGETARIAN).any { it.value.type == FoodType.NON_VEG })
    }

    @Test
    fun everyMealHasAVegetarianRecipe() {
        listOf("Breakfast", "Lunch", "Dinner").forEach { meal ->
            assertTrue(recipesFor(Diet.VEGETARIAN).any { it.value.meal == meal }, meal)
        }
    }
}
