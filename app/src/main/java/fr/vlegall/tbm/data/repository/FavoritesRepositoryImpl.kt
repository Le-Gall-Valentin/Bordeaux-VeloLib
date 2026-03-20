package fr.vlegall.tbm.data.repository

import fr.vlegall.tbm.data.local.FavoritesDataStore
import fr.vlegall.tbm.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow

class FavoritesRepositoryImpl(
    private val favoritesDataStore: FavoritesDataStore
) : FavoritesRepository {

    override val favoriteIds: Flow<Set<String>> = favoritesDataStore.favoriteIdsFlow

    override suspend fun toggleFavorite(stationId: String) {
        favoritesDataStore.toggleFavorite(stationId)
    }

    override suspend fun setFavorite(stationId: String, isFavorite: Boolean) {
        favoritesDataStore.setFavorite(stationId, isFavorite)
    }
}
