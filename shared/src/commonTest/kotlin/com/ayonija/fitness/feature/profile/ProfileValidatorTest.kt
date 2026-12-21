package com.ayonija.fitness.feature.profile

import com.ayonija.fitness.feature.profile.domain.AgeGroup
import com.ayonija.fitness.feature.profile.domain.Goal
import com.ayonija.fitness.feature.profile.domain.ProfileValidator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ProfileValidatorTest {
    @Test
    fun validProfilePasses() {
        assertTrue(ProfileValidator.validate(sampleProfile()).isEmpty())
    }

    @Test
    fun minimumAgeIs13() {
        assertTrue(ProfileValidator.validate(sampleProfile(age = 12)).isNotEmpty())
        assertTrue(ProfileValidator.validate(sampleProfile(age = 13)).isEmpty())
        assertTrue(ProfileValidator.validate(sampleProfile(age = 100)).isEmpty())
        assertTrue(ProfileValidator.validate(sampleProfile(age = 101)).isNotEmpty())
    }

    @Test
    fun ageGroupBoundaries() {
        assertEquals(AgeGroup.TEEN, AgeGroup.of(13))
        assertEquals(AgeGroup.TEEN, AgeGroup.of(16))
        assertEquals(AgeGroup.TEEN, AgeGroup.of(17))
        assertEquals(AgeGroup.ADULT, AgeGroup.of(18))
        assertEquals(AgeGroup.ADULT, AgeGroup.of(49))
        assertEquals(AgeGroup.MATURE, AgeGroup.of(50))
    }

    @Test
    fun fatLossIsNotOfferedUnder18() {
        assertTrue(ProfileValidator.validate(sampleProfile(age = 17, goal = Goal.FAT_LOSS)).isNotEmpty())
        assertTrue(ProfileValidator.validate(sampleProfile(age = 13, goal = Goal.FAT_LOSS)).isNotEmpty())
        assertTrue(ProfileValidator.validate(sampleProfile(age = 17, goal = Goal.STRENGTH)).isEmpty())
        assertTrue(ProfileValidator.validate(sampleProfile(age = 18, goal = Goal.FAT_LOSS)).isEmpty())
    }

    @Test
    fun bodyMeasurementsAreRangeChecked() {
        assertTrue(ProfileValidator.validateBody(28, 165, 58.5, 55.0).isEmpty())
        assertEquals(1, ProfileValidator.validateBody(28, 99, 58.5, 55.0).size)
        assertEquals(1, ProfileValidator.validateBody(28, 165, 29.9, 55.0).size)
        assertEquals(1, ProfileValidator.validateBody(28, 165, 58.5, 301.0).size)
        assertEquals(4, ProfileValidator.validateBody(null, null, null, null).size)
    }

    @Test
    fun needsEquipmentAndWorkoutDays() {
        assertTrue(ProfileValidator.validate(sampleProfile(equipment = emptySet())).isNotEmpty())
        assertTrue(ProfileValidator.validate(sampleProfile(workoutDays = emptySet())).isNotEmpty())
        assertTrue(ProfileValidator.validate(sampleProfile(workoutDays = setOf(7))).isNotEmpty())
    }
}
