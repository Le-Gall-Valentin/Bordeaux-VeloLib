package fr.vlegall.tbm.ui.home

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HomeRoute(
    viewModel: HomeViewModel,
    onStationClick: (String) -> Unit
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val dashboardState = viewModel.dashboardState.collectAsStateWithLifecycle().value
    val favoriteIds = viewModel.favoriteIds.collectAsStateWithLifecycle().value

    HomeScreen(
        uiState = uiState,
        dashboardState = dashboardState,
        favoriteIds = favoriteIds,
        distanceProvider = viewModel::distanceKm,
        onEvent = viewModel::onEvent,
        onStationClick = onStationClick
    )
}
