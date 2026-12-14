package com.aleft.app.core.data.repository

import com.aleft.app.core.common.data.SampleData
import com.aleft.app.core.common.model.Achievement
import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.common.model.AudioPreset
import com.aleft.app.core.common.model.FlightRecordUi
import com.aleft.app.core.common.model.StatSummary
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 临时数据实现（TEMP）。所有数据来自 SampleData，UI 开发阶段专用。
 */
@Singleton
class FakeCatalogRepository @Inject constructor() : CatalogRepository {

    override fun allAirports(): List<Airport> = SampleData.airports

    override fun searchAirports(query: String): List<Airport> {
        if (query.isBlank()) return allAirports()
        val q = query.trim().uppercase()
        return allAirports().filter { a ->
            a.code.contains(q) || a.name.uppercase().contains(q) ||
                a.city.uppercase().contains(q) || a.country.uppercase().contains(q)
        }
    }

    override fun favoriteAirports(): List<Airport> = allAirports().filter { it.isFavorite }

    override fun collectedAirports(): List<Airport> = allAirports().filter { it.isCollected }

    override fun achievements(): List<Achievement> = SampleData.achievements

    override fun statSummary(): StatSummary = SampleData.statSummary

    override fun audioPresets(): List<AudioPreset> = SampleData.audioPresets

    override fun sampleFlightRecords(): List<FlightRecordUi> = SampleData.flightRecords
}
