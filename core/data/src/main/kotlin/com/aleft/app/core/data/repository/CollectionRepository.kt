package com.aleft.app.core.data.repository

import com.aleft.app.core.data.db.AirportEntity

/**
 * 机场图鉴/收藏仓库接口（PRD §3.13/3.14）。
 */
interface CollectionRepository {
    suspend fun visitedAirports(): List<AirportEntity>
    suspend fun unvisitedAirports(): List<AirportEntity>
    suspend fun favoriteAirports(): List<AirportEntity>
    suspend fun countryStats(): Map<String, Int>
}
