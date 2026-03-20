package fr.vlegall.tbm.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.vlegall.tbm.ui.home.HomeViewModel

@Composable
fun MapRoute(
    viewModel: HomeViewModel,
    onStationClick: (String) -> Unit
) {
    LaunchedEffect(viewModel) {
        viewModel.ensureMapLoaded()
    }

    val uiState = viewModel.mapUiState.collectAsStateWithLifecycle().value

    MapScreen(
        uiState = uiState,
        onRequestCurrentLocation = viewModel::requestMapLocation,
        onRetry = viewModel::retryMap,
        onStationClick = onStationClick
    )
}
