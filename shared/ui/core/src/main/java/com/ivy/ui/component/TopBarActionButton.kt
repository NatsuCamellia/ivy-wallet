package com.ivy.ui.component

import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/** An icon button for a top app bar's `actions` slot. Gives a [HapticFeedbackType.VirtualKey] tick on click. */
@Composable
fun TopBarActionButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  content: @Composable () -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  IconButton(
    onClick = {
      haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
      onClick()
    },
    modifier = modifier,
    enabled = enabled,
    content = content,
  )
}
