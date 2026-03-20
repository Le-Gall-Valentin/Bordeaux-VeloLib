package fr.vlegall.tbm.ui.map

import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.domain.model.UserLocation
import fr.vlegall.tbm.ui.common.UiText

sealed interface MapUiState {
    val stations: List<Station>
    val userLocation: UserLocation?

    data class Loading(
        override val stations: List<Station> = emptyList(),
        override val userLocation: UserLocation? = null
    ) : MapUiState

    data class Success(
        override val stations: List<Station>,
        override val userLocation: UserLocation?
    ) : MapUiState

    data class Error(
        val message: UiText,
        override val stations: List<Station>,
        override val userLocation: UserLocation?
    ) : MapUiState
}
