package com.selim.marinelog.ui.sighting

import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.selim.marinelog.R
import com.selim.marinelog.ui.AppViewModelProvider
import com.selim.marinelog.ui.components.rememberObservedAtFormatter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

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

    val requestClose: () -> Unit = {
        if (!uiState.isSaving) {
            if (uiState.hasUnsavedChanges) {
                showDiscardDialog = true
            } else {
                onClose()
            }
        }
    }

    BackHandler(
        enabled = uiState.hasUnsavedChanges || uiState.isSaving
    ) {
        requestClose()
    }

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
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription =
                                stringResource(R.string.cd_close),
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = viewModel::save,
                        enabled = !uiState.isLoading &&
                                !uiState.isSaving,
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
                speciesFocus = speciesFocus,
                notesFocus = notesFocus,
                onSpeciesChange = viewModel::onSpeciesNameChange,
                onNotesChange = viewModel::onNotesChange,
                onPickDateTime = { showDatePicker = true },
                onRemoveLocation = viewModel::onRemoveLocation,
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
                Text(stringResource(R.string.dialog_discard_title))
            },
            text = {
                Text(stringResource(R.string.dialog_discard_message))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onClose()
                    }
                ) {
                    Text(stringResource(R.string.action_discard))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDiscardDialog = false }
                ) {
                    Text(
                        stringResource(R.string.action_keep_editing)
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
    speciesFocus: FocusRequester,
    notesFocus: FocusRequester,
    onSpeciesChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onPickDateTime: () -> Unit,
    onRemoveLocation: () -> Unit,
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
                Text(stringResource(R.string.field_species_required))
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
                    } ?: stringResource(R.string.helper_observed_at)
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
            errorRes = validation.locationError?.messageRes(),
            onRemoveLocation = onRemoveLocation,
            enabled = !uiState.isSaving,
        )

        Button(
            onClick = onSave,
            enabled = !uiState.isSaving,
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
    @StringRes errorRes: Int?,
    onRemoveLocation: () -> Unit,
    enabled: Boolean,
) {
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
                        R.drawable.ic_location_on
                    ),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )

                Text(
                    text = stringResource(R.string.section_location),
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

                TextButton(
                    onClick = onRemoveLocation,
                    enabled = enabled,
                ) {
                    Text(
                        stringResource(R.string.action_remove_location)
                    )
                }
            } else {
                Text(
                    text = stringResource(
                        R.string.location_none_placeholder
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (errorRes != null) {
                Text(
                    text = stringResource(errorRes),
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