package fr.vlegall.tbm.ui.detail

import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.ui.common.UiText

sealed interface DetailUiEvent {
    data object Retry : DetailUiEvent
    data object Refresh : DetailUiEvent
    data class SetFavorite(val isFavorite: Boolean) : DetailUiEvent
}

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(val station: Station) : DetailUiState
    data class Error(val message: UiText) : DetailUiState
}
