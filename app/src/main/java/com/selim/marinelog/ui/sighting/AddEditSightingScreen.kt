package com.selim.marinelog.ui.sighting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.selim.marinelog.ui.components.PlaceholderPanel
import com.selim.marinelog.ui.components.RouteInfoCard
import com.selim.marinelog.ui.navigation.NEW_SIGHTING_ID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditSightingScreen(
    sightingId: Long,
    prefilledSpeciesName: String?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isEditMode = sightingId != NEW_SIGHTING_ID

    val routeLines = buildList {
        add(
            if (isEditMode)
                stringResource(
                    R.string.route_info_mode_edit,
                    sightingId
                )
            else
                stringResource(R.string.route_info_mode_add)
        )

        if (prefilledSpeciesName != null) {
            add(
                stringResource(
                    R.string.route_info_species,
                    prefilledSpeciesName
                )
            )
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (isEditMode)
                                R.string.edit_sighting
                            else
                                R.string.title_new_sighting
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(
                            painter = painterResource(
                                R.drawable.ic_close
                            ),
                            contentDescription = stringResource(
                                R.string.cd_close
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
                    R.string.placeholder_add_edit
                )
            )

            RouteInfoCard(lines = routeLines)
        }
    }
}