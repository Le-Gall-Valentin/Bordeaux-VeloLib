package fr.vlegall.tbm.domain.usecase

import fr.vlegall.tbm.domain.model.DashboardStats

class GetDashboardStatsUseCase(
    private val getAllStations: GetAllStationsUseCase
) {
    private var cachedStats: DashboardStats? = null
    private var cachedAtMillis: Long = 0L

    suspend operator fun invoke(forceRefresh: Boolean = false): DashboardStats {
        val now = System.currentTimeMillis()
        if (!forceRefresh && cachedStats != null && (now - cachedAtMillis) < CACHE_TTL_MS) {
            return requireNotNull(cachedStats)
        }

        val stations = getAllStations(
            query = null,
            sort = null,
            forceRefresh = forceRefresh
        )

        var totalStations = 0
        var totalBikes = 0
        var totalFreePlaces = 0
        var activeStations = 0
        var unavailableStations = 0

        totalStations = stations.size
        stations.forEach { station ->
            totalBikes += station.nbVelos
            totalFreePlaces += station.nbPlaces
            if (station.etat.equals(CONNECTED_STATE, ignoreCase = true)) {
                activeStations += 1
            } else {
                unavailableStations += 1
            }
        }

        val stats = DashboardStats(
            totalStations = totalStations,
            totalBikes = totalBikes,
            totalFreePlaces = totalFreePlaces,
            activeStations = activeStations,
            unavailableStations = unavailableStations
        )
        cachedStats = stats
        cachedAtMillis = now
        return stats
    }

    private companion object {
        private const val CACHE_TTL_MS = 5 * 60 * 1000L
        private const val CONNECTED_STATE = "CONNECTEE"
    }
}
