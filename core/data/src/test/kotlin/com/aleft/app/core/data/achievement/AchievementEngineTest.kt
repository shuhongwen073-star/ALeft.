package com.aleft.app.core.data.achievement

import com.aleft.app.core.data.db.FlightRecordEntity
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AchievementEngineTest {

    private val zone = ZoneId.of("UTC")

    private fun record(
        flightNo: String,
        dep: String,
        arr: String,
        actualSeconds: Long,
        startTime: Long,
        distanceKm: Double = 1000.0,
        status: String = "已完成",
    ) = FlightRecordEntity(
        flightNo = flightNo,
        departureCode = dep,
        arrivalCode = arr,
        focusMinutes = 60,
        actualSeconds = actualSeconds,
        distanceKm = distanceKm,
        status = status,
        startTime = startTime,
        endTime = startTime + actualSeconds * 1000,
        createdAt = startTime,
    )

    private fun day(n: Int): Long =
        LocalDate.of(2026, 1, 1).plusDays(n.toLong()).atStartOfDay(zone).plusHours(12).toInstant().toEpochMilli()

    private fun night(): Long =
        LocalDate.of(2026, 1, 1).atTime(23, 0).atZone(zone).toInstant().toEpochMilli()

    private fun byId(list: List<AchievementState>, id: String) = list.first { it.id == id }

    @Test
    fun `first flight unlocks with one completed`() {
        val records = listOf(record("AL1", "ZSPD", "KJFK", 3600, day(0)))
        val a = AchievementEngine.evaluate(records) { null }
        assertTrue(byId(a, "first_flight").unlocked)
        assertEquals(1, byId(a, "first_flight").progress)
    }

    @Test
    fun `flights_10 needs ten completed, abandoned not counted`() {
        val records = (1..9).map { record("AL$it", "ZSPD", "KJFK", 3600, day(it)) } +
            record("ALX", "ZSPD", "KJFK", 1200, day(10), status = "已放弃")
        val a = AchievementEngine.evaluate(records) { null }
        assertEquals(9, byId(a, "flights_10").progress)
        assertFalse(byId(a, "flights_10").unlocked)
    }

    @Test
    fun `visited airports and cross continent`() {
        val records = listOf(
            record("AL1", "ZSPD", "KJFK", 3600, day(0)),
            record("AL2", "KJFK", "EGLL", 3600, day(1)),
            record("AL3", "EGLL", "ZBAA", 3600, day(2)),
        )
        val continents = mapOf("ZSPD" to "AS", "KJFK" to "NA", "EGLL" to "EU", "ZBAA" to "AS")
        val a = AchievementEngine.evaluate(records) { continents[it] }
        assertTrue(byId(a, "continent").unlocked)
        assertEquals(3, byId(a, "airports_10").progress)
    }

    @Test
    fun `night flight unlocks`() {
        val records = listOf(record("AL1", "ZSPD", "KJFK", 3600, night()))
        val a = AchievementEngine.evaluate(records) { null }
        assertTrue(byId(a, "night_flight").unlocked)
    }

    @Test
    fun `longest flight requires 90 minutes`() {
        val short = listOf(record("AL1", "ZSPD", "KJFK", 89 * 60L, day(0)))
        assertFalse(byId(AchievementEngine.evaluate(short) { null }, "longest").unlocked)
        val long = listOf(record("AL2", "ZSPD", "KJFK", 90 * 60L, day(0)))
        assertTrue(byId(AchievementEngine.evaluate(long) { null }, "longest").unlocked)
    }

    @Test
    fun `streak counts consecutive days`() {
        assertEquals(3, AchievementEngine.computeStreak(listOf(
            LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 3),
        )))
        assertEquals(2, AchievementEngine.computeStreak(listOf(
            LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 3), LocalDate.of(2026, 1, 4),
        )))
        assertEquals(0, AchievementEngine.computeStreak(emptyList()))
    }
}
