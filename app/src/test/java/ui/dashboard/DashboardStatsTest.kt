package com.selim.marinelog.ui.dashboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset

class DashboardStatsTest {

    private val utc: ZoneId = ZoneOffset.UTC
    private val nov2026 = YearMonth.of(2026, 11)

    private fun millis(
        iso: String,
        zone: ZoneId = utc
    ): Long =
        LocalDateTime.parse(iso)
            .atZone(zone)
            .toInstant()
            .toEpochMilli()

    @Test
    fun emptyDatabase_givesSixZeroMonths_withCurrentMonthLast() {
        val result = DashboardStats.monthlyCounts(
            emptyList(), nov2026, 6, utc
        )

        assertEquals(6, result.size)
        assertTrue(result.all { it.count == 0 })
        assertEquals(YearMonth.of(2026, 6), result.first().month)
        assertEquals(nov2026, result.last().month)
        assertTrue(result.last().isCurrentMonth)
        assertEquals(1, result.count { it.isCurrentMonth })
        assertEquals(0, DashboardStats.currentMonthCount(result))
    }

    @Test
    fun countsPerMonth_fillsEmptyMonths_andIgnoresOutsideWindow() {
        val times = listOf(
            millis("2026-05-31T23:59:59"),
            millis("2026-06-01T00:00:00"),
            millis("2026-08-10T09:00:00"),
            millis("2026-08-20T09:00:00"),
            millis("2026-11-27T14:00:00"),
            millis("2026-12-01T00:00:00"),
        )

        val counts = DashboardStats.monthlyCounts(
            times, nov2026, 6, utc
        ).map { it.count }

        assertEquals(listOf(1, 0, 2, 0, 0, 1), counts)
    }

    @Test
    fun yearBoundary_windowCrossesIntoNewYear() {
        val feb2027 = YearMonth.of(2027, 2)

        val times = listOf(
            millis("2026-08-31T12:00:00"),
            millis("2026-12-24T10:00:00"),
            millis("2027-01-01T00:30:00"),
            millis("2027-02-14T08:00:00"),
        )

        val result = DashboardStats.monthlyCounts(
            times, feb2027, 6, utc
        )

        assertEquals(
            listOf(
                "2026-09", "2026-10", "2026-11",
                "2026-12", "2027-01", "2027-02"
            ),
            result.map { it.month.toString() }
        )

        assertEquals(
            listOf(0, 0, 0, 1, 1, 1),
            result.map { it.count }
        )

        assertEquals(1, DashboardStats.currentMonthCount(result))
    }

    @Test
    fun monthIsDecidedInTheDeviceTimeZone() {
        val dec2026 = YearMonth.of(2026, 12)

        val lateOn30Nov =
            Instant.parse("2026-11-30T22:30:00Z").toEpochMilli()

        val dublin = DashboardStats.monthlyCounts(
            listOf(lateOn30Nov),
            dec2026,
            6,
            ZoneId.of("Europe/Dublin")
        )

        val dubai = DashboardStats.monthlyCounts(
            listOf(lateOn30Nov),
            dec2026,
            6,
            ZoneId.of("Asia/Dubai")
        )

        assertEquals(
            1,
            dublin.first {
                it.month == YearMonth.of(2026, 11)
            }.count
        )

        assertEquals(
            1,
            dubai.first { it.month == dec2026 }.count
        )
    }

    @Test
    fun windowBounds_areStartOfOldestMonth_toStartOfNextMonth() {
        assertEquals(
            Instant.parse("2026-06-01T00:00:00Z").toEpochMilli(),
            DashboardStats.windowStartMillis(nov2026, 6, utc)
        )

        assertEquals(
            Instant.parse("2026-12-01T00:00:00Z").toEpochMilli(),
            DashboardStats.windowEndMillis(nov2026, utc)
        )
    }

    @Test
    fun windowEnd_crossesYearInDecember() {
        assertEquals(
            Instant.parse("2027-01-01T00:00:00Z").toEpochMilli(),
            DashboardStats.windowEndMillis(
                YearMonth.of(2026, 12), utc
            )
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun windowMustContainAtLeastOneMonth() {
        DashboardStats.monthWindow(nov2026, 0)
    }

    @Test
    fun barFraction_scalesToTallestBar_andHandlesNoData() {
        assertEquals(0f, DashboardStats.barFraction(0, 0), 0f)
        assertEquals(0f, DashboardStats.barFraction(0, 7), 0f)
        assertEquals(0.5f, DashboardStats.barFraction(3, 6), 0.0001f)
        assertEquals(1f, DashboardStats.barFraction(7, 7), 0f)
    }

    @Test
    fun yearLabels_onlyWhenWindowCrossesAYear() {
        val sameYear = DashboardStats.monthWindow(nov2026, 6)

        assertFalse(
            sameYear.indices.any {
                DashboardStats.showsYearLabel(sameYear, it)
            }
        )

        val crossing = DashboardStats.monthWindow(
            YearMonth.of(2027, 2), 6
        )

        val labelled = crossing.indices.filter {
            DashboardStats.showsYearLabel(crossing, it)
        }

        assertEquals(listOf(0, 4), labelled)
    }
}