package com.ayonija.fitness.feature.profile

import com.ayonija.fitness.feature.profile.domain.ObserveProfileUseCase
import com.ayonija.fitness.feature.profile.domain.ProfileRepository
import com.ayonija.fitness.feature.profile.domain.SaveProfileResult
import com.ayonija.fitness.feature.profile.domain.SaveProfileUseCase
import com.ayonija.fitness.feature.profile.domain.UserProfile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest

private class FakeProfileRepository : ProfileRepository {
    val state = MutableStateFlow<UserProfile?>(null)
    override val profile: Flow<UserProfile?> = state
    override suspend fun save(profile: UserProfile) { state.value = profile }
}

class SaveProfileUseCaseTest {
    @Test
    fun savesValidProfile() = runTest {
        val repo = FakeProfileRepository()
        assertEquals(SaveProfileResult.Success, SaveProfileUseCase(repo)(sampleProfile()))
        assertEquals(sampleProfile(), repo.state.value)
    }

    @Test
    fun doesNotSaveInvalidProfile() = runTest {
        val repo = FakeProfileRepository()
        assertIs<SaveProfileResult.Invalid>(SaveProfileUseCase(repo)(sampleProfile(age = 12)))
        assertEquals(null, repo.state.value)
    }

    @Test
    fun hasProfileOnlyAfterSave() = runTest {
        val repo = FakeProfileRepository()
        val observe = ObserveProfileUseCase(repo)
        assertFalse(observe.hasProfile())
        SaveProfileUseCase(repo)(sampleProfile())
        assertTrue(observe.hasProfile())
    }
}
