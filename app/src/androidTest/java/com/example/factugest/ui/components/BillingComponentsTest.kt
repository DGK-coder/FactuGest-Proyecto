package com.example.factugest.ui.components

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import com.example.factugest.domain.model.DocumentTotals
import com.example.factugest.domain.model.DocumentType
import com.example.factugest.domain.model.VatBreakdown
import com.example.factugest.ui.theme.FactuGestTheme
import java.math.BigDecimal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BillingComponentsTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun quantityKeepsDraftAndOnlyEmitsValidDecimals() {
        val quantity = mutableStateOf(BigDecimal.ONE)
        val changes = mutableListOf<BigDecimal>()
        compose.setContent {
            FactuGestTheme {
                QuantitySelector(
                    value = quantity.value,
                    onValueChange = { changes.add(it); quantity.value = it },
                    unit = "kg",
                    minimum = BigDecimal("0.25"),
                    step = BigDecimal("0.125")
                )
            }
        }
        val field = compose.onNode(hasSetTextAction())
        field.performTextReplacement("")
        compose.onNodeWithText("Introduce una cantidad").assertExists()
        field.performTextReplacement("2,")
        field.assertTextContains("2,")
        field.performTextReplacement("2,3754")
        compose.onNodeWithText("Usa un número con hasta tres decimales").assertExists()
        field.performTextReplacement("0,1")
        compose.onNodeWithText("Cantidad mínima: 0,25 kg").assertExists()
        field.performTextReplacement("0,375")
        compose.onNodeWithContentDescription("Disminuir cantidad").performClick()
        compose.onNodeWithContentDescription("Disminuir cantidad").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Aumentar cantidad").performClick()
        compose.runOnIdle {
            assertEquals(listOf("2", "0.375", "0.250", "0.375"), changes.map { it.toPlainString() })
            quantity.value = BigDecimal("5.5")
        }
        field.assertTextContains("5,5")
    }

    @Test
    fun readOnlyLineUsesSuppliedAmountAndHidesActions() {
        compose.setContent {
            FactuGestTheme {
                DocumentLineCard(
                    productName = "Tomate", quantity = BigDecimal.ONE, unit = "kg",
                    unitPrice = BigDecimal.TEN, vatRate = BigDecimal("4"),
                    lineAmount = BigDecimal("9.99"), readOnly = true,
                    onQuantityChange = {}, onRemove = {}
                )
            }
        }
        compose.onNodeWithText("Importe sin IVA: 9,99\u00A0€").assertIsDisplayed()
        compose.onNode(hasSetTextAction()).assertDoesNotExist()
        compose.onNodeWithText("Retirar del borrador").assertDoesNotExist()
    }

    @Test
    fun summaryDisplaysProvidedBreakdownAndFinalTotal() {
        val totals = DocumentTotals(
            BigDecimal("30"), BigDecimal("4.60"), BigDecimal("34.60"),
            listOf(
                VatBreakdown(BigDecimal("4"), BigDecimal.TEN, BigDecimal("0.40")),
                VatBreakdown(BigDecimal("21"), BigDecimal("20"), BigDecimal("4.20"))
            )
        )
        compose.setContent { FactuGestTheme(darkTheme = true) { DocumentSummary(totals) } }
        compose.onNodeWithText("IVA del 4\u00A0% sobre 10,00\u00A0€").assertTextContains("0,40\u00A0€")
        compose.onNodeWithText("IVA del 21\u00A0% sobre 20,00\u00A0€").assertTextContains("4,20\u00A0€")
        compose.onNodeWithText("Total").assertTextContains("34,60\u00A0€")
    }

    @Test
    fun noteHasOneSelectionActionAndRespectsAvailability() {
        val available = mutableStateOf(true)
        val selected = mutableStateOf(false)
        val events = mutableListOf<Boolean>()
        compose.setContent {
            FactuGestTheme {
                DeliveryNoteSelectionCard(
                    number = "A1", issueDate = LocalDate.of(2026, 12, 1),
                    total = BigDecimal.TEN, selected = selected.value, available = available.value,
                    onSelectionChange = { events.add(it); selected.value = it }
                )
            }
        }
        compose.onAllNodes(isToggleable()).assertCountEquals(1)
        val card = compose.onNode(isToggleable())
        card.performTouchInput { click(Offset(28 * density, center.y)) }
        card.assertIsOn()
        card.performTouchInput { click(center) }
        compose.runOnIdle { available.value = false }
        card.assertIsNotEnabled()
        card.performTouchInput { click(center) }
        compose.runOnIdle { assertEquals(listOf(true, false), events) }
    }

    @Test
    fun documentTypeOnlyChangesWhenSelectingOtherOption() {
        val selected = mutableStateOf(DocumentType.INVOICE)
        var calls = 0
        compose.setContent {
            FactuGestTheme {
                DocumentTypeSelector(selected.value, { selected.value = it; calls++ })
            }
        }
        compose.onNodeWithText("Factura").assertIsSelected().performClick()
        compose.onNodeWithText("Albarán").performClick().assertIsSelected()
        compose.runOnIdle {
            assertEquals(1, calls)
            assertEquals(DocumentType.DELIVERY_NOTE, selected.value)
        }
    }
}
