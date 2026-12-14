package com.aleft.app.feature.flight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleft.app.core.common.flight.FlightStateMachine
import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.common.model.FlightEvent
import com.aleft.app.core.common.model.FlightState
import com.aleft.app.core.data.repository.CatalogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FlightViewModel @Inject constructor(
    catalog: CatalogRepository,
) : ViewModel() {

    /** 地图机场位置标记（临时数据，正式替换为 AirportRepository 数据）。 */
    val airports: List<Airport> = catalog.allAirports()

    private val machine = FlightStateMachine(FlightState.Cruising)

    val state: StateFlow<FlightState> = machine.state

    private val _elapsedSeconds = MutableStateFlow(0L)
    val elapsedSeconds: StateFlow<Long> = _elapsedSeconds.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                delay(1_000)
                val current = machine.state.value
                if (current == FlightState.Cruising) {
                    _elapsedSeconds.value += 1
                }
                if (current == FlightState.Completed || current == FlightState.Abandoned) {
                    break
                }
            }
        }
    }

    fun pause() = machine.dispatch(FlightEvent.Pause)

    fun resume() = machine.dispatch(FlightEvent.Resume)

    fun land() = machine.dispatch(FlightEvent.Land)

    fun complete() = machine.dispatch(FlightEvent.Complete)

    fun abandon() = machine.dispatch(FlightEvent.Abandon)
}
