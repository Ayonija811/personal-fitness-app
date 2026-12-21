package com.ayonija.fitness.feature.workout

import com.ayonija.fitness.feature.profile.domain.ProfileRepository
import com.ayonija.fitness.feature.profile.domain.UserProfile
import com.ayonija.fitness.feature.profile.sampleProfile
import com.ayonija.fitness.feature.workout.domain.ActivityType
import com.ayonija.fitness.feature.workout.domain.ObserveWeekUseCase
import com.ayonija.fitness.feature.workout.domain.PlannedActivity
import com.ayonija.fitness.feature.workout.domain.SaveWeekAdjustmentsUseCase
import com.ayonija.fitness.feature.workout.domain.WeekAdjustments
import com.ayonija.fitness.feature.workout.domain.WeekRepository
import com.ayonija.fitness.feature.workout.domain.toggleOpenDay
import com.ayonija.fitness.feature.workout.domain.toggleUnavailable
import com.ayonija.fitness.feature.workout.domain.withActivity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone

private class FakeProfiles(p: UserProfile?) : ProfileRepository {
    override val profile = MutableStateFlow(p)
    override suspend fun save(profile: UserProfile) { this.profile.value = profile }
}

private class FakeWeeks : WeekRepository {
    val rows = MutableStateFlow<Map<String, WeekAdjustments>>(emptyMap())
    override fun observe(weekStart: String): Flow<WeekAdjustments> = rows.map { it[weekStart] ?: WeekAdjustments() }
    override suspend fun save(weekStart: String, adjustments: WeekAdjustments) { rows.value = rows.value + (weekStart to adjustments) }
    override suspend fun clear(weekStart: String) { rows.value = rows.value - weekStart }
}

class WeekUseCasesTest {
    // 2026-12-23 12:00 UTC is a Wednesday; its Monday is 2026-12-21.
    private val wednesday = 1_798_027_200_000L

    @Test
    fun weekStartsOnMondayAndTodayIsWednesday() = runTest {
        val view = ObserveWeekUseCase(FakeProfiles(sampleProfile()), FakeWeeks(), { wednesday }, { TimeZone.UTC })().first()!!
        assertEquals("2026-12-21", view.weekStart)
        assertEquals(2, view.todayIndex)
    }

    @Test
    fun nullUntilProfileExists() = runTest {
        assertNull(ObserveWeekUseCase(FakeProfiles(null), FakeWeeks(), { wednesday }, { TimeZone.UTC })().first())
    }

    @Test
    fun savedAdjustmentsChangeThePlanAndEmptyOnesAreCleared() = runTest {
        val weeks = FakeWeeks()
        val observe = ObserveWeekUseCase(FakeProfiles(sampleProfile(workoutDays = setOf(0, 2, 4))), weeks, { wednesday }, { TimeZone.UTC })
        val save = SaveWeekAdjustmentsUseCase(weeks)

        save("2026-12-21", WeekAdjustments(unavailableDays = setOf(0)))
        val moved = observe().first()!!
        assertNull(moved.week.days[0].session)
        assertEquals(3, moved.week.days.count { it.session != null })

        save("2026-12-21", WeekAdjustments())
        assertTrue(weeks.rows.value.isEmpty())
        assertEquals(0, observe().first()!!.week.days.indexOfFirst { it.session != null })
    }

    @Test
    fun otherWeeksAreNotAffected() = runTest {
        val weeks = FakeWeeks()
        SaveWeekAdjustmentsUseCase(weeks)("2026-12-14", WeekAdjustments(unavailableDays = setOf(0)))
        val view = ObserveWeekUseCase(FakeProfiles(sampleProfile()), weeks, { wednesday }, { TimeZone.UTC })().first()!!
        assertTrue(view.adjustments.unavailableDays.isEmpty())
    }

    @Test
    fun aDayCanOnlyBeOneThing() {
        val walk = PlannedActivity(ActivityType.WALK, 30)
        var a = WeekAdjustments().withActivity(2, walk).toggleOpenDay(2)
        assertTrue(2 in a.openDays && 2 in a.activities)
        a = a.toggleUnavailable(2)
        assertTrue(2 in a.unavailableDays && 2 !in a.activities && 2 !in a.openDays)
        a = a.withActivity(2, walk)
        assertTrue(2 !in a.unavailableDays && 2 in a.activities)
        a = a.toggleUnavailable(2).toggleUnavailable(2)
        assertTrue(2 !in a.unavailableDays)
        assertEquals(WeekAdjustments(), a.withActivity(2, null).copy(activities = emptyMap()).copy(unavailableDays = emptySet()))
    }
}
