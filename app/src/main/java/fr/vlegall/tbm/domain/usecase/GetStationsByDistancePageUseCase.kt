package fr.vlegall.tbm.domain.usecase

import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.domain.model.UserLocation
import fr.vlegall.tbm.domain.repository.StationRepository

class GetStationsByDistancePageUseCase(
    private val stationRepository: StationRepository
) {
    suspend operator fun invoke(
        rows: Int,
        start: Int,
        query: String?,
        userLocation: UserLocation,
        forceRefresh: Boolean = false
    ): List<Station> {
        return stationRepository.getStationsByDistance(
            rows = rows,
            start = start,
            query = query,
            userLocation = userLocation,
            forceRefresh = forceRefresh
        )
    }
}
