package com.ivy.attributions

import androidx.annotation.StringRes

sealed interface AttributionItem {
    data class Attribution(val name: String, val link: String) : AttributionItem
    data class Divider(@StringRes val sectionName: Int) : AttributionItem
}
