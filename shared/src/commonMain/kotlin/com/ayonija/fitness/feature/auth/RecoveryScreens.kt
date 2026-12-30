package com.ayonija.fitness.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.FitTextField
import com.ayonija.fitness.core.designsystem.components.PrimaryButton
import com.ayonija.fitness.core.designsystem.components.ScreenHeader
import com.ayonija.fitness.feature.auth.domain.CreateRecoveryCodeUseCase
import com.ayonija.fitness.feature.auth.domain.RecoveryResult
import com.ayonija.fitness.feature.auth.domain.ResetPasswordUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

/** Shows a recovery code once, with the warnings that matter. Used after sign-up, reset and "new code". */
@Composable
fun RecoveryCodePanel(code: String, buttonLabel: String, onContinue: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Text("Save your recovery code", style = MaterialTheme.typography.headlineMedium)
        Text(
            "FitMate has no online account, so this code is the only way to reset a forgotten password. " +
                "Write it down or take a screenshot and keep it somewhere safe. It is shown only once.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FitCard {
            SelectionContainer {
                Text(code, fontSize = 26.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.fillMaxWidth())
            }
        }
        Text(
            "Anyone who has your phone and this code can change your password, so do not share it. Using the code creates a new one.",
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        PrimaryButton(buttonLabel, onContinue)
    }
}

data class ResetUiState(
    val email: String = "",
    val code: String = "",
    val password: String = "",
    val confirm: String = "",
    val errors: List<String> = emptyList(),
    val busy: Boolean = false,
    val newCode: String? = null,
)

class ResetPasswordViewModel(private val reset: ResetPasswordUseCase) : ViewModel() {
    private val _state = MutableStateFlow(ResetUiState())
    val state: StateFlow<ResetUiState> = _state.asStateFlow()

    fun email(v: String) = _state.update { it.copy(email = v.take(120), errors = emptyList()) }
    fun code(v: String) = _state.update { it.copy(code = v.take(24), errors = emptyList()) }
    fun password(v: String) = _state.update { it.copy(password = v.take(64), errors = emptyList()) }
    fun confirm(v: String) = _state.update { it.copy(confirm = v.take(64), errors = emptyList()) }

    fun submit() {
        val s = _state.value
        if (s.busy) return
        _state.update { it.copy(busy = true, errors = emptyList()) }
        viewModelScope.launch {
            val result = reset(s.email, s.code, s.password, s.confirm)
            _state.update {
                when (result) {
                    is RecoveryResult.Success -> it.copy(busy = false, newCode = result.newCode, password = "", confirm = "", code = "")
                    is RecoveryResult.Invalid -> it.copy(busy = false, errors = result.errors)
                }
            }
        }
    }
}

@Composable
fun ResetPasswordScreen(onBack: () -> Unit, onDone: () -> Unit, viewModel: ResetPasswordViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.xl), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        ScreenHeader(title = "", onBack = if (state.newCode == null) onBack else onDone)
        val newCode = state.newCode
        if (newCode != null) {
            Text("Password changed ✓", style = MaterialTheme.typography.headlineLarge)
            Text("Your old recovery code no longer works. Here is your new one.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            RecoveryCodePanel(newCode, "I've saved it, go to Sign In", onDone)
            return@Column
        }
        Text("Reset password", style = MaterialTheme.typography.headlineLarge)
        Text("Enter your email and the recovery code you saved when you made your account.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FitTextField(state.email, viewModel::email, "Email Address", "✉️")
        FitTextField(state.code, viewModel::code, "Recovery code (XXXX-XXXX-XXXX-XXXX)", "🔑")
        FitTextField(state.password, viewModel::password, "New password", "🔒", isPassword = true)
        FitTextField(state.confirm, viewModel::confirm, "Confirm new password", "🔒", isPassword = true)
        state.errors.forEach { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
        PrimaryButton("Reset password", viewModel::submit, enabled = !state.busy)
        Text(
            "No code? Without it a password cannot be reset, because FitMate has no server. You can create a new account only after clearing the app's data, which deletes everything on this phone.",
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

data class NewCodeUiState(val password: String = "", val errors: List<String> = emptyList(), val busy: Boolean = false, val code: String? = null)

class RecoveryCodeViewModel(private val create: CreateRecoveryCodeUseCase) : ViewModel() {
    private val _state = MutableStateFlow(NewCodeUiState())
    val state: StateFlow<NewCodeUiState> = _state.asStateFlow()

    fun password(v: String) = _state.update { it.copy(password = v.take(64), errors = emptyList()) }

    fun submit() {
        val s = _state.value
        if (s.busy) return
        _state.update { it.copy(busy = true, errors = emptyList()) }
        viewModelScope.launch {
            val result = create(s.password)
            _state.update {
                when (result) {
                    is RecoveryResult.Success -> it.copy(busy = false, code = result.newCode, password = "")
                    is RecoveryResult.Invalid -> it.copy(busy = false, errors = result.errors)
                }
            }
        }
    }
}

/** Profile > Recovery code: make a first code (older accounts) or replace a lost one. Needs the password. */
@Composable
fun RecoveryCodeScreen(onBack: () -> Unit, viewModel: RecoveryCodeViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        ScreenHeader("Recovery code", onBack = onBack)
        val code = state.code
        if (code != null) {
            RecoveryCodePanel(code, "Done", onBack)
            return@Column
        }
        Text(
            "A recovery code lets you reset a forgotten password. Making a new code cancels the old one. Enter your password to continue.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FitTextField(state.password, viewModel::password, "Current password", "🔒", isPassword = true)
        state.errors.forEach { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
        PrimaryButton("Create new code", viewModel::submit, enabled = !state.busy && state.password.isNotEmpty())
    }
}
