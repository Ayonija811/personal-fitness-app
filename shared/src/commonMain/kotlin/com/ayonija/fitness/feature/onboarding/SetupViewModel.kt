package com.ayonija.fitness.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.profile.domain.ActivityLevel
import com.ayonija.fitness.feature.profile.domain.Diet
import com.ayonija.fitness.feature.profile.domain.Equipment
import com.ayonija.fitness.feature.profile.domain.Experience
import com.ayonija.fitness.feature.profile.domain.Gender
import com.ayonija.fitness.feature.profile.domain.Goal
import com.ayonija.fitness.feature.profile.domain.ProfileValidator
import com.ayonija.fitness.feature.profile.domain.SaveProfileResult
import com.ayonija.fitness.feature.profile.domain.SaveProfileUseCase
import com.ayonija.fitness.feature.profile.domain.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SetupUiState(
    val step: Int = 0,
    val goal: Goal = Goal.GENERAL_FITNESS,
    val experience: Experience = Experience.BEGINNER,
    val gender: Gender? = null, // required
    val ageText: String = "",
    val heightText: String = "",
    val weightText: String = "",
    val targetWeightText: String = "",
    val activity: ActivityLevel = ActivityLevel.MODERATE,
    val diet: Diet = Diet.VEGETARIAN,
    val allergies: String = "",
    val equipment: Set<Equipment> = setOf(Equipment.GYM),
    val workoutDays: Set<Int> = setOf(0, 2, 4),
    val errors: List<String> = emptyList(),
    val saved: Boolean = false,
) {
    val isLastStep: Boolean get() = step == LAST_STEP

    /** Step 2 (index 1) needs every body field filled in; other steps always have defaults. */
    val canGoNext: Boolean
        get() = step != 1 || (gender != null && ageText.isNotBlank() && heightText.isNotBlank() && weightText.isNotBlank() && targetWeightText.isNotBlank())

    companion object { const val LAST_STEP = 3 }
}

sealed interface SetupEvent {
    data class GoalChanged(val goal: Goal) : SetupEvent
    data class ExperienceChanged(val experience: Experience) : SetupEvent
    data class GenderChanged(val gender: Gender) : SetupEvent
    data class AgeChanged(val text: String) : SetupEvent
    data class HeightChanged(val text: String) : SetupEvent
    data class WeightChanged(val text: String) : SetupEvent
    data class TargetWeightChanged(val text: String) : SetupEvent
    data class ActivityChanged(val activity: ActivityLevel) : SetupEvent
    data class DietChanged(val diet: Diet) : SetupEvent
    data class AllergiesChanged(val text: String) : SetupEvent
    data class ToggleEquipment(val equipment: Equipment) : SetupEvent
    data class ToggleDay(val day: Int) : SetupEvent
    data object Next : SetupEvent
    data object Back : SetupEvent
}

class SetupViewModel(private val saveProfile: SaveProfileUseCase) : ViewModel() {
    private val _state = MutableStateFlow(SetupUiState())
    val state: StateFlow<SetupUiState> = _state.asStateFlow()

    fun onEvent(event: SetupEvent) {
        when (event) {
            is SetupEvent.GoalChanged -> _state.update { it.copy(goal = event.goal, errors = emptyList()) }
            is SetupEvent.ExperienceChanged -> _state.update { it.copy(experience = event.experience) }
            is SetupEvent.GenderChanged -> _state.update { it.copy(gender = event.gender, errors = emptyList()) }
            is SetupEvent.AgeChanged -> _state.update { it.copy(ageText = event.text.filter(Char::isDigit).take(3), errors = emptyList()) }
            is SetupEvent.HeightChanged -> _state.update { it.copy(heightText = event.text.filter(Char::isDigit).take(3), errors = emptyList()) }
            is SetupEvent.WeightChanged -> _state.update { it.copy(weightText = decimal(event.text), errors = emptyList()) }
            is SetupEvent.TargetWeightChanged -> _state.update { it.copy(targetWeightText = decimal(event.text), errors = emptyList()) }
            is SetupEvent.ActivityChanged -> _state.update { it.copy(activity = event.activity) }
            is SetupEvent.DietChanged -> _state.update { it.copy(diet = event.diet) }
            is SetupEvent.AllergiesChanged -> _state.update { it.copy(allergies = event.text) }
            is SetupEvent.ToggleEquipment -> _state.update { it.copy(equipment = it.equipment.toggle(event.equipment), errors = emptyList()) }
            is SetupEvent.ToggleDay -> _state.update { it.copy(workoutDays = it.workoutDays.toggle(event.day), errors = emptyList()) }
            SetupEvent.Back -> _state.update { it.copy(step = (it.step - 1).coerceAtLeast(0), errors = emptyList()) }
            SetupEvent.Next -> next()
        }
    }

    private fun next() {
        val s = _state.value
        if (s.step == 1) {
            val errors = ProfileValidator.validateBody(s.ageText.toIntOrNull(), s.heightText.toIntOrNull(), s.weightText.toDoubleOrNull(), s.targetWeightText.toDoubleOrNull()) +
                ProfileValidator.validateGoalForAge(s.goal, s.ageText.toIntOrNull())
            if (errors.isNotEmpty()) {
                _state.update { it.copy(errors = errors) }
                return
            }
        }
        if (s.isLastStep) finish(s) else _state.update { it.copy(step = it.step + 1, errors = emptyList()) }
    }

    private fun finish(s: SetupUiState) {
        val gender = s.gender
        val profile = if (gender == null) null else UserProfile(
            age = s.ageText.toIntOrNull() ?: 0,
            gender = gender,
            heightCm = s.heightText.toIntOrNull() ?: 0,
            weightKg = s.weightText.toDoubleOrNull() ?: 0.0,
            targetWeightKg = s.targetWeightText.toDoubleOrNull() ?: 0.0,
            goal = s.goal,
            activityLevel = s.activity,
            experience = s.experience,
            diet = s.diet,
            allergies = s.allergies.trim(),
            equipment = s.equipment,
            workoutDays = s.workoutDays,
        )
        if (profile == null) {
            _state.update { it.copy(errors = listOf("Please choose your gender")) }
            return
        }
        viewModelScope.launch {
            when (val result = saveProfile(profile)) {
                SaveProfileResult.Success -> _state.update { it.copy(saved = true, errors = emptyList()) }
                is SaveProfileResult.Invalid -> _state.update { it.copy(errors = result.errors) }
            }
        }
    }

    /** Keeps digits and at most one decimal point, e.g. "72.5". */
    private fun decimal(text: String): String {
        val cleaned = text.filter { it.isDigit() || it == '.' }
        val firstDot = cleaned.indexOf('.')
        val single = if (firstDot < 0) cleaned else cleaned.substring(0, firstDot + 1) + cleaned.substring(firstDot + 1).replace(".", "")
        return single.take(6)
    }

    private fun <T> Set<T>.toggle(item: T): Set<T> = if (item in this) this - item else this + item
}
