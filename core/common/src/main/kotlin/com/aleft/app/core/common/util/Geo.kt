package com.aleft.app.core.common.util

import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** 大圆距离（Haversine），返回公里。 */
fun haversineKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLng / 2) * sin(dLng / 2)
    return 2 * r * atan2(sqrt(a), sqrt(1 - a))
}

/**
 * 大圆插值：返回两点之间 fraction（0..1）处的位置 (lat, lng)。
 * 用于航线绘制与飞行中飞机位置计算。
 */
fun greatCirclePoint(lat1: Double, lng1: Double, lat2: Double, lng2: Double, fraction: Double): Pair<Double, Double> {
    val f1 = Math.toRadians(lat1)
    val l1 = Math.toRadians(lng1)
    val f2 = Math.toRadians(lat2)
    val l2 = Math.toRadians(lng2)

    val halfDf = (f2 - f1) / 2
    val halfDl = (l2 - l1) / 2
    val d = 2 * asin(sqrt(sin(halfDf) * sin(halfDf) + cos(f1) * cos(f2) * sin(halfDl) * sin(halfDl)))
    if (d < 1e-12) return lat1 to lng1

    val a = sin((1 - fraction) * d) / sin(d)
    val b = sin(fraction * d) / sin(d)
    val x = a * cos(f1) * cos(l1) + b * cos(f2) * cos(l2)
    val y = a * cos(f1) * sin(l1) + b * cos(f2) * sin(l2)
    val z = a * sin(f1) + b * sin(f2)

    return Math.toDegrees(atan2(z, sqrt(x * x + y * y))) to Math.toDegrees(atan2(y, x))
}

/** 大圆航线折线：返回 segments+1 个点（含起终点）。 */
fun greatCirclePolyline(lat1: Double, lng1: Double, lat2: Double, lng2: Double, segments: Int): List<Pair<Double, Double>> {
    if (segments <= 0) return listOf(lat1 to lng1, lat2 to lng2)
    return (0..segments).map { i ->
        greatCirclePoint(lat1, lng1, lat2, lng2, i.toDouble() / segments)
    }
}

/** 初始方位角（度，正北为 0，顺时针）。 */
fun bearingDeg(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val f1 = Math.toRadians(lat1)
    val f2 = Math.toRadians(lat2)
    val dl = Math.toRadians(lng2 - lng1)
    val y = sin(dl) * cos(f2)
    val x = cos(f1) * sin(f2) - sin(f1) * cos(f2) * cos(dl)
    return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
}
