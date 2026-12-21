package com.ayonija.fitness.feature.workout.domain

import com.ayonija.fitness.feature.profile.domain.Equipment
import com.ayonija.fitness.feature.profile.domain.Equipment.BANDS
import com.ayonija.fitness.feature.profile.domain.Equipment.DUMBBELLS
import com.ayonija.fitness.feature.profile.domain.Equipment.GYM
import com.ayonija.fitness.feature.profile.domain.Experience
import com.ayonija.fitness.feature.profile.domain.Experience.ADVANCED
import com.ayonija.fitness.feature.profile.domain.Experience.BEGINNER
import com.ayonija.fitness.feature.profile.domain.Experience.INTERMEDIATE
import com.ayonija.fitness.feature.workout.domain.Impact.HIGH
import com.ayonija.fitness.feature.workout.domain.MovementPattern.CARDIO
import com.ayonija.fitness.feature.workout.domain.MovementPattern.CORE
import com.ayonija.fitness.feature.workout.domain.MovementPattern.HINGE
import com.ayonija.fitness.feature.workout.domain.MovementPattern.LUNGE
import com.ayonija.fitness.feature.workout.domain.MovementPattern.PULL
import com.ayonija.fitness.feature.workout.domain.MovementPattern.PUSH
import com.ayonija.fitness.feature.workout.domain.MovementPattern.SQUAT

/** Curated exercise list. Order matters: earlier entries are preferred when several fit. */
object ExerciseLibrary {
    private fun e(
        id: String, name: String, emoji: String, pattern: MovementPattern, level: Experience,
        equipment: Set<Equipment> = emptySet(), impact: Impact = Impact.LOW, timed: Boolean = false,
    ) = Exercise(id, name, emoji, pattern, equipment, level, impact, timed)

    val all: List<Exercise> = listOf(
        // Squat
        e("bodyweight_squat", "Bodyweight Squat", "🦵", SQUAT, BEGINNER),
        e("goblet_squat", "Goblet Squat", "🏋️", SQUAT, BEGINNER, setOf(DUMBBELLS)),
        e("leg_press", "Leg Press", "🦵", SQUAT, BEGINNER, setOf(GYM)),
        e("band_squat", "Banded Squat", "🦵", SQUAT, BEGINNER, setOf(BANDS)),
        e("back_squat", "Barbell Back Squat", "🏋️", SQUAT, INTERMEDIATE, setOf(GYM)),
        e("jump_squat", "Jump Squat", "⚡", SQUAT, INTERMEDIATE, impact = HIGH),
        // Hinge
        e("glute_bridge", "Glute Bridge", "🍑", HINGE, BEGINNER),
        e("dumbbell_rdl", "Dumbbell Romanian Deadlift", "🏋️", HINGE, BEGINNER, setOf(DUMBBELLS)),
        e("band_good_morning", "Banded Good Morning", "🧘", HINGE, BEGINNER, setOf(BANDS)),
        e("romanian_deadlift", "Romanian Deadlift", "🏋️", HINGE, INTERMEDIATE, setOf(GYM)),
        e("single_leg_bridge", "Single-Leg Glute Bridge", "🍑", HINGE, INTERMEDIATE),
        e("deadlift", "Deadlift", "🏋️", HINGE, ADVANCED, setOf(GYM)),
        // Lunge
        e("reverse_lunge", "Reverse Lunge", "🚶", LUNGE, BEGINNER),
        e("step_up", "Step-Up", "🪜", LUNGE, BEGINNER),
        e("dumbbell_lunge", "Dumbbell Lunge", "🏋️", LUNGE, BEGINNER, setOf(DUMBBELLS)),
        e("split_squat", "Split Squat", "🦵", LUNGE, INTERMEDIATE),
        e("bulgarian_split_squat", "Bulgarian Split Squat", "🏋️", LUNGE, INTERMEDIATE, setOf(DUMBBELLS, GYM)),
        e("jump_lunge", "Jump Lunge", "⚡", LUNGE, INTERMEDIATE, impact = HIGH),
        // Push
        e("incline_pushup", "Incline Push-Up", "💪", PUSH, BEGINNER),
        e("pushup", "Push-Up", "💪", PUSH, BEGINNER),
        e("dumbbell_press", "Dumbbell Chest Press", "🏋️", PUSH, BEGINNER, setOf(DUMBBELLS)),
        e("band_chest_press", "Banded Chest Press", "💪", PUSH, BEGINNER, setOf(BANDS)),
        e("machine_shoulder_press", "Machine Shoulder Press", "🏋️", PUSH, BEGINNER, setOf(GYM)),
        e("overhead_press", "Dumbbell Overhead Press", "🏋️", PUSH, INTERMEDIATE, setOf(DUMBBELLS)),
        e("pike_pushup", "Pike Push-Up", "💪", PUSH, INTERMEDIATE),
        e("bench_press", "Barbell Bench Press", "🏋️", PUSH, INTERMEDIATE, setOf(GYM)),
        // Pull
        e("superman", "Superman Hold", "🦸", PULL, BEGINNER, timed = true),
        e("dumbbell_row", "Dumbbell Row", "🏋️", PULL, BEGINNER, setOf(DUMBBELLS)),
        e("band_row", "Banded Row", "🎗️", PULL, BEGINNER, setOf(BANDS)),
        e("lat_pulldown", "Lat Pulldown", "🏋️", PULL, BEGINNER, setOf(GYM)),
        e("seated_cable_row", "Seated Cable Row", "🏋️", PULL, BEGINNER, setOf(GYM)),
        e("band_pull_apart", "Band Pull-Apart", "🎗️", PULL, BEGINNER, setOf(BANDS)),
        e("pullup", "Pull-Up", "🏋️", PULL, INTERMEDIATE, setOf(GYM)),
        // Core
        e("plank", "Plank", "🧱", CORE, BEGINNER, timed = true),
        e("dead_bug", "Dead Bug", "🪲", CORE, BEGINNER),
        e("bird_dog", "Bird Dog", "🐕", CORE, BEGINNER),
        e("bicycle_crunch", "Bicycle Crunch", "🚲", CORE, BEGINNER),
        e("mountain_climber", "Mountain Climber", "⛰️", CORE, INTERMEDIATE, impact = HIGH, timed = true),
        e("hanging_leg_raise", "Hanging Leg Raise", "🏋️", CORE, ADVANCED, setOf(GYM)),
        // Cardio (timed)
        e("brisk_walk", "Brisk Walk / March", "🚶", CARDIO, BEGINNER, timed = true),
        e("cycling", "Stationary Cycling", "🚴", CARDIO, BEGINNER, setOf(GYM), timed = true),
        e("jumping_jacks", "Jumping Jacks", "🤸", CARDIO, BEGINNER, impact = HIGH, timed = true),
        e("high_knees", "High Knees", "🏃", CARDIO, BEGINNER, impact = HIGH, timed = true),
        e("burpee", "Burpees", "⚡", CARDIO, INTERMEDIATE, impact = HIGH, timed = true),
    )
}
