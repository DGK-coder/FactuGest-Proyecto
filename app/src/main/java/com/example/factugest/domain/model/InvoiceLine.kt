package com.example.factugest.domain.model

import java.math.BigDecimal

// La clave primaria combina el identificador de la factura y el número de línea.
data class InvoiceLine(
    val invoiceId: Int,
    val lineNumber: Int,
    val productId: Int,
    val quantity: BigDecimal,
    val unitPrice: BigDecimal,
    val vatRate: BigDecimal
)
