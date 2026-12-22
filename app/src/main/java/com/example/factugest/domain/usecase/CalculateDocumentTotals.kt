package com.example.factugest.domain.usecase

import com.example.factugest.domain.model.DocumentTotals
import com.example.factugest.domain.model.VatBreakdown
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
        val zero = BigDecimal.ZERO.setScale(2)
        // El mapa ordenado compara por valor numérico y agrupa 4, 4.0 y 4.00.
        val groups = sortedMapOf<BigDecimal, VatBreakdown>()

        for (line in lines) {
            // Calculamos el IVA sobre la base ya redondeada de cada línea.
            val base = (line.quantity * line.unitPrice).setScale(2, RoundingMode.HALF_UP)
            val vat = (base * line.vatRate).movePointLeft(2).setScale(2, RoundingMode.HALF_UP)
            val group = groups[line.vatRate] ?: VatBreakdown(line.vatRate, zero, zero)
            groups[line.vatRate] = group.copy(
                taxableBase = group.taxableBase + base,
                vatAmount = group.vatAmount + vat
            )
        }

        // Los totales salen del desglose sin aplicar un segundo redondeo.
        val breakdown = groups.values.toList()
        val taxableBase = breakdown.fold(zero) { sum, group -> sum + group.taxableBase }
        val totalVat = breakdown.fold(zero) { sum, group -> sum + group.vatAmount }
        return DocumentTotals(
            taxableBase = taxableBase,
            totalVat = totalVat,
            total = taxableBase + totalVat,
            vatBreakdown = breakdown
        )
    }
}
