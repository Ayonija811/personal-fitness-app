package com.ayonija.fitness.core.database

import app.cash.sqldelight.db.SqlDriver

/** Creates the platform's SQLite driver (Android or iOS). The schema is created/migrated by SQLDelight. */
expect fun createSqlDriver(): SqlDriver
