package com.ayonija.fitness.feature.hydration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ayonija.fitness.core.designsystem.FitMateColors
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.FitLinearProgress
import com.ayonija.fitness.core.designsystem.components.FitTextField
import com.ayonija.fitness.core.designsystem.components.OutlineButton
import com.ayonija.fitness.core.designsystem.components.PrimaryButton
import com.ayonija.fitness.core.designsystem.components.ScreenHeader
import com.ayonija.fitness.core.designsystem.components.SectionTitle
import org.koin.compose.viewmodel.koinViewModel

/** Stateful entry point: gets the ViewModel from Koin and passes plain state down. */
@Composable
fun HydrationScreen(onBack: () -> Unit, viewModel: HydrationViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HydrationContent(state, viewModel::onEvent, onBack)
}

/** Stateless UI: easy to preview and test because it only needs state and an event callback. */
@Composable
fun HydrationContent(state: HydrationUiState, onEvent: (HydrationEvent) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        ScreenHeader("Your Water Intake", onBack = onBack)
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("💧", fontSize = 80.sp)
            Text("${state.intakeMl} ml", style = MaterialTheme.typography.headlineLarge.copy(fontSize = 40.sp))
            Text("Target: ${state.goalMl} ml", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(Spacing.md))
            FitLinearProgress(state.progress, color = FitMateColors.Water)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            listOf(250, 500, 750).forEach { amount ->
                val modifier = Modifier.weight(1f)
                if (amount == state.selectedAmountMl) PrimaryButton("$amount ml", { onEvent(HydrationEvent.SelectAmount(amount)) }, modifier)
                else OutlineButton("$amount ml", { onEvent(HydrationEvent.SelectAmount(amount)) }, modifier)
            }
        }
        PrimaryButton("+ Add ${state.selectedAmountMl} ml", { onEvent(HydrationEvent.AddSelected) })

        Text("Custom amount", style = MaterialTheme.typography.titleMedium)
        FitTextField(state.customInput, { onEvent(HydrationEvent.CustomChanged(it)) }, "Amount in ml", "🥤")
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
        OutlineButton("Add custom amount", { onEvent(HydrationEvent.AddCustom) })

        FitCard {
            Text(
                if (state.goalReached) "Goal reached! Great job 🎉" else "You're doing great! Keep going!",
                Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        SectionTitle("Today's History")
        FitCard {
            if (state.history.isEmpty()) {
                Text("No water logged yet today", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            state.history.forEach { item ->
                Row(Modifier.fillMaxWidth().padding(vertical = Spacing.sm)) {
                    Text("💧 ${item.timeLabel}", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text("+${item.amountMl} ml", style = MaterialTheme.typography.labelLarge, color = FitMateColors.Water)
                }
            }
        }
        Spacer(Modifier.height(Spacing.lg))
    }
}
