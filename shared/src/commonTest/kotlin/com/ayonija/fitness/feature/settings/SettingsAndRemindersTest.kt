package com.ayonija.fitness.feature.settings

import com.ayonija.fitness.feature.reminders.ReminderPlanner
import com.ayonija.fitness.feature.settings.domain.AppSettings
import com.ayonija.fitness.feature.settings.domain.SettingsCodec
import com.ayonija.fitness.feature.settings.domain.ThemeMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SettingsAndRemindersTest {
    @Test
    fun defaultsHaveNoRemindersAndFollowTheSystemTheme() {
        val s = AppSettings()
        assertEquals(ThemeMode.SYSTEM, s.themeMode)
        assertTrue(ReminderPlanner.plan(s).isEmpty())
    }

    @Test
    fun waterRemindersStayBetweenEightAndNinePm() {
        val times = ReminderPlanner.plan(AppSettings(waterReminders = true, waterIntervalHours = 3)).map { it.hour }
        assertEquals(listOf(8, 11, 14, 17, 20), times)
        assertTrue(times.all { it in 8..21 })
        assertEquals(14, ReminderPlanner.plan(AppSettings(waterReminders = true, waterIntervalHours = 1)).size)
    }

    @Test
    fun reminderIdsAreUniqueSoNothingOverwritesAnother() {
        val plan = ReminderPlanner.plan(AppSettings(waterReminders = true, waterIntervalHours = 2, workoutReminder = true, workoutReminderHour = 18))
        assertEquals(plan.size, plan.map { it.id }.toSet().size)
        assertEquals(1, plan.count { it.id == "workout" })
        assertEquals(18, plan.first { it.id == "workout" }.hour)
    }

    @Test
    fun turningWaterOffKeepsOnlyTheWorkoutReminder() {
        val plan = ReminderPlanner.plan(AppSettings(waterReminders = false, workoutReminder = true))
        assertEquals(listOf("workout"), plan.map { it.id })
    }

    @Test
    fun invalidIntervalCannotLoopForever() {
        assertTrue(ReminderPlanner.plan(AppSettings(waterReminders = true, waterIntervalHours = 0)).size <= 14)
    }

    @Test
    fun settingsRoundTripThroughText() {
        val s = AppSettings(ThemeMode.DARK, true, 3, true, 7)
        assertEquals(s, SettingsCodec.decode(SettingsCodec.encode(s)))
    }

    @Test
    fun badStoredValuesFallBackToDefaults() {
        val s = SettingsCodec.decode(mapOf("theme" to "PINK", "water_interval_hours" to "99", "workout_reminder_hour" to "30", "water_reminders" to "maybe"))
        assertEquals(AppSettings(), s)
    }
}
