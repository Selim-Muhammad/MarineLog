package com.selim.marinelog.ui.species

import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.selim.marinelog.R
import com.selim.marinelog.model.SpeciesDetail
import com.selim.marinelog.model.TaxonRank
import com.selim.marinelog.ui.AppViewModelProvider
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeciesDetailScreen(
    onBack: () -> Unit,
    onLogSighting: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SpeciesDetailViewModel =
        viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.species_details))
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        when (val state = uiState) {
            DetailUiState.Loading -> LoadingPanel(
                message = stringResource(R.string.detail_loading),
                modifier = Modifier.padding(innerPadding),
            )

            is DetailUiState.Error -> ErrorPanel(
                failure = state.failure,
                onRetry = viewModel::retry,
                modifier = Modifier.padding(innerPadding),
            )

            is DetailUiState.Success -> DetailContent(
                detail = state.detail,
                onLogSighting = onLogSighting,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

@Composable
private fun DetailContent(
    detail: SpeciesDetail,
    onLogSighting: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showFullClassification by rememberSaveable {
        mutableStateOf(false)
    }

    val mainRanks = detail.classification.filter {
        it.rank.lowercase(Locale.ROOT) in MAIN_RANKS
    }.ifEmpty {
        detail.classification
    }

    val shownRanks = if (showFullClassification) {
        detail.classification
    } else {
        mainRanks
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = detail.scientificName,
                style = MaterialTheme.typography.headlineSmall,
                fontStyle = FontStyle.Italic,
                modifier = Modifier.semantics { heading() },
            )

            detail.authority?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(
                rememberScrollState()
            ),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            InfoChip(stringResource(detail.group.labelRes()))

            detail.rank?.let {
                InfoChip(localizedRank(it))
            }

            detail.status?.let {
                InfoChip(localizedStatus(it))
            }

            InfoChip(
                stringResource(
                    R.string.detail_aphia_id,
                    detail.aphiaId
                )
            )
        }

        SectionCard(
            title = stringResource(R.string.detail_classification)
        ) {
            if (detail.classificationIsPartial) {
                Text(
                    text = stringResource(
                        R.string.detail_partial_classification
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            shownRanks.forEachIndexed { index, rank ->
                if (index > 0) HorizontalDivider()
                RankRow(rank)
            }

            if (detail.classification.size > mainRanks.size) {
                TextButton(
                    onClick = {
                        showFullClassification = !showFullClassification
                    }
                ) {
                    Text(
                        if (showFullClassification) {
                            stringResource(R.string.detail_show_main)
                        } else {
                            stringResource(
                                R.string.detail_show_full,
                                detail.classification.size
                            )
                        }
                    )
                }
            }
        }

        SectionCard(
            title = stringResource(R.string.detail_habitat)
        ) {
            HabitatRow(
                R.string.habitat_marine,
                detail.habitat.marine
            )

            HorizontalDivider()

            HabitatRow(
                R.string.habitat_brackish,
                detail.habitat.brackish
            )

            HorizontalDivider()

            HabitatRow(
                R.string.habitat_freshwater,
                detail.habitat.freshwater
            )

            HorizontalDivider()

            HabitatRow(
                R.string.habitat_terrestrial,
                detail.habitat.terrestrial
            )
        }

        Button(
            onClick = {
                onLogSighting(detail.scientificName)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor =
                    MaterialTheme.colorScheme.tertiaryContainer,
                contentColor =
                    MaterialTheme.colorScheme.onTertiaryContainer,
            ),
        ) {
            Icon(
                painterResource(R.drawable.ic_add),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )

            Spacer(Modifier.width(8.dp))

            Text(stringResource(R.string.detail_log_sighting))
        }

        Text(
            text = stringResource(R.string.detail_attribution),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() },
        )

        OutlinedCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 4.dp
                )
            ) {
                content()
            }
        }
    }
}

@Composable
private fun RankRow(rank: TaxonRank) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = localizedRank(rank.rank),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.45f)
        )

        Text(
            text = rank.name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(0.55f)
        )
    }
}

@Composable
private fun HabitatRow(
    @StringRes labelRes: Int,
    value: Boolean?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            stringResource(labelRes),
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = stringResource(
                when (value) {
                    true -> R.string.habitat_yes
                    false -> R.string.habitat_no
                    null -> R.string.habitat_unknown
                }
            ),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

private val MAIN_RANKS = setOf(
    "kingdom",
    "phylum",
    "class",
    "order",
    "family",
    "genus",
    "species"
)