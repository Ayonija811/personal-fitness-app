package com.ayonija.fitness.feature.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.profile.domain.Allergen
import com.ayonija.fitness.feature.profile.domain.AllergyParser
import com.ayonija.fitness.feature.profile.domain.Diet
import com.ayonija.fitness.feature.profile.domain.ObserveProfileUseCase
import com.ayonija.fitness.feature.recipes.domain.ObserveCaloriesLeftUseCase
import com.ayonija.fitness.feature.recipes.domain.RecipeFavoritesRepository
import com.ayonija.fitness.feature.recipes.domain.ToggleFavouriteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RecipesUiState(
    val diet: Diet = Diet.NON_VEGETARIAN,
    val favourites: Set<String> = emptySet(),
    val caloriesLeft: Int? = null,
    val avoid: Set<Allergen> = emptySet(),
)

/** Starts from the diet in the profile. Changing it only changes what is shown, not the saved profile. */
class RecipesViewModel(
    observeProfile: ObserveProfileUseCase,
    favourites: RecipeFavoritesRepository,
    caloriesLeft: ObserveCaloriesLeftUseCase,
    private val toggleFavourite: ToggleFavouriteUseCase,
) : ViewModel() {
    private val diet = MutableStateFlow(Diet.NON_VEGETARIAN)
    private val avoid = MutableStateFlow<Set<Allergen>>(emptySet())

    val state: StateFlow<RecipesUiState> = combine(diet, favourites.ids, caloriesLeft(), avoid) { d, f, left, a ->
        RecipesUiState(d, f, left, a)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipesUiState())

    init {
        viewModelScope.launch { observeProfile().first()?.let {
                diet.value = it.diet
                avoid.value = AllergyParser.parse(it.allergies).recognised
            } }
    }

    fun setDiet(value: Diet) { diet.value = value }

    fun toggleFavourite(recipe: Recipe) {
        viewModelScope.launch { toggleFavourite(recipe.id, recipe.id in state.value.favourites) }
    }
}
