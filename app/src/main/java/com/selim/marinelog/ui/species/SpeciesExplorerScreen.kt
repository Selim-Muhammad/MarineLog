package com.selim.marinelog.ui.species

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.selim.marinelog.R
import com.selim.marinelog.model.SpeciesGroup
import com.selim.marinelog.model.SpeciesSummary
import com.selim.marinelog.ui.AppViewModelProvider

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
            ExplorerSearchField(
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
                        onRetry = viewModel::retry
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
private fun ExplorerSearchField(
    query: String,
    canSearch: Boolean,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(stringResource(R.string.explorer_search_hint))
        },
        leadingIcon = {
            Icon(
                painterResource(R.drawable.ic_search),
                contentDescription = null
            )
        },
        trailingIcon = {
            Row {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") }
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_close),
                            stringResource(R.string.cd_clear_search)
                        )
                    }
                }

                IconButton(
                    onClick = onSubmit,
                    enabled = canSearch
                ) {
                    Icon(
                        painterResource(R.drawable.ic_search),
                        stringResource(R.string.cd_search)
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
            onSearch = { onSubmit() }
        ),
    )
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = selected == null,
                onClick = { onGroupSelected(null) },
                label = {
                    Text(stringResource(R.string.group_all))
                },
                leadingIcon = checkIconIf(selected == null),
            )

            groups.forEach { group ->
                val isSelected = group == selected

                FilterChip(
                    selected = isSelected,
                    onClick = { onGroupSelected(group) },
                    label = {
                        Text(
                            stringResource(
                                R.string.chip_with_count,
                                stringResource(group.labelRes()),
                                all.count { it.group == group },
                            )
                        )
                    },
                    leadingIcon = checkIconIf(isSelected),
                )
            }
        }

        Text(
            text = stringResource(
                R.string.explorer_result_count,
                visible.size,
                all.size
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                horizontal = 20.dp,
                vertical = 4.dp
            ),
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

private fun checkIconIf(
    show: Boolean
): (@Composable () -> Unit)? =
    if (show) {
        {
            Icon(
                painterResource(R.drawable.ic_check),
                contentDescription = null
            )
        }
    } else {
        null
    }

@Composable
private fun SpeciesResultCard(
    species: SpeciesSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        ),
    ) {
        Row(
            modifier = Modifier.padding(
                start = 16.dp,
                top = 12.dp,
                bottom = 12.dp,
                end = 8.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = species.scientificName,
                    style = MaterialTheme.typography.titleMedium,
                    fontStyle = FontStyle.Italic,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                val subtitle = listOfNotNull(
                    species.authority,
                    species.family
                ).joinToString(" · ")

                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    InfoChip(
                        stringResource(species.group.labelRes())
                    )

                    species.rank?.let {
                        InfoChip(localizedRank(it))
                    }
                }
            }

            Icon(
                painter = painterResource(
                    R.drawable.ic_chevron_right
                ),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}