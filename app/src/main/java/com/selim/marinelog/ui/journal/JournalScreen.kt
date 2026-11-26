package com.selim.marinelog.ui.journal

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.selim.marinelog.R
import com.selim.marinelog.model.Sighting
import com.selim.marinelog.ui.AppViewModelProvider
import com.selim.marinelog.ui.components.SightingCard
import com.selim.marinelog.ui.components.rememberObservedAtFormatter
import java.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(
    onAddSighting: () -> Unit,
    onEditSighting: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: JournalViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query = viewModel.query
    val snackbarHostState = remember { SnackbarHostState() }
    val formatter = rememberObservedAtFormatter()
    val context = LocalContext.current
    val undoLabel = stringResource(R.string.undo)

    LaunchedEffect(viewModel, context, undoLabel) {
        viewModel.events.collect { event ->
            when (event) {
                is JournalEvent.Deleted -> {
                    val result = snackbarHostState.showSnackbar(
                        message = context.getString(
                            R.string.msg_sighting_deleted,
                            event.sighting.speciesName
                        ),
                        actionLabel = undoLabel,
                        duration = SnackbarDuration.Long,
                    )

                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.onUndoDelete(event.sighting)
                    }
                }

                JournalEvent.DeleteFailed ->
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.error_delete_failed)
                    )

                JournalEvent.RestoreFailed ->
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.error_restore_failed)
                    )
            }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.title_journal))
                }
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddSighting,
                containerColor =
                    MaterialTheme.colorScheme.tertiaryContainer,
                contentColor =
                    MaterialTheme.colorScheme.onTertiaryContainer,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription =
                        stringResource(R.string.add_sighting),
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            JournalSearchField(
                query = query,
                onQueryChange = viewModel::onQueryChange,
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            JournalFilterRow(
                selected = uiState.filter,
                onSelected = viewModel::onFilterSelected,
            )

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.sightings.isEmpty() -> {
                    EmptyJournal(
                        isFiltering = query.isNotBlank() ||
                                uiState.filter != JournalFilter.ALL,
                    )
                }

                else -> {
                    Text(
                        text = pluralStringResource(
                            R.plurals.journal_count,
                            uiState.sightings.size,
                            uiState.sightings.size,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(
                            horizontal = 20.dp,
                            vertical = 6.dp
                        ),
                    )

                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 96.dp
                        ),
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp),
                    ) {
                        items(
                            uiState.sightings,
                            key = { it.id }
                        ) { sighting ->
                            SightingCard(
                                sighting = sighting,
                                observedAtText = formatter.format(
                                    Instant.ofEpochMilli(
                                        sighting.observedAt
                                    )
                                ),
                                onClick = {
                                    onEditSighting(sighting.id)
                                },
                                onDelete = {
                                    viewModel.onDeleteRequested(sighting)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    uiState.pendingDelete?.let { sighting ->
        DeleteConfirmDialog(
            sighting = sighting,
            observedAtText = formatter.format(
                Instant.ofEpochMilli(sighting.observedAt)
            ),
            onConfirm = viewModel::onDeleteConfirmed,
            onDismiss = viewModel::onDeleteDismissed,
        )
    }
}

@Composable
private fun JournalSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(stringResource(R.string.search_journal_hint))
        },
        leadingIcon = {
            Icon(
                painterResource(R.drawable.ic_search),
                contentDescription = null
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription =
                            stringResource(R.string.cd_clear_search),
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor =
                MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor =
                MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Search
        ),
        keyboardActions = KeyboardActions(
            onSearch = { focusManager.clearFocus() }
        ),
    )
}

@Composable
private fun JournalFilterRow(
    selected: JournalFilter,
    onSelected: (JournalFilter) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(
                horizontal = 16.dp,
                vertical = 8.dp
            ),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        JournalFilter.entries.forEach { filter ->
            val isSelected = filter == selected

            FilterChip(
                selected = isSelected,
                onClick = { onSelected(filter) },
                label = {
                    Text(
                        stringResource(
                            when (filter) {
                                JournalFilter.ALL ->
                                    R.string.filter_all

                                JournalFilter.THIS_MONTH ->
                                    R.string.filter_this_month

                                JournalFilter.WITH_LOCATION ->
                                    R.string.filter_with_location
                            }
                        )
                    )
                },
                leadingIcon = if (isSelected) {
                    {
                        Icon(
                            painterResource(R.drawable.ic_check),
                            contentDescription = null
                        )
                    }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun EmptyJournal(isFiltering: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (isFiltering) {
            Text(
                text = stringResource(R.string.journal_no_results),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
        } else {
            Text(
                text = stringResource(R.string.no_sightings),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )

            Text(
                text = stringResource(R.string.journal_empty_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun DeleteConfirmDialog(
    sighting: Sighting,
    observedAtText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                painterResource(R.drawable.ic_delete),
                contentDescription = null
            )
        },
        title = {
            Text(stringResource(R.string.dialog_delete_title))
        },
        text = {
            Text(
                stringResource(
                    R.string.dialog_delete_message,
                    sighting.speciesName,
                    observedAtText
                )
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    stringResource(R.string.delete),
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}