package fr.vlegall.tbm.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.favoritesDataStore: DataStore<Preferences> by preferencesDataStore(name = "favorites")

class FavoritesDataStore(private val context: Context) {
    private val favoriteIdsKey = stringSetPreferencesKey("favorite_station_ids")

    val favoriteIdsFlow: Flow<Set<String>> = context.favoritesDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[favoriteIdsKey] ?: emptySet()
        }

    suspend fun setFavorite(stationId: String, isFavorite: Boolean) {
        context.favoritesDataStore.edit { preferences ->
            val current = preferences[favoriteIdsKey]?.toMutableSet() ?: mutableSetOf()
            if (isFavorite) current.add(stationId) else current.remove(stationId)
            preferences[favoriteIdsKey] = current
        }
    }

    suspend fun toggleFavorite(stationId: String) {
        context.favoritesDataStore.edit { preferences ->
            val current = preferences[favoriteIdsKey]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(stationId)) {
                current.remove(stationId)
            } else {
                current.add(stationId)
            }
            preferences[favoriteIdsKey] = current
        }
    }
}
