package com.ayonija.fitness.feature.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.history.domain.HistoryView
import com.ayonija.fitness.feature.history.domain.ObserveHistoryUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class ProgressViewModel(observeHistory: ObserveHistoryUseCase) : ViewModel() {
    val history: StateFlow<HistoryView?> = observeHistory().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
