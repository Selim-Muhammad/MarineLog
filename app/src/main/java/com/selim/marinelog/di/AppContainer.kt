package com.selim.marinelog.di

import android.content.Context
import androidx.room.Room
import com.selim.marinelog.data.local.MarineLogDatabase
import com.selim.marinelog.data.repository.SightingRepository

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

    private companion object {
        const val DATABASE_NAME = "marinelog.db"
    }
}