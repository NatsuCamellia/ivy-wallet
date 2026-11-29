package com.ivy.widget

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.ivy.base.model.TransactionType
import com.ivy.ui.R

val AddTransactionTypes = listOf(TransactionType.INCOME, TransactionType.EXPENSE, TransactionType.TRANSFER)

@DrawableRes
fun TransactionType.widgetIcon(): Int = when (this) {
    TransactionType.INCOME -> R.drawable.ic_income
    TransactionType.EXPENSE -> R.drawable.ic_expense
    TransactionType.TRANSFER -> R.drawable.ic_transfer
}

@StringRes
fun TransactionType.widgetLabel(): Int = when (this) {
    TransactionType.INCOME -> R.string.income
    TransactionType.EXPENSE -> R.string.expense
    TransactionType.TRANSFER -> R.string.transfer
}

@Composable
private fun TransactionType.containerColor(): ColorProvider = when (this) {
    TransactionType.INCOME -> GlanceTheme.colors.tertiaryContainer
    TransactionType.EXPENSE -> GlanceTheme.colors.secondaryContainer
    TransactionType.TRANSFER -> GlanceTheme.colors.surfaceVariant
}

@Composable
private fun TransactionType.contentColor(): ColorProvider = when (this) {
    TransactionType.INCOME -> GlanceTheme.colors.onTertiaryContainer
    TransactionType.EXPENSE -> GlanceTheme.colors.onSecondaryContainer
    TransactionType.TRANSFER -> GlanceTheme.colors.onSurfaceVariant
}

/**
 * A tonal add-transaction button. The [label] is drawn next to the icon when given;
 * otherwise the label is only the content description.
 */
@Composable
fun AddTransactionButton(
    type: TransactionType,
    onClick: Action,
    height: Dp,
    modifier: GlanceModifier = GlanceModifier,
    label: Boolean = false,
    labelSize: TextUnit = TextUnit.Unspecified,
) {
    val text = LocalContext.current.getString(type.widgetLabel())
    Row(
        modifier = modifier
            .height(height)
            .cornerRadius(minOf(20.dp, height / 2))
            .background(type.containerColor())
            .clickable(onClick)
            .padding(horizontal = if (label) 8.dp else 0.dp)
            .semantics { contentDescription = text },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            provider = ImageProvider(type.widgetIcon()),
            contentDescription = null,
            // The icons keep about half of their canvas as padding.
            modifier = GlanceModifier.size(if (label) 32.dp else minOf(40.dp, height)),
            colorFilter = ColorFilter.tint(type.contentColor()),
        )
        if (label) {
            Spacer(GlanceModifier.width(6.dp))
            Text(
                text = text,
                maxLines = 1,
                style = TextStyle(
                    color = type.contentColor(),
                    fontSize = labelSize,
                    fontWeight = FontWeight.Medium,
                ),
            )
        }
    }
}
