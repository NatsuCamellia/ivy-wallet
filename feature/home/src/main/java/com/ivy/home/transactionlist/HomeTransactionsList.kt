package com.ivy.home.transactionlist

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.ivy.base.legacy.Transaction
import com.ivy.legacy.data.AppBaseData
import com.ivy.legacy.ui.component.transaction.EmptyState
import com.ivy.legacy.ui.component.transaction.TransactionItemRow
import com.ivy.legacy.ui.component.transaction.rememberTransactionItemMapper
import com.ivy.ui.R
import com.ivy.ui.component.StickyListHeader
import com.ivy.ui.component.TypeFilterChips
import com.ivy.ui.component.TypeFilterOption
import com.ivy.ui.component.screenMargin
import com.ivy.ui.time.LocalTimeFormatter
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun rememberHomeTransactionMapper(baseData: AppBaseData): HomeTransactionMapper {
    val items = rememberTransactionItemMapper(baseData)
    val timeFormatter = LocalTimeFormatter.current
    return remember(items, baseData, timeFormatter) {
        HomeTransactionMapper(
            items = items,
            baseCurrency = baseData.baseCurrency,
            timeFormatter = timeFormatter,
        )
    }
}

@Suppress("LongParameterList", "LongMethod")
fun LazyListScope.homeTransactionsList(
    historyItems: ImmutableList<HomeTrnListItem>,
    historyEmpty: Boolean,
    typeFilter: HomeTypeFilter,
    onTypeFilterChange: (HomeTypeFilter) -> Unit,
    due: HomeDue,
    dueRows: ImmutableList<HomeTrnListItem.Trn>,
    dueExpanded: Boolean,
    emptyStateTitle: String,
    emptyStateText: String,
    onTransactionClick: (Transaction) -> Unit,
    onPayOrGet: (Transaction) -> Unit,
    onSkipTransaction: (Transaction) -> Unit,
    onSkipAllTransactions: () -> Unit,
    setDueExpanded: (Boolean) -> Unit,
) {
    if (due.count > 0) {
        item(key = "due_header", contentType = "due_header") {
            DueHeader(
                due = due,
                expanded = dueExpanded,
                onExpandedChange = setDueExpanded,
                onSkipAll = onSkipAllTransactions,
            )
        }
        // Prefixed so a row never shares its key with the same transaction in the history below: HomeViewModel
        // publishes the reloaded history before the reloaded Due rows, so a paid or skipped one is in both for a frame.
        items(items = dueRows, key = { "due_${it.item.ui.id}" }, contentType = { "due_trn" }) { row ->
            TransactionItemRow(
                item = row.item,
                onClick = { onTransactionClick(row.item.trn) },
                onSkip = { onSkipTransaction(row.item.trn) },
                onPayOrGet = { onPayOrGet(row.item.trn) },
            )
        }
    }

    if (!historyEmpty || typeFilter != HomeTypeFilter.All) {
        item(key = "type_filter", contentType = "type_filter") {
            TypeFilterChips(
                options = persistentListOf(
                    TypeFilterOption(HomeTypeFilter.All, stringResource(R.string.type_filter_all), null),
                    TypeFilterOption(HomeTypeFilter.Expense, stringResource(R.string.expense), null),
                    TypeFilterOption(HomeTypeFilter.Income, stringResource(R.string.income), null),
                ),
                selected = typeFilter,
                onSelect = onTypeFilterChange,
            )
        }
    }

    historyItems.forEach { item ->
        when (item) {
            is HomeTrnListItem.DayHeader -> stickyHeader(key = item.key, contentType = "day_header") {
                StickyListHeader(title = item.title, subtotal = item.netText)
            }

            is HomeTrnListItem.Trn -> item(key = item.item.ui.id, contentType = "history_trn") {
                TransactionItemRow(item = item.item, onClick = { onTransactionClick(item.item.trn) })
            }
        }
    }

    if (historyEmpty && typeFilter != HomeTypeFilter.All) {
        item(key = "type_filter_empty") {
            Text(
                text = stringResource(R.string.no_transactions_for_your_filter),
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    } else if (historyItems.isEmpty() && due.count == 0) {
        item {
            EmptyState(
                emptyStateTitle = emptyStateTitle,
                emptyStateText = emptyStateText,
                modifier = Modifier.screenMargin(),
            )
        }
    }
}

private const val ExpandedArrowRotation = 180f

/** The Due title with its item and Overdue counts; tapping it collapses or expands the section. */
@Composable
private fun DueHeader(
    due: HomeDue,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSkipAll: () -> Unit,
) {
    val arrowRotation by animateFloatAsState(if (expanded) ExpandedArrowRotation else 0f, label = "due_arrow")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = stringResource(if (expanded) R.string.due_collapse else R.string.due_expand),
                onClick = { onExpandedChange(!expanded) },
            )
            .testTag("home_due_header")
            .screenMargin()
            .heightIn(min = 48.dp)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.due_title),
                style = MaterialTheme.typography.titleMedium,
            )
            DueSummary(due)
        }
        if (due.showSkipAll) {
            TextButton(onClick = onSkipAll) {
                Text(text = stringResource(R.string.skip_all))
            }
        }
        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            modifier = Modifier.rotate(arrowRotation),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** "5 items · 2 overdue", the Overdue part in the error color. */
@Composable
private fun DueSummary(due: HomeDue) {
    val count = pluralStringResource(R.plurals.due_count, due.count, due.count)
    val overdue = stringResource(R.string.due_overdue_count, due.overdueCount)
    val errorColor = MaterialTheme.colorScheme.error
    val text = remember(count, overdue, due.overdueCount, errorColor) {
        buildAnnotatedString {
            append(count)
            if (due.overdueCount > 0) {
                append(" · ")
                withStyle(SpanStyle(color = errorColor)) { append(overdue) }
            }
        }
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
