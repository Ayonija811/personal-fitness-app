package com.ayonija.fitness.feature.workout.domain

import kotlin.math.roundToInt

enum class SessionPhase { WORK, REST, FINISHED }

data class SessionResult(
    val minutes: Int,
    val kcal: Int,
    val exercisesCompleted: Int,
    val setsDone: Int,
    val totalSets: Int,
)

/**
 * Pure state machine for a running workout, so it can be tested without a clock or UI.
 * Reps-based sets wait for the user to tap "done"; timed sets and rests count down on [tick].
 * While resting, the position already points at the upcoming set.
 */
data class SessionProgress(
    val exercises: List<PlannedExercise>,
    val exerciseIndex: Int,
    val setIndex: Int,
    val phase: SessionPhase,
    val secondsLeft: Int,
    val setsDone: List<Int>,
) {
    val current: PlannedExercise? get() = exercises.getOrNull(exerciseIndex)
    val totalSets: Int get() = exercises.sumOf { it.sets }
    val completedSets: Int get() = setsDone.sum()
    val exercisesCompleted: Int get() = exercises.indices.count { setsDone[it] >= exercises[it].sets }
    val isTimedWork: Boolean get() = phase == SessionPhase.WORK && current?.exercise?.timed == true

    fun completeSet(): SessionProgress {
        if (phase != SessionPhase.WORK) return this
        val ex = current ?: return finishNow()
        val done = setsDone.toMutableList().also { it[exerciseIndex]++ }
        val counted = copy(setsDone = done)
        val next = when {
            setIndex + 1 < ex.sets -> exerciseIndex to setIndex + 1
            exerciseIndex + 1 < exercises.size -> exerciseIndex + 1 to 0
            else -> return counted.finishNow()
        }
        return if (ex.restSeconds > 0) counted.copy(exerciseIndex = next.first, setIndex = next.second, phase = SessionPhase.REST, secondsLeft = ex.restSeconds)
        else counted.enterWork(next.first, next.second)
    }

    fun skipRest(): SessionProgress = if (phase == SessionPhase.REST) enterWork(exerciseIndex, setIndex) else this

    /** Skips the exercise at the current position (sets not done stay not done). */
    fun skipExercise(): SessionProgress = when {
        phase == SessionPhase.FINISHED -> this
        exerciseIndex + 1 < exercises.size -> enterWork(exerciseIndex + 1, 0)
        else -> finishNow()
    }

    fun tick(): SessionProgress = when {
        phase == SessionPhase.REST -> if (secondsLeft <= 1) enterWork(exerciseIndex, setIndex) else copy(secondsLeft = secondsLeft - 1)
        isTimedWork -> if (secondsLeft <= 1) completeSet() else copy(secondsLeft = secondsLeft - 1)
        else -> this
    }

    fun finishNow(): SessionProgress = copy(phase = SessionPhase.FINISHED, secondsLeft = 0)

    fun result(elapsedSeconds: Int, weightKg: Double) = SessionResult(
        minutes = ((elapsedSeconds + 30) / 60).coerceAtLeast(1),
        kcal = sessionKcal(weightKg, elapsedSeconds),
        exercisesCompleted = exercisesCompleted,
        setsDone = completedSets,
        totalSets = totalSets,
    )

    private fun enterWork(ex: Int, set: Int): SessionProgress =
        copy(exerciseIndex = ex, setIndex = set, phase = SessionPhase.WORK, secondsLeft = workSeconds(exercises[ex]))

    companion object {
        fun start(exercises: List<PlannedExercise>): SessionProgress {
            val empty = SessionProgress(exercises, 0, 0, SessionPhase.FINISHED, 0, List(exercises.size) { 0 })
            return if (exercises.isEmpty()) empty else empty.enterWork(0, 0)
        }

        /** Timed work uses the middle of the planned range; reps-based sets have no timer. */
        fun workSeconds(item: PlannedExercise): Int = if (item.exercise.timed) (item.repsMin + item.repsMax) / 2 else 0
    }
}

/** Rough estimate: weight training is about 5 METs. Shown as an estimate in the UI. */
fun sessionKcal(weightKg: Double, elapsedSeconds: Int, met: Double = 5.0): Int =
    (met * weightKg * elapsedSeconds / 3600.0).roundToInt()
