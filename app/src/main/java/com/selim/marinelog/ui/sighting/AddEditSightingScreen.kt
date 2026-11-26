package com.selim.marinelog.ui.sighting

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.selim.marinelog.R
import com.selim.marinelog.data.location.LocationAccess
import com.selim.marinelog.data.location.LocationPermissions
import com.selim.marinelog.data.location.currentLocationAccess
import com.selim.marinelog.ui.AppViewModelProvider
import com.selim.marinelog.ui.components.rememberObservedAtFormatter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditSightingScreen(
    onClose: () -> Unit,
    onSaved: (String) -> Unit,
    onNotFound: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddEditSightingViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    ),
) {
    val uiState = viewModel.uiState
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val speciesFocus = remember { FocusRequester() }
    val notesFocus = remember { FocusRequester() }

    var showDiscardDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var showDatePicker by rememberSaveable {
        mutableStateOf(false)
    }

    var pickedDateUtcMillis by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    val msgAdded = stringResource(R.string.msg_sighting_saved)
    val msgUpdated = stringResource(R.string.msg_changes_saved)
    val msgNotFound = stringResource(R.string.msg_sighting_not_found)
    val msgSaveFailed = stringResource(R.string.error_save_failed)
    val msgLoadFailed = stringResource(R.string.error_load_failed)

    val currentOnSaved by rememberUpdatedState(onSaved)
    val currentOnNotFound by rememberUpdatedState(onNotFound)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                AddEditEvent.Added ->
                    currentOnSaved(msgAdded)

                AddEditEvent.Updated ->
                    currentOnSaved(msgUpdated)

                AddEditEvent.NotFound ->
                    currentOnNotFound(msgNotFound)

                AddEditEvent.LoadFailed ->
                    currentOnNotFound(msgLoadFailed)

                AddEditEvent.SaveFailed ->
                    snackbarHostState.showSnackbar(msgSaveFailed)

                AddEditEvent.FocusSpecies ->
                    speciesFocus.requestFocus()

                AddEditEvent.FocusNotes ->
                    notesFocus.requestFocus()
            }
        }
    }

    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { results ->
            if (LocationPermissions.isAnyGranted(results)) {
                viewModel.onCaptureLocation()
            } else {
                viewModel.onLocationPermissionDenied()
            }
        }

    val requestCurrentLocation: () -> Unit = {
        if (context.currentLocationAccess() == LocationAccess.NONE) {
            locationPermissionLauncher.launch(
                LocationPermissions.ALL
            )
        } else {
            viewModel.onCaptureLocation()
        }
    }

    val openAppSettings: () -> Unit = {
        context.startActivitySafely(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts(
                    "package",
                    context.packageName,
                    null
                )
            )
        )
    }

    val openLocationSettings: () -> Unit = {
        context.startActivitySafely(
            Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        )
    }

    val requestClose: () -> Unit = {
        if (!uiState.isSaving) {
            viewModel.onCancelLocation()

            if (uiState.hasUnsavedChanges) {
                showDiscardDialog = true
            } else {
                onClose()
            }
        }
    }

    BackHandler(
        enabled = uiState.hasUnsavedChanges ||
                uiState.isSaving ||
                uiState.location.isLocating
    ) {
        requestClose()
    }

    val canSave = !uiState.isLoading &&
            !uiState.isSaving &&
            !uiState.location.isLocating

    Scaffold(
        modifier = modifier,
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (uiState.isEditMode) {
                                R.string.edit_sighting
                            } else {
                                R.string.title_new_sighting
                            }
                        )
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = requestClose,
                        enabled = !uiState.isSaving,
                    ) {
                        Icon(
                            painter = painterResource(
                                R.drawable.ic_close
                            ),
                            contentDescription = stringResource(
                                R.string.cd_close
                            ),
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = viewModel::save,
                        enabled = canSave,
                    ) {
                        Text(stringResource(R.string.save))
                    }
                },
            )
        },
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            SightingFormContent(
                uiState = uiState,
                canSave = canSave,
                speciesFocus = speciesFocus,
                notesFocus = notesFocus,
                onSpeciesChange = viewModel::onSpeciesNameChange,
                onNotesChange = viewModel::onNotesChange,
                onPickDateTime = { showDatePicker = true },
                onUseCurrentLocation = requestCurrentLocation,
                onCancelLocation = viewModel::onCancelLocation,
                onRemoveLocation = viewModel::onRemoveLocation,
                onOpenAppSettings = openAppSettings,
                onOpenLocationSettings = openLocationSettings,
                onSave = viewModel::save,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = {
                showDiscardDialog = false
            },
            title = {
                Text(
                    stringResource(
                        R.string.dialog_discard_title
                    )
                )
            },
            text = {
                Text(
                    stringResource(
                        R.string.dialog_discard_message
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        viewModel.onCancelLocation()
                        onClose()
                    }
                ) {
                    Text(
                        stringResource(R.string.action_discard)
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                    }
                ) {
                    Text(
                        stringResource(
                            R.string.action_keep_editing
                        )
                    )
                }
            },
        )
    }

    if (showDatePicker) {
        ObservedDatePickerDialog(
            observedAt = uiState.form.observedAt,
            onDatePicked = { dateUtc ->
                showDatePicker = false
                pickedDateUtcMillis = dateUtc
            },
            onDismiss = {
                showDatePicker = false
            },
        )
    }

    pickedDateUtcMillis?.let { dateUtc ->
        ObservedTimeDialog(
            observedAt = uiState.form.observedAt,
            onTimePicked = { hour, minute ->
                viewModel.onObservedDateTimePicked(
                    dateUtc,
                    hour,
                    minute
                )
                pickedDateUtcMillis = null
            },
            onDismiss = {
                pickedDateUtcMillis = null
            },
        )
    }
}

