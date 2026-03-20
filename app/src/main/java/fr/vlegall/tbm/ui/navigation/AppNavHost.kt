package fr.vlegall.tbm.ui.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.padding
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import fr.vlegall.tbm.di.AppContainer
import fr.vlegall.tbm.ui.detail.DetailViewModel
import fr.vlegall.tbm.ui.detail.DetailRoute
import fr.vlegall.tbm.ui.home.HomeRoute
import fr.vlegall.tbm.ui.home.HomeViewModel
import fr.vlegall.tbm.ui.map.MapRoute

@Composable
fun AppNavHost(
    appContainer: AppContainer,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.factory(
            getStationsPage = appContainer.getStationsPageUseCase,
            getStationsByDistancePage = appContainer.getStationsByDistancePageUseCase,
            getAllStations = appContainer.getAllStationsUseCase,
            clearStationListCache = appContainer.clearStationListCacheUseCase,
            getDashboardStats = appContainer.getDashboardStatsUseCase,
            fetchCurrentLocation = appContainer.fetchCurrentLocationUseCase,
            getStationDistance = appContainer.getStationDistanceUseCase,
            observeFavoriteIds = appContainer.observeFavoriteIdsUseCase,
            toggleFavorite = appContainer.toggleFavoriteUseCase
        )
    )

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in topLevelDestinations.map { it.route }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    topLevelDestinations.forEach { destination ->
                        val label = stringResource(destination.labelRes)
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(destination.icon, label) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoute.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = AppRoute.HOME) {
                HomeRoute(
                    viewModel = homeViewModel,
                    onStationClick = { navController.navigate(AppRoute.detail(it)) }
                )
            }

            composable(route = AppRoute.MAP) {
                MapRoute(
                    viewModel = homeViewModel,
                    onStationClick = { navController.navigate(AppRoute.detail(it)) }
                )
            }

            composable(
                route = AppRoute.DETAIL,
                arguments = listOf(
                    navArgument(DetailViewModel.STATION_ID_ARG) {
                        type = NavType.StringType
                    }
                ),
                deepLinks = listOf(
                    navDeepLink {
                        uriPattern = "tbm://station/{stationId}"
                    }
                ),
                enterTransition = {
                    fadeIn() + slideInHorizontally { it / 4 }
                },
                exitTransition = {
                    fadeOut() + slideOutHorizontally { -it / 4 }
                },
                popEnterTransition = {
                    fadeIn() + slideInHorizontally { -it / 4 }
                },
                popExitTransition = {
                    fadeOut() + slideOutHorizontally { it / 4 }
                }
            ) {
                DetailRoute(
                    appContainer = appContainer,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
