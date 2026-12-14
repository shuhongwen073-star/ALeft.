package com.aleft.app.core.common.flight

/**
 * 飞行阶段（核心状态机，PRD §1.5）。
 * IDLE 在引擎中由「无会话」（session == null）表示。
 */
enum class FlightPhase {
    IDLE,
    BOARDING,
    TAKEOFF,
    FLYING,
    PAUSED,
    LANDING,
    COMPLETED,
    CANCELLED,
}
