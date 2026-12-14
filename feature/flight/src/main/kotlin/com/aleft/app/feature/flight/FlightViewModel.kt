package com.aleft.app.feature.flight

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleft.app.core.common.flight.FlightEngine
import com.aleft.app.core.common.flight.FlightPhase
import com.aleft.app.core.common.flight.FlightSession
import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.data.db.FlightRecordEntity
import com.aleft.app.core.data.repository.FlightRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FlightViewModel @Inject constructor(
    private val engine: FlightEngine,
    private val flightRepository: FlightRepository,
) : ViewModel() {

    val session: StateFlow<FlightSession?> = engine.session

    private val _now = MutableStateFlow(SystemClock.elapsedRealtime())
    val now: StateFlow<Long> = _now.asStateFlow()

    init {
        viewModelScope.launch { engine.init() }

        // 完成/取消时保存记录（以 session.recordSavedAt 保证幂等）
        viewModelScope.launch {
            engine.session.collect { s ->
                if (s != null && s.recordSavedAt == null &&
                    (s.phase == FlightPhase.COMPLETED || s.phase == FlightPhase.CANCELLED)
                ) {
                    saveRecord(s)
                }
            }
        }

        // 每秒刷新单调时钟并检查自动完成
        viewModelScope.launch {
            while (isActive) {
                _now.value = SystemClock.elapsedRealtime()
                engine.tick()
                delay(1_000)
            }
        }
    }

    fun ensureStarted(
        departure: Airport,
        arrival: Airport,
        focusMinutes: Int,
        flightNumber: String,
        recordNumber: String,
    ) {
        if (engine.session.value == null) {
            viewModelScope.launch {
                engine.board(departure, arrival, focusMinutes, flightNumber, recordNumber)
            }
        }
    }

    fun takeoff() = viewModelScope.launch { engine.takeoff() }

    fun fly() = viewModelScope.launch { engine.fly() }

    fun pause() = viewModelScope.launch { engine.pause() }

    fun resume() = viewModelScope.launch { engine.resume() }

    fun land() = viewModelScope.launch { engine.land() }

    fun complete() = viewModelScope.launch { engine.complete() }

    fun cancel() = viewModelScope.launch { engine.cancel() }

    private suspend fun saveRecord(s: FlightSession) {
        val status = if (s.phase == FlightPhase.COMPLETED) "已完成" else "已放弃"
        flightRepository.saveRecord(
            FlightRecordEntity(
                flightNo = s.flightNumber,
                departureCode = s.departure.code,
                arrivalCode = s.arrival.code,
                focusMinutes = s.focusMinutes,
                actualSeconds = s.elapsedMillis(SystemClock.elapsedRealtime()) / 1000,
                distanceKm = s.totalDistanceKm,
                status = status,
                startTime = s.startedAtWall,
                endTime = System.currentTimeMillis(),
                createdAt = System.currentTimeMillis(),
            ),
        )
        engine.markRecordSaved()
    }
}
