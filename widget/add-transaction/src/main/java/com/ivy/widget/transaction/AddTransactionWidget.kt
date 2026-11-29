package com.ivy.widget.transaction

import android.content.Context
import androidx.annotation.Keep
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import com.ivy.domain.AppStarter
import com.ivy.widgets.WidgetBase
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

class AddTransactionWidget(
    private val showLabels: Boolean,
    private val getAppStarter: () -> AppStarter,
) : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appStarter = getAppStarter()
        provideContent {
            GlanceTheme {
                AddTransactionWidgetContent(
                    showLabels = showLabels,
                    // Start the activity directly instead of from a callback, which
                    // Android 15+ may block as a background activity launch.
                    onClick = { type -> actionStartActivity(appStarter.addTransactionStartIntent(type)) },
                )
            }
        }
    }
}

@Keep
@AndroidEntryPoint
class AddTransactionWidgetReceiver : GlanceAppWidgetReceiver() {
    companion object {
        fun updateBroadcast(context: Context) {
            WidgetBase.updateBroadcast(context, AddTransactionWidgetReceiver::class.java)
        }
    }

    @Inject
    lateinit var appStarter: AppStarter

    override val glanceAppWidget: GlanceAppWidget =
        AddTransactionWidget(showLabels = true, getAppStarter = { appStarter })
}

@Keep
@AndroidEntryPoint
class AddTransactionCompactWidgetReceiver : GlanceAppWidgetReceiver() {
    companion object {
        fun updateBroadcast(context: Context) {
            WidgetBase.updateBroadcast(context, AddTransactionCompactWidgetReceiver::class.java)
        }
    }

    @Inject
    lateinit var appStarter: AppStarter

    override val glanceAppWidget: GlanceAppWidget =
        AddTransactionWidget(showLabels = false, getAppStarter = { appStarter })
}
