package com.selim.marinelog.ui.sighting.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.selim.marinelog.R
import com.selim.marinelog.ui.components.rememberObservedAtFormatter
import com.selim.marinelog.ui.sighting.AddEditUiState
import com.selim.marinelog.ui.sighting.NotesError
import com.selim.marinelog.ui.sighting.ObservedAtError
import com.selim.marinelog.ui.sighting.SightingValidator
import com.selim.marinelog.ui.sighting.SpeciesNameError
import java.time.Instant

@Composable
internal fun SightingFormContent(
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
    val enabled = !uiState.isSaving

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SpeciesNameField(
            value = form.speciesName,
            error = validation.speciesError,
            enabled = enabled,
            onValueChange = onSpeciesChange,
            focusRequester = speciesFocus,
        )

        ObservedAtField(
            observedAt = form.observedAt,
            error = validation.observedAtError,
            enabled = enabled,
            onPickDateTime = onPickDateTime,
        )

        NotesField(
            value = form.notes,
            error = validation.notesError,
            enabled = enabled,
            onValueChange = onNotesChange,
            focusRequester = notesFocus,
        )

        LocationSection(
            latitude = form.latitude,
            longitude = form.longitude,
            capture = uiState.location,
            validationErrorRes = validation.locationError?.messageRes(),
            enabled = enabled,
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
private fun SpeciesNameField(
    value: String,
    error: SpeciesNameError?,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    focusRequester: FocusRequester,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        label = {
            Text(stringResource(R.string.field_species_required))
        },
        singleLine = true,
        isError = error != null,
        supportingText = {
            SupportRow(
                text = error?.let { stringResource(it.messageRes()) }
                    ?: stringResource(R.string.helper_species),
                counter = stringResource(
                    R.string.char_counter,
                    value.length,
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
            .focusRequester(focusRequester),
    )
}

@Composable
private fun ObservedAtField(
    observedAt: Long,
    error: ObservedAtError?,
    enabled: Boolean,
    onPickDateTime: () -> Unit,
) {
    val formatter = rememberObservedAtFormatter()

    OutlinedTextField(
        value = formatter.format(Instant.ofEpochMilli(observedAt)),
        onValueChange = {},
        enabled = enabled,
        readOnly = true,
        label = {
            Text(stringResource(R.string.field_observed_at_required))
        },
        trailingIcon = {
            IconButton(
                onClick = onPickDateTime,
                enabled = enabled
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_calendar),
                    contentDescription = stringResource(
                        R.string.cd_choose_date_time
                    ),
                )
            }
        },
        isError = error != null,
        supportingText = {
            Text(
                error?.let { stringResource(it.messageRes()) }
                    ?: stringResource(R.string.helper_observed_at)
            )
        },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun NotesField(
    value: String,
    error: NotesError?,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    focusRequester: FocusRequester,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        label = { Text(stringResource(R.string.field_notes)) },
        minLines = 4,
        isError = error != null,
        supportingText = {
            SupportRow(
                text = error?.let { stringResource(it.messageRes()) } ?: "",
                counter = stringResource(
                    R.string.char_counter,
                    value.length,
                    SightingValidator.NOTES_MAX
                ),
            )
        },
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences
        ),
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
    )
}

@Composable
private fun SupportRow(
    text: String,
    counter: String,
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(text = text, modifier = Modifier.weight(1f))
        Text(text = counter)
    }
}