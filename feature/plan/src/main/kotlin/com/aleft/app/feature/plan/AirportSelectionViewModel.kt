package com.aleft.app.feature.plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.data.mapper.toDomain
import com.aleft.app.core.data.repository.AirportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AirportSelectionViewModel @Inject constructor(
    private val airportRepository: AirportRepository,
) : ViewModel() {

    private val _departure = MutableStateFlow<Airport?>(null)
    val departure: StateFlow<Airport?> = _departure.asStateFlow()

    private val _arrival = MutableStateFlow<Airport?>(null)
    val arrival: StateFlow<Airport?> = _arrival.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _airports = MutableStateFlow<List<Airport>>(emptyList())
    val airports: StateFlow<List<Airport>> = _airports.asStateFlow()

    // 0 = 出发, 1 = 到达
    private val _activeField = MutableStateFlow(0)
    val activeField: StateFlow<Int> = _activeField.asStateFlow()

    init {
        viewModelScope.launch { _airports.value = airportRepository.search("").map { it.toDomain() } }
    }

    fun onQueryChange(value: String) {
        _query.value = value
        viewModelScope.launch { _airports.value = airportRepository.search(value).map { it.toDomain() } }
    }

    fun selectField(field: Int) {
        _activeField.value = field
    }

    fun selectAirport(airport: Airport) {
        if (_activeField.value == 0) _departure.value = airport else _arrival.value = airport
    }

    fun swap() {
        val d = _departure.value
        _departure.value = _arrival.value
        _arrival.value = d
    }
}
