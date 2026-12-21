package com.ayonija.fitness.core.database

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.ayonija.fitness.db.FitMateDatabase

private var appContext: Context? = null

/** Call once from the Android app (MainActivity) before the UI starts. */
fun initAndroidDatabase(context: Context) {
    appContext = context.applicationContext
}

actual fun createSqlDriver(): SqlDriver = AndroidSqliteDriver(
    FitMateDatabase.Schema,
    checkNotNull(appContext) { "Call initAndroidDatabase(context) before using the database" },
    "fitmate.db",
)
