package com.ayonija.fitness.feature.profile.domain

/** Common allergens. [keywords] are matched against whole words typed by the user (English and Hindi names). */
enum class Allergen(val label: String, val keywords: List<String>) {
    PEANUT("Peanuts", listOf("peanut", "groundnut", "moongphali", "mungfali")),
    TREE_NUT("Tree nuts", listOf("almond", "badam", "cashew", "kaju", "walnut", "akhrot", "pistachio", "pista", "hazelnut", "nut", "nuts")),
    DAIRY("Dairy (milk)", listOf("milk", "dairy", "lactose", "doodh", "dahi", "curd", "paneer", "ghee", "butter", "cheese")),
    EGG("Eggs", listOf("egg", "anda")),
    FISH("Fish", listOf("fish", "machli", "machhli", "seafood")),
    SHELLFISH("Shellfish", listOf("prawn", "shrimp", "crab", "lobster", "shellfish")),
    GLUTEN("Gluten / wheat", listOf("gluten", "wheat", "gehu", "gehun", "atta", "maida")),
    SOY("Soy", listOf("soy", "soya", "tofu")),
    SESAME("Sesame", listOf("sesame", "til")),
}

data class ParsedAllergies(val recognised: Set<Allergen>, val unrecognised: List<String>)

object AllergyParser {
    private val NOTHING = setOf("no", "none", "nil", "nothing", "na", "n/a", "no allergies", "-")

    /**
     * Reads the free text from the profile ("peanuts, lactose and egg"). Words are matched whole
     * (plural "s" allowed) so "peanuts" is not mistaken for "nuts". Anything not understood is
     * returned in [ParsedAllergies.unrecognised] so the app can say it is not being filtered.
     */
    fun parse(text: String): ParsedAllergies {
        val found = linkedSetOf<Allergen>()
        val unknown = mutableListOf<String>()
        text.lowercase().replace("n/a", "na").split(',', ';', '\n', '&', '/').map { it.trim() }.filter { it.isNotEmpty() }.forEach { part ->
            if (part in NOTHING) return@forEach
            val leftovers = mutableListOf<String>()
            part.split(' ', '-').map { it.trim() }.filter { it.isNotEmpty() && it !in FILLER }.forEach { word ->
                val matches = Allergen.entries.filter { a -> a.keywords.any { k -> word == k || word == k + "s" || word == k + "es" } }
                if (matches.isEmpty()) leftovers += word else found += matches
            }
            if (leftovers.isNotEmpty()) unknown += leftovers.joinToString(" ")
        }
        return ParsedAllergies(found, unknown)
    }

    private val FILLER = setOf("and", "or", "allergy", "allergies", "allergic", "to", "tree", "free", "intolerance", "intolerant", "i", "am", "have", "a", "the", "of", "with", "no")
}
