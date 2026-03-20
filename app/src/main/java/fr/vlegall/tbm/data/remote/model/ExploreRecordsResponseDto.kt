package fr.vlegall.tbm.data.remote.model

data class ExploreRecordsResponseDto(
    val results: List<ExploreRecordDto> = emptyList(),
    val total_count: Int = 0
)

data class ExploreRecordDto(
    val recordid: String,
    val geo_point_2d: ExploreGeoPointDto? = null,
    val geo_shape: ExploreGeoShapeDto? = null,
    val commune: String? = null,
    val insee: String? = null,
    val code_commune: String? = null,
    val ident: Int? = null,
    val gid: Int? = null,
    val type: String? = null,
    val nom: String? = null,
    val etat: String? = null,
    val nbplaces: Int? = null,
    val nbvelos: Int? = null,
    val nbelec: Int? = null,
    val nbclassiq: String? = null,
    val cdate: String? = null,
    val mdate: String? = null,
    val geom_o: String? = null
)

data class ExploreGeoPointDto(
    val lat: Double? = null,
    val lon: Double? = null
)

data class ExploreGeoShapeDto(
    val type: String? = null,
    val geometry: ExploreGeometryDto? = null
)

data class ExploreGeometryDto(
    val coordinates: List<Double>? = null,
    val type: String? = null
)
