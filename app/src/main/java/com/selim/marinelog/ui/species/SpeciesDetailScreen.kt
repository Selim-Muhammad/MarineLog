package com.selim.marinelog.ui.species

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.selim.marinelog.R
import com.selim.marinelog.model.SpeciesDetail
import com.selim.marinelog.ui.AppViewModelProvider
import com.selim.marinelog.ui.species.components.HabitatSection
import com.selim.marinelog.ui.species.components.SpeciesHeader
import com.selim.marinelog.ui.species.components.TaxonomySection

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
                            painter = painterResource(
                                R.drawable.ic_arrow_back
                            ),
                            contentDescription = stringResource(
                                R.string.cd_back
                            ),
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SpeciesHeader(detail = detail)

        TaxonomySection(
            classification = detail.classification,
            isPartial = detail.classificationIsPartial,
            showFullClassification = showFullClassification,
            onToggleFullClassification = {
                showFullClassification = !showFullClassification
            },
        )

        HabitatSection(
            marine = detail.habitat.marine,
            brackish = detail.habitat.brackish,
            freshwater = detail.habitat.freshwater,
            terrestrial = detail.habitat.terrestrial,
        )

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
                painter = painterResource(R.drawable.ic_add),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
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