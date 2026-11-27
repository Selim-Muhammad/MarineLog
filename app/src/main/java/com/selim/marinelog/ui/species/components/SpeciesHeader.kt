package com.selim.marinelog.ui.species.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.selim.marinelog.R
import com.selim.marinelog.model.SpeciesDetail
import com.selim.marinelog.ui.species.InfoChip
import com.selim.marinelog.ui.species.labelRes
import com.selim.marinelog.ui.species.localizedRank
import com.selim.marinelog.ui.species.localizedStatus

@Composable
internal fun SpeciesHeader(
    detail: SpeciesDetail,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = detail.scientificName,
                style = MaterialTheme.typography.headlineSmall,
                fontStyle = FontStyle.Italic,
                modifier = Modifier.semantics {
                    heading()
                },
            )

            detail.authority?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(
                rememberScrollState()
            ),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            InfoChip(
                stringResource(detail.group.labelRes())
            )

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
    }
}