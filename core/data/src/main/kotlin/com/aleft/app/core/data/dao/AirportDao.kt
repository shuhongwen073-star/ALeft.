package com.aleft.app.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aleft.app.core.data.db.AirportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AirportDao {

    @Query("SELECT * FROM airports WHERE id = :id LIMIT 1")
    suspend fun byId(id: Long): AirportEntity?

    @Query("SELECT * FROM airports WHERE iataCode = :iata LIMIT 1")
    suspend fun byIata(iata: String): AirportEntity?

    @Query("SELECT * FROM airports WHERE icaoCode = :icao LIMIT 1")
    suspend fun byIcao(icao: String): AirportEntity?

    @Query("SELECT * FROM airports ORDER BY name")
    suspend fun all(): List<AirportEntity>

    @Query(
        """
        SELECT * FROM airports
        WHERE name LIKE '%' || :query || '%'
           OR iataCode LIKE '%' || :query || '%'
           OR icaoCode LIKE '%' || :query || '%'
           OR municipality LIKE '%' || :query || '%'
        ORDER BY
           CASE WHEN UPPER(iataCode) = UPPER(:query) THEN 0
                WHEN UPPER(icaoCode) = UPPER(:query) THEN 1
                ELSE 2 END,
           name
        LIMIT :limit
        """,
    )
    suspend fun search(query: String, limit: Int = 50): List<AirportEntity>

    @Query("SELECT * FROM airports WHERE isoCountry = :country ORDER BY name")
    suspend fun byCountry(country: String): List<AirportEntity>

    @Query("SELECT DISTINCT isoCountry FROM airports ORDER BY isoCountry")
    suspend fun countries(): List<String>

    @Query("SELECT * FROM airports WHERE isFavorite = 1 ORDER BY name")
    fun observeFavorites(): Flow<List<AirportEntity>>

    @Query("SELECT iataCode FROM airports WHERE isFavorite = 1")
    suspend fun favoriteCodes(): List<String>

    @Query("SELECT * FROM airports WHERE visitedAt IS NOT NULL ORDER BY visitedAt DESC")
    fun observeVisited(): Flow<List<AirportEntity>>

    @Query("UPDATE airports SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("UPDATE airports SET isFavorite = :favorite WHERE iataCode = :iata")
    suspend fun setFavoriteByIata(iata: String, favorite: Boolean)

    @Query("UPDATE airports SET isFavorite = 0")
    suspend fun clearFavorites()

    @Query("UPDATE airports SET visitedAt = :visitedAt WHERE id = :id")
    suspend fun setVisitedAt(id: Long, visitedAt: Long?)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(airports: List<AirportEntity>)

    @Query("DELETE FROM airports")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM airports")
    suspend fun count(): Int
}
