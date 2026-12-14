package com.aleft.app.core.common.model

/**
 * 飞行记录展示模型（PRD §3.12）。
 */
data class FlightRecordUi(
    val flightNo: String,
    val departureCode: String,
    val departureCity: String,
    val arrivalCode: String,
    val arrivalCity: String,
    val focusMinutes: Int,
    val actualMinutes: Int,
    val distanceKm: Double,
    val status: String,
    val date: String,
)
