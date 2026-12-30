package com.ayonija.fitness.feature.auth

import com.ayonija.fitness.feature.auth.domain.Account
import com.ayonija.fitness.feature.auth.domain.AuthRepository
import com.ayonija.fitness.feature.auth.domain.AuthResult
import com.ayonija.fitness.feature.auth.domain.AuthValidator
import com.ayonija.fitness.feature.auth.domain.LoginUseCase
import com.ayonija.fitness.feature.auth.domain.LogoutUseCase
import com.ayonija.fitness.feature.auth.domain.PasswordHasher
import com.ayonija.fitness.feature.auth.domain.SignUpUseCase
import com.ayonija.fitness.feature.auth.domain.StartDestination
import com.ayonija.fitness.feature.auth.domain.StoredCredentials
import com.ayonija.fitness.feature.auth.domain.decideStart
import com.ayonija.fitness.feature.auth.domain.hexToBytes
import com.ayonija.fitness.feature.auth.domain.secureRandomBytes
import com.ayonija.fitness.feature.auth.domain.toHex
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

internal class FakeAuth : AuthRepository {
    val creds = mutableMapOf<String, StoredCredentials>()
    private val session = MutableStateFlow<Long?>(null)
    private var nextId = 1L
    override val currentAccount: Flow<Account?> = kotlinx.coroutines.flow.combine(session, MutableStateFlow(Unit)) { id, _ -> creds.values.firstOrNull { it.account.id == id }?.account }
    override suspend fun hasAccounts() = creds.isNotEmpty()
    override suspend fun create(name: String, email: String, passwordHash: String, salt: String, iterations: Int): Account? {
        if (email in creds) return null
        val a = Account(nextId++, name, email)
        creds[email] = StoredCredentials(a, passwordHash, salt, iterations)
        return a
    }
    override suspend fun credentialsFor(email: String) = creds[email]
    override suspend fun setSession(accountId: Long?) { session.value = accountId }
    override suspend fun updatePassword(accountId: Long, passwordHash: String, salt: String, iterations: Int) {
        val e = creds.entries.first { it.value.account.id == accountId }
        creds[e.key] = e.value.copy(passwordHash = passwordHash, salt = salt, iterations = iterations)
    }
    override suspend fun saveRecovery(accountId: Long, recoveryHash: String, recoverySalt: String) {
        val e = creds.entries.first { it.value.account.id == accountId }
        creds[e.key] = e.value.copy(recoveryHash = recoveryHash, recoverySalt = recoverySalt)
    }
}

class AuthTest {
    private fun hex(b: ByteArray) = b.toHex()

    // --- Published test vectors, so the hashing is known to be correct ---
    @Test
    fun sha256KnownVectors() {
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", hex(PasswordHasher.sha256(ByteArray(0))))
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", hex(PasswordHasher.sha256("abc".encodeToByteArray())))
        // 56 bytes forces a second padding block
        assertEquals(
            "248d6a61d20638b8e5c026930c3e6039a33ce45964ff2167f6ecedd419db06c1",
            hex(PasswordHasher.sha256("abcdbcdecdefdefgefghfghighijhijkijkljklmklmnlmnomnopnopq".encodeToByteArray())),
        )
    }

    @Test
    fun hmacSha256Rfc4231Case1() {
        val key = ByteArray(20) { 0x0b }
        assertEquals("b0344c61d8db38535ca8afceaf0bf12b881dc200c9833da726e9376c2e32cff7", hex(PasswordHasher.hmacSha256(key, "Hi There".encodeToByteArray())))
    }

    @Test
    fun pbkdf2KnownVectors() {
        val salt = "salt".encodeToByteArray()
        assertEquals("120fb6cffcf8b32c43e7225256c4f837a86548c92ccc35480805987cb70be17b", hex(PasswordHasher.pbkdf2("password".encodeToByteArray(), salt, 1, 32)))
        assertEquals("ae4d0c95af6b46d32d0adff928f06dd02a303f8ef3c251dfd6e2d85a95474c43", hex(PasswordHasher.pbkdf2("password".encodeToByteArray(), salt, 2, 32)))
    }

    @Test
    fun hashMatchesOnlyTheRightPasswordAndSalt() {
        val salt = ByteArray(16) { it.toByte() }
        val h = PasswordHasher.hash("Secret123", salt, 100)
        assertTrue(PasswordHasher.matches("Secret123", salt, 100, h))
        assertFalse(PasswordHasher.matches("secret123", salt, 100, h))
        assertFalse(PasswordHasher.matches("Secret123", ByteArray(16) { 9 }, 100, h))
        assertEquals("0a0b".hexToBytes().toList(), listOf<Byte>(10, 11))
    }

    @Test
    fun secureRandomGivesDifferentBytes() {
        val a = secureRandomBytes(16)
        val b = secureRandomBytes(16)
        assertEquals(16, a.size)
        assertNotEquals(a.toList(), b.toList())
    }

