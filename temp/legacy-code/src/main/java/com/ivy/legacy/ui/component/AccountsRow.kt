package com.ivy.legacy.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ivy.legacy.datamodel.Account
import com.ivy.ui.R
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun AccountsRow(
    accounts: ImmutableList<Account>,
    selectedAccount: Account?,
    onSelectedAccountChange: (Account) -> Unit,
    onAddNewAccount: () -> Unit,
    modifier: Modifier = Modifier,
    childrenTestTag: String = "account",
) {
    LazyRow(
        modifier = modifier,
        state = rememberLazyListState(
            initialFirstVisibleItemIndex = accounts.indexOf(selectedAccount).coerceAtLeast(0)
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(accounts, key = { it.id }) { account ->
            val haptics = LocalHapticFeedback.current
            FilterChip(
                selected = account == selectedAccount,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onSelectedAccountChange(account)
                },
                label = { Text(account.name) },
                modifier = Modifier.testTag(childrenTestTag),
                leadingIcon = {
                    IconBadge(
                        color = Color(account.color),
                        iconName = account.icon,
                        defaultIcon = R.drawable.ic_custom_account_m,
                        size = FilterChipDefaults.IconSize,
                    )
                },
            )
        }

        item(key = "add_account") {
            val haptics = LocalHapticFeedback.current
            AssistChip(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                    onAddNewAccount()
                },
                label = { Text(stringResource(R.string.add_account)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(FilterChipDefaults.IconSize),
                    )
                },
            )
        }
    }
}
