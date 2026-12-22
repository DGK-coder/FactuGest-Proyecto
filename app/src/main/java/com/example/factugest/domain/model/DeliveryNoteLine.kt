package com.example.factugest.domain.model

import java.math.BigDecimal

// La clave primaria combina el identificador del albarán y el número de línea.
data class DeliveryNoteLine(
    val deliveryNoteId: Int,
    val lineNumber: Int,
    val productId: Int,
    val quantity: BigDecimal,
    val unitPrice: BigDecimal,
    val vatRate: BigDecimal
)
