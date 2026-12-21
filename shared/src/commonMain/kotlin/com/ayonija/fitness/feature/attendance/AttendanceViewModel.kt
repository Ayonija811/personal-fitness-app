package com.ayonija.fitness.feature.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.history.domain.DeleteLogUseCase
import com.ayonija.fitness.feature.history.domain.HistoryView
import com.ayonija.fitness.feature.history.domain.LogResult
import com.ayonija.fitness.feature.history.domain.MarkGymDayUseCase
import com.ayonija.fitness.feature.history.domain.ObserveHistoryUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AttendanceUiState(val history: HistoryView? = null, val message: String? = null)

sealed interface AttendanceEvent {
    data object MarkToday : AttendanceEvent
    data class Delete(val id: Long) : AttendanceEvent
    data object DismissMessage : AttendanceEvent
}

class AttendanceViewModel(
    observeHistory: ObserveHistoryUseCase,
    private val markGymDay: MarkGymDayUseCase,
    private val deleteLog: DeleteLogUseCase,
) : ViewModel() {
    private val message = MutableStateFlow<String?>(null)

    val state: StateFlow<AttendanceUiState> = combine(observeHistory(), message) { h, m -> AttendanceUiState(h, m) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AttendanceUiState())

    fun onEvent(event: AttendanceEvent) {
        when (event) {
            AttendanceEvent.MarkToday -> viewModelScope.launch {
                message.update { if (markGymDay() == LogResult.AlreadyLogged) "Today is already marked as a gym day." else null }
            }
            is AttendanceEvent.Delete -> viewModelScope.launch { deleteLog(event.id) }
            AttendanceEvent.DismissMessage -> message.value = null
        }
    }
}
