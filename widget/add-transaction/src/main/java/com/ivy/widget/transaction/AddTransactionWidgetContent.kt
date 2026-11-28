package com.ivy.widget.transaction

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.RowScope
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.ivy.base.model.TransactionType
import com.ivy.ui.R

private val buttons = listOf(
    Triple(TransactionType.INCOME, R.drawable.ic_widget_income, R.string.income),
    Triple(TransactionType.EXPENSE, R.drawable.ic_widget_expense, R.string.expense),
    Triple(TransactionType.TRANSFER, R.drawable.ic_widget_transfer, R.string.transfer),
)

@Composable
fun AddTransactionWidgetContent(
    showLabels: Boolean,
    onClick: (TransactionType) -> Action,
    modifier: GlanceModifier = GlanceModifier,
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Row(
            GlanceModifier
                .fillMaxWidth()
                .background(ImageProvider(R.drawable.shape_widget_background))
                .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            buttons.forEachIndexed { index, (type, icon, label) ->
                if (index > 0) {
                    Spacer(GlanceModifier.width(if (showLabels) 16.dp else 8.dp))
                }
                AddTransactionButton(
                    icon = icon,
                    label = label,
                    showLabel = showLabels,
                    onClick = onClick(type),
                )
            }
        }
    }
}

@Composable
private fun RowScope.AddTransactionButton(
    @DrawableRes icon: Int,
    @StringRes label: Int,
    showLabel: Boolean,
    onClick: Action,
) {
    val text = LocalContext.current.getString(label)
    Column(
        GlanceModifier
            .defaultWeight()
            .clickable(onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Scales down when the widget is too narrow for 48dp, like the old fitCenter ImageView.
        Image(
            modifier = GlanceModifier.fillMaxWidth().height(48.dp),
            provider = ImageProvider(icon),
            contentDescription = text,
            contentScale = ContentScale.Fit,
        )
        if (showLabel) {
            Spacer(GlanceModifier.height(10.dp))
            Text(
                text = text,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorProvider(Color.White),
                    textAlign = TextAlign.Center,
                ),
            )
        }
    }
}
