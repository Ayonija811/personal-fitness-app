package com.ayonija.fitness.feature.hydration.domain

/** One drink of water. [id] is stable; [epochMillis] is when it was logged. */
data class WaterEntry(val id: Long, val amountMl: Int, val epochMillis: Long)

object WaterRules {
    const val DEFAULT_GOAL_ML = 2000
    const val MIN_ENTRY_ML = 1
    const val MAX_ENTRY_ML = 3000
}
