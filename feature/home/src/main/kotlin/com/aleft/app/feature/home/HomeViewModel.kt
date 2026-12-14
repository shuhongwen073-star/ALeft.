package com.aleft.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleft.app.core.common.model.StatSummary
import com.aleft.app.core.data.achievement.AchievementEngine
import com.aleft.app.core.data.db.FlightRecordEntity
import com.aleft.app.core.data.repository.CollectionRepository
import com.aleft.app.core.data.repository.FlightRepository
import com.aleft.app.core.data.repository.StatisticsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val statistics: StatisticsRepository,
    private val collection: CollectionRepository,
    flightRepository: FlightRepository,
) : ViewModel() {

    val recentFlights: StateFlow<List<FlightRecordEntity>> = flightRepository.observeRecords()
        .map { it.take(3) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _summary = MutableStateFlow(StatSummary(0, 0, 0.0, 0, 0))
    val summary: StateFlow<StatSummary> = _summary.asStateFlow()

    init {
        viewModelScope.launch {
            val completed = statistics.flightHistory().filter { it.status == "已完成" }
            val dates = completed.map { Instant.ofEpochMilli(it.startTime).atZone(ZoneId.systemDefault()).toLocalDate() }
            _summary.value = StatSummary(
                totalFocusMinutes = (statistics.totalFocusSeconds() / 60).toInt(),
                totalFlights = statistics.completedCount(),
                totalDistanceKm = statistics.totalDistanceKm(),
                collectedAirports = collection.visitedAirports().size,
                streakDays = AchievementEngine.computeStreak(dates),
            )
        }
    }
}
