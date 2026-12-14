package com.aleft.app.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.aleft.app.core.data.db.InterruptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InterruptionDao {

    @Query("SELECT * FROM interruptions ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<InterruptionEntity>>

    @Query("SELECT COUNT(*) FROM interruptions")
    suspend fun count(): Int

    @Query("SELECT COALESCE(SUM(durationSeconds), 0) FROM interruptions")
    suspend fun totalInterruptionSeconds(): Long

    @Insert
    suspend fun insert(interruption: InterruptionEntity): Long

    @Query("DELETE FROM interruptions")
    suspend fun deleteAll()
}
