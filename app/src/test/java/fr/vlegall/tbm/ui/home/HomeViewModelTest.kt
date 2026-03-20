package fr.vlegall.tbm.ui.home

import androidx.lifecycle.SavedStateHandle
import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.domain.model.UserLocation
import fr.vlegall.tbm.domain.repository.FavoritesRepository
import fr.vlegall.tbm.domain.repository.LocationRepository
import fr.vlegall.tbm.domain.repository.StationRepository
import fr.vlegall.tbm.domain.usecase.ClearStationListCacheUseCase
import fr.vlegall.tbm.domain.usecase.FetchCurrentLocationUseCase
import fr.vlegall.tbm.domain.usecase.GetAllStationsUseCase
import fr.vlegall.tbm.domain.usecase.GetDashboardStatsUseCase
import fr.vlegall.tbm.domain.usecase.GetStationDistanceUseCase
import fr.vlegall.tbm.domain.usecase.GetStationsByDistancePageUseCase
import fr.vlegall.tbm.domain.usecase.GetStationsPageUseCase
import fr.vlegall.tbm.domain.usecase.ObserveFavoriteIdsUseCase
import fr.vlegall.tbm.domain.usecase.ToggleFavoriteUseCase
import fr.vlegall.tbm.test.MainDispatcherRule
import fr.vlegall.tbm.ui.map.MapUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `map data stays lazy until screen requests it`() = runTest(mainDispatcherRule.dispatcher) {
        val stationRepository = FakeStationRepository(
            regularPages = mapOf(0 to listOf(station("regular-1"))),
            allStations = listOf(station("map-1"))
        )
        val viewModel = createViewModel(
            stationRepository = stationRepository,
            locationRepository = FakeLocationRepository()
        )

        advanceUntilIdle()

        assertTrue(viewModel.mapUiState.value is MapUiState.Loading)
        assertEquals(listOf("regular-1"), (viewModel.uiState.value as HomeUiState.Success).stations.map { it.recordId })

        viewModel.ensureMapLoaded()
        advanceUntilIdle()

        val mapState = viewModel.mapUiState.value as MapUiState.Success
        assertEquals(listOf("map-1"), mapState.stations.map { it.recordId })
    }

    @Test
    fun `request current location reloads the list with server side distance sorting`() = runTest(mainDispatcherRule.dispatcher) {
        val userLocation = UserLocation(latitude = 44.8378, longitude = -0.5792)
        val stationRepository = FakeStationRepository(
            regularPages = mapOf(0 to listOf(station("regular-a"), station("regular-b"))),
            nearbyPages = mapOf(0 to listOf(station("near-1"), station("near-2"))),
            allStations = listOf(station("dashboard"))
        )
        val viewModel = createViewModel(
            stationRepository = stationRepository,
            locationRepository = FakeLocationRepository(userLocation)
        )

        advanceUntilIdle()
        viewModel.onEvent(HomeUiEvent.RequestCurrentLocation)
        advanceUntilIdle()

        val state = viewModel.uiState.value as HomeUiState.Success
        assertTrue(state.sortByDistance)
        assertEquals(userLocation, state.userLocation)
        assertEquals(listOf("near-1", "near-2"), state.stations.map { it.recordId })
        assertEquals(1, stationRepository.nearbyRequests.size)
        assertEquals("", stationRepository.nearbyRequests.single().query)
    }

    @Test
    fun `map location request updates location without enabling near me sorting`() = runTest(mainDispatcherRule.dispatcher) {
        val userLocation = UserLocation(latitude = 44.8378, longitude = -0.5792)
        val stationRepository = FakeStationRepository(
            regularPages = mapOf(0 to listOf(station("regular-1"))),
            allStations = listOf(station("dashboard"))
        )
        val viewModel = createViewModel(
            stationRepository = stationRepository,
            locationRepository = FakeLocationRepository(userLocation)
        )

        advanceUntilIdle()
        viewModel.requestMapLocation()
        advanceUntilIdle()

        val state = viewModel.uiState.value as HomeUiState.Success
        assertFalse(state.sortByDistance)
        assertEquals(userLocation, state.userLocation)
        assertTrue(stationRepository.nearbyRequests.isEmpty())

        val mapState = viewModel.mapUiState.value as MapUiState.Loading
        assertEquals(userLocation, mapState.userLocation)
    }

    private fun createViewModel(
        stationRepository: FakeStationRepository,
        locationRepository: FakeLocationRepository
    ): HomeViewModel {
        val getAllStations = GetAllStationsUseCase(stationRepository)
        val favoritesRepository = FakeFavoritesRepository()

        return HomeViewModel(
            getStationsPage = GetStationsPageUseCase(stationRepository),
            getStationsByDistancePage = GetStationsByDistancePageUseCase(stationRepository),
            getAllStations = getAllStations,
            clearStationListCache = ClearStationListCacheUseCase(stationRepository),
            getDashboardStats = GetDashboardStatsUseCase(getAllStations),
            fetchCurrentLocation = FetchCurrentLocationUseCase(locationRepository),
            getStationDistance = GetStationDistanceUseCase(locationRepository),
            observeFavoriteIds = ObserveFavoriteIdsUseCase(favoritesRepository),
            toggleFavorite = ToggleFavoriteUseCase(favoritesRepository),
            savedStateHandle = SavedStateHandle()
        )
    }

    private class FakeStationRepository(
        private val regularPages: Map<Int, List<Station>> = emptyMap(),
        private val nearbyPages: Map<Int, List<Station>> = emptyMap(),
        private val allStations: List<Station> = emptyList()
    ) : StationRepository {
        val nearbyRequests = mutableListOf<NearbyRequest>()

        override suspend fun getStations(
            rows: Int,
            start: Int,
            query: String?,
            sort: String?,
            forceRefresh: Boolean
        ): List<Station> = regularPages[start].orEmpty()

        override suspend fun getStationsByDistance(
            rows: Int,
            start: Int,
            query: String?,
            userLocation: UserLocation,
            forceRefresh: Boolean
        ): List<Station> {
            nearbyRequests += NearbyRequest(start = start, query = query, userLocation = userLocation)
            return nearbyPages[start].orEmpty()
        }

        override suspend fun getAllStations(
            query: String?,
            sort: String?,
            forceRefresh: Boolean
        ): List<Station> = allStations

        override suspend fun getStationDetail(recordId: String, forceRefresh: Boolean): Station? = null

        override fun clearListCache() = Unit
    }

    private class FakeLocationRepository(
        private val currentLocation: UserLocation? = null
    ) : LocationRepository {
        override suspend fun getCurrentLocation(): UserLocation? = currentLocation

        override fun distanceKm(station: Station, userLocation: UserLocation): Float? = 1f
    }

    private class FakeFavoritesRepository : FavoritesRepository {
        private val state = MutableStateFlow(emptySet<String>())

        override val favoriteIds: Flow<Set<String>> = state

        override suspend fun toggleFavorite(recordId: String) {
            state.value = state.value.toMutableSet().apply {
                if (!add(recordId)) {
                    remove(recordId)
                }
            }
        }

        override suspend fun setFavorite(recordId: String, isFavorite: Boolean) {
            state.value = state.value.toMutableSet().apply {
                if (isFavorite) add(recordId) else remove(recordId)
            }
        }
    }

    private data class NearbyRequest(
        val start: Int,
        val query: String?,
        val userLocation: UserLocation
    )

    private fun station(recordId: String) = Station(
        recordId = recordId,
        datasetId = null,
        recordTimestamp = null,
        nom = "Station $recordId",
        etat = "CONNECTEE",
        nbVelos = 2,
        nbPlaces = 8,
        commune = "Bordeaux",
        insee = "33063",
        codeCommune = "33063",
        ident = null,
        gid = null,
        type = "VLS",
        nbClassiq = null,
        nbElec = 1,
        cdate = null,
        mdate = null,
        geoPoint2d = listOf(44.84, -0.58),
        geometryCoordinates = listOf(-0.58, 44.84)
    )
}
