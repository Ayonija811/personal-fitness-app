package com.ayonija.fitness.feature.hydration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayonija.fitness.core.designsystem.FitMateColors
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.FitLinearProgress
import com.ayonija.fitness.core.designsystem.components.OutlineButton
import com.ayonija.fitness.core.designsystem.components.PrimaryButton
import com.ayonija.fitness.core.designsystem.components.ScreenHeader

@Composable
fun HydrationScreen(onBack: () -> Unit) {
    val goal = 2000
    var intake by remember { mutableIntStateOf(750) }
    var selectedAmount by remember { mutableIntStateOf(250) }
    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.lg)) {
        ScreenHeader("Your Water Intake", onBack = onBack)
        Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("💧", fontSize = 96.sp)
            Spacer(Modifier.height(Spacing.md))
            Text("$intake ml", style = MaterialTheme.typography.headlineLarge.copy(fontSize = 40.sp))
            Text("Target: $goal ml", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(Spacing.lg))
            FitLinearProgress(intake.toFloat() / goal, color = FitMateColors.Water)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            listOf(250, 500, 750).forEach { amount ->
                val modifier = Modifier.weight(1f)
                if (amount == selectedAmount) PrimaryButton("$amount ml", { selectedAmount = amount }, modifier)
                else OutlineButton("$amount ml", { selectedAmount = amount }, modifier)
            }
        }
        Spacer(Modifier.height(Spacing.md))
        PrimaryButton("+ Add Water", { intake += selectedAmount })
        Spacer(Modifier.height(Spacing.md))
        FitCard {
            Text(
                if (intake >= goal) "Goal reached! Great job 🎉" else "You're doing great! Keep going!",
                Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Spacer(Modifier.height(Spacing.lg))
    }
}
