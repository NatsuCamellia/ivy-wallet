package com.ivy.balance

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import java.time.LocalDate
import java.time.YearMonth

@Immutable
sealed interface BalanceState {
    data object Loading : BalanceState

    data object Empty : BalanceState

    data class Content(
        val currency: String,
        val range: NetWorthRange,
        /** Oldest first; the last point is the current net worth. */
        val points: ImmutableList<NetWorthPoint>,
        /** Newest first. */
        val months: ImmutableList<MonthChange>,
        val showExchangeNote: Boolean,
    ) : BalanceState
}

data class NetWorthPoint(val date: LocalDate, val value: Double)

/** Net worth at the end of [month]'s period (or now, for the current one) and its change over the period. */
data class MonthChange(val month: YearMonth, val value: Double, val change: Double)
