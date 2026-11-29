package com.ivy.widget.transaction

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.ivy.base.model.TransactionType
import com.ivy.widget.AddTransactionButton
import com.ivy.widget.AddTransactionTypes
import com.ivy.widget.effectiveSize
import com.ivy.widget.widgetLabel

// Effective size (size ÷ font scale) from which the full widget shows labels.
private const val LabelsMinWidth = 240f
private const val LabelsMinHeight = 96f
private const val NarrowWidth = 180f

@Composable
fun AddTransactionWidgetContent(
    showLabels: Boolean,
    onClick: (TransactionType) -> Action,
    modifier: GlanceModifier = GlanceModifier,
) {
    val size = LocalSize.current
    val effective = effectiveSize()
    val labels = showLabels &&
        effective.width.value >= LabelsMinWidth &&
        effective.height.value >= LabelsMinHeight
    val narrow = size.width.value < NarrowWidth
    val padding = if (narrow) 8.dp else 12.dp
    // The icon would be clipped in buttons shorter than it, such as in a one-row widget.
    val iconSize = minOf(40.dp, size.height - padding * 2)

    Row(
        modifier = modifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(android.R.dimen.system_app_widget_background_radius)
            .background(GlanceTheme.colors.widgetBackground)
            .padding(padding),
    ) {
        AddTransactionTypes.forEachIndexed { index, type ->
            if (index > 0) {
                Spacer(GlanceModifier.width(if (narrow) 6.dp else 8.dp))
            }
            Column(
                modifier = GlanceModifier.defaultWeight().fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AddTransactionButton(
                    type = type,
                    onClick = onClick(type),
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                    iconSize = iconSize,
                )
                if (labels) {
                    Spacer(GlanceModifier.height(4.dp))
                    Text(
                        text = LocalContext.current.getString(type.widgetLabel()),
                        maxLines = 1,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                        ),
                    )
                }
            }
        }
    }
}
