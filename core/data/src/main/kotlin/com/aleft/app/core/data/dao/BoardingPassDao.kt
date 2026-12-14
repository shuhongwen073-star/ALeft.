package com.aleft.app.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aleft.app.core.data.db.BoardingPassEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BoardingPassDao {

    @Query("SELECT * FROM boarding_passes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BoardingPassEntity>>

    @Query("SELECT * FROM boarding_passes ORDER BY createdAt DESC")
    suspend fun all(): List<BoardingPassEntity>

    @Insert
    suspend fun insert(pass: BoardingPassEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(passes: List<BoardingPassEntity>)

    @Query("DELETE FROM boarding_passes")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM boarding_passes")
    suspend fun count(): Int
}
