package fr.vlegall.tbm.ui.home

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import fr.vlegall.tbm.R
import fr.vlegall.tbm.domain.model.DashboardStats
import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.domain.model.UserLocation
import fr.vlegall.tbm.ui.common.UiText
import fr.vlegall.tbm.ui.components.StationCard
import fr.vlegall.tbm.ui.common.asString
import fr.vlegall.tbm.ui.location.rememberLocationPermissionRequester
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    dashboardState: DashboardUiState,
    favoriteIds: Set<String>,
    distanceProvider: (Station, UserLocation) -> Float?,
    onEvent: (HomeUiEvent) -> Unit,
    onStationClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val requestLocation = rememberLocationPermissionRequester {
        onEvent(HomeUiEvent.RequestCurrentLocation)
    }

    LaunchedEffect(listState, uiState) {
        val successState = uiState as? HomeUiState.Success ?: return@LaunchedEffect
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }
            .filterNotNull()
            .distinctUntilChanged()
            .collect { lastVisibleItem ->
                if (lastVisibleItem >= successState.stations.size - 3) {
                    onEvent(HomeUiEvent.LoadNextPage)
                }
            }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.home_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                actions = {
                    TextButton(onClick = { onEvent(HomeUiEvent.Refresh) }) {
                        Text(stringResource(R.string.action_refresh))
                    }
                }
            )
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { onEvent(HomeUiEvent.Refresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                DashboardSection(
                    dashboardState = dashboardState,
                    favoriteCount = favoriteIds.size
                )

                StationSearchField(
                    query = uiState.query,
                    onQueryChange = { onEvent(HomeUiEvent.SearchChanged(it)) },
                    onClear = { onEvent(HomeUiEvent.SearchChanged("")) }
                )

                NearMeSection(
                    enabled = uiState.sortByDistance,
                    onToggle = {
                        if (uiState.sortByDistance) {
                            onEvent(HomeUiEvent.ToggleNearMe)
                        } else if (uiState.userLocation != null) {
                            onEvent(HomeUiEvent.ToggleNearMe)
                        } else {
                            requestLocation()
                        }
                    }
                )

                SortChips(
                    options = uiState.sortOptions,
                    selected = uiState.selectedSort,
                    onSelected = { onEvent(HomeUiEvent.SortSelected(it)) }
                )

                when (val state = uiState) {
                    is HomeUiState.Loading -> LoadingListPlaceholder()

                    is HomeUiState.Empty -> EmptyState(
                        message = state.message,
                        onRetry = { onEvent(HomeUiEvent.Retry) }
                    )

                    is HomeUiState.Error -> ErrorState(
                        message = state.message,
                        onRetry = { onEvent(HomeUiEvent.Retry) }
                    )

                    is HomeUiState.Success -> StationList(
                        stations = state.stations,
                        listState = listState,
                        isLoadingMore = state.isLoadingMore,
                        endReached = state.endReached,
                        inlineError = state.inlineError,
                        favoriteIds = favoriteIds,
                        userLocation = state.userLocation,
                        distanceProvider = distanceProvider,
                        onRetry = { onEvent(HomeUiEvent.Retry) },
                        onToggleFavorite = { onEvent(HomeUiEvent.ToggleFavorite(it)) },
                        onStationClick = onStationClick
                    )
                }
            }
        }
    }
}

@Composable
private fun NearMeSection(
    enabled: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        FilterChip(
            selected = enabled,
            onClick = onToggle,
            label = { Text(stringResource(R.string.action_near_me)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null
                )
            }
        )
    }
}

@Composable
private fun DashboardSection(
    dashboardState: DashboardUiState,
    favoriteCount: Int
) {
    when (dashboardState) {
        DashboardUiState.Loading -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(88.dp)
                            .background(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(16.dp)
                            )
                    )
                }
            }
        }

        is DashboardUiState.Error -> {
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = stringResource(
                        R.string.dashboard_unavailable,
                        dashboardState.message.asString()
                    ),
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        is DashboardUiState.Success -> {
            DashboardStatsGrid(stats = dashboardState.stats, favoriteCount = favoriteCount)
        }
    }
}

@Composable
private fun DashboardStatsGrid(stats: DashboardStats, favoriteCount: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard(stringResource(R.string.stat_stations), stats.totalStations.toString(), Modifier.weight(1f))
            StatCard(stringResource(R.string.stat_bikes), stats.totalBikes.toString(), Modifier.weight(1f))
            StatCard(stringResource(R.string.stat_favorites), favoriteCount.toString(), Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard(stringResource(R.string.stat_free_places), stats.totalFreePlaces.toString(), Modifier.weight(1f))
            StatCard(stringResource(R.string.stat_active), stats.activeStations.toString(), Modifier.weight(1f))
            StatCard(stringResource(R.string.stat_unavailable), stats.unavailableStations.toString(), Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    ElevatedCard(
        modifier = modifier.heightIn(min = 72.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 2
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StationSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        label = { Text(stringResource(R.string.search_station_label)) },
        trailingIcon = {
            if (query.isNotBlank()) {
                TextButton(onClick = onClear) {
                    Text(stringResource(R.string.action_clear))
                }
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    )
}

@Composable
private fun SortChips(
    options: List<SortOption>,
    selected: String?,
    onSelected: (String?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            FilterChip(
                selected = selected == option.value,
                onClick = { onSelected(option.value) },
                label = { Text(stringResource(option.labelRes)) }
            )
        }
    }
}

@Composable
private fun StationList(
    stations: List<Station>,
    listState: LazyListState,
    isLoadingMore: Boolean,
    endReached: Boolean,
    inlineError: UiText?,
    favoriteIds: Set<String>,
    userLocation: UserLocation?,
    distanceProvider: (Station, UserLocation) -> Float?,
    onRetry: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onStationClick: (String) -> Unit
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(
            items = stations,
            key = { it.stableId },
            contentType = { "station" }
        ) { station ->
            StationCard(
                station = station,
                isFavorite = station.matchesAnyId(favoriteIds),
                distanceKm = userLocation?.let { distanceProvider(station, it) },
                onToggleFavorite = { onToggleFavorite(station.stableId) },
                onClick = { onStationClick(station.stableId) }
            )
        }

        if (inlineError != null) {
            item {
                ErrorState(message = inlineError, onRetry = onRetry)
            }
        }

        if (isLoadingMore) {
            item {
                LoadingFooter()
            }
        }

        if (endReached) {
            item {
                Text(
                    text = stringResource(R.string.end_of_list),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LoadingFooter() {
    val infiniteTransition = rememberInfiniteTransition(label = "loading_footer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "loading_alpha"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.loading),
            modifier = Modifier.alpha(alpha),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun LoadingListPlaceholder() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(6) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(16.dp)
                    )
            )
        }
    }
}

@Composable
private fun EmptyState(message: UiText, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message.asString(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Button(onClick = onRetry, modifier = Modifier.padding(top = 12.dp)) {
            Text(stringResource(R.string.action_retry))
        }
    }
}

@Composable
private fun ErrorState(message: UiText, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.error_message_format, message.asString()),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )
        Button(onClick = onRetry, modifier = Modifier.padding(top = 10.dp)) {
            Text(stringResource(R.string.action_retry))
        }
    }
}
