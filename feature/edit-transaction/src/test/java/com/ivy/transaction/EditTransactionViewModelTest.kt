package com.ivy.transaction

import app.cash.turbine.test
import com.ivy.base.legacy.Theme
import com.ivy.base.legacy.Transaction
import com.ivy.base.legacy.refreshWidget
import com.ivy.base.model.TransactionType
import com.ivy.data.db.dao.read.SettingsDao
import com.ivy.data.db.entity.SettingsEntity
import com.ivy.data.model.primitive.AssociationId
import com.ivy.data.repository.CategoryRepository
import com.ivy.data.repository.TagRepository
import com.ivy.legacy.datamodel.Account
import com.ivy.legacy.datamodel.temp.toDomain
import com.ivy.navigation.EditTransactionScreen
import com.ivy.wallet.domain.action.account.AccountByIdAct
import com.ivy.wallet.domain.action.account.AccountsAct
import com.ivy.wallet.domain.action.transaction.TrnByIdAct
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.runs
import io.mockk.unmockkAll
import io.mockk.verify
import java.math.BigDecimal
import java.util.UUID
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EditTransactionViewModelTest {

    private val settingsDao = mockk<SettingsDao>()
    private val accountsAct = mockk<AccountsAct>()
    private val accountByIdAct = mockk<AccountByIdAct>()
    private val trnByIdAct = mockk<TrnByIdAct>()
    private val categoryRepository = mockk<CategoryRepository>()
    private val tagRepository = mockk<TagRepository>()

    private lateinit var viewModel: EditTransactionViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        mockkStatic("com.ivy.base.legacy.GlobalUtilsKt", "com.ivy.legacy.datamodel.temp.TransactionExtKt")
        every { refreshWidget(any()) } just runs
        coEvery { any<Transaction>().toDomain(any()) } returns null

        coEvery { settingsDao.findFirst() } returns SettingsEntity(
            theme = Theme.AUTO,
            currency = "USD",
            bufferAmount = 0.0,
            name = "Test",
        )
        coEvery { accountsAct(Unit) } returns persistentListOf(Cash)
        coEvery { accountByIdAct(Cash.id) } returns Cash
        coEvery { categoryRepository.findAll() } returns emptyList()
        coEvery { categoryRepository.findById(any()) } returns null
        coEvery { tagRepository.findAll() } returns emptyList()
        coEvery { tagRepository.findByAssociatedId(any<AssociationId>()) } returns emptyList()

        viewModel = EditTransactionViewModel(
            context = mockk(relaxed = true),
            toaster = mockk(relaxed = true),
            loanDao = mockk(relaxed = true),
            settingsDao = settingsDao,
            nav = mockk(relaxed = true),
            sharedPrefs = mockk(relaxed = true),
            exchangeRatesLogic = mockk(relaxed = true),
            categoryCreator = mockk(relaxed = true),
            accountCreator = mockk(relaxed = true),
            plannedPaymentsLogic = mockk(relaxed = true),
            smartTitleSuggestionsLogic = mockk(relaxed = true),
            loanTransactionsLogic = mockk(relaxed = true),
            accountsAct = accountsAct,
            categoryRepository = categoryRepository,
            trnByIdAct = trnByIdAct,
            accountByIdAct = accountByIdAct,
            transactionRepo = mockk(relaxed = true),
            transactionMapper = mockk(relaxed = true),
            tagRepository = tagRepository,
            tagMapper = mockk(relaxed = true),
            features = mockk(relaxed = true),
            timeConverter = mockk(relaxed = true),
            timeProvider = mockk(relaxed = true),
            dateTimePicker = mockk(relaxed = true),
        )
    }

    @After
    fun tearDown() {
        unmockkAll()
        Dispatchers.resetMain()
    }

    @Test
    fun `user save with zero amount is rejected`() = runTest {
        viewModel.effects.test {
            // when
            viewModel.onEvent(EditTransactionViewEvent.Save(closeScreen = true))

            // then
            awaitItem() shouldBe EditTransactionEffect.SaveRejected
        }
    }

    @Test
    fun `user save of a transfer without destination account is rejected`() = runTest {
        // given
        startEditing(transaction(type = TransactionType.TRANSFER))

        viewModel.effects.test {
            // when
            viewModel.onEvent(EditTransactionViewEvent.Save(closeScreen = true))

            // then
            awaitItem() shouldBe EditTransactionEffect.SaveRejected
        }
    }

    @Test
    fun `user save of a valid transaction succeeds`() = runTest {
        // given
        startEditing(transaction(type = TransactionType.EXPENSE))

        viewModel.effects.test {
            // when
            viewModel.onEvent(EditTransactionViewEvent.Save(closeScreen = true))

            // then
            awaitItem() shouldBe EditTransactionEffect.SaveSucceeded
        }
    }

    @Test
    fun `auto-save gives no feedback`() = runTest {
        // given
        startEditing(transaction(type = TransactionType.EXPENSE))

        viewModel.effects.test {
            // when: editing a field auto-saves in edit mode
            viewModel.onEvent(EditTransactionViewEvent.OnTitleChanged("Coffee"))
            verify(timeout = TimeoutMs) { refreshWidget(any()) }
            viewModel.onEvent(EditTransactionViewEvent.Save(closeScreen = true))

            // then: the first effect is the user's save, not the auto-save
            awaitItem() shouldBe EditTransactionEffect.SaveSucceeded
            expectNoEvents()
        }
    }

    private fun startEditing(trn: Transaction) {
        coEvery { trnByIdAct(trn.id) } returns trn
        viewModel.start(EditTransactionScreen(initialTransactionId = trn.id, type = trn.type))
        // display() resolves the category right after it has set the account, the last thing a save needs
        coVerify(timeout = TimeoutMs) { categoryRepository.findById(any()) }
    }

    private fun transaction(type: TransactionType) = Transaction(
        accountId = Cash.id,
        type = type,
        amount = BigDecimal.TEN,
        categoryId = UUID.randomUUID(),
        id = UUID.randomUUID(),
    )

    companion object {
        private const val TimeoutMs = 5_000L
        private val Cash = Account(name = "Cash", color = 0, currency = "USD")
    }
}
