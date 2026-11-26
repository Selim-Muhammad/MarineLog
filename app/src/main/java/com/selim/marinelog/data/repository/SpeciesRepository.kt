package com.selim.marinelog.data.repository

import android.util.Log
import com.selim.marinelog.data.remote.WormsApi
import com.selim.marinelog.data.remote.flatten
import com.selim.marinelog.data.remote.toDetailOrNull
import com.selim.marinelog.data.remote.toMarineSummaries
import com.selim.marinelog.model.SpeciesDetail
import com.selim.marinelog.model.SpeciesSummary
import com.selim.marinelog.model.TaxonRank
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import java.io.IOException
import java.io.InterruptedIOException

sealed interface ApiResult<out T> {
    data class Success<T>(
        val value: T
    ) : ApiResult<T>

    data class Failure(
        val reason: FailureReason,
        val httpCode: Int? = null
    ) : ApiResult<Nothing>
}

enum class FailureReason {
    OFFLINE,
    TIMEOUT,
    SERVER,
    MALFORMED,
    NOT_FOUND
}

class SpeciesRepository(
    private val api: WormsApi,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {

    suspend fun searchByCommonName(
        query: String
    ): ApiResult<List<SpeciesSummary>> =
        withContext(ioDispatcher) {
            safeCall {
                val response = api.recordsByVernacular(
                    vernacular = query.trim(),
                    like = true,
                    offset = 1
                )

                when {
                    response.code() == HTTP_NO_CONTENT ->
                        ApiResult.Success(emptyList())

                    !response.isSuccessful ->
                        httpFailure(response.code())

                    else ->
                        ApiResult.Success(
                            response.body().orEmpty().toMarineSummaries()
                        )
                }
            }
        }

    suspend fun getSpeciesDetail(
        aphiaId: Int
    ): ApiResult<SpeciesDetail> =
        withContext(ioDispatcher) {
            safeCall {
                coroutineScope {
                    val recordCall = async {
                        api.recordById(aphiaId)
                    }

                    val classificationCall = async {
                        fetchClassificationOrNull(aphiaId)
                    }

                    val response = recordCall.await()

                    when {
                        response.code() == HTTP_NO_CONTENT -> {
                            classificationCall.cancel()
                            ApiResult.Failure(FailureReason.NOT_FOUND)
                        }

                        !response.isSuccessful -> {
                            classificationCall.cancel()
                            httpFailure(response.code())
                        }

                        else -> {
                            val detail = response.body()
                                ?.toDetailOrNull(classificationCall.await())

                            if (detail == null) {
                                ApiResult.Failure(FailureReason.NOT_FOUND)
                            } else {
                                ApiResult.Success(detail)
                            }
                        }
                    }
                }
            }
        }

    private suspend fun fetchClassificationOrNull(
        aphiaId: Int
    ): List<TaxonRank>? =
        try {
            val response = api.classificationById(aphiaId)

            if (response.isSuccessful) {
                response.body()?.flatten()
            } else {
                logError("Classification HTTP ${response.code()}")
                null
            }
        } catch (e: IOException) {
            logError("Classification network failure", e)
            null
        } catch (e: SerializationException) {
            logError("Classification decoding failure", e)
            null
        }

    private inline fun <T> safeCall(
        block: () -> ApiResult<T>
    ): ApiResult<T> =
        try {
            block()
        } catch (e: InterruptedIOException) {
            logError("WoRMS request timed out", e)
            ApiResult.Failure(FailureReason.TIMEOUT)
        } catch (e: IOException) {
            logError("WoRMS network failure", e)
            ApiResult.Failure(FailureReason.OFFLINE)
        } catch (e: SerializationException) {
            logError("WoRMS decoding failure", e)
            ApiResult.Failure(FailureReason.MALFORMED)
        }

    private fun httpFailure(code: Int): ApiResult.Failure {
        logError("WoRMS HTTP error: $code")
        return ApiResult.Failure(FailureReason.SERVER, code)
    }

    private fun logError(message: String, error: Throwable? = null) {
        try {
            Log.e(TAG, message, error)
        } catch (_: RuntimeException) {
            // Android logging is unavailable in local JVM tests.
        }
    }

    private companion object {
        const val HTTP_NO_CONTENT = 204
        const val TAG = "SpeciesRepository"
    }
}