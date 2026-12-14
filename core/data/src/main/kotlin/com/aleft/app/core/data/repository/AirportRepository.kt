package com.aleft.app.core.data.repository

import com.aleft.app.core.data.db.AirportEntity
import com.aleft.app.core.data.db.DataMetaEntity
import kotlinx.coroutines.flow.Flow

/**
 * 机场仓库接口（正式数据接口，PRD §3.3/3.4/3.12/3.13/3.14）。
 */
interface AirportRepository {

    suspend fun search(query: String, limit: Int = 50): List<AirportEntity>

    suspend fun byIata(iata: String): AirportEntity?

    suspend fun byIcao(icao: String): AirportEntity?

    suspend fun byCountry(country: String): List<AirportEntity>

    suspend fun countries(): List<String>

    fun observeFavorites(): Flow<List<AirportEntity>>

    fun observeVisited(): Flow<List<AirportEntity>>

    suspend fun setFavorite(id: Long, favorite: Boolean)

    suspend fun markVisited(id: Long, visitedAt: Long?)

    suspend fun count(): Int

    suspend fun meta(): DataMetaEntity?
}
