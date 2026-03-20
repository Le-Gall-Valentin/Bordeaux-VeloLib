package fr.vlegall.tbm.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.vlegall.tbm.R
import fr.vlegall.tbm.domain.model.DashboardStats
import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.ui.home.DashboardUiState
import fr.vlegall.tbm.ui.home.HomeScreen
import fr.vlegall.tbm.ui.home.HomeUiState
import fr.vlegall.tbm.ui.home.SortOption
import fr.vlegall.tbm.ui.theme.TBMTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun displaysHomeScreenControlsAndStationCard() {
        composeRule.setContent {
            TBMTheme {
                HomeScreen(
                    uiState = HomeUiState.Success(
                        stations = listOf(station("1", "Meriadeck")),
                        isLoadingMore = false,
                        endReached = true,
                        inlineError = null,
                        query = "",
                        selectedSort = null,
                        sortOptions = listOf(SortOption(R.string.sort_default, null)),
                        isRefreshing = false,
                        sortByDistance = false,
                        userLocation = null
                    ),
                    dashboardState = DashboardUiState.Success(
                        DashboardStats(
                            totalStations = 1,
                            totalBikes = 5,
                            totalFreePlaces = 10,
                            activeStations = 1,
                            unavailableStations = 0
                        )
                    ),
                    favoriteIds = emptySet(),
                    distanceProvider = { _, _ -> null },
                    onEvent = {},
                    onStationClick = {}
                )
            }
        }

        composeRule.onNodeWithText(composeRule.activity.getString(R.string.home_title)).assertIsDisplayed()
        composeRule.onNodeWithText(composeRule.activity.getString(R.string.action_near_me)).assertIsDisplayed()
        composeRule.onNodeWithText("Meriadeck").assertIsDisplayed()
    }

    private fun station(stationId: String, name: String) = Station(
        recordId = "record-$stationId",
        datasetId = "ci_vcub_p",
        recordTimestamp = null,
        nom = name,
        etat = "CONNECTEE",
        nbVelos = 5,
        nbPlaces = 10,
        commune = "Bordeaux",
        insee = "33063",
        codeCommune = "33063",
        ident = stationId.toIntOrNull(),
        gid = stationId.toIntOrNull(),
        type = "VLS",
        nbClassiq = "3",
        nbElec = 2,
        cdate = null,
        mdate = null,
        geoPoint2d = listOf(44.84, -0.58),
        geometryCoordinates = listOf(-0.58, 44.84)
    )
}
