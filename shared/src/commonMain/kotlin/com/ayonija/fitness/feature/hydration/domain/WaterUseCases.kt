package com.ayonija.fitness.feature.hydration.domain

import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

sealed interface AddWaterResult {
    data object Success : AddWaterResult
    data class Invalid(val reason: String) : AddWaterResult
}

/** Validates the amount, then saves it. Business rules live here, not in the UI. */
class AddWaterUseCase(private val repository: WaterRepository) {
    suspend operator fun invoke(amountMl: Int): AddWaterResult {
        if (amountMl < WaterRules.MIN_ENTRY_ML) return AddWaterResult.Invalid("Enter an amount above 0 ml")
        if (amountMl > WaterRules.MAX_ENTRY_ML) return AddWaterResult.Invalid("That is a lot at once. Max is ${WaterRules.MAX_ENTRY_ML} ml")
        repository.add(amountMl)
        return AddWaterResult.Success
    }
}

/** Today's entries, newest first. Clock and time zone are injectable so tests are deterministic. */
class ObserveTodayWaterUseCase(
    private val repository: WaterRepository,
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    private val zone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) {
    operator fun invoke(): Flow<List<WaterEntry>> = repository.entries.map { all ->
        val tz = zone()
        val today = Instant.fromEpochMilliseconds(nowMillis()).toLocalDateTime(tz).date
        all.filter { Instant.fromEpochMilliseconds(it.epochMillis).toLocalDateTime(tz).date == today }
            .sortedByDescending { it.epochMillis }
    }
}
