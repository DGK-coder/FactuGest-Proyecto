package com.example.factugest.domain.model

import java.math.BigDecimal

// Base y cuota acumuladas para un mismo tipo de IVA.
data class VatBreakdown(
    val vatRate: BigDecimal,
    val taxableBase: BigDecimal,
    val vatAmount: BigDecimal
)
