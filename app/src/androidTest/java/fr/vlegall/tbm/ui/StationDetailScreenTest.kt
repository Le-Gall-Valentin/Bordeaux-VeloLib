package fr.vlegall.tbm.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.vlegall.tbm.R
import fr.vlegall.tbm.domain.model.Station
import fr.vlegall.tbm.ui.detail.DetailUiState
import fr.vlegall.tbm.ui.detail.StationDetailScreen
import fr.vlegall.tbm.ui.theme.TBMTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StationDetailScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun displaysStationMetadataAndActions() {
        composeRule.setContent {
            TBMTheme {
                StationDetailScreen(
                    uiState = DetailUiState.Success(station()),
                    isFavorite = true,
                    onBack = {},
                    onEvent = {},
                    onOpenInMaps = { _, _, _ -> }
                )
            }
        }

        composeRule.onNodeWithText(composeRule.activity.getString(R.string.detail_title)).assertIsDisplayed()
        composeRule.onNodeWithText("Meriadeck").assertIsDisplayed()
        composeRule.onNodeWithText(composeRule.activity.getString(R.string.action_remove_favorite)).assertIsDisplayed()
        composeRule.onNodeWithText(composeRule.activity.getString(R.string.action_open_in_maps)).assertIsDisplayed()
    }

    private fun station() = Station(
        recordId = "record-1",
        datasetId = "ci_vcub_p",
        recordTimestamp = null,
        nom = "Meriadeck",
        etat = "CONNECTEE",
        nbVelos = 8,
        nbPlaces = 12,
        commune = "Bordeaux",
        insee = "33063",
        codeCommune = "33063",
        ident = 1,
        gid = 1,
        type = "VLS",
        nbClassiq = "4",
        nbElec = 4,
        cdate = null,
        mdate = null,
        geoPoint2d = listOf(44.84, -0.58),
        geometryCoordinates = listOf(-0.58, 44.84)
    )
}
