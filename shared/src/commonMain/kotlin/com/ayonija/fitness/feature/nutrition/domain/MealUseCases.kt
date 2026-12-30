package com.ayonija.fitness.feature.nutrition.domain

import com.ayonija.fitness.feature.profile.domain.Allergen
import com.ayonija.fitness.feature.profile.domain.Diet
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

sealed interface AddMealResult {
    data object Success : AddMealResult
    data class Invalid(val reason: String) : AddMealResult
}

object MealRules {
    const val MIN_SERVINGS = 0.5
    const val MAX_SERVINGS = 20.0
}

class AddMealUseCase(
    private val repository: MealRepository,
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) {
    suspend operator fun invoke(food: FoodItem, mealType: MealType, servings: Double): AddMealResult {
        if (servings < MealRules.MIN_SERVINGS) return AddMealResult.Invalid("Servings must be at least ${MealRules.MIN_SERVINGS}")
        if (servings > MealRules.MAX_SERVINGS) return AddMealResult.Invalid("That is a lot of servings. Max is ${MealRules.MAX_SERVINGS.toInt()}")
        repository.add(
            MealEntry(
                id = 0,
                mealType = mealType,
                foodId = food.id,
                foodName = food.name,
                emoji = food.emoji,
                servings = servings,
                totals = NutritionTotals.of(food, servings),
                epochMillis = nowMillis(),
            ),
        )
        return AddMealResult.Success
    }
}

class DeleteMealUseCase(private val repository: MealRepository) {
    suspend operator fun invoke(id: Long) = repository.delete(id)
}

class SearchFoodsUseCase {
    operator fun invoke(query: String, diet: Diet = Diet.NON_VEGETARIAN, avoid: Set<Allergen> = emptySet()): List<FoodItem> =
        FoodCatalog.search(query, diet, avoid)
}

/** Today's food diary: grand totals plus the four meal sections (always all four, even when empty). */
class ObserveTodayDiaryUseCase(
    private val repository: MealRepository,
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    private val zone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) {
    operator fun invoke(): Flow<DiarySummary> = repository.entries.map { all ->
        val tz = zone()
        val today = Instant.fromEpochMilliseconds(nowMillis()).toLocalDateTime(tz).date
        val todays = all.filter { Instant.fromEpochMilliseconds(it.epochMillis).toLocalDateTime(tz).date == today }
        DiarySummary(
            totals = todays.fold(NutritionTotals.ZERO) { acc, e -> acc + e.totals },
            sections = MealType.entries.map { type ->
                MealSection(type, todays.filter { it.mealType == type }.sortedBy { it.epochMillis })
            },
        )
    }
}
