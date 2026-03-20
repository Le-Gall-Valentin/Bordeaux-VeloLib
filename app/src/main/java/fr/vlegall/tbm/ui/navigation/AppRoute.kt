package fr.vlegall.tbm.ui.navigation

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.automirrored.filled.List
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import fr.vlegall.tbm.R

object AppRoute {
    const val HOME = "home"
    const val MAP = "map"
    const val DETAIL = "detail/{stationId}"

    fun detail(stationId: String): String = "detail/${Uri.encode(stationId)}"
}

data class TopLevelDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector
)

val topLevelDestinations = listOf(
    TopLevelDestination(AppRoute.HOME, R.string.nav_list, Icons.AutoMirrored.Filled.List),
    TopLevelDestination(AppRoute.MAP, R.string.nav_map, Icons.Default.Map)
)
