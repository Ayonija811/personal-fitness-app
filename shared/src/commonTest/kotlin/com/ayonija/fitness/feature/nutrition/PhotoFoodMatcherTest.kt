package com.ayonija.fitness.feature.nutrition

import com.ayonija.fitness.feature.nutrition.domain.PhotoFoodMatcher
import com.ayonija.fitness.feature.profile.domain.Allergen
import com.ayonija.fitness.feature.profile.domain.Diet
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PhotoFoodMatcherTest {
    @Test
    fun genericLabelsMatchNothing() {
        assertTrue(PhotoFoodMatcher.match(listOf("Food", "Dish", "Tableware", "Cuisine")).isEmpty())
    }

    @Test
    fun specificLabelFindsCatalogFood() {
        val ids = PhotoFoodMatcher.match(listOf("Food", "Banana")).map { it.id }
        assertTrue(ids.any { it.contains("banana") }, ids.toString())
    }

    @Test
    fun synonymsMapToIndianFoods() {
        val ids = PhotoFoodMatcher.match(listOf("Yogurt")).map { it.id }
        assertTrue("curd" in ids, ids.toString())
    }

    @Test
    fun respectsDietAndAllergies() {
        val veg = PhotoFoodMatcher.match(listOf("Chicken"), diet = Diet.VEGETARIAN)
        assertTrue(veg.isEmpty())
        val noDairy = PhotoFoodMatcher.match(listOf("Yogurt"), avoid = setOf(Allergen.DAIRY))
        assertTrue(noDairy.none { it.id == "curd" })
    }

    @Test
    fun limitsAndDeduplicates() {
        val found = PhotoFoodMatcher.match(listOf("Egg", "Egg", "Rice", "Milk", "Tea", "Banana"), limit = 3)
        assertEquals(3, found.size)
        assertEquals(found.map { it.id }.distinct(), found.map { it.id })
    }
}
