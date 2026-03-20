package fr.vlegall.tbm.domain.model

data class Station(
    val recordId: String,
    val datasetId: String?,
    val recordTimestamp: String?,
    val nom: String,
    val etat: String,
    val nbVelos: Int,
    val nbPlaces: Int,
    val commune: String?,
    val insee: String?,
    val codeCommune: String?,
    val ident: Int?,
    val gid: Int?,
    val type: String?,
    val nbClassiq: String?,
    val nbElec: Int?,
    val cdate: String?,
    val mdate: String?,
    val geoPoint2d: List<Double>?,
    val geometryCoordinates: List<Double>?
) {
    val stableId: String
        get() = ident?.toString() ?: recordId

    fun matchesAnyId(ids: Set<String>): Boolean {
        return ids.any { it == stableId || it == recordId }
    }
}
