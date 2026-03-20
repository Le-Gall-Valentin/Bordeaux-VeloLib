package fr.vlegall.tbm.ui.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.vlegall.tbm.R
import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.ui.common.UiText
import fr.vlegall.tbm.ui.common.asString

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun StationDetailScreen(
    uiState: DetailUiState,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onEvent: (DetailUiEvent) -> Unit,
    onOpenInMaps: (Double, Double, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(stringResource(R.string.action_back))
                    }
                },
                actions = {
                    TextButton(onClick = { onEvent(DetailUiEvent.Refresh) }) {
                        Text(stringResource(R.string.action_refresh))
                    }
                    TextButton(
                        onClick = {
                            onEvent(DetailUiEvent.SetFavorite(!isFavorite))
                        }
                    ) {
                        Text(
                            if (isFavorite) {
                                stringResource(R.string.action_remove_favorite)
                            } else {
                                stringResource(R.string.action_add_favorite)
                            }
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = uiState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            label = "detail_state"
        ) { state ->
            when (state) {
                DetailUiState.Loading -> DetailLoadingSkeleton()
                is DetailUiState.Error -> DetailError(
                    message = state.message,
                    onRetry = { onEvent(DetailUiEvent.Retry) }
                )

                is DetailUiState.Success -> DetailContent(
                    station = state.station,
                    onOpenInMaps = onOpenInMaps
                )
            }
        }
    }
}

@Composable
private fun DetailContent(
    station: Station,
    onOpenInMaps: (Double, Double, String) -> Unit
) {
    val lat = station.geoPoint2d?.getOrNull(0)
    val lon = station.geoPoint2d?.getOrNull(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionCard(title = stringResource(R.string.detail_section_summary)) {
            DetailRow(stringResource(R.string.detail_name), station.nom.ifBlank { "-" })
            DetailRow(stringResource(R.string.detail_state), station.etat.ifBlank { "-" })
            DetailRow(stringResource(R.string.detail_station_id), station.stableId)
        }

        SectionCard(title = stringResource(R.string.detail_section_availability)) {
            DetailRow(stringResource(R.string.detail_bikes), station.nbVelos.toString())
            DetailRow(stringResource(R.string.detail_places), station.nbPlaces.toString())
            DetailRow(stringResource(R.string.detail_electric_bikes), station.nbElec?.toString() ?: "-")
            DetailRow(stringResource(R.string.detail_classic_bikes), station.nbClassiq ?: "-")
        }

        SectionCard(title = stringResource(R.string.detail_section_location)) {
            DetailRow(stringResource(R.string.detail_commune), station.commune ?: "-")
            DetailRow(stringResource(R.string.detail_code_commune), station.codeCommune ?: "-")
            DetailRow(stringResource(R.string.detail_insee), station.insee ?: "-")
            DetailRow(stringResource(R.string.detail_latitude), lat?.toString() ?: "-")
            DetailRow(stringResource(R.string.detail_longitude), lon?.toString() ?: "-")

            if (lat != null && lon != null) {
                Button(
                    onClick = { onOpenInMaps(lat, lon, station.nom) },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text(stringResource(R.string.action_open_in_maps))
                }
            }
        }

        SectionCard(title = stringResource(R.string.detail_section_metadata)) {
            DetailRow(stringResource(R.string.detail_dataset), station.datasetId ?: "-")
            DetailRow(stringResource(R.string.detail_ident), station.ident?.toString() ?: "-")
            DetailRow(stringResource(R.string.detail_gid), station.gid?.toString() ?: "-")
            DetailRow(stringResource(R.string.detail_type), station.type ?: "-")
            DetailRow(stringResource(R.string.detail_created_at), station.cdate ?: "-")
            DetailRow(stringResource(R.string.detail_updated_at), station.mdate ?: "-")
            DetailRow(stringResource(R.string.detail_timestamp), station.recordTimestamp ?: "-")
            DetailRow(stringResource(R.string.detail_record_id), station.recordId)
            DetailRow(
                stringResource(R.string.detail_geometry),
                station.geometryCoordinates?.joinToString(prefix = "[", postfix = "]") ?: "-"
            )
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.height(1.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun DetailLoadingSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        repeat(4) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp)
            ) {
                repeat(3) {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .background(
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                shape = RoundedCornerShape(8.dp)
                            )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun DetailError(message: UiText, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.error_message_format, message.asString()),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )
        Button(onClick = onRetry, modifier = Modifier.padding(top = 12.dp)) {
            Text(stringResource(R.string.action_retry))
        }
    }
}
