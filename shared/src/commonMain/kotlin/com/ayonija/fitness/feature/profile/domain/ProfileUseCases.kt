package com.ayonija.fitness.feature.profile.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

sealed interface SaveProfileResult {
    data object Success : SaveProfileResult
    data class Invalid(val errors: List<String>) : SaveProfileResult
}

class SaveProfileUseCase(private val repository: ProfileRepository) {
    suspend operator fun invoke(profile: UserProfile): SaveProfileResult {
        val errors = ProfileValidator.validate(profile)
        if (errors.isNotEmpty()) return SaveProfileResult.Invalid(errors)
        repository.save(profile)
        return SaveProfileResult.Success
    }
}

class ObserveProfileUseCase(private val repository: ProfileRepository) {
    operator fun invoke(): Flow<UserProfile?> = repository.profile
    suspend fun hasProfile(): Boolean = repository.profile.first() != null
}
