package com.ayonija.fitness.feature.settings.domain

import kotlinx.coroutines.flow.Flow

enum class ThemeMode(val label: String) { SYSTEM("System"), LIGHT("Light"), DARK("Dark") }

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val waterReminders: Boolean = false,
    /** Hours between water reminders, between 08:00 and 21:00. */
    val waterIntervalHours: Int = 2,
    val workoutReminder: Boolean = false,
    /** Hour of day (0-23) for the daily workout reminder. */
    val workoutReminderHour: Int = 18,
    val units: UnitSystem = UnitSystem.METRIC,
) {
    companion object {
        val WATER_INTERVALS = listOf(1, 2, 3, 4)
        val WORKOUT_HOURS = listOf(6, 7, 8, 17, 18, 19, 20)
    }
}

interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun update(transform: (AppSettings) -> AppSettings)
}

/** Reads and writes [AppSettings] as plain text pairs. Bad or missing values give the defaults. */
object SettingsCodec {
    const val THEME = "theme"
    const val UNITS = "units"
    const val WATER_ON = "water_reminders"
    const val WATER_INTERVAL = "water_interval_hours"
    const val WORKOUT_ON = "workout_reminder"
    const val WORKOUT_HOUR = "workout_reminder_hour"

    fun decode(map: Map<String, String>): AppSettings {
        val d = AppSettings()
        return AppSettings(
            themeMode = ThemeMode.entries.firstOrNull { it.name == map[THEME] } ?: d.themeMode,
            units = UnitSystem.entries.firstOrNull { it.name == map[UNITS] } ?: d.units,
            waterReminders = map[WATER_ON]?.toBooleanStrictOrNull() ?: d.waterReminders,
            waterIntervalHours = map[WATER_INTERVAL]?.toIntOrNull()?.takeIf { it in AppSettings.WATER_INTERVALS } ?: d.waterIntervalHours,
            workoutReminder = map[WORKOUT_ON]?.toBooleanStrictOrNull() ?: d.workoutReminder,
            workoutReminderHour = map[WORKOUT_HOUR]?.toIntOrNull()?.takeIf { it in 0..23 } ?: d.workoutReminderHour,
        )
    }

    fun encode(s: AppSettings): Map<String, String> = mapOf(
        THEME to s.themeMode.name,
        UNITS to s.units.name,
        WATER_ON to s.waterReminders.toString(),
        WATER_INTERVAL to s.waterIntervalHours.toString(),
        WORKOUT_ON to s.workoutReminder.toString(),
        WORKOUT_HOUR to s.workoutReminderHour.toString(),
    )
}
