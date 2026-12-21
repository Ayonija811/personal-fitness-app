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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.ayonija.fitness.core.designsystem.FitMateColors
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.FitLinearProgress
import com.ayonija.fitness.core.designsystem.components.FitTextField
import com.ayonija.fitness.core.designsystem.components.OutlineButton
import com.ayonija.fitness.core.designsystem.components.PrimaryButton
import com.ayonija.fitness.core.designsystem.components.ScreenHeader
import com.ayonija.fitness.core.designsystem.components.SectionTitle

const val WATER_GOAL_ML = 2000

/** [intake] is owned by the app so Home and this screen always show the same number. */
@Composable
fun HydrationScreen(intake: Int, onAddWater: (Int) -> Unit, onBack: () -> Unit) {
    var selectedAmount by remember { mutableIntStateOf(250) }
    var custom by remember { mutableStateOf("") }
    val history = remember { mutableStateListOf("8:15 AM" to 250, "11:30 AM" to 500) }

    fun add(amount: Int) {
        if (amount <= 0) return
        onAddWater(amount)
        history.add(0, "Just now" to amount)
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        ScreenHeader("Your Water Intake", onBack = onBack)
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("💧", fontSize = 80.sp)
            Text("$intake ml", style = MaterialTheme.typography.headlineLarge.copy(fontSize = 40.sp))
            Text("Target: $WATER_GOAL_ML ml", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(Spacing.md))
            FitLinearProgress(intake.toFloat() / WATER_GOAL_ML, color = FitMateColors.Water)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            listOf(250, 500, 750).forEach { amount ->
                val modifier = Modifier.weight(1f)
                if (amount == selectedAmount) PrimaryButton("$amount ml", { selectedAmount = amount }, modifier)
                else OutlineButton("$amount ml", { selectedAmount = amount }, modifier)
            }
        }
        PrimaryButton("+ Add $selectedAmount ml", { add(selectedAmount) })

        Text("Custom amount", style = MaterialTheme.typography.titleMedium)
        FitTextField(custom, { custom = it.filter(Char::isDigit).take(4) }, "Amount in ml", "🥤")
        OutlineButton("Add custom amount", { add(custom.toIntOrNull() ?: 0); custom = "" })

        FitCard {
            Text(
                if (intake >= WATER_GOAL_ML) "Goal reached! Great job 🎉" else "You're doing great! Keep going!",
                Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        SectionTitle("Today's History")
        FitCard {
            history.forEachIndexed { i, (time, amount) ->
                Row(Modifier.fillMaxWidth().padding(vertical = Spacing.sm)) {
                    Text("💧 $time", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text("+$amount ml", style = MaterialTheme.typography.labelLarge, color = FitMateColors.Water)
                }
            }
        }
        Spacer(Modifier.height(Spacing.lg))
    }
}
