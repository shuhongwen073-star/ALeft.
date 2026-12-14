package com.aleft.app.core.data.repository

import com.aleft.app.core.data.db.FlightRecordEntity

/**
 * 统计仓库接口（PRD §3.15）。所有统计来源于真实数据库。
 */
interface StatisticsRepository {
    suspend fun flightHistory(): List<FlightRecordEntity>
    suspend fun flightById(id: Long): FlightRecordEntity?
    suspend fun todayFocusSeconds(): Long
    suspend fun weekFocusSeconds(): Long
    suspend fun monthFocusSeconds(): Long
    suspend fun totalFocusSeconds(): Long
    suspend fun totalDistanceKm(): Double
    suspend fun completionRate(): Double
    suspend fun completedCount(): Int
    suspend fun totalCount(): Int
}
