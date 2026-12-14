package com.aleft.app.feature.flights

import androidx.lifecycle.ViewModel
import com.aleft.app.core.common.model.FlightRecordUi
import com.aleft.app.core.data.repository.CatalogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class FlightsViewModel @Inject constructor(
    catalog: CatalogRepository,
) : ViewModel() {
    val records: List<FlightRecordUi> = catalog.sampleFlightRecords()
}
