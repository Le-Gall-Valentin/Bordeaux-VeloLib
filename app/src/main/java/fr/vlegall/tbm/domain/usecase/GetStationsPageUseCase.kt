package fr.vlegall.tbm.domain.usecase

import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.domain.repository.StationRepository

class GetStationsPageUseCase(
    private val stationRepository: StationRepository
) {
    suspend operator fun invoke(
        rows: Int,
        start: Int,
        query: String?,
        sort: String?,
        forceRefresh: Boolean = false
    ): List<Station> {
        return stationRepository.getStations(
            rows = rows,
            start = start,
            query = query,
            sort = sort,
            forceRefresh = forceRefresh
        )
    }
}
