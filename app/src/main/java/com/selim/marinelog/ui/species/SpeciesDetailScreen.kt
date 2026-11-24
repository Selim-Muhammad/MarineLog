package com.selim.marinelog.ui.species

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.selim.marinelog.R
import com.selim.marinelog.ui.components.NavigationTestSection
import com.selim.marinelog.ui.components.PlaceholderPanel
import com.selim.marinelog.ui.components.RouteInfoCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeciesDetailScreen(
    aphiaId: Int,
    onBack: () -> Unit,
    onLogSighting: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val exampleName = stringResource(
        R.string.example_species_name
    )

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.species_details)
                    )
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PlaceholderPanel(
                description = stringResource(
                    R.string.placeholder_detail
                )
            )

            RouteInfoCard(
                lines = listOf(
                    stringResource(
                        R.string.route_info_aphia,
                        aphiaId
                    )
                )
            )

            NavigationTestSection {
                Button(
                    onClick = {
                        onLogSighting(exampleName)
                    }
                ) {
                    Text(
                        stringResource(
                            R.string.nav_test_log_sighting
                        )
                    )
                }
            }
        }
    }
}