package com.selim.marinelog.data.remote

import kotlinx.serialization.json.Json
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface WormsApi {

    @GET("AphiaRecordsByVernacular/{vernacular}")
    suspend fun recordsByVernacular(
        @Path("vernacular") vernacular: String,
        @Query("like") like: Boolean,
        @Query("offset") offset: Int,
    ): Response<List<AphiaRecordDto>>

    @GET("AphiaRecordByAphiaID/{id}")
    suspend fun recordById(
        @Path("id") aphiaId: Int
    ): Response<AphiaRecordDto>

    @GET("AphiaClassificationByAphiaID/{id}")
    suspend fun classificationById(
        @Path("id") aphiaId: Int
    ): Response<ClassificationDto>

    companion object {
        const val BASE_URL = "https://www.marinespecies.org/rest/"
    }
}

object WormsJson {
    val instance: Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }
}