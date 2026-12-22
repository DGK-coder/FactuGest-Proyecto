package com.example.factugest.domain.usecase

import com.example.factugest.domain.model.DocumentTotals
import java.math.BigDecimal
import java.math.RoundingMode

class CalculateDocumentTotals {
    // Datos económicos comunes a las líneas de facturas y albaranes.
    data class Line(
        val quantity: BigDecimal,
        val unitPrice: BigDecimal,
        val vatRate: BigDecimal
    )

    operator fun invoke(lines: List<Line>): DocumentTotals {
        var taxableBase = BigDecimal.ZERO.setScale(2)
        var totalVat = BigDecimal.ZERO.setScale(2)

        for (line in lines) {
            // Calculamos el IVA sobre la base ya redondeada de cada línea.
            val base = (line.quantity * line.unitPrice).setScale(2, RoundingMode.HALF_UP)
            val vat = (base * line.vatRate).movePointLeft(2).setScale(2, RoundingMode.HALF_UP)
            taxableBase += base
            totalVat += vat
        }

        return DocumentTotals(
            taxableBase = taxableBase,
            totalVat = totalVat,
            total = taxableBase + totalVat
        )
    }
}
