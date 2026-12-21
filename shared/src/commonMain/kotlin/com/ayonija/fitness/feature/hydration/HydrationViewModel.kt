package com.ayonija.fitness.feature.hydration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.hydration.domain.AddWaterResult
import com.ayonija.fitness.feature.hydration.domain.AddWaterUseCase
import com.ayonija.fitness.feature.hydration.domain.ObserveTodayWaterUseCase
import com.ayonija.fitness.feature.hydration.domain.WaterEntry
import com.ayonija.fitness.feature.hydration.domain.WaterRules
import kotlin.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class HistoryItem(val id: Long, val timeLabel: String, val amountMl: Int)

data class HydrationUiState(
    val intakeMl: Int = 0,
    val goalMl: Int = WaterRules.DEFAULT_GOAL_ML,
    val history: List<HistoryItem> = emptyList(),
    val selectedAmountMl: Int = 250,
    val customInput: String = "",
    val error: String? = null,
) {
    val progress: Float get() = (intakeMl.toFloat() / goalMl).coerceIn(0f, 1f)
    val goalReached: Boolean get() = intakeMl >= goalMl
}

/** Everything the user can do on the Hydration screen. */
sealed interface HydrationEvent {
    data class SelectAmount(val ml: Int) : HydrationEvent
    data object AddSelected : HydrationEvent
    data class CustomChanged(val text: String) : HydrationEvent
    data object AddCustom : HydrationEvent
}

class HydrationViewModel(
    observeToday: ObserveTodayWaterUseCase,
    private val addWater: AddWaterUseCase,
) : ViewModel() {

    /** Input that only exists in the UI (selection, text field, error). Data comes from the repository. */
    private data class Input(val selected: Int = 250, val custom: String = "", val error: String? = null)

    private val input = MutableStateFlow(Input())

    val state: StateFlow<HydrationUiState> = combine(observeToday(), input) { entries, inp ->
        HydrationUiState(
            intakeMl = entries.sumOf { it.amountMl },
            history = entries.map { it.toHistoryItem() },
            selectedAmountMl = inp.selected,
            customInput = inp.custom,
            error = inp.error,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HydrationUiState())

    fun onEvent(event: HydrationEvent) {
        when (event) {
            is HydrationEvent.SelectAmount -> input.update { it.copy(selected = event.ml, error = null) }
            HydrationEvent.AddSelected -> add(input.value.selected)
            is HydrationEvent.CustomChanged -> input.update { it.copy(custom = event.text.filter(Char::isDigit).take(4), error = null) }
            HydrationEvent.AddCustom -> add(input.value.custom.toIntOrNull() ?: 0, clearCustom = true)
        }
    }

    private fun add(amountMl: Int, clearCustom: Boolean = false) {
        viewModelScope.launch {
            when (val result = addWater(amountMl)) {
                AddWaterResult.Success -> input.update { it.copy(error = null, custom = if (clearCustom) "" else it.custom) }
                is AddWaterResult.Invalid -> input.update { it.copy(error = result.reason) }
            }
        }
    }
}

private fun WaterEntry.toHistoryItem() = HistoryItem(id, formatTime(epochMillis), amountMl)

internal fun formatTime(epochMillis: Long, zone: TimeZone = TimeZone.currentSystemDefault()): String {
    val t = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(zone)
    val hour12 = if (t.hour % 12 == 0) 12 else t.hour % 12
    return "$hour12:${t.minute.toString().padStart(2, '0')} ${if (t.hour < 12) "AM" else "PM"}"
}
