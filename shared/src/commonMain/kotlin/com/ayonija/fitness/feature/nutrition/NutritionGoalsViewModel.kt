package com.ayonija.fitness.feature.nutrition

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.nutrition.domain.NutritionTargets
import com.ayonija.fitness.feature.nutrition.domain.ObserveNutritionPlanUseCase
import com.ayonija.fitness.feature.nutrition.domain.SaveGoalsResult
import com.ayonija.fitness.feature.nutrition.domain.SaveNutritionGoalsUseCase
import com.ayonija.fitness.feature.nutrition.domain.UseRecommendedGoalsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GoalsUiState(
    val goals: NutritionGoals = NutritionGoals(),
    val recommended: NutritionGoals? = null,
    val isCustom: Boolean = false,
    val notes: List<String> = emptyList(),
    val error: String? = null,
)

sealed interface GoalsEvent {
    data class Save(val goals: NutritionGoals) : GoalsEvent
    data object UseRecommended : GoalsEvent
}

class NutritionGoalsViewModel(
    observePlan: ObserveNutritionPlanUseCase,
    private val saveGoals: SaveNutritionGoalsUseCase,
    private val useRecommended: UseRecommendedGoalsUseCase,
) : ViewModel() {
    private val error = MutableStateFlow<String?>(null)

    val state: StateFlow<GoalsUiState> = combine(observePlan(), error) { plan, err ->
        if (plan == null) {
            GoalsUiState(error = err)
        } else {
            GoalsUiState(
                goals = plan.active.toUi(),
                recommended = plan.recommendation.targets.toUi(),
                isCustom = plan.isCustom,
                notes = plan.recommendation.notes,
                error = err,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GoalsUiState())

    fun onEvent(event: GoalsEvent) {
        when (event) {
            is GoalsEvent.Save -> viewModelScope.launch {
                val g = event.goals
                when (val result = saveGoals(NutritionTargets(g.kcal, g.protein, g.carbs, g.fat))) {
                    SaveGoalsResult.Success -> error.update { null }
                    is SaveGoalsResult.Invalid -> error.update { result.reason }
                }
            }
            GoalsEvent.UseRecommended -> viewModelScope.launch { useRecommended(); error.update { null } }
        }
    }
}

private fun NutritionTargets.toUi() = NutritionGoals(kcal = kcal, protein = proteinG, carbs = carbsG, fat = fatG)
