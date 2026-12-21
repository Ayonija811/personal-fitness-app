package com.ayonija.fitness.feature.workout

import com.ayonija.fitness.feature.profile.domain.Equipment
import com.ayonija.fitness.feature.profile.domain.Experience
import com.ayonija.fitness.feature.profile.domain.Goal
import com.ayonija.fitness.feature.profile.domain.UserProfile
import com.ayonija.fitness.feature.profile.sampleProfile
import com.ayonija.fitness.feature.workout.domain.ExerciseLibrary
import com.ayonija.fitness.feature.workout.domain.Impact
import com.ayonija.fitness.feature.workout.domain.MovementPattern
import com.ayonija.fitness.feature.workout.domain.SessionType
import com.ayonija.fitness.feature.workout.domain.WorkoutPlanner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WorkoutPlannerTest {
    private fun profile(
        age: Int = 30,
        goal: Goal = Goal.GENERAL_FITNESS,
        experience: Experience = Experience.INTERMEDIATE,
        equipment: Set<Equipment> = setOf(Equipment.BODYWEIGHT),
        days: Set<Int> = setOf(0, 2, 4),
    ): UserProfile = sampleProfile().copy(age = age, goal = goal, experience = experience, equipment = equipment, workoutDays = days)

    @Test
    fun oneSessionPerChosenDay() {
        val plan = WorkoutPlanner.plan(profile(days = setOf(1, 3, 5)))
        assertEquals(listOf(1, 3, 5), plan.days.map { it.dayIndex })
        assertTrue(plan.days.all { it.type == SessionType.FULL_BODY })
    }

    @Test
    fun splitFollowsDayCount() {
        assertEquals(
            listOf(SessionType.UPPER, SessionType.LOWER, SessionType.UPPER, SessionType.LOWER),
            WorkoutPlanner.plan(profile(days = setOf(0, 1, 3, 4))).days.map { it.type },
        )
        assertEquals(
            listOf(SessionType.PUSH, SessionType.PULL, SessionType.LEGS, SessionType.UPPER, SessionType.LOWER),
            WorkoutPlanner.plan(profile(days = setOf(0, 1, 2, 3, 4))).days.map { it.type },
        )
    }

    @Test
    fun beginnerIsCappedAtFourDays() {
        val plan = WorkoutPlanner.plan(profile(experience = Experience.BEGINNER, days = (0..6).toSet()))
        assertEquals(4, plan.days.size)
        assertTrue(plan.notes.any { "maximum" in it })
        assertTrue(plan.days.map { it.dayIndex }.zipWithNext().all { (a, b) -> b > a })
    }

    @Test
    fun noDaysChosenGivesStarterSchedule() {
        val plan = WorkoutPlanner.plan(profile(experience = Experience.BEGINNER, days = emptySet()))
        assertEquals(listOf(0, 2, 4), plan.days.map { it.dayIndex })
    }

    @Test
    fun onlyUsesExercisesTheUserCanDo() {
        val plan = WorkoutPlanner.plan(profile(equipment = setOf(Equipment.BODYWEIGHT)))
        plan.days.flatMap { it.exercises }.forEach { assertTrue(it.exercise.equipment.isEmpty(), it.exercise.name) }

        val dumbbells = WorkoutPlanner.plan(profile(equipment = setOf(Equipment.DUMBBELLS), days = setOf(0, 1, 3, 4)))
        dumbbells.days.flatMap { it.exercises }.forEach {
            assertTrue(it.exercise.equipment.isEmpty() || Equipment.DUMBBELLS in it.exercise.equipment, it.exercise.name)
        }
    }

    @Test
    fun beginnerNeverGetsAdvancedExercises() {
        val plan = WorkoutPlanner.plan(profile(experience = Experience.BEGINNER, equipment = Equipment.entries.toSet()))
        plan.days.flatMap { it.exercises }.forEach { assertEquals(Experience.BEGINNER, it.exercise.minLevel, it.exercise.name) }
    }

    @Test
    fun noExerciseRepeatsWithinASession() {
        val plan = WorkoutPlanner.plan(profile(experience = Experience.ADVANCED, equipment = Equipment.entries.toSet(), days = (0..5).toSet()))
        plan.days.forEach { day -> assertEquals(day.exercises.size, day.exercises.map { it.exercise.id }.toSet().size, day.type.name) }
    }

    @Test
    fun teenGetsModerateVolumeAndNoMaxEffort() {
        val plan = WorkoutPlanner.plan(profile(age = 15, goal = Goal.STRENGTH, experience = Experience.ADVANCED, equipment = Equipment.entries.toSet(), days = (0..5).toSet()))
        assertTrue(plan.days.size <= 5)
        plan.days.flatMap { it.exercises }.filter { !it.exercise.timed }.forEach {
            assertTrue(it.sets <= 3, "sets ${it.sets}")
            assertTrue(it.repsMin >= 8, "reps ${it.repsMin}")
        }
        assertTrue(plan.days.all { it.exercises.size <= 7 })
        assertTrue(plan.notes.any { "max-effort" in it })
    }

    @Test
    fun matureGetsLowImpactLongerWarmupAndRest() {
        val adult = WorkoutPlanner.plan(profile(age = 30, goal = Goal.FAT_LOSS))
        val mature = WorkoutPlanner.plan(profile(age = 55, goal = Goal.FAT_LOSS))
        assertTrue(mature.warmupMinutes > adult.warmupMinutes)
        mature.days.flatMap { it.exercises }.forEach { assertEquals(Impact.LOW, it.exercise.impact, it.exercise.name) }
        val adultRest = adult.days.first().exercises.first().restSeconds
        assertEquals(adultRest + 30, mature.days.first().exercises.first().restSeconds)
    }

    @Test
    fun matureStrengthIsNotPrescribedAsHeavySingles() {
        val plan = WorkoutPlanner.plan(profile(age = 60, goal = Goal.STRENGTH, equipment = Equipment.entries.toSet()))
        plan.days.flatMap { it.exercises }.filter { !it.exercise.timed }.forEach {
            assertTrue(it.repsMin >= 6)
            assertTrue(it.sets <= 3)
        }
    }

    @Test
    fun goalChangesPrescription() {
        val strength = WorkoutPlanner.plan(profile(goal = Goal.STRENGTH, equipment = Equipment.entries.toSet())).days.first().exercises.first()
        val endurance = WorkoutPlanner.plan(profile(goal = Goal.ENDURANCE, equipment = Equipment.entries.toSet())).days.first().exercises.first()
        assertTrue(strength.repsMax < endurance.repsMin)
        assertTrue(strength.restSeconds > endurance.restSeconds)
    }

    @Test
    fun fatLossAddsCardioFinisherButStrengthDoesNot() {
        val fatLoss = WorkoutPlanner.plan(profile(goal = Goal.FAT_LOSS))
        assertTrue(fatLoss.days.all { it.exercises.last().exercise.pattern == MovementPattern.CARDIO })
        val strength = WorkoutPlanner.plan(profile(goal = Goal.STRENGTH))
        assertTrue(strength.days.none { d -> d.exercises.any { it.exercise.pattern == MovementPattern.CARDIO } })
    }

    @Test
    fun repeatedSessionsVaryAndPlanIsDeterministic() {
        val p = profile(equipment = Equipment.entries.toSet())
        val plan = WorkoutPlanner.plan(p)
        assertEquals(plan, WorkoutPlanner.plan(p))
        val first = plan.days[0].exercises.map { it.exercise.id }
        val second = plan.days[1].exercises.map { it.exercise.id }
        assertTrue(first != second)
    }

    @Test
    fun everySessionHasExercisesAndSaneDuration() {
        Experience.entries.forEach { level ->
            listOf(15, 30, 60).forEach { age ->
                Equipment.entries.forEach { eq ->
                    val plan = WorkoutPlanner.plan(profile(age = age, experience = level, equipment = setOf(eq), days = (0..6).toSet()))
                    plan.days.forEach {
                        assertTrue(it.exercises.size >= 3, "$level/$age/$eq ${it.type}: ${it.exercises.size}")
                        assertTrue(it.estimatedMinutes in 15..90, "$level/$age/$eq ${it.type}: ${it.estimatedMinutes} min")
                    }
                }
            }
        }
    }

    @Test
    fun libraryIdsAreUnique() {
        assertEquals(ExerciseLibrary.all.size, ExerciseLibrary.all.map { it.id }.toSet().size)
    }
}