@Composable
private fun SightingFormContent(
    uiState: AddEditUiState,
    canSave: Boolean,
    speciesFocus: FocusRequester,
    notesFocus: FocusRequester,
    onSpeciesChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onPickDateTime: () -> Unit,
    onUseCurrentLocation: () -> Unit,
    onCancelLocation: () -> Unit,
    onRemoveLocation: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val form = uiState.form
    val validation = uiState.validation
    val formatter = rememberObservedAtFormatter()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(
                horizontal = 20.dp,
                vertical = 12.dp
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val speciesError = validation.speciesError

        OutlinedTextField(
            value = form.speciesName,
            onValueChange = onSpeciesChange,
            enabled = !uiState.isSaving,
            label = {
                Text(
                    stringResource(
                        R.string.field_species_required
                    )
                )
            },
            singleLine = true,
            isError = speciesError != null,
            supportingText = {
                SupportRow(
                    text = speciesError?.let {
                        stringResource(it.messageRes())
                    } ?: stringResource(R.string.helper_species),
                    counter = stringResource(
                        R.string.char_counter,
                        form.speciesName.length,
                        SightingValidator.SPECIES_NAME_MAX
                    ),
                )
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(speciesFocus),
        )

        val dateError = validation.observedAtError

        OutlinedTextField(
            value = formatter.format(
                Instant.ofEpochMilli(form.observedAt)
            ),
            onValueChange = {},
            enabled = !uiState.isSaving,
            readOnly = true,
            label = {
                Text(
                    stringResource(
                        R.string.field_observed_at_required
                    )
                )
            },
            trailingIcon = {
                IconButton(
                    onClick = onPickDateTime,
                    enabled = !uiState.isSaving,
                ) {
                    Icon(
                        painter = painterResource(
                            R.drawable.ic_calendar
                        ),
                        contentDescription = stringResource(
                            R.string.cd_choose_date_time
                        ),
                    )
                }
            },
            isError = dateError != null,
            supportingText = {
                Text(
                    dateError?.let {
                        stringResource(it.messageRes())
                    } ?: stringResource(
                        R.string.helper_observed_at
                    )
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )

        val notesError = validation.notesError

        OutlinedTextField(
            value = form.notes,
            onValueChange = onNotesChange,
            enabled = !uiState.isSaving,
            label = {
                Text(stringResource(R.string.field_notes))
            },
            minLines = 4,
            isError = notesError != null,
            supportingText = {
                SupportRow(
                    text = notesError?.let {
                        stringResource(it.messageRes())
                    } ?: "",
                    counter = stringResource(
                        R.string.char_counter,
                        form.notes.length,
                        SightingValidator.NOTES_MAX
                    ),
                )
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences
            ),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(notesFocus),
        )

        LocationSection(
            latitude = form.latitude,
            longitude = form.longitude,
            capture = uiState.location,
            validationErrorRes =
                validation.locationError?.messageRes(),
            enabled = !uiState.isSaving,
            onUseCurrentLocation = onUseCurrentLocation,
            onCancelLocation = onCancelLocation,
            onRemoveLocation = onRemoveLocation,
            onOpenAppSettings = onOpenAppSettings,
            onOpenLocationSettings = onOpenLocationSettings,
        )

        Button(
            onClick = onSave,
            enabled = canSave,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
        ) {
            Text(stringResource(R.string.save_sighting))
        }
    }
}

@Composable
private fun SupportRow(
    text: String,
    counter: String
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = text,
            modifier = Modifier.weight(1f)
        )
        Text(text = counter)
    }
}

@Composable
private fun LocationSection(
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
) {
    val hasLocation = latitude != null && longitude != null

    OutlinedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    painter = painterResource(
                        if (hasLocation) {
                            R.drawable.ic_location_on
                        } else {
                            R.drawable.ic_location_off
                        }
                    ),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )

                Text(
                    text = stringResource(
                        R.string.section_location
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            if (latitude != null && longitude != null) {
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
                        text = stringResource(
                            R.string.location_approximate
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Text(
                    text = stringResource(
                        R.string.location_optional_note
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (capture.isLocating) {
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
                        text = stringResource(
                            R.string.location_locating
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )

                    TextButton(
                        onClick = onCancelLocation
                    ) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            } else {
                capture.error?.let { error ->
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
                                Text(
                                    stringResource(
                                        R.string.action_app_settings
                                    )
                                )
                            }

                        LocationCaptureError.SERVICES_DISABLED ->
                            TextButton(
                                onClick = onOpenLocationSettings,
                                enabled = enabled
                            ) {
                                Text(
                                    stringResource(
                                        R.string.action_location_settings
                                    )
                                )
                            }

                        LocationCaptureError.UNAVAILABLE,
                        LocationCaptureError.TIMEOUT -> Unit
                    }
                }

                OutlinedButton(
                    onClick = onUseCurrentLocation,
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        painter = painterResource(
                            R.drawable.ic_my_location
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        stringResource(
                            if (hasLocation) {
                                R.string.action_update_location
                            } else {
                                R.string.action_use_current_location
                            }
                        )
                    )
                }

                if (hasLocation) {
                    TextButton(
                        onClick = onRemoveLocation,
                        enabled = enabled,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            stringResource(
                                R.string.action_remove_location
                            )
                        )
                    }
                }
            }

            if (validationErrorRes != null) {
                Text(
                    text = stringResource(validationErrorRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ObservedDatePickerDialog(
    observedAt: Long,
    onDatePicked: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val todayUtc = remember {
        todayPickerUtcMillis()
    }

    val currentYear = remember {
        LocalDate.now().year
    }

    val noFutureDates = remember(todayUtc, currentYear) {
        object : SelectableDates {
            override fun isSelectableDate(
                utcTimeMillis: Long
            ): Boolean = utcTimeMillis <= todayUtc

            override fun isSelectableYear(
                year: Int
            ): Boolean = year <= currentYear
        }
    }

    val state = rememberDatePickerState(
        initialSelectedDateMillis =
            toPickerUtcMillis(observedAt),
        selectableDates = noFutureDates,
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    state.selectedDateMillis?.let(onDatePicked)
                },
                enabled = state.selectedDateMillis != null,
            ) {
                Text(stringResource(R.string.action_next))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    ) {
        DatePicker(state = state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ObservedTimeDialog(
    observedAt: Long,
    onTimePicked: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    val current = remember(observedAt) {
        Instant.ofEpochMilli(observedAt)
            .atZone(ZoneId.systemDefault())
    }

    val state = rememberTimePickerState(
        initialHour = current.hour,
        initialMinute = current.minute,
        is24Hour = DateFormat.is24HourFormat(context),
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onTimePicked(state.hour, state.minute)
                }
            ) {
                Text(stringResource(R.string.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
        text = {
            TimeInput(state = state)
        },
    )
}

private fun android.content.Context.startActivitySafely(
    intent: Intent
) {
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        // The requested settings screen is unavailable.
    }
}

@StringRes
private fun SpeciesNameError.messageRes(): Int = when (this) {
    SpeciesNameError.BLANK ->
        R.string.error_species_blank

    SpeciesNameError.TOO_SHORT ->
        R.string.error_species_too_short

    SpeciesNameError.TOO_LONG ->
        R.string.error_species_too_long
}

@StringRes
private fun ObservedAtError.messageRes(): Int = when (this) {
    ObservedAtError.IN_FUTURE ->
        R.string.error_observed_in_future
}

@StringRes
private fun NotesError.messageRes(): Int = when (this) {
    NotesError.TOO_LONG ->
        R.string.error_notes_too_long
}

@StringRes
private fun LocationError.messageRes(): Int = when (this) {
    LocationError.INCOMPLETE ->
        R.string.error_location_incomplete

    LocationError.OUT_OF_RANGE ->
        R.string.error_location_out_of_range
}

@StringRes
private fun LocationCaptureError.messageRes(): Int = when (this) {
    LocationCaptureError.PERMISSION_DENIED ->
        R.string.location_error_permission

    LocationCaptureError.SERVICES_DISABLED ->
        R.string.location_error_disabled

    LocationCaptureError.UNAVAILABLE ->
        R.string.location_error_unavailable

    LocationCaptureError.TIMEOUT ->
        R.string.location_error_timeout
}