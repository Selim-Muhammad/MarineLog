package com.selim.marinelog.ui.sighting

object SightingValidator {
    const val SPECIES_NAME_MIN = 2
    const val SPECIES_NAME_MAX = 80
    const val NOTES_MAX = 500

    fun validate(
        speciesName: String,
        observedAt: Long,
        notes: String,
        latitude: Double?,
        longitude: Double?,
        nowMillis: Long,
    ): SightingValidationResult {
        val name = speciesName.trim()

        val speciesError = when {
            name.isEmpty() -> SpeciesNameError.BLANK
            name.length < SPECIES_NAME_MIN -> SpeciesNameError.TOO_SHORT
            name.length > SPECIES_NAME_MAX -> SpeciesNameError.TOO_LONG
            else -> null
        }

        val dateError =
            if (observedAt > nowMillis) ObservedAtError.IN_FUTURE
            else null

        val notesError =
            if (notes.trim().length > NOTES_MAX) NotesError.TOO_LONG
            else null

        val locationError = when {
            (latitude == null) != (longitude == null) ->
                LocationError.INCOMPLETE

            latitude != null && longitude != null &&
                    (latitude !in -90.0..90.0 ||
                            longitude !in -180.0..180.0) ->
                LocationError.OUT_OF_RANGE

            else -> null
        }

        return SightingValidationResult(
            speciesError,
            dateError,
            notesError,
            locationError
        )
    }
}

data class SightingValidationResult(
    val speciesError: SpeciesNameError? = null,
    val observedAtError: ObservedAtError? = null,
    val notesError: NotesError? = null,
    val locationError: LocationError? = null,
) {
    val isValid: Boolean
        get() = speciesError == null &&
                observedAtError == null &&
                notesError == null &&
                locationError == null

    companion object {
        val VALID = SightingValidationResult()
    }
}

enum class SpeciesNameError { BLANK, TOO_SHORT, TOO_LONG }
enum class ObservedAtError { IN_FUTURE }
enum class NotesError { TOO_LONG }
enum class LocationError { INCOMPLETE, OUT_OF_RANGE }