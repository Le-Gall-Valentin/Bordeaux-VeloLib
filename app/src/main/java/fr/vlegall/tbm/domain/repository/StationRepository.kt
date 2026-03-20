package fr.vlegall.tbm.domain.repository

import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.domain.model.UserLocation

interface StationRepository {
    suspend fun getStations(
        rows: Int,
        start: Int,
        query: String?,
        sort: String?,
        forceRefresh: Boolean = false
    ): List<Station>

    suspend fun getStationsByDistance(
        rows: Int,
        start: Int,
        query: String?,
        userLocation: UserLocation,
        forceRefresh: Boolean = false
    ): List<Station>

    suspend fun getAllStations(
        query: String?,
        sort: String?,
        forceRefresh: Boolean = false
    ): List<Station>

    suspend fun getStationDetail(stationId: String, forceRefresh: Boolean = false): Station?

    fun clearListCache()
}
