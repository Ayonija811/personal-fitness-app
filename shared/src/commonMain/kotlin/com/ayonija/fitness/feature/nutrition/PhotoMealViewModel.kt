package com.ayonija.fitness.feature.nutrition

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.nutrition.domain.AddMealUseCase
import com.ayonija.fitness.feature.nutrition.domain.FoodCatalog
import com.ayonija.fitness.feature.nutrition.domain.FoodItem
import com.ayonija.fitness.feature.nutrition.domain.MealType
import com.ayonija.fitness.feature.nutrition.domain.NutritionTotals
import com.ayonija.fitness.feature.nutrition.domain.ObserveNutritionPlanUseCase
import com.ayonija.fitness.feature.nutrition.domain.ObserveTodayDiaryUseCase
import kotlin.math.roundToInt
import kotlin.time.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetectedItemUi(val food: FoodItem, val servings: Double) {
    val totals: NutritionTotals get() = NutritionTotals.of(food, servings)
}

data class PhotoMealUiState(
    val items: List<DetectedItemUi> = emptyList(),
    val mealType: MealType = MealType.BREAKFAST,
    val targetKcal: Int = NutritionGoals().kcal,
    val eatenKcal: Int = 0,
    val saved: Boolean = false,
) {
    val mealTotals: NutritionTotals get() = items.fold(NutritionTotals.ZERO) { acc, it -> acc + it.totals }
    val afterKcal: Int get() = eatenKcal + mealTotals.kcal.roundToInt()
    val leftKcal: Int get() = targetKcal - afterKcal
}

sealed interface PhotoMealEvent {
    data class ChangeServings(val index: Int, val delta: Double) : PhotoMealEvent
    data class MealChanged(val mealType: MealType) : PhotoMealEvent
    data object Confirm : PhotoMealEvent
}

/**
 * The detected items are a placeholder for now (real photo recognition is not wired).
 * Nutrition values always come from [FoodCatalog]; the target and today's intake are real.
 */
class PhotoMealViewModel(
    observePlan: ObserveNutritionPlanUseCase,
    observeDiary: ObserveTodayDiaryUseCase,
    private val addMeal: AddMealUseCase,
) : ViewModel() {
    private val local = MutableStateFlow(
        PhotoMealUiState(
            items = listOf("paneer_paratha", "curd", "salad").mapNotNull { FoodCatalog.byId(it) }.map { DetectedItemUi(it, 1.0) },
            mealType = MealType.forHour(currentHour()),
        ),
    )

    val state: StateFlow<PhotoMealUiState> = combine(local, observePlan(), observeDiary()) { ui, plan, diary ->
        ui.copy(
            targetKcal = plan?.active?.kcal ?: ui.targetKcal,
            eatenKcal = diary.totals.kcal.roundToInt(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), local.value)

    fun onEvent(event: PhotoMealEvent) {
        when (event) {
            is PhotoMealEvent.ChangeServings -> local.update { ui ->
                ui.copy(items = ui.items.mapIndexed { i, item ->
                    if (i == event.index) item.copy(servings = (item.servings + event.delta).coerceIn(1.0, 10.0)) else item
                })
            }
            is PhotoMealEvent.MealChanged -> local.update { it.copy(mealType = event.mealType) }
            PhotoMealEvent.Confirm -> viewModelScope.launch {
                val ui = local.value
                ui.items.forEach { addMeal(it.food, ui.mealType, it.servings) }
                local.update { it.copy(saved = true) }
            }
        }
    }
}

private fun currentHour(): Int = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).hour
