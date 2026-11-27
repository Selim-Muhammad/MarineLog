package com.selim.marinelog.ui.dashboard.components

import androidx.annotation.StringRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.selim.marinelog.R
import com.selim.marinelog.ui.components.isLargeFontScale

private const val COUNTER_DURATION_MS = 900

@Composable
internal fun StatRow(
    totalSightings: Int,
    speciesCount: Int,
    thisMonthCount: Int,
    animate: Boolean,
    modifier: Modifier = Modifier,
) {
    val stats = listOf(
        R.string.stat_sightings to totalSightings,
        R.string.stat_species to speciesCount,
        R.string.stat_this_month to thisMonthCount,
    )

    val valueColor = MaterialTheme.colorScheme.primary

    if (isLargeFontScale()) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            stats.forEach { (labelRes, value) ->
                StatCard(
                    labelRes = labelRes,
                    value = value,
                    animate = animate,
                    valueColor = valueColor,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            stats.forEach { (labelRes, value) ->
                StatCard(
                    labelRes = labelRes,
                    value = value,
                    animate = animate,
                    valueColor = valueColor,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    @StringRes labelRes: Int,
    value: Int,
    animate: Boolean,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(labelRes)

    val shownValue by animateIntAsState(
        targetValue = if (animate) value else 0,
        animationSpec = tween(
            durationMillis = COUNTER_DURATION_MS,
            easing = FastOutSlowInEasing
        ),
        label = "statCounter",
    )

    val description = stringResource(
        R.string.stat_content_description,
        label,
        value
    )

    Surface(
        modifier = modifier.clearAndSetSemantics {
            contentDescription = description
        },
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 8.dp,
                vertical = 12.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.number_format, shownValue),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                textAlign = TextAlign.Center,
            )

            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}