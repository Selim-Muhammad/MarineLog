package com.selim.marinelog.ui.sighting

import com.selim.marinelog.data.location.LocationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationCaptureMappingTest {

    @Test
    fun everyFailureMapsToAUserFacingError() {
        assertEquals(
            LocationCaptureError.PERMISSION_DENIED,
            LocationResult.PermissionMissing.toCaptureError()
        )

        assertEquals(
            LocationCaptureError.SERVICES_DISABLED,
            LocationResult.ServicesDisabled.toCaptureError()
        )

        assertEquals(
            LocationCaptureError.UNAVAILABLE,
            LocationResult.Unavailable.toCaptureError()
        )

        assertEquals(
            LocationCaptureError.TIMEOUT,
            LocationResult.Timeout.toCaptureError()
        )
    }

    @Test
    fun successHasNoError() {
        assertNull(
            LocationResult.Success(
                latitude = 53.2934,
                longitude = -6.1338,
                accuracyMeters = 25f,
                isApproximate = false
            ).toCaptureError()
        )
    }

    @Test
    fun capturedCoordinatesPassExistingValidation() {
        val result = SightingValidator.validate(
            speciesName = "Harbour porpoise",
            observedAt = 0L,
            notes = "",
            latitude = 53.2934,
            longitude = -6.1338,
            nowMillis = 1L,
        )

        assertTrue(result.isValid)
    }
}