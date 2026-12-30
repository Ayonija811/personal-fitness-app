package com.ayonija.fitness.feature.settings.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.settings.domain.AppSettings
import com.ayonija.fitness.feature.settings.domain.SettingsCodec
import com.ayonija.fitness.feature.settings.domain.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SqlDelightSettingsRepository(database: FitMateDatabase) : SettingsRepository {
    private val queries = database.appSettingQueries

    override val settings: Flow<AppSettings> = queries.selectAll().asFlow().mapToList(Dispatchers.Default).map { rows ->
        SettingsCodec.decode(rows.associate { it.settingKey to it.settingValue })
    }

    override suspend fun update(transform: (AppSettings) -> AppSettings) {
        val next = transform(settings.first())
        withContext(Dispatchers.Default) {
            SettingsCodec.encode(next).forEach { (k, v) -> queries.upsert(k, v) }
        }
    }
}
