package com.ivy.settings

import com.ivy.base.legacy.Theme

data class SettingsState(
    val currencyCode: String,
    val name: String,
    val currentTheme: Theme,
    val lockApp: Boolean,
    val showNotifications: Boolean,
    val hideCurrentBalance: Boolean,
    val hideIncome: Boolean,
    val treatTransfersAsIncomeExpense: Boolean,
    val startDateOfMonth: String,
    val progressState: Boolean,
    val languageOptionVisible: Boolean,
    val sortCategoriesAscending: Boolean = false,
    val showTitleSuggestions: Boolean = true,
    val hideAccountsTotal: Boolean = false,
    val standardKeypadLayout: Boolean = false,
)

/** The feature flags shown as switches on the Behavior page. */
enum class BehaviorFeature {
    SortCategoriesAscending,
    ShowTitleSuggestions,
    HideAccountsTotal,
    StandardKeypadLayout,
}
