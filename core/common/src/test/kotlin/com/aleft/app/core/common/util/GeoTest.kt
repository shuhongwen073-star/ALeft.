package com.aleft.app.core.common.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeoTest {

    @Test
    fun `haversine known distance JFK to LHR`() {
        val d = haversineKm(40.6413, -73.7781, 51.4700, -0.4543)
        assertTrue("实际距离 $d km", d in 5500.0..5650.0)
    }

    @Test
    fun `haversine zero for same point`() {
        assertEquals(0.0, haversineKm(1.0, 2.0, 1.0, 2.0), 0.001)
    }

    @Test
    fun `haversine half circumference`() {
        val d = haversineKm(0.0, 0.0, 0.0, 180.0)
        assertEquals(20015.0, d, 100.0)
    }

    @Test
    fun `great circle polyline endpoints match`() {
        val pts = greatCirclePolyline(31.14, 121.81, 40.64, -73.78, 50)
        assertEquals(51, pts.size)
        assertEquals(31.14, pts.first().first, 0.001)
        assertEquals(121.81, pts.first().second, 0.001)
        assertEquals(40.64, pts.last().first, 0.001)
        assertEquals(-73.78, pts.last().second, 0.001)
    }

    @Test
    fun `great circle midpoint on equator`() {
        val mid = greatCirclePoint(0.0, 0.0, 0.0, 180.0, 0.5)
        assertEquals(0.0, mid.first, 0.001)
        assertEquals(90.0, mid.second, 0.001)
    }

    @Test
    fun `great circle same point returns start`() {
        val p = greatCirclePoint(10.0, 20.0, 10.0, 20.0, 0.5)
        assertEquals(10.0, p.first, 0.001)
        assertEquals(20.0, p.second, 0.001)
    }

    @Test
    fun `bearing east is 90`() {
        assertEquals(90.0, bearingDeg(0.0, 0.0, 0.0, 1.0), 0.5)
    }

    @Test
    fun `bearing north is 0`() {
        assertEquals(0.0, bearingDeg(0.0, 0.0, 1.0, 0.0), 0.5)
    }
}
