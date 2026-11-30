package com.ivy.balance

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.ivy.base.time.TimeConverter
import com.ivy.base.time.TimeProvider
import com.ivy.legacy.IvyWalletCtx
import com.ivy.legacy.domain.action.wallet.NetWorthHistory
import com.ivy.legacy.domain.action.wallet.NetWorthHistoryUseCase
import com.ivy.ui.ComposeViewModel
import com.ivy.wallet.domain.action.settings.BaseCurrencyAct
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import javax.inject.Inject

private const val MonthsShown = 6

@Stable
@HiltViewModel
class BalanceViewModel @Inject constructor(
    private val ivyContext: IvyWalletCtx,
    private val baseCurrencyAct: BaseCurrencyAct,
    private val netWorthHistoryUseCase: NetWorthHistoryUseCase,
    private val timeProvider: TimeProvider,
    private val timeConverter: TimeConverter,
) : ComposeViewModel<BalanceState, BalanceEvent>() {

    private var state by mutableStateOf<BalanceState>(BalanceState.Loading)
    private var range = NetWorthRange.Year1
    private var currency = ""
    private var history: NetWorthHistory? = null
    private var job: Job? = null

    @Composable
    override fun uiState(): BalanceState {
        LaunchedEffect(Unit) {
            start()
        }
        return state
    }

    override fun onEvent(event: BalanceEvent) {
        when (event) {
            is BalanceEvent.OnRangeSelected -> {
                range = event.range
                job?.cancel()
                job = viewModelScope.launch { refresh() }
            }
        }
    }

    private fun start() {
        job?.cancel()
        job = viewModelScope.launch {
            currency = baseCurrencyAct(Unit)
            history = netWorthHistoryUseCase.load(currency)
            refresh()
        }
    }

    private suspend fun refresh() {
        val history = history ?: return
        val firstTime = history.firstTransactionTime
        state = if (firstTime == null) {
            BalanceState.Empty
        } else {
            withContext(Dispatchers.Default) { content(history, firstTime) }
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun content(history: NetWorthHistory, firstTime: Instant): BalanceState.Content {
        val today = timeProvider.localDateNow()
        val firstDay = with(timeConverter) { firstTime.toLocalDate() }
        val startDayOfMonth = ivyContext.startDayOfMonth
        val points = netWorthSampleDates(range, today, firstDay, startDayOfMonth).map {
            NetWorthPoint(date = it, value = history.valueAt(it.endOfDay()))
        }
        val months = monthPeriods(today, firstDay, startDayOfMonth, limit = MonthsShown).map { period ->
            val value = history.valueAt(period.end.endOfDay())
            val before = history.valueAt(period.start.minusDays(1).endOfDay())
            MonthChange(month = YearMonth.from(period.start), value = value, change = value - before)
        }
        return BalanceState.Content(
            currency = currency,
            range = range,
            points = points.toImmutableList(),
            months = months.toImmutableList(),
            showExchangeNote = history.hasForeignCurrency,
        )
    }

    private fun LocalDate.endOfDay(): Instant = with(timeConverter) { atTime(LocalTime.MAX).toUTC() }
}
