package com.ivy.balance

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ivy.base.legacy.Theme
import com.ivy.legacy.ui.WalletPreview
import com.ivy.legacy.ui.component.amountLabel
import com.ivy.legacy.utils.format
import com.ivy.navigation.BalanceScreen
import com.ivy.navigation.Navigation
import com.ivy.navigation.NavigationRoot
import com.ivy.navigation.navigation
import com.ivy.ui.R
import com.ivy.ui.component.BackButton
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sin

private const val Percent = 100

@Composable
fun BalanceScreen(screen: BalanceScreen) {
    val viewModel: BalanceViewModel = viewModel()
    val uiState = viewModel.uiState()

    UI(
        state = uiState,
        onEvent = viewModel::onEvent
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun UI(
    state: BalanceState,
    modifier: Modifier = Modifier,
    onEvent: (BalanceEvent) -> Unit = {}
) {
    val nav = navigation()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.net_worth_title)) },
                navigationIcon = { BackButton(onClick = { nav.back() }) },
            )
        }
    ) { innerPadding ->
        when (state) {
            BalanceState.Loading -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                ContainedLoadingIndicator()
            }

            BalanceState.Empty -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.net_worth_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            is BalanceState.Content -> Content(
                state = state,
                onEvent = onEvent,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

@Composable
private fun Content(
    state: BalanceState.Content,
    onEvent: (BalanceEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var scrubIndex by remember(state.points) { mutableStateOf<Int?>(null) }
    // Keyed on the configuration so a locale change rebuilds the formatters.
    val configuration = LocalConfiguration.current
    val formats = remember(configuration) { DateFormats(Locale.getDefault()) }

    LazyColumn(modifier = modifier.fillMaxSize()) {
        item(key = "chart") {
            ChartSection(
                state = state,
                formats = formats,
                scrubIndex = scrubIndex,
                onScrub = { scrubIndex = it },
                onEvent = onEvent,
            )
        }
        item(key = "monthsHeader") { MonthListHeader() }
        itemsIndexed(state.months, key = { _, month -> month.month.toString() }) { index, month ->
            MonthRow(
                month = month,
                currency = state.currency,
                label = formats.monthYear.format(month.month),
                shape = segmentedShape(index, state.months.size),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 2.dp),
            )
        }
        item(key = "bottom") { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun ChartSection(
    state: BalanceState.Content,
    formats: DateFormats,
    scrubIndex: Int?,
    onScrub: (Int?) -> Unit,
    onEvent: (BalanceEvent) -> Unit,
) {
    val values = remember(state.points) { state.points.map { it.value }.toImmutableList() }
    val first = state.points.first()
    val last = state.points.last()
    val active = state.points[scrubIndex ?: state.points.lastIndex]
    val axisFormat = if (state.range == NetWorthRange.All) formats.month else formats.day
    val rangeLabel = stringResource(state.range.pastLabel())

    Column {
        Hero(
            label = if (scrubIndex != null) {
                formats.full.format(active.date)
            } else {
                stringResource(R.string.net_worth_current)
            },
            amount = active.value,
            change = active.value - first.value,
            base = first.value,
            suffix = if (scrubIndex != null) {
                stringResource(R.string.net_worth_since, axisFormat.format(first.date))
            } else {
                rangeLabel
            },
            currency = state.currency,
        )
        NetWorthChart(
            values = values,
            scrubIndex = scrubIndex,
            onScrub = onScrub,
            contentDescription = stringResource(
                R.string.net_worth_chart_description,
                rangeLabel,
                amountLabel(first.value, state.currency),
                amountLabel(last.value, state.currency),
            ),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(220.dp),
        )
        AxisLabels(
            labels = listOf(first, state.points[state.points.lastIndex / 2], last).map {
                axisFormat.format(it.date)
            }.toImmutableList(),
        )
        if (state.showExchangeNote) {
            ExchangeNote()
        }
        RangeButtons(
            selected = state.range,
            onSelect = { onEvent(BalanceEvent.OnRangeSelected(it)) },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Hero(
    label: String,
    amount: Double,
    change: Double,
    base: Double,
    suffix: String,
    currency: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(verticalAlignment = Alignment.Bottom) {
            val style = MaterialTheme.typography.displayMediumEmphasized
            Text(
                text = amount.format(currency),
                style = style,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 20.sp, maxFontSize = style.fontSize),
                modifier = Modifier.weight(1f, fill = false).alignByBaseline(),
            )
            Spacer(Modifier.size(8.dp))
            Text(
                text = currency,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.alignByBaseline(),
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ChangeChip(change = change, base = base, currency = currency)
            Text(
                text = suffix,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ChangeChip(
    change: Double,
    base: Double,
    currency: String,
    modifier: Modifier = Modifier,
) {
    val up = change >= 0
    val (container, content) = MaterialTheme.colorScheme.changeColors(up)
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(container)
            .padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = if (up) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = amountLabel(change, currency, showPlusSign = true) + percentSuffix(change, base),
            style = MaterialTheme.typography.labelLarge,
            color = content,
        )
    }
}

/** " · 3.2%", formatted like [amountLabel] with the default locale; empty when [base] is zero. */
private fun percentSuffix(change: Double, base: Double): String = if (base != 0.0) {
    " · " + String.format(Locale.getDefault(), "%.1f%%", abs(change / base) * Percent)
} else {
    ""
}

private fun ColorScheme.changeColors(up: Boolean): Pair<Color, Color> =
    if (up) primaryContainer to onPrimaryContainer else errorContainer to onErrorContainer

@Composable
private fun AxisLabels(labels: ImmutableList<String>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        labels.forEach {
            Text(
                text = it,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ExchangeNote(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = stringResource(R.string.net_worth_exchange_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RangeButtons(
    selected: NetWorthRange,
    onSelect: (NetWorthRange) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ranges = NetWorthRange.entries
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        ranges.forEachIndexed { index, range ->
            ToggleButton(
                checked = range == selected,
                onCheckedChange = {
                    if (range != selected) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onSelect(range)
                },
                modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
                shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    ranges.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                contentPadding = PaddingValues(horizontal = 4.dp),
            ) {
                Text(text = stringResource(range.shortLabel()), maxLines = 1)
            }
        }
    }
}

@Composable
private fun MonthListHeader(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.net_worth_monthly_change),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(start = 24.dp, top = 8.dp, bottom = 8.dp),
    )
}

@Composable
private fun MonthRow(
    month: MonthChange,
    currency: String,
    label: String,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    val (container, content) = MaterialTheme.colorScheme.changeColors(month.change >= 0)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = amountLabel(month.value, currency),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = amountLabel(month.change, currency, showPlusSign = true),
            style = MaterialTheme.typography.labelLarge,
            color = content,
            modifier = Modifier
                .clip(CircleShape)
                .background(container)
                .padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

private fun segmentedShape(index: Int, count: Int): Shape {
    val outer = 20.dp
    val inner = 4.dp
    return RoundedCornerShape(
        topStart = if (index == 0) outer else inner,
        topEnd = if (index == 0) outer else inner,
        bottomStart = if (index == count - 1) outer else inner,
        bottomEnd = if (index == count - 1) outer else inner,
    )
}

private fun NetWorthRange.shortLabel(): Int = when (this) {
    NetWorthRange.Month1 -> R.string.net_worth_range_1m
    NetWorthRange.Month3 -> R.string.net_worth_range_3m
    NetWorthRange.Month6 -> R.string.net_worth_range_6m
    NetWorthRange.Year1 -> R.string.net_worth_range_1y
    NetWorthRange.All -> R.string.net_worth_range_all
}

private fun NetWorthRange.pastLabel(): Int = when (this) {
    NetWorthRange.Month1 -> R.string.net_worth_past_1m
    NetWorthRange.Month3 -> R.string.net_worth_past_3m
    NetWorthRange.Month6 -> R.string.net_worth_past_6m
    NetWorthRange.Year1 -> R.string.net_worth_past_1y
    NetWorthRange.All -> R.string.net_worth_all_time
}

@Immutable
private class DateFormats(locale: Locale) {
    private fun pattern(skeleton: String, locale: Locale): DateTimeFormatter =
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale)

    val day: DateTimeFormatter = pattern("MMMd", locale)
    val month: DateTimeFormatter = pattern("yMMM", locale)
    val full: DateTimeFormatter = pattern("yMMMd", locale)
    val monthYear: DateTimeFormatter = pattern("yMMMM", locale)
}

@Suppress("MagicNumber")
private fun previewState(huge: Boolean): BalanceState.Content {
    val scale = if (huge) 100_000.0 else 1.0
    val today = LocalDate.of(2026, 11, 30)
    val points = (52 downTo 0).mapIndexed { i, weeksAgo ->
        NetWorthPoint(
            date = today.minusWeeks(weeksAgo.toLong()),
            value = (1_150_000.0 + i * 2_400 + sin(i / 3.0) * 18_000) * scale,
        )
    }
    val months = (0 until 6).map { k ->
        MonthChange(
            month = YearMonth.of(2026, 11).minusMonths(k.toLong()),
            value = (1_284_500.0 - k * 9_000) * scale,
            change = (if (k == 2) -4_100.0 else 12_300.0 - k * 800) * scale,
        )
    }
    return BalanceState.Content(
        currency = "BGN",
        range = NetWorthRange.Year1,
        points = points.toImmutableList(),
        months = months.toImmutableList(),
        showExchangeNote = true,
    )
}

@Preview
@Composable
private fun Preview(theme: Theme = Theme.LIGHT, huge: Boolean = false) {
    WalletPreview(theme) {
        NavigationRoot(navigation = Navigation()) {
            UI(state = previewState(huge))
        }
    }
}

/** For screenshot testing */
@Composable
fun BalanceScreenUiTest(isDark: Boolean) {
    Preview(if (isDark) Theme.DARK else Theme.LIGHT)
}

/** For screenshot testing */
@Composable
fun BalanceHugeAmountUiTest(isDark: Boolean) {
    Preview(if (isDark) Theme.DARK else Theme.LIGHT, huge = true)
}
