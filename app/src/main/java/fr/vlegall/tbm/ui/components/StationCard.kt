package fr.vlegall.tbm.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.vlegall.tbm.R
import fr.vlegall.tbm.domain.model.Station
import java.util.Locale

@Composable
fun StationCard(
    station: Station,
    isFavorite: Boolean,
    modifier: Modifier = Modifier,
    distanceKm: Float? = null,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    val connected = station.etat.equals("CONNECTEE", ignoreCase = true)

    ElevatedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (connected) {
                MaterialTheme.colorScheme.surfaceContainerLow
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = station.nom.ifBlank { stringResource(R.string.station_name_unknown) },
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )

                Column(horizontalAlignment = Alignment.End) {
                    Badge(
                        containerColor = if (connected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        },
                        contentColor = if (connected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onErrorContainer
                        }
                    ) {
                        Text(
                            if (connected) {
                                stringResource(R.string.station_status_active)
                            } else {
                                stringResource(R.string.station_status_unavailable)
                            }
                        )
                    }

                    TextButton(onClick = onToggleFavorite) {
                        Text(
                            if (isFavorite) {
                                stringResource(R.string.action_remove_favorite)
                            } else {
                                stringResource(R.string.action_add_favorite)
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.station_bikes_count, station.nbVelos),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.station_places_count, station.nbPlaces),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Text(
                text = station.commune ?: stringResource(R.string.station_commune_unknown),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (distanceKm != null) {
                Text(
                    text = formatDistance(distanceKm),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun formatDistance(distanceKm: Float): String {
    return if (distanceKm < 1f) {
        stringResource(R.string.distance_meters, (distanceKm * 1000).toInt())
    } else {
        stringResource(
            R.string.distance_kilometers,
            String.format(Locale.getDefault(), "%.1f", distanceKm)
        )
    }
}
