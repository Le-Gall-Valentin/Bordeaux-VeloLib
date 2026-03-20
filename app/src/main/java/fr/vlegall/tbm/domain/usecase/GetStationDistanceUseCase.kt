package fr.vlegall.tbm.domain.usecase

import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.domain.model.UserLocation
import fr.vlegall.tbm.domain.repository.LocationRepository

class GetStationDistanceUseCase(
    private val locationRepository: LocationRepository
) {
    operator fun invoke(station: Station, userLocation: UserLocation): Float? {
        return locationRepository.distanceKm(station, userLocation)
    }
}
