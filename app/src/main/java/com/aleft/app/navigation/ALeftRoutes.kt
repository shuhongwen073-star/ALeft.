package com.aleft.app.navigation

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

/** departure / arrival 为机场的 JSON 文本（避免自定义类型 NavType 问题）。 */
@Serializable
data class RoutePlanningRoute(val departure: String, val arrival: String)

@Serializable
data class BoardingPassRoute(val departure: String, val arrival: String, val focusMinutes: Int)

@Serializable
data class FlightRoute(
    val departure: String,
    val arrival: String,
    val focusMinutes: Int,
    val flightNumber: String,
    val recordNumber: String,
)

@Serializable
data class LandingResultRoute(
    val departure: String,
    val arrival: String,
    val focusMinutes: Int,
    val elapsedSeconds: Long,
    val abandoned: Boolean,
)
