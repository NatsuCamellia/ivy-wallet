package com.ivy.balance

import java.time.LocalDate
import kotlin.math.min

/** [months] back from today, or the whole history when null. */
enum class NetWorthRange(val months: Long?) {
    Month1(months = 1),
    Month3(months = 3),
    Month6(months = 6),
    Year1(months = 12),
    All(months = null),
}

/** A month period as the app defines it: from [start] (the start day of month) to [end], inclusive. */
data class MonthPeriod(val start: LocalDate, val end: LocalDate)

private const val DaysPerWeek = 7L

/**
 * The dates the chart samples for [range], oldest first, ending [today]. Daily for 1M/3M, weekly
 * for 6M/1Y, at each month-period end for All. Dates before [firstDay] are dropped and [firstDay]
 * becomes the first point, so the line starts at the first transaction.
 */
fun netWorthSampleDates(
    range: NetWorthRange,
    today: LocalDate,
    firstDay: LocalDate,
    startDayOfMonth: Int,
): List<LocalDate> {
    val rangeStart = range.months?.let(today::minusMonths) ?: firstDay
    val dates = when (range) {
        NetWorthRange.Month1, NetWorthRange.Month3 -> daily(from = rangeStart, to = today)
        NetWorthRange.Month6, NetWorthRange.Year1 -> weekly(from = rangeStart, to = today)
        NetWorthRange.All -> monthPeriods(today, firstDay, startDayOfMonth).map { it.end }.reversed()
    }.filter { !it.isBefore(firstDay) }
    val startsLate = firstDay.isAfter(rangeStart) || range == NetWorthRange.All
    return if (startsLate && dates.firstOrNull() != firstDay && !firstDay.isAfter(today)) {
        listOf(firstDay) + dates
    } else {
        dates
    }
}

/**
 * Month periods that overlap `firstDay..today`, newest first, at most [limit]. The current period
 * ends [today].
 */
fun monthPeriods(
    today: LocalDate,
    firstDay: LocalDate,
    startDayOfMonth: Int,
    limit: Int = Int.MAX_VALUE,
): List<MonthPeriod> {
    val periods = mutableListOf<MonthPeriod>()
    var start = periodStart(today, startDayOfMonth)
    var end = today
    while (periods.size < limit && !end.isBefore(firstDay)) {
        periods += MonthPeriod(start, end)
        end = start.minusDays(1)
        start = periodStart(end, startDayOfMonth)
    }
    return periods
}

private fun periodStart(date: LocalDate, startDayOfMonth: Int): LocalDate {
    val inMonth = date.withDayOfMonthSafe(startDayOfMonth)
    return if (date.isBefore(inMonth)) date.minusMonths(1).withDayOfMonthSafe(startDayOfMonth) else inMonth
}

private fun LocalDate.withDayOfMonthSafe(day: Int): LocalDate = withDayOfMonth(min(day, lengthOfMonth()))

private fun daily(from: LocalDate, to: LocalDate): List<LocalDate> =
    generateSequence(from) { it.plusDays(1) }.takeWhile { !it.isAfter(to) }.toList()

private fun weekly(from: LocalDate, to: LocalDate): List<LocalDate> =
    generateSequence(to) { it.minusDays(DaysPerWeek) }.takeWhile { !it.isBefore(from) }.toList().reversed()
