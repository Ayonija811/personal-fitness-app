package com.ayonija.fitness.feature.onboarding

import com.ayonija.fitness.feature.settings.domain.UnitSystem
import com.ayonija.fitness.feature.settings.domain.Units
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.FitLinearProgress
import com.ayonija.fitness.core.designsystem.components.FitTextField
import com.ayonija.fitness.core.designsystem.components.OutlineButton
import com.ayonija.fitness.core.designsystem.components.PrimaryButton
import com.ayonija.fitness.feature.profile.domain.ActivityLevel
import com.ayonija.fitness.feature.profile.domain.AllergyParser
import com.ayonija.fitness.feature.profile.domain.Diet
import com.ayonija.fitness.feature.profile.domain.Equipment
import com.ayonija.fitness.feature.profile.domain.Experience
import com.ayonija.fitness.feature.profile.domain.Gender
import com.ayonija.fitness.feature.profile.domain.Goal
import org.koin.compose.viewmodel.koinViewModel

private val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
private val titles = listOf("What's your goal?", "About you", "Food preferences", "Equipment & schedule")

@Composable
fun SetupScreen(
    onFinish: () -> Unit,
    editing: Boolean = false,
    onCancel: () -> Unit = {},
    viewModel: SetupViewModel = koinViewModel(key = if (editing) "edit-profile" else "setup"),
) {
    // Reset before reading state, so a finished earlier edit can never close this screen immediately.
    remember(viewModel) { if (editing) viewModel.beginEdit() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) { if (state.saved) onFinish() }
    SetupContent(state, viewModel::onEvent, onCancel)
}

/** 4-step personalisation after sign up. All values are validated and saved to the local database. */
@Composable
fun SetupContent(state: SetupUiState, onEvent: (SetupEvent) -> Unit, onCancel: () -> Unit = {}) {
    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.xl)) {
        Spacer(Modifier.height(Spacing.lg))
        Text("Step ${state.step + 1} of 4", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FitLinearProgress((state.step + 1) / 4f, Modifier.padding(vertical = Spacing.sm))
        Text(titles[state.step], style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(vertical = Spacing.md))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            when (state.step) {
                0 -> {
                    Goal.entries.forEach { g -> OptionRow(g.label, state.goal == g) { onEvent(SetupEvent.GoalChanged(g)) } }
                    Text("Experience", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = Spacing.md))
                    Experience.entries.forEach { e -> OptionRow(e.label, state.experience == e) { onEvent(SetupEvent.ExperienceChanged(e)) } }
                }
                1 -> {
                    Text("Gender (required)", style = MaterialTheme.typography.titleMedium)
                    Gender.entries.forEach { g -> OptionRow(g.label, state.gender == g) { onEvent(SetupEvent.GenderChanged(g)) } }
                    Text("Used only to estimate your daily calorie needs.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FitTextField(state.ageText, { onEvent(SetupEvent.AgeChanged(it)) }, "Age (13 or older)", "🎂")
                    FitTextField(state.heightText, { onEvent(SetupEvent.HeightChanged(it)) }, if (state.units == UnitSystem.METRIC) "Height (cm)" else "Height (ft'in, e.g. 5'7)", "📏")
                    FitTextField(state.weightText, { onEvent(SetupEvent.WeightChanged(it)) }, "Current weight (${Units.weightUnit(state.units)})", "⚖️")
                    FitTextField(state.targetWeightText, { onEvent(SetupEvent.TargetWeightChanged(it)) }, "Target weight (${Units.weightUnit(state.units)})", "🎯")
                    Text("How active are you?", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = Spacing.md))
                    ActivityLevel.entries.forEach { a -> OptionRow(a.label, state.activity == a) { onEvent(SetupEvent.ActivityChanged(a)) } }
                    if (!state.editing) Text("You can change all of this later.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                2 -> {
                    Diet.entries.forEach { d -> OptionRow(d.label, state.diet == d) { onEvent(SetupEvent.DietChanged(d)) } }
                    FitTextField(state.allergies, { onEvent(SetupEvent.AllergiesChanged(it)) }, "Allergies / foods to avoid (optional)", "⚠️", Modifier.padding(top = Spacing.md))
                    AllergyFeedback(state.allergies)
                }
                else -> {
                    Text("Available equipment", style = MaterialTheme.typography.titleMedium)
                    Equipment.entries.forEach { e -> OptionRow(e.label, e in state.equipment) { onEvent(SetupEvent.ToggleEquipment(e)) } }
                    Text("Workout days", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = Spacing.md))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        dayLabels.forEachIndexed { i, d ->
                            val on = i in state.workoutDays
                            Text(
                                d,
                                Modifier.weight(1f)
                                    .background(if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.small)
                                    .clickable { onEvent(SetupEvent.ToggleDay(i)) }
                                    .padding(vertical = Spacing.md),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
            state.errors.forEach { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md), modifier = Modifier.padding(vertical = Spacing.lg)) {
            if (state.step > 0) OutlineButton("Back", { onEvent(SetupEvent.Back) }, Modifier.weight(1f))
            else if (state.editing) OutlineButton("Cancel", onCancel, Modifier.weight(1f))
            PrimaryButton(if (state.isLastStep) (if (state.editing) "Save changes" else "Finish") else "Next", { onEvent(SetupEvent.Next) }, Modifier.weight(1f), enabled = state.canGoNext)
        }
    }
}

@Composable
private fun OptionRow(label: String, selected: Boolean, onClick: () -> Unit) {
    val border = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Row(
        Modifier.fillMaxWidth()
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .border(1.dp, border, MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(Spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        if (selected) Text("✓", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
    }
}

/** Tells the user which allergies the app understood and which it cannot filter. */
@Composable
private fun AllergyFeedback(text: String) {
    val parsed = AllergyParser.parse(text)
    if (parsed.recognised.isNotEmpty()) {
        Text("We will hide foods and recipes with: ${parsed.recognised.joinToString { it.label }}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
    }
    if (parsed.unrecognised.isNotEmpty()) {
        Text(
            "Not recognised, so not filtered: ${parsed.unrecognised.joinToString()}. Please check ingredients yourself.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
