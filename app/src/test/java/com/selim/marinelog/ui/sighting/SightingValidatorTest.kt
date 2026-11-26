package com.selim.marinelog.ui.sighting

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SightingValidatorTest {

    private val now = 1_700_000_000_000L

    private fun validate(
        name: String = "Common dolphin",
        observedAt: Long = now,
        notes: String = "",
        lat: Double? = null,
        lon: Double? = null,
    ) = SightingValidator.validate(
        name, observedAt, notes, lat, lon, now
    )

    @Test
    fun validSightingWithoutLocation_isValid() {
        assertTrue(validate().isValid)
    }

    @Test
    fun blankName_afterTrim_isBlankError() {
        assertEquals(
            SpeciesNameError.BLANK,
            validate(name = "   ").speciesError
        )
    }

    @Test
    fun oneCharacterName_isTooShort() {
        assertEquals(
            SpeciesNameError.TOO_SHORT,
            validate(name = " a ").speciesError
        )
    }

    @Test
    fun eightyCharacterName_isValid_eightyOne_isTooLong() {
        assertNull(validate(name = "a".repeat(80)).speciesError)
        assertEquals(
            SpeciesNameError.TOO_LONG,
            validate(name = "a".repeat(81)).speciesError
        )
    }

    @Test
    fun futureObservedAt_isRejected_nowIsAccepted() {
        assertEquals(
            ObservedAtError.IN_FUTURE,
            validate(observedAt = now + 1).observedAtError
        )
        assertNull(validate(observedAt = now).observedAtError)
    }

    @Test
    fun notesOver500_isTooLong() {
        assertNull(validate(notes = "n".repeat(500)).notesError)
        assertEquals(
            NotesError.TOO_LONG,
            validate(notes = "n".repeat(501)).notesError
        )
    }

    @Test
    fun onlyOneCoordinate_isIncomplete() {
        assertEquals(
            LocationError.INCOMPLETE,
            validate(lat = 53.3).locationError
        )
        assertEquals(
            LocationError.INCOMPLETE,
            validate(lon = -6.1).locationError
        )
    }

    @Test
    fun outOfRangeCoordinates_areRejected_validOnesAccepted() {
        assertEquals(
            LocationError.OUT_OF_RANGE,
            validate(lat = 91.0, lon = 0.0).locationError
        )
        assertEquals(
            LocationError.OUT_OF_RANGE,
            validate(lat = 0.0, lon = -181.0).locationError
        )
        assertNull(
            validate(lat = 53.2934, lon = -6.1338).locationError
        )
    }
}