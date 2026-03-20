package fr.vlegall.tbm.ui.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.vlegall.tbm.R
import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.domain.model.UserLocation
import fr.vlegall.tbm.domain.usecase.ClearStationListCacheUseCase
import fr.vlegall.tbm.domain.usecase.FetchCurrentLocationUseCase
import fr.vlegall.tbm.domain.usecase.GetAllStationsUseCase
import fr.vlegall.tbm.domain.usecase.GetDashboardStatsUseCase
import fr.vlegall.tbm.domain.usecase.GetStationDistanceUseCase
import fr.vlegall.tbm.domain.usecase.GetStationsByDistancePageUseCase
import fr.vlegall.tbm.domain.usecase.GetStationsPageUseCase
import fr.vlegall.tbm.domain.usecase.ObserveFavoriteIdsUseCase
import fr.vlegall.tbm.domain.usecase.ToggleFavoriteUseCase
import fr.vlegall.tbm.ui.common.UiText
import fr.vlegall.tbm.ui.map.MapUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class HomeViewModel(
    private val getStationsPage: GetStationsPageUseCase,
    private val getStationsByDistancePage: GetStationsByDistancePageUseCase,
    private val getAllStations: GetAllStationsUseCase,
    private val clearStationListCache: ClearStationListCacheUseCase,
    private val getDashboardStats: GetDashboardStatsUseCase,
    private val fetchCurrentLocation: FetchCurrentLocationUseCase,
    private val getStationDistance: GetStationDistanceUseCase,
    private val observeFavoriteIds: ObserveFavoriteIdsUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val sortOptions = listOf(
        SortOption(R.string.sort_default, null),
        SortOption(R.string.sort_name_asc, "nom"),
        SortOption(R.string.sort_bikes_desc, "-nbvelos"),
        SortOption(R.string.sort_places_desc, "-nbplaces")
    )

    private val query = MutableStateFlow(savedStateHandle[KEY_QUERY] ?: "")
    private val selectedSort = MutableStateFlow<String?>(savedStateHandle[KEY_SORT])
    private val userLocation = MutableStateFlow<UserLocation?>(null)
    private val sortByDistance = MutableStateFlow(false)

    private val _dashboardState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val dashboardState: StateFlow<DashboardUiState> = _dashboardState.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    private val _mapUiState = MutableStateFlow<MapUiState>(MapUiState.Loading())
    val mapUiState: StateFlow<MapUiState> = _mapUiState.asStateFlow()

    private val _uiState = MutableStateFlow<HomeUiState>(
        HomeUiState.Loading(
            query = query.value,
            selectedSort = selectedSort.value,
            sortOptions = sortOptions
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var stations = emptyList<Station>()
    private var mapStations = emptyList<Station>()
    private var start = 0
    private var endReached = false
    private var isLoadingMore = false
    private var isRefreshing = false
    private var activeLoad: Job? = null
    private var activeMapLoad: Job? = null
    private var mapRequested = false
    private var mapNeedsRefresh = false

    init {
        observeFilters()
        observeFavorites()
        loadDashboard()
        loadInitial()
    }

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.SearchChanged -> {
                query.value = event.query
                savedStateHandle[KEY_QUERY] = event.query
                syncControlsState()
            }

            is HomeUiEvent.SortSelected -> {
                selectedSort.value = event.sort
                savedStateHandle[KEY_SORT] = event.sort
                syncControlsState()
            }

            is HomeUiEvent.ToggleFavorite -> {
                viewModelScope.launch {
                    toggleFavorite(event.stationId)
                }
            }

            HomeUiEvent.ToggleNearMe -> {
                toggleNearMe()
            }

            HomeUiEvent.RequestCurrentLocation -> requestCurrentLocation()
            HomeUiEvent.Refresh -> refresh()
            HomeUiEvent.Retry -> retry()
            HomeUiEvent.LoadNextPage -> loadNextPage()
        }
    }

    private fun observeFilters() {
        var previousQuery = query.value

        viewModelScope.launch {
            combine(query, selectedSort) { q, s -> q to s }
                .drop(1)
                .debounce(350)
                .collect { (newQuery, _) ->
                    val queryChanged = newQuery != previousQuery
                    previousQuery = newQuery
                    clearStationListCache()
                    resetListState()

                    if (queryChanged) {
                        if (mapRequested) {
                            loadMapStations(forceRefresh = true)
                        } else {
                            mapNeedsRefresh = true
                        }
                    }

                    loadNextPage(forceRefresh = true)
                }
        }
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            observeFavoriteIds().collect { favorites ->
                _favoriteIds.value = favorites
            }
        }
    }

    private fun loadDashboard(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _dashboardState.value = DashboardUiState.Loading
            _dashboardState.value = try {
                DashboardUiState.Success(getDashboardStats(forceRefresh))
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                DashboardUiState.Error(exception.toUiText(R.string.error_dashboard))
            }
        }
    }

    private fun loadInitial() {
        if (stations.isNotEmpty()) return
        loadNextPage()
    }

    private fun refresh() {
        if (isRefreshing) return

        isRefreshing = true
        clearStationListCache()
        resetListState()
        pushState()
        loadDashboard(forceRefresh = true)
        if (mapRequested) {
            loadMapStations(forceRefresh = true)
        } else {
            mapNeedsRefresh = true
        }
        loadNextPage(forceRefresh = true)
    }

    private fun retry() {
        if (stations.isEmpty()) {
            resetListState()
            loadNextPage(forceRefresh = true)
        } else {
            loadNextPage()
        }
    }

    private fun requestCurrentLocation() {
        refreshCurrentLocation(enableNearMe = true)
    }

    fun requestMapLocation() {
        refreshCurrentLocation(enableNearMe = false)
    }

    fun ensureMapLoaded() {
        if (!mapRequested) {
            loadMapStations(forceRefresh = mapNeedsRefresh)
            return
        }
        if (!mapNeedsRefresh) return
        loadMapStations(forceRefresh = true)
    }

    private fun refreshCurrentLocation(enableNearMe: Boolean) {
        viewModelScope.launch {
            val previousLocation = userLocation.value
            val wasNearMeEnabled = sortByDistance.value && previousLocation != null
            val location = fetchCurrentLocation()

            if (location != null) {
                userLocation.value = location
                if (enableNearMe) {
                    sortByDistance.value = true
                }
            }

            val isNearMeEnabled = sortByDistance.value && userLocation.value != null
            val shouldReloadList = isNearMeEnabled &&
                (!wasNearMeEnabled || previousLocation != userLocation.value)

            if (shouldReloadList) {
                resetListState()
                loadNextPage(forceRefresh = true)
            } else {
                pushState()
            }

            syncMapState()
        }
    }

    fun distanceKm(station: Station, location: UserLocation): Float? {
        return getStationDistance(station, location)
    }

    fun retryMap() {
        loadMapStations(forceRefresh = true)
    }

    private fun toggleNearMe() {
        if (!sortByDistance.value && userLocation.value == null) return

        sortByDistance.value = !sortByDistance.value
        clearStationListCache()
        resetListState()
        loadNextPage(forceRefresh = true)
    }

    private fun loadNextPage(forceRefresh: Boolean = false) {
        if (isLoadingMore) return
        if (!forceRefresh && endReached) return

        activeLoad?.cancel()
        activeLoad = viewModelScope.launch {
            val initialLoading = stations.isEmpty() && !isRefreshing
            val currentLocation = userLocation.value
            val nearMeEnabled = sortByDistance.value && currentLocation != null

            isLoadingMore = !initialLoading
            pushState(initialLoading = initialLoading)

            var error: UiText? = null

            try {
                val page = if (nearMeEnabled) {
                    getStationsByDistancePage(
                        rows = PAGE_SIZE,
                        start = start,
                        query = query.value,
                        userLocation = requireNotNull(currentLocation),
                        forceRefresh = forceRefresh
                    )
                } else {
                    getStationsPage(
                        rows = PAGE_SIZE,
                        start = start,
                        query = query.value,
                        sort = selectedSort.value,
                        forceRefresh = forceRefresh
                    )
                }

                stations = if (start == 0) {
                    page
                } else {
                    (stations + page).distinctBy { it.stableId }
                }

                endReached = page.size < PAGE_SIZE
                start = if (endReached) start else start + PAGE_SIZE
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                error = exception.toUiText(R.string.error_network)
            } finally {
                isLoadingMore = false
                isRefreshing = false
                pushState(errorMessage = error)
            }
        }
    }

    private fun pushState(errorMessage: UiText? = null, initialLoading: Boolean = false) {
        val currentLocation = userLocation.value
        val nearMeEnabled = sortByDistance.value && currentLocation != null

        _uiState.value = when {
            initialLoading -> HomeUiState.Loading(
                query = query.value,
                selectedSort = selectedSort.value,
                sortOptions = sortOptions,
                isRefreshing = isRefreshing,
                sortByDistance = nearMeEnabled,
                userLocation = currentLocation
            )

            errorMessage != null && stations.isEmpty() -> HomeUiState.Error(
                message = errorMessage,
                query = query.value,
                selectedSort = selectedSort.value,
                sortOptions = sortOptions,
                isRefreshing = isRefreshing,
                sortByDistance = nearMeEnabled,
                userLocation = currentLocation
            )

            stations.isEmpty() -> HomeUiState.Empty(
                message = UiText.StringResource(R.string.home_empty_message),
                query = query.value,
                selectedSort = selectedSort.value,
                sortOptions = sortOptions,
                isRefreshing = isRefreshing,
                sortByDistance = nearMeEnabled,
                userLocation = currentLocation
            )

            else -> HomeUiState.Success(
                stations = stations,
                isLoadingMore = isLoadingMore,
                endReached = endReached,
                inlineError = errorMessage,
                query = query.value,
                selectedSort = selectedSort.value,
                sortOptions = sortOptions,
                isRefreshing = isRefreshing,
                sortByDistance = nearMeEnabled,
                userLocation = currentLocation
            )
        }
    }

    private fun loadMapStations(forceRefresh: Boolean = false) {
        mapRequested = true
        mapNeedsRefresh = false
        activeMapLoad?.cancel()
        activeMapLoad = viewModelScope.launch {
            _mapUiState.value = MapUiState.Loading(
                stations = mapStations,
                userLocation = userLocation.value
            )

            _mapUiState.value = try {
                mapStations = getAllStations(
                    query = query.value,
                    sort = null,
                    forceRefresh = forceRefresh
                )
                MapUiState.Success(
                    stations = mapStations,
                    userLocation = userLocation.value
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                MapUiState.Error(
                    message = exception.toUiText(R.string.error_map),
                    stations = mapStations,
                    userLocation = userLocation.value
                )
            }
        }
    }

    private fun resetListState() {
        start = 0
        endReached = false
        isLoadingMore = false
        stations = emptyList()
    }

    private fun syncMapState() {
        _mapUiState.value = when (val currentState = _mapUiState.value) {
            is MapUiState.Loading -> currentState.copy(userLocation = userLocation.value)
            is MapUiState.Success -> currentState.copy(userLocation = userLocation.value)
            is MapUiState.Error -> currentState.copy(userLocation = userLocation.value)
        }
    }

    private fun syncControlsState() {
        _uiState.value = when (val currentState = _uiState.value) {
            is HomeUiState.Loading -> currentState.copy(
                query = query.value,
                selectedSort = selectedSort.value,
                sortOptions = sortOptions,
                sortByDistance = sortByDistance.value && userLocation.value != null,
                userLocation = userLocation.value
            )

            is HomeUiState.Success -> currentState.copy(
                query = query.value,
                selectedSort = selectedSort.value,
                sortOptions = sortOptions,
                sortByDistance = sortByDistance.value && userLocation.value != null,
                userLocation = userLocation.value
            )

            is HomeUiState.Empty -> currentState.copy(
                query = query.value,
                selectedSort = selectedSort.value,
                sortOptions = sortOptions,
                sortByDistance = sortByDistance.value && userLocation.value != null,
                userLocation = userLocation.value
            )

            is HomeUiState.Error -> currentState.copy(
                query = query.value,
                selectedSort = selectedSort.value,
                sortOptions = sortOptions,
                sortByDistance = sortByDistance.value && userLocation.value != null,
                userLocation = userLocation.value
            )
        }
    }

    companion object {
        private const val PAGE_SIZE = 10
        private const val KEY_QUERY = "home_query"
        private const val KEY_SORT = "home_sort"

        fun factory(
            getStationsPage: GetStationsPageUseCase,
            getStationsByDistancePage: GetStationsByDistancePageUseCase,
            getAllStations: GetAllStationsUseCase,
            clearStationListCache: ClearStationListCacheUseCase,
            getDashboardStats: GetDashboardStatsUseCase,
            fetchCurrentLocation: FetchCurrentLocationUseCase,
            getStationDistance: GetStationDistanceUseCase,
            observeFavoriteIds: ObserveFavoriteIdsUseCase,
            toggleFavorite: ToggleFavoriteUseCase
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                HomeViewModel(
                    getStationsPage = getStationsPage,
                    getStationsByDistancePage = getStationsByDistancePage,
                    getAllStations = getAllStations,
                    clearStationListCache = clearStationListCache,
                    getDashboardStats = getDashboardStats,
                    fetchCurrentLocation = fetchCurrentLocation,
                    getStationDistance = getStationDistance,
                    observeFavoriteIds = observeFavoriteIds,
                    toggleFavorite = toggleFavorite,
                    savedStateHandle = createSavedStateHandle()
                )
            }
        }
    }

    private fun Exception.toUiText(defaultResId: Int): UiText {
        return localizedMessage
            ?.takeIf { it.isNotBlank() }
            ?.let(UiText::DynamicString)
            ?: UiText.StringResource(defaultResId)
    }
}
