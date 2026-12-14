package com.aleft.app.feature.flights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleft.app.core.data.db.FlightRecordEntity
import com.aleft.app.core.data.repository.FlightRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class FlightsViewModel @Inject constructor(
    flightRepository: FlightRepository,
) : ViewModel() {

    val records: StateFlow<List<FlightRecordEntity>> = flightRepository.observeRecords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
