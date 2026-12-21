package com.ayonija.fitness.feature.progress.domain

import kotlinx.datetime.LocalDate

data class WeightEntry(val date: LocalDate, val kg: Double)

enum class WeightRange(val label: String, val days: Int) {
    WEEK("1W", 7),
    MONTH("1M", 30),
    QUARTER("3M", 90),
    YEAR("1Y", 365),
}

data class WeightSummary(
    val currentKg: Double,
    /** Change inside the chosen range. Null when there are fewer than two weigh-ins in it. */
    val changeKg: Double?,
    /** True when the change moves toward the target weight. Null when there is no change to judge. */
    val changeIsGood: Boolean?,
    val points: List<Float>,
    val targetKg: Double,
    /** 0 to 1: how far you have come from your first weigh-in to the target. */
    val goalProgress: Float,
    val loggedToday: Boolean,
) {
    val hasChart: Boolean get() = points.size >= 2
}
