package com.aleft.app.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.aleft.app.core.data.db.BoardingPassEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BoardingPassDao {

    @Query("SELECT * FROM boarding_passes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BoardingPassEntity>>

    @Insert
    suspend fun insert(pass: BoardingPassEntity): Long

    @Query("SELECT COUNT(*) FROM boarding_passes")
    suspend fun count(): Int
}
