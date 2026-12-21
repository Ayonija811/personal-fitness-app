package com.ayonija.fitness.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.hydration.domain.AddWaterUseCase
import com.ayonija.fitness.feature.hydration.domain.ObserveTodayWaterUseCase
import com.ayonija.fitness.feature.hydration.domain.WaterRules
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(val waterMl: Int = 0, val waterGoalMl: Int = WaterRules.DEFAULT_GOAL_ML)

sealed interface HomeEvent {
    data class AddWater(val ml: Int) : HomeEvent
}

class HomeViewModel(
    observeToday: ObserveTodayWaterUseCase,
    private val addWater: AddWaterUseCase,
) : ViewModel() {
    val state: StateFlow<HomeUiState> = observeToday()
        .map { HomeUiState(waterMl = it.sumOf { entry -> entry.amountMl }) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.AddWater -> viewModelScope.launch { addWater(event.ml) }
        }
    }
}
