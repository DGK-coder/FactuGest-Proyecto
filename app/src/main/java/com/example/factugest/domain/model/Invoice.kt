package com.example.factugest.domain.model

import java.math.BigDecimal
import java.time.LocalDate

data class Invoice(
    val id: Int,
    val number: String,
    val issueDate: LocalDate,
    val taxableBase: BigDecimal,
    val totalVat: BigDecimal,
    val total: BigDecimal,
    val status: InvoiceStatus,
    val clientId: Int,
    val userId: Int
)
