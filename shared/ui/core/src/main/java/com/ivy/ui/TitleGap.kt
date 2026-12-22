package com.ivy.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Extra space under the expanded title of a LargeFlexibleTopAppBar. Its title bottom padding is fixed,
 * so the gap goes on top of the content instead and scrolls away as the bar collapses.
 */
val TitleGap = 16.dp

/** These insets with [gap] added to the top. */
@Composable
fun PaddingValues.withTitleGap(gap: Dp = TitleGap): PaddingValues {
    val layoutDirection = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(layoutDirection),
        top = calculateTopPadding() + gap,
        end = calculateEndPadding(layoutDirection),
        bottom = calculateBottomPadding(),
    )
}
