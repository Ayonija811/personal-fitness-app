package com.ayonija.fitness.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Spacing scale (use these instead of raw dp values in screens). */
object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

val FitMateShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp), // cards
    large = RoundedCornerShape(24.dp), // sheets, big cards
)

/** Fully rounded corners for buttons and chips. */
val PillShape = RoundedCornerShape(50)
