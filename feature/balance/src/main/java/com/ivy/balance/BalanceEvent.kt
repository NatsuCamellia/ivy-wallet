package com.ivy.balance

sealed interface BalanceEvent {
    data class OnRangeSelected(val range: NetWorthRange) : BalanceEvent
}
