package com.aleft.app.core.common.model

/**
 * 飞行状态机事件。
 */
sealed interface FlightEvent {
    data object StartPlanning : FlightEvent
    data object Board : FlightEvent
    data object Takeoff : FlightEvent
    data object ReachCruise : FlightEvent
    data object Pause : FlightEvent
    data object Resume : FlightEvent
    data object Land : FlightEvent
    data object Complete : FlightEvent
    data object Abandon : FlightEvent
    data object Reset : FlightEvent
}
