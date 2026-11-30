package com.ivy.balance

import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.junit.Test
import java.time.LocalDate

class NetWorthSamplingTest {

    @Test
    fun `1M samples every day up to today`() {
        // When
        val dates = netWorthSampleDates(NetWorthRange.Month1, TODAY, firstDay = LONG_AGO)

        // Then
        dates.first() shouldBe LocalDate.of(2026, 10, 30)
        dates.last() shouldBe TODAY
        dates.size shouldBe 32
    }

    @Test
    fun `1Y samples every week ending today`() {
        // When
        val dates = netWorthSampleDates(NetWorthRange.Year1, TODAY, firstDay = LONG_AGO)

        // Then
        dates.last() shouldBe TODAY
        dates.zipWithNext { a, b -> b.toEpochDay() - a.toEpochDay() }.toSet() shouldBe setOf(7L)
        dates.first().isBefore(TODAY.minusYears(1)) shouldBe false
    }

    @Test
    fun `history shorter than the range starts at the first transaction`() {
        // Given
        val firstDay = LocalDate.of(2026, 10, 3)

        // When
        val dates = netWorthSampleDates(NetWorthRange.Year1, TODAY, firstDay)

        // Then
        dates.first() shouldBe firstDay
        dates[1] shouldBe LocalDate.of(2026, 10, 5)
    }

    @Test
    fun `6M samples every day`() {
        // When
        val dates = netWorthSampleDates(NetWorthRange.Month6, TODAY, firstDay = LONG_AGO)

        // Then
        dates.first() shouldBe LocalDate.of(2026, 5, 30)
        dates.zipWithNext { a, b -> b.toEpochDay() - a.toEpochDay() }.toSet() shouldBe setOf(1L)
    }

    @Test
    fun `All samples every week back to the first transaction`() {
        // When
        val dates = netWorthSampleDates(NetWorthRange.All, TODAY, firstDay = LocalDate.of(2026, 10, 30))

        // Then
        dates shouldContainExactly listOf(
            LocalDate.of(2026, 10, 30),
            LocalDate.of(2026, 11, 2),
            LocalDate.of(2026, 11, 9),
            LocalDate.of(2026, 11, 16),
            LocalDate.of(2026, 11, 23),
            TODAY,
        )
    }

    @Test
    fun `month periods clamp the start day to short months`() {
        // When
        val periods = monthPeriods(
            today = LocalDate.of(2026, 3, 10),
            firstDay = LONG_AGO,
            startDayOfMonth = 31,
            limit = 2,
        )

        // Then
        periods shouldContainExactly listOf(
            MonthPeriod(LocalDate.of(2026, 2, 28), LocalDate.of(2026, 3, 10)),
            MonthPeriod(LocalDate.of(2026, 1, 31), LocalDate.of(2026, 2, 27)),
        )
    }

    @Test
    fun `month periods stop at the first transaction`() {
        // When
        val periods = monthPeriods(TODAY, firstDay = LocalDate.of(2026, 10, 15), startDayOfMonth = 1)

        // Then
        periods.map { it.start } shouldContainExactly listOf(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 10, 1))
    }

    companion object {
        private val TODAY = LocalDate.of(2026, 11, 30)
        private val LONG_AGO = LocalDate.of(2020, 1, 1)
    }
}
