package com.selim.marinelog.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SightingDaoStatsTest {

    private lateinit var database: MarineLogDatabase
    private lateinit var dao: SightingDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            MarineLogDatabase::class.java
        ).allowMainThreadQueries().build()

        dao = database.sightingDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun entity(
        name: String,
        observedAt: Long
    ) = SightingEntity(
        speciesName = name,
        observedAt = observedAt,
        notes = null,
        latitude = null,
        longitude = null,
        createdAt = observedAt,
        updatedAt = observedAt,
    )

    @Test
    fun emptyDatabase_allStatisticsAreZero() = runBlocking<Unit> {
        assertEquals(0, dao.observeSightingCount().first())
        assertEquals(0, dao.observeSpeciesCount().first())
        assertTrue(dao.observeRecent(3).first().isEmpty())
    }

    @Test
    fun speciesCount_isDistinct_andIgnoresCase() = runBlocking<Unit> {
        dao.insert(entity("Grey seal", 1))
        dao.insert(entity("grey seal", 2))
        dao.insert(entity("Common dolphin", 3))

        assertEquals(3, dao.observeSightingCount().first())
        assertEquals(2, dao.observeSpeciesCount().first())
    }

    @Test
    fun recent_returnsThreeNewestByObservedDate() = runBlocking<Unit> {
        dao.insert(entity("A", 10))
        dao.insert(entity("B", 40))
        dao.insert(entity("C", 20))
        dao.insert(entity("D", 30))

        val recent = dao.observeRecent(3).first()

        assertEquals(
            listOf("B", "D", "C"),
            recent.map { it.speciesName }
        )
    }

    @Test
    fun observedAtBetween_includesStart_excludesEnd() = runBlocking<Unit> {
        listOf(99L, 100L, 150L, 200L).forEach {
            dao.insert(entity("X", it))
        }

        val times = dao.observeObservedAtBetween(
            100L, 200L
        ).first().sorted()

        assertEquals(listOf(100L, 150L), times)
    }

    @Test
    fun counts_updateAfterDeleteAndRestore() = runBlocking<Unit> {
        val id = dao.insert(entity("Basking shark", 5))
        val stored = dao.getById(id)!!

        dao.delete(stored)
        assertEquals(0, dao.observeSightingCount().first())

        dao.insert(stored)
        assertEquals(1, dao.observeSightingCount().first())
        assertEquals(1, dao.observeSpeciesCount().first())
    }
}