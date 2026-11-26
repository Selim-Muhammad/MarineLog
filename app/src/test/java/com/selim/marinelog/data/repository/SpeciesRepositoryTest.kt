package com.selim.marinelog.data.repository

import com.selim.marinelog.data.remote.AphiaRecordDto
import com.selim.marinelog.data.remote.ClassificationDto
import com.selim.marinelog.data.remote.WormsApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class SpeciesRepositoryTest {

    private class FakeWormsApi(
        val onVernacular: suspend (String) -> Response<List<AphiaRecordDto>> =
            { Response.success(emptyList()) },

        val onRecord: suspend (Int) -> Response<AphiaRecordDto> =
            { Response.success<AphiaRecordDto>(204, null) },

        val onClassification: suspend (Int) -> Response<ClassificationDto> =
            { Response.success<ClassificationDto>(204, null) },
    ) : WormsApi {

        var vernacularCalls = 0

        override suspend fun recordsByVernacular(
            vernacular: String,
            like: Boolean,
            offset: Int
        ) = onVernacular(vernacular).also {
            vernacularCalls++
        }

        override suspend fun recordById(aphiaId: Int) =
            onRecord(aphiaId)

        override suspend fun classificationById(aphiaId: Int) =
            onClassification(aphiaId)
    }

    private val dolphin = AphiaRecordDto(
        aphiaId = 137094,
        scientificName = "Delphinus delphis",
        validAphiaId = 137094,
        validName = "Delphinus delphis",
        phylum = "Chordata",
        className = "Mammalia",
        isMarine = 1,
    )

    private fun repo(api: WormsApi) =
        SpeciesRepository(api, Dispatchers.Unconfined)

    private fun failureReason(
        result: ApiResult<*>
    ): FailureReason {
        assertTrue(
            "Expected Failure but was $result",
            result is ApiResult.Failure
        )

        return (result as ApiResult.Failure).reason
    }

    @Test
    fun search_http204_isEmptySuccess() = runBlocking {
        val result = repo(
            FakeWormsApi(
                onVernacular = {
                    Response.success<List<AphiaRecordDto>>(204, null)
                }
            )
        ).searchByCommonName("xyz")

        assertEquals(ApiResult.Success(emptyList<Any>()), result)
    }

    @Test
    fun search_success_returnsMarineSummaries_andTrimsQuery() = runBlocking {
        var sentQuery = ""

        val api = FakeWormsApi(
            onVernacular = { q ->
                sentQuery = q
                Response.success(listOf(dolphin))
            }
        )

        val result = repo(api).searchByCommonName("  dolphin  ")

        assertEquals("dolphin", sentQuery)
        assertEquals(1, (result as ApiResult.Success).value.size)
        assertEquals(1, api.vernacularCalls)
    }

    @Test
    fun search_httpError_isServerFailureWithCode() = runBlocking {
        val api = FakeWormsApi(
            onVernacular = {
                Response.error(500, "oops".toResponseBody(null))
            }
        )

        val result = repo(api).searchByCommonName("dolphin")

        assertEquals(FailureReason.SERVER, failureReason(result))
        assertEquals(500, (result as ApiResult.Failure).httpCode)
    }

    @Test
    fun search_noConnection_isOffline() = runBlocking {
        val api = FakeWormsApi(
            onVernacular = { throw IOException("no network") }
        )

        assertEquals(
            FailureReason.OFFLINE,
            failureReason(repo(api).searchByCommonName("dolphin"))
        )
    }

    @Test
    fun search_timeout_isTimeout() = runBlocking {
        val api = FakeWormsApi(
            onVernacular = { throw SocketTimeoutException("timeout") }
        )

        assertEquals(
            FailureReason.TIMEOUT,
            failureReason(repo(api).searchByCommonName("dolphin"))
        )
    }

    @Test
    fun search_malformedJson_isMalformed() = runBlocking {
        val api = FakeWormsApi(
            onVernacular = { throw SerializationException("bad json") }
        )

        assertEquals(
            FailureReason.MALFORMED,
            failureReason(repo(api).searchByCommonName("dolphin"))
        )
    }

    @Test
    fun detail_http204_isNotFound() = runBlocking {
        assertEquals(
            FailureReason.NOT_FOUND,
            failureReason(repo(FakeWormsApi()).getSpeciesDetail(1))
        )
    }

    @Test
    fun detail_classificationFailure_stillReturnsDetailWithFallbackRanks() = runBlocking {
        val api = FakeWormsApi(
            onRecord = {
                Response.success(dolphin.copy(kingdom = "Animalia"))
            },
            onClassification = {
                throw IOException("classification down")
            },
        )

        val result = repo(api)
            .getSpeciesDetail(137094) as ApiResult.Success

        assertEquals("Delphinus delphis", result.value.scientificName)
        assertEquals("Animalia", result.value.classification.first().name)
    }
}
