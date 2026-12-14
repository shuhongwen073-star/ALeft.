package com.aleft.app.core.common.model

/**
 * 飞行状态机状态（PRD §1.5）。
 * 与 ARCHITECTURE.md §6 的纯 Kotlin 状态机对应。
 */
sealed interface FlightState {
    data object Idle : FlightState
    data object Planning : FlightState
    data object Boarding : FlightState
    data object Takeoff : FlightState
    data object Cruising : FlightState
    data object Paused : FlightState
    data object Landing : FlightState
    data object Completed : FlightState
    data object Abandoned : FlightState
}
