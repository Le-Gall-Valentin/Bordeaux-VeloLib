package fr.vlegall.tbm.domain.usecase

import fr.vlegall.tbm.domain.model.UserLocation
import fr.vlegall.tbm.domain.repository.LocationRepository

class FetchCurrentLocationUseCase(
    private val locationRepository: LocationRepository
) {
    suspend operator fun invoke(): UserLocation? = locationRepository.getCurrentLocation()
}
