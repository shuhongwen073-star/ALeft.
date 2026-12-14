package com.aleft.app.core.data.repository

import com.aleft.app.core.data.achievement.AchievementEngine
import com.aleft.app.core.data.achievement.AchievementState
import com.aleft.app.core.data.dao.AirportDao
import com.aleft.app.core.data.dao.FlightRecordDao
import javax.inject.Inject
import javax.inject.Singleton

/** 成就实现：根据真实飞行记录 + 机场大陆数据解锁。 */
@Singleton
class AchievementRepositoryImpl @Inject constructor(
    private val flightRecordDao: FlightRecordDao,
    private val airportDao: AirportDao,
) : AchievementRepository {

    override suspend fun achievements(): List<AchievementState> {
        val records = flightRecordDao.all()
        val continents = airportDao.all()
            .mapNotNull { a -> a.iataCode?.let { it to a.continent } }
            .toMap()
        return AchievementEngine.evaluate(records) { code -> continents[code] }
    }
}
