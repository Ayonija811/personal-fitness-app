package com.ayonija.fitness.feature.onboarding

import androidx.lifecycle.ViewModel
import com.ayonija.fitness.feature.auth.domain.ObserveAccountUseCase
import com.ayonija.fitness.feature.auth.domain.StartDestination
import com.ayonija.fitness.feature.auth.domain.decideStart
import com.ayonija.fitness.feature.profile.domain.ObserveProfileUseCase

/** Decides where the app starts, from what is saved on the device. */
class AppStartViewModel(
    private val observeProfile: ObserveProfileUseCase,
    private val account: ObserveAccountUseCase,
) : ViewModel() {
    suspend fun hasProfile(): Boolean = observeProfile.hasProfile()

    suspend fun destination(): StartDestination = decideStart(
        hasProfile = observeProfile.hasProfile(),
        signedIn = account.isSignedIn(),
        hasAccounts = account.hasAccounts(),
    )
}
