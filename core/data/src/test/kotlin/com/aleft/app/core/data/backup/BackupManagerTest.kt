package com.aleft.app.core.data.backup

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aleft.app.core.data.db.ALeftDatabase
import com.aleft.app.core.data.db.BoardingPassEntity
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
class BackupManagerTest {

    private lateinit var db: ALeftDatabase
    private lateinit var backup: BackupManager

    @Before
    fun setup() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, ALeftDatabase::class.java).build()
        backup = BackupManager(db.flightRecordDao(), db.boardingPassDao(), db.airportDao())
    }

    @After
    fun teardown() = db.close()

    @Test
    fun `export and restore round trip`() = runBlocking {
        val now = System.currentTimeMillis()
        db.flightRecordDao().insert(
            FlightRecordEntity(
                flightNo = "AL1214-08", departureCode = "PVG", arrivalCode = "JFK",
                focusMinutes = 60, actualSeconds = 3600, distanceKm = 11800.0, status = "已完成",
                startTime = now, endTime = now + 3600_000, createdAt = now,
            ),
        )
        db.boardingPassDao().insert(
            BoardingPassEntity(
                flightNumber = "AL1214-08", recordNumber = "R1",
                departureCode = "PVG", departureCity = "上海",
                arrivalCode = "JFK", arrivalCity = "纽约",
                date = "2026-12-14", boardingTime = "14:30", estimatedArrival = "15:30",
                distanceKm = 11800.0, focusMinutes = 60, theme = "STANDARD",
                gate = "A8", seat = "21A", createdAt = now,
            ),
        )

        val json = backup.export()
        assertTrue(json.contains("AL1214-08"))

        // 清空
        db.flightRecordDao().deleteAll()
        db.boardingPassDao().deleteAll()
        assertEquals(0, db.flightRecordDao().totalCount())

        // 恢复
        val count = backup.restore(json)
        assertEquals(1, count)
        assertEquals(1, db.flightRecordDao().totalCount())
        assertEquals("AL1214-08", db.flightRecordDao().all().first().flightNo)
        assertEquals(1, db.boardingPassDao().count())
    }
}
