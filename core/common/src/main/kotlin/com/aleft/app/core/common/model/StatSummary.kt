package com.aleft.app.core.common.model

/**
 * 统计摘要（PRD §3.15）。
 */
data class StatSummary(
    val totalFocusMinutes: Int,
    val totalFlights: Int,
    val totalDistanceKm: Double,
    val collectedAirports: Int,
    val streakDays: Int,
)
