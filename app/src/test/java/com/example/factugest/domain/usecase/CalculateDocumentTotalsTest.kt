package com.example.factugest.domain.usecase

import com.example.factugest.domain.model.DocumentTotals
import com.example.factugest.domain.model.VatBreakdown
import com.example.factugest.domain.usecase.CalculateDocumentTotals.Line
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class CalculateDocumentTotalsTest {
    private val calculate = CalculateDocumentTotals()

    @Test
    fun roundsEachBaseBeforeCalculatingAndRoundingItsVat() {
        // Cada base pasa de 0,045 a 0,05 y cada cuota de 0,005 a 0,01.
        val line = Line(BigDecimal("0.500"), BigDecimal("0.09"), BigDecimal("10.00"))
        val totals = calculate(listOf(line, line))
        assertEquals(
            DocumentTotals(
                BigDecimal("0.10"), BigDecimal("0.02"), BigDecimal("0.12"),
                listOf(VatBreakdown(line.vatRate, BigDecimal("0.10"), BigDecimal("0.02")))
            ),
            totals
        )
    }

    @Test
    fun sumsDifferentVatRatesAndKeepsTwoDecimalPlaces() {
        val totals = calculate(listOf(
            Line(BigDecimal("2.500"), BigDecimal("2.35"), BigDecimal("4.00")),
            Line(BigDecimal("3"), BigDecimal("3.20"), BigDecimal("10.00")),
            Line(BigDecimal.ONE, BigDecimal("1.52"), BigDecimal.ZERO)
        ))
        assertEquals(BigDecimal("17.00"), totals.taxableBase)
        assertEquals(BigDecimal("1.20"), totals.totalVat)
        assertEquals(BigDecimal("18.20"), totals.total)
        assertEquals(
            listOf(
                VatBreakdown(BigDecimal.ZERO, BigDecimal("1.52"), BigDecimal("0.00")),
                VatBreakdown(BigDecimal("4.00"), BigDecimal("5.88"), BigDecimal("0.24")),
                VatBreakdown(BigDecimal("10.00"), BigDecimal("9.60"), BigDecimal("0.96"))
            ),
            totals.vatBreakdown
        )
        assertEquals(totals.taxableBase, totals.vatBreakdown.sumOf { it.taxableBase })
        assertEquals(totals.totalVat, totals.vatBreakdown.sumOf { it.vatAmount })
        assertEquals(totals.total, totals.vatBreakdown.sumOf { it.taxableBase + it.vatAmount })
    }

    @Test
    fun groupsNumericallyEqualRatesRegardlessOfScale() {
        val lines = listOf("4", "4.0", "4.00").map {
            Line(BigDecimal.ONE, BigDecimal("0.13"), BigDecimal(it))
        }
        for (order in listOf(lines, lines.reversed())) {
            val totals = calculate(order)
            val group = totals.vatBreakdown.single()
            assertEquals(0, group.vatRate.compareTo(BigDecimal("4")))
            assertEquals(BigDecimal("0.39"), group.taxableBase)
            // La suma de las tres cuotas redondeadas es 0,03, aunque el 4 % de 0,39 redondea a 0,02.
            assertEquals(BigDecimal("0.03"), group.vatAmount)
            assertEquals(BigDecimal("0.42"), totals.total)
        }
    }

    @Test
    fun emptyLinesReturnZeroAmountsAndNoGroups() {
        val zero = BigDecimal("0.00")
        assertEquals(DocumentTotals(zero, zero, zero, emptyList()), calculate(emptyList()))
    }
}
