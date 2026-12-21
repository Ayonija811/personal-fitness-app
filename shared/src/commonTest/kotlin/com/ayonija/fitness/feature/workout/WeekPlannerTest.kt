package com.ayonija.fitness.feature.workout

import com.ayonija.fitness.feature.profile.domain.Equipment
import com.ayonija.fitness.feature.profile.domain.Experience
import com.ayonija.fitness.feature.profile.sampleProfile
import com.ayonija.fitness.feature.workout.domain.ActivityType
import com.ayonija.fitness.feature.workout.domain.AdjustedWeek
import com.ayonija.fitness.feature.workout.domain.PlannedActivity
import com.ayonija.fitness.feature.workout.domain.WeekAdjustments
import com.ayonija.fitness.feature.workout.domain.WeekPlanner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WeekPlannerTest {
    private val profile = sampleProfile(workoutDays = setOf(0, 2, 4)).copy(experience = Experience.INTERMEDIATE, equipment = Equipment.entries.toSet())
    private fun sessionDays(w: AdjustedWeek) = w.days.filter { it.session != null }.map { it.dayIndex }

    @Test
    fun noAdjustmentsMatchesNormalPlan() {
        val week = WeekPlanner.adjust(profile)
        assertEquals(7, week.days.size)
        assertEquals(listOf(0, 2, 4), sessionDays(week))
    }

    @Test
    fun unavailableMondayMovesSessionToNearestFreeDay() {
        val week = WeekPlanner.adjust(profile, WeekAdjustments(unavailableDays = setOf(0)))
        assertNull(week.days[0].session)
        assertEquals(listOf(1, 2, 4), sessionDays(week))
        assertTrue(week.notes.any { "Monday" in it && "Tuesday" in it })
    }

    @Test
    fun sessionNeverLandsOnUnavailableDay() {
        val blocked = setOf(0, 1, 2)
        val week = WeekPlanner.adjust(profile, WeekAdjustments(unavailableDays = blocked))
        assertTrue(sessionDays(week).none { it in blocked })
        assertEquals(3, sessionDays(week).size)
    }

    @Test
    fun badmintonDayCountsAndShiftsTheGymSession() {
        val adj = WeekAdjustments(activities = mapOf(2 to PlannedActivity(ActivityType.BADMINTON, 60)))
        val week = WeekPlanner.adjust(profile, adj)
        assertEquals(ActivityType.BADMINTON, week.days[2].activity?.type)
        assertNull(week.days[2].session)
        assertEquals(3, sessionDays(week).size)
    }

    @Test
    fun tooManyActivitiesDropsLastSessionsNotActivities() {
        val acts = mapOf(
            1 to PlannedActivity(ActivityType.WALK, 30),
            3 to PlannedActivity(ActivityType.CARDIO, 30),
            5 to PlannedActivity(ActivityType.BADMINTON, 60),
        )
        val week = WeekPlanner.adjust(profile, WeekAdjustments(activities = acts))
        assertEquals(3, week.days.count { it.activity != null })
        assertTrue(sessionDays(week).size + 3 <= 5) // intermediate cap
    }

    @Test
    fun allDaysUnavailableGivesAllRest() {
        val week = WeekPlanner.adjust(profile, WeekAdjustments(unavailableDays = (0..6).toSet()))
        assertTrue(week.days.all { it.isRest })
        assertTrue(week.notes.any { "skipped" in it })
    }

    @Test
    fun fullWeekGymIsStillCappedForRecovery() {
        val week = WeekPlanner.adjust(profile, WeekAdjustments(openDays = (0..6).toSet()))
        assertEquals(5, sessionDays(week).size) // intermediate cap
        assertTrue(week.days.count { it.isRest } >= 2)
    }

    @Test
    fun openDaysAddSessionsForAdvanced() {
        val adv = profile.copy(experience = Experience.ADVANCED)
        val week = WeekPlanner.adjust(adv, WeekAdjustments(openDays = setOf(1, 3, 5)))
        assertEquals(6, sessionDays(week).size)
    }

    @Test
    fun activityOnUnavailableDayIsIgnored() {
        val adj = WeekAdjustments(unavailableDays = setOf(3), activities = mapOf(3 to PlannedActivity(ActivityType.WALK, 30)))
        val week = WeekPlanner.adjust(profile, adj)
        assertNull(week.days[3].activity)
        assertTrue(week.notes.any { "unavailable" in it })
    }

    @Test
    fun activityCalorieEstimate() {
        assertEquals(319, PlannedActivity(ActivityType.BADMINTON, 60).estimatedKcal(58.0))
        assertEquals(0, PlannedActivity(ActivityType.WALK, 0).estimatedKcal(70.0))
    }
}
