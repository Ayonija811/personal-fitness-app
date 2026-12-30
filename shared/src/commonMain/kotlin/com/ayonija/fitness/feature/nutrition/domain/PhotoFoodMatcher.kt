package com.ayonija.fitness.feature.nutrition.domain

import com.ayonija.fitness.feature.profile.domain.Allergen
import com.ayonija.fitness.feature.profile.domain.Diet

/**
 * Maps generic image labels (from on-device recognition) to foods in [FoodCatalog].
 * Recognition only suggests *which* foods; every number still comes from the catalog.
 */
object PhotoFoodMatcher {
    private val generic = setOf(
        "food", "dish", "cuisine", "ingredient", "meal", "recipe", "tableware", "plate", "bowl", "cup",
        "table", "produce", "staple", "food group", "snack", "fast food", "comfort food", "baked goods",
        "finger food", "natural foods", "superfood", "vegetable", "leaf vegetable", "dessert", "drink",
        "cooking", "kitchen", "bread", "flatbread", "curry", "lunch", "dinner", "breakfast", "brunch",
    )

    /** Extra words that should find a catalog food although they are not in its name. */
    private val synonyms: Map<String, List<String>> = mapOf(
        "flatbread" to listOf("roti", "chapati"),
        "chapati" to listOf("roti"),
        "naan" to listOf("naan"),
        "yogurt" to listOf("curd"),
        "yoghurt" to listOf("curd"),
        "omelette" to listOf("omelette"),
        "fried rice" to listOf("rice"),
        "steamed rice" to listOf("rice"),
        "white rice" to listOf("rice"),
        "chickpea" to listOf("chole"),
        "lentil" to listOf("dal"),
        "paneer" to listOf("paneer"),
        "cottage cheese" to listOf("paneer"),
        "boiled egg" to listOf("boiled egg"),
        "egg" to listOf("egg"),
        "samosa" to listOf("samosa"),
        "banana" to listOf("banana"),
        "apple" to listOf("apple"),
        "orange" to listOf("orange"),
        "mango" to listOf("mango"),
        "salad" to listOf("salad"),
        "pizza" to listOf("pizza"),
        "tea" to listOf("tea"),
        "milk" to listOf("milk"),
        "biryani" to listOf("biryani"),
        "idli" to listOf("idli"),
        "dosa" to listOf("dosa"),
        "poha" to listOf("poha"),
        "oatmeal" to listOf("oats"),
        "porridge" to listOf("oats"),
    )

    fun match(
        labels: List<String>,
        diet: Diet = Diet.NON_VEGETARIAN,
        avoid: Set<Allergen> = emptySet(),
        limit: Int = 4,
    ): List<FoodItem> {
        val pool = FoodCatalog.forDiet(diet, avoid)
        val terms = labels.map { it.trim().lowercase() }
            .filter { it.isNotEmpty() && it !in generic }
            .flatMap { listOf(it) + (synonyms[it] ?: emptyList()) }
            .distinct()
        val found = LinkedHashMap<String, FoodItem>()
        for (term in terms) {
            for (food in pool) {
                if (food.id !in found && wordMatch(food.name.lowercase(), term)) found[food.id] = food
                if (found.size >= limit) return found.values.toList()
            }
        }
        return found.values.toList()
    }

    private fun wordMatch(name: String, term: String): Boolean {
        val words = name.split(' ', '-', '(', ')', '/').filter { it.isNotEmpty() }
        val termWords = term.split(' ').filter { it.isNotEmpty() }
        return termWords.all { t -> words.any { it == t || it == t + "s" || it == t + "es" } }
    }
}
