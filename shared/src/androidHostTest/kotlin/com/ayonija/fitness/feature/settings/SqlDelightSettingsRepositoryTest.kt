package com.ayonija.fitness.feature.settings

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.settings.data.SqlDelightSettingsRepository
import com.ayonija.fitness.feature.settings.domain.AppSettings
import com.ayonija.fitness.feature.settings.domain.ThemeMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class SqlDelightSettingsRepositoryTest {
    @Test
    fun defaultsThenSavedChangesSurvive() = runTest {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        FitMateDatabase.Schema.create(driver)
        val repo = SqlDelightSettingsRepository(FitMateDatabase(driver))
        assertEquals(AppSettings(), repo.settings.first())
        repo.update { it.copy(themeMode = ThemeMode.DARK, waterReminders = true) }
        repo.update { it.copy(waterIntervalHours = 4) }
        val s = repo.settings.first()
        assertEquals(ThemeMode.DARK, s.themeMode)
        assertEquals(true, s.waterReminders)
        assertEquals(4, s.waterIntervalHours)
        assertEquals(false, s.workoutReminder)
    }
}
