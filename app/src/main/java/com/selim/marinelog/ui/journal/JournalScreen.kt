package com.selim.marinelog.ui.journal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(
    onAddSighting: () -> Unit,
    onEditSighting: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.title_journal))
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddSighting,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.add_sighting),
                )
            }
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
                    R.string.placeholder_journal
                )
            )

            NavigationTestSection {
                OutlinedButton(
                    onClick = { onEditSighting(1L) }
                ) {
                    Text(
                        stringResource(R.string.nav_test_edit, 1L)
                    )
                }
            }
        }
    }
}