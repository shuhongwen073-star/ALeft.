package com.aleft.app.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aleft.app.core.data.db.FlightSessionEntity

@Dao
interface FlightSessionDao {

    @Query("SELECT * FROM flight_session WHERE id = 1 LIMIT 1")
    suspend fun load(): FlightSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(entity: FlightSessionEntity)

    @Query("DELETE FROM flight_session")
    suspend fun clear()
}
