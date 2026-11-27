package com.selim.marinelog.ui.sighting.components

import android.text.format.DateFormat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.selim.marinelog.R
import com.selim.marinelog.ui.sighting.toPickerUtcMillis
import com.selim.marinelog.ui.sighting.todayPickerUtcMillis
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ObservedDatePickerDialog(
    observedAt: Long,
    onDatePicked: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val todayUtc = remember { todayPickerUtcMillis() }
    val currentYear = remember { LocalDate.now().year }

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
        initialSelectedDateMillis = toPickerUtcMillis(observedAt),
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
internal fun ObservedTimeDialog(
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
        text = { TimeInput(state = state) },
    )
}