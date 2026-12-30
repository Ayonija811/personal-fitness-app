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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.feature.settings.domain.AppSettings
import com.ayonija.fitness.feature.settings.domain.ThemeMode
import com.ayonija.fitness.feature.settings.domain.UnitSystem
import org.koin.compose.viewmodel.koinViewModel
import com.ayonija.fitness.core.designsystem.components.FilterChipRow
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.OutlineButton
import com.ayonija.fitness.core.designsystem.components.ScreenHeader

@Composable
fun SettingsScreen(onBack: () -> Unit, viewModel: SettingsViewModel = koinViewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var tips by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        ScreenHeader("Settings", onBack = onBack)
        Text("Appearance", style = MaterialTheme.typography.titleMedium)
        FilterChipRow(ThemeMode.entries.map { it.label }, settings.themeMode.ordinal, { viewModel.onEvent(SettingsEvent.Theme(ThemeMode.entries[it])) })
        Text("Health Units", style = MaterialTheme.typography.titleMedium)
        FilterChipRow(UnitSystem.entries.map { it.label }, settings.units.ordinal, { viewModel.onEvent(SettingsEvent.Units(UnitSystem.entries[it])) })
        Text("Your data is stored in kg and cm. This only changes how weight and height are shown and typed.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Notifications", style = MaterialTheme.typography.titleMedium)
        FitCard {
            SwitchRow("Water reminders", settings.waterReminders) { viewModel.onEvent(SettingsEvent.WaterReminders(it)) }
            if (settings.waterReminders) {
                Text("Remind me every", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FilterChipRow(AppSettings.WATER_INTERVALS.map { "$it h" }, AppSettings.WATER_INTERVALS.indexOf(settings.waterIntervalHours), { viewModel.onEvent(SettingsEvent.WaterInterval(AppSettings.WATER_INTERVALS[it])) })
                Text("Between 8:00 and 21:00", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            SwitchRow("Workout reminder", settings.workoutReminder) { viewModel.onEvent(SettingsEvent.WorkoutReminder(it)) }
            if (settings.workoutReminder) {
                Text("Remind me at", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FilterChipRow(AppSettings.WORKOUT_HOURS.map { hourLabel(it) }, AppSettings.WORKOUT_HOURS.indexOf(settings.workoutReminderHour), { viewModel.onEvent(SettingsEvent.WorkoutHour(AppSettings.WORKOUT_HOURS[it])) })
            }
            SwitchRow("Daily Health Tips", tips) { tips = it }
        }
        FitCard {
            NavRow("🔒", "Privacy & Security")
            NavRow("ℹ️", "About FitMate")
            NavRow("❓", "Help & Support")
        }
    }
}

private fun hourLabel(hour: Int): String {
    val h12 = if (hour % 12 == 0) 12 else hour % 12
    return "$h12 ${if (hour < 12) "AM" else "PM"}"
}

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit,
    onEditProfile: () -> Unit,
    onOpenNutritionGoals: () -> Unit,
    onOpenWorkoutPlan: () -> Unit,
    onOpenRecovery: () -> Unit = {},
    viewModel: AccountViewModel = koinViewModel(),
) {
    val account by viewModel.account.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        ScreenHeader("Profile", onBack = onBack, trailing = "⚙️", onTrailing = onOpenSettings)
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(80.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                Text(account?.name?.firstOrNull()?.uppercase() ?: "F", color = MaterialTheme.colorScheme.onPrimary, fontSize = 36.sp)
            }
            Spacer(Modifier.height(Spacing.sm))
            Text(account?.name ?: "FitMate user", style = MaterialTheme.typography.titleLarge)
            Text(account?.email ?: "Not signed in", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        FitCard {
            NavRow("✏️", "Edit Profile & Goals", onEditProfile)
            NavRow("🥦", "Nutrition Goals", onOpenNutritionGoals)
            NavRow("🏋️", "Workout Plan", onOpenWorkoutPlan)
            NavRow("🔑", "Recovery code", onOpenRecovery)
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
