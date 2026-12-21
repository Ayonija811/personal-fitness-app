package com.ayonija.fitness.feature.workout

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.ayonija.fitness.db.FitMateDatabase
import com.ayonija.fitness.feature.workout.data.SqlDelightWeekRepository
import com.ayonija.fitness.feature.workout.data.decodeActivities
import com.ayonija.fitness.feature.workout.data.decodeDays
import com.ayonija.fitness.feature.workout.domain.ActivityType
import com.ayonija.fitness.feature.workout.domain.PlannedActivity
import com.ayonija.fitness.feature.workout.domain.WeekAdjustments
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class SqlDelightWeekRepositoryTest {
    private fun newRepo(): SqlDelightWeekRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        FitMateDatabase.Schema.create(driver)
        return SqlDelightWeekRepository(FitMateDatabase(driver))
    }

    @Test
    fun emptyWhenNothingSaved() = runTest {
        assertEquals(WeekAdjustments(), newRepo().observe("2026-12-21").first())
    }

    @Test
    fun roundTripsPerWeekAndClears() = runTest {
        val repo = newRepo()
        val adj = WeekAdjustments(
            unavailableDays = setOf(0, 6),
            activities = mapOf(2 to PlannedActivity(ActivityType.BADMINTON, 60), 4 to PlannedActivity(ActivityType.WALK, 30)),
            openDays = setOf(1, 3),
        )
        repo.save("2026-12-21", adj)
        assertEquals(adj, repo.observe("2026-12-21").first())
        assertEquals(WeekAdjustments(), repo.observe("2026-12-28").first())
        repo.clear("2026-12-21")
        assertEquals(WeekAdjustments(), repo.observe("2026-12-21").first())
    }

    @Test
    fun badStoredTextIsSkippedNotCrashed() {
        assertEquals(setOf(1, 3), decodeDays("1,x,9,3,-1"))
        assertEquals(mapOf(2 to PlannedActivity(ActivityType.WALK, 30)), decodeActivities("2:WALK:30;7:WALK:30;3:NOPE:20;4:WALK:0;junk"))
    }
}
