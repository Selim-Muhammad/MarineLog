package com.selim.marinelog.ui.dashboard

import java.time.Instant
import java.time.Month
import java.time.YearMonth
import java.time.ZoneId

data class MonthlyCount(
    val month: YearMonth,
    val count: Int,
    val isCurrentMonth: Boolean,
)

object DashboardStats {

    fun monthWindow(current: YearMonth, months: Int): List<YearMonth> {
        require(months > 0) { "months must be positive" }
        return (months - 1 downTo 0).map {
            current.minusMonths(it.toLong())
        }
    }

    fun windowStartMillis(
        current: YearMonth,
        months: Int,
        zone: ZoneId
    ): Long =
        monthWindow(current, months).first()
            .atDay(1)
            .atStartOfDay(zone)
            .toInstant()
            .toEpochMilli()

    fun windowEndMillis(
        current: YearMonth,
        zone: ZoneId
    ): Long =
        current.plusMonths(1)
            .atDay(1)
            .atStartOfDay(zone)
            .toInstant()
            .toEpochMilli()

    fun monthlyCounts(
        observedAtMillis: List<Long>,
        current: YearMonth,
        months: Int,
        zone: ZoneId,
    ): List<MonthlyCount> {
        val window = monthWindow(current, months)

        val counts = observedAtMillis
            .groupingBy {
                YearMonth.from(
                    Instant.ofEpochMilli(it).atZone(zone)
                )
            }
            .eachCount()

        return window.map { month ->
            MonthlyCount(
                month = month,
                count = counts[month] ?: 0,
                isCurrentMonth = month == current,
            )
        }
    }

    fun currentMonthCount(monthly: List<MonthlyCount>): Int =
        monthly.firstOrNull { it.isCurrentMonth }?.count ?: 0

    fun barFraction(count: Int, maxCount: Int): Float =
        if (maxCount <= 0 || count <= 0) 0f
        else (count.toFloat() / maxCount).coerceIn(0f, 1f)

    fun showsYearLabel(
        window: List<YearMonth>,
        index: Int
    ): Boolean {
        if (window.isEmpty() ||
            window.first().year == window.last().year
        ) return false

        return index == 0 || window[index].month == Month.JANUARY
    }
}