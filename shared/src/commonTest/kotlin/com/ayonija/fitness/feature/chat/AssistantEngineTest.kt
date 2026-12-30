package com.ayonija.fitness.feature.chat

import com.ayonija.fitness.feature.chat.domain.AssistantEngine
import com.ayonija.fitness.feature.chat.domain.AssistantFacts
import com.ayonija.fitness.feature.nutrition.domain.DiarySummary
import com.ayonija.fitness.feature.nutrition.domain.FoodCatalog
import com.ayonija.fitness.feature.nutrition.domain.NutritionTargets
import com.ayonija.fitness.feature.nutrition.domain.NutritionTotals
import com.ayonija.fitness.feature.profile.domain.Diet
import com.ayonija.fitness.feature.profile.domain.allows
import com.ayonija.fitness.feature.profile.sampleProfile
import com.ayonija.fitness.feature.workout.domain.WeekAdjustments
import com.ayonija.fitness.feature.workout.domain.WeekPlanner
import com.ayonija.fitness.feature.workout.domain.WeekView
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AssistantEngineTest {
    private val profile = sampleProfile()
    private val targets = NutritionTargets(kcal = 2000, proteinG = 100, carbsG = 250, fatG = 60)

    private fun facts(eatenKcal: Double = 600.0, eatenProtein: Double = 30.0, waterMl: Int = 500, todayIndex: Int = 0): AssistantFacts {
        val week = WeekPlanner.adjust(profile, WeekAdjustments())
        return AssistantFacts(
            profile = profile,
            targets = targets,
            diary = DiarySummary(NutritionTotals(kcal = eatenKcal, proteinG = eatenProtein), emptyList()),
            waterMl = waterMl,
            week = WeekView("2026-12-28", todayIndex, WeekAdjustments(), week, profile.weightKg),
        )
    }

    private fun ask(q: String, f: AssistantFacts = facts()) = AssistantEngine.reply(q, f)

    @Test
    fun caloriesLeftComesFromTheDiaryAndTarget() {
        assertEquals("You've logged 600 of 2000 kcal today. That leaves 1400 kcal.", ask("How many calories left?"))
    }

    @Test
    fun overTargetIsSaidPlainly() {
        assertTrue(ask("calories", facts(eatenKcal = 2300.0)).contains("300 kcal over"))
    }

    @Test
    fun hinglishQuestionsWork() {
        assertTrue(ask("aaj kitni calories bachi").contains("1400 kcal"))
        assertTrue(ask("paani kitna piya").contains("500 of 2000 ml"))
    }

    @Test
    fun proteinAndWater() {
        assertEquals("Protein today: 30 of 100 g. 70 g to go.", ask("protein?"))
        assertEquals("Water today: 500 of 2000 ml. 1500 ml to go.", ask("water today"))
        assertTrue(ask("water", facts(waterMl = 2500)).contains("Goal reached"))
    }

    @Test
    fun todaysWorkoutListsExercisesFromThePlan() {
        val reply = ask("what is today's workout")
        assertTrue(reply.startsWith("Today (Monday):"), reply)
        assertTrue(reply.contains("•"), reply)
    }

    @Test
    fun restDayAndEndOfWeek() {
        assertTrue(ask("workout today", facts(todayIndex = 1)).contains("rest day"))
        assertTrue(ask("workout tomorrow", facts(todayIndex = 6)).contains("Monday"))
    }

    @Test
    fun foodSuggestionsRespectDietCalorieLimitAndAllergies() {
        val vegan = profile.copy(diet = Diet.VEGAN, allergies = "")
        val reply = AssistantEngine.reply("what should I eat", facts().copy(profile = vegan))
        val names = FoodCatalog.all.filter { reply.contains(it.name) }
        assertTrue(names.isNotEmpty(), reply)
        assertTrue(names.all { Diet.VEGAN.allows(it.type) && it.kcal <= 1400 }, reply)
        // the sample profile is allergic to peanuts: nothing containing peanuts may be suggested
        val peanutReply = ask("what should I eat")
        val suggested = FoodCatalog.all.filter { peanutReply.contains(it.name) }
        assertTrue(suggested.none { f -> f.allergens.any { it.name.contains("PEANUT") } }, peanutReply)
    }

    @Test
    fun nothingToSuggestWhenTargetIsAlmostUsed() {
        assertTrue(ask("what to eat", facts(eatenKcal = 1950.0)).contains("almost used"))
    }

    @Test
    fun medicalQuestionsAreNeverAnswered() {
        listOf("I have chest pain, can I workout?", "should I take supplements", "mujhe diabetes hai kya khau", "knee injury exercise").forEach {
            val reply = ask(it)
            assertTrue(reply.contains("doctor"), "$it -> $reply")
            assertFalse(reply.contains("•"), reply)
        }
    }

    @Test
    fun withoutAProfileItAsksForOne() {
        val empty = AssistantFacts()
        assertTrue(AssistantEngine.reply("calories left", empty).contains("profile first"))
        assertTrue(AssistantEngine.reply("what should I eat", empty).contains("profile first"))
        assertTrue(AssistantEngine.reply("today's workout", empty).contains("profile first"))
    }

    @Test
    fun unknownQuestionsGetTheListOfWhatItCanDo() {
        val reply = ask("who won the cricket match")
        assertTrue(reply.startsWith("I can't answer that"), reply)
        assertTrue(reply.contains("calories"), reply)
    }
}
