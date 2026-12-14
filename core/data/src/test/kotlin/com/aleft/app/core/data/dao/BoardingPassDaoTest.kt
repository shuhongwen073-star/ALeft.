package com.aleft.app.core.data.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aleft.app.core.data.db.ALeftDatabase
import com.aleft.app.core.data.db.BoardingPassEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class BoardingPassDaoTest {

    private lateinit var db: ALeftDatabase
    private lateinit var dao: BoardingPassDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, ALeftDatabase::class.java).build()
        dao = db.boardingPassDao()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun insert_and_observe() = runBlocking {
        dao.insert(
            BoardingPassEntity(
                flightNumber = "AL1214-08",
                recordNumber = "ALABC123",
                departureCode = "PVG",
                departureCity = "上海",
                arrivalCode = "JFK",
                arrivalCity = "纽约",
                date = "2026-12-14",
                boardingTime = "14:30",
                estimatedArrival = "15:30",
                distanceKm = 11800.0,
                focusMinutes = 60,
                theme = "STANDARD",
                gate = "A8",
                seat = "21A",
                createdAt = 1L,
            ),
        )

        val list = dao.observeAll().first()
        assertEquals(1, list.size)
        assertEquals("AL1214-08", list.first().flightNumber)
        assertEquals(1, dao.count())
    }
}
