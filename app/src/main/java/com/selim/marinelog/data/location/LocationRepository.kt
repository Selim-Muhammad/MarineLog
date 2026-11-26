package com.selim.marinelog.data.location

import android.Manifest

interface LocationRepository {
    suspend fun getCurrentLocation(): LocationResult
}

sealed interface LocationResult {

    data class Success(
        val latitude: Double,
        val longitude: Double,
        val accuracyMeters: Float?,
        val isApproximate: Boolean,
    ) : LocationResult

    data object PermissionMissing : LocationResult
    data object ServicesDisabled : LocationResult
    data object Unavailable : LocationResult
    data object Timeout : LocationResult
}

enum class LocationAccess {
    PRECISE,
    APPROXIMATE,
    NONE
}

object LocationPermissions {

    val ALL: Array<String> = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    )

    fun accessLevel(
        fineGranted: Boolean,
        coarseGranted: Boolean
    ): LocationAccess = when {
        fineGranted -> LocationAccess.PRECISE
        coarseGranted -> LocationAccess.APPROXIMATE
        else -> LocationAccess.NONE
    }

    fun isAnyGranted(
        results: Map<String, Boolean>
    ): Boolean =
        results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
}

fun locationPreflight(
    access: LocationAccess,
    servicesEnabled: Boolean
): LocationResult? = when {
    access == LocationAccess.NONE ->
        LocationResult.PermissionMissing

    !servicesEnabled ->
        LocationResult.ServicesDisabled

    else -> null
}