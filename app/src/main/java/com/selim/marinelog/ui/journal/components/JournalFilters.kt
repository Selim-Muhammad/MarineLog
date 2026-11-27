package com.selim.marinelog.ui.journal.components

import androidx.annotation.StringRes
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
import com.selim.marinelog.ui.journal.JournalFilter

@Composable
internal fun JournalFilterRow(
    selected: JournalFilter,
    onSelected: (JournalFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        JournalFilter.entries.forEach { filter ->
            val isSelected = filter == selected

            FilterChip(
                selected = isSelected,
                onClick = { onSelected(filter) },
                label = {
                    Text(stringResource(filter.labelRes()))
                },
                leadingIcon = if (isSelected) {
                    {
                        Icon(
                            painter = painterResource(
                                R.drawable.ic_check
                            ),
                            contentDescription = null,
                        )
                    }
                } else {
                    null
                },
            )
        }
    }
}

@StringRes
private fun JournalFilter.labelRes(): Int = when (this) {
    JournalFilter.ALL -> R.string.filter_all
    JournalFilter.THIS_MONTH -> R.string.filter_this_month
    JournalFilter.WITH_LOCATION -> R.string.filter_with_location
}