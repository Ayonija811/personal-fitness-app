package com.ayonija.fitness.feature.onboarding

import androidx.lifecycle.ViewModel
import com.ayonija.fitness.feature.profile.domain.ObserveProfileUseCase

/** Decides where the app starts: straight to Home if setup is already done. */
class AppStartViewModel(private val observeProfile: ObserveProfileUseCase) : ViewModel() {
    suspend fun hasProfile(): Boolean = observeProfile.hasProfile()
}
