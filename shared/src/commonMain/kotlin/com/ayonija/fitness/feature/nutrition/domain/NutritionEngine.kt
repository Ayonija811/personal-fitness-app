package com.ayonija.fitness.feature.nutrition.domain

import com.ayonija.fitness.feature.profile.domain.AgeGroup
import com.ayonija.fitness.feature.profile.domain.Gender
import com.ayonija.fitness.feature.profile.domain.Goal
import com.ayonija.fitness.feature.profile.domain.UserProfile
import kotlin.math.roundToInt

data class NutritionTargets(val kcal: Int, val proteinG: Int, val carbsG: Int, val fatG: Int)

/** Recommended targets plus plain-language reasons, so the user can see why they were chosen. */
data class Recommendation(val targets: NutritionTargets, val notes: List<String>)

/**
 * Deterministic calorie and macro recommendation. No AI involved: same profile in, same numbers out.
 * These are general estimates, not medical advice.
 */
object NutritionEngine {
    const val MALE_KCAL_FLOOR = 1500
    const val FEMALE_KCAL_FLOOR = 1200
    private const val FAT_SHARE_OF_KCAL = 0.25

    /** Mifflin-St Jeor basal metabolic rate, kcal/day. */
    fun bmr(profile: UserProfile): Double {
        val base = 10 * profile.weightKg + 6.25 * profile.heightCm - 5 * profile.age
        return base + if (profile.gender == Gender.MALE) 5 else -161
    }

    /** Estimated total daily energy expenditure, kcal/day. */
    fun tdee(profile: UserProfile): Double = bmr(profile) * profile.activityLevel.factor

    /** Share of TDEE to add (+) or remove (-) for the goal. Under-18s never get a deficit. */
    internal fun calorieAdjustment(goal: Goal, ageGroup: AgeGroup): Double {
        val raw = when (goal) {
            Goal.FAT_LOSS -> if (ageGroup == AgeGroup.MATURE) -0.15 else -0.20
            Goal.MUSCLE_GAIN -> 0.10
            Goal.STRENGTH -> 0.05
            Goal.RECOMPOSITION, Goal.ENDURANCE, Goal.GENERAL_FITNESS -> 0.0
        }
        return if (ageGroup == AgeGroup.TEEN) raw.coerceAtLeast(0.0) else raw
    }

    /** Protein in grams per kg of current body weight. */
    internal fun proteinPerKg(goal: Goal, ageGroup: AgeGroup): Double {
        val base = when (goal) {
            Goal.FAT_LOSS, Goal.MUSCLE_GAIN, Goal.RECOMPOSITION -> 1.8
            Goal.STRENGTH -> 1.6
            Goal.ENDURANCE -> 1.4
            Goal.GENERAL_FITNESS -> 1.2
        }
        return when (ageGroup) {
            AgeGroup.TEEN -> base.coerceAtMost(1.6)
            AgeGroup.MATURE -> base.coerceAtLeast(1.2)
            AgeGroup.ADULT -> base
        }
    }

    fun recommend(profile: UserProfile): Recommendation {
        val notes = mutableListOf<String>()
        val ageGroup = profile.ageGroup
        val tdee = tdee(profile)
        notes += "Estimated daily burn is about ${tdee.roundToInt()} kcal (Mifflin-St Jeor with your activity level)."

        val adjustment = calorieAdjustment(profile.goal, ageGroup)
        when {
            profile.goal == Goal.FAT_LOSS && ageGroup == AgeGroup.TEEN -> notes += "Under 18: no calorie deficit is applied."
            adjustment < 0 -> notes += "${profile.goal.label}: about ${(-adjustment * 100).roundToInt()}% below your daily burn."
            adjustment > 0 -> notes += "${profile.goal.label}: about ${(adjustment * 100).roundToInt()}% above your daily burn."
            else -> notes += "${profile.goal.label}: eating around your daily burn."
        }

        var kcal = tdee * (1 + adjustment)
        val floor = if (profile.gender == Gender.MALE) MALE_KCAL_FLOOR else FEMALE_KCAL_FLOOR
        if (kcal < floor) {
            kcal = floor.toDouble()
            notes += "Raised to a safe minimum of $floor kcal."
        }
        val kcalRounded = (kcal / 10).roundToInt() * 10

        val proteinG = roundTo5(proteinPerKg(profile.goal, ageGroup) * profile.weightKg)
        val fatG = roundTo5(kcalRounded * FAT_SHARE_OF_KCAL / 9)
        val carbsKcal = kcalRounded - proteinG * 4 - fatG * 9
        val carbsG = roundTo5(carbsKcal / 4.0).coerceAtLeast(0)
        notes += "Protein ${proteinG} g, fat $fatG g and carbs $carbsG g make up the rest."
        notes += "These are general estimates, not medical advice."

        return Recommendation(NutritionTargets(kcalRounded, proteinG, carbsG, fatG), notes)
    }

    private fun roundTo5(value: Double): Int = (value / 5).roundToInt() * 5
}
