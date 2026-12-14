package com.aleft.app.navigation

import com.aleft.app.core.common.model.Airport
import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object CollectionRoute

@Serializable
object StatsRoute

@Serializable
object SettingsRoute

@Serializable
object HistoryRoute

@Serializable
object AchievementsRoute

@Serializable
object AudioRoute

@Serializable
object AllowlistRoute

@Serializable
object AirportSelectionRoute

@Serializable
data class RoutePlanningRoute(val departure: Airport, val arrival: Airport)

@Serializable
data class BoardingPassRoute(val departure: Airport, val arrival: Airport, val focusMinutes: Int)

@Serializable
data class FlightRoute(
    val departure: Airport,
    val arrival: Airport,
    val focusMinutes: Int,
    val flightNumber: String,
    val recordNumber: String,
)

@Serializable
data class LandingResultRoute(
    val departure: Airport,
    val arrival: Airport,
    val focusMinutes: Int,
    val elapsedSeconds: Long,
    val abandoned: Boolean,
)
