package com.ayonija.fitness.feature.onboarding

import com.ayonija.fitness.feature.auth.RecoveryCodePanel
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ayonija.fitness.feature.auth.AuthEvent
import com.ayonija.fitness.feature.auth.AuthViewModel
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.FitMateLogo
import com.ayonija.fitness.core.designsystem.components.FitTextField
import com.ayonija.fitness.core.designsystem.components.OutlineButton
import com.ayonija.fitness.core.designsystem.components.PrimaryButton
import com.ayonija.fitness.core.designsystem.components.ScreenHeader
import com.ayonija.fitness.core.designsystem.components.WaveBackground
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onDone: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1500)
        onDone()
    }
    Box(Modifier.fillMaxSize()) {
        WaveBackground(Modifier.align(Alignment.BottomCenter))
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            FitMateLogo()
            Spacer(Modifier.height(Spacing.lg))
            Text("FitMate", style = MaterialTheme.typography.headlineLarge.copy(fontSize = 40.sp), color = MaterialTheme.colorScheme.onBackground)
            Text("Be Healthier. Happier.", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}

private data class OnboardingPage(val emoji: String, val title: String, val subtitle: String)

private val pages = listOf(
    OnboardingPage("🧘‍♀️", "Track Your Workouts", "Follow personalized workout plans"),
    OnboardingPage("🥗", "Eat Healthy", "Log your meals and meet your nutrition goals"),
    OnboardingPage("💧", "Stay Hydrated", "Track your water intake every day"),
)

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    val current = pages[page]
    Column(Modifier.fillMaxSize().padding(Spacing.xl), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Text("Skip", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clickable(onClick = onFinish).padding(Spacing.sm))
        }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Box(Modifier.size(220.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                Text(current.emoji, fontSize = 110.sp)
            }
            Spacer(Modifier.height(Spacing.xl))
            Text(current.title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(Spacing.sm))
            Text(current.subtitle, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            pages.indices.forEach { i ->
                Box(
                    Modifier.size(if (i == page) 24.dp else 8.dp, 8.dp).clip(CircleShape)
                        .background(if (i == page) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer),
                )
            }
        }
        Spacer(Modifier.height(Spacing.xl))
        PrimaryButton(
            text = if (page == pages.lastIndex) "Get Started" else "Next",
            onClick = { if (page == pages.lastIndex) onFinish() else page++ },
        )
    }
}

/** Login / Create Account. The account lives only on this device (no cloud sync yet). */
@Composable
fun AuthScreen(
    isSignUp: Boolean,
    onSubmit: () -> Unit,
    onSwitch: () -> Unit,
    onBack: () -> Unit,
    onForgotPassword: () -> Unit = {},
    viewModel: AuthViewModel = koinViewModel(key = if (isSignUp) "auth-sign-up" else "auth-sign-in"),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.done) { if (state.done) onSubmit() }
    val name = state.name
    val email = state.email
    val password = state.password
    state.recoveryCode?.let { code ->
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.xl, vertical = Spacing.xl)) {
            RecoveryCodePanel(code, "I've saved it, continue") { viewModel.onEvent(AuthEvent.RecoverySaved, isSignUp) }
        }
        return
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.xl)) {
        ScreenHeader(title = "", onBack = onBack)
        Spacer(Modifier.height(Spacing.lg))
        Text(if (isSignUp) "Create Account" else "Welcome Back 👋", style = MaterialTheme.typography.headlineLarge)
        Text(
            if (isSignUp) "Start your fitness journey" else "Sign in to continue",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Spacing.xl))
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            if (isSignUp) FitTextField(name, { viewModel.onEvent(AuthEvent.Name(it), isSignUp) }, "Full Name", "👤")
            FitTextField(email, { viewModel.onEvent(AuthEvent.Email(it), isSignUp) }, "Email Address", "✉️")
            FitTextField(password, { viewModel.onEvent(AuthEvent.Password(it), isSignUp) }, "Password", "🔒", isPassword = true)
            if (isSignUp) FitTextField(state.confirm, { viewModel.onEvent(AuthEvent.Confirm(it), isSignUp) }, "Confirm Password", "🔒", isPassword = true)
        }
        Spacer(Modifier.height(Spacing.xl))
        state.errors.forEach {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = Spacing.xs))
        }
        PrimaryButton(if (isSignUp) "Sign Up" else "Sign In", { viewModel.onEvent(AuthEvent.Submit, isSignUp) }, enabled = !state.busy)
        Spacer(Modifier.height(Spacing.md))
        if (isSignUp) {
            Text(
                "Your account and data stay on this phone. There is no cloud backup yet, so a lost phone means lost data.",
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text("Forgot password?", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clickable(onClick = onForgotPassword))
        }
        Spacer(Modifier.height(Spacing.xl))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text(
                if (isSignUp) "Already have an account? " else "Don't have an account? ",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                if (isSignUp) "Sign In" else "Sign Up",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.clickable(onClick = onSwitch),
            )
        }
        Spacer(Modifier.height(Spacing.xl))
    }
}
