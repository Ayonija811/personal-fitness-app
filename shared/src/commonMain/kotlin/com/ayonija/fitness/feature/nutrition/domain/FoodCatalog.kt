package com.ayonija.fitness.feature.nutrition.domain

import com.ayonija.fitness.feature.profile.domain.Allergen
import com.ayonija.fitness.feature.profile.domain.Diet
import com.ayonija.fitness.feature.profile.domain.FoodType
import com.ayonija.fitness.feature.profile.domain.allows

/**
 * Curated Indian-first food list. Values are per serving and approximate (typical home-cooked portions),
 * so the UI always labels them as estimates. To be reviewed against a trusted source later.
 */
object FoodCatalog {
    /** Everything not listed here is plain plant food (VEGAN). Dairy and ghee dishes count as vegetarian. */
    private val nonVegan: Map<String, FoodType> = mapOf(
        "khichdi" to FoodType.VEGETARIAN,
        "paneer_bhurji" to FoodType.VEGETARIAN,
        "paneer_paratha" to FoodType.VEGETARIAN,
        "palak_paneer" to FoodType.VEGETARIAN,
        "curd" to FoodType.VEGETARIAN,
        "buttermilk" to FoodType.VEGETARIAN,
        "milk" to FoodType.VEGETARIAN,
        "tea" to FoodType.VEGETARIAN,
        "boiled_egg" to FoodType.EGG,
        "egg_bhurji" to FoodType.EGG,
        "chicken_curry" to FoodType.NON_VEG,
        "fish_curry" to FoodType.NON_VEG,
    )

    /** Typical home-style ingredients. Foods not listed contain none of the tracked allergens. */
    private val allergenMap: Map<String, Set<Allergen>> = mapOf(
        "roti" to setOf(Allergen.GLUTEN),
        "khichdi" to setOf(Allergen.DAIRY),
        "paneer_bhurji" to setOf(Allergen.DAIRY),
        "paneer_paratha" to setOf(Allergen.DAIRY, Allergen.GLUTEN),
        "palak_paneer" to setOf(Allergen.DAIRY),
        "poha" to setOf(Allergen.PEANUT),
        "upma" to setOf(Allergen.TREE_NUT),
        "boiled_egg" to setOf(Allergen.EGG),
        "egg_bhurji" to setOf(Allergen.EGG),
        "fish_curry" to setOf(Allergen.FISH),
        "tofu" to setOf(Allergen.SOY),
        "curd" to setOf(Allergen.DAIRY),
        "buttermilk" to setOf(Allergen.DAIRY),
        "milk" to setOf(Allergen.DAIRY),
        "tea" to setOf(Allergen.DAIRY),
        "almonds" to setOf(Allergen.TREE_NUT),
    )

    private fun allergensOf(id: String): Set<Allergen> = allergenMap[id] ?: emptySet()

    private fun typeOf(id: String): FoodType = nonVegan[id] ?: FoodType.VEGAN

    private fun f(id: String, name: String, emoji: String, serving: String, kcal: Double, p: Double, c: Double, fat: Double, fibre: Double) =
        FoodItem(id, name, emoji, serving, kcal, p, c, fat, fibre, typeOf(id), allergensOf(id))

