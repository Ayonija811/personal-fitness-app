package com.ayonija.fitness.feature.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.history.domain.Intensity
import com.ayonija.fitness.feature.history.domain.LogActivityUseCase
import com.ayonija.fitness.feature.history.domain.LogResult
import com.ayonija.fitness.feature.workout.domain.ActivityType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

val LOG_DURATIONS = listOf(15, 30, 45, 60, 90)

data class LogActivityUiState(
    val typeIndex: Int = 0,
    val durationIndex: Int = 1,
    val intensityIndex: Int = 1,
    val error: String? = null,
    val saved: Boolean = false,
)

sealed interface LogActivityEvent {
    data class TypeChanged(val index: Int) : LogActivityEvent
    data class DurationChanged(val index: Int) : LogActivityEvent
    data class IntensityChanged(val index: Int) : LogActivityEvent
    data object Save : LogActivityEvent
}

class LogActivityViewModel(private val logActivity: LogActivityUseCase) : ViewModel() {
    private val _state = MutableStateFlow(LogActivityUiState())
    val state: StateFlow<LogActivityUiState> = _state.asStateFlow()

    fun onEvent(event: LogActivityEvent) {
        when (event) {
            is LogActivityEvent.TypeChanged -> _state.update { it.copy(typeIndex = event.index) }
            is LogActivityEvent.DurationChanged -> _state.update { it.copy(durationIndex = event.index) }
            is LogActivityEvent.IntensityChanged -> _state.update { it.copy(intensityIndex = event.index) }
            LogActivityEvent.Save -> viewModelScope.launch {
                val s = _state.value
                when (val r = logActivity(ActivityType.entries[s.typeIndex], LOG_DURATIONS[s.durationIndex], Intensity.entries[s.intensityIndex])) {
                    LogResult.Success -> _state.update { it.copy(saved = true, error = null) }
                    is LogResult.Invalid -> _state.update { it.copy(error = r.reason) }
                    LogResult.AlreadyLogged -> {}
                }
            }
        }
    }
}