    // --- Validation ---
    @Test
    fun signUpValidation() {
        assertTrue(AuthValidator.validateSignUp("Asha", "asha@example.com", "abcd1234", "abcd1234").isEmpty())
        assertEquals(1, AuthValidator.validateSignUp("A", "asha@example.com", "abcd1234", "abcd1234").size)
        assertTrue(AuthValidator.validateSignUp("Asha", "not-an-email", "abcd1234", "abcd1234").any { "email" in it })
        assertTrue(AuthValidator.validateSignUp("Asha", "a@b.co", "short1", "short1").any { "at least" in it })
        assertTrue(AuthValidator.validateSignUp("Asha", "a@b.co", "onlyletters", "onlyletters").any { "letter and one number" in it })
        assertTrue(AuthValidator.validateSignUp("Asha", "a@b.co", "abcd1234", "abcd12345").any { "match" in it })
        assertTrue(AuthValidator.validateSignUp("Asha", "a@b.co", "a1".repeat(40), "a1".repeat(40)).any { "at most" in it })
    }

    // --- Sign up and login ---
    private val fastSalt = { n: Int -> ByteArray(n) { 7 } }

    @Test
    fun signUpStoresAHashNotThePasswordAndSignsIn() = runTest {
        val repo = FakeAuth()
        val r = SignUpUseCase(repo, fastSalt)("  Asha ", " Asha@Example.com ", "abcd1234", "abcd1234")
        assertIs<AuthResult.Success>(r)
        val stored = repo.creds.getValue("asha@example.com")
        assertEquals("Asha", stored.account.name)
        assertNotEquals("abcd1234", stored.passwordHash)
        assertFalse("abcd1234" in stored.passwordHash)
        assertEquals(1L, repo.currentAccount.first()?.id)
    }

    @Test
    fun onlyOneAccountPerDevice() = runTest {
        val repo = FakeAuth()
        val signUp = SignUpUseCase(repo, fastSalt)
        signUp("Asha", "asha@example.com", "abcd1234", "abcd1234")
        val second = signUp("Ben", "ben@example.com", "abcd1234", "abcd1234")
        assertIs<AuthResult.Invalid>(second)
        assertTrue(second.errors.single().contains("already exists"))
    }

    @Test
    fun invalidSignUpCreatesNothing() = runTest {
        val repo = FakeAuth()
        assertIs<AuthResult.Invalid>(SignUpUseCase(repo, fastSalt)("A", "bad", "x", "y"))
        assertTrue(repo.creds.isEmpty())
    }

    @Test
    fun loginWorksCaseInsensitiveOnEmailAndRejectsWrongPassword() = runTest {
        val repo = FakeAuth()
        SignUpUseCase(repo, fastSalt)("Asha", "asha@example.com", "abcd1234", "abcd1234")
        repo.setSession(null)
        val login = LoginUseCase(repo) { 0L }
        assertIs<AuthResult.Success>(login(" ASHA@example.com", "abcd1234"))
        repo.setSession(null)
        val bad = login("asha@example.com", "wrongpass1")
        assertIs<AuthResult.Invalid>(bad)
        assertNull(repo.currentAccount.first())
        // the account is only on this phone, so the messages say which part is wrong (see SignInMessagesTest)
        assertEquals(listOf("Password is incorrect"), bad.errors)
        assertEquals(listOf("No account with this email on this device."), (login("nobody@example.com", "abcd1234") as AuthResult.Invalid).errors)
    }

    @Test
    fun fiveWrongTriesLockLoginForThirtySecondsThenItWorksAgain() = runTest {
        val repo = FakeAuth()
        SignUpUseCase(repo, fastSalt)("Asha", "asha@example.com", "abcd1234", "abcd1234")
        var now = 1_000L
        val login = LoginUseCase(repo) { now }
        repeat(LoginUseCase.MAX_FAILURES) { login("asha@example.com", "nope12345") }
        val locked = login("asha@example.com", "abcd1234") // right password, but locked
        assertIs<AuthResult.Invalid>(locked)
        assertTrue("Too many" in locked.errors.single())
        now += LoginUseCase.LOCK_MILLIS + 1
        assertIs<AuthResult.Success>(login("asha@example.com", "abcd1234"))
    }

    @Test
    fun logoutClearsTheSession() = runTest {
        val repo = FakeAuth()
        SignUpUseCase(repo, fastSalt)("Asha", "asha@example.com", "abcd1234", "abcd1234")
        LogoutUseCase(repo)()
        assertNull(repo.currentAccount.first())
        assertTrue(repo.hasAccounts())
    }

    // --- Where the app opens ---
    @Test
    fun startDestinationRules() {
        assertEquals(StartDestination.MAIN, decideStart(hasProfile = true, signedIn = true, hasAccounts = true))
        assertEquals(StartDestination.SETUP, decideStart(hasProfile = false, signedIn = true, hasAccounts = true))
        assertEquals(StartDestination.LOGIN, decideStart(hasProfile = true, signedIn = false, hasAccounts = true))
        assertEquals(StartDestination.LOGIN, decideStart(hasProfile = false, signedIn = false, hasAccounts = true))
        assertEquals(StartDestination.MAIN, decideStart(hasProfile = true, signedIn = false, hasAccounts = false)) // from before accounts existed
        assertEquals(StartDestination.ONBOARDING, decideStart(hasProfile = false, signedIn = false, hasAccounts = false))
    }
}
