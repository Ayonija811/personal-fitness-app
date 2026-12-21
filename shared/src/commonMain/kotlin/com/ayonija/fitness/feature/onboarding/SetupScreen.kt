package com.ayonija.fitness.feature.onboarding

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.FitLinearProgress
import com.ayonija.fitness.core.designsystem.components.FitTextField
import com.ayonija.fitness.core.designsystem.components.OutlineButton
import com.ayonija.fitness.core.designsystem.components.PrimaryButton

private val goals = listOf("General fitness", "Strength", "Endurance", "Muscle gain", "Fat loss", "Body recomposition")
private val genders = listOf("Male", "Female")
private val levels = listOf("Beginner", "Intermediate", "Advanced")
private val diets = listOf("Vegetarian", "Eggetarian", "Vegan", "Non-vegetarian")
private val equipment = listOf("Gym", "Dumbbells", "Resistance bands", "Bodyweight only")
private val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

/** 4-step personalisation after sign up: goal, about you, diet, equipment & schedule. UI only for now. */
@Composable
fun SetupScreen(onFinish: () -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    var goal by remember { mutableIntStateOf(0) }
    var level by remember { mutableIntStateOf(0) }
    var diet by remember { mutableIntStateOf(0) }
    var gender by remember { mutableIntStateOf(-1) } // required: -1 means not chosen yet
    var age by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var allergies by remember { mutableStateOf("") }
    var equip by remember { mutableStateOf(setOf(0)) }
    var selectedDays by remember { mutableStateOf(setOf(0, 2, 4)) }
    val titles = listOf("What's your goal?", "About you", "Food preferences", "Equipment & schedule")

    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.xl)) {
        Spacer(Modifier.height(Spacing.lg))
        Text("Step ${step + 1} of 4", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FitLinearProgress((step + 1) / 4f, Modifier.padding(vertical = Spacing.sm))
        Text(titles[step], style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(vertical = Spacing.md))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            when (step) {
                0 -> {
                    goals.forEachIndexed { i, g -> OptionRow(g, goal == i) { goal = i } }
                    Text("Experience", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = Spacing.md))
                    levels.forEachIndexed { i, l -> OptionRow(l, level == i) { level = i } }
                }
                1 -> {
                    Text("Gender (required)", style = MaterialTheme.typography.titleMedium)
                    genders.forEachIndexed { i, g -> OptionRow(g, gender == i) { gender = i } }
                    Text("Used only to estimate your daily calorie needs.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FitTextField(age, { age = it }, "Age", "🎂")
                    FitTextField(height, { height = it }, "Height (cm)", "📏")
                    FitTextField(weight, { weight = it }, "Weight (kg)", "⚖️")
                    Text("You can change all of this later.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                2 -> {
                    diets.forEachIndexed { i, d -> OptionRow(d, diet == i) { diet = i } }
                    FitTextField(allergies, { allergies = it }, "Allergies / foods to avoid (optional)", "⚠️", Modifier.padding(top = Spacing.md))
                }
                else -> {
                    Text("Available equipment", style = MaterialTheme.typography.titleMedium)
                    equipment.forEachIndexed { i, e ->
                        OptionRow(e, i in equip) { equip = if (i in equip) equip - i else equip + i }
                    }
                    Text("Workout days", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = Spacing.md))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        days.forEachIndexed { i, d ->
                            val on = i in selectedDays
                            Text(
                                d,
                                Modifier.weight(1f)
                                    .background(if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.small)
                                    .clickable { selectedDays = if (on) selectedDays - i else selectedDays + i }
                                    .padding(vertical = Spacing.md),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md), modifier = Modifier.padding(vertical = Spacing.lg)) {
            if (step > 0) OutlineButton("Back", { step-- }, Modifier.weight(1f))
            PrimaryButton(if (step == 3) "Finish" else "Next", { if (step == 3) onFinish() else step++ }, Modifier.weight(1f), enabled = !(step == 1 && gender < 0))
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
