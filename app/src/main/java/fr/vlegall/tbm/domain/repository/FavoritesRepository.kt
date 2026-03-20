package fr.vlegall.tbm.domain.repository

import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    val favoriteIds: Flow<Set<String>>

    suspend fun toggleFavorite(stationId: String)

    suspend fun setFavorite(stationId: String, isFavorite: Boolean)
}
