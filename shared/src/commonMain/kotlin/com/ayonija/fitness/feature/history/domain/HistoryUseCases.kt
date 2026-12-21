package com.ayonija.fitness.feature.history.domain

import com.ayonija.fitness.feature.profile.domain.ProfileRepository
import com.ayonija.fitness.feature.workout.domain.ActivityType
import com.ayonija.fitness.feature.workout.domain.PlannedActivity
import com.ayonija.fitness.feature.workout.domain.SessionResult
import kotlin.math.roundToInt
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

sealed interface LogResult {
    data object Success : LogResult
    data class Invalid(val reason: String) : LogResult
    data object AlreadyLogged : LogResult
}

object LogRules {
    const val MIN_MINUTES = 5
    const val MAX_MINUTES = 300
    const val DEFAULT_WEEKLY_TARGET = 3
}

private class Now(private val nowMillis: () -> Long, private val zone: () -> TimeZone) {
    val millis: Long get() = nowMillis()
    val date: LocalDate get() = Instant.fromEpochMilliseconds(nowMillis()).toLocalDateTime(zone()).date
}

/** Called when a gym session ends. Saves what was actually done. */
class LogSessionUseCase(
    private val repository: HistoryRepository,
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    private val zone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) {
    private val now = Now(nowMillis, zone)

    suspend operator fun invoke(title: String, result: SessionResult) {
        if (result.setsDone == 0) return // nothing was done, so it does not count as a workout
        repository.add(
            WorkoutLogEntry(0, now.date, now.millis, LogKind.GYM, title.ifBlank { "Gym workout" }, "🏋️", result.minutes, result.kcal, result.setsDone, result.totalSets),
        )
    }
}

class LogActivityUseCase(
    private val repository: HistoryRepository,
    private val profiles: ProfileRepository,
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    private val zone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) {
    private val now = Now(nowMillis, zone)

    suspend operator fun invoke(type: ActivityType, minutes: Int, intensity: Intensity, weightKg: Double? = null): LogResult {
        if (minutes < LogRules.MIN_MINUTES) return LogResult.Invalid("Activity must be at least ${LogRules.MIN_MINUTES} minutes")
        if (minutes > LogRules.MAX_MINUTES) return LogResult.Invalid("That is longer than ${LogRules.MAX_MINUTES / 60} hours. Please check the duration")
        val weight = weightKg ?: profiles.profile.firstOrNull()?.weightKg ?: 60.0
        val kcal = (PlannedActivity(type, minutes).estimatedKcal(weight) * intensity.factor).roundToInt()
        repository.add(
            WorkoutLogEntry(0, now.date, now.millis, LogKind.ACTIVITY, "${type.label} (${intensity.label})", type.emoji, minutes, kcal),
        )
        return LogResult.Success
    }
}

/** "Mark today as gym day": one tap check-in when you trained without using the app's timer. */
class MarkGymDayUseCase(
    private val repository: HistoryRepository,
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    private val zone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) {
    private val now = Now(nowMillis, zone)

    suspend operator fun invoke(): LogResult {
        val today = now.date
        val existing = repository.entries.firstOrNull().orEmpty()
        if (existing.any { it.date == today && it.kind == LogKind.GYM }) return LogResult.AlreadyLogged
        repository.add(WorkoutLogEntry(0, today, now.millis, LogKind.GYM, "Gym visit", "🏋️", 0, 0))
        return LogResult.Success
    }
}

class DeleteLogUseCase(private val repository: HistoryRepository) {
    suspend operator fun invoke(id: Long) = repository.delete(id)
}

class ObserveHistoryUseCase(
    private val repository: HistoryRepository,
    private val profiles: ProfileRepository,
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    private val zone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) {
    private val now = Now(nowMillis, zone)

    operator fun invoke(): Flow<HistoryView> = combine(repository.entries, profiles.profile) { entries, profile ->
        val today = now.date
        val target = (profile?.workoutDays?.size ?: LogRules.DEFAULT_WEEKLY_TARGET).coerceAtLeast(1)
        HistoryView(
            stats = HistoryStatsCalculator.stats(entries, today, target),
            calendar = HistoryStatsCalculator.calendar(entries, today),
            recent = entries.sortedWith(compareByDescending<WorkoutLogEntry> { it.epochMillis }.thenByDescending { it.id }).take(10),
            gymMarkedToday = entries.any { it.date == today && it.kind == LogKind.GYM },
        )
    }
}
