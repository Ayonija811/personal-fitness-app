package com.ayonija.fitness.feature.onboarding

import com.ayonija.fitness.feature.profile.domain.Equipment
import com.ayonija.fitness.feature.profile.domain.ProfileValidator
import com.ayonija.fitness.feature.profile.sampleProfile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SetupMappingTest {
    @Test
    fun savedProfileRoundTripsThroughTheEditForm() {
        val profile = sampleProfile(age = 41, equipment = setOf(Equipment.DUMBBELLS, Equipment.BANDS), workoutDays = setOf(1, 3, 5))
            .copy(allergies = "peanuts")
        assertEquals(profile, profile.toSetupState().toProfile())
    }

    @Test
    fun wholeNumbersShowWithoutDecimalPoint() {
        val state = sampleProfile().copy(weightKg = 60.0, targetWeightKg = 55.5).toSetupState()
        assertEquals("60", state.weightText)
        assertEquals("55.5", state.targetWeightText)
    }

    @Test
    fun editFormStartsAtStepOneWithNoErrors() {
        val state = sampleProfile().toSetupState()
        assertEquals(0, state.step)
        assertTrue(state.errors.isEmpty())
        assertTrue(!state.saved)
    }

    @Test
    fun noGenderMeansNoProfile() {
        assertNull(sampleProfile().toSetupState().copy(gender = null).toProfile())
    }

    @Test
    fun editedValuesAreStillValidated() {
        val form = sampleProfile().toSetupState().copy(ageText = "5")
        val errors = ProfileValidator.validate(form.toProfile()!!)
        assertTrue(errors.isNotEmpty())
        val teenFatLoss = sampleProfile(age = 16).toSetupState().copy(goal = com.ayonija.fitness.feature.profile.domain.Goal.FAT_LOSS)
        assertTrue(ProfileValidator.validate(teenFatLoss.toProfile()!!).isNotEmpty())
    }

    @Test
    fun changingWeightChangesTheProfileButNotOtherFields() {
        val original = sampleProfile()
        val edited = original.toSetupState().copy(weightText = "61.5").toProfile()!!
        assertEquals(original.copy(weightKg = 61.5), edited)
    }
}
