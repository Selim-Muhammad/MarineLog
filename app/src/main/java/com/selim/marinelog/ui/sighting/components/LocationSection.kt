package com.selim.marinelog.ui.sighting.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.selim.marinelog.R
import com.selim.marinelog.ui.sighting.LocationCaptureError
import com.selim.marinelog.ui.sighting.LocationCaptureState
import kotlin.math.roundToInt

@Composable
internal fun LocationSection(
    latitude: Double?,
    longitude: Double?,
    capture: LocationCaptureState,
    @StringRes validationErrorRes: Int?,
    enabled: Boolean,
    onUseCurrentLocation: () -> Unit,
    onCancelLocation: () -> Unit,
    onRemoveLocation: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasLocation = latitude != null && longitude != null

    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LocationHeader(hasLocation = hasLocation)

            if (latitude != null && longitude != null) {
                CapturedLocation(
                    latitude = latitude,
                    longitude = longitude,
                    capture = capture,
                )
            } else {
                Text(
                    text = stringResource(R.string.location_optional_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (capture.isLocating) {
                LocatingRow(onCancelLocation = onCancelLocation)
            } else {
                capture.error?.let { error ->
                    LocationErrorMessage(
                        error = error,
                        enabled = enabled,
                        onOpenAppSettings = onOpenAppSettings,
                        onOpenLocationSettings = onOpenLocationSettings,
                    )
                }

                LocationActions(
                    hasLocation = hasLocation,
                    enabled = enabled,
                    onUseCurrentLocation = onUseCurrentLocation,
                    onRemoveLocation = onRemoveLocation,
                )
            }

            if (validationErrorRes != null) {
                Text(
                    text = stringResource(validationErrorRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.semantics {
                        liveRegion = LiveRegionMode.Polite
                    },
                )
            }
        }
    }
}

@Composable
private fun LocationHeader(hasLocation: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            painter = painterResource(
                if (hasLocation) R.drawable.ic_location_on
                else R.drawable.ic_location_off
            ),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )

        Text(
            text = stringResource(R.string.section_location),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
private fun CapturedLocation(
    latitude: Double,
    longitude: Double,
    capture: LocationCaptureState,
) {
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) {
            liveRegion = LiveRegionMode.Polite
        },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(
                R.string.coordinates_format,
                latitude,
                longitude
            ),
            style = MaterialTheme.typography.bodyLarge,
        )

        capture.accuracyMeters?.let { accuracy ->
            Text(
                text = stringResource(
                    R.string.location_accuracy,
                    accuracy.roundToInt()
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (capture.isApproximate) {
            Text(
                text = stringResource(R.string.location_approximate),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LocatingRow(onCancelLocation: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics {
            liveRegion = LiveRegionMode.Polite
        },
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.dp,
        )

        Spacer(Modifier.width(12.dp))

        Text(
            text = stringResource(R.string.location_locating),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )

        TextButton(onClick = onCancelLocation) {
            Text(stringResource(R.string.cancel))
        }
    }
}

@Composable
private fun LocationErrorMessage(
    error: LocationCaptureError,
    enabled: Boolean,
    onOpenAppSettings: () -> Unit,
    onOpenLocationSettings: () -> Unit,
) {
    Text(
        text = stringResource(error.messageRes()),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.semantics {
            liveRegion = LiveRegionMode.Polite
        },
    )

    when (error) {
        LocationCaptureError.PERMISSION_DENIED ->
            TextButton(
                onClick = onOpenAppSettings,
                enabled = enabled
            ) {
                Text(stringResource(R.string.action_app_settings))
            }

        LocationCaptureError.SERVICES_DISABLED ->
            TextButton(
                onClick = onOpenLocationSettings,
                enabled = enabled
            ) {
                Text(stringResource(R.string.action_location_settings))
            }

        LocationCaptureError.UNAVAILABLE,
        LocationCaptureError.TIMEOUT -> Unit
    }
}

@Composable
private fun LocationActions(
    hasLocation: Boolean,
    enabled: Boolean,
    onUseCurrentLocation: () -> Unit,
    onRemoveLocation: () -> Unit,
) {
    OutlinedButton(
        onClick = onUseCurrentLocation,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_my_location),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )

        Spacer(Modifier.width(8.dp))

        Text(
            stringResource(
                if (hasLocation) R.string.action_update_location
                else R.string.action_use_current_location
            )
        )
    }

    if (hasLocation) {
        TextButton(
            onClick = onRemoveLocation,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.action_remove_location))
        }
    }
}