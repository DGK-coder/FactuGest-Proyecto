package com.example.factugest.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.factugest.R
import com.example.factugest.domain.model.DeliveryNoteStatus
import com.example.factugest.domain.model.InvoiceStatus
import com.example.factugest.ui.theme.LocalPendingColors

@Composable
fun StatusBadge(status: InvoiceStatus, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    when (status) {
        InvoiceStatus.PENDING -> {
            val pending = LocalPendingColors.current
            BadgeLabel(R.string.invoice_pending, pending.container, pending.content, modifier)
        }
        InvoiceStatus.PAID -> BadgeLabel(
            R.string.invoice_paid, colors.tertiaryContainer, colors.onTertiaryContainer, modifier
        )
        InvoiceStatus.CANCELLED -> BadgeLabel(
            R.string.invoice_cancelled, colors.errorContainer, colors.onErrorContainer, modifier
        )
    }
}

@Composable
fun StatusBadge(status: DeliveryNoteStatus, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    // Emitido no indica si el albarán está disponible para facturar.
    when (status) {
        DeliveryNoteStatus.ISSUED -> BadgeLabel(
            R.string.delivery_note_issued, colors.primaryContainer, colors.onPrimaryContainer, modifier
        )
        DeliveryNoteStatus.CANCELLED -> BadgeLabel(
            R.string.delivery_note_cancelled, colors.errorContainer, colors.onErrorContainer, modifier
        )
    }
}

@Composable
private fun BadgeLabel(@StringRes label: Int, background: Color, foreground: Color, modifier: Modifier) {
    Surface(
        modifier = modifier,
        color = background,
        contentColor = foreground,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = stringResource(label),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelLarge
        )
    }
}
