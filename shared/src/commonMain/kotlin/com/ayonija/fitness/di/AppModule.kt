package com.ayonija.fitness.di

import com.ayonija.fitness.feature.home.HomeViewModel
import com.ayonija.fitness.feature.hydration.HydrationViewModel
import app.cash.sqldelight.db.SqlDriver
import com.ayonija.fitness.core.database.createSqlDriver
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.hydration.data.SqlDelightWaterRepository
import com.ayonija.fitness.feature.hydration.domain.AddWaterUseCase
import com.ayonija.fitness.feature.hydration.domain.ObserveTodayWaterUseCase
import com.ayonija.fitness.feature.hydration.domain.WaterRepository
import com.ayonija.fitness.feature.nutrition.AddFoodViewModel
import com.ayonija.fitness.feature.nutrition.NutritionGoalsViewModel
import com.ayonija.fitness.feature.nutrition.NutritionViewModel
import com.ayonija.fitness.feature.nutrition.PhotoMealViewModel
import com.ayonija.fitness.feature.nutrition.data.SqlDelightMealRepository
import com.ayonija.fitness.feature.nutrition.domain.AddMealUseCase
import com.ayonija.fitness.feature.nutrition.domain.DeleteMealUseCase
import com.ayonija.fitness.feature.nutrition.domain.MealRepository
import com.ayonija.fitness.feature.nutrition.domain.ObserveTodayDiaryUseCase
import com.ayonija.fitness.feature.nutrition.domain.SearchFoodsUseCase
import com.ayonija.fitness.feature.nutrition.data.SqlDelightNutritionGoalsRepository
import com.ayonija.fitness.feature.nutrition.domain.NutritionGoalsRepository
import com.ayonija.fitness.feature.nutrition.domain.ObserveNutritionPlanUseCase
import com.ayonija.fitness.feature.nutrition.domain.SaveNutritionGoalsUseCase
import com.ayonija.fitness.feature.nutrition.domain.UseRecommendedGoalsUseCase
import com.ayonija.fitness.feature.onboarding.AppStartViewModel
import com.ayonija.fitness.feature.onboarding.SetupViewModel
import com.ayonija.fitness.feature.profile.data.SqlDelightProfileRepository
import com.ayonija.fitness.feature.profile.domain.ObserveProfileUseCase
import com.ayonija.fitness.feature.profile.domain.ProfileRepository
import com.ayonija.fitness.feature.profile.domain.SaveProfileUseCase
import com.ayonija.fitness.feature.workout.WorkoutSessionViewModel
import com.ayonija.fitness.feature.workout.WorkoutViewModel
import com.ayonija.fitness.feature.workout.data.SqlDelightWeekRepository
import com.ayonija.fitness.feature.workout.domain.ObserveWeekUseCase
import com.ayonija.fitness.feature.workout.domain.SaveWeekAdjustmentsUseCase
import com.ayonija.fitness.feature.workout.domain.WeekRepository
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Dependency wiring. Water is stored in SQLite via SQLDelight. `InMemoryWaterRepository` stays for tests. */
val appModule = module {
    single<SqlDriver> { createSqlDriver() }
    single { FitMateDatabase(get()) }
    single<WaterRepository> { SqlDelightWaterRepository(get()) }
    single<ProfileRepository> { SqlDelightProfileRepository(get()) }
    single<NutritionGoalsRepository> { SqlDelightNutritionGoalsRepository(get()) }
    factory { ObserveNutritionPlanUseCase(get(), get()) }
    factory { SaveNutritionGoalsUseCase(get()) }
    factory { UseRecommendedGoalsUseCase(get()) }
    viewModel { NutritionGoalsViewModel(get(), get(), get()) }
    single<MealRepository> { SqlDelightMealRepository(get()) }
    factory { AddMealUseCase(get()) }
    factory { DeleteMealUseCase(get()) }
    factory { SearchFoodsUseCase() }
    factory { ObserveTodayDiaryUseCase(get()) }
    viewModel { NutritionViewModel(get(), get(), get()) }
    viewModel { PhotoMealViewModel(get(), get(), get()) }
    viewModel { AddFoodViewModel(get(), get()) }
    single<WeekRepository> { SqlDelightWeekRepository(get()) }
    factory { ObserveWeekUseCase(get(), get()) }
    factory { SaveWeekAdjustmentsUseCase(get()) }
    viewModel { WorkoutViewModel(get(), get()) }
    viewModel { WorkoutSessionViewModel(get()) }
    factory { SaveProfileUseCase(get()) }
    factory { ObserveProfileUseCase(get()) }
    viewModel { SetupViewModel(get()) }
    viewModel { AppStartViewModel(get()) }
    factory { AddWaterUseCase(get()) }
    factory { ObserveTodayWaterUseCase(get()) }
    viewModel { HydrationViewModel(get(), get()) }
    viewModel { HomeViewModel(get(), get()) }
}
