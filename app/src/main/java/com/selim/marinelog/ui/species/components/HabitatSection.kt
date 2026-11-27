package com.selim.marinelog.ui.species.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.selim.marinelog.R

@Composable
internal fun HabitatSection(
    marine: Boolean?,
    brackish: Boolean?,
    freshwater: Boolean?,
    terrestrial: Boolean?,
    modifier: Modifier = Modifier,
) {
    DetailSectionCard(
        title = stringResource(R.string.detail_habitat),
        modifier = modifier,
    ) {
        HabitatRow(R.string.habitat_marine, marine)

        HorizontalDivider()

        HabitatRow(R.string.habitat_brackish, brackish)

        HorizontalDivider()

        HabitatRow(R.string.habitat_freshwater, freshwater)

        HorizontalDivider()

        HabitatRow(R.string.habitat_terrestrial, terrestrial)
    }
}

@Composable
private fun HabitatRow(
    @StringRes labelRes: Int,
    value: Boolean?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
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