package fr.vlegall.tbm.domain.usecase

import fr.vlegall.tbm.domain.model.DashboardStats
import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.domain.model.UserLocation
import fr.vlegall.tbm.domain.repository.StationRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetDashboardStatsUseCaseTest {

    @Test
    fun `aggregates station metrics across pages`() = runTest {
        val stations = (1..100).map { index ->
            station(
                recordId = index.toString(),
                nbVelos = 1,
                nbPlaces = 2,
                etat = if (index <= 60) "CONNECTEE" else "HORS SERVICE"
            )
        } + station(recordId = "101", nbVelos = 4, nbPlaces = 6, etat = "connectee")
        val repository = FakeStationRepository(stations)

        val result = GetDashboardStatsUseCase(GetAllStationsUseCase(repository)).invoke(forceRefresh = true)

        assertEquals(
            DashboardStats(
                totalStations = 101,
                totalBikes = 104,
                totalFreePlaces = 206,
                activeStations = 61,
                unavailableStations = 40
            ),
            result
        )
    }

    @Test
    fun `reuses cached dashboard stats when refresh is not forced`() = runTest {
        val repository = FakeStationRepository(
            listOf(station(recordId = "1", nbVelos = 1, nbPlaces = 2, etat = "CONNECTEE"))
        )
        val useCase = GetDashboardStatsUseCase(GetAllStationsUseCase(repository))

        val first = useCase()
        val second = useCase()

        assertEquals(first, second)
        assertEquals(1, repository.allStationsCalls)
    }

    private class FakeStationRepository(
        private val stations: List<Station>
    ) : StationRepository {
        var allStationsCalls = 0

        override suspend fun getStations(
            rows: Int,
            start: Int,
            query: String?,
            sort: String?,
            forceRefresh: Boolean
        ): List<Station> = emptyList()

        override suspend fun getStationsByDistance(
            rows: Int,
            start: Int,
            query: String?,
            userLocation: UserLocation,
            forceRefresh: Boolean
        ): List<Station> = emptyList()

        override suspend fun getAllStations(
            query: String?,
            sort: String?,
            forceRefresh: Boolean
        ): List<Station> {
            allStationsCalls += 1
            return stations
        }

        override suspend fun getStationDetail(recordId: String, forceRefresh: Boolean): Station? = null

        override fun clearListCache() = Unit
    }

    private fun station(
        recordId: String,
        nbVelos: Int,
        nbPlaces: Int,
        etat: String
    ) = Station(
        recordId = recordId,
        datasetId = null,
        recordTimestamp = null,
        nom = "Station $recordId",
        etat = etat,
        nbVelos = nbVelos,
        nbPlaces = nbPlaces,
        commune = null,
        insee = null,
        codeCommune = null,
        ident = null,
        gid = null,
        type = null,
        nbClassiq = null,
        nbElec = null,
        cdate = null,
        mdate = null,
        geoPoint2d = null,
        geometryCoordinates = null
    )
}
