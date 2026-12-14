package com.aleft.app.core.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/** 登机牌持久化实体（PRD §3.7「登机牌保存」）。 */
@Serializable
@Entity(tableName = "boarding_passes")
data class BoardingPassEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val flightNumber: String,
    val recordNumber: String,
    val departureCode: String,
    val departureCity: String,
    val arrivalCode: String,
    val arrivalCity: String,
    val date: String,
    val boardingTime: String,
    val estimatedArrival: String,
    val distanceKm: Double,
    val focusMinutes: Int,
    val theme: String,
    val gate: String,
    val seat: String,
    val createdAt: Long,
)
