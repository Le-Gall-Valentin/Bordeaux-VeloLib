package fr.vlegall.tbm.domain.usecase

import fr.vlegall.tbm.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow

class ObserveFavoriteIdsUseCase(
    private val favoritesRepository: FavoritesRepository
) {
    operator fun invoke(): Flow<Set<String>> = favoritesRepository.favoriteIds
}
