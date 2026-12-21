package com.ayonija.fitness.feature.history

import com.ayonija.fitness.feature.history.domain.DeleteLogUseCase
import com.ayonija.fitness.feature.history.domain.HistoryRepository
import com.ayonija.fitness.feature.history.domain.HistoryStatsCalculator
import com.ayonija.fitness.feature.history.domain.Intensity
import com.ayonija.fitness.feature.history.domain.LogActivityUseCase
import com.ayonija.fitness.feature.history.domain.LogKind
import com.ayonija.fitness.feature.history.domain.LogResult
import com.ayonija.fitness.feature.history.domain.LogSessionUseCase
import com.ayonija.fitness.feature.history.domain.MarkGymDayUseCase
import com.ayonija.fitness.feature.history.domain.ObserveHistoryUseCase
import com.ayonija.fitness.feature.history.domain.WorkoutLogEntry
import com.ayonija.fitness.feature.profile.domain.ProfileRepository
import com.ayonija.fitness.feature.profile.domain.UserProfile
import com.ayonija.fitness.feature.profile.sampleProfile
import com.ayonija.fitness.feature.workout.domain.ActivityType
import com.ayonija.fitness.feature.workout.domain.SessionResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

private class FakeHistory : HistoryRepository {
    val state = MutableStateFlow<List<WorkoutLogEntry>>(emptyList())
    private var nextId = 1L
    override val entries: Flow<List<WorkoutLogEntry>> = state
    override suspend fun add(entry: WorkoutLogEntry) { state.value = state.value + entry.copy(id = nextId++) }
    override suspend fun delete(id: Long) { state.value = state.value.filterNot { it.id == id } }
}

private class FakeProfiles(p: UserProfile?) : ProfileRepository {
    override val profile = MutableStateFlow(p)
    override suspend fun save(profile: UserProfile) { this.profile.value = profile }
}

class HistoryTest {
    // 2026-12-23 12:00 UTC, a Wednesday.
    private val wednesday = 1_798_027_200_000L
    private val today = LocalDate(2026, 12, 23)
    private val zone = { TimeZone.UTC }

    private fun entry(date: LocalDate, kind: LogKind = LogKind.GYM) =
        WorkoutLogEntry(0, date, 0, kind, "x", "x", 30, 100)

    private fun d(day: Int) = LocalDate(2026, 12, day)

    @Test
    fun streakCountsTrainingDaysAndToleratesRestDays() {
        // Mon 14, Wed 16, Fri 18, Mon 21, Wed 23 -> every gap is <= 3 days.
        assertEquals(5, HistoryStatsCalculator.streak(setOf(d(14), d(16), d(18), d(21), d(23)), today))
    }

    @Test
    fun streakBreaksAfterALongGap() {
        assertEquals(2, HistoryStatsCalculator.streak(setOf(d(10), d(20), d(23)), today)) // 10 -> 20 is a 10-day gap
        assertEquals(0, HistoryStatsCalculator.streak(setOf(d(10)), today))
        assertEquals(0, HistoryStatsCalculator.streak(emptySet(), today))
    }

    @Test
    fun streakIsAliveIfLastWorkoutWasWithinThreeDays() {
        assertEquals(1, HistoryStatsCalculator.streak(setOf(d(20)), today))
        assertEquals(0, HistoryStatsCalculator.streak(setOf(d(19)), today)) // 4 days ago
    }

    @Test
    fun twoEntriesOnOneDayCountOnce() {
        val s = HistoryStatsCalculator.stats(listOf(entry(d(23)), entry(d(23), LogKind.ACTIVITY)), today, weeklyTarget = 3)
        assertEquals(1, s.thisWeekDays)
        assertEquals(1, s.streakDays)
    }

    @Test
    fun weekRunsMondayToSundayAndMonthIgnoresOtherMonths() {
        val entries = listOf(entry(d(20)), entry(d(21)), entry(d(23)), entry(LocalDate(2026, 11, 30)), entry(LocalDate(2027, 1, 1)))
        val s = HistoryStatsCalculator.stats(entries, today, weeklyTarget = 4)
        assertEquals(2, s.thisWeekDays) // Sunday 20 belongs to the previous week
        assertEquals(3, s.thisMonthDays)
        assertEquals(4, s.weeklyTarget)
        assertEquals(18, s.monthTarget) // 4 x 31 / 7 = 17.7
    }

    @Test
    fun calendarMatchesDecember2026() {
        val cal = HistoryStatsCalculator.calendar(listOf(entry(d(3)), entry(d(5), LogKind.ACTIVITY), entry(d(3), LogKind.ACTIVITY), entry(LocalDate(2026, 11, 4))), today)
        assertEquals("December 2026", cal.title)
        assertEquals(31, cal.daysInMonth)
        assertEquals(1, cal.firstOffset) // 1 Dec 2026 is a Tuesday
        assertEquals(23, cal.todayDay)
        assertEquals(setOf(3), cal.gymDays)
        assertEquals(setOf(5), cal.activityDays) // day 3 stays a gym day
    }

