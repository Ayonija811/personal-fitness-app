package com.ayonija.fitness.feature.history.domain

import kotlinx.datetime.LocalDate

enum class LogKind { GYM, ACTIVITY }

enum class Intensity(val label: String, val factor: Double) {
    LIGHT("Light", 0.85),
    MODERATE("Moderate", 1.0),
    HIGH("High", 1.2),
}

data class WorkoutLogEntry(
    val id: Long,
    val date: LocalDate,
    val epochMillis: Long,
    val kind: LogKind,
    val name: String,
    val emoji: String,
    val minutes: Int,
    val kcal: Int,
    val setsDone: Int = 0,
    val totalSets: Int = 0,
)

data class HistoryStats(
    val streakDays: Int,
    val thisWeekDays: Int,
    val weeklyTarget: Int,
    val thisMonthDays: Int,
    val monthTarget: Int,
)

data class MonthCalendar(
    val title: String,
    val daysInMonth: Int,
    /** Empty cells before day 1, Monday-first. */
    val firstOffset: Int,
    val todayDay: Int,
    val gymDays: Set<Int>,
    val activityDays: Set<Int>,
)

data class HistoryView(
    val stats: HistoryStats,
    val calendar: MonthCalendar,
    val recent: List<WorkoutLogEntry>,
    val gymMarkedToday: Boolean,
)
