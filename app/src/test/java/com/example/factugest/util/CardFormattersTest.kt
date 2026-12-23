package com.example.factugest.util

import java.math.BigDecimal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class CardFormattersTest {
    @Test
    fun eurosKeepPrecisionAndTwoDecimals() {
        assertEquals("9.007.199.254.740.993,50\u00A0€", BigDecimal("9007199254740993.5").formatEuros())
        assertEquals("0,00\u00A0€", BigDecimal.ZERO.formatEuros())
    }

    @Test
    fun stockUsesUpToThreeDecimals() {
        assertEquals("1.234,567", BigDecimal("1234.567").formatStock())
        assertEquals("2,5", BigDecimal("2.500").formatStock())
        assertEquals("0", BigDecimal.ZERO.formatStock())
        assertEquals("1,235", BigDecimal("1.2345").formatStock())
    }

    @Test
    fun vatAlreadyRepresentsPercentagePoints() {
        assertEquals("21\u00A0%", BigDecimal("21.00").formatVat())
        assertEquals("7,5\u00A0%", BigDecimal("7.50").formatVat())
    }

    @Test
    fun issueDateUsesSpanishOrder() {
        assertEquals("04/03/2026", LocalDate.of(2026, 3, 4).formatIssueDate())
    }
}
