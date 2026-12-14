package com.aleft.app.core.data.repository

import com.aleft.app.core.data.dao.FlightRecordDao
import com.aleft.app.core.data.db.FlightRecordEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FlightRepositoryImpl @Inject constructor(
    private val flightRecordDao: FlightRecordDao,
) : FlightRepository {

    override fun observeRecords(): Flow<List<FlightRecordEntity>> =
        flightRecordDao.observeAll()

    override suspend fun saveRecord(record: FlightRecordEntity): Long =
        flightRecordDao.insert(record)
}
