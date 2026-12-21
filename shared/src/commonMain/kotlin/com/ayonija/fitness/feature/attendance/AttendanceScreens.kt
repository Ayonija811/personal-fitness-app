package com.ayonija.fitness.feature.attendance

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.ayonija.fitness.feature.history.domain.HistoryView
import com.ayonija.fitness.feature.history.domain.LogKind
import com.ayonija.fitness.feature.history.domain.Intensity
import com.ayonija.fitness.feature.history.domain.MonthCalendar
import com.ayonija.fitness.feature.history.domain.WorkoutLogEntry
import com.ayonija.fitness.feature.workout.domain.ActivityType
import org.koin.compose.viewmodel.koinViewModel

private val DAY_SHORT = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

/** Gym attendance calendar, streaks and recent activities. Opened from the Progress tab. */
@Composable
fun AttendanceScreen(onBack: () -> Unit, onLogActivity: () -> Unit, viewModel: AttendanceViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AttendanceContent(state, viewModel::onEvent, onBack, onLogActivity)
}

@Composable
fun AttendanceContent(state: AttendanceUiState, onEvent: (AttendanceEvent) -> Unit, onBack: () -> Unit, onLogActivity: () -> Unit) {
    val history = state.history
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        ScreenHeader("Gym Attendance", onBack = onBack)
        if (history == null) return@Column
        val stats = history.stats
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            SummaryTile("🔥", "${stats.streakDays} days", "Streak", FitMateColors.Calories, Modifier.weight(1f))
            SummaryTile("📅", "${stats.thisWeekDays} / ${stats.weeklyTarget}", "This week", FitMateColors.Success, Modifier.weight(1f))
            SummaryTile("🏆", "${stats.thisMonthDays}", "This month", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
        }
        CalendarCard(history.calendar)
        if (history.gymMarkedToday) OutlineButton("✓  Today is marked as a gym day", { onEvent(AttendanceEvent.MarkToday) })
        else PrimaryButton("✓  Mark today as gym day", { onEvent(AttendanceEvent.MarkToday) })
        state.message?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SectionTitle("Recent Activities", action = "+ Log activity", onAction = onLogActivity)
        if (history.recent.isEmpty()) {
            FitCard { Text("No workouts yet. Finish a session or log an activity and it will show up here.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        history.recent.forEach { a -> LogCard(a, onDelete = { onEvent(AttendanceEvent.Delete(a.id)) }) }
    }
}

@Composable
private fun CalendarCard(cal: MonthCalendar) {
    FitCard {
        Text(cal.title, style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth().padding(top = Spacing.md)) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        val rows = (cal.firstOffset + cal.daysInMonth + 6) / 7
        repeat(rows) { r ->
            Row(Modifier.fillMaxWidth()) {
                repeat(7) { c ->
                    val day = r * 7 + c - cal.firstOffset + 1
                    DayCell(day.takeIf { it in 1..cal.daysInMonth }, cal, Modifier.weight(1f))
                }
            }
        }
        Row(Modifier.padding(top = Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
            Text("  Gym day     ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Box(Modifier.size(10.dp).clip(CircleShape).background(FitMateColors.Success))
            Text("  Other activity", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LogCard(entry: WorkoutLogEntry, onDelete: () -> Unit) {
    FitCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmojiBadge(entry.emoji, size = 48.dp)
            Column(Modifier.weight(1f).padding(start = Spacing.md)) {
                Text(entry.name, style = MaterialTheme.typography.titleMedium)
                val dur = if (entry.minutes > 0) " • ${entry.minutes} min" else ""
                val kcal = if (entry.kcal > 0) " • ~${entry.kcal} kcal" else ""
                Text(
                    "${DAY_SHORT[entry.date.dayOfWeek.ordinal]} ${entry.date.day}$dur$kcal",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text("✕", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable(onClick = onDelete).padding(Spacing.sm))
        }
    }
}

@Composable
private fun DayCell(day: Int?, cal: MonthCalendar, modifier: Modifier) {
    Box(modifier.height(40.dp), contentAlignment = Alignment.Center) {
        if (day != null) {
            val gym = day in cal.gymDays
            val other = day in cal.activityDays
            val isToday = day == cal.todayDay
            Box(
                Modifier.size(34.dp).clip(CircleShape).background(
                    when {
                        gym -> MaterialTheme.colorScheme.primary
                        other -> FitMateColors.Success
                        isToday -> MaterialTheme.colorScheme.primaryContainer
                        else -> androidx.compose.ui.graphics.Color.Transparent
                    },
                ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "$day",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (gym || other) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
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
fun LogActivityScreen(onBack: () -> Unit, viewModel: LogActivityViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) { if (state.saved) onBack() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        ScreenHeader("Log Activity", onBack = onBack)
        Text("Activity", style = MaterialTheme.typography.titleMedium)
        FilterChipRow(ActivityType.entries.map { "${it.emoji} ${it.label}" }, state.typeIndex, { viewModel.onEvent(LogActivityEvent.TypeChanged(it)) })
        Text("Duration", style = MaterialTheme.typography.titleMedium)
        FilterChipRow(LOG_DURATIONS.map { "$it min" }, state.durationIndex, { viewModel.onEvent(LogActivityEvent.DurationChanged(it)) })
        Text("Intensity", style = MaterialTheme.typography.titleMedium)
        FilterChipRow(Intensity.entries.map { it.label }, state.intensityIndex, { viewModel.onEvent(LogActivityEvent.IntensityChanged(it)) })
        FitCard {
            Text("Logged activities count towards your weekly consistency and streak. Calories are an estimate.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        state.error?.let { Text(it, color = FitMateColors.Error, style = MaterialTheme.typography.bodyMedium) }
        PrimaryButton("Save Activity", { viewModel.onEvent(LogActivityEvent.Save) })
        OutlineButton("Cancel", onBack)
    }
}
