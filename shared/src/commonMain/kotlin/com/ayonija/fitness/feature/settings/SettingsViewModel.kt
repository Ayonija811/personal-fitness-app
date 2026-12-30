package com.ayonija.fitness.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.settings.domain.AppSettings
import com.ayonija.fitness.feature.settings.domain.SettingsRepository
import com.ayonija.fitness.feature.settings.domain.ThemeMode
import com.ayonija.fitness.feature.settings.domain.UnitSystem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SettingsEvent {
    data class Theme(val mode: ThemeMode) : SettingsEvent
    data class Units(val system: UnitSystem) : SettingsEvent
    data class WaterReminders(val on: Boolean) : SettingsEvent
    data class WaterInterval(val hours: Int) : SettingsEvent
    data class WorkoutReminder(val on: Boolean) : SettingsEvent
    data class WorkoutHour(val hour: Int) : SettingsEvent
}

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {
    val settings: StateFlow<AppSettings> = repository.settings.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    fun onEvent(event: SettingsEvent) {
        viewModelScope.launch {
            repository.update { s ->
                when (event) {
                    is SettingsEvent.Theme -> s.copy(themeMode = event.mode)
                    is SettingsEvent.Units -> s.copy(units = event.system)
                    is SettingsEvent.WaterReminders -> s.copy(waterReminders = event.on)
                    is SettingsEvent.WaterInterval -> s.copy(waterIntervalHours = event.hours)
                    is SettingsEvent.WorkoutReminder -> s.copy(workoutReminder = event.on)
                    is SettingsEvent.WorkoutHour -> s.copy(workoutReminderHour = event.hour)
                }
            }
        }
    }
}
