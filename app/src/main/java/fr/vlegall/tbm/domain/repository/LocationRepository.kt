package fr.vlegall.tbm.domain.repository

import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.domain.model.UserLocation

interface LocationRepository {
    suspend fun getCurrentLocation(): UserLocation?

    fun distanceKm(station: Station, userLocation: UserLocation): Float?
}
