package com.ayonija.fitness.feature.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayonija.fitness.core.designsystem.FitMateColors
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.FilterChipRow
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.FitLinearProgress
import com.ayonija.fitness.core.designsystem.components.ScreenHeader

private val weights = listOf(54f, 54.4f, 54.2f, 54.8f, 55.2f, 55f, 55.6f, 55f)

@Composable
fun ProgressScreen(onOpenAttendance: () -> Unit) {
    var range by remember { mutableIntStateOf(1) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        ScreenHeader("Your Progress")
        FilterChipRow(listOf("1W", "1M", "3M", "1Y"), range, { range = it })
        FitCard {
            Row(Modifier.fillMaxWidth()) {
                Text("Weight", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text("↑ +1 kg", style = MaterialTheme.typography.labelLarge, color = FitMateColors.Success)
            }
            Text("55 kg", style = MaterialTheme.typography.headlineLarge.copy(fontSize = 36.sp))
            WeightChart(weights)
        }
        FitCard {
            Row(Modifier.fillMaxWidth()) {
                Text("Workout Days", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text("🏆", fontSize = 24.sp)
            }
            Text("12 / 30", style = MaterialTheme.typography.headlineMedium)
            FitLinearProgress(12f / 30f, Modifier.padding(top = Spacing.sm))
        }
        FitCard(onClick = onOpenAttendance) {
            Row(Modifier.fillMaxWidth()) {
                Text("Gym Attendance", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text("View calendar ›", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Row(Modifier.fillMaxWidth().padding(top = Spacing.sm)) {
                Text("This week: 3 / 5 workouts", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Text("🔥 4 day streak", style = MaterialTheme.typography.labelLarge, color = FitMateColors.Calories)
            }
            FitLinearProgress(3f / 5f, Modifier.padding(top = Spacing.sm), FitMateColors.Success)
        }
    }
}

@Composable
private fun WeightChart(points: List<Float>) {
    val line = MaterialTheme.colorScheme.primary
    val fill = MaterialTheme.colorScheme.primaryContainer
    Canvas(Modifier.fillMaxWidth().height(140.dp).padding(top = Spacing.md)) {
        val min = points.min()
        val max = points.max()
        val range = (max - min).coerceAtLeast(0.1f)
        val stepX = size.width / (points.size - 1)
        fun point(i: Int) = Offset(i * stepX, size.height - ((points[i] - min) / range) * size.height * 0.85f - size.height * 0.05f)
        for (i in 0 until points.size - 1) {
            drawLine(line, point(i), point(i + 1), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
        }
        points.indices.forEach { i -> drawCircle(fill, 7.dp.toPx(), point(i)); drawCircle(line, 4.dp.toPx(), point(i)) }
    }
}
