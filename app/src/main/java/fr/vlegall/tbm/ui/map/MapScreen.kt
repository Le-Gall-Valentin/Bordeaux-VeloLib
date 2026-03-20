package fr.vlegall.tbm.ui.map

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toDrawable
import androidx.core.graphics.toColorInt
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import fr.vlegall.tbm.R
import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.domain.model.UserLocation
import fr.vlegall.tbm.ui.common.asString
import fr.vlegall.tbm.ui.location.rememberLocationPermissionRequester
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

private val BordeauxCenter = GeoPoint(44.8378, -0.5792)
private const val DefaultZoom = 13.5
private const val UserZoom = 15.0
private const val UserMarkerSizePx = 40
private const val StationMarkerSizePx = 48
private val ConnectedMarkerColor = "#2E7D32".toColorInt()
private val UserMarkerColor = "#1565C0".toColorInt()

@Composable
fun MapScreen(
    uiState: MapUiState,
    onRequestCurrentLocation: () -> Unit,
    onRetry: () -> Unit,
    onStationClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var mapViewRef: MapView? by remember { mutableStateOf(null) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val requestLocation = rememberLocationPermissionRequester(onRequestCurrentLocation)

    LaunchedEffect(uiState.userLocation, mapViewRef) {
        val location = uiState.userLocation ?: return@LaunchedEffect
        val mapView = mapViewRef ?: return@LaunchedEffect

        mapView.controller.setZoom(UserZoom)
        mapView.controller.animateTo(GeoPoint(location.latitude, location.longitude))
    }

    DisposableEffect(lifecycleOwner, mapViewRef) {
        val mapView = mapViewRef
        if (mapView == null) {
            onDispose { }
        } else {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> mapView.onResume()
                    Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                    else -> Unit
                }
            }

            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                mapView.onPause()
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                MapView(context).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(DefaultZoom)
                    controller.setCenter(BordeauxCenter)
                    mapViewRef = this
                }
            },
            update = { mapView ->
                refreshMarkers(
                    mapView = mapView,
                    stations = uiState.stations,
                    userLocation = uiState.userLocation,
                    onStationClick = onStationClick
                )
            },
            onRelease = { mapView ->
                mapView.overlays.clear()
                mapView.onDetach()
            }
        )

        FloatingActionButton(
            onClick = requestLocation,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MyLocation,
                contentDescription = stringResource(R.string.action_locate_me)
            )
        }

        when (uiState) {
            is MapUiState.Loading -> {
                if (uiState.stations.isEmpty()) {
                    ElevatedCard(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(16.dp)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }

            is MapUiState.Error -> {
                ElevatedCard(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(16.dp)
                ) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        androidx.compose.foundation.layout.Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = uiState.message.asString(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Button(
                                onClick = onRetry,
                                modifier = Modifier.padding(top = 12.dp)
                            ) {
                                Text(stringResource(R.string.action_retry))
                            }
                        }
                    }
                }
            }

            is MapUiState.Success -> {
                if (uiState.stations.isEmpty()) {
                    ElevatedCard(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.map_empty_message),
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

private fun refreshMarkers(
    mapView: MapView,
    stations: List<Station>,
    userLocation: UserLocation?,
    onStationClick: (String) -> Unit
) {
    mapView.overlays.removeAll { it is Marker }

    stations.forEach { station ->
        val latitude = station.geoPoint2d?.getOrNull(0) ?: return@forEach
        val longitude = station.geoPoint2d?.getOrNull(1) ?: return@forEach
        val markerColor = when {
            !station.etat.equals("CONNECTEE", ignoreCase = true) -> Color.GRAY
            station.nbVelos == 0 -> Color.RED
            else -> ConnectedMarkerColor
        }

        val marker = Marker(mapView).apply {
            position = GeoPoint(latitude, longitude)
            title = station.nom
            snippet = buildSnippet(mapView, station)
            icon = createRoundMarkerIcon(
                mapView = mapView,
                fillColor = markerColor,
                sizePx = StationMarkerSizePx
            )
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            setOnMarkerClickListener { _, _ ->
                onStationClick(station.stableId)
                true
            }
        }
        mapView.overlays.add(marker)
    }

    userLocation?.let { location ->
        val marker = Marker(mapView).apply {
            position = GeoPoint(location.latitude, location.longitude)
            title = mapView.context.getString(R.string.map_user_location_title)
            icon = createRoundMarkerIcon(
                mapView = mapView,
                fillColor = UserMarkerColor,
                sizePx = UserMarkerSizePx
            )
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
        }
        mapView.overlays.add(marker)
    }

    mapView.invalidate()
}

private fun buildSnippet(mapView: MapView, station: Station): String {
    val status = if (station.etat.equals("CONNECTEE", ignoreCase = true)) {
        mapView.context.getString(R.string.map_station_connected)
    } else {
        mapView.context.getString(R.string.map_station_disconnected)
    }
    return mapView.context.getString(
        R.string.map_marker_snippet,
        station.nbVelos,
        station.nbPlaces,
        status
    )
}

private fun createRoundMarkerIcon(
    mapView: MapView,
    fillColor: Int,
    borderColor: Int = Color.WHITE,
    sizePx: Int
)= createBitmap(sizePx, sizePx).let { bitmap ->
    val canvas = Canvas(bitmap)
    val radius = sizePx / 2f

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = borderColor
        style = Paint.Style.FILL
    }
    canvas.drawCircle(radius, radius, radius, borderPaint)

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fillColor
        style = Paint.Style.FILL
    }
    canvas.drawCircle(radius, radius, radius * 0.8f, fillPaint)

    bitmap.toDrawable(mapView.resources)
}
