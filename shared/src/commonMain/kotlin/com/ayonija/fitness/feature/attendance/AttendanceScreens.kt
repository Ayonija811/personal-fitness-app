package com.ayonija.fitness.feature.attendance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayonija.fitness.core.designsystem.FitMateColors
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.EmojiBadge
import com.ayonija.fitness.core.designsystem.components.FilterChipRow
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.FitLinearProgress
import com.ayonija.fitness.core.designsystem.components.OutlineButton
import com.ayonija.fitness.core.designsystem.components.PrimaryButton
import com.ayonija.fitness.core.designsystem.components.ScreenHeader
import com.ayonija.fitness.core.designsystem.components.SectionTitle

// Dummy data: December 2026 starts on a Tuesday (Monday-first grid => offset 1).
private const val DAYS_IN_MONTH = 31
private const val FIRST_DAY_OFFSET = 1
private const val TODAY = 21
private val gymDays = setOf(1, 3, 5, 8, 10, 12, 15, 17, 19)

private data class LoggedActivity(val emoji: String, val name: String, val detail: String)

private val recentActivities = listOf(
    LoggedActivity("🏸", "Badminton", "Sat • 60 min • Moderate"),
    LoggedActivity("🚶", "Walking", "Fri • 45 min • Light"),
    LoggedActivity("🏃", "Running", "Wed • 30 min • High"),
)

/** Gym attendance calendar, streaks and recent activities. Opened from the Progress tab. */
@Composable
fun AttendanceScreen(onBack: () -> Unit, onLogActivity: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        ScreenHeader("Gym Attendance", onBack = onBack)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            SummaryTile("🔥", "4 days", "Streak", FitMateColors.Calories, Modifier.weight(1f))
            SummaryTile("📅", "3 / 5", "This week", FitMateColors.Success, Modifier.weight(1f))
            SummaryTile("🏆", "9", "This month", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
        }
        FitCard {
            Text("December 2026", style = MaterialTheme.typography.titleMedium)
            Row(Modifier.fillMaxWidth().padding(top = Spacing.md)) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                    Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            val cells = FIRST_DAY_OFFSET + DAYS_IN_MONTH
            val rows = (cells + 6) / 7
            repeat(rows) { r ->
                Row(Modifier.fillMaxWidth()) {
                    repeat(7) { c ->
                        val day = r * 7 + c - FIRST_DAY_OFFSET + 1
                        DayCell(day.takeIf { it in 1..DAYS_IN_MONTH }, Modifier.weight(1f))
                    }
                }
            }
            Row(Modifier.padding(top = Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                Text("  Gym day", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        PrimaryButton("✓  Mark today as gym day", {})
        SectionTitle("Recent Activities", action = "+ Log activity", onAction = onLogActivity)
        recentActivities.forEach { a ->
            FitCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EmojiBadge(a.emoji, size = 48.dp)
                    Column(Modifier.padding(start = Spacing.md)) {
                        Text(a.name, style = MaterialTheme.typography.titleMedium)
                        Text(a.detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(day: Int?, modifier: Modifier) {
    Box(modifier.height(40.dp), contentAlignment = Alignment.Center) {
        if (day != null) {
            val attended = day in gymDays
            val isToday = day == TODAY
            Box(
                Modifier.size(34.dp).clip(CircleShape).background(
                    when {
                        attended -> MaterialTheme.colorScheme.primary
                        isToday -> MaterialTheme.colorScheme.primaryContainer
                        else -> androidx.compose.ui.graphics.Color.Transparent
                    },
                ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "$day",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (attended) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun SummaryTile(emoji: String, value: String, label: String, accent: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    FitCard(modifier) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = 22.sp)
            Text(value, style = MaterialTheme.typography.titleMedium, color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun LogActivityScreen(onBack: () -> Unit) {
    var type by remember { mutableIntStateOf(0) }
    var duration by remember { mutableIntStateOf(1) }
    var intensity by remember { mutableIntStateOf(1) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        ScreenHeader("Log Activity", onBack = onBack)
        Text("Activity", style = MaterialTheme.typography.titleMedium)
        FilterChipRow(listOf("🚶 Walking", "🏃 Running", "🚴 Cycling", "🏸 Badminton", "Other"), type, { type = it })
        Text("Duration", style = MaterialTheme.typography.titleMedium)
        FilterChipRow(listOf("15 min", "30 min", "45 min", "60 min", "90 min"), duration, { duration = it })
        Text("Intensity", style = MaterialTheme.typography.titleMedium)
        FilterChipRow(listOf("Light", "Moderate", "High"), intensity, { intensity = it })
        FitCard {
            Text("Logged activities count towards your weekly consistency and help adjust your plan.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        PrimaryButton("Save Activity", onBack)
        OutlineButton("Cancel", onBack)
    }
}
