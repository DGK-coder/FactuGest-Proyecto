package com.example.factugest.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.factugest.domain.model.Client
import com.example.factugest.domain.model.DeliveryNoteStatus
import com.example.factugest.domain.model.InvoiceStatus
import com.example.factugest.domain.model.Product
import com.example.factugest.ui.theme.FactuGestTheme
import java.math.BigDecimal
import java.time.LocalDate

@Composable
private fun CardPreviewGroup(content: @Composable () -> Unit) {
    FactuGestTheme {
        Surface {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) { content() }
        }
    }
}

@PreviewLightDark
@Composable
private fun ClientCardsPreview() {
    val client = Client(
        id = 1,
        name = "Cooperativa de productores de la Vega del Guadalquivir",
        taxId = "B00000001",
        address = "Calle Mayor, 4",
        postalCode = null,
        city = "Córdoba",
        phone = null,
        email = null
    )
    CardPreviewGroup {
        ClientCard(client) {}
        ClientCard(client.copy(id = 2, name = "Ana Gil", taxId = "00000000T", city = null)) {}
    }
}

@PreviewLightDark
@Composable
private fun ProductCardsPreview() {
    val product = Product(
        id = 1,
        code = "FR-001",
        name = "Manzana reineta",
        description = null,
        price = BigDecimal("2.35"),
        unit = "kg",
        vatRate = BigDecimal("4.00"),
        stock = BigDecimal("1250.375")
    )
    CardPreviewGroup {
        ProductCard(product) {}
        ProductCard(
            product.copy(
                id = 2, code = "CA-002", name = "Caja de madera", unit = "unidad",
                vatRate = BigDecimal("21"), stock = BigDecimal.ZERO
            )
        ) {}
    }
}

@PreviewLightDark
@Composable
private fun InvoiceCardsPreview() {
    CardPreviewGroup {
        InvoiceStatus.entries.forEachIndexed { index, status ->
            DocumentCard(
                number = "F-2026-00${index + 1}",
                clientName = "Mercado del Sur",
                issueDate = LocalDate.of(2026, 12, 15),
                total = BigDecimal("1234.50"),
                status = status
            ) {}
        }
    }
}

@PreviewLightDark
@Composable
private fun DeliveryNoteCardsPreview() {
    CardPreviewGroup {
        DeliveryNoteStatus.entries.forEachIndexed { index, status ->
            DocumentCard(
                number = "A-2026-00${index + 1}",
                clientName = "Frutería El Olivo",
                issueDate = LocalDate.of(2026, 12, 12),
                status = status
            ) {}
        }
    }
}
