package com.ayonija.fitness.feature.workout.domain

import com.ayonija.fitness.feature.profile.domain.AgeGroup
import com.ayonija.fitness.feature.profile.domain.Equipment
import com.ayonija.fitness.feature.profile.domain.Experience
import com.ayonija.fitness.feature.profile.domain.Goal
import com.ayonija.fitness.feature.profile.domain.UserProfile
import com.ayonija.fitness.feature.workout.domain.MovementPattern.CARDIO
import com.ayonija.fitness.feature.workout.domain.MovementPattern.CORE
import com.ayonija.fitness.feature.workout.domain.MovementPattern.HINGE
import com.ayonija.fitness.feature.workout.domain.MovementPattern.LUNGE
import com.ayonija.fitness.feature.workout.domain.MovementPattern.PULL
import com.ayonija.fitness.feature.workout.domain.MovementPattern.PUSH
import com.ayonija.fitness.feature.workout.domain.MovementPattern.SQUAT

/**
 * Deterministic weekly plan builder (no AI). Same profile always gives the same plan.
 *
 * Age rules: teens get moderate volume, higher reps and no max-effort sets; 50+ gets
 * low-impact exercises only, a longer warm-up and longer rests.
 */
object WorkoutPlanner {
    private const val CARDIO_FINISHER_SECONDS_MIN = 300
    private const val CARDIO_FINISHER_SECONDS_MAX = 600

    fun plan(profile: UserProfile, library: List<Exercise> = ExerciseLibrary.all): WorkoutPlan {
        val notes = mutableListOf<String>()
        val ageGroup = profile.ageGroup

        val requested = profile.workoutDays.filter { it in 0..6 }.sorted()
        val days = chooseDays(requested, profile.experience, ageGroup, notes)
        val sessionTypes = sessionTypesFor(days.size)

        val available = library.filter { isAvailable(it, profile) }
        val perSession = exerciseCount(profile.experience, ageGroup)
        val seenTypes = mutableMapOf<SessionType, Int>()

        val plannedDays = days.mapIndexed { i, day ->
            val type = sessionTypes[i]
            val occurrence = seenTypes.getOrElse(type) { 0 }
            seenTypes[type] = occurrence + 1
            val picked = pickExercises(slotsFor(type).take(perSession), available, occurrence).toMutableList()
            if (profile.goal in CARDIO_GOALS) {
                available.filter { it.pattern == CARDIO }.let { cardio ->
                    if (cardio.isNotEmpty()) picked += cardio[occurrence % cardio.size]
                }
            }
            val exercises = picked.map { prescribe(it, profile) }
            PlannedDay(day, type, exercises, estimateMinutes(exercises, warmupMinutes(ageGroup)))
        }

        when (ageGroup) {
            AgeGroup.TEEN -> notes += "Keep the weights moderate and focus on clean form. No max-effort lifting."
            AgeGroup.MATURE -> notes += "Low-impact exercises, a longer warm-up and longer rests. Stop if anything hurts."
            AgeGroup.ADULT -> {}
        }
        if (profile.equipment.isEmpty() || profile.equipment == setOf(Equipment.BODYWEIGHT)) {
            notes += "Bodyweight plan: add reps or slow the tempo as exercises get easier."
        }
        return WorkoutPlan(plannedDays, warmupMinutes(ageGroup), notes)
    }

    // --- Schedule ---

    internal fun maxDays(experience: Experience, ageGroup: AgeGroup): Int = minOf(
        when (experience) { Experience.BEGINNER -> 4; Experience.INTERMEDIATE -> 5; Experience.ADVANCED -> 6 },
        when (ageGroup) { AgeGroup.TEEN -> 5; AgeGroup.ADULT -> 6; AgeGroup.MATURE -> 5 },
    )

    private fun chooseDays(requested: List<Int>, experience: Experience, ageGroup: AgeGroup, notes: MutableList<String>): List<Int> {
        if (requested.isEmpty()) {
            notes += "No workout days chosen, so we picked a starter schedule. You can change it in your profile."
            return if (experience == Experience.BEGINNER) listOf(0, 2, 4) else listOf(0, 1, 3, 4)
        }
        val cap = maxDays(experience, ageGroup)
        if (requested.size <= cap) return requested
        notes += "You picked ${requested.size} days, but $cap is the safe maximum for your level and age. The rest are recovery days."
        return (0 until cap).map { requested[it * requested.size / cap] }
    }

    internal fun sessionTypesFor(count: Int): List<SessionType> = when {
        count <= 3 -> List(count) { SessionType.FULL_BODY }
        count == 4 -> listOf(SessionType.UPPER, SessionType.LOWER, SessionType.UPPER, SessionType.LOWER)
        count == 5 -> listOf(SessionType.PUSH, SessionType.PULL, SessionType.LEGS, SessionType.UPPER, SessionType.LOWER)
        else -> listOf(SessionType.PUSH, SessionType.PULL, SessionType.LEGS, SessionType.PUSH, SessionType.PULL, SessionType.LEGS)
    }

    // --- Exercise selection ---

