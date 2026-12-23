package com.example.factugest.ui.components

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import com.example.factugest.R
import com.example.factugest.domain.model.DeliveryNoteStatus
import com.example.factugest.domain.model.DocumentType
import com.example.factugest.domain.model.InvoiceStatus
import com.example.factugest.util.formatEuros
import com.example.factugest.util.formatIssueDate
import java.math.BigDecimal
import java.time.LocalDate

@Composable
fun DocumentCard(
    number: String,
    clientName: String,
    issueDate: LocalDate,
    status: InvoiceStatus,
    modifier: Modifier = Modifier,
    total: BigDecimal? = null,
    documentType: DocumentType = DocumentType.INVOICE,
    onClick: () -> Unit
) {
    require(documentType == DocumentType.INVOICE)
    DocumentContent(documentType, number, clientName, issueDate, total, modifier, onClick) {
        when (status) {
            InvoiceStatus.PENDING -> StatusLabel(R.string.invoice_pending, Tone.Neutral)
            InvoiceStatus.PAID -> StatusLabel(R.string.invoice_paid, Tone.Positive)
            InvoiceStatus.CANCELLED -> StatusLabel(R.string.invoice_cancelled, Tone.Cancelled)
        }
    }
}

@Composable
fun DocumentCard(
    number: String,
    clientName: String,
    issueDate: LocalDate,
    status: DeliveryNoteStatus,
    modifier: Modifier = Modifier,
    total: BigDecimal? = null,
    documentType: DocumentType = DocumentType.DELIVERY_NOTE,
    onClick: () -> Unit
) {
    require(documentType == DocumentType.DELIVERY_NOTE)
    DocumentContent(documentType, number, clientName, issueDate, total, modifier, onClick) {
        // La facturación depende de la relación con las facturas.
        when (status) {
            DeliveryNoteStatus.ISSUED -> StatusLabel(R.string.delivery_note_issued, Tone.Info)
            DeliveryNoteStatus.CANCELLED -> StatusLabel(R.string.delivery_note_cancelled, Tone.Cancelled)
        }
    }
}

@Composable
private fun DocumentContent(
    documentType: DocumentType,
    number: String,
    clientName: String,
    issueDate: LocalDate,
    total: BigDecimal?,
    modifier: Modifier,
    onClick: () -> Unit,
    statusLabel: @Composable () -> Unit
) {
    val title = when (documentType) {
        DocumentType.INVOICE -> R.string.card_invoice
        DocumentType.DELIVERY_NOTE -> R.string.card_delivery_note
    }
    DetailCard(R.drawable.ic_document, stringResource(title, number), modifier, onClick) {
        CardDetail(clientName)
        CardDetail(stringResource(R.string.card_issue_date, issueDate.formatIssueDate()))
        if (total != null) {
            Text(
                text = stringResource(R.string.card_total, total.formatEuros()),
                style = MaterialTheme.typography.bodyLarge
            )
        }
        statusLabel()
    }
}

private enum class Tone { Neutral, Info, Positive, Cancelled }

@Composable
private fun StatusLabel(@StringRes label: Int, tone: Tone) {
    val colors = MaterialTheme.colorScheme
    val (background, foreground) = when (tone) {
        Tone.Neutral -> colors.surfaceVariant to colors.onSurfaceVariant
        Tone.Info -> colors.primaryContainer to colors.onPrimaryContainer
        Tone.Positive -> colors.tertiaryContainer to colors.onTertiaryContainer
        Tone.Cancelled -> colors.errorContainer to colors.onErrorContainer
    }
    Surface(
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
