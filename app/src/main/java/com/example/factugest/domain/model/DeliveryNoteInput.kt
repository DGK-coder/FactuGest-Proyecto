package com.example.factugest.domain.model

import java.time.LocalDate

// El repositorio asigna el identificador, el número y el estado al emitir el albarán.
data class DeliveryNoteInput(
    val clientId: Int,
    val userId: Int,
    val issueDate: LocalDate,
    val lines: List<DocumentLineInput>
)
