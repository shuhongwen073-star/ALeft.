package com.aleft.app.core.common.boarding

import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.common.model.BoardingPassTheme
import java.time.LocalDateTime
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardingPassFactoryTest {

    private val dep = Airport("PVG", "上海浦东国际机场", "上海", "中国", 31.14, 121.81)
    private val arr = Airport("JFK", "肯尼迪国际机场", "纽约", "美国", 40.64, -73.78)

    @Test
    fun `flight number has AL prefix with date and sequence`() {
        val now = LocalDateTime.of(2026, 12, 14, 14, 30)
        val pass = BoardingPassFactory.create(dep, arr, 60, now = now, sequence = 8)
        assertEquals("AL1214-08", pass.flightNumber)
    }

    @Test
    fun `record number is 8 chars starting with AL`() {
        val pass = BoardingPassFactory.create(dep, arr, 60, sequence = 1, random = Random(1))
        assertEquals(8, pass.recordNumber.length)
        assertTrue(pass.recordNumber.startsWith("AL"))
    }

    @Test
    fun `boarding time and estimated arrival computed from focus duration`() {
        val now = LocalDateTime.of(2026, 12, 14, 14, 30)
        val pass = BoardingPassFactory.create(dep, arr, 90, now = now, sequence = 1)
        assertEquals("2026-12-14", pass.date)
        assertEquals("14:30", pass.boardingTime)
        assertEquals("16:00", pass.estimatedArrival)
    }

    @Test
    fun `distance is real great-circle distance`() {
        val pass = BoardingPassFactory.create(dep, arr, 60, sequence = 1)
        assertTrue("实际 ${pass.distanceKm} km", pass.distanceKm in 11500.0..12200.0)
    }

    @Test
    fun `focus minutes passthrough and default theme`() {
        val pass = BoardingPassFactory.create(dep, arr, 45, sequence = 1)
        assertEquals(45, pass.focusMinutes)
        assertEquals(BoardingPassTheme.STANDARD, pass.theme)
    }

    @Test
    fun `gate and seat are generated`() {
        val pass = BoardingPassFactory.create(dep, arr, 60, sequence = 1, random = Random(2))
        assertTrue(pass.gate.isNotEmpty())
        assertTrue(pass.seat.isNotEmpty())
    }
}
