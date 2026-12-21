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
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Dependency wiring. Water is stored in SQLite via SQLDelight. `InMemoryWaterRepository` stays for tests. */
val appModule = module {
    single<SqlDriver> { createSqlDriver() }
    single { FitMateDatabase(get()) }
    single<WaterRepository> { SqlDelightWaterRepository(get()) }
    factory { AddWaterUseCase(get()) }
    factory { ObserveTodayWaterUseCase(get()) }
    viewModel { HydrationViewModel(get(), get()) }
    viewModel { HomeViewModel(get(), get()) }
}
