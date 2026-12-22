package com.ivy.home.transactionlist

import com.ivy.base.legacy.Transaction
import com.ivy.base.model.TransactionType
import io.kotest.matchers.shouldBe
import java.math.BigDecimal
import org.junit.Test

class HomeDueMapperTest {

    @Test
    fun `expanded shows Overdue rows before Upcoming rows and keeps their order`() {
        val result = mapHomeDue(
            overdue = trns("o1", "o2"),
            upcoming = trns("u1"),
            expanded = true,
        )

        result.rows.map { it.transaction.title } shouldBe listOf("o1", "o2", "u1")
        result.rows.map { it.overdue } shouldBe listOf(true, true, false)
    }

    @Test
    fun `collapsed shows no rows but still counts them`() {
        val result = mapHomeDue(overdue = trns("o1", "o2"), upcoming = trns("u1", "u2", "u3"), expanded = false)

        result.rows shouldBe emptyList()
        result.count shouldBe 5
        result.overdueCount shouldBe 2
    }

    @Test
    fun `Upcoming without Overdue has no Skip all`() {
        val result = mapHomeDue(overdue = emptyList(), upcoming = trns("u1", "u2"), expanded = true)

        result.overdueCount shouldBe 0
        result.showSkipAll shouldBe false
    }

    @Test
    fun `Skip all shows whenever something is Overdue, even when collapsed`() {
        val result = mapHomeDue(overdue = trns("o1"), upcoming = trns("u1"), expanded = false)

        result.showSkipAll shouldBe true
    }

    @Test
    fun `nothing due yields nothing to show`() {
        val result = mapHomeDue(overdue = emptyList(), upcoming = emptyList(), expanded = true)

        result shouldBe HomeDue(rows = emptyList(), count = 0, overdueCount = 0, showSkipAll = false)
    }

    private fun trns(vararg titles: String) = titles.map {
        Transaction(
            accountId = java.util.UUID.randomUUID(),
            type = TransactionType.EXPENSE,
            amount = BigDecimal("10.0"),
            title = it,
        )
    }
}
