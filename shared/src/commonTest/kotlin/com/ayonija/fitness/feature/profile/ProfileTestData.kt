package com.ayonija.fitness.feature.profile

import com.ayonija.fitness.feature.profile.domain.ActivityLevel
import com.ayonija.fitness.feature.profile.domain.Diet
import com.ayonija.fitness.feature.profile.domain.Equipment
import com.ayonija.fitness.feature.profile.domain.Experience
import com.ayonija.fitness.feature.profile.domain.Gender
import com.ayonija.fitness.feature.profile.domain.Goal
import com.ayonija.fitness.feature.profile.domain.UserProfile

fun sampleProfile(
    age: Int = 28,
    goal: Goal = Goal.GENERAL_FITNESS,
    equipment: Set<Equipment> = setOf(Equipment.GYM, Equipment.DUMBBELLS),
    workoutDays: Set<Int> = setOf(0, 2, 4),
) = UserProfile(
    age = age,
    gender = Gender.FEMALE,
    heightCm = 165,
    weightKg = 58.5,
    targetWeightKg = 55.0,
    goal = goal,
    activityLevel = ActivityLevel.MODERATE,
    experience = Experience.BEGINNER,
    diet = Diet.VEGETARIAN,
    allergies = "peanuts",
    equipment = equipment,
    workoutDays = workoutDays,
)
