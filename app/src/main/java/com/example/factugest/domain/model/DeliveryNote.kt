package com.example.factugest.domain.model

import java.time.LocalDate

// Los importes se calcularán a partir de las líneas del albarán.
data class DeliveryNote(
    val id: Int,
    val number: String,
    val issueDate: LocalDate,
    val status: DeliveryNoteStatus,
    val clientId: Int,
    val userId: Int
)
