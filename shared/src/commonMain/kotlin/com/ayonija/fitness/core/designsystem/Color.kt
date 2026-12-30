package com.ayonija.fitness.core.designsystem

import androidx.compose.ui.graphics.Color

/** Raw FitMate palette. Hex values are a first pass based on the UI mockup; tune as needed. */
object FitMateColors {
    // Purple brand scale
    val Purple700 = Color(0xFF4C27B8)
    val Purple500 = Color(0xFF6A3DE8) // primary
    val Purple300 = Color(0xFFB9A2F5)
    val Purple100 = Color(0xFFEDE7FD) // light container
    val Purple50 = Color(0xFFF8F6FF) // app background

    // Neutrals
    val White = Color(0xFFFFFFFF)
    val Ink900 = Color(0xFF1B1530) // main text
    val Ink500 = Color(0xFF6E6A80) // secondary text
    val Line = Color(0xFFE3DDF5) // borders / dividers

    // Dark theme
    val DarkBackground = Color(0xFF120E21)
    val DarkSurface = Color(0xFF1E1832)
    val DarkContainer = Color(0xFF2E2552)
    val DarkLine = Color(0xFF3A3160)
    val DarkText = Color(0xFFEFEBFA)
    val DarkTextSecondary = Color(0xFFB4AECB)
    val DarkInk = Color(0xFF1B1530)
    val ErrorLight = Color(0xFFFF8A8A)

    // Feature accents
    val Success = Color(0xFF3DBE7A) // progress, protein
    val Warning = Color(0xFFF5A524) // fats
    val Water = Color(0xFF3AA0F0) // hydration
    val Calories = Color(0xFFFF8A3D) // calories / streak
    val Error = Color(0xFFD64545)
}
