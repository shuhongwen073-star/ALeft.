package com.aleft.app.core.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aleft.app.core.data.db.ALeftDatabase
import com.aleft.app.core.data.db.FlightRecordEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class StatisticsRepositoryTest {

    private lateinit var db: ALeftDatabase
    private lateinit var repo: StatisticsRepository

    @Before
    fun setup() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, ALeftDatabase::class.java).build()
        repo = StatisticsRepositoryImpl(db.flightRecordDao())
    }

    @After
    fun teardown() = db.close()

    private fun record(no: String, sec: Long, status: String, start: Long, km: Double = 100.0) =
        FlightRecordEntity(
            flightNo = no, departureCode = "PVG", arrivalCode = "JFK",
            focusMinutes = 60, actualSeconds = sec, distanceKm = km, status = status,
            startTime = start, endTime = start + sec * 1000, createdAt = start,
        )

    @Test
    fun `totals count completed only`() = runBlocking {
        val now = System.currentTimeMillis()
        db.flightRecordDao().insert(record("A1", 3600, "已完成", now, 1000.0))
        db.flightRecordDao().insert(record("A2", 7200, "已完成", now, 2000.0))
        db.flightRecordDao().insert(record("A3", 5000, "已放弃", now, 500.0))

        assertEquals(3600L + 7200L, repo.totalFocusSeconds())
        assertEquals(3000.0, repo.totalDistanceKm(), 0.01)
        assertEquals(2, repo.completedCount())
        assertEquals(3, repo.totalCount())
    }

    @Test
    fun `completion rate is completed over total`() = runBlocking {
        val now = System.currentTimeMillis()
        db.flightRecordDao().insert(record("A1", 100, "已完成", now))
        db.flightRecordDao().insert(record("A2", 100, "已完成", now))
        db.flightRecordDao().insert(record("A3", 100, "已放弃", now))
        assertEquals(2.0 / 3.0, repo.completionRate(), 0.001)
    }

    @Test
    fun `history and detail`() = runBlocking {
        val now = System.currentTimeMillis()
        val id = db.flightRecordDao().insert(record("A1", 100, "已完成", now))
        assertEquals(1, repo.flightHistory().size)
        assertEquals("A1", repo.flightById(id)?.flightNo)
    }

    @Test
    fun `today focus counts only today`() = runBlocking {
        val now = System.currentTimeMillis()
        db.flightRecordDao().insert(record("A1", 3600, "已完成", now))
        db.flightRecordDao().insert(record("A2", 7200, "已完成", now - 2L * 24 * 3600 * 1000))
        assertEquals(3600L, repo.todayFocusSeconds())
        assertEquals(3600L + 7200L, repo.totalFocusSeconds())
    }
}
