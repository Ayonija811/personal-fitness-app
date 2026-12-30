package com.ayonija.fitness.feature.auth.domain

import kotlinx.coroutines.flow.Flow

data class Account(val id: Long, val name: String, val email: String)

data class StoredCredentials(
    val account: Account,
    val passwordHash: String,
    val salt: String,
    val iterations: Int,
    val recoveryHash: String? = null,
    val recoverySalt: String? = null,
)

interface AuthRepository {
    /** The signed-in account, or null when signed out. */
    val currentAccount: Flow<Account?>
    suspend fun hasAccounts(): Boolean

    /** Returns null when the email is already registered. */
    suspend fun create(name: String, email: String, passwordHash: String, salt: String, iterations: Int): Account?
    suspend fun credentialsFor(email: String): StoredCredentials?
    suspend fun setSession(accountId: Long?)
    suspend fun updatePassword(accountId: Long, passwordHash: String, salt: String, iterations: Int)
    suspend fun saveRecovery(accountId: Long, recoveryHash: String, recoverySalt: String)
}

object AuthValidator {
    const val MIN_PASSWORD = 8
    const val MAX_PASSWORD = 64
    private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$")

    fun normalizeEmail(email: String) = email.trim().lowercase()

    fun validateSignUp(name: String, email: String, password: String, confirm: String): List<String> = buildList {
        if (name.trim().length !in 2..50) add("Enter your name (2 to 50 characters)")
        if (!EMAIL.matches(normalizeEmail(email))) add("Enter a valid email address")
        addAll(validatePassword(password, confirm))
    }

    fun validatePassword(password: String, confirm: String): List<String> = buildList {
        if (password.length < MIN_PASSWORD) add("Password must be at least $MIN_PASSWORD characters")
        else if (password.length > MAX_PASSWORD) add("Password can be at most $MAX_PASSWORD characters")
        else if (password.none { it.isLetter() } || password.none { it.isDigit() }) add("Password needs at least one letter and one number")
        if (password != confirm) add("Passwords do not match")
    }
}

/** Where the app should open, based on what is saved on the device. */
enum class StartDestination { MAIN, SETUP, LOGIN, ONBOARDING }

fun decideStart(hasProfile: Boolean, signedIn: Boolean, hasAccounts: Boolean): StartDestination = when {
    signedIn && hasProfile -> StartDestination.MAIN
    signedIn -> StartDestination.SETUP
    hasProfile && !hasAccounts -> StartDestination.MAIN // user from before accounts existed: keep their data reachable
    hasAccounts -> StartDestination.LOGIN
    else -> StartDestination.ONBOARDING
}
