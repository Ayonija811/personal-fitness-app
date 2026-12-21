package com.ayonija.fitness.feature.nutrition

import com.ayonija.fitness.feature.nutrition.domain.AddMealResult
import com.ayonija.fitness.feature.nutrition.domain.AddMealUseCase
import com.ayonija.fitness.feature.nutrition.domain.DeleteMealUseCase
import com.ayonija.fitness.feature.nutrition.domain.FoodCatalog
import com.ayonija.fitness.feature.nutrition.domain.MealEntry
import com.ayonija.fitness.feature.nutrition.domain.MealRepository
import com.ayonija.fitness.feature.nutrition.domain.MealType
import com.ayonija.fitness.feature.nutrition.domain.NutritionTotals
import com.ayonija.fitness.feature.nutrition.domain.ObserveTodayDiaryUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone

private class FakeMeals : MealRepository {
    private val state = MutableStateFlow<List<MealEntry>>(emptyList())
    private var nextId = 1L
    override val entries: Flow<List<MealEntry>> = state.map { it }
    override suspend fun add(entry: MealEntry) { state.value = state.value + entry.copy(id = nextId++) }
    override suspend fun delete(id: Long) { state.value = state.value.filterNot { it.id == id } }
}

class MealUseCasesTest {
    private val dayMillis = 24L * 60 * 60 * 1000
    private val noon = 1_800_000_000_000L - (1_800_000_000_000L % dayMillis) + 12 * 60 * 60 * 1000
    private val roti = FoodCatalog.byId("roti")!!
    private val dal = FoodCatalog.byId("dal")!!

    @Test
    fun totalsAreServingsTimesFoodValues() {
        val t = NutritionTotals.of(roti, 2.0)
        assertEquals(220.0, t.kcal, 0.001)
        assertEquals(7.0, t.proteinG, 0.001)
        assertEquals(40.0, t.carbsG, 0.001)
    }

    @Test
    fun rejectsBadServings() = runTest {
        val repo = FakeMeals()
        val add = AddMealUseCase(repo) { noon }
        assertIs<AddMealResult.Invalid>(add(roti, MealType.LUNCH, 0.0))
        assertIs<AddMealResult.Invalid>(add(roti, MealType.LUNCH, 21.0))
        assertTrue(repo.entries.first().isEmpty())
    }

    @Test
    fun diaryGroupsByMealAndSumsOnlyToday() = runTest {
        var clock = noon - dayMillis
        val repo = FakeMeals()
        val add = AddMealUseCase(repo) { clock }
        add(dal, MealType.DINNER, 1.0) // yesterday: must not count
        clock = noon
        add(roti, MealType.LUNCH, 2.0)
        clock = noon + 1_000
        add(dal, MealType.LUNCH, 1.0)
        add(FoodCatalog.byId("banana")!!, MealType.SNACKS, 1.0)

        val diary = ObserveTodayDiaryUseCase(repo, { noon }, { TimeZone.UTC })().first()
        assertEquals(220.0 + 150.0 + 105.0, diary.totals.kcal, 0.001)
        assertEquals(MealType.entries, diary.sections.map { it.mealType }) // all four, in order
        assertEquals(listOf("roti", "dal"), diary.sections.first { it.mealType == MealType.LUNCH }.entries.map { it.foodId })
        assertTrue(diary.sections.first { it.mealType == MealType.DINNER }.entries.isEmpty())
        assertEquals(370.0, diary.sections.first { it.mealType == MealType.LUNCH }.kcal, 0.001)
    }

    @Test
    fun deleteRemovesTheEntry() = runTest {
        val repo = FakeMeals()
        AddMealUseCase(repo) { noon }(roti, MealType.LUNCH, 1.0)
        val id = repo.entries.first().single().id
        DeleteMealUseCase(repo)(id)
        assertTrue(repo.entries.first().isEmpty())
    }

    @Test
    fun servingsLabelDropsTrailingZero() {
        assertEquals("1", formatServings(1.0))
        assertEquals("1.5", formatServings(1.5))
        assertEquals("10", formatServings(10.0))
    }
}
