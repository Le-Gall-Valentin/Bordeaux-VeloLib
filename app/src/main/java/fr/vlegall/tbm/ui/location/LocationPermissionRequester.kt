package fr.vlegall.tbm.ui.location

import android.Manifest
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun rememberLocationPermissionRequester(
    onPermissionGranted: () -> Unit
): () -> Unit {
    val permissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    val latestOnPermissionGranted by rememberUpdatedState(onPermissionGranted)
    var pendingRequest by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(permissionState.status.isGranted, pendingRequest) {
        if (permissionState.status.isGranted && pendingRequest) {
            pendingRequest = false
            latestOnPermissionGranted()
        }
    }

    return {
        if (permissionState.status.isGranted) {
            latestOnPermissionGranted()
        } else {
            pendingRequest = true
            permissionState.launchPermissionRequest()
        }
    }
}
