package com.ivy.widget.balance

import androidx.annotation.ColorRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.RowScope
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.ivy.base.model.TransactionType
import com.ivy.ui.R
import com.ivy.widget.AddTransactionButton
import com.ivy.widget.AddTransactionTypes
import com.ivy.widget.effectiveSize
import com.ivy.widget.balance.R as WidgetR

// Effective size (size ÷ font scale) thresholds for the optional parts.
private const val StatsMinHeight = 200f
private const val LabelMinHeight = 150f
private const val LargeBalanceMinWidth = 340f
private const val ButtonLabelsMinWidth = 360f

@Composable
fun WalletBalanceWidgetContent(
    appLocked: Boolean,
    balance: String,
    income: String,
    expense: String,
    onAddClick: (TransactionType) -> Action,
    onWidgetClick: Action,
    modifier: GlanceModifier = GlanceModifier,
) {
    val effective = effectiveSize()
    val width = effective.width.value
    val height = effective.height.value
    val roomy = height >= LabelMinHeight

    Column(
        modifier = modifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(android.R.dimen.system_app_widget_background_radius)
            .background(GlanceTheme.colors.widgetBackground)
            .padding(if (roomy) 10.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (appLocked) {
            AppLocked(onWidgetClick)
        } else {
            BalanceBanner(
                balance = balance,
                income = income,
                expense = expense,
                showLabel = roomy,
                showStats = height >= StatsMinHeight,
                largeBalance = width >= LargeBalanceMinWidth,
                onClick = onWidgetClick,
            )
            Spacer(GlanceModifier.height(if (roomy) 8.dp else 6.dp))
            // The buttons take the height the banner leaves, so a taller widget isn't empty.
            Row(GlanceModifier.fillMaxWidth().defaultWeight()) {
                AddTransactionTypes.forEachIndexed { index, type ->
                    if (index > 0) Spacer(GlanceModifier.width(8.dp))
                    AddTransactionButton(
                        type = type,
                        onClick = onAddClick(type),
                        modifier = GlanceModifier.defaultWeight().fillMaxHeight(),
                        label = width >= ButtonLabelsMinWidth,
                        labelSize = 13.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun BalanceBanner(
    balance: String,
    income: String,
    expense: String,
    showLabel: Boolean,
    showStats: Boolean,
    largeBalance: Boolean,
    onClick: Action,
) {
    val context = LocalContext.current
    val content = fixedColor(WidgetR.color.widget_balance_on_banner)
    val contentVariant = fixedColor(WidgetR.color.widget_balance_on_banner_variant)
    Column(
        GlanceModifier
            .fillMaxWidth()
            .cornerRadius(android.R.dimen.system_app_widget_inner_radius)
            .background(fixedColor(WidgetR.color.widget_balance_banner))
            .clickable(onClick)
            .padding(horizontal = 16.dp, vertical = if (showLabel) 12.dp else 10.dp),
    ) {
        if (showLabel) {
            BannerLabel(context.getString(R.string.total_balance), contentVariant)
        }
        Text(
            text = balance,
            maxLines = 1,
            style = TextStyle(
                color = content,
                fontSize = when {
                    largeBalance -> 34.sp
                    showLabel -> 28.sp
                    else -> 26.sp
                },
                fontWeight = FontWeight.Medium,
            ),
        )
        if (showStats) {
            Spacer(GlanceModifier.height(8.dp))
            Row(GlanceModifier.fillMaxWidth()) {
                BannerStat(context.getString(R.string.income), income, content, contentVariant)
                Spacer(GlanceModifier.width(12.dp))
                BannerStat(context.getString(R.string.expense), expense, content, contentVariant)
            }
        }
    }
}

// The banner uses the fixed palette roles, which are the same in light and dark themes,
// so a resolved color is enough (Glance 1.2 restricts resource-backed color providers).
@Composable
private fun fixedColor(@ColorRes id: Int): ColorProvider =
    ColorProvider(Color(LocalContext.current.getColor(id)))

@Composable
private fun RowScope.BannerStat(
    label: String,
    value: String,
    content: ColorProvider,
    contentVariant: ColorProvider,
) {
    Column(GlanceModifier.defaultWeight()) {
        BannerLabel(label, contentVariant)
        Text(
            text = value,
            maxLines = 1,
            style = TextStyle(color = content, fontSize = 14.sp, fontWeight = FontWeight.Medium),
        )
    }
}

@Composable
private fun BannerLabel(text: String, color: ColorProvider) {
    Text(
        text = text,
        maxLines = 1,
        style = TextStyle(color = color, fontSize = 12.sp, fontWeight = FontWeight.Medium),
    )
}

@Composable
private fun AppLocked(onClick: Action) {
    Column(
        modifier = GlanceModifier.fillMaxSize().clickable(onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            provider = ImageProvider(R.drawable.ic_vue_security_lock),
            contentDescription = null,
            modifier = GlanceModifier.size(32.dp),
            colorFilter = ColorFilter.tint(GlanceTheme.colors.onSurfaceVariant),
        )
        Spacer(GlanceModifier.height(8.dp))
        Text(
            text = LocalContext.current.getString(R.string.app_locked),
            maxLines = 1,
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
    }
}
