package com.selim.marinelog.ui.species

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.selim.marinelog.R
import com.selim.marinelog.data.repository.ApiResult
import com.selim.marinelog.data.repository.FailureReason
import com.selim.marinelog.model.SpeciesGroup

@Composable
internal fun LoadingPanel(
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator()

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .padding(top = 16.dp)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                },
        )
    }
}

@Composable
internal fun MessagePanel(
    title: String?,
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp)
            .semantics {
                liveRegion = LiveRegionMode.Polite
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.size(8.dp))
        }

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun ErrorPanel(
    failure: ApiResult.Failure,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val title: String
    val message: String

    when (failure.reason) {
        FailureReason.OFFLINE -> {
            title = stringResource(R.string.error_offline_title)
            message = stringResource(R.string.error_offline_message)
        }

        FailureReason.TIMEOUT -> {
            title = stringResource(R.string.error_timeout_title)
            message = stringResource(R.string.error_timeout_message)
        }

        FailureReason.SERVER -> {
            title = stringResource(R.string.error_server_title)
            message = stringResource(
                R.string.error_server_message,
                failure.httpCode ?: 0
            )
        }

        FailureReason.MALFORMED -> {
            title = stringResource(R.string.error_malformed_title)
            message = stringResource(R.string.error_malformed_message)
        }

        FailureReason.NOT_FOUND -> {
            title = stringResource(R.string.error_not_found_title)
            message = stringResource(R.string.error_not_found_message)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp)
            .semantics {
                liveRegion = LiveRegionMode.Polite
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_wifi_off),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(48.dp),
        )

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp),
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(
                top = 6.dp,
                bottom = 16.dp
            ),
        )

        Button(onClick = onRetry) {
            Icon(
                painter = painterResource(R.drawable.ic_refresh),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )

            Spacer(Modifier.width(8.dp))

            Text(stringResource(R.string.retry))
        }
    }
}

@Composable
internal fun InfoChip(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(
                horizontal = 8.dp,
                vertical = 3.dp
            ),
        )
    }
}

@StringRes
internal fun SpeciesGroup.labelRes(): Int = when (this) {
    SpeciesGroup.MAMMALS -> R.string.group_mammals
    SpeciesGroup.FISH -> R.string.group_fish
    SpeciesGroup.SHARKS_RAYS -> R.string.group_sharks_rays
    SpeciesGroup.REPTILES -> R.string.group_reptiles
    SpeciesGroup.BIRDS -> R.string.group_birds
    SpeciesGroup.MOLLUSCS -> R.string.group_molluscs
    SpeciesGroup.CNIDARIANS -> R.string.group_cnidarians
    SpeciesGroup.ARTHROPODS -> R.string.group_arthropods
    SpeciesGroup.OTHER -> R.string.group_other
}