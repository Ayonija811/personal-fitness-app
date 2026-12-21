package com.ayonija.fitness.feature.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.workout.domain.ActivityType
import com.ayonija.fitness.feature.workout.domain.ObserveWeekUseCase
import com.ayonija.fitness.feature.workout.domain.PlannedActivity
import com.ayonija.fitness.feature.workout.domain.SaveWeekAdjustmentsUseCase
import com.ayonija.fitness.feature.workout.domain.WeekAdjustments
import com.ayonija.fitness.feature.workout.domain.WeekDayEntry
import com.ayonija.fitness.feature.workout.domain.WeekView
import com.ayonija.fitness.feature.workout.domain.toggleOpenDay
import com.ayonija.fitness.feature.workout.domain.toggleUnavailable
import com.ayonija.fitness.feature.workout.domain.withActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WorkoutUiState(
    val week: WeekView? = null,
    val selectedDay: Int = 0,
    val loaded: Boolean = false,
) {
    val entry: WeekDayEntry? get() = week?.week?.days?.getOrNull(selectedDay)
    val isUnavailable: Boolean get() = week?.adjustments?.unavailableDays?.contains(selectedDay) == true
    val isOpenDay: Boolean get() = week?.adjustments?.openDays?.contains(selectedDay) == true
    val hasChanges: Boolean get() = week?.adjustments != WeekAdjustments()
    val isToday: Boolean get() = week?.todayIndex == selectedDay
}

sealed interface WorkoutEvent {
    data class SelectDay(val day: Int) : WorkoutEvent
    data object ToggleUnavailable : WorkoutEvent
    data object ToggleOpenDay : WorkoutEvent
    data class SetActivity(val type: ActivityType, val minutes: Int) : WorkoutEvent
    data object RemoveActivity : WorkoutEvent
    data object ResetWeek : WorkoutEvent
}

class WorkoutViewModel(
    observeWeek: ObserveWeekUseCase,
    private val saveAdjustments: SaveWeekAdjustmentsUseCase,
) : ViewModel() {
    /** null means "show today". */
    private val selected = MutableStateFlow<Int?>(null)

    val state: StateFlow<WorkoutUiState> = combine(observeWeek(), selected) { week, sel ->
        WorkoutUiState(week, sel ?: week?.todayIndex ?: 0, loaded = true)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WorkoutUiState())

    fun onEvent(event: WorkoutEvent) {
        val current = state.value
        val week = current.week ?: return
        val day = current.selectedDay
        val adj = week.adjustments
        when (event) {
            is WorkoutEvent.SelectDay -> selected.value = event.day
            WorkoutEvent.ToggleUnavailable -> save(week, adj.toggleUnavailable(day))
            WorkoutEvent.ToggleOpenDay -> save(week, adj.toggleOpenDay(day))
            is WorkoutEvent.SetActivity -> save(week, adj.withActivity(day, PlannedActivity(event.type, event.minutes)))
            WorkoutEvent.RemoveActivity -> save(week, adj.withActivity(day, null))
            WorkoutEvent.ResetWeek -> save(week, WeekAdjustments())
        }
    }

    private fun save(week: WeekView, adjustments: WeekAdjustments) {
        viewModelScope.launch { saveAdjustments(week.weekStart, adjustments) }
    }
}
