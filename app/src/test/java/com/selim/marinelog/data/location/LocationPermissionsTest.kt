package com.selim.marinelog.data.location

import android.Manifest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationPermissionsTest {

    @Test
    fun accessLevel_prefersPrecise_thenApproximate_thenNone() {
        assertEquals(
            LocationAccess.PRECISE,
            LocationPermissions.accessLevel(
                fineGranted = true,
                coarseGranted = true
            )
        )

        assertEquals(
            LocationAccess.APPROXIMATE,
            LocationPermissions.accessLevel(
                fineGranted = false,
                coarseGranted = true
            )
        )

        assertEquals(
            LocationAccess.NONE,
            LocationPermissions.accessLevel(
                fineGranted = false,
                coarseGranted = false
            )
        )
    }

    @Test
    fun dialogResult_approximateOnlyIsEnough() {
        val approximateOnly = mapOf(
            Manifest.permission.ACCESS_FINE_LOCATION to false,
            Manifest.permission.ACCESS_COARSE_LOCATION to true,
        )

        assertTrue(
            LocationPermissions.isAnyGranted(approximateOnly)
        )
    }

    @Test
    fun dialogResult_bothDeniedOrEmpty_isNotGranted() {
        val denied = mapOf(
            Manifest.permission.ACCESS_FINE_LOCATION to false,
            Manifest.permission.ACCESS_COARSE_LOCATION to false,
        )

        assertFalse(LocationPermissions.isAnyGranted(denied))
        assertFalse(LocationPermissions.isAnyGranted(emptyMap()))
    }

    @Test
    fun bothPermissionsAreRequestedTogether() {
        assertEquals(2, LocationPermissions.ALL.size)

        assertTrue(
            Manifest.permission.ACCESS_COARSE_LOCATION
                    in LocationPermissions.ALL
        )

        assertTrue(
            Manifest.permission.ACCESS_FINE_LOCATION
                    in LocationPermissions.ALL
        )
    }

    @Test
    fun preflight_reportsMissingPermissionBeforeDisabledServices() {
        assertEquals(
            LocationResult.PermissionMissing,
            locationPreflight(
                LocationAccess.NONE,
                servicesEnabled = false
            )
        )

        assertEquals(
            LocationResult.ServicesDisabled,
            locationPreflight(
                LocationAccess.APPROXIMATE,
                servicesEnabled = false
            )
        )

        assertNull(
            locationPreflight(
                LocationAccess.PRECISE,
                servicesEnabled = true
            )
        )
    }
}