package com.ivy.disclaimer.composables

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.ivy.ui.R

@Composable
fun AcceptTermsText(
    modifier: Modifier = Modifier
) {
    Text(
        modifier = modifier,
        text = stringResource(R.string.disclaimer_intro),
        style = MaterialTheme.typography.bodyLargeEmphasized,
    )
}