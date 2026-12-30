package com.ayonija.fitness.feature.auth

import com.ayonija.fitness.feature.auth.domain.AuthResult
import com.ayonija.fitness.feature.auth.domain.LoginUseCase
import com.ayonija.fitness.feature.auth.domain.SignUpUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class SignInMessagesTest {
    private suspend fun errorOf(login: LoginUseCase, email: String, password: String) =
        assertIs<AuthResult.Invalid>(login(email, password)).errors.single()

    @Test
    fun noAccountOnThePhoneTellsTheUserToSignUp() = runTest {
        val message = errorOf(LoginUseCase(FakeAuth()), "asha@example.com", "Strong123")
        assertEquals("No account on this device yet. Please sign up.", message)
    }

    @Test
    fun unknownEmailAndWrongPasswordGetDifferentClearMessages() = runTest {
        val repo = FakeAuth()
        SignUpUseCase(repo).invoke("Asha", "asha@example.com", "Strong123", "Strong123")
        val login = LoginUseCase(repo)
        assertEquals("No account with this email on this device.", errorOf(login, "other@example.com", "Strong123"))
        assertEquals("Password is incorrect", errorOf(login, "ASHA@example.com", "WrongPass9"))
    }

    @Test
    fun lockoutStillAppliesWhateverTheReason() = runTest {
        val login = LoginUseCase(FakeAuth())
        repeat(LoginUseCase.MAX_FAILURES) { login("asha@example.com", "Strong123") }
        assertTrue(errorOf(login, "asha@example.com", "Strong123").startsWith("Too many attempts"))
    }
}
