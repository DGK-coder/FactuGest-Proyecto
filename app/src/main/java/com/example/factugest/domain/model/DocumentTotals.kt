package com.example.factugest.domain.model

import java.math.BigDecimal

data class DocumentTotals(
    val taxableBase: BigDecimal,
    val totalVat: BigDecimal,
    val total: BigDecimal,
    val vatBreakdown: List<VatBreakdown>
)
