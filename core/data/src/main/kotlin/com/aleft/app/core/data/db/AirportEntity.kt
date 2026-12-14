package com.aleft.app.core.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 机场实体（OurAirports 公开数据，PRD §3.3）。
 * 字段对应 OurAirports airports.csv 列，id 为 OurAirports 内部 id。
 */
@Entity(
    tableName = "airports",
    indices = [
        Index(value = ["iata_code"]),
        Index(value = ["icao_code"]),
        Index(value = ["iso_country"]),
        Index(value = ["name"]),
        Index(value = ["municipality"]),
    ],
)
data class AirportEntity(
    @PrimaryKey val id: Long,
    val ident: String,
    val type: String,
    val name: String,
    val latitudeDeg: Double,
    val longitudeDeg: Double,
    val elevationFt: Int?,
    val continent: String?,
    val isoCountry: String,
    val isoRegion: String?,
    val municipality: String?,
    val scheduledService: Boolean,
    val icaoCode: String?,
    val iataCode: String?,
    val gpsCode: String?,
    val localCode: String?,
    val isFavorite: Boolean = false,
    val visitedAt: Long? = null,
)
