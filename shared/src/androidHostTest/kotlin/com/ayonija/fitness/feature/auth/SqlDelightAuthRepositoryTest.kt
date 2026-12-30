package com.ayonija.fitness.feature.auth

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.auth.data.SqlDelightAuthRepository
import com.ayonija.fitness.feature.auth.domain.AuthResult
import com.ayonija.fitness.feature.auth.domain.LoginUseCase
import com.ayonija.fitness.feature.auth.domain.LogoutUseCase
import com.ayonija.fitness.feature.auth.domain.SignUpUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class SqlDelightAuthRepositoryTest {
    private fun repo(): SqlDelightAuthRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        FitMateDatabase.Schema.create(driver)
        return SqlDelightAuthRepository(FitMateDatabase(driver))
    }

    @Test
    fun fullFlowAgainstTheRealDatabase() = runTest {
        val r = repo()
        assertFalse(r.hasAccounts())
        assertNull(r.currentAccount.first())

        assertIs<AuthResult.Success>(SignUpUseCase(r)("Asha", "Asha@Example.com", "abcd1234", "abcd1234"))
        assertTrue(r.hasAccounts())
        assertEquals("asha@example.com", r.currentAccount.first()?.email)

        LogoutUseCase(r)()
        assertNull(r.currentAccount.first())

        val login = LoginUseCase(r)
        assertIs<AuthResult.Invalid>(login("asha@example.com", "wrongpass1"))
        assertIs<AuthResult.Success>(login("asha@example.com", "abcd1234"))
        assertEquals("Asha", r.currentAccount.first()?.name)
    }

    @Test
    fun duplicateEmailIsRejectedByTheRepository() = runTest {
        val r = repo()
        assertEquals(1L, r.create("A", "a@b.co", "h", "s", 1)?.id)
        assertNull(r.create("B", "a@b.co", "h", "s", 1))
    }
}
