package com.aleft.app.core.data.mapper

import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.data.db.AirportEntity

/** AirportEntity（Room）→ Airport（领域模型）。 */
fun AirportEntity.toDomain(): Airport = Airport(
    code = iataCode ?: ident,
    name = name,
    city = municipality ?: "",
    country = isoCountry,
    lat = latitudeDeg,
    lng = longitudeDeg,
    isFavorite = isFavorite,
    isCollected = visitedAt != null,
)
