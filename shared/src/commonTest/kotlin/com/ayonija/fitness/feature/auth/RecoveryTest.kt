package com.ayonija.fitness.feature.auth

import com.ayonija.fitness.feature.auth.domain.AttemptLimiter
import com.ayonija.fitness.feature.auth.domain.AuthResult
import com.ayonija.fitness.feature.auth.domain.CreateRecoveryCodeUseCase
import com.ayonija.fitness.feature.auth.domain.LoginUseCase
import com.ayonija.fitness.feature.auth.domain.RecoveryCode
import com.ayonija.fitness.feature.auth.domain.RecoveryResult
import com.ayonija.fitness.feature.auth.domain.ResetPasswordUseCase
import com.ayonija.fitness.feature.auth.domain.SignUpUseCase
import com.ayonija.fitness.feature.auth.domain.secureRandomBytes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class RecoveryTest {
    private val email = "asha@example.com"
    private val password = "Strong123"

    private suspend fun signedUp(repo: FakeAuth): String {
        val result = SignUpUseCase(repo).invoke("Asha", email, password, password)
        return assertIs<AuthResult.Success>(result).recoveryCode!!
    }

    @Test
    fun codeLooksRightAndIsNormalized() {
        val code = RecoveryCode.generate(::secureRandomBytes)
        assertTrue(Regex("[A-Z2-9]{4}(-[A-Z2-9]{4}){3}").matches(code), code)
        assertEquals(code, RecoveryCode.normalize(code.lowercase().replace("-", " ")))
        assertNull(RecoveryCode.normalize("ABCD-EFGH"))
        assertNotEquals(code, RecoveryCode.generate(::secureRandomBytes))
    }

    @Test
    fun signUpReturnsACodeThatIsStoredOnlyAsAHash() = runTest {
        val repo = FakeAuth()
        val code = signedUp(repo)
        val stored = repo.creds.getValue(email)
        assertTrue(stored.recoveryHash != null && stored.recoverySalt != null)
        assertTrue(!stored.recoveryHash!!.contains(code.replace("-", "")))
    }

    @Test
    fun resetChangesThePasswordAndRotatesTheCode() = runTest {
        val repo = FakeAuth()
        val code = signedUp(repo)
        val reset = ResetPasswordUseCase(repo)
        val result = assertIs<RecoveryResult.Success>(reset(email, code.lowercase(), "NewPass456", "NewPass456"))
        assertNotEquals(code, result.newCode)
        val login = LoginUseCase(repo)
        assertIs<AuthResult.Invalid>(login(email, password))
        assertIs<AuthResult.Success>(login(email, "NewPass456"))
        // the old code is used up
        assertIs<RecoveryResult.Invalid>(reset(email, code, "Another789", "Another789"))
        // the new one works
        assertIs<RecoveryResult.Success>(reset(email, result.newCode, "Another789", "Another789"))
    }

    @Test
    fun wrongCodeUnknownEmailAndWeakPasswordAreRejected() = runTest {
        val repo = FakeAuth()
        val code = signedUp(repo)
        val reset = ResetPasswordUseCase(repo)
        val wrong = assertIs<RecoveryResult.Invalid>(reset(email, "AAAA-AAAA-AAAA-AAAA", "NewPass456", "NewPass456"))
        val unknown = assertIs<RecoveryResult.Invalid>(reset("nobody@example.com", code, "NewPass456", "NewPass456"))
        assertEquals(wrong.errors, unknown.errors) // cannot tell which part was wrong
        assertIs<RecoveryResult.Invalid>(reset(email, code, "short", "short"))
        assertIs<AuthResult.Success>(LoginUseCase(repo).invoke(email, password)) // nothing changed
    }

    @Test
    fun accountWithoutACodeCannotBeResetUntilItMakesOne() = runTest {
        val repo = FakeAuth()
        val code = signedUp(repo)
        repo.creds[email] = repo.creds.getValue(email).copy(recoveryHash = null, recoverySalt = null) // account from before recovery codes
        assertIs<RecoveryResult.Invalid>(ResetPasswordUseCase(repo)(email, code, "NewPass456", "NewPass456"))
        val created = assertIs<RecoveryResult.Success>(CreateRecoveryCodeUseCase(repo)(password))
        assertIs<RecoveryResult.Success>(ResetPasswordUseCase(repo)(email, created.newCode, "NewPass456", "NewPass456"))
    }

    @Test
    fun creatingANewCodeNeedsThePasswordAndKillsTheOldCode() = runTest {
        val repo = FakeAuth()
        val old = signedUp(repo)
        val create = CreateRecoveryCodeUseCase(repo)
        assertIs<RecoveryResult.Invalid>(create("WrongPass1"))
        val fresh = assertIs<RecoveryResult.Success>(create(password)).newCode
        assertNotEquals(old, fresh)
        assertIs<RecoveryResult.Invalid>(ResetPasswordUseCase(repo)(email, old, "NewPass456", "NewPass456"))
    }

    @Test
    fun repeatedWrongCodesAreBlockedForAWhile() = runTest {
        val repo = FakeAuth()
        val code = signedUp(repo)
        var now = 0L
        val reset = ResetPasswordUseCase(repo, limiter = AttemptLimiter({ now }))
        repeat(5) { reset(email, "AAAA-AAAA-AAAA-AAAA", "NewPass456", "NewPass456") }
        val blocked = assertIs<RecoveryResult.Invalid>(reset(email, code, "NewPass456", "NewPass456"))
        assertTrue(blocked.errors.single().startsWith("Too many attempts"))
        now += 31_000
        assertIs<RecoveryResult.Success>(reset(email, code, "NewPass456", "NewPass456"))
    }
}
