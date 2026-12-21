package com.ayonija.fitness.feature.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.EmojiBadge
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.OutlineButton
import com.ayonija.fitness.core.designsystem.components.PrimaryButton
import com.ayonija.fitness.core.designsystem.components.ProgressRing
import com.ayonija.fitness.core.designsystem.components.ScreenHeader
import com.ayonija.fitness.core.designsystem.components.SecondaryButton
import com.ayonija.fitness.feature.workout.domain.PlannedExercise
import com.ayonija.fitness.feature.workout.domain.SessionPhase
import com.ayonija.fitness.feature.workout.domain.SessionProgress
import com.ayonija.fitness.feature.workout.domain.SessionResult
import org.koin.compose.viewmodel.koinViewModel

private fun formatTime(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return "${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
}

@Composable
fun WorkoutSessionScreen(
    day: Int,
    onBack: () -> Unit,
    onFinish: (SessionResult) -> Unit,
    viewModel: WorkoutSessionViewModel = koinViewModel(),
) {
    LaunchedEffect(day) { viewModel.start(day) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.result) { state.result?.let(onFinish) }
    WorkoutSessionContent(state, viewModel::onEvent, onBack)
}

@Composable
fun WorkoutSessionContent(state: SessionUiState, onEvent: (SessionEvent) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.lg)) {
        ScreenHeader(state.title.ifEmpty { "Workout" }, onBack = onBack)
        val progress = state.progress
        val current = progress?.current
        if (progress == null || current == null) {
            if (state.loaded) {
                FitCard { Text("There is no workout planned for this day.", style = MaterialTheme.typography.bodyMedium) }
                Spacer(Modifier.height(Spacing.md))
                PrimaryButton("Back", onBack)
            }
            return@Column
        }
        Text(
            "Exercise ${progress.exerciseIndex + 1} of ${progress.exercises.size} · ${formatTime(state.elapsedSeconds)} elapsed",
            Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(Spacing.md))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { EmojiBadge(current.exercise.emoji, size = 110.dp) }
        Spacer(Modifier.height(Spacing.md))
        FitCard {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (progress.phase == SessionPhase.REST) {
                    Text("Rest, then:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                Text(current.exercise.name, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                Text(
                    "Set ${progress.setIndex + 1} of ${current.sets} · ${target(current)}",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            when {
                progress.phase == SessionPhase.REST -> Timer(progress.secondsLeft, current.restSeconds.coerceAtLeast(1), "Rest")
                progress.isTimedWork -> Timer(progress.secondsLeft, SessionProgress.workSeconds(current).coerceAtLeast(1), "Go")
                else -> Text("Do your reps, then tap Done.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            when {
                progress.phase == SessionPhase.REST -> {
                    SecondaryButton("Skip exercise", { onEvent(SessionEvent.SkipExercise) }, Modifier.weight(1f))
                    PrimaryButton("Skip rest", { onEvent(SessionEvent.SkipRest) }, Modifier.weight(1f))
                }
                progress.isTimedWork -> {
                    SecondaryButton("Skip", { onEvent(SessionEvent.SkipExercise) }, Modifier.weight(1f))
                    PrimaryButton(if (state.paused) "Resume" else "Pause", { onEvent(SessionEvent.TogglePause) }, Modifier.weight(1f))
                }
                else -> {
                    SecondaryButton("Skip", { onEvent(SessionEvent.SkipExercise) }, Modifier.weight(1f))
                    PrimaryButton("Done set", { onEvent(SessionEvent.CompleteSet) }, Modifier.weight(1f))
                }
            }
        }
        if (progress.completedSets > 0) {
            Spacer(Modifier.height(Spacing.sm))
            OutlineButton("Finish workout now", { onEvent(SessionEvent.FinishEarly) })
        }
        Spacer(Modifier.height(Spacing.lg))
    }
}

private fun target(item: PlannedExercise): String =
    if (item.exercise.timed) {
        if (item.sets == 1) "${item.repsMin / 60}–${item.repsMax / 60} min" else "${item.repsMin}–${item.repsMax} sec"
    } else "${item.repsMin}–${item.repsMax} reps"

@Composable
private fun Timer(secondsLeft: Int, total: Int, label: String) {
    ProgressRing(progress = secondsLeft.toFloat() / total, size = 200.dp, strokeWidth = 14.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(formatTime(secondsLeft), style = MaterialTheme.typography.headlineLarge.copy(fontSize = 40.sp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
