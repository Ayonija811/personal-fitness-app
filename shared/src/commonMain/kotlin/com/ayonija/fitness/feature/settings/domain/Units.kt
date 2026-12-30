package com.ayonija.fitness.feature.settings.domain

import kotlin.math.round

enum class UnitSystem(val label: String) {
    METRIC("Metric (kg, cm)"),
    IMPERIAL("Imperial (lb, ft-in)"),
}

/**
 * Everything is stored in kg and cm. These helpers only convert for display and for typed input.
 */
object Units {
    private const val LB_PER_KG = 2.20462262
    private const val CM_PER_INCH = 2.54

    fun weightUnit(system: UnitSystem): String = if (system == UnitSystem.METRIC) "kg" else "lb"

    fun kgToDisplay(kg: Double, system: UnitSystem): Double = if (system == UnitSystem.METRIC) kg else kg * LB_PER_KG

    fun displayToKg(value: Double, system: UnitSystem): Double = if (system == UnitSystem.METRIC) value else value / LB_PER_KG

    /** One decimal, no unit: "72.5". Whole numbers keep ".0" so charts and cards line up. */
    fun formatNumber(value: Double): String {
        val tenths = round(kotlin.math.abs(value) * 10).toLong()
        val sign = if (value < 0 && tenths > 0) "-" else ""
        return "$sign${tenths / 10}.${tenths % 10}"
    }

    /** "72.5 kg" or "159.8 lb". */
    fun formatWeight(kg: Double, system: UnitSystem): String = "${formatNumber(kgToDisplay(kg, system))} ${weightUnit(system)}"

    /** Text for an input field: whole numbers without a decimal point ("60"), otherwise one decimal. */
    fun weightInputText(kg: Double, system: UnitSystem): String {
        val v = round(kgToDisplay(kg, system) * 10) / 10.0
        return if (v % 1.0 == 0.0) v.toInt().toString() else v.toString()
    }

    fun totalInches(cm: Int): Int = round(cm / CM_PER_INCH).toInt()

    /** "170 cm" or "5 ft 7 in". */
    fun formatHeight(cm: Int, system: UnitSystem): String =
        if (system == UnitSystem.METRIC) "$cm cm" else totalInches(cm).let { "${it / 12} ft ${it % 12} in" }

    /** Text for the height field: "170" or "5'7". */
    fun heightInputText(cm: Int, system: UnitSystem): String =
        if (system == UnitSystem.METRIC) cm.toString() else totalInches(cm).let { "${it / 12}'${it % 12}" }

    /**
     * Metric: whole centimetres. Imperial accepts 5'7, 5 7, 5ft 7in, 5.5 (feet and inches are read as two numbers),
     * a lone feet value like 6, or total inches like 67. Returns null when nothing usable was typed.
     */
    fun parseHeightCm(text: String, system: UnitSystem): Int? {
        if (system == UnitSystem.METRIC) return text.trim().toIntOrNull()
        val numbers = Regex("""\d+(?:\.\d+)?""").findAll(text).map { it.value.toDouble() }.toList()
        val inches = when (numbers.size) {
            1 -> numbers[0].let { if (it < 10) it * 12 else it }
            2 -> if (numbers[1] >= 12) return null else numbers[0] * 12 + numbers[1]
            else -> return null
        }
        return round(inches * CM_PER_INCH).toInt()
    }
}
