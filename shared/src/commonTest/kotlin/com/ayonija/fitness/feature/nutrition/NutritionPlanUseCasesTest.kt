package com.ayonija.fitness.feature.nutrition

import com.ayonija.fitness.feature.nutrition.domain.NutritionEngine
import com.ayonija.fitness.feature.nutrition.domain.NutritionGoalsRepository
import com.ayonija.fitness.feature.nutrition.domain.NutritionTargets
import com.ayonija.fitness.feature.nutrition.domain.ObserveNutritionPlanUseCase
import com.ayonija.fitness.feature.nutrition.domain.SaveGoalsResult
import com.ayonija.fitness.feature.nutrition.domain.SaveNutritionGoalsUseCase
import com.ayonija.fitness.feature.nutrition.domain.UseRecommendedGoalsUseCase
import com.ayonija.fitness.feature.profile.domain.ProfileRepository
import com.ayonija.fitness.feature.profile.domain.UserProfile
import com.ayonija.fitness.feature.profile.sampleProfile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

private class FakeProfiles(initial: UserProfile?) : ProfileRepository {
    val state = MutableStateFlow(initial)
    override val profile: Flow<UserProfile?> = state
    override suspend fun save(profile: UserProfile) { state.value = profile }
}

private class FakeGoals : NutritionGoalsRepository {
    val state = MutableStateFlow<NutritionTargets?>(null)
    override val custom: Flow<NutritionTargets?> = state
    override suspend fun save(targets: NutritionTargets) { state.value = targets }
    override suspend fun clear() { state.value = null }
}

class NutritionPlanUseCasesTest {
    @Test
    fun noProfileMeansNoPlan() = runTest {
        assertNull(ObserveNutritionPlanUseCase(FakeProfiles(null), FakeGoals())().first())
    }

    @Test
    fun usesRecommendationUntilUserOverrides() = runTest {
        val goals = FakeGoals()
        val observe = ObserveNutritionPlanUseCase(FakeProfiles(sampleProfile()), goals)
        val plan = observe().first()!!
        assertFalse(plan.isCustom)
        assertEquals(NutritionEngine.recommend(sampleProfile()).targets, plan.active)

        val custom = NutritionTargets(1800, 90, 200, 60)
        assertEquals(SaveGoalsResult.Success, SaveNutritionGoalsUseCase(goals)(custom))
        val after = observe().first()!!
        assertTrue(after.isCustom)
        assertEquals(custom, after.active)

        UseRecommendedGoalsUseCase(goals)()
        assertFalse(observe().first()!!.isCustom)
    }

    @Test
    fun rejectsTargetsOutsideSafeRanges() = runTest {
        val goals = FakeGoals()
        val save = SaveNutritionGoalsUseCase(goals)
        assertIs<SaveGoalsResult.Invalid>(save(NutritionTargets(900, 90, 200, 60)))
        assertIs<SaveGoalsResult.Invalid>(save(NutritionTargets(1800, 10, 200, 60)))
        assertNull(goals.state.value)
    }
}
