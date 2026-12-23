package com.example.factugest.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.factugest.domain.model.DocumentTotals
import com.example.factugest.domain.model.DocumentType
import com.example.factugest.domain.model.VatBreakdown
import com.example.factugest.ui.theme.FactuGestTheme
import java.math.BigDecimal
import java.time.LocalDate

@Composable
private fun BillingPreview(content: @Composable () -> Unit) {
    FactuGestTheme {
        Surface(modifier = Modifier.width(360.dp)) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) { content() }
        }
    }
}

@PreviewLightDark
@Composable
private fun QuantityPreview() {
    BillingPreview {
        QuantitySelector(BigDecimal("1.125"), {}, "kg", step = BigDecimal("0.125"))
        QuantitySelector(BigDecimal.ONE, {}, "unidad", enabled = false)
        QuantitySelector(BigDecimal.ZERO, {}, "kg", minimum = BigDecimal("0.25"))
    }
}

@PreviewLightDark
@Composable
private fun LinesPreview() {
    BillingPreview {
        DocumentLineCard(
            productName = "Tomate de rama",
            quantity = BigDecimal("2.5"),
            unit = "kg",
            unitPrice = BigDecimal("4.00"),
            vatRate = BigDecimal("4"),
            lineAmount = BigDecimal("10.00"),
            step = BigDecimal("0.25"),
            onQuantityChange = {},
            onRemove = {}
        )
        DocumentLineCard(
            productName = "Caja de madera",
            quantity = BigDecimal("2"),
            unit = "unidad",
            unitPrice = BigDecimal("10.00"),
            vatRate = BigDecimal("21"),
            lineAmount = BigDecimal("20.00"),
            readOnly = true
        )
    }
}

@PreviewLightDark
@Composable
private fun SummaryPreview() {
    BillingPreview {
        DocumentSummary(
            DocumentTotals(
                taxableBase = BigDecimal("30"),
                totalVat = BigDecimal("4.60"),
                total = BigDecimal("34.60"),
                vatBreakdown = listOf(
                    VatBreakdown(BigDecimal("4"), BigDecimal("10"), BigDecimal("0.40")),
                    VatBreakdown(BigDecimal("21"), BigDecimal("20"), BigDecimal("4.20"))
                )
            )
        )
        DocumentSummary(DocumentTotals(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, emptyList()))
    }
}

@PreviewLightDark
@Composable
private fun NoteSelectionPreview() {
    BillingPreview {
        repeat(3) { index ->
            DeliveryNoteSelectionCard(
                number = "A-2026-00${index + 1}",
                issueDate = LocalDate.of(2026, 12, 10 + index),
                total = BigDecimal("34.60"),
                selected = index == 0,
                available = index != 2,
                onSelectionChange = {}
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun DocumentTypesPreview() {
    BillingPreview {
        DocumentType.entries.forEach { DocumentTypeSelector(it, {}) }
    }
}
