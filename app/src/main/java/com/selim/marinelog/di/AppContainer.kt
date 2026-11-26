package com.selim.marinelog.di

import android.content.Context
import androidx.room.Room
import com.selim.marinelog.data.local.MarineLogDatabase
import com.selim.marinelog.data.location.FusedLocationRepository
import com.selim.marinelog.data.location.LocationRepository
import com.selim.marinelog.data.remote.WormsApi
import com.selim.marinelog.data.remote.WormsJson
import com.selim.marinelog.data.repository.SightingRepository
import com.selim.marinelog.data.repository.SpeciesRepository
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val database: MarineLogDatabase by lazy {
        Room.databaseBuilder(
            appContext,
            MarineLogDatabase::class.java,
            DATABASE_NAME
        ).build()
    }

    val sightingRepository: SightingRepository by lazy {
        SightingRepository(database.sightingDao())
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(
                NETWORK_TIMEOUT_SECONDS,
                TimeUnit.SECONDS
            )
            .readTimeout(
                NETWORK_TIMEOUT_SECONDS,
                TimeUnit.SECONDS
            )
            .callTimeout(
                NETWORK_TIMEOUT_SECONDS,
                TimeUnit.SECONDS
            )
            .build()
    }

    private val wormsApi: WormsApi by lazy {
        Retrofit.Builder()
            .baseUrl(WormsApi.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(
                WormsJson.instance.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
            .create(WormsApi::class.java)
    }

    val speciesRepository: SpeciesRepository by lazy {
        SpeciesRepository(wormsApi)
    }

    val locationRepository: LocationRepository by lazy {
        FusedLocationRepository(appContext)
    }

    private companion object {
        const val DATABASE_NAME = "marinelog.db"
        const val NETWORK_TIMEOUT_SECONDS = 10L
    }
}