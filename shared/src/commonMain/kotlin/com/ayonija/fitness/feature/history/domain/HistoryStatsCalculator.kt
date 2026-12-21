package com.ayonija.fitness.feature.history.domain

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/** Pure date math for the Progress and Attendance screens. */
object HistoryStatsCalculator {
    /** A streak survives rest days: you must train at least once every 3 days (e.g. Mon, Wed, Fri, Mon). */
    const val MAX_GAP_DAYS = 3

    private val MONTHS = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")

    fun stats(entries: List<WorkoutLogEntry>, today: LocalDate, weeklyTarget: Int): HistoryStats {
        val active = entries.map { it.date }.toSet()
        val monday = today.minus(today.dayOfWeek.ordinal, DateTimeUnit.DAY)
        val sunday = monday.plus(6, DateTimeUnit.DAY)
        val month = daysInMonth(today)
        return HistoryStats(
            streakDays = streak(active, today),
            thisWeekDays = active.count { it >= monday && it <= sunday },
            weeklyTarget = weeklyTarget,
            thisMonthDays = active.count { it.year == today.year && it.month == today.month },
            monthTarget = (weeklyTarget * month / 7.0).let { kotlin.math.round(it).toInt() }.coerceAtLeast(1),
        )
    }

    fun streak(active: Set<LocalDate>, today: LocalDate): Int {
        val days = active.filter { it <= today }.map { it.toEpochDays().toLong() }.sortedDescending()
        if (days.isEmpty()) return 0
        val todayEpoch = today.toEpochDays().toLong()
        if (todayEpoch - days.first() > MAX_GAP_DAYS) return 0
        var count = 1
        for (i in 1 until days.size) {
            if (days[i - 1] - days[i] <= MAX_GAP_DAYS) count++ else break
        }
        return count
    }

    fun calendar(entries: List<WorkoutLogEntry>, today: LocalDate): MonthCalendar {
        val inMonth = entries.filter { it.date.year == today.year && it.date.month == today.month }
        val gym = inMonth.filter { it.kind == LogKind.GYM }.map { it.date.day }.toSet()
        val other = inMonth.filter { it.kind == LogKind.ACTIVITY }.map { it.date.day }.toSet() - gym
        val first = LocalDate(today.year, today.month, 1)
        return MonthCalendar(
            title = "${MONTHS[today.month.ordinal]} ${today.year}",
            daysInMonth = daysInMonth(today),
            firstOffset = first.dayOfWeek.ordinal,
            todayDay = today.day,
            gymDays = gym,
            activityDays = other,
        )
    }

    fun daysInMonth(date: LocalDate): Int {
        val first = LocalDate(date.year, date.month, 1)
        return (first.plus(1, DateTimeUnit.MONTH).toEpochDays() - first.toEpochDays()).toInt()
    }
}
