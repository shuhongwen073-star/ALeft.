package com.aleft.app.core.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/** 飞行会话持久化（进程回收后恢复，单行表）。 */
@Entity(tableName = "flight_session")
data class FlightSessionEntity(
    @PrimaryKey val id: Int = 1,
    val phase: String,
    val depCode: String,
    val depName: String,
    val depCity: String,
    val depCountry: String,
    val depLat: Double,
    val depLng: Double,
    val arrCode: String,
    val arrName: String,
    val arrCity: String,
    val arrCountry: String,
    val arrLat: Double,
    val arrLng: Double,
    val focusMinutes: Int,
    val flightNumber: String,
    val recordNumber: String,
    val totalFlyingMillis: Long,
    val flyingStartRealtime: Long?,
    val startedAtWall: Long,
    val recordSavedAt: Long?,
)
