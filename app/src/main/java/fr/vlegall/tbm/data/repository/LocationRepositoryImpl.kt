package fr.vlegall.tbm.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.domain.model.UserLocation
import fr.vlegall.tbm.domain.repository.LocationRepository
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class LocationRepositoryImpl(
    context: Context
) : LocationRepository {
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(
        context.applicationContext
    )

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): UserLocation? {
        return suspendCancellableCoroutine { continuation ->
            val cancellationTokenSource = CancellationTokenSource()

            continuation.invokeOnCancellation {
                cancellationTokenSource.cancel()
            }

            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.token
            )
                .addOnSuccessListener { location ->
                    continuation.resumeSafely(location?.toDomain())
                }
                .addOnFailureListener {
                    continuation.resumeSafely(null)
                }
        }
    }

    override fun distanceKm(station: Station, userLocation: UserLocation): Float? {
        val latitude = station.geoPoint2d?.getOrNull(0)
        val longitude = station.geoPoint2d?.getOrNull(1)

        if (latitude == null || longitude == null) return null

        val result = FloatArray(1)
        Location.distanceBetween(
            userLocation.latitude,
            userLocation.longitude,
            latitude,
            longitude,
            result
        )
        return result[0] / 1000f
    }

    private fun Location.toDomain(): UserLocation {
        return UserLocation(
            latitude = latitude,
            longitude = longitude
        )
    }

    private fun <T> kotlinx.coroutines.CancellableContinuation<T>.resumeSafely(value: T) {
        if (!isActive) return
        runCatching { resume(value) }
    }
}
