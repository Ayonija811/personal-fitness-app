package com.ayonija.fitness.feature.auth.domain

import kotlinx.coroutines.flow.first
import kotlin.time.Clock

/**
 * One-time code that resets a forgotten password without a server. It is shown once, stored only as a salted hash,
 * and replaced by a new code every time it is used. Anyone who has the phone AND the code can reset the password,
 * so the user must keep it somewhere safe.
 */
object RecoveryCode {
    /** No 0/O or 1/I, so it is easy to copy by hand. Exactly 32 symbols, so each random byte maps without bias. */
    private const val SYMBOLS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    const val LENGTH = 16
    /** Fixed on purpose: the stored recovery hash must stay verifiable even if the password setting changes later. */
    const val ITERATIONS = 20_000

    /** "ABCD-EFGH-JKMN-PQRS", 16 symbols = 80 bits. */
    fun generate(randomBytes: (Int) -> ByteArray): String {
        val bytes = randomBytes(LENGTH)
        return (0 until LENGTH).map { SYMBOLS[bytes[it].toInt() and 31] }.chunked(4).joinToString("-") { it.joinToString("") }
    }

    /** Accepts lower case, spaces and missing dashes. Returns null when it cannot be a code. */
    fun normalize(input: String): String? {
        val cleaned = input.uppercase().filter { it.isLetterOrDigit() }
        return if (cleaned.length == LENGTH) cleaned.chunked(4).joinToString("-") else null
    }

    fun hash(code: String, salt: ByteArray): String = PasswordHasher.hash(code, salt, ITERATIONS)

    fun matches(code: String, salt: ByteArray, expectedHex: String): Boolean = PasswordHasher.matches(code, salt, ITERATIONS, expectedHex)
}

/** Counts failed tries and blocks further ones for a short time. Not shared between use cases on purpose. */
class AttemptLimiter(
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    private val maxFailures: Int = 5,
    private val lockMillis: Long = 30_000L,
) {
    private var failures = 0
    private var lockedUntil = 0L

    /** Seconds left in the lock, or null when attempts are allowed. */
    fun lockedSeconds(): Long? {
        val now = nowMillis()
        return if (now < lockedUntil) ((lockedUntil - now) + 999) / 1000 else null
    }

    fun fail() {
        failures++
        if (failures >= maxFailures) {
            failures = 0
            lockedUntil = nowMillis() + lockMillis
        }
    }

    fun reset() { failures = 0 }
}

sealed interface RecoveryResult {
    /** [newCode] replaces the old one and must be shown to the user now. */
    data class Success(val newCode: String) : RecoveryResult
    data class Invalid(val errors: List<String>) : RecoveryResult
}

private fun tooMany(seconds: Long) = RecoveryResult.Invalid(listOf("Too many attempts. Try again in $seconds seconds."))

internal suspend fun AuthRepository.issueRecoveryCode(accountId: Long, randomBytes: (Int) -> ByteArray): String {
    val code = RecoveryCode.generate(randomBytes)
    val salt = randomBytes(16)
    saveRecovery(accountId, RecoveryCode.hash(code, salt), salt.toHex())
    return code
}

/** Forgot password: email + recovery code + new password. The code is used up and a fresh one is returned. */
class ResetPasswordUseCase(
    private val repository: AuthRepository,
    private val randomBytes: (Int) -> ByteArray = ::secureRandomBytes,
    private val limiter: AttemptLimiter = AttemptLimiter(),
) {
    suspend operator fun invoke(email: String, code: String, newPassword: String, confirm: String): RecoveryResult {
        limiter.lockedSeconds()?.let { return tooMany(it) }
        val errors = AuthValidator.validatePassword(newPassword, confirm)
        if (errors.isNotEmpty()) return RecoveryResult.Invalid(errors)
        val stored = repository.credentialsFor(AuthValidator.normalizeEmail(email))
        val normalized = RecoveryCode.normalize(code)
        // One message for every failure (unknown email, no code on the account, wrong code) so emails cannot be probed.
        val ok = stored != null && normalized != null && stored.recoveryHash != null && stored.recoverySalt != null &&
            RecoveryCode.matches(normalized, stored.recoverySalt.hexToBytes(), stored.recoveryHash)
        if (!ok || stored == null) {
            limiter.fail()
            return RecoveryResult.Invalid(listOf("Email or recovery code is incorrect"))
        }
        limiter.reset()
        val salt = randomBytes(16)
        repository.updatePassword(stored.account.id, PasswordHasher.hash(newPassword, salt), salt.toHex(), PasswordHasher.DEFAULT_ITERATIONS)
        return RecoveryResult.Success(repository.issueRecoveryCode(stored.account.id, randomBytes))
    }
}

/** For accounts without a code, or to replace a lost one: needs the current password. The old code stops working. */
class CreateRecoveryCodeUseCase(
    private val repository: AuthRepository,
    private val randomBytes: (Int) -> ByteArray = ::secureRandomBytes,
    private val limiter: AttemptLimiter = AttemptLimiter(),
) {
    suspend operator fun invoke(password: String): RecoveryResult {
        limiter.lockedSeconds()?.let { return tooMany(it) }
        val account = repository.currentAccount.first() ?: return RecoveryResult.Invalid(listOf("Please sign in first"))
        val stored = repository.credentialsFor(account.email)
        if (stored == null || !PasswordHasher.matches(password, stored.salt.hexToBytes(), stored.iterations, stored.passwordHash)) {
            limiter.fail()
            return RecoveryResult.Invalid(listOf("Password is incorrect"))
        }
        limiter.reset()
        return RecoveryResult.Success(repository.issueRecoveryCode(account.id, randomBytes))
    }
}
