package com.ayonija.fitness.feature.profile.domain

/** Rules for what a profile may contain. Returns human-readable messages; empty means valid. */
object ProfileValidator {
    const val MIN_AGE = 13
    const val MAX_AGE = 100
    const val MIN_HEIGHT_CM = 100
    const val MAX_HEIGHT_CM = 250
    const val MIN_WEIGHT_KG = 30.0
    const val MAX_WEIGHT_KG = 300.0

    fun validateBody(age: Int?, heightCm: Int?, weightKg: Double?, targetWeightKg: Double?): List<String> = buildList {
        if (age == null || age !in MIN_AGE..MAX_AGE) add("Age must be between $MIN_AGE and $MAX_AGE")
        if (heightCm == null || heightCm !in MIN_HEIGHT_CM..MAX_HEIGHT_CM) add("Height must be between $MIN_HEIGHT_CM and $MAX_HEIGHT_CM cm")
        if (weightKg == null || weightKg !in MIN_WEIGHT_KG..MAX_WEIGHT_KG) add("Weight must be between ${MIN_WEIGHT_KG.toInt()} and ${MAX_WEIGHT_KG.toInt()} kg")
        if (targetWeightKg == null || targetWeightKg !in MIN_WEIGHT_KG..MAX_WEIGHT_KG) add("Target weight must be between ${MIN_WEIGHT_KG.toInt()} and ${MAX_WEIGHT_KG.toInt()} kg")
    }

    /** Under 18, weight-loss goals are not offered. Teens are still growing. */
    fun validateGoalForAge(goal: Goal, age: Int?): List<String> =
        if (age != null && AgeGroup.of(age) == AgeGroup.TEEN && goal == Goal.FAT_LOSS) {
            listOf("Fat loss plans aren't offered under 18. Choose General fitness, Strength or Endurance instead")
        } else {
            emptyList()
        }

    fun validate(profile: UserProfile): List<String> = buildList {
        addAll(validateBody(profile.age, profile.heightCm, profile.weightKg, profile.targetWeightKg))
        addAll(validateGoalForAge(profile.goal, profile.age))
        if (profile.equipment.isEmpty()) add("Pick at least one equipment option")
        if (profile.workoutDays.isEmpty()) add("Pick at least one workout day")
        if (profile.workoutDays.any { it !in 0..6 }) add("Workout days are invalid")
    }
}
