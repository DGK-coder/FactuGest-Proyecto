package com.example.factugest.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.factugest.R
import com.example.factugest.domain.model.DeliveryNoteStatus
import com.example.factugest.domain.model.InvoiceStatus
import com.example.factugest.ui.theme.FactuGestTheme

@Composable
private fun StatePreview(content: @Composable () -> Unit) {
    FactuGestTheme {
        Surface(modifier = Modifier.size(360.dp, 320.dp), content = content)
    }
}

@PreviewLightDark
@Composable
private fun StatusBadgePreview() {
    StatePreview {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            InvoiceStatus.entries.forEach { StatusBadge(it) }
            DeliveryNoteStatus.entries.forEach { StatusBadge(it) }
        }
    }
}

@PreviewLightDark
@Composable
private fun LoadingPreview() {
    StatePreview {
        Column {
            LoadingScreen(modifier = Modifier.weight(1f))
            LoadingScreen(Modifier.weight(1f), message = stringResource(R.string.loading))
        }
    }
}

@PreviewLightDark
@Composable
private fun EmptyClientsPreview() {
    StatePreview {
        EmptyState(
            icon = painterResource(R.drawable.ic_client),
            title = stringResource(R.string.empty_clients),
            description = stringResource(R.string.empty_clients_description),
            buttonText = stringResource(R.string.add_client),
            onClick = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun NoResultsPreview() {
    StatePreview {
        EmptyState(
            icon = painterResource(R.drawable.ic_search),
            title = stringResource(R.string.no_results),
            description = stringResource(R.string.no_results_description)
        )
    }
}

@PreviewLightDark
@Composable
private fun ErrorPreview() {
    StatePreview {
        ErrorScreen(
            title = stringResource(R.string.load_error_title),
            message = stringResource(R.string.load_error_message),
            onRetry = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun ConfirmPreview() {
    FactuGestTheme {
        ConfirmationDialog(
            title = stringResource(R.string.save_changes_title),
            message = stringResource(R.string.save_changes_message),
            confirmText = stringResource(R.string.save),
            onConfirm = {},
            onDismiss = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun DestructivePreview() {
    FactuGestTheme {
        ConfirmationDialog(
            title = stringResource(R.string.discard_changes_title),
            message = stringResource(R.string.discard_changes_message),
            confirmText = stringResource(R.string.discard),
            isDestructive = true,
            onConfirm = {},
            onDismiss = {}
        )
    }
}
