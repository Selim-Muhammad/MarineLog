package com.selim.marinelog.ui.sighting.components

import androidx.annotation.StringRes
import com.selim.marinelog.R
import com.selim.marinelog.ui.sighting.LocationCaptureError
import com.selim.marinelog.ui.sighting.LocationError
import com.selim.marinelog.ui.sighting.NotesError
import com.selim.marinelog.ui.sighting.ObservedAtError
import com.selim.marinelog.ui.sighting.SpeciesNameError

@StringRes
internal fun SpeciesNameError.messageRes(): Int = when (this) {
    SpeciesNameError.BLANK -> R.string.error_species_blank
    SpeciesNameError.TOO_SHORT -> R.string.error_species_too_short
    SpeciesNameError.TOO_LONG -> R.string.error_species_too_long
}

@StringRes
internal fun ObservedAtError.messageRes(): Int = when (this) {
    ObservedAtError.IN_FUTURE -> R.string.error_observed_in_future
}

@StringRes
internal fun NotesError.messageRes(): Int = when (this) {
    NotesError.TOO_LONG -> R.string.error_notes_too_long
}

@StringRes
internal fun LocationError.messageRes(): Int = when (this) {
    LocationError.INCOMPLETE -> R.string.error_location_incomplete
    LocationError.OUT_OF_RANGE -> R.string.error_location_out_of_range
}

@StringRes
internal fun LocationCaptureError.messageRes(): Int = when (this) {
    LocationCaptureError.PERMISSION_DENIED -> R.string.location_error_permission
    LocationCaptureError.SERVICES_DISABLED -> R.string.location_error_disabled
    LocationCaptureError.UNAVAILABLE -> R.string.location_error_unavailable
    LocationCaptureError.TIMEOUT -> R.string.location_error_timeout
}