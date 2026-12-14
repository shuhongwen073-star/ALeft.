package com.aleft.app.core.common.data

import com.aleft.app.core.common.model.Achievement
import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.common.model.AudioPreset
import com.aleft.app.core.common.model.FlightRecordUi
import com.aleft.app.core.common.model.StatSummary

/**
 * ⚠️ 临时数据（TEMP）——仅供 UI 开发阶段展示使用。
 * 正式数据将由 CatalogRepository 的真实实现（Room / 网络）替换，届时删除本对象。
 */
object SampleData {

    val airports: List<Airport> = listOf(
        Airport("PVG", "上海浦东国际机场", "上海", "中国", 31.14, 121.81, isFavorite = true, isCollected = true),
        Airport("JFK", "约翰·肯尼迪国际机场", "纽约", "美国", 40.64, -73.78, isFavorite = true, isCollected = true),
        Airport("LHR", "伦敦希思罗机场", "伦敦", "英国", 51.47, -0.45, isCollected = true),
        Airport("HND", "东京羽田机场", "东京", "日本", 35.55, 139.78, isFavorite = true, isCollected = true),
        Airport("CDG", "巴黎戴高乐机场", "巴黎", "法国", 49.01, 2.55),
        Airport("DXB", "迪拜国际机场", "迪拜", "阿联酋", 25.25, 55.36),
        Airport("SIN", "新加坡樟宜机场", "新加坡", "新加坡", 1.36, 103.99, isCollected = true),
        Airport("SYD", "悉尼金斯福德·史密斯机场", "悉尼", "澳大利亚", -33.95, 151.18),
        Airport("LAX", "洛杉矶国际机场", "洛杉矶", "美国", 33.94, -118.41),
        Airport("NRT", "东京成田国际机场", "东京", "日本", 35.76, 140.39),
        Airport("FRA", "法兰克福机场", "法兰克福", "德国", 50.03, 8.57),
        Airport("PEK", "北京首都国际机场", "北京", "中国", 40.08, 116.59),
    )

    val achievements: List<Achievement> = listOf(
        Achievement("first_flight", "首飞", "完成你的第一次飞行", "flight", 1, 1, true),
        Achievement("flights_10", "十次飞行", "累计完成 10 次飞行", "takeoff", 7, 10, false),
        Achievement("airports_10", "飞抵十城", "飞抵 10 座不同机场", "public", 5, 10, false),
        Achievement("hours_10", "专注十小时", "累计专注 10 小时", "schedule", 6, 10, false),
        Achievement("streak_7", "连续一周", "连续 7 天完成飞行", "streak", 3, 7, false),
        Achievement("night_flight", "夜航", "在 22:00 后完成一次飞行", "night", 1, 1, true),
        Achievement("continent", "跨洲飞行", "完成一次跨大洲航线", "explore", 1, 1, true),
        Achievement("longest", "持久飞行", "单次专注超过 90 分钟", "timer", 0, 1, false),
    )

    val audioPresets: List<AudioPreset> = listOf(
        AudioPreset("engine", "引擎轰鸣", "bolt", true, 0.5f),
        AudioPreset("cabin", "机舱低鸣", "cabin", true, 0.3f),
        AudioPreset("noise", "白噪音", "noise", true, 0.6f),
        AudioPreset("rain", "雨声", "rain", false, 0.4f),
        AudioPreset("wind", "气流声", "air", false, 0.3f),
    )

    val flightRecords: List<FlightRecordUi> = listOf(
        FlightRecordUi("AL1226", "PVG", "上海", "JFK", "纽约", 60, 60, 12800.0, "已完成", "12-13"),
        FlightRecordUi("AL1130", "HND", "东京", "PVG", "上海", 25, 25, 1800.0, "已完成", "12-12"),
        FlightRecordUi("AL1005", "LHR", "伦敦", "HND", "东京", 45, 45, 9500.0, "已完成", "12-11"),
        FlightRecordUi("AL0912", "SIN", "新加坡", "SYD", "悉尼", 30, 30, 6300.0, "已完成", "12-10"),
        FlightRecordUi("AL0817", "PVG", "上海", "LHR", "伦敦", 50, 50, 9200.0, "已完成", "12-09"),
        FlightRecordUi("AL0720", "CDG", "巴黎", "DXB", "迪拜", 25, 12, 5200.0, "已放弃", "12-08"),
    )

    val statSummary = StatSummary(
        totalFocusMinutes = 235,
        totalFlights = 86,
        totalDistanceKm = 88400.0,
        collectedAirports = 23,
        streakDays = 7,
    )
}
