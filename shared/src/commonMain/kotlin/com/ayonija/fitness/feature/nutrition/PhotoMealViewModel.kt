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
import com.ayonija.fitness.feature.nutrition.domain.PhotoFoodMatcher
import com.ayonija.fitness.feature.profile.domain.Allergen
import com.ayonija.fitness.feature.profile.domain.AllergyParser
import com.ayonija.fitness.feature.profile.domain.Diet
import com.ayonija.fitness.feature.profile.domain.ObserveProfileUseCase
import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.coroutines.flow.first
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
    val photo: ImageBitmap? = null,
    val analyzing: Boolean = false,
    /** True once a photo was picked and analysed (even if nothing was recognised). */
    val analysed: Boolean = false,
    val diet: Diet = Diet.NON_VEGETARIAN,
    val avoid: Set<Allergen> = emptySet(),
    val query: String = "",
) {
    val searchResults: List<FoodItem>
        get() = if (query.isBlank()) emptyList()
        else FoodCatalog.search(query, diet, avoid).filter { f -> items.none { it.food.id == f.id } }.take(5)

    val mealTotals: NutritionTotals get() = items.fold(NutritionTotals.ZERO) { acc, it -> acc + it.totals }
    val afterKcal: Int get() = eatenKcal + mealTotals.kcal.roundToInt()
    val leftKcal: Int get() = targetKcal - afterKcal
}

sealed interface PhotoMealEvent {
    data class ChangeServings(val index: Int, val delta: Double) : PhotoMealEvent
    data class MealChanged(val mealType: MealType) : PhotoMealEvent
    data object Confirm : PhotoMealEvent
    /** The picker was opened; show the analysing state until [PhotoPicked]. */
    data object PickerOpened : PhotoMealEvent
    /** Null when the user cancelled. */
    data class PhotoPicked(val photo: PickedPhoto?) : PhotoMealEvent
    data class Remove(val index: Int) : PhotoMealEvent
    data class QueryChanged(val text: String) : PhotoMealEvent
    data class AddFood(val food: FoodItem) : PhotoMealEvent
}

/**
 * Free on-device recognition only suggests which foods are on the plate (via [PhotoFoodMatcher]).
 * The user confirms or edits the list; nutrition values always come from [FoodCatalog].
 */
class PhotoMealViewModel(
    observePlan: ObserveNutritionPlanUseCase,
    observeDiary: ObserveTodayDiaryUseCase,
    private val addMeal: AddMealUseCase,
    observeProfile: ObserveProfileUseCase,
) : ViewModel() {
    private val local = MutableStateFlow(PhotoMealUiState(mealType = MealType.forHour(currentHour())))

    init {
        viewModelScope.launch {
            observeProfile().first()?.let { p ->
                local.update { it.copy(diet = p.diet, avoid = AllergyParser.parse(p.allergies).recognised) }
            }
        }
    }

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
            PhotoMealEvent.PickerOpened -> local.update { it.copy(analyzing = true) }
            is PhotoMealEvent.PhotoPicked -> local.update { ui ->
                val photo = event.photo
                if (photo == null) ui.copy(analyzing = false)
                else ui.copy(
                    analyzing = false,
                    analysed = true,
                    photo = photo.image,
                    items = PhotoFoodMatcher.match(photo.labels, ui.diet, ui.avoid).map { DetectedItemUi(it, 1.0) },
                )
            }
            is PhotoMealEvent.Remove -> local.update { ui -> ui.copy(items = ui.items.filterIndexed { i, _ -> i != event.index }) }
            is PhotoMealEvent.QueryChanged -> local.update { it.copy(query = event.text) }
            is PhotoMealEvent.AddFood -> local.update { ui ->
                if (ui.items.any { it.food.id == event.food.id }) ui
                else ui.copy(items = ui.items + DetectedItemUi(event.food, 1.0), query = "")
            }
            PhotoMealEvent.Confirm -> viewModelScope.launch {
                if (local.value.items.isEmpty()) return@launch
                val ui = local.value
                ui.items.forEach { addMeal(it.food, ui.mealType, it.servings) }
                local.update { it.copy(saved = true) }
            }
        }
    }
}

private fun currentHour(): Int = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).hour
