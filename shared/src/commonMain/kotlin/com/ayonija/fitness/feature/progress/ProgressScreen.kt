package com.ayonija.fitness.feature.progress

import com.ayonija.fitness.feature.settings.domain.UnitSystem
import com.ayonija.fitness.feature.settings.domain.Units
import androidx.compose.foundation.Canvas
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
import com.ayonija.fitness.core.designsystem.components.OutlineButton
import com.ayonija.fitness.core.designsystem.components.ScreenHeader
import com.ayonija.fitness.feature.progress.domain.WeightRange
import com.ayonija.fitness.feature.progress.domain.WeightSummary
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ayonija.fitness.feature.history.domain.HistoryView
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProgressScreen(onOpenAttendance: () -> Unit, onLogWeight: () -> Unit, viewModel: ProgressViewModel = koinViewModel()) {
    val history by viewModel.history.collectAsStateWithLifecycle()
    val weight by viewModel.weight.collectAsStateWithLifecycle()
    val range by viewModel.range.collectAsStateWithLifecycle()
    val units by viewModel.units.collectAsStateWithLifecycle()
    ProgressContent(history, weight, range, viewModel::setRange, onOpenAttendance, onLogWeight, units)
}

@Composable
fun ProgressContent(
    history: HistoryView?,
    weight: WeightSummary?,
    range: WeightRange,
    onRange: (WeightRange) -> Unit,
    onOpenAttendance: () -> Unit,
    onLogWeight: () -> Unit,
    units: UnitSystem = UnitSystem.METRIC,
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        ScreenHeader("Your Progress")
        FilterChipRow(WeightRange.entries.map { it.label }, range.ordinal, { onRange(WeightRange.entries[it]) })
        WeightCard(weight, onLogWeight, units)
        val stats = history?.stats
        FitCard {
            Row(Modifier.fillMaxWidth()) {
                Text("Workout Days This Month", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text("🏆", fontSize = 24.sp)
            }
            Text("${stats?.thisMonthDays ?: 0} / ${stats?.monthTarget ?: 0}", style = MaterialTheme.typography.headlineMedium)
            FitLinearProgress(ratio(stats?.thisMonthDays, stats?.monthTarget), Modifier.padding(top = Spacing.sm))
        }
        FitCard(onClick = onOpenAttendance) {
            Row(Modifier.fillMaxWidth()) {
                Text("Gym Attendance", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text("View calendar ›", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Row(Modifier.fillMaxWidth().padding(top = Spacing.sm)) {
                Text("This week: ${stats?.thisWeekDays ?: 0} / ${stats?.weeklyTarget ?: 0} workouts", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                if ((stats?.streakDays ?: 0) > 0) Text("🔥 ${stats?.streakDays} day streak", style = MaterialTheme.typography.labelLarge, color = FitMateColors.Calories)
            }
            FitLinearProgress(ratio(stats?.thisWeekDays, stats?.weeklyTarget), Modifier.padding(top = Spacing.sm), FitMateColors.Success)
        }
    }
}

private fun ratio(done: Int?, target: Int?): Float =
    if (done == null || target == null || target == 0) 0f else (done.toFloat() / target).coerceIn(0f, 1f)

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

@Composable
private fun WeightCard(weight: WeightSummary?, onLogWeight: () -> Unit, units: UnitSystem) {
    FitCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text("Weight", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            val change = weight?.changeKg
            if (change != null) {
                val sign = if (change > 0.05) "↑ +" else if (change < -0.05) "↓ " else "→ "
                val color = when (weight.changeIsGood) {
                    true -> FitMateColors.Success
                    false -> FitMateColors.Warning
                    null -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Text("$sign${Units.formatNumber(Units.kgToDisplay(change, units))} ${Units.weightUnit(units)}", style = MaterialTheme.typography.labelLarge, color = color)
            }
        }
        if (weight == null) return@FitCard
        Text(Units.formatWeight(weight.currentKg, units), style = MaterialTheme.typography.headlineLarge.copy(fontSize = 36.sp))
        if (weight.hasChart) WeightChart(weight.points)
        else Text(
            "Log your weight on at least two days in this period to see the chart.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = Spacing.sm),
        )
        Text("Target ${Units.formatWeight(weight.targetKg, units)}", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = Spacing.sm))
        FitLinearProgress(weight.goalProgress, Modifier.padding(top = Spacing.xs), FitMateColors.Success)
        Text(
            if (weight.loggedToday) "Weighed in today ✓. Tap to correct." else "Not logged today",
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = Spacing.xs),
        )
        Spacer(Modifier.height(Spacing.sm))
        OutlineButton("⚖️  Log weight", onLogWeight)
    }
}
