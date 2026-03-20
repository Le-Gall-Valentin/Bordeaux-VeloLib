package fr.vlegall.tbm.domain.usecase

import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.domain.repository.StationRepository

class GetStationDetailUseCase(
    private val stationRepository: StationRepository
) {
    suspend operator fun invoke(stationId: String, forceRefresh: Boolean = false): Station? {
        return stationRepository.getStationDetail(stationId = stationId, forceRefresh = forceRefresh)
    }
}
