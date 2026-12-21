package com.ayonija.fitness.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayonija.fitness.core.designsystem.FitMateColors
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.EmojiBadge
import com.ayonija.fitness.core.designsystem.components.FitCard
import com.ayonija.fitness.core.designsystem.components.FitLinearProgress
import com.ayonija.fitness.core.designsystem.components.OutlineButton
import com.ayonija.fitness.core.designsystem.components.PrimaryButton
import com.ayonija.fitness.core.designsystem.components.ProgressRing
import com.ayonija.fitness.core.designsystem.components.SectionTitle

@Composable
fun HomeScreen(onOpenChat: () -> Unit, waterMl: Int, onAddWater: (Int) -> Unit, onStartWorkout: () -> Unit, onOpenHydration: () -> Unit, onOpenProfile: () -> Unit, onOpenRecipes: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Row(Modifier.fillMaxWidth().padding(top = Spacing.md), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).clickable(onClick = onOpenProfile)) {
                Text("Hello! 👋", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Ayonija", style = MaterialTheme.typography.headlineMedium)
            }
            Text("🔔", fontSize = 24.sp)
        }

        FitCard(Modifier.background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f), MaterialTheme.shapes.medium)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Today's Goal", style = MaterialTheme.typography.titleMedium)
                    Text("Complete your workout", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                ProgressRing(progress = 0f, size = 80.dp) { Text("0%", style = MaterialTheme.typography.labelLarge) }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            StatTile("🔥", "0", "Calories", FitMateColors.Calories, Modifier.weight(1f))
            StatTile("👣", "0", "Steps", FitMateColors.Success, Modifier.weight(1f))
            StatTile("💧", "$waterMl ml", "Water", FitMateColors.Water, Modifier.weight(1f), onClick = onOpenHydration)
        }

        FitCard(onClick = onOpenChat) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmojiBadge("🤖", size = 48.dp)
                Column(Modifier.weight(1f).padding(horizontal = Spacing.md)) {
                    Text("Ask FitMate", style = MaterialTheme.typography.titleMedium)
                    Text("Workouts, meals and hydration help", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("›", fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        SectionTitle("Water Intake", action = "Details", onAction = onOpenHydration)
        FitCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("💧", fontSize = 28.sp)
                Column(Modifier.weight(1f).padding(horizontal = Spacing.md)) {
                    Text("$waterMl / 2000 ml", style = MaterialTheme.typography.titleMedium)
                    FitLinearProgress(waterMl / 2000f, Modifier.padding(top = Spacing.sm), FitMateColors.Water)
                }
            }
            Row(Modifier.padding(top = Spacing.md), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                OutlineButton("+250 ml", { onAddWater(250) }, Modifier.weight(1f))
                OutlineButton("+500 ml", { onAddWater(500) }, Modifier.weight(1f))
            }
        }

        SectionTitle("Today's Workout")
        FitCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmojiBadge("🧘")
                Column(Modifier.weight(1f).padding(horizontal = Spacing.md)) {
                    Text("Full Body Workout", style = MaterialTheme.typography.titleMedium)
                    Text("20 min • Beginner", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                PrimaryButton("Start", onStartWorkout, Modifier.weight(0.6f))
            }
        }

        SectionTitle("Healthy Recipe", action = "See all", onAction = onOpenRecipes)
        FitCard(onClick = onOpenRecipes) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmojiBadge("🥘")
                Text("Veggie Bowl", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f).padding(horizontal = Spacing.md))
                Text("›", fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun StatTile(emoji: String, value: String, label: String, accent: androidx.compose.ui.graphics.Color, modifier: Modifier, onClick: (() -> Unit)? = null) {
    FitCard(modifier, onClick) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = 22.sp)
            Text(value, style = MaterialTheme.typography.titleMedium, color = accent, textAlign = TextAlign.Center)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
