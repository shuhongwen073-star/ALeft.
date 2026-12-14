package com.aleft.app.core.common.flight

import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.common.util.haversineKm

/**
 * 飞行会话（持久化快照）。
 *
 * 时间系统使用持久化时间戳 + 单调时钟（见 FlightEngine）：
 * - [totalFlyingMillis]：已累计的飞行毫秒（不含当前未冻结段）。
 * - [flyingStartRealtime]：当前飞行段开始时的单调时钟值（FLYING 时非空）。
 * 已飞时间 = totalFlyingMillis + (now - flyingStartRealtime)。
 */
data class FlightSession(
    val phase: FlightPhase,
    val departure: Airport,
    val arrival: Airport,
    val focusMinutes: Int,
    val flightNumber: String,
    val recordNumber: String,
    val totalFlyingMillis: Long = 0L,
    val flyingStartRealtime: Long? = null,
    val startedAtWall: Long = 0L,
    val recordSavedAt: Long? = null,
) {
    val durationMillis: Long get() = focusMinutes * 60_000L

    val totalDistanceKm: Double get() = haversineKm(departure.lat, departure.lng, arrival.lat, arrival.lng)

    /** 已飞毫秒（now 为单调时钟）。 */
    fun elapsedMillis(now: Long): Long =
        totalFlyingMillis + (flyingStartRealtime?.let { (now - it).coerceAtLeast(0L) } ?: 0L)

    /** 剩余毫秒。 */
    fun remainingMillis(now: Long): Long =
        (durationMillis - elapsedMillis(now)).coerceAtLeast(0L)

    /** 实时飞行进度 0..1。 */
    fun progress(now: Long): Double =
        if (durationMillis <= 0) 0.0 else (elapsedMillis(now).toDouble() / durationMillis).coerceIn(0.0, 1.0)

    /** 已飞距离（公里）。 */
    fun flownDistanceKm(now: Long): Double = totalDistanceKm * progress(now)

    /** 剩余距离（公里）。 */
    fun remainingDistanceKm(now: Long): Double = totalDistanceKm - flownDistanceKm(now)
}
