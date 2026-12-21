package com.ayonija.fitness.feature.workout.domain

import kotlin.math.roundToInt

/** [met] is the standard metabolic equivalent, used for a rough calorie estimate. */
enum class ActivityType(val label: String, val emoji: String, val met: Double) {
    BADMINTON("Badminton", "🏸", 5.5),
    CARDIO("Cardio", "🏃", 7.0),
    WALK("Brisk walk", "🚶", 3.8),
    RUNNING("Running", "🏃", 9.0),
    CYCLING("Cycling", "🚴", 7.0),
    SWIMMING("Swimming", "🏊", 6.0),
    YOGA("Yoga", "🧘", 2.8),
    OTHER_SPORT("Other sport", "⚽", 5.0),
}

data class PlannedActivity(val type: ActivityType, val minutes: Int) {
    fun estimatedKcal(weightKg: Double): Int = (type.met * weightKg * minutes / 60.0).roundToInt()
}

/**
 * Changes for one specific week; the saved profile stays the same.
 * Days use 0 = Monday .. 6 = Sunday.
 * - [unavailableDays]: cannot train at all (travel, busy).
 * - [activities]: something else is planned that day (badminton, walk, ...). It counts as that day's workout.
 * - [openDays]: extra days you can go to the gym this week, on top of your usual days.
 */
data class WeekAdjustments(
    val unavailableDays: Set<Int> = emptySet(),
    val activities: Map<Int, PlannedActivity> = emptyMap(),
    val openDays: Set<Int> = emptySet(),
)

data class WeekDayEntry(val dayIndex: Int, val session: PlannedDay?, val activity: PlannedActivity?) {
    val isRest: Boolean get() = session == null && activity == null
}

/** Always 7 entries, Monday to Sunday. */
data class AdjustedWeek(val days: List<WeekDayEntry>, val notes: List<String>)
