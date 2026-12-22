package com.example.factugest.domain.usecase

import com.example.factugest.domain.model.DocumentTotals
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
            DocumentTotals(BigDecimal("0.10"), BigDecimal("0.02"), BigDecimal("0.12")),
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
    }
}
