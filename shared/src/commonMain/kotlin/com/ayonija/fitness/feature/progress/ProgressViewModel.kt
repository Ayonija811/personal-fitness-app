package com.ayonija.fitness.feature.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.history.domain.HistoryView
import com.ayonija.fitness.feature.history.domain.ObserveHistoryUseCase
import com.ayonija.fitness.feature.progress.domain.ObserveWeightSummaryUseCase
import com.ayonija.fitness.feature.progress.domain.WeightRange
import com.ayonija.fitness.feature.progress.domain.WeightSummary
import com.ayonija.fitness.feature.settings.domain.SettingsRepository
import com.ayonija.fitness.feature.settings.domain.UnitSystem
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

class ProgressViewModel(observeHistory: ObserveHistoryUseCase, observeWeight: ObserveWeightSummaryUseCase, settings: SettingsRepository) : ViewModel() {
    val units: StateFlow<UnitSystem> = settings.settings.map { it.units }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UnitSystem.METRIC)

    val history: StateFlow<HistoryView?> = observeHistory().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _range = MutableStateFlow(WeightRange.MONTH)
    val range: StateFlow<WeightRange> = _range.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val weight: StateFlow<WeightSummary?> = _range.flatMapLatest { observeWeight(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setRange(range: WeightRange) { _range.value = range }
}
