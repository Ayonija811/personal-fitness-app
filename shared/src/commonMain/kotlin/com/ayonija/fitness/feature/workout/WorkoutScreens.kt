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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.feature.attendance.AttendanceContent
import com.ayonija.fitness.core.designsystem.components.EmojiBadge
import com.ayonija.fitness.core.designsystem.components.FilterChipRow
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.OutlineButton
import com.ayonija.fitness.core.designsystem.components.PrimaryButton
import com.ayonija.fitness.core.designsystem.components.ProgressRing
import com.ayonija.fitness.core.designsystem.components.ScreenHeader
import com.ayonija.fitness.core.designsystem.components.SecondaryButton
import kotlinx.coroutines.delay

private data class WorkoutItem(val emoji: String, val name: String, val minutes: Int, val level: String)

private val workouts = listOf(
    WorkoutItem("🧘", "Full Body", 20, "Beginner"),
    WorkoutItem("🦵", "Lower Body", 25, "Beginner"),
    WorkoutItem("💪", "Upper Body", 25, "Intermediate"),
    WorkoutItem("⚡", "HIIT Workout", 15, "Advanced"),
)

@Composable
fun WorkoutScreen(onOpenWorkout: () -> Unit, onLogActivity: () -> Unit) {
    var section by remember { mutableIntStateOf(0) }
    var filter by remember { mutableIntStateOf(0) }
    val filters = listOf("All", "Beginner", "Intermediate", "Advanced")
    val shown = if (filter == 0) workouts else workouts.filter { it.level == filters[filter] }
    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.lg)) {
        ScreenHeader("Workouts", trailing = "🔍")
        FilterChipRow(listOf("Workouts", "Attendance"), section, { section = it })
        Spacer(Modifier.height(Spacing.md))
        if (section == 1) {
            AttendanceContent(onLogActivity)
            return@Column
        }
        FilterChipRow(filters, filter, { filter = it })
        Spacer(Modifier.height(Spacing.lg))
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            shown.forEach { w ->
                FitCard(onClick = onOpenWorkout) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EmojiBadge(w.emoji)
                        Column(Modifier.weight(1f).padding(horizontal = Spacing.md)) {
                            Text(w.name, style = MaterialTheme.typography.titleMedium)
                            Text("${w.minutes} min • ${w.level}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("›", fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

private fun formatTime(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return "${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
}

/** Active workout with a countdown. Static exercise data for now. */
@Composable
fun ExerciseDetailScreen(onBack: () -> Unit, onFinish: () -> Unit) {
    var seconds by remember { mutableIntStateOf(30) }
    var running by remember { mutableStateOf(true) }
    LaunchedEffect(running) {
        while (running && seconds > 0) {
            delay(1000)
            seconds--
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.lg)) {
        ScreenHeader("Full Body Workout", onBack = onBack)
        Text("20 min • Beginner", Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Spacer(Modifier.height(Spacing.lg))
        Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
            EmojiBadge("🏋️", size = 140.dp)
        }
        Spacer(Modifier.height(Spacing.lg))
        FitCard {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Next: Plank", style = MaterialTheme.typography.titleMedium)
                Text("30 sec", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            ProgressRing(progress = seconds / 30f, size = 220.dp, strokeWidth = 14.dp) {
                Text(formatTime(seconds), style = MaterialTheme.typography.headlineLarge.copy(fontSize = 44.sp))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            SecondaryButton("Skip", { seconds = 30 }, Modifier.weight(1f))
            if (seconds == 0) PrimaryButton("Finish", onFinish, Modifier.weight(1f))
            else PrimaryButton(if (running) "Pause" else "Resume", { running = !running }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(Spacing.lg))
    }
}
