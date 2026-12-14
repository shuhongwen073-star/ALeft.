package com.aleft.app.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aleft.app.core.data.db.DataMetaEntity

@Dao
interface DataMetaDao {

    @Query("SELECT * FROM data_meta WHERE meta_key = :key LIMIT 1")
    suspend fun get(key: String): DataMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(meta: DataMetaEntity)

    @Query("SELECT * FROM data_meta")
    suspend fun all(): List<DataMetaEntity>
}
