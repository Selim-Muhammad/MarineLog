package com.selim.marinelog.ui.sighting

import android.database.sqlite.SQLiteException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.selim.marinelog.data.location.LocationRepository
import com.selim.marinelog.data.location.LocationResult
import com.selim.marinelog.data.repository.SightingRepository
import com.selim.marinelog.model.Sighting
import com.selim.marinelog.ui.navigation.AddEditSightingRoute
import com.selim.marinelog.ui.navigation.NEW_SIGHTING_ID
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Instant
import java.time.temporal.ChronoUnit

data class SightingForm(
    val speciesName: String,
    val observedAt: Long,
    val notes: String,
    val latitude: Double?,
    val longitude: Double?,
)

data class LocationCaptureState(
    val isLocating: Boolean = false,
    val error: LocationCaptureError? = null,
    val accuracyMeters: Float? = null,
    val isApproximate: Boolean = false,
)

enum class LocationCaptureError {
    PERMISSION_DENIED,
    SERVICES_DISABLED,
    UNAVAILABLE,
    TIMEOUT
}

fun LocationResult.toCaptureError(): LocationCaptureError? =
    when (this) {
        is LocationResult.Success -> null

        LocationResult.PermissionMissing ->
            LocationCaptureError.PERMISSION_DENIED

        LocationResult.ServicesDisabled ->
            LocationCaptureError.SERVICES_DISABLED

        LocationResult.Unavailable ->
            LocationCaptureError.UNAVAILABLE

        LocationResult.Timeout ->
            LocationCaptureError.TIMEOUT
    }

data class AddEditUiState(
    val isEditMode: Boolean,
    val isLoading: Boolean,
    val isSaving: Boolean = false,
    val form: SightingForm,
    val validation: SightingValidationResult =
        SightingValidationResult.VALID,
    val hasUnsavedChanges: Boolean = false,
    val location: LocationCaptureState = LocationCaptureState(),
)

sealed interface AddEditEvent {
    data object Added : AddEditEvent
    data object Updated : AddEditEvent
    data object NotFound : AddEditEvent
    data object LoadFailed : AddEditEvent
    data object SaveFailed : AddEditEvent
    data object FocusSpecies : AddEditEvent
    data object FocusNotes : AddEditEvent
}

class AddEditSightingViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: SightingRepository,
    private val locationRepository: LocationRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {

    private val route =
        savedStateHandle.toRoute<AddEditSightingRoute>()

    private val isEditMode =
        route.sightingId != NEW_SIGHTING_ID

    private var existing: Sighting? = null

    private var originalForm = SightingForm(
        speciesName = route.speciesName.orEmpty(),
        observedAt = nowToTheMinute(),
        notes = "",
        latitude = null,
        longitude = null,
    )

    var uiState by mutableStateOf(
        AddEditUiState(
            isEditMode = isEditMode,
            isLoading = isEditMode,
            form = originalForm
        )
    )
        private set

    private val _events =
        Channel<AddEditEvent>(Channel.BUFFERED)

    val events: Flow<AddEditEvent> =
        _events.receiveAsFlow()

    private var locationJob: Job? = null

    init {
        if (isEditMode) {
            loadSighting(route.sightingId)
        }
    }

    private fun loadSighting(id: Long) {
        viewModelScope.launch {
            val sighting = try {
                repository.getSighting(id)
            } catch (e: SQLiteException) {
                _events.send(AddEditEvent.LoadFailed)
                return@launch
            }

            if (sighting == null) {
                _events.send(AddEditEvent.NotFound)
                return@launch
            }

            existing = sighting

            originalForm = SightingForm(
                speciesName = sighting.speciesName,
                observedAt = sighting.observedAt,
                notes = sighting.notes.orEmpty(),
                latitude = sighting.latitude,
                longitude = sighting.longitude,
            )

            uiState = uiState.copy(
                isLoading = false,
                form = originalForm,
                hasUnsavedChanges = false
            )
        }
    }

    fun onSpeciesNameChange(value: String) {
        if (value.length > SightingValidator.SPECIES_NAME_MAX) {
            return
        }

        updateForm(
            { it.copy(speciesName = value) }
        ) {
            it.copy(speciesError = null)
        }
    }

    fun onNotesChange(value: String) {
        if (value.length > SightingValidator.NOTES_MAX) {
            return
        }

        updateForm(
            { it.copy(notes = value) }
        ) {
            it.copy(notesError = null)
        }
    }

    fun onObservedDateTimePicked(
        dateUtcMillis: Long,
        hour: Int,
        minute: Int
    ) {
        val millis = combinePickedDateTime(
            dateUtcMillis,
            hour,
            minute,
            clock.zone
        )

        val futureError =
            if (millis > clock.millis()) {
                ObservedAtError.IN_FUTURE
            } else {
                null
            }

        updateForm(
            { it.copy(observedAt = millis) }
        ) {
            it.copy(observedAtError = futureError)
        }
    }

    fun onCaptureLocation() {
        val state = uiState

        if (
            state.isLoading ||
            state.isSaving ||
            state.location.isLocating
        ) {
            return
        }

        uiState = state.copy(
            location = state.location.copy(
                isLocating = true,
                error = null
            )
        )

        locationJob = viewModelScope.launch {
            val result = locationRepository.getCurrentLocation()

            if (result is LocationResult.Success) {
                uiState = uiState.copy(
                    location = LocationCaptureState(
                        accuracyMeters = result.accuracyMeters,
                        isApproximate = result.isApproximate,
                    )
                )

                updateForm(
                    {
                        it.copy(
                            latitude = result.latitude,
                            longitude = result.longitude
                        )
                    }
                ) {
                    it.copy(locationError = null)
                }
            } else {
                uiState = uiState.copy(
                    location = uiState.location.copy(
                        isLocating = false,
                        error = result.toCaptureError()
                    )
                )
            }
        }
    }

    fun onCancelLocation() {
        locationJob?.cancel()
        locationJob = null

        uiState = uiState.copy(
            location = uiState.location.copy(
                isLocating = false
            )
        )
    }

    fun onLocationPermissionDenied() {
        if (
            uiState.isLoading ||
            uiState.isSaving ||
            uiState.location.isLocating
        ) {
            return
        }

        uiState = uiState.copy(
            location = uiState.location.copy(
                isLocating = false,
                error = LocationCaptureError.PERMISSION_DENIED
            )
        )
    }

    fun onRemoveLocation() {
        if (
            uiState.isLoading ||
            uiState.isSaving ||
            uiState.location.isLocating
        ) {
            return
        }

        updateForm(
            {
                it.copy(
                    latitude = null,
                    longitude = null
                )
            }
        ) {
            it.copy(locationError = null)
        }

        uiState = uiState.copy(
            location = LocationCaptureState()
        )
    }

    fun save() {
        val state = uiState

        if (state.isLoading || state.isSaving) return
        if (state.location.isLocating) return
        if (isEditMode && existing == null) return

        val now = clock.millis()
        val form = state.form

        val result = SightingValidator.validate(
            speciesName = form.speciesName,
            observedAt = form.observedAt,
            notes = form.notes,
            latitude = form.latitude,
            longitude = form.longitude,
            nowMillis = now,
        )

        if (!result.isValid) {
            uiState = state.copy(validation = result)

            viewModelScope.launch {
                when {
                    result.speciesError != null ->
                        _events.send(AddEditEvent.FocusSpecies)

                    result.observedAtError != null -> Unit

                    result.notesError != null ->
                        _events.send(AddEditEvent.FocusNotes)
                }
            }

            return
        }

        uiState = state.copy(
            isSaving = true,
            validation = SightingValidationResult.VALID
        )

        val name = form.speciesName.trim()
        val notes = form.notes.trim().ifEmpty { null }

        viewModelScope.launch {
            try {
                val current = existing

                if (current == null) {
                    repository.addSighting(
                        speciesName = name,
                        observedAt = form.observedAt,
                        notes = notes,
                        latitude = form.latitude,
                        longitude = form.longitude,
                        nowMillis = now,
                    )

                    originalForm = form

                    uiState = uiState.copy(
                        hasUnsavedChanges = false
                    )

                    _events.send(AddEditEvent.Added)

                } else {
                    val updated = current.copy(
                        speciesName = name,
                        observedAt = form.observedAt,
                        notes = notes,
                        latitude = form.latitude,
                        longitude = form.longitude,
                        updatedAt = now,
                    )

                    if (repository.updateSighting(updated)) {
                        existing = updated
                        originalForm = form

                        uiState = uiState.copy(
                            hasUnsavedChanges = false
                        )

                        _events.send(AddEditEvent.Updated)
                    } else {
                        _events.send(AddEditEvent.NotFound)
                    }
                }

            } catch (e: SQLiteException) {
                uiState = uiState.copy(isSaving = false)
                _events.send(AddEditEvent.SaveFailed)
            }
        }
    }

    private fun updateForm(
        transform: (SightingForm) -> SightingForm,
        clearError: (SightingValidationResult) ->
        SightingValidationResult,
    ) {
        if (uiState.isLoading || uiState.isSaving) return

        val newForm = transform(uiState.form)

        uiState = uiState.copy(
            form = newForm,
            validation = clearError(uiState.validation),
            hasUnsavedChanges = newForm != originalForm,
        )
    }

    private fun nowToTheMinute(): Long =
        Instant.ofEpochMilli(clock.millis())
            .truncatedTo(ChronoUnit.MINUTES)
            .toEpochMilli()
}