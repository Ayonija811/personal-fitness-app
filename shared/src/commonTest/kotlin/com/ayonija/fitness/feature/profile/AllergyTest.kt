package com.ayonija.fitness.feature.profile

import com.ayonija.fitness.feature.nutrition.domain.FoodCatalog
import com.ayonija.fitness.feature.profile.domain.Allergen
import com.ayonija.fitness.feature.profile.domain.AllergyParser
import com.ayonija.fitness.feature.profile.domain.Diet
import com.ayonija.fitness.feature.recipes.recipesFor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AllergyTest {
    private fun parse(text: String) = AllergyParser.parse(text)

    @Test
    fun understandsCommonWordsAndPlurals() {
        assertEquals(setOf(Allergen.PEANUT, Allergen.DAIRY, Allergen.EGG), parse("peanuts, lactose and eggs").recognised)
    }

    @Test
    fun peanutsAreNotTreatedAsTreeNuts() {
        assertEquals(setOf(Allergen.PEANUT), parse("peanuts").recognised)
        assertEquals(setOf(Allergen.TREE_NUT), parse("nuts").recognised)
        assertEquals(setOf(Allergen.TREE_NUT), parse("cashew").recognised)
    }

    @Test
    fun understandsHindiNamesAndPhrases() {
        assertEquals(setOf(Allergen.DAIRY), parse("doodh").recognised)
        assertEquals(setOf(Allergen.GLUTEN), parse("allergic to gehu").recognised)
        assertEquals(setOf(Allergen.FISH, Allergen.SHELLFISH), parse("machli; prawns").recognised)
    }

    @Test
    fun nothingAndBlankMeanNoFiltering() {
        listOf("", "  ", "none", "No", "nil", "N/A", "-").forEach {
            val p = parse(it)
            assertTrue(p.recognised.isEmpty() && p.unrecognised.isEmpty(), "'$it'")
        }
    }

    @Test
    fun unknownItemsAreReportedNotSilentlyIgnored() {
        val p = parse("peanuts, kiwi, mushroom")
        assertEquals(setOf(Allergen.PEANUT), p.recognised)
        assertEquals(listOf("kiwi", "mushroom"), p.unrecognised)
    }

    @Test
    fun mixedEntryKeepsTheKnownPartAndFlagsTheUnknownWord() {
        val p = parse("milk and kiwi")
        assertEquals(setOf(Allergen.DAIRY), p.recognised)
        assertEquals(listOf("kiwi"), p.unrecognised)
    }

    @Test
    fun treeNutsPhraseIsUnderstood() {
        val p = parse("tree nuts")
        assertEquals(setOf(Allergen.TREE_NUT), p.recognised)
        assertTrue(p.unrecognised.isEmpty())
    }

    @Test
    fun foodsWithTheAllergenAreHidden() {
        val noDairy = FoodCatalog.search("", Diet.NON_VEGETARIAN, setOf(Allergen.DAIRY)).map { it.id }
        listOf("paneer_bhurji", "curd", "milk", "tea", "buttermilk", "khichdi", "palak_paneer", "paneer_paratha").forEach { assertFalse(it in noDairy, it) }
        assertTrue("dal" in noDairy && "rice" in noDairy)
    }

    @Test
    fun peanutAllergyHidesPoha() {
        assertFalse("poha" in FoodCatalog.search("", Diet.NON_VEGETARIAN, setOf(Allergen.PEANUT)).map { it.id })
        assertTrue("poha" in FoodCatalog.search("", Diet.NON_VEGETARIAN).map { it.id })
    }

    @Test
    fun allergyAndDietFiltersCombine() {
        val ids = FoodCatalog.search("", Diet.VEGETARIAN, setOf(Allergen.GLUTEN)).map { it.id }
        assertFalse("roti" in ids)
        assertFalse("chicken_curry" in ids)
        assertTrue("rice" in ids)
    }

    @Test
    fun recipesAreFilteredToo() {
        val noFish = recipesFor(Diet.NON_VEGETARIAN, setOf(Allergen.FISH)).map { it.value.name }
        assertFalse("Fish & Veggies" in noFish)
        assertTrue("Grilled Chicken Salad" in noFish)
        val noDairy = recipesFor(Diet.NON_VEGETARIAN, setOf(Allergen.DAIRY)).map { it.value.name }
        assertFalse("Paneer Tikka Bowl" in noDairy)
        assertFalse("Protein Salad" in noDairy)
    }

    @Test
    fun everyAllergenKeywordIsLowerCaseAndNotShared() {
        val all = Allergen.entries.flatMap { it.keywords }
        assertEquals(all.size, all.toSet().size)
        assertTrue(all.all { it == it.lowercase() })
    }
}
