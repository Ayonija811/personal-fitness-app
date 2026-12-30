package com.ayonija.fitness.feature.settings

import com.ayonija.fitness.feature.onboarding.toProfile
import com.ayonija.fitness.feature.onboarding.toSetupState
import com.ayonija.fitness.feature.profile.domain.ProfileValidator
import com.ayonija.fitness.feature.profile.sampleProfile
import com.ayonija.fitness.feature.settings.domain.AppSettings
import com.ayonija.fitness.feature.settings.domain.SettingsCodec
import com.ayonija.fitness.feature.settings.domain.UnitSystem
import com.ayonija.fitness.feature.settings.domain.Units
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UnitsTest {
    private val imperial = UnitSystem.IMPERIAL
    private val metric = UnitSystem.METRIC

    @Test
    fun weightConvertsBothWays() {
        assertEquals("154.3 lb", Units.formatWeight(70.0, imperial))
        assertEquals("70.0 kg", Units.formatWeight(70.0, metric))
        assertEquals(70.0, Units.displayToKg(Units.kgToDisplay(70.0, imperial), imperial), 1e-9)
    }

    @Test
    fun heightFormatsAsFeetAndInches() {
        assertEquals("5 ft 7 in", Units.formatHeight(170, imperial))
        assertEquals("170 cm", Units.formatHeight(170, metric))
        assertEquals("5'7", Units.heightInputText(170, imperial))
    }

    @Test
    fun imperialHeightAcceptsCommonWaysOfTyping() {
        val expected = 170 // 5 ft 7 in = 67 in = 170.18 cm
        listOf("5'7", "5 7", "5ft 7in", "5'7\"", "67").forEach { assertEquals(expected, Units.parseHeightCm(it, imperial), it) }
        assertEquals(183, Units.parseHeightCm("6", imperial)) // lone feet
        assertEquals(168, Units.parseHeightCm("5.5", imperial)) // a single decimal under 10 is feet (5.5 ft)
    }

    @Test
    fun badImperialHeightIsRejected() {
        assertNull(Units.parseHeightCm("", imperial))
        assertNull(Units.parseHeightCm("5'12", imperial))
        assertNull(Units.parseHeightCm("5'7'3", imperial))
        assertNull(Units.parseHeightCm("abc", metric))
    }

    @Test
    fun formFieldsRoundTripInImperial() {
        val profile = sampleProfile().copy(heightCm = 170, weightKg = 70.0, targetWeightKg = 65.0)
        val state = profile.toSetupState(imperial)
        assertEquals("5'7", state.heightText)
        val back = state.toProfile()!!
        assertEquals(170, back.heightCm)
        assertEquals(70.0, back.weightKg, 0.05)
        assertEquals(65.0, back.targetWeightKg, 0.05)
    }

    @Test
    fun validationMessagesUseTheChosenUnits() {
        val metricErrors = ProfileValidator.validateBody(30, 50, 70.0, 65.0, metric)
        assertEquals(listOf("Height must be between 100 cm and 250 cm"), metricErrors)
        val imperialErrors = ProfileValidator.validateBody(30, 50, 70.0, 65.0, imperial)
        assertTrue(imperialErrors.single().contains("ft"), imperialErrors.toString())
        assertEquals(listOf("Weight must be between 30 and 300 kg"), ProfileValidator.validateBody(30, 170, 10.0, 65.0, metric).take(1))
    }

    @Test
    fun unitChoiceIsSavedAndBadValuesFallBack() {
        val saved = SettingsCodec.decode(SettingsCodec.encode(AppSettings(units = imperial)))
        assertEquals(imperial, saved.units)
        assertEquals(metric, SettingsCodec.decode(mapOf(SettingsCodec.UNITS to "STONE")).units)
        assertEquals(metric, SettingsCodec.decode(emptyMap()).units)
    }
}
