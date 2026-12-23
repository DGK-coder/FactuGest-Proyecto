package com.example.factugest.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.example.factugest.R

@Composable
fun ErrorScreen(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null
) {
    StateContent(
        icon = painterResource(R.drawable.ic_error),
        iconTint = MaterialTheme.colorScheme.error,
        title = title,
        description = message,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        buttonText = stringResource(R.string.retry),
        onClick = onRetry
    )
}