    @Test
    fun februaryLengthIsRight() {
        assertEquals(28, HistoryStatsCalculator.daysInMonth(LocalDate(2027, 2, 10)))
        assertEquals(29, HistoryStatsCalculator.daysInMonth(LocalDate(2028, 2, 10)))
    }

    @Test
    fun sessionWithNoSetsIsNotLogged() = runTest {
        val repo = FakeHistory()
        val log = LogSessionUseCase(repo, { wednesday }, zone)
        log("Full Body", SessionResult(1, 5, 0, 0, 12))
        assertTrue(repo.state.value.isEmpty())
        log("Full Body", SessionResult(30, 150, 4, 10, 12))
        val saved = repo.state.value.single()
        assertEquals(LogKind.GYM, saved.kind)
        assertEquals(today, saved.date)
        assertEquals(10, saved.setsDone)
        assertEquals("Full Body", saved.name)
    }

    @Test
    fun activityIsValidatedAndIntensityScalesCalories() = runTest {
        val repo = FakeHistory()
        val log = LogActivityUseCase(repo, FakeProfiles(null), { wednesday }, zone)
        assertIs<LogResult.Invalid>(log(ActivityType.WALK, 2, Intensity.LIGHT))
        assertIs<LogResult.Invalid>(log(ActivityType.WALK, 400, Intensity.LIGHT))
        assertTrue(repo.state.value.isEmpty())

        assertEquals(LogResult.Success, log(ActivityType.BADMINTON, 60, Intensity.MODERATE, weightKg = 60.0))
        assertEquals(LogResult.Success, log(ActivityType.BADMINTON, 60, Intensity.HIGH, weightKg = 60.0))
        val (moderate, high) = repo.state.value
        assertEquals(330, moderate.kcal) // 5.5 MET x 60 kg x 1 h
        assertEquals(396, high.kcal) // x 1.2
        assertEquals(LogKind.ACTIVITY, moderate.kind)
    }

    @Test
    fun activityUsesProfileWeightWhenNotGiven() = runTest {
        val repo = FakeHistory()
        val profile = sampleProfile() // 58.5 kg
        LogActivityUseCase(repo, FakeProfiles(profile), { wednesday }, zone)(ActivityType.WALK, 60, Intensity.MODERATE)
        assertEquals((3.8 * 58.5).let { kotlin.math.round(it).toInt() }, repo.state.value.single().kcal)
    }

    @Test
    fun markGymDayOnlyOncePerDay() = runTest {
        val repo = FakeHistory()
        val mark = MarkGymDayUseCase(repo, { wednesday }, zone)
        assertEquals(LogResult.Success, mark())
        assertEquals(LogResult.AlreadyLogged, mark())
        assertEquals(1, repo.state.value.size)
    }

    @Test
    fun activityOnlyDayStillAllowsMarkingGym() = runTest {
        val repo = FakeHistory()
        LogActivityUseCase(repo, FakeProfiles(null), { wednesday }, zone)(ActivityType.WALK, 30, Intensity.LIGHT, 60.0)
        assertEquals(LogResult.Success, MarkGymDayUseCase(repo, { wednesday }, zone)())
    }

    @Test
    fun observeHistoryBuildsViewAndUsesProfileDaysAsTarget() = runTest {
        val repo = FakeHistory()
        val profile = sampleProfile(workoutDays = setOf(0, 1, 3, 4))
        MarkGymDayUseCase(repo, { wednesday }, zone)()
        val view = ObserveHistoryUseCase(repo, FakeProfiles(profile), { wednesday }, zone)().first()
        assertEquals(4, view.stats.weeklyTarget)
        assertEquals(1, view.stats.thisWeekDays)
        assertTrue(view.gymMarkedToday)
        assertEquals(1, view.recent.size)
    }

    @Test
    fun recentIsNewestFirstLimitedToTenAndDeleteWorks() = runTest {
        val repo = FakeHistory()
        repeat(12) { i -> repo.add(WorkoutLogEntry(0, d(1 + i), i.toLong(), LogKind.GYM, "w$i", "x", 10, 10)) }
        val view = ObserveHistoryUseCase(repo, FakeProfiles(null), { wednesday }, zone)().first()
        assertEquals(10, view.recent.size)
        assertEquals("w11", view.recent.first().name)
        DeleteLogUseCase(repo)(view.recent.first().id)
        assertEquals("w10", ObserveHistoryUseCase(repo, FakeProfiles(null), { wednesday }, zone)().first().recent.first().name)
        assertEquals(LogRulesDefault, ObserveHistoryUseCase(repo, FakeProfiles(null), { wednesday }, zone)().first().stats.weeklyTarget)
    }

    private val LogRulesDefault = 3
}
