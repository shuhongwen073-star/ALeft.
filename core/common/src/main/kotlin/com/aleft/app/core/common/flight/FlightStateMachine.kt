package com.aleft.app.core.common.flight

import com.aleft.app.core.common.model.FlightEvent
import com.aleft.app.core.common.model.FlightState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 纯 Kotlin 飞行状态机（无 Android 依赖，可 JVM 单元测试）。
 * 非法转移被拒绝并返回 false，不抛异常、不卡死。
 */
class FlightStateMachine(initial: FlightState = FlightState.Idle) {

    private val _state = MutableStateFlow(initial)
    val state: StateFlow<FlightState> = _state.asStateFlow()

    /** @return 是否发生状态转移 */
    fun dispatch(event: FlightEvent): Boolean {
        val next = transition(_state.value, event) ?: return false
        _state.value = next
        return true
    }

    private fun transition(current: FlightState, event: FlightEvent): FlightState? = when (event) {
        FlightEvent.StartPlanning -> if (current == FlightState.Idle) FlightState.Planning else null
        FlightEvent.Board -> if (current == FlightState.Planning) FlightState.Boarding else null
        FlightEvent.Takeoff -> if (current == FlightState.Boarding) FlightState.Takeoff else null
        FlightEvent.ReachCruise -> if (current == FlightState.Takeoff) FlightState.Cruising else null
        FlightEvent.Pause -> if (current == FlightState.Cruising) FlightState.Paused else null
        FlightEvent.Resume -> if (current == FlightState.Paused) FlightState.Cruising else null
        FlightEvent.Land ->
            if (current == FlightState.Cruising || current == FlightState.Paused) FlightState.Landing else null
        FlightEvent.Complete -> if (current == FlightState.Landing) FlightState.Completed else null
        FlightEvent.Abandon -> when (current) {
            FlightState.Idle, FlightState.Completed, FlightState.Abandoned -> null
            else -> FlightState.Abandoned
        }
        FlightEvent.Reset ->
            if (current == FlightState.Completed || current == FlightState.Abandoned) FlightState.Idle else null
    }
}
