package com.selim.marinelog.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.time.format.FormatStyle
import java.util.Locale

fun observedAtFormatter(
    locale: Locale,
    zone: ZoneId = ZoneId.systemDefault(),
): DateTimeFormatter =
    DateTimeFormatter
        .ofLocalizedDateTime(
            FormatStyle.MEDIUM,
            FormatStyle.SHORT
        )
        .withLocale(locale)
        .withDecimalStyle(DecimalStyle.of(locale))
        .withZone(zone)

fun localizedMonthYearFormatter(
    locale: Locale
): DateTimeFormatter =
    DateTimeFormatter
        .ofPattern("MMMM yyyy", locale)
        .withDecimalStyle(DecimalStyle.of(locale))

@Composable
fun rememberObservedAtFormatter(): DateTimeFormatter {
    val locale = LocalConfiguration.current.locales[0]

    return remember(locale) {
        observedAtFormatter(locale)
    }
}