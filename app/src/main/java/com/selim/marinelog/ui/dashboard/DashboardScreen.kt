package com.selim.marinelog.ui.dashboard

import androidx.annotation.StringRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.selim.marinelog.R
import com.selim.marinelog.model.Sighting
import com.selim.marinelog.ui.AppViewModelProvider
import com.selim.marinelog.ui.components.LightStatusBarIcons
import com.selim.marinelog.ui.components.rememberObservedAtFormatter
import com.selim.marinelog.ui.theme.CoralAccent
import com.selim.marinelog.ui.theme.OceanDeep
import com.selim.marinelog.ui.theme.OceanFoam
import com.selim.marinelog.ui.theme.OceanTeal
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import com.selim.marinelog.ui.components.localizedMonthYearFormatter

private const val COUNTER_DURATION_MS = 900
private const val BAR_DURATION_MS = 700
private const val BAR_STAGGER_MS = 70

private val ChartHeight = 120.dp
private val MinBarHeight = 3.dp

@Composable
fun DashboardScreen(
    onAddSighting: () -> Unit,
    onOpenSighting: (Long) -> Unit,
    onSeeAllSightings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    ),
) {
    LightStatusBarIcons()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var animationStarted by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(uiState.isLoading, uiState.loadFailed) {
        if (!uiState.isLoading && !uiState.loadFailed) {
            withFrameNanos { }
            animationStarted = true
        } else {
            animationStarted = false
        }
    }

    val animate = animationStarted &&
            !uiState.isLoading &&
            !uiState.loadFailed

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddSighting,
                icon = {
                    Icon(
                        painterResource(R.drawable.ic_add),
                        contentDescription = null
                    )
                },
                text = {
                    Text(stringResource(R.string.add_sighting))
                },
                containerColor =
                    MaterialTheme.colorScheme.tertiaryContainer,
                contentColor =
                    MaterialTheme.colorScheme.onTertiaryContainer,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            DashboardHeader {
                if (!uiState.isLoading && !uiState.loadFailed) {
                    StatRow(
                        uiState = uiState,
                        animate = animate
                    )
                }
            }

            Column(
                modifier = Modifier.padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 16.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                when {
                    uiState.isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    uiState.loadFailed -> {
                        Text(
                            text = stringResource(
                                R.string.dashboard_load_failed
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.semantics {
                                liveRegion = LiveRegionMode.Polite
                            },
                        )
                    }

                    else -> {
                        MonthlyChartCard(
                            monthly = uiState.monthlyCounts,
                            animate = animate,
                        )

                        RecentSightingsCard(
                            recent = uiState.recentSightings,
                            onOpenSighting = onOpenSighting,
                            onSeeAll = onSeeAllSightings,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardHeader(
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(OceanDeep, OceanTeal)
                )
            )
            .statusBarsPadding()
            .padding(
                start = 24.dp,
                end = 24.dp,
                top = 24.dp,
                bottom = 24.dp
            ),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            modifier = Modifier.semantics { heading() },
        )

        Text(
            text = stringResource(R.string.app_tagline),
            style = MaterialTheme.typography.titleMedium,
            color = OceanFoam,
        )

        Text(
            text = stringResource(R.string.welcome_message),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
        )

        Spacer(Modifier.height(12.dp))

        content()
    }
}

@Composable
private fun StatRow(
    uiState: DashboardUiState,
    animate: Boolean,
) {
    val stats = listOf(
        R.string.stat_sightings to uiState.totalSightings,
        R.string.stat_species to uiState.speciesCount,
        R.string.stat_this_month to uiState.thisMonthCount
    )

    val fontScale = LocalDensity.current.fontScale

    if (fontScale > 1.3f) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            stats.forEach { (label, value) ->
                StatCard(
                    labelRes = label,
                    value = value,
                    animate = animate,
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            stats.forEach { (label, value) ->
                StatCard(
                    labelRes = label,
                    value = value,
                    animate = animate,
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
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
                text = stringResource(
                    R.string.number_format,
                    shownValue
                ),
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

@Composable
private fun MonthlyChartCard(
    monthly: List<MonthlyCount>,
    animate: Boolean,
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
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        ),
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

            if (LocalDensity.current.fontScale > 1.3f) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    monthly.forEachIndexed { index, item ->
                        AccessibleMonthBar(
                            item = item,
                            fraction = DashboardStats.barFraction(
                                item.count, maxCount
                            ),
                            animate = animate,
                            index = index,
                            monthLabel = item.month.format(
                                monthYearFormatter
                            )
                        )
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
        if (highlight) FontWeight.Bold
        else FontWeight.Normal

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
            text = stringResource(
                R.string.number_format,
                item.count
            ),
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
                TextStyle.SHORT,
                locale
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
            fontWeight = if (item.isCurrentMonth) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            }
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

@Composable
private fun RecentSightingsCard(
    recent: List<Sighting>,
    onOpenSighting: (Long) -> Unit,
    onSeeAll: () -> Unit,
) {
    val formatter = rememberObservedAtFormatter()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        ),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.recent_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                )

                TextButton(onClick = onSeeAll) {
                    Text(stringResource(R.string.action_see_all))
                }
            }

            if (recent.isEmpty()) {
                Text(
                    text = stringResource(R.string.recent_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 12.dp
                    ),
                )
            } else {
                recent.forEachIndexed { index, sighting ->
                    key(sighting.id) {
                        if (index > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(
                                    horizontal = 16.dp
                                ),
                                color =
                                    MaterialTheme.colorScheme.outlineVariant,
                            )
                        }

                        RecentSightingRow(
                            sighting = sighting,
                            observedAtText = formatter.format(
                                Instant.ofEpochMilli(
                                    sighting.observedAt
                                )
                            ),
                            onClick = {
                                onOpenSighting(sighting.id)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentSightingRow(
    sighting: Sighting,
    observedAtText: String,
    onClick: () -> Unit,
) {
    val lat = sighting.latitude
    val lon = sighting.longitude

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(
                onClickLabel = stringResource(
                    R.string.edit_sighting
                ),
                onClick = onClick,
            )
            .padding(
                horizontal = 16.dp,
                vertical = 10.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = sighting.speciesName,
                style = MaterialTheme.typography.titleSmall,
            )

            Text(
                text = observedAtText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    painter = painterResource(
                        if (lat != null && lon != null) {
                            R.drawable.ic_location_on
                        } else {
                            R.drawable.ic_location_off
                        }
                    ),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )

                Text(
                    text = if (lat != null && lon != null) {
                        stringResource(
                            R.string.coordinates_format,
                            lat,
                            lon
                        )
                    } else {
                        stringResource(R.string.location_none)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Icon(
            painter = painterResource(
                R.drawable.ic_chevron_right
            ),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}