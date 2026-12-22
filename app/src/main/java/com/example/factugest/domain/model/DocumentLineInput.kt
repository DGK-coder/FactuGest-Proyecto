package com.example.factugest.domain.model

import java.math.BigDecimal

// Línea de entrada común para albaranes y facturas directas.
data class DocumentLineInput(
    val productId: Int,
    val quantity: BigDecimal
)
