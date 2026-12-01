package com.ivy.legacy.domain.action.wallet

import arrow.core.Some
import com.ivy.base.time.TimeProvider
import com.ivy.data.db.dao.read.ExchangeRatesDao
import com.ivy.data.model.Transaction
import com.ivy.data.model.Transfer
import com.ivy.data.repository.TransactionRepository
import com.ivy.data.temp.migration.getAccountId
import com.ivy.legacy.datamodel.ExchangeRate
import com.ivy.legacy.datamodel.temp.toLegacyDomain
import com.ivy.legacy.domain.pure.transaction.AccountValueFunctions
import com.ivy.legacy.utils.ivyMinTime
import com.ivy.wallet.domain.action.account.AccountsAct
import com.ivy.wallet.domain.action.account.CalcAccBalanceAct
import com.ivy.wallet.domain.action.wallet.CalcWalletBalanceAct
import com.ivy.wallet.domain.pure.exchange.ExchangeData
import com.ivy.wallet.domain.pure.exchange.exchange
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

/**
 * Builds the wallet's net worth over time with the same rules as [CalcWalletBalanceAct]:
 * accounts included in the balance, settled transactions up to now, converted to the base
 * currency at the current exchange rates. Loads all transactions once.
 */
class NetWorthHistoryUseCase @Inject constructor(
    private val accountsAct: AccountsAct,
    private val transactionRepository: TransactionRepository,
    private val exchangeRatesDao: ExchangeRatesDao,
    private val timeProvider: TimeProvider,
) {
    suspend fun load(baseCurrency: String): NetWorthHistory {
        val now = timeProvider.utcNow()
        val minTime = ivyMinTime()
        val accounts = accountsAct(Unit).filter { it.includeInBalance }
        val changes = accounts.associate { it.id to mutableListOf<Pair<Instant, BigDecimal>>() }

        transactionRepository.findAll()
            .filter { it.settled && it.time in minTime..now }
            .forEach { trn ->
                trn.affectedAccounts().forEach { accountId ->
                    changes[accountId]?.add(trn.time to AccountValueFunctions.balance(trn, accountId))
                }
            }

        val series = accounts.map { account ->
            val sorted = changes.getValue(account.id).sortedBy { it.first }
            var running = BigDecimal.ZERO
            AccountSeries(
                currency = account.currency ?: baseCurrency,
                times = sorted.map { it.first },
                balances = sorted.map { (_, delta) -> running.add(delta).also { running = it } },
            )
        }
        return NetWorthHistory(baseCurrency, series, exchangeRatesDao)
    }

    /**
     * Lists the account once per DAO query that [CalcAccBalanceAct] would return the transaction
     * from: a transfer to the same account appears in both, so it is counted twice there too.
     */
    private fun Transaction.affectedAccounts(): List<UUID> = listOfNotNull(
        getAccountId(),
        (this as? Transfer)?.toAccount?.value,
    )
}

class AccountSeries(
    val currency: String,
    val times: List<Instant>,
    /** Running balance in [currency] right after each entry of [times]. */
    val balances: List<BigDecimal>,
) {
    fun balanceAt(instant: Instant): BigDecimal {
        var lo = 0
        var hi = times.size
        while (lo < hi) {
            val mid = (lo + hi) / 2
            if (times[mid] <= instant) lo = mid + 1 else hi = mid
        }
        return if (lo == 0) BigDecimal.ZERO else balances[lo - 1]
    }
}

class NetWorthHistory(
    private val baseCurrency: String,
    private val accounts: List<AccountSeries>,
    private val exchangeRatesDao: ExchangeRatesDao,
) {
    private val rates = mutableMapOf<Pair<String, String>, ExchangeRate?>()

    val firstTransactionTime: Instant? = accounts.mapNotNull { it.times.firstOrNull() }.minOrNull()

    /** True when an included account is held in a currency other than the base currency. */
    val hasForeignCurrency: Boolean = accounts.any { it.currency != baseCurrency }

    suspend fun valueAt(instant: Instant): Double = accounts.fold(BigDecimal.ZERO) { sum, account ->
        val converted = exchange(
            data = ExchangeData(
                baseCurrency = baseCurrency,
                fromCurrency = Some(account.currency),
                toCurrency = baseCurrency,
            ),
            amount = account.balanceAt(instant),
            getExchangeRate = ::rate,
        )
        sum + (converted.getOrNull() ?: BigDecimal.ZERO)
    }.toDouble()

    private suspend fun rate(base: String, currency: String): ExchangeRate? {
        val key = base to currency
        if (key !in rates) {
            rates[key] = exchangeRatesDao.findByBaseCurrencyAndCurrency(base, currency)?.toLegacyDomain()
        }
        return rates[key]
    }
}
