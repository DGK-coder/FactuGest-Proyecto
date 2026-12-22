package com.example.factugest.domain.model

import java.time.LocalDate

// Datos de una factura directa antes de asignar su número y calcular los importes.
data class InvoiceInput(
    val clientId: Int,
    val userId: Int,
    val issueDate: LocalDate,
    val lines: List<DocumentLineInput>
)
