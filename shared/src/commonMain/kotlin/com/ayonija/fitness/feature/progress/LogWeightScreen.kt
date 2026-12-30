package com.ayonija.fitness.feature.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.core.designsystem.FitMateColors
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.FitTextField
import com.ayonija.fitness.core.designsystem.components.OutlineButton
import com.ayonija.fitness.core.designsystem.components.PrimaryButton
import com.ayonija.fitness.core.designsystem.components.ScreenHeader
import com.ayonija.fitness.feature.progress.domain.LogWeightResult
import com.ayonija.fitness.feature.progress.domain.LogWeightUseCase
import com.ayonija.fitness.feature.settings.domain.SettingsRepository
import com.ayonija.fitness.feature.settings.domain.UnitSystem
import com.ayonija.fitness.feature.settings.domain.Units
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

data class LogWeightUiState(val text: String = "", val error: String? = null, val saved: Boolean = false, val units: UnitSystem = UnitSystem.METRIC)

sealed interface LogWeightEvent {
    data class TextChanged(val text: String) : LogWeightEvent
    data object Save : LogWeightEvent
}

class LogWeightViewModel(private val logWeight: LogWeightUseCase, settings: SettingsRepository) : ViewModel() {
    private val _state = MutableStateFlow(LogWeightUiState())
    val state: StateFlow<LogWeightUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val units = settings.settings.first().units
            _state.update { it.copy(units = units) }
        }
    }

    fun onEvent(event: LogWeightEvent) {
        when (event) {
            is LogWeightEvent.TextChanged -> _state.update { it.copy(text = decimalOnly(event.text), error = null) }
            LogWeightEvent.Save -> viewModelScope.launch {
                val units = _state.value.units
                val kg = _state.value.text.toDoubleOrNull()?.let { Units.displayToKg(it, units) }
                when (val r = logWeight(kg, units)) {
                    LogWeightResult.Success -> _state.update { it.copy(saved = true, error = null) }
                    is LogWeightResult.Invalid -> _state.update { it.copy(error = r.reason) }
                }
            }
        }
    }
}

/** Digits and at most one decimal point, e.g. "72.5". */
internal fun decimalOnly(text: String): String {
    val cleaned = text.filter { it.isDigit() || it == '.' }
    val firstDot = cleaned.indexOf('.')
    val single = if (firstDot < 0) cleaned else cleaned.substring(0, firstDot + 1) + cleaned.substring(firstDot + 1).replace(".", "")
    return single.take(6)
}

@Composable
fun LogWeightScreen(onBack: () -> Unit, viewModel: LogWeightViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) { if (state.saved) onBack() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        ScreenHeader("Log Weight", onBack = onBack)
        FitTextField(state.text, { viewModel.onEvent(LogWeightEvent.TextChanged(it)) }, "Today's weight (${Units.weightUnit(state.units)})", "⚖️")
        FitCard {
            Text(
                "Best measured in the morning, before eating. One entry per day; saving again today replaces it. Your calorie targets use your latest weight.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        state.error?.let { Text(it, color = FitMateColors.Error, style = MaterialTheme.typography.bodyMedium) }
        PrimaryButton("Save", { viewModel.onEvent(LogWeightEvent.Save) }, enabled = state.text.isNotBlank())
        OutlineButton("Cancel", onBack)
    }
}
