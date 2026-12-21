package com.ayonija.fitness.feature.workout.domain

import com.ayonija.fitness.feature.profile.domain.ProfileRepository
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime

/** Everything the Workout tab needs for the current week. */
data class WeekView(
    val weekStart: String,
    val todayIndex: Int,
    val adjustments: WeekAdjustments,
    val week: AdjustedWeek,
    val weightKg: Double,
)

internal fun todayOf(nowMillis: Long, zone: TimeZone): LocalDate =
    Instant.fromEpochMilliseconds(nowMillis).toLocalDateTime(zone).date

/** 0 = Monday. */
internal fun dayIndexOf(date: LocalDate): Int = date.dayOfWeek.ordinal

internal fun mondayOf(date: LocalDate): LocalDate = date.minus(dayIndexOf(date), DateTimeUnit.DAY)

class ObserveWeekUseCase(
    private val profiles: ProfileRepository,
    private val weeks: WeekRepository,
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    private val zone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) {
    /** Emits null until the profile exists. */
    operator fun invoke(): Flow<WeekView?> {
        val today = todayOf(nowMillis(), zone())
        val weekStart = mondayOf(today).toString()
        return combine(profiles.profile, weeks.observe(weekStart)) { profile, adjustments ->
            profile?.let { WeekView(weekStart, dayIndexOf(today), adjustments, WeekPlanner.adjust(it, adjustments), it.weightKg) }
        }
    }
}

class SaveWeekAdjustmentsUseCase(private val weeks: WeekRepository) {
    suspend operator fun invoke(weekStart: String, adjustments: WeekAdjustments) {
        if (adjustments == WeekAdjustments()) weeks.clear(weekStart) else weeks.save(weekStart, adjustments)
    }
}

// --- Pure edits to a week's adjustments. Each day can be only one thing: unavailable, an activity, or an extra gym day. ---

fun WeekAdjustments.toggleUnavailable(day: Int): WeekAdjustments =
    if (day in unavailableDays) copy(unavailableDays = unavailableDays - day)
    else copy(unavailableDays = unavailableDays + day, activities = activities - day, openDays = openDays - day)

fun WeekAdjustments.toggleOpenDay(day: Int): WeekAdjustments =
    if (day in openDays) copy(openDays = openDays - day)
    else copy(openDays = openDays + day, unavailableDays = unavailableDays - day)

fun WeekAdjustments.withActivity(day: Int, activity: PlannedActivity?): WeekAdjustments =
    if (activity == null) copy(activities = activities - day)
    else copy(activities = activities + (day to activity), unavailableDays = unavailableDays - day)
