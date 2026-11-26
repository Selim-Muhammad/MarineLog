package com.selim.marinelog.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.cancellation.CancellationException

class FusedLocationRepository(
    context: Context,
    private val timeoutMillis: Long = DEFAULT_TIMEOUT_MILLIS,
) : LocationRepository {

    private val appContext = context.applicationContext

    private val client: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(appContext)
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): LocationResult {
        val access = appContext.currentLocationAccess()

        locationPreflight(access, isLocationEnabled())?.let {
            return it
        }

        val request = CurrentLocationRequest.Builder()
            .setPriority(
                if (access == LocationAccess.PRECISE)
                    Priority.PRIORITY_HIGH_ACCURACY
                else
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY
            )
            .setMaxUpdateAgeMillis(MAX_LOCATION_AGE_MILLIS)
            .build()

        val tokenSource = CancellationTokenSource()

        return try {
            withTimeoutOrNull(timeoutMillis) {
                val location = client
                    .getCurrentLocation(request, tokenSource.token)
                    .await(tokenSource)

                if (location == null) {
                    LocationResult.Unavailable
                } else {
                    LocationResult.Success(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        accuracyMeters = if (location.hasAccuracy())
                            location.accuracy
                        else null,
                        isApproximate =
                            access == LocationAccess.APPROXIMATE,
                    )
                }
            } ?: LocationResult.Timeout

        } catch (e: SecurityException) {
            LocationResult.PermissionMissing

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            LocationResult.Unavailable

        } finally {
            tokenSource.cancel()
        }
    }

    private fun isLocationEnabled(): Boolean =
        appContext.getSystemService(LocationManager::class.java)
            ?.isLocationEnabled == true

    private companion object {
        const val DEFAULT_TIMEOUT_MILLIS = 10_000L
        const val MAX_LOCATION_AGE_MILLIS = 30_000L
    }
}

fun Context.currentLocationAccess(): LocationAccess =
    LocationPermissions.accessLevel(
        fineGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED,

        coarseGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED,
    )