package com.ayonija.fitness.feature.nutrition

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.nutrition.domain.DeleteMealUseCase
import com.ayonija.fitness.feature.nutrition.domain.MealType
import com.ayonija.fitness.feature.nutrition.domain.ObserveNutritionPlanUseCase
import com.ayonija.fitness.feature.nutrition.domain.ObserveTodayDiaryUseCase
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MealEntryUi(val id: Long, val emoji: String, val name: String, val servingsLabel: String, val kcal: Int)
data class MealSectionUi(val mealType: MealType, val kcal: Int, val entries: List<MealEntryUi>)

data class NutritionUiState(
    val goals: NutritionGoals = NutritionGoals(),
    val eatenKcal: Int = 0,
    val proteinG: Int = 0,
    val carbsG: Int = 0,
    val fatG: Int = 0,
    val sections: List<MealSectionUi> = MealType.entries.map { MealSectionUi(it, 0, emptyList()) },
)

sealed interface NutritionEvent {
    data class Delete(val id: Long) : NutritionEvent
}

class NutritionViewModel(
    observePlan: ObserveNutritionPlanUseCase,
    observeDiary: ObserveTodayDiaryUseCase,
    private val deleteMeal: DeleteMealUseCase,
) : ViewModel() {
    val state: StateFlow<NutritionUiState> = combine(observePlan(), observeDiary()) { plan, diary ->
        val goals = plan?.active?.let { NutritionGoals(it.kcal, it.proteinG, it.carbsG, it.fatG) } ?: NutritionGoals()
        NutritionUiState(
            goals = goals,
            eatenKcal = diary.totals.kcal.roundToInt(),
            proteinG = diary.totals.proteinG.roundToInt(),
            carbsG = diary.totals.carbsG.roundToInt(),
            fatG = diary.totals.fatG.roundToInt(),
            sections = diary.sections.map { section ->
                MealSectionUi(
                    mealType = section.mealType,
                    kcal = section.kcal.roundToInt(),
                    entries = section.entries.map {
                        MealEntryUi(it.id, it.emoji, it.foodName, formatServings(it.servings), it.totals.kcal.roundToInt())
                    },
                )
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NutritionUiState())

    fun onEvent(event: NutritionEvent) {
        when (event) {
            is NutritionEvent.Delete -> viewModelScope.launch { deleteMeal(event.id) }
        }
    }
}

/** 1.0 -> "1", 1.5 -> "1.5". */
internal fun formatServings(servings: Double): String =
    if (servings % 1.0 == 0.0) servings.toInt().toString() else servings.toString()
