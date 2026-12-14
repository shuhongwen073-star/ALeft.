package com.aleft.app.core.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/** 飞行记录实体（PRD §3.12）。 */
@Serializable
@Entity(tableName = "flight_records")
data class FlightRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val flightNo: String,
    val departureCode: String,
    val arrivalCode: String,
    val focusMinutes: Int,
    val actualSeconds: Long,
    val distanceKm: Double,
    val status: String,
    val startTime: Long,
    val endTime: Long?,
    val createdAt: Long,
)
