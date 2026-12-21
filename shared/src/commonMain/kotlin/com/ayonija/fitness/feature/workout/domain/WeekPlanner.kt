package com.ayonija.fitness.feature.workout.domain

import com.ayonija.fitness.feature.profile.domain.UserProfile
import kotlin.math.abs

/**
 * Fits the normal plan into one specific week. Sessions that land on a blocked day
 * (unavailable, or taken by another activity) move to the nearest free day; if nothing is
 * free, or the week would be too heavy, the last sessions are dropped with a note.
 */
object WeekPlanner {
    private val DAY_NAMES = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    fun adjust(profile: UserProfile, adjustments: WeekAdjustments = WeekAdjustments()): AdjustedWeek {
        val notes = mutableListOf<String>()
        val unavailable = adjustments.unavailableDays.filter { it in 0..6 }.toSet()
        val activities = adjustments.activities.filterKeys { it in 0..6 }.toMutableMap()

        activities.keys.filter { it in unavailable }.forEach {
            activities.remove(it)
            notes += "${DAY_NAMES[it]} is marked unavailable, so the planned activity was removed."
        }

        val open = adjustments.openDays.filter { it in 0..6 && it !in unavailable }.toSet()
        val target = profile.workoutDays.filter { it in 0..6 }.toSet() + open
        val base = WorkoutPlanner.plan(profile.copy(workoutDays = target))
        notes += base.notes

        val blocked = unavailable + activities.keys
        val sessions = base.days.associateBy { it.dayIndex }.toMutableMap()

        val displaced = sessions.keys.filter { it in blocked }.sorted()
        displaced.forEach { from ->
            val session = sessions.remove(from)!!
            val free = (0..6).filter { it !in blocked && it !in sessions }
                .sortedWith(compareBy<Int> { abs(it - from) }.thenByDescending { it })
            val to = free.firstOrNull()
            if (to == null) {
                notes += "No free day for ${session.type.label}, so it was skipped this week."
            } else {
                sessions[to] = session.copy(dayIndex = to)
                notes += "${session.type.label} moved from ${DAY_NAMES[from]} to ${DAY_NAMES[to]}."
            }
        }

        val cap = WorkoutPlanner.maxDays(profile.experience, profile.ageGroup)
        while (sessions.isNotEmpty() && sessions.size + activities.size > cap) {
            val last = sessions.keys.max()
            val dropped = sessions.remove(last)!!
            notes += "Too much for one week with your activities, so ${dropped.type.label} on ${DAY_NAMES[last]} was skipped."
        }

        val days = (0..6).map { WeekDayEntry(it, sessions[it], activities[it]) }
        return AdjustedWeek(days, notes.distinct())
    }
}
