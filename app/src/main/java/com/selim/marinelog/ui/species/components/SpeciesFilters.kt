package com.selim.marinelog.ui.species.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.selim.marinelog.R
import com.selim.marinelog.model.SpeciesGroup
import com.selim.marinelog.model.SpeciesSummary
import com.selim.marinelog.ui.species.labelRes

@Composable
internal fun SpeciesGroupFilterRow(
    all: List<SpeciesSummary>,
    groups: List<SpeciesGroup>,
    selected: SpeciesGroup?,
    onGroupSelected: (SpeciesGroup?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = selected == null,
            onClick = { onGroupSelected(null) },
            label = {
                Text(stringResource(R.string.group_all))
            },
            leadingIcon = checkIconIf(selected == null),
        )

        groups.forEach { group ->
            val isSelected = group == selected

            FilterChip(
                selected = isSelected,
                onClick = { onGroupSelected(group) },
                label = {
                    Text(
                        stringResource(
                            R.string.chip_with_count,
                            stringResource(group.labelRes()),
                            all.count { it.group == group },
                        )
                    )
                },
                leadingIcon = checkIconIf(isSelected),
            )
        }
    }
}

private fun checkIconIf(
    show: Boolean
): (@Composable () -> Unit)? =
    if (show) {
        {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
            )
        }
    } else {
        null
    }