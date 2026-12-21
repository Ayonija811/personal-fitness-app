package com.ayonija.fitness.feature.profile.domain

enum class Gender(val label: String) { MALE("Male"), FEMALE("Female") }

enum class Goal(val label: String) {
    GENERAL_FITNESS("General fitness"),
    STRENGTH("Strength"),
    ENDURANCE("Endurance"),
    MUSCLE_GAIN("Muscle gain"),
    FAT_LOSS("Fat loss"),
    RECOMPOSITION("Body recomposition"),
}

/** [factor] is the standard TDEE multiplier applied to BMR. */
enum class ActivityLevel(val label: String, val factor: Double) {
    SEDENTARY("Mostly sitting (little exercise)", 1.2),
    LIGHT("Light (1-3 workouts a week)", 1.375),
    MODERATE("Moderate (3-5 workouts a week)", 1.55),
    ACTIVE("Active (6-7 workouts a week)", 1.725),
    VERY_ACTIVE("Very active (hard training / physical job)", 1.9),
}

enum class Experience(val label: String) { BEGINNER("Beginner"), INTERMEDIATE("Intermediate"), ADVANCED("Advanced") }

enum class Diet(val label: String) {
    VEGETARIAN("Vegetarian"),
    EGGETARIAN("Eggetarian"),
    VEGAN("Vegan"),
    NON_VEGETARIAN("Non-vegetarian"),
}

/** What a food or dish contains. Ordered from most to least restrictive. */
enum class FoodType { VEGAN, VEGETARIAN, EGG, NON_VEG }

/** True when someone following this diet can eat [type]. Dairy counts as vegetarian. */
fun Diet.allows(type: FoodType): Boolean = when (this) {
    Diet.VEGAN -> type == FoodType.VEGAN
    Diet.VEGETARIAN -> type == FoodType.VEGAN || type == FoodType.VEGETARIAN
    Diet.EGGETARIAN -> type != FoodType.NON_VEG
    Diet.NON_VEGETARIAN -> true
}

enum class Equipment(val label: String) {
    GYM("Gym"),
    DUMBBELLS("Dumbbells"),
    BANDS("Resistance bands"),
    BODYWEIGHT("Bodyweight only"),
}

/** Age bands drive how hard and how heavy plans and calorie targets may be. */
enum class AgeGroup {
    TEEN, // 13-17: moderate volume, form first, no max-effort lifting, no calorie deficit
    ADULT, // 18-49
    MATURE; // 50+: lower impact, longer warm-up and rest

    companion object {
        fun of(age: Int): AgeGroup = when {
            age < 18 -> TEEN
            age < 50 -> ADULT
            else -> MATURE
        }
    }
}

/** [workoutDays] uses 0 = Monday .. 6 = Sunday. */
data class UserProfile(
    val age: Int,
    val gender: Gender,
    val heightCm: Int,
    val weightKg: Double,
    val targetWeightKg: Double,
    val goal: Goal,
    val activityLevel: ActivityLevel,
    val experience: Experience,
    val diet: Diet,
    val allergies: String,
    val equipment: Set<Equipment>,
    val workoutDays: Set<Int>,
) {
    val ageGroup: AgeGroup get() = AgeGroup.of(age)
}
