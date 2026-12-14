package com.aleft.app.core.data.repository

import com.aleft.app.core.common.model.Achievement
import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.common.model.AudioPreset
import com.aleft.app.core.common.model.FlightRecordUi
import com.aleft.app.core.common.model.StatSummary

/**
 * 目录数据仓库接口（「正式数据接口」）。
 * 当前由 [FakeCatalogRepository] 提供临时数据；
 * 正式阶段替换为 Room / 网络实现，接口保持不变，UI 无需改动。
 */
interface CatalogRepository {

    fun allAirports(): List<Airport>

    fun searchAirports(query: String): List<Airport>

    fun favoriteAirports(): List<Airport>

    fun collectedAirports(): List<Airport>

    fun achievements(): List<Achievement>

    fun statSummary(): StatSummary

    fun audioPresets(): List<AudioPreset>

    fun sampleFlightRecords(): List<FlightRecordUi>
}
