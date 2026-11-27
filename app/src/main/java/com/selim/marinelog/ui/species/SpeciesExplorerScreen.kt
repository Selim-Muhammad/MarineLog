package com.selim.marinelog.ui.species

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.selim.marinelog.R
import com.selim.marinelog.model.SpeciesGroup
import com.selim.marinelog.model.SpeciesSummary
import com.selim.marinelog.ui.AppViewModelProvider
import com.selim.marinelog.ui.species.components.SpeciesGroupFilterRow
import com.selim.marinelog.ui.species.components.SpeciesResultCard
import com.selim.marinelog.ui.species.components.SpeciesSearchBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeciesExplorerScreen(
    onOpenSpecies: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SpeciesExplorerViewModel =
        viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query = viewModel.query
    val focusManager = LocalFocusManager.current
    val canSearch = query.isNotBlank()

    val submit: () -> Unit = {
        if (canSearch) {
            focusManager.clearFocus()
            viewModel.search()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.title_explore))
                }
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            SpeciesSearchBar(
                query = query,
                canSearch = canSearch,
                onQueryChange = viewModel::onQueryChange,
                onSubmit = submit,
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            AnimatedContent(
                targetState = uiState.content,
                contentKey = { it::class },
                label = "explorerContent",
                modifier = Modifier.fillMaxSize(),
            ) { content ->
                when (content) {
                    ExplorerContent.Idle -> MessagePanel(
                        title = stringResource(
                            R.string.explorer_idle_title
                        ),
                        message = stringResource(
                            R.string.explorer_idle_message
                        ),
                    )

                    ExplorerContent.Loading -> LoadingPanel(
                        stringResource(R.string.explorer_loading)
                    )

                    is ExplorerContent.Empty -> MessagePanel(
                        title = null,
                        message = stringResource(
                            R.string.explorer_empty,
                            content.query
                        ),
                    )

                    is ExplorerContent.Error -> ErrorPanel(
                        failure = content.failure,
                        onRetry = viewModel::retry,
                    )

                    is ExplorerContent.Results -> ResultsList(
                        all = content.all,
                        visible = content.all.filter {
                            uiState.selectedGroup == null ||
                                    it.group == uiState.selectedGroup
                        },
                        groups = content.all
                            .map { it.group }
                            .distinct()
                            .sortedBy { it.ordinal },
                        selected = uiState.selectedGroup,
                        onGroupSelected = viewModel::onGroupSelected,
                        onOpenSpecies = onOpenSpecies,
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultsList(
    all: List<SpeciesSummary>,
    visible: List<SpeciesSummary>,
    groups: List<SpeciesGroup>,
    selected: SpeciesGroup?,
    onGroupSelected: (SpeciesGroup?) -> Unit,
    onOpenSpecies: (Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        SpeciesGroupFilterRow(
            all = all,
            groups = groups,
            selected = selected,
            onGroupSelected = onGroupSelected,
        )

        Text(
            text = stringResource(
                R.string.explorer_result_count,
                visible.size,
                all.size
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 4.dp)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                },
        )

        Text(
            text = stringResource(R.string.explorer_page_limit),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                horizontal = 20.dp,
                vertical = 2.dp
            ),
        )

        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 4.dp,
                end = 16.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(
                items = visible,
                key = { it.aphiaId }
            ) { species ->
                SpeciesResultCard(
                    species = species,
                    onClick = {
                        onOpenSpecies(species.aphiaId)
                    },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}