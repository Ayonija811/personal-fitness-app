package com.ayonija.fitness.feature.workout.domain

import com.ayonija.fitness.feature.profile.domain.Equipment
import com.ayonija.fitness.feature.profile.domain.Experience

enum class MovementPattern { SQUAT, HINGE, LUNGE, PUSH, PULL, CORE, CARDIO }

enum class Impact { LOW, HIGH }

enum class SessionType(val label: String) {
    FULL_BODY("Full Body"),
    UPPER("Upper Body"),
    LOWER("Lower Body"),
    PUSH("Push"),
    PULL("Pull"),
    LEGS("Legs"),
}

/**
 * [equipment] lists what makes the exercise possible; an empty set means bodyweight only.
 * Any one item from the set is enough. [timed] exercises are measured in seconds, not reps.
 */
data class Exercise(
    val id: String,
    val name: String,
    val emoji: String,
    val pattern: MovementPattern,
    val equipment: Set<Equipment>,
    val minLevel: Experience,
    val impact: Impact = Impact.LOW,
    val timed: Boolean = false,
)

data class PlannedExercise(
    val exercise: Exercise,
    val sets: Int,
    val repsMin: Int,
    val repsMax: Int,
    val restSeconds: Int,
)

/** [dayIndex] uses 0 = Monday .. 6 = Sunday. */
data class PlannedDay(
    val dayIndex: Int,
    val type: SessionType,
    val exercises: List<PlannedExercise>,
    val estimatedMinutes: Int,
)

data class WorkoutPlan(
    val days: List<PlannedDay>,
    val warmupMinutes: Int,
    val notes: List<String>,
)
