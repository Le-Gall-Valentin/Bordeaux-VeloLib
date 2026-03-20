package fr.vlegall.tbm.domain.usecase

import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.domain.repository.StationRepository

class GetAllStationsUseCase(
    private val stationRepository: StationRepository
) {
    suspend operator fun invoke(
        query: String?,
        sort: String?,
        forceRefresh: Boolean = false
    ): List<Station> {
        return stationRepository.getAllStations(
            query = query,
            sort = sort,
            forceRefresh = forceRefresh
        )
    }
}
