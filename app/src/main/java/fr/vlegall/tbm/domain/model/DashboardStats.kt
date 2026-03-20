package fr.vlegall.tbm.domain.model

data class DashboardStats(
    val totalStations: Int,
    val totalBikes: Int,
    val totalFreePlaces: Int,
    val activeStations: Int,
    val unavailableStations: Int
)
