package com.ivy.legacy.domain.action.wallet

import com.ivy.base.time.TimeProvider
import com.ivy.data.db.dao.read.AccountDao
import com.ivy.data.db.dao.read.ExchangeRatesDao
import com.ivy.data.db.entity.AccountEntity
import com.ivy.data.db.entity.ExchangeRateEntity
import com.ivy.data.model.AccountId
import com.ivy.data.model.Expense
import com.ivy.data.model.Income
import com.ivy.data.model.PositiveValue
import com.ivy.data.model.Transaction
import com.ivy.data.model.TransactionId
import com.ivy.data.model.TransactionMetadata
import com.ivy.data.model.Transfer
import com.ivy.data.model.primitive.AssetCode
import com.ivy.data.model.primitive.PositiveDouble
import com.ivy.data.repository.TransactionRepository
import com.ivy.data.temp.migration.getAccountId
import com.ivy.wallet.domain.action.account.AccTrnsAct
import com.ivy.wallet.domain.action.account.AccountsAct
import com.ivy.wallet.domain.action.account.CalcAccBalanceAct
import com.ivy.wallet.domain.action.exchange.ExchangeAct
import com.ivy.wallet.domain.action.wallet.CalcWalletBalanceAct
import com.ivy.wallet.domain.pure.data.ClosedTimeRange
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.util.UUID

class NetWorthHistoryUseCaseTest {

    private val accountDao = mockk<AccountDao>()
    private val exchangeRatesDao = mockk<ExchangeRatesDao>()
    private val transactionRepository = mockk<TransactionRepository>()
    private val timeProvider = mockk<TimeProvider> { every { utcNow() } returns NOW }

    private lateinit var useCase: NetWorthHistoryUseCase
    private lateinit var calcWalletBalanceAct: CalcWalletBalanceAct

    @Before
    fun setup() {
        val accountsAct = AccountsAct(accountDao)
        useCase = NetWorthHistoryUseCase(accountsAct, transactionRepository, exchangeRatesDao, timeProvider)
        calcWalletBalanceAct = CalcWalletBalanceAct(
            accountsAct = accountsAct,
            calcAccBalanceAct = CalcAccBalanceAct(AccTrnsAct(transactionRepository), timeProvider),
            exchangeAct = ExchangeAct(exchangeRatesDao),
        )
        coEvery { accountDao.findAll(any()) } returns listOf(
            account(TWD_ACC, "TWD"),
            account(USD_ACC, "USD"),
            account(NO_CURRENCY_ACC, null),
            account(EXCLUDED_ACC, "TWD", includeInBalance = false),
        )
        coEvery { exchangeRatesDao.findByBaseCurrencyAndCurrency(any(), any()) } answers {
            if (secondArg<String>() == "USD") ExchangeRateEntity("TWD", "USD", 0.031) else null
        }
        givenTransactions(
            income(TWD_ACC, 50_000.0, "TWD", day(1)),
            expense(TWD_ACC, 1_200.0, "TWD", day(2)),
            transfer(TWD_ACC, 31_000.0, "TWD", USD_ACC, 1_000.0, "USD", day(3)),
            transfer(TWD_ACC, 500.0, "TWD", TWD_ACC, 500.0, "TWD", day(4)),
            transfer(TWD_ACC, 2_000.0, "TWD", EXCLUDED_ACC, 2_000.0, "TWD", day(5)),
            income(USD_ACC, 40.0, "USD", day(6)),
            income(NO_CURRENCY_ACC, 300.0, "TWD", day(7)),
            income(EXCLUDED_ACC, 9_999.0, "TWD", day(8)),
            income(TWD_ACC, 7_000.0, "TWD", day(9), settled = false),
            income(TWD_ACC, 8_000.0, "TWD", NOW.plusSeconds(3_600)),
        )
    }

