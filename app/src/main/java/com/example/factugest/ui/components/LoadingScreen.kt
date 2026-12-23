package com.example.factugest.ui.components

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.example.factugest.R

@Composable
fun LoadingScreen(modifier: Modifier = Modifier, message: String? = null) {
    val loading = stringResource(R.string.loading)
    val semantics = Modifier.semantics(mergeDescendants = true) {
        if (message.isNullOrBlank()) contentDescription = loading
    }
    CenteredState(modifier.then(semantics)) {
        CircularProgressIndicator()
        if (!message.isNullOrBlank()) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}
