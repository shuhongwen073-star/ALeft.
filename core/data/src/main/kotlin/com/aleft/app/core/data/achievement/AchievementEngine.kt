package com.aleft.app.core.data.achievement

import com.aleft.app.core.data.db.FlightRecordEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** 从真实飞行记录聚合出的统计快照。 */
data class FlightStats(
    val completedCount: Int,
    val totalFocusSeconds: Long,
    val totalDistanceKm: Double,
    val visitedAirportCodes: Set<String>,
    val streakDays: Int,
    val hasNightFlight: Boolean,
    val hasCrossContinent: Boolean,
    val maxFlightSeconds: Long,
)

/** 成就状态（由实际飞行数据解锁）。 */
data class AchievementState(
    val id: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val progress: Int,
    val target: Int,
    val unlocked: Boolean,
)

/**
 * 成就引擎：根据真实飞行记录解锁成就（不使用写死的演示数据）。
 */
object AchievementEngine {

    fun evaluate(
        records: List<FlightRecordEntity>,
        zone: ZoneId = ZoneId.systemDefault(),
        continentOf: (String) -> String?,
    ): List<AchievementState> {
        val stats = computeStats(records, zone, continentOf)
        return DEFINITIONS.map { def ->
            val raw = def.progress(stats)
            AchievementState(
                id = def.id,
                title = def.title,
                description = def.description,
                iconKey = def.iconKey,
                progress = raw.coerceAtMost(def.target),
                target = def.target,
                unlocked = raw >= def.target,
            )
        }
    }

    fun computeStats(
        records: List<FlightRecordEntity>,
        zone: ZoneId = ZoneId.systemDefault(),
        continentOf: (String) -> String?,
    ): FlightStats {
        val completed = records.filter { it.status == "已完成" }
        val dates = completed.map { Instant.ofEpochMilli(it.startTime).atZone(zone).toLocalDate() }
        return FlightStats(
            completedCount = completed.size,
            totalFocusSeconds = completed.sumOf { it.actualSeconds },
            totalDistanceKm = completed.sumOf { it.distanceKm },
            visitedAirportCodes = completed.map { it.arrivalCode }.toSet(),
            streakDays = computeStreak(dates),
            hasNightFlight = completed.any { r ->
                val hour = Instant.ofEpochMilli(r.startTime).atZone(zone).hour
                hour >= 22 || hour < 5
            },
            hasCrossContinent = completed.any { r ->
                val dc = continentOf(r.departureCode)
                val ac = continentOf(r.arrivalCode)
                dc != null && ac != null && dc.isNotBlank() && ac.isNotBlank() && dc != ac
            },
            maxFlightSeconds = completed.maxOfOrNull { it.actualSeconds } ?: 0L,
        )
    }

    /** 最长连续「有飞行」天数。 */
    fun computeStreak(dates: List<LocalDate>): Int {
        val sorted = dates.distinct().sorted()
        if (sorted.isEmpty()) return 0
        var best = 1
        var cur = 1
        for (i in 1 until sorted.size) {
            cur = if (sorted[i] == sorted[i - 1].plusDays(1)) cur + 1 else 1
            best = maxOf(best, cur)
        }
        return best
    }

    private data class Def(
        val id: String,
        val title: String,
        val description: String,
        val iconKey: String,
        val target: Int,
        val progress: (FlightStats) -> Int,
    )

    private val DEFINITIONS = listOf(
        Def("first_flight", "首飞", "完成第一次飞行", "flight", 1) { it.completedCount },
        Def("flights_10", "十次飞行", "累计完成 10 次飞行", "takeoff", 10) { it.completedCount },
        Def("airports_10", "飞抵十城", "飞抵 10 座不同机场", "public", 10) { it.visitedAirportCodes.size },
        Def("hours_10", "专注十小时", "累计专注 10 小时", "schedule", 10) { (it.totalFocusSeconds / 3600).toInt() },
        Def("streak_7", "连续一周", "连续 7 天完成飞行", "streak", 7) { it.streakDays },
        Def("night_flight", "夜航", "在夜间完成一次飞行", "night", 1) { if (it.hasNightFlight) 1 else 0 },
        Def("continent", "跨洲飞行", "完成一次跨大洲航线", "explore", 1) { if (it.hasCrossContinent) 1 else 0 },
        Def("longest", "持久飞行", "单次专注超过 90 分钟", "timer", 1) { if (it.maxFlightSeconds >= 90 * 60) 1 else 0 },
    )
}
