package com.ivy.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.glance.LocalContext
import androidx.glance.LocalSize

/**
 * The widget size divided by the font scale, so layouts that fit at the default
 * font fall back to a smaller variant when text grows.
 */
@Composable
fun effectiveSize(): DpSize {
    val fontScale = LocalContext.current.resources.configuration.fontScale
    return LocalSize.current / fontScale
}
