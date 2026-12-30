package com.ayonija.fitness.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.auth.domain.Account
import com.ayonija.fitness.feature.auth.domain.ObserveAccountUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class AccountViewModel(observeAccount: ObserveAccountUseCase) : ViewModel() {
    val account: StateFlow<Account?> = observeAccount().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
