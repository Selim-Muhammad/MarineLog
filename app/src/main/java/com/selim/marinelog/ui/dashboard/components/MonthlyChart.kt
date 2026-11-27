package com.selim.marinelog.ui.dashboard.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.selim.marinelog.R
import com.selim.marinelog.ui.components.isLargeFontScale
import com.selim.marinelog.ui.components.localizedMonthYearFormatter
import com.selim.marinelog.ui.dashboard.DashboardStats
import com.selim.marinelog.ui.dashboard.MonthlyCount
import com.selim.marinelog.ui.theme.CoralAccent
import java.time.format.TextStyle
import java.util.Locale

private const val BAR_DURATION_MS = 700
private const val BAR_STAGGER_MS = 70

private val ChartHeight = 120.dp
private val MinBarHeight = 3.dp

@Composable
internal fun MonthlyChartCard(
    monthly: List<MonthlyCount>,
    animate: Boolean,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[0]

    val monthYearFormatter = remember(locale) {
        localizedMonthYearFormatter(locale)
    }

    val maxCount = monthly.maxOfOrNull { it.count } ?: 0
    val window = monthly.map { it.month }

    val crossesYear = window.isNotEmpty() &&
            window.first().year != window.last().year

    val barDescriptions = monthly.map {
        stringResource(
            R.string.chart_bar_description,
            it.month.format(monthYearFormatter),
            it.count
        )
    }

    val chartDescription = stringResource(
        R.string.chart_content_description,
        barDescriptions.joinToString(
            stringResource(R.string.list_separator)
        )
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.chart_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )

            Text(
                text = stringResource(R.string.chart_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(8.dp))

            if (isLargeFontScale()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    monthly.forEachIndexed { index, item ->
                        key(item.month) {
                            AccessibleMonthBar(
                                item = item,
                                fraction = DashboardStats.barFraction(
                                    item.count, maxCount
                                ),
                                animate = animate,
                                index = index,
                                monthLabel = item.month.format(monthYearFormatter),
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clearAndSetSemantics {
                            contentDescription = chartDescription
                        },
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    monthly.forEachIndexed { index, item ->
                        key(item.month) {
                            MonthBar(
                                item = item,
                                fraction = DashboardStats.barFraction(
                                    item.count, maxCount
                                ),
                                animate = animate,
                                index = index,
                                showYear = DashboardStats.showsYearLabel(
                                    window, index
                                ),
                                reserveYearSpace = crossesYear,
                                locale = locale,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            if (maxCount == 0) {
                Spacer(Modifier.height(4.dp))

                Text(
                    text = stringResource(R.string.chart_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MonthBar(
    item: MonthlyCount,
    fraction: Float,
    animate: Boolean,
    index: Int,
    showYear: Boolean,
    reserveYearSpace: Boolean,
    locale: Locale,
    modifier: Modifier = Modifier,
) {
    val animatedFraction by animateFloatAsState(
        targetValue = if (animate) fraction else 0f,
        animationSpec = tween(
            durationMillis = BAR_DURATION_MS,
            delayMillis = index * BAR_STAGGER_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "monthBar",
    )

    val highlight = item.isCurrentMonth
    val labelWeight =
        if (highlight) FontWeight.Bold else FontWeight.Normal

    val barColor = when {
        highlight -> CoralAccent
        item.count == 0 ->
            MaterialTheme.colorScheme.surfaceContainerHighest
        else -> MaterialTheme.colorScheme.primary
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.number_format, item.count),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = labelWeight,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )

        Spacer(Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(ChartHeight),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(
                        maxOf(
                            ChartHeight * animatedFraction,
                            MinBarHeight
                        )
                    )
                    .clip(
                        RoundedCornerShape(
                            topStart = 6.dp,
                            topEnd = 6.dp
                        )
                    )
                    .background(barColor),
            )
        }

        Spacer(Modifier.height(6.dp))

        Text(
            text = item.month.month.getDisplayName(
                TextStyle.SHORT, locale
            ),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = labelWeight,
            maxLines = 1,
        )

        if (reserveYearSpace) {
            Text(
                text = if (showYear) {
                    stringResource(
                        R.string.number_format,
                        item.month.year
                    )
                } else {
                    " "
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AccessibleMonthBar(
    item: MonthlyCount,
    fraction: Float,
    animate: Boolean,
    index: Int,
    monthLabel: String,
) {
    val animatedFraction by animateFloatAsState(
        targetValue = if (animate) fraction else 0f,
        animationSpec = tween(
            durationMillis = BAR_DURATION_MS,
            delayMillis = index * BAR_STAGGER_MS,
            easing = FastOutSlowInEasing
        ),
        label = "accessibleMonthBar"
    )

    val description = stringResource(
        R.string.chart_bar_description,
        monthLabel,
        item.count
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = description
            },
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (item.isCurrentMonth)
                FontWeight.Bold else FontWeight.Normal,
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(
                    MaterialTheme.colorScheme.surfaceContainerHighest
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .fillMaxHeight()
                    .background(
                        if (item.isCurrentMonth) CoralAccent
                        else MaterialTheme.colorScheme.primary
                    )
            )
        }
    }
}