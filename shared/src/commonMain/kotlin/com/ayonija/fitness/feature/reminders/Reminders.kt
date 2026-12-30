package com.ayonija.fitness.feature.reminders

import com.ayonija.fitness.feature.settings.domain.AppSettings

/** One notification that repeats every day at [hour]:[minute] (phone local time). */
data class Reminder(val id: String, val hour: Int, val minute: Int, val title: String, val message: String)

object ReminderPlanner {
    const val WATER_FIRST_HOUR = 8
    const val WATER_LAST_HOUR = 21

    /** Turns the saved settings into the exact list of daily notifications. */
    fun plan(settings: AppSettings): List<Reminder> = buildList {
        if (settings.waterReminders) {
            val step = settings.waterIntervalHours.coerceAtLeast(1)
            var hour = WATER_FIRST_HOUR
            while (hour <= WATER_LAST_HOUR) {
                add(Reminder("water_$hour", hour, 0, "💧 Time for water", "A glass of water keeps you on track today."))
                hour += step
            }
        }
        if (settings.workoutReminder) {
            add(Reminder("workout", settings.workoutReminderHour, 0, "🏋️ Workout time", "Your session for today is ready in FitMate."))
        }
    }
}

/**
 * Platform side of reminders. [schedule] replaces every FitMate reminder with exactly [reminders]
 * (an empty list turns them all off). It is safe to call again and again with the same list.
 */
interface ReminderScheduler {
    fun schedule(reminders: List<Reminder>)

    /** Asks the user for notification permission if the platform needs it. */
    fun requestPermission()
}

expect fun createReminderScheduler(): ReminderScheduler
