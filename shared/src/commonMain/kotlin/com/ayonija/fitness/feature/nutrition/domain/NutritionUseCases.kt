package com.ayonija.fitness.feature.nutrition.domain

import com.ayonija.fitness.feature.profile.domain.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Recommended targets for the profile, plus the user's custom ones if set. */
data class NutritionPlan(val recommendation: Recommendation, val custom: NutritionTargets?) {
    val active: NutritionTargets get() = custom ?: recommendation.targets
    val isCustom: Boolean get() = custom != null
}

/** Emits null until the profile exists (no profile means nothing to calculate from). */
class ObserveNutritionPlanUseCase(
    private val profiles: ProfileRepository,
    private val goals: NutritionGoalsRepository,
) {
    operator fun invoke(): Flow<NutritionPlan?> = combine(profiles.profile, goals.custom) { profile, custom ->
        profile?.let { NutritionPlan(NutritionEngine.recommend(it), custom) }
    }
}

sealed interface SaveGoalsResult {
    data object Success : SaveGoalsResult
    data class Invalid(val reason: String) : SaveGoalsResult
}

class SaveNutritionGoalsUseCase(private val repository: NutritionGoalsRepository) {
    suspend operator fun invoke(targets: NutritionTargets): SaveGoalsResult {
        val reason = when {
            targets.kcal !in KCAL_RANGE -> "Calories must be between ${KCAL_RANGE.first} and ${KCAL_RANGE.last}"
            targets.proteinG !in PROTEIN_RANGE -> "Protein must be between ${PROTEIN_RANGE.first} and ${PROTEIN_RANGE.last} g"
            targets.carbsG !in CARBS_RANGE -> "Carbs must be between ${CARBS_RANGE.first} and ${CARBS_RANGE.last} g"
            targets.fatG !in FAT_RANGE -> "Fats must be between ${FAT_RANGE.first} and ${FAT_RANGE.last} g"
            else -> null
        }
        if (reason != null) return SaveGoalsResult.Invalid(reason)
        repository.save(targets)
        return SaveGoalsResult.Success
    }

    companion object {
        val KCAL_RANGE = 1200..4000
        val PROTEIN_RANGE = 30..300
        val CARBS_RANGE = 50..600
        val FAT_RANGE = 20..200
    }
}

class UseRecommendedGoalsUseCase(private val repository: NutritionGoalsRepository) {
    suspend operator fun invoke() = repository.clear()
}
