package com.example.factugest.ui.components

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.platform.app.InstrumentationRegistry
import com.example.factugest.R
import com.example.factugest.domain.model.DocumentTotals
import com.example.factugest.domain.model.VatBreakdown
import com.example.factugest.ui.theme.FactuGestTheme
import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BillingInputTest {
    @get:Rule
    val compose = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun documentLineAcceptsExactLimitButRejectsOverflowAndRecovers() {
        val quantity = mutableStateOf(BigDecimal.ONE)
        val changes = mutableListOf<BigDecimal>()
        var valid = true
        compose.setContent {
            FactuGestTheme {
                DocumentLineCard(
                    productName = "Harina",
                    quantity = quantity.value,
                    unit = "kg",
                    unitPrice = BigDecimal.ONE,
                    vatRate = BigDecimal("4"),
                    lineAmount = BigDecimal.ONE,
                    step = BigDecimal("0.001"),
                    onQuantityChange = {
                        changes.add(it)
                        quantity.value = it
                    },
                    onValidityChange = { valid = it }
                )
            }
        }
        val field = compose.onNode(hasSetTextAction())
        val plus = compose.onNodeWithContentDescription(context.getString(R.string.quantity_increase))
        val error = compose.onNodeWithText(context.getString(R.string.quantity_maximum, "9.999.999,999", "kg"))
        field.performTextReplacement("9999999,999")
        plus.assertIsNotEnabled()
        compose.runOnIdle { assertEquals(true, valid) }
        field.performTextReplacement("10000000")
        error.assertExists()
        plus.assertIsNotEnabled()
        compose.runOnIdle {
            assertEquals(false, valid)
            assertEquals(listOf(BigDecimal("9999999.999")), changes)
        }
        field.performTextReplacement("9999999.998")
        error.assertDoesNotExist()
        plus.assertIsEnabled().performClick()
        plus.assertIsNotEnabled()
        compose.runOnIdle {
            assertEquals(true, valid)
            assertEquals(BigDecimal("9999999.999"), quantity.value)
            assertEquals(3, changes.size)
        }
    }

    @Test
    fun stepCannotOvershootMaximumAndRemovingLimitEnablesIncrement() {
        val maximum = mutableStateOf<BigDecimal?>(BigDecimal("2.50"))
        val quantity = mutableStateOf(BigDecimal("2.40"))
        compose.setContent {
            FactuGestTheme(darkTheme = true) {
                QuantitySelector(
                    value = quantity.value,
                    onValueChange = { quantity.value = it },
                    unit = "kg",
                    step = BigDecimal("0.25"),
                    maximum = maximum.value
                )
            }
        }
        val plus = compose.onNodeWithContentDescription(context.getString(R.string.quantity_increase))
        plus.assertIsNotEnabled()
        compose.runOnIdle { maximum.value = null }
        plus.assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(BigDecimal("2.65"), quantity.value) }
    }

    @Test
    fun dotAndCommaWorkAndInvalidDraftDoesNotReplaceLastQuantity() {
        val quantity = mutableStateOf(BigDecimal.ONE)
        val changes = mutableListOf<BigDecimal>()
        val validity = mutableListOf<Boolean>()
        compose.setContent {
            FactuGestTheme {
                QuantitySelector(
                    value = quantity.value,
                    onValueChange = { changes.add(it); quantity.value = it },
                    unit = "kg",
                    onValidityChange = { validity.add(it) }
                )
            }
        }
        val field = compose.onNode(hasSetTextAction())
        field.performTextReplacement("1.125")
        field.assertTextContains("1.125")
        for (invalid in listOf("", ".", ",", "1.2,3", "1e2", "-2", "1,2345")) {
            field.performTextReplacement(invalid)
            compose.runOnIdle {
                assertEquals(false, validity.last())
                assertEquals(BigDecimal("1.125"), quantity.value)
            }
        }
        field.performTextReplacement("0,875")
        compose.runOnIdle {
            assertEquals(true, validity.last())
            assertEquals(listOf(BigDecimal("1.125"), BigDecimal("0.875")), changes)
        }
    }

    @Test
    fun disabledSelectorDisablesFieldAndBothButtons() {
        compose.setContent {
            FactuGestTheme(darkTheme = true) {
                QuantitySelector(BigDecimal.TEN, {}, "kg", enabled = false)
            }
        }
        compose.onNodeWithText(context.getString(R.string.quantity_label, "kg")).assertIsNotEnabled()
        for (id in listOf(R.string.quantity_decrease, R.string.quantity_increase)) {
            compose.onNodeWithContentDescription(context.getString(id)).assertIsNotEnabled()
        }
    }

    @Test
    fun summaryShowsSuppliedAmountsEvenWhenTheyDoNotAddUp() {
        // Valores distintos a propósito para detectar un recálculo dentro de la vista.
        val totals = DocumentTotals(
            taxableBase = BigDecimal("100"),
            totalVat = BigDecimal("12"),
            total = BigDecimal("150"),
            vatBreakdown = listOf(VatBreakdown(BigDecimal("21"), BigDecimal.TEN, BigDecimal("5")))
        )
        compose.setContent { FactuGestTheme { DocumentSummary(totals) } }
        compose.onNodeWithText(context.getString(R.string.taxable_base)).assertTextContains("100,00\u00A0€")
        compose.onNodeWithText("5,00\u00A0€").assertExists()
        compose.onNodeWithText(context.getString(R.string.vat_total)).assertTextContains("12,00\u00A0€")
        compose.onNodeWithText(context.getString(R.string.document_total)).assertTextContains("150,00\u00A0€")
    }
}
