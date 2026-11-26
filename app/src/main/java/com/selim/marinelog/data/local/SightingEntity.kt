package com.selim.marinelog.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sightings",
    indices = [
        Index(value = ["observedAt"]),
        Index(value = ["speciesName"]),
    ],
)
data class SightingEntity(
    @PrimaryKey(autoGenerate = true)
    val sightingId: Long = 0,
    val speciesName: String,
    val observedAt: Long,
    val notes: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val createdAt: Long,
    val updatedAt: Long,
)