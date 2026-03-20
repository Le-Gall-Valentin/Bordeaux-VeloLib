package fr.vlegall.tbm.data.remote.api

import fr.vlegall.tbm.data.remote.model.ExploreRecordsResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface VeloApi {
    @GET("api/explore/v2.1/catalog/datasets/ci_vcub_p/records")
    suspend fun getStations(
        @Query("limit") limit: Int = 10,
        @Query("offset") offset: Int = 0,
        @Query("where") where: String? = null,
        @Query("order_by") orderBy: String? = null,
        @Query("refine") refine: String? = null,
        @Query("select") select: String = RECORD_SELECT
    ): ExploreRecordsResponseDto

    private companion object {
        private const val RECORD_SELECT = "recordid, *"
    }
}
