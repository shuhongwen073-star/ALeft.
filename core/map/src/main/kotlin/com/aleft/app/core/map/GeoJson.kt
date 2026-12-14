package com.aleft.app.core.map

/** GeoJSON 字符串构造辅助（坐标为 [lng, lat] 顺序）。 */

internal fun pointFeature(lng: Double, lat: Double): String =
    """{"type":"Feature","geometry":{"type":"Point","coordinates":[$lng,$lat]},"properties":{}}"""

internal fun lineFeature(points: List<Pair<Double, Double>>): String {
    val coords = points.joinToString(",") { "[${it.second},${it.first}]" }
    return """{"type":"Feature","geometry":{"type":"LineString","coordinates":[$coords]},"properties":{}}"""
}

internal fun featureCollection(features: List<String>): String =
    """{"type":"FeatureCollection","features":[${features.joinToString(",")}]}"""
