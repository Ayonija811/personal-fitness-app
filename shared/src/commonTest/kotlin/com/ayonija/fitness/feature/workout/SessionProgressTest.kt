package com.ayonija.fitness.feature.workout

import com.ayonija.fitness.feature.profile.domain.Experience
import com.ayonija.fitness.feature.workout.domain.Exercise
import com.ayonija.fitness.feature.workout.domain.MovementPattern
import com.ayonija.fitness.feature.workout.domain.PlannedExercise
import com.ayonija.fitness.feature.workout.domain.SessionPhase
import com.ayonija.fitness.feature.workout.domain.SessionProgress
import com.ayonija.fitness.feature.workout.domain.sessionKcal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SessionProgressTest {
    private fun ex(id: String, timed: Boolean = false) =
        Exercise(id, id, "🏋️", MovementPattern.PUSH, emptySet(), Experience.BEGINNER, timed = timed)

    private val squat = PlannedExercise(ex("squat"), sets = 2, repsMin = 8, repsMax = 10, restSeconds = 30)
    private val plank = PlannedExercise(ex("plank", timed = true), sets = 1, repsMin = 20, repsMax = 40, restSeconds = 0)

    @Test
    fun emptySessionIsFinishedImmediately() {
        assertEquals(SessionPhase.FINISHED, SessionProgress.start(emptyList()).phase)
    }

    @Test
    fun repsSetWaitsForUserThenRests() {
        var p = SessionProgress.start(listOf(squat, plank))
        assertEquals(SessionPhase.WORK, p.phase)
        assertEquals(0, p.secondsLeft)
        assertEquals(p, p.tick()) // reps sets never time out
        p = p.completeSet()
        assertEquals(SessionPhase.REST, p.phase)
        assertEquals(30, p.secondsLeft)
        assertEquals(1, p.setIndex) // already pointing at the next set
        assertEquals(1, p.completedSets)
    }

    @Test
    fun restCountsDownThenNextSetStarts() {
        var p = SessionProgress.start(listOf(squat)).completeSet()
        repeat(29) { p = p.tick() }
        assertEquals(SessionPhase.REST, p.phase)
        assertEquals(1, p.secondsLeft)
        p = p.tick()
        assertEquals(SessionPhase.WORK, p.phase)
        assertEquals(1, p.setIndex)
    }

    @Test
    fun skipRestStartsNextSetNow() {
        val p = SessionProgress.start(listOf(squat)).completeSet().skipRest()
        assertEquals(SessionPhase.WORK, p.phase)
        assertEquals(1, p.setIndex)
    }

    @Test
    fun movesToNextExerciseAfterLastSet() {
        var p = SessionProgress.start(listOf(squat, plank)).completeSet().skipRest().completeSet()
        assertEquals(SessionPhase.REST, p.phase)
        assertEquals(1, p.exerciseIndex)
        assertEquals(0, p.setIndex)
        assertEquals(1, p.exercisesCompleted)
        p = p.skipRest()
        assertEquals(30, p.secondsLeft) // timed plank: middle of 20..40
        assertTrue(p.isTimedWork)
    }

    @Test
    fun timedWorkCompletesItselfAndLastSetFinishes() {
        var p = SessionProgress.start(listOf(plank))
        repeat(29) { p = p.tick() }
        assertEquals(SessionPhase.WORK, p.phase)
        p = p.tick()
        assertEquals(SessionPhase.FINISHED, p.phase)
        assertEquals(1, p.completedSets)
        assertEquals(p.totalSets, p.completedSets)
    }

    @Test
    fun skipExerciseDoesNotCountSetsAndLastSkipFinishes() {
        var p = SessionProgress.start(listOf(squat, plank)).skipExercise()
        assertEquals(1, p.exerciseIndex)
        assertEquals(0, p.completedSets)
        p = p.skipExercise()
        assertEquals(SessionPhase.FINISHED, p.phase)
        assertEquals(0, p.exercisesCompleted)
    }

    @Test
    fun finishEarlyKeepsWhatWasDone() {
        val p = SessionProgress.start(listOf(squat, plank)).completeSet().finishNow()
        val r = p.result(elapsedSeconds = 125, weightKg = 60.0)
        assertEquals(1, r.setsDone)
        assertEquals(3, r.totalSets)
        assertEquals(0, r.exercisesCompleted)
        assertEquals(2, r.minutes)
    }

    @Test
    fun actionsAfterFinishDoNothing() {
        val done = SessionProgress.start(listOf(plank)).finishNow()
        assertEquals(done, done.completeSet())
        assertEquals(done, done.tick())
        assertEquals(done, done.skipExercise())
    }

    @Test
    fun kcalEstimate() {
        assertEquals(300, sessionKcal(60.0, 3600)) // 5 METs x 60 kg x 1 h
        assertEquals(0, sessionKcal(60.0, 0))
    }

    @Test
    fun shortestWorkoutStillReportsOneMinute() {
        val r = SessionProgress.start(listOf(squat)).finishNow().result(5, 60.0)
        assertEquals(1, r.minutes)
    }
}
