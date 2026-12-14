package com.aleft.app.core.common.model

/** 登机牌主题（原创样式，PRD §3.7 / UI_DESIGN）。 */
enum class BoardingPassTheme(val displayName: String) {
    STANDARD("深空蓝"),
    AURORA("极光"),
    GOLD("鎏金"),
}

/**
 * 登机牌领域模型。
 * 全部字段由 [com.aleft.app.core.common.boarding.BoardingPassFactory] 从真实用户选择生成。
 */
data class BoardingPass(
    val flightNumber: String,
    val recordNumber: String,
    val departure: Airport,
    val arrival: Airport,
    val date: String,
    val boardingTime: String,
    val estimatedArrival: String,
    val distanceKm: Double,
    val focusMinutes: Int,
    val theme: BoardingPassTheme,
    val gate: String,
    val seat: String,
)
