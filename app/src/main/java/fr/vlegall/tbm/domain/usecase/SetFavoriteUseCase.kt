package fr.vlegall.tbm.domain.usecase

import fr.vlegall.tbm.domain.repository.FavoritesRepository

class SetFavoriteUseCase(
    private val favoritesRepository: FavoritesRepository
) {
    suspend operator fun invoke(stationId: String, isFavorite: Boolean) {
        favoritesRepository.setFavorite(stationId = stationId, isFavorite = isFavorite)
    }
}
