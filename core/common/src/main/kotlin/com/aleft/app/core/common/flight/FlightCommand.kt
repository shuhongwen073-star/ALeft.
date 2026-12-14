package com.aleft.app.core.common.flight

/** 飞行引擎命令（事件）。 */
enum class FlightCommand {
    TAKEOFF,
    FLY,
    PAUSE,
    RESUME,
    LAND,
    COMPLETE,
    CANCEL,
    RESET,
}