    private val CARDIO_GOALS = setOf(Goal.FAT_LOSS, Goal.ENDURANCE, Goal.RECOMPOSITION)

    private fun exerciseCount(experience: Experience, ageGroup: AgeGroup): Int {
        val base = when (experience) { Experience.BEGINNER -> 5; Experience.INTERMEDIATE -> 6; Experience.ADVANCED -> 7 }
        return if (ageGroup == AgeGroup.TEEN) minOf(base, 6) else base
    }

    private fun slotsFor(type: SessionType): List<MovementPattern> = when (type) {
        SessionType.FULL_BODY -> listOf(SQUAT, PUSH, PULL, HINGE, CORE, LUNGE, PUSH)
        SessionType.UPPER -> listOf(PUSH, PULL, PUSH, PULL, CORE, PUSH, PULL)
        SessionType.LOWER, SessionType.LEGS -> listOf(SQUAT, HINGE, LUNGE, SQUAT, HINGE, CORE, LUNGE)
        SessionType.PUSH -> listOf(PUSH, PUSH, PUSH, PUSH, CORE, PUSH, PUSH)
        SessionType.PULL -> listOf(PULL, PULL, PULL, HINGE, CORE, PULL, PULL)
    }

    private fun isAvailable(exercise: Exercise, profile: UserProfile): Boolean {
        if (exercise.minLevel.ordinal > profile.experience.ordinal) return false
        if (profile.ageGroup == AgeGroup.MATURE && exercise.impact == Impact.HIGH) return false
        return exercise.equipment.isEmpty() || exercise.equipment.any { it in profile.equipment }
    }

    /** Fills each slot with an unused exercise. [occurrence] rotates choices so repeated sessions vary. */
    private fun pickExercises(slots: List<MovementPattern>, available: List<Exercise>, occurrence: Int): List<Exercise> {
        val used = mutableSetOf<String>()
        val result = mutableListOf<Exercise>()
        slots.forEach { pattern ->
            val options = available.filter { it.pattern == pattern && it.id !in used && !it.isJumpy() }
            if (options.isNotEmpty()) {
                val choice = options[occurrence % options.size]
                used += choice.id
                result += choice
            }
        }
        return result
    }

    /** Plyometrics are only for cardio finishers, never main lifts. */
    private fun Exercise.isJumpy() = impact == Impact.HIGH && pattern != CARDIO && pattern != CORE

    // --- Prescription ---

    private data class Base(val sets: Int, val repsMin: Int, val repsMax: Int, val rest: Int)

    private fun baseFor(goal: Goal) = when (goal) {
        Goal.STRENGTH -> Base(4, 4, 6, 150)
        Goal.MUSCLE_GAIN -> Base(3, 8, 12, 90)
        Goal.FAT_LOSS -> Base(3, 12, 15, 45)
        Goal.ENDURANCE -> Base(3, 15, 20, 30)
        Goal.GENERAL_FITNESS -> Base(3, 10, 12, 60)
        Goal.RECOMPOSITION -> Base(3, 8, 12, 75)
    }

    internal fun prescribe(exercise: Exercise, profile: UserProfile): PlannedExercise {
        val base = baseFor(profile.goal)
        var sets = base.sets
        var repsMin = base.repsMin
        var repsMax = base.repsMax
        var rest = base.rest

        if (profile.experience == Experience.BEGINNER) sets = (sets - 1).coerceAtLeast(2)
        when (profile.ageGroup) {
            AgeGroup.TEEN -> {
                sets = sets.coerceAtMost(3)
                repsMin = repsMin.coerceAtLeast(8)
                repsMax = repsMax.coerceAtLeast(repsMin + 2)
                rest = rest.coerceAtLeast(60)
            }
            AgeGroup.MATURE -> {
                sets = sets.coerceAtMost(3)
                repsMin = repsMin.coerceAtLeast(6)
                repsMax = repsMax.coerceAtLeast(repsMin + 2)
                rest += 30
            }
            AgeGroup.ADULT -> {}
        }
        if (exercise.timed) {
            return if (exercise.pattern == CARDIO) {
                PlannedExercise(exercise, 1, CARDIO_FINISHER_SECONDS_MIN, CARDIO_FINISHER_SECONDS_MAX, 0)
            } else {
                PlannedExercise(exercise, sets, 20, 40, rest.coerceAtMost(60))
            }
        }
        return PlannedExercise(exercise, sets, repsMin, repsMax, rest)
    }

    internal fun warmupMinutes(ageGroup: AgeGroup): Int = when (ageGroup) {
        AgeGroup.TEEN -> 8
        AgeGroup.ADULT -> 5
        AgeGroup.MATURE -> 10
    }

    private fun estimateMinutes(exercises: List<PlannedExercise>, warmup: Int): Int {
        val seconds = exercises.sumOf { ex ->
            if (ex.exercise.pattern == CARDIO) (ex.repsMin + ex.repsMax) / 2
            else ex.sets * (40 + ex.restSeconds)
        }
        return warmup + (seconds + 59) / 60
    }
}
