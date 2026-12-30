package com.ayonija.fitness.feature.nutrition

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.nutrition.domain.AddMealResult
import com.ayonija.fitness.feature.nutrition.domain.AddMealUseCase
import com.ayonija.fitness.feature.nutrition.domain.FoodItem
import com.ayonija.fitness.feature.nutrition.domain.MealRules
import com.ayonija.fitness.feature.nutrition.domain.MealType
import com.ayonija.fitness.feature.nutrition.domain.NutritionTotals
import com.ayonija.fitness.feature.nutrition.domain.SearchFoodsUseCase
import com.ayonija.fitness.feature.profile.domain.Allergen
import com.ayonija.fitness.feature.profile.domain.AllergyParser
import com.ayonija.fitness.feature.profile.domain.Diet
import com.ayonija.fitness.feature.profile.domain.ObserveProfileUseCase
import com.ayonija.fitness.feature.profile.domain.allows
import kotlin.time.Clock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class AddFoodUiState(
    val query: String = "",
    val results: List<FoodItem> = emptyList(),
    val diet: Diet = Diet.NON_VEGETARIAN,
    val avoid: Set<Allergen> = emptySet(),
    val showHidden: Boolean = false,
    val mealType: MealType = MealType.LUNCH,
    val selected: FoodItem? = null,
    val servings: Double = 1.0,
    val error: String? = null,
    val added: Boolean = false,
) {
    /** Allergens whose foods are currently hidden. Empty when the user chose to show everything. */
    fun hiddenAllergens(): Set<Allergen> = if (showHidden) emptySet() else avoid

    val preview: NutritionTotals? get() = selected?.let { NutritionTotals.of(it, servings) }
}

sealed interface AddFoodEvent {
    data class QueryChanged(val text: String) : AddFoodEvent
    data class MealChanged(val mealType: MealType) : AddFoodEvent
    data class DietChanged(val diet: Diet) : AddFoodEvent
    data object ToggleShowHidden : AddFoodEvent
    data class SelectFood(val food: FoodItem) : AddFoodEvent
    data class ChangeServings(val delta: Double) : AddFoodEvent
    data object Add : AddFoodEvent
}

class AddFoodViewModel(
    private val search: SearchFoodsUseCase,
    private val addMeal: AddMealUseCase,
    observeProfile: ObserveProfileUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(
        AddFoodUiState(
            results = search(""),
            mealType = MealType.forHour(Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).hour),
        ),
    )
    val state: StateFlow<AddFoodUiState> = _state.asStateFlow()

    init {
        // Start from the diet saved in the profile; the chips can change it just for browsing.
        viewModelScope.launch {
            observeProfile().first()?.let { p ->
                _state.update { it.copy(avoid = AllergyParser.parse(p.allergies).recognised) }
                setDiet(p.diet)
            }
        }
    }

    private fun setDiet(diet: Diet) =
        _state.update { it.copy(diet = diet, results = search(it.query, diet, it.hiddenAllergens()), selected = it.selected?.takeIf { f -> diet.allows(f.type) }) }

    fun onEvent(event: AddFoodEvent) {
        when (event) {
            is AddFoodEvent.QueryChanged -> _state.update { it.copy(query = event.text, results = search(event.text, it.diet, it.hiddenAllergens())) }
            is AddFoodEvent.MealChanged -> _state.update { it.copy(mealType = event.mealType) }
            is AddFoodEvent.DietChanged -> setDiet(event.diet)
            AddFoodEvent.ToggleShowHidden -> _state.update {
                val next = it.copy(showHidden = !it.showHidden)
                next.copy(results = search(next.query, next.diet, next.hiddenAllergens()))
            }
            is AddFoodEvent.SelectFood -> _state.update { it.copy(selected = event.food, servings = 1.0, error = null) }
            is AddFoodEvent.ChangeServings -> _state.update {
                it.copy(servings = (it.servings + event.delta).coerceIn(MealRules.MIN_SERVINGS, MealRules.MAX_SERVINGS))
            }
            AddFoodEvent.Add -> add()
        }
    }

    private fun add() {
        val s = _state.value
        val food = s.selected ?: return
        viewModelScope.launch {
            when (val result = addMeal(food, s.mealType, s.servings)) {
                AddMealResult.Success -> _state.update { it.copy(added = true, error = null) }
                is AddMealResult.Invalid -> _state.update { it.copy(error = result.reason) }
            }
        }
    }
}
