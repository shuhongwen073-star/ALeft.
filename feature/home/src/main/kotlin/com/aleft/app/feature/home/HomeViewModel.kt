package com.aleft.app.feature.home

import androidx.lifecycle.ViewModel
import com.aleft.app.core.common.model.FlightRecordUi
import com.aleft.app.core.common.model.StatSummary
import com.aleft.app.core.data.repository.CatalogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    catalog: CatalogRepository,
) : ViewModel() {

    val summary: StatSummary = catalog.statSummary()

    val recentFlights: List<FlightRecordUi> = catalog.sampleFlightRecords().take(3)
}
