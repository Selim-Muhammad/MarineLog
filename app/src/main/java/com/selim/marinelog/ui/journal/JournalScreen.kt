package com.selim.marinelog.ui.journal

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.selim.marinelog.R
import com.selim.marinelog.ui.AppViewModelProvider
import com.selim.marinelog.ui.components.rememberObservedAtFormatter
import com.selim.marinelog.ui.journal.components.DeleteConfirmDialog
import com.selim.marinelog.ui.journal.components.EmptyJournal
import com.selim.marinelog.ui.journal.components.JournalFilterRow
import com.selim.marinelog.ui.journal.components.JournalSearchBar
import com.selim.marinelog.ui.journal.components.JournalSightingList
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
                    contentDescription = stringResource(
                        R.string.add_sighting
                    ),
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            JournalSearchBar(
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
                        contentAlignment = Alignment.Center,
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
                    JournalSightingList(
                        sightings = uiState.sightings,
                        formatter = formatter,
                        onEditSighting = onEditSighting,
                        onDeleteSighting = viewModel::onDeleteRequested,
                    )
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