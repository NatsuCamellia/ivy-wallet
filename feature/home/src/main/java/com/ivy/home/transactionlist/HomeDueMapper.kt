package com.ivy.home.transactionlist

import androidx.compose.runtime.Immutable
import com.ivy.base.legacy.Transaction

/** A planned [transaction] in the Due section; [overdue] rows show their date in the error color. */
@Immutable
data class HomeDueRow(
    val transaction: Transaction,
    val overdue: Boolean,
)

@Immutable
data class HomeDue(
    val rows: List<HomeDueRow>,
    val count: Int,
    val overdueCount: Int,
    val showSkipAll: Boolean,
)

/**
 * The Due section: [overdue] rows first, then [upcoming]. Its header toggles it; collapsed it shows
 * no rows, only [HomeDue.count] and [HomeDue.overdueCount] in the header.
 * Skip all appears while anything is Overdue and skips just the Overdue ones.
 */
fun mapHomeDue(
    overdue: List<Transaction>,
    upcoming: List<Transaction>,
    expanded: Boolean,
): HomeDue {
    val all = overdue.map { HomeDueRow(it, overdue = true) } + upcoming.map { HomeDueRow(it, overdue = false) }
    return HomeDue(
        rows = if (expanded) all else emptyList(),
        count = all.size,
        overdueCount = overdue.size,
        showSkipAll = overdue.isNotEmpty(),
    )
}
