package com.ayonija.fitness.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.auth.domain.AuthResult
import com.ayonija.fitness.feature.auth.domain.LoginUseCase
import com.ayonija.fitness.feature.auth.domain.SignUpUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirm: String = "",
    val errors: List<String> = emptyList(),
    val busy: Boolean = false,
    val done: Boolean = false,
    /** Set right after sign-up: shown once before the user continues. */
    val recoveryCode: String? = null,
)

sealed interface AuthEvent {
    data class Name(val text: String) : AuthEvent
    data class Email(val text: String) : AuthEvent
    data class Password(val text: String) : AuthEvent
    data class Confirm(val text: String) : AuthEvent
    data object Submit : AuthEvent
    data object RecoverySaved : AuthEvent
}

/** One instance per screen mode (sign up or sign in), see the `key` used by the screen. */
class AuthViewModel(
    private val signUp: SignUpUseCase,
    private val login: LoginUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun onEvent(event: AuthEvent, isSignUp: Boolean) {
        when (event) {
            is AuthEvent.Name -> _state.update { it.copy(name = event.text.take(50), errors = emptyList()) }
            is AuthEvent.Email -> _state.update { it.copy(email = event.text.take(120), errors = emptyList()) }
            is AuthEvent.Password -> _state.update { it.copy(password = event.text.take(64), errors = emptyList()) }
            is AuthEvent.Confirm -> _state.update { it.copy(confirm = event.text.take(64), errors = emptyList()) }
            AuthEvent.Submit -> submit(isSignUp)
            AuthEvent.RecoverySaved -> _state.update { it.copy(recoveryCode = null, done = true) }
        }
    }

    private fun submit(isSignUp: Boolean) {
        val s = _state.value
        if (s.busy) return
        _state.update { it.copy(busy = true, errors = emptyList()) }
        viewModelScope.launch {
            val result = if (isSignUp) signUp(s.name, s.email, s.password, s.confirm) else login(s.email, s.password)
            _state.update {
                when (result) {
                    is AuthResult.Success -> it.copy(busy = false, done = result.recoveryCode == null, recoveryCode = result.recoveryCode, password = "", confirm = "")
                    is AuthResult.Invalid -> it.copy(busy = false, errors = result.errors)
                }
            }
        }
    }
}
