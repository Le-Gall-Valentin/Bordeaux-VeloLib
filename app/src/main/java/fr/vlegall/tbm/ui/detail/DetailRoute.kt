package fr.vlegall.tbm.ui.detail

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.vlegall.tbm.di.AppContainer

@Composable
fun DetailRoute(
    appContainer: AppContainer,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: DetailViewModel = viewModel(
        factory = DetailViewModel.factory(
            getStationDetail = appContainer.getStationDetailUseCase,
            observeFavoriteIds = appContainer.observeFavoriteIdsUseCase,
            setFavorite = appContainer.setFavoriteUseCase
        )
    )

    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val isFavorite = viewModel.isFavorite.collectAsStateWithLifecycle().value

    StationDetailScreen(
        uiState = uiState,
        isFavorite = isFavorite,
        onBack = onBack,
        onEvent = viewModel::onEvent,
        onOpenInMaps = { lat, lon, stationName ->
            val uri = "geo:$lat,$lon?q=$lat,$lon(${Uri.encode(stationName)})".toUri()
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        }
    )
}