    val all: List<FoodItem> = listOf(
        f("roti", "Roti (wheat)", "🫓", "1 medium", 110.0, 3.5, 20.0, 2.0, 2.5),
        f("rice", "Rice (cooked)", "🍚", "1 cup", 205.0, 4.3, 45.0, 0.4, 0.6),
        f("dal", "Dal (cooked)", "🍲", "1 bowl", 150.0, 9.0, 20.0, 4.0, 5.0),
        f("rajma", "Rajma", "🫘", "1 bowl", 210.0, 10.0, 30.0, 5.0, 8.0),
        f("chole", "Chole", "🫘", "1 bowl", 230.0, 10.0, 32.0, 7.0, 9.0),
        f("khichdi", "Khichdi", "🥣", "1 bowl", 220.0, 8.0, 38.0, 4.0, 4.0),
        f("paneer_bhurji", "Paneer Bhurji", "🧀", "1 serving", 230.0, 14.0, 5.0, 17.0, 1.0),
        f("paneer_paratha", "Paneer Paratha", "🫓", "1 piece", 300.0, 9.0, 36.0, 13.0, 3.0),
        f("palak_paneer", "Palak Paneer", "🥬", "1 bowl", 250.0, 12.0, 9.0, 19.0, 3.0),
        f("idli", "Idli", "🍘", "2 pieces", 120.0, 4.0, 24.0, 0.5, 1.0),
        f("dosa", "Dosa (plain)", "🥞", "1 piece", 170.0, 4.0, 28.0, 4.5, 1.0),
        f("masala_dosa", "Masala Dosa", "🥞", "1 piece", 250.0, 5.0, 38.0, 9.0, 2.0),
        f("sambar", "Sambar", "🍲", "1 bowl", 110.0, 5.0, 16.0, 3.0, 4.0),
        f("poha", "Poha", "🥣", "1 plate", 250.0, 5.0, 45.0, 6.0, 3.0),
        f("upma", "Upma", "🥣", "1 plate", 230.0, 6.0, 35.0, 7.0, 3.0),
        f("moong_chilla", "Moong Dal Chilla", "🥞", "1 piece", 120.0, 7.0, 15.0, 3.5, 3.0),
        f("boiled_egg", "Boiled Egg", "🥚", "1 egg", 78.0, 6.3, 0.6, 5.3, 0.0),
        f("egg_bhurji", "Egg Bhurji", "🍳", "2 eggs", 220.0, 13.0, 3.0, 17.0, 0.5),
        f("chicken_curry", "Chicken Curry", "🍗", "1 bowl", 240.0, 24.0, 6.0, 13.0, 1.0),
        f("fish_curry", "Fish Curry", "🐟", "1 bowl", 200.0, 22.0, 5.0, 10.0, 1.0),
        f("tofu", "Tofu", "🧈", "100 g", 76.0, 8.0, 2.0, 4.8, 0.3),
        f("aloo_sabzi", "Aloo Sabzi", "🥔", "1 bowl", 150.0, 3.0, 24.0, 5.0, 3.0),
        f("mixed_veg", "Mixed Veg Sabzi", "🥦", "1 bowl", 110.0, 3.0, 12.0, 6.0, 4.0),
        f("curd", "Curd (dahi)", "🥛", "1 small bowl", 60.0, 3.5, 4.5, 3.0, 0.0),
        f("buttermilk", "Buttermilk (chaas)", "🥛", "1 glass", 40.0, 2.0, 5.0, 1.0, 0.0),
        f("milk", "Milk (toned)", "🥛", "1 glass", 120.0, 6.5, 9.5, 6.0, 0.0),
        f("tea", "Tea with milk & sugar", "🍵", "1 cup", 60.0, 2.0, 9.0, 2.0, 0.0),
        f("salad", "Green Salad", "🥗", "1 bowl", 40.0, 2.0, 6.0, 1.0, 2.0),
        f("sprouts", "Sprouts", "🌱", "1 bowl", 100.0, 7.0, 17.0, 1.0, 5.0),
        f("roasted_chana", "Roasted Chana", "🥜", "30 g", 110.0, 6.0, 18.0, 2.0, 5.0),
        f("almonds", "Almonds", "🌰", "10 pieces", 70.0, 2.5, 2.6, 6.0, 1.5),
        f("banana", "Banana", "🍌", "1 medium", 105.0, 1.3, 27.0, 0.4, 3.0),
        f("apple", "Apple", "🍎", "1 medium", 95.0, 0.5, 25.0, 0.3, 4.4),
    )

    /** Foods a person on [diet] can eat. */
    fun forDiet(diet: Diet, avoid: Set<Allergen> = emptySet()): List<FoodItem> =
        all.filter { diet.allows(it.type) && it.allergens.none { a -> a in avoid } }

    fun byId(id: String): FoodItem? = all.firstOrNull { it.id == id }

    /** Case-insensitive match on the name; blank query returns everything. */
    fun search(query: String, diet: Diet = Diet.NON_VEGETARIAN, avoid: Set<Allergen> = emptySet()): List<FoodItem> {
        val q = query.trim()
        val pool = forDiet(diet, avoid)
        return if (q.isEmpty()) pool else pool.filter { it.name.contains(q, ignoreCase = true) }
    }
}
