package com.ayonija.fitness.feature.profile.domain

import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    /** Emits null until the user finishes setup. */
    val profile: Flow<UserProfile?>
    suspend fun save(profile: UserProfile)
}
