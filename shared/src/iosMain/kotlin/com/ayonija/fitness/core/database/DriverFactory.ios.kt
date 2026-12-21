package com.ayonija.fitness.core.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.ayonija.fitness.db.FitMateDatabase

actual fun createSqlDriver(): SqlDriver = NativeSqliteDriver(FitMateDatabase.Schema, "fitmate.db")