    @Test
    fun `value at now equals the wallet balance`() = runTest {
        // When
        val history = useCase.load("TWD")

        // Then
        val expected = calcWalletBalanceAct(CalcWalletBalanceAct.Input("TWD")).toDouble()
        history.valueAt(NOW) shouldBe (expected plusOrMinus 1e-6)
    }

    @Test
    fun `value at a past instant equals the wallet balance up to that instant`() = runTest {
        // Given
        val instant = day(5).plusSeconds(60)

        // When
        val history = useCase.load("TWD")

        // Then
        val expected = calcWalletBalanceAct(
            CalcWalletBalanceAct.Input("TWD", range = ClosedTimeRange.to(instant))
        ).toDouble()
        history.valueAt(instant) shouldBe (expected plusOrMinus 1e-6)
    }

    @Test
    fun `nothing before the first transaction`() = runTest {
        // When
        val history = useCase.load("TWD")

        // Then
        history.firstTransactionTime shouldBe day(1)
        history.valueAt(day(1).minusSeconds(1)) shouldBe 0.0
        history.hasForeignCurrency shouldBe true
    }

    private fun givenTransactions(vararg trns: Transaction) {
        val all = trns.toList()
        coEvery { transactionRepository.findAll() } returns all
        coEvery { transactionRepository.findAllByAccountAndBetween(any(), any(), any()) } answers {
            val id = firstArg<UUID>() // value class arrives unboxed
            all.filter { it.settled && it.getAccountId() == id && it.time in secondArg<Instant>()..thirdArg<Instant>() }
        }
        coEvery { transactionRepository.findAllToAccountAndBetween(any(), any(), any()) } answers {
            val id = AccountId(firstArg<UUID>())
            all.filter {
                it is Transfer && it.settled && it.toAccount == id &&
                    it.time in secondArg<Instant>()..thirdArg<Instant>()
            }
        }
    }

    private fun account(id: UUID, currency: String?, includeInBalance: Boolean = true) = AccountEntity(
        name = "Account",
        currency = currency,
        color = 0,
        includeInBalance = includeInBalance,
        id = id,
    )

    private fun value(amount: Double, asset: String) =
        PositiveValue(PositiveDouble.unsafe(amount), AssetCode.unsafe(asset))

    private fun income(account: UUID, amount: Double, asset: String, time: Instant, settled: Boolean = true) =
        Income(
            id = TransactionId(UUID.randomUUID()), title = null, description = null, category = null,
            time = time, settled = settled, metadata = METADATA, tags = emptyList(),
            value = value(amount, asset), account = AccountId(account),
        )

    private fun expense(account: UUID, amount: Double, asset: String, time: Instant) = Expense(
        id = TransactionId(UUID.randomUUID()), title = null, description = null, category = null,
        time = time, settled = true, metadata = METADATA, tags = emptyList(),
        value = value(amount, asset), account = AccountId(account),
    )

    @Suppress("LongParameterList")
    private fun transfer(
        from: UUID,
        fromAmount: Double,
        fromAsset: String,
        to: UUID,
        toAmount: Double,
        toAsset: String,
        time: Instant,
    ) = Transfer(
        id = TransactionId(UUID.randomUUID()), title = null, description = null, category = null,
        time = time, settled = true, metadata = METADATA, tags = emptyList(),
        fromAccount = AccountId(from), fromValue = value(fromAmount, fromAsset),
        toAccount = AccountId(to), toValue = value(toAmount, toAsset),
    )

    private fun day(n: Long): Instant = START.plusSeconds(n * 86_400)

    companion object {
        private val START = Instant.parse("2026-01-01T00:00:00Z")
        private val NOW = Instant.parse("2026-02-01T00:00:00Z")
        private val METADATA = TransactionMetadata(recurringRuleId = null, paidForDateTime = null, loanRecordId = null)
        private val TWD_ACC = UUID.randomUUID()
        private val USD_ACC = UUID.randomUUID()
        private val NO_CURRENCY_ACC = UUID.randomUUID()
        private val EXCLUDED_ACC = UUID.randomUUID()
    }
}
