package com.aleft.app.core.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.aleft.app.core.data.db.FlightRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FlightRecordDao {

    @Query("SELECT * FROM flight_records ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FlightRecordEntity>>

    @Insert
    suspend fun insert(record: FlightRecordEntity): Long

    @Delete
    suspend fun delete(record: FlightRecordEntity)
}
