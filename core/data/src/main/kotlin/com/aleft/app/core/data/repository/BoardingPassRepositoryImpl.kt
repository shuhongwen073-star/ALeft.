package com.aleft.app.core.data.repository

import com.aleft.app.core.common.model.BoardingPass
import com.aleft.app.core.data.dao.BoardingPassDao
import com.aleft.app.core.data.db.BoardingPassEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BoardingPassRepositoryImpl @Inject constructor(
    private val dao: BoardingPassDao,
) : BoardingPassRepository {

    override suspend fun save(pass: BoardingPass): Long =
        dao.insert(pass.toEntity(System.currentTimeMillis()))

    override fun observeAll(): Flow<List<BoardingPassEntity>> = dao.observeAll()
}

private fun BoardingPass.toEntity(createdAt: Long): BoardingPassEntity = BoardingPassEntity(
    flightNumber = flightNumber,
    recordNumber = recordNumber,
    departureCode = departure.code,
    departureCity = departure.city,
    arrivalCode = arrival.code,
    arrivalCity = arrival.city,
    date = date,
    boardingTime = boardingTime,
    estimatedArrival = estimatedArrival,
    distanceKm = distanceKm,
    focusMinutes = focusMinutes,
    theme = theme.name,
    gate = gate,
    seat = seat,
    createdAt = createdAt,
)
