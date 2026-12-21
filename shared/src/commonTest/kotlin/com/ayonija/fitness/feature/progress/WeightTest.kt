package com.ayonija.fitness.feature.progress

import com.ayonija.fitness.feature.profile.domain.ProfileRepository
import com.ayonija.fitness.feature.profile.domain.UserProfile
import com.ayonija.fitness.feature.profile.sampleProfile
import com.ayonija.fitness.feature.progress.domain.LogWeightResult
import com.ayonija.fitness.feature.progress.domain.LogWeightUseCase
import com.ayonija.fitness.feature.progress.domain.ObserveWeightSummaryUseCase
import com.ayonija.fitness.feature.progress.domain.WeightCalculator
import com.ayonija.fitness.feature.progress.domain.WeightEntry
import com.ayonija.fitness.feature.progress.domain.WeightRange
import com.ayonija.fitness.feature.progress.domain.WeightRepository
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
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

private class FakeWeights : WeightRepository {
    val state = MutableStateFlow<List<WeightEntry>>(emptyList())
    override val entries: Flow<List<WeightEntry>> = state
    override suspend fun save(entry: WeightEntry) { state.value = state.value.filterNot { it.date == entry.date } + entry }
    override suspend fun delete(entry: WeightEntry) { state.value = state.value.filterNot { it.date == entry.date } }
}

private class FakeProfiles(p: UserProfile?) : ProfileRepository {
    override val profile = MutableStateFlow(p)
    override suspend fun save(profile: UserProfile) { this.profile.value = profile }
}

class WeightTest {
    private val wednesday = 1_798_027_200_000L // 2026-12-23 12:00 UTC
    private val today = LocalDate(2026, 12, 23)
    private fun e(day: Int, kg: Double, month: Int = 12) = WeightEntry(LocalDate(2026, month, day), kg)

    @Test
    fun rejectsImplausibleWeights() = runTest {
        val repo = FakeWeights()
        val log = LogWeightUseCase(repo, FakeProfiles(sampleProfile()), { wednesday }, { TimeZone.UTC })
        listOf(null, 10.0, 29.9, 300.1, Double.NaN).forEach { assertIs<LogWeightResult.Invalid>(log(it)) }
        assertTrue(repo.state.value.isEmpty())
    }

    @Test
    fun savesRoundedWeightForTodayAndUpdatesProfile() = runTest {
        val repo = FakeWeights()
        val profiles = FakeProfiles(sampleProfile()) // 58.5 kg
        val log = LogWeightUseCase(repo, profiles, { wednesday }, { TimeZone.UTC })
        assertEquals(LogWeightResult.Success, log(57.84))
        assertEquals(WeightEntry(today, 57.8), repo.state.value.single())
        assertEquals(57.8, profiles.profile.value!!.weightKg)
        log(57.5) // same day replaces
        assertEquals(listOf(57.5), repo.state.value.map { it.kg })
    }

    @Test
    fun loggingWithoutProfileStillSavesTheEntry() = runTest {
        val repo = FakeWeights()
        assertEquals(LogWeightResult.Success, LogWeightUseCase(repo, FakeProfiles(null), { wednesday }, { TimeZone.UTC })(70.0))
        assertEquals(1, repo.state.value.size)
    }

    @Test
    fun losingWeightTowardTheTargetIsGood() {
        val s = WeightCalculator.summary(listOf(e(1, 70.0), e(15, 68.0), e(23, 66.5)), 66.5, 60.0, today, WeightRange.MONTH)
        assertEquals(66.5, s.currentKg)
        assertEquals(-3.5, s.changeKg!!, 0.0001)
        assertEquals(true, s.changeIsGood)
        assertEquals(listOf(70f, 68f, 66.5f), s.points)
        assertTrue(s.hasChart)
        assertEquals(0.35f, s.goalProgress, 0.001f) // 3.5 of 10 kg
    }

    @Test
    fun gainingWhenTheTargetIsLowerIsNotGood() {
        val s = WeightCalculator.summary(listOf(e(10, 70.0), e(23, 71.0)), 71.0, 60.0, today, WeightRange.MONTH)
        assertEquals(false, s.changeIsGood)
        assertEquals(0f, s.goalProgress) // went the wrong way, clamped
    }

    @Test
    fun muscleGainTargetAboveCurrentCountsUpAsGood() {
        val s = WeightCalculator.summary(listOf(e(1, 55.0), e(23, 56.0)), 56.0, 60.0, today, WeightRange.MONTH)
        assertEquals(true, s.changeIsGood)
        assertEquals(0.2f, s.goalProgress, 0.001f)
    }

    @Test
    fun rangeFiltersPointsButProgressUsesTheFirstEverEntry() {
        val entries = listOf(e(1, 72.0, month = 9), e(20, 70.0), e(23, 69.0))
        val week = WeightCalculator.summary(entries, 69.0, 60.0, today, WeightRange.WEEK)
        assertEquals(listOf(70f, 69f), week.points)
        assertEquals(-1.0, week.changeKg!!, 0.0001)
        assertEquals(0.25f, week.goalProgress, 0.001f) // 3 of 12 kg from the first entry
        assertEquals(3, WeightCalculator.summary(entries, 69.0, 60.0, today, WeightRange.YEAR).points.size)
    }

    @Test
    fun noEntriesFallsBackToProfileWeightWithoutChart() {
        val s = WeightCalculator.summary(emptyList(), 58.5, 55.0, today, WeightRange.MONTH)
        assertEquals(58.5, s.currentKg)
        assertNull(s.changeKg)
        assertNull(s.changeIsGood)
        assertFalse(s.hasChart)
        assertFalse(s.loggedToday)
        assertEquals(0f, s.goalProgress)
    }

    @Test
    fun singleEntryHasNoChange() {
        val s = WeightCalculator.summary(listOf(e(23, 60.0)), 60.0, 55.0, today, WeightRange.WEEK)
        assertNull(s.changeKg)
        assertFalse(s.hasChart)
        assertTrue(s.loggedToday)
    }

    @Test
    fun alreadyAtTargetIsFullProgress() {
        assertEquals(1f, WeightCalculator.summary(listOf(e(23, 60.0)), 60.0, 60.0, today, WeightRange.WEEK).goalProgress)
    }

    @Test
    fun entriesOutOfOrderAndFutureDatesAreHandled() {
        val s = WeightCalculator.summary(listOf(e(23, 66.0), e(10, 70.0), e(30, 99.0)), 66.0, 60.0, today, WeightRange.MONTH)
        assertEquals(listOf(70f, 66f), s.points) // the future entry is not charted
    }

    @Test
    fun observeUseCaseCombinesEntriesAndProfile() = runTest {
        val repo = FakeWeights()
        repo.save(e(10, 70.0)); repo.save(e(23, 68.0))
        val observe = ObserveWeightSummaryUseCase(repo, FakeProfiles(sampleProfile().copy(weightKg = 68.0, targetWeightKg = 60.0)), { wednesday }, { TimeZone.UTC })
        assertEquals(68.0, observe(WeightRange.MONTH).first()!!.currentKg)
        assertNull(ObserveWeightSummaryUseCase(repo, FakeProfiles(null), { wednesday }, { TimeZone.UTC })(WeightRange.MONTH).first())
    }
}
