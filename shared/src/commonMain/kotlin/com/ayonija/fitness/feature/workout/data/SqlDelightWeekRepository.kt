package com.ayonija.fitness.feature.workout.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.workout.domain.ActivityType
import com.ayonija.fitness.feature.workout.domain.PlannedActivity
import com.ayonija.fitness.feature.workout.domain.WeekAdjustments
import com.ayonija.fitness.feature.workout.domain.WeekRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SqlDelightWeekRepository(database: FitMateDatabase) : WeekRepository {
    private val queries = database.weekAdjustmentQueries

    override fun observe(weekStart: String): Flow<WeekAdjustments> =
        queries.selectWeek(weekStart).asFlow().mapToOneOrNull(Dispatchers.Default).map { row ->
            if (row == null) WeekAdjustments()
            else WeekAdjustments(decodeDays(row.unavailable), decodeActivities(row.activities), decodeDays(row.openDays))
        }

    override suspend fun save(weekStart: String, adjustments: WeekAdjustments) {
        withContext(Dispatchers.Default) {
            queries.upsertWeek(
                weekStart,
                encodeDays(adjustments.unavailableDays),
                encodeActivities(adjustments.activities),
                encodeDays(adjustments.openDays),
            )
        }
    }

    override suspend fun clear(weekStart: String) {
        withContext(Dispatchers.Default) { queries.deleteWeek(weekStart) }
    }
}

internal fun encodeDays(days: Set<Int>): String = days.sorted().joinToString(",")

internal fun decodeDays(text: String): Set<Int> =
    text.split(',').mapNotNull { it.trim().toIntOrNull() }.filter { it in 0..6 }.toSet()

internal fun encodeActivities(activities: Map<Int, PlannedActivity>): String =
    activities.entries.sortedBy { it.key }.joinToString(";") { (day, a) -> "$day:${a.type.name}:${a.minutes}" }

/** Skips anything unreadable instead of crashing, so a bad row can never break the app. */
internal fun decodeActivities(text: String): Map<Int, PlannedActivity> = buildMap {
    text.split(';').forEach { part ->
        val f = part.split(':')
        val day = f.getOrNull(0)?.toIntOrNull()
        val type = ActivityType.entries.firstOrNull { it.name == f.getOrNull(1) }
        val minutes = f.getOrNull(2)?.toIntOrNull()
        if (day != null && day in 0..6 && type != null && minutes != null && minutes > 0) put(day, PlannedActivity(type, minutes))
    }
}
