package com.aleft.app.core.data.repository

import com.aleft.app.core.data.dao.InterruptionDao
import com.aleft.app.core.data.db.InterruptionEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FocusAssistRepository @Inject constructor(
    private val dao: InterruptionDao,
) {
    fun observeInterruptions(): Flow<List<InterruptionEntity>> = dao.observeAll()

    suspend fun recordInterruption(flightNumber: String, timestamp: Long, durationSeconds: Long): Long =
        dao.insert(InterruptionEntity(flightNumber = flightNumber, timestamp = timestamp, durationSeconds = durationSeconds))

    suspend fun interruptionCount(): Int = dao.count()

    suspend fun totalInterruptionSeconds(): Long = dao.totalInterruptionSeconds()

    suspend fun clearInterruptions() = dao.deleteAll()
}
