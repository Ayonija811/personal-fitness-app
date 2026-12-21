package com.ayonija.fitness.feature.hydration

import com.ayonija.fitness.feature.hydration.data.InMemoryWaterRepository
import com.ayonija.fitness.feature.hydration.domain.AddWaterResult
import com.ayonija.fitness.feature.hydration.domain.AddWaterUseCase
import com.ayonija.fitness.feature.hydration.domain.ObserveTodayWaterUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone

class WaterUseCasesTest {
    private val utc = TimeZone.UTC
    private val dayMillis = 24L * 60 * 60 * 1000
    private val noon = 1_800_000_000_000L - (1_800_000_000_000L % dayMillis) + 12 * 60 * 60 * 1000

    @Test
    fun rejectsZeroAndNegativeAmounts() = runTest {
        val repo = InMemoryWaterRepository { noon }
        val add = AddWaterUseCase(repo)
        assertIs<AddWaterResult.Invalid>(add(0))
        assertIs<AddWaterResult.Invalid>(add(-250))
        assertTrue(repo.entries.first().isEmpty())
    }

    @Test
    fun rejectsUnrealisticallyLargeAmount() = runTest {
        val repo = InMemoryWaterRepository { noon }
        assertIs<AddWaterResult.Invalid>(AddWaterUseCase(repo)(3001))
        assertTrue(repo.entries.first().isEmpty())
    }

    @Test
    fun savesValidAmount() = runTest {
        val repo = InMemoryWaterRepository { noon }
        assertEquals(AddWaterResult.Success, AddWaterUseCase(repo)(250))
        assertEquals(listOf(250), repo.entries.first().map { it.amountMl })
    }

    @Test
    fun todayOnlyCountsTodaysEntriesNewestFirst() = runTest {
        var clock = noon - dayMillis // yesterday
        val repo = InMemoryWaterRepository { clock }
        val add = AddWaterUseCase(repo)
        add(500) // yesterday
        clock = noon
        add(250)
        clock = noon + 1_000
        add(300)

        val today = ObserveTodayWaterUseCase(repo, nowMillis = { noon }, zone = { utc })().first()
        assertEquals(listOf(300, 250), today.map { it.amountMl })
    }
}
