package com.aleft.app.core.data.repository

import com.aleft.app.core.data.dao.AirportDao
import com.aleft.app.core.data.dao.FlightRecordDao
import com.aleft.app.core.data.db.AirportEntity
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 图鉴/收藏实现：已访问机场由「已完成飞行记录的到达机场」推导（真实数据）。
 */
@Singleton
class CollectionRepositoryImpl @Inject constructor(
    private val flightRecordDao: FlightRecordDao,
    private val airportDao: AirportDao,
) : CollectionRepository {

    override suspend fun visitedAirports(): List<AirportEntity> {
        val codes = flightRecordDao.distinctArrivalCodes()
        return codes.mapNotNull { code ->
            airportDao.byIata(code) ?: airportDao.byIcao(code)
        }.distinctBy { it.iataCode ?: it.ident }
    }

    override suspend fun unvisitedAirports(): List<AirportEntity> {
        val visitedCodes = visitedAirports().mapNotNull { it.iataCode }.toSet()
        return airportDao.all().filter { it.iataCode !in visitedCodes }
    }

    override suspend fun favoriteAirports(): List<AirportEntity> {
        return airportDao.all().filter { it.isFavorite }
    }

    override suspend fun countryStats(): Map<String, Int> {
        return visitedAirports()
            .groupingBy { it.isoCountry }
            .eachCount()
    }
}
