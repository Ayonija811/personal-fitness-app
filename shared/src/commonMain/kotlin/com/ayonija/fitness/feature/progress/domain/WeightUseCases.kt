package com.ayonija.fitness.feature.progress.domain

import com.ayonija.fitness.feature.profile.domain.ProfileRepository
import com.ayonija.fitness.feature.profile.domain.ProfileValidator
import com.ayonija.fitness.feature.settings.domain.UnitSystem
import com.ayonija.fitness.feature.settings.domain.Units
import kotlin.math.abs
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime

sealed interface LogWeightResult {
    data object Success : LogWeightResult
    data class Invalid(val reason: String) : LogWeightResult
}

private fun today(nowMillis: Long, zone: TimeZone): LocalDate = Instant.fromEpochMilliseconds(nowMillis).toLocalDateTime(zone).date

/**
 * Saves today's weigh-in. The profile weight follows it, so calorie targets always use your latest weight.
 */
class LogWeightUseCase(
    private val repository: WeightRepository,
    private val profiles: ProfileRepository,
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    private val zone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) {
    /** [kg] is always kilograms; [units] only decides how an error message is worded. */
    suspend operator fun invoke(kg: Double?, units: UnitSystem = UnitSystem.METRIC): LogWeightResult {
        val min = ProfileValidator.MIN_WEIGHT_KG
        val max = ProfileValidator.MAX_WEIGHT_KG
        if (kg == null || kg.isNaN() || kg < min || kg > max) {
            return LogWeightResult.Invalid("Weight must be between ${Units.formatNumber(Units.kgToDisplay(min, units)).removeSuffix(".0")} and ${Units.formatWeight(max, units).replace(Regex("""\.0(?= )"""), "")}")
        }
        val rounded = kotlin.math.round(kg * 10) / 10.0
        repository.save(WeightEntry(today(nowMillis(), zone()), rounded))
        profiles.profile.first()?.let { profiles.save(it.copy(weightKg = rounded)) }
        return LogWeightResult.Success
    }
}

object WeightCalculator {
    fun summary(entries: List<WeightEntry>, profileWeightKg: Double, targetKg: Double, today: LocalDate, range: WeightRange): WeightSummary {
        val sorted = entries.sortedBy { it.date }
        val current = sorted.lastOrNull()?.kg ?: profileWeightKg
        val start = sorted.firstOrNull()?.kg ?: profileWeightKg
        val from = today.minus(range.days, DateTimeUnit.DAY)
        val inRange = sorted.filter { it.date >= from && it.date <= today }
        val change = if (inRange.size >= 2) inRange.last().kg - inRange.first().kg else null
        val good = change?.takeIf { abs(it) >= 0.05 }?.let { abs(targetKg - inRange.last().kg) < abs(targetKg - inRange.first().kg) }
        val total = start - targetKg
        val progress = when {
            abs(total) < 0.1 -> if (abs(current - targetKg) < 0.5) 1f else 0f
            else -> ((start - current) / total).toFloat().coerceIn(0f, 1f)
        }
        return WeightSummary(
            currentKg = current,
            changeKg = change,
            changeIsGood = good,
            points = inRange.map { it.kg.toFloat() },
            targetKg = targetKg,
            goalProgress = progress,
            loggedToday = sorted.any { it.date == today },
        )
    }
}

class ObserveWeightSummaryUseCase(
    private val repository: WeightRepository,
    private val profiles: ProfileRepository,
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    private val zone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) {
    /** Emits null until a profile exists. */
    operator fun invoke(range: WeightRange): Flow<WeightSummary?> = combine(repository.entries, profiles.profile) { entries, profile ->
        profile?.let { WeightCalculator.summary(entries, it.weightKg, it.targetWeightKg, today(nowMillis(), zone()), range) }
    }
}
