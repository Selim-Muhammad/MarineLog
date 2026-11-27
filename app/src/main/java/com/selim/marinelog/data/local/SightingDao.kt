package com.selim.marinelog.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SightingDao {

    @Query(
        """
        SELECT * FROM sightings
        WHERE (:query = ''
               OR speciesName LIKE '%' || :query || '%' ESCAPE '\'
               OR notes LIKE '%' || :query || '%' ESCAPE '\')
          AND observedAt >= :fromMillis
          AND (:withLocationOnly = 0 OR (latitude IS NOT NULL AND longitude IS NOT NULL))
        ORDER BY observedAt DESC, sightingId DESC
        """
    )
    fun observeSightings(
        query: String,
        fromMillis: Long,
        withLocationOnly: Boolean,
    ): Flow<List<SightingEntity>>

    @Query("SELECT * FROM sightings WHERE sightingId = :id")
    suspend fun getById(id: Long): SightingEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(sighting: SightingEntity): Long

    @Update
    suspend fun update(sighting: SightingEntity): Int

    @Delete
    suspend fun delete(sighting: SightingEntity): Int

    @Query("SELECT COUNT(*) FROM sightings")
    fun observeSightingCount(): Flow<Int>

    @Query("SELECT COUNT(DISTINCT LOWER(speciesName)) FROM sightings")
    fun observeSpeciesCount(): Flow<Int>

    @Query(
        """
        SELECT * FROM sightings
        ORDER BY observedAt DESC, sightingId DESC
        LIMIT :limit
        """
    )
    fun observeRecent(limit: Int): Flow<List<SightingEntity>>

    @Query(
        """
        SELECT observedAt FROM sightings
        WHERE observedAt >= :fromMillis AND observedAt < :untilMillis
        """
    )
    fun observeObservedAtBetween(
        fromMillis: Long,
        untilMillis: Long,
    ): Flow<List<Long>>
}