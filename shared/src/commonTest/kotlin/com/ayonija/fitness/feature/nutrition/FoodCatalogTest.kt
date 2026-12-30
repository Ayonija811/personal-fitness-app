package com.ayonija.fitness.feature.nutrition

import com.ayonija.fitness.feature.nutrition.domain.FoodCatalog
import com.ayonija.fitness.feature.nutrition.domain.MealType
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FoodCatalogTest {
    @Test
    fun idsAreUniqueAndValuesPositive() {
        assertEquals(FoodCatalog.all.size, FoodCatalog.all.map { it.id }.toSet().size)
        FoodCatalog.all.forEach {
            assertTrue(it.kcal > 0, "${it.id} kcal")
            assertTrue(it.proteinG >= 0 && it.carbsG >= 0 && it.fatG >= 0 && it.fibreG >= 0, "${it.id} macros")
        }
    }

    /** Catches typos: calories should roughly match 4P + 4C + 9F (alcohol/fibre rounding allows some slack). */
    @Test
    fun caloriesRoughlyMatchMacros() {
        FoodCatalog.all.forEach {
            val fromMacros = it.proteinG * 4 + it.carbsG * 4 + it.fatG * 9
            assertTrue(abs(fromMacros - it.kcal) <= it.kcal * 0.15, "${it.id}: macros say $fromMacros, kcal is ${it.kcal}")
        }
    }

    @Test
    fun searchIsCaseInsensitiveAndBlankReturnsAll() {
        assertEquals(FoodCatalog.all, FoodCatalog.search("  "))
        assertEquals(listOf("roti"), FoodCatalog.search("ROTI").map { it.id })
        assertTrue(FoodCatalog.search("dal").any { it.id == "dal" })
        assertTrue(FoodCatalog.search("zzzz").isEmpty())
    }

    @Test
    fun containsCoreIndianFoods() {
        listOf("roti", "rice", "dal", "rajma", "chole", "idli", "dosa", "sambar", "paneer_bhurji", "tofu", "boiled_egg", "poha", "upma")
            .forEach { assertTrue(FoodCatalog.byId(it) != null, "missing $it") }
    }

    @Test
    fun defaultMealFollowsTimeOfDay() {
        assertEquals(MealType.BREAKFAST, MealType.forHour(8))
        assertEquals(MealType.LUNCH, MealType.forHour(13))
        assertEquals(MealType.SNACKS, MealType.forHour(17))
        assertEquals(MealType.DINNER, MealType.forHour(21))
        assertEquals(MealType.DINNER, MealType.forHour(2))
    }
}

class FoodCatalogDataTest {
    @Test
    fun catalogHasGrownAndStillHasUniqueNames() {
        assertTrue(FoodCatalog.all.size >= 85)
        assertEquals(FoodCatalog.all.size, FoodCatalog.all.map { it.name.lowercase() }.toSet().size)
    }

    @Test
    fun servingLabelsAndEmojisAreFilledIn() {
        FoodCatalog.all.forEach {
            assertTrue(it.servingLabel.isNotBlank() && it.emoji.isNotBlank() && it.name.isNotBlank(), it.id)
            assertTrue(it.kcal < 800, "${it.id} looks too high for one serving")
        }
    }

    @Test
    fun everyDietHasEnoughChoicesForEveryMeal() {
        com.ayonija.fitness.feature.profile.domain.Diet.entries.forEach { diet ->
            assertTrue(FoodCatalog.forDiet(diet).size >= 50, "$diet has too few foods")
        }
    }

    @Test
    fun peanutAndNutProductsAreTagged() {
        listOf("peanuts_roasted", "peanut_butter", "poha").forEach {
            assertTrue(com.ayonija.fitness.feature.profile.domain.Allergen.PEANUT in FoodCatalog.byId(it)!!.allergens, it)
        }
        listOf("almonds", "walnuts", "cashews").forEach {
            assertTrue(com.ayonija.fitness.feature.profile.domain.Allergen.TREE_NUT in FoodCatalog.byId(it)!!.allergens, it)
        }
    }
}
