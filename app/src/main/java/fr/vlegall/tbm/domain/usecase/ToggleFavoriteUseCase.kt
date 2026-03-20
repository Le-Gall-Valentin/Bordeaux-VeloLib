package fr.vlegall.tbm.domain.usecase

import fr.vlegall.tbm.domain.repository.FavoritesRepository

class ToggleFavoriteUseCase(
    private val favoritesRepository: FavoritesRepository
) {
    suspend operator fun invoke(stationId: String) {
        favoritesRepository.toggleFavorite(stationId)
    }
}
