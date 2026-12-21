package com.ayonija.fitness.feature.settings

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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.FilterChipRow
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.OutlineButton
import com.ayonija.fitness.core.designsystem.components.ScreenHeader

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    var theme by remember { mutableIntStateOf(0) }
    var units by remember { mutableIntStateOf(0) }
    var reminders by remember { mutableStateOf(true) }
    var tips by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        ScreenHeader("Settings", onBack = onBack)
        Text("Appearance", style = MaterialTheme.typography.titleMedium)
        FilterChipRow(listOf("Light Mode", "Dark Mode"), theme, { theme = it })
        if (theme == 1) Text("Dark mode is coming later.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Health Units", style = MaterialTheme.typography.titleMedium)
        FilterChipRow(listOf("Metric (kg, cm)", "Imperial (lb, in)"), units, { units = it })
        Text("Notifications", style = MaterialTheme.typography.titleMedium)
        FitCard {
            SwitchRow("Workout Reminders", reminders) { reminders = it }
            SwitchRow("Daily Health Tips", tips) { tips = it }
        }
        FitCard {
            NavRow("🔒", "Privacy & Security")
            NavRow("ℹ️", "About FitMate")
            NavRow("❓", "Help & Support")
        }
    }
}

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit,
    onEditProfile: () -> Unit,
    onOpenNutritionGoals: () -> Unit,
    onOpenWorkoutPlan: () -> Unit,
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        ScreenHeader("Profile", onBack = onBack, trailing = "⚙️", onTrailing = onOpenSettings)
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(80.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                Text("A", color = MaterialTheme.colorScheme.onPrimary, fontSize = 36.sp)
            }
            Spacer(Modifier.height(Spacing.sm))
            Text("Ayonija Srivastava", style = MaterialTheme.typography.titleLarge)
            Text("ayonija@example.com", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        FitCard {
            NavRow("✏️", "Edit Profile & Goals", onEditProfile)
            NavRow("🥦", "Nutrition Goals", onOpenNutritionGoals)
            NavRow("🏋️", "Workout Plan", onOpenWorkoutPlan)
            NavRow("⚙️", "App Preferences", onOpenSettings)
        }
        OutlineButton("Logout", onLogout)
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked, onChange)
    }
}

@Composable
private fun NavRow(emoji: String, label: String, onClick: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = Spacing.md), verticalAlignment = Alignment.CenterVertically) {
        Text(emoji, fontSize = 20.sp)
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f).padding(horizontal = Spacing.md))
        Text("›", fontSize = 22.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
