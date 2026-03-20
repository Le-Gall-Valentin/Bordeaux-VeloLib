package fr.vlegall.tbm.data.repository

import fr.vlegall.tbm.data.remote.api.VeloApi
import fr.vlegall.tbm.data.remote.model.ExploreGeoPointDto
import fr.vlegall.tbm.data.remote.model.ExploreGeoShapeDto
import fr.vlegall.tbm.data.remote.model.ExploreGeometryDto
import fr.vlegall.tbm.data.remote.model.ExploreRecordDto
import fr.vlegall.tbm.data.remote.model.ExploreRecordsResponseDto
import fr.vlegall.tbm.domain.model.UserLocation
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StationRepositoryImplTest {

    @Test
    fun `getStations uses explore v2 query params and maps records`() = runTest {
        val api = FakeVeloApi { request ->
            assertEquals(10, request.limit)
            assertEquals(20, request.offset)
            assertEquals("search(\"Hotel\")", request.where)
            assertEquals("nbvelos desc, ident asc", request.orderBy)
            assertEquals("recordid, *", request.select)
            assertNull(request.refine)
            ExploreRecordsResponseDto(
                results = listOf(record(recordId = "rec-1", ident = 12, nom = "Hotel de Ville"))
            )
        }
        val repository = StationRepositoryImpl(api)

        val result = repository.getStations(
            rows = 10,
            start = 20,
            query = "Hotel",
            sort = "-nbvelos",
            forceRefresh = true
        )

        assertEquals(1, api.requests.size)
        assertEquals("rec-1", result.single().recordId)
        assertEquals("ci_vcub_p", result.single().datasetId)
        assertEquals(listOf(44.84, -0.58), result.single().geoPoint2d)
        assertEquals(listOf(-0.58, 44.84), result.single().geometryCoordinates)
    }

    @Test
    fun `getStationsByDistance uses distance ordering on explore v2`() = runTest {
        val location = UserLocation(latitude = 44.8378, longitude = -0.5792)
        val api = FakeVeloApi { request ->
            assertEquals(10, request.limit)
            assertEquals(0, request.offset)
            assertEquals("search(\"Meriadeck\")", request.where)
            assertEquals(
                "distance(geo_point_2d, geom'POINT(-0.5792 44.8378)') asc, ident asc",
                request.orderBy
            )
            assertEquals("recordid, *", request.select)
            assertNull(request.refine)
            ExploreRecordsResponseDto(results = listOf(record(recordId = "near-1", ident = 1)))
        }
        val repository = StationRepositoryImpl(api)

        val result = repository.getStationsByDistance(
            rows = 10,
            start = 0,
            query = "Meriadeck",
            userLocation = location,
            forceRefresh = true
        )

        assertEquals(listOf("near-1"), result.map { it.recordId })
    }

    @Test
    fun `getStationDetail queries explore v2 with refine on recordid`() = runTest {
        val api = FakeVeloApi { request ->
            assertEquals(1, request.limit)
            assertEquals("recordid:rec-42", request.refine)
            assertEquals("recordid, *", request.select)
            ExploreRecordsResponseDto(results = listOf(record(recordId = "rec-42", ident = 42)))
        }
        val repository = StationRepositoryImpl(api)

        val result = repository.getStationDetail("rec-42", forceRefresh = true)

        requireNotNull(result)
        assertEquals(42, result.ident)
        assertEquals(1, api.requests.size)
    }

    @Test
    fun `getStations reuses full cache slices after full load`() = runTest {
        val api = FakeVeloApi { request ->
            when (request.offset) {
                0 -> ExploreRecordsResponseDto(
                    results = List(100) { index ->
                        record(recordId = "rec-${index + 1}", ident = index + 1)
                    }
                )

                100 -> ExploreRecordsResponseDto(
                    results = listOf(record(recordId = "rec-101", ident = 101))
                )

                else -> ExploreRecordsResponseDto()
            }
        }
        val repository = StationRepositoryImpl(api)

        repository.getAllStations(query = null, sort = null, forceRefresh = false)
        val page = repository.getStations(
            rows = 10,
            start = 0,
            query = null,
            sort = null,
            forceRefresh = false
        )

        assertEquals(2, api.requests.size)
        assertEquals((1..10).map { "rec-$it" }, page.map { it.recordId })
    }

    private class FakeVeloApi(
        private val handler: (Request) -> ExploreRecordsResponseDto
    ) : VeloApi {
        val requests = mutableListOf<Request>()

        override suspend fun getStations(
            limit: Int,
            offset: Int,
            where: String?,
            orderBy: String?,
            refine: String?,
            select: String
        ): ExploreRecordsResponseDto {
            val request = Request(
                limit = limit,
                offset = offset,
                where = where,
                orderBy = orderBy,
                refine = refine,
                select = select
            )
            requests += request
            return handler(request)
        }
    }

    private data class Request(
        val limit: Int,
        val offset: Int,
        val where: String?,
        val orderBy: String?,
        val refine: String?,
        val select: String
    )

    private fun record(
        recordId: String,
        ident: Int,
        nom: String = "Station"
    ) = ExploreRecordDto(
        recordid = recordId,
        geo_point_2d = ExploreGeoPointDto(lat = 44.84, lon = -0.58),
        geo_shape = ExploreGeoShapeDto(
            type = "Feature",
            geometry = ExploreGeometryDto(
                coordinates = listOf(-0.58, 44.84),
                type = "Point"
            )
        ),
        commune = "Bordeaux",
        insee = "33063",
        code_commune = "33063",
        ident = ident,
        gid = ident,
        type = "VLS",
        nom = nom,
        etat = "CONNECTEE",
        nbplaces = 8,
        nbvelos = 2,
        nbelec = 1,
        nbclassiq = "1",
        cdate = "2024-01-01T00:00:00+00:00",
        mdate = "2026-03-20T09:42:00+00:00",
        geom_o = "0"
    )
}
