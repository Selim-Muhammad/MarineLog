package com.selim.marinelog.ui.journal.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.selim.marinelog.R
import com.selim.marinelog.model.Sighting
import com.selim.marinelog.ui.components.MarineLogDimens
import com.selim.marinelog.ui.components.SightingCard
import java.time.Instant
import java.time.format.DateTimeFormatter

@Composable
internal fun JournalSightingList(
    sightings: List<Sighting>,
    formatter: DateTimeFormatter,
    onEditSighting: (Long) -> Unit,
    onDeleteSighting: (Sighting) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = pluralStringResource(
                R.plurals.journal_count,
                sightings.size,
                sightings.size,
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 6.dp)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                },
        )

        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = MarineLogDimens.FabScrollClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(sightings, key = { it.id }) { sighting ->
                SightingCard(
                    sighting = sighting,
                    observedAtText = formatter.format(
                        Instant.ofEpochMilli(sighting.observedAt)
                    ),
                    onClick = {
                        onEditSighting(sighting.id)
                    },
                    onDelete = {
                        onDeleteSighting(sighting)
                    },
                )
            }
        }
    }
}

@Composable
internal fun EmptyJournal(
    isFiltering: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(
                start = 32.dp,
                end = 32.dp,
                top = 32.dp,
                bottom = MarineLogDimens.FabScrollClearance,
            )
            .semantics {
                liveRegion = LiveRegionMode.Polite
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (isFiltering) {
            Text(
                text = stringResource(R.string.journal_no_results),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
        } else {
            Text(
                text = stringResource(R.string.no_sightings),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )

            Text(
                text = stringResource(R.string.journal_empty_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}