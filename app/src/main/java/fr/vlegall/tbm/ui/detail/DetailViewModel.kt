package fr.vlegall.tbm.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.vlegall.tbm.R
import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.domain.usecase.GetStationDetailUseCase
import fr.vlegall.tbm.domain.usecase.ObserveFavoriteIdsUseCase
import fr.vlegall.tbm.domain.usecase.SetFavoriteUseCase
import fr.vlegall.tbm.ui.common.UiText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailViewModel(
    private val getStationDetail: GetStationDetailUseCase,
    private val observeFavoriteIds: ObserveFavoriteIdsUseCase,
    private val setFavorite: SetFavoriteUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val stationId: String = checkNotNull(savedStateHandle[STATION_ID_ARG])
    private var currentStation: Station? = null
    private var latestFavoriteIds: Set<String> = emptySet()

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    init {
        observeFavorite()
        loadStation()
    }

    fun onEvent(event: DetailUiEvent) {
        when (event) {
            DetailUiEvent.Retry -> loadStation(forceRefresh = true)
            DetailUiEvent.Refresh -> loadStation(forceRefresh = true)
            is DetailUiEvent.SetFavorite -> {
                viewModelScope.launch {
                    setFavorite(currentStation?.stableId ?: stationId, event.isFavorite)
                }
            }
        }
    }

    private fun observeFavorite() {
        viewModelScope.launch {
            observeFavoriteIds().collect { favorites ->
                latestFavoriteIds = favorites
                _isFavorite.value = currentStation?.matchesAnyId(favorites) ?: favorites.contains(stationId)
            }
        }
    }

    private fun loadStation(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = DetailUiState.Loading
            _uiState.value = try {
                val station = getStationDetail(stationId, forceRefresh)
                if (station != null) {
                    currentStation = station
                    _isFavorite.value = station.matchesAnyId(latestFavoriteIds)
                    DetailUiState.Success(station)
                } else {
                    DetailUiState.Error(UiText.StringResource(R.string.error_station_not_found))
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                DetailUiState.Error(exception.toUiText(R.string.error_network))
            }
        }
    }

    companion object {
        const val STATION_ID_ARG = "stationId"

        fun factory(
            getStationDetail: GetStationDetailUseCase,
            observeFavoriteIds: ObserveFavoriteIdsUseCase,
            setFavorite: SetFavoriteUseCase
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                DetailViewModel(
                    getStationDetail = getStationDetail,
                    observeFavoriteIds = observeFavoriteIds,
                    setFavorite = setFavorite,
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
