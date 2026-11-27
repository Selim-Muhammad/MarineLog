package com.selim.marinelog.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.util.Locale

class DateTimeFormatTest {

    private val english = Locale.ENGLISH
    private val arabic = Locale.forLanguageTag("ar")
    private val utc = ZoneId.of("UTC")

    @Test
    fun englishMonthUsesEnglishName() {
        val result = localizedMonthYearFormatter(english)
            .format(YearMonth.of(2026, 11))

        assertEquals("November 2026", result)
    }

    @Test
    fun arabicMonthContainsArabicText() {
        val result = localizedMonthYearFormatter(arabic)
            .format(YearMonth.of(2026, 11))

        assertTrue(
            result.any { it in '\u0600'..'\u06FF' }
        )
    }

    @Test
    fun dateFormattingChangesWithLanguage() {
        val instant = Instant.parse("2026-11-27T16:00:00Z")

        val englishResult =
            observedAtFormatter(english, utc).format(instant)

        val arabicResult =
            observedAtFormatter(arabic, utc).format(instant)

        assertNotEquals(englishResult, arabicResult)
    }

    @Test
    fun dateFormatterUsesRequestedTimeZone() {
        val zone = ZoneId.of("Asia/Dubai")

        val formatter = observedAtFormatter(english, zone)

        assertEquals(zone, formatter.zone)
    }
}