package com.aleft.app.core.common.model

import kotlinx.serialization.Serializable

/**
 * 机场领域模型（PRD §3.3）。由 Room 机场数据（AirportEntity）映射而来。
 */
@Serializable
data class Airport(
    val code: String,
    val name: String,
    val city: String,
    val country: String,
    val lat: Double,
    val lng: Double,
    val isFavorite: Boolean = false,
    val isCollected: Boolean = false,
)
