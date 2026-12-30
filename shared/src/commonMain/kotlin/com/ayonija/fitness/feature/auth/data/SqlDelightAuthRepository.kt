package com.ayonija.fitness.feature.auth.data

import app.cash.sqldelight.Query
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.ayonija.fitness.db.AccountRow
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.auth.domain.Account
import com.ayonija.fitness.feature.auth.domain.AuthRepository
import com.ayonija.fitness.feature.auth.domain.StoredCredentials
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SqlDelightAuthRepository(database: FitMateDatabase) : AuthRepository {
    private val queries = database.accountQueries

    @OptIn(ExperimentalCoroutinesApi::class)
    override val currentAccount: Flow<Account?> =
        queries.selectSession().asFlow().mapToOneOrNull(Dispatchers.Default).flatMapLatest { accountId ->
            if (accountId == null) flowOf(null)
            else queries.selectById(accountId).asFlow().mapToAccount()
        }

    private fun Flow<Query<AccountRow>>.mapToAccount(): Flow<Account?> =
        mapToOneOrNull(Dispatchers.Default).map { row -> row?.let { Account(it.id, it.name, it.email) } }

    override suspend fun hasAccounts(): Boolean = withContext(Dispatchers.Default) { queries.countAccounts().executeAsOne() > 0 }

    override suspend fun create(name: String, email: String, passwordHash: String, salt: String, iterations: Int): Account? =
        withContext(Dispatchers.Default) {
            if (queries.selectByEmail(email).executeAsOneOrNull() != null) return@withContext null
            queries.insertAccount(email, name, passwordHash, salt, iterations.toLong())
            Account(queries.lastInsertId().executeAsOne(), name, email)
        }

    override suspend fun credentialsFor(email: String): StoredCredentials? = withContext(Dispatchers.Default) {
        queries.selectByEmail(email).executeAsOneOrNull()?.let {
            StoredCredentials(Account(it.id, it.name, it.email), it.passwordHash, it.salt, it.iterations.toInt(), it.recoveryHash, it.recoverySalt)
        }
    }

    override suspend fun updatePassword(accountId: Long, passwordHash: String, salt: String, iterations: Int) {
        withContext(Dispatchers.Default) { queries.updatePassword(passwordHash, salt, iterations.toLong(), accountId) }
    }

    override suspend fun saveRecovery(accountId: Long, recoveryHash: String, recoverySalt: String) {
        withContext(Dispatchers.Default) { queries.setRecovery(recoveryHash, recoverySalt, accountId) }
    }

    override suspend fun setSession(accountId: Long?) {
        withContext(Dispatchers.Default) {
            if (accountId == null) queries.clearSession() else queries.setSession(accountId)
        }
    }
}
