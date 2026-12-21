package com.ayonija.fitness.di

import com.ayonija.fitness.feature.home.HomeViewModel
import com.ayonija.fitness.feature.hydration.HydrationViewModel
import com.ayonija.fitness.feature.hydration.data.InMemoryWaterRepository
import com.ayonija.fitness.feature.hydration.domain.AddWaterUseCase
import com.ayonija.fitness.feature.hydration.domain.ObserveTodayWaterUseCase
import com.ayonija.fitness.feature.hydration.domain.WaterRepository
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Dependency wiring. Swap `InMemoryWaterRepository` for the SQLDelight one here when the database lands. */
val appModule = module {
    single<WaterRepository> { InMemoryWaterRepository() }
    factory { AddWaterUseCase(get()) }
    factory { ObserveTodayWaterUseCase(get()) }
    viewModel { HydrationViewModel(get(), get()) }
    viewModel { HomeViewModel(get(), get()) }
}
