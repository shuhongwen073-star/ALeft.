package com.aleft.app.core.data.repository

import com.aleft.app.core.data.db.FlightRecordEntity
import kotlinx.coroutines.flow.Flow

interface FlightRepository {
    fun observeRecords(): Flow<List<FlightRecordEntity>>
    suspend fun saveRecord(record: FlightRecordEntity): Long
}
