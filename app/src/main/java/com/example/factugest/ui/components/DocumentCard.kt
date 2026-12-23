package com.example.factugest.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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
        StatusBadge(status)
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
        StatusBadge(status)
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
