package com.ayonija.fitness.di

import com.ayonija.fitness.feature.auth.RecoveryCodeViewModel
import com.ayonija.fitness.feature.auth.ResetPasswordViewModel
import com.ayonija.fitness.feature.auth.domain.CreateRecoveryCodeUseCase
import com.ayonija.fitness.feature.auth.domain.ResetPasswordUseCase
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
import com.ayonija.fitness.feature.chat.ChatViewModel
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
import com.ayonija.fitness.feature.attendance.AttendanceViewModel
import com.ayonija.fitness.feature.attendance.LogActivityViewModel
import com.ayonija.fitness.feature.history.data.SqlDelightHistoryRepository
import com.ayonija.fitness.feature.history.domain.DeleteLogUseCase
import com.ayonija.fitness.feature.history.domain.HistoryRepository
import com.ayonija.fitness.feature.history.domain.LogActivityUseCase
import com.ayonija.fitness.feature.history.domain.LogSessionUseCase
import com.ayonija.fitness.feature.history.domain.MarkGymDayUseCase
import com.ayonija.fitness.feature.history.domain.ObserveHistoryUseCase
import com.ayonija.fitness.feature.progress.LogWeightViewModel
import com.ayonija.fitness.feature.progress.ProgressViewModel
import com.ayonija.fitness.feature.progress.data.SqlDelightWeightRepository
import com.ayonija.fitness.feature.progress.domain.LogWeightUseCase
import com.ayonija.fitness.feature.progress.domain.ObserveWeightSummaryUseCase
import com.ayonija.fitness.feature.progress.domain.WeightRepository
import com.ayonija.fitness.feature.recipes.RecipesViewModel
import com.ayonija.fitness.feature.recipes.data.SqlDelightRecipeFavoritesRepository
import com.ayonija.fitness.feature.recipes.domain.ObserveCaloriesLeftUseCase
import com.ayonija.fitness.feature.recipes.domain.RecipeFavoritesRepository
import com.ayonija.fitness.feature.recipes.domain.ToggleFavouriteUseCase
import com.ayonija.fitness.feature.settings.AccountViewModel
import com.ayonija.fitness.feature.settings.SettingsViewModel
import com.ayonija.fitness.feature.settings.data.SqlDelightSettingsRepository
import com.ayonija.fitness.feature.settings.domain.SettingsRepository
import com.ayonija.fitness.feature.reminders.ReminderScheduler
import com.ayonija.fitness.feature.reminders.createReminderScheduler
import com.ayonija.fitness.feature.auth.AuthViewModel
import com.ayonija.fitness.feature.auth.data.SqlDelightAuthRepository
import com.ayonija.fitness.feature.auth.domain.AuthRepository
import com.ayonija.fitness.feature.auth.domain.LoginUseCase
import com.ayonija.fitness.feature.auth.domain.LogoutUseCase
import com.ayonija.fitness.feature.auth.domain.ObserveAccountUseCase
import com.ayonija.fitness.feature.auth.domain.SignUpUseCase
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
    viewModel { PhotoMealViewModel(get(), get(), get(), get()) }
    viewModel { AddFoodViewModel(get(), get(), get()) }
    single<RecipeFavoritesRepository> { SqlDelightRecipeFavoritesRepository(get()) }
    factory { ToggleFavouriteUseCase(get()) }
    factory { ObserveCaloriesLeftUseCase(get(), get()) }
    viewModel { RecipesViewModel(get(), get(), get(), get()) }
    single<ReminderScheduler> { createReminderScheduler() }
    single<SettingsRepository> { SqlDelightSettingsRepository(get()) }
    viewModel { SettingsViewModel(get()) }
    single<WeekRepository> { SqlDelightWeekRepository(get()) }
    factory { ObserveWeekUseCase(get(), get()) }
    factory { SaveWeekAdjustmentsUseCase(get()) }
    viewModel { WorkoutViewModel(get(), get()) }
    viewModel { WorkoutSessionViewModel(get(), get()) }
    single<HistoryRepository> { SqlDelightHistoryRepository(get()) }
    factory { LogSessionUseCase(get()) }
    factory { LogActivityUseCase(get(), get()) }
    factory { MarkGymDayUseCase(get()) }
    factory { DeleteLogUseCase(get()) }
    factory { ObserveHistoryUseCase(get(), get()) }
    viewModel { AttendanceViewModel(get(), get(), get()) }
    viewModel { LogActivityViewModel(get()) }
    viewModel { ProgressViewModel(get(), get(), get()) }
    single<WeightRepository> { SqlDelightWeightRepository(get()) }
    factory { LogWeightUseCase(get(), get()) }
    factory { ObserveWeightSummaryUseCase(get(), get()) }
    viewModel { LogWeightViewModel(get(), get()) }
    viewModel { ChatViewModel(get(), get(), get(), get(), get(), get(), get(), get()) }
    factory { SaveProfileUseCase(get()) }
    factory { ObserveProfileUseCase(get()) }
    viewModel { SetupViewModel(get(), get(), get()) }
    single<AuthRepository> { SqlDelightAuthRepository(get()) }
    factory { SignUpUseCase(get()) }
    single { LoginUseCase(get()) }
    factory { LogoutUseCase(get()) }
    single { ResetPasswordUseCase(get()) }
    single { CreateRecoveryCodeUseCase(get()) }
    viewModel { ResetPasswordViewModel(get()) }
    viewModel { RecoveryCodeViewModel(get()) }
    factory { ObserveAccountUseCase(get()) }
    viewModel { AuthViewModel(get(), get()) }
    viewModel { AccountViewModel(get()) }
    viewModel { AppStartViewModel(get(), get()) }
    factory { AddWaterUseCase(get()) }
    factory { ObserveTodayWaterUseCase(get()) }
    viewModel { HydrationViewModel(get(), get()) }
    viewModel { HomeViewModel(get(), get()) }
}
