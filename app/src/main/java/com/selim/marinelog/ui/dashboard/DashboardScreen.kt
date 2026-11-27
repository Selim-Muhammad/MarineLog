package com.selim.marinelog.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.selim.marinelog.R
import com.selim.marinelog.ui.AppViewModelProvider
import com.selim.marinelog.ui.components.LightStatusBarIcons
import com.selim.marinelog.ui.components.MarineLogDimens
import com.selim.marinelog.ui.dashboard.components.DashboardHeader
import com.selim.marinelog.ui.dashboard.components.MonthlyChartCard
import com.selim.marinelog.ui.dashboard.components.RecentSightingsCard
import com.selim.marinelog.ui.dashboard.components.StatRow

@Composable
fun DashboardScreen(
    onAddSighting: () -> Unit,
    onOpenSighting: (Long) -> Unit,
    onSeeAllSightings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    ),
) {
    LightStatusBarIcons()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var animationStarted by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isLoading, uiState.loadFailed) {
        if (!uiState.isLoading && !uiState.loadFailed) {
            withFrameNanos { }
            animationStarted = true
        } else {
            animationStarted = false
        }
    }

    val animate = animationStarted &&
            !uiState.isLoading &&
            !uiState.loadFailed

    val scrollState = rememberScrollState()

    val fabExpanded by remember(scrollState) {
        derivedStateOf {
            scrollState.value == 0 ||
                    scrollState.value >= scrollState.maxValue
        }
    }

    val addSightingLabel = stringResource(R.string.add_sighting)

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddSighting,
                expanded = fabExpanded,
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription =
                            if (fabExpanded) null else addSightingLabel,
                    )
                },
                text = { Text(addSightingLabel) },
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState),
        ) {
            DashboardHeader {
                if (!uiState.isLoading && !uiState.loadFailed) {
                    StatRow(
                        totalSightings = uiState.totalSightings,
                        speciesCount = uiState.speciesCount,
                        thisMonthCount = uiState.thisMonthCount,
                        animate = animate,
                    )
                }
            }

            Column(
                modifier = Modifier.padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 16.dp,
                    bottom = MarineLogDimens.FabScrollClearance,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                when {
                    uiState.isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    uiState.loadFailed -> {
                        Text(
                            text = stringResource(
                                R.string.dashboard_load_failed
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.semantics {
                                liveRegion = LiveRegionMode.Polite
                            },
                        )
                    }

                    else -> {
                        MonthlyChartCard(
                            monthly = uiState.monthlyCounts,
                            animate = animate,
                        )

                        RecentSightingsCard(
                            recent = uiState.recentSightings,
                            onOpenSighting = onOpenSighting,
                            onSeeAll = onSeeAllSightings,
                        )
                    }
                }
            }
        }
    }
}