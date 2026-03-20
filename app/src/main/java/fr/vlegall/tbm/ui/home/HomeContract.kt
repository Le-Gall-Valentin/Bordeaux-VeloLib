package fr.vlegall.tbm.ui.home

import androidx.annotation.StringRes
import fr.vlegall.tbm.ui.common.UiText
import fr.vlegall.tbm.domain.model.DashboardStats
import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.domain.model.UserLocation

data class SortOption(
    @StringRes val labelRes: Int,
    val value: String?
)

sealed interface DashboardUiState {
    data object Loading : DashboardUiState
    data class Success(val stats: DashboardStats) : DashboardUiState
    data class Error(val message: UiText) : DashboardUiState
}

sealed interface HomeUiEvent {
    data class SearchChanged(val query: String) : HomeUiEvent
    data class SortSelected(val sort: String?) : HomeUiEvent
    data class ToggleFavorite(val stationId: String) : HomeUiEvent
    data object ToggleNearMe : HomeUiEvent
    data object RequestCurrentLocation : HomeUiEvent
    data object Refresh : HomeUiEvent
    data object Retry : HomeUiEvent
    data object LoadNextPage : HomeUiEvent
}

sealed interface HomeUiState {
    val query: String
    val selectedSort: String?
    val sortOptions: List<SortOption>
    val isRefreshing: Boolean
    val sortByDistance: Boolean
    val userLocation: UserLocation?

    data class Loading(
        override val query: String,
        override val selectedSort: String?,
        override val sortOptions: List<SortOption>,
        override val isRefreshing: Boolean = false,
        override val sortByDistance: Boolean = false,
        override val userLocation: UserLocation? = null
    ) : HomeUiState

    data class Success(
        val stations: List<Station>,
        val isLoadingMore: Boolean,
        val endReached: Boolean,
        val inlineError: UiText?,
        override val query: String,
        override val selectedSort: String?,
        override val sortOptions: List<SortOption>,
        override val isRefreshing: Boolean,
        override val sortByDistance: Boolean,
        override val userLocation: UserLocation?
    ) : HomeUiState

    data class Empty(
        val message: UiText,
        override val query: String,
        override val selectedSort: String?,
        override val sortOptions: List<SortOption>,
        override val isRefreshing: Boolean,
        override val sortByDistance: Boolean,
        override val userLocation: UserLocation?
    ) : HomeUiState

    data class Error(
        val message: UiText,
        override val query: String,
        override val selectedSort: String?,
        override val sortOptions: List<SortOption>,
        override val isRefreshing: Boolean = false,
        override val sortByDistance: Boolean = false,
        override val userLocation: UserLocation? = null
    ) : HomeUiState
}
