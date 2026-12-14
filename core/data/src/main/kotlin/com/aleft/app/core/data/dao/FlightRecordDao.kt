package com.aleft.app.core.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aleft.app.core.data.db.FlightRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FlightRecordDao {

    @Query("SELECT * FROM flight_records ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FlightRecordEntity>>

    @Query("SELECT * FROM flight_records ORDER BY startTime DESC")
    suspend fun all(): List<FlightRecordEntity>

    @Query("SELECT * FROM flight_records WHERE id = :id LIMIT 1")
    suspend fun byId(id: Long): FlightRecordEntity?

    @Query("SELECT COALESCE(SUM(actualSeconds), 0) FROM flight_records WHERE status = '已完成' AND startTime >= :start AND startTime < :end")
    suspend fun sumFocusSeconds(start: Long, end: Long): Long

    @Query("SELECT COALESCE(SUM(actualSeconds), 0) FROM flight_records WHERE status = '已完成'")
    suspend fun totalFocusSeconds(): Long

    @Query("SELECT COALESCE(SUM(distanceKm), 0) FROM flight_records WHERE status = '已完成'")
    suspend fun totalDistanceKm(): Double

    @Query("SELECT COUNT(*) FROM flight_records WHERE status = '已完成'")
    suspend fun completedCount(): Int

    @Query("SELECT COUNT(*) FROM flight_records")
    suspend fun totalCount(): Int

    @Query("SELECT DISTINCT arrivalCode FROM flight_records WHERE status = '已完成'")
    suspend fun distinctArrivalCodes(): List<String>

    @Insert
    suspend fun insert(record: FlightRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<FlightRecordEntity>)

    @Delete
    suspend fun delete(record: FlightRecordEntity)

    @Query("DELETE FROM flight_records")
    suspend fun deleteAll()
}
