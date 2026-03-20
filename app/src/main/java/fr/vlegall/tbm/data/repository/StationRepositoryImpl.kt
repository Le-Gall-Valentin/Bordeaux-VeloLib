package fr.vlegall.tbm.data.repository

import fr.vlegall.tbm.data.remote.api.VeloApi
import fr.vlegall.tbm.data.remote.model.ExploreRecordDto
import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.domain.model.UserLocation
import fr.vlegall.tbm.domain.repository.StationRepository
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CompletableDeferred

class StationRepositoryImpl(
    private val api: VeloApi
) : StationRepository {

    private val pageCache = ConcurrentHashMap<PageKey, List<Station>>()
    private val distancePageCache = ConcurrentHashMap<DistancePageKey, List<Station>>()
    private val fullCache = ConcurrentHashMap<FullKey, List<Station>>()
    private val detailCache = ConcurrentHashMap<String, Station>()
    private val fullRequests = ConcurrentHashMap<FullKey, CompletableDeferred<List<Station>>>()

    override suspend fun getStations(
        rows: Int,
        start: Int,
        query: String?,
        sort: String?,
        forceRefresh: Boolean
    ): List<Station> {
        val normalizedQuery = query.normalized()
        val key = PageKey(rows = rows, start = start, query = normalizedQuery, sort = sort)

        if (!forceRefresh) {
            pageCache[key]?.let { return it }
            fullCache[FullKey(query = normalizedQuery, sort = sort)]
                ?.slice(start = start, size = rows)
                ?.let { cachedSlice ->
                    pageCache[key] = cachedSlice
                    return cachedSlice
                }
            fullRequests[FullKey(query = normalizedQuery, sort = sort)]
                ?.let { inFlightRequest ->
                    val cachedSlice = inFlightRequest.await().slice(start = start, size = rows).orEmpty()
                    pageCache[key] = cachedSlice
                    return cachedSlice
                }
        }

        val stations = api.getStations(
            limit = rows,
            offset = start,
            where = normalizedQuery?.toSearchWhereClause(),
            orderBy = sort.toOrderBy()
        )
            .results
            .map { it.toDomain() }

        pageCache[key] = stations
        cacheStations(stations)
        return stations
    }

    override suspend fun getStationsByDistance(
        rows: Int,
        start: Int,
        query: String?,
        userLocation: UserLocation,
        forceRefresh: Boolean
    ): List<Station> {
        val normalizedQuery = query.normalized()
        val key = DistancePageKey(
            rows = rows,
            start = start,
            query = normalizedQuery,
            latitude = userLocation.latitude,
            longitude = userLocation.longitude
        )

        if (!forceRefresh) {
            distancePageCache[key]?.let { return it }
        }

        val stations = api.getStationsByDistance(
            rows = rows,
            start = start,
            query = normalizedQuery,
            orderBy = userLocation.toDistanceOrderBy()
        )
            .map { it.toDomain() }

        distancePageCache[key] = stations
        cacheStations(stations)
        return stations
    }

    override suspend fun getAllStations(
        query: String?,
        sort: String?,
        forceRefresh: Boolean
    ): List<Station> {
        val normalizedQuery = query.normalized()
        val key = FullKey(query = normalizedQuery, sort = sort)

        if (!forceRefresh) {
            fullCache[key]?.let { return it }
            fullRequests[key]?.let { return it.await() }
        } else {
            fullCache.remove(key)
        }

        val deferred = CompletableDeferred<List<Station>>()
        val inFlight = fullRequests.putIfAbsent(key, deferred)
        if (inFlight != null) {
            return inFlight.await()
        }

        try {
            val stations = fetchAllStations(
                query = normalizedQuery,
                sort = sort,
                forceRefresh = forceRefresh
            )
            fullCache[key] = stations
            cacheStations(stations)
            deferred.complete(stations)
            return stations
        } catch (exception: Exception) {
            deferred.completeExceptionally(exception)
            throw exception
        } finally {
            fullRequests.remove(key, deferred)
        }
    }

    override suspend fun getStationDetail(stationId: String, forceRefresh: Boolean): Station? {
        if (!forceRefresh) {
            detailCache[stationId]?.let { return it }
        }

        val refine = stationId.toIntOrNull()?.let { stationIdent ->
            "ident:$stationIdent"
        } ?: "recordid:$stationId"

        val station = api.getStations(
            limit = 1,
            refine = refine
        )
            .results
            .firstOrNull()
            ?.toDomain()

        if (station != null) {
            cacheStation(station)
        }

        return station
    }

    override fun clearListCache() {
        pageCache.clear()
        distancePageCache.clear()
    }

    private fun ExploreRecordDto.toDomain(): Station {
        return Station(
            recordId = recordid,
            datasetId = DATASET_ID,
            recordTimestamp = null,
            nom = nom.orEmpty(),
            etat = etat.orEmpty(),
            nbVelos = nbvelos ?: 0,
            nbPlaces = nbplaces ?: 0,
            commune = commune,
            insee = insee,
            codeCommune = code_commune,
            ident = ident,
            gid = gid,
            type = type,
            nbClassiq = nbclassiq,
            nbElec = nbelec,
            cdate = cdate,
            mdate = mdate,
            geoPoint2d = geo_point_2d.toDomain(),
            geometryCoordinates = geo_shape?.geometry?.coordinates
        )
    }

    private suspend fun fetchAllStations(
        query: String?,
        sort: String?,
        forceRefresh: Boolean
    ): List<Station> {
        val stations = mutableListOf<Station>()
        var start = 0

        while (true) {
            val pageKey = PageKey(rows = FULL_PAGE_SIZE, start = start, query = query, sort = sort)
            val page = if (!forceRefresh) {
                pageCache[pageKey]
            } else {
                null
            } ?: api.getStations(
                limit = FULL_PAGE_SIZE,
                offset = start,
                where = query?.toSearchWhereClause(),
                orderBy = sort.toOrderBy()
            )
                .results
                .map { it.toDomain() }
                .also { fetchedPage ->
                    pageCache[pageKey] = fetchedPage
                }

            if (page.isEmpty()) break

            stations += page
            if (page.size < FULL_PAGE_SIZE) break

            start += FULL_PAGE_SIZE
        }

        if (forceRefresh) {
            pageCache.entries.removeIf { entry ->
                entry.key.query == query && entry.key.sort == sort
            }
        }

        return stations.distinctBy { it.stableId }
    }

    private fun cacheStations(stations: List<Station>) {
        stations.forEach { station ->
            cacheStation(station)
        }
    }

    private fun cacheStation(station: Station) {
        detailCache[station.recordId] = station
        detailCache[station.stableId] = station
    }

    private fun List<Station>.slice(start: Int, size: Int): List<Station>? {
        if (start > this.lastIndex) return emptyList()
        val endExclusive = (start + size).coerceAtMost(this.size)
        return subList(start, endExclusive)
    }

    private fun String?.normalized(): String? {
        return this?.trim()?.takeIf { it.isNotEmpty() }
    }

    private fun String.toSearchWhereClause(): String {
        return "search(\"${escapeOdsString()}\")"
    }

    private fun String?.toOrderBy(): String {
        val primaryOrder = when (this) {
            null -> "ident asc"
            "nom" -> "nom asc"
            "-nbvelos" -> "nbvelos desc"
            "-nbplaces" -> "nbplaces desc"
            else -> this
        }
        return if (primaryOrder.contains("ident")) {
            primaryOrder
        } else {
            "$primaryOrder, ident asc"
        }
    }

    private fun UserLocation.toDistanceOrderBy(): String {
        return "distance(geo_point_2d, geom'POINT($longitude $latitude)') asc, ident asc"
    }

    private fun String.escapeOdsString(): String {
        return replace("\\", "\\\\").replace("\"", "\\\"")
    }

    private fun fr.vlegall.tbm.data.remote.model.ExploreGeoPointDto?.toDomain(): List<Double>? {
        val latitude = this?.lat
        val longitude = this?.lon

        return if (latitude != null && longitude != null) {
            listOf(latitude, longitude)
        } else {
            null
        }
    }

    private suspend fun VeloApi.getStationsByDistance(
        rows: Int,
        start: Int,
        query: String?,
        orderBy: String
    ): List<ExploreRecordDto> {
        return getStations(
            limit = rows,
            offset = start,
            where = query?.toSearchWhereClause(),
            orderBy = orderBy
        ).results
    }

    private data class PageKey(
        val rows: Int,
        val start: Int,
        val query: String?,
        val sort: String?
    )

    private data class DistancePageKey(
        val rows: Int,
        val start: Int,
        val query: String?,
        val latitude: Double,
        val longitude: Double
    )

    private data class FullKey(
        val query: String?,
        val sort: String?
    )

    private companion object {
        private const val DATASET_ID = "ci_vcub_p"
        private const val FULL_PAGE_SIZE = 100
    }
}
