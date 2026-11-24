package com.selim.marinelog.ui.species

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.selim.marinelog.R
import com.selim.marinelog.ui.components.NavigationTestSection
import com.selim.marinelog.ui.components.PlaceholderPanel

private const val EXAMPLE_APHIA_ID = 137094

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeciesExplorerScreen(
    onOpenSpecies: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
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
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PlaceholderPanel(
                description = stringResource(
                    R.string.placeholder_explorer
                )
            )

            NavigationTestSection {
                OutlinedButton(
                    onClick = {
                        onOpenSpecies(EXAMPLE_APHIA_ID)
                    }
                ) {
                    Text(
                        stringResource(
                            R.string.nav_test_species,
                            EXAMPLE_APHIA_ID
                        )
                    )
                }
            }
        }
    }
}