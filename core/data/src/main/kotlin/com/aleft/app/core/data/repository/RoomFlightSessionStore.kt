package com.aleft.app.core.data.repository

import com.aleft.app.core.common.flight.FlightSession
import com.aleft.app.core.common.flight.FlightSessionStore
import com.aleft.app.core.common.flight.FlightPhase
import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.data.dao.FlightSessionDao
import com.aleft.app.core.data.db.FlightSessionEntity
import javax.inject.Inject
import javax.inject.Singleton

/** FlightSessionStore 的 Room 实现。 */
@Singleton
class RoomFlightSessionStore @Inject constructor(
    private val dao: FlightSessionDao,
) : FlightSessionStore {
    override suspend fun load(): FlightSession? = dao.load()?.toSession()
    override suspend fun save(session: FlightSession) = dao.save(session.toEntity())
    override suspend fun clear() = dao.clear()
}

private fun FlightSession.toEntity(): FlightSessionEntity = FlightSessionEntity(
    phase = phase.name,
    depCode = departure.code, depName = departure.name, depCity = departure.city,
    depCountry = departure.country, depLat = departure.lat, depLng = departure.lng,
    arrCode = arrival.code, arrName = arrival.name, arrCity = arrival.city,
    arrCountry = arrival.country, arrLat = arrival.lat, arrLng = arrival.lng,
    focusMinutes = focusMinutes, flightNumber = flightNumber, recordNumber = recordNumber,
    totalFlyingMillis = totalFlyingMillis, flyingStartRealtime = flyingStartRealtime,
    startedAtWall = startedAtWall, recordSavedAt = recordSavedAt,
)

private fun FlightSessionEntity.toSession(): FlightSession = FlightSession(
    phase = FlightPhase.valueOf(phase),
    departure = Airport(depCode, depName, depCity, depCountry, depLat, depLng),
    arrival = Airport(arrCode, arrName, arrCity, arrCountry, arrLat, arrLng),
    focusMinutes = focusMinutes, flightNumber = flightNumber, recordNumber = recordNumber,
    totalFlyingMillis = totalFlyingMillis, flyingStartRealtime = flyingStartRealtime,
    startedAtWall = startedAtWall, recordSavedAt = recordSavedAt,
)
