package com.aleft.app.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aleft.app.core.data.db.AirportEntity
import kotlinx.coroutines.flow.Flow

/**
 * 机场 DAO（PRD §3.3/3.4/3.12/3.13/3.14）。
 */
@Dao
interface AirportDao {

    @Query("SELECT * FROM airports WHERE id = :id LIMIT 1")
    suspend fun byId(id: Long): AirportEntity?

    @Query("SELECT * FROM airports WHERE iata_code = :iata LIMIT 1")
    suspend fun byIata(iata: String): AirportEntity?

    @Query("SELECT * FROM airports WHERE icao_code = :icao LIMIT 1")
    suspend fun byIcao(icao: String): AirportEntity?

    /**
     * 关键词搜索：IATA/ICAO 代码优先，其次名称/城市模糊匹配。
     * SQLite LIKE 对 ASCII 不区分大小写。
     */
    @Query(
        """
        SELECT * FROM airports
        WHERE name LIKE '%' || :query || '%'
           OR iata_code LIKE '%' || :query || '%'
           OR icao_code LIKE '%' || :query || '%'
           OR municipality LIKE '%' || :query || '%'
        ORDER BY
           CASE WHEN UPPER(iata_code) = UPPER(:query) THEN 0
                WHEN UPPER(icao_code) = UPPER(:query) THEN 1
                ELSE 2 END,
           name
        LIMIT :limit
        """,
    )
    suspend fun search(query: String, limit: Int = 50): List<AirportEntity>

    @Query("SELECT * FROM airports WHERE iso_country = :country ORDER BY name")
    suspend fun byCountry(country: String): List<AirportEntity>

    @Query("SELECT DISTINCT iso_country FROM airports ORDER BY iso_country")
    suspend fun countries(): List<String>

    @Query("SELECT * FROM airports WHERE is_favorite = 1 ORDER BY name")
    fun observeFavorites(): Flow<List<AirportEntity>>

    @Query("SELECT * FROM airports WHERE visited_at IS NOT NULL ORDER BY visited_at DESC")
    fun observeVisited(): Flow<List<AirportEntity>>

    @Query("UPDATE airports SET is_favorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("UPDATE airports SET visited_at = :visitedAt WHERE id = :id")
    suspend fun setVisitedAt(id: Long, visitedAt: Long?)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(airports: List<AirportEntity>)

    @Query("DELETE FROM airports")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM airports")
    suspend fun count(): Int
}
