package com.aleft.app.core.data.repository

import com.aleft.app.core.data.dao.AirportDao
import com.aleft.app.core.data.dao.DataMetaDao
import com.aleft.app.core.data.db.AirportEntity
import com.aleft.app.core.data.db.DataMetaEntity
import com.aleft.app.core.data.ingest.AirportImporter
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AirportRepositoryImpl @Inject constructor(
    private val airportDao: AirportDao,
    private val dataMetaDao: DataMetaDao,
) : AirportRepository {

    override suspend fun search(query: String, limit: Int): List<AirportEntity> =
        airportDao.search(query, limit)

    override suspend fun byIata(iata: String): AirportEntity? = airportDao.byIata(iata)

    override suspend fun byIcao(icao: String): AirportEntity? = airportDao.byIcao(icao)

    override suspend fun byCountry(country: String): List<AirportEntity> =
        airportDao.byCountry(country)

    override suspend fun countries(): List<String> = airportDao.countries()

    override fun observeFavorites(): Flow<List<AirportEntity>> = airportDao.observeFavorites()

    override fun observeVisited(): Flow<List<AirportEntity>> = airportDao.observeVisited()

    override suspend fun setFavorite(id: Long, favorite: Boolean) =
        airportDao.setFavorite(id, favorite)

    override suspend fun markVisited(id: Long, visitedAt: Long?) =
        airportDao.setVisitedAt(id, visitedAt)

    override suspend fun count(): Int = airportDao.count()

    override suspend fun meta(): DataMetaEntity? = dataMetaDao.get(AirportImporter.META_KEY)
}
