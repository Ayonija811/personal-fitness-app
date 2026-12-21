package com.ayonija.fitness.feature.workout

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.EmojiBadge
import com.ayonija.fitness.core.designsystem.components.FilterChipRow
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.OutlineButton
import com.ayonija.fitness.core.designsystem.components.PrimaryButton
import com.ayonija.fitness.core.designsystem.components.ScreenHeader
import com.ayonija.fitness.core.designsystem.components.SecondaryButton
import com.ayonija.fitness.core.designsystem.components.SectionTitle
import com.ayonija.fitness.feature.workout.domain.ActivityType
import com.ayonija.fitness.feature.workout.domain.PlannedExercise
import org.koin.compose.viewmodel.koinViewModel

private val DAY_SHORT = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
private val DAY_FULL = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
private val MINUTE_OPTIONS = listOf(20, 30, 45, 60, 90)

@Composable
fun WorkoutScreen(onOpenWorkout: (Int) -> Unit, viewModel: WorkoutViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    WorkoutContent(state, viewModel::onEvent, onOpenWorkout)
}

@Composable
fun WorkoutContent(state: WorkoutUiState, onEvent: (WorkoutEvent) -> Unit, onOpenWorkout: (Int) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.lg)) {
        ScreenHeader("This Week")
        val week = state.week
        if (week == null) {
            if (state.loaded) {
                FitCard {
                    Text("Finish your profile setup to get a weekly plan.", style = MaterialTheme.typography.bodyMedium)
                }
            }
            return@Column
        }
        DayStrip(state, onEvent)
        Spacer(Modifier.height(Spacing.md))
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            DayCard(state, onOpenWorkout)
            ChangeDayCard(state, onEvent)
            if (week.week.notes.isNotEmpty()) {
                FitCard {
                    Text("Notes", style = MaterialTheme.typography.titleMedium)
                    week.week.notes.forEach {
                        Text("• $it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = Spacing.xs))
                    }
                }
            }
            if (state.hasChanges) OutlineButton("Reset this week to my usual plan", { onEvent(WorkoutEvent.ResetWeek) })
        }
    }
}

@Composable
private fun DayStrip(state: WorkoutUiState, onEvent: (WorkoutEvent) -> Unit) {
    val week = state.week ?: return
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        week.week.days.forEach { d ->
            val selected = d.dayIndex == state.selectedDay
            val unavailable = d.dayIndex in week.adjustments.unavailableDays
            val marker = when {
                unavailable -> "⛔"
                d.session != null -> "🏋️"
                d.activity != null -> d.activity.type.emoji
                else -> "·"
            }
            val shape = MaterialTheme.shapes.medium
            Column(
                Modifier.weight(1f).clip(shape)
                    .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                    .then(if (d.dayIndex == week.todayIndex && !selected) Modifier.border(BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary), shape) else Modifier)
                    .clickable { onEvent(WorkoutEvent.SelectDay(d.dayIndex)) }
                    .padding(vertical = Spacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    DAY_SHORT[d.dayIndex], fontSize = 12.sp, maxLines = 1, softWrap = false,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                )
                Text(marker, fontSize = 16.sp, modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}

@Composable
private fun DayCard(state: WorkoutUiState, onOpenWorkout: (Int) -> Unit) {
    val entry = state.entry ?: return
    val week = state.week ?: return
    FitCard {
        Text(
            DAY_FULL[state.selectedDay] + if (state.isToday) " · Today" else "",
            style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
        )
        val session = entry.session
        val activity = entry.activity
        when {
            state.isUnavailable -> {
                Text("Not available", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = Spacing.xs))
                Text("Your sessions are moved to other days this week.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            session != null -> {
                Text(session.type.label, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = Spacing.xs))
                Text(
                    "About ${session.estimatedMinutes} min · ${session.exercises.size} exercises, warm-up included",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Spacing.sm))
                session.exercises.forEach { ExerciseRow(it) }
                Spacer(Modifier.height(Spacing.sm))
                PrimaryButton("Start workout", { onOpenWorkout(state.selectedDay) })
            }
            activity != null -> Row(Modifier.padding(top = Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                EmojiBadge(activity.type.emoji)
                Column(Modifier.padding(start = Spacing.md)) {
                    Text(activity.type.label, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${activity.minutes} min · about ${activity.estimatedKcal(week.weightKg)} kcal",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            else -> {
                Text("Rest day", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = Spacing.xs))
                Text("Recovery is part of the plan. A light walk is fine.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ExerciseRow(item: PlannedExercise) {
    val unit = if (item.exercise.timed) " sec" else ""
    val detail = when {
        item.exercise.timed && item.sets == 1 -> "${item.repsMin / 60}–${item.repsMax / 60} min"
        else -> "${item.sets} × ${item.repsMin}–${item.repsMax}$unit · rest ${item.restSeconds}s"
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        EmojiBadge(item.exercise.emoji, size = 40.dp)
        Column(Modifier.weight(1f).padding(start = Spacing.md)) {
            Text(item.exercise.name, style = MaterialTheme.typography.bodyLarge)
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ChangeDayCard(state: WorkoutUiState, onEvent: (WorkoutEvent) -> Unit) {
    val entry = state.entry ?: return
    var typeIdx by remember { mutableIntStateOf(0) }
    var minuteIdx by remember { mutableIntStateOf(1) }
    FitCard {
        SectionTitle("Change ${DAY_FULL[state.selectedDay]}")
        Spacer(Modifier.height(Spacing.sm))
        if (state.isUnavailable) {
            PrimaryButton("I'm available again", { onEvent(WorkoutEvent.ToggleUnavailable) })
            return@FitCard
        }
        SecondaryButton("Not available this day", { onEvent(WorkoutEvent.ToggleUnavailable) })
        if (entry.session == null && entry.activity == null) {
            Spacer(Modifier.height(Spacing.sm))
            if (state.isOpenDay) OutlineButton("Remove extra gym day", { onEvent(WorkoutEvent.ToggleOpenDay) })
            else OutlineButton("I can go to the gym", { onEvent(WorkoutEvent.ToggleOpenDay) })
        } else if (state.isOpenDay && entry.session != null) {
            Spacer(Modifier.height(Spacing.sm))
            OutlineButton("Remove extra gym day", { onEvent(WorkoutEvent.ToggleOpenDay) })
        }
        Spacer(Modifier.height(Spacing.md))
        Text("Doing something else? (badminton, cardio, walk…)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(Spacing.sm))
        FilterChipRow(ActivityType.entries.map { "${it.emoji} ${it.label}" }, typeIdx, { typeIdx = it })
        Spacer(Modifier.height(Spacing.sm))
        FilterChipRow(MINUTE_OPTIONS.map { "$it min" }, minuteIdx, { minuteIdx = it })
        Spacer(Modifier.height(Spacing.sm))
        PrimaryButton("Add activity", { onEvent(WorkoutEvent.SetActivity(ActivityType.entries[typeIdx], MINUTE_OPTIONS[minuteIdx])) })
        if (entry.activity != null) {
            Spacer(Modifier.height(Spacing.sm))
            OutlineButton("Remove activity", { onEvent(WorkoutEvent.RemoveActivity) })
        }
    }
}
