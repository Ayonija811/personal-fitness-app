package com.ayonija.fitness.feature.auth.domain

import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

sealed interface AuthResult {
    /** [recoveryCode] is set only by sign-up: it is shown once and never stored in plain text. */
    data class Success(val account: Account, val recoveryCode: String? = null) : AuthResult
    data class Invalid(val errors: List<String>) : AuthResult
}

class SignUpUseCase(
    private val repository: AuthRepository,
    private val randomBytes: (Int) -> ByteArray = ::secureRandomBytes,
) {
    suspend operator fun invoke(name: String, email: String, password: String, confirm: String): AuthResult {
        val errors = AuthValidator.validateSignUp(name, email, password, confirm)
        if (errors.isNotEmpty()) return AuthResult.Invalid(errors)
        // Data on this phone belongs to one person, so a second account is not allowed.
        if (repository.hasAccounts()) return AuthResult.Invalid(listOf("An account already exists on this device. Please sign in."))
        val salt = randomBytes(16)
        val hash = PasswordHasher.hash(password, salt)
        val account = repository.create(name.trim(), AuthValidator.normalizeEmail(email), hash, salt.toHex(), PasswordHasher.DEFAULT_ITERATIONS)
            ?: return AuthResult.Invalid(listOf("An account with this email already exists. Please sign in."))
        val recoveryCode = repository.issueRecoveryCode(account.id, randomBytes)
        repository.setSession(account.id)
        return AuthResult.Success(account, recoveryCode)
    }
}

/** Keeps a single instance so failed attempts are counted across screens. */
class LoginUseCase(
    private val repository: AuthRepository,
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) {
    private var failures = 0
    private var lockedUntil = 0L

    suspend operator fun invoke(email: String, password: String): AuthResult {
        val now = nowMillis()
        if (now < lockedUntil) {
            val seconds = ((lockedUntil - now) + 999) / 1000
            return AuthResult.Invalid(listOf("Too many attempts. Try again in $seconds seconds."))
        }
        val stored = repository.credentialsFor(AuthValidator.normalizeEmail(email))
        // The account lives only on this phone (one per device), so saying which part is wrong reveals nothing
        // an attacker could use and is much clearer for the user. Recovery-code reset keeps one generic message.
        val ok = stored != null && PasswordHasher.matches(password, stored.salt.hexToBytes(), stored.iterations, stored.passwordHash)
        if (!ok) {
            failures++
            if (failures >= MAX_FAILURES) {
                failures = 0
                lockedUntil = now + LOCK_MILLIS
            }
            val message = when {
                stored != null -> "Password is incorrect"
                !repository.hasAccounts() -> "No account on this device yet. Please sign up."
                else -> "No account with this email on this device."
            }
            return AuthResult.Invalid(listOf(message))
        }
        failures = 0
        repository.setSession(stored.account.id)
        return AuthResult.Success(stored.account)
    }

    companion object {
        const val MAX_FAILURES = 5
        const val LOCK_MILLIS = 30_000L
    }
}

class LogoutUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.setSession(null)
}

class ObserveAccountUseCase(private val repository: AuthRepository) {
    operator fun invoke(): Flow<Account?> = repository.currentAccount
    suspend fun isSignedIn(): Boolean = repository.currentAccount.first() != null
    suspend fun hasAccounts(): Boolean = repository.hasAccounts()
}
