package com.ayonija.fitness.feature.profile.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.db.UserProfileRow
import com.ayonija.fitness.feature.profile.domain.ActivityLevel
import com.ayonija.fitness.feature.profile.domain.Diet
import com.ayonija.fitness.feature.profile.domain.Equipment
import com.ayonija.fitness.feature.profile.domain.Experience
import com.ayonija.fitness.feature.profile.domain.Gender
import com.ayonija.fitness.feature.profile.domain.Goal
import com.ayonija.fitness.feature.profile.domain.ProfileRepository
import com.ayonija.fitness.feature.profile.domain.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SqlDelightProfileRepository(database: FitMateDatabase) : ProfileRepository {
    private val queries = database.userProfileQueries

    override val profile: Flow<UserProfile?> =
        queries.selectProfile().asFlow().mapToOneOrNull(Dispatchers.Default).map { it?.toDomain() }

    override suspend fun save(profile: UserProfile) {
        withContext(Dispatchers.Default) {
            queries.upsertProfile(
                age = profile.age.toLong(),
                gender = profile.gender.name,
                heightCm = profile.heightCm.toLong(),
                weightKg = profile.weightKg,
                targetWeightKg = profile.targetWeightKg,
                goal = profile.goal.name,
                activityLevel = profile.activityLevel.name,
                experience = profile.experience.name,
                diet = profile.diet.name,
                allergies = profile.allergies,
                equipment = profile.equipment.joinToString(",") { it.name },
                workoutDays = profile.workoutDays.sorted().joinToString(","),
            )
        }
    }
}

private fun UserProfileRow.toDomain() = UserProfile(
    age = age.toInt(),
    gender = Gender.valueOf(gender),
    heightCm = heightCm.toInt(),
    weightKg = weightKg,
    targetWeightKg = targetWeightKg,
    goal = Goal.valueOf(goal),
    activityLevel = ActivityLevel.valueOf(activityLevel),
    experience = Experience.valueOf(experience),
    diet = Diet.valueOf(diet),
    allergies = allergies,
    equipment = equipment.split(",").filter { it.isNotBlank() }.map { Equipment.valueOf(it) }.toSet(),
    workoutDays = workoutDays.split(",").filter { it.isNotBlank() }.map { it.toInt() }.toSet(),
)
