package com.selim.marinelog.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [SightingEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class MarineLogDatabase : RoomDatabase() {
    abstract fun sightingDao(): SightingDao
}