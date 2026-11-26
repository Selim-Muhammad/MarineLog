package com.selim.marinelog.model

data class Sighting(
    val id: Long,
    val speciesName: String,
    val observedAt: Long,
    val notes: String?,
    val latitude: Double?,
    val longitude: Double?,
    val createdAt: Long,
    val updatedAt: Long,
) {
    val hasLocation: Boolean
        get() = latitude != null && longitude != null
}