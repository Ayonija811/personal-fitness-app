package com.ayonija.fitness.feature.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.profile.domain.Diet
import com.ayonija.fitness.feature.profile.domain.ObserveProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Starts from the diet in the profile. Changing it only changes what is shown, not the saved profile. */
class RecipesViewModel(observeProfile: ObserveProfileUseCase) : ViewModel() {
    private val _diet = MutableStateFlow(Diet.NON_VEGETARIAN)
    val diet: StateFlow<Diet> = _diet.asStateFlow()

    init {
        viewModelScope.launch { observeProfile().first()?.let { _diet.value = it.diet } }
    }

    fun setDiet(diet: Diet) { _diet.value = diet }
}
