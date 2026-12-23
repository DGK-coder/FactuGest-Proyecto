package com.example.factugest.ui.components

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.factugest.domain.model.Client
import com.example.factugest.domain.model.DeliveryNoteStatus
import com.example.factugest.domain.model.InvoiceStatus
import com.example.factugest.domain.model.Product
import com.example.factugest.ui.theme.FactuGestTheme
import java.math.BigDecimal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CardsTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun clientWithoutCityHasOneDetailAction() {
        val client = Client(1, "Ana", "00000000T", "", null, null, null, null)
        var clicks = 0
        compose.setContent {
            FactuGestTheme { ClientCard(client) { clicks++ } }
        }
        compose.onNodeWithText("null", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Ana").assertTextContains("NIF/CIF: 00000000T").performClick()
        compose.runOnIdle { assertEquals(1, clicks) }
    }

    @Test
    fun productShowsFractionalStockAndVat() {
        val product = Product(
            1, "P1", "Harina", null, BigDecimal("2.35"), "kg",
            BigDecimal("4.00"), BigDecimal("1250.375")
        )
        compose.setContent {
            FactuGestTheme(darkTheme = true) { ProductCard(product) {} }
        }
        compose.onNodeWithText("Harina").assertHasClickAction()
            .assertTextContains("Stock disponible: 1.250,375 kg")
            .assertTextContains("IVA: 4\u00A0%")
            .assertTextContains("2,35\u00A0€ / kg sin IVA")
    }

    @Test
    fun issuedDeliveryNoteOmitsMissingTotal() {
        compose.setContent {
            FactuGestTheme {
                DocumentCard("A1", "Ana", LocalDate.of(2026, 3, 4), DeliveryNoteStatus.ISSUED) {}
            }
        }
        compose.onNodeWithText("Albarán A1").assertHasClickAction().assertTextContains("Emitido")
        compose.onNodeWithText("Total", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Facturado", substring = true).assertDoesNotExist()
    }

    @Test
    fun paidInvoiceShowsZeroTotal() {
        compose.setContent {
            FactuGestTheme(darkTheme = true) {
                DocumentCard(
                    "F1", "Ana", LocalDate.of(2026, 3, 4), InvoiceStatus.PAID,
                    total = BigDecimal.ZERO
                ) {}
            }
        }
        compose.onNodeWithText("Factura F1").assertHasClickAction()
            .assertTextContains("Pagada")
            .assertTextContains("Emisión: 04/03/2026")
            .assertTextContains("Total: 0,00\u00A0€")
    }
}
