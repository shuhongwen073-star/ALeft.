package com.aleft.app.core.data.repository

import com.aleft.app.core.data.dao.FlightRecordDao
import com.aleft.app.core.data.db.FlightRecordEntity
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StatisticsRepositoryImpl @Inject constructor(
    private val dao: FlightRecordDao,
) : StatisticsRepository {

    override suspend fun flightHistory(): List<FlightRecordEntity> = dao.all()

    override suspend fun flightById(id: Long): FlightRecordEntity? = dao.byId(id)

    override suspend fun todayFocusSeconds(): Long {
        val start = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        return dao.sumFocusSeconds(start, Long.MAX_VALUE)
    }

    override suspend fun weekFocusSeconds(): Long {
        val monday = LocalDate.now()
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        return dao.sumFocusSeconds(monday, Long.MAX_VALUE)
    }

    override suspend fun monthFocusSeconds(): Long {
        val start = LocalDate.now().withDayOfMonth(1)
            .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        return dao.sumFocusSeconds(start, Long.MAX_VALUE)
    }

    override suspend fun totalFocusSeconds(): Long = dao.totalFocusSeconds()

    override suspend fun totalDistanceKm(): Double = dao.totalDistanceKm()

    override suspend fun completionRate(): Double {
        val total = dao.totalCount()
        if (total == 0) return 0.0
        return dao.completedCount().toDouble() / total
    }

    override suspend fun completedCount(): Int = dao.completedCount()

    override suspend fun totalCount(): Int = dao.totalCount()
}
