package fr.vlegall.tbm.domain.usecase

import fr.vlegall.tbm.domain.repository.StationRepository

class ClearStationListCacheUseCase(
    private val stationRepository: StationRepository
) {
    operator fun invoke() {
        stationRepository.clearListCache()
    }
}
