package com.aleft.app.core.designsystem.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AirlineSeatReclineNormal
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.FlightLand
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * 统一图标目录：语义键 → 矢量图标（统一图标系统）。
 */
fun iconFor(key: String): ImageVector = when (key) {
    "flight" -> Icons.Filled.Flight
    "takeoff" -> Icons.Filled.FlightTakeoff
    "landing" -> Icons.Filled.FlightLand
    "schedule" -> Icons.Filled.Schedule
    "timer" -> Icons.Filled.Timer
    "public" -> Icons.Filled.Public
    "night" -> Icons.Filled.DarkMode
    "bolt" -> Icons.Filled.Bolt
    "air" -> Icons.Filled.Air
    "rain" -> Icons.Filled.WaterDrop
    "noise" -> Icons.Filled.GraphicEq
    "trophy" -> Icons.Filled.EmojiEvents
    "explore" -> Icons.Filled.Explore
    "location" -> Icons.Filled.LocationOn
    "chart" -> Icons.Filled.BarChart
    "headset" -> Icons.Filled.Headset
    "cabin" -> Icons.Filled.AirlineSeatReclineNormal
    "streak" -> Icons.Filled.LocalFireDepartment
    else -> Icons.Filled.Star
}
