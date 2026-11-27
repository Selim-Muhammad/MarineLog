package com.selim.marinelog.ui.sighting

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.selim.marinelog.R
import com.selim.marinelog.data.location.LocationAccess
import com.selim.marinelog.data.location.LocationPermissions
import com.selim.marinelog.data.location.currentLocationAccess
import com.selim.marinelog.ui.AppViewModelProvider
import com.selim.marinelog.ui.sighting.components.DiscardChangesDialog
import com.selim.marinelog.ui.sighting.components.ObservedDatePickerDialog
import com.selim.marinelog.ui.sighting.components.ObservedTimeDialog
import com.selim.marinelog.ui.sighting.components.SightingFormContent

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
            locationPermissionLauncher.launch(LocationPermissions.ALL)
        } else {
            viewModel.onCaptureLocation()
        }
    }

    val openAppSettings: () -> Unit = {
        context.startActivitySafely(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null)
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
                            if (uiState.isEditMode)
                                R.string.edit_sighting
                            else
                                R.string.title_new_sighting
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
                onPickDateTime = {
                    showDatePicker = true
                },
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
        DiscardChangesDialog(
            onDiscard = {
                showDiscardDialog = false
                viewModel.onCancelLocation()
                onClose()
            },
            onKeepEditing = {
                showDiscardDialog = false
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

private fun Context.startActivitySafely(intent: Intent) {
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        // The requested settings screen is unavailable.
    }
}