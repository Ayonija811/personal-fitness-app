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
        "dhokla" to FoodType.VEGETARIAN,
        "pav_bhaji" to FoodType.VEGETARIAN,
        "pizza_slice" to FoodType.VEGETARIAN,
        "veg_biryani" to FoodType.VEGETARIAN,
        "dal_makhani" to FoodType.VEGETARIAN,
        "kadhi" to FoodType.VEGETARIAN,
        "matar_paneer" to FoodType.VEGETARIAN,
        "paneer_butter_masala" to FoodType.VEGETARIAN,
        "paneer_raw" to FoodType.VEGETARIAN,
        "sweet_lassi" to FoodType.VEGETARIAN,
        "milk_coffee" to FoodType.VEGETARIAN,
        "ghee" to FoodType.VEGETARIAN,
        "gulab_jamun" to FoodType.VEGETARIAN,
        "kheer" to FoodType.VEGETARIAN,
        "rasgulla" to FoodType.VEGETARIAN,
        "ice_cream" to FoodType.VEGETARIAN,
        "omelette" to FoodType.EGG,
        "egg_curry" to FoodType.EGG,
        "chicken_tikka" to FoodType.NON_VEG,
        "tandoori_chicken" to FoodType.NON_VEG,
        "butter_chicken" to FoodType.NON_VEG,
        "chicken_biryani" to FoodType.NON_VEG,
        "grilled_chicken" to FoodType.NON_VEG,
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
        "aloo_paratha" to setOf(Allergen.GLUTEN),
        "plain_paratha" to setOf(Allergen.GLUTEN),
        "bread_slices" to setOf(Allergen.GLUTEN),
        "oats" to setOf(Allergen.GLUTEN),
        "sabudana_khichdi" to setOf(Allergen.PEANUT),
        "dhokla" to setOf(Allergen.DAIRY),
        "samosa" to setOf(Allergen.GLUTEN),
        "vada_pav" to setOf(Allergen.GLUTEN),
        "pav_bhaji" to setOf(Allergen.DAIRY, Allergen.GLUTEN),
        "instant_noodles" to setOf(Allergen.GLUTEN),
        "pizza_slice" to setOf(Allergen.DAIRY, Allergen.GLUTEN),
        "veg_biryani" to setOf(Allergen.DAIRY),
        "dal_makhani" to setOf(Allergen.DAIRY),
        "kadhi" to setOf(Allergen.DAIRY),
        "matar_paneer" to setOf(Allergen.DAIRY),
        "paneer_butter_masala" to setOf(Allergen.DAIRY),
        "paneer_raw" to setOf(Allergen.DAIRY),
        "soya_chunks" to setOf(Allergen.SOY),
        "butter_chicken" to setOf(Allergen.DAIRY),
        "chicken_tikka" to setOf(Allergen.DAIRY),
        "tandoori_chicken" to setOf(Allergen.DAIRY),
        "chicken_biryani" to setOf(Allergen.DAIRY),
        "egg_curry" to setOf(Allergen.EGG),
        "omelette" to setOf(Allergen.EGG),
        "sweet_lassi" to setOf(Allergen.DAIRY),
        "milk_coffee" to setOf(Allergen.DAIRY),
        "peanuts_roasted" to setOf(Allergen.PEANUT),
        "walnuts" to setOf(Allergen.TREE_NUT),
        "cashews" to setOf(Allergen.TREE_NUT),
        "peanut_butter" to setOf(Allergen.PEANUT),
        "ghee" to setOf(Allergen.DAIRY),
        "gulab_jamun" to setOf(Allergen.DAIRY, Allergen.GLUTEN),
        "kheer" to setOf(Allergen.DAIRY),
        "rasgulla" to setOf(Allergen.DAIRY),
        "ice_cream" to setOf(Allergen.DAIRY),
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
        // Breakfast and snacks
        f("aloo_paratha", "Aloo Paratha", "🫓", "1 piece", 290.0, 6.0, 42.0, 11.0, 3.0),
        f("plain_paratha", "Plain Paratha", "🫓", "1 piece", 260.0, 6.0, 36.0, 10.0, 3.0),
        f("besan_chilla", "Besan Chilla", "🥞", "1 piece", 130.0, 6.0, 14.0, 5.5, 3.0),
        f("bread_slices", "Whole Wheat Bread", "🍞", "2 slices", 160.0, 7.0, 28.0, 2.0, 4.0),
        f("oats", "Oats Porridge (with water)", "🥣", "1 bowl", 150.0, 5.0, 27.0, 3.0, 4.0),
        f("sabudana_khichdi", "Sabudana Khichdi", "🥣", "1 plate", 350.0, 3.0, 60.0, 12.0, 1.5),
        f("dhokla", "Dhokla", "🟨", "3 pieces", 160.0, 6.0, 25.0, 4.0, 2.0),
        f("uttapam", "Uttapam", "🥞", "1 piece", 190.0, 5.0, 30.0, 5.0, 2.0),
        f("medu_vada", "Medu Vada", "🍩", "2 pieces", 280.0, 8.0, 28.0, 15.0, 3.0),
        f("samosa", "Samosa", "🥟", "1 piece", 260.0, 4.0, 28.0, 15.0, 2.5),
        f("pakora", "Mixed Veg Pakora", "🍤", "5 pieces", 250.0, 6.0, 24.0, 14.0, 3.0),
        f("vada_pav", "Vada Pav", "🍔", "1 piece", 290.0, 6.0, 40.0, 12.0, 3.0),
        f("pav_bhaji", "Pav Bhaji", "🍛", "1 plate", 400.0, 9.0, 55.0, 16.0, 6.0),
        f("instant_noodles", "Instant Noodles", "🍜", "1 pack", 350.0, 8.0, 48.0, 14.0, 2.0),
        f("pizza_slice", "Cheese Pizza", "🍕", "1 slice", 270.0, 11.0, 33.0, 10.0, 2.0),
        // Rice, dal and sabzi
        f("jeera_rice", "Jeera Rice", "🍚", "1 cup", 220.0, 4.0, 40.0, 5.0, 1.0),
        f("veg_pulao", "Veg Pulao", "🍚", "1 cup", 240.0, 5.0, 40.0, 7.0, 3.0),
        f("veg_biryani", "Veg Biryani", "🍛", "1 plate", 380.0, 8.0, 58.0, 12.0, 4.0),
        f("dal_makhani", "Dal Makhani", "🍲", "1 bowl", 280.0, 10.0, 25.0, 16.0, 6.0),
        f("kadhi", "Kadhi", "🍲", "1 bowl", 160.0, 5.0, 14.0, 9.0, 1.0),
        f("bhindi_sabzi", "Bhindi Sabzi", "🥬", "1 bowl", 110.0, 2.5, 10.0, 7.0, 4.0),
        f("baingan_bharta", "Baingan Bharta", "🍆", "1 bowl", 120.0, 2.5, 11.0, 8.0, 4.0),
        f("gobi_sabzi", "Gobi Sabzi", "🥦", "1 bowl", 100.0, 3.0, 10.0, 5.5, 3.5),
        f("matar_paneer", "Matar Paneer", "🧀", "1 bowl", 260.0, 12.0, 14.0, 18.0, 4.0),
        f("paneer_butter_masala", "Paneer Butter Masala", "🧀", "1 bowl", 340.0, 13.0, 13.0, 26.0, 2.0),
        f("paneer_raw", "Paneer", "🧀", "100 g", 265.0, 18.0, 1.2, 20.0, 0.0),
        f("soya_chunks", "Soya Chunks (cooked)", "🫘", "1 bowl", 120.0, 15.0, 11.0, 1.5, 4.0),
        // Non-veg
        f("chicken_tikka", "Chicken Tikka", "🍢", "4 pieces", 220.0, 30.0, 4.0, 9.0, 0.5),
        f("tandoori_chicken", "Tandoori Chicken", "🍗", "1 leg piece", 260.0, 28.0, 3.0, 15.0, 0.5),
        f("butter_chicken", "Butter Chicken", "🍗", "1 bowl", 400.0, 28.0, 12.0, 26.0, 2.0),
        f("chicken_biryani", "Chicken Biryani", "🍛", "1 plate", 450.0, 22.0, 55.0, 15.0, 3.0),
        f("grilled_chicken", "Grilled Chicken Breast", "🍗", "100 g", 165.0, 31.0, 0.0, 3.6, 0.0),
        f("egg_curry", "Egg Curry", "🍳", "1 bowl (2 eggs)", 250.0, 14.0, 9.0, 17.0, 2.0),
        f("omelette", "Omelette", "🍳", "2 eggs", 190.0, 13.0, 1.0, 15.0, 0.0),
        // Drinks
        f("sweet_lassi", "Sweet Lassi", "🥛", "1 glass", 200.0, 6.0, 32.0, 5.0, 0.0),
        f("coconut_water", "Coconut Water", "🥥", "1 glass", 45.0, 0.5, 9.0, 0.3, 0.0),
        f("milk_coffee", "Coffee with Milk", "☕", "1 cup", 80.0, 3.0, 8.0, 4.0, 0.0),
        // Fruits, nuts and extras
        f("orange", "Orange", "🍊", "1 medium", 62.0, 1.2, 15.0, 0.2, 3.0),
        f("mango", "Mango", "🥭", "1 cup sliced", 100.0, 1.4, 25.0, 0.6, 2.6),
        f("papaya", "Papaya", "🍈", "1 bowl", 60.0, 0.7, 15.0, 0.4, 2.5),
        f("watermelon", "Watermelon", "🍉", "1 bowl", 45.0, 0.9, 11.0, 0.2, 0.6),
        f("guava", "Guava", "🍏", "1 medium", 68.0, 2.6, 14.0, 1.0, 5.4),
        f("dates", "Dates", "🌴", "2 pieces", 55.0, 0.5, 14.0, 0.1, 1.6),
        f("peanuts_roasted", "Roasted Peanuts", "🥜", "30 g", 170.0, 8.0, 5.0, 14.0, 2.5),
        f("makhana", "Roasted Makhana", "🍿", "30 g", 105.0, 3.0, 22.0, 0.5, 0.4),
        f("walnuts", "Walnuts", "🌰", "5 halves", 100.0, 2.3, 2.0, 10.0, 1.0),
        f("cashews", "Cashews", "🌰", "10 pieces", 85.0, 2.7, 4.5, 6.8, 0.5),
        f("peanut_butter", "Peanut Butter", "🥜", "1 tbsp", 95.0, 4.0, 3.0, 8.0, 1.0),
        f("ghee", "Ghee", "🧈", "1 tsp", 45.0, 0.0, 0.0, 5.0, 0.0),
        // Sweets (occasional)
        f("gulab_jamun", "Gulab Jamun", "🍡", "1 piece", 150.0, 2.0, 22.0, 6.0, 0.2),
        f("kheer", "Kheer", "🍮", "1 bowl", 220.0, 6.0, 32.0, 7.0, 0.3),
        f("rasgulla", "Rasgulla", "⚪", "1 piece", 120.0, 3.0, 25.0, 1.0, 0.0),
        f("ice_cream", "Ice Cream", "🍨", "1 scoop", 140.0, 2.5, 16.0, 7.0, 0.3),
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
