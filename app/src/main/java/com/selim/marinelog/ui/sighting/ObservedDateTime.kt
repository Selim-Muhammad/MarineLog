package com.selim.marinelog.ui.sighting

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

fun toPickerUtcMillis(
    epochMillis: Long,
    zone: ZoneId = ZoneId.systemDefault()
): Long =
    Instant.ofEpochMilli(epochMillis)
        .atZone(zone)
        .toLocalDate()
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

fun todayPickerUtcMillis(
    zone: ZoneId = ZoneId.systemDefault()
): Long =
    LocalDate.now(zone)
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

fun combinePickedDateTime(
    dateUtcMillis: Long,
    hour: Int,
    minute: Int,
    zone: ZoneId
): Long =
    Instant.ofEpochMilli(dateUtcMillis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
        .atTime(hour, minute)
        .atZone(zone)
        .toInstant()
        .toEpochMilli()