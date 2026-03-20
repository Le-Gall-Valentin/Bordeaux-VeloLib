package fr.vlegall.tbm.domain.usecase

import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.domain.repository.StationRepository
import fr.vlegall.tbm.domain.model.UserLocation
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetAllStationsUseCaseTest {

    @Test
    fun `delegates full station loading to repository`() = runTest {
        val expected = listOf(
            station(recordId = "1"),
            station(recordId = "2")
        )
        val repository = FakeStationRepository(
            allStations = expected
        )

        val result = GetAllStationsUseCase(repository)(
            query = "Meriadeck",
            sort = "nom",
            forceRefresh = true
        )

        assertEquals(expected, result)
        assertEquals("Meriadeck", repository.lastAllQuery)
        assertEquals("nom", repository.lastAllSort)
        assertEquals(true, repository.lastForceRefresh)
    }

    private class FakeStationRepository(
        private val allStations: List<Station>
    ) : StationRepository {
        var lastAllQuery: String? = null
        var lastAllSort: String? = null
        var lastForceRefresh: Boolean = false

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
            lastAllQuery = query
            lastAllSort = sort
            lastForceRefresh = forceRefresh
            return allStations
        }

        override suspend fun getStationDetail(recordId: String, forceRefresh: Boolean): Station? = null

        override fun clearListCache() = Unit
    }

    private fun station(recordId: String) = Station(
        recordId = recordId,
        datasetId = null,
        recordTimestamp = null,
        nom = "Station $recordId",
        etat = "CONNECTEE",
        nbVelos = 3,
        nbPlaces = 4,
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
        geoPoint2d = listOf(44.0, -0.5),
        geometryCoordinates = null
    )
}
