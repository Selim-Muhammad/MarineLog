package com.selim.marinelog.ui.species.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.selim.marinelog.R
import com.selim.marinelog.model.TaxonRank
import com.selim.marinelog.ui.species.localizedRank
import java.util.Locale

private val MAIN_RANKS = setOf(
    "kingdom",
    "phylum",
    "class",
    "order",
    "family",
    "genus",
    "species",
)

@Composable
internal fun DetailSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics {
                heading()
            },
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
internal fun TaxonomySection(
    classification: List<TaxonRank>,
    isPartial: Boolean,
    showFullClassification: Boolean,
    onToggleFullClassification: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val mainRanks = classification
        .filter {
            it.rank.lowercase(Locale.ROOT) in MAIN_RANKS
        }
        .ifEmpty { classification }

    val shownRanks =
        if (showFullClassification) classification
        else mainRanks

    DetailSectionCard(
        title = stringResource(R.string.detail_classification),
        modifier = modifier,
    ) {
        if (isPartial) {
            Text(
                text = stringResource(
                    R.string.detail_partial_classification
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        }

        shownRanks.forEachIndexed { index, rank ->
            if (index > 0) {
                HorizontalDivider()
            }

            RankRow(rank)
        }

        if (classification.size > mainRanks.size) {
            TextButton(
                onClick = onToggleFullClassification
            ) {
                Text(
                    if (showFullClassification) {
                        stringResource(R.string.detail_show_main)
                    } else {
                        stringResource(
                            R.string.detail_show_full,
                            classification.size
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun RankRow(rank: TaxonRank) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = localizedRank(rank.rank),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.45f),
        )

        Text(
            text = rank.name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(0.55f),
        )
    }
}
