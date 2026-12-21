package com.ayonija.fitness.feature.nutrition

import com.ayonija.fitness.feature.nutrition.domain.NutritionEngine
import com.ayonija.fitness.feature.profile.domain.ActivityLevel
import com.ayonija.fitness.feature.profile.domain.Gender
import com.ayonija.fitness.feature.profile.domain.Goal
import com.ayonija.fitness.feature.profile.sampleProfile
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NutritionEngineTest {
    private val female = sampleProfile() // 28y, 165 cm, 58.5 kg, moderate activity
    private val male = female.copy(gender = Gender.MALE, age = 30, heightCm = 180, weightKg = 80.0)

    @Test
    fun bmrMatchesMifflinStJeor() {
        assertEquals(1780.0, NutritionEngine.bmr(male), 0.001)
        assertEquals(1315.25, NutritionEngine.bmr(female), 0.001)
    }

    @Test
    fun tdeeAppliesActivityFactor() {
        assertEquals(1315.25 * 1.55, NutritionEngine.tdee(female), 0.001)
        assertEquals(1780.0 * 1.2, NutritionEngine.tdee(male.copy(activityLevel = ActivityLevel.SEDENTARY)), 0.001)
    }

    @Test
    fun generalFitnessEatsAroundTdee() {
        val t = NutritionEngine.recommend(female).targets
        assertEquals(2040, t.kcal)
        assertEquals(70, t.proteinG)
        assertEquals(55, t.fatG)
        assertEquals(315, t.carbsG)
    }

    @Test
    fun fatLossIsAboutTwentyPercentBelowForAdults() {
        val t = NutritionEngine.recommend(female.copy(goal = Goal.FAT_LOSS)).targets
        assertEquals(1630, t.kcal)
    }

    @Test
    fun muscleGainIsAboutTenPercentAbove() {
        val t = NutritionEngine.recommend(female.copy(goal = Goal.MUSCLE_GAIN)).targets
        assertEquals(2240, t.kcal)
    }

    @Test
    fun matureAdultsGetASmallerDeficit() {
        val mature = female.copy(age = 55, goal = Goal.FAT_LOSS)
        val expected = (NutritionEngine.tdee(mature) * 0.85 / 10).roundToInt() * 10
        assertEquals(expected, NutritionEngine.recommend(mature).targets.kcal)
    }

    @Test
    fun teensNeverGetACalorieDeficit() {
        // The validator already blocks this goal for teens; the engine must also be safe on its own.
        val teen = female.copy(age = 15, goal = Goal.FAT_LOSS)
        val expected = (NutritionEngine.tdee(teen) / 10).roundToInt() * 10
        val rec = NutritionEngine.recommend(teen)
        assertEquals(expected, rec.targets.kcal)
        assertTrue(rec.notes.any { it.contains("Under 18") })
    }

    @Test
    fun neverBelowTheSafeMinimum() {
        val small = female.copy(age = 70, heightCm = 140, weightKg = 40.0, activityLevel = ActivityLevel.SEDENTARY, goal = Goal.FAT_LOSS)
        val rec = NutritionEngine.recommend(small)
        assertEquals(NutritionEngine.FEMALE_KCAL_FLOOR, rec.targets.kcal)
        assertTrue(rec.notes.any { it.contains("safe minimum") })
        val smallMale = small.copy(gender = Gender.MALE)
        assertEquals(NutritionEngine.MALE_KCAL_FLOOR, NutritionEngine.recommend(smallMale).targets.kcal)
    }

    @Test
    fun matureProteinStaysAtLeastOnePointTwoPerKg() {
        val mature = female.copy(age = 60, weightKg = 60.0, goal = Goal.GENERAL_FITNESS)
        assertTrue(NutritionEngine.recommend(mature).targets.proteinG >= 70)
    }

    @Test
    fun teenProteinIsCapped() {
        val teen = female.copy(age = 16, weightKg = 60.0, goal = Goal.MUSCLE_GAIN)
        assertTrue(NutritionEngine.recommend(teen).targets.proteinG <= 100) // 1.6 g/kg
    }

    @Test
    fun macrosAddUpToTheCalorieTargetWithinRounding() {
        Goal.entries.forEach { goal ->
            val t = NutritionEngine.recommend(female.copy(goal = goal)).targets
            val fromMacros = t.proteinG * 4 + t.carbsG * 4 + t.fatG * 9
            assertTrue(abs(fromMacros - t.kcal) <= 50, "$goal: $fromMacros vs ${t.kcal}")
        }
    }

    @Test
    fun sameProfileAlwaysGivesSameNumbers() {
        assertEquals(NutritionEngine.recommend(female), NutritionEngine.recommend(female))
    }
}
