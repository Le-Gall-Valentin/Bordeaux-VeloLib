package fr.vlegall.tbm.di

import android.content.Context
import fr.vlegall.tbm.data.local.FavoritesDataStore
import fr.vlegall.tbm.data.remote.network.ApiClient
import fr.vlegall.tbm.data.repository.FavoritesRepositoryImpl
import fr.vlegall.tbm.data.repository.LocationRepositoryImpl
import fr.vlegall.tbm.data.repository.StationRepositoryImpl
import fr.vlegall.tbm.domain.repository.FavoritesRepository
import fr.vlegall.tbm.domain.repository.LocationRepository
import fr.vlegall.tbm.domain.repository.StationRepository
import fr.vlegall.tbm.domain.usecase.ClearStationListCacheUseCase
import fr.vlegall.tbm.domain.usecase.FetchCurrentLocationUseCase
import fr.vlegall.tbm.domain.usecase.GetAllStationsUseCase
import fr.vlegall.tbm.domain.usecase.GetDashboardStatsUseCase
import fr.vlegall.tbm.domain.usecase.GetStationDetailUseCase
import fr.vlegall.tbm.domain.usecase.GetStationDistanceUseCase
import fr.vlegall.tbm.domain.usecase.GetStationsByDistancePageUseCase
import fr.vlegall.tbm.domain.usecase.GetStationsPageUseCase
import fr.vlegall.tbm.domain.usecase.ObserveFavoriteIdsUseCase
import fr.vlegall.tbm.domain.usecase.SetFavoriteUseCase
import fr.vlegall.tbm.domain.usecase.ToggleFavoriteUseCase

interface AppContainer {
    val stationRepository: StationRepository
    val favoritesRepository: FavoritesRepository
    val locationRepository: LocationRepository
    val getStationsPageUseCase: GetStationsPageUseCase
    val getStationsByDistancePageUseCase: GetStationsByDistancePageUseCase
    val getAllStationsUseCase: GetAllStationsUseCase
    val getStationDetailUseCase: GetStationDetailUseCase
    val clearStationListCacheUseCase: ClearStationListCacheUseCase
    val getDashboardStatsUseCase: GetDashboardStatsUseCase
    val fetchCurrentLocationUseCase: FetchCurrentLocationUseCase
    val getStationDistanceUseCase: GetStationDistanceUseCase
    val observeFavoriteIdsUseCase: ObserveFavoriteIdsUseCase
    val toggleFavoriteUseCase: ToggleFavoriteUseCase
    val setFavoriteUseCase: SetFavoriteUseCase
}

class DefaultAppContainer(context: Context) : AppContainer {
    override val stationRepository: StationRepository by lazy {
        StationRepositoryImpl(ApiClient.veloApi)
    }

    override val favoritesRepository: FavoritesRepository by lazy {
        FavoritesRepositoryImpl(FavoritesDataStore(context.applicationContext))
    }

    override val locationRepository: LocationRepository by lazy {
        LocationRepositoryImpl(context.applicationContext)
    }

    override val getStationsPageUseCase: GetStationsPageUseCase by lazy {
        GetStationsPageUseCase(stationRepository)
    }

    override val getStationsByDistancePageUseCase: GetStationsByDistancePageUseCase by lazy {
        GetStationsByDistancePageUseCase(stationRepository)
    }

    override val getAllStationsUseCase: GetAllStationsUseCase by lazy {
        GetAllStationsUseCase(stationRepository)
    }

    override val getStationDetailUseCase: GetStationDetailUseCase by lazy {
        GetStationDetailUseCase(stationRepository)
    }

    override val clearStationListCacheUseCase: ClearStationListCacheUseCase by lazy {
        ClearStationListCacheUseCase(stationRepository)
    }

    override val getDashboardStatsUseCase: GetDashboardStatsUseCase by lazy {
        GetDashboardStatsUseCase(getAllStationsUseCase)
    }

    override val fetchCurrentLocationUseCase: FetchCurrentLocationUseCase by lazy {
        FetchCurrentLocationUseCase(locationRepository)
    }

    override val getStationDistanceUseCase: GetStationDistanceUseCase by lazy {
        GetStationDistanceUseCase(locationRepository)
    }

    override val observeFavoriteIdsUseCase: ObserveFavoriteIdsUseCase by lazy {
        ObserveFavoriteIdsUseCase(favoritesRepository)
    }

    override val toggleFavoriteUseCase: ToggleFavoriteUseCase by lazy {
        ToggleFavoriteUseCase(favoritesRepository)
    }

    override val setFavoriteUseCase: SetFavoriteUseCase by lazy {
        SetFavoriteUseCase(favoritesRepository)
    }
}
