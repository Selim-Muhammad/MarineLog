package com.selim.marinelog.data.repository

import com.selim.marinelog.data.local.SightingDao
import com.selim.marinelog.data.local.SightingEntity
import com.selim.marinelog.model.Sighting
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SightingRepository(private val dao: SightingDao) {

    fun observeSightings(
        query: String,
        fromMillis: Long,
        withLocationOnly: Boolean,
    ): Flow<List<Sighting>> =
        dao.observeSightings(
            query = escapeLike(query.trim()),
            fromMillis = fromMillis,
            withLocationOnly = withLocationOnly,
        ).map { rows -> rows.map { it.toSighting() } }

    suspend fun getSighting(id: Long): Sighting? =
        dao.getById(id)?.toSighting()

    suspend fun addSighting(
        speciesName: String,
        observedAt: Long,
        notes: String?,
        latitude: Double?,
        longitude: Double?,
        nowMillis: Long,
    ): Long = dao.insert(
        SightingEntity(
            speciesName = speciesName,
            observedAt = observedAt,
            notes = notes,
            latitude = latitude,
            longitude = longitude,
            createdAt = nowMillis,
            updatedAt = nowMillis,
        )
    )

    suspend fun updateSighting(sighting: Sighting): Boolean =
        dao.update(sighting.toEntity()) > 0

    suspend fun deleteSighting(sighting: Sighting): Boolean =
        dao.delete(sighting.toEntity()) > 0

    suspend fun restoreSighting(sighting: Sighting) {
        dao.insert(sighting.toEntity())
    }

    fun observeSightingCount(): Flow<Int> =
        dao.observeSightingCount()

    fun observeSpeciesCount(): Flow<Int> =
        dao.observeSpeciesCount()

    fun observeRecentSightings(limit: Int): Flow<List<Sighting>> =
        dao.observeRecent(limit).map { rows -> rows.map { it.toSighting() } }

    fun observeObservedAtBetween(
        fromMillis: Long,
        untilMillis: Long,
    ): Flow<List<Long>> =
        dao.observeObservedAtBetween(fromMillis, untilMillis)

    private fun escapeLike(text: String): String =
        text.replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")
}

private fun SightingEntity.toSighting() = Sighting(
    id = sightingId,
    speciesName = speciesName,
    observedAt = observedAt,
    notes = notes,
    latitude = latitude,
    longitude = longitude,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

private fun Sighting.toEntity() = SightingEntity(
    sightingId = id,
    speciesName = speciesName,
    observedAt = observedAt,
    notes = notes,
    latitude = latitude,
    longitude = longitude,
    createdAt = createdAt,
    updatedAt = updatedAt,
)